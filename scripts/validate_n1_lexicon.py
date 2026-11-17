# -*- coding: utf-8 -*-
import json
import re

with open('scripts/n1_translated_checkpoint.json', 'r', encoding='utf-8') as f:
    checkpoint = json.load(f)

with open('scripts/n1_kanji_dump.json', 'r', encoding='utf-8') as f:
    items = json.load(f)

print(f"Total N1 Items: {len(items)}")
print(f"Total in Checkpoint: {len(checkpoint)}")

# Missing check
missing = [x['kanji'] for x in items if x['kanji'] not in checkpoint]
print(f"Missing count: {len(missing)}")

# English word check
english_words = {'the', 'of', 'and', 'in', 'to', 'a', 'is', 'that', 'for', 'it', 'as', 'was', 'with', 'be', 'by', 'on', 'not', 'radical', 'counter'}

warnings = []
for k, v in checkpoint.items():
    if not v.strip():
        warnings.append((k, 'EMPTY'))
    tokens = set(re.findall(r'[a-zA-Z]+', v.lower()))
    matches = tokens.intersection(english_words)
    if matches:
        warnings.append((k, f'English words: {matches} in "{v}"'))

print(f"Lint Warnings: {len(warnings)}")
for w in warnings:
    print(w)

# Spot check critical kanji
test_kanji = ['是', '詳', '迫', '輩', '暇', '端', '丁', '里', '善', '視', '修', '看', '街', '覧', '宙']
print("\n=== SPOT CHECK CRITICAL N1 KANJI ===")
for k in test_kanji:
    print(f"{k}: '{checkpoint.get(k)}'")
