#!/usr/bin/env python3
"""Numéro 4 du magazine pour adultes débutants (A1), le cacao : écrit index.html (18 pages A4).

    python3 magazine/fabriquer.py a1-n04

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
from kako import *
from kako import _g
from antan import photo
from nature import herbe
pages = []
adultes.CSS += '''
.etq{position:absolute;text-align:center;white-space:nowrap;font-size:10.4pt;line-height:1.2;background:#FFFDF5;padding:1.2mm 0 1.4mm;box-shadow:.4mm .7mm 0 rgba(16,32,42,.3)}.etq b{display:block;font-size:15pt}
.gras td{font-size:13pt}.serre .som{padding:.28mm 0}.serre .som>b{font-size:14pt}.serre .som strong{font-size:10.6pt}.serre .som div span{font-size:9.5pt}
.glos .voc td+td{padding-left:2.4mm}.solp{font-size:9.8pt;line-height:1.18}.vserre .voc td{padding:.85mm 0}.vserre .vf td,.vserre .vf th{padding:.6mm}
.rep4 p{display:flex;gap:4mm;align-items:center;margin:0 0 2.2mm;font-size:13.4pt}.rep4 i{width:9mm;height:9mm;border:.45mm solid #3E2910;flex:none}
.et{position:absolute;box-sizing:border-box;background:#FFFDF5;box-shadow:.4mm .8mm 1mm rgba(16,32,42,.3);padding:2.4mm 3mm;text-align:center;line-height:1.2}.et svg{display:block;width:100%;height:30mm;background:var(--or)}.et .kr{display:block;font-size:15pt;margin-top:1.8mm;line-height:1.15}.et small{font-size:11.4pt;color:#4A4234}
.et>i{position:absolute;left:-1.6mm;top:-1.6mm;width:10mm;height:10mm;line-height:9.6mm;background:var(--acc);color:#fff;font:700 16pt/9.6mm Lora;z-index:2}
.ordre p{display:flex;gap:3.6mm;align-items:center;margin:0 0 1.5mm;font-size:13.6pt;line-height:1.15}.ordre i{width:8mm;height:8mm;border:.45mm solid #3E2910;flex:none}
.tb3{width:100%;border-collapse:collapse;font-size:14pt}.tb3 th{text-align:left;background:var(--acc);color:#FFF8E6;padding:1.3mm 3mm;font:700 13pt/1.2 Lora}.tb3 td{padding:1.7mm 3mm;border-bottom:.25mm solid var(--fil);line-height:1.18}.tb3 small{display:block;font-size:11.2pt;color:#4A4234}
'''
SUJETS.update({"Sur la table de Man Titin": ('soup', '#C41627', 27), 'Un verbe seul commande': ('bulle', '#C41627', 25), 'La recette, dans le bon ordre': ('kannari', '#5A4A42', 27), 'Un peu, assez, trop': ('kuiye', '#C9853A', 27), 'Onze mots du numéro': ('crayon', '#E8A02E', 25)})
def coiffe(qui, x, y, k, inv=False, geste='bas'): return f'<g transform="translate({x} {y}) scale({-k if inv else k} {k})">{perso(qui, 0, 0, 1, geste=geste)}</g>'
def etq(m, f, x, y, w): return f'<div class="etq" style="left:{x:.1f}mm;top:{y:.1f}mm;width:{w}mm">{KR(m)}{f}</div>'

# 1 couverture : la cabosse, entière et ouverte
pages.append(couverture(('#4A2817', '#FFE1A0', '#FFF6E0'), 'Niveau A1', 'Le magazine pour débuter en kréyòl guadeloupéen', 'N° 4 · Mensuel · Gratuit', 'Le cacao', ["De l'arbre à la tasse", 'Donner un ordre, gentiment', 'An tan lontan : la cueillette'], 'recolte_cacao_haut', 74,
    '<ellipse cx="108" cy="276" rx="88" ry="9" fill="#10202A" opacity=".4" filter="url(#uflou)"/>' + cabosse(78, ORANGE, 66, 206, 16) + cabosse_ouverte(80, JAUNE, 138, 204, -14)
    + ''.join(feve(a, b, t, r, c) for a, b, t, r, c in ((30, 277, 3, 14, '#8E5532'), (52, 282, 3.2, -20, '#7A4526'), (176, 280, 3.1, 24, '#8E5532'), (156, 285, 2.9, -8, '#9A5F38'), (104, 284, 3.1, 8, '#7A4526')))))

# 2 édito et sommaire
SOM = [(3, 'Premiers mots', "Sur la table de Man Titin"), (4, 'Une scène, six répliques', 'Ça sent bon !'), (6, 'La règle du numéro', 'Un verbe seul commande'), (7, 'En cuisine', 'La recette, dans le bon ordre'), (8, 'Les quantités', 'Un peu, assez, trop'),
       (9, 'La grande image', 'La cour du cacao'), (11, 'An tan lontan', 'La cueillette du cacao'), (12, 'La plante du mois', 'Kako, le cacaoyer'), (13, "L'animal du mois", "Gouti, l'agouti"),
       (14, 'La lecture', "Le jardin d'Albè"), (16, 'Mémoire du pays', "Zèb a pik, l'herbe amère"), (17, 'Mots croisés et solutions', 'Onze mots du numéro'), (18, 'La carte du numéro', 'Chokola, et la récolte'), (19, 'À ne pas rater', 'Le calendrier de mars'), (20, 'Notre application', 'Le défi du mois')]
for w in ('An tan lontan', 'Chokola', 'Kako', 'Gouti'): kr(w)
pages.append('<div class="colonne">' + decor('recolte_cacao', 'width:100%;height:100%;display:block', '36% 100%') + svg('0 0 70 297', coiffe(TITIN, 35, 277, 1.05), 'position:absolute;inset:0;width:70mm;height:297mm') + '</div>' + boite(76, 16, 122, 60, f'<div class="moien">{kr("Sa ka santi bon !")}</div><p class="gd">« Ça sent bon ! » Quelque part, un chocolat chauffe doucement. Ce mois-ci, nous remontons la piste : de la tasse à la casserole, de la casserole à l\'arbre. En chemin, vous apprendrez à demander, à refuser et à donner un ordre, avec le sourire.</p>')
 + boite(76, 72, 122, 154, ''.join(f'<div class="som"><b><span>{p}</span></b><div><strong>{t}</strong><span>{s}</span></div></div>' for p, t, s in SOM), 'serre')
 + boite(10, 18, 52, 98, "<h2>Vous saurez</h2><ul><li>nommer ce qu'on met dans un chocolat</li><li>donner un ordre, ou l'interdire</li><li>suivre une recette</li><li>demander un peu, assez, encore</li><li>lire une histoire au jardin</li></ul>", 'clair')
 + boite(10, 122, 52, 84, '<h2>Mode d\'emploi</h2><p><b class="kc">En rouge</b>, le kréyòl. Lisez-le toujours à voix haute.</p><p>Le crayon <span class="cr">✎</span> signale un exercice. Les solutions sont page 17.</p>', 'clair')
 + mentions(227, 56, SOURCES, 'Lora et Source Sans 3', 76, 122, 'oursclair'))

# 3 premiers mots : deux étagères, huit choses
MOTS = [('kako', 'le cacao', lambda x, y: baton_kako(x - 6, y - 3.4, .46) + cabosse(8, JAUNE, x + 13, y - 4.4, 80)), ('lèt', 'le lait', lambda x, y: pot_de_lait(x, y, .56)), ('sik', 'le sucre', lambda x, y: sucre(x, y, .66)), ('kannèl', 'la cannelle', lambda x, y: cannelle(x, y - 1, .66)),
        ('miskad', 'la muscade', lambda x, y: miscade(x - 6, y, .7) + miscade(x + 9, y, .6)), ('bè', 'le beurre', lambda x, y: beurre(x, y, .6)), ('pen', 'le pain', lambda x, y: pain(x, y, .6)), ('tas', 'la tasse', lambda x, y: tasse(x - 2, y, .52))]
planche = lambda y: f'<path d="M-2 {y}H188V{y+3.4}H-2Z" fill="#8A5A34"/><path d="M-2 {y}H188V{y+1.1}H-2Z" fill="#C98F55"/><path d="M-2 {y+3.4}H188V{y+5}H-2Z" fill="#10202A" opacity=".25"/>'
DEV = [('Il est blanc, on le boit.', 'lèt'), ('Il est jaune, on le met sur le pain.', 'bè'), ("Il vient de la canne.", 'sik'), ("C'est l'écorce d'un arbre.", 'kannèl')]
pages.append(rub('Premiers mots', "Sur la table de Man Titin", "Tout est prêt pour le chocolat. Lisez les étiquettes à voix haute, puis cachez-les, et recommencez.")
 + fenetre(12, 62, 186, 106, 'mamelles', '<path d="M0 0H186V106H0Z" fill="#FBE6B5"/>' + ''.join(f'<path d="M{x} 0V106" stroke="#E3C68A" stroke-width=".5"/>' for x in range(0, 187, 15)) + planche(35) + planche(86) + ''.join(d(23.2 + 46.5*(i % 4), 35 + 51*(i // 4)) for i, (_, _, d) in enumerate(MOTS)))
 + ''.join(etq(a, b, 12 + 7.2 + 46.5*(i % 4), 62 + 39.4 + 51*(i // 4), 32) for i, (a, b, _) in enumerate(MOTS))
 + boite(12, 180, 90, 46, f'<h2>La phrase à retenir</h2><p class="ph" style="font-size:21pt">{kr("Ban-mwen sik-la.")}</p><p style="margin:2mm 0 0">« Donne-moi le sucre. » Changez le dernier mot, et vous avez huit phrases.</p>', 'jaune')
 + boite(108, 180, 90, 46, f'<h2>Trois mots en plus</h2><table class="voc"><tr><td>{kr("chokola")}</td><td>le chocolat</td></tr><tr><td>{kr("cho")}</td><td>chaud</td></tr><tr><td>{kr("sikré")}</td><td>sucré</td></tr></table>', 'clair')
 + boite(12, 238, 186, 43, '<h2><span class="cr">✎</span> Qu\'est-ce que c\'est ?</h2><div class="duo2" style="row-gap:0">' + ''.join(f'<p class="lig" style="font-size:12.8pt"><span style="width:auto;white-space:nowrap">{i}. {a}</span><i></i></p>' for i, (a, _) in enumerate(DEV, 1)) + '</div>', 'exo'))
for _, w in DEV: kr(w)

# 4-5 la scène : le chocolat de Man Titin
PAN = [('g', NINA, 'Bonjou Titin ! Sa ka santi bon !', 'Bonjour Titin ! Ça sent bon !'), ('d', TITIN, 'Sé kako-la. Vini édé-mwen !', "C'est le cacao. Viens m'aider !"),
       ('g', NINA, 'Dakò ! Ka an ka fè ?', "D'accord ! Je fais quoi ?"), ('d', TITIN, 'Mété lèt-la. Touné dousman !', 'Mets le lait. Tourne doucement !'),
       ('g', LUDO, 'Bonjou ! An pé bwè ?', 'Bonjour ! Je peux boire ?'), ('d', TITIN, 'Awa, pa bwè ! I cho toubonman !', "Non, ne bois pas ! C'est très chaud !")]
def table(o=''): return '<path d="M-2 53H92V68H-2Z" fill="#10202A" opacity=".25"/>' + bois('M-2 54H92V57H-2Z', '#C98F45') + bois('M-2 57H92V68H-2Z', '#A9713A') + o
def case(i):
    cote, qui, k, f = PAN[i]; y = 57
    client = coiffe(LUDO if i > 3 else NINA, 19, y, .72, geste={0: 'salut', 4: 'salut', 2: 'parler'}.get(i, 'bas'))
    titin = coiffe(TITIN, 71, y, .7, True, 'parler' if qui == TITIN else 'bas')
    sur = chodyere(45, 54.4, .36, '#4A2817' if i < 3 else '#7A4A2C', False, i in (3, 4)) + ''.join(fil(f'M{45+a} 37C{43+a} 35 {47+a} 33 {45+a} 30', '#FFFDF5', 1, .75) for a in (-5, 1, 7))
    sur += {0: baton_kako(24, 52.6, .24), 1: baton_kako(24, 52.6, .24), 2: pot_de_lait(24, 54.4, .27), 3: pot_de_lait(24, 54.4, .27)}.get(i, tasse(24, 54.4, .27, dedans='#6B3A1E' if i == 5 else '#FFFDF5', fume=i == 5)) + sucre(66, 54.4, .27)
    return pan(i + 1, cote, kr(k), f, 'riviere_peres', client + titin + table(sur), (19, y, .72) if cote == 'g' else (71, y, .7), '30% 70%', {0: 22, 1: 21, 2: 21, 3: 22, 4: 21, 5: 22}[i])
pages.append(rub('Une scène, six répliques', 'Ça sent bon !', "Lisez d'abord les bulles. La traduction est sous chaque image.", h=52, pos='50% 75%') + boite(12, 74, 186, 206, ''.join(case(i) for i in range(4)), 'pans'))
REP = [('Ka an ka fè ?', 'B'), ('Ou vlé sik ?', 'D'), ('Ola lèt-la ?', 'A'), ('An pé bwè ?', 'C')]
CHO = [('A', 'Lèt-la asi tab-la.'), ('B', 'Touné dousman !'), ('C', 'Awa, tann ! I cho.'), ('D', 'Wi, tibwen, souplé.')]
pages.append('<i data-titre="Ça sent bon ! La suite" hidden=""></i>' + boite(12, 16, 186, 104, ''.join(case(i) for i in (4, 5)), 'pans')
 + boite(12, 128, 90, 68, f"<h2>Je peux ?</h2><p class='ph'>{kr('An pé bwè ?')}</p><p style='margin:2mm 0 0'>Le mot {KR('pé')} demande la permission. Le verbe suit, sans changer : {KR('An pé manjé ?')}, {KR('An pé vini ?')} Et pour refuser : {KR('Ou pé pa.')}</p>", 'jaune')
 + boite(108, 128, 90, 68, "<h2>En cuisine</h2><table class=\"voc\">" + ''.join(f'<tr><td>{kr(a)}</td><td>{b}</td></tr>' for a, b in [('mété', 'mettre'), ('touné', 'tourner'), ('koupé', 'couper'), ('chofé', 'chauffer'), ('chodyè', 'la casserole'), ('difé', 'le feu')]) + '</table>', 'clair vserre')
 + boite(12, 205, 186, 76, '<h2><span class="cr">✎</span> À chaque question sa réponse : écrivez la lettre</h2><div class="duo2 rep4"><div>' + ''.join(f'<p><i></i>{KR(q)}</p>' for q, _ in REP) + '</div><div>' + ''.join(f'<p style="min-height:9mm"><b>{l}</b>{KR(t)}</p>' for l, t in CHO) + '</div></div>', 'exo'))

# 6 la règle : l'impératif
TROIS = [('Un ordre', 'Le verbe, tout seul.', [('Vini !', 'Viens ! Venez !'), ('Koupé kako-la.', 'Coupe le cacao.')]), ('Une interdiction', f'{KR("pa")} devant le verbe.', [('Pa vini !', 'Ne viens pas !'), ('Pa koupé pen-la.', 'Ne coupe pas le pain.')]), ('Une invitation', f'{KR("annou")} devant le verbe.', [('Annou bwè !', 'Buvons !'), ('Annou manjé !', 'Mangeons !')])]
ORD = [('Bois le lait.', 'Bwè lèt-la.'), ('Ne bois pas le café.', 'Pa bwè kafé-la.'), ('Mets le sucre.', 'Mété sik-la.'), ('Regardons !', 'Annou gadé !'), ('Ne mange pas le beurre.', 'Pa manjé bè-la.')]
pages.append(rub('La règle du numéro', 'Un verbe seul commande', f"« Viens », « venez » : le kréyòl ne fait pas la différence. Il dit {KR('vini')}, et tout le monde arrive.")
 + ''.join(boite(12 + 63.5*i, 64, 59, 82, f'<h2>{t}</h2><p style="margin:0 0 3mm">{s}</p>' + ''.join(f'<p class="kr" style="font:700 17pt/1.15 Lora;margin:0">{kr(a)}</p><p style="margin:0 0 3mm">{b}</p>' for a, b in l), ('jaune', 'clair', 'jaune')[i]) for i, (t, s, l) in enumerate(TROIS))
 + boite(12, 156, 90, 56, f"<h2>Et la politesse ?</h2><p>Un ordre tout nu peut piquer. Ajoutez {KR('souplé')}, et il devient une demande.</p><p class='ph' style='margin:0'>{kr('Vini, souplé !')}</p>", 'clair')
 + boite(108, 156, 90, 56, f"<h2>À une personne, à plusieurs</h2><p>Le verbe reste le même. Pour bien montrer qu'on parle à tout le groupe, on peut ajouter {KR('zòt')}, « vous ».</p><p class='ph' style='margin:0'>{kr('Vini-zòt !')}</p>", 'clair')
 + boite(12, 222, 122, 59, '<h2><span class="cr">✎</span> À vous de commander, en kréyòl</h2>' + ''.join(f'<p class="lig" style="margin-bottom:1mm;min-height:7.4mm"><span style="width:50mm;white-space:nowrap">{i}. {a}</span><i></i></p>' for i, (a, _) in enumerate(ORD, 1)), 'exo')
 + boite(140, 222, 58, 59, f"<h2>Deux ordres utiles</h2><p style='margin:0'><b class='kr'>{cite('Pran rimèd-lasa')}</b><br>Prends ce médicament.</p><p style='margin:2mm 0 0'><b class='kr'>{cite('Pa bwè dlo la')}</b><br>Ne bois pas l'eau.</p><p style='margin:2mm 0 0;font-size:10.4pt'>Corpus Potomitan.</p>", 'jaune', 'font-size:12.6pt;line-height:1.24'))
for _, s in ORD: kr(s)

# 7 la recette
vignette_ = lambda d: svg('-44 -46 88 50', d)
ETAPES = [('Chofé lèt-la.', 'Faites chauffer le lait.', chodyere(0, 0, .8, '#FFFDF5')), ('Koupé kako-la.', 'Coupez un morceau de bâton.', baton_kako(-6, -14, .9, -10) + _g(pose('M-6-6H6V6H-6Z', CHOCO) + plat('M-6-6H6V-2H-6Z', '#8A5636'), 28, -6, 1, 14)),
          ('Mété kako-la adan lèt-la.', 'Mettez le cacao dans le lait.', chodyere(0, 0, .8, '#B07A50') + _g(pose('M-6-6H6V6H-6Z', CHOCO), 4, -38, .8, 20)), ('Mété kannèl é sik.', 'Ajoutez cannelle et sucre.', cannelle(-14, -4, .6) + sucre(20, -2, .72)),
          ('Touné dousman.', 'Tournez doucement.', chodyere(0, 0, .72, '#6B3A1E', cuillere=True)), ('Bwè-y cho !', 'Buvez-le chaud !', tasse(-2, 0, .66))]
MELE = [('Pou fini, bwè chokola-la.', 4), ('Aprésa, mété kako-la.', 2), ('Prèmyé biten, chofé lèt-la.', 1), ('Touné dousman, é tann.', 3)]
pages.append(rub('En cuisine', 'La recette, dans le bon ordre', "Six étapes, six ordres. Lisez, puis cachez le français et recommencez.")
 + ''.join(f'<div class="et" style="left:{13+63*(i%3)}mm;top:{64+60*(i//3)}mm;width:58mm;height:55mm"><i>{i+1}</i>{vignette_(d)}<b class="kr" style="white-space:nowrap;letter-spacing:{"-.02em" if len(a) > 22 else "0"};font-size:{"13.4" if len(a) > 22 else "15"}pt">{kr(a)}</b><small>{b}</small></div>' for i, (a, b, d) in enumerate(ETAPES))
 + boite(12, 192, 72, 89, f"<h2>Trois mots pour l'ordre</h2><p style='margin:0 0 2.4mm'><b class='kr'>{kr('Prèmyé biten')}</b><br>D'abord : « première chose ».</p><p style='margin:0 0 2.4mm'><b class='kr'>{kr('Aprésa')}</b><br>Ensuite, après cela.</p><p style='margin:0 0 2.4mm'><b class='kr'>{kr('Pou fini')}</b><br>Pour finir.</p><p style='margin:0;font-size:11.6pt;line-height:1.24'>Combien de cacao ? Lisez le paquet : chaque bâton a sa force.</p>", 'jaune')
 + boite(90, 192, 108, 89, '<h2><span class="cr">✎</span> Remettez dans l\'ordre, de 1 à 4</h2><div class="ordre">' + ''.join(f'<p><i></i>{KR(a)}</p>' for a, _ in MELE) + f'</div><p style="margin:2.4mm 0 0">Et votre boisson à vous ? Deux étapes suffisent.</p><p class="lig" style="margin:0">{KR("Prèmyé biten,")} <i></i></p><p class="lig" style="margin:0">{KR("Aprésa,")} <i></i></p>', 'exo'))

# 8 les quantités
QTE = [('tibwen sik', 'un peu de sucre', .42), ('asé sik', 'assez de sucre', .62), ('twòp sik', 'trop de sucre', .92)]
QS = [('Vous voulez un peu de lait.', 'Tibwen lèt, souplé.'), ('Le chocolat est trop sucré.', 'I ni twòp sik.'), ('Vous en voulez encore.', 'Ankò, souplé !'), ("Arrêtez, c'est assez !", 'Asé !')]
OQ = [3, 1, 0, 2]
pages.append(rub('Les quantités', 'Un peu, assez, trop', "Le petit mot passe devant, et rien d'autre ne bouge : ni « de », ni « d' ».")
 + fenetre(12, 62, 186, 62, 'mamelles', '<path d="M0 0H186V62H0Z" fill="#FBE6B5"/>' + ''.join(f'<path d="M{x} 0V62" stroke="#E3C68A" stroke-width=".5"/>' for x in range(0, 187, 15)) + planche(44) + ''.join(sucre(34 + 59*i, 44, k) for i, (*_, k) in enumerate(QTE)))
 + ''.join(etq(a, b, 12 + 12 + 59*i, 111, 44) for i, (a, b, _) in enumerate(QTE))
 + boite(12, 136, 90, 62, f"<h2>Beaucoup, encore</h2><table class='voc'><tr><td>{kr('onlo lèt')}</td><td>beaucoup de lait</td></tr><tr><td>{kr('onlo moun')}</td><td>beaucoup de monde</td></tr><tr><td>{kr('ankò !')}</td><td>encore !</td></tr><tr><td>{kr('pa ni ankò')}</td><td>il n'y en a plus</td></tr></table>", 'clair')
 + boite(108, 136, 90, 62, f"<h2>On peut compter aussi</h2><p style='margin:0'>{KR('on tas kafé')}, une tasse de café<br>{KR('dé tas chokola')}, deux tasses de chocolat<br>{KR('twa kuiyè sik')}, trois cuillères de sucre</p><p style='margin:2mm 0 0'>Le nombre, la mesure, puis la chose.</p>", 'jaune')
 + boite(12, 208, 186, 73, '<h2><span class="cr">✎</span> Que dites-vous ? Écrivez la lettre</h2><div class="duo2 rep4"><div>' + ''.join(f'<p><i></i>{a}</p>' for a, _ in QS) + '</div><div>' + ''.join(f'<p style="min-height:9mm"><b>{"ABCD"[j]}</b>{KR(QS[k][1])}</p>' for j, k in enumerate(OQ)) + '</div></div>', 'exo'))

# 9-10 la grande image, puis les réponses
D_ = dict(kako=cabosse(44, ORANGE, -16, 0, 14) + cabosse(34, JAUNE, 26, 10, -22), chokola=tasse(-4, 50, 1.5), grenn=feves_seches(0, 40, 1.9), fle=fleur(0, 2, 5.6), fey=feuille(92, '#4F8A3A', 34, 26, -44) + feuille(74, '#6BA548', -30, -20, -32),
          pannye=panier(0, 46, 1.5, cabosse(17, ROUGE, -13, -32, 40) + cabosse(17, VERT, 14, -32, -46) + cabosse(17, JAUNE, 0, -34, 84)), let=pot_de_lait(-4, 48, 1.6), sik=sucre(0, 40, 1.7), kannel=cannelle(0, 26, 1.6), be=beurre(0, 30, 1.6), chodye=chodyere(0, 40, 1.4), gouti=gouti(-6, 46, 1.75))
CARTES = [('kako', 'kako', 'le cacao', 'Koupé kako-la.'), ('chokola', 'chokola', 'le chocolat', 'On chokola cho, souplé !'), ('grenn', 'grenn', 'la graine', 'Sé grenn-la blan.'),
          ('fle', 'flè', 'la fleur', 'Gadé flè-la !'), ('fey', 'fèy', 'la feuille', 'Fèy-la vè.'), ('pannye', 'pannyé', 'le panier', 'Mété-y adan pannyé-la.'),
          ('let', 'lèt', 'le lait', 'Chofé lèt-la.'), ('sik', 'sik', 'le sucre', 'Tibwen sik, souplé.'), ('kannel', 'kannèl', 'la cannelle', 'Kannèl-la ka santi bon.'),
          ('be', 'bè', 'le beurre', 'On ti pen é bè.'), ('chodye', 'chodyè', 'la casserole', 'Chodyè-la cho !'), ('gouti', 'gouti', "l'agouti", 'Gouti-la ka kouri.')]
from jeux import *
D = D_
COUCHES9 = ['<path d="M0 118H186V182H0Z" fill="#B98A4E"/>' + pose('M-4 12C40 6 96 20 190 8V15C120 28 60 14-4 21Z', '#7A5638'), ('fey', 30, 48, 34, dict(ombre=False)), ('kako', 88, 56, 42, dict(ombre=False)), ('fle', 146, 44, 28, dict(ombre=False)),
    coiffe(TITIN, 84, 140, 1.02), fond(128, '#C79A5C'), etagere(128), ('let', 20, 125, 27), ('sik', 52, 125, 19), ('chokola', 117, 125, 25), ('kannel', 146, 125, 12, dict(l=22)), ('be', 171, 125, 14, dict(l=22)), ('chodye', 34, 176, 27), ('pannye', 82, 176, 28), ('grenn', 122, 176, 15, dict(l=26)), ('gouti', 160, 176, 27)]
pages.append(grande_image('La grande image : la cour du cacao', CARTES, D, 2, 'recolte_cacao', COUCHES9, pos='10% 0%', haut=70))
pages.append(verifier(CARTES, D, 2, f"""L'un donne un ordre avec un mot de l'image : {KR('Ban-mwen lèt-la !')}. L'autre fait le geste."""))

