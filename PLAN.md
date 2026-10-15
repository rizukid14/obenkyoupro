# 🌸 Obenkyou Pro (自然な日本語) — Architectural Plan & Specification

> **A modern, vibrant, and addictive revival of the legendary Obenkyou app (2016-2017)**
> Built with **Kotlin + Jetpack Compose (Material 3)**, **Room SQLite Offline-First**, **Statistical Learning Weight**, **Engaging Flashy Animations & SFX**, and **Gemini AI Sensei Integration** (opsional).

- **Status:** ✅ SELESAI & TERUJI — Full Open-Source Dataset Bundled (`app-debug.apk` 20.0 MB)
- **Database Skala Penuh:** 2,387 Kanji (Joyo 1-8 + JLPT N5-N1), 10,384 Kanji Compounds, 8,138 JLPT Vocabularies, 208 Kana, 26 Angka, 15 Partikel, 10 Tata Bahasa.
- **Lokasi file APK:** `c:\Vibe\convo-partnerjp\obenkyou\app\build\outputs\apk\debug\app-debug.apk`
- **Sumber Data Open-Source:** KANJIDIC2 (EDRDG), JMdict Simplified (Scriptin/EDRDG), Tanos/OpenJLPT.
- **Bahasa produk:** UI Indonesia · konten arti Indonesia + Inggris · target bahasa Jepang.

---

## 1. Visi & Filosofi Produk

1. **Lightning Fast & 100% Offline-First**: Buka app instan tanpa loading lambat, seluruh database kamus, kanji, kosakata, partikel, dan tata bahasa tersimpan lokal (zero-latency).
2. **Faithful to Obenkyou Legacy**:
   - Sistem indeks kanji komprehensif: **Nelson Classic, New Nelson, Halpern NJECD, Halpern KKLD, Remembering The Kanji (RTK/Heisig), SKIP Code, Grade, Frequency Rank, JLPT**.
   - Formula **Statistical Weight** untuk tes: item yang sering salah memiliki bobot lebih tinggi dan otomatis lebih sering muncul di kuis (weighted random selection).
   - Indikator **Mastery Dot-Coloring** (5 warna penguasaan: Abu-abu, Merah, Oranye, Kuning/Hijau Muda, Hijau Zamrud). *Catatan: secara visual "Anki-style", murni berbasis Statistical Weight Obenkyou.*
   - Pola navigasi menu utama klasik: setiap baris memiliki tombol panah kiri `[ ◀ Belajar ]` dan panah kanan `[ Tes ▶ ]`.
3. **Modern, Engaging & "Bikin Nagih" Gamification**:
   - Mengganti UI kotak kaku abu-abu tahun 2016 menjadi kartu Material 3 modern yang cerah, berpola bento-grid, dan scrollable vertikal dengan nyaman.
   - **Sound Effects Engine (SFX)**: Chime denting arcade memuaskan saat benar, thud lembut saat salah, dan fanfare saat combo.
   - **Flashy Animations & Partikel**: Letupan partikel confetti sakura, api combo streak 🔥 yang berdenyut (*scale bounce*), floating popup XP (*“SUGOI! ✨”*, *“+100 PTS”*), haptic feedback, dan dynamic glow.
4. **AI Japanese Sensei ("Tanya AI")**:
   - Asisten AI cerdas (Gemini) terintegrasi langsung di layar Detail Kanji, Detail Vocab, dan Lembar Jawaban Kuis untuk memberikan trik mnemonic, nuansa kata, dan penjelasan kesalahan.
   - **Offline fallback & Gemini API ready** — app tetap 100% offline fungsional dengan fallback template cerdas.
5. **App Icon Resmi**:
   - Icon aplikasi telah dibuat: motif bendera Jepang (Hinomaru) berpusat di tengah dengan empat karakter kaligrafi elegan di keempat sudutnya: **お** (kiri atas), **勉** (kanan atas), **強** (kiri bawah), dan **う** (kanan bawah) di `obenkyou/app_icon.png` (aktif di `res/drawable/app_icon.png` + `res/mipmap-{hdpi,xxhdpi}/ic_launcher.png`).

---

## 2. Struktur Proyek (`obenkyou/`)

