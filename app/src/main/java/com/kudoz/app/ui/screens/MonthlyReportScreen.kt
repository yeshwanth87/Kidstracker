package com.kudoz.app.ui.screens

import android.content.Intent
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowLeft
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Share
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.kudoz.app.data.model.BehaviorEntry
import com.kudoz.app.data.model.ExplorerMilestone
import com.kudoz.app.data.model.ExplorerRealm
import com.kudoz.app.data.model.HabitStat
import com.kudoz.app.data.model.MonthlySummary
import com.kudoz.app.data.model.RewardRedemption
import com.kudoz.app.data.model.StreakSummary
import com.kudoz.app.ui.components.BehaviorEntryCard
import com.kudoz.app.ui.components.EditMilestoneDialog
import com.kudoz.app.ui.components.ExplorerAtlasDialog
import com.kudoz.app.ui.components.ExplorerMilestoneVisual
import com.kudoz.app.ui.components.ExplorerScrapbookDialog
import com.kudoz.app.ui.components.MilestoneUnlockedDialog
import com.kudoz.app.ui.components.WeeklyActivityChartCard
import com.kudoz.app.ui.components.realmAccentColor
import com.kudoz.app.ui.theme.GoodGreen
import com.kudoz.app.ui.theme.GoodGreenSurface
import com.kudoz.app.ui.theme.KudozAmber
import com.kudoz.app.ui.theme.KudozAmberSoft
import com.kudoz.app.ui.theme.KudozNavy
import com.kudoz.app.ui.theme.KudozPurple
import com.kudoz.app.ui.theme.UnwantedRed
import com.kudoz.app.ui.theme.UnwantedRedSurface
import com.kudoz.app.ui.viewmodel.KudozUiState
import java.time.Instant
import java.time.YearMonth
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import java.util.Locale

