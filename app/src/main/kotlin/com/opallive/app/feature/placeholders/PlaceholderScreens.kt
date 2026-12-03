package com.opallive.app.feature.placeholders

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import com.opallive.core.designsystem.components.EmptyStateCard
import com.opallive.core.designsystem.components.OpalIcons
import com.opallive.core.designsystem.theme.OpalSpacing
import com.opallive.core.designsystem.theme.OpalThemeTokens

/**
 * Penpot 04 – Primary – Library placeholder screen (OB-402 / DEC-05).
 */
@Composable
fun LibraryScreen(modifier: Modifier = Modifier) {
    PlaceholderDestinationContainer(
        testTag = "screen_body_My Library",
        title = "Library",
        body = "Your content, all in one place.",
        icon = OpalIcons.Library,
        iconTestTag = "library_empty_icon",
        modifier = modifier,
    )
}

/**
 * Penpot 05 – Primary – Profile placeholder screen (OB-402 / DEC-05).
 */
@Composable
fun ProfileScreen(modifier: Modifier = Modifier) {
    PlaceholderDestinationContainer(
        testTag = "screen_body_My Profile",
        title = "Profile",
        body = "Your OpalLive account and preferences.",
        icon = OpalIcons.Profile,
        iconTestTag = "profile_empty_icon",
        modifier = modifier,
    )
}

/**
 * Penpot 06 – Secondary – Notifications placeholder screen (OB-402 / DEC-05).
 */
@Composable
fun NotificationsScreen(modifier: Modifier = Modifier) {
    PlaceholderDestinationContainer(
        testTag = "screen_body_Notifications",
        title = "No notifications yet",
        body = "You're all caught up. New updates will appear here.",
        icon = OpalIcons.Notifications,
        iconTestTag = "notifications_empty_icon",
        modifier = modifier,
    )
}

/**
 * Penpot 07 – Secondary – Chat placeholder screen (OB-402 / DEC-05).
 */
@Composable
fun ChatScreen(modifier: Modifier = Modifier) {
    PlaceholderDestinationContainer(
        testTag = "screen_body_Chat",
        title = "Your conversations",
        body = "Your conversations will appear here.",
        icon = OpalIcons.Chat,
        iconTestTag = "chat_empty_icon",
        modifier = modifier,
    )
}

@Composable
private fun PlaceholderDestinationContainer(
    testTag: String,
    title: String,
    body: String,
    icon: ImageVector,
    iconTestTag: String,
    modifier: Modifier = Modifier,
) {
    Box(
        modifier =
            modifier
                .fillMaxSize()
                .background(OpalThemeTokens.colors.canvasBase)
                .padding(OpalSpacing.md)
                .testTag(testTag),
        contentAlignment = Alignment.TopCenter,
    ) {
        EmptyStateCard(
            title = title,
            body = body,
            icon = icon,
            iconTestTag = iconTestTag,
            modifier =
                Modifier
                    .padding(top = OpalSpacing.md)
                    .widthIn(max = 560.dp),
        )
    }
}
