package com.obenkyou.pro.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.ui.draw.drawWithCache
import androidx.compose.ui.graphics.Brush
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shadow
import androidx.compose.ui.text.PlatformTextStyle
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.LineHeightStyle
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.obenkyou.pro.domain.engine.MasteryColorMapper
import com.obenkyou.pro.ui.theme.LocalObenkyouPalette

@Composable
fun MasteryBar(
    counts: MasteryColorMapper.MasteryCounts,
    modifier: Modifier = Modifier,
    height: Int = 16
) {
    val palette = LocalObenkyouPalette.current
    val total = if (counts.totalCount > 0) counts.totalCount.toFloat() else 1f

    val greenWeight = counts.masteredCount / total
    val yellowWeight = counts.goodCount / total
    val orangeWeight = counts.reviewCount / total
    val redWeight = counts.hardCount / total
    val grayWeight = counts.unseenCount / total

    val animGreen by animateFloatAsState(
        targetValue = if (counts.masteredCount > 0) greenWeight.coerceAtLeast(0.04f) else 0f,
        animationSpec = spring(dampingRatio = Spring.DampingRatioNoBouncy, stiffness = Spring.StiffnessLow),
        label = "anim_green"
    )
    val animYellow by animateFloatAsState(
        targetValue = if (counts.goodCount > 0) yellowWeight.coerceAtLeast(0.04f) else 0f,
        animationSpec = spring(dampingRatio = Spring.DampingRatioNoBouncy, stiffness = Spring.StiffnessLow),
        label = "anim_yellow"
    )
    val animOrange by animateFloatAsState(
        targetValue = if (counts.reviewCount > 0) orangeWeight.coerceAtLeast(0.04f) else 0f,
        animationSpec = spring(dampingRatio = Spring.DampingRatioNoBouncy, stiffness = Spring.StiffnessLow),
        label = "anim_orange"
    )
    val animRed by animateFloatAsState(
        targetValue = if (counts.hardCount > 0) redWeight.coerceAtLeast(0.04f) else 0f,
        animationSpec = spring(dampingRatio = Spring.DampingRatioNoBouncy, stiffness = Spring.StiffnessLow),
        label = "anim_red"
    )
    val animGray by animateFloatAsState(
        targetValue = if (counts.unseenCount > 0) grayWeight.coerceAtLeast(0.04f) else 0f,
        animationSpec = spring(dampingRatio = Spring.DampingRatioNoBouncy, stiffness = Spring.StiffnessLow),
        label = "anim_gray"
    )

    val isFullyMastered = counts.totalCount > 0 && counts.masteredCount == counts.totalCount

    val infiniteTransition = rememberInfiniteTransition(label = "mastery_shimmer")
    val shimmerTranslate by infiniteTransition.animateFloat(
        initialValue = -1f,
        targetValue = 2f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 2600, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "shimmer_translate"
    )

    val sumWeight = (if (counts.masteredCount > 0) animGreen else 0f) +
        (if (counts.goodCount > 0) animYellow else 0f) +
        (if (counts.reviewCount > 0) animOrange else 0f) +
        (if (counts.hardCount > 0) animRed else 0f) +
        (if (counts.unseenCount > 0) animGray else 0f)

    Box(
        modifier = modifier
            .fillMaxWidth()
            .height(height.dp)
            .clip(RoundedCornerShape(8.dp))
            .background(palette.surfaceVariant)
    ) {
                // Layer 1: Segmen Bar Warna (Background)
        Row(
            modifier = Modifier.fillMaxSize(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            if (isFullyMastered) {
                MasterySegment(weight = 1f, color = palette.masteryMastered)
            } else {
                if (counts.masteredCount > 0) {
                    MasterySegment(weight = animGreen, color = palette.masteryMastered)
                }
                if (counts.goodCount > 0) {
                    MasterySegment(weight = animYellow, color = palette.masteryGood)
                }
                if (counts.reviewCount > 0) {
                    MasterySegment(weight = animOrange, color = palette.masteryReview)
                }
                if (counts.hardCount > 0) {
                    MasterySegment(weight = animRed, color = palette.masteryHard)
                }
                if (counts.unseenCount > 0) {
                    MasterySegment(weight = animGray, color = palette.masteryEmpty)
                }
            }
        }

        // Layer 1.5: Efek Shimmer Kilau Halus khusus 100% Mahir
        if (isFullyMastered) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .drawWithCache {
                        val width = size.width
                        val sheenWidth = width * 0.45f
                        val startX = shimmerTranslate * (width + sheenWidth) - sheenWidth
                        val endX = startX + sheenWidth

                        val brush = Brush.linearGradient(
                            colors = listOf(
                                Color.White.copy(alpha = 0f),
                                Color.White.copy(alpha = 0.38f),
                                Color.White.copy(alpha = 0f)
                            ),
                            start = Offset(startX, 0f),
                            end = Offset(endX, size.height)
                        )

                        onDrawWithContent {
                            drawContent()
                            drawRect(brush = brush)
                        }
                    }
            )
        }

        // Layer 2: Counter transparan di DEPAN layer progress bar (Terpusat, tanpa pembungkus div/box)
        if (height >= 14 && counts.totalCount > 0) {
            val studied = counts.totalCount - counts.unseenCount
            val counterText = if (isFullyMastered) {
                "$studied / ${counts.totalCount}  •  100% Mahir"
            } else {
                "$studied / ${counts.totalCount}"
            }
            Box(
                modifier = Modifier.fillMaxSize(),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = counterText,
                    color = Color.White,
                    style = TextStyle(
                        fontSize = 10.sp,
                        fontWeight = FontWeight.ExtraBold,
                        textAlign = TextAlign.Center,
                        lineHeight = 10.sp,
                        shadow = Shadow(
                            color = Color.Black.copy(alpha = 0.70f),
                            offset = Offset(0f, 1f),
                            blurRadius = 3f
                        ),
                        platformStyle = PlatformTextStyle(
                            includeFontPadding = false
                        ),
                        lineHeightStyle = LineHeightStyle(
                            alignment = LineHeightStyle.Alignment.Center,
                            trim = LineHeightStyle.Trim.Both
                        )
                    ),
                    maxLines = 1,
                    softWrap = false
                )
            }
        }
    }
}

