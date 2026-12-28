#!/usr/bin/env python3
"""Numéro 5 du magazine pour adultes qui avancent (A2), le départ pour la pêche : écrit index.html (20 pages A4).

    python3 magazine/fabriquer.py a2-n05

Tout texte en kréyòl passe par kr() ; les solutions sortent des mêmes données que les exercices.
« pòkò » : l'écriture que le clavier rétablit. Les auteurs écrivent aussi « poko », et la page 6 le dit.
"""
import sys
from pathlib import Path
ICI = Path(__file__).resolve().parent
sys.path.insert(0, str(ICI.parent))
from adultes import *
import adultes as A_
import jeux; jeux.brancher()
from lapech import *
from lapech import _g
from pwason import balans, nas, ton, dorad, vagues
from kako import tasse
from nature import herbe, sable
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
SUJETS.update({'Déjà, ou pas encore ?': ('bulle', '#C41627', 24), "Six heures du matin": ('crayon', '#E8A02E', 25), 'Un coup de senne': ('poisson', '#E0662E', 27), 'À vous de raconter': ('crayon', '#E8A02E', 25), 'Onze mots du numéro': ('crayon', '#E8A02E', 25)})
def coiffe(qui, x, y, k, inv=False, geste='bas'): return f'<g transform="translate({x} {y}) scale({-k if inv else k} {k})">{perso(qui, 0, 0, 1, geste=geste)}</g>'
def etq(m, f, x, y, w): return f'<div class="etq" style="left:{x}mm;top:{y}mm;width:{w}mm">{KR(m)}{f}</div>'

# 1 couverture
pages.append(couverture(('#F4E3BE', '#B31224', '#33260F'), 'Niveau A2', 'Le magazine pour avancer en kréyòl guadeloupéen', 'N° 5 · Mensuel · Gratuit', 'Départ pour la pêche', ['Dire « déjà », et « pas encore »', 'Raconter une matinée', 'An tan lontan : les pêcheurs de Pointe-Noire'], 'depart_peche_haut_rare', 74,
    pelikan(108, 172, 1.36, 'vole') + '<ellipse cx="105" cy="287" rx="92" ry="7" fill="#10202A" opacity=".36" filter="url(#uflou)"/>' + kod(48, 284, 1.25) + lank(166, 284, 1.02)))

# 2 édito et sommaire
SOM = [(3, 'Au téléphone', 'Se donner rendez-vous'), (4, 'Une scène, six répliques', 'Sur la plage, avant le jour'), (6, 'La règle du numéro', 'Déjà, ou pas encore ?'), (7, 'Dire où on en est', 'Six heures du matin'), (8, 'La pêche en six gestes', 'Un coup de senne'),
       (9, "Le jeu de l'oie", 'De la nuit au retour'), (11, 'Raconter une matinée', 'À vous de raconter'), (12, 'Lecture', 'Le cadeau de la mer'), (14, 'An tan lontan', 'Les pêcheurs de Pointe-Noire'), (16, 'La plante du mois', "Gonmyé, l'arbre à canots"), (17, "L'animal du mois", 'Pélikan, le grand gosier'),
       (18, 'Mémoire du pays', 'Partir, une nuit sans lune'), (19, 'Mots croisés et solutions', 'Onze mots du numéro'), (20, 'La carte du numéro', 'Kado, à Pointe-Noire'), (21, 'À ne pas rater', 'Le calendrier d\'avril'), (22, 'Notre application', 'Le défi du mois')]
for w in ('Gonmyé', 'Pélikan', 'Kado'): kr(w)
pages.append('<div class="colonne">' + decor('depart_peche_rare', 'width:100%;height:100%;display:block', '22% 100%') + svg('0 0 70 297', coiffe(ALBE, 35, 293, 1.05), 'position:absolute;inset:0;width:70mm;height:297mm') + '</div>' + boite(76, 16, 122, 54, f'<div class="moien">{kr("Ou ja lévé ?")}</div><p class="gd">« Tu es déjà levé ? » Il fait encore nuit, le café fume, et le canot attend sur les galets. Ce mois-ci, vous partez avec les pêcheurs. Et vous apprenez à dire ce qui est déjà fait, et ce qui ne l\'est pas encore.</p>')
 + boite(76, 68, 122, 156, ''.join(f'<div class="som"><b><span>{p}</span></b><div><strong>{t}</strong><span>{s}</span></div></div>' for p, t, s in SOM), 'serre quinze')
 + boite(10, 18, 52, 96, "<h2>Vous saurez</h2><ul><li>donner un rendez-vous</li><li>dire « déjà » et « pas encore »</li><li>situer une action : quand, pendant, avant</li><li>raconter une matinée</li></ul>", 'clair')
 + boite(10, 122, 52, 80, '<h2>Mode d\'emploi</h2><p><b class="kc">En rouge</b>, le kréyòl. Lisez-le à voix haute.</p><p>Le crayon <span class="cr">✎</span> signale un exercice. Solutions page 19.</p>', 'clair')
 + mentions(227, 56, SOURCES, 'Lora et Source Sans 3', 76, 122, 'oursclair'))

# 3 au téléphone
SMS = [('g', 'Ludo ! Dèmen bonmaten, an ka ay an lanmè. Ou ka vini ?', 'Ludo ! Demain matin, je vais en mer. Tu viens ?'), ('d', 'Wi ! A ki lè ?', 'Oui ! À quelle heure ?'),
       ('g', 'A katrè-d-maten, bòdlanmè.', 'À quatre heures du matin, au bord de la mer.'), ('d', 'Katrè ? Solèy-la pòkò lévé !', "Quatre heures ? Le soleil n'est pas encore levé !"),
       ('g', 'Pwason-la, li, ja lévé !', 'Le poisson, lui, est déjà levé !'), ('d', 'Dakò ! An ka pòté kafé-la.', "D'accord ! J'apporte le café.")]
QA3 = [('Il se lève très tôt.', 'A'), ("Il trouve l'heure bien matinale.", 'L'), ('Il apporte le café.', 'L'), ('Il invite.', 'A')]
MOM = [('douvanjou', "l'aube"), ('bonmaten', 'le matin'), ('midi', 'midi'), ('laprémidi', "l'après-midi"), ('oswa', 'le soir'), ('lannuit', 'la nuit')]
pages.append(rub('Au téléphone', 'Se donner rendez-vous', "La veille au soir, Albè écrit à Ludo. Lisez à deux voix, puis changez de rôle.")
 + boite(12, 60, 186, 122, ''.join(f'<p class="{q}">{kr(a)}<small>{b}</small></p>' for q, a, b in SMS), 'sms')
 + boite(12, 192, 90, 88, '<h2>Les moments du jour</h2><table class="voc">' + ''.join(f'<tr><td>{kr(a)}</td><td>{b}</td></tr>' for a, b in MOM) + '</table>', 'clair')
 + boite(108, 192, 90, 88, '<h2><span class="cr">✎</span> Albè ou Ludo ?</h2><p>Écrivez <b>A</b> ou <b>L</b>.</p>' + ''.join(f'<p class="lig" style="margin:0 0 1mm;flex-wrap:nowrap"><span style="width:62mm;flex:none">{i}. {a}</span> <i></i></p>' for i, (a, _) in enumerate(QA3, 1)), 'exo'))

