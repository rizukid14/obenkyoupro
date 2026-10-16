package com.obenkyou.pro.data.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "particles")
data class ParticleEntity(
    @PrimaryKey
    val particle: String,          // "は", "が", "を", "に", "で", "へ", "と", "も", "から", "まで"
    val functionSummary: String,   // Ringkasan fungsi (misal: "Penanda Topik Kalimat")
    val explanationId: String,     // Penjelasan detail dalam Bahasa Indonesia
    val exampleJa: String,         // Kalimat contoh Jepang (misal: "田中さん [は] 銀行員です。")
    val exampleKana: String,       // Pembacaan kana
    val exampleRomaji: String,     // Romaji
    val exampleId: String,         // Terjemahan contoh
    val testOptions: String,       // Opsi pilihan ganda dipisahkan koma, misal: "は,が,を,に"
    val jlptLevel: Int = 5         // Level JLPT (5 = N5 paling dasar, 4 = N4)
) {
    fun getOptionsList(): List<String> {
        return testOptions.split(",").map { it.trim() }
    }
}
