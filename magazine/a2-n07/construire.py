#!/usr/bin/env python3
"""Numéro 7 du magazine pour adultes qui avancent (A2), le linge et le fer : écrit index.html (21 pages A4).

    python3 magazine/fabriquer.py a2-n07

Tout texte en kréyòl passe par kr() ; les solutions sortent des mêmes données que les exercices.
"""
import sys
from pathlib import Path
ICI = Path(__file__).resolve().parent
sys.path.insert(0, str(ICI.parent))
from adultes import *
import adultes as A_
import jeux; jeux.brancher()
from dlo import *
from dlo import _hab, _g
from lakaz import tab, chez, kawo, ti_kaz, pot, finet
from nature import herbe
from antan import photo, reponses
from personnages import main
pages = []
A_.CSS += '''
.graj{color:#C41627;font-weight:700}
.py{flex:1;margin:0 0 3mm!important}.py b{font:700 24pt/1 Lora;color:#C41627;margin-right:2mm}
.som{padding:.2mm 0!important}.som>b{height:8.2mm}.som>div{line-height:1.12}.som strong{font-size:11.6pt}.som div span{font-size:10pt}
.etq{position:absolute;text-align:center;white-space:nowrap;font-size:10.4pt;line-height:1.2;background:#FFFDF5;padding:1.2mm 0 1.4mm;box-shadow:.4mm .7mm 0 rgba(16,32,42,.3)}.etq b{display:block;font-size:15pt}
.vserre .voc td{padding:.95mm 0}.vserre .vf td,.vserre .vf th{padding:.6mm}.voc td+td{padding-left:2mm}
.deux{width:100%;border-collapse:collapse;font-size:13pt;line-height:1.22}.deux td{padding:1.7mm 2mm 1.7mm 0;border-top:.25mm solid var(--fil);width:50%;vertical-align:top}.deux tr:first-child td{border:0}
.rep4 p{display:flex;gap:4mm;align-items:center;margin:0 0 2.2mm;font-size:13.4pt}.rep4 i{width:9mm;height:9mm;border:.45mm solid #3E2910;flex:none}
.et{position:absolute;box-sizing:border-box;background:#FFFDF5;box-shadow:.4mm .8mm 1mm rgba(16,32,42,.3);padding:2.4mm 3mm;text-align:center;line-height:1.2}.et svg{display:block;width:100%;height:29mm;background:var(--or)}.et p{font-size:14.4pt;margin:1.6mm 0 .6mm;line-height:1.15}.et small{font-size:11.4pt;color:#4A4234}
.et>i{position:absolute;left:-1.6mm;top:-1.6mm;width:10mm;height:10mm;background:var(--acc);color:#fff;font:700 16pt/9.6mm Lora;z-index:2}
'''
SUJETS.update({'Je faisais, je fais': ('bulle', '#C41627', 24), 'Le linge, hier et ce matin': ('loupe', '#0E5C73', 25), 'La lessive en six gestes': ('boutey', '#2F8FB8', 27), "Qu'est-ce que tu portes ?": ('crayon', '#E8A02E', 25), 'Onze mots du numéro': ('crayon', '#E8A02E', 25)})
def coiffe(qui, x, y, k, inv=False, geste='bas'): return f'<g transform="translate({x} {y}) scale({-k if inv else k} {k})">{perso(qui, 0, 0, 1, geste=geste)}</g>'
def etq(m, f, x, y, w): return f'<div class="etq" style="left:{x}mm;top:{y}mm;width:{w}mm">{KR(m)}{f}</div>'
JO, RO, BL, VE, CR = '#F2B21E', '#C41627', '#2E8FB3', '#3E8E6A', '#FFFDF5'

# 1 couverture
pages.append(couverture(('#7A2F52', '#FFD97A', '#FFF6EE'), 'Niveau A2', 'Le magazine pour avancer en kréyòl guadeloupéen', 'N° 7 · Mensuel · Gratuit', 'Le linge et le fer', ['Raconter ce que l\'on faisait autrefois', 'Une lessive en six gestes', 'An tan lontan : la blanchisseuse et son fer'], 'riviere_peres_haut_peu_commun', 74,
    kod_lenj(-6, 216, 150, 1.55, [(.13, 'chimiz', JO), (.33, 'wob', RO), (.56, 'dra', CR), (.8, 'pantalon', BL), (.94, 'sèvyèt', VE)], 7) + '<ellipse cx="105" cy="285" rx="84" ry="7" fill="#10202A" opacity=".36" filter="url(#uflou)"/>' + kuvet(105, 284, 1.72)))

# 2 édito et sommaire
SOM = [(3, 'Par message', 'Mon drap est rose !'), (4, 'Une scène, six répliques', 'À la rivière'), (6, 'La règle du numéro', 'Je faisais, je fais'), (7, 'Comparer', 'Le linge, hier et ce matin'), (8, 'Dire comment on fait', 'La lessive en six gestes'),
       (9, "Le jeu de l'oie", "De la cuvette à l'armoire"), (11, 'Décrire un vêtement', "Qu'est-ce que tu portes ?"), (12, 'Lecture', 'La tache'), (14, 'An tan lontan', 'La blanchisseuse'), (16, 'La plante du mois', "Le savonnier, l'arbre à savon"), (17, "L'animal du mois", 'Rakoun, le raton laveur'),
       (18, 'Mémoire du pays', "Le vétiver, l'odeur des armoires"), (19, 'Mots croisés et solutions', 'Onze mots du numéro'), (20, 'La carte du numéro', 'Lenj, à la fontaine'), (21, 'À ne pas rater', 'Le calendrier de juin'), (22, 'Notre application', 'Le défi du mois')]
for w in ('Rakoun', 'Lenj'): kr(w)
pages.append('<div class="colonne">' + decor('riviere_peres', 'width:100%;height:100%;display:block', '40% 100%') + svg('0 0 70 297', kod_lenj(-4, 74, 214, .62, [(.3, 'chimiz', JO), (.68, 'wob', RO)], 3) + coiffe(TITIN, 35, 293, .92), 'position:absolute;inset:0;width:70mm;height:297mm') + '</div>' + boite(76, 16, 122, 54, f'<div class="moien">{kr("Ka ou té ka fè ?")}</div><p class="gd">« Que faisais-tu ? » La question ouvre les souvenirs. Ce mois-ci, Man Titin raconte la lessive d\'autrefois, à la rivière, puis le fer chauffé au charbon. Et vous apprenez à dire ce que l\'on faisait tous les jours.</p>')
 + boite(76, 68, 122, 156, ''.join(f'<div class="som"><b><span>{p}</span></b><div><strong>{t}</strong><span>{s}</span></div></div>' for p, t, s in SOM), 'serre quinze')
 + boite(10, 18, 52, 96, "<h2>Vous saurez</h2><ul><li>dire ce que l'on faisait</li><li>comparer hier et aujourd'hui</li><li>expliquer une lessive</li><li>décrire un vêtement</li></ul>", 'clair')
 + boite(10, 122, 52, 72, '<h2>Mode d\'emploi</h2><p><b class="kc">En rouge</b>, le kréyòl. Lisez-le à voix haute.</p><p>Le crayon <span class="cr">✎</span> signale un exercice. Solutions page 19.</p>', 'clair')
 + mentions(227, 56, SOURCES, 'Lora et Source Sans 3', 76, 122, 'oursclair'))

