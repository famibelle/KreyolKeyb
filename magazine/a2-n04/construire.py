#!/usr/bin/env python3
"""Numéro 4 du magazine pour adultes qui avancent (A2), le manioc : écrit index.html (20 pages A4).

    python3 magazine/fabriquer.py a2-n04

Tout texte en kréyòl passe par kr() ; les solutions sortent des mêmes données que les exercices.
Seule exception : « grajé », râper, absent du corpus mais attesté par le livre de Medhi (p. 36), voir LIEUX.md.
"""
import sys
from pathlib import Path
ICI = Path(__file__).resolve().parent
sys.path.insert(0, str(ICI.parent))
from adultes import *
import adultes as A_
import jeux; jeux.brancher()
from mannyok import *
from mannyok import _g
from kako import sucre, tasse, panier
from nature import herbe
from antan import double, reponses, en_place
pages = []
A_.CSS += '''
.graj{color:#C41627;font-weight:700}
.py{flex:1;margin:0 0 3mm!important}.py b{font:700 24pt/1 Lora;color:#C41627;margin-right:2mm}
.som{padding:.2mm 0!important}.som>b{height:8.2mm}.som>div{line-height:1.12}.som strong{font-size:11.6pt}.som div span{font-size:10pt}
.etq{position:absolute;text-align:center;white-space:nowrap;font-size:10.4pt;line-height:1.2;background:#FFFDF5;padding:1.2mm 0 1.4mm;box-shadow:.4mm .7mm 0 rgba(16,32,42,.3)}.etq b{display:block;font-size:15pt}
.vserre .voc td{padding:.95mm 0}.vserre .vf td,.vserre .vf th{padding:.6mm}.voc td+td{padding-left:2mm}
.deux{width:100%;border-collapse:collapse;font-size:13pt;line-height:1.22}.deux td{padding:1.7mm 2mm 1.7mm 0;border-top:.25mm solid var(--fil);width:50%;vertical-align:top}.deux tr:first-child td{border:0}
.rep4 p{display:flex;gap:4mm;align-items:center;margin:0 0 2.2mm;font-size:13.4pt}.rep4 i{width:9mm;height:9mm;border:.45mm solid #3E2910;flex:none}
.et{position:absolute;box-sizing:border-box;background:#FFFDF5;box-shadow:.4mm .8mm 1mm rgba(16,32,42,.3);padding:2.4mm 3mm;text-align:center;line-height:1.2}.et svg{display:block;width:100%;height:29mm;background:var(--or)}.et p{font-size:14.4pt;margin:1.6mm 0 .6mm;line-height:1.15}.et small{font-size:11.4pt;color:#4A4234}
.et>i{position:absolute;left:-1.6mm;top:-1.6mm;width:10mm;height:10mm;background:var(--acc);color:#fff;font:700 16pt/9.6mm Lora;z-index:2}
'''
SUJETS.update({'Kijan ou ka fè kasav ?': ('bulle', '#C41627', 24), 'Une matinée chez Man Titin': ('kannari', '#5A4A42', 25), 'Il faut, il ne faut pas': ('bulle', '#C41627', 24), 'Le petit mot qui remplace': ('crayon', '#E8A02E', 25),
               'De la racine à la cassave': ('kannari', '#5A4A42', 25), 'À vous de cuisiner': ('kuiye', '#C9853A', 25), 'Onze mots du numéro': ('crayon', '#E8A02E', 25)})
GRAJE = '<b class="graj">Grajé</b>'
def coiffe(qui, x, y, k, inv=False, geste='bas'): return f'<g transform="translate({x} {y}) scale({-k if inv else k} {k})">{perso(qui, 0, 0, 1, geste=geste)}</g>'
def etq(m, f, x, y, w): return f'<div class="etq" style="left:{x}mm;top:{y}mm;width:{w}mm">{KR(m)}{f}</div>'

# 1 couverture
pages.append(couverture(('#F4E3BE', '#B31224', '#33260F'), 'Niveau A2', 'Le magazine pour avancer en kréyòl guadeloupéen', 'N° 4 · Mensuel · Gratuit', 'Le manioc', ['Dire « il faut », et « il ne faut pas »', 'Donner une recette, pas à pas', 'An tan lontan : la farine de manioc'], 'case_paille_haut', 74,
    '<ellipse cx="100" cy="283" rx="92" ry="8" fill="#10202A" opacity=".38" filter="url(#uflou)"/>' + plant(58, 212, .72) + botte(58, 214, 1.16) + galette(150, 222, 46) + kasav(152, 284, .95, True)))

# 2 édito et sommaire
SOM = [(3, 'Au téléphone', 'Demander comment on fait'), (4, 'Une scène, six répliques', 'Une matinée chez Man Titin'), (6, 'La règle du numéro', 'Il faut, il ne faut pas'), (7, 'Dire « le » et « les »', 'Le petit mot qui remplace'), (8, 'La recette en six gestes', 'De la racine à la cassave'),
       (9, "Le jeu de l'oie", 'Du jardin à la cassave'), (11, 'Donner une recette', 'À vous de cuisiner'), (12, 'Lecture', 'Qui a pris les feuilles ?'), (14, 'An tan lontan', 'La farine de manioc'), (16, 'La plante du mois', 'Fwomajé, le fromager'), (17, "L'animal du mois", 'Foumi, la fourmi-manioc'),
       (18, 'Mémoire du pays', 'Les marrons des Mamelles'), (19, 'Mots croisés et solutions', 'Onze mots du numéro'), (20, 'La carte du numéro', 'Wouplanté, au marché'), (21, 'À ne pas rater', 'Le calendrier de mars'), (22, 'Notre application', 'Le défi du mois')]
for w in ('Fwomajé', 'Foumi', 'Wouplanté'): kr(w)
pages.append('<div class="colonne">' + decor('case_paille', 'width:100%;height:100%;display:block', '78% 100%') + svg('0 0 70 297', coiffe(TITIN, 35, 293, 1.05), 'position:absolute;inset:0;width:70mm;height:297mm') + '</div>' + boite(76, 16, 122, 54, f'<div class="moien">{kr("Annou fè kasav !")}</div><p class="gd">« Faisons des cassaves ! » Une racine rude, un feu, une galette dorée : ce mois-ci, vous suivez une recette, puis vous donnez la vôtre. Et vous apprenez à dire ce qu\'il faut faire, et ce qu\'il ne faut surtout pas faire.</p>')
 + boite(76, 68, 122, 156, ''.join(f'<div class="som"><b><span>{p}</span></b><div><strong>{t}</strong><span>{s}</span></div></div>' for p, t, s in SOM), 'serre quinze')
 + boite(10, 18, 52, 96, "<h2>Vous saurez</h2><ul><li>demander comment on fait</li><li>dire « il faut »</li><li>remplacer un nom par un petit mot</li><li>donner une recette</li></ul>", 'clair')
 + boite(10, 122, 52, 80, '<h2>Mode d\'emploi</h2><p><b class="kc">En rouge</b>, le kréyòl. Lisez-le à voix haute.</p><p>Le crayon <span class="cr">✎</span> signale un exercice. Solutions page 19.</p>', 'clair')
 + mentions(227, 56, SOURCES, 'Lora et Source Sans 3', 76, 122, 'oursclair'))

