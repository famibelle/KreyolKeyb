#!/usr/bin/env python3
"""Cherche une forme dans le corpus et les gloses : python3 magazine/chercher.py <expression régulière> [nombre de lignes]"""
import json, re, sys
from pathlib import Path
R = Path(__file__).resolve().parents[1]; A = R / 'android_keyboard/app/src/main/assets'
T = json.loads((A / 'creole_translations.json').read_text())['translations']
vu = set(); r = re.compile(sys.argv[1], re.I); n = int(sys.argv[2]) if len(sys.argv) > 2 else 12
print('gloses :', {k: v['g'] for k, v in T.items() if r.fullmatch(k)})
for x in json.loads((R / 'PawolKreyol/Textes_kreyol.json').read_text()):
    for l in re.split(r'\n|(?<=[.!?]) ', str(x.get('Texte', ''))):
        if r.search(l) and l not in vu and len(l) < 130:
            vu.add(l); print('·', l.strip(), '|', str(x.get('Source', ''))[:30])
            if len(vu) >= n: sys.exit()
