#!/usr/bin/env python3
"""Numéro 4 du magazine pour adultes qui discutent (B1), l'ananas en boîte : écrit index.html (20 pages A4).

    python3 magazine/fabriquer.py b1-n04

Deux sortes de kréyòl : les phrases relevées dans le corpus, au mot près et signées (cite()), et les phrases
du magazine (kr()), dont chaque mot est attesté. Les solutions sortent des mêmes données que les exercices.
"""
import sys
from pathlib import Path
ICI = Path(__file__).resolve().parent
sys.path.insert(0, str(ICI.parent))
from adultes import *
from zannanna import *
from kako import panier
from nature import herbe
from antan import double, reponses
pages = []
SUJETS.update({'Six phrases sur le travail': ('livre', '#C9853A', 23), 'Raconte-moi son métier': ('bulle', '#C41627', 25), "On le fait, c'est fait": ('loupe', '#0E5C73', 25), 'Ils, on, ou déjà fait ?': ('crayon', '#E8A02E', 25), 'Du champ à la boîte': ('kannari', '#5A4A42', 25),
               'Dire ce qui ne va pas': ('cafe', '#C41627', 25), 'Et si on changeait tout ?': ('bulle', '#C41627', 25), 'Racontez un travail': ('crayon', '#E8A02E', 25), 'Onze mots du numéro': ('crayon', '#E8A02E', 25)})
RUP = 'Sonny Rupaire'
def ph(p, fr): return f'{KR(p)}<small>{fr}</small>'
Q = lambda p: f'<b class="kr">{cite(p)}</b>'
def table(x, y, l, h=22): return f'<path d="M{x} {y}H{x+l}V{y+4}H{x}Z" fill="#C98F45"/><path d="M{x} {y+4}H{x+l}V{y+h}H{x}Z" fill="#8E5E30"/><path d="M{x} {y+4}H{x+l}V{y+6.4}H{x}Z" fill="#10202A" opacity=".25"/>'

# 1 couverture : le fruit et la boîte
pages.append(couverture(('#F4C64F', '#7A1230', '#2A1C10'), 'Niveau B1', 'Le magazine pour discuter en kréyòl guadeloupéen', 'N° 4 · Mensuel · Gratuit', "L'ananas en boîte", ['Expliquer un travail, étape par étape', 'Dire « on », et dire « c\'est fait »', 'Lecture : quarante-cinq ans'], 'marche_trois_rivieres_haut_peu_commun', 74,
    '<ellipse cx="104" cy="284" rx="88" ry="8" fill="#10202A" opacity=".4" filter="url(#uflou)"/>' + fruit(66, 284, 2.7) + bwet(146, 286, 2.7, True, True) + rondelle(104, 280, .95, .5)))

# 2 édito et sommaire
SOM = [(3, 'Ils travaillent', 'Six phrases sur le travail'), (4, 'Pour ou contre', 'La machine ou la main ?'), (5, 'À deux voix', 'Raconte-moi son métier'), (6, 'La règle du numéro', "On le fait, c'est fait"), (7, 'À vous de trier', 'Ils, on, ou déjà fait ?'), (8, 'Expliquer', 'Du champ à la boîte'), (9, 'Le bon ton', 'Dire ce qui ne va pas'),
       (10, 'Lecture', 'Quarante-cinq ans'), (12, 'Imaginer', 'Et si on changeait tout ?'), (13, "À vous d'écrire", 'Racontez un travail'), (14, 'An tan lontan', "L'usine d'ananas de Pointe-à-Pitre"), (16, 'La plante du mois', "Zannanna, l'ananas"), (17, "L'animal du mois", 'Foufou, le colibri'),
       (18, 'Mémoire du pays', 'Cinq ans, disait le contrat'), (19, 'Mots croisés et solutions', 'Onze mots du numéro'), (20, 'La carte du numéro', 'Zannanna, aux Saintes'), (21, 'À ne pas rater', 'Le calendrier de mars'), (22, 'Notre application', 'Le défi du mois')]
for w in ('Zannanna', 'Foufou'): kr(w)
pages.append('<div class="colonne">' + decor('marche_trois_rivieres_peu_commun', 'width:100%;height:100%;display:block', '20% 100%') + svg('0 0 70 297', pp(TITIN, 35, 293, 1.05), 'position:absolute;inset:0;width:70mm;height:297mm') + '</div>' + boite(76, 16, 122, 52, f'<div class="moien">{kr("Ka yo ka fè ?")}</div><p class="gd">« Que fait-on ? » On ouvre une boîte d\'ananas, et l\'on oublie les mains qui l\'ont remplie. Ce mois-ci, vous expliquez un travail, vous en discutez, et vous rencontrez celles qui le faisaient, debout, à Pointe-à-Pitre.</p>')
 + boite(76, 68, 122, 157, ''.join(f'<div class="som"><b><span>{p}</span></b><div><strong>{t}</strong><span>{s}</span></div></div>' for p, t, s in SOM), 'serre quinze')
 + boite(10, 18, 52, 92, "<h2>Vous saurez</h2><ul><li>expliquer un travail</li><li>dire « on »</li><li>dire « c'est fait »</li><li>signaler un problème</li><li>imaginer mieux</li></ul>", 'clair')
 + boite(10, 118, 52, 100, "<h2>Mode d'emploi</h2><p><b class='kc'>En rouge</b>, le kréyòl. Quand une phrase est signée, elle est reprise au mot près.</p><p>Lisez d'abord sans la traduction.</p><p>Le crayon <span class='cr'>✎</span> signale un exercice. Solutions page 19, ou au bas de la page.</p>", 'clair')
 + mentions(226, 56, SOURCES + ' Citations : Sonny Rupaire, « Somanbil », dans « Gran parad ti kou baton », Parabole, 1971.', 'Lora et Source Sans 3', 76, 122, 'oursclair'))

# 3 six phrases de Rupaire
SIX = [('Ki travay a-w alè ?', 'Quel est ton travail, maintenant ?'), ('Noutout sé ouvriyé.', 'Nous sommes tous des ouvriers.'), ("I pa ka travay touléjou èvè dé men a'y", 'Il ne travaille pas tous les jours de ses deux mains.'), ('nou ka fè lajan sòti adan tè-la avè swé an nou', "Nous faisons sortir l'argent de la terre avec notre sueur."), ('Sé asi fòs a pongnèt an nou péyi-la ka viv.', "C'est de la force de nos poignets que vit le pays."), ('Touléjou tini plis moun pa ka touvé travay.', 'Chaque jour, plus de gens ne trouvent pas de travail.')]
MOTSF = [('on travay', 'un travail'), ('on ouvriyé', 'un ouvrier'), ('on patwon', 'un patron'), ('lajan', "l'argent"), ('swé', 'la sueur'), ('touléjou', 'tous les jours')]
DUR = [('Une question', 1), ('Pas un manuel', 3), ('Le chômage', 6)]
pages.append(rub('Ils travaillent', 'Six phrases sur le travail', "Une pièce de théâtre parle de ceux qui travaillent la terre. Écoutez-les, avant de parler du vôtre.")
 + boite(12, 62, 120, 158, ''.join(f'<div class="ep" style="margin-bottom:9.6mm"><b>{i}</b><div><b class="kr">{(cite(p)[0].upper() + cite(p)[1:]).rstrip(".") + ("" if "?" in p else ".")}</b><small>{f}</small></div></div>' for i, (p, f) in enumerate(SIX, 1)) + '<p class="src">Sonny Rupaire, « Somanbil », pièce de théâtre, 1971.</p>')
 + boite(140, 66, 58, 84, '<h2>Les mots clés</h2><table class="voc un">' + ''.join(f'<tr><td><b class="kr">{kr(a)}</b><small>{b}</small></td></tr>' for a, b in MOTSF) + '</table>', 'jaune')
 + boite(140, 160, 58, 60, f"<h2>À qui parle-t-on ?</h2><p>{KR('A-w')} : à toi. Pour plusieurs personnes, {KR('a zòt')}.</p><p style='margin:0'>{KR('Ki travay a zòt ?')}<br>Quel est votre travail ?</p>", 'clair')
 + boite(12, 230, 186, 51, '<h2><span class="cr">✎</span> Quelle phrase ? Écrivez son numéro</h2><div class="reg3">' + ''.join(f'<p class="lig">{a} : <i></i></p>' for a, _ in DUR) + f'</div><p class="lig" style="margin:0">Et vous ? {KR("Travay an mwen, sé")} <i></i></p>', 'exo'))

