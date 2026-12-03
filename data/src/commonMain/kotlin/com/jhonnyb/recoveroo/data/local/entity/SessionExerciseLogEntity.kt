package com.jhonnyb.recoveroo.data.local.entity

import androidx.room3.Entity
import androidx.room3.ForeignKey
import androidx.room3.Index
import androidx.room3.PrimaryKey

@Entity(
    tableName = "session_exercise_logs",
    foreignKeys = [
        ForeignKey(
            entity = SessionLogEntity::class,
            parentColumns = ["id"],
            childColumns = ["sessionLogId"],
            onDelete = ForeignKey.CASCADE,
        ),
        ForeignKey(
            entity = ExerciseEntity::class,
            parentColumns = ["id"],
            childColumns = ["exerciseId"],
            onDelete = ForeignKey.RESTRICT,
        ),
    ],
    indices = [
        Index(value = ["sessionLogId"]),
        Index(value = ["exerciseId"]),
    ],
)
data class SessionExerciseLogEntity(
    @PrimaryKey
    val id: String,
    val sessionLogId: String,
    val exerciseId: String,
    val completedSets: Int,
    val completedRepetitionsOrSeconds: Int,
    val skipped: Boolean,
)
