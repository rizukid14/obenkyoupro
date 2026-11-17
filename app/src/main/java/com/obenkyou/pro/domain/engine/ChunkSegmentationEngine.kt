package com.obenkyou.pro.domain.engine

import androidx.compose.ui.graphics.Color
import java.util.regex.Pattern

/**
 * Peran gramatikal untuk pewarnaan 3D Lego Tile (Kumi-tate).
 */
enum class GrammaticalRole(
    val color: Color,
    val darkBorderColor: Color,
    val roleName: String
) {
    TIME_PLACE(
        color = Color(0xFF1565C0),        // Material Blue 800
        darkBorderColor = Color(0xFF0D47A1),// Blue 900
        roleName = "Keterangan Waktu / Tempat"
    ),
    TOPIC_SUBJECT(
        color = Color(0xFFF57F17),        // Amber 900
        darkBorderColor = Color(0xFFE65100),// Dark Amber
        roleName = "Topik / Subjek"
    ),
    OBJECT_NOUN(
        color = Color(0xFF00695C),        // Teal 800
        darkBorderColor = Color(0xFF004D40),// Teal 900
        roleName = "Objek / Frasa Benda"
    ),
    PREDICATE_VERB(
        color = Color(0xFFD84315),        // Deep Orange 800
        darkBorderColor = Color(0xFFBF360C),// Deep Orange 900
        roleName = "Predikat / Kata Kerja"
    ),
    CONJUNCTIVE(
        color = Color(0xFF6A1B9A),        // Purple 800
        darkBorderColor = Color(0xFF4A148C),// Purple 900
        roleName = "Konektif / Klausa Alasan"
    );
}

/**
 * Model satu pecahan potongan (Lego tile).
 */
data class SentenceChunk(
    val id: Int,
    val textKana: String,
    val textKanji: String,
    val role: GrammaticalRole,
    val originalIndex: Int,
    val meaningHint: String = ""
)

/**
 * Model kalimat terpotong-potong siap pakai untuk sesi latihan Kumi-tate.
 */
data class SegmentedSentence(
    val id: Int,
    val originalSentenceJa: String,
    val cleanSentenceJa: String,
    val cleanSentenceKana: String,
    val romaji: String,
    val translationId: String,
    val situation: String,
    val chunks: List<SentenceChunk>,
    val detectedPattern: DetectedGrammarPattern?
)

/**
 * Engine segmentasi cerdas pada runtime untuk memotong kalimat Jepang menjadi
 * 3–6 pecahan chunk bermakna (Lego tiles) tanpa merusak kata.
 */
object ChunkSegmentationEngine {

    private val FURIGANA_KANJI_REGEX = Regex("""\{([^|]+)\|[^}]+\}""")
    private val FURIGANA_KANA_REGEX = Regex("""\{[^|]+\|([^}]+)\}""")
    private val DUPLICATE_RUBY_MULTI_REGEX = Regex("""\{([一-龯々]+)\|([ぁ-んァ-ン]{2,})\}\2""")
    private val DUPLICATE_RUBY_SINGLE_REGEX = Regex("""\{([一-龯々])\|([ぁ-んァ-ン])\}\2([はがをにでのともねよ、。！？\s]|じゃ)""")
    private val TOKEN_SPLIT_REGEX = Regex("""(\{[^|]+\|[^}]+\}[^\{]*|[^{]+)""")

    private val TIME_WORDS = setOf(
        "きのう", "きょう", "あした", "あさって", "らいしゅう", "こんしゅう",
        "せんしゅう", "けさ", "まいあさ", "まいばん", "まいにち", "いま",
        "きょねん", "ことし", "らいねん", "さきほど"
    )

    private val DETERMINERS = setOf("この", "その", "あの", "どの", "また", "そして", "しかし")

    /**
     * Membersihkan teks furigana dari duplikasi pembacaan {Kata|bacaan}bacaan atau simbol liar
     * sebelum diproses ke segmen chunk atau dirender ke UI.
     */
    fun cleanRubyFurigana(text: String): String {
        return text
            .replace(DUPLICATE_RUBY_MULTI_REGEX, "{$1|$2}")
            .replace(DUPLICATE_RUBY_SINGLE_REGEX, "{$1|$2}$3")
            .replace("]", "")
            .replace("=", "")
    }

    /**
     * Menghapus kurung furigana {漢字|よみ} dan hanya menyisakan karakter kanji murni.
     * Mencegah kebocoran kurung di UI dan duplikasi pembacaan.
     */
    fun stripFurigana(text: String): String =
        cleanRubyFurigana(text).replace(FURIGANA_KANJI_REGEX, "$1")

    /**
     * Mengambil pembacaan kana saja dari teks furigana {漢字|よみ}.
     */
    fun extractKanaOnly(text: String): String =
        cleanRubyFurigana(text).replace(FURIGANA_KANA_REGEX, "$1")

