#!/usr/bin/env python3
"""Numéro 1 du magazine pour adultes qui avancent (A2) : écrit index.html (18 pages A4).

    python3 magazine/fabriquer.py a2-n01

Tout texte en kréyòl passe par kr() ; les solutions sortent des mêmes données que les exercices.
"""
import sys
from pathlib import Path
ICI = Path(__file__).resolve().parent
sys.path.insert(0, str(ICI.parent))
from adultes import *
pages = []
import adultes as A_; A_.CSS += '.som{padding:.45mm 0}.som>b{height:9.4mm}.som>div{line-height:1.15}'      # douze articles au sommaire
import jeux; jeux.brancher()
SUJETS.update({'Ou vlé vin ?': ('telephone', '#C41627', 23), 'Demander son chemin': ('repere', '#C41627', 24), 'Trois petits mots pour le temps': ('calendrier', '#C41627', 23), 'Hier, demain, tous les jours': ('crayon', '#E8A02E', 25), 'Plus grand, moins cher': ('bokit', '#D9A45A', 29),
               'Kijan tan-la ké yé ?': ('soleil', '#F2A81D', 26), 'Onze mots du numéro': ('crayon', '#E8A02E', 25)})
def ex(p, gras, fr, cls):
    kr(p)
    for g in gras: assert g in p, (g, p); p = p.replace(g, f'<b>{g}</b>', 1)
    return f'<div class="ex {cls}"><p>{p}</p><span>{fr}</span></div>'

# 1 couverture
pages.append(couverture(('#F4E3BE', '#B31224', '#33260F'), 'Niveau A2', 'Le magazine pour avancer en kréyòl guadeloupéen', 'N° 1 · Mensuel · Gratuit', 'Cap sur Marie-Galante', ['Raconter hier, prévoir demain', 'Demander son chemin', "Un jeu de l'oie en kréyòl"], 'marie_galante_haut', 88,
    pp(NINA, 57, 298, 1.25, geste='salut') + pp(LUDO, 112, 298, 1.25, inv=True)).replace('height:297mm;object-fit:cover">', 'height:209mm;object-fit:cover;object-position:100% 100%">', 1))

# 2 édito et sommaire
SOM = [(3, 'Une invitation', 'Proposer, accepter, refuser'), (4, 'Une scène, six répliques', 'Demander son chemin'), (6, 'La règle du numéro', 'Trois petits mots pour le temps'), (7, 'À vous de raconter', "Hier, demain, tous les jours"), (8, 'Comparer', 'Plus grand, moins cher'),
       (9, "Le jeu de l'oie", 'Cap sur Marie-Galante'), (11, 'La météo', 'Soleil, pluie et vent'), (12, 'Lecture', 'Un week-end sur l\'île'), (14, 'An tan lontan', 'Quand le bateau arrivait'), (16, 'Mots croisés et solutions', 'Onze mots du numéro'), (17, 'La carte du numéro', 'Papiyon, et le moulin'), (18, 'Notre application', 'Le défi du mois')]
pages.append('<div class="colonne">' + decor('marie_galante', 'width:100%;height:100%;display:block', '100% 100%') + svg('0 0 70 297', pp(LUDO, 23, 293, 1.05, inv=True, geste='salut'), 'position:absolute;inset:0;width:70mm;height:297mm') + '</div>' + boite(76, 16, 122, 60, f'<div class="moien">{kr("Bonjou !")}</div><p class="gd">Vous savez faire le marché et dire l\'heure. Mais le lundi, on vous demande : « Et ce week-end ? » Ce numéro vous donne de quoi répondre. Nina et Ludo prennent le bateau pour Marie-Galante. Partez avec eux.</p>')
 + boite(76, 69, 122, 155, ''.join(f'<div class="som"><b><span>{p}</span></b><div><strong>{t}</strong><span>{s}</span></div></div>' for p, t, s in SOM), 'serre')
 + boite(10, 18, 52, 108, "<h2>Vous saurez</h2><ul><li>inviter quelqu'un, et répondre</li><li>demander votre chemin</li><li>raconter ce que vous avez fait</li><li>dire ce que vous ferez</li><li>comparer deux choses</li><li>parler du temps qu'il fait</li></ul>", 'clair')
 + boite(10, 132, 52, 88, '<h2>Mode d\'emploi</h2><p><b class="kc">En rouge</b>, le kréyòl. Lisez-le à voix haute.</p><p>Essayez de comprendre avant de regarder la traduction.</p><p>Le crayon <span class="cr">✎</span> signale un exercice. Solutions page 16.</p>', 'clair')
 + mentions(227, 56, SOURCES, 'Lora et Source Sans 3', 76, 122, 'oursclair'))

# 3 l'invitation
SMS = [('g', 'Bonjou Ludo ! Ou vlé vin Marigalant èvè mwen sanmdi ?', 'Bonjour Ludo ! Tu veux venir à Marie-Galante avec moi samedi ?'), ('d', 'Wi, an dakò ! Ki lè bato-la ka pati ?', "Oui, d'accord ! À quelle heure part le bateau ?"),
       ('g', 'A uitè. Nou pou kontré douvan bato-la a sètè-é-dimi.', 'À huit heures. On doit se retrouver devant le bateau à sept heures et demie.'), ('d', 'Kijan tan-la ké yé ?', 'Quel temps fera-t-il ?'),
       ('g', 'Ké fè cho !', 'Il fera chaud !'), ('d', 'An ké pwan on chapo, é onlo dlo !', "Je prendrai un chapeau, et beaucoup d'eau !")]
