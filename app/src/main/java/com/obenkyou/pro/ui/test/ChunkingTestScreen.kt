package com.obenkyou.pro.ui.test

import android.view.WindowManager
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Cancel
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Translate
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import androidx.compose.ui.window.DialogWindowProvider
import androidx.core.view.WindowCompat
import com.obenkyou.pro.ObenkyouApp
import com.obenkyou.pro.data.AppDatabase
import com.obenkyou.pro.domain.engine.ChunkingSessionEngine
import com.obenkyou.pro.domain.engine.DetectedGrammarPattern
import com.obenkyou.pro.domain.engine.GeminiSenseiService
import com.obenkyou.pro.domain.engine.GrammaticalRole
import com.obenkyou.pro.domain.engine.KanaRomajiConverter
import com.obenkyou.pro.domain.engine.SegmentedSentence
import com.obenkyou.pro.domain.engine.SentenceChunk
import com.obenkyou.pro.ui.animations.AttentionAnimation
import com.obenkyou.pro.ui.animations.EntranceAnimation
import com.obenkyou.pro.ui.animations.attention
import com.obenkyou.pro.ui.animations.entrance
import com.obenkyou.pro.ui.components.AssemblyZone
import com.obenkyou.pro.ui.components.ConfettiParticleBurst
import com.obenkyou.pro.ui.components.FloatingScorePopup
import com.obenkyou.pro.ui.components.LegoTile
import com.obenkyou.pro.ui.components.QuizTopBar
import com.obenkyou.pro.ui.components.TileBank
import com.obenkyou.pro.ui.components.bounceClick
import com.obenkyou.pro.ui.components.parseKyobenAnswer
import com.obenkyou.pro.ui.theme.AiPurple
import com.obenkyou.pro.ui.theme.AiPurpleBorder
import com.obenkyou.pro.ui.theme.AiPurpleDeep
import com.obenkyou.pro.ui.theme.AiPurpleSoft
import com.obenkyou.pro.ui.theme.LocalObenkyouPalette
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

/**
 * Layar Utama Mode Latihan Kumi-tate (組み立て - Sentence Assembly).
 * Melatih perakitan kalimat aktif menggunakan Lego 3D berwarna berdasarkan peran gramatikal.
 */
