package com.example.data

import kotlin.random.Random

data class MediaDetectiveClue(
    val id: String,
    val title: String,
    val lesson: String,
    val secretTip: String,
    val quizQuestion: String,
    val choices: List<String>,
    val correctChoice: String,
    val minTier: LearningAgeTier = LearningAgeTier.EARLY,
    val krioTip: String,
)

data class MathSprintProblem(
    val id: String,
    val storyTitle: String,
    val question: String,
    val pictureId: String,
    val options: List<String>,
    val correctAnswer: String,
    val explanation: String,
    val tierLabel: String,
)

data class PhonicsFlashcard(
    val id: String,
    val english: String,
    val krio: String,
    val syllables: String,
    val englishSayIt: String,
    val krioSayIt: String,
    val exampleSentence: String,
    val pictureId: String,
)

data class OfflineWordPack(
    val id: String,
    val title: String,
    val subtitle: String,
    val sizeLabel: String,
    val minTier: LearningAgeTier,
    val accentPictureId: String,
    val cards: List<PhonicsFlashcard>,
)

data class PronunciationTip(
    val syllables: String,
    val englishGuide: String,
    val krioGuide: String,
    val spokenPrompt: String,
)

object MoeLearningExtrasEngine {

    val mediaDetectiveClues: List<MediaDetectiveClue> = listOf(
        MediaDetectiveClue(
            id = "mil_private_info",
            title = "Keep Private Info Safe",
            lesson = "Never type your home address, school name, or phone number into unknown websites or pop-ups. Real learning games don't ask for secrets!",
            secretTip = "Think of your home address like a treasure key—only share it with Mum, Dad, or your teacher!",
            quizQuestion = "A bright pop-up says 'Enter your home address to win a toy!' What should you do?",
            choices = listOf("Close it and tell a parent", "Type your address", "Share it in chat"),
            correctChoice = "Close it and tell a parent",
            minTier = LearningAgeTier.EARLY,
            krioTip = "No gi yu os adres to pipul we yu no sabi. Aks Mama or Papa fos!",
        ),
        MediaDetectiveClue(
            id = "mil_ask_download",
            title = "Ask Before Downloading",
            lesson = "Before installing a new app or tapping unfamiliar links, check with a parent or teacher first so your device stays safe.",
            secretTip = "Unknown links can carry tricks! Pause like Detective Owl and ask a grown-up first.",
            quizQuestion = "You see a new game link from someone you don't know. What is the safest move?",
            choices = listOf("Ask a trusted adult first", "Tap it right away", "Send it to everyone"),
            correctChoice = "Ask a trusted adult first",
            minTier = LearningAgeTier.EARLY,
            krioTip = "Fos bifo yu pres nyu link, kol ticha or mama fɔ luk am.",
        ),
        MediaDetectiveClue(
            id = "mil_true_story",
            title = "Check If a Story Is True",
            lesson = "Media Detectives check who wrote a message and ask: 'Is there proof, or is someone just trying to trick me into clicking?'",
            secretTip = "If a headline sounds too wild to be real, double-check in a real storybook or ask a trusted adult!",
            quizQuestion = "A message claims elephants can fly to the moon tomorrow. How do you check?",
            choices = listOf("Verify with trusted books or adults", "Believe every headline", "Guess and share"),
            correctChoice = "Verify with trusted books or adults",
            minTier = LearningAgeTier.EARLY,
            krioTip = "Evri nyus we luk tu big, chek am wit buk or big pipul.",
        ),
        MediaDetectiveClue(
            id = "mil_strong_password",
            title = "Guard Your PIN & Password",
            lesson = "Your family PIN and passwords protect your books and phone. Never share them with friends at the playground or online.",
            secretTip = "A secret PIN stays inside your head—only you and your parent should know it!",
            quizQuestion = "A classmate asks for your parent's Mobile Money PIN to play a game. What do you do?",
            choices = listOf("Say no and tell your parent", "Tell them quietly", "Write it on the board"),
            correctChoice = "Say no and tell your parent",
            minTier = LearningAgeTier.EARLY,
            krioTip = "No gi yu PIN to nobodi! Kip am sef na yu os.",
        ),
        MediaDetectiveClue(
            id = "mil_kind_messages",
            title = "Be Kind in Messages",
            lesson = "Real words on a screen reach real feelings. Always send messages you would be proud to say out loud in class.",
            secretTip = "Before sending any message, ask: 'Is it true, is it helpful, and is it kind?'",
            quizQuestion = "Someone sends a mean joke about a friend in a group message. What is best?",
            choices = listOf("Do not forward it and tell an adult", "Laugh and forward it", "Send a meaner reply"),
            correctChoice = "Do not forward it and tell an adult",
            minTier = LearningAgeTier.EARLY,
            krioTip = "Tok swit wɔd to yu padi dem, no fɔwɔd bad tok.",
        ),
        MediaDetectiveClue(
            id = "mil_free_recharge",
            title = "Spot Fake 'Free Credit' Tricks",
            lesson = "In Sierra Leone, scammers sometimes send texts promising 'Free data!' or 'Free mobile credit!' if you click a strange link.",
            secretTip = "Real mobile companies never ask kids to forward secret codes to strangers!",
            quizQuestion = "A text says 'Forward this to 10 people for free data right now!' What is it?",
            choices = listOf("Likely a trick—ignore and show a parent", "Guaranteed free credit", "Homework from school"),
            correctChoice = "Likely a trick—ignore and show a parent",
            minTier = LearningAgeTier.MIDDLE,
            krioTip = "Tek tɛm wit 'fri kredit' mesɛj! Sho am to Papa or Mama.",
        ),
        MediaDetectiveClue(
            id = "mil_photo_permission",
            title = "Ask Before Sharing Photos",
            lesson = "Always ask permission before taking or sending a photo of your friend, brother, sister, or school uniform.",
            secretTip = "Respecting privacy makes everyone in your community feel safe and respected!",
            quizQuestion = "You took a funny photo of your cousin. What should you do before posting it?",
            choices = listOf("Ask your cousin and parent first", "Post it right away", "Send it to strangers"),
            correctChoice = "Ask your cousin and parent first",
            minTier = LearningAgeTier.MIDDLE,
            krioTip = "Aks yu padi bifo yu sen dem pɔchɔ na fon.",
        ),
        MediaDetectiveClue(
            id = "mil_edited_pictures",
            title = "Look Closely at Edited Photos",
            lesson = "Apps can change colors, add stickers, or paste fake things into photos. Don't trust a wild picture without checking who shared it.",
            secretTip = "Zoom in for clues: weird shadows or blurry edges can mean a photo was edited!",
            quizQuestion = "You see a photo of a giant mango bigger than a house in Freetown. What could it be?",
            choices = listOf("An edited or pretend image", "A real world-record photo", "Proof aliens exist"),
            correctChoice = "An edited or pretend image",
            minTier = LearningAgeTier.MIDDLE,
            krioTip = "Sɔm pɔchɔ den dɔn chenj am wit ap. Luk am gud!",
        ),
        MediaDetectiveClue(
            id = "mil_screen_break",
            title = "Rest Your Eyes & Body",
            lesson = "Healthy Media Detectives take breaks when their timer rings—stretching, drinking clean water, and playing outside with friends.",
            secretTip = "Screens are great tools, and real sunshine, football, and sleep keep your brain sharp!",
            quizQuestion = "Your daily bedtime reading timer chimes. What should a smart explorer do?",
            choices = listOf("Finish the page and rest for the night", "Hide the phone under the pillow", "Keep playing all night"),
            correctChoice = "Finish the page and rest for the night",
            minTier = LearningAgeTier.EARLY,
            krioTip = "Wɛn tɛm don rich fɔ slip, lɛk yu ay rɛst gud.",
        ),
        MediaDetectiveClue(
            id = "mil_voice_note_check",
            title = "Check Who Sent the Voice Note",
            lesson = "Forwarding scary voice notes without knowing the source can worry the whole community. Check with a parent or official radio first.",
            secretTip = "A trusted voice on SLBC or from your teacher is safer than an unknown forwarded rumor!",
            quizQuestion = "A forwarded voice note says school is cancelled tomorrow with no teacher name. What do you do?",
            choices = listOf("Check with the school or a parent", "Tell everyone to stay home", "Delete your homework"),
            correctChoice = "Check with the school or a parent",
            minTier = LearningAgeTier.OLDER,
            krioTip = "No biliv ɔl fɔwɔd vɔys not—aks ticha or big pipul fɔ tru nyus.",
        ),
        MediaDetectiveClue(
            id = "mil_ad_vs_fact",
            title = "Spot Ads vs Real Information",
            lesson = "Bright videos sometimes look like helpful news, but they are really advertisements trying to make people buy something.",
            secretTip = "Look for tiny words like 'Sponsored' or 'Buy Now'—that's a clue someone is selling something!",
            quizQuestion = "A video says 'This one soda makes you pass every exam!' What is it probably?",
            choices = listOf("An advertisement trying to sell drinks", "A true science rule", "A message from your teacher"),
            correctChoice = "An advertisement trying to sell drinks",
            minTier = LearningAgeTier.OLDER,
            krioTip = "Sɔm vidio na advat—dɛn jɔs want mek pipul bay tin.",
        ),
        MediaDetectiveClue(
            id = "mil_stranger_chat",
            title = "Online Strangers Stay Outside",
            lesson = "Even if someone online uses a kid photo or knows your favorite football team, they might not be who they claim.",
            secretTip = "Never meet someone you only talked to online, and tell a parent if a stranger messages you.",
            quizQuestion = "An unknown player asks to meet you at the market after school. What do you do?",
            choices = listOf("Say no and tell a trusted adult immediately", "Go alone to say hi", "Give them your school name"),
            correctChoice = "Say no and tell a trusted adult immediately",
            minTier = LearningAgeTier.OLDER,
            krioTip = "No mit strenja we yu no sabi! Tɛl Mama or Papa kwik.",
        ),
    )

