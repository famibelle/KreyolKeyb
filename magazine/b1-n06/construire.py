#!/usr/bin/env python3
"""Numéro 6 du magazine pour adultes qui discutent (B1), des citoyens dans la rue : écrit index.html (21 pages A4).

    python3 magazine/fabriquer.py b1-n06

Les phrases en kréyòl sont écrites pour le magazine (kr()), sauf trois, relevées dans le corpus (cite()).
"""
import sys
from pathlib import Path
ICI = Path(__file__).resolve().parent
sys.path.insert(0, str(ICI.parent))
from adultes import *
from lari import *
from lari import _g
from antan import photo, reponses
pages = []
SUJETS.update({'Six phrases pour vouloir': ('livre', '#C9853A', 23), 'Le bus du soir': ('bulle', '#C41627', 25), 'Vouloir que, pour que': ('loupe', '#0E5C73', 25), 'Qui doit agir ?': ('crayon', '#E8A02E', 25), "D'une idée à la rue": ('loupe', '#0E5C73', 25),
               'Demander sans menacer': ('bulle', '#C41627', 25), 'Dire pourquoi': ('bulle', '#C41627', 25), 'Un appel à marcher': ('crayon', '#E8A02E', 25), 'Onze mots du numéro': ('crayon', '#E8A02E', 25)})
def ph(p, fr): return f'{KR(p)}<small>{fr}</small>'

# 1 couverture : la foule de dos, face au fort, et ses pancartes
for w in ('Nou vlé', 'dlo !', 'bis-la !', 'Kouté-nou !'): kr(w)
pages.append(couverture(('#D9CBE6', '#8E1B2A', '#2A1C30'), 'Niveau B1', 'Le magazine pour discuter en kréyòl guadeloupéen', 'N° 6 · Mensuel · Gratuit', 'Des citoyens dans la rue', ['Dire ce que vous voulez, et pourquoi', 'Vouloir que, pour que : une règle légère', 'An tan lontan : la foule de Pointe-à-Pitre'], 'fort_delgres_haut_rare', 74,
    pankat(52, 222, 48, 23, .95, ('Nou vlé', 'dlo !'), r=-4) + pankat(158, 222, 48, 23, .95, ('Nou vlé', 'bis-la !'), c='#F2A81D', enc='#3A1A10', r=5) + foul(22, 188, 250, .74, 9, 1) + foul(4, 206, 300, 1.12, 7, 2) + pankat(105, 262, 62, 20, 1.02, ('Kouté-nou !',), c='#C41627', enc='#FFFDF5', t=10)))

# 2 édito et sommaire
SOM = [(3, 'Je veux, nous voulons', 'Six phrases pour vouloir'), (4, 'Pour ou contre', 'Marcher, ou écrire ?'), (5, 'À deux voix', 'Le bus du soir'), (6, 'La règle du numéro', 'Vouloir que, pour que'), (7, 'À vous de choisir', 'Qui doit agir ?'), (8, 'Expliquer', "D'une idée à la rue"), (9, 'Le bon ton', 'Demander sans menacer'),
       (10, 'Lecture', 'Le chemin de Flora'), (12, 'Convaincre', 'Dire pourquoi'), (13, "À vous d'écrire", 'Un appel à marcher'), (14, 'An tan lontan', 'La foule de Pointe-à-Pitre'), (16, 'La plante du mois', 'Kann, la canne à sucre'), (17, "L'animal du mois", 'Pipirit, le petit qui ose'),
       (18, 'Mémoire du pays', 'Mai 1967, à Pointe-à-Pitre'), (19, 'Mots croisés et solutions', 'Onze mots du numéro'), (20, 'La carte du numéro', 'Loraj'), (21, 'À ne pas rater', 'Le calendrier de mai'), (22, 'Notre application', 'Le défi du mois')]
for w in ('Kann', 'Pipirit', 'Loraj'): kr(w)
pages.append('<div class="colonne">' + decor('fort_delgres_rare', 'width:100%;height:100%;display:block', '20% 100%') + svg('0 0 70 297', silhouette(20, 288, .9, 1) + silhouette(51, 292, .95, 0) + pankat(35, 262, 46, 22, .9, ('Nou la !',), t=10), 'position:absolute;inset:0;width:70mm;height:297mm') + '</div>' + boite(76, 16, 122, 52, f'<div class="moien">{kr("Ka ou vlé ?")}</div><p class="gd">« Que veux-tu ? » Dans une foule, la question devient difficile : tout le monde est fâché, personne n\'a la même phrase. Ce mois-ci, vous dites ce que vous voulez, et pourquoi.</p>')
 + boite(76, 68, 122, 157, ''.join(f'<div class="som"><b><span>{p}</span></b><div><strong>{t}</strong><span>{s}</span></div></div>' for p, t, s in SOM), 'serre quinze')
 + boite(10, 18, 52, 74, "<h2>Vous saurez</h2><ul><li>dire ce que vous voulez</li><li>donner une raison, puis un but</li><li>demander sans menacer</li><li>appeler les autres à venir</li></ul>", 'clair')
 + boite(10, 101, 52, 66, "<h2>Mode d'emploi</h2><p><b class='kc'>En rouge</b>, le kréyòl. Lisez d'abord sans la traduction.</p><p>Le crayon <span class='cr'>✎</span> signale un exercice. Solutions page 19, ou au bas de la page.</p>", 'clair', 'font-size:12.6pt;line-height:1.26')
 + mentions(226, 56, SOURCES, 'Lora et Source Sans 3', 76, 122, 'oursclair'))
kr('Nou la !')

# 3 six phrases
SIX = [('Nou vlé yo kouté-nou.', 'Nous voulons qu\'on nous écoute.'), ('Fò sa chanjé.', 'Il faut que cela change.'), ('Nou la pou timoun an nou.', 'Nous sommes là pour nos enfants.'), ('Nou pa ka mandé on kado.', 'Nous ne demandons pas un cadeau.'), ('Ba-nou on répons.', 'Donnez-nous une réponse.'), ('Nou ké rété doubout.', 'Nous resterons debout.')]
MOTSF = [('vwa', 'la voix'), ('foul', 'la foule'), ('drapo', 'le drapeau'), ('défilé', 'le défilé'), ('grèv', 'la grève'), ('libèté', 'la liberté')]
DUR = [('On vous dit merci, au revoir', 5), ('On vous croit venus mendier', 4), ('On espère que vous partirez', 6)]
pages.append(rub('Je veux, nous voulons', 'Six phrases pour vouloir', "Dites-les seul, puis à plusieurs. Le même mot change de poids quand dix voix le portent.")
 + boite(12, 62, 120, 158, ''.join(f'<div class="ep" style="margin-bottom:10.4mm"><b>{i}</b><div><b class="kr" style="font-size:17pt">{kr(p)}</b><small>{f}</small></div></div>' for i, (p, f) in enumerate(SIX, 1)))
 + boite(140, 66, 58, 84, '<h2>Les mots clés</h2><table class="voc un">' + ''.join(f'<tr><td><b class="kr">{kr(a)}</b><small>{b}</small></td></tr>' for a, b in MOTSF) + '</table>', 'jaune')
 + boite(140, 160, 58, 60, f"<h2>Un mot de mai</h2><p style='margin:0'>{KR('Libèté')} : ce mois-ci, on la fête le 27. Le 28, on se souvient de ceux qui sont morts pour elle, en 1802. Leur histoire est page 20.</p>", 'clair')
 + boite(12, 230, 186, 51, '<h2><span class="cr">✎</span> Quelle phrase ? Écrivez son numéro</h2><div class="reg3">' + ''.join(f'<p class="lig">{a} : <i></i></p>' for a, _ in DUR) + f'</div><p class="lig" style="margin:0">Et vous ? {KR("An vlé")} <i></i></p>', 'exo'))

