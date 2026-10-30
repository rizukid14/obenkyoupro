package com.obenkyou.pro.domain.engine

import android.content.Context
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.OkHttpClient
import okhttp3.Request
import java.io.File
import java.util.concurrent.TimeUnit

/**
 * KanjiStrokeManager: Mengunduh dan mengelola cache data vektor urutan goresan KanjiVG (SVG).
 * Berfungsi 100% offline setelah karakter diunduh/dicache ke penyimpanan lokal perangkat.
 */
object KanjiStrokeManager {

    private val client = OkHttpClient.Builder()
        .connectTimeout(10, TimeUnit.SECONDS)
        .readTimeout(10, TimeUnit.SECONDS)
        .build()

    private const val KANJIVG_CDN = "https://cdn.jsdelivr.net/gh/KanjiVG/kanjivg@master/kanji"

    fun getKanjiHex(kanjiChar: String): String {
        if (kanjiChar.isEmpty()) return ""
        val codePoint = kanjiChar.codePointAt(0)
        return String.format("%05x", codePoint)
    }

    suspend fun loadStrokeSvg(context: Context, kanjiChar: String): String? = withContext(Dispatchers.IO) {
        val hex = getKanjiHex(kanjiChar)
        if (hex.isBlank()) return@withContext null

        val cacheDir = File(context.cacheDir, "kanjivg").apply { if (!exists()) mkdirs() }
        val cacheFile = File(cacheDir, "$hex.svg")

        // 1. Baca dari cache lokal perangkat bila sudah ada
        if (cacheFile.exists() && cacheFile.length() > 0) {
            try {
                return@withContext cacheFile.readText()
            } catch (_: Exception) {
                // Abaikan jika corrupt, lanjutkan fetch online
            }
        }

        // 2. Fetch dari CDN KanjiVG
        try {
            val url = "$KANJIVG_CDN/$hex.svg"
            val request = Request.Builder().url(url).build()
            val response = client.newCall(request).execute()

            if (response.isSuccessful) {
                val svgContent = response.body?.string()
                if (!svgContent.isNullOrBlank()) {
                    cacheFile.writeText(svgContent)
                    return@withContext svgContent
                }
            }
        } catch (_: Exception) {
            // Offline atau network error
        }

        return@withContext null
    }

