package com.obenkyou.pro.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.obenkyou.pro.domain.engine.SentenceChunk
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
    isCompleted: Boolean = false
) {
    val palette = LocalObenkyouPalette.current
    val containerShape = RoundedCornerShape(16.dp)

    Box(
        modifier = modifier
            .fillMaxWidth()
            .clip(containerShape)
            .background(palette.surface.copy(alpha = 0.85f))
            .border(
                width = 1.5.dp,
                color = if (isCompleted) Color(0xFF2E7D32) else palette.outline.copy(alpha = 0.6f),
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
                Text(
                    text = "Susunan Kalimat (${assembledChunks.size}/$totalExpectedChunks)",
                    fontSize = 12.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = palette.textSecondary
                )

                AnimatedVisibility(
                    visible = assembledChunks.isNotEmpty() && !isCompleted,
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
                // Tampilkan chunk yang sudah dipasang
                assembledChunks.forEach { chunk ->
                    LegoTile(
                        chunk = chunk,
                        useKanji = useKanji,
                        isEnabled = !isCompleted,
                        onClick = { onRemoveChunk(chunk) }
                    )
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
