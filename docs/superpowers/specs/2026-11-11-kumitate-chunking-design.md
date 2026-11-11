# Kumi-tate (組み立て) — Sentence Assembly Mode
**Design Spec | 2026-11-11**

---

## 1. Problem Statement

Obenkyou Pro's existing test modes (Vocabulary, Grammar, Particle, Kanji) exclusively train **passive recognition** — the user selects the right answer from multiple choices. This creates a gap: a user can score 90% on vocabulary quizzes yet be unable to construct a single complete Japanese sentence unprompted.

The user's core request: *"Aku cuma pengen terasa ada progress dan kemampuanku meningkat, terutama dari bagaimana aku bisa membuat kalimat utuh lewat chunking."*

**Generative competence** — the ability to produce language, not just recognize it — requires a different training loop.

---

## 2. Feature Overview

**Mode Name:** Kumi-tate (組み立て) — "Assembly"

A two-stage sentence construction mode where the user assembles Japanese sentences from color-coded 3D Lego-style tiles, training active syntactic intuition through spatial-visual chunking.

### Two Stages Per Sentence

**Stage 1 — Susunan (Puzzle)**
Given 3–6 shuffled tiles containing Japanese phrases/words, the user taps tiles in the correct order to assemble the sentence. Submit when done. Feedback only after full submission (not per-tile).

**Stage 2 — Produksi (Recall)**
The same sentence is presented with its Indonesian translation broken into per-chunk segments. The user must recall and assemble the Japanese chunks from memory. Only available for sentences the user has already passed in Stage 1.

---

## 3. Data Architecture

### Source Data
- Table: `vocab_sentences` (16,276 rows)
- Columns used: `sentenceJa` (furigana format), `sentenceKana` (clean hiragana), `sentenceRomaji`, `translationId`, `situation`

### Chunk Segmentation Engine — Runtime, Rule-Based (Opsi A)

No schema migration required. Segmentation runs at Kotlin runtime on `sentenceKana` using particle/conjunction boundaries as split signals.

**Split Signals (ordered by priority):**
```
Clause conjunctions (highest priority):
  〜てから, 〜たら, 〜ので, 〜けれど/けど, 〜ながら, 〜ても, 〜し、

Particle + comma (phrase breaks):
  は、  が、  を、  に、  で、  と、  から、  まで、  て、

End of sentence:
  。  ！  ？
```

**Granularity rules:**
- N5 sentences: aim for 3–4 tiles (split aggressively — per particle)
- N4 sentences: aim for 3–5 tiles
- N3 and above: aim for 3–6 tiles (preserve clause phrases as single tiles)

**Quality filter:** At session start, engine attempts segmentation on a candidate pool of ~300 sentences (filtered by JLPT level). Only sentences producing 2–6 clean chunks are admitted to the session pool. Sentences yielding 1 or >6 chunks are excluded.

**Furigana stripping:** `sentenceJa` uses `{漢字|よみ}` notation. Tiles are always rendered from `sentenceKana` (plain kana) — no bracket leakage possible. For the feedback display of the full sentence, a utility strips furigana via regex `\{([^|]+)\|[^}]+\}` → kanji only for display, kana for pronunciation.

```kotlin
// In ChunkSegmentationEngine.kt
fun stripFurigana(text: String): String =
    text.replace(Regex("""\{([^|]+)\|[^}]+\}"""), "$1")

fun extractKanaOnly(text: String): String =
    text.replace(Regex("""\{[^|]+\|([^}]+)\}"""), "$1")
```

### Grammar Pattern Detection

Detected at runtime from `sentenceKana` using `contains` / `endsWith` checks. No NLP library needed.

**Tracked patterns (MVP — 15 patterns):**

| Pattern ID | Signal in Kana | Display Name |
|---|---|---|
| `te_kudasai` | `てください` | Permohonan sopan |
| `te_kara` | `てから` | Urutan aksi |
| `tara` | `たら` | Kondisional |
| `node` | `ので` | Sebab (formal) |
| `kara` | `から` (clause) | Sebab (kasual) |
| `nagara` | `ながら` | Simultan |
| `tai_desu` | `たいです` | Keinginan |
| `hoshii` | `ほしいです` | Menginginkan benda |
| `naide` | `ないでください` | Larangan sopan |
| `te_iru` | `ています` | Aspek progresif |
| `te_mo` | `ても` | Meskipun |
| `hodo` | `ほど` | Perbandingan |
| `you_ni` | `ように` | Tujuan / harapan |
| `to_omou` | `とおもいます` | Pendapat |
| `ba` | `ば〜ほど` | Kondisi proporsional |

### Progress Storage — Reuses Existing `UserStatEntity` + `StatisticalWeightEngine`

**No new JSON fields. No schema migration.** Each grammar pattern is stored as a separate row in the existing `user_stats` table using `category = "KUMITATE"` and `itemId = "kumitate:<patternId>"`.

