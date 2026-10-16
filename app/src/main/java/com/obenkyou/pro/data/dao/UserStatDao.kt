package com.obenkyou.pro.data.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.obenkyou.pro.data.entity.UserStatEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface UserStatDao {

    @Query("SELECT * FROM user_stats WHERE itemId = :itemId LIMIT 1")
    suspend fun getStat(itemId: String): UserStatEntity?

    @Query("SELECT * FROM user_stats WHERE category = :category")
    fun getStatsByCategory(category: String): Flow<List<UserStatEntity>>

    @Query("SELECT * FROM user_stats")
    fun getAllStats(): Flow<List<UserStatEntity>>

    @Query("DELETE FROM user_stats WHERE itemId = :itemId")
    suspend fun deleteStat(itemId: String)

    @Query("SELECT count(*) FROM user_stats")
    suspend fun getCount(): Int

    @Query("SELECT count(*) FROM user_stats WHERE category = :category")
    suspend fun getCountByCategory(category: String): Int

    @Query("DELETE FROM user_stats WHERE category = :category")
    suspend fun deleteByCategory(category: String)

    @Query("DELETE FROM user_stats")
    suspend fun deleteAll()

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertOrUpdate(stat: UserStatEntity)
}
