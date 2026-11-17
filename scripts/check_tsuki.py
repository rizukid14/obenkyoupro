import sqlite3
import re

conn = sqlite3.connect('app/src/main/assets/databases/obenkyou_pro.db')
c = conn.cursor()

c.execute("SELECT id, sentenceJa FROM vocab_sentences WHERE sentenceJa LIKE '%{月|%'")
rows = c.fetchall()
for id_, ja in rows:
    # check if followed by つき or げつ or がつ
    m = re.findall(r'\{月\|([^}]+)\}([ぁ-ん]+)', ja)
    if m:
        print(id_, ja, m)

conn.close()
