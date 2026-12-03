package com.opallive.app.navigation

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.adaptive.currentWindowAdaptiveInfoV2
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import androidx.navigation.NavDestination.Companion.hasRoute
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.window.core.layout.WindowSizeClass
import com.opallive.core.designsystem.components.FloatingPillNav
import com.opallive.core.designsystem.components.OpalIcons
import com.opallive.core.designsystem.components.OpalLiveNavigationRail
import com.opallive.core.designsystem.components.OpalLiveSecondaryTopAppBar
import com.opallive.core.designsystem.components.OpalLiveTopAppBar
import com.opallive.core.designsystem.components.OpalNavItem
import com.opallive.core.designsystem.theme.OpalThemeTokens
import com.opallive.core.designsystem.theme.OpalTypography
import com.opallive.core.navigation.ChatRoute
import com.opallive.core.navigation.EventRoute
import com.opallive.core.navigation.LibraryRoute
import com.opallive.core.navigation.NotificationsRoute
import com.opallive.core.navigation.OpalPrimaryDestination
import com.opallive.core.navigation.ProfileRoute

enum class OpalWindowSize {
    COMPACT,
    MEDIUM,
    EXPANDED,
}

fun resolveWindowSizeFromWidthDp(widthDp: Int): OpalWindowSize =
    when {
        widthDp >= WindowSizeClass.WIDTH_DP_EXPANDED_LOWER_BOUND -> OpalWindowSize.EXPANDED
        widthDp >= WindowSizeClass.WIDTH_DP_MEDIUM_LOWER_BOUND -> OpalWindowSize.MEDIUM
        else -> OpalWindowSize.COMPACT
    }

@Composable
fun rememberOpalWindowSize(overrideSize: OpalWindowSize? = null): OpalWindowSize {
    if (overrideSize != null) return overrideSize
    val windowSizeClass = currentWindowAdaptiveInfoV2().windowSizeClass
    return when {
        windowSizeClass.isWidthAtLeastBreakpoint(WindowSizeClass.WIDTH_DP_EXPANDED_LOWER_BOUND) ->
            OpalWindowSize.EXPANDED
        windowSizeClass.isWidthAtLeastBreakpoint(WindowSizeClass.WIDTH_DP_MEDIUM_LOWER_BOUND) ->
            OpalWindowSize.MEDIUM
        else -> OpalWindowSize.COMPACT
    }
}

private val primaryNavItems =
    listOf(
        OpalNavItem(
            id = OpalPrimaryDestination.LIBRARY.id,
            label = OpalPrimaryDestination.LIBRARY.label,
            icon = OpalIcons.Calendar,
        ),
        OpalNavItem(
            id = OpalPrimaryDestination.EVENT.id,
            label = OpalPrimaryDestination.EVENT.label,
            icon = OpalIcons.VideoCamera,
        ),
        OpalNavItem(
            id = OpalPrimaryDestination.PROFILE.id,
            label = OpalPrimaryDestination.PROFILE.label,
            icon = OpalIcons.Lock,
        ),
    )

/**
 * Adaptive application shell implementing OB-301 / DEC-19 Option A:
 * - Compact (<600 dp): FloatingPillNav at bottom on primary routes; hidden on secondary routes (DEC-19).
 * - Medium (600-839 dp, 80 dp) & Expanded (>=840 dp, 88 dp): Left OpalLiveNavigationRail below TopAppBar.
 * - Secondary routes (Notifications, Chat): SecondaryTopAppBar with Back; hide FloatingPillNav in Compact,
 *   retain NavigationRail in Medium & Expanded with the originating primary tab selected and state preserved.
 */
