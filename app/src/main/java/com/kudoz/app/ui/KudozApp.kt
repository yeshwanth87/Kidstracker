package com.kudoz.app.ui

import android.Manifest
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import android.os.Build
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.Face
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.LockOpen
import androidx.compose.material.icons.filled.PlayCircleOutline
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.CenterAlignedTopAppBar
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.ContextCompat
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.kudoz.app.data.export.DataExporter
import com.kudoz.app.data.model.BehaviorEntry
import com.kudoz.app.data.model.KidProfile
import com.kudoz.app.data.model.RewardItem
import com.kudoz.app.notifications.ReminderScheduler
import com.kudoz.app.notifications.SoundEffects
import com.kudoz.app.ui.components.AddEntrySheet
import com.kudoz.app.ui.components.AppDemoVideoDialog
import com.kudoz.app.ui.components.ConfirmDeleteDialog
import com.kudoz.app.ui.components.LinkEmailAccountDialog
import com.kudoz.app.ui.components.MilestoneUnlockedDialog
import com.kudoz.app.ui.components.OnboardingCarouselDialog
import com.kudoz.app.ui.components.ParentPinUnlockDialog
import com.kudoz.app.ui.components.PresetManagerDialog
import com.kudoz.app.ui.components.ProfileEditorDialog
import com.kudoz.app.ui.components.RewardItemEditorDialog
import com.kudoz.app.ui.components.SetupParentPinDialog
import com.kudoz.app.ui.screens.HomeScreen
import com.kudoz.app.ui.screens.MonthlyReportScreen
import com.kudoz.app.ui.screens.ProfilesScreen
import com.kudoz.app.ui.theme.GoodGreen
import com.kudoz.app.ui.theme.GoodGreenSurface
import com.kudoz.app.ui.viewmodel.KudozViewModel
import com.kudoz.app.widget.KudozWidgetProvider
import kotlinx.coroutines.launch
import java.time.LocalDate

private enum class KudozTab(val label: String, val icon: ImageVector) {
    HOME("Home", Icons.Default.Home),
    MONTHLY("Mission", Icons.Default.EmojiEvents),
    PROFILES("Profiles", Icons.Default.Face)
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun KudozApp(
    viewModel: KudozViewModel,
    initialQuickAddStars: Boolean = false,
    onQuickAddHandled: () -> Unit = {}
) {
    val context = LocalContext.current
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val snackbarHostState = remember { SnackbarHostState() }
    val coroutineScope = rememberCoroutineScope()

    var currentTab by remember { mutableStateOf(KudozTab.HOME) }

    // Dialog / BottomSheet states
    var showProfileDialog by remember { mutableStateOf(false) }
    var editingProfile by remember { mutableStateOf<KidProfile?>(null) }
    var deletingProfile by remember { mutableStateOf<KidProfile?>(null) }

    var showEntrySheet by remember { mutableStateOf(false) }
    var entryInitialPositive by remember { mutableStateOf(true) }
    var editingEntry by remember { mutableStateOf<BehaviorEntry?>(null) }
    var deletingEntry by remember { mutableStateOf<BehaviorEntry?>(null) }

    var showPresetManager by remember { mutableStateOf(false) }

    var showRewardEditor by remember { mutableStateOf(false) }
    var editingRewardItem by remember { mutableStateOf<RewardItem?>(null) }
    var deletingRewardItem by remember { mutableStateOf<RewardItem?>(null) }

    // Parent PIN dialog states
    var showSetupPinDialog by remember { mutableStateOf(false) }
    var pendingParentAction by remember { mutableStateOf<(() -> Unit)?>(null) }
    var showUnlockDialog by remember { mutableStateOf(false) }

    // Cloud Account dialog states
    var showLinkEmailDialog by remember { mutableStateOf(false) }
    var authBusy by remember { mutableStateOf(false) }
    var authError by remember { mutableStateOf<String?>(null) }
    var authInfo by remember { mutableStateOf<String?>(null) }
    var showDeleteAccountConfirm by remember { mutableStateOf(false) }
    var showPrivacyDialog by remember { mutableStateOf(false) }
    var showDemoVideo by remember { mutableStateOf(false) }

    val haptic = LocalHapticFeedback.current
    val appVersionLabel = remember(context) {
        runCatching {
            @Suppress("DEPRECATION")
            context.packageManager.getPackageInfo(context.packageName, 0).versionName ?: "1.2.0"
        }.getOrDefault("1.2.0")
    }

    val notificationPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { granted ->
        if (granted) {
            viewModel.setReminderEnabled(true)
            ReminderScheduler.scheduleDailyReminder(context)
            coroutineScope.launch {
                snackbarHostState.showSnackbar("Daily Star Check-in set for 7:30 PM ⏰")
            }
        } else {
            viewModel.setReminderEnabled(false)
            coroutineScope.launch {
                snackbarHostState.showSnackbar("Notification permission is required for daily reminders.")
            }
        }
    }

    // File picker for restoring JSON backup
    val importJsonLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenDocument()
    ) { uri ->
        if (uri != null) {
            runCatching {
                context.contentResolver.openInputStream(uri)?.bufferedReader()?.use { it.readText() }
                    ?: error("Could not read selected file.")
            }.onSuccess { content ->
                viewModel.importBackupJson(content) { result ->
                    coroutineScope.launch {
                        snackbarHostState.showSnackbar(
                            result.getOrElse { "Restore failed: ${it.localizedMessage ?: "Invalid backup file"}" }
                        )
                    }
                }
            }.onFailure { err ->
                coroutineScope.launch {
                    snackbarHostState.showSnackbar("Could not open file: ${err.localizedMessage ?: "Unknown error"}")
                }
            }
        }
    }

