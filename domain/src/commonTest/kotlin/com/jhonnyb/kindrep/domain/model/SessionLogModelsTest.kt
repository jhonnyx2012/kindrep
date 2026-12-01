package com.jhonnyb.kindrep.domain.model

import kotlin.test.Test
import kotlin.test.assertFailsWith
import kotlin.test.assertFalse
import kotlin.test.assertNull
import kotlin.test.assertTrue

class SessionLogModelsTest {

    @Test
    fun skippedCheckInAllowsNullPainScoreAndFeelingTag() {
        val session = createSessionLog(painScore = null, feelingTag = null)

        assertNull(session.painScore)
        assertNull(session.feelingTag)
        assertFalse(session.isHighPainCheckIn)
    }

    @Test
    fun painScoreBoundaryFlagsHighPainAtFourAndFiveOnly() {
        assertFalse(createSessionLog(painScore = 1).isHighPainCheckIn)
        assertFalse(createSessionLog(painScore = 3).isHighPainCheckIn)
        assertTrue(createSessionLog(painScore = 4).isHighPainCheckIn)
        assertTrue(createSessionLog(painScore = 5).isHighPainCheckIn)
    }

    @Test
    fun outOfRangePainScoreOrNegativeCountsAreRejected() {
        assertFailsWith<IllegalArgumentException> { createSessionLog(painScore = 0) }
        assertFailsWith<IllegalArgumentException> { createSessionLog(painScore = 6) }
        assertFailsWith<IllegalArgumentException> { createSessionLog(totalDurationSeconds = -1) }
        assertFailsWith<IllegalArgumentException> { createSessionLog(completedExercises = -1) }
        assertFailsWith<IllegalArgumentException> { createSessionLog(totalExercises = -1) }
    }

    private fun createSessionLog(
        painScore: Int? = 2,
        feelingTag: FeelingTag? = FeelingTag.MANAGEABLE,
        totalDurationSeconds: Int = 600,
        completedExercises: Int = 4,
        totalExercises: Int = 4,
    ): SessionLog = SessionLog(
        id = "session-1",
        routineId = "routine-1",
        startedAtEpochMilliseconds = 1_000L,
        completedAtEpochMilliseconds = 601_000L,
        totalDurationSeconds = totalDurationSeconds,
        completedExercises = completedExercises,
        totalExercises = totalExercises,
        painScore = painScore,
        feelingTag = feelingTag,
        notes = null,
    )
}
