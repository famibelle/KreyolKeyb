#!/usr/bin/env python3
"""Numéro 2 du magazine pour adultes débutants (A1) : écrit index.html (16 pages A4).

    python3 magazine/fabriquer.py a1-n02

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
from personnages import madras
pages = []
adultes.CSS += '''
.cri{text-align:center}.cri .kr{font-family:Lora;display:block}.cri small{font-size:12.4pt;color:#4A4234}
.menu{width:100%;border-collapse:collapse;font-size:15pt;line-height:1.2}.menu td{padding:2mm 0;border-top:.25mm solid var(--fil);vertical-align:top}.menu tr:first-child td{border:0}.menu small{display:block;font-size:11.6pt;color:#4A4234}.menu td:last-child{text-align:right;font:700 17pt/1.1 Lora;color:var(--acc);white-space:nowrap}
.diz{display:grid;grid-template-columns:repeat(5,1fr);gap:3mm;text-align:center}.diz div{background:var(--or);padding:2.4mm 0}.diz b{display:block;font:700 22pt/1 Lora;color:var(--acc)}.diz span{color:#A81222;font-weight:700;font-size:14pt}
.phr{display:flex;align-items:center;gap:7mm;margin:0 0 3mm}.phr p{margin:0;line-height:1.2}
.nappe{position:absolute;text-align:center;white-space:nowrap;font-size:9.6pt;line-height:1.2;background:#FFFDF5;padding:1.3mm 0 1.6mm;box-shadow:.4mm .7mm 0 rgba(16,32,42,.3)}.nappe b{display:block;font-size:12.8pt}
.serre .som{padding:.28mm 0}.serre .som>b{font-size:14pt}.serre .som strong{font-size:10.6pt}.serre .som div span{font-size:9.5pt}
.solp{font-size:9.6pt;line-height:1.16}
.vserre .voc td{padding:.85mm 0}.vserre .vf td,.vserre .vf th{padding:.6mm}
.ordre p{display:flex;gap:4mm;align-items:center;margin:0 0 2.4mm;font-size:14.4pt}.ordre i{width:9mm;height:9mm;border:.45mm solid #3E2910;flex:none}
'''
SUJETS.update({'Mettre la table': ('soup', '#FFF6E0', 28), 'Un seul mot pour dire non': ('piman', '#C41627', 26), 'La carte et l\'addition': ('billets', '#8FC08A', 25), 'Onze mots du numéro': ('crayon', '#E8A02E', 25)})
CO = dict(soup='#FFF6E0', kannari='#A4552F', fouyapen='#8FAE3C', piman='#C41627', sitwon='#A9C23F', verre='#7FB9D3', couteau='#6E7C88', kuiye='#B9C4CE', boutey='#7FB9D3', pain='#C9853A', tomate='#C41627', oignon='#B0642F', banane='#F2B632', ze='#E9C9A0', ananas='#E08A1E', poisson='#E0662E')
def p_(n, x, y, t): return piece(n, x, y, t, CO[n])
def nappe(x, y, l, h, k=1.6):
    """Le devant d'une table, couvert d'un tissu madras, et son plateau de bois clair."""
    d, c = madras(k)
    return d + f'<path d="M{x} {y+1.4}H{x+l}V{y+h}H{x}Z" fill="{c}"/><path d="M{x} {y+1.4}H{x+l}V{y+h}H{x}Z" fill="#10202A" opacity=".12"/>' + bois(f'M{x-1} {y-1.6}H{x+l+1}V{y+2.2}H{x-1}Z', '#C98F45')
def assiette(x, y, k=1.0):
    """Une assiette de poisson et de riz, vue d'un peu haut."""
    return f'<g transform="translate({x} {y}) scale({k})"><ellipse cx=".5" cy="1.2" rx="9.4" ry="2.9" fill="#10202A" opacity=".25"/><ellipse rx="9" ry="2.7" fill="#FFFDF5" stroke="#8A5E34" stroke-width=".25"/><ellipse rx="6.6" ry="1.7" fill="#E7E0CE"/><path d="M1 .5Q1.6-3.4 4.4-3.4T7.4.5Q4 1.7 1 .5Z" fill="#FFFEF8" stroke="#CFC6AE" stroke-width=".3"/></g>' + p_('poisson', x - 2.4*k, y - 1.6*k, 10*k)

# 1 couverture
def vapeur(x, y, k=1.0): return ''.join(f'<path d="M{x+dx*k} {y}q{-4*k} {-6*k} 0 {-11*k}t0 {-11*k}" fill="none" stroke="#fff" stroke-width="{1.9*k}" stroke-linecap="round" opacity=".75"/>' for dx in (-8, 0, 8))
d_, tissu = madras(2.6)
table = (f'<path d="M-4 243H214V252H-4Z" fill="#10202A" opacity=".35" filter="url(#uflou)"/>' + d_ + f'<path d="M-4 248H214V300H-4Z" fill="{tissu}"/><path d="M-4 248H214V300H-4Z" fill="url(#ugrain)" opacity=".3" style="mix-blend-mode:multiply"/>'
         + '<path d="M-4 243H214V251H-4Z" fill="#C98F45"/><path d="M-4 243H214" stroke="#E9BE80" stroke-width=".8"/>')
def pose_sur(n, x, t, bas, c=None, y=247): return sol(x, y, t*.36, 2) + decoupe(n, x, y - t*bas, t, c or CO[n])
pages.append(couverture(('#0E5C73', '#FFF6E0', '#FFF6E0'), 'Niveau A1', 'Le magazine pour débuter en kréyòl guadeloupéen', 'N° 2 · Mensuel · Gratuit', 'À table !', ['Commander au restaurant', 'Un seul mot pour dire non', 'An tan lontan : la vie des marchandes'], 'les_saintes_haut', 78,
    pp(NINA, 50, 218, 1.42) + pp(LUDO, 162, 218, 1.42, inv=True, geste='parler') + table + vapeur(106, 192, 1.1) + pose_sur('kannari', 106, 62, .44) + pose_sur('soup', 52, 36, .4, y=249) + pose_sur('soup', 160, 36, .4, y=249) + pose_sur('fouyapen', 21, 32, .47) + pose_sur('piman', 137, 17, .46, y=250) + pose_sur('sitwon', 76, 17, .32, y=251) + pose_sur('boutey', 190, 48, .55)))

