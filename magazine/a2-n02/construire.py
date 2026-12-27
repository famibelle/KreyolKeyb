#!/usr/bin/env python3
"""Numéro 2 du magazine pour adultes qui avancent (A2) : écrit index.html (20 pages A4).

    python3 magazine/fabriquer.py a2-n02

Tout texte en kréyòl passe par kr() ; les solutions sortent des mêmes données que les exercices.
"""
import sys
from pathlib import Path
ICI = Path(__file__).resolve().parent
sys.path.insert(0, str(ICI.parent))
from adultes import *
import adultes as A_, une
import jeux; jeux.brancher()
from une import colle
pages = []
A_.CSS += '.som{padding:.45mm 0}.som>b{height:9.4mm}.som>div{line-height:1.15}'      # douze articles au sommaire
A_.CSS += ('.nappe{position:absolute;text-align:center;white-space:nowrap;font-size:9.6pt;line-height:1.2;background:#FFFDF5;'
           'padding:1.3mm 0 1.6mm;box-shadow:.4mm .7mm 0 rgba(16,32,42,.3)}.nappe b{display:block;font-size:12.8pt}'
           '.vserre .voc td{padding:.85mm 0}.vserre .vf td,.vserre .vf th{padding:.6mm}'
           '.serre .som{padding:.2mm 0}.serre .som>b{height:7.8mm;font-size:14pt}'
           '.serre .som strong{font-size:11pt}.serre .som div span{font-size:9.8pt}')   # quatorze articles
DOK = 'dokte'

# ---------- les silhouettes du numéro ----------
rond = lambda x, y, a, b: f'M{x-a} {y}A{a} {b} 0 1 0 {x+a} {y}A{a} {b} 0 1 0 {x-a} {y}Z'
une.M.update(dent='M-30-30C-22-46-8-40 0-34C8-40 22-46 30-30C36-14 26 0 24 14C22 30 20 44 12 44C4 44 6 18 0 18C-6 18-4 44-12 44C-20 44-22 30-24 14C-26 0-36-14-30-30Z',
    coeur='M0 42C-20 24-46 6-46-16C-46-34-32-42-20-42C-10-42-3-36 0-28C3-36 10-42 20-42C32-42 46-34 46-16C46 6 20 24 0 42Z',
    oreille='M-4-45C20-47 35-28 30-4C27 12 14 14 10 28C7 40-4 47-14 43C-24 39-24 26-20 14C-30-4-34-42-4-45Z',
    bouche='M-46 0C-30-20-16-26-8-22Q0-18 8-22C16-26 30-20 46 0C30 22 14 28 0 28C-14 28-30 22-46 0Z',
    main_='M-20 46L-22 16C-34 8-45-5-41-12C-37-17-28-10-20-2L-23-33C-23-42-12-42-11-34L-8-10L-6-42C-5-50 5-50 5-42L5-10L10-38C12-46 22-44 20-36L16-6L25-24C30-32 39-27 36-20L24 18L22 46Z',
    pied='M-2 46C-14 46-15 32-11 20C-7 6-21-2-20-15C-18-27-2-28 8-25C22-21 25-7 19 6C13 19 14 46-2 46Z' + rond(-15, -37, 7, 9) + rond(-1, -40, 4.6, 6.4) + rond(9, -37.5, 4, 5.6) + rond(17.5, -32.5, 3.6, 5) + rond(24, -25.5, 3.2, 4.4))
une.DETAILS.update(oreille=lambda c: ('<path d="M-14 6C-20-14-14-34 0-34C14-34 21-20 18-6C15 6 5 8 1 20M-6-2C-8-16-2-23 4-21C11-18 8-8 0-5" fill="none" stroke="#5B3018" stroke-width="3.4" stroke-linecap="round" opacity=".75"/>', ''),
    bouche=lambda c: (colle('M-34 0Q0-10 34 0Q0 16-34 0Z', '#FFFDF5') + '<path d="M-46 0Q-20-8 0-5Q20-8 46 0" fill="none" stroke="#6E1420" stroke-width="2.4"/>', ''),
    dent=lambda c: ('<path d="M-20-24Q-14-32-6-28" fill="none" stroke="#8FB3C4" stroke-width="3" stroke-linecap="round"/>', ''),
    main_=lambda c: ('<path d="M-12 18Q2 6 18 12M-10 28Q0 20 6 22" fill="none" stroke="#5B3018" stroke-width="2" stroke-linecap="round" opacity=".6"/>', ''),
    coeur=lambda c: ('<path d="M-32-16Q-32-28-20-30" fill="none" stroke="#fff" stroke-width="5" stroke-linecap="round" opacity=".7"/>', ''))
SUJETS.update({'Prendre rendez-vous': ('telephone', '#C41627', 23), 'Au cabinet': ('hopital', '#C41627', 24), 'Tèt an mwen ka fè mwen mal': ('coeur', '#C41627', 23), 'Où avez-vous mal ?': ('main_', '#A96C43', 25), 'Il faut, il ne faut pas': ('eau', '#2E8FB3', 25),
               "Vite, de l'aide !": ('telephone', '#C41627', 25), 'Onze mots du numéro': ('crayon', '#E8A02E', 25)})
def ex(p, gras, fr, cls):
    kr(p)
    for g in gras: assert g in p, (g, p); p = re.sub(re.escape(g) + r'(?!.*' + re.escape(g) + ')', f'<b>{g}</b>', p, count=1)
    return f'<div class="ex {cls}"><p>{p}</p><span>{fr}</span></div>'

# 1 couverture
pages.append(couverture(('#F4E3BE', '#B31224', '#33260F'), 'Niveau A2', 'Le magazine pour avancer en kréyòl guadeloupéen', 'N° 2 · Mensuel · Gratuit', 'Chez le médecin', ['Dire où vous avez mal', 'Donner un conseil', 'An tan lontan : les bains de Dolé'], 'ravine_chaude_haut', 88,
    pp(DOK, 78, 298, 1.25, geste='parler') + pp(LUDO, 187, 298, 1.25, inv=True)).replace('height:297mm;object-fit:cover">', 'height:209mm;object-fit:cover;object-position:0% 100%">', 1))

# 2 édito et sommaire
SOM = [(3, 'Prendre rendez-vous', 'Au téléphone, avec le cabinet'), (4, 'Une scène, six répliques', 'Au cabinet'), (6, 'La règle du numéro', "J'ai mal : la personne, deux fois"), (7, 'Le corps', 'Où avez-vous mal ?'), (8, 'Donner un conseil', 'Il faut, il ne faut pas'),
       (9, "Le jeu de l'oie", 'Sur pied'), (11, 'En cas d\'urgence', "Vite, de l'aide !"), (12, 'Lecture', 'Ludo est malade'), (14, 'An tan lontan', 'Les bains de Dolé'), (16, 'La plante du mois', 'Gouyav, le goyavier'), (17, "L'animal du mois", 'Moustik, le moustique'),
       (18, 'Mémoire du pays', 'Rimèd razyé, les plantes qui soignent'), (19, 'Mots croisés et solutions', 'Onze mots du numéro'), (20, 'La carte du numéro', 'Pongnèt, et la cascade'), (21, 'À ne pas rater', 'Le calendrier de janvier'), (22, 'Notre application', 'Le défi du mois')]
