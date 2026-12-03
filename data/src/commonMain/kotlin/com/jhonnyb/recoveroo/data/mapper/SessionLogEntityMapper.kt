package com.jhonnyb.recoveroo.data.mapper

import com.jhonnyb.recoveroo.data.local.entity.SessionExerciseLogEntity
import com.jhonnyb.recoveroo.data.local.entity.SessionLogEntity
import com.jhonnyb.recoveroo.domain.model.FeelingTag
import com.jhonnyb.recoveroo.domain.model.SessionExerciseLog
import com.jhonnyb.recoveroo.domain.model.SessionLog

internal fun SessionLogEntity.toDomain(): SessionLog = SessionLog(
    id = id,
    routineId = routineId,
    startedAtEpochMilliseconds = startedAtEpochMilliseconds,
    completedAtEpochMilliseconds = completedAtEpochMilliseconds,
    totalDurationSeconds = totalDurationSeconds,
    completedExercises = completedExercises,
    totalExercises = totalExercises,
    painScore = painScore,
    feelingTag = feelingTag?.let { rawTag ->
        FeelingTag.entries.firstOrNull { it.name == rawTag }
    },
    notes = notes,
)

internal fun SessionLog.toEntity(): SessionLogEntity = SessionLogEntity(
    id = id,
    routineId = routineId,
    startedAtEpochMilliseconds = startedAtEpochMilliseconds,
    completedAtEpochMilliseconds = completedAtEpochMilliseconds,
    totalDurationSeconds = totalDurationSeconds,
    completedExercises = completedExercises,
    totalExercises = totalExercises,
    painScore = painScore,
    feelingTag = feelingTag?.name,
    notes = notes,
)

internal fun SessionExerciseLogEntity.toDomain(): SessionExerciseLog = SessionExerciseLog(
    id = id,
    sessionLogId = sessionLogId,
    exerciseId = exerciseId,
    completedSets = completedSets,
    completedRepetitionsOrSeconds = completedRepetitionsOrSeconds,
    skipped = skipped,
)

internal fun SessionExerciseLog.toEntity(): SessionExerciseLogEntity = SessionExerciseLogEntity(
    id = id,
    sessionLogId = sessionLogId,
    exerciseId = exerciseId,
    completedSets = completedSets,
    completedRepetitionsOrSeconds = completedRepetitionsOrSeconds,
    skipped = skipped,
)
