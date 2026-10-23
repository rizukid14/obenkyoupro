package com.obenkyou.pro.domain.engine

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.AutoStories
import androidx.compose.material.icons.filled.Bolt
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.Flare
import androidx.compose.material.icons.filled.LocalFireDepartment
import androidx.compose.material.icons.filled.MilitaryTech
import androidx.compose.material.icons.filled.School
import androidx.compose.material.icons.filled.Stars
import androidx.compose.material.icons.filled.WorkspacePremium
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import com.obenkyou.pro.ui.theme.ObenkyouThemePalette

/**
 * Tingkat kelangkaan (Rarity) Achievement: Common, Rare, Epic, Legendary.
 */
enum class AchievementRarity(val label: String) {
    COMMON("Common"),
    RARE("Rare"),
    EPIC("Epic"),
    LEGENDARY("Legendary");

    /**
     * Resolusi warna rarity menggunakan token palet resmi [ObenkyouThemePalette].
     */
    fun color(palette: ObenkyouThemePalette): Color = when (this) {
        COMMON -> palette.rarityCommon
        RARE -> palette.rarityRare
        EPIC -> palette.rarityEpic
        LEGENDARY -> palette.rarityLegendary
    }
}

/**
 * Model data pencapaian (Achievement) Obenkyou Pro.
 */
data class AchievementItem(
    val id: String,
    val title: String,
    val description: String,
    val rarity: AchievementRarity,
    val icon: ImageVector,
    val isUnlocked: Boolean,
    val currentProgress: Int,
    val maxProgress: Int
)

/**
 * Engine evaluasi pencapaian terpusat (Domain Layer).
 * Memisahkan logika bisnis dari UI recomposition.
 */
object AchievementEngine {

