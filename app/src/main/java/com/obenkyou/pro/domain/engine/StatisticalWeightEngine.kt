package com.obenkyou.pro.domain.engine

import kotlin.math.max
import kotlin.math.min
import kotlin.random.Random

object StatisticalWeightEngine {

    const val INITIAL_WEIGHT = 100
    const val MIN_WEIGHT = 0
    const val MAX_WEIGHT = 150
    const val CORRECT_DECREMENT = 20
    const val WRONG_INCREMENT = 25

    /**
     * Menghitung peluruhan bobot statistik secara persentase dinamis (Exponential Decay).
     * Bukan nilai statis/hardcoded, melainkan meluruh proporsional terhadap bobot saat ini
     * dan rasio konsistensi belajar pengguna.
     *
     * @param currentWeight Bobot saat ini (0 - 150)
     * @param correctCount Jumlah jawaban benar sebelumnya
     * @param wrongCount Jumlah jawaban salah sebelumnya
     */
    fun calculateCorrectWeight(
        currentWeight: Int,
        correctCount: Int = 0,
        wrongCount: Int = 0
    ): Int {
        val totalAttempts = correctCount + wrongCount
        val accuracyRatio = if (totalAttempts > 0) correctCount.toFloat() / totalAttempts else 0.5f

        // Peluruhan persentase dinamis: 30% - 45% dari bobot saat ini
        val decayRate = (0.30f + (accuracyRatio * 0.15f)).coerceIn(0.30f, 0.45f)
        val reduction = max(15, (currentWeight * decayRate).toInt())

        return max(MIN_WEIGHT, currentWeight - reduction)
    }

    /** Overload kompatibilitas untuk panggilan sederhana */
    fun calculateCorrectWeight(currentWeight: Int, isFirstTest: Boolean): Int {
        return calculateCorrectWeight(currentWeight, if (isFirstTest) 0 else 1, 0)
    }

    /**
     * Menghitung penambahan bobot secara proporsional saat salah (Adaptive Error Penalty).
     * Menggunakan persentase jarak ke bobot maksimum, mempertimbangkan tingkat kesalahan historis.
     *
     * @param currentWeight Bobot saat ini (0 - 150)
     * @param correctCount Jumlah jawaban benar sebelumnya
     * @param wrongCount Jumlah jawaban salah sebelumnya
     */
    fun calculateWrongWeight(
        currentWeight: Int,
        correctCount: Int = 0,
        wrongCount: Int = 0
    ): Int {
        val totalAttempts = correctCount + wrongCount
        val errorRatio = if (totalAttempts > 0) (wrongCount + 1).toFloat() / (totalAttempts + 1) else 0.5f
        val penaltyRate = (0.35f + (errorRatio * 0.25f)).coerceIn(0.35f, 0.60f)

        val gapToMax = MAX_WEIGHT - currentWeight
        val increment = max(20, (gapToMax * penaltyRate).toInt())

        return min(MAX_WEIGHT, currentWeight + increment)
    }

    /**
     * Memilih item secara acak menggunakan metode Weighted Random Selection (Roulette Wheel).
     * Item dengan bobot lebih tinggi (belum hafal / sering salah) memiliki probabilitas
     * terpilih yang jauh lebih besar.
     */
    fun <T> selectWeightedItem(items: List<T>, weightProvider: (T) -> Int): T? {
        if (items.isEmpty()) return null
        if (items.size == 1) return items.first()

        // Pastikan setiap item memiliki minimal bobot 1 agar tetap ada peluang kecil untuk review
        val weights = items.map { max(1, weightProvider(it)) }
        val totalWeight = weights.sum()

        var randomValue = Random.nextInt(totalWeight)
        for (i in items.indices) {
            randomValue -= weights[i]
            if (randomValue < 0) {
                return items[i]
            }
        }
        return items.first()
    }

    /**
     * Mengambil [count] item unik dari [items] menggunakan pembobotan statistik tanpa pengembalian (sampling without replacement).
     */
    fun <T> sampleWeightedItems(items: List<T>, count: Int, weightProvider: (T) -> Int): List<T> {
        if (items.isEmpty() || count <= 0) return emptyList()
        val pool = items.toMutableList()
        val targetSize = minOf(count, pool.size)
        val result = ArrayList<T>(targetSize)
        while (result.size < targetSize && pool.isNotEmpty()) {
            val selected = selectWeightedItem(pool, weightProvider) ?: pool.first()
            result.add(selected)
            pool.remove(selected)
        }
        return result
    }

    /**
     * Menghasilkan kumpulan pilihan ganda dengan 1 jawaban benar dan N opsi pengecoh (distractors).
     */
    fun <T> generateChoices(
        correctItem: T,
        pool: List<T>,
        totalChoices: Int = 6,
        idProvider: (T) -> Any
    ): List<T> {
        val distractors = pool.filter { idProvider(it) != idProvider(correctItem) }
            .shuffled()
            .take(totalChoices - 1)
        val all = (distractors + correctItem).shuffled()
        return all
    }
}