# 2 édito et sommaire
SOM = [(3, 'Premiers mots', 'Mettre la table'), (4, 'Une scène, six répliques', 'Au restaurant'), (6, 'La règle du numéro', 'Un seul mot pour dire non'), (7, "J'ai faim, j'ai soif", 'Dire comment on va, sans verbe'), (8, "La carte et l'addition", 'Compter de vingt à soixante'),
       (9, 'La grande image', 'La cuisine'), (11, 'An tan lontan', 'La vie des marchandes'), (12, 'La plante du mois', 'Mannyòk, le manioc'), (13, "L'animal du mois", 'Krab, le crabe de terre'),
       (14, 'La lecture', 'Dimanche chez Man Titin'), (16, 'Mémoire du pays', "L'igname, venue de loin"), (17, 'Mots croisés et solutions', 'Onze mots du numéro'), (18, 'La carte du numéro', 'Kilibibi, et la Datcha'), (19, 'À ne pas rater', 'Le calendrier de janvier'), (20, 'Notre application', 'Le défi du mois')]
kr('An tan lontan'); kr('Kilibibi')
pages.append('<div class="colonne">' + decor('les_saintes', 'width:100%;height:100%;display:block', '30% 100%') + svg('0 0 70 297', pp(TITIN, 35, 277, 1.05), 'position:absolute;inset:0;width:70mm;height:297mm') + '</div>' + boite(76, 16, 122, 60, f'<div class="moien">{kr("An fen !")}</div><p class="gd">« J\'ai faim ! » Deux mots, et toute la famille vous entend. Ce mois-ci, nous passons à table : au restaurant, chez Man Titin, et au marché d\'autrefois. Vous apprendrez aussi à dire non, ce qui sert quand le piment arrive. Trois rubriques commencent : la plante, l\'animal, et la mémoire du pays.</p>')
 + boite(76, 72, 122, 154, ''.join(f'<div class="som"><b><span>{p}</span></b><div><strong>{t}</strong><span>{s}</span></div></div>' for p, t, s in SOM), 'serre')
 + boite(10, 18, 52, 98, "<h2>Vous saurez</h2><ul><li>demander ce qui manque à table</li><li>commander au restaurant</li><li>dire ce que vous n'aimez pas</li><li>dire que vous avez faim</li><li>payer l'addition</li></ul>", 'clair')
 + boite(10, 122, 52, 84, '<h2>Mode d\'emploi</h2><p><b class="kc">En rouge</b>, le kréyòl. Lisez-le toujours à voix haute.</p><p>Le crayon <span class="cr">✎</span> signale un exercice. Les solutions sont page 17.</p>', 'clair')
 + mentions(227, 56, SOURCES, 'Lora et Source Sans 3', 76, 122, 'oursclair'))

# 3 mettre la table
COUCHES = dict(kuiye=58, couteau=-46)      # le couvert est couché sur la table : de combien le tourner
def couche(n, x, y, t): return f'<g transform="translate({x} {y}) rotate({COUCHES[n]})">{p_(n, 0, 0, t)}</g>'
TAB = [('boutey', 'on boutèy dlo', "une bouteille d'eau", 34, .55), ('verre', 'on vè', 'un verre', 19, .5), ('soup', 'on soup', 'une soupe', 27, .4), ('kuiye', 'on kuiyè', 'une cuillère', 25, .44), ('couteau', 'on koutou', 'un couteau', 25, .5), ('pain', 'pen', 'du pain', 22, .3)]
DEM = [('un verre', 'on vè'), ('un couteau', 'on koutou'), ('une cuillère', 'on kuiyè'), ('du pain', 'pen')]
pages.append(rub('Premiers mots', 'Mettre la table', "Six choses à nommer avant de s'asseoir. Lisez les étiquettes à voix haute, de gauche à droite.")
 + fenetre(12, 64, 186, 92, 'les_saintes', nappe(0, 58, 186, 40, 1.9) + ''.join(couche(n, 16 + 30.8*i, 54.2, t) if n in COUCHES else p_(n, 16 + 30.8*i, 56.6 - t*b, t) for i, (n, _, _, t, b) in enumerate(TAB)), '50% 100%')
 + ''.join(f'<div class="nappe" style="left:{13.6+30.8*i:.1f}mm;top:134mm;width:28.8mm">{KR(k)}{f}</div>' for i, (_, k, f, _, _) in enumerate(TAB))
 + boite(12, 168, 90, 56, f'<h2>La phrase à retenir</h2><p class="ph">{kr("Ban-mwen pen, souplé.")}</p><p style="margin:2mm 0 0">« Donnez-moi du pain, s\'il vous plaît. » Changez le mot du milieu, et demandez tout ce qui manque.</p>'.replace('class="ph"', 'class="ph" style="font-size:20pt"'), 'jaune')
 + boite(108, 168, 90, 56, f"<h2>Pour toute la table</h2><p>{KR('Ban-mwen')}, donnez-moi. {KR('Ban-nou')}, donnez-nous.</p><p style='margin:0'>Et au moment de s'asseoir : {KR('Annou manjé !')}<br>Mangeons !</p>", 'clair')
 + boite(12, 234, 186, 47, '<h2><span class="cr">✎</span> Il manque quelque chose. Demandez-le.</h2><div class="duo2">' + ''.join(f'<p class="lig"><span style="width:30mm;white-space:nowrap">{i}. {a}</span>{KR("Ban-mwen")} <i></i></p>' for i, (a, _) in enumerate(DEM, 1)) + '</div>', 'exo'))
for _, s in DEM: kr(s)

# 4-5 la scène
PAN = [('g', NINA, 'Bonjou ! Ès ni on tab lib pou dé moun ?', 'Bonjour ! Avez-vous une table libre pour deux personnes ?'), ('d', TITIN, 'Wi, vini ! Ka zòt vlé bwè ?', 'Oui, venez ! Que voulez-vous boire ?'),
       ('g', LUDO, 'An swèf ! On boutèy dlo, souplé.', "J'ai soif ! Une bouteille d'eau, s'il vous plaît."), ('d', TITIN, 'Jòdila, nou ni pwason èvè diri.', "Aujourd'hui, nous avons du poisson avec du riz."),
       ('g', NINA, 'An fen ! An té ké vlé pwason.', "J'ai faim ! Je voudrais du poisson."), ('g', LUDO, 'Manjé-lasa bon bon bon !', 'Ce repas est vraiment délicieux !')]
SUR = {0: '', 1: '', 2: '', 3: p_('boutey', 45, 41.6, 19) + p_('verre', 33, 45.6, 11), 4: p_('boutey', 45, 41.6, 19) + p_('verre', 33, 45.6, 11), 5: p_('boutey', 53, 41.6, 19) + p_('verre', 64, 45.6, 11) + assiette(37, 50)}
CLIENT = [NINA, NINA, LUDO, LUDO, NINA, LUDO]
def case(i):
    cote, qui, k, f = PAN[i]
    o = pp(TITIN, 70, 58, .72, inv=True, geste='parler' if qui == TITIN else 'bas') + pp(CLIENT[i], 19, 60, .74, geste={0: 'salut', 5: 'parler'}.get(i, 'bas')) + nappe(4 if i else 34, 52, 82 if i else 52, 16, 1.0) + SUR[i]
    return pan(i + 1, cote, kr(k), f, 'les_saintes', o, (19, 60, .74) if cote == 'g' else (70, 58, .72), '70% 100%', 27 if cote == 'g' and qui == NINA else 26)
