#!/usr/bin/env python3
"""Numéro 6 du magazine pour adultes qui avancent (A2), la case d'autrefois : écrit index.html (20 pages A4).

    python3 magazine/fabriquer.py a2-n06

Tout texte en kréyòl passe par kr() ; les solutions sortent des mêmes données que les exercices.
« ni » : les auteurs écrivent aussi « tini », et la page 6 le dit.
"""
import sys
from pathlib import Path
ICI = Path(__file__).resolve().parent
sys.path.insert(0, str(ICI.parent))
from adultes import *
import adultes as A_
import jeux; jeux.brancher()
from lakaz import *
from pwason import _g, pose, plat, fil
from kako import tasse
from nature import herbe
from antan import photo, reponses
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
SUJETS.update({'Elle a, il y a : un seul mot': ('bulle', '#C41627', 24), 'Où est la lampe ?': ('kaz', '#E9C98B', 26), 'Le grand ménage': ('kaz', '#8FC7DA', 26), 'À vous de décrire': ('crayon', '#E8A02E', 25), 'Onze mots du numéro': ('crayon', '#E8A02E', 25)})
def coiffe(qui, x, y, k, inv=False, geste='bas'): return f'<g transform="translate({x} {y}) scale({-k if inv else k} {k})">{perso(qui, 0, 0, 1, geste=geste)}</g>'
def etq(m, f, x, y, w): return f'<div class="etq" style="left:{x}mm;top:{y}mm;width:{w}mm">{KR(m)}{f}</div>'

# 1 couverture
pages.append(couverture(('#1F5D54', '#F2A81D', '#FFFDF5'), 'Niveau A2', 'Le magazine pour avancer en kréyòl guadeloupéen', 'N° 6 · Mensuel · Gratuit', "La case d'autrefois", ['Dire « elle a », et « il y a »', 'Décrire une maison, pièce par pièce', 'An tan lontan : sous les toits de paille'], 'case_paille_haut_rare', 74,
    '<ellipse cx="105" cy="288" rx="94" ry="7" fill="#10202A" opacity=".36" filter="url(#uflou)"/>' + twa_woch(52, 286, 1.12) + kawo(158, 286, 1.36)))

# 2 édito et sommaire
SOM = [(3, 'Par message', "J'ai trouvé une maison"), (4, 'Une scène, six répliques', 'Entrez, entrez !'), (6, 'La règle du numéro', 'Elle a, il y a : un seul mot'), (7, 'Dire où sont les choses', 'Où est la lampe ?'), (8, 'La maison en six gestes', 'Le grand ménage'),
       (9, "Le jeu de l'oie", 'De la porte au jardin'), (11, 'Décrire une maison', 'À vous de décrire'), (12, 'Lecture', 'Le vieux fer'), (14, 'An tan lontan', 'Sous les toits de paille'), (16, 'La plante du mois', 'Bazilik, le basilic'), (17, "L'animal du mois", 'Zandoli, le voisin du mur'),
       (18, 'Mémoire du pays', "L'atoumo, derrière la maison"), (19, 'Mots croisés et solutions', 'Onze mots du numéro'), (20, 'La carte du numéro', 'Kawo, dans la case en paille'), (21, 'À ne pas rater', 'Le calendrier de mai'), (22, 'Notre application', 'Le défi du mois')]
for w in ('Bazilik', 'Zandoli', 'Kawo'): kr(w)
pages.append('<div class="colonne">' + decor('case_paille_rare', 'width:100%;height:100%;display:block', '40% 100%') + svg('0 0 70 297', coiffe(TITIN, 35, 293, 1.05), 'position:absolute;inset:0;width:70mm;height:297mm') + '</div>' + boite(76, 16, 122, 54, f'<div class="moien">{kr("Antré, sizé !")}</div><p class="gd">« Entrez, asseyez-vous ! » Ce mois-ci, Man Titin ouvre sa porte. Deux pièces, une cuisine dehors, et beaucoup de souvenirs. Vous apprenez à décrire une maison : ce qu\'elle a, ce qu\'il y a dedans, et ce qui n\'y est plus.</p>')
 + boite(76, 68, 122, 156, ''.join(f'<div class="som"><b><span>{p}</span></b><div><strong>{t}</strong><span>{s}</span></div></div>' for p, t, s in SOM), 'serre quinze')
 + boite(10, 18, 52, 96, "<h2>Vous saurez</h2><ul><li>nommer les pièces</li><li>dire « il y a », et « il n'y a pas »</li><li>dire où sont les choses</li><li>décrire une maison, d'hier ou d'aujourd'hui</li></ul>", 'clair')
 + boite(10, 122, 52, 80, '<h2>Mode d\'emploi</h2><p><b class="kc">En rouge</b>, le kréyòl. Lisez-le à voix haute.</p><p>Le crayon <span class="cr">✎</span> signale un exercice. Solutions page 19.</p>', 'clair')
 + mentions(227, 56, SOURCES, 'Lora et Source Sans 3', 76, 122, 'oursclair'))

# 3 par message
SMS = [('g', 'Ludo ! An touvé on kaz !', "Ludo ! J'ai trouvé une maison !"), ('d', 'Woy ! I gran ?', 'Oh ! Elle est grande ?'),
       ('g', 'Awa, i piti. I ni dé chanm é on kuizin.', 'Non, elle est petite. Elle a deux chambres et une cuisine.'), ('d', 'É déwò ? Ès ni on jaden ?', 'Et dehors ? Est-ce qu\'il y a un jardin ?'),
       ('g', 'Wi ! Ni on pyé-mang dèyè kaz-la.', 'Oui ! Il y a un manguier derrière la maison.'), ('d', 'On pyé-mang ? An ka vini dèmen !', 'Un manguier ? Je viens demain !')]
QA3 = [('A trouvé une maison.', 'N'), ("Demande s'il y a un jardin.", 'L'), ('Aime les mangues.', 'L'), ('Aura deux chambres.', 'N')]
MOM = [('chanm', 'la chambre'), ('salon', 'le salon'), ('kuizin', 'la cuisine'), ('galri', 'la galerie'), ('lakou', 'la cour'), ('jaden', 'le jardin')]
pages.append(rub('Par message', "J'ai trouvé une maison", "Nina a visité une maison ce matin. Lisez à deux voix, puis changez de rôle.")
 + boite(12, 60, 186, 122, ''.join(f'<p class="{q}">{kr(a)}<small>{b}</small></p>' for q, a, b in SMS), 'sms')
 + boite(12, 192, 90, 88, '<h2>Les pièces, et le dehors</h2><table class="voc">' + ''.join(f'<tr><td>{kr(a)}</td><td>{b}</td></tr>' for a, b in MOM) + '</table>', 'clair')
 + boite(108, 192, 90, 88, '<h2><span class="cr">✎</span> Nina ou Ludo ?</h2><p>Qui… ? Écrivez <b>N</b> ou <b>L</b>.</p>' + ''.join(f'<p class="lig" style="margin:0 0 1mm;flex-wrap:nowrap"><span style="width:62mm;flex:none">{i}. {a}</span> <i></i></p>' for i, (a, _) in enumerate(QA3, 1)), 'exo'))

