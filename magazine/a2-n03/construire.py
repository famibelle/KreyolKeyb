#!/usr/bin/env python3
"""Numéro 3 du magazine pour adultes qui avancent (A2), le défilé : écrit index.html (20 pages A4).

    python3 magazine/fabriquer.py a2-n03

Tout texte en kréyòl passe par kr() ; les solutions sortent des mêmes données que les exercices.
"""
import sys
from pathlib import Path
ICI = Path(__file__).resolve().parent
sys.path.insert(0, str(ICI.parent))
from adultes import *
import adultes as A_
import jeux; jeux.brancher()
from kannaval import loup, chapeau, pantin, ka, calebassier, calebasse, kwi, chacha, coquille
from kannaval import ROUGE as R_, JAUNE as J_, BLEU as B_, VERT as V_, VIOLET as VI, BLANC as BL, ORANGE as OR
from personnages import pose, plat, fil, madras
from antan import double, reponses, en_place, marchande, pois, raies, FRUITS
pages = []
A_.CSS += '''
.som{padding:.2mm 0!important}.som>b{height:8.2mm}.som>div{line-height:1.12}.som strong{font-size:11.6pt}.som div span{font-size:10pt}
.etq{position:absolute;text-align:center;white-space:nowrap;font-size:10.4pt;line-height:1.2;background:#FFFDF5;padding:1.2mm 0 1.4mm;box-shadow:.4mm .7mm 0 rgba(16,32,42,.3)}.etq b{display:block;font-size:15pt}
.vserre .voc td{padding:.95mm 0}.vserre .vf td,.vserre .vf th{padding:.6mm}
.deux{width:100%;border-collapse:collapse;font-size:13pt;line-height:1.22}.deux td{padding:1.7mm 2mm 1.7mm 0;border-top:.25mm solid var(--fil);width:50%;vertical-align:top}.deux tr:first-child td{border:0}
.rep4 p{display:flex;gap:4mm;align-items:center;margin:0 0 2.2mm;font-size:13.4pt}.rep4 i{width:9mm;height:9mm;border:.45mm solid #3E2910;flex:none}
'''
SUJETS.update({'Ola ou yé ?': ('telephone', '#C41627', 23), 'Tu as vu le défilé ?': ('photo', '#3E4A72', 24), 'Le passé, sans rien ajouter': ('horloge', '#C41627', 24), 'Du direct au souvenir': ('crayon', '#E8A02E', 25),
               'Qui est qui ?': ('loupe', '#0E5C73', 25), 'Cinq questions': ('bulle', '#C41627', 25), 'Onze mots du numéro': ('crayon', '#E8A02E', 25)})
CH, LU = chapeau(R_), loup(3, -39.4, .3, J_)
FACE = pose('M-6.8-44C-7.4-34-4-27.4 1.6-27.2C7-27.4 9-34 8.6-44C6-49.4-4-49.2-6.8-44Z', BL) + plat('M-3.6-40.4Q-.8-42.8 2-40.2Q-.8-38-3.6-40.4Z M4.2-40.2Q6-42.4 7.6-40.4Q6-38.2 4.2-40.2Z', '#17110E') + plat('M-1.6-32.6Q2.4-31 6-32.8Q4.6-29.6 2.2-29.6T-1.6-32.6Z', R_) + plat('M3.4-39L5-34.6H2.4Z', J_)
def coiffe(qui, x, y, k, dessus='', inv=False, geste='bas'):
    """Un personnage costumé : [dessus] se dessine dans son repère, sur sa tête."""
    return f'<g transform="translate({x} {y}) scale({-k if inv else k} {k})">{perso(qui, 0, 0, 1, geste=geste)}{dessus}</g>'

# 1 couverture
pages.append(couverture(('#F4E3BE', '#B31224', '#33260F'), 'Niveau A2', 'Le magazine pour avancer en kréyòl guadeloupéen', 'N° 3 · Mensuel · Gratuit', 'Le défilé', ['Raconter ce que vous avez vu', 'Poser cinq questions', 'An tan lontan : la rue des masques'], 'rue_schoelcher_haut_rare', 74,
    '<ellipse cx="105" cy="200" rx="46" ry="58" fill="#10202A" opacity=".28" filter="url(#uflou)"/>' + pantin(105, 196, .92, {}, True) + coiffe(NINA, 40, 298, 1.22, CH) + coiffe(LUDO, 172, 298, 1.22, LU, inv=True) + ka(105, 301, 1.5)))

# 2 édito et sommaire
SOM = [(3, 'En direct', 'Trouver quelqu\'un dans la foule'), (4, 'Une scène, six répliques', 'Tu as vu le défilé ?'), (6, 'La règle du numéro', 'Le passé, sans rien ajouter'), (7, 'À vous de raconter', 'Du direct au souvenir'), (8, 'Décrire quelqu\'un', 'Qui est qui ?'),
       (9, "Le jeu de l'oie", 'Suivez le défilé'), (11, 'Faire raconter', 'Cinq questions'), (12, 'Lecture', 'Vaval est parti'), (14, 'An tan lontan', 'La rue des masques'), (16, 'La plante du mois', 'Kalbas, la calebasse'), (17, "L'animal du mois", 'Lanbi, le lambi'),
       (18, 'Mémoire du pays', 'Mofwazé, ceux qui changent de forme'), (19, 'Mots croisés et solutions', 'Onze mots du numéro'), (20, 'La carte du numéro', 'Bèlté, rue Schœlcher'), (21, 'À ne pas rater', 'Le calendrier de février'), (22, 'Notre application', 'Le défi du mois')]
for w in ('Kalbas', 'Lanbi', 'Bèlté'): kr(w)
pages.append('<div class="colonne">' + decor('rue_schoelcher', 'width:100%;height:100%;display:block', '30% 100%') + svg('0 0 70 297', coiffe(LUDO, 34, 293, 1.05, LU, geste='salut'), 'position:absolute;inset:0;width:70mm;height:297mm') + '</div>' + boite(76, 16, 122, 54, f'<div class="moien">{kr("Ou vwè sa ?")}</div><p class="gd">« Tu as vu ça ? » Le défilé passe, et l\'on voudrait tout garder. Ce mois-ci, vous le suivez en direct, puis vous le racontez le lendemain. Bonne nouvelle : pour parler d\'hier, il suffit souvent d\'enlever un mot.</p>')
 + boite(76, 68, 122, 156, ''.join(f'<div class="som"><b><span>{p}</span></b><div><strong>{t}</strong><span>{s}</span></div></div>' for p, t, s in SOM), 'serre')
 + boite(10, 18, 52, 96, "<h2>Vous saurez</h2><ul><li>retrouver quelqu'un dans la foule</li><li>raconter ce que vous avez vu</li><li>décrire un costume</li><li>poser cinq questions</li></ul>", 'clair')
 + boite(10, 122, 52, 80, '<h2>Mode d\'emploi</h2><p><b class="kc">En rouge</b>, le kréyòl. Lisez-le à voix haute.</p><p>Le crayon <span class="cr">✎</span> signale un exercice. Solutions page 19.</p>', 'clair')
 + mentions(227, 56, SOURCES, 'Lora et Source Sans 3', 76, 122, 'oursclair'))

