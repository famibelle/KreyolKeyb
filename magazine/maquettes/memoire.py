"""Maquette pour le A1 de juillet 2027 : la page « Mémoire du pays » et l'encart « Le saviez-vous ? ». Rien n'est relu, rien n'est à publier.

    python3 magazine/maquettes/memoire.py <dossier de sortie>      # index.html, deux pages

Le gommier a été la plante du mois du A2 n° 5 (abattre, creuser) : ici, c'est la route des canots entre les îles.
Sources, à relire dans le texte avant toute parution :
- gommier blanc : LIEUX.md, A2 n° 5 ;
- canots taillés dans le gommier, voyages d'île en île : en.wikipedia.org « Dacryodes excelsa », avirtualdominica.com « The GliGli Project » ;
- 2 mai 2008, de Macouba à Cachacrou, 27 équipiers, 6 h 45, 23 milles marins : hal-01671143 (Bérard et Karisko), ioumoulicou.wordpress.com.
  Le bois de ce canot n'est donné par aucune source : ne pas écrire qu'il est en gommier ;
- « canot », de l'arawak « canoa » par l'espagnol : Dictionnaire de l'Académie française, 9e édition ;
- frégate : fiche du Parc national de la Guadeloupe (malfini), futura-sciences.com (envergure, plumage)."""
import sys
from pathlib import Path
MAG = Path(__file__).resolve().parent.parent; sys.path.insert(0, str(MAG))
from adultes import *
import adultes
from lapech import gonmye, _g, pose, plat, fil
ICI = Path(sys.argv[1]).resolve(); D = ICI / 'a1-juillet'; D.mkdir(parents=True, exist_ok=True)
for n in ('decors', 'polices', 'ornements'):
    if not (ICI / n).exists(): (ICI / n).symlink_to(MAG / n)
adultes.CSS += '''
.etq{position:absolute;text-align:center;white-space:nowrap;font-size:10.4pt;line-height:1.2;background:#FFFDF5;padding:1.2mm 0 1.4mm;box-shadow:.4mm .7mm 0 rgba(16,32,42,.3)}.etq b{display:block;font-size:15pt}
.vserre .voc td{padding:.85mm 0}
.projet{position:absolute;right:12mm;bottom:5mm;font-size:9pt;color:#6B6150;font-weight:600}.projet.g{right:auto;left:12mm}
.faux{position:absolute;left:12mm;top:66mm;width:186mm;height:136mm}
.sv{position:absolute;overflow:hidden;background:#FFE08A;box-shadow:.7mm 1.1mm 0 rgba(16,32,42,.25)}.sv h2{margin:0 0 1.4mm}.sv p{margin:0 0 1.6mm;font-size:13pt;line-height:1.28}'''
def etq(m, f, x, y, w): return f'<div class="etq" style="left:{x}mm;top:{y}mm;width:{w}mm">{KR(m)}{f}</div>'

def pagayeur(x, c, peau, i):
    """De profil, penché sur sa pagaie, sans visage : c'est l'équipage d'aujourd'hui, en tee-shirt."""
    r = -14 if i % 2 else -8
    return _g(pose('M-3.6 0C-4-6-3.4-11 0-12.4C3.6-11.4 4-6 3.4 0Z', c) + pose('M-2.6-15.4A2.8 3.1 0 1 1 3-15.4A2.8 3.1 0 1 1-2.6-15.4Z', peau) + plat('M-2.9-15.6C-3-20 3.4-20.2 3.2-16.4C1-17.4-1-17-2.9-15.6Z', '#2A1A12')
              + fil('M8-13L14 7', '#7A4E26', 1.1) + pose('M12.8 4L15.4 3.2L18 11C17 13.4 15 13.6 13.8 11.8Z', '#C9853A') + fil('M1-9.6L6.6-7.6L9.6-8.4', peau, 2) + fil('M0-8L6-3.4L11.4-2.6', peau, 2), x, -9, 1, r)
