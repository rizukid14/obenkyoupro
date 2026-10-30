package com.obenkyou.pro.ui.components

import android.view.WindowManager
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Chat
import androidx.compose.material.icons.automirrored.filled.CompareArrows
import androidx.compose.material.icons.automirrored.filled.Send
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.CloudOff
import androidx.compose.material.icons.filled.Lightbulb
import androidx.compose.material.icons.filled.PriorityHigh
import androidx.compose.material.icons.filled.Translate
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.max
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import androidx.compose.ui.window.DialogWindowProvider
import androidx.core.view.WindowCompat
import com.obenkyou.pro.domain.engine.GeminiSenseiService
import com.obenkyou.pro.ui.animations.EntranceAnimation
import com.obenkyou.pro.ui.animations.entrance
import com.obenkyou.pro.ui.theme.AiPurple
import com.obenkyou.pro.ui.theme.LocalObenkyouPalette
import kotlinx.coroutines.launch

private data class QuickQuestionItem(
    val label: String,
    val prompt: String,
    val icon: ImageVector,
    val iconTint: Color
)

private val NUANCE_QUESTION = QuickQuestionItem(
    "Nuansa Penggunaan", "Dipakai di nuansa apa?", Icons.Filled.AutoAwesome, Color(0xFFAB47BC)
)
private val MNEMONIC_QUESTION = QuickQuestionItem(
    "Trik Mnemonic", "Cara gampang menghafal (Mnemonic)?", Icons.Filled.Lightbulb, Color(0xFFFFB300)
)
private val SIMILAR_QUESTION = QuickQuestionItem(
    "Beda yang Mirip", "Apa perbedaan dengan kata/kanji yang mirip?", Icons.AutoMirrored.Filled.CompareArrows, Color(0xFF00ACC1)
)
private val CONVERSATION_QUESTION = QuickQuestionItem(
    "Contoh Percakapan", "Contoh percakapan alami sehari-hari", Icons.AutoMirrored.Filled.Chat, Color(0xFF4CAF50)
)

/**
 * Pertanyaan cepat sesuai konteks yang sedang dibuka user.
 */
private fun quickQuestionsFor(contextType: String): List<QuickQuestionItem> = when (contextType) {
    "TEST_ERROR" -> listOf(
        QuickQuestionItem(
            "Kenapa Jawabanku Salah?", "Kenapa jawabanku salah?", Icons.Filled.PriorityHigh, Color(0xFFE53935)
        ),
        SIMILAR_QUESTION,
        MNEMONIC_QUESTION,
        CONVERSATION_QUESTION
    )

    "KANJI" -> listOf(
        QuickQuestionItem(
            "Kapan Baca On/Kun?", "Kapan kanji ini dibaca On dan kapan dibaca Kun?", Icons.Filled.Translate, Color(0xFF00ACC1)
        ),
        MNEMONIC_QUESTION,
        SIMILAR_QUESTION,
        QuickQuestionItem(
            "Arti & Makna", "Apa makna dan penggunaan kanji ini?", Icons.Filled.AutoAwesome, Color(0xFFAB47BC)
        )
    )

    "VOCAB" -> listOf(
        NUANCE_QUESTION,
        CONVERSATION_QUESTION,
        SIMILAR_QUESTION,
        MNEMONIC_QUESTION
    )

    "PARTICLE" -> listOf(
        QuickQuestionItem(
            "Fungsi Partikel", "Apa fungsi dan nuansa partikel ini?", Icons.Filled.AutoAwesome, Color(0xFFAB47BC)
        ),
        QuickQuestionItem(
            "Beda Partikel Mirip", "Apa bedanya dengan partikel lain yang mirip?", Icons.AutoMirrored.Filled.CompareArrows, Color(0xFF00ACC1)
        ),
        QuickQuestionItem(
            "Contoh Kalimat", "Contoh kalimat yang memakai partikel ini", Icons.AutoMirrored.Filled.Chat, Color(0xFF4CAF50)
        ),
        QuickQuestionItem(
            "Cara Menghafal", "Cara gampang menghafal fungsi partikel ini?", Icons.Filled.Lightbulb, Color(0xFFFFB300)
        )
    )

    "GRAMMAR" -> listOf(
        QuickQuestionItem(
            "Nuansa Penggunaan", "Kapan pasnya pola tata bahasa ini dipakai & ke siapa?", Icons.Filled.AutoAwesome, Color(0xFFAB47BC)
        ),
        QuickQuestionItem(
            "Beda Pola Serupa", "Apa bedanya dengan pola tata bahasa lain yang maknanya mirip?", Icons.AutoMirrored.Filled.CompareArrows, Color(0xFF00ACC1)
        ),
        QuickQuestionItem(
            "Contoh Obrolan Lain", "Berikan contoh percakapan santai vs sopan menggunakan pola ini", Icons.AutoMirrored.Filled.Chat, Color(0xFF4CAF50)
        ),
        QuickQuestionItem(
            "Trik Hafal Rumus", "Cara gampang menghafal rumus dan sambungan bentuk katanya?", Icons.Filled.Lightbulb, Color(0xFFFFB300)
        )
    )

    "COMPOUND" -> listOf(
        QuickQuestionItem(
            "Kenapa Artinya Begini?", "Kenapa artinya begini? Jelaskan makna dan penggunaan kata ini", Icons.Filled.PriorityHigh, Color(0xFFE53935)
        ),
        QuickQuestionItem(
            "Peran Tiap Kanji", "Apa makna tiap kanji yang menyusun kata ini?", Icons.Filled.Translate, Color(0xFF00ACC1)
        ),
        SIMILAR_QUESTION,
        CONVERSATION_QUESTION
    )

    else -> listOf(NUANCE_QUESTION, MNEMONIC_QUESTION, SIMILAR_QUESTION, CONVERSATION_QUESTION)
}

