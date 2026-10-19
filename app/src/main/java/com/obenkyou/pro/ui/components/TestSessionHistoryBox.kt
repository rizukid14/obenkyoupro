package com.obenkyou.pro.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Cancel
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.ChevronRight
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material.icons.filled.KeyboardArrowUp
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.obenkyou.pro.data.entity.KanjiEntity
import com.obenkyou.pro.ui.test.TestedItemResult
import com.obenkyou.pro.ui.theme.LocalObenkyouPalette

/**
 * TestSessionHistoryBox:
 * Kotak kecil collapsible & expandable di tengah bawah layar tes.
 * - Collapse: Hanya menampilkan jawaban soal terakhir dengan warna background lembut (hijau/merah selaras tema).
 * - Expand: Menampilkan daftar riwayat soal urut per sesi tes lengkap dengan KUN/ON & arti.
 * - Interaktif: Setiap kotak kanji bisa diklik langsung untuk menuju ke menu belajar detail kanji.
 */
@Composable
fun TestSessionHistoryBox(
    testedItems: List<TestedItemResult>,
    allKanjiMap: Map<String, KanjiEntity>,
    onKanjiClick: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    if (testedItems.isEmpty()) return

    val palette = LocalObenkyouPalette.current
    var isExpanded by remember { mutableStateOf(false) }

    val lastItem = testedItems.last()
    val isLastCorrect = lastItem.wasCorrect

    val statusColor = if (isLastCorrect) palette.masteryMastered else palette.masteryHard
    val softBgColor = statusColor.copy(alpha = 0.12f)
    val softBorderColor = statusColor.copy(alpha = 0.38f)

    Column(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 14.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        // Mode Terbuka (Expanded): Menampilkan daftar riwayat soal urut per sesi
        AnimatedVisibility(
            visible = isExpanded,
            enter = expandVertically(expandFrom = Alignment.Bottom) + fadeIn(),
            exit = shrinkVertically(shrinkTowards = Alignment.Bottom) + fadeOut()
        ) {
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 6.dp)
                    .shadow(8.dp, RoundedCornerShape(16.dp)),
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = palette.surface),
                border = BorderStroke(1.dp, palette.outline.copy(alpha = 0.45f))
            ) {
                Column(modifier = Modifier.padding(12.dp)) {
                    // Header Histori Sesi
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = Icons.Default.History,
                                contentDescription = null,
                                tint = palette.primary,
                                modifier = Modifier.size(16.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Column {
                                Text(
                                    text = "Histori Soal Sesi Ini (${testedItems.size})",
                                    fontSize = 13.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = palette.textPrimary
                                )
                                Text(
                                    text = "Ketuk kotak kanji untuk membuka detail materi",
                                    fontSize = 10.sp,
                                    color = palette.textSecondary
                                )
                            }
                        }

                        // Tombol Tutup / Collapse
                        Row(
                            modifier = Modifier
                                .clip(RoundedCornerShape(8.dp))
                                .background(palette.surfaceVariant)
                                .clickable { isExpanded = false }
                                .padding(horizontal = 8.dp, vertical = 4.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "Tutup",
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold,
                                color = palette.textSecondary
                            )
                            Spacer(modifier = Modifier.width(2.dp))
                            Icon(
                                imageVector = Icons.Default.KeyboardArrowDown,
                                contentDescription = "Tutup",
                                tint = palette.textSecondary,
                                modifier = Modifier.size(16.dp)
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(10.dp))

                    // List Riwayat Soal (Maksimal tinggi 260dp agar tidak menutupi seluruh layar)
                    LazyColumn(
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(max = 260.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        itemsIndexed(testedItems) { idx, item ->
                            val kanjiEntity = allKanjiMap[item.displayName]
                            val rowColor = if (item.wasCorrect) palette.masteryMastered else palette.masteryHard
                            val rowBg = rowColor.copy(alpha = 0.10f)
                            val rowBorder = rowColor.copy(alpha = 0.35f)

                            Surface(
                                shape = RoundedCornerShape(12.dp),
                                color = rowBg,
                                border = BorderStroke(1.dp, rowBorder),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(8.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    // Nomor Soal
                                    Text(
                                        text = "#${idx + 1}",
                                        fontSize = 11.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = palette.textSecondary,
                                        modifier = Modifier.width(28.dp)
                                    )

                                    // Kotak Kanji Benar / Salah (Bisa Diklik Langsung untuk Belajar Detail)
                                    Box(
                                        modifier = Modifier
                                            .size(46.dp)
                                            .clip(RoundedCornerShape(10.dp))
                                            .background(palette.surface)
                                            .border(1.5.dp, rowColor, RoundedCornerShape(10.dp))
                                            .bounceClick { onKanjiClick(item.displayName) },
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Text(
                                            text = item.displayName,
                                            fontSize = 24.sp,
                                            fontWeight = FontWeight.Bold,
                                            color = rowColor
                                        )
                                    }

                                    Spacer(modifier = Modifier.width(10.dp))

                                    // Rincian Jawaban, ON/KUN, dan Arti
                                    Column(modifier = Modifier.weight(1f)) {
                                        Row(verticalAlignment = Alignment.CenterVertically) {
                                            Icon(
                                                imageVector = if (item.wasCorrect) Icons.Default.CheckCircle else Icons.Default.Cancel,
                                                contentDescription = null,
                                                tint = rowColor,
                                                modifier = Modifier.size(13.dp)
                                            )
                                            Spacer(modifier = Modifier.width(4.dp))
                                            Text(
                                                text = if (item.wasCorrect) "Benar" else "Salah",
                                                fontSize = 11.5.sp,
                                                fontWeight = FontWeight.Bold,
                                                color = rowColor
                                            )
                                            if (!item.wasCorrect && !item.selectedAnswer.isNullOrBlank()) {
                                                Text(
                                                    text = " (Pilih: ${item.selectedAnswer})",
                                                    fontSize = 10.5.sp,
                                                    color = palette.textSecondary,
                                                    maxLines = 1,
                                                    overflow = TextOverflow.Ellipsis
                                                )
                                            }
                                        }

                                        Spacer(modifier = Modifier.height(2.dp))

                                        // Bacaan KUN / ON
                                        val onKunText = buildString {
                                            if (!kanjiEntity?.onyomi.isNullOrBlank()) append("ON: ${kanjiEntity?.onyomi} ")
                                            if (!kanjiEntity?.kunyomi.isNullOrBlank()) append("KUN: ${kanjiEntity?.kunyomi}")
                                        }.ifBlank { item.subtext }

                                        if (onKunText.isNotBlank()) {
                                            Text(
                                                text = onKunText,
                                                fontSize = 10.5.sp,
                                                fontWeight = FontWeight.Medium,
                                                color = palette.textPrimary,
                                                maxLines = 1,
                                                overflow = TextOverflow.Ellipsis
                                            )
                                        }

                                        // Arti
                                        val meaning = kanjiEntity?.meaningId?.ifBlank { kanjiEntity.meaningEn } ?: item.subtext
                                        if (meaning.isNotBlank()) {
                                            Text(
                                                text = meaning,
                                                fontSize = 10.sp,
                                                color = palette.textSecondary,
                                                maxLines = 1,
                                                overflow = TextOverflow.Ellipsis
                                            )
                                        }
                                    }

                                    // Indikator panah klik detail
                                    Box(
                                        modifier = Modifier
                                            .size(28.dp)
                                            .clip(CircleShape)
                                            .clickable { onKanjiClick(item.displayName) },
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Icon(
                                            imageVector = Icons.Default.ChevronRight,
                                            contentDescription = "Detail",
                                            tint = palette.textSecondary,
                                            modifier = Modifier.size(16.dp)
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }

        // Mode Tertutup (Collapsed): Kotak kecil tengah bawah
        Surface(
            modifier = Modifier
                .shadow(4.dp, RoundedCornerShape(12.dp))
                .clip(RoundedCornerShape(12.dp))
                .clickable { isExpanded = !isExpanded },
            shape = RoundedCornerShape(12.dp),
            color = softBgColor,
            border = BorderStroke(1.dp, softBorderColor)
        ) {
            Row(
                modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                // Ikon status kecil
                Icon(
                    imageVector = if (isLastCorrect) Icons.Default.CheckCircle else Icons.Default.Cancel,
                    contentDescription = null,
                    tint = statusColor,
                    modifier = Modifier.size(14.dp)
                )

                // Kotak kanji terakhir yang bisa diklik langsung
                Box(
                    modifier = Modifier
                        .size(24.dp)
                        .clip(RoundedCornerShape(6.dp))
                        .background(palette.surface)
                        .border(1.dp, statusColor, RoundedCornerShape(6.dp))
                        .bounceClick { onKanjiClick(lastItem.displayName) },
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = lastItem.displayName,
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Bold,
                        color = statusColor
                    )
                }

                // Teks status soal terakhir
                if (isLastCorrect) {
                    Text(
                        text = "Soal Terakhir Benar",
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        color = palette.textPrimary
                    )
                } else {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(
                            text = "Salah: ",
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            color = statusColor
                        )
                        if (!lastItem.selectedAnswer.isNullOrBlank()) {
                            Text(
                                text = "${lastItem.selectedAnswer} → ",
                                fontSize = 11.sp,
                                color = palette.textSecondary
                            )
                        }
                        Text(
                            text = lastItem.correctAnswer,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            color = palette.masteryMastered
                        )
                    }
                }

                // Badge & Chevron Expand
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(6.dp))
                        .background(palette.surface.copy(alpha = 0.7f))
                        .padding(horizontal = 6.dp, vertical = 2.dp)
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(
                            text = "Histori (${testedItems.size})",
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Bold,
                            color = palette.textSecondary
                        )
                        Spacer(modifier = Modifier.width(2.dp))
                        Icon(
                            imageVector = if (isExpanded) Icons.Default.KeyboardArrowDown else Icons.Default.KeyboardArrowUp,
                            contentDescription = null,
                            tint = palette.textSecondary,
                            modifier = Modifier.size(14.dp)
                        )
                    }
                }
            }
        }
    }
}
