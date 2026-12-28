#!/usr/bin/env python3
"""Numéro 7 du magazine pour adultes débutants (A1), à la fontaine : écrit index.html (19 pages A4).

    python3 magazine/fabriquer.py a1-n07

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
from dlo import *
from kako import panier, tasse
from lakaz import ti_kaz
from lapech import chapo as chapo_
from antan import photo
from personnages import main
from nature import herbe
pages = []
adultes.CSS += '''
.etq{position:absolute;text-align:center;white-space:nowrap;font-size:10.4pt;line-height:1.2;background:#FFFDF5;padding:1.2mm 0 1.4mm;box-shadow:.4mm .7mm 0 rgba(16,32,42,.3)}.etq b{display:block;font-size:15pt}
.serre .som{padding:.28mm 0}.serre .som>b{font-size:14pt}.serre .som strong{font-size:10.6pt}.serre .som div span{font-size:9.5pt}
.glos .voc td+td{padding-left:2.4mm}.solp{font-size:9.6pt;line-height:1.1}.solp h3{margin-top:.6mm}.vserre .voc td{padding:.85mm 0}.vserre .vf td,.vserre .vf th{padding:.6mm}
.rep4 p{display:flex;gap:4mm;align-items:center;margin:0 0 2.2mm;font-size:13.4pt}.rep4 i{width:9mm;height:9mm;border:.45mm solid #3E2910;flex:none}
.et{position:absolute;box-sizing:border-box;background:#FFFDF5;box-shadow:.4mm .8mm 1mm rgba(16,32,42,.3);padding:2.4mm 3mm;text-align:center;line-height:1.2}.et svg{display:block;width:100%;height:29mm;background:var(--or)}.et>.kr{display:block;font-size:17pt;margin-top:1.4mm;line-height:1.15}.et small{font-size:11.8pt;color:#4A4234}
.et>i{position:absolute;left:-1.6mm;top:-1.6mm;width:10mm;height:10mm;background:var(--acc);color:#fff;font:700 16pt/9.6mm Lora;z-index:2}
.pos{width:100%;border-collapse:collapse;font-size:14.4pt}.pos th{text-align:left;background:var(--acc);color:#FFF8E6;padding:1.4mm 3mm;font:700 13pt/1.2 Lora}.pos td{padding:1.75mm 3mm;border-bottom:.25mm solid var(--fil);line-height:1.15}.pos td:nth-child(2){font-size:17pt}.pos u{text-decoration:none;background:#FFE08A;padding:0 1.2mm}
.ctr td{padding:1.4mm 0;border-top:.25mm solid var(--fil);font-size:14pt}
div.une h1{font-size:36pt;top:61mm}'''
SUJETS.update({"L'eau de la maison": ('boutey', '#2F8FB8', 27), 'À moi, à toi, à elle': ('bulle', '#C41627', 25), "Six gestes, un robinet": ('boutey', '#2F8FB8', 27), 'Plein ou vide ?': ('crayon', '#E8A02E', 25), 'Onze mots du numéro': ('crayon', '#E8A02E', 25)})
def coiffe(qui, x, y, k, inv=False, geste='bas'): return f'<g transform="translate({x} {y}) scale({-k if inv else k} {k})">{perso(qui, 0, 0, 1, geste=geste)}</g>'
def etq(m, f, x, y, w): return f'<div class="etq" style="left:{x:.1f}mm;top:{y:.1f}mm;width:{w}mm">{KR(m)}{f}</div>'
TERRE_ = lambda y, h: f'<path d="M-2 {y}Q50 {y-4} 93 {y-1}T190 {y-3}V{y+h}H-2Z" fill="#C98F4A"/>'
BLEU, ROUGE = '#2F7FA8', '#C41627'

# 1 couverture
pages.append(couverture(('#14566E', '#FFD35C', '#F2FBFD'), 'Niveau A1', 'Le magazine pour débuter en kréyòl guadeloupéen', 'N° 7 · Mensuel · Gratuit', 'À la fontaine', ['Dire à qui est le seau', 'Six gestes, un robinet', 'An tan lontan : quand l\'eau était dans la rue'], 'fontaine_marche_haut', 74,
    '<path d="M-4 268Q60 260 110 264T214 260V301H-4Z" fill="#C98F4A"/>' + ''.join(f'<ellipse cx="{x}" cy="286" rx="{r}" ry="6" fill="#10202A" opacity=".4" filter="url(#uflou)"/>' for x, r in ((62, 40), (142, 46))) + so(66, 286, 1.62, True, BLEU) + ja(146, 286, 1.72)))

# 2 édito et sommaire
SOM = [(3, 'Premiers mots', "L'eau de la maison"), (4, 'Une scène, six répliques', 'À qui est ce seau ?'), (6, 'La règle du numéro', 'À moi, à toi, à elle'), (7, 'Les verbes de l\'eau', 'Six gestes, un robinet'), (8, 'Les contraires', 'Plein ou vide ?'),
       (9, 'La grande image', 'La cour de Man Titin'), (11, 'An tan lontan', "L'eau était dans la rue"), (12, 'La plante du mois', 'Pyé-mango, le manguier'), (13, "L'animal du mois", 'Wasou, le roi des sources'),
       (14, 'La lecture', 'Pas une goutte'), (16, 'Mémoire du pays', 'Karukera, un nom, une île'), (17, 'Mots croisés et solutions', 'Onze mots du numéro'), (18, 'La carte du numéro', "Dlo, et l'îlet du Gosier"), (19, 'À ne pas rater', 'Le calendrier de juin'), (20, 'Notre application', 'Le défi du mois')]
for w in ('An tan lontan', 'Pyé-mango', 'Wasou', 'Dlo'): kr(w)
pages.append('<div class="colonne">' + decor('ilet_gosier', 'width:100%;height:100%;display:block', '70% 100%') + svg('0 0 70 297', '<path d="M-2 268Q30 262 72 267V299H-2Z" fill="#E3C48A"/>' + fontenn(37, 286, .82) + so(19, 290, .42, True, ROUGE), 'position:absolute;inset:0;width:70mm;height:297mm') + '</div>' + boite(76, 16, 122, 60, f'<div class="moien">{kr("Dlo-la frèt !")}</div><p class="gd">« L\'eau est fraîche ! » Juin arrive, il fait chaud, et l\'on ne pense plus qu\'à elle. Ce mois-ci, nous ouvrons le robinet : boire, laver, arroser, remplir. Et nous apprenons à dire à qui est ce seau, avant que quelqu\'un ne parte avec.</p>')
 + boite(76, 72, 122, 154, ''.join(f'<div class="som"><b><span>{p}</span></b><div><strong>{t}</strong><span>{s}</span></div></div>' for p, t, s in SOM), 'serre')
 + boite(10, 18, 52, 98, "<h2>Vous saurez</h2><ul><li>nommer ce qui garde l'eau</li><li>dire à qui sont les choses</li><li>employer six verbes de tous les jours</li><li>dire le contraire</li><li>lire une petite histoire</li></ul>", 'clair')
 + boite(10, 122, 52, 62, '<h2>Mode d\'emploi</h2><p><b class="kc">En rouge</b>, le kréyòl. Lisez-le toujours à voix haute.</p><p>Le crayon <span class="cr">✎</span> signale un exercice. Solutions page 17.</p>', 'clair', 'font-size:12.4pt')
 + mentions(227, 56, SOURCES, 'Lora et Source Sans 3', 76, 122, 'oursclair'))

# 3 premiers mots
QUI_ = [('robiné', 'le robinet', 27, lambda x: robine(x - 3, 52, .66)), ('so', 'le seau', 71, lambda x: so(x, 82, .98, True, ROUGE)), ('boutèy', 'la bouteille', 113, lambda x: boutey_dlo(x, 82, .95)), ('ja', 'la jarre', 157, lambda x: ja(x, 82, 1.1))]
DEV = [('On la ferme avec un bouchon.', 'boutèy'), ("On l'ouvre, et l'eau coule.", 'robiné'), ('En terre, elle garde l\'eau fraîche.', 'ja'), ('On le porte par son anse.', 'so')]
pages.append(rub('Premiers mots', "L'eau de la maison", "Lisez les étiquettes à voix haute, puis cachez-les, et recommencez.")
 + fenetre(12, 62, 186, 106, 'ilet_gosier', '<path d="M0 0H186V106H0Z" fill="#E8F6FA" opacity=".62"/><path d="M0 76H186V106H0Z" fill="#B9834C"/><path d="M0 76H186V79H0Z" fill="#E0B27A"/>' + '<path d="M60 0H64V13H60Z" fill="none"/>' + ''.join(d(x) for *_, x, d in QUI_), '50% 30%')
 + ''.join(etq(a, b, 12 + x - 17, 62 + 88.5, 34) for a, b, x, _ in QUI_)
 + boite(12, 180, 90, 46, f'<h2>La phrase à retenir</h2><p class="ph" style="font-size:21pt">{kr("Sé so an mwen !")}</p><p style="margin:2mm 0 0">« C\'est mon seau ! » Le propriétaire arrive toujours après la chose. Rendez-vous page 6.</p>', 'jaune')
 + boite(108, 180, 90, 46, f'<h2>Cinq mots en plus</h2><table class="voc">' + ''.join(f'<tr><td>{kr(a)}</td><td>{b}</td></tr>' for a, b in [('dlo', "l'eau"), ('lapli', 'la pluie'), ('rivyè', 'la rivière'), ('barik', 'le tonneau'), ('swèf', 'la soif')]) + '</table>', 'clair vserre', 'font-size:12.6pt')
 + boite(12, 238, 186, 43, '<h2><span class="cr">✎</span> Qui suis-je ?</h2><div class="duo2" style="row-gap:0">' + ''.join(f'<p class="lig" style="font-size:12.4pt"><span style="width:auto;white-space:nowrap">{i}. {a}</span><i></i></p>' for i, (a, _) in enumerate(DEV, 1)) + '</div>', 'exo'))
for _, w in DEV: kr(w)

# 4-5 la scène
PAN = [('g', NINA, 'Ludo ! Sé so an mwen !', "Ludo ! C'est mon seau !"), ('d', LUDO, 'Awa ! Sé so an mwen !', "Non ! C'est mon seau !"),
       ('g', NINA, 'So a-w wouj. So-lasa blé !', 'Ton seau est rouge. Celui-ci est bleu !'), ('d', LUDO, 'Blé ? Woy... Ou ni rézon.', 'Bleu ? Oh... Tu as raison.'),
       ('g', TITIN, 'Zòt ka fè dézòd ! Sé so a Albè !', "Vous faites du bruit ! C'est le seau d'Albè !"), ('d', ALBE, 'Mèsi, Titin ! Sé so an mwen, wi.', "Merci, Titin ! C'est bien mon seau.")]
SOL = '<path d="M-2 53Q30 50 50 51.6T96 51V80H-2Z" fill="#C98F4A"/>'
def case(i):
    cote, qui, k, f = PAN[i]; y = 57
    s = SOL + fontenn(47, 62, .42) + so(42, 65, .3, True, BLEU)
    if i < 4: s += coiffe(NINA, 17, y, .72, geste={0: 'montrer', 2: 'montrer'}.get(i, 'bas')) + coiffe(LUDO, 77, y, .72, True, 'parler' if i % 2 else 'bas')
    else: s += coiffe(TITIN, 17, y, .72, geste='montrer' if i == 4 else 'bas') + coiffe(ALBE, 77, y, .72, True, 'salut' if i == 5 else 'bas')
    return pan(i + 1, cote, kr(k), f, 'fontaine_marche', s, (17, y, .72) if cote == 'g' else (77, y, .72), '20% 60%', 20)
pages.append(rub('Une scène, six répliques', 'À qui est ce seau ?', "Lisez d'abord les bulles. La traduction est sous chaque image.", h=52, pos='50% 75%').replace('@D@', 'fontaine_marche') + boite(12, 74, 186, 206, ''.join(case(i) for i in range(4)), 'pans'))
REP = [('Kimoun ka fè dézòd ?', 'C'), ('Ki koulè so a Ludo ?', 'A'), ('Sé so a Nina ?', 'D'), ('Ola so-la ?', 'B')]
CHO = [('A', 'I wouj.'), ('B', 'Bò fontenn-la.'), ('C', 'Nina é Ludo.'), ('D', 'Awa, sé so a Albè.')]
pages.append('<i data-titre="À qui est ce seau ? La suite" hidden=""></i>' + boite(12, 16, 186, 104, ''.join(case(i) for i in (4, 5)), 'pans')
 + boite(12, 128, 90, 68, f"<h2>Avoir raison, et le dire</h2><p class='ph'>{kr('Ou ni rézon.')}</p><p style='margin:1mm 0 3mm'>« Tu as raison. » Trois mots, et la dispute est finie.</p><p style='margin:0'>{KR('An ni rézon')}, j'ai raison : à dire moins souvent.</p>", 'jaune')
 + boite(108, 128, 90, 68, "<h2>Pour demander, pour rendre</h2><table class=\"voc\">" + ''.join(f'<tr><td>{kr(a)}</td><td>{b}</td></tr>' for a, b in [('Ta kimoun ?', 'À qui ?'), ('Sé tan-mwen.', "C'est à moi."), ('Sé ta-w.', "C'est à toi."), ('Mi so a-w.', 'Voici ton seau.'), ('bò fontenn-la', 'à côté de la fontaine')]) + '</table>', 'clair')
 + boite(12, 205, 186, 76, '<h2><span class="cr">✎</span> À chaque question sa réponse : écrivez la lettre</h2><div class="duo2 rep4"><div>' + ''.join(f'<p><i></i>{KR(q)}</p>' for q, _ in REP) + '</div><div>' + ''.join(f'<p style="min-height:9mm"><b>{l}</b>{KR(t)}</p>' for l, t in CHO) + '</div></div>', 'exo'))

# 6 la règle : le possesseur derrière
POS = [('à moi', 'so', 'an mwen', 'mon seau'), ('à toi', 'so', 'a-w', 'ton seau'), ('à lui, à elle', 'so', 'a-y', 'son seau'), ('à nous', 'so', 'an nou', 'notre seau'), ('à vous', 'so', 'a zòt', 'votre seau'), ('à eux, à elles', 'so', 'a yo', 'leur seau'), ('à Titin', 'so', 'a Titin', 'le seau de Titin')]
for _, a, b, _ in POS: kr(f'{a} {b}')
ORD = [('mon eau', 'dlo an mwen'), ('ton chapeau', 'chapo a-w'), ('leur maison', 'kaz a yo'), ('notre jardin', 'jaden an nou'), ("la jarre d'Albè", 'ja a Albè')]
pages.append(rub('La règle du numéro', 'À moi, à toi, à elle', "Le français dit d'abord à qui : mon, ton, son. Le kréyòl montre la chose, puis son propriétaire.")
 + boite(12, 64, 118, 106, '<table class="pos"><tr><th>À qui ?</th><th>En kréyòl</th><th>En français</th></tr>' + ''.join(f'<tr><td>{a}</td><td><b class="kr">{b} <u>{c}</u></b></td><td>{d}</td></tr>' for a, b, c, d in POS) + '</table>', 'clair', 'padding:0;overflow:hidden')
 + boite(136, 64, 62, 106, f"<h2>Pour s'en souvenir</h2>{svg('-34 -72 68 78', so(0, 0, 1.0, True, BLEU), 'width:100%;height:42mm;display:block')}<p style='margin:2mm 0 0'>Pas de « mon » ni de « ma », pas de « son » ni de « sa » : la chose peut être ce qu'elle veut, le petit mot ne change pas.</p><p style='margin:2mm 0 0'>Une oreille fine entend le {KR('n')} : {KR('an mwen')}, {KR('an nou')}. Les autres disent {KR('a')}.</p>", 'jaune', 'font-size:12.4pt;line-height:1.27')
 + boite(12, 180, 90, 34, f"<h2>Et {KR('la')}, où va-t-il ?</h2><p style='margin:0'>Nulle part ! On dit {KR('so-la')}, le seau, ou {KR('so an mwen')}, mon seau. Pour commencer, choisissez l'un ou l'autre.</p>", 'clair', 'font-size:12.4pt;line-height:1.25')
 + boite(108, 180, 90, 34, f"<h2>Lu dans le corpus</h2><p style='margin:0'><b class='kr'>« {cite('Mi tan-mwen mi ta-w !')} »</b><br>Voici le mien, voici le tien ! <small>Corpus Potomitan.</small></p>", 'jaune', 'font-size:13pt;line-height:1.25')
 + boite(12, 224, 186, 57, '<h2><span class="cr">✎</span> Dites-le en kréyòl</h2><div class="duo2" style="row-gap:0">' + ''.join(f'<p class="lig" style="margin-bottom:1mm;min-height:8.4mm"><span style="width:38mm;white-space:nowrap">{i}. {a}</span><i></i></p>' for i, (a, _) in enumerate(ORD, 1)) + '</div>', 'exo'))
for _, s in ORD: kr(s)

# 7 six gestes
vg = lambda d: svg('-44 -46 88 52', d)
P1 = '#8E5532'
MAINS_ = f'<g transform="translate(-13 10) rotate(28) scale(1.8)">{main(0, 0, 0, P1, "ouverte")}</g><g transform="translate(13 10) rotate(-28) scale(1.8)">{main(0, 0, 0, "#7A4526", "ouverte", True)}</g>'
GES = [('bwè', 'boire', 'An ka bwè dlo.', 'Je bois de l\'eau.', ve(0, 2, 1.0)), ('lavé', 'laver', 'An ka lavé lanmen.', 'Je me lave les mains.', MAINS_ + ''.join(gout(a, b, .3) for a, b in ((-4, -28), (5, -24), (0, -14)))), ('ranpli', 'remplir', 'I ka ranpli so-la.', 'Il remplit le seau.', robine(10, -29, .5, 26) + so(1.5, 4, .62, True, BLEU)),
       ('wouzé', 'arroser', 'Titin ka wouzé jaden-la.', 'Titin arrose le jardin.', herbe(6, -6, 40, 12) + arozwa(-14, -4, .78)), ('koulé', 'couler', 'Dlo-la ka koulé.', "L'eau coule.", robine(4, -12, .9, 18)), ('bengné', 'se baigner', 'Ludo ka bengné.', 'Ludo se baigne.', '<path d="M-46-14Q-34-18-22-14T2-14T26-14T48-14V8H-46Z" fill="#4FB3C9"/>' + coiffe(LUDO, 0, 4, .56) + '<path d="M-46-6Q-34-10-22-6T2-6T26-6T48-6V8H-46Z" fill="#7FCBDA"/>' + fil('M-38-1q8-3 16 0M12 0q8-3 16 0', '#fff', 1))]
EX7 = [('Je bois.', 'An ka bwè.'), ('Il arrose.', 'I ka wouzé.'), ('Nous lavons.', 'Nou ka lavé.'), ('Elle remplit la jarre.', 'I ka ranpli ja-la.')]
pages.append(rub("Les verbes de l'eau", 'Six gestes, un robinet', "Dites la phrase en faisant le geste. Le corps se souvient mieux que les yeux.")
 + ''.join(f'<div class="et" style="left:{13+63*(i%3)}mm;top:{64+68*(i//3)}mm;width:58mm;height:62mm"><i>{i+1}</i>{vg(d)}<b class="kr">{kr(a)}</b>{b}<br><small style="white-space:nowrap">{KR(c)}</small><br><small>{f}</small></div>' for i, (a, b, c, f, d) in enumerate(GES))
 + boite(12, 208, 64, 73, f"<h2>Une expression</h2><p class='ph' style='font-size:20pt'>{kr('bwè dlo')}</p><p style='margin:1mm 0 0'>Mot à mot, « boire de l'eau ». Mais on le dit aussi de quelqu'un qui se la coule douce. À vous de deviner, au ton de la voix !</p>", 'jaune')
 + boite(82, 208, 116, 73, f'<h2><span class="cr">✎</span> Dites-le en kréyòl</h2><p>Souvenez-vous du petit {KR("ka")}, devant le verbe.</p>' + ''.join(f'<p class="lig" style="margin-bottom:1mm;min-height:9mm"><span style="width:46mm;white-space:nowrap">{i}. {a}</span><i></i></p>' for i, (a, _) in enumerate(EX7, 1)), 'exo'))
for _, s in EX7: kr(s)

# 8 les contraires
glas = ''.join(pose(f'M{a} {b}h7v6h-7Z', '#EAF8FB') for a, b in ((-8, -30), (1, -28)))
CTR = [('plen', 'plein', so(0, 0, .84, True, BLEU), 'vid', 'vide', so(0, 0, .84, False, BLEU)), ('cho', 'chaud', tasse(0, 0, .8), 'frèt', 'froid', ve(0, 0, .95) + glas),
       ('pwòp', 'propre', lenj(0, -40, 'chimiz', '#FFFDF5', 1.05), 'sal', 'sale', lenj(0, -40, 'chimiz', '#FFFDF5', 1.05) + ''.join(plat(d, '#8A5A2A', .85) for d in ('M-8-26q5-4 8 0q3 4-2 6q-6 2-6-6Z', 'M3-15q5-1 5 3q-2 4-6 2Z', 'M-6-12q3 0 2 3q-4 0-2-3Z'))), ('sèk', 'sec', lenj(0, -40, 'dra', '#F2B21E', .82), 'mouyé', 'mouillé', lenj(0, -40, 'dra', '#C98A12', .82) + ''.join(gout(a, 4 + b, .16) for a, b in ((-14, 0), (-4, 3), (7, 1), (16, 4))))]
EX8 = [('So-la plen.', 'So-la vid.'), ('Dlo-la frèt.', 'Dlo-la cho.'), ('Chimiz an mwen sal.', 'Chimiz an mwen pwòp.'), ('Dra-la mouyé.', 'Dra-la sèk.')]
def duo(i):
    a, b, d, a2, b2, d2 = CTR[i]; x, y = 12 + 95.5*(i % 2), 64 + 62*(i//2)
    im = lambda e: svg('-26 -52 52 62', e, 'width:100%;height:36mm;display:block;background:var(--or)')
    return boite(x, y, 90.5, 57, f'<div style="display:grid;grid-template-columns:1fr 1fr;gap:4mm;text-align:center">' + ''.join(f'<div>{im(e)}<b class="kr" style="font:700 20pt/1.1 Lora;display:block;margin-top:2mm">{kr(m)}</b>{f}</div>' for m, f, e in ((a, b, d), (a2, b2, d2))) + '</div>', ('clair', 'jaune', 'jaune', 'clair')[i])
pages.append(rub('Les contraires', 'Plein ou vide ?', "Huit mots, deux par deux : on retient mieux une paire qu'un mot tout seul.")
 + ''.join(duo(i) for i in range(4))
 + boite(12, 192, 70, 89, f"<h2>Et le verbe « être » ?</h2><p class='ph' style='font-size:20pt'>{kr('Dlo-la cho.')}</p><p style='margin:1mm 0 3mm'>« L'eau est chaude. » Le kréyòl ne met rien entre les deux.</p><p style='margin:0'>Pour dire non, {KR('pa')} suffit : {KR('Dlo-la pa cho.')}</p>", 'jaune')
 + boite(88, 192, 110, 89, '<h2><span class="cr">✎</span> Dites le contraire</h2>' + ''.join(f'<p class="lig" style="margin-bottom:2.4mm"><span style="width:50mm;white-space:nowrap">{i}. {KR(a)}</span><i></i></p>' for i, (a, _) in enumerate(EX8, 1)) + f"<p style='margin:3mm 0 0'>À deux : l'un dit un mot, l'autre répond le contraire. Le plus lent va chercher l'eau !</p>", 'exo'))
for a, b in EX8: kr(a), kr(b)

# 9-10 la grande image
D_ = dict(so=so(0, 0, 1.4, True, ROUGE), robine=robine(0, 0, 1.3), barik=barik(0, 0, 1.3), ja=ja(0, 0, 1.4), kuvet=kuvet(0, 0, 1.2), boutey=boutey_dlo(0, 0, 1.3), chimiz=lenj(0, -20, 'chimiz', '#F2B21E', 1.9), pye=pye_mango(0, 40, .8), mango=mango(0, -20, 1.9), panyen=panier(0, 20, 1.2, ''.join(mango(a, -46 + b, .62, c) for a, b, c in ((-16, 2, '#F2A81D'), (0, -3, '#E8932A'), (15, 1, '#F2B84B')))), kaz=ti_kaz(0, 30, 1.15), lapli=lapli(0, 0, 1.2))
CARTES = [('so', 'so', 'le seau', 'So a Titin plen.'), ('robine', 'robiné', 'le robinet', 'Fèmé robiné-la !'), ('barik', 'barik', 'le tonneau', 'Barik-la anba twati-la.'), ('ja', 'ja', 'la jarre', 'Dlo a ja-la frèt.'),
          ('kuvet', 'kuvèt', 'la cuvette', 'An ka lavé chimiz-la.'), ('boutey', 'boutèy', 'la bouteille', 'Sé boutèy an mwen !'), ('chimiz', 'chimiz', 'la chemise', 'Chimiz a Ludo jòn.'), ('pye', 'pyé-mango', 'le manguier', 'Pyé-mango-la gwo.'),
          ('mango', 'mango', 'la mangue', 'Mango-lasa dous !'), ('panyen', 'pannyé', 'le panier', 'Pannyé a Titin plen.'), ('kaz', 'kaz', 'la case', 'Sé kaz a Titin.'), ('lapli', 'lapli', 'la pluie', 'Lapli ka tonbé.')]
from jeux import *
D = D_
COUCHES9 = ['<path d="M0 0H186V120H0Z" fill="#BFE0EA"/><path d="M0 0H186V60H0Z" fill="#DCEFF3" opacity=".6"/><path d="M0 74Q40 58 92 68T186 62V120H0Z" fill="#8FBF6A"/><path d="M0 90Q50 84 100 89T186 86V182H0Z" fill="#C98F4A"/><path d="M0 90Q50 84 100 89T186 86V92Q140 89 100 94T0 95Z" fill="#E2B274"/>',
    ('lapli', 158, 46, 34, dict(ombre=False)), ('kaz', 47, 98, 70, dict(l=84, dy=6)), ('pye', 148, 106, 70, dict(l=74, dy=8)), fil('M84 60Q108 68 126 58', '#6B4A26', 1), ('chimiz', 110, 88, 26, dict(ombre=False)),
    ('barik', 92, 122, 36), ('robine', 22, 134, 24, dict(ombre=False, dy=-1)), ('so', 20, 158, 26), ('ja', 58, 142, 30), ('kuvet', 92, 160, 21, dict(l=44)), ('boutey', 126, 142, 26), ('panyen', 158, 160, 32), ('mango', 126, 170, 13)]
pages.append(grande_image('La grande image : la cour de Man Titin', CARTES, D, 11, 'traversee', COUCHES9, haut=60))
pages.append(verifier(CARTES, D, 11, f"""L'un montre un objet de la page. {KR('Sé ta kimoun ?')} C'est à qui ? L'autre invente : {KR('Sé ta Albè !')} C'est à Albè !"""))

# 11 an tan lontan. Le fond vient du livre de Medhi, p. 78 (magazine/LIEUX.md) : les faits, redits avec nos mots.
CHER = [("La vieille dame s'appuie dessus", 'on baton'), ('Deux grands, au-dessus de la place', 'dé pyébwa'), ("Une fillette le tient, à gauche", 'on so'), ('Toute une rangée, au fond', 'kaz')]
pages.append(rub('An tan lontan', "L'eau était dans la rue", "Pas de robinet dans la case. Pour boire, pour cuire, pour laver, il fallait sortir.")
 + photo('fontaine', 12, 62, 126, 83.8, "« Pointe-à-Pitre. Devant la Fontaine publique ».")
 + photo('fontaine-detail', 144, 62, 54, 74.1, 'Le détail : tout se porte sur la tête.')
 + boite(12, 158, 90, 76, """<h2>Regardez bien</h2><p>Des enfants, des femmes, une vieille dame et sa canne. Par terre et dans les mains, des seaux. Sur les têtes, de grandes charges : une main suffit à les tenir, et le dos reste droit.</p><p style="margin:0">Personne ne bouge. Le photographe a demandé d'attendre, et l'eau attendra aussi.</p>""", 'jaune', 'font-size:12.8pt;line-height:1.28')
 + boite(108, 154, 90, 80, """<h2>La vie en ce temps-là</h2><p>L'eau courante est rare. La fontaine est le rendez-vous des femmes et des enfants : on y fait la queue, on s'y donne les nouvelles, on s'y bouscule aussi.</p><p>Loin d'elle, on garde l'eau de pluie dans des citernes et des tonneaux, ou l'on puise à la mare. À la maison, la jarre la tient fraîche.</p><p style="margin:0">Porter l'eau était un travail, souvent celui d'enfants pauvres. Certains la vendaient.</p>""", 'clair', 'font-size:12.4pt;line-height:1.27')
 + boite(12, 241, 186, 35, '<h2><span class="cr">✎</span> Trouvez-les sur la photo, et nommez-les en kréyòl</h2><div class="duo2" style="row-gap:0">' + ''.join(f'<p class="lig" style="margin:0;min-height:8.4mm;font-size:12pt"><span style="width:auto;white-space:nowrap">{i}. {a}</span><i></i></p>' for i, (a, _) in enumerate(CHER, 1)) + '</div>', 'exo', 'padding-top:5mm;padding-bottom:1.6mm')
 + '<div class="b" style="left:12mm;top:279mm;width:134mm;font-size:7.6pt;line-height:1.25;color:#4A4234">Photo : carte postale ancienne, et un détail. D\'après « Scènes des Antilles antan lontan », HC Éditions, 2009, page 78.</div>')
for _, s in CHER: kr(s)

# 12 la plante du mois. Chaque fait a sa source dans LIEUX.md.
PLA = [('pyé-mango', 'le manguier'), ('mango', 'la mangue'), ('fèy', 'la feuille'), ('lonbraj', "l'ombre"), ('grenn', 'le noyau, la graine'), ('dous', 'doux, sucré')]
PEX = [("l'ombre", 'lonbraj'), ('la mangue', 'mango'), ('la feuille', 'fèy'), ('sucré', 'dous')]
pages.append(rub('La plante du mois', 'Pyé-mango, le manguier', "En juin, il suffit d'attendre dessous. Mais pas trop longtemps : ça tombe.", h=44, pos='50% 40%')
 + fenetre(12, 66, 186, 70, 'grande_vigie', '<path d="M0 0H186V70H0Z" fill="#CFE8EE" opacity=".55"/>' + herbe(-2, 56, 190, 16) + pye_mango(56, 66, .56) + '<circle cx="146" cy="35" r="30" fill="#10202A" opacity=".22"/><circle cx="146" cy="34.2" r="30" fill="#F3E3BC"/>' + mango(136, 22, .92) + mango(158, 26, .82, '#E8932A', 0, '#5C9C55'), '50% 70%')
 + etq('mango', 'deux couleurs, un fruit', 121, 121, 50)
 + boite(12, 148, 112, 62, """<h2>Venu de loin, chez lui partout</h2><p>Le manguier est arrivé d'Asie il y a des siècles. Il a gardé ses habitudes : il fleurit au sec, et mûrit quand il fait chaud. En Guadeloupe, l'essentiel de la récolte tombe en juin et en juillet.</p><p style="margin:0">Sur les marchés, la plus demandée s'appelle Julie. Mais il en existe beaucoup d'autres : à Vieux-Habitants, un verger de chercheurs en a réuni environ cent vingt sortes.</p>""", 'clair', 'font-size:12.6pt;line-height:1.27')
 + boite(130, 148, 68, 62, "<h2>Les mots de l'arbre</h2><table class=\"voc\">" + ''.join(f'<tr><td>{kr(a)}</td><td>{b}</td></tr>' for a, b in PLA) + '</table>', 'jaune vserre', 'font-size:12pt')
 + boite(12, 216, 186, 32, f"""<h2>Ce mois-ci</h2><p style="margin:0"><b class="kr" style="font-size:15pt">{kr('Mango a-w mi ? Ban-mwen yonn, souplé !')}</b><br>Tes mangues sont mûres ? Donne-m'en une, s'il te plaît ! En juin, la réponse est souvent oui : l'arbre du voisin en donne toujours trop.</p>""", 'clair', 'font-size:12.4pt;line-height:1.25')
 + boite(12, 255, 186, 26, '<h2><span class="cr">✎</span> Cachez la liste, et retrouvez les mots</h2><div class="duo2" style="row-gap:0">' + ''.join(f'<p class="lig" style="margin:0"><span style="width:30mm">{i}. {a}</span><i></i></p>' for i, (a, _) in enumerate(PEX, 1)) + '</div>', 'exo', 'padding-top:5mm;padding-bottom:1.2mm'))
