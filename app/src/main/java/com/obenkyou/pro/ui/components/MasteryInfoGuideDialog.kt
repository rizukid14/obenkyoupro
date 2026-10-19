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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Info
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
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

/**
 * Dialog informatif terpadu yang menjelaskan arti persentase penguasaan,
 * jumlah materi yang diuji, dan rincian pembagian bobot materi.
 * Dapat dipanggil dari Home Screen, Bento Card, maupun Header Belajar.
 */
@Composable
fun MasteryInfoGuideDialog(
    counts: MasteryColorMapper.MasteryCounts? = null,
    moduleTitle: String? = null,
    onDismiss: () -> Unit
) {
    val palette = LocalObenkyouPalette.current

    AlertDialog(
        onDismissRequest = onDismiss,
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
                text = if (moduleTitle != null) "Panduan Penguasaan • $moduleTitle" else "Panduan Status Penguasaan",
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
                            if (counts != null) {
                                Text(
                                    text = counts.progressFormatted,
                                    fontSize = 15.sp,
                                    fontWeight = FontWeight.ExtraBold,
                                    color = palette.primary
                                )
                            }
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
                            if (counts != null) {
                                Text(
                                    text = "${counts.activeLearningCount} / ${counts.totalCount}",
                                    fontSize = 12.5.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = palette.textSecondary
                                )
                            }
                        }
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = "Menunjukkan jumlah item materi yang sudah pernah kamu jawab setidaknya 1 kali dalam sesi kuis.",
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

                MasteryCategoryRow(
                    color = palette.masteryMastered,
                    label = "Sudah Mahir (Bobot < 20)",
                    count = counts?.masteredCount
                )
                MasteryCategoryRow(
                    color = palette.masteryGood,
                    label = "Cukup Lancar (Bobot 20 - 49)",
                    count = counts?.goodCount
                )
                MasteryCategoryRow(
                    color = palette.masteryReview,
                    label = "Sedang Belajar (Bobot 50 - 79)",
                    count = counts?.reviewCount
                )
                MasteryCategoryRow(
                    color = palette.masteryHard,
                    label = "Sulit / Pernah Salah (Bobot ≥ 80)",
                    count = counts?.hardCount
                )
                MasteryCategoryRow(
                    color = palette.masteryEmpty,
                    label = "Belum Pernah Diuji",
                    count = counts?.unseenCount
                )
            }
        },
        confirmButton = {
            Button(
                onClick = onDismiss,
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

@Composable
private fun MasteryCategoryRow(
    color: Color,
    label: String,
    count: Int? = null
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
        if (count != null) {
            Text(
                text = "$count item",
                fontSize = 11.sp,
                fontWeight = FontWeight.Bold,
                color = palette.textSecondary
            )
        }
    }
}
