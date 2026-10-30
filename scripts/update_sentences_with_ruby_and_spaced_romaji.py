# -*- coding: utf-8 -*-
"""
Update all 16,276 sentences in `vocab_sentences` with:
1. Precise ruby `{Kanji|furigana}` in `sentenceJa` (furigana exactly over kanji)
2. Naturally spaced Romaji in `sentenceRomaji`
3. Clean situations without comma-less run-on synonyms
"""

import sqlite3
import re
import sys

sys.stdout.reconfigure(encoding='utf-8')

KANA_ROMAJI = {
    'あ': 'a', 'い': 'i', 'う': 'u', 'え': 'e', 'お': 'o',
    'か': 'ka', 'き': 'ki', 'く': 'ku', 'け': 'ke', 'こ': 'ko',
    'さ': 'sa', 'し': 'shi', 'す': 'su', 'せ': 'se', 'そ': 'so',
    'た': 'ta', 'ち': 'chi', 'つ': 'tsu', 'て': 'te', 'と': 'to',
    'な': 'na', 'に': 'ni', 'ぬ': 'nu', 'ね': 'ne', 'の': 'no',
    'は': 'ha', 'ひ': 'hi', 'ふ': 'fu', 'へ': 'he', 'ほ': 'ho',
    'ま': 'ma', 'み': 'mi', 'む': 'mu', 'め': 'me', 'も': 'mo',
    'や': 'ya', 'ゆ': 'yu', 'よ': 'yo',
    'ら': 'ra', 'り': 'ri', 'る': 'ru', 'れ': 're', 'ろ': 'ro',
    'わ': 'wa', 'を': 'o', 'ん': 'n',
    'が': 'ga', 'ぎ': 'gi', 'ぐ': 'gu', 'げ': 'ge', 'ご': 'go',
    'ざ': 'za', 'じ': 'ji', 'ず': 'zu', 'ぜ': 'ze', 'ぞ': 'zo',
    'だ': 'da', 'ぢ': 'ji', 'づ': 'zu', 'で': 'de', 'ど': 'do',
    'ば': 'ba', 'び': 'bi', 'ぶ': 'bu', 'べ': 'be', 'ぼ': 'bo',
    'ぱ': 'pa', 'ぴ': 'pi', 'ぷ': 'pu', 'ぺ': 'pe', 'ぽ': 'po',
    'きゃ': 'kya', 'きゅ': 'kyu', 'きょ': 'kyo',
    'しゃ': 'sha', 'しゅ': 'shu', 'しょ': 'sho',
    'ちゃ': 'cha', 'ちゅ': 'chu', 'ちょ': 'cho',
    'にゃ': 'nya', 'にゅ': 'nyu', 'にょ': 'nyo',
    'ひゃ': 'hya', 'ひゅ': 'hyu', 'ひょ': 'hyo',
    'みゃ': 'mya', 'みゅ': 'myu', 'みょ': 'myo',
    'りゃ': 'rya', 'りゅ': 'ryu', 'りょ': 'ryo',
    'ぎゃ': 'gya', 'ぎゅ': 'gyu', 'ぎょ': 'gyo',
    'じゃ': 'ja', 'じゅ': 'ju', 'じょ': 'jo',
    'びゃ': 'bya', 'びゅ': 'byu', 'びょ': 'byo',
    'ぴゃ': 'pya', 'ぴゅ': 'pyu', 'ぴょ': 'pyo',
}
for hira, rom in list(KANA_ROMAJI.items()):
    kata = "".join(chr(ord(c) + 96) if 'ぁ' <= c <= 'ん' else c for c in hira)
    KANA_ROMAJI[kata] = rom

def is_kanji(ch):
    return '\u4e00' <= ch <= '\u9faf' or ch == '々'

def to_hiragana(text):
    return "".join(chr(ord(c) - 96) if '\u30a0' <= c <= '\u30ff' else c for c in text)