def kanawa(x, y, k=1.0):
    """La grande pirogue d'un seul tronc, douze pagaies visibles. 190 de long, l'avant à droite."""
    T = ('#C41627', '#F2B632', '#1F6B3A', '#FFFDF5', '#2F7FA8'); P = ('#6B4226', '#8A5A38', '#4E2F1C')
    gens = ''.join(pagayeur(-66 + i * 12, T[i * 2 % 5], P[i % 3], i) for i in range(12))
    coque = pose('M-98-22C-84-12-70-10-50-10H54C74-10 86-14 100-27C97-10 86 2 70 5H-70C-86 3-95-8-98-22Z', '#9A6234') + plat('M-98-22C-84-12-70-10-50-10H54C74-10 86-14 100-27L98-20C84-9 72-6 54-6H-50C-70-6-84-8-96.4-16Z', '#C98F4A')
    return _g(gens + coque + ''.join(fil(f'M{a} {b}h{l}', '#7A4A24', .9) for a, b, l in ((-60, -1, 26), (-20, 1.4, 34), (30, -1.6, 28))), x, y, k)
def fregat(x, y, k=1.0, inv=False):
    """La frégate vue d'en dessous de profil : ailes longues et coudées, queue en fourche, bec crochu. Jamais d'yeux. 150 d'envergure."""
    n, m, g = '#2B2A33', '#3D3C49', '#C41627'
    o = (pose('M-10 5C-26 10-40 16-52 27C-42 23-34 21-27 21C-34 27-38 32-40 39C-28 30-14 20-2 12Z', n) + pose('M2-3C6-20 16-32 32-40C48-44 62-40 78-28C60-32 48-29 38-20C28-10 20 0 12 7Z', m)
         + pose('M-14 6C-6-6 10-10 24-8C30-7 33-2 28 2C18 9 0 14-14 6Z', n) + pose('M14 3C18 8 26 8 29 2C27-2 18-3 14 3Z', g)
         + pose('M-2-4C-8-22-20-34-36-40C-52-42-64-36-78-24C-60-29-48-25-38-16C-28-6-18 3-6 6Z', n) + pose('M29-6C36-6 42-5 47-3C49-1 48 2 46 3C46 0 44-1 41-1C36 0 32 0 29 0Z', '#B9B2A2'))
    return f'<g transform="translate({x} {y}) scale({-k if inv else k} {k})">{o}</g>'
def mer(y, l, h):
    lam = lambda b, c, a: pose(f'M-4 {b}' + f'q{a/2}-2.6 {a} 0' * (int(l / a) + 2) + f'V{h+4}H-4Z', c)
    return lam(y, '#2F7FA8', 23) + lam(y + 9, '#3795B5', 19) + lam(y + 20, '#4FAFC2', 15)

MOTS = [('gonmyé', 'le gommier'), ('kannòt', 'le canot'), ('lanmè', 'la mer'), ('van', 'le vent'), ('vwayaj', 'le voyage'), ('janbé', 'traverser, franchir'), ('ansanm', 'ensemble')]
TROUS = [('Kannòt-la ka janbé', '-la.', 'lanmè', 'Le canot traverse la mer.'), ('', '-la gran.', 'gonmyé', 'Le gommier est grand.'), ('Nou ka janbé', '.', 'ansanm', 'Nous traversons ensemble.')]
for a, b, m, _ in TROUS: kr(f'{a} {m}{b}')
scene = (plat('M-2 50Q30 38 58 46T108 44T150 47L188 49V60H-2Z', '#7FA9A0') + plat('M104 54Q134 44 150 26C156 17 164 15 172 18C180 22 184 30 190 34V60H104Z', '#5C8F7E') + mer(54, 186, 88)
         + pose('M-4 90V58Q14 56 30 62T47 74Q44 84 40 92Z', '#4B8A4C') + gonmye(13, 70, .60) + gonmye(32, 73, .5)
         + kanawa(118, 67, .60) + ''.join(fil(f'M{a} {b}q4-2 8 0', '#FFFFFF', .9, .8) for a, b in ((60, 78), (74, 82), (120, 80), (150, 79), (172, 76))))
route = ('<path d="M34 15Q93 2 152 15" fill="none" stroke="#C41627" stroke-width="1" stroke-dasharray="2.4 2"/>'
         + pose('M4 18C8 10 20 7 30 12C36 15 35 21 28 23C18 26 6 25 4 18Z', '#4B8A4C') + pose('M152 14C158 6 172 7 180 13C184 18 178 24 168 24C158 24 150 20 152 14Z', '#4B8A4C') + _g(kanawa(0, 0, .16), 93, 11))
