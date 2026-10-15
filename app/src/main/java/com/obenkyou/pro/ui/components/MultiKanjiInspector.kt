package com.obenkyou.pro.ui.components

import androidx.compose.foundation.background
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
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.border
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.obenkyou.pro.data.entity.KanjiEntity
import com.obenkyou.pro.ui.components.bounce
import com.obenkyou.pro.ui.theme.LocalObenkyouPalette

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun MultiKanjiRow(
    kanjiList: List<String>,
    allKanjiMap: Map<String, KanjiEntity>,
    onKanjiSelected: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val palette = LocalObenkyouPalette.current
    var selectedKanjiForDetail by remember { mutableStateOf<KanjiEntity?>(null) }

    Column(modifier = modifier.fillMaxWidth()) {
        Text(
            text = "Sentuh Kanji untuk Bedah On/Kun:",
            fontSize = 12.sp,
            fontWeight = FontWeight.SemiBold,
            color = palette.textSecondary
        )
        Spacer(modifier = Modifier.height(6.dp))
        FlowRow(
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            kanjiList.forEach { char ->
                val kanjiData = allKanjiMap[char]
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(8.dp))
                        .background(palette.primary.copy(alpha = 0.12f))
                        .border(BorderStroke(1.dp, palette.outline.copy(alpha = 0.5f)), RoundedCornerShape(8.dp))
                        .bounce()
                        .clickable {
                            if (kanjiData != null) {
                                selectedKanjiForDetail = kanjiData
                            } else {
                                onKanjiSelected(char)
                            }
                        }
                        .padding(horizontal = 14.dp, vertical = 6.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(
                            text = char,
                            fontSize = 20.sp,
                            fontWeight = FontWeight.Bold,
                            color = palette.onyomiColor
                        )
                        if (kanjiData != null) {
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = kanjiData.onyomi,
                                fontSize = 11.sp,
                                color = palette.textSecondary
                            )
                        }
                    }
                }
            }
        }
    }

    selectedKanjiForDetail?.let { kanji ->
        AlertDialog(
            onDismissRequest = { selectedKanjiForDetail = null },
            containerColor = palette.surface,
            confirmButton = {
                Button(
                    onClick = {
                        val targetChar = kanji.kanji
                        selectedKanjiForDetail = null
                        onKanjiSelected(targetChar)
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = palette.primary)
                ) {
                    Text("Buka di Kamus Belajar", color = palette.onPrimary)
                }
            },
            dismissButton = {
                TextButton(onClick = { selectedKanjiForDetail = null }) {
                    Text("Tutup", color = palette.textSecondary)
                }
            },
            title = {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        text = kanji.kanji,
                        fontSize = 32.sp,
                        fontWeight = FontWeight.Bold,
                        color = palette.primary
                    )
                    Spacer(modifier = Modifier.width(12.dp))
                    Column {
                        Text(
                            text = kanji.meaningId,
                            fontSize = 16.sp,
                            fontWeight = FontWeight.Bold,
                            color = palette.textPrimary
                        )
                        Text(
                            text = kanji.meaningEn,
                            fontSize = 12.sp,
                            color = palette.textSecondary
                        )
                    }
                }
            },
            text = {
                Column {
                    Row(modifier = Modifier.fillMaxWidth()) {
                        Text(
                            text = "Onyomi (ON): ",
                            fontWeight = FontWeight.Bold,
                            fontSize = 13.sp,
                            color = palette.onyomiColor
                        )
                        Text(
                            text = kanji.onyomi,
                            fontSize = 13.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = palette.textPrimary
                        )
                    }
                    Spacer(modifier = Modifier.height(4.dp))
                    Row(modifier = Modifier.fillMaxWidth()) {
                        Text(
                            text = "Kunyomi (KUN): ",
                            fontWeight = FontWeight.Bold,
                            fontSize = 13.sp,
                            color = palette.kunyomiColor
                        )
                        Text(
                            text = kanji.kunyomi,
                            fontSize = 13.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = palette.textPrimary
                        )
                    }
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = "JLPT N${kanji.jlptLevel} • Grade ${kanji.grade} • ${kanji.strokeCount} Goresan",
                        fontSize = 12.sp,
                        color = palette.textSecondary
                    )
                }
            }
        )
    }
}