# 11 an tan lontan. Le fond vient du livre de Medhi, p. 44 et 45 (magazine/LIEUX.md) : les faits, redits avec nos mots.
CHER = [("Un panier, au sol", 'on pannyé'), ("Un chapeau", 'on chapo'), ("Les fruits, en tas", 'kako'), ("Des arbres, derrière", 'pyébwa')]
pages.append(rub('An tan lontan', 'La cueillette du cacao', "Un bras se lève, une cabosse tombe. Au début du XXe siècle, on récolte encore beaucoup de cacao sous ces arbres.")
 + photo('cueillette-saint-charles-7', 12, 64, 54, 90.8, 'Guadeloupe, propriété Saint-Charles.')
 + photo('concassement-les-antilles', 72, 64, 126, 66.2, "« Les Antilles, le cacao, le concassement des fruits ». La carte ne dit pas quelle île.")
 + boite(72, 148, 126, 34, "<h2>Regardez bien</h2><p style='margin:0'>À gauche, l'un cueille, l'autre ouvre les cabosses au coutelas. À droite, les femmes, assises, sortent les graines à la main. Et l'animal au grand panier attend son chargement.</p>", 'jaune', 'font-size:12.6pt;line-height:1.26')
 + boite(12, 192, 186, 42, """<h2>La vie en ce temps-là</h2><p>Avant la Seconde Guerre mondiale, les Antilles donnent du cacao en abondance. On le vend en beurre, en boules, en bâtons. Basse-Terre a même sa chocolaterie, celle de la famille Flower.</p><p style="margin:0">Puis arrivent par bateau des tablettes toutes faites, et la fabrique ferme. Mais le geste ne s'est pas perdu : à L'Habituée, à Capesterre-Belle-Eau, des familles préparent encore leur cacao à la main.</p>""", 'clair', 'font-size:12.4pt;line-height:1.26')
 + boite(12, 243, 186, 34, '<h2><span class="cr">✎</span> Trouvez-les sur les photos, et nommez-les en kréyòl</h2><div class="duo2" style="row-gap:0">' + ''.join(f'<p class="lig" style="margin:0;min-height:8.4mm;font-size:12.6pt"><span style="width:44mm">{i}. {a}</span><i></i></p>' for i, (a, _) in enumerate(CHER, 1)) + '</div>', 'exo', 'padding-top:5mm;padding-bottom:1.6mm')
 + '<div class="b" style="left:12mm;top:280mm;width:134mm;font-size:7.6pt;line-height:1.25;color:#4A4234">Photos : cartes postales anciennes, détails. « 7. Guadeloupe, La cueillette du Cacao, Propriété St-Charles » et « Les Antilles, Le Cacao ». D\'après « Scènes des Antilles antan lontan », HC Éditions, 2009, pages 44 et 45.</div>')
