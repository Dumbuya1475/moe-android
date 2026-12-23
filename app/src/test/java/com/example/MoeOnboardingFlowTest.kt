package com.example

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertTextContains
import androidx.compose.ui.test.hasTestTag
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onAllNodesWithTag
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.test.performScrollToIndex
import androidx.compose.ui.test.performScrollToNode
import androidx.compose.ui.test.performTextInput
import androidx.compose.ui.test.performTouchInput
import androidx.compose.ui.test.swipeLeft
import androidx.test.core.app.ApplicationProvider
import com.example.data.MoePreferencesRepository
import kotlinx.coroutines.runBlocking
import org.junit.Rule
import org.junit.Test
import org.junit.rules.RuleChain
import org.junit.rules.TestWatcher
import org.junit.runner.Description
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class MoeOnboardingFlowTest {

    private val resetPrefsRule = object : TestWatcher() {
        override fun starting(description: Description) {
            runBlocking {
                val repo = MoePreferencesRepository(ApplicationProvider.getApplicationContext())
                repo.resetAllPreferences()
                repo.setBedtimeWindow(8, 8)
            }
        }
    }

    private val composeTestRule = createAndroidComposeRule<MainActivity>()

    @get:Rule
    val ruleChain: RuleChain = RuleChain.outerRule(resetPrefsRule).around(composeTestRule)

    private fun waitForTag(tag: String, timeoutMs: Long = 5000L) {
        composeTestRule.waitUntil(timeoutMs) {
            composeTestRule.onAllNodesWithTag(tag).fetchSemanticsNodes().isNotEmpty()
        }
    }

    private fun waitForText(text: String, timeoutMs: Long = 5000L) {
        composeTestRule.waitUntil(timeoutMs) {
            composeTestRule.onAllNodesWithText(text).fetchSemanticsNodes().isNotEmpty()
        }
    }

    private fun skipOnboardingToParentHome() {
        waitForTag("onboarding_top_action_button")
        composeTestRule.onNodeWithText("Read, Listen & Enjoy").assertIsDisplayed()
        composeTestRule.onNodeWithTag("onboarding_top_action_button").performClick()
        waitForText("Welcome parent")
        composeTestRule.onNodeWithText("Welcome parent").assertIsDisplayed()
    }

    @Test
    fun `parent and child side flows transition smoothly across screens`() {
        skipOnboardingToParentHome()

        // Parent-Home | has_explore_story state -> Add Child
        composeTestRule.onNodeWithTag("parent_home_empty_add_child_card").performClick()
        waitForTag("add_child_name_input")
        composeTestRule.onNodeWithTag("add_child_name_input").performTextInput("Aminata Dumbuya")
        composeTestRule.onNodeWithTag("add_child_save_profile_button").performClick()
        waitForText("Welcome parent")

        // Parent Profiles -> Set Daily Routine & Safety -> Setting tab
        composeTestRule.onNodeWithTag("bottom_nav_profiles").performClick()
        waitForText("Set Daily Routine & Safety")
        composeTestRule.onNodeWithText("Set Daily Routine & Safety").assertIsDisplayed()
        composeTestRule.onNodeWithTag("routine_tab_setting").performClick()
        waitForTag("pace_option_15")
        composeTestRule.onNodeWithTag("pace_option_15").performClick()
        composeTestRule.onNodeWithTag("routine_list")
            .performScrollToNode(hasTestTag("safety_switch_sfx"))
        composeTestRule.onNodeWithTag("safety_switch_sfx").assertIsDisplayed()
        composeTestRule.onNodeWithTag("routine_list")
            .performScrollToNode(hasTestTag("safety_switch_voice_prompts"))
        composeTestRule.onNodeWithTag("safety_switch_voice_prompts").assertIsDisplayed()
        composeTestRule.onNodeWithTag("routine_list")
            .performScrollToNode(hasTestTag("routine_update_button"))
        composeTestRule.onNodeWithTag("routine_update_button").performClick()
        composeTestRule.waitForIdle()

        // Parent-Home -> Open Child Mode from menu
        composeTestRule.onNodeWithTag("parent_home_menu_button").performClick()
        waitForTag("menu_switch_to_child")
        composeTestRule.onNodeWithTag("menu_switch_to_child").performClick()
        waitForText("Welcome to Our App")

        // Child Home-First-Open
        composeTestRule.onNodeWithText("Welcome to Our App").assertIsDisplayed()
        composeTestRule.onNodeWithTag("child_welcome_hero_card").assertIsDisplayed()
        composeTestRule.onNodeWithTag("child_sound_toggle_button").assertIsDisplayed().performClick()
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithTag("child_sound_toggle_button").performClick()
        composeTestRule.waitForIdle()

        // Word Games -> Word Match & Spelling Sprint
        composeTestRule.onNodeWithTag("child_home_vertical_list")
            .performScrollToNode(hasTestTag("tile_word_games"))
        composeTestRule.onNodeWithTag("tile_word_games").performClick()
        waitForText("Word Match & Spell")
        composeTestRule.onNodeWithText("Word Match & Spell").assertIsDisplayed()
        composeTestRule.onNodeWithTag("game_pill_spelling_sprint").performClick()
        waitForTag("spelling_sprint_list")
        composeTestRule.onNodeWithTag("spelling_sprint_list")
            .performScrollToNode(hasTestTag("spelling_picture_card"))
        composeTestRule.onNodeWithTag("spelling_picture_card").assertIsDisplayed().performClick()
        composeTestRule.onNodeWithTag("spelling_sprint_list")
            .performScrollToNode(hasTestTag("spelling_vowel_U"))
        composeTestRule.onNodeWithTag("spelling_vowel_U").performClick()
        composeTestRule.waitForIdle()

        // MiTicha chat tab
        composeTestRule.onNodeWithTag("child_nav_miticha").performClick()
        waitForTag("miticha_buddy_input")
        composeTestRule.onNodeWithTag("miticha_buddy_input").assertIsDisplayed()

        // Child Home -> Media Detective standalone MIL screen
        composeTestRule.onNodeWithTag("child_nav_home").performClick()
        waitForTag("child_home_vertical_list")
        composeTestRule.onNodeWithTag("child_home_vertical_list")
            .performScrollToNode(hasTestTag("tile_media_detective"))
        composeTestRule.onNodeWithTag("tile_media_detective").performClick()
        waitForTag("mil_detective_owl_hero")
        composeTestRule.onNodeWithTag("mil_detective_owl_hero").assertIsDisplayed()
        composeTestRule.onNodeWithTag("mil_peach_card").performScrollTo().assertIsDisplayed()
        composeTestRule.onNodeWithTag("mil_flip_clue_button").performScrollTo().performClick()
        waitForTag("mil_secret_tip_card")
        composeTestRule.onNodeWithTag("mil_secret_tip_card").performScrollTo().assertIsDisplayed()
        composeTestRule.onNodeWithTag("mil_tab_quiz").performScrollTo().performClick()
        composeTestRule.waitForIdle()

        // Child Library -> Stories, Audiobooks, Numeracy horizontal + vertical carousels
        composeTestRule.onNodeWithTag("child_nav_library").performClick()
        waitForTag("library_filter_numeracy")
        composeTestRule.onNodeWithTag("library_filter_numeracy").performClick()
        waitForTag("carousel_numeracy_row")
        composeTestRule.onNodeWithTag("carousel_numeracy_row").assertIsDisplayed()

        // Check Dog and the Bone story appears in Stories filter
        composeTestRule.onNodeWithTag("library_filter_stories").performClick()
        waitForTag("carousel_stories_row")
        composeTestRule.onNodeWithTag("carousel_stories_row")
            .performScrollToNode(hasTestTag("library_book_story_dog_and_bone"))
        composeTestRule.onNodeWithTag("library_book_story_dog_and_bone").assertIsDisplayed()

        // Return to Child Home -> Scroll to Pick a story -> Open Ola and the Ball
        composeTestRule.onNodeWithTag("child_nav_home").performClick()
        waitForTag("child_home_vertical_list")
        composeTestRule.onNodeWithTag("child_home_vertical_list")
            .performScrollToNode(hasTestTag("child_home_pick_story_row"))
        composeTestRule.onNodeWithTag("pick_story_story_ola_and_ball").performClick()
        waitForText("Page 1/4")

        // Verify per-page animated scene, tap-to-explore picture, page indicator, sound toggle, horizontal page swipe, and font scaling
        composeTestRule.onNodeWithText("Page 1/4").assertIsDisplayed()
        composeTestRule.onNodeWithTag("reading_animated_scene").assertIsDisplayed().performClick()
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithTag("reading_sound_toggle_button").assertIsDisplayed().performClick()
        composeTestRule.onNodeWithTag("reading_sound_toggle_button").performClick()
        composeTestRule.onNodeWithTag("reading_font_increase_button").performClick()
        composeTestRule.onNodeWithTag("reading_horizontal_pager").performTouchInput { swipeLeft() }
        waitForText("Page 2/4")
        composeTestRule.onNodeWithText("Page 2/4").assertIsDisplayed()

        // Return to Child Home -> Home-After-Open Continue Learning state
        composeTestRule.onNodeWithTag("reading_top_back_button").performClick()
        waitForTag("child_continue_reading_card")
        composeTestRule.onNodeWithTag("child_continue_reading_card").assertIsDisplayed()
    }

    @Test
    fun `parent can browse bookstore, rate book, and complete purchase checkout`() {
        skipOnboardingToParentHome()

        composeTestRule.onNodeWithTag("bottom_nav_stories").performClick()
        waitForTag("bookstore_search_input")

        // Search for paid book "The Brave Girl" and open its Book Purchase page
        composeTestRule.onNodeWithTag("bookstore_search_input").performTextInput("Brave")
        waitForTag("bookstore_card_story_brave_girl")
        composeTestRule.onNodeWithTag("bookstore_list")
            .performScrollToNode(hasTestTag("bookstore_card_story_brave_girl"))
        composeTestRule.onNodeWithTag("bookstore_card_story_brave_girl").performClick()
        waitForTag("book_detail_price_badge")

        // Verify pricing badge & submit a 5-star review
        composeTestRule.onNodeWithTag("book_detail_price_badge").assertIsDisplayed()
        composeTestRule.onNodeWithTag("book_purchase_list")
            .performScrollToNode(hasTestTag("rate_book_section"))
        composeTestRule.onNodeWithTag("rate_star_5").performClick()
        composeTestRule.onNodeWithTag("rate_review_input").performTextInput("Inspiring story for bedtime!")
        composeTestRule.onNodeWithTag("book_purchase_list")
            .performScrollToNode(hasTestTag("submit_rating_button"))
        composeTestRule.onNodeWithTag("submit_rating_button").performClick()
        waitForText("Thanks! Your rating has been saved.")
        composeTestRule.onNodeWithTag("book_purchase_list")
            .performScrollToNode(hasTestTag("user_submitted_review_card"))
        composeTestRule.onNodeWithTag("user_submitted_review_card").assertIsDisplayed()

        // Scroll back to Buy Now button -> open Checkout modal -> apply READ20 -> confirm
        composeTestRule.onNodeWithTag("book_purchase_list")
            .performScrollToNode(hasTestTag("book_detail_buy_now_button"))
        composeTestRule.onNodeWithTag("book_detail_buy_now_button").performClick()
        waitForTag("checkout_promo_chip_read20")

        composeTestRule.onNodeWithTag("checkout_promo_chip_read20").performScrollTo().performClick()
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithTag("payment_method_orange").performScrollTo().performClick()
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithTag("checkout_momo_phone_input").performScrollTo().assertIsDisplayed()
        composeTestRule.onNodeWithTag("checkout_confirm_button").performScrollTo().performClick()
        waitForTag("checkout_success_card")

        // Confirmation receipt displayed -> close -> full Read Now unlocked
        composeTestRule.onNodeWithTag("checkout_success_card").assertIsDisplayed()
        composeTestRule.onNodeWithTag("checkout_done_button").performClick()
        waitForTag("book_detail_read_full_button")
        composeTestRule.onNodeWithTag("book_detail_read_full_button").assertIsDisplayed()
    }

    @Test
    fun `parent can redeem Sierra Leone school voucher code to unlock term pass offline`() {
        skipOnboardingToParentHome()

        composeTestRule.onNodeWithTag("bottom_nav_stories").performClick()
        waitForTag("bookstore_redeem_voucher_button")

        composeTestRule.onNodeWithTag("bookstore_redeem_voucher_button").performClick()
        waitForTag("voucher_sample_chip")
        composeTestRule.onNodeWithTag("voucher_sample_chip").performClick()
        composeTestRule.onNodeWithTag("voucher_redeem_button").performClick()
        waitForTag("voucher_success_card")

        composeTestRule.onNodeWithTag("voucher_success_card").assertIsDisplayed()
        composeTestRule.onNodeWithTag("voucher_done_button").performClick()
        waitForTag("bookstore_term_pass_active_card")
        composeTestRule.onNodeWithTag("bookstore_term_pass_active_card").assertIsDisplayed()
    }

    @Test
    fun `child reading modes highlight words, save tricky words for spelling, and track solo known words`() {
        skipOnboardingToParentHome()

        // Switch to Child Mode -> open Ola and the Ball story
        composeTestRule.onNodeWithTag("parent_home_menu_button").performClick()
        waitForTag("menu_switch_to_child")
        composeTestRule.onNodeWithTag("menu_switch_to_child").performClick()
        waitForTag("child_home_vertical_list")

        composeTestRule.onNodeWithTag("child_home_vertical_list")
            .performScrollToNode(hasTestTag("child_home_pick_story_row"))
        composeTestRule.onNodeWithTag("pick_story_story_ola_and_ball").performClick()
        waitForTag("reading_mode_tts")

        // 1. Read Aloud mode -> start TTS / visual word-by-word highlight
        composeTestRule.onNodeWithTag("reading_mode_tts").assertIsDisplayed()
        composeTestRule.onNodeWithTag("reading_audio_circle_button").performClick()
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithTag("reading_audio_circle_button").performClick()
        composeTestRule.waitForIdle()

        // 2. Solo Check mode -> Skip Word does NOT mark words pronounced; only mic check marks them!
        composeTestRule.onNodeWithTag("reading_mode_solo_check").performClick()
        waitForTag("solo_target_word_card")
        composeTestRule.onNodeWithTag("solo_mic_button").performScrollTo().assertIsDisplayed()
        composeTestRule.onNodeWithTag("solo_next_word_button").performScrollTo().performClick()
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithTag("solo_known_count_badge")
            .performScrollTo()
            .assertIsDisplayed()
            .assertTextContains("Pronounced: 0/", substring = true)

        // Tapping a word in Solo Check speaks it for help and marks it NOT Known
        composeTestRule.onNodeWithTag("reading_passage_text").performScrollTo().performClick()
        waitForTag("reading_word_feedback_banner")
        composeTestRule.onNodeWithTag("solo_help_count_badge")
            .performScrollTo()
            .assertIsDisplayed()
            .assertTextContains("Needs Help: 1", substring = true)

        // 3. Tap Help mode -> tap any word to hear it & save it for Spelling Practice -> open Spelling Sprint
        composeTestRule.onNodeWithTag("reading_mode_tap_help").performClick()
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithTag("reading_passage_text").performScrollTo().performClick()
        waitForTag("reading_saved_spelling_card")
        composeTestRule.onNodeWithTag("reading_practice_spelling_button")
            .performScrollTo()
            .performClick()

        waitForTag("spelling_sprint_list")
        composeTestRule.onNodeWithTag("spelling_sprint_list")
            .performScrollToNode(hasTestTag("spelling_from_story_badge"))
        composeTestRule.onNodeWithTag("spelling_from_story_badge").assertIsDisplayed()
    }

    @Test
    fun `word games tailor difficulty by child age, shuffle random mixes, and feature story words`() {
        skipOnboardingToParentHome()

        // Switch to Child Mode -> open Word Match & Spell
        composeTestRule.onNodeWithTag("parent_home_menu_button").performClick()
        waitForTag("menu_switch_to_child")
        composeTestRule.onNodeWithTag("menu_switch_to_child").performClick()
        waitForTag("child_home_vertical_list")

        composeTestRule.onNodeWithTag("child_home_vertical_list")
            .performScrollToNode(hasTestTag("tile_word_games"))
        composeTestRule.onNodeWithTag("tile_word_games").performClick()
        waitForTag("games_tailored_banner")

        // Switch age tiers and verify Word Match shuffles to a fresh random mix
        composeTestRule.onNodeWithTag("age_tier_early").performClick()
        composeTestRule.onNodeWithTag("word_match_list")
            .performScrollToNode(hasTestTag("word_match_shuffle_button"))
        waitForText("Early Explorers (3–5)")
        composeTestRule.onNodeWithTag("age_tier_older").performClick()
        waitForText("Super Scholars (8+)")
        composeTestRule.onNodeWithTag("word_match_shuffle_button").performClick()
        composeTestRule.waitForIdle()

        // Switch to Spelling Sprint -> filter to Story Words (featured + touched words) and shuffle
        composeTestRule.onNodeWithTag("game_pill_spelling_sprint").performClick()
        waitForTag("spelling_filter_story_words")
        composeTestRule.onNodeWithTag("spelling_filter_story_words").performClick()
        composeTestRule.onNodeWithTag("spelling_sprint_list")
            .performScrollToNode(hasTestTag("spelling_from_story_badge"))
        composeTestRule.onNodeWithTag("spelling_from_story_badge").assertIsDisplayed()
        composeTestRule.onNodeWithTag("spelling_sprint_list")
            .performScrollToNode(hasTestTag("spelling_random_button"))
        composeTestRule.onNodeWithTag("spelling_random_button").performClick()
        composeTestRule.waitForIdle()

        // Switch to Krio Quiz -> verify question prompt and randomize mix
        composeTestRule.onNodeWithTag("game_pill_krio_quiz").performClick()
        waitForTag("krio_quiz_list")
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithTag("krio_quiz_prompt_word").assertIsDisplayed()
        composeTestRule.onNodeWithTag("krio_quiz_list")
            .performScrollToNode(hasTestTag("krio_quiz_shuffle_button"))
        composeTestRule.onNodeWithTag("krio_quiz_shuffle_button").performClick()
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithTag("krio_quiz_list")
            .performScrollToIndex(0)
        composeTestRule.onNodeWithTag("krio_quiz_prompt_word").assertIsDisplayed()
    }
}
