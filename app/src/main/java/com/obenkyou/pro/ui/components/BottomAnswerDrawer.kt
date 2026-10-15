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
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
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
    onExpandedChange: ((Boolean) -> Unit)? = null
) {
    val palette = LocalObenkyouPalette.current
    var isExpanded by remember { mutableStateOf(false) }
    val aiEnabled = AppPreferences.isAiEnabled(LocalContext.current)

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

            // Jika SALAH dan ada info jawaban benar, tampilkan komparasi visual 2 kartu
            if (!feedback.isCorrect && !feedback.correctItem.isNullOrBlank()) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    // Kartu Jawaban Salah (Pilihan Kamu)
                    Card(
                        modifier = Modifier.weight(1f),
                        shape = RoundedCornerShape(12.dp),
                        colors = CardDefaults.cardColors(containerColor = palette.danger.copy(alpha = 0.08f)),
                        border = BorderStroke(1.dp, palette.danger.copy(alpha = 0.35f))
                    ) {
                        Column(modifier = Modifier.padding(10.dp)) {
                            Text(
                                text = "Pilihan Kamu (Salah)",
                                fontSize = 10.sp,
                                fontWeight = FontWeight.Bold,
                                color = palette.danger
                            )
                            Spacer(modifier = Modifier.height(2.dp))
                            Text(
                                text = feedback.selectedItem,
                                fontSize = 32.sp,
                                fontWeight = FontWeight.Bold,
                                color = palette.danger
                            )
                            Text(
                                text = feedback.meaningId,
                                fontSize = 11.5.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = palette.textPrimary,
                                maxLines = 2,
                                overflow = TextOverflow.Ellipsis
                            )
                            if (feedback.onyomi.isNotBlank()) {
                                Text(
                                    text = "ON: ${feedback.onyomi}",
                                    fontSize = 10.sp,
                                    color = palette.textSecondary,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                        }
                    }

                    // Kartu Jawaban Benar (Kunci)
                    Card(
                        modifier = Modifier.weight(1f),
                        shape = RoundedCornerShape(12.dp),
                        colors = CardDefaults.cardColors(containerColor = palette.success.copy(alpha = 0.08f)),
                        border = BorderStroke(1.dp, palette.success.copy(alpha = 0.40f))
                    ) {
                        Column(modifier = Modifier.padding(10.dp)) {
                            Text(
                                text = "Jawaban Benar",
                                fontSize = 10.sp,
                                fontWeight = FontWeight.Bold,
                                color = palette.success
                            )
                            Spacer(modifier = Modifier.height(2.dp))
                            Text(
                                text = feedback.correctItem,
                                fontSize = 32.sp,
                                fontWeight = FontWeight.Bold,
                                color = palette.success
                            )
                            Text(
                                text = feedback.correctMeaningId ?: "",
                                fontSize = 11.5.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = palette.textPrimary,
                                maxLines = 2,
                                overflow = TextOverflow.Ellipsis
                            )
                            if (!feedback.correctOnyomi.isNullOrBlank()) {
                                Text(
                                    text = "ON: ${feedback.correctOnyomi}",
                                    fontSize = 10.sp,
                                    color = palette.textSecondary,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                        }
                    }
                }
            } else {
                // Highlight Item Benar Tunggal
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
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
            }

            // Bagian yang bisa di-expand dengan spring halus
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
                    if (!feedback.isCorrect && !feedback.correctItem.isNullOrBlank()) {
                        Text(
                            text = "Detail Kanji Benar (${feedback.correctItem}):",
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold,
                            color = palette.textPrimary
                        )
                        if (!feedback.correctMeaningEn.isNullOrBlank()) {
                            Text(
                                text = "English: ${feedback.correctMeaningEn}",
                                fontSize = 11.5.sp,
                                color = palette.textSecondary
                            )
                        }
                        if (!feedback.correctKunyomi.isNullOrBlank()) {
                            Text(
                                text = "KUN: ${feedback.correctKunyomi}",
                                fontSize = 11.5.sp,
                                color = palette.textSecondary
                            )
                        }
                        Spacer(modifier = Modifier.height(6.dp))
                    } else {
                        Text(
                            text = "English: ${feedback.meaningEn}",
                            fontSize = 12.sp,
                            color = palette.textSecondary
                        )

                        // Jika kanji tunggal, tampilkan Onyomi & Kunyomi
                        if (feedback.onyomi.isNotBlank() || feedback.kunyomi.isNotBlank()) {
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = "ON: ${feedback.onyomi}  |  KUN: ${feedback.kunyomi}",
                                fontSize = 12.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = palette.textPrimary
                            )
                        }
                    }

                    // Jika memiliki 2 kanji atau lebih, tampilkan tombol pembedah masing-masing kanji
                    if (feedback.kanjiComponents.size >= 2) {
                        Spacer(modifier = Modifier.height(10.dp))
                        MultiKanjiRow(
                            kanjiList = feedback.kanjiComponents,
                            allKanjiMap = allKanjiMap,
                            onKanjiSelected = onOpenLearn
                        )
                    }

                    Spacer(modifier = Modifier.height(12.dp))

                    // Baris tombol fitur tambahan
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        val targetLearnItem = feedback.correctItem ?: feedback.selectedItem
                        val targetAiItem = if (!feedback.correctItem.isNullOrBlank()) {
                            "${feedback.selectedItem} vs ${feedback.correctItem}"
                        } else {
                            feedback.selectedItem
                        }

                        // Tombol Buka di Menu Belajar
                        OutlinedButton(
                            onClick = { onOpenLearn(targetLearnItem) },
                            shape = RoundedCornerShape(12.dp),
                            border = BorderStroke(1.dp, palette.outline),
                            colors = ButtonDefaults.outlinedButtonColors(contentColor = palette.primary),
                            contentPadding = PaddingValues(horizontal = 8.dp, vertical = 10.dp),
                            modifier = Modifier
                                .weight(1f)
                                .heightIn(min = 44.dp)
                                .bounce()
                        ) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Filled.MenuBook,
                                contentDescription = null,
                                modifier = Modifier.size(16.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("Menu Belajar", fontSize = 12.sp, fontWeight = FontWeight.SemiBold, maxLines = 1)
                        }

                        // Tombol Tanya AI Sensei (hanya bila AI diaktifkan lewat Settings)
                        if (aiEnabled) {
                            Button(
                                onClick = { onAskAi(targetAiItem) },
                                shape = RoundedCornerShape(12.dp),
                                colors = ButtonDefaults.buttonColors(containerColor = AiPurple),
                                contentPadding = PaddingValues(horizontal = 8.dp, vertical = 10.dp),
                                modifier = Modifier
                                    .weight(1f)
                                    .heightIn(min = 44.dp)
                                    .bounce()
                            ) {
                                Icon(
                                    imageVector = Icons.Default.AutoAwesome,
                                    contentDescription = null,
                                    modifier = Modifier.size(16.dp)
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Text("Tanya AI", fontSize = 12.sp, fontWeight = FontWeight.SemiBold, maxLines = 1)
                            }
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
                    text = "Lanjut Soal Berikutnya ▶",
                    fontWeight = FontWeight.Bold,
                    fontSize = 14.sp,
                    color = palette.onPrimary
                )
            }
        }
    }
}
