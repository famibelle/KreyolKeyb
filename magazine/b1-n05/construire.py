#!/usr/bin/env python3
"""Numéro 5 du magazine pour adultes qui discutent (B1), le port et le charbon : écrit index.html (20 pages A4).

    python3 magazine/fabriquer.py b1-n05

Les phrases en kréyòl sont écrites pour le magazine (kr()), sauf deux, relevées dans le corpus Potomitan (cite()).
Le livre montre des porteuses de charbon à Fort-de-France, et les quais à Pointe-à-Pitre : le numéro le dit.
"""
import sys
from pathlib import Path
ICI = Path(__file__).resolve().parent
sys.path.insert(0, str(ICI.parent))
from adultes import *
from chabon import *
from chabon import _g
from antan import photo, reponses
pages = []
SUJETS.update({'Six phrases pour le dire': ('livre', '#C9853A', 23), 'Le compte est faux': ('bulle', '#C41627', 25), 'Qui, et que': ('loupe', '#0E5C73', 25), 'Un mot, ou rien ?': ('crayon', '#E8A02E', 25), 'Du quai au navire': ('loupe', '#0E5C73', 25),
               'Des mots justes': ('bulle', '#C41627', 25), 'Relier ses raisons': ('bulle', '#C41627', 25), 'Une lettre qui obtient': ('crayon', '#E8A02E', 25), 'Onze mots du numéro': ('crayon', '#E8A02E', 25)})
def ph(p, fr): return f'{KR(p)}<small>{fr}</small>'
quai = lambda y, h=40: f'<path d="M-2 {y}H214V{y+h}H-2Z" fill="#8C7F72"/><path d="M-2 {y}H214V{y+2.6}H-2Z" fill="#B3A697"/>' + ''.join(f'<path d="M{a} {y+2.6}v{h}" stroke="#6E6358" stroke-width=".7" opacity=".6"/>' for a in range(6, 214, 22))
mer = lambda y, h=60: f'<path d="M-2 {y}Q50 {y-3} 105 {y}T214 {y-1}V{y+h}H-2Z" fill="#2E8FB3"/><path d="M-2 {y+9}Q50 {y+6} 105 {y+9}T214 {y+8}V{y+h}H-2Z" fill="#3FA6C0"/>'

# 1 couverture : le vapeur, le tas de charbon, une porteuse
pages.append(couverture(('#CFDDE0', '#9C1B1B', '#1C2A30'), 'Niveau B1', 'Le magazine pour discuter en kréyòl guadeloupéen', 'N° 5 · Mensuel · Gratuit', 'Le port et le charbon', ["Nommer l'injustice, sans crier", 'Dire « qui », et dire « que »', 'An tan lontan : les quais de Pointe-à-Pitre'], 'les_saintes_haut', 74,
    mer(206) + batho(76, 220, 1.22, False) + quai(252, 60) + tas(66, 266, 1.9, 82, 38, 52) + potez(156, 290, 1.12, 1) + pannyé_(34, 288, 1.25) + pannyé_(82, 291, 1.25, False)))

# 2 édito et sommaire
SOM = [(3, 'Juste, pas juste', 'Six phrases pour le dire'), (4, 'Pour ou contre', 'Parler tout de suite ?'), (5, 'À deux voix', 'Le compte est faux'), (6, 'La règle du numéro', 'Qui, et que'), (7, 'À vous de choisir', 'Un mot, ou rien ?'), (8, 'Expliquer', 'Du quai au navire'), (9, 'Le bon ton', 'Des mots justes'),
       (10, 'Lecture', 'Le compte de Sidoni'), (12, 'Convaincre', 'Relier ses raisons'), (13, "À vous d'écrire", 'Une lettre qui obtient'), (14, 'An tan lontan', 'Les quais de Pointe-à-Pitre'), (16, 'La plante du mois', 'Kanpèch, le campêche'), (17, "L'animal du mois", 'Mori, la morue'),
       (18, 'Mémoire du pays', '1849 : qui a été payé ?'), (19, 'Mots croisés et solutions', 'Onze mots du numéro'), (20, 'La carte du numéro', 'Pwofitasyon'), (21, 'À ne pas rater', 'Le calendrier d\'avril'), (22, 'Notre application', 'Le défi du mois')]
for w in ('Kanpèch', 'Mori', 'Pwofitasyon'): kr(w)
pages.append('<div class="colonne">' + decor('riviere_peres_rare', 'width:100%;height:100%;display:block', '20% 100%') + svg('0 0 70 297', potez(35, 291, .73, 0), 'position:absolute;inset:0;width:70mm;height:297mm') + '</div>' + boite(76, 16, 122, 52, f'<div class="moien">{kr("Sa pa jis !")}</div><p class="gd">« Ce n\'est pas juste ! » Un enfant le crie, un adulte l\'explique. Ce mois-ci, vous descendez sur les quais, là où l\'on portait le charbon sur la tête. Et vous apprenez à dire ce qui ne va pas, avec des mots justes.</p>')
 + boite(76, 68, 122, 157, ''.join(f'<div class="som"><b><span>{p}</span></b><div><strong>{t}</strong><span>{s}</span></div></div>' for p, t, s in SOM), 'serre quinze')
 + boite(10, 18, 52, 74, "<h2>Vous saurez</h2><ul><li>dire qu'une chose est injuste</li><li>réclamer votre dû</li><li>préciser qui, et quoi</li><li>relier vos raisons</li></ul>", 'clair')
 + boite(10, 101, 52, 66, "<h2>Mode d'emploi</h2><p><b class='kc'>En rouge</b>, le kréyòl. Lisez d'abord sans la traduction.</p><p>Le crayon <span class='cr'>✎</span> signale un exercice. Solutions page 19, ou au bas de la page.</p>", 'clair', 'font-size:12.6pt;line-height:1.26')
 + mentions(226, 56, SOURCES, 'Lora et Source Sans 3', 76, 122, 'oursclair'))

# 3 six phrases
SIX = [('Sa pa jis.', "Ce n'est pas juste."), ('Menm travay, menm lajan.', 'À travail égal, salaire égal.'), ('Nou ni dwa palé.', 'Nous avons le droit de parler.'), ('Yo pa ka kouté-nou.', 'On ne nous écoute pas.'), ('Fò yo rèspèkté moun ki ka travay.', 'Il faut respecter ceux qui travaillent.'), ('Sa, sé pwofitasyon.', "Cela, c'est de l'abus.")]
SIX = [(a.replace('rèspèkté', 'respèkté'), b) for a, b in SIX]
MOTSF = [('jis', 'juste'), ('dwa', 'le droit'), ('rèspé', 'le respect'), ('travay', 'le travail'), ('lajan', "l'argent"), ('pwofitasyon', "l'abus, l'exploitation")]
DUR = [('Deux paies différentes', 2), ('On parle dans le vide', 4), ('On vous fait taire', 3)]
pages.append(rub('Juste, pas juste', 'Six phrases pour le dire', "Des phrases courtes, faites pour être dites debout, d'une voix calme. Apprenez-en une par jour.")
 + boite(12, 62, 120, 118, ''.join(f'<div class="ep" style="margin-bottom:3.6mm"><b>{i}</b><div><b class="kr" style="font-size:17pt">{kr(p)}</b><small>{f}</small></div></div>' for i, (p, f) in enumerate(SIX, 1)))
 + boite(140, 66, 58, 84, '<h2>Les mots clés</h2><table class="voc un">' + ''.join(f'<tr><td><b class="kr">{kr(a)}</b><small>{b}</small></td></tr>' for a, b in MOTSF) + '</table>', 'jaune')
 + boite(140, 160, 58, 60, f"<h2>Un mot fort</h2><p style='margin:0'>{KR('Pwofitasyon')} : quand le plus fort abuse de sa force. En 2009, une foule l'a crié dans la rue. Son histoire est page 20.</p>", 'clair')
 + boite(12, 230, 186, 51, '<h2><span class="cr">✎</span> Quelle phrase ? Écrivez son numéro</h2><div class="reg3">' + ''.join(f'<p class="lig">{a} : <i></i></p>' for a, _ in DUR) + f'</div><p class="lig" style="margin:0">Et vous ? {KR("Sa ki pa jis, sé")} <i></i></p>', 'exo'))

