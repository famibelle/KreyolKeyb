"""L'avant-dernière page : le mois en un coup d'œil, et les rendez-vous à ne pas rater, chacun avec sa phrase en kréyòl.

Les trois séries d'un même mois ont les mêmes dates ; la phrase change avec le niveau (A1 : la dire ; A2 : inviter ; B1 : en discuter).
N'entre ici qu'une date sûre (calendrier, jour férié) ou annoncée par plusieurs sources : voir « Le calendrier » dans LIEUX.md.
Un spectacle vu sur un seul site n'y va pas. Les horaires ne s'impriment pas : ils changent.
"""
import calendar
from adultes import rub, boite, kr, svg
from commun import MOIS as NOMS

SEM = ['Lendi', 'Mawdi', 'Mèwkrédi', 'Jédi', 'Vandrèdi', 'Sanmdi', 'Dimanch']      # les formes du A1 n° 1, page 11
VERIFIE = '27 décembre 2026'
PASSE = "« En 2026 » : la date de 2027 n'est pas encore parue. "
# lunes : heure de la Guadeloupe (ephem, UTC-4). dates : (jours à marquer, étiquette, ce qui se passe, {série: (phrase, sens)}). communes : ce que les villes annoncent ; « en 2026 » quand la date de 2027 n'est pas parue.
MOIS = {
1: dict(pleine=22, nouvelle=7, feries=(1,), lieux=('les_saintes', 'ilet_gosier', 'pointe_chateaux'),
    communes="<p><b>Saint-François :</b> marché aux puces, le dimanche 3.</p><p><b>Terre-de-Bas et Marie-Galante :</b> parades le samedi 16.</p><p><b>Le Moule :</b> « Le Moule en héritage », des rencontres sur les traditions.</p><p><b>En mer :</b> les baleines à bosse sont là. Un souffle, un dos, puis la queue.</p>",
    dates=[
    ((1,), 'Ven 1', "<b>Jour de l'an.</b> Jour férié.", dict(a1=('Bon lanné !', 'Bonne année !'), a2=('Bon lanné ! Ou vlé vin manjé akaz ?', 'Bonne année ! Tu veux venir manger à la maison ?'), b1=('Ka ou vlé chanjé lanné-lasa ?', 'Que veux-tu changer cette année ?'))),
    ((3,), 'Dim 3', "<b>Le carnaval s'ouvre</b> à Pointe-à-Pitre, avec la parade des Rois.", dict(a1=('Annou gadé kannaval-la !', 'Allons regarder le carnaval !'), a2=('Ou vlé vin vwè kannaval-la èvè nou ?', 'Tu veux venir voir le carnaval avec nous ?'), b1=('Ès tout moun enmé kannaval ?', 'Est-ce que tout le monde aime le carnaval ?'))),
    ((6,), 'Mer 6', "<b>L'Épiphanie.</b> La galette se mange à la frangipane, ou à la goyave.", dict(a1=('On moso gato, souplé !', "Un morceau de gâteau, s'il te plaît !"), a2=('Ou ja manjé gato a gouyav ?', 'Tu as déjà mangé du gâteau à la goyave ?'), b1=('Ka ki pli bon : gouyav oben zanmann ?', "Qu'est-ce qui est meilleur : la goyave, ou l'amande ?"))),
    ((10, 17, 24, 31), 'Le dimanche', "<b>Les défilés.</b> Sainte-Anne le 10, Anse-Bertrand le 17, Les Abymes le 24, Capesterre-Belle-Eau le 31.", dict(a1=('Nou ka dansé !', 'Nous dansons !'), a2=('Ola défilé-la ka pasé ?', 'Où passe le défilé ?'), b1=('Kimoun ka nétwayé lari-la apré ?', 'Qui nettoie la rue après ?'))),
    ((), 'Fin janvier', "<b>La fête de Pombiray</b>, à Saint-François : une fête indienne, avec ses processions.", dict(a1=('Nou ka manjé ansanm.', 'Nous mangeons ensemble.'), a2=('Ou vlé vin manjé èvè nou ?', 'Tu veux venir manger avec nous ?'), b1=('Ki manjé ka fè-w sonjé fanmi a-w ?', 'Quel plat te fait penser à ta famille ?')))]),
2: dict(pleine=20, nouvelle=6, feries=(), lieux=('mascarade', 'rue_schoelcher', 'tambours'),
    communes="<p><b>Saint-François :</b> parade de nuit le lundi gras, en 2026.</p><p><b>Le Moule :</b> le carnaval défile aussi dans ses rues.</p><p><b>Vacances de carnaval :</b> du 6 au 22 février.</p><p><b>En mer :</b> c'est le carême, il pleut peu, et les baleines à bosse sont toujours là.</p>",
    dates=[
    ((6, 7), '6 et 7', '<b>Samedi :</b> les groupes à peaux, à Pointe-à-Pitre et à Sainte-Rose. <b>Dimanche gras :</b> le grand défilé de Pointe-à-Pitre.', dict(a1=('Mi bèl mas !', 'Quel beau masque !'), a2=('Nou ké vwè-w douvan légliz-la.', "On te verra devant l'église."), b1=('Ès fò péyé pou vwè défilé-la ?', 'Faut-il payer pour voir le défilé ?'))),
    ((8,), 'Lun 8', '<b>Lundi gras.</b> La parade de nuit, à Basse-Terre.', dict(a1=('Nou ka dansé oswè-la !', 'Nous dansons ce soir !'), a2=('Ou ka vini Bastè oswè-la ?', 'Tu viens à Basse-Terre ce soir ?'), b1=('Ès timoun pé dansé tout lannuit ?', 'Les enfants peuvent-ils danser toute la nuit ?'))),
    ((9,), 'Mar 9', '<b>Mardi gras.</b> Le grand défilé de Basse-Terre.', dict(a1=('Tout moun an lari-la !', 'Tout le monde est dans la rue !'), a2=('Mété on chapo wouj, é vini !', 'Mets un chapeau rouge, et viens !'), b1=('Poukwa dyab-la wouj ?', 'Pourquoi le diable est-il rouge ?'))),
    ((10,), 'Mer 10', '<b>Mercredi des Cendres.</b> En noir et blanc, on brûle Vaval.', dict(a1=('Ovwa, Vaval !', 'Au revoir, Vaval !'), a2=('An ké mété on wòb blan é nwè.', 'Je mettrai une robe blanche et noire.'), b1=('Poukwa nou ka pléré Vaval ?', 'Pourquoi pleurons-nous Vaval ?'))),
    ((14,), 'Dim 14', "<b>Le Moule se souvient.</b> En 1952, on y a tiré sur des grévistes de la canne.", dict(a1=('Nou ka sonjé.', 'Nous nous souvenons.'), a2=('Nou ké sonjé yo.', "Nous nous souviendrons d'eux."), b1=('Ès timoun konnèt istwa-lasa ?', 'Les enfants connaissent-ils cette histoire ?'))),
    ((21,), 'Dim 21', "<b>Journée de la langue maternelle</b>, partout dans le monde.", dict(a1=('An ka palé kréyòl.', 'Je parle kréyòl.'), a2=('Annou palé kréyòl tout jouné-la !', 'Parlons kréyòl toute la journée !'), b1=('Ès fò aprann kréyòl lékòl ?', "Faut-il apprendre le kréyòl à l'école ?")))]),
3: dict(pleine=22, nouvelle=8, feries=(28, 29), lieux=('grande_vigie', 'riviere_peres', 'petite_terre'),
    communes="<p><b>Le Gosier :</b> les Rondes du Gran Gouzié, à pied, à la nage ou à vélo (29 mars en 2026).</p><p><b>Le Moule :</b> sa fête du crabe, juste avant Pâques (28 mars en 2026).</p><p><b>D'île en île :</b> le Guadarun, à pied, du 27 mars au 4 avril.</p><p><b>Vacances de Pâques :</b> du 25 mars au 12 avril.</p><p><b>La nuit :</b> les tortues luths pondent. Ni lampe, ni bruit.</p>",
    dates=[
    ((4,), 'Jeu 4', '<b>La mi-carême.</b> Le carnaval revient un jour, en rouge et noir.', dict(a1=('Mété chimiz wouj a-w !', 'Mets ta chemise rouge !'), a2=('Ou ja ni chimiz wouj a-w ?', 'Tu as déjà ta chemise rouge ?'), b1=('Poukwa wouj é nwè ?', 'Pourquoi rouge et noir ?'))),
    ((8,), '8 au 31', '<b>Le Printemps des poètes.</b> Des lectures, des livres, des voix.', dict(a1=('An ka li.', 'Je lis.'), a2=('Li on poèm ban-mwen.', 'Lis-moi un poème.'), b1=('Ki poèm ou ka sonjé ?', 'De quel poème te souviens-tu ?'))),
    ((19,), 'Ven 19', "<b>La Saint-Joseph</b>, patron de Vieux-Habitants. La fête de la commune, elle, est en mai.", dict(a1=('Bon fèt a tout moun !', 'Bonne fête à tous !'), a2=('Ou vlé vin vwè légliz-la èvè mwen ?', "Tu veux venir voir l'église avec moi ?"), b1=('Ki fèt a komin ou pli enmé ?', 'Quelle fête de commune préfères-tu ?'))),
    ((26,), 'Ven 26', "<b>Vendredi saint.</b> Souvent chômé : cela dépend de l'employeur.", dict(a1=('Nou ka manjé pwason.', 'Nous mangeons du poisson.'), a2=('Ou ka travay vandrèdi ?', 'Tu travailles vendredi ?'), b1=('Ès tout moun dwèt rété san travay ?', 'Tout le monde doit-il rester sans travailler ?'))),
    ((28,), 'Dim 28', '<b>Pâques.</b> Le matété est sur la table, et Morne-à-l\'Eau annonce sa fête du crabe.', dict(a1=('Annou manjé krab !', 'Mangeons du crabe !'), a2=('Vin manjé matété akaz !', 'Viens manger le matété à la maison !'), b1=('Matété san krab, ès sé matété ?', 'Un matété sans crabe, est-ce un matété ?'))),
    ((29,), 'Lun 29', '<b>Lundi de Pâques.</b> Jour férié, et la plage est pleine.', dict(a1=('Nou ka bengné !', 'Nous nous baignons !'), a2=('Ou vlé vin bengné èvè nou ?', 'Tu veux venir te baigner avec nous ?'), b1=('Kimoun ka nétwayé plaj-la apré ?', 'Qui nettoie la plage après ?')))]),
4: dict(pleine=20, nouvelle=6, feries=(), lieux=('petite_terre', 'grande_anse', 'grand_cul_de_sac'),
    communes="<p><b>Le Moule :</b> visite guidée des moulins (25 avril en 2026), et marché aux puces (12 avril en 2026).</p><p><b>Le Gosier :</b> bal de quadrille (18 avril en 2026).</p><p><b>La nuit :</b> les tortues pondent sur les plages. Ni lampe, ni bruit.</p><p><b>En mai :</b> Petit-Canal ouvre la saison des fêtes de commune.</p>",
    dates=[
    ((4,), 'Dim 4', "<b>Fin du Guadarun</b>, la course à pied d'île en île.", dict(a1=('Annou kouri !', 'Courons !'), a2=('Ou vlé vin kouri èvè nou ?', 'Tu veux venir courir avec nous ?'), b1=('Poukwa moun ka kouri konsa ?', 'Pourquoi les gens courent-ils ainsi ?'))),
    ((12,), 'Lun 12', "<b>Retour à l'école</b>, après les vacances de Pâques.", dict(a1=('Lékòl ka koumansé.', "L'école commence."), a2=('Lévé ! Lékòl ja wouvè.', "Lève-toi ! L'école est déjà ouverte."), b1=('Ès timoun ka travay two bonnè ?', 'Les enfants travaillent-ils trop tôt ?'))),
    ((22,), 'Jeu 22', '<b>Journée de la Terre.</b> Un arbre, un jardin, une plage à nettoyer.', dict(a1=('Annou planté on pyébwa !', 'Plantons un arbre !'), a2=('Ou vlé planté on pyébwa èvè mwen ?', 'Tu veux planter un arbre avec moi ?'), b1=('Ka nou ké lésé ba timoun an nou ?', 'Que laisserons-nous à nos enfants ?'))),
    ((23,), 'Ven 23', "<b>Journée du livre et du droit d'auteur</b>, partout dans le monde.", dict(a1=('An ka li on liv.', 'Je lis un livre.'), a2=('Ki liv ou ka li ?', 'Quel livre lis-tu ?'), b1=('Ès ou ja li on liv an kréyòl ?', 'As-tu déjà lu un livre en kréyòl ?'))),
    ((30,), 'Ven 30', '<b>Journée du jazz.</b> Le ka y a sa place aussi.', dict(a1=('An enmé mizik.', "J'aime la musique."), a2=('Ou vlé vin kouté mizik ?', 'Tu veux venir écouter de la musique ?'), b1=('Ki mizik ka fè-w dansé ?', 'Quelle musique te fait danser ?')))]),
5: dict(pleine=20, nouvelle=6, feries=(1, 6, 8, 17, 27), lieux=('morne_a_l_eau', 'riviere_peres', 'fort_delgres'),
    communes="<p><b>Petit-Canal</b> ouvre la saison des fêtes, dans les premiers jours de mai.</p><p><b>Vieux-Habitants, Le Moule et Goyave :</b> tout le mois, des rencontres sur l'histoire et la mémoire.</p><p><b>Le Gosier :</b> fête du drapeau haïtien (18 mai en 2026).</p><p><b>Levez les yeux :</b> les flamboyants commencent à rougir.</p>",
    dates=[
    ((1,), 'Sam 1er', '<b>Fête du Travail.</b> Jour férié.', dict(a1=('Jòdila, an pa ka travay !', "Aujourd'hui, je ne travaille pas !"), a2=('Ou ka travay sanmdi ?', 'Tu travailles samedi ?'), b1=('Ka ou té ké chanjé an travay a-w ?', 'Que changerais-tu dans ton travail ?'))),
    ((6, 8), '6 et 8', "<b>L'Ascension</b>, le jeudi, puis la <b>victoire de 1945</b>, le samedi. Deux jours fériés.", dict(a1=('Annou ay bòdlanmè !', 'Allons au bord de la mer !'), a2=('Ou vlé vin manjé akaz jédi ?', 'Tu veux venir manger à la maison jeudi ?'), b1=('Kimoun an fanmi a-w ay fè lagè ?', 'Qui, dans ta famille, est parti à la guerre ?'))),
    ((16, 17), '16 et 17', "<b>La Pentecôte.</b> Le lundi est férié. D'habitude, Marie-Galante fête alors Terre de Blues.", dict(a1=('Nou ka rété kaz.', 'Nous restons à la maison.'), a2=('Annou ay an rivyè lendi !', 'Allons à la rivière lundi !'), b1=('On lendi san travay : ka ou ka fè ?', 'Un lundi sans travail : que fais-tu ?'))),
    ((27,), 'Jeu 27', "<b>Abolition de l'esclavage</b>, en 1848. Jour férié : cérémonies, chants et ka, au fort Delgrès et dans les communes.", dict(a1=('Nou ka sonjé.', 'Nous nous souvenons.'), a2=('Ou vlé vin kouté ka-la èvè nou ?', 'Tu veux venir écouter le ka avec nous ?'), b1=('Kijan ou ka rakonté sa ba timoun ?', 'Comment racontes-tu cela aux enfants ?'))),
    ((30,), 'Dim 30', '<b>La fête des mères.</b>', dict(a1=('Bon fèt, manman !', 'Bonne fête, maman !'), a2=('Manman, pa fè manjé jòdila !', "Maman, ne fais pas à manger aujourd'hui !"), b1=('Ka manman a-w montré-w ?', "Qu'est-ce que ta mère t'a appris ?")))]),
6: dict(pleine=18, nouvelle=4, feries=(), lieux=('ilet_gosier', 'riviere_peres', 'saut_lezarde'),
    communes="<p><b>Le Moule</b> est en fête : régates de la Saint-Jean, du 19 au 21 juin en 2026.</p><p><b>Port-Louis :</b> la fête commence les derniers jours du mois (26 juin en 2026).</p><p><b>Saint-François :</b> Rendez-vous aux jardins (6 juin en 2026).</p><p><b>Levez les yeux :</b> la saison des cyclones s'ouvre le 1er juin. Vérifiez vos réserves d'eau.</p>",
    dates=[
    ((5,), 'Sam 5', "<b>Journée mondiale de l'environnement.</b> Trois jours après, le 8, vient celle de l'océan.", dict(a1=('Fèmé robiné-la !', 'Ferme le robinet !'), a2=('Annou ay bò rivyè-la sanmdi !', 'Allons au bord de la rivière samedi !'), b1=('Ka ou ka fè pou pwotéjé dlo-la ?', "Que fais-tu pour protéger l'eau ?"))),
    ((20,), 'Dim 20', '<b>La fête des pères.</b>', dict(a1=('Bon fèt, papa !', 'Bonne fête, papa !'), a2=('Papa, vin manjé akaz dimanch !', 'Papa, viens manger à la maison dimanche !'), b1=('Ka papa a-w montré-w ?', "Qu'est-ce que ton père t'a appris ?"))),
    ((21,), 'Lun 21', "<b>Fête de la musique,</b> le premier jour de l'été. Des concerts gratuits dans beaucoup de communes.", dict(a1=('An ka chanté oswè-la !', 'Je chante ce soir !'), a2=('Annou kouté mizik ansanm oswè-la !', 'Allons écouter de la musique ensemble ce soir !'), b1=('Ki chanson timoun a-w dwèt konnèt ?', 'Quelle chanson tes enfants doivent-ils connaître ?'))),
    ((24,), 'Jeu 24', '<b>La Saint-Jean.</b> Baie-Mahault allume son bûcher, Le Moule sort ses flambeaux.', dict(a1=('Gadé, difé-la bèl !', 'Regarde, le feu est beau !'), a2=('Ou vlé vin vwè difé-la èvè nou ?', 'Tu veux venir voir le feu avec nous ?'), b1=('Ki fèt ou pa vlé pèd ?', 'Quelle fête ne veux-tu pas perdre ?'))),
    ((29,), 'Mar 29', "<b>Saint Pierre et saint Paul,</b> patrons de Deshaies. La commune est en fête jusqu'en juillet.", dict(a1=('Nou ka ay an fèt-la !', 'Nous allons à la fête !'), a2=('Ou ka vin an fèt-la èvè mwen ?', 'Tu viens à la fête avec moi ?'), b1=('Ès fèt a komin a-w chanjé ?', 'La fête de ta commune a-t-elle changé ?')))]),
}
FAIRE = dict(a1='Dites la phrase du jour, le jour même. Personne autour de vous ? Dites-la au miroir.', a2='Choisissez une date, et envoyez son invitation à quelqu\'un, au clavier ou de vive voix.', b1='Posez la question du jour à table. Donnez deux raisons, puis écoutez la réponse.')
SEUL = dict(a1='Phrase à dire', a2='Phrase pour inviter', b1='Question à poser')

