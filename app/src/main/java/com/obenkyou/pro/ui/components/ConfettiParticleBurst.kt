package com.obenkyou.pro.ui.components

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import com.obenkyou.pro.ui.theme.CyanGlow
import com.obenkyou.pro.ui.theme.GoldReward
import com.obenkyou.pro.ui.theme.KunyomiGreen
import com.obenkyou.pro.ui.theme.SakuraPink
import kotlin.math.cos
import kotlin.math.sin
import kotlin.random.Random

data class Particle(
    val color: Color,
    val angle: Double,
    val speed: Float,
    val radius: Float
)

@Composable
fun ConfettiParticleBurst(
    trigger: Boolean,
    modifier: Modifier = Modifier
) {
    if (!trigger) return

    val progress = remember { Animatable(0f) }
    val particles = remember {
        val colors = listOf(SakuraPink, GoldReward, CyanGlow, KunyomiGreen, Color.White)
        List(40) {
            Particle(
                color = colors[Random.nextInt(colors.size)],
                angle = Random.nextDouble(0.0, 2.0 * Math.PI),
                speed = Random.nextFloat() * 400f + 150f,
                radius = Random.nextFloat() * 6f + 3f
            )
        }
    }

    LaunchedEffect(trigger) {
        progress.snapTo(0f)
        progress.animateTo(
            targetValue = 1f,
            animationSpec = tween(durationMillis = 800, easing = FastOutSlowInEasing)
        )
    }

    Canvas(modifier = modifier.fillMaxSize()) {
        val center = Offset(size.width / 2f, size.height / 2f)
        val alpha = (1f - progress.value).coerceIn(0f, 1f)

        particles.forEach { p ->
            val dist = p.speed * progress.value
            val x = center.x + (dist * cos(p.angle)).toFloat()
            val y = center.y + (dist * sin(p.angle)).toFloat() + (progress.value * 80f) // gravitasi

            drawCircle(
                color = p.color.copy(alpha = alpha),
                radius = p.radius * (1f - progress.value * 0.5f),
                center = Offset(x, y)
            )
        }
    }
}
