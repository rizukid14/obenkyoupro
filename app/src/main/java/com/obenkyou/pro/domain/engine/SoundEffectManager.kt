package com.obenkyou.pro.domain.engine

import android.content.Context
import android.media.AudioAttributes
import android.media.SoundPool
import android.os.Build
import android.os.VibrationEffect
import android.os.Vibrator
import android.os.VibratorManager
import com.obenkyou.pro.R
import com.obenkyou.pro.data.AppPreferences

/**
 * SoundEffectManager: Zero-latency native audio engine using SoundPool.
 * Menggunakan aset audio akustik berkualitas tinggi (crystal chime, soft thud, streak fanfare, tactile tap)
 * dari pustaka suara resmi KanaDojo, menggantikan nada 8-bit sintetis.
 */
class SoundEffectManager(private val context: Context) {

    private val vibrator: Vibrator? = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
        val vibratorManager = context.getSystemService(Context.VIBRATOR_MANAGER_SERVICE) as? VibratorManager
        vibratorManager?.defaultVibrator
    } else {
        @Suppress("DEPRECATION")
        context.getSystemService(Context.VIBRATOR_SERVICE) as? Vibrator
    }

    private val soundPool: SoundPool = SoundPool.Builder()
        .setMaxStreams(6)
        .setAudioAttributes(
            AudioAttributes.Builder()
                .setUsage(AudioAttributes.USAGE_GAME)
                .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION)
                .build()
        )
        .build()

    private var soundCorrectId = 0
    private var soundWrongId = 0
    private var soundStreakFanfareId = 0
    private var soundVictoryFanfareId = 0
    private var soundCardTapId = 0

    init {
        try {
            soundCorrectId = soundPool.load(context, R.raw.correct, 1)
            soundWrongId = soundPool.load(context, R.raw.wrong, 1)
            soundStreakFanfareId = soundPool.load(context, R.raw.streak_fanfare, 1)
            soundVictoryFanfareId = soundPool.load(context, R.raw.victory_fanfare, 1)
            soundCardTapId = soundPool.load(context, R.raw.card_tap, 1)
        } catch (_: Exception) {
            // Fallback gracefully
        }
    }

    /**
     * Memutar denting Organic Crystal Marimba saat jawaban benar.
     * Nada naik bertahap seiring streak (1x -> 2x -> 3x -> 4x) untuk sensasi combo yang memuaskan.
     */
    fun playCorrectChime(streak: Int = 1) {
        if (AppPreferences.isSfxEnabled(context) && soundCorrectId != 0) {
            val pitch = when (streak % 5) {
                1 -> 1.0000f // Do (Root natural)
                2 -> 1.1225f // Re (Major 2nd, +2 semitones)
                3 -> 1.2600f // Mi (Major 3rd, +4 semitones)
                4 -> 1.4983f // Sol (Perfect 5th, +7 semitones)
                else -> 1.4983f // Puncak harmoni ceria sebelum/bersamaan fanfare di kelipatan 5
            }
            soundPool.play(soundCorrectId, 0.90f, 0.90f, 1, 0, pitch)
        }
        triggerHaptic(35)
    }

    /**
     * Memutar nada thud lembut dan empuk saat jawaban salah.
     */
    fun playWrongThud() {
        if (AppPreferences.isSfxEnabled(context) && soundWrongId != 0) {
            soundPool.play(soundWrongId, 0.90f, 0.90f, 1, 0, 1.0f)
        }
        triggerHaptic(75)
    }

    /**
     * Memutar nada fanfare kemenangan saat streak mencapai kelipatan 5 (x5, x10, x20).
     */
    fun playStreakFanfare() {
        if (AppPreferences.isSfxEnabled(context)) {
            if (soundStreakFanfareId != 0) {
                soundPool.play(soundStreakFanfareId, 0.95f, 0.95f, 2, 0, 1.0f)
            } else if (soundCorrectId != 0) {
                soundPool.play(soundCorrectId, 0.95f, 0.95f, 2, 0, 1.0f)
            }
        }
        triggerHaptic(75)
    }

    fun playVictoryFanfare() {
        if (AppPreferences.isSfxEnabled(context)) {
            if (soundVictoryFanfareId != 0) {
                soundPool.play(soundVictoryFanfareId, 1.0f, 1.0f, 2, 0, 1.0f)
            } else if (soundStreakFanfareId != 0) {
                soundPool.play(soundStreakFanfareId, 0.95f, 0.95f, 2, 0, 1.0f)
            }
        }
        triggerHaptic(100)
    }

    /**
     * Getaran taktil mikro dan klik akustik ringan saat menyentuh kartu/tombol.
     */
    fun playCardTap() {
        if (AppPreferences.isSfxEnabled(context) && soundCardTapId != 0) {
            soundPool.play(soundCardTapId, 0.40f, 0.40f, 0, 0, 1.0f)
        }
        triggerHaptic(15)
    }

    private fun triggerHaptic(durationMs: Long) {
        if (!AppPreferences.isHapticsEnabled(context)) return
        try {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                vibrator?.vibrate(VibrationEffect.createOneShot(durationMs, VibrationEffect.DEFAULT_AMPLITUDE))
            } else {
                @Suppress("DEPRECATION")
                vibrator?.vibrate(durationMs)
            }
        } catch (_: Exception) {
            // Ignore if vibration is disabled on device
        }
    }
}
