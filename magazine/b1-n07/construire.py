#!/usr/bin/env python3
"""Numéro 7 du magazine pour adultes qui discutent (B1), l'eau, une richesse : écrit index.html (21 pages A4).

    python3 magazine/fabriquer.py b1-n07

Les phrases en kréyòl sont écrites pour le magazine (kr()), sauf celles que cite() relève dans le corpus.
"""
import sys
from pathlib import Path
ICI = Path(__file__).resolve().parent
sys.path.insert(0, str(ICI.parent))
from adultes import *
from dlo import *
from lakaz import ti_kaz, tab
from nature import herbe
from antan import photo, reponses
pages = []
SUJETS.update({'Six phrases sur le robinet': ('livre', '#C9853A', 23), 'Une fuite devant la porte': ('bulle', '#C41627', 25), 'Pouvoir, devoir, il faut': ('loupe', '#0E5C73', 25), "On peut, on doit, on n'a pas": ('crayon', '#E8A02E', 25), 'De la pluie à votre verre': ('boutey', '#2F8FB8', 27),
               'Proposer, sans imposer': ('bulle', '#C41627', 25), 'Un chiffre qui parle': ('loupe', '#0E5C73', 25), 'Une solution, noir sur blanc': ('crayon', '#E8A02E', 25), 'Onze mots du numéro': ('crayon', '#E8A02E', 25)})
def ph(p, fr): return f'{KR(p)}<small>{fr}</small>'
def coiffe(qui, x, y, k, inv=False, geste='bas'): return f'<g transform="translate({x} {y}) scale({-k if inv else k} {k})">{perso(qui, 0, 0, 1, geste=geste)}</g>'

# 1 couverture
pages.append(couverture(('#CFE9EF', '#1C5B45', '#0F3527'), 'Niveau B1', 'Le magazine pour discuter en kréyòl guadeloupéen', 'N° 7 · Mensuel · Gratuit', "L'eau, une richesse", ['Pouvoir, devoir : trois mots pour agir', 'Proposer une solution, et la défendre', 'An tan lontan : la grande chute de la Lézarde'], 'saut_lezarde_haut', 74,
    robine(120, 172, 2.0) + '<ellipse cx="80" cy="289" rx="40" ry="6" fill="#10202A" opacity=".36" filter="url(#uflou)"/>' + ve(80, 288, 1.75)))

# 2 édito et sommaire
SOM = [(3, 'Dire ce qui ne va pas', 'Six phrases sur le robinet'), (4, 'Pour ou contre', "Payer plus, si l'on use plus ?"), (5, 'À deux voix', 'Une fuite devant la porte'), (6, 'La règle du numéro', 'Pouvoir, devoir, il faut'), (7, 'À vous de choisir', "On peut, on doit, on n'a pas"), (8, 'Expliquer', 'De la pluie à votre verre'), (9, 'Le bon ton', 'Proposer, sans imposer'),
       (10, 'Lecture', "Le seau de Sidoni"), (12, 'Convaincre', 'Un chiffre qui parle'), (13, "À vous d'écrire", 'Une solution, noir sur blanc'), (14, 'An tan lontan', 'La grande chute de la Lézarde'), (16, 'La plante du mois', "Zannanna-bwa, l'ananas-bois"), (17, "L'animal du mois", "Zangi, l'anguille voyageuse"),
       (18, 'Mémoire du pays', 'Le chlordécone, et nos rivières'), (19, 'Mots croisés et solutions', 'Onze mots du numéro'), (20, 'La carte du numéro', 'Lanviwonnaj'), (21, 'À ne pas rater', 'Le calendrier de juin'), (22, 'Notre application', 'Le défi du mois')]
for w in ('Zannanna-bwa', 'Zangi', 'Lanviwonnaj'): kr(w)
pages.append('<div class="colonne">' + decor('saut_lezarde', 'width:100%;height:100%;display:block', '50% 100%') + svg('0 0 70 297', robine(47, 222, .8) + so(28.7, 289, .74, True, '#C41627'), 'position:absolute;inset:0;width:70mm;height:297mm') + '</div>' + boite(76, 16, 122, 52, f'<div class="moien">{kr("Ka nou pé fè ?")}</div><p class="gd">« Que pouvons-nous faire ? » L\'eau coule sur la montagne, et manque au robinet. Se plaindre est facile. Ce mois-ci, vous proposez : ce que l\'on peut, ce que l\'on doit, et par où commencer.</p>')
 + boite(76, 68, 122, 157, ''.join(f'<div class="som"><b><span>{p}</span></b><div><strong>{t}</strong><span>{s}</span></div></div>' for p, t, s in SOM), 'serre quinze')
 + boite(10, 18, 52, 78, "<h2>Vous saurez</h2><ul><li>dire ce que l'on peut, et ce que l'on doit</li><li>proposer une solution</li><li>appuyer une idée sur un chiffre</li><li>signaler une panne</li></ul>", 'clair')
 + boite(10, 105, 52, 66, "<h2>Mode d'emploi</h2><p><b class='kc'>En rouge</b>, le kréyòl. Lisez d'abord sans la traduction.</p><p>Le crayon <span class='cr'>✎</span> signale un exercice. Solutions page 19, ou au bas de la page.</p>", 'clair', 'font-size:12.6pt;line-height:1.26')
 + mentions(226, 56, SOURCES, 'Lora et Source Sans 3', 76, 122, 'oursclair'))

# 3 six phrases : les trois premières sont dans le corpus
SIX = [(cite('Robiné-la ka fui.'), 'Le robinet fuit.'), (cite('Dlo-la pa bon pou bwè') + '.', "L'eau n'est pas bonne à boire."), (cite('Pa ni dlo bon pou bwè pou twa jou') + '.', "Il n'y a pas d'eau potable pour trois jours."), (kr('Dlo-la koupé dépi yè.'), "L'eau est coupée depuis hier."), None, (kr('Fò nou pwotéjé rivyè-la.'), 'Il faut que nous protégions la rivière.')]
SIX[4] = (kr('Ki lè dlo-la ka viré ?'), "À quelle heure l'eau revient-elle ?")
MOTSF = [('robiné', 'le robinet'), ('rézo', 'le réseau'), ('kannal', 'le canal'), ('rivyè', 'la rivière'), ('lanviwonnaj', "l'environnement"), ('séparé', 'séparer, partager')]
DUR = [('Trois jours', 3), ('Une question', 5), ('Un devoir', 6)]
pages.append(rub('Dire ce qui ne va pas', 'Six phrases sur le robinet', "Six phrases à savoir avant d'en avoir besoin. Dites-les à voix haute, sans hausser le ton.")
 + boite(12, 62, 120, 158, ''.join(f'<div class="ep" style="margin-bottom:10.4mm"><b>{i}</b><div><b class="kr" style="font-size:17pt">{p}</b><small>{f}</small></div></div>' for i, (p, f) in enumerate(SIX, 1)) + '<p style="font-size:11pt;margin:0;color:#4A4234">Phrases 1 à 3 : corpus Potomitan.</p>')
 + boite(140, 66, 58, 84, '<h2>Les mots clés</h2><table class="voc un">' + ''.join(f'<tr><td><b class="kr">{kr(a)}</b><small>{b}</small></td></tr>' for a, b in MOTSF) + '</table>', 'jaune')
 + boite(140, 160, 58, 60, f"<h2>Avant de boire</h2><p style='margin:0'>« Pas bonne à boire » ne veut pas toujours dire « pas de lessive ». Demandez : {KR('Ès nou pé bengné ?')} Peut-on se laver ?</p>", 'clair')
 + boite(12, 230, 186, 51, '<h2><span class="cr">✎</span> Quelle phrase ? Écrivez son numéro</h2><div class="reg3">' + ''.join(f'<p class="lig">{a} : <i></i></p>' for a, _ in DUR) + f'</div><p class="lig" style="margin:0">Et chez vous ? {KR("Dlo-la")} <i></i></p>', 'exo'))