# 4-5 la scène
PAN = [('g', NINA, 'Bonjou Albè ! Ou ja lévé ?', 'Bonjour Albè ! Tu es déjà levé ?'), ('d', ALBE, 'Wi ! É an ja bwè kafé an mwen.', "Oui ! Et j'ai déjà bu mon café."),
       ('g', NINA, 'Ola Ludo ? I pòkò la ?', "Où est Ludo ? Il n'est pas encore là ?"), ('d', ALBE, 'Awa ! I pòkò rivé.', "Non ! Il n'est pas encore arrivé."),
       ('g', LUDO, 'Mi mwen ! Zòt ja paré ?', 'Me voici ! Vous êtes déjà prêts ?'), ('d', ALBE, 'Wi ! Annou pousé kannòt-la !', 'Oui ! Poussons le canot !')]
def case(i):
    cote, qui, t, f = PAN[i]; y = 60
    client = coiffe(LUDO if i > 3 else NINA, 18, y, .72, geste={0: 'salut', 4: 'salut'}.get(i, 'bas'))
    sol = '<path d="M-2 55Q45 51 92 55V68H-2Z" fill="#6E5A4C"/>' + ''.join(f'<ellipse cx="{a}" cy="{61+(j%2)*2.6}" rx="3.4" ry="1.6" fill="{("#8E7A68", "#A28D78", "#7D6A5A")[j%3]}"/>' for j, a in enumerate(range(2, 92, 5)))
    return pan(i + 1, cote, kr(t), f, 'les_saintes_rare', kannot(46, 53, .44) + sol + client + coiffe(ALBE, 72, y, .72, True, 'parler' if i in (1, 3) else 'montrer' if i == 9 else 'bas') + (tasse(46, 60, .22, fume=False) if i < 2 else kod(46, 60, .22)), (18, y, .72) if cote == 'g' else (72, y, .72), '30% 40%', 20 if cote == 'g' else 20)
pages.append(rub('Une scène, six répliques', 'Sur la plage, avant le jour', "Quatre heures du matin. Nina est venue souhaiter bonne chance aux pêcheurs.", h=52, pos='50% 75%') + boite(12, 74, 186, 206, ''.join(case(i) for i in range(4)), 'pans'))
Q = [('Kimoun ka pòté kafé-la ?', 'Qui apporte le café ?', 'Ludo.', 'Ludo.'), ('A ki lè yo ka pati ?', 'À quelle heure partent-ils ?', 'A katrè-d-maten.', 'À quatre heures du matin.'), ('Kimoun ja bwè kafé a-y ?', 'Qui a déjà bu son café ?', 'Albè.', 'Albè.'), ('Ès solèy-la ja lévé ?', 'Le soleil est-il déjà levé ?', 'Awa, i pòkò lévé.', 'Non, pas encore.'), ('Ka yo ka pousé ?', 'Que poussent-ils ?', 'Kannòt-la.', 'Le canot.')]
ORDQ = [4, 0, 3, 1, 2]; REPQ = [chr(97 + ORDQ.index(i)) for i in range(5)]
pages.append('<i data-titre="Sur la plage, avant le jour, la suite" hidden=""></i>' + boite(12, 16, 186, 104, ''.join(case(i) for i in (4, 5)), 'pans')
 + boite(12, 126, 186, 94, '<h2><span class="cr">✎</span> Quelle réponse va avec quelle question ?</h2><div style="display:flex;gap:8mm"><div style="flex:1.12">' + ''.join(f'<p class="lig" style="margin:0 0 3mm;flex-wrap:nowrap"><span style="width:auto;flex:none">{i}. {KR(a)}<br><small>{b}</small></span> <i></i></p>' for i, (a, b, _, _) in enumerate(Q, 1)) + '</div><div style="flex:1">' + ''.join(f'<p style="margin:0 0 3mm"><b>{chr(97+k)}.</b> {KR(Q[i][2])}<br><small>{Q[i][3]}</small></p>' for k, i in enumerate(ORDQ)) + '</div></div>', 'exo')
 + boite(12, 230, 90, 50, '<h2>Les gestes du départ</h2><table class="voc">' + ''.join(f'<tr><td>{kr(a)}</td><td>{b}</td></tr>' for a, b in [('lévé', 'se lever'), ('pati', 'partir'), ('rivé', 'arriver'), ('pousé', 'pousser')]) + '</table>', 'jaune')
 + boite(108, 230, 90, 50, f"<h2>Souhaiter bonne chance</h2><p>{KR('Bon chans !')}<br>Bonne chance !</p><p style='margin:0'>{KR('Pa pè, lanmè-la kalm.')}<br>N'aie pas peur, la mer est calme.</p>", 'clair'))

# 6 la règle : ja, pòkò
def etiquettes(mots):
    o, x = '', 0
    for t, l, c in mots:
        fond, enc = {'f': ('#C41627', '#FFFDF5'), 'p': ('#33260F', '#FFFDF5')}.get(c, ('#FFFDF5', '#33260F'))
        o += f'<rect x="{x+.8}" y="3.4" width="{l}" height="15" fill="#10202A" opacity=".2"/><rect x="{x}" y="2.5" width="{l}" height="15" fill="{fond}" stroke="#7A5A2A" stroke-width=".6"/><text x="{x+l/2}" y="13" text-anchor="middle" font-size="8.4" font-weight="700" fill="{enc}" style="font-family:Lora">{t}</text>'; x += l + 3
    return svg(f'-1 0 {x+1} 20', o, f'width:{x+1}mm;height:20mm;flex:none')