for _, s in PEX: kr(s)

# 13 l'animal du mois. Pas d'yeux sur l'animal (règle du propriétaire).
GOU = [('wasou', "l'ouassou"), ('rivyè', 'la rivière'), ('wòch', 'la roche'), ('dlo', "l'eau"), ('lanmè', 'la mer'), ('gwo', 'gros, grand'), ('vyé', 'vieux')]
GVF = [("Le vrai ouassou est un animal d'ici.", True), ('Il ne quitte jamais la rivière, même tout petit.', False), ('Il peut dépasser trente centimètres.', True), ("L'ouassou d'élevage est toujours le même animal.", False)]
FOND = '<path d="M0 0H186V70H0Z" fill="#2E8C9C" opacity=".72"/>' + ''.join(fil(f'M{a} {b}q8-3 16 0', '#D9F2F6', .8, .7) for a, b in ((10, 9), (52, 14), (96, 7), (150, 12), (30, 24), (120, 22))) + '<path d="M-2 58Q50 50 96 55T190 52V74H-2Z" fill="#8A7A5C"/>' + ''.join(pose(f'M{a-r} {b}C{a-r} {b-r*.9:.1f} {a+r} {b-r*.9:.1f} {a+r} {b}Q{a} {b+r*.3:.1f} {a-r} {b}Z', c) for a, b, r, c in ((14, 62, 17, '#6B6456'), (170, 60, 20, '#726A5A'), (138, 66, 11, '#857B68'), (44, 68, 10, '#7D7462')))
pages.append(rub("L'animal du mois", 'Wasou, le roi des sources', "La plus grande crevette de nos rivières. Elle a des pinces, des rayures, et un titre de noblesse.", h=44, pos='50% 60%')
 + fenetre(12, 66, 186, 70, 'saut_lezarde', FOND + wasou(84, 60, 1.22), '50% 100%')
 + etq('wasou', 'et ses deux longues pinces', 18, 72, 52)
 + boite(12, 148, 108, 62, """<h2>De la rivière à la mer</h2><p>On traduit souvent son nom par « roi des sources ». Il viendrait des premiers habitants de l'île, les Kalinagos. Sans ses pinces, l'animal peut dépasser trente centimètres.</p><p>Ses petits ne grandissent pas dans l'eau douce : le courant les emporte vers la mer. Quelques mois plus tard, minuscules, ils remontent toute la rivière.</p><p style="margin:0">Une cascade barre la route ? L'ouassou sort de l'eau, et la contourne.</p>""", 'clair', 'font-size:12.2pt;line-height:1.25')
 + boite(126, 148, 72, 62, "<h2>Les mots de la rivière</h2><table class=\"voc\">" + ''.join(f'<tr><td>{kr(a)}</td><td>{b}</td></tr>' for a, b in GOU) + '</table>', 'jaune vserre', 'font-size:11.6pt')
 + boite(12, 216, 186, 21, """<h2>Et dans l'assiette ?</h2><p style="margin:0">Celui des élevages est le plus souvent un cousin venu d'Asie. Le nôtre est devenu fragile : laissez-le remonter.</p>""", 'jaune', 'font-size:12.8pt;line-height:1.25')
 + boite(12, 243, 186, 38, '<h2><span class="cr">✎</span> Vrai ou faux ?</h2><table class="vf" style="font-size:11.4pt"><tr><th></th><th>vrai</th><th>faux</th></tr>' + ''.join(f'<tr><td>{i}. {q}</td><td><i></i></td><td><i></i></td></tr>' for i, (q, _) in enumerate(GVF, 1)) + '</table>', 'exo vserre'))