REPONSES = [('Wi, an dakò !', "Oui, d'accord !"), ('Sé on bon lidé !', "C'est une bonne idée !"), ('Èskizé-mwen, an pé pa.', 'Excuse-moi, je ne peux pas.'), ('An pa ni tan.', "Je n'ai pas le temps.")]
pages.append(rub('Une invitation', kr('Ou vlé vin ?'), "« Tu veux venir ? » Trois mots courts, et l'invitation est lancée.")
 + boite(12, 60, 186, 122, ''.join(f'<p class="{q}">{kr(a)}<small>{b}</small></p>' for q, a, b in SMS), 'sms')
 + boite(12, 190, 90, 90, '<h2>Accepter, refuser</h2><table class="voc">' + ''.join(f'<tr><td>{kr(a)}</td></tr><tr><td style="border:0;padding:0 0 1mm;color:#33475C;font-weight:400">{b}</td></tr>' for a, b in REPONSES) + '</table>', 'clair')
 + boite(108, 190, 90, 90, f'<h2><span class="cr">✎</span> Répondez</h2><p>{KR("Ou vlé vin bengné èvè nou dèmen ?")}</p><p>Une fois oui, une fois non :</p><p class="lig"><i></i></p><p class="lig"><i></i></p><p>Et invitez à votre tour :</p><p class="lig">{KR("Ou vlé vin")} <i></i></p>', 'exo'))

# 4-5 demander son chemin
PAN = [('g', "Èskizé-mwen, ola légliz-la yé, souplé ?", "Excusez-moi, où est l'église, s'il vous plaît ?"), ('d', 'Ay tou dwèt jis an bout a lari-la.', "Allez tout droit jusqu'au bout de la rue."),
       ('g', 'É apwé ?', 'Et ensuite ?'), ('d', 'Apwé, pwan prèmyé lari asi men gòch.', 'Ensuite, prenez la première rue à gauche.'), ('g', 'I lwen ?', "C'est loin ?"), ('d', 'Awa, i pa lwen. Ou ké vwè-y. Ovwa !', "Non, ce n'est pas loin. Vous la verrez. Au revoir !")]
case = lambda i: pan(i + 1, PAN[i][0], kr(PAN[i][1]), PAN[i][2], 'les_saintes', pp(NINA, 20, 58, .8) + pp(ALBE, 58 if i in (1, 3) else 70, 58, .8, inv=True, geste='montrer' if i in (1, 3) else 'bas'), (20, 58, .8) if PAN[i][0] == 'g' else (58 if i in (1, 3) else 70, 58, .8), '88% 100%', 30)
pages.append(rub('Une scène, six répliques', 'Demander son chemin', "À peine débarquée, Nina cherche l'église. Heureusement, il y a Albè.", h=52) + boite(12, 74, 186, 206, ''.join(case(i) for i in range(4)), 'pans'))
LIEUX = {(1, 'dwèt'): ("lapòs-la", 'boite_lettres'), (1, 'gòch'): ('légliz-la', 'eglise'), (2, 'dwèt'): ('mawché-la', 'mango'), (2, 'gòch'): ("lékòl-la", 'ecole'), (3, 'dwèt'): ('lopital-la', 'hopital'), (3, 'gòch'): ('boutik-la', 'boutique')}
for t, _ in LIEUX.values(): kr(t)
ORD = {1: 'prèmyé', 2: 'dézyèm', 3: 'twazyèm'}
ITI = [(2, 'dwèt'), (1, 'gòch'), (3, 'dwèt')]
def plan():
    o = f'<rect width="90" height="96" rx="3" fill="#6FA84A"/><path d="M45 0V96M0 76H90M0 47H90M0 18H90" stroke="{TRANCHE}" stroke-width="9"/><path d="M45 0V96M0 76H90M0 47H90M0 18H90" stroke="#F6EAD0" stroke-width="7.4"/><circle cx="45" cy="91" r="3.4" fill="{ROUGE}"/><path d="M45 86V80M42.6 82.4L45 79.6L47.4 82.4" stroke="{ROUGE}" stroke-width="1.4" fill="none"/>'
    for (n, d), (t, i) in LIEUX.items():
        x, y = (72 if d == 'dwèt' else 18), 76 - 29 * (n - 1)
        o += piece(i, x, y - 10, 11, '#E9C48A') + f'<text x="{x}" y="{y+1.4}" text-anchor="middle" font-size="4.4" font-weight="700" fill="{CORAIL}">{t}</text>'
    return svg('0 0 90 96', o, 'width:90mm;height:96mm')