pages.append('<div class="colonne">' + decor('ravine_chaude', 'width:100%;height:100%;display:block', '0% 100%') + svg('0 0 70 297', pp(DOK, 23, 293, 1.05, geste='salut'), 'position:absolute;inset:0;width:70mm;height:297mm') + '</div>' + boite(76, 16, 122, 60, f'<div class="moien">{kr("Ki jan a-w ?")}</div><p class="gd">« Comment vas-tu ? » D\'habitude, on répond que tout va bien. Et les autres jours ? Ce mois-ci, Ludo a mal à la gorge. Il appelle, il consulte, il se repose. Vous apprendrez à dire ce qui ne va pas, et à aider quelqu\'un.</p>')
 + boite(76, 69, 122, 155, ''.join(f'<div class="som"><b><span>{p}</span></b><div><strong>{t}</strong><span>{s}</span></div></div>' for p, t, s in SOM), 'serre')
 + boite(10, 18, 52, 96, "<h2>Vous saurez</h2><ul><li>prendre un rendez-vous</li><li>dire où vous avez mal</li><li>répondre au médecin</li><li>donner un conseil</li><li>appeler à l'aide</li></ul>", 'clair')
 + boite(10, 122, 52, 96, '<h2>Mode d\'emploi</h2><p><b class="kc">En rouge</b>, le kréyòl. Lisez-le à voix haute.</p><p>Le crayon <span class="cr">✎</span> signale un exercice. Solutions page 19.</p><p>Ce magazine apprend des mots. <b>Il ne remplace pas un médecin.</b></p>', 'clair')
 + mentions(227, 56, SOURCES, 'Lora et Source Sans 3', 76, 122, 'oursclair'))

# 3 le rendez-vous
SMS = [('g', 'Bonjou ! Ès ou té ké pé ban-mwen on randévou ?', 'Bonjour ! Pourriez-vous me donner un rendez-vous ?'), ('d', 'Byen bonjou, misyé ! Ki koté ou ni mal ?', 'Bien le bonjour, monsieur ! Où avez-vous mal ?'),
       ('g', 'Gòj an mwen ka fè mwen mal, é an ni lafyèv.', "J'ai mal à la gorge, et j'ai de la fièvre."), ('d', 'Dépi ki tan ?', 'Depuis combien de temps ?'),
       ('g', 'Dépi yè.', 'Depuis hier.'), ('d', 'Doktè-la ké vwè-w dèmen, a dizè.', 'Le médecin vous verra demain, à dix heures.')]
VA = [('Kò an mwen pa bon.', 'Je ne me sens pas bien.'), ('An las.', 'Je suis fatigué.'), ('An ka tousé.', 'Je tousse.'), ('An pa pli mal.', 'Je ne vais pas trop mal.')]
pages.append(rub('Au téléphone', 'Prendre rendez-vous', "Ludo n'est pas bien. Il appelle le cabinet. Lisez à deux voix, puis changez de rôle.")
 + boite(12, 60, 186, 122, ''.join(f'<p class="{q}">{kr(a)}<small>{b}</small></p>' for q, a, b in SMS), 'sms')
 + boite(12, 190, 90, 90, '<h2>Dire comment on va</h2><table class="voc">' + ''.join(f'<tr><td>{kr(a)}</td></tr><tr><td style="border:0;padding:0 0 1mm;color:#33475C;font-weight:400">{b}</td></tr>' for a, b in VA) + '</table>', 'clair')
 + boite(108, 190, 90, 90, f'<h2><span class="cr">✎</span> À vous d\'appeler</h2><p>{KR("Ki koté ou ni mal ?")}</p><p class="lig"><i></i></p><p>{KR("Dépi ki tan ?")}</p><p class="lig"><i></i></p><p>Et demandez votre rendez-vous :</p><p class="lig">{KR("Ès ou té ké pé")} <i></i></p>', 'exo'))

# 4-5 au cabinet
def salle():
    """Le cabinet : un mur, une fenêtre sur le jardin, l'affiche des lettres."""
    mur = 'M-60-60H150V90H-60Z M35 4H57V34H35Z'
    lettres = '<text x="21" y="-9.6" text-anchor="middle" font-size="5.4" font-weight="700" fill="#33475C" letter-spacing="1.2">É A O K È</text>'
    return (f'<path d="{mur}" fill="#DCE9E4" fill-rule="evenodd"/><path d="M-60 46H150V90H-60Z" fill="#9CC3B8"/><path d="M-60 45H150V47H-60Z" fill="#FFFDF5"/>'
            f'<path d="M35 4H57V34H35Z M46 4V34 M35 19H57" fill="none" stroke="{TRANCHE}" stroke-width="2.2"/><path d="M35 4H57V34H35Z M46 4V34 M35 19H57" fill="none" stroke="#FFFDF5" stroke-width="1.4"/>'
            f'<rect x="5" y="-16" width="32" height="9" fill="#10202A" opacity=".2" transform="translate(.6 .8)"/><rect x="5" y="-16" width="32" height="9" fill="#FFFDF5"/>{lettres}')
PAN = [('g', 'Bonjou, misyé ! Ki koté ou ni mal ?', 'Bonjour, monsieur ! Où avez-vous mal ?'), ('d', 'Gòj an mwen ka fè mwen mal, é an ka tousé.', "J'ai mal à la gorge, et je tousse."),
       ('g', 'Wouvè bouch a-w, souplé. Ès ou ka dòmi byen ?', "Ouvrez la bouche, s'il vous plaît. Dormez-vous bien ?"), ('d', 'Awa, an pa ka dòmi. An las !', 'Non, je ne dors pas. Je suis fatigué !'),
       ('g', 'Fò ou rété kouché pannan dé jou.', 'Il faut rester couché pendant deux jours.'), ('d', 'Dé jou ! Mèsi, doktè. Ovwa !', 'Deux jours ! Merci, docteur. Au revoir !')]
def case(i):
    x = 62 if i == 2 else 70
    return pan(i + 1, PAN[i][0], kr(PAN[i][1]), PAN[i][2], 'ravine_chaude', salle() + pp(DOK, 20, 58, .8, geste='parler' if i in (0, 4) else 'bas') + pp(LUDO, x, 58, .8, inv=True, geste='salut' if i == 5 else 'bas'), (20, 58, .8) if PAN[i][0] == 'g' else (x, 58, .8), '60% 100%', 30)
