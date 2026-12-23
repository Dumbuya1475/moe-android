package com.example.data

import kotlin.math.roundToInt

enum class AdaptiveQuizSubject(val label: String) {
    MIXED("Mixed"),
    LITERACY("Literacy"),
    NUMERACY("Numeracy"),
}

enum class AdaptiveAdjustmentDirection {
    STEP_DOWN,
    BASELINE,
    STEP_UP,
}

data class SoloCheckReadiness(
    val baseTier: LearningAgeTier,
    val adaptiveTier: LearningAgeTier,
    val direction: AdaptiveAdjustmentDirection,
    val recentAccuracyPct: Int?,
    val recentAttempts: Int,
    val currentStreak: Int,
    val bestStreak: Int,
    val badgeLabel: String,
    val reasonSummary: String,
)

data class AdaptiveQuizQuestion(
    val id: String,
    val subject: AdaptiveQuizSubject,
    val tier: LearningAgeTier,
    val prompt: String,
    val skillBadge: String,
    val pictureId: String,
    val options: List<String>,
    val correctAnswer: String,
    val explanation: String,
    val krioHint: String? = null,
)

private data class LiteracyTemplate(
    val skillBadge: String,
    val prompt: String,
    val pictureId: String,
    val options: List<String>,
    val correctAnswer: String,
    val explanation: String,
    val krioHint: String? = null,
)

object MoeAdaptiveQuizEngine {

    /**
     * Resolves the child's adaptive quiz difficulty tier using their age baseline
     * adjusted by their recent Solo Check pronunciation streak and accuracy window.
     */
    fun resolveSoloCheckReadiness(
        childAge: Int?,
        progress: ChildProgress,
    ): SoloCheckReadiness {
        val baseTier = LearningAgeTier.fromChildAge(childAge)
        val recent = progress.soloCheckRecentResults.takeLast(12)
        val recentAttempts = recent.size
        val recentCorrect = recent.count { it }
        val recentAccuracyPct = if (recentAttempts > 0) {
            ((recentCorrect.toFloat() / recentAttempts.toFloat()) * 100f).roundToInt()
        } else {
            null
        }
        val streak = progress.soloCheckCurrentStreak.coerceAtLeast(0)
        val bestStreak = maxOf(progress.soloCheckBestStreak, streak)

        val shouldStepUp = streak >= 3 || (recentAttempts >= 4 && (recentAccuracyPct ?: 0) >= 80)
        val shouldStepDown = !shouldStepUp && recentAttempts >= 3 && (recentAccuracyPct ?: 100) < 50

        val targetOrdinal = when {
            shouldStepUp -> (baseTier.ordinal + 1).coerceAtMost(LearningAgeTier.entries.lastIndex)
            shouldStepDown -> (baseTier.ordinal - 1).coerceAtLeast(0)
            else -> baseTier.ordinal
        }
        val adaptiveTier = LearningAgeTier.entries[targetOrdinal]
        val direction = when {
            adaptiveTier.ordinal > baseTier.ordinal -> AdaptiveAdjustmentDirection.STEP_UP
            adaptiveTier.ordinal < baseTier.ordinal -> AdaptiveAdjustmentDirection.STEP_DOWN
            else -> AdaptiveAdjustmentDirection.BASELINE
        }

        val badgeLabel = when {
            shouldStepUp && direction == AdaptiveAdjustmentDirection.STEP_UP -> "Stepped Up"
            shouldStepUp -> "Top Challenge"
            shouldStepDown && direction == AdaptiveAdjustmentDirection.STEP_DOWN -> "Extra Support"
            shouldStepDown -> "Gentle Pace"
            recentAttempts == 0 -> "Age Matched"
            else -> "Steady Flow"
        }

        val reasonSummary = when {
            shouldStepUp && streak >= 3 ->
                "$streak-word Solo Check streak! Turning up the challenge."
            shouldStepUp && recentAccuracyPct != null ->
                "$recentAccuracyPct% recent Solo Check accuracy — ready for bigger questions!"
            shouldStepDown && recentAccuracyPct != null ->
                "$recentAccuracyPct% recent Solo Check accuracy — using warm-up clues to build confidence."
            recentAttempts == 0 ->
                "Read aloud in Solo Check to automatically tune quiz difficulty."
            else ->
                "$recentAccuracyPct% recent Solo Check accuracy · Streak $streak."
        }

        return SoloCheckReadiness(
            baseTier = baseTier,
            adaptiveTier = adaptiveTier,
            direction = direction,
            recentAccuracyPct = recentAccuracyPct,
            recentAttempts = recentAttempts,
            currentStreak = streak,
            bestStreak = bestStreak,
            badgeLabel = badgeLabel,
            reasonSummary = reasonSummary,
        )
    }

