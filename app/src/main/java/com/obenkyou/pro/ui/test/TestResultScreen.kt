package com.obenkyou.pro.ui.test

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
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
import androidx.compose.material.icons.automirrored.filled.TrendingDown
import androidx.compose.material.icons.automirrored.filled.TrendingUp
import androidx.compose.material.icons.filled.Celebration
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Save
import androidx.compose.material.icons.filled.SwapHoriz
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.obenkyou.pro.domain.engine.MasteryColorMapper
import com.obenkyou.pro.ui.components.ColoredDot
import com.obenkyou.pro.ui.components.bounce
import com.obenkyou.pro.ui.components.masteryColorForWeight
import com.obenkyou.pro.ui.theme.LocalObenkyouPalette

/**
 * Layar hasil sesi tes: skor, akurasi, rincian perubahan bobot statistik adaptif per-item,
 * dan aksi ulangi/selesai dengan konfirmasi penyimpanan progres ke database Room.
 */
@Composable
fun TestResultScreen(
    title: String,
    score: Int,
    errors: Int,
    total: Int,
    testedItems: List<TestedItemResult> = emptyList(),
    onRestart: () -> Unit,
    onFinish: () -> Unit,
    onItemClick: ((String) -> Unit)? = null
) {
    val palette = LocalObenkyouPalette.current
    val answered = score + errors
    val accuracy = if (answered > 0) score * 100 / answered else 0
    val xpEarned = score * 10

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(20.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Spacer(modifier = Modifier.height(12.dp))

        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Icon(
                imageVector = Icons.Filled.Celebration,
                contentDescription = null,
                tint = Color(0xFFFFB300),
                modifier = Modifier.size(22.dp)
            )
            Text(
                text = "Sesi Tes Selesai",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                color = palette.textSecondary
            )
        }
        Spacer(modifier = Modifier.height(4.dp))
        Text(
            text = title,
            style = MaterialTheme.typography.bodyMedium,
            color = palette.textSecondary,
            textAlign = TextAlign.Center
        )

        Spacer(modifier = Modifier.height(16.dp))

        Text(
            text = "$score / $total",
            fontSize = 44.sp,
            fontWeight = FontWeight.Bold,
            color = palette.primary
        )
        Spacer(modifier = Modifier.height(6.dp))
        Text(
            text = "Akurasi $accuracy%",
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.Bold,
            color = if (accuracy >= 70) palette.masteryMastered else palette.masteryHard
        )
        Spacer(modifier = Modifier.height(2.dp))
        Text(
            text = "$errors salah dari $answered soal",
            style = MaterialTheme.typography.bodyMedium,
            color = palette.textSecondary
        )

        Spacer(modifier = Modifier.height(16.dp))

        // Badge Konfirmasi Penyimpanan Progres
        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(14.dp),
            colors = CardDefaults.cardColors(containerColor = palette.surfaceVariant),
            border = BorderStroke(1.dp, palette.outline)
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(14.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(
                    imageVector = Icons.Default.CheckCircle,
                    contentDescription = null,
                    tint = palette.masteryMastered,
                    modifier = Modifier.size(24.dp)
                )
                Spacer(modifier = Modifier.width(10.dp))
                Column {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Save,
                            contentDescription = null,
                            tint = palette.primary,
                            modifier = Modifier.size(15.dp)
                        )
                        Text(
                            text = "Progres & +$xpEarned XP Tersimpan",
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Bold,
                            color = palette.textPrimary
                        )
                    }
                    Text(
                        text = "Statistik bobot adaptif item tes diperbarui langsung di database lokal.",
                        fontSize = 11.sp,
                        color = palette.textSecondary
                    )
                }
            }
        }

        // Section Rincian Perubahan State Data / Bobot Statistik
        if (testedItems.isNotEmpty()) {
            Spacer(modifier = Modifier.height(20.dp))

            val correctItems = testedItems.count { it.wasCorrect }
            val wrongItems = testedItems.count { !it.wasCorrect }

            Column(modifier = Modifier.fillMaxWidth()) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text(
                            text = "Perubahan Bobot Statistik",
                            fontSize = 15.sp,
                            fontWeight = FontWeight.Bold,
                            color = palette.textPrimary
                        )
                        Text(
                            text = "Item yang bobotnya turun memiliki penguasaan lebih tinggi",
                            fontSize = 11.sp,
                            color = palette.textSecondary
                        )
                    }

                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(12.dp))
                            .background(palette.surfaceVariant)
                            .padding(horizontal = 8.dp, vertical = 4.dp)
                    ) {
                        Text(
                            text = "${testedItems.size} Item",
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            color = palette.textSecondary
                        )
                    }
                }

                Spacer(modifier = Modifier.height(8.dp))

                // Baris Ringkasan Peningkatan vs Penurunan Bobot
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    // Bobot Turun (Benar -> Mahir)
                    Card(
                        modifier = Modifier.weight(1f),
                        shape = RoundedCornerShape(10.dp),
                        colors = CardDefaults.cardColors(containerColor = palette.masteryMastered.copy(alpha = 0.1f)),
                        border = BorderStroke(1.dp, palette.masteryMastered.copy(alpha = 0.3f))
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Filled.TrendingDown,
                                contentDescription = null,
                                tint = palette.masteryMastered,
                                modifier = Modifier.size(16.dp)
                            )
                            Column {
                                Text(
                                    text = "$correctItems Item",
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = palette.masteryMastered
                                )
                                Text(
                                    text = "Bobot turun (Meningkat)",
                                    fontSize = 9.5.sp,
                                    color = palette.textSecondary
                                )
                            }
                        }
                    }

                    // Bobot Naik (Salah -> Perlu Review)
                    Card(
                        modifier = Modifier.weight(1f),
                        shape = RoundedCornerShape(10.dp),
                        colors = CardDefaults.cardColors(containerColor = if (wrongItems > 0) palette.masteryHard.copy(alpha = 0.1f) else palette.surfaceVariant),
                        border = BorderStroke(1.dp, if (wrongItems > 0) palette.masteryHard.copy(alpha = 0.3f) else palette.outline)
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Filled.TrendingUp,
                                contentDescription = null,
                                tint = if (wrongItems > 0) palette.masteryHard else palette.textSecondary,
                                modifier = Modifier.size(16.dp)
                            )
                            Column {
                                Text(
                                    text = "$wrongItems Item",
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = if (wrongItems > 0) palette.masteryHard else palette.textSecondary
                                )
                                Text(
                                    text = "Bobot naik (Perlu latihan)",
                                    fontSize = 9.5.sp,
                                    color = palette.textSecondary
                                )
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(10.dp))

                // List Kartu Item yang Diuji
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    testedItems.forEach { item ->
                        val weightDiff = item.newWeight - item.oldWeight
                        val isImproved = weightDiff < 0
                        val oldColor = masteryColorForWeight(item.oldWeight)
                        val newColor = masteryColorForWeight(item.newWeight)
                        val oldLabel = MasteryColorMapper.getLabelForWeight(item.oldWeight)
                        val newLabel = MasteryColorMapper.getLabelForWeight(item.newWeight)

                        Card(
                            modifier = Modifier
                                .fillMaxWidth()
                                .then(
                                    if (onItemClick != null) {
                                        Modifier.clickable { onItemClick(item.itemId) }
                                    } else Modifier
                                ),
                            shape = RoundedCornerShape(12.dp),
                            colors = CardDefaults.cardColors(containerColor = palette.surface),
                            border = BorderStroke(1.dp, palette.outline)
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(12.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                // Karakter Utama
                                Box(
                                    modifier = Modifier
                                        .size(44.dp)
                                        .clip(RoundedCornerShape(8.dp))
                                        .background(palette.surfaceVariant),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text(
                                        text = item.displayName,
                                        fontSize = if (item.displayName.length <= 2) 22.sp else 16.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = palette.textPrimary,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }

                                Spacer(modifier = Modifier.width(12.dp))

                                // Informasi Subteks & Status
                                Column(modifier = Modifier.weight(1f)) {
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        Text(
                                            text = item.displayName,
                                            fontWeight = FontWeight.Bold,
                                            fontSize = 14.sp,
                                            color = palette.textPrimary
                                        )
                                        Spacer(modifier = Modifier.width(6.dp))
                                        if (item.wasCorrect) {
                                            Box(
                                                modifier = Modifier
                                                    .clip(RoundedCornerShape(4.dp))
                                                    .background(palette.masteryMastered.copy(alpha = 0.15f))
                                                    .padding(horizontal = 5.dp, vertical = 2.dp)
                                            ) {
                                                Row(verticalAlignment = Alignment.CenterVertically) {
                                                    Icon(
                                                        imageVector = Icons.Filled.CheckCircle,
                                                        contentDescription = null,
                                                        tint = palette.masteryMastered,
                                                        modifier = Modifier.size(11.dp)
                                                    )
                                                    Spacer(modifier = Modifier.width(3.dp))
                                                    Text(
                                                        text = "Benar",
                                                        fontSize = 10.sp,
                                                        fontWeight = FontWeight.Bold,
                                                        color = palette.masteryMastered
                                                    )
                                                }
                                            }
                                        } else {
                                            Box(
                                                modifier = Modifier
                                                    .clip(RoundedCornerShape(4.dp))
                                                    .background(palette.masteryHard.copy(alpha = 0.15f))
                                                    .padding(horizontal = 5.dp, vertical = 2.dp)
                                            ) {
                                                Row(verticalAlignment = Alignment.CenterVertically) {
                                                    Icon(
                                                        imageVector = Icons.Filled.Close,
                                                        contentDescription = null,
                                                        tint = palette.masteryHard,
                                                        modifier = Modifier.size(11.dp)
                                                    )
                                                    Spacer(modifier = Modifier.width(3.dp))
                                                    Text(
                                                        text = "Salah",
                                                        fontSize = 10.sp,
                                                        fontWeight = FontWeight.Bold,
                                                        color = palette.masteryHard
                                                    )
                                                }
                                            }
                                        }
                                    }

                                    if (item.subtext.isNotBlank()) {
                                        Text(
                                            text = item.subtext,
                                            fontSize = 11.5.sp,
                                            color = palette.textSecondary,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                    }

                                    Spacer(modifier = Modifier.height(4.dp))

                                    // Baris Transisi Status Penguasaan
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                                    ) {
                                        Box(
                                            modifier = Modifier
                                                .size(7.dp)
                                                .clip(CircleShape)
                                                .background(oldColor)
                                        )
                                        Text(
                                            text = oldLabel,
                                            fontSize = 10.sp,
                                            color = palette.textSecondary
                                        )
                                        Icon(
                                            imageVector = Icons.Default.SwapHoriz,
                                            contentDescription = null,
                                            tint = palette.textSecondary,
                                            modifier = Modifier.size(12.dp)
                                        )
                                        Box(
                                            modifier = Modifier
                                                .size(7.dp)
                                                .clip(CircleShape)
                                                .background(newColor)
                                        )
                                        Text(
                                            text = newLabel,
                                            fontSize = 10.sp,
                                            fontWeight = FontWeight.SemiBold,
                                            color = newColor
                                        )
                                    }
                                }

                                Spacer(modifier = Modifier.width(8.dp))

                                // Angka Perubahan Bobot (e.g. 100 → 63 (-37))
                                Column(horizontalAlignment = Alignment.End) {
                                    Text(
                                        text = "${item.oldWeight} → ${item.newWeight}",
                                        fontSize = 12.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = palette.textPrimary
                                    )
                                    Text(
                                        text = if (weightDiff <= 0) "$weightDiff" else "+$weightDiff",
                                        fontSize = 11.sp,
                                        fontWeight = FontWeight.ExtraBold,
                                        color = if (isImproved) palette.masteryMastered else palette.masteryHard
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(24.dp))

        Button(
            onClick = onRestart,
            modifier = Modifier.fillMaxWidth().bounce(),
            shape = RoundedCornerShape(12.dp),
            colors = ButtonDefaults.buttonColors(
                containerColor = palette.primary,
                contentColor = palette.onPrimary
            )
        ) {
            Text("Ulangi Sesi", fontWeight = FontWeight.Bold)
        }
        Spacer(modifier = Modifier.height(10.dp))
        OutlinedButton(
            onClick = onFinish,
            modifier = Modifier.fillMaxWidth().bounce(),
            shape = RoundedCornerShape(12.dp),
            border = BorderStroke(1.dp, palette.outline),
            colors = ButtonDefaults.outlinedButtonColors(
                contentColor = palette.textPrimary
            )
        ) {
            Text("Selesai", fontWeight = FontWeight.Bold)
        }
        Spacer(modifier = Modifier.height(16.dp))
    }
}
