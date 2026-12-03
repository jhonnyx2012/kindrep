package com.jhonnyb.recoveroo.presentation.today

import androidx.compose.runtime.Immutable
import com.jhonnyb.recoveroo.domain.model.RoutineOverview
import com.jhonnyb.recoveroo.domain.model.WeekDayStatus

enum class TodayScreenPhase {
    LOADING,
    EMPTY_DAY_ONE,
    ACTIVE_ROUTINES,
    ALL_DONE_TODAY,
}

@Immutable
data class TodayState(
    val phase: TodayScreenPhase = TodayScreenPhase.LOADING,
    val streakDayCount: Int = 0,
    val remainingSessionsToday: Int = 0,
    val weekDayStatuses: List<WeekDayStatus> = emptyList(),
    val routines: List<RoutineOverview> = emptyList(),
)

sealed interface TodayIntent {
    data class StartSession(val routineId: String) : TodayIntent
    data object CreateFirstRoutine : TodayIntent
    data object OpenSafetyNotice : TodayIntent
}

sealed interface TodayEffect {
    data class NavigateToGuidedSession(val routineId: String) : TodayEffect
    data object NavigateToCreateRoutine : TodayEffect
    data object OpenSafetyNotice : TodayEffect
}
