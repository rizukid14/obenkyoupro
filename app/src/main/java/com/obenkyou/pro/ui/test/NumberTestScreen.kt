package com.obenkyou.pro.ui.test

import kotlinx.coroutines.delay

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
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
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
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.obenkyou.pro.ObenkyouApp
import com.obenkyou.pro.data.AppDatabase
import com.obenkyou.pro.data.HistoryEntry
import com.obenkyou.pro.data.HistoryStore
import com.obenkyou.pro.data.entity.NumberEntity
import androidx.compose.ui.zIndex
import androidx.compose.foundation.layout.offset
import com.obenkyou.pro.ui.components.FloatingStreakPopup
import com.obenkyou.pro.ui.components.ConfettiParticleBurst
import com.obenkyou.pro.domain.engine.StatisticalWeightEngine
import com.obenkyou.pro.domain.engine.XpEngine
import com.obenkyou.pro.ui.components.QuizTopBar
import com.obenkyou.pro.ui.animations.AttentionAnimation
import com.obenkyou.pro.ui.animations.attention
import com.obenkyou.pro.ui.components.bounce
import com.obenkyou.pro.ui.components.bounceClick
import com.obenkyou.pro.ui.theme.LocalObenkyouPalette
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun NumberTestScreen(
    database: AppDatabase,
    onBack: () -> Unit
) {
    val context = LocalContext.current
    val palette = LocalObenkyouPalette.current
    val soundManager = remember { ObenkyouApp.instance.soundEffectManager }
    val scope = rememberCoroutineScope()

    val numberList by database.numberDao().getAllNumbers().collectAsState(initial = emptyList())
    val userStats by database.userStatDao().getStatsByCategory("NUMBER").collectAsState(initial = emptyList())
    val statsMap = remember(userStats) { userStats.associateBy({ it.itemId }, { it.statisticalWeight }) }
    val statsEntityMap = remember(userStats) { userStats.associateBy { it.itemId } }

    val session = rememberTestSession("NUMBER", "BASIC")
    var streak by remember { mutableIntStateOf(0) }
    var showConfetti by remember { mutableStateOf(false) }

    var target by remember { mutableStateOf<NumberEntity?>(null) }
    var choices by remember { mutableStateOf<List<NumberEntity>>(emptyList()) }
    var chosenId by remember { mutableStateOf<String?>(null) }
    var autoNextSeconds by remember(target) { mutableIntStateOf(0) }
    var isAutoNextCancelled by remember(target) { mutableStateOf(false) }

    val scrollState = rememberScrollState()

    LaunchedEffect(chosenId) {
        if (chosenId != null) {
            kotlinx.coroutines.delay(80)
            scrollState.animateScrollTo(
                value = scrollState.maxValue,
                animationSpec = spring(
                    dampingRatio = Spring.DampingRatioLowBouncy,
                    stiffness = Spring.StiffnessMediumLow
                )
            )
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
        if (numberList.size < 2) return
        chosenId = null
        showConfetti = false

        // Sampling tanpa pengembalian: saring angka yang sudah diuji pada sesi ini
        val testedIds = session.testedItems.map { it.itemId }.toSet()
        val availableList = numberList.filter { it.id !in testedIds }
        val pool = if (availableList.isNotEmpty()) availableList else numberList

        val t = StatisticalWeightEngine.selectWeightedItem(pool) { item ->
            statsMap[AppDatabase.statKey("NUMBER", item.id)] ?: StatisticalWeightEngine.INITIAL_WEIGHT
        } ?: pool.random()
        target = t
        choices = StatisticalWeightEngine.generateChoices(
            correctItem = t,
            pool = numberList,
            totalChoices = 4,
            idProvider = { it.id }
        )
    }

    LaunchedEffect(numberList) {
        if (numberList.isNotEmpty() && target == null) loadNewQuestion()
    }

    LaunchedEffect(chosenId, isAutoNextCancelled) {
        val isCorrect = chosenId != null && chosenId == target?.id
        if (!isCorrect || isAutoNextCancelled) {
            autoNextSeconds = 0
            return@LaunchedEffect
        }
        for (remaining in 5 downTo 1) {
            if (isAutoNextCancelled) break
            autoNextSeconds = remaining
            delay(1000)
        }
        if (!isAutoNextCancelled && chosenId == target?.id) {
            autoNextSeconds = 0
            if (session.isComplete) {
                session.finish()
                ObenkyouApp.instance.appScope.launch {
                    database.commitSessionAnswers("NUMBER", session.testedItems)
                }
                HistoryStore.appendAll(
                    context,
                    session.testedItems.map {
                        HistoryEntry(
                            itemId = it.itemId,
                            displayName = it.displayName,
                            category = "NUMBER",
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
        }
    }

    // Popup lanjutkan/mulai ulang sesi + peringatan simpan/buang progres saat keluar tes.
    val handleBack = rememberTestExitGuard(
        session = session,
        moduleLabel = "Angka & Hitungan",
        onExit = onBack
    )

    Scaffold(
        topBar = {
            if (!session.finished) {
                QuizTopBar(
                    title = "Tes Angka",
                    subtitle = "Angka & Hitungan (数字)",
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
                            Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Kembali", tint = palette.textPrimary)
                        }
                    },
                    colors = TopAppBarDefaults.topAppBarColors(containerColor = palette.background)
                )
            }
        },
        containerColor = palette.background
    ) { paddingValues ->
        if (session.finished) {
            TestResultScreen(
                modifier = Modifier.padding(paddingValues),
                title = "Tes Angka (数字)",
                score = session.score,
                errors = session.errors,
                total = session.total,
                testedItems = session.testedItems,
                inputSessionBonus = session.sessionBonus,
                onRestart = { session.restart(); loadNewQuestion() },
                onFinish = { session.restart(); onBack() },
                sessionCategory = session.category,
                sessionMode = session.mode
            )
            return@Scaffold
        }
        Box(modifier = Modifier.fillMaxSize()) {
            val t = target
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(paddingValues)
                    .verticalScroll(scrollState)
                    .padding(16.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
            if (t == null) {
                Text("Memuat angka...", color = palette.textSecondary)
                return@Column
            }

            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 8.dp),
                shape = RoundedCornerShape(20.dp),
                colors = CardDefaults.cardColors(containerColor = palette.surface),
                border = BorderStroke(1.5.dp, palette.outline)
            ) {
                AnimatedContent(
                    targetState = t,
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
                    label = "number_prompt_anim"
                ) { currentTarget ->
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(24.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text(
                            text = "PILIH BACAAN (ROMAJI) YANG TEPAT:",
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            color = palette.primary
                        )
                        Spacer(modifier = Modifier.height(10.dp))
                        Text(
                            text = currentTarget.kanji,
                            fontSize = 72.sp,
                            fontWeight = FontWeight.Bold,
                            color = palette.onyomiColor
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = currentTarget.meaningId,
                            fontSize = 14.sp,
                            color = palette.textSecondary
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            Column(
                modifier = Modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                choices.forEach { choice ->
                    val isChosen = chosenId == choice.id
                    val isCorrect = choice.id == t.id
                    val targetBg = when {
                        chosenId != null && isCorrect -> palette.success.copy(alpha = 0.15f)
                        isChosen && !isCorrect -> palette.danger.copy(alpha = 0.15f)
                        else -> palette.surface
                    }
                    val cardBg by animateColorAsState(
                        targetValue = targetBg,
                        animationSpec = tween(220, easing = FastOutSlowInEasing),
                        label = "choice_bg"
                    )

                    val targetBorder = when {
                        chosenId != null && isCorrect -> palette.success
                        isChosen && !isCorrect -> palette.danger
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
                            .zIndex(if (chosenId != null && isCorrect) 30f else 1f),
                        contentAlignment = Alignment.Center
                    ) {
                        Box(
                            modifier = Modifier
                                .attention(
                                    trigger = when {
                                        chosenId == null -> null
                                        isCorrect -> "correct"
                                        isChosen -> "wrong"
                                        else -> null
                                    },
                                    animation = if (isChosen && !isCorrect) AttentionAnimation.SHAKE else AttentionAnimation.TADA
                                )
                                .fillMaxWidth()
                                .bounceClick(enabled = chosenId == null) {
                                    chosenId = choice.id
                                    session.record(isCorrect)
                                    if (isCorrect) {
                                        streak++
                                        if (streak % 5 == 0) {
                                            soundManager.playStreakFanfare()
                                        } else {
                                            soundManager.playCorrectChime(streak)
                                        }
                                        showConfetti = true
                                        val statKey = AppDatabase.statKey("NUMBER", t.id)
                                        val stat = statsEntityMap[statKey]
                                        val prevCorrect = stat?.correctCount ?: 0
                                        val prevWrong = stat?.wrongCount ?: 0
                                        val oldWeight = stat?.statisticalWeight ?: StatisticalWeightEngine.INITIAL_WEIGHT
                                        val newWeight = StatisticalWeightEngine.calculateCorrectWeight(oldWeight, prevCorrect, prevWrong)
                                        val isMastered = oldWeight < 20
                                        val awarded = ObenkyouApp.instance.onCorrectAnswer(
                                            baseXp = XpEngine.getBaseXp(XpEngine.Module.NUMBER),
                                            isAlreadyMastered = isMastered
                                        )
                                        session.recordItemResult(
                                            itemId = t.id,
                                            displayName = t.kanji,
                                            subtext = "${t.arabic} • ${t.kana} (${t.romaji})",
                                            wasCorrect = true,
                                            oldWeight = oldWeight,
                                            newWeight = newWeight,
                                            correctAnswer = t.romaji,
                                            earnedXp = awarded
                                        )
                                    } else {
                                        streak = 0
                                        showConfetti = false
                                        soundManager.playWrongThud()
                                        ObenkyouApp.instance.onWrongAnswer()
                                        val statKey = AppDatabase.statKey("NUMBER", t.id)
                                        val stat = statsEntityMap[statKey]
                                        val prevCorrect = stat?.correctCount ?: 0
                                        val prevWrong = stat?.wrongCount ?: 0
                                        val oldWeight = stat?.statisticalWeight ?: StatisticalWeightEngine.INITIAL_WEIGHT
                                        val newWeight = StatisticalWeightEngine.calculateWrongWeight(oldWeight, prevCorrect, prevWrong)
                                        session.recordItemResult(
                                            itemId = t.id,
                                            displayName = t.kanji,
                                            subtext = "${t.arabic} • ${t.kana} (${t.romaji})",
                                            wasCorrect = false,
                                            oldWeight = oldWeight,
                                            newWeight = newWeight,
                                            correctAnswer = t.romaji,
                                            selectedAnswer = choice.romaji
                                        )
                                    }
                                }
                                .clip(RoundedCornerShape(14.dp))
                                .background(cardBg)
                                .border(BorderStroke(1.5.dp, cardBorder), RoundedCornerShape(14.dp)),
                            contentAlignment = Alignment.Center
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(16.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = choice.kana,
                                    fontSize = 20.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = if (chosenId != null && isCorrect) palette.success else palette.kunyomiColor
                                )
                                Text(
                                    text = choice.romaji,
                                    fontSize = 16.sp,
                                    color = palette.textPrimary
                                )
                            }
                        }

                        // Floating Streak Popup tepat menempel di atas kartu jawaban benar saat combo >= 2
                        if (chosenId != null && isCorrect && streak >= 2) {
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

            if (chosenId != null) {
                Button(
                    onClick = {
                        if (session.isComplete) {
                            session.finish()
                            ObenkyouApp.instance.appScope.launch {
                                database.commitSessionAnswers("NUMBER", session.testedItems)
                            }
                            HistoryStore.appendAll(
                                context,
                                session.testedItems.map {
                                    HistoryEntry(
                                        itemId = it.itemId,
                                        displayName = it.displayName,
                                        category = "NUMBER",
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
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(12.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = palette.primary)
                ) {
                    Text(if (chosenId == target?.id && autoNextSeconds > 0) "Lanjut Soal Berikutnya ($autoNextSeconds s) ▶" else "Lanjut Soal Berikutnya ▶", fontWeight = FontWeight.Bold, color = palette.onPrimary)
                }
            }

            Spacer(modifier = Modifier.height(24.dp))
        }

        ConfettiParticleBurst(trigger = showConfetti)
    }
}
}