# 3 en direct : tout est au présent, avec « ka »
SMS = [('g', 'Ola ou yé ? An pa ka vwè-w !', 'Où es-tu ? Je ne te vois pas !'), ('d', 'Douvan légliz-la. Ni onlo moun !', "Devant l'église. Il y a beaucoup de monde !"),
       ('g', 'Ka ou ka vwè ?', 'Que vois-tu ?'), ('d', 'On gwoup ka pasé. Yo ka dansé, yo ka chanté.', 'Un groupe passe. Ils dansent, ils chantent.'),
       ('g', 'An ka tann tanbou-la !', "J'entends le ka !"), ('d', 'Vini vitman ! Vaval ka rivé !', 'Viens vite ! Vaval arrive !')]
LA = [('douvan', 'devant'), ('dèyè', 'derrière'), ('bò', 'à côté de'), ('asi', 'sur'), ('an lari-la', 'dans la rue')]
OU = [('Vaval ka rivé.', 'Vaval arrive.', True), ('An manjé on bokit.', "J'ai mangé un bokit.", False), ('Yo ka chanté.', 'Ils chantent.', True), ('Nina pati.', 'Nina est partie.', False)]
pages.append(rub('En direct', kr('Ola ou yé ?'), "Nina cherche Ludo dans la foule. Lisez à deux voix, puis changez de rôle.")
 + boite(12, 60, 186, 122, ''.join(f'<p class="{q}">{kr(a)}<small>{b}</small></p>' for q, a, b in SMS), 'sms')
 + boite(12, 192, 90, 88, '<h2>Dire où l\'on est</h2><table class="voc">' + ''.join(f'<tr><td>{kr(a)}</td><td>{b}</td></tr>' for a, b in LA) + f'</table><p style="margin:3mm 0 0">{KR("An bò légliz-la.")} Je suis à côté de l\'église. Et toujours sans verbe « être ».</p>', 'clair')
 + boite(108, 192, 90, 88, '<h2><span class="cr">✎</span> Maintenant, ou c\'est fini ?</h2><p><b>M</b> si cela se passe maintenant, <b>F</b> si c\'est fini. Un petit mot vous aide.</p>' + ''.join(f'<p class="lig" style="margin:0 0 2.4mm;flex-wrap:nowrap"><span style="width:auto;flex:none">{i}. {KR(a)}<br><small>{b}</small></span> <i></i></p>' for i, (a, b, _) in enumerate(OU, 1)), 'exo'))

# 4-5 le lendemain : Albè a manqué le défilé
PAN = [('g', ALBE, 'Bonjou Nina ! Ou vwè défilé-la yè ?', 'Bonjour Nina ! Tu as vu le défilé hier ?'), ('d', NINA, 'Wi ! An vwè onlo mas an lari-la.', "Oui ! J'ai vu plein de masques dans la rue."),
       ('g', ALBE, 'É Vaval ? Yo brilé-y ?', "Et Vaval ? Ils l'ont brûlé ?"), ('d', NINA, 'Awa ! I ka dansé toujou.', 'Mais non ! Il danse encore.'),
       ('g', ALBE, 'Ola Ludo ? I dansé osi ?', 'Où est Ludo ? Il a dansé aussi ?'), ('d', NINA, 'Mi Ludo ! I pa tiré mas a-y !', "Voilà Ludo ! Il n'a pas enlevé son masque !")]
def case(i):
    cote, qui, t, f = PAN[i]; k, y = .76, 62; geste = 'salut' if i == 0 else 'parler' if i == 2 else 'bas'
    if i == 5: corps = coiffe(ALBE, 15, y, .62) + coiffe(LUDO, 41, y + 1, .62, LU, geste='salut') + coiffe(NINA, 73, y, .68, inv=True)
    else: corps = coiffe(ALBE, 21, y, k, geste=geste) + coiffe(NINA, 69, y, k, inv=True, geste='salut' if i == 1 else 'bas')
    return pan(i + 1, cote, kr(t), f, 'place_victoire', corps, (21, y, k) if cote == 'g' else (69 if i < 5 else 73, y, k if i < 5 else .68), '60% 100%', 26 if i < 5 else 28)
pages.append(rub('Une scène, six répliques', 'Tu as vu le défilé ?', "Le lendemain matin. Albè n'était pas là, et il veut tout savoir.", h=52) + boite(12, 74, 186, 206, ''.join(case(i) for i in range(4)), 'pans'))
Q = [('Ou vwè défilé-la ?', 'As-tu vu le défilé ?', 'Awa, an dòmi !', "Non, j'ai dormi !"), ('Kimoun ki chanté ?', 'Qui a chanté ?', 'Nina.', 'Nina.'), ('Ola ou pran foto-la ?', 'Où as-tu pris la photo ?', 'Douvan légliz-la.', "Devant l'église."), ('Ka ou manjé ?', "Qu'as-tu mangé ?", 'On bokit.', 'Un bokit.'), ('Kitan Vaval pasé ?', 'Quand Vaval est-il passé ?', 'Yè oswa.', 'Hier soir.')]
ORDQ = [2, 4, 0, 3, 1]; REPQ = [chr(97 + ORDQ.index(i)) for i in range(5)]
pages.append('<i data-titre="Tu as vu le défilé ? La suite" hidden=""></i>' + boite(12, 16, 186, 104, ''.join(case(i) for i in (4, 5)), 'pans')
 + boite(12, 126, 186, 94, '<h2><span class="cr">✎</span> Quelle réponse va avec quelle question ?</h2><div style="display:flex;gap:8mm"><div style="flex:1.12">' + ''.join(f'<p class="lig" style="margin:0 0 3mm;flex-wrap:nowrap"><span style="width:auto;flex:none">{i}. {KR(a)}<br><small>{b}</small></span> <i></i></p>' for i, (a, b, _, _) in enumerate(Q, 1)) + '</div><div style="flex:1">' + ''.join(f'<p style="margin:0 0 3mm"><b>{chr(97+k)}.</b> {KR(Q[i][2])}<br><small>{Q[i][3]}</small></p>' for k, i in enumerate(ORDQ)) + '</div></div>', 'exo')
 + boite(12, 230, 90, 50, '<h2>Dire quand</h2><table class="voc">' + ''.join(f'<tr><td>{kr(a)}</td><td>{b}</td></tr>' for a, b in [('jòdi', "aujourd'hui"), ('yè', 'hier'), ('yè oswa', 'hier soir'), ('toujou', 'encore, toujours')]) + '</table>', 'jaune')
 + boite(108, 230, 90, 50, f"<h2><span class='cr'>✎</span> Et vous ?</h2><p>{KR('Ka ou fè yè ?')} Qu'avez-vous fait hier ?</p><p class='lig'><i></i></p><p class='lig'><i></i></p>", 'exo'))

