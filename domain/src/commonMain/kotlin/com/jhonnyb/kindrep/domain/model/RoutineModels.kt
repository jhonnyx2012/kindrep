package com.jhonnyb.kindrep.domain.model

import kotlin.math.ceil

data class Routine(
    val id: String,
    val name: String,
    val dailyTargetCount: Int,
    val breakDurationSeconds: Int,
    val createdAtEpochMilliseconds: Long,
    val isArchived: Boolean = false,
)

data class RoutineExercise(
    val id: String,
    val routineId: String,
    val exerciseId: String,
    val orderIndex: Int,
    val mode: ExerciseExecutionMode,
    val targetRepetitions: Int,
    val holdSeconds: Int,
    val sets: Int,
    val repetitionPaceSeconds: Float? = null,
    val practitionerNote: String? = null,
)

data class RoutineExerciseDetail(
    val routineExercise: RoutineExercise,
    val exercise: Exercise,
) {
    val effectiveRepetitionPaceSeconds: Float
        get() = routineExercise.repetitionPaceSeconds?.takeIf { it > 0f }
            ?: run {
                val baseMovementSeconds =
                    (exercise.defaultRepetitionPaceSeconds - exercise.defaultHoldSeconds)
                        .coerceAtLeast(MINIMUM_MOVEMENT_SECONDS)
                (baseMovementSeconds + routineExercise.holdSeconds.coerceAtLeast(0))
                    .coerceAtLeast(MINIMUM_MOVEMENT_SECONDS)
            }

    val singleSideDurationSeconds: Int
        get() = when (routineExercise.mode) {
            ExerciseExecutionMode.TIMED_HOLD -> routineExercise.holdSeconds.coerceAtLeast(1)
            ExerciseExecutionMode.REPETITIONS -> {
                val safeRepetitions = routineExercise.targetRepetitions.coerceAtLeast(1)
                ceil(safeRepetitions * effectiveRepetitionPaceSeconds).toInt().coerceAtLeast(1)
            }
        }

    val singleSetDurationSeconds: Int
        get() = if (exercise.isBilateral) {
            singleSideDurationSeconds * 2 + GuidedExerciseItem.SWITCH_SIDES_TRANSITION_SECONDS
        } else {
            singleSideDurationSeconds
        }

    fun totalDurationSeconds(betweenSetBreakSeconds: Int = 0): Int {
        val safeSets = routineExercise.sets.coerceAtLeast(1)
        val safeBreakSeconds = betweenSetBreakSeconds.coerceAtLeast(0)
        return singleSetDurationSeconds * safeSets + (safeSets - 1) * safeBreakSeconds
    }

    companion object {
        private const val MINIMUM_MOVEMENT_SECONDS: Float = 1.0f
    }
}

data class RoutineWithExercises(
    val routine: Routine,
    val exercises: List<RoutineExerciseDetail>,
) {
    val estimatedDurationSeconds: Int
        get() {
            if (exercises.isEmpty()) return 0
            val safeBreakSeconds = routine.breakDurationSeconds.coerceAtLeast(0)
            return exercises.sumOf { it.totalDurationSeconds(safeBreakSeconds) } +
                exercises.size * safeBreakSeconds
        }

    val estimatedDurationMinutes: Int
        get() {
            if (exercises.isEmpty()) return 0
            return ((estimatedDurationSeconds + SECONDS_PER_HALF_MINUTE) / SECONDS_PER_MINUTE)
                .coerceAtLeast(1)
        }

    fun previewExerciseNames(maxVisible: Int = DEFAULT_MAX_PREVIEW_EXERCISES): List<String> =
        exercises.take(maxVisible.coerceAtLeast(0)).map { it.exercise.name }

    fun hiddenPreviewExerciseCount(maxVisible: Int = DEFAULT_MAX_PREVIEW_EXERCISES): Int =
        (exercises.size - maxVisible.coerceAtLeast(0)).coerceAtLeast(0)

    companion object {
        const val DEFAULT_MAX_PREVIEW_EXERCISES: Int = 5
        private const val SECONDS_PER_MINUTE: Int = 60
        private const val SECONDS_PER_HALF_MINUTE: Int = 30
    }
}