# 4 pour ou contre
POUR = [('Machin-la ka travay pli vit.', 'La machine travaille plus vite.'), ('Do a moun pa ka fè-yo mal.', "Les gens n'ont pas mal au dos."), ('Sa ka kouté mwens lajan.', "Cela coûte moins d'argent."), ('Kouto danjéré pou dwèt.', 'Un couteau, c\'est dangereux pour les doigts.')]
CONTRE = [('Machin-la ka pran travay a moun.', 'La machine prend le travail des gens.'), ('Lanmen ka vwè sa machin pa ka vwè.', 'La main voit ce que la machine ne voit pas.'), ('Lè i pété, pon moun pa ka travay.', 'Quand elle casse, personne ne travaille.'), ('Nou ka palé, nou ka ri ansanm.', 'On parle, on rit ensemble.')]
AVIS = [('Sa ka dépann di travay-la.', 'Cela dépend du travail.'), ('Annou pran toulédé !', 'Prenons les deux !'), ('Ka ou ka pito ?', 'Que préfères-tu ?')]
col = lambda x, t, l, cls: boite(x, 118, 90, 90, f'<h2>{t}</h2>' + ''.join(f'<p>{ph(a, b)}</p>' for a, b in l), 'avis ' + cls)
pages.append(rub('Pour ou contre', 'La machine ou la main ?', "Man Titin épluche l'ananas au couteau. Nina a vu une machine.", h=97, pos='50% 100%',
      corps=pp(NINA, 26, 106, .92) + pp(LUDO, 188, 106, .9, inv=True) + pp(TITIN, 156, 106, .86, inv=True, geste='parler'))
 + bulle(ph('Machin-la ka kalé-y pou vou !', "La machine l'épluche pour toi !"), 'left:56mm;top:40mm;max-width:62mm', ('g', 10, 'bas', .75))
 + bulle(ph('Awa ! An pito kouto an mwen.', 'Non ! Je préfère mon couteau.'), 'left:78mm;top:66mm;width:56mm', ('d', 8, 'bas', .75))
 + col(12, 'Pour la machine', POUR, 'pour') + col(108, 'Pour la main', CONTRE, 'contre')
 + boite(12, 218, 90, 63, '<h2>Et entre les deux ?</h2>' + ''.join(f'<p>{ph(a, b)}</p>' for a, b in AVIS), 'jaune avis')
 + boite(108, 218, 90, 63, "<h2>Jouez à deux</h2><p>Choisissez un métier : coiffeuse, caissier, pêcheur, institutrice. L'un défend la machine, l'autre la main.</p><p style='margin:0'>Au bout de deux minutes, échangez les camps. C'est souvent là que l'on trouve ses meilleurs arguments.</p>", 'clair', 'font-size:12.6pt;line-height:1.27'))

# 5 à deux voix : faire raconter un métier
ENT = [('g', 'Titin, ki travay gran manman a-w té ka fè ?', 'Titin, quel travail faisait ta grand-mère ?'), ('d', 'I té ka travay an lizin a zannanna, Lapwent.', "Elle travaillait à l'usine d'ananas, à Pointe-à-Pitre."),
       ('g', 'Ka yo té ka fè la ?', 'Que faisait-on, là-bas ?'), ('d', 'Yo té ka kalé zannanna, é mété-y an bwèt.', "On épluchait l'ananas, et on le mettait en boîte."),
       ('g', 'É li, ola i té yé ?', 'Et elle, où était-elle ?'), ('d', 'Doubout douvan on tab, tout lajouné.', 'Debout devant une table, toute la journée.'), ('g', 'Mésyé ! Travay-la té rèd !', 'Mon Dieu ! Le travail était dur !')]
QENT = [('Ki travay ou té ka fè ?', 'Quel travail faisiez-vous ?'), ('Ola ?', 'Où ?'), ('A ki lè ou té ka lévé ?', 'À quelle heure vous leviez-vous ?'), ('Ka ou té enmé ?', "Qu'est-ce que vous aimiez ?")]
for a, _ in QENT: kr(a)
pages.append(rub('À deux voix', 'Raconte-moi son métier', 'Nina interroge Man Titin. Lisez, puis échangez les rôles.')
 + boite(12, 60, 186, 142, ''.join(f'<p class="{q}">{kr(a)}<small>{b}</small></p>' for q, a, b in ENT), 'sms')
 + boite(12, 212, 124, 69, '<h2><span class="cr">✎</span> Interrogez un ancien, et notez</h2>' + ''.join(f'<p class="lig" style="margin:0 0 1.2mm;flex-wrap:nowrap"><span style="width:62mm;flex:none">{KR(a)}<br><small>{b}</small></span> <i></i></p>' for a, b in QENT), 'exo', 'font-size:12pt;line-height:1.16')
 + boite(142, 212, 56, 69, f"<h2>Le secret de Nina</h2><p>Des questions courtes, une à la fois. Et surtout, elle écoute.</p><p style='margin:0'>{ph('Rakonté-mwen !', 'Raconte-moi !')}</p>", 'jaune avis'))

# 6 la règle : yo ka…, et le résultat sans « être »
vb = lambda t: re.sub(r'\b([Yy]o)\b', r'<span class="vb">\1</span>', t)
REGLE = [(vb(kr('Yo ka kalé zannanna-la.')), "On épluche l'ananas. Le travail est en cours."), (kr('Zannanna-la kalé.').replace('kalé', '<span class="vb">kalé</span>'), "L'ananas est épluché. Le travail est fait.")]
CIT = [(vb(cite('Yo ranvwayé-mwen poubon.')), "On m'a renvoyé pour de bon."), (cite('Pyès-lasa fèt dèpi lanné 1968.').replace('fèt', '<span class="vb">fèt</span>'), 'Cette pièce est faite depuis 1968.')]
EXO = [('Yo fèmé bwèt-la.', 'Bwèt-la fèmé.', 'La boîte est fermée.'), ('Yo planté jaden-la.', 'Jaden-la planté.', 'Le jardin est planté.'), ('Yo vann sé zannanna-la.', 'Sé zannanna-la vann.', 'Les ananas sont vendus.'), ('Yo kuit diri-la.', 'Diri-la kuit.', 'Le riz est cuit.')]
for a, b, _ in EXO: kr(a); kr(b)
pages.append(rub('La règle du numéro', "On le fait, c'est fait", f"Pour expliquer un travail, il suffit de deux tournures. L'une commence par {KR('yo')}. L'autre se passe d'« être ».")
 + boite(12, 62, 186, 64, ''.join(f'<div><p class="kr">{a}</p><small>{f}</small></div>' for a, f in REGLE) + ''.join(f'<div><p class="kr">{a}</p><small>{f}</small><small class="sig">{RUP}</small></div>' for a, f in CIT), 'quatre petit')
 + boite(12, 136, 58, 145, f"<h2>Trois repères</h2><p><b>{KR('Yo')} veut dire « ils ».</b> Il veut dire « on », quand on ne sait pas qui, ou que cela importe peu.</p><p><b>Rien entre la chose et le verbe.</b> {KR('Bwèt-la fèmé')} : la boîte est fermée. Pour dire « déjà », {KR('ja')} : {KR('I ja fèmé.')}</p><p style='margin:0'><b>« Par » ne se dit pas.</b> Qui l'a fait ? Mettez la personne devant : {KR('Sé Nina ki kalé-y.')} C'est Nina qui l'a épluché.</p>", 'jaune')
 + boite(76, 136, 122, 124, "<h2><span class=\"cr\">✎</span> Le travail est fini : dites-le</h2>" + f'<p style="margin:0 0 1.6mm">{KR("Yo kalé-y")} devient {KR("I kalé")}. Continuez.</p>' + ''.join(f'<p class="q1"><b>{i}.</b> {KR(a)} <small>{f}</small></p><p class="lig"><i></i></p>' for i, (a, _, f) in enumerate(EXO, 1)), 'exo rem')
 + boite(76, 265, 122, 16, '<div>' + ' &nbsp; '.join(f'<b>{i}</b> {b}' for i, (_, b, _) in enumerate(EXO, 1)) + '</div>', 'inv'))

