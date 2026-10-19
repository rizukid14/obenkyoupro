# Implementation Plan: Obenkyou Pro XP Engine, Custom AI Test & Gamification Hub

Dokumen ini adalah panduan implementasi resmi untuk Obenkyou Pro yang merinci:
1. **Sistem XP Engine Baru** (Anti-Mastery-Farming, Bobot Berjenjang, Bonus Perfect Clear, dan Over-Target).
2. **Pengaturan Target Harian (20 – 100 Soal)** di Settings.
3. **Modul Custom AI Test** (Generator Soal AI di atas Hiragana).
4. **Gamification Hub** (Header HUD interaktif, Layar Statistik, Layar Pencapaian dengan Rarity Tiers, dan Layar Streak).

---

## 1. Prioritas Pertama: Sistem XP Engine & Anti-Mastery-Farming

### A. Aturan Anti-Mastery-Farming (0 Base XP untuk Item Mahir)
- Ketika item (kanji, kana, kata, atau partikel) memiliki **bobot statistik < 20 (Dikuasai / Mahir)**:
  - Jawaban benar untuk item tersebut **TIDAK memberikan Base XP (0 Base XP)**.
  - Mencegah eksploitasi kuis berulang pada materi yang sudah dikuasai.
  - Tetap dihitung untuk akumulasi jumlah soal harian (*daily target count*) dan bonus sesi kuis, tetapi Base XP murni berasal dari materi yang belum berstatus Mahir.

### B. Base XP Berjenjang Sesuai Modul & Kesulitan
| Modul / Materi | Base XP per Soal Benar |
| :--- | :---: |
| Hiragana & Katakana | **5 XP** |
| Angka & Counter Satuan | **5 XP** |
| Partikel Dasar | **10 XP** |
| Kanji JLPT N5 – N4 / Grade 1–2 | **10 XP** |
| Kanji JLPT N3 / Grade 3–4 | **15 XP** |
| Kanji JLPT N2 – N1 / Grade 5–6 | **20 XP** |
| Kosakata N5 – N4 | **10 XP** |
| Kosakata N3 – N2 | **15 XP** |
| Kosakata N1 & Grammar | **20 XP** |
| Custom AI Test (Pilihan Ganda / Isian) | **15 XP** |
| Custom AI Test (Soal Cerita / Dokkai) | **25 XP** |

### C. Bonus Sesi Kuis (Session Performance Bonuses)
- **Bonus Selesai Sesi** ($\ge 10$ soal): **`+20 XP`**
- **Bonus Akurasi Tinggi** ($\ge 80\%$): **`+30 XP`**
- **PERFECT CLEAR BONUS** (Akurasi 100% / Benar Semua): **`+100 XP`**
  - Ditampilkan dengan banner animasi kemenangan dan partikel emas khusus di `TestResultScreen`.
  - Audio fanfare kemenangan 2 detik diputar saat sesi selesai dengan sukses (akurasi $\ge 60\%$ atau Perfect Clear).

### D. Bonus Target Harian & Over-Target
- **Target Harian Tercapai (100%)**: **`+50 XP`** bonus harian (1x per hari).
- **Over-Target Bonus**: Setiap kelipatan 10 soal ekstra di atas target harian mendapatkan **`+15 XP`**.

### E. Model XP & 12 Pencapaian Dojo (Achievement System)
- **Karakteristik Akumulasi XP**:
  - **Base XP Finit (Anti-Farming)**: Pengguna hanya mendapatkan Base XP pada item unik saat bobot $\ge 20$. Begitu item mencapai tingkat Mahir (bobot $< 20$), jawaban benar berikutnya menghasilkan `0 Base XP` untuk mencegah grinding statis.
  - **XP Berkelanjutan (Dynamic XP)**: Didapat dari:
    1. Bonus Sesi Kuis (Completion +20, Akurasi $\ge 80\%$ +30, Perfect Clear +100).
    2. Bonus Target Harian (+50 XP) dan Over-Target (+15 XP per 10 soal ekstra).
    3. Custom AI Test (15 XP per soal umum, 25 XP untuk Soal Cerita / Dokkai).
