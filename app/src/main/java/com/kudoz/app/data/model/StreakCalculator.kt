package com.kudoz.app.data.model

import java.time.Instant
import java.time.LocalDate
import java.time.ZoneId

data class ConsistencyBadge(
    val title: String,
    val emoji: String
)

data class StreakSummary(
    val currentStreakDays: Int = 0,
    val bestStreakDays: Int = 0,
    val totalStarDays: Int = 0,
    val isActiveToday: Boolean = false,
    val badge: ConsistencyBadge? = null
)

object StreakCalculator {

    /**
     * Calculates daily habit streaks across a child's behavior history.
     * A calendar day counts as a "Star Day" when the child earned at least one positive entry
     * and finished the day with a positive net star total.
     */
    fun calculate(
        entries: List<BehaviorEntry>,
        referenceDate: LocalDate = LocalDate.now(),
        zoneId: ZoneId = ZoneId.systemDefault()
    ): StreakSummary {
        if (entries.isEmpty()) return StreakSummary()

        val starDays = entries
            .groupBy { entry ->
                Instant.ofEpochMilli(entry.timestamp).atZone(zoneId).toLocalDate()
            }
            .filterValues { dayEntries ->
                dayEntries.any { it.points > 0 } && dayEntries.sumOf { it.points } > 0
            }
            .keys
            .sorted()

        if (starDays.isEmpty()) return StreakSummary()

        val daySet = starDays.toHashSet()
        val isActiveToday = referenceDate in daySet

        // Current streak continues if today OR yesterday was a Star Day
        var currentStreak = 0
        var cursor = when {
            referenceDate in daySet -> referenceDate
            referenceDate.minusDays(1) in daySet -> referenceDate.minusDays(1)
            else -> null
        }
        while (cursor != null && cursor in daySet) {
            currentStreak++
            cursor = cursor.minusDays(1)
        }

        // Longest streak across all historical Star Days
        var bestStreak = 0
        var running = 0
        var prevDay: LocalDate? = null
        for (day in starDays) {
            running = if (prevDay != null && prevDay.plusDays(1) == day) running + 1 else 1
            if (running > bestStreak) bestStreak = running
            prevDay = day
        }

        val badge = when {
            bestStreak >= 30 -> ConsistencyBadge("Supernova Legend", "🌟")
            bestStreak >= 14 -> ConsistencyBadge("Orbit Pro", "🪐")
            bestStreak >= 7 -> ConsistencyBadge("Week Comet", "☄️")
            bestStreak >= 3 -> ConsistencyBadge("Spark Streak", "✨")
            else -> null
        }

        return StreakSummary(
            currentStreakDays = currentStreak,
            bestStreakDays = bestStreak,
            totalStarDays = starDays.size,
            isActiveToday = isActiveToday,
            badge = badge
        )
    }
}
