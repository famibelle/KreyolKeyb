#!/usr/bin/env python3
"""python3 magazine/a_relire.py : magazine/A-RELIRE.md, les phrases écrites pour les numéros et absentes du corpus, page par page.
À lancer après construire.py, qui note dans phrases.json chaque phrase et si elle est mot pour mot dans le corpus."""
import html, json, re
from pathlib import Path
M = Path(__file__).resolve().parent
net = lambda t: re.sub(r'\W+', ' ', html.unescape(re.sub(r'<[^>]+>', '', t))).strip().lower()
o = ['# Phrases en kréyòl à faire relire', '', "Chaque mot est attesté, mais ces phrases ont été écrites pour le magazine : elles ne sont pas mot pour mot dans le corpus.",
     'Une correction se fait dans `construire.py`, puis `python3 magazine/fabriquer.py <numéro>`.', 'Fichier produit par `python3 magazine/a_relire.py`.']
for d in sorted(M.glob('*-n[0-9][0-9]')):
    o += ['', '## ' + json.loads((d / 'numero.json').read_text())['titre'].replace('Klavyé Kréyòl ', ''), '']
    pages = [net(p) for p in re.split(r'<section class="page[^>]*>', (d / 'index.html').read_text())[1:]]; par = {}
    for p, atteste in json.loads((d / 'phrases.json').read_text()).items():
        if atteste or len(net(p).split()) < 2: continue
        par.setdefault(next((i for i, t in enumerate(pages, 1) if net(p) in t), 0), []).append(p.strip())
    for i, l in sorted(par.items()): o += ['', f'**{"Page " + str(i) if i else "Exercices, page 14 et phrases à compléter"}**', ''] + ['- [ ] ' + p for p in l]
t = re.sub(r'\n{3,}', '\n\n', '\n'.join(o)) + '\n'
assert t.count('- [ ]') > 50, 'liste presque vide'
(M / 'A-RELIRE.md').write_text(t); print(t.count('- [ ]'), 'phrases à relire')
