# L'atelier des magazines Klavyé Kréyòl

Trois séries pour adultes, seize pages A4 chacune : A1 (débuter), A2 (avancer), B1 (discuter). Le magazine est en français ; le kréyòl est ce qu'on apprend.

```bash
python3 magazine/fabriquer.py b1-n01          # construit, contrôle, et rend quatre planches à regarder
python3 magazine/fabriquer.py --site b1-n01   # la même chose, puis copie dans docs/magazine/ si tout passe
                                                   # et rend les seize pages en images pour docs/feuilleter.html
python3 magazine/a_relire.py                  # la liste des phrases à faire relire
```

- `<numéro>/construire.py` écrit les seize pages ; `adultes.py`, `commun.py`, `une.py`, `personnages.py` et `silhouettes.py` portent la mise en page, les vérifications et les dessins.
- `kr()` et `KR()` refusent un mot absent du dictionnaire, du corpus et des gloses. `cite()` refuse une citation qui n'est pas mot pour mot dans le corpus.
- `fabriquer.py` contrôle les textes qui débordent, l'EPUB (epubcheck), le nombre de pages et les codes à scanner.
- `node clavier.js "<phrase>" "<début>" <lettres> <image>` compte les touches sur le simulateur et photographie la barre. Un nombre de touches imprimé est toujours mesuré.
- `dessiner.sh` dessine paysages et cartes avec le code de l'application, puis `decors.py` les range dans `decors/`.
- `LIEUX.md` : la source de chaque fait. `A-RELIRE.md` : les phrases écrites pour le magazine.

Règles : une seule règle de langue par numéro, une solution pour chaque exercice, le lecteur est vouvoyé, aucun texte sous 7,5 points. Un nouveau numéro part d'une copie du précédent.

`index.html` et `sortie/` ne sont pas suivis : les fichiers publiés sont dans `docs/magazine/`.

La marche à suivre complète, du thème à la mise en ligne, est dans `.claude/skills/magazine/SKILL.md`.

L'ISSN, un par série, s'écrit une seule fois, dans `ISSN` de `commun.py` : il paraît alors sur la couverture et page 2. La demande est préparée dans `ISSN.md`.
