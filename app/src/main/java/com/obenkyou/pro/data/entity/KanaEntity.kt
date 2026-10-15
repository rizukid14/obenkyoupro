package com.obenkyou.pro.data.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "kana")
data class KanaEntity(
    @PrimaryKey
    val id: String,                // Unik: misal "hira_a", "kata_a"
    val character: String,         // "あ", "ア"
    val romaji: String,            // "a"
    val type: String,              // "HIRAGANA", "KATAKANA"
    val category: String,          // "SEION", "DAKUON", "HANDAKUON", "YOUON"
    val row: String,               // "A", "KA", "SA", "TA", "NA", dsb.
    val orderIndex: Int
)
