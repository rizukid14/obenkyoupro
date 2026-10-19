package com.obenkyou.pro.domain.engine

import androidx.compose.ui.graphics.Color
import com.obenkyou.pro.data.entity.VocabEntity

/**
 * Klasifikasi Kelas Kata (Part of Speech) bahasa Indonesia sesuai Tata Bahasa Baku Bahasa Indonesia:
 * - KK   : Kata Kerja (Verba)
 * - KB   : Kata Benda (Nomina)
 * - KS   : Kata Sifat (Adjektiva)
 * - KKet : Kata Keterangan (Adverbia)
 * - KBil : Kata Bilangan (Numeralia)
 * - KSb  : Kata Sambung (Konjungsi)
 * - KSer : Kata Seru (Interjeksi)
 */
enum class VocabPosType(
    val code: String,
    val indonesianName: String,
    val description: String,
    val lightTextColor: Color,
    val darkTextColor: Color,
    val lightBgColor: Color,
    val darkBgColor: Color
) {
    VERB(
        code = "KK",
        indonesianName = "Kata Kerja",
        description = "Verba (tindakan, proses, perbuatan)",
        lightTextColor = Color(0xFF1B5E20),
        darkTextColor = Color(0xFF81C784),
        lightBgColor = Color(0xFFE8F5E9),
        darkBgColor = Color(0xFF1B3B22)
    ),
    NOUN(
        code = "KB",
        indonesianName = "Kata Benda",
        description = "Nomina (benda, orang, konsep)",
        lightTextColor = Color(0xFF0D47A1),
        darkTextColor = Color(0xFF64B5F6),
        lightBgColor = Color(0xFFE3F2FD),
        darkBgColor = Color(0xFF102844)
    ),
    ADJECTIVE(
        code = "KS",
        indonesianName = "Kata Sifat",
        description = "Adjektiva (sifat, keadaan, kualitas)",
        lightTextColor = Color(0xFF4A148C),
        darkTextColor = Color(0xFFBA68C8),
        lightBgColor = Color(0xFFF3E5F5),
        darkBgColor = Color(0xFF381545)
    ),
    ADVERB(
        code = "KKet",
        indonesianName = "Kata Keterangan",
        description = "Adverbia (keterangan cara, waktu, derajat)",
        lightTextColor = Color(0xFFE65100),
        darkTextColor = Color(0xFFFFB74D),
        lightBgColor = Color(0xFFFFF3E0),
        darkBgColor = Color(0xFF452207)
    ),
    NUMERAL(
        code = "KBil",
        indonesianName = "Kata Bilangan",
        description = "Numeralia (angka, urutan, jumlah, satuan)",
        lightTextColor = Color(0xFF006064),
        darkTextColor = Color(0xFF4DD0E1),
        lightBgColor = Color(0xFFE0F7FA),
        darkBgColor = Color(0xFF093338)
    ),
    CONJUNCTION(
        code = "KSb",
        indonesianName = "Kata Sambung",
        description = "Konjungsi (kata hubung antarklausa/kalimat)",
        lightTextColor = Color(0xFF880E4F),
        darkTextColor = Color(0xFFF06292),
        lightBgColor = Color(0xFFFCE4EC),
        darkBgColor = Color(0xFF3D1022)
    ),
    INTERJECTION(
        code = "KSer",
        indonesianName = "Kata Seru",
        description = "Interjeksi (seruan, salam, ungkapan)",
        lightTextColor = Color(0xFFBF360C),
        darkTextColor = Color(0xFFFF8A65),
        lightBgColor = Color(0xFFFBE9E7),
        darkBgColor = Color(0xFF3B160C)
    );

    fun getColor(isDark: Boolean): Color = if (isDark) darkTextColor else lightTextColor
    fun getBackgroundColor(isDark: Boolean): Color = if (isDark) darkBgColor else lightBgColor
}

val VocabEntity.classification: VocabPosType
    get() = VocabClassifier.classify(this)

object VocabClassifier {

