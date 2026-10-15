package com.obenkyou.pro.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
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
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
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
        targetValue = if (counts.masteredCount > 0) greenWeight.coerceAtLeast(0.04f) else 0.001f,
        animationSpec = spring(dampingRatio = Spring.DampingRatioNoBouncy, stiffness = Spring.StiffnessLow),
        label = "anim_green"
    )
    val animYellow by animateFloatAsState(
        targetValue = if (counts.goodCount > 0) yellowWeight.coerceAtLeast(0.04f) else 0.001f,
        animationSpec = spring(dampingRatio = Spring.DampingRatioNoBouncy, stiffness = Spring.StiffnessLow),
        label = "anim_yellow"
    )
    val animOrange by animateFloatAsState(
        targetValue = if (counts.reviewCount > 0) orangeWeight.coerceAtLeast(0.04f) else 0.001f,
        animationSpec = spring(dampingRatio = Spring.DampingRatioNoBouncy, stiffness = Spring.StiffnessLow),
        label = "anim_orange"
    )
    val animRed by animateFloatAsState(
        targetValue = if (counts.hardCount > 0) redWeight.coerceAtLeast(0.04f) else 0.001f,
        animationSpec = spring(dampingRatio = Spring.DampingRatioNoBouncy, stiffness = Spring.StiffnessLow),
        label = "anim_red"
    )
    val animGray by animateFloatAsState(
        targetValue = if (counts.unseenCount > 0) grayWeight.coerceAtLeast(0.04f) else 0.001f,
        animationSpec = spring(dampingRatio = Spring.DampingRatioNoBouncy, stiffness = Spring.StiffnessLow),
        label = "anim_gray"
    )

    Row(
        modifier = modifier
            .fillMaxWidth()
            .height(height.dp)
            .clip(RoundedCornerShape(8.dp))
            .background(palette.surfaceVariant),
        verticalAlignment = Alignment.CenterVertically
    ) {
        if (counts.masteredCount > 0) {
            Box(
                modifier = Modifier
                    .weight(animGreen)
                    .fillMaxHeight()
                    .background(palette.masteryMastered),
                contentAlignment = Alignment.Center
            ) {
                if (counts.masteredCount >= 5 && height >= 14) {
                    Text(
                        text = "${counts.masteredCount}",
                        color = Color.White,
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Bold,
                        textAlign = TextAlign.Center
                    )
                }
            }
        }
        if (counts.goodCount > 0) {
            Box(
                modifier = Modifier
                    .weight(animYellow)
                    .fillMaxHeight()
                    .background(palette.masteryGood),
                contentAlignment = Alignment.Center
            ) {
                if (counts.goodCount >= 5 && height >= 14) {
                    Text(
                        text = "${counts.goodCount}",
                        color = Color.Black.copy(alpha = 0.85f),
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Bold,
                        textAlign = TextAlign.Center
                    )
                }
            }
        }
        if (counts.reviewCount > 0) {
            Box(
                modifier = Modifier
                    .weight(animOrange)
                    .fillMaxHeight()
                    .background(palette.masteryReview),
                contentAlignment = Alignment.Center
            ) {
                if (counts.reviewCount >= 5 && height >= 14) {
                    Text(
                        text = "${counts.reviewCount}",
                        color = Color.White,
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Bold,
                        textAlign = TextAlign.Center
                    )
                }
            }
        }
        if (counts.hardCount > 0) {
            Box(
                modifier = Modifier
                    .weight(animRed)
                    .fillMaxHeight()
                    .background(palette.masteryHard),
                contentAlignment = Alignment.Center
            ) {
                if (counts.hardCount >= 5 && height >= 14) {
                    Text(
                        text = "${counts.hardCount}",
                        color = Color.White,
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Bold,
                        textAlign = TextAlign.Center
                    )
                }
            }
        }
        if (counts.unseenCount > 0) {
            Box(
                modifier = Modifier
                    .weight(animGray)
                    .fillMaxHeight()
                    .background(palette.masteryEmpty),
                contentAlignment = Alignment.Center
            ) {
                if (counts.unseenCount >= 5 && height >= 14) {
                    Text(
                        text = "${counts.unseenCount}",
                        color = Color.White.copy(alpha = 0.9f),
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Bold,
                        textAlign = TextAlign.Center
                    )
                }
            }
        }
    }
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