# 14-15 lecture
TXT = ['Dimanch bonmaten. Nina ka ouvè robiné-la. Ayen ! Dlo-la pa ka koulé.', 'Nina ka pran dé so vid. I ka ay aka Man Titin.', '« Bonjou, Titin ! Pa ni dlo an kaz an mwen. » « Antré ! Gadé barik an mwen : i plen ! »', 'Barik a Man Titin anba twati-la. Lè lapli ka tonbé, i ka ranpli.', 'Ludo ka rivé osi, èvè on boutèy vid. « É mwen ? » Tout moun ka ri.', 'Nina ka viré an kaz a-y. Robiné-la ka koulé ! Nina ka fèmé-y, é i ka wouzé jaden a-y èvè dlo a Titin.']
GLO = [('bonmaten', 'le matin'), ('ouvè', 'ouvrir'), ('ayen', 'rien'), ('aka', 'chez'), ('twati', 'le toit'), ('lè', 'quand'), ('tonbé', 'tomber'), ('rivé', 'arriver'), ('ri', 'rire'), ('viré', 'revenir'), ('fèmé', 'fermer'), ('jaden', 'le jardin')]
VF = [("L'histoire se passe un dimanche.", True), ('Nina a de l\'eau chez elle le matin.', False), ('Le tonneau de Titin est plein.', True), ('Il se remplit avec le robinet.', False), ('Ludo apporte une bouteille vide.', True), ("Nina jette l'eau de Titin.", False)]
pages.append(rub('La lecture', 'Pas une goutte', h=112, corps='<path d="M0 62Q50 56 105 60T212 58V114H0Z" fill="#7DB548"/>' + ti_kaz(146, 98, 1.08) + '<path d="M-2 95Q50 90 106 95T212 93V114H-2Z" fill="#C98F4A"/>' + barik(107, 105, .72) + so(80, 110, .5, False, BLEU) + coiffe(NINA, 48, 77, .74) + coiffe(TITIN, 180, 80, .74, True, 'salut'), pos='50% 60%').replace('@D@', 'grande_vigie') + boite(12, 122, 116, 160, ''.join(f'<p style="margin-bottom:3.4mm;font-size:16.4pt">{kr(t)}</p>' for t in TXT), 'lect')
 + boite(136, 126, 62, 146, '<h2>Les mots nouveaux</h2><table class="voc">' + ''.join(f'<tr><td>{kr(a)}</td><td>{b}</td></tr>' for a, b in GLO) + '</table>', 'clair glos', 'font-size:12.4pt'))