# 4-5 la scène
PAN = [('g', TITIN, 'Bonjou ! Antré, antré !', 'Bonjour ! Entrez, entrez !'), ('d', NINA, 'Mèsi ! Kaz a-w bèl !', 'Merci ! Elle est belle, ta maison !'),
       ('g', TITIN, 'I ni dé pyès. Mi chanm-la !', 'Elle a deux pièces. Voici la chambre !'), ('d', LUDO, 'É kuizin-la ? Pa ni kuizin ?', "Et la cuisine ? Il n'y a pas de cuisine ?"),
       ('g', TITIN, 'Kuizin-la déwò, dèyè kaz-la !', 'La cuisine est dehors, derrière la maison !'), ('d', LUDO, 'An ka santi bon lodè-la !', 'Je sens la bonne odeur !')]
def case(i):
    cote, qui, t, f = PAN[i]; y = 60; autre = NINA if i < 2 else LUDO
    sol = '<path d="M-2 56Q45 52 92 56V68H-2Z" fill="#8A5E34"/>'
    if i in (2, 3): fond, deco = 'case_paille', '<path d="M0 0H90V66H0Z" fill="#E9C98B"/>' + ''.join(fil(f'M0 {a}H90', '#C99F5C', .5) for a in range(6, 58, 7)) + finet(45, 34, .4) + sol + kabann(46, 60, .44)
    elif i > 3: fond, deco = 'case_paille', sol + twa_woch(45, 61, .42)
    else: fond, deco = 'case_paille', sol
    return pan(i + 1, cote, kr(t), f, fond, deco + coiffe(TITIN, 18, y, .72, geste={0: 'salut', 2: 'montrer', 4: 'montrer'}.get(i, 'bas')) + coiffe(autre, 72, y, .72, True, 'parler' if i % 2 else 'bas'), (18, y, .72) if cote == 'g' else (72, y, .72), '30% 60%', 20)
pages.append(rub('Une scène, six répliques', 'Entrez, entrez !', "Dimanche après-midi. Man Titin fait visiter la case de sa grand-mère.", h=52, pos='50% 60%') + boite(12, 74, 186, 206, ''.join(case(i) for i in range(4)), 'pans'))
Q = [('Kimoun ka vizité kaz-la ?', 'Qui visite la maison ?', 'Nina é Ludo.', 'Nina et Ludo.'), ('Konmen pyès kaz-la ni ?', 'Combien de pièces la maison a-t-elle ?', 'Dé pyès.', 'Deux pièces.'), ('Ola kuizin-la ?', 'Où est la cuisine ?', 'Déwò, dèyè kaz-la.', 'Dehors, derrière la maison.'), ('Ès kaz-la bèl ?', 'La maison est-elle belle ?', 'Wi, Nina enmé-y.', "Oui, Nina l'aime bien."), ('Ka Ludo ka santi ?', 'Que sent Ludo ?', 'On bon lodè.', 'Une bonne odeur.')]
ORDQ = [2, 4, 0, 3, 1]; REPQ = [chr(97 + ORDQ.index(i)) for i in range(5)]
pages.append('<i data-titre="Entrez, entrez ! La suite" hidden=""></i>' + boite(12, 16, 186, 104, ''.join(case(i) for i in (4, 5)), 'pans')
 + boite(12, 126, 186, 94, '<h2><span class="cr">✎</span> Quelle réponse va avec quelle question ?</h2><div style="display:flex;gap:8mm"><div style="flex:1.12">' + ''.join(f'<p class="lig" style="margin:0 0 3mm;flex-wrap:nowrap"><span style="width:auto;flex:none">{i}. {KR(a)}<br><small>{b}</small></span> <i></i></p>' for i, (a, b, _, _) in enumerate(Q, 1)) + '</div><div style="flex:1">' + ''.join(f'<p style="margin:0 0 3mm"><b>{chr(97+k)}.</b> {KR(Q[i][2])}<br><small>{Q[i][3]}</small></p>' for k, i in enumerate(ORDQ)) + '</div></div>', 'exo')
 + boite(12, 230, 90, 50, '<h2>Recevoir chez soi</h2><table class="voc">' + ''.join(f'<tr><td>{kr(a)}</td><td>{b}</td></tr>' for a, b in [('Antré !', 'Entrez !'), ('Sizé !', 'Asseyez-vous !'), ('Vini vwè !', 'Venez voir !'), ('Mi kaz an mwen.', 'Voici ma maison.')]) + '</table>', 'jaune')
 + boite(108, 230, 90, 50, "<h2>Pourquoi dehors ?</h2><p style='margin:0'>À cause du feu. Dans une case de bois et de paille, on cuisinait à part, dans un petit abri placé selon le vent.</p>", 'clair'))

# 6 la règle : ja, pòkò
def etiquettes(mots):
    o, x = '', 0
    for t, l, c in mots:
        fond, enc = {'f': ('#C41627', '#FFFDF5'), 'p': ('#33260F', '#FFFDF5')}.get(c, ('#FFFDF5', '#33260F'))
        o += f'<rect x="{x+.8}" y="3.4" width="{l}" height="15" fill="#10202A" opacity=".2"/><rect x="{x}" y="2.5" width="{l}" height="15" fill="{fond}" stroke="#7A5A2A" stroke-width=".6"/><text x="{x+l/2}" y="13" text-anchor="middle" font-size="8.4" font-weight="700" fill="{enc}" style="font-family:Lora">{t}</text>'; x += l + 3
    return svg(f'-1 0 {x+1} 20', o, f'width:{x+1}mm;height:20mm;flex:none')
