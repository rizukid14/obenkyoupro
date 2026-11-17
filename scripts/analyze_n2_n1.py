import sqlite3
import json
import re

conn = sqlite3.connect('app/src/main/assets/databases/obenkyou_pro.db')
c = conn.cursor()

c.execute("SELECT kanji, jlptLevel, meaningId, meaningEn, onyomi, kunyomi FROM kanji WHERE jlptLevel IN (1, 2)")
rows = c.fetchall()

n2 = [r for r in rows if r[1] == 2]
n1 = [r for r in rows if r[1] == 1]

print(f"Total N2: {len(n2)}")
print(f"Total N1: {len(n1)}")

english_words = {
    'the', 'of', 'and', 'in', 'to', 'a', 'is', 'that', 'for', 'it', 'as', 'was', 'with', 'be', 'by', 'on', 'not',
    'radical', 'counter', 'years', 'old', 'person', 'enter', 'two', 'three', 'four', 'five', 'six', 'seven', 'eight',
    'nine', 'ten', 'mouth', 'hand', 'day', 'sun', 'moon', 'water', 'fire', 'soil', 'wood', 'mountain', 'river'
}

for name, dataset in [('N2', n2), ('N1', n1)]:
    same_as_en = 0
    likely_en = 0
    id_count = 0
    sample_id = []
    sample_en = []
    
    for r in dataset:
        m_id = r[2].strip()
        m_en = r[3].strip()
        tokens = set(re.findall(r'[a-zA-Z]+', m_id.lower()))
        if m_id.lower() == m_en.lower():
            same_as_en += 1
            likely_en += 1
            if len(sample_en) < 5:
                sample_en.append((r[0], m_id, m_en))
        elif len(tokens.intersection(english_words)) >= 1 or any(len(t) > 3 for t in tokens if t in ['with', 'from', 'have', 'make', 'take', 'come', 'give', 'look']):
            likely_en += 1
            if len(sample_en) < 5:
                sample_en.append((r[0], m_id, m_en))
        else:
            id_count += 1
            if len(sample_id) < 15:
                sample_id.append((r[0], m_id, m_en))
                
    print(f"\n=== {name} Statistics ===")
    print(f"Total: {len(dataset)}")
    print(f"Identical to English: {same_as_en} ({same_as_en/len(dataset)*100:.1f}%)")
    print(f"Likely English: {likely_en} ({likely_en/len(dataset)*100:.1f}%)")
    print(f"Indonesian: {id_count} ({id_count/len(dataset)*100:.1f}%)")
    print(f"Sample Indonesian entries:")
    for s in sample_id:
        print(f"  {s[0]}: ID='{s[1]}' | EN='{s[2]}'")

conn.close()
