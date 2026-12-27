#!/usr/bin/env python3
"""Numéro 2 du magazine pour adultes qui discutent (B1) : écrit index.html (20 pages A4).

    python3 magazine/fabriquer.py b1-n02

Deux sortes de kréyòl : les phrases relevées dans le corpus, au mot près et signées (auteur(), cite()), et les phrases
du magazine (kr()), dont chaque mot est attesté. Les solutions sortent des mêmes données que les exercices.
"""
import sys
from pathlib import Path
ICI = Path(__file__).resolve().parent
sys.path.insert(0, str(ICI.parent))
from adultes import *
import une
from une import colle
pages = []

# ---------- les silhouettes du numéro ----------
une.M.update(casque='M-46 16C-47-18-27-38 0-38C27-38 47-18 46 16L54 20Q57 28 48 30Q0 40-48 30Q-57 28-54 20Z',
    sab='M-47 33L-35 25L-30 12C-10-6 16-26 47-34Q44-10 12 7C-4 15-18 19-26 20L-31 30L-43 40Q-51 41-47 33Z')
une.DETAILS.update(casque=lambda c: (colle('M-9-39C-13-20-13 0-12 18H12C13 0 13-20 9-39Z', eclaircir(c, .3)) + colle('M-54 19Q0 28 54 19L57 30Q0 42-57 30Z', eclaircir(c, -.14))
      + '<path d="M-28-14Q-22-26-15-29" fill="none" stroke="#fff" stroke-width="4" stroke-linecap="round" opacity=".6"/><path d="M-26 15Q-28-12-20-26M26 15Q28-12 20-26" fill="none" stroke="#10202A" stroke-width="1.4" opacity=".25"/>', ''),
    sab=lambda c: ('<path d="M-56 42L-40 20L-25 21L-34 44Z" fill="#6E4420"/><path d="M-24 13C-6-3 18-20 42-29" fill="none" stroke="#fff" stroke-width="2" opacity=".6"/>', ''))
SUJETS.update({"Six façons de dire ce qu'on fait": ('casque', '#E8A02E', 25), "L'entretien d'embauche": ('salut_main', '#A96C43', 23), 'Té ka, et tout revit': ('horloge', '#C41627', 23), 'Une fois, ou souvent ?': ('calendrier', '#C41627', 23), 'Le fil du récit': ('livre', '#C9853A', 23),
               'Tenir bon, sans se fâcher': ('cafe', '#C41627', 25), 'Un mot, deux usages': ('livre', '#C9853A', 23), "Le portrait d'un ancien": ('crayon', '#E8A02E', 25), 'Onze mots du numéro': ('crayon', '#E8A02E', 25)})
TELCHID = 'Sylviane Telchid'
def ph(p, fr): return f'{KR(p)}<small>{fr}</small>'

# 1 couverture
pages.append(couverture(('#4A2444', '#FFF3E0', '#FFF3E0'), 'Niveau B1', 'Le magazine pour discuter en kréyòl guadeloupéen', 'N° 2 · Mensuel · Gratuit', 'Le travail', ['Parler de son métier', 'Raconter le passé avec « té ka »', 'An tan lontan : la canne'], 'memorial_acte_haut', 96,
    sol(112, 276, 62, 4) + decoupe('casque', 112, 236, 122, '#F2B21E')).replace('height:297mm;object-fit:cover">', 'height:209mm;object-fit:cover;object-position:88% 100%">', 1))

# 2 édito et sommaire
SOM = [(3, 'Ils travaillent', "Six façons de dire ce qu'on fait"), (4, 'Pour ou contre', 'Travailler le dimanche ?'), (5, 'Se présenter', "L'entretien d'embauche"), (6, 'La règle du numéro', 'Té ka, et tout revit'), (7, 'À vous de trier', 'Une fois, ou souvent ?'), (8, 'Raconter', 'Le fil du récit'), (9, 'Le bon ton', 'Tenir bon, sans se fâcher'),
       (10, 'Lecture', 'Le jardin kréyòl'), (12, 'Les mots', 'Un mot, deux usages'), (13, "À vous d'écrire", "Le portrait d'un ancien"), (14, 'An tan lontan', "La canne, du champ à l'usine"), (16, 'La plante du mois', 'Kafé, le caféier'), (17, "L'animal du mois", 'Bèf, le bœuf de travail'),
       (18, 'Mémoire du pays', 'Le canal des Rotours'), (19, 'Mots croisés et solutions', 'Onze mots du numéro'), (20, 'La carte du numéro', 'Batiman, et le Mémorial ACTe'), (21, 'À ne pas rater', 'Le calendrier de janvier'), (22, 'Notre application', 'Le défi du mois')]
pages.append('<div class="colonne">' + decor('train_canne', 'width:100%;height:100%;display:block', '78% 100%') + svg('0 0 70 297', pp(LUDO, 24, 293, 1.05, geste='parler'), 'position:absolute;inset:0;width:70mm;height:297mm') + '</div>' + boite(76, 16, 122, 52, f'<div class="moien">{kr("Bonjou !")}</div><p class="gd">« Et vous, que faites-vous dans la vie ? » La question arrive vite, et la réponse mérite mieux que deux mots. Ce mois-ci, vous parlez de votre métier, vous défendez un avis, et vous racontez le travail des anciens.</p>')
 + boite(76, 68, 122, 157, ''.join(f'<div class="som"><b><span>{p}</span></b><div><strong>{t}</strong><span>{s}</span></div></div>' for p, t, s in SOM), 'serre quinze')
 + boite(10, 18, 52, 92, "<h2>Vous saurez</h2><ul><li>dire ce que vous faites</li><li>répondre à un employeur</li><li>raconter une habitude passée</li><li>refuser poliment</li><li>faire un portrait</li></ul>", 'clair')
 + boite(10, 118, 52, 100, f"<h2>Mode d'emploi</h2><p><b class='kc'>En rouge</b>, le kréyòl. Quand une phrase est signée, elle est reprise au mot près.</p><p>Lisez d'abord sans la traduction.</p><p>Le crayon <span class='cr'>✎</span> signale un exercice. Solutions page 19, ou au bas de la page.</p>", 'clair')
 + mentions(226, 56, SOURCES + ' Citations : Sylviane Telchid, « Les cahiers créoles du patrimoine de la Caraïbe », n° 4, CRDP de la Guadeloupe, 2008.', 'Lora et Source Sans 3', 76, 122, 'oursclair'))

