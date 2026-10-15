"""
Isi sisa `vocabulary.meaningId` yang MASIH Bahasa Inggris dengan terjemahan EN→ID
via MyMemory (keyless).

- Prioritas level dasar dulu (N5 -> N1).
- Cache di `tools/cache/en-id.json` (resumable) + flush ke DB berkala,
  jadi progres tetap tersimpan walau dihentikan di tengah.
- Kalau limit harian kena, skrip berhenti rapi; jalankan lagi nanti untuk lanjut.

Jalankan:  python tools/translate_en_id.py
"""
import os
import re
import sys
import json
import time
import sqlite3
import urllib.parse
import urllib.request

sys.stdout.reconfigure(encoding="utf-8")

ROOT = os.path.dirname(os.path.dirname(os.path.abspath(__file__)))
DB = os.path.join(ROOT, "app", "src", "main", "assets", "databases", "obenkyou_pro.db")
CACHE_DIR = os.path.join(ROOT, "tools", "cache")
CACHE = os.path.join(CACHE_DIR, "en-id.json")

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


def clean(s, max_len=120):
    s = re.sub(r"\s+", " ", s).strip().strip(".;,")
    if len(s) > max_len:
        s = s[:max_len].rsplit(" ", 1)[0].strip() + "…"
    return s


def load_cache():
    if os.path.exists(CACHE):
        with open(CACHE, encoding="utf-8") as f:
            return json.load(f)
    return {}


def save_cache(cache):
    os.makedirs(CACHE_DIR, exist_ok=True)
    with open(CACHE, "w", encoding="utf-8") as f:
        json.dump(cache, f, ensure_ascii=False)


def mm_batch(items):
    q = " ||| ".join(items)
    url = ("https://api.mymemory.translated.net/get?q="
           + urllib.parse.quote(q) + "&langpair=en|id")
    req = urllib.request.Request(url, headers={"User-Agent": "curl/8"})
    raw = urllib.request.urlopen(req, timeout=25).read().decode("utf-8", "replace")
    r = json.loads(raw)
    text = r.get("responseData", {}).get("translatedText", "")
    if "LIMIT" in text.upper() or "TOO MANY" in text.upper():
        return None
    parts = [p.strip() for p in text.split("|||")]
    if len(parts) != len(items):
        return None
    return parts


def main():
    con = sqlite3.connect(DB)
    cur = con.cursor()
    rows = list(cur.execute("SELECT id, meaningEn, meaningId, jlptLevel FROM vocabulary"))

    # Glosa target, urut level dasar dulu (N5=5 .. N1=1)
    ordered = sorted(rows, key=lambda r: -(r[3] or 0))
    todo = [en for (_id, en, mid, _l) in ordered if en and not looks_indonesian(mid or "")]
    uniq = list(dict.fromkeys(todo))
    cache = load_cache()
    pending = [s for s in uniq if s not in cache]

    batches, cur_b, cur_len = [], [], 0
    for s in pending:
        add = len(s) + 6
        if cur_b and cur_len + add > 480:
            batches.append(cur_b)
            cur_b, cur_len = [], 0
        cur_b.append(s)
        cur_len += add
    if cur_b:
        batches.append(cur_b)

    print(f"baris Inggris: {len(todo)} | unik perlu: {len(pending)} | batch: {len(batches)}", flush=True)

    done_ids = set()

    def flush_db():
        upd = []
        for vid, en, mid, _l in rows:
            if vid in done_ids:
                continue
            if en in cache and not looks_indonesian(mid or ""):
                t = clean(cache[en])
                if t and t.lower() != en.lower():
                    upd.append((t, vid))
                    done_ids.add(vid)
        if upd:
            cur.executemany("UPDATE vocabulary SET meaningId = ? WHERE id = ?", upd)
            con.commit()
        return len(upd)

    ok = fail = updated = 0
    for i, b in enumerate(batches):
        try:
            res = mm_batch(b)
        except Exception:
            res = None
        if res is None:
            fail += 1
        else:
            ok += 1
            for src, dst in zip(b, res):
                cache[src] = dst

        if i % 25 == 0:
            save_cache(cache)
            updated += flush_db()
            print(f"  {i}/{len(batches)} ok={ok} fail={fail} updated={updated}", flush=True)

        if fail >= 12 and ok == 0:
            print("  -> limit/kegagalan beruntun; berhenti.", flush=True)
            break
        time.sleep(1.0)

    save_cache(cache)
    updated += flush_db()
    con.close()
    print(f"selesai: ok={ok} fail={fail} updated_total={updated}", flush=True)


if __name__ == "__main__":
    main()
