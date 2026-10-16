package com.obenkyou.pro.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Icon
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.unit.dp
import com.obenkyou.pro.ui.theme.LocalObenkyouPalette

/**
 * Satu nilai transparansi untuk seluruh tombol panah mengapung.
 *
 * Latar lingkaran DAN ikon panahnya memakai alpha yang sama supaya keduanya terlihat seragam.
 * Sebelumnya hanya lingkarannya yang diredupkan sementara ikonnya hampir solid (alpha 0.8),
 * sehingga tombolnya terlihat setengah transparan dan tidak konsisten.
 */
private const val NAV_ARROW_ALPHA = 0.62f

/**
 * Tombol panah navigasi (sebelumnya / berikutnya) yang mengapung di lapisan depan layar Detail.
 * Dipakai bersama oleh Detail Kanji dan Detail Kosakata agar tampilannya identik.
 */
@Composable
fun FloatingNavArrow(
    icon: ImageVector,
    contentDescription: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val palette = LocalObenkyouPalette.current

    Box(
        modifier = modifier
            .size(42.dp)
            .clip(CircleShape)
            .background(palette.surface.copy(alpha = NAV_ARROW_ALPHA))
            .border(
                border = BorderStroke(1.dp, palette.outline.copy(alpha = NAV_ARROW_ALPHA * 0.7f)),
                shape = CircleShape
            )
            .clickable { onClick() },
        contentAlignment = Alignment.Center
    ) {
        Icon(
            imageVector = icon,
            contentDescription = contentDescription,
            tint = palette.textPrimary.copy(alpha = NAV_ARROW_ALPHA),
            modifier = Modifier.size(24.dp)
        )
    }
}
