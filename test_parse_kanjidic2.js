const fs = require('fs');
const zlib = require('zlib');

console.log('Unzipping kanjidic2.xml.gz...');
const xml = zlib.gunzipSync(fs.readFileSync('obenkyou/kanjidic2.xml.gz')).toString('utf8');
console.log('Unzipped size:', (xml.length / 1024 / 1024).toFixed(2), 'MB');

// Regex match each <character> block
const charRegex = /<character>([\s\S]*?)<\/character>/g;
let match;
let count = 0;
const kanjiIndices = {};

while ((match = charRegex.exec(xml)) !== null) {
    const block = match[1];
    const literalMatch = /<literal>(.*?)<\/literal>/.exec(block);
    if (!literalMatch) continue;
    const kanji = literalMatch[1];

    const getRef = (type) => {
        const r = new RegExp(`<dic_ref dr_type="${type}">(\\d+)<\\/dic_ref>`).exec(block);
        return r ? parseInt(r[1], 10) : 0;
    };

    const skipMatch = /<q_code qc_type="skip">([0-9-]+)<\/q_code>/.exec(block);
    const skipCode = skipMatch ? skipMatch[1] : '';

    const freqMatch = /<freq>(\d+)<\/freq>/.exec(block);
    const freq = freqMatch ? parseInt(freqMatch[1], 10) : 0;

    const gradeMatch = /<grade>(\d+)<\/grade>/.exec(block);
    const grade = gradeMatch ? parseInt(gradeMatch[1], 10) : 0;

    const strokeMatch = /<stroke_count>(\d+)<\/stroke_count>/.exec(block);
    const stroke = strokeMatch ? parseInt(strokeMatch[1], 10) : 0;

    const jlptMatch = /<jlpt>(\d+)<\/jlpt>/.exec(block);
    const jlpt = jlptMatch ? parseInt(jlptMatch[1], 10) : 0;

    kanjiIndices[kanji] = {
        skip: skipCode,
        freq: freq,
        grade: grade,
        stroke: stroke,
        jlpt: jlpt,
        nelson_c: getRef('nelson_c'),
        nelson_n: getRef('nelson_n'),
        halpern_njecd: getRef('halpern_njecd'),
        halpern_kkld: getRef('halpern_kkld'),
        heisig: getRef('heisig'),
        kanji_in_context: getRef('kanji_in_context'),
        gakken: getRef('gakken'),
        maniette: getRef('maniette')
    };

    count++;
}

console.log('Successfully extracted indices for total characters:', count);
console.log('Sample 宇:', JSON.stringify(kanjiIndices['宇'], null, 2));
console.log('Sample 置:', JSON.stringify(kanjiIndices['置'], null, 2));
console.log('Sample 民:', JSON.stringify(kanjiIndices['民'], null, 2));
