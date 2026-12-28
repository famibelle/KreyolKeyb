#!/usr/bin/env python3
"""Numéro 6 du magazine pour adultes débutants (A1), le ka parle : écrit index.html (19 pages A4).

    python3 magazine/fabriquer.py a1-n06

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
from tanbou import *
from personnages import main
import tanbou
from kannaval import calebasse, cabri
from antan import photo
from nature import sable, herbe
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
SUJETS.update({'Autour du ka': ('bulle', '#C41627', 25), 'Ka, et tout se met à bouger': ('bulle', '#C41627', 25), 'Des pieds à la voix': ('bulle', '#1F6B5A', 25), 'Frappez avec nous': ('crayon', '#E8A02E', 25), 'Onze mots du numéro': ('crayon', '#E8A02E', 25)})
def coiffe(qui, x, y, k, inv=False, geste='bas'): return f'<g transform="translate({x} {y}) scale({-k if inv else k} {k})">{perso(qui, 0, 0, 1, geste=geste)}</g>'
def etq(m, f, x, y, w): return f'<div class="etq" style="left:{x:.1f}mm;top:{y:.1f}mm;width:{w}mm">{KR(m)}{f}</div>'
NUIT = '<path d="M0 0H186V200H0Z" fill="#17264F"/><path d="M0 40Q50 30 93 38T186 34V200H0Z" fill="#20366B"/>'
# 1 couverture : la ronde
pages.append(couverture(('#7E2230', '#FFD98A', '#FFF3DC'), 'Niveau A1', 'Le magazine pour débuter en kréyòl guadeloupéen', 'N° 6 · Mensuel · Gratuit', 'Le ka parle', ['Jouer, danser, chanter', 'Un petit mot, et le verbe se met à bouger', 'An tan lontan : la danse sur l\'herbe'], 'tambours_haut_peu_commun', 74,
    '<path d="M-4 262Q60 252 110 256T214 252V301H-4Z" fill="#B97B3A"/><path d="M-4 262Q60 252 110 256T214 252V256Q150 256 110 260T-4 266Z" fill="#D79A52"/>' + ''.join(f'<ellipse cx="{x}" cy="285" rx="{r}" ry="6" fill="#10202A" opacity=".4" filter="url(#uflou)"/>' for x, r in ((42, 36), (166, 36), (106, 40))) + joueur_boula('albe', 42, 284, 1.14) + joueur_make('ludo', 168, 284, 1.14, True) + danseuse(105, 288, 1.2)))

# 2 édito et sommaire
SOM = [(3, 'Premiers mots', 'Autour du ka'), (4, 'Une scène, six répliques', 'Tu entends le ka ?'), (6, 'La règle du numéro', 'Ka, et tout se met à bouger'), (7, 'Le corps en action', 'Des pieds à la voix'), (8, 'Le rythme', 'Frappez avec nous'),
       (9, 'La grande image', 'La nuit du ka'), (11, 'An tan lontan', "La danse sur l'herbe"), (12, 'La plante du mois', 'Flanbwayan, le flamboyant'), (13, "L'animal du mois", 'Gounouy, la grenouille'),
       (14, 'La lecture', 'Samedi soir'), (16, 'Mémoire du pays', 'Vélo, le maître du ka'), (17, 'Mots croisés et solutions', 'Onze mots du numéro'), (18, 'La carte du numéro', 'Dansé, au son des ka'), (19, 'À ne pas rater', 'Le calendrier de mai'), (20, 'Notre application', 'Le défi du mois')]
for w in ('An tan lontan', 'Flanbwayan', 'Gounouy', 'Dansé'): kr(w)
pages.append('<div class="colonne">' + decor('tambours', 'width:100%;height:100%;display:block', '78% 100%') + svg('0 0 70 297', danseuse(35, 284, 1.02), 'position:absolute;inset:0;width:70mm;height:297mm') + '</div>' + boite(76, 16, 122, 60, f'<div class="moien">{kr("Ou ka tann ?")}</div><p class="gd">« Tu entends ? » Le soir tombe, un ka appelle, et l\'on y va. Le 27 mai, la Guadeloupe se souvient de la fin de l\'esclavage, en 1848. Ce mois-ci, nous apprenons les verbes de la ronde : jouer, chanter, danser. Et écouter.</p>')
 + boite(76, 72, 122, 154, ''.join(f'<div class="som"><b><span>{p}</span></b><div><strong>{t}</strong><span>{s}</span></div></div>' for p, t, s in SOM), 'serre')
 + boite(10, 18, 52, 98, "<h2>Vous saurez</h2><ul><li>nommer ceux qui font la ronde</li><li>dire ce que vous êtes en train de faire</li><li>employer dix verbes d'action</li><li>compter les coups jusqu'à huit</li><li>lire une soirée de musique</li></ul>", 'clair')
 + boite(10, 122, 52, 84, '<h2>Mode d\'emploi</h2><p><b class="kc">En rouge</b>, le kréyòl. Lisez-le toujours à voix haute.</p><p>Le crayon <span class="cr">✎</span> signale un exercice. Les solutions sont page 17.</p>', 'clair')
 + mentions(227, 56, SOURCES, 'Lora et Source Sans 3', 76, 122, 'oursclair'))

# 3 premiers mots : la ronde
QUI_ = [('boula', 'le ka couché', 27, lambda x: joueur_boula('albe', x, 83, .66)), ('makè', 'le ka debout', 72, lambda x: joueur_make('ludo', x, 83, .66)), ('chantè', 'qui chante', 115, lambda x: coiffe(TITIN, x, 43.5, .66, geste='parler')), ('dansè', 'qui danse', 158, lambda x: danseuse(x, 83, .66))]
DEV = [('Il garde le rythme, toujours pareil.', 'boula'), ('Il répond aux pas de la danse.', 'makè'), ('Elle tourne, et sa jupe la suit.', 'dansè'), ('Sa voix part la première.', 'chantè')]
pages.append(rub('Premiers mots', 'Autour du ka', "Lisez les étiquettes à voix haute, puis cachez-les, et recommencez.")
 + fenetre(12, 62, 186, 106, 'tambours', '<path d="M0 0H186V106H0Z" fill="#FFF3D6" opacity=".18"/><path d="M0 76Q50 72 93 75T186 73V106H0Z" fill="#C98F4A"/>' + ''.join(f'<ellipse cx="{x}" cy="83" rx="22" ry="2.4" fill="#10202A" opacity=".28"/>' for *_, x, _ in QUI_) + ''.join(d(x) for *_, x, d in QUI_), '50% 30%')
 + ''.join(etq(a, b, 12 + x - 17, 62 + 88.5, 34) for a, b, x, _ in QUI_)
 + boite(12, 180, 90, 46, f'<h2>La phrase à retenir</h2><p class="ph" style="font-size:21pt">{kr("Albè ka jwé.")}</p><p style="margin:2mm 0 0">« Albè joue. » Il joue en ce moment, là, devant vous. Le petit mot du milieu fait tout : rendez-vous page 6.</p>', 'jaune')
 + boite(108, 180, 90, 46, f'<h2>Cinq mots en plus</h2><table class="voc">' + ''.join(f'<tr><td>{kr(a)}</td><td>{b}</td></tr>' for a, b in [('tanbou', 'le ka, en général'), ('gwoka', 'la musique et la danse du ka'), ('répondè', 'ceux qui reprennent le refrain'), ('lapo', 'la peau, que l\'on frappe'), ('chanson', 'la chanson')]) + '</table>', 'clair vserre', 'font-size:12.6pt')
 + boite(12, 238, 186, 43, '<h2><span class="cr">✎</span> Qui est-ce ?</h2><div class="duo2" style="row-gap:0">' + ''.join(f'<p class="lig" style="font-size:12.4pt"><span style="width:auto;white-space:nowrap">{i}. {a}</span><i></i></p>' for i, (a, _) in enumerate(DEV, 1)) + '</div>', 'exo'))
for _, w in DEV: kr(w)

# 4-5 la scène : Nina et Ludo suivent le son
PAN = [('g', NINA, 'Ludo ! Ou ka tann ka-la ?', 'Ludo ! Tu entends le ka ?'), ('d', LUDO, 'Wi ! Annou ay vwè !', 'Oui ! Allons voir !'),
       ('g', NINA, 'Ka Albè ka fè la ?', "Que fait Albè, là ?"), ('d', TITIN, 'I ka jwé boula. Kouté !', 'Il joue du boula. Écoute !'),
       ('g', TITIN, 'Vini dansé, Nina !', 'Viens danser, Nina !'), ('d', NINA, 'Gadé, Titin ! An ka dansé !', 'Regarde, Titin ! Je danse !')]
SOL = '<path d="M-2 47Q30 45 50 46.4T96 45.6V80H-2Z" fill="#C98F4A"/>'
def case(i):
    cote, qui, k, f = PAN[i]; y = 57
    if i < 2: s = coiffe(NINA, 19, y, .72, geste='montrer' if i == 0 else 'bas') + coiffe(LUDO, 74, y, .72, True, 'parler' if i else 'bas')
    elif i < 4: s = SOL + joueur_boula('albe', 46, 67, .44) + coiffe(NINA, 17, y, .72, geste='parler' if i == 2 else 'bas') + coiffe(TITIN, 76, y, .7, True, 'bas' if i == 2 else 'montrer')
    elif i == 4: s = SOL + joueur_boula('albe', 47, 67, .44) + coiffe(TITIN, 18, y, .7, geste='salut') + coiffe(NINA, 76, y, .72, True)
    else: s = SOL + joueur_boula('albe', 47, 67, .44) + coiffe(TITIN, 18, y, .7) + danseuse(73, 67.5, .56, True)
    p = (19 if i < 2 else 17 if i < 4 else 18, y, .72) if cote == 'g' else (74 if i < 2 else 76, y, .7) if i < 5 else (73, 45, .56)
    return pan(i + 1, cote, kr(k), f, 'riviere_peres' if i < 2 else 'tambours', s, p, '30% 70%' if i < 2 else '62% 30%', {0: 21, 1: 21, 2: 21, 3: 21, 4: 20, 5: 19}[i])
pages.append(rub('Une scène, six répliques', 'Tu entends le ka ?', "Lisez d'abord les bulles. La traduction est sous chaque image.", h=52, pos='50% 75%') + boite(12, 74, 186, 206, ''.join(case(i) for i in range(4)), 'pans'))
REP = [('Ou ka tann ka-la ?', 'C'), ('Ka Albè ka fè ?', 'A'), ('Kimoun ka dansé ?', 'D'), ('Ou vlé dansé ?', 'B')]
CHO = [('A', 'I ka jwé boula.'), ('B', 'Awa, mèsi. An ka gadé.'), ('C', 'Wi, i pa lwen !'), ('D', 'Nina ka dansé.')]
pages.append('<i data-titre="Tu entends le ka ? La suite" hidden=""></i>' + boite(12, 16, 186, 104, ''.join(case(i) for i in (4, 5)), 'pans')
 + boite(12, 128, 90, 68, f"<h2>Regarder, ou écouter ?</h2><p class='ph'>{kr('An ka gadé.')}</p><p style='margin:1mm 0 3mm'>« Je regarde. » On vous invite dans la ronde, et vous n'osez pas encore ? Cette phrase suffit, avec un sourire.</p><p style='margin:0'>Entendre, c'est {KR('tann')}. Écouter, c'est {KR('kouté')}.</p>", 'jaune')
 + boite(108, 128, 90, 68, "<h2>Les verbes de la ronde</h2><table class=\"voc\">" + ''.join(f'<tr><td>{kr(a)}</td><td>{b}</td></tr>' for a, b in [('jwé', 'jouer'), ('chanté', 'chanter'), ('réponn', 'répondre'), ('dansé', 'danser'), ('kouté', 'écouter'), ('gadé', 'regarder')]) + '</table>', 'clair vserre')
 + boite(12, 205, 186, 76, '<h2><span class="cr">✎</span> À chaque question sa réponse : écrivez la lettre</h2><div class="duo2 rep4"><div>' + ''.join(f'<p><i></i>{KR(q)}</p>' for q, _ in REP) + '</div><div>' + ''.join(f'<p style="min-height:9mm"><b>{l}</b>{KR(t)}</p>' for l, t in CHO) + '</div></div>', 'exo'))

# 6 la règle : ka devant le verbe
TROIS = [('Je danse', 'An ka dansé', 'Une personne.', danseuse(0, 15, .32)), ('Tu danses', 'Ou ka dansé', 'Le verbe ne bouge pas.', danseuse(-10, 15, .32) + coiffe(TITIN, 13, -4, .3, True)), ('Ils dansent', 'Yo ka dansé', 'Toujours le même.', danseuse(-13, 15, .3) + danseuse(12, 15, .3, True, '#3F7FA6', '#F2B21E'))]
ORD = [('Il joue.', 'I ka jwé.'), ('Nina chante.', 'Nina ka chanté.'), ('Vous dansez.', 'Zòt ka dansé.'), ('Ils écoutent.', 'Yo ka kouté.'), ('Je ne danse pas.', 'An pa ka dansé.')]
pages.append(rub('La règle du numéro', 'Ka, et tout se met à bouger', f"Je danse, tu danses, ils dansent : le français change la fin. Le kréyòl pose {KR('ka')} devant, une fois pour toutes.")
 + ''.join(boite(12 + 63.5*i, 64, 59, 78, f'<h2>{t}</h2><div style="height:43mm">{svg("-24 -25 48 42", d, "width:100%;height:43mm;display:block")}</div><p class="kr" style="font:700 18pt/1.15 Lora;margin:1mm 0 2mm">{kr(a)}</p><p style="margin:0">{s}</p>', ('clair', 'jaune', 'clair')[i]) for i, (t, a, s, d) in enumerate(TROIS))
 + boite(12, 152, 90, 58, f"<h2>Pour s'en souvenir</h2><p class='ph' style='margin:0'>{kr('An ka jwé ka !')}</p><p style='margin:0 0 2.4mm'>Je joue du ka !</p><p style='margin:0'>Deux fois le même mot. Devant le verbe, il le met en marche. Derrière, c'est l'instrument.</p>", 'jaune')
 + boite(108, 152, 90, 58, f"<h2>Ceux qui s'en passent</h2><p>Quelques verbes tiennent tout seuls. Ils ne disent pas un geste, mais un état :</p><p style='margin:0'>{KR('An ni')}, j'ai. {KR('An vlé')}, je veux. {KR('An enmé')}, j'aime.</p><p style='margin:2mm 0 0'>Et pour dire non, {KR('pa')} passe devant {KR('ka')} : {KR('An pa ka jwé.')}</p>", 'clair')
 + boite(12, 220, 122, 61, '<h2><span class="cr">✎</span> Mettez-les en marche, en kréyòl</h2>' + ''.join(f'<p class="lig" style="margin-bottom:1mm;min-height:7.6mm"><span style="width:44mm;white-space:nowrap">{i}. {a}</span><i></i></p>' for i, (a, _) in enumerate(ORD, 1)), 'exo')
 + boite(140, 220, 58, 61, f"<h2>Lu dans le corpus</h2><p style='margin:0'><b class='kr'>{cite('És ou ka tann mwen ?')}</b><br>Est-ce que tu m'entends ?</p><p style='margin:2mm 0 0'><b class='kr'>{cite('Tèt an-mwen ka touné.')}</b><br>J'ai la tête qui tourne.</p><p style='margin:2mm 0 0;font-size:10.4pt'>Corpus Potomitan.</p>", 'jaune', 'font-size:12.6pt;line-height:1.24'))
for _, s in ORD: kr(s)

# 7 le corps en action
P1, P2 = '#8E5532', '#6B3D22'
PIED = pose('M-6-20H4.6C4.4-12 5-7 8.6-4.4C13-2 18-1.6 19.6 1.6C20.4 4.6 17 6 12 6H-5C-8.4 6-9 2-8-2C-7-8-6.4-14-6-20Z', P1) + ''.join(fil(f'M{15.4-a} {.4+.2*a}q1.4 1 1.2 3.2', '#5F361F', .5) for a in (0, 2.8, 5.4))
BOUCHE = plat('M-17 0Q-8-9-2.6-8.6Q0-7.6 2.6-8.6Q8-9 17 0Q9 13 0 13T-17 0Z', '#A23B3A') + plat('M-12.4 0Q-6-4.4 0-4.4T12.4 0Q7 8 0 8T-12.4 0Z', '#3A0F12') + plat('M-10.6-1.4Q-5-4.4 0-4.4T10.6-1.4Q5 .4 0 .4T-10.6-1.4Z', '#FFFDF5') + plat('M-6 6.6Q0 1.6 6 6.6Q3 8 0 8T-6 6.6Z', '#D9606A')
OREILLE = pose('M-7 9C-9 3-10.6-1-10-6C-9-14 0-18 6-14C12-10 11-3 7 1C4 4 4 8 1.4 11.4C-1 14-5.6 13-7 9Z', P1) + fil('M-6-5C-5-11 1-13.4 5-10C8-7 6-3 3.4-.4C1 2 1.6 5-.6 7.6M-3-3Q0-7 3-5', '#5F361F', 1)
MAIN = f'<g transform="translate(0 9) scale(1.9)">{main(0, 0, 0, P1, "ouverte")}</g>'
AVEC = [('lanmen', 'la main', MAIN, [('bat lanmen', 'frapper dans ses mains'), ('jwé', 'jouer')]), ('pyé', 'le pied', PIED, [('maché', 'marcher'), ('soté', 'sauter')]), ('vwa', 'la voix', BOUCHE, [('chanté', 'chanter'), ('réponn', 'répondre')]), ('zorèy', "l'oreille", OREILLE, [('tann', 'entendre'), ('kouté', 'écouter')])]
FAIT = [(lambda: joueur_boula('albe', 0, 40, .6), 'Albè ka jwé.'), (lambda: danseuse(0, 40, .6), 'Nina ka dansé.'), (lambda: coiffe(TITIN, 0, 4, .6, geste='parler'), 'Titin ka chanté.'), (lambda: coiffe(LUDO, 0, 4, .6), 'Ludo ka kouté.')]
pages.append(rub('Le corps en action', 'Des pieds à la voix', "Dans la ronde, chacun a son outil, et il l'a toujours sur lui. Dites le verbe en faisant le geste.")
 + ''.join(boite(12 + 47.6*i, 62, 43.2, 82, f'<div style="height:30mm">{svg("-22 -20 44 36", d, "width:100%;height:30mm;display:block")}</div><p style="margin:1mm 0 2mm"><b class="kr" style="font:700 19pt/1.1 Lora;display:block">{kr(m)}</b>{f}</p>' + ''.join(f'<p style="margin:0 0 1mm;line-height:1.16"><b class="kr">{kr(a)}</b><br>{b}</p>' for a, b in v), ('clair', 'jaune')[i % 2], 'text-align:center;font-size:12.6pt') for i, (m, f, d, v) in enumerate(AVEC))
 + boite(12, 152, 186, 28, f"<h2>Et le corps entier</h2><p style='margin:0'>{KR('dansé')}, danser · {KR('touné')}, tourner · {KR('lévé')}, se lever · {KR('bésé')}, se baisser · {KR('vansé')}, avancer. Le corps se dit {KR('kò')}.</p>", 'jaune')
 + boite(12, 190, 186, 91, '<h2><span class="cr">✎</span> Que font-ils ? Une phrase pour chacun, avec son prénom</h2>' + '<div style="display:grid;grid-template-columns:repeat(4,1fr);gap:4mm;margin-top:1mm">' + ''.join(f'<div style="text-align:center">{svg("-26 -36 52 78", d(), "width:100%;height:56mm;display:block;background:var(--or)")}<p style="margin:0;border-bottom:.35mm solid #4A4234;height:11mm;text-align:left"><b>{i}.</b></p></div>' for i, (d, _) in enumerate(FAIT, 1)) + '</div>', 'exo'))
for _, s in FAIT: kr(s)

# 8 le rythme : des exercices inventés pour compter, pas des rythmes du gwoka (la page le dit)
CH = [(1, 'yonn'), (2, 'dé'), (3, 'twa'), (4, 'kat'), (5, 'senk'), (6, 'sis'), (7, 'sèt'), (8, 'uit')]
LIG = [('x...x...', 'dousman', 'doucement'), ('x.x.x.x.', 'vit', 'vite'), ('xx.xx.x.', 'fò', 'fort')]
NBR = {2: 'dé', 4: 'kat', 5: 'senk'}
def portee(m, y): return ''.join(f'<rect x="{x*17+1}" y="{y}" width="15" height="13" fill="{"#C41627" if c == "x" else "#FFFDF5"}" stroke="{"#7E1420" if c == "x" else "#B9A988"}" stroke-width=".4"/>' + (f'<g transform="translate({x*17+8.5} {y+10.4}) scale(.56)">{main(0, 0, 0, "#F4D9B8", "ouverte")}</g>' if c == 'x' else '') for x, c in enumerate(m))
pages.append(rub('Le rythme', 'Frappez avec nous', "Un ka ? Pas besoin. Une table, un genou, deux mains suffisent. Comptez jusqu'à huit, puis recommencez.")
 + boite(12, 62, 186, 98, '<h2>Une case rouge : on frappe. Une case claire : on attend.</h2>' + svg('0 0 174 73', ''.join(f'<text x="{(n-1)*17+8.5+38}" y="5" text-anchor="middle" font-size="5.4" font-weight="700" fill="#A81222">{kr(m)}</text>' for n, m in CH)
     + ''.join(f'<g transform="translate(38 0)">{portee(m, 9 + 22*i)}</g><text x="0" y="{16.4+22*i}" font-size="6.6" font-weight="700" fill="#A81222" style="font-family:Lora">{kr(a)}</text><text x="0" y="{21.6+22*i}" font-size="4.6" fill="#2B1C0A">{b}</text>' for i, (m, a, b) in enumerate(LIG)), 'width:174mm;height:73mm;display:block'), 'clair')
 + boite(12, 168, 90, 54, f"<h2>Comment jouer ?</h2><p style='margin:0 0 1.6mm'>{KR('Jwé dousman, souplé.')}<br>Joue doucement, s'il te plaît.</p><p style='margin:0 0 1.6mm'>{KR('Jwé pli vit !')}<br>Joue plus vite !</p><p style='margin:0'>{KR('Pa jwé two fò !')}<br>Ne joue pas trop fort !</p>", 'jaune', 'font-size:13.4pt')
 + boite(108, 168, 90, 54, "<h2>Et les vrais rythmes ?</h2><p>Ces trois lignes sont un exercice. Le gwoka, lui, a sept grands rythmes, et chacun dit autre chose : le travail, la fête, la peine.</p><p style='margin:0'>Ils ne s'apprennent pas dans un magazine. Trouvez une école de ka près de chez vous, et asseyez-vous.</p>", 'clair', 'font-size:12.6pt;line-height:1.27')
 + boite(12, 231, 186, 50, '<h2><span class="cr">✎</span> Combien de coups dans chaque ligne ? Répondez en lettres</h2>' + ''.join(f'<p class="lig" style="margin-bottom:1.6mm"><span style="width:50mm">{i}. La ligne {KR(a)}</span><i></i></p>' for i, (_, a, _) in enumerate(LIG, 1)), 'exo'))
for m, *_ in LIG: assert len(m) == 8; kr(NBR[m.count('x')])

# 9-10 la grande image, puis les réponses
D_ = dict(boula=joueur_boula('albe', 0, 60, 1), make=joueur_make('ludo', 0, 60, 1), danse=danseuse(0, 60, 1), chante=coiffe(TITIN, 0, 0, 1, geste='parler'), gounouy=gounouy(0, 0, 2), toch=tòch(0, 40, 1.9), lalin='<path d="M14-37A40 40 0 1 0 38 14A33 33 0 0 1 14-37Z" fill="#F0CE6A"/>',
          pyebwa=pied_flanbwayan(0, 50, 1.3), fle=flanbwayan(0, 0, 2.4), kabrit=cabri(0, 40, 1.7), kalbas=calebasse(0, 0, 32), kaz=decoupe('kaz', 0, 0, 100, '#B4582C', leger=True))
CARTES = [('boula', 'boula', 'le ka couché', 'Albè ka jwé boula.'), ('make', 'makè', 'le ka debout', 'Ludo ka gadé dansè-la.'), ('danse', 'dansè', 'la danseuse', 'Nina ka touné.'), ('chante', 'chantè', 'la chanteuse', 'Titin ka chanté fò.'),
          ('gounouy', 'gounouy', 'la grenouille', 'Gounouy-la ka chanté osi.'), ('toch', 'tòch', 'la torche', 'Tòch-la limé.'), ('lalin', 'lalin', 'la lune', 'Lalin-la ka lévé.'), ('pyebwa', 'pyébwa', "l'arbre", 'Pyébwa-la wouj.'),
          ('fle', 'flè', 'la fleur', 'Gadé flè-lasa !'), ('kabrit', 'kabrit', 'le cabri', 'Kabrit-la ka soté.'), ('kalbas', 'kalbas', 'la calebasse', 'Kalbas-la won.'), ('kaz', 'kaz', 'la case', 'Nou douvan kaz-la.')]
from jeux import *
D = D_; _r = random.Random(3)
COUCHES9 = [NUIT + ''.join(f'<circle cx="{_r.uniform(2, 184):.1f}" cy="{_r.uniform(2, 56):.1f}" r="{_r.uniform(.25, .7):.2f}" fill="#FFF3C8"/>' for _ in range(70)) + '<path d="M0 74Q30 60 62 70T130 66T186 72V120H0Z" fill="#16352F"/><path d="M0 92Q50 86 100 91T186 88V182H0Z" fill="#7B4F2C"/><path d="M0 92Q50 86 100 91T186 88V94Q140 91 100 96T0 97Z" fill="#A9713A"/>',
    ('lalin', 148, 28, 21, dict(ombre=False)), ('pyebwa', 45, 96, 58, dict(l=84)), ('kaz', 150, 92, 38, dict(l=50, dy=4)), ('toch', 97, 98, 34), ('chante', 113, 141, 62, dict(ombre=False, dx=-3, dy=20)),
    ('kabrit', 172, 112, 19), ('boula', 30, 152, 68), ('make', 76, 158, 68), ('danse', 150, 160, 70), ('gounouy', 24, 174, 13), ('fle', 108, 175, 17, dict(ombre=False)), ('kalbas', 62, 174, 11)]
pages.append(grande_image('La grande image : la nuit du ka', CARTES, D, 6, 'tambours', COUCHES9, haut=60))
pages.append(verifier(CARTES, D, 6, f"""L'un mime un geste de la ronde. L'autre dit ce qu'il voit : {KR('Ou ka dansé !')} Tu danses ! Puis on change."""))