for _, s in CHER: kr(s)

# 12 la plante du mois. Chaque fait a sa source dans LIEUX.md.
PLA = [('pyébwa', "l'arbre"), ('flè', 'la fleur'), ('fèy', 'la feuille'), ('grenn', 'la graine'), ('lapo', "la peau, l'écorce"), ('lapli', 'la pluie'), ('solèy', 'le soleil')]
PEX = [('la fleur', 'flè'), ('la graine', 'grenn'), ("l'arbre", 'pyébwa'), ('la feuille', 'fèy')]
pages.append(rub('La plante du mois', 'Kako, le cacaoyer', "Cherchez les fruits au bout des branches, vous ne les verrez pas : ils poussent sur le tronc.", h=44, pos='50% 55%')
 + fenetre(12, 66, 186, 70, 'traversee', '<path d="M0 0H186V70H0Z" fill="#FFF6E0" opacity=".42"/>' + herbe(0, 58, 186, 12) + _g(pied_kako(0, 0, .8), 46, 67) + '<ellipse cx="112" cy="66" rx="24" ry="2" fill="#10202A" opacity=".25"/><ellipse cx="162" cy="66" rx="15" ry="1.8" fill="#10202A" opacity=".25"/>' + cabosse(16, ROUGE, 100, 50, 18) + cabosse_ouverte(17, JAUNE, 124, 49.4, -8) + '<circle cx="160" cy="20" r="14.6" fill="#10202A" opacity=".22"/><circle cx="160" cy="19.4" r="14.6" fill="#F3D9A0"/>' + fleur(160, 19.6, 1.45, 10) + feves_seches(162, 66, .5), '50% 40%')
 + etq('flè', 'la fleur, en gros plan', 153, 102, 38) + etq('kako', 'la cabosse', 108, 74, 32)
 + boite(12, 148, 112, 62, """<h2>Une fleur minuscule, un gros fruit</h2><p>La fleur sort à même l'écorce, sur le tronc et les grosses branches. De tout petits moucherons la visitent, et la plupart des fleurs ne donnent rien. Celle qui réussit devient une cabosse.</p><p>Dedans, plusieurs dizaines de graines, dans une pulpe blanche. On les laisse fermenter près d'une semaine, puis sécher au soleil. Le parfum du chocolat vient en les grillant.</p><p style="margin:0">Les savants l'ont nommé <b>Theobroma</b>, « nourriture des dieux ».</p>""", 'clair', 'font-size:12.2pt;line-height:1.25')
 + boite(130, 148, 68, 62, '<h2>Les mots du verger</h2><table class="voc">' + ''.join(f'<tr><td>{kr(a)}</td><td>{b}</td></tr>' for a, b in PLA) + '</table>', 'jaune vserre', 'font-size:11.6pt')
 + boite(12, 217, 186, 30, f"""<h2>La date du mois</h2><p style="margin:0"><b style="font:700 15pt/1.1 Lora;color:var(--acc)">28 mars 2027.</b> C'est le dimanche de Pâques, {KR('Pak')}. Les familles se retrouvent à la plage, et le lundi, on mange le {KR('matété')}, le riz au crabe. Vous voulez camper ? Demandez d'abord à la mairie : toutes les plages ne le permettent pas.</p>""", 'clair', 'font-size:12.4pt;line-height:1.26')
 + boite(12, 254, 186, 27, '<h2><span class="cr">✎</span> Cachez la liste, et retrouvez les mots</h2><div class="duo2" style="row-gap:0">' + ''.join(f'<p class="lig" style="margin:0"><span style="width:30mm">{i}. {a}</span><i></i></p>' for i, (a, _) in enumerate(PEX, 1)) + '</div>', 'exo', 'padding-top:5mm;padding-bottom:1.6mm'))
