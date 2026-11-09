package com.obenkyou.pro.ui.test

import androidx.compose.animation.AnimatedVisibility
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
import androidx.compose.ui.draw.clip
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.offset
import androidx.compose.ui.text.style.TextOverflow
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
import androidx.compose.foundation.relocation.BringIntoViewRequester
import androidx.compose.foundation.relocation.bringIntoViewRequester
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
import androidx.activity.compose.BackHandler
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.zIndex
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.obenkyou.pro.ObenkyouApp
import com.obenkyou.pro.data.AppDatabase
import com.obenkyou.pro.data.AppPreferences
import com.obenkyou.pro.data.SessionStore
import com.obenkyou.pro.data.HistoryEntry
import com.obenkyou.pro.data.HistoryStore
import com.obenkyou.pro.data.ModuleFilterStore
import com.obenkyou.pro.data.entity.KanjiEntity
import com.obenkyou.pro.domain.engine.MasteryColorMapper
import com.obenkyou.pro.domain.engine.StatisticalWeightEngine
import com.obenkyou.pro.domain.engine.XpEngine
import com.obenkyou.pro.ui.components.MasteryBar
import com.obenkyou.pro.ui.components.MasteryCountsRow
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
import com.obenkyou.pro.ui.components.FullTextDetailData
import com.obenkyou.pro.ui.components.FullTextDetailDialog
import com.obenkyou.pro.ui.components.TestSessionHistoryBox
import com.obenkyou.pro.ui.components.bounceClick
import com.obenkyou.pro.ui.learn.KanjiDetailScreen
import com.obenkyou.pro.ui.theme.LocalObenkyouPalette
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class, ExperimentalFoundationApi::class)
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
    val statsEntityMap = remember(userStats) { userStats.associateBy { it.itemId } }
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

    val lockedList = remember(kanjiList) {
        val inMemory = PreTestSessionStore.lockedKanjiList
        if (!inMemory.isNullOrEmpty()) {
            inMemory
        } else {
            val savedIds = SessionStore.loadLockedItemIds(context, "KANJI", "FIND_KANJI")
            if (savedIds.isNotEmpty() && kanjiList.isNotEmpty()) {
                val kanjiMap = kanjiList.associateBy { it.kanji }
                savedIds.mapNotNull { kanjiMap[it] }
            } else {
                null
            }
        }
    }

    val targetTotalQuestions = remember(lockedList, activeKanjiList, kanjiList) {
        if (!lockedList.isNullOrEmpty()) {
            lockedList.size
        } else {
            val prefCount = AppPreferences.getTestQuestionCount(context)
            val pool = if (activeKanjiList.isNotEmpty()) activeKanjiList else kanjiList
            if (pool.isNotEmpty()) minOf(prefCount, pool.size) else prefCount
        }
    }

    val session = rememberTestSession("KANJI", "FIND", customTotal = targetTotalQuestions)
    var streak by remember { mutableIntStateOf(0) }

    var currentTargetKanji by remember { mutableStateOf<KanjiEntity?>(null) }
    var choices by remember { mutableStateOf<List<KanjiEntity>>(emptyList()) }
    var selectedChoice by remember { mutableStateOf<KanjiEntity?>(null) }
    var activeFeedback by remember { mutableStateOf<AnswerFeedbackData?>(null) }

    var showConfetti by remember { mutableStateOf(false) }
    var floatingText by remember { mutableStateOf("") }
    var showAiSensei by remember { mutableStateOf(false) }
    var aiTargetItem by remember { mutableStateOf("") }
    // Rantai kanji di overlay: item terakhir = kanji yang sedang dilihat. Tombol back
    // menelusuri rantai satu per satu dan hanya menutup overlay saat kembali ke awal.
    val overlayChain = remember { mutableStateListOf<String>() }
    val overlayDetailChar = overlayChain.lastOrNull()
    var fullTextDetail by remember { mutableStateOf<FullTextDetailData?>(null) }

    val scrollState = rememberScrollState()
    val bringIntoViewRequester = remember { BringIntoViewRequester() }

    // Setelah menjawab, gulir minimal agar pilihan jawaban (termasuk kanji yang benar)
    // terlihat di atas drawer jawaban (tanpa menggeser pertanyaan keluar layar).
    LaunchedEffect(activeFeedback) {
        if (activeFeedback != null) {
            kotlinx.coroutines.delay(160)
            runCatching { bringIntoViewRequester.bringIntoView() }
        }
    }

    fun loadNewQuestion() {
        val pool = if (activeKanjiList.isNotEmpty()) activeKanjiList else kanjiList
        if (pool.isEmpty()) return
        selectedChoice = null
        activeFeedback = null
        showConfetti = false

        val testedChars = session.testedItems.map { it.itemId }.toSet()
        val target: KanjiEntity = if (!lockedList.isNullOrEmpty()) {
            lockedList.firstOrNull { it.kanji !in testedChars }
                ?: lockedList.getOrNull(session.index)
                ?: lockedList.first()
        } else {
            StatisticalWeightEngine.selectWeightedItem(pool) { item ->
                statsMap[AppDatabase.statKey("KANJI", item.kanji)] ?: StatisticalWeightEngine.INITIAL_WEIGHT
            } ?: pool.random()
        }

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

    // Popup lanjutkan/mulai ulang sesi + peringatan simpan/buang progres saat keluar tes.
    val handleBack = rememberTestExitGuard(
        session = session,
        moduleLabel = "Find Kanji — Tebak Karakter",
        onExit = onBack,
        promptResumeOnEntry = false
    )

    Box(modifier = Modifier.fillMaxSize()) {
    Scaffold(
        topBar = {
            if (!session.finished) {
                val levelLabel = when {
                    selectedLevelValue == 0 -> "Semua Level"
                    levelType == "GRADE" -> "Grade $selectedLevelValue"
                    else -> "JLPT N$selectedLevelValue"
                }
                QuizTopBar(
                    title = "Tebak Kanji",
                    subtitle = "$levelLabel • Find Kanji",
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
                if (activeFeedback != null) {
                    BottomAnswerDrawer(
                        feedback = activeFeedback!!,
                        allKanjiMap = kanjiMap,
                        onOpenLearn = { overlayChain.clear(); overlayChain.add(it) },
                        externalCancelAutoNext = overlayChain.isNotEmpty() || showAiSensei || fullTextDetail != null,
                        onNextQuestion = {
                            if (session.isComplete) {
                                session.finish()
                                ObenkyouApp.instance.appScope.launch {
                                    database.commitSessionAnswers("KANJI", session.testedItems)
                                }
                                HistoryStore.appendAll(
                                    context,
                                    session.testedItems.map {
                                        HistoryEntry(
                                            itemId = it.itemId,
                                            displayName = it.displayName,
                                            category = "KANJI",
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
                            aiTargetItem = it
                            showAiSensei = true
                        }
                    )
                } else if (session.testedItems.isNotEmpty()) {
                    TestSessionHistoryBox(
                        testedItems = session.testedItems,
                        allKanjiMap = kanjiMap,
                        onKanjiClick = { kanjiChar ->
                            overlayChain.clear()
                            overlayChain.add(kanjiChar)
                        },
                        modifier = Modifier.padding(bottom = 12.dp)
                    )
                }
            }
        },
        containerColor = palette.background
    ) { paddingValues ->
        if (session.finished) {
            TestResultScreen(
                modifier = Modifier.padding(paddingValues),
                title = "Find Kanji (Tebak Kanji)",
                score = session.score,
                errors = session.errors,
                total = session.total,
                testedItems = session.testedItems,
                inputSessionBonus = session.sessionBonus,
                onRestart = { session.restart(); PreTestSessionStore.clear(); loadNewQuestion() },
                onFinish = { session.restart(); PreTestSessionStore.clear(); onBack() },
                onItemClick = { onNavigateToLearnKanji(it) },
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
            val target = currentTargetKanji
            if (target != null) {
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .verticalScroll(scrollState)
                        .padding(16.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    // Score Popup
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(bottom = 6.dp)
                    ) {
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
                                    text = currentTarget.meaningEn,
                                    fontSize = 22.sp,
                                    fontWeight = FontWeight.Bold,
                                    textAlign = TextAlign.Center,
                                    color = palette.textPrimary
                                )
                                if (currentTarget.meaningId.isNotBlank()) {
                                    Spacer(modifier = Modifier.height(4.dp))
                                    Text(
                                        text = currentTarget.meaningId,
                                        fontSize = 14.sp,
                                        color = palette.textSecondary,
                                        textAlign = TextAlign.Center
                                    )
                                }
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
                                        color = palette.onyomiColor,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                    Spacer(modifier = Modifier.width(14.dp))
                                    Text(
                                        text = "KUN: ${currentTarget.kunyomi}",
                                        fontSize = 12.sp,
                                        fontWeight = FontWeight.SemiBold,
                                        color = palette.kunyomiColor,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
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
                        modifier = Modifier
                            .fillMaxWidth()
                            .bringIntoViewRequester(bringIntoViewRequester),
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

                                    Box(
                                        modifier = Modifier
                                            .weight(1f)
                                            .height(130.dp)
                                            .zIndex(if (isTarget && selectedChoice != null) 30f else 1f),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Box(
                                            modifier = Modifier
                                                .fillMaxSize()
                                                .attention(
                                                    trigger = when {
                                                        selectedChoice == null -> null
                                                        isTarget -> "correct"
                                                        isSelected -> "wrong"
                                                        else -> null
                                                    },
                                                    animation = if (isSelected && !isTarget) AttentionAnimation.SHAKE else AttentionAnimation.TADA
                                                )
                                                .bounceClick(
                                                    enabled = selectedChoice == null,
                                                    longClickEnabled = selectedChoice != null,
                                                    onLongClick = {
                                                        fullTextDetail = FullTextDetailData(
                                                            title = choice.kanji,
                                                            subtitle = "JLPT N${choice.jlptLevel} • Grade ${choice.grade} • ${choice.strokeCount} Goresan",
                                                            meaningId = choice.meaningId,
                                                            meaningEn = choice.meaningEn,
                                                            onyomi = choice.onyomi,
                                                            kunyomi = choice.kunyomi
                                                        )
                                                    }
                                                ) {
                                                    selectedChoice = choice
                                                    val isCorrect = choice.kanji == target.kanji

                                                    session.record(isCorrect)
                                                    if (isCorrect) {
                                                        streak++
                                                        if (streak % 5 == 0) {
                                                            soundManager.playStreakFanfare()
                                                        } else {
                                                            soundManager.playCorrectChime(streak)
                                                        }
                                                        showConfetti = true
                                                        val baseXp = XpEngine.getBaseXp(
                                                            module = XpEngine.Module.KANJI,
                                                            jlptLevel = target.jlptLevel,
                                                            grade = target.grade
                                                        )
                                                        val statKey = AppDatabase.statKey("KANJI", target.kanji)
                                                        val stat = statsEntityMap[statKey]
                                                        val prevCorrect = stat?.correctCount ?: 0
                                                        val prevWrong = stat?.wrongCount ?: 0
                                                        val oldWeight = stat?.statisticalWeight ?: StatisticalWeightEngine.INITIAL_WEIGHT
                                                        val newWeight = StatisticalWeightEngine.calculateCorrectWeight(oldWeight, prevCorrect, prevWrong)
                                                        val isMastered = oldWeight < 20
                                                        val awardedXp = ObenkyouApp.instance.onCorrectAnswer(baseXp = baseXp, isAlreadyMastered = isMastered)
                                                        floatingText = when {
                                                            isMastered -> if (streak >= 3) "x$streak COMBO! (Mahir)" else "Mahir (0 XP)"
                                                            streak >= 3 -> "x$streak COMBO! +${awardedXp} XP"
                                                            else -> "+${awardedXp} XP"
                                                        }
                                                        session.recordItemResult(
                                                            itemId = target.kanji,
                                                            displayName = target.kanji,
                                                            subtext = target.meaningId,
                                                            wasCorrect = true,
                                                            oldWeight = oldWeight,
                                                            newWeight = newWeight,
                                                            correctAnswer = target.kanji,
                                                            earnedXp = awardedXp
                                                        )
                                                    } else {
                                                        streak = 0
                                                        soundManager.playWrongThud()
                                                        ObenkyouApp.instance.onWrongAnswer()
                                                        val statKey = AppDatabase.statKey("KANJI", target.kanji)
                                                        val stat = statsEntityMap[statKey]
                                                        val prevCorrect = stat?.correctCount ?: 0
                                                        val prevWrong = stat?.wrongCount ?: 0
                                                        val oldWeight = stat?.statisticalWeight ?: StatisticalWeightEngine.INITIAL_WEIGHT
                                                        val newWeight = StatisticalWeightEngine.calculateWrongWeight(oldWeight, prevCorrect, prevWrong)
                                                        session.recordItemResult(
                                                            itemId = target.kanji,
                                                            displayName = target.kanji,
                                                            subtext = target.meaningId,
                                                            wasCorrect = false,
                                                            oldWeight = oldWeight,
                                                            newWeight = newWeight,
                                                            correctAnswer = target.kanji,
                                                            selectedAnswer = choice.kanji
                                                        )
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
                                                }
                                                .clip(RoundedCornerShape(16.dp))
                                                .background(cardBg)
                                                .border(BorderStroke(2.dp, cardBorder), RoundedCornerShape(16.dp)),
                                            contentAlignment = Alignment.Center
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
                                if (rowChoices.size == 1) {
                                    Spacer(modifier = Modifier.weight(1f))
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

        overlayDetailChar?.let { char ->
            KanjiDetailScreen(
                kanjiChar = char,
                database = database,
                onBack = { overlayChain.clear() },
                onNavigateKanji = { if (overlayChain.lastOrNull() != it) overlayChain.add(it) }
            )
        }
    }

    BackHandler(enabled = overlayChain.isNotEmpty()) {
        if (overlayChain.size > 1) {
            overlayChain.removeAt(overlayChain.lastIndex)
        } else {
            overlayChain.clear()
        }
    }

    if (showAiSensei) {
        AiSenseiModal(
            contextItem = aiTargetItem,
            contextType = "TEST_ERROR",
            onDismiss = { showAiSensei = false }
        )
    }

    FullTextDetailDialog(
        data = fullTextDetail,
        onDismiss = { fullTextDetail = null }
    )
}
