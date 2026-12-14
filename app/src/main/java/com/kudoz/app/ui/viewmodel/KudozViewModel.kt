package com.kudoz.app.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.kudoz.app.data.cloud.CloudAccountState
import com.kudoz.app.data.cloud.CloudSyncManager
import com.kudoz.app.data.export.DataExporter
import com.kudoz.app.data.local.AppPreferences
import com.kudoz.app.data.local.PinPreferences
import com.kudoz.app.data.local.ThemeMode
import com.kudoz.app.data.model.AgeGroup
import com.kudoz.app.data.model.BehaviorEntry
import com.kudoz.app.data.model.BehaviorPreset
import com.kudoz.app.data.model.DailyActivityPoint
import com.kudoz.app.data.model.DefaultPresets
import com.kudoz.app.data.model.ExplorerCatalog
import com.kudoz.app.data.model.ExplorerMilestone
import com.kudoz.app.data.model.ExplorerRealm
import com.kudoz.app.data.model.InsightsCalculator
import com.kudoz.app.data.model.KidProfile
import com.kudoz.app.data.model.MilestoneOverride
import com.kudoz.app.data.model.MonthlyScrapbookGroup
import com.kudoz.app.data.model.MonthlySummary
import com.kudoz.app.data.model.RewardItem
import com.kudoz.app.data.model.RewardRedemption
import com.kudoz.app.data.model.RoutineSlot
import com.kudoz.app.data.model.StreakCalculator
import com.kudoz.app.data.model.StreakSummary
import com.kudoz.app.data.repository.KudozRepository
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import java.time.Instant
import java.time.LocalDate
import java.time.LocalTime
import java.time.YearMonth
import java.time.ZoneId
import java.util.Locale

enum class EntryFilter {
    ALL, GOOD, UNWANTED
}

data class CelebrationMilestone(
    val milestone: ExplorerMilestone,
    val ageGroup: AgeGroup,
    val score: Int
)

data class KudozUiState(
    val profiles: List<KidProfile> = emptyList(),
    val selectedProfile: KidProfile? = null,
    val currentMonth: YearMonth = YearMonth.now(),
    val reportMonth: YearMonth = YearMonth.now(),
    val currentMonthSummary: MonthlySummary? = null,
    val reportMonthSummary: MonthlySummary? = null,
    val profileNetScoresThisMonth: Map<Long, Int> = emptyMap(),
    val milestoneOverrides: Map<String, MilestoneOverride> = emptyMap(),
    val rewardItems: List<RewardItem> = emptyList(),
    val availableStarWallet: Int = 0,
    val selectedHomeDate: LocalDate = LocalDate.now(),
    val selectedDateEntries: List<BehaviorEntry> = emptyList(),
    val selectedDateLoggedByTitle: Map<String, BehaviorEntry> = emptyMap(),
    val currentMonthDatesWithEntries: Set<LocalDate> = emptySet(),
    val todayLoggedQuestTitles: Set<String> = emptySet(),
    val weeklyActivityPoints: List<DailyActivityPoint> = emptyList(),
    val yearlyScrapbookGroups: List<MonthlyScrapbookGroup> = emptyList(),
    val presets: List<BehaviorPreset> = emptyList(),
    val homeFilter: EntryFilter = EntryFilter.ALL,
    val streakSummary: StreakSummary = StreakSummary(),
    val redemptions: List<RewardRedemption> = emptyList(),
    val celebrationMilestone: CelebrationMilestone? = null,
    val themeMode: ThemeMode = ThemeMode.SYSTEM,
    val isReminderEnabled: Boolean = false,
    val isSoundEnabled: Boolean = true,
    val hasCompletedOnboarding: Boolean = true,
    val isParentPinEnabled: Boolean = false,
    val isParentUnlocked: Boolean = true,
    val cloudAccount: CloudAccountState = CloudAccountState(),
    val isLoading: Boolean = true
) {
    val dailyQuests: List<BehaviorPreset>
        get() = presets.filter { it.isPositive && it.isDailyQuest }

    val totalYearlyUnlocked: Int
        get() = yearlyScrapbookGroups.sumOf { it.unlockedMilestones.size }
    val filteredHomeEntries: List<BehaviorEntry>
        get() {
            val all = selectedDateEntries
            return when (homeFilter) {
                EntryFilter.ALL -> all
                EntryFilter.GOOD -> all.filter { it.points >= 0 }
                EntryFilter.UNWANTED -> all.filter { it.points < 0 }
            }
        }

    val currentMonthRedemption: RewardRedemption?
        get() {
            val pid = selectedProfile?.id ?: return null
            val ymKey = currentMonth.toString()
            return redemptions.find { it.profileId == pid && it.yearMonth == ymKey && it.pointsSpent == 0 }
        }

    val reportMonthRedemption: RewardRedemption?
        get() {
            val pid = selectedProfile?.id ?: return null
            val ymKey = reportMonth.toString()
            return redemptions.find { it.profileId == pid && it.yearMonth == ymKey && it.pointsSpent == 0 }
        }
}

