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
            vocab
                .filter { it.getKanjiList().isNotEmpty() }
                .sortedByDescending { stats[AppDatabase.statKey("VOCAB", it.word)] ?: StatisticalWeightEngine.INITIAL_WEIGHT }
                .take(limit)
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
            kanji
                .sortedByDescending { stats[AppDatabase.statKey("KANJI", it.kanji)] ?: StatisticalWeightEngine.INITIAL_WEIGHT }
                .take(limit)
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
            grammar
                .sortedByDescending { stats[AppDatabase.statKey("GRAMMAR", it.id)] ?: StatisticalWeightEngine.INITIAL_WEIGHT }
                .take(limit)
                .map { it.title }
        }

        "PARTICLE" -> {
            // Catatan: tabel particles tidak menyimpan kolom level JLPT, jadi tidak bisa
            // disaring per level. Urutannya murni dari bobot statistik (paling sering salah).
            val particles = database.particleDao().getAllParticles().first()
            val stats = database.userStatDao().getStatsByCategory("PARTICLE").first()
                .associateBy({ it.itemId }, { it.statisticalWeight })
            particles
                .sortedByDescending { stats[AppDatabase.statKey("PARTICLE", it.particle)] ?: StatisticalWeightEngine.INITIAL_WEIGHT }
                .take(limit)
                .map { it.particle }
        }

        else -> emptyList()
    }
}
