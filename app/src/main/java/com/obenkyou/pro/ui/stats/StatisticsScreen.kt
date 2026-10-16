package com.obenkyou.pro.ui.stats

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Adjust
import androidx.compose.material.icons.filled.BarChart
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.LocalFireDepartment
import androidx.compose.material.icons.filled.School
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.obenkyou.pro.data.AppDatabase
import com.obenkyou.pro.data.AppPreferences
import com.obenkyou.pro.domain.engine.MasteryColorMapper
import com.obenkyou.pro.ui.animations.EntranceAnimation
import com.obenkyou.pro.ui.animations.entrance
import com.obenkyou.pro.ui.components.MasteryBar
import com.obenkyou.pro.ui.components.MasteryCountsRow
import com.obenkyou.pro.ui.theme.LocalObenkyouPalette

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun StatisticsScreen(
    database: AppDatabase,
    onBack: () -> Unit
) {
    val context = LocalContext.current
    val palette = LocalObenkyouPalette.current

    val allStats by database.userStatDao().getAllStats().collectAsState(initial = emptyList())
    val kanjiCount by database.kanjiDao().getKanjiCountFlow().collectAsState(initial = 0)
    val vocabCount by database.vocabDao().getVocabCountFlow().collectAsState(initial = 0)
    val hiraCount by database.kanaDao().getKanaCountFlow("HIRAGANA").collectAsState(initial = 0)
    val kataCount by database.kanaDao().getKanaCountFlow("KATAKANA").collectAsState(initial = 0)
    val numberCount by database.numberDao().getNumbersCountFlow().collectAsState(initial = 0)
    val particleCount by database.particleDao().getParticlesCountFlow().collectAsState(initial = 0)
    val grammarCount by database.grammarDao().getGrammarCountFlow().collectAsState(initial = 0)

    val totalDatabaseItems = kanjiCount + vocabCount + hiraCount + kataCount + numberCount + particleCount + grammarCount

    val totalCorrect = allStats.sumOf { it.correctCount }
    val totalWrong = allStats.sumOf { it.wrongCount }
    val totalAnswers = totalCorrect + totalWrong
    val overallAccuracy = if (totalAnswers > 0) (totalCorrect * 100) / totalAnswers else 0

    val overallDistribution = MasteryColorMapper.calculateDistribution(
        weights = allStats.map { it.statisticalWeight },
        totalItems = if (totalDatabaseItems > 0) totalDatabaseItems else allStats.size.coerceAtLeast(1)
    )

    val todayAnswered = AppPreferences.getTodayAnswered(context)
    val dailyGoal = AppPreferences.getEffectiveDailyGoal(context)
    val streak = AppPreferences.getStreakDays(context)
    val xp = AppPreferences.getXp(context)

    val isTargetReached = todayAnswered >= dailyGoal
    val isOverTarget = todayAnswered > dailyGoal

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Column {
                        Text(
                            text = "Statistik Belajar",
                            fontWeight = FontWeight.Bold,
                            fontSize = 18.sp,
                            color = palette.textPrimary
                        )
                        Text(
                            text = "Ikhtisar Penguasaan Materi",
                            fontSize = 12.sp,
                            color = palette.textSecondary
                        )
                    }
                },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = "Back",
                            tint = palette.textPrimary
                        )
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = palette.background)
            )
        },
        containerColor = palette.background
    ) { paddingValues ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // 1. Hero Overview Stats Card
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .entrance(EntranceAnimation.BOUNCE_IN_UP, durationMillis = 450, delayMillis = 0),
                shape = RoundedCornerShape(20.dp),
                colors = CardDefaults.cardColors(containerColor = palette.surface),
                border = BorderStroke(1.dp, palette.outline)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Box(
                                modifier = Modifier
                                    .size(38.dp)
                                    .clip(CircleShape)
                                    .background(palette.primary.copy(alpha = 0.15f)),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = Icons.Default.BarChart,
                                    contentDescription = null,
                                    tint = palette.primary,
                                    modifier = Modifier.size(20.dp)
                                )
                            }
                            Spacer(modifier = Modifier.width(10.dp))
                            Column {
                                Text(
                                    text = "Ringkasan Performa",
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 16.sp,
                                    color = palette.textPrimary
                                )
                                Text(
                                    text = "Akumulasi seluruh sesi latihan",
                                    fontSize = 11.sp,
                                    color = palette.textSecondary
                                )
                            }
                        }

                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(10.dp))
                                .background(palette.surfaceVariant)
                                .padding(horizontal = 10.dp, vertical = 5.dp)
                        ) {
                            Text(
                                text = "$xp XP",
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Bold,
                                color = palette.primary
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(16.dp))

                    // 3 Kolom Key Metrics
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        // Metric 1: Akurasi Total
                        Column(
                            modifier = Modifier
                                .weight(1f)
                                .clip(RoundedCornerShape(12.dp))
                                .background(palette.surfaceVariant)
                                .padding(12.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Text(
                                text = "$overallAccuracy%",
                                fontSize = 20.sp,
                                fontWeight = FontWeight.Bold,
                                color = if (overallAccuracy >= 70) palette.masteryMastered else palette.masteryHard
                            )
                            Spacer(modifier = Modifier.height(2.dp))
                            Text(
                                text = "Akurasi Total",
                                fontSize = 11.sp,
                                color = palette.textSecondary
                            )
                        }

                        Spacer(modifier = Modifier.width(8.dp))

                        // Metric 2: Soal Terjawab
                        Column(
                            modifier = Modifier
                                .weight(1f)
                                .clip(RoundedCornerShape(12.dp))
                                .background(palette.surfaceVariant)
                                .padding(12.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Text(
                                text = "$totalAnswers",
                                fontSize = 20.sp,
                                fontWeight = FontWeight.Bold,
                                color = palette.primary
                            )
                            Spacer(modifier = Modifier.height(2.dp))
                            Text(
                                text = "Soal Diuji",
                                fontSize = 11.sp,
                                color = palette.textSecondary
                            )
                        }

                        Spacer(modifier = Modifier.width(8.dp))

                        // Metric 3: Streak Belajar
                        Column(
                            modifier = Modifier
                                .weight(1f)
                                .clip(RoundedCornerShape(12.dp))
                                .background(palette.surfaceVariant)
                                .padding(12.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(
                                    imageVector = Icons.Default.LocalFireDepartment,
                                    contentDescription = null,
                                    tint = Color(0xFFFF5722),
                                    modifier = Modifier.size(16.dp)
                                )
                                Spacer(modifier = Modifier.width(2.dp))
                                Text(
                                    text = "$streak",
                                    fontSize = 20.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = palette.accent
                                )
                            }
                            Spacer(modifier = Modifier.height(2.dp))
                            Text(
                                text = "Hari Streak",
                                fontSize = 11.sp,
                                color = palette.textSecondary
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(14.dp))

                    // Target Harian Hari Ini Status
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(12.dp))
                            .background(
                                if (isTargetReached) palette.masteryMastered.copy(alpha = 0.12f)
                                else palette.surfaceVariant
                            )
                            .then(
                                if (isTargetReached) Modifier.border(BorderStroke(1.dp, palette.masteryMastered.copy(alpha = 0.35f)), RoundedCornerShape(12.dp))
                                else Modifier
                            )
                            .padding(12.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = Icons.Default.Adjust,
                            contentDescription = null,
                            tint = if (isTargetReached) palette.masteryMastered else palette.primary,
                            modifier = Modifier.size(20.dp)
                        )
                        Spacer(modifier = Modifier.width(10.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text(
                                    text = if (isOverTarget) "Target Hari Ini: Tercapai (+${todayAnswered - dailyGoal})"
                                           else if (isTargetReached) "Target Hari Ini: Tercapai!"
                                           else "Target Hari Ini: Dalam Progres",
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = if (isTargetReached) palette.masteryMastered else palette.textPrimary
                                )
                                Text(
                                    text = "$todayAnswered / $dailyGoal",
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = palette.primary
                                )
                            }
                            Spacer(modifier = Modifier.height(6.dp))
                            val progressFloat = (todayAnswered.toFloat() / dailyGoal.toFloat()).coerceIn(0f, 1f)
                            LinearProgressIndicator(
                                progress = { progressFloat },
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(6.dp)
                                    .clip(RoundedCornerShape(3.dp)),
                                color = if (isTargetReached) palette.masteryMastered else palette.primary,
                                trackColor = palette.outline.copy(alpha = 0.5f)
                            )
                        }
                    }
                }
            }

            // 2. CharacterMasteryPanel (Distribusi 5 Tingkat Penguasaan)
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .entrance(EntranceAnimation.BOUNCE_IN_UP, durationMillis = 450, delayMillis = 100),
                shape = RoundedCornerShape(20.dp),
                colors = CardDefaults.cardColors(containerColor = palette.surface),
                border = BorderStroke(1.dp, palette.outline)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(
                            modifier = Modifier.weight(1f),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(38.dp)
                                    .clip(CircleShape)
                                    .background(palette.masteryMastered.copy(alpha = 0.15f)),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = Icons.Default.CheckCircle,
                                    contentDescription = null,
                                    tint = palette.masteryMastered,
                                    modifier = Modifier.size(20.dp)
                                )
                            }
                            Spacer(modifier = Modifier.width(10.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = "Distribusi Penguasaan",
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 16.sp,
                                    color = palette.textPrimary,
                                    maxLines = 1
                                )
                                Text(
                                    text = "Berdasarkan bobot statistik adaptif (0-100)",
                                    fontSize = 11.sp,
                                    color = palette.textSecondary,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                        }

                        Spacer(modifier = Modifier.width(8.dp))

                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(10.dp))
                                .background(palette.masteryMastered.copy(alpha = 0.12f))
                                .border(
                                    BorderStroke(1.dp, palette.masteryMastered.copy(alpha = 0.35f)),
                                    RoundedCornerShape(10.dp)
                                )
                                .padding(horizontal = 10.dp, vertical = 6.dp)
                        ) {
                            Text(
                                text = "Penguasaan ${overallDistribution.progressPercentage}%",
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Bold,
                                color = palette.masteryMastered,
                                maxLines = 1,
                                softWrap = false
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(16.dp))

                    // Multi-segment Bar
                    MasteryBar(counts = overallDistribution, height = 20)

                    Spacer(modifier = Modifier.height(14.dp))

                    // Rincian 5 Tingkat
                    MasteryCountsRow(counts = overallDistribution, compact = false)
                }
            }

            // 3. Status Database Items
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .entrance(EntranceAnimation.BOUNCE_IN_UP, durationMillis = 450, delayMillis = 200),
                shape = RoundedCornerShape(20.dp),
                colors = CardDefaults.cardColors(containerColor = palette.surface),
                border = BorderStroke(1.dp, palette.outline)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Box(
                            modifier = Modifier
                                .size(38.dp)
                                .clip(CircleShape)
                                .background(palette.accent.copy(alpha = 0.15f)),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Default.School,
                                contentDescription = null,
                                tint = palette.accent,
                                modifier = Modifier.size(20.dp)
                            )
                        }
                        Spacer(modifier = Modifier.width(10.dp))
                        Column {
                            Text(
                                text = "Kapasitas Materi Dojo",
                                fontWeight = FontWeight.Bold,
                                fontSize = 16.sp,
                                color = palette.textPrimary
                            )
                            Text(
                                text = "Katalog data materi bahasa Jepang tersinkron",
                                fontSize = 11.sp,
                                color = palette.textSecondary
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(14.dp))

                    val categories = listOf(
                        "Kanji (常用 & 人名)" to kanjiCount,
                        "Kosakata (N5 - N1)" to vocabCount,
                        "Hiragana" to hiraCount,
                        "Katakana" to kataCount,
                        "Angka & Satuan" to numberCount,
                        "Partikel Bahasa" to particleCount,
                        "Tata Bahasa (Grammar)" to grammarCount
                    )

                    categories.forEach { (catTitle, catCount) ->
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 4.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = catTitle,
                                fontSize = 13.sp,
                                color = palette.textSecondary
                            )
                            Text(
                                text = "$catCount item",
                                fontSize = 13.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = palette.textPrimary
                            )
                        }
                    }
                }
            }
        }
    }
}
