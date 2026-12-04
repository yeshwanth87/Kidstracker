package com.kudoz.app.ui.components

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.kudoz.app.data.model.ConstellationCatalog
import com.kudoz.app.data.model.ExplorerMilestone
import com.kudoz.app.data.model.ExplorerRealm
import com.kudoz.app.ui.theme.KudozAmber
import com.kudoz.app.ui.theme.KudozNavy
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin
import kotlin.random.Random

fun realmAccentColor(realm: ExplorerRealm): Color = when (realm) {
    ExplorerRealm.CONSTELLATIONS -> KudozAmber
    ExplorerRealm.ANIMAL_KINGDOM -> Color(0xFF34D399)
    ExplorerRealm.DINOSAURS -> Color(0xFFF97316)
    ExplorerRealm.OCEAN_EXPLORERS -> Color(0xFF38BDF8)
    ExplorerRealm.ROCKETS_STEM -> Color(0xFFA78BFA)
    ExplorerRealm.WORLD_WONDERS -> Color(0xFFFBBF24)
}

fun realmGradientColors(realm: ExplorerRealm, isUnlocked: Boolean): List<Color> {
    if (!isUnlocked) {
        return listOf(Color(0xFF1E293B), Color(0xFF0F172A))
    }
    return when (realm) {
        ExplorerRealm.CONSTELLATIONS -> listOf(Color(0xFF1E1B4B), KudozNavy, Color(0xFF060B19))
        ExplorerRealm.ANIMAL_KINGDOM -> listOf(Color(0xFF064E3B), Color(0xFF022C22), Color(0xFF071A14))
        ExplorerRealm.DINOSAURS -> listOf(Color(0xFF7C2D12), Color(0xFF431407), Color(0xFF1C0F0A))
        ExplorerRealm.OCEAN_EXPLORERS -> listOf(Color(0xFF0C4A6E), Color(0xFF082F49), Color(0xFF041725))
        ExplorerRealm.ROCKETS_STEM -> listOf(Color(0xFF312E81), Color(0xFF1E1B4B), Color(0xFF090D24))
        ExplorerRealm.WORLD_WONDERS -> listOf(Color(0xFF78350F), Color(0xFF451A03), Color(0xFF1F1206))
    }
}

@Composable
fun ExplorerMilestoneVisual(
    milestone: ExplorerMilestone,
    isUnlocked: Boolean,
    interactive: Boolean,
    compact: Boolean,
    modifier: Modifier = Modifier
) {
    if (milestone.realm == ExplorerRealm.CONSTELLATIONS) {
        val matchedConstellation = remember(milestone.id) {
            ConstellationCatalog.all88.find { it.id == milestone.id }
        }
        if (matchedConstellation != null) {
            ConstellationStarMapCanvas(
                constellation = matchedConstellation,
                isUnlocked = isUnlocked,
                interactive = interactive,
                compact = compact,
                modifier = modifier
            )
            return
        }
    }

    ExplorerBiomeCanvas(
        milestone = milestone,
        isUnlocked = isUnlocked,
        interactive = interactive,
        compact = compact,
        modifier = modifier
    )
}