@OptIn(ExperimentalCoroutinesApi::class)
class KudozViewModel(
    private val repository: KudozRepository,
    private val pinPreferences: PinPreferences,
    private val appPreferences: AppPreferences,
    private val cloudSyncManager: CloudSyncManager
) : ViewModel() {

    private val currentMonthFlow = MutableStateFlow(YearMonth.now())
    private val reportMonthFlow = MutableStateFlow(YearMonth.now())
    private val selectedProfileIdFlow = MutableStateFlow(
        appPreferences.getSelectedProfileId().takeIf { it > 0L }
    )
    private val homeFilterFlow = MutableStateFlow(EntryFilter.ALL)
    private val selectedHomeDateFlow = MutableStateFlow(LocalDate.now())
    private val sessionUnlockedFlow = MutableStateFlow(!pinPreferences.isPinEnabled.value)
    private val celebrationMilestoneFlow = MutableStateFlow<CelebrationMilestone?>(null)

    init {
        viewModelScope.launch {
            repository.ensureDefaultPresetsSeeded()
            repository.ensureDefaultProfileSeeded()
        }
    }

    private val selectedProfileFlow = combine(
        repository.profiles,
        selectedProfileIdFlow
    ) { profiles, selectedId ->
        profiles.find { it.id == selectedId } ?: profiles.firstOrNull()
    }

    private val currentMonthEntriesFlow = combine(
        selectedProfileFlow,
        currentMonthFlow
    ) { profile, month -> profile to month }
        .flatMapLatest { (profile, month) ->
            if (profile == null) flowOf(emptyList())
            else repository.getEntriesForMonth(profile.id, month)
        }

    private val reportMonthEntriesFlow = combine(
        selectedProfileFlow,
        reportMonthFlow
    ) { profile, month -> profile to month }
        .flatMapLatest { (profile, month) ->
            if (profile == null) flowOf(emptyList())
            else repository.getEntriesForMonth(profile.id, month)
        }

    private val allCurrentMonthEntriesFlow = currentMonthFlow.flatMapLatest { month ->
        repository.getAllEntriesForMonth(month)
    }

    private val allSelectedProfileEntriesFlow = selectedProfileFlow.flatMapLatest { profile ->
        if (profile == null) flowOf(emptyList())
        else repository.getAllEntriesForProfile(profile.id)
    }

    private val redemptionsForProfileFlow = selectedProfileFlow.flatMapLatest { profile ->
        if (profile == null) flowOf(emptyList())
        else repository.getRedemptionsForProfile(profile.id)
    }

    private val overridesForProfileFlow = selectedProfileFlow.flatMapLatest { profile ->
        if (profile == null) flowOf(emptyList())
        else repository.getOverridesForProfile(profile.id)
    }

    private val rewardItemsForProfileFlow = selectedProfileFlow.flatMapLatest { profile ->
        if (profile == null) flowOf(emptyList())
        else repository.getRewardItemsForProfile(profile.id)
    }

    private val lockStateFlow = combine(
        pinPreferences.isPinEnabled,
        sessionUnlockedFlow
    ) { enabled, unlocked ->
        enabled to (!enabled || unlocked)
    }

    private val settingsAndCelebrationFlow = combine(
        appPreferences.themeMode,
        appPreferences.isReminderEnabled,
        appPreferences.isSoundEnabled,
        appPreferences.hasCompletedOnboarding,
        celebrationMilestoneFlow
    ) { themeMode, reminderEnabled, soundEnabled, onboardingDone, celebration ->
        Quintuple(themeMode, reminderEnabled, soundEnabled, onboardingDone, celebration)
    }

    val uiState: StateFlow<KudozUiState> = combine(
        combine(
            repository.profiles,
            selectedProfileFlow,
            repository.presets,
            homeFilterFlow,
            selectedHomeDateFlow
        ) { profiles, selected, presets, filter, selectedDate ->
            Quintuple(profiles, selected, presets, filter, selectedDate)
        },
        combine(
            currentMonthFlow,
            reportMonthFlow,
            currentMonthEntriesFlow,
            reportMonthEntriesFlow,
            allCurrentMonthEntriesFlow
        ) { currentMonth, reportMonth, currentEntries, reportEntries, allCurrentEntries ->
            Quintuple(currentMonth, reportMonth, currentEntries, reportEntries, allCurrentEntries)
        },
        combine(
            allSelectedProfileEntriesFlow,
            redemptionsForProfileFlow,
            overridesForProfileFlow,
            rewardItemsForProfileFlow
        ) { allEntries, redemptions, overridesList, rewardItems ->
            Quadruple(allEntries, redemptions, overridesList, rewardItems)
        },
        combine(
            lockStateFlow,
            cloudSyncManager.accountState,
            settingsAndCelebrationFlow
        ) { lockState, cloudAccount, settings ->
            Triple(lockState, cloudAccount, settings)
        }
    ) { left, right, progress, meta ->
        val (profiles, selected, presets, filter, rawSelectedDate) = left
        val (currentMonth, reportMonth, currentEntries, reportEntries, allCurrentEntries) = right
        val (allEntries, redemptions, overridesList, rewardItems) = progress
        val (lockState, cloudAccount, settings) = meta
        val (isPinEnabled, isUnlocked) = lockState
        val (themeMode, reminderEnabled, soundEnabled, onboardingDone, celebration) = settings

        val today = LocalDate.now()
        val effectiveSelectedDate = if (rawSelectedDate.isAfter(today)) today else rawSelectedDate
        val selectedDateEntries = InsightsCalculator.computeEntriesForDate(currentEntries, effectiveSelectedDate)
        val selectedDateLoggedByTitle = InsightsCalculator.computeLoggedEntriesByTitleForDate(currentEntries, effectiveSelectedDate)
        val datesWithEntries = InsightsCalculator.computeDatesWithEntries(currentEntries, currentMonth)

        val scoresMap = allCurrentEntries
            .groupBy { it.profileId }
            .mapValues { (_, list) -> list.sumOf { it.points } }
        val overridesMap = overridesList.associateBy { it.milestoneId }
        val streakSummary = StreakCalculator.calculate(allEntries)
        val wallet = InsightsCalculator.computeSpendableStarWallet(allEntries, redemptions)
        val todayTitles = InsightsCalculator.computeTodayLoggedTitles(currentEntries)
        val weeklyPoints = InsightsCalculator.computeWeeklyActivity(allEntries)
        val scrapbookGroups = selected?.let {
            InsightsCalculator.computeYearlyScrapbook(it, allEntries, overridesMap)
        }.orEmpty()
        val effectiveOnboardingDone = onboardingDone || profiles.isNotEmpty()

        KudozUiState(
            profiles = profiles,
            selectedProfile = selected,
            currentMonth = currentMonth,
            reportMonth = reportMonth,
            currentMonthSummary = selected?.let { MonthlySummary(currentMonth, it, currentEntries, overridesMap) },
            reportMonthSummary = selected?.let { MonthlySummary(reportMonth, it, reportEntries, overridesMap) },
            profileNetScoresThisMonth = scoresMap,
            milestoneOverrides = overridesMap,
            rewardItems = rewardItems,
            availableStarWallet = wallet,
            selectedHomeDate = effectiveSelectedDate,
            selectedDateEntries = selectedDateEntries,
            selectedDateLoggedByTitle = selectedDateLoggedByTitle,
            currentMonthDatesWithEntries = datesWithEntries,
            todayLoggedQuestTitles = todayTitles,
            weeklyActivityPoints = weeklyPoints,
            yearlyScrapbookGroups = scrapbookGroups,
            presets = presets,
            homeFilter = filter,
            streakSummary = streakSummary,
            redemptions = redemptions,
            celebrationMilestone = celebration,
            themeMode = themeMode,
            isReminderEnabled = reminderEnabled,
            isSoundEnabled = soundEnabled,
            hasCompletedOnboarding = effectiveOnboardingDone,
            isParentPinEnabled = isPinEnabled,
            isParentUnlocked = isUnlocked,
            cloudAccount = cloudAccount,
            isLoading = false
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = KudozUiState(
            themeMode = appPreferences.themeMode.value,
            isReminderEnabled = appPreferences.isReminderEnabled.value,
            isSoundEnabled = appPreferences.isSoundEnabled.value,
            hasCompletedOnboarding = appPreferences.hasCompletedOnboarding.value,
            isParentPinEnabled = pinPreferences.isPinEnabled.value,
            isParentUnlocked = !pinPreferences.isPinEnabled.value,
            cloudAccount = cloudSyncManager.accountState.value
        )
    )

    // --- Theme, Reminder, Sound & Celebration Controls ---
    fun setThemeMode(mode: ThemeMode) {
        appPreferences.setThemeMode(mode)
    }

    fun setReminderEnabled(enabled: Boolean) {
        appPreferences.setReminderEnabled(enabled)
    }

    fun setSoundEnabled(enabled: Boolean) {
        appPreferences.setSoundEnabled(enabled)
    }

    fun completeOnboarding() {
        appPreferences.setOnboardingCompleted()
    }

    fun dismissCelebration() {
        celebrationMilestoneFlow.value = null
    }

    // --- Parent PIN Controls ---
    fun setParentPin(pin: String) {
        pinPreferences.setPin(pin)
        sessionUnlockedFlow.value = true
    }

    fun verifyAndUnlockParent(pin: String): Boolean {
        val ok = pinPreferences.verifyPin(pin)
        if (ok) {
            sessionUnlockedFlow.value = true
        }
        return ok
    }

    fun lockParentMode() {
        if (pinPreferences.isPinEnabled.value) {
            sessionUnlockedFlow.value = false
        }
    }

    fun disableParentPin() {
        pinPreferences.disablePin()
        sessionUnlockedFlow.value = true
    }

    // --- Cloud Account & Sync Controls ---
    fun signUpAndSync(
        email: String,
        password: String,
        onComplete: (Result<String>) -> Unit
    ) {
        viewModelScope.launch {
            val authResult = cloudSyncManager.signUp(email, password)
            if (authResult.isFailure) {
                onComplete(Result.failure(authResult.exceptionOrNull() ?: Exception("Sign-up failed.")))
                return@launch
            }
            val snapshot = repository.getBackupSnapshot()
            val syncResult = cloudSyncManager.pushBackupToCloud(snapshot)
            if (syncResult.isSuccess) {
                onComplete(Result.success("Account linked & synced to cloud!"))
            } else {
                onComplete(Result.failure(syncResult.exceptionOrNull() ?: Exception("Account created, but sync failed.")))
            }
        }
    }

    fun signInAndSync(
        email: String,
        password: String,
        onComplete: (Result<String>) -> Unit
    ) {
        viewModelScope.launch {
            val authResult = cloudSyncManager.signIn(email, password)
            if (authResult.isFailure) {
                onComplete(Result.failure(authResult.exceptionOrNull() ?: Exception("Sign-in failed.")))
                return@launch
            }
            val cloudResult = cloudSyncManager.pullBackupFromCloud()
            val cloudData = cloudResult.getOrNull()
            if (cloudData != null && cloudData.profiles.isNotEmpty()) {
                repository.replaceAllData(cloudData)
                onComplete(Result.success("Signed in & restored ${cloudData.profiles.size} child profile(s)!"))
            } else {
                val localSnapshot = repository.getBackupSnapshot()
                if (localSnapshot.profiles.isNotEmpty()) {
                    cloudSyncManager.pushBackupToCloud(localSnapshot)
                }
                onComplete(Result.success("Signed in & synced!"))
            }
        }
    }

    fun sendPasswordReset(email: String, onComplete: (Result<Unit>) -> Unit) {
        viewModelScope.launch {
            onComplete(cloudSyncManager.sendPasswordReset(email))
        }
    }

    fun pushToCloudNow(onComplete: (Result<String>) -> Unit) {
        viewModelScope.launch {
            val snapshot = repository.getBackupSnapshot()
            val result = cloudSyncManager.pushBackupToCloud(snapshot)
            if (result.isSuccess) {
                onComplete(Result.success("Cloud backup updated!"))
            } else {
                onComplete(Result.failure(result.exceptionOrNull() ?: Exception("Cloud sync failed.")))
            }
        }
    }

    fun pullFromCloudNow(onComplete: (Result<String>) -> Unit) {
        viewModelScope.launch {
            val result = cloudSyncManager.pullBackupFromCloud()
            result.onSuccess { data ->
                if (data.profiles.isEmpty() && data.entries.isEmpty()) {
                    onComplete(Result.success("No cloud data found yet."))
                } else {
                    repository.replaceAllData(data)
                    onComplete(Result.success("Restored ${data.profiles.size} profile(s) & ${data.entries.size} entries from cloud!"))
                }
            }.onFailure { err ->
                onComplete(Result.failure(err))
            }
        }
    }

    fun signOutCloud() {
        cloudSyncManager.signOut()
    }

    fun deleteCloudAccount(onComplete: (Result<String>) -> Unit) {
        viewModelScope.launch {
            val result = cloudSyncManager.deleteAccountAndCloudData()
            if (result.isSuccess) {
                onComplete(Result.success("Cloud account & cloud data permanently deleted."))
            } else {
                onComplete(Result.failure(result.exceptionOrNull() ?: Exception("Could not delete account.")))
            }
        }
    }

    private fun triggerAutoCloudSync() {
        if (!cloudSyncManager.accountState.value.isSignedIn) return
        viewModelScope.launch {
            val snapshot = repository.getBackupSnapshot()
            cloudSyncManager.pushBackupToCloud(snapshot)
        }
    }

    // --- Export & Import ---
    suspend fun buildCsvExport(): String {
        val snapshot = repository.getBackupSnapshot()
        return DataExporter.buildCsv(snapshot.profiles, snapshot.entries)
    }

    suspend fun buildJsonBackup(): String {
        val snapshot = repository.getBackupSnapshot()
        return DataExporter.buildBackupJson(
            profiles = snapshot.profiles,
            entries = snapshot.entries,
            presets = snapshot.presets,
            redemptions = snapshot.redemptions,
            milestoneOverrides = snapshot.milestoneOverrides,
            rewardItems = snapshot.rewardItems
        )
    }

    fun importBackupJson(jsonString: String, onComplete: (Result<String>) -> Unit) {
        viewModelScope.launch {
            runCatching {
                val parsed = DataExporter.parseBackupJson(jsonString)
                repository.replaceAllData(parsed)
                triggerAutoCloudSync()
                "Restored ${parsed.profiles.size} profile(s) & ${parsed.entries.size} entries!"
            }.also(onComplete)
        }
    }

    // --- Profiles & Entries ---
    fun selectProfile(profileId: Long) {
        selectedProfileIdFlow.value = profileId
        appPreferences.setSelectedProfileId(profileId)
    }

    fun setHomeFilter(filter: EntryFilter) {
        homeFilterFlow.value = filter
    }

    fun selectHomeDate(date: LocalDate) {
        val today = LocalDate.now()
        val currentYm = YearMonth.from(today)
        currentMonthFlow.value = currentYm
        val clamped = when {
            date.isAfter(today) -> today
            YearMonth.from(date) != currentYm -> currentYm.atDay(1)
            else -> date
        }
        selectedHomeDateFlow.value = clamped
    }

    fun previousReportMonth() {
        reportMonthFlow.value = reportMonthFlow.value.minusMonths(1)
    }

    fun nextReportMonth() {
        val next = reportMonthFlow.value.plusMonths(1)
        if (!next.isAfter(YearMonth.now())) {
            reportMonthFlow.value = next
        }
    }

    fun addProfile(
        name: String,
        avatarEmoji: String,
        accentColorHex: Long,
        monthlyGoal: Int,
        rewardTitle: String,
        ageGroup: AgeGroup = AgeGroup.AGES_8_10,
        explorerRealm: ExplorerRealm = ExplorerRealm.CONSTELLATIONS
    ) {
        val trimmedName = name.trim()
        if (trimmedName.isEmpty()) return
        viewModelScope.launch {
            val newId = repository.addProfile(
                KidProfile(
                    name = trimmedName,
                    avatarEmoji = avatarEmoji,
                    accentColorHex = accentColorHex,
                    monthlyGoal = monthlyGoal.coerceAtLeast(10),
                    rewardTitle = rewardTitle.trim(),
                    ageGroup = ageGroup.name,
                    milestoneTheme = explorerRealm.name
                )
            )
            selectedProfileIdFlow.value = newId
            appPreferences.setSelectedProfileId(newId)
            triggerAutoCloudSync()
        }
    }

    fun updateProfile(profile: KidProfile) {
        if (profile.name.trim().isEmpty()) return
        viewModelScope.launch {
            repository.updateProfile(
                profile.copy(
                    name = profile.name.trim(),
                    monthlyGoal = profile.monthlyGoal.coerceAtLeast(10),
                    rewardTitle = profile.rewardTitle.trim()
                )
            )
            triggerAutoCloudSync()
        }
    }

    fun updateProfileRealm(profile: KidProfile, newRealm: ExplorerRealm) {
        if (profile.explorerRealmEnum == newRealm) return
        viewModelScope.launch {
            repository.updateProfile(profile.copy(milestoneTheme = newRealm.name))
            triggerAutoCloudSync()
        }
    }

    fun saveMilestoneOverride(
        profileId: Long,
        milestoneId: String,
        name: String,
        emoji: String,
        requiredStars: Int,
        fact: String,
        lesson: String
    ) {
        val trimmedName = name.trim().take(80)
        if (trimmedName.isEmpty() || requiredStars <= 0) return
        viewModelScope.launch {
            val existingId = uiState.value.milestoneOverrides[milestoneId]?.id ?: 0L
            repository.saveMilestoneOverride(
                MilestoneOverride(
                    id = existingId,
                    profileId = profileId,
                    milestoneId = milestoneId,
                    customName = trimmedName,
                    customEmoji = emoji.trim().take(16).ifEmpty { "🌟" },
                    customRequiredStars = requiredStars.coerceIn(1, 100_000),
                    customFact = fact.trim().take(500),
                    customLesson = lesson.trim().take(500)
                )
            )
            triggerAutoCloudSync()
        }
    }

    fun resetMilestoneOverride(profileId: Long, milestoneId: String) {
        viewModelScope.launch {
            repository.resetMilestoneOverride(profileId, milestoneId)
            triggerAutoCloudSync()
        }
    }

    fun deleteProfile(profile: KidProfile) {
        viewModelScope.launch {
            repository.deleteProfile(profile)
            if (selectedProfileIdFlow.value == profile.id) {
                selectedProfileIdFlow.value = null
            }
            triggerAutoCloudSync()
        }
    }

    fun addEntry(
        title: String,
        points: Int,
        notes: String,
        timestamp: Long = System.currentTimeMillis()
    ) {
        val selectedProfile = uiState.value.selectedProfile ?: return
        val profileId = selectedProfile.id
        val trimmedTitle = title.trim()
        if (trimmedTitle.isEmpty()) return
        viewModelScope.launch {
            val entryMonth = YearMonth.from(
                Instant.ofEpochMilli(timestamp).atZone(ZoneId.systemDefault()).toLocalDate()
            )
            val oldNetScore = if (points > 0) {
                repository.getEntriesForMonthOnce(profileId, entryMonth).sumOf { it.points }
            } else 0

            repository.addEntry(
                BehaviorEntry(
                    profileId = profileId,
                    title = trimmedTitle,
                    points = points,
                    notes = notes.trim(),
                    timestamp = timestamp
                )
            )

            if (points > 0) {
                checkMilestoneCelebration(
                    profile = selectedProfile,
                    monthValue = entryMonth.monthValue,
                    oldNetScore = oldNetScore,
                    newNetScore = oldNetScore + points
                )
            }
            triggerAutoCloudSync()
        }
    }

    fun updateEntry(entry: BehaviorEntry) {
        if (entry.title.trim().isEmpty()) return
        viewModelScope.launch {
            val entryMonth = YearMonth.from(
                Instant.ofEpochMilli(entry.timestamp).atZone(ZoneId.systemDefault()).toLocalDate()
            )
            val beforeEntries = repository.getEntriesForMonthOnce(entry.profileId, entryMonth)
            val oldNetScore = beforeEntries.sumOf { it.points }

            repository.updateEntry(
                entry.copy(
                    title = entry.title.trim(),
                    notes = entry.notes.trim()
                )
            )

            val afterEntries = repository.getEntriesForMonthOnce(entry.profileId, entryMonth)
            val newNetScore = afterEntries.sumOf { it.points }
            if (newNetScore > oldNetScore) {
                val profile = uiState.value.profiles.find { it.id == entry.profileId }
                checkMilestoneCelebration(
                    profile = profile,
                    monthValue = entryMonth.monthValue,
                    oldNetScore = oldNetScore,
                    newNetScore = newNetScore
                )
            }
            triggerAutoCloudSync()
        }
    }

    private fun checkMilestoneCelebration(
        profile: KidProfile?,
        monthValue: Int,
        oldNetScore: Int,
        newNetScore: Int
    ) {
        if (profile == null || newNetScore <= oldNetScore) return
        val realm = profile.explorerRealmEnum
        val ageGroup = profile.ageGroupEnum
        val overrides = if (uiState.value.selectedProfile?.id == profile.id) {
            uiState.value.milestoneOverrides
        } else {
            emptyMap()
        }
        val newlyUnlocked = ExplorerCatalog
            .getMilestonesForMonth(realm, ageGroup, monthValue, overrides)
            .filter { it.requiredStars in (oldNetScore + 1)..newNetScore }
            .maxByOrNull { it.requiredStars }
        if (newlyUnlocked != null) {
            celebrationMilestoneFlow.value = CelebrationMilestone(
                milestone = newlyUnlocked,
                ageGroup = ageGroup,
                score = newNetScore
            )
        }
    }

    fun redeemMonthReward(summary: MonthlySummary) {
        val rewardTitle = summary.profile.rewardTitle.trim()
        if (rewardTitle.isEmpty() || !summary.goalReached) return
        val ymKey = summary.yearMonth.toString()
        val alreadyRedeemed = uiState.value.redemptions.any {
            it.profileId == summary.profile.id && it.yearMonth == ymKey && it.pointsSpent == 0
        }
        if (alreadyRedeemed) return
        viewModelScope.launch {
            repository.addRedemption(
                RewardRedemption(
                    profileId = summary.profile.id,
                    yearMonth = ymKey,
                    rewardTitle = rewardTitle,
                    starsTarget = summary.profile.monthlyGoal,
                    starsAchieved = summary.netScore
                )
            )
            triggerAutoCloudSync()
        }
    }

    fun deleteRedemption(redemption: RewardRedemption) {
        viewModelScope.launch {
            repository.deleteRedemption(redemption)
            triggerAutoCloudSync()
        }
    }

    fun deleteEntry(entry: BehaviorEntry) {
        viewModelScope.launch {
            repository.deleteEntry(entry)
            triggerAutoCloudSync()
        }
    }

    fun addPreset(preset: BehaviorPreset) {
        val trimmed = preset.title.trim()
        if (trimmed.isEmpty()) return
        viewModelScope.launch {
            repository.addPreset(
                preset.copy(
                    title = trimmed,
                    defaultPoints = preset.defaultPoints.coerceIn(-1000, 1000),
                    emoji = preset.emoji.ifBlank { if (preset.defaultPoints >= 0) "⭐" else "⚡" }
                )
            )
            triggerAutoCloudSync()
        }
    }

    fun addPreset(title: String, defaultPoints: Int, emoji: String, isDailyQuest: Boolean = false) {
        addPreset(
            BehaviorPreset(
                title = title,
                defaultPoints = defaultPoints,
                emoji = emoji,
                isDailyQuest = defaultPoints >= 0 && isDailyQuest,
                routineSlot = if (defaultPoints >= 0 && isDailyQuest) RoutineSlot.MORNING.name else RoutineSlot.ANYTIME.name
            )
        )
    }

    fun addStarterRoutineTemplates() {
        val existingTitles = uiState.value.presets
            .map { it.title.trim().lowercase(Locale.getDefault()) }
            .toSet()
        val missing = DefaultPresets.mcqRoutineTemplates.filter {
            it.title.trim().lowercase(Locale.getDefault()) !in existingTitles
        }
        if (missing.isEmpty()) return
        viewModelScope.launch {
            missing.forEach { template ->
                repository.addPreset(template)
            }
            triggerAutoCloudSync()
        }
    }

    fun checkOffRoutine(
        preset: BehaviorPreset,
        points: Int = preset.defaultPoints,
        optionNote: String = "Daily Routine",
        targetDate: LocalDate = selectedHomeDateFlow.value
    ) {
        val timestamp = targetDate
            .atTime(LocalTime.now())
            .atZone(ZoneId.systemDefault())
            .toInstant()
            .toEpochMilli()
        val cleanNote = optionNote.trim().ifEmpty { "Daily Routine" }
        addEntry(
            title = preset.title,
            points = points,
            notes = cleanNote,
            timestamp = timestamp
        )
    }

    fun checkOffDailyQuest(preset: BehaviorPreset) {
        checkOffRoutine(preset = preset)
    }

    fun addRewardItem(profileId: Long, title: String, emoji: String, starCost: Int) {
        val trimmed = title.trim().take(100)
        if (trimmed.isEmpty() || starCost <= 0) return
        viewModelScope.launch {
            repository.addRewardItem(
                RewardItem(
                    profileId = profileId,
                    title = trimmed,
                    emoji = emoji.ifBlank { "🎁" },
                    starCost = starCost.coerceIn(1, 100_000)
                )
            )
            triggerAutoCloudSync()
        }
    }

    fun updateRewardItem(item: RewardItem) {
        val trimmed = item.title.trim().take(100)
        if (trimmed.isEmpty() || item.starCost <= 0) return
        viewModelScope.launch {
            repository.updateRewardItem(
                item.copy(
                    title = trimmed,
                    emoji = item.emoji.ifBlank { "🎁" },
                    starCost = item.starCost.coerceIn(1, 100_000)
                )
            )
            triggerAutoCloudSync()
        }
    }

    fun deleteRewardItem(item: RewardItem) {
        viewModelScope.launch {
            repository.deleteRewardItem(item)
            triggerAutoCloudSync()
        }
    }

    fun redeemRewardShopItem(item: RewardItem, availableStars: Int) {
        if (availableStars < item.starCost || item.starCost <= 0) return
        viewModelScope.launch {
            repository.addRedemption(
                RewardRedemption(
                    profileId = item.profileId,
                    yearMonth = YearMonth.now().toString(),
                    rewardTitle = "${item.emoji} ${item.title}".trim(),
                    starsTarget = item.starCost,
                    starsAchieved = availableStars,
                    pointsSpent = item.starCost
                )
            )
            triggerAutoCloudSync()
        }
    }

    fun updatePreset(preset: BehaviorPreset) {
        val trimmed = preset.title.trim()
        if (trimmed.isEmpty()) return
        viewModelScope.launch {
            repository.updatePreset(
                preset.copy(
                    title = trimmed,
                    defaultPoints = preset.defaultPoints.coerceIn(-1000, 1000),
                    emoji = preset.emoji.ifBlank { if (preset.defaultPoints >= 0) "⭐" else "⚡" }
                )
            )
            triggerAutoCloudSync()
        }
    }

    fun deletePreset(preset: BehaviorPreset) {
        viewModelScope.launch {
            repository.deletePreset(preset)
            triggerAutoCloudSync()
        }
    }

    private data class Quadruple<A, B, C, D>(val a: A, val b: B, val c: C, val d: D)
    private data class Quintuple<A, B, C, D, E>(val a: A, val b: B, val c: C, val d: D, val e: E)

    class Factory(
        private val repository: KudozRepository,
        private val pinPreferences: PinPreferences,
        private val appPreferences: AppPreferences,
        private val cloudSyncManager: CloudSyncManager
    ) : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T {
            return KudozViewModel(repository, pinPreferences, appPreferences, cloudSyncManager) as T
        }
    }
}
