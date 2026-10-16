package com.obenkyou.pro.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Info
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.obenkyou.pro.ui.theme.LocalObenkyouPalette

data class FullTextDetailData(
    val title: String,
    val subtitle: String = "",
    val meaningId: String = "",
    val meaningEn: String = "",
    val onyomi: String = "",
    val kunyomi: String = ""
)

/**
 * Dialog pop-up untuk melihat teks/bacaan lengkap saat pengguna melakukan hold (long press)
 * pada opsi jawaban atau kartu informasi yang terpotong (ellipsis).
 */
@Composable
fun FullTextDetailDialog(
    data: FullTextDetailData?,
    onDismiss: () -> Unit
) {
    if (data == null) return
    val palette = LocalObenkyouPalette.current

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Surface(
            modifier = Modifier
                .fillMaxWidth(0.92f)
                .clip(RoundedCornerShape(24.dp))
                .border(1.5.dp, palette.outline, RoundedCornerShape(24.dp)),
            color = palette.surface,
            shape = RoundedCornerShape(24.dp),
            shadowElevation = 16.dp
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(20.dp)
                    .verticalScroll(rememberScrollState())
            ) {
                // Header Bar
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Box(
                            modifier = Modifier
                                .size(32.dp)
                                .clip(RoundedCornerShape(8.dp))
                                .background(palette.primary.copy(alpha = 0.15f)),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Default.Info,
                                contentDescription = null,
                                tint = palette.primary,
                                modifier = Modifier.size(18.dp)
                            )
                        }
                        Spacer(modifier = Modifier.width(10.dp))
                        Text(
                            text = "Detail Teks Lengkap",
                            style = MaterialTheme.typography.titleMedium,
                            color = palette.textPrimary
                        )
                    }
                    IconButton(
                        onClick = onDismiss,
                        modifier = Modifier.size(28.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.Close,
                            contentDescription = "Tutup",
                            tint = palette.textSecondary
                        )
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))

                // Hero Kanji / Word Box
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(containerColor = palette.surfaceVariant.copy(alpha = 0.5f)),
                    shape = RoundedCornerShape(16.dp)
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(16.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text(
                            text = data.title,
                            style = if (data.title.length > 4) MaterialTheme.typography.headlineMedium else MaterialTheme.typography.displayLarge,
                            color = palette.textPrimary
                        )
                        if (data.subtitle.isNotBlank()) {
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = data.subtitle,
                                style = MaterialTheme.typography.bodyMedium,
                                color = palette.textSecondary
                            )
                        }
                    }
                }

                // Onyomi & Kunyomi Section (for Kanji)
                if (data.onyomi.isNotBlank() || data.kunyomi.isNotBlank()) {
                    Spacer(modifier = Modifier.height(14.dp))
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(14.dp))
                            .background(palette.surfaceVariant.copy(alpha = 0.35f))
                            .padding(12.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        if (data.onyomi.isNotBlank()) {
                            Row(modifier = Modifier.fillMaxWidth()) {
                                Text(
                                    text = "ON: ",
                                    style = MaterialTheme.typography.titleSmall,
                                    color = palette.onyomiColor
                                )
                                Text(
                                    text = data.onyomi,
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = palette.textPrimary
                                )
                            }
                        }
                        if (data.kunyomi.isNotBlank()) {
                            Row(modifier = Modifier.fillMaxWidth()) {
                                Text(
                                    text = "KUN: ",
                                    style = MaterialTheme.typography.titleSmall,
                                    color = palette.kunyomiColor
                                )
                                Text(
                                    text = data.kunyomi,
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = palette.textPrimary
                                )
                            }
                        }
                    }
                }

                // Meaning ID (Bahasa Indonesia)
                if (data.meaningId.isNotBlank()) {
                    Spacer(modifier = Modifier.height(14.dp))
                    Text(
                        text = "Arti (Bahasa Indonesia):",
                        style = MaterialTheme.typography.labelMedium,
                        color = palette.primary
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = data.meaningId,
                        style = MaterialTheme.typography.bodyMedium,
                        color = palette.textPrimary
                    )
                }

                // Meaning EN (English)
                if (data.meaningEn.isNotBlank() && data.meaningEn != data.meaningId) {
                    Spacer(modifier = Modifier.height(12.dp))
                    Text(
                        text = "Meaning (English):",
                        style = MaterialTheme.typography.labelMedium,
                        color = palette.textSecondary
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = data.meaningEn,
                        style = MaterialTheme.typography.bodyMedium,
                        color = palette.textSecondary
                    )
                }

                Spacer(modifier = Modifier.height(20.dp))

                // Close Button
                Button(
                    onClick = onDismiss,
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(12.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = palette.primary,
                        contentColor = Color.White
                    )
                ) {
                    Text(
                        text = "Tutup",
                        style = MaterialTheme.typography.labelLarge
                    )
                }
            }
        }
    }
}
