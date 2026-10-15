package com.obenkyou.pro.ui.theme

import androidx.compose.ui.graphics.Color

// ---------------------------------------------------------------------------
// Obenkyou Pro — "Washi & Sumi" palette
// Paper-warm neutrals + sumi ink text, one role color (ai-iro indigo) for chrome,
// a rare vermilion (shu) accent that ties back to the Hinomaru app icon.
// Reading roles: ON = indigo, KUN = deep green. Mastery colors stay semantic only.
// ---------------------------------------------------------------------------

// Role color — ai-iro (indigo)
val Primary = Color(0xFF2B4C7E)
val PrimaryDeep = Color(0xFF1D3557)
val PrimarySoft = Color(0xFFE4EAF3)
val OnPrimary = Color(0xFFFFFFFF)

// Accent — shu (vermilion), used sparingly
val Accent = Color(0xFFCF5A3C)
val AccentSoft = Color(0xFFF6E7E0)

// Feedback
val Danger = Color(0xFFBB4A3C)
val Success = Color(0xFF2F7D5B)
val DangerContainer = Color(0xFFF8E8E5)
val SuccessContainer = Color(0xFFE7F3EC)

// AI Sensei (violet, dipakai terpisah dari warna peran)
val AiPurple = Color(0xFF7C3AED)
val AiPurpleSoft = Color(0xFFF3E8FF)
val AiPurpleBg = Color(0xFFFAF5FF)
val AiPurpleBorder = Color(0xFFD8B4FE)
val AiPurpleDeep = Color(0xFF5B21B6)

// Warm neutrals — washi paper + sumi ink
val SurfaceLight = Color(0xFFFFFFFF)
val BackgroundLight = Color(0xFFF4F1EA)   // warm paper
val SurfaceMuted = Color(0xFFEDE8DE)      // subtle fills (chips, example boxes)
val CardBorder = Color(0xFFE3DCCF)        // warm hairline
val Divider = Color(0xFFE9E3D7)
val TextPrimary = Color(0xFF1E1C18)       // sumi ink
val TextSecondary = Color(0xFF6E675A)

// Reading roles
val OnyomiBlue = Color(0xFF2B4C7E)        // ON readings (indigo)
val KunyomiGreen = Color(0xFF2F7D5B)      // KUN readings (deep green)
val AccentAmber = Color(0xFFD9A62E)

// ---------------------------------------------------------------------------
// Legacy names kept as aliases so existing screens keep compiling.
// They now resolve to the indigo role color (the old harsh crimson is retired).
// ---------------------------------------------------------------------------
val CrimsonRed = Primary
val CrimsonDark = PrimaryDeep
val CrimsonLight = PrimarySoft

// Gamification
val GoldReward = Color(0xFFD9A62E)
val StreakFire = Color(0xFFE0603A)
val SakuraPink = Color(0xFFD98BA6)
val CyanGlow = Color(0xFF3E8FB0)