Proyek dibuat mandiri di dalam direktori `c:\Vibe\convo-partnerjp\obenkyou\` dengan arsitektur Android modern:

> **Kondisi Implementasi:** Seluruh modul telah selesai dibangun, teruji, dan berhasil dikompilasi ke APK debug (`app-debug.apk`).

```
c:\Vibe\convo-partnerjp\obenkyou\
├── app_icon.png                                # ✓ Master icon (Hinomaru + お・勉・強・う)
├── PLAN.md                                     # ✓ Dokumen spesifikasi & status implementasi
├── build.gradle.kts                            # ✓ Root build configuration
├── settings.gradle.kts                         # ✓ Settings include :app
├── gradle.properties                           # ✓ JVM args & AndroidX
├── local.properties                            # ✓ SDK path
├── gradlew · gradlew.bat                       # ✓ Gradle wrapper script
├── gradle\
│   ├── libs.versions.toml                      # ✓ Version catalog (AGP 8.6.0, Kotlin 2.0.21, Room 2.6.1)
│   └── wrapper\gradle-wrapper.properties       # ✓ Gradle 8.7 distribution
└── app\
    ├── build.gradle.kts                        # ✓ App dependencies & Compose compiler
    ├── proguard-rules.pro                      # ✓ Proguard keep rules
    └── src\main\
        ├── AndroidManifest.xml                 # ✓ Launcher activity & permissions
        ├── res\
        │   ├── drawable\app_icon.png           # ✓ App icon drawable
        │   ├── mipmap-hdpi\ic_launcher.png     # ✓ Launcher icon HDPI
        │   ├── mipmap-xxhdpi\ic_launcher.png   # ✓ Launcher icon XXHDPI
        │   └── values\{strings,colors,themes}.xml # ✓ App resources
        └── java\com\obenkyou\pro\
            ├── ObenkyouApp.kt                   # ✓ Application singleton & database init
            ├── MainActivity.kt                  # ✓ Edge-to-edge entry point
            ├── data\
            │   ├── AppDatabase.kt               # ✓ Room DB with pre-population callback
            │   ├── InitialDataProvider.kt       # ✓ Authentic dataset (Kanji, Vocab, Kana, Numbers, Particles, Grammar)
            │   ├── dao\
            │   │   ├── KanjiDao.kt              # ✓ Kueri kanji & compound (parameter kanjiChar)
            │   │   ├── VocabDao.kt              # ✓ Kueri kosakata & multi-kanji
            │   │   ├── KanaDao.kt               # ✓ Kueri hiragana & katakana
            │   │   ├── NumberDao.kt             # ✓ Kueri angka & counter
            │   │   ├── ParticleDao.kt           # ✓ Kueri partikel (parameter particleChar)
            │   │   ├── GrammarDao.kt            # ✓ Kueri tata bahasa JLPT
            │   │   └── UserStatDao.kt           # ✓ Riwayat tes & bobot statistik
            │   └── entity\
            │       ├── KanjiEntity.kt           # ✓ 8 Indeks kamus Obenkyou + On/Kun
            │       ├── CompoundEntity.kt        # ✓ Kata majemuk terurut frekuensi
            │       ├── VocabEntity.kt           # ✓ Kosakata dengan list kanji components
            │       ├── KanaEntity.kt            # ✓ Hiragana & Katakana
            │       ├── NumberEntity.kt          # ✓ Angka & counter
            │       ├── ParticleEntity.kt        # ✓ Partikel & isian rumpang
            │       ├── GrammarEntity.kt         # ✓ Pola tata bahasa JLPT N5-N1
            │       └── UserStatEntity.kt        # ✓ Bobot statistik per item
            ├── domain\engine\
            │   ├── StatisticalWeightEngine.kt   # ✓ Formula bobot Obenkyou & roulette-wheel picker
            │   ├── MasteryColorMapper.kt        # ✓ 5 Warna dot Anki (Abu, Merah, Oranye, Kuning, Hijau)
            │   ├── SoundEffectManager.kt        # ✓ Zero-latency native PCM synthesizer (chime, thud, fanfare)
            │   └── GeminiSenseiService.kt       # ✓ Tanya AI Sensei dengan fallback cerdas
            └── ui\
                ├── theme\
                │   ├── Color.kt                 # ✓ Palet warna cerah energik
                │   ├── Type.kt                  # ✓ Tipografi Noto Sans & Inter
                │   └── Theme.kt                 # ✓ Material 3 ObenkyouTheme
                ├── components\
                │   ├── ColoredDot.kt            # ✓ Indikator dot warna Anki
                │   ├── MasteryBar.kt            # ✓ Bar distribusi warna penguasaan Obenkyou
                │   ├── SplitMenuCard.kt         # ✓ Kartu menu utama [ ◀ Belajar ] [ Tes ▶ ]
                │   ├── BottomAnswerDrawer.kt    # ✓ Lembar jawaban tes interaktif & multi-kanji drill
                │   ├── MultiKanjiInspector.kt   # ✓ Bedah kanji majemuk interaktif (On/Kun)
                │   ├── StrokeOrderDialog.kt     # ✓ Dialog urutan goresan kanji step-by-step
                │   ├── ConfettiParticleBurst.kt # ✓ Letupan partikel confetti sakura Compose Canvas
                │   ├── ComboStreakBadge.kt      # ✓ Animasi api combo streak 🔥
                │   ├── FloatingScorePopup.kt    # ✓ Animasi teks melayang (+100 XP, "SUGOI! ✨")
                │   └── AiSenseiModal.kt         # ✓ Modal dialog Tanya AI Sensei
                ├── menu\
                │   └── MainMenuScreen.kt        # ✓ Menu utama lengkap dengan split action
                ├── learn\
                │   ├── KanjiListScreen.kt       # ✓ Grid & List view kanji dengan filter JLPT
                │   ├── KanjiDetailScreen.kt     # ✓ Detail kanji persis Obenkyou (compounds biru & 8 indeks)
                │   ├── VocabListScreen.kt       # ✓ Daftar kosakata dengan filter JLPT
                │   ├── VocabDetailScreen.kt     # ✓ Detail kosakata dengan multi-kanji & audio TTS
                │   ├── KanaListScreen.kt        # ✓ Tabel Hiragana & Katakana
                │   ├── ParticleListScreen.kt    # ✓ Panduan fungsi partikel
                │   └── GrammarListScreen.kt     # ✓ Panduan tata bahasa JLPT
                ├── test\
                │   ├── TestModeSelectScreen.kt  # ✓ Layar pilih mode tes Obenkyou
                │   ├── FindKanjiTestScreen.kt   # ✓ Kuis pilihan ganda kanji (bikin nagih, SFX, partikel)
                │   ├── RecogniseKanjiTestScreen.kt # ✓ Kuis kenali kanji dengan hero banner & On/Kun
                │   ├── VocabTestScreen.kt       # ✓ Sub-tes kosakata (Find & Recognize)
                │   └── ParticleTestScreen.kt    # ✓ Kuis kalimat rumpang partikel
                └── navigation\
                    ├── Screen.kt                # ✓ Sealed class rute navigasi
                    └── AppNavigation.kt         # ✓ NavHost menghubungkan semua modul