pages.append(rub('Une scène, six répliques', 'Au cabinet', 'Dix heures. Ludo entre, et la conversation commence.', h=52) + boite(12, 74, 186, 206, ''.join(case(i) for i in range(4)), 'pans'))
Q = [('Ki koté ou ni mal ?', 'Où avez-vous mal ?', 'Vant an mwen ka fè mwen mal.', "J'ai mal au ventre."), ('Dépi ki tan ?', 'Depuis combien de temps ?', 'Dépi lendi.', 'Depuis lundi.'), ('Ou ni alèji ?', 'Avez-vous des allergies ?', 'Awa, an pa ni.', "Non, je n'en ai pas."), ('Ou ka pran rimèd ?', 'Prenez-vous des médicaments ?', 'Wi, touléjou.', 'Oui, tous les jours.'), ('Ki laj a-w ?', 'Quel âge avez-vous ?', 'An ni swasant an.', "J'ai soixante ans.")]
ORDQ = [3, 0, 4, 2, 1]; REPQ = [chr(97 + ORDQ.index(i)) for i in range(5)]
pages.append('<i data-titre="Au cabinet, suite" hidden=""></i>' + boite(12, 16, 186, 104, ''.join(case(i) for i in (4, 5)), 'pans')
 + boite(12, 126, 186, 94, '<h2><span class="cr">✎</span> Quelle réponse va avec quelle question ?</h2><div style="display:flex;gap:8mm"><div style="flex:1.12">' + ''.join(f'<p class="lig" style="margin:0 0 3mm;flex-wrap:nowrap"><span style="width:auto;flex:none">{i}. {KR(a)}<br><small>{b}</small></span> <i></i></p>' for i, (a, b, _, _) in enumerate(Q, 1)) + '</div><div style="flex:1">' + ''.join(f'<p style="margin:0 0 3mm"><b>{chr(97+k)}.</b> {KR(Q[i][2])}<br><small>{Q[i][3]}</small></p>' for k, i in enumerate(ORDQ)) + '</div></div>', 'exo')
 + boite(12, 230, 90, 50, '<h2>Les mots du cabinet</h2><table class="voc">' + ''.join(f'<tr><td>{kr(a)}</td><td>{b}</td></tr>' for a, b in [('doktè', 'le médecin'), ('rimèd', 'le médicament'), ('lòdonans', "l'ordonnance"), ('lafyèv', 'la fièvre')]) + '</table>', 'jaune')
 + boite(108, 230, 90, 50, f"<h2><span class='cr'>✎</span> Et vous ?</h2><p>{KR('Ès ou ka dòmi byen ?')} Répondez.</p><p class='lig'><i></i></p><p class='lig'><i></i></p>", 'exo'))

# 6 la règle : X an mwen ka fè mwen mal
P6 = [('an mwen', 'fè mwen', "j'ai mal"), ('a-w', 'fè-w', 'tu as mal, vous avez mal'), ('a-y', 'fè-y', 'il ou elle a mal'), ('an nou', 'fè nou', 'nous avons mal'), ('a-zòt', 'fè zòt', 'vous avez mal'), ('a-yo', 'fè yo', 'ils ou elles ont mal')]
for a, b, _ in P6: kr(f'Tèt {a} ka {b} mal')
def schema():
    o = ''
    for x, l, t, c, f in ((4, 30, 'Tèt', '#1F6B3A', 'la tête'), (37, 46, 'an mwen', '#C41627', 'à moi'), (86, 38, 'ka fè', '#1F6B3A', 'fait'), (127, 32, 'mwen', '#C41627', 'à moi'), (162, 22, 'mal', '#1F6B3A', 'mal')):
        o += f'<rect x="{x+.6}" y="7" width="{l}" height="17" fill="#10202A" opacity=".18"/><rect x="{x}" y="6" width="{l}" height="17" fill="{c}"/><text x="{x+l/2}" y="17.8" text-anchor="middle" font-size="9.4" font-weight="700" fill="#FFFDF5" style="font-family:Lora">{t}</text><text x="{x+l/2}" y="31" text-anchor="middle" font-size="5.2" fill="#33260F">{f}</text>'
    o += '<path d="M60 35V40H143V35" fill="none" stroke="#C41627" stroke-width="1.1"/><text x="101.5" y="47" text-anchor="middle" font-size="5.4" font-weight="700" fill="#C41627">la même personne, deux fois</text>'
    return svg('0 0 188 50', o, 'width:178mm;height:47.4mm;margin:0 auto')
pages.append(rub('La règle du numéro', 'Tèt an mwen ka fè mwen mal' if kr('Tèt an mwen ka fè mwen mal') else '', "En français, <b>j'ai mal à la tête</b>. En kréyòl, c'est la tête qui agit : elle <b>me fait mal</b>.")
 + boite(12, 60, 186, 58, schema(), 'jaune')
 + boite(12, 126, 186, 68, ex('Vant a-w ka fè-w mal ?', ['a-w', 'fè-w'], 'Tu as mal au ventre ?', 'oui') + ex('Do a-y ka fè-y mal.', ['a-y', 'fè-y'], 'Il a mal au dos. Elle a mal au dos.', 'non') + ex('Pyé an nou ka fè nou mal.', ['an nou'], 'Nous avons mal aux pieds.', 'non') + ex('Zyé a-yo ka fè yo mal.', ['a-yo'], 'Ils ont mal aux yeux.', 'oui'), 'exs')
 + boite(12, 202, 106, 79, '<h2>Les six personnes</h2><table class="ptc">' + ''.join(f'<tr><td class="kr" style="width:58%;white-space:nowrap">Tèt <b>{a}</b> ka <b>{b}</b> mal</td><td colspan="2">{c}</td></tr>' for a, b, c in P6) + '</table>', 'clair', 'font-size:11.8pt')
 + boite(124, 202, 74, 79, f"<h2>Plus court</h2><p>Pour trois douleurs, un seul mot suffit :</p><p>{KR('maltèt')}, le mal de tête<br>{KR('maldan')}, le mal de dents<br>{KR('maldo')}, le mal de dos</p><p style='margin:0'>{KR('An ni on maltèt.')}<br>J'ai mal à la tête.</p>", 'jaune'))

# 7 le corps
CORPS = [('tèt', 'la tête', 1, -51.5, 40, -58), ('zyé', "l'œil", 4.2, -37.6, 40, -40), ('zòrèy', "l'oreille", -7.4, -34, -38, -40), ('bouch', 'la bouche', 3.4, -29.4, 40, -22), ('gòj', 'la gorge', -1.4, -20.6, -38, -18), ('koud', 'le coude', -17.6, 9, -38, 6), ('pongnèt', 'le poignet', -15.8, 25.5, -38, 30), ('vant', 'le ventre', 1, 21, 40, 16)]
def corps():
    k = 1.28; X, Y = 45, 84; o = pp(LUDO, X, Y, k)
    for i, (w, _, x, y, a, b) in enumerate(CORPS, 1):
        kr(w); x1, y1, x2, y2 = X + x*k, Y + y*k, X + a*.98, Y + b*k
        o += f'<path d="M{x1:.1f} {y1:.1f}L{x2:.1f} {y2:.1f}" stroke="#FFFDF5" stroke-width="1.7"/><path d="M{x1:.1f} {y1:.1f}L{x2:.1f} {y2:.1f}" stroke="{CORAIL}" stroke-width=".7"/><circle cx="{x1:.1f}" cy="{y1:.1f}" r="1.2" fill="{CORAIL}" stroke="#FFFDF5" stroke-width=".5"/><circle cx="{x2:.1f}" cy="{y2:.1f}" r="4.2" fill="{CORAIL}" stroke="#FFFDF5" stroke-width=".7"/><text x="{x2:.1f}" y="{y2+2:.1f}" text-anchor="middle" font-size="5.6" font-weight="700" fill="#fff">{i}</text>'
    return o
