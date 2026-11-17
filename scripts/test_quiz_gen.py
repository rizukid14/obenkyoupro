import os
import urllib.request
import urllib.error
import json

API_KEY = os.environ.get('GEMINI_API_KEY', '')
url = f'https://generativelanguage.googleapis.com/v1beta/models/gemini-4-hydrogen:generateContent?key={API_KEY}'

payload = {
    'contents': [{'parts': [{'text': 'Buat 3 soal kuis pilihan ganda JLPT N5 dalam format JSON array of objects dengan keys: prompt, options, correctIndex, explanation'}]}],
    'generationConfig': {
        'temperature': 0.85,
        'maxOutputTokens': 1200,
        'responseMimeType': 'application/json'
    }
}
req = urllib.request.Request(url, data=json.dumps(payload).encode('utf-8'), headers={'Content-Type': 'application/json'})
try:
    with urllib.request.urlopen(req, timeout=30) as resp:
        data = json.loads(resp.read().decode('utf-8'))
        cand = data['candidates'][0]
        print('Finish reason:', cand.get('finishReason'))
        print('Usage metadata:', data.get('usageMetadata'))
        print('Text:', cand['content']['parts'][0]['text'][:300])
except urllib.error.HTTPError as e:
    print('HTTPError:', e.code, e.read().decode('utf-8'))
except Exception as e:
    print('Error:', e)