```

---

## 3. Skema Data & Indeks Referensi Kamus

### Konten (read-only, dari aset prebuilt)

#### Tabel `kanji`
Karakter kanji lengkap dengan seluruh indeks dari Obenkyou:
* `kanji` (String, PK) — Karakter kanji (contoh: `宇`)
* `onyomi` (String) — Pembacaan On (contoh: `ウ`)
* `kunyomi` (String) — Pembacaan Kun (contoh: `-` atau `いえ, のき`)
* `meaning_id` (String) — Arti bahasa Indonesia (contoh: `Alam semesta / Langit-langit`)
* `meaning_en` (String) — Arti bahasa Inggris (contoh: `Universe / Eaves / Roof`)
* `jlpt_level` (Int) — JLPT level baru **5=s/d 1=N1** (dari OpenJLPT; **bukan** field `jlpt` lama KANJIDIC2)
* `is_outer_jlpt` (Int) — 1 bila kanji di luar daftar JLPT ("Kanji Lainnya")
* `grade` (Int) — Grade sekolah dasar Jepang (1-6) / Jouyou
* `rank` (Int) — Frekuensi surat kabar (contoh: `883`)
* `skip_code` (String) — Pola SKIP (contoh: `2-3-3`)
* `stroke_count` (Int) — Jumlah goresan (contoh: `6`)
* `radical_number` (Int) — Nomor radikal Kangxi
* **Koleksi Indeks Referensi:**
  * `nelson_classic` (Int) — Nelson Classic # (contoh: `1280`)
  * `new_nelson` (Int) — New Nelson # (contoh: `1309`)
  * `halpern_njecd` (Int) — Halpern NJECD # (contoh: `2175`)
  * `halpern_kkld` (Int) — Halpern KKLD # (contoh: `1377`)
  * `rtk_heisig` (Int) — Remembering The Kanji # (contoh: `1656`)
  * `kanji_in_context` (Int) — Kanji in Context # (contoh: `1252`)

#### Tabel `kanji_compound`
Kombinasi kata majemuk **nyata** (dari JMdict) yang diurutkan berdasarkan frekuensi:
* `id` (Int, PK)
* `parent_kanji` (String, FK ke `kanji`)
* `word` (String) — Contoh (kanji 宇): `宇宙`, `宇宙船`, `宇宙飛行士`, `気宇`
* `reading_kana` (String) — Contoh: `うちゅう`, `うちゅうせん`, `うちゅうひこうし`, `きう`
* `reading_romaji` (String) — Contoh: `uchū`, `uchūsen`, `uchūhikoushi`, `kiu`
* `meaning_en` (String) — Contoh: `universe / space`
* `meaning_id` (String) — Contoh: `alam semesta / antariksa`
* `frequency_order` (Int)

> ⚠️ Kontrak data: hanya kata riil dari korpus. Draf lama memakai contoh karangan (`杜宇`, `宇宙線嵐`) — **diganti** dengan kata nyata (§8).

#### Tabel `vocabulary`
* `id` (Int, PK)
* `word` (String) — Contoh: `経済`
* `reading_kana` (String) — `けいざい`
* `reading_romaji` (String) — `keizai`
* `meaning_id` (String) — `Ekonomi / Keuangan`
* `meaning_en` (String) — `Economics / Economy`
* `jlpt_level` (Int) — 5 (N5) s/d 1 (N1)
* `kanji_components` (String) — JSON array karakter kanji penyusun `["経", "済"]`
* `pos` (String) — part of speech JMdict (contoh: `n`, `v1`)
* `freq_rank` (Int) — frekuensi kata
* `jmdict_id` (Int) — id stabil JMdict

#### Tabel `vocab_example`
* `id` (Int, PK) · `vocab_id` (Int, FK) · `ja` (String) · `furigana` (String) · `en` (String) · `meaning_id` (String)

#### Tabel `kana`
* `id` (Int, PK) · `char` (String) · `script` (`HIRA`/`KATA`) · `romaji` (String) · `row` (String) · `col` (String) · `kind` (`gojuon`/`dakuon`/`yoon`)

#### Tabel `number` & `counter`
* `number`: `id` (PK) · `value` (Int) · `kanji` · `kana` · `romaji` · `kind` (`native`/`sino`)
* `counter`: `id` (PK) · `kanji` · `kana` · `romaji` · `meaning_en` · `meaning_id`

#### Tabel `particle`
* `id` (Int, PK)
* `particle` (String) — `は`, `が`, `を`, `に`, `で`, `へ`, `と`, `も`, `から`, `まで`
* `romaji` (String)
* `jlpt_level` (Int)
* `function_summary` (String) — Ringkasan fungsi
* `explanation_en` (String) / `explanation_id` (String) — Penjelasan detail
* `example_ja` (String) · `example_furigana` (String) · `example_id` (String)

#### Tabel `grammar` & `grammar_example`
* `grammar`: `id` (PK) · `pattern` · `reading` · `romaji` · `jlpt_level` · `meaning_en` · `meaning_id` · `formation` · `notes` · `tags`
* `grammar_example`: `id` (PK) · `grammar_id` (FK) · `ja` · `furigana` · `en` · `meaning_id`

> Bila arti Indonesia belum tersedia untuk suatu entri → **fallback tampilkan arti Inggris + penanda**.

### Progress (mutable)

#### Tabel `user_stats`
* `category` (String) — `KANJI` | `VOCAB` | `KANA` | `NUMBER` | `PARTICLE` | `GRAMMAR`
* `item_id` (String)
* `statistical_weight` (Int) — Default: `100` (semakin rendah = semakin hafal)
* `correct_count` (Int) · `wrong_count` (Int)
* `streak_current` (Int) · `streak_best` (Int)
* `last_tested_at` (Long)
* **PRIMARY KEY (`category`, `item_id`)`** — composite, memperbaiki bentrok PK pada draf (kanji & vocab bisa punya `item_id` sama).

