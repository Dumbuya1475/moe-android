package com.example.data

import kotlin.random.Random

enum class LearningAgeTier(
    val shortLabel: String,
    val title: String,
    val matchPairCount: Int,
    val quizChoiceCount: Int,
) {
    EARLY(
        shortLabel = "Ages 3–5",
        title = "Early Explorers (3–5)",
        matchPairCount = 5,
        quizChoiceCount = 3,
    ),
    MIDDLE(
        shortLabel = "Ages 6–7",
        title = "Growing Readers (6–7)",
        matchPairCount = 6,
        quizChoiceCount = 3,
    ),
    OLDER(
        shortLabel = "Ages 8+",
        title = "Super Scholars (8+)",
        matchPairCount = 7,
        quizChoiceCount = 4,
    );

    companion object {
        fun fromChildAge(age: Int?): LearningAgeTier = when {
            age == null -> MIDDLE
            age <= 5 -> EARLY
            age <= 7 -> MIDDLE
            else -> OLDER
        }
    }
}

enum class WordTheme(val label: String) {
    NATURE("Nature & Animals"),
    FAMILY("Family & Home"),
    MARKET("Food & Market"),
    SCHOOL("School & Stories"),
    VALUES("Values & Feelings"),
    SALONE("Salone & Culture"),
}

data class LexiconEntry(
    val id: String,
    val english: String,
    val krio: String,
    val pictureId: String,
    val theme: WordTheme,
    val minTier: LearningAgeTier,
    val maxTier: LearningAgeTier = LearningAgeTier.OLDER,
    val hint: String,
)

enum class SpellingOrigin {
    TAPPED_IN_STORY,
    FEATURED_IN_STORY,
    PHONICS_MIX,
}

data class GeneratedSpellingItem(
    val id: String,
    val prefix: String,
    val missingLetter: String,
    val suffix: String,
    val fullWord: String,
    val clue: String,
    val pictureId: String,
    val origin: SpellingOrigin,
    val storyTitle: String? = null,
)

data class GeneratedKrioQuizItem(
    val id: String,
    val askKrioToEnglish: Boolean,
    val promptWord: String,
    val promptHelper: String,
    val correctAnswer: String,
    val options: List<String>,
    val pictureId: String,
    val themeLabel: String,
)

object MoeWordLearningEngine {