/**
 * Placeholder kolom pertanyaan bebas.
 */
private fun inputPlaceholderFor(contextType: String): String = when (contextType) {
    "TEST_ERROR" -> "Tanya kenapa jawabanmu salah..."
    "KANJI" -> "Tanya bacaan On/Kun atau artinya..."
    "VOCAB" -> "Tanya nuansa & contoh kalimatnya..."
    "PARTICLE" -> "Tanya fungsi & bedanya partikelnya..."
    "GRAMMAR" -> "Tanya rumus, nuansa, atau obrolan..."
    else -> "Tanya apa saja seputar materi ini..."
}

/**
 * Parsing teks dari Kyoben-sensei menjadi [AnnotatedString] yang rapi di layar HP.
 */
fun parseKyobenAnswer(text: String, primaryColor: Color): AnnotatedString {
    val cleaned = text
        .replace(Regex("(?m)^\\s*#{1,6}\\s*"), "")
        .replace("#", "")
        .replace(Regex("(?m)^\\s*([*\\-_]\\s*){3,}\$"), "")
        .replace(Regex("\\*\\*\\*(.*?)\\*\\*\\*"), "**$1**")
        .replace("***", "")
        .replace("___", "")
        .replace(Regex("(?m)^\\s*[*\\-]\\s+"), "• ")
        .trim()

    return buildAnnotatedString {
        val pattern = Regex("(\\*\\*(.*?)\\*\\*)|(\\*([^*]+)\\*)")
        var lastIndex = 0

        for (match in pattern.findAll(cleaned)) {
            val start = match.range.first
            val end = match.range.last + 1

            if (start > lastIndex) {
                append(cleaned.substring(lastIndex, start).replace("*", ""))
            }

            val boldContent = match.groups[2]?.value
            val italicContent = match.groups[4]?.value

            when {
                boldContent != null -> {
                    withStyle(SpanStyle(fontWeight = FontWeight.Bold, color = primaryColor)) {
                        append(boldContent)
                    }
                }
                italicContent != null -> {
                    withStyle(SpanStyle(fontStyle = androidx.compose.ui.text.font.FontStyle.Italic)) {
                        append(italicContent)
                    }
                }
            }

            lastIndex = end
        }

        if (lastIndex < cleaned.length) {
            append(cleaned.substring(lastIndex).replace("*", ""))
        }
    }
}

