#!/usr/bin/env python3
"""Numéro 1 du magazine pour adultes débutants (A1) : écrit index.html (18 pages A4).

    python3 magazine/fabriquer.py a1-n01

Tout texte en kréyòl passe par kr() : chaque mot doit exister dans le corpus, le dictionnaire ou les gloses.
Les solutions sortent des mêmes données que les exercices.
"""
import sys, math
from pathlib import Path
ICI = Path(__file__).resolve().parent
sys.path.insert(0, str(ICI.parent))
from adultes import *
pages = []
import adultes as A_; A_.CSS += '.som{padding:.45mm 0}.som>b{height:9.4mm}.som>div{line-height:1.15}'      # douze articles au sommaire
import jeux; jeux.brancher()
SUJETS.update({'Six mots de politesse': ('cafe', '#C41627', 25), 'Au marché': ('mango', '#E8A02E', 27), 'Le petit mot passe derrière': ('kaz', '#F2D27A', 27), 'Quatre verbes, une seule forme': '', 'Compter et payer': ('ananas', '#E08A1E', 28), 'Ki lè i yé ?': ('horloge', '#C41627', 21), 'Onze mots du numéro': ('crayon', '#E8A02E', 25)})

# 1 couverture
def etal(y, k=1.0):
    """Le comptoir de bois et ses fruits, en travers de la page."""
    lat = lambda q, h, c: f'<path d="M-4 {q}H214V{q+h}H-4Z" fill="{c}"/><path d="M-4 {q}H214" stroke="{eclaircir(c, .3)}" stroke-width=".7"/>'
    planche = f'<path d="M-4 {y-3}H214V{y+4}H-4Z" fill="#10202A" opacity=".35" filter="url(#uflou)"/>' + lat(y + 8, 90, '#7A4A2C') + ''.join(f'<path d="M{x} {y+10}V300" stroke="#4A2A12" stroke-width="1.2" opacity=".7"/>' for x in range(14, 210, 28)) + lat(y, 9, '#B9773F') + f'<path d="M-4 {y}H214V300H-4Z" fill="url(#ugrain)" opacity=".25" style="mix-blend-mode:multiply"/>'
    fruits = [('koko', 24, 34, '#6A4225'), ('ananas', 47, 52, '#E08A1E'), ('mango', 77, 34, '#E8A02E'), ('mango', 101, 30, '#D9782B'), ('banane', 134, 40, '#F2B632'), ('ananas', 164, 48, '#E08A1E'), ('koko', 189, 32, '#6A4225')]
    bas = dict(ananas=.53, koko=.46, mango=.44, banane=.4)
    return planche + ''.join(sol(x, y + 1.5, t * .34, 2) + decoupe(n, x, y + 1.5 - t * bas[n], t, c) for n, x, t, c in fruits)
pages.append(couverture(('#0E5C73', '#FFF6E0', '#FFF6E0'), 'Niveau A1', 'Le magazine pour débuter en kréyòl guadeloupéen', 'N° 1 · Mensuel · Gratuit', 'Un samedi au marché', ['Acheter et compter', 'Le petit mot qui passe derrière', 'Douze mots dans une image'], 'place_victoire_haut', 70,
    perso('titin', 110, 226, 1.62, geste='salut') + etal(262)))

# 2 édito et sommaire
SOM = [(3, 'Premiers mots', 'Se saluer, se présenter'), (4, 'Une scène, six répliques', 'Au marché'), (6, 'La règle du numéro', 'Le petit mot passe derrière'), (7, 'Quatre verbes, une seule forme', 'Avoir, vouloir, habiter, acheter'), (8, 'Les nombres', 'Compter et payer'),
       (9, 'La grande image', 'Le marché'), (11, "L'heure et les jours", 'Prendre rendez-vous'), (12, 'Votre première lecture', 'Le samedi de Nina'), (14, 'An tan lontan', 'Le marché de Pointe-à-Pitre'), (16, 'Mots croisés et solutions', 'Onze mots du numéro'), (17, 'La carte du numéro', 'Soup, et la place de la Victoire'), (18, 'Notre application', 'Le défi du mois')]
pages.append('<div class="colonne">' + decor('grande_anse', 'width:100%;height:100%;display:block', '52% 100%') + svg('0 0 70 297', pp(NINA, 47, 277, 1.05, geste='salut'), 'position:absolute;inset:0;width:70mm;height:297mm') + '</div>' + boite(76, 16, 122, 60, f'<div class="moien">{kr("Bonjou !")}</div><p class="gd">Vous vivez en Guadeloupe, votre famille en vient, ou vous y avez laissé un morceau de cœur. Vous comprenez trois mots, et vous aimeriez en dire plus. Ce magazine part de là : un samedi ordinaire, et les phrases qui vont avec.</p>')
 + boite(76, 70, 122, 156, ''.join(f'<div class="som"><b><span>{p}</span></b><div><strong>{t}</strong><span>{s}</span></div></div>' for p, t, s in SOM), 'serre')
 + boite(10, 18, 52, 98, "<h2>Vous saurez</h2><ul><li>saluer et vous présenter</li><li>faire vos courses et payer</li><li>compter jusqu'à vingt</li><li>demander l'heure</li><li>lire une petite histoire entière</li></ul>", 'clair')
 + boite(10, 122, 52, 84, '<h2>Mode d\'emploi</h2><p><b class="kc">En rouge</b>, le kréyòl. Lisez-le toujours à voix haute.</p><p>Le crayon <span class="cr">✎</span> signale un exercice. Les solutions sont page 16.</p>', 'clair')
 + mentions(227, 56, SOURCES, 'Lora et Source Sans 3', 76, 122, 'oursclair'))