    val lexicon: List<LexiconEntry> = listOf(
        // EARLY (Ages 3-5) — foundational everyday Krio & English
        LexiconEntry("sun", "Sun", "San", "sun", WordTheme.NATURE, LearningAgeTier.EARLY, LearningAgeTier.MIDDLE, "Bright warm star shining in the sky."),
        LexiconEntry("water", "Water", "Wata", "river", WordTheme.NATURE, LearningAgeTier.EARLY, LearningAgeTier.OLDER, "Cool drink and flowing streams."),
        LexiconEntry("book", "Book", "Buk", "book", WordTheme.SCHOOL, LearningAgeTier.EARLY, LearningAgeTier.OLDER, "Pages full of stories to read."),
        LexiconEntry("mama", "Mother", "Mama", "family", WordTheme.FAMILY, LearningAgeTier.EARLY, LearningAgeTier.OLDER, "Caring parent who loves and guides you."),
        LexiconEntry("papa", "Father", "Papa", "family", WordTheme.FAMILY, LearningAgeTier.EARLY, LearningAgeTier.OLDER, "Caring parent who helps and protects you."),
        LexiconEntry("baby", "Baby", "Bebi", "family", WordTheme.FAMILY, LearningAgeTier.EARLY, LearningAgeTier.MIDDLE, "Tiny little brother or sister."),
        LexiconEntry("dog", "Dog", "Dog", "pet", WordTheme.NATURE, LearningAgeTier.EARLY, LearningAgeTier.MIDDLE, "Friendly barking pet."),
        LexiconEntry("cat", "Cat", "Pus", "pet", WordTheme.NATURE, LearningAgeTier.EARLY, LearningAgeTier.MIDDLE, "Soft purring animal."),
        LexiconEntry("fish", "Fish", "Fis", "fin", WordTheme.NATURE, LearningAgeTier.EARLY, LearningAgeTier.OLDER, "Swims with fins in the river and sea."),
        LexiconEntry("bird", "Bird", "Bod", "bird", WordTheme.NATURE, LearningAgeTier.EARLY, LearningAgeTier.OLDER, "Feathered friend singing in the trees."),
        LexiconEntry("pot", "Pot", "Pot", "pot", WordTheme.FAMILY, LearningAgeTier.EARLY, LearningAgeTier.MIDDLE, "Clay cooking pot for warm food."),
        LexiconEntry("bag", "Bag", "Bag", "bag", WordTheme.SCHOOL, LearningAgeTier.EARLY, LearningAgeTier.MIDDLE, "Carries your books to school."),
        LexiconEntry("smile", "Smile", "Smayl", "smile", WordTheme.VALUES, LearningAgeTier.EARLY, LearningAgeTier.OLDER, "Happy grin you share with friends."),
        LexiconEntry("ball", "Ball", "Bol", "fun", WordTheme.FAMILY, LearningAgeTier.EARLY, LearningAgeTier.MIDDLE, "Round toy for kicking and passing."),
        LexiconEntry("moon", "Moon", "Mun", "star", WordTheme.NATURE, LearningAgeTier.EARLY, LearningAgeTier.OLDER, "Shines softly in the night sky."),
        LexiconEntry("rain", "Rain", "Ren", "water", WordTheme.NATURE, LearningAgeTier.EARLY, LearningAgeTier.OLDER, "Fresh drops falling from clouds."),
        LexiconEntry("tree", "Tree", "Tri", "nature", WordTheme.NATURE, LearningAgeTier.EARLY, LearningAgeTier.OLDER, "Tall green leaves and sturdy trunk."),
        LexiconEntry("cup", "Cup", "Kop", "home", WordTheme.FAMILY, LearningAgeTier.EARLY, LearningAgeTier.MIDDLE, "Holds clean water or warm tea."),
        LexiconEntry("hand", "Hand", "An", "friend", WordTheme.FAMILY, LearningAgeTier.EARLY, LearningAgeTier.MIDDLE, "Helps wave hello and hold a pencil."),
        LexiconEntry("eye", "Eye", "Yay", "fun", WordTheme.FAMILY, LearningAgeTier.EARLY, LearningAgeTier.MIDDLE, "Helps you see pictures and words."),
        LexiconEntry("play", "Play", "Ple", "fun", WordTheme.VALUES, LearningAgeTier.EARLY, LearningAgeTier.MIDDLE, "Laughing and running with friends."),
        LexiconEntry("run", "Run", "Ron", "fun", WordTheme.NATURE, LearningAgeTier.EARLY, LearningAgeTier.MIDDLE, "Moving fast on sunny paths."),
        LexiconEntry("sleep", "Sleep", "Slip", "star", WordTheme.FAMILY, LearningAgeTier.EARLY, LearningAgeTier.MIDDLE, "Resting peacefully at bedtime."),
        LexiconEntry("rice", "Rice", "Res", "food", WordTheme.MARKET, LearningAgeTier.EARLY, LearningAgeTier.OLDER, "Warm grain eaten together at family meals."),
        LexiconEntry("star", "Star", "Sta", "star", WordTheme.NATURE, LearningAgeTier.EARLY, LearningAgeTier.OLDER, "Twinkling light high above."),

        // MIDDLE (Ages 6-7) — story, school, market & Salone life
        LexiconEntry("chimp", "Chimpanzee", "Chinpanzi", "chimp", WordTheme.NATURE, LearningAgeTier.EARLY, LearningAgeTier.OLDER, "Clever ape living in Sierra Leone forests."),
        LexiconEntry("river", "Riverbank", "Wata-say", "river", WordTheme.NATURE, LearningAgeTier.MIDDLE, LearningAgeTier.OLDER, "Grassy edge beside a flowing river."),
        LexiconEntry("friend", "Friend", "Padi", "friend", WordTheme.VALUES, LearningAgeTier.EARLY, LearningAgeTier.OLDER, "Someone kind who plays and shares with you."),
        LexiconEntry("story", "Story", "Tori", "story", WordTheme.SCHOOL, LearningAgeTier.EARLY, LearningAgeTier.OLDER, "An exciting tale with a helpful lesson."),
        LexiconEntry("nature", "Forest", "Bush", "nature", WordTheme.NATURE, LearningAgeTier.MIDDLE, LearningAgeTier.OLDER, "Lush green trees and wild animals."),
        LexiconEntry("market", "Market", "Maket", "food", WordTheme.MARKET, LearningAgeTier.MIDDLE, LearningAgeTier.OLDER, "Busy place full of mangoes, rice, and smiles."),
        LexiconEntry("school", "School", "Skul", "school", WordTheme.SCHOOL, LearningAgeTier.MIDDLE, LearningAgeTier.OLDER, "Where teachers help children grow wise."),
        LexiconEntry("mango", "Mango", "Mango", "food", WordTheme.MARKET, LearningAgeTier.EARLY, LearningAgeTier.OLDER, "Sweet golden tropical fruit."),
        LexiconEntry("orange", "Orange", "Orinj", "food", WordTheme.MARKET, LearningAgeTier.MIDDLE, LearningAgeTier.OLDER, "Juicy round citrus fruit."),
        LexiconEntry("house", "House", "Os", "home", WordTheme.FAMILY, LearningAgeTier.MIDDLE, LearningAgeTier.OLDER, "Warm home where family gathers."),
        LexiconEntry("road", "Road", "Rod", "home", WordTheme.SALONE, LearningAgeTier.MIDDLE, LearningAgeTier.OLDER, "Path connecting homes and schools."),
        LexiconEntry("teacher", "Teacher", "Ticha", "school", WordTheme.SCHOOL, LearningAgeTier.MIDDLE, LearningAgeTier.OLDER, "Guides students with patience and care."),
        LexiconEntry("child", "Child", "Pikin", "family", WordTheme.FAMILY, LearningAgeTier.MIDDLE, LearningAgeTier.OLDER, "Young learner full of curiosity."),
        LexiconEntry("happy", "Happy", "Gladi", "smile", WordTheme.VALUES, LearningAgeTier.MIDDLE, LearningAgeTier.OLDER, "Joyful feeling inside your heart."),
        LexiconEntry("help", "Help", "Ep", "heart", WordTheme.VALUES, LearningAgeTier.MIDDLE, LearningAgeTier.OLDER, "Lending a hand when someone needs support."),
        LexiconEntry("listen", "Listen", "Lisen", "music", WordTheme.VALUES, LearningAgeTier.MIDDLE, LearningAgeTier.OLDER, "Paying close attention with your ears and heart."),
        LexiconEntry("kind", "Kind", "Kayn", "heart", WordTheme.VALUES, LearningAgeTier.MIDDLE, LearningAgeTier.OLDER, "Gentle, caring, and welcoming to others."),
        LexiconEntry("morning", "Morning", "Monin", "sun", WordTheme.NATURE, LearningAgeTier.MIDDLE, LearningAgeTier.OLDER, "Fresh start when the sun rises."),
        LexiconEntry("night", "Night", "Net", "star", WordTheme.NATURE, LearningAgeTier.MIDDLE, LearningAgeTier.OLDER, "Quiet sky full of stars and moonbeams."),
        LexiconEntry("fire", "Fire", "Faya", "pot", WordTheme.FAMILY, LearningAgeTier.MIDDLE, LearningAgeTier.OLDER, "Warm glow beneath the cooking pot."),
        LexiconEntry("music", "Music", "Myuzik", "music", WordTheme.SALONE, LearningAgeTier.MIDDLE, LearningAgeTier.OLDER, "Joyful rhythm and songs together."),
        LexiconEntry("drum", "Drum", "Drom", "music", WordTheme.SALONE, LearningAgeTier.MIDDLE, LearningAgeTier.OLDER, "Beat you tap to celebrate with friends."),
        LexiconEntry("bridge", "Bridge", "Brij", "river", WordTheme.SALONE, LearningAgeTier.MIDDLE, LearningAgeTier.OLDER, "Crossing safely over a stream."),
        LexiconEntry("garden", "Garden", "Gadin", "nature", WordTheme.MARKET, LearningAgeTier.MIDDLE, LearningAgeTier.OLDER, "Patch where tomatoes and greens grow."),
        LexiconEntry("basket", "Basket", "Baskit", "bag", WordTheme.MARKET, LearningAgeTier.MIDDLE, LearningAgeTier.OLDER, "Woven carrier for muffins and mangoes."),
        LexiconEntry("thank", "Thank you", "Tenki", "heart", WordTheme.VALUES, LearningAgeTier.EARLY, LearningAgeTier.OLDER, "Polite words showing gratitude."),
        LexiconEntry("hello", "Greetings", "Kushe", "smile", WordTheme.SALONE, LearningAgeTier.MIDDLE, LearningAgeTier.OLDER, "Warm Sierra Leone greeting to neighbors."),

        // OLDER (Ages 8+) — rich Sierra Leone heritage, values & academic terms
        LexiconEntry("salone", "Sierra Leone", "Salone", "salone", WordTheme.SALONE, LearningAgeTier.OLDER, LearningAgeTier.OLDER, "Our vibrant home on the West African coast."),
        LexiconEntry("freetown", "Freetown", "Friton", "home", WordTheme.SALONE, LearningAgeTier.OLDER, LearningAgeTier.OLDER, "Capital city by the ocean and green hills."),
        LexiconEntry("cotton", "Cotton Tree", "Koton-tri", "nature", WordTheme.SALONE, LearningAgeTier.OLDER, LearningAgeTier.OLDER, "Historic symbol of freedom and unity."),
        LexiconEntry("wisdom", "Wisdom", "Sabi", "book", WordTheme.VALUES, LearningAgeTier.OLDER, LearningAgeTier.OLDER, "Deep understanding used to help others."),
        LexiconEntry("honesty", "Honesty", "Tru-tok", "heart", WordTheme.VALUES, LearningAgeTier.OLDER, LearningAgeTier.OLDER, "Speaking the truth even when nervous."),
        LexiconEntry("community", "Community", "Kompin", "family", WordTheme.SALONE, LearningAgeTier.OLDER, LearningAgeTier.OLDER, "Neighbors and friends supporting one another."),
        LexiconEntry("respect", "Respect", "Rispek", "heart", WordTheme.VALUES, LearningAgeTier.OLDER, LearningAgeTier.OLDER, "Treating elders and classmates with honor."),
        LexiconEntry("courage", "Courage", "Korej", "star", WordTheme.VALUES, LearningAgeTier.OLDER, LearningAgeTier.OLDER, "Bravery to do the right thing calmly."),
        LexiconEntry("patience", "Patience", "Peshens", "heart", WordTheme.VALUES, LearningAgeTier.OLDER, LearningAgeTier.OLDER, "Waiting calmly and taking turns."),
        LexiconEntry("rainbow", "Rainbow", "Renbo", "star", WordTheme.NATURE, LearningAgeTier.OLDER, LearningAgeTier.OLDER, "Colorful arch after sunny rain."),
        LexiconEntry("mountain", "Mountain", "Mawntin", "nature", WordTheme.NATURE, LearningAgeTier.OLDER, LearningAgeTier.OLDER, "High green peak overlooking the coast."),
        LexiconEntry("harbor", "Harbor", "Aba", "river", WordTheme.SALONE, LearningAgeTier.OLDER, LearningAgeTier.OLDER, "Deep calm bay where boats rest safely."),
        LexiconEntry("library", "Library", "Laybri", "book", WordTheme.SCHOOL, LearningAgeTier.OLDER, LearningAgeTier.OLDER, "Room packed with books for curious minds."),
        LexiconEntry("science", "Science", "Sayens", "school", WordTheme.SCHOOL, LearningAgeTier.OLDER, LearningAgeTier.OLDER, "Asking questions and discovering how nature works."),
        LexiconEntry("teamwork", "Teamwork", "Timwok", "friend", WordTheme.VALUES, LearningAgeTier.OLDER, LearningAgeTier.OLDER, "Working together so everyone succeeds."),
        LexiconEntry("discover", "Discover", "Diskova", "star", WordTheme.SCHOOL, LearningAgeTier.OLDER, LearningAgeTier.OLDER, "Finding something wonderful for the first time."),
        LexiconEntry("together", "Together", "Tugeda", "family", WordTheme.VALUES, LearningAgeTier.OLDER, LearningAgeTier.OLDER, "Standing side by side with friends."),
        LexiconEntry("tomorrow", "Tomorrow", "Tumara", "sun", WordTheme.SALONE, LearningAgeTier.OLDER, LearningAgeTier.OLDER, "The bright new day ahead."),
        LexiconEntry("freedom", "Freedom", "Fridom", "bird", WordTheme.SALONE, LearningAgeTier.OLDER, LearningAgeTier.OLDER, "Soaring proudly with open wings."),
        LexiconEntry("celebrate", "Celebrate", "Selebret", "music", WordTheme.SALONE, LearningAgeTier.OLDER, LearningAgeTier.OLDER, "Sharing joy with music and laughter."),
    )

