package com.obenkyou.pro.data.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.obenkyou.pro.data.entity.VocabEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface VocabDao {

    @Query("SELECT * FROM vocabulary ORDER BY id ASC")
    fun getAllVocab(): Flow<List<VocabEntity>>

    @Query("SELECT * FROM vocabulary WHERE jlptLevel = :level ORDER BY id ASC")
    fun getVocabByLevel(level: Int): Flow<List<VocabEntity>>

    @Query("SELECT * FROM vocabulary WHERE id = :id LIMIT 1")
    suspend fun getVocabById(id: Int): VocabEntity?

    @Query("SELECT * FROM vocabulary WHERE word LIKE '%' || :query || '%' OR readingKana LIKE '%' || :query || '%' OR meaningId LIKE '%' || :query || '%' OR meaningEn LIKE '%' || :query || '%'")
    fun searchVocab(query: String): Flow<List<VocabEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertVocabList(list: List<VocabEntity>)

    @Query("SELECT COUNT(*) FROM vocabulary")
    suspend fun getVocabCount(): Int

    @Query("SELECT COUNT(*) FROM vocabulary")
    fun getVocabCountFlow(): Flow<Int>
}