L6 = [([('An', 14, ''), ('ja', 14, 'f'), ('manjé', 28, '')], "J'ai déjà mangé.", 'La personne, le petit mot, le verbe.'), ([('An', 14, ''), ('pòkò', 23, 'p'), ('manjé', 28, '')], "Je n'ai pas encore mangé.", 'Un seul petit mot pour « pas encore ».')]
for a, *_ in L6: kr(' '.join(t for t, *_ in a))
P6 = [('I ja pati.', 'Il est déjà parti.'), ('I pòkò pati.', "Il n'est pas encore parti."), ('Ou ja fin ?', 'Tu as déjà fini ?'), ('Awa, an pòkò fin.', "Non, je n'ai pas encore fini.")]
EX6 = [('Le canot est déjà parti.', 'Kannòt-la ja pati.'), ("Ludo n'est pas encore arrivé.", 'Ludo pòkò rivé.'), ("Nous avons déjà bu le café.", 'Nou ja bwè kafé-la.'), ("Je n'ai pas encore mangé.", 'An pòkò manjé.')]
pages.append(rub('La règle du numéro', 'Déjà, ou pas encore ?', "J'ai mangé, il est parti : le français change d'auxiliaire. Le kréyòl glisse un mot devant le verbe.")
 + boite(12, 64, 186, 58, ''.join(f'<div style="display:flex;align-items:center;gap:7mm;margin-bottom:2mm">{etiquettes(a)}<p style="margin:0;line-height:1.24"><b style="font-size:15pt">{b}</b><br>{c}</p></div>' for a, b, c in L6), 'jaune')
 + boite(12, 131, 90, 68, '<h2>Demander, répondre</h2><table class="deux">' + ''.join(f'<tr><td>{KR(a)}</td><td>{b}</td></tr>' for a, b in P6) + '</table>', 'clair')
 + boite(108, 131, 90, 68, f"<h2>Pour s'en souvenir</h2><p>{KR('Ja')}, c'est la fin de « dé<b>jà</b> ». Il se place où vous mettiez {KR('té')} ou {KR('ka')}.</p><p>{KR('Pòkò')} contient déjà le « ne… pas » : on n'ajoute rien.</p><p style='margin:0;font-size:12pt'>Vous verrez écrit {KR('pòkò')} ou {KR('poko')} : les deux se lisent chez les auteurs guadeloupéens.</p>", 'jaune')
 + boite(12, 208, 116, 73, '<h2><span class="cr">✎</span> Dites-le en kréyòl</h2>' + ''.join(f'<p class="lig" style="margin-bottom:3mm"><span style="width:58mm;white-space:nowrap;font-size:12.4pt">{i}. {a}</span><i></i></p>' for i, (a, _) in enumerate(EX6, 1)), 'exo')
 + boite(134, 208, 64, 73, f"<h2>Lu dans le corpus</h2><p><b class='kr' style='font-size:15pt'>{cite('An té ké enmé pati douvanjou.')}</b></p><p>J'aimerais partir à l'aube.</p><p style='margin:0;font-size:11pt'>Corpus Potomitan.</p>", 'jaune'))
for _, s in EX6: kr(s)

# 7 six heures du matin : le carnet d'Albè, puis « ja » ou « pòkò »
JOU = [('4', 'Lévé, bwè kafé.', 'Se lever, boire un café.'), ('5', 'Pousé kannòt-la an dlo.', "Pousser le canot à l'eau."), ('7', 'Mété senn-la.', 'Poser la senne.'), ('9', 'Rantré, vann pwason-la.', 'Rentrer, vendre le poisson.'), ('12', 'Manjé, é dòmi !', 'Manger, et dormir !')]
EX7 = [('Albè', 'bwè kafé-la.', 'ja'), ('Yo', 'pousé kannòt-la.', 'ja'), ('Yo', 'mété senn-la.', 'pòkò'), ('Albè', 'vann pwason-la.', 'pòkò'), ('I', 'manjé.', 'pòkò')]
pages.append(rub('Dire où on en est', 'Six heures du matin', "Le même carnet, la même matinée. Mais à six heures, tout n'est pas fait.", h=60, pos='50% 62%')
 + boite(12, 82, 122, 82, '<h2>Le carnet d\'Albè</h2><table class="deux" style="font-size:14pt">' + ''.join(f'<tr><td style="width:18%"><b style="font:700 16pt/1 Lora;color:var(--acc)">{h} h</b></td><td style="width:82%">{KR(a)}<br><span style="font-size:12pt">{b}</span></td></tr>' for h, a, b in JOU) + '</table>', 'clair')
 + fenetre(140, 82, 58, 82, 'depart_peche_rare', lalin(16, 18, .34) + soley(42, 20, .36) + pelikan(27, 76, .56), '20% 60%')
 + boite(12, 174, 122, 107, f'<h2><span class="cr">✎</span> {kr("I sizè")} : ja, ou pòkò ?</h2><p>Il est six heures. Regardez le carnet, et complétez.</p>' + ''.join(f'<p style="margin:0 0 4.4mm">{i}. {KR(a)} <i style="display:inline-block;width:26mm;border-bottom:.35mm solid #4A4234">&nbsp;</i> {KR(b)}</p>' for i, (a, b, _) in enumerate(EX7, 1)), 'exo')
 + boite(140, 174, 58, 50, f"<h2>À dix heures</h2><p style='margin:0'>Recommencez à voix haute. Cette fois, {KR('Albè ja vann pwason-la')}. Et que reste-t-il à faire ?</p>", 'jaune')
 + boite(140, 233, 58, 48, f'<h2>Et vous ?</h2><p style="margin:0">Il est quelle heure ? Dites une chose que vous avez déjà faite, et une que vous n\'avez pas encore faite.</p>', 'clair', 'font-size:12.8pt'))
for a, b, m in EX7: kr(f'{a} {m} {b}')

# 8 la pêche en six gestes
vg = lambda d: svg('-44 -46 88 50', d)
mer_ = '<path d="M-60-12Q-40-18-20-12T20-12T60-12V10H-60Z" fill="#3FA6C0"/>'
ETAPES = [(KR('Pousé kannòt-la.'), 'On pousse le canot.', sable(-50, -8, 100, 14) + kannot(0, -5, .84)), (KR('Mété senn-la an dlo.'), "On met la senne à l'eau.", mer_ + kannot(-16, -14, .56) + sen(17, 2, .52)), (KR('Tann ti moman.'), 'On attend un petit moment.', '<path d="M-60-60H60V-10H-60Z" fill="#F6C98A"/>' + soley(24, -26, .4) + mer_ + kannot(-10, -8, .74)),
          (KR('Halé kòd-la ansanm.'), 'On tire la corde, ensemble.', kod(0, -2, 1.16)), (KR('Gadé : senn-la plen !'), 'Regarde : la senne est pleine !', sen(0, 0, .94, 5)), (KR('Vann pwason-la.'), 'On vend le poisson.', balans(0, 0, .82, vivanno(1, -6, .5), True, 4))]