# 11 an tan lontan. Le fond vient du livre de Medhi, p. 138 (magazine/LIEUX.md) : les faits, redits avec nos mots.
CHER = [("Deux instruments", 'dé ka'), ("Sur presque chaque tête", 'on chapo'), ('Elle descend aux chevilles', 'on wòb'), ("Le toit, à droite", 'on kaz')]
pages.append(rub('An tan lontan', "La danse sur l'herbe", 'Il y a plus de cent ans, un photographe arrive. On joue, on danse, on se retourne.')
 + photo('bamboula', 12, 62, 122, 76.9, "Deux ka, des couples qui dansent, et du monde tout autour.")
 + photo('bamboula-ka', 140, 62, 58, 57.4, 'Le détail : assis sur leurs ka.')
 + boite(12, 152, 90, 80, """<h2>Regardez bien</h2><p>Les ka sont couchés dans l'herbe, et les joueurs sont assis dessus, à califourchon. C'est encore ainsi que l'on joue le boula aujourd'hui.</p><p>À gauche, les couples sont dans la lumière. Autour, tout le monde regarde : la ronde est déjà là.</p><p style="margin:0">La carte dit « Martinique et Guadeloupe ». Elle ne dit pas laquelle des deux îles on voit.</p>""", 'jaune', 'font-size:12.4pt;line-height:1.27')
 + boite(108, 149, 90, 83, """<h2>La vie en ce temps-là</h2><p>Sous l'esclavage, se réunir était un risque. En 1685, le Code noir interdit aux esclaves de maîtres différents de se rassembler. On a joué, chanté et dansé malgré tout.</p><p>La carte est légendée « Bamboula ». C'est le mot, souvent méprisant, que l'on collait alors à ces danses. Il a disparu. Nous disons <b>gwoka</b>, et depuis 2014 il est inscrit au patrimoine de l'humanité, à l'Unesco.</p><p style="margin:0">Quand la photo est prise, l'esclavage est fini depuis des années. Ces gens-là dansent libres.</p>""", 'clair', 'font-size:12.4pt;line-height:1.27')
 + boite(12, 240, 186, 36, '<h2><span class="cr">✎</span> Trouvez-les sur la photo, et nommez-les en kréyòl</h2><div class="duo2" style="row-gap:0">' + ''.join(f'<p class="lig" style="margin:0;min-height:8.4mm;font-size:12.6pt"><span style="width:54mm">{i}. {a}</span><i></i></p>' for i, (a, _) in enumerate(CHER, 1)) + '</div>', 'exo', 'padding-top:5mm;padding-bottom:1.6mm')
 + '<div class="b" style="left:12mm;top:279mm;width:134mm;font-size:7.6pt;line-height:1.25;color:#4A4234">Photo : carte postale ancienne, « Martinique et Guadeloupe, Bamboula », et un détail. D\'après « Scènes des Antilles antan lontan », HC Éditions, 2009, page 138.</div>')
