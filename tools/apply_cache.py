"""
Terapkan cache terjemahan EN->ID (`tools/cache/en-id.json`) ke `vocabulary.meaningId`.
Hasil MT diperlakukan sebagai Bahasa Indonesia (tidak digerbangi heuristik pendeteksi).
"""
import os
import re
import sys
import json
import sqlite3

sys.stdout.reconfigure(encoding="utf-8")

ROOT = os.path.dirname(os.path.dirname(os.path.abspath(__file__)))
DB = os.path.join(ROOT, "app", "src", "main", "assets", "databases", "obenkyou_pro.db")
CACHE = os.path.join(ROOT, "tools", "cache", "en-id.json")

ID_MARKERS = set("""
yang dan atau untuk dengan dari tidak bukan adalah ialah sebuah pada ke di ini itu
sebagai orang melakukan membuat menjadi dalam oleh akan bisa dapat saat ketika tanpa
sangat lebih juga sudah belum harus agar karena sebab maka jika kalau maupun
""".split())


def looks_indonesian(s):
    if not s:
        return False
    return any(t in ID_MARKERS for t in re.findall(r"[a-z]+", s.lower()))


def clean(s, max_len=120):
    s = re.sub(r"\s+", " ", s).strip().strip(".;,")
    if len(s) > max_len:
        s = s[:max_len].rsplit(" ", 1)[0].strip() + "…"
    return s


def main():
    cache = json.load(open(CACHE, encoding="utf-8")) if os.path.exists(CACHE) else {}
    con = sqlite3.connect(DB)
    cur = con.cursor()
    rows = list(cur.execute("SELECT id, meaningEn, meaningId FROM vocabulary"))
    upd = []
    for vid, en, mid in rows:
        if en in cache and not looks_indonesian(mid or ""):
            t = clean(cache[en])
            if t and t.lower() != en.lower():
                upd.append((t, vid))
    cur.executemany("UPDATE vocabulary SET meaningId = ? WHERE id = ?", upd)
    con.commit()
    print("diterapkan:", len(upd), "dari cache", len(cache))
    con.close()


if __name__ == "__main__":
    main()
