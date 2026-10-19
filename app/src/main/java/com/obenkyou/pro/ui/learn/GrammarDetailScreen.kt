package com.obenkyou.pro.ui.learn

import android.speech.tts.TextToSpeech
import android.widget.Toast
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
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
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.MenuBook
import androidx.compose.material.icons.automirrored.filled.VolumeUp
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Forum
import androidx.compose.material.icons.filled.Lightbulb
import androidx.compose.material.icons.filled.Quiz
import androidx.compose.material.icons.filled.School
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.obenkyou.pro.ObenkyouApp
import com.obenkyou.pro.data.AppDatabase
import com.obenkyou.pro.data.entity.GrammarEntity
import com.obenkyou.pro.ui.animations.AttentionAnimation
import com.obenkyou.pro.ui.animations.EntranceAnimation
import com.obenkyou.pro.ui.animations.attention
import com.obenkyou.pro.ui.animations.entrance
import com.obenkyou.pro.ui.components.AiSenseiModal
import com.obenkyou.pro.ui.components.bounceClick
import com.obenkyou.pro.ui.theme.AiPurple
import com.obenkyou.pro.ui.theme.LocalObenkyouPalette
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun GrammarDetailScreen(
    grammarId: String,
    database: AppDatabase,
    onBack: () -> Unit,
    onStartQuiz: (String) -> Unit
) {
    val context = LocalContext.current
    val palette = LocalObenkyouPalette.current
    val soundManager = remember { ObenkyouApp.instance.soundEffectManager }

    val grammar by database.grammarDao().getGrammarByIdFlow(grammarId).collectAsState(initial = null)

    // TTS Setup
    var tts by remember { mutableStateOf<TextToSpeech?>(null) }
    var ttsReady by remember { mutableStateOf(false) }

    LaunchedEffect(Unit) {
        tts = TextToSpeech(context) { status ->
            if (status == TextToSpeech.SUCCESS) {
                val res = tts?.setLanguage(Locale.JAPANESE)
                ttsReady = (res != TextToSpeech.LANG_MISSING_DATA && res != TextToSpeech.LANG_NOT_SUPPORTED)
            }
        }
    }

    DisposableEffect(Unit) {
        onDispose {
            tts?.stop()
            tts?.shutdown()
        }
    }

    fun speak(text: String) {
        if (ttsReady && text.isNotBlank()) {
            tts?.speak(text, TextToSpeech.QUEUE_FLUSH, null, "grammar_tts")
        } else {
            Toast.makeText(context, "Audio TTS belum siap / tidak tersedia", Toast.LENGTH_SHORT).show()
        }
    }

    // Interactive Quiz State
    var selectedQuizOption by remember { mutableStateOf<String?>(null) }
    var showQuizExplanation by remember { mutableStateOf(false) }

    // AI Sensei Modal State
    var showAiModal by remember { mutableStateOf(false) }
    var aiInitialQuestion by remember { mutableStateOf<String?>(null) }

    val currentGrammar = grammar

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Column {
                        Text(
                            text = currentGrammar?.title ?: "Detail Tata Bahasa",
                            fontWeight = FontWeight.Bold,
                            fontSize = 17.sp,
                            color = palette.textPrimary,
                            maxLines = 1
                        )
                        Text(
                            text = currentGrammar?.category ?: "Tata Bahasa",
                            fontSize = 11.sp,
                            color = palette.textSecondary
                        )
                    }
                },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = "Kembali",
                            tint = palette.textPrimary
                        )
                    }
                },
                actions = {
                    IconButton(
                        onClick = {
                            aiInitialQuestion = null
                            showAiModal = true
                        }
                    ) {
                        Icon(
                            imageVector = Icons.Default.AutoAwesome,
                            contentDescription = "Tanya AI Sensei",
                            tint = AiPurple
                        )
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = palette.background)
            )
        },
        bottomBar = {
            if (currentGrammar != null) {
                Surface(
                    color = palette.surface,
                    border = BorderStroke(1.dp, palette.outline),
                    shadowElevation = 8.dp
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp, vertical = 12.dp),
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        OutlinedButton(
                            onClick = {
                                aiInitialQuestion = "Bisa tolong berikan contoh kalimat lain dan cara pakai pola ini dalam situasi santai?"
                                showAiModal = true
                            },
                            modifier = Modifier.weight(1f),
                            shape = RoundedCornerShape(12.dp),
                            border = BorderStroke(1.5.dp, AiPurple)
                        ) {
                            Icon(
                                imageVector = Icons.Default.AutoAwesome,
                                contentDescription = null,
                                tint = AiPurple,
                                modifier = Modifier.size(16.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("Tanya AI", fontSize = 12.sp, color = AiPurple, fontWeight = FontWeight.SemiBold)
                        }

                        Button(
                            onClick = { onStartQuiz(currentGrammar.category) },
                            modifier = Modifier.weight(1.3f),
                            shape = RoundedCornerShape(12.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = palette.primary)
                        ) {
                            Icon(
                                imageVector = Icons.Default.Quiz,
                                contentDescription = null,
                                modifier = Modifier.size(16.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("Tes Kategori Ini", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }
        },
        containerColor = palette.background
    ) { paddingValues ->
        if (currentGrammar == null) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(paddingValues),
                contentAlignment = Alignment.Center
            ) {
                Text("Memuat data tata bahasa...", color = palette.textSecondary)
            }
            return@Scaffold
        }

        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // 1. HERO CARD
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .entrance(EntranceAnimation.FADE_IN_DOWN, durationMillis = 420),
                shape = RoundedCornerShape(20.dp),
                colors = CardDefaults.cardColors(containerColor = palette.surface),
                border = BorderStroke(1.5.dp, palette.outline),
                elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(20.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Surface(
                            shape = RoundedCornerShape(8.dp),
                            color = palette.accent.copy(alpha = 0.15f)
                        ) {
                            Text(
                                text = currentGrammar.category,
                                fontSize = 11.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = palette.accent,
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                            )
                        }

                        Surface(
                            shape = RoundedCornerShape(8.dp),
                            color = palette.primary.copy(alpha = 0.15f)
                        ) {
                            Text(
                                text = "JLPT N${currentGrammar.jlptLevel}",
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold,
                                color = palette.primary,
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(14.dp))

                    Text(
                        text = currentGrammar.title,
                        fontSize = 24.sp,
                        fontWeight = FontWeight.Bold,
                        color = palette.textPrimary
                    )

                    Spacer(modifier = Modifier.height(4.dp))

                    Text(
                        text = currentGrammar.meaningId,
                        fontSize = 15.sp,
                        fontWeight = FontWeight.Medium,
                        color = palette.textSecondary
                    )

                    Spacer(modifier = Modifier.height(16.dp))

                    // Rumus Sambungan Container
                    Surface(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(12.dp),
                        color = palette.surfaceVariant,
                        border = BorderStroke(1.dp, palette.outline)
                    ) {
                        Row(
                            modifier = Modifier.padding(12.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Filled.MenuBook,
                                contentDescription = null,
                                tint = palette.primary,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(modifier = Modifier.width(10.dp))
                            Column {
                                Text(
                                    text = "Rumus Sambungan",
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = palette.primary
                                )
                                Text(
                                    text = currentGrammar.formula,
                                    fontSize = 13.sp,
                                    fontWeight = FontWeight.SemiBold,
                                    color = palette.textPrimary
                                )
                            }
                        }
                    }
                }
            }

            // 2. NUANSA & RASA BAHASA
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .entrance(EntranceAnimation.FADE_IN_UP, durationMillis = 420, delayMillis = 60),
                shape = RoundedCornerShape(18.dp),
                colors = CardDefaults.cardColors(containerColor = palette.surface),
                border = BorderStroke(1.dp, palette.outline)
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(18.dp)
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Default.Lightbulb,
                            contentDescription = null,
                            tint = palette.accent,
                            modifier = Modifier.size(20.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = "Nuansa & Rasa Bahasa",
                            fontSize = 15.sp,
                            fontWeight = FontWeight.Bold,
                            color = palette.textPrimary
                        )
                    }

                    Spacer(modifier = Modifier.height(10.dp))

                    Text(
                        text = currentGrammar.explanationId,
                        fontSize = 13.sp,
                        lineHeight = 21.sp,
                        color = palette.textPrimary
                    )
                }
            }

            // 3. CONTOH-CONTOH KALIMAT NYATA
            val jaSentences = currentGrammar.exampleJa.split("\n").filter { it.isNotBlank() }
            val kanaSentences = currentGrammar.exampleKana.split("\n").filter { it.isNotBlank() }
            val idSentences = currentGrammar.exampleId.split("\n").filter { it.isNotBlank() }

            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .entrance(EntranceAnimation.FADE_IN_UP, durationMillis = 420, delayMillis = 120),
                shape = RoundedCornerShape(18.dp),
                colors = CardDefaults.cardColors(containerColor = palette.surface),
                border = BorderStroke(1.dp, palette.outline)
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(18.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = Icons.Default.School,
                                contentDescription = null,
                                tint = palette.primary,
                                modifier = Modifier.size(20.dp)
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = "Contoh Kalimat Nyata (${jaSentences.size})",
                                fontSize = 15.sp,
                                fontWeight = FontWeight.Bold,
                                color = palette.textPrimary
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(14.dp))

                    jaSentences.forEachIndexed { index, jaText ->
                        val kanaText = kanaSentences.getOrNull(index) ?: ""
                        val idText = idSentences.getOrNull(index) ?: ""

                        Surface(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 4.dp),
                            shape = RoundedCornerShape(12.dp),
                            color = palette.surfaceVariant.copy(alpha = 0.5f),
                            border = BorderStroke(1.dp, palette.outline.copy(alpha = 0.5f))
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(12.dp),
                                verticalAlignment = Alignment.Top
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(24.dp)
                                        .background(palette.primary.copy(alpha = 0.15f), CircleShape),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text(
                                        text = "${index + 1}",
                                        fontSize = 11.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = palette.primary
                                    )
                                }

                                Spacer(modifier = Modifier.width(10.dp))

                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = jaText,
                                        fontSize = 16.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = palette.textPrimary
                                    )
                                    if (kanaText.isNotBlank()) {
                                        Text(
                                            text = kanaText,
                                            fontSize = 12.sp,
                                            color = palette.textSecondary
                                        )
                                    }
                                    Spacer(modifier = Modifier.height(4.dp))
                                    Text(
                                        text = idText,
                                        fontSize = 13.sp,
                                        color = palette.accent,
                                        lineHeight = 18.sp
                                    )
                                }

                                IconButton(
                                    onClick = { speak(jaText) },
                                    modifier = Modifier.size(32.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.AutoMirrored.Filled.VolumeUp,
                                        contentDescription = "Dengarkan",
                                        tint = palette.primary,
                                        modifier = Modifier.size(18.dp)
                                    )
                                }
                            }
                        }
                    }
                }
            }

            // 4. SIMULASI OBROLAN NYATA (KAIWA SPEAKER A & B)
            if (currentGrammar.dialogueJa.isNotBlank()) {
                val dialogJaLines = currentGrammar.dialogueJa.split("\n").filter { it.isNotBlank() }
                val dialogKanaLines = currentGrammar.dialogueKana.split("\n").filter { it.isNotBlank() }
                val dialogIdLines = currentGrammar.dialogueId.split("\n").filter { it.isNotBlank() }

                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .entrance(EntranceAnimation.FADE_IN_UP, durationMillis = 420, delayMillis = 180),
                    shape = RoundedCornerShape(18.dp),
                    colors = CardDefaults.cardColors(containerColor = palette.surface),
                    border = BorderStroke(1.dp, palette.outline)
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(18.dp)
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = Icons.Default.Forum,
                                contentDescription = null,
                                tint = palette.accent,
                                modifier = Modifier.size(20.dp)
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = "Simulasi Obrolan Nyata (会話)",
                                fontSize = 15.sp,
                                fontWeight = FontWeight.Bold,
                                color = palette.textPrimary
                            )
                        }

                        Spacer(modifier = Modifier.height(14.dp))

                        dialogJaLines.forEachIndexed { idx, jaLine ->
                            val kanaLine = dialogKanaLines.getOrNull(idx) ?: ""
                            val idLine = dialogIdLines.getOrNull(idx) ?: ""
                            val isSpeakerA = jaLine.startsWith("A:") || idx % 2 == 0
                            val cleanJa = jaLine.removePrefix("A:").removePrefix("B:").trim()
                            val cleanKana = kanaLine.removePrefix("A:").removePrefix("B:").trim()
                            val cleanId = idLine.removePrefix("A:").removePrefix("B:").trim()

                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(vertical = 4.dp),
                                horizontalArrangement = if (isSpeakerA) Arrangement.Start else Arrangement.End
                            ) {
                                Surface(
                                    shape = RoundedCornerShape(
                                        topStart = 14.dp,
                                        topEnd = 14.dp,
                                        bottomStart = if (isSpeakerA) 2.dp else 14.dp,
                                        bottomEnd = if (isSpeakerA) 14.dp else 2.dp
                                    ),
                                    color = if (isSpeakerA) palette.surfaceVariant else palette.primary.copy(alpha = 0.12f),
                                    border = BorderStroke(1.dp, if (isSpeakerA) palette.outline else palette.primary.copy(alpha = 0.3f)),
                                    modifier = Modifier
                                        .fillMaxWidth(0.9f)
                                        .entrance(
                                            animation = if (isSpeakerA) EntranceAnimation.FADE_IN_LEFT else EntranceAnimation.FADE_IN_RIGHT,
                                            durationMillis = 360,
                                            delayMillis = 200 + idx * 40
                                        )
                                ) {
                                    Column(modifier = Modifier.padding(12.dp)) {
                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            horizontalArrangement = Arrangement.SpaceBetween,
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            Text(
                                                text = if (isSpeakerA) "Pembicara A" else "Pembicara B",
                                                fontSize = 11.sp,
                                                fontWeight = FontWeight.Bold,
                                                color = if (isSpeakerA) palette.accent else palette.primary
                                            )
                                            IconButton(
                                                onClick = { speak(cleanJa) },
                                                modifier = Modifier.size(20.dp)
                                            ) {
                                                Icon(
                                                    imageVector = Icons.AutoMirrored.Filled.VolumeUp,
                                                    contentDescription = null,
                                                    tint = palette.textSecondary,
                                                    modifier = Modifier.size(14.dp)
                                                )
                                            }
                                        }

                                        Spacer(modifier = Modifier.height(4.dp))

                                        Text(
                                            text = cleanJa,
                                            fontSize = 15.sp,
                                            fontWeight = FontWeight.Bold,
                                            color = palette.textPrimary
                                        )

                                        if (cleanKana.isNotBlank()) {
                                            Text(
                                                text = cleanKana,
                                                fontSize = 11.sp,
                                                color = palette.textSecondary
                                            )
                                        }

                                        Spacer(modifier = Modifier.height(4.dp))

                                        Text(
                                            text = cleanId,
                                            fontSize = 12.sp,
                                            color = palette.textPrimary.copy(alpha = 0.85f),
                                            lineHeight = 16.sp
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }

            // 5. INTERACTIVE KYOBEN AI SENSEI CARD
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .entrance(EntranceAnimation.ZOOM_IN_UP, durationMillis = 450, delayMillis = 240),
                shape = RoundedCornerShape(18.dp),
                colors = CardDefaults.cardColors(containerColor = AiPurple.copy(alpha = 0.08f)),
                border = BorderStroke(1.5.dp, AiPurple.copy(alpha = 0.4f))
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(18.dp)
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Default.AutoAwesome,
                            contentDescription = null,
                            tint = AiPurple,
                            modifier = Modifier.size(20.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = "Konsultasi Kyoben AI Sensei",
                            fontSize = 15.sp,
                            fontWeight = FontWeight.Bold,
                            color = AiPurple
                        )
                    }

                    Spacer(modifier = Modifier.height(6.dp))

                    Text(
                        text = "Ada hal yang masih membingungkan tentang pola ini? Pilih topik cepat atau tanyakan langsung ke AI Sensei:",
                        fontSize = 12.sp,
                        color = palette.textSecondary,
                        lineHeight = 18.sp
                    )

                    Spacer(modifier = Modifier.height(12.dp))

                    val quickPrompts = listOf(
                        "Contoh Percakapan Santai / Anime",
                        "Kapan pola ini TIDAK boleh dipakai?",
                        "Beda nuansanya dengan pola sejenis apa?",
                        "Buatkan kuis cepat untuk pola ini"
                    )

                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        quickPrompts.forEach { promptText ->
                            Surface(
                                shape = RoundedCornerShape(10.dp),
                                color = palette.surface,
                                border = BorderStroke(1.dp, AiPurple.copy(alpha = 0.3f)),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clickable {
                                        aiInitialQuestion = promptText
                                        showAiModal = true
                                    }
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.AutoAwesome,
                                        contentDescription = null,
                                        tint = AiPurple,
                                        modifier = Modifier.size(14.dp)
                                    )
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Text(
                                        text = promptText,
                                        fontSize = 12.sp,
                                        fontWeight = FontWeight.Medium,
                                        color = palette.textPrimary
                                    )
                                }
                            }
                        }
                    }
                }
            }

            // 6. MINI UJI PEMAHAMAN KILAT
            if (currentGrammar.testQuestionJa.isNotBlank()) {
                val options = currentGrammar.getOptionsList()
                val correctAnswer = options.firstOrNull() ?: ""

                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .entrance(EntranceAnimation.BOUNCE_IN_UP, durationMillis = 480, delayMillis = 280),
                    shape = RoundedCornerShape(18.dp),
                    colors = CardDefaults.cardColors(containerColor = palette.surface),
                    border = BorderStroke(1.dp, palette.outline)
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(18.dp)
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = Icons.Default.Quiz,
                                contentDescription = null,
                                tint = palette.primary,
                                modifier = Modifier.size(20.dp)
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = "Uji Pemahaman Pola Ini",
                                fontSize = 15.sp,
                                fontWeight = FontWeight.Bold,
                                color = palette.textPrimary
                            )
                        }

                        Spacer(modifier = Modifier.height(10.dp))

                        Text(
                            text = currentGrammar.testQuestionJa,
                            fontSize = 17.sp,
                            fontWeight = FontWeight.Bold,
                            color = palette.textPrimary,
                            textAlign = TextAlign.Center,
                            modifier = Modifier
                                .fillMaxWidth()
                                .background(palette.surfaceVariant.copy(alpha = 0.4f), RoundedCornerShape(10.dp))
                                .padding(14.dp)
                        )

                        Spacer(modifier = Modifier.height(14.dp))

                        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            options.shuffled(remember(currentGrammar.id) { kotlin.random.Random(42) }).forEach { option ->
                                val isSelected = selectedQuizOption == option
                                val isCorrect = option == correctAnswer

                                val cardBorder = when {
                                    selectedQuizOption == null -> palette.outline
                                    isCorrect -> palette.success
                                    isSelected -> palette.danger
                                    else -> palette.outline
                                }

                                val cardBg = when {
                                    selectedQuizOption == null -> palette.surface
                                    isCorrect -> palette.success.copy(alpha = 0.12f)
                                    isSelected -> palette.danger.copy(alpha = 0.12f)
                                    else -> palette.surface
                                }

                                Surface(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .attention(
                                            trigger = when {
                                                selectedQuizOption == null -> null
                                                isCorrect -> "correct"
                                                isSelected -> "wrong"
                                                else -> null
                                            },
                                            animation = if (isSelected && !isCorrect) AttentionAnimation.SHAKE else AttentionAnimation.TADA
                                        )
                                        .bounceClick(enabled = selectedQuizOption == null) {
                                            selectedQuizOption = option
                                            showQuizExplanation = true
                                            if (isCorrect) {
                                                soundManager.playCorrectChime(1)
                                            } else {
                                                soundManager.playWrongThud()
                                            }
                                        },
                                    shape = RoundedCornerShape(10.dp),
                                    color = cardBg,
                                    border = BorderStroke(1.5.dp, cardBorder)
                                ) {
                                    Row(
                                        modifier = Modifier.padding(12.dp),
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Text(
                                            text = option,
                                            fontSize = 15.sp,
                                            fontWeight = FontWeight.Bold,
                                            color = palette.textPrimary,
                                            modifier = Modifier.weight(1f)
                                        )

                                        if (selectedQuizOption != null) {
                                            if (isCorrect) {
                                                Icon(
                                                    imageVector = Icons.Default.CheckCircle,
                                                    contentDescription = "Benar",
                                                    tint = palette.success,
                                                    modifier = Modifier.size(18.dp)
                                                )
                                            } else if (isSelected) {
                                                Icon(
                                                    imageVector = Icons.Default.Close,
                                                    contentDescription = "Salah",
                                                    tint = palette.danger,
                                                    modifier = Modifier.size(18.dp)
                                                )
                                            }
                                        }
                                    }
                                }
                            }
                        }

                        AnimatedVisibility(
                            visible = showQuizExplanation,
                            enter = fadeIn(),
                            exit = fadeOut()
                        ) {
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(top = 12.dp)
                                    .background(palette.surfaceVariant, RoundedCornerShape(10.dp))
                                    .padding(12.dp)
                            ) {
                                Text(
                                    text = "Pembahasan:",
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = palette.primary
                                )
                                Spacer(modifier = Modifier.height(4.dp))
                                Text(
                                    text = currentGrammar.testExplanation.ifBlank { currentGrammar.explanationId },
                                    fontSize = 12.sp,
                                    color = palette.textPrimary,
                                    lineHeight = 17.sp
                                )
                            }
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(24.dp))
        }
    }

    // Kyoben AI Sensei Modal Dialog
    if (showAiModal && currentGrammar != null) {
        AiSenseiModal(
            contextItem = currentGrammar.title,
            contextType = "GRAMMAR",
            contextDetail = "Rumus: ${currentGrammar.formula}\nMakna: ${currentGrammar.meaningId}\nNuansa: ${currentGrammar.explanationId}\nContoh: ${currentGrammar.exampleJa} (${currentGrammar.exampleId})\nKaiwa: ${currentGrammar.dialogueJa} (${currentGrammar.dialogueId})",
            initialQuestion = aiInitialQuestion,
            onDismiss = { showAiModal = false }
        )
    }
}
