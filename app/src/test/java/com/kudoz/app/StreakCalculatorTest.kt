package com.kudoz.app

import com.kudoz.app.data.model.BehaviorEntry
import com.kudoz.app.data.model.StreakCalculator
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import java.time.LocalDate
import java.time.ZoneOffset

class StreakCalculatorTest {

    private fun epochOn(date: LocalDate): Long =
        date.atTime(12, 0).toInstant(ZoneOffset.UTC).toEpochMilli()

    @Test
    fun calculatesCurrentBestAndBadgeAcrossConsecutiveDays() {
        val today = LocalDate.of(2026, 12, 1)
        val entries = listOf(
            BehaviorEntry(id = 1, profileId = 1, title = "Day 1", points = 5, timestamp = epochOn(today.minusDays(2))),
            BehaviorEntry(id = 2, profileId = 1, title = "Day 2", points = 3, timestamp = epochOn(today.minusDays(1))),
            BehaviorEntry(id = 3, profileId = 1, title = "Day 3", points = 5, timestamp = epochOn(today))
        )

        val result = StreakCalculator.calculate(entries, referenceDate = today, zoneId = ZoneOffset.UTC)
        assertEquals(3, result.currentStreakDays)
        assertEquals(3, result.bestStreakDays)
        assertEquals(3, result.totalStarDays)
        assertTrue(result.isActiveToday)
        assertEquals("Spark Streak", result.badge?.title)
    }

    @Test
    fun keepsStreakAliveWhenLoggedYesterdayButNotYetToday() {
        val today = LocalDate.of(2026, 12, 1)
        val entries = (1L..7L).map { offset ->
            BehaviorEntry(
                id = offset,
                profileId = 1,
                title = "Good habit",
                points = 5,
                timestamp = epochOn(today.minusDays(offset))
            )
        }

        val result = StreakCalculator.calculate(entries, referenceDate = today, zoneId = ZoneOffset.UTC)
        assertEquals(7, result.currentStreakDays)
        assertEquals(7, result.bestStreakDays)
        assertFalse(result.isActiveToday)
        assertEquals("Week Comet", result.badge?.title)
    }

    @Test
    fun breaksStreakWhenDayHasNegativeOrZeroNetScore() {
        val today = LocalDate.of(2026, 12, 1)
        val entries = listOf(
            BehaviorEntry(id = 1, profileId = 1, title = "Old run 1", points = 5, timestamp = epochOn(today.minusDays(4))),
            BehaviorEntry(id = 2, profileId = 1, title = "Old run 2", points = 5, timestamp = epochOn(today.minusDays(3))),
            // Yesterday had +5 and -5 => net 0, so broken streak
            BehaviorEntry(id = 3, profileId = 1, title = "Star", points = 5, timestamp = epochOn(today.minusDays(1))),
            BehaviorEntry(id = 4, profileId = 1, title = "Zap", points = -5, timestamp = epochOn(today.minusDays(1))),
            BehaviorEntry(id = 5, profileId = 1, title = "Today Star", points = 5, timestamp = epochOn(today))
        )

        val result = StreakCalculator.calculate(entries, referenceDate = today, zoneId = ZoneOffset.UTC)
        assertEquals(1, result.currentStreakDays)
        assertEquals(2, result.bestStreakDays)
        assertNull(result.badge)
    }
}