# 4 pour ou contre
POUR = [('Si ou pa di ayen, ayen pé ké chanjé.', 'Si tu ne dis rien, rien ne changera.'), ('Ou ni dwa mandé.', 'Tu as le droit de demander.'), ('Lè yonn ka palé, lézòt ka palé.', "Quand l'un parle, les autres parlent."), ('Pli ou ka atann, pli i rèd.', "Plus tu attends, plus c'est dur.")]
CONTRE = [('Fò ou sav tout biten avan.', "Il faut tout savoir d'abord."), ('Kolè pa ka édé-w.', 'La colère ne t\'aide pas.'), ('Yo pé mété-w dèwò.', 'On peut te mettre dehors.'), ('Dèmen, tèt a-w ké pli kalm.', 'Demain, ta tête sera plus calme.')]
AVIS = [('Ékri sa ou vwè.', 'Écris ce que tu as vu.'), ('Annou ay ansanm.', 'Allons-y ensemble.'), ('Mandé sendika-la.', 'Demande au syndicat.')]
col = lambda x, t, l, cls: boite(x, 118, 90, 90, f'<h2>{t}</h2>' + ''.join(f'<p>{ph(a, b)}</p>' for a, b in l), 'avis ' + cls)
pages.append(rub('Pour ou contre', 'Parler tout de suite ?', "Nina l'a découvert ce matin : pour le même travail, elle est moins payée.", h=97, pos='50% 100%',
      corps=pp(NINA, 26, 106, .92, geste='parler') + pp(LUDO, 188, 106, .9, inv=True) + pp(TITIN, 156, 106, .86, inv=True))
 + bulle(ph('An ka ay vwè-yo alè !', 'Je vais les voir maintenant !'), 'left:56mm;top:40mm;max-width:62mm', ('g', 10, 'bas', .75))
 + bulle(ph('Atann. Annou konté avan.', "Attends. Comptons d'abord."), 'left:78mm;top:66mm;width:56mm', ('d', 8, 'bas', .75))
 + col(12, 'Pour parler maintenant', POUR, 'pour') + col(108, 'Pour attendre un peu', CONTRE, 'contre')
 + boite(12, 218, 90, 63, '<h2>Et entre les deux ?</h2>' + ''.join(f'<p>{ph(a, b)}</p>' for a, b in AVIS), 'jaune avis')
 + boite(108, 218, 90, 63, "<h2>Jouez à deux</h2><p>Un collègue est toujours servi le dernier. Une voisine paie deux fois. Un enfant est puni pour un autre.</p><p style='margin:0'>L'un veut parler tout de suite, l'autre veut attendre. Au bout de deux minutes, échangez.</p>", 'clair', 'font-size:12.6pt;line-height:1.27'))

# 5 à deux voix : réclamer
ENT = [('g', 'Bonjou Misyé. An ni pou palé ba-w.', "Bonjour Monsieur. J'ai à vous parler."), ('d', 'Bonjou Ludo. Ka ki ni ?', 'Bonjour Ludo. Que se passe-t-il ?'),
       ('g', 'Sé lajan-la ou ban-mwen la. I manké on jou.', "C'est l'argent que vous m'avez donné. Il manque un jour."), ('d', 'On jou ? Ou sèten ?', 'Un jour ? Tu es sûr ?'),
       ('g', 'Wi. An travay senk jou, ou péyé-mwen kat.', "Oui. J'ai travaillé cinq jours, vous m'en avez payé quatre."), ('d', 'Kité-mwen gadé... Ou ni rézon.', 'Laisse-moi regarder… Tu as raison.'), ('g', 'Mèsi. Ki lè an pé pasé chèché-y ?', 'Merci. Quand puis-je passer le chercher ?')]
QENT = [('Un salut', 'Bonjou Misyé.'), ('Un fait, un seul', 'I manké on jou.'), ('Un compte précis', 'Senk jou, kat péyé.'), ('Une date', 'Ki lè ?')]
for _, b in QENT: kr(b)
pages.append(rub('À deux voix', 'Le compte est faux', "Ludo a travaillé sur un chantier. L'enveloppe est trop légère. Lisez, puis échangez les rôles.")
 + boite(12, 60, 186, 142, ''.join(f'<p class="{q}">{kr(a).replace("...", "…")}<small>{b}</small></p>' for q, a, b in ENT), 'sms')
 + boite(12, 212, 90, 69, '<h2>Ce que Ludo a bien fait</h2><table class="voc">' + ''.join(f'<tr><td style="color:#1A1A1A;font-weight:400">{a}</td><td>{KR(b)}</td></tr>' for a, b in QENT) + '</table>', 'jaune', 'font-size:12.6pt')
 + boite(108, 212, 90, 69, f'<h2><span class="cr">✎</span> À votre tour</h2><p>On vous a vendu un panier de cinq mangues. Il y en a quatre.</p><p class="lig" style="margin:0">{KR("Pannyé-la ou vann-mwen la,")} <i></i></p><p class="lig" style="margin:0"><i></i></p><p class="lig" style="margin:0">{KR("An ni pou")} <i></i></p>', 'exo', 'font-size:12.8pt;line-height:1.25'))

