package com.jhonnyb.recoveroo.data.local.dao

import androidx.room3.Dao
import androidx.room3.Insert
import androidx.room3.OnConflictStrategy
import androidx.room3.Query
import androidx.room3.Transaction
import androidx.room3.Update
import com.jhonnyb.recoveroo.data.local.entity.RoutineEntity
import com.jhonnyb.recoveroo.data.local.entity.RoutineExerciseEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface RoutineDao {

    @Query(
        """
        SELECT * FROM routines
        WHERE isArchived = 0
        ORDER BY createdAtEpochMilliseconds ASC
        """,
    )
    fun getActiveRoutinesFlow(): Flow<List<RoutineEntity>>

    @Query("SELECT * FROM routines WHERE id = :routineId LIMIT 1")
    fun getRoutineByIdFlow(routineId: String): Flow<RoutineEntity?>

    @Query("SELECT * FROM routines WHERE id = :routineId LIMIT 1")
    suspend fun getRoutineById(routineId: String): RoutineEntity?

    @Query(
        """
        SELECT * FROM routine_exercises
        ORDER BY routineId ASC, orderIndex ASC
        """,
    )
    fun getAllRoutineExercisesFlow(): Flow<List<RoutineExerciseEntity>>

    @Query(
        """
        SELECT * FROM routine_exercises
        WHERE routineId = :routineId
        ORDER BY orderIndex ASC
        """,
    )
    fun getRoutineExercisesFlow(routineId: String): Flow<List<RoutineExerciseEntity>>

    @Query(
        """
        SELECT * FROM routine_exercises
        WHERE routineId = :routineId
        ORDER BY orderIndex ASC
        """,
    )
    suspend fun getRoutineExercises(routineId: String): List<RoutineExerciseEntity>

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insertRoutineIgnore(routine: RoutineEntity): Long

    @Update
    suspend fun updateRoutine(routine: RoutineEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertRoutineExercises(exercises: List<RoutineExerciseEntity>)

    @Query("DELETE FROM routine_exercises WHERE routineId = :routineId")
    suspend fun deleteRoutineExercisesForRoutine(routineId: String)

    @Transaction
    suspend fun saveRoutineWithExercises(
        routine: RoutineEntity,
        exercises: List<RoutineExerciseEntity>,
    ) {
        val insertedRowId = insertRoutineIgnore(routine)
        if (insertedRowId == -1L) {
            updateRoutine(routine)
        }
        deleteRoutineExercisesForRoutine(routine.id)
        if (exercises.isNotEmpty()) {
            insertRoutineExercises(exercises)
        }
    }

    @Query("UPDATE routines SET isArchived = 1 WHERE id = :routineId")
    suspend fun archiveRoutine(routineId: String)

    @Query("DELETE FROM routines WHERE id = :routineId")
    suspend fun deleteRoutineById(routineId: String)
}
