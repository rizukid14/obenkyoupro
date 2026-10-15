package com.obenkyou.pro.data.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "kanji")
data class KanjiEntity(
    @PrimaryKey
    val kanji: String,
    val onyomi: String,           // Katakana (misal: "ウ")
    val kunyomi: String,          // Hiragana (misal: "いえ, のき" atau "-")
    val meaningId: String,        // Bahasa Indonesia (misal: "Langit-langit / Alam semesta")
    val meaningEn: String,        // English (misal: "Eaves / Roof / Universe")
    val jlptLevel: Int,           // 5, 4, 3, 2, 1
    val grade: Int,               // 1-6 (Kyouiku), 8/9 (Jouyou)
    val rank: Int,                // Frekuensi kemunculan (contoh: 883)
    val skipCode: String,         // SKIP pattern (contoh: "2-3-3")
    val strokeCount: Int,         // Jumlah goresan (contoh: 6)
    
    // 8 Obenkyou Classical Dictionary Indices:
    val nelsonClassic: Int = 0,   // Nelson Classic index (contoh: 1280)
    val newNelson: Int = 0,       // New Nelson index (contoh: 1309)
    val halpernNjecd: Int = 0,    // Halpern NJECD index (contoh: 2175)
    val halpernKkld: Int = 0,     // Halpern KKLD index (contoh: 1377)
    val rtkHeisig: Int = 0,       // Remembering The Kanji (contoh: 1656)
    val kanjiInContext: Int = 0,  // Kanji in Context (contoh: 1252)
    val aNewDictUsage: Int = 0,   // A New Dictionary of Kanji Usage (contoh: 757)
    val lesKanjisTete: Int = 0    // Les Kanjis dans la tête (contoh: 1672)
)
