package com.obenkyou.pro.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.obenkyou.pro.domain.engine.SentenceChunk

/**
 * Komponen blok Lego 3D taktil dengan pewarnaan peran sintaktis (Kumi-tate).
 * Memiliki aksen stud Lego di bagian atas, bevel highlight, dan alas tebal 3D.
 */
@Composable
fun LegoTile(
    chunk: SentenceChunk,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    useKanji: Boolean = false,
    isEnabled: Boolean = true
) {
    val baseColor = chunk.role.color
    val darkEdgeColor = chunk.role.darkBorderColor
    val shape = RoundedCornerShape(12.dp)

    Box(
        modifier = modifier
            .bounceClick(scaleDown = 0.92f, enabled = isEnabled, onClick = onClick)
            .shadow(
                elevation = 6.dp,
                shape = shape,
                ambientColor = darkEdgeColor.copy(alpha = 0.45f),
                spotColor = darkEdgeColor.copy(alpha = 0.6f)
            )
            .clip(shape)
            .background(darkEdgeColor) // Bagian bawah tebal 4dp untuk ilusi kedalaman 3D
            .padding(bottom = 4.dp)   // Offset base plate 3D
            .clip(RoundedCornerShape(topStart = 12.dp, topEnd = 12.dp, bottomStart = 8.dp, bottomEnd = 8.dp))
            .background(
                brush = Brush.verticalGradient(
                    colors = listOf(
                        baseColor.copy(alpha = 1f),
                        baseColor
                    )
                )
            )
    ) {
        // Baris mini-studs khas Lego di bagian paling atas
        Row(
            modifier = Modifier
                .align(Alignment.TopCenter)
                .offset(y = (-3).dp),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(width = 12.dp, height = 4.dp)
                    .clip(RoundedCornerShape(topStart = 3.dp, topEnd = 3.dp))
                    .background(baseColor.copy(alpha = 0.85f))
                    .border(0.5.dp, Color.White.copy(alpha = 0.25f), RoundedCornerShape(topStart = 3.dp, topEnd = 3.dp))
            )
            Box(
                modifier = Modifier
                    .size(width = 12.dp, height = 4.dp)
                    .clip(RoundedCornerShape(topStart = 3.dp, topEnd = 3.dp))
                    .background(baseColor.copy(alpha = 0.85f))
                    .border(0.5.dp, Color.White.copy(alpha = 0.25f), RoundedCornerShape(topStart = 3.dp, topEnd = 3.dp))
            )
        }

        // Highlight kilau halus di tepi atas
        Box(
            modifier = Modifier
                .matchParentSize()
                .border(
                    width = 1.dp,
                    brush = Brush.verticalGradient(
                        colors = listOf(
                            Color.White.copy(alpha = 0.35f),
                            Color.Transparent
                        )
                    ),
                    shape = RoundedCornerShape(topStart = 12.dp, topEnd = 12.dp, bottomStart = 8.dp, bottomEnd = 8.dp)
                )
        )

        // Konten teks chunk (Hiragana bersih / Kanji)
        val displayText = if (useKanji && chunk.textKanji.isNotBlank()) chunk.textKanji else chunk.textKana
        Text(
            text = displayText,
            color = Color.White,
            fontWeight = FontWeight.Bold,
            fontSize = 15.sp,
            modifier = Modifier
                .padding(horizontal = 14.dp, vertical = 10.dp)
                .align(Alignment.Center)
        )
    }
}

/**
 * Slot kosong tempat jatuhnya potongan Lego pada zona perakitan kalimat.
 */
@Composable
fun LegoPlaceholderSlot(
    modifier: Modifier = Modifier
) {
    val shape = RoundedCornerShape(12.dp)
    Box(
        modifier = modifier
            .height(44.dp)
            .width(56.dp)
            .border(
                width = 1.5.dp,
                color = Color.Gray.copy(alpha = 0.35f),
                shape = shape
            )
            .background(Color.Gray.copy(alpha = 0.08f), shape = shape),
        contentAlignment = Alignment.Center
    ) {
        Box(
            modifier = Modifier
                .size(width = 16.dp, height = 3.dp)
                .background(Color.Gray.copy(alpha = 0.3f), CircleShape)
        )
    }
}
