package com.kudoz.app.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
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
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.kudoz.app.data.model.AgeGroup
import com.kudoz.app.data.model.DailyActivityPoint
import com.kudoz.app.data.model.ExplorerMilestone
import com.kudoz.app.data.model.ExplorerRealm
import com.kudoz.app.data.model.MonthlyScrapbookGroup
import com.kudoz.app.ui.theme.GoodGreen
import com.kudoz.app.ui.theme.KudozNavy
import com.kudoz.app.ui.theme.KudozPurple
import com.kudoz.app.ui.theme.UnwantedRed
import java.time.format.DateTimeFormatter
import java.util.Locale
import kotlin.math.abs
import kotlin.math.max

@Composable
fun WeeklyActivityChartCard(
    points: List<DailyActivityPoint>,
    totalYearlyUnlocked: Int,
    activeRealm: ExplorerRealm,
    onOpenScrapbook: () -> Unit,
    modifier: Modifier = Modifier
) {
    val totalWeeklyStars = points.sumOf { it.starsEarned }
    val totalWeeklyZaps = points.sumOf { abs(it.zapsLogged) }
    val maxMagnitude = max(
        10,
        points.maxOfOrNull { max(it.starsEarned, abs(it.zapsLogged)) } ?: 10
    )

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
                    Text(
                        text = "Last 7 Days Activity",
                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold)
                    )
                    Text(
                        text = "+$totalWeeklyStars ⭐ earned • -$totalWeeklyZaps ⚡ zaps",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }

                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    LegendDot(color = GoodGreen, label = "Stars")
                    LegendDot(color = UnwantedRed, label = "Zaps")
                }
            }

            // 7-day offline Canvas bar chart
            val guideColor = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f)
            Canvas(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(116.dp)
            ) {
                val count = points.size.coerceAtLeast(1)
                val slotWidth = size.width / count
                val baselineY = size.height * 0.72f
                val maxUpHeight = size.height * 0.65f
                val maxDownHeight = size.height * 0.24f

                drawLine(
                    color = guideColor,
                    start = Offset(0f, baselineY),
                    end = Offset(size.width, baselineY),
                    strokeWidth = 1.5.dp.toPx()
                )

                val barWidth = (slotWidth * 0.34f).coerceIn(8.dp.toPx(), 24.dp.toPx())
                points.forEachIndexed { idx, pt ->
                    val centerX = (idx + 0.5f) * slotWidth
                    if (pt.starsEarned > 0) {
                        val h = ((pt.starsEarned.toFloat() / maxMagnitude.toFloat()) * maxUpHeight)
                            .coerceAtLeast(5.dp.toPx())
                        drawRoundRect(
                            color = GoodGreen,
                            topLeft = Offset(centerX - barWidth / 2f, baselineY - h),
                            size = Size(barWidth, h),
                            cornerRadius = CornerRadius(6.dp.toPx(), 6.dp.toPx())
                        )
                    }
                    val zapMag = abs(pt.zapsLogged)
                    if (zapMag > 0) {
                        val h = ((zapMag.toFloat() / maxMagnitude.toFloat()) * maxDownHeight)
                            .coerceAtLeast(4.dp.toPx())
                        drawRoundRect(
                            color = UnwantedRed,
                            topLeft = Offset(centerX - barWidth / 2f, baselineY + 2.dp.toPx()),
                            size = Size(barWidth, h),
                            cornerRadius = CornerRadius(5.dp.toPx(), 5.dp.toPx())
                        )
                    }
                }
            }

            // Day labels row
            Row(modifier = Modifier.fillMaxWidth()) {
                points.forEach { pt ->
                    Text(
                        text = pt.shortDayLabel,
                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold),
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        textAlign = TextAlign.Center,
                        modifier = Modifier.weight(1f)
                    )
                }
            }

            OutlinedButton(
                onClick = onOpenScrapbook,
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(
                    text = "${activeRealm.emoji} Open Year-Round Explorer Scrapbook ($totalYearlyUnlocked / 88)",
                    style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold)
                )
            }
        }
    }
}

