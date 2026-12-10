package com.kudoz.app

import com.kudoz.app.data.model.AgeGroup
import com.kudoz.app.data.model.BehaviorEntry
import com.kudoz.app.data.model.ExplorerRealm
import com.kudoz.app.data.model.InsightsCalculator
import com.kudoz.app.data.model.KidProfile
import com.kudoz.app.data.model.RewardRedemption
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import java.time.LocalDate
import java.time.YearMonth
import java.time.ZoneId

class V14FeaturesTest {

    private val zone = ZoneId.of("UTC")

    private fun epochOn(date: LocalDate, hour: Int = 12): Long =
        date.atTime(hour, 0).atZone(zone).toInstant().toEpochMilli()

    @Test
    fun spendableWalletDeductsShopTreatsWithoutCountingMonthlyGoalBonus() {
        val entries = listOf(
            BehaviorEntry(id = 1L, profileId = 1L, title = "Homework", points = 60),
            BehaviorEntry(id = 2L, profileId = 1L, title = "Reading", points = 60),
            BehaviorEntry(id = 3L, profileId = 1L, title = "Screen Time", points = -15)
        )
        val redemptions = listOf(
            // Monthly goal claim has pointsSpent = 0 so it doesn't drain wallet
            RewardRedemption(
                id = 1L,
                profileId = 1L,
                yearMonth = "2026-11",
                rewardTitle = "Zoo Trip",
                starsTarget = 100,
                starsAchieved = 105,
                pointsSpent = 0
            ),
            // Reward Shop purchase spends 30 stars
            RewardRedemption(
                id = 2L,
                profileId = 1L,
                yearMonth = "2026-12",
                rewardTitle = "🍦 Ice Cream",
                starsTarget = 30,
                starsAchieved = 105,
                pointsSpent = 30
            )
        )

        val available = InsightsCalculator.computeSpendableStarWallet(entries, redemptions)
        assertEquals(75, available)
    }

    @Test
    fun todayQuestTitlesMatchOnlyPositiveEntriesOnTargetDay() {
        val today = LocalDate.of(2026, 12, 9)
        val entries = listOf(
            BehaviorEntry(id = 1L, profileId = 1L, title = "  Brushed Teeth ", points = 5, timestamp = epochOn(today)),
            BehaviorEntry(id = 2L, profileId = 1L, title = "Screen Time", points = -10, timestamp = epochOn(today)),
            BehaviorEntry(id = 3L, profileId = 1L, title = "Cleaned Room", points = 15, timestamp = epochOn(today.minusDays(1)))
        )

        val doneTitles = InsightsCalculator.computeTodayLoggedTitles(entries, today, zone)
        assertTrue(doneTitles.contains("brushed teeth"))
        assertFalse(doneTitles.contains("screen time"))
        assertFalse(doneTitles.contains("cleaned room"))
    }

    @Test
    fun weeklyActivityReturnsSevenDaysWithStarsAndZaps() {
        val today = LocalDate.of(2026, 12, 9)
        val entries = listOf(
            BehaviorEntry(id = 1L, profileId = 1L, title = "Homework", points = 15, timestamp = epochOn(today)),
            BehaviorEntry(id = 2L, profileId = 1L, title = "Late", points = -5, timestamp = epochOn(today)),
            BehaviorEntry(id = 3L, profileId = 1L, title = "Reading", points = 10, timestamp = epochOn(today.minusDays(3))),
            BehaviorEntry(id = 4L, profileId = 1L, title = "Old Entry", points = 25, timestamp = epochOn(today.minusDays(10)))
        )

        val points = InsightsCalculator.computeWeeklyActivity(entries, endDate = today, days = 7, zoneId = zone)
        assertEquals(7, points.size)
        assertEquals(today.minusDays(6), points.first().date)
        assertEquals(today, points.last().date)
        assertEquals(15, points.last().starsEarned)
        assertEquals(-5, points.last().zapsLogged)
        assertEquals(10, points.last().netPoints)
        assertEquals(10, points[3].starsEarned)
        assertEquals(25, points.sumOf { it.starsEarned })
    }

    @Test
    fun yearlyScrapbookCollectsUnlockedMilestonesAcrossMonths() {
        val profile = KidProfile(
            id = 1L,
            name = "Aria",
            ageGroup = AgeGroup.AGES_5_7.name,
            milestoneTheme = ExplorerRealm.ANIMAL_KINGDOM.name
        )
        val entries = listOf(
            // Nov 2026: +15 -> AGES_5_7 targets [3, 7, 12, 18...] => 3 unlocked
            BehaviorEntry(id = 1L, profileId = 1L, title = "Nov Win", points = 15, timestamp = epochOn(LocalDate.of(2026, 11, 10))),
            // Dec 2026: +8 -> targets [3, 7, 12...] => 2 unlocked
            BehaviorEntry(id = 2L, profileId = 1L, title = "Dec Win", points = 8, timestamp = epochOn(LocalDate.of(2026, 12, 5))),
            // Oct 2026: +2 -> below 3 => omitted
            BehaviorEntry(id = 3L, profileId = 1L, title = "Oct Win", points = 2, timestamp = epochOn(LocalDate.of(2026, 10, 4)))
        )

        val groups = InsightsCalculator.computeYearlyScrapbook(profile, entries, year = 2026, zoneId = zone)
        assertEquals(2, groups.size)
        assertEquals(YearMonth.of(2026, 12), groups[0].yearMonth)
        assertEquals(2, groups[0].unlockedMilestones.size)
        assertEquals(YearMonth.of(2026, 11), groups[1].yearMonth)
        assertEquals(3, groups[1].unlockedMilestones.size)
    }
}
