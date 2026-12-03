package com.jhonnyb.recoveroo.ui.screens.today

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.jhonnyb.recoveroo.domain.model.RoutineOverview
import com.jhonnyb.recoveroo.domain.model.WeekDayStatus
import com.jhonnyb.recoveroo.generated.resources.Res
import com.jhonnyb.recoveroo.generated.resources.app_name
import com.jhonnyb.recoveroo.generated.resources.today_empty_build_action
import com.jhonnyb.recoveroo.generated.resources.today_empty_subtitle
import com.jhonnyb.recoveroo.generated.resources.today_empty_title
import com.jhonnyb.recoveroo.generated.resources.today_greeting
import com.jhonnyb.recoveroo.generated.resources.today_safety_button_label
import com.jhonnyb.recoveroo.generated.resources.today_streak_badge
import com.jhonnyb.recoveroo.navigation.TopLevelDestination
import com.jhonnyb.recoveroo.presentation.today.TodayIntent
import com.jhonnyb.recoveroo.presentation.today.TodayScreenPhase
import com.jhonnyb.recoveroo.presentation.today.TodayState
import com.jhonnyb.recoveroo.ui.components.CompanionFigure
import com.jhonnyb.recoveroo.ui.components.CompanionPose
import com.jhonnyb.recoveroo.ui.components.CompanionStreakCard
import com.jhonnyb.recoveroo.ui.components.DefaultScreenMaxContentWidth
import com.jhonnyb.recoveroo.ui.components.MainNavigationScaffold
import com.jhonnyb.recoveroo.ui.components.RoutineSummaryCard
import com.jhonnyb.recoveroo.ui.theme.AppTheme
import com.jhonnyb.recoveroo.ui.theme.LocalAppPalette
import org.jetbrains.compose.resources.stringResource

private const val TODAY_HEADER_KEY = "today-header"
private const val TODAY_COMPANION_KEY = "today-companion"
private const val TODAY_EMPTY_KEY = "today-empty"