@Composable
private fun LegendDot(color: Color, label: String) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(4.dp)
    ) {
        Box(
            modifier = Modifier
                .size(8.dp)
                .clip(CircleShape)
                .background(color)
        )
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun ExplorerScrapbookDialog(
    childName: String,
    realm: ExplorerRealm,
    ageGroup: AgeGroup,
    groups: List<MonthlyScrapbookGroup>,
    onInspectMilestone: (ExplorerMilestone, Int) -> Unit,
    onDismiss: () -> Unit
) {
    val totalUnlocked = groups.sumOf { it.unlockedMilestones.size }
    val accent = realmAccentColor(realm)

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Surface(
            modifier = Modifier
                .safeDrawingPadding()
                .fillMaxWidth(0.95f)
                .fillMaxHeight(0.88f)
                .clip(RoundedCornerShape(24.dp)),
            color = MaterialTheme.colorScheme.surface
        ) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(16.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(
                        modifier = Modifier.weight(1f),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(text = realm.emoji, fontSize = 26.sp)
                        Spacer(modifier = Modifier.width(8.dp))
                        Column {
                            Text(
                                text = "$childName's Explorer Scrapbook",
                                style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold)
                            )
                            Text(
                                text = "${realm.title} • ${ageGroup.label} • $totalUnlocked / 88 Unlocked",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                    IconButton(onClick = onDismiss) {
                        Icon(imageVector = Icons.Default.Close, contentDescription = "Close Scrapbook")
                    }
                }

                Spacer(modifier = Modifier.height(12.dp))

                if (groups.isEmpty()) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .weight(1f),
                        contentAlignment = Alignment.Center
                    ) {
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(8.dp),
                            modifier = Modifier.padding(24.dp)
                        ) {
                            Text(text = realm.emoji, fontSize = 44.sp)
                            Text(
                                text = "Your Scrapbook is Ready!",
                                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold)
                            )
                            Text(
                                text = "As $childName unlocks milestones across the year, every earned badge stays collected here.",
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                textAlign = TextAlign.Center
                            )
                        }
                    }
                } else {
                    LazyColumn(
                        modifier = Modifier.weight(1f),
                        verticalArrangement = Arrangement.spacedBy(14.dp)
                    ) {
                        items(groups, key = { it.yearMonth.toString() }) { group ->
                            val monthLabel = group.yearMonth.format(
                                DateTimeFormatter.ofPattern("MMMM yyyy", Locale.getDefault())
                            )
                            Card(
                                shape = RoundedCornerShape(18.dp),
                                colors = CardDefaults.cardColors(
                                    containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.38f)
                                )
                            ) {
                                Column(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(14.dp),
                                    verticalArrangement = Arrangement.spacedBy(10.dp)
                                ) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Text(
                                            text = monthLabel,
                                            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold)
                                        )
                                        Surface(
                                            color = KudozPurple.copy(alpha = 0.14f),
                                            shape = RoundedCornerShape(8.dp)
                                        ) {
                                            Text(
                                                text = "${group.unlockedMilestones.size} / ${group.totalInMonth} • +${group.netScore} ⭐",
                                                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                                color = KudozPurple,
                                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                                            )
                                        }
                                    }

                                    FlowRow(
                                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                                        verticalArrangement = Arrangement.spacedBy(10.dp)
                                    ) {
                                        group.unlockedMilestones.forEach { milestone ->
                                            Surface(
                                                shape = RoundedCornerShape(14.dp),
                                                color = KudozNavy,
                                                border = BorderStroke(1.dp, accent),
                                                modifier = Modifier
                                                    .width(100.dp)
                                                    .clip(RoundedCornerShape(14.dp))
                                                    .clickable { onInspectMilestone(milestone, group.netScore) }
                                            ) {
                                                Column(
                                                    modifier = Modifier.padding(8.dp),
                                                    horizontalAlignment = Alignment.CenterHorizontally,
                                                    verticalArrangement = Arrangement.spacedBy(4.dp)
                                                ) {
                                                    ExplorerMilestoneVisual(
                                                        milestone = milestone,
                                                        isUnlocked = true,
                                                        interactive = false,
                                                        compact = true,
                                                        modifier = Modifier.size(46.dp)
                                                    )
                                                    Text(
                                                        text = milestone.name,
                                                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                                        color = Color.White,
                                                        maxLines = 1,
                                                        textAlign = TextAlign.Center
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
    }
}