p1 = (rub('Mémoire du pays', 'Le gommier et la route des îles', "Un arbre, un canot, et la mer n'est plus un mur : c'est un chemin.", h=44, pos='50% 30%').replace('@D@', 'sofaia')
 + fenetre(12, 62, 186, 84, 'desirade', scene, '0% 0%')
 + etq('gonmyé', "l'arbre", 26, 132, 28) + etq('kannòt', 'comme celui de 2008', 108, 132.5, 40)
 + boite(12, 154, 116, 61, f"""<h2>D'une île à l'autre</h2><p>Bien avant Christophe Colomb, on voyageait entre nos îles. Les Kalinagos, le peuple amérindien des Petites Antilles, taillaient de grands canots dans le tronc du gommier.</p><p>On partait échanger, rendre visite, ou se battre. L'île d'en face, c'était chez les voisins.</p><p style="margin:0">Le mot aussi a voyagé : « canot » vient de {'<i>canoa</i>'}, un mot arawak.</p>""", 'clair', 'font-size:12.6pt;line-height:1.26')
 + boite(134, 154, 64, 61, '<h2>Les mots</h2><table class="voc">' + ''.join(f'<tr><td>{kr(a)}</td><td>{b}</td></tr>' for a, b in MOTS) + '</table>', 'jaune vserre', 'font-size:11.2pt')
 + boite(12, 222, 90, 58, '<h2>Ils l\'ont refait</h2>' + svg('0 0 186 27', route, 'display:block;width:100%;height:11mm') + '<p style="display:flex;justify-content:space-between;margin:0 0 1.4mm;font-size:10.6pt;font-weight:600"><span>Martinique</span><span>43 km</span><span>Dominique</span></p><p style="margin:0">Le 2 mai 2008, vingt-sept hommes et femmes traversent à la pagaie, dans un canot taillé comme autrefois. Il leur faut presque sept heures.</p>', 'jaune', 'font-size:12.2pt;line-height:1.25')
 + boite(108, 222, 90, 58, '<h2><span class="cr">✎</span> Quel mot manque ?</h2>' + ''.join(f'<p style="margin:0 0 1.5mm;font-size:12.6pt;line-height:1.25"><b class="kr">{i}. {a} <span style="display:inline-block;width:19mm;border-bottom:.35mm solid #3E2910"></span>{b}</b><br><span style="font-size:10.8pt">{f}</span></p>' for i, (a, b, _, f) in enumerate(TROUS, 1)) + '<p style="margin:0;font-size:9.6pt"><b>Solutions :</b> ' + ', '.join(f'{i}. {m}' for i, (*_, m, _) in enumerate(TROUS, 1)) + '.</p>', 'exo'))
gris = ''.join(f'<rect x="{x}" y="{y}" width="{w}" height="3" rx="1.5" fill="#D8CDB4"/>' for x in (0, 96) for y, w in [(4 + i * 8, (90, 86, 88, 80, 90, 84, 60)[i % 7]) for i in range(16)])
p2 = (rub('Lecture', 'La page de lecture du mois', "Le texte de juillet n'est pas écrit. Les lignes grises tiennent sa place, pour montrer l'encart à sa taille.", h=44, pos='50% 40%').replace('@D@', 'les_saintes')
 + f'<div class="faux">{svg("0 0 186 136", gris, "width:100%;height:100%")}</div>'
 + '<div class="sv" style="left:12mm;top:212mm;width:186mm;height:60mm">' + svg('0 0 72 60', '<rect width="72" height="60" fill="#BFE0E6"/>' + pose('M44 9A8 8 0 1 0 60 9A8 8 0 1 0 44 9Z', '#FFD35C') + mer(48, 72, 60) + fregat(35, 27, .40), 'position:absolute;left:0;top:0;width:72mm;height:60mm')
 + f'<div style="position:absolute;left:79mm;top:6mm;width:101mm"><h2>Le saviez-vous ?</h2><p>La frégate vit de la mer, mais elle ne se pose pas dessus : ses plumes prennent l\'eau. Elle attrape son repas en plein vol.</p><p>Ailes ouvertes, elle dépasse deux mètres. On l\'appelle aussi le <b>malfini</b>.</p><p style="margin:0">{KR("Gadé frégat-la !")} Regardez la frégate !</p></div></div>')
F = '<p class="projet{}">Maquette : kréyòl et faits à relire</p>'
ecrire(D, [p1 + F.format(''), p2 + F.format(' g')], 'Klavyé Kréyòl A1, n° 8', [('sofaia', 'Se souvenir'), ('les_saintes', 'Lire')], numeros=[14, 15])