for _, s in CHER: kr(s)

# 12 la plante du mois. Chaque fait a sa source dans LIEUX.md.
PLA = [('flanbwayan', 'le flamboyant'), ('flè', 'la fleur'), ('fèy', 'la feuille'), ('grenn', 'la graine'), ('lonbraj', "l'ombre"), ('wouj', 'rouge')]
PEX = [("l'ombre", 'lonbraj'), ('la graine', 'grenn'), ('la fleur', 'flè'), ('rouge', 'wouj')]
pages.append(rub('La plante du mois', 'Flanbwayan, le flamboyant', "En mai, il prend feu sans brûler. L'île change de couleur, et l'on sait que l'été arrive.", h=44, pos='50% 40%')
 + fenetre(12, 66, 186, 70, 'grande_vigie', '<path d="M0 0H186V70H0Z" fill="#CFE8EE" opacity=".55"/>' + herbe(-2, 56, 190, 16) + pied_flanbwayan(62, 64, 1.06) + '<circle cx="152" cy="34" r="29" fill="#10202A" opacity=".22"/><circle cx="152" cy="33.2" r="29" fill="#F3E3BC"/>' + flanbwayan(146, 32, 1.0) + gousse(172, 17, 33, 6), '50% 70%')
 + etq('flè', 'et la gousse, en gros plan', 128, 121, 48)
 + boite(12, 148, 112, 62, """<h2>Un voyageur bien installé</h2><p>Il a l'air d'ici depuis toujours, mais il est né à Madagascar. On l'a planté sous tous les tropiques, pour sa fleur et pour son ombre.</p><p>Regardez une fleur de près : quatre pétales rouges, et un cinquième, plus pâle, rayé de rouge.</p><p style="margin:0">Après les fleurs viennent les gousses, longues, plates et dures, jusqu'à soixante centimètres. Leurs graines servent à remplir les chachas, ces petites calebasses que l'on secoue à côté des ka.</p>""", 'clair', 'font-size:12.3pt;line-height:1.25')
 + boite(130, 148, 68, 62, "<h2>Les mots de l'arbre</h2><table class=\"voc\">" + ''.join(f'<tr><td>{kr(a)}</td><td>{b}</td></tr>' for a, b in PLA) + '</table>', 'jaune vserre', 'font-size:12pt')
 + boite(12, 216, 186, 32, f"""<h2>La date du mois</h2><p style="margin:0"><b style="font:700 15pt/1.1 Lora;color:var(--acc)">27 mai 1848.</b> L'esclavage est aboli en Guadeloupe. Le gouverneur le proclame sans attendre le décret, parti de Paris un mois plus tôt : en Martinique, les esclaves viennent de se soulever, et d'arracher leur liberté. {KR('Nou ka sonjé.')} Nous nous souvenons.</p>""", 'clair', 'font-size:12.2pt;line-height:1.25')
 + boite(12, 255, 186, 26, '<h2><span class="cr">✎</span> Cachez la liste, et retrouvez les mots</h2><div class="duo2" style="row-gap:0">' + ''.join(f'<p class="lig" style="margin:0"><span style="width:30mm">{i}. {a}</span><i></i></p>' for i, (a, _) in enumerate(PEX, 1)) + '</div>', 'exo', 'padding-top:5mm;padding-bottom:1.2mm'))
