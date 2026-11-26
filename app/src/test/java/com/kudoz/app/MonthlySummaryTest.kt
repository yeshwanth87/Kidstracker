package com.kudoz.app

import com.kudoz.app.data.model.BehaviorEntry
import com.kudoz.app.data.model.KidProfile
import com.kudoz.app.data.model.MonthlySummary
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import java.time.YearMonth

class MonthlySummaryTest {

    private val testProfile = KidProfile(
        id = 1L,
        name = "Maya",
        avatarEmoji = "🦄",
        monthlyGoal = 100,
        rewardTitle = "Zoo Trip"
    )

    @Test
    fun calculatesCumulativeScoreAndBreakdownCorrectly() {
        val entries = listOf(
            BehaviorEntry(id = 1, profileId = 1, title = "Finished Homework", points = 15, notes = "All math done!"),
            BehaviorEntry(id = 2, profileId = 1, title = "Finished Homework", points = 15, notes = "Super fast"),
            BehaviorEntry(id = 3, profileId = 1, title = "Cleaned Room", points = 20, notes = ""),
            BehaviorEntry(id = 4, profileId = 1, title = "Too Much Screen Time", points = -10, notes = "Extra 30 mins"),
            BehaviorEntry(id = 5, profileId = 1, title = "Tantrum", points = -15, notes = "Before dinner")
        )

        val summary = MonthlySummary(
            yearMonth = YearMonth.of(2026, 11),
            profile = testProfile,
            entries = entries
        )

        assertEquals(50, summary.totalGoodPoints)
        assertEquals(-25, summary.totalUnwantedPoints)
        assertEquals(25, summary.netScore)
        assertEquals(3, summary.goodCount)
        assertEquals(2, summary.unwantedCount)
        assertFalse(summary.goalReached)
        assertEquals(75, summary.pointsRemainingToGoal)
        assertEquals("Finished Homework", summary.topGoodHabits.first().title)
        assertEquals(30, summary.topGoodHabits.first().totalPoints)
        assertEquals("Tantrum", summary.topUnwantedHabits.first().title)
    }

    @Test
    fun detectsGoalReachedAndFormatsShareableReport() {
        val entries = listOf(
            BehaviorEntry(id = 1, profileId = 1, title = "Helped with Chores", points = 60, notes = "Cleaned backyard"),
            BehaviorEntry(id = 2, profileId = 1, title = "Kind Words", points = 50, notes = "Shared toys")
        )

        val summary = MonthlySummary(
            yearMonth = YearMonth.of(2026, 11),
            profile = testProfile,
            entries = entries
        )

        assertTrue(summary.goalReached)
        assertEquals(0, summary.pointsRemainingToGoal)
        assertEquals("Super Champion", summary.rank.title)

        val report = summary.formatShareableReport()
        assertTrue(report.contains("Monthly Mission Report"))
        assertTrue(report.contains("Maya"))
        assertTrue(report.contains("+110 ⭐"))
        assertTrue(report.contains("Zoo Trip"))
        assertTrue(report.contains("Cleaned backyard"))
    }
}
