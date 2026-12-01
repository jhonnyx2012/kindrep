package com.jhonnyb.kindrep.platform

import com.jhonnyb.kindrep.data.seed.ExerciseCatalogJsonSource
import com.jhonnyb.kindrep.generated.resources.Res

class ComposeResourceExerciseCatalogJsonSource : ExerciseCatalogJsonSource {
    override suspend fun readExercisesJson(): String =
        Res.readBytes(EXERCISES_CATALOG_RESOURCE_PATH).decodeToString()

    companion object {
        const val EXERCISES_CATALOG_RESOURCE_PATH: String = "files/exercises.json"
    }
}
