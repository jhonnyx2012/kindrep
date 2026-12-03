package com.jhonnyb.recoveroo.data.repository

import com.jhonnyb.recoveroo.data.local.database.AppDatabase
import com.jhonnyb.recoveroo.data.seed.ExerciseCatalogJsonSource
import com.jhonnyb.recoveroo.data.seed.ExerciseCatalogSeeder
import com.jhonnyb.recoveroo.domain.repository.ExerciseCatalogRepository
import com.jhonnyb.recoveroo.domain.repository.RoutineRepository
import com.jhonnyb.recoveroo.domain.repository.SessionLogRepository

class AppDatabaseRepositories(
    val exerciseCatalogRepository: ExerciseCatalogRepository,
    val routineRepository: RoutineRepository,
    val sessionLogRepository: SessionLogRepository,
)

internal fun createAppDatabaseRepositories(
    database: AppDatabase,
    jsonSource: ExerciseCatalogJsonSource,
): AppDatabaseRepositories {
    val exerciseDao = database.exerciseDao()
    val seeder = ExerciseCatalogSeeder(
        exerciseDao = exerciseDao,
        jsonSource = jsonSource,
    )
    return AppDatabaseRepositories(
        exerciseCatalogRepository = RoomExerciseCatalogRepository(
            exerciseDao = exerciseDao,
            onSeedCatalog = { seeder.seedIfNeeded() },
        ),
        routineRepository = RoomRoutineRepository(
            routineDao = database.routineDao(),
            exerciseDao = exerciseDao,
        ),
        sessionLogRepository = RoomSessionLogRepository(
            sessionLogDao = database.sessionLogDao(),
        ),
    )
}