for _, s in PEX: kr(s)

# 13 l'animal du mois. Pas d'yeux sur l'animal (règle du propriétaire).
GOU = [('gounouy', 'la grenouille'), ('lannuit', 'la nuit'), ('fèy', 'la feuille'), ('zé', "l'œuf"), ('dlo', "l'eau"), ('chanté', 'chanter'), ('piti', 'petit')]
GVF = [("C'est le mâle qui chante.", True), ("Ses petits passent par l'état de têtard.", False), ('Elle tient dans la main.', True), ("On peut la ramasser et l'emporter.", False)]
pages.append(rub("L'animal du mois", 'Gounouy, la grenouille', "Elle est minuscule, on ne la voit jamais, et l'on n'entend qu'elle.", h=44, pos='50% 60%')
 + fenetre(12, 66, 186, 70, 'grande_anse_nuit', NUIT + ''.join(f'<circle cx="{a}" cy="{b}" r=".5" fill="#FFF3C8"/>' for a, b in ((14, 9), (40, 20), (66, 7), (92, 15), (171, 10), (182, 26))) + '<circle cx="146" cy="17" r="9" fill="#F6E3A8"/>'
     + '<path d="M-4 74C20 40 62 36 118 50C142 56 160 58 192 50V74Z" fill="#2F6B3A"/><path d="M-4 74C30 52 70 46 118 52C142 57 160 60 192 54" fill="none" stroke="#7FB069" stroke-width="1.4"/>' + ''.join(fil(f'M{a} {b}Q{a+6} {b+8} {a+16} {b+14}', '#4F8F4C', .8) for a, b in ((40, 47), (64, 46), (92, 49), (118, 54), (146, 58))) + gounouy(84, 34.6, 1.12) + gounouy(160, 51.6, .32, True)
     + ''.join(f'<path d="M{46-6*i} {22-1.5*i}Q{41-6*i} 29 {46-6*i} {36+1.5*i}" fill="none" stroke="#FFE08A" stroke-width=".9" opacity="{.9-.22*i:.2f}"/>' for i in range(3)), '50% 70%')
 + etq('gounouy', 'elle chante', 18, 72, 32)
 + boite(12, 148, 108, 62, """<h2>Le chant de vos nuits</h2><p>Ce sifflement qui commence à la tombée du jour, c'est elle. Les savants l'appellent l'hylode de la Martinique. Elle vit aussi en Guadeloupe et à la Dominique.</p><p>Elle ne dépasse pas cinq centimètres. Le mâle gonfle sa gorge, et chante pour appeler une femelle.</p><p style="margin:0">Elle n'a pas besoin de mare : ses œufs sont posés sur le sol humide, et il en sort de toutes petites grenouilles, sans passer par le têtard. Elle est protégée.</p>""", 'clair', 'font-size:12.4pt;line-height:1.26')
 + boite(126, 148, 72, 62, "<h2>Les mots de la nuit</h2><table class=\"voc\">" + ''.join(f'<tr><td>{kr(a)}</td><td>{b}</td></tr>' for a, b in GOU) + '</table>', 'jaune vserre', 'font-size:11.6pt')
 + boite(12, 216, 186, 21, f"""<h2>Ce soir, à la fenêtre</h2><p style="margin:0"><b class="kr" style="font-size:15pt">{kr('Pa fè dézòd. Kouté : gounouy-la ka chanté.')}</b><br>Pas de bruit. Écoute : la grenouille chante.</p>""", 'jaune')
 + boite(12, 243, 186, 38, '<h2><span class="cr">✎</span> Vrai ou faux ?</h2><table class="vf" style="font-size:11.4pt"><tr><th></th><th>vrai</th><th>faux</th></tr>' + ''.join(f'<tr><td>{i}. {q}</td><td><i></i></td><td><i></i></td></tr>' for i, (q, _) in enumerate(GVF, 1)) + '</table>', 'exo vserre'))