    /**
     * Membungkus SVG KanjiVG ke dalam HTML/CSS player interaktif
     * yang kompatibel dengan tema dinamis (Dark & Light) serta mendukung animasi goresan.
     */
    fun buildInteractiveStrokeHtml(
        svgContent: String,
        strokeColorHex: String,
        gridColorHex: String,
        bgColorHex: String,
        textColorHex: String
    ): String {
        val svgStartIndex = svgContent.indexOf("<svg", ignoreCase = true)
        val cleanSvg = if (svgStartIndex >= 0) {
            svgContent.substring(svgStartIndex).trim()
        } else {
            svgContent
                .replace(Regex("<\\?xml[^>]*\\?>", RegexOption.IGNORE_CASE), "")
                .replace(Regex("<!DOCTYPE[\\s\\S]*?]>", RegexOption.IGNORE_CASE), "")
                .replace(Regex("<!DOCTYPE[^>]*>", RegexOption.IGNORE_CASE), "")
                .trim()
        }

        return """
            <!DOCTYPE html>
            <html>
            <head>
                <meta name="viewport" content="width=device-width, initial-scale=1.0, maximum-scale=1.0, user-scalable=no">
                <style>
                    * { box-sizing: border-box; margin: 0; padding: 0; }
                    body {
                        background-color: $bgColorHex;
                        display: flex;
                        flex-direction: column;
                        align-items: center;
                        justify-content: center;
                        font-family: -apple-system, sans-serif;
                        user-select: none;
                        -webkit-user-select: none;
                        padding: 8px;
                    }
                    .kanji-box {
                        position: relative;
                        width: 200px;
                        height: 200px;
                        border: 2px dashed $gridColorHex;
                        border-radius: 12px;
                        background-color: $bgColorHex;
                        display: flex;
                        align-items: center;
                        justify-content: center;
                        overflow: hidden;
                    }
                    /* Garis panduan kertas latihan Kanji (Bentuk salib tengah) */
                    .kanji-box::before {
                        content: '';
                        position: absolute;
                        left: 50%;
                        top: 0;
                        bottom: 0;
                        width: 1px;
                        border-left: 1px dashed $gridColorHex;
                        opacity: 0.5;
                        z-index: 1;
                    }
                    .kanji-box::after {
                        content: '';
                        position: absolute;
                        top: 50%;
                        left: 0;
                        right: 0;
                        height: 1px;
                        border-top: 1px dashed $gridColorHex;
                        opacity: 0.5;
                        z-index: 1;
                    }
                    svg {
                        width: 180px !important;
                        height: 180px !important;
                        z-index: 2;
                    }
                    /* Stroke styling - Awalnya 100% tersembunyi agar kanvas mulai bersih */
                    svg path {
                        stroke: $strokeColorHex !important;
                        stroke-width: 3.5 !important;
                        stroke-linecap: round !important;
                        stroke-linejoin: round !important;
                        fill: none !important;
                        opacity: 0;
                        stroke-dashoffset: 9999;
                        stroke-dasharray: 9999;
                    }
                    /* Nomor urutan goresan */
                    svg text {
                        fill: $textColorHex !important;
                        font-size: 10px !important;
                        font-weight: bold !important;
                        opacity: 0;
                        transition: opacity 0.25s ease;
                    }
                </style>
            </head>
            <body>
                <div class="kanji-box" id="box">
                    $cleanSvg
                </div>
                <script>
                    let paths = [];
                    let texts = [];
                    let pathLengths = [];
                    let currentIndex = 0;
                    let isPlaying = false;
                    let isPaused = false;
                    let isFinished = false;
                    let strokeTimeout = null;

                    function notify(state) {
                        try {
                            if (window.AndroidBridge && window.AndroidBridge.onStateChanged) {
                                window.AndroidBridge.onStateChanged(state);
                            }
                        } catch (e) {}
                    }

                    function initPlayer() {
                        paths = Array.from(document.querySelectorAll('svg path'));
                        texts = Array.from(document.querySelectorAll('svg text'));

                        pathLengths = paths.map(p => {
                            const len = p.getTotalLength ? p.getTotalLength() : 200;
                            p.style.strokeDasharray = len;
                            p.style.strokeDashoffset = len;
                            p.style.opacity = '0';
                            p.style.transition = 'none';
                            return len;
                        });

                        texts.forEach(t => {
                            t.style.opacity = '0';
                        });

                        currentIndex = 0;
                        isPlaying = false;
                        isPaused = false;
                        isFinished = false;
                        notify('IDLE');
                    }

                    function playNextStroke() {
                        if (currentIndex >= paths.length) {
                            isPlaying = false;
                            isFinished = true;
                            notify('COMPLETED');
                            return;
                        }

                        isPlaying = true;
                        notify('PLAYING');

                        const p = paths[currentIndex];
                        const t = texts[currentIndex];
                        const len = pathLengths[currentIndex];

                        p.style.opacity = '1';
                        p.style.transition = 'none';
                        p.style.strokeDashoffset = len;

                        void p.getBoundingClientRect();

                        const duration = Math.max(0.38, len / 140);
                        p.style.transition = 'stroke-dashoffset ' + duration + 's ease-in-out';
                        p.style.strokeDashoffset = '0';

                        if (t) {
                            t.style.transition = 'opacity 0.25s ease';
                            t.style.opacity = '0.9';
                        }

                        currentIndex++;

                        strokeTimeout = setTimeout(() => {
                            if (isPlaying) {
                                playNextStroke();
                            }
                        }, (duration * 1000) + 120);
                    }

                    function startPlay() {
                        if (isFinished) {
                            replay();
                            return;
                        }
                        isPlaying = true;
                        isPaused = false;
                        playNextStroke();
                    }

                    function pausePlay() {
                        if (strokeTimeout) {
                            clearTimeout(strokeTimeout);
                            strokeTimeout = null;
                        }
                        isPlaying = false;
                        isPaused = true;
                        notify('PAUSED');
                    }

                    function replay() {
                        if (strokeTimeout) {
                            clearTimeout(strokeTimeout);
                            strokeTimeout = null;
                        }
                        initPlayer();
                        setTimeout(() => {
                            startPlay();
                        }, 250);
                    }

                    window.onload = function() {
                        initPlayer();
                        setTimeout(startPlay, 350);
                    };
                </script>
            </body>
            </html>
        """.trimIndent()
    }
}
