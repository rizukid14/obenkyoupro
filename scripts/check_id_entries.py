import json

with open('scripts/kanji_n5_n3_dump.json', 'r', encoding='utf-8') as f:
    items = json.load(f)

for lvl in ['N5', 'N4', 'N3']:
    print(f"\n=================== {lvl} INDONESIAN ENTRIES ===================")
    for x in items:
        if x['jlpt'] == lvl:
            # check if meaningId != meaningEn
            if x['meaningId'].strip().lower() != x['meaningEn'].strip().lower():
                print(f"{x['kanji']} | ID: '{x['meaningId']}' | EN: '{x['meaningEn']}'")