for _, s in PEX: kr(s)

# 13 l'animal du mois. Pas d'yeux sur l'animal (règle du propriétaire).
GOU = [('gouti', "l'agouti"), ('bwa', 'le bois, la forêt'), ('grenn', 'la graine'), ('tè', 'la terre'), ('zorèy', "l'oreille"), ('kouri', 'courir'), ('kaché', 'cacher')]
GVF = [("L'agouti est un oiseau.", False), ('Il mange surtout des fruits et des graines.', True), ('Il enterre parfois ses graines.', True), ('On en voit partout en Guadeloupe.', False)]
pages.append(rub("L'animal du mois", "Gouti, l'agouti", "Assis sur ses pattes arrière, il tient sa graine à deux mains, comme un biscuit.", h=44, pos='50% 40%')
 + fenetre(12, 66, 186, 70, 'grand_etang', '<path d="M0 0H186V70H0Z" fill="#FFF6E0" opacity=".3"/>' + herbe(0, 54, 186, 16) + gouti(66, 66, 1.14) + gouti(152, 63, .68, True) + feve(114, 66, .9, 14, '#8E5532') + feve(121, 67.4, .8, -20, '#7A4526'), '50% 70%')
 + etq('gouti', "l'agouti", 18, 72, 28)
 + boite(12, 148, 108, 62, """<h2>Le jardinier de la forêt</h2><p>C'est un rongeur au pelage roux, plus orange vers l'arrière. On l'a apporté d'Amérique du Sud dans les Petites Antilles.</p><p>Il sort surtout le jour. Il ramasse les graines tombées, en mange, et en enterre quelques-unes. Celles qu'il oublie peuvent germer : sans le savoir, il replante la forêt.</p><p style="margin:0">On l'a trop chassé pour sa viande. Il a disparu de la Martinique, et il est devenu très rare en Guadeloupe.</p>""", 'clair', 'font-size:12.4pt;line-height:1.26')
 + boite(126, 148, 72, 62, "<h2>Les mots de l'agouti</h2><table class=\"voc\">" + ''.join(f'<tr><td>{kr(a)}</td><td>{b}</td></tr>' for a, b in GOU) + '</table>', 'jaune vserre', 'font-size:11.6pt')
 + boite(12, 216, 186, 21, f"""<h2>Si vous le croisez</h2><p style="margin:0"><b class="kr" style="font-size:15pt">{kr('Pa kouri dèyè-y ! Gadé-y, é pé la.')}</b><br>Ne lui courez pas après ! Regardez-le, et taisez-vous.</p>""", 'jaune')
 + boite(12, 243, 186, 38, '<h2><span class="cr">✎</span> Vrai ou faux ?</h2><table class="vf" style="font-size:11.4pt"><tr><th></th><th>vrai</th><th>faux</th></tr>' + ''.join(f'<tr><td>{i}. {q}</td><td><i></i></td><td><i></i></td></tr>' for i, (q, _) in enumerate(GVF, 1)) + '</table>', 'exo vserre'))

