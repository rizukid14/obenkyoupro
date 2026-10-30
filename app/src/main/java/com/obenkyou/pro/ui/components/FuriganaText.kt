package com.obenkyou.pro.ui.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.height
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.obenkyou.pro.ui.theme.LocalObenkyouPalette

private fun isKanjiChar(c: Char): Boolean = (c in '\u4e00'..'\u9faf') || c == '々'

/**
 * Model segmen Ruby / Furigana.
 * Jika [furigana] kosong, segmen tersebut berupa teks biasa (kana, tanda baca, romaji).
 */
data class FuriganaSegment(
    val base: String,
    val furigana: String = "",
    val isTarget: Boolean = false
)

/**
 * Komponen tipografi Ruby / Furigana profesional untuk kalimat bahasa Jepang.
 * Menempatkan Furigana kecil tepat di tengah atas kanji dengan perataan baseline bawah yang presisi.
 *
 * Mendukung format input:
 * - `{Kanji|furigana}` contoh: `{出|で}かける{前|まえ}に、{必要|ひつよう}な{赤|あか}をしっかりと{確認|かくにん}しました。`
 * - `Kanji[furigana]` contoh: `出[で]かける前[まえ]に、必要[ひつよう]な赤[あか]をしっかりと確認[かくにん]しました。`
 * - Teks biasa tanpa ruby tetap ditampilkan normal.
 */
@OptIn(ExperimentalLayoutApi::class)
@Composable
fun FuriganaText(
    text: String,
    modifier: Modifier = Modifier,
    targetWord: String? = null,
    readingKana: String? = null,
    baseFontSize: TextUnit = 16.sp,
    furiganaFontSize: TextUnit = 8.5.sp,
    baseColor: Color = LocalObenkyouPalette.current.textPrimary,
    targetColor: Color = LocalObenkyouPalette.current.primary,
    furiganaColor: Color = LocalObenkyouPalette.current.textSecondary,
    verticalSpacing: Dp = 0.dp
) {
    val segments = remember(text, targetWord, readingKana) {
        parseRubyText(text, targetWord, readingKana)
    }

    FlowRow(
        modifier = modifier,
        horizontalArrangement = Arrangement.Start,
        verticalArrangement = Arrangement.Bottom
    ) {
        segments.forEach { segment ->
            val isTarget = segment.isTarget
            val currentBaseColor = if (isTarget) targetColor else baseColor

            if (segment.furigana.isNotBlank()) {
                // Karakter Kanji dengan Furigana persis di atasnya
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Bottom
                ) {
                    Text(
                        text = segment.furigana,
                        fontSize = furiganaFontSize,
                        fontWeight = if (isTarget) FontWeight.Bold else FontWeight.SemiBold,
                        color = if (isTarget) targetColor.copy(alpha = 0.9f) else furiganaColor,
                        lineHeight = furiganaFontSize * 1.1f,
                        letterSpacing = (-0.4).sp,
                        textAlign = TextAlign.Center
                    )
                    if (verticalSpacing > 0.dp) {
                        Spacer(modifier = Modifier.height(verticalSpacing))
                    }
                    Text(
                        text = segment.base,
                        fontSize = baseFontSize,
                        fontWeight = if (isTarget) FontWeight.Bold else FontWeight.SemiBold,
                        color = currentBaseColor,
                        lineHeight = baseFontSize * 1.25f,
                        textAlign = TextAlign.Center
                    )
                }
            } else {
                // Teks biasa (Hiragana, Katakana, Partikel, Tanda Baca) sejajar di baseline bawah
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Bottom
                ) {
                    // Placeholder setinggi furigana agar baseline seluruh karakter 100% rata bawah
                    Text(
                        text = "\u200B",
                        fontSize = furiganaFontSize,
                        lineHeight = furiganaFontSize * 1.1f,
                        letterSpacing = (-0.4).sp,
                        color = Color.Transparent
                    )
                    if (verticalSpacing > 0.dp) {
                        Spacer(modifier = Modifier.height(verticalSpacing))
                    }
                    Text(
                        text = segment.base,
                        fontSize = baseFontSize,
                        fontWeight = if (isTarget) FontWeight.Bold else FontWeight.Normal,
                        color = currentBaseColor,
                        lineHeight = baseFontSize * 1.25f
                    )
                }
            }
        }
    }
}

/**
 * Parser string ruby menjadi daftar [FuriganaSegment] dengan penentuan target word yang akurat.
 */