def de(mois): return ("d'" if mois[0] in 'aeiouéo' else 'de ') + mois
def lune(x, y, pleine): return f'<circle cx="{x}" cy="{y}" r="1.35" fill="{"#FFE08A" if pleine else "#2E3560"}" stroke="{"#6E4E12" if pleine else "#fff"}" stroke-width=".35"/>'
def grille(m, an=2027):
    M = MOIS[m]; marque = {j for d in M['dates'] for j in d[0]}; L = 86 / 7; o = ''
    for c, s in enumerate(SEM): o += f'<text x="{c*L+L/2:.2f}" y="4" text-anchor="middle" font-size="2.75" font-weight="700" fill="#C41627">{kr(s)}</text>'
    sem = calendar.Calendar().monthdayscalendar(an, m); H = 52 / len(sem)
    for r, w in enumerate(sem):
        for c, j in enumerate(w):
            if not j: continue
            x, y = c * L, 6 + r * H; f = j in M['feries']; k = j in marque
            o += f'<rect x="{x+.5:.2f}" y="{y:.2f}" width="{L-1:.2f}" height="{H-1:.2f}" fill="{"#C41627" if k else "#fff"}" stroke="{"#8A1220" if k else "#CDBF9F"}" stroke-width=".35"/><text x="{x+L/2:.2f}" y="{y+H/2+1.3:.2f}" text-anchor="middle" font-size="4.7" font-weight="{700 if k or f else 400}" fill="{"#fff" if k else "#2B1C0A"}">{j}</text>'
            if j in (M['pleine'], M['nouvelle']): o += lune(x + L - 2.2, y + 1.7, j == M['pleine'])
    return svg('0 0 86 59', o, 'width:86mm;height:59mm')
