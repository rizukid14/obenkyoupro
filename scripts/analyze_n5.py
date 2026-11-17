import json

with open('scripts/kanji_n5_n3_dump.json', 'r', encoding='utf-8') as f:
    items = json.load(f)

n5 = [x for x in items if x['jlpt'] == 'N5']
print(f"Total N5: {len(n5)}")
for x in n5:
    print(f"{x['kanji']}\tID: {x['meaningId']}\tEN: {x['meaningEn']}")
