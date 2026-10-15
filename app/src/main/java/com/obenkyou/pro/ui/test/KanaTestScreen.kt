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
import com.obenkyou.pro.ui.components.bounce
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.obenkyou.pro.ObenkyouApp
import com.obenkyou.pro.data.AppDatabase
import com.obenkyou.pro.data.entity.KanaEntity
import com.obenkyou.pro.domain.engine.StatisticalWeightEngine
import com.obenkyou.pro.ui.theme.LocalObenkyouPalette
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun KanaTestScreen(
    kanaType: String,
    database: AppDatabase,
    onBack: () -> Unit
) {
    val palette = LocalObenkyouPalette.current
    val soundManager = remember { ObenkyouApp.instance.soundEffectManager }
    val scope = rememberCoroutineScope()

    val kanaList by database.kanaDao().getKanaByType(kanaType).collectAsState(initial = emptyList())
    val userStats by database.userStatDao().getStatsByCategory("KANA").collectAsState(initial = emptyList())
    val statsMap = remember(userStats) { userStats.associateBy({ it.itemId }, { it.statisticalWeight }) }

    val session = rememberTestSession("KANA", kanaType)

    var target by remember { mutableStateOf<KanaEntity?>(null) }
    var choices by remember { mutableStateOf<List<KanaEntity>>(emptyList()) }
    var chosenRomaji by remember { mutableStateOf<String?>(null) }

    val scrollState = rememberScrollState()

    LaunchedEffect(chosenRomaji) {
        if (chosenRomaji != null) {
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
        if (kanaList.size < 2) return
        chosenRomaji = null
        val t = StatisticalWeightEngine.selectWeightedItem(kanaList) { item ->
            statsMap[AppDatabase.statKey("KANA", item.character)] ?: StatisticalWeightEngine.INITIAL_WEIGHT
        } ?: kanaList.random()
        target = t
        choices = StatisticalWeightEngine.generateChoices(
            correctItem = t,
            pool = kanaList,
            totalChoices = 4,
            idProvider = { it.id }
        )
    }

    LaunchedEffect(kanaList) {
        if (kanaList.isNotEmpty() && target == null) loadNewQuestion()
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
                                text = if (kanaType == "KATAKANA") "Tes Katakana" else "Tes Hiragana",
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
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back", tint = palette.textPrimary)
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = palette.background)
            )
        },
        containerColor = palette.background
    ) { paddingValues ->
        if (session.finished) {
            TestResultScreen(
                title = if (kanaType == "KATAKANA") "Tes Katakana" else "Tes Hiragana",
                score = session.score,
                errors = session.errors,
                total = session.total,
                testedItems = session.testedItems,
                onRestart = { session.restart(); loadNewQuestion() },
                onFinish = { session.restart(); onBack() }
            )
            return@Scaffold
        }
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
                Text("Memuat kana...", color = palette.textSecondary)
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
                    label = "kana_prompt_anim"
                ) { currentTarget ->
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(24.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text(
                            text = "PILIH ROMAJI YANG TEPAT:",
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            color = palette.primary
                        )
                        Spacer(modifier = Modifier.height(10.dp))
                        Text(
                            text = currentTarget.character,
                            fontSize = 72.sp,
                            fontWeight = FontWeight.Bold,
                            color = palette.textPrimary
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
                    val isChosen = chosenRomaji == choice.romaji
                    val isCorrect = choice.romaji == t.romaji
                    val targetBg = when {
                        chosenRomaji != null && isCorrect -> palette.masteryMastered.copy(alpha = 0.22f)
                        isChosen && !isCorrect -> palette.masteryHard.copy(alpha = 0.22f)
                        else -> palette.surface
                    }
                    val cardBg by animateColorAsState(
                        targetValue = targetBg,
                        animationSpec = tween(220, easing = FastOutSlowInEasing),
                        label = "choice_bg"
                    )

                    val targetBorder = when {
                        chosenRomaji != null && isCorrect -> palette.masteryMastered
                        isChosen && !isCorrect -> palette.masteryHard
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
                            .clickable(enabled = chosenRomaji == null) {
                                chosenRomaji = choice.romaji
                                session.record(isCorrect)
                                if (isCorrect) {
                                    soundManager.playCorrectChime()
                                    ObenkyouApp.instance.onCorrectAnswer()
                                    scope.launch {
                                        val res = database.recordAnswer("KANA", t.character, true)
                                        session.recordItemResult(
                                            itemId = t.character,
                                            displayName = t.character,
                                            subtext = "Romaji: ${t.romaji}",
                                            wasCorrect = true,
                                            oldWeight = res.oldWeight,
                                            newWeight = res.newWeight
                                        )
                                    }
                                } else {
                                    soundManager.playWrongThud()
                                    ObenkyouApp.instance.onWrongAnswer()
                                    scope.launch {
                                        val res = database.recordAnswer("KANA", t.character, false)
                                        session.recordItemResult(
                                            itemId = t.character,
                                            displayName = t.character,
                                            subtext = "Romaji: ${t.romaji}",
                                            wasCorrect = false,
                                            oldWeight = res.oldWeight,
                                            newWeight = res.newWeight
                                        )
                                    }
                                }
                            },
                        shape = RoundedCornerShape(14.dp),
                        colors = CardDefaults.cardColors(containerColor = cardBg),
                        border = BorderStroke(1.5.dp, cardBorder)
                    ) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(16.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = choice.romaji,
                                fontSize = 22.sp,
                                fontWeight = FontWeight.Bold,
                                color = if (chosenRomaji != null && isCorrect) palette.masteryMastered else palette.textPrimary
                            )
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            if (chosenRomaji != null) {
                Button(
                    onClick = {
                        soundManager.playCardTap()
                        if (session.isComplete) session.finish() else loadNewQuestion()
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .bounce(),
                    shape = RoundedCornerShape(12.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = palette.primary,
                        contentColor = palette.onPrimary
                    )
                ) {
                    Text("Lanjut Soal Berikutnya", fontWeight = FontWeight.Bold)
                }
            }

            Spacer(modifier = Modifier.height(24.dp))
        }
    }
}