# 3 au téléphone
SMS = [('g', 'Bonjou Titin ! Kijan ou ka fè kasav ?', 'Bonjour Titin ! Comment fais-tu les cassaves ?'), ('d', 'Vini an kaz an mwen dèmen. An ké montré-w.', 'Viens chez moi demain. Je te montrerai.'),
       ('g', 'Dakò ! Ka fò an pòté ?', "D'accord ! Que faut-il que j'apporte ?"), ('d', 'Pòté koko é sik. An ja ni mannyòk-la.', "Apporte du coco et du sucre. J'ai déjà le manioc."),
       ('g', 'A ki lè ?', 'À quelle heure ?'), ('d', 'A sizè. Fò ou lévé bonnè !', 'À six heures. Il faut te lever tôt !')]
QA3 = [('koko', 'le coco', 'L'), ('mannyòk', 'le manioc', 'T'), ('sik', 'le sucre', 'L'), ('kaz', 'la maison', 'T')]
pages.append(rub('Au téléphone', kr('Kijan ou ka fè kasav ?'), "Ludo écrit à Man Titin. Lisez à deux voix, puis changez de rôle.")
 + boite(12, 60, 186, 122, ''.join(f'<p class="{q}">{kr(a)}<small>{b}</small></p>' for q, a, b in SMS), 'sms')
 + boite(12, 192, 90, 88, f'<h2>Demander comment</h2><p class="ph" style="font-size:19pt">{kr("Kijan ?")}</p><p>Comment ? Le mot se place en tête, et la phrase ne bouge pas.</p><p>{KR("Kijan ou yé ?")}<br>Comment vas-tu ?</p><p style="margin:0">{KR("Kijan ou ka di sa ?")}<br>Comment dit-on cela ?</p>', 'clair')
 + boite(108, 192, 90, 88, '<h2><span class="cr">✎</span> Ludo ou Titin ?</h2><p>Qui apporte quoi, ou l\'a déjà ? Écrivez <b>L</b> ou <b>T</b>.</p>' + ''.join(f'<p class="lig" style="margin:0 0 1mm;flex-wrap:nowrap"><span style="width:52mm;flex:none">{i}. {KR(a)}, {b}</span> <i></i></p>' for i, (a, b, _) in enumerate(QA3, 1)), 'exo'))

# 4-5 la scène
PAN = [('d', TITIN, 'Mi rasin-la, Ludo ! Fò ou kalé-y.', 'Voici la racine, Ludo ! Il faut la peler.'), ('g', LUDO, 'É apré ? An pé manjé-y ?', 'Et après ? Je peux la manger ?'),
       ('d', TITIN, 'Awa ! Fo pa ou manjé-y konsa !', 'Non ! Il ne faut pas la manger comme ça !'), ('g', LUDO, 'Poukwa ? I pa bon ?', "Pourquoi ? Elle n'est pas bonne ?"),
       ('d', TITIN, 'Sé pwazon !  Fò\u00a0ou\u00a0chofé-y\u00a0byen.', "C'est du poison ! Il faut bien la chauffer."), ('g', LUDO, 'Mi kasav-la ! I bèl, é i cho !', 'Voilà la cassave ! Elle est belle et chaude !')]
def case(i):
    cote, qui, t, f = PAN[i]; y = 57
    table = '<path d="M-2 53H92V68H-2Z" fill="#10202A" opacity=".25"/><path d="M-2 54H92V57H-2Z" fill="#C98F45"/><path d="M-2 57H92V68H-2Z" fill="#A9713A"/>'
    sur = {0: racine(33, 50, .3, -90) + racine(35, 52.6, .3, -90) + kouto(56, 53, .2), 1: racine(33, 51, .34, -90, True) + kouto(58, 53, .2), 2: racine(33, 51, .34, -90, True) + rape(56, 54.6, .3),
           3: racine(33, 51, .34, -90, True) + rape(56, 54.6, .3), 4: platine(45, 54.4, .36), 5: platine(45, 54.4, .36, 'kasav')}[i]
    return pan(i + 1, cote, kr(t), f, 'case_paille', coiffe(LUDO, 18, y, .72, geste='parler' if i == 5 else 'bas') + coiffe(TITIN, 72, y, .7, True, 'parler' if i in (0, 4) else 'montrer' if i == 9 else 'bas') + table + sur, (18, y, .72) if cote == 'g' else (72, y, .7), '30% 40%', 22 if cote == 'g' else 21)
pages.append(rub('Une scène, six répliques', 'Une matinée chez Man Titin', "Six heures du matin. Ludo a apporté le coco, et surtout beaucoup de questions.", h=52, pos='50% 75%') + boite(12, 74, 186, 206, ''.join(case(i) for i in range(4)), 'pans'))
Q = [('Kimoun ka kalé rasin-la ?', 'Qui pèle la racine ?', 'Ludo.', 'Ludo.'), ('Poukwa i pa ka manjé-y ?', 'Pourquoi ne la mange-t-il pas ?', 'Sé pwazon.', "C'est du poison."), ('Ka fò yo fè ?', 'Que faut-il faire ?', 'Chofé-y byen.', 'Bien la chauffer.'), ('Ola yo yé ?', 'Où sont-ils ?', 'An kaz a Titin.', 'Chez Titin.'), ('Kijan kasav-la yé ?', 'Comment est la cassave ?', 'I bèl é i cho.', 'Belle et chaude.')]
ORDQ = [3, 1, 4, 0, 2]; REPQ = [chr(97 + ORDQ.index(i)) for i in range(5)]
pages.append('<i data-titre="Une matinée chez Man Titin, la suite" hidden=""></i>' + boite(12, 16, 186, 104, ''.join(case(i) for i in (4, 5)), 'pans')
 + boite(12, 126, 186, 94, '<h2><span class="cr">✎</span> Quelle réponse va avec quelle question ?</h2><div style="display:flex;gap:8mm"><div style="flex:1.12">' + ''.join(f'<p class="lig" style="margin:0 0 3mm;flex-wrap:nowrap"><span style="width:auto;flex:none">{i}. {KR(a)}<br><small>{b}</small></span> <i></i></p>' for i, (a, b, _, _) in enumerate(Q, 1)) + '</div><div style="flex:1">' + ''.join(f'<p style="margin:0 0 3mm"><b>{chr(97+k)}.</b> {KR(Q[i][2])}<br><small>{Q[i][3]}</small></p>' for k, i in enumerate(ORDQ)) + '</div></div>', 'exo')
 + boite(12, 230, 90, 50, '<h2>Les gestes du matin</h2><table class="voc">' + ''.join(f'<tr><td>{kr(a)}</td><td>{b}</td></tr>' for a, b in [('kalé', 'peler'), ('lavé', 'laver'), ('pijé', 'presser'), ('chofé', 'chauffer')]) + '</table>', 'jaune')
 + boite(108, 230, 90, 50, "<h2>Important</h2><p style='margin:0'>Le manioc amer est toxique cru. Sa préparation est un vrai savoir-faire : on l'apprend avec quelqu'un qui le connaît, on ne l'improvise pas chez soi. Pour goûter, achetez la cassave toute faite.</p>", 'clair', 'font-size:12.6pt;line-height:1.26'))

