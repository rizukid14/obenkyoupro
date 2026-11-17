# -*- coding: utf-8 -*-
"""
Import script for Kumi-tate seeds into asset database `obenkyou_pro.db`.
"""

import sqlite3
import json
import glob
import os
import sys

sys.stdout.reconfigure(encoding='utf-8')

DB_PATH = 'app/src/main/assets/databases/obenkyou_pro.db'
SEEDS_DIR = 'scripts/kumitate_seeds'

conn = sqlite3.connect(DB_PATH)
c = conn.cursor()

# 1. Create table if not exists
c.execute("""
CREATE TABLE IF NOT EXISTS kumitate_sentences (
    id INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
    grammarId TEXT NOT NULL,
    jlptLevel INTEGER NOT NULL,
    patternTitle TEXT NOT NULL,
    patternFormula TEXT NOT NULL,
    sentenceJa TEXT NOT NULL,
    sentenceKana TEXT NOT NULL,
    sentenceRomaji TEXT NOT NULL,
    translationId TEXT NOT NULL,
    situation TEXT NOT NULL,
    chunksJson TEXT NOT NULL,
    orderIndex INTEGER NOT NULL
)
""")
c.execute("CREATE INDEX IF NOT EXISTS index_kumitate_sentences_grammarId ON kumitate_sentences (grammarId)")
c.execute("CREATE INDEX IF NOT EXISTS index_kumitate_sentences_jlptLevel ON kumitate_sentences (jlptLevel)")

# 2. Iterate seed json files
seed_files = glob.glob(os.path.join(SEEDS_DIR, "*.json"))
print(f"Found {len(seed_files)} seed file(s) in {SEEDS_DIR}")

total_imported = 0
for sf in seed_files:
    with open(sf, "r", encoding="utf-8") as f:
        data = json.load(f)
        
    grammar_id = data["grammarId"]
    jlpt_level = data["jlptLevel"]
    pattern_title = data["patternTitle"]
    pattern_formula = data["patternFormula"]
    
    # Delete existing entries for this grammarId to allow idempotent updates
    c.execute("DELETE FROM kumitate_sentences WHERE grammarId = ?", (grammar_id,))
    
    rows = []
    for item in data["sentences"]:
        rows.append((
            grammar_id,
            jlpt_level,
            pattern_title,
            pattern_formula,
            item["sentenceJa"],
            item["sentenceKana"],
            item["sentenceRomaji"],
            item["translationId"],
            item["situation"],
            json.dumps(item["chunks"], ensure_ascii=False),
            item["orderIndex"]
        ))
        
    c.executemany("""
    INSERT INTO kumitate_sentences (
        grammarId, jlptLevel, patternTitle, patternFormula,
        sentenceJa, sentenceKana, sentenceRomaji, translationId,
        situation, chunksJson, orderIndex
    ) VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)
    """, rows)
    
    print(f"Imported {len(rows)} sentences for {grammar_id} ({pattern_title})")
    total_imported += len(rows)

conn.commit()

# Verify count
cnt = c.execute("SELECT COUNT(*) FROM kumitate_sentences").fetchone()[0]
print(f"Total rows in kumitate_sentences: {cnt}")
conn.close()
