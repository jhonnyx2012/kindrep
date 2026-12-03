package com.jhonnyb.recoveroo.data.seed

import com.jhonnyb.recoveroo.data.local.entity.ExerciseEntity
import kotlinx.serialization.Serializable
import kotlinx.serialization.json.Json

private val seedCuesJson = Json

@Serializable
data class ExerciseSeedDto(
    val id: String,
    val name: String,
    val bodyArea: String,
    val mediaKey: String,
    val audioCueKey: String,
    val isBilateral: Boolean,
    val defaultMode: String,
    val defaultRepetitions: Int,
    val defaultSets: Int,
    val defaultHoldSeconds: Int,
    val defaultRepetitionPaceSeconds: Float,
    val cues: List<String>,
) {
    fun toEntity(): ExerciseEntity = ExerciseEntity(
        id = id,
        name = name,
        bodyArea = bodyArea,
        mediaKey = mediaKey,
        audioCueKey = audioCueKey,
        isBilateral = isBilateral,
        defaultMode = defaultMode,
        defaultRepetitions = defaultRepetitions,
        defaultSets = defaultSets,
        defaultHoldSeconds = defaultHoldSeconds,
        defaultRepetitionPaceSeconds = defaultRepetitionPaceSeconds,
        cuesJson = seedCuesJson.encodeToString(cues),
    )
}
