package com.jhonnyb.kindrep.domain.repository

import com.jhonnyb.kindrep.domain.model.BodyArea
import com.jhonnyb.kindrep.domain.model.Exercise

interface ExerciseCatalogRepository {
    suspend fun getAllExercises(): List<Exercise>

    suspend fun getExercisesByBodyArea(bodyArea: BodyArea): List<Exercise>

    suspend fun searchExercises(query: String): List<Exercise>

    suspend fun getExerciseById(id: String): Exercise?

    suspend fun seedCatalogIfNeeded()
}