# 14-15 lecture
TXT = ['Jòdila sé sanmdi. Nina é Ludo adan jaden a Albè.', 'Albè ka di : « Gadé, kako-la jòn ! Koupé-y, é mété-y adan pannyé-la. »', 'Nina ka ouvè on kako. Sé grenn-la blan. Ludo ka mandé : « An pé manjé ? » « Wi ! I dou. »', 'On ti bèt ka kouri. I ni on grenn. « Pa fè dézòd ! Sé on gouti ! »', 'Aprésa, yo ay a kaz a Man Titin. I ka fè chokola. Sa ka santi bon !', 'Man Titin ka di : « Vini-zòt, annou bwè ! »']
GLO = [('sanmdi', 'samedi'), ('jaden', 'le jardin'), ('gadé', 'regarder'), ('jòn', 'jaune'), ('pannyé', 'le panier'), ('ouvè', 'ouvrir'), ('blan', 'blanc'), ('dou', 'doux'), ('ti bèt', 'un petit animal'), ('dézòd', 'le bruit, le désordre'), ('aprésa', 'ensuite'), ('kaz', 'la maison')]
VF = [("L'histoire se passe un dimanche.", False), ('Le cacao est jaune.', True), ('Les graines sont noires quand on ouvre le fruit.', False), ('Ludo peut goûter.', True), ("L'agouti porte une graine.", True), ('Man Titin fait du café.', False)]
pages.append(rub('La lecture', 'Jaden a Albè', h=112, corps=_g(pied_kako(0, 0, 1), 24, 106) + coiffe(ALBE, 62, 104, .9, geste='montrer') + coiffe(NINA, 112, 104, .9, geste='parler') + coiffe(LUDO, 156, 104, .92, True) , pos='50% 60%').replace('@D@', 'recolte_cacao') + boite(12, 122, 116, 160, ''.join(f'<p style="margin-bottom:4mm;font-size:17.4pt">{kr(t)}</p>' for t in TXT), 'lect')
 + boite(136, 126, 62, 146, '<h2>Les mots nouveaux</h2><table class="voc">' + ''.join(f'<tr><td>{kr(a)}</td><td>{b}</td></tr>' for a, b in GLO) + '</table>', 'clair glos', 'font-size:12.4pt'))
