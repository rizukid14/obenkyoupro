package com.obenkyou.pro.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.MenuBook
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material.icons.filled.KeyboardArrowUp
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.OutlinedButton
import androidx.compose.foundation.BorderStroke
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.mutableIntStateOf
import kotlinx.coroutines.delay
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
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.obenkyou.pro.data.entity.KanjiEntity
import com.obenkyou.pro.data.AppPreferences
import com.obenkyou.pro.ui.components.bounce
import com.obenkyou.pro.ui.theme.AiPurple
import com.obenkyou.pro.ui.theme.LocalObenkyouPalette

import androidx.compose.ui.text.style.TextOverflow

data class AnswerFeedbackData(
    val isCorrect: Boolean,
    val selectedItem: String,       // Kanji atau Kosakata yang baru dipilih
    val readingKana: String = "",
    val readingRomaji: String = "",
    val meaningId: String = "",
    val meaningEn: String = "",
    val kanjiComponents: List<String> = emptyList(),
    val onyomi: String = "",
    val kunyomi: String = "",
    // Detail jawaban yang benar saat user salah
    val correctItem: String? = null,
    val correctMeaningId: String? = null,
    val correctMeaningEn: String? = null,
    val correctReadingKana: String? = null,
    val correctReadingRomaji: String? = null,
    val correctOnyomi: String? = null,
    val correctKunyomi: String? = null
)

