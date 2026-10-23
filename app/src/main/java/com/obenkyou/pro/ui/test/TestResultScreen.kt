package com.obenkyou.pro.ui.test

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.TrendingDown
import androidx.compose.material.icons.automirrored.filled.TrendingUp
import androidx.compose.material.icons.filled.Bolt
import androidx.compose.material.icons.filled.Celebration
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Save
import androidx.compose.material.icons.filled.Stars
import androidx.compose.material.icons.filled.SwapHoriz
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.tween
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.obenkyou.pro.ObenkyouApp
import com.obenkyou.pro.data.SessionStore
import com.obenkyou.pro.domain.engine.MasteryColorMapper
import com.obenkyou.pro.ui.animations.EntranceAnimation
import com.obenkyou.pro.ui.animations.entrance
import com.obenkyou.pro.ui.components.AnimatedCelebrationPopper
import com.obenkyou.pro.ui.components.AnimatedPerfectClearBadge
import com.obenkyou.pro.ui.components.ColoredDot
import com.obenkyou.pro.ui.components.bounce
import com.obenkyou.pro.ui.components.masteryColorForWeight
import com.obenkyou.pro.ui.theme.LocalObenkyouPalette
import kotlinx.coroutines.delay

/**
 * Layar hasil sesi tes: skor, akurasi, rincian perubahan bobot statistik adaptif per-item,
 * dan aksi ulangi/selesai dengan konfirmasi penyimpanan progres ke database Room.
 */
