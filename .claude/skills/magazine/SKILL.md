---
name: magazine
description: Créer, modifier ou publier un numéro du magazine Klavyé Kréyòl, le mensuel gratuit pour apprendre le kréyòl guadeloupéen (16 pages A4 en français, PDF, EPUB et version à feuilleter en ligne), dans ses trois séries pour adultes, A1, A2 et B1. Du thème à la mise en ligne, avec les commandes qui cherchent les phrases, dessinent les lieux et les cartes, fabriquent et contrôlent. À utiliser dès que Medhi parle du magazine, d'un nouveau numéro, d'une page, de la couverture, des personnages, des bulles, de la carte du numéro, de feuilleter le magazine, ou de la page « Vos magazines » du site.
---

# Le magazine Klavyé Kréyòl

Trois séries mensuelles, gratuites, de 18 à 22 pages A4 (numéros de janvier 2027 : 20 pour l'A1, 22 pour l'A2 et le B1 ; B1 n° 1 : 20) : `a1-n01` (débuter), `a2-n01` (avancer), `b1-n01` (discuter). Un numéro est un dossier `magazine/<numéro>/` dont `construire.py` écrit toutes les pages. Le n° 1 de chaque série est le modèle : l'ouvrir et regarder son PDF avant d'écrire.

Le magazine est en français ; le kréyòl est ce qu'on apprend. Lire `docs/CLAUDE.md` avant de toucher au site.

## 1. « Fais-moi un numéro » : la marche à suivre

Ne poser qu'une question, et seulement si la réponse manque : **la série et le thème**. Sans thème, prendre celui que le numéro précédent annonce en page 16 : `grep -o "Le mois prochain.\{0,45\}" magazine/*/construire.py`. Pour les n° 2 : « à table ! » (A1), « chez le médecin » (A2), « le travail » (B1). Si Medhi en veut un autre, lui signaler que l'annonce est parue. Chaque numéro annonce le suivant.

1. **Copier le numéro précédent**, sans ses fichiers produits :
   ```bash
   cd magazine && mkdir a1-n02 && cp -r a1-n01/{construire.py,numero.json,appli,cartes} a1-n02/
   grep -n "n° 1\|N° 1\|n01" a1-n02/construire.py a1-n02/numero.json      # tout ce qui porte l'ancien numéro
   ```
   Changer chaque ligne trouvée, y compris le premier argument de `promo()`, qui sert à compter les installations.
2. **Chercher la matière** (§ 3) avant d'écrire une seule phrase en kréyòl.
3. **Écrire le chemin de fer** : 16 lignes, une par page. Garder les rubriques de la série (§ 2), changer le contenu, varier au moins un jeu.
4. **Choisir la carte et son lieu** (§ 4).
5. **Réécrire `construire.py`** page par page, puis `python3 magazine/fabriquer.py a1-n02`. Le script refuse le numéro tant qu'une page ressemble à celle du précédent.
6. **Regarder les quatre planches** dont il donne le chemin, en entier, puis les bulles et les mains en gros plan (§ 6). Un contrôle réussi ne dit pas que la page est belle.
7. **Refaire la liste à relire** : `python3 magazine/a_relire.py`.
8. **Montrer** le PDF à Medhi, avec ce qui reste à relire.
9. **Publier seulement après son accord** (§ 8).

Pour un changement de style, montrer une seule page avant de la décliner dans les autres séries.

## 2. Ce que contient un numéro

| Page | A1 | A2 | B1 |
|---|---|---|---|
| 1 | Couverture | idem | idem |
| 2 | Édito, sommaire, mentions légales | idem | idem |
| 3 | Premiers mots | Une invitation | Six phrases d'auteurs |
| 4 et 5 | Une scène en six cases | Une scène en six cases | Pour ou contre, répondre |
| 6 | **La règle du numéro** | idem | idem |
| 7 et 8 | Verbes, compter | Raconter, comparer | Relier, demander poliment |
| 9 et 10 | La grande image, puis les réponses | Le jeu de l'oie, puis les règles et les réponses | Le bon ton, puis la lecture |
| 11 à 13 | L'heure, lecture, questions | Météo, lecture, questions | Questions, orthographe, écrire |
| 14 | Mots croisés et solutions | idem | idem |
| 15 | **La carte du numéro et son lieu** | idem | idem |
| Avant-dernière, dès le n° 2 | **Le calendrier du mois**, une phrase à dire | une phrase pour inviter | une question à poser |
| Dernière | **Notre application**, le défi du mois | idem | idem |

