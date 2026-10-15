package com.obenkyou.pro.domain.engine

object MasteryColorMapper {

    fun getLabelForWeight(weight: Int, hasTested: Boolean = (weight != 100)): String {
        if (!hasTested) return "Belum Diuji"
        return when {
            weight < 20 -> "Sudah Mahir (Mastered)"
            weight < 50 -> "Cukup Lancar"
            weight < 80 -> "Sedang Belajar"
            else -> "Sulit / Pernah Salah"
        }
    }

    data class MasteryCounts(
        val unseenCount: Int = 0,
        val hardCount: Int = 0,
        val reviewCount: Int = 0,
        val goodCount: Int = 0,
        val masteredCount: Int = 0,
        val totalCount: Int = 0,
        val continuousMasterySum: Float = 0f
    ) {
        /**
         * Persentase penguasaan progresif kontinu (Smooth Dynamic Mastery Percentage).
         * Dihitung secara proporsional dari peluruhan bobot nyata setiap item (0% - 100%).
         * Menghasilkan pergerakan persentase yang halus, mulus, dan real-time di UI.
         */
        val progressPercentage: Int
            get() {
                if (totalCount <= 0) return 0
                if (continuousMasterySum > 0f) {
                    val p = continuousMasterySum / totalCount
                    return if (p in 0.0001f..1f && (masteredCount + goodCount + reviewCount) > 0) {
                        1
                    } else {
                        p.toInt().coerceIn(0, 100)
                    }
                }
                val score = (masteredCount * 100) + (goodCount * 70) + (reviewCount * 40) + (hardCount * 15)
                return (score / totalCount).coerceIn(0, 100)
            }

        val progressFloat: Float
            get() = if (totalCount <= 0) 0f else (continuousMasterySum / totalCount).coerceIn(0f, 100f)

        val progressFormatted: String
            get() {
                if (totalCount <= 0) return "0%"
                val p = progressFloat
                return when {
                    p <= 0f -> "0%"
                    p < 1f -> String.format(java.util.Locale.US, "%.1f%%", p)
                    else -> "${kotlin.math.round(p).toInt()}%"
                }
            }

        val activeLearningCount: Int
            get() = masteredCount + goodCount + reviewCount + hardCount
    }

    fun calculateDistribution(weights: List<Int>): MasteryCounts {
        var unseen = 0
        var hard = 0
        var review = 0
        var good = 0
        var mastered = 0
        var continuousSum = 0f

        weights.forEach { w ->
            val itemMastery = (100f - w.coerceIn(0, 100)).coerceAtLeast(0f)
            continuousSum += itemMastery

            when {
                w < 20 -> mastered++
                w < 50 -> good++
                w < 80 -> review++
                else -> hard++
            }
        }
        return MasteryCounts(
            unseenCount = unseen,
            hardCount = hard,
            reviewCount = review,
            goodCount = good,
            masteredCount = mastered,
            totalCount = weights.size,
            continuousMasterySum = continuousSum
        )
    }

    /**
     * Sama seperti [calculateDistribution], tapi `totalCount` diambil dari jumlah item
     * sebenarnya di DB. Item yang belum pernah diuji dihitung sebagai "unseen".
     */
    fun calculateDistribution(weights: List<Int>, totalItems: Int): MasteryCounts {
        val base = calculateDistribution(weights)
        val total = maxOf(totalItems, weights.size)
        val extraUnseen = (total - weights.size).coerceAtLeast(0)
        return base.copy(
            unseenCount = base.unseenCount + extraUnseen,
            totalCount = total,
            continuousMasterySum = base.continuousMasterySum
        )
    }

    /**
     * Menghitung distribusi penguasaan secara akurat untuk kumpulan item spesifik
     * (misal: semua kanji di JLPT N5 atau Grade 1).
     */
    fun calculateItemDistribution(
        itemKeys: List<String>,
        statsMap: Map<String, Int>
    ): MasteryCounts {
        var unseen = 0
        var hard = 0
        var review = 0
        var good = 0
        var mastered = 0
        var continuousSum = 0f

        itemKeys.forEach { key ->
            val weight = statsMap[key]
            if (weight == null) {
                unseen++
            } else {
                // Tiap item berkontribusi proporsional terhadap penguasaan (100 - weight)
                val itemMastery = (100f - weight.coerceIn(0, 100)).coerceAtLeast(0f)
                continuousSum += itemMastery

                when {
                    weight < 20 -> mastered++
                    weight < 50 -> good++
                    weight < 80 -> review++
                    else -> hard++
                }
            }
        }

        return MasteryCounts(
            unseenCount = unseen,
            hardCount = hard,
            reviewCount = review,
            goodCount = good,
            masteredCount = mastered,
            totalCount = itemKeys.size,
            continuousMasterySum = continuousSum
        )
    }
}