pages.append(bandeau(94, corps='<path d="M-2 76Q50 72 106 75T212 72V96H-2Z" fill="#C98F4A"/>' + so(40, 88, .9, False, BLEU) + so(78, 90, .9, True, ROUGE) + barik(122, 88, 1.0) + boutey_dlo(162, 88, .8), pos='50% 60%').replace('@D@', 'ilet_gosier')
 + boite(12, 104, 186, 74, '<h2><span class="cr">✎</span> Avez-vous tout compris ?</h2><table class="vf"><tr><th></th><th>vrai</th><th>faux</th></tr>' + ''.join(f'<tr><td>{i}. {q}</td><td><i></i></td><td><i></i></td></tr>' for i, (q, _) in enumerate(VF, 1)) + '</table>', 'exo')
 + boite(12, 188, 104, 93, '<h2><span class="cr">✎</span> Et chez vous ?</h2><p>À qui sont les choses autour de vous ? Terminez les phrases, avec un nom ou un petit mot de la page 6.</p>' + ''.join(f'<p class="lig">{KR(a)} <i></i></p>' for a in ['Kaz-lasa, sé kaz', 'Tab-lasa, sé tab', 'Boutèy-lasa, sé boutèy']), 'exo')
 + boite(122, 188, 76, 93, f"<h2>Demander un service</h2><p>{KR('Ou pé ban-mwen dlo, souplé ?')}<br>Tu peux me donner de l'eau, s'il te plaît ?</p><p>{KR('An swèf !')}<br>J'ai soif !</p><p>{KR('Mi on vè dlo.')}<br>Voici un verre d'eau.</p><p style='margin:0'>Un verre d'eau ne se refuse à personne. Apprenez au moins ces trois phrases.</p>", 'jaune', 'font-size:13pt;line-height:1.27'))

