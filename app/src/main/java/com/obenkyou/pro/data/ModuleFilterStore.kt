package com.obenkyou.pro.data

import android.content.Context
import android.content.SharedPreferences

/**
 * ModuleFilterStore: Menyimpan preferensi filter, pencarian, dan mode tampilan
 * untuk setiap modul (Kanji, Vocab, Kana, Grammar, Particle, Number).
 * Persisten antar navigasi (buka detail -> kembali, atau keluar ke menu utama -> buka lagi).
 */
object ModuleFilterStore {

    private const val PREFS = "obenkyou_module_filters"

    // Keys
    private const val KANJI_JLPT = "kanji_jlpt"
    private const val KANJI_SEARCH = "kanji_search"
    private const val KANJI_IS_GRID = "kanji_is_grid"
    private const val KANJI_MASTERY = "kanji_mastery"

    private const val VOCAB_JLPT = "vocab_jlpt"
    private const val VOCAB_SEARCH = "vocab_search"
    private const val VOCAB_MASTERY = "vocab_mastery"
    private const val VOCAB_IS_COMPACT = "vocab_is_compact"
    private const val VOCAB_LAST_INDEX = "vocab_last_index"
    private const val VOCAB_CHUNK_RANGE = "vocab_chunk_range"

    private const val GRAMMAR_JLPT = "grammar_jlpt"
    private const val GRAMMAR_SEARCH = "grammar_search"

    private const val PARTICLE_SEARCH = "particle_search"
    private const val NUMBER_SEARCH = "number_search"
    private const val KANA_CATEGORY = "kana_category"

    private fun prefs(context: Context): SharedPreferences =
        context.applicationContext.getSharedPreferences(PREFS, Context.MODE_PRIVATE)

    // ---- Kanji Filters ----
    fun getKanjiJlpt(context: Context): Int = prefs(context).getInt(KANJI_JLPT, 0)
    fun setKanjiJlpt(context: Context, level: Int) = prefs(context).edit().putInt(KANJI_JLPT, level).apply()

    fun getKanjiJlptSet(context: Context): Set<Int> {
        val raw = prefs(context).getString("${KANJI_JLPT}_set", null)
        if (raw != null) {
            return raw.split(",")
                .mapNotNull { it.trim().toIntOrNull() }
                .filter { it in 1..5 }
                .toSet()
        }
        val legacy = getKanjiJlpt(context)
        return if (legacy in 1..5) setOf(legacy) else emptySet()
    }

    fun setKanjiJlptSet(context: Context, levels: Set<Int>) {
        val valid = levels.filter { it in 1..5 }.toSet()
        val serialized = valid.joinToString(",")
        val legacySingle = if (valid.size == 1) valid.first() else 0
        prefs(context).edit()
            .putString("${KANJI_JLPT}_set", serialized)
            .putInt(KANJI_JLPT, legacySingle)
            .apply()
    }

    fun getKanjiSearch(context: Context): String = prefs(context).getString(KANJI_SEARCH, "").orEmpty()
    fun setKanjiSearch(context: Context, query: String) = prefs(context).edit().putString(KANJI_SEARCH, query).apply()

    fun getKanjiIsGrid(context: Context): Boolean = prefs(context).getBoolean(KANJI_IS_GRID, true)
    fun setKanjiIsGrid(context: Context, isGrid: Boolean) = prefs(context).edit().putBoolean(KANJI_IS_GRID, isGrid).apply()

    fun getKanjiMastery(context: Context): String = prefs(context).getString(KANJI_MASTERY, "ALL") ?: "ALL"
    fun setKanjiMastery(context: Context, mastery: String) = prefs(context).edit().putString(KANJI_MASTERY, mastery).apply()

    fun resetKanjiFilters(context: Context) {
        prefs(context).edit()
            .putInt(KANJI_JLPT, 0)
            .remove("${KANJI_JLPT}_set")
            .putString(KANJI_SEARCH, "")
            .putString(KANJI_MASTERY, "ALL")
            .apply()
    }

    // ---- Vocab Filters ----
    fun getVocabJlpt(context: Context): Int = prefs(context).getInt(VOCAB_JLPT, 0)
    fun setVocabJlpt(context: Context, level: Int) = prefs(context).edit().putInt(VOCAB_JLPT, level).apply()

