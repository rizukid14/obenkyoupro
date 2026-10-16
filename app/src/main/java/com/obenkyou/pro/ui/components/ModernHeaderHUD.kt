package com.obenkyou.pro.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.layout.size
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Adjust
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.LocalFireDepartment
import androidx.compose.material.icons.filled.TrackChanges
import androidx.compose.material3.Icon
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.runtime.remember
import androidx.compose.ui.text.style.TextOverflow
import com.obenkyou.pro.ObenkyouApp
import com.obenkyou.pro.ui.theme.LocalObenkyouPalette

/**
 * Modern Header HUD untuk menampilkan progres belajar (XP, Streak, Target Harian)
 * dengan tampilan floating capsule badges interaktif yang dapat diklik ke halaman
 * Pencapaian (XP), Riwayat Streak, dan Layar Statistik.
 */
@Composable
fun ModernHeaderHUD(
    xp: Int,
    streak: Int,
    todayAnswered: Int,
    dailyGoal: Int,
    onXpClick: () -> Unit = {},
    onStreakClick: () -> Unit = {},
    onGoalClick: () -> Unit = {},
    modifier: Modifier = Modifier
) {
    val palette = LocalObenkyouPalette.current
    val soundManager = remember { ObenkyouApp.instance.soundEffectManager }

    Card(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 6.dp),
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = palette.surface),
        border = BorderStroke(1.dp, palette.outline),
        elevation = CardDefaults.cardElevation(defaultElevation = 0.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            // Pill 1: Total XP (Membuka Achievements)
            Box(
                modifier = Modifier
                    .weight(1f)
                    .heightIn(min = 64.dp)
                    .clip(RoundedCornerShape(14.dp))
                    .background(palette.surfaceVariant)
                    .clickable {
                        soundManager.playCardTap()
                        onXpClick()
                    }
                    .padding(vertical = 10.dp, horizontal = 6.dp),
                contentAlignment = Alignment.Center
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Filled.AutoAwesome,
                            contentDescription = "Poin XP",
                            tint = Color(0xFFFFB300),
                            modifier = Modifier.size(15.dp)
                        )
                        Text(
                            text = "$xp XP",
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold,
                            color = palette.primary
                        )
                    }
                    Spacer(modifier = Modifier.height(2.dp))
                    Text(
                        text = "Total Poin",
                        fontSize = 11.sp,
                        color = palette.textSecondary,
                        textAlign = androidx.compose.ui.text.style.TextAlign.Center,
                        maxLines = 2,
                        lineHeight = 13.sp
                    )
                }
            }

            Spacer(modifier = Modifier.width(8.dp))

            // Pill 2: Streak Hari (Membuka Streak Page)
            Box(
                modifier = Modifier
                    .weight(1f)
                    .heightIn(min = 64.dp)
                    .clip(RoundedCornerShape(14.dp))
                    .background(palette.surfaceVariant)
                    .clickable {
                        soundManager.playCardTap()
                        onStreakClick()
                    }
                    .padding(vertical = 10.dp, horizontal = 4.dp),
                contentAlignment = Alignment.Center
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Filled.LocalFireDepartment,
                            contentDescription = "Streak",
                            tint = Color(0xFFFF5722),
                            modifier = Modifier.size(15.dp)
                        )
                        Text(
                            text = "$streak Hari",
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold,
                            color = palette.accent
                        )
                    }
                    Spacer(modifier = Modifier.height(2.dp))
                    Text(
                        text = "Streak Belajar",
                        fontSize = 11.sp,
                        color = palette.textSecondary,
                        textAlign = androidx.compose.ui.text.style.TextAlign.Center,
                        maxLines = 2,
                        lineHeight = 13.sp
                    )
                }
            }

            Spacer(modifier = Modifier.width(8.dp))

            // Pill 3: Target Harian (Membuka Layar Statistik)
            val isTargetReached = todayAnswered >= dailyGoal
            val isOverTarget = todayAnswered > dailyGoal
            val targetSubtitle = when {
                isOverTarget -> "Tercapai (+${todayAnswered - dailyGoal})"
                isTargetReached -> "Target Tercapai!"
                else -> "Target Hari Ini"
            }

            Box(
                modifier = Modifier
                    .weight(1f)
                    .heightIn(min = 64.dp)
                    .clip(RoundedCornerShape(14.dp))
                    .background(
                        if (isTargetReached) palette.masteryMastered.copy(alpha = 0.12f)
                        else palette.surfaceVariant
                    )
                    .then(
                        if (isTargetReached) Modifier.border(BorderStroke(1.dp, palette.masteryMastered.copy(alpha = 0.4f)), RoundedCornerShape(14.dp))
                        else Modifier
                    )
                    .clickable {
                        soundManager.playCardTap()
                        onGoalClick()
                    }
                    .padding(vertical = 10.dp, horizontal = 4.dp),
                contentAlignment = Alignment.Center
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.Adjust,
                            contentDescription = "Target Harian",
                            tint = if (isTargetReached) palette.masteryMastered else Color(0xFF29B6F6),
                            modifier = Modifier.size(15.dp)
                        )
                        Text(
                            text = "$todayAnswered/$dailyGoal",
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold,
                            color = if (isTargetReached) palette.masteryMastered else palette.textPrimary
                        )
                    }
                    Spacer(modifier = Modifier.height(2.dp))
                    Text(
                        text = targetSubtitle,
                        fontSize = 10.sp,
                        fontWeight = if (isTargetReached) FontWeight.Bold else FontWeight.Normal,
                        color = if (isTargetReached) palette.masteryMastered else palette.textSecondary,
                        textAlign = androidx.compose.ui.text.style.TextAlign.Center,
                        maxLines = 2,
                        lineHeight = 12.sp
                    )
                }
            }
        }
    }
}
