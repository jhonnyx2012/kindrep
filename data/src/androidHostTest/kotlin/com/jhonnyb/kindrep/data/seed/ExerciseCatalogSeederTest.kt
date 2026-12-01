package com.jhonnyb.kindrep.data.seed

import androidx.room3.Room
import androidx.sqlite.driver.bundled.BundledSQLiteDriver
import com.jhonnyb.kindrep.data.local.database.KindrepDatabase
import com.jhonnyb.kindrep.data.repository.RoomExerciseCatalogRepository
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.test.runTest
import kotlin.test.AfterTest
import kotlin.test.BeforeTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNotNull

class ExerciseCatalogSeederTest {

    private lateinit var database: KindrepDatabase

    @BeforeTest
    fun setUp() {
        database = Room.inMemoryDatabaseBuilder<KindrepDatabase>()
            .setDriver(BundledSQLiteDriver())
            .setQueryCoroutineContext(Dispatchers.IO)
            .build()
    }

    @AfterTest
    fun tearDown() {
        database.close()
    }

    @Test
    fun seedingPopulatesCatalogAndIdempotentReseedUpdatesWithoutDuplicatingRows() = runTest {
        var jsonReads = 0
        var activeJson = """
            [
              {
                "id": "ex-cat-cow",
                "name": "Cat-Cow",
                "bodyArea": "LOWER_BACK",
                "mediaKey": "cat_cow",
                "audioCueKey": "cue_cat_cow",
                "isBilateral": false,
                "defaultMode": "REPETITIONS",
                "defaultRepetitions": 5,
                "defaultSets": 2,
                "defaultHoldSeconds": 5,
                "defaultRepetitionPaceSeconds": 8.0,
                "cues": ["Move slowly with breath"]
              }
            ]
        """.trimIndent()

        val seeder = ExerciseCatalogSeeder(
            exerciseDao = database.exerciseDao(),
            jsonSource = ExerciseCatalogJsonSource {
                jsonReads += 1
                activeJson
            },
        )
        val repository = RoomExerciseCatalogRepository(
            exerciseDao = database.exerciseDao(),
            onSeedCatalog = { seeder.seedIfNeeded() },
        )

        repository.seedCatalogIfNeeded()
        repository.seedCatalogIfNeeded()
        assertEquals(1, jsonReads)
        assertEquals(1, database.exerciseDao().count())

        activeJson = """
            [
              {
                "id": "ex-cat-cow",
                "name": "Cat-Cow Gentle",
                "bodyArea": "LOWER_BACK",
                "mediaKey": "cat_cow",
                "audioCueKey": "cue_cat_cow",
                "isBilateral": false,
                "defaultMode": "REPETITIONS",
                "defaultRepetitions": 6,
                "defaultSets": 2,
                "defaultHoldSeconds": 5,
                "defaultRepetitionPaceSeconds": 8.0,
                "cues": ["Move slowly with breath", "Keep shoulders relaxed"]
              },
              {
                "id": "ex-bird-dog",
                "name": "Bird Dog",
                "bodyArea": "CORE",
                "mediaKey": "bird_dog",
                "audioCueKey": "cue_bird_dog",
                "isBilateral": true,
                "defaultMode": "REPETITIONS",
                "defaultRepetitions": 8,
                "defaultSets": 2,
                "defaultHoldSeconds": 3,
                "defaultRepetitionPaceSeconds": 5.5,
                "cues": ["Keep hips level"]
              }
            ]
        """.trimIndent()

        seeder.seedIfNeeded(force = true)

        assertEquals(2, database.exerciseDao().count())
        val updatedCatCow = repository.getExerciseById("ex-cat-cow")
        assertNotNull(updatedCatCow)
        assertEquals("Cat-Cow Gentle", updatedCatCow.name)
        assertEquals(6, updatedCatCow.defaultRepetitions)
        assertEquals(2, updatedCatCow.cues.size)
    }

    @Test
    fun blankCatalogJsonLeavesDatabaseEmptyWithoutThrowing() = runTest {
        val seeder = ExerciseCatalogSeeder(
            exerciseDao = database.exerciseDao(),
            jsonSource = ExerciseCatalogJsonSource { "   " },
        )

        seeder.seedIfNeeded()

        assertEquals(0, database.exerciseDao().count())
    }
}
