# -*- coding: utf-8 -*-
import sqlite3

conn = sqlite3.connect('app/src/main/assets/databases/obenkyou_pro.db')
c = conn.cursor()

# 1. Spot check N2 kanji
test_kanji = ['毛', '練', '固', '軍', '身', '低', '胸', '童', '雲', '森', '短', '無', '焼', '喫', '鍵', '鼻', '輪', '橋', '濃', '薄']

print("=== SPOT CHECK N2 KANJI ===")
for k in test_kanji:
    c.execute("SELECT kanji, jlptLevel, meaningId, meaningEn FROM kanji WHERE kanji = ?", (k,))
    row = c.fetchone()
    print(f"{row[0]} (N{row[1]}): ID='{row[2]}' | EN='{row[3]}'")

# 2. Check blank fields
c.execute("SELECT count(*) FROM kanji WHERE jlptLevel = 2 AND (meaningEn IS NULL OR meaningEn = '')")
print(f"\nBlank meaningEn in N2: {c.fetchone()[0]}")

c.execute("SELECT count(*) FROM kanji WHERE jlptLevel = 2 AND (meaningId IS NULL OR meaningId = '')")
print(f"Blank meaningId in N2: {c.fetchone()[0]}")

# 3. Check table counts
for t in ['kanji', 'vocabulary', 'kumitate_sentences']:
    c.execute(f"SELECT count(*) FROM {t}")
    print(f"Table '{t}' count: {c.fetchone()[0]}")

conn.close()
