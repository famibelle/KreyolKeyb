#!/usr/bin/env python3
"""Numéro 1 du magazine pour adultes qui discutent (B1) : écrit index.html (22 pages A4).

    python3 magazine/fabriquer.py b1-n01

Deux sortes de kréyòl : les phrases d'auteurs, au mot près et signées (auteur()), et les phrases
du magazine (kr()), dont chaque mot est attesté. Les solutions sortent des mêmes données que les exercices.
"""
import sys
from pathlib import Path
ICI = Path(__file__).resolve().parent
sys.path.insert(0, str(ICI.parent))
from adultes import *
pages = []
SUJETS.update({'Six phrases pour la mangrove': ('livre', '#C9853A', 23), 'Neuf façons de répondre': ('bulle', '#C41627', 25), 'Si, et tout devient possible': ('krab', '#3D7FB5', 25), 'Six phrases coupées en deux': ('cle', '#D09A1E', 24), 'Je voudrais, on pourrait': ('parasol', '#C41627', 25), 'Demander sans brusquer': ('cafe', '#C41627', 25),
               'Deux façons de s\'écrire': ('note', '#C41627', 23), 'Un message à la mairie': ('boite_lettres', '#C41627', 24), 'Onze mots du numéro': ('crayon', '#E8A02E', 25)})
MARGA, ANDRE = 'Marga Anzala', 'André Alidor'
def auteur(p, fr, a):
    """Une phrase d'auteur, sa traduction, son nom."""
    return f'<b class="kr">{cite(p)}</b><small>{fr}</small><small class="sig">{a}</small>'
def ph(p, fr): return f'{KR(p)}<small>{fr}</small>'
maj = lambda a: a[0].upper() + a[1:]

# 1 couverture
pages.append(couverture(('#4A2444', '#FFF3E0', '#FFF3E0'), 'Niveau B1', 'Le magazine pour discuter en kréyòl guadeloupéen', 'N° 1 · Mensuel · Gratuit', 'Sauver la mangrove', ['Visiter, ou laisser en paix ?', 'Si, et tout devient possible', 'Quatre palétuviers à reconnaître'], 'grand_cul_de_sac_net_haut', 96,
    sol(108, 281, 62, 4) + decoupe('krab', 108, 238, 128, '#3D7FB5')))

# 2 édito et sommaire
SOM = [(3, 'Ils la défendent', 'Six phrases pour la mangrove'), (4, 'Deux avis', 'Visiter la mangrove ?'), (5, 'Oui, oui mais, non', 'Neuf façons de répondre'), (6, 'La règle du numéro', 'Si, et tout devient possible'), (7, 'À vous de relier', 'Six phrases coupées en deux'), (8, 'Dire poliment', 'Je voudrais, on pourrait'), (9, 'Le bon ton', 'Cinq situations'),
       (10, 'Lecture', 'Les quatre palétuviers'), (12, "L'orthographe", "Deux façons de s'écrire"), (13, "À vous d'écrire", 'Un message à la mairie'), (14, 'An tan lontan', 'Traverser la Rivière Salée'), (16, 'Lieux spirituels', "Là où murmurent nos ancêtres"), (17, 'Mémoire du pays', 'Le palétuvier rouge'), (18, "L'animal du mois", 'Krab a bab, le crabe à barbe'), (19, 'Vivre ensemble', 'Qui vit dans la mangrove ?'), (20, 'Mots croisés et solutions', 'Onze mots du numéro'), (21, 'La carte du numéro', 'Krab, et la mangrove'), (22, 'Notre application', 'Le défi du mois')]
pages.append('<div class="colonne">' + decor('grand_cul_de_sac_net', 'width:100%;height:100%;display:block', '60% 100%') + svg('0 0 70 297', pp(ALBE, 26, 293, 1.05, inv=True, geste='montrer'), 'position:absolute;inset:0;width:70mm;height:297mm') + '</div>' + boite(76, 16, 122, 18, f'<div class="moien">{kr("Bonjou !")}</div>') + edito('b1-n01')
 + boite(76, 91, 122, 133, ''.join(f'<div class="som"><b><span>{p}</span></b><div><strong>{t}</strong><span>{s}</span></div></div>' for p, t, s in SOM), 'somed')
 + boite(10, 18, 52, 88, "<h2>Vous saurez</h2><ul><li>donner votre avis</li><li>approuver, nuancer, refuser</li><li>imaginer avec « si »</li><li>demander poliment</li><li>lire des phrases d'auteurs</li></ul>", 'clair')
 + boite(10, 114, 52, 100, f"<h2>Mode d'emploi</h2><p><b class='kc'>En rouge</b>, le kréyòl. Quand une phrase est signée, elle vient d'un vrai texte, au mot près.</p><p>Lisez d'abord sans la traduction.</p><p>Le crayon <span class='cr'>✎</span> signale un exercice. Solutions page 20, ou au bas de la page.</p>", 'clair')
 + mentions(226, 56, SOURCES + ' Citations : Marga Anzala, « Zyé a Mangrov\'la » ; André Alidor, « Mèsi bèl mangwòv », 2024.', 'Lora et Source Sans 3', 76, 122, 'oursclair'))

# 3 six phrases
SIX = [('Ou ka baré van a siklon pou pwotéjé nou.', 'Tu arrêtes le vent des cyclones pour nous protéger.', ANDRE), ('Mèsi pou sa ou ka fè pou pwason !', 'Merci pour ce que tu fais pour les poissons !', ANDRE), ("On bèl ti paradis konsa, mangwòv la, yo ka wongné'y toupatou.", 'Un si beau petit paradis, la mangrove, et on la grignote de partout.', MARGA),
       ('Fò sa chanje !', 'Il faut que ça change !', MARGA), ('Yo poko asé nonbré ! Fò nou travay !', 'Ils ne sont pas encore assez nombreux ! Il faut nous mettre au travail !', ANDRE), ('Annou pa lésé mangwòv an nou mò', 'Ne laissons pas mourir notre mangrove', MARGA)]
MOTSF = [('mangwòv-la', 'la mangrove'), ('on palétivyé', 'un palétuvier'), ('siklon-la', 'le cyclone'), ('pwotéjé', 'protéger'), ('lanati', 'la nature'), ('dlo salé', "l'eau salée")]
PART = [('partout', 'toupatou'), ('pas encore', 'poko'), ('il faut', 'fò')]
assert all(any(b in p.lower() for p, *_ in SIX) for _, b in PART)
pages.append(rub('Ils la défendent', 'Six phrases pour la mangrove', "Deux voix guadeloupéennes, un même combat. L'une lui parle, l'autre parle pour elle.")
 + boite(12, 62, 120, 164, ''.join(f'<div class="ep"><b>{i}</b><div>{auteur(*x)}</div></div>' for i, x in enumerate(SIX, 1)))
 + boite(140, 66, 58, 84, '<h2>Les mots clés</h2><table class="voc un">' + ''.join(f'<tr><td><b class="kr">{kr(a)}</b><small>{b}</small></td></tr>' for a, b in MOTSF) + '</table>', 'jaune')
 + boite(140, 160, 58, 66, f'<h2>D\'où viennent-elles ?</h2><p style="margin:0">De deux textes récents : <b>Zyé a Mangrov\'la</b>, « les yeux de la mangrove », et <b>Mèsi bèl mangwòv</b>, « merci, belle mangrove ».</p>', 'clair', 'font-size:12.6pt')
 + boite(12, 236, 186, 45, '<h2><span class="cr">✎</span> Comment le disent-ils ?</h2><div class="reg3">' + ''.join(f'<p class="lig">{a} : <i></i></p>' for a, _ in PART) + '</div><p style="margin:0">Et vous, laquelle de ces phrases mettriez-vous sur une affiche ?</p>', 'exo'))
kr('lanati')