@Composable
fun MonthlyReportScreen(
    uiState: KudozUiState,
    onSelectProfile: (Long) -> Unit,
    onPreviousMonth: () -> Unit,
    onNextMonth: () -> Unit,
    onEditEntry: (BehaviorEntry) -> Unit,
    onDeleteEntry: (BehaviorEntry) -> Unit,
    onRedeemReward: (MonthlySummary) -> Unit = {},
    onDeleteRedemption: (RewardRedemption) -> Unit = {},
    onSwitchRealm: (ExplorerRealm) -> Unit = {},
    onSaveOverride: (milestoneId: String, name: String, emoji: String, requiredStars: Int, fact: String, lesson: String) -> Unit = { _, _, _, _, _, _ -> },
    onResetOverride: (milestoneId: String) -> Unit = {},
    onRequestParentAuth: (onAuthorized: () -> Unit) -> Unit = { it() },
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val summary = uiState.reportMonthSummary

    if (uiState.profiles.isEmpty() || summary == null) {
        Box(
            modifier = modifier
                .fillMaxSize()
                .padding(24.dp),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = "Create a child profile first to view their Monthly Mission Report.",
                style = MaterialTheme.typography.bodyLarge,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                textAlign = TextAlign.Center
            )
        }
        return
    }

    val isCurrentMonth = uiState.reportMonth == YearMonth.now()
    val monthTitle = uiState.reportMonth.format(DateTimeFormatter.ofPattern("MMMM yyyy", Locale.getDefault()))

    var showAtlas by remember { mutableStateOf(false) }
    var showScrapbook by remember { mutableStateOf(false) }
    var inspectingMilestone by remember { mutableStateOf<ExplorerMilestone?>(null) }
    var inspectingScore by remember { mutableStateOf(0) }
    var editingMilestone by remember { mutableStateOf<ExplorerMilestone?>(null) }

    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(bottom = 28.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        // Profile Switcher
        item {
            ProfileSwitcherRow(
                profiles = uiState.profiles,
                selectedProfileId = uiState.selectedProfile?.id,
                profileScores = uiState.profileNetScoresThisMonth,
                onSelect = onSelectProfile
            )
        }

        // Month Navigator Bar
        item {
            Surface(
                shape = RoundedCornerShape(18.dp),
                color = MaterialTheme.colorScheme.surface,
                shadowElevation = 1.dp,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 8.dp, vertical = 6.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    IconButton(onClick = onPreviousMonth) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.KeyboardArrowLeft,
                            contentDescription = "Previous month"
                        )
                    }

                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text(
                            text = monthTitle,
                            style = MaterialTheme.typography.titleLarge
                        )
                        Text(
                            text = if (isCurrentMonth) "🚀 Monthly Mission Report" else "📦 Archived Mission Report",
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }

                    IconButton(
                        onClick = onNextMonth,
                        enabled = !isCurrentMonth
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.KeyboardArrowRight,
                            contentDescription = "Next month"
                        )
                    }
                }
            }
        }

        // Cumulative Final Output Card
        item {
            CumulativeFinalScoreCard(
                summary = summary,
                redemption = uiState.reportMonthRedemption,
                onRedeemReward = { onRedeemReward(summary) },
                onShareClick = {
                    val shareIntent = Intent(Intent.ACTION_SEND).apply {
                        type = "text/plain"
                        putExtra(Intent.EXTRA_SUBJECT, "Kudoz Monthly Mission Report - ${summary.profile.name} ($monthTitle)")
                        putExtra(Intent.EXTRA_TEXT, summary.formatShareableReport())
                    }
                    context.startActivity(Intent.createChooser(shareIntent, "Share Monthly Mission Report"))
                },
                modifier = Modifier.padding(horizontal = 16.dp)
            )
        }

        // Daily Habit Streaks & Consistency Card
        item {
            StreakInsightsCard(
                streak = uiState.streakSummary,
                modifier = Modifier.padding(horizontal = 16.dp)
            )
        }

        // Last 7 Days Activity Chart & Explorer Scrapbook
        item {
            WeeklyActivityChartCard(
                points = uiState.weeklyActivityPoints,
                totalYearlyUnlocked = uiState.totalYearlyUnlocked,
                activeRealm = summary.activeRealm,
                onOpenScrapbook = { showScrapbook = true },
                modifier = Modifier.padding(horizontal = 16.dp)
            )
        }

        // 88 Explorer Realm Voyage Card
        item {
            ConstellationVoyageCard(
                summary = summary,
                onOpenAtlas = { showAtlas = true },
                onSelectMilestone = {
                    inspectingScore = summary.netScore
                    inspectingMilestone = it
                },
                modifier = Modifier.padding(horizontal = 16.dp)
            )
        }

        // Redeemed Rewards Trophy Case (Goal History)
        if (uiState.redemptions.isNotEmpty()) {
            item {
                RewardHistoryTrophyCard(
                    redemptions = uiState.redemptions,
                    onDeleteRedemption = onDeleteRedemption,
                    modifier = Modifier.padding(horizontal = 16.dp)
                )
            }
        }

        // Positivity Breakdown Visual Bar
        item {
            PositivityBreakdownCard(
                summary = summary,
                modifier = Modifier.padding(horizontal = 16.dp)
            )
        }

        // Top Star Habits
        if (summary.topGoodHabits.isNotEmpty()) {
            item {
                HabitInsightsCard(
                    title = "Top Star Habits ⭐",
                    subtitle = "Strengths to celebrate this month",
                    stats = summary.topGoodHabits,
                    isPositive = true,
                    modifier = Modifier.padding(horizontal = 16.dp)
                )
            }
        }

        // Zaps to Dodge
        if (summary.topUnwantedHabits.isNotEmpty()) {
            item {
                HabitInsightsCard(
                    title = "Zaps to Dodge ⚡",
                    subtitle = "Focus areas to power up next month",
                    stats = summary.topUnwantedHabits,
                    isPositive = false,
                    modifier = Modifier.padding(horizontal = 16.dp)
                )
            }
        }

        // Full Monthly Log Header
        item {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 4.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Mission Log & Notes",
                    style = MaterialTheme.typography.titleLarge
                )
                Text(
                    text = "${summary.entries.size} entries",
                    style = MaterialTheme.typography.labelLarge,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }

        if (summary.entries.isEmpty()) {
            item {
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp),
                    shape = RoundedCornerShape(18.dp),
                    colors = CardDefaults.cardColors(
                        containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f)
                    )
                ) {
                    Text(
                        text = "No Stars or Zaps were recorded for ${summary.profile.name} in $monthTitle.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        textAlign = TextAlign.Center,
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(24.dp)
                    )
                }
            }
        } else {
            items(summary.entries, key = { it.id }) { entry ->
                BehaviorEntryCard(
                    entry = entry,
                    onEdit = onEditEntry,
                    onDelete = onDeleteEntry,
                    modifier = Modifier.padding(horizontal = 16.dp)
                )
            }
        }
    }

    if (showAtlas) {
        ExplorerAtlasDialog(
            initialMonth = summary.yearMonth.monthValue,
            currentScoreThisMonth = summary.netScore,
            activeRealm = summary.activeRealm,
            ageGroup = summary.activeAgeGroup,
            overrides = uiState.milestoneOverrides,
            onSwitchRealm = onSwitchRealm,
            onSaveOverride = onSaveOverride,
            onResetOverride = onResetOverride,
            onRequestParentAuth = onRequestParentAuth,
            onDismiss = { showAtlas = false }
        )
    }

    if (showScrapbook) {
        ExplorerScrapbookDialog(
            childName = summary.profile.name,
            realm = summary.activeRealm,
            ageGroup = summary.activeAgeGroup,
            groups = uiState.yearlyScrapbookGroups,
            onInspectMilestone = { milestone, score ->
                inspectingScore = score
                inspectingMilestone = milestone
            },
            onDismiss = { showScrapbook = false }
        )
    }

    inspectingMilestone?.let { milestone ->
        val freshMilestone = summary.monthlyMilestones.find { it.id == milestone.id } ?: milestone
        val activeScore = if (inspectingScore > 0 || milestone.month != summary.yearMonth.monthValue) {
            inspectingScore
        } else {
            summary.netScore
        }
        MilestoneUnlockedDialog(
            milestone = freshMilestone,
            ageGroup = summary.activeAgeGroup,
            currentScore = activeScore,
            onEditClick = {
                onRequestParentAuth { editingMilestone = freshMilestone }
            },
            onDismiss = { inspectingMilestone = null }
        )
    }

    editingMilestone?.let { target ->
        EditMilestoneDialog(
            milestone = target,
            onDismiss = { editingMilestone = null },
            onSave = { name, emoji, stars, fact, lesson ->
                onSaveOverride(target.id, name, emoji, stars, fact, lesson)
                editingMilestone = null
            },
            onResetToDefault = if (target.isCustomized) {
                {
                    onResetOverride(target.id)
                    editingMilestone = null
                }
            } else null
        )
    }
}