    private data class PhonicsSeed(
        val word: String,
        val clue: String,
        val pictureId: String,
        val minTier: LearningAgeTier,
        val maxTier: LearningAgeTier,
    )

    private val phonicsSeeds = listOf(
        // CVC & early patterns
        PhonicsSeed("SUN", "Bright warm star shining in the daytime sky!", "sun", LearningAgeTier.EARLY, LearningAgeTier.OLDER),
        PhonicsSeed("POT", "Anansi's magic clay container for wisdom and treats.", "pot", LearningAgeTier.EARLY, LearningAgeTier.MIDDLE),
        PhonicsSeed("FUN", "What reading stories and playing word games feels like!", "fun", LearningAgeTier.EARLY, LearningAgeTier.MIDDLE),
        PhonicsSeed("BAG", "Where you carry your storybooks to school.", "bag", LearningAgeTier.EARLY, LearningAgeTier.MIDDLE),
        PhonicsSeed("PET", "A friendly animal you care for at home.", "pet", LearningAgeTier.EARLY, LearningAgeTier.MIDDLE),
        PhonicsSeed("FIN", "Helps a fish swim smoothly through the river.", "fin", LearningAgeTier.EARLY, LearningAgeTier.MIDDLE),
        PhonicsSeed("MAT", "Woven mat where Aminata places golden fruit.", "home", LearningAgeTier.EARLY, LearningAgeTier.MIDDLE),
        PhonicsSeed("CUP", "Holds fresh cool water at breakfast.", "home", LearningAgeTier.EARLY, LearningAgeTier.EARLY),
        PhonicsSeed("HEN", "Farm bird that clucks in the morning yard.", "bird", LearningAgeTier.EARLY, LearningAgeTier.EARLY),
        PhonicsSeed("RUN", "What Ola loves to do on the sunny field!", "fun", LearningAgeTier.EARLY, LearningAgeTier.MIDDLE),
        PhonicsSeed("RED", "Bright color of Ola's sunlit football!", "fun", LearningAgeTier.EARLY, LearningAgeTier.MIDDLE),
        PhonicsSeed("TOP", "Highest branch where Samba spotted his friends.", "nature", LearningAgeTier.EARLY, LearningAgeTier.MIDDLE),
        // Middle & phonics blends
        PhonicsSeed("CAKE", "Sweet baked treat shared fairly with friends.", "food", LearningAgeTier.MIDDLE, LearningAgeTier.OLDER),
        PhonicsSeed("BONE", "Tasty prize the brown dog carried across the bridge.", "pet", LearningAgeTier.MIDDLE, LearningAgeTier.OLDER),
        PhonicsSeed("RAIN", "Cool drops watering mama's tomato garden.", "water", LearningAgeTier.MIDDLE, LearningAgeTier.OLDER),
        PhonicsSeed("GATE", "The brass door Leo unlocked with rhyming clues!", "school", LearningAgeTier.MIDDLE, LearningAgeTier.OLDER),
        PhonicsSeed("STAR", "Golden reward you earn for every right answer!", "star", LearningAgeTier.EARLY, LearningAgeTier.OLDER),
        PhonicsSeed("PATH", "Mossy forest trail leading through the woods.", "nature", LearningAgeTier.MIDDLE, LearningAgeTier.OLDER),
        PhonicsSeed("KIND", "Gentle word that made the magic pot shine!", "heart", LearningAgeTier.MIDDLE, LearningAgeTier.OLDER),
        PhonicsSeed("DRUM", "Happy rhythm beating at a village celebration.", "music", LearningAgeTier.MIDDLE, LearningAgeTier.OLDER),
        PhonicsSeed("MANGO", "Sweet golden fruit stacked in market baskets.", "food", LearningAgeTier.MIDDLE, LearningAgeTier.OLDER),
        PhonicsSeed("RIVER", "Sparkling stream crossed by sturdy stones.", "river", LearningAgeTier.MIDDLE, LearningAgeTier.OLDER),
        PhonicsSeed("SMILE", "Warm grin Mama Bintu shared from her porch.", "smile", LearningAgeTier.MIDDLE, LearningAgeTier.OLDER),
        // Older tier vocabulary
        PhonicsSeed("LANTERN", "Warm glowing light Mariatu carried at dusk.", "star", LearningAgeTier.OLDER, LearningAgeTier.OLDER),
        PhonicsSeed("GARDEN", "Sunny patch growing ripe red tomatoes.", "nature", LearningAgeTier.MIDDLE, LearningAgeTier.OLDER),
        PhonicsSeed("WISDOM", "Careful thinking that helps solve tricky problems.", "book", LearningAgeTier.OLDER, LearningAgeTier.OLDER),
        PhonicsSeed("COURAGE", "Staying calm and brave to help a woodland friend.", "heart", LearningAgeTier.OLDER, LearningAgeTier.OLDER),
        PhonicsSeed("HARBOR", "Calm coastal bay where fishing boats rest safely.", "river", LearningAgeTier.OLDER, LearningAgeTier.OLDER),
        PhonicsSeed("FREETOWN", "Vibrant coastal capital surrounded by green hills.", "home", LearningAgeTier.OLDER, LearningAgeTier.OLDER),
        PhonicsSeed("TEAMWORK", "Working happily together on the pitch and in class.", "friend", LearningAgeTier.OLDER, LearningAgeTier.OLDER),
        PhonicsSeed("DISCOVER", "Finding wonderful new words inside every storybook.", "book", LearningAgeTier.OLDER, LearningAgeTier.OLDER),
    )