MEL = [(KR('Halé kòd-la ansanm.'), 4), (KR('Pousé kannòt-la.'), 1), (KR('Vann pwason-la.'), 6), (KR('Mété senn-la an dlo.'), 2)]; REP8 = [sorted(n for _, n in MEL).index(n) + 1 for _, n in MEL]
pages.append(rub('La pêche en six gestes', 'Un coup de senne', "Un long filet, un canot, et beaucoup de bras. Lisez, puis cachez le français et racontez.")
 + ''.join(f'<div class="et" style="left:{13+63*(i%3)}mm;top:{64+58*(i//3)}mm;width:58mm;height:53mm"><i>{i+1}</i>{vg(d)}<p>{a}</p><small>{b}</small></div>' for i, (a, b, d) in enumerate(ETAPES))
 + boite(12, 190, 108, 91, '<h2><span class="cr">✎</span> Dans quel ordre ? De 1 à 4</h2><div class="rep4">' + ''.join(f'<p><i></i><span>{a}</span></p>' for a, _ in MEL) + f'</div><p class="lig" style="margin:3mm 0 0"><span style="width:auto">Et à midi ? {KR("Yo ka")}</span> <i></i></p>', 'exo')
 + boite(126, 190, 72, 91, f"<h2>La senne</h2><p>C'est un grand filet que l'on déploie devant la plage. Les canots l'emportent au large, puis deux équipes le tirent depuis le bord.</p><p>Elle prend des poissons qui voyagent en bancs.</p><p style='margin:0'>Aujourd'hui, il faut une autorisation pour pêcher ainsi.</p>", 'jaune', 'font-size:13pt;line-height:1.28'))

# 9-10 le jeu de l'oie, puis les règles et les réponses
D_ = dict(lalin=lalin(0, -4, 1.5), soley=soley(0, -4, 1.4), kafe=tasse(0, 34, 1.5), chapo=chapo(0, 26, 1.5), kannot=kannot(0, 22, 1.5), senn=sen(0, 38, 1.7, 4), kod=kod(-3, 28, 1.7), lank=lank(0, 40, 1.6), nas=nas(0, 36, 1.8), pelikan=pelikan(0, 46, 1.4), gonmye=gonmye(0, 48, 1.05), kado=kado(0, 40, 1.6))
CARTES = [('lalin', 'lalin', 'la lune', 'Lalin-la bèl oswa-la.'), ('soley', 'solèy', 'le soleil', 'Solèy-la ja lévé.'), ('kafe', 'kafé', 'le café', 'An pòkò bwè kafé-la.'),
          ('chapo', 'chapo', 'le chapeau', 'Mété chapo a-w !'), ('kannot', 'kannòt', 'le canot', 'Kannòt-la ja an dlo.'), ('senn', 'senn', 'la senne, le grand filet', 'Senn-la pòkò plen.'),
          ('kod', 'kòd', 'la corde', 'Halé kòd-la !'), ('lank', 'lank', "l'ancre", 'Lank-la lou.'), ('nas', 'nas', 'la nasse, le casier', 'Nas-la ja an dlo.'),
          ('pelikan', 'pélikan', 'le pélican', 'Pélikan-la ka plonjé.'), ('gonmye', 'gonmyé', 'le gommier', 'Gonmyé-la gran.'), ('kado', 'kado', 'le cadeau', 'Mi on kado ba-w.')]
from jeux import *
D = D_
DEFIS = [("Dites que le soleil n'est pas encore levé.", 'Solèy-la pòkò lévé !'), ('Demandez où est Ludo.', 'Ola Ludo ?'), ("Demandez s'ils sont prêts.", 'Zòt ja paré ?'), ('Dites que vous avez déjà bu votre café.', 'An ja bwè kafé an mwen.'), ("Faites pousser le canot à l'eau.", 'Pousé kannòt-la an dlo.'), ('Dites que le filet est plein.', 'Gadé : senn-la plen !')]
SURPRISES = [('Le vent est bon.', 'Avancez de 2'), ('Le canot est trop lourd.', 'Passez un tour'), ('Les pélicans vous guident.', 'Avancez de 3'), ("La corde s'emmêle.", 'Reculez de 2')]
pages.append(oie("Le jeu de l'oie : de la nuit au retour", CARTES, D, 'depart_peche', DEFIS, SURPRISES, 15, '30% 50%'))
pages.append(regles(CARTES, D, DEFIS, "Avancez case par case, et répondez à voix haute."))

# 11 raconter une matinée
JI = [('Douvanjou', 'Douvanjou, an lévé.', "À l'aube, je me suis levée."), ('Aprésa', 'Aprésa, an bwè on kafé.', "Ensuite, j'ai bu un café."), ('A sètè', 'A sètè, an ay travay.', 'À sept heures, je suis allée travailler.'), ('A midi', 'A midi, an manjé èvè zanmi an mwen.', "À midi, j'ai mangé avec mes amis.")]
T11 = [('lè', 'quand', 'Lè solèy-la lévé, yo ja lwen.', 'Quand le soleil se lève, ils sont déjà loin.'), ('pannan', 'pendant que', 'Pannan yo ka travay, Nina ka dòmi.', "Pendant qu'ils travaillent, Nina dort."), ('avan', 'avant', 'Bwè kafé-la avan ou pati.', 'Bois le café avant de partir.')]
pages.append(rub('Raconter une matinée', 'À vous de raconter', "Un moment, une virgule, une phrase courte : c'est tout. Le verbe, au passé, reste seul.")
 + boite(12, 64, 186, 70, '<h2>La matinée de Nina</h2><table class="deux" style="font-size:14pt">' + ''.join(f'<tr><td style="width:46%">{KR(b)}</td><td>{c}</td></tr>' for _, b, c in JI) + '</table>', 'clair')
 + boite(12, 144, 186, 48, '<h2>Trois mots pour relier</h2><table class="deux">' + ''.join(f'<tr><td style="width:14%"><b class="kr" style="font-size:16pt">{kr(a)}</b></td><td style="width:17%">{b}</td><td style="width:34%">{KR(c)}</td><td style="width:35%">{d}</td></tr>' for a, b, c, d in T11) + '</table>', 'jaune')
 + boite(12, 202, 122, 79, '<h2><span class="cr">✎</span> Votre matinée, en quatre phrases</h2><p>Celle d\'hier, ou une matinée que vous n\'avez pas oubliée.</p>' + ''.join(f'<p class="lig" style="margin-bottom:1.6mm">{KR(a + ",")} <i></i></p>' for a, *_ in JI), 'exo')
 + boite(140, 202, 58, 79, f"<h2>À deux</h2><p>L'un raconte sa matinée. L'autre l'arrête à tout moment :</p><p>{KR('Ou ja bwè kafé ?')}<br>Tu as déjà bu ton café ?</p><p style='margin:0'>Une seule réponse interdite : « oui » tout court.</p>", 'jaune'))

