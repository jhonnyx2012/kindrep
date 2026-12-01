package com.jhonnyb.kindrep.data.local.database

import androidx.room3.ConstructedBy
import androidx.room3.Database
import androidx.room3.RoomDatabase
import androidx.room3.RoomDatabaseConstructor
import com.jhonnyb.kindrep.data.local.dao.ExerciseDao
import com.jhonnyb.kindrep.data.local.dao.RoutineDao
import com.jhonnyb.kindrep.data.local.dao.SessionLogDao
import com.jhonnyb.kindrep.data.local.entity.ExerciseEntity
import com.jhonnyb.kindrep.data.local.entity.RoutineEntity
import com.jhonnyb.kindrep.data.local.entity.RoutineExerciseEntity
import com.jhonnyb.kindrep.data.local.entity.SessionExerciseLogEntity
import com.jhonnyb.kindrep.data.local.entity.SessionLogEntity

@Database(
    entities = [
        ExerciseEntity::class,
        RoutineEntity::class,
        RoutineExerciseEntity::class,
        SessionLogEntity::class,
        SessionExerciseLogEntity::class,
    ],
    version = 2,
    exportSchema = true,
)
@ConstructedBy(KindrepDatabaseConstructor::class)
abstract class KindrepDatabase : RoomDatabase() {
    abstract fun exerciseDao(): ExerciseDao
    abstract fun routineDao(): RoutineDao
    abstract fun sessionLogDao(): SessionLogDao
}

@Suppress("KotlinNoActualForExpect")
expect object KindrepDatabaseConstructor : RoomDatabaseConstructor<KindrepDatabase> {
    override fun initialize(): KindrepDatabase
}
