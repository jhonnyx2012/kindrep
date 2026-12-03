package com.jhonnyb.recoveroo.data.local.entity

import androidx.room3.Entity
import androidx.room3.ForeignKey
import androidx.room3.Index
import androidx.room3.PrimaryKey

@Entity(
    tableName = "routine_exercises",
    foreignKeys = [
        ForeignKey(
            entity = RoutineEntity::class,
            parentColumns = ["id"],
            childColumns = ["routineId"],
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
        Index(value = ["routineId", "orderIndex"]),
        Index(value = ["exerciseId"]),
    ],
)
data class RoutineExerciseEntity(
    @PrimaryKey
    val id: String,
    val routineId: String,
    val exerciseId: String,
    val orderIndex: Int,
    val mode: String,
    val targetRepetitions: Int,
    val holdSeconds: Int,
    val sets: Int,
    val repetitionPaceSeconds: Float? = null,
    val practitionerNote: String?,
)
