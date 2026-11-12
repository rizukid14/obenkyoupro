package com.obenkyou.pro.domain.engine

import com.obenkyou.pro.data.AppDatabase
import kotlinx.coroutines.flow.first

/**
 * Memilih item TERLEMAH untuk sebuah kategori & level JLPT, diurut bobot statistik tertinggi
 * (paling sering salah).
 *
 * Dipakai Custom AI Test: item yang bobotnya masih tinggi dikirim ke AI sebagai bahan soal,
 * sehingga soal mengenai materi yang memang perlu dilatih user — bukan item acak. AI tetap
 * yang menulis pertanyaannya; engine ini hanya memilih bahannya dari database lokal.
 */
object WeakItemSelector {

    /**
     * @param jlptInt level JLPT (5..1). Nilai 0 berarti semua level.
     * @return label item siap pakai di prompt AI, mis. "経済 (けいざい)" atau "生 (hidup)".
     */
    suspend fun selectWeakItems(
        database: AppDatabase,
        category: String,
        jlptInt: Int,
        limit: Int = 15
    ): List<String> = when (category.uppercase()) {
        "VOCAB" -> {
            val vocab = if (jlptInt == 0) {
                database.vocabDao().getAllVocab().first()
            } else {
                database.vocabDao().getVocabByLevel(jlptInt).first()
            }
            val stats = database.userStatDao().getStatsByCategory("VOCAB").first()
                .associateBy({ it.itemId }, { it.statisticalWeight })
            val kanjiVocab = vocab.filter { it.getKanjiList().isNotEmpty() }.ifEmpty { vocab }
            val weak = kanjiVocab.filter { (stats[AppDatabase.statKey("VOCAB", it.word)] ?: StatisticalWeightEngine.INITIAL_WEIGHT) > StatisticalWeightEngine.INITIAL_WEIGHT }.shuffled()
            val remaining = (kanjiVocab - weak.toSet()).shuffled()
            (weak + remaining)
                .take(limit)
                .shuffled()
                .map { "${it.word} (${it.readingKana})" }
        }

        "KANJI" -> {
            val kanji = if (jlptInt == 0) {
                database.kanjiDao().getAllKanji().first()
            } else {
                database.kanjiDao().getKanjiByLevel(jlptInt).first()
            }
            val stats = database.userStatDao().getStatsByCategory("KANJI").first()
                .associateBy({ it.itemId }, { it.statisticalWeight })
            val weak = kanji.filter { (stats[AppDatabase.statKey("KANJI", it.kanji)] ?: StatisticalWeightEngine.INITIAL_WEIGHT) > StatisticalWeightEngine.INITIAL_WEIGHT }.shuffled()
            val remaining = (kanji - weak.toSet()).shuffled()
            (weak + remaining)
                .take(limit)
                .shuffled()
                .map { "${it.kanji} (${it.meaningId.ifBlank { it.meaningEn }})" }
        }

        "GRAMMAR" -> {
            val grammar = if (jlptInt == 0) {
                database.grammarDao().getAllGrammar().first()
            } else {
                database.grammarDao().getGrammarByLevel(jlptInt).first()
            }
            val stats = database.userStatDao().getStatsByCategory("GRAMMAR").first()
                .associateBy({ it.itemId }, { it.statisticalWeight })
            val weak = grammar.filter { (stats[AppDatabase.statKey("GRAMMAR", it.id)] ?: StatisticalWeightEngine.INITIAL_WEIGHT) > StatisticalWeightEngine.INITIAL_WEIGHT }.shuffled()
            val remaining = (grammar - weak.toSet()).shuffled()
            (weak + remaining)
                .take(limit)
                .shuffled()
                .map { it.title }
        }

        "PARTICLE" -> {
            val allParticles = database.particleDao().getAllParticles().first()
            val particles = if (jlptInt == 0) {
                allParticles
            } else {
                allParticles.filter { it.jlptLevel == jlptInt }.ifEmpty { allParticles }
            }
            val stats = database.userStatDao().getStatsByCategory("PARTICLE").first()
                .associateBy({ it.itemId }, { it.statisticalWeight })
            val weak = particles.filter { (stats[AppDatabase.statKey("PARTICLE", it.particle)] ?: StatisticalWeightEngine.INITIAL_WEIGHT) > StatisticalWeightEngine.INITIAL_WEIGHT }.shuffled()
            val remaining = (particles - weak.toSet()).shuffled()
            (weak + remaining)
                .take(limit)
                .shuffled()
                .map { it.particle }
        }

        "KUMITATE" -> {
            val allPatterns = GrammarPatternDetector.getAllTrackedPatterns()
            val stats = database.userStatDao().getStatsByCategory("KUMITATE").first()
                .associateBy({ it.itemId }, { it.statisticalWeight })
            val weak = allPatterns.filter { (stats[AppDatabase.statKey("KUMITATE", it.id)] ?: StatisticalWeightEngine.INITIAL_WEIGHT) > StatisticalWeightEngine.INITIAL_WEIGHT }.shuffled()
            val remaining = (allPatterns - weak.toSet()).shuffled()
            (weak + remaining)
                .take(limit)
                .shuffled()
                .map { "${it.title} (${it.formula})" }
        }

        else -> emptyList()
    }
}