# 7 trier : ils, on, ou fait
TRI = [('Ludo é Nina la. Yo ka manjé.', 'I'), ('An Gwadloup, yo ka palé kréyòl.', 'O'), ('Lapòt-la fèmé.', 'F'), ('Yo ka vann zannanna laplas.', 'O'),
       ('Sé timoun-la fen. Yo vlé manjé.', 'I'), ('Manjé-la ja kuit.', 'F'), ('Yo di-mwen ou té malad.', 'O'), ('Travay-la fin.', 'F')]
SUI = [('Akaz an mwen, yo ka', 'Chez moi, on…'), ('Antan lontan, yo té ka', 'Autrefois, on…'), ('Alè, yo pa ka', "Aujourd'hui, on ne…")]
QUES = [('Manjé-la paré ?', 'Wi, i ja paré.'), ('Travay-la fèt ?', 'Awa, i pòkò fèt.'), ('Had-la lavé ?', 'Wi, tout lavé !')]
for a, b in QUES: kr(a); kr(b)
pages.append(rub('À vous de trier', 'Ils, on, ou déjà fait ?', "Cherchez qui fait l'action. Si vous le savez, c'est « ils ». Sinon, c'est « on ».")
 + boite(12, 62, 186, 82, f'<h2><span class="cr">✎</span> Écrivez I (ils), O (on), ou F (c\'est fait)</h2><div class="tria">' + ''.join(f'<p style="min-height:12.6mm"><b class="nn">{i}</b><span>{KR(a)}</span><i></i></p>' for i, (a, _) in enumerate(TRI, 1)) + f'</div><p style="margin:2mm 0 0;font-size:12pt">Pour vous aider : {KR("fen")}, avoir faim ; {KR("laplas")}, le marché ; {KR("fin")}, finir, fini.</p>', 'exo')
 + boite(12, 194, 122, 87, '<h2><span class="cr">✎</span> Continuez librement</h2>' + ''.join(f'<p class="lig" style="margin:0">{KR(a)} <i></i></p><p style="margin:0 0 3mm"><small>{f}</small></p>' for a, f in SUI), 'exo')
 + boite(140, 194, 58, 87, '<h2>C\'est prêt ?</h2><table class="voc un">' + ''.join(f'<tr><td><b>{a}</b><b class="kr">{b}</b></td></tr>' for a, b in QUES) + f'</table><p style="margin:2mm 0 0;font-size:12pt;line-height:1.24">{KR("ja")}, déjà ; {KR("pòkò")}, pas encore. Deux mots à garder sous la main.</p>', 'jaune'))

# 8 expliquer : du champ à la boîte
vg = lambda d: svg('-44 -46 88 50', d)
ETAPES = [(KR('Yo ka planté-y.'), 'On le plante.', ti_pye(0, 0, 1.15)), (KR('Yo ka koupé-y, chayé-y.').replace('<b ', '<b style="white-space:nowrap;font-size:13.4pt" '), 'On le coupe, on le porte.', kaisson(0, 2, 1) + ''.join(fruit(a, -16, .46) for a in (-15, 0, 15))), (KR('Yo ka kalé-y.'), "On l'épluche.", rondelle(-16, -20, 1.1) + rondelle(10, -20, 1.1)),
          (KR('Yo ka mété-y an bwèt.'), 'On le met en boîte.', bwet(0, 2, 1.18, False, True)), (KR('Yo ka kuit sé bwèt-la.'), 'On cuit les boîtes.', chodye(0, 0, .78)), (KR('Yo ka kolé papyé-la.'), "On colle l'étiquette.", bwet(-15, 2, 1.1) + bwet(17, 2, 1.1))]
FAIT = [('Zannanna-la ___ : pa ni zékal ankò.', 'kalé', "L'ananas est épluché : il n'y a plus de peau."), ('Bwèt-la ___ : ou pé mété-y anlè tab-la.', 'fèmé', 'La boîte est fermée : tu peux la mettre sur la table.'), ('Papyé-la ___ : gadé bèl koulè-la !', 'kolé', "L'étiquette est collée : regarde la belle couleur !")]
for a, b, _ in FAIT: kr(a.replace('___', b))
LIEN = [('avan', 'avant que'), ('lè', 'quand'), ('apré sa', 'ensuite'), ('pannan', 'pendant que')]
pages.append(rub('Expliquer', 'Du champ à la boîte', "Six étapes, six phrases. Cachez le kréyòl, puis expliquez le travail en regardant les images.")
 + ''.join(f'<div class="et" style="left:{13+63*(i%3)}mm;top:{64+58*(i//3)}mm;width:58mm;height:53mm"><i>{i+1}</i>{vg(d)}<p>{a}</p><small>{b}</small></div>' for i, (a, b, d) in enumerate(ETAPES))
 + boite(12, 190, 112, 91, f'<h2><span class="cr">✎</span> Où en est-on ?</h2><p>Complétez avec {KR("fèmé")}, {KR("kalé")} ou {KR("kolé")}.</p>' + ''.join(f'<p style="margin:0;line-height:1.3">{i}. {KR(a.split("___")[0].strip())} <i class="trait"></i> : <span class="kr" style="font-weight:700">{kr(a.split("___")[1].strip(" :"))}</span></p><p style="margin:0 0 2.6mm"><small>{f.split(":")[1].strip().capitalize()}</small></p>' for i, (a, _, f) in enumerate(FAIT, 1)), 'exo', 'font-size:12.8pt')
 + boite(130, 190, 68, 91, '<h2>Pour enchaîner</h2><table class="voc">' + ''.join(f'<tr><td>{kr(a)}</td><td>{b}</td></tr>' for a, b in LIEN) + f"</table><p style='margin:3mm 0 0'>{KR('Avan yo kalé-y, yo ka lavé-y.')}<br>Avant de l'éplucher, on le lave.</p>", 'jaune', 'font-size:13pt;line-height:1.28'))

# 9 le bon ton
DOUX = [('Sé fòt a-w !', "C'est ta faute !", 'Ka ki pasé ?', "Que s'est-il passé ?"), ('Ou pa ka travay byen !', 'Tu travailles mal !', 'Annou gadé sa ansanm.', 'Regardons cela ensemble.'), ('An pa ka fè sa !', 'Je ne fais pas ça !', 'An pé fè-y, mé dèmen.', 'Je peux le faire, mais demain.')]
SIT = [("Vous n'avez pas compris.", 'Èspliké-mwen sa ankò, souplé.'), ("Vous êtes en retard.", 'Padon, an ta.'), ('Vous portez trop lourd.', 'Sa two lou, vini édé-mwen !'), ("Il manque de l'argent.", 'An pa ni tout lajan an mwen.'), ('Vous êtes fatigué.', 'An las. Annou pozé tibwen.')]
OS = [3, 0, 4, 1, 2]; CS = {k: 'abcde'[i] for i, k in enumerate(OS)}
pages.append(rub('Le bon ton', 'Dire ce qui ne va pas', "Au travail, un problème se dit tôt, et calmement. On parle des faits, on demande de l'aide.")
 + boite(12, 62, 186, 66, '<table class="doux"><tr><th>Cela accuse</th><th>Cela fait avancer</th></tr>' + ''.join(f'<tr><td><s>{kr(a)}</s><small>{b}</small></td><td>{ph(c, d)}</td></tr>' for a, b, c, d in DOUX) + '</table>')
 + boite(12, 138, 186, 92, '<h2><span class="cr">✎</span> Que dites-vous ?</h2><div class="situ"><div>' + ''.join(f'<p><b class="nn">{i}</b>{a}<i></i></p>' for i, (a, _) in enumerate(SIT, 1)) + '</div><div>' + ''.join(f'<p><b class="nn">{"abcde"[i]}</b>{KR(SIT[k][1])}</p>' for i, k in enumerate(OS)) + '</div></div>', 'exo')
 + boite(12, 238, 186, 43, f'<h2>Pour rendre courage</h2><p style="font-size:16pt;line-height:1.28;margin:0 0 1mm">{Q("Mé fò pa ou dézèspéré...").replace("...", "…")}</p><p style="margin:0">Mais il ne faut pas que tu désespères. Un ouvrier le dit à un ami qui vient de perdre son travail. Tournez la page pour connaître son histoire.</p><p class="src" style="margin-top:1mm">Sonny Rupaire, « Somanbil », 1971.</p>', 'jaune'))

