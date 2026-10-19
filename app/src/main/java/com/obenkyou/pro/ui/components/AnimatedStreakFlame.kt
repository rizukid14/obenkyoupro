package com.obenkyou.pro.ui.components

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.size
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.LocalFireDepartment
import androidx.compose.material3.Icon
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import kotlin.math.PI
import kotlin.math.sin

/**
 * Animated Streak Flame: Ikon api membara dinamis untuk HUD, kalender 7 hari, dan Hero card streak.
 * Memadukan breathing scale, goyangan lidah api organik, lapisan inti emas bersinar,
 * serta partikel bara api (floating ember sparks) yang melayang ke atas.
 */
@Composable
fun AnimatedStreakFlame(
    modifier: Modifier = Modifier,
    size: Dp = 24.dp,
    isBlazing: Boolean = true,
    showEmbers: Boolean = false
) {
    if (!isBlazing) {
        // State pasif (streak 0 atau belum mulai): api tenang temaram
        Box(
            modifier = modifier.size(size),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = Icons.Filled.LocalFireDepartment,
                contentDescription = "Api Belum Aktif",
                tint = Color(0xFFB0BEC5),
                modifier = Modifier.size(size * 0.9f)
            )
        }
        return
    }

    val transition = rememberInfiniteTransition(label = "StreakFlameAnimation")

    // 1. Skala bernapas api (pulse)
    val flameScale by transition.animateFloat(
        initialValue = 0.94f,
        targetValue = 1.08f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 850, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "FlameScale"
    )

    // 2. Goyangan api halus (subtle tilt/flicker)
    val flameTilt by transition.animateFloat(
        initialValue = -3.5f,
        targetValue = 3.5f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 650, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "FlameTilt"
    )

    // 3. Pendaran cahaya (ambient glow halo)
    val haloPulse by transition.animateFloat(
        initialValue = 0.22f,
        targetValue = 0.50f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 950, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "HaloPulse"
    )

    // 4. Progress partikel bara api (embers)
    val emberProgress by transition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 1400, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "EmberProgress"
    )

    val enableEmbers = showEmbers || size >= 36.dp

    Box(
        modifier = modifier.size(size),
        contentAlignment = Alignment.Center
    ) {
        // Lapisan 1: Pendaran Cahaya Api (Ambient Radial Glow Halo)
        Canvas(modifier = Modifier.size(size * 1.5f)) {
            val centerOffset = Offset(this.size.width / 2f, this.size.height / 2f)
            val radius = this.size.width / 2f
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(
                        Color(0xFFFF5722).copy(alpha = haloPulse * 0.45f),
                        Color(0xFFFF9800).copy(alpha = haloPulse * 0.20f),
                        Color.Transparent
                    ),
                    center = centerOffset,
                    radius = radius
                ),
                radius = radius,
                center = centerOffset
            )
        }

        // Lapisan 2: Partikel Bara Api (Floating Ember Sparks) jika ukuran medium/hero
        if (enableEmbers) {
            Canvas(modifier = Modifier.size(size * 1.25f)) {
                val w = this.size.width
                val h = this.size.height
                val centerX = w / 2f
                val baseY = h * 0.75f

                // 4 butir bara api melayang dengan offset fase berbeda
                val sparkConfigs = listOf(
                    Triple(-0.18f, 0.0f, 2.5.dp.toPx()),
                    Triple(0.14f, 0.28f, 2.0.dp.toPx()),
                    Triple(-0.08f, 0.55f, 2.8.dp.toPx()),
                    Triple(0.20f, 0.78f, 1.8.dp.toPx())
                )

                sparkConfigs.forEach { (xRatio, phaseOffset, sparkRadius) ->
                    val p = (emberProgress + phaseOffset) % 1f
                    val y = baseY - (h * 0.72f * p)
                    val driftX = centerX + (w * xRatio) + (sin(p * 2f * PI.toFloat()) * (w * 0.06f))
                    val alpha = (sin(p * PI.toFloat())).coerceIn(0f, 1f) * 0.9f

                    if (alpha > 0.05f) {
                        drawCircle(
                            color = if (p < 0.5f) Color(0xFFFFD54F).copy(alpha = alpha) else Color(0xFFFF5722).copy(alpha = alpha),
                            radius = sparkRadius * (1f - p * 0.4f),
                            center = Offset(driftX, y)
                        )
                    }
                }
            }
        }

        // Lapisan 3: Api Luar Utama (Vibrant Crimson-Orange)
        Icon(
            imageVector = Icons.Filled.LocalFireDepartment,
            contentDescription = "Streak Api Membara",
            tint = Color(0xFFFF5722),
            modifier = Modifier
                .size(size)
                .graphicsLayer {
                    scaleX = flameScale
                    scaleY = flameScale
                    rotationZ = flameTilt
                }
        )

        // Lapisan 4: Inti Api Panas (Radiant Warm Gold Hotspot)
        Icon(
            imageVector = Icons.Filled.LocalFireDepartment,
            contentDescription = null,
            tint = Color(0xFFFFD54F),
            modifier = Modifier
                .size(size * 0.68f)
                .graphicsLayer {
                    scaleX = flameScale * 0.92f
                    scaleY = flameScale * 1.05f
                    rotationZ = -flameTilt * 0.6f
                    translationY = (size * 0.06f).toPx()
                }
        )

        // Lapisan 5: Hot Core Titik Putih Hangat
        Icon(
            imageVector = Icons.Filled.LocalFireDepartment,
            contentDescription = null,
            tint = Color(0xFFFFF9C4),
            modifier = Modifier
                .size(size * 0.38f)
                .graphicsLayer {
                    scaleX = flameScale * 0.85f
                    scaleY = flameScale * 0.95f
                    translationY = (size * 0.12f).toPx()
                }
        )
    }
}
