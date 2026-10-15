package com.obenkyou.pro.data.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "vocabulary")
data class VocabEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Int = 0,
    val word: String,              // Kata Jepang (misal: "経済", "学校")
    val readingKana: String,       // Pembacaan Kana (misal: "けいざい")
    val readingRomaji: String,     // Pembacaan Romaji (misal: "keizai")
    val meaningId: String,         // Arti bahasa Indonesia (misal: "Ekonomi / Keuangan")
    val meaningEn: String,         // Arti bahasa Inggris (misal: "Economy / Economics")
    val jlptLevel: Int,            // 5, 4, 3, 2, 1
    val kanjiComponents: String    // Elemen kanji dipisahkan koma (misal: "経,済")
) {
    fun getKanjiList(): List<String> {
        return if (kanjiComponents.isBlank()) emptyList()
        else kanjiComponents.split(",").map { it.trim() }.filter { it.isNotEmpty() }
    }
}