La liste exacte est la variable `SOM` de chaque `construire.py`, à tenir à jour avec les titres.

- **« An tan lontan » : une page dans chaque numéro, dans les trois séries, à partir du n° 2.** Elle explique la vie en Guadeloupe à cette époque, à partir du thème du mois : qui faisait quoi, avec quels outils, comment on mangeait, circulait, travaillait. Les mots viennent ensuite. Une scène dessinée, un encadré « La vie en ce temps-là », un objet ou un geste expliqué, un exercice. Le sujet du mois est dans `PROGRAMME-2027.md`, le modèle est la page 11 de `a1-n02`. Chaque fait a sa source dans `LIEUX.md`. La peine du travail se dit, sans la montrer comme un décor. **Dans les trois numéros 1 (18 pages) et le spécial (9 pages), c'est une double page**, ajoutée par `double()` de `antan.py` : à gauche on regarde les vraies photos, à droite on comprend et on s'exerce avec la règle du numéro. `python3 magazine/carte_postale.py` redresse une photo du livre. **La source est d'abord le livre que Medhi a donné**, *Scènes des Antilles antan lontan* (HC Éditions, 2009), en sept PDF : relire ses pages avant d'écrire, en tirer la scène, les objets, les gestes et l'explication, et le citer au bas de la page. Internet ne sert qu'à compléter. **Les textes et la mise en page du livre sont protégés** : redire les faits avec nos mots. **Les cartes postales, elles, s'impriment** (Medhi, 24 décembre 2026) quand elles sont dans le domaine public : photographe mort depuis plus de 70 ans (Phos, Edmond Littée, 1931), ou carte publiée depuis plus de 70 ans sans photographe connu (« La Guadeloupe illustrée », 1907 à 1910). Chercher le nom avant, noter la série et le numéro dans `LIEUX.md`, les créditer sur la page, garder une légende respectueuse et laisser de côté les enfants nus et les « types » coloniaux. Une ou deux photos par rubrique, avec `photo()`, redressées depuis le PDF ; le dessin reste à côté. Les personnages en pied et leurs charges sont dans `antan.py`. Si les PDF ne sont plus là, les redemander.
- **« La plante du mois », « L'animal du mois » et « La date du mois » reviennent chaque mois** depuis le A1 n° 2 : deux pages après « An tan lontan », donc 18 pages (`"pages": 18` dans `numero.json`, `numeros=range(1, 19)` dans `ecrire()`). Dessins dans `nature.py` et `kannaval.py`, jamais d'yeux sur l'animal.
- **« Mémoire du pays » (une page) et « Le saviez-vous ? » (un encart), dès les numéros de janvier 2027** : `memoire.page()` et `memoire.saviez()`, après `memoire.brancher()`. Un sujet différent par série et par mois : une plante, un lieu, un signe de résistance, une croyance, tirés des fiches de Medhi (§ 3) et vérifiés ailleurs. La page se met juste avant les mots croisés, l'encart là où une page a de la place, avec un animal ou un objet. Chercher le sujet dans tous les `construire.py` avant de le proposer. **« Rimèd razyé »**, l'histoire des plantes qui soignent, y a sa place : raconter le savoir et qui l'a transmis, jamais une dose ni une recette, un usage seulement s'il est confirmé (Pharmacopée, TRAMIL), et toujours « demandez à un pharmacien ».
- **« À ne pas rater », le calendrier du mois** : `agenda.page('a1-n06')`, juste avant `promo()`, après `agenda.brancher()`. Mêmes dates dans les trois séries, phrases selon le niveau. Pour un nouveau mois, ajouter son entrée à `MOIS` dans `agenda.py` : fêtes de commune dans `FETES.md` (les 32 communes), jours fériés, lunes, saison. **N'imprimer que ce qui est « Sûr » ou « Recoupé »**, jamais un horaire, ni un spectacle vu sur un seul site ; mettre à jour `VERIFIE`. Ajouter la page à `SOM`, `SUITE`, `range()`, `numero.json` et `docs/feuilleter.html`.
- **Une seule règle de langue** par numéro, avec un moyen de la retenir.
- **Tout exercice a sa solution**, page 14 ou au bas de la page. La refaire soi-même.
- **Le lecteur est vouvoyé.** Les personnages, entre eux, peuvent se tutoyer.
- **Rien à découper.** Les pages 9 et 10 viennent de `jeux.py` : `grande_image()` et `verifier()` (A1), `oie()` et `regles()` (A2). La page 10 est au verso de la 9 : chacune se lit seule. Regarder les numéros de la grande image en gros plan : aucun ne cache un visage ni un autre numéro, et chacun touche son objet.