# 3 premiers mots
SAL = [('Bonjou', 'bonjour'), ('Bonswa', 'bonsoir'), ('Souplé', "s'il vous plaît, s'il te plaît"), ('Mèsi', 'merci'), ('Wi', 'oui'), ('Awa', 'non')]
DIA = [('g', 'Bonjou ! Non an mwen sé Nina. Ki non a-w ?', "Bonjour ! Je m'appelle Nina. Comment vous appelez-vous ?"), ('d', 'Non an mwen sé Ludo. Ola ou ka rété ?', "Je m'appelle Ludo. Où habitez-vous ?"), ('g', 'An ka rété Gozyé. É vou ?', "J'habite au Gosier. Et vous ?"), ('d', 'An ka rété Lapwent.', "J'habite à Pointe-à-Pitre.")]
pages.append(rub('Premiers mots', 'Six mots de politesse', "Avec ces six mots, vous pouvez déjà entrer dans n'importe quelle boutique.")
 + boite(12, 66, 186, 60, ''.join(f'<div><b>{kr(a)}</b><span>{b}</span></div>' for a, b in SAL), 'six')
 + fenetre(12, 134, 186, 80, 'ilet_gosier', pp(NINA, 24, 70, 1.0) + pp(LUDO, 162, 70, 1.0, inv=True), '50% 60%')
 + ''.join(bulle(kr(t), f'{"left" if c == "g" else "right"}:62mm;top:{y}mm' + (";width:62mm" if y == 140 else ""), (c, h, sens, .75)) for (c, t, _), y, h, sens in zip(DIA, (140, 157, 171, 185), (9, 4.4, 4.4, 4.4), ('bas', 'bas', 'haut', 'haut')))
 + boite(12, 222, 90, 58, "<h2>Ce qu'ils disent</h2><p>" + '<br>'.join(f for _, _, f in DIA) + '</p>', 'clair', 'font-size:12.6pt')
 + boite(108, 222, 90, 58, f'<h2><span class="cr">✎</span> À vous</h2><p class="lig">{KR("Non an mwen sé")} <i></i></p><p class="lig">{KR("An ka rété")} <i></i></p><p class="pt">{KR("Ou")} veut dire tu, et aussi vous quand vous parlez à une seule personne. À plusieurs, dites {KR("zòt")}.</p>', 'clair'))

# 4-5 la scène
PAN = [('g', 'Bonjou Man Titin ! Ka ou fè ?', 'Bonjour Man Titin ! Comment allez-vous ?'), ('d', 'Bonjou ! An byen, mèsi. Ka ou vlé ?', 'Bonjour ! Je vais bien, merci. Que voulez-vous ?'),
       ('g', 'An té ké vlé dé mango, souplé.', "Je voudrais deux mangues, s'il vous plaît."), ('d', 'Mi dé bèl mango ! Ou vlé on zannanna osi ?', 'Voici deux belles mangues ! Vous voulez aussi un ananas ?'),
       ('g', 'Wi, souplé. Ki pri a zannanna-la ?', "Oui, s'il vous plaît. Quel est le prix de l'ananas ?"), ('d', 'Pri a-y sé twa éwo. Mèsi, ovwa !', 'Il coûte trois euros. Merci, au revoir !')]
ETAL = {0: [('koko', 53), ('mango', 62), ('ananas', 85)], 1: [('koko', 45), ('mango', 57), ('ananas', 84)], 2: [('koko', 45), ('mango', 57), ('ananas', 84)], 3: [('mango', 43), ('mango', 54), ('ananas', 84)], 4: [('mango', 43), ('ananas', 58)], 5: [('mango', 43), ('ananas', 58)]}
CO = dict(koko='#6A4225', mango='#E8A02E', ananas='#E08A1E')
XN = [33, 19, 19, 19, 19, 19]; XC = [46, 35, 35, 35, 35, 35]      # Nina salue : elle recule d'un pas de l'étal
def case(i):
    o = ''.join(f'<path d="M{x} -21H{x+9}V-16Q{x+4.5} -11.6 {x} -16Z" fill="{"#C41627" if k % 2 else "#FFFDF5"}" stroke="{KRAFT}" stroke-width=".6"/>' for k, x in enumerate(range(0, 90, 9)))
    o += pp(TITIN, 72, 53, .72, inv=True, geste='parler' if i in (3, 5) else 'bas') + pp(NINA, XN[i], 60, .76, geste={0: 'salut', 2: 'parler'}.get(i, 'bas')) + bois(f'M{XC[i]+2} 56H91V67H{XC[i]+2}Z') + bois(f'M{XC[i]} 52.6H91V57H{XC[i]}Z', '#B9773F')
    return pan(i + 1, *(PAN[i][0], kr(PAN[i][1]), PAN[i][2]), 'place_victoire', o + ''.join(piece(n, x, 53 - (7.6 if n == 'ananas' else 5.1), 14 if n == 'ananas' else 11, CO[n]) for n, x in ETAL[i]), (XN[i], 60, .76) if PAN[i][0] == 'g' else (72, 53, .72), '70% 100%', 27 if PAN[i][0] == 'g' else 25)
