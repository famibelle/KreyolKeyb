#!/usr/bin/env python3
"""Maquette de la page 6 de l'A1, n° 2 : « On écrit comme on entend » (règle 1 de REGLES.md).

    python3 magazine/maquettes/a1-n02-p6.py && node magazine/pdf.js magazine/maquettes a1-n02-p6.pdf

À reprendre dans a1-n02/construire.py quand le numéro sera lancé."""
import sys
from pathlib import Path
ICI = Path(__file__).resolve().parent
sys.path.insert(0, str(ICI.parent))
from adultes import *
T = 'On écrit comme on entend'
SUJETS[T] = ('casserole', '#C41627', 27)
V, R_ = '#1F6B3A', '#C41627'
def etiquette(t, c, l=23):
    kr_l = f'<text x="{l/2}" y="11.4" text-anchor="middle" font-size="10" font-weight="700" fill="#FFF8E6" style="font-family:Lora">{t}</text>'
    return svg(f'0 0 {l+1} 17', f'<rect x=".8" y="1" width="{l}" height="15.6" rx="1.4" fill="#10202A" opacity=".2"/><rect width="{l}" height="15.6" rx="1.4" fill="{c}"/>{kr_l}', f'width:{l+1}mm;height:17mm;flex:none')
mots = lambda l: ', '.join(f'{KR(a)} <span style="color:#4A4234">{b}</span>' for a, b in l)
SONS = [('an', 'comme dans « maman »', [('mango', 'mangue'), ('ankò', 'encore')]), ('ay', 'comme dans « ail »', [('travay', 'travail'), ('papay', 'papaye')]),
        ('en', 'comme dans « pain »', [('pen', 'pain'), ('jaden', 'jardin')]), ('èy', 'comme dans « soleil »', [('solèy', 'soleil'), ('boutèy', 'bouteille')]),
        ('wa', 'comme dans « roi »', [('pwason', 'poisson'), ('vwa', 'voix')]), ('yé', 'comme dans « pied »', [('zyé', 'yeux'), ('kriyé', 'crier')])]
CHANGE = [('eur', 'è', 'docteur', 'doktè', 'cœur', 'kè'), ('u', 'i', 'sucre', 'sik', 'rue', 'lari')]
LIRE = [('I <b>manjé</b> tout soup-la.', 'Il a mangé toute la soupe.'), ('An ka chèché <b>travay</b>.', 'Je cherche du travail.'), ('<b>Manjé-lasa</b> bon bon bon !', 'Ce plat est vraiment très bon !'), ('An pa ni <b>lajan</b>.', "Je n'ai pas d'argent.")]
for a, _ in LIRE: cite(nu(a).rstrip(' .!').replace('An pa', 'an pa'))
EXO = [('le matin', 'mat', 'en', ''), ('le bois', 'b', 'wa', ''), ('blanc', 'bl', 'an', ''), ('la sœur', 's', 'è', ''), ("l'oreille", 'zòr', 'èy', ''), ('le pied', 'p', 'yé', ''), ('le jus', 'j', 'i', ''), ('la fleur', 'fl', 'è', '')]
for _, a, b, c in EXO: kr(a + b + c)
page = (rub('La règle du numéro', T, "Lisez à voix haute, sans rien sauter : votre oreille reconnaîtra le mot.")
 + boite(12, 60, 186, 65, '<div style="display:grid;grid-template-columns:1fr 1fr;gap:3.4mm 5mm">' + ''.join(f'<div style="display:flex;align-items:center;gap:3.4mm">{etiquette(s, V)}<p style="margin:0;line-height:1.25;font-size:12pt"><span>{c}</span><br>{mots(m)}</p></div>' for s, c, m in SONS) + '</div>', 'jaune')
 + boite(12, 135, 84, 39, "<h2>Deux sons qui changent</h2>" + ''.join(f'<div style="display:flex;align-items:center;gap:3mm;margin:0 0 1.6mm"><p style="margin:0;width:19mm;white-space:nowrap;font-size:12pt"><b>« {a} »</b> →</p>{etiquette(b, R_, 12).replace("height:17mm", "height:12mm")}<p style="margin:0;line-height:1.25;font-size:12pt">{c}, {KR(d)}<br>{e}, {KR(f)}</p></div>' for a, b, c, d, e, f in CHANGE), 'clair')
 + boite(102, 135, 96, 39, f"<h2>Trois lettres à part</h2><p style='margin:0 0 1.4mm;font-size:12pt;line-height:1.25'><b>C</b> ne va jamais sans h : {KR('chimen')}, chemin. Sinon, c'est k : {KR('krikèt')}, criquet.</p><p style='margin:0 0 1.4mm;font-size:12pt;line-height:1.25'><b>Q</b> n'existe pas : k le remplace.</p><p style='margin:0;font-size:12pt;line-height:1.25'><b>R</b> cède souvent sa place à w : {KR('gwo')}, gros.</p>", 'clair')
 + boite(12, 180, 186, 43, ''.join(f'<div class="ex oui"><p>{kr(p)}</p><span>{f}</span></div>' for p, f in LIRE), 'exs')
 + boite(12, 233, 186, 48, '<h2><span class="cr">✎</span> Écrivez la fin du mot</h2><div style="display:grid;grid-template-columns:repeat(4,1fr);gap:0 6mm">' + ''.join(f'<p style="margin:0 0 3mm;font-size:12pt;line-height:1.2">{f}<br><span style="display:flex;align-items:flex-end;height:7.4mm"><strong style="font-size:14pt;color:#C41627;font-family:Lora">{a}</strong><i style="flex:1;border-bottom:.35mm solid #4A4234;margin-left:.6mm"></i></span></p>' for f, a, _, _ in EXO) + '</div><p style="margin:0;font-size:8.6pt;color:#4A4234">Solutions : ' + ', '.join(a + b + c for _, a, b, c in EXO) + '.</p>', 'exo'))
ecrire(ICI, [page], 'Klavyé Kréyòl A1, n° 2', [('sofaia', 'Comprendre')], numeros=[6])
