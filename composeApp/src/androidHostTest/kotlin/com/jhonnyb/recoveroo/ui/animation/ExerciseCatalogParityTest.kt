package com.jhonnyb.recoveroo.ui.animation

import com.jhonnyb.recoveroo.data.seed.ExerciseCatalogSeeder
import com.jhonnyb.recoveroo.data.seed.ExerciseSeedDto
import com.jhonnyb.recoveroo.domain.model.BodyArea
import com.jhonnyb.recoveroo.domain.model.ExerciseExecutionMode
import java.io.File
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

class ExerciseCatalogParityTest {

    @Test
    fun bundledExercisesJsonMatchesChoreographyAndCopyCatalogsOneToOne() {
        val exercisesJsonFile = resolveExercisesJsonFile()
        assertTrue(
            exercisesJsonFile.exists(),
            "Expected exercises.json at ${exercisesJsonFile.absolutePath}",
        )

        val entries = ExerciseCatalogSeeder.defaultSeedJson.decodeFromString<List<ExerciseSeedDto>>(
            exercisesJsonFile.readText(),
        )
        val expectedMediaKeys = ExerciseChoreographyCatalog.allSpecs.map { it.mediaKey }.toSet()
        val seededMediaKeys = entries.map { it.mediaKey }
        val seededIds = entries.map { it.id }

        assertEquals(expectedMediaKeys.size, entries.size, "Expected 29 exercises in exercises.json")
        assertEquals(seededIds.size, seededIds.toSet().size, "Duplicate exercise id detected in exercises.json")
        assertEquals(seededMediaKeys.size, seededMediaKeys.toSet().size, "Duplicate mediaKey detected in exercises.json")
        assertEquals(expectedMediaKeys, seededMediaKeys.toSet(), "exercises.json mediaKeys drifted from ExerciseChoreographyCatalog")

        val validBodyAreas = BodyArea.entries.map { it.name }.toSet()
        val validModes = ExerciseExecutionMode.entries.map { it.name }.toSet()

        entries.forEach { entry ->
            assertTrue(entry.bodyArea in validBodyAreas, "Invalid bodyArea '${entry.bodyArea}' on ${entry.id}")
            assertTrue(entry.defaultMode in validModes, "Invalid defaultMode '${entry.defaultMode}' on ${entry.id}")
            assertTrue(entry.defaultRepetitions > 0, "defaultRepetitions must be positive on ${entry.id}")
            assertTrue(entry.defaultSets > 0, "defaultSets must be positive on ${entry.id}")
            assertTrue(entry.defaultHoldSeconds > 0, "defaultHoldSeconds must be positive on ${entry.id}")
            assertTrue(entry.defaultRepetitionPaceSeconds > 0f, "defaultRepetitionPaceSeconds must be positive on ${entry.id}")
            assertTrue(entry.cues.isNotEmpty(), "cues must not be empty on ${entry.id}")
            ExerciseCopyCatalog.resolve(entry.mediaKey)
        }
    }

    private fun resolveExercisesJsonFile(): File {
        val workingDirectory = File(System.getProperty("user.dir") ?: ".")
        val directPath = File(workingDirectory, "src/commonMain/composeResources/files/exercises.json")
        if (directPath.exists()) return directPath
        return File(workingDirectory, "composeApp/src/commonMain/composeResources/files/exercises.json")
    }
}
