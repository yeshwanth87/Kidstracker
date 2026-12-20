package com.kudoz.app.ui.components

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.kudoz.app.data.model.AgeGroup
import com.kudoz.app.data.model.Constellation
import com.kudoz.app.data.model.ExplorerCatalog
import com.kudoz.app.data.model.ExplorerMilestone
import com.kudoz.app.data.model.ExplorerRealm
import com.kudoz.app.data.model.MilestoneOverride
import com.kudoz.app.ui.theme.KudozAmber
import com.kudoz.app.ui.theme.KudozNavy
import com.kudoz.app.ui.theme.KudozPurple
import java.time.Month
import java.time.format.TextStyle
import java.util.Locale

@Composable
fun MilestoneUnlockedDialog(
    constellation: Constellation,
    currentScore: Int,
    onDismiss: () -> Unit,
    isCelebration: Boolean = false,
    isUnlocked: Boolean = currentScore >= constellation.requiredStars
) {
    val milestone = remember(constellation) {
        ExplorerMilestone(
            id = constellation.id,
            realm = ExplorerRealm.CONSTELLATIONS,
            name = constellation.name,
            subtitle = constellation.englishTitle,
            badgeDetail = constellation.alphaStar,
            emoji = constellation.emoji,
            month = constellation.month,
            slotIndex = 0,
            requiredStars = constellation.requiredStars,
            fact = constellation.astronomyBriefing,
            lesson = constellation.lifeLesson
        )
    }
    MilestoneUnlockedDialog(
        milestone = milestone,
        ageGroup = AgeGroup.AGES_8_10,
        currentScore = currentScore,
        onDismiss = onDismiss,
        isCelebration = isCelebration,
        isUnlocked = isUnlocked,
        onEditClick = null
    )
}

