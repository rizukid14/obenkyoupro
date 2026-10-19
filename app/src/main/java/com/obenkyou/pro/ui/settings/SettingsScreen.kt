package com.obenkyou.pro.ui.settings

import android.widget.Toast
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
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
import androidx.compose.material.icons.automirrored.filled.VolumeOff
import androidx.compose.material.icons.automirrored.filled.VolumeUp
import androidx.compose.foundation.horizontalScroll
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Adjust
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Palette
import androidx.compose.material.icons.filled.Remove
import androidx.compose.material.icons.filled.Tune
import androidx.compose.material.icons.filled.Vibration
import androidx.compose.material3.Surface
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
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import kotlin.math.roundToInt
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.obenkyou.pro.ObenkyouApp
import com.obenkyou.pro.data.AppPreferences
import com.obenkyou.pro.domain.engine.GeminiSenseiService
import com.obenkyou.pro.domain.engine.SoundEffectManager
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
    val soundManager = remember { ObenkyouApp.instance.soundEffectManager }

    var showThemeSelector by remember { mutableStateOf(false) }
    var sfxEnabled by remember { mutableStateOf(AppPreferences.isSfxEnabled(context)) }
    var hapticsEnabled by remember { mutableStateOf(AppPreferences.isHapticsEnabled(context)) }
    var aiEnabled by remember { mutableStateOf(AppPreferences.isAiEnabled(context)) }

    var configuredDailyGoal by remember { mutableStateOf(AppPreferences.getConfiguredDailyGoal(context)) }
    var effectiveTodayGoal by remember { mutableStateOf(AppPreferences.getEffectiveDailyGoal(context)) }
    var isLockedForTomorrow by remember { mutableStateOf(AppPreferences.isTodayGoalLockedForTomorrow(context)) }

    var configuredTestQuestionCount by remember { mutableStateOf(AppPreferences.getTestQuestionCount(context)) }
    var testSliderValue by remember(configuredTestQuestionCount) { mutableFloatStateOf(configuredTestQuestionCount.toFloat()) }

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

            // ---- Target Belajar Harian (20 - 100 Soal) ----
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
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.weight(1f)
                        ) {
                            Icon(
                                imageVector = Icons.Default.Adjust,
                                contentDescription = "Target Harian",
                                tint = palette.primary,
                                modifier = Modifier.size(24.dp)
                            )
                            Spacer(modifier = Modifier.width(12.dp))
                            Column {
                                Text(
                                    text = "Target Belajar Harian",
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 16.sp,
                                    color = palette.textPrimary
                                )
                                Spacer(modifier = Modifier.height(2.dp))
                                Text(
                                    text = "Batas soal per hari (minimal 20, maksimal 100).",
                                    fontSize = 12.sp,
                                    color = palette.textSecondary
                                )
                            }
                        }

                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(10.dp))
                                .background(palette.surfaceVariant)
                                .padding(horizontal = 10.dp, vertical = 6.dp)
                        ) {
                            Text(
                                text = "$configuredDailyGoal Soal",
                                fontSize = 13.sp,
                                fontWeight = FontWeight.Bold,
                                color = palette.primary
                            )
                        }
                    }

                    if (isLockedForTomorrow) {
                        Spacer(modifier = Modifier.height(10.dp))
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(10.dp))
                                .background(palette.masteryMastered.copy(alpha = 0.12f))
                                .border(BorderStroke(1.dp, palette.masteryMastered.copy(alpha = 0.35f)), RoundedCornerShape(10.dp))
                                .padding(10.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                imageVector = Icons.Default.Info,
                                contentDescription = null,
                                tint = palette.masteryMastered,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = "Target hari ini ($effectiveTodayGoal soal) sudah tercapai! Target baru ($configuredDailyGoal soal) akan aktif otomatis mulai besok.",
                                fontSize = 11.sp,
                                color = palette.textPrimary,
                                lineHeight = 16.sp
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(14.dp))

                    val targetPresets = listOf(20, 30, 50, 75, 100)
                    val currentPresetIndex = targetPresets.indexOf(configuredDailyGoal).let { idx ->
                        if (idx >= 0) idx else targetPresets.indexOf(targetPresets.minBy { p -> kotlin.math.abs(p - configuredDailyGoal) })
                    }

                    Slider(
                        value = currentPresetIndex.toFloat(),
                        onValueChange = {
                            val index = kotlin.math.round(it).toInt().coerceIn(0, targetPresets.size - 1)
                            val newGoal = targetPresets[index]
                            configuredDailyGoal = newGoal
                            AppPreferences.setDailyGoal(context, newGoal)
                            effectiveTodayGoal = AppPreferences.getEffectiveDailyGoal(context)
                            isLockedForTomorrow = AppPreferences.isTodayGoalLockedForTomorrow(context)
                        },
                        valueRange = 0f..(targetPresets.size - 1).toFloat(),
                        steps = targetPresets.size - 2, // 3 steps (titik diskrit: 0, 1, 2, 3, 4)
                        colors = SliderDefaults.colors(
                            thumbColor = palette.primary,
                            activeTrackColor = palette.primary,
                            inactiveTrackColor = palette.outline
                        ),
                        modifier = Modifier.fillMaxWidth()
                    )

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        targetPresets.forEachIndexed { index, preset ->
                            val isSelected = configuredDailyGoal == preset
                            Box(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(8.dp))
                                    .background(if (isSelected) palette.primary else palette.surfaceVariant)
                                    .clickable {
                                        soundManager.playCardTap()
                                        configuredDailyGoal = preset
                                        AppPreferences.setDailyGoal(context, preset)
                                        effectiveTodayGoal = AppPreferences.getEffectiveDailyGoal(context)
                                        isLockedForTomorrow = AppPreferences.isTodayGoalLockedForTomorrow(context)
                                    }
                                    .padding(horizontal = 10.dp, vertical = 6.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = "$preset",
                                    fontSize = 12.sp,
                                    fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                                    color = if (isSelected) palette.background else palette.textPrimary
                                )
                            }
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            // ---- Jumlah Soal per Sesi Tes (20 - 50 Soal) ----
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(containerColor = palette.surface),
                shape = RoundedCornerShape(16.dp),
                border = BorderStroke(1.dp, palette.accent.copy(alpha = 0.45f))
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    val updateQuestionCount: (Int) -> Unit = { count ->
                        val clamped = count.coerceIn(20, 50)
                        configuredTestQuestionCount = clamped
                        testSliderValue = clamped.toFloat()
                        AppPreferences.setTestQuestionCount(context, clamped)
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.weight(1f)
                        ) {
                            Icon(
                                imageVector = Icons.Default.Tune,
                                contentDescription = "Sesi Tes",
                                tint = palette.accent,
                                modifier = Modifier.size(24.dp)
                            )
                            Spacer(modifier = Modifier.width(12.dp))
                            Column {
                                Text(
                                    text = "Jumlah Soal Sesi Tes",
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 16.sp,
                                    color = palette.textPrimary
                                )
                                Spacer(modifier = Modifier.height(2.dp))
                                Text(
                                    text = "Semua modul tes (20 - 50 soal).",
                                    fontSize = 12.sp,
                                    color = palette.textSecondary
                                )
                            }
                        }

                        Spacer(modifier = Modifier.width(8.dp))

                        // Stepper Counter: [-] XX Soal [+]
                        Surface(
                            shape = RoundedCornerShape(10.dp),
                            color = palette.accent.copy(alpha = 0.12f),
                            border = BorderStroke(1.dp, palette.accent.copy(alpha = 0.35f))
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                modifier = Modifier.padding(horizontal = 2.dp, vertical = 2.dp)
                            ) {
                                IconButton(
                                    onClick = {
                                        soundManager.playCardTap()
                                        updateQuestionCount(configuredTestQuestionCount - 5)
                                    },
                                    enabled = configuredTestQuestionCount > 20,
                                    modifier = Modifier.size(28.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.Remove,
                                        contentDescription = "Kurang 5",
                                        tint = if (configuredTestQuestionCount > 20) palette.accent else palette.textSecondary.copy(alpha = 0.3f),
                                        modifier = Modifier.size(15.dp)
                                    )
                                }

                                Text(
                                    text = "$configuredTestQuestionCount Soal",
                                    fontSize = 12.5.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = palette.accent,
                                    modifier = Modifier.padding(horizontal = 4.dp)
                                )

                                IconButton(
                                    onClick = {
                                        soundManager.playCardTap()
                                        updateQuestionCount(configuredTestQuestionCount + 5)
                                    },
                                    enabled = configuredTestQuestionCount < 50,
                                    modifier = Modifier.size(28.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.Add,
                                        contentDescription = "Tambah 5",
                                        tint = if (configuredTestQuestionCount < 50) palette.accent else palette.textSecondary.copy(alpha = 0.3f),
                                        modifier = Modifier.size(15.dp)
                                    )
                                }
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(14.dp))

                    // Smooth full-width Slider with accent palette (100% accurate drag tracking)
                    Slider(
                        value = testSliderValue,
                        onValueChange = {
                            testSliderValue = it
                            configuredTestQuestionCount = it.roundToInt().coerceIn(20, 50)
                        },
                        onValueChangeFinished = {
                            AppPreferences.setTestQuestionCount(context, configuredTestQuestionCount)
                        },
                        valueRange = 20f..50f,
                        colors = SliderDefaults.colors(
                            thumbColor = palette.accent,
                            activeTrackColor = palette.accent,
                            inactiveTrackColor = palette.outline.copy(alpha = 0.35f)
                        ),
                        modifier = Modifier.fillMaxWidth()
                    )

                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 4.dp),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text("Min 20", fontSize = 11.sp, color = palette.textSecondary)
                        Text("Max 50", fontSize = 11.sp, color = palette.textSecondary)
                    }

                    Spacer(modifier = Modifier.height(10.dp))

                    // Preset Chips bergaya Pill Terformat (Equal weight, responsive, no overflow)
                    val testPresets = listOf(20, 25, 30, 40, 50)
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        testPresets.forEach { preset ->
                            val isSelected = configuredTestQuestionCount == preset
                            Box(
                                modifier = Modifier
                                    .weight(1f)
                                    .clip(RoundedCornerShape(20.dp))
                                    .background(if (isSelected) palette.accent else palette.surfaceVariant)
                                    .border(
                                        BorderStroke(
                                            1.dp,
                                            if (isSelected) palette.accent else palette.outline.copy(alpha = 0.45f)
                                        ),
                                        RoundedCornerShape(20.dp)
                                    )
                                    .clickable {
                                        soundManager.playCardTap()
                                        updateQuestionCount(preset)
                                    }
                                    .padding(vertical = 7.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = "$preset",
                                    fontSize = 12.sp,
                                    fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                                    color = if (isSelected) palette.background else palette.textPrimary
                                )
                            }
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            // ---- Audio & Efek Suara (SFX) ----
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(containerColor = palette.surface),
                shape = RoundedCornerShape(16.dp),
                border = BorderStroke(1.dp, palette.outline)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    // Item 1: SFX Toggle
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.weight(1f)
                        ) {
                            Icon(
                                imageVector = if (sfxEnabled) Icons.AutoMirrored.Filled.VolumeUp else Icons.AutoMirrored.Filled.VolumeOff,
                                contentDescription = "SFX",
                                tint = if (sfxEnabled) palette.primary else palette.textSecondary,
                                modifier = Modifier.size(24.dp)
                            )
                            Spacer(modifier = Modifier.width(12.dp))
                            Column {
                                Text(
                                    text = "Efek Suara (SFX)",
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 16.sp,
                                    color = palette.textPrimary
                                )
                                Spacer(modifier = Modifier.height(2.dp))
                                Text(
                                    text = "Denting marimba saat benar, soft thud saat salah, dan fanfare.",
                                    fontSize = 12.sp,
                                    color = palette.textSecondary
                                )
                            }
                        }
                        Spacer(modifier = Modifier.width(8.dp))
                        Switch(
                            checked = sfxEnabled,
                            onCheckedChange = {
                                sfxEnabled = it
                                AppPreferences.setSfxEnabled(context, it)
                                if (it) {
                                    ObenkyouApp.instance.soundEffectManager.playCorrectChime(1)
                                }
                                val msg = if (it) "Efek suara diaktifkan" else "Efek suara dimatikan"
                                Toast.makeText(context, msg, Toast.LENGTH_SHORT).show()
                            }
                        )
                    }

                    Spacer(modifier = Modifier.height(12.dp))
                    HorizontalDivider(color = palette.outline.copy(alpha = 0.5f))
                    Spacer(modifier = Modifier.height(12.dp))

                    // Item 2: Haptic Feedback Toggle
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.weight(1f)
                        ) {
                            Icon(
                                imageVector = Icons.Default.Vibration,
                                contentDescription = "Getaran",
                                tint = if (hapticsEnabled) palette.accent else palette.textSecondary,
                                modifier = Modifier.size(24.dp)
                            )
                            Spacer(modifier = Modifier.width(12.dp))
                            Column {
                                Text(
                                    text = "Getaran Haptik",
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 16.sp,
                                    color = palette.textPrimary
                                )
                                Spacer(modifier = Modifier.height(2.dp))
                                Text(
                                    text = "Umpan balik sentuhan taktil saat menjawab dan memilih kartu.",
                                    fontSize = 12.sp,
                                    color = palette.textSecondary
                                )
                            }
                        }
                        Spacer(modifier = Modifier.width(8.dp))
                        Switch(
                            checked = hapticsEnabled,
                            onCheckedChange = {
                                hapticsEnabled = it
                                AppPreferences.setHapticsEnabled(context, it)
                                if (it) {
                                    ObenkyouApp.instance.soundEffectManager.playCardTap()
                                }
                                val msg = if (it) "Getaran haptik diaktifkan" else "Getaran haptik dimatikan"
                                Toast.makeText(context, msg, Toast.LENGTH_SHORT).show()
                            }
                        )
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

            // ---- Reset Progres & Riwayat (aksi destruktif, selalu dengan konfirmasi) ----
            ResetProgressSection()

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
