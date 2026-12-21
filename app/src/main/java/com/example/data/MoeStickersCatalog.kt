package com.example.data

import androidx.compose.ui.graphics.Color
import com.example.ui.theme.MoeAmberAccent
import com.example.ui.theme.MoeCoral
import com.example.ui.theme.MoeNavy
import com.example.ui.theme.MoeProgressGreen
import com.example.ui.theme.MoeTeal

enum class StickerSourceType {
    STORY,
    PHONICS_PACK,
}

data class MoeSticker(
    val id: String,
    val sourceId: String,
    val sourceType: StickerSourceType,
    val title: String,
    val subtitle: String,
    val pictureId: String,
    val accentColor: Color,
    val ribbonColor: Color,
    val krioCheer: String,
)

/**
 * 100% offline catalog of unlockable die-cut reward stickers earned per child
 * when completing any storybook or offline phonics/Krio word pack.
 */
object MoeStickersCatalog {

    val allStickers: List<MoeSticker> = listOf(
        // Story Stickers (10)
        MoeSticker(
            id = "sticker_story_ola_and_ball",
            sourceId = "story_ola_and_ball",
            sourceType = StickerSourceType.STORY,
            title = "Fair Play Champion",
            subtitle = "Finished Ola & the Ball",
            pictureId = "fun",
            accentColor = MoeAmberAccent,
            ribbonColor = MoeNavy,
            krioCheer = "Yu sabi ple fɛn!",
        ),
        MoeSticker(
            id = "sticker_story_dog_and_bone",
            sourceId = "story_dog_and_bone",
            sourceType = StickerSourceType.STORY,
            title = "Wise Thinker",
            subtitle = "Finished The Dog & the Bone",
            pictureId = "pet",
            accentColor = MoeTeal,
            ribbonColor = MoeNavy,
            krioCheer = "Yu get gud sens!",
        ),
        MoeSticker(
            id = "sticker_story_anansi_magic_pot",
            sourceId = "story_anansi_magic_pot",
            sourceType = StickerSourceType.STORY,
            title = "Wisdom Keeper",
            subtitle = "Finished Anansi's Magic Pot",
            pictureId = "pot",
            accentColor = MoeCoral,
            ribbonColor = MoeAmberAccent,
            krioCheer = "Sabi na big pawa!",
        ),
        MoeSticker(
            id = "sticker_story_brave_girl",
            sourceId = "story_brave_girl",
            sourceType = StickerSourceType.STORY,
            title = "Brave Heart",
            subtitle = "Finished The Brave Girl",
            pictureId = "heart",
            accentColor = MoeCoral,
            ribbonColor = MoeNavy,
            krioCheer = "Yu get maynd!",
        ),
        MoeSticker(
            id = "sticker_story_listening_bridge",
            sourceId = "story_listening_bridge",
            sourceType = StickerSourceType.STORY,
            title = "Bridge Builder",
            subtitle = "Finished The Listening Bridge",
            pictureId = "friend",
            accentColor = MoeTeal,
            ribbonColor = MoeProgressGreen,
            krioCheer = "Tenki fɔ lisin!",
        ),
        MoeSticker(
            id = "sticker_story_word_garden",
            sourceId = "story_word_garden",
            sourceType = StickerSourceType.STORY,
            title = "Word Gardener",
            subtitle = "Finished The Word Garden",
            pictureId = "nature",
            accentColor = MoeProgressGreen,
            ribbonColor = MoeAmberAccent,
            krioCheer = "Yu wɔd dɛn gro!",
        ),
        MoeSticker(
            id = "sticker_story_bakery_fractions",
            sourceId = "story_bakery_fractions",
            sourceType = StickerSourceType.STORY,
            title = "Golden Baker",
            subtitle = "Finished Bakery Fractions",
            pictureId = "food",
            accentColor = MoeAmberAccent,
            ribbonColor = MoeCoral,
            krioCheer = "Swit math wɔk!",
        ),
        MoeSticker(
            id = "sticker_story_mango_market_math",
            sourceId = "story_mango_market_math",
            sourceType = StickerSourceType.STORY,
            title = "Market Counter",
            subtitle = "Finished Mango Market Math",
            pictureId = "sun",
            accentColor = MoeAmberAccent,
            ribbonColor = MoeProgressGreen,
            krioCheer = "Yu kɔnt am gud!",
        ),
        MoeSticker(
            id = "sticker_story_skip_counting_stones",
            sourceId = "story_skip_counting_stones",
            sourceType = StickerSourceType.STORY,
            title = "River Hopper",
            subtitle = "Finished Skip Counting Stones",
            pictureId = "river",
            accentColor = MoeTeal,
            ribbonColor = MoeNavy,
            krioCheer = "Yu jɔmp fayn!",
        ),
        MoeSticker(
            id = "sticker_story_ola_scoreboard_tens",
            sourceId = "story_ola_scoreboard_tens",
            sourceType = StickerSourceType.STORY,
            title = "Star Scorer",
            subtitle = "Finished Ola's Scoreboard Tens",
            pictureId = "star",
            accentColor = MoeNavy,
            ribbonColor = MoeAmberAccent,
            krioCheer = "Big tɛn-tɛn kɔnt!",
        ),

        // Offline Phonics & Krio Pack Stickers (5)
        MoeSticker(
            id = "sticker_pack_krio_greetings",
            sourceId = "pack_krio_greetings",
            sourceType = StickerSourceType.PHONICS_PACK,
            title = "Kushe Padi",
            subtitle = "Completed Krio Greetings Pack",
            pictureId = "family",
            accentColor = MoeProgressGreen,
            ribbonColor = MoeAmberAccent,
            krioCheer = "Kushe, padi!",
        ),
        MoeSticker(
            id = "sticker_pack_salone_market",
            sourceId = "pack_salone_market",
            sourceType = StickerSourceType.PHONICS_PACK,
            title = "Maket Explorer",
            subtitle = "Completed Salone Market Pack",
            pictureId = "bag",
            accentColor = MoeCoral,
            ribbonColor = MoeTeal,
            krioCheer = "Yu sabi maket wɔd!",
        ),
        MoeSticker(
            id = "sticker_pack_phonics_vowels",
            sourceId = "pack_phonics_vowels",
            sourceType = StickerSourceType.PHONICS_PACK,
            title = "Vowel Spark",
            subtitle = "Completed Short Vowel Phonics",
            pictureId = "book",
            accentColor = MoeNavy,
            ribbonColor = MoeTeal,
            krioCheer = "A-E-I-O-U sta!",
        ),
        MoeSticker(
            id = "sticker_pack_forest_wildlife",
            sourceId = "pack_forest_wildlife",
            sourceType = StickerSourceType.PHONICS_PACK,
            title = "Gola Ranger",
            subtitle = "Completed Forest & Animals Pack",
            pictureId = "chimp",
            accentColor = MoeProgressGreen,
            ribbonColor = MoeNavy,
            krioCheer = "Bush frend sta!",
        ),
        MoeSticker(
            id = "sticker_pack_story_heroes",
            sourceId = "pack_story_heroes",
            sourceType = StickerSourceType.PHONICS_PACK,
            title = "Salone Hero",
            subtitle = "Completed Values & Heroes Pack",
            pictureId = "salone",
            accentColor = MoeTeal,
            ribbonColor = MoeProgressGreen,
            krioCheer = "Swit Salone hiro!",
        ),
    )