# 3 six métiers
SIX = [('An ka travay adan kann', 'Je travaille dans la canne.'), ('an ka travay tè ba mwenmenm.', 'Je cultive la terre, à mon compte.'), ('An ka travay adan on konmès.', 'Je travaille dans un commerce.'), ('An ka travay ba on lantoupriz batiman.', 'Je travaille pour une entreprise de bâtiment.'), ('An ka travay èvè sé touris-la', 'Je travaille avec les touristes.'), ('An ka chèché travay', 'Je cherche du travail.')]
MOTSF = [('travay', 'le travail, travailler'), ('travay tè', 'cultiver la terre'), ('on lantoupriz', 'une entreprise'), ('patwon-la', 'le patron'), ('sé ouvriyé-la', 'les ouvriers'), ('lajan', "l'argent")]
PART = [('dans', 'adan'), ('pour', 'ba'), ('avec', 'èvè')]
assert all(any(f' {b} ' in p for p, _ in SIX) for _, b in PART)
pages.append(rub('Ils travaillent', "Six façons de dire ce qu'on fait", "On ne dit pas seulement son métier. On dit où l'on travaille, pour qui, et avec qui.")
 + boite(12, 62, 120, 158, ''.join(f'<div class="ep" style="margin-bottom:9.4mm"><b>{i}</b><div><b class="kr">{cite(p)[0].upper() + p[1:].rstrip(".")}.</b><small>{f}</small></div></div>' for i, (p, f) in enumerate(SIX, 1)) + f'<p class="src">Phrases du corpus Potomitan.</p>')
 + boite(140, 66, 58, 84, '<h2>Les mots clés</h2><table class="voc un">' + ''.join(f'<tr><td><b class="kr">{kr(a)}</b><small>{b}</small></td></tr>' for a, b in MOTSF) + '</table>', 'jaune')
 + boite(140, 160, 58, 60, f'<h2>Pour demander</h2><p>{ph("Ki travay ou ka fè pou viv ?", "Que faites-vous dans la vie ?")}</p><p style="margin:0">{ph("Ba kimoun ou ka travay ?", "Pour qui travaillez-vous ?")}</p>', 'clair avis')
 + boite(12, 230, 186, 51, '<h2><span class="cr">✎</span> Comment le disent-ils ?</h2><div class="reg3">' + ''.join(f'<p class="lig">{a} : <i></i></p>' for a, _ in PART) + f'</div><p class="lig" style="margin:0">Et vous ? {KR("An ka travay")} <i></i></p>', 'exo'))

# 4 pour ou contre
POUR = [('Sa ki vlé travay pé travay.', 'Ceux qui veulent travailler le peuvent.'), ('Moun ké pé achté pen touléjou.', 'On pourra acheter du pain tous les jours.'), ('Magazen-la ké vann plis.', 'Le magasin vendra davantage.'), ('An bizwen lajan-la.', "J'ai besoin de cet argent.")]
CONTRE = [('Dimanch, sé jou a fanmi.', "Le dimanche, c'est le jour de la famille."), ('Fò nou pozé kò an nou.', 'Il faut que nous nous reposions.'), ('Timoun bizwen fanmi a-yo.', 'Les enfants ont besoin de leur famille.'), ('Lajan sé pa tout biten.', "L'argent n'est pas tout.")]
AVIS = [('Dapré mwen, sé on bon lidé.', "D'après moi, c'est une bonne idée."), ('Ou ni rézon, mé sé pa tout.', "Tu as raison, mais ce n'est pas tout."), ('Mwen, an pa dakò.', "Moi, je ne suis pas d'accord.")]
col = lambda x, t, l, cls: boite(x, 118, 90, 90, f'<h2>{t}</h2>' + ''.join(f'<p>{ph(a, b)}</p>' for a, b in l), 'avis ' + cls)
pages.append(rub('Pour ou contre', 'Travailler le dimanche ?', "Un supermarché veut ouvrir le dimanche. Bonne idée ?", h=97, pos='50% 100%',
      corps=pp(NINA, 22, 104, .92, geste='parler') + pp(ALBE, 47, 104, .92) + pp(LUDO, 161, 104, .92, inv=True) + pp(TITIN, 186, 104, .92, inv=True))
 + bulle(ph("An ké touvé on travay !", "Je trouverai un travail !"), 'left:42mm;top:39mm;max-width:60mm', ('g', 10, 'bas', .75))
 + bulle(ph("Wi, mé ki lè ou ké vwè timoun a-w ?", "Oui, mais quand verras-tu tes enfants ?"), 'left:72mm;top:64mm;width:66mm', ('d', 8, 'bas', .75))
 + col(12, 'Pour', POUR, 'pour') + col(108, 'Contre', CONTRE, 'contre')
 + boite(12, 218, 90, 63, '<h2>Pour donner votre avis</h2>' + ''.join(f'<p>{ph(a, b)}</p>' for a, b in AVIS), 'jaune avis')
 + boite(108, 218, 90, 63, '<h2><span class="cr">✎</span> Et vous ?</h2><p>Répondez à une phrase de chaque colonne, à voix haute. Puis écrivez votre avis :</p>' + '<p class="lig"><i></i></p>' * 2 + '<p class="src">Le magasin et le débat sont imaginaires.</p>', 'exo'))

# 5 l'entretien
ENT = [('g', 'Bonjou, madanm. An vini pou travay-la.', 'Bonjour, madame. Je viens pour le travail.'), ('d', 'Byen bonjou ! Sizé, souplé. Ki travay ou té ka fè avan ?', "Bien le bonjour ! Asseyez-vous, s'il vous plaît. Quel travail faisiez-vous avant ?"),
       ('g', 'An té ka vann an on magazen.', 'Je vendais dans un magasin.'), ('d', 'Poukwa ou vlé travay èvè nou ?', 'Pourquoi voulez-vous travailler avec nous ?'),
       ('g', 'Davwa an enmé palé èvè moun.', "Parce que j'aime parler avec les gens."), ('d', 'Ki lè ou pé koumansé ?', 'Quand pouvez-vous commencer ?'), ('g', 'Lendi, si ou vlé !', 'Lundi, si vous voulez !')]
QENT = [('Ki travay ou té ka fè avan ?', 'An té ka'), ('Poukwa ou vlé travay èvè nou ?', 'Davwa')]
pages.append(rub('Se présenter', "L'entretien d'embauche", 'Nina cherche un travail, Man Titin tient une boutique. Lisez à deux voix.')
 + boite(12, 60, 186, 142, ''.join(f'<p class="{q}">{kr(a)}<small>{b}</small></p>' for q, a, b in ENT), 'sms')
 + boite(12, 212, 124, 69, '<h2><span class="cr">✎</span> À votre tour, répondez</h2>' + ''.join(f'<p style="margin:0">{KR(a)}</p><p class="lig">{KR(b)} <i></i></p>' for a, b in QENT), 'exo')
 + boite(142, 212, 56, 69, f"<h2>À la fin</h2><p>{ph('An ni on kèsyon.', 'J’ai une question.')}</p><p>{ph('Ki jou an ké ka travay ?', 'Quels jours travaillerai-je ?')}</p><p style='margin:0'>{ph('Mèsi pou tan a-w.', 'Merci pour votre temps.')}</p>", 'jaune avis'))