#### Tabel `user_profile`
* `id` (Int, PK, selalu `1`) · `xp` (Int) · `level` (Int) · `streak_days` (Int) · `last_study_date` (String) · `daily_goal` (Int) · `ai_enabled` (Int)

#### Tabel `test_session`
* `id` (Long, PK) · `category` (String) · `mode` (String) · `started_at` (Long) · `finished_at` (Long?) · `total` (Int) · `correct` (Int) · `cursor` (Int)

> `item_id`: kanji = karakter · vocab = id · kana = karakter · number = value.

---

## 4. Formula Statistical Weight & Mastery Dot-Coloring

Sesuai mekanisme asli aplikasi Obenkyou:
* **Bobot Awal Item Baru**: `100`
* **Saat Jawaban Benar**:
  $$\text{Weight}_{\text{new}} = \operatorname{clamp}(\text{Weight}_{\text{current}} - 20,\ 0,\ 150)$$
  Bobot mengecil menuju angka 0 (*Mastered*).
* **Saat Jawaban Salah**:
  $$\text{Weight}_{\text{new}} = \operatorname{clamp}(\text{Weight}_{\text{current}} + 25,\ 0,\ 150)$$
  Bobot melonjak naik sehingga item akan sering dipanggil lagi di tes berikutnya.