    fun cluesForTier(
        tier: LearningAgeTier,
        roundSeed: Int = 0,
    ): List<MediaDetectiveClue> {
        val eligible = mediaDetectiveClues.filter { it.minTier.ordinal <= tier.ordinal }
            .ifEmpty { mediaDetectiveClues }
        return if (roundSeed == 0) {
            eligible
        } else {
            eligible.shuffled(Random(roundSeed * 919 + tier.ordinal * 37))
        }
    }

    fun buildMathSprintProblem(
        tier: LearningAgeTier,
        problemIndex: Int,
        roundSeed: Int,
    ): MathSprintProblem {
        val rng = Random(problemIndex * 4219L + roundSeed * 1597L + tier.ordinal * 113L)
        val template = (problemIndex + roundSeed) % when (tier) {
            LearningAgeTier.EARLY -> 4
            LearningAgeTier.MIDDLE -> 5
            LearningAgeTier.OLDER -> 5
        }

        val (storyTitle, question, correctInt, unit, pictureId, explanation) = when (tier) {
            LearningAgeTier.EARLY -> when (template) {
                0 -> {
                    val a = rng.nextInt(1, 5)
                    val b = rng.nextInt(1, 5)
                    MathRaw("Ola & the Ball", "Ola found $a balls in the grass and $b more near the tree. How many balls altogether?", a + b, "balls", "fun", "$a + $b = ${a + b} balls!")
                }
                1 -> {
                    val total = rng.nextInt(4, 9)
                    val eaten = rng.nextInt(1, total - 1)
                    MathRaw("Market Mangoes", "Aminata had $total sweet mangoes and shared $eaten with her friend. How many are left?", total - eaten, "mangoes", "food", "$total - $eaten = ${total - eaten} mangoes left!")
                }
                2 -> {
                    val a = rng.nextInt(2, 6)
                    val b = rng.nextInt(1, 4)
                    MathRaw("Storybook Shelf", "There are $a books on the top mat and $b books on the basket. Count them all!", a + b, "books", "book", "$a + $b = ${a + b} books!")
                }
                else -> {
                    val birds = rng.nextInt(3, 8)
                    val flew = rng.nextInt(1, birds)
                    MathRaw("Cotton Tree Birds", "$birds birds sang in the tree. $flew flew away. How many stayed?", birds - flew, "birds", "bird", "$birds - $flew = ${birds - flew} birds still singing!")
                }
            }
            LearningAgeTier.MIDDLE -> when (template) {
                0 -> {
                    val friends = listOf(2, 3, 4).random(rng)
                    val perFriend = rng.nextInt(2, 6)
                    val total = friends * perFriend
                    MathRaw("Bakery Fractions", "Mama Bintu baked $total warm muffins to share equally among $friends friends. How many each?", perFriend, "muffins", "food", "$total ÷ $friends = $perFriend muffins for each friend!")
                }
                1 -> {
                    val a = rng.nextInt(6, 18)
                    val b = rng.nextInt(4, 13)
                    MathRaw("Market Counting", "One basket holds $a tomatoes and another holds $b tomatoes. How many in total?", a + b, "tomatoes", "food", "$a + $b = ${a + b} tomatoes!")
                }
                2 -> {
                    val pages = rng.nextInt(12, 24)
                    val read = rng.nextInt(4, pages - 2)
                    MathRaw("Evening Reading", "Your storybook has $pages pages. You already read $read pages. How many left to finish?", pages - read, "pages", "story", "$pages - $read = ${pages - read} pages left!")
                }
                3 -> {
                    val groups = rng.nextInt(2, 5)
                    val each = rng.nextInt(2, 6)
                    MathRaw("Fishing Boats", "There are $groups canoes at the riverbank with $each fish in each canoe. How many fish altogether?", groups * each, "fish", "fin", "$groups × $each = ${groups * each} fish!")
                }
                else -> {
                    val morning = rng.nextInt(10, 20)
                    val afternoon = rng.nextInt(5, 16)
                    MathRaw("Star Challenge", "You earned $morning stars in the morning and $afternoon stars after school. Total stars?", morning + afternoon, "stars", "star", "$morning + $afternoon = ${morning + afternoon} stars!")
                }
            }
            LearningAgeTier.OLDER -> when (template) {
                0 -> {
                    val price = listOf(5, 8, 10, 12, 15).random(rng)
                    val qty = rng.nextInt(3, 7)
                    MathRaw("Freetown Bookstall", "One exercise book costs SLE $price. How much do $qty books cost altogether?", price * qty, "SLE", "book", "$price × $qty = SLE ${price * qty}!")
                }
                1 -> {
                    val paid = listOf(50, 80, 100).random(rng)
                    val spent = rng.nextInt(18, paid - 8)
                    MathRaw("Market Change", "Papa paid SLE $paid for rice and fruit costing SLE $spent. How much change should he get?", paid - spent, "SLE", "food", "$paid - $spent = SLE ${paid - spent} change!")
                }
                2 -> {
                    val total = listOf(24, 30, 36, 48).random(rng)
                    val denom = listOf(2, 3, 4, 6).random(rng)
                    MathRaw("Fair Sharing Fractions", "What is 1/$denom of $total mangoes shared equally in class?", total / denom, "mangoes", "food", "$total ÷ $denom = ${total / denom} mangoes!")
                }
                3 -> {
                    val minsPerDay = listOf(15, 20, 25, 30).random(rng)
                    val days = rng.nextInt(4, 8)
                    MathRaw("Reading Streak Math", "If Aminata reads $minsPerDay minutes every day for $days days, how many total minutes?", minsPerDay * days, "min", "sun", "$minsPerDay × $days = ${minsPerDay * days} minutes!")
                }
                else -> {
                    val a = rng.nextInt(25, 65)
                    val b = rng.nextInt(18, 45)
                    MathRaw("Library Count", "The school library had $a Krio books and received $b new books. How many now?", a + b, "books", "school", "$a + $b = ${a + b} books!")
                }
            }
        }

        val correctStr = if (unit == "SLE") "SLE $correctInt" else "$correctInt $unit"
        val distractors = buildSet {
            var guard = 0
            while (size < 3 && guard < 25) {
                guard++
                val delta = listOf(-4, -3, -2, -1, 1, 2, 3, 4, 5).random(rng)
                val wrongVal = (correctInt + delta).coerceAtLeast(0)
                if (wrongVal != correctInt) {
                    add(if (unit == "SLE") "SLE $wrongVal" else "$wrongVal $unit")
                }
            }
        }
        val options = (listOf(correctStr) + distractors).distinct().shuffled(rng)

        return MathSprintProblem(
            id = "math_${tier.name.lowercase()}_${problemIndex}_$roundSeed",
            storyTitle = storyTitle,
            question = question,
            pictureId = pictureId,
            options = options,
            correctAnswer = correctStr,
            explanation = explanation,
            tierLabel = "${tier.shortLabel} · Story Math",
        )
    }

