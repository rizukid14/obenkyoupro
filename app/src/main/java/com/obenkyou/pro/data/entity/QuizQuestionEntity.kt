package com.obenkyou.pro.data.entity

import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey

/**
 * Bank Soal Kuis Komprehensif (Grammar, Particles, Vocabulary).
 * Menyimpan ratusan variasi soal kontekstual rumpang berkualitas tinggi
 * yang terhubung secara logis ke materi pokok melalui [targetItemId].
 */
@Entity(
    tableName = "quiz_questions",
    indices = [
        Index(value = ["module", "jlptLevel"]),
        Index(value = ["targetItemId"]),
        Index(value = ["module", "category"])
    ]
)
data class QuizQuestionEntity(
    @PrimaryKey
    val id: String,                     // ID unik, mis. "q_g_n5_01_1", "q_part_wa_01", "q_voc_001"
    val module: String,                 // "GRAMMAR", "PARTICLE", "VOCAB"
    val targetItemId: String,           // ID relasi ke materi (mis. "g_n5_01", "は", "v_123")
    val category: String,               // Kategori (mis. "Lagi Pengen & Mau Minta Tolong", "Partikel Subjek")
    val jlptLevel: Int,                 // 5, 4, 3
    val questionJa: String,             // Kalimat soal rumpang: "今晩、映画を [ _____ ] たいです。"
    val questionKana: String,           // Pembacaan kana
    val translationId: String,          // Terjemahan kontekstual bahasa Indonesia
    val correctAnswer: String,          // Kunci jawaban: "見"
    val options: String,                // Opsi pilihan ganda dipisahkan koma: "見, 食べ, 飲み, 行き"
    val explanation: String             // Pembahasan tata bahasa / partikel / kata
) {
    fun getOptionsList(): List<String> =
        if (options.isBlank()) emptyList() else options.split(",").map { it.trim() }
}
