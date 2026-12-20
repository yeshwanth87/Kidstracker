package com.kudoz.app.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.kudoz.app.data.model.BehaviorPreset
import com.kudoz.app.data.model.HabitTier
import com.kudoz.app.data.model.HabitTierSerializer
import com.kudoz.app.data.model.RoutineSlot
import com.kudoz.app.ui.theme.GoodGreen
import com.kudoz.app.ui.theme.GoodGreenSurface
import com.kudoz.app.ui.theme.KudozPurple
import com.kudoz.app.ui.theme.UnwantedRed
import com.kudoz.app.ui.theme.UnwantedRedSurface
import kotlin.math.abs

private data class TierDraft(
    val label: String,
    val pointsText: String
)

private enum class SavedListFilter(val label: String) {
    ALL("All"),
    ROUTINES("🔄 Routines"),
    ZAPS("⚡ Zaps")
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun PresetManagerDialog(
    presets: List<BehaviorPreset>,
    onDismiss: () -> Unit,
    onAddPreset: (BehaviorPreset) -> Unit,
    onUpdatePreset: (BehaviorPreset) -> Unit = {},
    onDeletePreset: (BehaviorPreset) -> Unit,
    onAddStarterRoutineTemplates: () -> Unit = {}
) {
    var activeTab by remember { mutableIntStateOf(0) } // 0 = Builder, 1 = Saved List
    var listFilter by remember { mutableStateOf(SavedListFilter.ALL) }

    var editingPreset by remember { mutableStateOf<BehaviorPreset?>(null) }
    var title by remember { mutableStateOf("") }
    var pointsText by remember { mutableStateOf("10") }
    var isPositive by remember { mutableStateOf(true) }
    var isRoutineRecurring by remember { mutableStateOf(false) }
    var selectedSlot by remember { mutableStateOf(RoutineSlot.MORNING) }
    var useMcqTiers by remember { mutableStateOf(false) }

    val tierDrafts = remember {
        mutableStateListOf(
            TierDraft("By 7:30 AM", "10"),
            TierDraft("By 7:45 AM", "5"),
            TierDraft("8:00 AM+", "0")
        )
    }

    fun resetTierDrafts(positiveMode: Boolean) {
        tierDrafts.clear()
        if (positiveMode) {
            tierDrafts.addAll(
                listOf(
                    TierDraft("By 7:30 AM", "10"),
                    TierDraft("By 7:45 AM", "5"),
                    TierDraft("8:00 AM+", "0")
                )
            )
        } else {
            tierDrafts.addAll(
                listOf(
                    TierDraft("Minor Slip", "-5"),
                    TierDraft("Repeated", "-10"),
                    TierDraft("Handled Well", "0")
                )
            )
        }
    }

    fun startEditing(preset: BehaviorPreset) {
        editingPreset = preset
        title = preset.title
        pointsText = abs(preset.defaultPoints).toString()
        isPositive = preset.isPositive
        isRoutineRecurring = preset.isDailyQuest
        selectedSlot = preset.routineSlotEnum
        val existingTiers = preset.tiers
        useMcqTiers = existingTiers.isNotEmpty()
        if (existingTiers.isNotEmpty()) {
            tierDrafts.clear()
            existingTiers.forEach { t ->
                tierDrafts.add(TierDraft(t.label, t.points.toString()))
            }
        } else {
            resetTierDrafts(preset.isPositive)
        }
        activeTab = 0
    }

    fun clearEditor() {
        editingPreset = null
        title = ""
        pointsText = "10"
        isPositive = true
        isRoutineRecurring = false
        selectedSlot = RoutineSlot.MORNING
        useMcqTiers = false
        resetTierDrafts(true)
    }

    val validTiers = tierDrafts.mapNotNull { draft ->
        val lbl = draft.label.trim()
        val pts = draft.pointsText.trim().toIntOrNull()
        if (lbl.isNotEmpty() && pts != null && pts in -1000..1000) {
            HabitTier(lbl, pts)
        } else null
    }
    val parsedPoints = pointsText.toIntOrNull() ?: 0
    val canSave = title.trim().isNotEmpty() && if (isRoutineRecurring && useMcqTiers) {
        validTiers.size >= 2
    } else {
        parsedPoints in 1..1000
    }

    fun buildSavedPreset(existing: BehaviorPreset?): BehaviorPreset {
        val encodedTiers = if (isRoutineRecurring && useMcqTiers) {
            HabitTierSerializer.encode(validTiers)
        } else {
            ""
        }
        val resolvedDefaultPts = if (isRoutineRecurring && useMcqTiers) {
            if (isPositive) {
                validTiers.maxOfOrNull { it.points } ?: 0
            } else {
                validTiers.minOfOrNull { it.points } ?: 0
            }
        } else if (isPositive) {
            parsedPoints.coerceIn(1, 1000)
        } else {
            -parsedPoints.coerceIn(1, 1000)
        }
        val resolvedEmoji = existing?.emoji ?: when {
            isRoutineRecurring && !isPositive -> "⚡"
            isRoutineRecurring -> selectedSlot.emoji
            isPositive -> "⭐"
            else -> "⚡"
        }
        return (existing ?: BehaviorPreset(
            title = title.trim(),
            defaultPoints = resolvedDefaultPts,
            emoji = resolvedEmoji
        )).copy(
            title = title.trim(),
            defaultPoints = resolvedDefaultPts,
            emoji = resolvedEmoji,
            isDailyQuest = isRoutineRecurring,
            routineSlot = if (isRoutineRecurring) selectedSlot.name else RoutineSlot.ANYTIME.name,
            tiersJson = encodedTiers
        )
    }

    val filteredPresets = remember(presets, listFilter) {
        when (listFilter) {
            SavedListFilter.ALL -> presets
            SavedListFilter.ROUTINES -> presets.filter { it.isDailyQuest }
            SavedListFilter.ZAPS -> presets.filter { !it.isPositive }
        }
    }

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Surface(
            modifier = Modifier
                .safeDrawingPadding()
                .fillMaxWidth(0.95f)
                .clip(RoundedCornerShape(26.dp)),
            shape = RoundedCornerShape(26.dp),
            color = MaterialTheme.colorScheme.surface,
            tonalElevation = 6.dp
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(18.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                // Header
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "Routines & Categories",
                            style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold)
                        )
                        Text(
                            text = "Create recurring Star/Zap routines or one-time logs",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    IconButton(onClick = onDismiss) {
                        Icon(Icons.Default.Close, contentDescription = "Close")
                    }
                }

                // Clean Top Segmented Switch: Builder vs Saved List
                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.65f),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(4.dp),
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        SegmentedTabButton(
                            label = if (editingPreset != null) "✎ Edit Item" else "➕ Create New",
                            selected = activeTab == 0,
                            onClick = { activeTab = 0 },
                            modifier = Modifier.weight(1f)
                        )
                        SegmentedTabButton(
                            label = "📋 Saved (${presets.size})",
                            selected = activeTab == 1,
                            onClick = { activeTab = 1 },
                            modifier = Modifier.weight(1f)
                        )
                    }
                }

                if (activeTab == 0) {
                    // BUILDER TAB
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(max = 460.dp)
                            .verticalScroll(rememberScrollState()),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        // 1. Frequency Type (Equal width, never wraps awkwardly)
                        BuilderSectionCard(title = "1. Schedule Type") {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                SelectableOptionCard(
                                    label = "🔄 Routine",
                                    sub = "Repeats daily",
                                    selected = isRoutineRecurring,
                                    accent = KudozPurple,
                                    onClick = { isRoutineRecurring = true },
                                    modifier = Modifier.weight(1f)
                                )
                                SelectableOptionCard(
                                    label = "1️⃣ One-Time",
                                    sub = "Quick log chip",
                                    selected = !isRoutineRecurring,
                                    accent = GoodGreen,
                                    onClick = {
                                        isRoutineRecurring = false
                                        useMcqTiers = false
                                    },
                                    modifier = Modifier.weight(1f)
                                )
                            }
                        }

                        // 2. Outcome Kind: Star (+) vs Zap (-) ALWAYS visible for BOTH Routine & One-Time
                        BuilderSectionCard(title = "2. Behavior Category") {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                SelectableOptionCard(
                                    label = "⭐ Star (+)",
                                    sub = "Reward habit",
                                    selected = isPositive,
                                    accent = GoodGreen,
                                    onClick = {
                                        if (!isPositive) {
                                            isPositive = true
                                            if (tierDrafts.size == 3 && tierDrafts[0].label == "Minor Slip") {
                                                resetTierDrafts(true)
                                            }
                                        }
                                    },
                                    modifier = Modifier.weight(1f)
                                )
                                SelectableOptionCard(
                                    label = "⚡ Zap (-)",
                                    sub = "Deduction / reminder",
                                    selected = !isPositive,
                                    accent = UnwantedRed,
                                    onClick = {
                                        if (isPositive) {
                                            isPositive = false
                                            if (tierDrafts.size == 3 && tierDrafts[0].label == "By 7:30 AM") {
                                                resetTierDrafts(false)
                                            }
                                        }
                                    },
                                    modifier = Modifier.weight(1f)
                                )
                            }
                        }

                        // 3. Time Slot + MCQ toggle (Routine only)
                        if (isRoutineRecurring) {
                            BuilderSectionCard(title = "3. Daily Slot & Options") {
                                FlowRow(
                                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                                    verticalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    RoutineSlot.entries.forEach { slot ->
                                        FilterChip(
                                            selected = selectedSlot == slot,
                                            onClick = { selectedSlot = slot },
                                            label = {
                                                Text(
                                                    text = "${slot.emoji} ${slot.label}",
                                                    maxLines = 1
                                                )
                                            }
                                        )
                                    }
                                }

                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(
                                            text = "MCQ Range Choices",
                                            style = MaterialTheme.typography.labelLarge
                                        )
                                        Text(
                                            text = "Multiple time/level options (supports +, 0 ⭐, -)",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    }
                                    Switch(
                                        checked = useMcqTiers,
                                        onCheckedChange = { useMcqTiers = it }
                                    )
                                }
                            }
                        }

                        // 4. Title & Points / MCQ Drafts
                        BuilderSectionCard(
                            title = if (isRoutineRecurring) "4. Routine Details" else "3. Category Details"
                        ) {
                            Row(
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                OutlinedTextField(
                                    value = title,
                                    onValueChange = { if (it.length <= 120) title = it },
                                    label = { Text(if (isRoutineRecurring) "Routine Title" else "Category Title") },
                                    placeholder = {
                                        Text(
                                            when {
                                                !isPositive && isRoutineRecurring -> "e.g., Screen Overuse"
                                                useMcqTiers -> "e.g., Wake Up Time"
                                                else -> "e.g., Finished Homework"
                                            }
                                        )
                                    },
                                    singleLine = true,
                                    keyboardOptions = KeyboardOptions(capitalization = KeyboardCapitalization.Sentences),
                                    modifier = Modifier.weight(1.75f),
                                    shape = RoundedCornerShape(12.dp)
                                )
                                if (!(isRoutineRecurring && useMcqTiers)) {
                                    OutlinedTextField(
                                        value = pointsText,
                                        onValueChange = { input -> pointsText = input.filter { it.isDigit() }.take(3) },
                                        label = { Text(if (isPositive) "+⭐" else "-⚡") },
                                        singleLine = true,
                                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                                        modifier = Modifier.weight(0.8f),
                                        shape = RoundedCornerShape(12.dp)
                                    )
                                }
                            }

                            if (isRoutineRecurring && useMcqTiers) {
                                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                    tierDrafts.forEachIndexed { idx, draft ->
                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            OutlinedTextField(
                                                value = draft.label,
                                                onValueChange = { txt ->
                                                    if (txt.length <= 40) tierDrafts[idx] = draft.copy(label = txt)
                                                },
                                                label = { Text("Choice ${idx + 1}") },
                                                singleLine = true,
                                                modifier = Modifier.weight(1.6f),
                                                shape = RoundedCornerShape(10.dp)
                                            )
                                            OutlinedTextField(
                                                value = draft.pointsText,
                                                onValueChange = { txt ->
                                                    val clean = txt.filterIndexed { i, ch ->
                                                        ch.isDigit() || (i == 0 && (ch == '-' || ch == '+'))
                                                    }.take(4)
                                                    tierDrafts[idx] = draft.copy(pointsText = clean)
                                                },
                                                label = { Text("Pts") },
                                                singleLine = true,
                                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                                                modifier = Modifier.weight(0.8f),
                                                shape = RoundedCornerShape(10.dp)
                                            )
                                            if (tierDrafts.size > 2) {
                                                IconButton(
                                                    onClick = { tierDrafts.removeAt(idx) },
                                                    modifier = Modifier.size(30.dp)
                                                ) {
                                                    Icon(
                                                        imageVector = Icons.Default.Close,
                                                        contentDescription = "Remove choice",
                                                        modifier = Modifier.size(16.dp)
                                                    )
                                                }
                                            }
                                        }
                                    }
                                    if (tierDrafts.size < 6) {
                                        TextButton(
                                            onClick = { tierDrafts.add(TierDraft("New Option", "0")) },
                                            contentPadding = PaddingValues(horizontal = 4.dp, vertical = 2.dp)
                                        ) {
                                            Icon(Icons.Default.Add, contentDescription = null, modifier = Modifier.size(16.dp))
                                            Spacer(Modifier.width(4.dp))
                                            Text("Add Choice")
                                        }
                                    }
                                }
                            }
                        }

                        // Save / Update Actions
                        val currentEditing = editingPreset
                        val primaryAccent = if (isPositive) GoodGreen else UnwantedRed
                        if (currentEditing != null) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                OutlinedButton(
                                    onClick = { clearEditor() },
                                    modifier = Modifier.weight(1f),
                                    shape = RoundedCornerShape(12.dp)
                                ) {
                                    Text("Cancel")
                                }
                                Button(
                                    onClick = {
                                        if (canSave) {
                                            onUpdatePreset(buildSavedPreset(currentEditing))
                                            clearEditor()
                                            activeTab = 1
                                        }
                                    },
                                    enabled = canSave,
                                    colors = ButtonDefaults.buttonColors(
                                        containerColor = primaryAccent,
                                        contentColor = Color.White
                                    ),
                                    modifier = Modifier.weight(1.5f),
                                    shape = RoundedCornerShape(12.dp)
                                ) {
                                    Icon(Icons.Default.Check, contentDescription = null, modifier = Modifier.size(18.dp))
                                    Spacer(Modifier.width(4.dp))
                                    Text("Update", fontWeight = FontWeight.Bold)
                                }
                            }
                        } else {
                            Button(
                                onClick = {
                                    if (canSave) {
                                        onAddPreset(buildSavedPreset(null))
                                        clearEditor()
                                        activeTab = 1
                                    }
                                },
                                enabled = canSave,
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = primaryAccent,
                                    contentColor = Color.White
                                ),
                                modifier = Modifier.fillMaxWidth(),
                                shape = RoundedCornerShape(12.dp)
                            ) {
                                Icon(Icons.Default.Add, contentDescription = null, modifier = Modifier.size(18.dp))
                                Spacer(Modifier.width(4.dp))
                                val typeName = if (isRoutineRecurring) "Routine" else "Category"
                                val kindName = if (isPositive) "Star" else "Zap"
                                Text("Save $kindName $typeName", fontWeight = FontWeight.Bold)
                            }
                        }

                        OutlinedButton(
                            onClick = {
                                onAddStarterRoutineTemplates()
                                activeTab = 1
                            },
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(12.dp)
                        ) {
                            Icon(Icons.Default.AutoAwesome, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(Modifier.width(6.dp))
                            Text("Load Starter MCQ Routine Templates")
                        }
                    }
                } else {
                    // SAVED LIST TAB
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        SavedListFilter.entries.forEach { filter ->
                            FilterChip(
                                selected = listFilter == filter,
                                onClick = { listFilter = filter },
                                label = { Text(filter.label) }
                            )
                        }
                    }

                    LazyColumn(
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(min = 200.dp, max = 380.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        if (filteredPresets.isEmpty()) {
                            item {
                                Text(
                                    text = "No categories match this filter yet.",
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    textAlign = TextAlign.Center,
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(vertical = 24.dp)
                                )
                            }
                        } else {
                            items(filteredPresets, key = { it.id }) { preset ->
                                val isBeingEdited = editingPreset?.id == preset.id
                                Surface(
                                    color = if (isBeingEdited) {
                                        MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.45f)
                                    } else {
                                        MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.35f)
                                    },
                                    shape = RoundedCornerShape(14.dp),
                                    border = BorderStroke(
                                        1.dp,
                                        MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.6f)
                                    ),
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clip(RoundedCornerShape(14.dp))
                                        .clickable { startEditing(preset) }
                                ) {
                                    Row(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(start = 12.dp, end = 4.dp, top = 8.dp, bottom = 8.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.SpaceBetween
                                    ) {
                                        Column(modifier = Modifier.weight(1f)) {
                                            Text(
                                                text = "${preset.emoji} ${preset.title}",
                                                style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.SemiBold),
                                                maxLines = 1,
                                                overflow = TextOverflow.Ellipsis
                                            )
                                            val kindBadge = if (preset.isPositive) "Star" else "Zap"
                                            val sub = when {
                                                preset.hasMcqTiers ->
                                                    "🔄 ${preset.routineSlotEnum.label} • MCQ (${preset.tiers.size})"
                                                preset.isDailyQuest ->
                                                    "🔄 ${preset.routineSlotEnum.label} • $kindBadge Routine"
                                                else ->
                                                    "1️⃣ One-Time • $kindBadge"
                                            }
                                            Text(
                                                text = sub,
                                                style = MaterialTheme.typography.labelSmall,
                                                color = if (preset.isPositive) MaterialTheme.colorScheme.primary else UnwantedRed
                                            )
                                        }
                                        Surface(
                                            color = if (preset.isPositive) GoodGreenSurface else UnwantedRedSurface,
                                            shape = RoundedCornerShape(8.dp)
                                        ) {
                                            Text(
                                                text = if (preset.hasMcqTiers) "MCQ" else formatSignedPoints(preset.defaultPoints),
                                                color = if (preset.isPositive) GoodGreen else UnwantedRed,
                                                fontWeight = FontWeight.Bold,
                                                style = MaterialTheme.typography.labelMedium,
                                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                                            )
                                        }
                                        IconButton(onClick = { startEditing(preset) }) {
                                            Icon(
                                                imageVector = Icons.Default.Edit,
                                                contentDescription = "Edit category",
                                                tint = MaterialTheme.colorScheme.primary,
                                                modifier = Modifier.size(18.dp)
                                            )
                                        }
                                        IconButton(
                                            onClick = {
                                                if (editingPreset?.id == preset.id) clearEditor()
                                                onDeletePreset(preset)
                                            }
                                        ) {
                                            Icon(
                                                imageVector = Icons.Default.DeleteOutline,
                                                contentDescription = "Delete category",
                                                tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                                modifier = Modifier.size(18.dp)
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
    }
}

@Composable
private fun SegmentedTabButton(
    label: String,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        shape = RoundedCornerShape(10.dp),
        color = if (selected) MaterialTheme.colorScheme.surface else Color.Transparent,
        tonalElevation = if (selected) 2.dp else 0.dp,
        modifier = modifier
            .clip(RoundedCornerShape(10.dp))
            .clickable(onClick = onClick)
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelLarge.copy(
                fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium
            ),
            color = if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant,
            textAlign = TextAlign.Center,
            maxLines = 1,
            modifier = Modifier.padding(vertical = 8.dp, horizontal = 6.dp)
        )
    }
}

@Composable
private fun BuilderSectionCard(
    title: String,
    content: @Composable () -> Unit
) {
    Surface(
        shape = RoundedCornerShape(16.dp),
        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.35f),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.55f)),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(12.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Text(
                text = title,
                style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            content()
        }
    }
}

@Composable
private fun SelectableOptionCard(
    label: String,
    sub: String,
    selected: Boolean,
    accent: Color,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        shape = RoundedCornerShape(12.dp),
        color = if (selected) accent.copy(alpha = 0.14f) else MaterialTheme.colorScheme.surface,
        border = BorderStroke(
            width = if (selected) 1.5.dp else 1.dp,
            color = if (selected) accent else MaterialTheme.colorScheme.outlineVariant
        ),
        modifier = modifier
            .clip(RoundedCornerShape(12.dp))
            .clickable(onClick = onClick)
    ) {
        Column(
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 9.dp),
            verticalArrangement = Arrangement.spacedBy(2.dp)
        ) {
            Text(
                text = label,
                style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                color = if (selected) accent else MaterialTheme.colorScheme.onSurface,
                maxLines = 1
            )
            Text(
                text = sub,
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 1
            )
        }
    }
}