## 3. Le kréyòl : ne rien inventer

Aucun dictionnaire officiel ne peut servir de caution ici. La protection, c'est le corpus.

```bash
python3 magazine/chercher.py "mangw[òo]v" 20     # les gloses, puis les phrases du corpus avec leur source
```

- `kr()` et `KR()` refusent un mot absent du corpus, du dictionnaire et des gloses. **Ils garantissent les mots, pas la phrase.** Un nouveau prénom s'ajoute à `PRENOMS` dans `adultes.py` ; ne jamais y mettre un mot pour faire taire le contrôle.
- `cite()` refuse une citation qui n'est pas mot pour mot dans le corpus. **B1 : des phrases d'auteurs d'abord**, avec le nom de l'auteur et le titre du texte.
- **Citer un auteur vivant demande son accord** : le dire à Medhi avant de publier, avec les phrases reprises.
- Une phrase écrite pour le magazine est permise en A1 et A2, mais elle va dans `A-RELIRE.md`. Ne jamais la présenter comme relue : la mention « Le kréyòl est en cours de relecture » reste page 2 tant que c'est vrai.
- L'orthographe varie d'un auteur à l'autre. Ne pas déclarer une forme fautive : la norme se tranche avec des enseignants.
- **Ne pas lancer `KreyolComplet.py`** pour un numéro : il reconstruit les dictionnaires de l'application.

**Faune, flore, croyances** : partir des fiches de Medhi (`lib/private/*_ref.md` du dépôt `famibelle/horoscope-ia`, à cloner en lecture) pour choisir la plante, l'animal et une croyance, à chaque numéro. Elles donnent des idées, pas des preuves : tout fait se vérifie ailleurs (la fourmi-manioc y date des Arawaks, elle est arrivée vers 1954), et une croyance s'imprime comme une croyance (« on dit que »).

## 4. La carte du numéro et son lieu

Une carte **rare ou très rare**, qu'on peut vraiment gagner en jouant. (Une dispense, `commune=True`, si la carte montre la scène même que raconte le numéro, comme `kannaval` : la page dit alors qu'elle est facile à gagner.) `carte_du_numero(mot, jeu, niveau)` le vérifie : rang au-delà de 2 000, glose présente, grille du jeu annoncé. Le lieu est celui que l'application donne au mot (`Lieu.actuel`, affiché par `dessiner.sh`) : ne pas en raconter un autre. Un lieu différent par série, et différent des numéros précédents.

1. Dessiner avec le code de l'application :
   ```bash
   ANDROID_HOME=… bash magazine/dessiner.sh /dossier "PETITE_TERRE:COMMUN" "soup:MOKWARE"
   python3 magazine/decors.py /dossier          # recadre les paysages dans decors/ ; ajouter « haut » pour une couverture
   ```
   Les jeux s'écrivent `MOKWARE` ou `MO_AN_PLAS`. Lire la phrase imprimée sur la carte : elle peut être tronquée ou mal tomber (celle de `rèstoran` parle de ségrégation). C'est long : le lancer en arrière-plan, plusieurs candidats d'un coup. Les noms de lieux et de raretés sont dans `DecorsEtCartesTest.kt` et le paquet `carnet/`. Le script ajoute puis retire un test sous `android_keyboard/` : vérifier avec `git status` qu'il n'y reste rien. L'image de la carte va dans `<numéro>/cartes/<mot>.webp`.
