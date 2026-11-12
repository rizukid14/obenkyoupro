package com.obenkyou.pro.ui.test

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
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
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.Cancel
import androidx.compose.material.icons.filled.CheckCircle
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
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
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
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.obenkyou.pro.ObenkyouApp
import com.obenkyou.pro.data.AppDatabase
import com.obenkyou.pro.domain.engine.ChunkingSessionEngine
import com.obenkyou.pro.domain.engine.DetectedGrammarPattern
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
import com.obenkyou.pro.ui.theme.LocalObenkyouPalette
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

    var isLoading by remember { mutableStateOf(true) }
    var sessions by remember { mutableStateOf<List<SegmentedSentence>>(emptyList()) }
    var currentIndex by remember { mutableIntStateOf(0) }
    var score by remember { mutableIntStateOf(0) }
    var errors by remember { mutableIntStateOf(0) }
    var streak by remember { mutableIntStateOf(0) }
    var useKanji by remember { mutableStateOf(false) }

    val assembledChunks = remember { mutableStateListOf<SentenceChunk>() }
    val availableChunks = remember { mutableStateListOf<SentenceChunk>() }

    var isAnswerChecked by remember { mutableStateOf(false) }
    var isCorrect by remember { mutableStateOf(false) }
    var showConfetti by remember { mutableStateOf(false) }
    var floatingScoreText by remember { mutableStateOf("") }
    var isSessionFinished by remember { mutableStateOf(false) }
    val trainedPatterns = remember { mutableStateListOf<Pair<DetectedGrammarPattern, Int>>() }

    // Inisialisasi sesi kalimat
    fun loadSessionData() {
        isLoading = true
        scope.launch {
            val list = ChunkingSessionEngine.createSession(database, jlptLevel, targetCount = 10)
            sessions = list
            currentIndex = 0
            score = 0
            errors = 0
            streak = 0
            isSessionFinished = false
            trainedPatterns.clear()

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

        Scaffold(
            topBar = {
                QuizTopBar(
                    title = "Kumi-tate (組み立て)",
                    subtitle = "Latihan Rakit Kalimat • JLPT ${if (jlptLevel == 0) "Semua" else "N$jlptLevel"}",
                    score = score,
                    errors = errors,
                    currentIndex = currentIndex + 1,
                    totalQuestions = sessions.size.coerceAtLeast(1),
                    onBack = onBack,
                    streak = streak
                )
            },
            bottomBar = {
                // Bottom Action Bar: Periksa / Lanjut
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(topStart = 20.dp, topEnd = 20.dp),
                    colors = CardDefaults.cardColors(containerColor = palette.surface),
                    border = BorderStroke(1.dp, palette.outline.copy(alpha = 0.5f))
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp, vertical = 12.dp)
                    ) {
                        if (!isAnswerChecked) {
                            val isAllPlaced = currentSentence != null && assembledChunks.size == currentSentence.chunks.size
                            Button(
                                onClick = {
                                    if (currentSentence == null) return@Button
                                    soundManager.playCardTap()

                                    // Validasi urutan susunan potongan
                                    val correctOrder = currentSentence.chunks.map { it.id }
                                    val userOrder = assembledChunks.map { it.id }
                                    val matches = correctOrder == userOrder

                                    isAnswerChecked = true
                                    isCorrect = matches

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
                                    text = if (isAllPlaced) "Periksa Susunan" else "Pasang Semua Potongan (${assembledChunks.size}/${currentSentence?.chunks?.size ?: 0})",
                                    fontSize = 15.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = Color.White
                                )
                            }
                        } else {
                            // Layar feedback pasca submit
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                if (!isCorrect) {
                                    OutlinedButton(
                                        onClick = {
                                            soundManager.playCardTap()
                                            // Reset potongan untuk dicoba lagi
                                            if (currentSentence != null) {
                                                assembledChunks.clear()
                                                availableChunks.clear()
                                                availableChunks.addAll(currentSentence.chunks.shuffled())
                                                isAnswerChecked = false
                                            }
                                        },
                                        modifier = Modifier
                                            .weight(1f)
                                            .height(50.dp)
                                            .bounceClick(scaleDown = 0.95f) { },
                                        shape = RoundedCornerShape(12.dp),
                                        border = BorderStroke(1.dp, palette.primary)
                                    ) {
                                        Icon(imageVector = Icons.Default.Refresh, contentDescription = null, tint = palette.primary)
                                        Spacer(modifier = Modifier.width(6.dp))
                                        Text(text = "Coba Lagi", color = palette.primary, fontWeight = FontWeight.Bold)
                                    }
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
                                    colors = ButtonDefaults.buttonColors(
                                        containerColor = if (isCorrect) Color(0xFF2E7D32) else palette.primary
                                    )
                                ) {
                                    Text(
                                        text = if (currentIndex + 1 >= sessions.size) "Lihat Hasil" else "Kalimat Berikutnya",
                                        fontWeight = FontWeight.Bold,
                                        color = Color.White
                                    )
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Icon(imageVector = Icons.AutoMirrored.Filled.ArrowForward, contentDescription = null, tint = Color.White)
                                }
                            }
                        }
                    }
                }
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
                        .verticalScroll(rememberScrollState())
                        .padding(16.dp)
                ) {
                    // Kartu Konteks & Arti Kalimat
                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .entrance(EntranceAnimation.FADE_IN_DOWN, durationMillis = 350),
                        shape = RoundedCornerShape(16.dp),
                        colors = CardDefaults.cardColors(containerColor = palette.surface),
                        border = BorderStroke(1.dp, palette.outline.copy(alpha = 0.6f))
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(16.dp)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                // Tag Situasi
                                if (currentSentence.situation.isNotBlank()) {
                                    Box(
                                        modifier = Modifier
                                            .clip(RoundedCornerShape(6.dp))
                                            .background(palette.primary.copy(alpha = 0.12f))
                                            .padding(horizontal = 8.dp, vertical = 4.dp)
                                    ) {
                                        Text(
                                            text = currentSentence.situation,
                                            fontSize = 11.sp,
                                            fontWeight = FontWeight.SemiBold,
                                            color = palette.primary
                                        )
                                    }
                                } else {
                                    Spacer(modifier = Modifier.width(1.dp))
                                }

                                // Tombol Toggle Aksara Kana / Kanji
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(8.dp))
                                        .background(palette.outline.copy(alpha = 0.2f))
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
                                        modifier = Modifier.size(14.dp)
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

                            Spacer(modifier = Modifier.height(10.dp))

                            Text(
                                text = currentSentence.translationId,
                                fontSize = 17.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = palette.textPrimary,
                                lineHeight = 24.sp
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(16.dp))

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
                        isCompleted = isAnswerChecked && isCorrect,
                        modifier = Modifier.attention(trigger = isAnswerChecked && !isCorrect, animation = AttentionAnimation.SHAKE)
                    )

                    Spacer(modifier = Modifier.height(14.dp))

                    // Bank Pilihan Potongan Lego (Tile Bank)
                    if (!isAnswerChecked) {
                        TileBank(
                            availableChunks = availableChunks,
                            useKanji = useKanji,
                            isEnabled = !isAnswerChecked,
                            onSelectChunk = { chunk ->
                                soundManager.playCardTap()
                                availableChunks.remove(chunk)
                                assembledChunks.add(chunk)
                            }
                        )
                    }

                    // Tampilan Hasil Feedback & Penjelasan Pola
                    AnimatedVisibility(
                        visible = isAnswerChecked,
                        enter = fadeIn() + slideInVertically(initialOffsetY = { 40 }),
                        exit = fadeOut() + slideOutVertically()
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(top = 14.dp)
                        ) {
                            // Banner Status Jawaban
                            Card(
                                modifier = Modifier.fillMaxWidth(),
                                shape = RoundedCornerShape(16.dp),
                                colors = CardDefaults.cardColors(
                                    containerColor = if (isCorrect) Color(0xFF1B5E20).copy(alpha = 0.12f) else Color(0xFFB71C1C).copy(alpha = 0.12f)
                                ),
                                border = BorderStroke(1.dp, if (isCorrect) Color(0xFF2E7D32) else Color(0xFFD32F2F))
                            ) {
                                Column(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(16.dp)
                                ) {
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        Icon(
                                            imageVector = if (isCorrect) Icons.Default.CheckCircle else Icons.Default.Cancel,
                                            contentDescription = null,
                                            tint = if (isCorrect) Color(0xFF2E7D32) else Color(0xFFD32F2F),
                                            modifier = Modifier.size(24.dp)
                                        )
                                        Spacer(modifier = Modifier.width(8.dp))
                                        Text(
                                            text = if (isCorrect) "Susunan Kalimat Tepat!" else "Susunan Belum Tepat",
                                            fontWeight = FontWeight.Bold,
                                            fontSize = 15.sp,
                                            color = if (isCorrect) Color(0xFF2E7D32) else Color(0xFFD32F2F)
                                        )
                                    }

                                    Spacer(modifier = Modifier.height(10.dp))

                                    // Kalimat Utuh Terverifikasi
                                    Text(
                                        text = currentSentence.cleanSentenceJa,
                                        fontSize = 17.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = palette.textPrimary
                                    )
                                    Text(
                                        text = currentSentence.cleanSentenceKana,
                                        fontSize = 13.sp,
                                        color = palette.textSecondary
                                    )
                                    if (currentSentence.romaji.isNotBlank()) {
                                        Text(
                                            text = currentSentence.romaji,
                                            fontSize = 12.sp,
                                            color = palette.textSecondary.copy(alpha = 0.8f)
                                        )
                                    }

                                    // Jika salah, tunjukkan susunan yang benar
                                    if (!isCorrect) {
                                        Spacer(modifier = Modifier.height(12.dp))
                                        Text(
                                            text = "Urutan potongan yang benar:",
                                            fontSize = 12.sp,
                                            fontWeight = FontWeight.SemiBold,
                                            color = palette.textSecondary
                                        )
                                        Spacer(modifier = Modifier.height(6.dp))
                                        FlowRow(
                                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                                            verticalArrangement = Arrangement.spacedBy(6.dp)
                                        ) {
                                            currentSentence.chunks.forEach { chunk ->
                                                LegoTile(
                                                    chunk = chunk,
                                                    useKanji = useKanji,
                                                    isEnabled = false,
                                                    onClick = {}
                                                )
                                            }
                                        }
                                    }
                                }
                            }

                            // Kartu Pola Tata Bahasa yang Terdeteksi
                            currentSentence.detectedPattern?.let { pattern ->
                                Spacer(modifier = Modifier.height(12.dp))
                                Card(
                                    modifier = Modifier.fillMaxWidth(),
                                    shape = RoundedCornerShape(14.dp),
                                    colors = CardDefaults.cardColors(containerColor = palette.surface),
                                    border = BorderStroke(1.dp, palette.outline.copy(alpha = 0.6f))
                                ) {
                                    Column(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(14.dp)
                                    ) {
                                        Row(verticalAlignment = Alignment.CenterVertically) {
                                            Icon(
                                                imageVector = Icons.Default.Info,
                                                contentDescription = null,
                                                tint = palette.primary,
                                                modifier = Modifier.size(16.dp)
                                            )
                                            Spacer(modifier = Modifier.width(6.dp))
                                            Text(
                                                text = "Pola Tata Bahasa: ${pattern.title}",
                                                fontSize = 13.sp,
                                                fontWeight = FontWeight.Bold,
                                                color = palette.primary
                                            )
                                        }
                                        Spacer(modifier = Modifier.height(4.dp))
                                        Text(
                                            text = "Rumus: ${pattern.formula}",
                                            fontSize = 12.sp,
                                            fontWeight = FontWeight.SemiBold,
                                            color = palette.textPrimary
                                        )
                                        Spacer(modifier = Modifier.height(2.dp))
                                        Text(
                                            text = pattern.explanation,
                                            fontSize = 12.sp,
                                            color = palette.textSecondary,
                                            lineHeight = 16.sp
                                        )
                                    }
                                }
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(60.dp))
                }
            }
        }
    }
}