# 10-11 lecture : le récit est en français, chaque phrase en rouge est de Rupaire
RECIT = [('Un homme tranquille', "Pè Pyè est un vieil ouvrier de la banane. Tout le monde le connaît : " + Q('On nonm sitèlman trankil!').replace('!</b>', '</b>') + ", dit une amie. Un matin, il se dispute avec Jilyen, le gérant. Jilyen le met dehors."),
         ('Une belle parole', "Pè Pyè va voir le patron, qui le rassure : " + Q("Ou pé pati trankil Pè Pyè; mwen k'ay ranjé sa!") + " Mais à peine a-t-il tourné le dos qu'il l'entend féliciter Jilyen. Le soir, il raconte : " + Q('Yo ranvwayé-mwen poubon.')),
         ('Quarante-cinq ans', "Ce qui lui fait mal, ce n'est pas seulement la paie. " + Q('Karann-senk lanné, a pa dé jou kanmarad.') + " Quarante-cinq ans sur la même terre, et le voilà dehors."),
         ('Chacun pour soi ?', "À l'aube, les ouvriers se retrouvent. L'un hésite : " + Q('Sa ja byen rèd mwen ba fanmi-la manjé !') + " Un autre répond : " + Q('Jòdila sé Pè Pyè, dèmen pétèt sé ké on dòt.') + " Alors ils décident d'aller parler ensemble. Leur première demande : qu'il reprenne son travail.")]
GLO = [('sitèlman', 'tellement'), ('trankil', 'tranquille'), ('ranjé', 'arranger'), ('ranvwayé', 'renvoyer'), ('poubon', 'pour de bon'), ('lanné', "l'année"), ('kanmarad', 'le camarade'), ('rèd', 'dur, difficile'), ('fanmi-la', 'la famille'), ('jòdila', "aujourd'hui"), ('pétèt', 'peut-être'), ('on dòt', 'un autre')]
RT = nfc(' '.join(nu(b) for _, b in RECIT)).lower()
for a, _ in GLO: assert nfc(a) in RT, a; kr(a)
QL = [('Comment est Pè Pyè, dit une amie ?', 'trankil'), ('Que promet le patron ?', "mwen k'ay ranjé sa"), ('Pour combien de temps est-il renvoyé ?', 'poubon'), ('Combien de temps a-t-il travaillé ?', 'karann-senk lanné'), ('Que craint le dernier ouvrier ?', 'dèmen pétèt sé ké on dòt')]
for _, b in QL: assert nfc(b) in RT, b; kr(b)
pages.append(rub('Lecture', 'Quarante-cinq ans', h=109, corps='<path d="M0 0H210V130H0Z" fill="#10202A" opacity=".14"/>' + pp(ALBE, 74, 104, 1, geste='parler') + pp(LUDO, 134, 104, 1, inv=True), pos='50% 72%')
 + boite(12, 118, 122, 164, ''.join(f'<h3>{a}</h3><p>{b}</p>' for a, b in RECIT) + '<p class="src">En rouge : Sonny Rupaire, « Somanbil », pièce écrite à partir de 1968, publiée en 1971. La suite, dramatique, est à lire dans la pièce.</p>', 'recit')
 + boite(140, 122, 58, 156, '<h2>Les mots nouveaux</h2><table class="voc un">' + ''.join(f'<tr><td><b class="kr">{a}</b><small>{b}</small></td></tr>' for a, b in GLO) + '</table>', 'clair glo'))
pages.append(bandeau(92, corps=pp(TITIN, 52, 88, .95) + pp(NINA, 104, 88, .95, geste='parler') + pp(LUDO, 156, 88, .95, inv=True), pos='50% 100%').replace('@D@', 'marche_trois_rivieres_peu_commun')
 + boite(12, 100, 186, 84, '<h2><span class="cr">✎</span> Répondez avec les mots du texte</h2>' + ''.join(f'<p class="lig">{i}. {q} <i></i></p>' for i, (q, _) in enumerate(QL, 1)), 'exo')
 + boite(12, 194, 122, 87, '<h2><span class="cr">✎</span> Prenez la parole</h2><p>Vous êtes devant le patron, avec les autres. Que lui dites-vous ?</p>' + ''.join(f'<p class="lig">{KR(a)} <i></i></p>' for a in ['Misyé, Pè Pyè', 'Dépi karann-senk lanné, i', 'Nou ka mandé-w', 'Si ou pa dakò, nou']), 'exo')
 + boite(140, 194, 58, 87, f"<h2>Discutez-en</h2><p>Faut-il aller voir le patron seul, ou à plusieurs ? Pourquoi ?</p><p>Celui qui hésite a-t-il tort ? Il pense à ses enfants.</p><p style='margin:0'>Commencez par {KR('Dapré mwen,')} comme le mois dernier.</p>", 'jaune'))

# 12 imaginer : si … té …, … té ké …
SI = [('Si an té ni tan, an té ké vini.', "Si j'avais le temps, je viendrais."), ('Si ou té la, nou té ké ri.', 'Si tu étais là, nous ririons.'), ('Si yo té ka péyé-nou byen, nou té ké rété.', 'Si on nous payait bien, nous resterions.')]
MOIT = [('Si an té patwon,', 'an té ké péyé moun byen.', "Si j'étais patron, je paierais bien les gens."), ('Si machin-la té pété,', 'nou té ké pran kouto-la.', 'Si la machine cassait, nous prendrions le couteau.'), ('Si lapli té ka tonbé,', 'nou té ké rété an kaz-la.', 'S\'il pleuvait, nous resterions à la maison.'), ('Si ou té las,', 'ou té ké pé dòmi.', 'Si tu étais fatigué, tu pourrais dormir.'), ('Si zannanna-la té pli dou,', 'timoun-la té ké manjé-y.', "Si l'ananas était plus doux, l'enfant le mangerait.")]
for a, _ in SI: kr(a)
for a, b, _ in MOIT: kr(f'{a} {b}')
OM = [2, 4, 0, 3, 1]
sm = lambda t: re.sub(r'\b(té ké)\b', r'<span class="vb">\1</span>', re.sub(r'\b(té)\b(?! ké)', r'<span class="vb">\1</span>', t))
pages.append(rub('Imaginer', 'Et si on changeait tout ?', "Pour rêver un peu, ou pour proposer sans imposer : deux petits mots de chaque côté.")
 + boite(12, 62, 186, 62, '<h2>Si… té, … té ké</h2><table class="deux">' + ''.join(f'<tr><td><b class="kr">{sm(kr(a))}</b></td><td>{b}</td></tr>' for a, b in SI) + '</table>', 'clair')
 + boite(12, 134, 186, 88, '<h2><span class="cr">✎</span> Reliez les deux moitiés</h2><div class="moit"><div>' + ''.join(f'<p><b class="nn">{i}</b><span class="kr">{KR(a)}</span><u></u></p>' for i, (a, *_ ) in enumerate(MOIT, 1)) + '</div><div>' + ''.join(f'<p><u></u><span class="kr">{KR(MOIT[k][1])}</span><b class="nn">{"abcde"[i]}</b></p>' for i, k in enumerate(OM)) + '</div></div>', 'exo serremoit')
 + boite(12, 232, 90, 49, f"<h2>Proposer, avec douceur</h2><p style='margin:0 0 1mm;line-height:1.25'>{Q('Sa té ké byen nou pasé pa sendika-la avan...').replace('...', '…')}</p><p style='margin:0;line-height:1.25'>Ce serait bien que nous passions d'abord par le syndicat.</p><p class='src'>Sonny Rupaire, « Somanbil », 1971.</p>", 'jaune')
 + boite(108, 232, 90, 49, f'<h2><span class="cr">✎</span> Et vous ?</h2><p class="lig">{KR("Si an té ni onlo lajan,")} <i></i></p><p class="lig"><i></i></p>', 'exo'))

