package com.opallive.app.feature.event

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.painter.Painter
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.opallive.app.BuildConfig
import com.opallive.app.R
import com.opallive.app.navigation.OpalWindowSize
import com.opallive.core.designsystem.components.EmptyStateCard
import com.opallive.core.designsystem.components.EventListCard
import com.opallive.core.designsystem.components.FilterChipRow
import com.opallive.core.designsystem.components.HeroBannerCard
import com.opallive.core.designsystem.components.OpalBadgeStatus
import com.opallive.core.designsystem.components.OpalFeedbackState
import com.opallive.core.designsystem.components.OpalFilterChipItem
import com.opallive.core.designsystem.components.OpalIcons
import com.opallive.core.designsystem.components.OpalSnackbar
import com.opallive.core.designsystem.components.PracticeLiveHeroCard
import com.opallive.core.designsystem.components.StateFeedbackView
import com.opallive.core.designsystem.theme.OpalAccessibility
import com.opallive.core.designsystem.theme.OpalShapeTokens
import com.opallive.core.designsystem.theme.OpalSpacing
import com.opallive.core.designsystem.theme.OpalThemeTokens
import com.opallive.core.designsystem.theme.OpalTypography
import com.opallive.core.model.EventFilter
import com.opallive.core.model.EventStatus
import kotlinx.coroutines.delay

@Composable
fun EventScreen(
    uiState: EventUiState,
    windowSize: OpalWindowSize,
    onSelectFilter: (EventFilter) -> Unit,
    onSelectPreset: (EventFixturePreset) -> Unit,
    onFutureFeatureAction: () -> Unit,
    onSnackbarDismissed: () -> Unit,
    modifier: Modifier = Modifier,
    showDebugSwitcher: Boolean = BuildConfig.DEBUG,
) {
    val colors = OpalThemeTokens.colors

    LaunchedEffect(uiState.snackbarMessage) {
        if (uiState.snackbarMessage != null) {
            delay(3_000)
            onSnackbarDismissed()
        }
    }

    Box(
        modifier =
            modifier
                .fillMaxSize()
                .background(colors.canvasBase)
                .testTag("event_screen_root"),
    ) {
        Column(
            modifier =
                Modifier
                    .fillMaxSize()
                    .padding(horizontal = OpalSpacing.md, vertical = OpalSpacing.md),
            verticalArrangement = Arrangement.spacedBy(OpalSpacing.md),
        ) {
            EventHeaderRow(onCreateEventClick = onFutureFeatureAction)

            if (showDebugSwitcher) {
                DebugFixtureSwitcher(
                    selectedPreset = uiState.preset,
                    onSelectPreset = onSelectPreset,
                )
            }

            when {
                uiState.isLoading -> {
                    Box(
                        modifier = Modifier.fillMaxWidth().weight(1f),
                        contentAlignment = Alignment.Center,
                    ) {
                        StateFeedbackView(state = OpalFeedbackState.Loading)
                    }
                }

                uiState.isError -> {
                    Box(
                        modifier = Modifier.fillMaxWidth().weight(1f),
                        contentAlignment = Alignment.Center,
                    ) {
                        StateFeedbackView(
                            state = OpalFeedbackState.Error(),
                            onRetryClick = onFutureFeatureAction,
                        )
                    }
                }

                uiState.allEvents.isEmpty() -> {
                    EventCase1EmptyContent(
                        windowSize = windowSize,
                        onFutureFeatureAction = onFutureFeatureAction,
                        modifier = Modifier.weight(1f),
                    )
                }

                else -> {
                    EventCase2ActiveContent(
                        uiState = uiState,
                        windowSize = windowSize,
                        onSelectFilter = onSelectFilter,
                        onFutureFeatureAction = onFutureFeatureAction,
                        modifier = Modifier.weight(1f),
                    )
                }
            }
        }

        val snackbarMessage = uiState.snackbarMessage
        if (snackbarMessage != null) {
            val bottomPadding = if (windowSize == OpalWindowSize.COMPACT) 108.dp else 24.dp
            Box(
                modifier =
                    Modifier
                        .align(Alignment.BottomCenter)
                        .padding(horizontal = OpalSpacing.md, vertical = bottomPadding),
            ) {
                OpalSnackbar(message = snackbarMessage)
            }
        }
    }
}