# 4 pour ou contre
POUR = [('On foul, yo ka vwè-y.', 'Une foule, cela se voit.'), ('Lèt-la ké dòmi anba on pil papyé.', 'La lettre dormira sous une pile de papiers.'), ('Ansanm, nou pa pè.', "Ensemble, nous n'avons pas peur."), ('Timoun an nou ké sonjé sa.', "Nos enfants s'en souviendront.")]
CONTRE = [('On lèt ka rété.', 'Une lettre, cela reste.'), ('Tout moun pé pa maché.', 'Tout le monde ne peut pas marcher.'), ('Kriyé pa ka di poukisa.', 'Crier ne dit pas pourquoi.'), ('Mè-la pé réponn-nou dèmen.', 'Le maire peut nous répondre demain.')]
AVIS = [('Ékri jòdila, maché sanmdi.', 'Écrivons aujourd\'hui, marchons samedi.'), ('Chwazi yonn pou palé.', "Choisissez quelqu'un pour parler."), ('Mandé tout moun siyé.', 'Demandez à tout le monde de signer.')]
col = lambda x, t, l, cls: boite(x, 118, 90, 90, f'<h2>{t}</h2>' + ''.join(f'<p>{ph(a, b)}</p>' for a, b in l), 'avis ' + cls)
pages.append(rub('Pour ou contre', 'Marcher, ou écrire ?', "Le dernier bus du soir a disparu. Le quartier se réunit. Que faire ?", h=97, pos='50% 100%',
      corps=pp(LUDO, 26, 106, .92, geste='parler') + pp(TITIN, 188, 106, .9, inv=True) + pp(NINA, 156, 106, .86, inv=True))
 + bulle(ph('Annou maché an lari-la !', 'Marchons dans la rue !'), 'left:56mm;top:40mm;max-width:62mm', ('g', 10, 'bas', .75))
 + bulle(ph('Annou ékri mè-la avan.', "Écrivons d'abord au maire."), 'left:78mm;top:66mm;width:56mm', ('d', 8, 'bas', .75))
 + col(12, 'Pour marcher', POUR, 'pour') + col(108, "Pour écrire d'abord", CONTRE, 'contre')
 + boite(12, 218, 90, 63, '<h2>Et entre les deux ?</h2>' + ''.join(f'<p>{ph(a, b)}</p>' for a, b in AVIS), 'jaune avis')
 + boite(108, 218, 90, 63, "<h2>Jouez à deux</h2><p>Une école sans eau. Une route sans lumière. Un médecin qui part, et que personne ne remplace.</p><p style='margin:0'>L'un veut marcher, l'autre veut écrire. Deux minutes, puis échangez. Trouvez une phrase que vous signez tous les deux.</p>", 'clair', 'font-size:12.6pt;line-height:1.27'))

# 5 à deux voix
ENT = [('g', 'Bonjou. Nou vini pou bis a lannuit-la.', 'Bonjour. Nous venons pour le bus du soir.'), ('d', 'An sav. I té ka kouté twòp lajan.', "Je sais. Il coûtait trop d'argent."),
       ('g', 'Manman an mwen ka travay jis onzè. I ka rantré a pyé.', "Ma mère travaille jusqu'à onze heures. Elle rentre à pied."), ('d', 'Ka zòt vlé ?', 'Que voulez-vous ?'),
       ('g', 'Nou vlé bis-la viré pasé, chak jou.', 'Nous voulons que le bus repasse, chaque jour.'), ('d', 'An pé pa pwomèt zòt sa jòdila.', "Je ne peux pas vous le promettre aujourd'hui."), ('g', 'Alò ba-nou on dat, pou nou pé viré.', 'Alors donnez-nous une date, pour que nous puissions revenir.')]
QENT = [('Une vraie personne', 'I ka rantré a pyé.'), ('Une demande, une seule', 'Nou vlé bis-la viré pasé.'), ('Une date', 'Ba-nou on dat.'), ('Une suite', 'Pou nou pé viré.')]
for _, b in QENT: kr(b)
pages.append(rub('À deux voix', 'Le bus du soir', "Nina parle au nom du quartier. En face, le maire. Lisez, puis échangez les rôles.")
 + boite(12, 60, 186, 142, ''.join(f'<p class="{q}">{kr(a)}<small>{b}</small></p>' for q, a, b in ENT), 'sms')
 + boite(12, 212, 90, 69, '<h2>Ce que Nina a bien fait</h2><table class="voc un">' + ''.join(f'<tr><td><small>{a}</small><b class="kr">{KR(b)}</b></td></tr>' for a, b in QENT) + '</table>', 'jaune', 'font-size:12.4pt')
 + boite(108, 212, 90, 69, f'<h2><span class="cr">✎</span> À votre tour</h2><p>La fontaine du quartier ne coule plus depuis lundi.</p><p class="lig" style="margin:0">{KR("Nou vini pou")} <i></i></p><p class="lig" style="margin:0">{KR("Nou vlé")} <i></i></p><p class="lig" style="margin:0">{KR("Ba-nou")} <i></i></p>', 'exo', 'font-size:12.8pt;line-height:1.25'))