# 6 la règle : té ka
vb = lambda t: re.sub(r'\b([Tt]é ka)\b', r'<span class="vb">\1</span>', t)
REGLE = [('Touléjou, an té ka lévé bonnè.', 'Tous les jours, je me levais tôt.'), ('I té ka vann pwason.', 'Elle vendait du poisson.'), ('Nou té ka travay ansanm.', 'Nous travaillions ensemble.')]
CIT = ('Mi sa yo té ka planté adan jaden kréyòl', "Voici ce qu'on plantait dans le jardin kréyòl")
EXO = [('An ka travay adan kann.', 'Je travaillais dans la canne.'), ('Nou ka maché pou ay lékòl.', "Nous allions à l'école à pied."), ('Yo ka chanté lè yo ka travay.', 'Ils chantaient en travaillant.'), ('I pa ka dòmi ta.', 'Il ne dormait pas tard.')]
EXO = [(a, a.replace(' ka ', ' té ka ') if 'pa ka' not in a else a.replace('pa ka', 'pa té ka'), f) for a, f in EXO]
for a, b, _ in EXO: kr(a); kr(b)
cite(CIT[0])
pages.append(rub('La règle du numéro', 'Té ka, et tout revit', f"{KR('Ka')} dit ce qui se fait. Ajoutez {KR('té')}, le petit mot du passé : vous dites ce qui se faisait.")
 + boite(12, 62, 186, 82, ''.join(f'<div><p class="kr">{vb(kr(a))}</p><small>{f}</small></div>' for a, f in REGLE) + f'<div><p class="kr">{vb(CIT[0])}</p><small>{CIT[1]}</small><small class="sig">{TELCHID}</small></div>', 'quatre petit')
 + boite(12, 154, 58, 127, f"<h2>Trois repères</h2><p><b>Une habitude</b>, un décor, un métier d'avant : {KR('té ka')}.</p><p><b>Un fait, une seule fois</b> : le verbe tout seul. {KR('Yè, an lévé bonnè.')} Hier, je me suis levé tôt.</p><p style='margin:0'><b>Pour dire non</b>, {KR('pa')} passe devant : {KR('an pa té ka travay')}.</p>", 'jaune')
 + boite(76, 154, 122, 107, "<h2><span class=\"cr\">✎</span> D'aujourd'hui à autrefois</h2>" + ''.join(f'<p class="q1"><b>{i}.</b> {KR(a)} <small>{f}</small></p><p class="lig"><i></i></p>' for i, (a, _, f) in enumerate(EXO, 1)), 'exo rem')
 + boite(76, 265, 122, 16, '<div>' + ' &nbsp; '.join(f'<b>{i}</b> {b}' for i, (_, b, _) in enumerate(EXO, 1)) + '</div>', 'inv'))

# 7 trier
TRI = [('Yè, an achté on chapo.', "Hier, j'ai acheté un chapeau.", 'A'), ('Touléjou, nou té ka maché.', 'Tous les jours, nous marchions.', 'B'), ('Lè an té piti, an té ka rété Bastè.', 'Quand j\'étais petit, j\'habitais Basse-Terre.', 'B'), ('Lanné pasé, nou pati Dézirad.', "L'an passé, nous sommes partis à la Désirade.", 'A'),
       ('Avan, an té ka travay isit.', 'Avant, je travaillais ici.', 'B'), ('On jou, i tonbé.', 'Un jour, il est tombé.', 'A'), ('Souvan, yo té ka chanté.', 'Souvent, ils chantaient.', 'B'), ('Bonmaten-la, i vann tout pwason a-y.', 'Ce matin, elle a vendu tous ses poissons.', 'A')]
for a, _, k in TRI: assert ('té ka' in a) == (k == 'B'), a
TEMPS = [('avan', 'avant'), ('touléjou', 'tous les jours'), ('chak simenn', 'chaque semaine'), ('souvan', 'souvent'), ('yè', 'hier'), ('on jou', 'un jour'), ('lanné pasé', "l'an passé")]
SUI = [('Avan, an té ka', 'Avant, je…'), ('Lè an té piti, nou té ka', "Quand j'étais petit, nous…"), ('Mé on jou,', 'Mais un jour…')]
pages.append(rub('À vous de trier', 'Une fois, ou souvent ?', 'Le premier mot de la phrase vous met souvent sur la voie.')
 + boite(12, 62, 186, 122, f'<h2><span class="cr">✎</span> Écrivez A ou B</h2><p style="margin:0 0 2mm"><b>A</b>, cela s\'est passé une fois. <b>B</b>, c\'était l\'habitude.</p><div class="tria">' + ''.join(f'<p><b class="nn">{i}</b><span>{KR(a)}<small>{f}</small></span><i></i></p>' for i, (a, f, _) in enumerate(TRI, 1)) + '</div>', 'exo')
 + boite(12, 194, 122, 87, '<h2><span class="cr">✎</span> Continuez librement</h2>' + ''.join(f'<p class="lig" style="margin:0">{KR(a)} <i></i></p><p style="margin:0 0 2.4mm"><small>{f}</small></p>' for a, f in SUI) + '<p class="lig"><i></i></p>', 'exo')
 + boite(140, 194, 58, 87, '<h2>Les mots du temps</h2><table class="voc un">' + ''.join(f'<tr><td><b class="kr">{kr(a)}</b><small>{b}</small></td></tr>' for a, b in TEMPS) + '</table>', 'jaune'))

# 8 le fil du récit
FIL = [('', 'Lè', 'an té piti, papa an mwen té ka travay tè.', "Quand j'étais petit, mon père cultivait la terre."), ('I té ka lévé', 'avan', 'solèy-la.', 'Il se levait avant le soleil.'), ('I té ka travay', 'jis', 'a midi.', "Il travaillait jusqu'à midi."),
       ('', 'Apré sa,', 'i té ka manjé, é i té ka pozé kò a-y.', 'Après cela, il mangeait, et il se reposait.'), ('', 'Pannan', 'i té ka dòmi, nou té ka jwé.', 'Pendant qu\'il dormait, nous jouions.'), ('I pa ka travay ankò', 'dépi', 'dis lanné.', 'Il ne travaille plus depuis dix ans.')]
