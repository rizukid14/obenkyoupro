package com.obenkyou.pro.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Cancel
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.ChevronRight
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.KeyboardArrowUp
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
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
 * - Collapsed: Tombol mengambang semi-transparan di tengah bawah layar tes.
 * - Expanded: Modal Bottom Sheet penuh dan bersih yang membentang naik hingga tepat di bawah header.
 * - Descending Order: Soal terbaru (#N) berada di paling atas, sedangkan soal #1 berada di paling bawah.
 * - Interaktif: Ketuk kartu soal untuk langsung membuka detail materi kanji.
 */
private fun formatShortMeaning(text: String, maxItems: Int = 1): String {
    if (text.isBlank()) return text
    val parts = text.split(",", "、", ";", "/").map { it.trim() }.filter { it.isNotEmpty() }
    return if (parts.size > maxItems) {
        parts.take(maxItems).joinToString(", ")
    } else {
        text.trim()
    }
}

@OptIn(ExperimentalMaterial3Api::class)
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
    // Tampilan tombol semi-transparan mengambang yang bersih & selaras tema
    val translucentBg = palette.surface.copy(alpha = 0.88f)
    val subtleBorder = statusColor.copy(alpha = 0.38f)

    // Mode Collapsed: Tombol kecil transparan & mengambang di tengah bawah
    Box(
        modifier = modifier.fillMaxWidth(),
        contentAlignment = Alignment.Center
    ) {
        Surface(
            modifier = Modifier
                .widthIn(max = 350.dp)
                .shadow(2.dp, RoundedCornerShape(16.dp))
                .clip(RoundedCornerShape(16.dp))
                .clickable { isExpanded = true },
            shape = RoundedCornerShape(16.dp),
            color = translucentBg,
            border = BorderStroke(1.dp, subtleBorder)
        ) {
            Row(
                modifier = Modifier.padding(horizontal = 12.dp, vertical = 7.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                // Ikon status kecil
                Icon(
                    imageVector = if (isLastCorrect) Icons.Default.CheckCircle else Icons.Default.Cancel,
                    contentDescription = null,
                    tint = statusColor,
                    modifier = Modifier.size(15.dp)
                )

                // Kotak kanji terakhir yang bisa diklik langsung
                Box(
                    modifier = Modifier
                        .size(24.dp)
                        .clip(RoundedCornerShape(6.dp))
                        .background(palette.surface)
                        .border(1.dp, statusColor.copy(alpha = 0.5f), RoundedCornerShape(6.dp))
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
                        fontSize = 11.5.sp,
                        fontWeight = FontWeight.Bold,
                        color = palette.textPrimary
                    )
                } else {
                    Row(
                        modifier = Modifier.weight(1f, fill = false),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "Salah: ",
                            fontSize = 11.5.sp,
                            fontWeight = FontWeight.Bold,
                            color = statusColor
                        )
                        val shortSelected = formatShortMeaning(lastItem.selectedAnswer.orEmpty(), 1)
                        val shortCorrect = formatShortMeaning(lastItem.correctAnswer, 1)
                        if (shortSelected.isNotBlank()) {
                            Text(
                                text = "$shortSelected → ",
                                fontSize = 11.sp,
                                color = palette.textSecondary,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                        Text(
                            text = shortCorrect,
                            fontSize = 11.5.sp,
                            fontWeight = FontWeight.Bold,
                            color = palette.masteryMastered,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }

                // Badge & Chevron Buka Histori
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(8.dp))
                        .background(palette.surfaceVariant.copy(alpha = 0.7f))
                        .padding(horizontal = 7.dp, vertical = 3.dp)
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(
                            text = "Histori (${testedItems.size})",
                            fontSize = 10.5.sp,
                            fontWeight = FontWeight.Bold,
                            color = palette.textSecondary
                        )
                        Spacer(modifier = Modifier.width(3.dp))
                        Icon(
                            imageVector = Icons.Default.KeyboardArrowUp,
                            contentDescription = "Buka Histori",
                            tint = palette.textSecondary,
                            modifier = Modifier.size(14.dp)
                        )
                    }
                }
            }
        }
    }

    // Mode Terbuka: Modal Bottom Sheet yang Bersih, Naik Sampai Sebelum Header
    if (isExpanded) {
        val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)

        ModalBottomSheet(
            onDismissRequest = { isExpanded = false },
            sheetState = sheetState,
            containerColor = palette.surface,
            shape = RoundedCornerShape(topStart = 24.dp, topEnd = 24.dp),
            dragHandle = {
                Box(
                    modifier = Modifier
                        .padding(vertical = 12.dp)
                        .width(42.dp)
                        .height(4.dp)
                        .clip(RoundedCornerShape(2.dp))
                        .background(palette.outline)
                )
            }
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .fillMaxHeight(0.88f)
                    .padding(horizontal = 16.dp)
            ) {
                // Header Sheet
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(bottom = 12.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Box(
                            modifier = Modifier
                                .size(36.dp)
                                .clip(CircleShape)
                                .background(palette.primary.copy(alpha = 0.12f)),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Default.History,
                                contentDescription = null,
                                tint = palette.primary,
                                modifier = Modifier.size(20.dp)
                            )
                        }
                        Spacer(modifier = Modifier.width(10.dp))
                        Column {
                            Text(
                                text = "Histori Soal Sesi Ini",
                                fontSize = 16.sp,
                                fontWeight = FontWeight.Bold,
                                color = palette.textPrimary
                            )
                            Text(
                                text = "${testedItems.size} soal telah diuji • Terbaru paling atas",
                                fontSize = 11.5.sp,
                                color = palette.textSecondary
                            )
                        }
                    }

                    // Tombol Tutup
                    Surface(
                        shape = RoundedCornerShape(20.dp),
                        color = palette.surfaceVariant,
                        border = BorderStroke(1.dp, palette.outline.copy(alpha = 0.5f)),
                        modifier = Modifier
                            .clip(RoundedCornerShape(20.dp))
                            .clickable { isExpanded = false }
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                imageVector = Icons.Default.Close,
                                contentDescription = "Tutup",
                                tint = palette.textSecondary,
                                modifier = Modifier.size(14.dp)
                            )
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(
                                text = "Tutup",
                                fontSize = 12.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = palette.textSecondary
                            )
                        }
                    }
                }

                // Baris Ringkasan Cepat
                val correctCount = testedItems.count { it.wasCorrect }
                val wrongCount = testedItems.size - correctCount
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(bottom = 14.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .clip(RoundedCornerShape(10.dp))
                            .background(palette.masteryMastered.copy(alpha = 0.12f))
                            .border(BorderStroke(1.dp, palette.masteryMastered.copy(alpha = 0.35f)), RoundedCornerShape(10.dp))
                            .padding(vertical = 7.dp, horizontal = 12.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = "✓ $correctCount Benar",
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold,
                            color = palette.masteryMastered
                        )
                    }
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .clip(RoundedCornerShape(10.dp))
                            .background(palette.masteryHard.copy(alpha = 0.12f))
                            .border(BorderStroke(1.dp, palette.masteryHard.copy(alpha = 0.35f)), RoundedCornerShape(10.dp))
                            .padding(vertical = 7.dp, horizontal = 12.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = "✗ $wrongCount Salah",
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold,
                            color = palette.masteryHard
                        )
                    }
                }

                // List Riwayat Soal (DESCENDING: Soal terbaru paling atas, #1 paling bawah)
                val reversedHistory = remember(testedItems) {
                    testedItems.mapIndexed { idx, item -> (idx + 1) to item }.reversed()
                }

                LazyColumn(
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f),
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                    contentPadding = PaddingValues(bottom = 28.dp)
                ) {
                    items(
                        items = reversedHistory,
                        key = { (number, item) -> "${number}_${item.itemId}" }
                    ) { (number, item) ->
                        val kanjiEntity = allKanjiMap[item.displayName]
                        val rowColor = if (item.wasCorrect) palette.masteryMastered else palette.masteryHard
                        val rowBg = rowColor.copy(alpha = 0.08f)
                        val rowBorder = rowColor.copy(alpha = 0.32f)

                        Surface(
                            shape = RoundedCornerShape(14.dp),
                            color = rowBg,
                            border = BorderStroke(1.dp, rowBorder),
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(14.dp))
                                .clickable {
                                    isExpanded = false
                                    onKanjiClick(item.displayName)
                                }
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(10.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                // Nomor Soal (misal #4, #3, #2, #1)
                                Text(
                                    text = "#$number",
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = palette.textSecondary,
                                    modifier = Modifier.width(32.dp)
                                )

                                // Kotak Kanji Benar / Salah (Bisa Diklik Langsung untuk Belajar Detail)
                                Box(
                                    modifier = Modifier
                                        .size(48.dp)
                                        .clip(RoundedCornerShape(10.dp))
                                        .background(palette.surface)
                                        .border(1.5.dp, rowColor, RoundedCornerShape(10.dp))
                                        .bounceClick {
                                            isExpanded = false
                                            onKanjiClick(item.displayName)
                                        },
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text(
                                        text = item.displayName,
                                        fontSize = 24.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = rowColor
                                    )
                                }

                                Spacer(modifier = Modifier.width(12.dp))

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
                                            fontSize = 12.sp,
                                            fontWeight = FontWeight.Bold,
                                            color = rowColor
                                        )
                                        if (!item.wasCorrect && !item.selectedAnswer.isNullOrBlank()) {
                                            val shortSelected = formatShortMeaning(item.selectedAnswer, 2)
                                            Text(
                                                text = " (Pilih: $shortSelected)",
                                                fontSize = 11.sp,
                                                color = palette.textSecondary,
                                                maxLines = 1,
                                                overflow = TextOverflow.Ellipsis
                                            )
                                        }
                                    }

                                    Spacer(modifier = Modifier.height(3.dp))

                                    // Bacaan KUN / ON
                                    val onKunText = buildString {
                                        if (!kanjiEntity?.onyomi.isNullOrBlank()) append("ON: ${kanjiEntity?.onyomi} ")
                                        if (!kanjiEntity?.kunyomi.isNullOrBlank()) append("KUN: ${kanjiEntity?.kunyomi}")
                                    }.ifBlank { item.subtext }

                                    if (onKunText.isNotBlank()) {
                                        Text(
                                            text = onKunText,
                                            fontSize = 11.sp,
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
                                            fontSize = 10.5.sp,
                                            color = palette.textSecondary,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                    }
                                }

                                // Indikator panah klik detail
                                Icon(
                                    imageVector = Icons.Default.ChevronRight,
                                    contentDescription = "Detail",
                                    tint = palette.textSecondary,
                                    modifier = Modifier.size(18.dp)
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}
