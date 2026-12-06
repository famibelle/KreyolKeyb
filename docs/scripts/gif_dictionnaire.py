# -*- coding: utf-8 -*-
"""Synthétise le GIF de la 26.1.0 : l'onglet Dictionnaire traduit 3 353 mots.

Le mouvement est reconstruit à partir de quatre captures en résolution native
plutôt que filmé, pour deux raisons. La première est la lisibilité : ramené à
la largeur d'une colonne de lettre, un téléphone de 720 px rend la ligne de
source illisible, alors qu'un recadrage sous la barre d'onglets tient à 480 px
sans presque rien perdre. La seconde est l'appareil : l'A21s est partagé avec
une autre session, et son clavier par défaut n'est pas le nôtre. Les états se
posent ici avec `input text`, qui écrit dans le champ sans passer par aucun
clavier, et la frappe se raconte par la succession des états.

Ce que le GIF montre, dans l'ordre :

    « se »                 40 résultats, dont sé « c'est, ce sont »
    le doigt               se pose sur sé
    la fiche de sé         qui monte du bas, et sa ligne SOURCE surlignée

Le champ vide et la première lettre ont été retirés du montage : ils ouvraient
la boucle sur un écran presque blanc, et les deux choses qu'ils apportaient,
le total de mots traduits et les trois dictionnaires cités, sont déjà dits
ailleurs dans la lettre. Leurs captures restent, le montage peut les reprendre.

`sé` est le mot de l'édition de décembre : troisième mot le plus fréquent du
kréyòl, sans aucune traduction jusqu'à la 26.1.0, glosé par Chalviraj seul.

Captures sources, prises sur l'A21s (720 × 1600, build debug de la 26.1.0).
Elles ne sont pas versionnées, le GIF produit l'est :

    source_dico_0.png  l'onglet Dictionnaire, champ vide
    source_dico_1.png  « s » tapé
    source_dico_2.png  « se » tapé, la liste des résultats
    source_dico_3.png  la fiche de « sé » ouverte

    python3 docs/scripts/gif_dictionnaire.py
    python3 scripts/tag_assets.py docs/Screenshots/nouveaute_26.1.0_dictionnaire.gif
"""
import os
import subprocess

from PIL import Image, ImageDraw

S = os.path.dirname(os.path.abspath(__file__))
CADRES = os.path.join(S, 'cadres-dictionnaire')
SORTIE = os.path.join(S, '..', 'Screenshots', 'nouveaute_26.1.0_dictionnaire.gif')
FPS = 10

# Sous la barre d'onglets, au-dessus de la barre de navigation du téléphone.
CADRE = (0, 568, 720, 1448)
LARGEUR = 480

# La rangée « sé » dans la liste des résultats, et la ligne SOURCE de sa fiche,
# en coordonnées de la capture entière (relevées par `uiautomator dump`).
RANGEE_SE = (360, 916)
LIGNE_SOURCE = (40, 1215, 680, 1254)

JAUNE = (255, 214, 10, 84)
BORD = (214, 158, 0, 118)
DEBORD = 6

# Le disque du doigt, repris du projet frère : il dit où l'on touche.
DOIGT = (122, 29, 56, 74)
DOIGT_BORD = (84, 20, 38, 200)


def charger(nom):
    return Image.open(os.path.join(S, nom)).convert('RGB')


def encre(im, boite):
    """Les bornes réelles du texte dans `boite` : la ligne SOURCE est alignée à
    gauche dans un bloc pleine largeur, surligner le bloc déborderait."""
    x0, y0, x1, y1 = boite
    zone = im.crop(boite).convert('L')
    gauche, droite, haut, bas = x1, x0, y1, y0
    for y in range(zone.height):
        for x in range(zone.width):
            if zone.getpixel((x, y)) < 150:
                gauche = min(gauche, x0 + x); droite = max(droite, x0 + x)
                haut = min(haut, y0 + y); bas = max(bas, y0 + y)
    return (gauche, haut, droite, bas)


