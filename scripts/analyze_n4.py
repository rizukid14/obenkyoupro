import json

with open('scripts/kanji_n5_n3_dump.json', 'r', encoding='utf-8') as f:
    items = json.load(f)

n4 = [x for x in items if x['jlpt'] == 'N4']
print(f"Total N4: {len(n4)}")

for x in n4:
    print(f"{x['kanji']}\tID: {x['meaningId']}\tEN: {x['meaningEn']}")
