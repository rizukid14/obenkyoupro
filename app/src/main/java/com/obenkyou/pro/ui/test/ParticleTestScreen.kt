package com.obenkyou.pro.ui.test

import androidx.compose.foundation.BorderStroke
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
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.obenkyou.pro.ObenkyouApp
import com.obenkyou.pro.data.AppDatabase
import com.obenkyou.pro.data.entity.ParticleEntity
import com.obenkyou.pro.domain.engine.StatisticalWeightEngine
import com.obenkyou.pro.ui.components.AiSenseiModal
import com.obenkyou.pro.ui.components.AnswerFeedbackData
import com.obenkyou.pro.ui.components.BottomAnswerDrawer
import com.obenkyou.pro.ui.components.ComboStreakBadge
import com.obenkyou.pro.ui.components.ConfettiParticleBurst
import com.obenkyou.pro.ui.components.FloatingScorePopup
import com.obenkyou.pro.ui.components.bounce
import com.obenkyou.pro.ui.theme.LocalObenkyouPalette
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ParticleTestScreen(
    database: AppDatabase,
    onBack: () -> Unit,
    onNavigateToLearnParticles: () -> Unit
) {
    val palette = LocalObenkyouPalette.current
    val soundManager = remember { ObenkyouApp.instance.soundEffectManager }
    val scope = rememberCoroutineScope()

    val particleList by database.particleDao().getAllParticles().collectAsState(initial = emptyList())
    val kanjiList by database.kanjiDao().getAllKanji().collectAsState(initial = emptyList())
    val kanjiMap = remember(kanjiList) { kanjiList.associateBy { it.kanji } }
    val userStats by database.userStatDao().getStatsByCategory("PARTICLE").collectAsState(initial = emptyList())
    val statsMap = remember(userStats) { userStats.associateBy({ it.itemId }, { it.statisticalWeight }) }

    val session = rememberTestSession("PARTICLE", "QUIZ")
    var streak by remember { mutableIntStateOf(0) }

    var currentTarget by remember { mutableStateOf<ParticleEntity?>(null) }
    var choices by remember { mutableStateOf<List<String>>(emptyList()) }
    var selectedChoice by remember { mutableStateOf<String?>(null) }
    var activeFeedback by remember { mutableStateOf<AnswerFeedbackData?>(null) }

    var showConfetti by remember { mutableStateOf(false) }
    var floatingText by remember { mutableStateOf("") }
    var showAiSensei by remember { mutableStateOf(false) }
    var aiTargetItem by remember { mutableStateOf("") }

    val scrollState = rememberScrollState()

    // Auto snap scroll ke bawah saat popup feedback muncul agar tidak menutupi pilihan jawaban
    LaunchedEffect(activeFeedback) {
        if (activeFeedback != null) {
            kotlinx.coroutines.delay(80)
            scrollState.animateScrollTo(
                value = scrollState.maxValue,
                animationSpec = spring(
                    dampingRatio = Spring.DampingRatioLowBouncy,
                    stiffness = Spring.StiffnessMediumLow
                )
            )
            if (scrollState.value < scrollState.maxValue) {
                scrollState.animateScrollTo(
                    value = scrollState.maxValue,
                    animationSpec = spring(
                        dampingRatio = Spring.DampingRatioNoBouncy,
                        stiffness = Spring.StiffnessMedium
                    )
                )
            }
        } else {
            scrollState.animateScrollTo(
                value = 0,
                animationSpec = spring(
                    dampingRatio = Spring.DampingRatioNoBouncy,
                    stiffness = Spring.StiffnessMediumLow
                )
            )
        }
    }

    fun loadNewQuestion() {
        if (particleList.isEmpty()) return
        selectedChoice = null
        activeFeedback = null
        showConfetti = false

        val target = StatisticalWeightEngine.selectWeightedItem(particleList) { item ->
            statsMap[AppDatabase.statKey("PARTICLE", item.particle)] ?: StatisticalWeightEngine.INITIAL_WEIGHT
        } ?: particleList.random()

        currentTarget = target
        choices = target.getOptionsList().shuffled()
    }

    LaunchedEffect(particleList) {
        if (particleList.isNotEmpty() && currentTarget == null) {
            loadNewQuestion()
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column {
                            Text(
                                text = "Benar: ${session.score}   Salah: ${session.errors}",
                                fontSize = 14.sp,
                                fontWeight = FontWeight.Bold,
                                color = palette.textPrimary
                            )
                            Text(
                                text = "Tes Partikel Isian Rumpang",
                                fontSize = 11.sp,
                                color = palette.textSecondary
                            )
                        }
                        Text(
                            text = "${session.index}/${session.total}",
                            fontWeight = FontWeight.Bold,
                            fontSize = 16.sp,
                            color = palette.primary
                        )
                    }
                },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(imageVector = Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back", tint = palette.textPrimary)
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = palette.background)
            )
        },
        bottomBar = {
            if (!session.finished) {
                activeFeedback?.let { feedback ->
                    BottomAnswerDrawer(
                        feedback = feedback,
                        allKanjiMap = kanjiMap,
                        onOpenLearn = { onNavigateToLearnParticles() },
                        onNextQuestion = {
                            if (session.isComplete) session.finish() else loadNewQuestion()
                        },
                        onAskAi = {
                            aiTargetItem = it
                            showAiSensei = true
                        },
                        onExpandedChange = { expanded ->
                            if (expanded) {
                                scope.launch {
                                    kotlinx.coroutines.delay(100)
                                    scrollState.animateScrollTo(
                                        value = scrollState.maxValue,
                                        animationSpec = spring(
                                            dampingRatio = Spring.DampingRatioLowBouncy,
                                            stiffness = Spring.StiffnessMediumLow
                                        )
                                    )
                                }
                            }
                        }
                    )
                }
            }
        },
        containerColor = palette.background
    ) { paddingValues ->
        if (session.finished) {
            TestResultScreen(
                title = "Tes Partikel Isian Rumpang",
                score = session.score,
                errors = session.errors,
                total = session.total,
                testedItems = session.testedItems,
                onRestart = { session.restart(); loadNewQuestion() },
                onFinish = { session.restart(); onBack() }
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
                            .padding(bottom = 6.dp)
                    ) {
                        ComboStreakBadge(
                            streakCount = streak,
                            modifier = Modifier.align(Alignment.CenterStart)
                        )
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
                                val maskedSentence = currentTarget.exampleJa.replace(currentTarget.particle, " ? ")
                                Text(
                                    text = maskedSentence,
                                    fontSize = 24.sp,
                                    fontWeight = FontWeight.Bold,
                                    textAlign = TextAlign.Center,
                                    color = palette.textPrimary
                                )
                                Spacer(modifier = Modifier.height(6.dp))
                                Text(
                                    text = currentTarget.exampleId,
                                    fontSize = 14.sp,
                                    color = palette.textSecondary,
                                    textAlign = TextAlign.Center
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
                        modifier = Modifier.fillMaxWidth(),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        choices.forEach { choice ->
                            val isSelected = selectedChoice == choice
                            val isTarget = choice == target.particle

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

                            Card(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(65.dp)
                                    .bounce()
                                    .clickable(enabled = selectedChoice == null) {
                                        selectedChoice = choice
                                        val isCorrect = choice == target.particle

                                        session.record(isCorrect)
                                        if (isCorrect) {
                                            streak++
                                            soundManager.playCorrectChime()
                                            if (streak % 5 == 0) soundManager.playStreakFanfare()
                                            showConfetti = true
                                            floatingText = if (streak >= 3) "x$streak COMBO!" else "+100 XP"
                                            ObenkyouApp.instance.onCorrectAnswer()
                                            scope.launch {
                                                val res = database.recordAnswer("PARTICLE", target.particle, true)
                                                session.recordItemResult(
                                                    itemId = target.particle,
                                                    displayName = target.particle,
                                                    subtext = target.functionSummary,
                                                    wasCorrect = true,
                                                    oldWeight = res.oldWeight,
                                                    newWeight = res.newWeight
                                                )
                                            }
                                        } else {
                                            streak = 0
                                            soundManager.playWrongThud()
                                            ObenkyouApp.instance.onWrongAnswer()
                                            scope.launch {
                                                val res = database.recordAnswer("PARTICLE", target.particle, false)
                                                session.recordItemResult(
                                                    itemId = target.particle,
                                                    displayName = target.particle,
                                                    subtext = target.functionSummary,
                                                    wasCorrect = false,
                                                    oldWeight = res.oldWeight,
                                                    newWeight = res.newWeight
                                                )
                                            }
                                        }

                                        activeFeedback = AnswerFeedbackData(
                                            isCorrect = isCorrect,
                                            selectedItem = choice,
                                            readingKana = target.exampleKana,
                                            readingRomaji = target.exampleRomaji,
                                            meaningId = target.functionSummary,
                                            meaningEn = target.explanationId,
                                            correctItem = if (!isCorrect) target.particle else null,
                                            correctMeaningId = if (!isCorrect) target.functionSummary else null,
                                            correctMeaningEn = if (!isCorrect) target.explanationId else null
                                        )
                                    },
                                shape = RoundedCornerShape(14.dp),
                                colors = CardDefaults.cardColors(containerColor = cardBg),
                                border = BorderStroke(1.5.dp, cardBorder),
                                elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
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
                        }
                    }

                    Spacer(modifier = Modifier.height(100.dp))
                }
            }

            ConfettiParticleBurst(trigger = showConfetti)
        }
    }

    if (showAiSensei) {
        AiSenseiModal(
            contextItem = aiTargetItem,
            contextType = "PARTICLE",
            onDismiss = { showAiSensei = false }
        )
    }
}