@Composable
fun OpalAppShell(
    modifier: Modifier = Modifier,
    navController: NavHostController = rememberNavController(),
    windowSizeOverride: OpalWindowSize? = null,
    libraryContent: @Composable () -> Unit = { ShellPlaceholderBody("My Library") },
    eventContent: @Composable () -> Unit = { ShellPlaceholderBody("My Events") },
    profileContent: @Composable () -> Unit = { ShellPlaceholderBody("My Profile") },
    notificationsContent: @Composable () -> Unit = { ShellPlaceholderBody("Notifications") },
    chatContent: @Composable () -> Unit = { ShellPlaceholderBody("Chat") },
) {
    val windowSize = rememberOpalWindowSize(windowSizeOverride)
    val navBackStackEntry by navController.currentBackStackEntryAsState()
    val currentDestination = navBackStackEntry?.destination
    var lastPrimaryId by rememberSaveable { mutableStateOf(OpalPrimaryDestination.EVENT.id) }

    val activePrimary =
        when {
            currentDestination?.hasRoute<LibraryRoute>() == true -> OpalPrimaryDestination.LIBRARY
            currentDestination?.hasRoute<EventRoute>() == true -> OpalPrimaryDestination.EVENT
            currentDestination?.hasRoute<ProfileRoute>() == true -> OpalPrimaryDestination.PROFILE
            else -> null
        }
    if (activePrimary != null) {
        lastPrimaryId = activePrimary.id
    }

    val secondaryTitle =
        when {
            currentDestination?.hasRoute<NotificationsRoute>() == true -> "Notifications"
            currentDestination?.hasRoute<ChatRoute>() == true -> "Chat"
            else -> null
        }

    val navigateToPrimary: (String) -> Unit = { targetId ->
        val dest = OpalPrimaryDestination.entries.first { it.id == targetId }
        lastPrimaryId = dest.id
        navController.navigate(dest.route) {
            popUpTo(navController.graph.startDestinationId) {
                saveState = true
            }
            launchSingleTop = true
            restoreState = true
        }
    }

    Scaffold(
        modifier = modifier.fillMaxSize().safeDrawingPadding().testTag("opal_app_shell"),
        containerColor = OpalThemeTokens.colors.canvasBase,
        topBar = {
            if (secondaryTitle != null) {
                OpalLiveSecondaryTopAppBar(
                    title = secondaryTitle,
                    onBackClick = { navController.popBackStack() },
                )
            } else {
                val contextLabel =
                    activePrimary?.screenContext ?: OpalPrimaryDestination.EVENT.screenContext
                OpalLiveTopAppBar(
                    screenContext = contextLabel,
                    onNotificationsClick = {
                        navController.navigate(NotificationsRoute) {
                            launchSingleTop = true
                        }
                    },
                    onChatClick = {
                        navController.navigate(ChatRoute) {
                            launchSingleTop = true
                        }
                    },
                )
            }
        },
        bottomBar = {
            if (windowSize == OpalWindowSize.COMPACT && secondaryTitle == null) {
                Box(
                    modifier = Modifier.fillMaxWidth(),
                    contentAlignment = Alignment.Center,
                ) {
                    FloatingPillNav(
                        items = primaryNavItems,
                        selectedId = lastPrimaryId,
                        onSelect = navigateToPrimary,
                    )
                }
            }
        },
    ) { innerPadding ->
        Row(
            modifier =
                Modifier
                    .fillMaxSize()
                    .padding(innerPadding),
        ) {
            if (windowSize != OpalWindowSize.COMPACT) {
                OpalLiveNavigationRail(
                    items = primaryNavItems,
                    selectedId = lastPrimaryId,
                    onSelect = navigateToPrimary,
                    railWidth = if (windowSize == OpalWindowSize.EXPANDED) 88.dp else 80.dp,
                )
            }
            Column(modifier = Modifier.weight(1f).fillMaxSize()) {
                OpalNavHost(
                    navController = navController,
                    libraryContent = libraryContent,
                    eventContent = eventContent,
                    profileContent = profileContent,
                    notificationsContent = notificationsContent,
                    chatContent = chatContent,
                )
            }
        }
    }
}

@Composable
fun OpalNavHost(
    navController: NavHostController,
    modifier: Modifier = Modifier,
    libraryContent: @Composable () -> Unit = { ShellPlaceholderBody("My Library") },
    eventContent: @Composable () -> Unit = { ShellPlaceholderBody("My Events") },
    profileContent: @Composable () -> Unit = { ShellPlaceholderBody("My Profile") },
    notificationsContent: @Composable () -> Unit = { ShellPlaceholderBody("Notifications") },
    chatContent: @Composable () -> Unit = { ShellPlaceholderBody("Chat") },
) {
    NavHost(
        navController = navController,
        startDestination = EventRoute,
        modifier = modifier.fillMaxSize().testTag("opal_nav_host"),
    ) {
        composable<LibraryRoute> { libraryContent() }
        composable<EventRoute> { eventContent() }
        composable<ProfileRoute> { profileContent() }
        composable<NotificationsRoute> { notificationsContent() }
        composable<ChatRoute> { chatContent() }
    }
}

@Composable
private fun ShellPlaceholderBody(label: String) {
    val listState = rememberLazyListState()
    LazyColumn(
        state = listState,
        modifier = Modifier.fillMaxSize().testTag("screen_body_$label"),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        item(key = "header") {
            Box(
                modifier = Modifier.fillParentMaxWidth().height(240.dp),
                contentAlignment = Alignment.Center,
            ) {
                Text(
                    text = label,
                    style = OpalTypography.titleLarge,
                    color = OpalThemeTokens.colors.onSurface,
                )
            }
        }
        items(20, key = { it }) { index ->
            Spacer(
                modifier =
                    Modifier
                        .fillParentMaxWidth()
                        .height(48.dp)
                        .testTag("scroll_marker_${label}_$index"),
            )
        }
    }
}