for a, b, c, _ in FIL: kr(f'{a} {b} {c}'.strip())
BANQUE = ['jis', 'Pannan', 'avan', 'dépi', 'Lè', 'Apré sa,']; assert sorted(BANQUE) == sorted(b for _, b, *_ in FIL)
VBS = [('travay', 'travailler'), ('vann', 'vendre'), ('fè', 'faire'), ('lévé', 'se lever')]
PR = [('an', 'je'), ('ou', 'tu, vous'), ('i', 'il, elle'), ('nou', 'nous'), ('zòt', 'vous, à plusieurs'), ('yo', 'ils, elles')]
pages.append(rub('Raconter', 'Le fil du récit', "Albè raconte son père. Un bon récit tient par ses petits mots.")
 + boite(12, 62, 186, 113, '<h2><span class="cr">✎</span> Remettez les petits mots</h2><p class="banque">' + ''.join(f'<b>{kr(b)}</b>' for b in BANQUE) + '</p>' + ''.join(f'<p class="lig tr" style="margin:0"><b>{i}</b> {KR(a) if a else ""} <i></i> {KR(c)}</p><p style="margin:0 0 1.4mm 7mm"><small>{f}</small></p>' for i, (a, _, c, f) in enumerate(FIL, 1)), 'exo tonex')
 + boite(12, 182, 186, 71, '<table class="conj b1 court"><tr><th></th>' + ''.join(f'<th>{kr(k)}<span>{f}</span></th>' for k, f in VBS) + '</tr>' + ''.join(f'<tr><td>{g}</td>' + ''.join(f'<td>{kr(f"{x} té ka {k}")}</td>' for k, _ in VBS) + '</tr>' for x, g in PR) + '</table>')
 + boite(12, 258, 186, 23, f"<p style='margin:0'><b>Une seule forme pour tout le monde.</b> Pour poser la question, mettez {KR('ès')} devant : {KR('Ès ou té ka travay isit ?')} Travailliez-vous ici ?</p>", 'jaune'))

# 9 le bon ton
TON = [('An', 'té ké vlé', 'palé ba-w, souplé.', "Je voudrais vous parler, s'il vous plaît."), ('An', 'pé ké pé', 'vini dèmen.', 'Je ne pourrai pas venir demain.'), ('Ès an', 'pé', 'pati pli bonnè ?', 'Puis-je partir plus tôt ?'), ('An', 'bizwen', 'on jou pou fanmi an mwen.', "J'ai besoin d'un jour pour ma famille."), ('An', 'pa dakò', 'èvè sa.', "Je ne suis pas d'accord avec cela.")]
BT = ['bizwen', 'pé ké pé', 'té ké vlé', 'pa dakò', 'pé']; assert sorted(BT) == sorted(b for _, b, *_ in TON)
for a, v, b, _ in TON: kr(f'{a} {v} {b}')
SIT = [('Vous arrivez en retard.', 'Èskizé-mwen, pa té ni bis.'), ('On vous en demande trop.', 'An pé ké pé fè tousa jòdi-la.'), ("Un collègue a réussi.", 'Ou fè on bèl travay !'), ("Vous n'avez pas compris.", 'Èspliké-mwen sa ankò, souplé.'), ('Un collègue a besoin de vous.', 'Nou la pou édé-w.')]
OS = [3, 0, 4, 2, 1]; CS = {k: 'abcde'[i] for i, k in enumerate(OS)}
pages.append(rub('Le bon ton', 'Tenir bon, sans se fâcher', 'Demander, refuser, remercier : au travail, le ton compte autant que les mots.')
 + boite(12, 62, 186, 110, '<h2><span class="cr">✎</span> Complétez</h2><p class="banque">' + ''.join(f'<b>{kr(b)}</b>' for b in BT) + '</p>' + ''.join(f'<p class="lig tr" style="margin:0"><b>{i}</b> {KR(a)} <i></i> {KR(b)}</p><p style="margin:0 0 2mm 7mm"><small>{f}</small></p>' for i, (a, _, b, f) in enumerate(TON, 1)), 'exo tonex')
 + boite(12, 182, 186, 99, '<h2><span class="cr">✎</span> Que dites-vous ?</h2><div class="situ"><div>' + ''.join(f'<p><b class="nn">{i}</b>{a}<i></i></p>' for i, (a, _) in enumerate(SIT, 1)) + '</div><div>' + ''.join(f'<p><b class="nn">{"abcde"[i]}</b>{KR(SIT[k][1])}</p>' for i, k in enumerate(OS)) + '</div></div>', 'exo'))

# 10-11 lecture : le récit est en français, chaque phrase en rouge est de Sylviane Telchid
Q = lambda p: f'<b class="kr">{cite(p)}</b>'
RECIT = [('Un jardin qui vient de loin', Q('Dépi antan a lèsklavaj, té ja tini jaden kréyòl.') + " On n'y travaillait pas pour le maître : " + Q('sé té pou zèsklav é sé zèsklav ki té ka woulé adan') + '.'),
         ('Deux outils, et des bras', "On brûlait d'abord les herbes, puis on retournait la terre. Avec quoi ? Pas de machine : " + Q('zouti a-yo sé té piplis sab èvè hou') + '.'),
         ('Tout ce qui nourrit', Q('Mi sa yo té ka planté adan jaden kréyòl : patat, ziyanm, malanga, mannyòk, onlo kalité pwa, pòyò, pyé fwi kon papay.') + ' Des racines, des légumes, des fruits : de quoi remplir la marmite.'),
         ('Le bon endroit', "Où le cherche-t-on ? Souvent " + Q('owa on rivyè, asi on mòn oben adan on fon') + ', car ' + Q('sé la ki tini bon fréchè') + '. La terre y reste humide, et elle donne bien.')]
GLO = [('dépi antan a', 'depuis le temps de'), ('lèsklavaj', "l'esclavage"), ('zèsklav', "l'esclave"), ('woulé', 'travailler dur, ici'), ('zouti', "l'outil"), ('sab', 'le sabre, le coutelas'), ('hou', 'la houe'), ('onlo kalité pwa', 'toutes sortes de pois'), ('pòyò', 'la banane verte'), ('on mòn', 'une colline'), ('adan on fon', 'dans un creux'), ('fréchè', 'la fraîcheur')]
RT = nfc(' '.join(nu(b) for _, b in RECIT)).lower()
for a, _ in GLO: assert nfc(a) in RT, a; kr(a)
QL = [('Depuis quand ce jardin existe-t-il ?', 'dépi antan a lèsklavaj'), ('Quels étaient les deux outils ?', 'sab èvè hou'), ("Quel fruit l'autrice cite-t-elle ?", 'papay'), ("Près de quelle eau le plante-t-on ?", 'owa on rivyè'), ("Que trouve-t-on de bon à ces endroits ?", 'bon fréchè')]
for _, b in QL: assert nfc(b) in RT, b; kr(b)
pages.append(rub('Lecture', 'Le jardin kréyòl', h=109, corps=pp(ALBE, 92, 104, 1, geste='montrer') + pp(LUDO, 142, 104, 1, inv=True), pos='100% 100%')
 + boite(12, 118, 122, 164, ''.join(f'<h3>{a}</h3><p>{b}</p>' for a, b in RECIT) + f'<p class="src">En rouge : Sylviane Telchid (1941-2023), grande voix du kréyòl.</p>', 'recit')
 + boite(140, 122, 58, 156, '<h2>Les mots nouveaux</h2><table class="voc un">' + ''.join(f'<tr><td><b class="kr">{a}</b><small>{b}</small></td></tr>' for a, b in GLO) + '</table>', 'clair glo'))
