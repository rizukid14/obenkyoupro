import json
import sys

sys.stdout.reconfigure(encoding='utf-8')

print("Loading JMdict common...")
with open('obenkyou/jmdict_extracted/jmdict-eng-common-3.6.2.json', 'r', encoding='utf-8') as f:
    jmdict = json.load(f)

words = jmdict.get('words', [])
print(f"Total common JMdict words: {len(words)}")

# Index words by individual kanji
kanji_to_compounds = {}

for w in words:
    kanji_entries = w.get('kanji', [])
    kana_entries = w.get('kana', [])
    sense_entries = w.get('sense', [])

    if not kanji_entries or not kana_entries or not sense_entries:
        continue

    word_text = kanji_entries[0].get('text', '')
    reading_kana = kana_entries[0].get('text', '')
    
    # Extract glosses
    glosses = []
    for s in sense_entries:
        for g in s.get('gloss', []):
            t = g.get('text')
            if t:
                glosses.append(t)
    
    meaning_en = ", ".join(glosses[:3])
    if not word_text or not meaning_en:
        continue

    # Find all kanji characters in word_text
    unique_kanji_in_word = set([c for c in word_text if '\u4e00' <= c <= '\u9faf'])
    for k in unique_kanji_in_word:
        if k not in kanji_to_compounds:
            kanji_to_compounds[k] = []
        kanji_to_compounds[k].append({
            'word': word_text,
            'readingKana': reading_kana,
            'meaningEn': meaning_en
        })

print(f"Total kanji with at least one common compound: {len(kanji_to_compounds)}")
sample_u = kanji_to_compounds.get('宇', [])
print(f"Compounds for '宇': {len(sample_u)}")
for c in sample_u[:5]:
    print(" ", c)