iti = lambda n, d: kr(f'Ay tou dwèt. Pwan {ORD[n]} lari asi men {d}.')
pages.append('<i data-titre="Demander son chemin, suite" hidden=""></i>' + boite(12, 16, 186, 104, ''.join(case(i) for i in (4, 5)), 'pans')
 + boite(12, 126, 90, 96, plan()) + boite(108, 126, 90, 96, '<h2><span class="cr">✎</span> Où arrivez-vous ?</h2><p>Un autre bourg. Partez du point rouge.</p>' + ''.join(f'<p class="kr" style="margin-bottom:0">{i}. {iti(*x)}</p><p class="lig"><i></i></p>' for i, x in enumerate(ITI, 1)), 'exo')
 + boite(12, 230, 90, 50, '<h2>Les mots du chemin</h2><table class="voc">' + ''.join(f'<tr><td>{kr(a)}</td><td>{b}</td></tr>' for a, b in [('tou dwèt', 'tout droit'), ('asi men gòch', 'à gauche'), ('asi men dwèt', 'à droite')]) + '</table>', 'jaune')
 + boite(108, 230, 90, 50, f"<h2><span class='cr'>✎</span> Et la boutique ?</h2><p>{KR('Ola boutik-la yé ?')} Expliquez.</p><p class='lig'><i></i></p><p class='lig'><i></i></p>", 'exo'))

# 6 la règle : té, ka, ké
def ligne():
    o = '<path d="M4 34H182" stroke="#33260F" stroke-width="1.6"/><path d="M178 30L184 34L178 38" fill="none" stroke="#33260F" stroke-width="1.6"/>'
    for x, c, t, p, f in ((32, '#1F6B3A', 'hier', 'An manjé', "j'ai mangé"), (93, '#C41627', 'maintenant, souvent', 'An ka manjé', 'je mange'), (154, '#0E5C73', 'demain', 'An ké manjé', 'je mangerai')):
        kr(p); o += f'<circle cx="{x}" cy="34" r="3.6" fill="{c}" stroke="#FFFDF5" stroke-width="1.2"/><text x="{x}" y="46" text-anchor="middle" font-size="5" fill="#33260F">{t}</text><text x="{x}" y="14" text-anchor="middle" font-size="8.6" font-weight="700" fill="{c}" style="font-family:Lora">{p}</text><text x="{x}" y="22.5" text-anchor="middle" font-size="5" fill="#33260F">{f}</text>'
    return svg('0 0 186 50', o, 'width:178mm;height:47.8mm;margin:0 auto')
TK = [('An manjé', "j'ai mangé"), ('An ka manjé', 'je mange'), ('An ké manjé', 'je mangerai'), ('An té ka manjé', 'je mangeais'), ('An té ké manjé', 'je mangerais')]
NEG = [('An pa manjé', "je n'ai pas mangé"), ('An pa ka manjé', 'je ne mange pas'), ('An pé ké manjé', 'je ne mangerai pas')]
tab = lambda l: '<table class="ptc">' + ''.join(f'<tr><td class="kr" style="width:55%">{kr(a)}</td><td colspan="2">{b}</td></tr>' for a, b in l) + '</table>'
pages.append(rub('La règle du numéro', 'Trois petits mots pour le temps', "Le verbe ne change jamais. C'est un petit mot, <b>juste devant</b>, qui dit quand.")
 + boite(12, 60, 186, 58, ligne(), 'jaune')
 + boite(12, 126, 186, 68, ex('Nou rivé yè.', ['rivé'], 'Nous sommes arrivés hier.', 'oui') + ex('Solèy-la ka kouché.', ['ka'], 'Le soleil se couche.', 'non') + ex('Dèmen, nou ké pwan bato-la.', ['ké'], 'Demain, nous prendrons le bateau.', 'non') + ex('Lapli té ka tonbé.', ['té ka'], 'La pluie tombait.', 'oui'), 'exs')
 + boite(12, 202, 90, 79, '<h2>Cinq phrases, un seul verbe</h2>' + tab(TK), 'clair') + boite(108, 202, 90, 42, '<h2>Et au négatif</h2>' + tab(NEG), 'jaune')
 + boite(108, 252, 90, 29, f"<h2>Attention</h2><p style='margin:0'>{KR('Pa')} et {KR('ké')} deviennent {KR('pé ké')}. Et « c'était », c'est {KR('sé té')}.</p>", 'clair'))

# 7 exercices
TR = [('yè', 'An ka bwè on kafé.', 'Je bois un café.', 'An bwè on kafé'), ('dèmen', 'Nou ka pwan bato-la.', 'Nous prenons le bateau.', 'nou ké pwan bato-la'), ('yè', 'Ou ka manjé on bokit.', 'Tu manges un bokit.', 'ou manjé on bokit'), ('dèmen', 'I ka vin èvè nou.', 'Elle vient avec nous.', 'i ké vin èvè nou'),
      ('yè', 'Nou ka vwè moulen-la.', 'Nous voyons le moulin.', 'nou vwè moulen-la'), ('dèmen', 'An ka dòmi Marigalant.', 'Je dors à Marie-Galante.', 'an ké dòmi Marigalant'), ('yè', 'Yo ka achté pwason.', 'Ils achètent du poisson.', 'yo achté pwason'), ('dèmen', 'Zòt ka rété akaz.', 'Vous restez à la maison.', 'zòt ké rété akaz')]
