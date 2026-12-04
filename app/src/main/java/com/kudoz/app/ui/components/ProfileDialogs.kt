package com.kudoz.app.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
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
import androidx.compose.ui.unit.sp
import com.kudoz.app.data.model.AgeGroup
import com.kudoz.app.data.model.ExplorerRealm
import com.kudoz.app.data.model.KidProfile
import com.kudoz.app.data.model.ProfileDefaults

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun ProfileEditorDialog(
    initialProfile: KidProfile? = null,
    onDismiss: () -> Unit,
    onSave: (
        name: String,
        avatar: String,
        colorHex: Long,
        goal: Int,
        reward: String,
        ageGroup: AgeGroup,
        explorerRealm: ExplorerRealm
    ) -> Unit
) {
    var name by remember { mutableStateOf(initialProfile?.name ?: "") }
    var selectedAvatar by remember { mutableStateOf(initialProfile?.avatarEmoji ?: ProfileDefaults.avatars.first()) }
    var selectedColor by remember { mutableLongStateOf(initialProfile?.accentColorHex ?: ProfileDefaults.accentColors.first()) }
    var goalText by remember { mutableStateOf((initialProfile?.monthlyGoal ?: 100).toString()) }
    var rewardTitle by remember { mutableStateOf(initialProfile?.rewardTitle ?: "") }
    var selectedAgeGroup by remember { mutableStateOf(initialProfile?.ageGroupEnum ?: AgeGroup.AGES_8_10) }
    var selectedRealm by remember { mutableStateOf(initialProfile?.explorerRealmEnum ?: ExplorerRealm.CONSTELLATIONS) }

    val isEditing = initialProfile != null
    val parsedGoal = goalText.toIntOrNull() ?: 0
    val isValid = name.trim().isNotEmpty() && parsedGoal >= 10

    AlertDialog(
        onDismissRequest = onDismiss,
        shape = RoundedCornerShape(24.dp),
        title = {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Box(
                    modifier = Modifier
                        .size(40.dp)
                        .clip(CircleShape)
                        .background(Color(selectedColor).copy(alpha = 0.2f)),
                    contentAlignment = Alignment.Center
                ) {
                    Text(text = selectedAvatar, fontSize = 22.sp)
                }
                Text(
                    text = if (isEditing) "Edit Child Profile" else "Add Child Profile",
                    style = MaterialTheme.typography.titleLarge
                )
            }
        },
        text = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                OutlinedTextField(
                    value = name,
                    onValueChange = { name = it },
                    label = { Text("Child's Name") },
                    placeholder = { Text("e.g., Maya, Leo") },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(capitalization = KeyboardCapitalization.Words),
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(14.dp)
                )

                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text(
                        text = "Choose Avatar",
                        style = MaterialTheme.typography.labelLarge,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        ProfileDefaults.avatars.forEach { emoji ->
                            val isSelected = emoji == selectedAvatar
                            Box(
                                modifier = Modifier
                                    .size(40.dp)
                                    .clip(CircleShape)
                                    .background(
                                        if (isSelected) Color(selectedColor).copy(alpha = 0.22f)
                                        else MaterialTheme.colorScheme.surfaceVariant
                                    )
                                    .then(
                                        if (isSelected) Modifier.border(2.dp, Color(selectedColor), CircleShape)
                                        else Modifier
                                    )
                                    .clickable { selectedAvatar = emoji },
                                contentAlignment = Alignment.Center
                            ) {
                                Text(text = emoji, fontSize = 20.sp)
                            }
                        }
                    }
                }

                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text(
                        text = "Theme Color",
                        style = MaterialTheme.typography.labelLarge,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        ProfileDefaults.accentColors.forEach { colorHex ->
                            val isSelected = colorHex == selectedColor
                            Box(
                                modifier = Modifier
                                    .size(34.dp)
                                    .clip(CircleShape)
                                    .background(Color(colorHex))
                                    .clickable { selectedColor = colorHex },
                                contentAlignment = Alignment.Center
                            ) {
                                if (isSelected) {
                                    Icon(
                                        imageVector = Icons.Default.Check,
                                        contentDescription = "Selected color",
                                        tint = Color.White,
                                        modifier = Modifier.size(18.dp)
                                    )
                                }
                            }
                        }
                    }
                }

                OutlinedTextField(
                    value = goalText,
                    onValueChange = { input -> goalText = input.filter { it.isDigit() }.take(4) },
                    label = { Text("Monthly Star Goal ⭐") },
                    placeholder = { Text("100") },
                    supportingText = { Text("Target cumulative Stars to complete the Monthly Mission (min 10)") },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(14.dp)
                )

                OutlinedTextField(
                    value = rewardTitle,
                    onValueChange = { rewardTitle = it },
                    label = { Text("Monthly Mission Reward (Optional)") },
                    placeholder = { Text("e.g., Family Movie Night, New Book") },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(capitalization = KeyboardCapitalization.Sentences),
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(14.dp)
                )

                Text(
                    text = "Age Group (Milestones & Pacing)",
                    style = MaterialTheme.typography.labelLarge
                )
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    AgeGroup.entries.forEach { group ->
                        val isSelected = group == selectedAgeGroup
                        FilterChip(
                            selected = isSelected,
                            onClick = { selectedAgeGroup = group },
                            label = {
                                Text(
                                    text = group.shortLabel,
                                    fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal
                                )
                            },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = Color(selectedColor).copy(alpha = 0.22f)
                            )
                        )
                    }
                }
                Text(
                    text = "${selectedAgeGroup.badgeName}: adapts facts, lessons & star thresholds",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )

                Text(
                    text = "88-Milestone Explorer Realm",
                    style = MaterialTheme.typography.labelLarge
                )
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    ExplorerRealm.entries.forEach { realm ->
                        val isSelected = realm == selectedRealm
                        FilterChip(
                            selected = isSelected,
                            onClick = { selectedRealm = realm },
                            label = {
                                Text(
                                    text = "${realm.emoji} ${realm.shortTitle}",
                                    fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal
                                )
                            },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = Color(selectedColor).copy(alpha = 0.22f)
                            )
                        )
                    }
                }
                Text(
                    text = "Switch realms anytime without losing any Stars ⭐",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    if (isValid) {
                        onSave(
                            name.trim(),
                            selectedAvatar,
                            selectedColor,
                            parsedGoal,
                            rewardTitle.trim(),
                            selectedAgeGroup,
                            selectedRealm
                        )
                    }
                },
                enabled = isValid,
                shape = RoundedCornerShape(12.dp)
            ) {
                Text(if (isEditing) "Save Changes" else "Create Profile")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Cancel")
            }
        }
    )
}

@Composable
fun ConfirmDeleteDialog(
    title: String,
    message: String,
    onDismiss: () -> Unit,
    onConfirm: () -> Unit
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        shape = RoundedCornerShape(20.dp),
        title = {
            Text(text = title, style = MaterialTheme.typography.titleLarge)
        },
        text = {
            Text(
                text = message,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        },
        confirmButton = {
            Button(
                onClick = onConfirm,
                colors = ButtonDefaults.buttonColors(
                    containerColor = MaterialTheme.colorScheme.error,
                    contentColor = MaterialTheme.colorScheme.onError
                ),
                shape = RoundedCornerShape(12.dp)
            ) {
                Text("Delete", fontWeight = FontWeight.SemiBold)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Cancel")
            }
        }
    )
}
