package com.obenkyou.pro.domain.engine

/**
 * Konverter mandiri Hiragana dan Katakana ke Romaji (Hepburn Style).
 * Mendukung gojuon, dakuon, handakuon, yoon (digraphs seperti きゃ/キャ),
 * sokuon (っ/ッ), tanda pemanjang suara (ー), dan tanda baca umum.
 */
object KanaRomajiConverter {

    private val DIGRAPHS = mapOf(
        // Hiragana Yoon
        "きゃ" to "kya", "きゅ" to "kyu", "きょ" to "kyo",
        "しゃ" to "sha", "しゅ" to "shu", "しょ" to "sho",
        "ちゃ" to "cha", "ちゅ" to "chu", "ちょ" to "cho",
        "にゃ" to "nya", "にゅ" to "nyu", "にょ" to "nyo",
        "ひゃ" to "hya", "ひゅ" to "hyu", "ひょ" to "hyo",
        "みゃ" to "mya", "みゅ" to "myu", "みょ" to "myo",
        "りゃ" to "rya", "りゅ" to "ryu", "りょ" to "ryo",
        "ぎゃ" to "gya", "ぎゅ" to "gyu", "ぎょ" to "gyo",
        "じゃ" to "ja", "じゅ" to "ju", "じょ" to "jo",
        "びゃ" to "bya", "びゅ" to "byu", "びょ" to "byo",
        "ぴゃ" to "pya", "ぴゅ" to "pyu", "ぴょ" to "pyo",

        // Katakana Yoon & Foreign Digraphs
        "キャ" to "kya", "キュ" to "kyu", "キョ" to "kyo",
        "シャ" to "sha", "シュ" to "shu", "ショ" to "sho",
        "チャ" to "cha", "チュ" to "chu", "チョ" to "cho", "チェ" to "che",
        "ティ" to "ti", "ディ" to "di",
        "ファ" to "fa", "フィ" to "fi", "フェ" to "fe", "フォ" to "fo",
        "ウィ" to "wi", "ウェ" to "we", "ウォ" to "wo",
        "ギャ" to "gya", "ギュ" to "gyu", "ギョ" to "gyo",
        "ジャ" to "ja", "ジュ" to "ju", "ジョ" to "jo",
        "ビャ" to "bya", "ビュ" to "byu", "ビョ" to "byo",
        "ピャ" to "pya", "ピュ" to "pyu", "ピョ" to "pyo",
        "ミャ" to "mya", "ミュ" to "myu", "ミョ" to "myo",
        "リャ" to "rya", "リュ" to "ryu", "リョ" to "ryo"
    )

    private val SINGLE_KANA = mapOf(
        // Hiragana Dasar
        'あ' to "a", 'い' to "i", 'う' to "u", 'え' to "e", 'お' to "o",
        'か' to "ka", 'き' to "ki", 'く' to "ku", 'け' to "ke", 'こ' to "ko",
        'が' to "ga", 'ぎ' to "gi", 'ぐ' to "gu", 'げ' to "ge", 'ご' to "go",
        'さ' to "sa", 'し' to "shi", 'す' to "su", 'せ' to "se", 'そ' to "so",
        'ざ' to "za", 'じ' to "ji", 'ず' to "zu", 'ぜ' to "ze", 'ぞ' to "zo",
        'た' to "ta", 'ち' to "chi", 'つ' to "tsu", 'て' to "te", 'と' to "to",
        'だ' to "da", 'ぢ' to "ji", 'づ' to "zu", 'で' to "de", 'ど' to "do",
        'な' to "na", 'に' to "ni", 'ぬ' to "nu", 'ね' to "ne", 'の' to "no",
        'は' to "ha", 'ひ' to "hi", 'ふ' to "fu", 'へ' to "he", 'ほ' to "ho",
        'ば' to "ba", 'び' to "bi", 'ぶ' to "bu", 'べ' to "be", 'ぼ' to "bo",
        'ぱ' to "pa", 'ぴ' to "pi", 'ぷ' to "pu", 'ぺ' to "pe", 'ぽ' to "po",
        'ま' to "ma", 'み' to "mi", 'む' to "mu", 'め' to "me", 'も' to "mo",
        'や' to "ya", 'ゆ' to "yu", 'よ' to "yo",
        'ら' to "ra", 'り' to "ri", 'る' to "ru", 'れ' to "re", 'ろ' to "ro",
        'わ' to "wa", 'を' to "o", 'ん' to "n",

        // Katakana Dasar
        'ア' to "a", 'イ' to "i", 'ウ' to "u", 'エ' to "e", 'オ' to "o",
        'カ' to "ka", 'キ' to "ki", 'ク' to "ku", 'ケ' to "ke", 'コ' to "ko",
        'ガ' to "ga", 'ギ' to "gi", 'グ' to "gu", 'ゲ' to "ge", 'ゴ' to "go",
        'サ' to "sa", 'シ' to "shi", 'ス' to "su", 'セ' to "se", 'ソ' to "so",
        'ザ' to "za", 'ジ' to "ji", 'ズ' to "zu", 'ゼ' to "ze", 'ゾ' to "zo",
        'タ' to "ta", 'チ' to "chi", 'ツ' to "tsu", 'テ' to "te", 'ト' to "to",
        'ダ' to "da", 'ヂ' to "ji", 'ヅ' to "zu", 'デ' to "de", 'ド' to "do",
        'ナ' to "na", 'ニ' to "ni", 'ヌ' to "nu", 'ネ' to "ne", 'ノ' to "no",
        'ハ' to "ha", 'ヒ' to "hi", 'フ' to "fu", 'ヘ' to "he", 'ホ' to "ho",
        'バ' to "ba", 'ビ' to "bi", 'ブ' to "bu", 'ベ' to "be", 'ボ' to "bo",
        'パ' to "pa", 'ピ' to "pi", 'プ' to "pu", 'ペ' to "pe", 'ポ' to "po",
        'マ' to "ma", 'ミ' to "mi", 'ム' to "mu", 'メ' to "me", 'モ' to "mo",
        'ヤ' to "ya", 'ユ' to "yu", 'ヨ' to "yo",
        'ラ' to "ra", 'リ' to "ri", 'ル' to "ru", 'レ' to "re", 'ロ' to "ro",
        'ワ' to "wa", 'ヲ' to "o", 'ン' to "n",

        // Huruf kecil opsional
        'ぁ' to "a", 'ぃ' to "i", 'ぅ' to "u", 'ぇ' to "e", 'ぉ' to "o",
        'ァ' to "a", 'ィ' to "i", 'ゥ' to "u", 'ェ' to "e", 'ォ' to "o",

        // Tanda baca Jepang
        '、' to ", ", '。' to ". ", '！' to "!", '？' to "?",
        '「' to "\"", '」' to "\"", '〜' to "~", '～' to "~"
    )