# 6 la règle : l'action passée ne porte rien ; l'état passé prend « té »
def etiquettes(mots, x0=0):
    o, x = '', x0
    for t, l, c in mots:
        fond, enc = {'ka': ('#C41627', '#FFFDF5'), 'té': ('#1F6FA8', '#FFFDF5'), 'non': ('none', '#C41627')}.get(c, ('#FFFDF5', '#33260F'))
        tirets = " stroke-dasharray='2 1.6'" if c == 'non' else ''
    o += (f'<rect x="{x+.8}" y="3.4" width="{l}" height="15" fill="#10202A" opacity=".2"/>' if c != 'non' else '') + f'<rect x="{x}" y="2.5" width="{l}" height="15" fill="{fond}" stroke="{"#C41627" if c == "non" else "#7A5A2A"}" stroke-width=".6"{tirets}/><text x="{x+l/2}" y="13" text-anchor="middle" font-size="8.4" font-weight="700" fill="{enc}" style="font-family:Lora">{t}</text>'; x += l + 3
    return svg(f'-1 0 {x+1} 20', o, f'width:{x+1}mm;height:20mm;flex:none')
L6 = [([('Yo', 16, ''), ('ka', 15, 'ka'), ('dansé', 30, '')], 'Ils dansent.', f'Avec {KR("ka")} : je le vois, en ce moment.'), ([('Yo', 16, ''), ('', 15, 'non'), ('dansé', 30, '')], 'Ils ont dansé.', f'Sans {KR("ka")} : c\'est fait, je raconte.')]
for a, *_ in L6: kr(' '.join(t for t, *_ in a if t))
T6 = [('An enmé', "j'aime", 'an té enmé', "j'aimais"), ('I ni', 'il a, elle a', 'i té ni', 'il avait, elle avait'), ('Nou las', 'nous sommes fatigués', 'nou té las', 'nous étions fatigués'), ('Ola ou yé ?', 'où es-tu ?', 'ola ou té yé ?', 'où étais-tu ?')]
EX6 = [("J'ai vu Vaval.", 'An vwè Vaval.'), ('Nina a chanté.', 'Nina chanté.'), ("Il avait un chapeau.", 'I té ni on chapo.'), ("Nous n'avons pas dormi.", 'Nou pa dòmi.')]
pages.append(rub('La règle du numéro', 'Le passé, sans rien ajouter', "J'ai dansé, il est parti, nous avons vu : oubliez les auxiliaires. En kréyòl, on enlève au lieu d'ajouter.")
 + boite(12, 64, 186, 58, ''.join(f'<div style="display:flex;align-items:center;gap:7mm;margin-bottom:2mm">{etiquettes(a)}<p style="margin:0;line-height:1.24"><b style="font-size:15pt">{b}</b><br>{c}</p></div>' for a, b, c in L6), 'jaune')
 + boite(12, 131, 114, 68, f'<h2>Attention aux mots qui durent</h2><p>Aimer, avoir, être, savoir ne sont pas des gestes. Seuls, ils sont déjà au présent. Pour le passé, ajoutez {KR("té")}.</p><table class="deux" style="font-size:12.4pt">' + ''.join(f'<tr><td>{KR(a)}<br>{b}</td><td>{KR(c)}<br>{d}</td></tr>' for a, b, c, d in T6[:3]) + '</table>', 'clair', 'font-size:12.4pt;line-height:1.26')
 + boite(132, 131, 66, 68, f"<h2>Et pour dire non ?</h2><p>{KR('Pa')} se met devant, comme toujours.</p><p>{KR('An pa vwè Ludo.')}<br>Je n'ai pas vu Ludo.</p><p style='margin:0'>{KR('An pa ka vwè Ludo.')}<br>Je ne vois pas Ludo.</p>", 'jaune')
 + boite(12, 208, 122, 73, '<h2><span class="cr">✎</span> Dites-le en kréyòl</h2>' + ''.join(f'<p class="lig" style="margin-bottom:3mm"><span style="width:52mm;white-space:nowrap">{i}. {a}</span><i></i></p>' for i, (a, _) in enumerate(EX6, 1)), 'exo')
 + boite(140, 208, 58, 73, f"<h2>Pour s'en souvenir</h2><p>Le ka bat, et l'on dit {KR('ka')}.</p><p>Le ka se tait, et {KR('ka')} s'en va avec lui.</p><p style='margin:0'>Cela tombe bien : l'instrument du gwoka porte le même nom, le <b>ka</b>.</p>", 'jaune'))
for _, s in EX6: kr(s)
for a, _, c, _ in T6: kr(a), kr(c)

# 7 du direct au souvenir
DIR = [('Défilé-la ka pasé.', 'Le défilé passe.', 'Défilé-la pasé.'), ('Nina ka chanté.', 'Nina chante.', 'Nina chanté.'), ('An ka pran on foto.', 'Je prends une photo.', 'An pran on foto.'), ('Nou ka kouri dèyè-y.', 'Nous courons derrière lui.', 'Nou kouri dèyè-y.'), ('An enmé mizik-la.', "J'aime la musique.", 'An té enmé mizik-la.'), ('I ni on bèl chapo.', 'Il a un beau chapeau.', 'I té ni on bèl chapo.')]
FILM = [('Avan, nou mété mas an nou.', "D'abord, nous avons mis nos masques."), ('Alò, nou désann an lari-la.', 'Alors, nous sommes descendus dans la rue.'), ('Tanbou-la rivé, é nou dansé.', 'Le ka est arrivé, et nous avons dansé.'), ('A minui, nou té las.', 'À minuit, nous étions fatigués.'), ('Nou rantré, é nou dòmi !', 'Nous sommes rentrés, et nous avons dormi !')]
MEL7 = [3, 0, 4, 2, 1]; REP7 = [i + 1 for i in MEL7]
pages.append(rub('À vous de raconter', 'Du direct au souvenir', "Hier, vous étiez dans la rue. Aujourd'hui, vous racontez.", h=60, pos='50% 62%')
 + boite(12, 82, 186, 88, '<h2><span class="cr">✎</span> Mettez au passé</h2><p>Quatre gestes, puis deux mots qui durent. Que faut-il enlever, que faut-il ajouter ?</p>' + ''.join(f'<p class="lig" style="margin:0 0 1.6mm;flex-wrap:nowrap"><span style="width:92mm;flex:none;white-space:nowrap">{i}. {KR(a)} <small>{b}</small></span> <i></i></p>' for i, (a, b, _) in enumerate(DIR, 1)), 'exo')
 + boite(12, 180, 118, 101, '<h2><span class="cr">✎</span> Remettez l\'histoire dans l\'ordre, de 1 à 5</h2><div class="rep4">' + ''.join(f'<p style="margin-bottom:2.6mm;line-height:1.2"><i></i><span>{KR(FILM[i][0])}<br><small>{FILM[i][1]}</small></span></p>' for i in MEL7) + '</div>', 'exo')
 + boite(136, 180, 62, 101, f'<h2>Le fil du récit</h2><table class="voc">' + ''.join(f'<tr><td>{kr(a)}</td><td>{b}</td></tr>' for a, b in [('avan', 'avant'), ('alò', 'alors'), ('apwé sa', 'après cela'), ('a minui', 'à minuit')]) + f'</table><p style="margin:4mm 0 0">Un de ces mots en tête de phrase, et l\'on vous suit sans se perdre.</p>', 'jaune'))
for *_, s in DIR: kr(s)

