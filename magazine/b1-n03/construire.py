#!/usr/bin/env python3
"""Numéro 3 du magazine pour adultes qui discutent (B1) : écrit index.html (20 pages A4).

    python3 magazine/fabriquer.py b1-n03

Deux sortes de kréyòl : les phrases relevées dans le corpus, au mot près et signées (cite()), et les phrases
du magazine (kr()), dont chaque mot est attesté. Les solutions sortent des mêmes données que les exercices.
"""
import sys
from pathlib import Path
ICI = Path(__file__).resolve().parent
sys.path.insert(0, str(ICI.parent))
from adultes import *
from kannaval import coiffe_plumes, poule, gommier_rouge, encensoir, ka, chapeau, loup, pantin, JAUNE as J_, ROUGE as R_
from nature import herbe
from antan import double, reponses, en_place, marchande, pois, raies, FRUITS
from personnages import madras
pages = []
SUJETS.update({'Six phrases pour débattre': ('livre', '#C9853A', 23), "Je ne suis pas d'accord !": ('bulle', '#C41627', 25), "L'important passe devant": ('loupe', '#0E5C73', 25), 'Avec ki, ou sans ?': ('crayon', '#E8A02E', 25), 'Oui, mais…': ('bulle', '#C41627', 25),
               "Critiquer l'idée, pas la personne": ('cafe', '#C41627', 25), 'Le dernier mot': ('livre', '#C9853A', 23), 'Donnez votre avis': ('crayon', '#E8A02E', 25), 'Onze mots du numéro': ('crayon', '#E8A02E', 25)})
RUP, YV = 'Sonny Rupaire', 'Yvandoc'
def ph(p, fr): return f'{KR(p)}<small>{fr}</small>'
Q = lambda p: f'<b class="kr">{cite(p)}</b>'
def costume(qui, x, y, k, dessus='', inv=False, geste='bas'): return f'<g transform="translate({x} {y}) scale({-k if inv else k} {k})">{perso(qui, 0, 0, 1, geste=geste)}{dessus}</g>'
PLUMES = coiffe_plumes(1, -46, .72)

# 1 couverture : Nina en grande parade, Ludo et son ka
pages.append(couverture(('#4A2444', '#FFF3E0', '#FFF3E0'), 'Niveau B1', 'Le magazine pour discuter en kréyòl guadeloupéen', 'N° 3 · Mensuel · Gratuit', 'Plumes ou ka ?', ['Donner son avis, et le tenir', 'Dire « oui, mais… »', 'Lecture : le roi est mort'], 'place_victoire_haut_rare', 74,
    '<ellipse cx="66" cy="232" rx="42" ry="62" fill="#10202A" opacity=".26" filter="url(#uflou)"/>' + costume(NINA, 62, 298, 1.72, PLUMES) + costume(LUDO, 158, 298, 1.66, '', True) + ka(112, 316, 1.5)))

# 2 édito et sommaire
SOM = [(3, 'Ils discutent', 'Six phrases pour débattre'), (4, 'Pour ou contre', 'Plumes ou ka ?'), (5, 'À deux voix', "Je ne suis pas d'accord !"), (6, 'La règle du numéro', "L'important passe devant"), (7, 'À vous de trier', 'Avec ki, ou sans ?'), (8, 'Nuancer', 'Oui, mais…'), (9, 'Le bon ton', "Critiquer l'idée, pas la personne"),
       (10, 'Lecture', 'Vaval est mort'), (12, 'Les proverbes', 'Le dernier mot'), (13, "À vous d'écrire", 'Donnez votre avis'), (14, 'An tan lontan', 'Le pantin de Basse-Terre'), (16, 'La plante du mois', 'Le gommier rouge, et son encens'), (17, "L'animal du mois", 'Poul, la poule'),
       (18, 'Mémoire du pays', 'Le fouet a changé de main'), (19, 'Mots croisés et solutions', 'Onze mots du numéro'), (20, 'La carte du numéro', 'Bwété, et le cercle des ka'), (21, 'À ne pas rater', 'Le calendrier de février'), (22, 'Notre application', 'Le défi du mois')]
pages.append('<div class="colonne">' + decor('mascarade', 'width:100%;height:100%;display:block', '62% 100%') + svg('0 0 70 297', costume(NINA, 34, 293, 1.05, PLUMES), 'position:absolute;inset:0;width:70mm;height:297mm') + '</div>' + boite(76, 16, 122, 52, f'<div class="moien">{kr("Ka ou ka di ?")}</div><p class="gd">« Qu\'en dis-tu ? » Chaque année, la question revient : préfère-t-on les plumes des grandes parades, ou les ka des groupes à po ? Ce mois-ci, vous prenez parti, vous nuancez, et vous restez amis.</p>')
 + boite(76, 68, 122, 157, ''.join(f'<div class="som"><b><span>{p}</span></b><div><strong>{t}</strong><span>{s}</span></div></div>' for p, t, s in SOM), 'serre quinze')
 + boite(10, 18, 52, 92, "<h2>Vous saurez</h2><ul><li>donner votre avis</li><li>mettre un mot en avant</li><li>dire « oui, mais »</li><li>calmer une discussion</li><li>citer un proverbe</li></ul>", 'clair')
 + boite(10, 118, 52, 100, "<h2>Mode d'emploi</h2><p><b class='kc'>En rouge</b>, le kréyòl. Quand une phrase est signée, elle est reprise au mot près.</p><p>Lisez d'abord sans la traduction.</p><p>Le crayon <span class='cr'>✎</span> signale un exercice. Solutions page 19, ou au bas de la page.</p>", 'clair')
 + mentions(226, 56, SOURCES + ' Citations : Sonny Rupaire, « Somanbil », dans « Gran parad ti kou baton », Parabole, 1971 ; Yvandoc (Edwa Coradin), La Revue guadeloupéenne, 1962.', 'Lora et Source Sans 3', 76, 122, 'oursclair'))

