import sqlite3
import json

conn = sqlite3.connect('app/src/main/assets/databases/obenkyou_pro.db')
c = conn.cursor()

c.execute("""
    SELECT kanji, jlptLevel, meaningId, meaningEn, onyomi, kunyomi 
    FROM kanji 
    WHERE jlptLevel IN (3, 4, 5)
    ORDER BY jlptLevel DESC, strokeCount ASC
""")
rows = c.fetchall()

print(f"Total N5-N3 Kanji: {len(rows)}")

items = []
for r in rows:
    items.append({
        'kanji': r[0],
        'jlpt': f"N{r[1]}",
        'meaningId': r[2],
        'meaningEn': r[3],
        'onyomi': r[4],
        'kunyomi': r[5]
    })

with open('scripts/kanji_n5_n3_dump.json', 'w', encoding='utf-8') as f:
    json.dump(items, f, ensure_ascii=False, indent=2)

print("Dumped to scripts/kanji_n5_n3_dump.json")