# 3 par message
SMS = [('g', 'Nina ! An ni on gwo pwoblèm.', "Nina ! J'ai un gros problème."), ('d', 'Ka ki rivé-w ?', "Qu'est-ce qui t'est arrivé ?"),
       ('g', 'An lavé on chimiz wouj èvè dra blan an mwen.', "J'ai lavé une chemise rouge avec mon drap blanc."), ('d', 'Woy ! É alè dra-la wòz ?', 'Oh ! Et maintenant le drap est rose ?'),
       ('g', 'Wi... Ka an dwèt fè ?', 'Oui... Que dois-je faire ?'), ('d', 'Ay vwè Titin ! Lontan, i té ka lavé lenj a tout moun.', 'Va voir Titin ! Autrefois, elle lavait le linge de tout le monde.')]
QA3 = [('A un drap rose.', 'L'), ('Pose une question.', 'NL'), ('Donne un conseil.', 'N'), ('Autrefois, lavait beaucoup.', 'T')]
MOM = [('lenj', 'le linge'), ('dra', 'le drap'), ('chimiz', 'la chemise'), ('wòb', 'la robe'), ('pantalon', 'le pantalon'), ('sèvyèt', 'la serviette')]
pages.append(rub('Par message', 'Mon drap est rose !', "Ludo a fait sa lessive tout seul. Lisez à deux voix, puis changez de rôle.")
 + boite(12, 60, 186, 122, ''.join(f'<p class="{q}">{kr(a)}<small>{b}</small></p>' for q, a, b in SMS), 'sms')
 + boite(12, 192, 90, 88, '<h2>Dans le panier</h2><table class="voc">' + ''.join(f'<tr><td>{kr(a)}</td><td>{b}</td></tr>' for a, b in MOM) + '</table>', 'clair')
 + boite(108, 192, 90, 88, '<h2><span class="cr">✎</span> Qui ?</h2><p>Écrivez <b>N</b> pour Nina, <b>L</b> pour Ludo, <b>T</b> pour Titin. Une ligne a deux réponses.</p>' + ''.join(f'<p class="lig" style="margin:0;flex-wrap:nowrap;min-height:9mm"><span style="width:62mm;flex:none">{i}. {a}</span> <i></i></p>' for i, (a, _) in enumerate(QA3, 1)), 'exo', 'font-size:12.6pt;line-height:1.26'))

# 4-5 la scène : au bord de la rivière
PAN = [('g', TITIN, 'Lontan, nou té ka lavé lenj isidan.', 'Autrefois, nous lavions le linge ici.'), ('d', NINA, 'An rivyè-la ? Ki jan ?', 'Dans la rivière ? Comment ?'),
       ('g', TITIN, 'Nou té ka bat lenj-la asi wòch-la !', 'Nous battions le linge sur la roche !'), ('d', LUDO, 'É zòt pa té ka las ?', "Et vous n'étiez pas fatiguées ?"),
       ('g', TITIN, 'Wi ! Mé nou té ka chanté.', 'Si ! Mais nous chantions.'), ('d', LUDO, 'An pito machin an mwen !', 'Je préfère ma machine !')]
def case(i):
    cote, qui, t, f = PAN[i]; y = 60; autre = LUDO if i > 2 else NINA
    sol = '<path d="M-2 57Q45 53 92 57V68H-2Z" fill="#B9925A"/>'
    deco = sol + (pose('M34 64C34 56 40 53 47 54C54 53 59 57 59 64Z', '#8A8478') + _g(_hab('dra', CR), 46, 52.4, .36) if i in (2, 3) else kuvet(46, 64, .42))
    return pan(i + 1, cote, kr(t), f, 'riviere_peres_peu_commun', deco + coiffe(TITIN, 18, y, .72, geste={0: 'montrer', 2: 'parler', 4: 'parler'}.get(i, 'bas')) + coiffe(autre, 73, y, .72, True, 'parler' if i % 2 else 'bas'), (18, y, .72) if cote == 'g' else (73, y, .72), '30% 60%', 20)
pages.append(rub('Une scène, six répliques', 'À la rivière', "Man Titin emmène Nina et Ludo là où, enfant, elle suivait sa mère.", h=52, pos='50% 60%').replace('@D@', 'riviere_peres') + boite(12, 74, 186, 206, ''.join(case(i) for i in range(4)), 'pans'))
Q = [('Ola yo té ka lavé lenj ?', 'Où lavaient-elles le linge ?', 'An rivyè-la.', 'Dans la rivière.'), ('Asi ka yo té ka bat-li ?', 'Sur quoi le battaient-elles ?', 'Asi on wòch.', 'Sur une roche.'), ('Ès yo té ka las ?', 'Étaient-elles fatiguées ?', 'Wi, travay-la té rèd.', 'Oui, le travail était dur.'), ('Ka yo té ka fè pou kenbé ?', 'Que faisaient-elles pour tenir ?', 'Yo té ka chanté.', 'Elles chantaient.'), ('Ka Ludo pito ?', 'Que préfère Ludo ?', 'Machin a-y.', 'Sa machine.')]
ORDQ = [3, 0, 4, 1, 2]; REPQ = [chr(97 + ORDQ.index(i)) for i in range(5)]
pages.append('<i data-titre="À la rivière, la suite" hidden=""></i>' + boite(12, 16, 186, 104, ''.join(case(i) for i in (4, 5)), 'pans')
 + boite(12, 126, 186, 94, '<h2><span class="cr">✎</span> Quelle réponse va avec quelle question ?</h2><div style="display:flex;gap:8mm"><div style="flex:1.12">' + ''.join(f'<p class="lig" style="margin:0 0 3mm;flex-wrap:nowrap"><span style="width:auto;flex:none">{i}. {KR(a)}<br><small>{b}</small></span> <i></i></p>' for i, (a, b, _, _) in enumerate(Q, 1)) + '</div><div style="flex:1">' + ''.join(f'<p style="margin:0 0 3mm"><b>{chr(97+k)}.</b> {KR(Q[i][2])}<br><small>{Q[i][3]}</small></p>' for k, i in enumerate(ORDQ)) + '</div></div>', 'exo')
 + boite(12, 230, 90, 50, '<h2>Pour lancer un souvenir</h2><table class="voc">' + ''.join(f'<tr><td>{kr(a)}</td><td>{b}</td></tr>' for a, b in [('lontan', 'autrefois'), ('chak jou', 'chaque jour'), ('chak simenn', 'chaque semaine'), ('lè an té piti', "quand j'étais petit")]) + '</table>', 'jaune')
 + boite(108, 230, 90, 50, "<h2>Et aujourd'hui ?</h2><p style='margin:0'>On ne lave plus dans la rivière, et c'est mieux ainsi : la lessive moderne empoisonne ce qui y vit. Le savoir-faire, lui, se raconte encore.</p>", 'clair'))

