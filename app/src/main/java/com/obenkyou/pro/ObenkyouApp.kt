package com.obenkyou.pro

import android.app.Application
import com.obenkyou.pro.data.AppDatabase
import com.obenkyou.pro.data.AppPreferences
import com.obenkyou.pro.domain.engine.SoundEffectManager

class ObenkyouApp : Application() {

    lateinit var database: AppDatabase
        private set

    lateinit var soundEffectManager: SoundEffectManager
        private set

    override fun onCreate() {
        super.onCreate()
        instance = this
        database = AppDatabase.getInstance(this)
        soundEffectManager = SoundEffectManager(this)
        AppPreferences.syncEngine(this)
    }

    /** Jawaban benar: tambah XP + catat aktivitas harian (streak). */
    fun onCorrectAnswer(xp: Int = 10) {
        AppPreferences.addXp(this, xp)
        AppPreferences.registerDailyStudy(this)
    }

    /** Jawaban salah: tetap catat aktivitas harian (streak). */
    fun onWrongAnswer() {
        AppPreferences.registerDailyStudy(this)
    }

    companion object {
        lateinit var instance: ObenkyouApp
            private set
    }
}