L6 = [([('Kaz-la', 32, ''), ('ni', 13, 'f'), ('dé chanm', 46, '')], 'La maison a deux chambres.', 'Quelqu\'un ou quelque chose devant : « avoir ».'), ([('Ni', 13, 'f'), ('dé chanm', 46, '')], 'Il y a deux chambres.', 'Rien devant : « il y a ».')]
for a, *_ in L6: kr(' '.join(t for t, *_ in a))
P6 = [('Pa ni limyè.', "Il n'y a pas de lumière."), ('Té ni on jaden.', 'Il y avait un jardin.'), ('Pa té ni dlo.', "Il n'y avait pas d'eau."), ('Ès ni on lanp ?', 'Y a-t-il une lampe ?')]
EX6 = [('La maison a deux pièces.', 'Kaz-la ni dé pyès.'), ('Il y a une chaise.', 'Ni on chèz.'), ("Il n'y a pas de table.", 'Pa ni tab.'), ('Il y avait un manguier.', 'Té ni on pyé-mang.')]
pages.append(rub('La règle du numéro', 'Elle a, il y a : un seul mot', "Le français a deux tournures. Le kréyòl n'a que deux lettres, et tout dépend de ce qui vient devant.")
 + boite(12, 64, 186, 58, ''.join(f'<div style="display:flex;align-items:center;gap:7mm;margin-bottom:2mm">{etiquettes(a)}<p style="margin:0;line-height:1.24"><b style="font-size:15pt">{b}</b><br>{c}</p></div>' for a, b, c in L6), 'jaune')
 + boite(12, 131, 90, 68, '<h2>Dire non, dire hier</h2><table class="deux">' + ''.join(f'<tr><td>{KR(a)}</td><td>{b}</td></tr>' for a, b in P6) + '</table>', 'clair')
 + boite(108, 131, 90, 68, f"<h2>Pour s'en souvenir</h2><p>Cherchez le propriétaire. {KR('Nina ni on kaz')} : il y en a un, c'est « avoir ». {KR('Ni on kaz')} : personne, c'est « il y a ».</p><p>{KR('Pa')} et {KR('té')} se posent devant, comme toujours.</p><p style='margin:0;font-size:12pt'>Vous lirez aussi {KR('tini')} : c'est le même mot, en plus long.</p>", 'jaune')
 + boite(12, 208, 116, 73, '<h2><span class="cr">✎</span> Dites-le en kréyòl</h2>' + ''.join(f'<p class="lig" style="margin-bottom:3mm"><span style="width:58mm;white-space:nowrap;font-size:12.4pt">{i}. {a}</span><i></i></p>' for i, (a, _) in enumerate(EX6, 1)), 'exo')
 + boite(134, 208, 64, 73, f"<h2>Lu dans le corpus</h2><p style='margin-bottom:2mm'><b class='kr' style='font-size:14pt'>{cite('Nou ni on chanm lib.')}</b><br>Nous avons une chambre libre.</p><p style='margin-bottom:2mm'><b class='kr' style='font-size:14pt'>{cite('Ès ni on télé adan chanm-la ?')}</b><br>Y a-t-il une télé dans la chambre ?</p><p style='margin:0;font-size:11pt'>Corpus Potomitan.</p>", 'jaune'))
for _, s in EX6: kr(s)

# 7 où sont les choses : la case en coupe
OU = [('asi', 'sur'), ('anba', 'sous'), ('andidan', 'dans, dedans'), ('déwò', 'dehors'), ('douvan', 'devant'), ('dèyè', 'derrière'), ('bò', 'à côté de')]
EX7 = [('Lanp-la', 'tab-la.', 'asi'), ('Kawo-la', 'kabann-la.', 'anba'), ('Balé-la', 'pòt-la.', 'bò'), ('Pyé-mang-la', 'kaz-la.', 'dèyè'), ('Kuizin-la', '', 'déwò')]
def mangue(x, y, k=1.0):
    B = ((-20, -58, 17), (20, -60, 17), (0, -72, 20), (-10, -52, 15), (13, -50, 14))
    return _g(pose('M-5-46L-8 0H8L5-46Z', '#7A4E26') + ''.join(pose(f'M{a-r} {b}A{r} {r*.86:.1f} 0 1 1 {a+r} {b}A{r} {r*.86:.1f} 0 1 1 {a-r} {b}Z', c) for (a, b, r), c in zip(B, ('#356B3E', '#3F7A46', '#4B8A4C', '#437F48', '#5C9C55'))) + ''.join(pose(f'M{a} {b}c4 1 5 6 1 9c-4 0-5-6-1-9Z', '#F2A81D') for a, b in ((-22, -52), (-4, -44), (18, -48), (6, -64), (-12, -70), (26, -62))), x, y, k)
COUPE = ('<path d="M0 0H186V92H0Z" fill="#CFE6EC"/><path d="M0 60Q40 52 96 58T186 54V92H0Z" fill="#7DB548"/>' + mangue(127, 74, .92) + '<path d="M0 78Q90 75 186 78V92H0Z" fill="#A9713A"/>'
  + pose('M10 30H122V80H10Z', '#F1D9A4') + ''.join(fil(f'M11 {a}H121', '#D9B878', .5) for a in range(36, 80, 7)) + pose('M4 33L22 9H110L128 33L124 34.6H8Z', '#C9964A') + ''.join(fil(f'M{22+a*.79:.1f} 10L{5+a*1.09:.1f} 33', ('#8E5F2A', '#E3B871')[j % 2], 1) for j, a in enumerate(range(4, 110, 6)))
  + pose('M62 34H66V80H62Z', BOIS2) + finet(38, 62, .42) + kawo(38, 79.4, .19, False) + kabann(38, 80, .54) + tab(86, 80, .5) + lanp(86, 60.4, .4) + chez(73.6, 80, .44) + pot(110, 80, .56) + bale(100.6, 80, .4, 6) + zandoli(109, 40, .17, -8, fanon=False)
  + pose('M140 44L149 34H175L184 44Z', '#C4302B') + pose('M143 44H146V80H143Z', BOIS2) + pose('M178 44H181V80H178Z', BOIS2) + twa_woch(162, 80, .46))
pages.append(rub('Dire où sont les choses', 'Où est la lampe ?', "La case, sans son mur de devant. Promenez-vous dedans, puis dehors.")
 + '<div class="b" style="left:12mm;top:62mm;width:186mm;height:92mm;box-shadow:.4mm .8mm 1mm rgba(16,32,42,.3);overflow:hidden">' + svg('0 0 186 92', COUPE, 'width:186mm;height:92mm;display:block') + '</div>'
 + ''.join(f'<div class="etq" style="left:{x}mm;top:{y}mm;width:{w}mm;padding:.3mm 0 .7mm"><b style="font-size:12.4pt" class="kr">{kr(m)}</b></div>' for m, x, y, w in (('chanm', 24, 144.6, 24), ('salon', 82, 144.6, 24), ('kuizin', 161, 144.6, 26)))
 + boite(12, 165, 72, 116, '<h2>Les mots pour situer</h2><table class="voc">' + ''.join(f'<tr><td>{kr(a)}</td><td>{b}</td></tr>' for a, b in OU) + f'</table><p style="margin:4mm 0 0">Le mot vient avant la chose : {KR("asi tab-la")}, « sur la table ».</p>', 'clair')
 + boite(90, 165, 108, 76, '<h2><span class="cr">✎</span> Regardez, et complétez</h2>' + ''.join(f'<p style="margin:0 0 3.4mm;font-size:14pt">{i}. {KR(a)} <i style="display:inline-block;width:28mm;border-bottom:.35mm solid #4A4234">&nbsp;</i> {KR(b) if b else "."}</p>' for i, (a, b, _) in enumerate(EX7, 1)), 'exo')
 + boite(90, 250, 108, 31, f"<h2>Cherchez bien</h2><p style='margin:0'>{KR('Ni on zandoli an kaz-la. Ola i yé ?')}<br>Il y a un lézard dans la maison. Où est-il ?</p>", 'jaune', 'font-size:13pt;line-height:1.3'))