@Composable
private fun EventHeaderRow(onCreateEventClick: () -> Unit) {
    val colors = OpalThemeTokens.colors
    Row(
        modifier = Modifier.fillMaxWidth().testTag("event_header_row"),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = "My Events",
                style = OpalTypography.headlineSmall,
                color = colors.onSurface,
            )
            Text(
                text = "Create, schedule and go live with OpalLive.",
                style = OpalTypography.labelMedium.copy(fontSize = 13.sp, fontWeight = FontWeight.Normal),
                color = colors.onSurfaceVar,
            )
        }
        Spacer(modifier = Modifier.width(OpalSpacing.sm))
        Button(
            onClick = onCreateEventClick,
            shape = OpalShapeTokens.Pill,
            colors =
                ButtonDefaults.buttonColors(
                    containerColor = colors.amethystPrimary,
                    contentColor = Color.White,
                ),
            contentPadding = PaddingValues(horizontal = OpalSpacing.md, vertical = 10.dp),
            modifier =
                Modifier
                    .heightIn(min = OpalAccessibility.MinTouchTarget)
                    .testTag("event_create_button"),
        ) {
            Icon(
                imageVector = OpalIcons.Add,
                contentDescription = null,
                modifier = Modifier.size(16.dp),
            )
            Spacer(modifier = Modifier.width(6.dp))
            Text(
                text = "Create Event",
                style = OpalTypography.labelLarge,
            )
        }
    }
}

@Composable
private fun DebugFixtureSwitcher(
    selectedPreset: EventFixturePreset,
    onSelectPreset: (EventFixturePreset) -> Unit,
) {
    Column(
        modifier = Modifier.fillMaxWidth().testTag("debug_fixture_switcher"),
        verticalArrangement = Arrangement.spacedBy(4.dp),
    ) {
        Text(
            text = "DEBUG PREVIEW STATE",
            style = OpalTypography.labelMedium.copy(fontSize = 10.sp),
            color = OpalThemeTokens.colors.onSurfaceVar,
        )
        FilterChipRow(
            items =
                EventFixturePreset.entries.map { preset ->
                    OpalFilterChipItem(
                        id = preset.name,
                        label = preset.label,
                    )
                },
            selectedId = selectedPreset.name,
            onSelect = { id -> onSelectPreset(EventFixturePreset.valueOf(id)) },
        )
    }
}

@Composable
private fun EventCase1EmptyContent(
    windowSize: OpalWindowSize,
    onFutureFeatureAction: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val colors = OpalThemeTokens.colors
    val heroMinHeight =
        when (windowSize) {
            OpalWindowSize.COMPACT -> 200.dp
            OpalWindowSize.MEDIUM -> 280.dp
            OpalWindowSize.EXPANDED -> 264.dp
        }

    Column(
        modifier =
            modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .testTag("event_case1_container"),
        verticalArrangement = Arrangement.spacedBy(OpalSpacing.md),
    ) {
        HeroBannerCard(
            onStartFreeTestClick = onFutureFeatureAction,
            artworkPainter = painterResource(R.drawable.hero_banner_v4),
            minHeight = heroMinHeight,
        )

        HorizontalDivider(thickness = 1.dp, color = colors.divider)

        EmptyStateCard(
            title = "Planning your first event?",
            body = "Schedule a live broadcast or run a private studio test before inviting your audience.",
            actionLabel = "Create Event →",
            onActionClick = onFutureFeatureAction,
        )

        HorizontalDivider(thickness = 1.dp, color = colors.divider)

        Surface(
            modifier = Modifier.fillMaxWidth().testTag("event_three_step_guide"),
            shape = OpalShapeTokens.Card,
            color = colors.cardElevated,
        ) {
            Column(
                modifier = Modifier.fillMaxWidth().padding(OpalSpacing.md),
                verticalArrangement = Arrangement.spacedBy(OpalSpacing.sm),
            ) {
                Text(
                    text = "Go live in 3 simple steps",
                    style = OpalTypography.labelLarge,
                    color = colors.onSurface,
                )
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(OpalSpacing.sm),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    StepPill("1. Create")
                    Icon(
                        imageVector = OpalIcons.ChevronRight,
                        contentDescription = null,
                        tint = colors.onSurfaceVar,
                        modifier = Modifier.size(16.dp),
                    )
                    StepPill("2. Prepare")
                    Icon(
                        imageVector = OpalIcons.ChevronRight,
                        contentDescription = null,
                        tint = colors.onSurfaceVar,
                        modifier = Modifier.size(16.dp),
                    )
                    StepPill("3. Invite")
                }
            }
        }
    }
}