# 4 pour ou contre
# Tout le monde ici veut protéger la mangrove : on ne débat pas de sa destruction (Medhi, 29 décembre 2026)
POUR = [('Lè ou konnèt, ou ka pwotéjé.', 'Quand on connaît, on protège.'), ('Timoun ké aprann non a sé pyébwa-la.', 'Les enfants apprendront le nom des arbres.'), ('Nou ké vwè sé zwazo-la.', 'Nous verrons les oiseaux.'), ('Sa ka bay moun travay.', 'Cela donne du travail à des gens.')]
CONTRE = [('Motè-la ka fè zwazo-la pati.', "Le moteur fait partir l'oiseau."), ('Moun ka lésé plastik.', 'Des gens laissent du plastique.'), ('Lésé ti pwason-la trankil.', 'Laissez le petit poisson tranquille.'), ('Mangwòv-la pa bizwen nou.', "La mangrove n'a pas besoin de nous.")]
AVIS = [('Dapré mwen, sé on bon lidé.', "D'après moi, c'est une bonne idée."), ('An ka kwè ou ni rézon.', 'Je crois que tu as raison.'), ('Mwen, an pa dakò.', "Moi, je ne suis pas d'accord.")]
col = lambda x, t, l, cls: boite(x, 118, 90, 90, f'<h2>{t}</h2>' + ''.join(f'<p>{ph(a, b)}</p>' for a, b in l), 'avis ' + cls)
pages.append(rub('Deux avis', 'Visiter la mangrove ?', "Tous veulent la protéger. Faut-il y emmener du monde, ou la laisser en paix ?", h=97, pos='50% 100%',
      corps=pp(LUDO, 22, 104, .92) + pp(TITIN, 47, 104, .92, geste='parler') + pp(NINA, 161, 104, .92, inv=True) + pp(ALBE, 186, 104, .92, inv=True))
 + bulle(ph("Annou montré-yo mangwòv-la !", "Montrons-leur la mangrove !"), 'left:68mm;top:40mm;max-width:60mm', ('g', 10, 'bas', .75))
 + bulle(ph("Wi, mé san motè !", "Oui, mais sans moteur !"), 'left:72mm;top:64mm;width:66mm', ('d', 8, 'bas', .75))
 + col(12, 'La visiter', POUR, 'pour') + col(108, 'La laisser en paix', CONTRE, 'pour')
 + boite(12, 218, 90, 63, '<h2>Pour donner votre avis</h2>' + ''.join(f'<p>{ph(a, b)}</p>' for a, b in AVIS), 'jaune avis')
 + boite(108, 218, 90, 63, '<h2><span class="cr">✎</span> Et vous ?</h2><p>Répondez à une phrase de chaque colonne, à voix haute. Puis écrivez votre avis :</p>' + '<p class="lig"><i></i></p>' * 2 + '<p class="src">La discussion est imaginaire.</p>', 'exo'))

# 5 répondre
OUI = [('Wi, ou ni rézon !', 'Oui, tu as raison !'), ('An dakò èvè-w.', "Je suis d'accord avec toi."), ('Sé vré, ou byen di sa.', "C'est vrai, tu l'as bien dit.")]
MAIS = [('Ou ni rézon, mé sé pa tout.', "Tu as raison, mais ce n'est pas tout."), ('Pétèt, mé an pa sèten.', "Peut-être, mais je n'en suis pas sûr."), ('Sé on bon lidé, mé i chè.', "C'est une bonne idée, mais elle est chère.")]
NON = [('An pa dakò èvè-w.', "Je ne suis pas d'accord avec toi."), ('Awa, ou pa ni rézon.', "Non, tu n'as pas raison."), ('Awa, sé pa vré menm !', "Non, ce n'est pas vrai du tout !")]
QUE = [('Ès fò nou planté plis pyébwa ?', "Faut-il planter plus d'arbres ?"), ('Ès ni twòp loto Gwadloup ?', 'Y a-t-il trop de voitures en Guadeloupe ?')]
band = lambda y, t, l, cls: boite(12, y, 186, 38, f'<h2>{t}</h2><div class="tri">' + ''.join(f'<p>{ph(a, b)}</p>' for a, b in l) + '</div>', 'avis ' + cls)
pages.append(rub('Oui, oui mais, non', 'Neuf façons de répondre', 'Une bonne réponse commence souvent par un pas vers l\'autre. Choisissez la vôtre.')
 + band(64, 'Oui', OUI, 'pour') + band(110, 'Oui, mais…', MAIS, 'mais') + band(156, 'Non', NON, 'contre')
 + boite(12, 204, 128, 77, '<h2><span class="cr">✎</span> On vous demande… répondez !</h2>' + ''.join(f'<p style="margin:0;line-height:1.2">{KR(a)}<br><small>{b}</small></p><p class="lig"><i></i></p>' for a, b in QUE), 'exo')
 + boite(146, 204, 52, 77, f"<h2>À un, à plusieurs</h2><p>{KR('èvè-w')}, avec toi, ou avec vous si vous parlez à une seule personne.</p><p style='margin:0'>{KR('èvè zòt')}, avec vous, dès qu'il y a deux personnes.</p>", 'jaune', 'font-size:12.8pt'))

# 6 la règle : si… té…, … té ké…
vb = lambda t: re.sub(r'\b(té ké|té)\b', r'<span class="vb">\1</span>', t)
REGLE = [('Si an té ni on kannòt, an té ké vini.', "Si j'avais un canot, je viendrais."), ('Si ou té la, an té ké kontan.', 'Si tu étais là, je serais content.'), ('Si nou té ni tan, nou té ké palé.', 'Si nous avions le temps, nous parlerions.')]
CIT = ('Men, si yo té fléchi, kalkilé, yo té ké konprann', "Mais s'ils réfléchissaient, s'ils calculaient, ils comprendraient")
EXO = [('Si an ni tan, an ké vini.', 'Si an té ni tan, an té ké vini.', "Si j'avais le temps, je viendrais."), ('Si ou vlé, nou ké palé.', 'Si ou té vlé, nou té ké palé.', 'Si tu voulais, nous parlerions.'), ('Si lanmè-la bèl, yo ké bengné.', 'Si lanmè-la té bèl, yo té ké bengné.', 'Si la mer était belle, ils se baigneraient.'), ('Si i sav sa, i ké kontan.', 'Si i té sav sa, i té ké kontan.', 'Si elle savait cela, elle serait contente.')]
for a, b, _ in EXO: kr(a); kr(b); assert b.replace('té ké', 'ké').replace(' té ', ' ', 1) == a, a
cite(CIT[0])
pages.append(rub('La règle du numéro', 'Si, et tout devient possible', "Pour imaginer, glissez <b>té</b> dans les deux moitiés de la phrase. C'est toute la recette.")
 + boite(12, 62, 186, 82, ''.join(f'<div><p class="kr">{vb(kr(a))}</p><small>{f}</small></div>' for a, f in REGLE) + f'<div><p class="kr">{vb(CIT[0])}</p><small>{CIT[1]}</small><small class="sig">{ANDRE}</small></div>', 'quatre petit')
 + boite(12, 154, 58, 127, f"<h2>Trois repères</h2><p><b>Après {KR('si')}</b>, mettez {KR('té')}, le petit mot du passé.</p><p><b>Dans l'autre moitié</b>, mettez {KR('té ké')} : le passé, et le futur.</p><p style='margin:0'><b>Sans {KR('té')}</b>, vous ne rêvez plus, vous prévoyez : {KR('Si an ni tan, an ké vini.')}</p>", 'jaune')
 + boite(76, 154, 122, 107, '<h2><span class="cr">✎</span> Du projet au rêve</h2>' + ''.join(f'<p class="q1"><b>{i}.</b> {KR(a)} <small>{f}</small></p><p class="lig"><i></i></p>' for i, (a, _, f) in enumerate(EXO, 1)), 'exo rem')
 + boite(76, 265, 122, 16, '<div>' + ' &nbsp; '.join(f'<b>{i}</b> {b}' for i, (_, b, _) in enumerate(EXO, 1)) + '</div>', 'inv'))

