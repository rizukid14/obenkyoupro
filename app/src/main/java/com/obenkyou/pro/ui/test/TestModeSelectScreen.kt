package com.obenkyou.pro.ui.test

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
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
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Info
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRow
import androidx.compose.material3.TabRowDefaults
import androidx.compose.material3.TabRowDefaults.tabIndicatorOffset
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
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
import com.obenkyou.pro.ObenkyouApp
import com.obenkyou.pro.R
import com.obenkyou.pro.data.AppDatabase
import com.obenkyou.pro.data.ModuleFilterStore
import com.obenkyou.pro.domain.engine.MasteryColorMapper
import com.obenkyou.pro.ui.components.MasteryBar
import com.obenkyou.pro.ui.components.MasteryCountsRow
import com.obenkyou.pro.ui.theme.LocalObenkyouPalette

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TestModeSelectScreen(
    category: String, // "KANJI", "VOCAB", "PARTICLES"
    database: AppDatabase,
    onNavigateToTest: (String) -> Unit,
    onBack: () -> Unit
) {
    val context = LocalContext.current
    val palette = LocalObenkyouPalette.current
    val soundManager = remember { ObenkyouApp.instance.soundEffectManager }

    // State pemilihan level (persisten)
    var levelType by remember { mutableStateOf(ModuleFilterStore.getTestKanjiLevelType(context)) } // "JLPT" or "GRADE"
    var selectedLevelValue by remember { mutableIntStateOf(ModuleFilterStore.getTestKanjiLevelValue(context)) }

    // Ambil data kanji & user stats
    val allKanji by database.kanjiDao().getAllKanji().collectAsState(initial = emptyList())
    val kanjiStats by database.userStatDao().getStatsByCategory("KANJI").collectAsState(initial = emptyList())
    val kanjiStatsMap = remember(kanjiStats) { kanjiStats.associateBy({ it.itemId }, { it.statisticalWeight }) }

    // Ambil data vocab & user stats
    val allVocab by database.vocabDao().getAllVocab().collectAsState(initial = emptyList())
    val vocabStats by database.userStatDao().getStatsByCategory("VOCAB").collectAsState(initial = emptyList())
    val vocabStatsMap = remember(vocabStats) { vocabStats.associateBy({ it.itemId }, { it.statisticalWeight }) }

    // Hitung distribusi penguasaan untuk level aktif
    val activeKanjiList = remember(allKanji, levelType, selectedLevelValue) {
        if (selectedLevelValue == 0) allKanji
        else when (levelType) {
            "JLPT" -> allKanji.filter { it.jlptLevel == selectedLevelValue }
            else -> allKanji.filter { it.grade == selectedLevelValue }
        }
    }
    val kanjiLevelCounts = remember(activeKanjiList, kanjiStatsMap) {
        MasteryColorMapper.calculateItemDistribution(
            itemKeys = activeKanjiList.map { AppDatabase.statKey("KANJI", it.kanji) },
            statsMap = kanjiStatsMap
        )
    }

    // Untuk Vocab
    val activeVocabList = remember(allVocab, selectedLevelValue) {
        if (selectedLevelValue == 0) allVocab
        else allVocab.filter { it.jlptLevel == selectedLevelValue }
    }
    val vocabLevelCounts = remember(activeVocabList, vocabStatsMap) {
        MasteryColorMapper.calculateItemDistribution(
            itemKeys = activeVocabList.map { AppDatabase.statKey("VOCAB", it.word) },
            statsMap = vocabStatsMap
        )
    }

    val activeCounts = if (category == "KANJI") kanjiLevelCounts else vocabLevelCounts
    val activeTotal = if (category == "KANJI") activeKanjiList.size else activeVocabList.size

    val levelName = when {
        selectedLevelValue == 0 -> "Semua Level"
        category == "KANJI" && levelType == "GRADE" -> if (selectedLevelValue == 8) "Grade Jouyou" else "Grade $selectedLevelValue"
        else -> "JLPT N$selectedLevelValue"
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Image(
                            painter = painterResource(id = R.drawable.app_icon),
                            contentDescription = null,
                            modifier = Modifier
                                .size(30.dp)
                                .clip(RoundedCornerShape(6.dp))
                        )
                        Spacer(modifier = Modifier.width(10.dp))
                        Text(
                            text = if (category == "KANJI") "Pilih Level & Mode Kuis Kanji" else "Pilih Mode Kuis",
                            fontWeight = FontWeight.Bold,
                            fontSize = 17.sp,
                            color = palette.textPrimary
                        )
                    }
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
                colors = TopAppBarDefaults.topAppBarColors(containerColor = palette.background)
            )
        },
        containerColor = palette.background
    ) { paddingValues ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .verticalScroll(rememberScrollState())
                .padding(bottom = 24.dp)
        ) {
            if (category == "KANJI" || category == "VOCAB") {
                // Section: Target Level Kuis & Statistik Penguasaan
                Column(modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp)) {
                    Text(
                        text = "Target Level & Statistik Penguasaan",
                        fontSize = 15.sp,
                        fontWeight = FontWeight.Bold,
                        color = palette.textPrimary
                    )
                    Text(
                        text = "Pilih level untuk memfokuskan soal tes dan amati bobot statistiknya:",
                        fontSize = 12.sp,
                        color = palette.textSecondary
                    )
                }

                if (category == "KANJI") {
                    // Tab JLPT vs Grade Sekolah
                    val tabs = listOf("JLPT Level (N5 - N1)", "Grade Sekolah (1 - 6)")
                    val selectedTabIndex = if (levelType == "JLPT") 0 else 1
                    TabRow(
                        selectedTabIndex = selectedTabIndex,
                        containerColor = palette.surfaceVariant,
                        contentColor = palette.primary,
                        indicator = { tabPositions ->
                            TabRowDefaults.SecondaryIndicator(
                                Modifier.tabIndicatorOffset(tabPositions[selectedTabIndex]),
                                color = palette.primary,
                                height = 3.dp
                            )
                        },
                        modifier = Modifier
                            .padding(horizontal = 16.dp, vertical = 6.dp)
                            .clip(RoundedCornerShape(12.dp))
                    ) {
                        tabs.forEachIndexed { index, title ->
                            Tab(
                                selected = selectedTabIndex == index,
                                onClick = {
                                    val newType = if (index == 0) "JLPT" else "GRADE"
                                    levelType = newType
                                    selectedLevelValue = 0 // Reset ke Semua saat ganti tab
                                    ModuleFilterStore.setTestKanjiLevelType(context, newType)
                                    ModuleFilterStore.setTestKanjiLevelValue(context, 0)
                                    soundManager.playCardTap()
                                },
                                text = {
                                    Text(
                                        text = title,
                                        fontWeight = if (selectedTabIndex == index) FontWeight.Bold else FontWeight.Medium,
                                        fontSize = 12.sp
                                    )
                                }
                            )
                        }
                    }

                    // Chips Pilihan Level Kanji
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState())
                            .padding(horizontal = 16.dp, vertical = 6.dp),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        val levelOptions = if (levelType == "JLPT") {
                            listOf(0 to "Semua", 5 to "N5", 4 to "N4", 3 to "N3", 2 to "N2", 1 to "N1")
                        } else {
                            listOf(0 to "Semua", 1 to "Grade 1", 2 to "Grade 2", 3 to "Grade 3", 4 to "Grade 4", 5 to "Grade 5", 6 to "Grade 6", 8 to "Jouyou")
                        }

                        levelOptions.forEach { (valInt, label) ->
                            val isSelected = selectedLevelValue == valInt
                            FilterChip(
                                selected = isSelected,
                                onClick = {
                                    selectedLevelValue = valInt
                                    ModuleFilterStore.setTestKanjiLevelValue(context, valInt)
                                    soundManager.playCardTap()
                                },
                                label = {
                                    Text(
                                        text = label,
                                        fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal,
                                        fontSize = 12.sp
                                    )
                                },
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = palette.primary,
                                    selectedLabelColor = palette.onPrimary,
                                    containerColor = palette.surface,
                                    labelColor = palette.textSecondary
                                ),
                                border = BorderStroke(1.dp, if (isSelected) palette.primary else palette.outline)
                            )
                        }
                    }
                } else {
                    // Chips Pilihan Level Vocab (JLPT N5 - N1)
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState())
                            .padding(horizontal = 16.dp, vertical = 6.dp),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        val vocabLevels = listOf(0 to "Semua", 5 to "JLPT N5", 4 to "JLPT N4", 3 to "JLPT N3", 2 to "JLPT N2", 1 to "JLPT N1")
                        vocabLevels.forEach { (valInt, label) ->
                            val isSelected = selectedLevelValue == valInt
                            FilterChip(
                                selected = isSelected,
                                onClick = {
                                    selectedLevelValue = valInt
                                    ModuleFilterStore.setTestKanjiLevelValue(context, valInt)
                                    soundManager.playCardTap()
                                },
                                label = {
                                    Text(
                                        text = label,
                                        fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal,
                                        fontSize = 12.sp
                                    )
                                },
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = palette.primary,
                                    selectedLabelColor = palette.onPrimary,
                                    containerColor = palette.surface,
                                    labelColor = palette.textSecondary
                                ),
                                border = BorderStroke(1.dp, if (isSelected) palette.primary else palette.outline)
                            )
                        }
                    }
                }

                // Kartu Rincian Statistical Weight & Pembagian Warna
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 6.dp),
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = palette.surface),
                    border = BorderStroke(1.dp, palette.outline)
                ) {
                    Column(modifier = Modifier.padding(14.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Box(
                                    modifier = Modifier
                                        .size(10.dp)
                                        .clip(CircleShape)
                                        .background(palette.primary)
                                )
                                Spacer(modifier = Modifier.width(8.dp))
                                val unitLabel = if (category == "VOCAB") "Kata" else "Karakter"
                                Text(
                                    text = "$levelName • $activeTotal $unitLabel",
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 14.sp,
                                    color = palette.textPrimary
                                )
                            }

                            val masteryPercent = activeCounts.progressPercentage
                            Text(
                                text = if (activeCounts.unseenCount == activeTotal) {
                                     "Belum pernah diuji"
                                } else {
                                     "Penguasaan $masteryPercent%"
                                },
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Bold,
                                color = when {
                                     activeCounts.unseenCount == activeTotal -> palette.textSecondary
                                     masteryPercent >= 50 -> palette.masteryMastered
                                     else -> palette.primary
                                }
                            )
                        }

                        Spacer(modifier = Modifier.height(10.dp))

                        // Visual Multi-segment MasteryBar
                        MasteryBar(counts = activeCounts, height = 18)

                        Spacer(modifier = Modifier.height(12.dp))

                        // 5-Color Division Breakdown (Hijau, Kuning, Oranye, Merah, Abu)
                        MasteryCountsRow(counts = activeCounts, compact = true)

                        Spacer(modifier = Modifier.height(10.dp))

                        // Keterangan Edukasi Aturan Statistical Weight
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(8.dp))
                                .background(palette.surfaceVariant)
                                .padding(8.dp),
                            verticalAlignment = Alignment.Top
                        ) {
                            Icon(
                                imageVector = Icons.Default.Info,
                                contentDescription = null,
                                tint = palette.primary,
                                modifier = Modifier.size(16.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = "Penguasaan hanya meningkat lewat tes berulang. Setiap jawaban benar menurunkan bobot statistik hingga mencapai warna hijau (Dikuasai). Abu-abu berarti belum pernah diuji.",
                                fontSize = 10.sp,
                                lineHeight = 14.sp,
                                color = palette.textSecondary
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(12.dp))
            }

            // Header Bagian Mode Kuis
            Text(
                text = "Pilih Jenis Latihan / Mode Kuis:",
                fontSize = 14.sp,
                fontWeight = FontWeight.Bold,
                color = palette.textPrimary,
                modifier = Modifier.padding(horizontal = 16.dp, vertical = 4.dp)
            )

            // Daftar Mode Kuis
            if (category == "KANJI") {
                TestModeItem(
                    diagramLeft = "Transl\nOn\nKun",
                    diagramRight = "学",
                    title = "Find Kanji (Tebak Karakter)",
                    subtitle = "Tebak kanji yang tepat dari arti & bacaan • Target: $levelName",
                    onClick = {
                        soundManager.playCardTap()
                        onNavigateToTest("FIND_KANJI")
                    }
                )

                TestModeItem(
                    diagramLeft = "学",
                    diagramRight = "Transl\nOn\nKun",
                    title = "Recognise Kanji (Arti & Bacaan)",
                    subtitle = "Tebak arti & cara baca dari kanji yang muncul • Target: $levelName",
                    onClick = {
                        soundManager.playCardTap()
                        onNavigateToTest("RECOGNISE_KANJI")
                    }
                )
            } else if (category == "VOCAB") {
                TestModeItem(
                    diagramLeft = "語",
                    diagramRight = "Arti",
                    title = "Find Word Multiple Choice",
                    subtitle = "Pilih arti kosakata dari 4 pilihan • Target: $levelName",
                    onClick = {
                        soundManager.playCardTap()
                        onNavigateToTest("VOCAB_FIND")
                    }
                )
                TestModeItem(
                    diagramLeft = "Kosakata",
                    diagramRight = "Flashcard",
                    title = "Recognise Word Flashcard",
                    subtitle = "Uji hafalan kosakata dengan kartu cerdas • Target: $levelName",
                    onClick = {
                        soundManager.playCardTap()
                        onNavigateToTest("VOCAB_RECOGNISE")
                    }
                )
            } else {
                TestModeItem(
                    diagramLeft = "Kalimat",
                    diagramRight = "は/が/を",
                    title = "Particles Fill-in-the-Blank Test",
                    subtitle = "Lengkapi partikel yang tepat dalam kalimat rumpang",
                    onClick = {
                        soundManager.playCardTap()
                        onNavigateToTest("PARTICLE_QUIZ")
                    }
                )
            }
        }
    }
}