    fun getVocabSearch(context: Context): String = prefs(context).getString(VOCAB_SEARCH, "").orEmpty()
    fun setVocabSearch(context: Context, query: String) = prefs(context).edit().putString(VOCAB_SEARCH, query).apply()

    fun getVocabMastery(context: Context): String = prefs(context).getString(VOCAB_MASTERY, "ALL") ?: "ALL"
    fun setVocabMastery(context: Context, mastery: String) = prefs(context).edit().putString(VOCAB_MASTERY, mastery).apply()

    fun getVocabIsCompact(context: Context): Boolean = prefs(context).getBoolean(VOCAB_IS_COMPACT, true)
    fun setVocabIsCompact(context: Context, isCompact: Boolean) = prefs(context).edit().putBoolean(VOCAB_IS_COMPACT, isCompact).apply()

    fun getVocabLastIndex(context: Context): Int = prefs(context).getInt(VOCAB_LAST_INDEX, 0)
    fun setVocabLastIndex(context: Context, index: Int) = prefs(context).edit().putInt(VOCAB_LAST_INDEX, index).apply()

    fun getVocabChunkRange(context: Context): Int = prefs(context).getInt(VOCAB_CHUNK_RANGE, 0)
    fun setVocabChunkRange(context: Context, range: Int) = prefs(context).edit().putInt(VOCAB_CHUNK_RANGE, range).apply()

    fun resetVocabFilters(context: Context) {
        prefs(context).edit()
            .putInt(VOCAB_JLPT, 0)
            .putString(VOCAB_SEARCH, "")
            .putString(VOCAB_MASTERY, "ALL")
            .putInt(VOCAB_CHUNK_RANGE, 0)
            .apply()
    }

    // ---- Grammar Filters ----
    fun getGrammarJlpt(context: Context): Int = prefs(context).getInt(GRAMMAR_JLPT, 0)
    fun setGrammarJlpt(context: Context, level: Int) = prefs(context).edit().putInt(GRAMMAR_JLPT, level).apply()

    fun getGrammarSearch(context: Context): String = prefs(context).getString(GRAMMAR_SEARCH, "").orEmpty()
    fun setGrammarSearch(context: Context, query: String) = prefs(context).edit().putString(GRAMMAR_SEARCH, query).apply()

    fun resetGrammarFilters(context: Context) {
        prefs(context).edit()
            .putInt(GRAMMAR_JLPT, 0)
            .putString(GRAMMAR_SEARCH, "")
            .apply()
    }

    // ---- Particle Filters ----
    fun getParticleSearch(context: Context): String = prefs(context).getString(PARTICLE_SEARCH, "").orEmpty()
    fun setParticleSearch(context: Context, query: String) = prefs(context).edit().putString(PARTICLE_SEARCH, query).apply()

    // ---- Number Filters ----
    fun getNumberSearch(context: Context): String = prefs(context).getString(NUMBER_SEARCH, "").orEmpty()
    fun setNumberSearch(context: Context, query: String) = prefs(context).edit().putString(NUMBER_SEARCH, query).apply()

    // ---- Kana Filters ----
    fun getKanaCategory(context: Context): String = prefs(context).getString(KANA_CATEGORY, "ALL") ?: "ALL"
    fun setKanaCategory(context: Context, category: String) = prefs(context).edit().putString(KANA_CATEGORY, category).apply()

    // ---- Test Kanji Level Selection (JLPT / Grade) ----
    private const val TEST_KANJI_LEVEL_TYPE = "test_kanji_level_type" // "JLPT" or "GRADE"
    private const val TEST_KANJI_LEVEL_VALUE = "test_kanji_level_value" // 0 = Semua, 5..1 = JLPT, 1..6/8 = Grade

    fun getTestKanjiLevelType(context: Context): String = prefs(context).getString(TEST_KANJI_LEVEL_TYPE, "JLPT") ?: "JLPT"
    fun setTestKanjiLevelType(context: Context, type: String) = prefs(context).edit().putString(TEST_KANJI_LEVEL_TYPE, type).apply()

    fun getTestKanjiLevelValue(context: Context): Int = prefs(context).getInt(TEST_KANJI_LEVEL_VALUE, 0)
    fun setTestKanjiLevelValue(context: Context, value: Int) = prefs(context).edit().putInt(TEST_KANJI_LEVEL_VALUE, value).apply()
}