    fun entriesForTier(tier: LearningAgeTier): List<LexiconEntry> =
        lexicon.filter { entry ->
            entry.minTier.ordinal <= tier.ordinal && entry.maxTier.ordinal >= tier.ordinal
        }.ifEmpty { lexicon }

    fun buildWordMatchRound(
        tier: LearningAgeTier,
        roundSeed: Int,
        themeFilter: WordTheme? = null,
    ): List<LexiconEntry> {
        val pool = entriesForTier(tier).let { list ->
            if (themeFilter != null) list.filter { it.theme == themeFilter }.ifEmpty { list } else list
        }
        val count = tier.matchPairCount.coerceAtMost(pool.size)
        if (roundSeed == 0 && themeFilter == null) {
            // Deterministic inviting starter set on very first open, varied by age tier
            val priorityIds = when (tier) {
                LearningAgeTier.EARLY -> listOf("sun", "book", "mama", "dog", "fish")
                LearningAgeTier.MIDDLE -> listOf("chimp", "river", "friend", "story", "book", "smile")
                LearningAgeTier.OLDER -> listOf("salone", "wisdom", "honesty", "community", "courage", "teamwork", "library")
            }
            val prioritized = priorityIds.mapNotNull { id -> pool.firstOrNull { it.id == id } }
            val remainder = pool.filterNot { it in prioritized }.take((count - prioritized.size).coerceAtLeast(0))
            return (prioritized + remainder).take(count)
        }
        val rng = Random(roundSeed * 7919 + tier.ordinal * 131 + (themeFilter?.ordinal ?: 0))
        return pool.shuffled(rng).take(count)
    }