pages.append(bandeau(92, corps=pp(NINA, 78, 86, .95) + pp(TITIN, 150, 86, .95, inv=True, geste='parler'), pos='0% 100%')
 + boite(12, 100, 186, 84, '<h2><span class="cr">✎</span> Répondez avec les mots du texte</h2>' + ''.join(f'<p class="lig">{i}. {q} <i></i></p>' for i, (q, _) in enumerate(QL, 1)), 'exo')
 + boite(12, 194, 122, 87, '<h2><span class="cr">✎</span> Et chez vous ?</h2><p>Un jardin, un balcon, un souvenir : racontez.</p>' + ''.join(f'<p class="lig">{KR(a)} <i></i></p>' for a in ['Avan, nou té ka planté', 'Jòdi-la, ni', 'An enmé', 'Zouti an mwen, sé']), 'exo')
 + boite(140, 194, 58, 87, "<h2>Travailler pour soi</h2><p>Toute la semaine, l'esclave travaille pour un maître, sans être payé. Le jardin, lui, le nourrit.</p><p style='margin:0'>Avez-vous, vous aussi, un travail que vous ne faites que pour vous ? Parlez-en.</p>", 'jaune'))

# 12 deux mots pour une chose, sans dire lequel est le bon
DEUX = [('tini', 'ni', 'avoir, il y a'), ('owa', 'bò', 'près de'), ('onlo', 'onpil', 'beaucoup de'), ('oben', 'ou byen', 'ou, ou bien')]
for a, b, _ in DEUX: kr(a); kr(b)
REC = [('sé la ki tini bon fréchè', 'sé la ki ni bon fréchè', "c'est là qu'il fait bien frais"), ('owa on rivyè', 'bò on rivyè', "près d'une rivière"), ('onlo kalité pwa', 'onpil kalité pwa', 'beaucoup de sortes de pois'), ('asi on mòn oben adan on fon', 'asi on mòn ou byen adan on fon', 'sur une colline ou dans un creux')]
for a, b, _ in REC: cite(a); kr(b)
PLANT = [('ziyanm', "l'igname"), ('mannyòk', 'le manioc'), ('pòyò', 'la banane verte'), ('patat', 'la patate douce')]
for a, _ in PLANT: cite(a)
OO = [2, 0, 3, 1]
SIMU = 'https://famibelle.github.io/KreyolKeyb/simulateur.html'
pages.append(rub('Les mots', 'Un mot, deux usages', "D'une commune à l'autre, d'un auteur à l'autre, le mot change. Aucune faute : vous entendrez les deux.")
 + boite(12, 68, 116, 68, '<table class="conj b1"><tr><th>Vous lirez</th><th>Ou bien</th><th></th></tr>' + ''.join(f'<tr><td class="kr" style="color:#A3174A">{a}</td><td>{b}</td><td style="color:#4A4234;font-weight:400;font-size:12pt">{c}</td></tr>' for a, b, c in DEUX) + '</table>')
 + boite(134, 72, 64, 58, "<h2>Lequel choisir ?</h2><p style='margin:0'>Celui de votre famille, ou de la personne qui vous parle. L'important est de reconnaître l'autre quand il passe.</p>", 'jaune')
 + boite(12, 144, 116, 76, "<h2><span class=\"cr\">✎</span> Dites-le avec l'autre mot</h2>" + ''.join(f'<p style="margin:0;line-height:1.2"><b class="kr">{a}</b> <small>{f}</small></p><p class="lig" style="margin:0 0 1.4mm;min-height:7.4mm"><i></i></p>' for a, _, f in REC), 'exo')
 + boite(134, 144, 64, 76, '<h2>Entraînez-vous</h2><div class="ecou">' + qr(SIMU, 'essayer le clavier en ligne') + '</div><p class="pt">Le clavier en ligne, sans rien installer. Écrivez vos phrases, il propose les mots.</p>', 'clair')
 + boite(12, 230, 186, 51, '<h2><span class="cr">✎</span> Quatre plantes du jardin</h2><div class="moit ois"><div>' + ''.join(f'<p><b class="nn">{i}</b><b class="kr">{a}</b><u></u></p>' for i, (a, _) in enumerate(PLANT, 1)) + '</div><div>' + ''.join(f'<p><u></u><b style="flex:1;font-weight:400">{PLANT[k][1]}</b><b class="nn">{"ABCD"[i]}</b></p>' for i, k in enumerate(OO)) + '</div></div>', 'exo'))

# 13 écrire
KIT = [('Qui ?', [('Granpapa an mwen té ka travay tè.', 'Mon grand-père cultivait la terre.')]), ('Sa journée', [('I té ka lévé avan solèy-la.', 'Il se levait avant le soleil.'), ('I té ka maché pou ay travay.', 'Il marchait pour aller travailler.')]),
       ('Ses mots', [('I té ka di nou : « Annou ! »', 'Il nous disait : « Allons-y ! »')]), ('Et vous', [('Mwen, an pa té ké pé fè sa.', 'Moi, je ne pourrais pas le faire.')])]
PLAN = ['De qui parlez-vous ? Où vivait cette personne ?', 'Que faisait-elle, du matin au soir ?', 'Un souvenir précis, une seule fois', "Qu'en pensez-vous aujourd'hui ?"]
pages.append(rub("À vous d'écrire", "Le portrait d'un ancien", "Un parent, un voisin, une marchande : racontez son travail en quelques lignes.")
 + boite(12, 62, 78, 150, '<h2>Des phrases toutes prêtes</h2>' + ''.join(f'<h3>{t}</h3>' + ''.join(f'<p>{ph(a, b)}</p>' for a, b in l) for t, l in KIT), 'jaune avis kit')
 + boite(96, 62, 102, 219, '<h2><span class="cr">✎</span> Votre brouillon</h2>' + ''.join(f'<p style="margin:0"><b>{i}. {q}</b></p>' + '<p class="lig large"><i></i></p>' * n for i, (q, n) in enumerate(zip(PLAN, (3, 5, 4, 3)), 1)), 'exo')
 + boite(12, 222, 78, 59, f"<h2>Avant d'écrire</h2><p style='margin:0'>Demandez à la personne, si vous le pouvez. {KR('Ki travay ou té ka fè ?')} Puis écoutez, et notez ses mots à elle.</p>", 'clair'))

