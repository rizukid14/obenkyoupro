package com.obenkyou.pro.ui.settings

import android.widget.Toast
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.obenkyou.pro.ObenkyouApp
import com.obenkyou.pro.data.HistoryStore
import com.obenkyou.pro.ui.components.ConfirmActionDialog
import com.obenkyou.pro.ui.theme.LocalObenkyouPalette
import kotlinx.coroutines.launch

/** Satu target reset progres per modul. */
private data class ResetTarget(val label: String, val category: String)

/** Dialog konfirmasi yang sedang menunggu persetujuan pengguna. */
private data class PendingReset(
    val title: String,
    val message: String,
    val confirmLabel: String,
    val action: suspend () -> Unit
)

/**
 * Bagian "Reset Progres & Riwayat" pada layar Pengaturan.
 *
 * Semua aksi destruktif massal dikumpulkan di sini (per modul, semua modul, dan bersihkan
 * riwayat) dan selalu lewat dialog konfirmasi yang menyebutkan berapa item yang terpengaruh.
 * Reset SATU item tetap berada di halaman detail item masing-masing, karena itu aksi
 * kontekstual — bukan aksi massal.
 */
@Composable
fun ResetProgressSection(modifier: Modifier = Modifier) {
    val context = LocalContext.current
    val palette = LocalObenkyouPalette.current
    val scope = rememberCoroutineScope()
    val database = ObenkyouApp.instance.database

    var pending by remember { mutableStateOf<PendingReset?>(null) }

    val targets = remember {
        listOf(
            ResetTarget("Kanji", "KANJI"),
            ResetTarget("Kosakata", "VOCAB"),
            ResetTarget("Kana (Hiragana & Katakana)", "KANA"),
            ResetTarget("Angka & Counter", "NUMBER"),
            ResetTarget("Partikel", "PARTICLE"),
            ResetTarget("Grammar", "GRAMMAR")
        )
    }

    Card(
        modifier = modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = palette.surface),
        shape = RoundedCornerShape(16.dp),
        border = BorderStroke(1.dp, palette.outline)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text(
                text = "Reset Progres & Riwayat",
                fontWeight = FontWeight.Bold,
                fontSize = 16.sp,
                color = palette.textPrimary
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = "Semua aksi di bawah ini permanen dan selalu meminta konfirmasi. " +
                    "Reset progres sebuah modul sekaligus membersihkan riwayat soal modul itu, " +
                    "supaya progres yang sudah direset tidak kembali lagi.",
                fontSize = 12.sp,
                lineHeight = 16.sp,
                color = palette.textSecondary
            )
            Spacer(modifier = Modifier.height(12.dp))

            targets.forEach { target ->
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 2.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = target.label,
                        modifier = Modifier.weight(1f),
                        fontSize = 14.sp,
                        color = palette.textPrimary
                    )
                    OutlinedButton(
                        onClick = {
                            scope.launch {
                                val itemCount = database.userStatDao().getCountByCategory(target.category)
                                val historyCount = HistoryStore.getAll(context).count { it.category == target.category }

                                if (itemCount == 0 && historyCount == 0) {
                                    Toast.makeText(
                                        context,
                                        "Belum ada progres ${target.label} untuk direset",
                                        Toast.LENGTH_SHORT
                                    ).show()
                                    return@launch
                                }

                                pending = PendingReset(
                                    title = "Reset progres ${target.label}?",
                                    message = "$itemCount item akan dikembalikan ke status Belum Diuji (abu-abu) " +
                                        "dan $historyCount entri riwayat ${target.label} akan dihapus. " +
                                        "Tindakan ini tidak bisa dibatalkan.",
                                    confirmLabel = "Reset ${target.label}",
                                    action = {
                                        database.userStatDao().deleteByCategory(target.category)
                                        HistoryStore.removeCategory(context, target.category)
                                    }
                                )
                            }
                        },
                        shape = RoundedCornerShape(10.dp),
                        border = BorderStroke(1.dp, palette.outline)
                    ) {
                        Text(
                            text = "Reset",
                            fontSize = 12.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = palette.danger
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(10.dp))
            HorizontalDivider(color = palette.outline)
            Spacer(modifier = Modifier.height(12.dp))

            Button(
                onClick = {
                    scope.launch {
                        val itemCount = database.userStatDao().getCount()
                        val historyCount = HistoryStore.getAll(context).size

                        if (itemCount == 0 && historyCount == 0) {
                            Toast.makeText(context, "Belum ada progres untuk direset", Toast.LENGTH_SHORT).show()
                            return@launch
                        }

                        pending = PendingReset(
                            title = "Reset SEMUA progres?",
                            message = "$itemCount item dari semua modul akan dikembalikan ke status Belum Diuji, " +
                                "dan seluruh $historyCount entri riwayat akan dihapus. " +
                                "XP, level, dan streak harian tidak ikut terhapus.",
                            confirmLabel = "Reset Semua",
                            action = {
                                database.userStatDao().deleteAll()
                                HistoryStore.clear(context)
                            }
                        )
                    }
                },
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(12.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = palette.danger,
                    contentColor = Color.White
                )
            ) {
                Text("Reset Semua Progres", fontWeight = FontWeight.Bold, fontSize = 13.sp)
            }

            Spacer(modifier = Modifier.height(8.dp))

            OutlinedButton(
                onClick = {
                    scope.launch {
                        val historyCount = HistoryStore.getAll(context).size
                        if (historyCount == 0) {
                            Toast.makeText(context, "Riwayat soal masih kosong", Toast.LENGTH_SHORT).show()
                            return@launch
                        }

                        pending = PendingReset(
                            title = "Bersihkan riwayat soal?",
                            message = "Seluruh $historyCount entri riwayat akan dihapus. " +
                                "Progres penguasaan (bobot & warna dot) tidak terpengaruh.",
                            confirmLabel = "Bersihkan",
                            action = { HistoryStore.clear(context) }
                        )
                    }
                },
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(12.dp),
                border = BorderStroke(1.dp, palette.outline)
            ) {
                Text("Bersihkan Riwayat Soal", fontSize = 13.sp, color = palette.textPrimary)
            }
        }
    }

    pending?.let { request ->
        ConfirmActionDialog(
            title = request.title,
            message = request.message,
            confirmLabel = request.confirmLabel,
            onConfirm = {
                val action = request.action
                pending = null
                scope.launch { action() }
            },
            onDismiss = { pending = null }
        )
    }
}
