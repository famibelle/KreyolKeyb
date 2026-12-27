#!/usr/bin/env python3
"""Numéro 3 du magazine pour adultes débutants (A1), le carnaval : écrit index.html (18 pages A4).

    python3 magazine/fabriquer.py a1-n03

Tout texte en kréyòl passe par kr() : chaque mot doit exister dans le corpus, le dictionnaire ou les gloses.
Les solutions sortent des mêmes données que les exercices.
"""
import sys
from pathlib import Path
ICI = Path(__file__).resolve().parent
sys.path.insert(0, str(ICI.parent))
from adultes import *
import adultes
import jeux; jeux.brancher()
from kannaval import masque, loup, chapeau, pantin, branche_roucou, cosse, cabri, ka
from kannaval import ROUGE as R_, JAUNE as J_, BLEU as B_, VERT as V_, VIOLET as VI, BLANC as BL, ORANGE as OR, NOIR as N_
from antan import photo
from personnages import pose, plat, fil
from nature import terre
pages = []
adultes.CSS += '''
.etq{position:absolute;text-align:center;white-space:nowrap;font-size:10.4pt;line-height:1.2;background:#FFFDF5;padding:1.2mm 0 1.4mm;box-shadow:.4mm .7mm 0 rgba(16,32,42,.3)}.etq b{display:block;font-size:15pt}
.phr{display:flex;align-items:center;gap:7mm;margin:0 0 3mm}.phr p{margin:0;line-height:1.2}
.mel{display:grid;grid-template-columns:repeat(3,1fr);gap:5mm}.mel div{display:flex;align-items:center;gap:1.6mm;font-size:14pt}.mel i{flex:1;border-bottom:.35mm solid #3E2910;height:7mm}
.pastille{display:inline-block;width:8mm;height:8mm;border-radius:50%;border:.3mm solid #3E2910;flex:none}
.corps{position:absolute;font-size:10.6pt;line-height:1.12}.corps b{display:block;font-size:15pt}
.gras td{font-size:13pt}.serre .som{padding:.28mm 0}.serre .som>b{font-size:14pt}.serre .som strong{font-size:10.6pt}.serre .som div span{font-size:9.5pt}
.solp{font-size:9.8pt;line-height:1.18}.vserre .voc td{padding:.85mm 0}.vserre .vf td,.vserre .vf th{padding:.6mm}
.jgras{width:100%;border-collapse:collapse;font-size:12.6pt;line-height:1.22}.jgras td{padding:1.7mm 0;border-top:.25mm solid var(--fil);vertical-align:top}.jgras tr:first-child td{border:0}.jgras td:first-child{width:23mm;font:700 13pt/1.1 Lora;color:var(--acc)}
.rep4 p{display:flex;gap:4mm;align-items:center;margin:0 0 2.2mm;font-size:13.4pt}.rep4 i{width:9mm;height:9mm;border:.45mm solid #3E2910;flex:none}
'''
SUJETS.update({'Huit couleurs': ('crayon', '#E8A02E', 25), 'La couleur passe derrière': ('robe', '#C41627', 27), 'De la tête aux pieds': ('salut_main', '#E9B24A', 25), 'Coloriez le costume': ('chemise', '#F2B21E', 26), 'Onze mots du numéro': ('crayon', '#E8A02E', 25)})

# 1 couverture
pages.append(couverture(('#7A1526', '#FFE9B0', '#FFF6E0'), 'Niveau A1', 'Le magazine pour débuter en kréyòl guadeloupéen', 'N° 3 · Mensuel · Gratuit', 'Le carnaval', ['Huit couleurs, huit masques', 'Dire comment on est habillé', 'An tan lontan : la mascarade'], 'mascarade_haut', 74,
    f'<g transform="translate(3 4)" opacity=".34" filter="url(#uflou)"><ellipse cx="105" cy="204" rx="62" ry="58" fill="#10202A"/></g>' + masque(105, 206, 1.26, 90)).replace('height:297mm;object-fit:cover">', 'height:297mm;object-fit:cover;object-position:4% 50%">', 1))

# 2 édito et sommaire
SOM = [(3, 'Premiers mots', 'Huit couleurs'), (4, 'Une scène, six répliques', 'Quel chapeau ?'), (6, 'La règle du numéro', 'La couleur passe derrière'), (7, 'Le corps', 'De la tête aux pieds'), (8, 'À vos crayons', 'Coloriez le costume'),
       (9, 'La grande image', 'La loge du carnaval'), (11, 'An tan lontan', 'La mascarade de Basse-Terre'), (12, 'La plante du mois', 'Woukou, le roucou'), (13, "L'animal du mois", 'Kabrit, le cabri'),
       (14, 'La lecture', 'Le carnaval de Nina'), (16, 'Mémoire du pays', 'Le madras, un tissu qui parle'), (17, 'Mots croisés et solutions', 'Onze mots du numéro'), (18, 'La carte du numéro', 'Kannaval, à Basse-Terre'), (19, 'À ne pas rater', 'Le calendrier de février'), (20, 'Notre application', 'Le défi du mois')]
kr('An tan lontan'); kr('Kannaval'); kr('Woukou'); kr('Kabrit')
def coiffe(qui, x, y, k, dessus='', inv=False, geste='bas'):
    """Un personnage costumé : [dessus] se dessine dans son repère, sur sa tête."""
    return f'<g transform="translate({x} {y}) scale({-k if inv else k} {k})">{perso(qui, 0, 0, 1, geste=geste)}{dessus}</g>'
CH, LU = chapeau(R_), loup(3, -39.4, .3, J_)
pages.append('<div class="colonne">' + decor('mascarade', 'width:100%;height:100%;display:block', '100% 100%') + svg('0 0 70 297', coiffe(NINA, 35, 277, 1.05, CH), 'position:absolute;inset:0;width:70mm;height:297mm') + '</div>' + boite(76, 16, 122, 60, f'<div class="moien">{kr("Annou dansé !")}</div><p class="gd">« Dansons ! » Le ka approche, et la rue change de couleur. Ce mois-ci, vous vous habillez pour le carnaval : un chapeau, un masque, et les mots pour le dire. Avec huit couleurs, vous décrirez déjà tout ce qui passe.</p>')
 + boite(76, 72, 122, 154, ''.join(f'<div class="som"><b><span>{p}</span></b><div><strong>{t}</strong><span>{s}</span></div></div>' for p, t, s in SOM), 'serre')
 + boite(10, 18, 52, 98, "<h2>Vous saurez</h2><ul><li>nommer huit couleurs</li><li>choisir un vêtement</li><li>dire comment quelqu'un est habillé</li><li>nommer les parties du corps</li><li>demander qui est là</li></ul>", 'clair')
 + boite(10, 122, 52, 84, '<h2>Mode d\'emploi</h2><p><b class="kc">En rouge</b>, le kréyòl. Lisez-le toujours à voix haute.</p><p>Le crayon <span class="cr">✎</span> signale un exercice. Les solutions sont page 17.</p>', 'clair')
 + mentions(227, 56, SOURCES, 'Lora et Source Sans 3', 76, 122, 'oursclair'))