# 7 relier
REL = [('An ka rété akaz,', 'davwa an malad', 'parce que'), ('An lévé bonnè,', 'pou vwè solèy-la lévé', 'pour'), ('Mèt chapo a-w,', 'lè solèy-la cho', 'quand'), ('An ké vini,', 'si an ni tan', 'si'), ('I las,', 'mé i kontan', 'mais'), ('Nou ké soti,', 'menm si lapli ka tonbé', 'même si')]
for a, b, _ in REL: kr(f'{a} {b}')
OD = [3, 5, 0, 4, 1, 2]; CLE = {k: 'ABCDEF'[i] for i, k in enumerate(OD)}
SUI = [('Fò nou pwotéjé mangwòv-la', 'davwa', 'Nous devons protéger la mangrove, parce que…'), ('An té ké kontan', 'si', 'Je serais content, si…'), ('Ou ni rézon', 'mé', 'Tu as raison, mais…')]
pages.append(rub('À vous de relier', 'Six phrases coupées en deux', 'Chaque début a perdu sa fin. Le sens et le petit mot de liaison vous guident.')
 + boite(12, 62, 186, 122, '<h2><span class="cr">✎</span> Reliez les deux moitiés</h2><div class="moit"><div>' + ''.join(f'<p><b class="nn">{i}</b>{KR(a)}<u></u></p>' for i, (a, _, _) in enumerate(REL, 1)) + '</div><div>' + ''.join(f'<p><u></u>{KR(REL[k][1])}<b class="nn">{"ABCDEF"[i]}</b></p>' for i, k in enumerate(OD)) + '</div></div>', 'exo')
 + boite(12, 194, 122, 87, '<h2><span class="cr">✎</span> Continuez librement</h2>' + ''.join(f'<p style="margin:0;line-height:1.2">{KR(a)}, {KR(w)}…<br><small>{f}</small></p><p class="lig"><i></i></p>' for a, w, f in SUI), 'exo')
 + boite(140, 194, 58, 87, '<h2>Les six liens</h2><table class="voc">' + ''.join(f'<tr><td>{kr("menm si" if b.startswith("menm") else b.split()[0])}</td><td>{f}</td></tr>' for _, b, f in REL) + '</table>', 'jaune'))

# 8 dire poliment
VBS = [('vlé', 'vouloir'), ('pé', 'pouvoir'), ('ni', 'avoir'), ('fè', 'faire')]
PR = [('an', 'je'), ('ou', 'tu, vous'), ('i', 'il, elle'), ('nou', 'nous'), ('zòt', 'vous, à plusieurs'), ('yo', 'ils, elles')]
POLI = [('An té ké vlé on kafé.', 'té ké vlé', 'An vlé on kafé.', 'Je voudrais un café.'), ('Ès ou té ké pé vini dèmen ?', 'té ké pé', 'Vini dèmen !', 'Pourrais-tu venir demain ?'), ('Nou té ké pé travay ansanm.', 'té ké pé', 'Annou travay ansanm !', 'On pourrait travailler ensemble.'), ('Sa té ké bon.', 'té ké', 'Sa bon.', 'Ce serait bien.')]
for *_, c, _ in POLI: kr(c)
pages.append(rub('Dire poliment', 'Je voudrais, on pourrait', f'{KR("Té ké")} adoucit tout. Il sert à demander, à proposer et à rêver.')
 + boite(12, 62, 186, 74, ''.join(f'<div><p class="kr">{kr(p).replace(g, f"""<span class="vb">{g}</span>""", 1)}</p><small>{f}</small><small class="sig">Plus direct : {c}</small></div>' for p, g, c, f in POLI), 'quatre petit')
 + boite(12, 146, 186, 84, '<table class="conj b1"><tr><th></th>' + ''.join(f'<th>{kr(k)}<span>{f}</span></th>' for k, f in VBS) + '</tr>' + ''.join(f'<tr><td>{g}</td>' + ''.join(f'<td>{kr(f"{x} té ké {k}")}</td>' for k, _ in VBS) + '</tr>' for x, g in PR) + '</table>')
 + boite(12, 242, 90, 39, f"<h2>Une seule forme</h2><p style='margin:0'>Tout le tableau tient en deux mots. Au négatif : {KR('an pa té ké vlé')}, je ne voudrais pas.</p>", 'jaune')
 + boite(108, 242, 90, 39, f"<h2>Pour poser la question</h2><p style='margin:0'>Mettez {KR('Ès')} devant, et rien d'autre ne bouge. C'est notre « est-ce que ».</p>", 'clair'))

# 9 le bon ton
TON = [('An', 'té ké vlé', 'dé bokit, souplé.', "Je voudrais deux bokits, s'il vous plaît."), ('Ès ou', 'té ké pé', 'èspliké-mwen chimen-la ?', "Pourriez-vous m'expliquer le chemin ?"), ('Nou', 'té ké ni', 'plis tan.', 'Nous aurions plus de temps.'), ('Ès zòt', 'té ké pé', 'palé pli dousman ?', 'Pourriez-vous parler plus doucement ?'), ('Ka ou', 'té ké fè', 'an plas an mwen ?', 'Que ferais-tu à ma place ?')]
for a, v, b, _ in TON: kr(f'{a} {v} {b}')
SIT = [("Vous dérangez quelqu'un.", 'Èskizé-mwen, an ni on kèsyon.'), ('Vous proposez une sortie.', 'Nou té ké pé ay bengné.'), ('Vous commandez au café.', 'An té ké vlé dé kafé, souplé.'), ('On vous parle mal.', 'Pa palé ban-mwen konsa, souplé.'), ("Vous demandez d'être à l'heure.", 'Ès zòt té ké pé vini a uitè ?')]
OS = [2, 4, 0, 3, 1]; CS = {k: 'abcde'[i] for i, k in enumerate(OS)}
pages.append(rub('Le bon ton', 'Demander sans brusquer', 'Le bon mot au bon moment. Les formes sont dans le tableau de la page 8.')
 + boite(12, 62, 186, 106, '<h2><span class="cr">✎</span> Complétez</h2>' + ''.join(f'<p class="lig tr" style="margin:0"><b>{i}</b> {KR(a)} <i></i> {KR(b)}</p><p style="margin:0 0 2.6mm 7mm"><small>{f}</small></p>' for i, (a, _, b, f) in enumerate(TON, 1)), 'exo tonex')
 + boite(12, 178, 186, 103, '<h2><span class="cr">✎</span> Que dites-vous ?</h2><div class="situ"><div>' + ''.join(f'<p><b class="nn">{i}</b>{a}<i></i></p>' for i, (a, _) in enumerate(SIT, 1)) + '</div><div>' + ''.join(f'<p><b class="nn">{"abcde"[i]}</b>{KR(SIT[k][1])}</p>' for i, k in enumerate(OS)) + '</div></div>', 'exo'))

