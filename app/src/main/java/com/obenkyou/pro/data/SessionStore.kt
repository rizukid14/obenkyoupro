package com.obenkyou.pro.data

import android.content.Context
import com.google.gson.Gson
import com.obenkyou.pro.ui.test.TestedItemResult

/** Snapshot sesi tes untuk fitur resume. */
data class SessionState(
    val index: Int,
    val score: Int,
    val errors: Int,
    val total: Int,
    val finished: Boolean
)

/**
 * Menyimpan progres sesi tes per (kategori, mode) di SharedPreferences —
 * sehingga keluar di tengah tes lalu masuk lagi tetap bisa lanjut.
 */
object SessionStore {

    private const val PREFS = "obenkyou_sessions"
    private val gson = Gson()

    private fun prefs(context: Context) =
        context.applicationContext.getSharedPreferences(PREFS, Context.MODE_PRIVATE)

    private fun key(category: String, mode: String) = "$category|$mode"

    fun load(context: Context, category: String, mode: String): SessionState? {
        val raw = prefs(context).getString(key(category, mode), null) ?: return null
        val p = raw.split(",")
        if (p.size != 5) return null
        return try {
            SessionState(p[0].toInt(), p[1].toInt(), p[2].toInt(), p[3].toInt(), p[4] == "1")
        } catch (_: Exception) {
            null
        }
    }

    fun save(context: Context, category: String, mode: String, state: SessionState) {
        prefs(context).edit().putString(
            key(category, mode),
            "${state.index},${state.score},${state.errors},${state.total},${if (state.finished) 1 else 0}"
        ).apply()
    }

    fun saveTestedItems(context: Context, category: String, mode: String, items: List<TestedItemResult>) {
        prefs(context).edit().putString(
            "${key(category, mode)}|items",
            gson.toJson(items)
        ).apply()
    }

    fun loadTestedItems(context: Context, category: String, mode: String): List<TestedItemResult> {
        val raw = prefs(context).getString("${key(category, mode)}|items", null) ?: return emptyList()
        return runCatching {
            gson.fromJson(raw, Array<TestedItemResult>::class.java)?.toList() ?: emptyList()
        }.getOrDefault(emptyList())
    }

    fun saveLockedItemIds(context: Context, category: String, mode: String, ids: List<String>) {
        prefs(context).edit().putString("${key(category, mode)}|locked_ids", ids.joinToString(",")).apply()
    }

    fun loadLockedItemIds(context: Context, category: String, mode: String): List<String> {
        val raw = prefs(context).getString("${key(category, mode)}|locked_ids", null) ?: return emptyList()
        if (raw.isBlank()) return emptyList()
        return raw.split(",")
    }

    fun clear(context: Context, category: String, mode: String) {
        prefs(context).edit()
            .remove(key(category, mode))
            .remove("${key(category, mode)}|items")
            .remove("${key(category, mode)}|locked_ids")
            .apply()
        clearFinishedInProcess(category, mode)
        clearFanfarePlayed(category, mode)
    }

    /**
     * Kunci sesi yang sudah tuntas pada proses yang sedang berjalan.
     *
     * Sesi tuntas masih boleh dipulihkan selama prosesnya hidup (misal rotasi layar) supaya
     * layar hasil tes tidak hilang, tetapi TIDAK boleh dipulihkan lagi setelah pengguna keluar
     * dari layar hasil atau saat aplikasi dibuka ulang. Kalau tidak, membuka modul tes
     * berikutnya akan langsung menampilkan layar hasil tes lama, bukan sesi baru.
     */
    private val finishedInProcess = mutableSetOf<String>()

    fun markFinishedInProcess(category: String, mode: String) {
        finishedInProcess.add(key(category, mode))
    }

    fun isFinishedInProcess(category: String, mode: String): Boolean =
        key(category, mode) in finishedInProcess

    fun clearFinishedInProcess(category: String, mode: String) {
        finishedInProcess.remove(key(category, mode))
    }

    /** Pelacak pemutaran audio fanfare kemenangan agar tidak berbunyi ulang saat kembali dari sub-layar. */
    private val fanfarePlayed = mutableSetOf<String>()

    fun markFanfarePlayed(category: String, mode: String) {
        fanfarePlayed.add(key(category, mode))
    }

    fun hasFanfarePlayed(category: String, mode: String): Boolean =
        key(category, mode) in fanfarePlayed

    fun clearFanfarePlayed(category: String, mode: String) {
        fanfarePlayed.remove(key(category, mode))
    }
}