    fun requireParentAccess(action: () -> Unit) {
        if (!uiState.isParentPinEnabled || uiState.isParentUnlocked) {
            action()
        } else {
            pendingParentAction = action
            showUnlockDialog = true
        }
    }

    LaunchedEffect(initialQuickAddStars, uiState.selectedProfile?.id) {
        if (initialQuickAddStars && uiState.selectedProfile != null) {
            onQuickAddHandled()
            requireParentAccess {
                editingEntry = null
                entryInitialPositive = true
                showEntrySheet = true
            }
        }
    }

    LaunchedEffect(
        uiState.selectedProfile?.id,
        uiState.currentMonthSummary?.netScore,
        uiState.streakSummary.currentStreakDays,
        uiState.milestoneOverrides
    ) {
        if (!uiState.isLoading) {
            KudozWidgetProvider.requestUpdate(context)
        }
    }

    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        snackbarHost = { SnackbarHost(snackbarHostState) },
        topBar = {
            CenterAlignedTopAppBar(
                colors = TopAppBarDefaults.centerAlignedTopAppBarColors(
                    containerColor = MaterialTheme.colorScheme.background
                ),
                title = {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Text(text = "🌟", fontSize = 20.sp)
                        Text(
                            text = "Kudoz",
                            style = MaterialTheme.typography.headlineSmall,
                            fontWeight = FontWeight.ExtraBold,
                            color = MaterialTheme.colorScheme.primary
                        )
                    }
                },
                actions = {
                    IconButton(onClick = { showDemoVideo = true }) {
                        Icon(
                            imageVector = Icons.Default.PlayCircleOutline,
                            contentDescription = "Watch App Demo",
                            tint = MaterialTheme.colorScheme.primary
                        )
                    }
                    if (uiState.isParentPinEnabled) {
                        val unlocked = uiState.isParentUnlocked
                        Surface(
                            shape = RoundedCornerShape(14.dp),
                            color = if (unlocked) GoodGreenSurface else MaterialTheme.colorScheme.primaryContainer,
                            modifier = Modifier
                                .padding(end = 12.dp)
                                .clip(RoundedCornerShape(14.dp))
                                .clickable {
                                    if (unlocked) {
                                        viewModel.lockParentMode()
                                        coroutineScope.launch {
                                            snackbarHostState.showSnackbar("Kid View locked 🔒")
                                        }
                                    } else {
                                        pendingParentAction = {
                                            coroutineScope.launch {
                                                snackbarHostState.showSnackbar("Parent Mode unlocked 🔓")
                                            }
                                        }
                                        showUnlockDialog = true
                                    }
                                }
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                Icon(
                                    imageVector = if (unlocked) Icons.Default.LockOpen else Icons.Default.Lock,
                                    contentDescription = if (unlocked) "Lock Kid View" else "Unlock Parent Mode",
                                    tint = if (unlocked) GoodGreen else MaterialTheme.colorScheme.primary,
                                    modifier = Modifier.size(16.dp)
                                )
                                Text(
                                    text = if (unlocked) "Parent" else "Kid View",
                                    style = MaterialTheme.typography.labelMedium,
                                    fontWeight = FontWeight.Bold,
                                    color = if (unlocked) GoodGreen else MaterialTheme.colorScheme.primary
                                )
                            }
                        }
                    }
                }
            )
        },
        bottomBar = {
            NavigationBar(containerColor = MaterialTheme.colorScheme.surface) {
                KudozTab.entries.forEach { tab ->
                    NavigationBarItem(
                        selected = currentTab == tab,
                        onClick = { currentTab = tab },
                        icon = {
                            Icon(imageVector = tab.icon, contentDescription = tab.label)
                        },
                        label = { Text(tab.label) }
                    )
                }
            }
        }
    ) { innerPadding ->
        when (currentTab) {
            KudozTab.HOME -> {
                HomeScreen(
                    uiState = uiState,
                    onSelectProfile = viewModel::selectProfile,
                    onAddProfileClick = {
                        requireParentAccess {
                            editingProfile = null
                            showProfileDialog = true
                        }
                    },
                    onLogBehaviorClick = { isPositive ->
                        requireParentAccess {
                            editingEntry = null
                            entryInitialPositive = isPositive
                            showEntrySheet = true
                        }
                    },
                    onFilterChange = viewModel::setHomeFilter,
                    onEditEntry = { entry ->
                        requireParentAccess {
                            editingEntry = entry
                            entryInitialPositive = entry.isPositive
                            showEntrySheet = true
                        }
                    },
                    onDeleteEntry = { entry ->
                        requireParentAccess {
                            deletingEntry = entry
                        }
                    },
                    onRedeemReward = { summary ->
                        requireParentAccess {
                            viewModel.redeemMonthReward(summary)
                            haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                            coroutineScope.launch {
                                snackbarHostState.showSnackbar("🎁 Marked \"${summary.profile.rewardTitle}\" as claimed!")
                            }
                        }
                    },
                    onSwitchRealm = { realm ->
                        uiState.selectedProfile?.let { profile ->
                            viewModel.updateProfileRealm(profile, realm)
                            coroutineScope.launch {
                                snackbarHostState.showSnackbar("${realm.emoji} Switched ${profile.name}'s realm to ${realm.title}")
                            }
                        }
                    },
                    onSaveOverride = { milestoneId, name, emoji, requiredStars, fact, lesson ->
                        uiState.selectedProfile?.let { profile ->
                            viewModel.saveMilestoneOverride(profile.id, milestoneId, name, emoji, requiredStars, fact, lesson)
                            coroutineScope.launch {
                                snackbarHostState.showSnackbar("Saved custom milestone \"$name\"")
                            }
                        }
                    },
                    onResetOverride = { milestoneId ->
                        uiState.selectedProfile?.let { profile ->
                            viewModel.resetMilestoneOverride(profile.id, milestoneId)
                            coroutineScope.launch {
                                snackbarHostState.showSnackbar("Reset milestone to default")
                            }
                        }
                    },
                    onSelectHomeDate = viewModel::selectHomeDate,
                    onCheckOffRoutine = { preset, points, optionNote ->
                        requireParentAccess {
                            viewModel.checkOffRoutine(
                                preset = preset,
                                points = points,
                                optionNote = optionNote,
                                targetDate = uiState.selectedHomeDate
                            )
                            if (points > 0) {
                                SoundEffects.playCelebrationChime(uiState.isSoundEnabled)
                            }
                            haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                            val ptsMsg = when {
                                points > 0 -> "+$points ⭐"
                                points == 0 -> "0 ⭐ Check-in"
                                else -> "$points ⚡"
                            }
                            val msgPrefix = if (points >= 0) "🎯" else "⚡"
                            coroutineScope.launch {
                                snackbarHostState.showSnackbar("$msgPrefix ${preset.title} ($ptsMsg)")
                            }
                        }
                    },
                    onCheckOffQuest = { quest ->
                        requireParentAccess {
                            viewModel.checkOffRoutine(
                                preset = quest,
                                targetDate = uiState.selectedHomeDate
                            )
                            SoundEffects.playCelebrationChime(uiState.isSoundEnabled)
                            haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                            coroutineScope.launch {
                                snackbarHostState.showSnackbar("🎯 ${quest.title} (+${quest.defaultPoints} ⭐)")
                            }
                        }
                    },
                    onManageQuests = {
                        requireParentAccess {
                            showPresetManager = true
                        }
                    },
                    onAddRewardItem = {
                        requireParentAccess {
                            editingRewardItem = null
                            showRewardEditor = true
                        }
                    },
                    onEditRewardItem = { item ->
                        requireParentAccess {
                            editingRewardItem = item
                            showRewardEditor = true
                        }
                    },
                    onDeleteRewardItem = { item ->
                        requireParentAccess {
                            deletingRewardItem = item
                        }
                    },
                    onRedeemRewardItem = { item ->
                        requireParentAccess {
                            viewModel.redeemRewardShopItem(item, uiState.availableStarWallet)
                            SoundEffects.playCelebrationChime(uiState.isSoundEnabled)
                            haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                            coroutineScope.launch {
                                snackbarHostState.showSnackbar("🎁 Claimed \"${item.title}\" (-${item.starCost} ⭐ Wallet)")
                            }
                        }
                    },
                    onRequestParentAuth = ::requireParentAccess,
                    modifier = Modifier.padding(innerPadding)
                )
            }

            KudozTab.MONTHLY -> {
                MonthlyReportScreen(
                    uiState = uiState,
                    onSelectProfile = viewModel::selectProfile,
                    onPreviousMonth = viewModel::previousReportMonth,
                    onNextMonth = viewModel::nextReportMonth,
                    onEditEntry = { entry ->
                        requireParentAccess {
                            editingEntry = entry
                            entryInitialPositive = entry.isPositive
                            showEntrySheet = true
                        }
                    },
                    onDeleteEntry = { entry ->
                        requireParentAccess {
                            deletingEntry = entry
                        }
                    },
                    onRedeemReward = { summary ->
                        requireParentAccess {
                            viewModel.redeemMonthReward(summary)
                            haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                            coroutineScope.launch {
                                snackbarHostState.showSnackbar("🎁 Marked \"${summary.profile.rewardTitle}\" as claimed!")
                            }
                        }
                    },
                    onDeleteRedemption = { redemption ->
                        requireParentAccess {
                            viewModel.deleteRedemption(redemption)
                            coroutineScope.launch {
                                snackbarHostState.showSnackbar("Removed claimed reward from Trophy Case")
                            }
                        }
                    },
                    onSwitchRealm = { realm ->
                        uiState.selectedProfile?.let { profile ->
                            viewModel.updateProfileRealm(profile, realm)
                            coroutineScope.launch {
                                snackbarHostState.showSnackbar("${realm.emoji} Switched ${profile.name}'s realm to ${realm.title}")
                            }
                        }
                    },
                    onSaveOverride = { milestoneId, name, emoji, requiredStars, fact, lesson ->
                        uiState.selectedProfile?.let { profile ->
                            viewModel.saveMilestoneOverride(profile.id, milestoneId, name, emoji, requiredStars, fact, lesson)
                            coroutineScope.launch {
                                snackbarHostState.showSnackbar("Saved custom milestone \"$name\"")
                            }
                        }
                    },
                    onResetOverride = { milestoneId ->
                        uiState.selectedProfile?.let { profile ->
                            viewModel.resetMilestoneOverride(profile.id, milestoneId)
                            coroutineScope.launch {
                                snackbarHostState.showSnackbar("Reset milestone to default")
                            }
                        }
                    },
                    onRequestParentAuth = ::requireParentAccess,
                    modifier = Modifier.padding(innerPadding)
                )
            }

            KudozTab.PROFILES -> {
                ProfilesScreen(
                    uiState = uiState,
                    onAddProfileClick = {
                        requireParentAccess {
                            editingProfile = null
                            showProfileDialog = true
                        }
                    },
                    onEditProfile = { profile ->
                        requireParentAccess {
                            editingProfile = profile
                            showProfileDialog = true
                        }
                    },
                    onDeleteProfile = { profile ->
                        requireParentAccess {
                            deletingProfile = profile
                        }
                    },
                    onManagePresetsClick = {
                        requireParentAccess {
                            showPresetManager = true
                        }
                    },
                    onSetupOrChangePinClick = {
                        requireParentAccess {
                            showSetupPinDialog = true
                        }
                    },
                    onDisablePinClick = {
                        requireParentAccess {
                            viewModel.disableParentPin()
                            coroutineScope.launch {
                                snackbarHostState.showSnackbar("Parent PIN lock disabled")
                            }
                        }
                    },
                    onToggleLockNowClick = {
                        if (uiState.isParentUnlocked) {
                            viewModel.lockParentMode()
                            coroutineScope.launch {
                                snackbarHostState.showSnackbar("Kid View locked 🔒")
                            }
                        } else {
                            pendingParentAction = {
                                coroutineScope.launch {
                                    snackbarHostState.showSnackbar("Parent Mode unlocked 🔓")
                                }
                            }
                            showUnlockDialog = true
                        }
                    },
                    onLinkEmailClick = {
                        requireParentAccess {
                            authError = null
                            authInfo = null
                            showLinkEmailDialog = true
                        }
                    },
                    onSyncNowClick = {
                        requireParentAccess {
                            viewModel.pushToCloudNow { res ->
                                coroutineScope.launch {
                                    snackbarHostState.showSnackbar(
                                        res.getOrElse { "Sync error: ${it.localizedMessage ?: "Check connection"}" }
                                    )
                                }
                            }
                        }
                    },
                    onPullCloudClick = {
                        requireParentAccess {
                            viewModel.pullFromCloudNow { res ->
                                coroutineScope.launch {
                                    snackbarHostState.showSnackbar(
                                        res.getOrElse { "Pull error: ${it.localizedMessage ?: "Check connection"}" }
                                    )
                                }
                            }
                        }
                    },
                    onSignOutClick = {
                        requireParentAccess {
                            viewModel.signOutCloud()
                            coroutineScope.launch {
                                snackbarHostState.showSnackbar("Signed out. Local data remains safely on this phone.")
                            }
                        }
                    },
                    onDeleteAccountClick = {
                        requireParentAccess {
                            showDeleteAccountConfirm = true
                        }
                    },
                    onExportCsvClick = {
                        requireParentAccess {
                            coroutineScope.launch {
                                val csv = viewModel.buildCsvExport()
                                val dateTag = LocalDate.now().toString()
                                DataExporter.shareExportFile(
                                    context = context,
                                    fileName = "kudoz-export-$dateTag.csv",
                                    mimeType = "text/csv",
                                    content = csv,
                                    subject = "Kudoz Behavior Export ($dateTag)",
                                    recipientEmail = uiState.cloudAccount.email
                                )
                            }
                        }
                    },
                    onExportJsonClick = {
                        requireParentAccess {
                            coroutineScope.launch {
                                val json = viewModel.buildJsonBackup()
                                val dateTag = LocalDate.now().toString()
                                DataExporter.shareExportFile(
                                    context = context,
                                    fileName = "kudoz-backup-$dateTag.json",
                                    mimeType = "application/json",
                                    content = json,
                                    subject = "Kudoz Full Backup ($dateTag)",
                                    recipientEmail = uiState.cloudAccount.email
                                )
                            }
                        }
                    },
                    onImportJsonClick = {
                        requireParentAccess {
                            importJsonLauncher.launch(arrayOf("application/json", "text/plain", "*/*"))
                        }
                    },
                    onThemeModeChange = { mode ->
                        viewModel.setThemeMode(mode)
                    },
                    onToggleReminder = { enabled ->
                        if (enabled) {
                            val needsPermission = Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU &&
                                ContextCompat.checkSelfPermission(context, Manifest.permission.POST_NOTIFICATIONS) !=
                                PackageManager.PERMISSION_GRANTED
                            if (needsPermission) {
                                notificationPermissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
                            } else {
                                viewModel.setReminderEnabled(true)
                                ReminderScheduler.scheduleDailyReminder(context)
                                coroutineScope.launch {
                                    snackbarHostState.showSnackbar("Daily Star Check-in set for 7:30 PM ⏰")
                                }
                            }
                        } else {
                            viewModel.setReminderEnabled(false)
                            ReminderScheduler.cancelDailyReminder(context)
                            coroutineScope.launch {
                                snackbarHostState.showSnackbar("Daily reminder turned off")
                            }
                        }
                    },
                    onToggleSound = { enabled ->
                        viewModel.setSoundEnabled(enabled)
                        if (enabled) {
                            SoundEffects.playCelebrationChime(true)
                        }
                    },
                    onWatchDemoClick = { showDemoVideo = true },
                    onPrivacyPolicyClick = { showPrivacyDialog = true },
                    appVersionLabel = appVersionLabel,
                    modifier = Modifier.padding(innerPadding)
                )
            }
        }
    }

    // Create / Edit Profile Dialog
    if (showProfileDialog) {
        ProfileEditorDialog(
            initialProfile = editingProfile,
            onDismiss = {
                showProfileDialog = false
                editingProfile = null
            },
            onSave = { name, avatar, colorHex, goal, reward, ageGroup, explorerRealm ->
                val existing = editingProfile
                if (existing != null) {
                    viewModel.updateProfile(
                        existing.copy(
                            name = name,
                            avatarEmoji = avatar,
                            accentColorHex = colorHex,
                            monthlyGoal = goal,
                            rewardTitle = reward,
                            ageGroup = ageGroup.name,
                            milestoneTheme = explorerRealm.name
                        )
                    )
                    coroutineScope.launch {
                        snackbarHostState.showSnackbar("Updated $name's profile")
                    }
                } else {
                    viewModel.addProfile(
                        name = name,
                        avatarEmoji = avatar,
                        accentColorHex = colorHex,
                        monthlyGoal = goal,
                        rewardTitle = reward,
                        ageGroup = ageGroup,
                        explorerRealm = explorerRealm
                    )
                    coroutineScope.launch {
                        snackbarHostState.showSnackbar("Added profile for $name")
                    }
                }
                showProfileDialog = false
                editingProfile = null
            }
        )
    }

    // Confirm Delete Profile Dialog
    deletingProfile?.let { profile ->
        ConfirmDeleteDialog(
            title = "Delete ${profile.name}?",
            message = "This will permanently delete ${profile.name}'s profile and all of their recorded points and monthly history.",
            onDismiss = { deletingProfile = null },
            onConfirm = {
                viewModel.deleteProfile(profile)
                deletingProfile = null
                coroutineScope.launch {
                    snackbarHostState.showSnackbar("Deleted ${profile.name}'s profile")
                }
            }
        )
    }

    // Add / Edit Entry BottomSheet
    if (showEntrySheet && uiState.selectedProfile != null) {
        val childName = uiState.selectedProfile?.name.orEmpty()
        AddEntrySheet(
            childName = childName,
            initialIsPositive = entryInitialPositive,
            presets = uiState.presets,
            editingEntry = editingEntry,
            initialDate = uiState.selectedHomeDate,
            onManagePresetsClick = {
                requireParentAccess {
                    showPresetManager = true
                }
            },
            onUpdatePresetPoints = { preset, newSignedPoints ->
                requireParentAccess {
                    viewModel.updatePreset(preset.copy(defaultPoints = newSignedPoints))
                    val unit = if (newSignedPoints >= 0) "+$newSignedPoints ⭐" else "$newSignedPoints ⚡"
                    coroutineScope.launch {
                        snackbarHostState.showSnackbar("Updated \"${preset.title}\" preset to $unit")
                    }
                }
            },
            onDismiss = {
                showEntrySheet = false
                editingEntry = null
            },
            onSave = { title, signedPoints, notes, timestamp ->
                val existing = editingEntry
                if (existing != null) {
                    viewModel.updateEntry(
                        existing.copy(
                            title = title,
                            points = signedPoints,
                            notes = notes,
                            timestamp = timestamp
                        )
                    )
                    coroutineScope.launch {
                        snackbarHostState.showSnackbar("Entry updated")
                    }
                } else {
                    viewModel.addEntry(title, signedPoints, notes, timestamp)
                    val feedback = when {
                        signedPoints > 0 -> "Awarded $title (+$signedPoints ⭐)"
                        signedPoints == 0 -> "Logged $title (0 ⭐ Check-in)"
                        else -> "Logged Zap: $title ($signedPoints ⚡)"
                    }
                    coroutineScope.launch {
                        snackbarHostState.showSnackbar(feedback)
                    }
                }
                showEntrySheet = false
                editingEntry = null
            }
        )
    }

    // Confirm Delete Entry Dialog
    deletingEntry?.let { entry ->
        val amountLabel = if (entry.points >= 0) "+${entry.points} ⭐" else "${entry.points} ⚡"
        ConfirmDeleteDialog(
            title = "Delete Entry?",
            message = "Remove \"${entry.title}\" ($amountLabel)?",
            onDismiss = { deletingEntry = null },
            onConfirm = {
                viewModel.deleteEntry(entry)
                deletingEntry = null
                coroutineScope.launch {
                    snackbarHostState.showSnackbar("Entry removed")
                }
            }
        )
    }

    // Manage Presets Dialog
    if (showPresetManager) {
        PresetManagerDialog(
            presets = uiState.presets,
            onDismiss = { showPresetManager = false },
            onAddPreset = { newPreset ->
                viewModel.addPreset(newPreset)
                val unit = when {
                    newPreset.hasMcqTiers -> "MCQ"
                    newPreset.defaultPoints > 0 -> "+${newPreset.defaultPoints} ⭐"
                    newPreset.defaultPoints == 0 -> "0 ⭐"
                    else -> "${newPreset.defaultPoints} ⚡"
                }
                val kind = if (newPreset.isDailyQuest) "Routine" else "One-Time"
                coroutineScope.launch {
                    snackbarHostState.showSnackbar("Added $kind: \"${newPreset.title}\" ($unit)")
                }
            },
            onUpdatePreset = { updated ->
                viewModel.updatePreset(updated)
                val unit = when {
                    updated.hasMcqTiers -> "MCQ"
                    updated.defaultPoints > 0 -> "+${updated.defaultPoints} ⭐"
                    updated.defaultPoints == 0 -> "0 ⭐"
                    else -> "${updated.defaultPoints} ⚡"
                }
                coroutineScope.launch {
                    snackbarHostState.showSnackbar("Updated \"${updated.title}\" ($unit)")
                }
            },
            onDeletePreset = viewModel::deletePreset,
            onAddStarterRoutineTemplates = {
                viewModel.addStarterRoutineTemplates()
                coroutineScope.launch {
                    snackbarHostState.showSnackbar("Added starter Morning, Day & Bedtime MCQ routines ✨")
                }
            }
        )
    }

    // Setup / Change Parent PIN Dialog
    if (showSetupPinDialog) {
        SetupParentPinDialog(
            isChangingExisting = uiState.isParentPinEnabled,
            onDismiss = { showSetupPinDialog = false },
            onPinCreated = { newPin ->
                viewModel.setParentPin(newPin)
                showSetupPinDialog = false
                coroutineScope.launch {
                    snackbarHostState.showSnackbar("Parent PIN saved! Tap Parent in the top bar to lock Kid View.")
                }
            }
        )
    }

    // Verify / Unlock Parent PIN Dialog
    if (showUnlockDialog) {
        ParentPinUnlockDialog(
            onDismiss = {
                showUnlockDialog = false
                pendingParentAction = null
            },
            onVerifyPin = viewModel::verifyAndUnlockParent,
            onUnlocked = {
                showUnlockDialog = false
                val action = pendingParentAction
                pendingParentAction = null
                action?.invoke()
            }
        )
    }

    // Link Parent Email / Sign In Dialog
    if (showLinkEmailDialog) {
        LinkEmailAccountDialog(
            isBusy = authBusy,
            errorMessage = authError,
            infoMessage = authInfo,
            onDismiss = { showLinkEmailDialog = false },
            onCreateAccount = { email, password ->
                authBusy = true
                authError = null
                authInfo = null
                viewModel.signUpAndSync(email, password) { result ->
                    authBusy = false
                    result.onSuccess { msg ->
                        showLinkEmailDialog = false
                        coroutineScope.launch { snackbarHostState.showSnackbar(msg) }
                    }.onFailure { err ->
                        authError = err.localizedMessage ?: "Could not create account."
                    }
                }
            },
            onSignIn = { email, password ->
                authBusy = true
                authError = null
                authInfo = null
                viewModel.signInAndSync(email, password) { result ->
                    authBusy = false
                    result.onSuccess { msg ->
                        showLinkEmailDialog = false
                        coroutineScope.launch { snackbarHostState.showSnackbar(msg) }
                    }.onFailure { err ->
                        authError = err.localizedMessage ?: "Sign-in failed. Check email and password."
                    }
                }
            },
            onForgotPassword = { email ->
                authBusy = true
                authError = null
                authInfo = null
                viewModel.sendPasswordReset(email) { result ->
                    authBusy = false
                    result.onSuccess {
                        authInfo = "Password reset email sent to $email."
                    }.onFailure { err ->
                        authError = err.localizedMessage ?: "Could not send reset email."
                    }
                }
            }
        )
    }

    // Auto-Celebration when a new Explorer Milestone is unlocked!
    uiState.celebrationMilestone?.let { celebration ->
        LaunchedEffect(celebration) {
            haptic.performHapticFeedback(HapticFeedbackType.LongPress)
            SoundEffects.playCelebrationChime(uiState.isSoundEnabled)
        }
        MilestoneUnlockedDialog(
            milestone = celebration.milestone,
            ageGroup = celebration.ageGroup,
            currentScore = celebration.score,
            isCelebration = true,
            isUnlocked = true,
            onDismiss = viewModel::dismissCelebration
        )
    }

    // Add / Edit Reward Shop Item
    if (showRewardEditor && uiState.selectedProfile != null) {
        val profile = uiState.selectedProfile
        RewardItemEditorDialog(
            initialItem = editingRewardItem,
            onDismiss = {
                showRewardEditor = false
                editingRewardItem = null
            },
            onSave = { title, emoji, cost ->
                val existing = editingRewardItem
                if (existing != null) {
                    viewModel.updateRewardItem(existing.copy(title = title, emoji = emoji, starCost = cost))
                    coroutineScope.launch {
                        snackbarHostState.showSnackbar("Updated \"$title\"")
                    }
                } else if (profile != null) {
                    viewModel.addRewardItem(profile.id, title, emoji, cost)
                    coroutineScope.launch {
                        snackbarHostState.showSnackbar("Added treat \"$title\" ($cost ⭐)")
                    }
                }
                showRewardEditor = false
                editingRewardItem = null
            }
        )
    }

    // Confirm Delete Reward Item
    deletingRewardItem?.let { item ->
        ConfirmDeleteDialog(
            title = "Remove \"${item.title}\"?",
            message = "Delete this treat from ${uiState.selectedProfile?.name ?: "this"}'s Reward Shop? Previously redeemed treats stay in the Trophy Case.",
            onDismiss = { deletingRewardItem = null },
            onConfirm = {
                viewModel.deleteRewardItem(item)
                deletingRewardItem = null
                coroutineScope.launch {
                    snackbarHostState.showSnackbar("Removed treat \"${item.title}\"")
                }
            }
        )
    }

    // First-Time Interactive Demo Video Walkthrough
    if (!uiState.isLoading && !uiState.hasCompletedOnboarding) {
        OnboardingCarouselDialog(
            onCreateFirstProfile = {
                viewModel.completeOnboarding()
                requireParentAccess {
                    editingProfile = null
                    showProfileDialog = true
                }
            },
            onSkip = {
                viewModel.completeOnboarding()
            }
        )
    }

    if (showDemoVideo) {
        AppDemoVideoDialog(
            isFirstTime = false,
            onStartUsing = { showDemoVideo = false },
            onDismiss = { showDemoVideo = false }
        )
    }

    // In-App Privacy Policy Summary & Online Link Dialog
    if (showPrivacyDialog) {
        AlertDialog(
            onDismissRequest = { showPrivacyDialog = false },
            title = { Text("Privacy & Families Policy") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(
                        text = "• Offline-First: Profiles, Stars, Zaps, and Rewards live locally on your device.",
                        style = MaterialTheme.typography.bodyMedium
                    )
                    Text(
                        text = "• Zero Ads or Trackers: Kudoz contains no third-party ads or behavioral analytics.",
                        style = MaterialTheme.typography.bodyMedium
                    )
                    Text(
                        text = "• Optional Cloud Sync: If you link a parent email, encrypted backup uses Google Firebase and can be permanently deleted anytime.",
                        style = MaterialTheme.typography.bodyMedium
                    )
                }
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        showPrivacyDialog = false
                        runCatching {
                            val intent = Intent(
                                Intent.ACTION_VIEW,
                                Uri.parse("https://gist.github.com/yeshwanth87/d8bdeac53995536c999ae4e352bd157e")
                            )
                            context.startActivity(intent)
                        }.onFailure {
                            coroutineScope.launch {
                                snackbarHostState.showSnackbar("No browser app available to open link.")
                            }
                        }
                    }
                ) {
                    Text("Open Full Policy")
                }
            },
            dismissButton = {
                TextButton(onClick = { showPrivacyDialog = false }) {
                    Text("Close")
                }
            }
        )
    }

    // Confirm Delete Cloud Account Dialog (Google Play Account Deletion compliance)
    if (showDeleteAccountConfirm) {
        ConfirmDeleteDialog(
            title = "Delete Cloud Account?",
            message = "This permanently deletes your Kudoz cloud account and all synced cloud data. Local data on this device will stay until you clear app storage or uninstall.",
            onDismiss = { showDeleteAccountConfirm = false },
            onConfirm = {
                showDeleteAccountConfirm = false
                viewModel.deleteCloudAccount { result ->
                    coroutineScope.launch {
                        snackbarHostState.showSnackbar(
                            result.getOrElse {
                                "Could not delete account: ${it.localizedMessage ?: "Please sign in again and retry."}"
                            }
                        )
                    }
                }
            }
        )
    }
}
