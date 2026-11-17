import json
import re

with open('scripts/kanji_n5_n3_dump.json', 'r', encoding='utf-8') as f:
    items = json.load(f)

# Common english words that appear in EDICT meanings
english_words = {
    'the', 'of', 'and', 'in', 'to', 'a', 'is', 'that', 'for', 'it', 'as', 'was', 'with', 'be', 'by', 'on', 'not',
    'he', 'i', 'this', 'are', 'or', 'his', 'from', 'at', 'which', 'but', 'more', 'an', 'one', 'all', 'we', 'also',
    'has', 'have', 'radical', 'counter', 'years', 'old', 'sign', 'chinese', 'zodiac', 'person', 'enter', 'two',
    'three', 'four', 'five', 'six', 'seven', 'eight', 'nine', 'ten', 'mouth', 'evening', 'cut', 'few', 'little',
    'child', 'tree', 'stone', 'water', 'fire', 'king', 'public', 'generation', 'world', 'substitute', 'pull',
    'push', 'change', 'heaven', 'heavens', 'sky', 'day', 'sun', 'month', 'moon', 'soil', 'earth', 'ground',
    'mountain', 'river', 'stream', 'hand', 'dog', 'cow', 'winter', 'summer', 'spring', 'autumn', 'wide', 'use'
}

stats = {'N5': {'total': 0, 'english': 0, 'indonesian': 0},
         'N4': {'total': 0, 'english': 0, 'indonesian': 0},
         'N3': {'total': 0, 'english': 0, 'indonesian': 0}}

english_entries = []

for item in items:
    lvl = item['jlpt']
    stats[lvl]['total'] += 1
    m_id = item['meaningId'].strip()
    m_en = item['meaningEn'].strip()
    
    # Check if identical to meaningEn
    is_identical = (m_id.lower() == m_en.lower())
    
    # Tokenize words
    tokens = set(re.findall(r'[a-zA-Z]+', m_id.lower()))
    matches = tokens.intersection(english_words)
    
    if is_identical or len(matches) >= 2 or (len(tokens) == 1 and list(tokens)[0] in english_words):
        stats[lvl]['english'] += 1
        english_entries.append(item)
    else:
        stats[lvl]['indonesian'] += 1

print("Stats:")
for lvl, s in stats.items():
    print(f"{lvl}: Total={s['total']}, Likely English={s['english']} ({s['english']/s['total']*100:.1f}%), Indonesian={s['indonesian']}")

print(f"\nTotal English in N5-N3: {len(english_entries)} / {len(items)}")
