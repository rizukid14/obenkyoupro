package com.obenkyou.pro.ui.achievements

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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.Flare
import androidx.compose.material.icons.filled.LocalFireDepartment
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.MilitaryTech
import androidx.compose.material.icons.filled.School
import androidx.compose.material.icons.filled.Stars
import androidx.compose.material.icons.filled.WorkspacePremium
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
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.obenkyou.pro.data.AppDatabase
import com.obenkyou.pro.data.AppPreferences
import com.obenkyou.pro.ui.animations.EntranceAnimation
import com.obenkyou.pro.ui.animations.entrance
import com.obenkyou.pro.ui.components.bounceClick
import com.obenkyou.pro.domain.engine.AchievementEngine
import com.obenkyou.pro.domain.engine.AchievementItem
import com.obenkyou.pro.domain.engine.AchievementRarity
import com.obenkyou.pro.ui.theme.LocalObenkyouPalette

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AchievementsScreen(
    database: AppDatabase,
    onBack: () -> Unit
) {
    val context = LocalContext.current
    val palette = LocalObenkyouPalette.current

    val xp = AppPreferences.getXp(context)
    val streak = AppPreferences.getStreakDays(context)
    val todayAnswered = AppPreferences.getTodayAnswered(context)
    val dailyGoal = AppPreferences.getEffectiveDailyGoal(context)

    val allStats by database.userStatDao().getAllStats().collectAsState(initial = emptyList())
    val masteredCount = allStats.count { it.statisticalWeight < 20 }
    val kanjiMastered = allStats.count { (it.category == "KANJI" || it.itemId.startsWith("KANJI:")) && it.statisticalWeight < 20 }
    val vocabMastered = allStats.count { (it.category == "VOCAB" || it.itemId.startsWith("VOCAB:")) && it.statisticalWeight < 20 }
    val grammarMastered = allStats.count { (it.category == "GRAMMAR" || it.itemId.startsWith("GRAMMAR:")) && it.statisticalWeight < 20 }
    val particleMastered = allStats.count { (it.category == "PARTICLE" || it.itemId.startsWith("PARTICLE:")) && it.statisticalWeight < 20 }
    val kanaMastered = allStats.count { (it.category == "KANA" || it.itemId.startsWith("KANA:")) && it.statisticalWeight < 20 }
    val numberMastered = allStats.count { (it.category == "NUMBER" || it.itemId.startsWith("NUMBER:")) && it.statisticalWeight < 20 }
    val hasSpeedDemon = AppPreferences.hasSpeedDemon(context)
    val totalAnswers = allStats.sumOf { it.correctCount + it.wrongCount }

    // Evaluasi seluruh Achievement di Domain Engine (idempoten & efisien via remember)
    val achievements = remember(
        xp, streak, todayAnswered, dailyGoal, masteredCount, kanjiMastered, totalAnswers,
        vocabMastered, grammarMastered, particleMastered, kanaMastered, numberMastered, hasSpeedDemon
    ) {
        AchievementEngine.evaluateAchievements(
            xp = xp,
            streak = streak,
            todayAnswered = todayAnswered,
            dailyGoal = dailyGoal,
            masteredCount = masteredCount,
            kanjiMastered = kanjiMastered,
            totalAnswers = totalAnswers,
            vocabMastered = vocabMastered,
            grammarMastered = grammarMastered,
            particleMastered = particleMastered,
            kanaMastered = kanaMastered,
            numberMastered = numberMastered,
            hasSpeedDemon = hasSpeedDemon
        )
    }

    val unlockedCount = achievements.count { it.isUnlocked }

    val animatedAchievements = remember { mutableSetOf<String>() }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Column {
                        Text(
                            text = "Pencapaian Dojo",
                            fontWeight = FontWeight.Bold,
                            fontSize = 18.sp,
                            color = palette.textPrimary
                        )
                        Text(
                            text = "$unlockedCount dari ${achievements.size} Lencana Terbuka",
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
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .padding(horizontal = 16.dp, vertical = 8.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            // Hero Card: Status Rarity & Total XP
            item {
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .entrance(EntranceAnimation.BOUNCE_IN_UP, durationMillis = 400, delayMillis = 0),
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
                                        .size(42.dp)
                                        .clip(CircleShape)
                                        .background(palette.primary.copy(alpha = 0.15f)),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.EmojiEvents,
                                        contentDescription = null,
                                        tint = palette.primary,
                                        modifier = Modifier.size(24.dp)
                                    )
                                }
                                Spacer(modifier = Modifier.width(12.dp))
                                Column {
                                    Text(
                                        text = "Total XP & Rarity",
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 16.sp,
                                        color = palette.textPrimary
                                    )
                                    Text(
                                        text = "$xp Total Poin XP Terkumpul",
                                        fontSize = 12.sp,
                                        color = palette.textSecondary
                                    )
                                }
                            }

                            Box(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(10.dp))
                                    .background(palette.primary)
                                    .padding(horizontal = 10.dp, vertical = 6.dp)
                            ) {
                                Text(
                                    text = "$unlockedCount / ${achievements.size}",
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = palette.background
                                )
                            }
                        }

                        Spacer(modifier = Modifier.height(14.dp))

                        // Progress Lencana
                        val badgeProgress = (unlockedCount.toFloat() / achievements.size.toFloat()).coerceIn(0f, 1f)
                        LinearProgressIndicator(
                            progress = { badgeProgress },
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(8.dp)
                                .clip(RoundedCornerShape(4.dp)),
                            color = palette.primary,
                            trackColor = palette.surfaceVariant
                        )

                        Spacer(modifier = Modifier.height(12.dp))

                        // Rarity Legend Chips
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            AchievementRarity.entries.forEach { rarity ->
                                val countInTier = achievements.count { it.rarity == rarity && it.isUnlocked }
                                val totalInTier = achievements.count { it.rarity == rarity }
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .size(8.dp)
                                            .clip(CircleShape)
                                            .background(rarity.color(palette))
                                    )
                                    Text(
                                        text = "${rarity.label} ($countInTier/$totalInTier)",
                                        fontSize = 10.sp,
                                        fontWeight = FontWeight.SemiBold,
                                        color = palette.textSecondary
                                    )
                                }
                            }
                        }
                    }
                }
            }

            // List of Achievement Cards
            items(achievements, key = { it.id }) { item ->
                val rarityColor = item.rarity.color(palette)
                Card(
                    modifier = Modifier
                        .entrance(
                            EntranceAnimation.FADE_IN_UP,
                            durationMillis = 220,
                            enabled = remember(item.id) { animatedAchievements.add(item.id) }
                        )
                        .fillMaxWidth()
                        .bounceClick { },
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(
                        containerColor = if (item.isUnlocked) palette.surface else palette.surface.copy(alpha = 0.6f)
                    ),
                    border = BorderStroke(
                        width = if (item.isUnlocked) 1.2.dp else 1.dp,
                        color = if (item.isUnlocked) rarityColor.copy(alpha = 0.6f) else palette.outline.copy(alpha = 0.5f)
                    )
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(14.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        // Badge Icon Box
                        Box(
                            modifier = Modifier
                                .size(46.dp)
                                .clip(CircleShape)
                                .background(
                                    if (item.isUnlocked) rarityColor.copy(alpha = 0.15f)
                                    else palette.surfaceVariant
                                )
                                .then(
                                    if (item.isUnlocked) Modifier.border(BorderStroke(1.5.dp, rarityColor), CircleShape)
                                    else Modifier
                                ),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = if (item.isUnlocked) item.icon else Icons.Default.Lock,
                                contentDescription = null,
                                tint = if (item.isUnlocked) rarityColor else palette.textSecondary.copy(alpha = 0.5f),
                                modifier = Modifier.size(24.dp)
                            )
                        }

                        Spacer(modifier = Modifier.width(14.dp))

                        Column(modifier = Modifier.weight(1f)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = item.title,
                                    fontSize = 14.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = if (item.isUnlocked) palette.textPrimary else palette.textSecondary
                                )
                                Box(
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(6.dp))
                                        .background(rarityColor.copy(alpha = 0.15f))
                                        .padding(horizontal = 6.dp, vertical = 2.dp)
                                ) {
                                    Text(
                                        text = item.rarity.label,
                                        fontSize = 10.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = rarityColor
                                    )
                                }
                            }

                            Spacer(modifier = Modifier.height(2.dp))

                            Text(
                                text = item.description,
                                fontSize = 11.sp,
                                color = palette.textSecondary,
                                lineHeight = 15.sp
                            )

                            if (!item.isUnlocked) {
                                Spacer(modifier = Modifier.height(6.dp))
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    val prog = (item.currentProgress.toFloat() / item.maxProgress.toFloat()).coerceIn(0f, 1f)
                                    LinearProgressIndicator(
                                        progress = { prog },
                                        modifier = Modifier
                                            .weight(1f)
                                            .height(4.dp)
                                            .clip(RoundedCornerShape(2.dp)),
                                        color = rarityColor,
                                        trackColor = palette.surfaceVariant
                                    )
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Text(
                                        text = "${item.currentProgress}/${item.maxProgress}",
                                        fontSize = 10.sp,
                                        fontWeight = FontWeight.SemiBold,
                                        color = palette.textSecondary
                                    )
                                }
                            }
                        }
                    }
                }
            }

            item {
                Spacer(modifier = Modifier.height(16.dp))
            }
        }
    }
}