# 6 la règle : vouloir que, pour que
vb = lambda t, m: t.replace(m, f'<span class="vb">{m}</span>', 1)
REGLE = [(vb(kr('Nou vlé yo kouté-nou.'), 'yo'), "Nous voulons <b>qu'ils</b> nous écoutent."), (vb(kr('Nou ka kriyé pou yo tann-nou.'), 'pou yo'), "Nous crions <b>pour qu'ils</b> nous entendent.")]
CIT = [(cite('An té ké vlé nou rivé vitman pou nou pé ay sinéma.'), 'Je voudrais que nous arrivions vite, pour que nous puissions aller au cinéma.'), (cite('Koté ki lè ou té ké vlé nou lévé ?'), 'Vers quelle heure voudrais-tu que nous nous levions ?')]
EXO = [('Je veux que tu viennes.', 'An vlé ou vini.'), ('Nous voulons que le bus passe.', 'Nou vlé bis-la pasé.'), ('Parle fort, pour que nous entendions.', 'Palé fò, pou nou tann.'), ("J'écris pour que tu n'oublies pas.", 'An ka ékri pou ou pa oubliyé.')]
for _, b in EXO: kr(b)
pages.append(rub('La règle du numéro', 'Vouloir que, pour que', "Le français sort son subjonctif : que tu viennes, qu'il sache. Le kréyòl, lui, avance tout droit.")
 + boite(12, 62, 186, 74, ''.join(f'<div><p class="kr">{a}</p><small>{f}</small></div>' for a, f in REGLE) + ''.join(f'<div><p class="kr">{a}</p><small>{f}</small><small class="sig">Corpus Potomitan</small></div>' for a, f in CIT), 'quatre petit')
 + boite(12, 146, 58, 135, f"<h2>Trois repères</h2><p><b>Même personne ?</b> Rien à ajouter : {KR('An vlé palé')}, je veux parler.</p><p><b>Une autre personne ?</b> Nommez-la, c'est tout : {KR('An vlé ou palé')}, je veux que tu parles. Pas de « que », et le verbe ne bouge pas.</p><p style='margin:0'><b>« Pour que »</b> suit le même chemin : {KR('pou')}, puis la personne. Pour dire non, {KR('pa')} se met devant le verbe : {KR('pou yo pa oubliyé')}, pour qu'ils n'oublient pas.</p>", 'jaune')
 + boite(76, 146, 122, 116, "<h2><span class=\"cr\">✎</span> Dites-le en kréyòl</h2>" + '<p style="margin:0 0 1.2mm">Demandez-vous d\'abord : <b>qui</b> doit agir ?</p>' + ''.join(f'<p class="q1"><b>{i}.</b> {a}</p><p class="lig"><i></i></p>' for i, (a, _) in enumerate(EXO, 1)), 'exo rem')
 + boite(76, 266, 122, 15, '<div>' + ' &nbsp; '.join(f'<b>{i}</b> {b}' for i, (_, b) in enumerate(EXO, 1)) + '</div>', 'inv'))

# 7 choisir : la personne, ou rien
TRI = [('An vlé', 'vini èvè-mwen.', 'ou', 'Je veux que tu viennes avec moi.'), ('An vlé', 'palé ba mè-la.', '0', 'Je veux parler au maire.'), ('Nou vlé', 'di-nou vérité-la.', 'yo', "Nous voulons qu'on nous dise la vérité."), ('Yo vlé', 'rété an silans.', 'nou', 'Ils veulent que nous restions silencieux.'),
       ('I ka maché pou', 'rivé avan lannuit.', '0', 'Il marche pour arriver avant la nuit.'), ('Vini bonnè, pou', 'pé maché ansanm.', 'nou', 'Viens tôt, pour que nous puissions marcher ensemble.'), ('Lévé drapo-la, pou', 'vwè-y.', 'yo', "Lève le drapeau, pour qu'ils le voient."), ('An ka ékri pou', 'pa oubliyé.', '0', 'J\'écris pour ne pas oublier.')]
for a, b, m, _ in TRI: kr(f'{a} {"" if m == "0" else m + " "}{b}')
SUI = [('An vlé timoun an nou', 'Je veux que nos enfants…'), ('Fò mè-la', 'Il faut que le maire…'), ('An ké maché pou', 'Je marcherai pour que…')]
QUES = [('Ka ou vlé ?', 'Nou vlé dlo.'), ('Poukisa ?', 'Davwa dlo-la koupé.'), ('Pou ki moun ?', 'Pou tout katyé-la.')]
for a, b in QUES: kr(a); kr(b)
pages.append(rub('À vous de choisir', 'Qui doit agir ?', f"Une autre personne agit : écrivez {KR('ou')}, {KR('nou')} ou {KR('yo')}. La même personne : laissez vide, et barrez.")
 + boite(12, 62, 186, 122, '<h2><span class="cr">✎</span> Complétez, ou barrez</h2><div class="tria">' + ''.join(f'<p><b class="nn">{i}</b><span style="line-height:1.5">{KR(a)} <i class="trou" style="border:0;border-bottom:.4mm solid #4A4234"></i> {KR(b)}<small style="line-height:1.2">{f}</small></span></p>' for i, (a, b, _, f) in enumerate(TRI, 1)) + '</div>', 'exo')
 + boite(12, 194, 122, 87, '<h2><span class="cr">✎</span> Continuez librement</h2>' + ''.join(f'<p class="lig" style="margin:0">{KR(a)} <i></i></p><p style="margin:0 0 3mm"><small>{f}</small></p>' for a, f in SUI), 'exo')
 + boite(140, 194, 58, 87, '<h2>Trois questions</h2><table class="voc un">' + ''.join(f'<tr><td><b>{a}</b><b class="kr">{b}</b></td></tr>' for a, b in QUES) + '</table><p style="margin:2mm 0 0;font-size:12pt;line-height:1.24">Quoi, pourquoi, pour qui. Une demande qui répond aux trois est presque prête.</p>', 'jaune'))

# 8 expliquer : d'une idée à la rue
vg = lambda d: svg('-44 -46 88 50', d)
ETAPES = [(KR('Nou ka palé an katyé-la.'), 'On en parle dans le quartier.', ''.join(silhouette(a, 1, .42, i, i > 1) for i, a in enumerate((-26, -9, 10, 27)))), (KR('Nou ka ékri sa nou vlé.'), 'On écrit ce que l\'on veut.', fey(0, 0, .92)),
          (KR('Tout moun ka siyé.'), 'Tout le monde signe.', fey(0, 0, .92, True)), (KR('Nou ka chwazi on vwa.'), "Une voix pour tous.", ''.join(silhouette(a, -3, .3, i + 1) for i, a in enumerate((-33, -21, 21, 33))) + silhouette(0, 2, .43, 2)),
          (KR('Nou ka maché ansanm.'), 'On marche ensemble.', pankat(-14, -10, 24, 10, .46, r=-4) + pankat(16, -10, 24, 10, .46, c='#F2A81D', r=4) + foul(-34, 34, 2, .32, 6)), (KR('Yo ka kouté-nou.'), 'On nous écoute.', meri(8, -3, .56) + silhouette(-32, 2, .34, 2) + silhouette(-21, 3, .34, 1))]
FAIT = [('Lèt-la ___ : siyé-y !', 'paré', 'La lettre est prête : signe-la !'), ('Lari-la ___ : foul-la rivé !', 'plen', 'La rue est pleine : la foule est arrivée !'), ('Vwa an mwen ___ : palé pou mwen !', 'las', 'Ma voix est fatiguée : parle pour moi !')]
for a, b, _ in FAIT: kr(a.replace('___', b))
LIEN = [('foul', 'la foule'), ('drapo', 'le drapeau'), ('vwa', 'la voix'), ('siyé', 'signer'), ('chwazi', 'choisir')]
pages.append(rub('Expliquer', "D'une idée à la rue", "Une marche commence rarement dans la rue. Elle commence autour d'une table, à quatre ou cinq.")
 + ''.join(f'<div class="et" style="left:{13+63*(i%3)}mm;top:{64+58*(i//3)}mm;width:58mm;height:53mm"><i>{i+1}</i>{vg(d)}<p style="font-size:12.6pt">{a}</p><small>{b}</small></div>' for i, (a, b, d) in enumerate(ETAPES))
 + boite(12, 190, 112, 91, f'<h2><span class="cr">✎</span> Où en est-on ?</h2><p>Complétez avec {KR("las")}, {KR("paré")} ou {KR("plen")}.</p>' + ''.join(f'<p style="margin:0;line-height:1.3">{i}. {KR(a.split("___")[0].strip())} <i class="trait"></i> : <span class="kr" style="font-weight:700">{kr(a.split("___")[1].strip(" :"))}</span></p><p style="margin:0 0 2.6mm"><small>{(lambda t: t[0].upper() + t[1:])(f.split(":")[1].strip())}</small></p>' for i, (a, _, f) in enumerate(FAIT, 1)), 'exo', 'font-size:12.8pt')
 + boite(130, 190, 68, 91, '<h2>Les mots de la marche</h2><table class="voc">' + ''.join(f'<tr><td>{kr(a)}</td><td>{b}</td></tr>' for a, b in LIEN) + "</table><p style='margin:3mm 0 0'>Un défilé se déclare à l'avance aux autorités : elles doivent connaître le jour, l'heure et le chemin.</p>", 'jaune', 'font-size:12.6pt;line-height:1.27'))

