package com.kudoz.app.data.model

import java.time.YearMonth
import java.time.format.DateTimeFormatter
import java.util.Locale

data class HabitStat(
    val title: String,
    val count: Int,
    val totalPoints: Int
)

data class MonthlyRank(
    val title: String,
    val emoji: String,
    val message: String
)

data class MonthlySummary(
    val yearMonth: YearMonth,
    val profile: KidProfile,
    val entries: List<BehaviorEntry>,
    val milestoneOverrides: Map<String, MilestoneOverride> = emptyMap()
) {
    val totalGoodPoints: Int = entries.filter { it.points > 0 }.sumOf { it.points }
    val totalUnwantedPoints: Int = entries.filter { it.points < 0 }.sumOf { it.points } // negative or 0
    val netScore: Int = totalGoodPoints + totalUnwantedPoints
    val goodCount: Int = entries.count { it.points > 0 }
    val unwantedCount: Int = entries.count { it.points < 0 }
    val totalCount: Int = entries.size

    val positivityRatio: Float
        get() {
            val totalAbs = totalGoodPoints + kotlin.math.abs(totalUnwantedPoints)
            return if (totalAbs == 0) 1f else totalGoodPoints.toFloat() / totalAbs.toFloat()
        }

    val goalProgress: Float
        get() = if (profile.monthlyGoal <= 0) 1f else (netScore.toFloat() / profile.monthlyGoal.toFloat()).coerceIn(0f, 1f)

    val goalReached: Boolean
        get() = netScore >= profile.monthlyGoal

    val pointsRemainingToGoal: Int
        get() = (profile.monthlyGoal - netScore).coerceAtLeast(0)

    val rank: MonthlyRank
        get() {
            val ratio = if (profile.monthlyGoal > 0) netScore.toFloat() / profile.monthlyGoal else 0f
            return when {
                entries.isEmpty() -> MonthlyRank("Fresh Start", "🌱", "Ready to earn your first Stars!")
                ratio >= 1.25f -> MonthlyRank("Kudoz Legend", "👑", "Legendary mission! Above and beyond!")
                ratio >= 1.0f -> MonthlyRank("Super Champion", "🏆", "Monthly Mission complete! Time to celebrate!")
                ratio >= 0.7f -> MonthlyRank("Habit Hero", "🦸", "Awesome Stars — almost at the Mission Goal!")
                ratio >= 0.4f -> MonthlyRank("Rising Star", "⭐", "Great momentum, keep dodging those Zaps!")
                netScore >= 0 -> MonthlyRank("Brave Explorer", "🚀", "Every Star builds awesome daily habits!")
                else -> MonthlyRank("Shields Up", "🛡️", "A few Zaps this month — tomorrow is a fresh mission!")
            }
        }

    val topGoodHabits: List<HabitStat> = entries
        .filter { it.points > 0 }
        .groupBy { it.title.trim() }
        .map { (title, list) -> HabitStat(title, list.size, list.sumOf { it.points }) }
        .sortedByDescending { it.totalPoints }
        .take(5)

    val topUnwantedHabits: List<HabitStat> = entries
        .filter { it.points < 0 }
        .groupBy { it.title.trim() }
        .map { (title, list) -> HabitStat(title, list.size, list.sumOf { it.points }) }
        .sortedBy { it.totalPoints } // most negative first
        .take(5)

    // --- 88 Constellations Cosmic Milestones ---
    val monthlyConstellations: List<Constellation>
        get() = ConstellationCatalog.getConstellationsForMonth(yearMonth.monthValue)

    val unlockedConstellations: List<Constellation>
        get() = ConstellationCatalog.getUnlockedForMonth(yearMonth.monthValue, netScore)

    val highestUnlockedConstellation: Constellation?
        get() = ConstellationCatalog.getHighestUnlocked(yearMonth.monthValue, netScore)

    val nextConstellation: Constellation?
        get() = ConstellationCatalog.getNextMilestone(yearMonth.monthValue, netScore)

    val starsToNextConstellation: Int
        get() = nextConstellation?.let { (it.requiredStars - netScore).coerceAtLeast(0) } ?: 0

    // --- Explorer Realms (6 Realms x 4 Age Groups x 88 Milestones) ---
    val activeRealm: ExplorerRealm
        get() = profile.explorerRealmEnum

    val activeAgeGroup: AgeGroup
        get() = profile.ageGroupEnum

    val monthlyMilestones: List<ExplorerMilestone>
        get() = ExplorerCatalog.getMilestonesForMonth(
            realm = activeRealm,
            ageGroup = activeAgeGroup,
            month = yearMonth.monthValue,
            overrides = milestoneOverrides
        )

    val unlockedMilestones: List<ExplorerMilestone>
        get() = ExplorerCatalog.getUnlockedForMonth(
            realm = activeRealm,
            ageGroup = activeAgeGroup,
            month = yearMonth.monthValue,
            netScore = netScore,
            overrides = milestoneOverrides
        )

    val highestUnlockedMilestone: ExplorerMilestone?
        get() = ExplorerCatalog.getHighestUnlocked(
            realm = activeRealm,
            ageGroup = activeAgeGroup,
            month = yearMonth.monthValue,
            netScore = netScore,
            overrides = milestoneOverrides
        )

    val nextMilestone: ExplorerMilestone?
        get() = ExplorerCatalog.getNextMilestone(
            realm = activeRealm,
            ageGroup = activeAgeGroup,
            month = yearMonth.monthValue,
            netScore = netScore,
            overrides = milestoneOverrides
        )

    val starsToNextMilestone: Int
        get() = nextMilestone?.let { (it.requiredStars - netScore).coerceAtLeast(0) } ?: 0

    fun formatShareableReport(): String {
        val monthLabel = yearMonth.format(DateTimeFormatter.ofPattern("MMMM yyyy", Locale.getDefault()))
        val sb = StringBuilder()
        sb.appendLine("🚀 Kudoz Monthly Mission Report — $monthLabel 🚀")
        sb.appendLine("Hero: ${profile.avatarEmoji} ${profile.name}")
        sb.appendLine("Mission Badge: ${rank.emoji} ${rank.title}")
        sb.appendLine()
        sb.appendLine("📊 Cumulative Mission Score")
        sb.appendLine("• Net Score: ${if (netScore >= 0) "+$netScore" else "$netScore"} ⭐ (Mission Goal: ${profile.monthlyGoal} ⭐)")
        sb.appendLine("• Stars Earned: +$totalGoodPoints ⭐ ($goodCount entries)")
        sb.appendLine("• Zaps Taken: $totalUnwantedPoints ⚡ ($unwantedCount entries)")
        if (profile.rewardTitle.isNotBlank()) {
            val status = if (goalReached) "✅ Unlocked!" else "⏳ $pointsRemainingToGoal ⭐ to go"
            sb.appendLine("• Mission Reward: ${profile.rewardTitle} ($status)")
        }
        if (topGoodHabits.isNotEmpty()) {
            sb.appendLine()
            sb.appendLine("⭐ Top Star Habits:")
            topGoodHabits.forEach { stat ->
                sb.appendLine("  - ${stat.title}: +${stat.totalPoints} ⭐ (${stat.count}x)")
            }
        }
        if (topUnwantedHabits.isNotEmpty()) {
            sb.appendLine()
            sb.appendLine("⚡ Zaps to Dodge Next Month:")
            topUnwantedHabits.forEach { stat ->
                sb.appendLine("  - ${stat.title}: ${stat.totalPoints} ⚡ (${stat.count}x)")
            }
        }
        val notedEntries = entries.filter { it.notes.isNotBlank() }
        if (notedEntries.isNotEmpty()) {
            sb.appendLine()
            sb.appendLine("📝 Mission Log Notes:")
            notedEntries.take(10).forEach { entry ->
                val pts = if (entry.points >= 0) "+${entry.points} ⭐" else "${entry.points} ⚡"
                sb.appendLine("  - ${entry.title} ($pts): ${entry.notes}")
            }
        }
        return sb.toString().trim()
    }
}
