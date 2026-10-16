package com.obenkyou.pro.data

import android.content.Context
import com.google.gson.Gson

/**
 * Satu baris riwayat: item yang pernah dijadikan soal pada sebuah sesi tes,
 * lengkap dengan hasilnya dan jawaban benar/pilihan user.
 */
data class HistoryEntry(
    val itemId: String,
    val displayName: String,
    val category: String,
    val correct: Boolean,
    val correctAnswer: String = "",
    val selectedAnswer: String? = null,
    val timestamp: Long = System.currentTimeMillis()
)

/**
 * Menyimpan riwayat soal lintas sesi di SharedPreferences (JSON), tanpa mengubah
 * skema Room (sehingga data progres lama tidak terhapus).
 */
object HistoryStore {
    private const val PREFS = "obenkyou_history"
    private const val KEY = "entries"
    private const val MAX_ENTRIES = 300

    private val gson = Gson()

    private fun prefs(context: Context) =
        context.applicationContext.getSharedPreferences(PREFS, Context.MODE_PRIVATE)

    fun getAll(context: Context): List<HistoryEntry> {
        val json = prefs(context).getString(KEY, null) ?: return emptyList()
        return runCatching {
            gson.fromJson(json, Array<HistoryEntry>::class.java)?.toList() ?: emptyList()
        }.getOrDefault(emptyList())
    }

    /** Tambahkan hasil satu sesi tes ke depan riwayat, dibatasi [MAX_ENTRIES] entri terbaru. */
    fun appendAll(context: Context, entries: List<HistoryEntry>) {
        if (entries.isEmpty()) return
        val merged = (entries.asReversed() + getAll(context)).take(MAX_ENTRIES)
        prefs(context).edit().putString(KEY, gson.toJson(merged)).apply()
    }

    fun clear(context: Context) {
        prefs(context).edit().remove(KEY).apply()
    }

    /**
     * Hapus satu entri riwayat. Entri dicocokkan lewat (itemId, category, timestamp) karena
     * kombinasi itulah yang unik: satu item hanya tercatat sekali per sesi, dan waktu jawabnya
     * berbeda tiap soal.
     *
     * @return daftar riwayat terbaru setelah penghapusan, supaya pemanggil tidak perlu membacanya ulang.
     */
    fun remove(context: Context, entry: HistoryEntry): List<HistoryEntry> {
        val remaining = getAll(context).toMutableList()
        val index = remaining.indexOfFirst {
            it.itemId == entry.itemId &&
                it.category == entry.category &&
                it.timestamp == entry.timestamp
        }
        if (index < 0) return remaining

        remaining.removeAt(index)
        prefs(context).edit().putString(KEY, gson.toJson(remaining)).apply()
        return remaining
    }

    /**
     * Buang SEMUA entri riwayat satu item. Dipakai ketika progres item tersebut direset:
     * kalau entri lama dibiarkan, `ObenkyouApp` akan memulihkan kembali progres itu dari
     * riwayat setiap kali `user_stats` kosong.
     */
    fun removeItems(context: Context, category: String, itemId: String): List<HistoryEntry> {
        val remaining = getAll(context).filterNot { it.category == category && it.itemId == itemId }
        prefs(context).edit().putString(KEY, gson.toJson(remaining)).apply()
        return remaining
    }

    /**
     * Buang seluruh entri riwayat satu kategori (mis. saat reset progres modul Kanji).
     * Alasan sama seperti [removeItems]: menjaga agar progres yang sudah direset tidak
     * dipulihkan kembali dari riwayat.
     */
    fun removeCategory(context: Context, category: String): List<HistoryEntry> {
        val remaining = getAll(context).filterNot { it.category == category }
        prefs(context).edit().putString(KEY, gson.toJson(remaining)).apply()
        return remaining
    }
}
