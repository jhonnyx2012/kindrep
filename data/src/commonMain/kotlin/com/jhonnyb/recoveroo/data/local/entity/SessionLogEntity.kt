package com.jhonnyb.recoveroo.data.local.entity

import androidx.room3.Entity
import androidx.room3.ForeignKey
import androidx.room3.Index
import androidx.room3.PrimaryKey

@Entity(
    tableName = "session_logs",
    foreignKeys = [
        ForeignKey(
            entity = RoutineEntity::class,
            parentColumns = ["id"],
            childColumns = ["routineId"],
            onDelete = ForeignKey.CASCADE,
        ),
    ],
    indices = [
        Index(value = ["routineId"]),
        Index(value = ["completedAtEpochMilliseconds"]),
    ],
)
data class SessionLogEntity(
    @PrimaryKey
    val id: String,
    val routineId: String,
    val startedAtEpochMilliseconds: Long,
    val completedAtEpochMilliseconds: Long,
    val totalDurationSeconds: Int,
    val completedExercises: Int,
    val totalExercises: Int,
    val painScore: Int?,
    val feelingTag: String?,
    val notes: String?,
)