- **12 Lencana Pencapaian Resmi (`AchievementEngine.kt`)**:
  - **Common (Perunggu)**:
    - *Langkah Pertama*: Selesaikan soal kuis pertama (1 soal).
    - *Dojo Explorer*: Kumpulkan 1,000 Total XP.
    - *Konsisten Belajar*: Streak belajar 3 hari berturut-turut.
    - *Fokus Pemula*: Capai target belajar harian minimal 1 kali.
  - **Rare (Biru)**:
    - *Kanji Initiate*: Kuasai 10 karakter Kanji ke tingkat Mahir (bobot $< 20$).
    - *Vocab Virtuoso*: Kumpulkan 15,000 Total XP.
    - *Streak Sepekan*: Streak belajar 7 hari berturut-turut.
    - *Pondasi Kuat*: Kuasai 25 item materi ke tingkat Mahir.
  - **Epic (Ungu)**:
    - *Overachiever*: Selesaikan soal 200% melampaui target harian dalam satu hari.
    - *Dojo Champion*: Kumpulkan 100,000 Total XP.
    - *Mastery Guru*: Kuasai 100 materi belajar ke tingkat Mahir.
  - **Legendary (Emas)**:
    - *Legendary Sensei*: Kumpulkan 500,000 Total XP di seluruh modul.
    - *Dojo Master*: Streak belajar 30 hari berturut-turut.

---

## 2. Pengaturan Target Harian (20 – 100 Soal)

- **`AppPreferences.kt`**:
  - `setDailyGoal(context: Context, goal: Int)` dibatasi ketat `goal.coerceIn(20, 100)`.
  - **Aturan Deferral Target & Proteksi Target Hari Ini**:
    - **Jika target hari ini BELUM tercapai** (`answeredToday < currentEffective`): Perubahan target langsung berlaku instan hari ini (`getEffectiveDailyGoal()` = target baru).
    - **Jika target hari ini SUDAH tercapai** (`answeredToday >= currentEffective`): Target hari ini **tidak dirusak** (mempertahankan target lama agar status 'Tercapai (+X)' dan bonus XP yang sudah didapat tidak hilang), dan target baru otomatis berlaku mulai **hari selanjutnya (besok)**.
    - **Sinkronisasi Bonus Instan**: Jika target diturunkan saat belum tercapai dan langsung membuat `answeredToday >= targetBaru`, bonus harian (+50 XP) langsung diklaim jika belum didapat hari ini.
- **`SettingsScreen.kt`**:
  - Kartu pengaturan target harian baru dengan slider (kelipatan 5) dan quick chips (`20`, `30`, `50`, `75`, `100`).
  - Banner informatif: Jika target hari ini sudah tercapai dan pengguna mengatur target baru, muncul pesan: *"Target hari ini (X soal) sudah tercapai! Target baru (Y soal) akan aktif otomatis mulai besok."*
- **`ModernHeaderHUD.kt`**:
  - Penanganan over-target: jika `todayAnswered > dailyGoal` (misal `223 / 20`), indikator berubah menjadi warna hijau bercahaya `palette.masteryMastered` dengan teks pencapaian `"Tercapai (+203)"`.

---

## 3. Modul Custom AI Test (Di Atas Hiragana)

- **Kartu Generator di `MainMenuScreen.kt`**:
  - Aksen `AiPurple` (`#8E24AA`), icon material `Icons.Default.AutoAwesome` (tanpa emoji).
  - Filter: Level JLPT (N5 - N1 / Semua), Question Type (Kanji, Vocab, Sentence, Fill in the blank, Grammar, Soal Cerita).
  - Input tema teks opsional khusus Soal Cerita (jika kosong, auto-randomize).
  - Jumlah soal (1 - 15 soal).
