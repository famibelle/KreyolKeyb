#!/usr/bin/env python3
"""Numéro 5 du magazine pour adultes débutants (A1), la marchande de poisson : écrit index.html (18 pages A4).

    python3 magazine/fabriquer.py a1-n05

Tout texte en kréyòl passe par kr() : chaque mot doit exister dans le corpus, le dictionnaire ou les gloses.
Les solutions sortent des mêmes données que les exercices.
"""
import sys
from pathlib import Path
ICI = Path(__file__).resolve().parent
sys.path.insert(0, str(ICI.parent))
from adultes import *
import adultes
import jeux; jeux.brancher()
from pwason import *
from kako import panier, chodyere, _g
from antan import photo
from nature import sable
from une import decoupe
pages = []
adultes.CSS += '''
.etq{position:absolute;text-align:center;white-space:nowrap;font-size:10.4pt;line-height:1.2;background:#FFFDF5;padding:1.2mm 0 1.4mm;box-shadow:.4mm .7mm 0 rgba(16,32,42,.3)}.etq b{display:block;font-size:15pt}
.gras td{font-size:13pt}.serre .som{padding:.28mm 0}.serre .som>b{font-size:14pt}.serre .som strong{font-size:10.6pt}.serre .som div span{font-size:9.5pt}
.glos .voc td+td{padding-left:2.4mm}.solp{font-size:9.6pt;line-height:1.1}.solp h3{margin-top:.6mm}.vserre .voc td{padding:.85mm 0}.vserre .vf td,.vserre .vf th{padding:.6mm}
.rep4 p{display:flex;gap:4mm;align-items:center;margin:0 0 2.2mm;font-size:13.4pt}.rep4 i{width:9mm;height:9mm;border:.45mm solid #3E2910;flex:none}
.et{position:absolute;box-sizing:border-box;background:#FFFDF5;box-shadow:.4mm .8mm 1mm rgba(16,32,42,.3);padding:2.4mm 3mm;text-align:center;line-height:1.2}.et svg{display:block;width:100%;height:30mm;background:var(--or)}.et .kr{display:block;font-size:15pt;margin-top:1.8mm;line-height:1.15}.et small{font-size:11.4pt;color:#4A4234}
.et>i{position:absolute;left:-1.6mm;top:-1.6mm;width:10mm;height:10mm;line-height:9.6mm;background:var(--acc);color:#fff;font:700 16pt/9.6mm Lora;z-index:2}
.ordre p{display:flex;gap:3.6mm;align-items:center;margin:0 0 1.5mm;font-size:13.6pt;line-height:1.15}.ordre i{width:8mm;height:8mm;border:.45mm solid #3E2910;flex:none}
.tb3{width:100%;border-collapse:collapse;font-size:14pt}.tb3 th{text-align:left;background:var(--acc);color:#FFF8E6;padding:1.3mm 3mm;font:700 13pt/1.2 Lora}.tb3 td{padding:1.7mm 3mm;border-bottom:.25mm solid var(--fil);line-height:1.18}.tb3 small{display:block;font-size:11.2pt;color:#4A4234}
'''
adultes.CSS += '''div.une h1{font-size:33pt;top:61mm}.diz{display:grid;grid-template-columns:repeat(5,1fr);gap:3mm;text-align:center}.diz div{background:var(--or);padding:2.4mm 0}.diz b{display:block;font:700 22pt/1 Lora;color:var(--acc)}.diz span{color:#A81222;font-weight:700;font-size:14pt}.nb{white-space:nowrap}.trou{display:inline-block;width:26mm;height:5mm;border-bottom:.35mm solid #4A4234}'''
SUJETS.update({"Sur l'étal, ce matin": ('poisson', '#E0662E', 27), 'Celui-ci, et pas un autre': ('bulle', '#C41627', 25), 'À la balance': ('poisson', '#3F7FA6', 27), 'De soixante à cent': ('krab', '#3D7FB5', 25), 'Onze mots du numéro': ('crayon', '#E8A02E', 25)})
def coiffe(qui, x, y, k, inv=False, geste='bas'): return f'<g transform="translate({x} {y}) scale({-k if inv else k} {k})">{perso(qui, 0, 0, 1, geste=geste)}</g>'
def etq(m, f, x, y, w): return f'<div class="etq" style="left:{x:.1f}mm;top:{y:.1f}mm;width:{w}mm">{KR(m)}{f}</div>'
def etal(x, y, l, h=12): return f'<path d="M{x} {y}H{x+l}V{y+3}H{x}Z" fill="#E8F1F1"/><path d="M{x} {y+3}H{x+l}V{y+h}H{x}Z" fill="#2E7D94"/><path d="M{x} {y+3}H{x+l}V{y+4.6}H{x}Z" fill="#10202A" opacity=".25"/>'

# 1 couverture : la balance, le vivaneau et le crabe
pages.append(couverture(('#12566B', '#FFE1A0', '#FFF6E0'), 'Niveau A1', 'Le magazine pour débuter en kréyòl guadeloupéen', 'N° 5 · Mensuel · Gratuit', 'La marchande de poisson', ['Choisir, peser, payer', 'Celui-ci, et pas un autre', 'An tan lontan : la mer à vendre'], 'depart_peche_haut_peu_commun', 74,
    '<ellipse cx="105" cy="286" rx="92" ry="8" fill="#10202A" opacity=".4" filter="url(#uflou)"/>' + balans(105, 284, 2.35, vivanno(1, -6, .5), True, 4) + krab(176, 281, .84) + balawou(50, 279, 1.05) + ''))

# 2 édito et sommaire
SOM = [(3, 'Premiers mots', "Sur l'étal, ce matin"), (4, 'Une scène, six répliques', 'Il est à combien ?'), (6, 'La règle du numéro', 'Celui-ci, et pas un autre'), (7, 'Peser', 'À la balance'), (8, 'Les nombres', 'De soixante à cent'),
       (9, 'La grande image', "L'étal au bord de l'eau"), (11, 'An tan lontan', 'La mer à vendre'), (12, 'La plante du mois', 'Le raisinier du bord de mer'), (13, "L'animal du mois", 'Tòti, la tortue'),
       (14, 'La lecture', "Au retour d'Albè"), (16, 'Mémoire du pays', 'Manman dlo, la dame des eaux'), (17, 'Mots croisés et solutions', 'Onze mots du numéro'), (18, 'La carte du numéro', 'Karant, à la Pointe des Châteaux'), (19, 'À ne pas rater', 'Le calendrier d\'avril'), (20, 'Notre application', 'Le défi du mois')]
