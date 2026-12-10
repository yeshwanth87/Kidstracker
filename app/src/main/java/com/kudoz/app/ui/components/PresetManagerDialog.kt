package com.kudoz.app.ui.components

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Check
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
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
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
import com.kudoz.app.ui.theme.GoodGreen
import com.kudoz.app.ui.theme.GoodGreenSurface
import com.kudoz.app.ui.theme.UnwantedRed
import com.kudoz.app.ui.theme.UnwantedRedSurface
import kotlin.math.abs

@Composable
fun PresetManagerDialog(
    presets: List<BehaviorPreset>,
    onDismiss: () -> Unit,
    onAddPreset: (title: String, signedPoints: Int, emoji: String, isDailyQuest: Boolean) -> Unit,
    onUpdatePreset: (BehaviorPreset) -> Unit = {},
    onDeletePreset: (BehaviorPreset) -> Unit
) {
    var editingPreset by remember { mutableStateOf<BehaviorPreset?>(null) }
    var title by remember { mutableStateOf("") }
    var pointsText by remember { mutableStateOf("10") }
    var isPositive by remember { mutableStateOf(true) }
    var isDailyQuest by remember { mutableStateOf(false) }

    val parsedPoints = pointsText.toIntOrNull() ?: 0
    val canSave = title.trim().isNotEmpty() && parsedPoints > 0

    fun startEditing(preset: BehaviorPreset) {
        editingPreset = preset
        title = preset.title
        pointsText = abs(preset.defaultPoints).toString()
        isPositive = preset.isPositive
        isDailyQuest = preset.isDailyQuest
    }

    fun clearEditor() {
        editingPreset = null
        title = ""
        pointsText = "10"
        isDailyQuest = false
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        shape = RoundedCornerShape(24.dp),
        title = {
            Text("Manage Star & Zap Presets", style = MaterialTheme.typography.titleLarge)
        },
        text = {
            Column(
                modifier = Modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    FilterChip(
                        selected = isPositive,
                        onClick = { isPositive = true },
                        label = { Text("⭐ Star (+)") }
                    )
                    FilterChip(
                        selected = !isPositive,
                        onClick = {
                            isPositive = false
                            isDailyQuest = false
                        },
                        label = { Text("⚡ Zap (-)") }
                    )
                    if (isPositive) {
                        FilterChip(
                            selected = isDailyQuest,
                            onClick = { isDailyQuest = !isDailyQuest },
                            label = { Text("🎯 Daily Quest") }
                        )
                    }
                }

                Row(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    OutlinedTextField(
                        value = title,
                        onValueChange = { title = it },
                        label = { Text("Habit Name") },
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(capitalization = KeyboardCapitalization.Sentences),
                        modifier = Modifier.weight(1.7f),
                        shape = RoundedCornerShape(12.dp)
                    )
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
                                    val signed = if (isPositive) parsedPoints else -parsedPoints
                                    val emoji = if (currentEditing.isPositive == isPositive) {
                                        currentEditing.emoji
                                    } else if (isPositive) {
                                        "⭐"
                                    } else {
                                        "⚡"
                                    }
                                    onUpdatePreset(
                                        currentEditing.copy(
                                            title = title.trim(),
                                            defaultPoints = signed,
                                            emoji = emoji,
                                            isDailyQuest = isPositive && isDailyQuest
                                        )
                                    )
                                    clearEditor()
                                }
                            },
                            enabled = canSave,
                            modifier = Modifier.weight(1.5f),
                            shape = RoundedCornerShape(12.dp)
                        ) {
                            Icon(Icons.Default.Check, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(Modifier.width(4.dp))
                            Text("Update Preset")
                        }
                    }
                } else {
                    Button(
                        onClick = {
                            if (canSave) {
                                val signed = if (isPositive) parsedPoints else -parsedPoints
                                val emoji = if (isPositive) "⭐" else "⚡"
                                onAddPreset(title.trim(), signed, emoji, isPositive && isDailyQuest)
                                title = ""
                                isDailyQuest = false
                            }
                        },
                        enabled = canSave,
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Icon(Icons.Default.Add, contentDescription = null)
                        Text(" Add Quick Preset")
                    }
                }

                HorizontalDivider(modifier = Modifier.padding(vertical = 4.dp))

                Text(
                    text = "Tap any preset or ✎ to update its Stars/Zaps",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )

                LazyColumn(
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(max = 260.dp),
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
                                    if (preset.isDailyQuest) {
                                        Text(
                                            text = "🎯 Daily Quest",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = MaterialTheme.colorScheme.primary
                                        )
                                    }
                                }
                                Surface(
                                    color = if (preset.isPositive) GoodGreenSurface else UnwantedRedSurface,
                                    shape = RoundedCornerShape(8.dp),
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(8.dp))
                                        .clickable { startEditing(preset) }
                                ) {
                                    Text(
                                        text = if (preset.defaultPoints >= 0) "+${preset.defaultPoints} ⭐" else "${preset.defaultPoints} ⚡",
                                        color = if (preset.isPositive) GoodGreen else UnwantedRed,
                                        fontWeight = FontWeight.Bold,
                                        style = MaterialTheme.typography.labelMedium,
                                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                                    )
                                }
                                IconButton(onClick = { startEditing(preset) }) {
                                    Icon(
                                        imageVector = Icons.Default.Edit,
                                        contentDescription = "Edit preset stars",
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