TROU = [('Gòj an mwen ka', 'fè mwen', 'mal.', "J'ai mal à la gorge."), ('Jounou a-y ka', 'fè-y', 'mal.', 'Elle a mal au genou.'), ('Zyé a-w ka', 'fè-w', 'mal ?', 'Tu as mal aux yeux ?'), ('Bra an nou ka', 'fè nou', 'mal.', 'Nous avons mal aux bras.'), ('Do a-yo ka', 'fè yo', 'mal.', 'Ils ont mal au dos.')]
for a, b, c, _ in TROU: kr(f'{a} {b} {c}')
pages.append(rub('Le corps', 'Où avez-vous mal ?', 'Huit endroits, huit mots. Dites-les en les montrant sur vous.')
 + fenetre(12, 60, 90, 146, 'bains_jaunes', '', '80% 100%').replace('</div>', svg('0 0 90 146', corps(), 'position:absolute;inset:0;width:100%;height:100%') + '</div>', 1)
 + boite(108, 60, 90, 146, '<h2><span class="cr">✎</span> Écrivez les mots</h2><p>À placer : ' + ', '.join(KR(w) for w in sorted(c[0] for c in CORPS)) + '.</p>' + ''.join(f'<p class="lig" style="margin:0 0 4.4mm"><b>{i}.</b> <i></i> <small>{f}</small></p>' for i, (_, f, *_) in enumerate(CORPS, 1)), 'exo')
 + boite(12, 214, 186, 67, '<h2><span class="cr">✎</span> La même personne, deux fois</h2>' + ''.join(f'<p class="lig" style="margin:0 0 1.6mm;flex-wrap:nowrap"><span style="width:auto;white-space:nowrap">{i}. {f"<b class=kr>{a}</b>"}</span> <i style="flex:0 0 34mm"></i> <span style="width:auto;white-space:nowrap"><b class="kr">{c}</b> <small>{f}</small></span></p>' for i, (a, _, c, f) in enumerate(TROU, 1)), 'exo'))

# 8 conseiller
FO = [('Fò ou dòmi.', 'Il faut que tu dormes.'), ('Fò ou bwè dlo.', "Il faut que tu boives de l'eau."), ('Fò ou vwè on doktè.', 'Il faut que tu voies un médecin.')]
PA = [('Pa kouri !', 'Ne cours pas !'), ('Pa bwè dlo-la !', 'Ne bois pas cette eau !'), ('Pa ay travay !', 'Ne va pas travailler !')]
PB = [('An las.', 'Je suis fatigué.', 'Fò ou dòmi.', 'Dors.'), ('An swèf.', "J'ai soif.", 'Fò ou bwè dlo.', "Bois de l'eau."), ('An fen.', "J'ai faim.", 'Fò ou manjé.', 'Mange.'), ('An ni on maldan.', "J'ai mal aux dents.", 'Pa manjé sik !', 'Pas de sucre !'), ('Solèy-la cho.', 'Le soleil est chaud.', 'Pwan chapo a-w !', 'Prends ton chapeau !')]
ORDP = [2, 4, 0, 3, 1]; REPP = [chr(97 + ORDP.index(i)) for i in range(5)]
tab = lambda l: '<table class="ptc">' + ''.join(f'<tr><td class="kr" style="width:50%">{kr(a)}</td><td colspan="2">{b}</td></tr>' for a, b in l) + '</table>'
pages.append(rub('Donner un conseil', 'Il faut, il ne faut pas', f'{KR("Fò")} pour ce qui est nécessaire, {KR("Pa")} pour ce qui est déconseillé. Le verbe, lui, ne change pas.')
 + boite(12, 64, 90, 60, '<h2>Il faut</h2>' + tab(FO), 'clair') + boite(108, 64, 90, 60, '<h2>Il ne faut pas</h2>' + tab(PA), 'jaune')
 + boite(12, 134, 186, 34, ex('Fò ou bwè dlo.', ['Fò ou'], "Il faut que tu boives de l'eau.", 'oui') + ex('Pa bwè dlo-la !', ['Pa'], 'Ne bois pas cette eau !', 'non'), 'exs')
 + boite(12, 178, 122, 102, '<h2><span class="cr">✎</span> À chacun son conseil</h2><div style="display:flex;gap:5mm"><div style="flex:1">' + ''.join(f'<p class="lig" style="margin:0 0 3mm;flex-wrap:nowrap"><span style="width:auto;flex:none">{i}. {KR(a)}<br><small>{b}</small></span> <i></i></p>' for i, (a, b, _, _) in enumerate(PB, 1)) + '</div><div style="flex:1">' + ''.join(f'<p style="margin:0 0 3mm"><b>{chr(97+k)}.</b> {KR(PB[i][2])}<br><small>{PB[i][3]}</small></p>' for k, i in enumerate(ORDP)) + '</div></div>', 'exo')
 + boite(140, 178, 58, 102, f"<h2><span class='cr'>✎</span> Et vous ?</h2><p>Un ami tousse. Donnez deux conseils.</p><p class='lig'>{KR('Fò ou')} <i></i></p><p class='lig'><i></i></p><p class='lig'>{KR('Pa')} <i></i></p><p class='lig'><i></i></p>", 'exo'))

# 9-10 le jeu de l'oie, puis les règles et les réponses
CARTES = [('dent', 'dan', 'la dent', 'Dan-lasa ka fè mwen soufè.', '#EAF1F2'), ('main_', 'men', 'la main', 'Lavé men a-w !', '#A96C43'), ('pied', 'pyé', 'le pied', 'An blésé pyé an mwen.', '#8E5532'), ('coeur', 'kè', 'le cœur', 'An ni mal an kè an mwen.', '#C41627'), ('oreille', 'zòrèy', "l'oreille", 'Zòrèy a-y ka fè-y mal.', '#A96C43'), ('bouche', 'bouch', 'la bouche', 'Wouvè bouch a-w !', '#C2453E'),
          ('eau', 'dlo', "l'eau", 'Fò ou bwè dlo.', '#2E8FB3'), ('lunettes', 'linèt', 'les lunettes', 'An kasé linèt an mwen.', '#33475C'), ('hopital', 'lopital', "l'hôpital", 'Ola lopital-la yé ?', '#C41627'), ('calendrier', 'randévou', 'le rendez-vous', 'An ni on randévou dèmen.', '#0E5C73'), ('lettre', 'lòdonans', "l'ordonnance", 'Mi lòdonans a-w.', '#F2B632'), ('soup', 'soup', 'la soupe', 'Soup-la cho !', '#0E7C86')]
from jeux import *
OBJETS.update((c[0], c[4]) for c in CARTES); D = {n: objet(n, '', 90) for n, *_ in CARTES}; CARTES = [c[:4] for c in CARTES]
DEFIS = [('Dites où vous avez mal.', 'Gòj an mwen ka fè mwen mal.'), ('Demandez un rendez-vous.', 'Ès ou té ké pé ban-mwen on randévou ?'), ('Conseillez le repos à un ami.', 'Fò ou dòmi, ou las.'), ('Appelez les secours.', 'Kriyé on lanbilans !'), ("Demandez à quelqu'un où il a mal.", 'Ki koté ou ni mal ?'), ('Dites que vous avez mal à la tête.', 'An ni on maltèt.')]
SURPRISES = [('Vous avez bien dormi.', 'Avancez de 2'), ("La salle d'attente est pleine.", 'Passez un tour'), ('Un bon bain chaud !', 'Avancez de 3'), ('Vous toussez encore.', 'Reculez de 2')]
pages.append(oie("Le jeu de l'oie : sur pied !", CARTES, D, 'ravine_chaude', DEFIS, SURPRISES, 8, '40% 50%'))
pages.append(regles(CARTES, D, DEFIS, "Avancez case par case, et répondez à voix haute."))

