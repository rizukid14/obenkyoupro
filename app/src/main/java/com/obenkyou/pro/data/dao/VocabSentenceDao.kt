package com.obenkyou.pro.data.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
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

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertSentences(sentences: List<VocabSentenceEntity>)

    @Query("DELETE FROM vocab_sentences WHERE vocabId = :vocabId")
    suspend fun deleteSentencesForVocab(vocabId: Int)

    @Query("SELECT COUNT(*) FROM vocab_sentences")
    suspend fun countSentences(): Int
}