    val storyStickers: List<MoeSticker>
        get() = allStickers.filter { it.sourceType == StickerSourceType.STORY }

    val packStickers: List<MoeSticker>
        get() = allStickers.filter { it.sourceType == StickerSourceType.PHONICS_PACK }

    fun stickerForStory(storyId: String): MoeSticker =
        allStickers.firstOrNull { it.sourceType == StickerSourceType.STORY && it.sourceId == storyId }
            ?: MoeSticker(
                id = "sticker_$storyId",
                sourceId = storyId,
                sourceType = StickerSourceType.STORY,
                title = "Story Star",
                subtitle = "Finished a storybook",
                pictureId = "story",
                accentColor = MoeAmberAccent,
                ribbonColor = MoeNavy,
                krioCheer = "Yu du gud wɔk!",
            )

    fun stickerForPack(packId: String): MoeSticker =
        allStickers.firstOrNull { it.sourceType == StickerSourceType.PHONICS_PACK && it.sourceId == packId }
            ?: MoeSticker(
                id = "sticker_$packId",
                sourceId = packId,
                sourceType = StickerSourceType.PHONICS_PACK,
                title = "Phonics Star",
                subtitle = "Completed a word pack",
                pictureId = "star",
                accentColor = MoeTeal,
                ribbonColor = MoeNavy,
                krioCheer = "Gud wɔd pawa!",
            )

    fun findById(stickerId: String): MoeSticker? =
        allStickers.firstOrNull { it.id == stickerId }
}
