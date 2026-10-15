const fs = require('fs');

const kanjiData = JSON.parse(fs.readFileSync('obenkyou/kanji_raw.json', 'utf8'));
const total = Object.keys(kanjiData).length;
console.log('Total characters in kanji_raw.json:', total);

let joyoCount = 0;
let jlptCounts = { 5: 0, 4: 0, 3: 0, 2: 0, 1: 0, 0: 0 };

for (const [char, k] of Object.entries(kanjiData)) {
    const jlpt = k.jlpt_new || 0;
    jlptCounts[jlpt] = (jlptCounts[jlpt] || 0) + 1;
    if (k.grade && k.grade <= 8) {
        joyoCount++;
    }
}

console.log('Joyo kanji count (grade <= 8):', joyoCount);
console.log('JLPT distribution:', JSON.stringify(jlptCounts, null, 2));

// Test lookup for sample characters
const samples = ['一', '日', '学', '宇', '置', '民', '道', '車'];
for (const s of samples) {
    if (kanjiData[s]) {
        console.log(`Kanji ${s}: Grade=${kanjiData[s].grade}, JLPT=${kanjiData[s].jlpt_new}, Strokes=${kanjiData[s].strokes}, On=${kanjiData[s].readings_on}, Kun=${kanjiData[s].readings_kun}, Meanings=${kanjiData[s].meanings?.slice(0, 3)}`);
    }
}
