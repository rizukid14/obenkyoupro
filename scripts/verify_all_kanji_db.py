# -*- coding: utf-8 -*-
import sqlite3

conn = sqlite3.connect('app/src/main/assets/databases/obenkyou_pro.db')
c = conn.cursor()

print("=== OVERALL DATABASE VERIFICATION (ALL JLPT LEVELS N5-N1) ===")

c.execute("SELECT jlptLevel, count(*) FROM kanji GROUP BY jlptLevel ORDER BY jlptLevel DESC")
levels = c.fetchall()
total_kanji = sum(count for _, count in levels)
print("Distribution per level:")
for lvl, count in levels:
    print(f"  JLPT N{lvl}: {count} kanji")
print(f"Total Kanji in DB: {total_kanji}")

# Check blank fields
c.execute("SELECT count(*) FROM kanji WHERE meaningId IS NULL OR meaningId = ''")
blank_id = c.fetchone()[0]
print(f"\nBlank meaningId across ALL levels: {blank_id}")

c.execute("SELECT count(*) FROM kanji WHERE meaningEn IS NULL OR meaningEn = ''")
blank_en = c.fetchone()[0]
print(f"Blank meaningEn across ALL levels: {blank_en}")

# Spot check across all levels
samples = [
    (5, '間', 'Antara, Jeda, Jarak, Waktu'),
    (5, '円', 'Yen, Lingkaran, Bulat'),
    (4, '不', 'Tidak, Bukan (Awalan Negatif)'),
    (4, '屋', 'Toko, Rumah, Atap'),
    (3, '当', 'Tepat, Mengenai, Menghantam, Cocok'),
    (3, '放', 'Melepaskan, Membebaskan, Menyiarkan'),
    (2, '毛', 'Bulu, Rambut'),
    (2, '練', 'Berlatih, Mengasah, Menempa'),
    (1, '是', 'Kebenaran, Benar, Keadilan'),
    (1, '詳', 'Rinci, Detail, Mengetahui dengan Jelas'),
    (1, '迫', 'Mendesak, Menekan, Mendekat'),
    (1, '輩', 'Rekan, Angkatan, Golongan')
]

print("\n=== CROSS-LEVEL SPOT CHECK ===")
for lvl, k, expected in samples:
    c.execute("SELECT meaningId, meaningEn FROM kanji WHERE kanji = ?", (k,))
    row = c.fetchone()
    print(f"[{k}] (N{lvl}): ID='{row[0]}' | EN='{row[1]}'")

# Check other tables
for t in ['kumitate_sentences', 'vocabulary', 'kanji_compounds']:
    c.execute(f"SELECT count(*) FROM {t}")
    print(f"\nTable '{t}' count: {c.fetchone()[0]}")

conn.close()