# 3 six phrases de Rupaire
SIX = [('Sa pa on mové lidé.', "Ce n'est pas une mauvaise idée."), ('An dakò èvè zòt osi', "Je suis d'accord avec vous aussi."), ('Mwen pa ka di a pa on bon lidé', 'Je ne dis pas que ce n\'est pas une bonne idée.'), ('Poutan dapré mwen i pé ké fè ayen oswè-la menm.', "Pourtant, d'après moi, il ne fera rien ce soir."), ('Poukisa ou pa té dakò épi lidé-lasa', "Pourquoi n'étais-tu pas d'accord avec cette idée ?"), ('I aprann-nou diskité yonn èvè lòt.', 'Il nous a appris à discuter les uns avec les autres.')]
MOTSF = [('on lidé', 'une idée'), ('dapré mwen', "d'après moi"), ('an dakò', "je suis d'accord"), ('diskité', 'discuter'), ('poutan', 'pourtant'), ('on rézon', 'une raison')]
DUR = [('C\'est plutôt pour', 1), ("C'est poli, mais réservé", 3), ("C'est un avis personnel", 4)]
pages.append(rub('Ils discutent', 'Six phrases pour débattre', "Des ouvriers se réunissent et cherchent quoi faire. Une scène de théâtre, écrite par Sonny Rupaire.")
 + boite(12, 62, 120, 158, ''.join(f'<div class="ep" style="margin-bottom:8.6mm"><b>{i}</b><div><b class="kr">{cite(p).rstrip(".") + (" ?" if p.startswith("Pouk") else ".")}</b><small>{f}</small></div></div>' for i, (p, f) in enumerate(SIX, 1)) + '<p class="src">Sonny Rupaire, « Somanbil », pièce de théâtre, 1971.</p>')
 + boite(140, 66, 58, 84, '<h2>Les mots clés</h2><table class="voc un">' + ''.join(f'<tr><td><b class="kr">{kr(a)}</b><small>{b}</small></td></tr>' for a, b in MOTSF) + '</table>', 'jaune')
 + boite(140, 160, 58, 60, f"<h2>Mwen, ou an ?</h2><p>{KR('mwen')} et {KR('an')} disent tous deux « je ». Rupaire emploie l'un et l'autre.</p><p style='margin:0'>Après {KR('dapré')}, c'est toujours {KR('mwen')}.</p>", 'clair')
 + boite(12, 230, 186, 51, '<h2><span class="cr">✎</span> Quelle phrase ? Écrivez son numéro</h2><div class="reg3">' + ''.join(f'<p class="lig">{a} : <i></i></p>' for a, _ in DUR) + f'</div><p class="lig" style="margin:0">Et vous ? {KR("Dapré mwen,")} <i></i></p>', 'exo'))

# 4 pour ou contre : deux amours, pas deux camps
POUR = [('Sé koulè-la bèl !', 'Les couleurs sont belles !'), ('Tout moun ka travay ansanm asi sé had-la.', 'Tout le monde travaille ensemble aux costumes.'), ('Timoun enmé sa onpil.', 'Les enfants adorent cela.'), ('Moun ka vini lwen pou vwè yo.', 'On vient de loin pour les voir.')]
CONTRE = [('Tanbou-la ka palé ba mwen.', 'Le ka me parle.'), ('Ou pa bizwen onlo lajan.', "On n'a pas besoin de beaucoup d'argent."), ('Sé istwa an nou yo ka rakonté.', "C'est notre histoire qu'ils racontent."), ('Tout moun pé maché dèyè-yo.', 'Tout le monde peut marcher derrière eux.')]
AVIS = [('Dapré mwen, yo toulédé bèl.', 'À mon avis, les deux sont beaux.'), ('An pito tanbou-la.', 'Je préfère le ka.'), ('Sa ka dépann.', 'Cela dépend.')]
col = lambda x, t, l, cls: boite(x, 118, 90, 90, f'<h2>{t}</h2>' + ''.join(f'<p>{ph(a, b)}</p>' for a, b in l), 'avis ' + cls)
pages.append(rub('Pour ou contre', 'Plumes ou ka ?', "Nina défile en costume de parade. Ludo joue dans un groupe à po.", h=97, pos='50% 100%',
      corps=costume(NINA, 26, 106, .92, PLUMES) + pp(TITIN, 156, 106, .86, inv=True) + pp(LUDO, 186, 106, .92, inv=True, geste='parler'))
 + bulle(ph('Gadé sé plim-la ! Yo ka briyé !', 'Regarde les plumes ! Elles brillent !'), 'left:56mm;top:40mm;max-width:62mm', ('g', 10, 'bas', .75))
 + bulle(ph('Wi, mé kouté tanbou-la !', 'Oui, mais écoute le ka !'), 'left:78mm;top:69mm;width:56mm', ('d', 8, 'bas', .75))
 + col(12, "J'aime les plumes", POUR, 'pour') + col(108, "J'aime les ka", CONTRE, 'contre')
 + boite(12, 218, 90, 63, '<h2>Pour donner votre avis</h2>' + ''.join(f'<p>{ph(a, b)}</p>' for a, b in AVIS), 'jaune avis')
 + boite(108, 218, 90, 63, "<h2>De quoi parle-t-on ?</h2><p><b>Les groupes à caisses claires</b> jouent avec des cuivres, en costumes travaillés, souvent couverts de plumes.</p><p style='margin:0'><b>Les groupes à po</b> jouent sur des ka, tendus de peau, avec chachas et conques. Beaucoup de gens aiment les deux !</p>", 'clair', 'font-size:12.6pt;line-height:1.27'))

# 5 répondre sans se fâcher
ENT = [('g', 'Dapré mwen, gwoup a po pli bèl.', "À mon avis, les groupes à po sont plus beaux."), ('d', 'Poukwa ou ka di sa ?', 'Pourquoi dis-tu cela ?'),
       ('g', 'Davwa tanbou-la ka fè kò an mwen dansé !', 'Parce que le ka fait danser mon corps !'), ('d', 'Ou ni rézon. Mé gadé sé koulè-la !', 'Tu as raison. Mais regarde ces couleurs !'),
       ('g', 'Sé vré, yo bèl. Mé yo chè !', "C'est vrai, elles sont belles. Mais elles coûtent cher !"), ('d', 'Wi, mé nou ka travay pou sa, tout lanné.', "Oui, mais nous travaillons pour cela, toute l'année."), ('g', 'An ka konprann. Annou gadé yo toulédé !', 'Je comprends. Allons voir les deux !')]
QENT = [('Poukwa ou enmé kannaval ?', 'Davwa'), ('Ka ou pa enmé ?', 'An pa enmé')]
VRAI = ph('Sé vré.', "C'est vrai.")
pages.append(rub('À deux voix', "Je ne suis pas d'accord !", 'Ludo et Nina en parlent par messages. Lisez, puis échangez les rôles.')
 + boite(12, 60, 186, 142, ''.join(f'<p class="{q}">{kr(a)}<small>{b}</small></p>' for q, a, b in ENT), 'sms')
 + boite(12, 212, 124, 69, '<h2><span class="cr">✎</span> À votre tour, répondez</h2>' + ''.join(f'<p style="margin:0">{KR(a)}</p><p class="lig">{KR(b)} <i></i></p>' for a, b in QENT), 'exo')
 + boite(142, 212, 56, 69, f"<h2>Leur secret</h2><p>Avant chaque « mais », ils accordent un point à l'autre.</p><p>{ph('Ou ni rézon.', 'Tu as raison.')}</p><p style='margin:0'>{VRAI}</p>", 'jaune avis'))