TR = [(q, a, f, s[0].lower() + s[1:]) for q, a, f, s in TR]
for q, a, f, s in TR: kr(a); kr(s)
PRONS = {s.split()[0] for *_, s in TR}
pages.append(rub('À vous de raconter', 'Hier, demain, tous les jours', f'{KR("Yè")}, c\'est hier. {KR("Dèmen")}, c\'est demain. Changez le temps de chaque phrase.')
 + boite(12, 58, 186, 151, '<h2><span class="cr">✎</span> Récrivez</h2>' + ''.join(f'<p style="margin:0 0 .6mm">{i}. <b class="kc">{a}</b> <small>{f}</small></p><p class="lig" style="margin-bottom:2.8mm;min-height:7.6mm"><b class="kr">{q.capitalize()}, {s.split()[0]}</b> <i></i></p>' for i, (q, a, f, s) in enumerate(TR, 1)), 'exo')
 + boite(12, 215, 78, 66, f"<h2>Le truc</h2><p>Pour hier, enlevez {KR('ka')}, et c'est tout.</p><p style='margin:0'>Pour demain, remplacez {KR('ka')} par {KR('ké')}.</p>", 'jaune')
 + boite(96, 215, 102, 66, "<h2><span class='cr'>✎</span> Et vous ?</h2>" + ''.join(f"<p class='lig'>{KR(a)} <i></i></p>" for a in ('Yè, an', 'Touléjou, an ka', 'Dèmen, an ké', 'Dèmen, an pé ké')), 'exo'))

# 8 comparer
ADJ = [('gran', 'grand'), ('bèl', 'beau'), ('bon', 'bon'), ('cho', 'chaud'), ('chè', 'cher'), ('lwen', 'loin')]
PX = [('kafé', 2), ('bokit', 6), ('agoulou', 8)]; TP = [('Lapwent', 31), ('Bastè', 29), ('Marigalant', 30)]
CP = [('Agoulou-la', 'pli chè pasé', 'bokit-la'), ('Kafé-la', 'mwens chè ki', 'bokit-la'), ('Ka fè', 'pli cho pasé', 'Bastè'), ('Bokit-la', 'mwens chè ki', 'agoulou-la')]
for a, b, c in CP: kr(f'{a} {b} {c}')
DEB = ['Lapwent, ka fè', None]
pages.append(rub('Comparer', 'Plus grand, moins cher', f'Deux recettes : {KR("pli… pasé")}, et {KR("mwens… ki")}. L\'adjectif, lui, ne change pas.')
 + boite(12, 64, 186, 34, ex('Bokit pli bon pasé agoulou.', ['pli bon pasé'], "Le bokit est meilleur que l'agoulou.", 'oui') + ex('Agoulou mwens bon ki bokit.', ['mwens bon ki'], "L'agoulou est moins bon que le bokit.", 'non'), 'exs')
 + boite(12, 106, 186, 92, '<table class="conj"><tr><th></th><th>&nbsp;<span>de base</span></th><th>pli… pasé<span>plus… que</span></th><th>mwens… ki<span>moins… que</span></th></tr>' + ''.join(f'<tr><td>{f}</td><td>{kr(w)}</td><td>{kr(f"pli {w} pasé")}</td><td>{kr(f"mwens {w} ki")}</td></tr>' for w, f in ADJ) + '</table>', '', 'line-height:1.1')
 + boite(12, 206, 70, 75, '<h2>Sur l\'ardoise</h2><table class="voc">' + ''.join(f'<tr><td>{kr(a)}</td><td>{b} €</td></tr>' for a, b in PX) + ''.join(f'<tr><td>{kr(a)}</td><td>{b} °C</td></tr>' for a, b in TP) + '</table>', 'clair')
 + boite(88, 206, 110, 75, '<h2><span class="cr">✎</span> Complétez</h2>' + ''.join(f'<p class="lig"><b class="kr">{"Lapwent, ka fè" if a == "Ka fè" else a}</b> <i></i> <b class="kr">{c}.</b> <small>({b.split()[1]})</small></p>' for a, b, c in CP) + f'<p style="margin:0"><small>« Meilleur » se dit {KR("pli bon")}, mais aussi {KR("pli méyè")}.</small></p>', 'exo'))
kr('Lapwent, ka fè pli cho pasé Bastè')

# 9-10 le jeu de l'oie, puis les règles et les réponses
CARTES = [('bateau', 'bato', 'le bateau', 'Nou ké pwan bato-la.', '#C41627'), ('pluie', 'lapli', 'la pluie', 'Lapli ka tonbé.', '#2E6F9E'), ('arbre', 'pyébwa', "l'arbre", 'Sé pyébwa-la ho.', '#2E7D3A'), ('chaussure', 'soulyé', 'la chaussure', 'Ki pri a soulyé-la ?', '#7A4A2C'), ('photo', 'foto', 'la photo', 'An fè on bèl foto.', '#3E4A72'), ('telephone', 'téléfòn', 'le téléphone', 'Ola téléfòn an mwen yé ?', '#33475C'),
          ('cle', 'klé', 'la clé', 'An pèd klé a loto-la.', '#D09A1E'), ('voiture', 'loto', 'la voiture', 'Loto an mwen anpann.', '#C41627'), ('eglise', 'légliz', "l'église", 'Ola légliz-la yé ?', '#E9C48A'), ('livre', 'liv', 'le livre', 'An ka li on liv.', '#C9853A'), ('robe', 'wòb', 'la robe', 'Mi on bèl wòb !', '#E0662E'), ('lit', 'kabann', 'le lit', 'An ka dòmi an kabann an mwen.', '#4E8FA8')]