# 10-11 lecture : le récit est en français, chaque phrase en rouge est de Marga Anzala
Q = lambda p: f'<b class="kr">{cite(p)}</b>'
RECIT = [('Une question pour commencer', 'La voix de la mangrove nous interpelle : ' + Q('Ès zòt sav ni plizyè sòt palétivyé ?') + ' Il y en a quatre en Guadeloupe. Suivons-la.'),
         ('Le blanc', 'Ses feuilles rejettent le sel de la mer. ' + Q("Si ou byen gadé ou pé touvé ti grenn sèl anlè fèy a'y.")),
         ('Le gris', "Celui-là aime le sable. " + Q("Ou ka vwè'y ni sab adan Gran Kilsak maren la.") + ' Et sa fleur rappelle un arbre que vous connaissez : ' + Q("Flè a'y ka sanm kòn a pyébwa-pen.")),
         ('Le noir', 'Il respire par des racines qui sortent de terre. ' + Q('Alantou pyébwa la ou ka vwè tout sé ti rasin la doubout kon pikét !')),
         ('Le rouge', "Il a les pieds dans l'eau, et de longues racines en arche. " + Q("Rasin a'y ka sanm mokozonbi") + ", ces danseurs de carnaval montés sur des échasses. Regardez-les de près : " + Q('anlè yo tout ou pé touvé zuit') + '.')]
GLO = [('plizyè sòt', 'plusieurs sortes'), ('ti grenn sèl', 'des petits grains de sel'), ('anlè fèy', 'sur la feuille'), ('ka sanm', 'ressemble à'), ('kòn', 'la corne'), ('pyébwa-pen', "l'arbre à pain"), ('alantou', 'autour de'), ('rasin', 'la racine'), ('doubout', 'debout'), ('kon pikét', 'comme des piquets'), ('zuit', "l'huître")]
for a, _ in GLO: assert nfc(a) in ' '.join(nu(b) for _, b in RECIT).lower() or a == 'alantou', a; kr(a)
QL = [('Que voit-on sur les feuilles du palétuvier blanc ?', 'ti grenn sèl'), ('À quel arbre la fleur du gris fait-elle penser ?', 'pyébwa-pen'), ('Comment sont les racines autour du noir ?', 'doubout kon pikét'), ('À quoi ressemblent les racines du rouge ?', 'mokozonbi'), ('Que peut-on trouver sur elles ?', 'zuit')]
for _, b in QL: assert b in ' '.join(b2 for _, b2 in RECIT); kr(b)
pages.append(rub('Lecture', 'Les quatre palétuviers', h=109, corps=pp(ALBE, 92, 104, 1, geste='montrer') + pp(NINA, 142, 104, 1, inv=True), pos='100% 100%')
 + boite(12, 118, 122, 164, ''.join(f'<h3>{a}</h3><p>{b}</p>' for a, b in RECIT) + f'<p class="src">En rouge : Marga Anzala, « Zyé a Mangrov\'la ».</p>', 'recit')
 + boite(140, 122, 58, 150, '<h2>Les mots nouveaux</h2><table class="voc un">' + ''.join(f'<tr><td><b class="kr">{a}</b><small>{b}</small></td></tr>' for a, b in GLO) + '</table>', 'clair glo'))
pages.append(bandeau_titre('La lecture, la suite', 'Les quatre palétuviers', 92, corps=pp(LUDO, 78, 86, .95) + pp(TITIN, 150, 86, .95, inv=True, geste='parler'), pos='0% 100%')
 + boite(12, 100, 186, 84, '<h2><span class="cr">✎</span> Répondez avec les mots du texte</h2>' + ''.join(f'<p class="lig">{i}. {q} <i></i></p>' for i, (q, _) in enumerate(QL, 1)), 'exo')
 + boite(12, 194, 122, 87, '<h2><span class="cr">✎</span> Et votre coin de nature ?</h2><p>Une plage, une rivière, un jardin : décrivez-le.</p>' + ''.join(f'<p class="lig">{KR(a)} <i></i></p>' for a in ['Bò kaz an mwen, ni', 'Ou pé vwè', 'I bèl davwa', 'Fò nou']), 'exo')
 + boite(140, 194, 58, 87, "<h2>Lire sans traduire</h2><p>Le français raconte, le kréyòl montre. Relisez en ne gardant que les phrases en rouge.</p><p style='margin:0'>Un mot vous bloque ? Finissez la phrase d'abord.</p>", 'jaune'))

# 12 l'orthographe : deux usages, sans dire lequel est le bon
DEUX = [('mangwòv la', 'mangwòv-la', 'la mangrove'), ("an tè a'w", 'an tè a-w', 'dans ta terre'), ("Rasin a'y", 'Rasin a-y', 'ses racines')]
REC = [("akaz a'w", 'akaz a-w', 'chez toi'), ("anlè fèy a'y", 'anlè fèy a-y', 'sur sa feuille'), ('pyébwa la', 'pyébwa-la', "l'arbre"), ('sé ti krab la', 'sé ti krab-la', 'les petits crabes'), ("respèkté'w", 'respèkté-w', 'te respecter'), ('fwi an mwen', 'fwi an mwen', 'mes fruits')]
for a, b, _ in DEUX + REC: cite(a); kr(b)
OISEAUX = [('zégrèt blan', "l'aigrette blanche"), ('pouldo', "la poule d'eau"), ('pelikan', 'le pélican'), ('frégat', 'la frégate')]
for a, _ in OISEAUX: cite(a)
OO = [2, 0, 3, 1]
SIMU = 'https://famibelle.github.io/KreyolKeyb/simulateur.html'
pages.append(rub("L'orthographe", "Deux façons de s'écrire", "Les auteurs de ce numéro et ce magazine n'écrivent pas tout pareil. Aucune faute : deux usages, et vous lirez les deux.")
 + boite(12, 68, 116, 68, '<table class="conj b1"><tr><th>Chez les auteurs</th><th>Dans ce magazine</th><th></th></tr>' + ''.join(f'<tr><td class="kr" style="color:#A3174A">{a}</td><td>{b}</td><td style="color:#4A4234;font-weight:400;font-size:12pt">{c}</td></tr>' for a, b, c in DEUX) + '</table>')
 + boite(134, 72, 64, 58, "<h2>Ce qui change</h2><p style='margin:0'>Une espace ou une apostrophe chez les uns, un trait d'union chez les autres. À voix haute, c'est exactement la même chose.</p>", 'jaune')
 + boite(12, 144, 116, 76, '<h2><span class="cr">✎</span> Mettez les traits d\'union</h2><p style="margin:0 0 2mm">Attention, il y a un piège : une ligne ne change pas.</p>' + ''.join(f'<p class="lig" style="margin-bottom:1mm;min-height:7.6mm"><b class="kr">{a}</b> <small>{f}</small> <i></i></p>' for a, _, f in REC), 'exo')
 + boite(134, 144, 64, 76, '<h2>Entraînez-vous</h2><div class="ecou">' + qr(SIMU, 'essayer le clavier en ligne') + '</div><p class="pt">Le clavier en ligne, sans rien installer. Écrivez vos phrases, il propose les mots.</p>', 'clair')
 + boite(12, 230, 186, 51, '<h2><span class="cr">✎</span> Quatre oiseaux de la mangrove</h2><div class="moit ois"><div>' + ''.join(f'<p><b class="nn">{i}</b><b class="kr">{a}</b><u></u></p>' for i, (a, _) in enumerate(OISEAUX, 1)) + '</div><div>' + ''.join(f'<p><u></u><b style="flex:1;font-weight:400">{OISEAUX[k][1]}</b><b class="nn">{"ABCD"[i]}</b></p>' for i, k in enumerate(OO)) + '</div></div>', 'exo'))

# 13 écrire
KIT = [('Pour commencer', [('Bonjou, non an mwen sé…', "Bonjour, je m'appelle…")]), ('Le problème', [('Ni twòp plastik an mangwòv-la.', 'Il y a trop de plastique dans la mangrove.'), ('Dlo-la sal, é pwason ka mò.', "L'eau est sale, et des poissons meurent.")]),
       ('Votre idée', [('Nou té ké pé nétwayé ansanm.', 'Nous pourrions nettoyer ensemble.')]), ('Le merci', [('Mèsi onpil pou tan a-w !', 'Merci beaucoup pour votre temps !')])]