pages.append(rub('Une scène, six répliques', 'Au marché', "Lisez d'abord les bulles. La traduction est sous chaque image.", h=52) + boite(12, 74, 186, 206, ''.join(case(i) for i in range(4)), 'pans'))
CMD = [('trois mangues', 'twa mango'), ('un café', 'on kafé'), ('quatre bokits', 'kat bokit'), ('un kilo de morue', 'on kilo mori')]
pages.append('<i data-titre="Au marché, suite" hidden=""></i>' + boite(12, 16, 186, 104, ''.join(case(i) for i in (4, 5)), 'pans')
 + boite(12, 128, 90, 66, f'<h2>La phrase à retenir</h2><p class="ph">{kr("An té ké vlé…")}</p><p>« Je voudrais… » Ajoutez ce que vous désirez, puis {KR("souplé")}. Elle marche au marché, au café et au restaurant.</p>', 'jaune')
 + boite(108, 128, 90, 66, "<h2>Sur l'étal</h2><table class=\"voc\">" + ''.join(f'<tr><td>{kr(a)}</td><td>{b}</td></tr>' for a, b in [('on mango', 'une mangue'), ('on zannanna', 'un ananas'), ('on koko', 'un coco'), ('on kristofin', 'une christophine'), ('piman', 'du piment')]) + '</table>', 'clair')
 + boite(12, 202, 186, 78, '<h2><span class="cr">✎</span> Commandez à votre tour</h2>' + ''.join(f'<p class="lig"><span>{i}. {a}</span>{KR("An té ké vlé")} <i></i></p>' for i, (a, _) in enumerate(CMD, 1)), 'exo'))

# 6 la règle : le petit mot passe derrière
def wagon(x, t, c, plein=True, l=34):
    return f'<g transform="translate({x} 0)"><rect x=".8" y="1" width="{l}" height="15" rx="1.4" fill="#10202A" opacity=".2"/><rect width="{l}" height="15" rx="1.4" fill="{c if plein else "#FFFDF5"}" stroke="{c}" stroke-width=".7"/><text x="{l/2}" y="10.6" text-anchor="middle" font-size="9" font-weight="700" fill="{"#FFF8E6" if plein else c}" style="font-family:Lora">{t}</text>' + ''.join(f'<circle cx="{q}" cy="16.4" r="2.6" fill="#2B2A2E"/><circle cx="{q}" cy="16.4" r="1" fill="#D9DEE2"/>' for q in (7, l - 7)) + '</g>'
def convoi(mots):
    o, x = '', 0
    for t, c, p, l in mots: o += (f'<path d="M{x-3} 11H{x}" stroke="#2B2A2E" stroke-width="1.4"/>' if x else '') + wagon(x, t, c, p, l); x += l + 3
    return svg(f'-1 -1 {x} 21.4', o, f'width:{x}mm;height:21.4mm;flex:none')
V, R_, O_ = '#1F6B3A', '#C41627', '#B0640A'
for t in ('sé', 'kaz', '-la', 'on'): kr(t)
LIGNES = [(convoi([('on', O_, False, 18), ('kaz', V, True, 26)]), 'une maison', f'{KR("On")} se met devant, comme en français.'), (convoi([('kaz', V, True, 26), ('-la', R_, False, 20)]), 'la maison', f'{KR("-la")} passe derrière, avec un trait d\'union.'), (convoi([('sé', O_, False, 18), ('kaz', V, True, 26), ('-la', R_, False, 20)]), 'les maisons', f'Il y en a plusieurs ? Accrochez {KR("sé")} devant.')]
EXR = [('Rété adan <b>kaz-la</b>.', 'Restez dans la maison.', 'oui'), ('An kontré <b>on zanmi</b>.', "J'ai rencontré un ami.", 'non'), ('<b>Solèy-la</b> ka kouché.', 'Le soleil se couche.', 'oui'), ('Pwan <b>sé mayo-la</b>.', 'Prenez les maillots.', 'non')]
REG = [('la mangue', 'mango', 'mango-la'), ('les crabes', 'krab', 'sé krab-la'), ('un ka', 'tanbou', 'on tanbou'), ("l'eau", 'dlo', 'dlo-la'), ('les fruits', 'fwi', 'sé fwi-la'), ('une rue', 'lari', 'on lari'), ('le poisson', 'pwason', 'pwason-la'), ('les amis', 'zanmi', 'sé zanmi-la')]
for _, _, s in REG: kr(s)
pages.append(rub('La règle du numéro', 'Le petit mot passe derrière', "En français, « la » ouvre la marche. En kréyòl, il la ferme.")
 + boite(12, 60, 186, 82, ''.join(f'<div style="display:flex;align-items:center;gap:6mm;margin:0 0 2.6mm"><div style="width:72mm">{a}</div><p style="margin:0;line-height:1.2"><b style="font-size:15pt">{b}</b><br>{c}</p></div>' for a, b, c in LIGNES), 'jaune')
 + boite(12, 150, 186, 48, ''.join(f'<div class="ex {c}"><p>{kr(p)}</p><span>{f}</span></div>' for p, f, c in EXR), 'exs')
 + boite(12, 206, 126, 75, '<h2><span class="cr">✎</span> Accrochez les wagons</h2><div class="reg">' + ''.join(f'<p class="lig" style="margin-bottom:2.6mm"><span style="width:22mm;white-space:nowrap;font-size:12pt">{a}</span><i></i><small>({kr(b)})</small></p>' for a, b, _ in REG) + '</div>', 'exo')
 + boite(144, 206, 54, 75, "<h2>Bonne nouvelle</h2><p>Le kréyòl n'a ni masculin ni féminin. Une mangue ou un crabe, c'est pareil : rien à apprendre par cœur.</p><p style='margin:0'>Un repère : la maison attend son " + KR('-la') + ".</p>", 'clair'))