def robust_align_ruby(sentence_ja, sentence_kana):
    clean_ja = re.sub(r'\{([^|}]+)\|[^}]+\}', r'\1', sentence_ja)
    if not clean_ja or not sentence_kana:
        return clean_ja or ""
    if not any(is_kanji(c) for c in clean_ja):
        return clean_ja

    tokens = []
    i = 0
    while i < len(clean_ja):
        if is_kanji(clean_ja[i]):
            start = i
            while i < len(clean_ja) and is_kanji(clean_ja[i]):
                i += 1
            tokens.append(('KANJI', clean_ja[start:i]))
        else:
            start = i
            while i < len(clean_ja) and not is_kanji(clean_ja[i]):
                i += 1
            tokens.append(('TEXT', clean_ja[start:i]))

    hira_kana = to_hiragana(sentence_kana)
    k_idx = 0
    result = []

    for t_idx, (t_type, t_val) in enumerate(tokens):
        if t_type == 'TEXT':
            for ch in t_val:
                ch_h = to_hiragana(ch)
                if k_idx < len(hira_kana):
                    if hira_kana[k_idx] == ch_h or (ch in '、。' and hira_kana[k_idx] in '、。,. '):
                        k_idx += 1
                    elif ch in ' 、。,.' and hira_kana[k_idx] not in ' 、。,.' :
                        pass
                    elif k_idx + 1 < len(hira_kana) and hira_kana[k_idx+1] == ch_h:
                        k_idx += 2
            result.append(t_val)
        else:
            if t_idx + 1 < len(tokens):
                next_text = tokens[t_idx + 1][1]
                anchor = next_text[0]
                anchor_h = to_hiragana(anchor)
                anchor_sub = to_hiragana(next_text[:min(3, len(next_text))]).replace('、', '').replace('。', '')
                if not anchor_sub:
                    anchor_sub = anchor_h

                min_len = len(t_val)
                search_start = k_idx + min_len
                found_pos = -1
                
                for pos in range(search_start, len(hira_kana)):
                    if hira_kana.startswith(anchor_sub, pos) or hira_kana[pos] == anchor_h:
                        found_pos = pos
                        break
                
                if found_pos == -1:
                    for pos in range(k_idx + 1, len(hira_kana)):
                        if hira_kana.startswith(anchor_sub, pos) or hira_kana[pos] == anchor_h:
                            found_pos = pos
                            break

                if found_pos != -1:
                    furigana = sentence_kana[k_idx:found_pos]
                    k_idx = found_pos
                else:
                    furigana = ""
            else:
                furigana = sentence_kana[k_idx:]
                k_idx = len(sentence_kana)

            if furigana:
                result.append(f"{{{t_val}|{furigana}}}")
            else:
                result.append(t_val)

    return "".join(result)

def kana_to_romaji_pure(text):
    if not text:
        return ""
    res = []
    i = 0
    t = text
    while i < len(t):
        if i + 1 < len(t) and t[i:i+2] in KANA_ROMAJI:
            res.append(KANA_ROMAJI[t[i:i+2]])
            i += 2
        elif t[i] in ('っ', 'ッ'):
            if i + 1 < len(t):
                nxt = kana_to_romaji_pure(t[i+1:i+2])
                res.append(nxt[:1] if nxt else 't')
            else:
                res.append('t')
            i += 1
        elif t[i] == 'ー':
            if res and res[-1][-1] in 'aiueo':
                res.append(res[-1][-1])
            i += 1
        elif t[i] in KANA_ROMAJI:
            res.append(KANA_ROMAJI[t[i]])
            i += 1
        else:
            res.append(t[i])
            i += 1
    return "".join(res)

