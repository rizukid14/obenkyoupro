package com.obenkyou.pro.ui.test

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.togetherWith
import androidx.compose.animation.core.*
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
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
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.School
import androidx.compose.material.icons.filled.Stars
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.obenkyou.pro.ObenkyouApp
import com.obenkyou.pro.data.AppDatabase
import com.obenkyou.pro.data.AppPreferences
import com.obenkyou.pro.domain.engine.XpEngine
import com.obenkyou.pro.domain.engine.StatisticalWeightEngine
import com.obenkyou.pro.ui.animations.EntranceAnimation
import com.obenkyou.pro.ui.animations.entrance
import com.obenkyou.pro.ui.components.AiQuestionType
import com.obenkyou.pro.domain.engine.AiGeneratedQuestion
import com.obenkyou.pro.domain.engine.GeminiSenseiService
import androidx.compose.material3.MaterialTheme
import androidx.compose.ui.zIndex
import androidx.compose.foundation.layout.offset
import com.obenkyou.pro.ui.components.FloatingStreakPopup
import com.obenkyou.pro.ui.components.ComboStreakBadge
import com.obenkyou.pro.ui.components.ConfettiParticleBurst
import com.obenkyou.pro.ui.theme.LocalObenkyouPalette
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.text.style.TextOverflow
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CustomAiTestScreen(
    jlptLevel: String,
    questionType: String,
    storyTopic: String,
    questionCount: Int,
    database: AppDatabase,
    onBack: () -> Unit
) {
    val context = LocalContext.current
    val palette = LocalObenkyouPalette.current
    val soundManager = remember { ObenkyouApp.instance.soundEffectManager }
    val scope = rememberCoroutineScope()

    val aiPurple = Color(0xFF8E24AA)
    val aiPurpleLight = Color(0xFFBA68C8)

    val jlptInt = jlptLevel.removePrefix("N").toIntOrNull() ?: 5

    val targetCount = questionCount.coerceIn(5, 15)
    val session = rememberTestSession("AI", "${jlptLevel}_$questionType", customTotal = targetCount)

    // Guard sesi tes standar (sama dengan 6 layar tes lain: resume / konfirmasi keluar)
    val handleBack = rememberTestExitGuard(
        session = session,
        moduleLabel = "Kyoben AI — $jlptLevel",
        onExit = onBack
    )

    // State kuis
    var isLoading by remember { mutableStateOf(true) }
    var isLiveAi by remember { mutableStateOf(false) }
    var loadingStatusText by remember { mutableStateOf("Menghubungi Kyoben AI (Gemini 3.5 Flash-Lite)...") }
    var questions by remember { mutableStateOf<List<AiGeneratedQuestion>>(emptyList()) }
    var currentIndex by remember { mutableIntStateOf(0) }
    var selectedOptionIndex by remember { mutableStateOf<Int?>(null) }
    var isAnswerLocked by remember { mutableStateOf(false) }
    var isFinished by remember { mutableStateOf(false) }
    var streak by remember { mutableIntStateOf(0) }
    var showConfetti by remember { mutableStateOf(false) }

    val scrollState = rememberScrollState()

    // Reset posisi scroll ke paling atas setiap kali berganti soal
    LaunchedEffect(currentIndex) {
        scrollState.scrollTo(0)
    }

    // Auto-scroll ke bagian paling bawah (penjelasan & tombol Lanjut) dengan animasi halus saat menjawab
    LaunchedEffect(isAnswerLocked) {
        if (isAnswerLocked) {
            delay(180)
            scrollState.animateScrollTo(
                value = scrollState.maxValue,
                animationSpec = tween(durationMillis = 450, easing = FastOutSlowInEasing)
            )
        }
    }

    // Generator Soal Kyoben AI (Live Gemini 3.5 Flash-Lite dengan fallback cerdas ke SQLite)
    fun loadQuestions() {
        session.restart()
        questions = emptyList()
        isLoading = true
        currentIndex = 0
        selectedOptionIndex = null
        isAnswerLocked = false
        isFinished = false
        isLiveAi = false
        streak = 0
        showConfetti = false

        val safeTopic = storyTopic.ifBlank { "Aktivitas Sehari-hari di Jepang" }

        loadingStatusText = when {
            questionType == AiQuestionType.STORY.code ->
                "Kyoben AI sedang merancang cerita tema '$safeTopic'..."
            else ->
                "Kyoben AI sedang meracik $targetCount soal $questionType ($jlptLevel) segar & bervariasi..."
        }

        scope.launch {
            var liveQuestions: List<AiGeneratedQuestion> = emptyList()

            // Semua tipe soal diracik oleh Kyoben AI (Gemini 3.5 Flash-Lite) secara bebas penuh
            try {
                liveQuestions = GeminiSenseiService.generateQuizQuestions(
                    jlptLevel = jlptLevel,
                    questionType = questionType,
                    topic = safeTopic,
                    count = targetCount
                )
            } catch (_: Exception) {
                liveQuestions = emptyList()
            }

            if (liveQuestions.isNotEmpty()) {
                questions = liveQuestions
                isLiveAi = true
                isLoading = false
            } else {
                // Fallback (dan jalur utama untuk tipe non-cerita): bank soal lokal dari SQLite
                loadingStatusText = "Menyiapkan bank soal lokal..."
                delay(300)
                val fallbackList = generateLocalFallbackQuestions(
                    database = database,
                    jlptInt = jlptInt,
                    jlptLevel = jlptLevel,
                    questionType = questionType,
                    storyTopic = safeTopic,
                    targetCount = targetCount
                )
                questions = fallbackList
                isLiveAi = false
                isLoading = false
            }
        }
    }

    LaunchedEffect(Unit) {
        loadQuestions()
    }

    // Audio & Feedback saat sesi kuis selesai
    LaunchedEffect(isFinished) {
        if (isFinished && questions.isNotEmpty()) {
            val isPerfectClear = (session.score == session.total && session.total > 0)
            val accuracy = if (session.total > 0) (session.score * 100) / session.total else 0

            // Putar audio kemenangan fanfare untuk sesi yang tuntas/sukses (skor > 0 dan akurasi >= 60% atau Perfect Clear)
            if (session.score > 0 && (isPerfectClear || accuracy >= 60)) {
                soundManager.playVictoryFanfare()
            } else if (session.score > 0) {
                soundManager.playStreakFanfare()
            } else {
                soundManager.playWrongThud()
            }
        }
    }

    // Sisa detik sebelum auto-next. 0 = tidak ada hitungan mundur yang aktif.
    var autoNextSeconds by remember { mutableStateOf(0) }
    var isAutoNextCancelled by remember(currentIndex) { mutableStateOf(false) }

    fun cancelAutoNext() {
        if (!isAutoNextCancelled) {
            isAutoNextCancelled = true
            autoNextSeconds = 0
        }
    }

    /** Satu jalur navigasi soal, dipakai tombol Lanjut maupun auto-next. */
    fun advanceToNextQuestion() {
        if (session.index < questions.size && session.index < session.total) {
            currentIndex = session.index
            selectedOptionIndex = null
            isAnswerLocked = false
            autoNextSeconds = 0
            showConfetti = false
        } else {
            session.finish()
            isFinished = true
        }
    }

    // Auto-next HANYA untuk jawaban benar (10 detik untuk dokkai/cerita, 5 detik untuk tipe lainnya).
    // Jawaban salah tidak pernah auto-next supaya user sempat membaca pembahasannya tanpa terburu-buru.
    LaunchedEffect(currentIndex, isAnswerLocked, selectedOptionIndex, isAutoNextCancelled) {
        val question = questions.getOrNull(currentIndex)
        if (question == null || !isAnswerLocked || selectedOptionIndex != question.correctIndex || isAutoNextCancelled) {
            autoNextSeconds = 0
            return@LaunchedEffect
        }
        val isDokkai = questionType == AiQuestionType.STORY.code || question.contextText.isNotBlank()
        val limitSeconds = if (isDokkai) 10 else 5
        for (remaining in limitSeconds downTo 1) {
            if (isAutoNextCancelled) break
            autoNextSeconds = remaining
            delay(1000)
        }
        if (!isAutoNextCancelled) {
            autoNextSeconds = 0
            advanceToNextQuestion()
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Box(
                            modifier = Modifier
                                .size(34.dp)
                                .clip(CircleShape)
                                .background(aiPurple.copy(alpha = 0.15f)),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Default.AutoAwesome,
                                contentDescription = null,
                                tint = aiPurple,
                                modifier = Modifier.size(18.dp)
                            )
                        }
                        Spacer(modifier = Modifier.width(10.dp))
                        Column {
                            Text(
                                text = "Kyoben AI: $jlptLevel",
                                fontSize = 16.sp,
                                fontWeight = FontWeight.Bold,
                                color = palette.textPrimary
                            )
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(6.dp)
                                        .clip(CircleShape)
                                        .background(if (isLiveAi) palette.masteryMastered else palette.textSecondary)
                                )
                                Text(
                                    text = if (isLiveAi) "Live: Gemini 3.5 Flash-Lite" else "Mode: Bank Soal Lokal",
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Medium,
                                    color = if (isLiveAi) aiPurple else palette.textSecondary,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                        }
                    }
                },
                navigationIcon = {
                    IconButton(onClick = handleBack) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = "Kembali",
                            tint = palette.textPrimary
                        )
                    }
                },
                actions = {
                    if (!isLoading && !isFinished && questions.isNotEmpty()) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.padding(end = 12.dp)
                        ) {
                            Row(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(12.dp))
                                    .background(palette.surfaceVariant)
                                    .border(1.dp, palette.outline.copy(alpha = 0.5f), RoundedCornerShape(12.dp))
                                    .padding(horizontal = 10.dp, vertical = 6.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                // Skor Benar
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(3.dp)
                                ) {
                                    Text(
                                        text = "✓",
                                        color = palette.success,
                                        style = MaterialTheme.typography.labelMedium,
                                        fontWeight = FontWeight.ExtraBold
                                    )
                                    Text(
                                        text = "${session.score}",
                                        color = palette.textPrimary,
                                        style = MaterialTheme.typography.labelMedium,
                                        fontWeight = FontWeight.Bold
                                    )
                                }

                                // Pemisah
                                Box(
                                    modifier = Modifier
                                        .width(1.dp)
                                        .height(13.dp)
                                        .background(palette.outline.copy(alpha = 0.6f))
                                )

                                // Indeks Soal Berjalan
                                Text(
                                    text = "${currentIndex + 1}/${session.total}",
                                    color = aiPurple,
                                    style = MaterialTheme.typography.labelMedium,
                                    fontWeight = FontWeight.ExtraBold
                                )
                            }
                        }
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = palette.background)
            )
        },
        containerColor = palette.background
    ) { paddingValues ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
        ) {
            when {
                isLoading -> {
                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(horizontal = 32.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.Center
                    ) {
                        Box(
                            modifier = Modifier
                                .size(88.dp)
                                .clip(CircleShape)
                                .background(aiPurple.copy(alpha = 0.12f)),
                            contentAlignment = Alignment.Center
                        ) {
                            CircularProgressIndicator(
                                color = aiPurple,
                                strokeWidth = 3.dp,
                                modifier = Modifier.size(60.dp)
                            )
                            Icon(
                                imageVector = Icons.Default.AutoAwesome,
                                contentDescription = null,
                                tint = aiPurple,
                                modifier = Modifier.size(30.dp)
                            )
                        }
                        Spacer(modifier = Modifier.height(24.dp))
                        Text(
                            text = loadingStatusText,
                            fontSize = 15.sp,
                            fontWeight = FontWeight.Bold,
                            color = palette.textPrimary,
                            textAlign = androidx.compose.ui.text.style.TextAlign.Center,
                            lineHeight = 22.sp
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(
                            text = "Model: Gemini 3.5 Flash-Lite • JLPT $jlptLevel",
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Medium,
                            color = palette.textSecondary
                        )
                    }
                }

                isFinished -> {
                    // LAYAR HASIL KUIS AI
                    val totalQuestions = session.total
                    val correctCount = session.score
                    val accuracy = if (totalQuestions > 0) (correctCount * 100) / totalQuestions else 0
                    val isPerfectClear = (correctCount == totalQuestions && totalQuestions > 0)
                    val totalBaseXp = session.testedItems.sumOf { it.earnedXp }
                    val sessionBonus = session.sessionBonus
                    val bonusXp = sessionBonus?.totalBonusXp ?: 0
                    val grandTotalXp = totalBaseXp + bonusXp

                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .verticalScroll(rememberScrollState())
                            .padding(20.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(16.dp)
                    ) {
                        // Hero Animated Trophy Icon & Glow Aura
                        val infiniteTransition = rememberInfiniteTransition(label = "trophy_anim")
                        var trophyStarted by remember { mutableStateOf(false) }
                        val trophyEntryScale by animateFloatAsState(
                            targetValue = if (trophyStarted) 1f else 0.2f,
                            animationSpec = spring(
                                dampingRatio = Spring.DampingRatioMediumBouncy,
                                stiffness = Spring.StiffnessLow
                            ),
                            label = "trophy_entry"
                        )
                        LaunchedEffect(Unit) {
                            trophyStarted = true
                        }

                        val trophyPulseScale by infiniteTransition.animateFloat(
                            initialValue = 0.95f,
                            targetValue = 1.05f,
                            animationSpec = infiniteRepeatable(
                                animation = tween(1300, easing = FastOutSlowInEasing),
                                repeatMode = RepeatMode.Reverse
                            ),
                            label = "trophy_pulse"
                        )

                        val trophyRotation by infiniteTransition.animateFloat(
                            initialValue = -3.5f,
                            targetValue = 3.5f,
                            animationSpec = infiniteRepeatable(
                                animation = tween(1700, easing = FastOutSlowInEasing),
                                repeatMode = RepeatMode.Reverse
                            ),
                            label = "trophy_rot"
                        )

                        val trophyGlowAlpha by infiniteTransition.animateFloat(
                            initialValue = 0.25f,
                            targetValue = 0.65f,
                            animationSpec = infiniteRepeatable(
                                animation = tween(1300, easing = FastOutSlowInEasing),
                                repeatMode = RepeatMode.Reverse
                            ),
                            label = "trophy_glow"
                        )

                        val trophyColor = if (isPerfectClear) Color(0xFFFFB300) else aiPurple

                        Box(
                            modifier = Modifier
                                .size(105.dp)
                                .graphicsLayer {
                                    scaleX = trophyEntryScale * trophyPulseScale
                                    scaleY = trophyEntryScale * trophyPulseScale
                                    rotationZ = trophyRotation
                                },
                            contentAlignment = Alignment.Center
                        ) {
                            // Pulsing glowing background aura
                            Box(
                                modifier = Modifier
                                    .fillMaxSize()
                                    .clip(CircleShape)
                                    .background(
                                        Brush.radialGradient(
                                            colors = listOf(
                                                trophyColor.copy(alpha = trophyGlowAlpha),
                                                trophyColor.copy(alpha = trophyGlowAlpha * 0.35f),
                                                Color.Transparent
                                            )
                                        )
                                    )
                            )

                            // Inner bordered medallion
                            Box(
                                modifier = Modifier
                                    .size(80.dp)
                                    .clip(CircleShape)
                                    .background(trophyColor.copy(alpha = 0.14f))
                                    .border(2.dp, trophyColor.copy(alpha = 0.75f), CircleShape),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = if (isPerfectClear) Icons.Default.Stars else Icons.Default.EmojiEvents,
                                    contentDescription = null,
                                    tint = trophyColor,
                                    modifier = Modifier.size(46.dp)
                                )
                            }
                        }

                        Text(
                            text = if (isPerfectClear) "PERFECT CLEAR!" else if (accuracy >= 80) "Luar Biasa!" else "Latihan Selesai",
                            fontSize = 26.sp,
                            fontWeight = FontWeight.ExtraBold,
                            color = palette.textPrimary
                        )

                        Text(
                            text = "Sesi latihan cerdas Kyoben AI Lab berhasil diselesaikan.",
                            fontSize = 13.sp,
                            color = palette.textSecondary,
                            textAlign = androidx.compose.ui.text.style.TextAlign.Center
                        )

                        // Kartu Ringkasan Skor & XP
                        Card(
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(20.dp),
                            colors = CardDefaults.cardColors(containerColor = palette.surface),
                            border = BorderStroke(1.5.dp, aiPurple.copy(alpha = 0.4f))
                        ) {
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(20.dp),
                                verticalArrangement = Arrangement.spacedBy(14.dp)
                            ) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(
                                        text = "Skor Akhir",
                                        fontSize = 14.sp,
                                        fontWeight = FontWeight.SemiBold,
                                        color = palette.textSecondary
                                    )
                                    Text(
                                        text = "$correctCount / $totalQuestions Soal Benar",
                                        fontSize = 16.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = palette.primary
                                    )
                                }

                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(
                                        text = "Akurasi Jawaban",
                                        fontSize = 14.sp,
                                        fontWeight = FontWeight.SemiBold,
                                        color = palette.textSecondary
                                    )
                                    Text(
                                        text = "$accuracy%",
                                        fontSize = 16.sp,
                                        fontWeight = FontWeight.ExtraBold,
                                        color = if (accuracy >= 80) palette.masteryMastered else palette.textPrimary
                                    )
                                }

                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(
                                        text = "Total XP Diperoleh",
                                        fontSize = 14.sp,
                                        fontWeight = FontWeight.SemiBold,
                                        color = palette.textSecondary
                                    )
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                                    ) {
                                        Icon(
                                            imageVector = Icons.Default.AutoAwesome,
                                            contentDescription = null,
                                            tint = Color(0xFFFFB300),
                                            modifier = Modifier.size(16.dp)
                                        )
                                        Text(
                                            text = "+$grandTotalXp XP",
                                            fontSize = 16.sp,
                                            fontWeight = FontWeight.Black,
                                            color = aiPurple
                                        )
                                    }
                                }

                                if (isPerfectClear) {
                                    Box(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .clip(RoundedCornerShape(10.dp))
                                            .background(Color(0xFFFFB300).copy(alpha = 0.12f))
                                            .padding(10.dp),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Text(
                                            text = "Bonus Perfect Clear +100 XP Diberikan!",
                                            fontSize = 12.sp,
                                            fontWeight = FontWeight.Bold,
                                            color = Color(0xFFFFB300)
                                        )
                                    }
                                }

                                Box(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clip(RoundedCornerShape(10.dp))
                                        .background(if (isLiveAi) aiPurple.copy(alpha = 0.10f) else palette.surfaceVariant)
                                        .padding(10.dp),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                                    ) {
                                        Icon(
                                            imageVector = Icons.Default.AutoAwesome,
                                            contentDescription = null,
                                            tint = if (isLiveAi) aiPurple else palette.textSecondary,
                                            modifier = Modifier.size(16.dp)
                                        )
                                        Text(
                                            text = if (isLiveAi) "Ditenagai oleh Live Gemini 3.5 Flash-Lite" else "Dihasilkan dari Bank Soal Offline",
                                            fontSize = 12.sp,
                                            fontWeight = FontWeight.SemiBold,
                                            color = if (isLiveAi) aiPurple else palette.textSecondary
                                        )
                                    }
                                }
                            }
                        }

                        Spacer(modifier = Modifier.height(10.dp))

                        // Tombol Aksi
                        Button(
                            onClick = {
                                soundManager.playCardTap()
                                session.restart()
                                loadQuestions()
                            },
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(50.dp),
                            shape = RoundedCornerShape(14.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = aiPurple)
                        ) {
                            Icon(imageVector = Icons.Default.Refresh, contentDescription = null)
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(text = "Latihan Soal Baru", fontSize = 15.sp, fontWeight = FontWeight.Bold)
                        }

                        OutlinedButton(
                            onClick = {
                                soundManager.playCardTap()
                                session.restart()
                                onBack()
                            },
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(50.dp),
                            shape = RoundedCornerShape(14.dp),
                            border = BorderStroke(1.dp, palette.outline)
                        ) {
                            Text(text = "Kembali ke Menu Utama", fontSize = 14.sp, color = palette.textPrimary)
                        }
                    }
                }

                else -> {
                    // TAMPILAN SOAL SEDANG BERJALAN
                    val currentQuestion = questions.getOrNull(currentIndex)
                    if (currentQuestion != null) {
                        val progressFraction = (currentIndex.toFloat() / questions.size.coerceAtLeast(1))
                        val animatedProgress by animateFloatAsState(targetValue = progressFraction, label = "progress")

                        Column(
                            modifier = Modifier
                                .fillMaxSize()
                                .verticalScroll(scrollState)
                                .padding(16.dp),
                            verticalArrangement = Arrangement.spacedBy(16.dp)
                        ) {
                            // Progress Top Bar
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = "Soal ${currentIndex + 1} dari ${questions.size}",
                                    fontSize = 13.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = palette.textSecondary
                                )
                                Text(
                                    text = "${session.score} Benar",
                                    fontSize = 13.sp,
                                    fontWeight = FontWeight.SemiBold,
                                    color = palette.masteryMastered
                                )
                            }

                            LinearProgressIndicator(
                                progress = { animatedProgress },
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(8.dp)
                                    .clip(RoundedCornerShape(4.dp)),
                                color = aiPurple,
                                trackColor = palette.outline.copy(alpha = 0.3f),
                            )

                            // Animasi transisi horizontal halus saat berpindah antar soal
                            AnimatedContent(
                                targetState = currentIndex,
                                transitionSpec = {
                                    (slideInHorizontally(
                                        initialOffsetX = { fullWidth -> fullWidth / 4 },
                                        animationSpec = spring(dampingRatio = Spring.DampingRatioNoBouncy, stiffness = Spring.StiffnessMediumLow)
                                    ) + fadeIn(animationSpec = tween(220, easing = FastOutSlowInEasing))) togetherWith
                                            (slideOutHorizontally(
                                                targetOffsetX = { fullWidth -> -fullWidth / 4 },
                                                animationSpec = spring(dampingRatio = Spring.DampingRatioNoBouncy, stiffness = Spring.StiffnessMediumLow)
                                            ) + fadeOut(animationSpec = tween(180, easing = FastOutSlowInEasing)))
                                },
                                label = "ai_question_anim"
                            ) { targetIdx ->
                                val question = questions.getOrNull(targetIdx)
                                if (question != null) {
                                    Column(
                                        verticalArrangement = Arrangement.spacedBy(16.dp),
                                        modifier = Modifier.fillMaxWidth()
                                    ) {
                                        // Kartu Pertanyaan
                                        Card(
                                            modifier = Modifier.fillMaxWidth(),
                                            shape = RoundedCornerShape(22.dp),
                                            colors = CardDefaults.cardColors(containerColor = palette.surface),
                                            border = BorderStroke(1.dp, palette.outline)
                                        ) {
                                Column(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(20.dp),
                                    horizontalAlignment = Alignment.CenterHorizontally,
                                    verticalArrangement = Arrangement.spacedBy(10.dp)
                                ) {
                                    // Teks Konteks Bacaan / Dokkai jika ada
                                    if (currentQuestion.contextText.isNotBlank()) {
                                        Box(
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .clip(RoundedCornerShape(12.dp))
                                                .background(palette.surfaceVariant)
                                                .padding(14.dp)
                                        ) {
                                            Text(
                                                text = currentQuestion.contextText,
                                                fontSize = 15.sp,
                                                lineHeight = 22.sp,
                                                fontWeight = FontWeight.Medium,
                                                color = palette.textPrimary
                                            )
                                        }
                                    }

                                    // Prompt Utama (Kanji besar / Kalimat / Kosakata)
                                    val promptText = currentQuestion.prompt
                                    if (promptText.contains(" _____ ")) {
                                        val parts = promptText.split(" _____ ")
                                        val annotatedPrompt = buildAnnotatedString {
                                            parts.forEachIndexed { idx, part ->
                                                append(part)
                                                if (idx < parts.size - 1) {
                                                    withStyle(
                                                        style = SpanStyle(
                                                            color = Color(0xFF9E9E9E),
                                                            fontWeight = FontWeight.Black
                                                        )
                                                    ) {
                                                        append(" ____ ")
                                                    }
                                                }
                                            }
                                        }
                                        Text(
                                            text = annotatedPrompt,
                                            fontSize = 22.sp,
                                            fontWeight = FontWeight.Bold,
                                            color = palette.textPrimary,
                                            textAlign = androidx.compose.ui.text.style.TextAlign.Center,
                                            lineHeight = 32.sp
                                        )
                                    } else {
                                        Text(
                                            text = currentQuestion.prompt,
                                            fontSize = if (currentQuestion.prompt.length <= 3) 54.sp else 22.sp,
                                            fontWeight = FontWeight.Black,
                                            color = palette.textPrimary,
                                            textAlign = androidx.compose.ui.text.style.TextAlign.Center,
                                            lineHeight = if (currentQuestion.prompt.length <= 3) 60.sp else 30.sp
                                        )
                                    }

                                    if (currentQuestion.subPrompt.isNotBlank()) {
                                        Text(
                                            text = currentQuestion.subPrompt,
                                            fontSize = 13.sp,
                                            fontWeight = FontWeight.Normal,
                                            color = palette.textSecondary,
                                            textAlign = androidx.compose.ui.text.style.TextAlign.Center
                                        )
                                    }
                                }
                            }

                            // 4 Opsi Jawaban
                            Column(
                                verticalArrangement = Arrangement.spacedBy(10.dp),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                currentQuestion.options.forEachIndexed { index, optionText ->
                                    val isSelected = (selectedOptionIndex == index)
                                    val isCorrect = (index == currentQuestion.correctIndex)

                                    val optionBorder = when {
                                        isAnswerLocked && isCorrect -> BorderStroke(2.dp, palette.masteryMastered)
                                        isAnswerLocked && isSelected && !isCorrect -> BorderStroke(2.dp, palette.danger)
                                        isSelected -> BorderStroke(1.5.dp, aiPurple)
                                        else -> BorderStroke(1.dp, palette.outline)
                                    }

                                    val optionBg = when {
                                        isAnswerLocked && isCorrect -> palette.masteryMastered.copy(alpha = 0.15f)
                                        isAnswerLocked && isSelected && !isCorrect -> palette.danger.copy(alpha = 0.15f)
                                        else -> palette.surfaceVariant
                                    }

                                    Box(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .zIndex(if (isAnswerLocked && isCorrect) 30f else 1f),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Card(
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .clip(RoundedCornerShape(16.dp))
                                                .clickable(enabled = !isAnswerLocked) {
                                                    if (!isAnswerLocked) {
                                                        selectedOptionIndex = index
                                                        isAnswerLocked = true
                                                        val correct = (index == currentQuestion.correctIndex)

                                                        val baseItemXp = XpEngine.getAiBaseXp(questionType)
                                                        if (correct) {
                                                            val awarded = ObenkyouApp.instance.onCorrectAnswer(baseXp = baseItemXp, isAlreadyMastered = false)
                                                            streak++
                                                            if (streak % 5 == 0) {
                                                                soundManager.playStreakFanfare()
                                                            } else {
                                                                soundManager.playCorrectChime(streak)
                                                            }
                                                            showConfetti = true
                                                            session.record(true)
                                                            session.recordItemResult(
                                                                itemId = "ai_${currentIndex}_${currentQuestion.prompt.take(15)}",
                                                                displayName = currentQuestion.prompt,
                                                                subtext = currentQuestion.subPrompt,
                                                                wasCorrect = true,
                                                                oldWeight = 100,
                                                                newWeight = 100,
                                                                correctAnswer = currentQuestion.options.getOrNull(currentQuestion.correctIndex) ?: "",
                                                                selectedAnswer = currentQuestion.options.getOrNull(index) ?: "",
                                                                earnedXp = awarded
                                                            )
                                                        } else {
                                                            streak = 0
                                                            showConfetti = false
                                                            ObenkyouApp.instance.onWrongAnswer()
                                                            soundManager.playWrongThud()
                                                            session.record(false)
                                                            session.recordItemResult(
                                                                itemId = "ai_${currentIndex}_${currentQuestion.prompt.take(15)}",
                                                                displayName = currentQuestion.prompt,
                                                                subtext = currentQuestion.subPrompt,
                                                                wasCorrect = false,
                                                                oldWeight = 100,
                                                                newWeight = 100,
                                                                correctAnswer = currentQuestion.options.getOrNull(currentQuestion.correctIndex) ?: "",
                                                                selectedAnswer = currentQuestion.options.getOrNull(index) ?: "",
                                                                earnedXp = 0
                                                            )
                                                        }

                                                        // Soal berikutnya tidak lagi maju sendiri dalam 1,2 detik:
                                                        // user memakai tombol Lanjut, dan auto-next 10 detik hanya
                                                        // berlaku untuk jawaban benar (lihat LaunchedEffect di atas).
                                                        if (correct) {
                                                            val isDokkai = questionType == AiQuestionType.STORY.code || currentQuestion.contextText.isNotBlank()
                                                            autoNextSeconds = if (isDokkai) 10 else 5
                                                        }
                                                    }
                                                },
                                            shape = RoundedCornerShape(16.dp),
                                            colors = CardDefaults.cardColors(containerColor = optionBg),
                                            border = optionBorder
                                        ) {
                                            Row(
                                                modifier = Modifier
                                                    .fillMaxWidth()
                                                    .padding(16.dp),
                                                verticalAlignment = Alignment.CenterVertically,
                                                horizontalArrangement = Arrangement.SpaceBetween
                                            ) {
                                                Text(
                                                    text = optionText,
                                                    fontSize = 15.sp,
                                                    fontWeight = FontWeight.SemiBold,
                                                    color = palette.textPrimary,
                                                    modifier = Modifier.weight(1f)
                                                )

                                                if (isAnswerLocked) {
                                                    if (isCorrect) {
                                                        Icon(
                                                            imageVector = Icons.Default.CheckCircle,
                                                            contentDescription = "Benar",
                                                            tint = palette.masteryMastered,
                                                            modifier = Modifier.size(20.dp)
                                                        )
                                                    } else if (isSelected) {
                                                        Icon(
                                                            imageVector = Icons.Default.Close,
                                                            contentDescription = "Salah",
                                                            tint = palette.danger,
                                                            modifier = Modifier.size(20.dp)
                                                        )
                                                    }
                                                }
                                            }
                                        }

                                        // Floating Streak Popup tepat menempel di atas kartu pilihan benar saat streak >= 2
                                        if (isAnswerLocked && isCorrect && streak >= 2) {
                                            FloatingStreakPopup(
                                                streakCount = streak,
                                                trigger = showConfetti,
                                                modifier = Modifier
                                                    .align(Alignment.TopCenter)
                                                    .offset(y = (-18).dp)
                                            )
                                        }
                                    }
                                }
                            }

                                    }
                                }
                            }

                            // Penjelasan singkat jika salah / benar (muncul setelah dijawab)
                            AnimatedVisibility(
                                visible = isAnswerLocked && (currentQuestion.explanation.isNotBlank() || selectedOptionIndex != currentQuestion.correctIndex),
                                enter = fadeIn(),
                                exit = fadeOut()
                            ) {
                                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                                    if (currentQuestion.explanation.isNotBlank()) {
                                        Card(
                                            modifier = Modifier.fillMaxWidth(),
                                            shape = RoundedCornerShape(14.dp),
                                            colors = CardDefaults.cardColors(containerColor = palette.surface),
                                            border = BorderStroke(1.dp, palette.outline)
                                        ) {
                                            Column(
                                                modifier = Modifier.padding(14.dp),
                                                verticalArrangement = Arrangement.spacedBy(4.dp)
                                            ) {
                                                Text(
                                                    text = "Penjelasan Kyoben-sensei:",
                                                    fontSize = 12.sp,
                                                    fontWeight = FontWeight.Bold,
                                                    color = aiPurple
                                                )
                                                Text(
                                                    text = currentQuestion.explanation,
                                                    fontSize = 13.sp,
                                                    color = palette.textSecondary,
                                                    lineHeight = 18.sp
                                                )
                                            }
                                        }
                                    }

                                    // Tombol Lanjut selalu tampil setelah menjawab, benar maupun salah.
                                    // Jawaban benar menemani dengan hitungan mundur 10 detik sebagai
                                    // jaring pengaman; jawaban salah menunggu ketukan tanpa auto-next.
                                    val isCorrectAnswer = selectedOptionIndex == currentQuestion.correctIndex
                                    Button(
                                        onClick = {
                                            soundManager.playCardTap()
                                            advanceToNextQuestion()
                                        },
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .height(48.dp),
                                        shape = RoundedCornerShape(14.dp),
                                        colors = ButtonDefaults.buttonColors(containerColor = aiPurple)
                                    ) {
                                        Text(
                                            text = when {
                                                currentIndex + 1 >= questions.size -> "Lihat Hasil Akhir"
                                                isCorrectAnswer && autoNextSeconds > 0 ->
                                                    "Lanjut ke Soal Berikutnya ($autoNextSeconds s)"
                                                else -> "Lanjut ke Soal Berikutnya"
                                            },
                                            fontWeight = FontWeight.Bold,
                                            fontSize = 14.sp,
                                            color = Color.White
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }

            ConfettiParticleBurst(trigger = showConfetti)
        }
    }
}

