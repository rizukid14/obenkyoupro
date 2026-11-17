import json

with open('scripts/kanji_n5_n3_dump.json', 'r', encoding='utf-8') as f:
    items = json.load(f)

for lvl in ['N5', 'N4', 'N3']:
    lvl_items = [x for x in items if x['jlpt'] == lvl]
    print(f"=== {lvl} (Total: {len(lvl_items)}) ===")
    for x in lvl_items[:30]:
        print(f"{x['kanji']} | ID: {x['meaningId']} | EN: {x['meaningEn']} | Kun: {x['kunyomi']} | On: {x['onyomi']}")
