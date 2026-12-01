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
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.kudoz.app.data.model.Constellation
import com.kudoz.app.ui.theme.KudozAmber
import com.kudoz.app.ui.theme.KudozBlue
import com.kudoz.app.ui.theme.KudozNavy
import com.kudoz.app.ui.theme.KudozPurple
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.hypot
import kotlin.math.sin
import kotlin.random.Random

data class StarPoint(
    val x: Float, // normalized 0.1f..0.9f
    val y: Float, // normalized 0.1f..0.9f
    val isAlpha: Boolean = false,
    val sizeScale: Float = 1f
)

data class ConstellationPattern(
    val stars: List<StarPoint>,
    val edges: List<Pair<Int, Int>>
)

object ConstellationPatternCatalog {

    private fun s(x: Float, y: Float, alpha: Boolean = false, size: Float = 1f) =
        StarPoint(x, y, alpha, size)

    private val curated: Map<String, ConstellationPattern> = mapOf(
        "orion" to ConstellationPattern(
            stars = listOf(
                s(0.32f, 0.18f, alpha = true, size = 1.4f), // 0 Betelgeuse
                s(0.68f, 0.22f, size = 1.1f),               // 1 Bellatrix
                s(0.42f, 0.49f, size = 1.15f),              // 2 Alnitak
                s(0.50f, 0.47f, size = 1.15f),              // 3 Alnilam
                s(0.58f, 0.45f, size = 1.15f),              // 4 Mintaka
                s(0.30f, 0.80f, size = 1.1f),               // 5 Saiph
                s(0.70f, 0.82f, size = 1.35f),              // 6 Rigel
                s(0.50f, 0.12f, size = 0.85f)               // 7 Meissa (head)
            ),
            edges = listOf(0 to 7, 7 to 1, 0 to 1, 0 to 2, 1 to 4, 2 to 3, 3 to 4, 2 to 5, 4 to 6, 5 to 6)
        ),
        "canis_major" to ConstellationPattern(
            stars = listOf(
                s(0.45f, 0.24f, alpha = true, size = 1.5f), // 0 Sirius
                s(0.28f, 0.36f, size = 1.0f),               // 1 Mirzam
                s(0.48f, 0.46f, size = 1.0f),               // 2 Muliphein
                s(0.60f, 0.60f, size = 1.15f),              // 3 Wezen
                s(0.56f, 0.78f, size = 1.2f),               // 4 Adhara
                s(0.76f, 0.72f, size = 1.05f),              // 5 Aludra
                s(0.34f, 0.64f, size = 0.9f)                // 6 Furud
            ),
            edges = listOf(0 to 1, 0 to 2, 2 to 3, 3 to 4, 3 to 5, 4 to 6, 1 to 6)
        ),
        "taurus" to ConstellationPattern(
            stars = listOf(
                s(0.54f, 0.56f, alpha = true, size = 1.4f), // 0 Aldebaran
                s(0.45f, 0.52f, size = 0.95f),
                s(0.39f, 0.45f, size = 0.95f),
                s(0.47f, 0.42f, size = 0.95f),
                s(0.20f, 0.24f, size = 1.2f),               // 4 Elnath (horn tip)
                s(0.24f, 0.44f, size = 1.1f),               // 5 Zeta (lower horn)
                s(0.76f, 0.72f, size = 1.0f),               // 6 shoulder
                s(0.78f, 0.30f, size = 1.1f)                // 7 Pleiades cluster
            ),
            edges = listOf(0 to 1, 1 to 2, 2 to 3, 3 to 0, 2 to 5, 3 to 4, 0 to 6, 6 to 7)
        ),
        "gemini" to ConstellationPattern(
            stars = listOf(
                s(0.34f, 0.16f, alpha = true, size = 1.35f), // 0 Pollux
                s(0.58f, 0.14f, size = 1.25f),               // 1 Castor
                s(0.36f, 0.38f, size = 1.0f),
                s(0.56f, 0.36f, size = 1.0f),
                s(0.30f, 0.64f, size = 1.0f),
                s(0.52f, 0.62f, size = 1.0f),
                s(0.24f, 0.84f, size = 1.1f),
                s(0.64f, 0.82f, size = 1.1f)
            ),
            edges = listOf(0 to 1, 0 to 2, 1 to 3, 2 to 3, 2 to 4, 3 to 5, 4 to 6, 5 to 7)
        ),
        "leo" to ConstellationPattern(
            stars = listOf(
                s(0.26f, 0.70f, alpha = true, size = 1.4f), // 0 Regulus
                s(0.24f, 0.52f, size = 1.0f),
                s(0.30f, 0.34f, size = 1.1f),               // 2 Algieba
                s(0.42f, 0.22f, size = 1.0f),
                s(0.54f, 0.24f, size = 0.95f),
                s(0.66f, 0.46f, size = 1.1f),               // 5 Zosma
                s(0.84f, 0.62f, size = 1.3f),               // 6 Denebola
                s(0.64f, 0.66f, size = 1.0f)                // 7 Chertan
            ),
            edges = listOf(0 to 1, 1 to 2, 2 to 3, 3 to 4, 0 to 7, 7 to 5, 5 to 2, 5 to 6, 7 to 6)
        ),
        "ursa_major" to ConstellationPattern(
            stars = listOf(
                s(0.22f, 0.34f, alpha = true, size = 1.35f), // 0 Dubhe
                s(0.22f, 0.54f, size = 1.2f),                // 1 Merak
                s(0.44f, 0.58f, size = 1.1f),                // 2 Phecda
                s(0.48f, 0.38f, size = 1.1f),                // 3 Megrez
                s(0.62f, 0.32f, size = 1.2f),                // 4 Alioth
                s(0.75f, 0.28f, size = 1.2f),                // 5 Mizar
                s(0.88f, 0.38f, size = 1.2f)                 // 6 Alkaid
            ),
            edges = listOf(0 to 1, 1 to 2, 2 to 3, 3 to 0, 3 to 4, 4 to 5, 5 to 6)
        ),
        "ursa_minor" to ConstellationPattern(
            stars = listOf(
                s(0.82f, 0.20f, alpha = true, size = 1.45f), // 0 Polaris
                s(0.68f, 0.28f, size = 0.95f),
                s(0.56f, 0.40f, size = 0.95f),
                s(0.46f, 0.54f, size = 1.0f),
                s(0.26f, 0.56f, size = 1.0f),
                s(0.22f, 0.76f, size = 1.15f),               // 5 Kochab
                s(0.42f, 0.76f, size = 1.1f)                 // 6 Pherkad
            ),
            edges = listOf(0 to 1, 1 to 2, 2 to 3, 3 to 4, 4 to 5, 5 to 6, 6 to 3)
        ),
        "cassiopeia" to ConstellationPattern(
            stars = listOf(
                s(0.18f, 0.46f, alpha = true, size = 1.35f), // 0 Schedar
                s(0.32f, 0.68f, size = 1.2f),
                s(0.50f, 0.44f, size = 1.2f),
                s(0.68f, 0.64f, size = 1.2f),
                s(0.84f, 0.32f, size = 1.15f)
            ),
            edges = listOf(0 to 1, 1 to 2, 2 to 3, 3 to 4)
        ),
        "cygnus" to ConstellationPattern(
            stars = listOf(
                s(0.50f, 0.18f, alpha = true, size = 1.45f), // 0 Deneb
                s(0.50f, 0.44f, size = 1.2f),                // 1 Sadr
                s(0.50f, 0.82f, size = 1.15f),               // 2 Albireo
                s(0.18f, 0.50f, size = 1.1f),                // 3 Gienah wing
                s(0.82f, 0.38f, size = 1.1f)                 // 4 Delta Cygni wing
            ),
            edges = listOf(0 to 1, 1 to 2, 3 to 1, 1 to 4)
        ),
        "lyra" to ConstellationPattern(
            stars = listOf(
                s(0.34f, 0.24f, alpha = true, size = 1.5f), // 0 Vega
                s(0.44f, 0.42f, size = 1.0f),
                s(0.58f, 0.42f, size = 1.0f),
                s(0.48f, 0.74f, size = 1.1f),
                s(0.64f, 0.74f, size = 1.1f)
            ),
            edges = listOf(0 to 1, 1 to 2, 1 to 3, 2 to 4, 3 to 4)
        ),
        "aquila" to ConstellationPattern(
            stars = listOf(
                s(0.50f, 0.34f, alpha = true, size = 1.45f), // 0 Altair
                s(0.44f, 0.22f, size = 1.05f),
                s(0.58f, 0.46f, size = 1.05f),
                s(0.24f, 0.56f, size = 1.0f),
                s(0.76f, 0.26f, size = 1.0f),
                s(0.48f, 0.80f, size = 1.05f)
            ),
            edges = listOf(1 to 0, 0 to 2, 3 to 0, 0 to 4, 0 to 5)
        ),
        "scorpius" to ConstellationPattern(
            stars = listOf(
                s(0.36f, 0.38f, alpha = true, size = 1.45f), // 0 Antares
                s(0.22f, 0.22f, size = 1.1f),
                s(0.18f, 0.34f, size = 1.05f),
                s(0.24f, 0.48f, size = 1.0f),
                s(0.46f, 0.56f, size = 1.0f),
                s(0.52f, 0.72f, size = 1.0f),
                s(0.68f, 0.80f, size = 1.05f),
                s(0.80f, 0.68f, size = 1.25f)                // 7 Shaula stinger
            ),
            edges = listOf(1 to 0, 2 to 0, 3 to 0, 0 to 4, 4 to 5, 5 to 6, 6 to 7)
        ),
        "pegasus" to ConstellationPattern(
            stars = listOf(
                s(0.32f, 0.32f, alpha = true, size = 1.35f), // 0 Markab
                s(0.32f, 0.66f, size = 1.2f),                // 1 Scheat
                s(0.68f, 0.66f, size = 1.2f),                // 2 Algenib
                s(0.68f, 0.32f, size = 1.2f),                // 3 Alpheratz
                s(0.16f, 0.22f, size = 1.1f),                // 4 Enif
                s(0.20f, 0.78f, size = 1.0f)
            ),
            edges = listOf(0 to 1, 1 to 2, 2 to 3, 3 to 0, 0 to 4, 1 to 5)
        ),
        "phoenix" to ConstellationPattern(
            stars = listOf(
                s(0.48f, 0.22f, alpha = true, size = 1.4f), // 0 Ankaa
                s(0.34f, 0.44f, size = 1.1f),
                s(0.62f, 0.44f, size = 1.1f),
                s(0.50f, 0.56f, size = 1.1f),
                s(0.20f, 0.34f, size = 1.0f),
                s(0.80f, 0.34f, size = 1.0f),
                s(0.42f, 0.80f, size = 1.0f),
                s(0.58f, 0.80f, size = 1.0f)
            ),
            edges = listOf(0 to 1, 0 to 2, 1 to 3, 2 to 3, 1 to 4, 2 to 5, 3 to 6, 3 to 7)
        ),
        "pisces" to ConstellationPattern(
            stars = listOf(
                s(0.50f, 0.78f, alpha = true, size = 1.35f), // 0 Alrescha knot
                s(0.34f, 0.58f, size = 1.0f),
                s(0.24f, 0.42f, size = 1.05f),
                s(0.18f, 0.34f, size = 1.0f),
                s(0.28f, 0.30f, size = 1.0f),
                s(0.66f, 0.56f, size = 1.0f),
                s(0.76f, 0.34f, size = 1.05f),
                s(0.82f, 0.22f, size = 1.0f)
            ),
            edges = listOf(0 to 1, 1 to 2, 2 to 3, 3 to 4, 4 to 2, 0 to 5, 5 to 6, 6 to 7)
        ),
        "crux" to ConstellationPattern(
            stars = listOf(
                s(0.50f, 0.82f, alpha = true, size = 1.45f), // 0 Acrux
                s(0.50f, 0.18f, size = 1.3f),                // 1 Gacrux
                s(0.24f, 0.42f, size = 1.2f),                // 2 Mimosa
                s(0.76f, 0.44f, size = 1.15f),               // 3 Imai
                s(0.64f, 0.56f, size = 0.85f)                // 4 Epsilon
            ),
            edges = listOf(0 to 1, 2 to 3)
        ),
        "aries" to ConstellationPattern(
            stars = listOf(
                s(0.32f, 0.36f, alpha = true, size = 1.4f), // 0 Hamal
                s(0.54f, 0.42f, size = 1.2f),               // 1 Sheratan
                s(0.68f, 0.52f, size = 1.05f),              // 2 Mesarthim
                s(0.78f, 0.66f, size = 0.9f)
            ),
            edges = listOf(0 to 1, 1 to 2, 2 to 3)
        ),
        "draco" to ConstellationPattern(
            stars = listOf(
                s(0.72f, 0.24f, alpha = true, size = 1.3f), // 0 Thuban / head region
                s(0.84f, 0.32f, size = 1.15f),
                s(0.80f, 0.44f, size = 1.15f),
                s(0.68f, 0.40f, size = 1.1f),
                s(0.54f, 0.52f, size = 1.05f),
                s(0.38f, 0.42f, size = 1.1f),
                s(0.24f, 0.56f, size = 1.15f),
                s(0.18f, 0.74f, size = 1.0f)
            ),
            edges = listOf(0 to 1, 1 to 2, 2 to 3, 3 to 0, 3 to 4, 4 to 5, 5 to 6, 6 to 7)
        )
    )

