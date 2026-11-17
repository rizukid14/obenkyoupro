import json

with open('scripts/kanji_n5_n3_dump.json', 'r', encoding='utf-8') as f:
    items = json.load(f)

n3 = [x for x in items if x['jlpt'] == 'N3']
print(f"Total N3: {len(n3)}")

id_translated = [x for x in n3 if x['meaningId'].strip().lower() != x['meaningEn'].strip().lower()]
print(f"N3 translated vs untranslated: {len(id_translated)} translated / {len(n3)-len(id_translated)} in English")

for x in id_translated:
    print(f"{x['kanji']}\tID: {x['meaningId']}\tEN: {x['meaningEn']}")