# 4 pour ou contre
POUR = [('Dlo pa ka vini tousèl an robiné-la.', "L'eau n'arrive pas toute seule au robinet."), ('Lè i chè, moun ka fè atansyon.', 'Quand elle est chère, on fait attention.'), ('Gwo pisin, gwo pri !', 'Grande piscine, grand prix !'), ('Sa pé péyé réparé rézo-la.', 'Cela peut payer la réparation du réseau.')]
CONTRE = [('On gran fanmi bizwen plis dlo.', "Une grande famille a besoin de plus d'eau."), ('Réparé rézo-la avan !', "Réparez d'abord le réseau !"), ('Jaden an mwen ka ba-nou manjé.', 'Mon jardin nous donne à manger.'), ('Tout moun pé pa péyé.', 'Tout le monde ne peut pas payer.')]
AVIS = [('Gadé konmen moun an kaz-la.', 'Regardez combien on est dans la maison.'), ('Kité dlo pou bwè pa chè.', "Laissez l'eau à boire bon marché."), ('Séré dlo lapli pou jaden-la.', "Gardez l'eau de pluie pour le jardin.")]
col = lambda x, t, l, cls: boite(x, 118, 90, 90, f'<h2>{t}</h2>' + ''.join(f'<p>{ph(a, b)}</p>' for a, b in l), 'avis ' + cls)
pages.append(rub('Pour ou contre', "Payer plus, si l'on use plus ?", "Un prix qui monte quand on ouvre trop le robinet. Juste, ou injuste ?", h=97, pos='50% 100%',
      corps=pp(LUDO, 26, 106, .92, geste='parler') + pp(TITIN, 188, 106, .9, inv=True) + pp(NINA, 156, 106, .86, inv=True)).replace('@D@', 'riviere_peres_peu_commun')
 + bulle(ph('Moun ki ka pran plis ka péyé plis !', 'Qui en prend plus paie plus !'), 'left:56mm;top:40mm;max-width:66mm', ('g', 10, 'bas', .75))
 + bulle(ph('É si ou ni sis timoun ?', 'Et si tu as six enfants ?'), 'left:80mm;top:66mm;width:54mm', ('d', 8, 'bas', .75))
 + col(12, 'Pour', POUR, 'pour') + col(108, 'Contre', CONTRE, 'contre')
 + boite(12, 218, 90, 63, '<h2>Et entre les deux ?</h2>' + ''.join(f'<p>{ph(a, b)}</p>' for a, b in AVIS), 'jaune avis')
 + boite(108, 218, 90, 63, "<h2>Jouez à deux</h2><p>L'un a une piscine. L'autre a un potager et quatre enfants. Il ne reste qu'une citerne pour la semaine.</p><p style='margin:0'>Deux minutes pour vous mettre d'accord. Puis échangez les rôles : l'accord tient-il encore ?</p>", 'clair', 'font-size:12.6pt;line-height:1.27'))

# 5 à deux voix
ENT = [('g', 'Bonjou, madanm. Dlo ka koulé an lari-la, douvan kaz an mwen.', "Bonjour, madame. L'eau coule dans la rue, devant chez moi."), ('d', 'Dépi ki lè ?', 'Depuis quand ?'),
       ('g', 'Dépi lendi. Nou sé senk fanmi, é nou pa ni dlo.', "Depuis lundi. Nous sommes cinq familles, et nous n'avons pas d'eau."), ('d', 'Nou pé vini vandrèdi.', 'Nous pouvons venir vendredi.'),
       ('g', 'Vandrèdi ta ! Ès zòt pé pa vini avan ?', 'Vendredi, c\'est tard ! Vous ne pouvez pas venir avant ?'), ('d', 'Dèmen maten, si ou pé montré-nou chimen-la.', 'Demain matin, si vous pouvez nous montrer le chemin.'), ('g', 'An ké la a sèt è. Ki non a-w, souplé ?', "Je serai là à sept heures. Quel est votre nom, s'il vous plaît ?")]
QENT = [('Le lieu', 'Douvan kaz an mwen.'), ('Depuis quand', 'Dépi lendi.'), ('Combien de personnes', 'Nou sé senk fanmi.'), ('Un nom', 'Ki non a-w ?')]
for _, b in QENT: kr(b)
pages.append(rub('À deux voix', 'Une fuite devant la porte', "Albè appelle le service de l'eau. Il a préparé quatre informations. Les trouvez-vous ?")
 + boite(12, 60, 186, 142, ''.join(f'<p class="{q}">{kr(a)}<small>{b}</small></p>' for q, a, b in ENT), 'sms')
 + boite(12, 212, 90, 69, "<h2>Ce qu'Albè a préparé</h2><table class=\"voc un\">" + ''.join(f'<tr><td><small>{a}</small><b class="kr">{KR(b)}</b></td></tr>' for a, b in QENT) + '</table>', 'jaune', 'font-size:12.4pt')
 + boite(108, 212, 90, 69, f'<h2><span class="cr">✎</span> À votre tour</h2><p>Le robinet de l\'école fuit. Appelez.</p><p class="lig" style="margin:0">{KR("Robiné a")} <i></i></p><p class="lig" style="margin:0">{KR("Dépi")} <i></i></p><p class="lig" style="margin:0">{KR("Ès zòt pé")} <i></i></p>', 'exo', 'font-size:12.8pt;line-height:1.25'))

# 6 la règle : pé, dwèt, fò
vb = lambda t, m: t.replace(m, f'<span class="vb">{m}</span>', 1)
REGLE = [(vb(kr('Nou pé séré dlo lapli.'), 'pé'), "Nous <b>pouvons</b> garder l'eau de pluie."), (vb(kr('Yo dwèt réparé rézo-la.'), 'dwèt'), 'Ils <b>doivent</b> réparer le réseau.'), (vb(kr('Fò ou fèmé robiné-la.'), 'Fò'), '<b>Il faut</b> que tu fermes le robinet.')]
CIT = [(cite('Ka nou pé fè ?'), 'Que pouvons-nous faire ?')]
EXO = [("Nous pouvons garder l'eau.", 'Nou pé séré dlo-la.'), ('Tu ne peux pas boire cette eau.', 'Ou pé pa bwè dlo-lasa.'), ('Ils doivent venir demain.', 'Yo dwèt vini dèmen.'), ('Il faut que nous parlions.', 'Fò nou palé.')]
for _, b in EXO: kr(b)
pages.append(rub('La règle du numéro', 'Pouvoir, devoir, il faut', "Trois petits mots, posés devant le verbe. Aucun ne se conjugue.")
 + boite(12, 62, 186, 74, ''.join(f'<div><p class="kr">{a}</p><small>{f}</small></div>' for a, f in REGLE) + ''.join(f'<div><p class="kr">{a}</p><small>{f}</small><small class="sig">Corpus Potomitan</small></div>' for a, f in CIT), 'quatre petit')
 + boite(12, 146, 58, 135, f"<h2>Trois repères</h2><p><b>Pour dire non</b>, {KR('pa')} se met après {KR('pé')} : {KR('ou pé pa')}, tu ne peux pas. Avec « il faut », il attend la personne : {KR('fò ou pa')}.</p><p><b>{KR('Fò')} ouvre la phrase.</b> La personne vient juste après : {KR('fò ou')}, {KR('fò nou')}, {KR('fò yo')}.</p><p style='margin:0'><b>Plus doux :</b> {KR('ou té ké pé')}, tu pourrais. Avec trois petits mots de plus, l'ordre devient une idée.</p>", 'jaune')
 + boite(76, 146, 122, 116, "<h2><span class=\"cr\">✎</span> Dites-le en kréyòl</h2>" + '<p style="margin:0 0 1.2mm">Possible, obligé, ou nécessaire ? Choisissez votre mot <b>avant</b> d\'écrire.</p>' + ''.join(f'<p class="q1"><b>{i}.</b> {a}</p><p class="lig"><i></i></p>' for i, (a, _) in enumerate(EXO, 1)), 'exo rem')
 + boite(76, 266, 122, 15, '<div>' + ' &nbsp; '.join(f'<b>{i}</b> {b}' for i, (_, b) in enumerate(EXO, 1)) + '</div>', 'inv'))

