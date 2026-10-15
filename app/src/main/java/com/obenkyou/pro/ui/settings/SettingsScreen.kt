package com.obenkyou.pro.ui.settings

import android.widget.Toast
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Palette
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.obenkyou.pro.data.AppPreferences
import com.obenkyou.pro.domain.engine.GeminiSenseiService
import com.obenkyou.pro.ui.components.ThemeSelectorBottomSheet
import com.obenkyou.pro.ui.components.bounceClick
import com.obenkyou.pro.ui.theme.LocalObenkyouPalette
import com.obenkyou.pro.ui.theme.LocalThemeUpdater

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SettingsScreen(onBack: () -> Unit) {
    val context = LocalContext.current
    val palette = LocalObenkyouPalette.current
    val updateTheme = LocalThemeUpdater.current

    var showThemeSelector by remember { mutableStateOf(false) }
    var aiEnabled by remember { mutableStateOf(AppPreferences.isAiEnabled(context)) }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        "Pengaturan",
                        fontWeight = FontWeight.Bold,
                        color = palette.textPrimary
                    )
                },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = "Back",
                            tint = palette.textPrimary
                        )
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = palette.background
                )
            )
        },
        containerColor = palette.background
    ) { paddingValues ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .verticalScroll(rememberScrollState())
                .padding(16.dp)
        ) {
            // ---- Tema Estetik (KanaDojo / Monkeytype) ----
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .bounceClick(scaleDown = 0.98f) { showThemeSelector = true },
                colors = CardDefaults.cardColors(containerColor = palette.surface),
                shape = RoundedCornerShape(16.dp),
                border = BorderStroke(1.dp, palette.outline)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = Icons.Default.Palette,
                                contentDescription = "Tema",
                                tint = palette.primary,
                                modifier = Modifier.size(24.dp)
                            )
                            Spacer(modifier = Modifier.width(10.dp))
                            Column {
                                Text(
                                    text = "Tema Tampilan Estetik",
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 16.sp,
                                    color = palette.textPrimary
                                )
                                Text(
                                    text = "${palette.name} • ${palette.subtitle}",
                                    fontSize = 12.sp,
                                    color = palette.textSecondary
                                )
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(14.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        // Swatches warna tema aktif
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            Box(
                                modifier = Modifier
                                    .size(20.dp)
                                    .clip(CircleShape)
                                    .background(palette.background)
                            )
                            Box(
                                modifier = Modifier
                                    .size(20.dp)
                                    .clip(CircleShape)
                                    .background(palette.surface)
                            )
                            Box(
                                modifier = Modifier
                                    .size(20.dp)
                                    .clip(CircleShape)
                                    .background(palette.primary)
                            )
                            Box(
                                modifier = Modifier
                                    .size(20.dp)
                                    .clip(CircleShape)
                                    .background(palette.accent)
                            )
                        }

                        Button(
                            onClick = { showThemeSelector = true },
                            shape = RoundedCornerShape(10.dp),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = palette.surfaceVariant,
                                contentColor = palette.textPrimary
                            ),
                            border = BorderStroke(1.dp, palette.outline)
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Filled.Palette,
                                    contentDescription = null,
                                    tint = palette.accent,
                                    modifier = Modifier.size(15.dp)
                                )
                                Text("Ganti Tema", fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
                            }
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            // ---- AI Sensei Assistant ----
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(containerColor = palette.surface),
                shape = RoundedCornerShape(16.dp),
                border = BorderStroke(1.dp, palette.outline)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "AI Sensei Assistant",
                                fontWeight = FontWeight.Bold,
                                fontSize = 16.sp,
                                color = palette.textPrimary
                            )
                            Spacer(modifier = Modifier.height(2.dp))
                            Text(
                                text = "Bimbingan cerdas penjelasan Kanji, Mnemonic, dan evaluasi kuis secara instan.",
                                fontSize = 12.sp,
                                color = palette.textSecondary
                            )
                        }
                        Switch(
                            checked = aiEnabled,
                            onCheckedChange = {
                                aiEnabled = it
                                AppPreferences.setAiEnabled(context, it)
                                val msg = if (it) "AI Sensei diaktifkan" else "AI Sensei dinonaktifkan"
                                Toast.makeText(context, msg, Toast.LENGTH_SHORT).show()
                            }
                        )
                    }

                    Spacer(modifier = Modifier.height(10.dp))
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Box(
                            modifier = Modifier
                                .size(8.dp)
                                .clip(CircleShape)
                                .background(if (aiEnabled) palette.masteryMastered else palette.masteryEmpty)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = if (aiEnabled) "Status: Aktif (Hybrid Sensei Engine & Cloud)" else "Status: Nonaktif",
                            fontSize = 11.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = palette.textSecondary
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            // ---- Tentang & Lisensi ----
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(containerColor = palette.surface),
                shape = RoundedCornerShape(16.dp),
                border = BorderStroke(1.dp, palette.outline)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text(
                        text = "Tentang & Lisensi",
                        fontWeight = FontWeight.Bold,
                        fontSize = 16.sp,
                        color = palette.textPrimary
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    Text("Obenkyou Pro • 自然な日本語", fontSize = 13.sp, color = palette.textPrimary)
                    Text("Aplikasi belajar Bahasa Jepang offline bergaya KanaDojo & Monkeytype.", fontSize = 12.sp, color = palette.textSecondary)

                    Spacer(modifier = Modifier.height(10.dp))
                    HorizontalDivider(color = palette.outline)
                    Spacer(modifier = Modifier.height(10.dp))

                    Text(
                        text = "Data kamus, kanji, kosakata, dan tata bahasa bersumber dari proyek terbuka dan digunakan di bawah lisensi Creative Commons Attribution-ShareAlike (CC BY-SA).",
                        fontSize = 12.sp,
                        color = palette.textSecondary,
                        lineHeight = 16.sp
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = "• OpenJLPT (CC BY-SA 4.0)\n" +
                            "• KANJIDIC2 & JMdict — EDRDG (CC BY-SA 4.0)\n" +
                            "• Jitendex Japanese–Indonesian — terjemahan arti (CC BY-SA 4.0)\n" +
                            "• Tatoeba — contoh kalimat (CC BY 2.0 FR)\n" +
                            "• KanjiVG — data urutan goresan (CC BY-SA 3.0)",
                        fontSize = 12.sp,
                        color = palette.textPrimary,
                        lineHeight = 18.sp
                    )
                }
            }

            Spacer(modifier = Modifier.height(24.dp))
        }
    }

    if (showThemeSelector) {
        ThemeSelectorBottomSheet(
            currentThemeId = palette.id,
            onSelectTheme = { selectedTheme ->
                updateTheme(selectedTheme.id)
                showThemeSelector = false
            },
            onDismissRequest = {
                showThemeSelector = false
            }
        )
    }
}