# 11 l'urgence
NUM = [('15', 'le Samu', 'Une urgence médicale'), ('112', 'partout en Europe', "Toute urgence"), ('114', 'par SMS', 'Pour les personnes sourdes ou malentendantes')]
URG = [('Anmwé !', 'Au secours !'), ('Ni on moun blésé.', "Il y a une personne blessée."), ('Kriyé on lanbilans !', 'Appelez une ambulance !'), ('I pé pa respiwé byen.', "Elle n'arrive pas à bien respirer."), ('Pa boujé !', 'Ne bougez pas !'), ('Nou la pou édé-w.', 'Nous sommes là pour vous aider.')]
QUIDIT = [('Kriyé on doktè, vitman !', 'Appelez un médecin, vite !', 'A'), ('Ola ou yé ?', 'Où êtes-vous ?', 'S'), ('Moun-la ka palé ?', 'La personne parle ?', 'S'), ('I tonbé an lari-la.', 'Il est tombé dans la rue.', 'A'), ('Rété èvè-y, nou ka vin.', 'Restez avec lui, nous arrivons.', 'S')]
pages.append(rub("En cas d'urgence", "Vite, de l'aide !", 'Trois numéros à connaître, six phrases à savoir dire sans réfléchir.')
 + ''.join(boite(12 + 63*i, 60, 60, 44, f'<p style="font:700 40pt/1 Lora;color:var(--acc);margin:0;text-align:center">{a}</p><p style="margin:1.6mm 0 0;text-align:center;line-height:1.2"><b>{b}</b><br><small>{c}</small></p>', 'jaune') for i, (a, b, c) in enumerate(NUM))
 + boite(12, 114, 186, 62, '<h2>À dire tout de suite</h2><div style="display:grid;grid-template-columns:1fr 1fr;gap:3mm 8mm">' + ''.join(f'<p style="margin:0;line-height:1.25"><b class="kr" style="font-size:15pt">{kr(a)}</b><br>{b}</p>' for a, b in URG) + '</div>', 'clair')
 + boite(12, 186, 122, 95, '<h2><span class="cr">✎</span> Qui parle ?</h2><p><b>A</b> pour la personne qui appelle, <b>S</b> pour les secours.</p>' + ''.join(f'<p class="lig" style="margin:0 0 2.4mm;flex-wrap:nowrap"><span style="width:auto;flex:none">{i}. {KR(a)}<br><small>{b}</small></span> <i></i></p>' for i, (a, b, _) in enumerate(QUIDIT, 1)), 'exo')
 + boite(140, 186, 58, 95, f"<h2>Avant de raccrocher</h2><p>Dites <b>où</b> vous êtes, et <b>ce qui</b> s'est passé.</p><p>{KR('An Bastè, bò mawché-la.')}<br><small>À Basse-Terre, à côté du marché.</small></p><p style='margin:0'>En français ou en kréyòl, parlez lentement. Ne raccrochez pas le premier.</p>", 'jaune'))

# 12-13 lecture
TXT = ["Lendi maten, Ludo pa lévé. Tèt a-y té ka fè-y mal, é i té ni lafyèv.", "Nina vin vwè-y. « Rété kouché ! », i di. I ba-y dlo, é i kriyé on doktè.", "Doktè-la gadé zyé a-y, zòrèy a-y é gòj a-y. « Sé lagrip », i di. « Fò ou dòmi ! »",
       "Mawdi, Man Titin rivé èvè on soup. « Manjé ! Soup-la cho, i bon pou gòj a-w ! » Ludo manjé tout soup-la.", "Mèkrèdi, i bwè onlo dlo, é i dòmi. Nina té ka li on liv bò kabann-la." , "Jédi maten, Ludo lévé, i ri, é i mandé on bokit ! Lafyèv-la pati. Nina té kontan."]
if 'mèkrèdi' not in VOCAB: TXT[4] = TXT[4].replace('Mèkrèdi', 'Mèwkrédi')
GLO = [('vin vwè-y', 'est venue le voir'), ('rété kouché', 'reste couché'), ('i ba-y', 'elle lui a donné'), ('i kriyé', 'elle a appelé'), ('gadé', 'a regardé'), ('lagrip', 'la grippe'), ('i bon pou', "c'est bon pour"), ('onlo dlo', "beaucoup d'eau"), ('té ka li', 'lisait'), ('bò kabann-la', 'à côté du lit'), ('i mandé', 'il a demandé'), ('pati', 'partie')]
QR = [('Ki moun ki malad ?', 'Ludo'), ('Ka doktè-la di ?', 'Sé lagrip'), ('Ka Man Titin pòté ?', 'on soup'), ('Ki jou Ludo lévé ?', 'jédi'), ('Ka i mandé ?', 'on bokit')]
pages.append(rub('Lecture', kr('Ludo malad'), h=109, corps=pp(NINA, 66, 100, .98, geste='parler') + pp(LUDO, 128, 100, .98, inv=True), pos='100% 60%') + boite(12, 118, 118, 164, ''.join(f'<p style="font-size:16pt;line-height:1.38;margin-bottom:3mm">{kr(t)}</p>' for t in TXT), 'lect')
 + boite(136, 122, 62, 154, '<h2>Les mots nouveaux</h2><table class="voc" style="font-size:12.2pt">' + ''.join(f'<tr><td>{kr(a)}</td><td>{b}</td></tr>' for a, b in GLO) + '</table>', 'clair'))
pages.append(bandeau(92, corps=pp(TITIN, 82, 84, .92, geste='parler') + pp(LUDO, 142, 84, .92, inv=True), pos='0% 100%')
 + boite(12, 100, 186, 84, '<h2><span class="cr">✎</span> Répondez en quelques mots</h2>' + ''.join(f'<p class="lig">{i}. {KR(q)} <i></i></p>' for i, (q, _) in enumerate(QR, 1)) + f"<p class='pt'>{KR('Ki moun')} : qui. {KR('Ki jou')} : quel jour. {KR('Ka')} : que, quoi.</p>", 'exo')
 + boite(12, 194, 110, 87, '<h2><span class="cr">✎</span> Et vous, la dernière fois ?</h2><p>Vous étiez malade. Racontez en quatre phrases.</p>' + ''.join(f'<p class="lig">{KR(a)} <i></i></p>' for a in ['An té ni', 'Doktè-la di mwen', 'An bwè', 'Apwé, an']), 'exo')
 + boite(130, 194, 68, 87, f"<h2>Deux mots à connaître</h2><p>{KR('Rimèd razyé')} : les remèdes tirés des plantes, du jardin ou des bois.</p><p>{KR('Dòktè-fèy')}, « docteur-feuille » : la personne qui connaît ces plantes.</p><p style='margin:0'>Une plante peut aussi être dangereuse. Avant d'en prendre, demandez à un pharmacien.</p>", 'jaune'))

