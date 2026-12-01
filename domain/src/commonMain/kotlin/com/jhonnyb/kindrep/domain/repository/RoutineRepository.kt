package com.jhonnyb.kindrep.domain.repository

import com.jhonnyb.kindrep.domain.model.Routine
import com.jhonnyb.kindrep.domain.model.RoutineExercise
import com.jhonnyb.kindrep.domain.model.RoutineWithExercises
import kotlinx.coroutines.flow.Flow

interface RoutineRepository {
    fun getActiveRoutines(): Flow<List<RoutineWithExercises>>

    fun getRoutineByIdFlow(routineId: String): Flow<RoutineWithExercises?>

    suspend fun getRoutineById(routineId: String): RoutineWithExercises?

    suspend fun saveRoutine(
        routine: Routine,
        exercises: List<RoutineExercise>,
    )

    suspend fun archiveRoutine(routineId: String)

    suspend fun deleteRoutine(routineId: String)
}