@Composable
fun BottomAnswerDrawer(
    feedback: AnswerFeedbackData,
    allKanjiMap: Map<String, KanjiEntity>,
    onOpenLearn: (String) -> Unit,
    onNextQuestion: () -> Unit,
    onAskAi: (String) -> Unit,
    modifier: Modifier = Modifier,
    onOpenKanji: ((String) -> Unit)? = null,
    onExpandedChange: ((Boolean) -> Unit)? = null,
    externalCancelAutoNext: Boolean = false
) {
    val palette = LocalObenkyouPalette.current
    var isExpanded by remember { mutableStateOf(false) }
    var fullTextDetail by remember { mutableStateOf<FullTextDetailData?>(null) }
    val aiEnabled = AppPreferences.isAiEnabled(LocalContext.current)
    var isAutoNextCancelled by remember(feedback) { mutableStateOf(false) }
    var autoNextSeconds by remember(feedback) { mutableIntStateOf(if (feedback.isCorrect) 5 else 0) }

    fun cancelAutoNext() {
        if (!isAutoNextCancelled) {
            isAutoNextCancelled = true
            autoNextSeconds = 0
        }
    }

    if (externalCancelAutoNext && !isAutoNextCancelled) {
        cancelAutoNext()
    }

    LaunchedEffect(feedback, isAutoNextCancelled) {
        if (!feedback.isCorrect || isAutoNextCancelled) {
            autoNextSeconds = 0
            return@LaunchedEffect
        }
        for (remaining in 5 downTo 1) {
            if (isAutoNextCancelled) break
            autoNextSeconds = remaining
            delay(1000)
        }
        if (!isAutoNextCancelled && feedback.isCorrect) {
            autoNextSeconds = 0
            onNextQuestion()
        }
    }

    Surface(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 12.dp, vertical = 8.dp),
        shape = RoundedCornerShape(20.dp),
        shadowElevation = 8.dp,
        color = palette.surface,
        border = BorderStroke(1.dp, palette.outline)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp)
        ) {
            // Header bar feedback (Benar / Salah) + tombol expand
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable {
                        cancelAutoNext()
                        isExpanded = !isExpanded
                        onExpandedChange?.invoke(isExpanded)
                    },
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = if (feedback.isCorrect) Icons.Default.CheckCircle else Icons.Default.Close,
                        contentDescription = null,
                        tint = if (feedback.isCorrect) palette.success else palette.danger,
                        modifier = Modifier.size(24.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = if (feedback.isCorrect) "BENAR! 正解" else "SALAH! 不正解",
                        fontWeight = FontWeight.Bold,
                        fontSize = 15.sp,
                        color = if (feedback.isCorrect) palette.success else palette.danger
                    )
                }

                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        text = if (isExpanded) "Kecilkan" else "Perluas Detail",
                        fontSize = 12.sp,
                        color = palette.textSecondary
                    )
                    Icon(
                        imageVector = if (isExpanded) Icons.Default.KeyboardArrowDown else Icons.Default.KeyboardArrowUp,
                        contentDescription = null,
                        tint = palette.textSecondary,
                        modifier = Modifier.size(20.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            // Jika SALAH dan ada info jawaban benar, tampilkan komparasi visual 2 kartu simetris.
            // Kedua kartu memiliki tinggi identik (IntrinsicSize.Min) dan teks terpotong rapi dengan ellipsis.
            if (!feedback.isCorrect && !feedback.correctItem.isNullOrBlank()) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(IntrinsicSize.Min),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    // Kartu Jawaban Salah (Pilihan Kamu) -> ketuk untuk membuka materinya, tahan untuk detail lengkap
                    Column(
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxHeight()
                            .clip(RoundedCornerShape(12.dp))
                            .background(palette.danger.copy(alpha = 0.08f))
                            .border(BorderStroke(1.dp, palette.danger.copy(alpha = 0.35f)), RoundedCornerShape(12.dp))
                            .bounceClick(
                                onLongClick = {
                                    fullTextDetail = FullTextDetailData(
                                        title = feedback.selectedItem,
                                        subtitle = feedback.readingKana.ifBlank { "" },
                                        meaningId = feedback.meaningId,
                                        meaningEn = feedback.meaningEn,
                                        onyomi = feedback.onyomi,
                                        kunyomi = feedback.kunyomi
                                    )
                                }
                            ) { onOpenLearn(feedback.selectedItem) }
                            .padding(10.dp)
                    ) {
                        Text(
                            text = "Pilihan Kamu (Salah)",
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Bold,
                            color = palette.danger
                        )
                        Spacer(modifier = Modifier.height(2.dp))
                        Text(
                            text = feedback.selectedItem,
                            fontSize = 28.sp,
                            fontWeight = FontWeight.Bold,
                            color = palette.danger,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Text(
                            text = feedback.meaningId,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = palette.textPrimary,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        if (feedback.onyomi.isNotBlank() || feedback.kunyomi.isNotBlank()) {
                            Text(
                                text = "ON: ${feedback.onyomi.ifBlank { "-" }} | KUN: ${feedback.kunyomi.ifBlank { "-" }}",
                                fontSize = 10.sp,
                                color = palette.textSecondary,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                        Spacer(modifier = Modifier.weight(1f))
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = "Ketuk belajar • Tahan teks",
                            fontSize = 10.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = palette.danger
                        )
                    }

                    // Kartu Jawaban Benar (Kunci) -> ketuk untuk membuka materinya, tahan untuk detail lengkap
                    Column(
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxHeight()
                            .clip(RoundedCornerShape(12.dp))
                            .background(palette.success.copy(alpha = 0.08f))
                            .border(BorderStroke(1.dp, palette.success.copy(alpha = 0.40f)), RoundedCornerShape(12.dp))
                            .bounceClick(
                                onLongClick = {
                                    fullTextDetail = FullTextDetailData(
                                        title = feedback.correctItem ?: "",
                                        subtitle = feedback.correctReadingKana ?: "",
                                        meaningId = feedback.correctMeaningId ?: "",
                                        meaningEn = feedback.correctMeaningEn ?: "",
                                        onyomi = feedback.correctOnyomi ?: "",
                                        kunyomi = feedback.correctKunyomi ?: ""
                                    )
                                }
                            ) { feedback.correctItem?.let { onOpenLearn(it) } }
                            .padding(10.dp)
                    ) {
                        Text(
                            text = "Jawaban Benar",
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Bold,
                            color = palette.success
                        )
                        Spacer(modifier = Modifier.height(2.dp))
                        Text(
                            text = feedback.correctItem,
                            fontSize = 28.sp,
                            fontWeight = FontWeight.Bold,
                            color = palette.success,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Text(
                            text = feedback.correctMeaningId ?: "",
                            fontSize = 12.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = palette.textPrimary,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        if (!feedback.correctOnyomi.isNullOrBlank() || !feedback.correctKunyomi.isNullOrBlank()) {
                            Text(
                                text = "ON: ${feedback.correctOnyomi?.ifBlank { "-" } ?: "-"} | KUN: ${feedback.correctKunyomi?.ifBlank { "-" } ?: "-"}",
                                fontSize = 10.sp,
                                color = palette.textSecondary,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                        Spacer(modifier = Modifier.weight(1f))
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = "Ketuk belajar • Tahan teks",
                            fontSize = 10.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = palette.success
                        )
                    }
                }
            } else {
                // Highlight Item Benar Tunggal -> ketuk untuk membuka materinya, tahan untuk detail lengkap
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(12.dp))
                        .bounceClick(
                            onLongClick = {
                                fullTextDetail = FullTextDetailData(
                                    title = feedback.selectedItem,
                                    subtitle = feedback.readingKana.ifBlank { "" },
                                    meaningId = feedback.meaningId,
                                    meaningEn = feedback.meaningEn,
                                    onyomi = feedback.onyomi,
                                    kunyomi = feedback.kunyomi
                                )
                            }
                        ) { onOpenLearn(feedback.selectedItem) }
                        .padding(4.dp)
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(
                            text = feedback.selectedItem,
                            fontSize = 32.sp,
                            fontWeight = FontWeight.Bold,
                            color = palette.onyomiColor
                        )
                        Spacer(modifier = Modifier.width(12.dp))
                        Column {
                            if (feedback.readingKana.isNotBlank() || feedback.readingRomaji.isNotBlank()) {
                                Text(
                                    text = "${feedback.readingKana} (${feedback.readingRomaji})",
                                    fontSize = 13.sp,
                                    fontWeight = FontWeight.SemiBold,
                                    color = palette.kunyomiColor
                                )
                            }
                            Text(
                                text = feedback.meaningId,
                                fontSize = 14.sp,
                                fontWeight = FontWeight.Medium,
                                color = palette.textPrimary
                            )
                        }
                    }
                    if (feedback.onyomi.isNotBlank() || feedback.kunyomi.isNotBlank()) {
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = "ON: ${feedback.onyomi.ifBlank { "-" }}  |  KUN: ${feedback.kunyomi.ifBlank { "-" }}",
                            fontSize = 11.5.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = palette.textSecondary
                        )
                    }
                    Spacer(modifier = Modifier.height(4.dp))
                    Text("Ketuk untuk belajar →", fontSize = 10.sp, fontWeight = FontWeight.SemiBold, color = palette.primary)
                }
            }

            // Bagian yang bisa di-expand: hanya menampilkan detail mendalam yang tidak ada di atas
            AnimatedVisibility(
                visible = isExpanded,
                enter = expandVertically(
                    animationSpec = spring(
                        dampingRatio = Spring.DampingRatioLowBouncy,
                        stiffness = Spring.StiffnessMediumLow
                    )
                ) + fadeIn(animationSpec = tween(220)),
                exit = shrinkVertically(
                    animationSpec = spring(
                        dampingRatio = Spring.DampingRatioNoBouncy,
                        stiffness = Spring.StiffnessMediumLow
                    )
                ) + fadeOut(animationSpec = tween(180))
            ) {
                Column(modifier = Modifier.padding(top = 10.dp)) {
                    val targetChar = feedback.correctItem ?: feedback.selectedItem
                    val kanjiEntity = allKanjiMap[targetChar]

                    if (kanjiEntity != null) {
                        Text(
                            text = "Karakteristik Karakter ($targetChar):",
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold,
                            color = palette.textPrimary
                        )
                        Spacer(modifier = Modifier.height(6.dp))
                        Row(
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Box(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(6.dp))
                                    .background(palette.surfaceVariant)
                                    .padding(horizontal = 7.dp, vertical = 3.dp)
                            ) {
                                Text(
                                    text = if (kanjiEntity.jlptLevel > 0) "JLPT N${kanjiEntity.jlptLevel}" else "Non-JLPT",
                                    fontSize = 10.5.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = palette.primary
                                )
                            }
                            Box(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(6.dp))
                                    .background(palette.surfaceVariant)
                                    .padding(horizontal = 7.dp, vertical = 3.dp)
                            ) {
                                Text(
                                    text = "Grade ${kanjiEntity.grade}",
                                    fontSize = 10.5.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = palette.textSecondary
                                )
                            }
                            Box(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(6.dp))
                                    .background(palette.surfaceVariant)
                                    .padding(horizontal = 7.dp, vertical = 3.dp)
                            ) {
                                Text(
                                    text = "${kanjiEntity.strokeCount} Goresan",
                                    fontSize = 10.5.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = palette.textSecondary
                                )
                            }
                            if (kanjiEntity.rank > 0) {
                                Box(
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(6.dp))
                                        .background(palette.surfaceVariant)
                                        .padding(horizontal = 7.dp, vertical = 3.dp)
                                ) {
                                    Text(
                                        text = "Rank #${kanjiEntity.rank}",
                                        fontSize = 10.5.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = palette.textSecondary
                                    )
                                }
                            }
                        }

                        if (kanjiEntity.meaningEn.isNotBlank()) {
                            Spacer(modifier = Modifier.height(6.dp))
                            Text(
                                text = "Nuansa Bahasa Inggris: ${kanjiEntity.meaningEn}",
                                fontSize = 11.5.sp,
                                color = palette.textSecondary
                            )
                        }
                        if (kanjiEntity.skipCode.isNotBlank()) {
                            Spacer(modifier = Modifier.height(3.dp))
                            Text(
                                text = "Pola SKIP: ${kanjiEntity.skipCode}",
                                fontSize = 11.sp,
                                color = palette.textSecondary
                            )
                        }
                    } else if (feedback.meaningEn.isNotBlank()) {
                        Text(
                            text = "Nuansa Bahasa Inggris: ${feedback.meaningEn}",
                            fontSize = 12.sp,
                            color = palette.textSecondary
                        )
                    }

                    // Jika memiliki 2 kanji atau lebih, tampilkan tombol pembedah masing-masing kanji
                    if (feedback.kanjiComponents.size >= 2) {
                        Spacer(modifier = Modifier.height(10.dp))
                        MultiKanjiRow(
                            kanjiList = feedback.kanjiComponents,
                            allKanjiMap = allKanjiMap,
                            onKanjiSelected = { cancelAutoNext(); (onOpenKanji ?: onOpenLearn).invoke(it) }
                        )
                    }

                    Spacer(modifier = Modifier.height(12.dp))

                    val targetAiItem = if (!feedback.correctItem.isNullOrBlank()) {
                        "${feedback.selectedItem} vs ${feedback.correctItem}"
                    } else {
                        feedback.selectedItem
                    }

                    // Tombol Tanya AI Sensei (full width) — hanya bila AI diaktifkan lewat Settings
                    if (aiEnabled) {
                        Button(
                            onClick = { cancelAutoNext(); onAskAi(targetAiItem) },
                            shape = RoundedCornerShape(12.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = AiPurple),
                            contentPadding = PaddingValues(horizontal = 12.dp, vertical = 12.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .heightIn(min = 48.dp)
                                .bounce()
                        ) {
                            Icon(
                                imageVector = Icons.Default.AutoAwesome,
                                contentDescription = null,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text("Tanya Kyoben Sensei (AI)", fontSize = 13.sp, fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            // Tombol Lanjut Soal Berikutnya (Menjaga state tes berlangsung)
            Button(
                onClick = onNextQuestion,
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = 48.dp)
                    .bounce(),
                shape = RoundedCornerShape(12.dp),
                contentPadding = PaddingValues(vertical = 12.dp),
                colors = ButtonDefaults.buttonColors(containerColor = palette.primary)
            ) {
                Text(
                    text = if (feedback.isCorrect && autoNextSeconds > 0) {
                        "Lanjut Soal Berikutnya ($autoNextSeconds s) ▶"
                    } else {
                        "Lanjut Soal Berikutnya ▶"
                    },
                    fontWeight = FontWeight.Bold,
                    fontSize = 14.sp,
                    color = palette.onPrimary
                )
            }
        }
    }

    FullTextDetailDialog(
        data = fullTextDetail,
        onDismiss = { fullTextDetail = null }
    )
}
