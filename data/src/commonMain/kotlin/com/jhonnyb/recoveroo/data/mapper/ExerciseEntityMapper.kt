package com.jhonnyb.recoveroo.data.mapper

import com.jhonnyb.recoveroo.data.local.entity.ExerciseEntity
import com.jhonnyb.recoveroo.domain.model.BodyArea
import com.jhonnyb.recoveroo.domain.model.Exercise
import com.jhonnyb.recoveroo.domain.model.ExerciseExecutionMode
import kotlinx.serialization.json.Json

private val cuesJsonSerializer = Json {
    ignoreUnknownKeys = true
}

internal fun ExerciseEntity.toDomain(): Exercise = Exercise(
    id = id,
    name = name,
    bodyArea = BodyArea.entries.firstOrNull { it.name == bodyArea } ?: BodyArea.LOWER_BACK,
    mediaKey = mediaKey,
    audioCueKey = audioCueKey,
    isBilateral = isBilateral,
    defaultMode = ExerciseExecutionMode.entries.firstOrNull { it.name == defaultMode }
        ?: ExerciseExecutionMode.REPETITIONS,
    defaultRepetitions = defaultRepetitions,
    defaultSets = defaultSets,
    defaultHoldSeconds = defaultHoldSeconds,
    defaultRepetitionPaceSeconds = defaultRepetitionPaceSeconds,
    cues = decodeCuesJson(cuesJson),
)

internal fun Exercise.toEntity(): ExerciseEntity = ExerciseEntity(
    id = id,
    name = name,
    bodyArea = bodyArea.name,
    mediaKey = mediaKey,
    audioCueKey = audioCueKey,
    isBilateral = isBilateral,
    defaultMode = defaultMode.name,
    defaultRepetitions = defaultRepetitions,
    defaultSets = defaultSets,
    defaultHoldSeconds = defaultHoldSeconds,
    defaultRepetitionPaceSeconds = defaultRepetitionPaceSeconds,
    cuesJson = cuesJsonSerializer.encodeToString(cues),
)

internal fun decodeCuesJson(rawJson: String): List<String> =
    runCatching { cuesJsonSerializer.decodeFromString<List<String>>(rawJson) }
        .getOrDefault(emptyList())