    fun buildKrioQuizQuestion(
        tier: LearningAgeTier,
        questionIndex: Int,
        roundSeed: Int,
    ): GeneratedKrioQuizItem {
        val pool = entriesForTier(tier)
        val rng = Random(questionIndex * 104729L + roundSeed * 3571L + tier.ordinal * 97L)
        val orderedPool = if (roundSeed == 0 && questionIndex < pool.size) pool else pool.shuffled(rng)
        val target = orderedPool[questionIndex % orderedPool.size]
        val askKrioToEnglish = if (questionIndex == 0 && roundSeed == 0) {
            true
        } else {
            rng.nextBoolean()
        }
        val distractorCount = (tier.quizChoiceCount - 1).coerceAtLeast(2)
        val distractors = pool
            .filter { it.id != target.id }
            .shuffled(rng)
            .take(distractorCount)
            .map { if (askKrioToEnglish) it.english else it.krio }
            .distinct()

        val correct = if (askKrioToEnglish) target.english else target.krio
        val options = (listOf(correct) + distractors).distinct().shuffled(rng)

        return GeneratedKrioQuizItem(
            id = "${target.id}_${questionIndex}_$roundSeed",
            askKrioToEnglish = askKrioToEnglish,
            promptWord = if (askKrioToEnglish) target.krio else target.english,
            promptHelper = target.hint,
            correctAnswer = correct,
            options = options,
            pictureId = target.pictureId,
            themeLabel = "${target.theme.label} · ${tier.shortLabel}",
        )
    }

