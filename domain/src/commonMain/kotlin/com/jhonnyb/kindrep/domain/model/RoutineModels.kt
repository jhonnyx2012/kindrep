package com.jhonnyb.kindrep.domain.model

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
    val practitionerNote: String? = null,
)

data class RoutineExerciseDetail(
    val routineExercise: RoutineExercise,
    val exercise: Exercise,
)

data class RoutineWithExercises(
    val routine: Routine,
    val exercises: List<RoutineExerciseDetail>,
)