# 14-15 an tan lontan (sources : magazine/LIEUX.md)
from antan import double, reponses, en_place, marchande, pois, raies, FRUITS, dame_jeanne
from personnages import madras
TEKA = [('Do a-y ka fè-y mal.', 'Il a mal au dos.', 'Do a-y té ka fè-y mal.'), ('Pyé a-yo ka fè yo mal.', 'Ils ont mal aux pieds.', 'Pyé a-yo té ka fè yo mal.'), ('Moun ka bengné èvè chapo.', 'Les gens se baignent avec un chapeau.', 'Moun té ka bengné èvè chapo.'), ('Dlo-la cho.', "L'eau est chaude.", 'Dlo-la té cho.')]
for *_, r in TEKA: kr(r)
pages += double('Les bains de Dolé', "Mal au dos, mal aux genoux ? Au début du XXe siècle, on allait aussi chercher du soulagement dans l'eau chaude du volcan.",
    [('dole-bassin', 58.2, 'Les eaux thermales de Dolé, à Gourbeyre.'), ('ravine-chaude-lamentin-86', 61.7, 'La source thermale de la Ravine Chaude, au Lamentin.')],
    f"<p>{KR('Ès ou ka vwè sa ?')} Est-ce que vous voyez cela ?</p><p>{KR('moun an dlo-la')}, des gens dans l'eau<br>{KR('on gwo wòch')}, un gros rocher<br>{KR('on kaz')}, une case</p><p>À Dolé, les baigneurs ont la tête couverte. Au-dessus d'eux, on est venu bien habillé, en costume et en robe blanche.</p><p style='margin:0'>Au Lamentin, la grande case de bois a presque les pieds dans l'eau.</p>",
    ('La vie en ce temps-là', "<p>Près du volcan, des sources chaudes sortent de terre. On dit qu'elles soulagent, et l'on vient de loin.</p><p>Il n'y a pas de grande piscine : un bassin entre les rochers, quelques marches, une cabane pour se changer.</p><p>On se baigne habillé. Certaines dames gardent même leur chapeau.</p><p style='margin:0'>Et l'on ne vient pas pour une heure : les paniers et la dame-jeanne disent que l'on reste la journée.</p>"),
    ('ravine_chaude', en_place(marchande('#8E5532', '#FFFDF5', pois('#FFFDF5', '#1F6B5A'), madras(), FRUITS()), 112, 37.5, .4) + en_place(marchande('#754123', '#B4502F', pois('#B4502F', '#FFE9C9'), madras(1, '#DDE9EC'), dame_jeanne(), forme='fine'), 146, 37.5, .4, True)),
    ("De l'eau à 33 degrés", "<p>À Dolé, la source principale sort à 33 degrés. À la Ravine Chaude, l'eau est un peu plus chaude encore.</p><p style='margin:0'>On y retrouve la famille et les voisins. On parle, on rit, on se repose : cela aussi fait du bien.</p>"),
    ('dole-escalier', 90, 58.4, "Dolé : l'escalier qui descend au bassin."),
    ('An tan lontan', '<p>Racontez comme autrefois. Glissez ' + KR('té') + ' devant ' + KR('ka') + '. Sans ' + KR('ka') + ', ' + KR('té') + ' suffit : ' + KR('dlo-la bèl, dlo-la té bèl') + ', « l\'eau était belle ».</p>' + reponses([(a, b) for a, b, _ in TEKA])),
    'Photos : cartes postales anciennes, début du XXe siècle. Température : É. Jennings, « À la cure, les coloniaux ! ».', ' '.join(f'{i}. {r}' for i, (*_, r) in enumerate(TEKA, 1)))

# 16 la plante du mois. Chaque fait a sa source dans LIEUX.md ; les mots viennent du corpus et des gloses.
from nature import pied_gouyavier, herbe, feuille_ovale, fruit_gouyav, papier, moustik, soukoup, FEUILLE, FEUILLE_CLAIRE
GOU_MOTS = [('gouyav', 'la goyave'), ('pyébwa', "l'arbre"), ('fèy', 'la feuille'), ('flè', 'la fleur'), ('grenn', 'la graine'), ('jaden', 'le jardin'), ('dou', 'doux')]
GOU_EX = [('la feuille', 'fèy'), ('la fleur', 'flè'), ('la graine', 'grenn'), ("l'arbre", 'pyébwa')]
for _, b in GOU_EX: kr(b)
pages.append(rub('La plante du mois', 'Gouyav, le goyavier', "Tout le monde connaît le fruit. C'est la feuille, pourtant, qui est inscrite au registre des plantes médicinales.", h=44, pos='50% 60%')
 + fenetre(12, 66, 186, 66, 'traversee', herbe(0, 50, 186, 16)
           + pied_gouyavier(64, 54, 1.45)
           + f'<g transform="translate(86 52)">{fruit_gouyav(3)}</g>'            # deux goyaves tombées au pied
           + f'<g transform="translate(93 53.4)">{fruit_gouyav(2.6)}</g>'
           + f'<g transform="translate(176 48) rotate(24)">{papier(feuille_ovale(9), FEUILLE_CLAIRE)}</g>')
 + f'<div class="nappe" style="left:116mm;top:114mm;width:54mm">{KR("gouyav")}la goyave, et son arbre</div>'
 + boite(12, 142, 108, 62, f"""<h2>Du jardin à la tisane</h2><p>Le goyavier pousse dans les jardins, au bord des chemins, et tout seul dans les friches. On en connaît le fruit, sucré, plein de graines dures.</p><p>Mais c'est sa <b>feuille</b> qui est inscrite à la Pharmacopée française, la liste officielle des plantes reconnues. Elle y est notée pour les troubles digestifs et le diabète, au titre des usages traditionnels.</p><p style="margin:0">D'autres plantes de chez nous y figurent, comme le bois d'Inde, {KR('bwa denn')}, ou le thé pays, {KR('té péyi')}.</p>""", 'clair', 'font-size:12.4pt;line-height:1.26')
 + boite(126, 142, 72, 62, '<h2>Les mots du goyavier</h2><table class="voc">' + ''.join(f'<tr><td>{kr(a)}</td><td>{b}</td></tr>' for a, b in GOU_MOTS) + '</table>', 'jaune vserre', 'font-size:11.6pt')
 + boite(12, 210, 186, 32, """<h2>La date du mois</h2><p style="margin:0"><b style="font:700 15pt/1.1 Lora;color:var(--acc)">1er août 2013.</b> Des plantes de la Guadeloupe, de la Martinique et de La Réunion entrent ce jour-là à la Pharmacopée française, sur la liste de celles qu'on emploie traditionnellement. Des remèdes de jardin, écrits enfin là où les médicaments sont écrits.</p>""", 'clair', 'font-size:12.4pt;line-height:1.26')
 + boite(12, 248, 186, 33, '<h2><span class="cr">✎</span> Écrivez chaque partie de la plante, en kréyòl</h2><div class="duo2">' + ''.join(f'<p class="lig"><span style="width:30mm">{i}. {a}</span><i></i></p>' for i, (a, _) in enumerate(GOU_EX, 1)) + '</div>', 'exo'))

# 17 l'animal du mois. Pas d'yeux sur l'animal (règle du propriétaire).
MOU_MOTS = [('moustik', 'le moustique'), ('dlo', "l'eau"), ('kaz', 'la maison'), ('lafyèv', 'la fièvre'), ('malad', 'malade'), ('doktè', 'le médecin'), ('bèt', "l'animal")]
MOU_VF = [('Ce moustique pique surtout la nuit.', False), ('Il se développe dans la mangrove.', False),
          ("Il pond dans de petites eaux claires, autour de la maison.", True), ("Il s'éloigne peu de l'endroit où il est né.", True)]
