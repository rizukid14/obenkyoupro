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
    val explanationId: String,     // Penjelasan nuansa & rasa bahasa
    val exampleJa: String,         // Contoh kalimat
    val exampleKana: String,       // Pembacaan kana
    val exampleId: String,         // Terjemahan contoh kalimat
    val category: String = "Lainnya",          // Pengelompokan cerdas (misal: "Lagi Pengen & Mau Minta Tolong")
    val dialogueJa: String = "",               // Percakapan nyata 2 orang (Speaker A & B)
    val dialogueKana: String = "",             // Pembacaan kana percakapan
    val dialogueId: String = "",               // Terjemahan santai percakapan
    val testQuestionJa: String = "",           // Soal percakapan rumpang untuk kuis
    val testOptions: String = "",              // Opsi pilihan ganda dipisahkan koma
    val testExplanation: String = ""           // Pembahasan alasan jawaban benar
) {
    fun getOptionsList(): List<String> {
        return if (testOptions.isBlank()) emptyList()
        else testOptions.split(",").map { it.trim() }
    }
}

