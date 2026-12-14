package com.kudoz.app.data.model

import java.time.Instant
import java.time.LocalDate
import java.time.YearMonth
import java.time.ZoneId
import java.time.format.TextStyle
import java.util.Locale

data class DailyActivityPoint(
    val date: LocalDate,
    val shortDayLabel: String,
    val starsEarned: Int,
    val zapsLogged: Int,
    val netPoints: Int
)

data class MonthlyScrapbookGroup(
    val yearMonth: YearMonth,
    val netScore: Int,
    val totalInMonth: Int,
    val unlockedMilestones: List<ExplorerMilestone>
)

object InsightsCalculator {

    fun computeSpendableStarWallet(
        allEntries: List<BehaviorEntry>,
        redemptions: List<RewardRedemption>
    ): Int {
        val totalLifetimeNet = allEntries.sumOf { it.points }
        val totalSpent = redemptions.sumOf { it.pointsSpent.coerceAtLeast(0) }
        return (totalLifetimeNet - totalSpent).coerceAtLeast(0)
    }

    fun computeTodayLoggedTitles(
        entries: List<BehaviorEntry>,
        today: LocalDate = LocalDate.now(),
        zoneId: ZoneId = ZoneId.systemDefault()
    ): Set<String> {
        return entries
            .filter { entry ->
                entry.points > 0 &&
                    Instant.ofEpochMilli(entry.timestamp).atZone(zoneId).toLocalDate() == today
            }
            .map { it.title.trim().lowercase(Locale.getDefault()) }
            .toSet()
    }

    fun computeEntriesForDate(
        entries: List<BehaviorEntry>,
        date: LocalDate,
        zoneId: ZoneId = ZoneId.systemDefault()
    ): List<BehaviorEntry> {
        return entries
            .filter { entry ->
                Instant.ofEpochMilli(entry.timestamp).atZone(zoneId).toLocalDate() == date
            }
            .sortedByDescending { it.timestamp }
    }

    fun computeLoggedEntriesByTitleForDate(
        entries: List<BehaviorEntry>,
        date: LocalDate,
        zoneId: ZoneId = ZoneId.systemDefault()
    ): Map<String, BehaviorEntry> {
        val result = mutableMapOf<String, BehaviorEntry>()
        computeEntriesForDate(entries, date, zoneId).forEach { entry ->
            val key = entry.title.trim().lowercase(Locale.getDefault())
            if (key !in result) {
                result[key] = entry
            }
        }
        return result
    }

    fun computeDatesWithEntries(
        entries: List<BehaviorEntry>,
        month: YearMonth,
        zoneId: ZoneId = ZoneId.systemDefault()
    ): Set<LocalDate> {
        return entries
            .map { Instant.ofEpochMilli(it.timestamp).atZone(zoneId).toLocalDate() }
            .filter { YearMonth.from(it) == month }
            .toSet()
    }

    fun computeWeeklyActivity(
        entries: List<BehaviorEntry>,
        endDate: LocalDate = LocalDate.now(),
        days: Int = 7,
        zoneId: ZoneId = ZoneId.systemDefault()
    ): List<DailyActivityPoint> {
        val startDate = endDate.minusDays((days - 1).toLong())
        val byDate = entries
            .map { entry ->
                Instant.ofEpochMilli(entry.timestamp).atZone(zoneId).toLocalDate() to entry.points
            }
            .filter { (date, _) -> !date.isBefore(startDate) && !date.isAfter(endDate) }
            .groupBy({ it.first }, { it.second })

        return (0 until days).map { offset ->
            val date = startDate.plusDays(offset.toLong())
            val pointsList = byDate[date].orEmpty()
            val earned = pointsList.filter { it > 0 }.sum()
            val zaps = pointsList.filter { it < 0 }.sum()
            DailyActivityPoint(
                date = date,
                shortDayLabel = date.dayOfWeek.getDisplayName(TextStyle.NARROW, Locale.getDefault()),
                starsEarned = earned,
                zapsLogged = zaps,
                netPoints = earned + zaps
            )
        }
    }

    fun computeYearlyScrapbook(
        profile: KidProfile,
        allEntries: List<BehaviorEntry>,
        overrides: Map<String, MilestoneOverride> = emptyMap(),
        year: Int = LocalDate.now().year,
        zoneId: ZoneId = ZoneId.systemDefault()
    ): List<MonthlyScrapbookGroup> {
        val realm = profile.explorerRealmEnum
        val ageGroup = profile.ageGroupEnum

        val entriesByMonth = allEntries
            .groupBy { entry ->
                YearMonth.from(Instant.ofEpochMilli(entry.timestamp).atZone(zoneId).toLocalDate())
            }
            .filterKeys { it.year == year }

        return entriesByMonth
            .entries
            .sortedByDescending { it.key }
            .mapNotNull { (ym, monthEntries) ->
                val netScore = monthEntries.sumOf { it.points }
                val allInMonth = ExplorerCatalog.getMilestonesForMonth(
                    realm = realm,
                    ageGroup = ageGroup,
                    month = ym.monthValue,
                    overrides = overrides
                )
                val unlocked = allInMonth.filter { netScore >= it.requiredStars }
                if (unlocked.isEmpty()) null
                else MonthlyScrapbookGroup(
                    yearMonth = ym,
                    netScore = netScore,
                    totalInMonth = allInMonth.size,
                    unlockedMilestones = unlocked
                )
            }
    }
}
