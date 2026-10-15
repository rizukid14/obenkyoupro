package com.obenkyou.pro.ui.components

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.layout.offset
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.sp
import com.obenkyou.pro.ui.theme.GoldReward
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

@Composable
fun FloatingScorePopup(
    text: String,
    trigger: Boolean,
    modifier: Modifier = Modifier
) {
    if (!trigger || text.isBlank()) return

    val offsetY = remember { Animatable(0f) }
    val alpha = remember { Animatable(1f) }
    val scale = remember { Animatable(0.75f) }

    LaunchedEffect(trigger) {
        offsetY.snapTo(0f)
        alpha.snapTo(1f)
        scale.snapTo(0.75f)

        launch {
            scale.animateTo(
                targetValue = 1.08f,
                animationSpec = spring(
                    dampingRatio = Spring.DampingRatioMediumBouncy,
                    stiffness = Spring.StiffnessLow
                )
            )
        }
        launch {
            offsetY.animateTo(
                targetValue = -95f,
                animationSpec = tween(750, easing = FastOutSlowInEasing)
            )
        }
        delay(420)
        alpha.animateTo(
            targetValue = 0f,
            animationSpec = tween(330, easing = FastOutSlowInEasing)
        )
    }

    Text(
        text = text,
        fontSize = 20.sp,
        fontWeight = FontWeight.Black,
        color = GoldReward,
        modifier = modifier
            .offset { IntOffset(0, offsetY.value.toInt()) }
            .scale(scale.value)
            .alpha(alpha.value)
    )
}