    /**
     * Collects rich words that the child will touch inside the storybooks (highlight words,
     * answer words, and longer story nouns/verbs), tailored to [tier] and prioritized by
     * [touchedStoryIds] (the story currently being read or recently opened).
     */
    fun extractStoryTouchedWords(
        allStories: List<MoeStory>,
        touchedStoryIds: List<String>,
        tier: LearningAgeTier,
    ): List<Pair<String, String>> {
        val touchedSet = touchedStoryIds.toSet()
        val orderedStories = allStories.sortedByDescending { it.id in touchedSet }
        val minWordLen = when (tier) {
            LearningAgeTier.EARLY -> 3
            LearningAgeTier.MIDDLE -> 4
            LearningAgeTier.OLDER -> 5
        }
        val maxWordLen = when (tier) {
            LearningAgeTier.EARLY -> 5
            LearningAgeTier.MIDDLE -> 8
            LearningAgeTier.OLDER -> 12
        }

        val seen = HashSet<String>()
        val results = mutableListOf<Pair<String, String>>()

        fun addCandidate(word: String, storyTitle: String) {
            val clean = word.trim().filter { it.isLetter() }.uppercase()
            if (clean.length in minWordLen..maxWordLen && seen.add(clean)) {
                results += clean to storyTitle
            }
        }

        orderedStories.forEach { story ->
            story.pages.forEach { page ->
                addCandidate(page.highlightWord, story.title)
                addCandidate(page.answerWord, story.title)
                Regex("[A-Za-z]{$minWordLen,$maxWordLen}").findAll(page.text).forEach { m ->
                    val candidate = m.value
                    // Skip ultra-common glue words so story challenges spotlight meaningful words
                    val lower = candidate.lowercase()
                    if (lower !in STOP_WORDS) {
                        addCandidate(candidate, story.title)
                    }
                }
            }
        }
        return results
    }