@Composable
fun MilestoneUnlockedDialog(
    milestone: ExplorerMilestone,
    ageGroup: AgeGroup,
    currentScore: Int,
    onDismiss: () -> Unit,
    isCelebration: Boolean = false,
    isUnlocked: Boolean = currentScore >= milestone.requiredStars,
    onEditClick: (() -> Unit)? = null
) {
    val accent = realmAccentColor(milestone.realm)
    val scale = remember { Animatable(0.85f) }
    LaunchedEffect(Unit) {
        scale.animateTo(
            targetValue = 1.08f,
            animationSpec = infiniteRepeatable(
                animation = tween(1200, easing = LinearEasing),
                repeatMode = RepeatMode.Reverse
            )
        )
    }

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Surface(
            modifier = Modifier
                .safeDrawingPadding()
                .fillMaxWidth(0.92f)
                .clip(RoundedCornerShape(28.dp)),
            color = MaterialTheme.colorScheme.surface,
            tonalElevation = 8.dp
        ) {
            Box(modifier = Modifier.fillMaxWidth()) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .verticalScroll(rememberScrollState())
                        .background(
                            Brush.verticalGradient(
                                listOf(
                                    KudozNavy.copy(alpha = 0.95f),
                                    MaterialTheme.colorScheme.surface
                                )
                            )
                        )
                        .padding(22.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    // Header row: status pill + optional parent edit button
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Spacer(modifier = Modifier.width(if (onEditClick != null) 36.dp else 0.dp))

                        Surface(
                            color = accent.copy(alpha = 0.2f),
                            shape = RoundedCornerShape(12.dp),
                            border = BorderStroke(1.dp, accent)
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(
                                    imageVector = if (isUnlocked) Icons.Default.AutoAwesome else Icons.Default.Lock,
                                    contentDescription = null,
                                    tint = accent,
                                    modifier = Modifier.size(16.dp)
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(
                                    text = when {
                                        isCelebration -> "NEW MILESTONE UNLOCKED!"
                                        isUnlocked -> "${milestone.realm.shortTitle.uppercase()} DISCOVERED"
                                        else -> "UPCOMING (${milestone.requiredStars} ⭐)"
                                    },
                                    style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                                    color = accent
                                )
                            }
                        }

                        if (onEditClick != null) {
                            IconButton(
                                onClick = onEditClick,
                                modifier = Modifier.size(36.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Edit,
                                    contentDescription = "Customize Milestone",
                                    tint = Color.White.copy(alpha = 0.85f),
                                    modifier = Modifier.size(18.dp)
                                )
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(14.dp))

                    // Interactive Visual Canvas + Pulsing Emblem Overlay
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(168.dp)
                    ) {
                        ExplorerMilestoneVisual(
                            milestone = milestone,
                            isUnlocked = isUnlocked,
                            interactive = true,
                            compact = false,
                            modifier = Modifier.fillMaxSize()
                        )

                        Box(
                            modifier = Modifier
                                .align(Alignment.TopEnd)
                                .padding(10.dp)
                                .size(48.dp)
                                .scale(if (isUnlocked) scale.value else 1f)
                                .clip(CircleShape)
                                .background(
                                    Brush.radialGradient(
                                        listOf(accent, KudozPurple, Color.Transparent)
                                    )
                                )
                                .padding(2.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Box(
                                modifier = Modifier
                                    .fillMaxSize()
                                    .clip(CircleShape)
                                    .background(KudozNavy),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = milestone.emoji,
                                    fontSize = 22.sp
                                )
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(12.dp))

                    // Title & Subtitle
                    Text(
                        text = milestone.name,
                        style = MaterialTheme.typography.headlineMedium.copy(fontWeight = FontWeight.ExtraBold),
                        color = Color.White,
                        textAlign = TextAlign.Center
                    )
                    Text(
                        text = "${milestone.subtitle} • Month ${milestone.month} • ${ageGroup.shortLabel}",
                        style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.SemiBold),
                        color = accent,
                        textAlign = TextAlign.Center
                    )
                    Text(
                        text = "${milestone.realm.detailLabel}: ${milestone.badgeDetail} (Required: ${milestone.requiredStars} ⭐ • Current: $currentScore ⭐)",
                        style = MaterialTheme.typography.bodySmall,
                        color = Color.White.copy(alpha = 0.78f),
                        textAlign = TextAlign.Center
                    )

                    if (milestone.isCustomized) {
                        Spacer(modifier = Modifier.height(6.dp))
                        Surface(
                            color = KudozPurple.copy(alpha = 0.28f),
                            shape = RoundedCornerShape(8.dp)
                        ) {
                            Text(
                                text = "✨ Customized by Parent",
                                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold),
                                color = Color.White,
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 3.dp)
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(14.dp))

                    // Educational Fact Card
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        colors = CardDefaults.cardColors(
                            containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.75f)
                        ),
                        shape = RoundedCornerShape(16.dp)
                    ) {
                        Column(modifier = Modifier.padding(14.dp)) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Text(text = milestone.realm.emoji, fontSize = 18.sp)
                                Spacer(modifier = Modifier.width(8.dp))
                                Text(
                                    text = milestone.realm.factHeader,
                                    style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                            }
                            Spacer(modifier = Modifier.height(6.dp))
                            Text(
                                text = milestone.fact,
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(10.dp))

                    // Character / Life Lesson Card
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        colors = CardDefaults.cardColors(
                            containerColor = KudozPurple.copy(alpha = 0.15f)
                        ),
                        shape = RoundedCornerShape(16.dp),
                        border = BorderStroke(1.dp, KudozPurple.copy(alpha = 0.35f))
                    ) {
                        Column(modifier = Modifier.padding(14.dp)) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Text(text = "💡", fontSize = 18.sp)
                                Spacer(modifier = Modifier.width(8.dp))
                                Text(
                                    text = milestone.realm.lessonHeader,
                                    style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                                    color = KudozPurple
                                )
                            }
                            Spacer(modifier = Modifier.height(6.dp))
                            Text(
                                text = milestone.lesson,
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(18.dp))

                    Button(
                        onClick = onDismiss,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(50.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = accent,
                            contentColor = Color.Black
                        ),
                        shape = RoundedCornerShape(14.dp)
                    ) {
                        Text(
                            text = if (isUnlocked) "Keep Shining! ⭐" else "Got It! ${milestone.realm.emoji}",
                            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold)
                        )
                    }
                }

                if (isCelebration) {
                    ConfettiBurstOverlay(
                        triggerKey = milestone.id,
                        modifier = Modifier.matchParentSize()
                    )
                }
            }
        }
    }
}