# 7 quatre verbes
PRO = [('an', 'je'), ('ou', 'tu, vous'), ('i', 'il, elle'), ('nou', 'nous'), ('zòt', 'vous, à plusieurs'), ('yo', 'ils, elles')]
VB = [('ni', 'avoir'), ('vlé', 'vouloir'), ('ka rété', 'habiter'), ('ka achté', 'acheter')]
TROU = [('An', 'ni', 'dé krab.', "J'ai deux crabes."), ('Ou', 'vlé', 'on kafé ?', 'Tu veux un café ?'), ('I', 'ka rété', 'Gozyé.', 'Elle habite au Gosier.'), ('Nou', 'ka achté', 'pwason.', 'Nous achetons du poisson.'), ('Yo', 'ni', 'on bèl kaz.', 'Ils ont une belle maison.'), ('Zòt', 'vlé', 'dlo ?', "Vous voulez de l'eau ?"), ('An', 'ka rété', 'Lapwent.', "J'habite à Pointe-à-Pitre."), ('Nina', 'ka achté', 'mango.', 'Nina achète des mangues.')]
for a, v, b, _ in TROU: kr(f'{a} {v} {b}')
pages.append(rub('Les verbes', 'Quatre verbes, une seule forme', "Pas de conjugaison à réciter : le verbe ne bouge jamais. Seule la personne change.")
 + boite(12, 66, 186, 92, '<table class="conj"><tr><th></th>' + ''.join(f'<th>{kr(w)}<span>{f}</span></th>' for w, f in VB) + '</tr>' + ''.join(f'<tr><td>{f}</td>' + ''.join(f'<td>{kr(p + " " + w)}</td>' for w, _ in VB) + '</tr>' for p, f in PRO) + '</table>')
 + boite(12, 166, 186, 84, '<h2><span class="cr">✎</span> Complétez avec le bon verbe</h2><div class="trous">' + ''.join(f'<p class="lig"><b class="kr">{a}</b> <i></i> <b class="kr">{b}</b><small>{f}</small></p>' for a, _, b, f in TROU) + '</div>', 'exo')
 + boite(12, 258, 186, 23, f"<p style='margin:0'><b>Et ce {KR('ka')} ?</b> Il montre une action en cours, ou une habitude : {KR('an ka achté')}, j'achète. {KR('Ni')} et {KR('vlé')} n'en ont pas besoin. Au négatif, ajoutez {KR('pa')} : {KR('an pa ni')}, je n'ai pas.</p>", 'clair'))

# 8 les nombres
NB = 'yonn dé twa kat senk sis sèt uit nèf dis onz douz trèz katòz kenz sèz disèt dizuit diznèf ven'.split()
PRIX = [('cafe', 'kafé', 2, '#7A4A2C'), ('ananas', 'zannanna', 3, '#E08A1E'), ('bokit', 'bokit', 6, '#D9A45A')]
DEC = ['sèt', 'katòz', 'dizuit', 'onz']; ECR = [4, 9, 12, 20]
pages.append(rub('Les nombres', 'Compter et payer', f'À la fin de la deuxième dizaine, écoutez : {KR("disèt")}, {KR("dizuit")}, {KR("diznèf")}. Dix, puis sept, huit, neuf.')
 + boite(12, 64, 186, 84, ''.join(f'<div class="{"dz" if 16<i<20 else ""}"><b>{i}</b><span>{kr(w)}</span></div>' for i, w in enumerate(NB, 1)), 'nbs')
 + boite(12, 156, 186, 58, ''.join(f'<div>{svg("-70 -58 140 122", decoupe(n, 0, 2, 92, c, True), "width:36mm;height:31mm;margin:0 auto")}<b class="kr">{kr(f"Pri a {w}-la sé {NB[p-1]} éwo.")}</b><span class="px">{p} €</span></div>' for n, w, p, c in PRIX), 'prix')
 + boite(12, 224, 66, 57, '<h2><span class="cr">✎</span> En chiffres</h2><div class="reg" style="column-gap:4mm">' + ''.join(f'<p class="lig"><span style="width:14mm;flex:none">{KR(w)}</span><i style="min-width:0"></i></p>' for w in DEC) + '</div>', 'exo')
 + boite(84, 224, 66, 57, '<h2><span class="cr">✎</span> En lettres</h2><div class="reg" style="column-gap:4mm">' + ''.join(f'<p class="lig"><b>{n}</b> <i></i></p>' for n in ECR) + '</div>', 'exo')
 + boite(156, 224, 42, 57, f"<h2>Un, une</h2><p style='margin:0'>Pour compter : {KR('yonn')}. Devant un mot : {KR('on')}. {KR('On mango')}, une mangue.</p>", 'jaune'))