# 6 la règle : ki, ou rien
vb = lambda t: re.sub(r'\bki\b', r'<span class="vb">ki</span>', t)
REGLE = [(vb(kr('Fanm-la ki ka pòté chabon-la las.')), 'La femme <b>qui</b> porte le charbon est fatiguée.'), (kr('Chabon-la i ka pòté la lou.').replace('Chabon-la i', 'Chabon-la <span class="vb" style="display:inline-block;width:9mm;height:5mm;vertical-align:-1mm;border:.35mm dashed currentColor"></span> i'), "Le charbon <b>qu'</b>elle porte est lourd.")]
CIT = [(cite('Film-la nou ka palé la té two long.'), 'Le film dont nous parlons était trop long.'), (cite('Moun ka di sa yo vlé'), 'Les gens disent ce qu\'ils veulent.')]
EXO = [('La femme qui parle est ma mère.', 'Fanm-la ki ka palé la sé manman an mwen.'), ('Le panier que tu portes est lourd.', 'Pannyé-la ou ka pòté la lou.'), ("L'homme qui compte ment.", 'Nonm-la ki ka konté la ka manti.'), ('Je veux ce que tu as promis.', 'An vlé sa ou té di an té ké ni.')]
EXO[3] = ('Dis ce que tu as vu.', 'Di sa ou vwè.')
for _, b in EXO: kr(b)
pages.append(rub('La règle du numéro', 'Qui, et que', f"Pour accuser juste, il faut désigner juste : la femme <b>qui</b> porte, le panier <b>que</b> l'on compte.")
 + boite(12, 62, 186, 64, ''.join(f'<div><p class="kr">{a}</p><small>{f}</small></div>' for a, f in REGLE) + ''.join(f'<div><p class="kr">{a}</p><small>{f}</small><small class="sig">Corpus Potomitan</small></div>' for a, f in CIT), 'quatre petit')
 + boite(12, 136, 58, 145, f"<h2>Trois repères</h2><p><b>« Qui » se dit {KR('ki')}.</b> Il remplace la personne ou la chose qui agit : {KR('moun ki ka travay')}, ceux qui travaillent.</p><p><b>« Que » ne se dit pas.</b> On passe tout droit : {KR('pannyé-la ou vwè la')}, le panier que tu as vu. Souvent, un petit {KR('la')} ferme la parenthèse.</p><p style='margin:0'><b>« Ce qui », « ce que » :</b> {KR('sa ki')}, et {KR('sa')} tout seul. {KR('Sa ki rèd')}, ce qui est dur. {KR('Sa ou vlé')}, ce que tu veux.</p>", 'jaune')
 + boite(76, 136, 122, 124, "<h2><span class=\"cr\">✎</span> Dites-le en kréyòl</h2>" + '<p style="margin:0 0 1.6mm">Demandez-vous d\'abord : <b>qui</b>, ou <b>que</b> ?</p>' + ''.join(f'<p class="q1"><b>{i}.</b> {a}</p><p class="lig"><i></i></p>' for i, (a, _) in enumerate(EXO, 1)), 'exo rem')
 + boite(76, 265, 122, 16, '<div>' + ' &nbsp; '.join(f'<b>{i}</b> {b}' for i, (_, b) in enumerate(EXO, 1)) + '</div>', 'inv'))

# 7 choisir : ki, ou rien
TRI = [('Sé Ludo', 'konté sé pannyé-la.', 'ki'), ('Lajan-la', 'ou ban-mwen la pa bon.', '0'), ('Moun', 'ka palé fò pa toujou ni rézon.', 'ki'), ('Mi papyé-la', 'yo mandé-mwen siyé la.', '0'),
       ('Sé yo', 'ka lévé avan solèy-la.', 'ki'), ('Di-nou sa', 'pasé yè.', 'ki'), ('An pa ka konprann sa', 'ou ka di la.', '0'), ('Travay-la', 'nou ka fè la rèd.', '0')]
for a, b, m in TRI: kr(f'{a} {"ki " if m == "ki" else ""}{b}')
SUI = [('Moun an ka rèspèkté, sé moun ki', 'Les gens que je respecte, ce sont ceux qui…'), ('Sa an pa enmé, sé', "Ce que je n'aime pas, c'est…"), ('Travay-la an té vlé fè la, sé', 'Le travail que je voulais faire, c\'est…')]
SUI[0] = ('Moun an enmé, sé moun ki', "Les gens que j'aime, ce sont ceux qui…")
QUES = [('Kilès ?', 'Tala ki asi tab-la.'), ('Ki moun ?', 'Nonm-la ki doubout la.'), ('Ki pannyé ?', 'Pannyé-la ou pòté la.')]
for a, b in QUES: kr(a); kr(b)
pages.append(rub('À vous de choisir', 'Un mot, ou rien ?', f"Qui agit ? Si c'est le mot d'avant, écrivez {KR('ki')}. Sinon, laissez la place vide : barrez-la.")
 + boite(12, 62, 186, 122, f'<h2><span class="cr">✎</span> Écrivez {kr("ki")}, ou barrez</h2><div class="tria">' + ''.join(f'<p><b class="nn">{i}</b><span style="line-height:1.5">{KR(a)} <i class="trou" style="border:0;border-bottom:.4mm solid #4A4234"></i> {KR(b)}</span></p>' for i, (a, b, _) in enumerate(TRI, 1)) + f'</div><p style="margin:3mm 0 0;font-size:12pt">Pour vous aider : {KR("palé fò")}, parler fort ; {KR("papyé")}, le papier ; {KR("siyé")}, signer.</p>', 'exo')
 + boite(12, 194, 122, 87, '<h2><span class="cr">✎</span> Continuez librement</h2>' + ''.join(f'<p class="lig" style="margin:0">{KR(a)} <i></i></p><p style="margin:0 0 3mm"><small>{f}</small></p>' for a, f in SUI), 'exo')
 + boite(140, 194, 58, 87, '<h2>Lequel ? Qui ?</h2><table class="voc un">' + ''.join(f'<tr><td><b>{a}</b><b class="kr">{b}</b></td></tr>' for a, b in QUES) + f'</table><p style="margin:2mm 0 0;font-size:12pt;line-height:1.24">{KR("tala")} : celui-ci, celle-ci. On montre, et l\'on précise.</p>', 'jaune'))

# 8 expliquer : du quai au navire
vg = lambda d: svg('-44 -46 88 50', d)
flo = '<path d="M-60-6Q-40-9-20-6T20-6T60-6V10H-60Z" fill="#3FA6C0"/>'
ETAPES = [(KR('Bato-la rivé.'), 'Le navire est arrivé.', batho(0, 0, .42) + flo), (KR('Yo ka plen pannyé-la.'), 'On remplit le panier.', tas(-19, 1, .62) + pannyé_(20, 1, 1.05)), (KR('Fanm-la ka mété-y asi tèt a-y.'), 'La femme le met sur sa tête.', _g(potez(0, 0, 1, 1), 0, 34, .56)),
          (KR('I ka monté asi planch-la.'), 'Elle monte sur la planche.', flo + planch(-38, 0, 34, -20, 4) + _g(potez(0, 0, 1, 2), -4, -9, .25)), (KR('I ka lagé chabon-la.'), 'Elle verse le charbon.', '<path d="M-44-16H44V4H-44Z" fill="#22343F"/><path d="M-44-16H44V-12.6H-44Z" fill="#F6EEDD"/>' + _g(pannyé_(0, 0, .9), -6, -26, 1, 118) + _g(blocs(26, 10, 14, 5), 12, -15)), (KR('I ka viré chèché on dòt.'), 'Elle retourne en chercher un autre.', _g(potez(0, 0, 1, 0, False, True), 0, 34, .56))]