pages.append(rub('Une scène, six répliques', 'Au restaurant', "Lisez d'abord les bulles. La traduction est sous chaque image.", h=52, pos='50% 75%') + boite(12, 74, 186, 206, ''.join(case(i) for i in range(4)), 'pans'))
ORD = [('A', 'Mi ji-la !', 'Voici le jus !'), ('B', 'Bonjou ! Ès ni on tab lib ?', 'Bonjour ! Y a-t-il une table libre ?'), ('C', 'Mèsi, ovwa !', 'Merci, au revoir !'), ('D', 'Wi, vini ! Ka ou vlé bwè ?', 'Oui, venez ! Que voulez-vous boire ?'), ('E', 'On ji fré, souplé.', "Un jus frais, s'il vous plaît.")]
BON = 'BDEAC'
pages.append('<i data-titre="Au restaurant, suite" hidden=""></i>' + boite(12, 16, 186, 104, ''.join(case(i) for i in (4, 5)), 'pans')
 + boite(12, 128, 90, 66, f'<h2>Bon, trois fois</h2><p class="ph">{kr("Bon bon bon !")}</p><p style="margin:2mm 0 0">Une fois, c\'est bon. Trois fois, c\'est délicieux. En kréyòl, on répète un mot pour lui donner plus de force.</p>', 'jaune')
 + boite(108, 128, 90, 66, "<h2>Au restaurant</h2><table class=\"voc\">" + ''.join(f'<tr><td>{kr(a)}</td><td>{b}</td></tr>' for a, b in [('on tab', 'une table'), ('mèni-la', 'le menu'), ('on désè', 'un dessert'), ('on ji fré', 'un jus frais'), ('sèl', 'du sel')]) + '</table>', 'clair')
 + boite(12, 202, 186, 78, '<h2><span class="cr">✎</span> Remettez la conversation dans l\'ordre, de 1 à 5</h2><div class="ordre">' + ''.join(f'<p><i></i><b>{l}</b><span>{KR(k)} <small>{f}</small></span></p>' for l, k, f in ORD) + '</div>', 'exo'))

# 6 la règle : un seul mot pour dire non
def panneau(mots):
    """La phrase en étiquettes de papier : « pa » est un panneau rond, les autres mots sont des rectangles."""
    o, x = '', 0
    for t, l in mots:
        if t == 'pa': o += f'<circle cx="{x+9.8}" cy="10.9" r="9" fill="#10202A" opacity=".2"/><circle cx="{x+9}" cy="10" r="9" fill="#C41627"/><circle cx="{x+9}" cy="10" r="7.7" fill="none" stroke="#FFF8E6" stroke-width=".7"/><text x="{x+9}" y="13" text-anchor="middle" font-size="9" font-weight="700" fill="#FFF8E6" style="font-family:Lora">{t}</text>'; x += 21
        else: o += f'<rect x="{x+.8}" y="3.4" width="{l}" height="15" fill="#10202A" opacity=".2"/><rect x="{x}" y="2.5" width="{l}" height="15" fill="#FFFDF5" stroke="#0E5C73" stroke-width=".6"/><text x="{x+l/2}" y="13" text-anchor="middle" font-size="8.4" font-weight="700" fill="#0E5C73" style="font-family:Lora">{t}</text>'; x += l + 3
    kr(' '.join(t for t, _ in mots)); return svg(f'-1 0 {x} 20', o, f'width:{x}mm;height:20mm;flex:none')
LIGNES = [([('An', 15), ('pa', 0), ('enmé', 28), ('piman', 32)], "Je n'aime pas le piment.", f'{KR("pa")} se met juste devant le verbe.'), ([('An', 15), ('pa', 0), ('ka', 14), ('bwè', 22), ('wonm', 30)], 'Je ne bois pas de rhum.', f'Il y a un {KR("ka")} ? {KR("pa")} passe avant lui.'), ([('An', 15), ('pa', 0), ('fen', 20)], "Je n'ai pas faim.", 'Et sans verbe, rien ne change.')]
EXR = [('Awa, an <b>pa</b> enmé sa.', "Non, je n'aime pas ça."), ('Nou <b>pa</b> ni timoun.', "Nous n'avons pas d'enfants."), ('Vyann-la <b>pa</b> kuit asé.', "La viande n'est pas assez cuite."), ('Dlo-la <b>pa</b> bon pou bwè.', "L'eau n'est pas bonne à boire.")]
NON = [('An enmé kafé.', 'An pa enmé kafé.'), ('Ou fen ?', 'Ou pa fen ?'), ('Nou ka manjé krab.', 'Nou pa ka manjé krab.'), ('I vlé dlo.', 'I pa vlé dlo.'), ('Yo ka bwè kafé.', 'Yo pa ka bwè kafé.'), ('Soup-la cho.', 'Soup-la pa cho.')]
for _, s in NON: kr(s)
pages.append(rub('La règle du numéro', 'Un seul mot pour dire non', "En français, il faut deux mots : « ne » et « pas ». En kréyòl, un seul suffit.")
 + boite(12, 60, 186, 84, ''.join(f'<div class="phr">{panneau(a)}<p><b style="font-size:14.4pt">{b}</b><br>{c}</p></div>' for a, b, c in LIGNES), 'jaune')
 + boite(12, 152, 186, 48, ''.join(f'<div class="ex non"><p>{kr(p)}</p><span>{f}</span></div>' for p, f in EXR), 'exs')
 + boite(12, 208, 122, 73, '<h2><span class="cr">✎</span> Dites le contraire</h2>' + ''.join(f'<p class="lig" style="margin-bottom:1.6mm;min-height:8mm"><span style="width:47mm;white-space:nowrap">{KR(a)}</span><i></i></p>' for a, _ in NON), 'exo')
 + boite(140, 208, 58, 73, f"<h2>Refuser poliment</h2><p>On vous ressert ? Répondez : {KR('Awa, mèsi.')} Non, merci.</p><p style='margin:0'>Et si vous n'avez plus de place : {KR('An pa fen ankò.')} Je n'ai plus faim. {KR('Ankò')} change « pas » en « plus ».</p>", 'clair'))