# 14-15 lecture
TXT = ['Sé sanmdi oswè. Lalin-la ka lévé. Nina é Ludo ka maché.', '« Ou ka tann ? » Ludo ka rété. « Wi, sé on ka ! I pa lwen. »', 'Douvan kaz a Man Titin, tout moun doubout. Albè ka jwé boula. Man Titin ka chanté, é moun ka réponn.', 'Nina ka kouté. Pyé a-y ka bat. Lanmen a-y ka bat osi.', '« Vini dansé, Nina ! » Nina ka vansé, i ka touné. Makè-la ka gadé pyé a-y, é i ka réponn.', 'Lè ka-la fini, tout moun ka bat lanmen. An razyé-la, on ti gounouy ka chanté toujou.']
GLO = [('oswè', 'le soir'), ('lalin', 'la lune'), ('rété', "s'arrêter"), ('lwen', 'loin'), ('douvan', 'devant'), ('doubout', 'debout'), ('bat', 'battre, frapper'), ('osi', 'aussi'), ('vansé', 'avancer'), ('fini', 'finir'), ('razyé', 'les broussailles'), ('toujou', 'toujours, encore')]
VF = [("L'histoire se passe un samedi soir.", True), ('Le ka est loin.', False), ('Albè joue du boula.', True), ('Man Titin danse.', False), ("Le makè regarde les pieds de Nina.", True), ('À la fin, il n\'y a plus un bruit.', False)]
pages.append(rub('La lecture', 'Samedi soir', h=112, corps='<path d="M-2 88Q50 82 106 88T212 85V114H-2Z" fill="#6E4727"/>' + tòch(60, 108, 1.1) + tòch(150, 108, 1.1) + joueur_boula('albe', 100, 111, .6) + joueur_make('ludo', 134, 111, .6) + danseuse(32, 111, .66) + coiffe(TITIN, 182, 71, .66, True, 'parler'), pos='50% 60%').replace('@D@', 'tambours_tres_rare') + boite(12, 122, 116, 160, ''.join(f'<p style="margin-bottom:3.4mm;font-size:16.4pt">{kr(t)}</p>' for t in TXT), 'lect')
 + boite(136, 126, 62, 146, '<h2>Les mots nouveaux</h2><table class="voc">' + ''.join(f'<tr><td>{kr(a)}</td><td>{b}</td></tr>' for a, b in GLO) + '</table>', 'clair glos', 'font-size:12.4pt'))
