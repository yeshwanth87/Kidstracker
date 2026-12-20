package com.kudoz.app.ui.components

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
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
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.LockOpen
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Replay
import androidx.compose.material.icons.filled.Star
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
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
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.kudoz.app.data.model.ExplorerRealm
import com.kudoz.app.ui.theme.GoodGreen
import com.kudoz.app.ui.theme.GoodGreenSurface
import com.kudoz.app.ui.theme.KudozAmber
import com.kudoz.app.ui.theme.KudozNavy
import com.kudoz.app.ui.theme.KudozPurple
import com.kudoz.app.ui.theme.UnwantedRed
import kotlinx.coroutines.delay

internal data class DemoVideoScene(
    val index: Int,
    val shortTab: String,
    val title: String,
    val caption: String
)

internal object DemoVideoTimeline {
    const val SCENE_DURATION_MS = 5000
    val scenes = listOf(
        DemoVideoScene(
            index = 0,
            shortTab = "1. Realms",
            title = "Pick 1 of 6 Age-Tailored Realms",
            caption = "Create profiles for each child (ages 5–16) and switch between 6 Explorer Realms anytime without losing Stars."
        ),
        DemoVideoScene(
            index = 1,
            shortTab = "2. Routines",
            title = "Daily Routines, MCQ Ranges & Stars/Zaps",
            caption = "Organize Morning, Day & Bedtime habits with MCQ reward tiers (even 0 ⭐ check-ins), or tap Add Stars & Log Zap."
        ),
        DemoVideoScene(
            index = 2,
            shortTab = "3. Calendar",
            title = "Current-Month Calendar Picker",
            caption = "Tap Today ▾ to jump to any day this month, review green activity dots, and catch up on missed routines."
        ),
        DemoVideoScene(
            index = 3,
            shortTab = "4. Builder & PIN",
            title = "Routine / One-Time (Star or Zap) + PIN",
            caption = "Create Recurring Routines or One-Time tasks as ⭐ Star (+) or ⚡ Zap (-). Parent PIN secures every day's entries & edits."
        ),
        DemoVideoScene(
            index = 4,
            shortTab = "5. Rewards",
            title = "88 Atlas, Streaks & Family Reward Shop",
            caption = "Build daily streaks, unlock 88 Explorer milestones, and spend Wallet Stars on family treats. Zero ads, offline + Cloud Sync."
        )
    )
    val totalDurationMs: Int get() = scenes.size * SCENE_DURATION_MS

    fun sceneIndexForElapsed(elapsedMs: Int): Int =
        (elapsedMs.coerceIn(0, totalDurationMs - 1) / SCENE_DURATION_MS).coerceIn(0, scenes.lastIndex)

    fun formatTimestamp(ms: Int): String {
        val secs = (ms.coerceAtLeast(0) / 1000)
        val m = secs / 60
        val s = secs % 60
        return "%d:%02d".format(m, s)
    }
}

@Composable
fun OnboardingCarouselDialog(
    onCreateFirstProfile: () -> Unit,
    onSkip: () -> Unit
) {
    AppDemoVideoDialog(
        isFirstTime = true,
        onStartUsing = onSkip,
        onAddChild = onCreateFirstProfile,
        onDismiss = onSkip
    )
}

