import sqlite3

conn = sqlite3.connect('app/src/main/assets/databases/obenkyou_pro.db')
c = conn.cursor()
c.execute("SELECT sql FROM sqlite_master WHERE type='table' AND name LIKE '%kanji%'")
for row in c.fetchall():
    print(row[0])

c.execute("SELECT count(*), jlptLevel FROM kanji GROUP BY jlptLevel")
print("Counts by level:", c.fetchall())

c.execute("SELECT kanji, onyomi, kunyomi, meaningId, meaningEn, jlptLevel FROM kanji WHERE jlptLevel IN (5, 4, 3) LIMIT 15")
for row in c.fetchall():
    print(row)
