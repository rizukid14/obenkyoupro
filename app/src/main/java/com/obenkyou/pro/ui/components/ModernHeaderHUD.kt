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
import com.obenkyou.pro.ui.theme.LocalObenkyouPalette

/**
 * Modern Header HUD untuk menampilkan progres belajar (XP, Streak, Target Harian)
 * dengan tampilan floating capsule badges minimalis ala Monkeytype dan KanaDojo.
 */
@Composable
fun ModernHeaderHUD(
    xp: Int,
    streak: Int,
    todayAnswered: Int,
    dailyGoal: Int,
    modifier: Modifier = Modifier
) {
    val palette = LocalObenkyouPalette.current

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
            // Pill 1: Total XP
            Box(
                modifier = Modifier
                    .weight(1f)
                    .heightIn(min = 62.dp)
                    .clip(RoundedCornerShape(14.dp))
                    .background(palette.surfaceVariant)
                    .padding(vertical = 10.dp, horizontal = 8.dp),
                contentAlignment = Alignment.Center
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Filled.AutoAwesome,
                            contentDescription = null,
                            tint = Color(0xFFFFB300),
                            modifier = Modifier.size(15.dp)
                        )
                        Text(
                            text = "$xp XP",
                            fontSize = 14.sp,
                            fontWeight = FontWeight.Bold,
                            color = palette.primary,
                            maxLines = 1
                        )
                    }
                    Spacer(modifier = Modifier.height(2.dp))
                    Text(
                        text = "Total Poin",
                        fontSize = 11.sp,
                        color = palette.textSecondary,
                        maxLines = 1
                    )
                }
            }

            Spacer(modifier = Modifier.width(8.dp))

            // Pill 2: Streak Hari
            Box(
                modifier = Modifier
                    .weight(1f)
                    .heightIn(min = 62.dp)
                    .clip(RoundedCornerShape(14.dp))
                    .background(palette.surfaceVariant)
                    .padding(vertical = 10.dp, horizontal = 8.dp),
                contentAlignment = Alignment.Center
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Filled.LocalFireDepartment,
                            contentDescription = null,
                            tint = Color(0xFFFF5722),
                            modifier = Modifier.size(15.dp)
                        )
                        Text(
                            text = "$streak Hari",
                            fontSize = 14.sp,
                            fontWeight = FontWeight.Bold,
                            color = palette.accent,
                            maxLines = 1
                        )
                    }
                    Spacer(modifier = Modifier.height(2.dp))
                    Text(
                        text = "Streak Belajar",
                        fontSize = 11.sp,
                        color = palette.textSecondary,
                        maxLines = 1
                    )
                }
            }

            Spacer(modifier = Modifier.width(8.dp))

            // Pill 3: Target Harian
            Box(
                modifier = Modifier
                    .weight(1f)
                    .heightIn(min = 62.dp)
                    .clip(RoundedCornerShape(14.dp))
                    .background(palette.surfaceVariant)
                    .padding(vertical = 10.dp, horizontal = 8.dp),
                contentAlignment = Alignment.Center
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Filled.TrackChanges,
                            contentDescription = null,
                            tint = if (todayAnswered >= dailyGoal) palette.masteryMastered else Color(0xFF29B6F6),
                            modifier = Modifier.size(15.dp)
                        )
                        Text(
                            text = "$todayAnswered/$dailyGoal",
                            fontSize = 14.sp,
                            fontWeight = FontWeight.Bold,
                            color = if (todayAnswered >= dailyGoal) palette.masteryMastered else palette.textPrimary,
                            maxLines = 1
                        )
                    }
                    Spacer(modifier = Modifier.height(2.dp))
                    Text(
                        text = "Target Hari Ini",
                        fontSize = 11.sp,
                        color = palette.textSecondary,
                        maxLines = 1
                    )
                }
            }
        }
    }
}
