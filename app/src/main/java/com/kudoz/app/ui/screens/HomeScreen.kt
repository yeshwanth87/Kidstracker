package com.kudoz.app.ui.screens

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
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
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Bolt
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.Star
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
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
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.kudoz.app.data.model.BehaviorEntry
import com.kudoz.app.data.model.BehaviorPreset
import com.kudoz.app.data.model.ExplorerMilestone
import com.kudoz.app.data.model.ExplorerRealm
import com.kudoz.app.data.model.KidProfile
import com.kudoz.app.data.model.MonthlySummary
import com.kudoz.app.data.model.RewardItem
import com.kudoz.app.data.model.RewardRedemption
import com.kudoz.app.data.model.StreakSummary
import com.kudoz.app.ui.components.BehaviorEntryCard
import com.kudoz.app.ui.components.DailyQuestsCard
import com.kudoz.app.ui.components.EditMilestoneDialog
import com.kudoz.app.ui.components.ExplorerAtlasDialog
import com.kudoz.app.ui.components.ExplorerScrapbookDialog
import com.kudoz.app.ui.components.MilestoneUnlockedDialog
import com.kudoz.app.ui.components.RewardShopCard
import com.kudoz.app.ui.theme.GoodGreen
import com.kudoz.app.ui.theme.KudozAmber
import com.kudoz.app.ui.theme.KudozNavy
import com.kudoz.app.ui.theme.UnwantedRed
import com.kudoz.app.ui.viewmodel.EntryFilter
import com.kudoz.app.ui.viewmodel.KudozUiState
import java.time.format.DateTimeFormatter
import java.util.Locale

