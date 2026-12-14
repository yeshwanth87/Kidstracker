package com.kudoz.app.ui.components

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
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
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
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
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.kudoz.app.data.model.BehaviorPreset
import com.kudoz.app.data.model.HabitTier
import com.kudoz.app.data.model.HabitTierSerializer
import com.kudoz.app.data.model.RoutineSlot
import com.kudoz.app.ui.theme.GoodGreen
import com.kudoz.app.ui.theme.GoodGreenSurface
import com.kudoz.app.ui.theme.UnwantedRed
import com.kudoz.app.ui.theme.UnwantedRedSurface
import kotlin.math.abs

private data class TierDraft(
    var label: String,
    var pointsText: String
)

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

    fun resetTierDraftsToDefault() {
        tierDrafts.clear()
        tierDrafts.addAll(
            listOf(
                TierDraft("By 7:30 AM", "10"),
                TierDraft("By 7:45 AM", "5"),
                TierDraft("8:00 AM+", "0")
            )
        )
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
            resetTierDraftsToDefault()
        }
    }

    fun clearEditor() {
        editingPreset = null
        title = ""
        pointsText = "10"
        isPositive = true
        isRoutineRecurring = false
        selectedSlot = RoutineSlot.MORNING
        useMcqTiers = false
        resetTierDraftsToDefault()
    }

    val validTiers = tierDrafts.mapNotNull { draft ->
        val lbl = draft.label.trim()
        val pts = draft.pointsText.trim().toIntOrNull()
        if (lbl.isNotEmpty() && pts != null && pts in -1000..1000) {
            HabitTier(lbl, pts)
        } else null
    }
    val parsedPoints = pointsText.toIntOrNull() ?: 0
    val canSave = title.trim().isNotEmpty() && if (useMcqTiers) {
        validTiers.size >= 2
    } else {
        parsedPoints in 1..1000
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        shape = RoundedCornerShape(24.dp),
        title = {
            Text("Categories & Routine Builder", style = MaterialTheme.typography.titleLarge)
        },
        text = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                // Routine / Recurring vs One-Time Mode
                Text(
                    text = "Category Type",
                    style = MaterialTheme.typography.labelLarge
                )
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    FilterChip(
                        selected = isRoutineRecurring,
                        onClick = { isRoutineRecurring = true },
                        label = { Text("🔄 Routine / Recurring") }
                    )
                    FilterChip(
                        selected = !isRoutineRecurring,
                        onClick = {
                            isRoutineRecurring = false
                            useMcqTiers = false
                        },
                        label = { Text("1️⃣ One-Time Task") }
                    )
                }

                if (isRoutineRecurring) {
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        verticalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        RoutineSlot.entries.forEach { slot ->
                            FilterChip(
                                selected = selectedSlot == slot,
                                onClick = { selectedSlot = slot },
                                label = { Text("${slot.emoji} ${slot.label}") }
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
                                text = "Reward by time or level (supports +Stars, 0 ⭐, -Zaps)",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        Switch(
                            checked = useMcqTiers,
                            onCheckedChange = { useMcqTiers = it }
                        )
                    }
                } else {
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        FilterChip(
                            selected = isPositive,
                            onClick = { isPositive = true },
                            label = { Text("⭐ Star (+)") }
                        )
                        FilterChip(
                            selected = !isPositive,
                            onClick = { isPositive = false },
                            label = { Text("⚡ Zap (-)") }
                        )
                    }
                }

                // Title & Fixed Points (when not using MCQ tiers)
                Row(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    OutlinedTextField(
                        value = title,
                        onValueChange = { if (it.length <= 120) title = it },
                        label = { Text(if (isRoutineRecurring) "Routine Name" else "Category Name") },
                        placeholder = { Text(if (useMcqTiers) "e.g., Wake Up Time" else "e.g., Science Project") },
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(capitalization = KeyboardCapitalization.Sentences),
                        modifier = Modifier.weight(1.7f),
                        shape = RoundedCornerShape(12.dp)
                    )
                    if (!useMcqTiers) {
                        OutlinedTextField(
                            value = pointsText,
                            onValueChange = { input -> pointsText = input.filter { it.isDigit() }.take(3) },
                            label = { Text(if (isPositive) "⭐" else "⚡") },
                            singleLine = true,
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                            modifier = Modifier.weight(0.8f),
                            shape = RoundedCornerShape(12.dp)
                        )
                    }
                }

                // Inline MCQ Choice Editor
                if (useMcqTiers) {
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
                                    label = { Text("Option ${idx + 1}") },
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
                                            contentDescription = "Remove option",
                                            modifier = Modifier.size(16.dp)
                                        )
                                    }
                                }
                            }
                        }
                        if (tierDrafts.size < 6) {
                            TextButton(
                                onClick = { tierDrafts.add(TierDraft("New Option", "0")) }
                            ) {
                                Icon(Icons.Default.Add, contentDescription = null, modifier = Modifier.size(16.dp))
                                Spacer(Modifier.width(4.dp))
                                Text("Add MCQ Option")
                            }
                        }
                    }
                }

                fun buildSavedPreset(existing: BehaviorPreset?): BehaviorPreset {
                    val encodedTiers = if (isRoutineRecurring && useMcqTiers) {
                        HabitTierSerializer.encode(validTiers)
                    } else {
                        ""
                    }
                    val resolvedDefaultPts = if (isRoutineRecurring && useMcqTiers) {
                        validTiers.maxOfOrNull { it.points } ?: 0
                    } else if (isPositive || isRoutineRecurring) {
                        parsedPoints.coerceIn(1, 1000)
                    } else {
                        -parsedPoints.coerceIn(1, 1000)
                    }
                    val resolvedEmoji = existing?.emoji ?: when {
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

                val currentEditing = editingPreset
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
                                }
                            },
                            enabled = canSave,
                            modifier = Modifier.weight(1.5f),
                            shape = RoundedCornerShape(12.dp)
                        ) {
                            Icon(Icons.Default.Check, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(Modifier.width(4.dp))
                            Text("Update Category")
                        }
                    }
                } else {
                    Button(
                        onClick = {
                            if (canSave) {
                                onAddPreset(buildSavedPreset(null))
                                clearEditor()
                            }
                        },
                        enabled = canSave,
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Icon(Icons.Default.Add, contentDescription = null)
                        Text(if (isRoutineRecurring) " Save Routine" else " Save One-Time Category")
                    }
                }

                OutlinedButton(
                    onClick = onAddStarterRoutineTemplates,
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Icon(Icons.Default.AutoAwesome, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(Modifier.width(6.dp))
                    Text("Add Wake Up / Bedtime / Screen MCQ Templates")
                }

                HorizontalDivider(modifier = Modifier.padding(vertical = 4.dp))

                Text(
                    text = "Existing Categories (tap ✎ to switch Routine vs One-Time or edit MCQ)",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )

                LazyColumn(
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(max = 210.dp),
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    items(presets, key = { it.id }) { preset ->
                        val isBeingEdited = editingPreset?.id == preset.id
                        Surface(
                            color = if (isBeingEdited) {
                                MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.45f)
                            } else {
                                MaterialTheme.colorScheme.surface
                            },
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(12.dp))
                                .clickable { startEditing(preset) }
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(start = 6.dp, top = 2.dp, bottom = 2.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = "${preset.emoji} ${preset.title}",
                                        style = MaterialTheme.typography.bodyMedium
                                    )
                                    val sub = when {
                                        preset.hasMcqTiers ->
                                            "🔄 ${preset.routineSlotEnum.label} • MCQ (${preset.tiers.size} choices)"
                                        preset.isDailyQuest ->
                                            "🔄 ${preset.routineSlotEnum.label} Routine"
                                        else ->
                                            "1️⃣ One-Time Category"
                                    }
                                    Text(
                                        text = sub,
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.primary
                                    )
                                }
                                Surface(
                                    color = if (preset.isPositive) GoodGreenSurface else UnwantedRedSurface,
                                    shape = RoundedCornerShape(8.dp),
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(8.dp))
                                        .clickable { startEditing(preset) }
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
                                        contentDescription = "Edit preset",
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
                                        contentDescription = "Delete preset",
                                        tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                        modifier = Modifier.size(18.dp)
                                    )
                                }
                            }
                        }
                    }
                }
            }
        },
        confirmButton = {
            TextButton(onClick = onDismiss) {
                Text("Done")
            }
        }
    )
}