# 9-10 la grande image, puis les réponses
CARTES = [('mango', 'mango', 'la mangue', 'An té ké vlé dé mango.', '#E8A02E'), ('ananas', 'zannanna', "l'ananas", 'Mi on bèl zannanna !', '#E08A1E'), ('koko', 'koko', 'le coco', 'An enmé sòwbé koko.', '#6A4225'),
          ('poisson', 'pwason', 'le poisson', 'Nou ka achté pwason.', '#E0662E'), ('krab', 'krab', 'le crabe', 'Nou ka manjé krab.', '#3D7FB5'), ('bokit', 'bokit', 'le bokit', 'An té ké vlé on bokit mori.', '#D9A45A'),
          ('cafe', 'kafé', 'le café', 'An ka bwè on kafé.', '#7A4A2C'), ('eau', 'dlo', "l'eau", 'Ban mwen dlo, souplé.', '#2E8FB3'), ('pain', 'pen', 'le pain', 'Ou vlé pen ?', '#C9853A'),
          ('kaz', 'kaz', 'la maison', 'Rété adan kaz-la.', '#F2D27A'), ('tanbou', 'tanbou', 'le ka', 'I ka jwé tanbou.', '#C41627'), ('soleil', 'solèy', 'le soleil', 'Solèy-la ka kouché.', '#F2A81D')]
from jeux import *
OBJETS.update((c[0], c[4]) for c in CARTES); D = {n: objet(n, '', 90) for n, *_ in CARTES}; CARTES = [c[:4] for c in CARTES]
COUCHES9 = ['<path d="M-2 96Q60 88 110 94T188 92V182H-2Z" fill="#C9A66B"/>', ('kaz', 30, 104, 40), pp(TITIN, 94, 140, 1.15), fond(128, '#D9B77E'),
    etagere(128), ('ananas', 22, 125, 36), ('mango', 56, 125, 19), ('koko', 130, 125, 20), ('poisson', 162, 125, 20, dict(l=32)), etagere(170), ('krab', 18, 167, 24, dict(l=25)), ('bokit', 48, 167, 20, dict(l=24)), ('pain', 82, 167, 16, dict(l=34)), ('cafe', 114, 167, 23), ('eau', 140, 167, 22), ('tanbou', 168, 167, 28)]
pages.append(grande_image('La grande image : le marché', CARTES, D, 7, 'marie_galante', COUCHES9, points={'soleil': (62, 14, 46, 18)}, pos='12% 0%', haut=62))
pages.append(verifier(CARTES, D, 7, f"""L'un montre un objet de la page 9, l'autre dit le mot. Puis on ajoute le prix : {KR('Ki pri a koko-la ?')}"""))

# 11 l'heure
def horloge(h, mn=0):
    a, b = (h % 12 + mn / 60) * 30, mn * 6
    o = f'<circle r="46" fill="#fff" stroke="{TRAIT}" stroke-width="5"/>' + ''.join(f'<path d="M0-40V-{33 if i%3 else 29}" transform="rotate({i*30})" stroke="{TRAIT}" stroke-width="2.4"/>' for i in range(12))
    return svg('-50 -50 100 100', o + f'<path d="M0 6V-22" transform="rotate({a})" stroke="{TRAIT}" stroke-width="5.5" stroke-linecap="round"/><path d="M0 8V-35" transform="rotate({b})" stroke="#C41627" stroke-width="3.4" stroke-linecap="round"/><circle r="4" fill="{TRAIT}"/>', 'width:27mm;height:27mm;margin:0 auto 2mm')