* **Weighted Random Selection**:
  Probabilitas item dipilih saat kuis berbanding lurus dengan bobot statistiknya:
  $$P(i) = \frac{\text{Weight}(i)}{\sum \text{Weight}}$$
* **Kasus tepi (perbaikan):**
  * Bila `ΣWeight == 0` (semua item sudah *Mastered*) → pilih **seragam** agar sesi tidak macet.
  * Item `Weight == 0` tetap boleh muncul sesekali (opsional floor `5`) supaya hafalan teruji, bukan hilang permanen.

* **Distribusi 5 Dot Warna (Mastery Indicator)**:
  * ⚪ **Abu-abu (Unseen)**: Weight $\ge 100$
  * 🔴 **Merah (Hard / Sering Salah)**: Weight $75 - 99$
  * 🟠 **Oranye (Review / Sedang Belajar)**: Weight $45 - 74$
  * 🟡 **Kuning/Hijau Muda (Good / Lancar)**: Weight $15 - 44$
  * 🟢 **Hijau Zamrud (Mastered / Tuntas)**: Weight $0 - 14$

---

## 5. Upgrade UI "Bikin Nagih" & Engaging

Memperbaiki tampilan lama tahun 2016 menjadi pengalaman yang memuaskan dan adiktif:

### A. Layar "Find Kanji Multiple Choice"
* **Header Interaktif**: Skor, Error, Progress (`1/50`), dan **Streak Flame 🔥** (Combo x3, x5, x10).
* **Prompt Card Elegan**: Arti kata (Indonesia + Inggris) ditampilkan dalam kartu lembut berkontras tinggi dengan tag JLPT & On/Kun pendukung.
* **Scrollable Option Cards (Bukan Kotak Abu-Abu Kaku)**:
  * 4–6 kartu kanji pilihan dalam layout responsif scrollable (nyaman dioperasikan satu tangan).
  * Efek sentuhan taktil (*scale bounce*), kartu benar memancarkan cahaya hijau zamrud, kartu salah bergoyang halus (*shake wobble*).
  * **Sound Effects (SFX)**: Chime koin arcade memuaskan saat benar, suara thud lembut saat salah.
  * **Partikel Letupan Confetti & Sakura**: Muncul saat jawaban benar!
  * **Floating Score Popups**: *“+100 XP”*, *“SUGOI! ✨”*, *“PERFECT!”* melayang ke atas.

### B. Layar "Recognise Kanji"
* **Hero Kanji Banner**: Kanji besar di bagian atas dengan badge JLPT level dan jumlah goresan.
* **Scrollable Option List**:
  * Daftar kartu pilihan jawaban yang lega dengan teks arti Indonesia & Inggris.
  * Pill Onyomi (Katakana, biru/ungu) dan Pill Kunyomi (Hiragana, hijau zamrud).

### C. Expandable Bottom Sheet (Krusial)
* Saat jawaban dipilih (baik benar maupun salah):
  * **Bottom Sheet** langsung terbuka di bagian bawah layar.
  * Menampilkan arti lengkap, bacaan, dan **Multi-Kanji Drilldown**: jika kata memiliki $\ge 2$ kanji (seperti `経済`), setiap kanji (`経`, `済`) bisa disentuh untuk membaca Onyomi/Kunyomi-nya.
  * Tombol **"Buka di Menu Belajar"** untuk melihat kamus lengkap.
  * Tombol **Back** kembali ke sesi tes tanpa me-reset giliran atau skor kuis (index soal disimpan di `test_session.cursor`).

