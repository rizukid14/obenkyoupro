package com.obenkyou.pro.ui.test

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
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.relocation.BringIntoViewRequester
import androidx.compose.foundation.relocation.bringIntoViewRequester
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
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRow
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
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.zIndex
import com.obenkyou.pro.ObenkyouApp
import com.obenkyou.pro.data.AppDatabase
import com.obenkyou.pro.data.HistoryEntry
import com.obenkyou.pro.data.HistoryStore
import com.obenkyou.pro.data.entity.GrammarEntity
import com.obenkyou.pro.data.entity.QuizQuestionEntity
import com.obenkyou.pro.domain.engine.GrammarTestQuestions
import com.obenkyou.pro.domain.engine.StatisticalWeightEngine
import com.obenkyou.pro.domain.engine.XpEngine
import com.obenkyou.pro.ui.animations.AttentionAnimation
import com.obenkyou.pro.ui.animations.attention
import com.obenkyou.pro.ui.components.AiSenseiModal
import com.obenkyou.pro.ui.components.AnswerFeedbackData
import com.obenkyou.pro.ui.components.BottomAnswerDrawer
import com.obenkyou.pro.ui.components.ConfettiParticleBurst
import com.obenkyou.pro.ui.components.FloatingScorePopup
import com.obenkyou.pro.ui.components.FloatingStreakPopup
import com.obenkyou.pro.ui.components.QuizTopBar
import com.obenkyou.pro.ui.components.bounceClick
import com.obenkyou.pro.ui.theme.LocalObenkyouPalette
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class, ExperimentalFoundationApi::class)
@Composable
fun GrammarTestScreen(
    database: AppDatabase,
    jlptLevel: Int = 0,
    categoryScope: String = "ALL",
    initialTab: Int = 0,
    onBack: () -> Unit
) {
    var selectedTab by remember { mutableIntStateOf(initialTab) }

    if (selectedTab == 1) {
        Column(modifier = Modifier.fillMaxSize()) {
            TabRow(
                selectedTabIndex = selectedTab,
                containerColor = LocalObenkyouPalette.current.background,
                contentColor = LocalObenkyouPalette.current.primary
            ) {
                Tab(
                    selected = selectedTab == 0,
                    onClick = { selectedTab = 0 },
                    text = { Text("Kenali Pola", fontWeight = if (selectedTab == 0) FontWeight.Bold else FontWeight.Normal) }
                )
                Tab(
                    selected = selectedTab == 1,
                    onClick = { selectedTab = 1 },
                    text = { Text("Susun Kalimat", fontWeight = if (selectedTab == 1) FontWeight.Bold else FontWeight.Normal) }
                )
            }
            Box(modifier = Modifier.weight(1f)) {
                ChunkingTestScreen(
                    database = database,
                    jlptLevel = jlptLevel,
                    onBack = {
                        if (initialTab == 1) onBack() else selectedTab = 0
                    }
                )
            }
        }
        return
    }

    val context = LocalContext.current
    val palette = LocalObenkyouPalette.current
    val soundManager = remember { ObenkyouApp.instance.soundEffectManager }
    val scope = rememberCoroutineScope()

    val allGrammarList by database.grammarDao().getAllGrammar().collectAsState(initial = emptyList())
    val quizQuestions by database.quizQuestionDao().getQuestionsScoped("GRAMMAR", jlptLevel, categoryScope).collectAsState(initial = emptyList())
    val kanjiList by database.kanjiDao().getAllKanji().collectAsState(initial = emptyList())
    val kanjiMap = remember(kanjiList) { kanjiList.associateBy { it.kanji } }
    val userStats by database.userStatDao().getStatsByCategory("GRAMMAR").collectAsState(initial = emptyList())
    val statsMap = remember(userStats) { userStats.associateBy({ it.itemId }, { it.statisticalWeight }) }
    val statsEntityMap = remember(userStats) { userStats.associateBy { it.itemId } }

    // Saring kumpulan soal grammar sesuai scope
    val scopedGrammarList = remember(allGrammarList, jlptLevel, categoryScope) {
        val filtered = allGrammarList.filter { item ->
            val matchLevel = jlptLevel == 0 || item.jlptLevel == jlptLevel
            val matchCategory = categoryScope == "ALL" || categoryScope.isBlank() || item.category == categoryScope
            matchLevel && matchCategory
        }
        if (filtered.isNotEmpty()) filtered else allGrammarList
    }

    val sessionModeLabel = remember(jlptLevel, categoryScope) {
        val lvl = if (jlptLevel == 0) "ALL" else "N$jlptLevel"
        val cat = if (categoryScope == "ALL" || categoryScope.isBlank()) "RANDOM" else categoryScope
        "${lvl}_$cat"
    }

    val targetTotalQuestions = remember(scopedGrammarList, quizQuestions) {
        val prefCount = com.obenkyou.pro.data.AppPreferences.getTestQuestionCount(context)
        val poolSize = if (quizQuestions.isNotEmpty()) quizQuestions.size else scopedGrammarList.size
        if (poolSize > 0) minOf(prefCount, poolSize) else prefCount
    }

    val session = rememberTestSession("GRAMMAR", sessionModeLabel, customTotal = targetTotalQuestions)
    var streak by remember { mutableIntStateOf(0) }

    var currentTarget by remember { mutableStateOf<GrammarEntity?>(null) }
    var currentQuestion by remember { mutableStateOf<QuizQuestionEntity?>(null) }
    var testedQuestionIds by remember { mutableStateOf(setOf<String>()) }
    var currentCorrectAnswer by remember { mutableStateOf("") }
    var choices by remember { mutableStateOf<List<String>>(emptyList()) }
    var selectedChoice by remember { mutableStateOf<String?>(null) }
    var activeFeedback by remember { mutableStateOf<AnswerFeedbackData?>(null) }

    var showConfetti by remember { mutableStateOf(false) }
    var floatingText by remember { mutableStateOf("") }
    var showAiSensei by remember { mutableStateOf(false) }
    var aiTargetItem by remember { mutableStateOf("") }
    var aiTargetDetail by remember { mutableStateOf("") }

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
        if (scopedGrammarList.isEmpty() && quizQuestions.isEmpty()) return
        selectedChoice = null
        activeFeedback = null
        showConfetti = false

        if (quizQuestions.isNotEmpty()) {
            val available = quizQuestions.filter { it.id !in testedQuestionIds }
            val pool = if (available.isNotEmpty()) available else quizQuestions
            val chosen = StatisticalWeightEngine.selectWeightedItem(pool) { q ->
                statsMap[AppDatabase.statKey("GRAMMAR", q.targetItemId)] ?: StatisticalWeightEngine.INITIAL_WEIGHT
            } ?: pool.random()

            currentQuestion = chosen
            testedQuestionIds = testedQuestionIds + chosen.id
            val target = allGrammarList.find { it.id == chosen.targetItemId } ?: scopedGrammarList.firstOrNull()
            currentTarget = target
            currentCorrectAnswer = chosen.correctAnswer
            choices = chosen.getOptionsList().shuffled()
        } else {
            val testedIds = session.testedItems.map { it.itemId }.toSet()
            val availableList = scopedGrammarList.filter { it.id !in testedIds }
            val pool = if (availableList.isNotEmpty()) availableList else scopedGrammarList

            val target = StatisticalWeightEngine.selectWeightedItem(pool) { item ->
                statsMap[AppDatabase.statKey("GRAMMAR", item.id)] ?: StatisticalWeightEngine.INITIAL_WEIGHT
            } ?: pool.random()

            currentTarget = target
            currentQuestion = null
            val options = target.getOptionsList()
            currentCorrectAnswer = if (options.isNotEmpty()) options.first() else ""
            choices = if (options.isNotEmpty()) options.shuffled() else listOf("A", "B", "C", "D")
        }
    }

    LaunchedEffect(scopedGrammarList, quizQuestions) {
        if ((scopedGrammarList.isNotEmpty() || quizQuestions.isNotEmpty()) && currentTarget == null) {
            loadNewQuestion()
        }
    }

    val handleBack = rememberTestExitGuard(
        session = session,
        moduleLabel = "Tata Bahasa (文法)",
        onExit = onBack
    )

    Box(modifier = Modifier.fillMaxSize()) {
        Scaffold(
            topBar = {
                Column {
                    if (!session.finished) {
                        QuizTopBar(
                            title = "Tes Tata Bahasa",
                            subtitle = if (categoryScope == "ALL" || categoryScope.isBlank()) "Acak • JLPT ${if (jlptLevel == 0) "Semua" else "N$jlptLevel"}"
                            else "$categoryScope • N${if (jlptLevel == 0) "All" else jlptLevel}",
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
                                    text = "Hasil Sesi Tes Tata Bahasa",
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

                    TabRow(
                        selectedTabIndex = selectedTab,
                        containerColor = palette.background,
                        contentColor = palette.primary
                    ) {
                        Tab(
                            selected = selectedTab == 0,
                            onClick = { selectedTab = 0 },
                            text = { Text("Kenali Pola", fontWeight = if (selectedTab == 0) FontWeight.Bold else FontWeight.Normal) }
                        )
                        Tab(
                            selected = selectedTab == 1,
                            onClick = { selectedTab = 1 },
                            text = { Text("Susun Kalimat", fontWeight = if (selectedTab == 1) FontWeight.Bold else FontWeight.Normal) }
                        )
                    }
                }
            },
            bottomBar = {
                if (!session.finished) {
                    activeFeedback?.let { feedback ->
                        BottomAnswerDrawer(
                            feedback = feedback,
                            allKanjiMap = kanjiMap,
                            onOpenLearn = { /* noop */ },
                            externalCancelAutoNext = showAiSensei,
                            onNextQuestion = {
                                if (session.isComplete) {
                                    session.finish()
                                    ObenkyouApp.instance.appScope.launch {
                                        database.commitSessionAnswers("GRAMMAR", session.testedItems)
                                    }
                                    HistoryStore.appendAll(
                                        context,
                                        session.testedItems.map {
                                            HistoryEntry(
                                                itemId = it.itemId,
                                                displayName = it.displayName,
                                                category = "GRAMMAR",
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
                                aiTargetItem = currentTarget?.title ?: (currentQuestion?.targetItemId ?: it)
                                aiTargetDetail = "Rumus: ${currentTarget?.formula}. Makna: ${currentQuestion?.translationId ?: currentTarget?.meaningId}. Soal: ${currentQuestion?.questionJa ?: currentTarget?.testQuestionJa}. Pembahasan: ${currentQuestion?.explanation ?: currentTarget?.testExplanation}"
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
                    title = "Tes Tata Bahasa (文法)",
                    score = session.score,
                    errors = session.errors,
                    total = session.total,
                    testedItems = session.testedItems,
                    inputSessionBonus = session.sessionBonus,
                    onRestart = { testedQuestionIds = emptySet(); session.restart(); loadNewQuestion() },
                    onFinish = { session.restart(); onBack() },
                    modifier = Modifier.padding(paddingValues)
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

                        // Kartu Soal Interaktif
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
                                label = "grammar_prompt_anim"
                            ) { currentItem ->
                                Column(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(20.dp),
                                    horizontalAlignment = Alignment.CenterHorizontally
                                ) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Text(
                                            text = currentQuestion?.category ?: currentItem.category,
                                            fontSize = 11.sp,
                                            fontWeight = FontWeight.SemiBold,
                                            color = palette.accent
                                        )
                                        Text(
                                            text = "JLPT N${currentQuestion?.jlptLevel ?: currentItem.jlptLevel}",
                                            fontSize = 11.sp,
                                            fontWeight = FontWeight.Bold,
                                            color = palette.primary
                                        )
                                    }

                                    Spacer(modifier = Modifier.height(12.dp))

                                    val questionPrompt = currentQuestion?.questionJa
                                        ?: (if (currentItem.testQuestionJa.isNotBlank()) currentItem.testQuestionJa else currentItem.exampleJa)

                                    Text(
                                        text = questionPrompt,
                                        fontSize = 20.sp,
                                        fontWeight = FontWeight.Bold,
                                        textAlign = TextAlign.Center,
                                        color = palette.textPrimary,
                                        lineHeight = 28.sp
                                    )

                                    Spacer(modifier = Modifier.height(8.dp))

                                    val questionTranslation = currentQuestion?.translationId
                                        ?: (if (currentItem.testQuestionJa.isNotBlank()) {
                                            GrammarTestQuestions.getTranslation(currentItem.id, currentItem.meaningId)
                                        } else {
                                            currentItem.exampleId
                                        })

                                    Text(
                                        text = questionTranslation,
                                        fontSize = 13.sp,
                                        color = palette.textSecondary,
                                        textAlign = TextAlign.Center,
                                        lineHeight = 18.sp
                                    )
                                }
                            }
                        }

                        Spacer(modifier = Modifier.height(14.dp))

                        Text(
                            text = "Pilih konjugasi / pola yang tepat:",
                            fontSize = 12.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = palette.textSecondary,
                            modifier = Modifier.padding(bottom = 10.dp)
                        )

                        // 4 Tombol Pilihan Jawaban
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .bringIntoViewRequester(bringIntoViewRequester),
                            verticalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            choices.forEach { choice ->
                                val isSelected = selectedChoice == choice
                                val isCorrectChoice = choice == currentCorrectAnswer

                                val targetBg = when {
                                    selectedChoice != null && isCorrectChoice -> palette.success.copy(alpha = 0.15f)
                                    isSelected && !isCorrectChoice -> palette.danger.copy(alpha = 0.15f)
                                    else -> palette.surface
                                }
                                val cardBg by animateColorAsState(
                                    targetValue = targetBg,
                                    animationSpec = tween(220, easing = FastOutSlowInEasing),
                                    label = "grammar_choice_bg"
                                )

                                val targetBorder = when {
                                    selectedChoice != null && isCorrectChoice -> palette.success
                                    isSelected && !isCorrectChoice -> palette.danger
                                    else -> palette.outline
                                }
                                val cardBorder by animateColorAsState(
                                    targetValue = targetBorder,
                                    animationSpec = tween(220, easing = FastOutSlowInEasing),
                                    label = "grammar_choice_border"
                                )

                                Box(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .zIndex(if (isCorrectChoice && selectedChoice != null) 30f else 1f),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .attention(
                                                trigger = when {
                                                    selectedChoice == null -> null
                                                    isCorrectChoice -> "correct"
                                                    isSelected -> "wrong"
                                                    else -> null
                                                },
                                                animation = if (isSelected && !isCorrectChoice) AttentionAnimation.SHAKE else AttentionAnimation.TADA
                                            )
                                            .fillMaxWidth()
                                            .height(58.dp)
                                            .bounceClick(enabled = selectedChoice == null) {
                                                selectedChoice = choice
                                                val isCorrect = choice == currentCorrectAnswer

                                                session.record(isCorrect)
                                                if (isCorrect) {
                                                    streak++
                                                    if (streak % 5 == 0) {
                                                        soundManager.playStreakFanfare()
                                                    } else {
                                                        soundManager.playCorrectChime(streak)
                                                    }
                                                    showConfetti = true
                                                    val statKey = AppDatabase.statKey("GRAMMAR", target.id)
                                                    val stat = statsEntityMap[statKey]
                                                    val prevCorrect = stat?.correctCount ?: 0
                                                    val prevWrong = stat?.wrongCount ?: 0
                                                    val oldWeight = stat?.statisticalWeight ?: StatisticalWeightEngine.INITIAL_WEIGHT
                                                    val newWeight = StatisticalWeightEngine.calculateCorrectWeight(oldWeight, prevCorrect, prevWrong)
                                                    val isMastered = oldWeight < 20
                                                    val awardedXp = ObenkyouApp.instance.onCorrectAnswer(
                                                        baseXp = XpEngine.getBaseXp(XpEngine.Module.GRAMMAR, jlptLevel = target.jlptLevel),
                                                        isAlreadyMastered = isMastered
                                                    )
                                                    floatingText = when {
                                                        isMastered -> if (streak >= 3) "x$streak COMBO! (Mahir)" else "Mahir (0 XP)"
                                                        streak >= 3 -> "x$streak COMBO! +${awardedXp} XP"
                                                        else -> "+${awardedXp} XP"
                                                    }
                                                    session.recordItemResult(
                                                        itemId = target.id,
                                                        displayName = target.title,
                                                        subtext = currentQuestion?.translationId ?: target.meaningId,
                                                        wasCorrect = true,
                                                        oldWeight = oldWeight,
                                                        newWeight = newWeight,
                                                        correctAnswer = currentCorrectAnswer,
                                                        selectedAnswer = choice,
                                                        earnedXp = awardedXp
                                                    )
                                                    showConfetti = true
                                                } else {
                                                    streak = 0
                                                    showConfetti = false
                                                    soundManager.playWrongThud()
                                                    ObenkyouApp.instance.onWrongAnswer()
                                                    val statKey = AppDatabase.statKey("GRAMMAR", target.id)
                                                    val stat = statsEntityMap[statKey]
                                                    val prevCorrect = stat?.correctCount ?: 0
                                                    val prevWrong = stat?.wrongCount ?: 0
                                                    val oldWeight = stat?.statisticalWeight ?: StatisticalWeightEngine.INITIAL_WEIGHT
                                                    val newWeight = StatisticalWeightEngine.calculateWrongWeight(oldWeight, prevCorrect, prevWrong)
                                                    session.recordItemResult(
                                                        itemId = target.id,
                                                        displayName = target.title,
                                                        subtext = currentQuestion?.translationId ?: target.meaningId,
                                                        wasCorrect = false,
                                                        oldWeight = oldWeight,
                                                        newWeight = newWeight,
                                                        correctAnswer = currentCorrectAnswer,
                                                        selectedAnswer = choice,
                                                        earnedXp = 0
                                                    )
                                                }

                                                activeFeedback = AnswerFeedbackData(
                                                    isCorrect = isCorrect,
                                                    selectedItem = choice,
                                                    readingKana = currentQuestion?.questionKana ?: target.formula,
                                                    readingRomaji = target.formula,
                                                    meaningId = if (isCorrect) "Tepat! (${target.title})" else (currentQuestion?.translationId ?: "Bukan pilihan tepat untuk pola ini"),
                                                    meaningEn = currentQuestion?.explanation ?: target.testExplanation.ifBlank { target.explanationId },
                                                    correctItem = if (!isCorrect) currentCorrectAnswer else null,
                                                    correctMeaningId = if (!isCorrect) (currentQuestion?.translationId ?: "Rumus: ${target.formula}") else null,
                                                    correctMeaningEn = if (!isCorrect) (currentQuestion?.explanation ?: target.testExplanation.ifBlank { target.explanationId }) else null
                                                )
                                            }
                                    ) {
                                        Card(
                                            modifier = Modifier.fillMaxSize(),
                                            shape = RoundedCornerShape(14.dp),
                                            colors = CardDefaults.cardColors(containerColor = cardBg),
                                            border = BorderStroke(1.5.dp, cardBorder)
                                        ) {
                                            Box(
                                                modifier = Modifier.fillMaxSize(),
                                                contentAlignment = Alignment.Center
                                            ) {
                                                Text(
                                                    text = choice,
                                                    fontSize = 17.sp,
                                                    fontWeight = FontWeight.Bold,
                                                    color = palette.textPrimary
                                                )
                                            }
                                        }
                                    }

                                    // Streak Popup tepat menempel di atas kartu jawaban yang benar saat combo
                                    if (isCorrectChoice && selectedChoice != null && streak >= 2) {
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

                        Spacer(modifier = Modifier.height(24.dp))
                    }
                }
            }
        }

        // Root overlays (Layering teratas: di atas Scaffold dan BottomAnswerDrawer)
        ConfettiParticleBurst(trigger = showConfetti)

        // AI Sensei Modal on request
        if (showAiSensei) {
            AiSenseiModal(
                contextItem = aiTargetItem,
                contextType = "TEST_ERROR",
                contextDetail = aiTargetDetail,
                onDismiss = { showAiSensei = false }
            )
        }
    }
}
