# Design Specification: Grammar & Particles Revamp (Smart Grouping, Conversational Nuances, AI Sensei, and Dedicated Test Module)

**Date**: 2026-10-19  
**Status**: Validated Design  
**Target Project**: `obenkyou` (KanaDojo Reborn Android)

---

## 1. Executive Summary & Goals

The user requested an overhaul of the **Particles (助詞)** and **Grammar (文法)** features in Obenkyou Pro:
1. **Enrich Content**:
   - Expand Particles from 15 items to 35+ essential JLPT N5 & N4 particles.
   - Expand Grammar from 10 items to 45+ essential JLPT N5, N4, and key N3 patterns.
2. **Smarter, Relatable Grouping**:
   - Replace stiff, textbook-formal terminology (e.g. *"Permintaan & Keinginan"*, *"Bentuk Potensial"*) with natural, inviting, and emotionally grounded Indonesian expressions (e.g. *"Lagi Pengen & Mau Minta Tolong"*, *"Bisa Apa Aja Nih? (Kemampuan)"*).
   - Explain Japanese grammar nuances through real-life equivalents in everyday Indonesian.
3. **Interactive Dialogue & AI Sensei**:
   - Make grammar cards clickable to open a rich `GrammarDetailDialog`.
   - Include realistic two-person conversational dialogues (Kaiwa: Speaker A & Speaker B) demonstrating natural usage.
   - Direct integration with **Kyoben AI Sensei** (`AiSenseiModal`) with tailored quick prompts for grammar nuances, comparisons, and conversational tips.
4. **Dedicated Test Module**:
   - Clear separation of concerns matching other Bento Cards on the Main Menu:
     - **Left Button ("Belajar")**: `GrammarListScreen` (browsing, studying, dialog breakdown, asking Kyoben AI).
     - **Right Button ("Mulai Tes")**: `GrammarTestScreen` (smart quiz with fill-in-the-blank sentences and conversational contexts, XP, combo streak, and statistical mastery weighting).

---

## 2. Architecture & Affected Components

```
app/src/main/
├── assets/databases/
│   └── obenkyou_pro.db                     # Enriched SQLite DB with 35+ particles & 45+ grammar items
├── java/com/obenkyou/pro/
│   ├── data/
│   │   ├── AppDatabase.kt                  # Version 4, MIGRATION_3_4
│   │   ├── dao/
│   │   │   ├── GrammarDao.kt               # Query by category, level, random test items
│   │   │   └── ParticleDao.kt              # Query particles by level
│   │   └── entity/
│   │       └── GrammarEntity.kt            # Extended schema (category, dialogueJa/Kana/Id, test fields)
│   ├── domain/engine/
│   │   └── GeminiSenseiService.kt          # Grammar prompt handling and offline fallback templates
│   └── ui/
│       ├── components/
│       │   ├── AiSenseiModal.kt            # Added GRAMMAR context & quick questions
│       │   └── GrammarDetailDialog.kt      # New rich interactive popup with Kaiwa bubbles & AI trigger
│       ├── learn/
│       │   ├── GrammarListScreen.kt        # Dual filters (JLPT + Smart Relatable Categories), clickable cards
│       │   └── ParticleListScreen.kt       # Added JLPT level chips, AI Sensei trigger
│       ├── menu/
│       │   └── MainMenuScreen.kt           # Enabled onTestClick for Grammar Bento Card
│       ├── navigation/
│       │   ├── AppNavigation.kt            # Screen.GrammarTest route handler
│       │   └── Screen.kt                   # Registered GrammarTest screen
│       └── test/
│           └── GrammarTestScreen.kt        # New dedicated test screen with conversational challenges
```

---

## 3. Data Schema & Database Migration

### 3.1 `GrammarEntity` Schema

```kotlin
@Entity(tableName = "grammar")
data class GrammarEntity(
    @PrimaryKey
    val id: String,                         // e.g. "g_n5_01"
    val title: String,                      // e.g. "〜てください (~te kudasai)"
    val formula: String,                    // e.g. "Kata Kerja Bentuk-Te + ください"
    val meaningId: String,                  // e.g. "Tolong... / Silakan..."
    val jlptLevel: Int,                     // 5, 4, 3
    val category: String,                   // e.g. "Lagi Pengen & Mau Minta Tolong"
    val explanationId: String,              // Detailed Indonesian nuance explanation
    val exampleJa: String,                  // Example sentence in Japanese
    val exampleKana: String,                // Furigana/Kana reading
    val exampleId: String,                  // Indonesian translation
    val dialogueJa: String = "",            // Real 2-person conversation (Speaker A & B)
    val dialogueKana: String = "",          // Kana reading of dialogue
    val dialogueId: String = "",            // Indonesian translation of dialogue
    val testQuestionJa: String = "",        // Fill-in-the-blank question for quiz
    val testOptions: String = "",           // Comma-separated options: "て,た,ない,る"
    val testExplanation: String = ""        // Detailed quiz answer explanation
) {
    fun getOptionsList(): List<String> = testOptions.split(",").map { it.trim() }
}
```

### 3.2 Database Migration (`MIGRATION_3_4`) in `AppDatabase.kt`