pages.append(bandeau(94, corps='<path d="M-2 78Q50 74 106 77T212 74V96H-2Z" fill="#C98F4A"/>' + ka(48, 88, 1.2) + ka(84, 90, 1.0, '#1F6B5A') + chacha(114, 70, .9, 14) + chacha(138, 71, .9, -14) + calebasse(172, 74, 11), pos='50% 60%').replace('@D@', 'tambours')
 + boite(12, 104, 186, 74, '<h2><span class="cr">✎</span> Avez-vous tout compris ?</h2><table class="vf"><tr><th></th><th>vrai</th><th>faux</th></tr>' + ''.join(f'<tr><td>{i}. {q}</td><td><i></i></td><td><i></i></td></tr>' for i, (q, _) in enumerate(VF, 1)) + '</table>', 'exo')
 + boite(12, 188, 104, 93, '<h2><span class="cr">✎</span> Et vous, que faites-vous ?</h2><p>Regardez autour de vous, en ce moment. Terminez les phrases.</p>' + ''.join(f'<p class="lig">{KR(a)} <i></i></p>' for a in ['An ka', 'An pa ka', 'Fanmi an mwen ka', 'Oswè, an ka']), 'exo')
 + boite(122, 188, 76, 93, f"<h2>La ronde, mode d'emploi</h2><p>On danse chacun son tour, au milieu, face aux ka.</p><p>Le {KR('boula')} tient le rythme. Le {KR('makè')} suit les pas : c'est la danse qui mène, pas l'inverse.</p><p>Autour, on frappe des mains, et l'on reprend le refrain.</p><p style='margin:0'>Une nuit de gwoka s'appelle un « léwòz ». Tout le monde peut venir. {KR('Vini !')}</p>", 'jaune', 'font-size:13pt;line-height:1.27'))