```
user_stats row example:
  itemId            = "kumitate:te_kudasai"
  category          = "KUMITATE"
  statisticalWeight = 45          ← same 0–150 scale as Kanji/Vocab
  correctCount      = 6
  wrongCount        = 1
  lastTestedAt      = <timestamp>
```

**Weight mechanics — identical to existing modules:**
- Correct assembly → `StatisticalWeightEngine.calculateCorrectWeight(currentWeight, correctCount, wrongCount)`
- Wrong / skipped → `StatisticalWeightEngine.calculateWrongWeight(currentWeight, correctCount, wrongCount)`
- Initial weight for every unseen pattern: `StatisticalWeightEngine.INITIAL_WEIGHT` (100)

**Mastery tier mapping — reuses `MasteryColorMapper`:**

| Weight Range | Tier Label | Meaning |
|---|---|---|
| 100 (unseen) | Belum Diuji | Never assembled a sentence with this pattern |
| 80–99 | Sulit / Pernah Salah | Attempted but mostly wrong |
| 50–79 | Sedang Belajar | Improving, inconsistent |
| 20–49 | Cukup Lancar | Mostly correct in Stage 1 |
| 0–19 | Sudah Mahir | Consistently correct |

**Session candidate weighting:** At session start, `ChunkingSessionEngine` queries all KUMITATE stats, then scores candidate sentences by the weight of their detected pattern. Higher-weight (weaker) patterns are sampled at higher probability. Sentences whose pattern is unknown (no stat row yet) are treated as weight=100.

**`WeakItemSelector` extension:** Add a `"KUMITATE"` branch that returns the weakest grammar pattern IDs — used by Custom AI Test to generate focused practice sentences for patterns the user consistently fails.

---

## 4. Visual Design — 3D Lego Tiles

### Tile Anatomy

Each tile is a `Box` composable with:
- Background: role-based color (see palette below)
- Corner radius: `12.dp`
- Bottom border: `4.dp` solid in a darkened shade of the tile color — creates the Lego "base plate" illusion
- Drop shadow: `Modifier.graphicsLayer { shadowElevation = 8f; translationY = -2f }` + a manual `Box` shadow layer offset `(2.dp, 3.dp)` in a dark translucent color
- Press animation: scale down to `0.93f` using spring (`stiffness = Spring.StiffnessMediumLow`) on press, return on release — tactile click feel
- Text: `sentenceKana` chunk text in white, `fontWeight = SemiBold`, `fontSize = 16.sp`

### Color Palette — Grammatical Role

Colors encode syntactic role **implicitly** (no label on tile). Over repeated sessions the user builds intuitive association.

| Role | Color Token | Hex | Examples |
|---|---|---|---|
| Time / Place | `BlueTile` | `#1565C0` (Blue 800) | `らいしゅう`, `まちで` |
| Topic / Subject | `AmberTile` | `#F57F17` (Amber 900) | `かいしゃのひとと` |
| Object / Noun phrase | `TealTile` | `#00695C` (Teal 800) | `ひるごはんを` |
| Predicate / Verb phrase | `OrangeTile` | `#E64A19` (DeepOrange 700) | `たべにあうよていです` |
| Conjunctive / Reason clause | `PurpleTile` | `#6A1B9A` (Purple 800) | `ふっているので` |

The role classifier runs alongside the segmentation engine — each chunk is tagged by what comes at its end (particle, verb conjugation, conjunction marker).

### Screen Layout

```
┌────────────────────────────────────────────┐
│  TopAppBar: "Kumi-tate"  [× Close]         │
│  Situasi: Berjanji untuk makan siang       │
│  Terjemahan: Minggu depan, saya berencana  │
│  bertemu rekan kerja untuk makan siang.    │
├────────────────────────────────────────────┤
│  ASSEMBLY ZONE (top half)                  │
│  ┌──────────┐ ┌──────────┐                 │
│  │らいしゅう│ │かいしゃの │  ← tapped tiles │
│  │  [BIRU]  │ │  [AMBER]  │   slide in     │
│  └──────────┘ └──────────┘                 │
│  _ _ _ _ _ (remaining empty slots)         │
├────────────────────────────────────────────┤
│  TILE BANK (bottom half, shuffled)         │
│  ┌────────┐ ┌──────────┐ ┌──────┐         │
│  │ひとと  │ │たべにあう │ │よてい│         │
│  │[AMBER] │ │ [ORANGE] │ │[ORNG]│         │
│  └────────┘ └──────────┘ └──────┘         │
│  ┌──────────────────┐                      │
│  │ひるごはんを      │                      │
│  │  [TEAL]          │                      │
│  └──────────────────┘                      │
├────────────────────────────────────────────┤
│  [   Periksa   ]  ← enabled when slots full│
└────────────────────────────────────────────┘
```

### Feedback Screen (after submit)

**Correct:**
- Full assembled tiles slide right + fade, green checkmark entrance (`EntranceAnimation.BOUNCE_IN`)
- One line: kana sentence (assembled tiles shown complete in correct color order)
- Romaji pronunciation (from `KanaRomajiConverter`)
- Grammar pattern detected: *"Pola: てから — urutan aksi (aksi pertama selesai, lalu aksi kedua)"*
- Button: **Lanjut** → next sentence