kr('Jaden a Albè')
pages.append(bandeau(94, corps='<path d="M-2 78H212V96H-2Z" fill="#8A5A34"/><path d="M-2 78H212V80.4H-2Z" fill="#C98F55"/>' + panier(38, 80, .9, cabosse(11, ROUGE, -9, -30, 40) + cabosse(11, VERT, 10, -30, -46) + cabosse(11, JAUNE, 0, -32, 84)) + feves_seches(84, 80, .8) + baton_kako(121, 75, .62) + tasse(154, 80, .7) + pain(187, 80, .42), pos='50% 60%')
 + boite(12, 104, 186, 74, '<h2><span class="cr">✎</span> Avez-vous tout compris ?</h2><table class="vf"><tr><th></th><th>vrai</th><th>faux</th></tr>' + ''.join(f'<tr><td>{i}. {q}</td><td><i></i></td><td><i></i></td></tr>' for i, (q, _) in enumerate(VF, 1)) + '</table>', 'exo')
 + boite(12, 188, 104, 93, '<h2><span class="cr">✎</span> Recevez quelqu\'un</h2><p>Un ami arrive chez vous. Que lui dites-vous ?</p>' + ''.join(f'<p class="lig">{KR(a)} <i></i></p>' for a in ['Bonjou ! Vini', 'Ou vlé', 'Pran on', 'Annou']), 'exo')
 + boite(122, 188, 76, 93, f"<h2>Le chocolat des grands jours</h2><p>Aux Antilles, on sert un chocolat épais et parfumé pour les communions, avec du pain au beurre, une brioche tressée.</p><p>La tradition est très forte en Martinique. En Guadeloupe, on offre aussi le chaudeau, au lait et aux œufs.</p><p style='margin:0'>Et chez vous ? {KR('Kafé, oben chokola ?')}</p>", 'jaune', 'font-size:13pt;line-height:1.27'))

