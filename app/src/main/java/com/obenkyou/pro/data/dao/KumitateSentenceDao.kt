package com.obenkyou.pro.data.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.obenkyou.pro.data.entity.KumitateSentenceEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface KumitateSentenceDao {

    @Query("SELECT * FROM kumitate_sentences WHERE grammarId = :grammarId ORDER BY orderIndex ASC")
    fun getSentencesByGrammar(grammarId: String): Flow<List<KumitateSentenceEntity>>

    @Query("SELECT * FROM kumitate_sentences WHERE grammarId = :grammarId ORDER BY orderIndex ASC")
    suspend fun getSentencesByGrammarSync(grammarId: String): List<KumitateSentenceEntity>

    @Query("""
        SELECT * FROM kumitate_sentences
        WHERE (:jlptLevel = 0 OR jlptLevel = :jlptLevel)
        ORDER BY RANDOM()
        LIMIT :limit
    """)
    suspend fun getSentencesByLevelSync(jlptLevel: Int, limit: Int = 100): List<KumitateSentenceEntity>

    @Query("SELECT COUNT(*) FROM kumitate_sentences WHERE (:jlptLevel = 0 OR jlptLevel = :jlptLevel)")
    suspend fun countSentences(jlptLevel: Int = 0): Int

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertSentences(sentences: List<KumitateSentenceEntity>)

    @Query("DELETE FROM kumitate_sentences WHERE grammarId = :grammarId")
    suspend fun deleteByGrammar(grammarId: String)
}