@Composable
private fun ConstellationVoyageCard(
    summary: MonthlySummary,
    onOpenAtlas: () -> Unit,
    onSelectMilestone: (ExplorerMilestone) -> Unit,
    modifier: Modifier = Modifier
) {
    val milestones = summary.monthlyMilestones
    val unlocked = summary.unlockedMilestones
    val realm = summary.activeRealm
    val accent = realmAccentColor(realm)
    val monthTitle = summary.yearMonth.format(DateTimeFormatter.ofPattern("MMMM", Locale.getDefault()))

    Card(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(22.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surface
        ),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(18.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            // Header Row
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    modifier = Modifier.weight(1f),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(text = realm.emoji, fontSize = 24.sp)
                    Spacer(modifier = Modifier.width(8.dp))
                    Column {
                        Text(
                            text = "$monthTitle ${realm.shortTitle} Voyage",
                            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold)
                        )
                        Text(
                            text = "${unlocked.size} of ${milestones.size} Discovered • ${summary.activeAgeGroup.shortLabel}",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }

                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = KudozPurple.copy(alpha = 0.12f),
                    border = androidx.compose.foundation.BorderStroke(1.dp, KudozPurple.copy(alpha = 0.3f)),
                    modifier = Modifier
                        .clip(RoundedCornerShape(12.dp))
                        .clickable(onClick = onOpenAtlas)
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "${realm.emoji} 88 Atlas",
                            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                            color = KudozPurple
                        )
                    }
                }
            }

            // Horizontal Carousel of Milestones for this month
            LazyRow(
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                contentPadding = PaddingValues(vertical = 2.dp)
            ) {
                items(milestones, key = { it.id }) { milestone ->
                    val isUnlocked = summary.netScore >= milestone.requiredStars
                    Surface(
                        shape = RoundedCornerShape(16.dp),
                        color = if (isUnlocked) KudozNavy else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.4f),
                        border = androidx.compose.foundation.BorderStroke(
                            width = if (isUnlocked) 1.5.dp else 1.dp,
                            color = if (isUnlocked) accent else MaterialTheme.colorScheme.outlineVariant
                        ),
                        modifier = Modifier
                            .width(135.dp)
                            .clip(RoundedCornerShape(16.dp))
                            .clickable { onSelectMilestone(milestone) }
                    ) {
                        Column(
                            modifier = Modifier.padding(12.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            if (isUnlocked) {
                                ExplorerMilestoneVisual(
                                    milestone = milestone,
                                    isUnlocked = true,
                                    interactive = false,
                                    compact = true,
                                    modifier = Modifier.size(54.dp)
                                )
                            } else {
                                Box(
                                    modifier = Modifier
                                        .size(54.dp)
                                        .clip(RoundedCornerShape(12.dp))
                                        .background(MaterialTheme.colorScheme.surfaceVariant),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.Lock,
                                        contentDescription = null,
                                        tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                        modifier = Modifier.size(18.dp)
                                    )
                                }
                            }
                            Text(
                                text = milestone.name,
                                style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                                color = if (isUnlocked) Color.White else MaterialTheme.colorScheme.onSurface,
                                maxLines = 1,
                                textAlign = TextAlign.Center
                            )
                            Text(
                                text = if (isUnlocked) "★ ${milestone.requiredStars} ⭐" else "🔒 ${milestone.requiredStars} ⭐",
                                style = MaterialTheme.typography.labelSmall,
                                color = if (isUnlocked) accent else MaterialTheme.colorScheme.onSurfaceVariant,
                                fontWeight = FontWeight.SemiBold
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun CumulativeFinalScoreCard(
    summary: MonthlySummary,
    redemption: RewardRedemption?,
    onRedeemReward: () -> Unit,
    onShareClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val accent = Color(summary.profile.accentColorHex)
    val scoreText = if (summary.netScore >= 0) "+${summary.netScore}" else "${summary.netScore}"

    Card(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(24.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(20.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(64.dp)
                    .clip(CircleShape)
                    .background(accent.copy(alpha = 0.16f)),
                contentAlignment = Alignment.Center
            ) {
                Text(text = summary.rank.emoji, fontSize = 34.sp)
            }

            Text(
                text = "${summary.profile.avatarEmoji} ${summary.profile.name} • ${summary.rank.title}",
                style = MaterialTheme.typography.titleLarge,
                textAlign = TextAlign.Center
            )

            Text(
                text = "$scoreText ⭐",
                style = MaterialTheme.typography.displaySmall,
                color = if (summary.netScore >= 0) GoodGreen else UnwantedRed
            )

            Text(
                text = summary.rank.message,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                textAlign = TextAlign.Center
            )

            // Reward / Goal Status Pill
            val statusBg = if (summary.goalReached) KudozAmberSoft else MaterialTheme.colorScheme.surfaceVariant
            val statusTextColor = if (summary.goalReached) Color(0xFF92400E) else MaterialTheme.colorScheme.onSurfaceVariant

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(14.dp))
                    .background(statusBg)
                    .padding(horizontal = 14.dp, vertical = 10.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.Center
            ) {
                Icon(
                    imageVector = Icons.Default.EmojiEvents,
                    contentDescription = null,
                    tint = if (summary.goalReached) KudozAmber else statusTextColor,
                    modifier = Modifier.size(18.dp)
                )
                Spacer(Modifier.width(8.dp))
                Text(
                    text = when {
                        redemption != null ->
                            "Reward Claimed: ${redemption.rewardTitle} ✅"
                        summary.goalReached && summary.profile.rewardTitle.isNotBlank() ->
                            "Mission Complete! Reward Ready: ${summary.profile.rewardTitle}"
                        summary.goalReached ->
                            "Monthly Mission Goal of ${summary.profile.monthlyGoal} ⭐ Reached!"
                        summary.profile.rewardTitle.isNotBlank() ->
                            "${summary.pointsRemainingToGoal} ⭐ away from ${summary.profile.rewardTitle}"
                        else ->
                            "${summary.pointsRemainingToGoal} ⭐ away from Mission Goal (${summary.profile.monthlyGoal} ⭐)"
                    },
                    style = MaterialTheme.typography.labelLarge,
                    color = statusTextColor,
                    textAlign = TextAlign.Center
                )
            }

            if (summary.goalReached && summary.profile.rewardTitle.isNotBlank() && redemption == null) {
                OutlinedButton(
                    onClick = onRedeemReward,
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        text = "🎁 Mark \"${summary.profile.rewardTitle}\" as Claimed",
                        fontWeight = FontWeight.Bold
                    )
                }
            }

            Spacer(Modifier.height(2.dp))

            Button(
                onClick = onShareClick,
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Icon(
                    imageVector = Icons.Default.Share,
                    contentDescription = null,
                    modifier = Modifier.size(18.dp)
                )
                Spacer(Modifier.width(8.dp))
                Text("Share Monthly Mission Report")
            }
        }
    }
}

@Composable
private fun PositivityBreakdownCard(
    summary: MonthlySummary,
    modifier: Modifier = Modifier
) {
    val goodWeight = summary.positivityRatio.coerceIn(0.05f, 0.95f)
    val badWeight = (1f - goodWeight).coerceIn(0.05f, 0.95f)
    val hasBoth = summary.totalGoodPoints > 0 && summary.totalUnwantedPoints < 0

    Card(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Text(
                text = "Stars vs. Zaps Breakdown",
                style = MaterialTheme.typography.titleMedium
            )

            // Visual Ratio Bar
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(14.dp)
                    .clip(RoundedCornerShape(7.dp))
                    .background(MaterialTheme.colorScheme.surfaceVariant)
            ) {
                if (summary.totalGoodPoints == 0 && summary.totalUnwantedPoints == 0) {
                    // Neutral empty bar
                } else if (!hasBoth) {
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .background(if (summary.totalGoodPoints > 0) GoodGreen else UnwantedRed)
                    )
                } else {
                    Box(
                        modifier = Modifier
                            .weight(goodWeight)
                            .height(14.dp)
                            .background(GoodGreen)
                    )
                    Box(
                        modifier = Modifier
                            .weight(badWeight)
                            .height(14.dp)
                            .background(UnwantedRed)
                    )
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Column(
                    modifier = Modifier
                        .weight(1f)
                        .clip(RoundedCornerShape(14.dp))
                        .background(GoodGreenSurface)
                        .padding(12.dp)
                ) {
                    Text(
                        text = "Stars Earned",
                        style = MaterialTheme.typography.labelMedium,
                        color = GoodGreen
                    )
                    Text(
                        text = "+${summary.totalGoodPoints} ⭐",
                        style = MaterialTheme.typography.titleLarge,
                        color = GoodGreen,
                        fontWeight = FontWeight.ExtraBold
                    )
                    Text(
                        text = "${summary.goodCount} star wins",
                        style = MaterialTheme.typography.labelMedium,
                        color = GoodGreen.copy(alpha = 0.8f)
                    )
                }

                Column(
                    modifier = Modifier
                        .weight(1f)
                        .clip(RoundedCornerShape(14.dp))
                        .background(UnwantedRedSurface)
                        .padding(12.dp)
                ) {
                    Text(
                        text = "Zaps",
                        style = MaterialTheme.typography.labelMedium,
                        color = UnwantedRed
                    )
                    Text(
                        text = "${summary.totalUnwantedPoints} ⚡",
                        style = MaterialTheme.typography.titleLarge,
                        color = UnwantedRed,
                        fontWeight = FontWeight.ExtraBold
                    )
                    Text(
                        text = "${summary.unwantedCount} zaps logged",
                        style = MaterialTheme.typography.labelMedium,
                        color = UnwantedRed.copy(alpha = 0.8f)
                    )
                }
            }
        }
    }
}

