package com.obenkyou.pro.ui.animations

import androidx.compose.animation.core.EaseOutBack
import androidx.compose.animation.core.Easing
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.tween
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.GraphicsLayerScope
import androidx.compose.ui.graphics.TransformOrigin
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.delay
import kotlin.math.abs
import kotlin.math.sin

/**
 * Port Compose dari library "Android View Animations in Kotlin"
 * (https://github.com/gayanvoice/android-animations-kotlin, turunan daimajia/AndroidViewAnimations).
 *
 * Library aslinya bekerja pada Android `View` (Render/setAnimation/start), sedangkan Obenkyou
 * sepenuhnya Jetpack Compose. Modul ini menyediakan padanan deklaratif berkategori sama
 * (Attention, Bounce, Fade, Slide, Zoom, Flip, Rotate) dalam bentuk `Modifier`.
 */

private const val TWO_PI_F = 6.2831855f
private const val PI_F = 3.1415927f

/** Animasi masuk sekali-jalan (padanan Bounce/Fade/Slide/Zoom/Flip/Rotate `In*`). */
enum class EntranceAnimation {
    BOUNCE_IN,
    BOUNCE_IN_UP,
    BOUNCE_IN_DOWN,
    BOUNCE_IN_LEFT,
    BOUNCE_IN_RIGHT,
    FADE_IN,
    FADE_IN_UP,
    FADE_IN_DOWN,
    FADE_IN_LEFT,
    FADE_IN_RIGHT,
    SLIDE_IN_UP,
    SLIDE_IN_DOWN,
    SLIDE_IN_LEFT,
    SLIDE_IN_RIGHT,
    ZOOM_IN,
    ZOOM_IN_UP,
    FLIP_IN_X,
    FLIP_IN_Y,
    ROTATE_IN
}

/** Animasi perhatian sekali-jalan (padanan kelas `Attention`). */
enum class AttentionAnimation {
    BOUNCE,
    FLASH,
    PULSE,
    RUBBER_BAND,
    SHAKE,
    STAND_UP,
    SWING,
    TADA,
    WAVE,
    WOBBLE
}

/**
 * Menjalankan animasi masuk sekali saat komponen pertama kali dikomposisikan.
 * [delayMillis] berguna untuk efek berjenjang (stagger) pada daftar/kartu.
 *
 * [enabled] = false melewati animasi sama sekali dan langsung menampilkan posisi akhir.
 * Ini dipakai daftar panjang (misal daftar kanji di mode belajar): item LazyColumn/
 * LazyVerticalGrid keluar-masuk komposisi saat di-scroll, sehingga tanpa flag ini
 * animasi masuk diputar ulang setiap kali item kembali ke viewport (naik maupun turun)
 * dan membuat scroll tersendat.
 */
@Composable
fun Modifier.entrance(
    animation: EntranceAnimation,
    durationMillis: Int = 650,
    delayMillis: Int = 0,
    enabled: Boolean = true
): Modifier {
    if (!enabled) return this

    val progress = remember { Animatable(0f) }
    LaunchedEffect(Unit) {
        if (delayMillis > 0) delay(delayMillis.toLong())
        progress.animateTo(
            targetValue = 1f,
            animationSpec = tween(durationMillis = durationMillis, easing = entranceEasing(animation))
        )
    }
    return this.graphicsLayer {
        applyEntrance(animation, progress.value, size.width, size.height)
    }
}

/**
 * Menjalankan animasi perhatian sekali setiap kali [trigger] berubah menjadi non-null.
 * Mengirim `null` mengembalikan komponen ke posisi diam tanpa animasi.
 */
@Composable
fun Modifier.attention(
    trigger: Any?,
    animation: AttentionAnimation,
    durationMillis: Int = 700
): Modifier {
    val progress = remember { Animatable(0f) }
    LaunchedEffect(trigger) {
        if (trigger == null) {
            progress.snapTo(0f)
            return@LaunchedEffect
        }
        progress.snapTo(0f)
        progress.animateTo(
            targetValue = 1f,
            animationSpec = tween(durationMillis = durationMillis, easing = LinearEasing)
        )
    }
    return this.graphicsLayer {
        applyAttention(animation, progress.value)
    }
}

private fun entranceEasing(animation: EntranceAnimation): Easing = when (animation) {
    EntranceAnimation.BOUNCE_IN,
    EntranceAnimation.BOUNCE_IN_UP,
    EntranceAnimation.BOUNCE_IN_DOWN,
    EntranceAnimation.BOUNCE_IN_LEFT,
    EntranceAnimation.BOUNCE_IN_RIGHT -> EaseOutBack

    else -> FastOutSlowInEasing
}