# 14-15 an tan lontan (sources : magazine/LIEUX.md)
from antan import double, reponses
TEKA = [('Fanm ka maré kann-la.', 'Des femmes attachent la canne.'), ('Bèf ka halé kann-la.', 'Des bœufs tirent la canne.'), ('Tren-la ka rivé an lizin-la.', "Le train arrive à l'usine.")]
TEKA = [(a, b, a.replace(' ka ', ' té ka ')) for a, b in TEKA]
for *_, r in TEKA: kr(r)
pages += double("La canne, du champ à l'usine", "Couper, attacher, charger, livrer : au début du XXe siècle, une grande partie de l'île vit au rythme du sucre.",
    [('coupe-abymes-242', 97.3, 'Les Abymes, la coupe de la canne.')],
    f"<p>Cherchez les femmes en robe claire, courbées au milieu des cannes coupées.</p><p>Qui est debout ? Qui est assis, et sur quoi ?</p><p>{KR('kann-la')}, la canne<br>{KR('chapo-la')}, le chapeau<br>{KR('chouval-la')}, le cheval</p><p style='margin:0'>Qui semble regarder le photographe ?</p>",
    ('La vie en ce temps-là', "<p>On sarcle, on coupe, on attache, on porte. Les hommes coupent, les femmes lient les cannes en paquets : ce sont les amarreuses. Des enfants travaillent aussi, dans les « petites bandes ».</p><p>Du haut de son cheval, le géreur surveille et donne les ordres. Le salaire est maigre.</p><p style='margin:0'>Beaucoup de parents n'ont alors qu'une idée : envoyer leurs enfants à l'école, pour qu'ils ne connaissent pas cela.</p>"),
    ('cabrouets', ''),
    ("Vers l'usine", "<p>Des charrettes à grandes roues, les cabrouets, portent la canne, tirées par des bœufs ou des mulets. Des trains et des chalands la mènent plus loin.</p><p style='margin:0'>En février 1910, les ouvriers se mettent en grève pour leur salaire. Avaient-ils raison ? Discutez-en, avec les mots de la page 4.</p>"),
    ('train-darboussier', 90, 54.1, "Pointe-à-Pitre, un train de cannes arrive à l'usine Darboussier."),
    ('An tan lontan', '<p>Racontez comme autrefois, avec ' + KR('té ka') + '. Puis dites ce que vous en pensez.</p>' + reponses([(a, b) for a, b, _ in TEKA]) + '<p class="lig" style="margin:0;flex-wrap:nowrap"><span style="white-space:nowrap;width:auto">4. À vous : ' + KR('Dapré mwen, travay-lasa té') + '</span> <i style="flex:1 1 0;min-width:0"></i></p>'),
    'Photos : cartes postales du début du XXe siècle (détails) ; le train, « La Guadeloupe illustrée ».', ' '.join(f'{i}. {r}' for i, (*_, r) in enumerate(TEKA, 1)))

# 16 la plante du mois. Chaque fait a sa source dans LIEUX.md ; les mots viennent du corpus et des gloses.
from nature import pied_kafe, herbe, bef, papier, feuille_ovale, FEUILLE, FEUILLE_CLAIRE, CERISE
KAF_MOTS = [('kafé', 'le café'), ('flè', 'la fleur'), ('grenn', 'la graine'), ('fèy', 'la feuille'), ('jaden', 'le jardin'), ('travay', 'le travail'), ('mòn', 'la colline')]
KAF_EX = [('la fleur', 'flè'), ('la graine', 'grenn'), ('la feuille', 'fèy'), ('le jardin', 'jaden')]
for _, b in KAF_EX: kr(b)
pages.append(rub('La plante du mois', 'Kafé, le caféier', "Sur la Côte-sous-le-Vent, le café a fait vivre des vallées entières. Il en reste une habitation debout, au fond de la sienne.", h=44, pos='50% 62%')
 + fenetre(12, 66, 186, 66, 'bouillante', herbe(0, 44, 186, 22)
           + pied_kafe(58, 57, 1.38) + pied_kafe(138, 59, 1.05)
           + f'<g transform="translate(176 50) rotate(22)">{papier(feuille_ovale(8.5), FEUILLE_CLAIRE)}</g>'
           + f'<g transform="translate(20 52) rotate(-20)">{papier(feuille_ovale(7.5), FEUILLE)}</g>')
 + f'<div class="nappe" style="left:88mm;top:116mm;width:56mm">{KR("kafé")}le caféier, en fleurs et en cerises</div>'
 + boite(12, 142, 108, 62, """<h2>De la fleur à la cerise</h2><p>Le caféier porte ses branches par paires, étagées le long d'une tige droite. Il fleurit blanc, d'un coup, après la pluie ; puis les fruits mûrissent et rougissent, un à un. On les appelle des cerises, et chacune tient deux graines.</p><p>Gabriel de Clieu développe cette culture en Martinique dans les années 1720, et œuvre pour l'introduire en Guadeloupe. Les vallées de la Côte-sous-le-Vent s'en couvrent, puis le café recule.</p><p style="margin:0">À Vieux-Habitants, la plus ancienne commune de l'île, l'habitation La Grivelière a produit du café <b>jusqu'en 1983</b>. Elle est classée monument historique depuis 1987.</p>""", 'clair', 'font-size:11.6pt;line-height:1.2')
 + boite(126, 142, 72, 62, '<h2>Les mots du café</h2><table class="voc">' + ''.join(f'<tr><td>{kr(a)}</td><td>{b}</td></tr>' for a, b in KAF_MOTS) + '</table>', 'jaune vserre', 'font-size:11.6pt')
 + boite(12, 210, 186, 32, """<h2>La date du mois</h2><p style="margin:0"><b style="font:700 15pt/1.1 Lora;color:var(--acc)">1916.</b> Des cuisinières de Pointe-à-Pitre fondent leur mutuelle, une tontine qui paie à chacune un enterrement digne. Ce sont des femmes de métier, souvent employées de maison, qui s'organisent entre elles. C'est de là que vient la fête des cuisinières, le samedi le plus proche du 10 août, jour de saint Laurent, leur patron.</p>""", 'clair', 'font-size:12.2pt;line-height:1.24')
 + boite(12, 248, 186, 33, '<h2><span class="cr">✎</span> Écrivez chaque partie de la plante, en kréyòl</h2><div class="duo2">' + ''.join(f'<p class="lig"><span style="width:30mm">{i}. {a}</span><i></i></p>' for i, (a, _) in enumerate(KAF_EX, 1)) + '</div>', 'exo'))

# 17 l'animal du mois. Pas d'yeux sur l'animal (règle du propriétaire).
BEF_MOTS = [('bèf', 'le bœuf'), ('kabwèt', 'la charrette'), ('travay', 'le travail'), ('tè', 'la terre'), ('zèb', "l'herbe"), ('chimen', 'le chemin'), ('chanté', 'chanter')]
BEF_VF = [('Les attelages courent par catégories A, B et C.', True), ('Les chants de labour servaient à appeler les acheteurs.', False),
          ('À Marie-Galante, des associations mènent encore des attelages.', True), ("Le bœuf créole est aujourd'hui le plus répandu dans les attelages.", False)]
