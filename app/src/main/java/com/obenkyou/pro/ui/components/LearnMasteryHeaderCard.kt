package com.obenkyou.pro.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Analytics
import androidx.compose.material.icons.outlined.Info
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.obenkyou.pro.domain.engine.MasteryColorMapper
import com.obenkyou.pro.ui.theme.LocalObenkyouPalette

import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.combinedClickable
import androidx.compose.material3.Surface
import androidx.compose.ui.text.style.TextAlign

@OptIn(ExperimentalFoundationApi::class)
@Composable
fun LearnMasteryHeaderCard(
    title: String,
    counts: MasteryColorMapper.MasteryCounts,
    modifier: Modifier = Modifier
) {
    val palette = LocalObenkyouPalette.current
    var showInfoDialog by remember { mutableStateOf(false) }

    Card(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.cardColors(containerColor = palette.surfaceVariant),
        border = BorderStroke(1.dp, palette.outline.copy(alpha = 0.5f))
    ) {
        Column(modifier = Modifier.padding(10.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                // Sisi Kiri: Judul dan Tombol Info (anti-squeeze: text diberi weight fill=false)
                Row(
                    modifier = Modifier.weight(1f),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = Icons.Default.Analytics,
                        contentDescription = null,
                        tint = palette.primary,
                        modifier = Modifier.size(14.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = title,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold,
                        color = palette.textPrimary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.weight(1f, fill = false)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    // Tombol (i) yang mendukung tap DAN tap-and-hold (long click)
                    Box(
                        modifier = Modifier
                            .size(22.dp)
                            .clip(CircleShape)
                            .background(palette.primary.copy(alpha = 0.12f))
                            .combinedClickable(
                                onClick = { showInfoDialog = true },
                                onLongClick = { showInfoDialog = true }
                            ),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.Info,
                            contentDescription = "Detail Info Penguasaan (Ketuk atau tahan untuk info)",
                            tint = palette.primary,
                            modifier = Modifier.size(13.dp)
                        )
                    }
                }

                Spacer(modifier = Modifier.width(8.dp))

                // Sisi Kanan: Tingkat Penguasaan & Jumlah Diuji (Tertata vertikal agar tidak gepeng atau overflow)
                Column(
                    horizontalAlignment = Alignment.End,
                    verticalArrangement = Arrangement.Center
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(3.dp)
                    ) {
                        Text(
                            text = "Kuasai",
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Medium,
                            color = palette.textSecondary
                        )
                        Text(
                            text = counts.progressFormatted,
                            fontSize = 13.sp,
                            fontWeight = FontWeight.ExtraBold,
                            color = palette.primary
                        )
                    }
                    Spacer(modifier = Modifier.height(2.dp))
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(5.dp))
                            .background(palette.surface)
                            .padding(horizontal = 6.dp, vertical = 2.dp)
                    ) {
                        Text(
                            text = "${counts.activeLearningCount}/${counts.totalCount} Diuji",
                            fontSize = 10.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = palette.textSecondary
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(6.dp))
            MasteryBar(counts = counts, height = 8)
            Spacer(modifier = Modifier.height(6.dp))
            MasteryCountsRow(counts = counts, compact = true)
        }
    }

    if (showInfoDialog) {
        AlertDialog(
            onDismissRequest = { showInfoDialog = false },
            icon = {
                Icon(
                    imageVector = Icons.Outlined.Info,
                    contentDescription = null,
                    tint = palette.primary,
                    modifier = Modifier.size(28.dp)
                )
            },
            title = {
                Text(
                    text = "Panduan Status Penguasaan",
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Bold,
                    color = palette.textPrimary,
                    textAlign = TextAlign.Center
                )
            },
            text = {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .verticalScroll(rememberScrollState()),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    // Penjelasan Persentase Penguasaan
                    Surface(
                        shape = RoundedCornerShape(10.dp),
                        color = palette.primary.copy(alpha = 0.08f),
                        border = BorderStroke(1.dp, palette.primary.copy(alpha = 0.25f)),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(modifier = Modifier.padding(10.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = "Tingkat Penguasaan",
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = palette.primary
                                )
                                Text(
                                    text = counts.progressFormatted,
                                    fontSize = 15.sp,
                                    fontWeight = FontWeight.ExtraBold,
                                    color = palette.primary
                                )
                            }
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = "Bukan hanya materi yang sudah mahir, melainkan skor agregat gabungan dari materi Mahir (100%), Lancar (70%), dan Sedang Belajar (40%) yang dihitung proporsional dari peluruhan bobot hasil tes kamu.",
                                fontSize = 11.sp,
                                color = palette.textPrimary,
                                lineHeight = 15.sp
                            )
                        }
                    }

                    // Penjelasan Item Diuji
                    Surface(
                        shape = RoundedCornerShape(10.dp),
                        color = palette.surfaceVariant,
                        border = BorderStroke(1.dp, palette.outline.copy(alpha = 0.35f)),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(modifier = Modifier.padding(10.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = "Materi Telah Diuji",
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = palette.textPrimary
                                )
                                Text(
                                    text = "${counts.activeLearningCount} / ${counts.totalCount}",
                                    fontSize = 12.5.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = palette.textSecondary
                                )
                            }
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = "Jumlah materi dalam level ini yang sudah pernah kamu jawab setidaknya 1 kali dalam sesi tes.",
                                fontSize = 11.sp,
                                color = palette.textSecondary,
                                lineHeight = 15.sp
                            )
                        }
                    }

                    HorizontalDivider(color = palette.outline.copy(alpha = 0.3f))

                    // Rincian Distribusi Kategori
                    Text(
                        text = "Rincian Kategori Penguasaan:",
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold,
                        color = palette.textPrimary
                    )

                    MasteryDetailRow(
                        color = palette.masteryMastered,
                        label = "Sudah Mahir (Bobot < 20)",
                        count = counts.masteredCount
                    )
                    MasteryDetailRow(
                        color = palette.masteryGood,
                        label = "Cukup Lancar (Bobot 20 - 49)",
                        count = counts.goodCount
                    )
                    MasteryDetailRow(
                        color = palette.masteryReview,
                        label = "Sedang Belajar (Bobot 50 - 79)",
                        count = counts.reviewCount
                    )
                    MasteryDetailRow(
                        color = palette.masteryHard,
                        label = "Sulit / Pernah Salah (Bobot ≥ 80)",
                        count = counts.hardCount
                    )
                    MasteryDetailRow(
                        color = palette.masteryEmpty,
                        label = "Belum Pernah Diuji",
                        count = counts.unseenCount
                    )
                }
            },
            confirmButton = {
                Button(
                    onClick = { showInfoDialog = false },
                    colors = ButtonDefaults.buttonColors(containerColor = palette.primary),
                    shape = RoundedCornerShape(8.dp)
                ) {
                    Text("Mengerti", fontWeight = FontWeight.Bold, color = palette.onPrimary)
                }
            },
            containerColor = palette.surface,
            shape = RoundedCornerShape(16.dp)
        )
    }
}

@Composable
private fun MasteryDetailRow(
    color: androidx.compose.ui.graphics.Color,
    label: String,
    count: Int
) {
    val palette = LocalObenkyouPalette.current
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Box(
                modifier = Modifier
                    .size(8.dp)
                    .clip(CircleShape)
                    .background(color)
            )
            Spacer(modifier = Modifier.width(6.dp))
            Text(
                text = label,
                fontSize = 11.sp,
                color = palette.textPrimary
            )
        }
        Text(
            text = "$count item",
            fontSize = 11.sp,
            fontWeight = FontWeight.Bold,
            color = palette.textSecondary
        )
    }
}
