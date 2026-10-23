package com.obenkyou.pro

import android.os.Build
import android.os.Bundle
import android.view.Display
import android.view.WindowManager
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.Surface
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import com.obenkyou.pro.data.AppPreferences
import com.obenkyou.pro.ui.navigation.AppNavigation
import com.obenkyou.pro.ui.theme.LocalThemeUpdater
import com.obenkyou.pro.ui.theme.ObenkyouTheme
import com.obenkyou.pro.ui.theme.ThemeRegistry

class MainActivity : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        forceHighRefreshRate()
        enableEdgeToEdge()

        val database = (application as ObenkyouApp).database

        setContent {
            var activeThemeId by remember { mutableStateOf(AppPreferences.getThemeId(this)) }
            val activePalette = ThemeRegistry.getThemeById(activeThemeId)

            CompositionLocalProvider(
                LocalThemeUpdater provides { newThemeId: String ->
                    AppPreferences.setThemeId(this, newThemeId)
                    activeThemeId = newThemeId
                }
            ) {
                ObenkyouTheme(themePalette = activePalette) {
                    Surface(
                        modifier = Modifier.fillMaxSize(),
                        color = activePalette.background
                    ) {
                        AppNavigation(database = database)
                    }
                }
            }
        }
    }

    override fun onResume() {
        super.onResume()
        // Pastikan refresh rate tinggi tetap terkunci saat user kembali ke aplikasi
        forceHighRefreshRate()
    }

    /**
     * Memaksa layar mengunci refresh rate tertinggi (120Hz/90Hz) pada perangkat dengan
     * adaptive refresh rate agresif (khususnya Samsung One UI / Galaxy A55).
     */
    private fun forceHighRefreshRate() {
        try {
            val lp = window.attributes

            // 1. Level Window Display Mode (Android 11+ / API 30+)
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
                val currentDisplay: Display? = display
                if (currentDisplay != null) {
                    val supportedModes = currentDisplay.supportedModes
                    val currentMode = currentDisplay.mode
                    val maxMode = supportedModes
                        .filter { it.physicalWidth == currentMode.physicalWidth && it.physicalHeight == currentMode.physicalHeight }
                        .maxByOrNull { it.refreshRate }
                        ?: supportedModes.maxByOrNull { it.refreshRate }

                    if (maxMode != null && maxMode.refreshRate >= 89f) {
                        lp.preferredDisplayModeId = maxMode.modeId
                    }
                }
            }

            // 2. Fallback legacy preferredRefreshRate
            @Suppress("DEPRECATION")
            lp.preferredRefreshRate = 120f
            window.attributes = lp
        } catch (_: Throwable) {
            // Abaikan jika vendor ROM tidak mengizinkan modifikasi mode display
        }
    }
}