# 6 la règle : fò, fo pa
def etiquettes(mots):
    o, x = '', 0
    for t, l, c in mots:
        fond, enc = {'f': ('#C41627', '#FFFDF5'), 'p': ('#33260F', '#FFFDF5')}.get(c, ('#FFFDF5', '#33260F'))
        o += f'<rect x="{x+.8}" y="3.4" width="{l}" height="15" fill="#10202A" opacity=".2"/><rect x="{x}" y="2.5" width="{l}" height="15" fill="{fond}" stroke="#7A5A2A" stroke-width=".6"/><text x="{x+l/2}" y="13" text-anchor="middle" font-size="8.4" font-weight="700" fill="{enc}" style="font-family:Lora">{t}</text>'; x += l + 3
    return svg(f'-1 0 {x+1} 20', o, f'width:{x+1}mm;height:20mm;flex:none')
L6 = [([('Fò', 14, 'f'), ('ou', 14, ''), ('atann', 28, '')], 'Il faut que tu attendes.', 'Le petit mot, la personne, le verbe.'), ([('Fo pa', 23, 'p'), ('ou', 14, ''), ('atann', 28, '')], 'Il ne faut pas que tu attendes.', f'On glisse {KR("pa")} juste après.')]
for a, *_ in L6: kr(' '.join(t for t, *_ in a))
P6 = [('fò an', 'il faut que je'), ('fò ou', 'il faut que tu'), ('fò i', "il faut qu'il, qu'elle"), ('fò nou', 'il faut que nous'), ('fò zòt', 'il faut que vous'), ('fò yo', "il faut qu'ils, qu'elles")]
EX6 = [('Il faut que nous attendions.', 'Fò nou atann.'), ("Il faut qu'il parte.", 'Fò i pati.'), ("Il ne faut pas que tu boives le jus.", 'Fo pa ou bwè jus-la.'), ('Il faut que je me lève tôt.', 'Fò an lévé bonnè.')]
pages.append(rub('La règle du numéro', 'Il faut, il ne faut pas', "Que je fasse, que tu ailles, qu'il vienne : le français complique. Le kréyòl pose un mot, et le verbe reste tranquille.")
 + boite(12, 64, 186, 58, ''.join(f'<div style="display:flex;align-items:center;gap:7mm;margin-bottom:2mm">{etiquettes(a)}<p style="margin:0;line-height:1.24"><b style="font-size:15pt">{b}</b><br>{c}</p></div>' for a, b, c in L6), 'jaune')
 + boite(12, 131, 90, 68, '<h2>À toutes les personnes</h2><table class="voc">' + ''.join(f'<tr><td>{kr(a)}</td><td>{b}</td></tr>' for a, b in P6) + '</table>', 'clair vserre')
 + boite(108, 131, 90, 68, f"<h2>Ordre, conseil, devoir</h2><p>{KR('Atann !')}<br>Attends ! C'est un ordre.</p><p>{KR('Fò ou atann.')}<br>Il faut que tu attendes. On conseille, on explique.</p><p style='margin:0;font-size:12pt'>Vous verrez écrit {KR('fò')} ou {KR('fo')} : les deux se lisent chez les auteurs guadeloupéens.</p>", 'jaune')
 + boite(12, 208, 116, 73, '<h2><span class="cr">✎</span> Dites-le en kréyòl</h2>' + ''.join(f'<p class="lig" style="margin-bottom:3mm"><span style="width:60mm;white-space:nowrap;font-size:12.4pt">{i}. {a}</span><i></i></p>' for i, (a, _) in enumerate(EX6, 1)), 'exo')
 + boite(134, 208, 64, 73, f"<h2>Une phrase d'auteur</h2><p><b class='kr' style='font-size:15pt'>{cite('Fò nou mété-yo adan menm pannyé-la.')}</b></p><p>Il faut que nous les mettions dans le même panier.</p><p style='margin:0;font-size:11pt'>Soni Rupaire, extrait d'une pièce de théâtre, corpus Potomitan.</p>", 'jaune'))
for _, s in EX6: kr(s)

# 7 -y et -yo
T7 = [('Lavé rasin-la.', 'Lave la racine.', 'Lavé-y.', 'Lave-la.'), ('Chofé farin-la.', 'Chauffe la farine.', 'Chofé-y.', 'Chauffe-la.'), ('Kalé sé rasin-la.', 'Pèle les racines.', 'Kalé-yo.', 'Pèle-les.')]
EX7 = [('Lavé kouto-la.', 'Lavé-y.'), ('Koupé sé fèy-la.', 'Koupé-yo.'), ('Fò ou manjé kasav-la.', 'Fò ou manjé-y.'), ('Fo pa ou bwè jus-la.', 'Fo pa ou bwè-y.'), ('Pòté sé pannyé-la.', 'Pòté-yo.')]
pages.append(rub('Dire « le » et « les »', 'Le petit mot qui remplace', "Man Titin ne répète pas « la racine » à chaque phrase. Elle colle un petit mot au verbe.", h=60, pos='50% 62%')
 + boite(12, 82, 186, 80, f'<h2>Un seul, ou plusieurs</h2><div style="display:flex;gap:8mm"><p class="py"><b>-y</b> le, la, lui, elle</p><p class="py"><b>-yo</b> les, eux, elles</p></div><table class="deux">' + ''.join(f'<tr><td>{KR(a)}<br>{b}</td><td>{KR(c)}<br>{d}</td></tr>' for a, b, c, d in T7) + '</table>', 'clair')
 + boite(12, 172, 118, 109, f'<h2><span class="cr">✎</span> Remplacez le nom</h2><p>Un seul objet, <b class="kr">-y</b> ; plusieurs, <b class="kr">-yo</b>. Le mot {KR("sé")} devant le nom annonce le pluriel.</p>' + ''.join(f'<p class="lig" style="margin:0 0 3mm;flex-wrap:nowrap"><span style="width:58mm;flex:none;white-space:nowrap">{i}. {KR(a)}</span> <i></i></p>' for i, (a, _) in enumerate(EX7, 1)), 'exo')
 + boite(136, 172, 62, 52, f'<h2>Même place, toujours</h2><p>En français : tu <b>la</b> laves, lave-<b>la</b>.</p><p style="margin:0">En kréyòl, toujours derrière : {KR("ou ka lavé-y")}, {KR("lavé-y")}.</p>', 'jaune')
 + boite(136, 233, 62, 48, f'<h2>Et moi, et toi ?</h2><p style="margin:0">{KR("gadé-mwen")}, regarde-moi<br>{KR("an ka gadé-w")}, je te regarde<br>{KR("gadé-nou")}, regarde-nous</p>', 'clair', 'font-size:12.6pt'))