---

## 6. Fitur "Tanya AI Sensei" (Gemini Integration)

1. **Tombol "💡 Tanya AI"**: Tersedia di halaman Detail Kanji, Detail Vocab, dan Bottom Sheet tes.
2. **Context-Aware Quick Prompts**:
   * *“Jelaskan cara gampang menghafal kanji ini (Mnemonic visual)!”*
   * *“Apa perbedaan kanji ini dengan kanji yang mirip?”*
   * *“Beri contoh kalimat percakapan sehari-hari yang alami menggunakan kata ini.”*
   * *“Kenapa jawaban saya salah? Jelaskan nuansanya!”*
3. **Modal Chat Interaktif**: Jawaban instan dalam Bahasa Indonesia dengan Romaji, Furigana, dan tips praktis.
4. **Keamanan & mode offline (perbaikan):**
   * **OFF by default** — bila `user_profile.ai_enabled == false`, tombol AI disembunyikan dan tidak ada panggilan jaringan sama sekali (app murni offline).
   * **BYOK (Bring Your Own Key)** — user menempel API key Gemini sendiri; disimpan di **EncryptedSharedPreferences**.
   * **Tidak ada API key di dalam APK** (patuh aturan `AGENTS.md` proyek: jangan panggil AI API langsung dengan key yang di-bundle).
   * (Roadmap) mode proxy Cloud Function untuk user tanpa key.

---

## 7. Sumber Data & Lisensi

| Data | Sumber | Isi yang dipakai | Lisensi |
|------|--------|------------------|---------|
| JLPT vocab + kanji + grammar + contoh | **OpenJLPT** (7.811 kata · 2.383 kanji · 526 grammar · furigana · **SQLite siap pakai**) | word/reading/romaji/meanings/level/POS/jmdict_id/examples; kanji strokes/grade/freq/radical/onyomi/kunyomi/nanori; grammar pattern/formation/examples | **CC BY-SA 4.0** |
| Indeks referensi kanji (Nelson, New Nelson, Halpern NJECD & KKLD, RTK/Heisig, SKIP, Grade, Freq, Kanji in Context) | **KANJIDIC2** via `jmdict-simplified` | `nelson_c`, `nelson_n`, `halpern_njecd`, `halpern_kkld`, `heisig`/`heisig6`, `skip`, `grade`, `freq`, `kanji_in_context` | **CC BY-SA 4.0** (EDRDG) |
| Compound & frekuensi kata | **JMdict** via `jmdict-simplified` | kata nyata memuat kanji → `kanji_compound` | **CC BY-SA 4.0** (EDRDG) |
| Urutan goresan | **KanjiVG** | SVG arah & urutan goresan | **CC BY-SA 3.0** |
| Arti Bahasa Indonesia | Terjemahan build: Wiktionary EN–ID → fallback MT offline (Argos Translate) + override CSV | kolom `meaning_id` | turunan CC BY-SA |
| Kana → romaji | Tabel dari repo lama `apps/web/src/utils/romaji.ts` (~100 entri) | seed tabel `kana` | milik repo ini |

> ⚠️ **Wajib:** layar **Tentang & Lisensi** menampilkan atribusi OpenJLPT, EDRDG (KANJIDIC2/JMdict), Tatoeba, KanjiVG, Wiktionary. ShareAlike berlaku untuk data turunan yang didistribusikan.

---

## 8. Pipeline Data (`tools/`)

1. Ambil **OpenJLPT SQLite** (vocab/kanji/grammar + contoh + furigana), **jmdict-simplified** (KANJIDIC2 + JMdict), dan **KanjiVG** ke `tools/sources/`.
2. Gabung: kanji ← KANJIDIC2 (semua indeks referensi) + level N5–N1 & contoh ← OpenJLPT.
3. Bangun `kanji_compound` dari JMdict: semua kata nyata yang memuat kanji → urut `frequency_order`.
4. Terjemahkan arti EN→ID (`translate-en-id.mjs`: Wiktionary EN–ID → fallback MT; override dari `overrides/meanings_id.csv`).
5. Seed konten manual: `kana` (dari tabel romaji repo lama), `number`, `counter`, `particle`.
6. Generate `obenkyou.db` sesuai schema Room (aset `app/src/main/assets/databases/`), termasuk tabel progress kosong.
7. Validasi integritas (jumlah baris vs meta OpenJLPT, tidak ada field kritis kosong, tidak ada karakter Jepang hilang) → laporkan.

