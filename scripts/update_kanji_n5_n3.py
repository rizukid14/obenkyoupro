# -*- coding: utf-8 -*-
import sqlite3
import json
import re
import sys
import os

sys.path.insert(0, os.path.dirname(os.path.abspath(__file__)))
from build_n3_lexicon import N3_MAP
from verify_n4 import n4_dict as N4_MAP

N5_MAP = {
    '一': 'Satu',
    '二': 'Dua',
    '三': 'Tiga',
    '四': 'Empat',
    '五': 'Lima',
    '六': 'Enam',
    '七': 'Tujuh',
    '八': 'Delapan',
    '九': 'Sembilan',
    '十': 'Sepuluh',
    '百': 'Ratus',
    '千': 'Ribu',
    '万': 'Sepuluh Ribu',
    '円': 'Yen, Lingkaran, Bulat',
    '日': 'Hari, Matahari, Jepang',
    '月': 'Bulan, Rembulan',
    '火': 'Api',
    '水': 'Air',
    '木': 'Pohon, Kayu',
    '金': 'Emas, Uang',
    '土': 'Tanah, Bumi',
    '年': 'Tahun',
    '今': 'Sekarang, Saat Ini',
    '時': 'Waktu, Jam',
    '間': 'Antara, Jeda, Jarak, Waktu',
    '半': 'Setengah, Separuh',
    '午': 'Siang, Tengah Hari',
    '前': 'Depan, Sebelum',
    '後': 'Belakang, Setelah, Nanti',
    '上': 'Atas, Naik',
    '下': 'Bawah, Turun',
    '中': 'Dalam, Tengah',
    '外': 'Luar, Asing',
    '右': 'Kanan',
    '左': 'Kiri',
    '北': 'Utara',
    '南': 'Selatan',
    '東': 'Timur',
    '西': 'Barat',
    '人': 'Orang, Manusia',
    '男': 'Laki-laki, Pria',
    '女': 'Perempuan, Wanita',
    '子': 'Anak',
    '父': 'Ayah',
    '母': 'Ibu',
    '友': 'Teman, Sahabat',
    '生': 'Hidup, Lahir, Mentah',
    '先': 'Dulu, Ujung, Depan',
    '学': 'Belajar, Ilmu, Pendidikan',
    '校': 'Sekolah',
    '本': 'Buku, Asal, Utama',
    '名': 'Nama, Terkenal',
    '毎': 'Setiap, Tiap',
    '何': 'Apa',
    '白': 'Putih',
    '大': 'Besar',
    '小': 'Kecil',
    '高': 'Tinggi, Mahal',
    '長': 'Panjang, Pemimpin, Ketua',
    '山': 'Gunung',
    '川': 'Sungai',
    '天': 'Langit, Surga',
    '雨': 'Hujan',
    '気': 'Semangat, Hawa, Perasaan, Udara',
    '車': 'Mobil, Kendaraan, Roda',
    '国': 'Negara, Negeri',
    '行': 'Pergi, Melakukan, Baris',
    '来': 'Datang, Tiba',
    '出': 'Keluar, Mengeluarkan',
    '入': 'Masuk, Memasukkan',
    '休': 'Istirahat, Libur',
    '見': 'Melihat, Memandang',
    '聞': 'Mendengar, Bertanya',
    '書': 'Menulis, Buku',
    '読': 'Membaca',
    '話': 'Berbicara, Cerita, Percakapan',
    '食': 'Makan, Makanan',
    '電': 'Listrik',
    '語': 'Bahasa, Kata, Berkata'
}

TOTAL_MAP = {}
TOTAL_MAP.update(N5_MAP)
TOTAL_MAP.update(N4_MAP)
TOTAL_MAP.update(N3_MAP)

DB_PATH = 'app/src/main/assets/databases/obenkyou_pro.db'
conn = sqlite3.connect(DB_PATH)
c = conn.cursor()

c.execute("SELECT kanji, jlptLevel, meaningId, meaningEn FROM kanji WHERE jlptLevel IN (3, 4, 5)")
rows = c.fetchall()

print(f"Total N5-N3 in database: {len(rows)}")
missing = []
for k, lvl, m_id, m_en in rows:
    if k not in TOTAL_MAP:
        missing.append((k, lvl))

print(f"Missing kanji in TOTAL_MAP: {len(missing)} {missing}")

if len(missing) == 0:
    print("Beginning SQLite update...")
    updated_count = 0
    for k, lvl, m_id, m_en in rows:
        new_meaning = TOTAL_MAP[k]
        c.execute("UPDATE kanji SET meaningId = ? WHERE kanji = ?", (new_meaning, k))
        updated_count += 1
    
    conn.commit()
    print(f"Successfully committed {updated_count} kanji updates to {DB_PATH}!")

conn.close()