for a, s in EX7: kr(a), kr(s)

# 8 la recette en six gestes
vg = lambda d: svg('-44 -46 88 50', d)
ETAPES = [(KR('Raché mannyòk-la.'), 'On arrache le manioc.', botte(0, -30, .52)), (KR('Kalé-y, é lavé-y.'), 'On le pèle, on le lave.', racine(-32, -20, .8, -90, True) + kouto(12, -6, .5)), (f'{GRAJE} <b class="kr">rasin-la.</b>', 'On râpe la racine.', rape(-8, 0, .62) + tas_farin(20, 0, .5)),
          (KR('Pijé-y : jus-la ka sòti.'), 'On la presse : le jus sort.', sak(0, -9, .56, True)), (KR('Mété farin-la asi difé.'), 'La farine passe au feu.', platine(0, 0, .82)), (KR('Mété koko, é manjé-y !'), 'Du coco, et on mange !', kasav(-8, -4, .82, True) + koko(28, 0, .5))]
kr('rasin-la')
MEL = [(KR('Fò ou chofé farin-la.'), 5), (KR('Fò ou kalé rasin-la.'), 2), (KR('Fò ou raché mannyòk-la.'), 1), (KR('Fò ou pijé-y byen.'), 4)]; REP8 = [sorted(n for _, n in MEL).index(n) + 1 for _, n in MEL]
pages.append(rub('La recette en six gestes', 'De la racine à la cassave', "Comment les artisans font la cassave. Lisez, puis cachez le français et racontez.")
 + ''.join(f'<div class="et" style="left:{13+63*(i%3)}mm;top:{64+58*(i//3)}mm;width:58mm;height:53mm"><i>{i+1}</i>{vg(d)}<p>{a}</p><small>{b}</small></div>' for i, (a, b, d) in enumerate(ETAPES))
 + boite(12, 190, 108, 91, '<h2><span class="cr">✎</span> Dans quel ordre ? De 1 à 4</h2><div class="rep4">' + ''.join(f'<p><i></i><span>{a}</span></p>' for a, _ in MEL) + f'</div><p class="lig" style="margin:3mm 0 0"><span style="width:auto">Et ensuite ? {KR("Fò ou")}</span> <i></i></p>', 'exo')
 + boite(126, 190, 72, 91, f"<h2>Pourquoi tant de gestes ?</h2><p>Le manioc amer contient de quoi former un poison, le cyanure. Râper, presser puis chauffer longuement le chasse.</p><p>C'est un savoir des premiers habitants, Arawaks et Kalinagos.</p><p style='margin:0'>À Capesterre-Belle-Eau, une kassaverie travaille encore au feu de bois. Allez-y le matin.</p>", 'jaune', 'font-size:13pt;line-height:1.28'))

# 9-10 le jeu de l'oie, puis les règles et les réponses
D_ = dict(mannyok=plant(0, 48, .92), rasin=racine(-14, -30, 1.15, 12) + racine(14, -34, 1.2, -10, True), farin=tas_farin(0, 20, 1.5), kasav=galette(0, 0, 44), koko=koko(0, 34, 1.7), konfiti=konfiti(0, 46, 1.75), kouto=kouto(-7, 0, 1.15, -18), wou=wou(-8, 0, 1.12, 14), sak=sak(0, 46, 1.7), foumi=foumi(0, 26, 1.7), fwomaje=fwomaje(0, 46, .95), te=tik(0, 34, 1.2))
CARTES = [('mannyok', 'mannyòk', 'le manioc', 'Annou planté mannyòk.'), ('rasin', 'rasin', 'la racine', 'Fò ou kalé rasin-la.'), ('farin', 'farin', 'la farine', 'Farin-la blan.'),
          ('kasav', 'kasav', 'la cassave', 'Kasav-la won.'), ('koko', 'koko', 'la noix de coco', 'Mété koko adan-y.'), ('konfiti', 'konfiti', 'la confiture', 'An enmé konfiti gouyav.'),
          ('kouto', 'kouto', 'le couteau', 'Lavé kouto-la, souplé.'), ('wou', 'wou', 'la houe', 'Pran wou-la, annou ay !'), ('sak', 'sak', 'le sac', 'Sak-la lou toubonman.'),
          ('foumi', 'foumi', 'la fourmi', 'Foumi-la ka chayé on fèy.'), ('fwomaje', 'fwomajé', 'le fromager', 'Fwomajé-la gran.'), ('te', 'tè', 'la terre', 'Mété tij-la an tè.')]
from jeux import *
D = D_
DEFIS = [('Proposez de faire de la cassave.', 'Annou fè kasav !'), ("Dites qu'il faut se lever tôt.", 'Fò ou lévé bonnè !'), ('Interdisez de boire le jus.', 'Fo pa ou bwè jus-la.'), ('Demandez comment on fait.', 'Kijan ou ka fè kasav ?'), ('Donnez la première étape.', 'Raché mannyòk-la.'), ("Dites qu'elle est belle, et chaude.", 'I bèl, é i cho !')]
SURPRISES = [('La pluie arrose le jardin.', 'Avancez de 2'), ('La racine résiste.', 'Passez un tour'), ('On vous aide à râper.', 'Avancez de 3'), ('Les fourmis passent.', 'Reculez de 2')]
pages.append(oie("Le jeu de l'oie : du jardin à la cassave", CARTES, D, 'case_paille', DEFIS, SURPRISES, 6, '20% 50%'))
pages.append(regles(CARTES, D, DEFIS, "Avancez case par case, et répondez à voix haute."))

