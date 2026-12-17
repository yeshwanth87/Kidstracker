package com.kudoz.app.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.kudoz.app.data.model.BehaviorEntry
import com.kudoz.app.data.model.BehaviorPreset
import com.kudoz.app.data.model.RewardItem
import com.kudoz.app.data.model.RoutineSlot
import com.kudoz.app.ui.theme.GoodGreen
import com.kudoz.app.ui.theme.GoodGreenSurface
import com.kudoz.app.ui.theme.KudozAmber
import com.kudoz.app.ui.theme.KudozAmberSoft
import com.kudoz.app.ui.theme.KudozPurple
import com.kudoz.app.ui.theme.UnwantedRed
import com.kudoz.app.ui.theme.UnwantedRedSurface
import java.time.LocalDate
import java.time.LocalTime
import java.time.YearMonth
import java.time.format.DateTimeFormatter
import java.util.Locale

fun formatSignedPoints(points: Int): String = when {
    points > 0 -> "+$points ⭐"
    points < 0 -> "$points ⚡"
    else -> "0 ⭐"
}

@Composable
fun DailyQuestsCard(
    childName: String,
    quests: List<BehaviorPreset>,
    todayLoggedTitles: Set<String>,
    onCheckOffQuest: (BehaviorPreset) -> Unit,
    onManageQuests: () -> Unit,
    modifier: Modifier = Modifier
) {
    val today = LocalDate.now()
    val fakeEntries = remember(todayLoggedTitles) {
        todayLoggedTitles.associateWith {
            BehaviorEntry(profileId = 0L, title = it, points = 5, notes = "Routine")
        }
    }
    DailyRoutinesCard(
        childName = childName,
        selectedDate = today,
        datesWithEntries = emptySet(),
        routines = quests,
        loggedEntriesByTitleForDate = fakeEntries,
        isParentPinEnabled = false,
        isParentUnlocked = true,
        onSelectDate = {},
        onCheckOffRoutine = { preset, _, _ -> onCheckOffQuest(preset) },
        onEditLoggedEntry = {},
        onManageRoutines = onManageQuests,
        modifier = modifier
    )
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun DailyRoutinesCard(
    childName: String,
    selectedDate: LocalDate,
    datesWithEntries: Set<LocalDate>,
    routines: List<BehaviorPreset>,
    loggedEntriesByTitleForDate: Map<String, BehaviorEntry>,
    isParentPinEnabled: Boolean,
    isParentUnlocked: Boolean,
    onSelectDate: (LocalDate) -> Unit,
    onCheckOffRoutine: (preset: BehaviorPreset, points: Int, optionNote: String) -> Unit,
    onEditLoggedEntry: (BehaviorEntry) -> Unit,
    onManageRoutines: () -> Unit,
    modifier: Modifier = Modifier
) {
    val today = LocalDate.now()
    val currentMonth = YearMonth.from(today)
    var showCalendarDialog by remember { mutableStateOf(false) }
    var activeSlot by remember {
        mutableStateOf<RoutineSlot?>(RoutineSlot.forHour(LocalTime.now().hour))
    }

    val completedCount = routines.count { preset ->
        loggedEntriesByTitleForDate.containsKey(preset.title.trim().lowercase(Locale.getDefault()))
    }
    val visibleRoutines = remember(routines, activeSlot) {
        if (activeSlot == null) routines
        else routines.filter { it.routineSlotEnum == activeSlot }
    }

    val datePillLabel = remember(selectedDate) {
        val shortFmt = DateTimeFormatter.ofPattern("EEE, MMM d", Locale.getDefault())
        when (selectedDate) {
            today -> "Today • ${selectedDate.format(DateTimeFormatter.ofPattern("MMM d", Locale.getDefault()))}"
            today.minusDays(1) -> "Yesterday • ${selectedDate.format(DateTimeFormatter.ofPattern("MMM d", Locale.getDefault()))}"
            else -> selectedDate.format(shortFmt)
        }
    }

    Card(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(22.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            // Header Row: Routine Title + Date Calendar Button
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Text(text = "⏰", fontSize = 18.sp)
                        Text(
                            text = "Daily Routines",
                            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold)
                        )
                    }
                    Text(
                        text = "$childName • $completedCount / ${routines.size} checked",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = KudozPurple.copy(alpha = 0.12f),
                        border = BorderStroke(1.dp, KudozPurple.copy(alpha = 0.35f)),
                        modifier = Modifier
                            .clip(RoundedCornerShape(12.dp))
                            .clickable { showCalendarDialog = true }
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(5.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Default.CalendarMonth,
                                contentDescription = "Pick Date",
                                tint = KudozPurple,
                                modifier = Modifier.size(15.dp)
                            )
                            Text(
                                text = "$datePillLabel ▾",
                                style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                                color = KudozPurple
                            )
                        }
                    }

                    TextButton(
                        onClick = onManageRoutines,
                        contentPadding = PaddingValues(horizontal = 8.dp, vertical = 4.dp)
                    ) {
                        Text("Edit", fontWeight = FontWeight.SemiBold)
                    }
                }
            }

            if (isParentPinEnabled && !isParentUnlocked) {
                Surface(
                    shape = RoundedCornerShape(10.dp),
                    color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.6f),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.Lock,
                            contentDescription = null,
                            modifier = Modifier.size(14.dp),
                            tint = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Text(
                            text = "Parent PIN required to add or edit any day's entries",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }

            // Time-of-Day Slot Tabs
            LazyRow(
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                val tabs: List<Pair<RoutineSlot?, String>> = listOf(
                    RoutineSlot.MORNING to "🌅 Morning",
                    RoutineSlot.AFTERNOON to "☀️ Day",
                    RoutineSlot.EVENING to "🌙 Bedtime",
                    RoutineSlot.ANYTIME to "📌 Anytime",
                    null to "All (${routines.size})"
                )
                items(tabs) { (slot, label) ->
                    val count = if (slot == null) routines.size else routines.count { it.routineSlotEnum == slot }
                    if (slot == null || count > 0 || slot == activeSlot) {
                        FilterChip(
                            selected = activeSlot == slot,
                            onClick = { activeSlot = slot },
                            label = {
                                Text(
                                    text = if (slot != null && count > 0) "$label ($count)" else label,
                                    style = MaterialTheme.typography.labelMedium
                                )
                            },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = KudozPurple.copy(alpha = 0.16f),
                                selectedLabelColor = KudozPurple
                            )
                        )
                    }
                }
            }

            if (routines.isEmpty()) {
                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f),
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(14.dp))
                        .clickable(onClick = onManageRoutines)
                ) {
                    Text(
                        text = "Tap Edit to mark categories as Recurring Routines or add Morning / Bedtime MCQ templates.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.padding(12.dp)
                    )
                }
            } else if (visibleRoutines.isEmpty()) {
                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.45f),
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(14.dp))
                        .clickable { activeSlot = null }
                ) {
                    Text(
                        text = "No tasks scheduled in this time slot. Tap here to view all ${routines.size} routines.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.padding(12.dp)
                    )
                }
            } else {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    visibleRoutines.forEach { preset ->
                        val existingEntry = loggedEntriesByTitleForDate[
                            preset.title.trim().lowercase(Locale.getDefault())
                        ]
                        val tiers = preset.tiers

                        if (existingEntry != null) {
                            val badgeColor = when {
                                existingEntry.points > 0 -> GoodGreen
                                existingEntry.points < 0 -> UnwantedRed
                                else -> MaterialTheme.colorScheme.onSurfaceVariant
                            }
                            Surface(
                                shape = RoundedCornerShape(16.dp),
                                color = when {
                                    existingEntry.points > 0 -> GoodGreenSurface
                                    existingEntry.points < 0 -> UnwantedRedSurface
                                    else -> MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.45f)
                                },
                                border = BorderStroke(
                                    1.dp,
                                    when {
                                        existingEntry.points > 0 -> GoodGreen.copy(alpha = 0.45f)
                                        existingEntry.points < 0 -> UnwantedRed.copy(alpha = 0.45f)
                                        else -> MaterialTheme.colorScheme.outlineVariant
                                    }
                                )
                            ) {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(horizontal = 12.dp, vertical = 10.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Row(
                                        modifier = Modifier.weight(1f),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                                    ) {
                                        Text(text = preset.emoji, fontSize = 20.sp)
                                        Column {
                                            Text(
                                                text = preset.title,
                                                style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                                                maxLines = 1,
                                                overflow = TextOverflow.Ellipsis
                                            )
                                            val noteText = existingEntry.notes.ifBlank { "Checked" }
                                            Text(
                                                text = "✓ $noteText • ${formatSignedPoints(existingEntry.points)}",
                                                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold),
                                                color = badgeColor
                                            )
                                        }
                                    }
                                    TextButton(
                                        onClick = { onEditLoggedEntry(existingEntry) },
                                        contentPadding = PaddingValues(horizontal = 8.dp, vertical = 2.dp)
                                    ) {
                                        Text("Edit", style = MaterialTheme.typography.labelMedium)
                                    }
                                }
                            }
                        } else if (tiers.isNotEmpty()) {
                            // Inline MCQ Time/Range Chips
                            Surface(
                                shape = RoundedCornerShape(16.dp),
                                color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.4f),
                                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
                            ) {
                                Column(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(12.dp),
                                    verticalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.SpaceBetween
                                    ) {
                                        Row(
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                                        ) {
                                            Text(text = preset.emoji, fontSize = 20.sp)
                                            Text(
                                                text = preset.title,
                                                style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold)
                                            )
                                        }
                                        Text(
                                            text = "Pick option",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    }
                                    FlowRow(
                                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                                        verticalArrangement = Arrangement.spacedBy(6.dp)
                                    ) {
                                        tiers.forEach { tier ->
                                            val chipAccent = when {
                                                tier.points > 0 -> GoodGreen
                                                tier.points < 0 -> UnwantedRed
                                                else -> MaterialTheme.colorScheme.onSurfaceVariant
                                            }
                                            Surface(
                                                shape = RoundedCornerShape(10.dp),
                                                color = MaterialTheme.colorScheme.surface,
                                                border = BorderStroke(1.dp, chipAccent.copy(alpha = 0.55f)),
                                                modifier = Modifier
                                                    .clip(RoundedCornerShape(10.dp))
                                                    .clickable {
                                                        onCheckOffRoutine(preset, tier.points, tier.label)
                                                    }
                                            ) {
                                                Text(
                                                    text = "${tier.label} · ${formatSignedPoints(tier.points)}",
                                                    style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                                                    color = chipAccent,
                                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                                                )
                                            }
                                        }
                                    }
                                }
                            }
                        } else {
                            // Standard 1-tap recurring routine
                            Surface(
                                shape = RoundedCornerShape(16.dp),
                                color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.4f),
                                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(16.dp))
                                    .clickable {
                                        onCheckOffRoutine(preset, preset.defaultPoints, "Routine")
                                    }
                            ) {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(horizontal = 12.dp, vertical = 10.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Row(
                                        modifier = Modifier.weight(1f),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                                    ) {
                                        Text(text = preset.emoji, fontSize = 20.sp)
                                        Text(
                                            text = preset.title,
                                            style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                    }
                                    val pillAccent = when {
                                        preset.defaultPoints > 0 -> GoodGreen
                                        preset.defaultPoints < 0 -> UnwantedRed
                                        else -> MaterialTheme.colorScheme.onSurfaceVariant
                                    }
                                    Surface(
                                        color = pillAccent.copy(alpha = 0.14f),
                                        shape = RoundedCornerShape(10.dp)
                                    ) {
                                        Text(
                                            text = formatSignedPoints(preset.defaultPoints),
                                            style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                                            color = pillAccent,
                                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    if (showCalendarDialog) {
        MonthCalendarPickerDialog(
            yearMonth = currentMonth,
            selectedDate = selectedDate,
            datesWithEntries = datesWithEntries,
            onSelectDate = { picked ->
                onSelectDate(picked)
                showCalendarDialog = false
            },
            onDismiss = { showCalendarDialog = false }
        )
    }
}

@Composable
fun MonthCalendarPickerDialog(
    yearMonth: YearMonth,
    selectedDate: LocalDate,
    datesWithEntries: Set<LocalDate>,
    onSelectDate: (LocalDate) -> Unit,
    onDismiss: () -> Unit
) {
    val today = LocalDate.now()
    val monthTitle = yearMonth.format(DateTimeFormatter.ofPattern("MMMM yyyy", Locale.getDefault()))
    val daysInMonth = yearMonth.lengthOfMonth()
    val leadingBlanks = yearMonth.atDay(1).dayOfWeek.value - 1 // Monday = 0 blanks
    val totalCells = leadingBlanks + daysInMonth
    val rows = (totalCells + 6) / 7
    val dayHeaders = listOf("M", "T", "W", "T", "F", "S", "S")

    AlertDialog(
        onDismissRequest = onDismiss,
        shape = RoundedCornerShape(24.dp),
        title = {
            Column {
                Text(
                    text = monthTitle,
                    style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold)
                )
                Text(
                    text = "Tap any date to view or feed routines & entries",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        },
        text = {
            Column(
                modifier = Modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Row(modifier = Modifier.fillMaxWidth()) {
                    dayHeaders.forEach { d ->
                        Text(
                            text = d,
                            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            textAlign = TextAlign.Center,
                            modifier = Modifier.weight(1f)
                        )
                    }
                }

                for (r in 0 until rows) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        for (c in 0 until 7) {
                            val cellIndex = r * 7 + c
                            val dayNum = cellIndex - leadingBlanks + 1
                            if (dayNum < 1 || dayNum > daysInMonth) {
                                Spacer(modifier = Modifier.weight(1f))
                            } else {
                                val cellDate = yearMonth.atDay(dayNum)
                                val isFuture = cellDate.isAfter(today)
                                val isSelected = cellDate == selectedDate
                                val isToday = cellDate == today
                                val hasEntries = cellDate in datesWithEntries

                                Surface(
                                    shape = RoundedCornerShape(10.dp),
                                    color = when {
                                        isSelected -> KudozPurple
                                        isToday -> KudozPurple.copy(alpha = 0.12f)
                                        else -> MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.45f)
                                    },
                                    border = if (isToday && !isSelected) {
                                        BorderStroke(1.dp, KudozPurple)
                                    } else null,
                                    modifier = Modifier
                                        .weight(1f)
                                        .alpha(if (isFuture) 0.32f else 1f)
                                        .clip(RoundedCornerShape(10.dp))
                                        .clickable(enabled = !isFuture) {
                                            onSelectDate(cellDate)
                                        }
                                ) {
                                    Column(
                                        modifier = Modifier.padding(vertical = 6.dp),
                                        horizontalAlignment = Alignment.CenterHorizontally,
                                        verticalArrangement = Arrangement.spacedBy(2.dp)
                                    ) {
                                        Text(
                                            text = dayNum.toString(),
                                            style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                                            color = if (isSelected) Color.White else MaterialTheme.colorScheme.onSurface
                                        )
                                        Box(
                                            modifier = Modifier
                                                .size(5.dp)
                                                .clip(RoundedCornerShape(3.dp))
                                                .background(
                                                    when {
                                                        !hasEntries -> Color.Transparent
                                                        isSelected -> Color.White
                                                        else -> GoodGreen
                                                    }
                                                )
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }
        },
        confirmButton = {
            TextButton(
                onClick = { onSelectDate(today) },
                enabled = selectedDate != today
            ) {
                Text("Jump to Today")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Close")
            }
        }
    )
}

@Composable
fun RewardShopCard(
    childName: String,
    availableStars: Int,
    rewardItems: List<RewardItem>,
    onAddReward: () -> Unit,
    onEditReward: (RewardItem) -> Unit,
    onDeleteReward: (RewardItem) -> Unit,
    onRedeemRewardItem: (RewardItem) -> Unit,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(22.dp),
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
                Column(modifier = Modifier.weight(1f)) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Text(text = "🎁", fontSize = 18.sp)
                        Text(
                            text = "$childName's Reward Shop",
                            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold)
                        )
                    }
                    Text(
                        text = "Redeeming treats won't reduce Explorer Milestones!",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }

                Surface(
                    color = KudozAmberSoft,
                    shape = RoundedCornerShape(12.dp),
                    border = BorderStroke(1.dp, KudozAmber)
                ) {
                    Text(
                        text = "$availableStars ⭐ Wallet",
                        style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                        color = Color(0xFF92400E),
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
                    )
                }
            }

            if (rewardItems.isEmpty()) {
                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.45f),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(14.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Text(
                            text = "Add custom Star treats like Extra Story Time (15 ⭐), Ice Cream (40 ⭐), or Movie Night (80 ⭐).",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        OutlinedButton(
                            onClick = onAddReward,
                            shape = RoundedCornerShape(12.dp)
                        ) {
                            Icon(Icons.Default.Add, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(Modifier.width(6.dp))
                            Text("Create First Treat")
                        }
                    }
                }
            } else {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    rewardItems.forEach { item ->
                        val canRedeem = availableStars >= item.starCost
                        val progress = (availableStars.toFloat() / item.starCost.coerceAtLeast(1).toFloat()).coerceIn(0f, 1f)
                        Surface(
                            shape = RoundedCornerShape(16.dp),
                            color = if (canRedeem) KudozPurple.copy(alpha = 0.08f) else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.35f),
                            border = BorderStroke(
                                width = 1.dp,
                                color = if (canRedeem) KudozPurple.copy(alpha = 0.35f) else MaterialTheme.colorScheme.outlineVariant
                            )
                        ) {
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(12.dp),
                                verticalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Row(
                                        modifier = Modifier.weight(1f),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                                    ) {
                                        Text(text = item.emoji, fontSize = 24.sp)
                                        Column {
                                            Text(
                                                text = item.title,
                                                style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold)
                                            )
                                            Text(
                                                text = if (canRedeem) "Ready to claim for ${item.starCost} ⭐!" else "${(item.starCost - availableStars).coerceAtLeast(0)} more ⭐ needed (${item.starCost} ⭐)",
                                                style = MaterialTheme.typography.labelSmall,
                                                color = if (canRedeem) KudozPurple else MaterialTheme.colorScheme.onSurfaceVariant
                                            )
                                        }
                                    }

                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        IconButton(
                                            onClick = { onEditReward(item) },
                                            modifier = Modifier.size(32.dp)
                                        ) {
                                            Icon(
                                                imageVector = Icons.Default.Edit,
                                                contentDescription = "Edit reward",
                                                modifier = Modifier.size(16.dp),
                                                tint = MaterialTheme.colorScheme.onSurfaceVariant
                                            )
                                        }
                                        IconButton(
                                            onClick = { onDeleteReward(item) },
                                            modifier = Modifier.size(32.dp)
                                        ) {
                                            Icon(
                                                imageVector = Icons.Default.DeleteOutline,
                                                contentDescription = "Delete reward",
                                                modifier = Modifier.size(16.dp),
                                                tint = MaterialTheme.colorScheme.onSurfaceVariant
                                            )
                                        }
                                    }
                                }

                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                                ) {
                                    LinearProgressIndicator(
                                        progress = { progress },
                                        modifier = Modifier
                                            .weight(1f)
                                            .height(7.dp)
                                            .clip(RoundedCornerShape(4.dp)),
                                        color = if (canRedeem) GoodGreen else KudozPurple,
                                        trackColor = MaterialTheme.colorScheme.surfaceVariant,
                                        strokeCap = StrokeCap.Round
                                    )

                                    Button(
                                        onClick = { onRedeemRewardItem(item) },
                                        enabled = canRedeem,
                                        shape = RoundedCornerShape(10.dp),
                                        colors = ButtonDefaults.buttonColors(
                                            containerColor = if (canRedeem) GoodGreen else MaterialTheme.colorScheme.surfaceVariant
                                        ),
                                        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp),
                                        modifier = Modifier.height(34.dp)
                                    ) {
                                        Text(
                                            text = "Claim ${item.starCost} ⭐",
                                            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold)
                                        )
                                    }
                                }
                            }
                        }
                    }

                    OutlinedButton(
                        onClick = onAddReward,
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Icon(Icons.Default.Add, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(Modifier.width(6.dp))
                        Text("Add Another Reward")
                    }
                }
            }
        }
    }
}

