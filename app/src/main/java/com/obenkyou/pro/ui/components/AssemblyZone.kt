package com.obenkyou.pro.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Cancel
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.key
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.obenkyou.pro.domain.engine.SentenceChunk
import com.obenkyou.pro.ui.animations.EntranceAnimation
import com.obenkyou.pro.ui.animations.entrance
import com.obenkyou.pro.ui.theme.LocalObenkyouPalette

/**
 * Zona perakitan kalimat di bagian atas (Assembly Zone).
 * Menampilkan potongan Lego yang sudah dipasang secara berurutan dan slot kosong penampung.
 */
@OptIn(ExperimentalLayoutApi::class)
@Composable
fun AssemblyZone(
    assembledChunks: List<SentenceChunk>,
    totalExpectedChunks: Int,
    onRemoveChunk: (SentenceChunk) -> Unit,
    onClearAll: () -> Unit,
    modifier: Modifier = Modifier,
    useKanji: Boolean = false,
    isCompleted: Boolean = false,
    isError: Boolean = false,
    animationKey: Int = 0,
    staggerDelay: Boolean = false,
    onChunkLongClick: ((SentenceChunk) -> Unit)? = null
) {
    val palette = LocalObenkyouPalette.current
    val containerShape = RoundedCornerShape(16.dp)

    val borderColor = when {
        isCompleted -> Color(0xFF2E7D32)
        isError -> Color(0xFFD32F2F)
        else -> palette.outline.copy(alpha = 0.6f)
    }
    val backgroundColor = when {
        isCompleted -> Color(0xFF2E7D32).copy(alpha = 0.05f)
        isError -> Color(0xFFD32F2F).copy(alpha = 0.05f)
        else -> palette.surface.copy(alpha = 0.85f)
    }

    Box(
        modifier = modifier
            .fillMaxWidth()
            .clip(containerShape)
            .background(backgroundColor)
            .border(
                width = if (isCompleted || isError) 2.dp else 1.5.dp,
                color = borderColor,
                shape = containerShape
            )
            .padding(14.dp)
    ) {
        Column(modifier = Modifier.fillMaxWidth()) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    if (isCompleted) {
                        Icon(
                            imageVector = Icons.Default.CheckCircle,
                            contentDescription = null,
                            tint = Color(0xFF2E7D32),
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                    } else if (isError) {
                        Icon(
                            imageVector = Icons.Default.Cancel,
                            contentDescription = null,
                            tint = Color(0xFFD32F2F),
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                    }
                    Text(
                        text = when {
                            isCompleted -> "Susunan Kalimat Terverifikasi"
                            isError -> "Susunan Belum Tepat"
                            else -> "Susunan Kalimat (${assembledChunks.size}/$totalExpectedChunks)"
                        },
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold,
                        color = when {
                            isCompleted -> Color(0xFF2E7D32)
                            isError -> Color(0xFFD32F2F)
                            else -> palette.textSecondary
                        }
                    )
                }

                AnimatedVisibility(
                    visible = assembledChunks.isNotEmpty() && !isCompleted && !isError,
                    enter = fadeIn(),
                    exit = fadeOut()
                ) {
                    IconButton(
                        onClick = onClearAll,
                        modifier = Modifier.size(24.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.Delete,
                            contentDescription = "Hapus semua susunan",
                            tint = palette.textSecondary.copy(alpha = 0.7f),
                            modifier = Modifier.size(16.dp)
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                // Tampilkan chunk yang sudah dipasang dengan animasi melayang naik
                assembledChunks.forEachIndexed { index, chunk ->
                    key("${chunk.id}_$animationKey") {
                        LegoTile(
                            chunk = chunk,
                            useKanji = useKanji,
                            isEnabled = !isCompleted && !isError,
                            onClick = { onRemoveChunk(chunk) },
                            onLongClick = onChunkLongClick?.let { callback -> { callback(chunk) } },
                            modifier = Modifier.entrance(
                                animation = EntranceAnimation.BOUNCE_IN_UP,
                                durationMillis = 350,
                                delayMillis = if (staggerDelay) index * 70 else 0
                            )
                        )
                    }
                }

                // Tampilkan sisa slot kosong
                val remainingSlots = (totalExpectedChunks - assembledChunks.size).coerceAtLeast(0)
                repeat(remainingSlots) {
                    LegoPlaceholderSlot()
                }
            }
        }
    }
}
