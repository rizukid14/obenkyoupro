# -*- coding: utf-8 -*-
import sqlite3

conn = sqlite3.connect('app/src/main/assets/databases/obenkyou_pro.db')
c = conn.cursor()

# 1. Spot check critical previously-faulty kanji
test_kanji = ['間', '当', '放', '押', '乗', '神', '落', '遅', '識', '不', '度', '屋', '洋', '集', '住', '究', '者', '方', '意', '元', '工', '正', '京', '円', '午', '白', '生', '金', '半', '学']

print("=== SPOT CHECK PREVIOUSLY PROBLEMATIC KANJI ===")
for k in test_kanji:
    c.execute("SELECT kanji, jlptLevel, meaningId, meaningEn FROM kanji WHERE kanji = ?", (k,))
    row = c.fetchone()
    print(f"{row[0]} (N{row[1]}): ID='{row[2]}' | EN='{row[3]}'")

# 2. Check meaningEn integrity (make sure none are blank)
c.execute("SELECT count(*) FROM kanji WHERE jlptLevel IN (3, 4, 5) AND (meaningEn IS NULL OR meaningEn = '')")
blank_en = c.fetchone()[0]
print(f"\nBlank meaningEn count (should be 0): {blank_en}")

# 3. Check meaningId integrity (make sure none are blank)
c.execute("SELECT count(*) FROM kanji WHERE jlptLevel IN (3, 4, 5) AND (meaningId IS NULL OR meaningId = '')")
blank_id = c.fetchone()[0]
print(f"Blank meaningId count (should be 0): {blank_id}")

# 4. Check total counts per level
c.execute("SELECT jlptLevel, count(*) FROM kanji WHERE jlptLevel IN (3, 4, 5) GROUP BY jlptLevel")
print(f"Counts per level: {c.fetchall()}")

conn.close()