# 16 mémoire du pays. Chaque fait a sa source dans LIEUX.md.
import memoire; memoire.brancher()
KARU = [('notre pays', 'péyi an nou'), ('leur eau', 'dlo a yo'), ('son nom', 'non a-y'), ('ma rivière', 'rivyè an mwen')]
pages.append(memoire.page('Karukera, un nom, une île', "Avant « Guadeloupe », l'île avait déjà un nom. Il parle peut-être d'eau.",
    ('sofaia', memoire.ile_d_avant() + '<path d="M-2 66.6Q50 64 94 66.6T190 66V82H-2Z" fill="#3D93A8"/><path d="M-2 74Q40 71 90 74T190 73V82H-2Z" fill="#2E7F9B"/>' + memoire.pirogue(66, 68, .62)),
    [('rivyè', 'la rivière', 142, 113, 27), ('kannòt', 'la pirogue', 98, 122, 30)],
    ('Les premiers à la nommer', "<p>Les <b>Kalinagos</b> vivaient ici, avec leurs jardins, leurs pirogues et leur langue. Leur nom pour l'île nous est venu sous la forme <b>Karukera</b>.</p><p>On le traduit souvent par « l'île aux belles eaux ». D'autres lisent « la terre aux gommiers », l'arbre des pirogues. Personne n'en est sûr.</p><p style='margin:0'>En novembre 1493, Christophe Colomb arrive. Il la nomme Guadeloupe, comme un sanctuaire d'Espagne.</p>"),
    [('péyi', 'le pays'), ('non', 'le nom'), ('dlo', "l'eau"), ('rivyè', 'la rivière'), ('mòn', 'le morne'), ('kannòt', 'le canot'), ('pyébwa', "l'arbre")],
    ('Ils sont toujours là', "<p>Pas seulement dans les musées : à la Dominique, l'île voisine, plus de deux mille Kalinagos vivent sur leur territoire.</p><p style='margin:0'>Par temps clair, on voit leur île depuis le sud de la nôtre.</p>"),
    ("À qui ? Voyez page 6", ''.join(f'<p class="lig" style="margin:0;font-size:12pt;min-height:9.2mm;flex-wrap:nowrap"><span style="width:auto;white-space:nowrap">{i}. {a}</span><i></i></p>' for i, (a, _) in enumerate(KARU, 1)) + '<p style="margin:1.4mm 0 0;font-size:10.8pt">La chose devant, son propriétaire derrière.</p>'),
    ' '.join(f'{i}. {KR(r)}.' for i, (_, r) in enumerate(KARU, 1)), corps='12.2pt'))