@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun ChunkingTestScreen(
    database: AppDatabase,
    jlptLevel: Int = 0,
    onBack: () -> Unit
) {
    val context = LocalContext.current
    val palette = LocalObenkyouPalette.current
    val scope = rememberCoroutineScope()
    val soundManager = remember { ObenkyouApp.instance.soundEffectManager }
    val haptic = LocalHapticFeedback.current

    var inspectingChunk by remember { mutableStateOf<SentenceChunk?>(null) }
    val handleChunkLongClick: (SentenceChunk) -> Unit = { chunk ->
        haptic.performHapticFeedback(HapticFeedbackType.LongPress)
        soundManager.playCardTap()
        inspectingChunk = chunk
    }

    var isLoading by remember { mutableStateOf(true) }
    var sessions by remember { mutableStateOf<List<SegmentedSentence>>(emptyList()) }
    var currentIndex by remember { mutableIntStateOf(0) }
    var score by remember { mutableIntStateOf(0) }
    var errors by remember { mutableIntStateOf(0) }
    var streak by remember { mutableIntStateOf(0) }
    var useKanji by remember { mutableStateOf(true) }
    val scrollState = rememberScrollState()

    LaunchedEffect(currentIndex) {
        scrollState.scrollTo(0)
    }

    val assembledChunks = remember { mutableStateListOf<SentenceChunk>() }
    val availableChunks = remember { mutableStateListOf<SentenceChunk>() }

    var isAnswerChecked by remember { mutableStateOf(false) }
    var isCorrect by remember { mutableStateOf(false) }
    var isCorrectRevealed by remember { mutableStateOf(false) }
    var assemblyAnimationKey by remember { mutableIntStateOf(0) }
    var tileBankAnimationKey by remember { mutableIntStateOf(0) }
    var isTileBankStaggered by remember { mutableStateOf(false) }
    var showColorGuideDialog by remember { mutableStateOf(false) }
    var showConfetti by remember { mutableStateOf(false) }
    var floatingScoreText by remember { mutableStateOf("") }
    var showKyobenModal by remember { mutableStateOf(false) }

    LaunchedEffect(isAnswerChecked, isCorrectRevealed) {
        if (isAnswerChecked || isCorrectRevealed) {
            delay(150)
            scrollState.animateScrollTo(scrollState.maxValue)
        }
    }

    // Auto-reset ephemeral feedback flags so animations don't fire on every recomposition
    LaunchedEffect(showConfetti) {
        if (showConfetti) {
            delay(2000)
            showConfetti = false
        }
    }
    LaunchedEffect(floatingScoreText) {
        if (floatingScoreText.isNotEmpty()) {
            delay(1500)
            floatingScoreText = ""
        }
    }
    var isSessionFinished by remember { mutableStateOf(false) }
    val trainedPatterns = remember { mutableStateListOf<Pair<DetectedGrammarPattern, Int>>() }

    // Inisialisasi sesi kalimat
    fun loadSessionData() {
        isLoading = true
        scope.launch {
            val list = ChunkingSessionEngine.createSession(database, jlptLevel, targetCount = 8)
            sessions = list
            currentIndex = 0
            score = 0
            errors = 0
            streak = 0
            isSessionFinished = false
            trainedPatterns.clear()
            isAnswerChecked = false
            isCorrect = false
            isCorrectRevealed = false
            showKyobenModal = false
            assemblyAnimationKey = 0
            tileBankAnimationKey = 0
            isTileBankStaggered = false

            if (list.isNotEmpty()) {
                val first = list[0]
                assembledChunks.clear()
                availableChunks.clear()
                availableChunks.addAll(first.chunks.shuffled())
            }
            isLoading = false
        }
    }

    LaunchedEffect(jlptLevel) {
        loadSessionData()
    }

    // Ganti pertanyaan saat index berubah
    fun setupQuestion(index: Int) {
        if (index in sessions.indices) {
            val sentence = sessions[index]
            assembledChunks.clear()
            availableChunks.clear()
            availableChunks.addAll(sentence.chunks.shuffled())
            isAnswerChecked = false
            isCorrect = false
            isCorrectRevealed = false
            showKyobenModal = false
            assemblyAnimationKey = 0
            tileBankAnimationKey = 0
            isTileBankStaggered = false
            showConfetti = false
        } else if (sessions.isNotEmpty() && index >= sessions.size) {
            isSessionFinished = true
            soundManager.playVictoryFanfare()
        }
    }

    if (isSessionFinished) {
        ChunkingResultScreen(
            score = score,
            errors = errors,
            totalQuestions = sessions.size,
            trainedPatterns = trainedPatterns.distinctBy { it.first.id },
            onRestart = { loadSessionData() },
            onFinish = onBack
        )
        return
    }

    val currentSentence = sessions.getOrNull(currentIndex)

    Box(modifier = Modifier.fillMaxSize()) {
        if (showConfetti) {
            ConfettiParticleBurst(trigger = true)
        }

        if (floatingScoreText.isNotEmpty()) {
            FloatingScorePopup(
                text = floatingScoreText,
                trigger = true,
                modifier = Modifier.align(Alignment.Center)
            )
        }

        // Modal Intip Bacaan & Romaji (Tap & Hold)
        inspectingChunk?.let { chunk ->
            Dialog(onDismissRequest = { inspectingChunk = null }) {
                Surface(
                    shape = RoundedCornerShape(20.dp),
                    color = palette.surface,
                    shadowElevation = 16.dp,
                    border = BorderStroke(1.5.dp, chunk.role.color),
                    modifier = Modifier.fillMaxWidth(0.92f)
                ) {
                    Column(
                        modifier = Modifier.padding(20.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        // Badge Peran Sintaksis
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(6.dp))
                                .background(chunk.role.color.copy(alpha = 0.15f))
                                .padding(horizontal = 10.dp, vertical = 4.dp)
                        ) {
                            Text(
                                text = chunk.role.roleName,
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold,
                                color = chunk.role.color
                            )
                        }

                        Spacer(modifier = Modifier.height(12.dp))

                        // Aksara Kanji
                        Text(
                            text = chunk.textKanji.ifBlank { chunk.textKana },
                            fontSize = 28.sp,
                            fontWeight = FontWeight.Bold,
                            color = palette.textPrimary
                        )

                        Spacer(modifier = Modifier.height(4.dp))

                        // Cara Baca Kana
                        Text(
                            text = chunk.textKana,
                            fontSize = 16.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = palette.primary
                        )

                        // Romaji
                        val romaji = KanaRomajiConverter.toRomaji(chunk.textKana)
                        if (romaji.isNotBlank()) {
                            Spacer(modifier = Modifier.height(2.dp))
                            Text(
                                text = romaji,
                                fontSize = 13.sp,
                                color = palette.textSecondary
                            )
                        }

                        // Arti Hint Balok (Vocabulary / Phrase Meaning)
                        if (chunk.meaningHint.isNotBlank()) {
                            Spacer(modifier = Modifier.height(14.dp))
                            Surface(
                                shape = RoundedCornerShape(10.dp),
                                color = palette.surfaceVariant.copy(alpha = 0.5f),
                                border = BorderStroke(1.dp, palette.outline.copy(alpha = 0.5f)),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.Info,
                                        contentDescription = null,
                                        tint = palette.primary,
                                        modifier = Modifier.size(18.dp)
                                    )
                                    Spacer(modifier = Modifier.width(10.dp))
                                    Column {
                                        Text(
                                            text = "Arti Balok:",
                                            fontSize = 11.sp,
                                            fontWeight = FontWeight.Bold,
                                            color = palette.primary
                                        )
                                        Text(
                                            text = chunk.meaningHint,
                                            fontSize = 13.5.sp,
                                            fontWeight = FontWeight.Medium,
                                            color = palette.textPrimary,
                                            lineHeight = 18.sp
                                        )
                                    }
                                }
                            }
                        }

                        Spacer(modifier = Modifier.height(16.dp))

                        Button(
                            onClick = { inspectingChunk = null },
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(44.dp),
                            shape = RoundedCornerShape(12.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = palette.primary)
                        ) {
                            Text("Tutup", fontWeight = FontWeight.Bold, color = Color.White)
                        }
                    }
                }
            }
        }

        // Modal Penjelasan Langsung Kyoben-sensei (Bedah Struktur & Partikel)
        if (showKyobenModal && currentSentence != null) {
            KumitateKyobenExplanationModal(
                sentence = currentSentence,
                onDismiss = { showKyobenModal = false }
            )
        }

        // Modal Panduan Kode Warna Balok (Kumi-tate)
        if (showColorGuideDialog) {
            Dialog(onDismissRequest = { showColorGuideDialog = false }) {
                Surface(
                    shape = RoundedCornerShape(20.dp),
                    color = palette.surface,
                    shadowElevation = 16.dp,
                    border = BorderStroke(1.dp, palette.outline.copy(alpha = 0.4f)),
                    modifier = Modifier.fillMaxWidth(0.95f)
                ) {
                    Column(
                        modifier = Modifier
                            .padding(20.dp)
                            .verticalScroll(rememberScrollState()),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(
                                    imageVector = Icons.Default.Info,
                                    contentDescription = null,
                                    tint = palette.primary,
                                    modifier = Modifier.size(20.dp)
                                )
                                Spacer(modifier = Modifier.width(8.dp))
                                Text(
                                    text = "Panduan Warna Balok",
                                    fontSize = 16.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = palette.textPrimary
                                )
                            }
                            IconButton(
                                onClick = { showColorGuideDialog = false },
                                modifier = Modifier.size(28.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Close,
                                    contentDescription = "Tutup",
                                    tint = palette.textSecondary,
                                    modifier = Modifier.size(18.dp)
                                )
                            }
                        }

                        Spacer(modifier = Modifier.height(6.dp))
                        Text(
                            text = "Setiap balok diwarnai berdasarkan peran sintaksisnya dalam susunan kalimat Jepang:",
                            fontSize = 12.sp,
                            color = palette.textSecondary,
                            modifier = Modifier.fillMaxWidth()
                        )

                        Spacer(modifier = Modifier.height(14.dp))

                        val roles = listOf(
                            Triple(GrammaticalRole.TIME_PLACE, "Waktu & Tempat", "Contoh: 昨日、街で、東京へ"),
                            Triple(GrammaticalRole.TOPIC_SUBJECT, "Topik & Subjek", "Contoh: 先生は、私が、天気が"),
                            Triple(GrammaticalRole.OBJECT_NOUN, "Objek & Frasa Benda", "Contoh: 本を、ご飯を、青いカバン"),
                            Triple(GrammaticalRole.PREDICATE_VERB, "Predikat & Kata Kerja", "Contoh: 食べます、会いました、行きます"),
                            Triple(GrammaticalRole.CONJUNCTIVE, "Konektif & Alasan", "Contoh: だから、ので、〜てから")
                        )

                        roles.forEach { (role, title, sample) ->
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(vertical = 4.dp)
                                    .clip(RoundedCornerShape(10.dp))
                                    .background(role.color.copy(alpha = 0.08f))
                                    .border(1.dp, role.color.copy(alpha = 0.35f), RoundedCornerShape(10.dp))
                                    .padding(horizontal = 12.dp, vertical = 8.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(14.dp)
                                        .clip(CircleShape)
                                        .background(role.color)
                                )
                                Spacer(modifier = Modifier.width(10.dp))
                                Column {
                                    Text(
                                        text = title,
                                        fontSize = 13.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = role.color
                                    )
                                    Text(
                                        text = sample,
                                        fontSize = 11.sp,
                                        color = palette.textSecondary
                                    )
                                }
                            }
                        }

                        Spacer(modifier = Modifier.height(16.dp))

                        Button(
                            onClick = { showColorGuideDialog = false },
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(44.dp),
                            shape = RoundedCornerShape(12.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = palette.primary)
                        ) {
                            Text("Mengerti", fontWeight = FontWeight.Bold, color = Color.White)
                        }
                    }
                }
            }
        }

        Scaffold(
            topBar = {
                    val levelTag = when (jlptLevel) {
                        0 -> "Semua"
                        10 -> "Daily Convo"
                        20 -> "Business Convo"
                        else -> "JLPT N$jlptLevel"
                    }
                    QuizTopBar(
                        title = "Kumi-tate (組み立て)",
                        subtitle = "Latihan Rakit Kalimat • $levelTag",
                    score = score,
                    errors = errors,
                    currentIndex = currentIndex + 1,
                    totalQuestions = sessions.size.coerceAtLeast(1),
                    onBack = onBack,
                    streak = streak
                )
            }
        ) { padding ->
            if (isLoading) {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(padding),
                    contentAlignment = Alignment.Center
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        CircularProgressIndicator(color = palette.primary)
                        Spacer(modifier = Modifier.height(14.dp))
                        Text(
                            text = "Menyiapkan potongan kalimat cerdas...",
                            fontSize = 14.sp,
                            color = palette.textSecondary
                        )
                    }
                }
            } else if (currentSentence == null) {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(padding),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = "Belum ada kalimat untuk level ini.",
                        fontSize = 15.sp,
                        color = palette.textSecondary
                    )
                }
            } else {
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(padding)
                        .verticalScroll(scrollState)
                        .padding(16.dp)
                ) {
                    // Kartu Konteks & Arti Kalimat
                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .entrance(EntranceAnimation.FADE_IN_DOWN, durationMillis = 350),
                        shape = RoundedCornerShape(16.dp),
                        colors = CardDefaults.cardColors(containerColor = palette.surface),
                        border = BorderStroke(1.dp, palette.outline.copy(alpha = 0.5f))
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 14.dp, vertical = 12.dp)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.Top
                            ) {
                                // Tag Situasi Fleksibel
                                if (currentSentence.situation.isNotBlank()) {
                                    Box(
                                        modifier = Modifier
                                            .weight(1f, fill = false)
                                            .clip(RoundedCornerShape(6.dp))
                                            .background(palette.primary.copy(alpha = 0.10f))
                                            .padding(horizontal = 8.dp, vertical = 3.dp)
                                    ) {
                                        Text(
                                            text = currentSentence.situation,
                                            fontSize = 11.sp,
                                            fontWeight = FontWeight.SemiBold,
                                            color = palette.primary,
                                            lineHeight = 15.sp
                                        )
                                    }
                                } else {
                                    Spacer(modifier = Modifier.width(1.dp))
                                }

                                Spacer(modifier = Modifier.width(8.dp))

                                // Tombol Toggle Aksara Kana / Kanji
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(8.dp))
                                        .background(palette.outline.copy(alpha = 0.15f))
                                        .clickable {
                                            soundManager.playCardTap()
                                            useKanji = !useKanji
                                        }
                                        .padding(horizontal = 8.dp, vertical = 4.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.Translate,
                                        contentDescription = "Ganti Aksara",
                                        tint = palette.textSecondary,
                                        modifier = Modifier.size(13.dp)
                                    )
                                    Spacer(modifier = Modifier.width(4.dp))
                                    Text(
                                        text = if (useKanji) "Kanji" else "Kana",
                                        fontSize = 11.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = palette.textSecondary
                                    )
                                }
                            }

                            Spacer(modifier = Modifier.height(8.dp))

                            Text(
                                text = currentSentence.translationId,
                                fontSize = 15.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = palette.textPrimary,
                                lineHeight = 21.sp
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(14.dp))

                    // Zona Perakitan (Assembly Zone)
                    AssemblyZone(
                        assembledChunks = assembledChunks,
                        totalExpectedChunks = currentSentence.chunks.size,
                        onRemoveChunk = { chunk ->
                            if (!isAnswerChecked) {
                                soundManager.playCardTap()
                                assembledChunks.remove(chunk)
                                availableChunks.add(chunk)
                            }
                        },
                        onClearAll = {
                            if (!isAnswerChecked) {
                                soundManager.playCardTap()
                                availableChunks.addAll(assembledChunks)
                                assembledChunks.clear()
                            }
                        },
                        useKanji = useKanji,
                        isCompleted = isAnswerChecked && (isCorrect || isCorrectRevealed),
                        isError = isAnswerChecked && !isCorrect && !isCorrectRevealed,
                        animationKey = assemblyAnimationKey,
                        staggerDelay = isCorrectRevealed,
                        onChunkLongClick = handleChunkLongClick,
                        modifier = Modifier.attention(
                            trigger = isAnswerChecked && !isCorrect && !isCorrectRevealed,
                            animation = AttentionAnimation.SHAKE
                        )
                    )

                    Spacer(modifier = Modifier.height(14.dp))

                    // Bank Pilihan Potongan Lego (Tile Bank) jika belum diperiksa
                    if (!isAnswerChecked) {
                        TileBank(
                            availableChunks = availableChunks,
                            useKanji = useKanji,
                            isEnabled = !isAnswerChecked,
                            animationKey = tileBankAnimationKey,
                            staggerDelay = isTileBankStaggered,
                            onOpenColorGuide = { showColorGuideDialog = true },
                            onChunkLongClick = handleChunkLongClick,
                            onSelectChunk = { chunk ->
                                soundManager.playCardTap()
                                availableChunks.remove(chunk)
                                assembledChunks.add(chunk)
                            }
                        )

                        Spacer(modifier = Modifier.height(14.dp))

                        // Tombol Periksa Tepat di Bawah Tile Bank
                        val isAllPlaced = assembledChunks.size == currentSentence.chunks.size
                        Button(
                            onClick = {
                                soundManager.playCardTap()

                                val correctOrder = currentSentence.chunks.map { it.id }
                                val userOrder = assembledChunks.map { it.id }
                                val matches = correctOrder == userOrder

                                isAnswerChecked = true
                                isCorrect = matches
                                isCorrectRevealed = false

                                scope.launch {
                                    val pattern = currentSentence.detectedPattern
                                    if (pattern != null) {
                                        val res = database.recordAnswer("KUMITATE", pattern.id, matches)
                                        trainedPatterns.add(pattern to res.newWeight)
                                    }
                                }

                                if (matches) {
                                    score++
                                    streak++
                                    soundManager.playCorrectChime(streak)
                                    showConfetti = true
                                    floatingScoreText = "+10 XP"
                                } else {
                                    errors++
                                    streak = 0
                                    soundManager.playWrongThud()
                                }
                            },
                            enabled = isAllPlaced,
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(52.dp)
                                .bounceClick(scaleDown = 0.96f, enabled = isAllPlaced) { },
                            shape = RoundedCornerShape(14.dp),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = palette.primary,
                                disabledContainerColor = palette.primary.copy(alpha = 0.35f)
                            )
                        ) {
                            Text(
                                text = if (isAllPlaced) "Periksa Susunan" else "Pasang Semua Potongan (${assembledChunks.size}/${currentSentence.chunks.size})",
                                fontSize = 15.sp,
                                fontWeight = FontWeight.Bold,
                                color = Color.White
                            )
                        }
                    } else {
                        // KETIKA SUDAH DIPERIKSA: IN-PLACE FEEDBACK DI MAIN SCREEN
                        if (!isCorrect && !isCorrectRevealed) {
                            // Banner Urutan Belum Tepat + Tombol Tampilkan Jawaban Benar
                            Card(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .entrance(EntranceAnimation.BOUNCE_IN_UP, durationMillis = 300),
                                shape = RoundedCornerShape(14.dp),
                                colors = CardDefaults.cardColors(containerColor = palette.surface),
                                border = BorderStroke(1.dp, Color(0xFFD32F2F).copy(alpha = 0.35f))
                            ) {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(horizontal = 14.dp, vertical = 10.dp),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        modifier = Modifier.weight(1f)
                                    ) {
                                        Icon(
                                            imageVector = Icons.Default.Cancel,
                                            contentDescription = null,
                                            tint = Color(0xFFD32F2F),
                                            modifier = Modifier.size(18.dp)
                                        )
                                        Spacer(modifier = Modifier.width(6.dp))
                                        Text(
                                            text = "Urutan belum tepat",
                                            fontSize = 13.sp,
                                            fontWeight = FontWeight.Bold,
                                            color = Color(0xFFD32F2F)
                                        )
                                    }

                                    Button(
                                        onClick = {
                                            haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                                            soundManager.playCorrectChime(1)
                                            assembledChunks.clear()
                                            assembledChunks.addAll(currentSentence.chunks)
                                            availableChunks.clear()
                                            isCorrectRevealed = true
                                            assemblyAnimationKey++
                                        },
                                        shape = RoundedCornerShape(10.dp),
                                        colors = ButtonDefaults.buttonColors(containerColor = palette.primary),
                                        modifier = Modifier.bounceClick(scaleDown = 0.95f) { }
                                    ) {
                                        Icon(
                                            imageVector = Icons.Default.AutoAwesome,
                                            contentDescription = null,
                                            tint = Color.White,
                                            modifier = Modifier.size(16.dp)
                                        )
                                        Spacer(modifier = Modifier.width(6.dp))
                                        Text(
                                            text = "Tampilkan Jawaban",
                                            fontSize = 12.sp,
                                            fontWeight = FontWeight.Bold,
                                            color = Color.White
                                        )
                                    }
                                }
                            }

                            Spacer(modifier = Modifier.height(14.dp))

                            // Tombol Aksi: Coba Lagi / Lanjut
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                OutlinedButton(
                                    onClick = {
                                        soundManager.playCardTap()
                                        assembledChunks.clear()
                                        availableChunks.clear()
                                        availableChunks.addAll(currentSentence.chunks.shuffled())
                                        isAnswerChecked = false
                                        isCorrect = false
                                        isCorrectRevealed = false
                                        tileBankAnimationKey++
                                        isTileBankStaggered = true
                                    },
                                    modifier = Modifier
                                        .weight(1f)
                                        .height(50.dp)
                                        .bounceClick(scaleDown = 0.95f) { },
                                    shape = RoundedCornerShape(12.dp),
                                    border = BorderStroke(1.dp, palette.primary)
                                ) {
                                    Icon(imageVector = Icons.Default.Refresh, contentDescription = null, tint = palette.primary, modifier = Modifier.size(16.dp))
                                    Spacer(modifier = Modifier.width(4.dp))
                                    Text("Coba Lagi", color = palette.primary, fontWeight = FontWeight.Bold, fontSize = 14.sp)
                                }

                                Button(
                                    onClick = {
                                        soundManager.playCardTap()
                                        currentIndex++
                                        setupQuestion(currentIndex)
                                    },
                                    modifier = Modifier
                                        .weight(1f)
                                        .height(50.dp)
                                        .bounceClick(scaleDown = 0.95f) { },
                                    shape = RoundedCornerShape(12.dp),
                                    colors = ButtonDefaults.buttonColors(containerColor = palette.primary)
                                ) {
                                    Text(
                                        text = if (currentIndex + 1 >= sessions.size) "Selesai" else "Lanjut",
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 14.sp,
                                        color = Color.White
                                    )
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Icon(imageVector = Icons.AutoMirrored.Filled.ArrowForward, contentDescription = null, tint = Color.White, modifier = Modifier.size(16.dp))
                                }
                            }
                        } else {
                            // JAWABAN BENAR ATAU KUNCI JAWABAN SUDAH DITAMPILKAN
                            Card(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .entrance(EntranceAnimation.BOUNCE_IN_UP, durationMillis = 350),
                                shape = RoundedCornerShape(14.dp),
                                colors = CardDefaults.cardColors(containerColor = palette.surface),
                                border = BorderStroke(
                                    1.dp,
                                    if (isCorrect) Color(0xFF2E7D32).copy(alpha = 0.4f) else palette.primary.copy(alpha = 0.4f)
                                )
                            ) {
                                Column(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(14.dp)
                                ) {
                                    // Status Baris Atas
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Row(verticalAlignment = Alignment.CenterVertically) {
                                            Icon(
                                                imageVector = if (isCorrect) Icons.Default.CheckCircle else Icons.Default.AutoAwesome,
                                                contentDescription = null,
                                                tint = if (isCorrect) Color(0xFF2E7D32) else palette.primary,
                                                modifier = Modifier.size(18.dp)
                                            )
                                            Spacer(modifier = Modifier.width(6.dp))
                                            Text(
                                                text = if (isCorrect) "Susunan Tepat!" else "Susunan Telah Diperbaiki",
                                                fontWeight = FontWeight.Bold,
                                                fontSize = 14.sp,
                                                color = if (isCorrect) Color(0xFF2E7D32) else palette.primary
                                            )
                                        }

                                        if (isCorrect) {
                                            Box(
                                                modifier = Modifier
                                                    .clip(RoundedCornerShape(6.dp))
                                                    .background(Color(0xFF2E7D32).copy(alpha = 0.15f))
                                                    .padding(horizontal = 8.dp, vertical = 3.dp)
                                            ) {
                                                Text(
                                                    text = "+10 XP",
                                                    fontWeight = FontWeight.ExtraBold,
                                                    fontSize = 11.sp,
                                                    color = Color(0xFF2E7D32)
                                                )
                                            }
                                        }
                                    }

                                    // Pola Tata Bahasa Terkait
                                    currentSentence.detectedPattern?.let { pattern ->
                                        Spacer(modifier = Modifier.height(10.dp))
                                        Box(
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .clip(RoundedCornerShape(8.dp))
                                                .background(palette.primary.copy(alpha = 0.08f))
                                                .border(0.5.dp, palette.primary.copy(alpha = 0.25f), RoundedCornerShape(8.dp))
                                                .padding(horizontal = 10.dp, vertical = 6.dp)
                                        ) {
                                            Column {
                                                Text(
                                                    text = "Pola: ${pattern.title} (${pattern.formula})",
                                                    fontSize = 12.sp,
                                                    fontWeight = FontWeight.Bold,
                                                    color = palette.primary
                                                )
                                                if (pattern.explanation.isNotBlank()) {
                                                    Spacer(modifier = Modifier.height(2.dp))
                                                    Text(
                                                        text = pattern.explanation,
                                                        fontSize = 11.sp,
                                                        color = palette.textSecondary,
                                                        maxLines = 2,
                                                        lineHeight = 15.sp
                                                    )
                                                }
                                            }
                                        }
                                    }
                                }
                            }

                            Spacer(modifier = Modifier.height(14.dp))

                            // Tombol Aksi Bawah
                            if (isCorrectRevealed) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                                ) {
                                    OutlinedButton(
                                        onClick = {
                                            soundManager.playCardTap()
                                            assembledChunks.clear()
                                            availableChunks.clear()
                                            availableChunks.addAll(currentSentence.chunks.shuffled())
                                            isAnswerChecked = false
                                            isCorrect = false
                                            isCorrectRevealed = false
                                            tileBankAnimationKey++
                                            isTileBankStaggered = true
                                        },
                                        modifier = Modifier
                                            .weight(1f)
                                            .height(50.dp)
                                            .bounceClick(scaleDown = 0.95f) { },
                                        shape = RoundedCornerShape(12.dp),
                                        border = BorderStroke(1.dp, palette.primary)
                                    ) {
                                        Icon(imageVector = Icons.Default.Refresh, contentDescription = null, tint = palette.primary, modifier = Modifier.size(16.dp))
                                        Spacer(modifier = Modifier.width(4.dp))
                                        Text("Coba Lagi", color = palette.primary, fontWeight = FontWeight.Bold, fontSize = 14.sp)
                                    }

                                    Button(
                                        onClick = {
                                            soundManager.playCardTap()
                                            currentIndex++
                                            setupQuestion(currentIndex)
                                        },
                                        modifier = Modifier
                                            .weight(1f)
                                            .height(50.dp)
                                            .bounceClick(scaleDown = 0.95f) { },
                                        shape = RoundedCornerShape(12.dp),
                                        colors = ButtonDefaults.buttonColors(containerColor = palette.primary)
                                    ) {
                                        Text(
                                            text = if (currentIndex + 1 >= sessions.size) "Selesai" else "Lanjut",
                                            fontWeight = FontWeight.Bold,
                                            fontSize = 14.sp,
                                            color = Color.White
                                        )
                                        Spacer(modifier = Modifier.width(6.dp))
                                        Icon(imageVector = Icons.AutoMirrored.Filled.ArrowForward, contentDescription = null, tint = Color.White, modifier = Modifier.size(16.dp))
                                    }
                                }
                            } else {
                                Button(
                                    onClick = {
                                        soundManager.playCardTap()
                                        currentIndex++
                                        setupQuestion(currentIndex)
                                    },
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(50.dp)
                                        .bounceClick(scaleDown = 0.96f) { },
                                    shape = RoundedCornerShape(12.dp),
                                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF2E7D32))
                                ) {
                                    Text(
                                        text = if (currentIndex + 1 >= sessions.size) "Selesai" else "Lanjut",
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 15.sp,
                                        color = Color.White
                                    )
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Icon(imageVector = Icons.AutoMirrored.Filled.ArrowForward, contentDescription = null, tint = Color.White, modifier = Modifier.size(18.dp))
                                }
                            }

                            Spacer(modifier = Modifier.height(10.dp))

                            // Tombol Minta Penjelasan Langsung ke Kyoben-sensei (Tanpa Opsi, Langsung Bedah Struktur & Partikel)
                            OutlinedButton(
                                onClick = {
                                    soundManager.playCardTap()
                                    showKyobenModal = true
                                },
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(48.dp)
                                    .bounceClick(scaleDown = 0.96f) { },
                                shape = RoundedCornerShape(12.dp),
                                border = BorderStroke(1.2.dp, AiPurple),
                                colors = ButtonDefaults.outlinedButtonColors(
                                    contentColor = AiPurple
                                )
                            ) {
                                Icon(
                                    imageVector = Icons.Default.AutoAwesome,
                                    contentDescription = null,
                                    tint = AiPurple,
                                    modifier = Modifier.size(18.dp)
                                )
                                Spacer(modifier = Modifier.width(8.dp))
                                Text(
                                    text = "Tanya Penjelasan ke Kyoben-sensei",
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 14.sp,
                                    color = AiPurple
                                )
                            }
                        }
                    }

                    Spacer(modifier = Modifier.navigationBarsPadding().height(24.dp))
                }
            }
        }
    }
}