    fun buildSpellingDeck(
        tier: LearningAgeTier,
        practiceSpellingWords: Set<String>,
        allStories: List<MoeStory>,
        touchedStoryIds: List<String>,
        storyWordsOnly: Boolean,
        roundSeed: Int,
    ): List<GeneratedSpellingItem> {
        val rng = Random(roundSeed * 4999L + tier.ordinal * 211L)

        // 1. Words the child personally tapped while stuck in reading
        val tappedItems = practiceSpellingWords
            .sorted()
            .mapNotNull { raw ->
                buildPuzzleFromWord(
                    rawWord = raw,
                    clue = "You tapped this word while reading! Pick the missing letter.",
                    pictureId = "book",
                    origin = SpellingOrigin.TAPPED_IN_STORY,
                    storyTitle = null,
                    slotVariation = roundSeed,
                )
            }

        // 2. Words the child will encounter/touch inside stories (prioritizing recent/current stories)
        val storyWordPairs = extractStoryTouchedWords(
            allStories = allStories,
            touchedStoryIds = touchedStoryIds,
            tier = tier,
        )
        val sampledStoryPairs = if (roundSeed == 0) {
            storyWordPairs.take(12)
        } else {
            storyWordPairs.shuffled(rng).take(14)
        }
        val featuredStoryItems = sampledStoryPairs
            .filterNot { (word, _) -> word.lowercase() in practiceSpellingWords }
            .mapNotNull { (word, storyTitle) ->
                buildPuzzleFromWord(
                    rawWord = word,
                    clue = "You'll touch this word in \"$storyTitle\" — complete its spelling!",
                    pictureId = guessPictureForWord(word),
                    origin = SpellingOrigin.FEATURED_IN_STORY,
                    storyTitle = storyTitle,
                    slotVariation = roundSeed,
                )
            }

        if (storyWordsOnly) {
            val combinedStory = tappedItems + featuredStoryItems
            return if (combinedStory.isNotEmpty()) {
                combinedStory
            } else {
                buildProceduralPhonicsItems(tier, roundSeed)
            }
        }

        // 3. Age-tailored phonics & Salone vocabulary mix
        val phonicsItems = buildProceduralPhonicsItems(tier, roundSeed)

        return if (roundSeed == 0) {
            // Keep starter SUN card first on initial open for instant clarity, followed by tapped & story words
            val firstAnchor = phonicsItems.firstOrNull { it.fullWord == "SUN" } ?: phonicsItems.first()
            val interleaved = buildList {
                add(firstAnchor)
                addAll(tappedItems)
                val maxZip = maxOf(featuredStoryItems.size, phonicsItems.size)
                for (i in 0 until maxZip) {
                    if (i < featuredStoryItems.size) add(featuredStoryItems[i])
                    if (i < phonicsItems.size && phonicsItems[i] != firstAnchor) add(phonicsItems[i])
                }
            }
            interleaved.distinctBy { it.fullWord }
        } else {
            (tappedItems + featuredStoryItems + phonicsItems)
                .distinctBy { it.fullWord }
                .shuffled(rng)
        }
    }