pages[13] += memoire.saviez(12, 242, 118, 39, 38, '#BFE0E6', '<path d="M-2 31Q18 28 40 31V41H-2Z" fill="#3FA6C0"/>' + memoire.libellule(18, 15, .5, -24),
    "<p>Avant de voler, la libellule vit sous l'eau, des mois ou des années. Elle y mange, entre autres, des larves de moustiques.</p><p style='margin:0'>On en compte 38 espèces en Guadeloupe.</p>", '11.8pt')
# 17 mots croisés
DEF = dict(SO='On le porte par son anse', ROBINÉ="On l'ouvre, puis on le ferme", BARIK='Sous le toit de Titin', LAPLI='Elle le remplit', RIVYÈ="Le chemin de l'ouassou", WASOU='Le roi des sources', MANGO='Le fruit de juin', WOUZÉ='Donner à boire au jardin', BENGNÉ='Ludo le fait, page 7', PLEN='Le contraire de vide', BOUTÈY='Ludo apporte la sienne, vide')
for w in DEF: kr(w.lower())
GX, PX_, LX, HX = croise(DEF); num = numeros(PX_); assert len(PX_) == len(DEF) == 11, len(PX_)
OUI = lambda l: num_l('vrai' if v else 'faux' for _, v in l)
sol_ = S('Page 3', num_l(w for _, w in DEV)) + S('Page 5', num_l(l for _, l in REP)) + S('Page 6', num_l(s for _, s in ORD)) + S('Page 7', num_l(s for _, s in EX7)) + S('Page 8', num_l(s for _, s in EX8)) + S('Page 11', num_l(s for _, s in CHER)) + S('Page 12', num_l(s for _, s in PEX)) + S('Page 13', OUI(GVF)) + S('Page 15', OUI(VF))
EC = min(9.6, 94 / LX, 92 / HX); L2 = min(54, 56*LX/HX)
pages.append(rub('Mots croisés', 'Onze mots du numéro', f'Avec les accents : {KR("é")} comme dans « été », {KR("è")} comme dans « mère », {KR("ò")} comme dans « or ».')
 + boite(12, 62, 100, 106, svg(f'-.5 -.5 {LX*10+1} {HX*10+1}', grille_croisee(GX, num), f'width:{LX*EC:.1f}mm;height:{HX*EC:.1f}mm;margin:0 auto'), 'cx')
 + boite(118, 64, 80, 104, '<h3>Horizontalement</h3>' + definitions(DEF, PX_, num, 'h') + '<h3 style="margin-top:3mm">Verticalement</h3>' + definitions(DEF, PX_, num, 'v'), 'clair df dfp', 'font-size:12.4pt')
 + boite(12, 174, 186, 107, '<h2>Les solutions</h2><div class="solp"><div>' + sol_ + '</div><div><h3>Page 17, à l\'envers</h3>' + svg(f'-.5 -.5 {LX*10+1} {HX*10+1}', grille_croisee(GX, num, True), f'width:{L2:.1f}mm;height:{L2*HX/LX:.1f}mm;transform:rotate(180deg)') + '</div></div>', 'jaune'))

