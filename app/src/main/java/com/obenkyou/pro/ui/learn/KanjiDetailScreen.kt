package com.obenkyou.pro.ui.learn

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.ui.draw.clip
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.automirrored.filled.MenuBook
import androidx.compose.material.icons.automirrored.filled.TrendingUp
import androidx.compose.material.icons.filled.Analytics
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Brush
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Build
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.PriorityHigh
import androidx.compose.material.icons.filled.Quiz
import androidx.compose.material.icons.filled.RadioButtonUnchecked
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.School
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import android.widget.Toast
import androidx.compose.foundation.BorderStroke
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.DividerDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.obenkyou.pro.data.AppDatabase
import com.obenkyou.pro.data.AppPreferences
import com.obenkyou.pro.data.HistoryStore
import com.obenkyou.pro.data.entity.CompoundEntity
import com.obenkyou.pro.data.entity.KanjiEntity
import com.obenkyou.pro.ObenkyouApp
import com.obenkyou.pro.ui.components.AiSenseiModal
import com.obenkyou.pro.ui.components.CompoundDetailDialog
import com.obenkyou.pro.ui.components.ConfirmActionDialog
import com.obenkyou.pro.ui.components.FloatingNavArrow
import com.obenkyou.pro.ui.components.StrokeOrderDialog
import com.obenkyou.pro.ui.components.bounce
import com.obenkyou.pro.ui.components.bounceClick
import com.obenkyou.pro.ui.components.masteryColorForWeight
import com.obenkyou.pro.ui.theme.AiPurple
import com.obenkyou.pro.ui.theme.LocalObenkyouPalette
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun KanjiDetailScreen(
    kanjiChar: String,
    database: AppDatabase,
    onBack: () -> Unit,
    onNavigateKanji: (String) -> Unit,
    onStartQuiz: (() -> Unit)? = null,
    onHome: (() -> Unit)? = null
) {
    val palette = LocalObenkyouPalette.current
    val soundManager = remember { ObenkyouApp.instance.soundEffectManager }

    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    var activeChar by remember(kanjiChar) { mutableStateOf(kanjiChar) }
    val scrollState = rememberScrollState()

    var currentKanji by remember { mutableStateOf<KanjiEntity?>(null) }
    var compounds by remember { mutableStateOf<List<CompoundEntity>>(emptyList()) }
    var showStrokeOrder by remember { mutableStateOf(false) }
    var showAiSensei by remember { mutableStateOf(false) }
    var selectedCompound by remember { mutableStateOf<CompoundEntity?>(null) }
    var explainCompound by remember { mutableStateOf<CompoundEntity?>(null) }
    var showResetConfirm by remember { mutableStateOf(false) }
    val aiEnabled = AppPreferences.isAiEnabled(context)

    // Rantai drilldown: kanji yang dibuka dari daftar kombinasi ditumpuk di sini, sehingga
    // Back menelusuri balik urutan kanji yang sudah dibuka, dan tombol Home membersihkannya.
    val chain = remember(kanjiChar) { mutableStateListOf<String>() }

    fun goBackFromDetail() {
        if (chain.isNotEmpty()) {
            activeChar = chain.removeAt(chain.lastIndex)
        } else {
            onBack()
        }
    }

    fun goToKanjiList() {
        chain.clear()
        onHome?.invoke()
    }

    fun openKanjiFromCompound(char: String) {
        if (char != activeChar) {
            chain.add(activeChar)
            activeChar = char
        }
    }

    // Back sistem menelusuri rantai drilldown lebih dulu; kalau rantai kosong, perilaku
    // bawaan (pop navigasi / penutup overlay detail) yang jalan.
    BackHandler(enabled = chain.isNotEmpty()) { goBackFromDetail() }

    val allKanjiList by database.kanjiDao().getAllKanji().collectAsState(initial = emptyList())
    val kanjiByChar = remember(allKanjiList) { allKanjiList.associateBy { it.kanji } }

    // Bahan grounding untuk Kyoben-sensei saat menjelaskan logika sebuah kombinasi:
    // arti tiap kanji penyusun + arti kata gabungannya.
    fun compoundContextDetail(compound: CompoundEntity): String {
        val parts = compound.word
            .map { it.toString() }
            .distinct()
            .mapNotNull { char -> kanjiByChar[char]?.let { char to it } }
            .joinToString(", ") { (char, kanji) ->
                "$char (arti: ${kanji.meaningId.split("/").firstOrNull()?.trim().orEmpty()})"
            }
        return "Kanji penyusun: $parts. Arti kata: ${compound.meaningId.ifBlank { compound.meaningEn }}."
    }
    val statsList by database.userStatDao().getStatsByCategory("KANJI").collectAsState(initial = emptyList())
    val statEntity = remember(statsList, activeChar) {
        statsList.find { it.itemId == AppDatabase.statKey("KANJI", activeChar) }
    }
    val currentWeight = statEntity?.statisticalWeight ?: 100
    val correctCount = statEntity?.correctCount ?: 0
    val wrongCount = statEntity?.wrongCount ?: 0
    val totalTested = correctCount + wrongCount
    val hasTested = statEntity != null && (correctCount > 0 || wrongCount > 0)
    val accuracy = if (totalTested > 0) ((correctCount * 100f) / totalTested).toInt() else 0
    val masteryPercent = if (hasTested) (100 - currentWeight.coerceIn(0, 100)).coerceAtLeast(0) else 0

    LaunchedEffect(activeChar) {
        currentKanji = database.kanjiDao().getKanji(activeChar)
        val vocabList = database.kanjiDao().getVocabCompoundsForKanji(activeChar)
        val vocabCompounds = vocabList.map { v ->
            CompoundEntity(
                id = v.id,
                parentKanji = activeChar,
                word = v.word,
                readingKana = v.readingKana,
                readingRomaji = v.readingRomaji,
                meaningId = v.meaningId,
                meaningEn = v.meaningEn,
                frequencyOrder = (6 - v.jlptLevel)
            )
        }
        val existingCompounds = database.kanjiDao().getCompoundsSync(activeChar)
        val combined = (vocabCompounds + existingCompounds).distinctBy { it.word }.take(15)
        compounds = combined
        scrollState.scrollTo(0)
    }

    val kanji = currentKanji

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        text = "Detail Kanji (漢字)",
                        fontWeight = FontWeight.Bold,
                        color = palette.textPrimary
                    )
                },
                navigationIcon = {
                    // Back menelusuri rantai drilldown dulu, baru keluar dari layar.
                    IconButton(onClick = { goBackFromDetail() }) {
                        Icon(imageVector = Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back", tint = palette.textPrimary)
                    }
                },
                actions = {
                    // Tombol Home: lompat ke daftar kanji sekaligus membersihkan seluruh rantai
                    // drilldown. Stroke order tetap bisa dibuka dari baris "Stroke order" di konten.
                    if (onHome != null) {
                        IconButton(onClick = {
                            soundManager.playCardTap()
                            goToKanjiList()
                        }) {
                            Icon(
                                imageVector = Icons.Filled.Home,
                                contentDescription = "Kembali ke daftar kanji",
                                tint = palette.textPrimary
                            )
                        }
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = palette.background)
            )
        },
        containerColor = palette.background
    ) { paddingValues ->
        if (kanji == null) {
            Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                Text("Memuat data Kanji...", color = palette.textSecondary)
            }
            return@Scaffold
        }

        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
        ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(scrollState)
                .padding(horizontal = 16.dp, vertical = 12.dp)
        ) {
            // Header Top Bar: Brush Stroke order icon
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Source Kanjidict",
                    fontSize = 13.sp,
                    color = palette.textSecondary,
                    fontWeight = FontWeight.Medium
                )
                Row(
                    modifier = Modifier
                        .clickable {
                            soundManager.playCardTap()
                            showStrokeOrder = true
                        }
                        .padding(4.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(horizontalAlignment = Alignment.End) {
                        Text(
                            text = "Stroke",
                            fontSize = 12.sp,
                            color = palette.textSecondary
                        )
                        Text(
                            text = "order",
                            fontSize = 12.sp,
                            color = palette.textSecondary
                        )
                    }
                    Spacer(modifier = Modifier.width(6.dp))
                    Icon(
                        imageVector = Icons.Default.Brush,
                        contentDescription = "Stroke Order",
                        tint = palette.primary,
                        modifier = Modifier.size(32.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.height(8.dp))

            // Tampilan Kanji Utama & Pembacaan
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = kanji.kanji,
                    fontSize = 54.sp,
                    fontWeight = FontWeight.Bold,
                    color = palette.onyomiColor
                )
                Spacer(modifier = Modifier.width(16.dp))
                Column {
                    Text(
                        text = "ON: ${kanji.onyomi}",
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Bold,
                        color = palette.onyomiColor
                    )
                    Text(
                        text = "KUN: ${kanji.kunyomi}",
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Bold,
                        color = palette.kunyomiColor
                    )
                    Text(
                        text = kanji.meaningId,
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Medium,
                        color = palette.textPrimary
                    )
                }
            }

            Spacer(modifier = Modifier.height(14.dp))

            // Kartu Ringkasan Statistik Murni dari Kuis & Progres Penguasaan
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 4.dp),
                shape = RoundedCornerShape(14.dp),
                colors = CardDefaults.cardColors(containerColor = palette.surfaceVariant),
                border = BorderStroke(1.dp, palette.outline)
            ) {
                Column(modifier = Modifier.padding(14.dp)) {
                    // Header Bar Status Penguasaan Kuis
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = Icons.Default.Analytics,
                                contentDescription = null,
                                tint = palette.primary,
                                modifier = Modifier.size(16.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = "Statistik Kuis & Penguasaan",
                                fontSize = 13.sp,
                                fontWeight = FontWeight.Bold,
                                color = palette.textPrimary
                            )
                        }

                        val (statusText, statusColor, statusIcon) = when {
                            !hasTested -> Triple("Belum Diuji", palette.textSecondary, Icons.Filled.RadioButtonUnchecked)
                            currentWeight < 20 -> Triple("Dikuasai", palette.masteryMastered, Icons.Filled.CheckCircle)
                            currentWeight < 50 -> Triple("Cukup Lancar", palette.masteryGood, Icons.AutoMirrored.Filled.TrendingUp)
                            currentWeight < 80 -> Triple("Sedang Belajar", palette.masteryReview, Icons.Filled.School)
                            else -> Triple("Perlu Latihan", palette.masteryHard, Icons.Filled.PriorityHigh)
                        }

                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(8.dp))
                                .background(statusColor.copy(alpha = 0.12f))
                                .border(1.dp, statusColor.copy(alpha = 0.35f), RoundedCornerShape(8.dp))
                                .padding(horizontal = 8.dp, vertical = 4.dp)
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                Icon(
                                    imageVector = statusIcon,
                                    contentDescription = null,
                                    tint = statusColor,
                                    modifier = Modifier.size(12.dp)
                                )
                                Text(
                                    text = statusText,
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = statusColor
                                )
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(12.dp))

                    // Progress Bar Penguasaan Kontinu (0% - 100%)
                    Column(modifier = Modifier.fillMaxWidth()) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(
                                text = "Tingkat Penguasaan: ${if (hasTested) "$masteryPercent%" else "Belum Diuji"}",
                                fontSize = 11.5.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = palette.textPrimary
                            )
                            Text(
                                text = "Bobot: $currentWeight / 150",
                                fontSize = 11.sp,
                                color = palette.textSecondary
                            )
                        }
                        Spacer(modifier = Modifier.height(6.dp))
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(8.dp)
                                .clip(RoundedCornerShape(4.dp))
                                .background(palette.outline.copy(alpha = 0.3f))
                        ) {
                            val activeColor = when {
                                !hasTested -> palette.textSecondary
                                currentWeight < 20 -> palette.masteryMastered
                                currentWeight < 50 -> palette.masteryGood
                                currentWeight < 80 -> palette.masteryReview
                                else -> palette.masteryHard
                            }
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth(fraction = if (hasTested) (masteryPercent / 100f).coerceIn(0.04f, 1f) else 0f)
                                    .fillMaxHeight()
                                    .clip(RoundedCornerShape(4.dp))
                                    .background(activeColor)
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(12.dp))

                    // Bento Grid: 3 Metrik Hasil Kuis
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Card(
                            modifier = Modifier.weight(1f),
                            shape = RoundedCornerShape(8.dp),
                            colors = CardDefaults.cardColors(containerColor = palette.surface.copy(alpha = 0.7f)),
                            border = BorderStroke(1.dp, palette.outline.copy(alpha = 0.4f))
                        ) {
                            Column(
                                modifier = Modifier.padding(vertical = 8.dp, horizontal = 6.dp),
                                horizontalAlignment = Alignment.CenterHorizontally
                            ) {
                                Text("Total Diuji", fontSize = 10.sp, color = palette.textSecondary)
                                Text("${totalTested}x", fontSize = 14.sp, fontWeight = FontWeight.Bold, color = palette.textPrimary)
                            }
                        }

                        Card(
                            modifier = Modifier.weight(1.2f),
                            shape = RoundedCornerShape(8.dp),
                            colors = CardDefaults.cardColors(containerColor = palette.surface.copy(alpha = 0.7f)),
                            border = BorderStroke(1.dp, palette.outline.copy(alpha = 0.4f))
                        ) {
                            Column(
                                modifier = Modifier.padding(vertical = 8.dp, horizontal = 6.dp),
                                horizontalAlignment = Alignment.CenterHorizontally
                            ) {
                                Text("Benar / Salah", fontSize = 10.sp, color = palette.textSecondary)
                                Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                                    Text("$correctCount", fontSize = 14.sp, fontWeight = FontWeight.Bold, color = palette.masteryMastered)
                                    Text("/", fontSize = 12.sp, color = palette.textSecondary)
                                    Text("$wrongCount", fontSize = 14.sp, fontWeight = FontWeight.Bold, color = palette.masteryHard)
                                }
                            }
                        }

                        Card(
                            modifier = Modifier.weight(1f),
                            shape = RoundedCornerShape(8.dp),
                            colors = CardDefaults.cardColors(containerColor = palette.surface.copy(alpha = 0.7f)),
                            border = BorderStroke(1.dp, palette.outline.copy(alpha = 0.4f))
                        ) {
                            Column(
                                modifier = Modifier.padding(vertical = 8.dp, horizontal = 6.dp),
                                horizontalAlignment = Alignment.CenterHorizontally
                            ) {
                                Text("Akurasi", fontSize = 10.sp, color = palette.textSecondary)
                                Text(
                                    if (totalTested > 0) "$accuracy%" else "-",
                                    fontSize = 14.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = if (totalTested > 0 && accuracy >= 70) palette.masteryMastered else palette.textPrimary
                                )
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(12.dp))

                    // Tombol Aksi: Mulai Latihan Kuis & Reset
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        if (onStartQuiz != null) {
                            Button(
                                onClick = {
                                    soundManager.playCardTap()
                                    onStartQuiz()
                                },
                                modifier = Modifier
                                    .weight(1f)
                                    .height(42.dp)
                                    .bounce(),
                                shape = RoundedCornerShape(10.dp),
                                colors = ButtonDefaults.buttonColors(containerColor = palette.primary)
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    Icon(Icons.Default.Quiz, contentDescription = null, tint = palette.onPrimary, modifier = Modifier.size(16.dp))
                                    Text("Latihan Kuis Kanji", fontWeight = FontWeight.Bold, fontSize = 12.sp)
                                }
                            }
                        }

                        if (hasTested) {
                            OutlinedButton(
                                onClick = {
                                    soundManager.playCardTap()
                                    showResetConfirm = true
                                },
                                modifier = Modifier
                                    .height(42.dp)
                                    .bounce(),
                                shape = RoundedCornerShape(10.dp),
                                border = BorderStroke(1.dp, palette.outline)
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                                ) {
                                    Icon(Icons.Default.Refresh, contentDescription = null, tint = palette.textSecondary, modifier = Modifier.size(14.dp))
                                    Text("Reset", fontSize = 12.sp, color = palette.textSecondary)
                                }
                            }
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(10.dp))
            HorizontalDivider(color = palette.outline)
            Spacer(modifier = Modifier.height(10.dp))

            // Daftar Kata Majemuk (Compounds) dengan kanji target berwarna peran
            Text(
                text = "Kombinasi Kata (ketuk untuk bedah kanji):",
                fontWeight = FontWeight.Bold,
                fontSize = 14.sp,
                color = palette.textPrimary
            )
            Spacer(modifier = Modifier.height(8.dp))

            if (compounds.isEmpty()) {
                Text("Belum ada daftar kombinasi untuk kanji ini.", fontSize = 12.sp, color = palette.textSecondary)
            } else {
                compounds.forEach { compound ->
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(8.dp))
                            .bounceClick {
                                soundManager.playCardTap()
                                selectedCompound = compound
                            }
                            .padding(vertical = 8.dp, horizontal = 4.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            val annotatedWord = buildAnnotatedString {
                                compound.word.forEach { char ->
                                    if (char.toString() == kanji.kanji) {
                                        withStyle(style = SpanStyle(color = palette.onyomiColor, fontWeight = FontWeight.Bold, fontSize = 20.sp)) {
                                            append(char)
                                        }
                                    } else {
                                        withStyle(style = SpanStyle(color = palette.textPrimary, fontSize = 18.sp)) {
                                            append(char)
                                        }
                                    }
                                }
                                append(" - ")
                                withStyle(style = SpanStyle(color = palette.kunyomiColor, fontSize = 14.sp)) {
                                    append(compound.readingKana)
                                }
                            }

                            Text(text = annotatedWord)
                            Text(
                                text = compound.readingRomaji,
                                fontSize = 13.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = palette.kunyomiColor
                            )
                            val compoundMeaningText = when {
                                compound.meaningEn.isNotBlank() && compound.meaningId.isNotBlank() && compound.meaningEn != compound.meaningId ->
                                    "- ${compound.meaningEn} • ${compound.meaningId}"
                                compound.meaningEn.isNotBlank() -> "- ${compound.meaningEn}"
                                else -> "- ${compound.meaningId}"
                            }
                            Text(
                                text = compoundMeaningText,
                                fontSize = 13.sp,
                                color = palette.textSecondary
                            )
                        }

                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.KeyboardArrowRight,
                            contentDescription = "Bedah kanji kombinasi ini",
                            tint = palette.textSecondary.copy(alpha = 0.7f),
                            modifier = Modifier.size(20.dp)
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(14.dp))

            // Tombol Tanya AI Sensei (tetap satu-satunya aksi pada baris ini; navigasi
            // kanji sebelumnya/berikutnya dipindah ke panah mengapung di lapisan depan).
            if (aiEnabled) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.Center
                ) {
                    Button(
                        onClick = {
                            soundManager.playCardTap()
                            showAiSensei = true
                        },
                        shape = RoundedCornerShape(12.dp),
                        contentPadding = PaddingValues(horizontal = 14.dp, vertical = 10.dp),
                        modifier = Modifier
                            .heightIn(min = 44.dp)
                            .bounce(),
                        colors = ButtonDefaults.buttonColors(containerColor = AiPurple)
                    ) {
                        Icon(imageVector = Icons.Default.AutoAwesome, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("Tanya Kyoben-sensei", fontSize = 13.sp, fontWeight = FontWeight.Bold, maxLines = 1)
                    }
                }
            }

            Spacer(modifier = Modifier.height(14.dp))
            HorizontalDivider(color = palette.outline)
            Spacer(modifier = Modifier.height(12.dp))

            // Blok Indeks Referensi & Statistical Weight Lengkap
            val weightColor = masteryColorForWeight(currentWeight, hasTested)

            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(containerColor = palette.surface),
                shape = RoundedCornerShape(12.dp),
                border = BorderStroke(1.dp, palette.outline)
            ) {
                Column(modifier = Modifier.padding(14.dp)) {
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        Text(text = "Rank:  ${kanji.rank}", fontWeight = FontWeight.Bold, fontSize = 14.sp, color = palette.textPrimary)
                        Text(text = "JLPT:  ${kanji.jlptLevel}", fontWeight = FontWeight.Bold, fontSize = 14.sp, color = palette.primary)
                    }
                    Spacer(modifier = Modifier.height(4.dp))
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        Text(text = "Grade:  ${kanji.grade}", fontWeight = FontWeight.Bold, fontSize = 14.sp, color = palette.textSecondary)
                        Text(text = "SKIP:  ${kanji.skipCode}", fontWeight = FontWeight.Bold, fontSize = 14.sp, color = palette.textSecondary)
                    }

                    Spacer(modifier = Modifier.height(10.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "Statistical weight for test",
                            fontWeight = FontWeight.Bold,
                            fontSize = 14.sp,
                            color = palette.textPrimary
                        )
                        Text(
                            text = "$currentWeight",
                            fontWeight = FontWeight.ExtraBold,
                            fontSize = 18.sp,
                            color = weightColor
                        )
                    }

                    Spacer(modifier = Modifier.height(12.dp))
                    HorizontalDivider(color = palette.outline)
                    Spacer(modifier = Modifier.height(10.dp))

                    // 8 Classical Dictionary Indexes
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        Text(text = "Nelson classic:  ${kanji.nelsonClassic}", fontSize = 13.sp, color = palette.textSecondary)
                        Text(text = "New Nelson:  ${kanji.newNelson}", fontSize = 13.sp, color = palette.textSecondary)
                    }
                    Spacer(modifier = Modifier.height(4.dp))
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        Text(text = "Halpern njecd:  ${kanji.halpernNjecd}", fontSize = 13.sp, color = palette.textSecondary)
                        Text(text = "Halpern kkld:  ${kanji.halpernKkld}", fontSize = 13.sp, color = palette.textSecondary)
                    }
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(text = "A New Dictionary of Kanji Usage:  ${kanji.aNewDictUsage}", fontSize = 13.sp, color = palette.textSecondary)
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(text = "Kanji in Context:  ${kanji.kanjiInContext}", fontSize = 13.sp, color = palette.textSecondary)
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(text = "Les Kanjis dans la tête:  ${kanji.lesKanjisTete}", fontSize = 13.sp, color = palette.textSecondary)
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(text = "Remembering The Kanji:  ${kanji.rtkHeisig}", fontSize = 13.sp, fontWeight = FontWeight.SemiBold, color = palette.textPrimary)
                }
            }

            Spacer(modifier = Modifier.height(24.dp))
        }

        // Panah kanji sebelumnya/berikutnya mengapung di lapisan depan, diposisikan
        // memakai margin horisontal yang sama dengan konten (16.dp). Tombolnya sengaja
        // dibuat semi-transparan supaya tulisan di belakangnya tidak tertutup penuh,
        // sehingga pindah kanji bisa dilakukan tanpa menggulir ke bawah atau menekan Back.
        val kanjiIndex = allKanjiList.indexOfFirst { it.kanji == kanji.kanji }

        if (kanjiIndex > 0) {
            FloatingNavArrow(
                icon = Icons.AutoMirrored.Filled.ArrowBack,
                contentDescription = "Kanji sebelumnya",
                onClick = {
                    soundManager.playCardTap()
                    activeChar = allKanjiList[kanjiIndex - 1].kanji
                },
                modifier = Modifier
                    .align(Alignment.CenterStart)
                    .padding(start = 16.dp)
            )
        }

        if (kanjiIndex >= 0 && kanjiIndex < allKanjiList.size - 1) {
            FloatingNavArrow(
                icon = Icons.AutoMirrored.Filled.ArrowForward,
                contentDescription = "Kanji berikutnya",
                onClick = {
                    soundManager.playCardTap()
                    activeChar = allKanjiList[kanjiIndex + 1].kanji
                },
                modifier = Modifier
                    .align(Alignment.CenterEnd)
                    .padding(end = 16.dp)
            )
        }
        }
    }

    if (showStrokeOrder && kanji != null) {
        StrokeOrderDialog(kanji = kanji, onDismiss = { showStrokeOrder = false })
    }

    selectedCompound?.let { compound ->
        CompoundDetailDialog(
            compound = compound,
            kanjiResolver = { char -> kanjiByChar[char] },
            onOpenKanji = { char ->
                selectedCompound = null
                openKanjiFromCompound(char)
            },
            onExplain = if (aiEnabled) {
                {
                    selectedCompound = null
                    explainCompound = compound
                }
            } else {
                null
            },
            onDismiss = { selectedCompound = null }
        )
    }

    explainCompound?.let { compound ->
        AiSenseiModal(
            contextItem = "${compound.word} (${compound.readingKana})",
            contextType = "COMPOUND",
            contextDetail = compoundContextDetail(compound),
            onDismiss = { explainCompound = null }
        )
    }

    if (showResetConfirm && kanji != null) {
        ConfirmActionDialog(
            title = "Reset progres kanji ini?",
            message = "Bobot, statistik benar/salah, dan riwayat soal untuk '${kanji.kanji}' akan dihapus. " +
                "Item kembali ke status Belum Diuji dan tindakan ini tidak bisa dibatalkan.",
            confirmLabel = "Reset",
            onConfirm = {
                showResetConfirm = false
                scope.launch {
                    database.resetItemMastery("KANJI", kanji.kanji)
                    // Riwayat item ini ikut dibuang supaya progres yang sudah direset
                    // tidak dipulihkan kembali dari riwayat.
                    HistoryStore.removeItems(context, "KANJI", kanji.kanji)
                }
                Toast.makeText(context, "Progres kanji direset", Toast.LENGTH_SHORT).show()
            },
            onDismiss = { showResetConfirm = false }
        )
    }

    if (showAiSensei && kanji != null) {
        AiSenseiModal(
            contextItem = kanji.kanji,
            contextType = "KANJI",
            onDismiss = { showAiSensei = false }
        )
    }
}

