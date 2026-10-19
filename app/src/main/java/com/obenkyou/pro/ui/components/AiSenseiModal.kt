package com.obenkyou.pro.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Chat
import androidx.compose.material.icons.automirrored.filled.CompareArrows
import androidx.compose.material.icons.automirrored.filled.Send
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.CloudOff
import androidx.compose.material.icons.filled.Lightbulb
import androidx.compose.material.icons.filled.PriorityHigh
import androidx.compose.material.icons.filled.Translate
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.material3.LocalTextStyle
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.CompositionLocalProvider
import com.obenkyou.pro.domain.engine.GeminiSenseiService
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
 *
 * Setiap prompt sengaja dipilih agar tetap memicu cabang yang tepat pada template jawaban
 * offline di [GeminiSenseiService] (nuansa, mnemonic, mirip, contoh, bacaan, salah), sehingga
 * kualitas jawaban tetap terjaga walau AI sedang offline.
 */
private fun quickQuestionsFor(contextType: String): List<QuickQuestionItem> = when (contextType) {
    // Konteks pembahasan jawaban salah: pertanyaan yang paling sering muncul adalah alasannya.
    "TEST_ERROR" -> listOf(
        QuickQuestionItem(
            "Kenapa Jawabanku Salah?", "Kenapa jawabanku salah?", Icons.Filled.PriorityHigh, Color(0xFFE53935)
        ),
        SIMILAR_QUESTION,
        MNEMONIC_QUESTION,
        CONVERSATION_QUESTION
    )

    // Konteks kanji: kanji tunggal jarang dipakai berdiri sendiri, jadi pertanyaan nuansa
    // percakapan kurang relevan. Yang paling sering ditanya adalah bacaan On vs Kun.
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

    // Konteks kosakata: kata memang dipakai di kalimat, jadi nuansa & contoh percakapan relevan.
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

    // Konteks kombinasi kanji: yang dicari user adalah alasan di balik arti kata gabungannya.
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
 *
 * Kolomnya single line dan sempit (dibagi dengan tombol kirim), jadi placeholder harus pendek
 * namun memberi tahu hal apa yang bisa ditanyakan — bukan sekadar mengulang fungsi kolom.
 */
private fun inputPlaceholderFor(contextType: String): String = when (contextType) {
    "TEST_ERROR" -> "Tanya kenapa jawabanmu salah..."
    "KANJI" -> "Tanya bacaan On/Kun atau artinya..."
    "VOCAB" -> "Tanya nuansa & contoh kalimatnya..."
    "PARTICLE" -> "Tanya fungsi & bedanya partikelnya..."
    "GRAMMAR" -> "Tanya rumus, nuansa, atau obrolan..."
    else -> "Tanya apa saja soal ini..."
}

/**
 * Parsing teks dari Kyoben-sensei menjadi [AnnotatedString] yang rapi di layar HP.
 * Menghilangkan semua tanda Markdown mentah (###, ***, ---) dan mengonversi **teks tebal**
 * serta *teks miring* menjadi styling visual asli tanpa menyisakan karakter asterik atau pagar.
 */
fun parseKyobenAnswer(text: String, primaryColor: Color): AnnotatedString {
    // 1. Bersihkan tanda markdown mentah
    val cleaned = text
        .replace(Regex("(?m)^\\s*#{1,6}\\s*"), "")
        .replace("#", "") // Pastikan tidak ada tanda pagar tersisa
        .replace(Regex("(?m)^\\s*([*\\-_]\\s*){3,}\$"), "")
        .replace(Regex("\\*\\*\\*(.*?)\\*\\*\\*"), "**$1**")
        .replace("***", "")
        .replace("___", "")
        .replace(Regex("(?m)^\\s*[*\\-]\\s+"), "• ")
        .trim()

    // 2. Parse token **bold** dan *italic* ke AnnotatedString
    return buildAnnotatedString {
        val pattern = Regex("(\\*\\*(.*?)\\*\\*)|(\\*([^*]+)\\*)")
        var lastIndex = 0

        for (match in pattern.findAll(cleaned)) {
            val start = match.range.first
            val end = match.range.last + 1

            if (start > lastIndex) {
                // Teks biasa di antara token: bersihkan asterik liar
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

@OptIn(ExperimentalLayoutApi::class)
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

    CompositionLocalProvider(
        LocalTextStyle provides MaterialTheme.typography.bodyMedium
    ) {
        AlertDialog(
            onDismissRequest = onDismiss,
            containerColor = palette.surface,
            confirmButton = {
                TextButton(
                    onClick = onDismiss,
                    modifier = Modifier.heightIn(min = 44.dp)
                ) {
                    Text("Tutup", style = MaterialTheme.typography.labelLarge, color = palette.primary)
                }
            },
        title = {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(
                    modifier = Modifier
                        .size(38.dp)
                        .clip(RoundedCornerShape(10.dp))
                        .background(AiPurple),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Default.AutoAwesome,
                        contentDescription = null,
                        tint = Color.White,
                        modifier = Modifier.size(22.dp)
                    )
                }
                Spacer(modifier = Modifier.width(10.dp))
                Column {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(
                            text = "Tanya Kyoben-sensei",
                            style = MaterialTheme.typography.titleMedium,
                            color = palette.textPrimary
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = "AI",
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = FontWeight.Black,
                            color = Color.White,
                            modifier = Modifier
                                .clip(RoundedCornerShape(4.dp))
                                .background(AiPurple)
                                .padding(horizontal = 4.dp, vertical = 1.dp)
                        )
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
                        style = MaterialTheme.typography.bodySmall,
                        color = palette.textSecondary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
        },
        text = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState())
            ) {
                Text(
                    text = "Pilih Pertanyaan Cepat:",
                    fontSize = 12.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = palette.textSecondary
                )
                Spacer(modifier = Modifier.height(10.dp))
                Column(
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    // Baris 1: 2 Tombol Simetris Seimbang
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        quickQuestions.take(2).forEach { item ->
                            Box(
                                modifier = Modifier
                                    .weight(1f)
                                    .clip(RoundedCornerShape(12.dp))
                                    .background(AiPurple.copy(alpha = 0.09f))
                                    .border(1.dp, AiPurple.copy(alpha = 0.25f), RoundedCornerShape(12.dp))
                                    .bounce()
                                    .clickable {
                                        promptInput = item.prompt
                                        sendQuestion(item.prompt)
                                    }
                                    .padding(horizontal = 10.dp, vertical = 10.dp)
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    Icon(
                                        imageVector = item.icon,
                                        contentDescription = null,
                                        tint = item.iconTint,
                                        modifier = Modifier.size(16.dp)
                                    )
                                    Text(
                                        text = item.label,
                                        style = MaterialTheme.typography.labelMedium,
                                        color = palette.textPrimary,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                            }
                        }
                    }
                    // Baris 2: 2 Tombol Simetris Seimbang
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        quickQuestions.drop(2).take(2).forEach { item ->
                            Box(
                                modifier = Modifier
                                    .weight(1f)
                                    .clip(RoundedCornerShape(12.dp))
                                    .background(AiPurple.copy(alpha = 0.09f))
                                    .border(1.dp, AiPurple.copy(alpha = 0.25f), RoundedCornerShape(12.dp))
                                    .bounce()
                                    .clickable {
                                        promptInput = item.prompt
                                        sendQuestion(item.prompt)
                                    }
                                    .padding(horizontal = 10.dp, vertical = 10.dp)
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    Icon(
                                        imageVector = item.icon,
                                        contentDescription = null,
                                        tint = item.iconTint,
                                        modifier = Modifier.size(16.dp)
                                    )
                                    Text(
                                        text = item.label,
                                        style = MaterialTheme.typography.labelMedium,
                                        color = palette.textPrimary,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(14.dp))

                // Input pertanyaan kustom
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    OutlinedTextField(
                        value = promptInput,
                        onValueChange = { promptInput = it },
                        placeholder = { Text(inputPlaceholder, fontSize = 12.sp, color = palette.textSecondary) },
                        modifier = Modifier.weight(1f),
                        shape = RoundedCornerShape(10.dp),
                        singleLine = true,
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedTextColor = palette.textPrimary,
                            unfocusedTextColor = palette.textPrimary,
                            focusedBorderColor = AiPurple,
                            unfocusedBorderColor = palette.outline
                        )
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    IconButton(
                        onClick = { sendQuestion(promptInput) },
                        enabled = !isLoading && promptInput.isNotBlank()
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.Send,
                            contentDescription = "Kirim",
                            tint = if (!isLoading && promptInput.isNotBlank()) AiPurple else palette.textSecondary
                        )
                    }
                }

                Spacer(modifier = Modifier.height(14.dp))

                if (isLoading) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(24.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            CircularProgressIndicator(color = AiPurple, strokeWidth = 3.dp, modifier = Modifier.size(28.dp))
                            Spacer(modifier = Modifier.height(8.dp))
                            Text("Kyoben-sensei sedang berpikir...", fontSize = 11.sp, color = palette.textSecondary)
                        }
                    }
                } else if (answerText.isNotBlank()) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(12.dp))
                            .background(AiPurple.copy(alpha = 0.08f))
                            .border(1.dp, AiPurple.copy(alpha = 0.30f), RoundedCornerShape(12.dp))
                            .padding(14.dp)
                    ) {
                        Column {
                            // Tandai jawaban template offline supaya user tidak mengira ini jawaban AI.
                            if (answerIsOffline) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Icon(
                                        imageVector = Icons.Default.CloudOff,
                                        contentDescription = null,
                                        tint = palette.masteryReview,
                                        modifier = Modifier.size(13.dp)
                                    )
                                    Spacer(modifier = Modifier.width(4.dp))
                                    Text(
                                        text = "Mode offline • jawaban template, bukan AI",
                                        fontSize = 10.sp,
                                        fontWeight = FontWeight.SemiBold,
                                        color = palette.masteryReview
                                    )
                                }
                                Spacer(modifier = Modifier.height(8.dp))
                            }

                            val parsed = parseKyobenAnswer(answerText, palette.textPrimary)
                            Text(
                                text = parsed,
                                style = MaterialTheme.typography.bodyMedium,
                                color = palette.textPrimary,
                                lineHeight = 22.sp
                            )
                        }
                    }
                }
            }
        }
    )
    }
}
