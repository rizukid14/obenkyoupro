import sqlite3

conn = sqlite3.connect('app/src/main/assets/databases/obenkyou_pro.db')
c = conn.cursor()
c.execute("SELECT * FROM kanji WHERE kanji = '月'")
print("kanji row:", c.fetchall())

c.execute("SELECT * FROM vocabulary WHERE kanji = '月' OR word = '月' OR kana = 'つき'")
print("vocabulary rows:", c.fetchall())
conn.close()
