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
    private const val KEY_SFX_ENABLED = "sfx_enabled"
    private const val KEY_HAPTICS_ENABLED = "haptics_enabled"
    private const val KEY_TEST_QUESTION_COUNT = "test_question_count"

    private fun prefs(context: Context) =
        context.applicationContext.getSharedPreferences(PREFS, Context.MODE_PRIVATE)

    fun isSfxEnabled(context: Context): Boolean = prefs(context).getBoolean(KEY_SFX_ENABLED, true)

    fun setSfxEnabled(context: Context, enabled: Boolean) {
        prefs(context).edit().putBoolean(KEY_SFX_ENABLED, enabled).apply()
    }

    fun isHapticsEnabled(context: Context): Boolean = prefs(context).getBoolean(KEY_HAPTICS_ENABLED, true)

    fun setHapticsEnabled(context: Context, enabled: Boolean) {
        prefs(context).edit().putBoolean(KEY_HAPTICS_ENABLED, enabled).apply()
    }

    fun getThemeId(context: Context): String =
        prefs(context).getString(KEY_ACTIVE_THEME, "serika_dark") ?: "serika_dark"

    fun setThemeId(context: Context, themeId: String) {
        prefs(context).edit().putString(KEY_ACTIVE_THEME, themeId).apply()
    }

    private const val KEY_CATALOG_SYNC_VERSION = "catalog_sync_version"
    private const val KEY_ONBOARDING_COMPLETED = "onboarding_completed"

    fun hasCompletedOnboarding(context: Context): Boolean =
        prefs(context).getBoolean(KEY_ONBOARDING_COMPLETED, false)

    fun setCompletedOnboarding(context: Context, completed: Boolean) {
        prefs(context).edit().putBoolean(KEY_ONBOARDING_COMPLETED, completed).apply()
    }

    fun getCatalogSyncVersion(context: Context): Int = prefs(context).getInt(KEY_CATALOG_SYNC_VERSION, 0)

    fun setCatalogSyncVersion(context: Context, version: Int) {
        prefs(context).edit().putInt(KEY_CATALOG_SYNC_VERSION, version).apply()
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

    private const val KEY_DAILY_GOAL_CLAIMED_DATE = "daily_goal_claimed_date"
    private const val KEY_OVER_TARGET_BONUS_TIER = "over_target_bonus_tier"
    private const val KEY_TODAY_GOAL_LOCKED = "today_goal_locked"
    private const val KEY_TODAY_GOAL_DATE = "today_goal_date"

    /** Target harian yang dikonfigurasi pengguna (default 20, min 20, max 100). */
    fun getConfiguredDailyGoal(context: Context): Int = prefs(context).getInt(KEY_DAILY_GOAL, 20)

    /**
     * Target harian yang berlaku aktif hari ini.
     * Jika target hari ini sudah tercapai sebelum diubah, target lama dipertahankan
     * agar tidak merusak status 'Tercapai', dan target baru otomatis berlaku besok.
     */
    fun getEffectiveDailyGoal(context: Context): Int {
        val p = prefs(context)
        val today = LocalDate.now().toString()
        val lockedDate = p.getString(KEY_TODAY_GOAL_DATE, null)
        val configured = getConfiguredDailyGoal(context)
        if (lockedDate != today) {
            return configured
        }
        return p.getInt(KEY_TODAY_GOAL_LOCKED, configured)
    }

    /** Kompatibilitas untuk pemanggil getDailyGoal */
    fun getDailyGoal(context: Context): Int = getEffectiveDailyGoal(context)

    /**
     * Mengatur target harian:
     * - Jika target hari ini BELUM tercapai: perubahan langsung berlaku instan hari ini.
     * - Jika target hari ini SUDAH tercapai: target hari ini tidak dirusak, dan target baru berlaku mulai besok.
     */
    fun setDailyGoal(context: Context, goal: Int) {
        val clamped = goal.coerceIn(20, 100)
        val p = prefs(context)
        val today = LocalDate.now().toString()
        val currentEffective = getEffectiveDailyGoal(context)
        val answeredToday = getTodayAnswered(context)

        p.edit().putInt(KEY_DAILY_GOAL, clamped).apply()

        if (answeredToday < currentEffective) {
            // Belum tercapai: instan ubah target hari ini juga
            p.edit()
                .putString(KEY_TODAY_GOAL_DATE, today)
                .putInt(KEY_TODAY_GOAL_LOCKED, clamped)
                .apply()

            // Jika dengan target baru ini sekarang menjadi tercapai, klaim bonus harian (+50 XP) jika belum didapat hari ini
            val lastGoalClaimed = p.getString(KEY_DAILY_GOAL_CLAIMED_DATE, null)
            if (answeredToday >= clamped && lastGoalClaimed != today) {
                p.edit().putString(KEY_DAILY_GOAL_CLAIMED_DATE, today).apply()
                addXp(context, 50)
            }
        } else {
            // Sudah tercapai: pertahankan target hari ini agar tidak merusak status 'Tercapai', target baru aktif besok
            p.edit()
                .putString(KEY_TODAY_GOAL_DATE, today)
                .putInt(KEY_TODAY_GOAL_LOCKED, currentEffective)
                .apply()
        }
    }

    /** Mengecek apakah perubahan target sedang ditunda hingga besok karena target hari ini sudah tercapai */
    fun isTodayGoalLockedForTomorrow(context: Context): Boolean {
        val p = prefs(context)
        val today = LocalDate.now().toString()
        val lockedDate = p.getString(KEY_TODAY_GOAL_DATE, null)
        if (lockedDate != today) return false
        val configured = getConfiguredDailyGoal(context)
        val todayLocked = p.getInt(KEY_TODAY_GOAL_LOCKED, configured)
        return configured != todayLocked && getTodayAnswered(context) >= todayLocked
    }

    fun getTodayAnswered(context: Context): Int = prefs(context).getInt(KEY_TODAY_ANSWERED, 0)

    fun addXp(context: Context, amount: Int): Int {
        val value = getXp(context) + amount
        prefs(context).edit().putInt(KEY_XP, value).apply()
        return value
    }

    /**
     * Catat satu aktivitas hari ini: reset hitungan harian bila tanggal berganti, lalu
     * perbarui streak harian, evaluasi bonus target harian (+50 XP), dan bonus over-target (+15 XP per 10 soal ekstra).
     */
    fun registerDailyStudy(context: Context, countAnswered: Boolean = true): Int {
        val p = prefs(context)
        val today = LocalDate.now().toString()
        val last = p.getString(KEY_LAST_STUDY, null)
        var streak = p.getInt(KEY_STREAK, 0)
        var todayAnswered = p.getInt(KEY_TODAY_ANSWERED, 0)
        var overTargetTier = p.getInt(KEY_OVER_TARGET_BONUS_TIER, 0)
        val lastGoalClaimed = p.getString(KEY_DAILY_GOAL_CLAIMED_DATE, null)
        val dailyGoal = getEffectiveDailyGoal(context)

        if (last != today) {
            val yesterday = LocalDate.now().minusDays(1).toString()
            streak = if (last == yesterday) streak + 1 else 1
            todayAnswered = 0
            overTargetTier = 0
        }
        if (countAnswered) {
            todayAnswered += 1

            // Bonus 1: Target harian pertama kali tercapai hari ini (+50 XP)
            if (todayAnswered >= dailyGoal && lastGoalClaimed != today) {
                addXp(context, 50)
                p.edit().putString(KEY_DAILY_GOAL_CLAIMED_DATE, today).apply()
            }

            // Bonus 2: Over-target bonus (+15 XP per 10 soal ekstra di atas target)
            if (todayAnswered > dailyGoal) {
                val extraQuestions = todayAnswered - dailyGoal
                val currentTier = extraQuestions / 10
                if (currentTier > overTargetTier) {
                    val tiersEarned = currentTier - overTargetTier
                    addXp(context, tiersEarned * 15)
                    overTargetTier = currentTier
                }
            }
        }
        p.edit()
            .putString(KEY_LAST_STUDY, today)
            .putInt(KEY_STREAK, streak)
            .putInt(KEY_TODAY_ANSWERED, todayAnswered)
            .putInt(KEY_OVER_TARGET_BONUS_TIER, overTargetTier)
            .apply()
        return streak
    }

    private const val KEY_SPEED_DEMON_UNLOCKED = "speed_demon_unlocked"

    fun hasSpeedDemon(context: Context): Boolean = prefs(context).getBoolean(KEY_SPEED_DEMON_UNLOCKED, false)

    fun setSpeedDemon(context: Context, unlocked: Boolean = true) {
        prefs(context).edit().putBoolean(KEY_SPEED_DEMON_UNLOCKED, unlocked).apply()
    }

    /**
     * Jumlah soal per sesi tes untuk semua modul (Kanji, Kosakata, Kana, Partikel, Angka).
     * Minimal 20, maksimal 50 soal. Default 20.
     */
    fun getTestQuestionCount(context: Context): Int =
        prefs(context).getInt(KEY_TEST_QUESTION_COUNT, 20).coerceIn(20, 50)

    fun setTestQuestionCount(context: Context, count: Int) {
        prefs(context).edit().putInt(KEY_TEST_QUESTION_COUNT, count.coerceIn(20, 50)).apply()
    }

    // ---- Kyoben AI Lab Generator Preferences ----
    private const val KEY_AI_LAB_LAST_LEVEL = "ai_lab_last_level"
    private const val KEY_AI_LAB_LAST_TYPE = "ai_lab_last_type"
    private const val KEY_AI_LAB_LAST_COUNT = "ai_lab_last_count"
    private const val KEY_AI_LAB_LAST_TOPIC = "ai_lab_last_topic"

    fun getAiLabLastLevel(context: Context): String =
        prefs(context).getString(KEY_AI_LAB_LAST_LEVEL, "N5") ?: "N5"

    fun setAiLabLastLevel(context: Context, level: String) {
        prefs(context).edit().putString(KEY_AI_LAB_LAST_LEVEL, level).apply()
    }

    fun getAiLabLastType(context: Context): String =
        prefs(context).getString(KEY_AI_LAB_LAST_TYPE, "KANJI") ?: "KANJI"

    fun setAiLabLastType(context: Context, typeCode: String) {
        prefs(context).edit().putString(KEY_AI_LAB_LAST_TYPE, typeCode).apply()
    }

    fun getAiLabLastCount(context: Context): Int =
        prefs(context).getInt(KEY_AI_LAB_LAST_COUNT, 10).coerceIn(5, 15)

    fun setAiLabLastCount(context: Context, count: Int) {
        prefs(context).edit().putInt(KEY_AI_LAB_LAST_COUNT, count.coerceIn(5, 15)).apply()
    }

    fun getAiLabLastTopic(context: Context): String =
        prefs(context).getString(KEY_AI_LAB_LAST_TOPIC, "") ?: ""

    fun setAiLabLastTopic(context: Context, topic: String) {
        prefs(context).edit().putString(KEY_AI_LAB_LAST_TOPIC, topic).apply()
    }
}