# 16 mémoire du pays. Chaque fait a sa source dans LIEUX.md.
import memoire; memoire.brancher()
VELO = [('Vélo joue.', '<b>Vélo</b> ' + KR('ka jwé.')), ('La foule écoute.', KR('Foul-la ka kouté.')), ('Nina chante.', KR('Nina ka chanté.')), ('Nous nous souvenons.', KR('Nou ka sonjé.'))]
from lari import foul
pages.append(memoire.page('Vélo, le maître du ka', "À Pointe-à-Pitre, un homme de bronze joue du ka, jour et nuit. Voici son histoire.",
    ('rue_schoelcher', '<path d="M-2-2H190V82H-2Z" fill="#FFF3D6" opacity=".2"/><path d="M-2 62Q90 58 190 62V82H-2Z" fill="#D8B98A"/>' + foul(10, 62, 71, .47, 4) + foul(128, 178, 71, .47, 4, 2) + memoire.statue_ka(94, 77, .7)),
    [('foul-la', 'la foule', 13, 69, 26)],
    ('Un homme, un ka', "<p>Marcel Lollia naît en 1931. Son père s'appelle Vénance Lollia : de ces deux noms, on fait <b>Vélo</b>.</p><p>Il apprend le ka très jeune, en écoutant et en regardant les anciens. Il ne sait ni lire ni écrire. Mais ceux qui jouent viennent à lui, et il forme les plus jeunes.</p><p style='margin:0'>Il meurt pauvre, le 5 juin 1984. Plus de cinq mille personnes l'accompagnent.</p>"),
    [('ka', 'le ka'), ('tanbouyé', 'qui joue du ka'), ('mèt', 'le maître'), ('lari', 'la rue'), ('lanmen', 'la main'), ('foul', 'la foule'), ('sonjé', 'se souvenir')],
    ('Allez le voir', "<p>Sa statue est rue Saint-John-Perse, face au marché. Elle a été inaugurée le 5 juin 2004, vingt ans après sa mort.</p><p style='margin:0'>Longtemps, le ka a été moqué. L'homme qui en jouait a maintenant sa statue en pleine ville.</p>"),
    ('Mettez en marche, page 6', ''.join(f'<p class="lig" style="margin:0;font-size:12pt;min-height:9.2mm;flex-wrap:nowrap"><span style="width:auto;white-space:nowrap">{i}. {a}</span><i></i></p>' for i, (a, _) in enumerate(VELO, 1)) + '<p style="margin:1.4mm 0 0;font-size:10.8pt">Un seul petit mot, devant le verbe.</p>'),
    ' '.join(f'{i}. {r}' for i, (_, r) in enumerate(VELO, 1)), corps='12.4pt', cadrage='20% 100%'))
pages[13] += memoire.saviez(12, 249, 118, 33, 38, '#1E3350', '<circle cx="31" cy="7" r="4" fill="#F6E3A8"/>' + memoire.gratte_koui(17, 25, .44),
    "<p style='margin:0'>Une sauterelle s'appelle <b>gratte-coui</b>. Elle frotte ses ailes, comme on gratte une calebasse. Et elle secoue son ventre contre la branche.</p>", '11.8pt')