@Composable
fun TodayHomeScreen(
    state: TodayState,
    onIntent: (TodayIntent) -> Unit,
    modifier: Modifier = Modifier,
) {
    LazyColumn(
        modifier = modifier.fillMaxSize(),
        horizontalAlignment = Alignment.CenterHorizontally,
        contentPadding = PaddingValues(horizontal = 20.dp, vertical = 16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
        item(key = TODAY_HEADER_KEY, contentType = "header") {
            TodayHeaderRow(
                streakDayCount = state.streakDayCount,
                onOpenSafetyNotice = { onIntent(TodayIntent.OpenSafetyNotice) },
                modifier = Modifier
                    .widthIn(max = DefaultScreenMaxContentWidth)
                    .fillMaxWidth(),
            )
        }

        when (state.phase) {
            TodayScreenPhase.LOADING -> Unit

            TodayScreenPhase.EMPTY_DAY_ONE -> {
                item(key = TODAY_EMPTY_KEY, contentType = "empty") {
                    TodayEmptyStateCard(
                        onCreateFirstRoutine = { onIntent(TodayIntent.CreateFirstRoutine) },
                        modifier = Modifier
                            .widthIn(max = DefaultScreenMaxContentWidth)
                            .fillMaxWidth(),
                    )
                }
            }

            TodayScreenPhase.ACTIVE_ROUTINES,
            TodayScreenPhase.ALL_DONE_TODAY,
            -> {
                item(key = TODAY_COMPANION_KEY, contentType = "companion") {
                    CompanionStreakCard(
                        remainingSessionsToday = state.remainingSessionsToday,
                        isAllDoneToday = state.phase == TodayScreenPhase.ALL_DONE_TODAY,
                        weekDayStatuses = state.weekDayStatuses,
                        modifier = Modifier
                            .widthIn(max = DefaultScreenMaxContentWidth)
                            .fillMaxWidth(),
                    )
                }

                items(
                    items = state.routines,
                    key = { it.identifier },
                    contentType = { "routine-summary" },
                ) { routine ->
                    RoutineSummaryCard(
                        routine = routine,
                        onStartSession = { routineId ->
                            onIntent(TodayIntent.StartSession(routineId))
                        },
                        modifier = Modifier
                            .widthIn(max = DefaultScreenMaxContentWidth)
                            .fillMaxWidth(),
                    )
                }
            }
        }
    }
}

@Composable
private fun TodayHeaderRow(
    streakDayCount: Int,
    onOpenSafetyNotice: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Row(
        modifier = modifier,
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        TodayGreetingTitleBlock()
        Row(
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            if (streakDayCount > 0) {
                StreakBadge(streakDayCount = streakDayCount)
            }
            SafetyInformationButton(onClick = onOpenSafetyNotice)
        }
    }
}

@Composable
private fun TodayGreetingTitleBlock() {
    val palette = LocalAppPalette.current

    Column {
        Text(
            text = stringResource(Res.string.today_greeting),
            style = MaterialTheme.typography.bodyMedium,
            color = palette.textMuted,
        )
        Text(
            text = stringResource(Res.string.app_name),
            style = MaterialTheme.typography.headlineLarge,
            color = palette.textPrimary,
        )
    }
}

@Composable
private fun StreakBadge(streakDayCount: Int) {
    val palette = LocalAppPalette.current

    Box(
        modifier = Modifier
            .clip(RoundedCornerShape(9.dp))
            .background(palette.secondarySoft)
            .padding(horizontal = 12.dp, vertical = 6.dp),
    ) {
        Text(
            text = stringResource(Res.string.today_streak_badge, streakDayCount),
            style = MaterialTheme.typography.labelMedium,
            color = palette.secondary,
        )
    }
}

@Composable
private fun SafetyInformationButton(onClick: () -> Unit) {
    val palette = LocalAppPalette.current

    Box(
        modifier = Modifier
            .size(36.dp)
            .clip(CircleShape)
            .background(palette.surface)
            .border(1.dp, palette.border, CircleShape)
            .clickable(onClick = onClick),
        contentAlignment = Alignment.Center,
    ) {
        Text(
            text = stringResource(Res.string.today_safety_button_label),
            style = MaterialTheme.typography.labelMedium,
            color = palette.textPrimary,
        )
    }
}

@Composable
private fun TodayEmptyStateCard(
    onCreateFirstRoutine: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val palette = LocalAppPalette.current

    Surface(
        shape = RoundedCornerShape(14.dp),
        color = palette.surface,
        border = BorderStroke(1.dp, palette.border),
        modifier = modifier,
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 24.dp, vertical = 44.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(14.dp),
        ) {
            CompanionFigure(
                pose = CompanionPose.Welcome,
                modifier = Modifier.size(width = 160.dp, height = 120.dp),
            )
            Text(
                text = stringResource(Res.string.today_empty_title),
                style = MaterialTheme.typography.titleLarge.copy(fontSize = 22.sp),
                color = palette.textPrimary,
                textAlign = TextAlign.Center,
            )
            Text(
                text = stringResource(Res.string.today_empty_subtitle),
                style = MaterialTheme.typography.bodyMedium,
                color = palette.textMuted,
                textAlign = TextAlign.Center,
            )
            Button(
                onClick = onCreateFirstRoutine,
                shape = RoundedCornerShape(14.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = palette.primary,
                    contentColor = palette.onPrimary,
                ),
                modifier = Modifier
                    .padding(top = 8.dp)
                    .fillMaxWidth()
                    .height(56.dp),
            ) {
                Text(
                    text = stringResource(Res.string.today_empty_build_action),
                    style = MaterialTheme.typography.labelLarge,
                )
            }
        }
    }
}

@Preview(widthDp = 402, heightDp = 874)
@Composable
private fun TodayHomeScreenPreview() {
    AppTheme {
        MainNavigationScaffold(
            selectedDestination = TopLevelDestination.TODAY,
            onSelectDestination = {},
        ) {
            TodayHomeScreen(
                state = TodayState(
                    phase = TodayScreenPhase.ACTIVE_ROUTINES,
                    streakDayCount = 5,
                    remainingSessionsToday = 1,
                    weekDayStatuses = listOf(
                        WeekDayStatus.COMPLETED,
                        WeekDayStatus.COMPLETED,
                        WeekDayStatus.COMPLETED,
                        WeekDayStatus.COMPLETED,
                        WeekDayStatus.TODAY,
                        WeekDayStatus.INCOMPLETE,
                        WeekDayStatus.INCOMPLETE,
                    ),
                    routines = listOf(RoutineOverview.sampleLowerBackRecovery()),
                ),
                onIntent = {},
            )
        }
    }
}
