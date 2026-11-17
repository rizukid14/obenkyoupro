import sqlite3

conn = sqlite3.connect('app/src/main/assets/databases/obenkyou_pro.db')
c = conn.cursor()

c.execute("SELECT name FROM sqlite_master WHERE type='table'")
tables = [row[0] for row in c.fetchall() if not row[0].startswith('sqlite_')]

for table in tables:
    c.execute(f"PRAGMA table_info({table})")
    cols = [row[1] for row in c.fetchall()]
    for col in cols:
        try:
            c.execute(f"SELECT rowid, * FROM {table} WHERE CAST({col} AS TEXT) LIKE '%月つき%'")
            matches = c.fetchall()
            if matches:
                print(f"MATCH IN TABLE {table}, COLUMN {col} ({len(matches)} matches):")
                for m in matches:
                    print(m)
        except Exception as e:
            pass

conn.close()
