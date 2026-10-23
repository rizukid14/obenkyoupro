package com.obenkyou.pro.ui.history

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.RestartAlt
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.obenkyou.pro.ObenkyouApp
import com.obenkyou.pro.data.HistoryEntry
import com.obenkyou.pro.data.HistoryStore
import com.obenkyou.pro.ui.animations.EntranceAnimation
import com.obenkyou.pro.ui.animations.entrance
import com.obenkyou.pro.ui.components.ConfirmActionDialog
import com.obenkyou.pro.ui.components.bounceClick
import com.obenkyou.pro.ui.theme.LocalObenkyouPalette
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import java.util.Locale
import kotlinx.coroutines.launch

/** Satu kelompok hari pada riwayat soal. */
private data class DayGroup(val label: String, val entries: List<HistoryEntry>)

private val TIME_FORMATTER: DateTimeFormatter = DateTimeFormatter.ofPattern("HH:mm")
private val DAY_FORMATTER: DateTimeFormatter =
    DateTimeFormatter.ofPattern("EEEE, d MMMM yyyy", Locale("id", "ID"))

/**
 * Kelompokkan riwayat per hari jawab, terbaru lebih dulu. Daftar rata ratusan entri sulit
 * dibaca, jadi tiap hari diberi header ("Hari Ini", "Kemarin", atau tanggalnya) sekaligus
 * ringkasan jumlah soal & yang benar pada hari itu.
 */
private fun groupByDay(entries: List<HistoryEntry>): List<DayGroup> {
    val zone = ZoneId.systemDefault()
    val today = LocalDate.now(zone)

    return entries
        .groupBy { Instant.ofEpochMilli(it.timestamp).atZone(zone).toLocalDate() }
        .toSortedMap(compareByDescending<LocalDate> { it })
        .map { (date, dayEntries) ->
            val label = when (date) {
                today -> "Hari Ini"
                today.minusDays(1) -> "Kemarin"
                else -> date.format(DAY_FORMATTER)
            }
            DayGroup(label = label, entries = dayEntries)
        }
}

private fun formatTime(timestamp: Long): String =
    Instant.ofEpochMilli(timestamp).atZone(ZoneId.systemDefault()).format(TIME_FORMATTER)

/**
 * Riwayat soal lintas sesi: kanji/kata yang pernah dijadikan soal, hasilnya, jam jawabnya,
 * serta jawaban benar (dan pilihan user bila salah). Dikelompokkan per hari.
 *
 * Baris riwayat tidak dihapus begitu saja: ada aksi "Reset item ini" yang sekaligus
 * menghapus progres penguasaan item tersebut, supaya riwayat dan progres tidak saling
 * bertentangan. Reset massal (per modul / semua) ada di layar Pengaturan.
 */
@OptIn(ExperimentalMaterial3Api::class, ExperimentalFoundationApi::class)
@Composable
fun HistoryScreen(
    onBack: () -> Unit,
    onOpenItem: (HistoryEntry) -> Unit
) {
    val context = LocalContext.current
    val palette = LocalObenkyouPalette.current
    val scope = rememberCoroutineScope()
    var entries by remember { mutableStateOf(HistoryStore.getAll(context)) }
    var pendingReset by remember { mutableStateOf<HistoryEntry?>(null) }

    val dayGroups = remember(entries) { groupByDay(entries) }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Column {
                        Text("Riwayat Soal", fontWeight = FontWeight.Bold, color = palette.textPrimary)
                        if (entries.isNotEmpty()) {
                            Text(
                                text = "${entries.size} soal terjawab terakhir",
                                fontSize = 11.sp,
                                color = palette.textSecondary
                            )
                        }
                    }
                },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back", tint = palette.textPrimary)
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = palette.background)
            )
        },
        containerColor = palette.background
    ) { paddingValues ->
        if (entries.isEmpty()) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(paddingValues),
                contentAlignment = Alignment.Center
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text("Belum ada riwayat soal.", color = palette.textSecondary, fontSize = 13.sp)
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = "Riwayat terisi otomatis setelah kamu menyelesaikan satu sesi tes.",
                        color = palette.textSecondary,
                        fontSize = 11.sp
                    )
                }
            }
        } else {
            val animatedHistory = remember { mutableSetOf<Long>() }

            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(paddingValues),
                contentPadding = PaddingValues(vertical = 14.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                item(key = "history-caption") {
                    HistoryCaption(
                        modifier = Modifier.entrance(EntranceAnimation.FADE_IN_DOWN, durationMillis = 280)
                    )
                }

                dayGroups.forEach { group ->
                    stickyHeader(key = "day-${group.label}") { DayHeader(group) }

                    items(
                        items = group.entries,
                        key = { "${it.timestamp}-${it.itemId}-${it.category}" }
                    ) { entry ->
                        HistoryRow(
                            entry = entry,
                            modifier = Modifier.entrance(
                                EntranceAnimation.FADE_IN_UP,
                                durationMillis = 200,
                                enabled = remember(entry.timestamp) { animatedHistory.add(entry.timestamp) }
                            ),
                            onClick = { onOpenItem(entry) },
                            onReset = { pendingReset = entry }
                        )
                    }
                }
            }
        }
    }

    pendingReset?.let { entry ->
        ConfirmActionDialog(
            title = "Reset item ini?",
            message = "Progres penguasaan dan seluruh entri riwayat untuk '${entry.displayName}' akan dihapus, " +
                "sehingga item kembali ke status Belum Diuji. Reset massal (per modul atau semua modul) ada di Pengaturan.",
            confirmLabel = "Reset",
            onConfirm = {
                pendingReset = null
                scope.launch {
                    ObenkyouApp.instance.database.resetItemMastery(entry.category, entry.itemId)
                    entries = HistoryStore.removeItems(context, entry.category, entry.itemId)
                }
            },
            onDismiss = { pendingReset = null }
        )
    }
}

