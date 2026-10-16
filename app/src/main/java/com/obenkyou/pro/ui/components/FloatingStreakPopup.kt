package com.obenkyou.pro.ui.components

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.LinearOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.LocalFireDepartment
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.draw.scale
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.zIndex
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

/**
 * Flashy Glowing Streak Popup terinspirasi android-animations-kotlin (Tada, Bounce, Shockwave, Glow).
 * Ditampilkan langsung menempel di dekat kartu pilihan jawaban yang benar (jawaban benarnya)
 * dengan animasi Fade In dan Fade Out yang cepat, snappy, dan flashy.
 */
@Composable
fun FloatingStreakPopup(
    streakCount: Int,
    trigger: Boolean,
    modifier: Modifier = Modifier
) {
    if (!trigger || streakCount < 2) return

    val offsetY = remember(trigger, streakCount) { Animatable(8f) }
    val alpha = remember(trigger, streakCount) { Animatable(0f) }
    val scale = remember(trigger, streakCount) { Animatable(0.35f) }
    val rotation = remember(trigger, streakCount) { Animatable(-6f) }
    val shockwaveScale = remember(trigger, streakCount) { Animatable(0.85f) }
    val shockwaveAlpha = remember(trigger, streakCount) { Animatable(0.95f) }
    val shimmerOffset = remember(trigger, streakCount) { Animatable(0f) }

    // Pulsing flame breathing animation (cepat & dinamis)
    val infiniteTransition = rememberInfiniteTransition(label = "streak_pulse")
    val pulseScale by infiniteTransition.animateFloat(
        initialValue = 0.96f,
        targetValue = 1.14f,
        animationSpec = infiniteRepeatable(
            animation = tween(260, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "pulse_scale"
    )

    LaunchedEffect(trigger, streakCount) {
        offsetY.snapTo(8f)
        alpha.snapTo(0f)
        scale.snapTo(0.35f)
        rotation.snapTo(-6f)
        shockwaveScale.snapTo(0.85f)
        shockwaveAlpha.snapTo(0.95f)
        shimmerOffset.snapTo(0f)

        // 1. Shockwave burst cepat (260ms)
        launch {
            shockwaveScale.animateTo(
                targetValue = 1.6f,
                animationSpec = tween(260, easing = LinearOutSlowInEasing)
            )
        }
        launch {
            shockwaveAlpha.animateTo(
                targetValue = 0f,
                animationSpec = tween(260, easing = LinearEasing)
            )
        }

        // 2. Entrance pop & bounce cepat (Fade in dalam 90ms, pop scale)
        launch {
            alpha.animateTo(
                targetValue = 1f,
                animationSpec = tween(90, easing = LinearOutSlowInEasing)
            )
        }
        launch {
            scale.animateTo(
                targetValue = 1.08f,
                animationSpec = spring(
                    dampingRatio = Spring.DampingRatioMediumBouncy,
                    stiffness = Spring.StiffnessMedium
                )
            )
            scale.animateTo(1.0f, tween(70))
        }

        // 3. Shimmer highlight swipe cepat
        launch {
            shimmerOffset.animateTo(
                targetValue = 1f,
                animationSpec = tween(380, easing = LinearEasing)
            )
        }

        // 4. Tada rotation wobble cepat (-6° -> +5° -> -2° -> 0°)
        launch {
            rotation.animateTo(5f, tween(70))
            rotation.animateTo(-2f, tween(60))
            rotation.animateTo(0f, tween(50))
        }

        // 5. Melayang ke atas sedikit secara halus
        launch {
            offsetY.animateTo(
                targetValue = -26f,
                animationSpec = tween(600, easing = FastOutSlowInEasing)
            )
        }

        // 6. Hold sebentar (380ms), lalu FADE OUT CEPAT (150ms)
        delay(380)
        launch {
            scale.animateTo(
                targetValue = 0.85f,
                animationSpec = tween(150, easing = FastOutSlowInEasing)
            )
        }
        launch {
            alpha.animateTo(
                targetValue = 0f,
                animationSpec = tween(150, easing = FastOutSlowInEasing)
            )
        }
    }

    val streakText = when {
        streakCount == 2 -> "2x STREAK!"
        streakCount == 3 -> "3x COMBO!"
        streakCount == 4 -> "4x SUPER COMBO!"
        streakCount in 5..9 -> "$streakCount x MEGA STREAK!"
        else -> "$streakCount x GODLIKE STREAK!"
    }

    val fireGradient = when {
        streakCount >= 5 -> Brush.horizontalGradient(
            colors = listOf(
                Color(0xFFD500F9), // Neon Purple
                Color(0xFFFF1744), // Vivid Crimson
                Color(0xFFFF6D00), // Solar Orange
                Color(0xFFFFD600)  // Radiant Gold
            )
        )
        streakCount in 3..4 -> Brush.horizontalGradient(
            colors = listOf(
                Color(0xFFE50914), // Ruby Red
                Color(0xFFFF3D00), // Fiery Orange
                Color(0xFFFF9100), // Golden Amber
                Color(0xFFFFC400)  // Gold
            )
        )
        else -> Brush.horizontalGradient(
            colors = listOf(
                Color(0xFFFF5722), // Deep Orange
                Color(0xFFFF9800), // Amber
                Color(0xFFFFC107)  // Warm Gold
            )
        )
    }

    val borderGradient = Brush.linearGradient(
        colors = listOf(
            Color(0xFFFFFFFF),
            Color(0xFFFFF9C4),
            Color(0xFFFFD54F),
            Color(0xFFFF6D00)
        )
    )

    Box(
        modifier = modifier
            .zIndex(999f)
            .offset { IntOffset(0, offsetY.value.toInt()) }
            .scale(scale.value)
            .rotate(rotation.value)
            .alpha(alpha.value),
        contentAlignment = Alignment.Center
    ) {
        // Outer Shockwave Expanding Halo
        Box(
            modifier = Modifier
                .matchParentSize()
                .scale(shockwaveScale.value)
                .alpha(shockwaveAlpha.value)
                .border(
                    width = 2.dp,
                    color = Color(0xFFFFD700),
                    shape = RoundedCornerShape(22.dp)
                )
        )

        // Outer Fiery Ambient Glow Aura
        Box(
            modifier = Modifier
                .matchParentSize()
                .scale(1.28f * pulseScale)
                .alpha(alpha.value * 0.85f)
                .background(
                    brush = Brush.radialGradient(
                        colors = listOf(
                            Color(0xFFFF1744).copy(alpha = 0.55f),
                            Color(0xFFFF6D00).copy(alpha = 0.40f),
                            Color(0xFFFFD600).copy(alpha = 0.25f),
                            Color.Transparent
                        )
                    ),
                    shape = RoundedCornerShape(26.dp)
                )
        )

        // Main Flashy Streak Capsule
        Box(
            modifier = Modifier
                .shadow(
                    elevation = 14.dp,
                    shape = RoundedCornerShape(20.dp),
                    spotColor = Color(0xFFFF3D00),
                    ambientColor = Color(0xFFFFC107)
                )
                .background(brush = fireGradient, shape = RoundedCornerShape(20.dp))
                .border(
                    width = 1.8.dp,
                    brush = borderGradient,
                    shape = RoundedCornerShape(20.dp)
                )
                .padding(horizontal = 14.dp, vertical = 6.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically
            ) {
                // Pulsing Fire Icon
                Icon(
                    imageVector = Icons.Filled.LocalFireDepartment,
                    contentDescription = null,
                    tint = Color(0xFFFFF9C4),
                    modifier = Modifier
                        .size(18.dp)
                        .scale(pulseScale)
                )
                Spacer(modifier = Modifier.width(5.dp))

                // Bold Streak Title
                Text(
                    text = streakText,
                    color = Color.White,
                    style = MaterialTheme.typography.labelLarge,
                    fontWeight = FontWeight.Black,
                    letterSpacing = 0.6.sp
                )

                Spacer(modifier = Modifier.width(5.dp))

                // Sparkle Star Icon
                Icon(
                    imageVector = Icons.Filled.AutoAwesome,
                    contentDescription = null,
                    tint = Color(0xFFFFEB3B),
                    modifier = Modifier.size(15.dp)
                )
            }
        }
    }
}