pages.append(rub("L'animal du mois", 'Moustik, le moustique', "Il y a une quarantaine d'espèces de moustiques en Guadeloupe. Une seule porte la dengue et le chikungunya.", h=44, pos='50% 70%')
 + fenetre(12, 66, 186, 66, 'place_victoire', herbe(0, 52, 186, 14) + moustik(80, 30, 1.15) + soukoup(120, 53, 1.15), '84% 100%')
 + f'<div class="nappe" style="left:30mm;top:124mm;width:46mm">{KR("moustik")}le moustique</div>'
 + f'<div class="nappe" style="left:150mm;top:118mm;width:44mm">{KR("dlo")}l\'eau claire</div>'
 + boite(12, 142, 108, 62, """<h2>Un animal de la maison</h2><p>Celui qui transmet la dengue et le chikungunya ne vit ni dans la mangrove ni en forêt : il vit chez nous. Il pond dans de petites collections d'eau claire, gouttières, dessous de pots, fûts, vases.</p><p>Il pique dans la journée, surtout au lever et au coucher du soleil.</p><p style="margin:0">Son vol est court : moins de cent mètres autour de l'endroit où il est né. Celui qui vous pique a donc grandi tout près.</p>""", 'clair', 'font-size:12.4pt;line-height:1.26')
 + boite(126, 142, 72, 62, '<h2>Les mots du moustique</h2><table class="voc">' + ''.join(f'<tr><td>{kr(a)}</td><td>{b}</td></tr>' for a, b in MOU_MOTS) + '</table>', 'jaune vserre', 'font-size:11.6pt')
 + boite(12, 208, 90, 32, """<h2>Ce qui se vide</h2><p style="margin:0">Un dessous de pot, un seau, une bâche creuse : l'eau claire oubliée est son berceau. Ce qu'on vide chez soi fait tomber le nombre de piqûres dans la rue.</p>""", 'jaune', 'font-size:11.8pt;line-height:1.24')
 + boite(108, 208, 90, 32, f"""<h2>Ce que dit le corpus</h2><p style="margin:0">{KR('An alèrjik a piké a moustik.')}<br>« Je suis allergique aux piqûres de moustique. »</p>""", 'clair', 'font-size:11.6pt;line-height:1.22')
 + boite(12, 244, 186, 37, '<h2><span class="cr">✎</span> Vrai ou faux ?</h2><table class="vf" style="font-size:11.6pt"><tr><th></th><th>vrai</th><th>faux</th></tr>' + ''.join(f'<tr><td>{i}. {q}</td><td><i></i></td><td><i></i></td></tr>' for i, (q, _) in enumerate(MOU_VF, 1)) + '</table>', 'exo vserre'))
cite('An alèrjik a piké a moustik.')

# 12 (encart) et 18 : le mabouya, et les rimèd razyé. Sources dans LIEUX.md. Aucune dose, aucune recette.
import memoire; memoire.brancher()
from memoire import sitwonel, gwo_ten, mabouya
pages[11] += memoire.saviez(12, 238, 118, 44, 38, '#F3E3C2', '<path d="M0 0H38V44H0Z" fill="#E9D3A6"/>' + ''.join(f'<path d="M0 {y}H38" stroke="#C9AE7C" stroke-width=".6"/>' for y in (9, 20, 31, 42)) + mabouya(20, 23, .62, -52),
    f'<p>Le <b>mabouya</b> fait peur : son nom voudrait dire « mauvais esprit ». Il est pourtant sans danger, et mange les moustiques de la page 17.</p><p style="margin:0">{KR("Mabouya ka manjé moustik.")}<br>Le mabouya mange les moustiques.</p>', '12pt')
RAZ = [('An ka tousé.', 'Je tousse.', 'B'), ('An ni lafyèv.', "J'ai de la fièvre.", 'A'), ('Vant an mwen ka fè mwen mal.', "J'ai mal au ventre.", 'C')]
pages.append(memoire.page(kr('Rimèd razyé'), "Les remèdes des bois et du jardin. Un savoir interdit, transmis quand même, puis reconnu.",
    ('sofaia', '<path d="M-2 38Q46 32 93 37T188 35V80H-2Z" fill="#6FA552"/>' + herbe(-2, 62, 190, 18) + pp(TITIN, 28, 74, .84, geste='parler') + pp(NINA, 164, 74, .84, inv=True)
        + sitwonel(71, 68, .9) + gwo_ten(103, 68, .8) + pied_gouyavier(135, 68, .84)),
    [],
    ('Un savoir qui a résisté', "<p>En 1743, le roi défend aux esclaves des colonies de préparer des remèdes et de soigner les malades. La peine peut aller jusqu'à la mort. La Guadeloupe enregistre le texte la même année.</p><p>Le savoir passe pourtant, de bouche à oreille, du jardin à la case.</p><p style='margin:0'>Longtemps encore, ces plantes restent absentes du registre officiel. La loi de 2009 leur en ouvre la porte.</p>"),
    [('rimèd', 'le remède'), ('razyé', 'les broussailles'), ('fèy', 'la feuille'), ('jaden', 'le jardin'), ('dòktè-fèy', 'qui soigne par les plantes'), ('swen', 'le soin'), ('konnèt', 'connaître')],
    ('Trois plantes, trois usages', "<p style='margin:0 0 1mm'><b>A. La citronnelle :</b> le rhume, la toux, la fièvre.<br><b>B. Le gros thym :</b> la toux.<br><b>C. La feuille de goyavier :</b> la digestion.</p><p style='margin:0'>C'est la tradition, pas une ordonnance. <b>Avant d'en prendre, demandez à un pharmacien.</b></p>"),
    ('Quelle plante, autrefois ?', '<p style="margin:0 0 1mm">Écrivez A, B ou C.</p>' + ''.join(f'<p class="lig" style="margin:0;font-size:12pt;min-height:9mm;flex-wrap:nowrap"><span style="width:auto;white-space:nowrap;flex:1">{i}. {KR(a)}</span><i style="flex:0 0 11mm"></i></p>' for i, (a, _, _) in enumerate(RAZ, 1))),
    ' · '.join(f'{i}. {r}' for i, (*_, r) in enumerate(RAZ, 1)) + '. La citronnelle convient aussi pour la toux.', cadrage='50% 0%')
 + ''.join(f'<div class="nappe" style="left:{x}mm;top:138mm;width:{l}mm;padding:1.4mm 0"><b style="font-size:11.4pt">{t}</b></div>' for t, x, l in (('A. la citronnelle', 66, 34), ('B. le gros thym', 102, 30), ('C. le goyavier', 134, 28))))