# 18 la carte du numéro : le mot même du mois, facile à gagner (et la page le dit)
carte_du_numero('dlo', 'chassecroise', 2, commune=True)
pages.append(rub('La carte du numéro', "Dlo, et l'îlet du Gosier", h=106, pos='0% 60%').replace('@D@', 'ilet_gosier')
 + carte_lue('dlo', 136, 42, 50, ('force', 'scene', 'nom', 'jeu', 'etoiles'))
 + legende(120, [('Le nombre : 3', 'Ses trois lettres.'), ('La scène', "L'îlet et son phare."), ('Le mot', KR('dlo')), ('Le jeu', 'Mo an plas.'), ('Une étoile', 'Courante.')], '10.6pt')
 + boite(12, 141, 122, 68, f"""<h2>De l'eau tout autour</h2><p>L'îlet est à quelques centaines de mètres de la plage : on y va en bateau ou en kayak. Il a du sable, des arbres et un phare, mais pas un habitant.</p><p>Devant lui, tant d'eau, et rien à boire ! Le kréyòl emploie pourtant le même mot, {KR('dlo')}, pour le verre et pour la vague. Quand il faut choisir, on précise : {KR('dlo lanmè')}, l'eau de mer.</p><p style="margin:0">La phrase de la carte parle d'un temps où les poissons faisaient confiance à l'eau.</p>""", 'clair', 'font-size:12.2pt;line-height:1.26')
 + boite(140, 141, 58, 68, "<h2>Une goutte, un dessin</h2><p>Sur la carte, le métal a pris la forme du mot : une goutte.</p><p style='margin:0'>Dans la vraie eau de l'îlet, regardez les pélicans plonger. Ce sont eux, les « grands gosiers », qui auraient donné son nom à la commune.</p>", 'jaune', 'font-size:12.4pt;line-height:1.27')
 + boite(12, 217, 90, 40, f"""<h2>À retenir</h2><p style='margin:0'>{KR('Ban-mwen dlo, souplé.')}<br>Donne-moi de l'eau, s'il te plaît.</p><p style='margin:1.6mm 0 0'>{KR('Mi dlo a-w !')}<br>Voici ton eau !</p>""", 'jaune', 'font-size:11.8pt;line-height:1.25')
 + boite(108, 217, 90, 40, "<h2>Où la gagner</h2><p style='margin:0'>Dans l'application, ouvrez l'onglet <b>Jé</b>, puis <b>Mo an plas</b>, niveau Normal. Elle n'est pas rare : c'est une carte pour commencer.</p>", 'clair', 'font-size:12pt')
 + boite(12, 265, 186, 16, f"<h2>Une pause jeu, à deux</h2><p style='margin:0;font-size:11.8pt;line-height:1.2'>Montrez un objet : {KR('Sé ta kimoun ?')} Répondez sans hésiter : {KR('Sé tan-mwen !')} ou {KR('Sé ta-w !')} Trois secondes, pas plus.</p>", 'jaune'))

