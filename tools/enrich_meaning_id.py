"""
Enrich `vocabulary.meaningId` (Bahasa Indonesia) from the Jitendex Japanese-Indonesian
Yomitan dictionary (common 20%): https://github.com/greyindex/jitendex-yomitan-id (CC BY-SA 4.0).

Hanya entri yang glosariumnya terdeteksi Bahasa Indonesia yang dipakai. Sisanya dibiarkan
(berarti tetap arti Inggris seperti sebelumnya). Data-only change — schema DB tidak diubah.

Jalankan:  python tools/enrich_meaning_id.py
"""
import os
import re
import sys
import json
import zipfile
import sqlite3

sys.stdout.reconfigure(encoding="utf-8")

ROOT = os.path.dirname(os.path.dirname(os.path.abspath(__file__)))
ZIP = os.path.join(ROOT, "tools", "sources", "jitendex-id.zip")
DB = os.path.join(ROOT, "app", "src", "main", "assets", "databases", "obenkyou_pro.db")


def text_of(node):
    if isinstance(node, str):
        return node
    if isinstance(node, list):
        return " ".join(text_of(x) for x in node)
    if isinstance(node, dict):
        c = node.get("content")
        return text_of(c) if c is not None else ""
    return ""


def glossary_text(defs):
    out = []

    def walk(n):
        if isinstance(n, list):
            for x in n:
                walk(x)
        elif isinstance(n, dict):
            d = n.get("data")
            if isinstance(d, dict) and d.get("content") == "glossary":
                out.append(text_of(n))
            c = n.get("content")
            if c is not None:
                walk(c)

    walk(defs)
    return [g.strip() for g in out if g and g.strip()]


def clean_from_joined(s, max_senses=2, max_len=120):
    parts = [p.strip() for p in s.split(";") if p.strip()]
    joined = re.sub(r"\s+", " ", "; ".join(parts[:max_senses])).strip()
    if len(joined) > max_len:
        joined = joined[:max_len].rsplit(" ", 1)[0].strip() + "…"
    return joined


# Penanda kata fungsi Bahasa Indonesia yang jarang muncul sebagai kata utuh dalam glosa Inggris.
ID_MARKERS = set("""
yang dan atau untuk dengan dari tidak bukan adalah ialah sebuah pada ke di ini itu
sebagai orang melakukan membuat menjadi dalam oleh akan bisa dapat saat ketika tanpa
sangat lebih juga sudah belum harus agar karena sebab maka jika kalau maupun
""".split())


def looks_indonesian(s):
    if not s:
        return False
    toks = re.findall(r"[a-z]+", s.lower())
    return any(t in ID_MARKERS for t in toks)


def main():
    if not os.path.exists(ZIP):
        print("ZIP tidak ada:", ZIP)
        sys.exit(1)

    # term -> list of (reading, seq, text)
    terms = {}
    with zipfile.ZipFile(ZIP) as z:
        banks = [n for n in z.namelist() if n.startswith("term_bank")]
        for n in banks:
            for e in json.loads(z.read(n).decode("utf-8")):
                term, reading, defs, seq = e[0], e[1], e[5], e[6]
                gl = glossary_text(defs)
                if not gl:
                    continue
                terms.setdefault(term, []).append((reading, seq, "; ".join(gl)))
    print(f"kamus: {len(terms)} headword dari {len(banks)} bank")

    con = sqlite3.connect(DB)
    cur = con.cursor()
    rows = list(cur.execute("SELECT id, word, readingKana FROM vocabulary"))

    matched = 0
    detected = 0
    updates = []
    for vid, word, reading in rows:
        cands = terms.get(word)
        if not cands:
            continue
        matched += 1
        pick = None
        for rd, _seq, tx in cands:
            if rd == reading:
                pick = tx
                break
        if pick is None:
            pick = cands[0][2]
        if looks_indonesian(pick):
            detected += 1
            updates.append((clean_from_joined(pick), vid))

    cur.executemany("UPDATE vocabulary SET meaningId = ? WHERE id = ?", updates)
    con.commit()

    print(f"vocab total      : {len(rows)}")
    print(f"cocok di kamus   : {matched}")
    print(f"terdeteksi ID    : {detected}")
    print(f"diupdate         : {len(updates)}")
    con.close()


if __name__ == "__main__":
    main()
