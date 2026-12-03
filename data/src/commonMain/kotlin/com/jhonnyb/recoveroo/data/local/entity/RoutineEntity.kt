package com.jhonnyb.recoveroo.data.local.entity

import androidx.room3.Entity
import androidx.room3.PrimaryKey

@Entity(tableName = "routines")
data class RoutineEntity(
    @PrimaryKey
    val id: String,
    val name: String,
    val dailyTargetCount: Int,
    val breakDurationSeconds: Int,
    val createdAtEpochMilliseconds: Long,
    val isArchived: Boolean,
)
