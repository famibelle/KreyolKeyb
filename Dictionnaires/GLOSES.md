# Traduction française des mots kréyòl

Ce document couvre `creole_translations.json`, la table qui permet à l'onglet
Dictionnaire et aux quatre jeux de dire ce qu'un mot veut dire. Il complète
`generate_translations.py` et `gloses_source.py`, qui portent le détail
technique.

## Les sources et leur licence

| Source | Ce qu'elle apporte | Licence |
|---|---|---|
| [Chalviraj](https://chalviraj.com) | 11 560 mots et 14 930 sens, l'essentiel de la table | CC BY-**NC**-SA 4.0 |
| [Kreyolopedia](https://kreyolopedia.org) | fiches écrites à la main, sourcées, avec phonétique et exemples | CC BY-SA 4.0 |
| [Wiktionnaire](https://fr.wiktionary.org) | le volume, par deux chemins distincts | CC BY-SA 4.0 |

**Chalviraj est dans un actif à part**, `creole_gloses_chalviraj.json`, produit
par `generate_gloses_chalviraj.py`. Ce n'est pas un choix d'architecture : la
table ci-dessous est un dérivé CC BY-SA, et CC BY-SA interdit d'y ajouter la
restriction NC. Chaque fichier porte donc sa licence et son attribution, et
l'affichage réunit les trois crédits, **Chalviraj en tête** puisqu'elle
fournit 2 248 des 2 870 mots du clavier glosés. Sa clause 3 demande en outre
que la mention paraisse là où la donnée s'affiche : c'est ce que font la
ligne SOURCE de la fiche et le pied du panneau de la carte, qui citent la
source du mot en entier, nom, adresse **et licence** (« Chalviraj Kréyòl
Gwadloupéyen · https://chalviraj.com · CC BY-NC-SA 4.0 »). La carte se partage
en image, donc la citation doit voyager sur le dessin lui-même ; elle est lue
dans le champ `attribution` de l'actif, jamais réécrite dans le code.

**Les deux dernières sont en CC BY-SA 4.0**, donc combinables entre elles, et
cela emporte deux obligations sur la table qu'elles produisent :

- **Citer les sources.** L'attribution voyage dans l'actif (champ
  `attribution`), s'affiche en pied de l'onglet Dictionnaire, et chaque entrée
  porte le code de la source qui l'a fournie (`K`, `W` ou `T`). Le workflow
  `build-apk.yml` refuse de construire un APK si le champ a disparu.
- **Partager à l'identique.** `creole_translations.json` est un dérivé de
  contenus en CC BY-SA : il se rediffuse sous la même licence. Cela porte sur
  **ce fichier**, pas sur le code de l'application, qui reste une œuvre
  distincte le lisant à l'exécution.

Ce qui n'a **pas** été retenu, et pourquoi :

- les dictionnaires de référence (Ludwig, Montbrand, Poullet, Telchid, chez
  Jasor ; Orphie ; Karthala) sont sous droit d'auteur ;
- [Diko Kréyol](https://www.diko-kreyol.com) n'annonce aucune licence de
  réutilisation ;
- data.gouv.fr ne publie aucun lexique créole ;
- `POTOMITAN/PawolKreyol-gfc`, le corpus du projet, n'a que deux colonnes,
  `Source` et `Texte` : pas une ligne de français en face.

## Les trois chemins d'une glose

Le générateur les essaie dans cet ordre, et s'arrête au premier qui répond.

1. **`K` — Kreyolopedia.** Filtrée sur `variante_code == "gp"` et
   `statut == "valide"`. Vingt et un mots au 5 septembre 2026, dont neuf que le
   Wiktionnaire n'a pas. Ce sont les seules entrées à porter une prononciation
   et des exemples.
2. **`W` — la page guadeloupéenne du Wiktionnaire.** Les lignes `#` de la
   section `== {{langue|gcf}} ==`, le wikitexte nettoyé. 349 entrées.
3. **`T` — l'inversion des sections « Traductions ».** 884 pages *françaises*
   citent une forme guadeloupéenne ; on retourne la paire. C'est le seul chemin
   qui atteint `moun` : le mot n'a pas de page à lui, mais la page « personne »
   le donne en traduction. Ce chemin fournit à lui seul les deux tiers de la
   table.

**`P` : une glose corrigée à la main** (`CORRECTIONS` dans
`generate_translations.py`). Elle passe avant les trois sources et n'a pas
d'article à ouvrir. Réservée aux erreurs avérées : `chivé` était glosé « VIH ».

## Ce que la table couvre, et ce qu'elle ne couvrira pas

1 145 formes glosées. Elles couvrent **622 des 5 296 mots du dictionnaire du
clavier**, soit **42 % des occurrences du corpus**.

Ce chiffre se mesure avec le repli d'accents, parce que c'est ainsi que
`TranslationDictionary` cherche : sur les clés exactes on n'en compte que 513,
soit 36 %, et l'on manque les 109 formes que le repli rattrape (`kòlè` trouve
`kolé`, `evè` trouve `èvè`). Les formes restantes sont des mots que le corpus
n'a jamais employés : elles ne servent qu'à la recherche, les jeux ne tirant
que dans le dictionnaire.

À titre de comparaison, le clavier luxembourgeois qui partage cette base de
code glose 55 % de ses formes et 90 % de ses occurrences, à partir d'une source
unique et officielle publiée en CC0. **Ce plafond-là n'est pas atteignable en
kréyòl aujourd'hui**, et l'écart ne se comblera pas en changeant ce script : il
se comblera quand les sources grandiront.

Trois limites qu'il faut connaître avant de conclure à un bug :

- **`sé`, troisième mot le plus fréquent du kréyòl, n'est glosé nulle part.**
  Ni Kreyolopedia ni le Wiktionnaire ne le traitent. Il ne manque rien au
  script.
- **Une glose peut être exacte et hors sujet.** `si` ne remonte que par la page
  française « acide », qui est bien un de ses sens ; ce n'est pas celui que le
  corpus emploie. On ne réécrit pas les sources.
- **Un mot glosé par lui-même est écarté.** La page `pou` du Wiktionnaire ne
  connaît que l'insecte, donc « pou → pou ». C'est exact et sans intérêt, et
  dans un onglet qui s'appelle Dictionnaire cela se lit comme une panne. Sept
  formes sont dans ce cas ; celles qu'une autre source rattrape reviennent par
  elle.

## La table Chalviraj

`generate_gloses_chalviraj.py` consomme le dictionnaire **et** la table
CC BY-SA : il tourne après `generate_translations.py`, et ne vient que
combler ses trous. Mesuré le 5 décembre 2026 : 2 208 formes livrées, le
dictionnaire du clavier passant de 622 mots glosés et 42 % des occurrences à
2 870 et 86 %, et le vivier des grilles de 563 formes à environ 2 780.

```bash
cd Dictionnaires
python generate_gloses_chalviraj.py            # clé dans CHALVIRAJ_API_KEY ou .env
python generate_gloses_chalviraj.py --strict   # refuse le cache et moins de 2 000 formes
python generate_gloses_chalviraj.py --hors-ligne
```

Trois règles de reprise, chacune mesurée, chacune gardant autre chose :

- **Le repli d'accents ne donne jamais sa glose à une graphie nue.** `manje`
  plié trouve `manjé` ; l'écrire dans la table en ferait une forme glosée pour
  elle-même, et `AccentRestoration` s'abstient devant celles-là. Le clavier
  cesserait de corriger `manje` en `manjé`, 64 occurrences du corpus contre 1.
  Sans la garde : 87 formes nues bloquantes contre 8 avant. Avec : 7, toutes
  des correspondances exactes, aucune ne changeant de comportement.
- **On ne saute que ce que la première table glose exactement.** Elle ne glose
  pas `sé` mais glose `sè`, qui plie sur la même clé : sauter au repli
  laisserait le troisième mot le plus fréquent du kréyòl sur « sœur ».
- **Les noms propres restent dehors**, le temps que le filtre descende du côté
  du tirage des jeux : Chalviraj glose `gwadloup`, et la glose était jusqu'ici
  la seule barrière. `NOMS_PROPRES` a quitté `generate_crossword.py` pour
  `gloses_source.py`, partagée par les trois générateurs.

### Les cinq champs repris le 2026-12-06

Le propriétaire a confirmé ce jour-là que l'accord de l'auteur couvre
l'export entier. Le générateur en tire donc, en plus de la glose :

| Champ | Ce qu'il porte | Livré |
|---|---|---|
| `ex` | la phrase d'exemple **et sa traduction** | 131 phrases sur 87 mots |
| `v` | les mots voisins (synonymes de la source) | 1 123 mots |
| `va` | les autres graphies de l'entrée | 386 mots |
| `fr` | les clés de recherche françaises | 1 197, dont 350 d'un seul mot |
| `n` / `ul` | la nature du mot et son registre | rares, 5 % des mots |

Trois précautions, chacune pour une raison vue sur pièces :

- **Les exemples sont filtrés, pas pris en bloc.** Le champ `examples` sert
  aussi de rangement aux sous-entrées : `sa` y donne « Sa-w » / « le tien »,
  `kou` y donne « Koudaché » / « Mouvement saccadé… ». Une phrase doit tenir
  **4 à 14 mots kréyòl** (la bande mesurée pour la carte), sa traduction au
  moins **3 mots français**, et elle doit **contenir le mot** qu'elle
  illustre. La première condition fait presque tout le travail.
- **La nature est traduite.** L'export l'écrit en kréyòl (`non`, `vèb`,
  `adjektif`) ; affiché tel quel sous un mot, « non » se lirait comme une
  négation. Une étiquette hors de la table connue est abandonnée plutôt que
  devinée : `lòd`, vue une fois, serait une devinette. Cela ne ressuscite pas
  `Armorial.natureDe` pour autant, 136 mots sur 2 850 ne partitionnent pas un
  blason.
- **Une variante ne dit rien de la norme orthographique.** Sur 2 092 couples,
  **33** seulement ne diffèrent que par les accents ; le reste est d'une autre
  nature (`latansyon` pour `atansyon`). L'écran les présente donc sous
  « aussi écrit », sans jamais désigner la bonne graphie.

### La section `complements`

Un mot que la table CC BY-SA glose déjà ne reçoit jamais la glose de
Chalviraj, et il perdait avec elle **tout le reste** de sa fiche : `manjé` est
glosé par Kreyolopedia et illustré par Chalviraj, et les deux tiers des
phrases et des voisins tombaient ainsi. Ces 384 entrées-là n'ont pas de `g` et
vivent hors de `translations`, dans une section `complements` : le simulateur
du site et les générateurs qui lisent ce fichier comptent les clés de
`translations` pour des mots glosés, et une entrée sans glose y passerait pour
un trou plutôt que pour un supplément.

Conséquence d'affichage, et c'est une obligation plus qu'un détail : une fiche
peut montrer **deux licences à la fois**, la glose sous CC BY-SA et la phrase
sous CC BY-NC-SA. Chaque phrase porte donc le nom de sa source sous elle, sauf
quand la glose vient déjà de là, où la ligne SOURCE suffit.

`GlosesChalvirajAssetTest` verrouille la licence annoncée, l'attribution, le
volume, le code de source `C`, l'adresse de fiche par mot, l'absence de
doublon avec la première table, et la non-régression de la restauration des
accents en appelant la vraie règle.

## Lancer la régénération

```bash
cd Dictionnaires
python generate_translations.py --strict
```

Le script **consomme** `creole_dict.json` et n'y ajoute aucun mot : il doit
tourner **après** `KreyolComplet.py`, comme `generate_cloze.py`.

- `--strict` refuse le cache : les deux sources doivent répondre. C'est le mode
  à employer à la main, jamais en CI.
- `--hors-ligne` force le cache, pour mettre au point sans rappeler 900 pages.
- Sans option, le script tente le réseau et se replie sur le cache, et si le
  cache n'existe pas non plus, **il ignore la source** au lieu de s'arrêter.
  C'est ce que fait la CI, dont le disque est neuf à chaque exécution, donc
  sans cache : le 5 septembre 2026, un simple délai d'attente dépassé chez
  Kreyolopedia a fait échouer le build du tag v16.0.0.
- Ce que la chaîne doit refuser, c'est un **actif tronqué**, pas une requête
  ratée, et le volume s'en charge mieux qu'un `try` : sans Kreyolopedia la
  table tombe de 1 145 à 1 136 formes (neuf perdues, le Wiktionnaire couvrant
  douze des vingt et une autres) et le build reste vert ; sans le Wiktionnaire
  elle tombe à 21, sous le plancher de 800 de l'étape *Verify Generated
  Assets*, et le build s'arrête comme il doit. `--strict` garde le
  comportement d'origine, une source manquante y est fatale.

Le cache vit dans `Dictionnaires/gloses_data/`, hors du dépôt.

## Élargir la couverture

Par ordre de rendement mesuré, et non d'effort :

1. **Contribuer au Wiktionnaire.** Une page guadeloupéenne créée, c'est une
   glose de plus au prochain build, sans une ligne de code. Ajouter
   `{{trad|gcf|…}}` à une page française coûte encore moins.
2. **Contribuer à Kreyolopedia**, qui donne en plus la prononciation et les
   exemples affichés dans la fiche.
3. **Ouvrir la variante martiniquaise** (`variante_code == "mq"` chez
   Kreyolopedia, `Catégorie:créole martiniquais` au Wiktionnaire, 235 pages).
   Écartée pour l'instant : les deux langues sont proches, mais leurs graphies
   divergent assez pour qu'une glose empruntée se lise comme une faute. Ce
   serait un arbitrage linguistique, pas un réglage de script.
