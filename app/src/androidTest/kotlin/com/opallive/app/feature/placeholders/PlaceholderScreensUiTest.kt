package com.opallive.app.feature.placeholders

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import com.opallive.app.navigation.OpalAppShell
import com.opallive.app.navigation.OpalWindowSize
import com.opallive.core.designsystem.theme.OpalTheme
import org.junit.Rule
import org.junit.Test

class PlaceholderScreensUiTest {
    @get:Rule
    val composeRule = createComposeRule()

    @Test
    fun placeholderScreens_lightTheme_matchPenpotIconsAndCopy_andSupportBackNavigation() {
        composeRule.setContent {
            OpalTheme(darkTheme = false) {
                OpalAppShell(
                    windowSizeOverride = OpalWindowSize.COMPACT,
                    libraryContent = { LibraryScreen() },
                    profileContent = { ProfileScreen() },
                    notificationsContent = { NotificationsScreen() },
                    chatContent = { ChatScreen() },
                )
            }
        }

        // Library
        composeRule.onNodeWithTag("pill_nav_item_library").performClick()
        composeRule.onNodeWithTag("library_empty_icon").assertIsDisplayed()
        composeRule.onNodeWithText("My Library").assertIsDisplayed()
        composeRule.onNodeWithText("Your content, all in one place.").assertIsDisplayed()

        // Profile
        composeRule.onNodeWithTag("pill_nav_item_profile").performClick()
        composeRule.onNodeWithTag("profile_empty_icon").assertIsDisplayed()
        composeRule.onNodeWithText("My Profile").assertIsDisplayed()
        composeRule.onNodeWithText("Your OpalLive account and preferences.").assertIsDisplayed()

        // Notifications + Back
        composeRule.onNodeWithTag("top_bar_notifications_button").performClick()
        composeRule.onNodeWithTag("notifications_empty_icon").assertIsDisplayed()
        composeRule.onNodeWithText("No notifications yet").assertIsDisplayed()
        composeRule.onNodeWithText("You're all caught up. New updates will appear here.").assertIsDisplayed()
        composeRule.onNodeWithTag("secondary_top_bar_back_button").performClick()
        composeRule.onNodeWithTag("profile_empty_icon").assertIsDisplayed()

        // Chat + Back
        composeRule.onNodeWithTag("top_bar_chat_button").performClick()
        composeRule.onNodeWithTag("chat_empty_icon").assertIsDisplayed()
        composeRule.onNodeWithText("Your conversations").assertIsDisplayed()
        composeRule.onNodeWithText("Your conversations will appear here.").assertIsDisplayed()
        composeRule.onNodeWithTag("secondary_top_bar_back_button").performClick()
        composeRule.onNodeWithTag("profile_empty_icon").assertIsDisplayed()
    }

    @Test
    fun placeholderScreens_darkTheme_renderPenpotIconsAndCopyInDarkOpalTheme() {
        composeRule.setContent {
            OpalTheme(darkTheme = true) {
                OpalAppShell(
                    windowSizeOverride = OpalWindowSize.MEDIUM,
                    libraryContent = { LibraryScreen() },
                    profileContent = { ProfileScreen() },
                    notificationsContent = { NotificationsScreen() },
                    chatContent = { ChatScreen() },
                )
            }
        }

        composeRule.onNodeWithTag("rail_nav_item_library").performClick()
        composeRule.onNodeWithTag("library_empty_icon").assertIsDisplayed()
        composeRule.onNodeWithText("Your content, all in one place.").assertIsDisplayed()
        composeRule.onNodeWithTag("rail_nav_item_profile").performClick()
        composeRule.onNodeWithTag("profile_empty_icon").assertIsDisplayed()
        composeRule.onNodeWithText("Your OpalLive account and preferences.").assertIsDisplayed()
        composeRule.onNodeWithTag("top_bar_notifications_button").performClick()
        composeRule.onNodeWithTag("notifications_empty_icon").assertIsDisplayed()
        composeRule.onNodeWithText("No notifications yet").assertIsDisplayed()
        composeRule.onNodeWithTag("secondary_top_bar_back_button").performClick()
        composeRule.onNodeWithTag("top_bar_chat_button").performClick()
        composeRule.onNodeWithTag("chat_empty_icon").assertIsDisplayed()
        composeRule.onNodeWithText("Your conversations").assertIsDisplayed()
    }
}