PLAN = ['Qui êtes-vous, et où habitez-vous ?', "Qu'est-ce qui ne va pas ?", 'Que proposez-vous, et pourquoi ?', 'Une question polie, puis un merci.']
pages.append(rub("À vous d'écrire", 'Un message à la mairie', "Un coin de nature mérite mieux ? Dites-le en quelques lignes, poliment.")
 + boite(12, 62, 78, 158, '<h2>Des phrases toutes prêtes</h2>' + ''.join(f'<h3>{t}</h3>' + ''.join(f'<p>{ph(a, b)}</p>' for a, b in l) for t, l in KIT), 'jaune avis kit')
 + boite(96, 62, 102, 219, '<h2><span class="cr">✎</span> Votre brouillon</h2>' + ''.join(f'<p style="margin:0"><b>{i}. {q}</b></p>' + '<p class="lig large"><i></i></p>' * n for i, (q, n) in enumerate(zip(PLAN, (3, 4, 5, 3)), 1)), 'exo')
 + boite(12, 230, 78, 51, f"<h2>N'oubliez pas</h2><p style='margin:0'>Une idée par phrase. Un {KR('té ké')} pour demander, un {KR('davwa')} pour expliquer. Puis relisez à voix haute : l'oreille corrige beaucoup.</p>", 'clair'))

# 14-15 an tan lontan (sources : magazine/LIEUX.md)
from antan import double, reponses
SANPON = [('Nou ké pwan bato.', 'Nous prendrons le bateau.', 'nou té ké pwan bato'), ('An ké rété akaz.', 'Je resterai à la maison.', 'an té ké rété akaz'), ('Yo ké pati bonnè.', 'Ils partiront tôt.', 'yo té ké pati bonnè')]
for *_, r in SANPON: kr(r)
pages += double('Traverser la Rivière Salée', "Entre Basse-Terre et Grande-Terre passe un bras de mer bordé de mangrove. Comment aller de l'autre côté ?",
    [('pont-riviere-salee', 98.3, 'Pointe-à-Pitre, le pont de la Rivière Salée.')],
    f"<p>Regardez sous le tablier : de gros cylindres posés sur l'eau. Ce sont des flotteurs. {KR('Pon-la')} ne touche pas le fond.</p><p>Comptez les promeneurs. Pourquoi s'arrêtent-ils ?</p><p style='margin:0'>À l'arrière-plan, une ligne d'arbres : c'est la rive.</p>",
    ('La vie en ce temps-là', "<p>Avant le pont, on passe l'eau sur un bac, une grande barque plate. Les gens, les animaux et les marchandises montent ensemble, et tout le monde attend son tour.</p><p>Avec le pont, on traverse à pied, quand on veut : pour vendre, pour travailler, pour voir la famille de l'autre rive.</p><p style='margin:0'>Mais il faut aussi laisser passer les bateaux : la Rivière Salée est leur raccourci entre deux baies. Déjà, chacun défend son chemin. Traverser, naviguer, protéger la mangrove : la discussion n'est pas finie.</p>"),
    ('pont_riviere_salee', '', '50% 18%'),
    ('Le bac, ou la patience', "<p>Sur cette photo, des cordes guident le bac. On attend, on se serre, on se parle.</p><p>Perdait-on du temps, ou en gagnait-on ? Répondez avec " + KR('dapré mwen') + ".</p><p style='margin:0'>La gabare a disparu, pas son nom : vous passez peut-être chaque jour sur le <b>pont de la Gabarre</b>.</p>"),
    ('gabare-riviere-salee', 90, 60.6, 'Pointe-à-Pitre, la gabare de la Rivière Salée.'),
    ('Si le pont n\'existait pas', '<p>' + KR('Si pa té ni pon') + '… Mettez la suite à la forme du rêve, celle de la page 6 : ' + KR('ké') + ' devient ' + KR('té ké') + '.</p>' + reponses([(a, b) for a, b, _ in SANPON]) + '<p class="lig" style="margin:0;flex-wrap:nowrap"><span style="white-space:nowrap;width:auto">4. À vous : ' + KR('Si pa té ni pon, an té ké') + '</span> <i style="flex:1 1 0;min-width:0"></i></p>'),
    'Photos : cartes postales du début du XXe siècle (la première est un détail).', KR('Si pa té ni pon') + ' ' + ' '.join(f'{i}. {kr(r)}.' for i, (*_, r) in enumerate(SANPON, 1)))

# 16 quatre lieux, 17 le palétuvier rouge (ajoutés le 29 décembre 2026, à la demande de Medhi ; sources : magazine/LIEUX.md)
import memoire; memoire.brancher()
LIEUX4 = [(memoire.prison_figuier(), '', 'La prison', 'Petit-Canal', 'Rasin-la kenbé wòch-la.', 'La racine tient la pierre.', "Une prison du XIXe siècle, en ruine. Un figuier maudit a poussé sur ses murs, et ses racines les serrent. L'arbre a pris la place des gardiens."),
    ('grand_cul_de_sac_net', '50% 45%', 'La grande baie', 'Grand Cul-de-Sac Marin', 'Kouté sé zwazo-la.', 'Écoutez les oiseaux.', "Coupez le moteur, et attendez. L'eau bouge à peine entre les racines. Aucune chapelle ici : c'est le silence qui fait le lieu."),
    (memoire.grandes_marches(), '', 'Les marches', 'Petit-Canal', 'Difé-la pa ka mò.', 'Le feu ne meurt pas.', "On les appelle « les marches des esclaves ». Au pied de ce grand escalier de pierre, près du port, une flamme brûle pour l'esclave inconnu."),
    ('morne_a_l_eau', '60% 55%', 'Le cimetière', "Morne-à-l'Eau", 'Nou pa ka obliyé zòt.', 'Nous ne vous oublions pas.', "Une colline de tombes à carreaux noirs et blancs, comme un damier. À la Toussaint, les familles viennent, et les bougies l'éclairent.")]
pages.append(memoire.lieux('Lieux spirituels', "Là où murmurent nos ancêtres", "La mangrove n'est pas qu'une forêt. Autour de la baie, quatre lieux où l'on se souvient.", LIEUX4,
    boite(12, 247, 186, 31, f"<h2>Et vous, où iriez-vous ?</h2><p style='margin:0 0 1mm'>Une église, un temple, une tombe de famille, un coin de rivière : chacun a le sien. Dites-le à la forme du rêve, celle de la page 6.</p><p class='lig' style='margin:0'>{KR('Si an té ni tan, an té ké ay')} <i></i></p>", 'jaune', 'font-size:12pt;line-height:1.25'), pos='50% 60%'))