    fun patternFor(constellation: Constellation): ConstellationPattern {
        curated[constellation.id]?.let { return it }
        return generateDeterministicPattern(constellation.id)
    }

    private fun generateDeterministicPattern(id: String): ConstellationPattern {
        val rng = Random(id.hashCode() * 31 + 17)
        val count = 5 + (rng.nextInt(4)) // 5 to 8 stars
        val stars = mutableListOf<StarPoint>()

        // Place Alpha Star prominently near upper/center region
        val alphaAngle = rng.nextFloat() * 2f * PI.toFloat()
        val alphaR = 0.14f + rng.nextFloat() * 0.12f
        stars.add(
            StarPoint(
                x = (0.5f + cos(alphaAngle) * alphaR).coerceIn(0.22f, 0.78f),
                y = (0.44f + sin(alphaAngle) * alphaR).coerceIn(0.22f, 0.74f),
                isAlpha = true,
                sizeScale = 1.4f
            )
        )

        // Spread remaining stars around the sky frame with minimum separation
        var attempts = 0
        while (stars.size < count && attempts < 80) {
            attempts++
            val cx = 0.16f + rng.nextFloat() * 0.68f
            val cy = 0.16f + rng.nextFloat() * 0.68f
            val tooClose = stars.any { hypot((it.x - cx).toDouble(), (it.y - cy).toDouble()) < 0.19 }
            if (!tooClose) {
                stars.add(
                    StarPoint(
                        x = cx,
                        y = cy,
                        isAlpha = false,
                        sizeScale = 0.85f + rng.nextFloat() * 0.35f
                    )
                )
            }
        }

        // Build clean minimum spanning tree + 1 optional cross-edge for natural stick figure
        val connected = mutableSetOf(0)
        val remaining = (1 until stars.size).toMutableSet()
        val edges = mutableListOf<Pair<Int, Int>>()

        while (remaining.isNotEmpty()) {
            var bestFrom = 0
            var bestTo = remaining.first()
            var bestDist = Double.MAX_VALUE
            for (u in connected) {
                for (v in remaining) {
                    val d = hypot((stars[u].x - stars[v].x).toDouble(), (stars[u].y - stars[v].y).toDouble())
                    if (d < bestDist) {
                        bestDist = d
                        bestFrom = u
                        bestTo = v
                    }
                }
            }
            edges.add(bestFrom to bestTo)
            connected.add(bestTo)
            remaining.remove(bestTo)
        }

        // Optionally close a triangle/loop for multi-star shapes
        if (stars.size >= 4 && rng.nextBoolean()) {
            val a = 0
            val b = stars.size - 1
            if (edges.none { (it.first == a && it.second == b) || (it.first == b && it.second == a) }) {
                edges.add(a to b)
            }
        }

        return ConstellationPattern(stars = stars, edges = edges)
    }
}

