package com.obenkyou.pro

import android.os.Bundle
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
}