/** Penjelasan singkat fungsi riwayat, sekaligus menegaskan apa yang ikut / tidak ikut terhapus. */
@Composable
private fun HistoryCaption(modifier: Modifier = Modifier) {
    val palette = LocalObenkyouPalette.current

    Row(
        modifier = modifier
            .padding(horizontal = 14.dp)
            .fillMaxWidth()
            .clip(RoundedCornerShape(10.dp))
            .background(palette.surfaceVariant)
            .padding(10.dp),
        verticalAlignment = Alignment.Top
    ) {
        Icon(
            imageVector = Icons.Filled.Info,
            contentDescription = null,
            tint = palette.primary,
            modifier = Modifier.size(15.dp)
        )
        Spacer(modifier = Modifier.width(6.dp))
        Text(
            text = "Catatan soal yang sudah kamu jawab, dikelompokkan per hari. Ketuk barisnya untuk membuka " +
                "materinya, atau ikon reset untuk mengulang item itu dari nol. Reset massal ada di Pengaturan.",
            fontSize = 11.sp,
            lineHeight = 15.sp,
            color = palette.textSecondary
        )
    }
}

@Composable
private fun DayHeader(group: DayGroup) {
    val palette = LocalObenkyouPalette.current
    val correctCount = group.entries.count { it.correct }

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .background(palette.background)
            .padding(horizontal = 14.dp, vertical = 6.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = group.label,
            fontSize = 13.sp,
            fontWeight = FontWeight.Bold,
            color = palette.textPrimary
        )
        Text(
            text = "${group.entries.size} soal • $correctCount benar",
            fontSize = 11.sp,
            color = palette.textSecondary
        )
    }
}

@Composable
private fun HistoryRow(
    entry: HistoryEntry,
    modifier: Modifier = Modifier,
    onClick: () -> Unit,
    onReset: () -> Unit
) {
    val palette = LocalObenkyouPalette.current
    val accent = if (entry.correct) palette.masteryMastered else palette.masteryHard

    Card(
        modifier = modifier
            .padding(horizontal = 14.dp)
            .fillMaxWidth()
            .bounceClick(onClick = onClick),
        shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.cardColors(containerColor = palette.surface),
        border = BorderStroke(1.dp, palette.outline)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(start = 12.dp, top = 12.dp, bottom = 12.dp, end = 4.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(46.dp)
                    .clip(RoundedCornerShape(8.dp))
                    .background(palette.surfaceVariant),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = entry.displayName,
                    fontSize = if (entry.displayName.length <= 2) 22.sp else 15.sp,
                    fontWeight = FontWeight.Bold,
                    color = palette.textPrimary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }

            Spacer(modifier = Modifier.width(12.dp))

            Column(modifier = Modifier.weight(1f)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = if (entry.correct) Icons.Filled.CheckCircle else Icons.Filled.Close,
                        contentDescription = null,
                        tint = accent,
                        modifier = Modifier.size(14.dp)
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(
                        text = if (entry.correct) "Benar" else "Salah",
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold,
                        color = accent
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(entry.category, fontSize = 10.sp, color = palette.textSecondary)
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(formatTime(entry.timestamp), fontSize = 10.sp, color = palette.textSecondary)
                }

                Spacer(modifier = Modifier.height(3.dp))

                if (entry.correctAnswer.isNotBlank()) {
                    Text(
                        text = if (entry.correct) "Jawaban: ${entry.correctAnswer}" else "Jawaban benar: ${entry.correctAnswer}",
                        fontSize = 12.sp,
                        color = palette.textPrimary,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis
                    )
                }
                if (!entry.correct && !entry.selectedAnswer.isNullOrBlank()) {
                    Text(
                        text = "Pilihanmu: ${entry.selectedAnswer}",
                        fontSize = 11.sp,
                        color = palette.textSecondary,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }

            IconButton(
                onClick = onReset,
                modifier = Modifier.size(34.dp)
            ) {
                Icon(
                    imageVector = Icons.Filled.RestartAlt,
                    contentDescription = "Reset item ini",
                    tint = palette.textSecondary,
                    modifier = Modifier.size(16.dp)
                )
            }
        }
    }
}