def page(numero):
    serie, m = numero[:2], int(numero[-2:]) - 1; M = MOIS[m]; nom = NOMS[m - 1] if NOMS[0] == 'janvier' else NOMS[m]
    assert 'janvier février mars avril mai juin juillet août septembre octobre novembre décembre'.split()[m - 1] == nom, nom
    lignes = ''.join(f'<tr><td>{j}</td><td>{e}</td><td><b class="kr">{kr(p[serie][0])}</b><small>{p[serie][1]}</small></td></tr>' for _, j, e, p in M['dates'])
    titre = f'Le calendrier {de(nom)}'
    return (rub('À ne pas rater', titre, "Les rendez-vous du mois, et de quoi en parler. En rouge, les jours à retenir.").replace('@D@', M['lieux'][('a1', 'a2', 'b1').index(serie)])
        + f'<div class="b" style="left:12mm;top:56mm;width:86mm">{grille(m)}<p class="agl">{svg("-2 -2 4 4", lune(0, 0, True), "width:4mm;height:4mm")} pleine lune {svg("-2 -2 4 4", lune(0, 0, False), "width:4mm;height:4mm")} nouvelle lune</p></div>'
        + boite(106, 58, 92, 63, f'<h2>Dans les communes</h2>{M["communes"]}', 'jaune com', 'font-size:12pt;line-height:1.22')
        + f'<div class="b" style="left:12mm;top:129mm;width:186mm"><table class="ag"><tr><th>Quand</th><th>Quoi</th><th>{SEUL[serie]}</th></tr>{lignes}</table></div>'
        + boite(12, 254, 186, 27, f'<h2>À vous</h2><p style="margin:0">{FAIRE[serie]}</p><p style="margin:1.4mm 0 0;font-size:10pt;line-height:1.2;color:#4A4234">Dates vérifiées le {VERIFIE}. {PASSE if "en 2026" in M["communes"] else ""}Demandez le jour, l\'heure et le lieu à la mairie avant de partir.</p>', 'clair', 'font-size:12.8pt;line-height:1.25'))