pages.append(rub("L'animal du mois", 'Bèf, le bœuf de travail', "Il a tiré la canne jusqu'à l'usine. Il tire encore, le dimanche, devant des gradins pleins.", h=44, pos='50% 72%')
 + fenetre(12, 66, 186, 66, 'cabrouets', herbe(0, 50, 186, 16) + bef(70, 60, 1.42) + bef(148, 54, .78, True), '50% 100%')
 + f'<div class="nappe" style="left:34mm;top:120mm;width:44mm">{KR("bèf")}le bœuf créole</div>'
 + boite(12, 142, 108, 62, """<h2>Un animal de travail</h2><p>Longtemps, c'est lui qui a porté la canne coupée jusqu'au bord de la route, et la charrette jusqu'à l'usine. Le travail a changé de main, pas le bœuf : on l'attelle encore, pour le concours.</p><p>Les bœufs-tirants courent par catégories, A, B et C, menés par des associations, à Sainte-Anne comme à Anse-Bertrand, devant des gradins pleins.</p><p style="margin:0">À Marie-Galante, l'inventaire du patrimoine a enregistré les <b>chants de labour</b> : on chantait pour donner la cadence et guider les animaux. Deux associations y mènent les attelages, Les Forçats et Les Rapides.</p>""", 'clair', 'font-size:11.6pt;line-height:1.2')
 + boite(126, 142, 72, 62, '<h2>Les mots du bœuf</h2><table class="voc">' + ''.join(f'<tr><td>{kr(a)}</td><td>{b}</td></tr>' for a, b in BEF_MOTS) + '</table>', 'jaune vserre', 'font-size:11.6pt')
 + boite(12, 208, 90, 32, """<h2>Une race qui s'efface</h2><p style="margin:0">Le bœuf créole se fait rare : dans les attelages, il cède la place à des croisés, plus lourds. L'inventaire agricole le note depuis des années.</p>""", 'jaune', 'font-size:11.6pt;line-height:1.22')
 + boite(108, 208, 90, 32, f"""<h2>Ce que dit le corpus</h2><p style="margin:0">{KR('Poukisa nou ka vwè tout bèf maré bò chimen ?')}<br>« Pourquoi voit-on tous ces bœufs attachés au bord du chemin ? »</p>""", 'clair', 'font-size:11.2pt;line-height:1.2')
 + boite(12, 244, 186, 37, '<h2><span class="cr">✎</span> Vrai ou faux ?</h2><table class="vf" style="font-size:11.4pt"><tr><th></th><th>vrai</th><th>faux</th></tr>' + ''.join(f'<tr><td>{i}. {q}</td><td><i></i></td><td><i></i></td></tr>' for i, (q, _) in enumerate(BEF_VF, 1)) + '</table>', 'exo vserre'))
cite('Poukisa nou ka vwè tout bèf maré bò chimen ?')

# 14 (encart) et 18 : la mangouste, et le canal des Rotours. Sources dans LIEUX.md.
import memoire; memoire.brancher()
from memoire import mangous, pied_kann
import re as _re
_i = pages[13].rindex('style="', 0, pages[13].index('La vie en ce temps-là')); _j = pages[13].index('"', _i + 7); VIE = pages[13][_i:_j]
assert _re.search(r'top:176\.3\d*mm.*height:100\.\d+mm', VIE), VIE
pages[13] = pages[13].replace(VIE, _re.sub(r'height:[\d.]+mm', 'height:57mm', VIE)).replace('font-size:15.6pt;line-height:1.34', 'font-size:14.6pt;line-height:1.3') + memoire.saviez(12, 238, 186, 41, 62, '#F1DDA6', '<path d="M-2 35Q30 32 64 34.6V42H-2Z" fill="#8A5A34"/>' + ''.join(pied_kann(x, 37, k) for x, k in ((8, .56), (55, .54))) + mangous(33, 37.8, .56),
    f'<p>Vers la fin du XIXe siècle, les planteurs font venir la <b>mangouste</b> contre les rats de la canne. Les rats sont restés. La mangouste s\'attaque aussi aux oiseaux et aux reptiles du pays.</p><p style="margin:0">{KR(cite("mété mangous an kaloj poul"))}, mettre la mangouste dans le poulailler. <small>Proverbes du site Potomitan</small></p>', '12pt')
KAN = [('Yo ka fouyé tè-la.', 'Ils creusent la terre.', 'Yo té ka fouyé tè-la.'), ('Bato ka pòté sik.', 'Des bateaux portent du sucre.', 'Bato té ka pòté sik.'), ('Travay-la rèd.', 'Le travail est dur.', 'Travay-la té rèd.')]
for *_, r in KAN: kr(r)
pages.append(memoire.page('Le canal des Rotours', "Il traverse Morne-à-l'Eau sans faire de bruit. On oublie que des hommes l'ont creusé.",
    ('chalands', ''), [('kannal-la', 'le canal', 22, 126, 34), ('bato-la', 'le bateau', 78, 127, 34)],
    ('Des bras, et des vies', "<p>Entre 1826 et 1829, des centaines d'hommes creusent un canal entre la plaine de Grippon et la mer. Les uns sont libres, les autres esclaves. Une trentaine y seraient morts.</p><p>Le canal assèche les marais, et la canne gagne du terrain. Puis des chalands y portent le sucre, jusqu'en 1979.</p><p style='margin:0'>Il a reçu le nom du gouverneur, le baron des Rotours. Pas celui des hommes qui l'ont creusé.</p>"),
    [('kannal', 'le canal'), ('fouyé', 'creuser'), ('tè', 'la terre'), ('sik', 'le sucre'), ('pòté', 'porter, apporter'), ('zèsklav', "l'esclave"), ('rèd', 'dur, pénible')],
    ('À qui le nom ?', f"<p>Faut-il rebaptiser le canal, ou raconter toute son histoire sur une plaque ? Donnez votre avis : {KR('Dapré mwen, fò nou…')}</p><p style='margin:0'>Dans un dialogue du corpus, on dit {KR('kannal Déwotou')}, et l'on y attrape des crabes.</p>"),
    ('Racontez le chantier, au passé', ''.join(f'<p class="lig" style="margin:0;font-size:12pt;min-height:9.4mm;flex-wrap:nowrap"><span style="width:auto;white-space:nowrap">{i}. {KR(a)}</span><i></i></p>' for i, (a, _, _) in enumerate(KAN, 1)) + f'<p style="margin:1.6mm 0 0;font-size:10.8pt">Attention, la phrase 3 se passe de {KR("ka")}.</p>'),
    ' '.join(f'{i}. {r}' for i, (*_, r) in enumerate(KAN, 1)), cadrage='50% 72%'))

# 19 mots croisés et solutions
DEF = dict(TRAVAY='Le sujet de ce numéro', PATWON="Il dirige l'entreprise", LAJAN='On le gagne, puis il file', JADEN='Il est kréyòl, page 10', ZOUTI='Le coutelas en est un', KANN='Elle donne le sucre', LIZIN='Le train de cannes y arrive', DIMANCH='Faut-il travailler ce jour-là ?', KONMÈS='On y vend, on y achète', TIMOUN='Ils ont besoin de leur famille', BATIMAN='La carte du numéro')
for w in DEF: kr(w.lower())
GX, PX_, LX, HX = croise(DEF); num = numeros(PX_); assert len(PX_) == len(DEF) == 11
sol_ = (S('Page 3', num_l(b for _, b in PART)) + S('Page 7', ' · '.join(f'<b>{i}</b> {k}' for i, (*_, k) in enumerate(TRI, 1))) + S('Page 8', num_l(b.rstrip(',') for _, b, *_ in FIL)) + S('Page 9', num_l(v for _, v, _, _ in TON) + '<br>' + ' · '.join(f'<b>{i}</b> {CS[i-1]}' for i in range(1, 6)))
  + S('Page 11', num_l(b for _, b in QL)) + S('Page 16', num_l(b for _, b in KAF_EX)) + S('Page 17', ' · '.join(f'<b>{i}</b> {"vrai" if v else "faux"}' for i, (_, v) in enumerate(BEF_VF, 1))) + S('Page 12', ' · '.join(b for _, b, _ in REC) + '<br>' + ' · '.join(f'<b>{i}</b> {"ABCD"[OO.index(i-1)]}' for i in range(1, 5))))