for w in ('An tan lontan', 'Tòti', 'Karant'): kr(w)
pages.append('<div class="colonne">' + decor('depart_peche', 'width:100%;height:100%;display:block', '30% 100%') + svg('0 0 70 297', coiffe(TITIN, 35, 277, 1.05), 'position:absolute;inset:0;width:70mm;height:297mm') + '</div>' + boite(76, 16, 122, 60, f'<div class="moien">{kr("Ka ou vlé ?")}</div><p class="gd">« Que veux-tu ? » Il est tôt, les canots rentrent, et l\'étal brille. Il faut choisir vite, montrer du doigt, faire peser, payer. Ce mois-ci, vous achetez votre poisson en kréyòl, du premier bonjour jusqu\'au court-bouillon.</p>')
 + boite(76, 72, 122, 154, ''.join(f'<div class="som"><b><span>{p}</span></b><div><strong>{t}</strong><span>{s}</span></div></div>' for p, t, s in SOM), 'serre')
 + boite(10, 18, 52, 98, "<h2>Vous saurez</h2><ul><li>nommer huit animaux de la mer</li><li>dire « celui-ci »</li><li>demander un prix, faire peser</li><li>compter jusqu'à cent</li><li>lire une histoire au bord de l'eau</li></ul>", 'clair')
 + boite(10, 122, 52, 84, '<h2>Mode d\'emploi</h2><p><b class="kc">En rouge</b>, le kréyòl. Lisez-le toujours à voix haute.</p><p>Le crayon <span class="cr">✎</span> signale un exercice. Les solutions sont page 17.</p>', 'clair')
 + mentions(227, 56, SOURCES, 'Lora et Source Sans 3', 76, 122, 'oursclair'))

# 3 premiers mots : l'étal, deux rangées
MOTS = [('vivanno', 'le vivaneau', lambda x, y: vivanno(x, y - 15, .58)), ('dorad', 'la daurade', lambda x, y: dorad(x, y - 15, .58)), ('ton', 'le thon', lambda x, y: ton(x, y - 14, .58)), ('balawou', 'le balaou', lambda x, y: balawou(x - 1, y - 12, .54)),
        ('krab', 'le crabe', lambda x, y: krab(x, y - 10, .66)), ('lanbi', 'le lambi', lambda x, y: lanbi(x, y - 13, .62)), ('chatou', 'le poulpe', lambda x, y: chatou(x, y - 13.6, .5)), ('chadwon', "l'oursin", lambda x, y: chadwon(x, y - 14, .64))]