CSS = '''
.page .b.serre .som{padding:1.55mm 0!important;min-height:0;align-items:baseline}.page .b.serre .som>b{font-size:15pt;line-height:1;height:auto}.page .b.serre .som div{display:block;line-height:1.2}.page .b.serre .som strong{display:inline;font-size:12.4pt}.page .b.serre .som div span{display:inline;font-size:11.2pt;margin-left:2.4mm;padding:0}
.page .b.quinze .som{padding:1.4mm 0!important}
.ag{width:100%;border-collapse:collapse;font-size:12.6pt;line-height:1.2}.ag th{text-align:left;font-size:10.6pt;color:#4A4234;padding:0 0 1mm}.ag td{border-top:.25mm solid var(--fil);padding:1.6mm 3mm 1.6mm 0;vertical-align:middle;height:18.6mm}.ag td:nth-child(1){width:27mm;font:700 14.5pt/1.1 Lora;color:var(--acc)}.ag td:nth-child(2){width:80mm}.ag td:nth-child(3){font-size:13.6pt}.ag small{display:block;font-size:11.4pt}
.com p{margin:0 0 1.3mm!important}
.agl{display:flex;align-items:center;gap:1.6mm;font-size:10.6pt;margin:1mm 0 0}.agl svg:nth-of-type(2){margin-left:4mm}
'''
def brancher():
    import adultes
    adultes.CSS += CSS