# 7 j'ai faim, j'ai soif
ETAT = [(NINA, 'An fen !', 82, 25), (LUDO, 'An swèf !', 80, 70), (TITIN, 'An cho !', 92, 116), (ALBE, 'An las.', 88, 161)]
SIT = [('Nina n\'a rien mangé depuis ce matin.', 'Nina', 'fen'), ("Ludo a vidé sa bouteille, et il en voudrait une autre.", 'Ludo', 'swèf'), ('Albè a travaillé tout le jour. Il veut dormir.', 'Albè', 'las'), ('Il fait trente-trois degrés dans la cuisine de Man Titin.', 'Man Titin', 'cho'), ('Les amis sont tous là. Ils rient.', 'Yo', 'kontan')]
for _, a, b in SIT: kr(f'{a} {b}')
pages.append(rub('Comment ça va ?', "J'ai faim, j'ai soif", "En français, on « a » faim et on « est » fatigué. En kréyòl, ni l'un ni l'autre : dites qui, puis comment.", h=44, pos='50% 70%')
 + fenetre(12, 66, 186, 86, 'grande_anse', ''.join(pp(q, x, y, .92) for q, _, y, x in ETAT), '50% 100%')
 + ''.join(bulle(kr(k), f'left:{12+x-9}mm;top:69.5mm', ('bas-g', 13, '', .72)) for _, k, _, x in ETAT)
 + boite(12, 160, 76, 74, '<h2>Cinq mots pour cela</h2><table class="voc">' + ''.join(f'<tr><td>{kr(a)}</td><td>{b}</td></tr>' for a, b in [('fen', 'avoir faim'), ('swèf', 'avoir soif'), ('cho', 'avoir chaud'), ('las', 'être fatigué'), ('kontan', 'être content')]) + '</table>', 'clair')
 + boite(94, 160, 104, 74, f"<h2>La recette</h2><p>{KR('An fen.')} J'ai faim. {KR('Nou fen.')} Nous avons faim. Le mot ne change jamais.</p><p>Pour poser la question, montez la voix : {KR('Ou fen ?')} Vous avez faim ?</p><p style='margin:0'>Et dans le corpus, une vraie grosse faim : {KR('Nou fen dépi bonmaten nou pa manjé hak.')} Nous avons faim : depuis ce matin, nous n'avons rien mangé.</p>", 'jaune')
 + boite(12, 242, 186, 39, '<h2><span class="cr">✎</span> Comment vont-ils ? Un seul mot suffit.</h2>' + ''.join(f'<p class="lig" style="margin:0;min-height:6.1mm;font-size:12.4pt"><span style="width:112mm">{i}. {a}</span>{KR(b)} <i></i></p>' for i, (a, b, _) in enumerate(SIT, 1)), 'exo', 'padding-top:5mm;padding-bottom:1.6mm'))
cite('Nou fen dépi bonmaten nou pa manjé hak.')

# 8 la carte et l'addition
MENU = [('Soup', 'soupe', 6), ('Bokit mori', 'bokit à la morue', 7), ('Salad tomat', 'salade de tomates', 8), ('Pwason èvè diri', 'poisson avec du riz', 14), ('Gato koko', 'gâteau au coco', 5), ('Ji fré', 'jus frais', 4), ('Dlo', 'eau', 2)]
PX = {a: p for a, _, p in MENU}
DIZ = {10: 'dis', 20: 'ven', 30: 'trant', 40: 'karant', 50: 'senkant', 60: 'swasant'}
ADD = [([(1, 'Soup'), (1, 'Ji fré')], 'on soup é on ji fré'), ([(2, 'Pwason èvè diri'), (1, 'Dlo')], 'dé pwason èvè diri é on dlo'), ([(4, 'Bokit mori'), (3, 'Ji fré')], 'kat bokit mori é twa ji fré'), ([(3, 'Pwason èvè diri'), (1, 'Salad tomat')], 'twa pwason èvè diri é on salad tomat')]
TOT = [sum(n * PX[w] for n, w in l) for l, _ in ADD]; assert TOT == [10, 30, 40, 50], TOT
pages.append(rub('Les nombres', "La carte et l'addition", f"Au numéro 1, vous comptiez jusqu'à {KR('ven')}. Quatre mots de plus, et vous voilà à soixante.")
 + boite(12, 62, 186, 24, ''.join(f'<div><b>{n}</b><span>{kr(DIZ[n])}</span></div>' for n in (20, 30, 40, 50, 60)), 'diz')
 + boite(12, 96, 104, 112, '<h2>La carte de Man Titin</h2><table class="menu">' + ''.join(f'<tr><td>{KR(a)}<small>{b}</small></td><td>{p} €</td></tr>' for a, b, p in MENU) + '</table>', 'clair')
 + boite(122, 96, 76, 58, f"<h2>Demander l'addition</h2><p>{KR('Konmen an ka douwé ?')}<br>Combien est-ce que je dois ?</p><p style='margin:0'>{KR('Ès an pé péyé èvè on kat-labank ?')}<br>Est-ce que je peux payer par carte ?</p>", 'jaune')
 + boite(122, 162, 76, 46, f"<h2>Le truc</h2><p style='margin:0'>{KR('Trant, karant, senkant, swasant')} : cela rime comme en français. Dites-les vite, trois fois de suite.</p>", 'clair')
 + boite(12, 218, 186, 63, "<h2><span class=\"cr\">✎</span> Faites l'addition, et écrivez le total en lettres</h2>" + ''.join(f'<p class="lig" style="margin-bottom:2.4mm"><span style="width:104mm">{i}. {KR(k)}</span><i></i>{KR("éwo")}</p>' for i, (_, k) in enumerate(ADD, 1)), 'exo'))

# 9-10 la grande image, puis les réponses
CARTES = [('piman', 'piman', 'le piment', 'An pa enmé piman.'), ('sitwon', 'sitwon', 'le citron', 'Mi on bèl sitwon !'), ('tomate', 'tomat', 'la tomate', 'An té ké vlé on salad tomat.'),
          ('oignon', 'zongnon', "l'oignon", 'Ban-mwen dé zongnon, souplé.'), ('fouyapen', 'fouyapen', 'le fruit à pain', 'Nou ka manjé fouyapen.'), ('banane', 'bannann', 'la banane', 'I enmé bannann.'),
          ('ze', 'zé', "l'œuf", 'An ni sis zé.'), ('soup', 'soup', 'la soupe', 'Soup-la cho !'), ('verre', 'vè', 'le verre', 'On vè dlo, souplé.'),
          ('couteau', 'koutou', 'le couteau', 'Ola koutou-la ?'), ('kuiye', 'kuiyè', 'la cuillère', 'An pa ni kuiyè.'), ('kannari', 'kannari', 'la marmite', 'Soup-la adan kannari-la.')]