from jeux import *
OBJETS.update((c[0], c[4]) for c in CARTES); D = {n: objet(n, '', 90) for n, *_ in CARTES}; CARTES = [c[:4] for c in CARTES]
DEFIS = [('Invitez un ami à la mer.', 'Ou vlé vin bengné èvè nou dèmen ?'), ('Refusez poliment.', 'Èskizé-mwen, an pé pa.'), ("Demandez où est l'église.", 'Èskizé-mwen, ola légliz-la yé, souplé ?'), ('Dites que nous prendrons le bateau demain.', 'Dèmen, nou ké pwan bato-la.'), ('Comparez deux plats.', 'Bokit pli bon pasé agoulou.'), ('Indiquez : tout droit, puis à gauche.', 'Ay tou dwèt. Pwan prèmyé lari asi men gòch.')]
SURPRISES = [('La mer est calme.', 'Avancez de 2'), ('Vous ratez le bateau.', 'Passez un tour'), ('Vous trouvez un raccourci.', 'Avancez de 3'), ('Il pleut à verse.', 'Reculez de 2')]
pages.append(oie("Le jeu de l'oie : cap sur Marie-Galante", CARTES, D, 'marie_galante', DEFIS, SURPRISES, 3, '20% 50%'))
pages.append(regles(CARTES, D, DEFIS, "Avancez case par case, et répondez à voix haute."))

# 11 la météo
def ic(k, t='22mm'):
    n = f'<path d="M-30 16a14 14 0 0 1 3-28 21 21 0 0 1 39-7 17 17 0 0 1 21 14 11 11 0 0 1-2 21Z" fill="{GRIS}"/>'
    v = ''.join(f'<path d="M-34 {y}H{x}Q{x+13} {y} {x+12} {y-10}Q{x+8} {y-19} {x-3} {y-13}" fill="none" stroke="{TRAIT}" stroke-width="5.5" stroke-linecap="round"/>' for y, x in ((-4, 14), (18, 22)))
    return svg('-52 -52 104 104', {'nuage': n, 'vent': v}.get(k) or m(k, 0, 0, 84, {'soleil': '#E58A00', 'pluie': '#00739F'}.get(k, NUIT), bord=False), f'width:{t};height:{t};margin:0 auto')
CIELS = dict(soleil=('soleil', '#F7B21A', '#7FD6E8', '#E9F7E4'), nuage=('nuage', '#F4F1E6', '#8FB3C4', '#D8E4E4'), pluie=('pluie', '#DCEBF2', '#5C8CA6', '#B9D2D8'), vent=('vent', '#FFFCF2', '#6FBFD6', '#CFEAE4'), couchant=('soleil', '#F2872E', '#7A5AA0', '#F6C48A'), lune=('lune', '#FBE9A8', '#22305C', '#5C6C9E'))
MET = [('soleil', 'Ka fè cho.', 'Il fait chaud.'), ('nuage', 'Syèl-la chajé.', 'Le ciel est chargé.'), ('pluie', 'Lapli ka tonbé.', 'Il pleut.'), ('vent', 'Van ka vanté.', 'Le vent souffle.'), ('couchant', 'Solèy-la ka kouché.', 'Le soleil se couche.'), ('lune', 'Lalin-la bèl.', 'La lune est belle.')]
SEM = [('Lendi', 'pluie', 26), ('Mawdi', 'vent', 28), ('Mèwkrédi', 'soleil', 32), ('Jédi', 'nuage', 29), ('Vandrèdi', 'soleil', 30)]
QM = [('Rété akaz, lapli ka tonbé !', lambda j: j[1] == 'pluie'), ('Sé jou-la pli cho.', lambda j: j[2] == max(s[2] for s in SEM)), ('Van ka vanté.', lambda j: j[1] == 'vent'), ('Syèl-la chajé, pa ni lapli.', lambda j: j[1] == 'nuage')]
REP = [[j[0] for j in SEM if f(j)] for _, f in QM]; assert all(len(r) == 1 for r in REP)
pages.append(rub('La météo', kr('Kijan tan-la ké yé ?'), '« Quel temps fera-t-il ? » Le sujet idéal pour engager la conversation.')
 + boite(12, 58, 186, 84, ''.join(f'<div>{ciel(*CIELS[k])}<b>{kr(a)}</b><span>{b}</span></div>' for k, a, b in MET), 'met')
 + boite(12, 150, 186, 82, '<h2><span class="cr">✎</span> Quel jour est-ce ?</h2><div class="sem">' + ''.join(f'<div>{ic(k, "15mm")}<b>{kr(j)}</b><span>{t} °C</span></div>' for j, k, t in SEM) + '</div><div class="reg">' + ''.join(f'<p class="lig">{i}. {KR(q)} <i></i></p>' for i, (q, _) in enumerate(QM, 1)) + '</div>', 'exo')
 + boite(12, 240, 186, 41, f"<h2>Et vous, que faites-vous quand il pleut ?</h2><p>{KR('Lè lapli ka tonbé, an ka rété akaz. Lè solèy-la cho, an ka ay bengné.')}</p><p>« Quand il pleut, je reste à la maison. Quand le soleil est chaud, je vais me baigner. »</p>", 'jaune'))

