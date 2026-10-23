package com.obenkyou.pro.ui.streak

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
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Lightbulb
import androidx.compose.material.icons.filled.LocalFireDepartment
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material.icons.filled.Security
import androidx.compose.material.icons.filled.Whatshot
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
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.obenkyou.pro.data.AppPreferences
import com.obenkyou.pro.ui.animations.EntranceAnimation
import com.obenkyou.pro.ui.animations.entrance
import com.obenkyou.pro.ui.components.AnimatedStreakFlame
import com.obenkyou.pro.ui.theme.LocalObenkyouPalette
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun StreakScreen(
    onBack: () -> Unit
) {
    val context = LocalContext.current
    val palette = LocalObenkyouPalette.current

    val streakDays = AppPreferences.getStreakDays(context)
    val todayAnswered = AppPreferences.getTodayAnswered(context)
    val dailyGoal = AppPreferences.getEffectiveDailyGoal(context)
    val isGoalReached = todayAnswered >= dailyGoal
    val progressFraction = if (dailyGoal > 0) (todayAnswered.toFloat() / dailyGoal).coerceIn(0f, 1f) else 0f

    // Format tanggal hari ini
    val todayDateFormatted = remember {
        val sdf = SimpleDateFormat("EEEE, d MMMM yyyy", Locale("id", "ID"))
        sdf.format(Calendar.getInstance().time)
    }

    // Bangun daftar 7 hari (6 hari lalu + hari ini)
    val weekDays = remember(todayAnswered, isGoalReached) {
        val calendar = Calendar.getInstance()
        val dayFormat = SimpleDateFormat("EEE", Locale("id", "ID"))
        val dateFormat = SimpleDateFormat("d", Locale.getDefault())

        val days = mutableListOf<DayStreakInfo>()
        for (i in 6 downTo 0) {
            val cal = Calendar.getInstance()
            cal.add(Calendar.DAY_OF_YEAR, -i)
            val isToday = (i == 0)
            val dayName = dayFormat.format(cal.time).replace(".", "")
            val dateNum = dateFormat.format(cal.time)

            // Asumsi visual: jika streakDays > i, maka hari-hari lampau aktif
            // Hari ini aktif jika todayAnswered > 0
            val isActive = if (isToday) todayAnswered > 0 else streakDays > i
            val isCompleted = if (isToday) isGoalReached else (streakDays > i)

            days.add(
                DayStreakInfo(
                    dayName = dayName,
                    dateNum = dateNum,
                    isToday = isToday,
                    isActive = isActive,
                    isGoalCompleted = isCompleted
                )
            )
        }
        days
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        text = "Riwayat Streak Belajar",
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Bold,
                        color = palette.textPrimary
                    )
                },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = "Kembali",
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
                .padding(horizontal = 16.dp, vertical = 8.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // HERO CARD: Flame Counter Besar
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .entrance(EntranceAnimation.BOUNCE_IN_UP, delayMillis = 0),
                shape = RoundedCornerShape(24.dp),
                colors = CardDefaults.cardColors(containerColor = palette.surface),
                border = BorderStroke(1.5.dp, Color(0xFFFF5722).copy(alpha = 0.4f)),
                elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(
                            Brush.verticalGradient(
                                colors = listOf(
                                    Color(0xFFFF5722).copy(alpha = 0.12f),
                                    Color(0xFFFF9800).copy(alpha = 0.04f),
                                    Color.Transparent
                                )
                            )
                        )
                        .padding(24.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        // Lingkaran Api
                        Box(
                            modifier = Modifier
                                .size(96.dp)
                                .clip(CircleShape)
                                .background(
                                    Brush.radialGradient(
                                        colors = listOf(
                                            Color(0xFFFFAB91).copy(alpha = 0.35f),
                                            Color(0xFFFF5722).copy(alpha = 0.15f),
                                            Color.Transparent
                                        )
                                    )
                                )
                                .border(2.dp, Color(0xFFFF5722).copy(alpha = 0.5f), CircleShape),
                            contentAlignment = Alignment.Center
                        ) {
                            AnimatedStreakFlame(
                                size = 58.dp,
                                isBlazing = streakDays > 0,
                                showEmbers = true
                            )
                        }

                        // Jumlah Streak
                        Text(
                            text = "$streakDays Hari",
                            fontSize = 32.sp,
                            fontWeight = FontWeight.Black,
                            color = palette.textPrimary
                        )

                        // Subtitle Motivasi
                        val streakStatusText = when {
                            streakDays == 0 -> "Mulai latihan hari ini untuk menyalakan apimu!"
                            streakDays == 1 -> "Hari pertama tercatat! Jaga konsistensimu besok."
                            streakDays in 2..6 -> "Bagus sekali! Api belajarmu semakin berkobar."
                            streakDays in 7..29 -> "Hebat! Kamu sudah belajar rutin selama seminggu lebih."
                            else -> "Luar biasa! Disiplin master sejati yang tak tergoyahkan."
                        }

                        Text(
                            text = streakStatusText,
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Medium,
                            color = palette.textSecondary,
                            textAlign = androidx.compose.ui.text.style.TextAlign.Center,
                            modifier = Modifier.padding(horizontal = 12.dp)
                        )

                        Spacer(modifier = Modifier.height(4.dp))

                        // Tanggal Hari Ini
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                            modifier = Modifier
                                .clip(RoundedCornerShape(12.dp))
                                .background(palette.surfaceVariant)
                                .padding(horizontal = 12.dp, vertical = 6.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Default.Schedule,
                                contentDescription = "Hari Ini",
                                tint = palette.textSecondary,
                                modifier = Modifier.size(14.dp)
                            )
                            Text(
                                text = todayDateFormatted,
                                fontSize = 12.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = palette.textSecondary
                            )
                        }
                    }
                }
            }

            // KARTU 7 HARI TERAKHIR
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .entrance(EntranceAnimation.SLIDE_IN_UP, delayMillis = 60),
                shape = RoundedCornerShape(20.dp),
                colors = CardDefaults.cardColors(containerColor = palette.surface),
                border = BorderStroke(1.dp, palette.outline)
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(18.dp),
                    verticalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "7 Hari Terakhir",
                            fontSize = 15.sp,
                            fontWeight = FontWeight.Bold,
                            color = palette.textPrimary
                        )
                        Text(
                            text = if (isGoalReached) "Target Hari Ini Selesai" else "Target Sedang Berjalan",
                            fontSize = 12.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = if (isGoalReached) palette.masteryMastered else palette.textSecondary
                        )
                    }

                    // Baris 7 Kolom Hari
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        weekDays.forEachIndexed { index, dayInfo ->
                            DayStreakPill(
                                info = dayInfo,
                                palette = palette,
                                modifier = Modifier.entrance(
                                    EntranceAnimation.BOUNCE_IN_UP,
                                    durationMillis = 300,
                                    delayMillis = 80 + index * 30
                                )
                            )
                        }
                    }

                    // Indikator Target Hari Ini
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(12.dp))
                            .background(palette.surfaceVariant)
                            .padding(12.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Adjust,
                                    contentDescription = "Target",
                                    tint = if (isGoalReached) palette.masteryMastered else palette.primary,
                                    modifier = Modifier.size(16.dp)
                                )
                                Text(
                                    text = "Target Hari Ini: $todayAnswered / $dailyGoal Soal",
                                    fontSize = 13.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = palette.textPrimary
                                )
                            }
                            Text(
                                text = "${(progressFraction * 100).toInt()}%",
                                fontSize = 12.sp,
                                fontWeight = FontWeight.ExtraBold,
                                color = if (isGoalReached) palette.masteryMastered else palette.primary
                            )
                        }

                        LinearProgressIndicator(
                            progress = { progressFraction },
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(8.dp)
                                .clip(RoundedCornerShape(4.dp)),
                            color = if (isGoalReached) palette.masteryMastered else palette.primary,
                            trackColor = palette.outline.copy(alpha = 0.3f),
                        )
                    }
                }
            }

            // KARTU ATURAN & EDUKASI STREAK
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .entrance(EntranceAnimation.SLIDE_IN_UP, delayMillis = 120),
                shape = RoundedCornerShape(20.dp),
                colors = CardDefaults.cardColors(containerColor = palette.surface),
                border = BorderStroke(1.dp, palette.outline)
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(18.dp),
                    verticalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    Text(
                        text = "Cara Kerja Streak Belajar",
                        fontSize = 15.sp,
                        fontWeight = FontWeight.Bold,
                        color = palette.textPrimary
                    )

                    StreakRuleItem(
                        icon = Icons.Default.Whatshot,
                        iconTint = Color(0xFFFF5722),
                        title = "Nyalakan Api Setiap Hari",
                        description = "Cukup jawab soal kuis minimal 1 kali setiap hari sebelum tengah malam untuk menjaga streak tetap aktif.",
                        palette = palette
                    )

                    StreakRuleItem(
                        icon = Icons.Default.Security,
                        iconTint = Color(0xFF29B6F6),
                        title = "Anti Reset di Hari Aktif",
                        description = "Jika kamu belajar berturut-turut, angka streak akan terus bertambah dan membuka lencana prestasi spesial.",
                        palette = palette
                    )

                    StreakRuleItem(
                        icon = Icons.Default.Lightbulb,
                        iconTint = Color(0xFFFFB300),
                        title = "Bonus Konsistensi",
                        description = "Menjaga streak melatih ingatan jangka panjangmu (spaced repetition) agar materi kanji dan kosakata melekat kuat.",
                        palette = palette
                    )
                }
            }

            Spacer(modifier = Modifier.height(16.dp))
        }
    }
}