# 6 la règle : té ka
def etiquettes(mots):
    o, x = '', 0
    for t, l, c in mots:
        fond, enc = {'f': ('#C41627', '#FFFDF5'), 'p': ('#33260F', '#FFFDF5')}.get(c, ('#FFFDF5', '#33260F'))
        o += f'<rect x="{x+.8}" y="3.4" width="{l}" height="15" fill="#10202A" opacity=".2"/><rect x="{x}" y="2.5" width="{l}" height="15" fill="{fond}" stroke="#7A5A2A" stroke-width=".6"/><text x="{x+l/2}" y="13" text-anchor="middle" font-size="8.4" font-weight="700" fill="{enc}" style="font-family:Lora">{t}</text>'; x += l + 3
    return svg(f'-1 0 {x+1} 20', o, f'width:{x+1}mm;height:20mm;flex:none')
L6 = [([('Titin', 25, ''), ('ka', 13, 'f'), ('lavé', 23, '')], 'Titin lave.', 'Maintenant, ou tous les jours de sa vie d\'aujourd\'hui.'), ([('Titin', 25, ''), ('té', 13, 'p'), ('ka', 13, 'f'), ('lavé', 23, '')], 'Titin lavait.', 'Autrefois, et plus d\'une fois.')]
for a, *_ in L6: kr(' '.join(t for t, *_ in a))
P6 = [('Titin lavé dra-la.', "Titin a lavé le drap. C'est fait, une fois."), ('Titin té ka lavé chak jou.', 'Titin lavait chaque jour. Une habitude.'), ('Titin pa té ka lavé dimanch.', 'Titin ne lavait pas le dimanche.')]
for a, _ in P6: kr(a)
EX6 = [('Je travaille.', "Je travaillais.", 'An té ka travay.'), ('Nous chantons.', 'Nous chantions.', 'Nou té ka chanté.'), ('Il ne lave pas.', 'Il ne lavait pas.', 'I pa té ka lavé.'), ('Elles vont à la rivière.', 'Elles allaient à la rivière.', 'Yo té ka ay an rivyè-la.')]
pages.append(rub('La règle du numéro', 'Je faisais, je fais', "L'imparfait fait transpirer : -ais, -ait, -ions, -aient. Le kréyòl pose un mot de deux lettres, et c'est tout.")
 + boite(12, 64, 186, 58, ''.join(f'<div style="display:flex;align-items:center;gap:7mm;margin-bottom:2mm">{etiquettes(a)}<p style="margin:0;line-height:1.24"><b style="font-size:15pt">{b}</b><br>{c}</p></div>' for a, b, c in L6), 'jaune')
 + boite(12, 131, 102, 68, '<h2>Une fois, ou souvent ?</h2><table class="deux">' + ''.join(f'<tr><td>{KR(a)}</td><td>{b}</td></tr>' for a, b in P6) + '</table>', 'clair')
 + boite(120, 131, 78, 68, f"<h2>Pour s'en souvenir</h2><p>{KR('Té')} recule la montre. {KR('Ka')} fait tourner l'aiguille : l'action dure, ou recommence.</p><p style='margin:0'>L'ordre ne change jamais : {KR('pa')}, puis {KR('té')}, puis {KR('ka')}, puis le verbe. Le même pour « je », pour « nous », pour « elles ».</p>", 'jaune')
 + boite(12, 208, 116, 73, '<h2><span class="cr">✎</span> Dites-le en kréyòl</h2>' + ''.join(f'<p class="lig" style="margin-bottom:3mm"><span style="width:56mm;white-space:nowrap;font-size:12.4pt">{i}. {b}</span><i></i></p>' for i, (_, b, _) in enumerate(EX6, 1)), 'exo')
 + boite(134, 208, 64, 73, f"<h2>Lu dans le corpus</h2><p style='margin-bottom:2mm'><b class='kr' style='font-size:14pt'>{cite('An ka sonjé avan ou pa té ka vwè blokaj konsa.')}</b><br>Je me souviens qu'avant, on ne voyait pas de tels embouteillages.</p><p style='margin:0;font-size:11pt'>Corpus Potomitan.</p>", 'jaune'))
for *_, s in EX6: kr(s)

# 7 hier, ce matin
mch = lambda x, y, k: f'<g transform="translate({x} {y}) scale({k})">' + pose('M-19-42H19V0H-19Z', '#F4F6F6') + pose('M-19-42H19V-34H-19Z', '#C9D6DB') + '<circle cx="0" cy="-16.5" r="12.4" fill="#8FA3AC"/><circle cx="0" cy="-16.5" r="9.6" fill="#4FB3C9"/>' + plat('M-9.4-15Q-4-19 1-15T9.4-16A9.6 9.6 0 0 1-9.4-15Z', '#C41627') + '<circle cx="13" cy="-38" r="2" fill="#C41627"/>' + fil('M-15-38H-4', '#7F95A6', 1.6) + '</g>'
fre = lambda x, y, k: f'<g transform="translate({x} {y}) scale({k})">' + pose('M-24-8C-24-22-8-24 8-23L24-8V0H-24Z', '#2E8FB3') + pose('M-26-2H26V2H-26Z', '#C9D6DB') + pose('M-15-22C-14-34 10-34 12-23L6-22C5-28-8-28-9-21Z', '#1C6787') + '<path d="M-24-12C-34-12-30-28-40-30" stroke="#33302E" stroke-width="2" fill="none"/></g>'
roc = pose('M-24 0C-26-12-16-20-2-19C14-21 25-12 24 0Z', '#8A8478') + _g(_hab('dra', CR), -2, -22, .62)
COMP = [('Yo té ka lavé an rivyè-la.', 'On lavait à la rivière.', roc + plat('M-46 2Q-30-3-14 2T18 2T46 1V8H-46Z', '#4FB3C9'), 'Machin-la ka lavé.', 'La machine lave.', mch(0, 0, .92)),
        ('Yo té ka koupé savon-la.', 'On coupait le savon.', savon(0, -2, 1.1), 'Savon-la an boutèy.', 'Le savon est en bouteille.', boutey_dlo(0, 0, .62)),
        ('Kawo-la té cho èvè chabon.', 'Le fer chauffait au charbon.', kawo(0, 0, .74), 'Kawo-la ni on fil.', 'Le fer a un fil.', fre(4, 0, .9))]
for a, _, _, b, _, _ in COMP: kr(a), kr(b)
EX7 = [('An ka lavé sanmdi.', 'lontan, sanmdi', 'An té ka lavé sanmdi.'), ('Nou ka séché lenj-la déwò.', 'lontan, dehors', 'Nou té ka séché lenj-la déwò.'), ('Yo pa ka pasé dra-la.', 'lontan, le drap', 'Yo pa té ka pasé dra-la.')]
im = lambda e: svg('-44 -44 88 52', e, 'width:100%;height:33mm;display:block;background:var(--or)')
def paire(i):
    a, fa, da, b, fb, db = COMP[i]; y = 74 + 45*i
    un = lambda x, m, f, e, c: boite(x, y, 90, 41, f'<div style="display:flex;gap:4mm;align-items:center"><div style="flex:0 0 40mm">{im(e)}</div><p style="margin:0;line-height:1.22">{KR(m)}<br><small style="font-size:12pt">{f}</small></p></div>', c, 'padding:4mm;font-size:14.4pt')
    return un(12, a, fa, da, 'jaune') + un(108, b, fb, db, 'clair')