# 12-13 lecture
TXT = ["Sanmdi, an lévé bonnè. An bwè on kafé, é an pati èvè Ludo. Lanmè-la té bèl.", "Nou rivé Marigalant a névè. Nou pwan on loto, é nou ay vwè on vyé moulen.", "I gran, i gran ! « Kaz an mwen pli piti pasé moulen-la », Ludo di mwen. I fè mwen ri.",
       "A midi, nou manjé pwason bò lanmè, é nou bengné. Dlo-la té cho.", "Laprémidi, lapli tonbé. Nou té ni on sèl chapo pou dé moun !", "Oswè, nou té las, mé nou té kontan. Nou dòmi akaz a Albè. Dèmen, nou ké vwè solèy-la lévé."]
GLO = [('an lévé', 'je me suis levée'), ('bonnè', 'tôt'), ('nou rivé', 'nous sommes arrivés'), ('on vyé moulen', 'un vieux moulin'), ('pli piti', 'plus petit'), ('i fè mwen ri', "il m'a fait rire"), ('bò lanmè', 'au bord de la mer'), ('laprémidi', "l'après-midi"), ('on sèl', 'un seul'), ('oswè', 'le soir'), ('nou té las', 'nous étions fatigués'), ('akaz a Albè', 'chez Albè')]
QR = [('Ki lè yo rivé ?', 'a névè'), ('Ka yo ay vwè ?', 'on vyé moulen'), ('Ka yo manjé a midi ?', 'pwason'), ('Kijan dlo-la té yé ?', 'cho'), ('Ola yo dòmi ?', 'akaz a Albè')]
pluie = ''.join(f'<path d="M{(k * 37) % 186} {(k * 23) % 70}l-1.6 6" stroke="#EAF6FC" stroke-width=".9" stroke-linecap="round" opacity=".8"/>' for k in range(60))
pages.append(rub('Lecture', kr('Wikenn-la Marigalant') if 'wikenn' in VOCAB else kr('Dé jou Marigalant'), h=109, corps=pp(NINA, 74, 100, .98) + pp(LUDO, 124, 100, .98, inv=True), pos='100% 60%') + boite(12, 118, 118, 164, ''.join(f'<p style="font-size:16pt;line-height:1.4;margin-bottom:3.2mm">{kr(t)}</p>' for t in TXT), 'lect')
 + boite(136, 122, 62, 154, '<h2>Les mots nouveaux</h2><table class="voc" style="font-size:12.2pt">' + ''.join(f'<tr><td>{kr(a)}</td><td>{b}</td></tr>' for a, b in GLO) + '</table>', 'clair'))
pages.append(bandeau(92, corps=pluie + pp(LUDO, 66, 84, .92) + pp(NINA, 140, 84, .92, inv=True, geste='parler'), pos='50% 90%')
 + boite(12, 100, 186, 84, '<h2><span class="cr">✎</span> Répondez en quelques mots</h2>' + ''.join(f'<p class="lig">{i}. {KR(q)} <i></i></p>' for i, (q, _) in enumerate(QR, 1)) + f"<p class='pt'>{KR('Ki lè')} : quand. {KR('Ola')} : où. {KR('Ka')} : que, quoi. {KR('Kijan')} : comment.</p>", 'exo')
 + boite(12, 194, 110, 87, '<h2><span class="cr">✎</span> Et votre week-end ?</h2><p>Racontez-le. Quatre phrases suffisent.</p>' + ''.join(f'<p class="lig">{KR(a)} <i></i></p>' for a in ['Sanmdi, an', 'A midi, an', 'Laprémidi, an', 'Oswè, an té']), 'exo')
 + boite(130, 194, 68, 87, f"<h2>Le saviez-vous ?</h2><p>On compte trois communes à Marie-Galante : <b>Grand-Bourg</b>, <b>Capesterre</b> et <b>Saint-Louis</b>.</p><p style='margin:0'>Avec ses 158 km², c'est la troisième île des Antilles françaises par la taille. Depuis Pointe-à-Pitre, le bateau met environ une heure.</p>", 'jaune'))

