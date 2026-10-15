package com.obenkyou.pro.data.entity

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(
    tableName = "kanji_compounds",
    foreignKeys = [
        ForeignKey(
            entity = KanjiEntity::class,
            parentColumns = ["kanji"],
            childColumns = ["parentKanji"],
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [Index(value = ["parentKanji"])]
)
data class CompoundEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Int = 0,
    val parentKanji: String,       // Kanji yang menjadi referensi (misal: "宇")
    val word: String,              // Kata majemuk (misal: "宇宙船")
    val readingKana: String,       // Kana (misal: "うちゅうせん")
    val readingRomaji: String,     // Romaji (misal: "uchūsen")
    val meaningId: String,         // Terjemahan Indonesia
    val meaningEn: String,         // Terjemahan Inggris
    val frequencyOrder: Int        // Urutan frekuensi penggunaan
)
