package com.obenkyou.pro.data.entity

import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey

/**
 * Entitas soal latihan susun kalimat cerdas Kumi-tate (組み立て).
 * Menyimpan kalimat terverifikasi dengan pemotongan balok (chunks) deterministik per pola tata bahasa.
 */
@Entity(
    tableName = "kumitate_sentences",
    indices = [
        Index(value = ["grammarId"]),
        Index(value = ["jlptLevel"])
    ]
)
data class KumitateSentenceEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Int = 0,
    val grammarId: String,          // ID Pola Tata Bahasa (misal: "g_n5_01")
    val jlptLevel: Int,             // Level JLPT (5, 4, 3)
    val patternTitle: String,       // Judul Pola (misal: "〜たいです (~tai desu)")
    val patternFormula: String,     // Formula Tata Bahasa (misal: "Kata Kerja Stem (Masu-cut) + たいです")
    val sentenceJa: String,         // Kalimat Jepang dengan ruby furigana {Kanji|よみ}
    val sentenceKana: String,       // Pembacaan kana lengkap
    val sentenceRomaji: String,     // Romaji Hepburn ber-spasi alami
    val translationId: String,     // Terjemahan alami dalam Bahasa Indonesia
    val situation: String,         // Deskripsi situasi konteks kehidupan nyata
    val chunksJson: String,        // JSON array balok pre-cut terverifikasi beserta peran warnanya
    val orderIndex: Int            // Indeks urutan soal dalam pola
)