for a, b, m in EX7: kr(f'{a} {m} {b}')

# 8 le ménage en six gestes
vg = lambda d: svg('-44 -46 88 50', d)
SOL_ = '<path d="M-60-8H60V10H-60Z" fill="#B9834C"/>'
linge = fil('M-46-38Q0-31 46-38', '#5A3218', 1) + pose('M-30-35L-37-29L-33-25L-31-27V-8H-15V-27L-13-25L-9-29L-16-35Q-23-31-30-35Z', '#2E8FB3') + pose('M4-33H20L19-24L28-5H-4L5-24Z', '#C41627') + ''.join(plat(f'M{a} {b}h1.8v3h-1.8Z', '#F2D9A0') for a, b in ((-28, -37), (-20, -36.4), (5, -35.6), (17, -36)))
ETAPES = [(KR('Ouvè finèt-la.'), 'Ouvre la fenêtre.', finet(0, 2, .82)), (KR('Balyé kaz-la.'), 'Balaie la maison.', SOL_ + chez(-26, -3, .62) + bale(4, 0, .58, 24) + ''.join(plat(f'M{a} {b}h2v1.4h-2Z', '#6A4225') for a, b in ((-14, -3), (-8, -5), (-6, -1), (22, -2)))), (KR('Ranjé chanm-la.'), 'Range la chambre.', SOL_ + kabann(0, -2, .86)),
          (KR('Séché lenj-la.'), 'Fais sécher le linge.', '<path d="M-60-12Q0-20 60-12V10H-60Z" fill="#7DB548"/>' + linge), (KR('Pasé lenj-la.'), 'Repasse le linge.', SOL_ + tab(0, 3, .96, '#FFFDF5') + kawo(2, -35.4, .3)), (KR('Sizé, é bwè kafé !'), 'Assieds-toi, et bois un café !', SOL_ + tab(8, 0, .74) + tasse(8, -30, .27) + chez(-30, 0, .72))]
MEL = [(KR('Pasé lenj-la.'), 5), (KR('Ouvè finèt-la.'), 1), (KR('Séché lenj-la.'), 4), (KR('Balyé kaz-la.'), 2)]; REP8 = [sorted(n for _, n in MEL).index(n) + 1 for _, n in MEL]
pages.append(rub('La maison en six gestes', 'Le grand ménage', "Le verbe tout seul donne l'ordre : pas de terminaison à changer. Lisez, puis cachez le français.")
 + ''.join(f'<div class="et" style="left:{13+63*(i%3)}mm;top:{64+58*(i//3)}mm;width:58mm;height:53mm"><i>{i+1}</i>{vg(d)}<p>{a}</p><small>{b}</small></div>' for i, (a, b, d) in enumerate(ETAPES))
 + boite(12, 190, 108, 91, '<h2><span class="cr">✎</span> Dans quel ordre ? De 1 à 4</h2><div class="rep4">' + ''.join(f'<p><i></i><span>{a}</span></p>' for a, _ in MEL) + f'</div><p class="lig" style="margin:3mm 0 0"><span style="width:auto">Et à la fin ? {KR("An ka")}</span> <i></i></p>', 'exo')
 + boite(126, 190, 72, 91, f"<h2>À deux</h2><p>Chez vous, qui fait quoi ?</p><p>{KR('Kimoun ka balyé ?')}<br>Qui balaie ?</p><p>{KR('Kimoun ka pasé lenj-la ?')}<br>Qui repasse ?</p><p style='margin:0'>Réponse interdite : « toujours moi » sans dire quoi !</p>", 'jaune', 'font-size:13pt;line-height:1.28'))

# 9-10 le jeu de l'oie, puis les règles et les réponses
D_ = dict(kaz=ti_kaz(0, 30, 1.2), pot=pot(0, 34, 1.4), finet=finet(0, 32, 1.4), tab=tab(0, 30, 1.4), chez=chez(0, 30, 1.5), kabann=kabann(0, 28, 1.3), lanp=lanp(0, 34, 1.7), kannari=twa_woch(0, 34, 1.2), bale=bale(0, 38, 1.2), kawo=kawo(0, 30, 1.6), bazilik=bazilik(0, 36, 1.4), zandoli=zandoli(0, 10, 1.1))
CARTES = [('kaz', 'kaz', 'la case, la maison', 'Kaz-la ni dé pyès.'), ('pot', 'pòt', 'la porte', 'Fèmé pòt-la !'), ('finet', 'finèt', 'la fenêtre', 'Ouvè finèt-la !'),
          ('tab', 'tab', 'la table', 'Ni on lanp asi tab-la.'), ('chez', 'chèz', 'la chaise', 'Pa ni chèz.'), ('kabann', 'kabann', 'le lit', 'Kawo-la anba kabann-la.'),
          ('lanp', 'lanp', 'la lampe', 'Lanp-la limé.'), ('kannari', 'kannari', 'le canari, la marmite', 'Kannari-la cho.'), ('bale', 'balé', 'le balai', 'Balé-la dèyè pòt-la.'),
          ('kawo', 'kawo', 'le fer à repasser', 'Kawo-la lou.'), ('bazilik', 'bazilik', 'le basilic', 'Bazilik-la ka santi bon.'), ('zandoli', 'zandoli', "l'anolis, le petit lézard", 'Zandoli-la déwò.')]
from jeux import *
D = D_
DEFIS = [("Demandez s'il y a un jardin.", 'Ès ni on jaden ?'), ('Dites que la maison a deux chambres.', 'Kaz-la ni dé chanm.'), ("Dites qu'il n'y a pas de table.", 'Pa ni tab.'), ('Faites entrer un ami.', 'Antré ! Sizé !'), ('Dites où est la cuisine.', 'Kuizin-la dèyè kaz-la.'), ('Demandez où est le balai.', 'Ola balé-la ?')]
SURPRISES = [('La porte est ouverte.', 'Avancez de 2'), ('Le café est prêt.', 'Passez un tour'), ('Les voisins vous aident.', 'Avancez de 3'), ('La pluie passe par le toit.', 'Reculez de 2')]
pages.append(oie("Le jeu de l'oie : de la porte au jardin", CARTES, D, 'case_paille', DEFIS, SURPRISES, 26, '30% 50%'))
pages.append(regles(CARTES, D, DEFIS, "Avancez case par case, et répondez à voix haute."))

