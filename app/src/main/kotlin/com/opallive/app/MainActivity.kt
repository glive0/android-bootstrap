package com.opallive.app

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.runtime.getValue
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.opallive.app.feature.event.EventScreen
import com.opallive.app.feature.event.EventViewModel
import com.opallive.app.feature.placeholders.ChatScreen
import com.opallive.app.feature.placeholders.LibraryScreen
import com.opallive.app.feature.placeholders.NotificationsScreen
import com.opallive.app.feature.placeholders.ProfileScreen
import com.opallive.app.navigation.OpalAppShell
import com.opallive.app.navigation.rememberOpalWindowSize
import com.opallive.core.designsystem.theme.OpalTheme
import dagger.hilt.android.AndroidEntryPoint

/**
 * Main entry activity hosting [OpalAppShell] (OB-301), [EventScreen] (OB-401),
 * and placeholder destinations (OB-402) under Light & Dark [OpalTheme] (OB-203).
 */
@AndroidEntryPoint
class MainActivity : ComponentActivity() {
    private val eventViewModel: EventViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            OpalTheme {
                val windowSize = rememberOpalWindowSize()
                val eventUiState by eventViewModel.uiState.collectAsStateWithLifecycle()
                OpalAppShell(
                    libraryContent = { LibraryScreen() },
                    eventContent = {
                        EventScreen(
                            uiState = eventUiState,
                            windowSize = windowSize,
                            onSelectFilter = eventViewModel::onSelectFilter,
                            onSelectPreset = eventViewModel::onSelectPreset,
                            onFutureFeatureAction = eventViewModel::onFutureFeatureAction,
                            onSnackbarDismissed = eventViewModel::onSnackbarDismissed,
                        )
                    },
                    profileContent = { ProfileScreen() },
                    notificationsContent = { NotificationsScreen() },
                    chatContent = { ChatScreen() },
                )
            }
        }
    }
}