# 7 choisir
TRI = [('Dlo-la sal : ou', 'bwè-y.', 'pé pa', "L'eau est sale : tu ne peux pas la boire."), ('', 'ou fèmé robiné-la avan ou pati !', 'fò', 'Il faut que tu fermes le robinet avant de partir !'), ('Mè-la', 'réponn moun a komin-la.', 'dwèt', 'Le maire doit répondre aux gens de la commune.'), ('Si ou vlé, nou', 'séparé dlo-la.', 'pé', "Si tu veux, nous pouvons partager l'eau."),
       ('An ni on barik : an', 'séré dlo lapli.', 'pé', "J'ai un tonneau : je peux garder l'eau de pluie."), ('Lapli pa ka tonbé : nou', 'wouzé jaden-la.', 'pé pa', 'Il ne pleut pas : nous ne pouvons pas arroser le jardin.'), ('Ou di sa : alè ou', 'fè-y !', 'dwèt', "Tu l'as dit : maintenant tu dois le faire !"), ('Si nou vlé dlo,', 'nou pwotéjé forè-la.', 'fò', "Si nous voulons de l'eau, il faut que nous protégions la forêt.")]
for a, b, m, _ in TRI: kr(f'{a} {m} {b}')
SUI = [('An kaz an mwen, nou pé', 'Chez moi, nous pouvons…'), ('Komin-la dwèt', 'La commune doit…'), ('Fò timoun', 'Il faut que les enfants…')]
QUES = [('Ka nou pé fè jòdila ?', 'Fèmé robiné-la.'), ('Ka nou dwèt mandé ?', 'On dat.'), ('Ka fò nou sonjé ?', 'Non a moun-la.')]
for a, b in QUES: kr(a); kr(b)
pages.append(rub('À vous de choisir', "On peut, on doit, on n'a pas", f"Quatre mots pour huit phrases : {KR('pé')}, {KR('pé pa')}, {KR('dwèt')}, {KR('fò')}. Chacun sert deux fois.")
 + boite(12, 62, 186, 122, '<h2><span class="cr">✎</span> Complétez</h2><div class="tria">' + ''.join(f'<p><b class="nn">{i}</b><span style="line-height:1.5">{KR(a) if a else ""} <i class="trou" style="border:0;border-bottom:.4mm solid #4A4234"></i> {KR(b)}<small style="line-height:1.2">{f}</small></span></p>' for i, (a, b, _, f) in enumerate(TRI, 1)) + '</div>', 'exo')
 + boite(12, 194, 122, 87, '<h2><span class="cr">✎</span> Continuez librement</h2>' + ''.join(f'<p class="lig" style="margin:0">{KR(a)} <i></i></p><p style="margin:0 0 3mm"><small>{f}</small></p>' for a, f in SUI), 'exo')
 + boite(140, 194, 58, 87, '<h2>Trois questions</h2><table class="voc un">' + ''.join(f'<tr><td><b>{a}</b><b class="kr">{b}</b></td></tr>' for a, b in QUES) + '</table><p style="margin:2mm 0 0;font-size:12pt;line-height:1.24">Ce que l\'on fait ce soir, ce que l\'on réclame, ce que l\'on retient.</p>', 'jaune'))

# 8 expliquer : de la pluie au verre
vg = lambda d: svg('-44 -46 88 50', d)
MONT = pose('M-46 6L-24-22L-10-10L10-34L46 6Z', '#3F7A46') + plat('M10-34L18-14L8-6L46 6Z', '#2F6237', .7)
FILTRE = pose('M-30-30H30V0H-30Z', '#C9D6DB') + ''.join(plat(f'M-28 {a}H28V{a+8}H-28Z', c) for a, c in ((-28, EAU), (-19, '#E3C48A'), (-10, '#8A8478'))) + ''.join(gout(a, 9, .16) for a in (-12, 0, 12))
TER = '<path d="M-46-16Q0-20 46-16V10H-46Z" fill="#A9713A"/><path d="M-46-16Q0-20 46-16V-12Q0-16-46-12Z" fill="#7DB548"/>' + pose('M-46-6H46V2H-46Z', '#7F95A6') + plat('M-46-4H46V-2H-46Z', '#C9D6DB', .7) + pose('M-3-8H3V4H-3Z', '#5F7483')
ETAPES = [(KR('Lapli ka tonbé asi mòn-la.'), 'La pluie tombe sur la montagne.', MONT + lapli(-6, -28, .62)), (KR('Forè-la ka kenbé dlo-la.'), "La forêt retient l'eau.", '<path d="M-46-2Q0-7 46-2V8H-46Z" fill="#7A4E26"/>' + ''.join(pose(f'M{a-3}-2L{a-1.4}-22H{a+1.4}L{a+3}-2Z', '#6B4327') + pose(f'M{a-14}-20C{a-17}-34 {a-6}-44 {a+2}-42C{a+14}-42 {a+17}-30 {a+13}-20Q{a}-14 {a-14}-20Z', c) for a, c in ((-26, '#3F7A46'), (24, '#356B3E'), (0, '#5C9C55'))) + ''.join(gout(a, 7, .13) for a in (-30, -14, 4, 20, 34))),
          (KR('Dlo-la ka désann an rivyè-la.'), "L'eau descend dans la rivière.", pose('M-46-30H-14V6H-46Z', '#6B6456') + pose('M14-30H46V6H14Z', '#7D7462') + pose('M-14-32H14L20 6H-20Z', EAU) + fil('M-6-28L-9 0M4-28L6 0M0-20V-4', '#fff', 1.4)), (KR('Yo ka nétwayé-y.'), 'On la nettoie.', FILTRE),
          (KR('I ka pasé anba tè.'), 'Elle passe sous la terre.', TER), (KR('I ka rivé an vè a-w.'), 'Elle arrive dans votre verre.', robine(15, -28, .56, 16) + ve(3.6, 3, .58))]
