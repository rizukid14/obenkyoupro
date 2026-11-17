package com.obenkyou.pro.data.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import com.obenkyou.pro.data.entity.VocabSentenceEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface VocabSentenceDao {

    @Query("SELECT * FROM vocab_sentences WHERE vocabId = :vocabId ORDER BY orderIndex ASC")
    fun getSentencesForVocab(vocabId: Int): Flow<List<VocabSentenceEntity>>

    @Query("SELECT * FROM vocab_sentences WHERE word = :word ORDER BY orderIndex ASC")
    fun getSentencesForWord(word: String): Flow<List<VocabSentenceEntity>>

    @Query("SELECT * FROM vocab_sentences WHERE vocabId = :vocabId ORDER BY orderIndex ASC")
    suspend fun getSentencesForVocabSync(vocabId: Int): List<VocabSentenceEntity>

    @Query("SELECT * FROM vocab_sentences WHERE vocabId IN (:vocabIds) ORDER BY vocabId, orderIndex ASC")
    suspend fun getSentencesForVocabIdsSync(vocabIds: List<Int>): List<VocabSentenceEntity>

    @Query("SELECT * FROM vocab_sentences WHERE word IN (:words) ORDER BY word, orderIndex ASC")
    suspend fun getSentencesForWordsSync(words: List<String>): List<VocabSentenceEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertSentence(sentence: VocabSentenceEntity): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertSentences(sentences: List<VocabSentenceEntity>)

    @Update
    suspend fun updateSentence(sentence: VocabSentenceEntity)

    @Query("DELETE FROM vocab_sentences WHERE vocabId = :vocabId AND orderIndex = :orderIndex")
    suspend fun deleteSentenceByOrder(vocabId: Int, orderIndex: Int)

    @Query("DELETE FROM vocab_sentences WHERE vocabId = :vocabId")
    suspend fun deleteSentencesForVocab(vocabId: Int)

    @Query("SELECT COUNT(*) FROM vocab_sentences")
    suspend fun countSentences(): Int

    @Query("""
        SELECT s.* FROM vocab_sentences s
        INNER JOIN vocabulary v ON s.vocabId = v.id
        WHERE (:jlptLevel = 0 OR v.jlptLevel = :jlptLevel)
          AND s.sentenceJa NOT LIKE '%\_%' ESCAPE '\'
          AND s.sentenceKana NOT LIKE '%\_%' ESCAPE '\'
        ORDER BY RANDOM()
        LIMIT :limit
    """)
    suspend fun getSentencesByLevelSync(jlptLevel: Int, limit: Int = 150): List<VocabSentenceEntity>
}