pages.append(rub('Comparer', 'Le linge, hier et ce matin', 'Couvrez une colonne, et retrouvez l\'autre.')
 + f'<div class="b" style="left:12mm;top:64mm;width:90mm;font:700 19pt/1 Lora;color:var(--acc)">{kr("Lontan")}, autrefois</div><div class="b" style="left:108mm;top:64mm;width:90mm;font:700 19pt/1 Lora;color:var(--acc)">{kr("Jòdijou")}, aujourd\'hui</div>'
 + ''.join(paire(i) for i in range(3))
 + boite(12, 217, 116, 64, f'<h2><span class="cr">✎</span> Reculez la montre</h2><p>Ajoutez {KR("té")} à la bonne place.</p>' + ''.join(f'<p style="margin:0">{i}. {KR(a)}</p><p class="lig" style="margin:0;min-height:7.4mm">{KR("Lontan,")} <i></i></p>' for i, (a, *_) in enumerate(EX7, 1)), 'exo', 'font-size:12.6pt;line-height:1.2')
 + boite(134, 217, 64, 64, f"<h2>À deux</h2><p>{KR('Ka ou té ka fè lè ou té piti ?')}<br>Que faisais-tu quand tu étais petit ?</p><p style='margin:0'>Trois souvenirs, dont un faux. À l'autre de le trouver.</p>", 'jaune', 'font-size:13pt;line-height:1.28'))
for *_, s in EX7: kr(s)

# 8 la lessive en six gestes
vg = lambda d: svg('-44 -46 88 50', d)
ETAPES = [(KR('Séparé lenj-la.'), 'Trie le linge.', lenj(-24, -40, 'chimiz', CR, .92) + lenj(2, -40, 'sèvyèt', CR, .92) + fil('M17-42V2', '#8E5F2A', 1.2) + lenj(31, -40, 'chimiz', RO, .8)), (KR('Mété savon.'), 'Mets du savon.', savon(0, -2, 1.25)), (KR('Rensé lenj-la.'), 'Rince le linge.', robine(14, -32, .56, 18) + kuvet(0, 0, .72)),
          (KR('Tòd lenj-la.'), 'Tords le linge.', f'<g transform="translate(-23 -14) rotate(68) scale(1.2)">{main(0, 0, 0, "#8E5532", "ouverte")}</g><g transform="translate(23 -14) rotate(-68) scale(1.2)">{main(0, 0, 0, "#8E5532", "ouverte", True)}</g>' + pose('M-24-21C-14-26-8-16 0-21S14-26 24-21V-10C14-6 8-15 0-10S-14-6-24-10Z', BL) + fil('M-16-22L-9-9M-6-19L2-9M6-22L13-9', '#1C6787', 1.2) + ''.join(gout(a, b, .2) for a, b in ((-8, 0), (1, 3), (10, 0)))), (KR('Séché-y an solèy.'), 'Fais-le sécher au soleil.', '<circle cx="28" cy="-34" r="7" fill="#F2A81D"/>' + kod_lenj(-46, 46, -36, .74, [(.24, 'chimiz', JO), (.58, 'dra', CR)], 2)), (KR('Pliyé-y, é ranjé-y.'), 'Plie-le, et range-le.', pile(0, 0, 1.12))]
MEL = [(KR('Rensé lenj-la.'), 3), (KR('Pliyé-y, é ranjé-y.'), 6), (KR('Séparé lenj-la.'), 1), (KR('Séché-y an solèy.'), 5)]; REP8 = [sorted(n for _, n in MEL).index(n) + 1 for _, n in MEL]
pages.append(rub('Dire comment on fait', 'La lessive en six gestes', "Le verbe tout seul donne l'ordre. Et pour ne pas répéter « le linge », un petit -y à la fin suffit.")
 + ''.join(f'<div class="et" style="left:{13+63*(i%3)}mm;top:{64+58*(i//3)}mm;width:58mm;height:53mm"><i>{i+1}</i>{vg(d)}<p>{a}</p><small>{b}</small></div>' for i, (a, b, d) in enumerate(ETAPES))
 + boite(12, 190, 108, 91, '<h2><span class="cr">✎</span> Dans quel ordre ? De 1 à 4</h2><div class="rep4">' + ''.join(f'<p><i></i><span>{a}</span></p>' for a, _ in MEL) + f'</div><p class="lig" style="margin:3mm 0 0"><span style="width:auto">Et avec quoi laver ? {KR("Èvè")}</span> <i></i></p>', 'exo')
 + boite(126, 190, 72, 91, f"<h2>Chacun son avis</h2><p>{KR('Lavé blan èvè blan.')}<br>Lave le blanc avec le blanc.</p><p>{KR('Pa mété twòp savon.')}<br>Ne mets pas trop de savon.</p><p style='margin:0'>Et chez vous, quel est le conseil que l'on répète ? Dites-le en kréyòl.</p>", 'jaune', 'font-size:13pt;line-height:1.28'))

# 9-10 le jeu de l'oie, puis les règles et les réponses
D_ = dict(kuvet=kuvet(0, 0, 1.2), savon=savon(0, 0, 1.6), dlo=gout(0, 0, 1.2), chimiz=lenj(0, -20, 'chimiz', JO, 1.8), wob=lenj(0, -20, 'wob', RO, 1.5), pantalon=lenj(0, -20, 'pantalon', BL, 1.5), dra=lenj(0, -20, 'dra', CR, 1.3), sevyet=lenj(0, -20, 'sèvyèt', VE, 1.8), mouchwe=lenj(0, -20, 'mouchwe', '#F2A7B8', 2.2), kod=kod_lenj(-40, 40, -20, .8, [(.3, 'chimiz', JO), (.68, 'sèvyèt', VE)], 3), kawo=kawo(0, 30, 1.5), pile=pile(0, 0, 1.5))
CARTES = [('kuvet', 'kuvèt', 'la cuvette', 'Kuvèt-la plen.'), ('savon', 'savon', 'le savon', 'Mété on ti savon.'), ('dlo', 'dlo', "l'eau", 'Dlo-la frèt.'),
          ('chimiz', 'chimiz', 'la chemise', 'Chimiz-la jòn.'), ('wob', 'wòb', 'la robe', 'Wòb-la wouj.'), ('pantalon', 'pantalon', 'le pantalon', 'Pantalon-la nèf.'),
          ('dra', 'dra', 'le drap', 'Dra-la blan.'), ('sevyet', 'sèvyèt', 'la serviette', 'Sèvyèt-la mouyé.'), ('mouchwe', 'mouchwa', 'le mouchoir', 'Mouchwa-la piti.'),
          ('kod', 'kòd', 'la corde', 'Lenj-la asi kòd-la.'), ('kawo', 'kawo', 'le fer', 'Kawo-la cho.'), ('pile', 'pil', 'la pile', 'Mi on pil lenj pwòp.')]
from jeux import *
D = D_
DEFIS = [('Dites que vous laviez le samedi.', 'An té ka lavé sanmdi.'), ('Dites que le drap est sec.', 'Dra-la sèk.'), ('Demandez où est le savon.', 'Ola savon-la ?'), ("Dites que Titin chantait.", 'Titin té ka chanté.'), ('Dites à un ami de plier le linge.', 'Pliyé lenj-la !'), ('Dites que la robe est trop petite.', 'Wòb-la twòp piti.')]
SURPRISES = [('Grand soleil : tout est sec.', 'Avancez de 3'), ('Un drap rose !', 'Reculez de 2'), ('Quelqu\'un plie avec vous.', 'Avancez de 2'), ('Il pleut sur la corde.', 'Passez un tour')]
pages.append(oie("Le jeu de l'oie : de la cuvette à l'armoire", CARTES, D, 'riviere_peres', DEFIS, SURPRISES, 26, '30% 50%'))
pages.append(regles(CARTES, D, DEFIS, "Avancez case par case, et répondez à voix haute."))