private data class DayStreakInfo(
    val dayName: String,
    val dateNum: String,
    val isToday: Boolean,
    val isActive: Boolean,
    val isGoalCompleted: Boolean
)

@Composable
private fun DayStreakPill(
    info: DayStreakInfo,
    palette: com.obenkyou.pro.ui.theme.ObenkyouThemePalette,
    modifier: Modifier = Modifier
) {
    val pillBorder = when {
        info.isToday -> BorderStroke(1.5.dp, palette.primary)
        info.isActive -> BorderStroke(1.dp, Color(0xFFFF5722).copy(alpha = 0.5f))
        else -> BorderStroke(1.dp, palette.outline)
    }

    val pillBackground = when {
        info.isToday -> palette.primary.copy(alpha = 0.08f)
        info.isGoalCompleted -> palette.masteryMastered.copy(alpha = 0.1f)
        info.isActive -> Color(0xFFFF5722).copy(alpha = 0.08f)
        else -> palette.surfaceVariant
    }

    Column(
        modifier = modifier,
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(4.dp)
    ) {
        Text(
            text = info.dayName,
            fontSize = 11.sp,
            fontWeight = if (info.isToday) FontWeight.Bold else FontWeight.Medium,
            color = if (info.isToday) palette.primary else palette.textSecondary
        )

        Box(
            modifier = Modifier
                .size(40.dp)
                .clip(RoundedCornerShape(12.dp))
                .background(pillBackground)
                .border(pillBorder, RoundedCornerShape(12.dp)),
            contentAlignment = Alignment.Center
        ) {
            when {
                info.isGoalCompleted -> {
                    Icon(
                        imageVector = Icons.Default.CheckCircle,
                        contentDescription = "Selesai",
                        tint = palette.masteryMastered,
                        modifier = Modifier.size(20.dp)
                    )
                }
                info.isActive -> {
                    AnimatedStreakFlame(
                        size = 20.dp,
                        isBlazing = true
                    )
                }
                else -> {
                    Text(
                        text = info.dateNum,
                        fontSize = 13.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = palette.textSecondary.copy(alpha = 0.6f)
                    )
                }
            }
        }
    }
}

@Composable
private fun StreakRuleItem(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    iconTint: Color,
    title: String,
    description: String,
    palette: com.obenkyou.pro.ui.theme.ObenkyouThemePalette
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(12.dp),
        verticalAlignment = Alignment.Top
    ) {
        Box(
            modifier = Modifier
                .size(36.dp)
                .clip(CircleShape)
                .background(iconTint.copy(alpha = 0.12f)),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = iconTint,
                modifier = Modifier.size(18.dp)
            )
        }

        Column(
            modifier = Modifier.weight(1f),
            verticalArrangement = Arrangement.spacedBy(2.dp)
        ) {
            Text(
                text = title,
                fontSize = 13.sp,
                fontWeight = FontWeight.Bold,
                color = palette.textPrimary
            )
            Text(
                text = description,
                fontSize = 12.sp,
                color = palette.textSecondary,
                lineHeight = 16.sp
            )
        }
    }
}