# 13 écrire
KIT = [('Où, et avec qui', [('An ka travay an on lékòl.', 'Je travaille dans une école.')]), ('Étape par étape', [('Bonmaten-la, yo ka ouvè lapòt-la.', 'Le matin, on ouvre la porte.'), ('Apré sa, yo ka ranjé tout biten.', 'Ensuite, on range tout.')]),
       ('Le plus dur', [('Sa ki rèd, sé rété doubout.', 'Ce qui est dur, c\'est de rester debout.')]), ('Et si…', [('Si nou té dé, sa té ké alé pli vit.', 'Si nous étions deux, cela irait plus vite.')])]
PLAN = ['Quel travail ? Où ?', 'Que fait-on, dans l\'ordre ?', 'Qu\'est-ce qui est dur ?', 'Que changeriez-vous ?']
pages.append(rub("À vous d'écrire", 'Racontez un travail', "Le vôtre, celui d'un parent, ou la vaisselle du dimanche. Le lecteur doit pouvoir le refaire.")
 + boite(12, 62, 78, 150, '<h2>Des phrases toutes prêtes</h2>' + ''.join(f'<h3>{t}</h3>' + ''.join(f'<p>{ph(a, b)}</p>' for a, b in l) for t, l in KIT), 'jaune avis kit')
 + boite(96, 62, 102, 219, '<h2><span class="cr">✎</span> Votre brouillon</h2>' + ''.join(f'<p style="margin:0"><b>{i}. {q}</b></p>' + '<p class="lig large"><i></i></p>' * n for i, (q, n) in enumerate(zip(PLAN, (3, 6, 3, 3)), 1)), 'exo')
 + boite(12, 222, 78, 59, f"<h2>Avant d'envoyer</h2><p style='margin:0'>Barrez chaque « être » et chaque « par » venus du français. Avez-vous dit {KR('yo')} pour « on » ? Avez-vous nommé, au moins une fois, la personne qui fait le travail ?</p>", 'clair'))

# 14-15 an tan lontan (sources : magazine/LIEUX.md)
AN = [('Ka ki anlè tab-la ?', "Qu'y a-t-il sur la table ?", 'Onlo zannanna'), ('Adan ki biten yo ka mété-yo ?', 'Dans quoi les met-on ?', 'Adan on pannyé'), ("Ès sé fanm-la asiz ?", 'Les femmes sont-elles assises ?', 'Awa, yo doubout')]
for a, _, r in AN: kr(a); kr(r)
pages += double("L'usine d'ananas de Pointe-à-Pitre", "Un hangar, des rails, une montagne de fruits. Il y a un siècle environ, on mettait l'ananas en boîte à Pointe-à-Pitre.",
    [('epluchage-ananas', 64.1, '« Pointe-à-Pitre, fabrication des conserves d\'ananas, épluchage des fruits ».'), ('recolte-ananas', 47.9, '« Récolte des ananas (Guadeloupe) ».')],
    "<p>À gauche, suivez la table : combien de paniers comptez-vous ? Et à quoi servent les rails, par terre ?</p><p>À droite, la femme est pliée en deux. Derrière elle, une autre porte déjà les fruits sur la tête.</p><p style='margin:0'>Cherchez une machine. Presque tout se fait à la main.</p>",
    ('La vie en ce temps-là', "<p>Au champ, on travaille courbé. À l'usine, on épluche debout, on colle les étiquettes assis. Chaque place dit quelque chose de la personne.</p><p style='margin:0'>Le livre le remarque : aux hommes l'engrais, à des femmes à la peau plutôt claire les étiquettes, aux femmes noires la récolte et l'épluchage. Même au travail, la couleur classait les gens.</p>"),
    ('marche_trois_rivieres_peu_commun', table(8, 40, 74, 18) + ''.join(fruit(a, 40.6, .3) for a in (16, 27, 38, 49)) + bwet(62, 40.6, .42, False, True) + bwet(74, 40.6, .42)),
    ('Un parfum de voyage', "<p>L'ananas voyage mal, la boîte voyage bien. Mise en conserve, la récolte part vers des tables où personne n'a vu un ananas pousser.</p><p style='margin:0'>Sur l'étiquette, un beau fruit. Pas un mot sur celles qui l'ont épluché.</p>"),
    ('etiquetage-boites', 90, 54, "« Pointe-à-Pitre, fabrication des conserves d'ananas, étiquetage des boîtes »."),
    ('Regardez, et répondez', "<p>Regardez l'épluchage, page 14.</p>" + reponses([(a, b) for a, b, _ in AN]) + '<p class="lig" style="margin:0;flex-wrap:nowrap"><span style="white-space:nowrap;width:auto">4. À vous : ' + KR('Asi foto-la, yo ka') + '</span> <i style="flex:1 1 0;min-width:0"></i></p>'),
    'Photos : cartes postales anciennes de Guadeloupe, détails, pages 38 et 39 du livre.', ' '.join(f'{i}. {r}.' for i, (*_, r) in enumerate(AN, 1)))

# 16 la plante du mois. Chaque fait a sa source dans LIEUX.md.
ZAN = [('zannanna', "l'ananas"), ('fèy', 'la feuille'), ('flè', 'la fleur'), ('zékal', "l'écaille, la peau"), ('dou', 'doux, sucré'), ('sik', 'le sucre'), ('lannuit', 'la nuit')]
GEX = [("Un ananas naît d'une seule fleur.", False), ("L'ananas pousse sur un arbre.", False), ("La plante ouvre ses pores surtout la nuit.", True), ("On peut replanter la couronne.", True)]
pages.append(rub('La plante du mois', "Zannanna, l'ananas", "Ce n'est pas un arbre, c'est une herbe. Et ce n'est pas un fruit : c'est une foule.", h=44, pos='50% 62%')
 + fenetre(12, 62, 186, 74, 'marche_trois_rivieres', '<path d="M0 0H186V74H0Z" fill="#FFF6E0" opacity=".42"/><path d="M-2 60Q60 54 120 58T188 57V76H-2Z" fill="#8A5A34"/>' + ti_pye(28, 66, .95) + pied(88, 68, .86, 'fleur') + pied(152, 68, .92), '50% 40%')
 + '<div class="nappe" style="left:23mm;top:86mm;width:34mm"><b>le jeune plant</b>on attend</div><div class="nappe" style="left:112mm;top:68mm;width:28mm"><b>la fleur</b>violette</div><div class="nappe" style="left:174mm;top:66mm;width:22mm"><b>le fruit</b>11 à 18 mois</div>'
 + boite(12, 146, 112, 66, """<h2>Deux cents fleurs en un fruit</h2><p>Une rosette de feuilles raides, un mètre de haut environ. Au milieu monte un épi de fleurs violettes. Chacune donne une petite baie ; en grossissant, elles se soudent. Chaque écaille de la peau est le souvenir d'une fleur.</p><p>La plante vit de peu d'eau : elle ouvre ses pores surtout la nuit, quand l'air est frais.</p><p style="margin:0">Le fruit mûrit onze à dix-huit mois après la plantation. Après lui, des rejets prennent la relève. Même la couronne se replante, avec de la patience.</p>""", 'clair', 'font-size:12.4pt;line-height:1.26')
 + boite(130, 146, 68, 66, "<h2>Les mots de l'ananas</h2><table class=\"voc\">" + ''.join(f'<tr><td>{kr(a)}</td><td>{b}</td></tr>' for a, b in ZAN) + '</table>', 'jaune vserre', 'font-size:11.6pt')
 + boite(12, 219, 186, 25, f"""<h2>La date du mois</h2><p style="margin:0"><b style="font:700 15pt/1.1 Lora;color:var(--acc)">22 mars.</b> C'est la Journée mondiale de l'eau. L'ananas s'en contente de peu. Et vous ? {KR('Fèmé dlo-la !')} Fermez le robinet !</p>""", 'clair', 'font-size:12.4pt;line-height:1.26')
 + boite(12, 251, 186, 30, '<h2><span class="cr">✎</span> Vrai (V) ou faux (F) ?</h2><div class="duo2" style="row-gap:0">' + ''.join(f'<p class="lig" style="margin:0;font-size:11.8pt;flex-wrap:nowrap;min-height:7.6mm"><span style="width:auto;flex:1">{i}. {a}</span><i style="flex:0 0 8mm"></i></p>' for i, (a, _) in enumerate(GEX, 1)) + '</div>', 'exo', 'padding-top:5mm;padding-bottom:1.6mm'))