FAIT = [('Bato-la ___ : annou lévé !', 'rivé', 'Le navire est arrivé : debout !'), ('Pannyé-la ___ : pa mété ayen ankò.', 'plen', "Le panier est plein : n'ajoute plus rien."), ('Chaj-la ___ : vini édé-mwen !', 'lou', 'La charge est lourde : viens m\'aider !')]
for a, b, _ in FAIT: kr(a.replace('___', b))
LIEN = [('do', 'le dos'), ('kou', 'le cou'), ('lanmen', 'la main'), ('pousyè', 'la poussière'), ('chaj', 'la charge')]
pages.append(rub('Expliquer', 'Du quai au navire', "Un vapeur a faim de charbon. Six phrases pour dire comment on le nourrissait, panier par panier.")
 + ''.join(f'<div class="et" style="left:{13+63*(i%3)}mm;top:{64+58*(i//3)}mm;width:58mm;height:53mm"><i>{i+1}</i>{vg(d)}<p style="font-size:12.6pt">{a}</p><small>{b}</small></div>' for i, (a, b, d) in enumerate(ETAPES))
 + boite(12, 190, 112, 91, f'<h2><span class="cr">✎</span> Où en est-on ?</h2><p>Complétez avec {KR("lou")}, {KR("plen")} ou {KR("rivé")}.</p>' + ''.join(f'<p style="margin:0;line-height:1.3">{i}. {KR(a.split("___")[0].strip())} <i class="trait"></i> : <span class="kr" style="font-weight:700">{kr(a.split("___")[1].strip(" :"))}</span></p><p style="margin:0 0 2.6mm"><small>{(lambda t: t[0].upper() + t[1:])(f.split(":")[1].strip())}</small></p>' for i, (a, _, f) in enumerate(FAIT, 1)), 'exo', 'font-size:12.8pt')
 + boite(130, 190, 68, 91, '<h2>Le corps au travail</h2><table class="voc">' + ''.join(f'<tr><td>{kr(a)}</td><td>{b}</td></tr>' for a, b in LIEN) + "</table><p style='margin:3mm 0 0'>À Fort-de-France, chaque panier pesait de 25 à 50 kilos. Essayez déjà de porter un pack d'eau sur la tête.</p>", 'jaune', 'font-size:12.6pt;line-height:1.27'))

# 9 le bon ton
DOUX = [('Zòt sé volè !', 'Vous êtes des voleurs !', 'An konté karant, ou ékri trant.', "J'ai compté quarante, vous avez écrit trente."), ('Ou pa janmen ka kouté !', "Tu n'écoutes jamais !", 'Kité-mwen fin palé, souplé.', "Laisse-moi finir de parler, s'il te plaît."), ('Sé toujou menm biten !', "C'est toujours pareil !", 'Sa rivé twa fwa mwa-lasa.', "C'est arrivé trois fois ce mois-ci.")]
SIT = [("On vous a payé un jour de moins.", 'An travay senk jou, pa kat.'), ('On parle à votre place.', 'Kité-mwen réponn, souplé.'), ("Un collègue n'ose pas y aller.", 'Vini, nou ké ay ansanm.'), ('On vous presse de signer.', 'An ké li-y avan an siyé-y.'), ('On vous donne raison.', 'Mèsi. An ka konté asi-w.')]
OS = [2, 4, 0, 3, 1]; CS = {k: 'abcde'[i] for i, k in enumerate(OS)}
pages.append(rub('Le bon ton', 'Des mots justes', "Un reproche se discute. Un chiffre, une date, un fait : voilà qui se discute moins.")
 + boite(12, 62, 186, 66, '<table class="doux"><tr><th>Cela ferme la porte</th><th>Cela oblige à répondre</th></tr>' + ''.join(f'<tr><td><s>{kr(a)}</s><small>{b}</small></td><td>{ph(c, d)}</td></tr>' for a, b, c, d in DOUX) + '</table>')
 + boite(12, 138, 186, 92, '<h2><span class="cr">✎</span> Que dites-vous ?</h2><div class="situ"><div>' + ''.join(f'<p><b class="nn">{i}</b>{a}<i></i></p>' for i, (a, _) in enumerate(SIT, 1)) + '</div><div>' + ''.join(f'<p><b class="nn">{"abcde"[i]}</b>{KR(SIT[k][1])}</p>' for i, k in enumerate(OS)) + '</div></div>', 'exo')
 + boite(12, 238, 186, 43, f'<h2>Le proverbe</h2><p style="font-size:17pt;line-height:1.28;margin:0 0 1mm">{KR("Ravèt pa ni rézon douvan poul.")}</p><p style="margin:0">Le cafard n\'a pas raison devant la poule. Le faible a beau avoir raison, le fort le mange. Est-ce une plainte, ou un conseil ? Un cafard seul, peut-être. Et cent cafards ?</p>', 'jaune'))

# 10-11 lecture : un récit écrit pour le magazine
R = lambda t: f'<b class="kr">{kr(t)}</b>'
RECIT = [("L'appel", "Il fait encore nuit. Au loin, un navire siffle. Dans la rue, une voix : " + R('Bato-la rivé !') + " Sidoni attache son mouchoir, réveille sa fille aînée, et descend. " + R('Sé fanm-la ki ka pòté chabon-la ja la.') + " Personne ne dort, un jour de bateau."),
         ('La planche', "Le premier panier est toujours le plus lourd. " + R('Pa gadé dlo-la') + ", dit une ancienne, " + R('gadé do a moun ki douvan-w la.') + " La planche plie. Sidoni monte, verse, redescend. Sur sa robe claire, la poussière dessine une carte."),
         ('Trente, ou quarante', "Le soir, un homme écrit dans un cahier. " + R('Trant pannyé') + ", dit-il sans lever la tête. Sidoni ne bouge pas. " + R('An pòté karant.') + " L'homme soupire. " + R('Sa an ékri la, i ékri.') + " Elle répond doucement : " + R('Sa ou ékri la, sé pa sa an pòté.')),
         ('La file', "Derrière elle, une voix : " + R('An konté épi-y. Karant.') + " Puis une autre. Puis dix. Plus personne n'avance. " + R('Nou pa ka pati toutan ou pa réglé sa.') + " L'homme regarde la file, le navire, son cahier. Il raye, il écrit. " + R('Mèsi, Misyé') + ", dit Sidoni. " + R('Sé pa on kado. Sé sa ou dwèt-mwen.'))]
GLO = [('rivé', 'arriver'), ('dlo', "l'eau"), ('do', 'le dos'), ('douvan', 'devant'), ('trant', 'trente'), ('karant', 'quarante'), ('ékri', 'écrire'), ('konté', 'compter'), ('toutan', 'tant que'), ('réglé', 'régler'), ('kado', 'le cadeau'), ('dwèt', 'devoir')]
RT = nfc(' '.join(nu(b) for _, b in RECIT)).lower()
for a, _ in GLO: assert nfc(a) in RT, a; kr(a)
QL = [("Qu'annonce la voix, dans la rue ?", 'bato-la rivé'), ("Que faut-il regarder, sur la planche ?", 'do a moun ki douvan-w la'), ("Combien l'homme a-t-il écrit ?", 'trant pannyé'), ('Combien Sidoni en a-t-elle porté ?', 'karant'), ("« Ce que tu me dois », c'est…", 'sa ou dwèt-mwen')]
for _, b in QL: assert nfc(b) in RT, b; kr(b)
pages.append(rub('Lecture', 'Le compte de Sidoni', h=109, corps=mer(66, 60) + batho(152, 78, .74) + quai(88, 40) + tas(188, 100, .8) + potez(34, 107, .42, 2) + potez(60, 107, .42, 3) + potez(86, 107, .42, 0) + potez(112, 107, .42, 1), pos='50% 40%')
 + boite(12, 118, 122, 164, ''.join(f'<h3>{a}</h3><p>{b}</p>' for a, b in RECIT) + '<p class="src">Sidoni est inventée. Ce récit a été écrit pour le magazine.</p>', 'recit')
 + boite(140, 122, 58, 156, '<h2>Les mots nouveaux</h2><table class="voc un">' + ''.join(f'<tr><td><b class="kr">{a}</b><small>{b}</small></td></tr>' for a, b in GLO) + '</table>', 'clair glo'))