2. La page 15 raconte surtout le lieu : paysage en grand, `carte_lue()` et `legende()`, une histoire courte, `reperes_lieu()` pour trois dates ou chiffres.
3. **Chaque fait a sa source** dans `magazine/LIEUX.md`. Si deux sources se contredisent, ne pas imprimer le chiffre. Ce qui n'est que l'avis d'un auteur se présente comme tel.

## 5. Le dessin

Un magazine, pas une planche de cartes : on reprend l'univers des cartes (papier découpé, paysages, tranche de kraft), jamais leur cadre autour d'une page.

- **Couverture** (`couverture()`) : un grand sujet en papier découpé dans un paysage, trois accroches au plus. L'intérieur reprend sa palette (`PALETTES`).
- **Objets et animaux** : `decoupe()`. **Jamais d'yeux** sur les animaux. Rien ne flotte : une ombre au sol, une taille cohérente.
- **Paysages** : `magazine/decors/`, tirés de l'application.
- **Lisible imprimé** : jamais sous 7,5 pt, contraste d'au moins 4,5:1, aucune information portée par la couleur seule.
- Pas de tiret long ni demi-long : la fabrication s'arrête s'il y en a un.

## 6. Personnages et bulles

Medhi a corrigé ces deux points après parution : les regarder en gros plan à chaque fois.

**Personnages** (`personnages.py`, `pp()`) : Nina (bandeau turquoise), Ludo (barbe), Man Titin (coiffe madras), Albè (chapeau de paille), et la personne qui soigne (`dokte`, blouse blanche). Garder leurs traits d'un numéro à l'autre. Gestes : `bas`, `salut`, `parler`, `montrer`.

- **Le coude est un vrai coude** : un bras levé s'écarte du corps, le pli est net, et les deux segments gardent la même longueur que l'autre bras. Pour un nouveau geste, placer le coude et le poignet dans `geste_bras()`, puis regarder les quatre personnages.

**Bulles** (`bulle()`, `pan()`) : toute bulle a une queue, dessinée une fois pour toutes dans `bulle()`.

- La queue a **partout la même forme** : courte et courbée. Elle se tourne vers la bouche et **s'arrête avant le visage**, sans traverser cheveux, coiffe ni chapeau. Ne pas l'étirer pour atteindre la bouche : rapprocher la bulle.
- Son trait a l'épaisseur du contour, sans ligne au raccord.
- Dans une case, `pan(…, bouche, pos, bas)` place tout seul la queue ; `bas` règle la hauteur de la bulle, pour frôler la tête sans la couvrir. À côté d'un visage, `bulle(texte, style, ('g' ou 'd', hauteur, 'bas' ou 'haut', .75))`.
- L'ordre de lecture suit la page : la première réplique est la plus haute, et deux bulles ne se touchent pas.

Pour regarder de près :

```bash
pdftoppm -r 260 -f 4 -l 4 -png magazine/a1-n02/sortie/klavye-kreyol-a1-n02.pdf <brouillon>/page
```

## 7. La page de l'application

`promo()` : le même modèle à chaque numéro, avec un défi tiré du thème. Le nombre de touches **se mesure**, il ne s'invente pas :

```bash
node magazine/clavier.js "Wi, an dakò !" "Wi, an " "da" <brouillon>/clavier.png      # la phrase, le début déjà écrit, les lettres du mot en cours (sans espace)
```

La commande donne le nombre de touches et photographie le clavier, à convertir en `<numéro>/appli/clavier.webp`. Le texte affiché dans le téléphone (`saisie`) doit être celui de l'écran photographié. `promo()` annonce « sept jeux » : le vérifier dans l'application. Ne promettre que ce qu'elle fait, pour Android.

`mentions()` est commun aux séries. Aucune adresse personnelle ; seul contact imprimé : celui qui y figure déjà. Ne pas citer LuxKeyb dans le magazine.