def surligner(im, boite, avance):
    if avance <= 0:
        return im
    x0, y0, x1, y1 = boite
    x1 = x0 + (x1 - x0) * avance
    couche = Image.new('RGBA', im.size, (0, 0, 0, 0))
    ImageDraw.Draw(couche).rounded_rectangle(
        [x0 - DEBORD, y0 - DEBORD, x1 + DEBORD, y1 + DEBORD],
        radius=8, fill=JAUNE, outline=BORD, width=2)
    return Image.alpha_composite(im.convert('RGBA'), couche).convert('RGB')


def doigt(im, centre, force):
    x, y = centre
    r = 34 * (0.74 + 0.34 * force)
    couche = Image.new('RGBA', im.size, (0, 0, 0, 0))
    ImageDraw.Draw(couche).ellipse([x - r, y - r, x + r, y + r],
                                   fill=DOIGT, outline=DOIGT_BORD, width=3)
    return Image.alpha_composite(im.convert('RGBA'), couche).convert('RGB')


def haut_de_fiche(im):
    """Le bord supérieur de la fiche : la première rangée claire sous le voile.

    La recherche s'arrête au bas du cadre : sous lui vient la barre de
    navigation du téléphone, sombre, qui ferait rendre la toute dernière rangée.
    """
    for y in range(CADRE[3] - 8, 600, -1):
        if im.getpixel((6, y))[0] < 180:
            return y + 1
    return 678


def vue(im):
    im = im.crop(CADRE)
    hauteur = round(im.height * LARGEUR / im.width)
    return im.resize((LARGEUR, hauteur), Image.LANCZOS)


vide, une, deux, fiche = (charger('source_dico_%d.png' % i) for i in range(4))
HAUT_FICHE = haut_de_fiche(fiche)
BOITE_SOURCE = encre(fiche, LIGNE_SOURCE)


def montee(part):
    """La fiche monte du bas, et le fond s'assombrit derrière elle."""
    fond = Image.blend(deux, Image.new('RGB', deux.size, (0, 0, 0)), 0.45 * part)
    panneau = fiche.crop((0, HAUT_FICHE, fiche.width, fiche.height))
    fond.paste(panneau, (0, round(HAUT_FICHE + (fiche.height - HAUT_FICHE) * (1 - part))))
    return fond


plan = []


def tenir(im, secondes):
    plan.extend([im] * max(1, round(secondes * FPS)))


tenir(vue(deux), 1.9)
for f in (0.4, 1.0, 0.55):
    tenir(vue(doigt(deux, RANGEE_SE, f)), 0.1)
for part in (0.18, 0.42, 0.66, 0.85, 0.96):
    tenir(vue(montee(part)), 0.07)
fiche_nue = vue(fiche)
tenir(fiche_nue, 1.1)
for a in (0.35, 0.7, 1.0):
    tenir(vue(surligner(fiche, BOITE_SOURCE, a)), 0.09)
tenir(vue(surligner(fiche, BOITE_SOURCE, 1)), 2.6)

os.makedirs(CADRES, exist_ok=True)
for f in os.listdir(CADRES):
    os.remove(os.path.join(CADRES, f))
for i, im in enumerate(plan):
    im.save(os.path.join(CADRES, 'f%03d.png' % i))
print(len(plan), 'cadres', plan[0].size, 'fiche à y =', HAUT_FICHE, 'source', BOITE_SOURCE)

pal = os.path.join(CADRES, 'palette.png')
subprocess.run(['ffmpeg', '-y', '-loglevel', 'error', '-framerate', str(FPS),
                '-i', os.path.join(CADRES, 'f%03d.png'),
                '-vf', 'palettegen=max_colors=160:stats_mode=diff', pal], check=True)
subprocess.run(['ffmpeg', '-y', '-loglevel', 'error', '-framerate', str(FPS),
                '-i', os.path.join(CADRES, 'f%03d.png'), '-i', pal,
                '-lavfi', 'paletteuse=dither=none:diff_mode=rectangle',
                '-loop', '0', SORTIE], check=True)
print(' ', os.path.normpath(SORTIE), os.path.getsize(SORTIE) // 1024, 'Ko')
