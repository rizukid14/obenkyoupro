# -*- coding: utf-8 -*-
"""
Builder & Exporter for:
- DAILY CONVO (g_daily_01, jlptLevel = 10, 64 items)
- BIZ CONVO   (g_biz_01,   jlptLevel = 20, 64 items)
"""

import json
import re
import os
import sys

sys.stdout.reconfigure(encoding='utf-8')

from data_daily_convo import DAILY_ITEMS, MORE_DAILY_ITEMS
from data_daily_items_31_64 import DAILY_ITEMS_31_64
from data_biz_items_1_32 import BIZ_ITEMS_1_32
from data_biz_items_33_64 import BIZ_ITEMS_33_64

SEEDS_DIR = "scripts/kumitate_seeds"
os.makedirs(SEEDS_DIR, exist_ok=True)

daily_list = DAILY_ITEMS + MORE_DAILY_ITEMS + DAILY_ITEMS_31_64
biz_list = BIZ_ITEMS_1_32 + BIZ_ITEMS_33_64

print(f"Daily items count: {len(daily_list)}")
print(f"Biz items count: {len(biz_list)}")

def build_dataset(items, grammar_id, jlpt_level, title, formula, out_filename):
    sentences = []
    for idx, item in enumerate(items, 1):
        sentences.append({
            "orderIndex": idx,
            "sentenceJa": item["sentenceJa"],
            "sentenceKana": item["sentenceKana"],
            "sentenceRomaji": item["sentenceRomaji"],
            "translationId": item["translationId"],
            "situation": item["situation"],
            "chunks": item["chunks"]
        })
    
    data = {
        "grammarId": grammar_id,
        "jlptLevel": jlpt_level,
        "patternTitle": title,
        "patternFormula": formula,
        "sentences": sentences
    }
    
    out_path = os.path.join(SEEDS_DIR, out_filename)
    with open(out_path, "w", encoding="utf-8") as f:
        json.dump(data, f, ensure_ascii=False, indent=2)
    print(f"Wrote {len(sentences)} items to {out_path}")

build_dataset(
    daily_list,
    "g_daily_01",
    10,
    "Daily Japanese (Percakapan Sehari-hari)",
    "Ekspresi & Kosakata Alami Percakapan Jepang Sehari-hari",
    "g_daily_01.json"
)

build_dataset(
    biz_list,
    "g_biz_01",
    20,
    "Business Japanese (Bahasa Jepang Kantor & Bisnis)",
    "Keigo Otentik (Sonkeigo, Kenjougo, Teineigo) & Etika Bisnis",
    "g_biz_01.json"
)

print("Export completed successfully!")