/**
 * Modal Penjelasan Langsung Kyoben-sensei untuk sesi Kumi-tate (組み立て).
 * Tanpa pilihan pertanyaan apa pun, langsung membedah arti kalimat,
 * alasan urutan sintaksis balok (SOV), dan fungsi partikel penghubungnya.
 */
@OptIn(ExperimentalLayoutApi::class)
@Composable
fun KumitateKyobenExplanationModal(
    sentence: SegmentedSentence,
    onDismiss: () -> Unit
) {
    val palette = LocalObenkyouPalette.current
    var isLoading by remember { mutableStateOf(true) }
    var explanationText by remember { mutableStateOf("") }
    var isOffline by remember { mutableStateOf(false) }

    val contextItem = sentence.cleanSentenceJa
    val chunksSummary = sentence.chunks.joinToString(" + ") { chunk ->
        "${chunk.textKanji.ifBlank { chunk.textKana }} (${chunk.role.roleName})"
    }
    val contextDetail = buildString {
        append("Arti Kalimat: ${sentence.translationId}\n")
        append("Susunan Balok: $chunksSummary\n")
        if (sentence.detectedPattern != null) {
            append("Pola Tata Bahasa: ${sentence.detectedPattern.title} (${sentence.detectedPattern.formula}) - ${sentence.detectedPattern.explanation}")
        }
    }

    LaunchedEffect(sentence.id) {
        isLoading = true
        val reply = GeminiSenseiService.askSensei(
            contextItem = contextItem,
            questionPrompt = "Jelaskan struktur kalimat, alasan urutan balok, peran partikel, dan artinya secara lengkap.",
            contextType = "KUMITATE",
            contextDetail = contextDetail
        )
        explanationText = reply.text
        isOffline = reply.fromOfflineTemplate
        isLoading = false
    }

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(
            usePlatformDefaultWidth = false,
            dismissOnBackPress = true,
            dismissOnClickOutside = true
        )
    ) {
        val view = LocalView.current
        SideEffect {
            val window = (view.parent as? DialogWindowProvider)?.window
            if (window != null) {
                window.setLayout(WindowManager.LayoutParams.MATCH_PARENT, WindowManager.LayoutParams.MATCH_PARENT)
                window.setFlags(
                    WindowManager.LayoutParams.FLAG_LAYOUT_NO_LIMITS,
                    WindowManager.LayoutParams.FLAG_LAYOUT_NO_LIMITS
                )
                WindowCompat.setDecorFitsSystemWindows(window, false)
            }
        }

        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(Color.Black.copy(alpha = 0.55f))
                .clickable(
                    interactionSource = remember { MutableInteractionSource() },
                    indication = null,
                    onClick = onDismiss
                ),
            contentAlignment = Alignment.BottomCenter
        ) {
            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .fillMaxHeight(0.88f)
                    .entrance(EntranceAnimation.SLIDE_IN_UP, durationMillis = 280)
                    .clickable(
                        interactionSource = remember { MutableInteractionSource() },
                        indication = null,
                        onClick = {} // Konsumsi klik agar tidak menembus latar belakang
                    ),
                shape = RoundedCornerShape(topStart = 24.dp, topEnd = 24.dp),
                color = palette.surface,
                shadowElevation = 16.dp
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .navigationBarsPadding()
                ) {
                    // Garis Kapsul Pill Handle
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(top = 10.dp, bottom = 6.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Box(
                            modifier = Modifier
                                .width(36.dp)
                                .height(4.dp)
                                .clip(RoundedCornerShape(2.dp))
                                .background(palette.outline.copy(alpha = 0.35f))
                        )
                    }

                    // Top Bar Header Modal
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 20.dp, vertical = 8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(
                            modifier = Modifier
                                .size(38.dp)
                                .clip(CircleShape)
                                .background(AiPurpleSoft),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Default.AutoAwesome,
                                contentDescription = null,
                                tint = AiPurple,
                                modifier = Modifier.size(20.dp)
                            )
                        }

                        Spacer(modifier = Modifier.width(12.dp))

                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "Kyoben-sensei",
                                fontSize = 16.sp,
                                fontWeight = FontWeight.Bold,
                                color = palette.textPrimary
                            )
                            Text(
                                text = "Bedah Struktur & Tata Bahasa",
                                fontSize = 12.sp,
                                color = palette.textSecondary
                            )
                        }

                        IconButton(
                            onClick = onDismiss,
                            modifier = Modifier.size(36.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Default.Close,
                                contentDescription = "Tutup",
                                tint = palette.textSecondary,
                                modifier = Modifier.size(20.dp)
                            )
                        }
                    }

                    // Area Konten Scrollable
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .weight(1f)
                            .verticalScroll(rememberScrollState())
                            .padding(horizontal = 20.dp, vertical = 10.dp)
                    ) {
                        // Kartu Pratinjau Kalimat & Balok Tersusun
                        Surface(
                            shape = RoundedCornerShape(14.dp),
                            color = palette.surfaceVariant.copy(alpha = 0.45f),
                            border = BorderStroke(1.dp, palette.outline.copy(alpha = 0.35f)),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(modifier = Modifier.padding(14.dp)) {
                                // Balok-balok tersusun dengan warna peran
                                FlowRow(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                                    verticalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    sentence.chunks.forEach { chunk ->
                                        Surface(
                                            shape = RoundedCornerShape(6.dp),
                                            color = chunk.role.color.copy(alpha = 0.15f),
                                            border = BorderStroke(1.dp, chunk.role.color.copy(alpha = 0.5f))
                                        ) {
                                            Text(
                                                text = chunk.textKanji.ifBlank { chunk.textKana },
                                                fontSize = 12.sp,
                                                fontWeight = FontWeight.Bold,
                                                color = chunk.role.color,
                                                modifier = Modifier.padding(horizontal = 6.dp, vertical = 3.dp)
                                            )
                                        }
                                    }
                                }

                                Spacer(modifier = Modifier.height(10.dp))

                                Text(
                                    text = sentence.cleanSentenceJa,
                                    fontSize = 17.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = palette.textPrimary
                                )
                                if (sentence.romaji.isNotBlank()) {
                                    Spacer(modifier = Modifier.height(2.dp))
                                    Text(
                                        text = sentence.romaji,
                                        fontSize = 12.sp,
                                        color = palette.textSecondary
                                    )
                                }
                                Spacer(modifier = Modifier.height(4.dp))
                                Text(
                                    text = sentence.translationId,
                                    fontSize = 13.sp,
                                    fontWeight = FontWeight.Medium,
                                    color = palette.primary
                                )
                            }
                        }

                        Spacer(modifier = Modifier.height(16.dp))

                        // Box Pembahasan Kyoben-sensei Langsung
                        if (isLoading) {
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(vertical = 40.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                    CircularProgressIndicator(
                                        color = AiPurple,
                                        strokeWidth = 3.dp,
                                        modifier = Modifier.size(36.dp)
                                    )
                                    Spacer(modifier = Modifier.height(14.dp))
                                    Text(
                                        text = "Kyoben-sensei sedang membedah struktur kalimat...",
                                        fontSize = 13.sp,
                                        color = palette.textSecondary
                                    )
                                }
                            }
                        } else {
                            Surface(
                                shape = RoundedCornerShape(14.dp),
                                color = AiPurpleSoft.copy(alpha = 0.35f),
                                border = BorderStroke(1.2.dp, AiPurpleBorder.copy(alpha = 0.6f)),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Column(modifier = Modifier.padding(16.dp)) {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                                    ) {
                                        Icon(
                                            imageVector = Icons.Default.AutoAwesome,
                                            contentDescription = null,
                                            tint = AiPurple,
                                            modifier = Modifier.size(16.dp)
                                        )
                                        Text(
                                            text = if (isOffline) "Penjelasan Sintaksis (Mode Cerdas Offline)" else "Penjelasan Lengkap Kyoben-sensei",
                                            fontSize = 12.sp,
                                            fontWeight = FontWeight.Bold,
                                            color = AiPurpleDeep
                                        )
                                    }

                                    Spacer(modifier = Modifier.height(10.dp))

                                    Text(
                                        text = parseKyobenAnswer(explanationText, AiPurpleDeep),
                                        fontSize = 14.sp,
                                        lineHeight = 21.sp,
                                        color = palette.textPrimary
                                    )
                                }
                            }
                        }
                    }

                    // Tombol Bawah: Tutup
                    Surface(
                        modifier = Modifier.fillMaxWidth(),
                        color = palette.surface,
                        shadowElevation = 8.dp
                    ) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 20.dp, vertical = 14.dp)
                        ) {
                            Button(
                                onClick = onDismiss,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(48.dp)
                                    .bounceClick(scaleDown = 0.96f) { },
                                shape = RoundedCornerShape(12.dp),
                                colors = ButtonDefaults.buttonColors(containerColor = palette.primary)
                            ) {
                                Text(
                                    text = "Tutup",
                                    fontSize = 15.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = Color.White
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}
