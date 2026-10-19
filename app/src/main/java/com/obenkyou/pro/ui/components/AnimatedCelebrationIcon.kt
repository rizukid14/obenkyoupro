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
import androidx.compose.material.icons.filled.Celebration
import androidx.compose.material.icons.filled.Stars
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
import kotlin.math.cos
import kotlin.math.sin

/**
 * Animated Celebration Popper: Ikon perayaan dinamis dengan pantulan ceria,
 * pendaran cahaya emas, dan partikel confetti warna-warni yang berkilau (twinkling).
 */
@Composable
fun AnimatedCelebrationPopper(
    modifier: Modifier = Modifier,
    size: Dp = 26.dp
) {
    val transition = rememberInfiniteTransition(label = "CelebrationPopperAnimation")

    // 1. Skala memantul ceria (celebratory bounce)
    val popperScale by transition.animateFloat(
        initialValue = 0.94f,
        targetValue = 1.14f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 700, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "PopperScale"
    )

    // 2. Ayunan kemiringan terompet pesta
    val popperRotation by transition.animateFloat(
        initialValue = -7f,
        targetValue = 7f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 850, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "PopperRotation"
    )

    // 3. Rotasi orbit partikel confetti
    val confettiRotation by transition.animateFloat(
        initialValue = 0f,
        targetValue = 360f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 6000, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "ConfettiRotation"
    )

    // 4. Kilau partikel (twinkle sparkle)
    val sparklePulse by transition.animateFloat(
        initialValue = 0.3f,
        targetValue = 1.0f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 500, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "SparklePulse"
    )

    Box(
        modifier = modifier.size(size * 1.5f),
        contentAlignment = Alignment.Center
    ) {
        // Partikel Confetti & Starburst Berputar Halus
        Canvas(
            modifier = Modifier
                .size(size * 1.5f)
                .graphicsLayer { rotationZ = confettiRotation }
        ) {
            val center = Offset(this.size.width / 2f, this.size.height / 2f)
            val orbitRadius = this.size.width * 0.42f

            // 6 titik confetti ceria mengorbit
            val confettiColors = listOf(
                Color(0xFFFFB300), // Gold
                Color(0xFFFF5722), // Coral
                Color(0xFF00E676), // Emerald
                Color(0xFF29B6F6), // Sky
                Color(0xFFAB47BC), // Purple
                Color(0xFFFF4081)  // Rose
            )

            confettiColors.forEachIndexed { i, color ->
                val angleRad = (i * 60f) * (PI.toFloat() / 180f)
                val dotX = center.x + cos(angleRad) * orbitRadius
                val dotY = center.y + sin(angleRad) * orbitRadius
                val dotRadius = if (i % 2 == 0) 2.2.dp.toPx() else 1.6.dp.toPx()
                val currentAlpha = if (i % 2 == 0) sparklePulse else (1.3f - sparklePulse).coerceIn(0.2f, 1f)

                drawCircle(
                    color = color.copy(alpha = currentAlpha),
                    radius = dotRadius,
                    center = Offset(dotX, dotY)
                )
            }
        }

        // Ikon Perayaan dengan Efek Gerak Hidup
        Icon(
            imageVector = Icons.Filled.Celebration,
            contentDescription = "Sesi Selesai",
            tint = Color(0xFFFFB300),
            modifier = Modifier
                .size(size)
                .graphicsLayer {
                    scaleX = popperScale
                    scaleY = popperScale
                    rotationZ = popperRotation
                }
        )
    }
}

/**
 * Animated Perfect Clear Badge: Bintang emas dengan pancaran sinar rotasi kemenangan (sunburst beam)
 * dan pulsing radiant glow untuk banner Perfect Clear (+100 XP).
 */
@Composable
fun AnimatedPerfectClearBadge(
    modifier: Modifier = Modifier,
    size: Dp = 38.dp
) {
    val transition = rememberInfiniteTransition(label = "PerfectClearBadgeAnimation")

    // 1. Rotasi sinar kemenangan (sunburst ray sweep)
    val rayRotation by transition.animateFloat(
        initialValue = 0f,
        targetValue = 360f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 8000, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "RayRotation"
    )

    // 2. Skala bernapas bintang (star pulse)
    val starScale by transition.animateFloat(
        initialValue = 0.95f,
        targetValue = 1.15f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 800, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "StarScale"
    )

    // 3. Pendaran halo emas
    val glowIntensity by transition.animateFloat(
        initialValue = 0.25f,
        targetValue = 0.65f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 900, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "GlowIntensity"
    )

    Box(
        modifier = modifier.size(size * 1.35f),
        contentAlignment = Alignment.Center
    ) {
        // Pancaran Sinar Kemenangan di Balik Bintang
        Canvas(
            modifier = Modifier
                .size(size * 1.35f)
                .graphicsLayer { rotationZ = rayRotation }
        ) {
            val center = Offset(this.size.width / 2f, this.size.height / 2f)
            val rayLength = this.size.width / 2f

            // Gambar 8 berkas sinar lembut
            for (i in 0 until 8) {
                val angleRad = (i * 45f) * (PI.toFloat() / 180f)
                val endX = center.x + cos(angleRad) * rayLength
                val endY = center.y + sin(angleRad) * rayLength
                drawLine(
                    color = Color(0xFFFFB300).copy(alpha = glowIntensity * 0.35f),
                    start = center,
                    end = Offset(endX, endY),
                    strokeWidth = 2.dp.toPx()
                )
            }

            // Radial halo tengah
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(
                        Color(0xFFFFD54F).copy(alpha = glowIntensity * 0.45f),
                        Color(0xFFFFB300).copy(alpha = glowIntensity * 0.15f),
                        Color.Transparent
                    ),
                    center = center,
                    radius = rayLength
                ),
                radius = rayLength * 0.85f,
                center = center
            )
        }

        // Bintang Emas Berkilau di Depan
        Icon(
            imageVector = Icons.Default.Stars,
            contentDescription = "Perfect Clear",
            tint = Color(0xFFFFB300),
            modifier = Modifier
                .size(size)
                .graphicsLayer {
                    scaleX = starScale
                    scaleY = starScale
                }
        )
    }
}
