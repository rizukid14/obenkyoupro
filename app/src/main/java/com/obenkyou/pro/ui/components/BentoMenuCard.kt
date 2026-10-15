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
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Text
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.obenkyou.pro.domain.engine.MasteryColorMapper
import com.obenkyou.pro.ui.theme.LocalObenkyouPalette

/**
 * Kartu Bento-Grid modern untuk Menu Utama Obenkyou Reborn,
 * menggabungkan estetika tipografi kaligrafi Jepang ala KanaDojo & Monkeytype
 * dengan kontrol fungsional klasik [ ◀ Belajar ] dan [ Tes ▶ ].
 */
@Composable
fun BentoMenuCard(
    titleJa: String,
    titleId: String,
    subtitle: String,
    watermarkChar: String,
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
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = palette.surface),
        border = BorderStroke(1.dp, palette.outline),
        elevation = CardDefaults.cardElevation(defaultElevation = 0.dp)
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(20.dp))
        ) {
            // Watermark Kanji Otentik di pojok kanan belakang
            Text(
                text = watermarkChar,
                fontSize = 76.sp,
                fontWeight = FontWeight.Black,
                color = palette.kanjiWatermark,
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .offset(x = 6.dp, y = (-8).dp)
            )

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp)
            ) {
                // Baris Atas: Judul Bilingual + Badge Total Item
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text(
                                text = titleJa,
                                fontSize = 20.sp,
                                fontWeight = FontWeight.ExtraBold,
                                color = palette.primary
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = titleId,
                                fontSize = 16.sp,
                                fontWeight = FontWeight.Bold,
                                color = palette.textPrimary
                            )
                        }
                        Text(
                            text = subtitle,
                            fontSize = 12.sp,
                            color = palette.textSecondary
                        )
                    }

                    // Badge Kapsul Total Item
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(20.dp))
                            .background(palette.surfaceVariant)
                            .padding(horizontal = 10.dp, vertical = 4.dp)
                    ) {
                        Text(
                            text = "${masteryCounts.totalCount} item",
                            fontSize = 11.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = palette.textSecondary
                        )
                    }
                }

                Spacer(modifier = Modifier.height(10.dp))

                val percentProgress = masteryCounts.progressFormatted
                val activeLearning = masteryCounts.activeLearningCount

                // Label Fungsional Jumlah Karakter Dikuasai & Pembagian Warna
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        val indicatorColor = if (masteryCounts.masteredCount > 0) {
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
                            text = if (masteryCounts.masteredCount > 0) {
                                "Dikuasai: ${masteryCounts.masteredCount} / ${masteryCounts.totalCount}"
                            } else if (activeLearning > 0) {
                                "Dipelajari: $activeLearning / ${masteryCounts.totalCount}"
                            } else {
                                "Dikuasai: 0 / ${masteryCounts.totalCount}"
                            },
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold,
                            color = palette.textPrimary
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(
                            text = "($percentProgress)",
                            fontSize = 11.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = if (masteryCounts.masteredCount > 0) palette.masteryMastered else if (activeLearning > 0) palette.primary else palette.textSecondary
                        )
                    }

                    // Ringkasan Pembagian Warna: Hijau, Kuning, Oranye, Merah, Abu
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

                // Bar Distribusi Penguasaan 5-Warna
                MasteryBar(counts = masteryCounts, height = 14)

                Spacer(modifier = Modifier.height(12.dp))

                // Baris Tombol Aksi Split Modern
                val learnInteractionSource = remember { MutableInteractionSource() }
                val testInteractionSource = remember { MutableInteractionSource() }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    // Tombol Kiri: Belajar (Subtle Outlined Pill)
                    Button(
                        onClick = onLearnClick,
                        interactionSource = learnInteractionSource,
                        modifier = Modifier
                            .weight(1f)
                            .height(42.dp)
                            .bounce(interactionSource = learnInteractionSource, scaleDown = 0.96f),
                        shape = RoundedCornerShape(12.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = palette.surfaceVariant,
                            contentColor = palette.textPrimary
                        ),
                        border = BorderStroke(1.dp, palette.outline),
                        elevation = ButtonDefaults.buttonElevation(defaultElevation = 0.dp)
                    ) {
                        Text(
                            text = "◀  Belajar",
                            fontSize = 13.sp,
                            fontWeight = FontWeight.SemiBold
                        )
                    }

                    // Tombol Kanan: Tes (Filled Primary Pill dengan aksen tegas)
                    if (onTestClick != null) {
                        Button(
                            onClick = onTestClick,
                            interactionSource = testInteractionSource,
                            modifier = Modifier
                                .weight(1f)
                                .height(42.dp)
                                .bounce(interactionSource = testInteractionSource, scaleDown = 0.96f),
                            shape = RoundedCornerShape(12.dp),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = palette.primary,
                                contentColor = palette.onPrimary
                            ),
                            elevation = ButtonDefaults.buttonElevation(defaultElevation = 0.dp)
                        ) {
                            Text(
                                text = "Tes  ▶",
                                fontSize = 13.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                }
            }
        }
    }
}
