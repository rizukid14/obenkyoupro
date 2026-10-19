package com.obenkyou.pro.ui.menu

import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Arrangement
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
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.Palette
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.outlined.Info
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import com.obenkyou.pro.ui.components.MasteryInfoGuideDialog
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalLifecycleOwner
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.obenkyou.pro.R
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import com.obenkyou.pro.data.AppDatabase
import com.obenkyou.pro.data.AppPreferences
import com.obenkyou.pro.domain.engine.MasteryColorMapper
import com.obenkyou.pro.ui.animations.EntranceAnimation
import com.obenkyou.pro.ui.animations.entrance
import com.obenkyou.pro.ui.components.BentoMenuCard
import com.obenkyou.pro.ui.components.CustomAiTestCard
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
    onNavigateToSettings: () -> Unit,
    onNavigateToHistory: () -> Unit,
    onNavigateToAchievements: () -> Unit = {},
    onNavigateToStreak: () -> Unit = {},
    onNavigateToStatistics: () -> Unit = {},
    onNavigateToCustomAiTest: (jlptLevel: String, questionType: String, topic: String, count: Int) -> Unit = { _, _, _, _ -> }
) {
    val context = LocalContext.current
    val palette = LocalObenkyouPalette.current
    val updateTheme = LocalThemeUpdater.current
    var showThemeSelector by remember { mutableStateOf(false) }

    // Paksa baca ulang statistik setiap layar kembali aktif, agar penguasaan/warna
    // langsung mencerminkan tes yang baru selesai.
    val lifecycleOwner = LocalLifecycleOwner.current
    var statsRefreshKey by remember { mutableIntStateOf(0) }
    DisposableEffect(lifecycleOwner) {
        val observer = LifecycleEventObserver { _, event ->
            if (event == Lifecycle.Event.ON_RESUME) statsRefreshKey++
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose { lifecycleOwner.lifecycle.removeObserver(observer) }
    }

    val kanjiStats by remember(statsRefreshKey) { database.userStatDao().getStatsByCategory("KANJI") }.collectAsState(initial = emptyList())
    val vocabStats by remember(statsRefreshKey) { database.userStatDao().getStatsByCategory("VOCAB") }.collectAsState(initial = emptyList())
    val kanaStats by remember(statsRefreshKey) { database.userStatDao().getStatsByCategory("KANA") }.collectAsState(initial = emptyList())
    val numberStats by remember(statsRefreshKey) { database.userStatDao().getStatsByCategory("NUMBER") }.collectAsState(initial = emptyList())
    val particleStats by remember(statsRefreshKey) { database.userStatDao().getStatsByCategory("PARTICLE") }.collectAsState(initial = emptyList())
    val grammarStats by remember(statsRefreshKey) { database.userStatDao().getStatsByCategory("GRAMMAR") }.collectAsState(initial = emptyList())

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

    var showMasteryInfoDialog by remember { mutableStateOf(false) }
    var selectedBentoModuleTitle by remember { mutableStateOf<String?>(null) }
    var selectedBentoCounts by remember { mutableStateOf<MasteryColorMapper.MasteryCounts?>(null) }

    val aggregateCounts = remember(hiraCounts, kataCounts, kanjiCounts, vocabCounts, particleCounts, numberCounts, grammarCounts) {
        val total = hiraCounts.totalCount + kataCounts.totalCount + kanjiCounts.totalCount + vocabCounts.totalCount + particleCounts.totalCount + numberCounts.totalCount + grammarCounts.totalCount
        val mastered = hiraCounts.masteredCount + kataCounts.masteredCount + kanjiCounts.masteredCount + vocabCounts.masteredCount + particleCounts.masteredCount + numberCounts.masteredCount + grammarCounts.masteredCount
        val good = hiraCounts.goodCount + kataCounts.goodCount + kanjiCounts.goodCount + vocabCounts.goodCount + particleCounts.goodCount + numberCounts.goodCount + grammarCounts.goodCount
        val review = hiraCounts.reviewCount + kataCounts.reviewCount + kanjiCounts.reviewCount + vocabCounts.reviewCount + particleCounts.reviewCount + numberCounts.reviewCount + grammarCounts.reviewCount
        val hard = hiraCounts.hardCount + kataCounts.hardCount + kanjiCounts.hardCount + vocabCounts.hardCount + particleCounts.hardCount + numberCounts.hardCount + grammarCounts.hardCount
        val unseen = hiraCounts.unseenCount + kataCounts.unseenCount + kanjiCounts.unseenCount + vocabCounts.unseenCount + particleCounts.unseenCount + numberCounts.unseenCount + grammarCounts.unseenCount
        val continuousSum = hiraCounts.continuousMasterySum + kataCounts.continuousMasterySum + kanjiCounts.continuousMasterySum + vocabCounts.continuousMasterySum + particleCounts.continuousMasterySum + numberCounts.continuousMasterySum + grammarCounts.continuousMasterySum
        MasteryColorMapper.MasteryCounts(
            unseenCount = unseen,
            hardCount = hard,
            reviewCount = review,
            goodCount = good,
            masteredCount = mastered,
            totalCount = total,
            continuousMasterySum = continuousSum
        )
    }

    val xp = AppPreferences.getXp(context)
    val streak = AppPreferences.getStreakDays(context)
    val todayAnswered = AppPreferences.getTodayAnswered(context)
    val dailyGoal = AppPreferences.getDailyGoal(context)

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.padding(vertical = 4.dp)
                    ) {
                        Image(
                            painter = painterResource(id = R.drawable.app_icon),
                            contentDescription = "Obenkyou Pro Logo",
                            modifier = Modifier
                                .size(36.dp)
                                .clip(RoundedCornerShape(10.dp))
                        )
                        Spacer(modifier = Modifier.width(10.dp))
                        Column {
                            Text(
                                text = "Obenkyou Pro",
                                fontSize = 17.sp,
                                fontWeight = FontWeight.ExtraBold,
                                color = palette.textPrimary,
                                maxLines = 1,
                                softWrap = false
                            )
                            Text(
                                text = "KanaDojo Reborn • 日本語",
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Medium,
                                color = palette.textSecondary,
                                maxLines = 1,
                                softWrap = false,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }
                },
                actions = {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(2.dp),
                        modifier = Modifier.padding(end = 4.dp)
                    ) {
                        // Quick Theme Switcher Button
                        IconButton(
                            onClick = { showThemeSelector = true },
                            modifier = Modifier.size(36.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Default.Palette,
                                contentDescription = "Ganti Tema Estetik",
                                tint = palette.primary,
                                modifier = Modifier.size(20.dp)
                            )
                        }
                        IconButton(
                            onClick = { onNavigateToLearn("KANJI") },
                            modifier = Modifier.size(36.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Default.Search,
                                contentDescription = "Cari Kanji",
                                tint = palette.textSecondary,
                                modifier = Modifier.size(20.dp)
                            )
                        }
                        IconButton(
                            onClick = onNavigateToHistory,
                            modifier = Modifier.size(36.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Default.History,
                                contentDescription = "Riwayat Soal",
                                tint = palette.textSecondary,
                                modifier = Modifier.size(20.dp)
                            )
                        }
                        IconButton(
                            onClick = {
                                selectedBentoModuleTitle = "Semua Modul"
                                selectedBentoCounts = aggregateCounts
                                showMasteryInfoDialog = true
                            },
                            modifier = Modifier.size(36.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Outlined.Info,
                                contentDescription = "Panduan Status Penguasaan",
                                tint = palette.primary,
                                modifier = Modifier.size(20.dp)
                            )
                        }
                        IconButton(
                            onClick = onNavigateToSettings,
                            modifier = Modifier.size(36.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Default.Settings,
                                contentDescription = "Pengaturan & Info",
                                tint = palette.textSecondary,
                                modifier = Modifier.size(20.dp)
                            )
                        }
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
                    dailyGoal = dailyGoal,
                    onXpClick = onNavigateToAchievements,
                    onStreakClick = onNavigateToStreak,
                    onGoalClick = onNavigateToStatistics
                )
            }

            // Kyoben AI Lab: Custom AI Test Generator
            item {
                CustomAiTestCard(
                    modifier = Modifier.entrance(EntranceAnimation.BOUNCE_IN_UP, delayMillis = 0),
                    onStartAiTest = onNavigateToCustomAiTest
                )
            }

            // 1. Hiragana
            item {
                BentoMenuCard(
                    modifier = Modifier.entrance(EntranceAnimation.BOUNCE_IN_UP, delayMillis = 40),
                    titleJa = "あ",
                    titleId = "Hiragana",
                    subtitle = "ひらがな • Karakter Dasar",
                    watermarkChar = "平",
                    masteryCounts = hiraCounts,
                    onLearnClick = { onNavigateToLearn("HIRAGANA") },
                    onTestClick = { onNavigateToTest("HIRAGANA") },
                    onInfoClick = { selectedBentoModuleTitle = "Hiragana"; selectedBentoCounts = hiraCounts; showMasteryInfoDialog = true }
                )
            }

            // 2. Katakana
            item {
                BentoMenuCard(
                    modifier = Modifier.entrance(EntranceAnimation.BOUNCE_IN_UP, delayMillis = 60),
                    titleJa = "ア",
                    titleId = "Katakana",
                    subtitle = "カタカナ • Karakter Kata Asing",
                    watermarkChar = "片",
                    masteryCounts = kataCounts,
                    onLearnClick = { onNavigateToLearn("KATAKANA") },
                    onTestClick = { onNavigateToTest("KATAKANA") },
                    onInfoClick = { selectedBentoModuleTitle = "Katakana"; selectedBentoCounts = kataCounts; showMasteryInfoDialog = true }
                )
            }

            // 3. Kanji Dojo
            item {
                BentoMenuCard(
                    modifier = Modifier.entrance(EntranceAnimation.BOUNCE_IN_UP, delayMillis = 120),
                    titleJa = "漢",
                    titleId = "Kanji Dojo",
                    subtitle = "常用漢字 • JLPT N5 - N1",
                    watermarkChar = "漢",
                    masteryCounts = kanjiCounts,
                    onLearnClick = { onNavigateToLearn("KANJI") },
                    onTestClick = { onNavigateToTest("KANJI") },
                    onInfoClick = { selectedBentoModuleTitle = "Kanji Dojo"; selectedBentoCounts = kanjiCounts; showMasteryInfoDialog = true }
                )
            }

            // 4. Vocabulary
            item {
                BentoMenuCard(
                    modifier = Modifier.entrance(EntranceAnimation.BOUNCE_IN_UP, delayMillis = 180),
                    titleJa = "語",
                    titleId = "Vocabulary",
                    subtitle = "語彙 • Kosakata JLPT N5 - N1",
                    watermarkChar = "語",
                    masteryCounts = vocabCounts,
                    onLearnClick = { onNavigateToLearn("VOCAB") },
                    onTestClick = { onNavigateToTest("VOCAB") },
                    onInfoClick = { selectedBentoModuleTitle = "Vocabulary"; selectedBentoCounts = vocabCounts; showMasteryInfoDialog = true }
                )
            }

            // 5. Numbers & Counters
            item {
                BentoMenuCard(
                    modifier = Modifier.entrance(EntranceAnimation.BOUNCE_IN_UP, delayMillis = 240),
                    titleJa = "数",
                    titleId = "Numbers",
                    subtitle = "数字 • Angka, Tanggal & Counter Satuan",
                    watermarkChar = "数",
                    masteryCounts = numberCounts,
                    onLearnClick = { onNavigateToLearn("NUMBERS") },
                    onTestClick = { onNavigateToTest("NUMBERS") },
                    onInfoClick = { selectedBentoModuleTitle = "Numbers"; selectedBentoCounts = numberCounts; showMasteryInfoDialog = true }
                )
            }

            // 6. Particles
            item {
                BentoMenuCard(
                    modifier = Modifier.entrance(EntranceAnimation.BOUNCE_IN_UP, delayMillis = 300),
                    titleJa = "助",
                    titleId = "Particles",
                    subtitle = "助詞 • Partikel & Soal Isian Rumpang",
                    watermarkChar = "助",
                    masteryCounts = particleCounts,
                    onLearnClick = { onNavigateToLearn("PARTICLES") },
                    onTestClick = { onNavigateToTest("PARTICLES") },
                    onInfoClick = { selectedBentoModuleTitle = "Particles"; selectedBentoCounts = particleCounts; showMasteryInfoDialog = true }
                )
            }

            // 7. Grammar
            item {
                BentoMenuCard(
                    modifier = Modifier.entrance(EntranceAnimation.BOUNCE_IN_UP, delayMillis = 360),
                    titleJa = "文",
                    titleId = "Grammar",
                    subtitle = "文法 • Panduan Tata Bahasa",
                    watermarkChar = "文",
                    masteryCounts = grammarCounts,
                    onLearnClick = { onNavigateToLearn("GRAMMAR") },
                    onTestClick = { onNavigateToTest("GRAMMAR") },
                    onInfoClick = { selectedBentoModuleTitle = "Grammar"; selectedBentoCounts = grammarCounts; showMasteryInfoDialog = true }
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

    if (showMasteryInfoDialog) {
        MasteryInfoGuideDialog(
            counts = selectedBentoCounts ?: aggregateCounts,
            moduleTitle = selectedBentoModuleTitle,
            onDismiss = { showMasteryInfoDialog = false }
        )
    }
}
