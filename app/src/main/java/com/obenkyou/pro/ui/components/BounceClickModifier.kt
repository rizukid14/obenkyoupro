package com.obenkyou.pro.ui.components

import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.clickable
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.composed
import androidx.compose.ui.graphics.graphicsLayer

/**
 * Modifier untuk efek tactile bounce/scale-down saat komponen ditekan,
 * terinspirasi dari micro-interactions modern KanaDojo & Monkeytype.
 */
@OptIn(androidx.compose.foundation.ExperimentalFoundationApi::class)
fun Modifier.bounceClick(
    scaleDown: Float = 0.96f,
    enabled: Boolean = true,
    longClickEnabled: Boolean = true,
    onLongClick: (() -> Unit)? = null,
    onClick: () -> Unit
): Modifier = composed {
    val interactionSource = remember { MutableInteractionSource() }
    val isPressed by interactionSource.collectIsPressedAsState()
    val isAnyInteractionEnabled = enabled || (onLongClick != null && longClickEnabled)
    val scale by animateFloatAsState(
        targetValue = if (isPressed && isAnyInteractionEnabled) scaleDown else 1f,
        animationSpec = spring(
            dampingRatio = Spring.DampingRatioLowBouncy,
            stiffness = Spring.StiffnessMediumLow
        ),
        label = "bounce_scale"
    )

    this
        .graphicsLayer {
            scaleX = scale
            scaleY = scale
        }
        .let {
            if (onLongClick != null) {
                it.combinedClickable(
                    interactionSource = interactionSource,
                    indication = null,
                    enabled = isAnyInteractionEnabled,
                    onLongClick = if (longClickEnabled) onLongClick else null,
                    onClick = { if (enabled) onClick() }
                )
            } else {
                it.clickable(
                    interactionSource = interactionSource,
                    indication = null,
                    enabled = enabled,
                    onClick = onClick
                )
            }
        }
}

/**
 * Modifier bounce murni yang mengikat ke [interactionSource] komponen bawaan (misal Button)
 * tanpa menambahkan layer clickable ganda.
 */
fun Modifier.bounce(
    interactionSource: MutableInteractionSource? = null,
    scaleDown: Float = 0.96f,
    enabled: Boolean = true
): Modifier = composed {
    val source = interactionSource ?: remember { MutableInteractionSource() }
    val isPressed by source.collectIsPressedAsState()
    val scale by animateFloatAsState(
        targetValue = if (isPressed && enabled) scaleDown else 1f,
        animationSpec = spring(
            dampingRatio = Spring.DampingRatioLowBouncy,
            stiffness = Spring.StiffnessMediumLow
        ),
        label = "bounce_scale"
    )

    this.graphicsLayer {
        scaleX = scale
        scaleY = scale
    }
}