    fun toRomaji(kanaText: String): String {
        if (kanaText.isBlank()) return ""
        val sb = StringBuilder()
        val n = kanaText.length
        var i = 0

        while (i < n) {
            val c = kanaText[i]

            // 1. Sokuon (っ / ッ) -> menggandakan konsonan berikutnya
            if (c == 'っ' || c == 'ッ') {
                if (i + 1 < n) {
                    val nextRomaji = peekNextRomaji(kanaText, i + 1)
                    if (!nextRomaji.isNullOrEmpty()) {
                        if (nextRomaji.startsWith("ch")) {
                            sb.append("t")
                        } else {
                            val firstChar = nextRomaji[0]
                            if (firstChar in 'a'..'z') {
                                sb.append(firstChar)
                            }
                        }
                    }
                }
                i++
                continue
            }

            // 2. Chōonpu (ー) -> memanjangkan vokal terakhir
            if (c == 'ー') {
                val lastVowel = findLastVowel(sb)
                if (lastVowel != null) {
                    sb.append(lastVowel)
                }
                i++
                continue
            }

            // 3. Digraph 2-karakter (Yoon)
            if (i + 1 < n) {
                val pair = kanaText.substring(i, i + 2)
                val mappedDigraph = DIGRAPHS[pair]
                if (mappedDigraph != null) {
                    sb.append(mappedDigraph)
                    i += 2
                    continue
                }
            }

            // 4. Single kana
            val mappedSingle = SINGLE_KANA[c]
            if (mappedSingle != null) {
                // Deteksi partikel topik 'は' (wa) jika berdiri sendiri dengan spasi
                if (c == 'は' && (i == 0 || kanaText[i - 1].isWhitespace()) && (i + 1 == n || kanaText[i + 1].isWhitespace())) {
                    sb.append("wa")
                } else {
                    sb.append(mappedSingle)
                }
                i++
                continue
            }

            // 5. Karakter non-kana (latin, kurung [ ], spasi, angka, dsb)
            sb.append(c)
            i++
        }

        return sb.toString().replace(Regex("\\s+"), " ").trim()
    }

    private fun peekNextRomaji(text: String, startIndex: Int): String? {
        if (startIndex >= text.length) return null
        if (startIndex + 1 < text.length) {
            val pair = text.substring(startIndex, startIndex + 2)
            DIGRAPHS[pair]?.let { return it }
        }
        return SINGLE_KANA[text[startIndex]]
    }

    private fun findLastVowel(sb: StringBuilder): Char? {
        for (idx in sb.length - 1 downTo 0) {
            val ch = sb[idx].lowercaseChar()
            if (ch in listOf('a', 'i', 'u', 'e', 'o')) return ch
        }
        return null
    }
}