ZE = {2: 'dézè', 3: 'twazè', 4: 'katrè', 5: 'senkè', 6: 'sizè', 8: 'uitè', 9: 'névè', 10: 'dizè'}
def heure(h, mn): return kr(f'I {ZE[h]}' + ('-é-dimi' if mn == 30 else ''))
EXH, FAH = [(3, 0), (9, 0), (8, 30)], [(5, 0), (10, 0), (6, 0), (4, 30)]
JR = [('Lendi', 'lundi'), ('Mawdi', 'mardi'), ('Mèwkrédi', 'mercredi'), ('Jédi', 'jeudi'), ('Vandrèdi', 'vendredi'), ('Sanmdi', 'samedi'), ('Dimanch', 'dimanche')]
pages.append(rub("L'heure et les jours", kr('Ki lè i yé ?'), "« Quelle heure est-il ? » Et pour répondre, commencez par un tout petit mot : " + KR('i') + '.')
 + boite(12, 66, 112, 52, ''.join(f'<div>{horloge(*x)}<b class="kr">{heure(*x)}.</b></div>' for x in EXH), 'hrs')
 + boite(130, 66, 68, 52, f"<h2>Le truc</h2><p>Un nombre, puis un petit « è » collé : {KR('uit')} devient {KR('uitè')}, {KR('dis')} devient {KR('dizè')}.</p><p style='margin:0'>Et demie ? {KR('-é-dimi')}. Et quart ? {KR('-é-ka')}.</p>", 'jaune')
 + boite(12, 126, 186, 62, '<h2><span class="cr">✎</span> Quelle heure est-il ?</h2><div class="hrs q">' + ''.join(f'<div>{horloge(*x)}<p class="lig"><i></i></p></div>' for x in FAH) + '</div>', 'exo')
 + boite(12, 196, 186, 34, ''.join(f'<div class="{"we" if i > 4 else ""}"><b>{kr(a)}</b><span>{b}</span></div>' for i, (a, b) in enumerate(JR)), 'jours')
 + boite(12, 238, 186, 43, f"<h2>Donner rendez-vous</h2><p class='ph2'>{kr('Nou pou kontré sanmdi, a névè, anba mawché-la.')}</p><p>« On doit se retrouver samedi, à neuf heures, au marché. » Changez le jour et l'heure, et la phrase est à vous.</p>", 'clair'))

# 12-13 lecture
TXT = ['Bonjou ! Non an mwen sé Nina. An ka rété Gozyé.', "Jòdila sé sanmdi. Ka fè cho, é syèl-la bèl. An k'ay Lapwent.", 'A névè, an ka bwè on kafé.', "Apwé, an k'ay anba mawché-la. An ka achté dé mango é on zannanna. Pri a yo sé senk éwo.", 'A midi, an ka manjé èvè on zanmi, Ludo. Nou ka manjé dé bokit mori.', 'Oswè, an las, mé an kontan.']
GLO = [('jòdila', "aujourd'hui"), ('ka fè cho', 'il fait chaud'), ('syèl-la bèl', 'le ciel est beau'), ("an k'ay", 'je vais'), ('apwé', 'ensuite'), ('mawché-la', 'le marché'), ('é', 'et'), ('èvè', 'avec'), ('mori', 'la morue'), ('oswè', 'le soir'), ('an las', 'je suis fatiguée'), ('mé an kontan', 'mais contente')]
VF = [('Nina habite au Gosier.', True), ('Il pleut ce matin.', False), ('Elle boit un café à neuf heures.', True), ('Elle achète trois ananas.', False), ('Les fruits coûtent cinq euros.', True), ('À midi, elle mange toute seule.', False)]
pages.append(rub('Votre première lecture', 'Sanmdi a Nina', h=112, corps=pp(NINA, 78, 102, .98) + pp(LUDO, 128, 102, .98, inv=True, geste='salut'), pos='50% 100%') + boite(12, 122, 116, 160, ''.join(f'<p>{kr(t)}</p>' for t in ['Sanmdi a Nina'][1:] + TXT), 'lect')
 + boite(136, 126, 62, 146, '<h2>Les mots nouveaux</h2><table class="voc">' + ''.join(f'<tr><td>{kr(a)}</td><td>{b}</td></tr>' for a, b in GLO) + '</table>', 'clair', 'font-size:12.8pt'))
kr('Sanmdi a Nina')
pages.append(bandeau(94, corps=sol(52, 86, 13, 2.4) + piece('tanbou', 52, 62, 46, '#C41627') + pp(ALBE, 150, 84, .95, inv=True, geste='salut'), pos='50% 60%')
 + boite(12, 104, 186, 74, '<h2><span class="cr">✎</span> Avez-vous tout compris ?</h2><table class="vf"><tr><th></th><th>vrai</th><th>faux</th></tr>' + ''.join(f'<tr><td>{i}. {q}</td><td><i></i></td><td><i></i></td></tr>' for i, (q, _) in enumerate(VF, 1)) + '</table>', 'exo')
 + boite(12, 188, 110, 93, '<h2><span class="cr">✎</span> Et votre samedi ?</h2><p>Reprenez les phrases de Nina et changez ce qu\'il faut.</p>' + ''.join(f'<p class="lig">{KR(a)} <i></i></p>' for a in ['Non an mwen sé', "An k'ay", 'An ka bwè', 'An ka achté', 'Oswè, an']), 'exo')
 + boite(130, 188, 68, 93, f"<h2>Le saviez-vous ?</h2><p>Cet instrument s'appelle {KR('ka')}. Il est au cœur du <b>gwoka</b> : des voix, des ka et des danses.</p><p style='margin:0'>En 2014, l'UNESCO l'a inscrit au patrimoine culturel immatériel de l'humanité. Et ses chants sont en kréyòl : une leçon à écouter.</p>", 'jaune'))