# 11 décrire un vêtement
HA = [('On chimiz jòn', 'une chemise jaune', lenj(0, -36, 'chimiz', JO, 1)), ('On bèl wòb wouj', 'une belle robe rouge', lenj(0, -38, 'wob', RO, .92)), ('On vyé pantalon blé', 'un vieux pantalon bleu', lenj(0, -38, 'pantalon', BL, .9)), ('On gwo sèvyèt vèt', 'une grande serviette verte', lenj(0, -34, 'sèvyèt', VE, 1.05))]
AV = [('nèf', 'neuf'), ('long', 'long'), ('kout', 'court'), ('laj', 'large'), ('pwòp', 'propre'), ('sal', 'sale')]
EX11 = [('une robe verte', 'on wòb vèt'), ('un petit pantalon', 'on ti pantalon'), ('une vieille chemise', 'on vyé chimiz'), ('un drap blanc', 'on dra blan')]
for _, s in EX11: kr(s)
pages.append(rub('Décrire un vêtement', "Qu'est-ce que tu portes ?", "La couleur se met derrière, comme en français. Mais « beau », « vieux », « gros » et « petit » passent devant.")
 + ''.join(boite(12 + 47.4*i, 66, 43.8, 64, svg('-26 -44 52 54', e, 'width:100%;height:40mm;display:block;background:#FFFDF5') + f'<p style="margin:2mm 0 0;text-align:center;line-height:1.18">{KR(a)}<br><small>{b}</small></p>', ('jaune', 'clair')[i % 2], 'padding:3mm 2mm;font-size:13pt') for i, (a, b, e) in enumerate(HA))
 + boite(12, 140, 72, 62, '<h2>Pour préciser</h2><table class="voc">' + ''.join(f'<tr><td>{kr(a)}</td><td>{b}</td></tr>' for a, b in AV) + '</table>', 'clair vserre', 'font-size:12.6pt')
 + boite(90, 140, 108, 62, f"<h2>Le compliment, et la réponse</h2><p><b class='kr' style='font-size:15pt'>{kr('Chimiz a-w bèl ! I nèf ?')}</b><br>Ta chemise est belle ! Elle est neuve ?</p><p><b class='kr' style='font-size:15pt'>{kr('Awa ! Sé on vyé chimiz a papa an mwen.')}</b><br>Non ! C'est une vieille chemise de mon père.</p><p style='margin:0'>Un compliment se refuse un peu, puis se savoure.</p>", 'jaune', 'font-size:13pt;line-height:1.27')
 + boite(12, 212, 104, 69, '<h2><span class="cr">✎</span> Devant, ou derrière ?</h2>' + ''.join(f'<p class="lig" style="margin-bottom:2.4mm"><span style="width:46mm">{i}. {a}</span><i></i></p>' for i, (a, _) in enumerate(EX11, 1)), 'exo')
 + boite(122, 212, 76, 69, f'<h2><span class="cr">✎</span> Aujourd\'hui, je porte</h2><p>Ce que vous avez sur vous, avec les couleurs.</p><p class="lig">{KR("An ni on")} <i></i></p><p class="lig">{KR("é on")} <i></i></p><p style="margin:0">Puis décrivez votre voisin, sans le nommer.</p>', 'exo', 'font-size:12.8pt;line-height:1.27'))

# 12-13 lecture
TXT = ["Sanmdi, Nina ka ay an on gran fèt. Wòb-la blan, i bèl. Mé vandrèdi oswè, on gout kafé tonbé asi-y.", "« Titin ! Gadé tach-la ! » Man Titin pran wòb-la. « Pa pléré. Ban-mwen dlo frèt é savon. »", "« Lè an té piti, manman an mwen té ka lavé lenj a moun lavil. On jou, on madanm viré èvè on dra. I té an kolè. »",
       "« Poukisa ? » « Pou on ti tach ! Manman pa di ayen. I lavé dra-la ankò. Tousa pou dé ti sou. »", "Titin ka lavé, i ka rensé, i ka gadé. Tach-la pati !", "Nina kontan. « Ka an dwèt-ou ? » « Ayen. Mé lè ou ké mété wòb-la, sonjé non a manman an mwen : Sidoni. »"]
GLO = [('fèt', 'la fête'), ('gout', 'la goutte'), ('tonbé', 'tomber'), ('tach', 'la tache'), ('pléré', 'pleurer'), ('lavil', 'la ville'), ('viré', 'revenir'), ('kolè', 'la colère'), ('ankò', 'encore'), ('pati', 'partir'), ('kontan', 'content'), ('sonjé', 'se souvenir')]
QR = [('Ki koulè wòb-la ?', 'blan'), ('Ka ki tonbé asi-y ?', 'on gout kafé'), ('Ka Titin ka mandé ?', 'dlo frèt é savon'), ('Kimoun té ka lavé lenj a moun lavil ?', 'manman a Titin'), ('Ki non a manman a Titin ?', 'Sidoni')]
pages.append(rub('Lecture', 'La tache', h=109, corps='<path d="M0 0H210V112H0Z" fill="#F1D9A4"/><path d="M0 92Q50 89 105 92T212 91V114H0Z" fill="#A9713A"/>' + finet(104, 72, .8) + '<g transform="translate(8 0)">' + coiffe(TITIN, 30, 100, .86, geste='parler') + coiffe(NINA, 160, 100, .84, inv=True) + '</g>' + tab(104, 106, .78, '#FFFDF5') + kuvet(104, 75.4, .5), pos='50% 40%').replace('@D@', 'riviere_peres') + boite(12, 118, 118, 164, ''.join(f'<p style="font-size:16.4pt;line-height:1.36;margin-bottom:3.4mm">{kr(t)}</p>' for t in TXT), 'lect')
 + boite(136, 122, 62, 154, '<h2>Les mots nouveaux</h2><table class="voc" style="font-size:11.8pt">' + ''.join(f'<tr><td style="padding-right:2mm;white-space:nowrap">{kr(a)}</td><td>{b}</td></tr>' for a, b in GLO) + '</table>', 'clair'))
pages.append(bandeau(92, corps='<path d="M-2 78Q50 72 106 75T212 72V96H-2Z" fill="#7DB548"/>' + kod_lenj(-6, 216, 26, .95, [(.14, 'chimiz', JO), (.36, 'wob', CR), (.6, 'dra', '#F2A7B8'), (.85, 'pantalon', BL)], 4), pos='50% 60%').replace('@D@', 'riviere_peres_peu_commun')
 + boite(12, 100, 186, 84, '<h2><span class="cr">✎</span> Répondez en quelques mots</h2>' + ''.join(f'<p class="lig">{i}. {KR(q)} <i></i></p>' for i, (q, _) in enumerate(QR, 1)), 'exo')
 + boite(12, 194, 110, 87, '<h2><span class="cr">✎</span> Et dans votre famille ?</h2><p>Que faisait votre mère, votre grand-père ? Un métier, une habitude.</p>' + ''.join(f'<p class="lig">{KR(a)} <i></i></p>' for a in ['Lontan, gran manman té ka', 'Chak simenn, i té ka', 'I pa té ka']), 'exo')
 + boite(130, 194, 68, 87, "<h2>Discutez-en</h2><p>Pourquoi la mère de Titin ne répond-elle rien ?</p><p>Titin ne veut pas d'argent. Que demande-t-elle à la place ?</p><p style='margin:0'>Un nom que l'on prononce, c'est quelqu'un que l'on n'a pas oublié.</p>", 'jaune', 'font-size:13pt;line-height:1.3'))
