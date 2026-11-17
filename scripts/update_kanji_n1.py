# -*- coding: utf-8 -*-
import sqlite3
import json
import os
import sys

DB_PATH = 'app/src/main/assets/databases/obenkyou_pro.db'
CHECKPOINT_PATH = 'scripts/n1_translated_checkpoint.json'

with open(CHECKPOINT_PATH, 'r', encoding='utf-8') as f:
    checkpoint = json.load(f)

conn = sqlite3.connect(DB_PATH)
c = conn.cursor()

c.execute("SELECT kanji FROM kanji WHERE jlptLevel = 1")
rows = c.fetchall()
print(f"Total N1 Kanji in Database: {len(rows)}")

missing = [k[0] for k in rows if k[0] not in checkpoint]
if missing:
    print(f"ERROR: Missing kanji in checkpoint: {missing}")
    sys.exit(1)

print("Updating N1 Kanji meaningId in database...")
updated_count = 0
for (k,) in rows:
    new_meaning = checkpoint[k]
    c.execute("UPDATE kanji SET meaningId = ? WHERE kanji = ?", (new_meaning, k))
    updated_count += 1

conn.commit()
print(f"Successfully updated and committed {updated_count} N1 kanji in {DB_PATH}!")
conn.close()