@Composable
fun HomeScreen(
    uiState: KudozUiState,
    onSelectProfile: (Long) -> Unit,
    onAddProfileClick: () -> Unit,
    onLogBehaviorClick: (isPositive: Boolean) -> Unit,
    onFilterChange: (EntryFilter) -> Unit,
    onEditEntry: (BehaviorEntry) -> Unit,
    onDeleteEntry: (BehaviorEntry) -> Unit,
    onRedeemReward: (MonthlySummary) -> Unit = {},
    onSwitchRealm: (ExplorerRealm) -> Unit = {},
    onSaveOverride: (milestoneId: String, name: String, emoji: String, requiredStars: Int, fact: String, lesson: String) -> Unit = { _, _, _, _, _, _ -> },
    onResetOverride: (milestoneId: String) -> Unit = {},
    onCheckOffQuest: (BehaviorPreset) -> Unit = {},
    onManageQuests: () -> Unit = {},
    onAddRewardItem: () -> Unit = {},
    onEditRewardItem: (RewardItem) -> Unit = {},
    onDeleteRewardItem: (RewardItem) -> Unit = {},
    onRedeemRewardItem: (RewardItem) -> Unit = {},
    onRequestParentAuth: (onAuthorized: () -> Unit) -> Unit = { it() },
    modifier: Modifier = Modifier
) {
    if (uiState.profiles.isEmpty()) {
        if (uiState.isLoading) {
            Box(
                modifier = modifier.fillMaxSize(),
                contentAlignment = Alignment.Center
            ) {
                androidx.compose.material3.CircularProgressIndicator()
            }
        } else {
            WelcomeEmptyState(
                onCreateFirstProfile = onAddProfileClick,
                modifier = modifier
            )
        }
        return
    }

    val summary = uiState.currentMonthSummary
    val selectedProfile = uiState.selectedProfile

    var showAtlas by remember { mutableStateOf(false) }
    var showScrapbook by remember { mutableStateOf(false) }
    var inspectingMilestone by remember { mutableStateOf<ExplorerMilestone?>(null) }
    var inspectingScore by remember { mutableStateOf(0) }
    var editingMilestone by remember { mutableStateOf<ExplorerMilestone?>(null) }

    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(bottom = 24.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        // 1. Profile Switcher Bar
        item {
            ProfileSwitcherRow(
                profiles = uiState.profiles,
                selectedProfileId = selectedProfile?.id,
                profileScores = uiState.profileNetScoresThisMonth,
                onSelect = onSelectProfile,
                onAddProfile = onAddProfileClick
            )
        }

        // 2. Hero Score Card for Selected Profile
        if (summary != null) {
            item {
                HeroMonthlyScoreCard(
                    summary = summary,
                    streakSummary = uiState.streakSummary,
                    currentRedemption = uiState.currentMonthRedemption,
                    onRedeemReward = { onRedeemReward(summary) },
                    onOpenAtlas = { showAtlas = true },
                    onOpenScrapbook = { showScrapbook = true },
                    totalYearlyUnlocked = uiState.totalYearlyUnlocked,
                    onOpenMilestone = {
                        inspectingScore = summary.netScore
                        inspectingMilestone = it
                    },
                    modifier = Modifier.padding(horizontal = 16.dp)
                )
            }
        }

        // 3. Quick Action Buttons (+ Stars / - Zaps)
        if (selectedProfile != null) {
            item {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Button(
                        onClick = { onLogBehaviorClick(true) },
                        colors = ButtonDefaults.buttonColors(
                            containerColor = GoodGreen,
                            contentColor = Color.White
                        ),
                        shape = RoundedCornerShape(16.dp),
                        modifier = Modifier
                            .weight(1f)
                            .height(54.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.Star,
                            contentDescription = null,
                            modifier = Modifier.size(20.dp)
                        )
                        Spacer(Modifier.width(8.dp))
                        Text(
                            text = "Add Stars",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold
                        )
                    }

                    Button(
                        onClick = { onLogBehaviorClick(false) },
                        colors = ButtonDefaults.buttonColors(
                            containerColor = UnwantedRed,
                            contentColor = Color.White
                        ),
                        shape = RoundedCornerShape(16.dp),
                        modifier = Modifier
                            .weight(1f)
                            .height(54.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.Bolt,
                            contentDescription = null,
                            modifier = Modifier.size(20.dp)
                        )
                        Spacer(Modifier.width(8.dp))
                        Text(
                            text = "Log Zap",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }

            // 3b. Today's Quests Checklist
            item {
                DailyQuestsCard(
                    childName = selectedProfile.name,
                    quests = uiState.dailyQuests,
                    todayLoggedTitles = uiState.todayLoggedQuestTitles,
                    onCheckOffQuest = onCheckOffQuest,
                    onManageQuests = onManageQuests,
                    modifier = Modifier.padding(horizontal = 16.dp)
                )
            }
        }

        // 4. Activity Section Header + Filters
        item {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "This Month's Mission Log",
                        style = MaterialTheme.typography.titleLarge
                    )
                    Text(
                        text = "${uiState.filteredHomeEntries.size} entries",
                        style = MaterialTheme.typography.labelLarge,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }

                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    FilterChip(
                        selected = uiState.homeFilter == EntryFilter.ALL,
                        onClick = { onFilterChange(EntryFilter.ALL) },
                        label = { Text("All") }
                    )
                    FilterChip(
                        selected = uiState.homeFilter == EntryFilter.GOOD,
                        onClick = { onFilterChange(EntryFilter.GOOD) },
                        label = { Text("⭐ Stars (+)") }
                    )
                    FilterChip(
                        selected = uiState.homeFilter == EntryFilter.UNWANTED,
                        onClick = { onFilterChange(EntryFilter.UNWANTED) },
                        label = { Text("⚡ Zaps (-)") }
                    )
                }
            }
        }

        // 5. Entries List or Empty State
        val entries = uiState.filteredHomeEntries
        if (entries.isEmpty()) {
            item {
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp),
                    shape = RoundedCornerShape(20.dp),
                    colors = CardDefaults.cardColors(
                        containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f)
                    )
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(28.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Text(text = "✨", fontSize = 36.sp)
                        Text(
                            text = "No mission entries yet",
                            style = MaterialTheme.typography.titleMedium
                        )
                        Text(
                            text = "Tap Add Stars or Log Zap above to record ${selectedProfile?.name ?: "your child"}'s daily wins and notes.",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            textAlign = TextAlign.Center
                        )
                    }
                }
            }
        } else {
            items(entries, key = { it.id }) { entry ->
                BehaviorEntryCard(
                    entry = entry,
                    onEdit = onEditEntry,
                    onDelete = onDeleteEntry,
                    modifier = Modifier.padding(horizontal = 16.dp)
                )
            }
        }

        // 6. Family Reward Shop (Spendable Star Wallet)
        if (selectedProfile != null) {
            item {
                RewardShopCard(
                    childName = selectedProfile.name,
                    availableStars = uiState.availableStarWallet,
                    rewardItems = uiState.rewardItems,
                    onAddReward = onAddRewardItem,
                    onEditReward = onEditRewardItem,
                    onDeleteReward = onDeleteRewardItem,
                    onRedeemRewardItem = onRedeemRewardItem,
                    modifier = Modifier.padding(horizontal = 16.dp)
                )
            }
        }
    }

    if (showAtlas && summary != null) {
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

    if (showScrapbook && summary != null && selectedProfile != null) {
        ExplorerScrapbookDialog(
            childName = selectedProfile.name,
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
        val freshMilestone = summary?.monthlyMilestones?.find { it.id == milestone.id } ?: milestone
        val activeScore = if (inspectingScore > 0 || milestone.month != summary?.yearMonth?.monthValue) {
            inspectingScore
        } else {
            summary?.netScore ?: 0
        }
        MilestoneUnlockedDialog(
            milestone = freshMilestone,
            ageGroup = summary?.activeAgeGroup ?: com.kudoz.app.data.model.AgeGroup.AGES_8_10,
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
fun ProfileSwitcherRow(
    profiles: List<KidProfile>,
    selectedProfileId: Long?,
    profileScores: Map<Long, Int>,
    onSelect: (Long) -> Unit,
    onAddProfile: (() -> Unit)? = null
) {
    LazyRow(
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 4.dp),
        horizontalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        items(profiles, key = { it.id }) { profile ->
            val isSelected = profile.id == selectedProfileId
            val accent = Color(profile.accentColorHex)
            val score = profileScores[profile.id] ?: 0
            val scoreLabel = if (score >= 0) "+$score" else "$score"

            Surface(
                shape = RoundedCornerShape(18.dp),
                color = if (isSelected) accent.copy(alpha = 0.14f) else MaterialTheme.colorScheme.surface,
                shadowElevation = if (isSelected) 0.dp else 1.dp,
                modifier = Modifier
                    .clip(RoundedCornerShape(18.dp))
                    .then(
                        if (isSelected) Modifier.border(2.dp, accent, RoundedCornerShape(18.dp))
                        else Modifier
                    )
                    .clickable { onSelect(profile.id) }
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(34.dp)
                            .clip(CircleShape)
                            .background(accent.copy(alpha = 0.2f)),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(text = profile.avatarEmoji, fontSize = 18.sp)
                    }
                    Column {
                        Text(
                            text = profile.name,
                            style = MaterialTheme.typography.labelLarge,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Text(
                            text = "$scoreLabel ⭐",
                            style = MaterialTheme.typography.labelMedium,
                            color = if (score >= 0) GoodGreen else UnwantedRed,
                            fontWeight = FontWeight.SemiBold
                        )
                    }
                }
            }
        }

        if (onAddProfile != null) {
            item {
                Surface(
                    shape = RoundedCornerShape(18.dp),
                    color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.7f),
                    modifier = Modifier
                        .clip(RoundedCornerShape(18.dp))
                        .clickable(onClick = onAddProfile)
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 14.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.Add,
                            contentDescription = "Add child",
                            modifier = Modifier.size(18.dp)
                        )
                        Text(
                            text = "Add Kid",
                            style = MaterialTheme.typography.labelLarge
                        )
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun HeroMonthlyScoreCard(
    summary: MonthlySummary,
    streakSummary: StreakSummary,
    currentRedemption: RewardRedemption?,
    onRedeemReward: () -> Unit,
    onOpenAtlas: () -> Unit,
    onOpenScrapbook: () -> Unit,
    totalYearlyUnlocked: Int,
    onOpenMilestone: (ExplorerMilestone) -> Unit,
    modifier: Modifier = Modifier
) {
    val accent = Color(summary.profile.accentColorHex)
    val darkAccent = Color(
        red = (accent.red * 0.72f).coerceIn(0f, 1f),
        green = (accent.green * 0.72f).coerceIn(0f, 1f),
        blue = (accent.blue * 0.72f).coerceIn(0f, 1f),
        alpha = 1f
    )
    val monthLabel = summary.yearMonth.format(DateTimeFormatter.ofPattern("MMMM yyyy", Locale.getDefault()))
    val animatedProgress by animateFloatAsState(
        targetValue = summary.goalProgress,
        animationSpec = tween(durationMillis = 600),
        label = "goalProgress"
    )

    Card(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(24.dp),
        elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .background(Brush.linearGradient(colors = listOf(accent, darkAccent)))
                .padding(20.dp)
        ) {
            Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
                // Top Row: Profile + Rank Chip
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(
                        modifier = Modifier.weight(1f),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(46.dp)
                                .clip(CircleShape)
                                .background(Color.White.copy(alpha = 0.22f)),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(text = summary.profile.avatarEmoji, fontSize = 24.sp)
                        }
                        Column {
                            Text(
                                text = summary.profile.name,
                                style = MaterialTheme.typography.titleLarge,
                                color = Color.White,
                                maxLines = 1
                            )
                            Text(
                                text = "$monthLabel • ${summary.activeAgeGroup.shortLabel}",
                                style = MaterialTheme.typography.labelMedium,
                                color = Color.White.copy(alpha = 0.85f),
                                maxLines = 1
                            )
                        }
                    }

                    // Rank Chip
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(14.dp))
                            .background(Color.White.copy(alpha = 0.2f))
                            .padding(horizontal = 10.dp, vertical = 5.dp)
                    ) {
                        Text(
                            text = "${summary.rank.emoji} ${summary.rank.title}",
                            style = MaterialTheme.typography.labelMedium,
                            color = Color.White,
                            fontWeight = FontWeight.Bold,
                            maxLines = 1
                        )
                    }
                }

                // Badges Row: Streak + Highest Unlocked Milestone (wraps cleanly on narrow screens)
                if (streakSummary.currentStreakDays > 0 || summary.highestUnlockedMilestone != null) {
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        if (streakSummary.currentStreakDays > 0) {
                            Surface(
                                shape = RoundedCornerShape(14.dp),
                                color = Color(0xFFF97316).copy(alpha = 0.28f),
                                border = androidx.compose.foundation.BorderStroke(1.dp, Color(0xFFFDBA74))
                            ) {
                                Text(
                                    text = "🔥 ${streakSummary.currentStreakDays}d streak",
                                    style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                                    color = Color.White,
                                    maxLines = 1,
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
                                )
                            }
                        }

                        summary.highestUnlockedMilestone?.let { milestone ->
                            Surface(
                                shape = RoundedCornerShape(14.dp),
                                color = KudozAmber.copy(alpha = 0.32f),
                                border = androidx.compose.foundation.BorderStroke(1.dp, KudozAmber),
                                modifier = Modifier
                                    .clip(RoundedCornerShape(14.dp))
                                    .clickable { onOpenMilestone(milestone) }
                            ) {
                                Text(
                                    text = "${milestone.emoji} ${milestone.name}",
                                    style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                                    color = Color.White,
                                    maxLines = 1,
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
                                )
                            }
                        }

                        Surface(
                            shape = RoundedCornerShape(14.dp),
                            color = Color.White.copy(alpha = 0.18f),
                            modifier = Modifier
                                .clip(RoundedCornerShape(14.dp))
                                .clickable(onClick = onOpenScrapbook)
                        ) {
                            Text(
                                text = "📚 Scrapbook ($totalYearlyUnlocked/88)",
                                style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.SemiBold),
                                color = Color.White,
                                maxLines = 1,
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
                            )
                        }
                    }
                }

                // Big Cumulative Score + Progress
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.Bottom
                    ) {
                        val scoreFormatted = if (summary.netScore >= 0) "+${summary.netScore}" else "${summary.netScore}"
                        Text(
                            text = "$scoreFormatted ⭐",
                            style = MaterialTheme.typography.displaySmall,
                            color = Color.White
                        )
                        Text(
                            text = "Goal: ${summary.profile.monthlyGoal} ⭐",
                            style = MaterialTheme.typography.labelLarge,
                            color = Color.White.copy(alpha = 0.9f)
                        )
                    }

                    LinearProgressIndicator(
                        progress = { animatedProgress },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(10.dp)
                            .clip(RoundedCornerShape(5.dp)),
                        color = Color(0xFFFDE047),
                        trackColor = Color.White.copy(alpha = 0.25f),
                        strokeCap = StrokeCap.Round
                    )

                    // Constellation Milestone Tracker Bar
                    Surface(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(12.dp))
                            .clickable(onClick = onOpenAtlas),
                        color = Color.White.copy(alpha = 0.16f)
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            val nextMilestone = summary.nextMilestone
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                modifier = Modifier.weight(1f)
                            ) {
                                Text(text = summary.activeRealm.emoji, fontSize = 14.sp)
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(
                                    text = if (nextMilestone != null) {
                                        "Next: ${nextMilestone.emoji} ${nextMilestone.name} (${summary.starsToNextMilestone} ⭐ to go)"
                                    } else {
                                        "All ${summary.monthlyMilestones.size} ${summary.activeRealm.shortTitle} Milestones Discovered! 🎉"
                                    },
                                    style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold),
                                    color = Color.White
                                )
                            }
                            Text(
                                text = "${summary.activeRealm.emoji} 88 Atlas",
                                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                color = Color(0xFFFDE047)
                            )
                        }
                    }

                    if (summary.profile.rewardTitle.isNotBlank()) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp),
                                modifier = Modifier.weight(1f)
                            ) {
                                Icon(
                                    imageVector = Icons.Default.EmojiEvents,
                                    contentDescription = null,
                                    tint = Color(0xFFFDE047),
                                    modifier = Modifier.size(16.dp)
                                )
                                Text(
                                    text = when {
                                        currentRedemption != null ->
                                            "Claimed: ${summary.profile.rewardTitle} ✅"
                                        summary.goalReached ->
                                            "Unlocked: ${summary.profile.rewardTitle}!"
                                        else ->
                                            "${summary.pointsRemainingToGoal} ⭐ to unlock: ${summary.profile.rewardTitle}"
                                    },
                                    style = MaterialTheme.typography.labelMedium,
                                    color = Color.White.copy(alpha = 0.95f)
                                )
                            }

                            if (summary.goalReached && currentRedemption == null) {
                                Surface(
                                    shape = RoundedCornerShape(10.dp),
                                    color = Color(0xFFFDE047),
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(10.dp))
                                        .clickable(onClick = onRedeemReward)
                                ) {
                                    Text(
                                        text = "🎁 Claim",
                                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                        color = Color(0xFF1E1B4B),
                                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                                    )
                                }
                            }
                        }
                    }
                }

                // Stars vs Zaps Sub-Stats
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(14.dp))
                        .background(Color.Black.copy(alpha = 0.16f))
                        .padding(horizontal = 14.dp, vertical = 10.dp),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    StatMiniItem(label = "Stars (+)", value = "+${summary.totalGoodPoints} ⭐", count = "${summary.goodCount}x")
                    StatMiniItem(label = "Zaps (-)", value = "${summary.totalUnwantedPoints} ⚡", count = "${summary.unwantedCount}x")
                    StatMiniItem(
                        label = "Star Rate",
                        value = "${(summary.positivityRatio * 100).toInt()}%",
                        count = "${summary.totalCount} total"
                    )
                }
            }
        }
    }
}

