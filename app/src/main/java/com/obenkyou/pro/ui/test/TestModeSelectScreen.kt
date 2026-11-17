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
import androidx.compose.material.icons.filled.Info
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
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
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.obenkyou.pro.ObenkyouApp
import com.obenkyou.pro.R
import com.obenkyou.pro.data.AppDatabase
import com.obenkyou.pro.data.ModuleFilterStore
import com.obenkyou.pro.data.SessionState
import com.obenkyou.pro.data.SessionStore
import com.obenkyou.pro.domain.engine.MasteryColorMapper
import androidx.compose.foundation.interaction.MutableInteractionSource
import com.obenkyou.pro.ui.animations.EntranceAnimation
import com.obenkyou.pro.ui.animations.entrance
import com.obenkyou.pro.ui.components.MasteryBar
import com.obenkyou.pro.ui.components.MasteryCountsRow
import com.obenkyou.pro.ui.components.bounce
import com.obenkyou.pro.ui.components.bounceClick
import com.obenkyou.pro.ui.theme.LocalObenkyouPalette

private val GRAMMAR_CATEGORIES_TEST = listOf(
    "ALL" to "Semua Kelompok (Acak)",
    "Lagi Pengen & Mau Minta Tolong" to "Lagi Pengen & Minta Tolong",
    "Bisa Apa Aja Nih? (Kemampuan)" to "Bisa Apa Aja Nih? (Kemampuan)",
    "Boleh Nggak Ya? (Izin & Larangan)" to "Boleh Nggak Ya? (Izin & Larangan)",
    "Mau Nggak Mau Harus Dikerjain" to "Mau Nggak Mau Harus Dikerjain",
    "Udah Ada Rencana Apa?" to "Udah Ada Rencana Apa?",
    "Gara-gara Apa & Kenapa Sih?" to "Gara-gara Apa & Kenapa Sih?",
    "Kalau Seandainya..." to "Kalau Seandainya...",
    "Pernah Gak Sih? & Banding-Bandingan" to "Pernah Gak Sih? & Banding-Bandingan",
    "Saling Bantu & Budi Baik" to "Saling Bantu & Budi Baik",
    "Kelihatannya vs Katanya Sih" to "Kelihatannya vs Katanya Sih",
    "Waduh Kelepasan!" to "Waduh Kelepasan!",
    "Waktu, Sambil & Saat Ini" to "Waktu, Sambil & Saat Ini"
)