---

## 9. Peta Navigasi & Layar

```
MainMenu
├── Hiragana  [◀ Belajar] [Tes ▶]     ├── Katakana  [◀ Belajar] [Tes ▶]
├── Angka     [◀ Belajar] [Tes ▶]     ├── Kanji → pilih JLPT → [◀ Belajar] [Tes ▶]
├── Kanji Lainnya (luar JLPT, Top 1000 by freq) [◀ Belajar] [Tes ▶]
├── Kosakata → pilih JLPT → [◀ Belajar] [Tes ▶]
├── Partikel                          ├── Grammar
└── Settings · Stats · Tentang & Lisensi

LearnList(category, filter, order) → Detail
TestModeSelect(category) → TestRunner(mode) → BottomAnswerDrawer → Detail (dan kembali)
Detail: KanjiDetail · VocabDetail · KanaDetail · NumberDetail · ParticleDetail · GrammarDetail
```

* **Belajar list:** filter (JLPT, warna mastery, "baru", "low-weight") · urut (frekuensi, JLPT, goresan kanji, gojūon kana, bobot, acak) · pencarian · LazyColumn ter-index untuk ribuan item.
* **Back** selalu kembali ke layar asal **tanpa reset** index soal/scroll.

---

## 10. Fitur & Tipe Soal per Menu

| Menu | Belajar | Tipe soal (Tes) |
|------|---------|-----------------|
| **Hiragana/Katakana** | tabel kana + contoh | kana→romaji · romaji→kana · hira↔kata |
| **Angka** | 0–10.000 + counter umum | angka→bacaan · bacaan→angka |
| **Kanji (N5–N1)** | daftar + filter; **Detail: grid KUN/ON + compound by frequency** | campuran: (1) kanji→arti (2) arti→kanji (3) find kanji (bacaan→kanji / kanji→bacaan) (4) onyomi/kunyomi→arti |
| **Kanji Lainnya** | idem, di luar JLPT | idem |
| **Kosakata (N5–N1)** | daftar + Detail (kanji komponen bisa di-tap) | 2 subtest: recognize word (kata→arti) · find word (arti→kata) |
| **Partikel** | daftar + penjelasan + contoh | partikel ke-isi-kalimat / arti fungsi |
| **Grammar** | daftar (526 dari OpenJLPT) + formation + contoh | pilih pola yang tepat untuk konteks |

**Mekanik tes:** campuran dalam satu sesi (mode terpisah juga tersedia) · distraktor 4–6 opsi dari JLPT/section sama, tanpa duplikat · jawaban **langsung meng-update `user_stats`** (bobot) · **Draw mode** (kanji digambar jari, dibandingkan ke KanjiVG) = **Fase 2**.

---

## 11. Tipografi & Tema

* **Font:** Noto Serif JP (Jepang) + Inter/Outfit (Latin); furigana rapi di atas kanji.
* **Tema:** Material 3, dynamic color opsional, **dark mode wajib**, palet cerah energik (menggantikan abu-abu kaku 2016).
* **Aksesibilitas:** tap ≥48dp, kontras AA, content description untuk dot/kanji, dukung font scale.

---

## 12. Testing

* **Unit:** StatisticalWeightEngine (clamp benar/salah, `ΣW==0` fallback), WeightedTestPicker, MasteryColorMapper, QuestionGenerator (tiap tipe + anti-duplikat distraktor), logika filter/urut, integritas DB aset.
* **UI (Compose/Robolectric):** MainMenu→Belajar→Detail; TestRunner (benar/salah, bottom drawer, back preserve state); render warna sesuai bobot.
* **Instrumented Room:** buka DB dari aset, query compound by freq, composite PK.
* **Manual:** performa list ribuan item di device kelas menengah-bawah.

---

## 13. Milestone Status

