package com.obenkyou.pro.data.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.obenkyou.pro.data.entity.ParticleEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface ParticleDao {

    @Query("SELECT * FROM particles")
    fun getAllParticles(): Flow<List<ParticleEntity>>

    @Query("SELECT * FROM particles ORDER BY jlptLevel DESC")
    suspend fun getAllParticlesList(): List<ParticleEntity>

    @Query("SELECT * FROM particles WHERE jlptLevel = :level")
    fun getParticlesByLevel(level: Int): Flow<List<ParticleEntity>>

    @Query("SELECT * FROM particles WHERE particle = :particleChar LIMIT 1")
    suspend fun getParticle(particleChar: String): ParticleEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertParticles(list: List<ParticleEntity>)

    @Query("SELECT COUNT(*) FROM particles")
    suspend fun getParticlesCount(): Int

    @Query("SELECT COUNT(*) FROM particles")
    fun getParticlesCountFlow(): Flow<Int>
}