private val rewardEmojis = listOf("🎁", "🍦", "🎮", "🎬", "📖", "🍕", "🎨", "⚽", "🚴", "🧸")

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun RewardItemEditorDialog(
    initialItem: RewardItem? = null,
    onDismiss: () -> Unit,
    onSave: (title: String, emoji: String, starCost: Int) -> Unit
) {
    var title by remember(initialItem?.id) { mutableStateOf(initialItem?.title ?: "") }
    var emoji by remember(initialItem?.id) { mutableStateOf(initialItem?.emoji ?: "🎁") }
    var costText by remember(initialItem?.id) { mutableStateOf((initialItem?.starCost ?: 25).toString()) }

    val parsedCost = costText.toIntOrNull()
    val isValid = title.trim().isNotEmpty() && parsedCost != null && parsedCost in 1..100_000

    AlertDialog(
        onDismissRequest = onDismiss,
        shape = RoundedCornerShape(24.dp),
        title = {
            Text(
                text = if (initialItem == null) "Add Reward Treat" else "Edit Reward Treat",
                style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold)
            )
        },
        text = {
            Column(
                modifier = Modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Text(
                    text = "Pick an Icon",
                    style = MaterialTheme.typography.labelLarge
                )
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    rewardEmojis.forEach { candidate ->
                        FilterChip(
                            selected = emoji == candidate,
                            onClick = { emoji = candidate },
                            label = { Text(candidate, fontSize = 18.sp) }
                        )
                    }
                }

                OutlinedTextField(
                    value = title,
                    onValueChange = { if (it.length <= 100) title = it },
                    label = { Text("Reward Name") },
                    placeholder = { Text("e.g., Extra Story Time, Park Ice Cream") },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(capitalization = KeyboardCapitalization.Sentences),
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(12.dp)
                )

                OutlinedTextField(
                    value = costText,
                    onValueChange = { input ->
                        if (input.all { it.isDigit() } && input.length <= 6) {
                            costText = input
                        }
                    },
                    label = { Text("Star Cost ⭐") },
                    supportingText = { Text("Stars spent from Wallet (Explorer Milestones stay safe)") },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(12.dp)
                )
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    val cost = parsedCost ?: return@Button
                    if (isValid) {
                        onSave(title.trim().take(100), emoji.ifBlank { "🎁" }, cost.coerceIn(1, 100_000))
                    }
                },
                enabled = isValid
            ) {
                Text(if (initialItem == null) "Add Treat" else "Save")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Cancel")
            }
        }
    )
}