@Composable
fun TestModeItem(
    diagramLeft: String,
    diagramRight: String,
    title: String,
    subtitle: String,
    onClick: () -> Unit
) {
    val palette = LocalObenkyouPalette.current

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 6.dp)
            .clickable { onClick() },
        shape = RoundedCornerShape(14.dp),
        colors = CardDefaults.cardColors(containerColor = palette.surface),
        border = BorderStroke(1.dp, palette.outline)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.widthIn(min = 88.dp)
            ) {
                Text(
                    text = diagramLeft,
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold,
                    color = palette.textPrimary,
                    lineHeight = 13.sp
                )
                Spacer(modifier = Modifier.width(4.dp))
                Text(text = "→", fontSize = 14.sp, color = palette.primary, fontWeight = FontWeight.Bold)
                Spacer(modifier = Modifier.width(4.dp))
                Text(
                    text = diagramRight,
                    fontSize = 20.sp,
                    fontWeight = FontWeight.Bold,
                    color = palette.primary
                )
            }

            Spacer(modifier = Modifier.width(8.dp))

            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = title,
                    fontWeight = FontWeight.Bold,
                    fontSize = 15.sp,
                    color = palette.textPrimary
                )
                Text(
                    text = subtitle,
                    fontSize = 11.sp,
                    color = palette.textSecondary
                )
            }

            Icon(
                imageVector = Icons.AutoMirrored.Filled.KeyboardArrowRight,
                contentDescription = null,
                tint = palette.textSecondary,
                modifier = Modifier.size(24.dp)
            )
        }
    }
}