# 17 l'animal du mois. Pas d'yeux sur l'animal (règle du propriétaire).
FOU = [('foufou', 'le colibri'), ('bèk', 'le bec'), ('zèl', "l'aile"), ('plim', 'la plume'), ('nich', 'le nid'), ('volé', 'voler'), ('chans', 'la chance')]
FEX = [('Ce qui le porte', 'zèl'), ('Ce qui boit la fleur', 'bèk'), ("Là où sont les œufs", 'nich'), ("Ce qu'il apporte, dit-on", 'chans')]
for _, b in FEX: kr(b)
pages.append(rub("L'animal du mois", 'Foufou, le colibri', "Un bruit d'ailes, un éclair vert, et la place est vide. Vous l'avez vu ?", h=44, pos='50% 70%')
 + fenetre(12, 62, 186, 74, 'traversee', '<path d="M0 0H186V74H0Z" fill="#FFF6E0" opacity=".4"/>' + herbe(0, 60, 186, 14) + pied(44, 72, .98, 'fleur') + foufou(100, 32, 1.05) + foufou(160, 46, .6, True), '50% 80%')
 + f'<div class="nappe" style="left:128mm;top:112mm;width:30mm">{KR("foufou-la")}le colibri huppé</div>'
 + boite(12, 146, 108, 66, """<h2>Petit, et très occupé</h2><p>Le colibri huppé niche chez nous. Le mâle porte une huppe qui brille au soleil. Il boit le nectar des fleurs, et attrape de tout petits insectes.</p><p>La femelle couve seule deux œufs blancs, dans un nid tenu par des fils d'araignée.</p><p style="margin:0">Dans la nature, ce sont surtout les colibris qui fécondent l'ananas. Alors viennent des graines dures ! Hawaï, au temps des grandes conserveries, a interdit d'en faire venir.</p>""", 'clair', 'font-size:12.4pt;line-height:1.26')
 + boite(126, 146, 72, 66, "<h2>Les mots de l'oiseau</h2><table class=\"voc\">" + ''.join(f'<tr><td>{kr(a)}</td><td>{b}</td></tr>' for a, b in FOU) + '</table>', 'jaune vserre', 'font-size:11.6pt')
 + boite(12, 219, 186, 25, f"""<h2>Une croyance du matin</h2><p style="margin:0">Qui voit un colibri de bon matin aura de la chance, dit-on. Saluez-le : {KR('Bonjou, ti foufou ! Ban-mwen chans !')} Bonjour, petit colibri ! Donne-moi de la chance !</p>""", 'jaune', 'font-size:12.4pt;line-height:1.26')
 + boite(12, 251, 186, 30, '<h2><span class="cr">✎</span> En un mot de kréyòl</h2><div class="duo2" style="row-gap:0">' + ''.join(f'<p class="lig" style="margin:0"><span style="width:50mm">{i}. {a}</span><i></i></p>' for i, (a, _) in enumerate(FEX, 1)) + '</div>', 'exo', 'padding-top:4.6mm;padding-bottom:1.4mm'))

# 7 (encart) et 18 : le bernard-l'ermite, et les engagés indiens. Sources dans LIEUX.md.
import memoire; memoire.brancher()
from memoire import navire, ermite
pages[6] += memoire.saviez(12, 150, 186, 36, 62, '#BFE0E6', '<path d="M-2 10Q30 7 64 10V24H-2Z" fill="#3D9DB0"/><path d="M-2 21Q30 17 64 22V38H-2Z" fill="#E6CE9C"/>' + ermite(8.6, 31.6, .36) + ermite(24, 32.2, .48, c='#D8B78A') + ermite(45, 33, .7, c='#B9835A'),
    f'<p>Le <b>bernard-l\'ermite</b> loge dans une coquille vide, et déménage en grandissant. Parfois, plusieurs se rangent par taille : le plus gros change de coquille, et chacun prend celle du voisin.</p><p style="margin:0">{KR("Yo ka chanjé kaz.")} Ils changent de maison.</p>', '12.2pt')
ENG = [('Yo koupé kann-la.', '', 'Kann-la koupé.'), ('Yo chajé bato-la.', '', 'Bato-la chajé.'), ('Yo péyé travay-la.', '', 'Travay-la péyé.')]
for *_, r in ENG: kr(r)
pages.append(memoire.page('Cinq ans, disait le contrat', "L'esclavage est aboli depuis six ans. Les planteurs cherchent des bras, très loin d'ici.",
    ('les_saintes', '<path d="M-2-2H190V82H-2Z" fill="#F3D9A0"/><circle cx="164" cy="20" r="11" fill="#F2A24A"/><path d="M-2 26Q30 18 60 25T120 22T190 27V60H-2Z" fill="#F8E6BE"/><path d="M-2 50Q20 38 44 46Q60 40 78 50Z" fill="#6E8F5A"/><path d="M-2 50H190V82H-2Z" fill="#2E7F9B"/><path d="M-2 62Q12 59 26 62T54 62T82 62T110 62T138 62T166 62T194 62V82H-2Z" fill="#1F6680"/>' + navire(104, 65, 1) + '<path d="M-2 72Q12 69 26 72T54 72T82 72T110 72T138 72T166 72T194 72V82H-2Z" fill="#174F66"/>'),
    [('bato', "le bateau", 162, 122, 28), ('péyi-la', 'le pays, tout près', 16, 94, 36)],
    ('24 décembre 1854', "<p>L'<i>Aurélie</i> arrive à Pointe-à-Pitre. À son bord, plus de trois cents Indiens partis de Pondichéry. Jusqu'en 1889, plus de 40 000 personnes feront ce voyage.</p><p>Le contrat dit : cinq ans, un salaire, du riz, et le retour payé. Dans les champs de canne, la promesse est souvent trahie, et beaucoup meurent.</p><p style='margin:0'>Moins d'un quart repartira. Ceux qui restent sont d'ici, et leurs enfants aussi.</p>"),
    [('bato', 'le bateau'), ('lanmè', 'la mer'), ('kann', 'la canne'), ('diri', 'le riz'), ('lajan', "l'argent"), ('dwa', 'le droit'), ('rété', 'rester')],
    ('Discutez-en', f"<p>En 1904, <b>Henry Sidambarom</b>, fils d'Indiens, réclame en justice le droit de voter pour les siens. Il lui faudra attendre 1923.</p><p style='margin:0'>Et vous, qu'est-ce qui fait qu'on est d'un pays ? {KR('Dapré mwen…')}</p>"),
    ("Dites que c'est fait", ''.join(f'<p class="lig" style="margin:0;font-size:12pt;min-height:9.6mm;flex-wrap:nowrap"><span style="width:auto;white-space:nowrap">{i}. {KR(a)}</span><i></i></p>' for i, (a, _, _) in enumerate(ENG, 1)) + '<p style="margin:1.6mm 0 0;font-size:10.8pt">Sans « être », comme page 6.</p>'),
    ' '.join(f'{i}. {r}' for i, (*_, r) in enumerate(ENG, 1)), corps='12.2pt'))