# 11 donner une recette
JI = [('Prèmyé biten', 'Prèmyé biten, lavé sitwon-la.', "D'abord, lave le citron."), ('Épi', 'Épi koupé-y, é pijé-y.', 'Puis coupe-le et presse-le.'), ('Aprésa', 'Aprésa, mété dlo é sik.', "Ensuite, mets de l'eau et du sucre."), ('Pou fini', 'Pou fini, touné-y byen.', 'Pour finir, mélange bien.')]
T11 = [('avan', 'avant', 'Lavé-y avan ou koupé-y.', 'Lave-le avant de le couper.'), ('jous', "jusqu'à ce que", 'Touné jous i byen dou.', "Tourne jusqu'à ce que ce soit bien doux."), ('san', 'sans', 'An vlé-y san sik.', 'Je le veux sans sucre.')]
pages.append(rub('Donner une recette', 'À vous de cuisiner', "Quatre petits mots tiennent toute la recette. Essayez avec un jus de citron.")
 + boite(12, 64, 186, 70, '<h2>Le jus de citron de Nina</h2><table class="deux" style="font-size:14pt">' + ''.join(f'<tr><td style="width:46%">{KR(b)}</td><td>{c}</td></tr>' for _, b, c in JI) + '</table>', 'clair')
 + boite(12, 144, 186, 48, '<h2>Trois mots pour être précis</h2><table class="deux">' + ''.join(f'<tr><td style="width:14%"><b class="kr" style="font-size:16pt">{kr(a)}</b></td><td style="width:20%">{b}</td><td style="width:30%">{KR(c)}</td><td style="width:36%">{d}</td></tr>' for a, b, c, d in T11) + '</table>', 'jaune')
 + boite(12, 202, 122, 79, '<h2><span class="cr">✎</span> Votre recette, en quatre phrases</h2><p>Un café, un sandwich, une salade : ce que vous faites le mieux.</p>' + ''.join(f'<p class="lig" style="margin-bottom:1.6mm">{KR(a + ",")} <i></i></p>' for a, *_ in JI), 'exo')
 + boite(140, 202, 58, 79, f"<h2>À deux</h2><p>L'un lit sa recette. L'autre mime chaque geste.</p><p>On s'est perdu ?</p><p style='margin:0'>{KR('Di sa ankò, souplé.')}<br>Redis cela, s'il te plaît.</p>", 'jaune'))

# 12-13 lecture
TXT = ["Yè maten, Albè ay an jaden a-y. I kriyé : « Pyé mannyòk an mwen ! I pa ni fèy ankò ! »", "I gadé kabrit a Ludo. « Sé vou ! » Mé kabrit-la té maré, é i té ka dòmi.", "Oswa, Albè pran on chèz é on limyè. I di : « Fò an véyé ! »",
       "A minui, i vwè fèy-la ka maché ! Albè pè. « Ka sa yé ? On zonbi ? »", "I gadé byen. Anba chak fèy, té ni on foumi. Onlo foumi, yonn dèyè lòt !", "Albè ri. « Alò, sé zòt ! » É i ay di kabrit-la : « Padon ! »"]
GLO = [('kriyé', 'crier'), ('kabrit', 'le cabri'), ('maré', 'attaché'), ('chèz', 'la chaise'), ('limyè', 'la lumière'), ('véyé', 'veiller, guetter'), ('pè', 'avoir peur'), ('zonbi', 'le fantôme'), ('anba', 'sous'), ('chak', 'chaque'), ('yonn dèyè lòt', "l'un derrière l'autre"), ('padon', 'pardon')]
QR = [('Ola Albè ay yè maten ?', 'an jaden a-y'), ('Ka kabrit-la té ka fè ?', 'i té ka dòmi'), ('Ka Albè pran ?', 'on chèz é on limyè'), ('A ki lè i vwè fèy-la ka maché ?', 'a minui'), ('Kimoun ki pran fèy-la ?', 'sé foumi-la')]
pages.append(rub('Lecture', kr('Kimoun ki pran fèy-la ?'), h=109, corps='<path d="M0 0H210V130H0Z" fill="#10202A" opacity=".1"/>' + plant(34, 106, .7) + coiffe(ALBE, 84, 101, .96, geste='salut') + coiffe(LUDO, 150, 101, .92, inv=True) + plant(188, 106, .56), pos='50% 70%') + boite(12, 118, 118, 164, ''.join(f'<p style="font-size:17.6pt;line-height:1.38;margin-bottom:3.6mm">{kr(t)}</p>' for t in TXT), 'lect')
 + boite(136, 122, 62, 154, '<h2>Les mots nouveaux</h2><table class="voc" style="font-size:11.8pt">' + ''.join(f'<tr><td style="padding-right:2mm;white-space:nowrap">{kr(a)}</td><td>{b}</td></tr>' for a, b in GLO) + '</table>', 'clair'))
pages.append(bandeau(92, corps='<path d="M-2 72Q50 66 105 70T212 68V96H-2Z" fill="#3A2E3C"/>' + ''.join(foumi(x, y, k, True) for x, y, k in ((24, 78, .5), (62, 76, .46), (98, 78, .5), (134, 75, .46), (170, 77, .5))), pos='30% 100%').replace('@D@', 'traversee_tres_rare')
 + boite(12, 100, 186, 84, '<h2><span class="cr">✎</span> Répondez en quelques mots</h2>' + ''.join(f'<p class="lig">{i}. {KR(q)} <i></i></p>' for i, (q, _) in enumerate(QR, 1)), 'exo')
 + boite(12, 194, 110, 87, '<h2><span class="cr">✎</span> Donnez un conseil à Albè</h2><p>Que faut-il faire pour garder ses feuilles ? Et que ne faut-il pas faire ?</p>' + ''.join(f'<p class="lig">{KR(a)} <i></i></p>' for a in ['Fò ou', 'Fò ou', 'Fo pa ou']), 'exo')
 + boite(130, 194, 68, 87, f"<h2>Le passé, vous le connaissez</h2><p>{KR('Albè pran on chèz.')}<br>Il a pris une chaise : le geste est fait, on n'ajoute rien.</p><p style='margin:0'>{KR('Kabrit-la té ka dòmi.')}<br>Le cabri dormait : cela durait, on ajoute {KR('té ka')}.</p>", 'jaune'))
for _, r in QR: kr(r)