@OptIn(androidx.compose.foundation.layout.ExperimentalLayoutApi::class)
@Composable
fun TestResultScreen(
    title: String,
    score: Int,
    errors: Int,
    total: Int,
    testedItems: List<TestedItemResult> = emptyList(),
    inputSessionBonus: com.obenkyou.pro.domain.engine.SessionXpBreakdown? = null,
    onRestart: () -> Unit,
    onFinish: () -> Unit,
    onItemClick: ((String) -> Unit)? = null,
    sessionCategory: String? = null,
    sessionMode: String? = null,
    modifier: Modifier = Modifier
) {
    val palette = LocalObenkyouPalette.current
    val answered = score + errors
    val accuracy = if (answered > 0) score * 100 / answered else 0
    val sessionBonus = remember(score, errors, inputSessionBonus, testedItems) {
        inputSessionBonus ?: ObenkyouApp.instance.calculateSessionCompletionXp(
            answered,
            score,
            if (detectSpeedSurge(testedItems)) 25 else 0
        )
    }
    val totalBaseXpEarned = remember(testedItems) {
        testedItems.sumOf { it.earnedXp }
    }
    val totalActualXp = totalBaseXpEarned + sessionBonus.totalBonusXp

    // Fanfare kemenangan berbunyi saat sesi tuntas dengan sukses (skor > 0 dan akurasi >= 60% atau Perfect Clear)
    // Akurasi < 60% mendapatkan apresiasi Streak Fanfare yang menyemangati
    // Skor 0 mendapatkan Thud
    LaunchedEffect(Unit) {
        val soundManager = ObenkyouApp.instance.soundEffectManager
        if (sessionCategory != null && sessionMode != null) {
            if (SessionStore.hasFanfarePlayed(sessionCategory, sessionMode)) {
                return@LaunchedEffect
            }
            SessionStore.markFanfarePlayed(sessionCategory, sessionMode)
        }
        if (score > 0 && (accuracy >= 60 || sessionBonus.perfectClearBonus > 0)) {
            soundManager.playVictoryFanfare()
        } else if (score > 0) {
            soundManager.playStreakFanfare()
        } else {
            soundManager.playWrongThud()
        }
    }

    // Animasi angka dinamis urut dari atas bersamaan dengan animasi entrance
    val animatedScore = remember { Animatable(0f) }
    val animatedAccuracy = remember { Animatable(0f) }

    LaunchedEffect(score) {
        delay(180)
        animatedScore.animateTo(
            targetValue = score.toFloat(),
            animationSpec = tween(durationMillis = 600, easing = FastOutSlowInEasing)
        )
    }

    LaunchedEffect(accuracy) {
        delay(320)
        animatedAccuracy.animateTo(
            targetValue = accuracy.toFloat(),
            animationSpec = tween(durationMillis = 550, easing = FastOutSlowInEasing)
        )
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(20.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Spacer(modifier = Modifier.height(12.dp))

        // 1. Header: Sesi Tes Selesai (delay 0ms)
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp),
            modifier = Modifier.entrance(EntranceAnimation.FADE_IN_DOWN, durationMillis = 400, delayMillis = 0)
        ) {
            AnimatedCelebrationPopper(
                size = 24.dp
            )
            Text(
                text = "Sesi Tes Selesai",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                color = palette.textSecondary
            )
        }
        Spacer(modifier = Modifier.height(4.dp))
        Text(
            text = title,
            style = MaterialTheme.typography.bodyMedium,
            color = palette.textSecondary,
            textAlign = TextAlign.Center,
            modifier = Modifier.entrance(EntranceAnimation.FADE_IN_DOWN, durationMillis = 400, delayMillis = 80)
        )

        Spacer(modifier = Modifier.height(16.dp))

        // 2. Skor Besar: e.g. 25 / 25 (delay 180ms)
        Text(
            text = "${animatedScore.value.toInt()} / $total",
            fontSize = 44.sp,
            fontWeight = FontWeight.Bold,
            color = palette.primary,
            modifier = Modifier.entrance(EntranceAnimation.BOUNCE_IN_DOWN, durationMillis = 550, delayMillis = 180)
        )
        Spacer(modifier = Modifier.height(6.dp))

        // 3. Akurasi: e.g. Akurasi 100% (delay 320ms)
        Text(
            text = "Akurasi ${animatedAccuracy.value.toInt()}%",
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.Bold,
            color = if (accuracy >= 70) palette.masteryMastered else palette.masteryHard,
            modifier = Modifier.entrance(EntranceAnimation.FADE_IN_DOWN, durationMillis = 450, delayMillis = 320)
        )
        Spacer(modifier = Modifier.height(2.dp))

        // 4. Rincian Soal: e.g. 0 salah dari 25 soal (delay 440ms)
        Text(
            text = "$errors salah dari $answered soal",
            style = MaterialTheme.typography.bodyMedium,
            color = palette.textSecondary,
            modifier = Modifier.entrance(EntranceAnimation.FADE_IN_DOWN, durationMillis = 450, delayMillis = 440)
        )

        Spacer(modifier = Modifier.height(16.dp))

        // Banner Kemenangan Perfect Clear (+100 XP) jika 100% benar dan min 5 soal
        if (sessionBonus.perfectClearBonus > 0) {
            Spacer(modifier = Modifier.height(14.dp))
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .entrance(EntranceAnimation.BOUNCE_IN, durationMillis = 600, delayMillis = 480),
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = Color(0xFFFFB300).copy(alpha = 0.12f)),
                border = BorderStroke(1.5.dp, Color(0xFFFFB300))
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(14.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        modifier = Modifier
                            .size(44.dp)
                            .clip(CircleShape)
                            .background(Color(0xFFFFB300).copy(alpha = 0.20f)),
                        contentAlignment = Alignment.Center
                    ) {
                        AnimatedPerfectClearBadge(
                            size = 30.dp
                        )
                    }
                    Spacer(modifier = Modifier.width(12.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Text(
                                text = "PERFECT CLEAR!",
                                fontSize = 15.sp,
                                fontWeight = FontWeight.ExtraBold,
                                color = Color(0xFFFFB300)
                            )
                            Box(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(6.dp))
                                    .background(Color(0xFFFFB300))
                                    .padding(horizontal = 6.dp, vertical = 2.dp)
                            ) {
                                Text(
                                    text = "+100 XP",
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = Color.Black
                                )
                            }
                        }
                        Spacer(modifier = Modifier.height(2.dp))
                        Text(
                            text = "Luar biasa! 100% benar tanpa satu pun kesalahan pada sesi ini.",
                            fontSize = 12.sp,
                            color = palette.textPrimary,
                            lineHeight = 16.sp
                        )
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        // 5. Badge Konfirmasi Penyimpanan Progres & Bonus Sesi
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .entrance(EntranceAnimation.FADE_IN_DOWN, durationMillis = 500, delayMillis = 560),
            shape = RoundedCornerShape(14.dp),
            colors = CardDefaults.cardColors(containerColor = palette.surfaceVariant),
            border = BorderStroke(1.dp, palette.outline)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(14.dp)
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = Icons.Default.CheckCircle,
                        contentDescription = null,
                        tint = palette.masteryMastered,
                        modifier = Modifier.size(24.dp)
                    )
                    Spacer(modifier = Modifier.width(10.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Filled.Save,
                                contentDescription = null,
                                tint = palette.primary,
                                modifier = Modifier.size(15.dp)
                            )
                            Text(
                                text = if (totalActualXp > 0) {
                                    "Progres & +$totalActualXp XP Tersimpan"
                                } else {
                                    "Progres & XP Tes Tersimpan"
                                },
                                fontSize = 13.sp,
                                fontWeight = FontWeight.Bold,
                                color = palette.textPrimary
                            )
                        }
                        Text(
                            text = "Statistik bobot adaptif item tes diperbarui langsung di database lokal.",
                            fontSize = 11.sp,
                            color = palette.textSecondary
                        )
                    }
                }

                if (totalActualXp > 0) {
                    Spacer(modifier = Modifier.height(10.dp))
                    HorizontalDivider(color = palette.outline.copy(alpha = 0.5f))
                    Spacer(modifier = Modifier.height(10.dp))

                    FlowRow(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        if (totalBaseXpEarned > 0) {
                            Box(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(8.dp))
                                    .background(palette.textPrimary.copy(alpha = 0.08f))
                                    .padding(horizontal = 8.dp, vertical = 4.dp)
                            ) {
                                Text(
                                    text = "Base +$totalBaseXpEarned XP",
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.SemiBold,
                                    color = palette.textPrimary
                                )
                            }
                        }
                        if (sessionBonus.completionBonus > 0) {
                            Box(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(8.dp))
                                    .background(palette.primary.copy(alpha = 0.12f))
                                    .padding(horizontal = 8.dp, vertical = 4.dp)
                            ) {
                                Text(
                                    text = "Selesai +${sessionBonus.completionBonus} XP",
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.SemiBold,
                                    color = palette.primary
                                )
                            }
                        }
                        if (sessionBonus.accuracyBonus > 0) {
                            Box(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(8.dp))
                                    .background(palette.accent.copy(alpha = 0.12f))
                                    .padding(horizontal = 8.dp, vertical = 4.dp)
                            ) {
                                Text(
                                    text = "Akurasi +${sessionBonus.accuracyBonus} XP",
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.SemiBold,
                                    color = palette.accent
                                )
                            }
                        }
                        if (sessionBonus.speedBonus > 0) {
                            Box(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(8.dp))
                                    .background(Color(0xFF00E5FF).copy(alpha = 0.15f))
                                    .padding(horizontal = 8.dp, vertical = 4.dp)
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.Bolt,
                                        contentDescription = null,
                                        tint = Color(0xFF00E5FF),
                                        modifier = Modifier.size(13.dp)
                                    )
                                    Text(
                                        text = "Kilat +${sessionBonus.speedBonus} XP",
                                        fontSize = 11.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = Color(0xFF00E5FF)
                                    )
                                }
                            }
                        }
                        if (sessionBonus.perfectClearBonus > 0) {
                            Box(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(8.dp))
                                    .background(Color(0xFFFFB300).copy(alpha = 0.15f))
                                    .padding(horizontal = 8.dp, vertical = 4.dp)
                            ) {
                                Text(
                                    text = "Perfect +${sessionBonus.perfectClearBonus} XP",
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = Color(0xFFFFB300)
                                )
                            }
                        }
                    }
                }
            }
        }

        // Section Rincian Perubahan State Data / Bobot Statistik
        if (testedItems.isNotEmpty()) {
            Spacer(modifier = Modifier.height(20.dp))

            val correctItems = testedItems.count { it.wasCorrect }
            val wrongItems = testedItems.count { !it.wasCorrect }

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .entrance(EntranceAnimation.FADE_IN_DOWN, durationMillis = 500, delayMillis = 680)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(
                        modifier = Modifier
                            .weight(1f)
                            .padding(end = 8.dp)
                    ) {
                        Text(
                            text = "Perubahan Bobot Statistik",
                            fontSize = 15.sp,
                            fontWeight = FontWeight.Bold,
                            color = palette.textPrimary
                        )
                        Text(
                            text = "Item yang bobotnya turun memiliki penguasaan lebih tinggi",
                            fontSize = 11.sp,
                            color = palette.textSecondary
                        )
                    }

                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(12.dp))
                            .background(palette.surfaceVariant)
                            .padding(horizontal = 8.dp, vertical = 4.dp)
                    ) {
                        Text(
                            text = "${testedItems.size} Item",
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            color = palette.textSecondary,
                            maxLines = 1,
                            softWrap = false
                        )
                    }
                }

                Spacer(modifier = Modifier.height(8.dp))

                // Baris Ringkasan Peningkatan vs Penurunan Bobot
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    // Bobot Turun (Benar -> Mahir)
                    Card(
                        modifier = Modifier.weight(1f),
                        shape = RoundedCornerShape(10.dp),
                        colors = CardDefaults.cardColors(containerColor = palette.masteryMastered.copy(alpha = 0.1f)),
                        border = BorderStroke(1.dp, palette.masteryMastered.copy(alpha = 0.3f))
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Filled.TrendingDown,
                                contentDescription = null,
                                tint = palette.masteryMastered,
                                modifier = Modifier.size(16.dp)
                            )
                            Column {
                                Text(
                                    text = "$correctItems Item",
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = palette.masteryMastered
                                )
                                Text(
                                    text = "Bobot turun (Meningkat)",
                                    fontSize = 9.5.sp,
                                    color = palette.textSecondary
                                )
                            }
                        }
                    }

                    // Bobot Naik (Salah -> Perlu Review)
                    Card(
                        modifier = Modifier.weight(1f),
                        shape = RoundedCornerShape(10.dp),
                        colors = CardDefaults.cardColors(containerColor = if (wrongItems > 0) palette.masteryHard.copy(alpha = 0.1f) else palette.surfaceVariant),
                        border = BorderStroke(1.dp, if (wrongItems > 0) palette.masteryHard.copy(alpha = 0.3f) else palette.outline)
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Filled.TrendingUp,
                                contentDescription = null,
                                tint = if (wrongItems > 0) palette.masteryHard else palette.textSecondary,
                                modifier = Modifier.size(16.dp)
                            )
                            Column {
                                Text(
                                    text = "$wrongItems Item",
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = if (wrongItems > 0) palette.masteryHard else palette.textSecondary
                                )
                                Text(
                                    text = "Bobot naik (Perlu latihan)",
                                    fontSize = 9.5.sp,
                                    color = palette.textSecondary
                                )
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(10.dp))

                // List Kartu Item yang Diuji
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    testedItems.forEach { item ->
                        val weightDiff = item.newWeight - item.oldWeight
                        val isImproved = weightDiff < 0
                        val oldColor = masteryColorForWeight(item.oldWeight)
                        val newColor = masteryColorForWeight(item.newWeight)
                        val oldLabel = MasteryColorMapper.getLabelForWeight(item.oldWeight)
                        val newLabel = MasteryColorMapper.getLabelForWeight(item.newWeight)

                        Card(
                            modifier = Modifier
                                .fillMaxWidth()
                                .then(
                                    if (onItemClick != null) {
                                        Modifier.clickable { onItemClick(item.itemId) }
                                    } else Modifier
                                ),
                            shape = RoundedCornerShape(12.dp),
                            colors = CardDefaults.cardColors(containerColor = palette.surface),
                            border = BorderStroke(1.dp, palette.outline)
                        ) {
                            val isShortItem = item.displayName.length <= 3

                            if (isShortItem) {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(12.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    // Karakter Utama Singkat (Kana, Kanji, Angka)
                                    Box(
                                        modifier = Modifier
                                            .size(44.dp)
                                            .clip(RoundedCornerShape(8.dp))
                                            .background(palette.surfaceVariant),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Text(
                                            text = item.displayName,
                                            fontSize = if (item.displayName.length <= 2) 22.sp else 16.sp,
                                            fontWeight = FontWeight.Bold,
                                            color = palette.textPrimary,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                    }

                                    Spacer(modifier = Modifier.width(12.dp))

                                    // Informasi Subteks & Status
                                    Column(modifier = Modifier.weight(1f)) {
                                        Row(
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                                        ) {
                                            Text(
                                                text = item.displayName,
                                                fontWeight = FontWeight.Bold,
                                                fontSize = 14.sp,
                                                color = palette.textPrimary
                                            )
                                            if (item.wasCorrect) {
                                                Box(
                                                    modifier = Modifier
                                                        .clip(RoundedCornerShape(4.dp))
                                                        .background(palette.masteryMastered.copy(alpha = 0.15f))
                                                        .padding(horizontal = 5.dp, vertical = 2.dp)
                                                ) {
                                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                                        Icon(
                                                            imageVector = Icons.Filled.CheckCircle,
                                                            contentDescription = null,
                                                            tint = palette.masteryMastered,
                                                            modifier = Modifier.size(11.dp)
                                                        )
                                                        Spacer(modifier = Modifier.width(3.dp))
                                                        Text(
                                                            text = "Benar",
                                                            fontSize = 10.sp,
                                                            fontWeight = FontWeight.Bold,
                                                            color = palette.masteryMastered
                                                        )
                                                    }
                                                }
                                            } else {
                                                Box(
                                                    modifier = Modifier
                                                        .clip(RoundedCornerShape(4.dp))
                                                        .background(palette.masteryHard.copy(alpha = 0.15f))
                                                        .padding(horizontal = 5.dp, vertical = 2.dp)
                                                ) {
                                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                                        Icon(
                                                            imageVector = Icons.Filled.Close,
                                                            contentDescription = null,
                                                            tint = palette.masteryHard,
                                                            modifier = Modifier.size(11.dp)
                                                        )
                                                        Spacer(modifier = Modifier.width(3.dp))
                                                        Text(
                                                            text = "Salah",
                                                            fontSize = 10.sp,
                                                            fontWeight = FontWeight.Bold,
                                                            color = palette.masteryHard
                                                        )
                                                    }
                                                }
                                            }
                                        }

                                        if (item.subtext.isNotBlank()) {
                                            Text(
                                                text = item.subtext,
                                                fontSize = 11.5.sp,
                                                color = palette.textSecondary,
                                                maxLines = 1,
                                                overflow = TextOverflow.Ellipsis
                                            )
                                        }

                                        if (item.correctAnswer.isNotBlank()) {
                                            Text(
                                                text = if (item.wasCorrect) {
                                                    "Jawaban: ${item.correctAnswer}"
                                                } else {
                                                    "Jawaban benar: ${item.correctAnswer} • Pilihanmu: ${item.selectedAnswer ?: "-"}"
                                                },
                                                fontSize = 11.sp,
                                                color = palette.textSecondary,
                                                maxLines = 2,
                                                overflow = TextOverflow.Ellipsis
                                            )
                                        }

                                        Spacer(modifier = Modifier.height(4.dp))

                                        // Baris Transisi Status Penguasaan
                                        Row(
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                                        ) {
                                            Box(
                                                modifier = Modifier
                                                    .size(7.dp)
                                                    .clip(CircleShape)
                                                    .background(oldColor)
                                            )
                                            Text(
                                                text = oldLabel,
                                                fontSize = 10.sp,
                                                color = palette.textSecondary
                                            )
                                            Icon(
                                                imageVector = Icons.Default.SwapHoriz,
                                                contentDescription = null,
                                                tint = palette.textSecondary,
                                                modifier = Modifier.size(12.dp)
                                            )
                                            Box(
                                                modifier = Modifier
                                                    .size(7.dp)
                                                    .clip(CircleShape)
                                                    .background(newColor)
                                            )
                                            Text(
                                                text = newLabel,
                                                fontSize = 10.sp,
                                                fontWeight = FontWeight.SemiBold,
                                                color = newColor
                                            )
                                        }
                                    }

                                    Spacer(modifier = Modifier.width(8.dp))

                                    // Angka Perubahan Bobot
                                    Column(horizontalAlignment = Alignment.End) {
                                        Text(
                                            text = "${item.oldWeight} → ${item.newWeight}",
                                            fontSize = 12.sp,
                                            fontWeight = FontWeight.Bold,
                                            color = palette.textPrimary
                                        )
                                        Text(
                                            text = if (weightDiff <= 0) "$weightDiff" else "+$weightDiff",
                                            fontSize = 11.sp,
                                            fontWeight = FontWeight.ExtraBold,
                                            color = if (isImproved) palette.masteryMastered else palette.masteryHard
                                        )
                                    }
                                }
                            } else {
                                // Item Panjang (Tata Bahasa / Pola Kalimat / Frasa)
                                Column(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(14.dp),
                                    verticalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    // Baris 1: Judul Pola + Badge Status & Delta Bobot
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.SpaceBetween
                                    ) {
                                        Text(
                                            text = item.displayName,
                                            fontWeight = FontWeight.Bold,
                                            fontSize = 14.5.sp,
                                            color = palette.textPrimary,
                                            modifier = Modifier.weight(1f, fill = false)
                                        )
                                        Spacer(modifier = Modifier.width(8.dp))
                                        Row(
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                                        ) {
                                            if (item.wasCorrect) {
                                                Box(
                                                    modifier = Modifier
                                                        .clip(RoundedCornerShape(4.dp))
                                                        .background(palette.masteryMastered.copy(alpha = 0.15f))
                                                        .padding(horizontal = 6.dp, vertical = 2.5.dp)
                                                ) {
                                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                                        Icon(
                                                            imageVector = Icons.Filled.CheckCircle,
                                                            contentDescription = null,
                                                            tint = palette.masteryMastered,
                                                            modifier = Modifier.size(11.dp)
                                                        )
                                                        Spacer(modifier = Modifier.width(3.dp))
                                                        Text(
                                                            text = "Benar",
                                                            fontSize = 10.sp,
                                                            fontWeight = FontWeight.Bold,
                                                            color = palette.masteryMastered
                                                        )
                                                    }
                                                }
                                            } else {
                                                Box(
                                                    modifier = Modifier
                                                        .clip(RoundedCornerShape(4.dp))
                                                        .background(palette.masteryHard.copy(alpha = 0.15f))
                                                        .padding(horizontal = 6.dp, vertical = 2.5.dp)
                                                ) {
                                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                                        Icon(
                                                            imageVector = Icons.Filled.Close,
                                                            contentDescription = null,
                                                            tint = palette.masteryHard,
                                                            modifier = Modifier.size(11.dp)
                                                        )
                                                        Spacer(modifier = Modifier.width(3.dp))
                                                        Text(
                                                            text = "Salah",
                                                            fontSize = 10.sp,
                                                            fontWeight = FontWeight.Bold,
                                                            color = palette.masteryHard
                                                        )
                                                    }
                                                }
                                            }

                                            // Ringkasan Transisi Bobot
                                            Row(
                                                verticalAlignment = Alignment.CenterVertically,
                                                horizontalArrangement = Arrangement.spacedBy(3.dp)
                                            ) {
                                                Text(
                                                    text = "${item.oldWeight}→${item.newWeight}",
                                                    fontSize = 11.5.sp,
                                                    fontWeight = FontWeight.SemiBold,
                                                    color = palette.textSecondary
                                                )
                                                Text(
                                                    text = if (weightDiff <= 0) "($weightDiff)" else "(+$weightDiff)",
                                                    fontSize = 11.sp,
                                                    fontWeight = FontWeight.ExtraBold,
                                                    color = if (isImproved) palette.masteryMastered else palette.masteryHard
                                                )
                                            }
                                        }
                                    }

                                    // Baris 2: Subteks / Arti
                                    if (item.subtext.isNotBlank()) {
                                        Text(
                                            text = item.subtext,
                                            fontSize = 12.sp,
                                            color = palette.textSecondary,
                                            lineHeight = 16.sp
                                        )
                                    }

                                    // Baris 3: Kunci & Jawaban Terpilih
                                    if (item.correctAnswer.isNotBlank()) {
                                        Text(
                                            text = if (item.wasCorrect) {
                                                "Jawaban: ${item.correctAnswer}"
                                            } else {
                                                "Jawaban benar: ${item.correctAnswer} • Pilihanmu: ${item.selectedAnswer ?: "-"}"
                                            },
                                            fontSize = 11.5.sp,
                                            color = palette.textSecondary
                                        )
                                    }

                                    // Baris 4: Transisi Penguasaan Luas dan Lega
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(5.dp),
                                        modifier = Modifier.padding(top = 2.dp)
                                    ) {
                                        Box(
                                            modifier = Modifier
                                                .size(7.dp)
                                                .clip(CircleShape)
                                                .background(oldColor)
                                        )
                                        Text(
                                            text = oldLabel,
                                            fontSize = 10.5.sp,
                                            color = palette.textSecondary
                                        )
                                        Icon(
                                            imageVector = Icons.Default.SwapHoriz,
                                            contentDescription = null,
                                            tint = palette.textSecondary,
                                            modifier = Modifier.size(13.dp)
                                        )
                                        Box(
                                            modifier = Modifier
                                                .size(7.dp)
                                                .clip(CircleShape)
                                                .background(newColor)
                                        )
                                        Text(
                                            text = newLabel,
                                            fontSize = 10.5.sp,
                                            fontWeight = FontWeight.SemiBold,
                                            color = newColor
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(24.dp))

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .entrance(EntranceAnimation.BOUNCE_IN_UP, durationMillis = 500, delayMillis = 800)
        ) {
            Button(
                onClick = onRestart,
                modifier = Modifier.fillMaxWidth().bounce(),
                shape = RoundedCornerShape(12.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = palette.primary,
                    contentColor = palette.onPrimary
                )
            ) {
                Text("Ulangi Sesi", fontWeight = FontWeight.Bold)
            }
            Spacer(modifier = Modifier.height(10.dp))
            OutlinedButton(
                onClick = onFinish,
                modifier = Modifier.fillMaxWidth().bounce(),
                shape = RoundedCornerShape(12.dp),
                border = BorderStroke(1.dp, palette.outline),
                colors = ButtonDefaults.outlinedButtonColors(
                    contentColor = palette.textPrimary
                )
            ) {
                Text("Selesai", fontWeight = FontWeight.Bold)
            }
        }
        Spacer(modifier = Modifier.height(16.dp))
    }
}
