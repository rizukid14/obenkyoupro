package com.obenkyou.pro

import android.app.Application
import com.obenkyou.pro.data.AppDatabase
import com.obenkyou.pro.data.AppPreferences
import com.obenkyou.pro.domain.engine.SoundEffectManager
import com.obenkyou.pro.data.HistoryStore
import com.obenkyou.pro.domain.engine.SessionXpBreakdown
import kotlinx.coroutines.CoroutineExceptionHandler
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch

typealias SessionXpBreakdown = com.obenkyou.pro.domain.engine.SessionXpBreakdown

class ObenkyouApp : Application() {

    lateinit var database: AppDatabase
        private set

    lateinit var soundEffectManager: SoundEffectManager
        private set

    /**
     * Scope tingkat proses untuk menyimpan progres. Sengaja tidak terikat lifecycle
     * layar/UI supaya penulisan jawaban tidak pernah dibatalkan saat layar berpindah.
     */
    val appScope = CoroutineScope(
        SupervisorJob() + Dispatchers.IO + CoroutineExceptionHandler { _, e ->
            android.util.Log.e("ObenkyouPro", "appScope coroutine FAILED", e)
        }
    )

    override fun onCreate() {
        super.onCreate()
        instance = this
        database = AppDatabase.getInstance(this)
        soundEffectManager = SoundEffectManager(this)
        AppPreferences.syncEngine(this)

        // Sinkronisasi dataset master dan pulihkan otomatis progres jika diperlukan
        appScope.launch {
            try {
                // Auto-sync dataset referensi (partikel, tata bahasa, kosakata, bank soal & contoh kalimat 16.276 item) dari asset ke database lokal
                val currentVersion = 16
                val lastVersion = AppPreferences.getCatalogSyncVersion(this@ObenkyouApp)
                val grammarCount = database.grammarDao().getGrammarCount()
                val particleCount = database.particleDao().getParticlesCount()
                val quizCount = database.quizQuestionDao().getTotalQuestionCount()
                val sentenceCount = database.vocabSentenceDao().countSentences()
                android.util.Log.i("ObenkyouPro", "Sync check: lastVersion=$lastVersion, currentVersion=$currentVersion, sentenceCount=$sentenceCount")

                if (lastVersion < currentVersion || grammarCount < 82 || particleCount < 35 || quizCount < 500 || sentenceCount < 16000) {
                    android.util.Log.i("ObenkyouPro", "Triggering syncCatalogFromAsset...")
                    database.syncCatalogFromAsset(this@ObenkyouApp)
                    AppPreferences.setCatalogSyncVersion(this@ObenkyouApp, currentVersion)
                    android.util.Log.i("ObenkyouPro", "Catalog sync finished. New sentenceCount=${database.vocabSentenceDao().countSentences()}")
                }

                if (database.userStatDao().getCount() == 0) {
                    val history = HistoryStore.getAll(this@ObenkyouApp)
                    if (history.isNotEmpty()) {
                        history.reversed().forEach { entry ->
                            database.recordAnswer(entry.category, entry.itemId, entry.correct)
                        }
                    }
                }
            } catch (e: Exception) {
                android.util.Log.e("ObenkyouPro", "Auto-sync or restore progress failed", e)
            }
        }
    }

    /**
     * Jawaban benar: tambah XP + catat aktivitas harian (streak).
     * Jika [isAlreadyMastered] == true (bobot < 20), Base XP = 0 (Anti-farming).
     */
    fun onCorrectAnswer(baseXp: Int = 10, isAlreadyMastered: Boolean = false): Int {
        val xpToAward = if (isAlreadyMastered) 0 else baseXp
        if (xpToAward > 0) {
            AppPreferences.addXp(this, xpToAward)
        }
        AppPreferences.registerDailyStudy(this)
        return xpToAward
    }

    /**
     * Hitung murni rincian bonus akhir sesi tes tanpa efek samping penambahan XP.
     */
    fun calculateSessionCompletionXp(
        totalQuestions: Int,
        correctCount: Int,
        speedBonus: Int = 0
    ): SessionXpBreakdown {
        val accuracy = if (totalQuestions > 0) (correctCount * 100) / totalQuestions else 0
        val completionBonus = if (totalQuestions >= 10) 20 else 0
        val accuracyBonus = if (totalQuestions >= 10 && accuracy >= 80 && accuracy < 100) 30 else 0
        val perfectClearBonus = if (totalQuestions >= 5 && accuracy == 100) 100 else 0
        val totalBonus = completionBonus + accuracyBonus + perfectClearBonus + speedBonus

        return SessionXpBreakdown(
            completionBonus = completionBonus,
            accuracyBonus = accuracyBonus,
            perfectClearBonus = perfectClearBonus,
            speedBonus = speedBonus,
            totalBonusXp = totalBonus
        )
    }

    /**
     * Evaluasi dan berikan bonus akhir sesi tes (Completion, Accuracy, Perfect Clear, Speed Bonus).
     * HANYA dipanggil satu kali saat event sesi selesai (session.finish()).
     */
    fun awardSessionCompletionXp(
        totalQuestions: Int,
        correctCount: Int,
        speedBonus: Int = 0
    ): SessionXpBreakdown {
        val breakdown = calculateSessionCompletionXp(totalQuestions, correctCount, speedBonus)
        if (breakdown.totalBonusXp > 0) {
            AppPreferences.addXp(this, breakdown.totalBonusXp)
        }
        return breakdown
    }

    /** Jawaban salah: tetap catat aktivitas harian (streak) tanpa menambah hitungan target harian. */
    fun onWrongAnswer() {
        AppPreferences.registerDailyStudy(this, countAnswered = false)
    }

    companion object {
        lateinit var instance: ObenkyouApp
            private set
    }
}
