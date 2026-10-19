package com.obenkyou.pro.data.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.obenkyou.pro.data.entity.GrammarEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface GrammarDao {

    @Query("SELECT * FROM grammar ORDER BY jlptLevel DESC")
    fun getAllGrammar(): Flow<List<GrammarEntity>>

    @Query("SELECT * FROM grammar WHERE jlptLevel = :level")
    fun getGrammarByLevel(level: Int): Flow<List<GrammarEntity>>

    @Query("SELECT * FROM grammar WHERE id = :id LIMIT 1")
    suspend fun getGrammarById(id: String): GrammarEntity?

    @Query("SELECT * FROM grammar WHERE id = :id LIMIT 1")
    fun getGrammarByIdFlow(id: String): Flow<GrammarEntity?>

    @Query("SELECT * FROM grammar WHERE category = :category ORDER BY jlptLevel DESC")
    fun getGrammarByCategory(category: String): Flow<List<GrammarEntity>>

    @Query("SELECT * FROM grammar WHERE jlptLevel = :level AND category = :category")
    fun getGrammarByLevelAndCategory(level: Int, category: String): Flow<List<GrammarEntity>>

    @Query("SELECT * FROM grammar ORDER BY jlptLevel DESC")
    suspend fun getAllGrammarList(): List<GrammarEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertGrammar(list: List<GrammarEntity>)

    @Query("SELECT COUNT(*) FROM grammar")
    suspend fun getGrammarCount(): Int

    @Query("SELECT COUNT(*) FROM grammar")
    fun getGrammarCountFlow(): Flow<Int>
}