- **Layar Kuis `CustomAiTestScreen.kt`**:
  - Gaya tampilan dinamis per tipe soal.
  - Dialog konfirmasi keluar: *"Keluar dari Tes AI? Progres sesi ini tidak akan disimpan."*
  - Menambah XP ke profil pengguna, tetapi tidak mengubah bobot hafalan database mastery.
  - Reset form filter saat kembali ke Main Menu.

---

## 4. Gamification Hub di Header HUD

- **[XP Capsule]** $\rightarrow$ Membuka **`AchievementsScreen.kt`** (Rarity tiers: Common, Rare, Epic, Legendary).
- **[Streak Capsule]** $\rightarrow$ Membuka **`StreakScreen.kt`** (Hero flame counter, kalender riwayat hari aktif).
- **[Target Capsule]** $\rightarrow$ Membuka **`StatisticsScreen.kt`** (`OverviewStatsCard`, `CharacterMasteryPanel`, distribusi penguasaan, akurasi per mode).

---

## 5. Pedoman Desain & Kualitas UI

1. **Anti-Gepeng & Anti-Overflow**: Selalu gunakan `Modifier.weight(1f)`, batasi `maxLines`, `overflow = TextOverflow.Ellipsis`, tidak ada pemotongan badge.
2. **Animasi Berkelas**: Staggered entrance animation dari `ComposeAnimations.kt` (`EntranceAnimation.BOUNCE_IN_UP`, `FADE_IN_DOWN`).
3. **Fokus Visual**: Setiap layar memiliki Hero Anchor yang langsung menarik fokus pandangan pengguna.
4. **Warna Dinamis**: 100% menggunakan token `LocalObenkyouPalette.current` (tanpa hardcoded white/black). Token rarity (`rarityCommon`, `rarityRare`, `rarityEpic`, `rarityLegendary`) tersentralisasi di `ObenkyouThemePalette`.
5. **Tanpa Emoji**: Hanya menggunakan Material Icons resmi.

---

## 6. Status Verifikasi & Audit Penyelesaian

- [x] **Item 1: Proteksi Double-Award Bonus Sesi**: `TestSession.finish()` mengeksekusi pemberian bonus tepat satu kali. Layar hasil `TestResultScreen` menerima `inputSessionBonus` dan bersifat idempoten saat rotasi layar atau rekomposisi.
- [x] **Item 2: Single Source of Truth Base XP (`XpEngine.kt`)**: Seluruh tabel XP berjenjang (Kanji, Vocab, Kana, Angka, Partikel, Grammar, AI Quiz) terpusat di `XpEngine.getBaseXp(...)` dan `XpEngine.getAiBaseXp(...)`. Ketiga salinan logika inline di layar tes telah dihapus.
- [x] **Item 3: Skema XP Kuis AI**: Menggunakan 25 XP untuk Soal Cerita / Dokkai dan 15 XP untuk soal pilihan ganda / isian rumpang / grammar / vocab / kanji sesuai spesifikasi.
- [x] **Item 4: Standardisasi Guard Sesi Kuis AI**: `CustomAiTestScreen` kini menggunakan `rememberTestSession` dan `rememberTestExitGuard` standar (dialog Resume & dialog Simpan/Buang Progres) yang 100% seragam dengan 6 layar tes lainnya.
- [x] **Item 5: Sentralisasi Token Warna Rarity**: Token warna rarity dipindahkan ke `ObenkyouThemePalette` dan diakses melalui `AchievementRarity.color(palette)`.
- [x] **Item 6: Akurasi Dokumentasi Plan**: Spesifikasi XP model (finit anti-farming + dinamis) dan 12 achievement resmi telah diselaraskan.
- [x] **Item 7: Ekstraksi Engine Achievement**: Model dan evaluasi 12 achievement dipindahkan ke `com.obenkyou.pro.domain.engine.AchievementEngine` serta dibungkus `remember(...)` untuk performa rendering bebas rekomposisi berulang.

