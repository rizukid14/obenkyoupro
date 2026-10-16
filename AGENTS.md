# Obenkyou Pro - AI Assistant Guide

This file provides comprehensive guidance for AI coding assistants working within the `obenkyou` Android sub-project of KanaDojo.

---

## ⚠️ Critical Rule: Propose to User Before Making Changes
- **Always propose to the user before making non-trivial code modifications.**
- Present the planned design, affected components, architecture decisions, and workflow before executing file edits or major additions.
- Ensure alignment on user preferences, UI/UX aesthetics, and edge cases.
- Don't use emojis, use professional material icons.
---

## Environment & Build Rules

- **Platform**: Android Native with Jetpack Compose & Material 3
- **JDK**: OpenJDK 21 (`C:\Program Files\Android\Android Studio\jbr`)
- **Shell**: Windows PowerShell (use `;` for command chaining)
- **Build Command**: `.\gradlew.bat assembleDebug`
- **Install via ADB**:
  ```powershell
  $adb = "$env:LOCALAPPDATA\Android\Sdk\platform-tools\adb.exe"
  & $adb install -r -d "app\build\outputs\apk\debug\app-debug.apk"
  & $adb shell am start -n com.obenkyou.pro/.MainActivity
  ```

---

## MCP (Model Context Protocol) Information

- **Config Location**: `C:\Users\Daffa\.gemini\config\mcp_config.json`
- **Active MCP Servers**:
  - `codegraph`: Provides `codegraph_explore` for indexed symbol exploration, call hierarchy, and verbatim code reading across the codebase. Reach for it before full repository grep when understanding architecture or symbol relationships.
  - `StitchMCP` / `firebase-mcp-server`: Available for backend and cloud services when configured.

---

## Animations Repository & Design System

- **File**: `com.obenkyou.pro.ui.animations.ComposeAnimations.kt`
- **Origin**: Jetpack Compose declarative port of *Android View Animations in Kotlin* (`gayanvoice/android-animations-kotlin`, derived from `daimajia/AndroidViewAnimations`).
- **Available Animations**:
  - **`EntranceAnimation`**: `BOUNCE_IN`, `BOUNCE_IN_UP`, `BOUNCE_IN_DOWN`, `BOUNCE_IN_LEFT`, `BOUNCE_IN_RIGHT`, `FADE_IN`, `FADE_IN_UP`, `FADE_IN_DOWN`, `FADE_IN_LEFT`, `FADE_IN_RIGHT`, `SLIDE_IN_UP`, `SLIDE_IN_DOWN`, `SLIDE_IN_LEFT`, `SLIDE_IN_RIGHT`, `ZOOM_IN`, `ZOOM_IN_UP`, `FLIP_IN_X`, `FLIP_IN_Y`, `ROTATE_IN`.
  - **`AttentionAnimation`**: `BOUNCE`, `FLASH`, `PULSE`, `RUBBER_BAND`, `SHAKE`, `SWING`, `WOBBLE`, `TADA`, `STAND_UP`.
- **Usage Patterns**:
  - Modifier extension: `Modifier.entrance(EntranceAnimation.FADE_IN_DOWN, durationMillis = 400, delayMillis = 80)`
  - Modifier extension: `Modifier.bounce(enabled = true, onClick = { ... })`
  - Modifier extension: `Modifier.attention(AttentionAnimation.PULSE, trigger = isError)`
- **Animation Performance Guidelines**:
  - Use staggered entrance animations for victory screens, score counters, dialog reveals, and card lists.
  - **Avoid full-page animated transitions during fast item-by-item navigation** (e.g. browsing through kanji or vocabulary detail lists). Prefer instant in-place state changes (`remember { mutableStateOf(...) }`) so rapid swiping or arrow tapping feels butter-smooth (60/120 FPS) without lag.

---

## Architecture & Data Flow

- **Database**: Room SQLite (`obenkyou_pro.db`), DAOs located in `com.obenkyou.pro.data.dao` (`KanjiDao`, `VocabDao`, `UserStatDao`, `GrammarDao`, etc.).
- **Sound Effects**: `SoundEffectManager` with dedicated toggles in `AppPreferences`.
- **UI State**: Compose reactive state (`collectAsState()`, `mutableStateOf()`, `remember()`).
- **Statistical Weighting Engine**: `MasteryColorMapper` for continuous adaptive learning scores and 5-tier mastery distribution (Mahir, Lancar, Review, Sulit, Belum Diuji).