# 6 la règle : sé, et le mot important passe devant
vb = lambda t: re.sub(r'^(Sé)\b', r'<span class="vb">\1</span>', re.sub(r'\b(ki)\b', r'<span class="vb">\1</span>', t))
REGLE = [('An enmé tanbou-la.', "J'aime le ka. Une phrase simple."), ('Sé tanbou-la an enmé.', "C'est le ka que j'aime."), ('Sé Ludo ki ka jwé.', "C'est Ludo qui joue.")]
CIT = ('Sé menm fè-la nou ka pran', "C'est la même peine que nous avons")
EXO = [('An ka chèché on mas.', 'Sé on mas an ka chèché.', "C'est un masque que je cherche."), ('Nou ka dansé pou Vaval.', 'Sé pou Vaval nou ka dansé.', "C'est pour Vaval que nous dansons."), ('Nina ka chanté.', 'Sé Nina ki ka chanté.', "C'est Nina qui chante."), ('Yo rivé yè oswa.', 'Sé yè oswa yo rivé.', "C'est hier soir qu'ils sont arrivés.")]
for a, b, _ in EXO: kr(a); kr(b)
cite(CIT[0])
pages.append(rub('La règle du numéro', "L'important passe devant", f"Pour convaincre, mettez {KR('sé')} en tête, puis le mot qui compte. Le reste suit, dans le même ordre.")
 + boite(12, 62, 186, 64, ''.join(f'<div><p class="kr">{vb(kr(a))}</p><small>{f}</small></div>' for a, f in REGLE) + f'<div><p class="kr">{vb(CIT[0])}</p><small>{CIT[1]}</small><small class="sig">{RUP}</small></div>', 'quatre petit')
 + boite(12, 136, 58, 145, f"<h2>Trois repères</h2><p><b>« Que » ne se dit pas.</b> {KR('Sé tanbou-la an enmé')} : rien entre les deux.</p><p><b>« Qui » se dit {KR('ki')}</b>, quand le mot mis en avant fait l'action. {KR('Sé Ludo ki ka jwé.')}</p><p style='margin:0'><b>Pour dire non</b>, {KR('sé pa')} : {KR('Sé pa lajan ki ka fè kannaval.')} Ce n'est pas l'argent qui fait le carnaval.</p>", 'jaune')
 + boite(76, 136, 122, 124, "<h2><span class=\"cr\">✎</span> Mettez en avant les mots soulignés</h2>" + ''.join(f'<p class="q1"><b>{i}.</b> {q} <small>{f}</small></p><p class="lig"><i></i></p>' for i, (q, f) in enumerate(((KR(a).replace(m, f'<u>{m}</u>'), f) for (a, _, f), m in zip(EXO, ('on mas', 'pou Vaval', 'Nina', 'yè oswa'))), 1)), 'exo rem')
 + boite(76, 265, 122, 16, '<div>' + ' &nbsp; '.join(f'<b>{i}</b> {b}' for i, (_, b, _) in enumerate(EXO, 1)) + '</div>', 'inv'))

# 7 avec ki, ou sans
TRI = [('Sé Nina', 'chanté.', "C'est Nina qui a chanté.", 1), ('Sé mizik-la', 'an enmé.', "C'est la musique que j'aime.", 0), ('Sé yo', 'fè Vaval.', "Ce sont eux qui ont fait Vaval.", 1), ('Sé isit', 'nou ka tann yo.', "C'est ici que nous les attendons.", 0),
       ('Sé timoun-la', 'ka ri.', "C'est l'enfant qui rit.", 1), ('Sé zòt', 'ni rézon.', "C'est vous qui avez raison.", 1), ('Sé dèmen', 'yo ka vini.', "C'est demain qu'ils viennent.", 0), ('Sé pou sa', 'an la.', "C'est pour cela que je suis là.", 0)]
for a, b, _, k in TRI: kr(f'{a} {"ki " if k else ""}{b}')
SUI = [('Sé pa', "Ce n'est pas…"), ('Dapré mwen, sé', "D'après moi, c'est…"), ('Sé pou sa an', "C'est pour cela que je…")]
QUES = [('Kimoun ?', 'Sé Ludo.'), ('Kitan ?', 'Sé dèmen.'), ('Ola ?', 'Sé la.'), ('Poukwa ?', 'Sé pou ri !')]
for a, b in QUES: kr(a); kr(b)
pages.append(rub('À vous de trier', 'Avec ki, ou sans ?', "Demandez-vous : le mot mis en avant fait-il l'action ? Si oui, il lui faut ki.")
 + boite(12, 62, 186, 76, f'<h2><span class="cr">✎</span> Écrivez {kr("ki")}, ou barrez la case</h2><div class="tria court">' + ''.join(f'<p><b class="nn">{i}</b><span>{KR(a)} <i class="trou"></i> {KR(b)}<small>{f}</small></span></p>' for i, (a, b, f, _) in enumerate(TRI, 1)) + '</div>', 'exo')
 + boite(12, 194, 122, 87, '<h2><span class="cr">✎</span> Continuez librement</h2>' + ''.join(f'<p class="lig" style="margin:0">{KR(a)} <i></i></p><p style="margin:0 0 2.4mm"><small>{f}</small></p>' for a, f in SUI) + '<p class="lig"><i></i></p>', 'exo')
 + boite(140, 194, 58, 87, '<h2>Répondre court</h2><table class="voc un">' + ''.join(f'<tr><td><b>{a}</b><b class="kr">{b}</b></td></tr>' for a, b in QUES) + f'</table><p style="margin:2mm 0 0;font-size:12pt;line-height:1.24">Qui, quand, où, pourquoi : {KR("sé")} suffit, et la réponse claque.</p>', 'jaune'))

# 8 nuancer
FIL = [('Yo bèl,', 'mé', 'yo chè.', 'Ils sont beaux, mais ils sont chers.'), ('Nou dansé', 'magré', 'lapli-la.', 'Nous avons dansé malgré la pluie.'), ('An ka kouté-w,', 'menm si', 'an pa dakò.', "Je t'écoute, même si je ne suis pas d'accord."),
       ('Nou enmé yo', 'davwa', 'yo ka fè moun ri.', 'Nous les aimons parce qu\'ils font rire les gens.'), ('An té las.', 'Poutan,', 'an maché jis la.', "J'étais fatigué. Pourtant, j'ai marché jusque-là."), ('I ja ta,', 'alò', 'an ka rantré.', 'Il est déjà tard, alors je rentre.')]
for a, b, c, _ in FIL: kr(f'{a} {b} {c}')
BANQUE = ['davwa', 'Poutan,', 'mé', 'alò', 'menm si', 'magré']; assert sorted(BANQUE) == sorted(b for _, b, *_ in FIL)
ECH = [('An dakò !', "Je suis d'accord !", '#1F6B5A'), ('Ou ni rézon, mé…', 'Tu as raison, mais…', '#4A7230'), ('Pétèt.', 'Peut-être.', '#8A6508'), ('An pa asiré.', "Je n'en suis pas sûr.", '#A85320'), ('An pa dakò.', "Je ne suis pas d'accord.", '#A32A1C')]
pages.append(rub('Nuancer', 'Oui, mais…', "Entre oui et non, il y a de la place. Ces petits mots vous évitent bien des disputes.")
 + boite(12, 62, 186, 113, '<h2><span class="cr">✎</span> Remettez les petits mots</h2><p class="banque">' + ''.join(f'<b>{kr(b)}</b>' for b in BANQUE) + '</p>' + ''.join(f'<p class="lig tr" style="margin:0"><b>{i}</b> {KR(a)} <i></i> {KR(c)}</p><p style="margin:0 0 1.4mm 7mm"><small>{f}</small></p>' for i, (a, _, c, f) in enumerate(FIL, 1)), 'exo tonex')
 + '<div class="b" style="left:12mm;top:183mm;width:186mm;height:8mm;font:700 15pt/1.1 Lora;color:var(--acc)">Cinq marches, du oui au non</div>'
 + ''.join(f'<div class="marche" style="left:{12+i*37.4:.1f}mm;top:{193+i*5}mm;height:{52-i*5}mm;background:{c}"><b>{kr(a.replace("…", "")) + ("…" if "…" in a else "")}</b><small>{f}</small></div>' for i, (a, f, c) in enumerate(ECH))
 + boite(12, 256, 186, 25, f"<p style='margin:0'><b>Jouez à deux.</b> L'un donne un avis, {KR('Kannaval ka fè twòp dézòd !')} (Le carnaval fait trop de désordre !) L'autre choisit sa marche, puis dit pourquoi avec {KR('davwa')}.</p>", 'jaune'))