# 12-13 lecture
TXT = ["Douvanjou, Albè é Ludo pousé kannòt-la an dlo. Nina rété bòdlanmè.", "Yo mété senn-la. Yo tann. Lè yo halé-y, i té vid ! Pa menm on balawou.", "Ludo té ja las. « Annou rantré ! » Albè di : « Awa, nou pòkò fin. Gadé syèl-la. »",
       "On pélikan té ka volé anlè dlo-la. I plonjé ! « La i ka plonjé, ni pwason », Albè di.", "Yo ay la, é yo mété senn-la ankò. Lè yo halé-y, i té plen !", "Ludo pran on bèl pwason, é i voyé-y ba pélikan-la. « Mi kado a-w, zanmi ! »"]
GLO = [('senn', 'la senne'), ('halé', 'tirer'), ('vid', 'vide'), ('pa menm', 'même pas'), ('las', 'fatigué'), ('syèl', 'le ciel'), ('volé', 'voler'), ('anlè', 'au-dessus de'), ('plonjé', 'plonger'), ('ankò', 'encore'), ('voyé', 'lancer, envoyer'), ('kado', 'le cadeau')]
QR = [('Ola Nina rété ?', 'bòdlanmè'), ('Poukwa Ludo vlé rantré ?', 'i té ja las'), ('Ka ki ka volé anlè dlo-la ?', 'on pélikan'), ('Ka ki ni an dlo-la ?', 'pwason'), ('Ki kado Ludo ka fè ?', 'on bèl pwason')]
pages.append(rub('Lecture', 'Le cadeau de la mer', h=109, corps='<path d="M0 62Q50 58 105 62T212 61V112H0Z" fill="#2E8FB3"/><path d="M0 76Q50 71 105 76T212 74V112H0Z" fill="#3FA6C0"/>' + pelikan(172, 56, .56, 'vole', True) + '<g transform="translate(38 0)">' + coiffe(ALBE, 34, 86, .8) + coiffe(LUDO, 82, 86, .78, inv=True) + '</g>' + kannot(102, 100, 1.86) + '<path d="M0 98Q50 93 105 98T212 96V114H0Z" fill="#7CC7CF"/>', pos='50% 40%') + boite(12, 118, 118, 164, ''.join(f'<p style="font-size:17.6pt;line-height:1.38;margin-bottom:3.6mm">{kr(t)}</p>' for t in TXT), 'lect')
 + boite(136, 122, 62, 154, '<h2>Les mots nouveaux</h2><table class="voc" style="font-size:11.8pt">' + ''.join(f'<tr><td style="padding-right:2mm;white-space:nowrap">{kr(a)}</td><td>{b}</td></tr>' for a, b in GLO) + '</table>', 'clair'))
pages.append(bandeau(92, corps='<path d="M0 66Q50 61 105 66T212 64V96H0Z" fill="#3FA6C0"/>' + pelikan(150, 70, .48, 'plonje') + eclat(150, 71, .9) + vivanno(62, 80, .4) + vivanno(88, 85, .34) + ton(186, 82, .38), pos='30% 60%')
 + boite(12, 100, 186, 84, '<h2><span class="cr">✎</span> Répondez en quelques mots</h2>' + ''.join(f'<p class="lig">{i}. {KR(q)} <i></i></p>' for i, (q, _) in enumerate(QR, 1)), 'exo')
 + boite(12, 194, 110, 87, '<h2><span class="cr">✎</span> Continuez l\'histoire</h2><p>Le canot rentre. Que voit Nina ? Que dit-elle ?</p>' + ''.join(f'<p class="lig">{KR(a)} <i></i></p>' for a in ['Lè kannòt-la rivé,', 'Nina di :', 'Oswa,']), 'exo')
 + boite(130, 194, 68, 87, f"<h2>Le savoir des pêcheurs</h2><p>Un pélican qui plonge a vu du poisson. Regarder les oiseaux, c'est déjà pêcher.</p><p style='margin:0'>{KR('Gadé syèl-la avan ou mété senn-la !')}<br>Regarde le ciel avant de poser la senne !</p>", 'jaune'))
for _, r in QR: kr(r)

# 14-15 an tan lontan. Le fond vient du livre de Medhi, p. 22 à 25 (magazine/LIEUX.md) : les faits, redits avec nos mots.
AN = [('Ka yo ka pousé ?', 'Que poussent-ils ?', 'on kannòt'), ('Ka yo ni asi tèt a yo ?', "Qu'ont-ils sur la tête ?", 'on chapo'), ('Ka ki atè, douvan kannòt-la ?', "Qu'y a-t-il par terre, devant le canot ?", 'wòch é kòd'), ('Ès kannòt-la ja an lanmè ?', 'Le canot est-il déjà en mer ?', 'awa, i pòkò pati')]
for *_, r in AN: kr(r)
F_, G_ = 'font-size:13.6pt;line-height:1.3', 'font-size:14.6pt;line-height:1.32'
pages.append(rub('An tan lontan', 'Les pêcheurs de Pointe-Noire', "Une plage de galets, un morne au loin, un canot trop lourd pour un seul homme. Alors on pousse à plusieurs.")
 + photo('depart-peche-large', 12, 62, 122, 95.9, '« Pointe-Noire (Guadeloupe). Départ pour la Pêche ».')
 + boite(140, 66, 58, 92, "<h2>Regardez bien</h2><p>Les pantalons sont retroussés, les pieds nus sur les galets. Un homme est déjà monté dans le canot.</p><p>Au premier plan, une longue corde. Au fond à gauche, des curieux regardent.</p><p style='margin:0'>Le timbre est à l'envers. Quelqu'un était pressé, peut-être.</p>", 'jaune', F_)
 + boite(12, 180, 90, 97, "<h2>La vie en ce temps-là</h2><p>Pousser, tirer, pousser encore : mettre le canot à l'eau est l'affaire de tous. Beaucoup de bras, cela veut dire un travail dur, et un gain à partager entre beaucoup de monde.</p><p style='margin:0'>On part au petit matin, sans savoir ce que la mer donnera. L'important, c'est de revenir.</p>", 'clair', G_)
 + photo('coup-de-senne', 108, 176, 90, 55.3, '« Guadeloupe. Pointe-Noire. Un coup de Senne ».')
 + boite(108, 246, 90, 31, "<p style='margin:0'>Pointe-Noire encore, un autre jour. Les canots sont au large, et les hommes du bord ramènent le filet.</p>", 'jaune', 'font-size:12.6pt;line-height:1.28'))