**Un hors-série** (`hs-n01`, les vœux du 31 décembre) peut être plus court : `"pages": 9` dans `numero.json`, et `range(1, 10)` en dernier argument de `ecrire()`. Ses paysages de nuit viennent de `dessiner.sh` avec la rareté `TRES_RARE`. **Pas de feu d'artifice** : lucioles et ciel calme.

**L'ISSN** (décision de Medhi : un ISSN, pas un ISBN) : un par série, attribué par la BnF, le même à chaque numéro. Il s'écrit dans `ISSN` de `commun.py`, qui vérifie sa clé, et paraît sur la couverture et page 2. Vide, rien ne s'imprime ; **ne jamais inventer un numéro**. La demande est dans `magazine/ISSN.md`.

## 8. Fabriquer, contrôler, publier

```bash
pip install segno opencv-python-headless numpy pillow pikepdf      # une fois par machine ; il faut aussi pdftoppm et java
python3 magazine/fabriquer.py a1-n02                 # fabrique et contrôle
python3 magazine/fabriquer.py --site a1-n02          # la même chose, puis copie dans docs/magazine/ si tout passe
python3 scripts/tag_assets.py docs/magazine          # après --site, depuis la racine
```

Plusieurs numéros : les donner dans la même commande, elle les fabrique deux par deux. Une correction dans `adultes.py`, `commun.py`, `une.py` ou `personnages.py` touche **les trois séries** : les refabriquer toutes.

Contrôlés : débordements, EPUB, nombre de pages, codes à scanner, pages changées par rapport au site. **Non contrôlés** : le sens des phrases, les faits, la beauté des pages, les solutions des jeux.

`--site` copie le PDF, l'EPUB, la couverture si elle a changé, et les seize pages en images dans `docs/magazine/pages/<numéro>/`, que lit la page à feuilleter. Il réécrit le PDF et l'EPUB même sans changement visible : s'il annonce « pages différentes du site : aucune », les remettre avec `git checkout -- docs/magazine/klavye-kreyol-<numéro>.{pdf,epub}`.

**Corriger un numéro paru** : mêmes commandes, mêmes adresses. Seules les pages voulues doivent être annoncées comme différentes.

**Mettre en ligne un nouveau numéro** :

1. `docs/feuilleter.html` : une ligne par numéro dans `NUMEROS` (titre, dossier, nombre de pages), et sa clé dans l'expression de `lire()`. Le spécial du 31 décembre est `#voeux`. Un n° 2 a sa clé, `#a1-n02`, placée avant `a1` dans l'expression ; garder `#a1` et `#a1-5` valables : ces liens ont été envoyés à des lecteurs.
2. `docs/magazine.html` : la fiche du numéro, dans la section `#a1`, `#a2` ou `#b1`. « Feuilleter » est le bouton principal, « Imprimer le PDF » et « Télécharger l'EPUB » viennent après. L'image de la carte est `docs/magazine/carte-<mot>.webp`, à copier à la main. Le numéro précédent reste en ligne, à la même adresse.
3. `docs/index.html` : la bande « Vos magazines » fait défiler tous les numéros, du plus récent au premier. Ajouter le nouveau **en tête** de la liste `#kiosque` (couverture, titre, niveau et numéro), sans retirer les autres.
4. `python3 scripts/generate_share_pages.py`, **après** les étapes 1 et 2 : il écrit `docs/feuilleter/<clé>.html`, la page qui donne au lien partagé la couverture, le titre et la description du numéro. `--verifier` dit si tout est à jour. Dans `docs/magazine.html`, les liens vont vers ces pages (`feuilleter/a1-n02.html`, ou `feuilleter/a1-n02.html#5` pour la page 5), jamais vers `feuilleter.html#a1-n02`, dont l'aperçu est le même pour tous.
5. Ouvrir ces pages dans Chromium, à 1 280, 390 et 320 px : ni débordement, ni image cassée, ni lien mort. Dans `feuilleter.html`, essayer « Page précédente », « Page suivante », le glissé du doigt, l'agrandissement et le retour.
6. Pousser la branche de travail. **Demander avant de fusionner dans `main`**, à chaque fois : c'est ce qui met en ligne.
7. Attendre la fin du déploiement (`pages build and deployment`), puis comparer les fichiers du site à ceux du dépôt. Vérifier trop tôt donne l'ancienne version.