@Composable
private fun StepPill(label: String) {
    val colors = OpalThemeTokens.colors
    Surface(
        shape = OpalShapeTokens.Pill,
        color = colors.navIndicator,
    ) {
        Text(
            text = label,
            style = OpalTypography.labelMedium,
            color = colors.amethystPrimary,
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
        )
    }
}

@Composable
private fun EventCase2ActiveContent(
    uiState: EventUiState,
    windowSize: OpalWindowSize,
    onSelectFilter: (EventFilter) -> Unit,
    onFutureFeatureAction: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val colors = OpalThemeTokens.colors
    val chips =
        listOf(
            OpalFilterChipItem(
                id = EventFilter.ALL.name,
                label = "All (${uiState.counts[EventFilter.ALL] ?: 0})",
            ),
            OpalFilterChipItem(
                id = EventFilter.UPCOMING.name,
                label = "Upcoming (${uiState.counts[EventFilter.UPCOMING] ?: 0})",
            ),
            OpalFilterChipItem(
                id = EventFilter.LIVE.name,
                label = "Live (${uiState.counts[EventFilter.LIVE] ?: 0})",
                showLiveDot = true,
            ),
            OpalFilterChipItem(
                id = EventFilter.PAST.name,
                label = "Past (${uiState.counts[EventFilter.PAST] ?: 0})",
            ),
        )

    Box(modifier = modifier.fillMaxWidth().testTag("event_case2_container")) {
        Column(
            modifier = Modifier.fillMaxSize(),
            verticalArrangement = Arrangement.spacedBy(OpalSpacing.md),
        ) {
            PracticeLiveHeroCard(
                onPracticeLiveClick = onFutureFeatureAction,
                artworkPainter = painterResource(R.drawable.practice_hero_v1),
                isHorizontal = windowSize != OpalWindowSize.COMPACT,
            )

            HorizontalDivider(thickness = 1.dp, color = colors.divider)

            FilterChipRow(
                items = chips,
                selectedId = uiState.selectedFilter.name,
                onSelect = { id -> onSelectFilter(EventFilter.valueOf(id)) },
            )

            LazyColumn(
                modifier = Modifier.fillMaxWidth().weight(1f).testTag("event_list"),
                verticalArrangement = Arrangement.spacedBy(OpalSpacing.sm),
                contentPadding = PaddingValues(bottom = 84.dp),
            ) {
                items(uiState.filteredEvents, key = { it.id }) { event ->
                    EventListCard(
                        title = event.title,
                        subtitle = "${event.dateTimeLabel} • ${event.audienceLabel}",
                        status = event.status.toBadgeStatus(),
                        onCardClick = onFutureFeatureAction,
                        onOverflowActionClick = { onFutureFeatureAction() },
                        thumbnailPainter = resolveThumbnailPainter(event.id),
                        thumbnailContentDescription =
                            if (event.id == "q3_town_hall") {
                                "Q3 Town Hall event thumbnail placeholder"
                            } else {
                                "${event.title} event thumbnail"
                            },
                    )
                }
            }
        }

        // ScrollFade / Bottom cue
        Box(
            modifier =
                Modifier
                    .align(Alignment.BottomCenter)
                    .fillMaxWidth()
                    .height(28.dp)
                    .background(
                        Brush.verticalGradient(
                            colors = listOf(Color.Transparent, colors.canvasBase),
                        ),
                    ).testTag("event_scroll_fade_bottom"),
        )
    }
}

@Composable
private fun resolveThumbnailPainter(eventId: String): Painter? =
    when (eventId) {
        "tech_summit_2026" -> painterResource(R.drawable.thumb_tech_summit)
        "product_launch_opallive" -> painterResource(R.drawable.thumb_product_launch)
        "annual_college_fest" -> painterResource(R.drawable.thumb_college_fest)
        else -> null // Q3 Town Hall uses the approved #E6D9F7 placeholder tile
    }

private fun EventStatus.toBadgeStatus(): OpalBadgeStatus =
    when (this) {
        EventStatus.LIVE -> OpalBadgeStatus.LIVE
        EventStatus.UPCOMING -> OpalBadgeStatus.UPCOMING
        EventStatus.PAST -> OpalBadgeStatus.PAST
    }