# 9 le bon ton
DOUX = [('Fò zòt fè sa alè !', 'Faites-le tout de suite !', 'Nou vlé on répons avan vandrèdi.', 'Nous voulons une réponse avant vendredi.'), ('Zòt pa ka fè ayen !', 'Vous ne faites rien !', 'Ka zòt ja fè pou sa ?', "Qu'avez-vous déjà fait pour cela ?"), ('Ou ka manti !', 'Tu mens !', 'Montré-nou papyé-la, souplé.', "Montrez-nous le papier, s'il vous plaît.")]
SIT = [('On vous demande pourquoi vous marchez.', 'Pou yo kouté-nou.'), ('Dans la foule, le ton monte.', 'Dousman. Nou pa vini goumé.'), ('On vous promet « bientôt ».', 'Ki jou, souplé ?'), ('On vous dit oui.', 'Mèsi. Ékri-y, pou nou pa oubliyé.'), ('On vous dit non.', 'Di-nou poukisa.')]
OS = [3, 0, 4, 1, 2]; CS = {k: 'abcde'[i] for i, k in enumerate(OS)}
pages.append(rub('Le bon ton', 'Demander sans menacer', "Une menace oblige l'autre à se défendre. Une question l'oblige à répondre.")
 + boite(12, 62, 186, 66, '<table class="doux"><tr><th>Cela braque</th><th>Cela fait avancer</th></tr>' + ''.join(f'<tr><td><s>{kr(a)}</s><small>{b}</small></td><td>{ph(c, d)}</td></tr>' for a, b, c, d in DOUX) + '</table>')
 + boite(12, 138, 186, 92, '<h2><span class="cr">✎</span> Que dites-vous ?</h2><div class="situ"><div>' + ''.join(f'<p><b class="nn">{i}</b>{a}<i></i></p>' for i, (a, _) in enumerate(SIT, 1)) + '</div><div>' + ''.join(f'<p><b class="nn">{"abcde"[i]}</b>{KR(SIT[k][1])}</p>' for i, k in enumerate(OS)) + '</div></div>', 'exo')
 + boite(12, 238, 186, 43, f'<h2>Le proverbe</h2><p style="font-size:17pt;line-height:1.28;margin:0 0 1mm"><b class="kr">{cite("Chouval douvan pa vé di genyen kous")}.</b></p><p style="margin:0">Le cheval qui est devant n\'a pas forcément gagné la course. Vous a-t-on promis le bus ? Restez jusqu\'à l\'arrivée. <small class="sig">« Bel poveb kréyol », Potomitan</small></p>', 'jaune'))

# 10-11 lecture : un récit écrit pour le magazine
R = lambda t: f'<b class="kr">{kr(t)}</b>'
RECIT = [('Onze heures et quart', "Il pleut. Flora sort de l'hôpital, où elle lave les couloirs, et attend le bus. Personne. Une fenêtre s'ouvre : " + R('Bis-la pa ka pasé ankò !') + " Elle regarde la route. Sept kilomètres. " + R('Alò, an ké maché.')),
         ('La cuisine', "Le lendemain, ils sont six autour de sa table, et ils crient tous à la fois. Flora sert le café. " + R('Nou pa ka kriyé pou kriyé.') + " Puis : " + R('Ka nou vlé ?') + " Silence. La plus jeune prend un crayon : " + R('Nou vlé bis-la viré pasé.')),
         ('La route', "Samedi, on espérait vingt personnes. Il en vient deux cents : des infirmières, un cuisinier, des lycéens. Pas de discours. On marche les sept kilomètres. " + R('Sé chimen a Flora') + ", explique un enfant. " + R('Nou ka fè-y pou yo konprann.')),
         ('La réponse', "Le maire descend. " + R('Vini èvè-nou lendi, a onzè a lannuit') + ", lui dit Flora. Il vient. Il pleut encore. Au quatrième kilomètre, il ne parle plus. Au septième : " + R('An ka konprann.') + " Flora secoue son parapluie. " + R('Mèsi. Mé nou pa vlé ou konprann sèlman. Nou vlé bis-la.'))]
GLO = [('pasé', 'passer'), ('ankò', 'encore, plus'), ('alò', 'alors'), ('kriyé', 'crier'), ('viré', 'refaire, revenir'), ('chimen', 'le chemin'), ('konprann', 'comprendre'), ('èvè', 'avec'), ('lendi', 'lundi'), ('onzè', 'onze heures'), ('lannuit', 'la nuit'), ('sèlman', 'seulement')]
RT = nfc(' '.join(nu(b) for _, b in RECIT)).lower()
for a, _ in GLO: assert nfc(a) in RT, a; kr(a)
QL = [("Que crie la voix, à la fenêtre ?", 'bis-la pa ka pasé ankò'), ("Quelle question fait taire la cuisine ?", 'ka nou vlé'), ("Qu'écrit la plus jeune ?", 'nou vlé bis-la viré pasé'), ("Quelle est la route de la marche ?", 'chimen a flora'), ("À quelle heure le maire doit-il venir ?", 'a onzè a lannuit')]
for _, b in QL: assert nfc(b) in RT, b; kr(b)
pages.append(rub('Lecture', 'Le chemin de Flora', h=109, corps='<path d="M0 0H210V112H0Z" fill="#10202A" opacity=".2"/><path d="M-2 92Q60 84 110 92T214 88V114H-2Z" fill="#5E5A58"/><path d="M8 100l16-1M44 97l16 0M82 99l16 1M120 101l16 0M158 99l16-1M192 97l16 0" stroke="#F6EEDD" stroke-width="1.6"/>' + pankat(62, 88, 40, 15, .74, ('Bis-la !',), r=-4) + pankat(132, 88, 40, 15, .74, ('Kouté-nou !',), c='#F2A81D', enc='#3A1A10', t=6.6, r=4) + foul(24, 186, 106, .56, 10, 1), pos='50% 40%')
 + boite(12, 118, 122, 164, ''.join(f'<h3>{a}</h3><p>{b}</p>' for a, b in RECIT) + '<p class="src">Flora est inventée. Ce récit a été écrit pour le magazine.</p>', 'recit')
 + boite(140, 122, 58, 156, '<h2>Les mots nouveaux</h2><table class="voc un">' + ''.join(f'<tr><td><b class="kr">{a}</b><small>{b}</small></td></tr>' for a, b in GLO) + '</table>', 'clair glo'))