from jeux import *
D = {n: couche(n, 0, 0, 90) if n in ('kuiye', 'couteau') else piece(n, 0, 2, 90, CO[n]) for n, *_ in CARTES}
COUCHES9 = ['<path d="M0 0H186V5H0ZM0 0H7V182H0ZM179 0H186V182H179Z" fill="#8A5A34"/><path d="M0 104H186V182H0Z" fill="#E9D3A2"/>', etagere(48, 5), ('verre', 28, 45, 22), ('oignon', 58, 45, 19), ('ze', 88, 45, 16), ('sitwon', 118, 45, 14), ('piman', 152, 45, 23, dict(l=26)),
    pp(NINA, 48, 128, 1.02) + pp(LUDO, 136, 128, 1.02, inv=True), fond(118, '#C99A5E'), etagere(118), ('kannari', 92, 115, 32), ('fouyapen', 20, 115, 26), ('banane', 166, 115, 24, dict(l=24)), etagere(168), ('soup', 34, 165, 26), ('kuiye', 82, 165, 12, dict(l=36)), ('couteau', 126, 165, 13, dict(l=34)), ('tomate', 164, 165, 23)]
pages.append(grande_image('La grande image : la cuisine', CARTES, D, 4, 'les_saintes', COUCHES9, pos='30% 0%', haut=66))
pages.append(verifier(CARTES, D, 4, "L'un dit un numéro, de un à douze. L'autre dit le mot sans regarder la page 9, puis en fait une phrase."))

# 11 an tan lontan : la rubrique de chaque numéro qui explique la vie d'autrefois. Le fond vient du livre de Medhi, p. 78 et 94 à 113 (magazine/LIEUX.md) : les faits, redits et redessinés.
from antan import photo, marchande, raies, pois, tray, caisse_de_lait, sorbetiere, dame_jeanne
fruits = piece('ananas', -11, -16, 23, CO['ananas']) + piece('banane', 4, -13, 19, CO['banane']) + piece('mango', 15, -12, 12, '#E8872B') + piece('fouyapen', -20, -11, 11, CO['fouyapen']) + tray(27)
GENS = [(35, 'machann fwi', 'marchande de fruits', marchande('#754123', '#FFFDF5', pois('#FFFDF5'), madras(), fruits, chale='#C41627')),
        (81, 'machann lèt', 'marchande de lait', marchande('#8A5230', '#7FA7B8', raies('#7FA7B8'), madras(1, '#F6E7C4'), caisse_de_lait(), tablier='#FFFDF5', forme='ovale')),
        (127, 'machann sòwbé', 'marchande de sorbet', marchande('#6B3D22', '#E9B24A', raies('#E9B24A', 5.6, 1.2), madras(1.15), sorbetiere(), chale='#FFFDF5', age=True, large=False)),
        (173, 'dlo', "l'eau de la fontaine", marchande('#8E5532', '#B4502F', pois('#B4502F', '#FFE9C9'), madras(1, '#DDE9EC'), dame_jeanne(), forme='fine', large=False))]
QUIV = [("Vous avez très chaud.", 'machann sòwbé'), ("Il vous faut deux mangues.", 'machann fwi'), ("Votre café est trop noir.", 'machann lèt')]
pages.append(rub('An tan lontan', 'La vie des marchandes', "Vers 1910, il n'y a pas de supermarché. Les courses viennent à vous, à pied, sur la tête des femmes.")
 + fenetre(12, 60, 186, 74, 'marche_trois_rivieres', ''.join(f'<g transform="translate({x-12} 35.6) scale({.385 - i % 2 * .77} .385)">{d}</g>' for i, (x, _, _, d) in enumerate(GENS)), '50% 100%')
 + ''.join(f'<div class="nappe" style="left:{x-21}mm;top:131.5mm;width:42mm"><b>{KR(a)}</b>{b}</div>' for x, a, b, _ in GENS)
 + photo('marche-trois-rivieres-198', 12, 152, 74, 68.9, 'Trois-Rivières, le marché au bord de la mer.')
 + photo('marchande-de-lait-156', 91, 152, 44.2, 68.9, 'Une marchande de lait.')
 + boite(141, 156, 57, 74, """<h2>Au marché</h2><p>Les marchandes descendent de la campagne. Les bananes sont posées par terre, le reste dans des paniers ou sur un <b>tray</b>, un plateau de bois.</p><p style="margin:0">On discute le prix. Parfois, on échange, sans argent.</p>""", 'clair', 'font-size:12.4pt;line-height:1.25')
 + boite(12, 240, 90, 39, """<h2>L'eau, sur la tête aussi</h2><p style="margin:0">L'eau courante est rare. Des femmes et des enfants, pieds nus, la rapportent de la fontaine. La vie est dure : il faut vendre pour faire vivre la maison.</p>""", 'jaune', 'font-size:12.4pt;line-height:1.25')
 + boite(108, 240, 90, 39, '<h2><span class="cr">✎</span> Qui appelez-vous ?</h2>' + ''.join(f'<p class="lig" style="margin:0 0 .8mm;font-size:11.8pt;line-height:1.2"><span style="white-space:nowrap">{i}. {a}</span> <i></i></p>' for i, (a, _) in enumerate(QUIV, 1)), 'exo', 'padding-top:4.5mm')
 + '<div class="b" style="left:12mm;top:281mm;width:122mm;font-size:7.6pt;line-height:1.25;color:#4A4234">Photos : cartes postales « La Guadeloupe illustrée », n° 198 (détail) et 156, vers 1910. D\'après « Scènes des Antilles antan lontan », HC Éditions, 2009.</div>')

# 12 sa ki ka pousé : la plante du mois. Chaque fait a sa source dans LIEUX.md ; les mots viennent du corpus et des gloses.
from nature import pied_manioc, terre, feuille_manioc, papier, trou_crabe, sable, FEUILLE_CLAIRE
MAN_MOTS = [('mannyòk', 'le manioc'), ('rasin', 'la racine'), ('fèy', 'la feuille'), ('jaden', 'le jardin'), ('tè', 'la terre'), ('farin', 'la farine'), ('kasav', 'la galette de manioc')]
MAN_EX = [('la feuille', 'fèy'), ('la racine', 'rasin'), ('la terre', 'tè'), ('le jardin', 'jaden')]
for _, b in MAN_EX: kr(b)
pages.append(rub('La plante du mois', 'Mannyòk, le manioc', "Elle nourrit la Guadeloupe depuis ses premiers habitants. Crue, elle est dangereuse : c'est un savoir qui la rend bonne.", h=44, pos='50% 55%')
 + fenetre(12, 66, 186, 66, 'mamelles', terre(0, 37, 186, 29)
           + f'<g transform="translate(170 35) rotate(28)">{papier(feuille_manioc(8.5), FEUILLE_CLAIRE)}</g>'
           + f'<g transform="translate(16 36) rotate(-26)">{papier(feuille_manioc(7.5), FEUILLE_CLAIRE)}</g>'
           + pied_manioc(56, 40))
 + f'<div class="nappe" style="left:120mm;top:114mm;width:52mm">{KR("mannyòk")}le manioc, vu en coupe</div>'
 + boite(12, 142, 108, 62, """<h2>De la terre à la galette</h2><p>Le manioc arrive aux Antilles avec les premiers habitants, Arawaks et Kalinagos. Il est encore là.</p><p>Le manioc amer est toxique cru : c'est la seule grande plante nourricière qui tue si on la prépare mal. On le râpe, on en presse le jus, puis on le chauffe, et l'acide s'en va avec la chaleur.</p><p style="margin:0">Il en reste la farine, et la galette, qu'on fait encore à la main dans une kassaverie de Capesterre-Belle-Eau.</p>""", 'clair', 'font-size:12.4pt;line-height:1.26')
 + boite(126, 142, 72, 62, '<h2>Les mots du manioc</h2><table class="voc">' + ''.join(f'<tr><td>{kr(a)}</td><td>{b}</td></tr>' for a, b in MAN_MOTS) + '</table>', 'jaune vserre', 'font-size:11.6pt')
 + boite(12, 210, 186, 32, """<h2>La date du mois</h2><p style="margin:0"><b style="font:700 15pt/1.1 Lora;color:var(--acc)">4 décembre 2024.</b> À Asunción, au Paraguay, l'UNESCO inscrit les savoirs et les pratiques de la galette de manioc au patrimoine culturel immatériel de l'humanité. Cinq pays portaient le dossier ensemble : la République dominicaine, Cuba, Haïti, le Honduras et le Venezuela. La Guadeloupe n'y était pas.</p>""", 'clair', 'font-size:12.4pt;line-height:1.26')
 + boite(12, 248, 186, 33, '<h2><span class="cr">✎</span> Nommez chaque partie de la plante, en kréyòl</h2><div class="duo2">' + ''.join(f'<p class="lig"><span style="width:30mm">{i}. {a}</span><i></i></p>' for i, (a, _) in enumerate(MAN_EX, 1)) + '</div>', 'exo'))