    /**
     * Adjusts quiz difficulty live between questions based on the child's current
     * quiz streak and last 3 quiz answers.
     */
    fun adjustTierMidQuiz(
        currentTier: LearningAgeTier,
        recentQuizResults: List<Boolean>,
        quizStreak: Int,
    ): LearningAgeTier {
        if (quizStreak >= 3) {
            return LearningAgeTier.entries[(currentTier.ordinal + 1).coerceAtMost(LearningAgeTier.entries.lastIndex)]
        }
        val lastThree = recentQuizResults.takeLast(3)
        if (lastThree.size >= 3 && lastThree.count { !it } >= 2) {
            return LearningAgeTier.entries[(currentTier.ordinal - 1).coerceAtLeast(0)]
        }
        return currentTier
    }

    /**
     * Builds an adaptive literacy or numeracy question tuned to [tier], blending in
     * the child's saved tricky words from Solo Check when available.
     */
    fun buildQuizQuestion(
        subject: AdaptiveQuizSubject,
        tier: LearningAgeTier,
        questionIndex: Int,
        roundSeed: Int = 0,
        practiceSpellingWords: Set<String> = emptySet(),
        knownReadingWords: Set<String> = emptySet(),
    ): AdaptiveQuizQuestion {
        val resolvedSubject = when (subject) {
            AdaptiveQuizSubject.LITERACY -> AdaptiveQuizSubject.LITERACY
            AdaptiveQuizSubject.NUMERACY -> AdaptiveQuizSubject.NUMERACY
            AdaptiveQuizSubject.MIXED -> if (questionIndex % 2 == 0) {
                AdaptiveQuizSubject.LITERACY
            } else {
                AdaptiveQuizSubject.NUMERACY
            }
        }

        return if (resolvedSubject == AdaptiveQuizSubject.NUMERACY) {
            val math = MoeLearningExtrasEngine.buildMathSprintProblem(
                tier = tier,
                problemIndex = questionIndex,
                roundSeed = roundSeed,
            )
            AdaptiveQuizQuestion(
                id = "aq_num_${tier.name.lowercase()}_${questionIndex}_$roundSeed",
                subject = AdaptiveQuizSubject.NUMERACY,
                tier = tier,
                prompt = math.question,
                skillBadge = "Numeracy · ${math.storyTitle}",
                pictureId = math.pictureId,
                options = math.options,
                correctAnswer = math.correctAnswer,
                explanation = math.explanation,
                krioHint = "Kɔnt am smɔl smɔl — Count each group slowly.",
            )
        } else {
            buildLiteracyQuestion(
                tier = tier,
                questionIndex = questionIndex,
                roundSeed = roundSeed,
                practiceSpellingWords = practiceSpellingWords,
                knownReadingWords = knownReadingWords,
            )
        }
    }