pages.append(bandeau(92, corps='<path d="M0 0H210V96H0Z" fill="#10202A" opacity=".16"/>' + pp(NINA, 52, 88, .95) + pp(TITIN, 104, 88, .95, geste='parler') + pp(ALBE, 156, 88, .95, inv=True), pos='50% 60%')
 + boite(12, 100, 186, 84, '<h2><span class="cr">✎</span> Répondez avec les mots du texte</h2>' + ''.join(f'<p class="lig">{i}. {q} <i></i></p>' for i, (q, _) in enumerate(QL, 1)), 'exo')
 + boite(12, 194, 122, 87, '<h2><span class="cr">✎</span> Vous marchez avec Flora</h2><p>Une radio vous tend son micro. Répondez.</p>' + ''.join(f'<p class="lig">{KR(a)} <i></i></p>' for a in ['An ka maché davwa', 'Nou vlé mè-la', 'Fò bis-la', 'Nou ké viré si']), 'exo')
 + boite(140, 194, 58, 87, "<h2>Discutez-en</h2><p>Qu'est-ce qui a convaincu le maire : les deux cents personnes, ou les sept kilomètres ?</p><p>Flora est-elle dure, à la fin ?</p><p style='margin:0'>Et le bus, à votre avis, est-il revenu ?</p>", 'jaune'))

# 12 convaincre : la cause, le but, la suite
SI = [('Nou la davwa bis-la pa ka pasé.', "La cause : nous sommes là parce que le bus ne passe pas."), ('Nou la pou bis-la viré pasé.', 'Le but : nous sommes là pour que le bus repasse.'), ('Bis-la pa ka pasé, kidonk nou ka maché.', 'La suite : le bus ne passe pas, donc nous marchons.')]
MOIT = [('Dlo-la koupé,', 'kidonk yo fèmé lékòl-la.', "L'eau est coupée, donc on a fermé l'école."), ('Palé pli fò', 'pou moun dèyè pé tann.', "Parle plus fort, pour que les gens derrière puissent entendre."), ('An pa siyé', 'davwa an pa dakò.', "Je n'ai pas signé parce que je ne suis pas d'accord."), ('Lapli ka tonbé,', 'kidonk pran chapo a-w.', 'Il pleut, donc prends ton chapeau.'), ('Ékri non a-w,', 'pou yo sav kimoun ou yé.', "Écris ton nom, pour qu'on sache qui tu es.")]
for a, _ in SI: kr(a)
for a, b, _ in MOIT: kr(f'{a} {b}')
OM = [2, 0, 4, 3, 1]
sm = lambda t: re.sub(r'\b(davwa|pou|kidonk)\b', r'<span class="vb">\1</span>', t)
pages.append(rub('Convaincre', 'Dire pourquoi', "« Pourquoi » cache deux questions : à cause de quoi, et pour obtenir quoi ? Répondez aux deux.")
 + boite(12, 62, 186, 62, f'<h2>{kr("Davwa, pou, kidonk")}</h2><table class="deux">' + ''.join(f'<tr><td><b class="kr">{sm(kr(a))}</b></td><td>{b}</td></tr>' for a, b in SI) + '</table>', 'clair')
 + boite(12, 134, 186, 88, '<h2><span class="cr">✎</span> Reliez les deux moitiés</h2><div class="moit"><div>' + ''.join(f'<p><b class="nn">{i}</b><span class="kr">{KR(a)}</span><u></u></p>' for i, (a, *_ ) in enumerate(MOIT, 1)) + '</div><div>' + ''.join(f'<p><u></u><span class="kr">{KR(MOIT[k][1])}</span><b class="nn">{"abcde"[i]}</b></p>' for i, k in enumerate(OM)) + '</div></div>', 'exo serremoit')
 + boite(12, 232, 90, 49, "<h2>Écrit en 1789</h2><p style='margin:0;line-height:1.26'>« Les hommes naissent et demeurent libres et égaux en droits. » En Guadeloupe, l'esclavage n'est aboli pour toujours qu'en 1848. Un texte ne marche pas tout seul.</p>", 'jaune', 'font-size:12.6pt')
 + boite(108, 232, 90, 49, f'<h2><span class="cr">✎</span> Et vous ?</h2><p class="lig">{KR("An la davwa")} <i></i></p><p class="lig">{KR("An la pou")} <i></i></p>', 'exo'))

# 13 écrire un appel
KIT = [('Ce que nous voulons', [('Nou vlé dlo chak jou.', "Nous voulons de l'eau chaque jour.")]), ('Pourquoi', [('Dlo-la koupé dépi lendi.', "L'eau est coupée depuis lundi."), ('Timoun pé pa ay lékòl.', "Les enfants ne peuvent pas aller à l'école.")]),
       ('Où, et quand', [('Vini sanmdi, douvan lékòl-la.', "Venez samedi, devant l'école.")]), ('Le dernier mot', [('Vini, pou yo vwè konmen nou yé.', "Venez, pour qu'ils voient combien nous sommes.")])]
PLAN = ['Que voulez-vous, en une phrase ?', 'Pourquoi ? Un fait, puis un but.', 'Où, quel jour, à quelle heure ?', 'La dernière phrase, celle que l\'on retient']
pages.append(rub("À vous d'écrire", 'Un appel à marcher', "Une feuille collée à la boulangerie, un message envoyé à tout le quartier. On doit la lire en dix secondes.")
 + boite(12, 62, 78, 150, '<h2>Des phrases toutes prêtes</h2>' + ''.join(f'<h3>{t}</h3>' + ''.join(f'<p>{ph(a, b)}</p>' for a, b in l) for t, l in KIT), 'jaune avis kit')
 + boite(96, 62, 102, 219, '<h2><span class="cr">✎</span> Votre appel</h2>' + ''.join(f'<p style="margin:0"><b>{i}. {q}</b></p>' + '<p class="lig large"><i></i></p>' * n for i, (q, n) in enumerate(zip(PLAN, (3, 6, 3, 3)), 1)), 'exo')
 + boite(12, 222, 78, 59, "<h2>Avant de coller</h2><p style='margin:0'>Faites lire votre feuille à quelqu'un qui ne sait rien de l'affaire. Reprenez-la au bout de dix secondes. Que voulez-vous, et quel jour ? S'il hésite, coupez.</p>", 'clair'))

