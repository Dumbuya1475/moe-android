package com.example

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performTextInput
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class MoeOnboardingFlowTest {

    @get:Rule
    val composeTestRule = createAndroidComposeRule<MainActivity>()

    @Test
    fun `parent and child side flows transition smoothly across screens`() {
        composeTestRule.waitForIdle()

        // Splash-1 -> Skip straight to Parent Home (no auth gate)
        composeTestRule.onNodeWithText("Read, Listen & Enjoy").assertIsDisplayed()
        composeTestRule.onNodeWithTag("onboarding_top_action_button").performClick()
        composeTestRule.waitForIdle()

        // Parent-Home | has_explore_story state -> Add Child
        composeTestRule.onNodeWithText("Welcome parent").assertIsDisplayed()
        composeTestRule.onNodeWithTag("parent_home_empty_add_child_card").performClick()
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithTag("add_child_name_input").performTextInput("Aminata Dumbuya")
        composeTestRule.onNodeWithTag("add_child_save_profile_button").performClick()
        composeTestRule.waitForIdle()

        // Parent-Home -> Open Child Mode from menu
        composeTestRule.onNodeWithTag("parent_home_menu_button").performClick()
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithTag("menu_switch_to_child").performClick()
        composeTestRule.waitForIdle()

        // Child Home-First-Open
        composeTestRule.onNodeWithText("Welcome to Our App").assertIsDisplayed()
        composeTestRule.onNodeWithText("Start Learning").assertIsDisplayed()

        // Open Anansi & the magic pot -> Reading pages
        composeTestRule.onNodeWithTag("pick_story_story_anansi_magic_pot").performClick()
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithText("Page 1/5").assertIsDisplayed()
        composeTestRule.onNodeWithTag("reading_next_page_button").performClick()
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithText("Page 2/5").assertIsDisplayed()

        // Return to Child Home -> Home-After-Open Continue Learning state
        composeTestRule.onNodeWithTag("reading_top_back_button").performClick()
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithTag("child_continue_reading_card").assertIsDisplayed()
    }
}