Database version incremented from **3** to **4**:
```kotlin
private val MIGRATION_3_4 = object : Migration(3, 4) {
    override fun migrate(db: SupportSQLiteDatabase) {
        db.execSQL("ALTER TABLE `grammar` ADD COLUMN `category` TEXT NOT NULL DEFAULT 'Lainnya'")
        db.execSQL("ALTER TABLE `grammar` ADD COLUMN `dialogueJa` TEXT NOT NULL DEFAULT ''")
        db.execSQL("ALTER TABLE `grammar` ADD COLUMN `dialogueKana` TEXT NOT NULL DEFAULT ''")
        db.execSQL("ALTER TABLE `grammar` ADD COLUMN `dialogueId` TEXT NOT NULL DEFAULT ''")
        db.execSQL("ALTER TABLE `grammar` ADD COLUMN `testQuestionJa` TEXT NOT NULL DEFAULT ''")
        db.execSQL("ALTER TABLE `grammar` ADD COLUMN `testOptions` TEXT NOT NULL DEFAULT ''")
        db.execSQL("ALTER TABLE `grammar` ADD COLUMN `testExplanation` TEXT NOT NULL DEFAULT ''")
    }
}
```
Existing user stats, XP, and streak in `user_stats` remain completely intact.

---

## 4. Smart Relatable Categories & Nuance Mapping

Instead of rigid textbook grammar categories, the app uses 11 emotionally resonant, practical groupings:

1. **Lagi Pengen & Mau Minta Tolong** *(Desires & Requests)*:
   - Pola: `〜たいです`, `〜ほしい`, `〜てください`, `〜ないでください`, `〜てほしい`.
   - *Nuansa*: Dari mengekspresikan keinginan pribadi secara santai sampai memohon bantuan dengan sopan tanpa kesan memerintah.
2. **Bisa Apa Aja Nih? (Kemampuan)** *(Potential / Kanoukei)*:
   - Pola: `〜ことができる`, `Bentuk -eru / -rareru (Potensial)`, `〜が見える / 聞こえる`.
   - *Nuansa*: Menyatakan hal yang sanggup/bisa dilakukan vs tidak bisa dilakukan dalam situasi nyata.
3. **Boleh Nggak Ya? (Izin & Larangan)** *(Permissions & Prohibitions)*:
   - Pola: `〜てもいいです`, `〜てはいけません`, `〜てはだめ`.
   - *Nuansa*: Bertanya izin dengan halus vs larangan tegas yang tidak boleh dilanggar.
4. **Mau Nggak Mau Harus Dikerjain** *(Obligations & Non-obligations)*:
   - Pola: `〜なければなりません`, `〜なくちゃ / 〜なきゃ`, `〜なくてもいいです`.
   - *Nuansa*: Keharusan mutlak karena aturan/kewajiban vs kebebasan bahwa tidak perlu repot dilakukan.
5. **Udah Ada Rencana Apa?** *(Intentions & Plans)*:
   - Pola: `〜つもりです`, `〜ようと思います`, `〜ことにする`, `〜予定です`.
   - *Nuansa*: Rencana kuat dalam hati, janji kepada diri sendiri, atau ketetapan jadwal.
6. **Gara-gara Apa & Kenapa Sih?** *(Reasons & Causes)*:
   - Pola: `〜から`, `〜ので`, `〜のに`, `〜ために`, `〜せいで / おかげで`.
   - *Nuansa*: Alasan subjektif ("soalnya...") vs alasan sopan objektif ("berhubung...") vs rasa kecewa/dongkol ("padahal...").
7. **Kalau Seandainya...** *(Conditionals & Hypotheses)*:
   - Pola: `〜たら`, `〜ば`, `〜なら`, `〜と`.
   - *Nuansa*: Pengandaian santai fleksibel (tara), kondisi logis otomatis (to), fokus saran pada topik tertentu (nara), syarat esensial (ba).
8. **Pernah Gak Sih? & Banding-Bandingan** *(Experiences & Comparisons)*:
   - Pola: `〜たことがあります`, `〜より〜のほうが`, `〜たり〜たりします`, `〜の中で〜が一番`.
   - *Nuansa*: Bertanya rekam jejak pengalaman hidup dan membuat perbandingan pilihan secara natural.
9. **Saling Bantu & Budi Baik** *(Giving & Receiving Services)*:
   - Pola: `〜てあげる`, `〜てくれる`, `〜てもらう`.
   - *Nuansa*: Inisiatif memberi bantuan ("sini kubantu") vs rasa berterima kasih karena dibantu orang ("untung dia mau bantuin aku") vs meminta orang lain berbuat sesuatu untuk kita.
10. **Kelihatannya vs Katanya Sih** *(Conjecture & Hearsay)*:
    - Pola: `〜そうです (tampak visual)`, `〜そうです (dengar kabar)`, `〜らしい`, `〜かもしれません`.
    - *Nuansa*: Kesan dari apa yang dilihat mata ("kayaknya mau tumpah") vs mengutip kabar burung/gosip yang didengar ("katanya enak lho") vs kemungkinan spekulatif.