# 8 qui est qui ?
QUI = [('A', "I ni on chapo wouj é on wòb jòn.", 'Elle a un chapeau rouge et une robe jaune.'), ('C', 'Figi a-y blan toubonman.', 'Son visage est tout blanc.'), ('E', 'Pantalon a-y blé, é i pa ka palé !', 'Son pantalon est bleu, et il ne parle pas !'), ('D', 'Moun-la ki ni on mas vyolèt sé on granmoun.', 'La personne au masque violet est une ancienne.'), ('B', 'Sé misyé-la ki ni on mas jòn.', "C'est le monsieur qui a un masque jaune.")]
lettre = lambda x, l: f'<circle cx="{x}" cy="93" r="5" fill="#B31224" stroke="#FFFDF5" stroke-width=".8"/><text x="{x}" y="95.6" text-anchor="middle" font-size="7" font-weight="700" fill="#fff">{l}</text>'
foule = pantin(166, 52, .5, {}, True) + coiffe(NINA, 22, 86, .84, CH) + coiffe(LUDO, 58, 86, .84, LU) + coiffe(ALBE, 94, 86, .84, FACE, inv=True) + coiffe(TITIN, 130, 86, .84, loup(3, -39.4, .3, VI))
pages.append(rub("Décrire quelqu'un", 'Qui est qui ?', "Cinq amis dans le défilé. Tous se croient méconnaissables.")
 + fenetre(12, 60, 186, 102, 'mascarade', foule + ''.join(lettre(x, l) for x, l in zip((22, 58, 94, 130, 166), 'ABCDE')), '50% 100%')
 + boite(12, 172, 116, 109, '<h2><span class="cr">✎</span> Lisez, puis écrivez la bonne lettre</h2><div class="rep4">' + ''.join(f'<p style="margin-bottom:3mm;line-height:1.2"><i></i><span>{KR(a)}<br><small>{b}</small></span></p>' for _, a, b in QUI) + '</div>', 'exo')
 + boite(134, 172, 64, 52, f"<h2>Celui qui, celle qui</h2><p>{KR('moun-la ki ni on mas')}<br>la personne qui a un masque</p><p style='margin:0'>{KR('Ki')} relie les deux idées, comme « qui ».</p>", 'jaune')
 + boite(134, 233, 64, 48, f"<h2><span class='cr'>✎</span> À vous</h2><p>Décrivez quelqu'un que vous voyez.</p><p class='lig'>{KR('I ni')} <i></i></p><p class='lig'><i></i></p>", 'exo'))

# 9-10 le jeu de l'oie, puis les règles et les réponses
def g_(d, k=1.0, x=0, y=0): return f'<g transform="translate({x} {y}) scale({k})">{d}</g>'
def etoile(r, r2, n=5): return 'M' + 'L'.join(f'{(r if i % 2 == 0 else r2)*math.sin(math.pi*i/n):.1f} {-(r if i % 2 == 0 else r2)*math.cos(math.pi*i/n):.1f}' for i in range(2*n)) + 'Z'
D_ = dict(mas=loup(0, 2, 1.25, J_, bord='#8A5A10', w=1.4), bwabwa=pantin(0, 2, .6, {}),
    dyab=pose('M-24-16C-40-22-46-36-42-50C-34-38-24-34-14-32Z M24-16C40-22 46-36 42-50C34-38 24-34 14-32Z', '#FFF0C4') + pose('M-28-26C-16-36 16-36 28-26C32-4 22 28 0 46C-22 28-32-4-28-26Z', R_) + plat('M-20-8Q-10-18-4-4Q-14 0-20-8Z M20-8Q10-18 4-4Q14 0 20-8Z', '#FFE08A') + plat('M-13 18Q0 26 13 18Q8 32 0 32T-13 18Z', '#4A1218') + fil('M-22-16L-5-9M22-16L5-9', '#6E0F1C', 3),
    plim=g_(pose('M0 50C-20 26-24-14 6-50C26-22 22 22 0 50Z', V_) + pose('M0 50C-8 26-6-16 6-50C14-22 14 22 0 50Z', '#6FBF73') + fil('M-3 58Q-1 0 6-44', '#FFF6E0', 2) + fil('M-14 8L-2 2M-15-8L0-12M16 6L1 14M18-10L3-4', '#1F6B36', 1.2), 1, 0, -2),
    lanbi=coquille(-2, 4, .84, -62), kalbas=calebasse(0, 6, 36), kwi=kwi(0, -10, 44), foto=None, mizik=None,
    dife=pose('M0-52C6-34 32-22 30 10C29 34 14 46 0 46C-16 46-30 34-30 12C-30-4-20-12-18-26C-10-20-8-12-6-6C2-18 2-34 0-52Z', '#E8792B') + pose('M2-18C6-6 18 2 17 20C16 34 8 40 0 40C-10 40-17 32-16 20C-15 10-8 6-6-2C-2 2-1 4 0 8C4 0 4-8 2-18Z', '#F9C83A') + plat('M0 14C6 22 9 26 8 31C7 37 3 39 0 39C-5 39-8 35-7 30C-6 24-1 22 0 14Z', '#FFF3C4'),
    lannuit=pose('M10-46A46 46 0 1 0 44 22A38 38 0 1 1 10-46Z', '#FFE08A') + g_(pose(etoile(9, 3.8), '#FFF6E0'), 1, 24, -16) + g_(pose(etoile(6, 2.6), '#FFF6E0'), 1, 38, -34),
    zetwal=pose(etoile(48, 20), J_) + plat(etoile(26, 11), '#FFE9A0'))
CARTES = [('mas', 'mas', 'le masque', 'I pa tiré mas a-y.'), ('bwabwa', 'bwabwa', 'le pantin', 'Bwabwa-la ka dansé !'), ('dyab', 'dyab', 'le diable', 'Dyab-la pasé douvan nou.'),
          ('plim', 'plim', 'la plume', 'I té ni on bèl plim vè.'), ('lanbi', 'lanbi', 'le lambi', 'Mi on bèl kal a lanbi.'), ('kalbas', 'kalbas', 'la calebasse', 'Kalbas-la sèk.'),
          ('kwi', 'kwi', 'le coui, le bol', 'Ni dlo adan kwi-la.'), ('foto', 'foto', 'la photo', 'An pran on foto.'), ('mizik', 'mizik', 'la musique', 'Nou té enmé mizik-la.'),
          ('dife', 'difé', 'le feu', 'Yo mété difé an pay-la.'), ('lannuit', 'lannuit', 'la nuit', 'Nou dansé tout lannuit !'), ('zetwal', 'zétwal', "l'étoile", 'An vwè on zétwal.')]
ICO = dict(foto=('photo', '#3E4A72'), mizik=('note', '#C41627'))
from jeux import *
D = {n: D_.get(n) or piece(ICO[n][0], 0, 2, 90, ICO[n][1]) for n, *_ in CARTES}
DEFIS = [('Demandez qui a chanté.', 'Kimoun ki chanté ?'), ('Dites que vous avez pris une photo.', 'An pran on foto.'), ("Décrivez un costume d'hier.", 'I té ni on bèl chapo.'), ('Demandez quand Vaval est passé.', 'Kitan Vaval pasé ?'), ('Dites où vous étiez.', 'Douvan légliz-la.'), ("Dites que vous n'avez pas vu Ludo.", 'An pa vwè Ludo.')]
SURPRISES = [('Le groupe avance.', 'Avancez de 2'), ('Votre masque tombe.', 'Passez un tour'), ('Vaval arrive !', 'Avancez de 3'), ('Vous perdez vos amis.', 'Reculez de 2')]
pages.append(oie("Le jeu de l'oie : suivez le défilé", CARTES, D, 'mascarade', DEFIS, SURPRISES, 12, '50% 50%'))
pages.append(regles(CARTES, D, DEFIS, "Avancez case par case, et répondez à voix haute."))

