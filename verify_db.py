import sqlite3
import sys

sys.stdout.reconfigure(encoding='utf-8')
conn = sqlite3.connect('obenkyou/app/src/main/assets/databases/obenkyou_pro.db')
c = conn.cursor()

tables = ['kanji', 'kanji_compounds', 'vocabulary', 'kana', 'numbers', 'particles', 'grammar', 'user_stats', 'room_master_table']
for table in tables:
    c.execute(f"SELECT count(*) FROM {table}")
    print(f"Table {table}: {c.fetchone()[0]} rows")

c.execute("SELECT kanji, onyomi, kunyomi, meaningId, meaningEn, jlptLevel, grade, strokeCount, nelsonClassic, halpernNjecd, rtkHeisig, skipCode FROM kanji WHERE kanji = '宇'")
print("\nSample Kanji 宇:\n", c.fetchone())

c.execute("SELECT word, readingKana, readingRomaji, meaningEn FROM kanji_compounds WHERE parentKanji = '宇'")
print("\nCompounds for 宇:")
for row in c.fetchall():
    print(" ", row)

c.execute("SELECT jlptLevel, count(*) FROM kanji GROUP BY jlptLevel ORDER BY jlptLevel DESC")
print("\nKanji count by JLPT level:")
for row in c.fetchall():
    print(f"  JLPT N{row[0]}: {row[1]} kanji")

c.execute("SELECT jlptLevel, count(*) FROM vocabulary GROUP BY jlptLevel ORDER BY jlptLevel DESC")
print("\nVocabulary count by JLPT level:")
for row in c.fetchall():
    print(f"  JLPT N{row[0]}: {row[1]} words")

c.execute("SELECT identity_hash FROM room_master_table")
print("\nIdentity Hash:", c.fetchone()[0])