# 19 mots croisés
DEF = dict(TÈT='Elle porte le chapeau', GÒJ='Ludo y a mal', LAFYÈV='Elle fait monter le thermomètre', DOKTÈ='On prend rendez-vous pour le voir', LOPITAL="L'ambulance y conduit", PONGNÈT='Entre la main et le bras', RIMÈD="Il est écrit sur l'ordonnance", SOUP='Man Titin en apporte une', LINÈT='Pour mieux voir', LAGRIP='Elle cloue Ludo au lit', MALDAN='On appelle le dentiste')
for w in DEF: kr(w.lower())
GX, PX_, LX, HX = croise(DEF); num = numeros(PX_); assert len(PX_) == len(DEF) == 11
WL = [('Fò ou', 'dòmi, ou las.'), ('Pa', 'bwè dlo-la, i pa bon.'), ('Pa', 'kouri, ou ni lafyèv !'), ('Fò ou', 'bwè dlo, ka fè cho.')]
for a, b in WL: kr(f'{a} {b}')
sol_ = S('Page 5', num_l(REPQ)) + S('Page 7', num_l(c[0] for c in CORPS) + '<br>' + num_l(b for _, b, *_ in TROU)) + S('Page 8', num_l(REPP)) + S('Page 11', num_l(q for *_, q in QUIDIT))
EC = min(9.6, 94 / LX, 88 / HX)
pages.append(rub('Mots croisés', 'Onze mots du numéro', f'Sans {KR("-la")}, et avec les accents.')
 + boite(12, 60, 100, 100, svg(f'-.5 -.5 {LX*10+1} {HX*10+1}', grille_croisee(GX, num), f'width:{LX*EC:.1f}mm;height:{HX*EC:.1f}mm;margin:0 auto'), 'cx')
 + boite(118, 62, 80, 98, '<h3>Horizontalement</h3>' + definitions(DEF, PX_, num, 'h') + '<h3 style="margin-top:3mm">Verticalement</h3>' + definitions(DEF, PX_, num, 'v'), 'clair df dfp', 'font-size:12.4pt')
 + boite(12, 171, 186, 110, '<h2>Les solutions</h2><div class="solp"><div>' + sol_ + '</div><div>' + S('Page 13', num_l(b for _, b in QR)) + S('Page 16', num_l(b for _, b in GOU_EX)) + S('Page 17', ' · '.join(f'<b>{i}</b> {"vrai" if v else "faux"}' for i, (_, v) in enumerate(MOU_VF, 1))) + S('Page 20', num_l(a for a, _ in WL))
  + '<h3>Page 19, à l\'envers</h3>' + svg(f'-.5 -.5 {LX*10+1} {HX*10+1}', grille_croisee(GX, num, True), f'width:{min(60, 50*LX/HX):.1f}mm;height:{min(60, 50*LX/HX)*HX/LX:.1f}mm;transform:rotate(180deg)') + '</div></div>', 'jaune deux'))

# 20 la carte
carte_du_numero('pongnèt', 'chassecroise', 1)
pages.append(rub('La carte du numéro', 'Pongnèt, et la cascade', h=96, pos='40% 100%').replace('@D@', 'cascade_ecrevisses')
 + carte_lue('pongnet', 138, 36, 46, ('force', 'scene', 'nom', 'jeu', 'etoiles'))
 + legende(107, [('Le nombre : 7', 'Ses sept lettres.'), ('La scène', 'La cascade, la nuit.'), ('Le mot', KR('pongnèt') + ', poignet'), ('Le jeu', 'Mo an plas, Facile.'), ('Quatre étoiles', 'Très rare.')], '10.4pt')
 + boite(12, 127, 122, 70, """<h2>Derrière la carte, un vrai lieu</h2><p>La <b>Cascade aux Écrevisses</b> se trouve à Petit-Bourg, dans le Parc national de la Guadeloupe. On y arrive par la route de la Traversée, puis par un sentier court et aménagé, le long de la rivière Corossol.</p><p>La forêt humide entoure le bassin. C'est l'une des chutes les plus visitées de l'île : venez tôt.</p><p style="margin:0"><b>Attention :</b> si l'eau monte, ne traversez pas la rivière. Attendez qu'elle baisse.</p>""", 'clair', 'font-size:12.2pt')
 + boite(140, 127, 58, 70, '<h2>À préparer</h2><p>La baignade n\'est pas surveillée, et les pierres glissent.</p><p>Après de fortes pluies, le courant est dangereux.</p><p style="margin:0">Avant de partir, vérifiez que le site est ouvert.</p>', 'jaune')
 + boite(12, 205, 98, 26, f'<h2>À retenir</h2><p style="margin:0">{KR("Pongnèt an mwen ka fè mwen mal.")}<br>J\'ai mal au poignet.</p>', 'jaune', 'font-size:11.8pt;line-height:1.25')
 + boite(116, 205, 82, 26, "<h2>Où la gagner</h2><p style='margin:0'>Dans l'application, onglet <b>Jé</b>, puis <b>Mo an plas</b>, niveau Facile.</p>", 'clair', 'font-size:11.8pt;line-height:1.25')
 + boite(12, 239, 186, 43, f'<h2><span class="cr">✎</span> {kr("Fò ou")} (il faut que tu) ou {kr("Pa")} (ne… pas) ?</h2><div class="duo2" style="row-gap:0">' + ''.join(f'<p class="lig" style="margin:0">{i}. <i></i> <b class="kr">{c}</b></p>' for i, (_, c) in enumerate(WL, 1)) + f'</div><p class="lig" style="margin:0">{KR("Fò nou")} <i></i></p>', 'exo'))

# 21 le calendrier, 22 l'application : touches comptées par clavier.js
PHRASE = 'Awa, tèt an mwen ka fè mwen mal.'
import agenda; agenda.brancher()
pages.append(agenda.page('a2-n02'))
pages.append(promo('a2-n02', 'ravine_chaude_haut', 'Ça ne va pas ?<br>Dites-le.', 'Un clavier qui connaît les mots du kréyòl, et qui vous souffle la suite.',
    'Nina', svg('-16.5 -60 34 34', pp(NINA, 0, 0, 1)), f'<p class="kr">{kr("Bonjou Ludo ! Ki jan a-w ?")}</p>', '@SAISIE@',
    f'<p>Nina prend de vos nouvelles. Répondez-lui :</p><p>{KR(PHRASE)}</p><ol><li>Tapez les premières lettres.</li><li>Touchez le mot dès qu\'il apparaît.</li><li>Recommencez avec votre réponse.</li></ol>', 18, PHRASE,
    '<p><b>Le mois prochain :</b> le carnaval</p><p>famibelle.github.io/KreyolKeyb</p>', pos='0% 100%').replace('@SAISIE@', kr('Awa, tèt an mwen ka') + ' <u>f</u>'))

SUITE = [('', ''), ('', ''), ('ilet_gosier', 'Appeler'), ('bains_jaunes', 'Lire'), ('', 'Répondre'), ('desirade', 'Comprendre'), ('grande_anse', 'Nommer'), ('ilet_gosier', 'Conseiller'), ('', 'Jouer'), ('', 'Réviser'),
         ('desirade', 'Agir'), ('grande_anse', 'Lire'), ('ravine_chaude', 'Écrire'), ('ravine_chaude', 'Regarder'), ('', 'Raconter'),
         ('traversee', 'Planter'), ('place_victoire', 'Observer'), ('traversee', 'Se souvenir'), ('ilet_gosier', 'Jouer'), ('cascade_ecrevisses', 'Découvrir'), ('', 'Sortir'), ('', '')]
ecrire(ICI, pages, 'Klavyé Kréyòl A2, n° 2', SUITE, 'a2', range(1, 23))
