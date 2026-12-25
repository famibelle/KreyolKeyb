#!/usr/bin/env python3
"""Écrit la liste des numéros du magazine que l'application affiche.

L'application ne télécharge rien et ne demande aucune permission réseau :
elle **montre** les numéros parus et passe la main au navigateur pour lire ou
imprimer. Il lui faut donc deux choses dans ses actifs, et ce script les écrit
toutes les deux :

- ``assets/magazine.json``, la liste des numéros ;
- ``assets/magazine/<dossier>.webp``, leur couverture en vignette.

**La source est ``docs/feuilleter.html``**, pas un fichier tenu à la main :
sa table ``NUMEROS`` porte déjà la clé d'adresse, le titre d'affichage, le
dossier des pages et le nombre de pages, et le site la tient à jour à chaque
parution. Une liste que seul un pas séparé tiendrait à jour est une liste qui
vieillit : ``magazine/fabriquer.py --site`` appelle donc ce script.

Les vignettes sont réduites à 240 px de large : la couverture de la carte en
tête de l'écran fait 78 dp, soit 234 px sur un écran xhdpi. À cette taille les
douze couvertures pèsent environ 150 Ko, contre 15 à 22 Mo pour un seul PDF.

Usage : ``python3 scripts/generate_magazine_asset.py`` depuis la racine.
"""

import json
import re
import sys
from pathlib import Path

from PIL import Image

RACINE = Path(__file__).resolve().parent.parent
sys.path.insert(0, str(RACINE / 'magazine'))
from commun import parution  # le mois du numéro, le même que sur la couverture
FEUILLETER = RACINE / 'docs' / 'feuilleter.html'
COUVERTURES = RACINE / 'docs' / 'magazine'
ACTIFS = RACINE / 'android_keyboard' / 'app' / 'src' / 'main' / 'assets'

LARGEUR_VIGNETTE = 240
QUALITE = 72

NIVEAUX = {'a1': 'A1', 'a2': 'A2', 'b1': 'B1', 'hs': 'Spécial'}
TABLE = re.compile(r"var NUMEROS = \{(.*?)\n  \}", re.S)
ENTREE = re.compile(r"'?([a-z0-9-]+)'?\s*:\s*\['((?:[^'\\]|\\.)*)',\s*'([a-z0-9-]+)',\s*(\d+)\]")


def numeros():
    """Lit la table du site, dans son ordre : le plus récent d'abord."""
    html = FEUILLETER.read_text(encoding='utf-8')
    table = TABLE.search(html)
    if not table:
        sys.exit('NUMEROS introuvable dans docs/feuilleter.html')
    sortie = []
    for cle, titre, dossier, pages in ENTREE.findall(table.group(1)):
        serie, rang = dossier.split('-n')
        sortie.append({
            'id': dossier,
            'cle': cle,                       # l'ancre de feuilleter.html
            'niveau': NIVEAUX.get(serie, serie.upper()),
            'titre': titre.replace("\\'", "'"),
            'numero': '' if serie == 'hs' else f'n° {int(rang)} · {parution(dossier)}',
            'pages': int(pages),
        })
    return sortie


def vignette(dossier):
    """Réduit la couverture publiée ; renvoie son poids en octets."""
    source = COUVERTURES / f'klavye-kreyol-{dossier}-640.webp'
    if not source.exists():
        sys.exit(f'couverture absente : {source}')
    sortie = ACTIFS / 'magazine' / f'{dossier}.webp'
    sortie.parent.mkdir(parents=True, exist_ok=True)
    image = Image.open(source).convert('RGB')
    hauteur = round(image.height * LARGEUR_VIGNETTE / image.width)
    image.resize((LARGEUR_VIGNETTE, hauteur), Image.LANCZOS).save(
        sortie, 'WEBP', quality=QUALITE, method=6
    )
    return sortie.stat().st_size


def main():
    liste = numeros()
    poids = 0
    for n in liste:
        poids += vignette(n['id'])

    # Les couvertures d'un numéro retiré du site s'en vont avec lui.
    gardees = {n['id'] + '.webp' for n in liste}
    for f in (ACTIFS / 'magazine').glob('*.webp'):
        if f.name not in gardees:
            f.unlink()
            print(f'  retiré : {f.name}')

    (ACTIFS / 'magazine.json').write_text(json.dumps({
        'version': 1,
        'site': 'https://famibelle.github.io/KreyolKeyb/',
        'numeros': liste,
    }, ensure_ascii=False, indent=1) + '\n', encoding='utf-8')
    print(f'{len(liste)} numéros, vignettes : {poids // 1024} Ko '
          f'-> {ACTIFS.relative_to(RACINE)}/magazine.json')


if __name__ == '__main__':
    main()