    private val NON_VERB_PREFIXES = setOf(
        "merah", "berat", "bersih", "besar", "berani", "berbagai", "mereka", "terang",
        "menit", "mentega", "desa", "dini", "di sana", "di sini", "di situ", "di mana", "diri"
    )

    private val NON_ADJ_KANJI = setOf(
        '会', '界', '大', '台', '代', '内', '害', '生', '材', '剤', '題', '体', '菜', '祭',
        '態', '愛', '歳', '才', '際', '帯', '配', '類', '街', '例', '米', '礼', '令', '迷', '命', '名', '第'
    )

    private val CONJUNCTIONS = setOf(
        "そして", "それから", "しかし", "でも", "だが", "だから", "では", "それでは", "また", "または",
        "ならびに", "あるいは", "けれども", "けれど", "それに", "ところで", "したがって", "ただし",
        "もっとも", "つまり", "それと", "および", "ゆえに", "なお"
    )

    private val INTERJECTIONS = setOf(
        "はい", "いいえ", "ああ", "ええ", "うん", "ううん", "おや", "まあ", "さあ", "もしもし",
        "どうぞ", "ありがとう", "さようなら", "おはよう", "こんにちは", "こんばんは", "バイバイ",
        "ばいばい", "すみません", "はあ", "ね", "おい", "ねえ", "やあ"
    )

    private val NUMERAL_WORDS = setOf(
        "ひとつ", "ふたつ", "みっつ", "よっつ", "いつつ", "むっつ", "ななつ", "やっつ", "ここのつ", "とお",
        "いち", "に", "さん", "よん", "し", "ご", "ろく", "なな", "しち", "はち", "きゅう", "く", "じゅう",
        "ひゃく", "せん", "まん", "おく", "ちょう", "ゼロ", "ぜろ", "れい"
    )

    private val ADVERB_WORDS = setOf(
        "だんだん", "どんどん", "ますます", "もっと", "ずっと", "ずうっと", "ゆっくり", "ゆっくりと",
        "はっきり", "すっかり", "すっかりと", "ばったり", "ぴったり", "ぴたり", "きっぱり", "わざわざ",
        "せっせと", "そうっと", "そっと", "しばしば", "たまたま", "とうとう", "やっと", "ようやく",
        "まさに", "けっして", "ぜんぜん", "ちっとも", "すこし", "ちょっと", "かなり", "たいへん",
        "とても", "ずらり", "いちだんと", "とくに", "だいたい", "ほとんど", "おおいに", "かならず",
        "ぜったい", "つねに", "たまに", "ときどき", "たびたび", "しだいに", "きゅうに", "とつぜん",
        "すぐ", "ただちに", "さっそく", "まえもって", "あらかじめ", "たぶん", "おそらく", "さいわい",
        "ふと", "おもいっきり", "やたらに", "にこにこ", "きらきら", "ぴかぴか", "うっかり", "ぎっしり"
    )

    private val ADJ_MEANING_CUES = listOf(
        "yang ", "bersifat ", "indah", "tinggi", "rendah", "panas", "dingin", "cepat", "lambat",
        "besar", "kecil", "manis", "pahit", "asin", "pedas", "enak", "lezat", "sulit", "mudah",
        "gampang", "berat", "ringan", "gelap", "terang", "panjang", "pendek", "ramai", "sepi",
        "baru", "lama", "tua", "muda", "baik", "bagus", "buruk", "jelek", "lucu", "aneh",
        "tajam", "tumpul", "lemah", "kuat", "sempit", "luas", "tebal", "tipis", "hangat", "sejuk",
        "kotor", "bersih", "merah", "biru", "kuning", "putih", "hitam", "cokelat", "hijau",
        "ramah", "senang", "bahagia", "sedih", "marah", "takut", "cemas", "malu", "bangga"
    )

    private val VERB_ENDINGS = charArrayOf('う', 'く', 'ぐ', 'す', 'つ', 'ぬ', 'ぶ', 'む', 'る')