# 14-15 an tan lontan (sources : magazine/LIEUX.md)
from antan import double, reponses, en_place, marchande, pois, raies, FRUITS
from personnages import madras
TEKA = [('Moun ka atann bato-la.', 'Les gens attendent le bateau.', 'Moun té ka atann bato-la.'), ('Nou ka gadé lanmè-la.', 'Nous regardons la mer.', 'Nou té ka gadé lanmè-la.'), ('Yo ka vann pwason.', 'Ils vendent du poisson.', 'Yo té ka vann pwason.'), ('Kapitenn-la ka palé.', 'Le capitaine parle.', 'Kapitenn-la té ka palé.')]
for *_, r in TEKA: kr(r)
pages += double('Quand le bateau arrivait', "Nina et Ludo ont pris le bateau pour Marie-Galante. Au début du XXe siècle, son arrivée était un évènement.",
    [('saintes-debarcadere', 60, "Les Saintes, le débarcadère de Terre-de-Haut et l'îlet à Cabrit."), ('basse-terre-appontement', 57.8, "Basse-Terre, l'appontement.")],
    f"<p>{KR('Ès ou ka vwè sa ?')} Est-ce que vous voyez cela ?</p><p>{KR('on lanp')}, une lampe<br>{KR('on pyébwa')}, un arbre<br>{KR('dé bato')}, deux bateaux<br>{KR('on pakèt moun')}, beaucoup de monde</p><p>À Basse-Terre, on s'abrite sous des ombrelles. Du soleil, sans doute.</p><p style='margin:0'>Aux Saintes, le bateau touche presque le banc. Le grand vapeur de Basse-Terre, lui, reste au large : des canots font le va-et-vient.</p>",
    ('La vie en ce temps-là', "<p>Une île vit par la mer. Le bateau apporte la famille, les marchandises et les nouvelles.</p><p>Alors on vient l'attendre, en nombre. On s'habille en blanc, la couleur des grands jours. Les hommes ont leur chapeau, les femmes leur coiffe.</p><p>Personne ne court. On croise les bras, on regarde au loin, on patiente.</p><p style='margin:0'>Puis viennent les retrouvailles. Et d'autres jours, les adieux.</p>"),
    ('les_saintes', en_place(marchande('#754123', '#FFFDF5', pois('#FFFDF5', '#1F6B5A'), madras(), FRUITS(), chale='#1F6B5A'), 52, 37.5, .4) + en_place(marchande('#8E5532', '#B4502F', pois('#B4502F', '#FFE9C9'), madras(1, '#DDE9EC'), FRUITS(), forme='fine'), 136, 37.5, .4, True)),
    ('À la voile ou à la vapeur', "<p>À Pointe-à-Pitre, les bateaux à vapeur ont leur station, au bord de l'eau. Les voiliers continuent aussi de naviguer.</p><p style='margin:0'>Sur le quai, des marchandes attendent les voyageurs : un trajet, cela donne faim.</p>"),
    ('bateaux-a-vapeur-46', 90, 59.9, 'Pointe-à-Pitre, la station des bateaux à vapeur.'),
    ('An tan lontan', '<p>Racontez comme autrefois. Glissez ' + KR('té') + ' devant ' + KR('ka') + ' : ' + KR('An ka pwan bato-la, an té ka pwan bato-la') + ', « je prenais le bateau ».</p>' + reponses([(a, b) for a, b, _ in TEKA])),
    'Photos : cartes postales anciennes ; celle de la station est de « La Guadeloupe illustrée », n° 46, vers 1910.', ' '.join(f'{i}. {r}' for i, (*_, r) in enumerate(TEKA, 1)))

# 16 mots croisés
DEF = dict(BATO='Il part à huit heures', LAPLI='Elle tombe du ciel', KLÉ='Elle ouvre la porte', FOTO='Un souvenir en image', LÉGLIZ='Nina la cherche', LANMÈ='On s\'y baigne', CHAPO='Un pour deux, sous la pluie', LOTO='Elle roule', SOULYÉ='On en met deux', KABANN='On y dort', MOULEN='Il tournait avec le vent')
for w in DEF: kr(w.lower())
GX, PX_, LX, HX = croise(DEF); num = numeros(PX_); assert len(PX_) == len(DEF) == 11
WL = [('An las', 'mé', 'an kontan.'), ('An ka rété akaz', 'davwa', 'lapli ka tonbé.'), ('Nou pwan loto', 'davwa', 'sa lwen.'), ('Lanmè-la bèl', 'mé', 'dlo-la fwèt.')]
for a, b, c in WL: kr(f'{a} {b} {c}')
sol_ = S('Page 5', num_l(LIEUX[x][0] for x in ITI) + f"<br>La boutique : {iti(3, 'gòch')}") + S('Page 7', '<br>'.join(f'{i}. {q.capitalize()}, {s}.' for i, (q, _, _, s) in enumerate(TR, 1))) + S('Page 8', num_l(b for _, b, _ in CP)) + S('Page 11', num_l(r[0] for r in REP))
EC = min(9.6, 94 / LX, 88 / HX)
pages.append(rub('Mots croisés', 'Onze mots du numéro', f'Sans {KR("-la")}, et avec les accents.')
 + boite(12, 60, 100, 100, svg(f'-.5 -.5 {LX*10+1} {HX*10+1}', grille_croisee(GX, num), f'width:{LX*EC:.1f}mm;height:{HX*EC:.1f}mm;margin:0 auto'), 'cx')
 + boite(118, 62, 80, 98, '<h3>Horizontalement</h3>' + definitions(DEF, PX_, num, 'h') + '<h3 style="margin-top:3mm">Verticalement</h3>' + definitions(DEF, PX_, num, 'v'), 'clair df dfp', 'font-size:12.4pt')
 + boite(12, 171, 186, 110, '<h2>Les solutions</h2><div class="solp"><div>' + sol_ + '</div><div>' + S('Page 13', num_l(b for _, b in QR)) + S('Page 17', num_l(b for _, b, _ in WL))
  + '<h3>Page 16, à l\'envers</h3>' + svg(f'-.5 -.5 {LX*10+1} {HX*10+1}', grille_croisee(GX, num, True), f'width:{min(60, 50*LX/HX):.1f}mm;height:{min(60, 50*LX/HX)*HX/LX:.1f}mm;transform:rotate(180deg)') + '</div></div>', 'jaune deux'))

