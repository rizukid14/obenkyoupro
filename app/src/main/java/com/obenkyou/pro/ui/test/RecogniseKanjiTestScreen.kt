package com.obenkyou.pro.ui.test

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.ui.draw.clip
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
import androidx.compose.foundation.layout.widthIn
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
import androidx.compose.foundation.shape.CircleShape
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
import androidx.compose.ui.platform.LocalContext
import com.obenkyou.pro.data.ModuleFilterStore
import com.obenkyou.pro.domain.engine.MasteryColorMapper
import com.obenkyou.pro.ui.components.MasteryBar
import com.obenkyou.pro.ui.components.MasteryCountsRow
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
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.obenkyou.pro.ObenkyouApp
import com.obenkyou.pro.data.AppDatabase
import com.obenkyou.pro.data.AppPreferences
import com.obenkyou.pro.data.SessionStore
import com.obenkyou.pro.data.HistoryEntry
import com.obenkyou.pro.data.HistoryStore
import com.obenkyou.pro.data.entity.KanjiEntity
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
import com.obenkyou.pro.ui.components.FullTextDetailData
import com.obenkyou.pro.ui.components.FullTextDetailDialog
import com.obenkyou.pro.ui.components.TestSessionHistoryBox
import com.obenkyou.pro.ui.components.bounceClick
import com.obenkyou.pro.ui.learn.KanjiDetailScreen
import com.obenkyou.pro.ui.theme.LocalObenkyouPalette
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class, ExperimentalFoundationApi::class)
@Composable
fun RecogniseKanjiTestScreen(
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
            val savedIds = SessionStore.loadLockedItemIds(context, "KANJI", "RECOGNISE_KANJI")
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

    val session = rememberTestSession("KANJI", "RECOGNISE", customTotal = targetTotalQuestions)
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

    val optionLabels = listOf("A", "B", "C", "D")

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
        moduleLabel = "Recognise Kanji — Arti & Bacaan",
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
                    title = "Kenali Kanji",
                    subtitle = "$levelLabel • Recognise Kanji",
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
                title = "Recognise Kanji (Kenali Kanji)",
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
                            .padding(bottom = 4.dp)
                    ) {
                        FloatingScorePopup(
                            text = floatingText,
                            trigger = showConfetti,
                            modifier = Modifier.align(Alignment.Center)
                        )
                    }

                    // Hero Kanji Banner (Kanji Besar & Jelas dengan transisi lembut)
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
                            label = "hero_kanji_anim"
                        ) { currentTarget ->
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(20.dp),
                                horizontalAlignment = Alignment.CenterHorizontally
                            ) {
                                Text(
                                    text = currentTarget.kanji,
                                    fontSize = 80.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = palette.textPrimary
                                )
                                Spacer(modifier = Modifier.height(4.dp))
                                Text(
                                    text = "JLPT N${currentTarget.jlptLevel} • Grade ${currentTarget.grade} • ${currentTarget.strokeCount} Goresan",
                                    fontSize = 12.sp,
                                    color = palette.textSecondary,
                                    fontWeight = FontWeight.SemiBold
                                )
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(10.dp))

                    Text(
                        text = "Pilih arti dan bacaan yang sesuai:",
                        fontSize = 12.sp,
                        color = palette.textSecondary,
                        modifier = Modifier.padding(bottom = 8.dp)
                    )

                    // 4 Pilihan Ganda Lega dengan Badge A, B, C, D
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .bringIntoViewRequester(bringIntoViewRequester),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        choices.forEachIndexed { index, choice ->
                            val isSelected = selectedChoice?.kanji == choice.kanji
                            val isTarget = choice.kanji == target.kanji
                            val label = optionLabels.getOrElse(index) { "${index + 1}" }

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
                                                    correctAnswer = target.meaningId,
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
                                                    correctAnswer = target.meaningId,
                                                    selectedAnswer = choice.meaningId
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
                                        .clip(RoundedCornerShape(14.dp))
                                        .background(cardBg)
                                        .border(BorderStroke(1.5.dp, cardBorder), RoundedCornerShape(14.dp)),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Row(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(14.dp),
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        // Option Label Badge (A, B, C, D)
                                        Box(
                                            modifier = Modifier
                                                .size(28.dp)
                                                .clip(CircleShape)
                                                .background(palette.surfaceVariant),
                                            contentAlignment = Alignment.Center
                                        ) {
                                            Text(
                                                text = label,
                                                fontSize = 13.sp,
                                                fontWeight = FontWeight.Bold,
                                                color = palette.primary
                                            )
                                        }

                                        Spacer(modifier = Modifier.width(12.dp))

                                        Column(modifier = Modifier.weight(1f)) {
                                            Text(
                                                text = choice.meaningEn,
                                                fontSize = 15.sp,
                                                fontWeight = FontWeight.Bold,
                                                color = palette.textPrimary,
                                                maxLines = 1,
                                                overflow = TextOverflow.Ellipsis
                                            )
                                            if (choice.meaningId.isNotBlank()) {
                                                Text(
                                                    text = choice.meaningId,
                                                    fontSize = 12.sp,
                                                    color = palette.textSecondary,
                                                    maxLines = 1,
                                                    overflow = TextOverflow.Ellipsis
                                                )
                                            }
                                        }

                                        Spacer(modifier = Modifier.width(10.dp))

                                        Column(
                                            modifier = Modifier.widthIn(max = 135.dp),
                                            horizontalAlignment = Alignment.End
                                        ) {
                                            Text(
                                                text = choice.onyomi.ifBlank { "-" },
                                                fontSize = 13.sp,
                                                fontWeight = FontWeight.Bold,
                                                color = palette.onyomiColor,
                                                maxLines = 1,
                                                overflow = TextOverflow.Ellipsis
                                            )
                                            Text(
                                                text = choice.kunyomi.ifBlank { "-" },
                                                fontSize = 12.sp,
                                                fontWeight = FontWeight.SemiBold,
                                                color = palette.kunyomiColor,
                                                maxLines = 1,
                                                overflow = TextOverflow.Ellipsis
                                            )
                                        }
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