# 11 cinq questions
QW = [('Kimoun', 'qui', 'Kimoun ou vwè ?', 'Qui as-tu vu ?'), ('Ka', 'que, quoi', 'Ka ou fè ?', "Qu'as-tu fait ?"), ('Ola', 'où', 'Ola ou té yé ?', 'Où étais-tu ?'), ('Kitan', 'quand', 'Kitan ou rantré ?', 'Quand es-tu rentré ?'), ('Poukwa', 'pourquoi', 'Poukwa ou pati ?', 'Pourquoi es-tu parti ?')]
T11 = [('Kitan', 'ou rivé ?', 'A minui.', 'À minuit.'), ('Kimoun', 'ki kriyé ?', 'Ludo.', 'Ludo.'), ('Poukwa', 'ou pa dansé ?', 'An té las.', "J'étais fatigué."), ('Ka', 'ou manjé ?', 'On bokit.', 'Un bokit.'), ('Ola', 'Vaval té yé ?', 'Douvan nou.', 'Devant nous.')]
pages.append(rub('Faire raconter', 'Cinq questions', "Pour qu'un ami vous raconte, il faut savoir demander. Le petit mot vient en tête, et rien d'autre ne bouge.")
 + boite(12, 64, 186, 76, '<table class="deux" style="font-size:13.6pt">' + ''.join(f'<tr><td style="width:27%"><b class="kr" style="font-size:18pt">{kr(a)}</b></td><td style="width:20%">{b}</td><td style="width:27%">{KR(c)}</td><td style="width:26%">{d}</td></tr>' for a, b, c, d in QW) + '</table>', 'clair')
 + boite(12, 150, 118, 72, '<h2><span class="cr">✎</span> Quelle était la question ?</h2>' + ''.join(f'<p class="lig" style="margin:0 0 1mm;flex-wrap:nowrap;align-items:flex-start"><span style="width:auto;flex:none;line-height:1.15">{i}.</span> <i style="flex:0 0 27mm;height:5.4mm;min-height:0;margin:0;align-self:flex-start"></i> <span style="width:auto;white-space:nowrap;line-height:1.15">{KR(b)}<br><small>Réponse : {c[:-1]}{", " + d[0].lower() + d[1:-1] if d != c else ""}</small></span></p>' for i, (_, b, c, d) in enumerate(T11, 1)), 'exo')
 + boite(136, 150, 62, 72, f"<h2>Relancer</h2><p>{KR('É apwé ?')}<br>Et après ?</p><p>{KR('É vou ?')}<br>Et toi ? Et vous ?</p><p style='margin:0'>{KR('Pa vré !')}<br>Pas possible !</p>", 'jaune')
 + boite(12, 232, 186, 49, '<h2><span class="cr">✎</span> Le petit reportage</h2><p>Interrogez un parent ou un voisin sur son plus beau carnaval. Notez deux réponses, en kréyòl.</p><p class="lig"><i></i></p><p class="lig"><i></i></p>', 'exo'))
for a, b, c, _ in T11: kr(f'{a} {b} {c}')

# 12-13 lecture
TXT = ["Yè oswa, Man Titin, Nina é Ludo ay gadé Vaval. Tout moun té an nwè é an blan.", "Vaval té gran, i té gwo, é i té ni on bèl chapo jòn. I pa té ka palé !", "Nou maché dèyè-y an tout lari-la. Nina pléré, Ludo ri, tanbou-la pa arété.",
       "Nou rivé bò lanmè-la. On misyé mété difé an pyé a Vaval.", "Difé-la monté. Sann-la tonbé an dlo-la, é tanbou-la arété.", "Apwé sa, pon moun pa palé. Alò, on timoun di : « I ké viré ! » É nou tout ri."]
TXT[0] = "Yè oswa, nou ay gadé Vaval. Nina té la, Ludo té la osi. Tout moun té an nwè é an blan."
GLO = [('yè oswa', 'hier soir'), ('ay gadé', 'sommes allés voir'), ('an nwè', 'en noir'), ('maché', 'marcher'), ('pléré', 'pleurer'), ('lanmè-la', 'la mer'), ('difé', 'le feu'), ('monté', 'monter'), ('sann', 'la cendre'), ('tonbé', 'tomber'), ('pon moun', 'personne'), ('i ké viré', 'il reviendra')]
QR = [('Kitan yo ay gadé Vaval ?', 'yè oswa'), ('Ki koulè a chapo a Vaval ?', 'jòn'), ('Kimoun ki pléré ?', 'Nina'), ('Ola yo rivé ?', 'bò lanmè-la'), ('Ka timoun-la di ?', 'I ké viré')]
pages.append(rub('Lecture', kr('Vaval pati'), h=109, corps='<path d="M0 0H210V130H0Z" fill="#10202A" opacity=".12"/>' + coiffe(TITIN, 60, 101, .92, geste='parler') + coiffe(LUDO, 100, 101, .92) + coiffe(NINA, 141, 101, .92, inv=True), pos='50% 70%') + boite(12, 118, 118, 164, ''.join(f'<p style="font-size:17.6pt;line-height:1.38;margin-bottom:3.6mm">{kr(t)}</p>' for t in TXT), 'lect')
 + boite(136, 122, 62, 154, '<h2>Les mots nouveaux</h2><table class="voc" style="font-size:11.8pt">' + ''.join(f'<tr><td style="padding-right:2mm;white-space:nowrap">{kr(a)}</td><td>{b}</td></tr>' for a, b in GLO) + '</table>', 'clair'))
bucher = g_(D_['dife'], .62, 105, 68) + g_(D_['dife'], .4, 82, 76) + g_(D_['dife'], .42, 128, 76)
pages.append(bandeau(92, corps='<path d="M0 0H210V110H0Z" fill="#0C1A33" opacity=".34"/>' + pantin(105, 34, .36, {}, False) + bucher + coiffe(TITIN, 34, 88, .84) + coiffe(NINA, 172, 88, .84, inv=True), pos='30% 100%')
 + boite(12, 100, 186, 84, '<h2><span class="cr">✎</span> Répondez en quelques mots</h2>' + ''.join(f'<p class="lig">{i}. {KR(q)} <i></i></p>' for i, (q, _) in enumerate(QR, 1)), 'exo')
 + boite(12, 194, 110, 87, '<h2><span class="cr">✎</span> Votre plus belle fête</h2><p>Racontez-la en quatre phrases. Un geste sans rien, un état avec ' + KR('té') + '.</p>' + ''.join(f'<p class="lig">{KR(a)} <i></i></p>' for a in ['Yè, an vwè', 'I té ni', 'Apwé sa, nou', 'An té']), 'exo')
 + boite(130, 194, 68, 87, f"<h2>Qui est Vaval ?</h2><p>Un grand mannequin, le roi du carnaval. Il défile pendant les jours gras.</p><p>Le mercredi des Cendres, on s'habille en noir et blanc, on fait semblant de pleurer, et on le brûle.</p><p style='margin:0'>En 2027, ce sera le <b>10 février</b>. Demandez l'heure et le lieu près de chez vous.</p>", 'jaune'))