# 17 la carte
carte_du_numero('papiyon', 'chassecroise', 1)
pages.append(rub('La carte du numéro', 'Papiyon, et le moulin', h=96, pos='0% 60%')
 + carte_lue('papiyon', 138, 36, 46, ('force', 'scene', 'nom', 'jeu', 'etoiles'))
 + legende(107, [('Le nombre : 7', 'Ses sept lettres.'), ('La scène', 'Marie-Galante, le soir.'), ('Le mot', KR('papiyon') + ', papillon'), ('Le jeu', 'Mo an plas, Facile.'), ('Trois étoiles', 'Rare.')], '10.4pt')
 + boite(12, 127, 122, 70, f"""<h2>Derrière la carte, un vrai lieu</h2><p>Un moulin, une cheminée, des murs sans toit : ce sont les traces des sucreries. Au milieu du XIXe siècle, on comptait jusqu'à 106 moulins sur l'île.</p><p>À Grand-Bourg, l'<b>habitation Murat</b> a été l'une des plus grandes plantations de Guadeloupe. Plus de trois cents personnes y ont travaillé, réduites en esclavage.</p><p style="margin:0"><b>À voir sur place :</b> le moulin de Murat, et l'écomusée.</p>""", 'clair', 'font-size:12.2pt')
 + boite(140, 127, 58, 70, '<h2>Trois chiffres</h2>' + reperes_lieu([('158 km²', "La surface de l'île."), ('106', 'Ses moulins, au plus fort du sucre.'), ('1814', 'La date du moulin de Murat.')], 'var(--acc)'), 'jaune')
 + boite(12, 205, 98, 26, f'<h2>À retenir</h2><p style="margin:0">{KR("An vwè on bèl papiyon.")}<br>J\'ai vu un beau papillon.</p>', 'jaune', 'font-size:11.8pt;line-height:1.25')
 + boite(116, 205, 82, 26, "<h2>Où la gagner</h2><p style='margin:0'>Dans l'application, onglet <b>Jé</b>, puis <b>Mo an plas</b>, niveau Facile.</p>", 'clair', 'font-size:11.8pt;line-height:1.25')
 + boite(12, 239, 186, 43, f'<h2><span class="cr">✎</span> {kr("davwa")} (parce que) ou {kr("mé")} (mais) ?</h2><div class="duo2" style="row-gap:0">' + ''.join(f'<p class="lig" style="margin:0">{i}. <b class="kr">{a}</b> <i></i> <b class="kr">{c}</b></p>' for i, (a, _, c) in enumerate(WL, 1)) + f'</div><p class="lig" style="margin:0">{KR("An kontan davwa")} <i></i></p>', 'exo'))

# 18 l'application : touches comptées par clavier.js
PHRASE = SMS[1][1]
pages.append(promo('a2-n01', 'marie_galante_haut', 'Vous savez le dire ?<br>Écrivez-le.', 'Un clavier qui connaît les mots du kréyòl, et qui vous souffle la suite.',
    'Nina', svg('-16.5 -60 34 34', pp(NINA, 0, 0, 1)), f'<p class="kr">{kr(SMS[0][1])}</p>', '@SAISIE@',
    f'<p>Nina vous invite. Répondez-lui :</p><p>{KR(PHRASE)}</p><ol><li>Tapez les premières lettres.</li><li>Touchez le mot dès qu\'il apparaît.</li><li>Recommencez avec votre réponse.</li></ol>', 27, PHRASE,
    '<p><b>Le mois prochain :</b> chez le médecin</p><p>famibelle.github.io/KreyolKeyb</p>', pos='100% 100%').replace('@SAISIE@', kr('Wi, an dakò ! Ki lè bato-la ka') + ' <u>pat</u>'))

SUITE = [('', ''), ('', ''), ('ilet_gosier', 'Inviter'), ('les_saintes', 'Lire'), ('', "S'orienter"), ('pointe_chateaux', 'Comprendre'), ('desirade', 'Écrire'), ('place_victoire', 'Comparer'), ('', 'Jouer'), ('', 'Réviser'),
         ('grande_anse', 'Parler'), ('marie_galante', 'Lire'), ('les_saintes', 'Écrire'), ('les_saintes', 'Regarder'), ('', 'Raconter'), ('grande_vigie', 'Jouer'), ('marie_galante', 'Découvrir'), ('', '')]
ecrire(ICI, pages, 'Klavyé Kréyòl A2, n° 1', SUITE, 'a2', range(1, 19))