    private fun buildProceduralPhonicsItems(
        tier: LearningAgeTier,
        roundSeed: Int,
    ): List<GeneratedSpellingItem> {
        val tierSeeds = phonicsSeeds.filter { seed ->
            seed.minTier.ordinal <= tier.ordinal && seed.maxTier.ordinal >= tier.ordinal
        }.ifEmpty { phonicsSeeds }

        val dynamicWordFamilies = when (tier) {
            LearningAgeTier.EARLY -> listOf(
                PhonicsSeed("CAT", "Soft purring pet (Pus in Krio).", "pet", LearningAgeTier.EARLY, LearningAgeTier.MIDDLE),
                PhonicsSeed("BAT", "Flies softly in the cool dusk sky.", "bird", LearningAgeTier.EARLY, LearningAgeTier.MIDDLE),
                PhonicsSeed("HAT", "Keeps the bright afternoon sun off your head.", "sun", LearningAgeTier.EARLY, LearningAgeTier.MIDDLE),
                PhonicsSeed("MOP", "Helps tidy spills in the kitchen.", "home", LearningAgeTier.EARLY, LearningAgeTier.MIDDLE),
                PhonicsSeed("HOP", "Jump cleanly from stone to stone!", "fun", LearningAgeTier.EARLY, LearningAgeTier.MIDDLE),
                PhonicsSeed("PEN", "Writes neat letters in your notebook.", "school", LearningAgeTier.EARLY, LearningAgeTier.MIDDLE),
            )
            LearningAgeTier.MIDDLE -> listOf(
                PhonicsSeed("LAKE", "Calm blue water surrounded by trees.", "river", LearningAgeTier.MIDDLE, LearningAgeTier.OLDER),
                PhonicsSeed("SONG", "Cheerful tune friends sing together.", "music", LearningAgeTier.MIDDLE, LearningAgeTier.OLDER),
                PhonicsSeed("TREE", "Tall leafy shelter for woodland birds.", "nature", LearningAgeTier.MIDDLE, LearningAgeTier.OLDER),
                PhonicsSeed("BOOK", "A door to adventures near and far.", "book", LearningAgeTier.MIDDLE, LearningAgeTier.OLDER),
                PhonicsSeed("CARE", "Looking out kindly for friends and pets.", "heart", LearningAgeTier.MIDDLE, LearningAgeTier.OLDER),
                PhonicsSeed("GOLD", "Warm sunset shimmer over the hills.", "star", LearningAgeTier.MIDDLE, LearningAgeTier.OLDER),
            )
            LearningAgeTier.OLDER -> listOf(
                PhonicsSeed("BRIGHT", "Shining clearly like a morning sunbeam.", "sun", LearningAgeTier.OLDER, LearningAgeTier.OLDER),
                PhonicsSeed("SHARING", "Dividing muffins fairly among every friend.", "heart", LearningAgeTier.OLDER, LearningAgeTier.OLDER),
                PhonicsSeed("FOREST", "Lush green canopy protecting shy wildlife.", "nature", LearningAgeTier.OLDER, LearningAgeTier.OLDER),
                PhonicsSeed("FRIENDLY", "Welcoming new classmates with a big Kushe!", "friend", LearningAgeTier.OLDER, LearningAgeTier.OLDER),
                PhonicsSeed("STORYBOOK", "Illustrated pages packed with lessons and audio.", "book", LearningAgeTier.OLDER, LearningAgeTier.OLDER),
                PhonicsSeed("SUNLIGHT", "Golden rays warming the courtyard.", "sun", LearningAgeTier.OLDER, LearningAgeTier.OLDER),
            )
        }

        val combined = tierSeeds + dynamicWordFamilies
        val rng = Random(roundSeed * 3137L + tier.ordinal * 41L)
        val ordered = if (roundSeed == 0) combined else combined.shuffled(rng)
        return ordered.mapNotNull { seed ->
            buildPuzzleFromWord(
                rawWord = seed.word,
                clue = seed.clue,
                pictureId = seed.pictureId,
                origin = SpellingOrigin.PHONICS_MIX,
                storyTitle = null,
                slotVariation = roundSeed,
            )
        }
    }

    fun buildPuzzleFromWord(
        rawWord: String,
        clue: String,
        pictureId: String,
        origin: SpellingOrigin,
        storyTitle: String? = null,
        slotVariation: Int = 0,
    ): GeneratedSpellingItem? {
        val upper = rawWord.trim().filter { it.isLetter() }.uppercase()
        if (upper.length < 2) return null

        val vowels = setOf('A', 'E', 'I', 'O', 'U')
        val candidateIndices = (1 until upper.lastIndex).filter { upper[it] in vowels }
            .ifEmpty { (1 until upper.length).filter { upper[it] in vowels } }
            .ifEmpty { (0 until upper.length).filter { upper[it] in vowels } }
            .ifEmpty { listOf(upper.length / 2) }

        val targetIdx = candidateIndices[slotVariation.coerceAtLeast(0) % candidateIndices.size]
        return GeneratedSpellingItem(
            id = "${origin.name.lowercase()}_${upper.lowercase()}_$targetIdx",
            prefix = upper.substring(0, targetIdx),
            missingLetter = upper[targetIdx].toString(),
            suffix = upper.substring(targetIdx + 1),
            fullWord = upper,
            clue = clue,
            pictureId = pictureId,
            origin = origin,
            storyTitle = storyTitle,
        )
    }

    private fun guessPictureForWord(word: String): String {
        val lower = word.lowercase()
        return when {
            "sun" in lower || "bright" in lower || "morning" in lower -> "sun"
            "water" in lower || "river" in lower || "rain" in lower || "stream" in lower || "fish" in lower -> "river"
            "tree" in lower || "forest" in lower || "garden" in lower || "leaf" in lower || "vine" in lower -> "nature"
            "book" in lower || "story" in lower || "library" in lower || "read" in lower -> "book"
            "friend" in lower || "family" in lower || "share" in lower || "kind" in lower -> "friend"
            "mango" in lower || "muffin" in lower || "tomato" in lower || "orange" in lower -> "food"
            "music" in lower || "rhythm" in lower || "song" in lower || "drum" in lower -> "music"
            "dog" in lower || "chimp" in lower || "pangolin" in lower || "bird" in lower -> "pet"
            "pot" in lower -> "pot"
            "bag" in lower || "basket" in lower -> "bag"
            else -> "story"
        }
    }

    private val STOP_WORDS = setOf(
        "the", "and", "that", "this", "with", "from", "into", "over", "then", "they",
        "their", "were", "when", "what", "which", "your", "have", "more", "some", "each",
        "back", "down", "near", "onto", "until", "one", "two", "three", "four", "five",
    )
}