pages.append(bandeau(92, corps='<path d="M0 0H210V96H0Z" fill="#10202A" opacity=".16"/>' + pp(TITIN, 52, 88, .95) + pp(NINA, 104, 88, .95, geste='parler') + pp(LUDO, 156, 88, .95, inv=True), pos='50% 60%')
 + boite(12, 100, 186, 84, '<h2><span class="cr">✎</span> Répondez avec les mots du texte</h2>' + ''.join(f'<p class="lig">{i}. {q} <i></i></p>' for i, (q, _) in enumerate(QL, 1)), 'exo')
 + boite(12, 194, 122, 87, '<h2><span class="cr">✎</span> Vous êtes dans la file</h2><p>Vous avez vu Sidoni monter et descendre. Dites-le.</p>' + ''.join(f'<p class="lig">{KR(a)} <i></i></p>' for a in ['Misyé, an vwè', 'Fanm-la ki douvan-mwen la', 'Si ou pa réglé sa, nou', 'Sa nou vlé, sé']), 'exo')
 + boite(140, 194, 58, 87, "<h2>Discutez-en</h2><p>L'homme au cahier s'est-il trompé, ou a-t-il triché ?</p><p>Qui a gagné : Sidoni, ou la file ?</p><p style='margin:0'>Et le lendemain, à votre avis, qui tient le cahier ?</p>", 'jaune'))

# 12 convaincre : relier ses raisons
SI = [('An vini davwa sa pa jis.', "Je suis venu parce que ce n'est pas juste."), ('An ka kouté-w, mé an pa dakò.', "Je t'écoute, mais je ne suis pas d'accord."), ('Pa siyé san ou li.', 'Ne signe pas sans avoir lu.')]
MOIT = [('Nou ka travay menm jan,', 'mé yo ka péyé-nou mwens.', 'Nous travaillons pareil, mais on nous paie moins.'), ('An pa siyé papyé-la', 'davwa an pa li-y.', "Je n'ai pas signé le papier parce que je ne l'ai pas lu."), ('I ka lévé avan solèy-la', 'pou timoun a-y pé manjé.', 'Elle se lève avant le soleil pour que ses enfants puissent manger.'), ('Nou tout rété doubout,', 'alòs yo kouté-nou.', 'Nous sommes tous restés debout, alors on nous a écoutés.'), ('Pa pati', 'san ou konté lajan a-w.', 'Ne pars pas sans avoir compté ton argent.')]
for a, _ in SI: kr(a)
for a, b, _ in MOIT: kr(f'{a} {b}')
OM = [3, 0, 4, 2, 1]
LI = r'\b(davwa|mé|san|pou|alòs)\b'
sm = lambda t: re.sub(LI, r'<span class="vb">\1</span>', t)
pages.append(rub('Convaincre', 'Relier ses raisons', "Une phrase seule affirme. Deux phrases reliées expliquent. Cinq petits mots font le travail.")
 + boite(12, 62, 186, 62, f'<h2>{kr("Davwa, mé, san")}</h2><table class="deux">' + ''.join(f'<tr><td><b class="kr">{sm(kr(a))}</b></td><td>{b}</td></tr>' for a, b in SI) + '</table>', 'clair')
 + boite(12, 134, 186, 88, '<h2><span class="cr">✎</span> Reliez les deux moitiés</h2><div class="moit"><div>' + ''.join(f'<p><b class="nn">{i}</b><span class="kr">{KR(a)}</span><u></u></p>' for i, (a, *_ ) in enumerate(MOIT, 1)) + '</div><div>' + ''.join(f'<p><u></u><span class="kr">{KR(MOIT[k][1])}</span><b class="nn">{"abcde"[i]}</b></p>' for i, k in enumerate(OM)) + '</div></div>', 'exo serremoit')
 + boite(12, 232, 90, 49, "<h2>C'est écrit depuis 1951</h2><p style='margin:0;line-height:1.26'>Cette année-là, l'Organisation internationale du travail adopte un texte sur l'égalité de salaire entre hommes et femmes, « pour un travail de valeur égale ».</p>", 'jaune', 'font-size:12.6pt')
 + boite(108, 232, 90, 49, f'<h2><span class="cr">✎</span> Et vous ?</h2><p class="lig">{KR("An pa dakò davwa")} <i></i></p><p class="lig"><i></i></p>', 'exo'))

# 13 écrire une lettre
KIT = [('Saluer, et dire pourquoi', [('An ka ékri-w pou on biten ki pa bon.', "Je vous écris pour une chose qui ne va pas.")]), ('Le fait', [('Lajan-la ou ban-mwen la pa bon.', "L'argent que vous m'avez donné n'est pas le bon."), ('An travay senk jou.', "J'ai travaillé cinq jours.")]),
       ('Ce que vous voulez', [('Sa an vlé, sé lajan a jou-lasa.', "Ce que je veux, c'est l'argent de ce jour-là.")]), ('La suite', [('An ka atann répons a-w avan vandrèdi.', "J'attends votre réponse avant vendredi.")])]
PLAN = ['À qui écrivez-vous, et pourquoi ?', "Que s'est-il passé ? Quel jour ?", 'Que voulez-vous ?', 'Pour quand ?']
pages.append(rub("À vous d'écrire", 'Une lettre qui obtient', "Une facture fausse, un voisin bruyant, une paie incomplète. Courte, précise, polie : elle sera lue.")
 + boite(12, 62, 78, 150, '<h2>Des phrases toutes prêtes</h2>' + ''.join(f'<h3>{t}</h3>' + ''.join(f'<p>{ph(a, b)}</p>' for a, b in l) for t, l in KIT), 'jaune avis kit')
 + boite(96, 62, 102, 219, '<h2><span class="cr">✎</span> Votre brouillon</h2>' + ''.join(f'<p style="margin:0"><b>{i}. {q}</b></p>' + '<p class="lig large"><i></i></p>' * n for i, (q, n) in enumerate(zip(PLAN, (3, 6, 3, 3)), 1)), 'exo')
 + boite(12, 222, 78, 59, f"<h2>Avant d'envoyer</h2><p style='margin:0'>Soulignez les faits, barrez les reproches. Reste-t-il quelque chose ? C'est votre lettre. Gardez-en une copie, avec la date.</p>", 'clair'))

