package dev.dariel.localmusic

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.test.ext.junit.runners.AndroidJUnit4
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class AppSmokeTest {
    @get:Rule val composeRule = createAndroidComposeRule<MainActivity>()

    @Test
    fun launch_showsLibraryChromeAndPermissionState() {
        composeRule.onNodeWithContentDescription("Open navigation menu").assertIsDisplayed()
        composeRule.onNodeWithContentDescription("Settings").assertIsDisplayed()
    }

    @Test
    fun searchAction_navigatesToSearchAndBack() {
        composeRule.onNodeWithContentDescription("Search local music").performClick()
        composeRule.onNodeWithText("Search").assertIsDisplayed()
        composeRule.activityRule.scenario.onActivity { it.onBackPressedDispatcher.onBackPressed() }
        composeRule.onNodeWithContentDescription("Open navigation menu").assertIsDisplayed()
    }

    @Test
    fun bottomNavigation_switchesToSettingsAndPreservesSelectionAfterSearch() {
        composeRule.onNodeWithContentDescription("Settings").performClick()
        composeRule.onNodeWithText("Your offline library").assertIsDisplayed()
        composeRule.onNodeWithContentDescription("Search local music").performClick()
        composeRule.onNodeWithText("Search").assertIsDisplayed()
        composeRule.activityRule.scenario.onActivity { it.onBackPressedDispatcher.onBackPressed() }
        composeRule.onNodeWithText("Your offline library").assertIsDisplayed()
    }
}