# 14-15 an tan lontan. Le fond vient du livre de Medhi, p. 66, 140 et 141 (magazine/LIEUX.md) : les faits, redits avec nos mots.
AN = [('Ola madanm-la yé ?', 'Où est la dame ?', 'asi balkon-la'), ('Ola tout moun yé ?', 'Où est tout le monde ?', 'an lari-la'), ('Ès ou ka vwè figi a-y ?', 'Voit-on le visage du masque ?', 'Awa, i ni on mas'), ('Ka misyé-la ni ?', "Qu'a le monsieur du milieu ?", 'on tanbou')]
for *_, r in AN: kr(r)
pages += double('La rue des masques', "Autrefois, on ne prenait pas de billet pour voir passer le carnaval. On descendait sur le trottoir, ou l'on ouvrait le balcon.",
    [('rue-schoelcher-1904', 95.9, 'Pointe-à-Pitre : la rue Schœlcher et « l\'automobile public ».'), ('masques-basse-terre', 95.9, 'Basse-Terre : deux masques de la mascarade. Détail.')],
    f"<p>Tout en haut, à droite de la rue : une dame, son ombrelle, son balcon. La meilleure place !</p><p>En bas, la foule attend au bord de la chaussée. Presque tout le monde porte un chapeau.</p><p style='margin:0'>À Basse-Terre, cherchez les rayures, puis les carreaux. Et le visage ? Il est caché : {KR('on mas')}.</p>",
    ('La vie en ce temps-là', "<p>Pas d'écran, pas de haut-parleur : le spectacle, c'est la rue. Les gens se serrent sur les trottoirs, et les dames regardent du balcon.</p><p>Il y a le carnaval des riches et celui des pauvres, mais la musique est pour tous.</p><p style='margin:0'>Sous le masque, on saute, on se moque, on ose. Demain, il faudra redevenir sage.</p>"),
    ('rue_schoelcher', en_place(marchande('#8E5532', '#FFFDF5', pois('#FFFDF5', '#1F6B5A'), madras(), FRUITS()), 74, 37.5, .4) + en_place(ka(0, 0, .62), 101, 63, 1) + en_place(marchande('#754123', '#B4502F', pois('#B4502F', '#FFE9C9'), madras(1, '#DDE9EC'), '', forme='fine'), 128, 37.5, .4, True)),
    ('Avec quoi se déguiser ?', "<p>Après les fêtes de Noël, les poches sont vides. Alors on ouvre l'armoire, et l'on sort les vieux habits.</p><p style='margin:0'>Une chemise trop grande, un drap, un foulard : voilà un masque. Le « mas a rannyon », en chiffons de toutes les couleurs, garde ce souvenir.</p>"),
    ('tambour-basse-terre', 90, 58.2, 'La même mascarade : le ka, au milieu.'),
    ('Regardez, et répondez', '<p>Deux ou trois mots suffisent, en kréyòl.</p>' + reponses([(a, b) for a, b, _ in AN])),
    'Photos : cartes postales « La Rue Schœlcher et l\'Automobile public », écrite en 1904, et « Basse-Terre, Mascarade ».', ' '.join(f'{i}. {r}.' for i, (*_, r) in enumerate(AN, 1)))

# 16 la plante du mois. Chaque fait a sa source dans LIEUX.md.
KAL = [('kalbas', 'la calebasse'), ('pyébwa', "l'arbre"), ('kwi', 'le coui, le bol'), ('grenn', 'la graine'), ('sèk', 'sec, sèche'), ('won', 'rond, ronde'), ('mizik', 'la musique')]
ETAP = [('sec, on le remplit de graines dures', 3), ("le fruit pousse sur l'arbre, vert et rond", 1), ('on le secoue : la fête commence', 4), ('on le coupe, on le vide', 2)]
pages.append(rub('La plante du mois', 'Kalbas, la calebasse', "Un fruit que l'on ne mange pas, mais que l'on écoute.", h=44, pos='50% 55%')
 + fenetre(12, 62, 186, 74, 'grand_etang', '<path d="M0 0H186V74H0Z" fill="#FFF6E0" opacity=".38"/>' + calebassier(52, 26, 1.12) + '<ellipse cx="116" cy="66" rx="17" ry="2.4" fill="#10202A" opacity=".22"/>' + kwi(116, 51, 15) + chacha(158, 27, 1.35, 16), '50% 60%')
 + f'<div class="etq" style="left:62mm;top:119mm;width:36mm">{KR("kalbas")}la calebasse</div><div class="etq" style="left:112mm;top:68mm;width:32mm">{KR("kwi")}le coui</div><div class="etq" style="left:158mm;top:122mm;width:34mm"><b style="color:#33260F">chacha</b>le hochet</div>'
 + boite(12, 146, 112, 64, """<h2>Un arbre à vaisselle, un arbre à musique</h2><p>Les fleurs du calebassier sortent à même le tronc et les grosses branches. Le fruit est rond, avec une coque dure et lisse.</p><p>Les Kalinagos le coupaient en deux et le vidaient pour en faire un bol, le coui, parfois décoré au roucou.</p><p style="margin:0">Rempli de graines dures, le même fruit devient le chacha. Dans le gwoka, il répond aux ka. Au carnaval, il marche avec eux.</p>""", 'clair', 'font-size:12.4pt;line-height:1.26')
 + boite(130, 146, 68, 64, '<h2>Les mots de la calebasse</h2><table class="voc">' + ''.join(f'<tr><td>{kr(a)}</td><td>{b}</td></tr>' for a, b in KAL) + '</table>', 'jaune vserre', 'font-size:11.6pt')
 + boite(12, 217, 186, 30, """<h2>La date du mois</h2><p style="margin:0"><b style="font:700 15pt/1.1 Lora;color:var(--acc)">4 février 1794.</b> À Paris, la Convention abolit l'esclavage dans les colonies. Victor Hugues proclame l'abolition en Guadeloupe, mais le travail forcé continue. En 1802, l'esclavage est rétabli par la force. Il faudra attendre 1848.</p>""", 'clair', 'font-size:12.2pt;line-height:1.26')
 + boite(12, 254, 186, 27, '<h2><span class="cr">✎</span> Comment naît un chacha ? Numérotez de 1 à 4</h2><div class="duo2" style="row-gap:0">' + ''.join(f'<p class="lig" style="margin:0;font-size:12pt"><i style="flex:0 0 9mm"></i> {a}</p>' for a, _ in ETAP) + '</div>', 'exo', 'padding-top:5mm;padding-bottom:1.6mm'))

