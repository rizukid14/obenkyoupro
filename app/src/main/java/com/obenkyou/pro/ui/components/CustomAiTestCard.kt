package com.obenkyou.pro.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.AutoStories
import androidx.compose.material.icons.filled.EditNote
import androidx.compose.material.icons.filled.ExpandLess
import androidx.compose.material.icons.filled.ExpandMore
import androidx.compose.material.icons.filled.Forum
import androidx.compose.material.icons.filled.LibraryBooks
import androidx.compose.material.icons.filled.MenuBook
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Psychology
import androidx.compose.material.icons.filled.Tune
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.obenkyou.pro.ObenkyouApp
import com.obenkyou.pro.data.AppPreferences
import com.obenkyou.pro.ui.theme.LocalObenkyouPalette

enum class AiQuestionType(
    val code: String,
    val title: String,
    val description: String,
    val icon: ImageVector
) {
    KANJI("KANJI", "Kanji", "Arti & Bacaan On/Kun", Icons.Default.Psychology),
    VOCAB("VOCAB", "Kosakata", "Arti Kata & Nuansa", Icons.Default.MenuBook),
    SENTENCE("SENTENCE", "Kalimat", "Pemahaman Pola Kalimat", Icons.Default.Forum),
    FILL_IN_BLANK("FILL_IN_BLANK", "Isian Rumpang", "Partikel & Konjugasi", Icons.Default.EditNote),
    GRAMMAR("GRAMMAR", "Tata Bahasa", "Pola Pola JLPT", Icons.Default.LibraryBooks),
    STORY("STORY", "Soal Cerita", "Dokkai & Pemahaman Bacaan", Icons.Default.AutoStories)
}