# 14 (encart) et 16 : le pic de la Guadeloupe, et le zèb a pik. Sources dans LIEUX.md. Aucune préparation, aucune dose.
import memoire; memoire.brancher()
from memoire import zeb_a_pik, tapeur
pages[13] += memoire.saviez(12, 242, 116, 40, 38, '#CFE3D2', '<path d="M26-2H36L38 42H25Z" fill="#8A6238"/><path d="M29 0V42M33 0V42" stroke="#6B4526" stroke-width=".7"/><ellipse cx="31" cy="30" rx="3" ry="3.8" fill="#2E1E12"/>' + tapeur(20, 22, .82),
    f'<p>Toc, toc, toc ! Le <b>pic de la Guadeloupe</b>, dit « le tapeur », creuse son nid dans un tronc mort. Il ne vit que dans notre archipel.</p><p style="margin:0">{KR("Kouté zwazo-la !")} Écoutez l\'oiseau !</p>', '12pt')
ZEB = [('Regardez la fleur jaune.', '', 'Gadé flè jòn-la !'), ('Ne touchez pas la feuille.', '', 'Pa touché fèy-la !'), ('Demandez à Man Titin.', '', 'Mandé Man Titin !')]
for *_, r in ZEB: kr(r)
pages.append(memoire.page("Zèb a pik, l'herbe amère", "Le cacao cru est amer. Cette herbe l'est encore plus, et bien des familles s'en souviennent en grimaçant.",
    ('ravine_chaude', '<path d="M-2 66Q90 60 190 66V82H-2Z" fill="#5C8A3A"/>' + zeb_a_pik(26, 76, .72) + zeb_a_pik(66, 77, .98) + pp(TITIN, 146, 76, .9, geste='montrer')),
    [('flè jòn', 'les fleurs jaunes', 104, 71, 34), ('fèy anmè', 'la feuille amère', 14, 72, 32)],
    ('Rimèd razyé', "<p>Les <b>rimèd razyé</b> sont les plantes qui soignent. Le zèb a pik y tient une grande place : on le prend, par tradition, contre la fièvre et la grippe.</p><p>Sous l'esclavage, une loi interdit aux esclaves de soigner. Le savoir continue pourtant, de bouche à oreille.</p><p style='margin:0'>En 2013, quinze plantes de Guadeloupe entrent dans la liste officielle des plantes médicinales, en France. Celle-ci n'en fait pas partie.</p>"),
    [('zèb', "l'herbe"), ('anmè', 'amer'), ('dou', 'doux'), ('rimèd', 'le remède'), ('lafyèv', 'la fièvre'), ('gran manman', 'la grand-mère'), ('jaden', 'le jardin')],
    ('Demandez avant', "<p>Une plante peut soigner, et peut aussi faire du mal. Avant d'en prendre, parlez-en à votre pharmacien ou à votre médecin, surtout pour un enfant ou pendant une grossesse.</p><p style='margin:0'>Et chez vous, qui connaît les plantes ?</p>"),
    ('Donnez un ordre, page 6', ''.join(f'<p class="lig" style="margin:0;font-size:12pt;min-height:9.6mm;flex-wrap:nowrap"><span style="width:auto;white-space:nowrap">{i}. {a}</span><i></i></p>' for i, (a, _, _) in enumerate(ZEB, 1)) + '<p style="margin:1.6mm 0 0;font-size:10.8pt">Pour interdire, ' + KR("pa") + ' se place devant.</p>'),
    ' '.join(f'{i}. {r}' for i, (*_, r) in enumerate(ZEB, 1)), cadrage='50% 0%', corps='12.2pt'))

