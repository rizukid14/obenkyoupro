package com.obenkyou.pro.data

import android.content.Context
import com.obenkyou.pro.domain.engine.GeminiSenseiService
import java.time.LocalDate

/**
 * Preferensi lokal (SharedPreferences) untuk tema, status AI, dan gamifikasi.
 */
object AppPreferences {

    private const val PREFS = "obenkyou_prefs"
    private const val KEY_AI_ENABLED = "ai_enabled"
    private const val KEY_XP = "xp"
    private const val KEY_STREAK = "streak_days"
    private const val KEY_LAST_STUDY = "last_study_date"
    private const val KEY_DAILY_GOAL = "daily_goal"
    private const val KEY_TODAY_ANSWERED = "today_answered"
    private const val KEY_ACTIVE_THEME = "active_theme_id"

    private fun prefs(context: Context) =
        context.applicationContext.getSharedPreferences(PREFS, Context.MODE_PRIVATE)

    fun getThemeId(context: Context): String =
        prefs(context).getString(KEY_ACTIVE_THEME, "serika_dark") ?: "serika_dark"

    fun setThemeId(context: Context, themeId: String) {
        prefs(context).edit().putString(KEY_ACTIVE_THEME, themeId).apply()
    }

    fun isAiEnabled(context: Context): Boolean = prefs(context).getBoolean(KEY_AI_ENABLED, true)

    fun setAiEnabled(context: Context, enabled: Boolean) {
        prefs(context).edit().putBoolean(KEY_AI_ENABLED, enabled).apply()
        syncEngine(context)
    }

    /** Sinkronkan status AI ke [GeminiSenseiService] (dipanggil saat app start & saat ubah status). */
    fun syncEngine(context: Context) {
        val enabled = isAiEnabled(context)
        if (enabled) {
            GeminiSenseiService.configure(com.obenkyou.pro.BuildConfig.GEMINI_API_KEY)
        } else {
            GeminiSenseiService.clear()
        }
    }

    // ---- Gamifikasi (disimpan di prefs agar tidak perlu ubah schema DB) ----

    fun getXp(context: Context): Int = prefs(context).getInt(KEY_XP, 0)

    fun getStreakDays(context: Context): Int = prefs(context).getInt(KEY_STREAK, 0)

    fun getDailyGoal(context: Context): Int = prefs(context).getInt(KEY_DAILY_GOAL, 20)

    fun getTodayAnswered(context: Context): Int = prefs(context).getInt(KEY_TODAY_ANSWERED, 0)

    fun addXp(context: Context, amount: Int): Int {
        val value = getXp(context) + amount
        prefs(context).edit().putInt(KEY_XP, value).apply()
        return value
    }

    /**
     * Catat satu aktivitas hari ini: reset hitungan harian bila tanggal berganti, lalu
     * perbarui streak harian. Mengembalikan streak terkini.
     */
    fun registerDailyStudy(context: Context): Int {
        val p = prefs(context)
        val today = LocalDate.now().toString()
        val last = p.getString(KEY_LAST_STUDY, null)
        var streak = p.getInt(KEY_STREAK, 0)
        var todayAnswered = p.getInt(KEY_TODAY_ANSWERED, 0)
        if (last != today) {
            val yesterday = LocalDate.now().minusDays(1).toString()
            streak = if (last == yesterday) streak + 1 else 1
            todayAnswered = 0
        }
        todayAnswered += 1
        p.edit()
            .putString(KEY_LAST_STUDY, today)
            .putInt(KEY_STREAK, streak)
            .putInt(KEY_TODAY_ANSWERED, todayAnswered)
            .apply()
        return streak
    }
}