def clean_spaced_romaji_from_kana(sentence_kana):
    # Produce natural spaced romaji from pure kana reading
    # Separate particles: は(wa), が(ga), を(o), に(ni), で(de), と(to), も(mo), の(no), から(kara), まで(made), より(yori), へ(e)
    # Common grammar patterns
    text = to_hiragana(sentence_kana)
    
    # Replace particles when at word boundaries
    # Split text into chunks
    particles = ['から', 'まで', 'より', 'ので', 'のに', 'けど', 'は', 'が', 'を', 'に', 'で', 'と', 'も', 'の', 'へ', 'な']
    
    # Tokenize kana by scanning
    tokens = []
    i = 0
    curr = ""
    while i < len(text):
        matched_p = None
        for p in ['から', 'まで', 'より', 'ので', 'のに', 'けど']:
            if text.startswith(p, i) and curr:
                matched_p = p
                break
        if not matched_p:
            for p in ['は', 'が', 'を', 'に', 'で', 'と', 'も', 'の', 'へ', 'な']:
                if text.startswith(p, i) and curr:
                    # check if next is not a geminate/small kana
                    if i + 1 == len(text) or text[i+1] not in 'ゃゅょぁぃぅぇぉっ、。':
                        matched_p = p
                        break
        
        if matched_p:
            if curr:
                tokens.append(curr)
                curr = ""
            tokens.append(matched_p)
            i += len(matched_p)
        elif text[i] in '、。,.':
            if curr:
                tokens.append(curr)
                curr = ""
            tokens.append(text[i])
            i += 1
        else:
            curr += text[i]
            i += 1
    if curr:
        tokens.append(curr)

    # Convert tokens to romaji
    rom_tokens = []
    for t in tokens:
        if t == 'は':
            rom_tokens.append('wa')
        elif t == 'を':
            rom_tokens.append('o')
        elif t == 'へ':
            rom_tokens.append('e')
        elif t in '、,':
            if rom_tokens:
                rom_tokens[-1] += ','
            else:
                rom_tokens.append(',')
        elif t in '。.':
            if rom_tokens:
                rom_tokens[-1] += '.'
            else:
                rom_tokens.append('.')
        else:
            r = kana_to_romaji_pure(t)
            # Separate common verb compounds
            r = r.replace('kotogadekimashita', 'koto ga dekimashita')
            r = r.replace('younikokorogaketeimasu', 'you ni kokorogakete imasu')
            r = r.replace('surutameni', 'suru tame ni')
            r = r.replace('kakarimashita', 'kakarimashita')
            rom_tokens.append(r)

    res = " ".join(t.strip() for t in rom_tokens if t.strip())
    res = re.sub(r'\s+([,.\?!])', r'\1', res)
    res = re.sub(r'\s+', ' ', res).strip()
    return res[:1].upper() + res[1:] if res else ""

def clean_situation_text(situation):
    m = re.match(r'(Situasi:\s*[^:]+?\s+(?:menggunakan|bersama|menikmati|menyiapkan|membicarakan|peran|interaksi|tentang|terkait|terasa)\s+)(.+?)(\s+(?:dalam|di|bersama|yang|sehingga|secara|sehari-hari)\b.*)', situation)
    if m:
        prefix, target_str, suffix = m.group(1), m.group(2).strip(), m.group(3)
        words = target_str.split()
        if len(words) > 2 and words[0].lower() in [w.lower() for w in words[1:]]:
            cleaned_target = words[0]
            return f"{prefix}{cleaned_target}{suffix}"
    return situation

# Connect and update
def main():
    db_path = 'app/src/main/assets/databases/obenkyou_pro.db'
    conn = sqlite3.connect(db_path)
    c = conn.cursor()

    c.execute("SELECT id, word, situation, sentenceJa, sentenceKana FROM vocab_sentences")
    rows = c.fetchall()
    print(f"Aligning {len(rows)} sentences with robust ruby & spaced romaji...")

    updates = []
    sample_to_show = []

    for s_id, word, sit, s_ja, s_kana in rows:
        ruby_ja = robust_align_ruby(s_ja, s_kana)
        spaced_rom = clean_spaced_romaji_from_kana(s_kana)
        cleaned_sit = clean_situation_text(sit)
        updates.append((ruby_ja, spaced_rom, cleaned_sit, s_id))
        
        if len(sample_to_show) < 5 and word in ('赤', '出かける', '会う', '食べる', '友達'):
            sample_to_show.append((word, s_ja, ruby_ja, spaced_rom, cleaned_sit))

    c.executemany("""
        UPDATE vocab_sentences
        SET sentenceJa = ?, sentenceRomaji = ?, situation = ?
        WHERE id = ?
    """, updates)

    conn.commit()
    print(f"Successfully updated {len(updates)} sentences!")

    print("\n--- SAMPLE CONVERSIONS ---")
    for w, old_ja, new_ruby, rom, sit in sample_to_show:
        print(f"\nKata: {w}")
        print(f"  Old JA:   {old_ja}")
        print(f"  Ruby JA:  {new_ruby}")
        print(f"  Spaced Romaji: {rom}")
        print(f"  Situation:     {sit}")

    conn.close()

if __name__ == '__main__':
    main()
