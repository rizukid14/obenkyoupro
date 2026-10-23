package com.obenkyou.pro.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.ui.draw.clip
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.obenkyou.pro.domain.engine.MasteryColorMapper
import com.obenkyou.pro.ui.components.bounce
import com.obenkyou.pro.ui.theme.LocalObenkyouPalette

@Composable
fun SplitMenuCard(
    titleJa: String,
    titleId: String,
    masteryCounts: MasteryColorMapper.MasteryCounts,
    onLearnClick: () -> Unit,
    onTestClick: (() -> Unit)? = null,
    modifier: Modifier = Modifier
) {
    val palette = LocalObenkyouPalette.current

    Card(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 6.dp),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = palette.surface),
        border = BorderStroke(1.dp, palette.outline),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp)
        ) {
            // Header: Judul & Subtitle
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        text = titleJa,
                        style = MaterialTheme.typography.titleLarge,
                        color = palette.primary,
                        fontWeight = FontWeight.Bold
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = titleId,
                        style = MaterialTheme.typography.titleMedium,
                        color = palette.textPrimary,
                        fontWeight = FontWeight.SemiBold
                    )
                }
                Text(
                    text = "${masteryCounts.totalCount} item",
                    style = MaterialTheme.typography.labelMedium,
                    color = palette.textSecondary
                )
            }

            Spacer(modifier = Modifier.height(10.dp))

            val percentProgress = masteryCounts.progressPercentage
            val activeLearning = masteryCounts.goodCount + masteryCounts.reviewCount + masteryCounts.hardCount

            // Label Fungsional Jumlah Karakter Dikuasai & Pembagian Warna
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    val isFullyMastered = masteryCounts.totalCount > 0 && masteryCounts.masteredCount == masteryCounts.totalCount
                val indicatorColor = if (isFullyMastered || masteryCounts.masteredCount > 0) {
                        palette.masteryMastered
                    } else if (activeLearning > 0) {
                        palette.masteryReview
                    } else {
                        palette.masteryUnseen
                    }

                    Box(
                        modifier = Modifier
                            .size(8.dp)
                            .clip(CircleShape)
                            .background(indicatorColor)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = if (isFullyMastered) {
                            "100% Dikuasai Sempurna (${masteryCounts.totalCount}/${masteryCounts.totalCount})"
                        } else if (masteryCounts.masteredCount > 0) {
                            "Dikuasai: ${masteryCounts.masteredCount} / ${masteryCounts.totalCount}"
                        } else if (activeLearning > 0) {
                            "Dipelajari: $activeLearning / ${masteryCounts.totalCount}"
                        } else {
                            "Dikuasai: 0 / ${masteryCounts.totalCount}"
                        },
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold,
                        color = if (isFullyMastered) palette.masteryMastered else palette.textPrimary
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(
                        text = "($percentProgress%)",
                        fontSize = 11.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = if (masteryCounts.masteredCount > 0) palette.masteryMastered else if (activeLearning > 0) palette.primary else palette.textSecondary
                    )
                }

                Row(
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    listOf(
                        masteryCounts.masteredCount to palette.masteryMastered,
                        masteryCounts.goodCount to palette.masteryGood,
                        masteryCounts.reviewCount to palette.masteryReview,
                        masteryCounts.hardCount to palette.masteryHard,
                        masteryCounts.unseenCount to palette.masteryUnseen
                    ).forEach { (count, dotColor) ->
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(2.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(6.dp)
                                    .clip(CircleShape)
                                    .background(dotColor)
                            )
                            Text(
                                text = "$count",
                                fontSize = 10.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = palette.textSecondary
                            )
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(6.dp))

            // Bar Distribusi Penguasaan Anki
            MasteryBar(counts = masteryCounts, height = 16)

            Spacer(modifier = Modifier.height(12.dp))

            // Action row: Tombol Kiri [◀ Belajar] dan Kanan [Tes ▶]
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                // Tombol Kiri: Belajar
                Button(
                    onClick = onLearnClick,
                    shape = RoundedCornerShape(10.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = palette.primary.copy(alpha = 0.12f),
                        contentColor = palette.textPrimary
                    ),
                    modifier = Modifier
                        .weight(1f)
                        .bounce()
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                        contentDescription = "Belajar",
                        tint = palette.primary,
                        modifier = Modifier.padding(end = 4.dp)
                    )
                    Text(
                        text = "Belajar",
                        style = MaterialTheme.typography.labelLarge,
                        color = palette.textPrimary
                    )
                }

                Spacer(modifier = Modifier.width(12.dp))

                // Tombol Kanan: Tes
                Button(
                    onClick = { onTestClick?.invoke() },
                    enabled = onTestClick != null,
                    shape = RoundedCornerShape(10.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = palette.primary,
                        contentColor = palette.onPrimary
                    ),
                    modifier = Modifier
                        .weight(1f)
                        .bounce()
                ) {
                    Text(
                        text = "Tes",
                        style = MaterialTheme.typography.labelLarge,
                        color = palette.onPrimary
                    )
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.ArrowForward,
                        contentDescription = "Tes",
                        tint = palette.onPrimary,
                        modifier = Modifier.padding(start = 4.dp)
                    )
                }
            }
        }
    }
}