/**
 * Fallback generator kuis offline yang mengambil data langsung dari Room SQLite database.
 * Aktif otomatis jika perangkat offline atau panggilan API Gemini terkendala.
 */
private suspend fun generateLocalFallbackQuestions(
    database: AppDatabase,
    jlptInt: Int,
    jlptLevel: String,
    questionType: String,
    storyTopic: String,
    targetCount: Int
): List<AiGeneratedQuestion> {
    val generatedList = mutableListOf<AiGeneratedQuestion>()

    /** Pilih [count] item berbobot (roulette wheel) tanpa duplikat dalam satu sesi. */
    fun <T> pickWeighted(pool: List<T>, count: Int, weightOf: (T) -> Int): List<T> {
        if (pool.isEmpty()) return emptyList()
        val remaining = pool.toMutableList()
        val picked = mutableListOf<T>()
        repeat(count.coerceAtMost(pool.size)) {
            val next = StatisticalWeightEngine.selectWeightedItem(remaining, weightOf) ?: return picked
            picked.add(next)
            remaining.remove(next)
        }
        return picked
    }

    when (questionType) {
        AiQuestionType.KANJI.code -> {
            val allLevelKanji = database.kanjiDao().getKanjiByLevel(jlptInt).first()
            val pool = if (allLevelKanji.size >= targetCount) allLevelKanji else database.kanjiDao().getAllKanji().first()

            // Item dipilih berbobot mastery (bobot tinggi = sering salah = lebih sering muncul),
            // bukan acak murni, dan tanpa duplikat dalam satu sesi.
            val kanjiStats = database.userStatDao().getStatsByCategory("KANJI").first()
                .associateBy({ it.itemId }, { it.statisticalWeight })
            val chosen = pickWeighted(pool.shuffled(), targetCount) { item ->
                kanjiStats[AppDatabase.statKey("KANJI", item.kanji)] ?: StatisticalWeightEngine.INITIAL_WEIGHT
            }

            chosen.forEachIndexed { i, currentKanji ->
                val distractorPool = pool.filter { it.kanji != currentKanji.kanji }.shuffled().take(3)
                val isMeaningQuestion = (i % 2 == 0)

                if (isMeaningQuestion) {
                    val correct = currentKanji.meaningId.ifBlank { currentKanji.meaningEn }
                    val distractors = distractorPool.map { it.meaningId.ifBlank { it.meaningEn } }
                    val options = (distractors + correct).shuffled()
                    generatedList.add(
                        AiGeneratedQuestion(
                            prompt = currentKanji.kanji,
                            subPrompt = "Pilih arti bahasa Indonesia yang tepat untuk kanji di atas:",
                            options = options,
                            correctIndex = options.indexOf(correct),
                            explanation = "Onyomi: ${currentKanji.onyomi} • Kunyomi: ${currentKanji.kunyomi}"
                        )
                    )
                } else {
                    val correct = if (currentKanji.onyomi.isNotBlank()) currentKanji.onyomi else currentKanji.kunyomi
                    val distractors = distractorPool.map { if (it.onyomi.isNotBlank()) it.onyomi else it.kunyomi }
                    val options = (distractors + correct).shuffled()
                    generatedList.add(
                        AiGeneratedQuestion(
                            prompt = currentKanji.kanji,
                            subPrompt = "Pilih bacaan (onyomi/kunyomi) yang tepat:",
                            options = options,
                            correctIndex = options.indexOf(correct),
                            explanation = "Arti: ${currentKanji.meaningId.ifBlank { currentKanji.meaningEn }}"
                        )
                    )
                }
            }
        }

        AiQuestionType.VOCAB.code -> {
            val allLevelVocab = database.vocabDao().getVocabByLevel(jlptInt).first()
            // Utamakan kata yang punya kanji supaya soal kosakata benar-benar melatih kanji.
            // Kata kana-only (mis. あなた, アパート) hanya dipakai bila jumlahnya tidak cukup.
            val levelWithKanji = allLevelVocab.filter { it.getKanjiList().isNotEmpty() }
            val pool = when {
                levelWithKanji.size >= targetCount -> levelWithKanji
                allLevelVocab.size >= targetCount -> allLevelVocab
                else -> database.vocabDao().getAllVocab().first()
            }

            // Seleksi berbobot mastery, sama seperti soal kanji.
            val vocabStats = database.userStatDao().getStatsByCategory("VOCAB").first()
                .associateBy({ it.itemId }, { it.statisticalWeight })
            val chosen = pickWeighted(pool.shuffled(), targetCount) { item ->
                vocabStats[AppDatabase.statKey("VOCAB", item.word)] ?: StatisticalWeightEngine.INITIAL_WEIGHT
            }

            chosen.forEach { currentVocab ->
                val distractors = pool.filter { it.id != currentVocab.id }
                    .shuffled()
                    .take(3)
                    .map { it.meaningId.ifBlank { it.meaningEn } }

                val correct = currentVocab.meaningId.ifBlank { currentVocab.meaningEn }
                val options = (distractors + correct).shuffled()

                generatedList.add(
                    AiGeneratedQuestion(
                        prompt = currentVocab.word,
                        subPrompt = "${currentVocab.readingKana} (${currentVocab.readingRomaji})",
                        options = options,
                        correctIndex = options.indexOf(correct),
                        explanation = "Kosakata JLPT N${currentVocab.jlptLevel}: ${currentVocab.word}"
                    )
                )
            }
        }

        AiQuestionType.FILL_IN_BLANK.code -> {
            val particles = database.particleDao().getAllParticles().first()
            val shuffled = particles.shuffled()

            for (i in 0 until targetCount) {
                val current = shuffled[i % shuffled.size]
                val rawSentence = current.exampleJa
                val bracketRegex = Regex("\\[.*?\\]")
                val cleanSentence = if (rawSentence.contains("[")) {
                    rawSentence.replace(bracketRegex, " _____ ")
                } else {
                    rawSentence.replace(current.particle, " _____ ")
                }
                val optList = current.getOptionsList()
                val distractors = particles.map { it.particle }.filter { it != current.particle }.shuffled().take(3)
                val combinedOptions = (if (optList.size >= 4) optList.take(4) else (distractors + current.particle)).distinct().shuffled()

                generatedList.add(
                    AiGeneratedQuestion(
                        prompt = cleanSentence,
                        subPrompt = "Arti: ${current.exampleId}",
                        options = combinedOptions,
                        correctIndex = combinedOptions.indexOf(current.particle),
                        explanation = "Partikel '${current.particle}': ${current.functionSummary}"
                    )
                )
            }
        }

        AiQuestionType.GRAMMAR.code -> {
            val allGrammar = database.grammarDao().getGrammarByLevel(jlptInt).first()
            val pool = if (allGrammar.size >= targetCount) allGrammar else database.grammarDao().getAllGrammar().first()
            val shuffled = pool.shuffled()

            for (i in 0 until targetCount.coerceAtMost(shuffled.size)) {
                val current = shuffled[i]
                val distractors = pool.filter { it.id != current.id }.shuffled().take(3).map { it.meaningId }
                val correct = current.meaningId
                val options = (distractors + correct).shuffled()

                generatedList.add(
                    AiGeneratedQuestion(
                        prompt = current.title,
                        subPrompt = "Rumus: ${current.formula}",
                        contextText = current.exampleJa,
                        options = options,
                        correctIndex = options.indexOf(correct),
                        explanation = "${current.explanationId}\nContoh: ${current.exampleJa} (${current.exampleId})"
                    )
                )
            }
        }

        AiQuestionType.SENTENCE.code -> {
            val vocabs = database.vocabDao().getVocabByLevel(jlptInt).first()
                .ifEmpty { database.vocabDao().getAllVocab().first() }
                .shuffled()
            val grammars = database.grammarDao().getAllGrammar().first().shuffled()

            for (i in 0 until targetCount.coerceAtMost(grammars.size)) {
                val g = grammars[i]
                val distractors = grammars.filter { it.id != g.id }.shuffled().take(3).map { it.exampleId }
                val correct = g.exampleId
                val options = (distractors + correct).shuffled()

                generatedList.add(
                    AiGeneratedQuestion(
                        prompt = g.exampleJa,
                        subPrompt = "Pahami makna dari kalimat Jepang berikut:",
                        contextText = g.exampleKana,
                        options = options,
                        correctIndex = options.indexOf(correct),
                        explanation = "Pola tata bahasa: ${g.title}\nArti: ${g.meaningId}"
                    )
                )
            }
        }

        AiQuestionType.STORY.code -> {
            val readingPassages = listOf(
                Triple(
                    "今日、私は東京の駅に行きました。電車はとても速くて便利です。駅の近くでおいしいラーメンを食べました。",
                    "Di mana orang tersebut makan ramen?",
                    listOf("Di dekat stasiun", "Di dalam kereta", "Di rumah teman", "Di sekolah")
                ),
                Triple(
                    "昨日は友達と一緒にお祭りに行きました。たくさんの屋台があって、きれいな花火を見ました。",
                    "Apa yang dilihat di festival bersama teman?",
                    listOf("Kembang api yang indah", "Buku baru", "Film bioskop", "Pameran lukisan")
                ),
                Triple(
                    "日本の春は桜がとてもきれいです。公園で家族とピクニックをして、写真をたくさん撮りました。",
                    "Apa yang dilakukan bersama keluarga di taman?",
                    listOf("Piknik dan berfoto", "Membeli pakaian baru", "Belajar di perpustakaan", "Bermain sepak bola")
                ),
                Triple(
                    "日本語の勉強は少し難しいですが、とても面白いです。毎日漢字と単語を練習しています。",
                    "Apa yang dilatih setiap hari untuk belajar bahasa Jepang?",
                    listOf("Kanji dan kosakata", "Menulis surat kabar", "Menyanyi lagu", "Bermain game")
                ),
                Triple(
                    "コンビニで温かいお茶とおにぎりを買いました。店員さんはとても親切でした。",
                    "Barang apa yang dibeli di minimarket (konbini)?",
                    listOf("Teh hangat dan onigiri", "Kopi dingin dan roti", "Payung dan majalah", "Bento dan buah")
                )
            )

            for (i in 0 until targetCount) {
                val passage = readingPassages[i % readingPassages.size]
                val options = passage.third.shuffled()
                generatedList.add(
                    AiGeneratedQuestion(
                        prompt = passage.second,
                        subPrompt = "Tema: $storyTopic • JLPT $jlptLevel Dokkai",
                        contextText = passage.first,
                        options = options,
                        correctIndex = options.indexOf(passage.third[0]),
                        explanation = "Berdasarkan teks bacaan: \"${passage.first}\""
                    )
                )
            }
        }
    }
    return generatedList
}
