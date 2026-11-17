package com.obenkyou.pro.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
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
 * Memiliki alas tebal 3D, bevel highlight permukaan, dan respon sentuh mekanis.
 */
@Composable
fun LegoTile(
    chunk: SentenceChunk,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    useKanji: Boolean = true,
    isEnabled: Boolean = true,
    onLongClick: (() -> Unit)? = null
) {
    val baseColor = chunk.role.color
    val darkEdgeColor = chunk.role.darkBorderColor
    val shape = RoundedCornerShape(12.dp)

    Box(
        modifier = modifier
            .bounceClick(
                scaleDown = 0.90f,
                enabled = isEnabled,
                longClickEnabled = onLongClick != null,
                onLongClick = onLongClick,
                onClick = onClick
            )
            .shadow(
                elevation = 6.dp,
                shape = shape,
                ambientColor = darkEdgeColor.copy(alpha = 0.35f),
                spotColor = darkEdgeColor.copy(alpha = 0.5f)
            )
            .clip(shape)
            .background(darkEdgeColor) // Bagian bawah tebal 4dp untuk kedalaman fisik 3D
            .padding(bottom = 4.dp)   // Offset bevel 3D mechanical button
            .clip(RoundedCornerShape(topStart = 12.dp, topEnd = 12.dp, bottomStart = 8.dp, bottomEnd = 8.dp))
            .background(
                brush = Brush.verticalGradient(
                    colors = listOf(
                        baseColor.copy(alpha = 0.95f),
                        baseColor
                    )
                )
            )
    ) {
        // Highlight kilau halus di tepi atas permukaan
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

        // Konten teks chunk (Aksara Kanji natural / Kana)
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
            .background(Color.Gray.copy(alpha = 0.08f), shape = shape)
    )
}