# 19 mots croisés et solutions
DEF = dict(ZANNANNA='Le fruit du numéro', BWÈT='Elle est ronde, en fer', LIZIN='On y travaille, à Pointe-à-Pitre', KOUTO='Il épluche', PAPYÉ="On le colle sur la boîte", PATWON='Il promet, page 10', FOUFOU='Il boit les fleurs', PANNYÉ='On y met les fruits', LAJAN='On le gagne', MACHIN='Pour ou contre ?', DOUBOUT="Pas assis")
for w in DEF: kr(w.lower())
GX, PX_, LX, HX = croise(DEF); num = numeros(PX_); assert len(PX_) == len(DEF) == 11, len(PX_)
VF_ = lambda l: num_l('V' if v else 'F' for _, v in l)
sol_ = S('Page 3', ' · '.join(str(n) for _, n in DUR)) + S('Page 7', num_l(k for _, k in TRI)) + S('Page 8', num_l(b for _, b, _ in FAIT)) + S('Page 9', ' · '.join(f'<b>{i}</b> {CS[i-1]}' for i in range(1, 6)))
sol_ += S('Page 11', num_l(b for _, b in QL)) + S('Page 12', ' · '.join(f'<b>{i}</b> {"abcde"[OM.index(i-1)]}' for i in range(1, 6))) + S('Page 16', VF_(GEX)) + S('Page 17', num_l(b for _, b in FEX))
EC = min(9.6, 94 / LX, 92 / HX); L2 = min(56, 60*LX/HX)
pages.append(rub('Mots croisés', 'Onze mots du numéro', 'Avec les accents. Tous ces mots sont dans les pages précédentes.')
 + boite(12, 62, 100, 106, svg(f'-.5 -.5 {LX*10+1} {HX*10+1}', grille_croisee(GX, num), f'width:{LX*EC:.1f}mm;height:{HX*EC:.1f}mm;margin:0 auto'), 'cx')
 + boite(118, 64, 80, 104, '<h3>Horizontalement</h3>' + definitions(DEF, PX_, num, 'h') + '<h3 style="margin-top:3mm">Verticalement</h3>' + definitions(DEF, PX_, num, 'v'), 'clair df dfp', 'font-size:12.4pt')
 + boite(12, 177, 186, 104, '<h2>Les solutions</h2><div class="solp"><div>' + sol_ + '</div><div><h3>Page 19, à l\'envers</h3>' + svg(f'-.5 -.5 {LX*10+1} {HX*10+1}', grille_croisee(GX, num, True), f'width:{L2:.1f}mm;height:{L2*HX/LX:.1f}mm;transform:rotate(180deg)') + '</div></div>', 'jaune'))

# 20 la carte
carte_du_numero('zannanna', 'chassecroise', 1)
pages.append(rub('La carte du numéro', 'Zannanna, aux Saintes', h=106, pos='0% 80%').replace('@D@', 'les_saintes_rare')
 + carte_lue('zannanna', 136, 42, 50, ('force', 'scene', 'nom', 'jeu', 'etoiles'))
 + legende(120, [('Le nombre : 8', 'Ses huit lettres.'), ('La scène', 'Les Saintes, au soir.'), ('Le mot', KR('zannanna')), ('Le jeu', 'Mo an plas.'), ('Trois étoiles', 'Rare.')], '10.6pt')
 + boite(12, 141, 122, 68, """<h2>Novembre 1493</h2><p>Des voiles passent au large. C'est le deuxième voyage de Christophe Colomb. La Toussaint vient d'être fêtée : il donne à ces petites îles le nom de <b>Los Santos</b>, les Saints. Nous disons Les Saintes.</p><p>Dans les mêmes jours, en Guadeloupe, les Européens goûtent un fruit inconnu d'eux. Les habitants, eux, le cultivaient déjà.</p><p style="margin:0">L'application a tiré ce décor au sort pour l'ananas. Le hasard connaît parfois l'histoire.</p>""", 'clair', 'font-size:12.4pt;line-height:1.27')
 + boite(140, 141, 58, 68, '<h2>L\'ananas, ici</h2>' + reperes_lieu([('1493', "Des Européens le découvrent en Guadeloupe."), ('2010', '268 producteurs en Guadeloupe.'), ('2020', 'Ils sont 196, sur 193 hectares.')], 'var(--acc)'), 'jaune')
 + boite(12, 217, 90, 40, f"<h2>À retenir</h2><p style='margin:0'>{KR('Zannanna-la kalé, ou pé manjé-y.')}<br>L'ananas est épluché, tu peux le manger.</p>", 'jaune', 'font-size:13pt;line-height:1.28')
 + boite(108, 217, 90, 40, "<h2>Où la gagner</h2><p style='margin:0'>Dans l'application, ouvrez l'onglet <b>Jé</b>, puis <b>Mo an plas</b>, niveau Facile. Chaque mot trouvé devient une carte de votre carnet.</p>", 'clair', 'font-size:12pt')
 + boite(12, 265, 186, 16, f"<h2>Une pause jeu, à deux</h2><p style='margin:0;font-size:11.8pt;line-height:1.2'>Mimez un métier. L'autre devine : {KR('Ou ka kalé zannanna !')} Puis on échange.</p>", 'jaune'))

# 22 l'application : touches comptées par clavier.js
PHRASE = 'Yo ka travay an lizin-la.'
import agenda; agenda.brancher()
pages.append(agenda.page('b1-n04'))
pages.append(promo('b1-n04', 'marche_trois_rivieres_haut_peu_commun', 'Le travail,<br>racontez-le en kréyòl.', 'Un clavier qui connaît les mots du kréyòl, et qui vous souffle la suite.',
    'Nina', svg('-16.5 -60 34 34', pp(NINA, 0, 0, 1)), f'<p class="kr">{kr("Asi foto-la, ola yo yé ?")}</p>', kr('Yo ka') + ' <u>tra</u>',
    f'<p>Nina regarde la photo de la page 14. Répondez-lui :</p><p>{KR(PHRASE)}</p><ol><li>Tapez les premières lettres.</li><li>Touchez le mot dès qu\'il apparaît.</li><li>Recommencez avec votre métier.</li></ol>', 16, PHRASE,
    '<p><b>Le mois prochain :</b> le port et le charbon</p><p>famibelle.github.io/KreyolKeyb</p>', pos='50% 100%'))