    /**
     * Evaluasi seluruh Achievement resmi lintas modul berdasarkan metrik user.
     */
    fun evaluateAchievements(
        xp: Int,
        streak: Int,
        todayAnswered: Int,
        dailyGoal: Int,
        masteredCount: Int,
        kanjiMastered: Int,
        totalAnswers: Int,
        vocabMastered: Int = 0,
        grammarMastered: Int = 0,
        particleMastered: Int = 0,
        kanaMastered: Int = 0,
        numberMastered: Int = 0,
        hasSpeedDemon: Boolean = false
    ): List<AchievementItem> {
        val safeDailyGoal = dailyGoal.coerceAtLeast(1)

        // Katalog achievement: semua item ditulis di sini, lalu diurutkan secara ordinal
        // (paling mungkin dicapai → paling sulit) lewat achievementOrder().
        val items = listOf(
            // COMMON TIERS
            AchievementItem(
                id = "first_step",
                title = "Langkah Pertama",
                description = "Selesaikan soal kuis pertama Anda",
                rarity = AchievementRarity.COMMON,
                icon = Icons.Default.School,
                isUnlocked = totalAnswers >= 1,
                currentProgress = totalAnswers.coerceAtMost(1),
                maxProgress = 1
            ),
            AchievementItem(
                id = "xp_1k",
                title = "Dojo Explorer",
                description = "Kumpulkan 1,000 Total XP",
                rarity = AchievementRarity.COMMON,
                icon = Icons.Default.AutoAwesome,
                isUnlocked = xp >= 1000,
                currentProgress = xp.coerceAtMost(1000),
                maxProgress = 1000
            ),
            AchievementItem(
                id = "streak_3",
                title = "Konsisten Belajar",
                description = "Pertahankan streak belajar selama 3 hari berturut-turut",
                rarity = AchievementRarity.COMMON,
                icon = Icons.Default.LocalFireDepartment,
                isUnlocked = streak >= 3,
                currentProgress = streak.coerceAtMost(3),
                maxProgress = 3
            ),
            AchievementItem(
                id = "daily_goal_1",
                title = "Fokus Pemula",
                description = "Capai target harian minimal 1 kali",
                rarity = AchievementRarity.COMMON,
                icon = Icons.Default.CheckCircle,
                isUnlocked = todayAnswered >= safeDailyGoal || totalAnswers >= 20,
                currentProgress = if (todayAnswered >= safeDailyGoal || totalAnswers >= 20) 1 else 0,
                maxProgress = 1
            ),

            // RARE TIERS
            AchievementItem(
                id = "kanji_10",
                title = "Kanji Initiate",
                description = "Kuasai 10 karakter Kanji ke tingkat Mahir (bobot < 20)",
                rarity = AchievementRarity.RARE,
                icon = Icons.Default.WorkspacePremium,
                isUnlocked = kanjiMastered >= 10,
                currentProgress = kanjiMastered.coerceAtMost(10),
                maxProgress = 10
            ),
            AchievementItem(
                id = "xp_15k",
                title = "Vocab Virtuoso",
                description = "Kumpulkan 15,000 Total XP",
                rarity = AchievementRarity.RARE,
                icon = Icons.Default.MilitaryTech,
                isUnlocked = xp >= 15000,
                currentProgress = xp.coerceAtMost(15000),
                maxProgress = 15000
            ),
            AchievementItem(
                id = "streak_7",
                title = "Streak Sepekan",
                description = "Pertahankan streak belajar selama 7 hari berturut-turut",
                rarity = AchievementRarity.RARE,
                icon = Icons.Default.LocalFireDepartment,
                isUnlocked = streak >= 7,
                currentProgress = streak.coerceAtMost(7),
                maxProgress = 7
            ),
            AchievementItem(
                id = "mastery_25",
                title = "Pondasi Kuat",
                description = "Kuasai 25 item materi ke tingkat Mahir",
                rarity = AchievementRarity.RARE,
                icon = Icons.Default.Stars,
                isUnlocked = masteredCount >= 25,
                currentProgress = masteredCount.coerceAtMost(25),
                maxProgress = 25
            ),

            // EPIC TIERS
            AchievementItem(
                id = "overachiever",
                title = "Overachiever",
                description = "Selesaikan soal 200% melampaui target harian dalam satu hari",
                rarity = AchievementRarity.EPIC,
                icon = Icons.Default.Flare,
                isUnlocked = todayAnswered >= safeDailyGoal * 2,
                currentProgress = todayAnswered.coerceAtMost(safeDailyGoal * 2),
                maxProgress = safeDailyGoal * 2
            ),
            AchievementItem(
                id = "xp_100k",
                title = "Dojo Champion",
                description = "Kumpulkan 100,000 Total XP",
                rarity = AchievementRarity.EPIC,
                icon = Icons.Default.EmojiEvents,
                isUnlocked = xp >= 100000,
                currentProgress = xp.coerceAtMost(100000),
                maxProgress = 100000
            ),
            AchievementItem(
                id = "mastery_100",
                title = "Mastery Guru",
                description = "Kuasai 100 materi belajar ke tingkat Mahir",
                rarity = AchievementRarity.EPIC,
                icon = Icons.Default.Stars,
                isUnlocked = masteredCount >= 100,
                currentProgress = masteredCount.coerceAtMost(100),
                maxProgress = 100
            ),

            // LEGENDARY TIERS
            AchievementItem(
                id = "xp_500k",
                title = "Legendary Sensei",
                description = "Kumpulkan 500,000 Total XP di seluruh modul",
                rarity = AchievementRarity.LEGENDARY,
                icon = Icons.Default.EmojiEvents,
                isUnlocked = xp >= 500000,
                currentProgress = xp.coerceAtMost(500000),
                maxProgress = 500000
            ),
            AchievementItem(
                id = "streak_30",
                title = "Dojo Master",
                description = "Disiplin baja: 30 hari streak belajar berturut-turut",
                rarity = AchievementRarity.LEGENDARY,
                icon = Icons.Default.LocalFireDepartment,
                isUnlocked = streak >= 30,
                currentProgress = streak.coerceAtMost(30),
                maxProgress = 30
            ),

            // --- Tambahan katalog (urutan tampil ditentukan achievementOrder) ---
            AchievementItem(
                id = "answers_10",
                title = "Pemanasan",
                description = "Selesaikan 10 soal kuis",
                rarity = AchievementRarity.COMMON,
                icon = Icons.Default.School,
                isUnlocked = totalAnswers >= 10,
                currentProgress = totalAnswers.coerceAtMost(10),
                maxProgress = 10
            ),
            AchievementItem(
                id = "xp_500",
                title = "Langkah Awal",
                description = "Kumpulkan 500 Total XP",
                rarity = AchievementRarity.COMMON,
                icon = Icons.Default.AutoAwesome,
                isUnlocked = xp >= 500,
                currentProgress = xp.coerceAtMost(500),
                maxProgress = 500
            ),
            AchievementItem(
                id = "answers_100",
                title = "Rajin Latihan",
                description = "Selesaikan 100 soal kuis",
                rarity = AchievementRarity.COMMON,
                icon = Icons.Default.MilitaryTech,
                isUnlocked = totalAnswers >= 100,
                currentProgress = totalAnswers.coerceAtMost(100),
                maxProgress = 100
            ),
            AchievementItem(
                id = "mastery_10",
                title = "Sepuluh Mahir",
                description = "Kuasai 10 item materi ke tingkat Mahir",
                rarity = AchievementRarity.COMMON,
                icon = Icons.Default.Stars,
                isUnlocked = masteredCount >= 10,
                currentProgress = masteredCount.coerceAtMost(10),
                maxProgress = 10
            ),
            AchievementItem(
                id = "answers_500",
                title = "Tekun Berlatih",
                description = "Selesaikan 500 soal kuis",
                rarity = AchievementRarity.RARE,
                icon = Icons.Default.MilitaryTech,
                isUnlocked = totalAnswers >= 500,
                currentProgress = totalAnswers.coerceAtMost(500),
                maxProgress = 500
            ),
            AchievementItem(
                id = "streak_14",
                title = "Dua Pekan Penuh",
                description = "Pertahankan streak belajar 14 hari berturut-turut",
                rarity = AchievementRarity.RARE,
                icon = Icons.Default.LocalFireDepartment,
                isUnlocked = streak >= 14,
                currentProgress = streak.coerceAtMost(14),
                maxProgress = 14
            ),
            AchievementItem(
                id = "xp_5k",
                title = "Pelajar Serius",
                description = "Kumpulkan 5.000 Total XP",
                rarity = AchievementRarity.RARE,
                icon = Icons.Default.AutoAwesome,
                isUnlocked = xp >= 5000,
                currentProgress = xp.coerceAtMost(5000),
                maxProgress = 5000
            ),
            AchievementItem(
                id = "mastery_50",
                title = "Lima Puluh Mahir",
                description = "Kuasai 50 item materi ke tingkat Mahir",
                rarity = AchievementRarity.RARE,
                icon = Icons.Default.Stars,
                isUnlocked = masteredCount >= 50,
                currentProgress = masteredCount.coerceAtMost(50),
                maxProgress = 50
            ),
            AchievementItem(
                id = "kanji_50",
                title = "Kanji Adept",
                description = "Kuasai 50 karakter Kanji ke tingkat Mahir",
                rarity = AchievementRarity.RARE,
                icon = Icons.Default.WorkspacePremium,
                isUnlocked = kanjiMastered >= 50,
                currentProgress = kanjiMastered.coerceAtMost(50),
                maxProgress = 50
            ),
            AchievementItem(
                id = "kanji_100",
                title = "Kanji Expert",
                description = "Kuasai 100 karakter Kanji ke tingkat Mahir",
                rarity = AchievementRarity.EPIC,
                icon = Icons.Default.WorkspacePremium,
                isUnlocked = kanjiMastered >= 100,
                currentProgress = kanjiMastered.coerceAtMost(100),
                maxProgress = 100
            ),
            AchievementItem(
                id = "xp_40k",
                title = "Pendekar Dojo",
                description = "Kumpulkan 40.000 Total XP",
                rarity = AchievementRarity.EPIC,
                icon = Icons.Default.EmojiEvents,
                isUnlocked = xp >= 40000,
                currentProgress = xp.coerceAtMost(40000),
                maxProgress = 40000
            ),
            AchievementItem(
                id = "answers_2000",
                title = "Dua Ribu Soal",
                description = "Selesaikan 2.000 soal kuis",
                rarity = AchievementRarity.EPIC,
                icon = Icons.Default.EmojiEvents,
                isUnlocked = totalAnswers >= 2000,
                currentProgress = totalAnswers.coerceAtMost(2000),
                maxProgress = 2000
            ),
            AchievementItem(
                id = "mastery_250",
                title = "Penguasa Materi",
                description = "Kuasai 250 item materi ke tingkat Mahir",
                rarity = AchievementRarity.EPIC,
                icon = Icons.Default.Stars,
                isUnlocked = masteredCount >= 250,
                currentProgress = masteredCount.coerceAtMost(250),
                maxProgress = 250
            ),
            AchievementItem(
                id = "kanji_500",
                title = "Kanji Master",
                description = "Kuasai 500 karakter Kanji ke tingkat Mahir",
                rarity = AchievementRarity.LEGENDARY,
                icon = Icons.Default.WorkspacePremium,
                isUnlocked = kanjiMastered >= 500,
                currentProgress = kanjiMastered.coerceAtMost(500),
                maxProgress = 500
            ),
            AchievementItem(
                id = "streak_100",
                title = "Seratus Hari",
                description = "Pertahankan streak belajar 100 hari berturut-turut",
                rarity = AchievementRarity.LEGENDARY,
                icon = Icons.Default.LocalFireDepartment,
                isUnlocked = streak >= 100,
                currentProgress = streak.coerceAtMost(100),
                maxProgress = 100
            ),
            AchievementItem(
                id = "xp_250k",
                title = "Grandmaster Dojo",
                description = "Kumpulkan 250.000 Total XP",
                rarity = AchievementRarity.LEGENDARY,
                icon = Icons.Default.EmojiEvents,
                isUnlocked = xp >= 250000,
                currentProgress = xp.coerceAtMost(250000),
                maxProgress = 250000
            ),
            // MODULE & SPEED ACHIEVEMENTS
            AchievementItem(
                id = "kana_all",
                title = "Khatam Kana",
                description = "Kuasai 46 karakter dasar Kana ke tingkat Mahir (bobot < 20)",
                rarity = AchievementRarity.COMMON,
                icon = Icons.Default.AutoAwesome,
                isUnlocked = kanaMastered >= 46,
                currentProgress = kanaMastered.coerceAtMost(46),
                maxProgress = 46
            ),
            AchievementItem(
                id = "number_20",
                title = "Hitungan Cepat",
                description = "Kuasai 20 angka & satuan hitungan ke tingkat Mahir (bobot < 20)",
                rarity = AchievementRarity.COMMON,
                icon = Icons.Default.Stars,
                isUnlocked = numberMastered >= 20,
                currentProgress = numberMastered.coerceAtMost(20),
                maxProgress = 20
            ),
            AchievementItem(
                id = "speed_demon_5",
                title = "Kilat Dojo",
                description = "Jawab 5 soal benar beruntun dalam tempo <= 30 detik di sesi tes",
                rarity = AchievementRarity.RARE,
                icon = Icons.Default.Bolt,
                isUnlocked = hasSpeedDemon,
                currentProgress = if (hasSpeedDemon) 1 else 0,
                maxProgress = 1
            ),
            AchievementItem(
                id = "particle_15",
                title = "Penjinak Partikel",
                description = "Kuasai 15 partikel ke tingkat Mahir (bobot < 20)",
                rarity = AchievementRarity.RARE,
                icon = Icons.Default.CheckCircle,
                isUnlocked = particleMastered >= 15,
                currentProgress = particleMastered.coerceAtMost(15),
                maxProgress = 15
            ),
            AchievementItem(
                id = "vocab_25",
                title = "Kolektor Kata",
                description = "Kuasai 25 kosakata ke tingkat Mahir (bobot < 20)",
                rarity = AchievementRarity.RARE,
                icon = Icons.Default.AutoStories,
                isUnlocked = vocabMastered >= 25,
                currentProgress = vocabMastered.coerceAtMost(25),
                maxProgress = 25
            ),
            AchievementItem(
                id = "grammar_15",
                title = "Paham Pola",
                description = "Kuasai 15 pola tata bahasa ke tingkat Mahir (bobot < 20)",
                rarity = AchievementRarity.RARE,
                icon = Icons.Default.School,
                isUnlocked = grammarMastered >= 15,
                currentProgress = grammarMastered.coerceAtMost(15),
                maxProgress = 15
            ),
            AchievementItem(
                id = "vocab_100",
                title = "Leksikon Berjalan",
                description = "Kuasai 100 kosakata ke tingkat Mahir (bobot < 20)",
                rarity = AchievementRarity.EPIC,
                icon = Icons.Default.WorkspacePremium,
                isUnlocked = vocabMastered >= 100,
                currentProgress = vocabMastered.coerceAtMost(100),
                maxProgress = 100
            ),
            AchievementItem(
                id = "grammar_40",
                title = "Ahli Tata Bahasa",
                description = "Kuasai 40 pola tata bahasa ke tingkat Mahir (bobot < 20)",
                rarity = AchievementRarity.EPIC,
                icon = Icons.Default.MilitaryTech,
                isUnlocked = grammarMastered >= 40,
                currentProgress = grammarMastered.coerceAtMost(40),
                maxProgress = 40
            )
        )

        // Daftar selalu urut ordinal: dari yang paling mungkin dicapai sampai tersulit.
        return items.sortedBy { achievementOrder(it.id) }
    }
}