REVE = [('Si nou {} koupé bwa-la, krab-la {} pati.', 'Si nous coupions le bois, le crabe partirait.'), ('Si pa {} ni rasin, tè-la {} pati.', "S'il n'y avait pas de racines, la terre s'en irait."), ('Si ou {} vini, an {} kontan.', 'Si tu venais, je serais content.')]
for a, _ in REVE: kr(a.format('té', 'té ké'))
trou = lambda l: f'<span style="display:inline-block;width:{l}mm;border-bottom:.35mm solid #1A1A1A"></span>'
pages.append(memoire.page('Le palétuvier rouge', "On l'appelle aussi le mangle rouge. Avant qu'on pense à le protéger, il a beaucoup servi. Que lui devons-nous ?",
    ('grand_cul_de_sac_net', '<path d="M-2 56Q46 52 93 55T188 53V80H-2Z" fill="#3D93A8"/><path d="M-2 66Q30 60 62 66Q70 72 66 80H-2Z" fill="#B99A72"/><path d="M130 80Q132 67 150 65T188 64V80Z" fill="#B99A72"/>' + memoire.mang_wouj(97, 71, .92) + memoire.filet_teint(138, 73, 40, 25) + pp(TITIN, 32, 75, .86, geste='parler')),
    [('rasin', 'la racine', 63, 122, 26)],
    ('Le bois, l\'écorce, les filets', f"<p>Son écorce est pleine de <b>tanin</b>, une matière brun-rouge. Aux Antilles, elle servait autrefois à tanner les peaux et à teindre les filets de pêche. Son bois finissait dans le feu.</p><p>André Alidor le rappelle à la mangrove : {Q("Moun té ka pran bwa a'w pou yo té fè zafè a yo")}. Les gens prenaient ton bois pour leurs affaires.</p><p style='margin:0'>On raconte aussi que des marrons, ces esclaves en fuite, s'y sont cachés.</p>"),
    [('palétivyé', 'le palétuvier'), ('rasin', 'la racine'), ('bwa', 'le bois'), ('chabòn', 'le charbon'), ('difé', 'le feu'), ('wouj', 'rouge'), ('koupé', 'couper')],
    ('Et aujourd\'hui ?', f"<p style='margin:0 0 1mm'>{Q('Ni moun ka koupé enpè branch a palétivyé gri pou mofwazé yo an chabòn.')} Des gens coupent des branches de palétuvier gris pour en faire du charbon, dit Marga Anzala.</p><p style='margin:0'>Comment leur dire d'arrêter, sans les fâcher ? Essayez, avec {KR('Ou té ké pé…')}</p>"),
    ('Du projet au rêve', '<p style="margin:0 0 1.4mm">Ajoutez ' + KR('té') + ', puis ' + KR('té ké') + ' (page 6).</p>' + ''.join(f'<p style="margin:0 0 1.3mm;line-height:1.16"><span class="kr">{i}. {a.format(trou(8), trou(13))}</span><small style="display:block;font-size:10.4pt">{f}</small></p>' for i, (a, f) in enumerate(REVE, 1))),
    ' '.join(f'{i}. {a.format("té", "té ké")}' for i, (a, _) in enumerate(REVE, 1)), cadrage='50% 45%'))

# 18 l'animal du mois. Pas d'yeux sur l'animal (règle du propriétaire). Sources dans LIEUX.md.
BAB_MOTS = [('krab', 'le crabe'), ('bab', 'la barbe'), ('mal', 'le mâle'), ('fimèl', 'la femelle'), ('labou', 'la boue'), ('fèy', 'la feuille'), ('rasin', 'la racine')]
BAB_VF = [('Sa barbe pousse sur ses pattes.', True), ('Il vit sur le sable des plages.', False), ('Il mange surtout des feuilles.', True), ('« Mantou » est son nom en Guadeloupe.', False)]
pages.append(rub("L'animal du mois", 'Krab a bab, le crabe à barbe', "Du poil aux pattes et les pieds dans la boue : voici un vrai habitant de la mangrove.", h=44, pos='50% 45%')
 + fenetre(12, 66, 186, 66, 'grand_cul_de_sac_net', '<path d="M-2 45Q40 38 92 42T188 40V68H-2Z" fill="#7A5A3E"/><path d="M-2 53Q50 46 110 51T188 49V68H-2Z" fill="#654930" opacity=".7"/><path d="M130 52Q130 46 140 46T150 52Q150 56 140 56T130 52Z" fill="#3A2718"/>' + memoire.krab_a_bab(82, 58, 1.18), '50% 60%')
 + f'<div class="nappe" style="left:20mm;top:124mm;width:42mm">{KR(cite("krab a bab"))}le crabe à barbe</div><div class="nappe" style="left:140mm;top:124mm;width:46mm">{KR("kaz a krab-la")}la maison du crabe</div>'
 + boite(12, 142, 108, 62, """<h2>Un barbu dans la vase</h2><p>Le mâle porte de longs poils sur les pattes. Ceux de la femelle sont courts. Voilà pour la barbe ! À la Martinique, le même crabe s'appelle <b>mantou</b>.</p><p>Il vit là où le sol est gorgé d'eau, et creuse son terrier au pied des palétuviers.</p><p style="margin:0">Il mange surtout des feuilles tombées. Dans une mangrove du nord du Brésil, des chercheurs ont calculé que ces crabes en consomment environ huit sur dix.</p>""", 'clair', 'font-size:12.4pt;line-height:1.24')
 + boite(126, 142, 72, 62, '<h2>Les mots du crabe</h2><table class="voc">' + ''.join(f'<tr><td>{kr(a)}</td><td>{b}</td></tr>' for a, b in BAB_MOTS) + '</table>', 'jaune vserre', 'font-size:11.6pt')
 + boite(12, 208, 90, 32, """<h2>Trop chassé</h2><p style="margin:0">Le Parc national de la Guadeloupe le dit : on en capture trop, et il y en a de moins en moins. Le protéger, c'est aussi protéger sa forêt.</p>""", 'jaune', 'font-size:11.8pt;line-height:1.24')
 + boite(108, 208, 90, 32, f"""<h2>Ce que dit le corpus</h2><p style="margin:0">{KR(cite('Té ni krab a bab, krab blan, krab blé, krab tout koulè !'))}<br>« Il y avait des crabes à barbe, des blancs, des bleus, de toutes les couleurs ! »</p>""", 'clair', 'font-size:11.6pt;line-height:1.22')
 + boite(12, 244, 186, 37, '<h2><span class="cr">✎</span> Vrai ou faux ?</h2><table class="vf" style="font-size:11.6pt"><tr><th></th><th>vrai</th><th>faux</th></tr>' + ''.join(f'<tr><td>{i}. {q}</td><td><i></i></td><td><i></i></td></tr>' for i, (q, _) in enumerate(BAB_VF, 1)) + '</table>', 'exo vserre'))

# 19 qui vit ici ? La mangrove en coupe
HAB = [(4, 'Zégrèt blan', "l'aigrette blanche", 'I ka dòmi adan pyébwa-la.', "Elle dort dans l'arbre.", "Le soir, les aigrettes se regroupent dans la mangrove pour passer la nuit."),
       (2, 'Zuit', "l'huître", 'I ka viv anlè rasin-la.', 'Elle vit sur la racine.', "Elle se colle aux racines du palétuvier rouge. À marée basse, on la voit hors de l'eau."),
       (1, 'Krab a bab', 'le crabe à barbe', 'I ka viv adan labou-la.', 'Il vit dans la boue.', 'Vous le connaissez depuis la page 18. Son terrier est au pied des arbres.'),
       (3, 'Ti pwason', 'le petit poisson', 'I ka grandi adan rasin-la.', 'Il grandit dans les racines.', "Les racines l'abritent. Plus grand, il rejoindra le lagon et le large.")]
pages.append(rub('Vivre ensemble', 'Qui vit dans la mangrove ?', "Sur la berge, dans la boue, sous l'eau : une seule forêt, et de la place pour chacun.", h=44, pos='50% 45%')
 + f'<div class="b fen" style="left:12mm;top:66mm;width:186mm;height:93mm">{svg("0 4 186 93", memoire.vie_mangrove([(1, 23, 36), (2, 75, 60), (3, 121, 64), (4, 152, 40)]), "position:absolute;inset:0;width:100%;height:100%")}</div>'
 + ''.join(f'<div class="b hab" style="left:{12+95*(i%2)}mm;top:{163.5+41*(i//2)}mm;width:91mm;height:38mm"><i></i><div><b class="kr">{kr(a)}</b> <small>{b}</small><p>{KR(c)} <small>{d}</small></p><p>{t}</p></div></div>' for i, (_, a, b, c, d, t) in enumerate(HAB))
 + boite(12, 246, 186, 31, f'<h2><span class="cr">✎</span> Qui est qui ? Et sans la mangrove ?</h2><p style="margin:0 0 1mm">Notez dans chaque case le numéro du dessin. Puis choisissez un habitant, et rêvez à l\'envers, comme page 6 : {KR("Si pa té ni mangwòv, zégrèt blan-la pa té ké ni pyébwa pou dòmi.")}</p><p class="lig" style="margin:0">{KR("Si pa té ni mangwòv,")} <i></i></p>', 'exo', 'font-size:12pt;line-height:1.22')
 + '<div class="b" style="left:12mm;top:278.6mm;width:186mm;font-size:9.6pt;line-height:1.2;color:#4A4234"><b>Solutions :</b> ' + ', '.join(f'{kr(a.lower())} {n}' for n, a, *_ in sorted(HAB)) + '.</div>')

# 20 mots croisés et solutions
DEF = dict(MANGWÒV='La forêt de ce numéro', PALÉTIVYÉ='Il y en a quatre sortes', KRAB='Il est en couverture', RASIN="Elle tient l'arbre debout", SIKLON='Son vent fait peur', PWASON="Il grandit entre les racines", ZUIT='On la trouve sur les racines', LANMÈ='Son eau est salée', FÈY='Elle porte des grains de sel', TRAVAY='« Fò nou… ! »', LABOU='Le crabe à barbe y vit')
for w in DEF: kr(w.lower())
GX, PX_, LX, HX = croise(DEF); num = numeros(PX_); assert len(PX_) == len(DEF) == 11
sol_ = S('Page 3', num_l(b for _, b in PART)) + S('Page 7', ' · '.join(f'<b>{i}</b> {CLE[i-1]}' for i in range(1, 7))) + S('Page 9', num_l(v for _, v, _, _ in TON) + '<br>' + ' · '.join(f'<b>{i}</b> {CS[i-1]}' for i in range(1, 6))) + S('Page 11', num_l(b for _, b in QL)) + S('Page 12', ' · '.join(b for _, b, _ in REC) + ' (le piège)<br>' + ' · '.join(f'<b>{i}</b> {"ABCD"[OO.index(i-1)]}' for i in range(1, 5))) + S('Page 18', ' · '.join(f'<b>{i}</b> {"vrai" if v else "faux"}' for i, (_, v) in enumerate(BAB_VF, 1)))
EC = min(9.6, 94 / LX, 92 / HX)
pages.append(rub('Mots croisés', 'Onze mots du numéro', 'Avec les accents. Tous ces mots sont dans les pages précédentes, ou presque.')
 + boite(12, 62, 100, 106, svg(f'-.5 -.5 {LX*10+1} {HX*10+1}', grille_croisee(GX, num), f'width:{LX*EC:.1f}mm;height:{HX*EC:.1f}mm;margin:0 auto'), 'cx')
 + boite(118, 64, 80, 104, '<h3>Horizontalement</h3>' + definitions(DEF, PX_, num, 'h') + '<h3 style="margin-top:3mm">Verticalement</h3>' + definitions(DEF, PX_, num, 'v'), 'clair df dfp', 'font-size:12.4pt')
 + boite(12, 180, 186, 101, '<h2>Les solutions</h2><div class="solp"><div>' + sol_ + '</div><div><h3>Page 20, à l\'envers</h3>' + svg(f'-.5 -.5 {LX*10+1} {HX*10+1}', grille_croisee(GX, num, True), f'width:{min(56, 66*LX/HX):.1f}mm;height:{min(56, 66*LX/HX)*HX/LX:.1f}mm;transform:rotate(180deg)') + '</div></div>', 'jaune'))

# 21 la carte
carte_du_numero('krab', 'chassecroise', 1, commune=True)      # la scène du numéro ; paysage de l'application depuis la 27.39.0
pages.append(rub('La carte du numéro', 'Krab, le crabe', h=106, pos='0% 100%')
 + carte_lue('krab', 136, 42, 50, ('force', 'scene', 'nom', 'jeu', 'etoiles'))
 + legende(120, [('Le nombre : 4', 'Ses quatre lettres.'), ('La scène', 'La mangrove, le jour.'), ('Le mot', KR('krab')), ('Le jeu', 'Mo an plas.'), ('Une étoile', 'Commune.')], '10.6pt')
 + boite(12, 141, 122, 68, """<h2>Derrière la carte, un vrai lieu</h2><p>Le <b>Grand Cul-de-Sac Marin</b>, c'est une vaste baie entre Basse-Terre et Grande-Terre, fermée au large par une longue barrière de corail.</p><p>Sur ses bords, la mangrove. Les jeunes poissons grandissent à l'abri entre les racines des palétuviers, qui retiennent aussi le sol.</p><p style="margin:0"><b>À voir sur place :</b> les oiseaux, au coucher du soleil.</p>""", 'clair', 'font-size:12.4pt')
 + boite(140, 141, 58, 68, '<h2>Trois repères</h2>' + reperes_lieu([('1987', 'La baie devient réserve naturelle.'), ('1993', "Elle est reconnue par l'UNESCO et par Ramsar."), ('30 km', 'La longueur de sa barrière de corail.')], 'var(--acc)'), 'jaune')
 + boite(12, 217, 90, 40, f"<h2>À retenir</h2><p style='margin:0'><b class='kr'>{cite('Mèsi pou sa ou ka fè pou krab !')}</b><br>Merci pour ce que tu fais pour le crabe !</p><p class='src' style='margin-top:1mm'>André Alidor à la mangrove, cité sur la carte.</p>", 'jaune', 'font-size:11.8pt;line-height:1.25')
 + boite(108, 217, 90, 40, "<h2>Où la gagner</h2><p style='margin:0'>Dans l'application, ouvrez l'onglet <b>Jé</b>, puis <b>Mo an plas</b>, niveau Facile. Cette carte est facile à gagner. Mettez l'application à jour : une carte gagnée avant garde son ancien paysage.</p>", 'clair', 'font-size:11.8pt;line-height:1.24')
 + boite(12, 265, 186, 16, f"<h2>Une pause jeu, à deux</h2><p style='margin:0;font-size:11.8pt;line-height:1.2'>L'un commence : {KR('Si an té on zwazo…')} L'autre finit la phrase avec {KR('an té ké…')}, puis on échange.</p>", 'jaune'))

# 22 l'application : touches comptées par clavier.js
PHRASE = 'Ou ni rézon, mé fò nou pwotéjé mangwòv-la'
pages.append(promo('b1-n01', 'grand_cul_de_sac_net_haut', 'Vous avez un avis ?<br>Écrivez-le.', 'Un clavier qui connaît les mots du kréyòl, et qui vous souffle la suite.',
    'Ludo', svg('-16.5 -60 34 34', pp(LUDO, 0, 0, 1)), f'<p class="kr">{kr("An vlé vwè mangwòv-la !")}</p>', kr('Ou ni rézon, mé fò nou') + ' <u>pwot</u>',
    f'<p>Ludo veut y aller tout de suite. Répondez-lui :</p><p>{KR(PHRASE + ".")}</p><ol><li>Tapez les premières lettres.</li><li>Touchez le mot dès qu\'il apparaît.</li><li>Ajoutez votre argument.</li></ol>', 22, PHRASE,
    '<p><b>Le mois prochain :</b> le travail</p><p>famibelle.github.io/KreyolKeyb</p>', pos='0% 100%'))

CSS_B1 = '''.treize .som{padding:.55mm 0 .7mm}.treize .som>div{line-height:1.12}.treize .som strong{font-size:12.4pt;line-height:1.1}.treize .som div span{font-size:11pt;line-height:1.1;display:block}.treize .som>b{font-size:15.6pt;line-height:1.1;height:9mm}.ep{display:flex;gap:5mm;margin-bottom:4.6mm}.ep>b{font-family:Lora;font-size:30pt;line-height:.9;color:var(--acc);width:9mm;flex:none}.ep .kr{font-size:15.4pt;line-height:1.22;display:block}.ep small{display:block;font-size:12pt;line-height:1.2;color:#4A4234;margin-top:.8mm}.voc.un td{padding:.9mm 0}.voc.un b{display:block;line-height:1.15}.voc.un small{font-size:11pt;color:#4A4234;font-weight:400;display:block;line-height:1.15}.reg3{display:grid;grid-template-columns:repeat(3,1fr);gap:6mm}
.tri{display:grid;grid-template-columns:repeat(3,1fr);gap:6mm}.tri p{margin:0!important}.mais{padding:7mm 5mm 3mm;background:var(--or)}.mais>h2:first-child{background:#8A5A00!important}
.nn{display:inline-block;flex:none;width:6.4mm;height:6.4mm;line-height:6.2mm;text-align:center;background:var(--acc);color:#fff;font-size:11.4pt;font-weight:700}.moit{display:grid;grid-template-columns:1fr 1fr;gap:14mm}.moit p{display:flex;align-items:center;gap:3mm;min-height:14.4mm;margin:0 0 2.4mm;line-height:1.2;font-size:13.4pt}.moit .kr{flex:1}.moit u{flex:none;width:3mm;height:3mm;border-radius:50%;background:#1A1A1A;order:9}.moit div+div u{order:0}.moit div+div .nn{order:9}
.quatre.petit{gap:4mm 5mm}.quatre.petit>div{padding:3mm 5mm}.quatre.petit p{margin:0 0 1mm;font-size:14.4pt}.conj.b1{font-size:14pt}.conj.b1 th{font-size:15pt;padding:1.6mm 3mm;background:var(--acc)!important;color:#FFF8E6!important}.conj.b1 td{padding:1.7mm 3mm;color:#A3174A}.conj.b1 td:first-child{color:#4A4234}
.situ{display:grid;grid-template-columns:70mm 1fr;gap:8mm}.situ p{display:flex;gap:3mm;align-items:center;min-height:13.6mm;margin:0 0 2mm;line-height:1.2}.situ i{width:8mm;height:8mm;border:.4mm solid #4A4234;margin-left:auto;flex:none;background:#fff}
.duoav{display:grid;grid-template-columns:1fr 1fr;gap:8mm}.duoav p{margin:0!important}.recit h3{color:var(--acc);font-size:14pt;margin:0 0 .6mm}.recit p{font-size:13.6pt;line-height:1.33;margin-bottom:2.6mm}.glo .voc.un td{padding:.75mm 0}.kit h3{margin:1.6mm 0 1mm;font-size:13.4pt}.large{min-height:9.6mm!important;margin-bottom:1.6mm!important}.solp h3{color:var(--ptx2,#3A1A34)}.df .kr{color:#1A1A1A;font-weight:400}
.bul small,.avis small{display:block;font-weight:400;font-size:11pt;line-height:1.2;color:#4A4234;margin-top:.6mm}.kr{color:#A3174A}.avis p{margin-bottom:2.6mm;line-height:1.2}.avis .kr{font-size:13pt}.jaune.avis p{margin-bottom:1.6mm}.pour,.contre{padding:7mm 5mm 3mm}.pour{background:#E3F1EA}.contre{background:#FBE6E1}.b.pour>h2:first-child{background:#1F6B5A!important}.b.contre>h2:first-child{background:#A32A1C!important}.b.pour>h2:first-child,.b.contre>h2:first-child{all:unset;position:absolute;left:5mm;top:-4mm;font-weight:700;font-size:15pt;color:#FFF8E6;padding:1mm 5mm 1.2mm}
.src{font-size:10pt;color:#5A4B33;margin:0}.vb{background:#FFD96B;border-radius:0;color:#5A1030;padding:0 .7mm}.quatre{display:grid;grid-template-columns:1fr 1fr;gap:5mm}.quatre>div{background:var(--ton);padding:4mm 5mm}.quatre>div>b.kr{font-family:Lora;font-size:25pt;line-height:1;color:var(--acc)}.quatre>div>span{font-size:13pt;margin-left:3mm;color:#4A4234}.quatre p{font-size:15pt;line-height:1.3;margin:2.4mm 0 1.4mm}.quatre small{font-size:11.6pt;display:block;line-height:1.2;color:#4A4234}
.rem .q1{margin:0;line-height:1.2;font-size:12.6pt}.rem .lig{margin:0 0 1.6mm;min-height:7mm}.mel{color:#1A1A1A;white-space:nowrap}.inv{font-size:10.6pt;line-height:1.25;color:#4A4234;display:flex;align-items:center}.inv>div{transform:rotate(180deg)}
.ecou{display:flex;justify-content:center}.ecou svg{width:39mm;height:39mm}.ecou+.pt{font-size:11.4pt;line-height:1.2;margin:1.6mm 0 0}.num p{display:flex;align-items:center;gap:3mm;margin:0 0 1.5mm;font-size:13.4pt}.num i{width:7mm;height:7mm;border:.4mm solid #4A4234;flex:none;background:#fff}.tr{flex-wrap:wrap;margin-bottom:2.2mm;gap:1.4mm}.tr i{flex:0 0 32mm!important}.tr>b:first-child{color:var(--acc);font-family:Lora;font-size:15pt;margin-right:1mm}.sig{font-style:italic;font-size:10.4pt!important}.quatre.petit p{font-size:16pt!important}.quatre.petit small{font-size:12.4pt}.tri .kr{font-size:14.6pt!important}.tri small{font-size:12pt!important}.pour>p .kr,.contre>p .kr{font-size:14.6pt}.pour>p,.contre>p{margin-bottom:4.4mm}.moit.ois p{min-height:8mm;margin:0 0 .8mm}.moit.ois{gap:14mm}'''
CSS_B1 += '.nappe{position:absolute;text-align:center;white-space:nowrap;font-size:9.6pt;line-height:1.2;background:#FFFDF5;padding:1.3mm 0 1.6mm;box-shadow:.4mm .7mm 0 rgba(16,32,42,.3)}.nappe b{display:block;font-size:12.8pt}.vserre .voc td{padding:.8mm 0}.vserre .vf td,.vserre .vf th{padding:.5mm}.hab{background:var(--ton);box-shadow:.7mm 1.1mm 0 rgba(16,32,42,.18);display:flex;gap:4mm;padding:3mm 4mm 0;box-sizing:border-box}.hab>i{flex:none;width:9mm;height:9mm;border:.4mm solid #4A4234;background:#fff}.hab div>b.kr{font:700 14.6pt/1.1 Lora}.hab p{margin:.7mm 0 0;font-size:11.6pt;line-height:1.2}.hab p b.kr{font-size:12.4pt}.hab p small{display:block}.hab small{font-size:11pt;color:#4A4234}'
SUITE = [('', ''), ('', ''), ('grand_cul_de_sac_net', 'Lire'), ('grand_cul_de_sac_net', 'Discuter'), ('morne_a_l_eau', 'Répondre'), ('petite_terre', 'Comprendre'), ('traversee', 'Relier'), ('sofaia', 'Demander'), ('datcha', 'Demander'), ('grand_cul_de_sac_net', 'Lire'), ('grand_cul_de_sac_net', 'Répondre'), ('memorial_acte', 'Écrire'), ('mamelles', 'Écrire'), ('pont_riviere_salee', 'Regarder'), ('', 'Imaginer'), ('morne_a_l_eau', 'Se recueillir'), ('grand_cul_de_sac_net', 'Transmettre'), ('grand_cul_de_sac_net', 'Observer'), ('grand_cul_de_sac_net', 'Vivre ensemble'), ('grand_etang', 'Jouer'), ('grand_cul_de_sac_net', 'Découvrir'), ('', '')]
import adultes; adultes.CSS += CSS_B1
ecrire(ICI, pages, 'Klavyé Kréyòl B1, n° 1', SUITE, 'b1', range(1, 23))
