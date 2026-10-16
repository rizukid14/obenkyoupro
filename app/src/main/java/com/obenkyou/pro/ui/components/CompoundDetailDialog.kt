package com.obenkyou.pro.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.obenkyou.pro.data.entity.CompoundEntity
import com.obenkyou.pro.data.entity.KanjiEntity
import com.obenkyou.pro.ui.theme.AiPurple
import com.obenkyou.pro.ui.theme.LocalObenkyouPalette

/**
 * Popup bedah kata majemuk: menampilkan bacaan & arti kata majemuk, lalu satu tombol
 * per kanji pembentuknya. Tiap kanji bisa diketuk untuk membuka halaman Detail Kanji
 * karakter tersebut, sehingga kombinasi kanji bisa ditelusuri satu per satu.
 */
@OptIn(ExperimentalLayoutApi::class)
@Composable
fun CompoundDetailDialog(
    compound: CompoundEntity,
    kanjiResolver: (String) -> KanjiEntity?,
    onOpenKanji: (String) -> Unit,
    onExplain: (() -> Unit)? = null,
    onDismiss: () -> Unit
) {
    val palette = LocalObenkyouPalette.current

    // HANYA kanji pembentuk yang muncul sebagai tombol. Hiragana/katakana (okurigana) seperti
    // pada 大きい bukan komponen kanji, jadi tidak ditampilkan dan tidak bisa diketuk — kalau
    // tetap ditampilkan, ketukannya cuma jalan ke item yang tidak ada di kamus.
    val componentKanji = compound.word
        .map { it.toString() }
        .distinct()
        .mapNotNull { char -> kanjiResolver(char)?.let { char to it } }

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = palette.surface,
        shape = RoundedCornerShape(20.dp),
        title = {
            Column {
                Text(
                    text = compound.word,
                    fontSize = 30.sp,
                    fontWeight = FontWeight.Bold,
                    color = palette.textPrimary
                )
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text = "${compound.readingKana} • ${compound.readingRomaji}",
                    fontSize = 13.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = palette.kunyomiColor
                )
                Text(
                    text = compound.meaningId.ifBlank { compound.meaningEn },
                    fontSize = 12.sp,
                    color = palette.textSecondary,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
            }
        },
        text = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState())
            ) {
                Text(
                    text = if (componentKanji.size > 1) {
                        "Ketuk kanji untuk membuka detailnya:"
                    } else {
                        "Kanji pembentuk kata ini:"
                    },
                    fontSize = 12.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = palette.textSecondary
                )
                Spacer(modifier = Modifier.height(8.dp))

                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    componentKanji.forEach { (char, kanjiData) ->
                        val shortMeaning = kanjiData.meaningId
                            .split("/")
                            .firstOrNull()
                            ?.trim()
                            .orEmpty()

                        Box(
                            modifier = Modifier
                                .widthIn(min = 68.dp, max = 104.dp)
                                .clip(RoundedCornerShape(10.dp))
                                .background(palette.surfaceVariant)
                                .border(BorderStroke(1.dp, palette.outline), RoundedCornerShape(10.dp))
                                .bounceClick { onOpenKanji(char) }
                                .padding(horizontal = 10.dp, vertical = 8.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                Text(
                                    text = char,
                                    fontSize = 24.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = palette.onyomiColor
                                )
                                Text(
                                    text = shortMeaning.ifBlank { "—" },
                                    fontSize = 10.sp,
                                    color = palette.textSecondary,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(12.dp))
                Text(
                    text = if (componentKanji.size > 1) {
                        "Setiap kanji membuka halamannya sendiri. Tombol Back menelusuri kembali " +
                            "urutan kanji yang sudah kamu buka."
                    } else {
                        "Kata ini hanya punya satu jenis kanji pembentuk, jadi tidak ada kanji lain " +
                            "yang bisa dibedah."
                    },
                    fontSize = 11.sp,
                    lineHeight = 15.sp,
                    color = palette.textSecondary
                )

                // Penjelasan logika gabungan kanji tidak bisa dihitung dari data kamus
                // (etimologi tidak ada di KANJIDIC2/JMdict/OpenJLPT), jadi ditawarkan
                // lewat Kyoben-sensei dan hanya muncul bila AI Sensei aktif.
                if (onExplain != null) {
                    Spacer(modifier = Modifier.height(12.dp))
                    Button(
                        onClick = onExplain,
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(12.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = AiPurple,
                            contentColor = Color.White
                        )
                    ) {
                        Icon(
                            imageVector = Icons.Default.AutoAwesome,
                            contentDescription = null,
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("Jelaskan logika kata ini", fontWeight = FontWeight.Bold, fontSize = 13.sp)
                    }
                }
            }
        },
        confirmButton = {
            TextButton(onClick = onDismiss) {
                Text("Tutup", fontWeight = FontWeight.Bold, fontSize = 13.sp, color = palette.primary)
            }
        }
    )
}
