package com.obenkyou.pro.ui.menu

import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Palette
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.obenkyou.pro.R
import com.obenkyou.pro.data.AppDatabase
import com.obenkyou.pro.data.AppPreferences
import com.obenkyou.pro.domain.engine.MasteryColorMapper
import com.obenkyou.pro.ui.components.BentoMenuCard
import com.obenkyou.pro.ui.components.ModernHeaderHUD
import com.obenkyou.pro.ui.components.ThemeSelectorBottomSheet
import com.obenkyou.pro.ui.theme.LocalObenkyouPalette
import com.obenkyou.pro.ui.theme.LocalThemeUpdater

/** Kana disimpan dengan key "KANA:<karakter>"; deteksi katakana dari rentang Unicode. */
private fun isKatakanaStat(itemId: String): Boolean {
    val ch = itemId.removePrefix("KANA:").firstOrNull() ?: return false
    return ch.code >= 0x30A0
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MainMenuScreen(
    database: AppDatabase,
    onNavigateToLearn: (String) -> Unit,
    onNavigateToTest: (String) -> Unit,
    onNavigateToSettings: () -> Unit
) {
    val context = LocalContext.current
    val palette = LocalObenkyouPalette.current
    val updateTheme = LocalThemeUpdater.current
    var showThemeSelector by remember { mutableStateOf(false) }

    val kanjiStats by database.userStatDao().getStatsByCategory("KANJI").collectAsState(initial = emptyList())
    val vocabStats by database.userStatDao().getStatsByCategory("VOCAB").collectAsState(initial = emptyList())
    val kanaStats by database.userStatDao().getStatsByCategory("KANA").collectAsState(initial = emptyList())
    val numberStats by database.userStatDao().getStatsByCategory("NUMBER").collectAsState(initial = emptyList())
    val particleStats by database.userStatDao().getStatsByCategory("PARTICLE").collectAsState(initial = emptyList())
    val grammarStats by database.userStatDao().getStatsByCategory("GRAMMAR").collectAsState(initial = emptyList())

    val hiraCount by database.kanaDao().getKanaCountFlow("HIRAGANA").collectAsState(initial = 0)
    val kataCount by database.kanaDao().getKanaCountFlow("KATAKANA").collectAsState(initial = 0)
    val numberCount by database.numberDao().getNumbersCountFlow().collectAsState(initial = 0)
    val kanjiCount by database.kanjiDao().getKanjiCountFlow().collectAsState(initial = 0)
    val vocabCount by database.vocabDao().getVocabCountFlow().collectAsState(initial = 0)
    val particleCount by database.particleDao().getParticlesCountFlow().collectAsState(initial = 0)
    val grammarCount by database.grammarDao().getGrammarCountFlow().collectAsState(initial = 0)

    val hiraCounts = MasteryColorMapper.calculateDistribution(
        kanaStats.filter { !isKatakanaStat(it.itemId) }.map { it.statisticalWeight }, hiraCount
    )
    val kataCounts = MasteryColorMapper.calculateDistribution(
        kanaStats.filter { isKatakanaStat(it.itemId) }.map { it.statisticalWeight }, kataCount
    )
    val numberCounts = MasteryColorMapper.calculateDistribution(numberStats.map { it.statisticalWeight }, numberCount)
    val kanjiCounts = MasteryColorMapper.calculateDistribution(kanjiStats.map { it.statisticalWeight }, kanjiCount)
    val vocabCounts = MasteryColorMapper.calculateDistribution(vocabStats.map { it.statisticalWeight }, vocabCount)
    val particleCounts = MasteryColorMapper.calculateDistribution(particleStats.map { it.statisticalWeight }, particleCount)
    val grammarCounts = MasteryColorMapper.calculateDistribution(grammarStats.map { it.statisticalWeight }, grammarCount)

    val xp = AppPreferences.getXp(context)
    val streak = AppPreferences.getStreakDays(context)
    val todayAnswered = AppPreferences.getTodayAnswered(context)
    val dailyGoal = AppPreferences.getDailyGoal(context)

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Image(
                            painter = painterResource(id = R.drawable.app_icon),
                            contentDescription = "Obenkyou Pro Logo",
                            modifier = Modifier
                                .size(36.dp)
                                .clip(RoundedCornerShape(10.dp))
                        )
                        Spacer(modifier = Modifier.width(12.dp))
                        Column {
                            Text(
                                text = "Obenkyou Pro",
                                fontSize = 18.sp,
                                fontWeight = FontWeight.ExtraBold,
                                color = palette.textPrimary
                            )
                            Text(
                                text = "KanaDojo Reborn • 自然な日本語",
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Medium,
                                color = palette.textSecondary
                            )
                        }
                    }
                },
                actions = {
                    // Quick Theme Switcher Button
                    IconButton(onClick = { showThemeSelector = true }) {
                        Icon(
                            imageVector = Icons.Default.Palette,
                            contentDescription = "Ganti Tema Estetik",
                            tint = palette.primary
                        )
                    }
                    IconButton(onClick = { onNavigateToLearn("KANJI") }) {
                        Icon(
                            imageVector = Icons.Default.Search,
                            contentDescription = "Cari Kanji",
                            tint = palette.textSecondary
                        )
                    }
                    IconButton(onClick = onNavigateToSettings) {
                        Icon(
                            imageVector = Icons.Default.Settings,
                            contentDescription = "Pengaturan & Info",
                            tint = palette.textSecondary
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
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .padding(vertical = 4.dp)
        ) {
            // Modern Header HUD (XP, Streak, Daily Goal)
            item {
                ModernHeaderHUD(
                    xp = xp,
                    streak = streak,
                    todayAnswered = todayAnswered,
                    dailyGoal = dailyGoal
                )
            }

            // 1. Hiragana
            item {
                BentoMenuCard(
                    titleJa = "あ",
                    titleId = "Hiragana",
                    subtitle = "ひらがな • 104 Karakter Dasar",
                    watermarkChar = "平",
                    masteryCounts = hiraCounts,
                    onLearnClick = { onNavigateToLearn("HIRAGANA") },
                    onTestClick = { onNavigateToTest("HIRAGANA") }
                )
            }

            // 2. Katakana
            item {
                BentoMenuCard(
                    titleJa = "ア",
                    titleId = "Katakana",
                    subtitle = "カタカナ • 104 Karakter Kata Asing",
                    watermarkChar = "片",
                    masteryCounts = kataCounts,
                    onLearnClick = { onNavigateToLearn("KATAKANA") },
                    onTestClick = { onNavigateToTest("KATAKANA") }
                )
            }

            // 3. Kanji Dojo
            item {
                BentoMenuCard(
                    titleJa = "漢",
                    titleId = "Kanji Dojo",
                    subtitle = "常用漢字 • 2,387 Kanji (JLPT N5 - N1)",
                    watermarkChar = "漢",
                    masteryCounts = kanjiCounts,
                    onLearnClick = { onNavigateToLearn("KANJI") },
                    onTestClick = { onNavigateToTest("KANJI") }
                )
            }

            // 4. Vocabulary
            item {
                BentoMenuCard(
                    titleJa = "語",
                    titleId = "Vocabulary",
                    subtitle = "語彙 • 8,138 Kosakata Lengkap",
                    watermarkChar = "語",
                    masteryCounts = vocabCounts,
                    onLearnClick = { onNavigateToLearn("VOCAB") },
                    onTestClick = { onNavigateToTest("VOCAB") }
                )
            }

            // 5. Numbers & Counters
            item {
                BentoMenuCard(
                    titleJa = "数",
                    titleId = "Numbers",
                    subtitle = "数字 • Angka, Tanggal & Counter Satuan",
                    watermarkChar = "数",
                    masteryCounts = numberCounts,
                    onLearnClick = { onNavigateToLearn("NUMBERS") },
                    onTestClick = { onNavigateToTest("NUMBERS") }
                )
            }

            // 6. Particles
            item {
                BentoMenuCard(
                    titleJa = "助",
                    titleId = "Particles",
                    subtitle = "助詞 • 15 Partikel & Soal Isian Rumpang",
                    watermarkChar = "助",
                    masteryCounts = particleCounts,
                    onLearnClick = { onNavigateToLearn("PARTICLES") },
                    onTestClick = { onNavigateToTest("PARTICLES") }
                )
            }

            // 7. Grammar
            item {
                BentoMenuCard(
                    titleJa = "文",
                    titleId = "Grammar",
                    subtitle = "文法 • Panduan Tata Bahasa Obenkyou",
                    watermarkChar = "文",
                    masteryCounts = grammarCounts,
                    onLearnClick = { onNavigateToLearn("GRAMMAR") },
                    onTestClick = null
                )
            }

            item {
                Spacer(modifier = Modifier.height(32.dp))
            }
        }
    }

    // Modal Bottom Sheet untuk Pemilih Tema Estetik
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
