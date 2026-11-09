package com.obenkyou.pro.ui.test

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.ExperimentalFoundationApi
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
import androidx.compose.foundation.layout.offset
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.relocation.BringIntoViewRequester
import androidx.compose.foundation.relocation.bringIntoViewRequester
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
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
import androidx.compose.runtime.mutableIntStateOf
import androidx.activity.compose.BackHandler
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.zIndex
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.obenkyou.pro.ObenkyouApp
import com.obenkyou.pro.data.AppDatabase
import com.obenkyou.pro.data.HistoryEntry
import com.obenkyou.pro.data.HistoryStore
import com.obenkyou.pro.data.entity.ParticleEntity
import com.obenkyou.pro.data.entity.QuizQuestionEntity
import com.obenkyou.pro.domain.engine.KanaRomajiConverter
import com.obenkyou.pro.domain.engine.StatisticalWeightEngine
import com.obenkyou.pro.domain.engine.XpEngine
import com.obenkyou.pro.ui.components.AiSenseiModal
import com.obenkyou.pro.ui.components.AnswerFeedbackData
import com.obenkyou.pro.ui.components.BottomAnswerDrawer
import com.obenkyou.pro.ui.components.ComboStreakBadge
import com.obenkyou.pro.ui.components.ConfettiParticleBurst
import com.obenkyou.pro.ui.components.FloatingScorePopup
import com.obenkyou.pro.ui.components.FloatingStreakPopup
import com.obenkyou.pro.ui.components.QuizTopBar
import com.obenkyou.pro.ui.components.bounce
import com.obenkyou.pro.ui.animations.AttentionAnimation
import com.obenkyou.pro.ui.animations.attention
import com.obenkyou.pro.ui.components.bounceClick
import com.obenkyou.pro.ui.learn.ParticleListScreen
import com.obenkyou.pro.ui.theme.LocalObenkyouPalette
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class, ExperimentalFoundationApi::class)
@Composable
fun ParticleTestScreen(
    database: AppDatabase,
    onBack: () -> Unit,
    onNavigateToLearnParticles: () -> Unit
) {
    val context = LocalContext.current
    val palette = LocalObenkyouPalette.current
    val soundManager = remember { ObenkyouApp.instance.soundEffectManager }
    val scope = rememberCoroutineScope()

    val particleList by database.particleDao().getAllParticles().collectAsState(initial = emptyList())
    val quizQuestions by database.quizQuestionDao().getQuestionsByModule("PARTICLE").collectAsState(initial = emptyList())
    val kanjiList by database.kanjiDao().getAllKanji().collectAsState(initial = emptyList())
    val kanjiMap = remember(kanjiList) { kanjiList.associateBy { it.kanji } }
    val userStats by database.userStatDao().getStatsByCategory("PARTICLE").collectAsState(initial = emptyList())
    val statsMap = remember(userStats) { userStats.associateBy({ it.itemId }, { it.statisticalWeight }) }
    val statsEntityMap = remember(userStats) { userStats.associateBy { it.itemId } }

    val targetTotalQuestions = remember(particleList, quizQuestions) {
        val prefCount = com.obenkyou.pro.data.AppPreferences.getTestQuestionCount(context)
        val poolSize = if (quizQuestions.isNotEmpty()) quizQuestions.size else particleList.size
        if (poolSize > 0) minOf(prefCount, poolSize) else prefCount
    }

    val session = rememberTestSession("PARTICLE", "QUIZ", customTotal = targetTotalQuestions)
    var streak by remember { mutableIntStateOf(0) }

    var currentTarget by remember { mutableStateOf<ParticleEntity?>(null) }
    var currentQuestion by remember { mutableStateOf<QuizQuestionEntity?>(null) }
    var currentCorrectAnswer by remember { mutableStateOf("") }
    var testedQuestionIds by remember { mutableStateOf(setOf<String>()) }
    var choices by remember { mutableStateOf<List<String>>(emptyList()) }
    var selectedChoice by remember { mutableStateOf<String?>(null) }
    var activeFeedback by remember { mutableStateOf<AnswerFeedbackData?>(null) }

    var showConfetti by remember { mutableStateOf(false) }
    var floatingText by remember { mutableStateOf("") }
    var showAiSensei by remember { mutableStateOf(false) }
    var aiTargetItem by remember { mutableStateOf("") }
    var overlayShowParticles by remember { mutableStateOf(false) }

    val scrollState = rememberScrollState()
    val bringIntoViewRequester = remember { BringIntoViewRequester() }

    // Setelah menjawab, gulir minimal agar pilihan jawaban (termasuk jawaban benar)
    // terlihat di atas drawer jawaban (tanpa menggeser pertanyaan keluar layar).
    LaunchedEffect(activeFeedback) {
        if (activeFeedback != null) {
            kotlinx.coroutines.delay(160)
            runCatching { bringIntoViewRequester.bringIntoView() }
        }
    }

    fun loadNewQuestion() {
        if (particleList.isEmpty() && quizQuestions.isEmpty()) return
        selectedChoice = null
        activeFeedback = null
        showConfetti = false

        if (quizQuestions.isNotEmpty()) {
            val available = quizQuestions.filter { it.id !in testedQuestionIds }
            val pool = if (available.isNotEmpty()) available else quizQuestions
            val chosen = StatisticalWeightEngine.selectWeightedItem(pool) { q ->
                statsMap[AppDatabase.statKey("PARTICLE", q.targetItemId)] ?: StatisticalWeightEngine.INITIAL_WEIGHT
            } ?: pool.random()

            currentQuestion = chosen
            testedQuestionIds = testedQuestionIds + chosen.id
            val target = particleList.find { it.particle == chosen.targetItemId } ?: particleList.firstOrNull()
            currentTarget = target
            currentCorrectAnswer = chosen.correctAnswer
            choices = chosen.getOptionsList().shuffled()
        } else {
            val testedParticles = session.testedItems.map { it.itemId }.toSet()
            val availableList = particleList.filter { it.particle !in testedParticles }
            val pool = if (availableList.isNotEmpty()) availableList else particleList

            val target = StatisticalWeightEngine.selectWeightedItem(pool) { item ->
                statsMap[AppDatabase.statKey("PARTICLE", item.particle)] ?: StatisticalWeightEngine.INITIAL_WEIGHT
            } ?: pool.random()

            currentTarget = target
            currentQuestion = null
            currentCorrectAnswer = target.particle
            choices = target.getOptionsList().shuffled()
        }
    }

    LaunchedEffect(particleList, quizQuestions) {
        if ((particleList.isNotEmpty() || quizQuestions.isNotEmpty()) && currentTarget == null) {
            loadNewQuestion()
        }
    }

    // Popup lanjutkan/mulai ulang sesi + peringatan simpan/buang progres saat keluar tes.
    val handleBack = rememberTestExitGuard(
        session = session,
        moduleLabel = "Partikel — Isian Rumpang",
        onExit = onBack
    )

    Box(modifier = Modifier.fillMaxSize()) {
    Scaffold(
        topBar = {
            if (!session.finished) {
                QuizTopBar(
                    title = "Tes Partikel",
                    subtitle = "Isian Rumpang (Grammar)",
                    score = session.score,
                    errors = session.errors,
                    currentIndex = session.index,
                    totalQuestions = session.total,
                    onBack = handleBack,
                    streak = streak
                )
            } else {
                TopAppBar(
                    title = {
                        Text(
                            text = "Hasil Sesi Tes",
                            fontSize = 18.sp,
                            fontWeight = FontWeight.Bold,
                            color = palette.textPrimary
                        )
                    },
                    navigationIcon = {
                        IconButton(onClick = { session.restart(); onBack() }) {
                            Icon(imageVector = Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Kembali", tint = palette.textPrimary)
                        }
                    },
                    colors = TopAppBarDefaults.topAppBarColors(containerColor = palette.background)
                )
            }
        },
        bottomBar = {
            if (!session.finished) {
                activeFeedback?.let { feedback ->
                    BottomAnswerDrawer(
                        feedback = feedback,
                        allKanjiMap = kanjiMap,
                        onOpenLearn = { overlayShowParticles = true },
                        externalCancelAutoNext = overlayShowParticles || showAiSensei,
                        onNextQuestion = {
                            if (session.isComplete) {
                                session.finish()
                                ObenkyouApp.instance.appScope.launch {
                                    database.commitSessionAnswers("PARTICLE", session.testedItems)
                                }
                                HistoryStore.appendAll(
                                    context,
                                    session.testedItems.map {
                                        HistoryEntry(
                                            itemId = it.itemId,
                                            displayName = it.displayName,
                                            category = "PARTICLE",
                                            correct = it.wasCorrect,
                                            correctAnswer = it.correctAnswer,
                                            selectedAnswer = it.selectedAnswer,
                                            timestamp = it.timestamp
                                        )
                                    }
                                )
                            } else {
                                loadNewQuestion()
                            }
                        },
                        onAskAi = {
                            aiTargetItem = currentQuestion?.targetItemId ?: it
                            showAiSensei = true
                        }
                    )
                }
            }
        },
        containerColor = palette.background
    ) { paddingValues ->
        if (session.finished) {
            TestResultScreen(
                modifier = Modifier.padding(paddingValues),
                title = "Tes Partikel Isian Rumpang",
                score = session.score,
                errors = session.errors,
                total = session.total,
                testedItems = session.testedItems,
                inputSessionBonus = session.sessionBonus,
                onRestart = { testedQuestionIds = emptySet(); session.restart(); loadNewQuestion() },
                onFinish = { session.restart(); onBack() },
                sessionCategory = session.category,
                sessionMode = session.mode
            )
            return@Scaffold
        }
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
        ) {
            val target = currentTarget
            if (target != null) {
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .verticalScroll(scrollState)
                        .padding(16.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(bottom = 4.dp)
                    ) {
                        FloatingScorePopup(
                            text = floatingText,
                            trigger = showConfetti,
                            modifier = Modifier.align(Alignment.Center)
                        )
                    }

                    // Kalimat Rumpang Card dengan transisi AnimatedContent lembut
                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 8.dp),
                        shape = RoundedCornerShape(20.dp),
                        colors = CardDefaults.cardColors(containerColor = palette.surface),
                        border = BorderStroke(1.5.dp, palette.outline),
                        elevation = CardDefaults.cardElevation(defaultElevation = 3.dp)
                    ) {
                        AnimatedContent(
                            targetState = target,
                            transitionSpec = {
                                (slideInHorizontally(
                                    initialOffsetX = { 50 },
                                    animationSpec = spring(dampingRatio = Spring.DampingRatioNoBouncy, stiffness = Spring.StiffnessMediumLow)
                                ) + fadeIn(animationSpec = tween(220, easing = FastOutSlowInEasing))) togetherWith
                                (slideOutHorizontally(
                                    targetOffsetX = { -50 },
                                    animationSpec = spring(dampingRatio = Spring.DampingRatioNoBouncy, stiffness = Spring.StiffnessMediumLow)
                                ) + fadeOut(animationSpec = tween(180, easing = FastOutSlowInEasing)))
                            },
                            label = "particle_prompt_anim"
                        ) { currentTarget ->
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(22.dp),
                                horizontalAlignment = Alignment.CenterHorizontally
                            ) {
                                Text(
                                    text = "LENGKAPI PARTIKEL YANG TEPAT:",
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = palette.primary
                                )
                                Spacer(modifier = Modifier.height(10.dp))
                                val rawSentence = currentQuestion?.questionJa ?: currentTarget.exampleJa.replace(currentTarget.particle, " [ ___ ] ")
                                val maskedSentence = rawSentence.replace(Regex("""\[\s*_{2,}\s*\]"""), "[ ___ ]")
                                val sentenceTranslation = currentQuestion?.translationId ?: currentTarget.exampleId
                                Text(
                                    text = maskedSentence,
                                    fontSize = 22.sp,
                                    fontWeight = FontWeight.Bold,
                                    textAlign = TextAlign.Center,
                                    color = palette.textPrimary,
                                    lineHeight = 30.sp
                                )
                                Spacer(modifier = Modifier.height(8.dp))
                                Text(
                                    text = sentenceTranslation,
                                    fontSize = 14.sp,
                                    color = palette.textSecondary,
                                    textAlign = TextAlign.Center,
                                    lineHeight = 20.sp
                                )
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(16.dp))

                    Text(
                        text = "Pilih partikel:",
                        fontSize = 12.sp,
                        color = palette.textSecondary,
                        modifier = Modifier.padding(bottom = 10.dp)
                    )

                    // 4 Tombol Pilihan Partikel
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .bringIntoViewRequester(bringIntoViewRequester),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        choices.forEach { choice ->
                            val isSelected = selectedChoice == choice
                            val isTarget = choice == currentCorrectAnswer

                            val targetBg = when {
                                selectedChoice != null && isTarget -> palette.success.copy(alpha = 0.15f)
                                isSelected && !isTarget -> palette.danger.copy(alpha = 0.15f)
                                else -> palette.surface
                            }
                            val cardBg by animateColorAsState(
                                targetValue = targetBg,
                                animationSpec = tween(220, easing = FastOutSlowInEasing),
                                label = "choice_bg"
                            )

                            val targetBorder = when {
                                selectedChoice != null && isTarget -> palette.success
                                isSelected && !isTarget -> palette.danger
                                else -> palette.outline
                            }
                            val cardBorder by animateColorAsState(
                                targetValue = targetBorder,
                                animationSpec = tween(220, easing = FastOutSlowInEasing),
                                label = "choice_border"
                            )

                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .zIndex(if (isTarget && selectedChoice != null) 30f else 1f),
                                contentAlignment = Alignment.Center
                            ) {
                                Box(
                                    modifier = Modifier
                                        .attention(
                                        trigger = when {
                                            selectedChoice == null -> null
                                            isTarget -> "correct"
                                            isSelected -> "wrong"
                                            else -> null
                                        },
                                        animation = if (isSelected && !isTarget) AttentionAnimation.SHAKE else AttentionAnimation.TADA
                                    )
                                    .fillMaxWidth()
                                    .height(65.dp)
                                    .bounceClick(enabled = selectedChoice == null) {
                                        selectedChoice = choice
                                        val isCorrect = choice == currentCorrectAnswer
                                        val targetKey = currentQuestion?.targetItemId ?: target.particle

                                        session.record(isCorrect)
                                        if (isCorrect) {
                                            streak++
                                            if (streak % 5 == 0) {
                                                soundManager.playStreakFanfare()
                                            } else {
                                                soundManager.playCorrectChime(streak)
                                            }
                                            showConfetti = true
                                            val statKey = AppDatabase.statKey("PARTICLE", targetKey)
                                            val stat = statsEntityMap[statKey]
                                            val prevCorrect = stat?.correctCount ?: 0
                                            val prevWrong = stat?.wrongCount ?: 0
                                            val oldWeight = stat?.statisticalWeight ?: StatisticalWeightEngine.INITIAL_WEIGHT
                                            val newWeight = StatisticalWeightEngine.calculateCorrectWeight(oldWeight, prevCorrect, prevWrong)
                                            val isMastered = oldWeight < 20
                                            val awardedXp = ObenkyouApp.instance.onCorrectAnswer(
                                                baseXp = XpEngine.getBaseXp(XpEngine.Module.PARTICLE),
                                                isAlreadyMastered = isMastered
                                            )
                                            floatingText = when {
                                                isMastered -> if (streak >= 3) "x$streak COMBO! (Mahir)" else "Mahir (0 XP)"
                                                streak >= 3 -> "x$streak COMBO! +${awardedXp} XP"
                                                else -> "+${awardedXp} XP"
                                            }
                                            session.recordItemResult(
                                                itemId = targetKey,
                                                displayName = targetKey,
                                                subtext = currentQuestion?.translationId ?: target.functionSummary,
                                                wasCorrect = true,
                                                oldWeight = oldWeight,
                                                newWeight = newWeight,
                                                correctAnswer = currentCorrectAnswer,
                                                selectedAnswer = choice,
                                                earnedXp = awardedXp
                                            )
                                        } else {
                                            streak = 0
                                            showConfetti = false
                                            soundManager.playWrongThud()
                                            ObenkyouApp.instance.onWrongAnswer()
                                            val statKey = AppDatabase.statKey("PARTICLE", targetKey)
                                            val stat = statsEntityMap[statKey]
                                            val prevCorrect = stat?.correctCount ?: 0
                                            val prevWrong = stat?.wrongCount ?: 0
                                            val oldWeight = stat?.statisticalWeight ?: StatisticalWeightEngine.INITIAL_WEIGHT
                                            val newWeight = StatisticalWeightEngine.calculateWrongWeight(oldWeight, prevCorrect, prevWrong)
                                            session.recordItemResult(
                                                itemId = targetKey,
                                                displayName = targetKey,
                                                subtext = currentQuestion?.translationId ?: target.functionSummary,
                                                wasCorrect = false,
                                                oldWeight = oldWeight,
                                                newWeight = newWeight,
                                                correctAnswer = currentCorrectAnswer,
                                                selectedAnswer = choice,
                                                earnedXp = 0
                                            )
                                        }

                                        val rawJa = currentQuestion?.questionJa ?: target.exampleJa.replace(target.particle, "【$currentCorrectAnswer】")
                                        val filledJa = rawJa.replace(Regex("""\[\s*_{2,}\s*\]|\[\s*___\s*\]"""), "【$currentCorrectAnswer】")
                                        val rawKana = currentQuestion?.questionKana ?: target.exampleKana.replace(target.particle, " $currentCorrectAnswer ")
                                        val kanaForRomaji = rawKana.replace(Regex("""\[\s*_{2,}\s*\]|\[\s*___\s*\]"""), " $currentCorrectAnswer ")
                                        val filledRomaji = KanaRomajiConverter.toRomaji(kanaForRomaji)

                                        activeFeedback = AnswerFeedbackData(
                                            isCorrect = isCorrect,
                                            selectedItem = choice,
                                            readingKana = filledJa,
                                            readingRomaji = filledRomaji,
                                            meaningId = currentQuestion?.translationId ?: target.functionSummary,
                                            meaningEn = currentQuestion?.explanation ?: target.explanationId,
                                            correctItem = if (!isCorrect) currentCorrectAnswer else null,
                                            correctMeaningId = if (!isCorrect) (currentQuestion?.translationId ?: target.functionSummary) else null,
                                            correctMeaningEn = if (!isCorrect) (currentQuestion?.explanation ?: target.explanationId) else null
                                        )
                                    }
                                    .clip(RoundedCornerShape(14.dp))
                                    .background(cardBg)
                                    .border(BorderStroke(1.5.dp, cardBorder), RoundedCornerShape(14.dp)),
                                contentAlignment = Alignment.Center
                            ) {
                                        Box(
                                            modifier = Modifier.fillMaxSize(),
                                            contentAlignment = Alignment.Center
                                        ) {
                                            Text(
                                                text = choice,
                                                fontSize = 28.sp,
                                                fontWeight = FontWeight.Bold,
                                                color = when {
                                                    selectedChoice != null && isTarget -> palette.success
                                                    isSelected && !isTarget -> palette.danger
                                                    else -> palette.onyomiColor
                                                }
                                            )
                                        }
                                }

                                // Streak Popup tepat menempel di atas kartu jawaban yang benar
                                if (isTarget && selectedChoice != null && streak >= 2) {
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

                    Spacer(modifier = Modifier.height(16.dp))
                }
            }
        }
    }

        // Root overlays (Layering teratas: di atas Scaffold dan BottomAnswerDrawer)
        ConfettiParticleBurst(trigger = showConfetti)



        if (overlayShowParticles) {
            ParticleListScreen(
                database = database,
                onBack = { overlayShowParticles = false }
            )
        }
    }

    BackHandler(enabled = overlayShowParticles) { overlayShowParticles = false }

    if (showAiSensei) {
        AiSenseiModal(
            contextItem = aiTargetItem,
            contextType = "PARTICLE",
            onDismiss = { showAiSensei = false }
        )
    }
}