# 11 décrire une maison
JI = [('Kaz a gran manman an mwen té piti.', 'La maison de ma grand-mère était petite.'), ('I té ni dé pyès.', 'Elle avait deux pièces.'), ('Douvan pòt-la, té ni on ban.', 'Devant la porte, il y avait un banc.'), ('Dèyè kaz-la, té ni on jaden.', 'Derrière la maison, il y avait un jardin.')]
T11 = [('Lontan, pa té ni limyè.', "Autrefois, il n'y avait pas l'électricité.", 'Jòdijou, ni on lanp an chak pyès.', "Aujourd'hui, il y a une lampe dans chaque pièce."), ('Lontan, dlo-la té déwò.', "Autrefois, l'eau était dehors.", 'Jòdijou, i andidan kaz-la.', "Aujourd'hui, elle est dans la maison.")]
LI11 = ['Kaz an mwen', 'I ni', 'Douvan kaz-la, ni', 'Dèyè kaz-la, ni']
pages.append(rub('Décrire une maison', 'À vous de décrire', "La taille, les pièces, le devant, le derrière : quatre phrases, et l'on y est.")
 + boite(12, 64, 186, 70, '<h2>La maison de Nina, quand elle était petite</h2><table class="deux" style="font-size:14pt">' + ''.join(f'<tr><td style="width:50%">{KR(b)}</td><td>{c}</td></tr>' for b, c in JI) + '</table>', 'clair')
 + boite(12, 144, 186, 48, '<h2>Autrefois, aujourd\'hui</h2><table class="deux">' + ''.join(f'<tr><td>{KR(a)}<br><span style="font-size:12pt">{b}</span></td><td>{KR(c)}<br><span style="font-size:12pt">{d}</span></td></tr>' for a, b, c, d in T11) + '</table>', 'jaune')
 + boite(12, 202, 122, 79, '<h2><span class="cr">✎</span> Votre maison, en quatre phrases</h2><p>Celle d\'aujourd\'hui, ou celle de votre enfance.</p>' + ''.join(f'<p class="lig" style="margin-bottom:1.6mm">{KR(a)} <i></i></p>' for a in LI11), 'exo')
 + boite(140, 202, 58, 79, f"<h2>À deux</h2><p>L'un décrit une pièce. L'autre la dessine, sans regarder.</p><p>{KR('Ni on tab. Lanp-la asi tab-la.')}</p><p style='margin:0'>Puis comparez : qui parle le mieux, qui dessine le mieux ?</p>", 'jaune'))

# 12-13 lecture
TXT = ["Man Titin ka balyé kaz-la. Anba kabann-la, i touvé on gwo biten nwè.", "« Ka sa yé ? » Nina mandé. « Sé on kawo. Kawo a gran manman an mwen. »", "Nina pran kawo-la. I lou ! « Mé ola fil-la ? »",
       "Man Titin ri. « Pa ni fil ! Ou ka mété chabon cho andidan, é kawo-la ka vin cho. »", "« Chak simenn, gran manman té ka pasé lenj a tout moun. Lenj-la té ka santi bon ! »", "Jòdijou, kawo-la bò pòt-la. Lè van-la ka souflé, i ka kenbé pòt-la ouvè."]
GLO = [('balyé', 'balayer'), ('biten', 'la chose'), ('nwè', 'noir'), ('mandé', 'demander'), ('lou', 'lourd'), ('fil', 'le fil'), ('ri', 'rire'), ('chabon', 'le charbon'), ('lenj', 'le linge'), ('santi bon', 'sentir bon'), ('souflé', 'souffler'), ('kenbé', 'tenir')]
QR = [('Ola Man Titin touvé kawo-la ?', 'anba kabann-la'), ('Kimoun té ka pasé lenj-la ?', 'gran manman a Man Titin'), ('Ès kawo-la ni on fil ?', 'awa, i pa ni fil'), ('Ka ou ka mété andidan kawo-la ?', 'chabon cho'), ('Ola kawo-la jòdijou ?', 'bò pòt-la')]
KAZ_ = ti_kaz(158, 100, .98, paille=True)
pages.append(rub('Lecture', 'Le vieux fer', h=109, corps='<path d="M0 62Q50 58 105 62T212 61V112H0Z" fill="#7DB548"/>' + KAZ_ + '<path d="M0 98Q50 94 105 98T212 97V114H0Z" fill="#A9713A"/><g transform="translate(20 0)">' + coiffe(TITIN, 30, 100, .86) + coiffe(NINA, 88, 100, .84, inv=True) + '</g>' + kawo(79, 104, .62, False), pos='50% 40%') + boite(12, 118, 118, 164, ''.join(f'<p style="font-size:17.6pt;line-height:1.38;margin-bottom:3.6mm">{kr(t)}</p>' for t in TXT), 'lect')
 + boite(136, 122, 62, 154, '<h2>Les mots nouveaux</h2><table class="voc" style="font-size:11.8pt">' + ''.join(f'<tr><td style="padding-right:2mm;white-space:nowrap">{kr(a)}</td><td>{b}</td></tr>' for a, b in GLO) + '</table>', 'clair'))
pages.append(bandeau(92, corps='<path d="M0 0H212V96H0Z" fill="#E9C98B"/>' + ''.join(fil(f'M0 {a}H212', '#C99F5C', .6) for a in range(8, 76, 9)) + '<path d="M0 74H212V96H0Z" fill="#8A5E34"/>' + pot(150, 78, 1.06) + kawo(116, 82, .6, False) + finet(64, 58, .78), pos='30% 60%')
 + boite(12, 100, 186, 84, '<h2><span class="cr">✎</span> Répondez en quelques mots</h2>' + ''.join(f'<p class="lig">{i}. {KR(q)} <i></i></p>' for i, (q, _) in enumerate(QR, 1)), 'exo')
 + boite(12, 194, 110, 87, '<h2><span class="cr">✎</span> Continuez l\'histoire</h2><p>Le soir, Nina raconte sa visite à une amie.</p>' + ''.join(f'<p class="lig">{KR(a)} <i></i></p>' for a in ['An kaz a Man Titin, ni', 'Té ni on kawo', 'Pa té ni']), 'exo')
 + boite(130, 194, 68, 87, f"<h2>Un mot, deux vies</h2><p>{KR('Kawo')}, c'est le fer. Mais c'est aussi un carré de terre, au jardin :</p><p><b class='kr'>« {cite('Yo planté adan on kawo, owa kuizin-la.')} »</b><br>On les plante dans un carré, près de la cuisine.</p><p style='margin:0;font-size:10.6pt'>Jak Berthelot, Martin Gaumé, 1982.</p>", 'jaune', 'font-size:12.8pt;line-height:1.28'))
for _, r in QR: kr(r)