# 14-15 an tan lontan. Le fond vient du livre de Medhi, p. 36 et 37 (magazine/LIEUX.md) : les faits, redits avec nos mots.
AN = [('Ka ki asi tèt a madanm-la ?', "Qu'y a-t-il sur la tête de la dame ?", 'on pannyé'), ('Ki bèt ou ka vwè ?', 'Quel animal vois-tu ?', 'on bèf'), ('Ka ki asi kaz-la ?', "Qu'y a-t-il sur la case ?", 'pay'), ('Ès moun-la ka travay yonn yonn ?', 'Les gens travaillent-ils un par un ?', 'Awa, ansanm')]
for *_, r in AN: kr(r)
pages += double('La farine de manioc', "Une case de paille, un grand bassin, un feu. On vient en famille, entre voisins, et l'on ne repart pas sans sa farine.",
    [('farine-manioc', 69, '« Fabrication de la farine de manioc ». Guadeloupe.'), ('recolte-manioc', 58.9, '« Récolte du manioc ». Guadeloupe.')],
    f"<p>À gauche, un toit de paille posé sur des troncs. Dessous, un grand bassin. Par terre, des bols et des racines.</p><p>À droite, le manioc est plus haut que les gens ! Quelqu'un porte un panier sur la tête.</p><p style='margin:0'>Comptez les chapeaux : le travail se fait en plein soleil.</p>",
    ('La vie en ce temps-là', "<p>Râper, presser, chauffer : pour une seule personne, c'est trop long. On travaille donc en petits groupes, et les femmes sont nombreuses.</p><p>Au milieu du petit abri, la reine est la <b>platine</b>, le plateau de fonte où la farine sèche.</p><p style='margin:0'>Parfois on chante, pour que les bras gardent le rythme.</p>"),
    ('case_paille', platine(46, 71, .52) + sak(84, 72, .5) + botte(112, 58, .32) + panier(142, 72, .5, racine(-6, -52, .5, 14) + racine(8, -52, .5, -12))),
    ('Le geste devenu musique', "<p>Râper se dit <b class='graj'>grajé</b>. Écoutez une soirée de gwoka : l'un des rythmes s'appelle le <b>graj</b>. Il garde la mémoire du travail.</p><p style='margin:0'>Et le plus célèbre des groupes antillais a pris le nom de la galette : <b>Kassav'</b>.</p>"),
    ('groupe-bananier', 90, 55, '« Bananier, un groupe travaillant à la fabrication de la farine de manioc ».'),
    ('Regardez, et répondez', '<p>Deux ou trois mots suffisent, en kréyòl.</p>' + reponses([(a, b) for a, b, _ in AN])),
    'Photos : cartes postales anciennes de Guadeloupe, détails, pages 36 et 37 du livre.', ' '.join(f'{i}. {r}.' for i, (*_, r) in enumerate(AN, 1)))

# 16 la plante du mois. Chaque fait a sa source dans LIEUX.md ; la légende est donnée comme une légende.
FW = [('fwomajé', 'le fromager'), ('gran', 'grand'), ('rasin', 'la racine'), ('pikan', "l'épine, piquant"), ('branch', 'la branche'), ('lannuit', 'la nuit'), ('pè', 'avoir peur')]
KW = [('ses fruits donnent une fibre, le kapok', 'S'), ("un esprit y accroche sa peau, la nuit", 'L'), ('de grosses épines couvrent son tronc', 'S'), ("dormir sur son coton trouble le sommeil", 'L')]
boule = '<circle cx="66" cy="20" r="11" fill="#E8792B" opacity=".25"/><circle cx="66" cy="20" r="7" fill="#E8792B" opacity=".5"/><path d="M66 13C71 15 73 20 71 24C69 27 63 27 61 24C59 20 61 15 66 13Z" fill="#F9C83A"/><path d="M73 17Q81 10 88 12M72 22Q80 19 86 22" stroke="#E8792B" stroke-width="1.4" fill="none" opacity=".7" stroke-linecap="round"/>'
pages.append(rub('La plante du mois', 'Fwomajé, le fromager', "Le jour, un géant. La nuit, on presse le pas.", h=44, pos='50% 55%')
 + fenetre(12, 62, 90, 74, 'grand_etang', '<path d="M0 0H90V74H0Z" fill="#FFF6E0" opacity=".3"/>' + herbe(0, 58, 90, 16) + fwomaje(45, 68, .64), '50% 60%')
 + fenetre(108, 62, 90, 74, 'traversee_tres_rare', '<path d="M-2 62Q40 57 92 61V76H-2Z" fill="#1E2438"/>' + fwomaje(34, 68, .62, True) + boule, '50% 60%')
 + '<div class="etq" style="left:16mm;top:122mm;width:30mm"><b style="color:#33260F">le savoir</b>40 mètres</div><div class="etq" style="left:160mm;top:122mm;width:34mm"><b style="color:#33260F">la légende</b>une boule de feu</div>'
 + boite(12, 146, 66, 64, """<h2>Ce que l'on sait</h2><p>Il peut monter à 40 mètres. Son tronc porte de grosses épines, et d'immenses contreforts l'appuient au sol.</p><p style="margin:0">Ses fruits s'ouvrent sur une fibre légère, le <b>kapok</b> : on en a rempli des coussins.</p>""", 'clair', 'font-size:12.4pt;line-height:1.26')
 + boite(82, 146, 60, 64, """<h2>Ce que l'on raconte</h2><p>On l'appelle « l'arbre à soukougnan ». Le <b>soukougnan</b> quitte sa peau, la nuit, et s'envole en boule de feu.</p><p style="margin:0">Sa peau, dit-on, attend dans l'arbre.</p>""", 'jaune', 'font-size:12.4pt;line-height:1.26')
 + boite(146, 146, 52, 64, '<h2>Les mots</h2><table class="voc" style="margin:0 -2mm">' + ''.join(f'<tr><td style="width:21mm">{kr(a)}</td><td>{b.replace(", piquant", "")}</td></tr>' for a, b in FW) + '</table>', 'clair vserre', 'font-size:11.2pt')
 + boite(12, 217, 186, 30, f"""<h2>La date du mois</h2><p style="margin:0"><b style="font:700 15pt/1.1 Lora;color:var(--acc)">8 mars.</b> La journée internationale des droits des femmes. Regardez encore les photos de la page 14 et de la page 15 : dans l'atelier à farine, les femmes étaient nombreuses. Leurs noms n'y sont pas écrits. Connaissez-vous une {KR('fanm')} de votre famille qui savait faire la cassave ?</p>""", 'clair', 'font-size:12.2pt;line-height:1.26')
 + boite(12, 254, 186, 27, '<h2><span class="cr">✎</span> Savoir (S) ou légende (L) ?</h2><div class="duo2" style="row-gap:0">' + ''.join(f'<p class="lig" style="margin:0;font-size:12pt"><i style="flex:0 0 9mm"></i> {a}</p>' for a, _ in KW) + '</div>', 'exo', 'padding-top:5mm;padding-bottom:1.6mm'))