# 14-15 an tan lontan. Le fond vient du livre de Medhi, p. 20, 21, 26 et 27 (magazine/LIEUX.md) : les faits, redits avec nos mots.
AN = [('Ola tout chabon-la ?', 'Où est tout le charbon ?', 'Bò dlo-la, anba pyébwa-la'), ('Ka ki ka sòti an tè-la pou ay asi bato-la ?', "Qu'est-ce qui relie la terre au navire ?", 'Dé planch'), ('Adan ki biten yo ka vann chabon-la ?', 'Dans quoi vend-on ce charbon ?', 'Adan sak')]
AN[1] = ('Kijan ou ka monté asi bato-la ?', 'Comment monte-t-on sur le navire ?', 'Asi on planch')
for a, _, r in AN: kr(a); kr(r)
F_, G_ = 'font-size:13.4pt;line-height:1.29', 'font-size:14.2pt;line-height:1.3'
pages.append(rub('An tan lontan', 'Les quais de Pointe-à-Pitre', "Avant l'avion, tout arrivait par ici : la vaisselle, la morue, les nouvelles, et ceux que l'on n'attendait plus.")
 + photo('terrailles', 12, 62, 108, 149.5, '« Guadeloupe. Pointe-à-Pitre, débarquement de terrailles ».')
 + boite(126, 66, 72, 84, f"<h2>Regardez bien</h2><p>Des dizaines de pots et de jarres couvrent les pavés. Les « terrailles », ce sont ces poteries de terre, déchargées du voilier.</p><p>Deux femmes en robe claire se tiennent au milieu. L'une porte un récipient. Derrière elles, deux autres silhouettes.</p><p style='margin:0'>Cherchez les échelles de corde, dans le gréement. Qui monte là-haut ?</p>", 'jaune', F_)
 + boite(126, 160, 72, 56, "<h2>Une île, un port</h2><p style='margin:0'>Le quai est la fenêtre du pays. Des cris, des charges qui balancent, des buvettes tout autour : on y travaille, on y attend, on y rêve de partir.</p>", 'clair', F_)
 + boite(12, 228, 186, 50, "<h2>La vie en ce temps-là</h2><div style='columns:2;column-gap:8mm'><p>Le navire à vapeur est le progrès. Mais il mange du charbon, et ce charbon ne monte pas tout seul. Il y a quelqu'un au bout de chaque panier.</p><p style='margin:0'>Dès 1862, un parc à charbon s'installe à la pointe Fouillole, à Pointe-à-Pitre. Tournez la page : le voici, ou l'un de ses semblables.</p></div>", 'clair', F_))
pages.append('<i data-titre="Les quais de Pointe-à-Pitre, la suite" hidden=""></i>' + photo('depot-charbon', 12, 16, 90, 61.8, '« Pointe-à-Pitre (Guadeloupe). Dépôt de Charbon ».') + photo('marche-charbon', 108, 16, 90, 56.4, '« Pointe-à-Pitre. Marché au Charbon ».')
 + boite(12, 96, 90, 76, "<h2>Les porteuses de charbon</h2><p>À Fort-de-France, ce sont des femmes qui portent le charbon, un panier d'osier sur la tête. Un travail dur, mal payé, dans la poussière noire.</p><p style='margin:0'>Elles s'organisent, avec un syndicat et une caisse d'entraide. Depuis 2017, un rond-point de la ville porte leur nom.</p>", 'clair', F_)
 + boite(108, 96, 90, 76, "<h2>Et à Pointe-à-Pitre ?</h2><p>La photo montre le tas, les planches, le navire. Pas les gens qui portent. Nous n'avons pas trouvé leurs noms, ni leur récit.</p><p style='margin:0'>Votre famille en garde un ? Écrivez-nous. Au marché, c'est un autre charbon : le charbon de bois, en sacs, pour la cuisine.</p>", 'jaune', F_)
 + boite(12, 182, 186, 80, '<h2><span class="cr">✎</span> Regardez les deux photos, et répondez</h2><p>Quelques mots suffisent, en kréyòl.</p>' + reponses([(a, b) for a, b, _ in AN]) + f'<p class="lig" style="margin:0;flex-wrap:nowrap"><span style="white-space:nowrap;width:auto">4. À vous : {KR("Moun an pa ka vwè asi foto-la, sé")}</span> <i style="flex:1 1 0;min-width:0"></i></p>', 'exo', 'font-size:13.4pt;line-height:1.3')
 + '<div class="b" style="left:12mm;top:266mm;width:186mm;font-size:10.4pt;line-height:1.25;color:#4A4234"><b>Solutions :</b> ' + ' '.join(f'{i}. {r}.' for i, (*_, r) in enumerate(AN, 1)) + '</div>'
 + '<div class="b" style="left:12mm;top:277mm;width:112mm;font-size:7.6pt;line-height:1.25;color:#4A4234">Photos : cartes postales anciennes de Guadeloupe, pages 20, 21, 26 et 27 du livre. D\'après « Scènes des Antilles antan lontan », HC Éditions, 2009.</div>')

# 16 la plante du mois. Chaque fait a sa source dans LIEUX.md.
KP = [('kanpèch', 'le campêche'), ('pikan', "l'épine"), ('flè', 'la fleur'), ('myèl', "l'abeille"), ('bwa', 'le bois'), ('wouj', 'rouge'), ('chabon', 'le charbon')]
GEX = [('Ses fleurs sont jaunes et parfumées.', True), ('Le cœur du bois sert à teindre.', True), ('On en fait un bon charbon.', True), ("C'est un arbre des forêts humides.", False)]
pages.append(rub('La plante du mois', 'Kanpèch, le campêche', "Il pique, il parfume, il teint, il brûle. Peu d'arbres ont eu autant de métiers.", h=44, pos='50% 62%')
 + fenetre(12, 62, 186, 74, 'cabrouets', '<path d="M0 0H186V74H0Z" fill="#FFF6E0" opacity=".5"/><path d="M-2 60Q46 56 93 59T188 58V76H-2Z" fill="#A9A25A"/>' + kanpech(46, 68, .66) + tronçon(103, 69, .8) + sak(154, 70, .92), '50% 40%')
 + '<div class="nappe" style="left:74mm;top:70mm;width:30mm"><b>kanpèch</b>en fleur</div><div class="nappe" style="left:100mm;top:103mm;width:32mm"><b>bwa-la</b>le cœur est rouge</div><div class="nappe" style="left:170mm;top:72mm;width:24mm"><b>chabon</b>de bois</div>'
 + boite(12, 146, 112, 66, """<h2>Quatre métiers pour un arbre</h2><p><b>Teinturier.</b> Le cœur de son bois donne des rouges, des violets, des bleus et des noirs. Du XVIIe au XIXe siècle, on l'expédiait en Europe pour teindre les tissus.</p><p><b>Parfumeur.</b> En carême, ses fleurs jaunes embaument. Les abeilles en font un miel réputé.</p><p style="margin:0"><b>Gardien et charbonnier.</b> Ses branches piquent, et son bois donne un très bon charbon.</p>""", 'clair', 'font-size:12.4pt;line-height:1.27')
 + boite(130, 146, 68, 66, "<h2>Les mots de l'arbre</h2><table class=\"voc\">" + ''.join(f'<tr><td>{kr(a)}</td><td>{b}</td></tr>' for a, b in KP) + '</table>', 'jaune vserre', 'font-size:11.6pt')
 + boite(12, 219, 90, 25, """<h2>D'où vient-il ?</h2><p style="margin:0">Du Mexique et d'Amérique centrale. Chez nous, il aime les fourrés secs.</p>""", 'jaune', 'font-size:12.2pt;line-height:1.24')
 + boite(108, 219, 90, 25, """<h2>La date du mois</h2><p style="margin:0"><b style="font:700 13.4pt/1.1 Lora;color:var(--acc)">28 avril.</b> Journée mondiale de la sécurité et de la santé au travail.</p>""", 'clair', 'font-size:12.2pt;line-height:1.24')
 + boite(12, 251, 186, 30, '<h2><span class="cr">✎</span> Vrai (V) ou faux (F) ?</h2><div class="duo2" style="row-gap:0">' + ''.join(f'<p class="lig" style="margin:0;font-size:11.8pt;flex-wrap:nowrap;min-height:7.6mm"><span style="width:auto;flex:1">{i}. {a}</span><i style="flex:0 0 8mm"></i></p>' for i, (a, _) in enumerate(GEX, 1)) + '</div>', 'exo', 'padding-top:5mm;padding-bottom:1.6mm'))
