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
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.DeleteSweep
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.WarningAmber
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.obenkyou.pro.data.HistoryEntry
import com.obenkyou.pro.data.HistoryStore
import com.obenkyou.pro.ui.components.bounceClick
import com.obenkyou.pro.ui.theme.LocalObenkyouPalette
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import java.util.Locale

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
 * Menghapus riwayat di sini hanya membuang catatannya; bobot statistik & warna penguasaan
 * (Room `user_stats`) tidak tersentuh.
 */
@OptIn(ExperimentalMaterial3Api::class, ExperimentalFoundationApi::class)
@Composable
fun HistoryScreen(
    onBack: () -> Unit,
    onOpenItem: (HistoryEntry) -> Unit
) {
    val context = LocalContext.current
    val palette = LocalObenkyouPalette.current
    var entries by remember { mutableStateOf(HistoryStore.getAll(context)) }
    var showClearDialog by remember { mutableStateOf(false) }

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
                actions = {
                    if (entries.isNotEmpty()) {
                        IconButton(onClick = { showClearDialog = true }) {
                            Icon(
                                imageVector = Icons.Filled.DeleteSweep,
                                contentDescription = "Hapus semua riwayat",
                                tint = palette.primary
                            )
                        }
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
            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(paddingValues),
                contentPadding = PaddingValues(vertical = 14.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                item(key = "history-caption") { HistoryCaption() }

                dayGroups.forEach { group ->
                    stickyHeader(key = "day-${group.label}") { DayHeader(group) }

                    items(
                        items = group.entries,
                        key = { "${it.timestamp}-${it.itemId}-${it.category}" }
                    ) { entry ->
                        HistoryRow(
                            entry = entry,
                            onClick = { onOpenItem(entry) },
                            onDelete = { entries = HistoryStore.remove(context, entry) }
                        )
                    }
                }
            }
        }
    }

    if (showClearDialog) {
        ClearHistoryDialog(
            count = entries.size,
            onConfirm = {
                HistoryStore.clear(context)
                entries = emptyList()
                showClearDialog = false
            },
            onCancel = { showClearDialog = false }
        )
    }
}

/** Penjelasan singkat fungsi riwayat, sekaligus menegaskan apa yang ikut / tidak ikut terhapus. */
@Composable
private fun HistoryCaption() {
    val palette = LocalObenkyouPalette.current

    Row(
        modifier = Modifier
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
            text = "Catatan soal yang sudah kamu jawab, dikelompokkan per hari. Ketuk untuk membuka materinya. " +
                "Menghapus riwayat tidak menghapus progres penguasaan (bobot & warna dot).",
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
    onClick: () -> Unit,
    onDelete: () -> Unit
) {
    val palette = LocalObenkyouPalette.current
    val accent = if (entry.correct) palette.masteryMastered else palette.masteryHard

    Card(
        modifier = Modifier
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
                onClick = onDelete,
                modifier = Modifier.size(34.dp)
            ) {
                Icon(
                    imageVector = Icons.Filled.Delete,
                    contentDescription = "Hapus entri ini",
                    tint = palette.textSecondary,
                    modifier = Modifier.size(16.dp)
                )
            }
        }
    }
}

/** Konfirmasi sebelum menghapus seluruh riwayat — sebelumnya satu ketuk langsung menghapus semua. */
@Composable
private fun ClearHistoryDialog(
    count: Int,
    onConfirm: () -> Unit,
    onCancel: () -> Unit
) {
    val palette = LocalObenkyouPalette.current

    AlertDialog(
        onDismissRequest = onCancel,
        containerColor = palette.surface,
        shape = RoundedCornerShape(20.dp),
        icon = {
            Icon(
                imageVector = Icons.Filled.WarningAmber,
                contentDescription = null,
                tint = palette.masteryReview
            )
        },
        title = {
            Text(
                text = "Hapus Semua Riwayat?",
                fontWeight = FontWeight.Bold,
                fontSize = 18.sp,
                color = palette.textPrimary
            )
        },
        text = {
            Column {
                Text(
                    text = "$count entri riwayat soal akan dihapus dan tidak bisa dikembalikan.",
                    fontSize = 13.sp,
                    lineHeight = 18.sp,
                    color = palette.textSecondary
                )
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    text = "Progres penguasaan, XP, dan streak harian tetap aman — hanya catatan riwayatnya yang hilang.",
                    fontSize = 12.sp,
                    lineHeight = 16.sp,
                    color = palette.textSecondary
                )
            }
        },
        confirmButton = {
            Button(
                onClick = onConfirm,
                shape = RoundedCornerShape(12.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = palette.danger,
                    contentColor = Color.White
                )
            ) {
                Icon(
                    imageVector = Icons.Filled.DeleteSweep,
                    contentDescription = null,
                    modifier = Modifier.size(16.dp)
                )
                Spacer(modifier = Modifier.width(6.dp))
                Text("Hapus Semua", fontWeight = FontWeight.Bold, fontSize = 13.sp)
            }
        },
        dismissButton = {
            TextButton(onClick = onCancel) {
                Text(
                    text = "Batal",
                    fontWeight = FontWeight.Bold,
                    fontSize = 13.sp,
                    color = palette.textSecondary
                )
            }
        }
    )
}
