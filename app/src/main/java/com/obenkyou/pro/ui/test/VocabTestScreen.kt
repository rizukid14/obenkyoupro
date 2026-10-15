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
import androidx.compose.foundation.layout.width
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
import androidx.compose.foundation.horizontalScroll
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
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import com.obenkyou.pro.data.ModuleFilterStore
import com.obenkyou.pro.domain.engine.MasteryColorMapper
import com.obenkyou.pro.ui.components.MasteryBar
import com.obenkyou.pro.ui.components.MasteryCountsRow
import com.obenkyou.pro.ObenkyouApp
import com.obenkyou.pro.data.AppDatabase
import com.obenkyou.pro.data.entity.VocabEntity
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
fun VocabTestScreen(
    submode: String, // "VOCAB_FIND" atau "VOCAB_RECOGNISE"
    database: AppDatabase,
    onBack: () -> Unit,
    onNavigateToLearnVocab: (String) -> Unit
) {
    val context = LocalContext.current
    val palette = LocalObenkyouPalette.current
    val soundManager = remember { ObenkyouApp.instance.soundEffectManager }
    val scope = rememberCoroutineScope()

    var selectedLevelValue by remember { mutableIntStateOf(ModuleFilterStore.getTestKanjiLevelValue(context)) }

    val vocabList by database.vocabDao().getAllVocab().collectAsState(initial = emptyList())
    val kanjiList by database.kanjiDao().getAllKanji().collectAsState(initial = emptyList())
    val kanjiMap = remember(kanjiList) { kanjiList.associateBy { it.kanji } }
    val userStats by database.userStatDao().getStatsByCategory("VOCAB").collectAsState(initial = emptyList())
    val statsMap = remember(userStats) { userStats.associateBy({ it.itemId }, { it.statisticalWeight }) }

    val activeVocabList = remember(vocabList, selectedLevelValue) {
        if (selectedLevelValue == 0) vocabList
        else vocabList.filter { it.jlptLevel == selectedLevelValue }
    }

    val vocabLevelCounts = remember(activeVocabList, statsMap) {
        MasteryColorMapper.calculateItemDistribution(
            itemKeys = activeVocabList.map { AppDatabase.statKey("VOCAB", it.word) },
            statsMap = statsMap
        )
    }

    val session = rememberTestSession("VOCAB", submode)
    var streak by remember { mutableIntStateOf(0) }

    var currentTargetVocab by remember { mutableStateOf<VocabEntity?>(null) }
    var choices by remember { mutableStateOf<List<VocabEntity>>(emptyList()) }
    var selectedChoice by remember { mutableStateOf<VocabEntity?>(null) }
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
        val pool = if (activeVocabList.isNotEmpty()) activeVocabList else vocabList
        if (pool.isEmpty()) return
        selectedChoice = null
        activeFeedback = null
        showConfetti = false

        val target = StatisticalWeightEngine.selectWeightedItem(pool) { item ->
            statsMap[AppDatabase.statKey("VOCAB", item.word)] ?: StatisticalWeightEngine.INITIAL_WEIGHT
        } ?: pool.random()

        currentTargetVocab = target
        choices = StatisticalWeightEngine.generateChoices(
            correctItem = target,
            pool = if (pool.size >= 4) pool else vocabList,
            totalChoices = 4,
            idProvider = { it.id }
        )
    }

    LaunchedEffect(activeVocabList) {
        if (activeVocabList.isNotEmpty() && (currentTargetVocab == null || !activeVocabList.contains(currentTargetVocab))) {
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
                                text = if (submode == "VOCAB_FIND") "Find Word (Pilihan Ganda)" else "Recognise Word",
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
                        onOpenLearn = { onNavigateToLearnVocab(it) },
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
                title = if (submode == "VOCAB_FIND") "Find Word (Pilihan Ganda)" else "Recognise Word",
                score = session.score,
                errors = session.errors,
                total = session.total,
                testedItems = session.testedItems,
                onRestart = { session.restart(); loadNewQuestion() },
                onFinish = { session.restart(); onBack() },
                onItemClick = { onNavigateToLearnVocab(it) }
            )
            return@Scaffold
        }
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
        ) {
            val target = currentTargetVocab
            if (target != null) {
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .verticalScroll(scrollState)
                        .padding(16.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    // Level Selector Quick Chips (JLPT - Scrollable horizontal agar tidak gepeng)
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState())
                            .padding(bottom = 10.dp),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        listOf(0, 5, 4, 3, 2, 1).forEach { lvl ->
                            val isSelected = selectedLevelValue == lvl
                            val label = if (lvl == 0) "Semua" else "JLPT N$lvl"
                            Box(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(10.dp))
                                    .background(if (isSelected) palette.primary else palette.surfaceVariant)
                                    .border(1.dp, if (isSelected) palette.primary else palette.outline.copy(alpha = 0.5f), RoundedCornerShape(10.dp))
                                    .clickable {
                                        if (selectedLevelValue != lvl) {
                                            selectedLevelValue = lvl
                                            ModuleFilterStore.setTestKanjiLevelValue(context, lvl)
                                            loadNewQuestion()
                                        }
                                    }
                                    .padding(horizontal = 14.dp, vertical = 7.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = label,
                                    fontSize = 12.sp,
                                    fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                                    color = if (isSelected) Color.White else palette.textPrimary
                                )
                            }
                        }
                    }

                    // Card Ringkasan Statistical Weight & Penguasaan Level Aktif
                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(bottom = 12.dp),
                        shape = RoundedCornerShape(12.dp),
                        colors = CardDefaults.cardColors(containerColor = palette.surface),
                        border = BorderStroke(1.dp, palette.outline.copy(alpha = 0.35f))
                    ) {
                        Column(modifier = Modifier.padding(10.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = "Penguasaan: ${vocabLevelCounts.masteredCount}/${vocabLevelCounts.totalCount} Mahir",
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = palette.textPrimary
                                )
                                Text(
                                    text = "${vocabLevelCounts.progressPercentage}%",
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = palette.masteryMastered
                                )
                            }
                            Spacer(modifier = Modifier.height(6.dp))
                            MasteryBar(counts = vocabLevelCounts, height = 8)
                            Spacer(modifier = Modifier.height(6.dp))
                            MasteryCountsRow(counts = vocabLevelCounts, compact = true)
                        }
                    }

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

                    // Prompt Card dengan transisi AnimatedContent lembut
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
                            label = "vocab_prompt_anim"
                        ) { currentTarget ->
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(20.dp),
                                horizontalAlignment = Alignment.CenterHorizontally
                            ) {
                                if (submode == "VOCAB_FIND") {
                                    Text(
                                        text = "PILIH KOSAKATA JEPANG YANG TEPAT:",
                                        fontSize = 11.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = palette.primary
                                    )
                                    Spacer(modifier = Modifier.height(8.dp))
                                    Text(
                                        text = currentTarget.meaningId,
                                        fontSize = 22.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = palette.textPrimary,
                                        textAlign = TextAlign.Center
                                    )
                                    Text(
                                        text = currentTarget.meaningEn,
                                        fontSize = 13.sp,
                                        color = palette.textSecondary
                                    )
                                } else {
                                    Text(
                                        text = currentTarget.word,
                                        fontSize = 38.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = palette.onyomiColor
                                    )
                                    Spacer(modifier = Modifier.height(4.dp))
                                    Text(
                                        text = "${currentTarget.readingKana} (${currentTarget.readingRomaji})",
                                        fontSize = 15.sp,
                                        fontWeight = FontWeight.SemiBold,
                                        color = palette.kunyomiColor
                                    )
                                }
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(14.dp))

                    Text(
                        text = "Pilih jawaban di bawah:",
                        fontSize = 12.sp,
                        color = palette.textSecondary,
                        modifier = Modifier.padding(bottom = 8.dp)
                    )

                    // Pilihan Ganda Kosakata
                    Column(
                        modifier = Modifier.fillMaxWidth(),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        choices.forEach { choice ->
                            val isSelected = selectedChoice?.id == choice.id
                            val isTarget = choice.id == target.id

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
                                    .bounce()
                                    .clickable(enabled = selectedChoice == null) {
                                        selectedChoice = choice
                                        val isCorrect = choice.id == target.id

                                        session.record(isCorrect)
                                        if (isCorrect) {
                                            streak++
                                            soundManager.playCorrectChime()
                                            if (streak % 5 == 0) soundManager.playStreakFanfare()
                                            showConfetti = true
                                            floatingText = if (streak >= 3) "x$streak COMBO!" else "+100 XP"
                                            ObenkyouApp.instance.onCorrectAnswer()
                                            scope.launch {
                                                val res = database.recordAnswer("VOCAB", target.word, true)
                                                session.recordItemResult(
                                                    itemId = target.word,
                                                    displayName = target.word,
                                                    subtext = "${target.readingKana} • ${target.meaningId}",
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
                                                val res = database.recordAnswer("VOCAB", target.word, false)
                                                session.recordItemResult(
                                                    itemId = target.word,
                                                    displayName = target.word,
                                                    subtext = "${target.readingKana} • ${target.meaningId}",
                                                    wasCorrect = false,
                                                    oldWeight = res.oldWeight,
                                                    newWeight = res.newWeight
                                                )
                                            }
                                        }

                                        activeFeedback = AnswerFeedbackData(
                                            isCorrect = isCorrect,
                                            selectedItem = choice.word,
                                            readingKana = choice.readingKana,
                                            readingRomaji = choice.readingRomaji,
                                            meaningId = choice.meaningId,
                                            meaningEn = choice.meaningEn,
                                            kanjiComponents = choice.getKanjiList(),
                                            correctItem = if (!isCorrect) target.word else null,
                                            correctMeaningId = if (!isCorrect) target.meaningId else null,
                                            correctMeaningEn = if (!isCorrect) target.meaningEn else null,
                                            correctReadingKana = if (!isCorrect) target.readingKana else null,
                                            correctReadingRomaji = if (!isCorrect) target.readingRomaji else null
                                        )
                                    },
                                shape = RoundedCornerShape(14.dp),
                                colors = CardDefaults.cardColors(containerColor = cardBg),
                                border = BorderStroke(1.5.dp, cardBorder),
                                elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
                            ) {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(14.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    if (submode == "VOCAB_FIND") {
                                        Text(
                                            text = choice.word,
                                            fontSize = 22.sp,
                                            fontWeight = FontWeight.Bold,
                                            color = palette.textPrimary
                                        )
                                        Spacer(modifier = Modifier.width(10.dp))
                                        Text(
                                            text = choice.readingKana,
                                            fontSize = 14.sp,
                                            color = palette.kunyomiColor
                                        )
                                    } else {
                                        Column {
                                            Text(
                                                text = choice.meaningId,
                                                fontSize = 15.sp,
                                                fontWeight = FontWeight.Bold,
                                                color = palette.textPrimary
                                            )
                                            Text(
                                                text = choice.meaningEn,
                                                fontSize = 12.sp,
                                                color = palette.textSecondary
                                            )
                                        }
                                    }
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
            contextType = "VOCAB",
            onDismiss = { showAiSensei = false }
        )
    }
}