for w in ('kanpèch', 'bwa-la', 'chabon'): kr(w)

# 17 l'animal du mois. Pas d'yeux sur l'animal (règle du propriétaire).
FOU = [('mori', 'la morue'), ('pwason', 'le poisson'), ('sèl', 'le sel'), ('frèt', 'froid'), ('akra', "l'accra"), ('chiktay', 'la chiquetaille'), ('fouyapen', "le fruit à pain")]
FEX = [('Elle la conserve', 'sèl'), ("L'eau où elle vit l'est", 'frèt'), ("Beignet de morue", 'akra'), ('Émiettée et pimentée', 'chiktay')]
for _, b in FEX: kr(b)
pages.append(rub("L'animal du mois", 'Mori, la morue', "Elle est de toutes nos tables, et n'a jamais nagé dans nos eaux.", h=44, pos='50% 70%')
 + photo('morue', 12, 62, 90, 58.4, '« Débarquement de la morue à Pointe-à-Pitre ».')
 + fenetre(108, 62, 90, 58.4, 'les_saintes_nuit', '<path d="M0 0H90V59H0Z" fill="#1F5F7C"/><path d="M0 0H90V16Q60 22 40 15T0 18Z" fill="#3B86A2"/>' + ''.join(fil(f'M{a} {b}q4-2 8 0', '#9CCBD8', .9, .6) for a, b in ((8, 8), (30, 11), (56, 7), (74, 11))) + mori(47, 33, .86) + mori(16, 50, .3) + mori(76, 50, .32, True))
 + boite(12, 138, 112, 78, """<h2>Une voyageuse du froid</h2><p>La morue vit dans l'Atlantique Nord. Un barbillon, sous le menton, lui fait sentir sa nourriture sur le fond.</p><p>Ouverte, salée, séchée, elle voyage sans pourrir. Dès le temps de l'esclavage, la moins bonne qualité part vers la Caraïbe, pour nourrir les personnes réduites en esclavage. La meilleure reste en Europe.</p><p style="margin:0">De cette part injuste, des cuisinières ont fait des merveilles : l'accra, la chiquetaille, le féroce. Le goût, lui, n'a pas été volé.</p>""", 'clair', 'font-size:12.6pt;line-height:1.28')
 + boite(130, 138, 68, 78, "<h2>Les mots de la morue</h2><table class=\"voc\">" + ''.join(f'<tr><td>{kr(a)}</td><td>{b}</td></tr>' for a, b in FOU) + '</table>', 'jaune', 'font-size:12pt')
 + boite(12, 224, 186, 21, """<h2>Trop pêchée</h2><p style="margin:0">Le 2 juillet 1992, le Canada ferme la pêche à la morue sur sa côte est : il n'en restait presque plus.</p>""", 'jaune', 'font-size:12.4pt;line-height:1.24')
 + boite(12, 252, 186, 29, '<h2><span class="cr">✎</span> En un mot de kréyòl</h2><div class="duo2" style="row-gap:0">' + ''.join(f'<p class="lig" style="margin:0"><span style="width:50mm">{i}. {a}</span><i></i></p>' for i, (a, _) in enumerate(FEX, 1)) + '</div>', 'exo', 'padding-top:4.6mm;padding-bottom:1.4mm'))

# 3 (encart) et 18 : le kio, et l'indemnité de 1849. Sources dans LIEUX.md.
import memoire; memoire.brancher()
from memoire import registre, encrier, kio
pages[2] += memoire.saviez(12, 182, 120, 38, 40, '#BFE0E6', '<path d="M-2 25Q10 22 22 25T44 25V40H-2Z" fill="#2E8FB3"/><path d="M-2 26H17V40H-2Z" fill="#6E5A46"/><path d="M-2 26H17V28.4H-2Z" fill="#A08A6A"/><path d="M30 28.6l3.4-1.8 2.6 1.6-1.4 2.4-3.8.2Z" fill="#E9C98A"/>' + kio(9.6, 26, .62),
    f'<p>Le héron vert s\'appelle ici <b>kio</b>, comme son cri. On en a vu pêcher avec un appât : un bout de pain sur l\'eau.</p><p style="margin:0">{KR("I ka atann pwason-la.")} Il attend le poisson.</p>', '12pt')
IND = [('Yo pa péyé moun', 'té ka travay.', 'ki'), ('Lajan-la', 'yo bay la pa jis.', 'rien'), ('Pa oubliyé sa', 'pasé la.', 'ki')]
for a, b, _ in IND: kr(a + ' ' + b)
pages.append(memoire.page('1849 : qui a été payé ?', "L'esclavage est aboli. Un an plus tard, l'État sort son argent. Regardez à qui il va.",
    ('rue_schoelcher_rare', '<path d="M-2-2H190V82H-2Z" fill="#10202A" opacity=".34"/><path d="M-2 62H190V82H-2Z" fill="#6A4225"/><path d="M-2 62H190V64.4H-2Z" fill="#A9703F"/>' + registre(76, 73, 1.12) + encrier(163, 74, .84)),
    [('lajan', "l'argent", 163, 71, 30)],
    ('Le compte de la liberté', "<p><b>27 avril 1848.</b> À Paris, un décret abolit l'esclavage. En Guadeloupe, la révolte gronde : le gouverneur proclame la liberté dès le 27 mai, avant même l'arrivée du texte.</p><p><b>30 avril 1849.</b> Une loi accorde une indemnité, pour toutes les colonies. Elle est réservée aux propriétaires, grands et petits.</p><p style='margin:0'>À ceux qui ont travaillé toute leur vie sans salaire, cette loi ne donne rien.</p>"),
    [('jis', 'juste'), ('lalwa', 'la loi'), ('lajan', "l'argent"), ('kont', 'le compte'), ('péyé', 'payer'), ('travay', 'le travail'), ('oubliyé', 'oublier')],
    ('Discutez-en', f"<p>Depuis 2021, des chercheurs du CNRS publient en ligne la liste des propriétaires indemnisés : <b>esclavage-indemnites.fr</b>. On peut y chercher un nom.</p><p style='margin:0'>Faut-il ouvrir ces registres ? {KR('Dapré mwen…')}</p>"),
    ('Écrivez ki, ou barrez', ''.join(f'<p style="margin:0;min-height:9.8mm">{i}. {KR(a)} <span class="trou" style="border-bottom:.35mm solid #4A4234"></span> {KR(b)}</p>' for i, (a, b, _) in enumerate(IND, 1)) + '<p style="margin:1mm 0 0;font-size:10.8pt">Qui agit ? Voyez page 7. ' + KR("oubliyé") + ' : oublier.</p>'),
    ' '.join(f'{i}. {r}.' for i, (*_, r) in enumerate(IND, 1)), corps='12.1pt', cadrage='50% 40%'))