# 3 huit couleurs, huit masques
COUL = [('wouj', 'rouge', R_), ('jòn', 'jaune', J_), ('blé', 'bleu', B_), ('vè', 'vert', V_), ('oranj', 'orange', OR), ('vyolèt', 'violet', VI), ('nwè', 'noir', N_), ('blan', 'blanc', BL)]
C_ = {a: c for a, _, c in COUL}
MEL = [('wouj', 'jòn', 'oranj'), ('blé', 'jòn', 'vè'), ('wouj', 'blé', 'vyolèt')]
DEQ = [('Le soleil', 'jòn'), ('Le lait', 'blan'), ('Le café', 'nwè'), ('Le piment', 'wouj'), ("L'herbe", 'vè'), ('La mer', 'blé')]
past = lambda c: f'<span class="pastille" style="background:{C_[c]}"></span>'
corde = lambda y: f'<path d="M-2 {y}Q93 {y+9} 188 {y}" fill="none" stroke="#FFF6E0" stroke-width=".9"/>'
pages.append(rub('Premiers mots', 'Huit couleurs', "Huit masques sèchent sur leur corde. Lisez les étiquettes à voix haute, puis cachez-les, et recommencez.")
 + fenetre(12, 62, 186, 100, 'mascarade_tres_rare', corde(3) + corde(52) + ''.join(f'<path d="M{23.2+46.5*(i%4)} {6+49*(i//4)}v5" stroke="#FFF6E0" stroke-width=".7"/>' + loup(23.2 + 46.5*(i % 4), 16 + 49*(i // 4), .62, c, w=.9, bord='#FFF6E0' if a != 'blan' else '#10202A') for i, (a, _, c) in enumerate(COUL)), '50% 60%')
 + ''.join(f'<div class="etq" style="left:{12+7.7+46.5*(i%4):.1f}mm;top:{62+28+49*(i//4)}mm;width:31mm">{KR(a)}{b}</div>' for i, (a, b, _) in enumerate(COUL))
 + boite(12, 174, 90, 50, f'<h2>La phrase à retenir</h2><p class="ph" style="font-size:21pt">{kr("An enmé blé.")}</p><p style="margin:2mm 0 0">« J\'aime le bleu. » Pas besoin d\'article : le nom de la couleur suffit.</p>', 'jaune')
 + boite(108, 174, 90, 50, f'<h2>Trois mots en plus</h2><table class="voc"><tr><td>{kr("koulè")}</td><td>la couleur</td></tr><tr><td>{kr("gri")}</td><td>gris</td></tr><tr><td>{kr("tout koulè")}</td><td>de toutes les couleurs</td></tr></table>', 'clair')
 + boite(12, 236, 186, 45, '<h2><span class="cr">✎</span> Mélangez les peintures, puis dites la couleur des choses</h2><div class="mel" style="margin-bottom:2.6mm">' + ''.join(f'<div>{past(a)}+{past(b)}=<i></i></div>' for a, b, _ in MEL) + '</div><div class="mel">' + ''.join(f'<div style="font-size:12.6pt">{a}<i style="height:5mm"></i></div>' for a, _ in DEQ) + '</div>', 'exo', 'padding-top:5mm'))
for *_, c in MEL + DEQ: kr(c)

# 4-5 la scène : on s'habille chez Man Titin
PAN = [('g', NINA, 'Bonjou Titin ! An bizwen on chapo.', "Bonjour Titin ! J'ai besoin d'un chapeau."), ('d', TITIN, 'Ki koulè ou vlé ?', 'Quelle couleur veux-tu ?'),
       ('g', NINA, 'On chapo wouj, souplé !', "Un chapeau rouge, s'il te plaît !"), ('d', TITIN, 'Mi on bèl chapo wouj !', 'Voici un beau chapeau rouge !'),
       ('g', LUDO, 'É mwen ? Ès an bèl ?', 'Et moi ? Est-ce que je suis beau ?'), ('d', TITIN, 'Wi ! Tanbou-la ka rivé. Annou dansé !', 'Oui ! Le ka arrive. Dansons !')]
def etal(o=''):
    """La table de Man Titin : les tissus pliés, et ce qui se dit dans la case."""
    pile = ''.join(f'<path d="M{x} {51-j*3.1}h15v3.1h-15Z" fill="{c}" stroke="#10202A" stroke-width=".18" stroke-opacity=".4"/>' for x, cs in ((8, (B_, J_, V_)), (66, (OR, BL, VI))) for j, c in enumerate(cs))
    return '<path d="M-2 53H92V68H-2Z" fill="#10202A" opacity=".25"/>' + pile + bois('M-2 54H92V57H-2Z', '#C98F45') + bois('M-2 57H92V68H-2Z', '#A9713A') + o
chap = lambda x, y, k, c=R_: f'<g transform="translate({x} {y}) scale({k})"><g transform="translate(0 47)">{chapeau(c)}</g></g>'
def case(i):
    cote, qui, k, f = PAN[i]; autre = LUDO if i == 4 else NINA
    y = 57 if i < 5 else 63
    client = coiffe(LUDO, 19, y, .72, LU, geste='parler') if i == 4 else coiffe(NINA, 19, y, .72, CH if i in (3, 5) else '', geste={0: 'salut', 2: 'parler'}.get(i, 'bas'))
    titin = coiffe(TITIN, 71, y, .7, inv=True, geste='parler' if qui == TITIN else 'bas')
    sur = {0: chap(37, 54, .42, VI) + chap(54, 54, .42, V_), 1: chap(37, 54, .42, VI) + chap(54, 54, .42, V_), 2: chap(37, 54, .42) + chap(54, 54, .42, V_)}.get(i, chap(45, 54, .42, V_))
    if i == 5: client = coiffe(NINA, 14, y, .64, CH) + coiffe(LUDO, 37, y + 1, .64, LU); sur = ''
    return pan(i + 1, cote, kr(k), f, 'rue_schoelcher' if i < 5 else 'mascarade', client + titin + (etal(sur) if i < 5 else ''), (19, y, .72) if cote == 'g' else (71, y, .7), '0% 60%' if i < 5 else '30% 100%', {0: 23, 1: 21, 2: 23, 3: 21, 4: 22, 5: 27}[i])
pages.append(rub('Une scène, six répliques', 'Quel chapeau ?', "Lisez d'abord les bulles. La traduction est sous chaque image.", h=52, pos='50% 75%') + boite(12, 74, 186, 206, ''.join(case(i) for i in range(4)), 'pans'))
REP = [('Ki koulè ou vlé ?', 'C'), ('Ès ou ni on wòb blan ?', 'A'), ('Ki pri a chapo-la ?', 'D'), ('Ès an bèl ?', 'B')]
CHO = [('A', 'Awa, wòb-la blé.'), ('B', 'Wi, ou bèl toubonman !'), ('C', 'On chapo jòn, souplé.'), ('D', 'Dis éwo.')]
pages.append('<i data-titre="Quel chapeau ? La suite" hidden=""></i>' + boite(12, 16, 186, 104, ''.join(case(i) for i in (4, 5)), 'pans')
 + boite(12, 128, 90, 68, f"<h2>Sans verbe « être »</h2><p class='ph'>{kr('Ou bèl !')}</p><p style='margin:2mm 0 0'>« Tu es beau », « tu es belle » : le même mot pour tous. Dites qui, puis comment, et c'est fini. Vous l'aviez vu le mois dernier avec {KR('An fen')}.</p>", 'jaune')
 + boite(108, 128, 90, 68, "<h2>S'habiller</h2><table class=\"voc\">" + ''.join(f'<tr><td>{kr(a)}</td><td>{b}</td></tr>' for a, b in [('chapo', 'le chapeau'), ('wòb', 'la robe'), ('chimiz', 'la chemise'), ('pantalon', 'le pantalon'), ('soulyé', 'la chaussure'), ('linèt', 'les lunettes')]) + '</table>', 'clair vserre')
 + boite(12, 205, 186, 76, '<h2><span class="cr">✎</span> À chaque question sa réponse : écrivez la lettre</h2><div class="duo2 rep4"><div>' + ''.join(f'<p><i></i>{KR(q)}</p>' for q, _ in REP) + '</div><div>' + ''.join(f'<p style="min-height:9mm"><b>{l}</b>{KR(t)}</p>' for l, t in CHO) + '</div></div>', 'exo'))

# 6 la règle : la couleur passe derrière
def etiquettes(mots):
    """La phrase en étiquettes de papier : la couleur est peinte dans sa couleur, et vient en dernier."""
    o, x = '', 0
    for t, l in mots:
        c = C_.get(t); enc = '#10202A' if t in ('jòn', 'blan', 'oranj') else '#FFF8E6'
        o += f'<rect x="{x+.8}" y="3.4" width="{l}" height="15" fill="#10202A" opacity=".2"/><rect x="{x}" y="2.5" width="{l}" height="15" fill="{c or "#FFFDF5"}" stroke="#0E5C73" stroke-width=".6"/><text x="{x+l/2}" y="13" text-anchor="middle" font-size="8.4" font-weight="700" fill="{enc if c else "#0E5C73"}" style="font-family:Lora">{t}</text>'; x += l + 3
    kr(' '.join(t for t, _ in mots)); return svg(f'-1 0 {x} 20', o, f'width:{x}mm;height:20mm;flex:none')
LIGNES = [([('on', 15), ('chapo', 32), ('wouj', 27)], 'un chapeau rouge', 'La chose, puis sa couleur : comme en français.'), ([('on', 15), ('wòb', 24), ('vè', 18)], 'une robe verte', 'Pas de « e » en plus : la robe et le chapeau se traitent pareil.'), ([('dé', 15), ('soulyé', 34), ('nwè', 24)], 'deux chaussures noires', 'Pas de « s » non plus. Le mot ne bouge jamais.')]
HAB = [('un chapeau bleu', 'on chapo blé'), ('une chemise blanche', 'on chimiz blan'), ('une robe jaune', 'on wòb jòn'), ('deux chemises vertes', 'dé chimiz vè'), ('un pantalon noir', 'on pantalon nwè')]
pages.append(rub('La règle du numéro', 'La couleur passe derrière', 'Bleu, bleue, bleus, bleues : le français a quatre formes. Le kréyòl en a une.')
 + boite(12, 60, 186, 84, ''.join(f'<div class="phr">{etiquettes(a)}<p><b style="font-size:14.4pt">{b}</b><br>{c}</p></div>' for a, b, c in LIGNES), 'jaune')
 + boite(12, 152, 90, 58, f"<h2>Et devant ?</h2><p>Quelques petits mots passent avant la chose, eux.</p><p style='margin:0'>{KR('on bèl wòb')}, une belle robe<br>{KR('on gran wòb')}, une grande robe<br>{KR('on ti chapo')}, un petit chapeau</p>", 'clair')
 + boite(108, 152, 90, 58, f"<h2>Les deux ensemble</h2><p class='ph'>{kr('On bèl chapo wouj !')}</p><p style='margin:2mm 0 0'>Beau devant, rouge derrière. Et pour « il est rouge » : {KR('Chapo-la wouj.')} Toujours sans verbe.</p>", 'clair')
 + boite(12, 220, 122, 61, '<h2><span class="cr">✎</span> Habillez tout le monde, en kréyòl</h2>' + ''.join(f'<p class="lig" style="margin-bottom:1.4mm;min-height:7.6mm"><span style="width:47mm;white-space:nowrap">{i}. {a}</span><i></i></p>' for i, (a, _) in enumerate(HAB, 1)), 'exo')
 + boite(140, 220, 58, 61, f"<h2>Au bord de l'eau</h2><p>Quatre crabes, quatre fois la même règle :</p><p style='margin:0'><b class='kr'>{cite('Té ni krab a bab, krab blan, krab blé, krab tout koulè !')}</b></p><p style='margin:1.4mm 0 0;font-size:10.4pt;line-height:1.2'>Il y avait des crabes à barbe, des blancs, des bleus, de toutes les couleurs ! Corpus Potomitan.</p>", 'jaune', 'font-size:12pt;line-height:1.24'))
for _, s in HAB: kr(s)

# 7 le corps : le pantin et ses étiquettes
PX0, PY0, PK = 105, 146, .92      # le pantin, sur la page (mm)
PARTIES = [('tèt', 'la tête', 'g', 74, (-11, -39)), ('bra', 'le bras', 'g', 112, (-28, -9)), ('men', 'la main', 'g', 141, (-47, 18)), ('janm', 'la jambe', 'g', 176, (-13, 54)),
           ('zyé', "l'œil", 'd', 74, (6, -46.4)), ('bouch', 'la bouche', 'd', 98, (2, -35.6)), ('vant', 'le ventre', 'd', 141, (9, 10)), ('pyé', 'le pied', 'd', 190, (24, 75))]
CORPSV = [('chapo', 'tèt'), ('linèt', 'zyé'), ('soulyé', 'pyé'), ('pantalon', 'janm'), ('tanbou', 'men')]
def etiquette_corps(m, f, cote, y, cible):
    cx, cy = PX0 + cible[0]*PK, PY0 + cible[1]*PK; x = 20 if cote == 'g' else 152; w = 32 if cote == 'g' else 38; bout = x + w if cote == 'g' else x
    return (f'<path d="M{bout} {y+6.5}L{cx:.1f} {cy:.1f}" stroke="#FFFDF5" stroke-width="1.5"/><path d="M{bout} {y+6.5}L{cx:.1f} {cy:.1f}" stroke="#A81222" stroke-width=".6"/><circle cx="{cx:.1f}" cy="{cy:.1f}" r="1.2" fill="#A81222" stroke="#FFFDF5" stroke-width=".4"/>',
            f'<div class="etq" style="left:{x}mm;top:{y}mm;width:{w}mm">{KR(m)}{f}</div>')
ET = [etiquette_corps(*p) for p in PARTIES]
pages.append(rub('Le corps', 'De la tête aux pieds', "Autrefois, un pantin dominait la mascarade, au bout d'une perche : vous le verrez page 11. En voici un petit frère.", h=39)
 + fenetre(12, 64, 186, 158, 'rue_schoelcher', '<ellipse cx="93" cy="155.4" rx="34" ry="3" fill="#10202A" opacity=".3"/>', '20% 100%') + plein(pantin(PX0, PY0, PK, {}) + ''.join(a for a, _ in ET)) + ''.join(b for _, b in ET)
 + boite(12, 232, 86, 49, f"<h2>À qui est-ce ?</h2><p style='margin:0'>{KR('tèt an mwen')}, ma tête<br>{KR('tèt a-w')}, ta tête, votre tête<br>{KR('tèt a-y')}, sa tête</p><p style='margin:1.6mm 0 0'>Le propriétaire passe derrière, lui aussi.</p>", 'jaune')
 + boite(104, 232, 94, 49, '<h2><span class="cr">✎</span> Où cela se met-il ?</h2>' + ''.join(f'<p class="lig" style="margin:0;min-height:7.1mm;font-size:13pt"><span style="width:34mm">{i}. {KR(a)}</span><i></i></p>' for i, (a, _) in enumerate(CORPSV, 1)), 'exo', 'padding-top:5mm;padding-bottom:1.6mm'))
for _, s in CORPSV: kr(s)

# 8 à colorier
CONS = [('Chapo-la vyolèt.', 'chapeau', VI), ('Figi-la blan.', 'peau', BL), ('Chimiz-la vè.', 'chemise', V_), ('Pantalon-la jòn.', 'pantalon', J_), ('Soulyé-la wouj.', 'chaussure', R_)]
COLORIE = {k: c for _, k, c in CONS} | {'main': BL, 'ruban': BL, 'bouton': BL}
pages.append(rub('À vos crayons', 'Coloriez le costume', "Lisez chaque phrase, puis prenez le bon crayon. Le modèle est page 17, tout petit : ne trichez pas.")
 + boite(12, 64, 104, 146, svg('-54 -86 108 172', pantin(0, 0, 1), 'width:88mm;height:140mm;display:block;margin:0 auto'), '', 'background:#fff;border:.5mm solid var(--acc);display:flex;align-items:center')
 + boite(122, 64, 76, 84, '<h2><span class="cr">✎</span> Les consignes</h2>' + ''.join(f'<p style="font-size:16pt;margin:0 0 3.4mm;display:flex;gap:3mm"><b>{i}.</b>{KR(a)}</p>' for i, (a, _, _) in enumerate(CONS, 1)) + '<p style="margin:0">Le ruban du chapeau, les mains et les boutons restent blancs.</p>', 'exo')
 + boite(122, 156, 76, 54, f"<h2>Le mot nouveau</h2><p style='margin:0'>{KR('figi')}, c'est le visage, la figure.</p><p style='margin:2mm 0 0'>Et {KR('tèt')} ? C'est la tête entière, avec les cheveux, {KR('chivé')}.</p>", 'jaune')
 + boite(12, 219, 186, 62, "<h2><span class=\"cr\">✎</span> Et votre costume à vous ?</h2><p>Imaginez-le, et décrivez-le. Une couleur par ligne, toujours derrière.</p>" + ''.join(f'<p class="lig" style="margin-bottom:2mm">{KR(a)} <i></i></p>' for a in ('An ni on chapo', 'An ni on', 'Soulyé an mwen')), 'exo'))

# 9-10 la grande image, puis les réponses
def g_(d, k=1.0, x=0, y=0): return f'<g transform="translate({x} {y}) scale({k})">{d}</g>'
D_ = dict(
    chapo=g_(chapeau(R_), 2.7, -1, 160), pantalon=pose('M-28-46H28L34 48H8L0-16L-8 48H-34Z', B_) + pose('M-28-46H28L28.8-34H-28.8Z', '#8A5230') + fil('M0-34V-16', '#123F63', 1.4) + pose('M-5-44H5V-36H-5Z', J_),
    kolye='<path d="M-40-34Q-34 34 0 38Q34 34 40-34" fill="none" stroke="#8A5A34" stroke-width="2"/>' + ''.join(pose(f'M{x-r} {y}a{r} {r} 0 1 1 {2*r} 0a{r} {r} 0 1 1 {-2*r} 0Z', c) for x, y, r, c in ((-39.6, -24, 6, J_), (-36, -8, 6.6, R_), (-29.4, 8, 7.2, J_), (-19, 23, 8, R_), (19, 23, 8, R_), (29.4, 8, 7.2, J_), (36, -8, 6.6, R_), (39.6, -24, 6, J_), (0, 34, 11, V_))),
    zye=pose('M-50 4Q0-44 50 4Q0 44-50 4Z', '#FFFDF5') + '<circle cy="2" r="19.5" fill="#6B3D22"/><circle cy="2" r="9.4" fill="#17110E"/><circle cx="-6" cy="-5" r="4" fill="#fff"/>' + fil('M-50 4Q0-44 50 4M-42-7L-51-17M-24-19L-30-31M0-23V-37M24-19L30-31M42-7L51-17', '#2A1A12', 3.4),
    bouch=pose('M-48 0C-30-22-12-26 0-17C12-26 30-22 48 0C32 30-32 30-48 0Z', '#B5303A') + plat('M-40 0C-20-9 20-9 40 0C22 15-22 15-40 0Z', '#4A1218') + plat('M-32-3Q0-9 32-3Q0 6-32-3Z', '#FFFDF5') + fil('M-22 17Q0 23 22 17', '#E07A80', 2),
    tanbou=ka(0, 46, 2.7), kabrit=cabri(-6, 47, 1.75))
ICO = dict(wob=('robe', '#C41627'), chimiz=('chemise', J_), soulye=('chaussure', '#7A4A2C'), linet=('lunettes', '#17404F'), men=('salut_main', '#8E5532'))
CARTES = [('chapo', 'chapo', 'le chapeau', 'On chapo wouj, souplé.'), ('wob', 'wòb', 'la robe', 'I ni on wòb blé.'), ('chimiz', 'chimiz', 'la chemise', 'Chimiz-la jòn.'),
          ('pantalon', 'pantalon', 'le pantalon', 'Ki pri a pantalon-lasa ?'), ('soulye', 'soulyé', 'la chaussure', 'Ola soulyé an mwen ?'), ('linet', 'linèt', 'les lunettes', 'An ni on linèt nwè.'),
          ('kolye', 'kolyé', 'le collier', 'Mi on bèl kolyé !'), ('zye', 'zyé', "l'œil, les yeux", 'Zyé a-w bèl.'), ('bouch', 'bouch', 'la bouche', 'Bouch a-y wouj.'),
          ('men', 'men', 'la main', 'Ban-mwen men a-w.'), ('tanbou', 'tanbou', 'le ka', 'An enmé tanbou.'), ('kabrit', 'kabrit', 'le cabri', 'Kabrit-la nwè é blan.')]
from jeux import *
D = {n: D_.get(n) or piece(ICO[n][0], 0, 2, 90, ICO[n][1]) for n, *_ in CARTES}
COUCHES9 = ['<path d="M0 104H186V182H0Z" fill="#C98F45"/><path d="M0 104H186V108H0Z" fill="#8A5A34"/><path d="M-2 12Q93 24 188 12" fill="none" stroke="#FFF6E0" stroke-width="1.2"/>', ('chapo', 24, 44, 28, dict(ombre=False, l=34)), ('wob', 66, 58, 42, dict(ombre=False)), ('chimiz', 116, 54, 36, dict(ombre=False)), ('pantalon', 160, 56, 42, dict(ombre=False)),
    pp(NINA, 93, 146, 1.5, geste='salut'), fond(134, '#B07A3E'), etagere(134), ('linet', 20, 131, 14, dict(l=28)), pose('M133 131C133 119 145 119 146 104H158C159 119 171 119 171 131Z', '#4A2A3A'), ('kolye', 152, 126, 21, dict(ombre=False, dx=30)), ('soulye', 40, 176, 21), ('tanbou', 96, 177, 28), ('kabrit', 150, 177, 30)]
pages.append(grande_image('La grande image : la loge du carnaval', CARTES, D, 9, 'mascarade', COUCHES9, points={'zye': (128, 80, 101, 89), 'bouch': (128, 104, 103, 99), 'men': (30, 98, 40, 104)}, pos='30% 0%', haut=76))
pages.append(verifier(CARTES, D, 9, f"""L'un nomme un vêtement et une couleur : {KR('chapo wouj')}. L'autre le cherche autour de lui, ou dans la page."""))

# 11 an tan lontan. Le fond vient du livre de Medhi, p. 140 et 141 (magazine/LIEUX.md) : les faits, redits avec nos mots.
CHER = [('Un ka, tout à gauche', 'on tanbou'), ("Un chapeau d'homme, au milieu", 'on chapo'), ('Une robe blanche', 'on wòb blan')]
pages.append(rub('An tan lontan', 'La mascarade de Basse-Terre', "Ils posent un instant, puis la musique reprend. Le carnaval d'autrefois tient dans cette rue.")
 + photo('mascarade-basse-terre', 12, 62, 122, 96.3, 'Basse-Terre, la mascarade. Carte postale ancienne, détail.')
 + boite(140, 66, 58, 92, f"""<h2>Regardez bien</h2><p>Au-dessus des têtes, un <b>pantin</b> plus haut que tout le monde. L'homme en blanc le tient au bout d'une perche.</p><p>Comptez les visages cachés. Un masque de tissu, un masque peint, une capuche…</p><p style="margin:0">Et à droite, qui regarde sans masque ?</p>""", 'jaune', 'font-size:12.6pt;line-height:1.26')
 + boite(12, 174, 90, 62, """<h2>La vie en ce temps-là</h2><p>Il y a le carnaval des riches, et celui des pauvres. Les uns regardent du balcon, les autres se serrent sur les trottoirs.</p><p style="margin:0">Dans la rue, on saute, on danse, on crie. Derrière un masque, personne ne vous reconnaît : pour quelques jours, chacun ose. Et Vaval est déjà le roi.</p>""", 'clair', 'font-size:12.4pt;line-height:1.26')
 + boite(108, 174, 90, 62, f"""<h2>Que racontent les masques ?</h2><p><b class="kr">{kr('mas a woukou')}</b> : la peau peinte en rouge, pour les premiers habitants de l'île.</p><p><b>gwo siwo</b> : la peau noircie avec un mélange de mélasse, pour les Africains mis en esclavage.</p><p style="margin:0"><b class="kr">{kr('mas a fwèt')}</b> : le fouet qui claque, pour montrer sa force.</p>""", 'clair', 'font-size:12.4pt;line-height:1.26')
 + boite(12, 244, 186, 33, '<h2><span class="cr">✎</span> Trouvez-les sur la photo, et nommez-les en kréyòl</h2>' + ''.join(f'<p class="lig" style="margin:0;min-height:6.6mm;font-size:12.6pt"><span style="width:66mm">{i}. {a}</span><i></i></p>' for i, (a, _) in enumerate(CHER, 1)), 'exo', 'padding-top:5mm;padding-bottom:1.6mm')
 + '<div class="b" style="left:12mm;top:281mm;width:122mm;font-size:7.6pt;line-height:1.25;color:#4A4234">Photo : carte postale « Guadeloupe, Basse-Terre, Mascarade ». D\'après « Scènes des Antilles antan lontan », HC Éditions, 2009, pages 140 et 141.</div>')
for _, s in CHER: kr(s)

# 12 la plante du mois. Chaque fait a sa source dans LIEUX.md.
WOU = [('woukou', 'le roucou'), ('grenn', 'la graine'), ('fèy', 'la feuille'), ('pyé-bwa', "l'arbre"), ('wouj', 'rouge'), ('lwil', "l'huile"), ('pwason', 'le poisson')]
WEX = [('la graine', 'grenn'), ("l'arbre", 'pyé-bwa'), ('la feuille', 'fèy'), ('rouge', 'wouj')]
pages.append(rub('La plante du mois', 'Woukou, le roucou', "Ouvrez la cosse : le rouge est dedans. On s'en peint la peau, on en colore la cuisine.", h=44, pos='50% 55%')
 + fenetre(12, 66, 186, 66, 'mamelles', '<path d="M0 0H186V66H0Z" fill="#FFF6E0" opacity=".34"/>' + branche_roucou(62, 38, 1.22) + f'<g transform="translate(142 55)">{cosse(41, ouverte=True)}</g>', '50% 40%')
 + f'<div class="etq" style="left:44mm;top:122mm;width:50mm">{KR("woukou")}le roucou, ses cosses et ses feuilles</div>'.replace('width:50mm', 'width:66mm') + f'<div class="etq" style="left:166mm;top:104mm;width:28mm">{KR("grenn-la")}les graines</div>'.replace('les graines', 'la graine')
 + boite(12, 144, 108, 60, """<h2>Le rouge des premiers habitants</h2><p>La cosse a la forme d'un cœur, avec des poils souples. Mûre, elle s'ouvre toute seule sur des dizaines de graines enrobées de cire rouge.</p><p>Au XVIIe siècle, le père Breton voit les Kalinagos écraser le roucou sur des pierres plates. Au carnaval, des groupes s'en couvrent encore la peau, en leur mémoire.</p><p style="margin:0">En cuisine, on chauffe les graines dans l'huile : c'est elle qui dore le court-bouillon de poisson.</p>""", 'clair', 'font-size:12.4pt;line-height:1.26')
 + boite(126, 144, 72, 60, '<h2>Les mots du roucou</h2><table class="voc">' + ''.join(f'<tr><td>{kr(a)}</td><td>{b}</td></tr>' for a, b in WOU) + '</table>', 'jaune vserre', 'font-size:11.6pt')
 + boite(12, 212, 186, 31, """<h2>La date du mois</h2><p style="margin:0"><b style="font:700 15pt/1.1 Lora;color:var(--acc)">10 février 2027.</b> C'est le mercredi des Cendres. On s'habille en noir et blanc, car le roi est mort : Vaval, le grand mannequin du carnaval, est brûlé le soir, sur la place ou sur la plage. Tout le monde le pleure, et personne n'est vraiment triste.</p>""", 'clair', 'font-size:12.4pt;line-height:1.26')
 + boite(12, 250, 186, 31, '<h2><span class="cr">✎</span> Cachez la liste, et retrouvez les mots</h2><div class="duo2">' + ''.join(f'<p class="lig"><span style="width:30mm">{i}. {a}</span><i></i></p>' for i, (a, _) in enumerate(WEX, 1)) + '</div>', 'exo'))
for _, s in WEX: kr(s)

# 13 l'animal du mois. Pas d'yeux sur l'animal (règle du propriétaire).
KAB = [('kabrit', 'le cabri'), ('kòn', 'la corne'), ('pyé', 'le pied, la patte'), ('zèb', "l'herbe"), ('mouton', 'le mouton'), ('tanbou', 'le ka'), ('mizik', 'la musique')]
KVF = [('Le cabri créole est une grande chèvre.', False), ('Il supporte bien la chaleur.', True), ('Sa peau sert à faire des ka.', True), ('Akiyo est le nom du roi du carnaval.', False)]
pages.append(rub("L'animal du mois", 'Kabrit, le cabri', "Vous l'entendez au carnaval sans le voir : la voix du ka, c'est sa peau.", h=44, pos='50% 70%')
 + fenetre(12, 66, 186, 66, 'desirade', '<path d="M-2 50Q40 45 93 48T188 46V68H-2Z" fill="#10202A" opacity=".2"/><path d="M-2 51Q40 46 93 49T188 47V68H-2Z" fill="#8FA04A"/>' + ''.join(f'<path d="M{x} {y}q-1-4-2.6-5.6M{x} {y}q0-4 .4-6.6M{x} {y}q1.2-3.4 3-4.8" stroke="#5F7A2C" stroke-width=".8" fill="none" stroke-linecap="round"/>' for x, y in ((12, 58), (32, 62), (92, 63), (104, 57), (178, 59))) + '<ellipse cx="60" cy="60" rx="27" ry="2.2" fill="#10202A" opacity=".25"/>' + cabri(62, 60, .84) + '<ellipse cx="140" cy="60.4" rx="17" ry="2.2" fill="#10202A" opacity=".25"/>' + ka(140, 60, 1.08), '50% 60%')
 + f'<div class="etq" style="left:20mm;top:70mm;width:30mm">{KR("kabrit")}le cabri</div>' + f'<div class="etq" style="left:166mm;top:112mm;width:28mm">{KR("tanbou")}le ka</div>'
 + boite(12, 142, 108, 64, """<h2>Petit, et solide</h2><p>Le cabri créole descend de chèvres d'Afrique et d'Europe. Il est petit, il supporte la chaleur, et il résiste mieux que d'autres aux parasites.</p><p>Au carnaval, il donne son nom à des groupes entiers : les <b>groupes à po</b>, les « groupes à peau ». Leurs ka sont tendus de peau, de cabri surtout, parfois de mouton ou de vache.</p><p style="margin:0">Le premier, <b>Akiyo</b>, est né en 1979 du côté de Pointe-à-Pitre.</p>""", 'clair', 'font-size:12.4pt;line-height:1.26')
 + boite(126, 142, 72, 64, '<h2>Les mots du cabri</h2><table class="voc">' + ''.join(f'<tr><td>{kr(a)}</td><td>{b}</td></tr>' for a, b in KAB) + '</table>', 'jaune vserre', 'font-size:11.6pt')
 + boite(12, 211, 186, 28, f"""<h2>Le proverbe</h2><p style="margin:0"><b class="kr" style="font-size:16pt">{cite('Zafè kabrit pa zafè mouton.')}</b><br>Les affaires du cabri ne sont pas celles du mouton : que chacun s'occupe des siennes.</p>""", 'jaune')
 + boite(12, 244, 186, 37, '<h2><span class="cr">✎</span> Vrai ou faux ?</h2><table class="vf" style="font-size:11.6pt"><tr><th></th><th>vrai</th><th>faux</th></tr>' + ''.join(f'<tr><td>{i}. {q}</td><td><i></i></td><td><i></i></td></tr>' for i, (q, _) in enumerate(KVF, 1)) + '</table>', 'exo vserre'))

# 14-15 lecture
TXT = ['Jòdila sé Mawdigra. Nina ni on chapo wouj. Ludo ni on linèt jòn.', 'Adan lari-la, ni onlo moun. Tanbou-la ka rivé. Yo ka dansé, yo ka chanté.', 'Nina ka mandé : « Ola Albè ? » Ludo ka réponn : « An pa sav ! »', 'On moun ka rivé. Figi a-y blan, chimiz a-y blé. I ka dansé toubonman !', 'Nina ka mandé : « Kimoun ou yé ? »', 'Moun-la ka ri : « Sé mwen, Albè ! »']
GLO = [('Mawdigra', 'mardi gras'), ('lari-la', 'la rue'), ('ni', 'avoir, il y a'), ('onlo moun', 'beaucoup de monde'), ('rivé', 'arriver'), ('dansé', 'danser'), ('chanté', 'chanter'), ('ola', 'où'), ('an pa sav', 'je ne sais pas'), ('figi', 'le visage'), ('kimoun', 'qui'), ('ri', 'rire')]
VF = [("L'histoire se passe le mardi gras.", True), ('Nina a un chapeau bleu.', False), ('Il y a beaucoup de monde dans la rue.', True), ('Ludo sait où est Albè.', False), ('Albè porte une chemise bleue.', True), ('Nina reconnaît Albè tout de suite.', False)]
FACE = pose('M-6.8-44C-7.4-34-4-27.4 1.6-27.2C7-27.4 9-34 8.6-44C6-49.4-4-49.2-6.8-44Z', BL) + plat('M-3.6-40.4Q-.8-42.8 2-40.2Q-.8-38-3.6-40.4Z M4.2-40.2Q6-42.4 7.6-40.4Q6-38.2 4.2-40.2Z', '#17110E') + plat('M-1.6-32.6Q2.4-31 6-32.8Q4.6-29.6 2.2-29.6T-1.6-32.6Z', R_) + plat('M3.4-39L5-34.6H2.4Z', J_)
pages.append(rub('La lecture', 'Kannaval a Nina', h=112, corps=coiffe(NINA, 42, 104, .92, CH) + coiffe(LUDO, 82, 104, .92, LU) + coiffe(ALBE, 146, 104, .96, FACE, inv=True, geste='salut'), pos='50% 100%') + boite(12, 122, 116, 160, ''.join(f'<p style="margin-bottom:4.4mm;font-size:18pt">{kr(t)}</p>' for t in TXT), 'lect')
 + boite(136, 126, 62, 146, '<h2>Les mots nouveaux</h2><table class="voc">' + ''.join(f'<tr><td>{kr(a)}</td><td>{b}</td></tr>' for a, b in GLO) + '</table>', 'clair', 'font-size:12.8pt'))
kr('Kannaval a Nina')
JOURS = [('7 février', 'Dimanche gras : les reines défilent, et Vaval paraît.'), ('8 février', 'Lundi gras : les mariages pour rire, des couples très mal assortis.'), ('9 février', 'Mardi gras : le jour des diables rouges.'), ('10 février', 'Mercredi des Cendres : le noir et blanc.')]
pages.append(bandeau(94, corps='<path d="M-2 14Q105 40 212 14" fill="none" stroke="#FFF6E0" stroke-width=".9"/>' + ''.join(loup(20 + 28.4*i, 29.5 - 11.6*((i-3)/3.6)**2, .36, c, w=.8, bord='#FFF6E0') for i, c in enumerate((R_, J_, V_, B_, OR, VI, R_))) + ka(52, 92, 1.1) + ka(105, 94, 1.3, B_) + ka(158, 92, 1.1, V_), pos='50% 60%')
 + boite(12, 104, 186, 74, '<h2><span class="cr">✎</span> Avez-vous tout compris ?</h2><table class="vf"><tr><th></th><th>vrai</th><th>faux</th></tr>' + ''.join(f'<tr><td>{i}. {q}</td><td><i></i></td><td><i></i></td></tr>' for i, (q, _) in enumerate(VF, 1)) + '</table>', 'exo')
 + boite(12, 188, 88, 93, '<h2><span class="cr">✎</span> Et vous, au carnaval ?</h2><p>Terminez ces phrases. Il n\'y a pas de mauvaise réponse.</p>' + ''.join(f'<p class="lig">{KR(a)} <i></i></p>' for a in ['An enmé koulè', 'An pa enmé', 'An ka mété on', 'An ka dansé èvè']), 'exo')
 + boite(106, 188, 92, 93, '<h2>Les quatre grands jours de 2027</h2><table class="jgras">' + ''.join(f'<tr><td>{a}</td><td>{b}</td></tr>' for a, b in JOURS) + '</table><p style="margin:2mm 0 0;font-size:10.8pt;line-height:1.2">Les heures et les rues changent d\'une ville à l\'autre : demandez le programme près de chez vous.</p>', 'jaune'))

# 14 (encart) et 16 : le crabe violoniste, et le madras. Sources dans LIEUX.md.
import memoire; memoire.brancher()
from memoire import etoffe, rouleau, violoniste
pages[13] += memoire.saviez(12, 242, 116, 40, 38, '#CFE3D2', '<path d="M-2 28Q18 25 40 28V42H-2Z" fill="#8C7355"/><path d="M8 28V8M8 14Q2 18 1 28M8 14Q15 18 16 28" stroke="#5C4430" stroke-width="1.3" fill="none"/>' + violoniste(18, 35, .8),
    f'<p>Dans la mangrove, le <b>crabe violoniste</b> danse. Le mâle agite sa grosse pince pour plaire à une femelle.</p><p style="margin:0">{KR("Gadé krab-la ka dansé !")}<br>Regardez le crabe danser !</p>', '12pt')
MAD = [('un foulard jaune', 'jòn', 'on mouchwa jòn'), ('un beau foulard rouge', 'wouj', 'on bèl mouchwa wouj'), ('deux foulards verts', 'vè', 'dé mouchwa vè')]
for *_, r in MAD: kr(r)
pages.append(memoire.page('Le madras, un tissu qui parle', "Nina en porte un sur la couverture, Man Titin tous les jours. D'où viennent ces carreaux ?",
    ('rue_schoelcher', '<path d="M-2 14Q95 21 190 12" fill="none" stroke="#FFF6E0" stroke-width=".9"/>' + etoffe(8, 16.4, 30, 38, 1.3) + etoffe(44, 18, 30, 40, 1.05, '#E8D3C0') + etoffe(80, 18.2, 30, 38, 1.5, '#7FA7B8')
        + bois('M-4 64H190V82H-4Z', '#A9713A') + rouleau(20, 61, 34, .8) + rouleau(64, 61, 34, .7, '#E8D3C0') + pp(TITIN, 150, 76, .9, geste='parler')),
    [('madras', 'le madras', 62, 131, 34), ('mouchwa', 'le foulard', 123, 100, 28)],
    ('Un tissu qui a voyagé', "<p>Ce coton à carreaux vient du sud de l'Inde. Il porte le nom d'une ville : Madras, aujourd'hui Chennai. Des marchands l'ont apporté aux Antilles.</p><p>Au temps de l'esclavage, des femmes le nouent sur leur tête. Peu à peu, elles en font une parure, avec ses plis et ses pointes.</p><p style='margin:0'>Aujourd'hui, il sort les jours de fête. Il dit : voilà d'où nous venons.</p>"),
    [('madras', 'le madras'), ('mouchwa', 'le foulard'), ('twèl', 'la toile'), ('koulè', 'la couleur'), ('tèt', 'la tête'), ('maré', 'nouer, attacher'), ('fanm', 'la femme')],
    ('On raconte que…', "<p>Les pointes de la coiffe donnaient des nouvelles du cœur. <b>Une :</b> il est libre. <b>Deux :</b> il est pris, mais on peut essayer. <b>Trois :</b> il est pris pour de bon.</p><p style='margin:0'>C'est une tradition : chaque famille a sa version.</p>"),
    ('La couleur passe derrière', ''.join(f'<p class="lig" style="margin:0;font-size:12pt;min-height:9.6mm;flex-wrap:nowrap"><span style="width:auto;white-space:nowrap">{i}. {a}</span><i></i></p>' for i, (a, _, _) in enumerate(MAD, 1)) + f'<p style="margin:1.6mm 0 0;font-size:10.8pt">{KR("bèl")}, lui, passe devant : voyez page 6.</p>'),
    ' '.join(f'{i}. {r}.' for i, (*_, r) in enumerate(MAD, 1)), cadrage='50% 40%'))

# 17 mots croisés
DEF = dict(KANNAVAL='Il finit quand Vaval brûle', CHAPO='Sur la tête de Nina', PANTALON='Il cache les deux jambes', CHIMIZ='Elle a des boutons', SOULYÉ='Une à chaque pied', WOUJ='La couleur du roucou', BLAN='La couleur du lait', TANBOU='Sa voix fait danser', KABRIT='Il a des cornes et une barbe', BOUCH='Elle parle, elle chante', KOULÈ='Page 3, il y en a huit')
for w in DEF: kr(w.lower())
GX, PX_, LX, HX = croise(DEF); num = numeros(PX_); assert len(PX_) == len(DEF) == 11, len(PX_)
OUI = lambda l: num_l('vrai' if v else 'faux' for _, v in l)
sol_ = S('Page 3', ' · '.join(c for *_, c in MEL) + ' ; ' + ' · '.join(c for _, c in DEQ)) + S('Page 5', num_l(l for _, l in REP)) + S('Page 6', num_l(s for _, s in HAB)) + S('Page 7', num_l(s for _, s in CORPSV)) + S('Page 11', num_l(s for _, s in CHER)) + S('Page 12', num_l(s for _, s in WEX)) + S('Page 13', OUI(KVF)) + S('Page 15', OUI(VF))
EC = min(9.6, 94 / LX, 92 / HX); L2 = min(46, 44*LX/HX)
pages.append(rub('Mots croisés', 'Onze mots du numéro', f'Deux mots portent un accent : {KR("é")} comme dans « été », {KR("è")} comme dans « mère ».')
 + boite(12, 62, 100, 106, svg(f'-.5 -.5 {LX*10+1} {HX*10+1}', grille_croisee(GX, num), f'width:{LX*EC:.1f}mm;height:{HX*EC:.1f}mm;margin:0 auto'), 'cx')
 + boite(118, 64, 80, 104, '<h3>Horizontalement</h3>' + definitions(DEF, PX_, num, 'h') + '<h3 style="margin-top:3mm">Verticalement</h3>' + definitions(DEF, PX_, num, 'v'), 'clair df dfp', 'font-size:12.4pt')
 + boite(12, 176, 186, 105, '<h2>Les solutions</h2><div class="solp"><div>' + sol_ + '</div><div><h3>Page 17, à l\'envers</h3>' + svg(f'-.5 -.5 {LX*10+1} {HX*10+1}', grille_croisee(GX, num, True), f'width:{L2:.1f}mm;height:{L2*HX/LX:.1f}mm;transform:rotate(180deg)') + '<h3 style="margin-top:3mm">Page 8</h3>' + svg('-52 -82 104 166', pantin(0, 0, 1, COLORIE), 'width:25mm;height:40mm;display:block;margin:0 auto') + '</div></div>', 'jaune'))

# 18 la carte du numéro : commune, choisie parce qu'elle montre la mascarade de la page 11
carte_du_numero('kannaval', 'chassecroise', 1, commune=True)
pages.append(rub('La carte du numéro', 'Kannaval, à Basse-Terre', h=106, pos='0% 100%')
 + carte_lue('kannaval', 136, 42, 50, ('force', 'scene', 'nom', 'jeu', 'etoiles'))
 + legende(120, [('Le nombre : 8', 'Ses huit lettres.'), ('La scène', 'La mascarade.'), ('Le mot', KR('kannaval')), ('Le jeu', 'Mo an plas.'), ('Une étoile', 'Facile à trouver.')], '10.6pt')
 + boite(12, 141, 122, 68, """<h2>La carte postale devient une carte</h2><p>Reconnaissez-vous la rue ? C'est la mascarade de la page 11, redessinée en papier découpé : le ka, les bonnets pointus, les maisons à balcons de Basse-Terre.</p><p>Le géant n'est pas un géant. C'est un <b>Moko-Jombi</b>, un danseur monté sur des échasses : lui aussi vient du carnaval d'autrefois.</p><p style="margin:0">Autour de la carte, le papier jauni et le cachet de la poste annoncent la série « An tan lontan ».</p>""", 'clair', 'font-size:12.4pt')
 + boite(140, 141, 58, 68, '<h2>Le carnaval, à po</h2>' + reperes_lieu([('1979', 'Akiyo, le premier groupe à po, vers Pointe-à-Pitre.'), ('1988', 'Voukoum naît à Basse-Terre, après avoir brûlé Vaval.')], 'var(--acc)') + "<p style='margin:0;font-size:11.4pt;line-height:1.2'><b>Voukoum</b> veut dire tumulte, vacarme.</p>", 'jaune')
 + boite(12, 217, 90, 40, f"""<h2>À retenir</h2><p style='margin:0'>{KR('An enmé kannaval !')}<br>J'aime le carnaval !</p><p style='margin:1.6mm 0 0'>{KR('Annou gadé kannaval-la.')}<br>Allons regarder le carnaval.</p>""", 'jaune', 'font-size:11.8pt;line-height:1.25')
 + boite(108, 217, 90, 40, "<h2>Où la gagner</h2><p style='margin:0'>Dans l'application, ouvrez l'onglet <b>Jé</b>, puis <b>Mo an plas</b>, niveau Facile. C'est une carte commune : une bonne première carte pour votre carnet.</p>", 'clair', 'font-size:12pt')
 + boite(12, 265, 186, 16, f"<h2>Une pause jeu, à deux</h2><p style='margin:0;font-size:11.8pt;line-height:1.2'>Pensez à quelqu'un que vous voyez tous les deux. L'autre demande {KR('Ki koulè chimiz a-y ?')} et devine de qui vous parlez.</p>", 'jaune'))

# 19 le calendrier, 20 l'application : le nombre de touches est compté par clavier.js (docs/simulateur.html), à recompter si la phrase change
PHRASE = 'On chapo wouj, souplé !'; assert PHRASE == PAN[2][2]
import agenda; agenda.brancher()
pages.append(agenda.page('a1-n03'))
pages.append(promo('a1-n03', 'mascarade_haut', 'Votre costume ?<br>Écrivez-le.', 'Le clavier connaît les habits et les couleurs, et vous souffle la suite.',
    'Man Titin', svg('-16.5 -62 34 34', pp(TITIN, 0, 0, 1)), f'<p class="kr">{kr("Ki koulè ou vlé ?")}</p>', kr('On chapo') + ' <u>wou</u>',
    f'<p>Man Titin prépare votre costume. Répondez-lui :</p><p>{KR(PHRASE)}</p><ol><li>Tapez les premières lettres.</li><li>Touchez le mot dès qu\'il apparaît.</li><li>Recommencez avec votre couleur.</li></ol>', 17, PHRASE,
    '<p><b>Le mois prochain :</b> le cacao</p><p>famibelle.github.io/KreyolKeyb</p>', pos='30% 100%'))

SUITE = [('', ''), ('', ''), ('mascarade', 'Nommer'), ('rue_schoelcher', 'Lire'), ('', 'Répondre'), ('tambours', 'Comprendre'), ('place_victoire', 'Montrer'), ('fontaine_marche', 'Colorier'), ('', 'Chercher'), ('', 'Réviser'),
         ('mascarade', 'Regarder'), ('mamelles', 'Planter'), ('desirade', 'Observer'), ('mascarade', 'Lire'), ('mascarade', 'Écrire'), ('tambours', 'Jouer'), ('mascarade', 'Découvrir'), ('', 'Sortir'), ('', '')]
SUITE.insert(15, ('marche_trois_rivieres', 'Se souvenir'))
ecrire(ICI, pages, 'Klavyé Kréyòl A1, n° 3', SUITE, numeros=range(1, 21))