# 14-15 an tan lontan. Le fond vient du livre de Medhi, p. 34 et 35, et du texte de Berthelot et Gaumé cité page 15 (magazine/LIEUX.md) : les faits, redits avec nos mots.
AN = [('Èvè ka twati-la fèt ?', 'De quoi est fait le toit ?', 'èvè pay'), ('Ka fanm-la ni an bra a-y ?', 'Que tient-elle dans ses bras ?', 'on timoun'), ('Ès pòt-la ouvè ?', 'La porte est-elle ouverte ?', 'wi, i ouvè'), ('Ka ki ni bò kaz-la ?', "Qu'y a-t-il à côté de la case ?", 'fèy, on jaden')]
for *_, r in AN: kr(r)
F_, G_ = 'font-size:13.2pt;line-height:1.3', 'font-size:14.2pt;line-height:1.32'
pages.append(rub('An tan lontan', 'Sous les toits de paille', "Une case, une femme sur le seuil, un enfant dans ses bras. Et un toit qui descend presque jusqu'à terre.")
 + photo('chaumiere', 12, 62, 116, 99.5, '« Chaumière Guadeloupéenne ».')
 + boite(134, 66, 64, 96, "<h2>Regardez bien</h2><p>La paille est posée par couches, brin sur brin. Les planches ne sont pas peintes, et de longues pentures de fer tiennent la porte.</p><p>À gauche, de larges feuilles : le jardin commence au pied du mur.</p><p style='margin:0'>Devant, un chien montre sa queue. Il n'a pas voulu poser.</p>", 'jaune', F_)
 + boite(12, 180, 90, 97, "<h2>La vie en ce temps-là</h2><p>Le jour, la case est vide : tout le monde est aux champs, dans la canne. Le soir, on s'y serre, à beaucoup dans peu de place.</p><p style='margin:0'>Paille et bois brut disent la pauvreté, pas la négligence. Autour, le jardin nourrit la famille quand la paie ne suffit pas.</p>", 'clair', G_)
 + boite(108, 180, 90, 97, "<h2>Après 1848</h2><p>Le 27 mai 1848, l'esclavage est aboli en Guadeloupe. Des hommes et des femmes libres s'installent sur des terres vides, et y bâtissent leur case.</p><p style='margin:0'>Une maison à soi, même petite, même en paille : pour des gens à qui l'on avait tout refusé, c'est immense.</p>", 'jaune', G_))
pages.append('<i data-titre="Sous les toits de paille, la suite" hidden=""></i>' + photo('essentes', 12, 16, 90, 58.9, '« Guadeloupe. Un groupe de travailleurs des champs de cannes à sucre ».') + photo('groupe', 108, 16, 90, 60.2, "« Un groupe de travailleurs devant leur case en paille ». La carte ne dit pas quelle île.")
 + boite(12, 95, 90, 76, f"<h2>Des tuiles de bois</h2><p>Ces murs portent des {KR('zésant')}, les essentes : de petites plaques de bois, clouées comme des écailles contre la pluie.</p><p style='margin:0'>Plus tard, on a couvert les planches de {KR('tòl')}. D'une telle case, on dit qu'elle est {KR('blendé')}.</p>", 'clair', G_)
 + boite(108, 95, 90, 76, f"<h2>Pas n'importe où</h2><p><b class='kr'>« {cite('ou pa ka mété on kaz nenpòt koté, nenpòt jan')} »</b></p><p>On ne pose pas une case n'importe où, ni n'importe comment.</p><p style='margin:0'>Le vent, le terrain, les moyens : tout compte. Jak Berthelot et Martin Gaumé, <em>Kaz antiyè, jan moun ka rété</em>, 1982.</p>", 'jaune', 'font-size:13.4pt;line-height:1.3')
 + boite(12, 181, 186, 82, '<h2><span class="cr">✎</span> Regardez la grande photo, et répondez</h2><p>Deux ou trois mots suffisent, en kréyòl.</p>' + reponses([(a, b) for a, b, _ in AN]) + f'<p style="margin:3mm 0 0">Et chez vos grands-parents ? Demandez : {KR("Ki jan kaz a-w té yé ?")} Comment était ta maison ?</p>', 'exo', 'font-size:13.4pt;line-height:1.3')
 + '<div class="b" style="left:12mm;top:267mm;width:186mm;font-size:10.4pt;line-height:1.25;color:#4A4234"><b>Solutions :</b> ' + ' '.join(f'{i}. {r[0].upper() + r[1:]}.' for i, (*_, r) in enumerate(AN, 1)) + '</div>'
 + '<div class="b" style="left:12mm;top:277mm;width:112mm;font-size:7.6pt;line-height:1.25;color:#4A4234">Photos : cartes postales anciennes, pages 34 et 35 du livre. D\'après « Scènes des Antilles antan lontan », HC Éditions, 2009.</div>')

# 16 la plante du mois. Chaque fait a sa source dans LIEUX.md.
GO = [('bazilik', 'le basilic'), ('fèy', 'la feuille'), ('flè', 'la fleur'), ('lodè', "l'odeur"), ('koupé', 'couper'), ('planté', 'planter'), ('sòs', 'la sauce')]
KG = [('De quel pays vient le basilic ?', "de l'Inde"), ('Quelle forme a sa tige ?', 'carrée')]
pages.append(rub('La plante du mois', 'Bazilik, le basilic', "Vous passez la main dessus sans y penser, et toute la cour sent bon.", h=44, pos='50% 40%')
 + fenetre(12, 66, 186, 72, 'case_paille', '<path d="M0 0H186V72H0Z" fill="#FFF6E0" opacity=".25"/><path d="M-2 58Q46 54 93 57T188 56V74H-2Z" fill="#8A5E34"/>' + bazilik(56, 67, 1.12, False, True) + bazilik(100, 67, .9) + bazilik(142, 67, 1.0, False) , '30% 60%')
 + etq('bazilik an flè', 'en fleur', 20, 122, 34) + etq('fèy-la', 'la feuille', 158, 82, 28)
 + boite(12, 148, 116, 64, f"""<h2>Une plante de seuil</h2><p>Berthelot et Gaumé l'ont noté en 1982 : le basilic pousse avec le piment, le persil et le thym dans un {KR('kawo')}, un carré de terre tout près de la cuisine. On sort, on cueille, on rentre.</p><p style="margin:0">Il vient de loin : de l'Inde. Son nom, lui, est grec, et veut dire « royal ». Touchez sa tige : elle est carrée.</p>""", 'clair', 'font-size:12.8pt;line-height:1.28')
 + boite(134, 148, 64, 64, '<h2>Les mots</h2><table class="voc">' + ''.join(f'<tr><td>{kr(a)}</td><td>{b}</td></tr>' for a, b in GO) + '</table>', 'jaune vserre', 'font-size:11.4pt')
 + boite(12, 219, 90, 32, """<h2>Un nom, plusieurs plantes</h2><p style="margin:0">En Guadeloupe, on parle aussi de « fonbazen », un cousin très parfumé. Demandez au marché !</p>""", 'jaune', 'font-size:12.2pt;line-height:1.26')
 + boite(108, 219, 90, 32, f"""<h2>La date du mois</h2><p style="margin:0"><b style="font:700 14pt/1.1 Lora;color:var(--acc)">20 mai.</b> La Journée mondiale des abeilles. Laissez fleurir un pied de {KR('bazilik')}, et attendez.</p>""", 'clair', 'font-size:12.2pt;line-height:1.26')
 + boite(12, 257, 186, 24, '<h2><span class="cr">✎</span> Avez-vous bien lu ?</h2><div class="duo2" style="row-gap:0;grid-template-columns:1.2fr 1fr">' + ''.join(f'<p class="lig" style="margin:0;font-size:11.6pt;flex-wrap:nowrap"><span style="width:auto;white-space:nowrap">{i}. {a}</span><i></i></p>' for i, (a, _) in enumerate(KG, 1)) + '</div>', 'exo', 'padding-top:5mm;padding-bottom:1.6mm'))

