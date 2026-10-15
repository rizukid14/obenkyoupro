package com.obenkyou.pro.data.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "user_stats")
data class UserStatEntity(
    @PrimaryKey
    val itemId: String,            // Karakter kanji, kata, atau kana id (harus unik lintas kategori)
    val category: String,          // "KANJI", "VOCAB", "KANA", "NUMBER", "PARTICLE", "GRAMMAR"
    val statisticalWeight: Int = 100, // Default 100 (Unseen), berkurang jika benar, bertambah jika salah
    val correctCount: Int = 0,
    val wrongCount: Int = 0,
    val lastTestedAt: Long = System.currentTimeMillis()
)