for _, r in QR: kr(r)

# 14-15 an tan lontan. Le fond vient du livre de Medhi, p. 18 (magazine/LIEUX.md) : les faits, redits avec nos mots.
AN = [('Ka fanm-la ka fè ?', 'Que fait la femme ?', 'i ka pasé lenj'), ('Ka i ni an lanmen a-y ?', "Qu'a-t-elle à la main ?", 'on kawo'), ('Ola lenj pwòp-la ?', 'Où est le linge propre ?', 'asi tab-la'), ('Ès i asiz ?', 'Est-elle assise ?', 'awa, i doubout')]
for *_, r in AN: kr(r)
F_, G_ = 'font-size:13.2pt;line-height:1.3', 'font-size:14pt;line-height:1.32'
pages.append(rub('An tan lontan', 'La blanchisseuse', "Elle se tient debout, son fer à la main. À côté d'elle, la pile monte.")
 + photo('blanchisseuse', 12, 62, 92, 150.7, '« La Guadeloupe illustrée. Une Blanchisseuse ».')
 + boite(112, 66, 86, 78, "<h2>Regardez bien</h2><p>Une table, un drap plié pour protéger le bois, un fer. Sous la table, le réchaud à charbon : c'est lui qui donne la chaleur.</p><p style='margin:0'>Le linge fini est plié au carré, posé bien droit. Pas un faux pli : c'est sa signature.</p>", 'jaune', G_)
 + boite(112, 153, 86, 128, f"<h2>La vie en ce temps-là</h2><p>Laver, étendre, repasser le linge des autres : c'était un métier de femmes. On venait chercher le linge sale, on le rapportait propre, sur la tête, à travers la ville.</p><p>Pas de robinet chez soi : on allait à la rivière ou à la fontaine. Pas de prise non plus : le fer chauffait près des braises, ou les portait dans son ventre.</p><p style='margin:0'>Il pèse lourd, il refroidit vite, et la moindre cendre salit tout. Repasser sous ce climat, au-dessus d'un feu : imaginez midi, en juin.</p>", 'clair', G_)
 + boite(12, 226, 92, 50, f"<h2>Un mot à garder</h2><p style='margin:0'><b class='kr' style='font-size:16pt'>{kr('pasé lenj')}</b><br>Repasser. Mot à mot, « passer le linge » : le fer passe, et le pli s'en va.</p>", 'jaune', G_))
pages.append('<i data-titre="La blanchisseuse, la suite" hidden=""></i>' + photo('riviere', 12, 16, 186, 49.6, "« Baillif. La Rivière des Pères » (détail).")
 + boite(12, 83, 90, 92, "<h2>La rivière, une adresse</h2><p>De grandes roches, un courant clair, un arbre pour l'ombre : on ne s'installe pas n'importe où.</p><p>On y vient à plusieurs. Le linge mouillé est lourd, il faut être deux pour tordre un drap.</p><p style='margin:0'>En 1890, l'écrivain Lafcadio Hearn raconte celles de la Martinique voisine : dans l'eau dès l'aube, elles battent le linge sur les roches.</p>", 'clair', G_)
 + boite(108, 83, 90, 92, f"<h2>Demandez-leur</h2><p>Beaucoup de familles ont eu une lavandière. Vos aînés s'en souviennent peut-être. Trois questions pour commencer :</p><p style='margin:0'>{KR('Ola zòt té ka lavé ?')}<br>Où laviez-vous ?<br>{KR('Ki savon zòt té ka mété ?')}<br>Quel savon mettiez-vous ?<br>{KR('Ka zòt té ka chanté ?')}<br>Que chantiez-vous ?</p>", 'jaune', G_)
 + boite(12, 184, 186, 78, '<h2><span class="cr">✎</span> Regardez la photo de la page 14, et répondez</h2><p>Deux ou trois mots suffisent, en kréyòl.</p>' + reponses([(a, b) for a, b, _ in AN]), 'exo', 'font-size:13.4pt;line-height:1.3')
 + '<div class="b" style="left:12mm;top:267mm;width:186mm;font-size:10.4pt;line-height:1.25;color:#4A4234"><b>Solutions :</b> ' + ' '.join(f'{i}. {r[0].upper() + r[1:]}.' for i, (*_, r) in enumerate(AN, 1)) + '</div>'
 + '<div class="b" style="left:12mm;top:277mm;width:112mm;font-size:7.6pt;line-height:1.25;color:#4A4234">Photos : cartes postales anciennes. La première est à la page 18 du livre. D\'après « Scènes des Antilles antan lontan », HC Éditions, 2009.</div>')

# 16 la plante du mois. Chaque fait a sa source dans LIEUX.md. Pas de nom kréyòl attesté : la page le demande au lecteur.
GO = [('pyébwa', "l'arbre"), ('branch', 'la branche'), ('fèy', 'la feuille'), ('fwi', 'le fruit'), ('grenn', 'la graine'), ('savon', 'le savon'), ('pwazon', 'le poison')]
KG = [('Que fait le fruit dans l\'eau ?', 'de la mousse'), ('Peut-on le manger ?', 'non, il est toxique')]
pages.append(rub('La plante du mois', "Le savonnier, l'arbre à savon", "Avant la bouteille et le paquet, il y avait un arbre. Ses fruits moussent.", h=44, pos='50% 40%').replace('@D@', 'traversee')
 + fenetre(12, 66, 186, 72, 'traversee', '<path d="M0 0H186V72H0Z" fill="#E3F0E0" opacity=".62"/>' + branche_savon(62, 34, 1.02) + '<path d="M96 72Q140 62 190 66V74H96Z" fill="#A9713A" opacity=".9"/>' + kuvet(160, 68, .6), '50% 60%')
 + etq('grenn-la', 'la graine, noire', 118, 78, 34)
 + boite(12, 148, 116, 64, """<h2>Du savon sur une branche</h2><p>Son nom savant, <em>Sapindus saponaria</em>, le dit deux fois : c'est un savon. La chair de ses fruits contient beaucoup de saponine, la matière qui fait mousser l'eau. On s'en est longtemps servi pour laver le linge.</p><p style="margin:0">Au centre, une graine ronde, noire et très dure.</p>""", 'clair', 'font-size:13pt;line-height:1.3')
 + boite(134, 148, 64, 64, '<h2>Les mots</h2><table class="voc">' + ''.join(f'<tr><td>{kr(a)}</td><td>{b}</td></tr>' for a, b in GO) + '</table>', 'jaune vserre', 'font-size:11.4pt')
 + boite(12, 219, 90, 32, """<h2>Attention</h2><p style="margin:0">Ce fruit lave, il ne se mange pas : il est toxique, et il irrite la peau. Jeté dans une mare, il endort les poissons.</p>""", 'jaune', 'font-size:12.2pt;line-height:1.26')
 + boite(108, 219, 90, 32, """<h2>Aidez-nous</h2><p style="margin:0">Nous n'avons pas trouvé son nom kréyòl dans nos textes. Comment dit-on chez vous ? Écrivez-nous, page 2.</p>""", 'clair', 'font-size:12.2pt;line-height:1.26')
 + boite(12, 257, 186, 24, '<h2><span class="cr">✎</span> Avez-vous bien lu ?</h2><div class="duo2" style="row-gap:0;grid-template-columns:1.2fr 1fr">' + ''.join(f'<p class="lig" style="margin:0;font-size:11.6pt;flex-wrap:nowrap"><span style="width:auto;white-space:nowrap">{i}. {a}</span><i></i></p>' for i, (a, _) in enumerate(KG, 1)) + '</div>', 'exo', 'padding-top:5mm;padding-bottom:1.6mm'))