CSS_B1 = '''.nappe{position:absolute;text-align:center;white-space:nowrap;font-size:9.6pt;line-height:1.2;background:#FFFDF5;padding:1.3mm 0 1.6mm;box-shadow:.4mm .7mm 0 rgba(16,32,42,.3)}.nappe b{display:block;font-size:12.8pt}
.vserre .voc td{padding:.85mm 0}.vserre .vf td,.vserre .vf th{padding:.6mm}
.solp{font-size:9.5pt;line-height:1.15}
.quinze .som{padding:.2mm 0 .3mm}.quinze .som>div{line-height:1.08}.quinze .som strong{font-size:11.2pt;line-height:1.06}.quinze .som div span{font-size:10pt;line-height:1.06;display:block}.quinze .som>b{font-size:14pt;line-height:1.1;height:7.4mm}
.treize .som{padding:.55mm 0 .7mm}.treize .som>div{line-height:1.12}.treize .som strong{font-size:12.4pt;line-height:1.1}.treize .som div span{font-size:11pt;line-height:1.1;display:block}.treize .som>b{font-size:15.6pt;line-height:1.1;height:9mm}.ep{display:flex;gap:5mm;margin-bottom:4.6mm}.ep>b{font-family:Lora;font-size:30pt;line-height:.9;color:var(--acc);width:9mm;flex:none}.ep .kr{font-size:15.4pt;line-height:1.22;display:block}.ep small{display:block;font-size:12pt;line-height:1.2;color:#4A4234;margin-top:.8mm}.voc.un td{padding:.9mm 0}.voc.un b{display:block;line-height:1.15}.voc.un small{font-size:11pt;color:#4A4234;font-weight:400;display:block;line-height:1.15}.reg3{display:grid;grid-template-columns:repeat(3,1fr);gap:6mm}
.tri{display:grid;grid-template-columns:repeat(3,1fr);gap:6mm}.tri p{margin:0!important}.mais{padding:7mm 5mm 3mm;background:var(--or)}.mais>h2:first-child{background:#8A5A00!important}
.nn{display:inline-block;flex:none;width:6.4mm;height:6.4mm;line-height:6.2mm;text-align:center;background:var(--acc);color:#fff;font-size:11.4pt;font-weight:700}.moit{display:grid;grid-template-columns:1fr 1fr;gap:14mm}.moit p{display:flex;align-items:center;gap:3mm;min-height:14.4mm;margin:0 0 2.4mm;line-height:1.2;font-size:13.4pt}.moit .kr{flex:1}.moit u{flex:none;width:3mm;height:3mm;border-radius:50%;background:#1A1A1A;order:9}.moit div+div u{order:0}.moit div+div .nn{order:9}
.quatre.petit{gap:4mm 5mm}.quatre.petit>div{padding:3mm 5mm}.quatre.petit p{margin:0 0 1mm;font-size:14.4pt}.conj.b1{font-size:14pt}.conj.b1 th{font-size:15pt;padding:1.6mm 3mm;background:var(--acc)!important;color:#FFF8E6!important}.conj.b1 td{padding:1.7mm 3mm;color:#A3174A}.conj.b1 td:first-child{color:#4A4234}
.situ{display:grid;grid-template-columns:70mm 1fr;gap:8mm}.situ p{display:flex;gap:3mm;align-items:center;min-height:13.6mm;margin:0 0 2mm;line-height:1.2}.situ i{width:8mm;height:8mm;border:.4mm solid #4A4234;margin-left:auto;flex:none;background:#fff}
.duoav{display:grid;grid-template-columns:1fr 1fr;gap:8mm}.duoav p{margin:0!important}.recit h3{color:var(--acc);font-size:14pt;margin:0 0 .6mm}.recit p{font-size:13.6pt;line-height:1.33;margin-bottom:2.6mm}.glo .voc.un td{padding:.75mm 0}.kit h3{margin:1.6mm 0 1mm;font-size:13.4pt}.large{min-height:9.6mm!important;margin-bottom:1.6mm!important}.solp h3{color:var(--ptx2,#3A1A34)}.df .kr{color:#1A1A1A;font-weight:400}
.bul small,.avis small{display:block;font-weight:400;font-size:11pt;line-height:1.2;color:#4A4234;margin-top:.6mm}.kr{color:#A3174A}.avis p{margin-bottom:2.6mm;line-height:1.2}.avis .kr{font-size:13pt}.jaune.avis p{margin-bottom:1.6mm}.pour,.contre{padding:7mm 5mm 3mm}.pour{background:#E3F1EA}.contre{background:#FBE6E1}.b.pour>h2:first-child{background:#1F6B5A!important}.b.contre>h2:first-child{background:#A32A1C!important}.b.pour>h2:first-child,.b.contre>h2:first-child{all:unset;position:absolute;left:5mm;top:-4mm;font-weight:700;font-size:15pt;color:#FFF8E6;padding:1mm 5mm 1.2mm}
.src{font-size:10pt;color:#5A4B33;margin:0}.vb{background:#FFD96B;border-radius:0;color:#5A1030;padding:0 .7mm}.quatre{display:grid;grid-template-columns:1fr 1fr;gap:5mm}.quatre>div{background:var(--ton);padding:4mm 5mm}.quatre>div>b.kr{font-family:Lora;font-size:25pt;line-height:1;color:var(--acc)}.quatre>div>span{font-size:13pt;margin-left:3mm;color:#4A4234}.quatre p{font-size:15pt;line-height:1.3;margin:2.4mm 0 1.4mm}.quatre small{font-size:11.6pt;display:block;line-height:1.2;color:#4A4234}
.rem .q1{margin:0;line-height:1.2;font-size:12.6pt}.rem .lig{margin:0 0 1.6mm;min-height:7mm}.mel{color:#1A1A1A;white-space:nowrap}.inv{font-size:10.6pt;line-height:1.25;color:#4A4234;display:flex;align-items:center}.inv>div{transform:rotate(180deg)}
.ecou{display:flex;justify-content:center}.ecou svg{width:39mm;height:39mm}.ecou+.pt{font-size:11.4pt;line-height:1.2;margin:1.6mm 0 0}.num p{display:flex;align-items:center;gap:3mm;margin:0 0 1.5mm;font-size:13.4pt}.num i{width:7mm;height:7mm;border:.4mm solid #4A4234;flex:none;background:#fff}.tr{flex-wrap:wrap;margin-bottom:2.2mm;gap:1.4mm}.tr i{flex:0 0 32mm!important}.tr>b:first-child{color:var(--acc);font-family:Lora;font-size:15pt;margin-right:1mm}.sig{font-style:italic;font-size:10.4pt!important}.quatre.petit p{font-size:16pt!important}.quatre.petit small{font-size:12.4pt}.tri .kr{font-size:14.6pt!important}.tri small{font-size:12pt!important}.pour>p .kr,.contre>p .kr{font-size:14.6pt}.pour>p,.contre>p{margin-bottom:4.4mm}.moit.ois p{min-height:8mm;margin:0 0 .8mm}.moit.ois{gap:14mm}'''
CSS_B1 += '''.tria{display:grid;grid-template-columns:1fr 1fr;gap:2mm 8mm}.tria p{display:flex;align-items:center;gap:3mm;margin:0;min-height:20mm;line-height:1.2}.tria span{flex:1}.tria small{display:block;margin-top:.6mm;color:#4A4234;font-weight:400}.tria i{width:9mm;height:9mm;border:.4mm solid #4A4234;background:#fff;flex:none}
.banque{display:flex;flex-wrap:wrap;gap:2mm 3mm;margin:0 0 2.4mm}.banque b{background:var(--or);color:#1A1A1A;padding:.5mm 3mm;font-size:13pt}.conj.b1.court td{padding:1.05mm 3mm}.conj.b1.court th{padding:1mm 3mm}'''
CSS_B1 += '''.trou{display:inline-block;width:14mm!important;height:7mm!important;vertical-align:middle;margin:0 1mm}.quatre.petit>div{padding:2.6mm 5mm!important}.q1+.lig{min-height:10mm!important}.rep4 p{display:flex;gap:4mm;align-items:center;margin:0 0 2.2mm;font-size:14pt}.rep4 i{width:9mm;height:9mm;border:.45mm solid #4A4234;flex:none;background:#fff}
.marche{position:absolute;width:36.4mm;color:#fff;padding:3mm 3mm;box-sizing:border-box}.marche b{display:block;font-size:14.6pt;line-height:1.18}.marche small{display:block;font-size:11.6pt;line-height:1.2;margin-top:1.2mm;color:#fff}
.doux{width:100%;border-collapse:collapse;font-size:14.6pt}.doux th{text-align:left;font:700 15pt/1.2 Lora;background:var(--acc);color:#FFF8E6;padding:1.4mm 4mm}.doux td{width:50%;padding:1.7mm 4mm;border-bottom:.25mm solid var(--fil);line-height:1.2}.doux small{display:block;font-size:11.8pt;color:#4A4234}.doux s{color:#5A4B33}'''
CSS_B1 += '''.et{position:absolute;box-sizing:border-box;background:#FFFDF5;box-shadow:.4mm .8mm 1mm rgba(16,32,42,.3);padding:2.4mm 3mm;text-align:center;line-height:1.2}.et svg{display:block;width:100%;height:29mm;background:var(--or)}.et p{font-size:14.2pt;margin:1.6mm 0 .6mm;line-height:1.15}.et small{font-size:11.4pt;color:#4A4234}
.et>i{position:absolute;left:-1.6mm;top:-1.6mm;width:10mm;height:10mm;background:var(--acc);color:#fff;font:700 16pt/9.6mm Lora;z-index:2}.trait{display:inline-block;width:20mm;height:5mm;border-bottom:.35mm solid #4A4234}
.deux{width:100%;border-collapse:collapse;font-size:14pt;line-height:1.22}.deux td{padding:1.9mm 3mm 1.9mm 0;border-top:.25mm solid var(--fil);width:50%}.deux tr:first-child td{border:0}.serremoit .moit p{min-height:12.4mm;margin:0 0 1.4mm;font-size:13pt}'''
SUITE = [('', ''), ('', ''), ('marche_trois_rivieres', 'Lire'), ('marche_trois_rivieres_peu_commun', 'Discuter'), ('fontaine_marche', 'Répondre'), ('train_canne', 'Comprendre'), ('riviere_peres', 'Trier'), ('marche_trois_rivieres', 'Expliquer'), ('datcha', 'Apaiser'), ('recolte_cacao_rare', 'Lire'), ('', 'Répondre'), ('mamelles', 'Imaginer'), ('chalands', 'Écrire'), ('fontaine_marche', 'Regarder'), ('', 'Raconter'),
         ('marche_trois_rivieres', 'Planter'), ('traversee', 'Observer'), ('cabrouets', 'Jouer'), ('les_saintes_rare', 'Découvrir'), ('', 'Sortir'), ('', '')]
import adultes; adultes.CSS += CSS_B1
SUITE.insert(17, ('les_saintes', 'Se souvenir'))
ecrire(ICI, pages, 'Klavyé Kréyòl B1, n° 4', SUITE, 'b1', range(1, 23))
