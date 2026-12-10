package com.kudoz.app.ui

import androidx.compose.runtime.Composable
import androidx.compose.ui.tooling.preview.Preview
import com.kudoz.app.data.cloud.CloudAccountState
import com.kudoz.app.data.model.BehaviorEntry
import com.kudoz.app.data.model.ConstellationCatalog
import com.kudoz.app.data.model.DefaultPresets
import com.kudoz.app.data.model.KidProfile
import com.kudoz.app.data.model.MonthlySummary
import com.kudoz.app.data.model.RewardRedemption
import com.kudoz.app.data.model.StreakCalculator
import com.kudoz.app.ui.components.MilestoneUnlockedDialog
import com.kudoz.app.ui.components.StargazerAtlasDialog
import com.kudoz.app.ui.screens.HomeScreen
import com.kudoz.app.ui.screens.MonthlyReportScreen
import com.kudoz.app.ui.screens.ProfilesScreen
import com.kudoz.app.ui.theme.KudozTheme
import com.kudoz.app.ui.viewmodel.KudozUiState
import java.time.YearMonth

private fun samplePreviewState(): KudozUiState {
    val maya = KidProfile(
        id = 1L,
        name = "Maya",
        avatarEmoji = "🦄",
        accentColorHex = 0xFF4F46E5L,
        monthlyGoal = 100,
        rewardTitle = "Zoo Adventure Trip"
    )
    val leo = KidProfile(
        id = 2L,
        name = "Leo",
        avatarEmoji = "🚀",
        accentColorHex = 0xFF0EA5E9L,
        monthlyGoal = 80,
        rewardTitle = "Lego Space Set"
    )
    val now = System.currentTimeMillis()
    val entries = listOf(
        BehaviorEntry(
            id = 1L,
            profileId = 1L,
            title = "Finished Homework",
            points = 15,
            notes = "Completed all math problems neatly without being asked!",
            timestamp = now - 3_600_000L
        ),
        BehaviorEntry(
            id = 2L,
            profileId = 1L,
            title = "Kind Words & Sharing",
            points = 10,
            notes = "Shared art markers with Leo after school.",
            timestamp = now - 14_400_000L
        ),
        BehaviorEntry(
            id = 3L,
            profileId = 1L,
            title = "Too Much Screen Time",
            points = -10,
            notes = "Needed two reminders to turn off tablet before dinner.",
            timestamp = now - 86_400_000L
        ),
        BehaviorEntry(
            id = 4L,
            profileId = 1L,
            title = "Cleaned Room",
            points = 20,
            notes = "Put away all toys and books before bedtime.",
            timestamp = now - 172_800_000L
        ),
        BehaviorEntry(
            id = 5L,
            profileId = 1L,
            title = "Reading Time",
            points = 45,
            notes = "Finished 3 chapters this week!",
            timestamp = now - 259_200_000L
        )
    )
    val currentMonth = YearMonth.now()
    val summary = MonthlySummary(currentMonth, maya, entries)

    return KudozUiState(
        profiles = listOf(maya, leo),
        selectedProfile = maya,
        currentMonth = currentMonth,
        reportMonth = currentMonth,
        currentMonthSummary = summary,
        reportMonthSummary = summary,
        profileNetScoresThisMonth = mapOf(1L to summary.netScore, 2L to 65),
        rewardItems = listOf(
            com.kudoz.app.data.model.RewardItem(
                id = 1L,
                profileId = 1L,
                title = "Extra Story Time",
                emoji = "📖",
                starCost = 20
            )
        ),
        availableStarWallet = 45,
        weeklyActivityPoints = com.kudoz.app.data.model.InsightsCalculator.computeWeeklyActivity(entries),
        yearlyScrapbookGroups = com.kudoz.app.data.model.InsightsCalculator.computeYearlyScrapbook(maya, entries),
        presets = DefaultPresets.initialList,
        streakSummary = StreakCalculator.calculate(entries),
        redemptions = listOf(
            RewardRedemption(
                id = 1L,
                profileId = 1L,
                yearMonth = currentMonth.minusMonths(1).toString(),
                rewardTitle = "Ice Cream Sundae Party",
                starsTarget = 100,
                starsAchieved = 115
            )
        ),
        isParentPinEnabled = true,
        isParentUnlocked = true,
        cloudAccount = CloudAccountState(
            isSignedIn = true,
            email = "parent@example.com"
        ),
        isLoading = false
    )
}

@Preview(name = "Home Dashboard", showBackground = true, showSystemUi = true)
@Composable
fun KudozHomePreview() {
    KudozTheme {
        HomeScreen(
            uiState = samplePreviewState(),
            onSelectProfile = {},
            onAddProfileClick = {},
            onLogBehaviorClick = {},
            onFilterChange = {},
            onEditEntry = {},
            onDeleteEntry = {}
        )
    }
}

@Preview(name = "Monthly Mission Report", showBackground = true, showSystemUi = true)
@Composable
fun KudozMonthlyMissionPreview() {
    KudozTheme {
        MonthlyReportScreen(
            uiState = samplePreviewState(),
            onSelectProfile = {},
            onPreviousMonth = {},
            onNextMonth = {},
            onEditEntry = {},
            onDeleteEntry = {}
        )
    }
}

@Preview(name = "Profiles & Settings", showBackground = true, showSystemUi = true)
@Composable
fun KudozProfilesPreview() {
    KudozTheme {
        ProfilesScreen(
            uiState = samplePreviewState(),
            onAddProfileClick = {},
            onEditProfile = {},
            onDeleteProfile = {},
            onManagePresetsClick = {},
            onSetupOrChangePinClick = {},
            onDisablePinClick = {},
            onToggleLockNowClick = {},
            onLinkEmailClick = {},
            onSyncNowClick = {},
            onPullCloudClick = {},
            onSignOutClick = {},
            onDeleteAccountClick = {},
            onExportCsvClick = {},
            onExportJsonClick = {},
            onImportJsonClick = {}
        )
    }
}

@Preview(name = "Milestone Unlocked Dialog", showBackground = true)
@Composable
fun KudozMilestoneUnlockedPreview() {
    KudozTheme {
        val lion = com.kudoz.app.data.model.ExplorerCatalog.getMilestonesForMonth(
            realm = com.kudoz.app.data.model.ExplorerRealm.ANIMAL_KINGDOM,
            ageGroup = com.kudoz.app.data.model.AgeGroup.AGES_5_7,
            month = 2
        ).first()
        MilestoneUnlockedDialog(
            milestone = lion,
            ageGroup = com.kudoz.app.data.model.AgeGroup.AGES_5_7,
            currentScore = 80,
            onDismiss = {}
        )
    }
}

@Preview(name = "88 Explorer Atlas", showBackground = true)
@Composable
fun KudozStargazerAtlasPreview() {
    KudozTheme {
        com.kudoz.app.ui.components.ExplorerAtlasDialog(
            initialMonth = 2,
            currentScoreThisMonth = 30,
            activeRealm = com.kudoz.app.data.model.ExplorerRealm.ANIMAL_KINGDOM,
            ageGroup = com.kudoz.app.data.model.AgeGroup.AGES_8_10,
            overrides = emptyMap(),
            onSwitchRealm = {},
            onSaveOverride = { _, _, _, _, _, _ -> },
            onResetOverride = {},
            onDismiss = {}
        )
    }
}
