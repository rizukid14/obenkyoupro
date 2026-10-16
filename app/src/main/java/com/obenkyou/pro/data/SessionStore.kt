package com.obenkyou.pro.data

import android.content.Context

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

    fun clear(context: Context, category: String, mode: String) {
        prefs(context).edit().remove(key(category, mode)).apply()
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
}
