import sqlite3

conn = sqlite3.connect('app/src/main/assets/databases/obenkyou_pro.db')
c = conn.cursor()

c.execute("SELECT id, sentenceJa, sentenceKana, translationId FROM vocab_sentences WHERE id BETWEEN 6610 AND 6625")
for r in c.fetchall():
    print(r[0], r[1], "||", r[2])

conn.close()
