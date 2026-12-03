package com.jhonnyb.recoveroo.data.repository

import com.jhonnyb.recoveroo.data.local.dao.ExerciseDao
import com.jhonnyb.recoveroo.data.mapper.toDomain
import com.jhonnyb.recoveroo.domain.model.BodyArea
import com.jhonnyb.recoveroo.domain.model.Exercise
import com.jhonnyb.recoveroo.domain.repository.ExerciseCatalogRepository

class RoomExerciseCatalogRepository(
    private val exerciseDao: ExerciseDao,
    private val onSeedCatalog: suspend () -> Unit = {},
) : ExerciseCatalogRepository {

    override suspend fun getAllExercises(): List<Exercise> =
        exerciseDao.getAll().map { it.toDomain() }

    override suspend fun getExercisesByBodyArea(bodyArea: BodyArea): List<Exercise> =
        exerciseDao.getByBodyArea(bodyArea.name).map { it.toDomain() }

    override suspend fun searchExercises(query: String): List<Exercise> {
        val trimmedQuery = query.trim()
        val entities = if (trimmedQuery.isEmpty()) {
            exerciseDao.getAll()
        } else {
            exerciseDao.searchByName(trimmedQuery)
        }
        return entities.map { it.toDomain() }
    }

    override suspend fun getExerciseById(id: String): Exercise? =
        exerciseDao.getById(id)?.toDomain()

    override suspend fun seedCatalogIfNeeded() {
        onSeedCatalog()
    }
}