# 9 le bon ton
DOUX = [('Ou manti !', 'Tu mens !', 'An pa ka vwè sa konsa.', 'Je ne vois pas cela ainsi.'), ('Ou pa ka konprann ayen !', 'Tu ne comprends rien !', 'An mal èspliké kò an mwen.', "Je me suis mal expliqué."), ('Pé la !', 'Tais-toi !', 'Lésé-mwen fin palé, souplé.', "Laisse-moi finir, s'il te plaît.")]
SIT = [("Votre ami a bien parlé.", 'Ou byen palé !'), ("Vous vous êtes trompé.", 'Ou ni rézon, an té ni tò.'), ('Le ton monte.', 'Annou palé dousman.'), ("Vous ne savez pas.", 'Pétèt. An pa sav.'), ("On vous coupe la parole.", 'Tann, an pòkò fin.')]
OS = [2, 4, 1, 3, 0]; CS = {k: 'abcde'[i] for i, k in enumerate(OS)}
pages.append(rub('Le bon ton', "Critiquer l'idée, pas la personne", 'Une dispute commence souvent par « tu ». Un débat commence par « je ».')
 + boite(12, 62, 186, 66, '<table class="doux"><tr><th>Cela blesse</th><th>Dites plutôt</th></tr>' + ''.join(f'<tr><td><s>{kr(a)}</s><small>{b}</small></td><td>{ph(c, d)}</td></tr>' for a, b, c, d in DOUX) + '</table>')
 + boite(12, 138, 186, 92, '<h2><span class="cr">✎</span> Que dites-vous ?</h2><div class="situ"><div>' + ''.join(f'<p><b class="nn">{i}</b>{a}<i></i></p>' for i, (a, _) in enumerate(SIT, 1)) + '</div><div>' + ''.join(f'<p><b class="nn">{"abcde"[i]}</b>{KR(SIT[k][1])}</p>' for i, k in enumerate(OS)) + '</div></div>', 'exo')
 + boite(12, 238, 186, 43, f'<p style="font-size:16pt;line-height:1.28;margin:0 0 1.6mm">{Q("Mé magré tout sé diférans-lasa, ès nou pa ni onlo biten ka fè yonn ka sanm lòt ?")}</p><p style="margin:0">Mais malgré toutes ces différences, n\'avons-nous pas beaucoup de choses qui nous font nous ressembler ?</p><p class="src" style="margin-top:1mm">Sonny Rupaire, « Somanbil », 1971.</p>', 'jaune'))

# 10-11 lecture : le récit est en français, chaque phrase en rouge est d'Yvandoc
RECIT = [('Mauvaise nouvelle', "Basse-Terre, 1962, le mercredi des Cendres. Devant la foule, un homme prend la parole : " + Q('Vaval mò Zanfan pléré !') + " Depuis le matin, dit-il, " + Q('on nouvèl a gwo dèy ka kouri toupatou') + '. Le roi du carnaval n\'est plus.'),
         ('Que s\'est-il passé ?', "Tard dans la nuit, Vaval dansait encore, " + Q("tèt a'y ka pran difé") + ". Il tombe. On court chercher de l'aide : " + Q('dòktè déklaré i two ta') + '.'),
         ("L'éloge d'un roi", "Riche ou pauvre, bien mis ou en haillons, chacun pouvait le suivre : " + Q('i té moun a toutmoun') + '. ' + Q("Tigason, tifi, nonm, fanm, jenn, vyé : tout té ka bwété ba'y.") + " Même un vieux monsieur suivait le carnaval " + Q('lajouné kon lannuit') + '.'),
         ('Et maintenant ?', "Il aimait faire plaisir : " + Q("gou a lézòt, sé té plézi a'y") + ". L'orateur rend justice au mort : " + Q('Vaval byen travay pannan i té doubout') + ". On pleure, on rit, et l'on attend l'année suivante.")]
GLO = [('mò', 'mourir, mort'), ('zanfan', 'les enfants'), ('dèy', 'le deuil'), ('toupatou', 'partout'), ('pran difé', 'prendre feu'), ('two ta', 'trop tard'), ('moun a toutmoun', "l'ami de tous"), ('bwété', 'boiter, ici danser en boitant'), ('lannuit', 'la nuit'), ('gou', 'le goût, les goûts'), ('doubout', 'debout'), ('pannan', 'pendant que')]
RT = nfc(' '.join(nu(b) for _, b in RECIT)).lower()
for a, _ in GLO: assert nfc(a) in RT, a; kr(a)
QL = [('Que doivent faire les enfants ?', 'pléré'), ('Qui dit qu\'il est trop tard ?', 'dòktè'), ('À qui Vaval appartenait-il ?', 'toutmoun'), ('Que faisaient jeunes et vieux pour lui ?', 'bwété'), ('Quand le vieux monsieur suivait-il le carnaval ?', 'lajouné kon lannuit')]
for _, b in QL: assert nfc(b) in RT, b; kr(b)
pages.append(rub('Lecture', 'Vaval est mort', h=109, corps='<path d="M0 0H210V130H0Z" fill="#10202A" opacity=".14"/>' + pantin(40, 62, .5, {}, True) + pp(ALBE, 92, 104, 1, geste='parler') + pp(TITIN, 146, 104, 1, inv=True), pos='100% 72%')
 + boite(12, 118, 122, 164, ''.join(f'<h3>{a}</h3><p>{b}</p>' for a, b in RECIT) + '<p class="src">En rouge : Yvandoc (Edwa Coradin), discours pour la mort de Vaval, La Revue guadeloupéenne, janvier à mars 1962.</p>', 'recit')
 + boite(140, 122, 58, 156, '<h2>Les mots nouveaux</h2><table class="voc un">' + ''.join(f'<tr><td><b class="kr">{a}</b><small>{b}</small></td></tr>' for a, b in GLO) + '</table>', 'clair glo'))