DEV = [('Il a huit bras.', 'chatou'), ('Il pique !', 'chadwon'), ('Il pince !', 'krab'), ('Sa coquille est rose dedans.', 'lanbi')]
glace = lambda y: f'<path d="M4 {y-7}' + 'q4.45-5 8.9 0'*20 + f'V{y+4}H4Z" fill="#DDEEF0"/><path d="M4 {y-5}' + 'q4.45-4 8.9 0'*20 + f'V{y+4}H4Z" fill="#F6FBFB"/>' + etal(0, y, 186, 6)
pages.append(rub('Premiers mots', "Sur l'étal, ce matin", "Lisez les étiquettes à voix haute, puis cachez-les, et recommencez.")
 + fenetre(12, 62, 186, 106, 'mamelles', '<path d="M0 0H186V106H0Z" fill="#BFE0E2"/>' + ''.join(f'<path d="M{x} 0V106" stroke="#A7D0D4" stroke-width=".5"/>' for x in range(0, 187, 15)) + glace(35) + glace(86) + ''.join(d(23.2 + 46.5*(i % 4), 35 + 51*(i // 4)) for i, (_, _, d) in enumerate(MOTS)))
 + ''.join(etq(a, b, 12 + 7.2 + 46.5*(i % 4), 62 + 39.4 + 51*(i // 4), 32) for i, (a, b, _) in enumerate(MOTS))
 + boite(12, 180, 90, 46, f'<h2>La phrase à retenir</h2><p class="ph" style="font-size:21pt">{kr("Ou ni krab ?")}</p><p style="margin:2mm 0 0">« Vous avez du crabe ? » Changez le dernier mot, et vous avez huit questions.</p>', 'jaune')
 + boite(108, 180, 90, 46, f'<h2>Trois mots en plus</h2><table class="voc"><tr><td>{kr("pwason")}</td><td>le poisson</td></tr><tr><td>{kr("machann")}</td><td>la marchande, le marchand</td></tr><tr><td>{kr("lanmè")}</td><td>la mer</td></tr></table>', 'clair')
 + boite(12, 238, 186, 43, '<h2><span class="cr">✎</span> Qui est-ce ?</h2><div class="duo2" style="row-gap:0">' + ''.join(f'<p class="lig" style="font-size:12.8pt"><span style="width:auto;white-space:nowrap">{i}. {a}</span><i></i></p>' for i, (a, _) in enumerate(DEV, 1)) + '</div>', 'exo'))
for _, w in DEV: kr(w)

# 4-5 la scène : Nina et Ludo chez Man Titin
PAN = [('g', NINA, 'Bonjou Titin ! Ki pwason ou ni ?', 'Bonjour Titin ! Quels poissons as-tu ?'), ('d', TITIN, 'Gadé ! Vivanno, dorad é balawou.', 'Regarde ! Vivaneau, daurade et balaou.'),
       ('g', NINA, 'Kijan vivanno-la ka vann ?', 'Le vivaneau est à combien ?'), ('d', TITIN, 'Douz éwo on kilo. I fré !', 'Douze euros le kilo. Il est frais !'),
       ('g', LUDO, 'An vlé pwason-lasa !', 'Je veux ce poisson-ci !'), ('d', TITIN, 'Dakò ! An ka pézé-y ba-w.', "D'accord ! Je te le pèse.")]
def case(i):
    cote, qui, k, f = PAN[i]; y = 57
    client = coiffe(LUDO if i > 3 else NINA, 19, y, .72, geste={0: 'salut', 2: 'parler', 4: 'montrer'}.get(i, 'bas'))
    titin = coiffe(TITIN, 74, y, .7, True, 'parler' if qui == TITIN else 'bas')
    sur = balans(47, 54, .42, vivanno(1, -6, .5) if i == 5 else '', i == 5, 0 if i == 5 else 0) + (vivanno(76, 50.6, .3) if i < 5 else '') + dorad(77 if i == 5 else 62, 50.8, .27) + balawou(80 if i == 5 else 70, 46.2, .22)
    return pan(i + 1, cote, kr(k), f, 'les_saintes', client + titin + etal(33, 54, 60, 14) + sur, (19, y, .72) if cote == 'g' else (74, y, .7), '30% 70%', {0: 22, 1: 21, 2: 21, 3: 22, 4: 21, 5: 22}[i])
pages.append(rub('Une scène, six répliques', 'Il est à combien ?', "Lisez d'abord les bulles. La traduction est sous chaque image.", h=52, pos='50% 75%') + boite(12, 74, 186, 206, ''.join(case(i) for i in range(4)), 'pans'))
REP = [('Ki pwason ou ni ?', 'B'), ('Kijan dorad-la ka vann ?', 'D'), ('Pwason-la fré ?', 'A'), ('Ou vlé pwason-lasa ?', 'C')]
CHO = [('A', 'Wi, i sòti an dlo bonmaten-la !'), ('B', 'An ni ton é balawou.'), ('C', 'Awa, i two gwo.'), ('D', 'Dis éwo on kilo.')]
pages.append('<i data-titre="Il est à combien ? La suite" hidden=""></i>' + boite(12, 16, 186, 104, ''.join(case(i) for i in (4, 5)), 'pans')
 + boite(12, 128, 90, 68, f"<h2>À combien ?</h2><p class='ph'>{kr('Kijan i ka vann ?')}</p><p style='margin:2mm 0 0'>Mot à mot : « Comment cela se vend ? » C'est la question du marché. Vous connaissez déjà {KR('Ki pri ?')}, « Quel prix ? ». Les deux se disent.</p>", 'jaune')
 + boite(108, 128, 90, 68, "<h2>Chez la marchande</h2><table class=\"voc\">" + ''.join(f'<tr><td>{kr(a)}</td><td>{b}</td></tr>' for a, b in [('vann', 'vendre'), ('achté', 'acheter'), ('pézé', 'peser'), ('nétwayé', 'nettoyer'), ('fré', 'frais'), ('balans', 'la balance')]) + '</table>', 'clair vserre')
 + boite(12, 205, 186, 76, '<h2><span class="cr">✎</span> À chaque question sa réponse : écrivez la lettre</h2><div class="duo2 rep4"><div>' + ''.join(f'<p><i></i>{KR(q)}</p>' for q, _ in REP) + '</div><div>' + ''.join(f'<p style="min-height:9mm"><b>{l}</b>{KR(t)}</p>' for l, t in CHO) + '</div></div>', 'exo'))

# 6 la règle : -lasa
TROIS = [('Le poisson', f'{KR("-la")}, derrière le mot.', 'pwason-la', vivanno(0, 0, .42)), ('Ce poisson-ci', f'{KR("-lasa")}, derrière le mot.', 'pwason-lasa', vivanno(0, 0, .42) + fil('M0-19V-10M-3-13L0-9.4L3-13', '#C41627', 1.6)), ('Ces poissons-ci', f'{KR("sé")} devant, {KR("-lasa")} derrière.', 'sé pwason-lasa', ''.join(vivanno(a, b, .27) for a, b in ((-13, -6), (11, -4), (-2, 6))))]
ORD = [('ce crabe-ci', 'krab-lasa'), ('cette balance-ci', 'balans-lasa'), ('ces lambis-ci', 'sé lanbi-lasa'), ('ces marchandes-ci', 'sé machann-lasa'), ('Je veux ce thon-ci.', 'An vlé ton-lasa.')]
pages.append(rub('La règle du numéro', 'Celui-ci, et pas un autre', f"« Ce », « cet », « cette » : le français hésite. Le kréyòl colle {KR('-lasa')} au bout du mot, et montre du doigt.")
 + ''.join(boite(12 + 63.5*i, 64, 59, 78, f'<h2>{t}</h2><div style="height:27mm">{svg("-24 -20 48 34", d, "width:100%;height:27mm;display:block")}</div><p class="kr" style="font:700 18pt/1.15 Lora;margin:1mm 0 2mm">{kr(a)}</p><p style="margin:0">{s}</p>', ('clair', 'jaune', 'clair')[i]) for i, (t, s, a, d) in enumerate(TROIS))
 + boite(12, 152, 90, 58, f"<h2>Pour s'en souvenir</h2><p>Au numéro 1, {KR('-la')} fermait la marche. <span class='nb'>{KR('-lasa')}</span> fait pareil, avec deux lettres de plus, comme un doigt qui s'allonge.</p><p style='margin:0'>Masculin ou féminin ? Peu importe.</p>", 'jaune')
 + boite(108, 152, 90, 58, f"<h2>Et « c'est quoi, ça ? »</h2><p class='ph' style='margin:0'>{kr('Ka sa yé ?')}</p><p style='margin:0 0 2mm'>Qu'est-ce que c'est ?</p><p class='ph' style='margin:0'>{kr('Sa sé on chadwon.')}</p><p style='margin:0'>Ça, c'est un oursin.</p>", 'clair')
 + boite(12, 220, 122, 61, '<h2><span class="cr">✎</span> Montrez du doigt, en kréyòl</h2>' + ''.join(f'<p class="lig" style="margin-bottom:1mm;min-height:7.6mm"><span style="width:48mm;white-space:nowrap">{i}. {a}</span><i></i></p>' for i, (a, _) in enumerate(ORD, 1)), 'exo')
 + boite(140, 220, 58, 61, f"<h2>Lu dans le corpus</h2><p style='margin:0'><b class='kr'>{cite('Ba kimoun ou ka pòté sé flè-lasa ?')}</b><br>À qui portes-tu ces fleurs ?</p><p style='margin:2mm 0 0'><b class='kr'>{cite('Kijan sé moun-lasa yé ?')}</b><br>Comment sont ces gens ?</p><p style='margin:2mm 0 0;font-size:10.4pt'>Corpus Potomitan.</p>", 'jaune', 'font-size:12.6pt;line-height:1.24'))
for _, s in ORD: kr(s)

# 7 peser : les prix sont ceux de l'exercice, pas ceux du marché
POI = [('on liv', 'une livre, 500 g', 1, .34), ('on kilo', 'un kilo', 1, .5), ('dé kilo', 'deux kilos', 2, .5)]
PRI = [('vivanno', 'le vivaneau', 12), ('dorad', 'la daurade', 10), ('ton', 'le thon', 11), ('balawou', 'le balaou', 6)]; P_ = {a: c for a, _, c in PRI}
NB = {6: 'sis', 12: 'douz', 22: 'venndé', 30: 'trant'}
CPT = [('Dé kilo balawou', 2*P_['balawou']), ('On liv vivanno', P_['vivanno']//2), ('Twa kilo dorad', 3*P_['dorad']), ('Dé kilo ton', 2*P_['ton'])]
def pesee(i, n, t): return balans(33 + 60*i, 57, .68, ''.join(vivanno(1, -6 - 10*j, t) for j in range(n)))
pages.append(rub('Peser', 'À la balance', "Le nombre, la mesure, puis la chose : trois mots se suivent, sans rien entre eux.")
 + fenetre(12, 62, 186, 74, 'mamelles', '<path d="M0 0H186V74H0Z" fill="#BFE0E2"/>' + ''.join(f'<path d="M{x} 0V74" stroke="#A7D0D4" stroke-width=".5"/>' for x in range(0, 187, 15)) + etal(0, 57, 186, 18) + ''.join(pesee(i, n, t) for i, (_, _, n, t) in enumerate(POI)))
 + ''.join(etq(a, b, 12 + 12 + 60*i, 122.6, 42) for i, (a, b, *_) in enumerate(POI))
 + boite(12, 146, 90, 56, f"<h2>Commander</h2><p style='margin:0 0 2.4mm'><b class='kr'>{kr('On kilo ton, souplé.')}</b><br>Un kilo de thon, s'il vous plaît.</p><p style='margin:0 0 2.4mm'><b class='kr'>{kr('An vlé on liv balawou.')}</b><br>Je veux une livre de balaous.</p><p style='margin:0'><b class='kr'>{kr('Ou pé nétwayé-y ?')}</b><br>Vous pouvez le nettoyer ?</p>", 'jaune')
 + boite(108, 146, 90, 56, '<h2>Les prix du jour, au kilo</h2><table class="menu">' + ''.join(f'<tr><td>{KR(a)} <small style="display:inline">{b}</small></td><td>{c} €</td></tr>' for a, b, c in PRI) + '</table><p style="margin:1mm 0 0;font-size:10.6pt">Des prix inventés, pour l\'exercice.</p>', 'clair vserre')
 + boite(12, 212, 186, 69, '<h2><span class="cr">✎</span> Combien payez-vous ? Écrivez le prix en lettres</h2>' + ''.join(f'<p class="lig" style="margin-bottom:2mm"><span style="width:62mm">{i}. {KR(a)}</span><i></i>{KR("éwo")}</p>' for i, (a, _) in enumerate(CPT, 1)), 'exo'))
for _, n in CPT: kr(NB[n])

# 8 les nombres, et compter les animaux dans l'eau
DIZ = [(60, 'swasant'), (70, 'swasanndis'), (80, 'katrèven'), (90, 'katrèven-dis'), (100, 'san')]
for _, a in DIZ: kr(a)
VIV = [(20, 22, 0), (52, 50, 0), (98, 20, 1), (128, 56, 0), (166, 30, 1)]; DOR = [(34, 66, 0), (80, 38, 0), (160, 64, 1)]; BAL = [(60, 14, 0), (26, 40, 0), (66, 28, 1), (112, 36, 0), (148, 14, 0), (104, 70, 1), (142, 42, 1)]
MER = [('vivanno', len(VIV), 'senk'), ('dorad', len(DOR), 'twa'), ('balawou', len(BAL), 'sèt'), ('tòti', 1, 'yonn')]
assert [n for _, n, _ in MER] == [5, 3, 7, 1]
SAU = [('trant', 0), ('karant', 1), ('senkant', 0), ('swasant', 1), ('swasanndis', 1), ('katrèven', 0), ('katrèven-dis', 1), ('san', 0)]
pages.append(rub('Les nombres', 'De soixante à cent', f"Au numéro 2, vous comptiez jusqu'à {KR('swasant')}. Quatre mots de plus, et vous voilà à cent.")
 + boite(12, 62, 186, 24, ''.join(f'<div><b>{n}</b><span>{kr(a)}</span></div>' for n, a in DIZ), 'diz')
 + fenetre(12, 96, 186, 82, 'mamelles', '<path d="M0 0H186V82H0Z" fill="#2E8FB3"/><path d="M0 0H186V30Q140 40 93 32T0 34Z" fill="#5DB4C6"/><path d="M0 0H186V12Q130 20 80 13T0 16Z" fill="#8FD0D6"/><path d="M0 76Q40 70 93 76T186 73V82H0Z" fill="#E3CF9E"/>'
     + ''.join(vivanno(a, b, .36, inv=bool(c)) for a, b, c in VIV) + ''.join(dorad(a, b, .36, inv=bool(c)) for a, b, c in DOR) + ''.join(balawou(a, b, .32, 0, bool(c)) for a, b, c in BAL) + tortue(82, 57, .42))
 + boite(12, 188, 90, 93, '<h2><span class="cr">✎</span> Comptez les animaux dans l\'eau</h2>' + ''.join(f'<p class="lig" style="margin-bottom:1.6mm"><span style="width:44mm">{KR("Konmen " + a + " ?")}</span><i></i></p>' for a, *_ in MER) + f'<p style="margin:1mm 0 0">{KR("Konmen ?")} Combien ?</p>', 'exo')
 + boite(108, 188, 90, 56, '<h2><span class="cr">✎</span> De dix en dix : il en manque quatre</h2><p style="margin:0;line-height:2">' + ', '.join('<i class="trou"></i>' if t else KR(a) for a, t in SAU) + '.</p>', 'exo')
 + boite(108, 250, 90, 31, f"<h2>À voix haute</h2><p style='margin:0'>{KR('Man Titin ni swasanndis lanné.')}<br>Man Titin a soixante-dix ans. Et vous ?</p>", 'jaune', 'font-size:12.6pt;line-height:1.25'))
for *_, a in MER: kr(a)

# 9-10 la grande image, puis les réponses
D_ = dict(pwason=vivanno(0, 0, 1.75), krab=krab(0, 8, 1.75), lanbi=lanbi(0, 4, 1.75), chatou=chatou(0, 4, 1.9), chadwon=chadwon(0, 0, 2.3), toti=tortue(0, 4, 1.5), kannot=kannot(0, 24, 1.5), nas=nas(0, 40, 1.8), balans=balans(0, 52, 1.9, vivanno(1, -5, .42)),
          lanme='<clipPath id="rlanme"><circle r="50"/></clipPath><circle r="50" fill="#BFE4EA"/><g clip-path="url(#rlanme)">' + vagues(k=1.7, y=8) + '<path d="M-60 40H60V60H-60Z" fill="#E3CF9E"/></g>', sitwon=decoupe('sitwon', 0, 0, 92, '#A9C23F', leger=True), rezen=grappe(24, -44, 2.6) + feuille_ronde(-26, 4, 3))
CARTES = [('pwason', 'pwason', 'le poisson', 'Pwason-lasa fré.'), ('krab', 'krab', 'le crabe', 'An vlé dé krab.'), ('lanbi', 'lanbi', 'le lambi', 'Mi on bèl lanbi !'),
          ('chatou', 'chatou', 'le poulpe', 'Chatou-la ni uit pat.'), ('chadwon', 'chadwon', "l'oursin", 'Pa touché chadwon-la !'), ('toti', 'tòti', 'la tortue', 'Tòti-la ka najé.'),
          ('kannot', 'kannòt', 'le canot', 'Kannòt-la asi dlo-la.'), ('nas', 'nas', 'la nasse, le casier', 'Nas-la plen !'), ('balans', 'balans', 'la balance', 'Mété-y asi balans-la.'),
          ('lanme', 'lanmè', 'la mer', 'Lanmè-la bèl jòdila.'), ('sitwon', 'sitwon', 'le citron', 'Tibwen sitwon, souplé.'), ('rezen', 'rézen', 'le raisin', 'Rézen-la dou.')]
from jeux import *
D = D_
COUCHES9 = ['<path d="M0 60Q50 57 93 60T186 59V112H0Z" fill="#2E8FB3"/><path d="M0 76Q50 73 93 76T186 75V112H0Z" fill="#3FA6C0"/><path d="M0 104Q50 99 100 104T186 102V182H0Z" fill="#E3CF9E"/>', ('kannot', 46, 80, 26, dict(l=52, ombre=False)), ('toti', 150, 98, 24, dict(ombre=False)), ('rezen', 156, 50, 40, dict(ombre=False, dx=22, dy=30)),
    coiffe(TITIN, 93, 140, 1.0), fond(128, '#2E7D94'), etagere(128), ('pwason', 22, 125, 24, dict(l=32)), ('chatou', 58, 125, 22), ('lanbi', 128, 125, 21), ('chadwon', 164, 125, 23), ('balans', 30, 177, 34), ('krab', 82, 177, 22), ('sitwon', 118, 177, 14), ('nas', 156, 177, 27)]
pages.append(grande_image("La grande image : l'étal au bord de l'eau", CARTES, D, 5, 'les_saintes', COUCHES9, points={'lanme': (112, 88, 112, 88)}, pos='35% 0%', haut=60))
pages.append(verifier(CARTES, D, 5, f"""L'un montre un animal de l'image. L'autre le commande : {KR('An vlé krab-lasa, souplé.')}"""))

# 11 an tan lontan. Le fond vient du livre de Medhi, p. 108 et 109 (magazine/LIEUX.md) : les faits, redits avec nos mots.
CHER = [("Un large chapeau", 'on chapo'), ("Des animaux à pinces", 'krab'), ("Deux marmites", 'dé chodyè'), ("Une main tendue", 'on lanmen')]
pages.append(rub('An tan lontan', 'La mer à vendre', "Les pêcheurs prennent, les marchandes vendent. La mer passe de main en main.")
 + photo('marchandes-de-homards-173', 12, 64, 64, 88.4, 'Marchandes de homards et de crabes.')
 + photo('marchandes-de-roussins', 82, 64, 62, 88.2, 'Marchandes de « roussins ».')
 + boite(150, 68, 48, 90, "<h2>Regardez bien</h2><p>À gauche, on vend ce que l'on appelle ici un homard. Cherchez ses pinces : il n'en a pas. C'est une langouste.</p><p style='margin:0'>À droite, une main montre, l'autre soupèse. Le marché se fait déjà.</p>", 'jaune', 'font-size:12.4pt;line-height:1.26')
 + boite(12, 172, 122, 62, """<h2>La vie en ce temps-là</h2><p>La mer est tout près, et elle nourrit. Homards, crabes, lambis : ce goût vient des Kalinagos, que l'on appelait alors les Caraïbes. On les prépare dans des sauces généreuses.</p><p style="margin:0">Les marchandes prolongent le travail des pêcheurs. Sur ces cartes postales, elles posent dans leurs beaux habits, la coiffe nouée, leur marchandise à leurs pieds.</p>""", 'clair', 'font-size:12.6pt;line-height:1.27')
 + boite(140, 172, 58, 62, "<h2>Un mot retrouvé</h2><p>La légende dit <b>roussins</b>. Nos livres ne l'expliquent pas. On nous a donné la réponse : c'est un crustacé.</p><p style='margin:0'>Regardez à gauche, sur le plateau : des pattes dépassent. Et chez vous, dit-on encore ce mot ?</p>", 'jaune', 'font-size:12.4pt;line-height:1.26')
 + boite(12, 243, 186, 34, '<h2><span class="cr">✎</span> Trouvez-les sur les photos, et nommez-les en kréyòl</h2><div class="duo2" style="row-gap:0">' + ''.join(f'<p class="lig" style="margin:0;min-height:8.4mm;font-size:12.6pt"><span style="width:44mm">{i}. {a}</span><i></i></p>' for i, (a, _) in enumerate(CHER, 1)) + '</div>', 'exo', 'padding-top:5mm;padding-bottom:1.6mm')
 + '<div class="b" style="left:12mm;top:280mm;width:134mm;font-size:7.6pt;line-height:1.25;color:#4A4234">Photos : cartes postales anciennes, détails. « La Guadeloupe illustrée », n° 173, et « Guadeloupe, Marchandes de roussins ». D\'après « Scènes des Antilles antan lontan », HC Éditions, 2009, pages 108 et 109.</div>')
for _, s in CHER: kr(s)

# 12 la plante du mois. Chaque fait a sa source dans LIEUX.md.
PLA = [('pyé rézen bòdlanmè', 'le raisinier'), ('rézen', 'le raisin'), ('fèy', 'la feuille'), ('sab', 'le sable'), ('sèl', 'le sel'), ('van', 'le vent')]
PEX = [('le sable', 'sab'), ('le vent', 'van'), ('le sel', 'sèl'), ('la feuille', 'fèy')]
cite('pyé rézen bòdlanmè')
pages.append(rub('La plante du mois', 'Le raisinier du bord de mer', "Ses feuilles sont rondes comme des assiettes. Son raisin pousse à deux pas des vagues.", h=44, pos='50% 100%')
 + fenetre(12, 66, 186, 70, 'grande_anse', '<path d="M0 0H186V70H0Z" fill="#FFF6E0" opacity=".34"/>' + sable(-2, 56, 190, 16) + rezinier(46, 66, .92) + '<circle cx="146" cy="33" r="27" fill="#10202A" opacity=".22"/><circle cx="146" cy="32.2" r="27" fill="#F3E3BC"/>' + feuille_ronde(136, 33, 1.12, -14) + grappe(158, 20, 1.02), '50% 70%')
 + etq('rézen', 'le fruit, en gros plan', 126, 121, 40)
 + boite(12, 148, 112, 62, """<h2>L'arbre qui aime le sel</h2><p>Le sel et le vent, il les supporte mieux que beaucoup d'autres. Ses racines aident à retenir le sable des plages.</p><p>Il y a des pieds mâles et des pieds femelles. Seuls les seconds donnent des fruits, en grappes, violets quand ils sont mûrs, en plein été. On les mange crus, ou en gelée.</p><p style="margin:0"><b>Attention, un voisin est dangereux :</b> le mancenillier. Sa sève brûle la peau, même portée par la pluie. Souvent, un anneau rouge peint sur le tronc le signale.</p>""", 'clair', 'font-size:12.1pt;line-height:1.24')
 + boite(130, 148, 68, 62, '<h2>Les mots de la plage</h2><table class="voc">' + ''.join(f'<tr><td>{kr(a)}</td><td>{b}</td></tr>' for a, b in PLA) + '</table>', 'jaune vserre', 'font-size:11.6pt')
 + boite(12, 217, 186, 30, f"""<h2>La date du mois</h2><p style="margin:0"><b style="font:700 15pt/1.1 Lora;color:var(--acc)">1er avril.</b> Le seul jour où l'on trouve du poisson dans le dos des gens ! Découpez le vôtre dans du papier, collez-le en silence, et criez : {KR('Ou ni on pwason an do a-w !')} Tu as un poisson dans le dos !</p>""", 'clair', 'font-size:12.4pt;line-height:1.26')
 + boite(12, 254, 186, 27, '<h2><span class="cr">✎</span> Cachez la liste, et retrouvez les mots</h2><div class="duo2" style="row-gap:0">' + ''.join(f'<p class="lig" style="margin:0"><span style="width:30mm">{i}. {a}</span><i></i></p>' for i, (a, _) in enumerate(PEX, 1)) + '</div>', 'exo', 'padding-top:5mm;padding-bottom:1.6mm'))
for _, s in PEX: kr(s)

# 13 l'animal du mois. Pas d'yeux sur l'animal (règle du propriétaire).
GOU = [('tòti', 'la tortue'), ('najé', 'nager'), ('zé', "l'œuf"), ('ponn', 'pondre'), ('lannuit', 'la nuit'), ('zèb', "l'herbe"), ('dousman', 'doucement')]
GVF = [("La tortue verte adulte mange de l'herbe.", True), ("Elle pond ses œufs dans l'eau.", False), ('On peut acheter de la tortue au marché.', False), ('Elle revient vers la plage où elle est née.', True)]
pages.append(rub("L'animal du mois", "Tòti, la tortue", "Celle-ci n'est pas à vendre. Elle passe, elle respire, elle replonge.", h=44, pos='50% 60%')
 + fenetre(12, 66, 186, 70, 'mamelles', '<path d="M0 0H186V70H0Z" fill="#2E8FB3"/><path d="M0 0H186V34Q140 42 93 35T0 38Z" fill="#5DB4C6"/><path d="M0 0H186V13Q130 21 80 14T0 17Z" fill="#9AD6DA"/>' + ''.join(f'<path d="M{a} 0L{a-26} 70H{a-8}L{a+8} 0Z" fill="#fff" opacity=".1"/>' for a in (60, 104, 168)) + '<path d="M0 62Q40 56 93 62T186 59V70H0Z" fill="#E3CF9E"/>'
     + ''.join(fil(f'M{a} {65+(i%3)}q{(-1)**i*2} -5 {(-1)**i*.6} -{9+i%4}', ('#3F7A46', '#6BA548')[i % 2], 1.1) for i, a in enumerate(range(4, 186, 4))) + tortue(78, 34, 1.06) + tortue(154, 26, .5, 8), '50% 70%')
 + etq('tòti', 'la tortue verte', 18, 72, 32)
 + boite(12, 148, 108, 62, """<h2>Elle revient chez elle</h2><p>La tortue verte pèse souvent plus de cent kilos. Adulte, elle broute les herbes et les algues du fond.</p><p>Tous les deux à cinq ans, la femelle repart vers la plage où elle est née. La nuit, elle creuse le sable et y dépose une centaine d'œufs.</p><p style="margin:0">En Guadeloupe, trois tortues viennent pondre. La grande tortue luth commence en mars, la verte arrive en juillet. Toutes sont protégées depuis 1991, et leurs œufs aussi.</p>""", 'clair', 'font-size:12.4pt;line-height:1.26')
 + boite(126, 148, 72, 62, "<h2>Les mots de la tortue</h2><table class=\"voc\">" + ''.join(f'<tr><td>{kr(a)}</td><td>{b}</td></tr>' for a, b in GOU) + '</table>', 'jaune vserre', 'font-size:11.6pt')
 + boite(12, 216, 186, 21, f"""<h2>Si vous la croisez, la nuit, sur la plage</h2><p style="margin:0"><b class="kr" style="font-size:15pt">{kr('Pa touché-y ! Rété lwen, é pa limé limyè.')}</b><br>Ne la touchez pas ! Restez loin, et n'allumez pas de lumière.</p>""", 'jaune')
 + boite(12, 243, 186, 38, '<h2><span class="cr">✎</span> Vrai ou faux ?</h2><table class="vf" style="font-size:11.4pt"><tr><th></th><th>vrai</th><th>faux</th></tr>' + ''.join(f'<tr><td>{i}. {q}</td><td><i></i></td><td><i></i></td></tr>' for i, (q, _) in enumerate(GVF, 1)) + '</table>', 'exo vserre'))

# 14-15 lecture
TXT = ['Jòdila sé dimanch. Nina é Ludo bòdlanmè. Kannòt a Albè ka rivé.', '« Bonjou Albè ! Ou ni pwason jòdila ? » « Wi, nas-la té plen ! Gadé vivanno-lasa : i ka pézé dé kilo ! »', 'Nina ka gadé dlo-la. « Ludo ! On tòti ! I ka najé dousman. »', '« Pa fè dézòd ! » Tòti-la ka gadé-yo, é i ka pati.', 'Ludo ka achté vivanno-la. Nina ka achté on liv balawou.', 'A midi, yo ay a kaz a Man Titin. Koubouyon-la ka santi bon. « Annou manjé ! »']
GLO = [('dimanch', 'dimanche'), ('bòdlanmè', 'au bord de la mer'), ('kannòt', 'le canot'), ('rivé', 'arriver'), ('nas', 'la nasse, le casier'), ('plen', 'plein'), ('pézé', 'peser'), ('najé', 'nager'), ('dézòd', 'le bruit, le désordre'), ('pati', 'partir'), ('a midi', 'à midi'), ('koubouyon', 'le court-bouillon')]
VF = [("L'histoire se passe un dimanche.", True), ('Albè a pris du poisson dans sa nasse.', True), ('Le vivaneau pèse trois kilos.', False), ('Nina voit une tortue.', True), ('Ludo achète des balaous.', False), ('On mange chez Man Titin.', True)]
pages.append(rub('La lecture', "Au retour d'Albè", h=112, corps='<path d="M-2 88Q50 82 106 88T212 85V114H-2Z" fill="#E3CF9E"/>' + coiffe(NINA, 28, 106, .9, geste='parler') + coiffe(LUDO, 66, 106, .92) + coiffe(ALBE, 172, 106, .92, True, 'parler') + nas(127, 106, .62) + vivanno(127, 82, .4), pos='50% 60%').replace('@D@', 'grande_anse') + boite(12, 122, 116, 160, ''.join(f'<p style="margin-bottom:4mm;font-size:17pt">{kr(t)}</p>' for t in TXT), 'lect')
 + boite(136, 126, 62, 146, '<h2>Les mots nouveaux</h2><table class="voc">' + ''.join(f'<tr><td>{kr(a)}</td><td>{b}</td></tr>' for a, b in GLO) + '</table>', 'clair glos', 'font-size:12.4pt'))
pages.append(bandeau(94, corps='<path d="M-2 78H212V96H-2Z" fill="#8A5A34"/><path d="M-2 78H212V80.4H-2Z" fill="#C98F55"/>' + chodyere(46, 80, .82, '#D8693A', False, True) + vivanno(108, 71, .6) + decoupe('sitwon', 146, 73, 13, '#A9C23F', leger=True) + decoupe('sitwon', 160, 74, 11, '#8FB23A', leger=True) + decoupe('piman', 180, 71, 17, '#C41627', leger=True), pos='50% 60%')
 + boite(12, 104, 186, 74, '<h2><span class="cr">✎</span> Avez-vous tout compris ?</h2><table class="vf"><tr><th></th><th>vrai</th><th>faux</th></tr>' + ''.join(f'<tr><td>{i}. {q}</td><td><i></i></td><td><i></i></td></tr>' for i, (q, _) in enumerate(VF, 1)) + '</table>', 'exo')
 + boite(12, 188, 104, 93, '<h2><span class="cr">✎</span> À votre tour d\'acheter</h2><p>Vous êtes devant l\'étal. Terminez les phrases.</p>' + ''.join(f'<p class="lig">{KR(a)} <i></i></p>' for a in ['Bonjou ! Ou ni', 'Kijan', 'An vlé', 'Mèsi,']), 'exo')
 + boite(122, 188, 76, 93, f"<h2>Le court-bouillon</h2><p>{KR('Koubouyon')} : ici, ce n'est pas l'eau où l'on plonge le poisson, c'est tout le plat, avec sa sauce à la tomate.</p><p>Dedans : {KR('sitwon')}, {KR('lay')}, {KR('siv')}, {KR('tomat')}, {KR('piman')}. Le citron, l'ail, la cive, la tomate, le piment.</p><p style='margin:0'>Et chez vous ? {KR('Ki pwason ou enmé ?')}</p>", 'jaune', 'font-size:13pt;line-height:1.27'))

# 14 (encart) et 16 : le crabe sémafòt, et Manman dlo. Sources dans LIEUX.md. Une croyance s'imprime comme une croyance.
import memoire; memoire.brancher()
from memoire import houle, manman_dlo, krab_violoniste
pages[13] += memoire.saviez(12, 245, 118, 36, 40, '#CFE3D2', '<path d="M-2 25Q20 21 42 26V40H-2Z" fill="#A88A62"/><path d="M-2 14Q20 9 42 13V27Q20 21-2 25Z" fill="#7FA98C"/>' + krab_violoniste(20, 31, .9),
    f'<p>Ce crabe replie sa grosse pince sur son cœur, comme pour dire « c\'est ma faute ». D\'où son nom : {KR("krab sémafòt")}.</p><p style="margin:0">Seul le mâle a une pince pareille.</p>', '12pt')
DLO = [('cette femme-ci', 'fanm-lasa'), ('ce canot-ci', 'kannòt-lasa'), ('ces pêcheurs-ci', 'sé péchè-lasa')]
for _, r in DLO: kr(r)
pages.append(memoire.page('Manman dlo, la dame des eaux', "Celle-ci n'est pas sur l'étal. On la raconte le soir, à ceux qui vont sur l'eau.",
    ('les_saintes', '<path d="M-2-2H190V82H-2Z" fill="#F6D9A8"/><circle cx="96" cy="30" r="13" fill="#F2A24A"/><path d="M-2 22Q30 13 62 21T124 18T190 23V60H-2Z" fill="#F8E6BE" opacity=".8"/>' + houle(46, '#3D93A8') + houle(56, '#2E7F9B') + manman_dlo(52, 67, 1.02) + coiffe(ALBE, 142, 66, .62, True, 'montrer') + kannot(142, 73, 1.12) + houle(74, '#1F6680')),
    [('chivé', 'les cheveux', 15, 74, 28), ('péchè', 'le pêcheur', 164, 72, 30)],
    ('On raconte que…', "<p>Moitié femme, moitié poisson, <b>Manman dlo</b> garde les eaux. Ses cheveux sont très longs. À un pêcheur, elle demande un peigne, et l'homme sent bien qu'il ne peut pas refuser.</p><p>On dit aussi aux enfants qu'elle vit au fond des bassins. De quoi leur apprendre à se méfier de l'eau.</p><p style='margin:0'>Elle ressemble à <b>Mami Wata</b>, l'esprit des eaux en Afrique de l'Ouest. Son souvenir a passé l'océan.</p>"),
    [('dlo', "l'eau"), ('lanmè', 'la mer'), ('fanm', 'la femme'), ('pwason', 'le poisson'), ('chivé', 'les cheveux'), ('péchè', 'le pêcheur'), ('kannòt', 'le canot')],
    ('Et le lamantin ?', "<p>Ce grand animal tranquille broute sous l'eau. On dit qu'il a fait rêver les marins, et naître des sirènes.</p><p style='margin:0'>À force de chasse, il a disparu de Guadeloupe il y a plus de cent ans. En juillet 2025, on pense en avoir revu un, au Moule.</p>"),
    ('Montrez-la du doigt, page 6', ''.join(f'<p class="lig" style="margin:0;font-size:12pt;min-height:9.6mm;flex-wrap:nowrap"><span style="width:auto;white-space:nowrap">{i}. {a}</span><i></i></p>' for i, (a, _) in enumerate(DLO, 1)) + '<p style="margin:1.6mm 0 0;font-size:10.8pt">Pour plusieurs, ' + KR("sé") + ' se met devant.</p>'),
    ' '.join(f'{i}. {r}' for i, (_, r) in enumerate(DLO, 1)), corps='12.2pt'))

# 17 mots croisés
DEF = dict(VIVANNO='Un poisson rouge, mais pas en bocal', DORAD='On la pèse, page 7', KRAB='Il marche de côté', LANBI='Grosse coquille, rose dedans', CHATOU='Huit bras', TÒTI='Protégée depuis 1991', BALANS='Elle donne le poids', KANNÒT='Il rentre le matin', NAS='Le piège du pêcheur', SITWON='Vert, et acide', KARANT='Dix de plus que trente')
for w in DEF: kr(w.lower())
GX, PX_, LX, HX = croise(DEF); num = numeros(PX_); assert len(PX_) == len(DEF) == 11, len(PX_)
OUI = lambda l: num_l('vrai' if v else 'faux' for _, v in l)
sol_ = S('Page 3', num_l(w for _, w in DEV)) + S('Page 5', num_l(l for _, l in REP)) + S('Page 6', num_l(s for _, s in ORD)) + S('Page 7', num_l(NB[n] for _, n in CPT)) + S('Page 8', ' · '.join(c for *_, c in MER) + '. Puis : ' + ' · '.join(a for a, t in SAU if t)) + S('Page 11', num_l(s for _, s in CHER)) + S('Page 12', num_l(s for _, s in PEX)) + S('Page 13', OUI(GVF)) + S('Page 15', OUI(VF))
EC = min(9.6, 94 / LX, 92 / HX); L2 = min(54, 56*LX/HX)
pages.append(rub('Mots croisés', 'Onze mots du numéro', f'Avec les accents : {KR("é")} comme dans « été », {KR("è")} comme dans « mère ».')
 + boite(12, 62, 100, 106, svg(f'-.5 -.5 {LX*10+1} {HX*10+1}', grille_croisee(GX, num), f'width:{LX*EC:.1f}mm;height:{HX*EC:.1f}mm;margin:0 auto'), 'cx')
 + boite(118, 64, 80, 104, '<h3>Horizontalement</h3>' + definitions(DEF, PX_, num, 'h') + '<h3 style="margin-top:3mm">Verticalement</h3>' + definitions(DEF, PX_, num, 'v'), 'clair df dfp', 'font-size:12.4pt')
 + boite(12, 174, 186, 107, '<h2>Les solutions</h2><div class="solp"><div>' + sol_ + '</div><div><h3>Page 17, à l\'envers</h3>' + svg(f'-.5 -.5 {LX*10+1} {HX*10+1}', grille_croisee(GX, num, True), f'width:{L2:.1f}mm;height:{L2*HX/LX:.1f}mm;transform:rotate(180deg)') + '</div></div>', 'jaune'))

# 18 la carte du numéro
carte_du_numero('karant', 'chassecroise', 1)
pages.append(rub('La carte du numéro', 'Karant, quarante', h=106, pos='0% 100%').replace('@D@', 'pointe_chateaux_rare')
 + carte_lue('karant', 136, 42, 50, ('force', 'scene', 'nom', 'jeu', 'etoiles'))
 + legende(120, [('Le nombre : 6', 'Ses six lettres.'), ('La scène', 'Pointe des Châteaux.'), ('Le mot', KR('karant')), ('Le jeu', 'Mo an plas.'), ('Trois étoiles', 'Rare.')], '10.6pt')
 + boite(12, 141, 122, 68, """<h2>Là où l'île s'arrête</h2><p>À Saint-François, la Grande-Terre finit en pointe. Des rochers dressés, comme des châteaux en ruine, et la mer qui cogne des deux côtés.</p><p>Un sentier court monte à la grande croix. De là-haut, le regard fait le tour : La Désirade, Petite-Terre, Marie-Galante.</p><p style="margin:0">Sur la carte, le soir tombe. Cherchez la croix, puis comptez les vagues. Quarante ? Vous avez le temps.</p>""", 'clair', 'font-size:12.4pt')
 + boite(140, 141, 58, 68, '<h2>La croix</h2>' + reperes_lieu([('1951', 'On la dresse pour les cent ans du diocèse.'), ('10 mètres', 'La hauteur de celle qui l\'a remplacée.'), ('9 tonnes', 'Son poids.')], 'var(--acc)'), 'jaune')
 + boite(12, 217, 90, 40, f"""<h2>À retenir</h2><p style='margin:0'>{KR('Karant éwo, i two chè !')}<br>Quarante euros, c'est trop cher !</p><p style='margin:1.6mm 0 0'>{KR('An vlé tala.')}<br>Je veux celui-là.</p>""", 'jaune', 'font-size:11.8pt;line-height:1.25')
 + boite(108, 217, 90, 40, "<h2>Où la gagner</h2><p style='margin:0'>Dans l'application, ouvrez l'onglet <b>Jé</b>, puis <b>Mo an plas</b>, niveau Facile. Chaque mot trouvé devient une carte de votre carnet.</p>", 'clair', 'font-size:12pt')
 + boite(12, 265, 186, 16, f"<h2>Une pause jeu, à deux</h2><p style='margin:0;font-size:11.8pt;line-height:1.2'>Cachez des pièces dans la main. {KR('Konmen ?')} L'autre répond en kréyòl. S'il trouve, il garde les pièces.</p>", 'jaune'))

# 20 l'application : le nombre de touches est compté par clavier.js (docs/simulateur.html), à recompter si la phrase change
PHRASE = 'On kilo dorad, souplé !'
import agenda; agenda.brancher()
pages.append(agenda.page('a1-n05'))
pages.append(promo('a1-n05', 'depart_peche_haut_peu_commun', 'Un kilo ?<br>Écrivez-le.', 'Le clavier connaît les mots de la mer, et vous souffle la suite.',
    'Man Titin', svg('-16.5 -62 34 34', pp(TITIN, 0, 0, 1)), f'<p class="kr">{kr("Ka ou vlé jòdila ?")}</p>', kr('On kilo') + ' <u>dor</u>',
    f'<p>Man Titin tient l\'étal. Répondez-lui :</p><p>{KR(PHRASE)}</p><ol><li>Tapez les premières lettres.</li><li>Touchez le mot dès qu\'il apparaît.</li><li>Recommencez avec votre poisson.</li></ol>', 18, PHRASE,
    '<p><b>Le mois prochain :</b> le ka parle</p><p>famibelle.github.io/KreyolKeyb</p>', pos='30% 100%'))

SUITE = [('', ''), ('', ''), ('les_saintes', 'Nommer'), ('les_saintes', 'Lire'), ('', 'Répondre'), ('petite_terre', 'Comprendre'), ('fontaine_marche', 'Peser'), ('ilet_gosier', 'Compter'), ('', 'Chercher'), ('', 'Réviser'),
         ('depart_peche', 'Regarder'), ('grande_anse', 'Planter'), ('petite_terre', 'Observer'), ('petite_terre', 'Lire'), ('depart_peche', 'Écrire'), ('desirade', 'Jouer'), ('pointe_chateaux_rare', 'Découvrir'), ('', 'Sortir'), ('', '')]
SUITE.insert(15, ('les_saintes', 'Se souvenir'))
ecrire(ICI, pages, 'Klavyé Kréyòl A1, n° 5', SUITE, numeros=range(1, 21))