private fun GraphicsLayerScope.applyEntrance(
    animation: EntranceAnimation,
    t: Float,
    width: Float,
    height: Float
) {
    val clampedAlpha = t.coerceIn(0f, 1f)
    when (animation) {
        EntranceAnimation.FADE_IN -> alpha = clampedAlpha

        EntranceAnimation.FADE_IN_UP -> {
            alpha = clampedAlpha
            translationY = (1f - t) * height * 0.25f
        }

        EntranceAnimation.FADE_IN_DOWN -> {
            alpha = clampedAlpha
            translationY = -(1f - t) * height * 0.25f
        }

        EntranceAnimation.FADE_IN_LEFT -> {
            alpha = clampedAlpha
            translationX = -(1f - t) * width * 0.25f
        }

        EntranceAnimation.FADE_IN_RIGHT -> {
            alpha = clampedAlpha
            translationX = (1f - t) * width * 0.25f
        }

        EntranceAnimation.BOUNCE_IN -> {
            alpha = clampedAlpha
            scaleX = 0.4f + 0.6f * t
            scaleY = 0.4f + 0.6f * t
        }

        EntranceAnimation.BOUNCE_IN_UP -> {
            alpha = clampedAlpha
            translationY = (1f - t) * height * 0.25f
        }

        EntranceAnimation.BOUNCE_IN_DOWN -> {
            alpha = clampedAlpha
            translationY = -(1f - t) * height * 0.25f
        }

        EntranceAnimation.BOUNCE_IN_LEFT -> {
            alpha = clampedAlpha
            translationX = -(1f - t) * width * 0.25f
        }

        EntranceAnimation.BOUNCE_IN_RIGHT -> {
            alpha = clampedAlpha
            translationX = (1f - t) * width * 0.25f
        }

        EntranceAnimation.SLIDE_IN_UP -> translationY = (1f - t) * height
        EntranceAnimation.SLIDE_IN_DOWN -> translationY = -(1f - t) * height
        EntranceAnimation.SLIDE_IN_LEFT -> translationX = -(1f - t) * width
        EntranceAnimation.SLIDE_IN_RIGHT -> translationX = (1f - t) * width

        EntranceAnimation.ZOOM_IN -> {
            alpha = clampedAlpha
            scaleX = 0.3f + 0.7f * t
            scaleY = 0.3f + 0.7f * t
        }

        EntranceAnimation.ZOOM_IN_UP -> {
            alpha = clampedAlpha
            scaleX = 0.3f + 0.7f * t
            scaleY = 0.3f + 0.7f * t
            translationY = (1f - t) * height * 0.25f
        }

        EntranceAnimation.FLIP_IN_X -> {
            alpha = clampedAlpha
            rotationX = -90f * (1f - t)
        }

        EntranceAnimation.FLIP_IN_Y -> {
            alpha = clampedAlpha
            rotationY = -90f * (1f - t)
        }

        EntranceAnimation.ROTATE_IN -> {
            alpha = clampedAlpha
            rotationZ = -200f * (1f - t)
            scaleX = 0.5f + 0.5f * t
            scaleY = 0.5f + 0.5f * t
        }
    }
}

private fun GraphicsLayerScope.applyAttention(animation: AttentionAnimation, t: Float) {
    if (t <= 0f) return
    val decay = 1f - t

    when (animation) {
        AttentionAnimation.SHAKE ->
            rotationZ = sin(t * TWO_PI_F * 3f) * 8f * decay

        AttentionAnimation.WOBBLE -> {
            val wobble = sin(t * TWO_PI_F * 4f)
            rotationZ = wobble * 12f * decay
            translationX = wobble * 6.dp.toPx() * decay
        }

        AttentionAnimation.PULSE -> {
            val s = 1f + 0.15f * abs(sin(t * PI_F * 2f))
            scaleX = s
            scaleY = s
        }

        AttentionAnimation.TADA -> {
            rotationZ = sin(t * TWO_PI_F * 3f) * 5f * decay
            val s = 1f + 0.2f * abs(sin(t * PI_F))
            scaleX = s
            scaleY = s
        }

        AttentionAnimation.BOUNCE ->
            translationY = -abs(sin(t * PI_F * 2f)) * 26.dp.toPx()

        AttentionAnimation.SWING -> {
            transformOrigin = TransformOrigin(0.5f, 0f)
            rotationZ = sin(t * TWO_PI_F * 3f) * 14f * decay
        }

        AttentionAnimation.FLASH ->
            alpha = 1f - 0.7f * abs(sin(t * PI_F * 3f))

        AttentionAnimation.RUBBER_BAND -> {
            val r = sin(t * TWO_PI_F * 2f) * decay
            scaleX = 1f + 0.2f * r
            scaleY = 1f - 0.2f * r
        }

        AttentionAnimation.WAVE -> {
            transformOrigin = TransformOrigin(0f, 1f)
            rotationZ = sin(t * TWO_PI_F * 2f) * 10f * decay
        }

        AttentionAnimation.STAND_UP ->
            rotationZ = -35f * (1f - t)
    }
}
