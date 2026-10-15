# Obenkyou Pro — data pipeline (`tools/`)

Script untuk memperkaya aset `app/src/main/assets/databases/obenkyou_pro.db`
tanpa mengubah schema Room (`createFromAsset` mewajibkan entity ↔ schema aset identik —
lihat catatan di bawah).

## `enrich_meaning_id.py`

Mengisi kolom `vocabulary.meaningId` dari kamus **Jitendex Japanese–Indonesian**
(`https://github.com/greyindex/jitendex-yomitan-id`, CC BY-SA 4.0). Sumbernya melokalkan
kata paling sering (top 20% entri JMdict); sisanya tetap Inggris.

- Unduh ZIP rilis ke `tools/sources/jitendex-id.zip` (asset rilis ~70 MB, git-ignored):
  `https://github.com/greyindex/jitendex-yomitan-id/releases/latest/download/jitendex-yomitan-id-common20pct-luna.zip`
- Jalankan: `python tools/enrich_meaning_id.py`
- Idempotent: hanya baris yang glosariumnya terdeteksi Bahasa Indonesia yang diperbarui.

Hasil build terakhir: 3.154 dari 8.138 kata mendapat arti Bahasa Indonesia.

## Catatan schema

App memakai `Room ... .createFromAsset("databases/obenkyou_pro.db")`. Room memvalidasi
schema aset terhadap entity saat runtime. **Menambah kolom/tabel tanpa regenerate aset
dengan schema yang benar akan membuat app gagal buka DB**, jadi pipeline ini hanya
mengubah **data**, bukan struktur. Untuk menambah tabel (mis. `user_profile`,
`test_session`, `vocab_example`), regenerate aset lalu hapus `room_master_table` agar
Room mengadopsi schema baru — dan cocokkan persis dengan output KSP
(`app/build/generated/ksp/**/AppDatabase_Impl.java`).

## Sumber & lisensi

- OpenJLPT (CC BY-SA 4.0) — vocab, kanji, grammar, contoh kalimat
- KANJIDIC2 / JMdict — EDRDG (CC BY-SA 4.0)
- Jitendex Japanese–Indonesian (CC BY-SA 4.0) — arti Bahasa Indonesia
- Tatoeba (CC BY 2.0 FR), KanjiVG (CC BY-SA 3.0)
