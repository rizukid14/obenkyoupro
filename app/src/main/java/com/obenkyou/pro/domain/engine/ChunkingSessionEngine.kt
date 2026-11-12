package com.obenkyou.pro.domain.engine

import com.obenkyou.pro.data.AppDatabase
import com.obenkyou.pro.data.entity.UserStatEntity
import kotlinx.coroutines.flow.first

/**
 * Engine penyusun sesi kuis Kumi-tate (Sentence Assembly).
 * Memilih kalimat tersegmentasi secara cerdas menggunakan bobot adaptif (Statistical Weight Engine).
 */
object ChunkingSessionEngine {

    suspend fun createSession(
        database: AppDatabase,
        jlptLevel: Int = 0,
        targetCount: Int = 10
    ): List<SegmentedSentence> {
        val sentenceDao = database.vocabSentenceDao()
        val statDao = database.userStatDao()

        // Ambil riwayat bobot statistik untuk kategori KUMITATE
        val kumitateStats = runCatching {
            statDao.getStatsByCategory("KUMITATE").first()
        }.getOrDefault(emptyList()).associateBy({ it.itemId }, { it.statisticalWeight })

        // Tarik kandidat kalimat dari database (pool ~150-200 kalimat)
        val rawCandidates = sentenceDao.getSentencesByLevelSync(jlptLevel, limit = 200)

        // Segmentasikan setiap kandidat secara runtime
        val validSentences = rawCandidates.mapNotNull { raw ->
            ChunkSegmentationEngine.segmentSentence(
                id = raw.id,
                sentenceJa = raw.sentenceJa,
                sentenceKana = raw.sentenceKana,
                sentenceRomaji = raw.sentenceRomaji,
                translationId = raw.translationId,
                situation = raw.situation
            )
        }

        if (validSentences.isEmpty()) return emptyList()

        // Seleksi tertimbang: pola yang bobotnya tinggi (sering salah / belum dikuasai)
        // mendapat probabilitas lebih tinggi untuk muncul
        val weightedPool = validSentences.shuffled().sortedByDescending { sentence ->
            val patternId = sentence.detectedPattern?.id
            if (patternId != null) {
                val key = AppDatabase.statKey("KUMITATE", patternId)
                kumitateStats[key] ?: StatisticalWeightEngine.INITIAL_WEIGHT
            } else {
                StatisticalWeightEngine.INITIAL_WEIGHT
            }
        }

        return weightedPool.take(targetCount).shuffled()
    }
}