# 17 l'animal du mois. Pas d'yeux sur l'animal (règle du propriétaire).
PE = [('rakoun', 'le raton laveur'), ('ké', 'la queue'), ('pat', 'la patte'), ('nwè', 'noir'), ('lannuit', 'la nuit'), ('bwa', 'le bois'), ('rivyè', 'la rivière')]
FVF = [('Il vit surtout la nuit.', True), ('Il a toujours vécu en Guadeloupe.', False), ("C'est un emblème du Parc national.", True), ('Il faut lui donner à manger.', False)]
pages.append(rub("L'animal du mois", 'Rakoun, le raton laveur', "Un masque noir, une queue rayée, des mains adroites. Et un nom de lessive.", h=44, pos='50% 50%').replace('@D@', 'grand_etang')
 + fenetre(12, 66, 186, 72, 'grand_etang_peu_commun', '<path d="M-2 54Q50 48 100 53T190 50V74H-2Z" fill="#4E6B3A"/>' + plat('M96 74Q120 58 190 60V74Z', '#4FB3C9') + rakoun(80, 64, 1.1), '50% 60%')
 + etq('ké-la', 'une queue rayée', 18, 74, 42)
 + boite(12, 148, 116, 66, f"""<h2>L'invité devenu célèbre</h2><p>On l'a longtemps cru guadeloupéen. C'est en fait un raton d'Amérique du Nord, amené par les humains. Le Parc national en a fait son emblème.</p><p>Depuis 2018, il est classé parmi les espèces envahissantes : il mange de tout, y compris des œufs et des petits animaux d'ici.</p><p style="margin:0">Son nom savant finit par <em>lotor</em>, « le laveur » : il palpe tout dans l'eau, avec ses mains.</p>""", 'clair', 'font-size:12.4pt;line-height:1.26')
 + boite(134, 148, 64, 66, '<h2>Les mots</h2><table class="voc">' + ''.join(f'<tr><td>{kr(a)}</td><td>{b}</td></tr>' for a, b in PE) + '</table>', 'jaune vserre', 'font-size:11.6pt')
 + boite(12, 221, 186, 23, """<h2>Le bon geste</h2><p style="margin:0">Au pique-nique, il s'approche et tend la patte. Il est drôle, ne le nourrissez pas. Fermez le sac, et remportez vos restes.</p>""", 'jaune', 'font-size:12.6pt;line-height:1.26')
 + boite(12, 251, 186, 30, '<h2><span class="cr">✎</span> Vrai (V) ou faux (F) ?</h2><div class="duo2" style="row-gap:0;column-gap:5mm">' + ''.join(f'<p class="lig" style="margin:0;font-size:11.8pt;flex-wrap:nowrap;min-height:7.6mm;line-height:1.15"><span style="width:auto;flex:1">{i}. {q}</span><i style="flex:0 0 8mm"></i></p>' for i, (q, _) in enumerate(FVF, 1)) + '</div>', 'exo', 'padding-top:5mm;padding-bottom:1.6mm'))

# 18 mémoire du pays. Chaque fait a sa source dans LIEUX.md.
import memoire; memoire.brancher()
VETI = [('Lenj-la ka santi bon.', 'Lenj-la té ka santi bon.'), ('An ka pliyé dra-la.', 'An té ka pliyé dra-la.'), ('Titin ka koupé zèb-la.', 'Titin té ka koupé zèb-la.')]
pages.append(memoire.page("Le vétiver, l'odeur des armoires", "Vous ouvrez la porte, et quelqu'un revient. Cette odeur a une racine.",
    ('riviere_peres', '<path d="M-2-2H190V82H-2Z" fill="#E9F0DC" opacity=".6"/><path d="M-2 40Q50 37 100 40V82H-2Z" fill="#8A5430"/><path d="M-2 40Q50 37 100 40V43.4Q50 40.4-2 43.4Z" fill="#6E8F43"/><path d="M96-2H190V82H96Z" fill="#EAD9B4"/><path d="M96 72H190V82H96Z" fill="#A9713A"/><path d="M95-2h3V82h-3Z" fill="#8A5A34"/>' + memoire.veti(30, 41, .92, 38) + memoire.veti(68, 40.6, .84, 36) + memoire.armoire(144, 77, 1.0)),
    [('zèb', "l'herbe", 14, 68, 22), ('rasin', 'la racine', 48, 127, 26), ('lenj', 'le linge', 174, 71, 22)],
    ('Une herbe, deux métiers', "<p>Le <b>vétiver</b> est une grande herbe, venue de l'Inde. Au-dessus, rien ne sent. Le trésor est sous la terre.</p><p>Aux Antilles, depuis plus d'un siècle, on lave ses racines, on les sèche, on les noue. Glissées entre les draps, elles parfument le linge et éloignent les mites.</p><p style='margin:0'>Dehors, elles plongent tout droit, sur plusieurs mètres. Au bord des routes, elles retiennent la terre.</p>"),
    [('zèb', "l'herbe"), ('rasin', 'la racine'), ('tè', 'la terre'), ('lodè', "l'odeur"), ('santi bon', 'sentir bon'), ('lenj', 'le linge'), ('dra', 'le drap')],
    ('Ouvrez, sentez, demandez', f"<p>Une odeur garde un souvenir mieux qu'une photo. Demandez à un aîné ce que sentait l'armoire de sa mère.</p><p style='margin:0'>{KR('Ka i té ka santi ?')}<br>Qu'est-ce que ça sentait ?</p>"),
    ('Reculez la montre, page 6', ''.join(f'<p class="lig" style="margin:0 0 .6mm;font-size:12pt;flex-wrap:wrap"><span style="width:100%">{i}. {KR(a)}</span><i></i></p>' for i, (a, _) in enumerate(VETI, 1))),
    ' '.join(f'{i}. {KR(r)}' for i, (_, r) in enumerate(VETI, 1)), corps='12.1pt'))
pages[11] += memoire.saviez(12, 249, 118, 33, 38, '#A9D3DA', '<path d="M-2 24Q18 20 40 24V36H-2Z" fill="#8C8577"/>' + memoire.sirik_rivye(19, 17.6, .58),
    f"<p style='margin:0'>Sous les roches de nos rivières vit le cirique, un crabe d'eau douce. La mère porte ses œufs, puis garde un temps ses petits près d'elle : {KR('pitit a-y')}.</p>", '11.6pt')
