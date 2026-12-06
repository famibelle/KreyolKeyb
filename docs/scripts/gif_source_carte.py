# -*- coding: utf-8 -*-
"""Synthétise le GIF de la 26.1.0 : chaque carte dit d'où vient son sens.

La nouveauté ne bouge pas à l'écran. Au pied du panneau d'une carte, une ligne
de texte est apparue : le nom du dictionnaire d'où vient le sens, son adresse
et sa licence. Filmée sur un téléphone de 720 px et ramenée à la largeur d'une
colonne de lettre, cette ligne tombe à 4 px de haut et ne se lit plus. Le GIF
est donc **reconstruit** à partir de deux captures en résolution native,
recadrées serré sur le panneau, sans aucune réduction : un surligneur balaie la
ligne de source, puis la carte suivante arrive par la gauche comme sous le
doigt, et sa ligne à elle se surligne.

Les deux cartes ont été choisies pour ce qu'elles disent ensemble :

    manjé   Kreyolopedia · https://kreyolopedia.org · licence CC BY-SA 4.0
    linèt   Chalviraj Kréyòl Gwadloupéyen · https://chalviraj.com · CC BY-NC-SA 4.0

Deux dictionnaires, deux licences, et `linèt` n'aurait pas pu devenir une carte
le mois dernier : son sens n'existait pas dans l'application. Le glissement
horizontal n'est pas un effet de montage, c'est le geste réel : sur une carte
ouverte, un glissé fait défiler le paquet dans l'ordre de tri.

Captures sources, prises sur l'A21s (720 × 1600, build debug de la 26.1.0,
carnet de 51 cartes). Elles ne sont pas versionnées, le GIF produit l'est :

    source_carte_manje.png   la carte « manjé » ouverte
    source_carte_linet.png   la carte « linèt » ouverte, après un glissé

    python3 docs/scripts/gif_source_carte.py
    python3 scripts/tag_assets.py docs/Screenshots/nouveaute_26.1.0_source_carte.gif

Recette reprise du projet frère : palette à 160 couleurs en `stats_mode=diff`,
puis `paletteuse=dither=none:diff_mode=rectangle`, qui ne réencode que le
rectangle qui change. Sur une image presque fixe, c'est ce qui fait la
différence entre 40 ko et 800 ko.
"""
import os
import subprocess

from PIL import Image, ImageDraw

S = os.path.dirname(os.path.abspath(__file__))
CADRES = os.path.join(S, 'cadres-source-carte')
SORTIE = os.path.join(S, '..', 'Screenshots', 'nouveaute_26.1.0_source_carte.gif')
FPS = 10

# Le panneau de la carte, dans la capture de 720 × 1600 : de la plaque du mot
# au bas du panneau de texte. Les deux cartes ont la même géométrie interne,
# le même cadre sert donc aux deux.
CADRE = (88, 648, 632, 1062)

# Le surligneur : un jaune de marqueur posé par-dessus le texte, qui le laisse
# lisible. Le trait déborde un peu de la ligne, comme une main qui surligne.
JAUNE = (255, 214, 10, 84)
BORD = (214, 158, 0, 118)
DEBORD = 5

# Les lignes de source, en coordonnées de la capture entière.
LIGNES_MANJE = [(140, 996, 553, 1016)]
LIGNES_LINET = [(140, 938, 528, 958), (140, 958, 231, 978)]


def surligner(im, boite, avance):
    """La ligne surlignée de gauche à droite ; `avance` va de 0 à 1."""
    if avance <= 0:
        return im
    x0, y0, x1, y1 = boite
    x1 = x0 + (x1 - x0) * avance
    couche = Image.new('RGBA', im.size, (0, 0, 0, 0))
    ImageDraw.Draw(couche).rounded_rectangle(
        [x0 - DEBORD, y0 - DEBORD, x1 + DEBORD, y1 + DEBORD],
        radius=7, fill=JAUNE, outline=BORD, width=2,
    )
    return Image.alpha_composite(im, couche)


def vue(source, lignes, avances):
    """Le panneau recadré, avec ses lignes surlignées à l'avancement donné."""
    im = source
    for boite, avance in zip(lignes, avances):
        im = surligner(im, boite, avance)
    return im.convert('RGB').crop(CADRE)


def glissement(gauche, droite, part):
    """La carte suivante arrive par la droite, comme sous le doigt."""
    largeur = gauche.width
    decalage = round(largeur * part)
    im = Image.new('RGB', gauche.size)
    im.paste(gauche, (-decalage, 0))
    im.paste(droite, (largeur - decalage, 0))
    return im


manje = Image.open(os.path.join(S, 'source_carte_manje.png')).convert('RGBA')
linet = Image.open(os.path.join(S, 'source_carte_linet.png')).convert('RGBA')

plan = []


def tenir(im, secondes):
    plan.extend([im] * max(1, round(secondes * FPS)))


# 1. La carte « manjé », puis sa ligne de source qui se surligne.
tenir(vue(manje, LIGNES_MANJE, (0,)), 1.3)
for a in (0.3, 0.6, 0.85, 1.0):
    tenir(vue(manje, LIGNES_MANJE, (a,)), 0.09)
manje_fini = vue(manje, LIGNES_MANJE, (1,))
tenir(manje_fini, 2.0)

# 2. Le glissé : la carte suivante du paquet arrive.
linet_vierge = vue(linet, LIGNES_LINET, (0, 0))
for part in (0.12, 0.3, 0.52, 0.72, 0.87, 0.96):
    tenir(glissement(manje_fini, linet_vierge, part), 0.07)

# 3. La carte « linèt », et ses deux lignes de source.
tenir(linet_vierge, 1.0)
for a in (0.35, 0.7, 1.0):
    tenir(vue(linet, LIGNES_LINET, (a, 0)), 0.09)
for a in (0.5, 1.0):
    tenir(vue(linet, LIGNES_LINET, (1, a)), 0.09)
tenir(vue(linet, LIGNES_LINET, (1, 1)), 2.6)

os.makedirs(CADRES, exist_ok=True)
for f in os.listdir(CADRES):
    os.remove(os.path.join(CADRES, f))
for i, im in enumerate(plan):
    im.save(os.path.join(CADRES, 'f%03d.png' % i))
print(len(plan), 'cadres', plan[0].size)

pal = os.path.join(CADRES, 'palette.png')
subprocess.run(['ffmpeg', '-y', '-loglevel', 'error', '-framerate', str(FPS),
                '-i', os.path.join(CADRES, 'f%03d.png'),
                '-vf', 'palettegen=max_colors=160:stats_mode=diff', pal], check=True)
subprocess.run(['ffmpeg', '-y', '-loglevel', 'error', '-framerate', str(FPS),
                '-i', os.path.join(CADRES, 'f%03d.png'), '-i', pal,
                '-lavfi', 'paletteuse=dither=none:diff_mode=rectangle',
                '-loop', '0', SORTIE], check=True)
print(' ', os.path.normpath(SORTIE), os.path.getsize(SORTIE) // 1024, 'Ko')
