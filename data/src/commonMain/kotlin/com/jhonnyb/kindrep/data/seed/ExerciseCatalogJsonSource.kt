package com.jhonnyb.kindrep.data.seed

fun interface ExerciseCatalogJsonSource {
    suspend fun readExercisesJson(): String
}