# 17 mots croisés
DEF = dict(CHOKOLA='On le boit chaud', KAKO='Il pousse sur le tronc', LÈT='Blanc, dans un pot', SIK='Il vient de la canne', KANNÈL='Une écorce qui parfume', GRENN="L'agouti l'enterre", PANNYÉ='On y met la récolte', GOUTI='Un petit animal roux', FLÈ='Avant le fruit', DOUSMAN='Le contraire de vite', TIBWEN='Un peu')
for w in DEF: kr(w.lower())
GX, PX_, LX, HX = croise(DEF); num = numeros(PX_); assert len(PX_) == len(DEF) == 11, len(PX_)
OUI = lambda l: num_l('vrai' if v else 'faux' for _, v in l)
sol_ = S('Page 3', num_l(w for _, w in DEV)) + S('Page 5', num_l(l for _, l in REP)) + S('Page 6', num_l(s for _, s in ORD)) + S('Page 7', 'De haut en bas : ' + ' · '.join(str(n) for _, n in MELE)) + S('Page 8', 'De haut en bas : ' + ' · '.join('ABCD'[OQ.index(i)] for i in range(4))) + S('Page 11', num_l(s for _, s in CHER)) + S('Page 12', num_l(s for _, s in PEX)) + S('Page 13', OUI(GVF)) + S('Page 15', OUI(VF))
EC = min(9.6, 94 / LX, 92 / HX); L2 = min(54, 56*LX/HX)
pages.append(rub('Mots croisés', 'Onze mots du numéro', f'Avec les accents : {KR("é")} comme dans « été », {KR("è")} comme dans « mère ».')
 + boite(12, 62, 100, 106, svg(f'-.5 -.5 {LX*10+1} {HX*10+1}', grille_croisee(GX, num), f'width:{LX*EC:.1f}mm;height:{HX*EC:.1f}mm;margin:0 auto'), 'cx')
 + boite(118, 64, 80, 104, '<h3>Horizontalement</h3>' + definitions(DEF, PX_, num, 'h') + '<h3 style="margin-top:3mm">Verticalement</h3>' + definitions(DEF, PX_, num, 'v'), 'clair df dfp', 'font-size:12.4pt')
 + boite(12, 176, 186, 105, '<h2>Les solutions</h2><div class="solp"><div>' + sol_ + '</div><div><h3>Page 17, à l\'envers</h3>' + svg(f'-.5 -.5 {LX*10+1} {HX*10+1}', grille_croisee(GX, num, True), f'width:{L2:.1f}mm;height:{L2*HX/LX:.1f}mm;transform:rotate(180deg)') + '</div></div>', 'jaune'))

# 18 la carte du numéro
carte_du_numero('chokola', 'chassecroise', 2)
pages.append(rub('La carte du numéro', 'Chokola, le chocolat', h=106, pos='0% 100%')
 + carte_lue('chokola', 136, 42, 50, ('force', 'scene', 'nom', 'jeu', 'etoiles'))
 + legende(120, [('Le nombre : 7', 'Ses sept lettres.'), ('La scène', 'La récolte du cacao.'), ('Le mot', KR('chokola')), ('Le jeu', 'Mo an plas.'), ('Trois étoiles', 'Rare.')], '10.6pt')
 + boite(12, 141, 122, 68, """<h2>La photo devient une carte</h2><p>Retrouvez les femmes assises de la page 11 : elles sont là, en papier découpé, avec leurs paniers, le tas de cabosses et l'animal qui attend.</p><p>Les cabosses changent de couleur en mûrissant : vertes, jaunes, orange ou rouges selon l'arbre. Comptez celles qui tiennent encore aux troncs.</p><p style="margin:0">Autour de la carte, le papier jauni et le cachet de la poste annoncent la série « An tan lontan ».</p>""", 'clair', 'font-size:12.4pt')
 + boite(140, 141, 58, 68, '<h2>Le cacao, ici</h2>' + reperes_lieu([('XVIIe siècle', 'On cultive déjà le cacaoyer aux Antilles.'), ("Aujourd'hui", 'À Pointe-Noire, la Maison du Cacao fait visiter son jardin.')], 'var(--acc)') + "<p style='margin:0;font-size:11.4pt;line-height:1.2'>À Vieux-Habitants, La Grivelière façonne toujours ses bâtons à la main.</p>", 'jaune')
 + boite(12, 217, 90, 40, f"""<h2>À retenir</h2><p style='margin:0'>{KR('An enmé chokola !')}<br>J'aime le chocolat !</p><p style='margin:1.6mm 0 0'>{KR('Annou bwè on chokola.')}<br>Buvons un chocolat.</p>""", 'jaune', 'font-size:11.8pt;line-height:1.25')
 + boite(108, 217, 90, 40, "<h2>Où la gagner</h2><p style='margin:0'>Dans l'application, ouvrez l'onglet <b>Jé</b>, puis <b>Mo an plas</b>, niveau Normal. Chaque mot trouvé devient une carte de votre carnet.</p>", 'clair', 'font-size:12pt')
 + boite(12, 265, 186, 16, f"<h2>Une pause jeu, à deux</h2><p style='margin:0;font-size:11.8pt;line-height:1.2'>Donnez un ordre : {KR('Touné !')}, {KR('Gadé !')}, {KR('Pa ri !')} L'autre obéit. Au premier qui se trompe, on échange.</p>", 'jaune'))

# 20 l'application : le nombre de touches est compté par clavier.js (docs/simulateur.html), à recompter si la phrase change
PHRASE = 'On chokola cho, souplé !'
import agenda; agenda.brancher()
pages.append(agenda.page('a1-n04'))
pages.append(promo('a1-n04', 'recolte_cacao_haut', 'Un chocolat ?<br>Commandez-le.', 'Le clavier connaît les mots de la cuisine, et vous souffle la suite.',
    'Man Titin', svg('-16.5 -62 34 34', pp(TITIN, 0, 0, 1)), f'<p class="kr">{kr("Ka ou ka bwè ?")}</p>', kr('On') + ' <u>chok</u>',
    f'<p>Man Titin vous reçoit. Répondez-lui :</p><p>{KR(PHRASE)}</p><ol><li>Tapez les premières lettres.</li><li>Touchez le mot dès qu\'il apparaît.</li><li>Recommencez avec votre boisson.</li></ol>', 18, PHRASE,
    '<p><b>Le mois prochain :</b> la marchande de poisson</p><p>famibelle.github.io/KreyolKeyb</p>', pos='30% 100%'))

SUITE = [('', ''), ('', ''), ('recolte_cacao', 'Nommer'), ('riviere_peres', 'Lire'), ('', 'Répondre'), ('sofaia', 'Comprendre'), ('mamelles', 'Cuisiner'), ('fontaine_marche', 'Doser'), ('', 'Chercher'), ('', 'Réviser'),
         ('recolte_cacao', 'Regarder'), ('traversee', 'Planter'), ('grand_etang', 'Observer'), ('recolte_cacao', 'Lire'), ('recolte_cacao', 'Écrire'), ('sofaia', 'Jouer'), ('recolte_cacao_rare', 'Découvrir'), ('', 'Sortir'), ('', '')]
SUITE.insert(15, ('ravine_chaude', 'Se souvenir'))
ecrire(ICI, pages, 'Klavyé Kréyòl A1, n° 4', SUITE, numeros=range(1, 21))