## 9. La page à feuilleter

`docs/feuilleter.html` est faite pour quelqu'un de peu à l'aise avec un téléphone : un lien, et la couverture s'affiche. La garder simple : deux boutons discrets qui disent où ils mènent (« Page précédente », « Page suivante », 44 px de haut), un toucher pour agrandir, un bouton pour revenir. Pas de compte, de menu, de réglage ni de bibliothèque ajoutée. `#b1-4` ouvre à la page 4. En paysage à partir de 900 px, deux pages côte à côte.

## 10. Ce que Medhi a déjà tranché

| Il a demandé | Donc |
|---|---|
| Des coudes qui respectent l'anatomie | § 6, un vrai pli et des segments égaux |
| Des bulles bien placées, dont on sait qui parle | Une queue à chaque bulle |
| Des queues harmonieuses | Une seule forme, courte et courbée |
| Feuilleter directement sur le site | « Feuilleter » en premier, sans téléchargement |
| Pas d'yeux sur les animaux | Silhouettes pleines |
| Les photos de plus de cent ans sont du domaine public | On les imprime, une fois l'auteur vérifié, § 2 |
| La rubrique dans tous les numéros déjà parus | Double page ajoutée, aucune leçon retirée |
| S'appuyer sur le livre qu'il a donné pour « An tan lontan » | Scènes et explications tirées de ses pages, § 2 |
| Une rubrique sur la vie d'autrefois dans chaque magazine | « An tan lontan », § 2 |
| « Bon lanné » pour souhaiter la bonne année | Cette forme partout, pas « Bòn ané » |
| « Remplace bête par animal » | « L'animal du mois », et jamais « bête » dans un texte imprimé |
| Le mois de l'édition, bien visible | `parution()` de `commun.py` le calcule d'après le numéro (n° 1 : décembre 2026) et l'imprime sur la couverture et page 2. Dans `docs/magazine.html` et `docs/index.html`, l'écrire à la main, « avril 2027 » |
| Une licence d'utilisation | Le texte de Médhi est dans `LICENCE` de `commun.py`, `LICENCE.md`, la page « Vos magazines », l'EPUB et les PDF. Ne pas le changer sans lui. `tag_assets.py` interdit la modification des PDF |
| Moins de découpage en A1 et A2, « ça va un peu trop loin » | La grande image (A1), le jeu de l'oie (A2) ; pas de cartes à découper |
| Un calendrier des rendez-vous du mois, à partir de janvier 2027, avec les fêtes de chaque commune | L'avant-dernière page, `agenda.py` et `FETES.md`, § 2 |
| Des commandes de lecture moins grosses et plus claires | « Page précédente », « Page suivante », « Tous les numéros » ; barres fines, la page d'abord |
| Les activités des communes dans le calendrier | L'encadré « Dans les communes » de `agenda.py` ; relire les agendas des villes (adresses dans `FETES.md`), écrire « en 2026 » tant que la date de 2027 n'est pas parue |
| « Ou pé pa », jamais « Ou pa pé » | Après « pé » (pouvoir), la négation suit : `an pé pa`. « Avoir peur » s'écrit `pè` : `pa pè` |
| « Rimèd razyé » et des lieux spirituels dans le spécial des vœux | `memoire.page()` pour la plante et sa part de résistance, `memoire.lieux()` pour quatre lieux et leur texte ; seulement les lieux de la fiche retrouvés dans une autre source |
| « Mémoire du pays » et « Le saviez-vous ? » dans les trois séries, à partir de janvier 2027, et dans le spécial du 31 décembre | `memoire.py`, § 2 |
| La dernière page du spécial des vœux comme celle des autres numéros | `promo()` aussi dans un hors-série, avec des messages d'exemple dans le téléphone ; mentions légales en bas (`plus=`), et `dos` = numéro de la dernière page dans `ecrire()` |
| « Lieux spirituels » et « Mémoire du pays » dans le B1 n° 1 aussi, comme dans le spécial du 31 décembre | Pages 16 et 17 de `b1-n01`, qui passe à 20 pages ; les lieux et la plante suivent le thème du numéro |
| Une description que sa maman comprend | Dire ce qu'on y trouve et qu'on apprend le kréyòl, sans « Pour discuter » ni « B1 » ; le titre partagé se réécrit dans `TITRES` de `generate_share_pages.py` |
| « Tu as oublié le titre ? » (page 15, sur un téléphone) | La page droite d'une double page porte aussi un titre : `double()` le répète, avec « la suite ». La page de questions après la lecture aussi : `bandeau_titre()` |
| « Un magasin dans la mangrove ? », un sujet « extrêmement mal trouvé » | Jamais de « pour ou contre » dont un côté légitime la destruction d'un lieu protégé, l'esclavage ou une atteinte à la mémoire : comme une boutique dans un cimetière. Les deux avis partagent la même valeur et ne diffèrent que sur le moyen. Vérifier aussi les exercices et le défi de l'application |
| L'îlet Macou « a déjà été utilisé » | Un lieu ne sert qu'une fois dans « Lieux spirituels » : chercher son nom dans tous les `construire.py`, spéciaux compris, avant de le proposer |
| « Grand-mère » s'écrit « gran manman » | En deux mots partout, ni « grann » ni « granmanman » |
| Un édito dans chaque numéro, plus tard écrit par un invité | `editos.py` : texte de 50 mots environ, nom et qualité ; `edito('a1-n08')` page 2, sous le grand titre, à la place de l'introduction, et le sommaire en `'somed'`. Demander à Medhi qui est l'invité du numéro ; l'invité approuve son texte avant la mise en ligne ; ne jamais signer de son nom un texte qu'il n'a pas relu |
| L'édito de Tom Reuge (spécial du 31 décembre) reste en kréyòl, « pas besoin de version française » | Un édito d'invité écrit en kréyòl s'imprime tel quel, sans traduction ; Tom Reuge a donné son accord (30 décembre 2026) |
| « Vou menm osi », jamais « ou menm osi » | Pour rendre un vœu ou un compliment, la forme pleine : `vou menm` (quatre fois dans le corpus, contre une) |
| Mettre en avant un animal qui vit vraiment dans le milieu du numéro | Pour la mangrove : le crabe à barbe (`krab a bab`, « mantou » est le nom martiniquais), l'huître, l'aigrette, les jeunes poissons. Ni luciole en vedette, ni raton laveur (introduit, envahissant) : décor `grand_cul_de_sac_net` |