# 17 l'animal du mois : la coquille seule (pas d'yeux sur un animal, règle du propriétaire)
LAN = [('lanbi', 'le lambi'), ('kal a lanbi', 'la coquille'), ('lanmè', 'la mer'), ('zèb', "l'herbe"), ('souflé', 'souffler'), ('péchè', 'le pêcheur'), ('kòn', 'la corne, la trompe')]
LVF = [('Le lambi mange surtout de petits poissons.', False), ("Sa grande lèvre rose apparaît vers trois ou quatre ans.", True), ("En Guadeloupe, tout le monde a le droit d'en pêcher.", False), ('Autrefois, la conque pouvait annoncer un décès.', True)]
zerb = lambda xs, y: ''.join(f'<path d="M{x} {y}q-1.4-7-3.6-10M{x} {y}q0-7 .6-12M{x} {y}q1.6-6 4.4-8.6" stroke="#4E8A4A" stroke-width="1.3" fill="none" stroke-linecap="round"/>' for x in xs)
pages.append(rub("L'animal du mois", 'Lanbi, le lambi', "Dans le défilé, ce long appel grave qui vous fait lever la tête, c'est lui.", h=44, pos='50% 70%')
 + fenetre(12, 62, 186, 74, 'petite_terre', '<path d="M0 0H186V74H0Z" fill="#6DBBC2"/><path d="M-2 14Q30 8 70 15T150 12T188 15V76H-2Z" fill="#4FA6B1"/><path d="M-2 32Q40 26 88 33T188 30V76H-2Z" fill="#3C93A1"/><path d="M-2 0L30 0L4 74H-2Z M58 0H84L62 74H36Z M122 0H140L128 74H108Z" fill="#DDF4F0" opacity=".16"/><path d="M-2 56Q40 50 93 54T188 52V76H-2Z" fill="#E9D3A0"/>' + zerb((10, 24, 128, 142, 158, 174), 60) + '<ellipse cx="76" cy="62" rx="33" ry="3.4" fill="#10202A" opacity=".24"/>' + coquille(76, 42, .7, -66) + zerb((38, 112, 118), 68), '50% 100%')
 + f'<div class="etq" style="left:128mm;top:70mm;width:44mm">{KR("kal a lanbi")}la coquille du lambi</div>'
 + boite(12, 146, 108, 66, """<h2>Un géant tranquille</h2><p>Le lambi avance lentement sur le fond, parmi les herbes de mer. Il se nourrit de débris de plantes et d'algues. Sa lèvre rose s'ouvre vers trois ou quatre ans ; la coquille peut atteindre 30 centimètres.</p><p>Vidée, elle devient une trompe. Les groupes à po soufflent dedans, à côté des ka et des chachas. Autrefois, ce son annonçait aussi un décès ou une catastrophe.</p>""", 'clair', 'font-size:12.4pt;line-height:1.26')
 + boite(126, 146, 72, 66, '<h2>Les mots du lambi</h2><table class="voc">' + ''.join(f'<tr><td>{kr(a)}</td><td>{b}</td></tr>' for a, b in LAN) + '</table>', 'jaune vserre', 'font-size:11.6pt')
 + boite(12, 219, 186, 25, """<h2>À protéger</h2><p style="margin:0">On l'a trop pêché. En Guadeloupe, seuls les marins pêcheurs professionnels peuvent le prendre, à certaines périodes. Le commerce entre pays, coquilles comprises, est surveillé.</p>""", 'jaune', 'font-size:12.4pt;line-height:1.26')
 + boite(12, 251, 186, 30, '<h2><span class="cr">✎</span> Vrai (V) ou faux (F) ?</h2><div class="duo2" style="row-gap:0;grid-template-columns:1fr 1.12fr;column-gap:5mm">' + ''.join(f'<p class="lig" style="margin:0;font-size:11.4pt;flex-wrap:nowrap;min-height:7.6mm;line-height:1.15"><span style="width:auto;flex:1">{i}. {q}</span><i style="flex:0 0 8mm"></i></p>' for i, (q, _) in enumerate(LVF, 1)) + '</div>', 'exo', 'padding-top:5mm;padding-bottom:1.6mm'))

# 12 (encart) et 18 : le poulpe, et le mofwazé. Sources dans LIEUX.md. Une croyance s'imprime comme une croyance.
import memoire; memoire.brancher()
from memoire import chien, ombre_d_homme, mur_de_case
from pwason import chatou
pages[11] += memoire.saviez(12, 242, 118, 40, 38, '#8CC4CF', '<path d="M-2 29Q18 24 40 30V42H-2Z" fill="#C9A878"/>' + chatou(19, 22, .56, '#B9805F'),
    f'<p>Le <b>poulpe</b> se déguise sans costume : il change de couleur et même de peau. Il a aussi trois cœurs.</p><p style="margin:0">{KR("Chatou-la chanjé koulè !")}<br>Le poulpe a changé de couleur !</p>', '12pt')
MOF = [('I ka tounen on chyen.', 'Il devient un chien.', 'I tounen on chyen.'), ('I ka pasé dèyè pòt-la.', 'Il passe derrière la porte.', 'I pasé dèyè pòt-la.'), ('Tout moun pè.', 'Tout le monde a peur.', 'Tout moun té pè.')]
for *_, r in MOF: kr(r)
pages.append(memoire.page(kr('Mofwazé'), "Un masque, et l'on devient un autre. Une vieille croyance dit que certains n'avaient pas besoin de masque.",
    ('case_paille', '<path d="M-2-2H190V82H-2Z" fill="#0C1A33" opacity=".62"/><circle cx="20" cy="15" r="7" fill="#FFF3D0"/>' + mur_de_case(52, 8, 126, 56) + '<path d="M-2 62Q90 59 190 62V82H-2Z" fill="#3B3428"/><path d="M140 63H150L166 80H112Z" fill="#FFD774" opacity=".34"/>'
        + ombre_d_homme(72, 63, .7) + chien(98, 73, .86)),
    [('chyen', 'un chien…', 62, 131, 28), ('nonm', '… ou un homme ?', 96, 78, 36)],
    ('On raconte que…', "<p>La nuit, certaines personnes pouvaient se changer en chien, en chat ou en cabri. On les appelait les <b>mofwazé</b>.</p><p>Elles allaient, dit-on, écouter aux portes et visiter les jardins des autres. Mais il leur fallait redevenir humaines avant le lever du soleil, ou garder à jamais leur forme d'animal.</p><p style='margin:0'>C'est une croyance, pas un fait. On la raconte encore.</p>"),
    [('mofwazé', 'changer de forme'), ('tounen', 'devenir'), ('chyen', 'le chien'), ('lannuit', 'la nuit'), ('pòt', 'la porte'), ('solèy', 'le soleil'), ('pè', 'avoir peur')],
    ('Du conte au carnaval', f"<p>Pendant les jours gras, tout le monde s'y essaie. Un masque, une autre voix, et votre voisine n'est plus votre voisine.</p><p style='margin:0'>Et vous, en quel animal ? Continuez : {KR('An tounen on…')}</p>"),
    ('Racontez-le au passé', ''.join(f'<p class="lig" style="margin:0;font-size:12pt;min-height:9.6mm;flex-wrap:nowrap"><span style="width:auto;white-space:nowrap">{i}. {KR(a)}</span><i></i></p>' for i, (a, _, _) in enumerate(MOF, 1)) + f'<p style="margin:1.6mm 0 0;font-size:10.8pt">{KR("pè")} est un état : il demande {KR("té")}, page 6.</p>'),
    ' '.join(f'{i}. {r}' for i, (*_, r) in enumerate(MOF, 1)), cadrage='50% 60%'))