@Composable
fun ExplorerBiomeCanvas(
    milestone: ExplorerMilestone,
    isUnlocked: Boolean,
    interactive: Boolean,
    compact: Boolean,
    modifier: Modifier = Modifier
) {
    val haptic = LocalHapticFeedback.current
    val accent = realmAccentColor(milestone.realm)
    val bgColors = realmGradientColors(milestone.realm, isUnlocked)

    var tapCount by remember(milestone.id) { mutableIntStateOf(0) }
    val pulseScale = remember(milestone.id) { Animatable(1f) }

    LaunchedEffect(tapCount) {
        if (tapCount > 0) {
            pulseScale.snapTo(1.16f)
            pulseScale.animateTo(
                targetValue = 1f,
                animationSpec = tween(durationMillis = 360, easing = FastOutSlowInEasing)
            )
        }
    }

    val infiniteTransition = rememberInfiniteTransition(label = "biomeGlow")
    val shimmer by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 2800, easing = LinearEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "biomeShimmer"
    )

    val particles = remember(milestone.id) {
        val rnd = Random(milestone.id.hashCode() + milestone.realm.ordinal * 37)
        List(if (compact) 10 else 28) {
            Triple(rnd.nextFloat(), rnd.nextFloat(), 1.5f + rnd.nextFloat() * 3.5f)
        }
    }

    Box(
        modifier = modifier
            .clip(RoundedCornerShape(if (compact) 12.dp else 18.dp))
            .background(Brush.radialGradient(colors = bgColors))
            .then(
                if (interactive && !compact) {
                    Modifier.pointerInput(milestone.id) {
                        detectTapGestures {
                            tapCount += 1
                            haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                        }
                    }
                } else Modifier
            ),
        contentAlignment = Alignment.Center
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val w = size.width
            val h = size.height
            val cx = w / 2f
            val cy = h / 2f

            // Ambient biome particles
            particles.forEachIndexed { idx, (px, py, radius) ->
                val drift = sin((shimmer * 2f * PI) + idx).toFloat() * (if (compact) 2f else 6f)
                val x = (px * w).coerceIn(0f, w)
                val y = ((py * h) + drift).coerceIn(0f, h)
                val alpha = if (isUnlocked) (0.20f + 0.35f * ((idx % 3) / 2f + shimmer * 0.3f)).coerceIn(0.1f, 0.65f) else 0.14f

                if (milestone.realm == ExplorerRealm.OCEAN_EXPLORERS && idx % 2 == 0) {
                    drawCircle(
                        color = accent.copy(alpha = alpha),
                        radius = radius * (if (compact) 0.7f else 1.25f),
                        center = Offset(x, y),
                        style = Stroke(width = if (compact) 1.dp.toPx() else 1.4.dp.toPx())
                    )
                } else {
                    drawCircle(
                        color = (if (idx % 3 == 0) accent else Color.White).copy(alpha = alpha),
                        radius = radius * (if (compact) 0.55f else 1f),
                        center = Offset(x, y)
                    )
                }
            }

            // Orbiting crest ring
            val ringRadius = minOf(w, h) * (if (compact) 0.38f else 0.32f)
            drawCircle(
                color = if (isUnlocked) accent.copy(alpha = 0.28f + 0.18f * shimmer) else Color.White.copy(alpha = 0.12f),
                radius = ringRadius,
                center = Offset(cx, cy),
                style = Stroke(width = if (compact) 1.5.dp.toPx() else 2.2.dp.toPx())
            )

            if (!compact && isUnlocked) {
                val outerRadius = ringRadius * (1.28f + 0.06f * shimmer)
                drawCircle(
                    color = accent.copy(alpha = 0.16f),
                    radius = outerRadius,
                    center = Offset(cx, cy),
                    style = Stroke(width = 1.2.dp.toPx())
                )
                // Compass/orbit ticks
                for (k in 0 until 8) {
                    val angle = (k * 45.0 + shimmer * 15.0) * PI / 180.0
                    val dotX = cx + (outerRadius * cos(angle)).toFloat()
                    val dotY = cy + (outerRadius * sin(angle)).toFloat()
                    drawCircle(
                        color = accent.copy(alpha = 0.65f),
                        radius = 2.2.dp.toPx(),
                        center = Offset(dotX, dotY)
                    )
                }
            }
        }

        // Center Biome Crest Emoji
        Box(
            modifier = Modifier
                .size(if (compact) 34.dp else 74.dp)
                .scale(pulseScale.value)
                .clip(CircleShape)
                .background(
                    if (isUnlocked) accent.copy(alpha = 0.22f) else Color.White.copy(alpha = 0.08f)
                ),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = milestone.emoji,
                fontSize = if (compact) 20.sp else 38.sp,
                modifier = Modifier.alpha(if (isUnlocked) 1f else 0.55f)
            )
        }

        if (!compact && interactive) {
            Surface(
                color = Color.Black.copy(alpha = 0.45f),
                shape = RoundedCornerShape(8.dp),
                modifier = Modifier
                    .align(Alignment.BottomStart)
                    .padding(8.dp)
            ) {
                Text(
                    text = "${milestone.realm.detailLabel}: ${milestone.badgeDetail}",
                    color = if (isUnlocked) accent else Color.White.copy(alpha = 0.85f),
                    fontSize = 11.sp,
                    fontWeight = FontWeight.SemiBold,
                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                )
            }
        }
    }
}