Une nouvelle décision s'ajoute à ce tableau, le jour même.

## 11. Où est quoi

| Fichier de `magazine/` | Rôle |
|---|---|
| `commun.py` | Carte du numéro, légendes, mentions légales, codes à scanner |
| `adultes.py` | `kr()`, `cite()`, bulles, cases, mots croisés, `promo()`, `ecrire()`, styles |
| `jeux.py`, `boites.json` | La grande image et le jeu de l'oie ; la taille des dessins, mesurée toute seule |
| `agenda.py`, `FETES.md` | Le calendrier du mois ; les fêtes des 32 communes, avec leur fiabilité |
| `editos.py` | Les éditos, leurs signatures et leur mise en page |
| `memoire.py` | « Mémoire du pays » et « Le saviez-vous ? », leurs plantes et leurs animaux |
| `une.py`, `personnages.py`, `silhouettes.py` | Couverture et papier découpé, personnages, formes |
| `chercher.py`, `a_relire.py`, `fabriquer.py` | Trouver la matière, lister les phrases à relire, fabriquer et contrôler |
| `dessiner.sh`, `decors.py`, `clavier.js` | Lieux et cartes, recadrage, mesure du défi |
| `alleger.py`, `pdf.js`, `epub.js`, `pages.js` | Appelés par `fabriquer.py` |
| `A-RELIRE.md`, `LIEUX.md` | Phrases à relire, sources des faits |