@Composable
private fun HabitInsightsCard(
    title: String,
    subtitle: String,
    stats: List<HabitStat>,
    isPositive: Boolean,
    modifier: Modifier = Modifier
) {
    val accent = if (isPositive) GoodGreen else UnwantedRed
    val softBg = if (isPositive) GoodGreenSurface else UnwantedRedSurface

    Card(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Column {
                Text(text = title, style = MaterialTheme.typography.titleMedium)
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            stats.forEach { stat ->
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = stat.title,
                            style = MaterialTheme.typography.bodyLarge,
                            fontWeight = FontWeight.Medium
                        )
                        Text(
                            text = "Logged ${stat.count} ${if (stat.count == 1) "time" else "times"}",
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(10.dp))
                            .background(softBg)
                            .padding(horizontal = 10.dp, vertical = 4.dp)
                    ) {
                        Text(
                            text = if (stat.totalPoints >= 0) "+${stat.totalPoints} ⭐" else "${stat.totalPoints} ⚡",
                            style = MaterialTheme.typography.labelLarge,
                            color = accent,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun StreakInsightsCard(
    streak: StreakSummary,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text(text = "🔥", fontSize = 22.sp)
                    Column {
                        Text(
                            text = "Daily Habit Streaks",
                            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold)
                        )
                        Text(
                            text = if (streak.isActiveToday) "Logged Star Day today!" else "Log Stars today to keep the streak alive",
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }

                streak.badge?.let { badge ->
                    Surface(
                        color = KudozAmberSoft,
                        shape = RoundedCornerShape(10.dp)
                    ) {
                        Text(
                            text = "${badge.emoji} ${badge.title}",
                            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                            color = Color(0xFF92400E),
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                        )
                    }
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                StreakMetricBox(
                    label = "Current",
                    value = "${streak.currentStreakDays}d",
                    modifier = Modifier.weight(1f)
                )
                StreakMetricBox(
                    label = "Best Ever",
                    value = "${streak.bestStreakDays}d",
                    modifier = Modifier.weight(1f)
                )
                StreakMetricBox(
                    label = "Star Days",
                    value = "${streak.totalStarDays}",
                    modifier = Modifier.weight(1f)
                )
            }
        }
    }
}

@Composable
private fun StreakMetricBox(
    label: String,
    value: String,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .clip(RoundedCornerShape(14.dp))
            .background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f))
            .padding(vertical = 10.dp, horizontal = 8.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(
            text = value,
            style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
            color = MaterialTheme.colorScheme.primary
        )
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}

@Composable
private fun RewardHistoryTrophyCard(
    redemptions: List<RewardRedemption>,
    onDeleteRedemption: (RewardRedemption) -> Unit,
    modifier: Modifier = Modifier
) {
    val monthFormatter = DateTimeFormatter.ofPattern("MMMM yyyy", Locale.getDefault())
    val dateFormatter = DateTimeFormatter.ofPattern("MMM d, yyyy", Locale.getDefault())

    Card(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Text(text = "🏆", fontSize = 22.sp)
                Column {
                    Text(
                        text = "Redeemed Rewards Trophy Case",
                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold)
                    )
                    Text(
                        text = "${redemptions.size} monthly reward${if (redemptions.size == 1) "" else "s"} earned",
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            redemptions.forEach { item ->
                val monthLabel = runCatching {
                    YearMonth.parse(item.yearMonth).format(monthFormatter)
                }.getOrDefault(item.yearMonth)
                val dateLabel = Instant.ofEpochMilli(item.redeemedAt)
                    .atZone(ZoneId.systemDefault())
                    .format(dateFormatter)

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(14.dp))
                        .background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.45f))
                        .padding(horizontal = 12.dp, vertical = 10.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "🎁 ${item.rewardTitle}",
                            style = MaterialTheme.typography.bodyLarge.copy(fontWeight = FontWeight.SemiBold)
                        )
                        Text(
                            text = if (item.pointsSpent > 0) {
                                "Reward Shop • Spent ${item.pointsSpent} ⭐ • Claimed $dateLabel"
                            } else {
                                "$monthLabel • ${item.starsAchieved}/${item.starsTarget} ⭐ • Claimed $dateLabel"
                            },
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    IconButton(onClick = { onDeleteRedemption(item) }) {
                        Icon(
                            imageVector = Icons.Default.DeleteOutline,
                            contentDescription = "Remove claimed reward",
                            tint = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                }
            }
        }
    }
}
