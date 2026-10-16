package com.obenkyou.pro.ui.theme

import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color

/**
 * Token palet warna dinamis Obenkyou Pro, terinspirasi dari sistem tema estetik
 * KanaDojo dan Monkeytype (Serika Dark, Tokyo Night, Sakura, Nord, Dracula, Washi Paper).
 */
data class ObenkyouThemePalette(
    val id: String,
    val name: String,
    val subtitle: String,
    val isDark: Boolean,
    val background: Color,
    val surface: Color,
    val surfaceVariant: Color,
    val primary: Color,
    val onPrimary: Color,
    val accent: Color,
    val textPrimary: Color,
    val textSecondary: Color,
    val outline: Color,
    val kanjiWatermark: Color,
    // Peran pembacaan kanji
    val onyomiColor: Color,
    val kunyomiColor: Color,
    // 5 Warna Penguasaan Anki / Statistical Weight
    val masteryEmpty: Color,     // Belum diuji
    val masteryHard: Color,      // Sulit / merah bata
    val masteryReview: Color,    // Review / oranye
    val masteryGood: Color,      // Cukup lancar / kuning
    val masteryMastered: Color,  // Mastered / hijau zamrud
    // 4 Warna Rarity Achievement
    val rarityCommon: Color = Color(0xFFCD7F32),       // Bronze
    val rarityRare: Color = Color(0xFF29B6F6),         // Blue
    val rarityEpic: Color = Color(0xFFAB47BC),         // Purple
    val rarityLegendary: Color = Color(0xFFFFB300)      // Gold
) {
    val success: Color get() = masteryMastered
    val danger: Color get() = masteryHard
    val masteryUnseen: Color get() = masteryEmpty
}

// 1. Serika Dark (Monkeytype signature: Charcoal black + warm gold)
val SerikaDarkPalette = ObenkyouThemePalette(
    id = "serika_dark",
    name = "Serika Dark",
    subtitle = "Signature Monkeytype Charcoal & Gold",
    isDark = true,
    background = Color(0xFF323437),
    surface = Color(0xFF2C2E31),
    surfaceVariant = Color(0xFF242628),
    primary = Color(0xFFE2B714),
    onPrimary = Color(0xFF1D1F21),
    accent = Color(0xFFE2B714),
    textPrimary = Color(0xFFD1D0C5),
    textSecondary = Color(0xFF646669),
    outline = Color(0xFF3E4145),
    kanjiWatermark = Color(0xFFE2B714).copy(alpha = 0.08f),
    onyomiColor = Color(0xFFE2B714),
    kunyomiColor = Color(0xFF67B78D),
    masteryEmpty = Color(0xFF646669),
    masteryHard = Color(0xFFCA4754),
    masteryReview = Color(0xFFDE7E32),
    masteryGood = Color(0xFFE2B714),
    masteryMastered = Color(0xFF67B78D)
)

// 2. Tokyo Night (Deep indigo navy + neon cyan & violet)
val TokyoNightPalette = ObenkyouThemePalette(
    id = "tokyo_night",
    name = "Tokyo Night",
    subtitle = "Cyberpunk Neo-Tokyo Midnight",
    isDark = true,
    background = Color(0xFF1A1B26),
    surface = Color(0xFF24283B),
    surfaceVariant = Color(0xFF1F2335),
    primary = Color(0xFF7AA2F7),
    onPrimary = Color(0xFF101321),
    accent = Color(0xFFBB9AF7),
    textPrimary = Color(0xFFC0CAF5),
    textSecondary = Color(0xFF565F89),
    outline = Color(0xFF2F354F),
    kanjiWatermark = Color(0xFF7AA2F7).copy(alpha = 0.09f),
    onyomiColor = Color(0xFF7AA2F7),
    kunyomiColor = Color(0xFF73DACA),
    masteryEmpty = Color(0xFF565F89),
    masteryHard = Color(0xFFF7768E),
    masteryReview = Color(0xFFFF9E64),
    masteryGood = Color(0xFFE0AF68),
    masteryMastered = Color(0xFF9ECE6A)
)

// 3. Sakura Blossom (Soft warm cream + cherry blossom rose)
val SakuraBlossomPalette = ObenkyouThemePalette(
    id = "sakura_blossom",
    name = "Sakura Blossom",
    subtitle = "Spring Blossom & Delicate Petals",
    isDark = false,
    background = Color(0xFFFAF4ED),
    surface = Color(0xFFFFFFFF),
    surfaceVariant = Color(0xFFF4ECE4),
    primary = Color(0xFFD9778F),
    onPrimary = Color(0xFFFFFFFF),
    accent = Color(0xFFB4637A),
    textPrimary = Color(0xFF575279),
    textSecondary = Color(0xFF9893A5),
    outline = Color(0xFFEADBCE),
    kanjiWatermark = Color(0xFFD9778F).copy(alpha = 0.08f),
    onyomiColor = Color(0xFFD9778F),
    kunyomiColor = Color(0xFF56949F),
    masteryEmpty = Color(0xFF9893A5),
    masteryHard = Color(0xFFB4637A),
    masteryReview = Color(0xFFEA9D34),
    masteryGood = Color(0xFFD7827E),
    masteryMastered = Color(0xFF56949F)
)

