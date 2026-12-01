package com.jhonnyb.kindrep.data.mapper

import com.jhonnyb.kindrep.data.local.entity.RoutineEntity
import com.jhonnyb.kindrep.data.local.entity.RoutineExerciseEntity
import com.jhonnyb.kindrep.domain.model.ExerciseExecutionMode
import com.jhonnyb.kindrep.domain.model.Routine
import com.jhonnyb.kindrep.domain.model.RoutineExercise

internal fun RoutineEntity.toDomain(): Routine = Routine(
    id = id,
    name = name,
    dailyTargetCount = dailyTargetCount,
    breakDurationSeconds = breakDurationSeconds,
    createdAtEpochMilliseconds = createdAtEpochMilliseconds,
    isArchived = isArchived,
)

internal fun Routine.toEntity(): RoutineEntity = RoutineEntity(
    id = id,
    name = name,
    dailyTargetCount = dailyTargetCount,
    breakDurationSeconds = breakDurationSeconds,
    createdAtEpochMilliseconds = createdAtEpochMilliseconds,
    isArchived = isArchived,
)

internal fun RoutineExerciseEntity.toDomain(): RoutineExercise = RoutineExercise(
    id = id,
    routineId = routineId,
    exerciseId = exerciseId,
    orderIndex = orderIndex,
    mode = ExerciseExecutionMode.entries.firstOrNull { it.name == mode }
        ?: ExerciseExecutionMode.REPETITIONS,
    targetRepetitions = targetRepetitions,
    holdSeconds = holdSeconds,
    sets = sets,
    repetitionPaceSeconds = repetitionPaceSeconds,
    practitionerNote = practitionerNote,
)

internal fun RoutineExercise.toEntity(): RoutineExerciseEntity = RoutineExerciseEntity(
    id = id,
    routineId = routineId,
    exerciseId = exerciseId,
    orderIndex = orderIndex,
    mode = mode.name,
    targetRepetitions = targetRepetitions,
    holdSeconds = holdSeconds,
    sets = sets,
    repetitionPaceSeconds = repetitionPaceSeconds,
    practitionerNote = practitionerNote,
)
