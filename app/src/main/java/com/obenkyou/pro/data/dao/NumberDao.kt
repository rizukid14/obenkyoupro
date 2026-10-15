package com.obenkyou.pro.data.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.obenkyou.pro.data.entity.NumberEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface NumberDao {

    @Query("SELECT * FROM numbers WHERE category = :category ORDER BY orderIndex ASC")
    fun getNumbersByCategory(category: String): Flow<List<NumberEntity>>

    @Query("SELECT * FROM numbers ORDER BY orderIndex ASC")
    fun getAllNumbers(): Flow<List<NumberEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertNumbers(list: List<NumberEntity>)

    @Query("SELECT COUNT(*) FROM numbers")
    suspend fun getNumbersCount(): Int

    @Query("SELECT COUNT(*) FROM numbers")
    fun getNumbersCountFlow(): Flow<Int>
}
