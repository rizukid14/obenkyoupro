package com.obenkyou.pro.data.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "numbers")
data class NumberEntity(
    @PrimaryKey
    val id: String,                // "num_1", "counter_ko_1", etc.
    val arabic: String,            // "1", "100", "1 buah", etc.
    val kanji: String,             // "一", "百", "一個"
    val kana: String,              // "いち", "ひゃく", "いっこ"
    val romaji: String,            // "ichi", "hyaku", "ikko"
    val meaningId: String,         // "Satu", "Seratus", "Satu buah"
    val category: String,          // "BASIC", "COUNTER", "LARGE_NUMBERS"
    val orderIndex: Int
)