    fun classify(item: VocabEntity): VocabPosType {
        val w = item.word.trim()
        val r = item.readingKana.trim()
        val mId = item.meaningId.trim().lowercase()
        val mEn = item.meaningEn.trim().lowercase()

        // 1. Kata Bilangan (KBil)
        if (r in NUMERAL_WORDS || w in NUMERAL_WORDS) return VocabPosType.NUMERAL
        if (mEn.startsWith("counter for") || mEn.startsWith("number ")) return VocabPosType.NUMERAL
        if (mId.startsWith("angka ") || mId.startsWith("bilangan ") || mId.startsWith("satuan hitung") || mId.startsWith("pencacah ") || mId.startsWith("ke-")) {
            return VocabPosType.NUMERAL
        }

        // 2. Kata Sambung (KSb)
        if (r in CONJUNCTIONS || w in CONJUNCTIONS || mEn.contains("(conj)") || mEn.contains("(conj")) {
            return VocabPosType.CONJUNCTION
        }
        if (mId.startsWith("tetapi ") || mId.startsWith("namun ") || mId.startsWith("akan tetapi ") ||
            mId.startsWith("atau ") || mId.startsWith("dan juga ") || mId.startsWith("selain itu ")
        ) {
            return VocabPosType.CONJUNCTION
        }

        // 3. Kata Seru (KSer)
        if (r in INTERJECTIONS || w in INTERJECTIONS || mEn.contains("(int)") || mEn.contains("(interj")) {
            return VocabPosType.INTERJECTION
        }
        if (mId.contains("kata seru") || mId.contains("interjeksi") || mId.contains("salam perpisahan") || mId.contains("ucapan salam")) {
            return VocabPosType.INTERJECTION
        }

        // 4. Kata Keterangan (KKet)
        if (r in ADVERB_WORDS || w in ADVERB_WORDS || mEn.contains("(adv")) {
            return VocabPosType.ADVERB
        }
        if (mId.startsWith("secara ") || mId.startsWith("dengan ") || mId.startsWith("tiba-tiba ") ||
            mId.startsWith("kira-kira ") || mId.startsWith("hampir ") || mId.startsWith("selalu ") ||
            mId.startsWith("kadang-kadang ") || mId.startsWith("sering ")
        ) {
            if (r.endsWith("と") || r.endsWith("り") || r.endsWith("に") || mEn.contains("ly")) {
                return VocabPosType.ADVERB
            }
        }

        // 5. Kata Kerja (KK)
        if (w.endsWith("する") || r.endsWith("する") || w.endsWith("ずる") || r.endsWith("ずる")) {
            return VocabPosType.VERB
        }
        if (mEn.startsWith("to ") || mEn.contains("; to ") || mEn.contains(", to ") ||
            mEn.contains("(v1)") || mEn.contains("(v5") || mEn.contains("(vt)") || mEn.contains("(vi)")
        ) {
            return VocabPosType.VERB
        }
        if (VERB_ENDINGS.any { r.endsWith(it) }) {
            val hasIdPrefix = mId.startsWith("me") || mId.startsWith("ber") || mId.startsWith("ter") ||
                    mId.startsWith("memper") || mId.startsWith("meng") || mId.startsWith("meny") ||
                    mId.startsWith("men") || mId.startsWith("di")
            val isException = NON_VERB_PREFIXES.any { mId.startsWith(it) }
            if (hasIdPrefix && !isException) {
                return VocabPosType.VERB
            }
        }

        // 6. Kata Sifat (KS)
        if (mEn.contains("(adj")) {
            return VocabPosType.ADJECTIVE
        }
        if ((w.endsWith("い") || (w == r && r.endsWith("い"))) && NON_ADJ_KANJI.none { w.endsWith(it) }) {
            if (r.length >= 2 && !r.endsWith("いい")) {
                if (ADJ_MEANING_CUES.any { mId.contains(it) } ||
                    mEn.contains("able") || mEn.contains("ful") || mEn.contains("ous") || mEn.contains("ish") || mEn.contains("ive")
                ) {
                    return VocabPosType.ADJECTIVE
                }
            }
        }

        // 7. Kata Benda (KB) - Default
        return VocabPosType.NOUN
    }
}