pages.append(bandeau(92, corps=costume(NINA, 60, 88, .95, chapeau('#2A2320', '#FFFDF5')) + costume(LUDO, 146, 88, .95, loup(3, -39.4, .3, '#FFFDF5'), True, 'parler'), pos='50% 100%')
 + boite(12, 100, 186, 84, '<h2><span class="cr">✎</span> Répondez avec les mots du texte</h2>' + ''.join(f'<p class="lig">{i}. {q} <i></i></p>' for i, (q, _) in enumerate(QL, 1)), 'exo')
 + boite(12, 194, 122, 87, '<h2><span class="cr">✎</span> À vous de faire son éloge</h2><p>Cette année, Vaval est mort. Dites-lui adieu en quatre phrases.</p>' + ''.join(f'<p class="lig">{KR(a)} <i></i></p>' for a in ['Vaval, ou té', 'Sé ou ki', 'Nou té enmé', 'Lanné ka vini,']), 'exo')
 + boite(140, 194, 58, 87, "<h2>Rire d'un mort</h2><p>Un discours funèbre imite les grandes phrases des enterrements. On pleure pour rire.</p><p style='margin:0'>Peut-on se moquer de tout le monde au carnaval ? Des puissants ? De soi-même ? Discutez-en, avec les mots de la page 8.</p>", 'jaune'))