EC = min(9.6, 94 / LX, 92 / HX)
pages.append(rub('Mots croisés', 'Onze mots du numéro', 'Avec les accents. Tous ces mots sont dans les pages précédentes, ou presque.')
 + boite(12, 62, 100, 106, svg(f'-.5 -.5 {LX*10+1} {HX*10+1}', grille_croisee(GX, num), f'width:{LX*EC:.1f}mm;height:{HX*EC:.1f}mm;margin:0 auto'), 'cx')
 + boite(118, 64, 80, 104, '<h3>Horizontalement</h3>' + definitions(DEF, PX_, num, 'h') + '<h3 style="margin-top:3mm">Verticalement</h3>' + definitions(DEF, PX_, num, 'v'), 'clair df dfp', 'font-size:12.4pt')
 + boite(12, 174, 186, 107, '<h2>Les solutions</h2><div class="solp"><div>' + sol_ + '</div><div><h3>Page 19, à l\'envers</h3>' + svg(f'-.5 -.5 {LX*10+1} {HX*10+1}', grille_croisee(GX, num, True), f'width:{min(56, 66*LX/HX):.1f}mm;height:{min(56, 66*LX/HX)*HX/LX:.1f}mm;transform:rotate(180deg)') + '</div></div>', 'jaune'))

# 20 la carte
carte_du_numero('batiman', 'chassecroise', 1)
pages.append(rub('La carte du numéro', 'Batiman, le bâtiment', h=106, pos='0% 100%')
 + carte_lue('batiman', 136, 42, 50, ('force', 'scene', 'nom', 'jeu', 'etoiles'))
 + legende(120, [('Le nombre : 7', 'Ses sept lettres.'), ('La scène', 'Le Mémorial ACTe, le soir.'), ('Le mot', KR('batiman')), ('Le jeu', 'Mo an plas.'), ('Trois étoiles', 'Rare.')], '10.6pt')
 + boite(12, 141, 122, 68, """<h2>Derrière la carte, un vrai lieu</h2><p>Souvenez-vous du train de la page 15 : il arrivait à l'usine Darboussier. Pendant plus d'un siècle, on y a fait du sucre, au bord de la rade de Pointe-à-Pitre.</p><p>L'usine a fermé. Sur son terrain se dresse aujourd'hui le <b>Mémorial ACTe</b>, un musée consacré à l'histoire de la traite et de l'esclavage.</p><p style="margin:0"><b>À voir :</b> la longue passerelle qui mène au jardin du Morne Mémoire. Et sur la carte, un pélican sur son poteau.</p>""", 'clair', 'font-size:12.4pt')
 + boite(140, 141, 58, 68, '<h2>Trois repères</h2>' + reperes_lieu([('1869', "L'usine Darboussier est terminée."), ('1980', 'Elle ferme ses portes.'), ('2015', 'Le Mémorial ACTe ouvre au même endroit.')], 'var(--acc)'), 'jaune')
 + boite(12, 217, 90, 40, f"<h2>À retenir</h2><p style='margin:0'>{Q('An ka travay ba on lantoupriz batiman.')}<br>Je travaille pour une entreprise de bâtiment.</p><p class='src' style='margin-top:1mm'>Corpus Potomitan, cité sur la carte.</p>", 'jaune', 'font-size:11.8pt;line-height:1.25')
 + boite(108, 217, 90, 40, "<h2>Où la gagner</h2><p style='margin:0'>Dans l'application, ouvrez l'onglet <b>Jé</b>, puis <b>Mo an plas</b>, niveau Facile. Chaque mot trouvé devient une carte de votre carnet.</p>", 'clair', 'font-size:12pt')
 + boite(12, 265, 186, 16, f"<h2>Une pause jeu, à deux</h2><p style='margin:0;font-size:11.8pt;line-height:1.2'>Mimez un métier. L'autre devine : {KR('Ou ka vann pen !')} Puis on échange.</p>", 'jaune'))

# 21 le calendrier, 22 l'application : touches comptées par clavier.js
PHRASE = 'I té ka travay adan kann.'
import agenda; agenda.brancher()
pages.append(agenda.page('b1-n02'))
pages.append(promo('b1-n02', 'memorial_acte_haut', 'Une histoire de famille ?<br>Écrivez-la.', 'Un clavier qui connaît les mots du kréyòl, et qui vous souffle la suite.',
    'Nina', svg('-16.5 -60 34 34', pp(NINA, 0, 0, 1)), f'<p class="kr">{kr("Ki travay granpapa a-w té ka fè ?")}</p>', kr('I té ka travay') + ' <u>ad</u>',
    f'<p>Nina vous interroge sur votre grand-père. Répondez-lui :</p><p>{KR(PHRASE)}</p><ol><li>Tapez les premières lettres.</li><li>Touchez le mot dès qu\'il apparaît.</li><li>Recommencez avec votre histoire.</li></ol>', 11, PHRASE,
    '<p><b>Le mois prochain :</b> le carnaval</p><p>famibelle.github.io/KreyolKeyb</p>', pos='100% 100%'))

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
SUITE = [('', ''), ('', ''), ('fontaine_marche', 'Lire'), ('marche_trois_rivieres', 'Discuter'), ('rue_schoelcher', 'Répondre'), ('train_canne', 'Comprendre'), ('riviere_peres', 'Trier'), ('traversee', 'Raconter'), ('datcha', 'Demander'), ('recolte_cacao', 'Lire'), ('riviere_peres', 'Répondre'), ('sofaia', 'Comparer'), ('mamelles', 'Écrire'), ('train_canne', 'Regarder'), ('', 'Raconter'),
         ('bouillante', 'Planter'), ('cabrouets', 'Observer'), ('grand_cul_de_sac', 'Se souvenir'), ('grand_etang', 'Jouer'), ('memorial_acte', 'Découvrir'), ('', 'Sortir'), ('', '')]
CSS_B1 += '.page .b.serre.quinze .som{padding:.95mm 0!important}.quinze .som>div{line-height:1.02}.quinze .som strong,.quinze .som div span{line-height:1.02}.quinze .som>b{height:7mm}'      # seize lignes au sommaire
import adultes; adultes.CSS += CSS_B1
ecrire(ICI, pages, 'Klavyé Kréyòl B1, n° 2', SUITE, 'b1', range(1, 23))