# 19 mots croisés et solutions
DEF = dict(PWOFITASYON='Le mot de la carte, page 20', CHABON='Le vapeur en mange', PANNYÉ='On le porte sur la tête', KANPÈCH='Il pique, il teint, il brûle', MORI='Elle arrive salée', DWA='Nous avons celui de parler', PLANCH='Entre le quai et le navire', LAJAN="Il en manque, page 5", KARANT='Le compte de Sidoni', BATO='Il siffle avant le jour', LOU='Le panier plein')
for w in DEF: kr(w.lower())
GX, PX_, LX, HX = croise(DEF); num = numeros(PX_); assert len(PX_) == len(DEF) == 11, len(PX_)
VF_ = lambda l: num_l('V' if v else 'F' for _, v in l)
sol_ = S('Page 3', ' · '.join(str(n) for _, n in DUR)) + S('Page 7', num_l('ki' if k == 'ki' else 'rien' for *_, k in TRI)) + S('Page 8', num_l(b for _, b, _ in FAIT)) + S('Page 9', ' · '.join(f'<b>{i}</b> {CS[i-1]}' for i in range(1, 6)))
sol_ += S('Page 11', num_l(b for _, b in QL)) + S('Page 12', ' · '.join(f'<b>{i}</b> {"abcde"[OM.index(i-1)]}' for i in range(1, 6))) + S('Page 16', VF_(GEX)) + S('Page 17', num_l(b for _, b in FEX))
EC = min(9.6, 94 / LX, 92 / HX); L2 = min(56, 60*LX/HX)
pages.append(rub('Mots croisés', 'Onze mots du numéro', 'Avec les accents. Tous ces mots sont dans les pages précédentes.')
 + boite(12, 62, 100, 106, svg(f'-.5 -.5 {LX*10+1} {HX*10+1}', grille_croisee(GX, num), f'width:{LX*EC:.1f}mm;height:{HX*EC:.1f}mm;margin:0 auto'), 'cx')
 + boite(118, 64, 80, 104, '<h3>Horizontalement</h3>' + definitions(DEF, PX_, num, 'h') + '<h3 style="margin-top:3mm">Verticalement</h3>' + definitions(DEF, PX_, num, 'v'), 'clair df dfp', 'font-size:12.4pt')
 + boite(12, 177, 186, 104, '<h2>Les solutions</h2><div class="solp"><div>' + sol_ + '</div><div><h3>Page 19, à l\'envers</h3>' + svg(f'-.5 -.5 {LX*10+1} {HX*10+1}', grille_croisee(GX, num, True), f'width:{L2:.1f}mm;height:{L2*HX/LX:.1f}mm;transform:rotate(180deg)') + '</div></div>', 'jaune'))

# 20 la carte
carte_du_numero('pwofitasyon', 'chassecroise', 1)
pages.append(rub('La carte du numéro', 'Pwofitasyon', h=106, pos='0% 80%').replace('@D@', 'riviere_peres_rare')
 + carte_lue('pwofitasyon', 136, 42, 50, ('force', 'scene', 'nom', 'jeu', 'etoiles'))
 + legende(120, [('Le nombre : 11', 'Ses onze lettres.'), ('La scène', 'Un pont, la nuit.'), ('Le mot', KR('pwofitasyon')), ('Le jeu', 'Mo an plas.'), ('Quatre étoiles', 'Très rare.')], '10.6pt')
 + boite(12, 141, 122, 72, """<h2>Un mot qui a marché dans la rue</h2><p>Le français a « profiter », le kréyòl en a fait un mot plus lourd : l'abus, l'exploitation. Celui qui a la force s'en sert, et l'autre paie.</p><p>Le 20 janvier 2009, la Guadeloupe s'arrête. Une cinquantaine d'organisations marchent sous un même nom, <b>Liyannaj Kont Pwofitasyon</b>, contre la vie chère. La grève dure quarante-quatre jours.</p><p style="margin:0">Que l'on ait été pour ou contre, le mot est resté.</p>""", 'clair', 'font-size:12.4pt;line-height:1.27')
 + boite(140, 141, 58, 72, '<h2>À compter</h2>' + reperes_lieu([('44 jours', 'La grève de 2009.'), ('50', 'Environ : les organisations réunies.'), ('4 760e', 'Son rang dans le dictionnaire du clavier.')], 'var(--acc)'), 'jaune')
 + boite(12, 221, 90, 38, f"<h2>Le lieu</h2><p style='margin:0'>La Rivière des Pères, un quartier de Basse-Terre, d'après une carte postale ancienne : un pont, des galets, et l'eau.</p>", 'jaune', 'font-size:12.4pt;line-height:1.27')
 + boite(108, 221, 90, 38, "<h2>Où la gagner</h2><p style='margin:0'>Dans l'application, ouvrez l'onglet <b>Jé</b>, puis <b>Mo an plas</b>, niveau Facile.</p>", 'clair', 'font-size:12.4pt')
 + boite(12, 266, 186, 15, f"<p style='margin:0;font-size:12pt;line-height:1.2'><b>À retenir.</b> {KR('Pwofitasyon, sé lè moun ki ni fòs ka pran sa ki ta-w.')} L'abus, c'est quand celui qui a la force prend ce qui est à toi.</p>", 'jaune'))

# 22 l'application : touches comptées par clavier.js
PHRASE = 'Menm travay, menm lajan !'
import agenda; agenda.brancher()
pages.append(agenda.page('b1-n05'))
pages.append(promo('b1-n05', 'riviere_peres_rare', 'Dites-le bien,<br>dites-le en kréyòl.', 'Un clavier qui connaît les mots du kréyòl, et qui vous souffle la suite.',
    'Nina', svg('-16.5 -60 34 34', pp(NINA, 0, 0, 1)), f'<p class="kr">{kr("Ka an ka di-yo ?")}</p>', kr('Menm travay, menm') + ' <u>laj</u>',
    f'<p>Nina va voir son patron, et elle cherche ses mots. Aidez-la :</p><p>{KR(PHRASE)}</p><ol><li>Tapez les premières lettres.</li><li>Touchez le mot dès qu\'il apparaît.</li><li>Recommencez avec une phrase de la page 3.</li></ol>', 15, PHRASE,
    '<p><b>Le mois prochain :</b> des citoyens dans la rue</p><p>famibelle.github.io/KreyolKeyb</p>', pos='50% 100%'))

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
SUITE = [('', ''), ('', ''), ('place_victoire', 'Nommer'), ('rue_schoelcher', 'Discuter'), ('fontaine_marche', 'Réclamer'), ('memorial_acte', 'Comprendre'), ('chalands', 'Choisir'), ('hydravion', 'Expliquer'), ('datcha', 'Apaiser'), ('les_saintes_rare', 'Lire'), ('riviere_peres', 'Répondre'), ('place_victoire', 'Convaincre'), ('rue_schoelcher', 'Écrire'), ('chalands', 'Regarder'), ('', 'Raconter'),
         ('cabrouets', 'Planter'), ('les_saintes', 'Observer'), ('hydravion', 'Jouer'), ('riviere_peres_rare', 'Découvrir'), ('', 'Sortir'), ('', '')]
import adultes; adultes.CSS += CSS_B1
SUITE.insert(17, ('rue_schoelcher', 'Se souvenir'))
ecrire(ICI, pages, 'Klavyé Kréyòl B1, n° 5', SUITE, 'b1', range(1, 23))