# 17 l'animal du mois. Pas d'yeux sur l'animal (règle du propriétaire).
FO = [('foumi', 'la fourmi'), ('fèy', 'la feuille'), ('nich', 'le nid'), ('chayé', 'porter, transporter'), ('koupé', 'couper'), ('travay', 'travailler'), ('chimen', 'le chemin')]
FVF = [('Elle mange les feuilles qu\'elle coupe.', False), ('Elle cultive un champignon.', True), ("Elle est ici depuis les Arawaks.", False), ('Elle abîme les jardins.', True)]
pages.append(rub("L'animal du mois", 'Foumi, la fourmi-manioc', "Une petite voile verte traverse le sentier. Penchez-vous : quelqu'un la porte.", h=44, pos='50% 70%')
 + fenetre(12, 62, 186, 74, 'grand_etang', '<path d="M0 0H186V74H0Z" fill="#FFF6E0" opacity=".34"/><path d="M-2 56Q46 50 93 55T188 53V76H-2Z" fill="#8A5A34"/><path d="M-2 56Q46 50 93 55T188 53V56Q140 58 93 58T-2 59Z" fill="#5BA349"/>' + foumi(128, 66, 1.28, True) + foumi(62, 63, .74, True) + foumi(22, 64, .6, True, False), '50% 60%')
 + etq('foumi-la', 'la fourmi', 150, 68, 34)
 + boite(12, 146, 112, 66, """<h2>Une jardinière sous la terre</h2><p>Elle découpe un morceau de feuille et le rapporte au nid. Elle ne le mange pas : elle en nourrit un champignon, qu'elle cultive et qui, lui, nourrit la colonie.</p><p>Elle n'est pas d'ici. Elle est sans doute arrivée avec des plantes importées : on l'a vue pour la première fois en 1954, à Morne-à-l'Eau.</p><p style="margin:0">Depuis, elle a gagné presque toute l'île. Manioc, igname, patate douce : les jardiniers la redoutent.</p>""", 'clair', 'font-size:12.4pt;line-height:1.26')
 + boite(130, 146, 68, 66, '<h2>Les mots de la fourmi</h2><table class="voc">' + ''.join(f'<tr><td>{kr(a)}</td><td>{b}</td></tr>' for a, b in FO) + '</table>', 'jaune vserre', 'font-size:11.6pt')
 + boite(12, 219, 186, 25, f"""<h2>Une croyance de chemin</h2><p style="margin:0">On dit qu'enjamber une file de fourmis sans en écraser une seule porte bonheur. Essayez donc : {KR('Atansyon foumi-la !')} Attention à la fourmi !</p>""", 'jaune', 'font-size:12.4pt;line-height:1.26')
 + boite(12, 251, 186, 30, '<h2><span class="cr">✎</span> Vrai (V) ou faux (F) ?</h2><div class="duo2" style="row-gap:0;column-gap:5mm">' + ''.join(f'<p class="lig" style="margin:0;font-size:11.8pt;flex-wrap:nowrap;min-height:7.6mm;line-height:1.15"><span style="width:auto;flex:1">{i}. {q}</span><i style="flex:0 0 8mm"></i></p>' for i, (q, _) in enumerate(FVF, 1)) + '</div>', 'exo', 'padding-top:5mm;padding-bottom:1.6mm'))

# 12 (encart) et 18 : la frégate, et les marrons des Mamelles. Sources dans LIEUX.md.
import memoire; memoire.brancher()
from memoire import ajoupa, fregate
pages[11] += memoire.saviez(12, 242, 118, 40, 38, '#BFE0E6', '<path d="M-2 33Q8 30 19 33T40 33V42H-2Z" fill="#2E8FB3"/>' + fregate(19, 17, .46, 14),
    f'<p>La <b>frégate</b> vit au-dessus de la mer, sans jamais s\'y poser : ses plumes prennent l\'eau. Elle attrape le poisson en plein vol.</p><p style="margin:0">{KR("Fo pa i mouyé !")}<br>Il ne faut pas qu\'elle se mouille !</p>', '12pt')
MAW = [('Il faut marcher la nuit.', '', 'Fò nou maché lannuit.'), ('Il ne faut pas faire de bruit.', '', 'Fo pa nou fè dézòd.'), ('Il faut planter un jardin.', '', 'Fò nou planté on jaden.')]
for *_, r in MAW: kr(r)
pages.append(memoire.page('Les marrons des Mamelles', "Deux montagnes rondes, au milieu de la forêt. On y cherchait la liberté.",
    ('mamelles_tres_rare', '<path d="M-2 66Q90 60 190 66V82H-2Z" fill="#22301F"/>' + plant(120, 77, .3) + plant(134, 75, .27) + plant(149, 78, .32) + plant(164, 75, .27) + ajoupa(72, 75, 1.05)),
    [('ajoupa', "l'abri de branches", 14, 124, 36), ('jaden', 'le jardin', 141, 82, 28)],
    ('Partir, et tenir', "<p>Sous l'esclavage, des hommes et des femmes s'enfuient des habitations. On les appelle les <b>marrons</b>.</p><p>Certains se regroupent dans les bois. Le camp des <b>Kellers</b>, du côté des Mamelles, passe pour le plus ancien et le plus grand de l'île. On y plante des jardins, on chasse, on pêche.</p><p style='margin:0'>Des gens de l'époque parlent d'une « petite république indépendante ».</p>"),
    [('bwa', 'la forêt, le bois'), ('mòn', 'la colline'), ('kaché', 'cacher'), ('kouri', 'courir'), ('lannuit', 'la nuit'), ('lib', 'libre'), ('libèté', 'la liberté')],
    ('Un lieu, une mémoire', "<p>La route de la Traversée passe aujourd'hui tout près des deux Mamelles. Arrêtez-vous un instant, et écoutez la forêt.</p><p style='margin:0'>Le mot « marron » vient de l'espagnol <b>cimarrón</b>. Il se disait d'abord du bétail échappé.</p>"),
    ('Il faut, il ne faut pas', ''.join(f'<p class="lig" style="margin:0;font-size:12pt;min-height:9.6mm;flex-wrap:nowrap"><span style="width:auto;white-space:nowrap">{i}. {a}</span><i></i></p>' for i, (a, _, _) in enumerate(MAW, 1)) + '<p style="margin:1.6mm 0 0;font-size:10.8pt">' + KR("fò") + ' ou ' + KR("fo pa") + ' : voyez page 6. « Nous » se dit ' + KR("nou") + '.</p>'),
    ' '.join(f'{i}. {r}' for i, (*_, r) in enumerate(MAW, 1)), cadrage='50% 30%'))

