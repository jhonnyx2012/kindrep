package com.jhonnyb.kindrep.data.repository

import com.jhonnyb.kindrep.data.local.database.KindrepDatabase
import com.jhonnyb.kindrep.data.seed.ExerciseCatalogJsonSource
import com.jhonnyb.kindrep.data.seed.ExerciseCatalogSeeder
import com.jhonnyb.kindrep.domain.repository.ExerciseCatalogRepository
import com.jhonnyb.kindrep.domain.repository.RoutineRepository
import com.jhonnyb.kindrep.domain.repository.SessionLogRepository

class KindrepDatabaseRepositories(
    val exerciseCatalogRepository: ExerciseCatalogRepository,
    val routineRepository: RoutineRepository,
    val sessionLogRepository: SessionLogRepository,
)

internal fun createKindrepDatabaseRepositories(
    database: KindrepDatabase,
    jsonSource: ExerciseCatalogJsonSource,
): KindrepDatabaseRepositories {
    val exerciseDao = database.exerciseDao()
    val seeder = ExerciseCatalogSeeder(
        exerciseDao = exerciseDao,
        jsonSource = jsonSource,
    )
    return KindrepDatabaseRepositories(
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