# 14-15 an tan lontan (sources : magazine/LIEUX.md)
from antan import double, reponses, en_place, marchande, pois, raies, tray, FRUITS
from personnages import madras
AVEC_LA = ['pannyé', 'chapo', 'lanp', 'pyébwa']
pages += double('Le marché de Pointe-à-Pitre', "Nina fait ses courses le samedi. Vers 1910, au même endroit, on faisait déjà comme elle.",
    [('marche-pointe-a-pitre-131', 107.5, 'Le marché de Pointe-à-Pitre, sous les arbres.')],
    f"<p>Cherchez dans la photo :</p><p>{KR('on chapo')}<br>un chapeau</p><p>{KR('on pannyé')}<br>un panier</p><p>{KR('on lanp')}<br>une lampe</p><p>{KR('on pyébwa')}<br>un arbre</p><p style='margin:0'>Et tout au fond, la fontaine.</p>",
    ('La vie en ce temps-là', "<p>Le toit du marché repose sur une charpente de métal, très moderne pour l'époque. Dessous et tout autour, on vend des bananes, des ignames, des balais en latanier.</p><p>Les marchandes appellent. On compare, on discute le prix, on se donne des nouvelles.</p><p style='margin:0'>Les étals sont pleins, mais les poches sont souvent vides. Beaucoup de familles sont pauvres : chaque sou compte.</p>"),
    ('rue_schoelcher', en_place(marchande('#754123', '#FFFDF5', pois('#FFFDF5'), madras(), FRUITS(), chale='#C41627'), 58, 37.5, .4) + en_place(marchande('#8A5230', '#7FA7B8', raies('#7FA7B8'), madras(1, '#F6E7C4'), FRUITS(), tablier='#FFFDF5', forme='ovale'), 130, 37.5, .4, True)),
    ('Venir de loin, à pied', "<p>Les marchandes arrivent de la campagne, le panier sur la tête et une main levée pour le tenir. Beaucoup marchent pieds nus.</p><p>Il faut vendre avant de rentrer : l'argent du jour fait vivre la maison.</p><p style='margin:0'><b>Aujourd'hui,</b> le marché et sa fontaine sont toujours là. Allez les voir, et saluez les marchandes en kréyòl.</p>"),
    ('marchande-de-legumes-162', 41, 72.3, 'Une marchande de légumes.'),
    ('Le petit mot passe derrière', '<p>Dites « le » ou « la », comme à la page 6 : ' + KR('mawché, mawché-la') + '.</p>' + reponses([('on ' + m, '') for m in AVEC_LA])),
    'Photos : cartes postales « La Guadeloupe illustrée », n° 131 (détail) et 162, vers 1910.', ' · '.join(f'{i}. {kr(m + "-la")}' for i, m in enumerate(AVEC_LA, 1)))

# 16 mots croisés
DEF = dict(MANGO='Nina en achète deux', KAFÉ='On le boit le matin', DLO="Elle coule du robinet", BOKIT='Du pain frit, bien garni', KRAB='Il marche de côté', KAZ='On y habite', PWASON='Il nage', TANBOU='On le frappe avec les mains', SANMDI='Le jour de ce numéro', MÈSI='Le mot qui fait toujours plaisir', SOLÈY='Il se couche le soir')
for w in DEF: kr(w.lower())
GX, PX_, LX, HX = croise(DEF); num = numeros(PX_); assert len(PX_) == len(DEF) == 11
sol_ = S('Page 5', num_l(b for _, b in CMD)) + S('Page 6', ' · '.join(s for *_, s in REG)) + S('Page 7', num_l(v for _, v, _, _ in TROU)) + S('Page 8', ' · '.join(f'{w} : {NB.index(w)+1}' for w in DEC) + '<br>' + ' · '.join(f'{n} : {NB[n-1]}' for n in ECR))
sol_ += S('Page 11', ' · '.join(heure(*x) for x in FAH)) + S('Page 13', num_l('vrai' if v else 'faux' for _, v in VF))
EC = min(9.6, 94 / LX, 92 / HX)
pages.append(rub('Mots croisés', 'Onze mots du numéro', f'Les accents comptent : {KR("è")} et <b class="kc">é</b> sont deux lettres différentes.')
 + boite(12, 62, 100, 106, svg(f'-.5 -.5 {LX*10+1} {HX*10+1}', grille_croisee(GX, num), f'width:{LX*EC:.1f}mm;height:{HX*EC:.1f}mm;margin:0 auto'), 'cx')
 + boite(118, 64, 80, 104, '<h3>Horizontalement</h3>' + definitions(DEF, PX_, num, 'h') + '<h3 style="margin-top:3mm">Verticalement</h3>' + definitions(DEF, PX_, num, 'v'), 'clair df dfp', 'font-size:12.4pt')
 + boite(12, 180, 186, 101, '<h2>Les solutions</h2><div class="solp"><div>' + sol_ + '</div><div><h3>Page 16, à l\'envers</h3>' + svg(f'-.5 -.5 {LX*10+1} {HX*10+1}', grille_croisee(GX, num, True), f'width:{min(54, 66*LX/HX):.1f}mm;height:{min(54, 66*LX/HX)*HX/LX:.1f}mm;transform:rotate(180deg)') + '</div></div>', 'jaune'))

