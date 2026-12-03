package com.jhonnyb.recoveroo.domain.model

enum class BodyArea {
    LOWER_BACK,
    HIPS_GLUTES,
    KNEES,
    CALVES_ANKLES,
    CORE,
    UPPER_BACK_SHOULDERS,
    NECK,
}

enum class ExerciseExecutionMode {
    REPETITIONS,
    TIMED_HOLD,
}

data class Exercise(
    val id: String,
    val name: String,
    val bodyArea: BodyArea,
    val mediaKey: String,
    val audioCueKey: String,
    val isBilateral: Boolean,
    val defaultMode: ExerciseExecutionMode,
    val defaultRepetitions: Int,
    val defaultSets: Int,
    val defaultHoldSeconds: Int,
    val defaultRepetitionPaceSeconds: Float,
    val cues: List<String>,
)