# 14-15 an tan lontan. Le fond vient du livre de Medhi, p. 118 à 121 (magazine/LIEUX.md) : les faits, redits avec nos mots.
AN = [('Ka moun-la ni asi tèt a-yo ?', "Qu'ont les gens sur la tête ?", 'Chapo'), ('Ola sé madanm-la ka gadé foul-la ?', "D'où les dames regardent-elles la foule ?", 'Asi balkon-la'), ('Ki bèt ou ka vwè an lari-la ?', 'Quel animal voyez-vous dans la rue ?', 'On chouval')]
for a, _, r in AN: kr(a); kr(r)
F_ = 'font-size:13pt;line-height:1.28'
pages.append(rub('An tan lontan', 'La foule de Pointe-à-Pitre', "Pas de télévision, pas de téléphone. Pour connaître le nom du maire, on descend dans la rue.")
 + photo('boisneuf', 12, 62, 118, 91.4, '« Pointe-à-Pitre, citoyens manifestants à l\'occasion de la nomination du maire A. René Boisneuf, le 17 mai 1925 ».')
 + boite(136, 66, 62, 100, "<h2>Regardez bien</h2><p>Comptez les têtes nues. Il y en a si peu : ce jour-là, on a mis son chapeau, sa veste, parfois sa cravate.</p><p>Un parasol dépasse. Là-haut, quelqu'un s'accoude au balcon.</p><p style='margin:0'>Achille René Boisneuf descend de personnes mises en esclavage. Avocat, il est devenu maire, puis député.</p>", 'jaune', F_)
 + photo('mairie', 12, 178, 90, 60.4, '« Saint-Claude, hôtel de ville ».')
 + boite(108, 178, 90, 68, "<h2>Citoyens, enfin</h2><p>1848 : l'esclavage est aboli. En août, les nouveaux libres votent pour la première fois. Louisy Mathieu, esclave quelques mois plus tôt, devient député.</p><p style='margin:0'>Les femmes, elles, devront attendre 1944 pour en avoir le droit.</p>", 'clair', F_)
 + boite(12, 254, 186, 27, "<h2>La vie en ce temps-là</h2><p style='margin:0'>On aime le débat, et on le montre. Une élection se fête, se dispute, se défile. La mairie est la maison où battent toutes ces colères et toutes ces joies.</p>", 'clair', F_))
pages.append('<i data-titre="La foule de Pointe-à-Pitre, la suite" hidden=""></i>' + photo('election', 12, 16, 104, 74, "« La Guadeloupe illustrée. Pointe-à-Pitre, l'élection du maire (1908) ».") + photo('grevistes', 122, 16, 76, 54.2, "« Grévistes massés devant l'hôtel du gouvernement ».")
 + boite(122, 92, 76, 89, "<h2>Février 1910</h2><p>Dans la canne, on travaille beaucoup pour très peu. À la mi-février, les ouvriers agricoles cessent le travail. La grève gagne d'autres communes, dont Capesterre.</p><p style='margin:0'>Leurs délégués négocient. Les salaires montent. Mais la troupe a tiré, et il y a eu des morts.</p>", 'jaune', F_)
 + boite(12, 107, 104, 74, "<h2>Au balcon, et en bas</h2><p>1908, élection du maire. En bas, des hommes en costume, des femmes en belle robe, des ouvriers, des enfants. En haut, à l'ombre des parasols, ceux qui regardent.</p><p style='margin:0'>Une même rue, un même jour. Vous, où seriez-vous ? Et qui aurait eu le droit de voter ?</p>", 'clair', F_)
 + boite(12, 190, 186, 74, '<h2><span class="cr">✎</span> Regardez la grande photo, et répondez</h2><p>Quelques mots suffisent, en kréyòl.</p>' + reponses([(a, b) for a, b, _ in AN]) + f'<p class="lig" style="margin:0;flex-wrap:nowrap"><span style="white-space:nowrap;width:auto">4. À vous : {KR("Moun-la ka maché pou")}</span> <i style="flex:1 1 0;min-width:0"></i></p>', 'exo', 'font-size:13pt;line-height:1.28')
 + '<div class="b" style="left:12mm;top:267mm;width:186mm;font-size:10.4pt;line-height:1.25;color:#4A4234"><b>Solutions :</b> ' + ' '.join(f'{i}. {r}.' for i, (*_, r) in enumerate(AN, 1)) + '</div>'
 + '<div class="b" style="left:12mm;top:277mm;width:112mm;font-size:7.6pt;line-height:1.25;color:#4A4234">Photos : cartes postales anciennes de Guadeloupe, pages 118, 119, 120 et 121 du livre. D\'après « Scènes des Antilles antan lontan », HC Éditions, 2009.</div>')

# 16 la plante du mois. Chaque fait a sa source dans LIEUX.md.
KP = [('kann', 'la canne'), ('sik', 'le sucre'), ('dou', 'doux'), ('siwo', 'le sirop'), ('moulen', 'le moulin'), ('wonm', 'le rhum'), ('koupé', 'couper')]
GEX = [('La canne est une herbe.', True), ('Elle vient de Guadeloupe.', False), ('On la coupe de février à juin.', True), ('Elle fleurit en mai.', False)]
pages.append(rub('La plante du mois', 'Kann, la canne à sucre', "Une herbe géante, douce dans la bouche, et si lourde dans l'histoire.", h=44, pos='50% 62%')
 + fenetre(12, 62, 186, 74, 'cabrouets', '<path d="M0 0H186V74H0Z" fill="#FFF6E0" opacity=".45"/><path d="M-2 58Q46 54 93 57T188 56V76H-2Z" fill="#A9A25A"/>' + kann(34, 68, .52) + kann(72, 70, .56) + kann(116, 69, .48, 5, True) + bout_kann(157, 66, .62), '50% 40%')
 + '<div class="nappe" style="left:49mm;top:128mm;width:30mm"><b>kann</b>la touffe</div><div class="nappe" style="left:140mm;top:70mm;width:34mm"><b>flèch-kann</b>la fleur</div><div class="nappe" style="left:154mm;top:128mm;width:34mm"><b>bout-kann</b>les morceaux</div>'
 + boite(12, 146, 112, 66, """<h2>Une herbe voyageuse</h2><p>Elle peut dépasser cinq mètres, mais c'est bien une herbe. On l'a cultivée d'abord en Nouvelle-Guinée, il y a environ 8 000 ans. Christophe Colomb l'apporte dans la Caraïbe à son deuxième voyage.</p><p style="margin:0">Pour ce sucre, l'Europe a déporté des femmes et des hommes d'Afrique, et les a mis en esclavage. Libres, beaucoup y ont encore travaillé. En 1910, leurs enfants et petits-enfants se lèvent.</p>""", 'clair', 'font-size:12.4pt;line-height:1.27')
 + boite(130, 146, 68, 66, "<h2>Les mots de la canne</h2><table class=\"voc\">" + ''.join(f'<tr><td>{kr(a)}</td><td>{b}</td></tr>' for a, b in KP) + '</table>', 'jaune vserre', 'font-size:11.6pt')
 + boite(12, 219, 90, 25, """<h2>Aujourd'hui</h2><p style="margin:0">Elle fleurit d'octobre à décembre. On la récolte surtout de février à juin.</p>""", 'jaune', 'font-size:12.2pt;line-height:1.24')
 + boite(108, 219, 90, 25, """<h2>La date du mois</h2><p style="margin:0"><b style="font:700 13.4pt/1.1 Lora;color:var(--acc)">28 mai 1802.</b> Au Matouba, Louis Delgrès et les siens choisissent la mort plutôt que l'esclavage.</p>""", 'clair', 'font-size:12.2pt;line-height:1.24')
 + boite(12, 251, 186, 30, '<h2><span class="cr">✎</span> Vrai (V) ou faux (F) ?</h2><div class="duo2" style="row-gap:0">' + ''.join(f'<p class="lig" style="margin:0;font-size:11.8pt;flex-wrap:nowrap;min-height:7.6mm"><span style="width:auto;flex:1">{i}. {a}</span><i style="flex:0 0 8mm"></i></p>' for i, (a, _) in enumerate(GEX, 1)) + '</div>', 'exo', 'padding-top:5mm;padding-bottom:1.6mm'))