# 12 quatre images pour avoir le dernier mot. Les sens sont les nôtres : à relire.
PROV = [('Pawòl menné pawòl', 'Une parole en entraîne une autre.', YV, "La discussion s'emballe."), ('Kout sab an dlo pa ka lésé tras', "Un coup de sabre dans l'eau ne laisse pas de trace.", YV, "Tant d'efforts, et rien n'a changé."), ("Chyen pa ka janmé mòdé men-la ka ba'y manjé-la.", 'Un chien ne mord jamais la main qui le nourrit.', RUP, "On n'attaque pas celui qui nous aide."), ('Ravèt pa ni rézon douvan poul!', "Le cafard n'a pas raison devant la poule.", RUP, 'Le plus fort gagne, même quand il a tort.')]
OP = [2, 0, 3, 1]
pages.append(rub('Les proverbes', 'Le dernier mot', "Une image vaut parfois dix arguments. En voici quatre, relevées chez deux auteurs.")
 + ''.join(boite(12 + (i % 2) * 96, 62 + (i // 2) * 50, 90, 44, f'<p style="font-size:16pt;line-height:1.22;margin:0 0 1.4mm"><b class="nn">{i+1}</b> <b class="kr">{cite(a).rstrip(".!")}</b></p><p style="margin:0 0 .8mm;font-size:12.6pt;line-height:1.22">{b}</p><p class="src">{s}</p>', 'jaune' if i in (0, 3) else 'clair') for i, (a, b, s, _) in enumerate(PROV))
 + boite(12, 170, 186, 58, '<h2><span class="cr">✎</span> Quand le dire ? Écrivez le numéro du proverbe</h2><div class="rep4">' + ''.join(f'<p><i></i>{PROV[k][3]}</p>' for k in OP) + '</div>', 'exo')
 + boite(12, 238, 118, 43, "<h2>Une fleur, pas un coup de sabre</h2><p style='margin:0'>Un proverbe clôt la discussion. Gardez-le pour la fin, et avec le sourire : lancé trop tôt, il fait taire l'autre au lieu de le convaincre.</p>", 'clair')
 + boite(136, 238, 62, 43, f"<h2>Et chez vous ?</h2><p style='margin:0 0 1mm'>Quel proverbe disait-on dans votre famille ?</p><p class='lig'><i></i></p>", 'exo'))

# 13 écrire
KIT = [('Votre idée', [('Dapré mwen, tanbou-la pli fò.', 'À mon avis, le ka est plus fort.')]), ('Vos raisons', [('Prèmyé rézon-la, sé mizik-la.', 'La première raison, c\'est la musique.'), ('Sé pou sa moun ka vini.', "C'est pour cela que les gens viennent.")]),
       ("L'autre avis", [('Sé vré, sé had-la bèl.', "C'est vrai, les habits sont beaux.")]), ('Pour finir', [('Poutan, an pa ka chanjé lidé.', "Pourtant, je ne change pas d'idée.")])]
PLAN = ['Que pensez-vous ? Une seule phrase', 'Pourquoi ? Deux raisons, et un exemple', "Que répondrait quelqu'un d'autre ?", 'Et vous concluez']
pages.append(rub("À vous d'écrire", "Donnez votre avis", "Plumes, ka, ou les deux ? Écrivez au journal de votre commune, réel ou imaginaire.")
 + boite(12, 62, 78, 150, '<h2>Des phrases toutes prêtes</h2>' + ''.join(f'<h3>{t}</h3>' + ''.join(f'<p>{ph(a, b)}</p>' for a, b in l) for t, l in KIT), 'jaune avis kit')
 + boite(96, 62, 102, 219, '<h2><span class="cr">✎</span> Votre brouillon</h2>' + ''.join(f'<p style="margin:0"><b>{i}. {q}</b></p>' + '<p class="lig large"><i></i></p>' * n for i, (q, n) in enumerate(zip(PLAN, (3, 5, 4, 3)), 1)), 'exo')
 + boite(12, 222, 78, 59, f"<h2>Avant d'envoyer</h2><p style='margin:0'>Relisez à voix haute. Avez-vous mis en avant, avec {KR('sé')}, ce qui compte le plus ? Avez-vous laissé une place à l'autre avis ?</p>", 'clair'))

# 14-15 an tan lontan (sources : magazine/LIEUX.md)
AN = [('Kimoun ki ka kenbé bwabwa-la ?', 'Qui tient le pantin ?', 'Sé misyé-la ki an blan'), ('Ka i ni asi tèt a-y ?', "Qu'a le pantin sur la tête ?", 'Sé on chapo'), ('Ka moun-la ni asi figi a-yo ?', "Qu'ont les gens sur le visage ?", 'Sé on mas')]
for a, _, r in AN: kr(a); kr(r)
pages += double("Le pantin de Basse-Terre", "Un géant de chiffon domine la foule. Au début du XXe siècle déjà, le carnaval avait ses vedettes, et ses avis partagés.",
    [('pantin-basse-terre', 95.9, 'Basse-Terre, la mascarade. Le pantin et son porteur.'), ('masques-peints-basse-terre', 95.9, 'La même carte postale : fleurs, robes et visages peints.')],
    "<p>À gauche, suivez le bâton : il monte jusqu'au pantin. Un homme en blanc le tient à une main, et lève l'autre bras.</p><p>À droite, qui porte un costume de ville ? Et qui se cache sous des fleurs ?</p><p style='margin:0'>Cherchez l'enfant, tout au bord. Que pense-t-il de tout cela ?</p>",
    ('La vie en ce temps-là', "<p>Il y a le carnaval des riches et celui des pauvres. Chacun montre ce qu'il a, ou cache ce qu'il n'a pas.</p><p>Sous le masque, plus de patron ni de voisin. On saute, on crie, on se venge en riant.</p><p style='margin:0'>Les plumes et les chiffons marchent donc ensemble depuis longtemps. Le débat aussi !</p>"),
    ('mascarade', en_place(marchande('#8E5532', '#FFFDF5', pois('#FFFDF5', '#C41627'), madras(), FRUITS()), 96, 37.5, .4) + en_place(marchande('#754123', '#1F6B5A', raies('#1F6B5A'), madras(1, '#DDE9EC'), '', forme='fine'), 124, 37.5, .4, True)),
    ('Cinquante ans plus tard', f"<p>En 1962, à Basse-Terre, l'orateur de la page 10 décrit lui aussi les deux carnavals : certains sont tirés à quatre épingles, d'autres vont {Q('an hannyon had é trihal')}, en vieux habits.</p><p style='margin:0'>Et Vaval, dit-il, est à tout le monde.</p>"),
    ('visages-basse-terre', 90, 57.6, 'Au pied du pantin : des visages cachés, une étoffe à carreaux.'),
    ('Regardez, et répondez', '<p>Commencez vos réponses par ' + KR('sé') + ', comme page 6.</p>' + reponses([(a, b) for a, b, _ in AN]) + '<p class="lig" style="margin:0;flex-wrap:nowrap"><span style="white-space:nowrap;width:auto">4. À vous : ' + KR('Dapré mwen, foto-la') + '</span> <i style="flex:1 1 0;min-width:0"></i></p>'),
    'Photos : détails de la carte postale « Guadeloupe, Basse-Terre, Mascarade ».', ' '.join(f'{i}. {r}.' for i, (*_, r) in enumerate(AN, 1)))

# 16 la plante du mois. Chaque fait a sa source dans LIEUX.md.
GOM = [('pyébwa', "l'arbre"), ('lapo', "la peau, l'écorce"), ('fèy', 'la feuille'), ('lansan', "l'encens"), ('lafimé', 'la fumée'), ('difé', 'le feu'), ('wouj', 'rouge')]
GEX = [('Ce qui pèle', 'lapo'), ('Ce qui monte au ciel', 'lafimé'), ('Ce qui sent bon', 'lansan'), ('La couleur du tronc', 'wouj')]
for _, b in GEX: kr(b)
pages.append(rub('La plante du mois', 'Le gommier rouge', "Avant même le premier ka, une odeur d'encens annonce le groupe à po.", h=44, pos='50% 62%')
 + fenetre(12, 62, 186, 74, 'grande_vigie', '<path d="M0 0H186V74H0Z" fill="#FFF6E0" opacity=".3"/>' + herbe(0, 60, 186, 14) + gommier_rouge(62, 70, .74) + encensoir(142, 69, .9), '50% 60%')
 + f'<div class="nappe" style="left:98mm;top:118mm;width:38mm"><b>le gommier rouge</b>Bursera simaruba</div><div class="nappe" style="left:172mm;top:112mm;width:22mm">{KR("lansan")}l\'encens</div>'
 + boite(12, 146, 112, 66, """<h2>L'arbre qui pèle</h2><p>Son tronc est lisse, rouge et brillant. L'écorce s'en détache toute seule, en rubans si minces qu'on voit au travers. Il aime les bois secs, près de la côte.</p><p>Plantez une branche : elle prend racine. On en fait donc des clôtures vivantes, d'où son autre nom, le gommier-barrière.</p><p style="margin:0">Il pleure une résine parfumée, dont on a fait de la colle, du vernis et de l'encens. Quel encens brûlent les groupes à po ? Nos sources ne le disent pas. Demandez-le-leur !</p>""", 'clair', 'font-size:12.4pt;line-height:1.26')
 + boite(130, 146, 68, 66, '<h2>Les mots de l\'encens</h2><table class="voc">' + ''.join(f'<tr><td>{kr(a)}</td><td>{b}</td></tr>' for a, b in GOM) + '</table>', 'jaune vserre', 'font-size:11.6pt')
 + boite(12, 218, 186, 29, """<h2>La date du mois</h2><p style="margin:0"><b style="font:700 15pt/1.1 Lora;color:var(--acc)">21 février.</b> C'est la Journée internationale de la langue maternelle, choisie par l'UNESCO en 1999. Elle rappelle le 21 février 1952 : à Dacca, des étudiants sont tués en défendant leur langue, le bengali. Ce jour-là, écrivez un message en kréyòl à quelqu'un que vous aimez.</p>""", 'clair', 'font-size:12.2pt;line-height:1.26')
 + boite(12, 252, 186, 29, '<h2><span class="cr">✎</span> En un mot de kréyòl</h2><div class="duo2" style="row-gap:0">' + ''.join(f'<p class="lig" style="margin:0"><span style="width:50mm">{i}. {a}</span><i></i></p>' for i, (a, _) in enumerate(GEX, 1)) + '</div>', 'exo', 'padding-top:4.6mm;padding-bottom:1.4mm'))

# 17 l'animal du mois. Pas d'yeux sur l'animal (règle du propriétaire).
POU = [('poul', 'la poule'), ('kòk', 'le coq'), ('zé', "l'œuf"), ('plim', 'la plume'), ('zèl', "l'aile"), ('poulayé', 'le poulailler'), ('ravèt', 'le cafard')]
PVF = [("L'ancêtre de la poule vit dans les forêts d'Asie.", True), ('La poule attend la naissance pour parler à ses petits.', False), ('Dans un poulailler, chacune connaît son rang.', True), ('Dans le proverbe, le cafard a le dernier mot.', False)]
pages.append(rub("L'animal du mois", 'Poul, la poule', "Elle a des plumes, elle a du caractère, et le proverbe lui donne toujours raison.", h=44, pos='50% 70%')
 + fenetre(12, 62, 186, 74, 'sofaia', '<path d="M0 0H186V74H0Z" fill="#FFF6E0" opacity=".26"/>' + herbe(0, 56, 186, 18) + '<ellipse cx="78" cy="69" rx="26" ry="2.6" fill="#10202A" opacity=".24"/>' + poule(78, 69, 1.0) + ''.join(poule(a, b, .34, '#EFC04A', i) for a, b, i in ((122, 70, False), (138, 68, True), (152, 71, False))), '50% 80%')
 + f'<div class="nappe" style="left:30mm;top:72mm;width:32mm">{KR("poul")}la poule</div><div class="nappe" style="left:138mm;top:92mm;width:40mm">{KR("sé ti-poul-la")}les poussins</div>'
 + boite(12, 146, 108, 66, """<h2>Une grande bavarde</h2><p>Son ancêtre sauvage, le coq bankiva, vit encore dans les forêts d'Asie. L'homme l'a apprivoisé il y a des milliers d'années.</p><p>La poule a un cri pour chaque affaire. Elle parle même à ses petits quand ils sont encore dans l'œuf.</p><p style="margin:0">Dans un groupe, chacune connaît sa place : qui mange d'abord, qui attend son tour. De quoi mieux comprendre le proverbe de la page 12.</p>""", 'clair', 'font-size:12.4pt;line-height:1.26')
 + boite(126, 146, 72, 66, '<h2>Les mots du poulailler</h2><table class="voc">' + ''.join(f'<tr><td>{kr(a)}</td><td>{b}</td></tr>' for a, b in POU) + '</table>', 'jaune vserre', 'font-size:11.6pt')
 + boite(12, 219, 186, 25, f"""<h2>Alors, le plus fort a-t-il toujours raison ?</h2><p style="margin:0">{Q('Ravèt pa ni rézon douvan poul!').replace('!</b>', '</b>')}, dit-on. Rupaire, lui, met la phrase dans la bouche d'une ouvrière, et la réponse vient aussitôt : seuls, non ; ensemble, peut-être.</p>""", 'jaune', 'font-size:12.4pt;line-height:1.26')
 + boite(12, 251, 186, 30, '<h2><span class="cr">✎</span> Vrai (V) ou faux (F) ?</h2><div class="duo2" style="row-gap:0;grid-template-columns:1fr 1.12fr;column-gap:5mm">' + ''.join(f'<p class="lig" style="margin:0;font-size:11.4pt;flex-wrap:nowrap;min-height:7.6mm;line-height:1.15"><span style="width:auto;flex:1">{i}. {q}</span><i style="flex:0 0 8mm"></i></p>' for i, (q, _) in enumerate(PVF, 1)) + '</div>', 'exo', 'padding-top:5mm;padding-bottom:1.6mm'))

# 7 (encart) et 18 : le héron garde-bœufs, et le fouet des masques. Sources dans LIEUX.md.
import memoire; memoire.brancher()
from memoire import fouet, garde_boeuf
pages[6] += memoire.saviez(12, 146, 186, 38, 62, '#BFE0E6', '<path d="M-2 28Q30 24 64 28V40H-2Z" fill="#8FAE58"/><path d="M-2 33Q30 30 64 34V40H-2Z" fill="#6E8F43"/>' + garde_boeuf(16, 31.6, .6) + garde_boeuf(47, 35, .82, True),
    f'<p>Ces plumes blanches qui suivent les bœufs ne sont pas d\'ici. Le <b>héron garde-bœufs</b> vient d\'Afrique. Il a passé l\'océan tout seul, et n\'est en Guadeloupe que depuis la fin des années 1950.</p><p style="margin:0">{KR("Sé van-la ki menné-y ?")} Est-ce le vent qui l\'a amené ?</p>', '12.4pt')
FWE = [('<u>Fwèt-la</u> ka palé.', "C'est le fouet qui parle.", 'Sé fwèt-la ki ka palé.'), ('<u>Mas-la</u> ka fè timoun pè.', "C'est le masque qui fait peur aux enfants.", 'Sé mas-la ki ka fè timoun pè.'), ('Nou ka sonjé <u>zansèt an nou</u>.', "C'est de nos ancêtres que nous nous souvenons.", 'Sé zansèt an nou nou ka sonjé.')]
for *_, r in FWE: kr(r)
pages.append(memoire.page('Le fouet a changé de main', "Il claque au carnaval, et l'on sursaute. Ce bruit vient de loin.",
    ('mascarade', pp(LUDO, 40, 76, 1, inv=True, geste='montrer') + f'<g transform="translate(40 76) scale(-1 1)">{loup(3, -39.4, .3, R_)}</g>' + fouet(76.5, 50, [(90, 22), (112, 12), (128, 24), (118, 44), (132, 58), (156, 50), (166, 62)])),
    [('fwèt', 'le fouet', 146, 74, 30), ('mas', 'le masque', 16, 131, 26)],
    ("Ce qu'il disait, ce qu'il dit", "<p>Sous l'esclavage, le fouet est l'arme du maître et du commandeur. Il punit, il menace, il fait taire.</p><p>Au carnaval, des masques l'ont pris en main. Ce sont les <b>mas a fwèt</b>. Leur fouet ne commande plus personne : il claque, pour rappeler la peine des anciens, et dire qu'elle est finie.</p><p style='margin:0'>L'objet est le même. Celui qui le tient a changé, et tout le sens avec lui.</p>"),
    [('fwèt', 'le fouet ; froid'), ('mas', 'le masque'), ('mèt', 'le maître'), ('zansèt', "l'ancêtre"), ('pè', 'avoir peur'), ('sonjé', 'se souvenir'), ('libèté', 'la liberté')],
    ('Pour ou contre ?', f"<p>Faut-il garder le fouet au carnaval ? On peut y voir une mémoire, ou une blessure.</p><p style='margin:0'>Répondez en deux phrases, une pour chaque avis : {KR('Dapré mwen, sé…')} {KR('Poutan…')}</p>"),
    ('Mettez en avant le mot souligné', ''.join(f'<p class="lig" style="margin:0;font-size:12pt;min-height:9.6mm;flex-wrap:nowrap"><span class="kr" style="width:auto;white-space:nowrap;font-weight:700"><span style="color:#1A1A1A;font-weight:400">{i}.</span> {a}</span><i></i></p>' for i, (a, _, _) in enumerate(FWE, 1)) + f'<p style="margin:1.6mm 0 0;font-size:10.8pt">Avec {KR("ki")}, ou sans ? Voyez page 7.</p>'),
    ' '.join(f'{i}. {r}' for i, (*_, r) in enumerate(FWE, 1)), cadrage='50% 70%'))

# 19 mots croisés et solutions
DEF = dict(TANBOU='Il parle avec sa peau', PLIM='Légère, sur un costume', LIDÉ='On en a une, on la défend', RÉZON="L'avoir ne suffit pas", KANNAVAL='Le sujet du débat', POUL='Le cafard a tort devant elle', LANSAN='Il parfume la rue', BWABWA='Un pantin', DÈY='Le deuil', DAKÒ='Du même avis', BWÉTÉ='La carte du numéro')
for w in DEF: kr(w.lower())
GX, PX_, LX, HX = croise(DEF); num = numeros(PX_); assert len(PX_) == len(DEF) == 11, len(PX_)
sol_ = (S('Page 3', ' · '.join(str(n) for _, n in DUR)) + S('Page 7', num_l('ki' if k else 'rien' for *_, k in TRI)) + S('Page 8', num_l(b.rstrip(',') for _, b, *_ in FIL)) + S('Page 9', ' · '.join(f'<b>{i}</b> {CS[i-1]}' for i in range(1, 6)))
  + S('Page 11', num_l(b for _, b in QL)) + S('Page 12', 'De haut en bas : ' + ' · '.join(str(k + 1) for k in OP)) + S('Page 16', num_l(b for _, b in GEX)) + S('Page 17', num_l('V' if v else 'F' for _, v in PVF)))
EC = min(9.6, 94 / LX, 92 / HX); L2 = min(56, 60*LX/HX)
pages.append(rub('Mots croisés', 'Onze mots du numéro', 'Avec les accents. Tous ces mots sont dans les pages précédentes.')
 + boite(12, 62, 100, 106, svg(f'-.5 -.5 {LX*10+1} {HX*10+1}', grille_croisee(GX, num), f'width:{LX*EC:.1f}mm;height:{HX*EC:.1f}mm;margin:0 auto'), 'cx')
 + boite(118, 64, 80, 104, '<h3>Horizontalement</h3>' + definitions(DEF, PX_, num, 'h') + '<h3 style="margin-top:3mm">Verticalement</h3>' + definitions(DEF, PX_, num, 'v'), 'clair df dfp', 'font-size:12.4pt')
 + boite(12, 177, 186, 104, '<h2>Les solutions</h2><div class="solp"><div>' + sol_ + '</div><div><h3>Page 19, à l\'envers</h3>' + svg(f'-.5 -.5 {LX*10+1} {HX*10+1}', grille_croisee(GX, num, True), f'width:{L2:.1f}mm;height:{L2*HX/LX:.1f}mm;transform:rotate(180deg)') + '</div></div>', 'jaune'))

# 20 la carte
carte_du_numero('bwété', 'chassecroise', 3)
pages.append(rub('La carte du numéro', 'Bwété, boiter', h=106, pos='30% 100%').replace('@D@', 'tambours_tres_rare')
 + carte_lue('bwete', 136, 42, 50, ('force', 'scene', 'nom', 'jeu', 'etoiles'))
 + legende(120, [('Le nombre : 5', 'Ses cinq lettres.'), ('La scène', 'Les ka, la nuit.'), ('Le mot', KR('bwété')), ('Le jeu', 'Mo an plas.'), ('Quatre étoiles', 'Très rare.')], '10.6pt')
 + boite(12, 141, 122, 68, """<h2>Le cercle des ka</h2><p>On s'assoit sur le ka, on se met en rond, et quelqu'un entre pour danser. La scène vient des vieilles cartes postales, et elle vit encore : c'est le <b>gwoka</b>.</p><p>Le chant, le ka et la danse s'y répondent. Et la danse aime le déséquilibre : on chancelle, on semble tomber, on ne tombe pas. La danseuse Léna Blou en a fait toute une étude.</p><p style="margin:0">Boiter en musique, comme derrière Vaval, page 10 : le mot de la carte était tout trouvé.</p>""", 'clair', 'font-size:12.2pt;line-height:1.27')
 + boite(140, 141, 58, 68, '<h2>Trois repères</h2>' + reperes_lieu([('1962', '« Bwété » pour Vaval, dans un discours à Basse-Terre.'), ('1979', "Naissance d'Akiyo, l'un des tout premiers groupes à po."), ('2014', "L'UNESCO inscrit le gwoka au patrimoine de l'humanité.")], 'var(--acc)'), 'jaune')
 + boite(12, 217, 90, 40, f"<h2>À retenir</h2><p style='margin:0'>{Q(chr(116)+'out té ka bwété ba'+chr(39)+'y').replace('>t', '>T', 1)}.<br>Tous boitaient pour lui.</p><p class='src' style='margin-top:1mm'>Yvandoc, 1962.</p>", 'jaune', 'font-size:12.4pt;line-height:1.25')
 + boite(108, 217, 90, 40, "<h2>Où la gagner</h2><p style='margin:0'>Dans l'application, ouvrez l'onglet <b>Jé</b>, puis <b>Mo an plas</b>, niveau Difficile. Chaque mot trouvé devient une carte de votre carnet.</p>", 'clair', 'font-size:12pt')
 + boite(12, 265, 186, 16, f"<h2>Une pause jeu, à deux</h2><p style='margin:0;font-size:11.8pt;line-height:1.2'>Dansez comme un animal du magazine. L'autre devine : {KR('Sé on krab !')} Puis on échange.</p>", 'jaune'))

# 21 le calendrier, 22 l'application : touches comptées par clavier.js
PHRASE = 'Mwen, sé tanbou-la an enmé !'
import agenda; agenda.brancher()
pages.append(agenda.page('b1-n03'))
pages.append(promo('b1-n03', 'place_victoire_haut_rare', 'Plumes ou ka ?<br>Répondez-lui.', 'Un clavier qui connaît les mots du kréyòl, et qui vous souffle la suite.',
    'Nina', svg('-16.5 -60 34 34', pp(NINA, 0, 0, 1)), f'<p class="kr">{kr("Ou pito plim oben tanbou ?")}</p>', kr('Mwen, sé') + ' <u>tan</u>',
    f'<p>Nina attend votre avis. Répondez-lui :</p><p>{KR(PHRASE)}</p><ol><li>Tapez les premières lettres.</li><li>Touchez le mot dès qu\'il apparaît.</li><li>Recommencez avec votre avis.</li></ol>', 17, PHRASE,
    "<p><b>Le mois prochain :</b> l'ananas, du champ à la boîte</p><p>famibelle.github.io/KreyolKeyb</p>", pos='50% 100%'))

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
CSS_B1 += '''.trou{display:inline-block;width:14mm!important;height:7mm!important;vertical-align:middle;margin:0 1mm}.quatre.petit>div{padding:2.6mm 5mm!important}.q1+.lig{min-height:10mm!important}.rep4 p{display:flex;gap:4mm;align-items:center;margin:0 0 2.2mm;font-size:14pt}.rep4 i{width:9mm;height:9mm;border:.45mm solid #4A4234;flex:none;background:#fff}
.marche{position:absolute;width:36.4mm;color:#fff;padding:3mm 3mm;box-sizing:border-box}.marche b{display:block;font-size:14.6pt;line-height:1.18}.marche small{display:block;font-size:11.6pt;line-height:1.2;margin-top:1.2mm;color:#fff}
.doux{width:100%;border-collapse:collapse;font-size:14.6pt}.doux th{text-align:left;font:700 15pt/1.2 Lora;background:var(--acc);color:#FFF8E6;padding:1.4mm 4mm}.doux td{width:50%;padding:1.7mm 4mm;border-bottom:.25mm solid var(--fil);line-height:1.2}.doux small{display:block;font-size:11.8pt;color:#4A4234}.doux s{color:#5A4B33}'''
SUITE = [('', ''), ('', ''), ('fontaine_marche', 'Lire'), ('mascarade', 'Discuter'), ('rue_schoelcher', 'Répondre'), ('tambours', 'Comprendre'), ('riviere_peres', 'Trier'), ('place_victoire', 'Nuancer'), ('datcha', 'Apaiser'), ('mascarade_rare', 'Lire'), ('tambours_rare', 'Répondre'), ('sofaia', 'Citer'), ('mamelles', 'Écrire'), ('mascarade', 'Regarder'), ('', 'Raconter'),
         ('grande_vigie', 'Planter'), ('sofaia', 'Observer'), ('tambours', 'Jouer'), ('tambours_tres_rare', 'Découvrir'), ('', 'Sortir'), ('', '')]
CSS_B1 += '.tria.court{gap:.6mm 8mm}.tria.court p{min-height:13.6mm}'
import adultes; adultes.CSS += CSS_B1
SUITE.insert(17, ('mascarade_tres_rare', 'Se souvenir'))
ecrire(ICI, pages, 'Klavyé Kréyòl B1, n° 3', SUITE, 'b1', range(1, 23))