# 17 mots croisés
DEF = dict(TANBOU='Il est couvert de peau', BOULA='On le joue assis dessus', MAKÈ='Il suit les pas', DANSÉ='Tourner, avancer, page 6', CHANTÉ='La grenouille aussi le fait', KOUTÉ='Ouvrir grand ses oreilles', LANMEN='On en a deux pour frapper', GOUNOUY='Pas plus de cinq centimètres', TÒCH='Elle éclaire la ronde', LALIN='Ronde, ou en croissant', FLÈ='Quatre pétales, plus un')
for w in DEF: kr(w.lower())
GX, PX_, LX, HX = croise(DEF); num = numeros(PX_); assert len(PX_) == len(DEF) == 11, len(PX_)
OUI = lambda l: num_l('vrai' if v else 'faux' for _, v in l)
sol_ = S('Page 3', num_l(w for _, w in DEV)) + S('Page 5', num_l(l for _, l in REP)) + S('Page 6', num_l(s for _, s in ORD)) + S('Page 7', num_l(s for _, s in FAIT)) + S('Page 8', num_l(NBR[m.count('x')] for m, *_ in LIG)) + S('Page 11', num_l(s for _, s in CHER)) + S('Page 12', num_l(s for _, s in PEX)) + S('Page 13', OUI(GVF)) + S('Page 15', OUI(VF))
EC = min(9.6, 94 / LX, 92 / HX); L2 = min(54, 56*LX/HX)
pages.append(rub('Mots croisés', 'Onze mots du numéro', f'Avec les accents : {KR("é")} comme dans « été », {KR("è")} comme dans « mère », {KR("ò")} comme dans « or ».')
 + boite(12, 62, 100, 106, svg(f'-.5 -.5 {LX*10+1} {HX*10+1}', grille_croisee(GX, num), f'width:{LX*EC:.1f}mm;height:{HX*EC:.1f}mm;margin:0 auto'), 'cx')
 + boite(118, 64, 80, 104, '<h3>Horizontalement</h3>' + definitions(DEF, PX_, num, 'h') + '<h3 style="margin-top:3mm">Verticalement</h3>' + definitions(DEF, PX_, num, 'v'), 'clair df dfp', 'font-size:12.4pt')
 + boite(12, 174, 186, 107, '<h2>Les solutions</h2><div class="solp"><div>' + sol_ + '</div><div><h3>Page 17, à l\'envers</h3>' + svg(f'-.5 -.5 {LX*10+1} {HX*10+1}', grille_croisee(GX, num, True), f'width:{L2:.1f}mm;height:{L2*HX/LX:.1f}mm;transform:rotate(180deg)') + '</div></div>', 'jaune'))

# 18 la carte du numéro : choisie parce qu'elle montre la scène du numéro (et la page dit qu'elle est facile à gagner)
carte_du_numero('dansé', 'chassecroise', 2, commune=True)
pages.append(rub('La carte du numéro', 'Dansé, au son des ka', h=106, pos='0% 100%').replace('@D@', 'tambours')
 + carte_lue('danse', 136, 42, 50, ('force', 'scene', 'nom', 'jeu', 'etoiles'))
 + legende(120, [('Le nombre : 5', 'Ses cinq lettres.'), ('La scène', 'Les ka, un soir de fête.'), ('Le mot', KR('dansé')), ('Le jeu', 'Mo an plas.'), ('Une étoile', 'Courante.')], '10.6pt')
 + boite(12, 141, 122, 68, """<h2>Une place dans la ronde</h2><p>Sur la carte, deux ka couchés, un cercle, une danseuse au milieu. C'est la photo de la page 11 qui a servi de modèle.</p><p>On appelle ce cercle la ronde. Le chant part, la foule répond, et quelqu'un entre. Il danse face aux ka, puis laisse la place.</p><p style="margin:0">Cette carte n'est pas rare, et c'est tant mieux : la ronde est ouverte à tous.</p>""", 'clair', 'font-size:12.4pt')
 + boite(140, 141, 58, 68, '<h2>Le gwoka</h2>' + reperes_lieu([('2014', "L'Unesco l'inscrit au patrimoine de l'humanité."), ('7', 'Ses grands rythmes.'), ('2 ka', 'Le boula et le makè, au moins.')], 'var(--acc)'), 'jaune')
 + boite(12, 217, 90, 40, f"""<h2>À retenir</h2><p style='margin:0'>{KR('Ou vlé dansé ?')}<br>Tu veux danser ?</p><p style='margin:1.6mm 0 0'>{KR('Wi ! An ka vini !')}<br>Oui ! J'arrive !</p>""", 'jaune', 'font-size:11.8pt;line-height:1.25')
 + boite(108, 217, 90, 40, "<h2>Où la gagner</h2><p style='margin:0'>Dans l'application, ouvrez l'onglet <b>Jé</b>, puis <b>Mo an plas</b>, niveau Normal. Chaque mot trouvé devient une carte de votre carnet.</p>", 'clair', 'font-size:12pt')
 + boite(12, 265, 186, 16, f"<h2>Une pause jeu, à deux</h2><p style='margin:0;font-size:11.8pt;line-height:1.2'>Frappez un rythme de huit temps sur la table. {KR('Kouté !')} L'autre le refait. S'il réussit, c'est à lui d'inventer.</p>", 'jaune'))

# 19 le calendrier, 20 l'application : le nombre de touches est compté par clavier.js (docs/simulateur.html), à recompter si la phrase change
PHRASE = 'An ka dansé oswè-la !'
import agenda; agenda.brancher()
pages.append(agenda.page('a1-n06'))
pages.append(promo('a1-n06', 'tambours_haut_peu_commun', 'Ce soir ?<br>Écrivez-le.', 'Le clavier connaît les mots de la fête, et vous souffle la suite.',
    'Man Titin', svg('-16.5 -62 34 34', pp(TITIN, 0, 0, 1)), f'<p class="kr">{kr("Ka ou ka fè oswè-la ?")}</p>', kr('An ka') + ' <u>dan</u>',
    f'<p>Man Titin demande ce que vous faites ce soir. Répondez-lui :</p><p>{KR(PHRASE)}</p><ol><li>Tapez les premières lettres.</li><li>Touchez le mot dès qu\'il apparaît.</li><li>Recommencez avec un autre verbe.</li></ol>', 14, PHRASE,
    '<p><b>Le mois prochain :</b> l\'eau de la fontaine</p><p>famibelle.github.io/KreyolKeyb</p>', pos='30% 100%'))

SUITE = [('', ''), ('', ''), ('tambours', 'Nommer'), ('riviere_peres', 'Lire'), ('', 'Répondre'), ('tambours_rare', 'Comprendre'), ('grande_anse', 'Bouger'), ('place_victoire', 'Compter'), ('', 'Chercher'), ('', 'Réviser'),
         ('tambours_rare', 'Regarder'), ('grande_vigie', 'Planter'), ('grande_anse_nuit', 'Observer'), ('tambours_tres_rare', 'Lire'), ('tambours', 'Écrire'), ('sofaia', 'Jouer'), ('tambours_rare', 'Découvrir'), ('', 'Sortir'), ('', '')]
SUITE.insert(15, ('rue_schoelcher', 'Se souvenir'))
ecrire(ICI, pages, 'Klavyé Kréyòl A1, n° 6', SUITE, numeros=range(1, 21))