pages.append('<i data-titre="Les pêcheurs de Pointe-Noire, la suite" hidden=""></i>' + photo('raccommodage', 12, 16, 90, 52.6, '« Pointe-Noire. Raccommodage des Filets de Pêche ».') + photo('nasses', 108, 16, 90, 50.9, '« Guadeloupe. Pêcheurs confectionnant leurs Nasses ».')
 + boite(12, 88, 90, 74, "<h2>Mille soins pour un filet</h2><p>Au retour, le travail continue. Assis sur les galets, les hommes recousent les mailles, une à une.</p><p style='margin:0'>Le filet est étalé par terre, ou suspendu à un arbre. Un trou oublié, et le poisson s'en va.</p>", 'clair', G_)
 + boite(108, 88, 90, 74, f"<h2>La nasse, un piège tressé</h2><p>Quelques bois, des lianes sèches, des doigts agiles : le savoir passe de l'un à l'autre, sans livre.</p><p style='margin:0'>Posée au fond de l'eau, on ne la voit presque plus. Le poisson entre, et finit au {KR('koubouyon')} ou au {KR('blaf')}.</p>", 'jaune', G_)
 + boite(12, 172, 186, 90, '<h2><span class="cr">✎</span> Regardez la grande photo, et répondez</h2><p>Deux ou trois mots suffisent, en kréyòl.</p>' + reponses([(a, b) for a, b, _ in AN]) + f'<p style="margin:3mm 0 0">Et aujourd\'hui ? Demandez à un ancien : {KR("Ès ou ja ay an lanmè ?")} Es-tu déjà allé en mer ?</p>', 'exo', 'font-size:13.4pt;line-height:1.3')
 + '<div class="b" style="left:12mm;top:266mm;width:186mm;font-size:10.4pt;line-height:1.25;color:#4A4234"><b>Solutions :</b> ' + ' '.join(f'{i}. {r[0].upper() + r[1:]}.' for i, (*_, r) in enumerate(AN, 1)) + '</div>'
 + '<div class="b" style="left:12mm;top:277mm;width:112mm;font-size:7.6pt;line-height:1.25;color:#4A4234">Photos : cartes postales anciennes de Guadeloupe, pages 23 et 25 du livre. D\'après « Scènes des Antilles antan lontan », HC Éditions, 2009.</div>')

# 16 la plante du mois. Chaque fait a sa source dans LIEUX.md.
GO = [('gonmyé', 'le gommier'), ('pyébwa', "l'arbre"), ('gran', 'grand'), ('bwa', 'le bois'), ('koupé', 'couper'), ('difé', 'le feu'), ('wòch', 'la pierre')]
KG = [("Combien de troncs pour un canot d'autrefois ?", 'un seul'), ('Quelle est la couleur de sa résine ?', 'blanche')]
pages.append(rub('La plante du mois', "Gonmyé, l'arbre à canots", "Avant de flotter, le canot a poussé. Très droit, très haut, au fond de la forêt.", h=44, pos='50% 40%')
 + fenetre(12, 66, 186, 72, 'sofaia', '<path d="M0 0H186V72H0Z" fill="#FFF6E0" opacity=".34"/><path d="M-2 60Q46 55 93 59T188 58V74H-2Z" fill="#5BA349"/>' + gonmye(26, 66, .56) + gonmye(52, 68, .64) + _g(pose('M-34-10C-20-6 18-6 38-14C35-4 28 0 22 2H-24C-30-1-33-5-34-10Z', '#A9713A') + plat('M-34-10C-20-6 18-6 38-14L36-9.6C18-2-20-2-33-6Z', '#7A4E26'), 128, 65, 1.1) + ''.join(fil(f'M{a} 68l4-2', '#E3B871', 1.2) for a in (92, 99, 164, 171)), '50% 20%')
 + etq('gonmyé', "l'arbre", 78, 122, 26) + etq('kannòt', "un seul tronc", 124, 99, 32)
 + boite(12, 148, 116, 64, """<h2>Un seul tronc</h2><p>Le gommier blanc monte jusqu'à 35 mètres. Son tronc est droit, et peut dépasser un mètre de large : tout un canot tient dedans.</p><p>Les peuples amérindiens le savaient. Ils brûlaient l'arbre au pied pour l'abattre, puis le creusaient à la hache de pierre.</p><p style="margin:0">Le bateau a gardé le nom de l'arbre : on l'appelle aussi un « gommier ».</p>""", 'clair', 'font-size:12.6pt;line-height:1.26')
 + boite(134, 148, 64, 64, '<h2>Les mots</h2><table class="voc">' + ''.join(f'<tr><td>{kr(a)}</td><td>{b}</td></tr>' for a, b in GO) + '</table>', 'jaune vserre', 'font-size:11.4pt')
 + boite(12, 219, 90, 32, """<h2>D'où vient son nom ?</h2><p style="margin:0">De sa résine blanche, la « gomme ». En Guadeloupe, il pousse dans les forêts humides de la Basse-Terre.</p>""", 'jaune', 'font-size:12.2pt;line-height:1.26')
 + boite(108, 219, 90, 32, f"""<h2>La date du mois</h2><p style="margin:0"><b style="font:700 14pt/1.1 Lora;color:var(--acc)">22 avril.</b> Le Jour de la Terre. Allez saluer un grand {KR('pyébwa')}, et demandez-vous ce qu'il aurait pu devenir.</p>""", 'clair', 'font-size:12.2pt;line-height:1.26')
 + boite(12, 257, 186, 24, '<h2><span class="cr">✎</span> Avez-vous bien lu ?</h2><div class="duo2" style="row-gap:0;grid-template-columns:1.2fr 1fr">' + ''.join(f'<p class="lig" style="margin:0;font-size:11.6pt;flex-wrap:nowrap"><span style="width:auto;white-space:nowrap">{i}. {a}</span><i></i></p>' for i, (a, _) in enumerate(KG, 1)) + '</div>', 'exo', 'padding-top:5mm;padding-bottom:1.6mm'))

