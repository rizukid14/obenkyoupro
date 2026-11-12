package com.obenkyou.pro.domain.engine

/**
 * Model untuk pola tata bahasa yang terdeteksi dari kalimat Jepang.
 */
data class DetectedGrammarPattern(
    val id: String,
    val title: String,
    val formula: String,
    val explanation: String
)

/**
 * Detektor pola tata bahasa pada kalimat (Kumi-tate Chunking Mode).
 * Mendeteksi 15 pola gramatikal inti dari kana kalimat untuk pelacakan penguasaan aktif.
 */
object GrammarPatternDetector {

    private val PATTERNS = listOf(
        DetectedGrammarPattern(
            id = "te_kudasai",
            title = "〜てください",
            formula = "Bentuk-Te + ください",
            explanation = "Pola permohonan sopan / instruksi ramah kepada lawan bicara."
        ),
        DetectedGrammarPattern(
            id = "naide",
            title = "〜ないでください",
            formula = "Bentuk-Nai + でください",
            explanation = "Pola larangan sopan / meminta orang lain tidak melakukan sesuatu secara halus."
        ),
        DetectedGrammarPattern(
            id = "te_kara",
            title = "〜てから",
            formula = "Bentuk-Te + から",
            explanation = "Pola urutan aksi: melakukan tindakan A terlebih dahulu, baru kemudian B."
        ),
        DetectedGrammarPattern(
            id = "tara",
            title = "〜たら",
            formula = "Bentuk-Ta + ら",
            explanation = "Pola kondisional: jika / setelah suatu kondisi atau waktu terpenuhi."
        ),
        DetectedGrammarPattern(
            id = "node",
            title = "〜ので",
            formula = "Klausa + ので",
            explanation = "Pola sebab-akibat objektif bernuansa halus dan sopan."
        ),
        DetectedGrammarPattern(
            id = "kara_reason",
            title = "〜から (Sebab)",
            formula = "Klausa + から",
            explanation = "Pola menyatakan alasan atau sebab langsung dari sudut pandang pembicara."
        ),
        DetectedGrammarPattern(
            id = "nagara",
            title = "〜ながら",
            formula = "Masu-cut + ながら",
            explanation = "Pola aksi simultan: melakukan dua aktivitas secara bersamaan."
        ),
        DetectedGrammarPattern(
            id = "tai_desu",
            title = "〜たいです",
            formula = "Masu-cut + たいです",
            explanation = "Pola keinginan pribadi pembicara untuk melakukan suatu tindakan."
        ),
        DetectedGrammarPattern(
            id = "hoshii",
            title = "〜ほしいです",
            formula = "Benda + がほしいです",
            explanation = "Pola mendambakan atau menginginkan benda fisik / kepemilikan."
        ),
        DetectedGrammarPattern(
            id = "te_iru",
            title = "〜ています",
            formula = "Bentuk-Te + います",
            explanation = "Pola aksi yang sedang berlangsung (progresif) atau keadaan yang terus berlanjut."
        ),
        DetectedGrammarPattern(
            id = "te_mo",
            title = "〜ても",
            formula = "Bentuk-Te + も",
            explanation = "Pola pengandaian konsesif (meskipun / walau) atau izin (〜てもいいです)."
        ),
        DetectedGrammarPattern(
            id = "hodo",
            title = "〜ほど",
            formula = "Kata Benda / Kata Sifat + ほど",
            explanation = "Pola perbandingan tingkat atau perkiraan kadar sesuatu."
        ),
        DetectedGrammarPattern(
            id = "you_ni",
            title = "〜ように",
            formula = "Kamus / Nai + ように",
            explanation = "Pola harapan atau tujuan: agar / supaya suatu kondisi dapat terwujud."
        ),
        DetectedGrammarPattern(
            id = "to_omou",
            title = "〜とおもいます",
            formula = "Bentuk Biasa + とおもいます",
            explanation = "Pola mengemukakan opini atau dugaan pribadi pembicara."
        ),
        DetectedGrammarPattern(
            id = "ba_conditional",
            title = "〜ば",
            formula = "Bentuk Pengandaian (Ba-form)",
            explanation = "Pola pengandaian syarat logis: jika kondisi ini terjadi, maka..."
        )
    )

    /**
     * Mendeteksi pola tata bahasa dominan dari kalimat hiragana.
     */
    fun detectPattern(sentenceKana: String): DetectedGrammarPattern? {
        val clean = sentenceKana.trim()

        return when {
            clean.contains("ないでください") -> find("naide")
            clean.contains("てください") -> find("te_kudasai")
            clean.contains("てから") -> find("te_kara")
            clean.contains("たら") -> find("tara")
            clean.contains("ので") -> find("node")
            clean.contains("ながら") -> find("nagara")
            clean.contains("たいです") || clean.contains("たくないです") -> find("tai_desu")
            clean.contains("ほしいです") || clean.contains("ほしくない") -> find("hoshii")
            clean.contains("ています") || clean.contains("ていました") -> find("te_iru")
            clean.contains("てもいい") || clean.contains("ても") -> find("te_mo")
            clean.contains("ほど") -> find("hodo")
            clean.contains("ように") -> find("you_ni")
            clean.contains("とおもいます") || clean.contains("とおもって") -> find("to_omou")
            clean.contains("から、") || clean.contains("から。") || clean.endsWith("から") -> find("kara_reason")
            clean.contains("れば") -> find("ba_conditional")
            else -> null
        }
    }

    fun getAllTrackedPatterns(): List<DetectedGrammarPattern> = PATTERNS

    fun find(id: String): DetectedGrammarPattern? = PATTERNS.find { it.id == id }
}
