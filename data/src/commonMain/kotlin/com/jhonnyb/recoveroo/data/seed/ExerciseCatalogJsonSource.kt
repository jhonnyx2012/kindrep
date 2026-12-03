package com.jhonnyb.recoveroo.data.seed

fun interface ExerciseCatalogJsonSource {
    suspend fun readExercisesJson(): String
}