# 19 le calendrier, 20 l'application : le nombre de touches est compté par clavier.js (docs/simulateur.html), à recompter si la phrase change
PHRASE = 'An ka vini èvè dlo !'
import agenda; agenda.brancher()
pages.append(agenda.page('a1-n07'))
pages.append(promo('a1-n07', 'fontaine_marche_haut', "Plus d'eau ?<br>Écrivez-le.", 'Le clavier connaît les mots de la maison, et vous souffle la suite.',
    'Nina', svg('-16.5 -60 34 34', pp(NINA, 0, 0, 1)), f'<p class="kr">{kr("Pa ni dlo an kaz an mwen !")}</p>', kr('An ka vini') + ' <u>èv</u>',
    f'<p>Nina n\'a plus d\'eau. Répondez-lui que vous arrivez :</p><p>{KR(PHRASE)}</p><ol><li>Tapez les premières lettres.</li><li>Touchez le mot dès qu\'il apparaît.</li><li>Recommencez avec {KR("so")}, puis {KR("boutèy")}.</li></ol>', 11, PHRASE,
    '<p><b>Le mois prochain :</b> la course de canots</p><p>famibelle.github.io/KreyolKeyb</p>', pos='30% 100%'))

SUITE = [('', ''), ('', ''), ('ilet_gosier', 'Nommer'), ('fontaine_marche', 'Lire'), ('', 'Répondre'), ('fontaine_marche_peu_commun', 'Comprendre'), ('grande_anse', 'Bouger'), ('sofaia', 'Comparer'), ('', 'Chercher'), ('', 'Réviser'),
         ('fontaine_marche', 'Regarder'), ('grande_vigie', 'Planter'), ('saut_lezarde', 'Observer'), ('grande_vigie', 'Lire'), ('ilet_gosier', 'Écrire'), ('sofaia', 'Jouer'), ('ilet_gosier', 'Découvrir'), ('', 'Sortir'), ('', '')]
SUITE.insert(15, ('sofaia', 'Se souvenir'))
ecrire(ICI, pages, 'Klavyé Kréyòl A1, n° 7', SUITE, numeros=range(1, 21))