@Composable
fun ConstellationStarMapCanvas(
    constellation: Constellation,
    isUnlocked: Boolean = true,
    interactive: Boolean = true,
    compact: Boolean = false,
    modifier: Modifier = Modifier
) {
    val pattern = remember(constellation.id) { ConstellationPatternCatalog.patternFor(constellation) }
    val haptic = LocalHapticFeedback.current
    var selectedStarIndex by remember(constellation.id) { mutableIntStateOf(0) }

    val drawProgress = remember(constellation.id) { Animatable(if (compact) 1f else 0f) }
    LaunchedEffect(constellation.id) {
        if (!compact) {
            drawProgress.snapTo(0f)
            drawProgress.animateTo(
                targetValue = 1f,
                animationSpec = tween(durationMillis = 1100, easing = FastOutSlowInEasing)
            )
        }
    }

    val infiniteTransition = rememberInfiniteTransition(label = "starTwinkle")
    val twinkle by infiniteTransition.animateFloat(
        initialValue = 0.65f,
        targetValue = 1.0f,
        animationSpec = infiniteRepeatable(
            animation = tween(1600, easing = LinearEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "twinkleAlpha"
    )

    val bgStars = remember(constellation.id) {
        val r = Random(constellation.id.hashCode() + 99)
        List(if (compact) 12 else 36) {
            Triple(r.nextFloat(), r.nextFloat(), 0.8f + r.nextFloat() * 1.4f)
        }
    }

    Box(
        modifier = modifier
            .clip(RoundedCornerShape(if (compact) 12.dp else 18.dp))
            .background(
                Brush.radialGradient(
                    colors = if (isUnlocked) {
                        listOf(Color(0xFF1E1B4B), KudozNavy, Color(0xFF060B19))
                    } else {
                        listOf(Color(0xFF1E293B), Color(0xFF0F172A))
                    }
                )
            )
    ) {
        Canvas(
            modifier = Modifier
                .fillMaxSize()
                .then(
                    if (interactive && !compact) {
                        Modifier.pointerInput(constellation.id) {
                            detectTapGestures { tapOffset ->
                                val w = size.width.toFloat()
                                val h = size.height.toFloat()
                                var closestIdx = -1
                                var closestDist = Float.MAX_VALUE
                                pattern.stars.forEachIndexed { idx, star ->
                                    val sx = star.x * w
                                    val sy = star.y * h
                                    val dist = hypot(sx - tapOffset.x, sy - tapOffset.y)
                                    if (dist < closestDist && dist <= 56f) {
                                        closestDist = dist
                                        closestIdx = idx
                                    }
                                }
                                if (closestIdx >= 0) {
                                    selectedStarIndex = closestIdx
                                    haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                }
                            }
                        }
                    } else Modifier
                )
        ) {
            val w = size.width
            val h = size.height

            // Background deep-sky dust stars
            bgStars.forEachIndexed { index, (bx, by, radius) ->
                val phaseAlpha = if (index % 2 == 0) twinkle * 0.45f else (1.35f - twinkle) * 0.35f
                drawCircle(
                    color = Color.White.copy(alpha = phaseAlpha.coerceIn(0.1f, 0.6f)),
                    radius = radius * (if (compact) 0.7f else 1f),
                    center = Offset(bx * w, by * h)
                )
            }

            // Constellation connecting lines
            val totalEdges = pattern.edges.size.coerceAtLeast(1)
            val progressEdges = drawProgress.value * totalEdges
            val lineColor = if (isUnlocked) {
                KudozBlue.copy(alpha = 0.78f)
            } else {
                Color.White.copy(alpha = 0.25f)
            }

            pattern.edges.forEachIndexed { index, (u, v) ->
                val edgeFraction = (progressEdges - index).coerceIn(0f, 1f)
                if (edgeFraction > 0f && u < pattern.stars.size && v < pattern.stars.size) {
                    val start = Offset(pattern.stars[u].x * w, pattern.stars[u].y * h)
                    val end = Offset(pattern.stars[v].x * w, pattern.stars[v].y * h)
                    val animatedEnd = Offset(
                        x = start.x + (end.x - start.x) * edgeFraction,
                        y = start.y + (end.y - start.y) * edgeFraction
                    )
                    drawLine(
                        color = lineColor,
                        start = start,
                        end = animatedEnd,
                        strokeWidth = if (compact) 1.5.dp.toPx() else 2.2.dp.toPx(),
                        cap = StrokeCap.Round
                    )
                }
            }

            // Constellation Star Nodes
            pattern.stars.forEachIndexed { index, star ->
                val center = Offset(star.x * w, star.y * h)
                val baseRadius = (if (compact) 2.2.dp else 4.dp).toPx() * star.sizeScale
                val isSelected = !compact && interactive && index == selectedStarIndex

                if (star.isAlpha && isUnlocked) {
                    // Alpha star outer halo + diffraction rays
                    drawCircle(
                        color = KudozAmber.copy(alpha = 0.28f * twinkle),
                        radius = baseRadius * 2.5f,
                        center = center
                    )
                    if (!compact) {
                        val rayLen = baseRadius * 3.1f * twinkle
                        drawLine(
                            color = KudozAmber.copy(alpha = 0.75f),
                            start = Offset(center.x - rayLen, center.y),
                            end = Offset(center.x + rayLen, center.y),
                            strokeWidth = 1.3.dp.toPx(),
                            cap = StrokeCap.Round
                        )
                        drawLine(
                            color = KudozAmber.copy(alpha = 0.75f),
                            start = Offset(center.x, center.y - rayLen),
                            end = Offset(center.x, center.y + rayLen),
                            strokeWidth = 1.3.dp.toPx(),
                            cap = StrokeCap.Round
                        )
                    }
                } else if (isSelected && isUnlocked) {
                    drawCircle(
                        color = KudozPurple.copy(alpha = 0.45f * twinkle),
                        radius = baseRadius * 2.4f,
                        center = center
                    )
                }

                drawCircle(
                    color = when {
                        !isUnlocked -> Color.White.copy(alpha = 0.45f)
                        star.isAlpha -> KudozAmber
                        isSelected -> Color(0xFF93C5FD)
                        else -> Color.White
                    },
                    radius = baseRadius,
                    center = center
                )
            }
        }

        if (!compact && interactive) {
            val labelText = if (selectedStarIndex == 0) {
                "★ Alpha: ${constellation.alphaStar}"
            } else {
                "✦ Star #${selectedStarIndex + 1} of ${pattern.stars.size} • Tap stars"
            }
            Surface(
                color = Color.Black.copy(alpha = 0.45f),
                shape = RoundedCornerShape(8.dp),
                modifier = Modifier
                    .align(Alignment.BottomStart)
                    .padding(8.dp)
            ) {
                Text(
                    text = labelText,
                    color = if (selectedStarIndex == 0 && isUnlocked) KudozAmber else Color.White.copy(alpha = 0.85f),
                    fontSize = 11.sp,
                    fontWeight = FontWeight.SemiBold,
                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                )
            }
        }
    }
}