    /**
     * Memotong satu kalimat [sentenceJa] menjadi pecahan chunk bermakna.
     * Mengembalikan null jika kalimat tidak memenuhi kriteria kelayakan (1 chunk atau > 6 chunk).
     */
    fun segmentSentence(
        id: Int,
        sentenceJa: String,
        sentenceKana: String,
        sentenceRomaji: String,
        translationId: String,
        situation: String
    ): SegmentedSentence? {
        val sanitizedJa = cleanRubyFurigana(sentenceJa)
        // Abaikan kalimat rumpang / cloze test yang mengandung karakter garis bawah
        if (sanitizedJa.contains('_') || sentenceKana.contains('_')) return null

        val rawTokens = TOKEN_SPLIT_REGEX.findAll(sanitizedJa)
            .map { it.value.trim() }
            .filter { it.isNotBlank() }
            .toList()

        if (rawTokens.isEmpty()) return null

        // Konversi ke pasangan (Kanji, Kana)
        val initialPairs = rawTokens.map { raw ->
            val kanji = stripFurigana(raw).trim()
            val kana = extractKanaOnly(raw).trim()
            Pair(kanji, kana)
        }.toMutableList()

        // Gabungkan determiner kecil seperti この, あの dengan chunk berikutnya
        val mergedPairs = mutableListOf<Pair<String, String>>()
        var idx = 0
        while (idx < initialPairs.size) {
            val curr = initialPairs[idx]
            val next = initialPairs.getOrNull(idx + 1)

            val isSmallDeterminer = curr.second in DETERMINERS || (curr.second.length <= 2 && !curr.second.endsWith("は") && !curr.second.endsWith("が") && !curr.second.endsWith("を"))
            if (isSmallDeterminer && next != null) {
                mergedPairs.add(Pair(curr.first + next.first, curr.second + next.second))
                idx += 2
            } else {
                mergedPairs.add(curr)
                idx += 1
            }
        }

        // Jika chunk terakhir sangat pendek (misal cuma 'です' atau 'ね'), gabungkan dengan chunk sebelumnya
        if (mergedPairs.size > 2) {
            val last = mergedPairs.last()
            if (last.second.length <= 2) {
                val prev = mergedPairs[mergedPairs.size - 2]
                mergedPairs[mergedPairs.size - 2] = Pair(prev.first + last.first, prev.second + last.second)
                mergedPairs.removeAt(mergedPairs.size - 1)
            }
        }

        // Jika jumlah chunk masih > 6, coba gabungkan chunk bersebelahan yang pendek
        while (mergedPairs.size > 6) {
            var shortestIdx = 0
            var minLen = Int.MAX_VALUE
            for (i in 0 until mergedPairs.size - 1) {
                val combinedLen = mergedPairs[i].second.length + mergedPairs[i + 1].second.length
                if (combinedLen < minLen) {
                    minLen = combinedLen
                    shortestIdx = i
                }
            }
            val a = mergedPairs[shortestIdx]
            val b = mergedPairs[shortestIdx + 1]
            mergedPairs[shortestIdx] = Pair(a.first + b.first, a.second + b.second)
            mergedPairs.removeAt(shortestIdx + 1)
        }

        // Filter kualitas: jika hasil chunk < 2 atau > 6, diskualifikasi
        if (mergedPairs.size !in 2..6) {
            return null
        }

        // Klasifikasikan peran gramatikal tiap chunk
        val chunks = mergedPairs.mapIndexed { i, pair ->
            val isLast = i == mergedPairs.size - 1
            val rawKana = pair.second.trimEnd('。', '！', '？', '!', '?')
            val rawKanji = pair.first.trimEnd('。', '！', '？', '!', '?')
            val role = classifyRole(rawKana, isLast)

            SentenceChunk(
                id = i,
                textKana = rawKana,
                textKanji = rawKanji,
                role = role,
                originalIndex = i
            )
        }

        val pattern = GrammarPatternDetector.detectPattern(sentenceKana)
        val cleanJa = stripFurigana(sentenceJa)
        val cleanKana = extractKanaOnly(sentenceJa)

        return SegmentedSentence(
            id = id,
            originalSentenceJa = sentenceJa,
            cleanSentenceJa = cleanJa,
            cleanSentenceKana = cleanKana,
            romaji = sentenceRomaji,
            translationId = translationId,
            situation = situation.removePrefix("Situasi:").trim(),
            chunks = chunks,
            detectedPattern = pattern
        )
    }

    private fun classifyRole(chunkKana: String, isLast: Boolean): GrammaticalRole {
        if (isLast) return GrammaticalRole.PREDICATE_VERB

        val clean = chunkKana.trimEnd('、', ',', ' ')

        // Pola konjungsi klausa / sebab
        if (clean.endsWith("ので") || clean.endsWith("から") || clean.endsWith("たら") ||
            clean.endsWith("ても") || clean.endsWith("てから") || clean.endsWith("けれど") ||
            clean.endsWith("けど") || clean.endsWith("ながら")
        ) {
            return GrammaticalRole.CONJUNCTIVE
        }

        // Topik / Subjek
        if (clean.endsWith("は") || clean.endsWith("が")) {
            return GrammaticalRole.TOPIC_SUBJECT
        }

        // Waktu / Tempat
        if (clean.endsWith("で") || clean.endsWith("に") || clean.endsWith("へ") ||
            clean.endsWith("まで") || clean in TIME_WORDS
        ) {
            return GrammaticalRole.TIME_PLACE
        }

        // Objek / Frasa benda
        if (clean.endsWith("を") || clean.endsWith("の") || clean.endsWith("と")) {
            return GrammaticalRole.OBJECT_NOUN
        }

        return GrammaticalRole.OBJECT_NOUN
    }
}
