import sqlite3
import re

db_path = 'app/src/main/assets/databases/obenkyou_pro.db'
conn = sqlite3.connect(db_path)
c = conn.cursor()

c.execute("SELECT id, sentenceJa, sentenceKana, sentenceRomaji, translationId FROM vocab_sentences")
rows = c.fetchall()

print(f"Scanning {len(rows)} sentences in vocab_sentences...")

# Regular expressions for corruptions
# 1. {Noun|reading}reading -> {Noun|reading}
# e.g., {今月|こんげつ}こんげつ -> {今月|こんげつ}
# e.g., {冷蔵庫|れいぞうこ}れいぞうこ -> {冷蔵庫|れいぞうこ}
# e.g., {本|ほん}ほん -> {本|ほん}
# Notice: Okurigana verbs like {聞|き}きました should NOT have き eliminated because きました is part of the verb.
# BUT {本|ほん}ほん or {家族|かぞく}かぞく or {温泉|おんせん}おんせん:
# The duplicated reading is identical to the reading inside the ruby!
# And it's either followed by a particle (は, が, を, に, で, と, の, も, から, まで, より, へ, か, ね, よ, etc.) or punctuation or end of string.

# Also:
# {落|らく}おとして -> {落|お}として
# {飲|いん}のんで -> {飲|の}んで
# {飲|いん}の]みました -> {飲|の}みました
# {行|くだり}いく -> {行|い}く
# {行|おこな}いきませんか -> {行|い}きませんか
# {新|しん}あたらしい -> {新|あたら}しい
# {終|おわり}おえる -> {終|お}える
# {見|み}みつからなくて -> {見|み}つからなくて
# {好|す}きな in {一番|いちばん}={好|す}きな -> remove =

updated_count = 0

specific_fixes = {
    '{落|らく}おとして': '{落|お}として',
    '{飲|いん}のんで': '{飲|の}んで',
    '{飲|いん}の]みました': '{飲|の}みました',
    '{飲|いん}を{召|しょう}め]し{上上|じょうじょう}あ]がりますか': '{飲|の}みものを{召|め}し{上|あ}がりますか',
    '{咳|せき}が{止|とめ}に{薬|くすり}を{飲|いん}の]みました': '{咳|せき}が{止|と}まらないので{薬|くすり}を{飲|の}みました',
    '{乗|じょう}へ{行|おこな}い]きます': '{乗|の}って{行|い}きます',
    '{行|くだり}いく': '{行|い}く',
    '{行|おこな}いきませんか': '{行|い}きませんか',
    '{新|しん}あたらしい': '{新|あたら}しい',
    '{終|おわり}おえる': '{終|お}える',
    '{見|み}みつからなくて': '{見|み}つからなくて',
    '{生|なま}{協|きょう}': '{生協|せいきょう}',
    '{一番|いちばん}=': '{一番|いちばん}',
    '={醤油|しょうゆ}': '{醤油|しょうゆ}',
}

# Regex to find {Kanji|reading}reading where reading is 2+ characters (like こんげつ, れいぞうこ, かぞく, おんせん, よてい, やちん, しはらい, らいしゅう, とうきょう, etc.)
multi_char_dup_regex = re.compile(r'\{([一-龯々]+)\|([ぁ-んァ-ン]{2,})\}\2')

# Single char noun duplicate before particle or punctuation: e.g. {本|ほん}ほん[じゃなくて/を/が/は/に/で/の]
single_noun_dup_regex = re.compile(r'\{([一-龯々])\|([ぁ-んァ-ン])\}\2([はがをにでのともねよ、。！？\s]|じゃ)')

for id_, ja, kana, romaji, trans in rows:
    if not ja:
        continue
    
    orig_ja = ja
    new_ja = ja

    # Apply specific known fixes
    for k, v in specific_fixes.items():
        if k in new_ja:
            new_ja = new_ja.replace(k, v)

    # Apply multi-char duplicate cleanup: {Noun|reading}reading -> {Noun|reading}
    new_ja = multi_char_dup_regex.sub(r'{\1|\2}', new_ja)

    # Apply single char noun duplicate
    new_ja = single_noun_dup_regex.sub(r'{\1|\2}\3', new_ja)

    # Remove stray ] and =
    if ']' in new_ja or '=' in new_ja:
        new_ja = new_ja.replace(']', '').replace('=', '')

    if new_ja != orig_ja:
        c.execute("UPDATE vocab_sentences SET sentenceJa = ? WHERE id = ?", (new_ja, id_))
        updated_count += 1
        if updated_count <= 25:
            print(f"[ID {id_}]")
            print(f"  BEFORE: {orig_ja}")
            print(f"  AFTER : {new_ja}")

conn.commit()
print(f"\nTotal sentences updated in vocab_sentences: {updated_count}")

# Check kumitate_sentences
c.execute("SELECT id, sentenceJa FROM kumitate_sentences")
k_rows = c.fetchall()
k_updated = 0
for id_, ja in k_rows:
    if not ja: continue
    new_ja = multi_char_dup_regex.sub(r'{\1|\2}', ja)
    new_ja = single_noun_dup_regex.sub(r'{\1|\2}\3', new_ja)
    if new_ja != ja:
        c.execute("UPDATE kumitate_sentences SET sentenceJa = ? WHERE id = ?", (new_ja, id_))
        k_updated += 1

conn.commit()
print(f"Total sentences updated in kumitate_sentences: {k_updated}")

conn.close()
