package com.obenkyou.pro.data.entity

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(
    tableName = "vocab_sentences",
    foreignKeys = [
        ForeignKey(
            entity = VocabEntity::class,
            parentColumns = ["id"],
            childColumns = ["vocabId"],
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [
        Index(value = ["vocabId"]),
        Index(value = ["word"])
    ]
)
data class VocabSentenceEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Int = 0,
    val vocabId: Int,              // ID relasi ke tabel vocabulary
    val word: String,              // Kata Jepang target (misal: "会う", "朝ご飯")
    val situation: String,         // Penjelasan situasi/konteks (misal: "Situasi: Janji temu dengan teman di stasiun")
    val sentenceJa: String,        // Kalimat bahasa Jepang
    val sentenceKana: String,      // Pembacaan kana
    val sentenceRomaji: String,    // Pembacaan romaji
    val translationId: String,     // Terjemahan bahasa Indonesia
    val orderIndex: Int            // Urutan contoh kalimat (1, 2, 3)
)
