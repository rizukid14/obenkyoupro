# Obenkyou Pro

An offline-first Japanese learning Android application built with **Kotlin**, **Jetpack Compose**, and **Material 3**. Obenkyou Pro combines a pre-populated Room SQLite curriculum, adaptive statistical mastery weighting, tactile sentence-building puzzles, and optional **Kyoben AI Sensei** integration powered by Google Gemini.

> **Note:** The app interface and study explanations are written in **Indonesian** and **Japanese**.

---

## Key Features

### Learning & Practice Modules
Backed by a pre-populated Room database (`obenkyou_pro.db`, schema v8):
- **Hiragana & Katakana** (`208` characters — `104` Hiragana, `104` Katakana): Character tables and recognition quizzes.
- **Kanji Dojo** (`2,387` Kanji across JLPT N5–N1, `10,384` compound words): On'yomi & Kun'yomi readings, meanings, stroke-order dialogs, multi-kanji inspector, and *Find Kanji* / *Recognise Kanji* test modes.
- **Vocabulary** (`8,138` words across JLPT N5–N1, `16,261` example sentences): Furigana support, contextual usage sentences, and *Recognise* / *Find* test modes.
- **Numbers & Counters** (`26` entries): Japanese numbers, dates, and unit counters.
- **Particles** (`35` particles): Reference list and contextual fill-in-the-blank quizzes filtered by JLPT level.
- **Grammar & Kumi-tate** (`84` grammar guides covering JLPT N5–N3, Daily Conversation, and Business Japanese; `536` quiz bank questions; `192` Kumi-tate puzzles): Grammar explanations, dialogue examples, multiple-choice quizzes, and **Kumi-tate** interactive tile-assembly sentence construction.

### Adaptive Mastery & Gamification
- **Statistical Weighting Engine**: Tracks per-item accuracy and decays/adjusts item weights across 5 mastery tiers (*Mastered*, *Good*, *Review*, *Hard*, *Unseen*) to prioritize weak items during quizzes.
- **XP, Streaks & Daily Goals**: Tiered Base XP per module/difficulty (`XpEngine`), daily answer targets, streak tracking, session resume support, and study history.
- **Achievements & Statistics**: Unlockable achievements across 4 rarity tiers (*Common*, *Rare*, *Epic*, *Legendary*) and per-module mastery breakdowns.

### Kyoben AI Sensei & Custom AI Test Lab
- **AI Sensei Explanations**: Contextual explanations for Kanji, Vocabulary, and quiz answers using Google Gemini (`gemini-3.8-flash` default via REST / Google GenAI SDK) with an offline template fallback when offline or unconfigured.
- **Custom AI Test Generator**: Dynamically generates quizzes by JLPT level, topic, and question count across 6 modes: *Kanji*, *Vocabulary*, *Sentence*, *Fill-in-the-Blank*, *Grammar*, and *Story / Reading Comprehension (Dokkai)*.

### Aesthetic Themes & Tactile UX
- **6 Built-in Themes**: *Serika Dark* (default), *Tokyo Night*, *Sakura Blossom*, *Nord Frost*, *Dracula Ink*, and *Washi & Sumi*.
- **Custom Animations & Audio**: Declarative Compose entrance/attention animations, `SoundPool` zero-latency acoustic sound effects (`correct`, `wrong`, `card_tap`, `streak_fanfare`, `victory_fanfare`), and haptic feedback.

---

## Tech Stack

| Component | Technology / Version |
| :--- | :--- |
| Language | Kotlin `2.0.21` |
| UI Framework | Jetpack Compose (BOM `2024.11.00`) + Material 3 |
| Navigation | Navigation Compose `2.8.4` |
| Database | Room `2.6.1` (KSP `2.0.21-1.0.28`) |
| Async | Kotlin Coroutines Android `1.9.0` |
| AI & Networking | Google Generative AI SDK `0.9.0`, OkHttp `4.12.0`, Gson `2.11.0` |
| Build System | Android Gradle Plugin `8.6.0`, Gradle `8.7` |
| Android SDK | `minSdk 26`, `targetSdk 35`, `compileSdk 35` |
| Version | `1.1.0` (`versionCode = 2`) |

---

## Project Structure

```text
obenkyou/
├── app/
│   ├── build.gradle.kts              # App dependencies, signing & R8 release config
│   ├── proguard-rules.pro            # ProGuard / R8 keep rules
│   └── src/main/
│       ├── assets/databases/         # Pre-populated obenkyou_pro.db
│       ├── java/com/obenkyou/pro/
│       │   ├── data/                 # Room database, DAOs, entities, preferences & stores
│       │   ├── domain/engine/        # Mastery, XP, Achievements, Audio, Chunking & AI Sensei
│       │   └── ui/                   # Compose screens (learn, test, menu, stats, settings, theme)
│       └── res/                      # Fonts, launcher icons, raw audio & XML configs
├── gradle/libs.versions.toml         # Version catalog
├── keystore.properties.example       # Release signing template
├── scripts/                          # Python database enrichment & verification scripts
└── build.gradle.kts
```

---

## Getting Started & Building

### Prerequisites
- **Android Studio** (or Android SDK Platform 35)
- **JDK 17 / OpenJDK 21** (e.g., Android Studio bundled JBR)

### Optional Configuration

1. **Gemini API Key** (for Kyoben AI Sensei):
   - For local/debug builds, add `GEMINI_API_KEY=your_api_key_here` to `local.properties` (or set the `GEMINI_API_KEY` environment variable) before building.
   - Public `release` builds intentionally override `BuildConfig.GEMINI_API_KEY` to `""` so developer API keys are never embedded in distributed APKs; Kyoben AI Sensei automatically falls back to built-in offline templates when unconfigured or offline.
2. **Release Signing Keystore** (for production release builds):
   - Copy `keystore.properties.example` to `keystore.properties` and fill in `storeFile`, `storePassword`, `keyAlias`, and `keyPassword`.
   - If `keystore.properties` is not present, the `release` build type falls back to the debug signing configuration.

### Build Commands (Windows PowerShell)

Set `JAVA_HOME` if it is not already configured in your shell:

```powershell
$env:JAVA_HOME = "C:\Program Files\Android\Android Studio\jbr"
```

**Build Debug APK:**
```powershell
.\gradlew.bat assembleDebug
```

**Build Release APK (minified & resource-shrunk with R8):**
```powershell
.\gradlew.bat assembleRelease
```

### Install via ADB

```powershell
$adb = "$env:LOCALAPPDATA\Android\Sdk\platform-tools\adb.exe"
& $adb install -r -d "app\build\outputs\apk\debug\app-debug.apk"
& $adb shell am start -n com.obenkyou.pro/.MainActivity
```