@Composable
fun CustomAiTestCard(
    modifier: Modifier = Modifier,
    onStartAiTest: (jlptLevel: String, questionType: String, topic: String, count: Int) -> Unit
) {
    val context = LocalContext.current
    val palette = LocalObenkyouPalette.current
    val soundManager = remember { ObenkyouApp.instance.soundEffectManager }

    val aiPurple = Color(0xFF8E24AA)
    val aiPurpleDark = Color(0xFF6A1B9A)
    val aiPurpleLight = Color(0xFFBA68C8)

    var isExpanded by remember { mutableStateOf(false) }
    var selectedLevel by remember {
        mutableStateOf(AppPreferences.getAiLabLastLevel(context))
    }
    var selectedType by remember {
        val savedCode = AppPreferences.getAiLabLastType(context)
        mutableStateOf(AiQuestionType.values().firstOrNull { it.code == savedCode } ?: AiQuestionType.KANJI)
    }
    var storyTopic by remember {
        mutableStateOf(AppPreferences.getAiLabLastTopic(context))
    }
    var questionCount by remember {
        mutableFloatStateOf(AppPreferences.getAiLabLastCount(context).toFloat())
    }

    val launchTest = {
        soundManager.playCardTap()
        AppPreferences.setAiLabLastLevel(context, selectedLevel)
        AppPreferences.setAiLabLastType(context, selectedType.code)
        AppPreferences.setAiLabLastCount(context, questionCount.toInt())
        AppPreferences.setAiLabLastTopic(context, storyTopic)
        onStartAiTest(selectedLevel, selectedType.code, storyTopic, questionCount.toInt())
    }

    val jlptLevels = listOf("N5", "N4", "N3", "N2", "N1")

    Card(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 6.dp),
        shape = RoundedCornerShape(22.dp),
        colors = CardDefaults.cardColors(containerColor = palette.surface),
        border = BorderStroke(1.5.dp, aiPurple.copy(alpha = 0.35f)),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .background(
                    Brush.verticalGradient(
                        colors = listOf(
                            aiPurple.copy(alpha = 0.08f),
                            Color.Transparent
                        )
                    )
                )
                .padding(16.dp)
        ) {
            // Header Bar
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable {
                        soundManager.playCardTap()
                        isExpanded = !isExpanded
                    },
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(46.dp)
                            .clip(RoundedCornerShape(14.dp))
                            .background(
                                Brush.linearGradient(
                                    colors = listOf(aiPurple, aiPurpleDark)
                                )
                            ),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Default.AutoAwesome,
                            contentDescription = "AI Lab",
                            tint = Color.White,
                            modifier = Modifier.size(24.dp)
                        )
                    }

                    Column {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Text(
                                text = "Kyoben AI Lab",
                                fontSize = 16.sp,
                                fontWeight = FontWeight.Bold,
                                color = palette.textPrimary
                            )
                            Box(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(6.dp))
                                    .background(aiPurple.copy(alpha = 0.15f))
                                    .padding(horizontal = 6.dp, vertical = 2.dp)
                            ) {
                                Text(
                                    text = "AI Generator",
                                    fontSize = 10.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = aiPurpleLight
                                )
                            }
                        }
                        Spacer(modifier = Modifier.height(2.dp))
                        Text(
                            text = "Latihan kuis pintar adaptif tanpa batas",
                            fontSize = 12.sp,
                            color = palette.textSecondary
                        )
                    }
                }

                Box(
                    modifier = Modifier
                        .size(34.dp)
                        .clip(CircleShape)
                        .background(palette.surfaceVariant),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = if (isExpanded) Icons.Default.ExpandLess else Icons.Default.ExpandMore,
                        contentDescription = if (isExpanded) "Tutup" else "Buka Generator",
                        tint = palette.textSecondary,
                        modifier = Modifier.size(20.dp)
                    )
                }
            }

            // Quick Generator Action bila belum di-expand
            if (!isExpanded) {
                Spacer(modifier = Modifier.height(12.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Level $selectedLevel • ${selectedType.title} • ${questionCount.toInt()} Soal",
                        fontSize = 12.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = aiPurple
                    )

                    Button(
                        onClick = launchTest,
                        colors = ButtonDefaults.buttonColors(
                            containerColor = aiPurple,
                            contentColor = Color.White
                        ),
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.height(36.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.PlayArrow,
                            contentDescription = null,
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(
                            text = "Mulai Cepat",
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }

            // Expanded Generator Filters
            AnimatedVisibility(
                visible = isExpanded,
                enter = expandVertically() + fadeIn(),
                exit = shrinkVertically() + fadeOut()
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 16.dp),
                    verticalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    // Filter 1: Tingkat JLPT
                    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Default.Tune,
                                contentDescription = null,
                                tint = aiPurple,
                                modifier = Modifier.size(15.dp)
                            )
                            Text(
                                text = "Tingkat Kesulitan JLPT",
                                fontSize = 13.sp,
                                fontWeight = FontWeight.Bold,
                                color = palette.textPrimary
                            )
                        }

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            jlptLevels.forEach { level ->
                                val isSelected = (selectedLevel == level)
                                FilterChip(
                                    selected = isSelected,
                                    onClick = {
                                        soundManager.playCardTap()
                                        selectedLevel = level
                                        AppPreferences.setAiLabLastLevel(context, level)
                                    },
                                    label = {
                                        Text(
                                            text = level,
                                            fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal,
                                            fontSize = 12.sp
                                        )
                                    },
                                    colors = FilterChipDefaults.filterChipColors(
                                        selectedContainerColor = aiPurple,
                                        selectedLabelColor = Color.White,
                                        containerColor = palette.surfaceVariant,
                                        labelColor = palette.textPrimary
                                    ),
                                    border = FilterChipDefaults.filterChipBorder(
                                        enabled = true,
                                        selected = isSelected,
                                        borderColor = if (isSelected) aiPurple else palette.outline
                                    ),
                                    modifier = Modifier.weight(1f)
                                )
                            }
                        }
                    }

                    // Filter 2: Tipe Soal
                    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Text(
                            text = "Tipe Latihan Soal",
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Bold,
                            color = palette.textPrimary
                        )

                        LazyRow(
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            items(AiQuestionType.values()) { type ->
                                val isSelected = (selectedType == type)
                                Card(
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(14.dp))
                                        .clickable {
                                            soundManager.playCardTap()
                                            selectedType = type
                                            AppPreferences.setAiLabLastType(context, type.code)
                                        },
                                    colors = CardDefaults.cardColors(
                                        containerColor = if (isSelected) aiPurple.copy(alpha = 0.14f) else palette.surfaceVariant
                                    ),
                                    border = BorderStroke(
                                        1.dp,
                                        if (isSelected) aiPurple else palette.outline
                                    ),
                                    shape = RoundedCornerShape(14.dp)
                                ) {
                                    Row(
                                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                                    ) {
                                        Icon(
                                            imageVector = type.icon,
                                            contentDescription = null,
                                            tint = if (isSelected) aiPurple else palette.textSecondary,
                                            modifier = Modifier.size(18.dp)
                                        )
                                        Column {
                                            Text(
                                                text = type.title,
                                                fontSize = 12.sp,
                                                fontWeight = FontWeight.Bold,
                                                color = if (isSelected) aiPurple else palette.textPrimary
                                            )
                                            Text(
                                                text = type.description,
                                                fontSize = 10.sp,
                                                color = palette.textSecondary
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }

                    // Input Kondisional: Tema Cerita jika memilih Tipe STORY
                    AnimatedVisibility(
                        visible = selectedType == AiQuestionType.STORY,
                        enter = expandVertically() + fadeIn(),
                        exit = shrinkVertically() + fadeOut()
                    ) {
                        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                            Text(
                                text = "Tema Cerita Latihan",
                                fontSize = 13.sp,
                                fontWeight = FontWeight.Bold,
                                color = palette.textPrimary
                            )
                            OutlinedTextField(
                                value = storyTopic,
                                onValueChange = {
                                    storyTopic = it
                                    AppPreferences.setAiLabLastTopic(context, it)
                                },
                                placeholder = {
                                    Text(
                                        text = "Misal: Kehidupan di Tokyo, memesan ramen, festival musim panas",
                                        fontSize = 12.sp,
                                        color = palette.textSecondary
                                    )
                                },
                                modifier = Modifier.fillMaxWidth(),
                                shape = RoundedCornerShape(12.dp),
                                colors = OutlinedTextFieldDefaults.colors(
                                    focusedBorderColor = aiPurple,
                                    unfocusedBorderColor = palette.outline,
                                    focusedContainerColor = palette.surfaceVariant,
                                    unfocusedContainerColor = palette.surfaceVariant
                                ),
                                singleLine = true
                            )
                        }
                    }

                    // Filter 3: Jumlah Soal (5 - 15)
                    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "Jumlah Soal",
                                fontSize = 13.sp,
                                fontWeight = FontWeight.Bold,
                                color = palette.textPrimary
                            )
                            Text(
                                text = "${questionCount.toInt()} Soal",
                                fontSize = 13.sp,
                                fontWeight = FontWeight.ExtraBold,
                                color = aiPurple
                            )
                        }

                        Slider(
                            value = questionCount,
                            onValueChange = {
                                questionCount = it
                                AppPreferences.setAiLabLastCount(context, it.toInt())
                            },
                            valueRange = 5f..15f,
                            steps = 9, // 5, 6, 7, 8, 9, 10, 11, 12, 13, 14, 15
                            colors = SliderDefaults.colors(
                                thumbColor = aiPurple,
                                activeTrackColor = aiPurple,
                                inactiveTrackColor = palette.outline.copy(alpha = 0.4f)
                            ),
                            modifier = Modifier.fillMaxWidth()
                        )
                    }

                    // Tombol Generate Utama
                    Button(
                        onClick = launchTest,
                        colors = ButtonDefaults.buttonColors(
                            containerColor = aiPurple,
                            contentColor = Color.White
                        ),
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(48.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.AutoAwesome,
                            contentDescription = null,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = "Mulai Latihan AI ($selectedLevel • ${questionCount.toInt()} Soal)",
                            fontSize = 14.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }
        }
    }
}
