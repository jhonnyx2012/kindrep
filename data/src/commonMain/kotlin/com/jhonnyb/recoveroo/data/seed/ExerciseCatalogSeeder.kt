package com.jhonnyb.recoveroo.data.seed

import com.jhonnyb.recoveroo.data.local.dao.ExerciseDao
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.serialization.json.Json

class ExerciseCatalogSeeder(
    private val exerciseDao: ExerciseDao,
    private val jsonSource: ExerciseCatalogJsonSource,
    private val json: Json = defaultSeedJson,
) {
    private val seedMutex = Mutex()
    private var hasSeededInProcess: Boolean = false

    suspend fun seedIfNeeded(force: Boolean = false) {
        seedMutex.withLock {
            if (hasSeededInProcess && !force) return
            val rawJson = jsonSource.readExercisesJson().trim()
            if (rawJson.isEmpty()) return
            val seedItems = json.decodeFromString<List<ExerciseSeedDto>>(rawJson)
            if (seedItems.isEmpty()) return
            exerciseDao.upsertAll(seedItems.map { it.toEntity() })
            hasSeededInProcess = true
        }
    }

    companion object {
        val defaultSeedJson: Json = Json {
            ignoreUnknownKeys = true
        }
    }
}
