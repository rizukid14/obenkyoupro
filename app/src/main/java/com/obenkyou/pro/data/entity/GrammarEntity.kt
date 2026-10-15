package com.obenkyou.pro.data.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "grammar")
data class GrammarEntity(
    @PrimaryKey
    val id: String,                // "g_n5_01", etc.
    val title: String,             // Misal: "〜てください (~te kudasai)"
    val formula: String,           // Rumus: "Kata Kerja bentuk -Te + kudasai"
    val meaningId: String,         // Arti: "Tolong... / Silakan..."
    val jlptLevel: Int,            // 5, 4, 3, 2, 1
    val explanationId: String,     // Penjelasan detail
    val exampleJa: String,         // Contoh kalimat
    val exampleKana: String,       // Pembacaan kana
    val exampleId: String          // Terjemahan contoh kalimat
)
