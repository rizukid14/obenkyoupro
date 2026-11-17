import sqlite3
import re

conn = sqlite3.connect('app/src/main/assets/databases/obenkyou_pro.db')
c = conn.cursor()

c.execute("SELECT id, sentenceJa, sentenceKana, translationId FROM vocab_sentences WHERE id BETWEEN 6230 AND 6650")
rows = c.fetchall()

print(f"Total rows in range 6230..6650: {len(rows)}")
for id_, ja, kana, tr in rows[:30]:
    if ja:
        print(f"ID {id_}:")
        print(f"  JA  : {ja}")
        print(f"  KANA: {kana}")
        print(f"  ID  : {tr}")

conn.close()