for w in ('flèch-kann', 'bout-kann'): kr(w)

# 17 l'animal du mois. Pas d'yeux sur l'animal (règle du propriétaire).
FOU = [('pipirit', 'le tyran gris'), ('zwazo', "l'oiseau"), ('nich', 'le nid'), ('zèl', "l'aile"), ('plim', 'la plume'), ('malfini', 'le rapace'), ('kouraj', 'le courage')]
FEX = [('Sa maison', 'nich'), ("Le rapace qu'il chasse", 'malfini'), ('Il en a deux, pour voler', 'zèl'), ('Il en a beaucoup', 'kouraj')]
for _, b in FEX: kr(b)
fil_el = '<path d="M-4 50Q90 60 192 46" stroke="#20262A" stroke-width="1" fill="none"/>'
pages.append(rub("L'animal du mois", 'Pipirit, le petit qui ose', "Pour défendre son nid, il ne craint personne. Pas même un rapace.", h=44, pos='50% 70%')
 + fenetre(12, 62, 186, 74, 'matouba', fil_el + pipirit(38, 53.5, .95) + malfini(140, 30, .52) + pipirit(82, 24, .42, vol=True), '50% 40%')
 + '<div class="nappe" style="left:62mm;top:124mm;width:32mm"><b>pipirit</b>sur son fil</div><div class="nappe" style="left:150mm;top:108mm;width:32mm"><b>malfini</b>le rapace</div>'
 + boite(12, 146, 112, 70, f"""<h2>Le gardien du fil</h2><p>Dos gris, ventre blanc, masque sombre. Il se poste bien en vue, sur un fil ou une branche haute, s'élance, attrape un insecte, et revient.</p><p>Quand il a un nid, il devient féroce : il poursuit même les rapaces, à grands cris, jusqu'à ce qu'ils s'éloignent.</p><p style="margin:0">On l'entend très tôt. {KR('O pipirit chantan')}, quand le pipirit chante, c'est l'aube.</p>""", 'clair', 'font-size:12.6pt;line-height:1.28')
 + boite(130, 146, 68, 70, "<h2>Les mots de l'oiseau</h2><table class=\"voc\">" + ''.join(f'<tr><td>{kr(a)}</td><td>{b}</td></tr>' for a, b in FOU) + '</table>', 'jaune vserre', 'font-size:11.8pt')
 + boite(12, 224, 186, 21, """<h2>À vous de voir</h2><p style="margin:0">Un matin de mai, levez-vous avant le soleil. Notez l'heure du premier chant. Demain, est-ce la même ?</p>""", 'jaune', 'font-size:12.4pt;line-height:1.24')
 + boite(12, 252, 186, 29, '<h2><span class="cr">✎</span> En un mot de kréyòl</h2><div class="duo2" style="row-gap:0">' + ''.join(f'<p class="lig" style="margin:0"><span style="width:58mm">{i}. {a}</span><i></i></p>' for i, (a, _) in enumerate(FEX, 1)) + '</div>', 'exo', 'padding-top:4.6mm;padding-bottom:1.4mm'))

# 18 mémoire du pays. Chaque fait a sa source dans LIEUX.md.
import memoire; memoire.brancher()
M67 = [('Nou vlé', 'konprann.', 'Nous voulons comprendre.', '(rien)'), ('Yo ka maché pou', 'sav.', 'Ils marchent pour que nous sachions.', 'nou'), ('An ka ékri pou', 'sonjé.', "J'écris pour que tu te souviennes.", 'ou')]
pages.append(memoire.page('Mai 1967, à Pointe-à-Pitre', "Des ouvriers demandent un peu plus d'argent. Trois jours plus tard, la ville compte ses morts.",
    ('rue_schoelcher', '<path d="M-2-2H190V82H-2Z" fill="#10202A" opacity=".3"/><path d="M-2 62Q90 58 190 62V82H-2Z" fill="#B99A72"/>' + memoire.chantier(76, 74, 1.0), '50% 60%'),
    [('grèv', 'la grève', 158, 74, 26)],
    ('Le chantier se tait', "<p><b>24 mai.</b> Les ouvriers du bâtiment arrêtent le travail. Ils demandent 2 % de plus, selon la plupart des récits.</p><p><b>26 mai.</b> On négocie, une foule attend. Les forces de l'ordre tirent. Jacques Nestor, militant connu, est tué l'un des premiers. On tire encore le lendemain.</p><p style='margin:0'><b>Combien de morts ?</b> Huit ont un nom. En 1985, un secrétaire d'État parle de 87. En 2016, des historiens rouvrent le dossier, sans pouvoir fixer le chiffre.</p>"),
    [('grèv', 'la grève'), ('ouvriyé', "l'ouvrier"), ('lajan', "l'argent"), ('travay', 'le travail'), ('moun mò', 'les morts'), ('vérité', 'la vérité'), ('mémwa', 'la mémoire')],
    ('Le poète n\'oublie pas', f"<p><b class='kr'>{cite('Fò pa nou jen obliyé mé 67 Lapwent.')}</b></p><p>Il ne faut jamais que nous oubliions mai 67, à Pointe-à-Pitre.</p><p style='margin:0;font-size:11pt'>Sonny Rupaire, <i>Somanbil</i>. Comment parle-t-on de mai 67 chez vous ?</p>"),
    ('Écrivez nou, ou, ou barrez', ''.join(f'<p style="margin:0 0 1.1mm;line-height:1.2">{i}. {KR(a)} <span class="trou" style="border-bottom:.35mm solid #4A4234"></span> {KR(b)}<br><span style="font-size:10.4pt">{f}</span></p>' for i, (a, b, f, _) in enumerate(M67, 1))),
    ' '.join(f'{i}. {r}.' for i, (*_, r) in enumerate(M67, 1)), corps='12pt', cadrage='20% 100%'))
_six = lambda h, m: (h.replace('margin-bottom:10.4mm', f'margin-bottom:{m}mm').replace('height:158mm', 'height:118mm'))
pages[2] = _six(pages[2], 3.6) + memoire.saviez(12, 184, 120, 38, 40, '#CFE4EA', memoire.essaim(20, 18, .5),
    f"<p>Un essaim cherche une maison. Des éclaireuses visitent, puis dansent pour leur préférée. La plus fréquentée l'emporte.</p><p style='margin:0'>{KR('Yo ka chwazi ansanm.')} Elles choisissent ensemble.</p>", '11.4pt')