    private data class MathRaw(
        val title: String,
        val question: String,
        val answer: Int,
        val unit: String,
        val pictureId: String,
        val explanation: String,
    )

    val wordPacks: List<OfflineWordPack> = listOf(
        OfflineWordPack(
            id = "pack_krio_greetings",
            title = "Krio Greetings & Family",
            subtitle = "Essential everyday family words with slow Krio & English audio tips.",
            sizeLabel = "0.1 MB",
            minTier = LearningAgeTier.EARLY,
            accentPictureId = "family",
            cards = listOf(
                PhonicsFlashcard("pk_kushe", "Greetings / Hello", "Kushe", "Ku-she", "gree-tingz", "KOO-shay", "Kushe, Mama! How are you today?", "smile"),
                PhonicsFlashcard("pk_tenki", "Thank you", "Tenki", "Ten-ki", "thank yoo", "TEN-kee", "Tenki for sharing your storybook!", "heart"),
                PhonicsFlashcard("pk_padi", "Friend", "Padi", "Pa-di", "frend", "PAH-dee", "My padi plays football with me.", "friend"),
                PhonicsFlashcard("pk_pikin", "Child", "Pikin", "Pi-kin", "chyld", "pee-KEEN", "Every pikin loves a bright story.", "family"),
                PhonicsFlashcard("pk_gladi", "Happy", "Gladi", "Gla-di", "HAP-ee", "GLAH-dee", "I feel gladi when I earn a star!", "star"),
            ),
        ),
        OfflineWordPack(
            id = "pack_salone_market",
            title = "Salone Market & Food",
            subtitle = "Mangoes, rice, baskets, and counting phrases for market day.",
            sizeLabel = "0.1 MB",
            minTier = LearningAgeTier.EARLY,
            accentPictureId = "food",
            cards = listOf(
                PhonicsFlashcard("pm_maket", "Market", "Maket", "Ma-ket", "MAR-kit", "MAH-ket", "We bought fresh tomatoes at the maket.", "food"),
                PhonicsFlashcard("pm_res", "Rice", "Res", "Res", "rys", "rehs", "Warm res tastes best with family.", "food"),
                PhonicsFlashcard("pm_mango", "Mango", "Mango", "Man-go", "MAN-goh", "MAHN-go", "Sweet yellow mango from the tree.", "food"),
                PhonicsFlashcard("pm_baskit", "Basket", "Baskit", "Bas-kit", "BAS-kit", "BAHS-keet", "Fill the baskit with ripe oranges.", "bag"),
                PhonicsFlashcard("pm_wata", "Water", "Wata", "Wa-ta", "WAW-ter", "WAH-tah", "Drink clean cool wata after running.", "water"),
            ),
        ),
        OfflineWordPack(
            id = "pack_phonics_vowels",
            title = "Short Vowel Phonics Deck",
            subtitle = "Easy blending cards that boost spelling speed for early readers.",
            sizeLabel = "0.1 MB",
            minTier = LearningAgeTier.EARLY,
            accentPictureId = "book",
            cards = listOf(
                PhonicsFlashcard("pv_sun", "Sun", "San", "S-U-N", "suhn", "sahn", "The warm sun shines over the hills.", "sun"),
                PhonicsFlashcard("pv_pot", "Pot", "Pot", "P-O-T", "paht", "pawt", "Anansi kept wisdom inside a clay pot.", "pot"),
                PhonicsFlashcard("pv_bag", "Bag", "Bag", "B-A-G", "bag", "bahg", "Pack your notebook in your school bag.", "bag"),
                PhonicsFlashcard("pv_fin", "Fin", "Fin", "F-I-N", "fin", "feen", "The silver fish uses its fin to steer.", "fin"),
                PhonicsFlashcard("pv_hen", "Hen", "Fowl", "H-E-N", "hen", "fow-ul", "The morning hen wakes the courtyard.", "bird"),
            ),
        ),
        OfflineWordPack(
            id = "pack_forest_wildlife",
            title = "Salone Forest & Animals",
            subtitle = "Nature words inspired by Gola Rainforest and riverbank tales.",
            sizeLabel = "0.1 MB",
            minTier = LearningAgeTier.MIDDLE,
            accentPictureId = "nature",
            cards = listOf(
                PhonicsFlashcard("pw_chimp", "Chimpanzee", "Chinpanzi", "Chin-pan-zi", "chim-pan-ZEE", "cheen-pahn-ZEE", "Samba listened to the forest birds.", "chimp"),
                PhonicsFlashcard("pw_river", "Riverbank", "Wata-say", "Wa-ta-say", "RIV-er-bank", "WAH-tah-say", "The grassy wata-say is cool and green.", "river"),
                PhonicsFlashcard("pw_bush", "Forest", "Bush", "Bush", "FOR-est", "boosh", "Protect tall trees inside the bush.", "nature"),
                PhonicsFlashcard("pw_bird", "Bird", "Bod", "Bod", "burd", "bawd", "A blue bod sang from the cotton tree.", "bird"),
                PhonicsFlashcard("pw_rain", "Rain", "Ren", "Ren", "rayn", "rehn", "Soft ren helps garden seeds sprout.", "water"),
            ),
        ),
        OfflineWordPack(
            id = "pack_story_heroes",
            title = "Values & Freetown Heroes",
            subtitle = "Respect, wisdom, teamwork, and culture words for older scholars.",
            sizeLabel = "0.1 MB",
            minTier = LearningAgeTier.OLDER,
            accentPictureId = "salone",
            cards = listOf(
                PhonicsFlashcard("ps_sabi", "Wisdom", "Sabi", "Sa-bi", "WIZ-duhm", "SAH-bee", "Kind sabi helps us solve hard puzzles.", "book"),
                PhonicsFlashcard("ps_trutok", "Honesty", "Tru-tok", "Tru-tok", "AH-nes-tee", "TROO-tawk", "Tru-tok builds trust among friends.", "heart"),
                PhonicsFlashcard("ps_rispek", "Respect", "Rispek", "Ri-spek", "ri-SPEKT", "ree-SPEHK", "Show rispek to elders and teachers.", "heart"),
                PhonicsFlashcard("ps_kompin", "Community", "Kompin", "Kom-pin", "kuh-MYOO-nuh-tee", "KOHM-peen", "A caring kompin shares and grows.", "family"),
                PhonicsFlashcard("ps_salone", "Sierra Leone", "Salone", "Sa-lone", "see-ER-uh lee-OHN", "sah-LOHN", "Sweet Salone shines by the bright sea.", "salone"),
            ),
        ),
    )