/**
 * Urutan ordinal pencapaian: 1 = paling mungkin dicapai, makin besar makin sulit.
 * Dipisah dari urutan penulisan katalog supaya daftar di layar Pencapaian tidak pernah
 * berubah urutan hanya karena item baru disisipkan di tengah kode.
 */
private val ACHIEVEMENT_ORDER: Map<String, Int> = mapOf(
    // Termudah dulu
    "first_step" to 1,
    "answers_10" to 2,
    "daily_goal_1" to 3,
    "streak_3" to 4,
    "xp_500" to 5,
    "answers_100" to 6,
    "kana_all" to 7,
    "mastery_10" to 8,
    "number_20" to 9,
    // Menengah
    "speed_demon_5" to 10,
    "streak_7" to 11,
    "xp_1k" to 12,
    "particle_15" to 13,
    "vocab_25" to 14,
    "grammar_15" to 15,
    "mastery_25" to 16,
    "kanji_10" to 17,
    "answers_500" to 18,
    "streak_14" to 19,
    "xp_5k" to 20,
    "vocab_100" to 21,
    "mastery_50" to 22,
    "kanji_50" to 23,
    "grammar_40" to 24,
    // Mahir
    "xp_15k" to 25,
    "mastery_100" to 26,
    "streak_30" to 27,
    "kanji_100" to 28,
    "xp_40k" to 29,
    "answers_2000" to 30,
    "mastery_250" to 31,
    "overachiever" to 32,
    // Tersulit
    "xp_100k" to 33,
    "kanji_500" to 34,
    "streak_100" to 35,
    "xp_250k" to 36,
    "xp_500k" to 37
)

/** Urutan aman untuk id yang belum terdaftar: ditaruh paling akhir. */
private fun achievementOrder(id: String): Int = ACHIEVEMENT_ORDER[id] ?: Int.MAX_VALUE