# 13 sa ki ka viv la : l'animal du mois. Pas d'yeux sur l'animal (règle du propriétaire).
KRAB_MOTS = [('krab', 'le crabe'), ('tou', 'le trou'), ('zatrap', 'le piège'), ('fimèl', 'la femelle'), ('mal', 'le mâle'), ('matété', 'le riz aux crabes'), ('tomali', 'la partie crémeuse')]
KRAB_VF = [('Le crabe de terre vit dans la mer.', False), ('Son trou peut descendre à deux mètres.', True), ('La femelle pond au fond de son trou.', False), ('Le matété se mange le lundi de Pâques.', True)]
pages.append(rub("L'animal du mois", 'Krab, le crabe de terre', "Il vit à terre, dans un trou qu'il creuse lui-même. Seule la femelle descend à la mer, pour y lâcher ses œufs.", h=44, pos='50% 70%')
 + fenetre(12, 66, 186, 66, 'grand_cul_de_sac', sable(0, 34, 186, 32) + trou_crabe(148, 50, 1.15)
           + piece('krab', 58, 40, 52, '#3D7FB5') + piece('krab', 20, 55, 14, '#3D7FB5') + piece('krab', 176, 58, 12, '#3D7FB5'), '88% 100%')
 + f'<div class="nappe" style="left:42mm;top:127mm;width:48mm">{KR("krab")}le crabe de terre</div>'
 + f'<div class="nappe" style="left:140mm;top:127mm;width:38mm">{KR("tou")}son trou</div>'
 + boite(12, 142, 108, 62, """<h2>Un animal qui vit à terre</h2><p>Il creuse son trou dans la terre humide, au bord de la mangrove, au-dessus de la marée. Le trou descend parfois à deux mètres, et il y a de l'eau au fond.</p><p>Il sort surtout au lever et à la tombée du jour. La femelle, elle, gagne la mer : elle porte ses œufs sous le ventre une quinzaine de jours, puis les secoue dans l'eau salée. Elle en lâche des centaines de milliers, et presque aucun ne revient.</p><p style="margin:0">Avant de le cuisiner, on le garde quelques jours et on le nourrit.</p>""", 'clair', 'font-size:12pt;line-height:1.23')
 + boite(126, 142, 72, 62, '<h2>Les mots du crabe</h2><table class="voc">' + ''.join(f'<tr><td>{kr(a)}</td><td>{b}</td></tr>' for a, b in KRAB_MOTS) + '</table>', 'jaune vserre', 'font-size:11.6pt')
 + boite(12, 208, 90, 32, f"""<h2>Le lundi de Pâques</h2><p style="margin:0">Ce jour-là, le plat est le {KR('matété')}, du riz aux crabes de terre. À Morne-à-l'Eau, la fête du crabe, qui suit Pâques, rassemble des milliers de personnes.</p>""", 'jaune', 'font-size:11.8pt;line-height:1.24')
 + boite(108, 208, 90, 32, f"""<h2>Ce que dit le corpus</h2><p style="margin:0">{KR('É ou sav byen pou fè on bon matété fò ou ni tousa, plis diri la !')}<br>« Et tu sais bien que pour faire un bon matété, il faut tout cela, plus le riz ! »</p>""", 'clair', 'font-size:11.6pt;line-height:1.22')
 + boite(12, 244, 186, 37, '<h2><span class="cr">✎</span> Vrai ou faux ?</h2><table class="vf" style="font-size:11.6pt"><tr><th></th><th>vrai</th><th>faux</th></tr>' + ''.join(f'<tr><td>{i}. {q}</td><td><i></i></td><td><i></i></td></tr>' for i, (q, _) in enumerate(KRAB_VF, 1)) + '</table>', 'exo vserre'))
cite('É ou sav byen pou fè on bon matété fò ou ni tousa, plis diri la !')

# 14-15 lecture
TXT = ['Jòdila sé dimanch. Man Titin ka kuit manjé.', 'A midi, Albè ka rivé èvè on zannanna. « Bonjou Titin ! An fen ! »', 'Asi tab-la, ni soup, pwason, diri é fouyapen.', 'Titin ka mandé : « Ou vlé piman ? » Albè ka réponn : « Awa, mèsi ! An pa enmé piman. »', 'Yo ka manjé, yo ka palé, yo ka ri.', 'Apwé, Albè ka di : « Manjé-lasa bon bon bon ! An pa fen ankò ! »']
GLO = [('jòdila', "aujourd'hui"), ('kuit manjé', 'préparer le repas'), ('rivé', 'arriver'), ('èvè', 'avec'), ('asi tab-la', 'sur la table'), ('ni', 'il y a'), ('diri', 'le riz'), ('mandé', 'demander'), ('réponn', 'répondre'), ('palé', 'parler'), ('ri', 'rire'), ('apwé', 'ensuite')]
VF = [("L'histoire se passe un samedi.", False), ('Albè arrive à midi.', True), ('Il apporte un ananas.', True), ('Albè aime beaucoup le piment.', False), ('Il y a du poisson sur la table.', True), ('À la fin, Albè a encore faim.', False)]
pages.append(rub('La lecture', 'Dimanch a Man Titin', h=112, corps=pp(TITIN, 76, 104, .98) + pp(ALBE, 132, 104, .98, inv=True, geste='salut'), pos='50% 100%') + boite(12, 122, 116, 160, ''.join(f'<p style="margin-bottom:4.4mm;font-size:18pt">{kr(t)}</p>' for t in TXT), 'lect')
 + boite(136, 126, 62, 146, '<h2>Les mots nouveaux</h2><table class="voc">' + ''.join(f'<tr><td>{kr(a)}</td><td>{b}</td></tr>' for a, b in GLO) + '</table>', 'clair', 'font-size:12.8pt'))