# 17 l'animal du mois. Pas d'yeux sur l'animal (règle du propriétaire).
PE = [('zandoli', "l'anolis"), ('goj', 'la gorge'), ('koulè', 'la couleur'), ('vèt', 'vert'), ('jòn', 'jaune'), ('mouch', 'la mouche'), ('jaden', 'le jardin')]
FVF = [("On ne le trouve qu'en forêt.", False), ('Le mâle gonfle sa gorge.', True), ('Sa couleur peut changer.', True), ('Son cousin brun était là avant lui.', False)]
pages.append(rub("L'animal du mois", 'Zandoli, le voisin du mur', "Il ne paie pas de loyer, il ne fait pas de bruit, et il mange les insectes.", h=44, pos='50% 50%').replace('@D@', 'case_paille')
 + fenetre(12, 66, 186, 72, 'case_paille', '<path d="M0 0H186V72H0Z" fill="#E9C98B"/>' + ''.join(fil(f'M0 {a}H186', '#C99F5C', .7) for a in range(9, 72, 12)) + pose('M-4 56H190V72H-4Z', '#A9713A') + zandoli(70, 55, 1.26) + zandoli(152, 30, .5, -16, True, False, '#8A6A45'), '50% 60%')
 + etq('goj-la jòn', 'le fanon du mâle', 150, 113, 42)
 + boite(12, 148, 116, 66, f"""<h2>Il fait le beau</h2><p>Sur le mur, dans la haie, sur la galerie : le {KR('zandoli')} vit partout, même chez vous. Il chasse surtout des insectes, et goûte parfois un fruit.</p><p>Le mâle, plus grand, déplie sous sa gorge une peau de couleur, le fanon. C'est un message : aux rivaux, « va-t'en » ; aux femelles, « regarde ».</p><p style="margin:0">Sa couleur change selon son humeur. L'espèce n'existe qu'en Guadeloupe.</p>""", 'clair', 'font-size:12.4pt;line-height:1.26')
 + boite(134, 148, 64, 66, '<h2>Les mots du zandoli</h2><table class="voc">' + ''.join(f'<tr><td>{kr(a)}</td><td>{b}</td></tr>' for a, b in PE) + '</table>', 'jaune vserre', 'font-size:11.6pt')
 + boite(12, 221, 186, 23, f"""<h2>Le bon geste</h2><p style="margin:0">Un cousin de Cuba, toujours brun, jamais vert, est arrivé en 2023 avec des plantes en pot. Il menace le nôtre : n'en transportez aucun.</p>""", 'jaune', 'font-size:12.6pt;line-height:1.26')
 + boite(12, 251, 186, 30, '<h2><span class="cr">✎</span> Vrai (V) ou faux (F) ?</h2><div class="duo2" style="row-gap:0;column-gap:5mm">' + ''.join(f'<p class="lig" style="margin:0;font-size:11.8pt;flex-wrap:nowrap;min-height:7.6mm;line-height:1.15"><span style="width:auto;flex:1">{i}. {q}</span><i style="flex:0 0 8mm"></i></p>' for i, (q, _) in enumerate(FVF, 1)) + '</div>', 'exo', 'padding-top:5mm;padding-bottom:1.6mm'))

# 18 mémoire du pays. Chaque fait a sa source dans LIEUX.md.
import memoire; memoire.brancher()
ATOU = [("La maison a un jardin.", 'Kaz-la ni on jaden.'), ("Il y a des fleurs.", 'Ni flè.'), ("Il n'y a pas de remède.", 'Pa ni rimèd.'), ("Il y avait une plante.", 'Té ni on plant.')]
pages.append(memoire.page("L'atoumo, derrière la maison", "« À tous maux » : son nom est une promesse. Beaucoup de jardins en ont un pied.",
    ('traversee', '<path d="M-2-2H190V82H-2Z" fill="#DDEFE0" opacity=".5"/><path d="M-2 60Q90 55 190 60V82H-2Z" fill="#7F9E4E"/>' + ti_kaz(38, 71, .86) + memoire.touffe_atoumo(96, 73, .94) + '<circle cx="156" cy="37" r="28" fill="#10202A" opacity=".22"/><circle cx="156" cy="36.2" r="28" fill="#F3E3BC"/>' + memoire.fleur_atoumo(154, 32, .84), '50% 60%'),
    [('kaz-la', 'la maison', 23, 72, 27), ('flè', 'la fleur, en grand', 150, 130, 37)],
    ('Rimèd razyé, chez soi', "<p>Il vient d'Asie. Mais nos jardins l'ont adopté, tout près de la maison. En Martinique, on dit surtout <b>atoumo</b>. En Guadeloupe, on l'appelle aussi <b>dégonflé</b>.</p><p>Par tradition, on prend ses feuilles contre la grippe et la fièvre. Des chercheurs de la Caraïbe ont étudié cet usage, et le retiennent contre la grippe.</p><p style='margin:0'>Sous l'esclavage, la loi interdisait aux esclaves de soigner. Garder ses plantes, et leurs noms, c'était déjà résister.</p>"),
    [('rimèd', 'le remède'), ('razyé', 'les broussailles'), ('fèy', 'la feuille'), ('flè', 'la fleur'), ('lafyèv', 'la fièvre'), ('jaden', 'le jardin'), ('dèyè kaz-la', 'derrière la maison')],
    ('Un savoir, pas une ordonnance', "<p>Cette page raconte un usage, elle ne donne pas de recette. Certaines personnes doivent l'éviter, les femmes enceintes d'abord.</p><p style='margin:0'>Avant d'en prendre, demandez à votre pharmacien.</p>"),
    ('Avec ni, page 6', ''.join(f'<p class="lig" style="margin:0;font-size:12pt;min-height:9.2mm;flex-wrap:nowrap"><span style="width:auto;white-space:nowrap">{i}. {a}</span><i></i></p>' for i, (a, _) in enumerate(ATOU, 1)) + '<p style="margin:1.4mm 0 0;font-size:10.8pt">« Elle a », « il y a » : cherchez qui possède.</p>'),
    ' '.join(f'{i}. {KR(r)}' for i, (_, r) in enumerate(ATOU, 1)), corps='12pt'))
pages[11] += memoire.saviez(12, 240, 118, 42, 38, '#DDEBD0', '<path d="M-2 38Q18 35 40 38V44H-2Z" fill="#6E8F43"/>' + memoire.nid_poulbwa(19, 40, .66),
    f"<p>Cette boule brune, dans l'arbre, est la ville des termites : {KR('poulbwa')}, le « pou de bois ».</p><p style='margin:0'>Leurs soldats sont aveugles. Par une corne sur la tête, ils projettent une colle.</p>", '11.8pt')