FAIT = [('Si pa ni forè, dlo-la ka pati ___.', 'vit', "Sans forêt, l'eau s'en va vite."), ('Si rézo-la vyé, dlo-la ka fui ___ tè.', 'anba', "Si le réseau est vieux, l'eau fuit sous la terre."), ('Si lapli pa ka tonbé, rivyè-la ka ___.', 'désann', 'Si la pluie ne tombe pas, la rivière baisse.')]
for a, b, _ in FAIT: kr(a.replace('___', b))
def phrase_a_trou(a): x, y = a.split('___'); y = y.strip(); return f'{KR(x.strip())} <i class="trait"></i>' + (f' <span class="kr" style="font-weight:700">{y}</span>' if len(y) > 1 else y)
pages.append(rub('Expliquer', 'De la pluie à votre verre', "Un voyage que l'on oublie, parce qu'il finit bien. Racontez-le en montrant les images.")
 + ''.join(f'<div class="et" style="left:{13+63*(i%3)}mm;top:{64+58*(i//3)}mm;width:58mm;height:53mm"><i>{i+1}</i>{vg(d)}<p style="font-size:12.2pt">{a}</p><small>{b}</small></div>' for i, (a, b, d) in enumerate(ETAPES))
 + boite(12, 190, 108, 91, f'<h2><span class="cr">✎</span> Et si… ?</h2><p>Complétez avec {KR("anba")}, {KR("désann")} ou {KR("vit")}.</p>' + ''.join(f'<p style="margin:0;line-height:1.3">{i}. {phrase_a_trou(a)}</p><p style="margin:0 0 2.6mm"><small>{f}</small></p>' for i, (a, _, f) in enumerate(FAIT, 1)), 'exo', 'font-size:12.8pt')
 + boite(126, 190, 72, 91, "<h2>D'où vient-elle ?</h2><p>La Basse-Terre a des montagnes, la pluie, et plus de cinquante cours d'eau. La Grande-Terre est plate et calcaire.</p><p>Alors l'eau voyage : environ neuf litres sur dix de l'eau à boire sont pris en Basse-Terre, et de grosses conduites l'emmènent plus loin.</p><p style='margin:0'>En route, plus de la moitié se perd dans les fuites.</p>", 'jaune', 'font-size:12.8pt;line-height:1.27'))

# 9 le bon ton
DOUX = [('Fò ou aprann séré dlo !', "Il faut que tu apprennes à garder l'eau !", 'É si nou té ka séré dlo lapli ?', "Et si nous gardions l'eau de pluie ?"), ('Ou dwèt réparé sa !', 'Tu dois réparer ça !', 'Ou té ké pé gadé robiné-la èvè mwen ?', 'Tu pourrais regarder le robinet avec moi ?'), ('Sa pé pa maché.', 'Ça ne peut pas marcher.', 'Ka nou ka fè si sa pa ka maché ?', 'Que faisons-nous si ça ne marche pas ?')]
SIT = [('Vous avez une idée, et un doute.', 'É si nou té ka éséyé on mwa ?'), ('Le voisin lave sa voiture à grande eau.', 'An ni on so. Ou vlé-y ?'), ("Personne n'est d'accord.", 'Annou chwazi yonn, pou koumansé.'), ('Quelqu\'un propose mieux que vous.', 'Ou ni rézon. Annou fè sa.'), ("On vous dit : « c'est impossible ».", 'Di-mwen sa ki pé fèt.')]
OS = [2, 4, 0, 3, 1]; CS = {k: 'abcde'[i] for i, k in enumerate(OS)}
pages.append(rub('Le bon ton', 'Proposer, sans imposer', "Une bonne idée mal dite reste sur la table. Posez une question : l'autre la finira pour vous.")
 + boite(12, 62, 186, 66, '<table class="doux"><tr><th>Cela ferme la porte</th><th>Cela l\'ouvre</th></tr>' + ''.join(f'<tr><td><s>{kr(a)}</s><small>{b}</small></td><td>{ph(c, d)}</td></tr>' for a, b, c, d in DOUX) + '</table>')
 + boite(12, 138, 186, 92, '<h2><span class="cr">✎</span> Que dites-vous ?</h2><div class="situ"><div>' + ''.join(f'<p><b class="nn">{i}</b>{a}<i></i></p>' for i, (a, _) in enumerate(SIT, 1)) + '</div><div>' + ''.join(f'<p><b class="nn">{"abcde"[i]}</b>{KR(SIT[k][1])}</p>' for i, k in enumerate(OS)) + '</div></div>', 'exo')
 + boite(12, 238, 186, 43, f'<h2>Le proverbe</h2><p style="font-size:17pt;line-height:1.28;margin:0 0 1mm"><b class="kr">{cite("Yo pa ka chayé dlo an panyen")}.</b></p><p style="margin:0">On ne transporte pas de l\'eau dans un panier. Pour un vieux réseau, l\'image est parfaite : on peut remplir tant qu\'on veut, tout s\'en va par les trous. <small class="sig">« Bel poveb kréyol », Potomitan</small></p>', 'jaune'))

# 10-11 lecture : un récit écrit pour le magazine
R = lambda t: f'<b class="kr">{kr(t)}</b>'
RECIT = [('La nuit', "Sidoni a soixante-dix ans et dort peu. Cette nuit-là, elle entend une goutte. Puis une autre. " + R('Ola dlo-la ka koulé ?') + " Elle descend l'escalier, pieds nus. Dans la cour, le tuyau pleure contre le mur. Elle pose un seau. À l'aube, il est plein."),
         ('Le cahier', "Elle appelle. " + R('Nou pé pa vini alè.') + " Alors Sidoni achète un cahier. Chaque seau, un trait. Lundi, douze. Mardi, treize. Elle arrose les jardins du bas, et les voisins rient : " + R('Ka ou ka fè èvè tousa dlo ?') + " " + R('An ka konté.')),
         ('La réunion', "Un mois plus tard, à la mairie, tout le monde crie. Sidoni attend, puis ouvre son cahier. " + R('Twa san so an on mwa. É sé on sèl lakou.') + " Silence. " + R('Konmen lakou ni an komin-la ?') + " Personne ne sait."),
         ('Le matin', "Deux hommes viennent le jeudi. En une heure, c'est fini. " + R('Dlo-la pa ka koulé ankò, madanm.') + " Sidoni les remercie. Le soir, elle tend l'oreille : rien. Elle n'arrive pas à dormir. Puis elle prend son cahier, et descend voir l'immeuble d'à côté.")]
GLO = [('koulé', 'couler'), ('alè', 'maintenant'), ('tousa', 'tout ça'), ('konté', 'compter'), ('twa san', 'trois cents'), ('mwa', 'le mois'), ('lakou', 'la cour'), ('konmen', 'combien'), ('komin', 'la commune'), ('ankò', 'encore, plus'), ('madanm', 'madame')]
RT = nfc(' '.join(nu(b) for _, b in RECIT)).lower()
for a, _ in GLO: assert nfc(a) in RT, a; kr(a)
QL = [('Que demande Sidoni, la nuit ?', 'ola dlo-la ka koulé'), ('Que lui répond-on, au téléphone ?', 'nou pé pa vini alè'), ('Que fait-elle, dit-elle aux voisins ?', 'an ka konté'), ('Combien de seaux en un mois ?', 'twa san so'), ('Que disent les hommes, à la fin ?', 'dlo-la pa ka koulé ankò')]
for _, b in QL: assert nfc(b) in RT, b; kr(b)
pages.append(rub('Lecture', 'Le seau de Sidoni', h=109, corps='<path d="M0 0H210V112H0Z" fill="#E3C99A"/>' + ''.join(fil(f'M0 {b}H210', '#CFB07C', .6) for b in range(14, 92, 13)) + ''.join(fil(f'M{(b*3)%26+a} {b}V{b+13}', '#CFB07C', .6) for b in range(14, 80, 13) for a in range(0, 210, 26)) + '<path d="M-2 90Q60 86 110 90T214 88V114H-2Z" fill="#8A7A62"/>' + pose('M126-4H133V66H126Z', '#7F95A6') + plat('M127.4-4H129.4V66H127.4Z', '#C9D6DB') + pose('M124 34H135V40H124Z', '#5F7483') + ''.join(gout(129.6, y, .26) for y in (74, 81)) + so(129.5, 104, .52, True, '#2F7FA8') + so(154, 106, .52, True, '#C41627') + so(178, 104, .52, True, '#3E8E6A') + ''.join(so(a, b, .52, True, c) for a, b, c in ((60, 105, '#F2A81D'), (84, 104, '#2F7FA8'), (106, 107, '#C41627'))), pos='50% 40%').replace('@D@', 'saut_lezarde')
 + boite(12, 118, 122, 164, ''.join(f'<h3>{a}</h3><p>{b}</p>' for a, b in RECIT) + '<p class="src">Sidoni est inventée. Ce récit a été écrit pour le magazine.</p>', 'recit')
 + boite(140, 122, 58, 156, '<h2>Les mots nouveaux</h2><table class="voc un">' + ''.join(f'<tr><td><b class="kr">{a}</b><small>{b}</small></td></tr>' for a, b in GLO) + '</table>', 'clair glo'))