fun parseRubyText(
    rawText: String,
    targetWord: String? = null,
    readingKana: String? = null
): List<FuriganaSegment> {
    if (rawText.isBlank()) return emptyList()

    // 1. Ekstrak representasi teks bersih (tanpa markup ruby)
    val cleanText = rawText.replace(Regex("""\{([^|}]+)\|[^}]+\}|([^\s\[\]]+)\[[^\[\]]+\]"""), "$1$2")

    // 2. Tentukan rentang indeks target di cleanText
    var targetStart = -1
    var targetLen = 0

    val cleanTarget = targetWord?.trim()
    if (!cleanTarget.isNullOrBlank()) {
        val idx = cleanText.indexOf(cleanTarget)
        if (idx >= 0) {
            targetStart = idx
            targetLen = cleanTarget.length
        } else {
            // Jika kata target terkonjugasi (misal: 遊ぶ -> 遊ぶように / 遊んで), cari stem kanjinya
            val kanjiStem = cleanTarget.filter { isKanjiChar(it) }
            if (kanjiStem.isNotBlank()) {
                val stemIdx = cleanText.indexOf(kanjiStem)
                if (stemIdx >= 0) {
                    targetStart = stemIdx
                    targetLen = kanjiStem.length
                }
            } else if (!readingKana.isNullOrBlank()) {
                val kanaIdx = cleanText.indexOf(readingKana.trim())
                if (kanaIdx >= 0) {
                    targetStart = kanaIdx
                    targetLen = readingKana.trim().length
                }
            }
        }
    }

    val targetEnd = if (targetStart >= 0) targetStart + targetLen else -1

    // 3. Ekstrak spans dari rawText
    data class RawSpan(val start: Int, val end: Int, val base: String, val furigana: String)
    val spans = mutableListOf<RawSpan>()
    val regex = Regex("""\{([^|}]+)\|([^}]+)\}|([^\s\[\]]+)\[([^\[\]]+)\]|([^{}\[\]]+)""")
    var currentCleanIndex = 0

    for (match in regex.findAll(rawText)) {
        val (b1, f1, b2, f2, plain) = match.destructured
        when {
            b1.isNotBlank() && f1.isNotBlank() -> {
                val len = b1.length
                spans.add(RawSpan(currentCleanIndex, currentCleanIndex + len, b1, f1))
                currentCleanIndex += len
            }
            b2.isNotBlank() && f2.isNotBlank() -> {
                val len = b2.length
                spans.add(RawSpan(currentCleanIndex, currentCleanIndex + len, b2, f2))
                currentCleanIndex += len
            }
            plain.isNotBlank() -> {
                val len = plain.length
                spans.add(RawSpan(currentCleanIndex, currentCleanIndex + len, plain, ""))
                currentCleanIndex += len
            }
        }
    }

    // 4. Ubah spans menjadi List<FuriganaSegment> dengan status isTarget yang akurat
    val segments = mutableListOf<FuriganaSegment>()

    for (span in spans) {
        if (span.furigana.isNotBlank()) {
            val isTarget = targetStart >= 0 && !(span.end <= targetStart || span.start >= targetEnd)
            segments.add(FuriganaSegment(base = span.base, furigana = span.furigana, isTarget = isTarget))
        } else {
            // Teks polos: potong per bagian target vs non-target
            var i = 0
            val text = span.base
            while (i < text.length) {
                val charIdx = span.start + i
                val isCharTarget = targetStart >= 0 && charIdx in targetStart until targetEnd
                val runStart = i
                while (i < text.length && (targetStart >= 0 && (span.start + i) in targetStart until targetEnd) == isCharTarget) {
                    i++
                }
                val runText = text.substring(runStart, i)
                if (isCharTarget) {
                    segments.add(FuriganaSegment(base = runText, furigana = "", isTarget = true))
                } else {
                    segments.addAll(splitPlainCharacters(runText))
                }
            }
        }
    }

    return segments
}

/**
 * Memecah string biasa menjadi unit yang nyaman untuk line-breaking pada FlowRow.
 */
private fun splitPlainCharacters(text: String): List<FuriganaSegment> {
    val result = mutableListOf<FuriganaSegment>()
    var i = 0
    val sb = StringBuilder()

    while (i < text.length) {
        val ch = text[i]
        // Jika tanda baca, tempelkan ke kata sebelumnya agar tidak wrap sendirian ke baris baru (kinsoku shori)
        if (ch in "、。，．！？!? ") {
            sb.append(ch)
            result.add(FuriganaSegment(base = sb.toString()))
            sb.clear()
            i++
        } else {
            sb.append(ch)
            i++
            // Batasi panjang buffer per kata hingga ~3-4 huruf agar wrap responsif
            if (sb.length >= 3 && i < text.length && text[i] in "はがをにでとものか") {
                result.add(FuriganaSegment(base = sb.toString()))
                sb.clear()
            }
        }
    }
    if (sb.isNotEmpty()) {
        result.add(FuriganaSegment(base = sb.toString()))
    }
    return result
}