# 17 la carte du numéro
carte_du_numero('soup', 'chassecroise', 3)
pages.append(rub('La carte du numéro', 'Soup, et la Victoire', h=106, pos='0% 60%')
 + carte_lue('soup', 136, 42, 50, ('force', 'scene', 'nom', 'jeu', 'etoiles'))
 + legende(120, [('Le nombre : 4', 'Ses quatre lettres.'), ('La scène', 'La place, le soir.'), ('Le mot', KR('soup') + ', la soupe'), ('Le jeu', 'Mo an plas.'), ('Trois étoiles', 'Rare.')], '10.6pt')
 + boite(12, 141, 122, 68, f"""<h2>Derrière la carte, un vrai lieu</h2><p>La place de la Victoire est au cœur de Pointe-à-Pitre, {KR('Lapwent')}, tout près du port. Son nom rappelle juillet 1794 : Victor Hugues y a battu les troupes anglaises.</p><p>Le joueur de ka assis, c'est <b>Vélo</b>, de son vrai nom Marcel Lollia, grand maître du ka. Il est né et mort dans cette ville, où une statue lui rend hommage.</p><p style="margin:0"><b>À voir sur place :</b> les maisons à balcon, comme sur la carte.</p>""", 'clair', 'font-size:12.4pt')
 + boite(140, 141, 58, 68, '<h2>Trois dates</h2>' + reperes_lieu([('1794', 'La victoire qui donne son nom à la place.'), ('1931', 'Naissance de Marcel Lollia, dit Vélo.'), ('2004', 'Sa statue est inaugurée.')], 'var(--acc)'), 'jaune')
 + boite(12, 217, 90, 40, f"""<h2>À retenir</h2><p style='margin:0'>{KR('An té ké vlé on bon soup.')}<br>Je voudrais une bonne soupe.</p><p style='margin:1.6mm 0 0'>{KR('Nou ka kontré Lapwent.')}<br>On se retrouve à Pointe-à-Pitre.</p>""", 'jaune', 'font-size:11.8pt;line-height:1.25')
 + boite(108, 217, 90, 40, "<h2>Où la gagner</h2><p style='margin:0'>Dans l'application, ouvrez l'onglet <b>Jé</b>, puis <b>Mo an plas</b>, niveau Difficile. Chaque mot trouvé devient une carte de votre carnet.</p>", 'clair', 'font-size:12pt')
 + boite(12, 265, 186, 16, "<h2>Une pause jeu, à deux</h2><p style='margin:0;font-size:11.8pt;line-height:1.2'>Chacun choisit un mot de la page 9, sans le dire. À trois, dites-les ensemble. Le plus long l'emporte.</p>", 'jaune'))

# 18 l'application : le nombre de touches est compté par clavier.js (docs/simulateur.html), à recompter si la phrase change
PHRASE = 'An té ké vlé dé mango, souplé'; assert PHRASE in PAN[2][1]
pages.append(promo('a1-n01', 'place_victoire_haut', 'Vous le parlez un peu ?<br>Écrivez-le.', 'Un clavier qui connaît les mots du kréyòl, et qui vous souffle la suite.',
    'Man Titin', svg('-16.5 -62 34 34', pp(TITIN, 0, 0, 1)), f'<p class="kr">{kr("Bonjou ! Ka ou vlé ?")}</p>', kr('An té ké vlé dé mango,') + ' <u>soup</u>',
    f'<p>Commandez vos mangues par message :</p><p>{KR(PHRASE + ".")}</p><ol><li>Tapez les premières lettres.</li><li>Touchez le mot dès qu\'il apparaît.</li><li>Comptez vos touches.</li></ol>', 18, PHRASE,
    '<p><b>Le mois prochain :</b> à table !</p><p>famibelle.github.io/KreyolKeyb</p>', pos='70% 100%'))

SUITE = [('', ''), ('', ''), ('ilet_gosier', 'Parler'), ('place_victoire', 'Lire'), ('', 'Commander'), ('les_saintes', 'Comprendre'), ('bouillante', 'Compléter'), ('soufriere', 'Compter'), ('', 'Chercher'), ('', 'Réviser'),
         ('grande_anse', 'Parler'), ('place_victoire', 'Lire'), ('fort_delgres', 'Écrire'), ('rue_schoelcher', 'Regarder'), ('', 'Compléter'), ('memorial_acte', 'Jouer'), ('place_victoire', 'Découvrir'), ('', '')]
ecrire(ICI, pages, 'Klavyé Kréyòl A1, n° 1', SUITE, numeros=range(1, 19))