pages.append(bandeau(92, corps='<path d="M-2 78Q50 73 106 77T212 74V96H-2Z" fill="#7DB548"/>' + herbe(-2, 78, 214, 10) + pp(ALBE, 60, 90, .95) + pp(NINA, 150, 90, .95, inv=True, geste='parler') + so(105, 88, .66, True, '#2F7FA8'), pos='50% 60%').replace('@D@', 'grand_etang_peu_commun')
 + boite(12, 100, 186, 84, '<h2><span class="cr">✎</span> Répondez avec les mots du texte</h2>' + ''.join(f'<p class="lig">{i}. {q} <i></i></p>' for i, (q, _) in enumerate(QL, 1)), 'exo')
 + boite(12, 194, 122, 87, '<h2><span class="cr">✎</span> Le cahier d\'à côté</h2><p>Sidoni frappe chez les voisins. Que leur dit-elle ?</p>' + ''.join(f'<p class="lig">{KR(a)} <i></i></p>' for a in ['Bonjou ! Ès ou ka tann', 'Fò nou', 'Ou pé', 'Dèmen, nou dwèt']), 'exo')
 + boite(140, 194, 58, 87, "<h2>Discutez-en</h2><p>Pourquoi le cahier a-t-il convaincu, quand les cris n'y arrivaient pas ?</p><p>Pourquoi Sidoni ne dort-elle pas, une fois la fuite réparée ?</p><p style='margin:0'>Et vous, que pourriez-vous compter ?</p>", 'jaune'))

# 12 convaincre : le chiffre se vérifie (une goutte par seconde, 20 gouttes par millilitre)
GOUTTES = 24*3600; LITRES = GOUTTES/20/1000; assert round(LITRES, 1) == 4.3 and 1570 < LITRES*365 < 1580
SI = [('On gout, sé ayen.', "Une goutte, ce n'est rien."), ('Gout apré gout, sé kat lit an on jou.', "Goutte après goutte, c'est quatre litres en un jour."), ('An on lanné, sé pasé mil lit !', "En un an, c'est plus de mille litres !")]
MOIT = [('Si ou fèmé robiné-la,', 'ou ka séré dlo.', "Si tu fermes le robinet, tu gardes de l'eau."), ('Si nou konté sé so-la,', 'yo ké konprann.', 'Si nous comptons les seaux, ils comprendront.'), ('Si forè-la mò,', 'rivyè-la ka mò osi.', 'Si la forêt meurt, la rivière meurt aussi.'), ('Si ou mété on barik,', 'lapli-la ka wouzé jaden a-w.', 'Si tu mets un tonneau, la pluie arrose ton jardin.'), ('Si pon moun pa palé,', 'ayen pa ké chanjé.', 'Si personne ne parle, rien ne changera.')]
for a, _ in SI: kr(a)
for a, b, _ in MOIT: kr(f'{a} {b}')
OM = [3, 1, 4, 0, 2]
pages.append(rub('Convaincre', 'Un chiffre qui parle', "« Beaucoup » ne convainc personne. Comptez : une goutte, un jour, un an.")
 + boite(12, 62, 186, 62, f'<h2>Trois phrases, une goutte</h2><table class="deux">' + ''.join(f'<tr><td><b class="kr">{KR(a)}</b></td><td>{b}</td></tr>' for a, b in SI) + '</table>', 'clair')
 + boite(12, 134, 186, 88, f'<h2><span class="cr">✎</span> Avec {kr("si")}, reliez les deux moitiés</h2><div class="moit"><div>' + ''.join(f'<p><b class="nn">{i}</b><span class="kr">{KR(a)}</span><u></u></p>' for i, (a, *_ ) in enumerate(MOIT, 1)) + '</div><div>' + ''.join(f'<p><u></u><span class="kr">{KR(MOIT[k][1])}</span><b class="nn">{"abcde"[i]}</b></p>' for i, k in enumerate(OM)) + '</div></div>', 'exo serremoit')
 + boite(12, 232, 90, 49, "<h2>Le calcul</h2><p style='margin:0;line-height:1.26'>Une goutte par seconde : un jour en compte 86 400. À vingt gouttes par millilitre, cela fait 4,3 litres. Vérifiez chez vous, avec un verre mesureur et une nuit.</p>", 'jaune', 'font-size:12.6pt')
 + boite(108, 232, 90, 49, f'<h2><span class="cr">✎</span> Votre chiffre</h2><p class="lig">{KR("An on jou, an ka")} <i></i></p><p class="lig">{KR("An on lanné, sé")} <i></i></p>', 'exo'))

# 13 écrire une proposition
KIT = [('Le problème', [('Dlo-la ka fui dépi on mwa.', "L'eau fuit depuis un mois.")]), ('Le chiffre', [('Nou pèd twa san so.', 'Nous avons perdu trois cents seaux.')]),
       ('La solution', [('Nou pé mété on barik an lakou-la.', 'Nous pouvons mettre un tonneau dans la cour.'), ('Zòt dwèt vini avan vandrèdi.', 'Vous devez venir avant vendredi.')]), ('La suite', [('Fò nou viré palé lendi.', 'Il faut que nous en reparlions lundi.'), ('Mèsi pou répons a zòt.', 'Merci de votre réponse.')])]
PLAN = ['Le problème, en une phrase', 'Un chiffre que vous avez compté', 'Ce que vous pouvez faire, ce que les autres doivent faire', 'Quel jour en reparlez-vous ?']
pages.append(rub("À vous d'écrire", 'Une solution, noir sur blanc', "Une lettre au syndic, à la mairie, aux voisins. Une page, pas davantage.")
 + boite(12, 62, 78, 150, '<h2>Des phrases toutes prêtes</h2>' + ''.join(f'<h3>{t}</h3>' + ''.join(f'<p>{ph(a, b)}</p>' for a, b in l) for t, l in KIT), 'jaune avis kit')
 + boite(96, 62, 102, 219, '<h2><span class="cr">✎</span> Votre lettre</h2>' + ''.join(f'<p style="margin:0"><b>{i}. {q}</b></p>' + '<p class="lig large"><i></i></p>' * n for i, (q, n) in enumerate(zip(PLAN, (3, 3, 6, 2)), 1)), 'exo')
 + boite(12, 222, 78, 59, f"<h2>Avant d'envoyer</h2><p style='margin:0'>Comptez vos {KR('dwèt')} et vos {KR('pé')}. Si les autres doivent tout, et que vous ne pouvez rien, recommencez. Une lettre qui offre un coup de main se lit jusqu'au bout.</p>", 'clair'))