/**
 * Satu segmen warna bar penguasaan (tanpa teks internal agar tidak menggeser counter).
 */
@Composable
private fun RowScope.MasterySegment(
    weight: Float,
    color: Color
) {
    val safeWeight = weight.coerceAtLeast(0.0001f)
    Box(
        modifier = Modifier
            .weight(safeWeight)
            .fillMaxHeight()
            .background(color)
    )
}

@Composable
fun MasteryCountsRow(
    counts: MasteryColorMapper.MasteryCounts,
    modifier: Modifier = Modifier,
    compact: Boolean = false
) {
    val palette = LocalObenkyouPalette.current

    Row(
        modifier = modifier
            .fillMaxWidth()
            .horizontalScroll(rememberScrollState()),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        MasteryBadgePill(
            color = palette.masteryMastered,
            count = counts.masteredCount,
            label = if (compact) "Mahir" else "Dikuasai"
        )
        MasteryBadgePill(
            color = palette.masteryGood,
            count = counts.goodCount,
            label = "Lancar"
        )
        MasteryBadgePill(
            color = palette.masteryReview,
            count = counts.reviewCount,
            label = "Review"
        )
        MasteryBadgePill(
            color = palette.masteryHard,
            count = counts.hardCount,
            label = "Sulit"
        )
        MasteryBadgePill(
            color = palette.masteryEmpty,
            count = counts.unseenCount,
            label = if (compact) "Belum" else "Belum Diuji"
        )
    }
}

@Composable
fun MasteryBadgePill(
    color: Color,
    count: Int,
    label: String,
    modifier: Modifier = Modifier
) {
    val palette = LocalObenkyouPalette.current
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.Center,
        modifier = modifier
            .clip(RoundedCornerShape(8.dp))
            .background(color.copy(alpha = 0.15f))
            .padding(horizontal = 8.dp, vertical = 5.dp)
    ) {
        Box(
            modifier = Modifier
                .size(8.dp)
                .clip(CircleShape)
                .background(color)
        )
        Spacer(modifier = Modifier.width(5.dp))
        Text(
            text = "$count",
            color = palette.textPrimary,
            fontSize = 12.sp,
            fontWeight = FontWeight.Bold
        )
        Spacer(modifier = Modifier.width(4.dp))
        Text(
            text = label,
            color = palette.textSecondary,
            fontSize = 11.sp,
            fontWeight = FontWeight.Medium,
            maxLines = 1
        )
    }
}