# 19 mots croisés
DEF = dict(KABANN='On y dort', FINÈT="On l'ouvre le matin", PÒT='On la ferme le soir', KUIZIN='Dehors, dans la vieille case', LANP='Elle est sur la table, page 7', BALÉ='Il attend à côté de la porte', CHÈZ='On y est assis', KAWO='Le mot de la carte, page 20', ZANDOLI='Le voisin du mur', BAZILIK='Il sent bon près de la cuisine', JADEN='Derrière la case')
for w in DEF: kr(w.lower())
GX, PX_, LX, HX = croise(DEF); num = numeros(PX_); assert len(PX_) == len(DEF) == 11, len(PX_)
VF_ = lambda l: num_l('V' if v else 'F' for _, v in l)
KW = KG
sol_ = S('Page 3', num_l(r for *_, r in QA3)) + S('Page 5', num_l(REPQ)) + S('Page 6', num_l(s for _, s in EX6)) + S('Page 7', num_l(m for *_, m in EX7) + ' Le lézard est sur le mur, au-dessus de la porte.') + S('Page 8', 'De haut en bas : ' + ' · '.join(map(str, REP8)) + f'. À la fin : {kr("an ka bwè kafé")}.') + S('Page 13', num_l(b for _, b in QR))
EC = min(9.6, 94 / LX, 88 / HX); L2 = min(56, 60*LX/HX)
pages.append(rub('Mots croisés', 'Onze mots du numéro', f'Sans {KR("-la")}, et avec les accents.')
 + boite(12, 60, 100, 100, svg(f'-.5 -.5 {LX*10+1} {HX*10+1}', grille_croisee(GX, num), f'width:{LX*EC:.1f}mm;height:{HX*EC:.1f}mm;margin:0 auto'), 'cx')
 + boite(118, 62, 80, 98, '<h3>Horizontalement</h3>' + definitions(DEF, PX_, num, 'h') + '<h3 style="margin-top:3mm">Verticalement</h3>' + definitions(DEF, PX_, num, 'v'), 'clair df dfp', 'font-size:12.4pt')
 + boite(12, 171, 186, 110, '<h2>Les solutions</h2><div class="solp"><div>' + sol_ + '</div><div>' + S('Page 16', num_l(l for _, l in KW)) + S('Page 17', VF_(FVF))
  + '<h3>Page 19, à l\'envers</h3>' + svg(f'-.5 -.5 {LX*10+1} {HX*10+1}', grille_croisee(GX, num, True), f'width:{L2:.1f}mm;height:{L2*HX/LX:.1f}mm;transform:rotate(180deg)') + '</div></div>', 'jaune deux'))

# 20 la carte
carte_du_numero('kawo', 'chassecroise', 2)
pages.append(rub('La carte du numéro', 'Kawo, dans la case en paille', h=100, pos='0% 60%').replace('@D@', 'case_paille_rare')
 + carte_lue('kawo', 138, 38, 48, ('force', 'scene', 'nom', 'jeu', 'etoiles'))
 + legende(113, [('Le nombre : 4', 'Ses quatre lettres.'), ('La scène', 'La case en paille, le soir.'), ('Le mot', KR('kawo')), ('Le jeu', 'Mo an plas.'), ('Trois étoiles', 'Rare.')], '10.4pt')
 + boite(12, 133, 116, 72, f"""<h2>La carte postale, devenue carte</h2><p>C'est la case de la page 14, redessinée en papier découpé : le toit qui descend, les larges feuilles, la femme près de la porte.</p><p>Lisez la phrase de la carte : elle parle du {KR('kawo')} du jardin, pas du fer ! Les deux mots s'écrivent pareil.</p><p style="margin:0">Le papier jauni et le cachet de la poste annoncent la série « An tan lontan ».</p>""", 'clair', 'font-size:12.6pt')
 + boite(134, 133, 64, 72, '<h2>Deux cyclones, et la tôle</h2>' + reperes_lieu([('1928', "L'année du grand cyclone. Ensuite, la tôle gagne les toits."), ('1956', 'Avant ce cyclone, des milliers de cases en bois tressé tenaient encore debout à Marie-Galante.')], 'var(--acc)'), 'jaune')
 + boite(12, 214, 106, 30, f'<h2>À retenir</h2><p style="margin:0">{KR("Ni on vyé kawo anba kabann-la.")}<br>Il y a un vieux fer sous le lit.</p>', 'jaune', 'font-size:13pt;line-height:1.3')
 + boite(124, 214, 74, 30, "<h2>Où la gagner</h2><p style='margin:0'>Dans l'application, onglet <b>Jé</b>, puis <b>Mo an plas</b>, niveau Normal.</p>", 'clair', 'font-size:11.8pt;line-height:1.25')
 + boite(12, 252, 186, 29, f'<h2><span class="cr">✎</span> Et chez vous ?</h2><p class="lig" style="margin:0">{KR("An kaz an mwen, ni")} <i></i></p><p class="lig" style="margin:0">{KR("Pa ni")} <i></i></p>', 'exo'))

# 21 l'application : touches comptées par clavier.js
PHRASE = 'Kaz-la ni on jaden !'
import agenda; agenda.brancher()
pages.append(agenda.page('a2-n06'))
pages.append(promo('a2-n06', 'case_paille_haut_rare', 'Votre maison ?<br>Écrivez-la.', 'Le clavier connaît les mots de la maison, et vous souffle la suite.',
    'Nina', svg('-16.5 -60 34 34', pp(NINA, 0, 0, 1)), f'<p class="kr">{kr("Ki jan kaz-la yé ?")}</p>', kr('Kaz-la ni on') + ' <u>jad</u>',
    f'<p>Nina demande comment est votre maison. Répondez-lui :</p><p>{KR(PHRASE)}</p><ol><li>Tapez les premières lettres.</li><li>Touchez le mot dès qu\'il apparaît.</li><li>Recommencez avec une autre pièce.</li></ol>', 14, PHRASE,
    '<p><b>Le mois prochain :</b> le linge et le fer</p><p>famibelle.github.io/KreyolKeyb</p>', pos='30% 100%'))

SUITE = [('', ''), ('', ''), ('rue_schoelcher', 'Visiter'), ('case_paille', 'Lire'), ('', 'Répondre'), ('case_paille', 'Comprendre'), ('case_paille_rare', 'Situer'), ('traversee', 'Ranger'), ('', 'Jouer'), ('', 'Réviser'),
         ('case_paille', 'Décrire'), ('case_paille', 'Lire'), ('case_paille', 'Écrire'), ('case_paille_rare', 'Regarder'), ('', 'Répondre'), ('case_paille', 'Planter'), ('case_paille', 'Observer'), ('matouba', 'Jouer'), ('case_paille_rare', 'Découvrir'), ('', 'Sortir'), ('', '')]
SUITE.insert(17, ('traversee', 'Se souvenir'))
ecrire(ICI, pages, 'Klavyé Kréyòl A2, n° 6', SUITE, 'a2', range(1, 23))