# 19 mots croisés
DEF = dict(DÉFILÉ='Il passe dans la rue', TANBOU='Il parle avec sa peau', LANBI='Sa coquille est rose', KALBAS='Le fruit du chacha', BALKON='La meilleure place', FOTO='Un souvenir en image', VAVAL='Le roi que l\'on brûle', DIFÉ='Il est chaud, il monte', SANN='Ce qui reste de Vaval', BWABWA='Un pantin', BÈLTÉ='Le mot de la carte, page 20')
for w in DEF: kr(w.lower())
GX, PX_, LX, HX = croise(DEF); num = numeros(PX_); assert len(PX_) == len(DEF) == 11, len(PX_)
WL = [('vwè', 'Vaval.'), ('té ni', 'on bèl chapo.')]
sol_ = S('Page 3', num_l('M' if v else 'F' for *_, v in OU)) + S('Page 5', num_l(REPQ)) + S('Page 6', num_l(s for _, s in EX6)) + S('Page 7', num_l(r for *_, r in DIR) + '<br>L\'histoire, de haut en bas : ' + ' · '.join(map(str, REP7))) + S('Page 8', 'De haut en bas : ' + ' · '.join(l for l, *_ in QUI)) + S('Page 11', num_l(a for a, *_ in T11))
EC = min(9.6, 94 / LX, 88 / HX); L2 = min(56, 46*LX/HX)
pages.append(rub('Mots croisés', 'Onze mots du numéro', f'Sans {KR("-la")}, et avec les accents.')
 + boite(12, 60, 100, 100, svg(f'-.5 -.5 {LX*10+1} {HX*10+1}', grille_croisee(GX, num), f'width:{LX*EC:.1f}mm;height:{HX*EC:.1f}mm;margin:0 auto'), 'cx')
 + boite(118, 62, 80, 98, '<h3>Horizontalement</h3>' + definitions(DEF, PX_, num, 'h') + '<h3 style="margin-top:3mm">Verticalement</h3>' + definitions(DEF, PX_, num, 'v'), 'clair df dfp', 'font-size:12.4pt')
 + boite(12, 171, 186, 110, '<h2>Les solutions</h2><div class="solp"><div>' + sol_ + '</div><div>' + S('Page 13', num_l(b for _, b in QR)) + S('Page 16', 'De haut en bas, ligne par ligne : ' + ' · '.join(str(n) for _, n in ETAP)) + S('Page 17', num_l('V' if v else 'F' for _, v in LVF))
  + '<h3>Page 19, à l\'envers</h3>' + svg(f'-.5 -.5 {LX*10+1} {HX*10+1}', grille_croisee(GX, num, True), f'width:{L2:.1f}mm;height:{L2*HX/LX:.1f}mm;transform:rotate(180deg)') + '</div></div>', 'jaune deux'))

# 20 la carte
carte_du_numero('bèlté', 'chassecroise', 2)
pages.append(rub('La carte du numéro', 'Bèlté, rue Schœlcher', h=100, pos='0% 100%').replace('@D@', 'rue_schoelcher_rare')
 + carte_lue('belte', 138, 38, 48, ('force', 'scene', 'nom', 'jeu', 'etoiles'))
 + legende(113, [('Le nombre : 5', 'Ses cinq lettres.'), ('La scène', 'La rue, le soir.'), ('Le mot', KR('bèlté') + ', beauté'), ('Le jeu', 'Mo an plas.'), ('Trois étoiles', 'Une carte rare.')], '10.4pt')
 + boite(12, 133, 122, 72, """<h2>Derrière la carte, une vraie rue</h2><p>Comparez avec la photo de la page 14 : c'est la même rue, à Pointe-à-Pitre. Tout y est, l'automobile, les passants, et même la dame à l'ombrelle, à son balcon.</p><p>La rue porte le nom de Victor Schœlcher. En 1848, il a préparé le décret qui a mis fin à l'esclavage dans les colonies françaises.</p><p style="margin:0">Autour de la carte, le papier jauni et le cachet de la poste annoncent la série « An tan lontan ».</p>""", 'clair', 'font-size:12.4pt')
 + boite(140, 133, 58, 72, '<h2>Trois dates</h2>' + reperes_lieu([('1848', "Le décret du 27 avril abolit l'esclavage."), ('1887', 'Le musée Schœlcher ouvre, rue Peynier.'), ('1904', 'Quelqu\'un écrit une date sur notre carte postale : le 21 avril.')], 'var(--acc)'), 'jaune')
 + boite(12, 214, 106, 30, f'<h2>À retenir</h2><p style="margin:0"><b class="kr">{cite("Si nou pa té lévé bonnè nou pa té ké ka gadé bèlté-lasa.")}</b><br>Si nous ne nous étions pas levés tôt, nous ne regarderions pas cette beauté.</p>', 'jaune', 'font-size:11.8pt;line-height:1.25')
 + boite(124, 214, 74, 30, "<h2>Où la gagner</h2><p style='margin:0'>Dans l'application, onglet <b>Jé</b>, puis <b>Mo an plas</b>, niveau Normal.</p>", 'clair', 'font-size:11.8pt;line-height:1.25')
 + boite(12, 252, 186, 29, f'<h2><span class="cr">✎</span> La plus belle chose vue ce mois-ci</h2><p class="lig" style="margin:0">{KR("An vwè")} <i></i></p><p class="lig" style="margin:0">{KR("I té")} <i></i></p>', 'exo'))

# 21 le calendrier, 22 l'application : touches comptées par clavier.js
PHRASE = 'Wi, nou dansé tout lannuit !'
import agenda; agenda.brancher()
pages.append(agenda.page('a2-n03'))
pages.append(promo('a2-n03', 'rue_schoelcher_haut_rare', 'Alors, ce défilé ?<br>Racontez.', 'Le clavier connaît les mots du kréyòl, et vous souffle la suite.',
    'Albè', svg('-16.5 -60 34 34', pp(ALBE, 0, 0, 1)), f'<p class="kr">{kr("Ou vwè défilé-la ?")}</p>', kr('Wi, nou') + ' <u>dans</u>',
    f'<p>Albè a tout manqué. Racontez-lui :</p><p>{KR(PHRASE)}</p><ol><li>Tapez les premières lettres.</li><li>Touchez le mot dès qu\'il apparaît.</li><li>Recommencez avec votre souvenir.</li></ol>', 17, PHRASE,
    '<p><b>Le mois prochain :</b> le manioc et la cassave</p><p>famibelle.github.io/KreyolKeyb</p>', pos='0% 100%'))

SUITE = [('', ''), ('', ''), ('mascarade', 'Trouver'), ('place_victoire', 'Lire'), ('', 'Répondre'), ('tambours', 'Comprendre'), ('mascarade_rare', 'Raconter'), ('rue_schoelcher', 'Décrire'), ('', 'Jouer'), ('', 'Réviser'),
         ('fontaine_marche', 'Demander'), ('mascarade_rare', 'Lire'), ('les_saintes_nuit', 'Écrire'), ('rue_schoelcher', 'Regarder'), ('', 'Répondre'), ('grand_etang', 'Planter'), ('petite_terre', 'Observer'), ('tambours', 'Jouer'), ('rue_schoelcher_rare', 'Découvrir'), ('', 'Sortir'), ('', '')]
SUITE.insert(17, ('case_paille_rare', 'Se souvenir'))
ecrire(ICI, pages, 'Klavyé Kréyòl A2, n° 3', SUITE, 'a2', range(1, 23))