# 19 mots croisés
DEF = dict(MANNYÒK='La plante du numéro', RASIN='La partie que l\'on pèle', FARIN='Blanche, elle sèche au feu', KASAV='La galette', KOKO='On en garnit la galette', FOUMI='Elle porte une feuille', FWOMAJÉ='Un géant à épines', KOUTO='Il coupe', SAK='On y presse la farine', JADEN='Albè y travaille', WOUPLANTÉ='Le mot de la carte, page 20')
for w in DEF: kr(w.lower())
GX, PX_, LX, HX = croise(DEF); num = numeros(PX_); assert len(PX_) == len(DEF) == 11, len(PX_)
VF_ = lambda l: num_l('V' if v else 'F' for _, v in l)
sol_ = S('Page 3', num_l(r for *_, r in QA3)) + S('Page 5', num_l(REPQ)) + S('Page 6', num_l(s for _, s in EX6)) + S('Page 7', num_l(s for _, s in EX7)) + S('Page 8', 'De haut en bas : ' + ' · '.join(map(str, REP8)) + '. Et ensuite, on ajoute le coco, et l\'on mange.') + S('Page 13', num_l(b for _, b in QR))
EC = min(9.6, 94 / LX, 88 / HX); L2 = min(56, 60*LX/HX)
pages.append(rub('Mots croisés', 'Onze mots du numéro', f'Sans {KR("-la")}, et avec les accents.')
 + boite(12, 60, 100, 100, svg(f'-.5 -.5 {LX*10+1} {HX*10+1}', grille_croisee(GX, num), f'width:{LX*EC:.1f}mm;height:{HX*EC:.1f}mm;margin:0 auto'), 'cx')
 + boite(118, 62, 80, 98, '<h3>Horizontalement</h3>' + definitions(DEF, PX_, num, 'h') + '<h3 style="margin-top:3mm">Verticalement</h3>' + definitions(DEF, PX_, num, 'v'), 'clair df dfp', 'font-size:12.4pt')
 + boite(12, 171, 186, 110, '<h2>Les solutions</h2><div class="solp"><div>' + sol_ + '</div><div>' + S('Page 16', 'Ligne par ligne : ' + ' · '.join(l for _, l in KW)) + S('Page 17', VF_(FVF))
  + '<h3>Page 19, à l\'envers</h3>' + svg(f'-.5 -.5 {LX*10+1} {HX*10+1}', grille_croisee(GX, num, True), f'width:{L2:.1f}mm;height:{L2*HX/LX:.1f}mm;transform:rotate(180deg)') + '</div></div>', 'jaune deux'))

# 20 la carte
carte_du_numero('wouplanté', 'chassecroise', 1)
pages.append(rub('La carte du numéro', 'Wouplanté, au marché', h=100, pos='0% 100%').replace('@D@', 'marche_trois_rivieres_tres_rare')
 + carte_lue('wouplante', 138, 38, 48, ('force', 'scene', 'nom', 'jeu', 'etoiles'))
 + legende(113, [('Le nombre : 9', 'Ses neuf lettres.'), ('La scène', 'Le marché, la nuit.'), ('Le mot', KR('wouplanté')), ('Le jeu', 'Mo an plas.'), ('Quatre étoiles', 'Très rare.')], '10.4pt')
 + boite(12, 133, 122, 72, """<h2>Replanter, sans une seule graine</h2><p>On arrache le pied de manioc, on garde les racines, et l'on ne jette pas la tige. Coupée en morceaux, puis remise en terre, elle repart.</p><p>Il faut attendre huit à dix mois avant de récolter. Et tout recommence, avec un bout de bois.</p><p style="margin:0">Sur la carte, la nuit est tombée sur le marché de Trois-Rivières. Le papier jauni et le cachet de la poste annoncent la série « An tan lontan ».</p>""", 'clair', 'font-size:12.4pt')
 + boite(140, 133, 58, 72, '<h2>Le manioc, ici</h2>' + reperes_lieu([('2020', "68 hectares de manioc sont plantés dans l'archipel."), ('2024', "L'UNESCO inscrit la cassave, portée par cinq pays voisins, dont Haïti et Cuba.")], 'var(--acc)'), 'jaune')
 + boite(12, 214, 106, 30, f'<h2>À retenir</h2><p style="margin:0">{KR("Fò nou wouplanté tij-la.")}<br>Il faut que nous replantions la tige.</p>', 'jaune', 'font-size:13pt;line-height:1.3')
 + boite(124, 214, 74, 30, "<h2>Où la gagner</h2><p style='margin:0'>Dans l'application, onglet <b>Jé</b>, puis <b>Mo an plas</b>, niveau Facile.</p>", 'clair', 'font-size:11.8pt;line-height:1.25')
 + boite(12, 252, 186, 29, f'<h2><span class="cr">✎</span> Et vous, que faut-il faire ce mois-ci ?</h2><p class="lig" style="margin:0">{KR("Fò an")} <i></i></p><p class="lig" style="margin:0">{KR("Fo pa an")} <i></i></p>', 'exo'))

# 22 l'application : touches comptées par clavier.js
PHRASE = 'Fò nou achté kasav !'
import agenda; agenda.brancher()
pages.append(agenda.page('a2-n04'))
pages.append(promo('a2-n04', 'case_paille_haut', 'La liste des courses ?<br>En kréyòl.', 'Le clavier connaît les mots du kréyòl, et vous souffle la suite.',
    'Nina', svg('-16.5 -60 34 34', pp(NINA, 0, 0, 1)), f'<p class="kr">{kr("Ka fò nou achté ?")}</p>', kr('Fò nou') + ' <u>ach</u>',
    f'<p>Nina demande ce qu\'il faut acheter. Répondez-lui :</p><p>{KR(PHRASE)}</p><ol><li>Tapez les premières lettres.</li><li>Touchez le mot dès qu\'il apparaît.</li><li>Recommencez avec votre liste.</li></ol>', 12, PHRASE,
    '<p><b>Le mois prochain :</b> départ pour la pêche</p><p>famibelle.github.io/KreyolKeyb</p>', pos='0% 100%'))

SUITE = [('', ''), ('', ''), ('case_paille', 'Demander'), ('case_paille', 'Lire'), ('', 'Répondre'), ('tambours', 'Comprendre'), ('case_paille', 'Remplacer'), ('riviere_peres', 'Cuisiner'), ('', 'Jouer'), ('', 'Réviser'),
         ('fontaine_marche', 'Expliquer'), ('case_paille', 'Lire'), ('traversee_tres_rare', 'Écrire'), ('case_paille', 'Regarder'), ('', 'Répondre'), ('grand_etang', 'Planter'), ('traversee', 'Observer'), ('sofaia', 'Jouer'), ('marche_trois_rivieres_tres_rare', 'Découvrir'), ('', 'Sortir'), ('', '')]
SUITE.insert(17, ('mamelles', 'Se souvenir'))
ecrire(ICI, pages, 'Klavyé Kréyòl A2, n° 4', SUITE, 'a2', range(1, 23))