# 14-15 an tan lontan : photos du livre de Medhi, p. 12 (magazine/LIEUX.md)
AN = [('Ka i ka tonbé ?', "Qu'est-ce qui tombe ?", 'Dlo-la'), ('Ola moun-la asiz ?', 'Où les gens sont-ils assis ?', 'Asi wòch-la'), ('Ka ki ni bò dlo-la ?', "Qu'y a-t-il près de l'eau ?", 'Wòch é pyébwa')]
AN[0] = ('Ka ki ka tonbé ?', "Qu'est-ce qui tombe ?", 'Dlo-la')
for a, _, r in AN: kr(a); kr(r)
F_ = 'font-size:13.4pt;line-height:1.3'
pages.append(rub('An tan lontan', 'La grande chute de la Lézarde', "On montait la voir de loin. Un photographe a porté jusque-là son appareil de bois.")
 + photo('lezarde', 12, 62, 96, 146.4, '« La Grande Chute de la Lézarde ».')
 + boite(116, 66, 82, 86, "<h2>Regardez bien</h2><p>L'eau est blanche, presque floue : à l'époque, une photo prend du temps, et la cascade n'attend pas.</p><p style='margin:0'>Et les visiteurs ? Cherchez-les au pied de la chute, assis sur les roches. Grâce à eux, on mesure enfin la cascade. Pas de barrière, pas de panneau.</p>", 'jaune', F_)
 + boite(116, 161, 82, 120, "<h2>La vie en ce temps-là</h2><p>En ville, l'eau courante est rare : on fait la queue à la fontaine. Dans les campagnes, on garde la pluie, on puise à la mare ou à la rivière.</p><p>Et là-haut, au-dessus de Petit-Bourg, elle tombe jour et nuit, loin des maisons.</p><p style='margin:0'>Toute l'histoire de l'eau en Guadeloupe tient dans cet écart : elle est là, mais pas toujours où l'on vit. Il faut la conduire. Hier dans un seau, aujourd'hui dans une conduite.</p>", 'clair', F_)
 + boite(12, 224, 96, 57, "<h2>Et aujourd'hui ?</h2><p style='margin:0'>Le Saut de la Lézarde porte toujours ce nom. Le sentier est raide et glissant, et l'eau monte très vite après la pluie : avant d'y aller, demandez au Parc national si l'accès est ouvert.</p>", 'jaune', F_))
pages.append('<i data-titre="La grande chute de la Lézarde, la suite" hidden=""></i>' + photo('prise-d-eau', 12, 16, 116, 75.4, "« Hauteurs du Petit-Bourg. Baigneurs à la prise d'eau ».")
 + boite(136, 20, 62, 84, "<h2>À la prise d'eau</h2><p>Une prise d'eau, c'est l'endroit où l'on arrête un peu la rivière pour en détourner une part.</p><p style='margin:0'>Un petit mur, un bassin : les gens du pays en ont tout de suite fait une baignoire.</p>", 'jaune', F_)
 + boite(12, 114, 90, 66, "<h2>Un geste, deux plaisirs</h2><p style='margin:0'>Le même endroit sert à travailler et à se rafraîchir. On surveille l'eau, on s'y baigne, on y parle. Aujourd'hui, une prise d'eau potable est protégée : se baigner au-dessus, c'est se baigner dans le verre des autres.</p>", 'clair', F_)
 + boite(108, 114, 90, 66, "<h2>Laisser passer</h2><p style='margin:0'>Un mur dans une rivière arrête aussi les animaux qui la remontent : l'ouassou, l'anguille. Sur plusieurs ouvrages, on installe désormais des passes, de petits chemins d'eau faits pour eux.</p>", 'clair', F_)
 + boite(12, 190, 186, 74, '<h2><span class="cr">✎</span> Regardez la grande photo, et répondez</h2><p>Celle de la page 14. Quelques mots suffisent, en kréyòl.</p>' + reponses([(a, b) for a, b, _ in AN]) + f'<p class="lig" style="margin:0;flex-wrap:nowrap"><span style="white-space:nowrap;width:auto">4. À vous : {KR("Si an té la, an té ké")}</span> <i style="flex:1 1 0;min-width:0"></i></p>', 'exo', 'font-size:13pt;line-height:1.28')
 + '<div class="b" style="left:12mm;top:267mm;width:186mm;font-size:10.4pt;line-height:1.25;color:#4A4234"><b>Solutions :</b> ' + ' '.join(f'{i}. {r}.' for i, (*_, r) in enumerate(AN, 1)) + '</div>'
 + '<div class="b" style="left:12mm;top:277mm;width:112mm;font-size:7.6pt;line-height:1.25;color:#4A4234">Photos : cartes postales anciennes de Guadeloupe, page 12 du livre. D\'après « Scènes des Antilles antan lontan », HC Éditions, 2009.</div>')

# 16 la plante du mois. Chaque fait a sa source dans LIEUX.md.
KP = [('zannanna-bwa', "l'ananas-bois"), ('branch', 'la branche'), ('fèy', 'la feuille'), ('flè', 'la fleur'), ('rasin', 'la racine'), ('dlo', "l'eau"), ('forè', 'la forêt')]
GEX = [("Il se nourrit de l'arbre qui le porte.", False), ("Ses feuilles gardent de l'eau.", True), ('De petits animaux y vivent.', True), ("Il n'y en a qu'une espèce ici.", False)]
TRONC = '<path d="M-4 0H190V72H-4Z" fill="#DDEEDD" opacity=".5"/>' + pose('M-6 52C40 44 60 58 96 52S160 44 192 50V66C150 60 130 68 96 66S40 60-6 68Z', '#6B4327') + ''.join(fil(d, '#8E6440', .9) for d in ('M4 58Q40 52 74 60', 'M88 58Q120 62 158 54', 'M20 63Q50 58 80 63')) + ''.join(pose(f'M{a} {b}q6-5 12 0q4 5-6 5q-10 0-6-5Z', '#7DB548') for a, b in ((14, 53), (78, 55), (150, 50)))
pages.append(rub('La plante du mois', "Zannanna-bwa, l'ananas-bois", "Sur une branche, sans un gramme de terre, il a trouvé comment garder l'eau.", h=44, pos='50% 62%').replace('@D@', 'traversee')
 + fenetre(12, 62, 186, 74, 'traversee', TRONC + bwomelya(56, 56, .92) + bwomelya(116, 57, .72, False) + bwomelya(158, 52, .5), '50% 40%')
 + '<div class="nappe" style="left:16mm;top:68mm;width:42mm"><b>zannanna-bwa</b>l\'ananas-bois</div><div class="nappe" style="left:110mm;top:84mm;width:34mm"><b>dlo-la</b>la réserve</div>'
 + boite(12, 146, 112, 66, """<h2>Une citerne en feuilles</h2><p>Ses feuilles se serrent en rosette. La pluie glisse dessus, et reste au cœur : l'ananas-bois porte son propre réservoir. De petits animaux y vivent.</p><p style="margin:0">Il pousse sur un arbre, mais ne lui prend rien : ses racines servent à s'accrocher. C'est un cousin de l'ananas. La Guadeloupe compte vingt-sept espèces de cette famille, dont une ne vit qu'ici, et disparaît.</p>""", 'clair', 'font-size:12.6pt;line-height:1.28')
 + boite(130, 146, 68, 66, "<h2>Les mots de la branche</h2><table class=\"voc\">" + ''.join(f'<tr><td>{kr(a)}</td><td>{b}</td></tr>' for a, b in KP) + '</table>', 'jaune vserre', 'font-size:11.4pt')
 + boite(12, 219, 90, 25, """<h2>Regardez, sans cueillir</h2><p style="margin:0">Arrachez-le, et vous videz la maison de tous ses locataires.</p>""", 'jaune', 'font-size:12.2pt;line-height:1.24')
 + boite(108, 219, 90, 25, """<h2>La date du mois</h2><p style="margin:0"><b style="font:700 13.4pt/1.1 Lora;color:var(--acc)">5 juin.</b> Journée mondiale de l'environnement.</p>""", 'clair', 'font-size:12.2pt;line-height:1.24')
 + boite(12, 251, 186, 30, '<h2><span class="cr">✎</span> Vrai (V) ou faux (F) ?</h2><div class="duo2" style="row-gap:0">' + ''.join(f'<p class="lig" style="margin:0;font-size:11.8pt;flex-wrap:nowrap;min-height:7.6mm"><span style="width:auto;flex:1">{i}. {a}</span><i style="flex:0 0 8mm"></i></p>' for i, (a, _) in enumerate(GEX, 1)) + '</div>', 'exo', 'padding-top:5mm;padding-bottom:1.6mm'))