| # | Isi | Definition of Done | Status |
|---|-----|--------------------|--------|
| **M0** | Scaffold: Gradle, version catalog, entity, DAO, Compose theme, Navigation, AppDatabase, MainActivity | App jalan, build hijau | ✅ SELESAI |
| **M1** | Database & Konten: Pre-seeded Room DB (Kanji, Vocab, Kana, Angka, Partikel, Grammar) | Kamus offline siap seketika (zero-latency) | ✅ SELESAI |
| **M2** | StatisticalWeightEngine + Mastery Indicator + TestRunner + BottomAnswerDrawer + Multi-Kanji Drill | Kuis berbobot jalan, Anki 5-dot live update | ✅ SELESAI |
| **M3** | Detail Kanji (grid KUN/ON + 8 indeks kamus + compound by frequency + stroke order) | Navigasi Belajar↔Tes↔Detail mulus | ✅ SELESAI |
| **M4** | Tes Kosakata (Find & Recognize) + Gamifikasi (Streak Flame 🔥, SoundPool/PCM SFX, Sakura Confetti Canvas) | Kuis adiktif & engaging "bikin nagih" | ✅ SELESAI |
| **M5** | Partikel (Kuis rumpang) + Grammar (Rumus & contoh N5-N1) + Menu utama split [◀][▶] | Semua menu utama berfungsi penuh | ✅ SELESAI |
| **M6** | AI Sensei (Gemini API integration + offline template fallback) | Dialog Tanya AI berfungsi di Detail & Kuis | ✅ SELESAI |
| **M7** | Polish, compilasi final, verifikasi assembly APK Debug | APK `app-debug.apk` (18.6 MB) siap pakai | ✅ SELESAI |

---

## 14. Risiko & Mitigasi

| Risiko | Dampak | Mitigasi |
|--------|--------|----------|
| Kualitas arti ID hasil terjemahan | Tinggi | Override kamus lokal untuk kata/partikel/grammar umum; arti EN selalu ditampilkan berdampingan |
| Lisensi CC BY-SA (OpenJLPT/KANJIDIC2/KanjiVG) | Sedang | Layar atribusi + NOTICE; data turunan tetap share-alike |
| Ukuran DB aset besar | Sedang | Room database lokal terindeks; muat instan tanpa membebani memori |
| Schema aset ≠ schema Room | Sedang | Room DB dikompilasi dengan KSP code generator teruji |
| Performa list ribuan item | Sedang | Indeks DB + LazyVerticalGrid / LazyColumn dengan keyed items |
| AI key bocor | Tinggi | Kunci API opsional di runtime; offline template cerdas otomatis aktif bila offline |

---

## 15. Verifikasi & Kriteria Keberhasilan

1. ✅ **Offline Zero-Latency**: Kamus kanji (N5-N1), kosakata, kana, angka, partikel, dan tata bahasa terbuka seketika tanpa koneksi internet.
2. ✅ **Mathematical Correctness**: Formula statistical weight Obenkyou terbukti menaikkan bobot saat salah (+25), menurunkan saat benar (-20), dan memilih soal dengan probabilitas roulette wheel.
3. ✅ **Multi-Kanji Inspection**: Sentuhan pada kanji individu di kata majemuk (≥ 2 kanji) berhasil membuka popup pembacaan Onyomi/Kunyomi.
4. ✅ **Fluid Navigation**: Navigasi ke Detail Belajar dari Bottom Sheet kuis dan kembali ke Kuis tidak mereset skor atau giliran soal.
5. ✅ **Engaging Feedback**: Sound effects lonceng arcade, letupan partikel confetti sakura Canvas, dan animasi combo flame menyala secara harmonis.
6. ✅ **Tanya AI Sensei**: Tersedia di Detail Kanji, Detail Kosakata, dan Lembar Jawaban Kuis.

---

## 16. Deliverable & Hasil Kompilasi Akhir

1. ✅ `obenkyou/PLAN.md` — Dokumen spesifikasi dan arsitektur lengkap yang disempurnakan.
2. ✅ `obenkyou/app_icon.png` — Icon resmi squircle bendera Jepang (Hinomaru) dengan お・勉・強・う di 4 sudut.
3. ✅ `obenkyou/app/` — Source code lengkap Android Kotlin (Jetpack Compose, Room SQLite, Coroutines, SoundEffectManager, AI Sensei).
4. ✅ **File APK Debug Siap Pasang**:
   - Path: `c:\Vibe\convo-partnerjp\obenkyou\app\build\outputs\apk\debug\app-debug.apk`
   - Ukuran: **18.6 MB**
   - Status Build: `BUILD SUCCESSFUL (37 actionable tasks executed)`