# 19 mots croisés et solutions
DEF = dict(LORAJ='Le mot de la carte, page 20', DRAPO='On le lève pour être vu', FOUL='Deux cents personnes, par exemple', KANN='Une herbe géante, et sucrée', PIPIRIT="Il chante avant le soleil", GRÈV='Le travail s\'arrête', LIBÈTÉ='On la fête le 27 mai', KIDONK='Il annonce la suite', BALKON='Les dames y regardent passer 1908', SIYÉ='Mettre son nom au bas de la lettre', NICH="La maison de l'oiseau")
for w in DEF: kr(w.lower())
GX, PX_, LX, HX = croise(DEF); num = numeros(PX_); assert len(PX_) == len(DEF) == 11, len(PX_)
VF_ = lambda l: num_l('V' if v else 'F' for _, v in l)
sol_ = S('Page 3', ' · '.join(str(n) for _, n in DUR)) + S('Page 7', num_l('rien' if k == '0' else k for _, _, k, _ in TRI)) + S('Page 8', num_l(b for _, b, _ in FAIT)) + S('Page 9', ' · '.join(f'<b>{i}</b> {CS[i-1]}' for i in range(1, 6)))
sol_ += S('Page 11', num_l(b.replace('flora', 'Flora') for _, b in QL)) + S('Page 12', ' · '.join(f'<b>{i}</b> {"abcde"[OM.index(i-1)]}' for i in range(1, 6))) + S('Page 16', VF_(GEX)) + S('Page 17', num_l(b for _, b in FEX))
EC = min(9.6, 94 / LX, 92 / HX); L2 = min(56, 60*LX/HX)
pages.append(rub('Mots croisés', 'Onze mots du numéro', 'Avec les accents. Tous ces mots sont dans les pages précédentes.')
 + boite(12, 62, 100, 106, svg(f'-.5 -.5 {LX*10+1} {HX*10+1}', grille_croisee(GX, num), f'width:{LX*EC:.1f}mm;height:{HX*EC:.1f}mm;margin:0 auto'), 'cx')
 + boite(118, 64, 80, 104, '<h3>Horizontalement</h3>' + definitions(DEF, PX_, num, 'h') + '<h3 style="margin-top:3mm">Verticalement</h3>' + definitions(DEF, PX_, num, 'v'), 'clair df dfp', 'font-size:12.4pt')
 + boite(12, 177, 186, 104, '<h2>Les solutions</h2><div class="solp"><div>' + sol_ + '</div><div><h3>Page 19, à l\'envers</h3>' + svg(f'-.5 -.5 {LX*10+1} {HX*10+1}', grille_croisee(GX, num, True), f'width:{L2:.1f}mm;height:{L2*HX/LX:.1f}mm;transform:rotate(180deg)') + '</div></div>', 'jaune'))

# 20 la carte
carte_du_numero('loraj', 'chassecroise', 2)
pages.append(rub('La carte du numéro', 'Loraj', h=106, pos='0% 80%').replace('@D@', 'fort_delgres_rare')
 + carte_lue('loraj', 136, 42, 50, ('force', 'scene', 'nom', 'jeu', 'etoiles'))
 + legende(120, [('Le nombre : 5', 'Ses cinq lettres.'), ('La scène', 'Un fort, le soir.'), ('Le mot', KR('loraj')), ('Le jeu', 'Mo an plas.'), ('Trois étoiles', 'Rare.')], '10.6pt')
 + boite(12, 141, 122, 72, """<h2>L'orage de 1802</h2><p>1794 : la France abolit l'esclavage. 1802 : Bonaparte envoie des troupes en Guadeloupe. Louis Delgrès, officier, comprend ce qui revient. Le 10 mai, il s'adresse <b>« à l'univers entier »</b>.</p><p>Avec les siens, il tient ce fort, puis se replie sur les hauteurs, au Matouba. Le 28 mai, encerclés, environ trois cents personnes se font sauter avec leur poudre.</p><p style="margin:0">L'esclavage est rétabli. Il durera jusqu'en 1848.</p>""", 'clair', 'font-size:12.4pt;line-height:1.27')
 + boite(140, 141, 58, 72, '<h2>À compter</h2>' + reperes_lieu([('300', 'Environ : ceux du Matouba.'), ('46 ans', "De 1802 à 1848, jusqu'à la liberté."), ('2 593e', 'Son rang dans le dictionnaire du clavier.')], 'var(--acc)'), 'jaune')
 + boite(12, 221, 90, 38, "<h2>Le lieu</h2><p style='margin:0'>Le fort de Basse-Terre porte le nom de Delgrès depuis 1989. En 2002, un mémorial de pierres y a été dressé.</p>", 'jaune', 'font-size:12.4pt;line-height:1.27')
 + boite(108, 221, 90, 38, "<h2>Où la gagner</h2><p style='margin:0'>Dans l'application, ouvrez l'onglet <b>Jé</b>, puis <b>Mo an plas</b>, niveau Normal.</p>", 'clair', 'font-size:12.4pt')
 + boite(12, 266, 186, 15, f"<p style='margin:0;font-size:12pt;line-height:1.2'><b>À retenir.</b> {KR('Loraj-la pasé. Non a-yo rété.')} L'orage est passé. Leur nom est resté.</p>", 'jaune'))

# 21 l'application : touches comptées par clavier.js
PHRASE = 'Nou vlé yo kouté-nou !'
import agenda; agenda.brancher()
pages.append(agenda.page('b1-n06'))
pages.append(promo('b1-n06', 'fort_delgres_rare', 'Ce que vous voulez,<br>dites-le en kréyòl.', 'Un clavier qui connaît les mots du kréyòl, et qui vous souffle la suite.',
    'Nina', svg('-16.5 -60 34 34', pp(NINA, 0, 0, 1)), f'<p class="kr">{kr("Ka nou ka ékri asi drapo-la ?")}</p>', kr('Nou vlé yo') + ' <u>kout</u>',
    f'<p>Le drapeau est prêt, la peinture aussi. Il manque la phrase :</p><p>{KR(PHRASE)}</p><ol><li>Tapez les premières lettres.</li><li>Touchez le mot dès qu\'il apparaît.</li><li>Recommencez avec une phrase de la page 3.</li></ol>', 15, PHRASE,
    '<p><b>Le mois prochain :</b> l\'eau, une richesse</p><p>famibelle.github.io/KreyolKeyb</p>', pos='50% 100%'))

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
SUITE = [('', ''), ('', ''), ('fort_delgres', 'Vouloir'), ('place_victoire', 'Discuter'), ('rue_schoelcher', 'Réclamer'), ('memorial_acte', 'Comprendre'), ('fontaine_marche', 'Choisir'), ('rue_schoelcher', 'Expliquer'), ('datcha', 'Apaiser'), ('rue_schoelcher_rare', 'Lire'), ('rue_schoelcher', 'Répondre'), ('place_victoire', 'Convaincre'), ('rue_schoelcher', 'Écrire'), ('place_victoire', 'Regarder'), ('', 'Raconter'),
         ('cabrouets', 'Planter'), ('matouba', 'Observer'), ('memorial_acte', 'Jouer'), ('fort_delgres_rare', 'Découvrir'), ('', 'Sortir'), ('', '')]
import adultes; adultes.CSS += CSS_B1
SUITE.insert(17, ('rue_schoelcher', 'Se souvenir'))
ecrire(ICI, pages, 'Klavyé Kréyòl B1, n° 6', SUITE, 'b1', range(1, 23))
