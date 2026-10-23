package com.obenkyou.pro.domain.engine

/**
 * Satu sumber kebenaran (Single Source of Truth) untuk tabel Base XP berjenjang
 * di seluruh aplikasi Obenkyou Pro sesuai rencana implementasi §1B & §3.
 */
object XpEngine {

    enum class Module {
        KANA,
        NUMBER,
        PARTICLE,
        KANJI,
        VOCAB,
        GRAMMAR,
        AI_QUIZ
    }

    /**
     * Hitung Base XP per soal benar berdasarkan modul dan tingkat kesulitan.
     */
    fun getBaseXp(
        module: Module,
        jlptLevel: Int? = null,
        grade: Int? = null,
        isDokkai: Boolean = false
    ): Int = when (module) {
        Module.KANA, Module.NUMBER -> 5
        Module.PARTICLE -> 10
        Module.KANJI -> when (jlptLevel) {
            5, 4 -> 10
            3 -> 15
            2, 1 -> 20
            else -> when (grade) {
                1, 2 -> 10
                3, 4 -> 15
                else -> 20
            }
        }
        Module.VOCAB -> when (jlptLevel) {
            5, 4 -> 10
            3, 2 -> 15
            1 -> 20
            else -> 10
        }
        Module.GRAMMAR -> 20
        Module.AI_QUIZ -> if (isDokkai) 25 else 15
    }

    /**
     * Helper string-based overload untuk kemudahan pemanggilan.
     */
    fun getBaseXp(
        moduleName: String,
        jlptLevel: Int? = null,
        grade: Int? = null,
        isDokkai: Boolean = false
    ): Int {
        val mod = when (moduleName.uppercase()) {
            "KANA" -> Module.KANA
            "NUMBER" -> Module.NUMBER
            "PARTICLE" -> Module.PARTICLE
            "KANJI" -> Module.KANJI
            "VOCAB" -> Module.VOCAB
            "GRAMMAR" -> Module.GRAMMAR
            "AI_QUIZ", "AI" -> Module.AI_QUIZ
            else -> Module.VOCAB
        }
        return getBaseXp(mod, jlptLevel, grade, isDokkai)
    }

    /**
     * Base XP khusus Custom AI Test:
     * - Soal Cerita / Dokkai (bacaan panjang & pemahaman kontekstual): 25 XP
     * - Pilihan Ganda / Isian Rumpang / Kanji / Vocab / Grammar: 15 XP
     */
    fun getAiBaseXp(questionType: String): Int {
        return if (questionType.equals("STORY", ignoreCase = true)) 25 else 15
    }
}

/**
 * Rincian rincian bonus XP penyelesaian sesi kuis/latihan.
 */
data class SessionXpBreakdown(
    val completionBonus: Int,
    val accuracyBonus: Int,
    val perfectClearBonus: Int,
    val speedBonus: Int = 0,
    val totalBonusXp: Int
)
