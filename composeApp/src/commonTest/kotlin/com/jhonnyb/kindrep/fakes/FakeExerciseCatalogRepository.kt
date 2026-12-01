package com.jhonnyb.kindrep.fakes

import com.jhonnyb.kindrep.domain.model.BodyArea
import com.jhonnyb.kindrep.domain.model.Exercise
import com.jhonnyb.kindrep.domain.repository.ExerciseCatalogRepository

class FakeExerciseCatalogRepository(
    private val exercises: List<Exercise> = emptyList(),
) : ExerciseCatalogRepository {

    var seedInvocationCount: Int = 0
        private set

    override suspend fun getAllExercises(): List<Exercise> = exercises

    override suspend fun getExercisesByBodyArea(bodyArea: BodyArea): List<Exercise> =
        exercises.filter { it.bodyArea == bodyArea }

    override suspend fun searchExercises(query: String): List<Exercise> {
        val trimmed = query.trim()
        if (trimmed.isEmpty()) return exercises
        return exercises.filter { it.name.contains(trimmed, ignoreCase = true) }
    }

    override suspend fun getExerciseById(id: String): Exercise? =
        exercises.firstOrNull { it.id == id }

    override suspend fun seedCatalogIfNeeded() {
        seedInvocationCount += 1
    }
}