@Composable
fun AppDemoVideoDialog(
    isFirstTime: Boolean,
    onStartUsing: () -> Unit,
    onAddChild: (() -> Unit)? = null,
    onDismiss: () -> Unit
) {
    var elapsedMs by remember { mutableIntStateOf(0) }
    var isPlaying by remember { mutableStateOf(true) }

    val totalMs = DemoVideoTimeline.totalDurationMs
    val currentSceneIdx = DemoVideoTimeline.sceneIndexForElapsed(elapsedMs)
    val currentScene = DemoVideoTimeline.scenes[currentSceneIdx]
    val sceneLocalMs = elapsedMs % DemoVideoTimeline.SCENE_DURATION_MS

    LaunchedEffect(isPlaying) {
        while (isPlaying) {
            delay(100L)
            if (elapsedMs + 100 < totalMs) {
                elapsedMs += 100
            } else {
                elapsedMs = totalMs
                isPlaying = false
            }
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
            color = MaterialTheme.colorScheme.surface,
            tonalElevation = 8.dp
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(
                        Brush.verticalGradient(
                            listOf(KudozNavy, Color(0xFF1E293B))
                        )
                    )
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                // Video Header Bar
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Surface(
                            shape = RoundedCornerShape(8.dp),
                            color = KudozAmber.copy(alpha = 0.2f)
                        ) {
                            Text(
                                text = if (isPlaying) "🎬 DEMO VIDEO" else "⏸ PAUSED",
                                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                color = KudozAmber,
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                            )
                        }
                        Text(
                            text = if (isFirstTime) "Welcome to Kudoz" else "Kudoz Feature Tour",
                            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                            color = Color.White
                        )
                    }

                    TextButton(onClick = onDismiss) {
                        Text(
                            text = if (isFirstTime) "Skip" else "Close",
                            color = Color.White.copy(alpha = 0.8f)
                        )
                    }
                }

                // Simulated Mobile Screen Stage (Interactive Video Viewport)
                Surface(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(265.dp),
                    shape = RoundedCornerShape(18.dp),
                    color = Color(0xFF0B1120),
                    border = BorderStroke(1.dp, Color.White.copy(alpha = 0.14f))
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(14.dp)
                    ) {
                        AnimatedContent(
                            targetState = currentSceneIdx,
                            transitionSpec = { fadeIn(tween(300)) togetherWith fadeOut(tween(250)) },
                            label = "demoScene"
                        ) { scene ->
                            when (scene) {
                                0 -> DemoSceneRealms(sceneLocalMs)
                                1 -> DemoSceneRoutinesMcq(sceneLocalMs)
                                2 -> DemoSceneCalendar(sceneLocalMs)
                                3 -> DemoSceneBuilderAndPin(sceneLocalMs)
                                else -> DemoSceneRewards(sceneLocalMs)
                            }
                        }

                        // Subtle Video Captions Overlay at bottom of stage
                        Surface(
                            modifier = Modifier
                                .align(Alignment.BottomCenter)
                                .fillMaxWidth(),
                            shape = RoundedCornerShape(12.dp),
                            color = Color.Black.copy(alpha = 0.72f)
                        ) {
                            Column(
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                                verticalArrangement = Arrangement.spacedBy(2.dp)
                            ) {
                                Text(
                                    text = currentScene.title,
                                    style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                                    color = KudozAmber
                                )
                                Text(
                                    text = currentScene.caption,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = Color.White.copy(alpha = 0.92f)
                                )
                            }
                        }
                    }
                }

                // Video Player Scrubber & Controls
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    LinearProgressIndicator(
                        progress = { (elapsedMs.toFloat() / totalMs.toFloat()).coerceIn(0f, 1f) },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(6.dp)
                            .clip(RoundedCornerShape(3.dp)),
                        color = KudozAmber,
                        trackColor = Color.White.copy(alpha = 0.2f),
                        strokeCap = StrokeCap.Round
                    )

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            IconButton(
                                onClick = {
                                    if (elapsedMs >= totalMs) {
                                        elapsedMs = 0
                                        isPlaying = true
                                    } else {
                                        isPlaying = !isPlaying
                                    }
                                },
                                modifier = Modifier
                                    .size(36.dp)
                                    .clip(CircleShape)
                                    .background(Color.White.copy(alpha = 0.14f))
                            ) {
                                Icon(
                                    imageVector = if (isPlaying) Icons.Default.Pause else Icons.Default.PlayArrow,
                                    contentDescription = if (isPlaying) "Pause" else "Play",
                                    tint = Color.White
                                )
                            }
                            IconButton(
                                onClick = {
                                    elapsedMs = 0
                                    isPlaying = true
                                },
                                modifier = Modifier.size(34.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Replay,
                                    contentDescription = "Replay",
                                    tint = Color.White.copy(alpha = 0.85f),
                                    modifier = Modifier.size(18.dp)
                                )
                            }
                        }

                        Text(
                            text = "${DemoVideoTimeline.formatTimestamp(elapsedMs)} / ${DemoVideoTimeline.formatTimestamp(totalMs)}",
                            style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.SemiBold),
                            color = Color.White.copy(alpha = 0.85f)
                        )
                    }

                    // Chapter Jump Pills
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        DemoVideoTimeline.scenes.forEach { scene ->
                            val selected = scene.index == currentSceneIdx
                            Surface(
                                shape = RoundedCornerShape(10.dp),
                                color = if (selected) KudozPurple else Color.White.copy(alpha = 0.12f),
                                modifier = Modifier
                                    .clip(RoundedCornerShape(10.dp))
                                    .clickable {
                                        elapsedMs = scene.index * DemoVideoTimeline.SCENE_DURATION_MS
                                        isPlaying = true
                                    }
                            ) {
                                Text(
                                    text = scene.shortTab,
                                    style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                    color = Color.White,
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
                                )
                            }
                        }
                    }
                }

                // Bottom Action Row
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    if (isFirstTime && onAddChild != null) {
                        OutlinedButton(
                            onClick = onAddChild,
                            shape = RoundedCornerShape(14.dp),
                            border = BorderStroke(1.dp, Color.White.copy(alpha = 0.35f)),
                            modifier = Modifier.weight(1f)
                        ) {
                            Text("Add Child", color = Color.White, maxLines = 1)
                        }
                    }

                    Button(
                        onClick = onStartUsing,
                        shape = RoundedCornerShape(14.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = GoodGreen,
                            contentColor = Color.White
                        ),
                        modifier = Modifier.weight(1.3f)
                    ) {
                        Text(
                            text = if (isFirstTime) "Start Using Kudoz 🚀" else "Got It ✓",
                            fontWeight = FontWeight.Bold,
                            maxLines = 1
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun SimulatedTapDot(modifier: Modifier = Modifier) {
    val pulse = rememberInfiniteTransition(label = "tapPulse")
    val scale by pulse.animateFloat(
        initialValue = 0.9f,
        targetValue = 1.2f,
        animationSpec = infiniteRepeatable(tween(550), RepeatMode.Reverse),
        label = "tapScale"
    )
    Text(
        text = "👆",
        fontSize = 18.sp,
        modifier = modifier.scale(scale)
    )
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun DemoSceneRealms(sceneMs: Int) {
    val activeIdx = ((sceneMs / 750) % ExplorerRealm.entries.size)
    Column(
        modifier = Modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Surface(
            shape = RoundedCornerShape(12.dp),
            color = KudozPurple.copy(alpha = 0.3f),
            modifier = Modifier.fillMaxWidth()
        ) {
            Row(
                modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "🦁 Leo • Ages 8–10",
                    style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                    color = Color.White
                )
                Text(
                    text = "+48 ⭐ / 100 Goal",
                    style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                    color = KudozAmber
                )
            }
        }

        FlowRow(
            horizontalArrangement = Arrangement.spacedBy(6.dp, Alignment.CenterHorizontally),
            verticalArrangement = Arrangement.spacedBy(6.dp),
            modifier = Modifier.fillMaxWidth()
        ) {
            ExplorerRealm.entries.forEachIndexed { idx, realm ->
                val active = idx == activeIdx
                Surface(
                    shape = RoundedCornerShape(10.dp),
                    color = if (active) KudozAmber.copy(alpha = 0.25f) else Color.White.copy(alpha = 0.1f),
                    border = BorderStroke(1.dp, if (active) KudozAmber else Color.White.copy(alpha = 0.2f))
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 9.dp, vertical = 5.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Text(
                            text = "${realm.emoji} ${realm.shortTitle}",
                            style = MaterialTheme.typography.labelSmall,
                            color = Color.White
                        )
                        if (active) SimulatedTapDot()
                    }
                }
            }
        }
    }
}

@Composable
private fun DemoSceneRoutinesMcq(sceneMs: Int) {
    val selectedTier = when {
        sceneMs < 1800 -> -1
        sceneMs < 3600 -> 0
        else -> 1
    }
    Column(
        modifier = Modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Surface(
                shape = RoundedCornerShape(10.dp),
                color = GoodGreen,
                modifier = Modifier.weight(1f)
            ) {
                Row(
                    modifier = Modifier.padding(vertical = 7.dp),
                    horizontalArrangement = Arrangement.Center,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(Icons.Default.Star, contentDescription = null, tint = Color.White, modifier = Modifier.size(14.dp))
                    Spacer(Modifier.width(4.dp))
                    Text("Add Stars", style = MaterialTheme.typography.labelMedium, color = Color.White, fontWeight = FontWeight.Bold)
                }
            }
            Surface(
                shape = RoundedCornerShape(10.dp),
                color = UnwantedRed,
                modifier = Modifier.weight(1f)
            ) {
                Text(
                    text = "⚡ Log Zap",
                    style = MaterialTheme.typography.labelMedium,
                    color = Color.White,
                    fontWeight = FontWeight.Bold,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.padding(vertical = 7.dp)
                )
            }
        }

        Surface(
            shape = RoundedCornerShape(12.dp),
            color = Color.White.copy(alpha = 0.1f),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(
                modifier = Modifier.padding(10.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        text = "🌅 Wake Up Time (Morning MCQ)",
                        style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                        color = Color.White
                    )
                    AnimatedVisibility(visible = selectedTier >= 0, enter = scaleIn() + fadeIn()) {
                        Text(
                            text = if (selectedTier == 0) "+10 ⭐!" else "+5 ⭐!",
                            style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.ExtraBold),
                            color = GoodGreenSurface
                        )
                    }
                }
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    val options = listOf("7:30 AM +10⭐", "7:45 AM +5⭐", "8:00+ 0⭐")
                    options.forEachIndexed { idx, label ->
                        val picked = idx == selectedTier
                        Surface(
                            shape = RoundedCornerShape(8.dp),
                            color = if (picked) GoodGreen else Color.White.copy(alpha = 0.12f)
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 7.dp, vertical = 5.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(label, style = MaterialTheme.typography.labelSmall, color = Color.White)
                                if (picked) SimulatedTapDot(modifier = Modifier.padding(start = 2.dp))
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun DemoSceneCalendar(sceneMs: Int) {
    val selectedDay = if (sceneMs < 2400) 15 else 10
    Column(
        modifier = Modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Surface(
            shape = RoundedCornerShape(10.dp),
            color = KudozPurple.copy(alpha = 0.35f)
        ) {
            Row(
                modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Icon(Icons.Default.CalendarMonth, contentDescription = null, tint = KudozAmber, modifier = Modifier.size(16.dp))
                Text(
                    text = if (selectedDay == 15) "Today • Dec 15 ▾" else "Dec 10 Selected ▾",
                    style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                    color = Color.White
                )
            }
        }

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            listOf(9, 10, 11, 12, 13, 14, 15).forEach { day ->
                val active = day == selectedDay
                val hasDot = day in setOf(9, 10, 12, 15)
                Surface(
                    shape = RoundedCornerShape(10.dp),
                    color = if (active) KudozPurple else Color.White.copy(alpha = 0.08f),
                    modifier = Modifier.size(38.dp)
                ) {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.Center
                    ) {
                        Text(
                            text = day.toString(),
                            style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                            color = Color.White
                        )
                        if (hasDot) {
                            Box(
                                modifier = Modifier
                                    .size(5.dp)
                                    .clip(CircleShape)
                                    .background(GoodGreen)
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun DemoSceneBuilderAndPin(sceneMs: Int) {
    val isZapSelected = sceneMs >= 1600
    val pinUnlocked = sceneMs >= 3200
    Column(
        modifier = Modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(7.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Surface(
                shape = RoundedCornerShape(10.dp),
                color = KudozPurple,
                modifier = Modifier.weight(1f)
            ) {
                Text(
                    text = "🔄 Routine",
                    style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                    color = Color.White,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.padding(vertical = 6.dp)
                )
            }
            Surface(
                shape = RoundedCornerShape(10.dp),
                color = Color.White.copy(alpha = 0.1f),
                modifier = Modifier.weight(1f)
            ) {
                Text(
                    text = "1️⃣ One-Time",
                    style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                    color = Color.White.copy(alpha = 0.8f),
                    textAlign = TextAlign.Center,
                    modifier = Modifier.padding(vertical = 6.dp)
                )
            }
        }

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Surface(
                shape = RoundedCornerShape(10.dp),
                color = if (!isZapSelected) GoodGreen.copy(alpha = 0.85f) else Color.White.copy(alpha = 0.1f),
                modifier = Modifier.weight(1f)
            ) {
                Text(
                    text = "⭐ Star (+)",
                    style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                    color = Color.White,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.padding(vertical = 6.dp)
                )
            }
            Surface(
                shape = RoundedCornerShape(10.dp),
                color = if (isZapSelected) UnwantedRed.copy(alpha = 0.88f) else Color.White.copy(alpha = 0.1f),
                modifier = Modifier.weight(1f)
            ) {
                Row(
                    modifier = Modifier.padding(vertical = 6.dp),
                    horizontalArrangement = Arrangement.Center,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "⚡ Zap (-)",
                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                        color = Color.White
                    )
                    if (isZapSelected && !pinUnlocked) SimulatedTapDot(modifier = Modifier.padding(start = 3.dp))
                }
            }
        }

        Surface(
            shape = RoundedCornerShape(10.dp),
            color = if (pinUnlocked) GoodGreen.copy(alpha = 0.22f) else Color.White.copy(alpha = 0.1f),
            border = BorderStroke(1.dp, if (pinUnlocked) GoodGreen else KudozAmber.copy(alpha = 0.5f)),
            modifier = Modifier.fillMaxWidth()
        ) {
            Row(
                modifier = Modifier.padding(horizontal = 10.dp, vertical = 7.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Icon(
                        imageVector = if (pinUnlocked) Icons.Default.LockOpen else Icons.Default.Lock,
                        contentDescription = null,
                        tint = if (pinUnlocked) GoodGreen else KudozAmber,
                        modifier = Modifier.size(16.dp)
                    )
                    Text(
                        text = if (pinUnlocked) "Parent Verified • Saved" else "Parent PIN Required",
                        style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                        color = Color.White
                    )
                }
                Text(
                    text = if (pinUnlocked) "🔓" else "••••",
                    color = KudozAmber,
                    fontWeight = FontWeight.Bold
                )
            }
        }
    }
}

@Composable
private fun DemoSceneRewards(sceneMs: Int) {
    val claimed = sceneMs >= 2300
    Column(
        modifier = Modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Surface(
                shape = RoundedCornerShape(10.dp),
                color = Color(0xFFF97316).copy(alpha = 0.28f),
                modifier = Modifier.weight(1f)
            ) {
                Text(
                    text = "🔥 5d Streak",
                    style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                    color = Color.White,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.padding(vertical = 7.dp)
                )
            }
            Surface(
                shape = RoundedCornerShape(10.dp),
                color = KudozAmber.copy(alpha = 0.25f),
                modifier = Modifier.weight(1f)
            ) {
                Text(
                    text = "📚 Atlas 12/88",
                    style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                    color = Color.White,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.padding(vertical = 7.dp)
                )
            }
        }

        Surface(
            shape = RoundedCornerShape(12.dp),
            color = Color.White.copy(alpha = 0.1f),
            modifier = Modifier.fillMaxWidth()
        ) {
            Row(
                modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "🍦 Ice Cream Treat • 25 ⭐",
                    style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                    color = Color.White
                )
                Surface(
                    shape = RoundedCornerShape(8.dp),
                    color = if (claimed) GoodGreen else KudozAmber
                ) {
                    Text(
                        text = if (claimed) "Claimed ✅" else "Redeem",
                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                        color = if (claimed) Color.White else Color(0xFF1E1B4B),
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
                    )
                }
            }
        }
    }
}