kr('Dimanch a Man Titin')
pages.append(bandeau(94, corps=nappe(-4, 80, 218, 20, 2) + p_('kannari', 48, 80 - 40*.44, 40) + p_('fouyapen', 84, 80 - 24*.47, 24) + p_('soup', 116, 80 - 26*.4, 26) + p_('piman', 137, 80 - 12*.46, 12) + p_('boutey', 160, 80 - 34*.55, 34) + p_('sitwon', 180, 80 - 14*.32, 14), pos='50% 60%')
 + boite(12, 104, 186, 74, '<h2><span class="cr">✎</span> Avez-vous tout compris ?</h2><table class="vf"><tr><th></th><th>vrai</th><th>faux</th></tr>' + ''.join(f'<tr><td>{i}. {q}</td><td><i></i></td><td><i></i></td></tr>' for i, (q, _) in enumerate(VF, 1)) + '</table>', 'exo')
 + boite(12, 188, 104, 93, '<h2><span class="cr">✎</span> Et vous, à table ?</h2><p>Terminez ces phrases. Il n\'y a pas de mauvaise réponse.</p>' + ''.join(f'<p class="lig">{KR(a)} <i></i></p>' for a in ['An enmé manjé', 'An pa enmé', 'Bonmaten, an ka bwè', 'Dimanch, nou ka manjé', 'A midi, an ka manjé']), 'exo')
 + boite(124, 188, 74, 93, f"<h2>En janvier, la galette</h2><p>Le dimanche de l'Épiphanie, la vedette de la table, c'est la <b>galette des rois</b>. En Guadeloupe, on la trouve à la frangipane, mais aussi à la goyave, {KR('gouyav')}.</p><p style='margin:0'>C'est aussi le moment où la saison du carnaval commence. Nous en reparlons le mois prochain.</p>", 'jaune'))

# 14 (encart) et 16 : le sucrier, et l'igname. Sources dans LIEUX.md.
import memoire; memoire.brancher()
from memoire import ziyanm, pied_ziyanm, sikriye, sucrier_de_table
pages[13] += memoire.saviez(12, 234, 116, 46, 38, '#BFE0E6', bois('M-2 38H40V48H-2Z', '#C98F45') + sucrier_de_table(9.4, 39.6, .68) + sikriye(24.4, 38.4, .66, True),
    f'<p>Le <b>sucrier</b> boit le nectar des fleurs. Mais il aime aussi votre table : il vient parfois y prendre le sucre, sans demander.</p><p style="margin:0">{KR("Gadé sikriyé-la !")}<br>Regardez le sucrier !</p>', '12pt')
IGN = [('An enmé ziyanm.', "J'aime l'igname.", 'An pa enmé ziyanm.'), ('Nou ka manjé ziyanm.', "Nous mangeons de l'igname.", 'Nou pa ka manjé ziyanm.'), ('Ziyanm-la kuit.', "L'igname est cuite.", 'Ziyanm-la pa kuit.')]
for *_, r in IGN: kr(r)
pages.append(memoire.page("L'igname, venue de loin", "Elle a traversé l'océan dans des navires de malheur. Ici, elle a nourri ceux qui en sont sortis.",
    ('sofaia', '<path d="M-2 40Q46 34 93 39T188 37V80H-2Z" fill="#5BA349"/><path d="M-2 55Q50 50 96 54T188 52V80H-2Z" fill="#8A5A34"/>' + ''.join(pied_ziyanm(x, y, k) for x, y, k in ((20, 58, .84), (50, 60, .92), (80, 58, .84)))
        + pp(ALBE, 124, 75, .82, geste='montrer') + ziyanm(160, 66, .78, -6) + ziyanm(168, 72, .8, 4, True) + ziyanm(148, 74, .62, 3)),
    [('jaden', "le jardin", 28, 131, 46), ('ziyanm', "l'igname", 160, 110, 32)],
    ("D'Afrique au jardin", "<p>L'Afrique de l'Ouest cultive l'igname depuis des milliers d'années. Comme elle se garde longtemps, les navires de la traite en chargeaient pour la traversée.</p><p>À l'arrivée, les personnes réduites en esclavage ont retrouvé cette racine. Elles l'ont plantée dans leur jardin, celui qui les nourrissait.</p><p style='margin:0'>Elles savaient déjà la cultiver. Ce savoir-là, personne n'avait pu le leur prendre.</p>"),
    [('ziyanm', "l'igname"), ('patat', 'la patate douce'), ('malanga', 'le malanga'), ('pòyò', 'la banane verte'), ('jaden', 'le jardin'), ('planté', 'planter'), ('kuit', 'cuit, cuire')],
    ('Un mot qui se mange', f"<p>En Guinée, <i>nyami</i> voulait dire « quelque chose à manger ». Les Portugais en ont fait <i>inhame</i>, et le français, « igname ».</p><p style='margin:0'>Au marché : {KR('On moso ziyanm, souplé !')} Un morceau d'igname, s'il vous plaît !</p>"),
    ('Dites le contraire', ''.join(f'<p class="lig" style="margin:0;font-size:12pt;min-height:9.6mm;flex-wrap:nowrap"><span style="width:auto;white-space:nowrap">{i}. {KR(a)}</span><i></i></p>' for i, (a, _, _) in enumerate(IGN, 1)) + '<p style="margin:1.6mm 0 0;font-size:10.8pt">Le petit mot du non est page 6.</p>'),
    ' '.join(f'{i}. {r}' for i, (*_, r) in enumerate(IGN, 1)), cadrage='50% 0%'))