for w in ('dlo-la',): kr(w)

# 17 l'animal du mois. Pas d'yeux sur l'animal (règle du propriétaire).
FOU = [('zangi', "l'anguille"), ('pwason', 'le poisson'), ('lanmè', 'la mer'), ('rivyè', 'la rivière'), ('wòch', 'la roche'), ('lannuit', 'la nuit'), ('long', 'long')]
FEX = [("Elle y naît, loin d'ici", 'lanmè'), ('Elle y grandit', 'rivyè'), ('Elle se cache dessous', 'wòch'), ('Elle en est un, si, si !', 'pwason')]
for _, b in FEX: kr(b)
FOND = '<path d="M0 0H186V74H0Z" fill="#1F6F7E" opacity=".78"/>' + ''.join(fil(f'M{a} {b}q8-3 16 0', '#D9F2F6', .8, .7) for a, b in ((10, 9), (52, 14), (96, 7), (150, 12), (30, 24), (120, 22))) + '<path d="M-2 62Q50 54 96 59T190 56V78H-2Z" fill="#7A6C52"/>' + ''.join(pose(f'M{a-r} {b}C{a-r} {b-r*.9:.1f} {a+r} {b-r*.9:.1f} {a+r} {b}Q{a} {b+r*.3:.1f} {a-r} {b}Z', c) for a, b, r, c in ((18, 65, 18, '#6B6456'), (168, 63, 21, '#726A5A'), (134, 69, 11, '#857B68')))
pages.append(rub("L'animal du mois", "Zangi, l'anguille voyageuse", "Elle vit sous une pierre, dans nos rivières. Elle est née très loin d'ici.", h=44, pos='50% 70%').replace('@D@', 'saut_lezarde')
 + fenetre(12, 62, 186, 74, 'saut_lezarde', FOND + zangi(88, 42, 1.12) + zangi(146, 24, .34, True), '50% 100%')
 + '<div class="nappe" style="left:22mm;top:70mm;width:32mm"><b>zangi</b>l\'anguille</div>'
 + boite(12, 146, 112, 70, """<h2>Le grand voyage</h2><p>L'anguille d'Amérique naît dans la mer des Sargasses, au milieu de l'Atlantique. Toute petite, transparente, elle se laisse porter par les courants, puis entre dans une rivière.</p><p>Elle y passe des années. Un jour, elle repart vers la mer où elle est née, pond, et meurt.</p><p style="margin:0">Il lui faut donc une rivière sans mur, de la source jusqu'à la mer.</p>""", 'clair', 'font-size:12.8pt;line-height:1.28')
 + boite(130, 146, 68, 70, "<h2>Les mots de la rivière</h2><table class=\"voc\">" + ''.join(f'<tr><td>{kr(a)}</td><td>{b}</td></tr>' for a, b in FOU) + '</table>', 'jaune vserre', 'font-size:11.8pt')
 + boite(12, 224, 186, 21, """<h2>À vous de voir</h2><p style="margin:0">Au bord d'une rivière, cherchez les ouvrages : un barrage, un petit mur. Y a-t-il un passage pour les animaux ?</p>""", 'jaune', 'font-size:12.4pt;line-height:1.24')
 + boite(12, 252, 186, 29, '<h2><span class="cr">✎</span> En un mot de kréyòl</h2><div class="duo2" style="row-gap:0">' + ''.join(f'<p class="lig" style="margin:0"><span style="width:58mm">{i}. {a}</span><i></i></p>' for i, (a, _) in enumerate(FEX, 1)) + '</div>', 'exo', 'padding-top:4.6mm;padding-bottom:1.4mm'))

# 18 mémoire du pays. Chaque fait a sa source dans LIEUX.md.
import memoire; memoire.brancher()
from pwason import kannot
CHLO = [('Yo', 'nétwayé tè-la.', 'Ils doivent nettoyer la terre.', 'dwèt'), ('', 'nou sav.', 'Il faut que nous sachions.', 'Fò'), ('Ou', 'mandé.', 'Tu peux demander.', 'pé')]
pages.append(memoire.page('Le chlordécone, et nos rivières', "Un poison répandu pour sauver des bananes. Il est encore là, et il suit l'eau.",
    ('traversee', memoire.coupe_bananeraie() + kannot(152, 63, .62)),
    [('bannann', 'la banane', 78, 72, 26), ('rivyè', 'la rivière', 112, 100, 25), ('lanmè', 'la mer', 172, 100, 22)],
    ('Vingt ans, et après ?', "<p><b>De 1972 à 1993</b>, dans les bananeraies, on répand un insecticide contre un charançon : le chlordécone. La terre le garde. La pluie l'entraîne vers les rivières, puis vers la mer, où des zones de pêche sont interdites.</p><p><b>2024.</b> En Guadeloupe, on en trouve dans le sang de huit adultes sur dix. C'est moins qu'en 2013.</p><p style='margin:0'><b>12 juin 2026.</b> Une loi le dit enfin : l'État reconnaît sa part de responsabilité.</p>"),
    [('bannann', 'la banane'), ('pwazon', 'le poison'), ('tè', 'la terre'), ('rivyè', 'la rivière'), ('lapèch', 'la pêche'), ('pwason', 'le poisson'), ('lalwa', 'la loi')],
    ('Le débat reste ouvert', f"<p>Réparer : payer les victimes, nettoyer la terre, juger ? La loi fixe des buts. En juin 2026, la justice a confirmé qu'il n'y aurait pas de procès pénal.</p><p style='margin:0'>Par quoi commencer ? {KR('Dapré mwen, fò…')}</p>"),
    ('Écrivez pé, dwèt ou fò', ''.join(f'<p style="margin:0 0 1.1mm;line-height:1.2">{i}. {KR(a) + " " if a else ""}<span class="trou" style="border-bottom:.35mm solid #4A4234"></span> {KR(b)}<br><span style="font-size:10.4pt">{f}</span></p>' for i, (a, b, f, _) in enumerate(CHLO, 1))),
    ' '.join(f'{i}. {KR(r)}.' for i, (*_, r) in enumerate(CHLO, 1)), corps='12pt'))
pages[2] = pages[2].replace('margin-bottom:10.4mm', 'margin-bottom:2.7mm').replace('height:158mm', 'height:118mm') + memoire.saviez(12, 184, 120, 38, 40, '#A9D3DA', '<path d="M-2-2H15C11 10 17 22 12 40H-2Z" fill="#6E6A62"/><path d="M15-2C11 10 17 22 12 40H42V-2Z" fill="#CDE8EE"/><path d="M22-2Q19 18 24 40M32-2Q29 18 34 40" fill="none" stroke="#fff" stroke-width="1.6"/>' + memoire.kolwoch(18, 19, .62, -86),
    f"<p>Le <b>colle-roche</b> naît en rivière. Le courant l'emporte à la mer, tout petit. Puis il revient, et remonte les chutes : son ventre porte une ventouse.</p><p style='margin:0'>{KR('Ti pwason, gran kouraj.')}</p>", '11.6pt')
