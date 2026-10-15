package com.obenkyou.pro.domain.engine

import android.content.Context
import android.media.AudioAttributes
import android.media.AudioFormat
import android.media.AudioTrack
import android.os.Build
import android.os.VibrationEffect
import android.os.Vibrator
import android.os.VibratorManager
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlin.math.exp
import kotlin.math.sin

/**
 * SoundEffectManager: Zero-latency native audio synthesizer for game audio feedback.
 * Menghasilkan efek audio game arcade modern & memuaskan (acoustic chime, warm thud, fanfare, haptic).
 */
class SoundEffectManager(private val context: Context) {

    private val scope = CoroutineScope(Dispatchers.Default)
    private val vibrator: Vibrator? = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
        val vibratorManager = context.getSystemService(Context.VIBRATOR_MANAGER_SERVICE) as? VibratorManager
        vibratorManager?.defaultVibrator
    } else {
        @Suppress("DEPRECATION")
        context.getSystemService(Context.VIBRATOR_SERVICE) as? Vibrator
    }

    /**
     * Memutar denting lonceng koin kristal arcade yang renyah dan memuaskan saat jawaban benar.
     * Menggunakan sintesis harmonik multi-layer (fundamental + bell shimmer + 2nd harmonic)
     * dengan peluruhan eksponensial (ADSR natural chime).
     */
    fun playCorrectChime() {
        scope.launch {
            // Arpeggio nada lonceng kristal: C6 (1046Hz) -> E6 (1318Hz) -> G6 (1568Hz) -> C7 (2093Hz)
            playHarmonicToneSequence(
                notes = listOf(
                    SynthNote(freqHz = 1046.50, durationMs = 80, decayRate = 14.0),
                    SynthNote(freqHz = 1318.51, durationMs = 80, decayRate = 12.0),
                    SynthNote(freqHz = 1567.98, durationMs = 90, decayRate = 10.0),
                    SynthNote(freqHz = 2093.00, durationMs = 240, decayRate = 7.0, bellShimmer = true)
                ),
                volume = 0.55f
            )
        }
        triggerHaptic(40)
    }

    /**
     * Memutar nada turun lembut ("oops" / warm descending double-tone) saat jawaban salah.
     * Menggunakan frekuensi yang dioptimalkan untuk speaker smartphone (440Hz -> 330Hz)
     * sehingga terdengar jernih, empuk, dan tidak terpotong oleh filter hardware HP.
     */
    fun playWrongThud() {
        scope.launch {
            playHarmonicToneSequence(
                notes = listOf(
                    SynthNote(freqHz = 440.00, durationMs = 90, decayRate = 12.0), // A4
                    SynthNote(freqHz = 329.63, durationMs = 170, decayRate = 9.0)  // E4 (descending soft tone)
                ),
                volume = 0.70f
            )
        }
        triggerHaptic(90)
    }

    /**
     * Memutar nada fanfare kemenangan saat streak mencapai kelipatan 5 (x5, x10, x20).
     * Melodi kaskade bergairah dengan lonceng koin resonan.
     */
    fun playStreakFanfare() {
        scope.launch {
            playHarmonicToneSequence(
                notes = listOf(
                    SynthNote(freqHz = 783.99, durationMs = 70, decayRate = 12.0),  // G5
                    SynthNote(freqHz = 1046.50, durationMs = 70, decayRate = 12.0), // C6
                    SynthNote(freqHz = 1318.51, durationMs = 70, decayRate = 10.0), // E6
                    SynthNote(freqHz = 1567.98, durationMs = 90, decayRate = 9.0),  // G6
                    SynthNote(freqHz = 2093.00, durationMs = 320, decayRate = 5.5, bellShimmer = true) // C7 resonant
                ),
                volume = 0.65f
            )
        }
        triggerHaptic(75)
    }

    fun playVictoryFanfare() {
        playStreakFanfare()
    }

    /**
     * Getaran taktil mikro dan klik akustik ringan saat menyentuh kartu/tombol.
     */
    fun playCardTap() {
        scope.launch {
            playAcousticTap()
        }
        triggerHaptic(18)
    }

    private fun triggerHaptic(durationMs: Long) {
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

    private data class SynthNote(
        val freqHz: Double,
        val durationMs: Int,
        val decayRate: Double = 10.0,
        val bellShimmer: Boolean = false
    )

    /**
     * Sintesis multi-harmonis akustik dengan envelope eksponensial (menyerupai lonceng / glockenspiel asli).
     */
    private fun playHarmonicToneSequence(notes: List<SynthNote>, volume: Float = 0.5f) {
        val sampleRate = 44100
        val totalSamples = notes.sumOf { (sampleRate * it.durationMs) / 1000 }
        val generatedSnd = ShortArray(totalSamples)

        var sampleOffset = 0
        for (note in notes) {
            val numSamples = (sampleRate * note.durationMs) / 1000
            for (i in 0 until numSamples) {
                val time = i.toDouble() / sampleRate
                // Attack cepat 3ms untuk sensasi plucking / strike yang renyah
                val attack = if (time < 0.003) (time / 0.003) else 1.0
                // Exponential decay untuk peluruhan suara natural
                val decay = exp(-time * note.decayRate)
                val envelope = attack * decay

                // Layer harmonik: Fundamental + Oktaf + Bell Overtone
                val f1 = sin(2.0 * Math.PI * note.freqHz * time)
                val f2 = sin(2.0 * Math.PI * (note.freqHz * 2.0) * time) * 0.28
                val f3 = if (note.bellShimmer) {
                    sin(2.0 * Math.PI * (note.freqHz * 3.01) * time) * 0.16 +
                    sin(2.0 * Math.PI * (note.freqHz * 4.18) * time) * 0.08
                } else {
                    sin(2.0 * Math.PI * (note.freqHz * 3.0) * time) * 0.12
                }

                val combinedWave = (f1 + f2 + f3) / 1.45
                val sampleValue = (combinedWave * 32767.0 * volume * envelope).coerceIn(-32767.0, 32767.0).toInt()
                generatedSnd[sampleOffset + i] = sampleValue.toShort()
            }
            sampleOffset += numSamples
        }

        playPcmAudio(generatedSnd, sampleRate, notes.sumOf { it.durationMs.toLong() })
    }

    /**
     * Efek suara 'thump' empuk dengan frekuensi meluncur ke bawah (pitch drop) dan peredaman cepat.
     */
    private fun playPitchDropThud(startFreq: Double, endFreq: Double, durationMs: Int, volume: Float = 0.5f) {
        val sampleRate = 44100
        val numSamples = (sampleRate * durationMs) / 1000
        val generatedSnd = ShortArray(numSamples)

        var currentPhase = 0.0
        for (i in 0 until numSamples) {
            val progress = i.toDouble() / numSamples
            val time = i.toDouble() / sampleRate
            // Frekuensi meluncur secara eksponensial ke frekuensi rendah
            val currentFreq = startFreq + (endFreq - startFreq) * (progress * progress)
            currentPhase += 2.0 * Math.PI * currentFreq / sampleRate

            val attack = if (time < 0.004) (time / 0.004) else 1.0
            val decay = exp(-progress * 5.5)
            val envelope = attack * decay

            // Campuran sinus rendah dan sub-harmonik hangat
            val wave = sin(currentPhase) * 0.8 + sin(currentPhase * 0.5) * 0.2
            val sampleValue = (wave * 32767.0 * volume * envelope).coerceIn(-32767.0, 32767.0).toInt()
            generatedSnd[i] = sampleValue.toShort()
        }

        playPcmAudio(generatedSnd, sampleRate, durationMs.toLong())
    }

    /**
     * Sentuhan akustik mikro (wooden micro-tap) 15ms.
     */
    private fun playAcousticTap() {
        val sampleRate = 44100
        val durationMs = 16
        val numSamples = (sampleRate * durationMs) / 1000
        val generatedSnd = ShortArray(numSamples)

        for (i in 0 until numSamples) {
            val time = i.toDouble() / sampleRate
            val envelope = exp(-time * 180.0)
            val wave = sin(2.0 * Math.PI * 680.0 * time) * 0.7 + sin(2.0 * Math.PI * 1360.0 * time) * 0.3
            val sampleValue = (wave * 32767.0 * 0.35 * envelope).coerceIn(-32767.0, 32767.0).toInt()
            generatedSnd[i] = sampleValue.toShort()
        }

        playPcmAudio(generatedSnd, sampleRate, durationMs.toLong())
    }

    private fun playPcmAudio(pcmData: ShortArray, sampleRate: Int, durationMs: Long) {
        try {
            val audioTrack = AudioTrack.Builder()
                .setAudioAttributes(
                    AudioAttributes.Builder()
                        .setUsage(AudioAttributes.USAGE_GAME)
                        .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION)
                        .build()
                )
                .setAudioFormat(
                    AudioFormat.Builder()
                        .setEncoding(AudioFormat.ENCODING_PCM_16BIT)
                        .setSampleRate(sampleRate)
                        .setChannelMask(AudioFormat.CHANNEL_OUT_MONO)
                        .build()
                )
                .setBufferSizeInBytes(pcmData.size * 2)
                .setTransferMode(AudioTrack.MODE_STATIC)
                .build()

            audioTrack.write(pcmData, 0, pcmData.size)
            audioTrack.play()
            Thread.sleep(durationMs + 40)
            audioTrack.release()
        } catch (_: Exception) {
            // Fallback gracefully if audio hardware is temporarily unavailable
        }
    }
}
