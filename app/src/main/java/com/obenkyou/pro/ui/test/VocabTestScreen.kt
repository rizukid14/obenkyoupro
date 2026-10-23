package com.obenkyou.pro.ui.test

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.ExperimentalFoundationApi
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
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.zIndex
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
import com.obenkyou.pro.data.HistoryEntry
import com.obenkyou.pro.data.HistoryStore
import com.obenkyou.pro.data.entity.QuizQuestionEntity
import com.obenkyou.pro.data.entity.VocabEntity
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
import com.obenkyou.pro.ui.components.bounceClick
import com.obenkyou.pro.ui.learn.KanjiDetailScreen
import com.obenkyou.pro.ui.learn.VocabDetailScreen
import com.obenkyou.pro.ui.theme.LocalObenkyouPalette
import kotlinx.coroutines.launch

private fun isBadMeaning(meaning: String): Boolean {
    val lower = meaning.trim().lowercase()
    if (lower.isBlank()) return true
    if (lower.startsWith("jlpt n") && (lower.contains("vocab") || lower.contains("kosakata"))) return true
    return false
}

@OptIn(ExperimentalMaterial3Api::class, ExperimentalFoundationApi::class)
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
    val clozeQuestions by database.quizQuestionDao().getQuestionsByModuleAndLevel("VOCAB", selectedLevelValue).collectAsState(initial = emptyList())
    val kanjiList by database.kanjiDao().getAllKanji().collectAsState(initial = emptyList())
    val kanjiMap = remember(kanjiList) { kanjiList.associateBy { it.kanji } }
    val vocabMap = remember(vocabList) { vocabList.associateBy { it.word } }
    val userStats by database.userStatDao().getStatsByCategory("VOCAB").collectAsState(initial = emptyList())
    val statsMap = remember(userStats) { userStats.associateBy({ it.itemId }, { it.statisticalWeight }) }

    val activeVocabList = remember(vocabList, selectedLevelValue) {
        val base = if (selectedLevelValue == 0) vocabList
        else vocabList.filter { it.jlptLevel == selectedLevelValue }
        base.filter { !isBadMeaning(it.meaningId) && !isBadMeaning(it.meaningEn) }
    }


    val targetTotalQuestions = remember(activeVocabList, vocabList) {
        val pool = if (activeVocabList.isNotEmpty()) activeVocabList else vocabList
        val prefCount = com.obenkyou.pro.data.AppPreferences.getTestQuestionCount(context)
        if (pool.isNotEmpty()) minOf(prefCount, pool.size) else prefCount
    }

    val session = rememberTestSession("VOCAB", submode, customTotal = targetTotalQuestions)
    var streak by remember { mutableIntStateOf(0) }

    var currentTargetVocab by remember { mutableStateOf<VocabEntity?>(null) }
    var currentClozeQuestion by remember { mutableStateOf<QuizQuestionEntity?>(null) }
    var testedClozeIds by remember { mutableStateOf(setOf<String>()) }
    var choices by remember { mutableStateOf<List<VocabEntity>>(emptyList()) }
    var selectedChoice by remember { mutableStateOf<VocabEntity?>(null) }
    var activeFeedback by remember { mutableStateOf<AnswerFeedbackData?>(null) }

    var showConfetti by remember { mutableStateOf(false) }
    var floatingText by remember { mutableStateOf("") }
    var showAiSensei by remember { mutableStateOf(false) }
    var aiTargetItem by remember { mutableStateOf("") }
    var overlayVocabId by remember { mutableStateOf<Int?>(null) }
    // Rantai kanji di overlay: item terakhir = kanji yang sedang dilihat. Tombol back
    // menelusuri rantai satu per satu dan hanya menutup overlay saat kembali ke awal.
    val overlayKanjiChain = remember { mutableStateListOf<String>() }
    val overlayKanjiChar = overlayKanjiChain.lastOrNull()
    var fullTextDetail by remember { mutableStateOf<FullTextDetailData?>(null) }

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
        val rawPool = if (activeVocabList.isNotEmpty()) activeVocabList else vocabList
        if (rawPool.isEmpty() && clozeQuestions.isEmpty()) return
        selectedChoice = null
        activeFeedback = null
        showConfetti = false

        val testedWords = session.testedItems.map { it.itemId }.toSet()
        val availableList = rawPool.filter { it.word !in testedWords }
        val pool = if (availableList.isNotEmpty()) availableList else rawPool

        // Pada mode VOCAB_FIND, variasikan antara soal isian rumpang kontekstual dan tebak arti klasik
        val availableCloze = clozeQuestions.filter { it.id !in testedClozeIds }
        val shouldPickCloze = submode == "VOCAB_FIND" && availableCloze.isNotEmpty() && (Math.random() < 0.5 || pool.isEmpty())

        if (shouldPickCloze) {
            val chosenCloze = StatisticalWeightEngine.selectWeightedItem(availableCloze) { q ->
                statsMap[AppDatabase.statKey("VOCAB", q.targetItemId)] ?: StatisticalWeightEngine.INITIAL_WEIGHT
            } ?: availableCloze.random()

            currentClozeQuestion = chosenCloze
            testedClozeIds = testedClozeIds + chosenCloze.id

            val targetWord = chosenCloze.targetItemId
            val targetEntity = vocabMap[targetWord] ?: VocabEntity(
                id = targetWord.hashCode(),
                word = targetWord,
                readingKana = chosenCloze.questionKana,
                readingRomaji = "",
                meaningId = chosenCloze.translationId,
                meaningEn = chosenCloze.explanation,
                jlptLevel = chosenCloze.jlptLevel,
                kanjiComponents = ""
            )
            currentTargetVocab = targetEntity

            val optionsWords = chosenCloze.getOptionsList()
            choices = optionsWords.map { w ->
                vocabMap[w] ?: VocabEntity(
                    id = w.hashCode(),
                    word = w,
                    readingKana = "",
                    readingRomaji = "",
                    meaningId = "",
                    meaningEn = "",
                    jlptLevel = chosenCloze.jlptLevel,
                    kanjiComponents = ""
                )
            }
        } else {
            currentClozeQuestion = null
            val target = StatisticalWeightEngine.selectWeightedItem(pool) { item ->
                statsMap[AppDatabase.statKey("VOCAB", item.word)] ?: StatisticalWeightEngine.INITIAL_WEIGHT
            } ?: pool.random()

            currentTargetVocab = target
            choices = StatisticalWeightEngine.generateChoices(
                correctItem = target,
                pool = if (pool.size >= 4) pool else (if (activeVocabList.isNotEmpty()) activeVocabList else vocabList),
                totalChoices = 4,
                idProvider = { it.id }
            )
        }
    }

    LaunchedEffect(activeVocabList, clozeQuestions) {
        if ((activeVocabList.isNotEmpty() || clozeQuestions.isNotEmpty()) && currentTargetVocab == null) {
            loadNewQuestion()
        }
    }

    // Popup lanjutkan/mulai ulang sesi + peringatan simpan/buang progres saat keluar tes.
    val handleBack = rememberTestExitGuard(
        session = session,
        moduleLabel = if (submode == "VOCAB_FIND") "Kosakata — Find Word" else "Kosakata — Recognise Word",
        onExit = onBack
    )

    Box(modifier = Modifier.fillMaxSize()) {
    Scaffold(
        topBar = {
            if (!session.finished) {
                val levelLabel = if (selectedLevelValue == 0) "Semua Level" else "JLPT N$selectedLevelValue"
                QuizTopBar(
                    title = if (submode == "VOCAB_FIND") "Tebak Kata" else "Kenali Kata",
                    subtitle = "$levelLabel • ${if (submode == "VOCAB_FIND") "Find Word" else "Recognise Word"}",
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
                        externalCancelAutoNext = overlayVocabId != null || overlayKanjiChain.isNotEmpty() || showAiSensei || fullTextDetail != null,
                        onOpenLearn = { word ->
                                                ObenkyouApp.instance.appScope.launch {
                                val v = database.vocabDao().getVocabByWord(word)
                                if (v != null) overlayVocabId = v.id
                            }
                        },
                        onOpenKanji = { overlayKanjiChain.clear(); overlayKanjiChain.add(it) },
                        onNextQuestion = {
                            if (session.isComplete) {
                                session.finish()
                                HistoryStore.appendAll(
                                    context,
                                    session.testedItems.map {
                                        HistoryEntry(
                                            itemId = it.itemId,
                                            displayName = it.displayName,
                                            category = "VOCAB",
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
                            aiTargetItem = if (currentClozeQuestion != null) {
                                "${currentClozeQuestion?.targetItemId} (Soal: ${currentClozeQuestion?.questionJa} - Makna: ${currentClozeQuestion?.translationId} - Pembahasan: ${currentClozeQuestion?.explanation})"
                            } else {
                                it
                            }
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
                title = if (submode == "VOCAB_FIND") "Find Word (Pilihan Ganda)" else "Recognise Word",
                score = session.score,
                errors = session.errors,
                total = session.total,
                testedItems = session.testedItems,
                inputSessionBonus = session.sessionBonus,
                onRestart = { testedClozeIds = emptySet(); session.restart(); loadNewQuestion() },
                onFinish = { session.restart(); onBack() },
                onItemClick = { onNavigateToLearnVocab(it) },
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
            val target = currentTargetVocab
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
                                if (currentClozeQuestion != null) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Text(
                                            text = currentClozeQuestion?.category ?: "Konteks Kalimat",
                                            fontSize = 11.sp,
                                            fontWeight = FontWeight.SemiBold,
                                            color = palette.accent
                                        )
                                        Text(
                                            text = "JLPT N${currentClozeQuestion?.jlptLevel ?: currentTarget.jlptLevel} • Konteks",
                                            fontSize = 11.sp,
                                            fontWeight = FontWeight.Bold,
                                            color = palette.primary
                                        )
                                    }
                                    Spacer(modifier = Modifier.height(10.dp))
                                    Text(
                                        text = currentClozeQuestion?.questionJa ?: "",
                                        fontSize = 20.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = palette.textPrimary,
                                        textAlign = TextAlign.Center,
                                        lineHeight = 28.sp
                                    )
                                    Spacer(modifier = Modifier.height(6.dp))
                                    Text(
                                        text = currentClozeQuestion?.translationId ?: "",
                                        fontSize = 13.sp,
                                        color = palette.textSecondary,
                                        textAlign = TextAlign.Center,
                                        lineHeight = 18.sp
                                    )
                                } else if (submode == "VOCAB_FIND") {
                                    Text(
                                        text = "PILIH KOSAKATA JEPANG YANG TEPAT:",
                                        fontSize = 11.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = palette.primary
                                    )
                                    Spacer(modifier = Modifier.height(8.dp))
                                    Text(
                                        text = currentTarget.meaningEn,
                                        fontSize = 22.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = palette.textPrimary,
                                        textAlign = TextAlign.Center
                                    )
                                    if (currentTarget.meaningId.isNotBlank()) {
                                        Spacer(modifier = Modifier.height(4.dp))
                                        Text(
                                            text = currentTarget.meaningId,
                                            fontSize = 13.sp,
                                            color = palette.textSecondary,
                                            textAlign = TextAlign.Center
                                        )
                                    }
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
                        modifier = Modifier
                            .fillMaxWidth()
                            .bringIntoViewRequester(bringIntoViewRequester),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        choices.forEach { choice ->
                            val isSelected = if (currentClozeQuestion != null) {
                                selectedChoice?.word == choice.word
                            } else {
                                selectedChoice?.id == choice.id
                            }
                            val isTarget = if (currentClozeQuestion != null) {
                                choice.word == currentClozeQuestion?.correctAnswer
                            } else {
                                choice.id == target.id
                            }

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
                                                title = choice.word,
                                                subtitle = "${choice.readingKana} (${choice.readingRomaji})",
                                                meaningId = choice.meaningId,
                                                meaningEn = choice.meaningEn
                                            )
                                        }
                                    ) {
                                        selectedChoice = choice
                                        val isCorrect = if (currentClozeQuestion != null) {
                                            choice.word == currentClozeQuestion?.correctAnswer
                                        } else {
                                            choice.id == target.id
                                        }
                                        val targetWord = currentClozeQuestion?.targetItemId ?: target.word
                                        val targetSubtext = if (currentClozeQuestion != null) {
                                            currentClozeQuestion?.translationId ?: ""
                                        } else {
                                            "${target.readingKana} • ${target.meaningId}"
                                        }
                                        val targetCorrectAnswer = if (currentClozeQuestion != null) {
                                            currentClozeQuestion?.correctAnswer ?: target.word
                                        } else {
                                            target.word
                                        }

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
                                                module = XpEngine.Module.VOCAB,
                                                jlptLevel = currentClozeQuestion?.jlptLevel ?: target.jlptLevel
                                            )
                                            ObenkyouApp.instance.appScope.launch {
                                                val res = database.recordAnswer("VOCAB", targetWord, true)
                                                val isMastered = res.oldWeight < 20
                                                val awardedXp = ObenkyouApp.instance.onCorrectAnswer(baseXp = baseXp, isAlreadyMastered = isMastered)
                                                floatingText = when {
                                                    isMastered -> if (streak >= 3) "x$streak COMBO! (Mahir)" else "Mahir (0 XP)"
                                                    streak >= 3 -> "x$streak COMBO! +${awardedXp} XP"
                                                    else -> "+${awardedXp} XP"
                                                }
                                                session.recordItemResult(
                                                    itemId = targetWord,
                                                    displayName = targetWord,
                                                    subtext = targetSubtext,
                                                    wasCorrect = true,
                                                    oldWeight = res.oldWeight,
                                                    newWeight = res.newWeight,
                                                    correctAnswer = targetCorrectAnswer,
                                                    selectedAnswer = choice.word,
                                                    earnedXp = awardedXp
                                                )
                                            }
                                        } else {
                                            streak = 0
                                            showConfetti = false
                                            soundManager.playWrongThud()
                                            ObenkyouApp.instance.onWrongAnswer()
                                            ObenkyouApp.instance.appScope.launch {
                                                val res = database.recordAnswer("VOCAB", targetWord, false)
                                                session.recordItemResult(
                                                    itemId = targetWord,
                                                    displayName = targetWord,
                                                    subtext = targetSubtext,
                                                    wasCorrect = false,
                                                    oldWeight = res.oldWeight,
                                                    newWeight = res.newWeight,
                                                    correctAnswer = targetCorrectAnswer,
                                                    selectedAnswer = choice.word,
                                                    earnedXp = 0
                                                )
                                            }
                                        }

                                        activeFeedback = AnswerFeedbackData(
                                            isCorrect = isCorrect,
                                            selectedItem = choice.word,
                                            readingKana = if (currentClozeQuestion != null) currentClozeQuestion?.questionKana ?: choice.readingKana else choice.readingKana,
                                            readingRomaji = choice.readingRomaji,
                                            meaningId = if (currentClozeQuestion != null) currentClozeQuestion?.translationId ?: choice.meaningId else choice.meaningId,
                                            meaningEn = if (currentClozeQuestion != null) currentClozeQuestion?.explanation ?: choice.meaningEn else choice.meaningEn,
                                            kanjiComponents = choice.getKanjiList(),
                                            correctItem = if (!isCorrect) targetCorrectAnswer else null,
                                            correctMeaningId = if (!isCorrect) (if (currentClozeQuestion != null) currentClozeQuestion?.translationId else target.meaningId) else null,
                                            correctMeaningEn = if (!isCorrect) (if (currentClozeQuestion != null) currentClozeQuestion?.explanation else target.meaningEn) else null,
                                            correctReadingKana = if (!isCorrect) (if (currentClozeQuestion != null) currentClozeQuestion?.questionKana else target.readingKana) else null,
                                            correctReadingRomaji = if (!isCorrect) target.readingRomaji else null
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
                                    if (submode == "VOCAB_FIND") {
                                        Text(
                                            text = choice.word,
                                            fontSize = 22.sp,
                                            fontWeight = FontWeight.Bold,
                                            color = palette.textPrimary,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                        Spacer(modifier = Modifier.width(10.dp))
                                        Text(
                                            text = choice.readingKana,
                                            fontSize = 14.sp,
                                            color = palette.kunyomiColor,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                    } else {
                                        Column {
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



        overlayVocabId?.let { id ->
            VocabDetailScreen(
                vocabId = id,
                database = database,
                onBack = { overlayVocabId = null },
                onNavigateKanji = {
                    overlayVocabId = null
                    overlayKanjiChain.clear(); overlayKanjiChain.add(it)
                }
            )
        }
        overlayKanjiChar?.let { char ->
            KanjiDetailScreen(
                kanjiChar = char,
                database = database,
                onBack = { overlayKanjiChain.clear() },
                onNavigateKanji = { if (overlayKanjiChain.lastOrNull() != it) overlayKanjiChain.add(it) }
            )
        }
    }

    BackHandler(enabled = overlayVocabId != null || overlayKanjiChain.isNotEmpty()) {
        if (overlayKanjiChain.size > 1) {
            overlayKanjiChain.removeAt(overlayKanjiChain.lastIndex)
        } else if (overlayKanjiChain.isNotEmpty()) {
            overlayKanjiChain.clear()
        } else {
            overlayVocabId = null
        }
    }

    if (showAiSensei) {
        AiSenseiModal(
            contextItem = aiTargetItem,
            contextType = "VOCAB",
            onDismiss = { showAiSensei = false }
        )
    }

    FullTextDetailDialog(
        data = fullTextDetail,
        onDismiss = { fullTextDetail = null }
    )
}