@Composable
fun StargazerAtlasDialog(
    initialMonth: Int,
    currentScoreThisMonth: Int,
    onDismiss: () -> Unit
) {
    ExplorerAtlasDialog(
        initialMonth = initialMonth,
        currentScoreThisMonth = currentScoreThisMonth,
        activeRealm = ExplorerRealm.CONSTELLATIONS,
        ageGroup = AgeGroup.AGES_8_10,
        overrides = emptyMap(),
        onSwitchRealm = {},
        onSaveOverride = { _, _, _, _, _, _ -> },
        onResetOverride = {},
        onDismiss = onDismiss
    )
}

@Composable
fun ExplorerAtlasDialog(
    initialMonth: Int,
    currentScoreThisMonth: Int,
    activeRealm: ExplorerRealm,
    ageGroup: AgeGroup,
    overrides: Map<String, MilestoneOverride>,
    onSwitchRealm: (ExplorerRealm) -> Unit,
    onSaveOverride: (milestoneId: String, name: String, emoji: String, requiredStars: Int, fact: String, lesson: String) -> Unit,
    onResetOverride: (milestoneId: String) -> Unit,
    onRequestParentAuth: (onAuthorized: () -> Unit) -> Unit = { it() },
    onDismiss: () -> Unit
) {
    var selectedMonth by remember { mutableIntStateOf(initialMonth.coerceIn(1, 12)) }
    var inspectMilestone by remember { mutableStateOf<ExplorerMilestone?>(null) }
    var editingMilestone by remember { mutableStateOf<ExplorerMilestone?>(null) }

    val monthMilestones = remember(activeRealm, ageGroup, selectedMonth, overrides) {
        ExplorerCatalog.getMilestonesForMonth(
            realm = activeRealm,
            ageGroup = ageGroup,
            month = selectedMonth,
            overrides = overrides
        )
    }

    val accent = realmAccentColor(activeRealm)

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Surface(
            modifier = Modifier
                .safeDrawingPadding()
                .fillMaxWidth(0.96f)
                .fillMaxHeight(0.92f)
                .clip(RoundedCornerShape(24.dp)),
            color = MaterialTheme.colorScheme.surface
        ) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(16.dp)
            ) {
                // Top Header Row
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(
                        modifier = Modifier.weight(1f),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(text = activeRealm.emoji, fontSize = 26.sp)
                        Spacer(modifier = Modifier.width(8.dp))
                        Column {
                            Text(
                                text = activeRealm.atlasTitle,
                                style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold)
                            )
                            Text(
                                text = "${ageGroup.label} (${ageGroup.badgeName}) • 88 Milestones",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                    IconButton(onClick = onDismiss) {
                        Icon(
                            imageVector = Icons.Default.Close,
                            contentDescription = "Close Atlas"
                        )
                    }
                }

                Spacer(modifier = Modifier.height(10.dp))

                // Flexible Realm Switcher Bar (Parents can switch themes without losing Stars)
                LazyRow(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    contentPadding = PaddingValues(horizontal = 2.dp)
                ) {
                    items(ExplorerRealm.entries) { realm ->
                        val isSelectedRealm = realm == activeRealm
                        val chipColor = realmAccentColor(realm)
                        FilterChip(
                            selected = isSelectedRealm,
                            onClick = {
                                if (!isSelectedRealm) {
                                    onRequestParentAuth { onSwitchRealm(realm) }
                                }
                            },
                            label = {
                                Text(
                                    text = "${realm.emoji} ${realm.shortTitle}",
                                    fontWeight = if (isSelectedRealm) FontWeight.Bold else FontWeight.Medium
                                )
                            },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = chipColor.copy(alpha = 0.22f),
                                selectedLabelColor = MaterialTheme.colorScheme.onSurface
                            ),
                            border = if (isSelectedRealm) {
                                BorderStroke(1.5.dp, chipColor)
                            } else null
                        )
                    }
                }

                Spacer(modifier = Modifier.height(8.dp))

                // Month Selector Chips Carousel
                LazyRow(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    contentPadding = PaddingValues(horizontal = 2.dp)
                ) {
                    items((1..12).toList()) { monthNum ->
                        val monthName = Month.of(monthNum).getDisplayName(TextStyle.SHORT, Locale.getDefault())
                        val isSelected = monthNum == selectedMonth
                        val isCurrent = monthNum == initialMonth

                        FilterChip(
                            selected = isSelected,
                            onClick = { selectedMonth = monthNum },
                            label = {
                                Text(
                                    text = if (isCurrent) "★ $monthName" else monthName,
                                    fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal
                                )
                            },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = KudozPurple,
                                selectedLabelColor = Color.White
                            )
                        )
                    }
                }

                Spacer(modifier = Modifier.height(12.dp))

                // Monthly Expedition Banner
                val monthTitle = Month.of(selectedMonth).getDisplayName(TextStyle.FULL, Locale.getDefault())
                val unlockedInSelectedMonth = if (selectedMonth == initialMonth) {
                    monthMilestones.count { currentScoreThisMonth >= it.requiredStars }
                } else 0

                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f),
                    shape = RoundedCornerShape(14.dp)
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(12.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "$monthTitle: ${activeRealm.monthExpeditionTitle(selectedMonth)}",
                                style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold)
                            )
                            Text(
                                text = "${monthMilestones.size} ${activeRealm.shortTitle} milestones • Tap ✎ to customize",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        Spacer(modifier = Modifier.width(8.dp))
                        Surface(
                            color = accent.copy(alpha = 0.2f),
                            shape = RoundedCornerShape(10.dp)
                        ) {
                            Text(
                                text = if (selectedMonth == initialMonth) "$unlockedInSelectedMonth / ${monthMilestones.size} Unlocked" else "Upcoming Month",
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                color = accent
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(12.dp))

                // List of Milestones in Selected Month
                LazyColumn(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    items(monthMilestones, key = { it.id }) { milestone ->
                        val isUnlocked = selectedMonth == initialMonth && currentScoreThisMonth >= milestone.requiredStars

                        Card(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable { inspectMilestone = milestone },
                            shape = RoundedCornerShape(16.dp),
                            colors = CardDefaults.cardColors(
                                containerColor = if (isUnlocked) {
                                    MaterialTheme.colorScheme.surface
                                } else {
                                    MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.35f)
                                }
                            ),
                            border = BorderStroke(
                                width = if (isUnlocked) 1.5.dp else 1.dp,
                                color = if (isUnlocked) accent else MaterialTheme.colorScheme.outlineVariant
                            ),
                            elevation = CardDefaults.cardElevation(if (isUnlocked) 3.dp else 0.dp)
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(12.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                if (isUnlocked) {
                                    ExplorerMilestoneVisual(
                                        milestone = milestone,
                                        isUnlocked = true,
                                        interactive = false,
                                        compact = true,
                                        modifier = Modifier.size(54.dp)
                                    )
                                } else {
                                    Box(
                                        modifier = Modifier
                                            .size(54.dp)
                                            .clip(RoundedCornerShape(12.dp))
                                            .background(MaterialTheme.colorScheme.surfaceVariant),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Icon(
                                            imageVector = Icons.Default.Lock,
                                            contentDescription = null,
                                            tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                            modifier = Modifier.size(20.dp)
                                        )
                                    }
                                }

                                Spacer(modifier = Modifier.width(12.dp))

                                Column(modifier = Modifier.weight(1f)) {
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        Text(
                                            text = "${milestone.emoji} ${milestone.name}",
                                            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                                            color = if (isUnlocked) MaterialTheme.colorScheme.onSurface else MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    }
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        Text(
                                            text = "${milestone.subtitle} • ${milestone.badgeDetail}",
                                            style = MaterialTheme.typography.bodySmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                        if (milestone.isCustomized) {
                                            Spacer(modifier = Modifier.width(6.dp))
                                            Text(
                                                text = "✨ Edited",
                                                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                                color = KudozPurple
                                            )
                                        }
                                    }
                                    Spacer(modifier = Modifier.height(4.dp))
                                    Text(
                                        text = if (isUnlocked) {
                                            "✅ Unlocked at ${milestone.requiredStars} ⭐ • Tap to read"
                                        } else {
                                            "🔒 Requires ${milestone.requiredStars} ⭐ in $monthTitle"
                                        },
                                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold),
                                        color = if (isUnlocked) accent else MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }

                                IconButton(
                                    onClick = {
                                        onRequestParentAuth { editingMilestone = milestone }
                                    }
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.Edit,
                                        contentDescription = "Edit Milestone",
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

    inspectMilestone?.let { milestone ->
        val freshMilestone = monthMilestones.find { it.id == milestone.id } ?: milestone
        val isInspectedUnlocked = selectedMonth == initialMonth && currentScoreThisMonth >= freshMilestone.requiredStars
        MilestoneUnlockedDialog(
            milestone = freshMilestone,
            ageGroup = ageGroup,
            currentScore = if (selectedMonth == initialMonth) currentScoreThisMonth else 0,
            isCelebration = false,
            isUnlocked = isInspectedUnlocked,
            onEditClick = {
                onRequestParentAuth { editingMilestone = freshMilestone }
            },
            onDismiss = { inspectMilestone = null }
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
fun EditMilestoneDialog(
    milestone: ExplorerMilestone,
    onDismiss: () -> Unit,
    onSave: (name: String, emoji: String, requiredStars: Int, fact: String, lesson: String) -> Unit,
    onResetToDefault: (() -> Unit)? = null
) {
    var name by remember(milestone.id) { mutableStateOf(milestone.name) }
    var emoji by remember(milestone.id) { mutableStateOf(milestone.emoji) }
    var starsText by remember(milestone.id) { mutableStateOf(milestone.requiredStars.toString()) }
    var fact by remember(milestone.id) { mutableStateOf(milestone.fact) }
    var lesson by remember(milestone.id) { mutableStateOf(milestone.lesson) }

    val parsedStars = starsText.toIntOrNull()
    val isValid = name.trim().isNotEmpty() &&
        emoji.trim().isNotEmpty() &&
        parsedStars != null && parsedStars in 1..100_000

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Column {
                Text(
                    text = "Customize Milestone",
                    style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold)
                )
                Text(
                    text = "${milestone.realm.emoji} ${milestone.realm.shortTitle} • Default: ${milestone.defaultName} (${milestone.defaultRequiredStars} ⭐)",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        },
        text = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    OutlinedTextField(
                        value = emoji,
                        onValueChange = { if (it.length <= 16) emoji = it },
                        label = { Text("Emoji") },
                        singleLine = true,
                        modifier = Modifier.width(88.dp)
                    )
                    OutlinedTextField(
                        value = starsText,
                        onValueChange = { text ->
                            if (text.all { it.isDigit() } && text.length <= 6) {
                                starsText = text
                            }
                        },
                        label = { Text("Stars Needed") },
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        modifier = Modifier.weight(1f)
                    )
                }

                OutlinedTextField(
                    value = name,
                    onValueChange = { if (it.length <= 80) name = it },
                    label = { Text("Milestone Title") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )

                OutlinedTextField(
                    value = fact,
                    onValueChange = { if (it.length <= 500) fact = it },
                    label = { Text(milestone.realm.factHeader) },
                    minLines = 2,
                    maxLines = 4,
                    modifier = Modifier.fillMaxWidth()
                )

                OutlinedTextField(
                    value = lesson,
                    onValueChange = { if (it.length <= 500) lesson = it },
                    label = { Text(milestone.realm.lessonHeader) },
                    minLines = 2,
                    maxLines = 4,
                    modifier = Modifier.fillMaxWidth()
                )

                if (onResetToDefault != null) {
                    OutlinedButton(
                        onClick = onResetToDefault,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Icon(
                            imageVector = Icons.Default.Refresh,
                            contentDescription = null,
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("Reset to Default")
                    }
                }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    if (isValid) {
                        val stars = parsedStars ?: return@Button
                        onSave(
                            name.trim().take(80),
                            emoji.trim().take(16),
                            stars.coerceIn(1, 100_000),
                            fact.trim().take(500),
                            lesson.trim().take(500)
                        )
                    }
                },
                enabled = isValid
            ) {
                Text("Save")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Cancel")
            }
        }
    )
}
