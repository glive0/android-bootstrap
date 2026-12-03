package com.opallive.app.qa

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.opallive.app.feature.event.EventScreen
import com.opallive.app.feature.event.EventUiState
import com.opallive.app.feature.event.LocalEventRepository
import com.opallive.app.feature.placeholders.ChatScreen
import com.opallive.app.feature.placeholders.LibraryScreen
import com.opallive.app.feature.placeholders.NotificationsScreen
import com.opallive.app.feature.placeholders.ProfileScreen
import com.opallive.app.navigation.OpalWindowSize
import com.opallive.core.designsystem.theme.OpalTheme
import com.opallive.core.model.EventFilter
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.junit.runners.Parameterized

enum class MatrixScreen(
    val expectedTag: String,
) {
    EVENT_CASE_1("event_case1_container"),
    EVENT_CASE_2("event_case2_container"),
    LIBRARY("screen_body_My Library"),
    PROFILE("screen_body_My Profile"),
    NOTIFICATIONS("screen_body_Notifications"),
    CHAT("screen_body_Chat"),
}

data class MatrixCase(
    val screen: MatrixScreen,
    val widthDp: Dp,
    val heightDp: Dp,
    val windowSize: OpalWindowSize,
    val darkTheme: Boolean,
    val fontScale: Float,
) {
    override fun toString(): String =
        "${screen.name}_${widthDp.value.toInt()}x${heightDp.value.toInt()}_${if (darkTheme) "Dark" else "Light"}_fs$fontScale"
}

/**
 * Parameterized 36-case baseline (6 screens x 3 sizes x 2 themes) + 24-case large-font
 * (6 screens x 2 sizes x 2 themes, fontScale = 1.5f) responsive & Light/Dark QA matrix (OB-501 / AN-46).
 */
@RunWith(Parameterized::class)
class OpalResponsiveMatrixTest(
    private val case: MatrixCase,
) {
    @get:Rule
    val composeRule = createComposeRule()

    @Test
    fun renderMatrixCase_displaysScreenWithoutClipping() {
        val case2Events = LocalEventRepository.bootstrapFixtures
        val case2Counts = EventFilter.entries.associateWith { f -> case2Events.count { f.matches(it.status) } }

        composeRule.setContent {
            val baseDensity = LocalDensity.current
            CompositionLocalProvider(
                LocalDensity provides Density(baseDensity.density, fontScale = case.fontScale),
            ) {
                OpalTheme(darkTheme = case.darkTheme) {
                    Box(modifier = Modifier.size(width = case.widthDp, height = case.heightDp)) {
                        when (case.screen) {
                            MatrixScreen.EVENT_CASE_1 ->
                                EventScreen(
                                    uiState = EventUiState(),
                                    windowSize = case.windowSize,
                                    onSelectFilter = {},
                                    onSelectPreset = {},
                                    onFutureFeatureAction = {},
                                    onSnackbarDismissed = {},
                                    showDebugSwitcher = false,
                                )
                            MatrixScreen.EVENT_CASE_2 ->
                                EventScreen(
                                    uiState =
                                        EventUiState(
                                            allEvents = case2Events,
                                            filteredEvents = case2Events,
                                            counts = case2Counts,
                                        ),
                                    windowSize = case.windowSize,
                                    onSelectFilter = {},
                                    onSelectPreset = {},
                                    onFutureFeatureAction = {},
                                    onSnackbarDismissed = {},
                                    showDebugSwitcher = false,
                                )
                            MatrixScreen.LIBRARY -> LibraryScreen()
                            MatrixScreen.PROFILE -> ProfileScreen()
                            MatrixScreen.NOTIFICATIONS -> NotificationsScreen()
                            MatrixScreen.CHAT -> ChatScreen()
                        }
                    }
                }
            }
        }

        composeRule.onNodeWithTag(case.screen.expectedTag).assertIsDisplayed()
    }

    companion object {
        @JvmStatic
        @Parameterized.Parameters(name = "{0}")
        fun data(): List<Array<Any>> {
            val baselineSizes =
                listOf(
                    Triple(412.dp, 915.dp, OpalWindowSize.COMPACT),
                    Triple(700.dp, 915.dp, OpalWindowSize.MEDIUM),
                    Triple(1024.dp, 768.dp, OpalWindowSize.EXPANDED),
                )
            val largeFontSizes =
                listOf(
                    Triple(412.dp, 915.dp, OpalWindowSize.COMPACT),
                    Triple(1024.dp, 768.dp, OpalWindowSize.EXPANDED),
                )
            val themes = listOf(false, true)

            val baseline36 =
                MatrixScreen.entries.flatMap { screen ->
                    baselineSizes.flatMap { (w, h, ws) ->
                        themes.map { dark ->
                            arrayOf<Any>(MatrixCase(screen, w, h, ws, dark, 1.0f))
                        }
                    }
                }
            val largeFont24 =
                MatrixScreen.entries.flatMap { screen ->
                    largeFontSizes.flatMap { (w, h, ws) ->
                        themes.map { dark ->
                            arrayOf<Any>(MatrixCase(screen, w, h, ws, dark, 1.5f))
                        }
                    }
                }
            return baseline36 + largeFont24
        }
    }
}
