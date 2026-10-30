package com.obenkyou.pro.ui.components

import android.annotation.SuppressLint
import android.webkit.WebView
import android.webkit.WebViewClient
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Brush
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView
import com.obenkyou.pro.data.entity.KanjiEntity
import com.obenkyou.pro.domain.engine.KanjiStrokeManager
import com.obenkyou.pro.ui.theme.LocalObenkyouPalette

@SuppressLint("SetJavaScriptEnabled")
@Composable
fun StrokeOrderDialog(
    kanji: KanjiEntity,
    onDismiss: () -> Unit
) {
    val context = LocalContext.current
    val palette = LocalObenkyouPalette.current

    var isLoading by remember { mutableStateOf(true) }
    var svgData by remember { mutableStateOf<String?>(null) }
    var webViewInstance by remember { mutableStateOf<WebView?>(null) }
    var playbackState by remember { mutableStateOf("PLAYING") }

    LaunchedEffect(kanji.kanji) {
        isLoading = true
        svgData = KanjiStrokeManager.loadStrokeSvg(context, kanji.kanji)
        isLoading = false
    }

    val strokeColorHex = String.format("#%06X", 0xFFFFFF and palette.textPrimary.toArgb())
    val gridColorHex = String.format("#%06X", 0xFFFFFF and palette.outline.toArgb())
    val bgColorHex = String.format("#%06X", 0xFFFFFF and palette.surfaceVariant.toArgb())
    val numberColorHex = String.format("#%06X", 0xFFFFFF and palette.primary.toArgb())

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = palette.surface,
        confirmButton = {
            Button(
                onClick = onDismiss,
                modifier = Modifier.bounce(),
                colors = ButtonDefaults.buttonColors(containerColor = palette.primary)
            ) {
                Text("Tutup", color = palette.onPrimary, fontWeight = FontWeight.Bold)
            }
        },
        title = {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    imageVector = Icons.Default.Brush,
                    contentDescription = null,
                    tint = palette.primary,
                    modifier = Modifier.size(24.dp)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Column {
                    Text(
                        text = "Urutan Goresan: ${kanji.kanji}",
                        fontWeight = FontWeight.Bold,
                        fontSize = 18.sp,
                        color = palette.textPrimary
                    )
                    Text(
                        text = "${kanji.strokeCount} Goresan • KanjiVG Official",
                        fontSize = 12.sp,
                        color = palette.textSecondary
                    )
                }
            }
        },
        text = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState()),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                if (isLoading) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(210.dp)
                            .clip(RoundedCornerShape(12.dp))
                            .background(palette.background),
                        contentAlignment = Alignment.Center
                    ) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            CircularProgressIndicator(color = palette.primary, modifier = Modifier.size(36.dp))
                            Spacer(modifier = Modifier.height(10.dp))
                            Text(
                                text = "Memuat urutan goresan...",
                                fontSize = 12.sp,
                                color = palette.textSecondary
                            )
                        }
                    }
                } else if (svgData != null) {
                    // Tampilan Animasi Interaktif SVG KanjiVG via WebView
                    Box(
                        modifier = Modifier
                            .size(210.dp)
                            .clip(RoundedCornerShape(12.dp))
                            .border(1.dp, palette.outline, RoundedCornerShape(12.dp)),
                        contentAlignment = Alignment.Center
                    ) {
                        AndroidView(
                            factory = { ctx ->
                                WebView(ctx).apply {
                                    settings.javaScriptEnabled = true
                                    settings.domStorageEnabled = true
                                    setBackgroundColor(android.graphics.Color.TRANSPARENT)
                                    addJavascriptInterface(
                                        object {
                                            @android.webkit.JavascriptInterface
                                            fun onStateChanged(state: String) {
                                                post {
                                                    playbackState = state
                                                }
                                            }
                                        },
                                        "AndroidBridge"
                                    )
                                    webViewClient = WebViewClient()
                                    val html = KanjiStrokeManager.buildInteractiveStrokeHtml(
                                        svgContent = svgData!!,
                                        strokeColorHex = strokeColorHex,
                                        gridColorHex = gridColorHex,
                                        bgColorHex = bgColorHex,
                                        textColorHex = numberColorHex
                                    )
                                    loadDataWithBaseURL("https://cdn.jsdelivr.net", html, "text/html", "UTF-8", null)
                                    webViewInstance = this
                                }
                            },
                            update = { view ->
                                webViewInstance = view
                            },
                            modifier = Modifier.fillMaxWidth().height(210.dp)
                        )
                    }

                    Spacer(modifier = Modifier.height(14.dp))

                    // Tombol Kontrol Animasi Play / Pause / Replay Adaptif
                    Button(
                        onClick = {
                            when (playbackState) {
                                "PLAYING" -> {
                                    webViewInstance?.evaluateJavascript("pausePlay();", null)
                                    playbackState = "PAUSED"
                                }
                                "PAUSED", "IDLE" -> {
                                    webViewInstance?.evaluateJavascript("startPlay();", null)
                                    playbackState = "PLAYING"
                                }
                                "COMPLETED" -> {
                                    webViewInstance?.evaluateJavascript("replay();", null)
                                    playbackState = "PLAYING"
                                }
                            }
                        },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(46.dp)
                            .bounce(),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = palette.primary,
                            contentColor = palette.onPrimary
                        ),
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.Center
                        ) {
                            when (playbackState) {
                                "PLAYING" -> {
                                    Icon(
                                        imageVector = Icons.Default.Pause,
                                        contentDescription = "Jeda",
                                        modifier = Modifier.size(18.dp)
                                    )
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Text(
                                        text = "Jeda",
                                        fontSize = 13.5.sp,
                                        fontWeight = FontWeight.Bold
                                    )
                                }
                                "PAUSED" -> {
                                    Icon(
                                        imageVector = Icons.Default.PlayArrow,
                                        contentDescription = "Lanjutkan",
                                        modifier = Modifier.size(18.dp)
                                    )
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Text(
                                        text = "Lanjutkan",
                                        fontSize = 13.5.sp,
                                        fontWeight = FontWeight.Bold
                                    )
                                }
                                "COMPLETED" -> {
                                    Icon(
                                        imageVector = Icons.Default.Refresh,
                                        contentDescription = "Putar Ulang",
                                        modifier = Modifier.size(18.dp)
                                    )
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Text(
                                        text = "Putar Ulang",
                                        fontSize = 13.5.sp,
                                        fontWeight = FontWeight.Bold
                                    )
                                }
                                else -> {
                                    Icon(
                                        imageVector = Icons.Default.PlayArrow,
                                        contentDescription = "Putar",
                                        modifier = Modifier.size(18.dp)
                                    )
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Text(
                                        text = "Putar",
                                        fontSize = 13.5.sp,
                                        fontWeight = FontWeight.Bold
                                    )
                                }
                            }
                        }
                    }
                } else {
                    // Fallback Offline: Grid Kanji Tradisional
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(180.dp)
                            .clip(RoundedCornerShape(12.dp))
                            .background(palette.background)
                            .border(1.5.dp, palette.outline, RoundedCornerShape(12.dp)),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = kanji.kanji,
                            fontSize = 88.sp,
                            fontWeight = FontWeight.Bold,
                            color = palette.textPrimary
                        )
                    }

                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = "Mode Offline: Sambungkan internet sekali untuk mengunduh vektor animasi KanjiVG.",
                        fontSize = 11.sp,
                        color = palette.textSecondary
                    )
                }

                Spacer(modifier = Modifier.height(14.dp))

                // Aturan Dasar Menulis Kanji
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(8.dp))
                        .background(palette.surfaceVariant)
                        .padding(10.dp)
                ) {
                    Column {
                        Text(
                            text = "Pedoman Urutan Goresan Standar:",
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            color = palette.textPrimary
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = "1. Dari atas ke bawah (上から下へ)\n" +
                                "2. Dari kiri ke kanan (左から右へ)\n" +
                                "3. Goresan horizontal mendahului vertikal\n" +
                                "4. Garis tengah mendahului sayap kiri & kanan\n" +
                                "5. Bingkai luar sebelum isi dalam, tutup terakhir",
                            fontSize = 10.5.sp,
                            color = palette.textSecondary,
                            lineHeight = 15.sp
                        )
                    }
                }
            }
        }
    )
}