@Composable
private fun StatMiniItem(label: String, value: String, count: String) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelMedium,
            color = Color.White.copy(alpha = 0.78f)
        )
        Text(
            text = value,
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.ExtraBold,
            color = Color.White
        )
        Text(
            text = count,
            style = MaterialTheme.typography.labelMedium,
            color = Color.White.copy(alpha = 0.75f)
        )
    }
}

@Composable
private fun WelcomeEmptyState(
    onCreateFirstProfile: () -> Unit,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .fillMaxSize()
            .padding(24.dp),
        contentAlignment = Alignment.Center
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(96.dp)
                    .clip(CircleShape)
                    .background(MaterialTheme.colorScheme.primaryContainer),
                contentAlignment = Alignment.Center
            ) {
                Text(text = "🌟", fontSize = 48.sp)
            }

            Text(
                text = "Welcome to Kudoz!",
                style = MaterialTheme.typography.headlineMedium,
                textAlign = TextAlign.Center
            )

            Text(
                text = "Award ⭐ Stars for great daily habits, log ⚡ Zaps for unwanted routines with notes, and celebrate every child's Monthly Mission Report!",
                style = MaterialTheme.typography.bodyLarge,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                textAlign = TextAlign.Center
            )

            Spacer(Modifier.height(8.dp))

            Button(
                onClick = onCreateFirstProfile,
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier
                    .fillMaxWidth(0.8f)
                    .height(54.dp)
            ) {
                Icon(Icons.Default.Add, contentDescription = null)
                Spacer(Modifier.width(8.dp))
                Text(
                    text = "Create First Child Profile",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold
                )
            }
        }
    }
}