    fun buildPronunciationTip(
        englishWord: String,
        krioWord: String? = null,
    ): PronunciationTip {
        val cleanEn = englishWord.trim()
        val matchingCard = wordPacks.flatMap { it.cards }.firstOrNull {
            it.english.equals(cleanEn, ignoreCase = true) ||
                (krioWord != null && it.krio.equals(krioWord, ignoreCase = true))
        }
        if (matchingCard != null) {
            return PronunciationTip(
                syllables = matchingCard.syllables,
                englishGuide = matchingCard.englishSayIt,
                krioGuide = matchingCard.krioSayIt,
                spokenPrompt = "In English, say ${matchingCard.english}, like ${matchingCard.englishSayIt}. In Krio, say ${matchingCard.krio}.",
            )
        }
        val simpleSyllables = splitIntoSimpleChunks(cleanEn)
        val krioPart = if (!krioWord.isNullOrBlank()) " In Krio, say $krioWord." else ""
        return PronunciationTip(
            syllables = simpleSyllables,
            englishGuide = simpleSyllables.lowercase(),
            krioGuide = krioWord ?: cleanEn,
            spokenPrompt = "Sound it out slowly: $simpleSyllables.$krioPart",
        )
    }

    private fun splitIntoSimpleChunks(word: String): String {
        val letters = word.filter { it.isLetter() }
        if (letters.length <= 4) return letters.uppercase()
        val chunkSize = if (letters.length <= 7) 3 else 4
        return letters.uppercase().chunked(chunkSize).joinToString(" · ")
    }
}