# 17 l'animal du mois. Pas d'yeux sur l'animal (règle du propriétaire).
PE = [('pélikan', 'le pélican'), ('zwazo', "l'oiseau"), ('bèk', 'le bec'), ('zèl', "l'aile"), ('volé', 'voler'), ('plonjé', 'plonger'), ('nich', 'le nid')]
FVF = [('Il pêche en plongeant.', True), ('Sa poche lui sert à dormir.', False), ('Une commune porte son nom.', True), ('Sa grande colonie du Gosier va bien.', False)]
pages.append(rub("L'animal du mois", 'Pélikan, le grand gosier', "Il monte, il hésite, il tombe comme une pierre. Et il remonte avec son déjeuner.", h=44, pos='50% 50%').replace('@D@', 'ilet_gosier')
 + fenetre(12, 66, 186, 72, 'ilet_gosier', '<path d="M0 0H186V72H0Z" fill="#FFF6E0" opacity=".2"/><path d="M-2 55Q46 50 93 55T188 53V74H-2Z" fill="#3FA6C0"/>' + pelikan(44, 30, .72, 'vole') + pelikan(106, 60, .46, 'plonje') + eclat(106, 60, .7) + pose('M157 50H163V72H157Z', '#8E6A44') + pelikan(160, 50, .6, 'pose', True), '50% 60%')
 + etq('pélikan-la ka plonjé', 'le pélican plonge', 50, 122, 50)
 + boite(12, 148, 116, 66, f"""<h2>Une épuisette au bout du bec</h2><p>Le pélican brun survole la mer, à dix ou vingt mètres de haut. Un poisson brille ? Il plie les ailes et plonge droit dessus. Sa poche se remplit d'eau et de poisson. Il recrache l'eau, et avale.</p><p>On l'appelle aussi {KR('gran-gozyé')}, le grand gosier : la ville du <b>Gosier</b> lui doit son nom.</p><p style="margin:0">Plus de cent couples nichaient sur ses falaises. Depuis 2020, la colonie est abandonnée.</p>""", 'clair', 'font-size:12.4pt;line-height:1.26')
 + boite(134, 148, 64, 66, '<h2>Les mots du pélican</h2><table class="voc">' + ''.join(f'<tr><td>{kr(a)}</td><td>{b}</td></tr>' for a, b in PE) + '</table>', 'jaune vserre', 'font-size:11.6pt')
 + boite(12, 221, 186, 23, f"""<h2>Le bon geste</h2><p style="margin:0">Il niche ? On passe au large, sans bruit et sans drone. {KR('Lésé pélikan-la dòmi !')} Laissez dormir le pélican !</p>""", 'jaune', 'font-size:12.6pt;line-height:1.26')
 + boite(12, 251, 186, 30, '<h2><span class="cr">✎</span> Vrai (V) ou faux (F) ?</h2><div class="duo2" style="row-gap:0;column-gap:5mm">' + ''.join(f'<p class="lig" style="margin:0;font-size:11.8pt;flex-wrap:nowrap;min-height:7.6mm;line-height:1.15"><span style="width:auto;flex:1">{i}. {q}</span><i style="flex:0 0 8mm"></i></p>' for i, (q, _) in enumerate(FVF, 1)) + '</div>', 'exo', 'padding-top:5mm;padding-bottom:1.6mm'))

# 12 (encart) et 18 : le poisson volant, et la dissidence. Sources dans LIEUX.md.
import memoire; memoire.brancher()
from memoire import houle, exocet, canot_de_nuit
pages[11] += memoire.saviez(12, 242, 118, 40, 38, '#BFE0E6', '<path d="M-2 31Q8 28 19 31T40 31V42H-2Z" fill="#2E8FB3"/><path d="M-2 36Q8 33 19 36T40 36V42H-2Z" fill="#3FA6C0"/>' + exocet(20, 19, .54, -14),
    f'<p>Poursuivi, le <b>poisson volant</b> jaillit de l\'eau et plane sur ses nageoires, parfois sur plus de cinquante mètres.</p><p style="margin:0">{KR("Pwason-la ka volé !")}<br>Le poisson vole !</p>', '12pt')
DIS = [("Le canot est déjà à l'eau.", 'Kannòt-la ja an dlo.'), ('Nous sommes déjà partis.', 'Nou ja pati.'), ('Ils ne sont pas encore là.', 'Yo pòkò la.')]
for _, r in DIS: kr(r)
pages.append(memoire.page('Partir, une nuit sans lune', "Certaines nuits, dans les années 1940, les canots n'allaient pas pêcher.",
    ('les_saintes_nuit', '<path d="M-2-2H190V82H-2Z" fill="#141F42"/><path d="M-2 20Q30 12 62 19T124 16T190 21V82H-2Z" fill="#1C2B55"/>' + ''.join(f'<circle cx="{a}" cy="{b}" r="{r}" fill="#F6EBC4"/>' for a, b, r in ((14, 10, .5), (31, 22, .4), (47, 7, .6), (66, 15, .4), (83, 5, .5), (99, 21, .5), (118, 9, .6), (134, 18, .4), (151, 6, .5), (169, 14, .6), (180, 25, .4), (24, 31, .4), (109, 30, .4))) + '<path d="M92 46Q108 34 118 36Q128 22 140 27Q150 20 160 31Q172 32 192 46Z" fill="#0E1730"/>' + houle(46, '#1B3A5E') + houle(56, '#16304F') + canot_de_nuit(72, 68, 1.12) + houle(74, '#0F243D')),
    [('kannòt', 'le canot', 158, 124, 28), ('lòt bò', "l'autre côté", 150, 71, 34)],
    ('La dissidence', "<p>1940. La France est battue. En Guadeloupe, le gouverneur Sorin suit le maréchal Pétain. Des jeunes refusent.</p><p>Entre Bananier et Trois-Rivières, des pêcheurs les prennent à bord, la nuit. Cap sur la <b>Dominique</b>, île anglaise : de là, on rejoint la France libre. Le courant est fort, la marine patrouille, et beaucoup ne savent pas nager.</p><p style='margin:0'>Avec la Martinique, on compte de 4 000 à 5 000 départs jusqu'en 1943.</p>"),
    [('lannuit', 'la nuit'), ('lalin', 'la lune'), ('lanmè', 'la mer'), ('kaché', 'cacher'), ('pati', 'partir'), ('rivé', 'arriver'), ('lwen', 'loin')],
    ('Se souvenir', "<p>On les appelle les <b>dissidents</b>. Longtemps, on a peu parlé d'eux. À Trois-Rivières, au bord de la mer, un monument rappelle leur départ.</p><p style='margin:0'>Et chez vous, quelqu'un est-il parti ? Demandez aux anciens.</p>"),
    ('Déjà, ou pas encore ?', ''.join(f'<p class="lig" style="margin:0;font-size:12pt;min-height:9.6mm;flex-wrap:nowrap"><span style="width:auto;white-space:nowrap">{i}. {a}</span><i></i></p>' for i, (a, _) in enumerate(DIS, 1)) + '<p style="margin:1.6mm 0 0;font-size:10.8pt">' + KR("ja") + ' ou ' + KR("pòkò") + ', page 6. « Nous » : ' + KR("nou") + ' ; « ils » : ' + KR("yo") + '.</p>'),
    ' '.join(f'{i}. {r}' for i, (_, r) in enumerate(DIS, 1)), corps='12.1pt'))