**Incorrect:**
- Tiles shake (`AttentionAnimation.SHAKE`)
- Correct order revealed with tiles repositioned and color-coded
- Explanation panel: exactly what was wrong and why
- Button: **Coba lagi** (re-shuffles same sentence) or **Lanjut** (skip, counts as wrong)

---

## 5. Navigation & Integration

### Decision: Kumi-tate masuk ke Grammar Screen sebagai tab kedua

Grammar Test melatih *recognition* pola gramatikal. Kumi-tate melatih *production* pola yang sama. Keduanya digabung dalam satu layar Grammar bertab, bukan card terpisah di TestModeSelectScreen. Ini memperkuat identitas Grammar screen dan menjaga konteks belajar — setelah gagal kenali pola di tab pertama, langsung bisa latih susun kalimat di tab kedua.

**Grammar screen tab layout:**
```
┌─────────────────────────────────────────┐
│  TopAppBar: "Latihan Grammar"           │
│  ┌─────────────────┬───────────────┐    │
│  │  Kenali Pola    │  Susun Kalimat│    │  ← TabRow
│  │  (existing)     │  (Kumi-tate)  │    │
│  └─────────────────┴───────────────┘    │
│  [tab content below]                    │
└─────────────────────────────────────────┘
```

- Tab "Kenali Pola" = `GrammarTestScreen` yang sudah ada, tidak diubah logikanya
- Tab "Susun Kalimat" = `ChunkingTestScreen` baru
- MasteryBar di header Grammar screen akan menampilkan dua bar: satu untuk recognition stats, satu untuk KUMITATE stats — sehingga user melihat kedua dimensi penguasaan pola secara berdampingan

### New Files
```
ui/test/
  ChunkingTestScreen.kt          ← main screen (Stage 1 puzzle flow)
  ChunkingResultScreen.kt        ← end-of-session summary with pattern mastery

domain/engine/
  ChunkSegmentationEngine.kt     ← runtime segmenter + quality filter + furigana strip
  GrammarPatternDetector.kt      ← pattern tagging from sentenceKana
  ChunkingSessionEngine.kt       ← session candidate selection, weight-based sampling

ui/components/
  LegoTile.kt                    ← reusable 3D Lego tile composable
  AssemblyZone.kt                ← top assembly slot zone composable
  TileBank.kt                    ← bottom shuffled tile pool composable
```

### Modified Files
```
ui/test/GrammarTestScreen.kt     ← wrap in TabRow; Tab 1 = existing, Tab 2 = ChunkingTestScreen
navigation/Screen.kt             ← no new route needed (Kumi-tate is a tab, not a top-level route)
navigation/AppNavigation.kt      ← no change needed
data/dao/UserStatDao.kt          ← add getStatsByCategory("KUMITATE") if not already generic
domain/engine/WeakItemSelector.kt ← add "KUMITATE" branch
```

### Entry Point
User navigates to **Grammar** from TestModeSelectScreen (existing path), then taps the **"Susun Kalimat"** tab. JLPT level filter from the existing Grammar filter chip applies to both tabs.

---

## 6. MVP Scope

**In MVP (build first):**
- Stage 1 Puzzle only (Stage 2 Produksi is v1.1)
- 15 grammar patterns tracked
- N5 and N4 sentences only (best segmentation quality, clean kana)
- Session size: 10 sentences per session
- End-of-session: show patterns encountered this session + current mastery tier
- No streak, no daily goal (future)

**v1.1 (after MVP ships):**
- Stage 2 Produksi (recall mode)
- N3 sentences
- Grammar pattern progress dashboard screen
- Spaced repetition weighting fully active

**Out of scope permanently:**
- Drag-and-drop (tap-to-select is sufficient and more reliable on mobile)
- Per-tile real-time feedback
- English tile content

---

## 7. Files Touched Summary

| File | Change |
|---|---|
| `ChunkingTestScreen.kt` | New — 400–500 lines |
| `ChunkingResultScreen.kt` | New — 150 lines |
| `ChunkSegmentationEngine.kt` | New — 130 lines |
| `GrammarPatternDetector.kt` | New — 80 lines |
| `ChunkingSessionEngine.kt` | New — 100 lines |
| `LegoTile.kt` | New — 80 lines |
| `AssemblyZone.kt` | New — 60 lines |
| `TileBank.kt` | New — 60 lines |
| `GrammarTestScreen.kt` | Wrap in TabRow, add Susun Kalimat tab — ~40 lines added |
| `WeakItemSelector.kt` | Add KUMITATE branch — ~15 lines |
| `UserStatDao.kt` | Verify/add `getStatsByCategory` — minimal or no change |
| `Screen.kt` | No change needed |
| `AppNavigation.kt` | No change needed |

**No database schema migration required.**
**No new storage format** — reuses `UserStatEntity` with `category = "KUMITATE"`.
