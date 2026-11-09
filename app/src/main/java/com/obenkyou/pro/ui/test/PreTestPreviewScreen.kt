package com.obenkyou.pro.ui.test

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.automirrored.filled.MenuBook
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.School
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.obenkyou.pro.ObenkyouApp
import com.obenkyou.pro.data.AppDatabase
import com.obenkyou.pro.data.AppPreferences
import com.obenkyou.pro.data.ModuleFilterStore
import com.obenkyou.pro.data.SessionStore
import com.obenkyou.pro.data.entity.KanjiEntity
import com.obenkyou.pro.data.entity.VocabEntity
import com.obenkyou.pro.data.entity.VocabSentenceEntity
import com.obenkyou.pro.domain.engine.StatisticalWeightEngine
import com.obenkyou.pro.ui.components.FuriganaText
import com.obenkyou.pro.ui.components.bounce
import com.obenkyou.pro.ui.theme.LocalObenkyouPalette
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.util.Locale

private fun isBadMeaning(meaning: String): Boolean {
    val lower = meaning.trim().lowercase()
    if (lower.isBlank()) return true
    if (lower.startsWith("jlpt n") && (lower.contains("vocab") || lower.contains("kosakata"))) return true
    return false
}

private fun formatStandardMeaning(text: String): String {
    val trimmed = text.trim()
    if (trimmed.isEmpty()) return ""
    val cleaned = trimmed.split(",")
        .map { it.trim() }
        .filter { it.isNotBlank() }
        .distinct()
        .joinToString(", ")
    return cleaned.replaceFirstChar { if (it.isLowerCase()) it.titlecase(Locale.ROOT) else it.toString() }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PreTestPreviewScreen(
    category: String, // "KANJI" or "VOCAB"
    submode: String,  // "FIND_KANJI", "RECOGNISE_KANJI", "VOCAB_FIND", "VOCAB_RECOGNISE"
    database: AppDatabase,
    onStartTest: () -> Unit,
    onBack: () -> Unit
) {
    val context = LocalContext.current
    val palette = LocalObenkyouPalette.current
    val soundManager = remember { ObenkyouApp.instance.soundEffectManager }

    val targetQuestionCount = remember { AppPreferences.getTestQuestionCount(context) }

    // Level filter
    val rawKanjiLevelType = remember { ModuleFilterStore.getTestKanjiLevelType(context) } // "JLPT" or "GRADE"
    val rawKanjiLevelValue = remember { ModuleFilterStore.getTestKanjiLevelValue(context) }
    val rawVocabLevelValue = remember { ModuleFilterStore.getVocabJlpt(context) }

    val levelSubtitle = remember(category, rawKanjiLevelType, rawKanjiLevelValue, rawVocabLevelValue) {
        if (category == "KANJI") {
            val lvl = if (rawKanjiLevelValue == 0) "Semua Level"
            else if (rawKanjiLevelType == "GRADE") "Grade $rawKanjiLevelValue"
            else "JLPT N$rawKanjiLevelValue"
            "Kanji $lvl • $targetQuestionCount Soal"
        } else {
            val lvl = if (rawVocabLevelValue == 0) "Semua Level" else "JLPT N$rawVocabLevelValue"
            "Kosakata $lvl • $targetQuestionCount Soal"
        }
    }

    val modeTitle = remember(submode) {
        when (submode) {
            "FIND_KANJI" -> "Tebak Kanji"
            "RECOGNISE_KANJI" -> "Kenali Kanji"
            "VOCAB_FIND" -> "Tebak Kata"
            "VOCAB_RECOGNISE" -> "Kenali Arti"
            else -> "Ujian"
        }
    }

    // Kanji Data
    val allKanji by database.kanjiDao().getAllKanji().collectAsState(initial = emptyList())
    val kanjiStats by database.userStatDao().getStatsByCategory("KANJI").collectAsState(initial = emptyList())
    val kanjiStatsMap = remember(kanjiStats) { kanjiStats.associateBy({ it.itemId }, { it.statisticalWeight }) }

    // Vocab Data
    val allVocab by database.vocabDao().getAllVocab().collectAsState(initial = emptyList())
    val vocabStats by database.userStatDao().getStatsByCategory("VOCAB").collectAsState(initial = emptyList())
    val vocabStatsMap = remember(vocabStats) { vocabStats.associateBy({ it.itemId }, { it.statisticalWeight }) }

    // Sampling Terkunci Kanji
    val sampledKanji = remember(allKanji, kanjiStatsMap, category) {
        if (category != "KANJI" || allKanji.isEmpty()) emptyList()
        else {
            val pool = if (rawKanjiLevelValue == 0) allKanji
            else when (rawKanjiLevelType) {
                "JLPT" -> allKanji.filter { it.jlptLevel == rawKanjiLevelValue }
                else -> allKanji.filter { it.grade == rawKanjiLevelValue }
            }
            val activePool = if (pool.isNotEmpty()) pool else allKanji
            val sampled = StatisticalWeightEngine.sampleWeightedItems(activePool, targetQuestionCount) { item ->
                kanjiStatsMap[AppDatabase.statKey("KANJI", item.kanji)] ?: StatisticalWeightEngine.INITIAL_WEIGHT
            }
            // Lock ke in-memory store dan SessionStore
            PreTestSessionStore.setLockedKanji(category, submode, sampled)
            SessionStore.saveLockedItemIds(context, "KANJI", submode, sampled.map { it.kanji })
            sampled
        }
    }

    // Sampling Terkunci Vocab
    val sampledVocab = remember(allVocab, vocabStatsMap, category) {
        if (category != "VOCAB" || allVocab.isEmpty()) emptyList()
        else {
            val base = if (rawVocabLevelValue == 0) allVocab else allVocab.filter { it.jlptLevel == rawVocabLevelValue }
            val filtered = base.filter { !isBadMeaning(it.meaningId) && !isBadMeaning(it.meaningEn) }
            val activePool = if (filtered.isNotEmpty()) filtered else if (base.isNotEmpty()) base else allVocab
            val sampled = StatisticalWeightEngine.sampleWeightedItems(activePool, targetQuestionCount) { item ->
                vocabStatsMap[AppDatabase.statKey("VOCAB", item.word)] ?: StatisticalWeightEngine.INITIAL_WEIGHT
            }
            // Lock ke in-memory store dan SessionStore
            PreTestSessionStore.setLockedVocab(category, submode, sampled)
            SessionStore.saveLockedItemIds(context, "VOCAB", submode, sampled.map { it.id.toString() })
            sampled
        }
    }

    // Load Contoh Kalimat untuk Kosakata Terkunci (1 contoh per vocab)
    var vocabSentenceMap by remember { mutableStateOf<Map<Int, VocabSentenceEntity>>(emptyMap()) }
    LaunchedEffect(sampledVocab) {
        if (sampledVocab.isNotEmpty()) {
            val ids = sampledVocab.map { it.id }
            val sentences = withContext(Dispatchers.IO) {
                database.vocabSentenceDao().getSentencesForVocabIdsSync(ids)
            }
            val grouped = sentences.groupBy { it.vocabId }.mapValues { entry ->
                entry.value.minByOrNull { it.orderIndex } ?: entry.value.first()
            }
            vocabSentenceMap = grouped
        }
    }

    val itemCount = if (category == "KANJI") sampledKanji.size else sampledVocab.size
    val isLoading = (category == "KANJI" && allKanji.isEmpty()) || (category == "VOCAB" && allVocab.isEmpty())

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Column {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text(
                                text = "Kisi-kisi Ujian",
                                fontWeight = FontWeight.Bold,
                                fontSize = 18.sp,
                                color = palette.textPrimary
                            )
                            Spacer(Modifier.width(8.dp))
                            Box(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(6.dp))
                                    .background(palette.surfaceVariant)
                                    .padding(horizontal = 7.dp, vertical = 2.dp)
                            ) {
                                Text(
                                    text = modeTitle,
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.SemiBold,
                                    color = palette.accent
                                )
                            }
                        }
                        Text(
                            text = levelSubtitle,
                            fontSize = 12.sp,
                            color = palette.textSecondary
                        )
                    }
                },
                navigationIcon = {
                    IconButton(
                        onClick = {
                            soundManager.playCardTap()
                            PreTestSessionStore.clear()
                            onBack()
                        }
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = "Kembali",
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
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
        ) {
            if (isLoading) {
                Box(
                    modifier = Modifier.fillMaxSize(),
                    contentAlignment = Alignment.Center
                ) {
                    CircularProgressIndicator(color = palette.accent)
                }
            } else {
                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(start = 14.dp, end = 14.dp, top = 8.dp, bottom = 96.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    // Header Banner Informasi
                    item {
                        Card(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(bottom = 4.dp),
                            shape = RoundedCornerShape(12.dp),
                            colors = CardDefaults.cardColors(containerColor = palette.surfaceVariant),
                            border = BorderStroke(1.dp, palette.outline.copy(alpha = 0.4f))
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 12.dp, vertical = 10.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(
                                    imageVector = if (category == "KANJI") Icons.Default.School else Icons.AutoMirrored.Filled.MenuBook,
                                    contentDescription = null,
                                    tint = palette.accent,
                                    modifier = Modifier.size(20.dp)
                                )
                                Spacer(Modifier.width(10.dp))
                                Text(
                                    text = "Pelajari $itemCount materi di bawah ini sebelum mulai. Soal ujian akan diambil persis dari daftar ini.",
                                    fontSize = 12.sp,
                                    lineHeight = 16.sp,
                                    color = palette.textPrimary
                                )
                            }
                        }
                    }

                    // Daftar Kartu Kanji
                    if (category == "KANJI") {
                        itemsIndexed(sampledKanji, key = { _, item -> item.kanji }) { index, kanji ->
                            val statKey = AppDatabase.statKey("KANJI", kanji.kanji)
                            val weight = kanjiStatsMap[statKey]
                            CompactKanjiPreviewCard(
                                index = index + 1,
                                kanji = kanji,
                                weight = weight
                            )
                        }
                    } else {
                        // Daftar Kartu Kosakata
                        itemsIndexed(sampledVocab, key = { _, item -> item.id }) { index, vocab ->
                            val statKey = AppDatabase.statKey("VOCAB", vocab.word)
                            val weight = vocabStatsMap[statKey]
                            val sentence = vocabSentenceMap[vocab.id]
                            CompactVocabPreviewCard(
                                index = index + 1,
                                vocab = vocab,
                                weight = weight,
                                sentence = sentence
                            )
                        }
                    }
                }

                // Sticky Bottom Bar dengan Tombol Mulai Tes
                Box(
                    modifier = Modifier
                        .align(Alignment.BottomCenter)
                        .fillMaxWidth()
                        .background(
                            Brush.verticalGradient(
                                colors = listOf(
                                    Color.Transparent,
                                    palette.background.copy(alpha = 0.92f),
                                    palette.background
                                )
                            )
                        )
                        .padding(horizontal = 16.dp, vertical = 12.dp)
                ) {
                    Button(
                        onClick = {
                            soundManager.playCardTap()
                            onStartTest()
                        },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(50.dp)
                            .bounce(),
                        shape = RoundedCornerShape(14.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = palette.accent,
                            contentColor = palette.onPrimary
                        )
                    ) {
                        Text(
                            text = "Mulai Tes ($itemCount Soal)",
                            fontSize = 15.sp,
                            fontWeight = FontWeight.Bold
                        )
                        Spacer(Modifier.width(8.dp))
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowForward,
                            contentDescription = null,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun CompactKanjiPreviewCard(
    index: Int,
    kanji: KanjiEntity,
    weight: Int?
) {
    val palette = LocalObenkyouPalette.current

    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(10.dp),
        colors = CardDefaults.cardColors(containerColor = palette.surface),
        border = BorderStroke(1.dp, palette.outline.copy(alpha = 0.35f))
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            // Nomor Urut
            Text(
                text = "#$index",
                fontSize = 11.sp,
                fontWeight = FontWeight.Bold,
                color = palette.textSecondary,
                modifier = Modifier.width(28.dp)
            )

            // Karakter Kanji
            Text(
                text = kanji.kanji,
                fontSize = 26.sp,
                fontWeight = FontWeight.Bold,
                color = palette.textPrimary,
                modifier = Modifier.width(38.dp)
            )

            Spacer(Modifier.width(8.dp))

            // Bacaan Onyomi/Kunyomi & Makna
            Column(modifier = Modifier.weight(1f)) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    if (kanji.onyomi.isNotBlank()) {
                        Text(
                            text = "On: ${kanji.onyomi}",
                            fontSize = 11.5.sp,
                            fontWeight = FontWeight.Medium,
                            color = palette.textSecondary,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                    if (kanji.kunyomi.isNotBlank()) {
                        Text(
                            text = "Kun: ${kanji.kunyomi}",
                            fontSize = 11.5.sp,
                            fontWeight = FontWeight.Medium,
                            color = palette.textSecondary,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
                val meaning = kanji.meaningId.ifBlank { kanji.meaningEn }
                Text(
                    text = meaning,
                    fontSize = 13.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = palette.textPrimary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }

            Spacer(Modifier.width(8.dp))

            // Badge Penguasaan
            MasteryStatusBadge(weight = weight)
        }
    }
}

@Composable
private fun CompactVocabPreviewCard(
    index: Int,
    vocab: VocabEntity,
    weight: Int?,
    sentence: VocabSentenceEntity?
) {
    val palette = LocalObenkyouPalette.current
    val meaning = formatStandardMeaning(vocab.meaningId.ifBlank { vocab.meaningEn })

    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(10.dp),
        colors = CardDefaults.cardColors(containerColor = palette.surface),
        border = BorderStroke(1.dp, palette.outline.copy(alpha = 0.35f))
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp, vertical = 8.dp)
        ) {
            // Baris Atas: Index, Kata Kanji/Kana, Romaji, Arti Singkat, Badge
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "#$index",
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold,
                    color = palette.textSecondary,
                    modifier = Modifier.width(28.dp)
                )

                Text(
                    text = vocab.word,
                    fontSize = 15.sp,
                    fontWeight = FontWeight.Bold,
                    color = palette.textPrimary
                )

                if (vocab.readingRomaji.isNotBlank() || (vocab.readingKana.isNotBlank() && vocab.readingKana != vocab.word)) {
                    val sub = if (vocab.readingRomaji.isNotBlank()) vocab.readingRomaji else vocab.readingKana
                    Spacer(Modifier.width(4.dp))
                    Text(
                        text = "[$sub]",
                        fontSize = 11.5.sp,
                        color = palette.textSecondary
                    )
                }

                Spacer(Modifier.width(6.dp))
                Text(
                    text = "•",
                    fontSize = 11.sp,
                    color = palette.textSecondary
                )
                Spacer(Modifier.width(6.dp))

                Text(
                    text = meaning,
                    fontSize = 12.5.sp,
                    fontWeight = FontWeight.Medium,
                    color = palette.textPrimary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.weight(1f)
                )

                Spacer(Modifier.width(6.dp))

                MasteryStatusBadge(weight = weight)
            }

            // Contoh Kalimat Kamus dengan Highlight Sesuai Tema
            if (sentence != null && sentence.sentenceJa.isNotBlank()) {
                Spacer(Modifier.height(5.dp))
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(6.dp))
                        .background(palette.surfaceVariant.copy(alpha = 0.6f))
                        .padding(horizontal = 8.dp, vertical = 5.dp)
                ) {
                    Column {
                        FuriganaText(
                            text = sentence.sentenceJa,
                            targetWord = vocab.word,
                            readingKana = vocab.readingKana,
                            baseFontSize = 13.sp,
                            furiganaFontSize = 7.5.sp,
                            baseColor = palette.textPrimary,
                            targetColor = palette.accent,
                            furiganaColor = palette.textSecondary,
                            verticalSpacing = 0.dp
                        )
                        if (sentence.translationId.isNotBlank()) {
                            Spacer(Modifier.height(2.dp))
                            Text(
                                text = "\"${sentence.translationId}\"",
                                fontSize = 11.5.sp,
                                fontStyle = FontStyle.Italic,
                                color = palette.textSecondary,
                                maxLines = 2,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun MasteryStatusBadge(weight: Int?) {
    val palette = LocalObenkyouPalette.current
    val (label, color) = when {
        weight == null || weight == 100 -> "Belum" to palette.masteryEmpty
        weight < 20 -> "Mahir" to palette.masteryMastered
        weight < 50 -> "Lancar" to palette.masteryGood
        weight < 80 -> "Review" to palette.masteryReview
        else -> "Sulit" to palette.masteryHard
    }

    Box(
        modifier = Modifier
            .clip(RoundedCornerShape(6.dp))
            .background(color.copy(alpha = 0.15f))
            .padding(horizontal = 6.dp, vertical = 2.dp)
    ) {
        Text(
            text = label,
            fontSize = 10.sp,
            fontWeight = FontWeight.Bold,
            color = color
        )
    }
}
