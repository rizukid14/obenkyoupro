package com.obenkyou.pro.data.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.obenkyou.pro.data.entity.KanaEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface KanaDao {

    @Query("SELECT * FROM kana WHERE type = :type ORDER BY orderIndex ASC")
    fun getKanaByType(type: String): Flow<List<KanaEntity>>

    @Query("SELECT * FROM kana ORDER BY orderIndex ASC")
    fun getAllKana(): Flow<List<KanaEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertKanaList(list: List<KanaEntity>)

    @Query("SELECT COUNT(*) FROM kana")
    suspend fun getKanaCount(): Int

    @Query("SELECT COUNT(*) FROM kana WHERE type = :type")
    fun getKanaCountFlow(type: String): Flow<Int>
}