# 19 mots croisés
DEF = dict(KANNÒT='On le pousse à plusieurs', PÉLIKAN='Il pêche avec son bec', SENN='Le grand filet', KÒD='On la tire ensemble', LANK='Elle retient le bateau', SOLÈY='Il se lève après les pêcheurs', KAFÉ="Albè l'a déjà bu", CHAPO='Tous en portent, page 14', KADO='Le mot de la carte, page 20', DOUVANJOU="L'aube", GONMYÉ="L'arbre à canots")
for w in DEF: kr(w.lower())
GX, PX_, LX, HX = croise(DEF); num = numeros(PX_); assert len(PX_) == len(DEF) == 11, len(PX_)
VF_ = lambda l: num_l('V' if v else 'F' for _, v in l)
KW = KG
sol_ = S('Page 3', num_l(r for *_, r in QA3)) + S('Page 5', num_l(REPQ)) + S('Page 6', num_l(s for _, s in EX6)) + S('Page 7', num_l(m for *_, m in EX7)) + S('Page 8', 'De haut en bas : ' + ' · '.join(map(str, REP8)) + f'. À midi : {kr("yo ka manjé, é yo ka dòmi")}.') + S('Page 13', num_l(b for _, b in QR))
EC = min(9.6, 94 / LX, 88 / HX); L2 = min(56, 60*LX/HX)
pages.append(rub('Mots croisés', 'Onze mots du numéro', f'Sans {KR("-la")}, et avec les accents.')
 + boite(12, 60, 100, 100, svg(f'-.5 -.5 {LX*10+1} {HX*10+1}', grille_croisee(GX, num), f'width:{LX*EC:.1f}mm;height:{HX*EC:.1f}mm;margin:0 auto'), 'cx')
 + boite(118, 62, 80, 98, '<h3>Horizontalement</h3>' + definitions(DEF, PX_, num, 'h') + '<h3 style="margin-top:3mm">Verticalement</h3>' + definitions(DEF, PX_, num, 'v'), 'clair df dfp', 'font-size:12.4pt')
 + boite(12, 171, 186, 110, '<h2>Les solutions</h2><div class="solp"><div>' + sol_ + '</div><div>' + S('Page 16', num_l(l for _, l in KW)) + S('Page 17', VF_(FVF))
  + '<h3>Page 19, à l\'envers</h3>' + svg(f'-.5 -.5 {LX*10+1} {HX*10+1}', grille_croisee(GX, num, True), f'width:{L2:.1f}mm;height:{L2*HX/LX:.1f}mm;transform:rotate(180deg)') + '</div></div>', 'jaune deux'))

# 20 la carte
carte_du_numero('kado', 'chassecroise', 2)
pages.append(rub('La carte du numéro', 'Kado, à Pointe-Noire', h=100, pos='0% 100%').replace('@D@', 'depart_peche_rare')
 + carte_lue('kado', 138, 38, 48, ('force', 'scene', 'nom', 'jeu', 'etoiles'))
 + legende(113, [('Le nombre : 4', 'Ses quatre lettres.'), ('La scène', 'Le départ, à la fin du jour.'), ('Le mot', KR('kado')), ('Le jeu', 'Mo an plas.'), ('Trois étoiles', 'Rare.')], '10.4pt')
 + boite(12, 133, 122, 72, """<h2>La carte postale, devenue carte</h2><p>Reconnaissez-vous la plage ? C'est la photo de la page 14, redessinée en papier découpé : le morne, les galets, la corde, et le canot que l'on pousse.</p><p>Pointe-Noire est sur la côte ouest de la Basse-Terre, la Côte-sous-le-Vent. Son nom viendrait de ses roches volcaniques, sombres au bord de l'eau.</p><p style="margin:0">Le papier jauni et le cachet de la poste annoncent la série « An tan lontan ».</p>""", 'clair', 'font-size:12.4pt')
 + boite(140, 133, 58, 72, '<h2>À compter</h2>' + reperes_lieu([('7 pêcheurs', 'Trois poussent, quatre sont déjà dans le canot.'), ('5 centimes', "Le prix du timbre collé sur la carte postale.")], 'var(--acc)'), 'jaune')
 + boite(12, 214, 106, 30, f'<h2>À retenir</h2><p style="margin:0">{KR("An pòkò ouvè kado an mwen.")}<br>Je n\'ai pas encore ouvert mon cadeau.</p>', 'jaune', 'font-size:13pt;line-height:1.3')
 + boite(124, 214, 74, 30, "<h2>Où la gagner</h2><p style='margin:0'>Dans l'application, onglet <b>Jé</b>, puis <b>Mo an plas</b>, niveau Normal.</p>", 'clair', 'font-size:11.8pt;line-height:1.25')
 + boite(12, 252, 186, 29, f'<h2><span class="cr">✎</span> Et vous, ce mois-ci ?</h2><p class="lig" style="margin:0">{KR("An ja")} <i></i></p><p class="lig" style="margin:0">{KR("An pòkò")} <i></i></p>', 'exo'))

# 22 l'application : touches comptées par clavier.js
PHRASE = 'Kannòt-la ja pati !'
import agenda; agenda.brancher()
pages.append(agenda.page('a2-n05'))
pages.append(promo('a2-n05', 'depart_peche_haut_rare', 'Trop tard, Ludo !<br>Écrivez-le.', 'Le clavier connaît les mots du kréyòl, et vous souffle la suite.',
    'Ludo', svg('-16.5 -60 34 34', pp(LUDO, 0, 0, 1)), f'<p class="kr">{kr("Zòt ja pati ?")}</p>', kr('Kannòt-la ja') + ' <u>pat</u>',
    f'<p>Ludo s\'est réveillé en retard. Répondez-lui :</p><p>{KR(PHRASE)}</p><ol><li>Tapez les premières lettres.</li><li>Touchez le mot dès qu\'il apparaît.</li><li>Recommencez avec {KR("pòkò")}.</li></ol>', 14, PHRASE,
    '<p><b>Le mois prochain :</b> la case d\'autrefois</p><p>famibelle.github.io/KreyolKeyb</p>', pos='0% 100%'))

SUITE = [('', ''), ('', ''), ('grande_anse_nuit', 'Inviter'), ('les_saintes_rare', 'Lire'), ('', 'Répondre'), ('petite_terre', 'Comprendre'), ('depart_peche', 'Situer'), ('grande_anse', 'Pêcher'), ('', 'Jouer'), ('', 'Réviser'),
         ('les_saintes', 'Raconter'), ('ilet_gosier', 'Lire'), ('ilet_gosier', 'Écrire'), ('depart_peche', 'Regarder'), ('', 'Répondre'), ('sofaia', 'Planter'), ('ilet_gosier', 'Observer'), ('desirade', 'Jouer'), ('depart_peche_rare', 'Découvrir'), ('', 'Sortir'), ('', '')]
SUITE.insert(17, ('les_saintes_nuit', 'Se souvenir'))
ecrire(ICI, pages, 'Klavyé Kréyòl A2, n° 5', SUITE, 'a2', range(1, 23))