    private fun buildLiteracyQuestion(
        tier: LearningAgeTier,
        questionIndex: Int,
        roundSeed: Int,
        practiceSpellingWords: Set<String>,
        knownReadingWords: Set<String>,
    ): AdaptiveQuizQuestion {
        val cleanTricky = practiceSpellingWords
            .map { it.trim().lowercase().filter(Char::isLetter) }
            .filter { it.length >= 3 }
            .distinct()

        // Every 3rd literacy question targets a real tricky word from Solo Check / reading
        if (cleanTricky.isNotEmpty() && questionIndex % 3 == 0) {
            val targetWord = cleanTricky[(questionIndex + roundSeed) % cleanTricky.size]
            val vowels = listOf('a', 'e', 'i', 'o', 'u')
            val missingPos = targetWord.indexOfFirst { it in vowels }.takeIf { it >= 0 } ?: 1
            val missingLetter = targetWord[missingPos].uppercaseChar()
            val masked = targetWord.substring(0, missingPos) + "_" + targetWord.substring(missingPos + 1)
            val distractors = vowels.map { it.uppercaseChar() }.filter { it != missingLetter }.take(3)
            val options = (listOf(missingLetter.toString()) + distractors.map { it.toString() })
                .sorted()
            val tip = MoeLearningExtrasEngine.buildPronunciationTip(targetWord)
            return AdaptiveQuizQuestion(
                id = "aq_lit_tricky_${targetWord}_${questionIndex}_$roundSeed",
                subject = AdaptiveQuizSubject.LITERACY,
                tier = tier,
                prompt = "From your Solo Check: pick the missing letter in \"${masked.uppercase()}\"!",
                skillBadge = "Literacy · Solo Check Word",
                pictureId = "book",
                options = options,
                correctAnswer = missingLetter.toString(),
                explanation = "\"${targetWord.uppercase()}\" is spelled with $missingLetter. Sound it out: ${tip.syllables}.",
                krioHint = tip.krioGuide,
            )
        }

        val pool = literacyBankForTier(tier, knownReadingWords)
        val picked = pool[(questionIndex + roundSeed) % pool.size]
        return AdaptiveQuizQuestion(
            id = "aq_lit_${tier.name.lowercase()}_${questionIndex}_$roundSeed",
            subject = AdaptiveQuizSubject.LITERACY,
            tier = tier,
            prompt = picked.prompt,
            skillBadge = picked.skillBadge,
            pictureId = picked.pictureId,
            options = picked.options,
            correctAnswer = picked.correctAnswer,
            explanation = picked.explanation,
            krioHint = picked.krioHint,
        )
    }

