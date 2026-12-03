package com.jhonnyb.recoveroo.domain.model

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertTrue

class RoutineOverviewTest {

    @Test
    fun routineBelowFourExerciseCapDisplaysAllExercisesWithZeroHiddenCount() {
        val routine = createRoutineWithExerciseCount(count = 3)

        assertEquals(3, routine.visibleExercises.size)
        assertEquals(0, routine.hiddenExerciseCount)
    }

    @Test
    fun routineAtExactFourExerciseBoundaryDisplaysAllExercisesWithZeroHiddenCount() {
        val routine = createRoutineWithExerciseCount(
            count = RoutineOverview.MAXIMUM_VISIBLE_EXERCISES,
        )

        assertEquals(RoutineOverview.MAXIMUM_VISIBLE_EXERCISES, routine.visibleExercises.size)
        assertEquals(0, routine.hiddenExerciseCount)
    }

    @Test
    fun routineExceedingFourExerciseCapTruncatesPreviewAndReportsRemainingCount() {
        val routine = createRoutineWithExerciseCount(count = 6)

        assertEquals(RoutineOverview.MAXIMUM_VISIBLE_EXERCISES, routine.visibleExercises.size)
        assertEquals(
            listOf("1. Exercise 1", "2. Exercise 2", "3. Exercise 3", "4. Exercise 4"),
            routine.visibleExercises.map { it.numberedTitle },
        )
        assertEquals(2, routine.hiddenExerciseCount)
    }

    @Test
    fun dailyProgressBadgeFormatsCompletedVersusPrescribedSessions() {
        val untouchedMorningPlan = createRoutineWithExerciseCount(
            count = 2,
            completedSessionsToday = 0,
            dailyTargetSessions = 3,
        )

        assertEquals("0 / 3", untouchedMorningPlan.dailyProgressBadge)
        assertFalse(untouchedMorningPlan.isGoalMetToday)
        assertEquals(3, untouchedMorningPlan.remainingSessionsToday)
        assertTrue(untouchedMorningPlan.canStartSession)
    }

    @Test
    fun goalMetTodayClampsRemainingSessionsToZeroAndAllowsRepeat() {
        val completedPlan = createRoutineWithExerciseCount(
            count = 2,
            completedSessionsToday = 3,
            dailyTargetSessions = 2,
        )
        val emptyPlan = createRoutineWithExerciseCount(
            count = 0,
            completedSessionsToday = 0,
            dailyTargetSessions = 1,
        )

        assertTrue(completedPlan.isGoalMetToday)
        assertEquals(0, completedPlan.remainingSessionsToday)
        assertFalse(emptyPlan.canStartSession)
    }

    private fun createRoutineWithExerciseCount(
        count: Int,
        completedSessionsToday: Int = 1,
        dailyTargetSessions: Int = 2,
    ): RoutineOverview = RoutineOverview(
        identifier = "test-routine",
        name = "Test Recovery Plan",
        estimatedMinutes = 6,
        breakDurationSeconds = 5,
        completedSessionsToday = completedSessionsToday,
        dailyTargetSessions = dailyTargetSessions,
        exercises = (1..count).map { index ->
            ExerciseSummary(
                orderNumber = index,
                title = "Exercise $index",
                targetDescription = "10 reps",
            )
        },
    )
}
