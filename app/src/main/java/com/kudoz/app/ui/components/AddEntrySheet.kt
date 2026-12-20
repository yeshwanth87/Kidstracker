package com.kudoz.app.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Bolt
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.filled.Tune
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.DatePicker
import androidx.compose.material3.DatePickerDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.SuggestionChip
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberDatePickerState
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableLongStateOf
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
import androidx.compose.ui.unit.dp
import com.kudoz.app.data.model.BehaviorEntry
import com.kudoz.app.data.model.BehaviorPreset
import com.kudoz.app.ui.theme.GoodGreen
import com.kudoz.app.ui.theme.GoodGreenSurface
import com.kudoz.app.ui.theme.UnwantedRed
import com.kudoz.app.ui.theme.UnwantedRedSurface
import java.time.Instant
import java.time.LocalDate
import java.time.LocalTime
import java.time.ZoneId
import java.time.ZoneOffset
import java.time.format.DateTimeFormatter
import java.util.Locale
import kotlin.math.abs

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun AddEntrySheet(
    childName: String,
    initialIsPositive: Boolean,
    presets: List<BehaviorPreset>,
    editingEntry: BehaviorEntry? = null,
    initialDate: LocalDate = LocalDate.now(),
    onManagePresetsClick: (() -> Unit)? = null,
    onUpdatePresetPoints: ((BehaviorPreset, Int) -> Unit)? = null,
    onDismiss: () -> Unit,
    onSave: (title: String, signedPoints: Int, notes: String, timestamp: Long) -> Unit
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)

    var isPositive by remember {
        mutableStateOf(editingEntry?.isPositive ?: initialIsPositive)
    }
    var title by remember {
        mutableStateOf(editingEntry?.title ?: "")
    }
    var pointsText by remember {
        mutableStateOf(
            editingEntry?.let { abs(it.points).toString() } ?: "10"
        )
    }
    var notes by remember {
        mutableStateOf(editingEntry?.notes ?: "")
    }
    var selectedTimestamp by remember {
        mutableLongStateOf(
            editingEntry?.timestamp ?: initialDate
                .atTime(LocalTime.now())
                .atZone(ZoneId.systemDefault())
                .toInstant()
                .toEpochMilli()
        )
    }
    var selectedPresetId by remember { mutableStateOf<Long?>(null) }
    var selectedMcqOptionLabel by remember { mutableStateOf<String?>(null) }
    var showDatePicker by remember { mutableStateOf(false) }

    val matchingPresets = remember(presets, isPositive) {
        presets.filter { it.isPositive == isPositive }
    }
    val activeSelectedPreset = remember(presets, selectedPresetId, title) {
        selectedPresetId?.let { id ->
            presets.find { it.id == id && it.title.equals(title.trim(), ignoreCase = true) }
        }
    }
    val pointQuickValues = remember(isPositive) {
        if (isPositive) listOf(0, 5, 10, 15, 20) else listOf(5, 10, 15, 20, 25)
    }

    val parsedPoints = pointsText.toIntOrNull()
    val isValid = title.trim().isNotEmpty() && parsedPoints != null && (if (isPositive) parsedPoints >= 0 else parsedPoints > 0)

    val accentColor = if (isPositive) GoodGreen else UnwantedRed
    val formattedDate = remember(selectedTimestamp) {
        val date = Instant.ofEpochMilli(selectedTimestamp)
            .atZone(ZoneId.systemDefault())
            .toLocalDate()
        val today = LocalDate.now()
        when (date) {
            today -> "Today"
            today.minusDays(1) -> "Yesterday"
            else -> date.format(DateTimeFormatter.ofPattern("EEE, MMM d, yyyy", Locale.getDefault()))
        }
    }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        shape = RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .navigationBarsPadding()
                .imePadding()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp, vertical = 8.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // Header
            Text(
                text = if (editingEntry != null) "Edit Entry for $childName" else "Log Behavior for $childName",
                style = MaterialTheme.typography.headlineSmall
            )

            // Stars vs Zaps Toggle
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(16.dp))
                    .background(MaterialTheme.colorScheme.surfaceVariant)
                    .padding(4.dp),
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                BehaviorTypeTab(
                    label = "Earn Stars (+)",
                    selected = isPositive,
                    selectedColor = GoodGreen,
                    icon = Icons.Default.Star,
                    modifier = Modifier.weight(1f),
                    onClick = { isPositive = true }
                )
                BehaviorTypeTab(
                    label = "Log Zap (-)",
                    selected = !isPositive,
                    selectedColor = UnwantedRed,
                    icon = Icons.Default.Bolt,
                    modifier = Modifier.weight(1f),
                    onClick = { isPositive = false }
                )
            }

            // Quick Presets
            if (matchingPresets.isNotEmpty() || onManagePresetsClick != null) {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = if (isPositive) "Quick Star Missions" else "Common Zaps to Avoid",
                            style = MaterialTheme.typography.labelLarge,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        if (onManagePresetsClick != null) {
                            TextButton(onClick = onManagePresetsClick) {
                                Icon(
                                    imageVector = Icons.Default.Tune,
                                    contentDescription = null,
                                    modifier = Modifier.size(16.dp)
                                )
                                Spacer(Modifier.width(4.dp))
                                Text("Edit Stars")
                            }
                        }
                    }
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        matchingPresets.forEach { preset ->
                            val tiers = preset.tiers
                            val ptsAbs = abs(preset.defaultPoints)
                            val unit = if (tiers.isNotEmpty()) {
                                "MCQ"
                            } else if (preset.isPositive) {
                                "+$ptsAbs ⭐"
                            } else {
                                "-$ptsAbs ⚡"
                            }
                            SuggestionChip(
                                onClick = {
                                    title = preset.title
                                    selectedPresetId = preset.id
                                    if (tiers.isNotEmpty()) {
                                        val firstTier = tiers.first()
                                        isPositive = firstTier.points >= 0
                                        pointsText = abs(firstTier.points).toString()
                                        selectedMcqOptionLabel = firstTier.label
                                        notes = firstTier.label
                                    } else {
                                        pointsText = ptsAbs.toString()
                                        selectedMcqOptionLabel = null
                                    }
                                },
                                label = {
                                    Text("${preset.emoji} ${preset.title} ($unit)")
                                },
                                shape = RoundedCornerShape(12.dp)
                            )
                        }
                    }

                    if (activeSelectedPreset?.hasMcqTiers == true) {
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(
                            text = "Choose outcome option:",
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.primary
                        )
                        FlowRow(
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            activeSelectedPreset.tiers.forEach { tier ->
                                val tierSelected = selectedMcqOptionLabel == tier.label
                                val tierPtsLabel = when {
                                    tier.points > 0 -> "+${tier.points} ⭐"
                                    tier.points == 0 -> "0 ⭐"
                                    else -> "${tier.points} ⚡"
                                }
                                FilterChip(
                                    selected = tierSelected,
                                    onClick = {
                                        selectedMcqOptionLabel = tier.label
                                        isPositive = tier.points >= 0
                                        pointsText = abs(tier.points).toString()
                                        notes = tier.label
                                    },
                                    label = { Text("${tier.label} ($tierPtsLabel)") },
                                    shape = RoundedCornerShape(10.dp)
                                )
                            }
                        }
                    }
                }
            }

            // Behavior Title
            OutlinedTextField(
                value = title,
                onValueChange = { title = it },
                label = { Text(if (isPositive) "What earned Stars today?" else "What caused a Zap?") },
                placeholder = {
                    Text(if (isPositive) "e.g., Finished homework early" else "e.g., Refused to put away toys")
                },
                singleLine = true,
                keyboardOptions = KeyboardOptions(capitalization = KeyboardCapitalization.Sentences),
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(14.dp)
            )

            // Stars / Zaps Picker
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(
                    text = if (isPositive) "Stars to Award ⭐" else "Zaps to Deduct ⚡",
                    style = MaterialTheme.typography.labelLarge,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    pointQuickValues.forEach { value ->
                        val selected = pointsText == value.toString()
                        FilterChip(
                            selected = selected,
                            onClick = { pointsText = value.toString() },
                            label = {
                                Text(
                                    text = "${if (isPositive) "+" else "-"}$value",
                                    fontWeight = FontWeight.Bold
                                )
                            },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = if (isPositive) GoodGreenSurface else UnwantedRedSurface,
                                selectedLabelColor = accentColor
                            ),
                            shape = RoundedCornerShape(10.dp)
                        )
                    }
                }
                OutlinedTextField(
                    value = pointsText,
                    onValueChange = { input -> pointsText = input.filter { it.isDigit() }.take(3) },
                    label = { Text(if (isPositive) "Custom Stars" else "Custom Zaps") },
                    prefix = {
                        Text(
                            text = if (isPositive) "+" else "-",
                            color = accentColor,
                            fontWeight = FontWeight.Bold
                        )
                    },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(14.dp)
                )

                val activePreset = activeSelectedPreset?.takeUnless { it.hasMcqTiers }
                val currentPointsInt = parsedPoints ?: 0
                val newSignedPoints = if (isPositive) currentPointsInt else -currentPointsInt
                if (activePreset != null && currentPointsInt > 0 && activePreset.defaultPoints != newSignedPoints && onUpdatePresetPoints != null) {
                    val unitLabel = if (isPositive) "+$parsedPoints ⭐" else "-$parsedPoints ⚡"
                    TextButton(
                        onClick = { onUpdatePresetPoints(activePreset, newSignedPoints) }
                    ) {
                        Text("Save $unitLabel as default for \"${activePreset.title}\"")
                    }
                }
            }

            // Notes Field (Key requirement!)
            OutlinedTextField(
                value = notes,
                onValueChange = { notes = it },
                label = { Text("Notes / Context") },
                placeholder = {
                    Text(
                        if (isPositive) "e.g., Did it on the first ask with a great attitude!"
                        else "e.g., Needed 3 reminders, talked about doing better tomorrow."
                    )
                },
                minLines = 2,
                maxLines = 4,
                keyboardOptions = KeyboardOptions(capitalization = KeyboardCapitalization.Sentences),
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(14.dp)
            )

            // Date selector
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = "Entry Date",
                    style = MaterialTheme.typography.labelLarge,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                OutlinedButton(
                    onClick = { showDatePicker = true },
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.CalendarMonth,
                        contentDescription = null,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(Modifier.width(6.dp))
                    Text(formattedDate)
                }
            }

            // Action Buttons
            Button(
                onClick = {
                    val safePoints = parsedPoints
                    if (isValid) {
                        val validPts = safePoints ?: return@Button
                        val signedPoints = if (isPositive) validPts else -validPts
                        onSave(title.trim(), signedPoints, notes.trim(), selectedTimestamp)
                    }
                },
                enabled = isValid,
                colors = ButtonDefaults.buttonColors(
                    containerColor = accentColor,
                    contentColor = Color.White
                ),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(54.dp),
                shape = RoundedCornerShape(16.dp)
            ) {
                val displayPts = parsedPoints ?: 0
                val unit = when {
                    isPositive && displayPts == 0 -> "0 ⭐ Check-in"
                    isPositive -> "+$displayPts ⭐"
                    else -> "-$displayPts ⚡"
                }
                Text(
                    text = if (editingEntry != null) "Update Entry ($unit)"
                    else if (isPositive && displayPts == 0) "Log $unit"
                    else if (isPositive) "Award $unit" else "Log Zap ($unit)",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold
                )
            }

            Spacer(Modifier.height(12.dp))
        }
    }

    if (showDatePicker) {
        val currentLocalDate = Instant.ofEpochMilli(selectedTimestamp)
            .atZone(ZoneId.systemDefault())
            .toLocalDate()
        val initialUtcMillis = currentLocalDate.atStartOfDay(ZoneOffset.UTC).toInstant().toEpochMilli()
        val datePickerState = rememberDatePickerState(initialSelectedDateMillis = initialUtcMillis)

        DatePickerDialog(
            onDismissRequest = { showDatePicker = false },
            confirmButton = {
                TextButton(
                    onClick = {
                        datePickerState.selectedDateMillis?.let { utcMillis ->
                            val pickedDate = Instant.ofEpochMilli(utcMillis)
                                .atZone(ZoneOffset.UTC)
                                .toLocalDate()
                            val nowTime = LocalTime.now()
                            selectedTimestamp = pickedDate
                                .atTime(nowTime)
                                .atZone(ZoneId.systemDefault())
                                .toInstant()
                                .toEpochMilli()
                        }
                        showDatePicker = false
                    }
                ) {
                    Text("OK")
                }
            },
            dismissButton = {
                TextButton(onClick = { showDatePicker = false }) {
                    Text("Cancel")
                }
            }
        ) {
            DatePicker(state = datePickerState)
        }
    }
}

@Composable
private fun BehaviorTypeTab(
    label: String,
    selected: Boolean,
    selectedColor: Color,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    val bgColor = if (selected) selectedColor else Color.Transparent
    val contentColor = if (selected) Color.White else MaterialTheme.colorScheme.onSurfaceVariant

    Box(
        modifier = modifier
            .clip(RoundedCornerShape(12.dp))
            .background(bgColor)
            .clickable(onClick = onClick)
            .padding(vertical = 10.dp, horizontal = 8.dp),
        contentAlignment = Alignment.Center
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = contentColor,
                modifier = Modifier.size(18.dp)
            )
            Text(
                text = label,
                color = contentColor,
                style = MaterialTheme.typography.labelLarge,
                fontWeight = FontWeight.Bold
            )
        }
    }
}
