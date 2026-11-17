# -*- coding: utf-8 -*-
import sqlite3
import sys
import os

sys.path.insert(0, os.path.abspath('scripts'))
from build_n2_lexicon import N2_MAP

DB_PATH = 'app/src/main/assets/databases/obenkyou_pro.db'
conn = sqlite3.connect(DB_PATH)
c = conn.cursor()

c.execute("SELECT kanji FROM kanji WHERE jlptLevel = 2")
rows = c.fetchall()
print(f"Total N2 Kanji in Database: {len(rows)}")

missing = [k[0] for k in rows if k[0] not in N2_MAP]
if missing:
    print(f"ERROR: Missing kanji in N2_MAP: {missing}")
    sys.exit(1)

print("Updating N2 Kanji meaningId in database...")
updated_count = 0
for (k,) in rows:
    new_meaning = N2_MAP[k]
    c.execute("UPDATE kanji SET meaningId = ? WHERE kanji = ?", (new_meaning, k))
    updated_count += 1

conn.commit()
print(f"Successfully updated and committed {updated_count} N2 kanji in {DB_PATH}!")
conn.close()
