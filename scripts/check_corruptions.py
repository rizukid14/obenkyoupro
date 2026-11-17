import sqlite3
import re

conn = sqlite3.connect('app/src/main/assets/databases/obenkyou_pro.db')
c = conn.cursor()

c.execute("SELECT id, sentenceJa, sentenceKana, translationId FROM vocab_sentences")
rows = c.fetchall()

corrupted_rows = []
for id_, ja, kana, tr in rows:
    if not ja: continue
    # Patterns of corruption:
    # 1. {Kanji|...}reading] e.g. ] at end of bracket
    # 2. {Kanji|reading}reading for multi-character kanji or nouns
    # 3. stray = or ]
    # 4. {Kanji|onyomi}kunyomi e.g. {落|らく}おと
    has_dup = bool(re.search(r'\{([一-龯々]+)\|([ぁ-ん]+)\}\2', ja))
    has_bracket = ']' in ja or '=' in ja
    if has_dup or has_bracket:
        corrupted_rows.append((id_, ja, kana, tr))

print(f"Total corrupted rows found: {len(corrupted_rows)}")
print("ID range:", min(r[0] for r in corrupted_rows), "to", max(r[0] for r in corrupted_rows))

for r in corrupted_rows[:20]:
    print(r[0], r[1])

conn.close()
