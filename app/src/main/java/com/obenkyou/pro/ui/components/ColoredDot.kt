package com.obenkyou.pro.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.obenkyou.pro.ui.theme.LocalObenkyouPalette

@Composable
fun ColoredDot(
    weight: Int,
    modifier: Modifier = Modifier,
    size: Dp = 10.dp,
    hasTested: Boolean = (weight != 100)
) {
    val palette = LocalObenkyouPalette.current
    val color = when {
        !hasTested -> palette.masteryEmpty
        weight < 20 -> palette.masteryMastered
        weight < 50 -> palette.masteryGood
        weight < 80 -> palette.masteryReview
        else -> palette.masteryHard
    }
    Box(
        modifier = modifier
            .size(size)
            .clip(CircleShape)
            .background(color)
            .border(1.dp, palette.outline.copy(alpha = 0.6f), CircleShape)
    )
}

