package com.kudoz.app.ui.components

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.rotate
import com.kudoz.app.ui.theme.GoodGreen
import com.kudoz.app.ui.theme.KudozAmber
import com.kudoz.app.ui.theme.KudozBlue
import com.kudoz.app.ui.theme.KudozPurple
import kotlin.random.Random

private data class ConfettiParticle(
    val startX: Float,
    val startY: Float,
    val vx: Float,
    val vy: Float,
    val size: Float,
    val rotationSpeed: Float,
    val color: Color,
    val isCircle: Boolean
)

@Composable
fun ConfettiBurstOverlay(
    triggerKey: Any,
    modifier: Modifier = Modifier
) {
    val progress = remember(triggerKey) { Animatable(0f) }
    LaunchedEffect(triggerKey) {
        progress.snapTo(0f)
        progress.animateTo(
            targetValue = 1f,
            animationSpec = tween(durationMillis = 2200, easing = LinearEasing)
        )
    }

    val particles = remember(triggerKey) {
        val rng = Random(System.currentTimeMillis())
        val palette = listOf(
            KudozAmber,
            Color(0xFFFDE047),
            KudozPurple,
            KudozBlue,
            GoodGreen,
            Color(0xFFEC4899)
        )
        List(44) {
            ConfettiParticle(
                startX = 0.15f + rng.nextFloat() * 0.7f,
                startY = -0.05f + rng.nextFloat() * 0.25f,
                vx = (rng.nextFloat() - 0.5f) * 0.35f,
                vy = 0.55f + rng.nextFloat() * 0.75f,
                size = 6f + rng.nextFloat() * 8f,
                rotationSpeed = (rng.nextFloat() - 0.5f) * 720f,
                color = palette[it % palette.size],
                isCircle = it % 3 == 0
            )
        }
    }

    if (progress.value >= 1f) return

    Canvas(modifier = modifier.fillMaxSize()) {
        val t = progress.value
        val fade = (1f - ((t - 0.65f) / 0.35f).coerceIn(0f, 1f))
        val w = size.width
        val h = size.height

        particles.forEach { p ->
            val px = (p.startX + p.vx * t) * w
            val py = (p.startY + p.vy * t + 0.35f * t * t) * h
            val color = p.color.copy(alpha = fade)

            if (p.isCircle) {
                drawCircle(
                    color = color,
                    radius = p.size * 0.65f,
                    center = Offset(px, py)
                )
            } else {
                rotate(degrees = p.rotationSpeed * t, pivot = Offset(px, py)) {
                    drawRect(
                        color = color,
                        topLeft = Offset(px - p.size * 0.6f, py - p.size * 0.35f),
                        size = Size(p.size * 1.2f, p.size * 0.7f)
                    )
                }
            }
        }
    }
}
