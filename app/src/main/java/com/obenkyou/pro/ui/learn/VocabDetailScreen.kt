package com.obenkyou.pro.ui.learn

import android.speech.tts.TextToSpeech
import android.widget.Toast
import androidx.compose.foundation.BorderStroke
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
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.automirrored.filled.MenuBook
import androidx.compose.material.icons.automirrored.filled.TrendingUp
import androidx.compose.material.icons.automirrored.filled.VolumeUp
import androidx.compose.material.icons.filled.Analytics
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.PriorityHigh
import androidx.compose.material.icons.filled.Quiz
import androidx.compose.material.icons.filled.RadioButtonUnchecked
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.School
import androidx.compose.material.icons.filled.Star
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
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
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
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
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.obenkyou.pro.ObenkyouApp
import com.obenkyou.pro.data.AppDatabase
import com.obenkyou.pro.data.AppPreferences
import com.obenkyou.pro.data.HistoryStore
import com.obenkyou.pro.data.entity.KanjiEntity
import com.obenkyou.pro.data.entity.VocabEntity
import com.obenkyou.pro.data.entity.VocabSentenceEntity
import com.obenkyou.pro.domain.engine.GeminiSenseiService
import com.obenkyou.pro.domain.engine.classification
import androidx.compose.material3.Surface
import com.obenkyou.pro.ui.components.AiSenseiModal
import com.obenkyou.pro.ui.components.ConfirmActionDialog
import com.obenkyou.pro.ui.components.FloatingNavArrow
import com.obenkyou.pro.ui.components.FuriganaText
import com.obenkyou.pro.ui.components.MultiKanjiRow
import com.obenkyou.pro.ui.components.bounce
import com.obenkyou.pro.ui.theme.AiPurple
import com.obenkyou.pro.ui.theme.LocalObenkyouPalette
import kotlinx.coroutines.launch
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun VocabDetailScreen(
    vocabId: Int,
    database: AppDatabase,
    onBack: () -> Unit,
    onNavigateKanji: (String) -> Unit,
    onStartQuiz: (() -> Unit)? = null
) {
    val context = LocalContext.current
    val palette = LocalObenkyouPalette.current
    val soundManager = remember { ObenkyouApp.instance.soundEffectManager }
    val scope = rememberCoroutineScope()

    var vocab by remember { mutableStateOf<VocabEntity?>(null) }
    var tts by remember { mutableStateOf<TextToSpeech?>(null) }
    var showAiSensei by remember { mutableStateOf(false) }
    var showResetConfirm by remember { mutableStateOf(false) }
    val aiEnabled = AppPreferences.isAiEnabled(context)

    val allKanjiList by database.kanjiDao().getAllKanji().collectAsState(initial = emptyList())
    val kanjiMap = remember(allKanjiList) { allKanjiList.associateBy { it.kanji } }

    val statsList by database.userStatDao().getStatsByCategory("VOCAB").collectAsState(initial = emptyList())

    DisposableEffect(Unit) {
        val ttsInstance = TextToSpeech(context) { status ->
            if (status == TextToSpeech.SUCCESS) {
                tts?.language = Locale.JAPANESE
            }
        }
        tts = ttsInstance
        onDispose {
            ttsInstance.stop()
            ttsInstance.shutdown()
        }
    }

    var currentId by remember(vocabId) { mutableIntStateOf(vocabId) }
    val sentences by remember(currentId) {
        database.vocabSentenceDao().getSentencesForVocab(currentId)
    }.collectAsState(initial = emptyList())
    var isGeneratingSentence by remember { mutableStateOf(false) }
    var prevId by remember { mutableStateOf<Int?>(null) }
    var nextId by remember { mutableStateOf<Int?>(null) }
    val scrollState = rememberScrollState()

    LaunchedEffect(currentId) {
        vocab = database.vocabDao().getVocabById(currentId)
        prevId = database.vocabDao().getPrevVocabId(currentId)
        nextId = database.vocabDao().getNextVocabId(currentId)
        scrollState.scrollTo(0)
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Detail Kosakata", fontWeight = FontWeight.Bold, color = palette.textPrimary) },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(imageVector = Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back", tint = palette.textPrimary)
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = palette.background
                )
            )
        },
        containerColor = palette.background
    ) { paddingValues ->
        val item = vocab
        if (item == null) {
            Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                Text("Memuat kosakata...", color = palette.textSecondary)
            }
            return@Scaffold
        }

        val statEntity = remember(statsList, item) {
            statsList.find { it.itemId == AppDatabase.statKey("VOCAB", item.word) }
        }
        val currentWeight = statEntity?.statisticalWeight ?: 100
        val correctCount = statEntity?.correctCount ?: 0
        val wrongCount = statEntity?.wrongCount ?: 0
        val totalTested = correctCount + wrongCount
        val hasTested = statEntity != null && (correctCount > 0 || wrongCount > 0)
        val accuracy = if (totalTested > 0) ((correctCount * 100f) / totalTested).toInt() else 0
        val masteryPercent = if (hasTested) (100 - currentWeight.coerceIn(0, 100)).coerceAtLeast(0) else 0

        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .verticalScroll(scrollState)
                    .padding(16.dp)
            ) {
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
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Surface(
                                shape = RoundedCornerShape(6.dp),
                                color = palette.surfaceVariant,
                                border = BorderStroke(1.dp, palette.outline)
                            ) {
                                Text(
                                    text = "JLPT N${item.jlptLevel}",
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp),
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = palette.textSecondary
                                )
                            }
                            val pos = item.classification
                            Surface(
                                shape = RoundedCornerShape(6.dp),
                                color = pos.getBackgroundColor(palette.isDark),
                                border = BorderStroke(1.dp, pos.getColor(palette.isDark).copy(alpha = 0.35f))
                            ) {
                                Text(
                                    text = "${pos.code} • ${pos.indonesianName}",
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp),
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = pos.getColor(palette.isDark)
                                )
                            }
                        }
                        IconButton(onClick = {
                            soundManager.playCardTap()
                            tts?.speak(item.word, TextToSpeech.QUEUE_FLUSH, null, "vocab_tts")
                        }) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Filled.VolumeUp,
                                contentDescription = "Suara",
                                tint = palette.primary,
                                modifier = Modifier.size(28.dp)
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = item.word,
                        fontSize = 36.sp,
                        fontWeight = FontWeight.Bold,
                        color = palette.primary
                    )

                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = "${item.readingKana} (${item.readingRomaji})",
                        fontSize = 16.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = palette.kunyomiColor
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = item.meaningId,
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Bold,
                        color = palette.textPrimary
                    )
                    Text(
                        text = item.meaningEn,
                        fontSize = 13.sp,
                        color = palette.textSecondary
                    )
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            // Kartu Ringkasan Statistik Murni dari Kuis & Progres Penguasaan
            Card(
                modifier = Modifier.fillMaxWidth(),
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
                                    Text("Latihan Kuis Kata", fontWeight = FontWeight.Bold, fontSize = 12.sp)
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

            Spacer(modifier = Modifier.height(14.dp))

            // Bagian Contoh Kalimat & Konteks Situasi
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = palette.surfaceVariant),
                border = BorderStroke(1.dp, palette.outline)
            ) {
                Column(modifier = Modifier.padding(14.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Filled.MenuBook,
                                contentDescription = null,
                                tint = palette.primary,
                                modifier = Modifier.size(16.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = "Contoh Kalimat & Konteks Situasi",
                                fontSize = 13.sp,
                                fontWeight = FontWeight.Bold,
                                color = palette.textPrimary
                            )
                        }
                        if (sentences.isNotEmpty()) {
                            Surface(
                                shape = RoundedCornerShape(6.dp),
                                color = palette.primary.copy(alpha = 0.12f),
                                border = BorderStroke(1.dp, palette.primary.copy(alpha = 0.35f))
                            ) {
                                Text(
                                    text = "${sentences.size} Contoh",
                                    modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp),
                                    fontSize = 10.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = palette.primary
                                )
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(10.dp))

                    if (sentences.isEmpty()) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 10.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Text(
                                text = "Belum ada contoh kalimat tersimpan untuk kata ini.",
                                fontSize = 12.sp,
                                color = palette.textSecondary
                            )
                            if (aiEnabled) {
                                Spacer(modifier = Modifier.height(8.dp))
                                OutlinedButton(
                                    onClick = {
                                        soundManager.playCardTap()
                                        showAiSensei = true
                                    },
                                    shape = RoundedCornerShape(8.dp),
                                    border = BorderStroke(1.dp, AiPurple)
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.AutoAwesome,
                                        contentDescription = null,
                                        tint = AiPurple,
                                        modifier = Modifier.size(14.dp)
                                    )
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text(
                                        text = "Minta Contoh ke Kyoben-sensei",
                                        fontSize = 12.sp,
                                        color = AiPurple,
                                        fontWeight = FontWeight.SemiBold
                                    )
                                }
                            }
                        }
                    } else {
                        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                            sentences.forEachIndexed { index, sentence ->
                                Card(
                                    modifier = Modifier.fillMaxWidth(),
                                    shape = RoundedCornerShape(12.dp),
                                    colors = CardDefaults.cardColors(containerColor = palette.surface),
                                    border = BorderStroke(1.dp, palette.outline.copy(alpha = 0.5f))
                                ) {
                                    Column(modifier = Modifier.padding(12.dp)) {
                                        // Tag Penjelasan Situasi Konteks
                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            horizontalArrangement = Arrangement.SpaceBetween,
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            Row(
                                                modifier = Modifier.weight(1f),
                                                verticalAlignment = Alignment.CenterVertically
                                            ) {
                                                Icon(
                                                    imageVector = Icons.Default.School,
                                                    contentDescription = null,
                                                    tint = palette.onyomiColor,
                                                    modifier = Modifier.size(13.dp)
                                                )
                                                Spacer(modifier = Modifier.width(4.dp))
                                                Text(
                                                    text = sentence.situation,
                                                    fontSize = 11.sp,
                                                    fontWeight = FontWeight.Medium,
                                                    color = palette.textSecondary,
                                                    lineHeight = 15.sp
                                                )
                                            }
                                            Row(verticalAlignment = Alignment.CenterVertically) {
                                                if (sentence.orderIndex >= 3 || index >= 2) {
                                                    IconButton(
                                                        onClick = {
                                                            soundManager.playCardTap()
                                                            scope.launch {
                                                                isGeneratingSentence = true
                                                                try {
                                                                    val otherSituations = sentences.filter { it.id != sentence.id }.map { it.situation }
                                                                    val generated = GeminiSenseiService.generateSentenceForWord(
                                                                        word = item.word,
                                                                        readingKana = item.readingKana,
                                                                        meaningId = item.meaningId,
                                                                        jlptLevel = item.jlptLevel,
                                                                        existingSituations = otherSituations
                                                                    )
                                                                    val updatedEntity = sentence.copy(
                                                                        situation = generated.situation,
                                                                        sentenceJa = generated.sentenceJa,
                                                                        sentenceKana = generated.sentenceKana,
                                                                        sentenceRomaji = generated.sentenceRomaji,
                                                                        translationId = generated.translationId
                                                                    )
                                                                    database.vocabSentenceDao().updateSentence(updatedEntity)
                                                                    Toast.makeText(context, "Contoh kalimat berhasil diperbarui!", Toast.LENGTH_SHORT).show()
                                                                } catch (e: Exception) {
                                                                    Toast.makeText(context, "Gagal memperbarui: ${e.message}", Toast.LENGTH_SHORT).show()
                                                                } finally {
                                                                    isGeneratingSentence = false
                                                                }
                                                            }
                                                        },
                                                        enabled = !isGeneratingSentence,
                                                        modifier = Modifier.size(28.dp)
                                                    ) {
                                                        Icon(
                                                            imageVector = Icons.Default.Refresh,
                                                            contentDescription = "Regenerate contoh AI",
                                                            tint = AiPurple,
                                                            modifier = Modifier.size(16.dp)
                                                        )
                                                    }
                                                }
                                                IconButton(
                                                    onClick = {
                                                        soundManager.playCardTap()
                                                        val cleanSpeech = sentence.sentenceJa.replace(Regex("""\{([^|}]+)\|[^}]+\}"""), "$1")
                                                        tts?.speak(cleanSpeech, TextToSpeech.QUEUE_FLUSH, null, "sentence_tts_$index")
                                                    },
                                                    modifier = Modifier.size(28.dp)
                                                ) {
                                                    Icon(
                                                        imageVector = Icons.AutoMirrored.Filled.VolumeUp,
                                                        contentDescription = "Dengarkan kalimat",
                                                        tint = palette.primary,
                                                        modifier = Modifier.size(18.dp)
                                                    )
                                                }
                                            }
                                        }

                                        Spacer(modifier = Modifier.height(6.dp))

                                        // Kalimat Jepang dengan Furigana persis di atas kanji & spacing proporsional
                                        FuriganaText(
                                            text = sentence.sentenceJa,
                                            targetWord = item.word,
                                            readingKana = item.readingKana,
                                            baseFontSize = 16.sp,
                                            furiganaFontSize = 8.5.sp,
                                            baseColor = palette.textPrimary,
                                            targetColor = palette.primary,
                                            furiganaColor = palette.textSecondary,
                                            verticalSpacing = 0.dp
                                        )

                                        // Romaji bersih ber-spasi di bawahnya (hanya romaji, tanpa tumpukan hiragana)
                                        if (sentence.sentenceRomaji.isNotBlank()) {
                                            Spacer(modifier = Modifier.height(4.dp))
                                            Text(
                                                text = sentence.sentenceRomaji,
                                                fontSize = 12.sp,
                                                fontWeight = FontWeight.Normal,
                                                color = palette.textSecondary,
                                                lineHeight = 16.sp
                                            )
                                        }

                                        // Terjemahan bahasa Indonesia yang jelas
                                        Spacer(modifier = Modifier.height(4.dp))
                                        Text(
                                            text = sentence.translationId,
                                            fontSize = 13.sp,
                                            fontWeight = FontWeight.Medium,
                                            color = palette.textPrimary,
                                            lineHeight = 18.sp
                                        )
                                    }
                                }
                            }

                            if (sentences.size < 3) {
                                OutlinedButton(
                                    onClick = {
                                        soundManager.playCardTap()
                                        scope.launch {
                                            isGeneratingSentence = true
                                            try {
                                                val existingSituations = sentences.map { it.situation }
                                                val generated = GeminiSenseiService.generateSentenceForWord(
                                                    word = item.word,
                                                    readingKana = item.readingKana,
                                                    meaningId = item.meaningId,
                                                    jlptLevel = item.jlptLevel,
                                                    existingSituations = existingSituations
                                                )
                                                val newEntity = VocabSentenceEntity(
                                                    vocabId = item.id,
                                                    word = item.word,
                                                    situation = generated.situation,
                                                    sentenceJa = generated.sentenceJa,
                                                    sentenceKana = generated.sentenceKana,
                                                    sentenceRomaji = generated.sentenceRomaji,
                                                    translationId = generated.translationId,
                                                    orderIndex = sentences.size + 1
                                                )
                                                database.vocabSentenceDao().insertSentence(newEntity)
                                                Toast.makeText(context, "Contoh kalimat baru berhasil ditambahkan!", Toast.LENGTH_SHORT).show()
                                            } catch (e: Exception) {
                                                Toast.makeText(context, "Gagal membuat contoh: ${e.message}", Toast.LENGTH_SHORT).show()
                                            } finally {
                                                isGeneratingSentence = false
                                            }
                                        }
                                    },
                                    enabled = !isGeneratingSentence,
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(42.dp)
                                        .bounce(),
                                    shape = RoundedCornerShape(10.dp),
                                    border = BorderStroke(1.2.dp, AiPurple)
                                ) {
                                    if (isGeneratingSentence) {
                                        CircularProgressIndicator(
                                            modifier = Modifier.size(16.dp),
                                            strokeWidth = 2.dp,
                                            color = AiPurple
                                        )
                                        Spacer(modifier = Modifier.width(8.dp))
                                        Text(
                                            text = "Kyoben-sensei sedang meracik kalimat...",
                                            fontSize = 12.sp,
                                            color = AiPurple,
                                            fontWeight = FontWeight.SemiBold
                                        )
                                    } else {
                                        Icon(
                                            imageVector = Icons.Default.AutoAwesome,
                                            contentDescription = null,
                                            tint = AiPurple,
                                            modifier = Modifier.size(16.dp)
                                        )
                                        Spacer(modifier = Modifier.width(6.dp))
                                        Text(
                                            text = "Minta Contoh Tambahan ke AI (${sentences.size}/3)",
                                            fontSize = 12.sp,
                                            color = AiPurple,
                                            fontWeight = FontWeight.Bold
                                        )
                                    }
                                }
                            } else {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(vertical = 4.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.Center
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.CheckCircle,
                                        contentDescription = null,
                                        tint = palette.masteryGood,
                                        modifier = Modifier.size(12.dp)
                                    )
                                    Spacer(modifier = Modifier.width(4.dp))
                                    Text(
                                        text = "Maksimal 3 contoh kalimat tercapai. Ketuk tombol refresh pada kartu ke-3 untuk variasi baru.",
                                        fontSize = 10.5.sp,
                                        color = palette.textSecondary
                                    )
                                }
                            }
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(14.dp))

            // Multi-Kanji Inspection: Jika ada kanji penyusun, tampilkan pembedah Kun/On
            if (item.getKanjiList().isNotEmpty()) {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(containerColor = palette.surface),
                    shape = RoundedCornerShape(16.dp),
                    border = BorderStroke(1.dp, palette.outline)
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        MultiKanjiRow(
                            kanjiList = item.getKanjiList(),
                            allKanjiMap = kanjiMap,
                            onKanjiSelected = onNavigateKanji
                        )
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))
            }

            // AI Sensei Explanation Card
            if (aiEnabled) {
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .bounce()
                        .clickable {
                            soundManager.playCardTap()
                            showAiSensei = true
                        },
                    colors = CardDefaults.cardColors(containerColor = AiPurple.copy(alpha = 0.1f)),
                    shape = RoundedCornerShape(16.dp),
                    border = BorderStroke(1.5.dp, AiPurple)
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(16.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(
                            modifier = Modifier
                                .size(36.dp)
                                .background(AiPurple, RoundedCornerShape(10.dp)),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Default.AutoAwesome,
                                contentDescription = null,
                                tint = Color.White,
                                modifier = Modifier.size(20.dp)
                            )
                        }
                        Spacer(modifier = Modifier.width(12.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "Tanya Kyoben-sensei",
                                fontWeight = FontWeight.Bold,
                                fontSize = 15.sp,
                                color = palette.textPrimary
                            )
                            Text(
                                text = "Dapatkan penjelasan nuansa, contoh penggunaan, dan tips mengingat kata ini.",
                                fontSize = 12.sp,
                                color = palette.textSecondary
                            )
                        }
                    }
                }
            }
            }

            if (prevId != null) {
                FloatingNavArrow(
                    icon = Icons.AutoMirrored.Filled.ArrowBack,
                    contentDescription = "Kosakata sebelumnya",
                    onClick = {
                        soundManager.playCardTap()
                        prevId?.let { currentId = it }
                    },
                    modifier = Modifier
                        .align(Alignment.CenterStart)
                        .padding(start = 16.dp)
                )
            }

            if (nextId != null) {
                FloatingNavArrow(
                    icon = Icons.AutoMirrored.Filled.ArrowForward,
                    contentDescription = "Kosakata berikutnya",
                    onClick = {
                        soundManager.playCardTap()
                        nextId?.let { currentId = it }
                    },
                    modifier = Modifier
                        .align(Alignment.CenterEnd)
                        .padding(end = 16.dp)
                )
            }
        }
    }

    val vocabItem = vocab
    if (showResetConfirm && vocabItem != null) {
        ConfirmActionDialog(
            title = "Reset progres kata ini?",
            message = "Bobot, statistik benar/salah, dan riwayat soal untuk '${vocabItem.word}' akan dihapus. " +
                "Kata kembali ke status Belum Diuji dan tindakan ini tidak bisa dibatalkan.",
            confirmLabel = "Reset",
            onConfirm = {
                showResetConfirm = false
                scope.launch {
                    database.resetItemMastery("VOCAB", vocabItem.word)
                    // Riwayat item ini ikut dibuang supaya progres yang sudah direset
                    // tidak dipulihkan kembali dari riwayat.
                    HistoryStore.removeItems(context, "VOCAB", vocabItem.word)
                }
                Toast.makeText(context, "Progres kosakata direset", Toast.LENGTH_SHORT).show()
            },
            onDismiss = { showResetConfirm = false }
        )
    }

    if (showAiSensei && vocab != null) {
        AiSenseiModal(
            contextItem = "${vocab!!.word} (${vocab!!.readingKana})",
            contextType = "VOCAB",
            onDismiss = { showAiSensei = false }
        )
    }
}