11. **Waduh Kelepasan! (Nyesel atau Sekalian Tuntas)** *(Regret & Completion)*:
    - Pola: `〜てしまう`, `〜ちゃう / 〜じゃう`.
    - *Nuansa*: Rasa bersalah/kecewa karena hal tak terduga ("yah ketiduran...") atau tekad menghabiskan sesuatu hingga selesai tuntas.

---

## 5. UI & Interaction Flow

### 5.1 `GrammarListScreen.kt` (Belajar)
- **Top Bar**: Search bar and active filter status.
- **Level Chips**: Horizontal chips for `Semua`, `N5`, `N4`, `N3`.
- **Category Chips Carousel**: Horizontally scrollable chips for all 11 relatable categories with item count badge.
- **Card**: Clean, styled card with grammar title, formula preview, meaning, JLPT badge, and category pill.
- **Tap Interaction**: Tapping opens `GrammarDetailDialog`.

### 5.2 `GrammarDetailDialog.kt`
- **Visual Header**: Title, JLPT level badge, category tag.
- **Formula Section**: Visual container highlighting connection rules (*Verb forms, Adjectives, Nouns*).
- **Nuance Breakdown**: Conversational Indonesian explanation highlighting *when to use*, *when NOT to use*, and the emotional tone.
- **Real-Life Dialogue (Kaiwa)**:
  - Speaker A speech bubble (Japanese, Kana reading, Indonesian translation).
  - Speaker B response bubble.
- **Action Button**: Primary pill button with `Icons.Default.AutoAwesome` labelled *"Tanya Kyoben AI Sensei"*.

### 5.3 `AiSenseiModal.kt` & `GeminiSenseiService.kt`
- Added context type `"GRAMMAR"`.
- Quick Questions:
  - *"Nuansa & Kapan Dipakai?"*
  - *"Beda dengan Pola Mirip"*
  - *"Contoh Obrolan Lainnya"*
  - *"Trik Menghafal Rumus"*
- Offline template fallback in `GeminiSenseiService` updated with comprehensive grammar explanation rules.

### 5.4 `TestModeSelectScreen.kt` & `GrammarTestScreen.kt` (Menu Tes Cerdas)

Saat tombol kanan Bento Card Grammar ("Mulai Tes") diklik, pengguna diarahkan ke **`TestModeSelectScreen(category = "GRAMMAR")`**:

1. **Target Level & Progres Penguasaan**:
   - Filter Level JLPT: `Semua`, `N5`, `N4`, `N3`.
   - Visual `MasteryBar` dan distribusi 5 warna penguasaan khusus Grammar (Mahir, Lancar, Review, Sulit, Belum Diuji) yang dihitung dari tabel `user_stats`.
2. **Pilihan Cakupan Soal (Per Kelompok vs Acak/Semua)**:
   - Opsi **"Semua Kelompok (Campur / Acak)"**: Menguji pola tata bahasa dari seluruh kategori secara merata dan dinamis.
   - Opsi **"Pilih Per Kelompok Tematik"**: Pengguna dapat memilih kelompok spesifik yang ingin dilatih (misal: *"Lagi Pengen & Mau Minta Tolong"*, *"Bisa Apa Aja Nih? (Kemampuan)"*, *"Mau Nggak Mau Harus Dikerjain"*, dll.).
3. **Pilihan Mode Kuis**:
   - **Mode 1: Kuis Tata Bahasa Cerdas (Data Nyata Terkurasi)**:
     - 100% data nyata berkualitas tinggi (bukan dummy/placeholder).
     - Soal berupa kalimat percakapan situasional dengan bagian pola/konjugasi rumpang (` _____ `).
     - 4 pilihan jawaban tombol interaktif dengan animasi pantul (*bounce click*).
     - `BottomAnswerDrawer` menampilkan pembahasan instan dan nuansa kalimatnya.
     - Terhubung langsung dengan sistem penguasaan `user_stats`, combo streak, dan XP engine.
   - **Mode 2: Tantangan Kyoben Generative AI (Live Gemini AI)**:
     - Menggunakan `GeminiSenseiService.generateQuizQuestions` (Gemini 3.5 Flash-Lite) untuk meracik soal-soal percakapan baru secara *live* sesuai tema/level yang dipilih.
     - Memberikan variasi soal tak terbatas dengan konteks cerita budaya atau percakapan nyata di Jepang.

---

## 6. Verification & Quality Gate

1. **Database Integrity**:
   - Verify SQLite schema with Python script to confirm 35+ particles and 45+ grammar points are valid, with all required fields non-null.
   - Verify Room `MIGRATION_3_4` executes without exceptions.
2. **Build Verification**:
   - Run `.\gradlew.bat assembleDebug` and ensure compilation passes with zero warnings or errors.
3. **Runtime Verification**:
   - Verify Main Menu Bento card Grammar displays "Belajar" on left and "Mulai Tes" on right.
   - Verify `GrammarListScreen` dual filters function smoothly.
   - Verify `GrammarDetailDialog` renders formula, nuances, and Kaiwa bubbles.
   - Verify `GrammarTestScreen` completes a full quiz cycle and records user stats properly.
