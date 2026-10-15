package com.obenkyou.pro.ui.test

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.ui.draw.clip
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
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
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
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
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.obenkyou.pro.ObenkyouApp
import com.obenkyou.pro.data.AppDatabase
import com.obenkyou.pro.data.ModuleFilterStore
import com.obenkyou.pro.data.entity.KanjiEntity
import com.obenkyou.pro.domain.engine.MasteryColorMapper
import com.obenkyou.pro.domain.engine.StatisticalWeightEngine
import com.obenkyou.pro.ui.components.MasteryBar
import com.obenkyou.pro.ui.components.MasteryCountsRow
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
fun FindKanjiTestScreen(
    database: AppDatabase,
    onBack: () -> Unit,
    onNavigateToLearnKanji: (String) -> Unit
) {
    val context = LocalContext.current
    val palette = LocalObenkyouPalette.current
    val soundManager = remember { ObenkyouApp.instance.soundEffectManager }
    val scope = rememberCoroutineScope()

    // State level filter (persisten)
    var levelType by remember { mutableStateOf(ModuleFilterStore.getTestKanjiLevelType(context)) }
    var selectedLevelValue by remember { mutableIntStateOf(ModuleFilterStore.getTestKanjiLevelValue(context)) }

    val kanjiList by database.kanjiDao().getAllKanji().collectAsState(initial = emptyList())
    val userStats by database.userStatDao().getStatsByCategory("KANJI").collectAsState(initial = emptyList())
    val statsMap = remember(userStats) { userStats.associateBy({ it.itemId }, { it.statisticalWeight }) }
    val kanjiMap = remember(kanjiList) { kanjiList.associateBy { it.kanji } }

    val activeKanjiList = remember(kanjiList, levelType, selectedLevelValue) {
        if (selectedLevelValue == 0) kanjiList
        else when (levelType) {
            "JLPT" -> kanjiList.filter { it.jlptLevel == selectedLevelValue }
            else -> kanjiList.filter { it.grade == selectedLevelValue }
        }
    }

    val kanjiLevelCounts = remember(activeKanjiList, statsMap) {
        MasteryColorMapper.calculateItemDistribution(
            itemKeys = activeKanjiList.map { AppDatabase.statKey("KANJI", it.kanji) },
            statsMap = statsMap
        )
    }

    val session = rememberTestSession("KANJI", "FIND")
    var streak by remember { mutableIntStateOf(0) }

    var currentTargetKanji by remember { mutableStateOf<KanjiEntity?>(null) }
    var choices by remember { mutableStateOf<List<KanjiEntity>>(emptyList()) }
    var selectedChoice by remember { mutableStateOf<KanjiEntity?>(null) }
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
        val pool = if (activeKanjiList.isNotEmpty()) activeKanjiList else kanjiList
        if (pool.isEmpty()) return
        selectedChoice = null
        activeFeedback = null
        showConfetti = false

        // Pilih kanji target menggunakan Statistical Weight Obenkyou (Weighted Roulette Wheel)
        val target = StatisticalWeightEngine.selectWeightedItem(pool) { item ->
            statsMap[AppDatabase.statKey("KANJI", item.kanji)] ?: StatisticalWeightEngine.INITIAL_WEIGHT
        } ?: pool.random()

        currentTargetKanji = target
        // Format standar JLPT: 4 Pilihan Ganda (Grid 2x2 yang lega dan besar)
        choices = StatisticalWeightEngine.generateChoices(
            correctItem = target,
            pool = if (pool.size >= 4) pool else kanjiList,
            totalChoices = 4,
            idProvider = { it.kanji }
        )
    }

    LaunchedEffect(activeKanjiList) {
        if (activeKanjiList.isNotEmpty() && (currentTargetKanji == null || !activeKanjiList.contains(currentTargetKanji))) {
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
                                text = "Find Kanji (Tebak Kanji)",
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
                        onOpenLearn = { onNavigateToLearnKanji(it) },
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
                title = "Find Kanji (Tebak Kanji)",
                score = session.score,
                errors = session.errors,
                total = session.total,
                testedItems = session.testedItems,
                onRestart = { session.restart(); loadNewQuestion() },
                onFinish = { session.restart(); onBack() },
                onItemClick = { onNavigateToLearnKanji(it) }
            )
            return@Scaffold
        }
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
        ) {
            val target = currentTargetKanji
            if (target != null) {
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .verticalScroll(scrollState)
                        .padding(16.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    // Level Selector Quick Chips (Scrollable horizontal agar tidak gepeng)
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState())
                            .padding(bottom = 10.dp),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        val levelOptions = if (levelType == "JLPT") listOf(0, 5, 4, 3, 2, 1) else listOf(0, 1, 2, 3, 4, 5, 6)
                        levelOptions.forEach { lvl ->
                            val isSelected = selectedLevelValue == lvl
                            val label = when {
                                lvl == 0 -> "Semua"
                                levelType == "JLPT" -> "N$lvl"
                                else -> "Grade $lvl"
                            }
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
                                    text = "Penguasaan: ${kanjiLevelCounts.masteredCount}/${kanjiLevelCounts.totalCount} Mahir",
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = palette.textPrimary
                                )
                                Text(
                                    text = "${kanjiLevelCounts.progressPercentage}%",
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = palette.masteryMastered
                                )
                            }
                            Spacer(modifier = Modifier.height(6.dp))
                            MasteryBar(counts = kanjiLevelCounts, height = 8)
                            Spacer(modifier = Modifier.height(6.dp))
                            MasteryCountsRow(counts = kanjiLevelCounts, compact = true)
                        }
                    }

                    // Combo Streak & Score Popups
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(bottom = 8.dp)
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

                    // Prompt Card (Pertanyaan arti & bacaan kanji dengan AnimatedContent lembut)
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(18.dp),
                        colors = CardDefaults.cardColors(containerColor = palette.surface),
                        border = BorderStroke(1.5.dp, palette.outline),
                        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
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
                            label = "prompt_card_anim"
                        ) { currentTarget ->
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(18.dp),
                                horizontalAlignment = Alignment.CenterHorizontally
                            ) {
                                Text(
                                    text = "PILIH KANJI YANG TEPAT:",
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = palette.primary,
                                    letterSpacing = 1.sp
                                )
                                Spacer(modifier = Modifier.height(8.dp))
                                Text(
                                    text = currentTarget.meaningId,
                                    fontSize = 22.sp,
                                    fontWeight = FontWeight.Bold,
                                    textAlign = TextAlign.Center,
                                    color = palette.textPrimary
                                )
                                Spacer(modifier = Modifier.height(4.dp))
                                Text(
                                    text = currentTarget.meaningEn,
                                    fontSize = 14.sp,
                                    color = palette.textSecondary,
                                    textAlign = TextAlign.Center
                                )
                                Spacer(modifier = Modifier.height(10.dp))
                                Row(
                                    modifier = Modifier
                                        .padding(horizontal = 8.dp),
                                    horizontalArrangement = Arrangement.Center
                                ) {
                                    Text(
                                        text = "ON: ${currentTarget.onyomi}",
                                        fontSize = 12.sp,
                                        fontWeight = FontWeight.SemiBold,
                                        color = palette.onyomiColor
                                    )
                                    Spacer(modifier = Modifier.width(14.dp))
                                    Text(
                                        text = "KUN: ${currentTarget.kunyomi}",
                                        fontSize = 12.sp,
                                        fontWeight = FontWeight.SemiBold,
                                        color = palette.kunyomiColor
                                    )
                                }
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(18.dp))

                    Text(
                        text = "Pilih salah satu karakter kanji di bawah:",
                        fontSize = 12.sp,
                        color = palette.textSecondary,
                        modifier = Modifier.padding(bottom = 10.dp)
                    )

                    // 4 Pilihan Ganda dalam Grid 2x2: Lega, Luas, dan Karakter Kanji Besar
                    Column(
                        modifier = Modifier.fillMaxWidth(),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        choices.chunked(2).forEach { rowChoices ->
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(12.dp)
                            ) {
                                rowChoices.forEach { choice ->
                                    val isSelected = selectedChoice?.kanji == choice.kanji
                                    val isTarget = choice.kanji == target.kanji

                                    val targetBg = when {
                                        selectedChoice != null && isTarget -> palette.masteryMastered.copy(alpha = 0.22f)
                                        isSelected && !isTarget -> palette.masteryHard.copy(alpha = 0.22f)
                                        else -> palette.surface
                                    }
                                    val cardBg by animateColorAsState(
                                        targetValue = targetBg,
                                        animationSpec = tween(220, easing = FastOutSlowInEasing),
                                        label = "choice_bg"
                                    )

                                    val targetBorder = when {
                                        selectedChoice != null && isTarget -> palette.masteryMastered
                                        isSelected && !isTarget -> palette.masteryHard
                                        else -> palette.outline
                                    }
                                    val cardBorder by animateColorAsState(
                                        targetValue = targetBorder,
                                        animationSpec = tween(220, easing = FastOutSlowInEasing),
                                        label = "choice_border"
                                    )

                                    Card(
                                        modifier = Modifier
                                            .weight(1f)
                                            .height(130.dp)
                                            .bounce()
                                            .clickable(enabled = selectedChoice == null) {
                                                selectedChoice = choice
                                                val isCorrect = choice.kanji == target.kanji

                                                session.record(isCorrect)
                                                if (isCorrect) {
                                                    streak++
                                                    soundManager.playCorrectChime()
                                                    if (streak % 5 == 0) soundManager.playStreakFanfare()
                                                    showConfetti = true
                                                    floatingText = if (streak >= 3) "x$streak COMBO!" else "+100 XP"
                                                    ObenkyouApp.instance.onCorrectAnswer()
                                                    scope.launch {
                                                        val res = database.recordAnswer("KANJI", target.kanji, true)
                                                        session.recordItemResult(
                                                            itemId = target.kanji,
                                                            displayName = target.kanji,
                                                            subtext = target.meaningId,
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
                                                        val res = database.recordAnswer("KANJI", target.kanji, false)
                                                        session.recordItemResult(
                                                            itemId = target.kanji,
                                                            displayName = target.kanji,
                                                            subtext = target.meaningId,
                                                            wasCorrect = false,
                                                            oldWeight = res.oldWeight,
                                                            newWeight = res.newWeight
                                                        )
                                                    }
                                                }

                                                activeFeedback = AnswerFeedbackData(
                                                    isCorrect = isCorrect,
                                                    selectedItem = choice.kanji,
                                                    readingKana = "",
                                                    readingRomaji = "",
                                                    meaningId = choice.meaningId,
                                                    meaningEn = choice.meaningEn,
                                                    onyomi = choice.onyomi,
                                                    kunyomi = choice.kunyomi,
                                                    correctItem = if (!isCorrect) target.kanji else null,
                                                    correctMeaningId = if (!isCorrect) target.meaningId else null,
                                                    correctMeaningEn = if (!isCorrect) target.meaningEn else null,
                                                    correctOnyomi = if (!isCorrect) target.onyomi else null,
                                                    correctKunyomi = if (!isCorrect) target.kunyomi else null
                                                )
                                            },
                                        shape = RoundedCornerShape(16.dp),
                                        colors = CardDefaults.cardColors(containerColor = cardBg),
                                        border = BorderStroke(2.dp, cardBorder),
                                        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
                                    ) {
                                        Box(
                                            modifier = Modifier.fillMaxSize(),
                                            contentAlignment = Alignment.Center
                                        ) {
                                            Text(
                                                text = choice.kanji,
                                                fontSize = 58.sp,
                                                fontWeight = FontWeight.Bold,
                                                color = when {
                                                    selectedChoice != null && isTarget -> palette.masteryMastered
                                                    isSelected && !isTarget -> palette.masteryHard
                                                    else -> palette.textPrimary
                                                }
                                            )
                                        }
                                    }
                                }
                                if (rowChoices.size == 1) {
                                    Spacer(modifier = Modifier.weight(1f))
                                }
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(100.dp))
                }
            }

            // Confetti Burst Overlay
            ConfettiParticleBurst(trigger = showConfetti)
        }
    }

    if (showAiSensei) {
        AiSenseiModal(
            contextItem = aiTargetItem,
            contextType = "TEST_ERROR",
            onDismiss = { showAiSensei = false }
        )
    }
}