// 4. Nord Frost (Arctic slate blue & crisp ice cyan)
val NordFrostPalette = ObenkyouThemePalette(
    id = "nord_frost",
    name = "Nord Frost",
    subtitle = "Arctic Palette of Deep Nordic Slate",
    isDark = true,
    background = Color(0xFF2E3440),
    surface = Color(0xFF3B4252),
    surfaceVariant = Color(0xFF333A48),
    primary = Color(0xFF88C0D0),
    onPrimary = Color(0xFF1E232B),
    accent = Color(0xFF81A1C1),
    textPrimary = Color(0xFFECEFF4),
    textSecondary = Color(0xFF7B88A1),
    outline = Color(0xFF4C566A),
    kanjiWatermark = Color(0xFF88C0D0).copy(alpha = 0.08f),
    onyomiColor = Color(0xFF88C0D0),
    kunyomiColor = Color(0xFFA3BE8C),
    masteryEmpty = Color(0xFF4C566A),
    masteryHard = Color(0xFFBF616A),
    masteryReview = Color(0xFFD08770),
    masteryGood = Color(0xFFEBCB8B),
    masteryMastered = Color(0xFFA3BE8C)
)

// 5. Dracula Ink (Vivid purple, neon pink & gothic slate)
val DraculaInkPalette = ObenkyouThemePalette(
    id = "dracula_ink",
    name = "Dracula Ink",
    subtitle = "Gothic Night with Electric Accents",
    isDark = true,
    background = Color(0xFF282A36),
    surface = Color(0xFF343746),
    surfaceVariant = Color(0xFF2B2D3A),
    primary = Color(0xFFBD93F9),
    onPrimary = Color(0xFF1E1F29),
    accent = Color(0xFFFF79C6),
    textPrimary = Color(0xFFF8F8F2),
    textSecondary = Color(0xFF6272A4),
    outline = Color(0xFF44475A),
    kanjiWatermark = Color(0xFFBD93F9).copy(alpha = 0.09f),
    onyomiColor = Color(0xFFBD93F9),
    kunyomiColor = Color(0xFF50FA7B),
    masteryEmpty = Color(0xFF6272A4),
    masteryHard = Color(0xFFFF5555),
    masteryReview = Color(0xFFFFB86C),
    masteryGood = Color(0xFFF1FA8C),
    masteryMastered = Color(0xFF50FA7B)
)

// 6. Washi Paper (Original warm mulberry paper + sumi ink & vermilion)
val WashiPaperPalette = ObenkyouThemePalette(
    id = "washi_paper",
    name = "Washi & Sumi",
    subtitle = "Traditional Mulberry Paper & Deep Ink",
    isDark = false,
    background = Color(0xFFF4F1EA),
    surface = Color(0xFFFFFFFF),
    surfaceVariant = Color(0xFFEDE8DE),
    primary = Color(0xFF2B4C7E),
    onPrimary = Color(0xFFFFFFFF),
    accent = Color(0xFFCF5A3C),
    textPrimary = Color(0xFF1E1C18),
    textSecondary = Color(0xFF6E675A),
    outline = Color(0xFFE3DCCF),
    kanjiWatermark = Color(0xFF2B4C7E).copy(alpha = 0.08f),
    onyomiColor = Color(0xFF2B4C7E),
    kunyomiColor = Color(0xFF2F7D5B),
    masteryEmpty = Color(0xFF9C968A),
    masteryHard = Color(0xFFC1554E),
    masteryReview = Color(0xFFCE8A44),
    masteryGood = Color(0xFFB9A63A),
    masteryMastered = Color(0xFF3E8E6E)
)

/**
 * Registry koleksi tema estetik yang dapat dipilih di Obenkyou Pro.
 */
object ThemeRegistry {
    val allThemes: List<ObenkyouThemePalette> = listOf(
        SerikaDarkPalette,
        TokyoNightPalette,
        SakuraBlossomPalette,
        NordFrostPalette,
        DraculaInkPalette,
        WashiPaperPalette
    )

    fun getThemeById(id: String): ObenkyouThemePalette {
        return allThemes.find { it.id == id } ?: SerikaDarkPalette
    }

    val defaultTheme: ObenkyouThemePalette = SerikaDarkPalette
}

val LocalObenkyouPalette = staticCompositionLocalOf { ThemeRegistry.defaultTheme }
