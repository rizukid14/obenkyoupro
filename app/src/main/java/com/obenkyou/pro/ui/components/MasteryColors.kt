package com.obenkyou.pro.ui.components

import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import com.obenkyou.pro.ui.theme.LocalObenkyouPalette

/**
 * Warna indikator penguasaan yang mengikuti tema aktif.
 *
 * Menggantikan `MasteryColorMapper.getColorForWeight` yang mengembalikan warna hardcoded
 * (selalu palet Washi) sehingga indikator dot/label tidak berubah saat user mengganti tema.
 * Ambang batas disamakan dengan [ColoredDot]: <20 mahir, <50 lancar, <80 review, sisanya sulit.
 */
@Composable
fun masteryColorForWeight(
    weight: Int,
    hasTested: Boolean = (weight != 100)
): Color {
    val palette = LocalObenkyouPalette.current
    return when {
        !hasTested -> palette.masteryEmpty
        weight < 20 -> palette.masteryMastered
        weight < 50 -> palette.masteryGood
        weight < 80 -> palette.masteryReview
        else -> palette.masteryHard
    }
}