data class PendingResumeInfo(
    val modeCode: String,
    val sessionCategory: String,
    val sessionMode: String,
    val moduleLabel: String,
    val state: SessionState
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TestModeSelectScreen(
    category: String, // "KANJI", "VOCAB", "PARTICLES", "GRAMMAR"
    database: AppDatabase,
    onNavigateToTest: (String) -> Unit,
    onResumeTest: (String) -> Unit = onNavigateToTest,
    onBack: () -> Unit
) {
    val context = LocalContext.current
    val palette = LocalObenkyouPalette.current
    val soundManager = remember { ObenkyouApp.instance.soundEffectManager }

    var pendingResumeInfo by remember { mutableStateOf<PendingResumeInfo?>(null) }

    fun handleModeClick(modeCode: String) {
        soundManager.playCardTap()
        val resumeTarget = when (modeCode) {
            "FIND_KANJI" -> Triple("KANJI", "FIND", "Find Kanji — Tebak Karakter")
            "RECOGNISE_KANJI" -> Triple("KANJI", "RECOGNISE", "Recognise Kanji — Arti & Bacaan")
            "VOCAB_RECOGNISE" -> Triple("VOCAB", "VOCAB_RECOGNISE", "Kosakata — Kenali Arti")
            "VOCAB_FIND" -> Triple("VOCAB", "VOCAB_FIND", "Kosakata — Tebak Kata")
            else -> null
        }

        if (resumeTarget != null) {
            val (sessCat, sessMode, label) = resumeTarget
            val saved = SessionStore.load(context, sessCat, sessMode)
            if (saved != null && !saved.finished && saved.index > 0) {
                pendingResumeInfo = PendingResumeInfo(
                    modeCode = modeCode,
                    sessionCategory = sessCat,
                    sessionMode = sessMode,
                    moduleLabel = label,
                    state = saved
                )
                return
            }
        }
        onNavigateToTest(modeCode)
    }

    // State pemilihan level (persisten)
    var levelType by remember { mutableStateOf(ModuleFilterStore.getTestKanjiLevelType(context)) } // "JLPT" or "GRADE"
    var selectedLevelValue by remember {
        mutableIntStateOf(
            if (category == "VOCAB") ModuleFilterStore.getVocabJlpt(context)
            else ModuleFilterStore.getTestKanjiLevelValue(context)
        )
    }
    var selectedGrammarCategory by remember { mutableStateOf("ALL") }

    // Ambil data kanji & user stats
    val allKanji by database.kanjiDao().getAllKanji().collectAsState(initial = emptyList())
    val kanjiStats by database.userStatDao().getStatsByCategory("KANJI").collectAsState(initial = emptyList())
    val kanjiStatsMap = remember(kanjiStats) { kanjiStats.associateBy({ it.itemId }, { it.statisticalWeight }) }

    // Ambil data vocab & user stats
    val allVocab by database.vocabDao().getAllVocab().collectAsState(initial = emptyList())
    val vocabStats by database.userStatDao().getStatsByCategory("VOCAB").collectAsState(initial = emptyList())
    val vocabStatsMap = remember(vocabStats) { vocabStats.associateBy({ it.itemId }, { it.statisticalWeight }) }

    // Ambil data grammar & user stats
    val allGrammar by database.grammarDao().getAllGrammar().collectAsState(initial = emptyList())
    val grammarStats by database.userStatDao().getStatsByCategory("GRAMMAR").collectAsState(initial = emptyList())
    val grammarStatsMap = remember(grammarStats) { grammarStats.associateBy({ it.itemId }, { it.statisticalWeight }) }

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

    // Untuk Grammar
    val activeGrammarList = remember(allGrammar, selectedLevelValue, selectedGrammarCategory) {
        allGrammar.filter { item ->
            val matchLevel = selectedLevelValue == 0 || item.jlptLevel == selectedLevelValue
            val matchCategory = selectedLevelValue in listOf(10, 20) || selectedGrammarCategory == "ALL" || item.category == selectedGrammarCategory
            matchLevel && matchCategory
        }
    }
    val grammarLevelCounts = remember(activeGrammarList, grammarStatsMap) {
        MasteryColorMapper.calculateItemDistribution(
            itemKeys = activeGrammarList.map { AppDatabase.statKey("GRAMMAR", it.id) },
            statsMap = grammarStatsMap
        )
    }

    val activeCounts = when (category) {
        "KANJI" -> kanjiLevelCounts
        "VOCAB" -> vocabLevelCounts
        "GRAMMAR" -> grammarLevelCounts
        else -> kanjiLevelCounts
    }
    val activeTotal = when (category) {
        "KANJI" -> activeKanjiList.size
        "VOCAB" -> activeVocabList.size
        "GRAMMAR" -> activeGrammarList.size
        else -> 0
    }

    val levelName = when {
        selectedLevelValue == 0 -> "Semua Level"
        selectedLevelValue == 10 -> "Daily Convo"
        selectedLevelValue == 20 -> "Business Convo"
        category == "KANJI" && levelType == "GRADE" -> if (selectedLevelValue == 8) "Grade Jouyou" else "Grade $selectedLevelValue"
        else -> "JLPT N$selectedLevelValue"
    }

    val titleBarText = when (category) {
        "KANJI" -> "Pilih Level & Mode Kuis Kanji"
        "VOCAB" -> "Pilih Level & Mode Kuis Kosakata"
        "GRAMMAR" -> "Pilih Level & Mode Kuis Tata Bahasa"
        else -> "Pilih Mode Kuis"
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
                            text = titleBarText,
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
            if (category == "KANJI" || category == "VOCAB" || category == "GRAMMAR") {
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
                                    selectedLevelValue = 0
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
                            .entrance(EntranceAnimation.FADE_IN_DOWN, durationMillis = 300, delayMillis = 50)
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
                            val chipInteraction = remember { MutableInteractionSource() }
                            FilterChip(
                                selected = isSelected,
                                interactionSource = chipInteraction,
                                onClick = {
                                    selectedLevelValue = valInt
                                    ModuleFilterStore.setTestKanjiLevelValue(context, valInt)
                                    soundManager.playCardTap()
                                },
                                modifier = Modifier.bounce(interactionSource = chipInteraction, scaleDown = 0.94f),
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
                } else if (category == "VOCAB") {
                    // Chips Pilihan Level Vocab (JLPT N5 - N1)
                    Row(
                        modifier = Modifier
                            .entrance(EntranceAnimation.FADE_IN_DOWN, durationMillis = 300, delayMillis = 50)
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState())
                            .padding(horizontal = 16.dp, vertical = 6.dp),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        val vocabLevels = listOf(0 to "Semua", 5 to "JLPT N5", 4 to "JLPT N4", 3 to "JLPT N3", 2 to "JLPT N2", 1 to "JLPT N1")
                        vocabLevels.forEach { (valInt, label) ->
                            val isSelected = selectedLevelValue == valInt
                            val chipInteraction = remember { MutableInteractionSource() }
                            FilterChip(
                                selected = isSelected,
                                interactionSource = chipInteraction,
                                onClick = {
                                    selectedLevelValue = valInt
                                    ModuleFilterStore.setVocabJlpt(context, valInt)
                                    soundManager.playCardTap()
                                },
                                modifier = Modifier.bounce(interactionSource = chipInteraction, scaleDown = 0.94f),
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
                } else if (category == "GRAMMAR") {
                    // Segmented Button Pilihan Level Grammar (Semua, N5, N4, N3, DLY, BIZ) - Muat 1 layar tanpa scroll & proporsional
                    Row(
                        modifier = Modifier
                            .entrance(EntranceAnimation.FADE_IN_DOWN, durationMillis = 300, delayMillis = 50)
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp, vertical = 6.dp),
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        val grammarLevels = listOf(0 to "Semua", 5 to "N5", 4 to "N4", 3 to "N3", 10 to "DLY", 20 to "BIZ")
                        grammarLevels.forEach { (valInt, label) ->
                            val isSelected = selectedLevelValue == valInt
                            val chipInteraction = remember { MutableInteractionSource() }
                            Surface(
                                modifier = Modifier
                                    .weight(1f)
                                    .height(38.dp)
                                    .bounce(interactionSource = chipInteraction, scaleDown = 0.93f)
                                    .clickable(
                                        interactionSource = chipInteraction,
                                        indication = null
                                    ) {
                                        selectedLevelValue = valInt
                                        soundManager.playCardTap()
                                    },
                                shape = RoundedCornerShape(10.dp),
                                color = if (isSelected) palette.primary else palette.surface,
                                border = BorderStroke(
                                    1.dp,
                                    if (isSelected) palette.primary else palette.outline.copy(alpha = 0.6f)
                                ),
                                shadowElevation = if (isSelected) 2.dp else 0.dp
                            ) {
                                Box(
                                    contentAlignment = Alignment.Center,
                                    modifier = Modifier
                                        .fillMaxSize()
                                        .padding(horizontal = 2.dp)
                                ) {
                                    Text(
                                        text = label,
                                        fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                                        fontSize = 11.5.sp,
                                        color = if (isSelected) palette.onPrimary else palette.textPrimary,
                                        maxLines = 1,
                                        softWrap = false,
                                        textAlign = TextAlign.Center
                                    )
                                }
                            }
                        }
                    }

                    // Chips Pilihan Cakupan Kelompok (Per Group / Acak) - Hanya tampil untuk JLPT N5-N3 & Semua
                    if (selectedLevelValue in listOf(0, 5, 4, 3)) {
                        Column(modifier = Modifier.padding(horizontal = 16.dp, vertical = 4.dp)) {
                            Text(
                                text = "Cakupan Soal (Acak vs Per Kelompok Tematik):",
                                fontSize = 12.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = palette.textSecondary
                            )
                            Spacer(modifier = Modifier.height(4.dp))
                            Row(
                                modifier = Modifier
                                    .entrance(EntranceAnimation.FADE_IN_DOWN, durationMillis = 300, delayMillis = 80)
                                    .fillMaxWidth()
                                    .horizontalScroll(rememberScrollState()),
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                GRAMMAR_CATEGORIES_TEST.forEach { (catKey, catLabel) ->
                                    val isSelected = selectedGrammarCategory == catKey
                                    val chipInteraction = remember { MutableInteractionSource() }
                                    FilterChip(
                                        selected = isSelected,
                                        interactionSource = chipInteraction,
                                        onClick = {
                                            selectedGrammarCategory = catKey
                                            soundManager.playCardTap()
                                        },
                                        modifier = Modifier.bounce(interactionSource = chipInteraction, scaleDown = 0.94f),
                                        label = {
                                            Text(
                                                text = catLabel,
                                                fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal,
                                                fontSize = 11.sp
                                            )
                                        },
                                        colors = FilterChipDefaults.filterChipColors(
                                            selectedContainerColor = palette.accent,
                                            selectedLabelColor = palette.onPrimary,
                                            containerColor = palette.surfaceVariant.copy(alpha = 0.6f),
                                            labelColor = palette.textPrimary
                                        ),
                                        border = BorderStroke(1.dp, if (isSelected) palette.accent else palette.outline.copy(alpha = 0.5f))
                                    )
                                }
                            }
                        }
                    }
                }

                // Kartu Rincian Statistical Weight & Pembagian Warna
                Card(
                    modifier = Modifier
                        .entrance(EntranceAnimation.BOUNCE_IN_UP, durationMillis = 350, delayMillis = 30)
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
                                val unitLabel = when (category) {
                                    "VOCAB" -> "Kata"
                                    "GRAMMAR" -> "Pola Tata Bahasa"
                                    else -> "Karakter"
                                }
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
                    modifier = Modifier.entrance(EntranceAnimation.BOUNCE_IN_UP, durationMillis = 350, delayMillis = 80),
                    onClick = {
                        handleModeClick("FIND_KANJI")
                    }
                )

                TestModeItem(
                    diagramLeft = "学",
                    diagramRight = "Transl\nOn\nKun",
                    title = "Recognise Kanji (Arti & Bacaan)",
                    subtitle = "Tebak arti & cara baca dari kanji yang muncul • Target: $levelName",
                    modifier = Modifier.entrance(EntranceAnimation.BOUNCE_IN_UP, durationMillis = 350, delayMillis = 140),
                    onClick = {
                        handleModeClick("RECOGNISE_KANJI")
                    }
                )
            } else if (category == "VOCAB") {
                TestModeItem(
                    diagramLeft = "語",
                    diagramRight = "Arti",
                    title = "Kenali Arti (Recognise Word)",
                    subtitle = "Tebak arti kosakata dari karakter Jepang yang muncul • Target: $levelName",
                    modifier = Modifier.entrance(EntranceAnimation.BOUNCE_IN_UP, durationMillis = 350, delayMillis = 80),
                    onClick = {
                        handleModeClick("VOCAB_RECOGNISE")
                    }
                )
                TestModeItem(
                    diagramLeft = "Kosakata",
                    diagramRight = "語",
                    title = "Tebak Kata (Find Word)",
                    subtitle = "Pilih karakter Jepang yang tepat dari arti kosakata • Target: $levelName",
                    modifier = Modifier.entrance(EntranceAnimation.BOUNCE_IN_UP, durationMillis = 350, delayMillis = 140),
                    onClick = {
                        handleModeClick("VOCAB_FIND")
                    }
                )
            } else if (category == "GRAMMAR") {
                val catScopeName = if (selectedGrammarCategory == "ALL") "Acak Semua Kelompok" else selectedGrammarCategory

                if (selectedLevelValue in listOf(10, 20)) {
                    TestModeItem(
                        diagramLeft = "Lego 3D\nSintaksis",
                        diagramRight = "Rakit\nKalimat",
                        title = "Susun Kalimat (組み立て - Kumi-tate)",
                        subtitle = "Rakit percakapan otentik dari balok Lego 3D • Target: $levelName",
                        modifier = Modifier.entrance(EntranceAnimation.BOUNCE_IN_UP, durationMillis = 350, delayMillis = 80),
                        onClick = {
                            soundManager.playCardTap()
                            onNavigateToTest("GRAMMAR_KUMITATE:$selectedLevelValue:$selectedGrammarCategory")
                        }
                    )
                } else {
                    TestModeItem(
                        diagramLeft = "Kalimat\nObrolan",
                        diagramRight = "Konjugasi\nPola",
                        title = "Kuis Tata Bahasa Cerdas (Data Kurasi)",
                        subtitle = "Lengkapi kalimat percakapan rumpang • Target: $levelName ($catScopeName)",
                        modifier = Modifier.entrance(EntranceAnimation.BOUNCE_IN_UP, durationMillis = 350, delayMillis = 80),
                        onClick = {
                            soundManager.playCardTap()
                            onNavigateToTest("GRAMMAR_QUIZ:$selectedLevelValue:$selectedGrammarCategory")
                        }
                    )

                    TestModeItem(
                        diagramLeft = "Lego 3D\nSintaksis",
                        diagramRight = "Rakit\nKalimat",
                        title = "Susun Kalimat (組み立て - Kumi-tate)",
                        subtitle = "Rakit kalimat utuh dari potongan Lego 3D • Latih produksi aktif ($levelName)",
                        modifier = Modifier.entrance(EntranceAnimation.BOUNCE_IN_UP, durationMillis = 350, delayMillis = 110),
                        onClick = {
                            soundManager.playCardTap()
                            onNavigateToTest("GRAMMAR_KUMITATE:$selectedLevelValue:$selectedGrammarCategory")
                        }
                    )

                    TestModeItem(
                        diagramLeft = "Kyoben\nGemini",
                        diagramRight = "Live AI\nQuiz",
                        title = "Tantangan Kyoben Generative AI (Live AI)",
                        subtitle = "Gemini AI meracik soal interaktif obrolan baru secara live • Topik: $catScopeName",
                        modifier = Modifier.entrance(EntranceAnimation.BOUNCE_IN_UP, durationMillis = 350, delayMillis = 140),
                        onClick = {
                            soundManager.playCardTap()
                            onNavigateToTest("GRAMMAR_AI:$selectedLevelValue:$selectedGrammarCategory")
                        }
                    )
                }
            } else {
                TestModeItem(
                    diagramLeft = "Kalimat",
                    diagramRight = "は/が/を",
                    title = "Particles Fill-in-the-Blank Test",
                    subtitle = "Lengkapi partikel yang tepat dalam kalimat rumpang",
                    modifier = Modifier.entrance(EntranceAnimation.BOUNCE_IN_UP, durationMillis = 350, delayMillis = 80),
                    onClick = {
                        soundManager.playCardTap()
                        onNavigateToTest("PARTICLE_QUIZ")
                    }
                )
            }
        }
    }

    pendingResumeInfo?.let { pending ->
        ResumeTestSessionDialog(
            moduleLabel = pending.moduleLabel,
            answeredCount = pending.state.index,
            total = pending.state.total,
            score = pending.state.score,
            errors = pending.state.errors,
            onContinue = {
                val mode = pending.modeCode
                pendingResumeInfo = null
                onResumeTest(mode)
            },
            onStartOver = {
                SessionStore.clear(context, pending.sessionCategory, pending.sessionMode)
                PreTestSessionStore.clear()
                val mode = pending.modeCode
                pendingResumeInfo = null
                onNavigateToTest(mode)
            }
        )
    }
}

@Composable
fun TestModeItem(
    diagramLeft: String,
    diagramRight: String,
    title: String,
    subtitle: String,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    val palette = LocalObenkyouPalette.current

    Card(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 6.dp)
            .bounceClick { onClick() },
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
                    color = palette.primary,
                    lineHeight = 15.sp
                )
                Spacer(modifier = Modifier.width(6.dp))
                Icon(
                    imageVector = Icons.AutoMirrored.Filled.KeyboardArrowRight,
                    contentDescription = null,
                    tint = palette.textSecondary,
                    modifier = Modifier.size(16.dp)
                )
                Spacer(modifier = Modifier.width(6.dp))
                Text(
                    text = diagramRight,
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold,
                    color = palette.kunyomiColor,
                    lineHeight = 15.sp
                )
            }

            Spacer(modifier = Modifier.width(14.dp))

            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = title,
                    fontWeight = FontWeight.Bold,
                    fontSize = 14.sp,
                    color = palette.textPrimary
                )
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text = subtitle,
                    fontSize = 11.sp,
                    color = palette.textSecondary,
                    lineHeight = 15.sp
                )
            }
        }
    }
}
