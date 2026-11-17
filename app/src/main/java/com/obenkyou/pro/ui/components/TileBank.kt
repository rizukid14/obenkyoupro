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
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Info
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
 * Bank penampung potongan Lego yang belum dipilih (Tile Bank) di bagian bawah.
 */
@OptIn(ExperimentalLayoutApi::class)
@Composable
fun TileBank(
    availableChunks: List<SentenceChunk>,
    onSelectChunk: (SentenceChunk) -> Unit,
    modifier: Modifier = Modifier,
    useKanji: Boolean = true,
    isEnabled: Boolean = true,
    animationKey: Int = 0,
    staggerDelay: Boolean = false,
    onOpenColorGuide: (() -> Unit)? = null,
    onChunkLongClick: ((SentenceChunk) -> Unit)? = null
) {
    val palette = LocalObenkyouPalette.current
    val containerShape = RoundedCornerShape(16.dp)

    Box(
        modifier = modifier
            .fillMaxWidth()
            .clip(containerShape)
            .background(palette.surface.copy(alpha = 0.5f))
            .border(
                width = 1.dp,
                color = palette.outline.copy(alpha = 0.4f),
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
                    text = "Pilihan Potongan (Ketuk untuk Menyusun)",
                    fontSize = 12.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = palette.textSecondary
                )

                if (onOpenColorGuide != null) {
                    IconButton(
                        onClick = onOpenColorGuide,
                        modifier = Modifier.size(28.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.Info,
                            contentDescription = "Panduan Warna",
                            tint = palette.textSecondary.copy(alpha = 0.8f),
                            modifier = Modifier.size(18.dp)
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            if (availableChunks.isEmpty()) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 12.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = "Semua potongan telah terpasang di atas",
                        fontSize = 13.sp,
                        color = palette.textSecondary.copy(alpha = 0.7f)
                    )
                }
            } else {
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    availableChunks.forEachIndexed { index, chunk ->
                        key("${chunk.id}_$animationKey") {
                            LegoTile(
                                chunk = chunk,
                                useKanji = useKanji,
                                isEnabled = isEnabled,
                                onClick = { onSelectChunk(chunk) },
                                onLongClick = onChunkLongClick?.let { callback -> { callback(chunk) } },
                                modifier = Modifier.entrance(
                                    animation = EntranceAnimation.BOUNCE_IN_DOWN,
                                    durationMillis = 350,
                                    delayMillis = if (staggerDelay) index * 60 else 0
                                )
                            )
                        }
                    }
                }
            }
        }
    }
}