# 19 mots croisés et solutions
DEF = dict(LANVIWONNAJ='Le mot de la carte, page 20', ROBINÉ='Il fuit, page 3', RÉZO='Il passe sous la terre, et il est vieux', RIVYÈ="L'anguille y grandit", ZANGI='Elle est née loin d\'ici', FORÈ="Elle retient l'eau", DWÈT="Obligé, en un mot", LAPLI='Tout commence avec elle', GOUT="Une par seconde, page 12", BARIK='On y garde la pluie', KONTÉ='Ce que fait Sidoni')
for w in DEF: kr(w.lower())
GX, PX_, LX, HX = croise(DEF); num = numeros(PX_); assert len(PX_) == len(DEF) == 11, len(PX_)
VF_ = lambda l: num_l('V' if v else 'F' for _, v in l)
sol_ = S('Page 3', ' · '.join(str(n) for _, n in DUR)) + S('Page 7', num_l(k for _, _, k, _ in TRI)) + S('Page 8', num_l(b for _, b, _ in FAIT)) + S('Page 9', ' · '.join(f'<b>{i}</b> {CS[i-1]}' for i in range(1, 6)))
sol_ += S('Page 11', num_l(b for _, b in QL)) + S('Page 12', ' · '.join(f'<b>{i}</b> {"abcde"[OM.index(i-1)]}' for i in range(1, 6))) + S('Page 16', VF_(GEX)) + S('Page 17', num_l(b for _, b in FEX))
EC = min(9.6, 94 / LX, 92 / HX); L2 = min(56, 60*LX/HX)
pages.append(rub('Mots croisés', 'Onze mots du numéro', 'Avec les accents. Tous ces mots sont dans les pages précédentes.')
 + boite(12, 62, 100, 106, svg(f'-.5 -.5 {LX*10+1} {HX*10+1}', grille_croisee(GX, num), f'width:{LX*EC:.1f}mm;height:{HX*EC:.1f}mm;margin:0 auto'), 'cx')
 + boite(118, 64, 80, 104, '<h3>Horizontalement</h3>' + definitions(DEF, PX_, num, 'h') + '<h3 style="margin-top:3mm">Verticalement</h3>' + definitions(DEF, PX_, num, 'v'), 'clair df dfp', 'font-size:12.4pt')
 + boite(12, 177, 186, 104, '<h2>Les solutions</h2><div class="solp"><div>' + sol_ + '</div><div><h3>Page 19, à l\'envers</h3>' + svg(f'-.5 -.5 {LX*10+1} {HX*10+1}', grille_croisee(GX, num, True), f'width:{L2:.1f}mm;height:{L2*HX/LX:.1f}mm;transform:rotate(180deg)') + '</div></div>', 'jaune'))

# 20 la carte
carte_du_numero('lanviwonnaj', 'chassecroise', 2)
pages.append(rub('La carte du numéro', 'Lanviwonnaj', h=106, pos='0% 80%').replace('@D@', 'traversee_rare')
 + carte_lue('lanviwonnaj', 136, 42, 50, ('force', 'scene', 'nom', 'jeu', 'etoiles'))
 + legende(120, [('Le nombre : 11', 'Ses onze lettres.'), ('La scène', 'La forêt, le soir.'), ('Le mot', KR('lanviwonnaj')), ('Le jeu', 'Mo an plas.'), ('Trois étoiles', 'Rare.')], '10.6pt')
 + boite(12, 141, 122, 72, f"""<h2>La route qui traverse la forêt</h2><p>On l'appelle la route de la Traversée. Elle coupe la Basse-Terre d'une côte à l'autre, au milieu du Parc national, créé en 1989.</p><p>De la voiture, on ne voit que du vert. Arrêtez-vous, coupez le moteur : partout, de l'eau. Elle goutte des feuilles, court dans les fossés, dort dans les ananas-bois.</p><p style="margin:0">C'est ici que commence votre verre d'eau. {KR('Lanviwonnaj')}, un mot de onze lettres pour une chose simple : ce qui est autour de nous, et sans quoi rien ne coule.</p>""", 'clair', 'font-size:12.4pt;line-height:1.27')
 + boite(140, 141, 58, 72, '<h2>À compter</h2>' + reperes_lieu([('9 sur 10', "Les litres d'eau à boire pris en Basse-Terre, environ."), ('50', "Et plus : ses cours d'eau."), ('2 303e', 'Le rang du mot dans le dictionnaire du clavier.')], 'var(--acc)'), 'jaune')
 + boite(12, 221, 90, 38, f"<h2>Le mot dans le mot</h2><p style='margin:0'>« L'environnement » a gardé son article : {KR('lanviwonnaj')}, comme {KR('lanmè')}, {KR('lapli')}, {KR('lannuit')}.</p>", 'jaune', 'font-size:12.4pt;line-height:1.27')
 + boite(108, 221, 90, 38, "<h2>Où la gagner</h2><p style='margin:0'>Dans l'application, ouvrez l'onglet <b>Jé</b>, puis <b>Mo an plas</b>, niveau Normal.</p>", 'clair', 'font-size:12.4pt')
 + boite(12, 266, 186, 15, f"<p style='margin:0;font-size:12pt;line-height:1.2'><b>À retenir.</b> {KR('Si nou vlé dlo, fò nou pwotéjé forè-la.')} Si nous voulons de l'eau, protégeons la forêt.</p>", 'jaune'))

# 21 le calendrier, 22 l'application : touches comptées par clavier.js
PHRASE = 'Fò nou pwotéjé dlo-la !'
import agenda; agenda.brancher()
pages.append(agenda.page('b1-n07'))
pages.append(promo('b1-n07', 'traversee_haut_rare', 'Une solution ?<br>Écrivez-la.', 'Un clavier qui connaît les mots du kréyòl, et qui vous souffle la suite.',
    'Albè', svg('-16.5 -60 34 34', pp(ALBE, 0, 0, 1)), f'<p class="kr">{kr("Ka nou ka ékri ba mè-la ?")}</p>', kr('Fò nou') + ' <u>pwot</u>',
    f'<p>Albè prépare la lettre au maire. Il manque la dernière phrase :</p><p>{KR(PHRASE)}</p><ol><li>Tapez les premières lettres.</li><li>Touchez le mot dès qu\'il apparaît.</li><li>Recommencez avec une phrase de la page 3.</li></ol>', 14, PHRASE,
    '<p><b>Le mois prochain :</b> la voiture, le bus, le bateau</p><p>famibelle.github.io/KreyolKeyb</p>', pos='50% 100%'))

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
SUITE = [('', ''), ('', ''), ('fontaine_marche', 'Signaler'), ('riviere_peres_peu_commun', 'Discuter'), ('rue_schoelcher', 'Appeler'), ('traversee', 'Comprendre'), ('grand_etang', 'Choisir'), ('saut_lezarde', 'Expliquer'), ('grand_etang', 'Proposer'), ('saut_lezarde', 'Lire'), ('grand_etang_peu_commun', 'Répondre'), ('chutes_carbet', 'Convaincre'), ('rue_schoelcher', 'Écrire'), ('saut_lezarde_rare', 'Regarder'), ('', 'Raconter'),
         ('traversee', 'Planter'), ('saut_lezarde', 'Observer'), ('traversee', 'Jouer'), ('traversee_rare', 'Découvrir'), ('', 'Sortir'), ('', '')]
import adultes; adultes.CSS += CSS_B1
SUITE.insert(17, ('saut_lezarde', 'Se souvenir'))
ecrire(ICI, pages, 'Klavyé Kréyòl B1, n° 7', SUITE, 'b1', range(1, 23))
