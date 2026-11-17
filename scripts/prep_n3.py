import json

with open('scripts/kanji_n5_n3_dump.json', 'r', encoding='utf-8') as f:
    items = json.load(f)

n3 = [x for x in items if x['jlpt'] == 'N3']
print("Total N3:", len(n3))

# Print first 50 with their current details
for x in n3[:50]:
    print(f"'{x['kanji']}': '{x['meaningEn']}',  # on: {x['onyomi']}, kun: {x['kunyomi']}")