# 19 mots croisés
DEF = dict(LENJ='Le mot de la carte, page 20', SAVON='Il mousse', KUVÈT='Pleine de linge, en couverture', DRA='Celui de Ludo est rose', CHIMIZ='Rouge, page 3', WÒB='Celle de Nina a une tache', TACH='Une goutte de café suffit', RIVYÈ='On y battait le linge', KAWO='Il chauffait au charbon', RAKOUN='Il porte un masque', LONTAN='Le contraire d\'aujourd\'hui')
for w in DEF: kr(w.lower())
GX, PX_, LX, HX = croise(DEF); num = numeros(PX_); assert len(PX_) == len(DEF) == 11, len(PX_)
VF_ = lambda l: num_l('V' if v else 'F' for _, v in l)
sol_ = S('Page 3', num_l(' et '.join(r) for *_, r in QA3)) + S('Page 5', num_l(REPQ)) + S('Page 6', num_l(s for *_, s in EX6)) + S('Page 7', num_l(m for *_, m in EX7)) + S('Page 8', 'De haut en bas : ' + ' · '.join(map(str, REP8)) + f'. Avec quoi : {kr("savon, dlo")}.') + S('Page 11', num_l(s for _, s in EX11)) + S('Page 13', num_l(b for _, b in QR))
EC = min(9.6, 94 / LX, 88 / HX); L2 = min(56, 60*LX/HX)
pages.append(rub('Mots croisés', 'Onze mots du numéro', f'Sans {KR("-la")}, et avec les accents.')
 + boite(12, 60, 100, 100, svg(f'-.5 -.5 {LX*10+1} {HX*10+1}', grille_croisee(GX, num), f'width:{LX*EC:.1f}mm;height:{HX*EC:.1f}mm;margin:0 auto'), 'cx')
 + boite(118, 62, 80, 98, '<h3>Horizontalement</h3>' + definitions(DEF, PX_, num, 'h') + '<h3 style="margin-top:3mm">Verticalement</h3>' + definitions(DEF, PX_, num, 'v'), 'clair df dfp', 'font-size:12.4pt')
 + boite(12, 171, 186, 110, '<h2>Les solutions</h2><div class="solp"><div>' + sol_ + '</div><div>' + S('Page 16', num_l(l for _, l in KG)) + S('Page 17', VF_(FVF))
  + '<h3>Page 19, à l\'envers</h3>' + svg(f'-.5 -.5 {LX*10+1} {HX*10+1}', grille_croisee(GX, num, True), f'width:{L2:.1f}mm;height:{L2*HX/LX:.1f}mm;transform:rotate(180deg)') + '</div></div>', 'jaune deux'))

# 20 la carte
carte_du_numero('lenj', 'chassecroise', 2, commune=True)
pages.append(rub('La carte du numéro', 'Lenj, à la fontaine', h=100, pos='0% 60%').replace('@D@', 'fontaine_marche')
 + carte_lue('lenj', 138, 38, 48, ('force', 'scene', 'nom', 'jeu', 'etoiles'))
 + legende(113, [('Le nombre : 4', 'Ses quatre lettres.'), ('La scène', 'La fontaine du marché.'), ('Le mot', KR('lenj')), ('Le jeu', 'Mo an plas.'), ('Une étoile', 'Courante.')], '10.4pt')
 + boite(12, 133, 116, 72, f"""<h2>Le marché de Pointe-à-Pitre</h2><p>Sur la place, la halle, les marchandes, et au milieu la fontaine : tout le monde y passe. On remplit un seau, on rafraîchit les légumes, on apprend qui se marie.</p><p>La phrase de la carte est de Sylviane Telchid. On y voit une petite table de travail, et une armoire pour ranger le linge : deux meubles, et toute une chambre apparaît.</p><p style="margin:0">Le papier jauni annonce la série « An tan lontan ».</p>""", 'clair', 'font-size:12.8pt;line-height:1.3')
 + boite(134, 133, 64, 72, f"<h2>Un petit mot, partout</h2><p>{KR('lenj pwòp')}<br>du linge propre</p><p>{KR('lenj sal')}<br>du linge sale</p><p style='margin:0'>{KR('Mété lenj a-w !')}<br>Habille-toi ! Car {KR('lenj')}, c'est aussi « les vêtements ».</p>", 'jaune', 'font-size:12.8pt;line-height:1.28')
 + boite(12, 214, 106, 30, f'<h2>À retenir</h2><p style="margin:0">{KR("Lontan, yo té ka lavé lenj an rivyè-la.")}<br>Autrefois, on lavait le linge à la rivière.</p>', 'jaune', 'font-size:13pt;line-height:1.3')
 + boite(124, 214, 74, 30, "<h2>Où la gagner</h2><p style='margin:0'>Dans l'application, onglet <b>Jé</b>, puis <b>Mo an plas</b>, niveau Normal.</p>", 'clair', 'font-size:11.8pt;line-height:1.25')
 + boite(12, 252, 186, 29, f'<h2><span class="cr">✎</span> Et vous ?</h2><p class="lig" style="margin:0">{KR("Lè an té piti, an té ka")} <i></i></p><p class="lig" style="margin:0">{KR("Jòdijou, an ka")} <i></i></p>', 'exo'))

# 21 le calendrier, 22 l'application : le nombre de touches est compté par clavier.js, à recompter si la phrase change
PHRASE = 'Mété savon èvè dlo frèt !'
import agenda; agenda.brancher()
pages.append(agenda.page('a2-n07'))
pages.append(promo('a2-n07', 'riviere_peres_haut_peu_commun', 'Une tache ?<br>Écrivez-le.', 'Le clavier connaît les mots de la maison, et vous souffle la suite.',
    'Ludo', svg('-16.5 -60 34 34', pp(LUDO, 0, 0, 1)), f'<p class="kr">{kr("Kafé tonbé asi chimiz an mwen !")}</p>', kr('Mété savon') + ' <u>èv</u>',
    f'<p>Ludo a renversé son café. Donnez-lui le conseil de Titin :</p><p>{KR(PHRASE)}</p><ol><li>Tapez les premières lettres.</li><li>Touchez le mot dès qu\'il apparaît.</li><li>Recommencez avec un autre conseil.</li></ol>', 19, PHRASE,
    '<p><b>Le mois prochain :</b> la rue, hier et aujourd\'hui</p><p>famibelle.github.io/KreyolKeyb</p>', pos='30% 100%'))

SUITE = [('', ''), ('', ''), ('fontaine_marche', 'Conseiller'), ('riviere_peres', 'Lire'), ('', 'Répondre'), ('riviere_peres_peu_commun', 'Comprendre'), ('fontaine_marche', 'Comparer'), ('riviere_peres', 'Laver'), ('', 'Jouer'), ('', 'Réviser'),
         ('fontaine_marche_rare', 'Décrire'), ('riviere_peres', 'Lire'), ('riviere_peres_peu_commun', 'Écrire'), ('fontaine_marche_peu_commun', 'Regarder'), ('', 'Répondre'), ('traversee', 'Planter'), ('grand_etang', 'Observer'), ('grand_etang', 'Jouer'), ('fontaine_marche', 'Découvrir'), ('', 'Sortir'), ('', '')]
SUITE.insert(17, ('riviere_peres', 'Se souvenir'))
ecrire(ICI, pages, 'Klavyé Kréyòl A2, n° 7', SUITE, 'a2', range(1, 23))
