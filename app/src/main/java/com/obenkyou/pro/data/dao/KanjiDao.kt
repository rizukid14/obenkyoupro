package com.obenkyou.pro.data.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Transaction
import com.obenkyou.pro.data.entity.CompoundEntity
import com.obenkyou.pro.data.entity.KanjiEntity
import com.obenkyou.pro.data.entity.VocabEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface KanjiDao {

    @Query("SELECT * FROM kanji ORDER BY rank ASC")
    fun getAllKanji(): Flow<List<KanjiEntity>>

    @Query("SELECT * FROM kanji WHERE jlptLevel = :level ORDER BY rank ASC")
    fun getKanjiByLevel(level: Int): Flow<List<KanjiEntity>>

    @Query("SELECT * FROM kanji WHERE grade = :grade ORDER BY rank ASC")
    fun getKanjiByGrade(grade: Int): Flow<List<KanjiEntity>>

    @Query("SELECT * FROM kanji WHERE kanji = :kanjiChar LIMIT 1")
    suspend fun getKanji(kanjiChar: String): KanjiEntity?

    @Query("SELECT * FROM kanji_compounds WHERE parentKanji = :parentKanji ORDER BY frequencyOrder ASC")
    fun getCompounds(parentKanji: String): Flow<List<CompoundEntity>>

    @Query("SELECT * FROM kanji_compounds WHERE parentKanji = :parentKanji ORDER BY frequencyOrder ASC")
    suspend fun getCompoundsSync(parentKanji: String): List<CompoundEntity>

    @Query("SELECT * FROM vocabulary WHERE (word LIKE '%' || :parentKanji || '%' OR kanjiComponents LIKE '%' || :parentKanji || '%') ORDER BY jlptLevel DESC, LENGTH(word) ASC LIMIT 25")
    suspend fun getVocabCompoundsForKanji(parentKanji: String): List<VocabEntity>

    @Query("SELECT * FROM kanji WHERE kanji LIKE '%' || :query || '%' OR meaningId LIKE '%' || :query || '%' OR meaningEn LIKE '%' || :query || '%' OR onyomi LIKE '%' || :query || '%' OR kunyomi LIKE '%' || :query || '%'")
    fun searchKanji(query: String): Flow<List<KanjiEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertKanjiList(list: List<KanjiEntity>)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertCompounds(list: List<CompoundEntity>)

    @Query("SELECT COUNT(*) FROM kanji")
    suspend fun getKanjiCount(): Int

    @Query("SELECT COUNT(*) FROM kanji")
    fun getKanjiCountFlow(): Flow<Int>
}