# 17 mots croisés
DEF = dict(PIMAN='Il brûle la langue', DIRI='Petits grains blancs, avec le poisson', SOUP='On la mange à la cuillère', KOUTOU='Il coupe', TOMAT='Rouge et ronde, en salade', SITWON='Petit, vert et acide', FOUYAPEN='Gros fruit vert que l\'on cuit', KANNARI='La marmite', DIMANCH='Le jour de la lecture', SWÈF='Envie de boire', KUIYÈ='Pour la soupe, il en faut une')
for w in DEF: kr(w.lower())
GX, PX_, LX, HX = croise(DEF); num = numeros(PX_); assert len(PX_) == len(DEF) == 11
sol_ = S('Page 3', num_l('Ban-mwen ' + b for _, b in DEM)) + S('Page 5', ' · '.join(f'<b>{i}</b> {l}' for i, l in enumerate(BON, 1))) + S('Page 6', num_l(s for _, s in NON)) + S('Page 7', num_l(f'{a} {b}' for _, a, b in SIT)) + S('Page 8', num_l(f'{DIZ[t]} éwo' for t in TOT)) + S('Page 11', num_l(b for _, b in QUIV)) + S('Page 12', num_l(b for _, b in MAN_EX)) + S('Page 13', num_l('vrai' if v else 'faux' for _, v in KRAB_VF)) + S('Page 15', num_l('vrai' if v else 'faux' for _, v in VF))
EC = min(9.6, 94 / LX, 92 / HX)
pages.append(rub('Mots croisés', 'Onze mots du numéro', f'Deux mots portent un accent grave : {KR("è")}, comme dans « mère ».')
 + boite(12, 62, 100, 106, svg(f'-.5 -.5 {LX*10+1} {HX*10+1}', grille_croisee(GX, num), f'width:{LX*EC:.1f}mm;height:{HX*EC:.1f}mm;margin:0 auto'), 'cx')
 + boite(118, 64, 80, 104, '<h3>Horizontalement</h3>' + definitions(DEF, PX_, num, 'h') + '<h3 style="margin-top:3mm">Verticalement</h3>' + definitions(DEF, PX_, num, 'v'), 'clair df dfp', 'font-size:12.4pt')
 + boite(12, 174, 186, 107, '<h2>Les solutions</h2><div class="solp"><div>' + sol_ + '</div><div><h3>Page 17, à l\'envers</h3>' + svg(f'-.5 -.5 {LX*10+1} {HX*10+1}', grille_croisee(GX, num, True), f'width:{min(54, 66*LX/HX):.1f}mm;height:{min(54, 66*LX/HX)*HX/LX:.1f}mm;transform:rotate(180deg)') + '</div></div>', 'jaune'))

# 18 la carte du numéro
carte_du_numero('kilibibi', 'crossword', 3)
pages.append(rub('La carte du numéro', 'Kilibibi, à la Datcha', h=106, pos='0% 60%')
 + carte_lue('kilibibi', 136, 42, 50, ('force', 'scene', 'nom', 'jeu', 'etoiles'))
 + legende(120, [('Le nombre : 8', 'Ses huit lettres.'), ('La scène', 'La plage, la nuit.'), ('Le mot', KR('kilibibi')), ('Le jeu', 'Mokwaré.'), ('Quatre étoiles', 'Très rare.')], '10.6pt')
 + boite(12, 141, 122, 68, """<h2>Une douceur d'autrefois</h2><p>Le kilibibi vient de Marie-Galante. On grille le maïs dans une cocotte, sur du sable propre, puis on tamise pour ôter le sable. On pile les grains en poudre, avec du sucre, de la cannelle et de la muscade. Aujourd'hui, il devient rare : comme sa carte.</p><p style="margin:0"><b>Le lieu de la carte</b> est la plage de la Datcha, au bourg du Gosier. En face, il y a l'îlet et son phare. Il est inhabité : on y va en bateau pour la journée, avec le pique-nique.</p>""", 'clair', 'font-size:12.4pt')
 + boite(140, 141, 58, 68, '<h2>Le phare de l\'îlet</h2>' + reperes_lieu([('1973', 'Il devient automatique.'), ('1989', 'Cyclone Hugo : plus de gardien.'), ('1991', 'Il reçoit des panneaux solaires.')], 'var(--acc)'), 'jaune')
 + boite(12, 217, 90, 40, f"""<h2>À retenir</h2><p style='margin:0'>{KR('Ban-mwen kilibibi, souplé.')}<br>Donnez-moi du kilibibi, s'il vous plaît.</p><p style='margin:1.6mm 0 0'>{KR('Sa bon toubonman !')}<br>C'est vraiment bon !</p>""", 'jaune', 'font-size:11.8pt;line-height:1.25')
 + boite(108, 217, 90, 40, "<h2>Où la gagner</h2><p style='margin:0'>Dans l'application, ouvrez l'onglet <b>Jé</b>, puis <b>Mokwaré</b>, niveau Difficile. Chaque mot trouvé devient une carte de votre carnet.</p>", 'clair', 'font-size:12pt')
 + boite(12, 265, 186, 16, f"<h2>Une pause jeu, à deux</h2><p style='margin:0;font-size:11.8pt;line-height:1.2'>L'un montre un objet de la page 9. L'autre dit vite {KR('An enmé…')} ou {KR('An pa enmé…')}, et le mot. Qui hésite a perdu.</p>", 'jaune'))

# 19 le calendrier, 20 l'application : le nombre de touches est compté par clavier.js (docs/simulateur.html), à recompter si la phrase change
PHRASE = 'An fen ! An té ké vlé pwason.'; assert PHRASE == PAN[4][2]
import agenda; agenda.brancher()
pages.append(agenda.page('a1-n02'))
pages.append(promo('a1-n02', 'les_saintes_haut', 'À table, le téléphone ?<br>Oui, en kréyòl.', 'Le clavier connaît les mots du repas, et vous souffle la suite.',
    'Man Titin', svg('-16.5 -62 34 34', pp(TITIN, 0, 0, 1)), f'<p class="kr">{kr("Ka ou vlé manjé ?")}</p>', kr('An fen ! An té ké vlé') + ' <u>pwas</u>',
    f'<p>Man Titin prépare le repas. Répondez-lui :</p><p>{KR(PHRASE)}</p><ol><li>Tapez les premières lettres.</li><li>Touchez le mot dès qu\'il apparaît.</li><li>Comptez vos touches.</li></ol>', 16, PHRASE,
    '<p><b>Le mois prochain :</b> le carnaval !</p><p>famibelle.github.io/KreyolKeyb</p>', pos='50% 100%'))

SUITE = [('', ''), ('', ''), ('ilet_gosier', 'Nommer'), ('les_saintes', 'Lire'), ('', 'Commander'), ('traversee', 'Comprendre'), ('petite_terre', 'Parler'), ('marie_galante', 'Compter'), ('', 'Chercher'), ('', 'Réviser'),
         ('marche_trois_rivieres', 'Vendre'), ('mamelles', 'Planter'), ('grand_cul_de_sac', 'Observer'), ('datcha', 'Lire'), ('grande_anse', 'Écrire'), ('mamelles', 'Se souvenir'), ('pointe_chateaux', 'Jouer'), ('datcha_nuit', 'Découvrir'), ('', 'Sortir'), ('', '')]
ecrire(ICI, pages, 'Klavyé Kréyòl A1, n° 2', SUITE, numeros=range(1, 21))
