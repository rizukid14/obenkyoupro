package com.obenkyou.pro.domain.engine

import com.obenkyou.pro.data.AppDatabase
import com.obenkyou.pro.data.entity.KumitateSentenceEntity
import com.obenkyou.pro.data.entity.UserStatEntity
import kotlinx.coroutines.flow.first
import org.json.JSONArray

/**
 * Engine penyusun sesi kuis Kumi-tate (Sentence Assembly).
 * Memilih kalimat terverifikasi (pre-seeded per pola grammar) atau kalimat tersegmentasi dinamis.
 */
object ChunkingSessionEngine {

    suspend fun createSession(
        database: AppDatabase,
        jlptLevel: Int = 0,
        targetCount: Int = 8
    ): List<SegmentedSentence> {
        val kumitateDao = database.kumitateSentenceDao()
        val statDao = database.userStatDao()

        // Ambil riwayat bobot statistik untuk kategori KUMITATE
        val kumitateStats = runCatching {
            statDao.getStatsByCategory("KUMITATE").first()
        }.getOrDefault(emptyList()).associateBy({ it.itemId }, { it.statisticalWeight })

        // 1. Coba ambil kalimat pre-seeded yang sudah dipotong rapi (KumitateSentenceEntity)
        val preSeededEntities = runCatching {
            kumitateDao.getSentencesByLevelSync(jlptLevel, limit = 100)
        }.getOrDefault(emptyList())

        val preSeededSentences = preSeededEntities.mapNotNull { entity ->
            parsePreSeeded(entity)
        }

        // Jika data pre-seeded mencukupi (misal >= targetCount), prioritaskan sepenuhnya dengan Weighted Random
        if (preSeededSentences.size >= targetCount) {
            val sampled = StatisticalWeightEngine.sampleWeightedItems(preSeededSentences, targetCount) { sentence ->
                val patternId = sentence.detectedPattern?.id
                if (patternId != null) {
                    val key = AppDatabase.statKey("KUMITATE", patternId)
                    kumitateStats[key] ?: StatisticalWeightEngine.INITIAL_WEIGHT
                } else {
                    StatisticalWeightEngine.INITIAL_WEIGHT
                }
            }
            return sampled.shuffled()
        }

        // 2. Fallback untuk level/pola yang belum ter-seed: tarik dari vocabSentenceDao
        val sentenceDao = database.vocabSentenceDao()
        val rawCandidates = sentenceDao.getSentencesByLevelSync(jlptLevel, limit = 150)
        val dynamicSentences = rawCandidates.mapNotNull { raw ->
            ChunkSegmentationEngine.segmentSentence(
                id = raw.id,
                sentenceJa = raw.sentenceJa,
                sentenceKana = raw.sentenceKana,
                sentenceRomaji = raw.sentenceRomaji,
                translationId = raw.translationId,
                situation = raw.situation
            )
        }

        val combinedPool = (preSeededSentences + dynamicSentences).distinctBy { it.cleanSentenceJa }
        if (combinedPool.isEmpty()) return emptyList()

        val sampledPool = StatisticalWeightEngine.sampleWeightedItems(combinedPool, targetCount) { sentence ->
            val patternId = sentence.detectedPattern?.id
            if (patternId != null) {
                val key = AppDatabase.statKey("KUMITATE", patternId)
                kumitateStats[key] ?: StatisticalWeightEngine.INITIAL_WEIGHT
            } else {
                StatisticalWeightEngine.INITIAL_WEIGHT
            }
        }

        return sampledPool.shuffled()
    }

    private fun parsePreSeeded(entity: KumitateSentenceEntity): SegmentedSentence? {
        return runCatching {
            val jsonArr = JSONArray(entity.chunksJson)
            val chunks = (0 until jsonArr.length()).map { i ->
                val obj = jsonArr.getJSONObject(i)
                val textKanji = obj.getString("textKanji")
                val textKana = obj.getString("textKana")
                val roleStr = obj.optString("role", "OBJECT_NOUN")
                val role = runCatching { GrammaticalRole.valueOf(roleStr) }.getOrDefault(GrammaticalRole.OBJECT_NOUN)
                val hint = obj.optString("hint", "").ifBlank { obj.optString("meaningHint", "") }
                SentenceChunk(
                    id = i + 1,
                    textKana = textKana,
                    textKanji = textKanji,
                    role = role,
                    originalIndex = i,
                    meaningHint = hint
                )
            }

            if (chunks.isEmpty()) return null

            val pattern = DetectedGrammarPattern(
                id = entity.grammarId,
                title = entity.patternTitle,
                formula = entity.patternFormula,
                explanation = entity.situation
            )

            SegmentedSentence(
                id = entity.id,
                originalSentenceJa = entity.sentenceJa,
                cleanSentenceJa = ChunkSegmentationEngine.stripFurigana(entity.sentenceJa),
                cleanSentenceKana = entity.sentenceKana,
                romaji = entity.sentenceRomaji,
                translationId = entity.translationId,
                situation = entity.situation,
                chunks = chunks,
                detectedPattern = pattern
            )
        }.getOrNull()
    }
}