/**
 * Bottom Sheet Kyoben-sensei (AI Sensei) yang ramah ibu jari (thumb-friendly),
 * lapang, dilengkapi animasi slide-up lembut, serta input bar yang setara dan presisi.
 */
@OptIn(ExperimentalLayoutApi::class, ExperimentalMaterial3Api::class)
@Composable
fun AiSenseiModal(
    contextItem: String,
    contextType: String = "KANJI",
    contextDetail: String? = null,
    initialQuestion: String? = null,
    onDismiss: () -> Unit
) {
    val palette = LocalObenkyouPalette.current
    var promptInput by remember { mutableStateOf(initialQuestion ?: "") }
    var answerText by remember { mutableStateOf("") }
    var answerIsOffline by remember { mutableStateOf(false) }
    var isLoading by remember { mutableStateOf(false) }
    val scope = rememberCoroutineScope()

    val quickQuestions = remember(contextType) { quickQuestionsFor(contextType) }
    val inputPlaceholder = remember(contextType) { inputPlaceholderFor(contextType) }

    fun sendQuestion(query: String) {
        if (query.isBlank() || isLoading) return
        isLoading = true
        answerText = ""
        answerIsOffline = false
        scope.launch {
            val reply = GeminiSenseiService.askSensei(contextItem, query, contextType, contextDetail)
            answerText = reply.text
            answerIsOffline = reply.fromOfflineTemplate
            isLoading = false
        }
    }

    LaunchedEffect(initialQuestion) {
        if (!initialQuestion.isNullOrBlank()) {
            sendQuestion(initialQuestion)
        }
    }

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(
            usePlatformDefaultWidth = false,
            dismissOnBackPress = true,
            dismissOnClickOutside = true
        )
    ) {
        val view = LocalView.current
        SideEffect {
            val window = (view.parent as? DialogWindowProvider)?.window
            if (window != null) {
                window.setLayout(WindowManager.LayoutParams.MATCH_PARENT, WindowManager.LayoutParams.MATCH_PARENT)
                window.setFlags(
                    WindowManager.LayoutParams.FLAG_LAYOUT_NO_LIMITS,
                    WindowManager.LayoutParams.FLAG_LAYOUT_NO_LIMITS
                )
                WindowCompat.setDecorFitsSystemWindows(window, false)
                window.setSoftInputMode(WindowManager.LayoutParams.SOFT_INPUT_ADJUST_RESIZE)
            }
        }

        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(Color.Black.copy(alpha = 0.55f))
                .clickable(
                    interactionSource = remember { MutableInteractionSource() },
                    indication = null,
                    onClick = onDismiss
                ),
            contentAlignment = Alignment.BottomCenter
        ) {
            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .fillMaxHeight(0.85f)
                    .entrance(EntranceAnimation.SLIDE_IN_UP, durationMillis = 280)
                    .clickable(
                        interactionSource = remember { MutableInteractionSource() },
                        indication = null,
                        onClick = {} // Consume tap agar tidak menembus ke scrim
                    ),
                shape = RoundedCornerShape(topStart = 24.dp, topEnd = 24.dp),
                color = palette.surface,
                shadowElevation = 16.dp
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .imePadding()
                ) {
                    // Garis Kapsul Pill Handle di paling atas
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(top = 10.dp, bottom = 4.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Box(
                            modifier = Modifier
                                .width(42.dp)
                                .height(4.5.dp)
                                .clip(RoundedCornerShape(3.dp))
                                .background(palette.outline.copy(alpha = 0.5f))
                        )
                    }
            // 1. Header Bar: Sensei Badge + Title + Subtitle + Close Button
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp, vertical = 4.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.weight(1f)
                ) {
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = AiPurple,
                        modifier = Modifier.size(40.dp)
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                imageVector = Icons.Default.AutoAwesome,
                                contentDescription = null,
                                tint = Color.White,
                                modifier = Modifier.size(22.dp)
                            )
                        }
                    }

                    Spacer(modifier = Modifier.width(12.dp))

                    Column {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text(
                                text = "Tanya Kyoben-sensei",
                                fontSize = 17.sp,
                                fontWeight = FontWeight.Bold,
                                color = palette.textPrimary
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Surface(
                                shape = RoundedCornerShape(4.dp),
                                color = AiPurple
                            ) {
                                Text(
                                    text = "AI",
                                    fontSize = 10.sp,
                                    fontWeight = FontWeight.Black,
                                    color = Color.White,
                                    modifier = Modifier.padding(horizontal = 5.dp, vertical = 1.5.dp)
                                )
                            }
                        }

                        val subtitleText = when (contextType) {
                            "TEST_ERROR" -> "Pembahasan Jawaban"
                            "KANJI" -> "Karakter Kanji"
                            "VOCAB" -> "Kosakata"
                            "PARTICLE" -> "Partikel Kalimat"
                            "GRAMMAR" -> "Tata Bahasa (文法)"
                            "NUMBER" -> "Angka & Hitungan"
                            "COMPOUND" -> "Kombinasi Kanji"
                            else -> contextType
                        }
                        Text(
                            text = "Tentang: $contextItem • $subtitleText",
                            fontSize = 12.sp,
                            color = palette.textSecondary,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }

                IconButton(
                    onClick = onDismiss,
                    modifier = Modifier.size(36.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.Close,
                        contentDescription = "Tutup",
                        tint = palette.textSecondary,
                        modifier = Modifier.size(20.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            // 2. Scrollable Middle Area: Question Chips + Full Answer
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f)
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 20.dp)
            ) {
                // Section: Pertanyaan Cepat
                Text(
                    text = "Pilih Pertanyaan Cepat:",
                    fontSize = 12.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = palette.textSecondary
                )
                Spacer(modifier = Modifier.height(8.dp))

                // Baris 1: 2 Tombol Simetris
                Row(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    quickQuestions.take(2).forEach { item ->
                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = AiPurple.copy(alpha = 0.08f),
                            border = BorderStroke(1.dp, AiPurple.copy(alpha = 0.22f)),
                            modifier = Modifier
                                .weight(1f)
                                .bounce()
                                .clickable {
                                    promptInput = item.prompt
                                    sendQuestion(item.prompt)
                                }
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp),
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 9.dp)
                            ) {
                                Icon(
                                    imageVector = item.icon,
                                    contentDescription = null,
                                    tint = item.iconTint,
                                    modifier = Modifier.size(16.dp)
                                )
                                Text(
                                    text = item.label,
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.SemiBold,
                                    color = palette.textPrimary,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(8.dp))

                // Baris 2: 2 Tombol Simetris
                Row(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    quickQuestions.drop(2).take(2).forEach { item ->
                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = AiPurple.copy(alpha = 0.08f),
                            border = BorderStroke(1.dp, AiPurple.copy(alpha = 0.22f)),
                            modifier = Modifier
                                .weight(1f)
                                .bounce()
                                .clickable {
                                    promptInput = item.prompt
                                    sendQuestion(item.prompt)
                                }
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp),
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 9.dp)
                            ) {
                                Icon(
                                    imageVector = item.icon,
                                    contentDescription = null,
                                    tint = item.iconTint,
                                    modifier = Modifier.size(16.dp)
                                )
                                Text(
                                    text = item.label,
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.SemiBold,
                                    color = palette.textPrimary,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))

                // State: Loading
                if (isLoading) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 32.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            CircularProgressIndicator(
                                color = AiPurple,
                                strokeWidth = 3.dp,
                                modifier = Modifier.size(32.dp)
                            )
                            Spacer(modifier = Modifier.height(12.dp))
                            Text(
                                text = "Kyoben-sensei sedang menyusun penjelasan lengkap...",
                                fontSize = 12.5.sp,
                                fontWeight = FontWeight.Medium,
                                color = palette.textSecondary
                            )
                        }
                    }
                } else if (answerText.isNotBlank()) {
                    // State: Hasil Jawaban Sensei AI
                    Surface(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(16.dp),
                        color = if (palette.isDark) palette.surfaceVariant else Color(0xFFF9F7FD),
                        border = BorderStroke(1.dp, AiPurple.copy(alpha = 0.35f))
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(16.dp)
                        ) {
                            // Status baris atas: Mode Offline banner jika template
                            if (answerIsOffline) {
                                Surface(
                                    shape = RoundedCornerShape(8.dp),
                                    color = palette.masteryReview.copy(alpha = 0.12f),
                                    modifier = Modifier.padding(bottom = 12.dp)
                                ) {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                                    ) {
                                        Icon(
                                            imageVector = Icons.Default.CloudOff,
                                            contentDescription = null,
                                            tint = palette.masteryReview,
                                            modifier = Modifier.size(14.dp)
                                        )
                                        Spacer(modifier = Modifier.width(6.dp))
                                        Text(
                                            text = "Mode offline • Menampilkan ringkasan materi",
                                            fontSize = 11.sp,
                                            fontWeight = FontWeight.SemiBold,
                                            color = palette.masteryReview
                                        )
                                    }
                                }
                            }

                            val parsed = parseKyobenAnswer(answerText, palette.primary)
                            Text(
                                text = parsed,
                                fontSize = 14.sp,
                                fontWeight = FontWeight.Normal,
                                color = palette.textPrimary,
                                lineHeight = 23.sp
                            )
                        }
                    }
                } else {
                    // Empty state sebelum user bertanya
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 24.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            modifier = Modifier.padding(horizontal = 16.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Default.Lightbulb,
                                contentDescription = null,
                                tint = AiPurple.copy(alpha = 0.45f),
                                modifier = Modifier.size(36.dp)
                            )
                            Spacer(modifier = Modifier.height(8.dp))
                            Text(
                                text = "Pilih pertanyaan cepat di atas atau ketik pertanyaan apa saja di bawah.",
                                fontSize = 12.5.sp,
                                color = palette.textSecondary.copy(alpha = 0.75f),
                                textAlign = TextAlign.Center,
                                lineHeight = 18.sp
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))
            }

            // 3. Bottom Unified Input Bar: Equal Height & Vertically Aligned
            val navBarBottom = WindowInsets.navigationBars.asPaddingValues().calculateBottomPadding()
            val safeBottomPadding = max(navBarBottom, 28.dp) + 8.dp

            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(start = 20.dp, end = 20.dp, top = 8.dp, bottom = safeBottomPadding)
                    .height(52.dp),
                shape = RoundedCornerShape(26.dp),
                color = palette.surfaceVariant,
                border = BorderStroke(
                    1.5.dp,
                    if (promptInput.isNotBlank()) AiPurple else palette.outline.copy(alpha = 0.45f)
                )
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(horizontal = 14.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    BasicTextField(
                        value = promptInput,
                        onValueChange = { promptInput = it },
                        modifier = Modifier.weight(1f),
                        textStyle = TextStyle(
                            fontSize = 14.sp,
                            color = palette.textPrimary,
                            fontWeight = FontWeight.Medium
                        ),
                        singleLine = true,
                        cursorBrush = SolidColor(AiPurple),
                        decorationBox = { innerTextField ->
                            if (promptInput.isEmpty()) {
                                Text(
                                    text = inputPlaceholder,
                                    fontSize = 13.sp,
                                    color = palette.textSecondary.copy(alpha = 0.7f),
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                            innerTextField()
                        }
                    )

                    Spacer(modifier = Modifier.width(8.dp))

                    // Circular Send Button: Perfectly Centered with Input
                    Surface(
                        shape = CircleShape,
                        color = if (!isLoading && promptInput.isNotBlank()) AiPurple else palette.outline.copy(alpha = 0.25f),
                        contentColor = Color.White,
                        modifier = Modifier
                            .size(38.dp)
                            .clip(CircleShape)
                            .bounce()
                            .clickable(enabled = !isLoading && promptInput.isNotBlank()) {
                                sendQuestion(promptInput)
                            }
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Filled.Send,
                                contentDescription = "Kirim",
                                modifier = Modifier.size(18.dp),
                                tint = if (!isLoading && promptInput.isNotBlank()) Color.White else palette.textSecondary.copy(alpha = 0.5f)
                            )
                        }
                    }
                }
            }
                }
            }
        }
    }
}