    private fun literacyBankForTier(
        tier: LearningAgeTier,
        knownReadingWords: Set<String>,
    ): List<LiteracyTemplate> {
        val knownBonus = if (knownReadingWords.isNotEmpty()) {
            knownReadingWords.first().replaceFirstChar { it.uppercase() }
        } else {
            null
        }
        return when (tier) {
            LearningAgeTier.EARLY -> listOf(
                LiteracyTemplate(
                    skillBadge = "Literacy · First Sounds",
                    prompt = "Which word starts with the same sound as \"BALL\"?",
                    pictureId = "fun",
                    options = listOf("BOOK", "SUN", "CAT", "MAT"),
                    correctAnswer = "BOOK",
                    explanation = "Both BALL and BOOK start with the /b/ sound!",
                    krioHint = "Lisin di fɔs lɛta — both begin with B.",
                ),
                LiteracyTemplate(
                    skillBadge = "Literacy · Rhyming",
                    prompt = "Which word rhymes with \"SUN\"?",
                    pictureId = "sun",
                    options = listOf("RUN", "POT", "BED", "FIN"),
                    correctAnswer = "RUN",
                    explanation = "SUN and RUN both end with the \"-un\" sound!",
                    krioHint = "Dɛn de saun di sem — SUN, RUN!",
                ),
                LiteracyTemplate(
                    skillBadge = "Literacy · Vowel Match",
                    prompt = "Finish the word for something we cook in: P _ T",
                    pictureId = "pot",
                    options = listOf("A", "E", "I", "O"),
                    correctAnswer = "O",
                    explanation = "P-O-T spells POT, like Anansi's magic pot!",
                    krioHint = "Na P-O-T — we cook rice inside a pot.",
                ),
                LiteracyTemplate(
                    skillBadge = "Literacy · Story Word",
                    prompt = knownBonus?.let { "Great job reading \"$it\"! Which word means a happy feeling?" }
                        ?: "Which word means a happy feeling?",
                    pictureId = "star",
                    options = listOf("JOY", "SAD", "WET", "TOP"),
                    correctAnswer = "JOY",
                    explanation = "JOY means feeling very happy and glad!",
                    krioHint = "Glad / at kɔl — feeling joyful!",
                ),
            )
            LearningAgeTier.MIDDLE -> listOf(
                LiteracyTemplate(
                    skillBadge = "Literacy · Vocabulary",
                    prompt = "In Krio, \"padi\" means a close friend. Choose the best sentence:",
                    pictureId = "friend",
                    options = listOf(
                        "My friend shared her mangoes with me.",
                        "My friend swam inside the teapot.",
                        "My friend is a rainy Tuesday.",
                        "My friend ate ten wooden chairs.",
                    ),
                    correctAnswer = "My friend shared her mangoes with me.",
                    explanation = "Sharing mangoes with a friend makes complete sense!",
                    krioHint = "Padi na fɔ help ɛn she — friends share kindly.",
                ),
                LiteracyTemplate(
                    skillBadge = "Literacy · Syllables",
                    prompt = "How many beats (syllables) are in the word \"BANANA\"?",
                    pictureId = "food",
                    options = listOf("1", "2", "3", "4"),
                    correctAnswer = "3",
                    explanation = "Clap it out: ba-na-na has 3 syllables!",
                    krioHint = "Klap am: ba · na · na.",
                ),
                LiteracyTemplate(
                    skillBadge = "Literacy · Opposites",
                    prompt = "Which word is the opposite of \"GENEROUS\" (happy to share)?",
                    pictureId = "story",
                    options = listOf("Selfish", "Cheerful", "Warm", "Bright"),
                    correctAnswer = "Selfish",
                    explanation = "Selfish is the opposite of generous.",
                    krioHint = "Generous na fɔ gi; selfish nɔ de she.",
                ),
                LiteracyTemplate(
                    skillBadge = "Literacy · Story Clue",
                    prompt = "Ola's ball rolled UNDER the mango tree. What does \"under\" tell us?",
                    pictureId = "fun",
                    options = listOf("Where the ball is", "What color it is", "Who kicked it", "How loud it is"),
                    correctAnswer = "Where the ball is",
                    explanation = "\"Under\" is a position word showing location.",
                    krioHint = "\"Ɔnda\" show we di bɔl de.",
                ),
            )
            LearningAgeTier.OLDER -> listOf(
                LiteracyTemplate(
                    skillBadge = "Literacy · Inference",
                    prompt = "Aminata checked her umbrella, tied her boots, and smiled at the dark clouds. What is she ready for?",
                    pictureId = "sun",
                    options = listOf("A rainy walk to school", "A nap at midnight", "Baking bread indoors", "Painting a boat"),
                    correctAnswer = "A rainy walk to school",
                    explanation = "Her umbrella, boots, and the dark clouds show rain is coming!",
                    krioHint = "Luk di klu: ambrɛla ɛn dak klawd.",
                ),
                LiteracyTemplate(
                    skillBadge = "Literacy · Word Meaning",
                    prompt = "Choose the best meaning of \"COURAGE\" in a story:",
                    pictureId = "star",
                    options = listOf(
                        "Being brave even when something feels hard",
                        "Running away from every book",
                        "Forgetting your classroom chores",
                        "Keeping quiet when a friend needs help",
                    ),
                    correctAnswer = "Being brave even when something feels hard",
                    explanation = "Courage means facing a challenge bravely.",
                    krioHint = "Courage na fɔ gɛt maynd ɛn tray.",
                ),
                LiteracyTemplate(
                    skillBadge = "Literacy · Main Idea",
                    prompt = "A story tells how three classmates saved water, planted trees, and swept their yard. What is the main idea?",
                    pictureId = "school",
                    options = listOf(
                        "Working together cares for our community",
                        "Trees grow faster inside bedrooms",
                        "Sweeping is only for weekends",
                        "Water should never be used",
                    ),
                    correctAnswer = "Working together cares for our community",
                    explanation = "All three actions show teamwork protecting their neighborhood.",
                    krioHint = "Wok togɛda de mek di komyuniti fayn.",
                ),
                LiteracyTemplate(
                    skillBadge = "Literacy · Grammar",
                    prompt = "Pick the sentence with the correct past-tense verb:",
                    pictureId = "book",
                    options = listOf(
                        "Yesterday, Kadiatu wrote a poem about Freetown.",
                        "Yesterday, Kadiatu write a poem about Freetown.",
                        "Yesterday, Kadiatu writing a poem about Freetown.",
                        "Yesterday, Kadiatu writes a poem about Freetown.",
                    ),
                    correctAnswer = "Yesterday, Kadiatu wrote a poem about Freetown.",
                    explanation = "\"Yesterday\" tells us to use the past tense \"wrote\".",
                    krioHint = "Yɛstade = tin we dɔn pas (wrote).",
                ),
            )
        }
    }
}
