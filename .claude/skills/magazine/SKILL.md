---
name: magazine
description: Créer, modifier ou publier un numéro du magazine Klavyé Kréyòl, le mensuel gratuit pour apprendre le kréyòl guadeloupéen (19 à 21 pages A4 en français, PDF, EPUB et version à feuilleter en ligne), dans ses trois séries pour adultes, A1, A2 et B1. Du thème à la mise en ligne, avec les commandes qui cherchent les phrases, dessinent les lieux et les cartes, fabriquent et contrôlent. À utiliser dès que Medhi parle du magazine, d'un nouveau numéro, d'une page, de la couverture, des personnages, des bulles, de la carte du numéro, de feuilleter le magazine, ou de la page « Vos magazines » du site.
---

# Le magazine Klavyé Kréyòl

Trois séries mensuelles, gratuites, de 19 pages A4 pour l'A1 et 21 pour l'A2 et le B1 (les trois numéros 1 en ont 18) : `a1-n01` (débuter), `a2-n01` (avancer), `b1-n01` (discuter). Un numéro est un dossier `magazine/<numéro>/` dont `construire.py` écrit toutes les pages. Le modèle est le dernier numéro paru de la série : l'ouvrir et regarder son PDF avant d'écrire.

Le magazine est en français ; le kréyòl est ce qu'on apprend. Lire `docs/CLAUDE.md` avant de toucher au site.

## 1. « Fais-moi un numéro » : la marche à suivre

Ne poser qu'une question, et seulement si la réponse manque : **la série et le thème**. Sans thème, prendre celui du mois dans `PROGRAMME-2027.md`, qui doit être celui que le numéro précédent annonce en dernière page : `grep -o "Le mois prochain.\{0,45\}" magazine/*/construire.py`. Si Medhi en veut un autre, lui signaler que l'annonce est parue. Chaque numéro annonce le suivant.

1. **Copier le numéro précédent**, sans ses fichiers produits :
   ```bash
   cd magazine && mkdir a1-n08 && cp -r a1-n07/{construire.py,numero.json,appli,cartes,photos} a1-n08/      # n08 : le nouveau, n07 : le précédent
   grep -n "n° 7\|N° 7\|n07" a1-n08/construire.py a1-n08/numero.json      # tout ce qui porte l'ancien numéro
   ```
   Changer chaque ligne trouvée, y compris le premier argument de `promo()`, qui sert à compter les installations.
2. **Chercher la matière** (§ 3) avant d'écrire une seule phrase en kréyòl, et **relire les fiches de Medhi** pour choisir la plante, l'animal, et la croyance ou le lieu spirituel du numéro.
3. **Écrire le chemin de fer** : une ligne par page (19 en A1, 21 en A2 et B1). Garder les rubriques de la série (§ 2), changer le contenu, varier au moins un jeu.
4. **Choisir la carte et son lieu** (§ 4).
5. **Réécrire `construire.py`** page par page, puis `python3 magazine/fabriquer.py a1-n08`. Le script refuse le numéro tant qu'une page ressemble à celle du précédent.
6. **Regarder les quatre planches** dont il donne le chemin, en entier, puis les bulles et les mains en gros plan (§ 6). Un contrôle réussi ne dit pas que la page est belle.
7. **Refaire la liste à relire** : `python3 magazine/a_relire.py`.
8. **Montrer** le PDF à Medhi, avec ce qui reste à relire.
9. **Publier seulement après son accord** (§ 8).

Pour un changement de style, montrer une seule page avant de la décliner dans les autres séries.

## 2. Ce que contient un numéro

| Rubrique (pages des numéros de juin 2027) | A1 | A2 | B1 |
|---|---|---|---|
| Couverture ; édito, sommaire et mentions légales | 1, 2 | 1, 2 | 1, 2 |
| Pour entrer dans le thème | 3, premiers mots | 3, un message | 3, six phrases |
| La scène, ou le débat | 4 et 5, six cases | 4 et 5, six cases | 4 et 5, pour ou contre, puis à deux voix |
| **La règle du numéro** | 6 | 6 | 6 |
| S'entraîner | 7, 8 | 7, 8, 11 | 7, 8, 9, 12, 13 |
| Le jeu, avec ses réponses au verso | 9 et 10, la grande image | 9 et 10, le jeu de l'oie | |
| La lecture, puis ses questions | 14, 15 | 12, 13 | 10, 11 |
| **An tan lontan** | 11 | 14, 15 | 14, 15 |
| La plante et l'animal du mois | 12, 13 | 16, 17 | 16, 17 |
| Mots croisés et solutions | 16 | 18 | 18 |
| **La carte du numéro et son lieu** | 17 | 19 | 19 |
| **Le calendrier du mois** | 18, une phrase à dire | 20, une phrase pour inviter | 20, une question à poser |
| **Notre application**, le défi du mois | 19 | 21 | 21 |

La liste exacte est la variable `SOM` de chaque `construire.py`, à tenir à jour avec les titres.

- **« An tan lontan » : une page dans chaque numéro, dans les trois séries, à partir du n° 2.** Elle explique la vie en Guadeloupe à cette époque, à partir du thème du mois : qui faisait quoi, avec quels outils, comment on mangeait, circulait, travaillait. Les mots viennent ensuite. Une scène dessinée, un encadré « La vie en ce temps-là », un objet ou un geste expliqué, un exercice. Le sujet du mois est dans `PROGRAMME-2027.md`, le modèle est la page 11 de `a1-n02`. Chaque fait a sa source dans `LIEUX.md`. La peine du travail se dit, sans la montrer comme un décor. **Dans les trois numéros 1 (18 pages) et le spécial (6 pages), c'est une double page**, ajoutée par `double()` de `antan.py` : à gauche on regarde les vraies photos, à droite on comprend et on s'exerce avec la règle du numéro. `python3 magazine/carte_postale.py` redresse une photo du livre. **La source est d'abord le livre que Medhi a donné**, *Scènes des Antilles antan lontan* (HC Éditions, 2009), en sept PDF : relire ses pages avant d'écrire, en tirer la scène, les objets, les gestes et l'explication, et le citer au bas de la page. Internet ne sert qu'à compléter. **Les textes et la mise en page du livre sont protégés** : redire les faits avec nos mots. **Les cartes postales, elles, s'impriment** (Medhi, 24 décembre 2026) quand elles sont dans le domaine public : photographe mort depuis plus de 70 ans (Phos, Edmond Littée, 1931), ou carte publiée depuis plus de 70 ans sans photographe connu (« La Guadeloupe illustrée », 1907 à 1910). Chercher le nom avant, noter la série et le numéro dans `LIEUX.md`, les créditer sur la page, garder une légende respectueuse et laisser de côté les enfants nus et les « types » coloniaux. Une ou deux photos par rubrique, avec `photo()`, redressées depuis le PDF ; le dessin reste à côté. Les personnages en pied et leurs charges sont dans `antan.py`. Si les PDF ne sont plus là, les redemander.
- **« La plante du mois », « L'animal du mois » et « La date du mois » reviennent chaque mois** depuis le A1 n° 2 : deux pages après « An tan lontan ». Le nombre de pages s'écrit dans `numero.json` (`"pages": 19`) et dans `ecrire()` (`numeros=range(1, 20)`). Dessins dans `nature.py` et `kannaval.py`, jamais d'yeux sur l'animal.
- **« À ne pas rater », le calendrier du mois** : `agenda.page('a1-n06')`, juste avant `promo()`, après `agenda.brancher()`. Mêmes dates dans les trois séries, phrases selon le niveau. Pour un nouveau mois, ajouter son entrée à `MOIS` dans `agenda.py` : fêtes de commune dans `FETES.md` (les 32 communes), jours fériés, lunes, saison. **N'imprimer que ce qui est « Sûr » ou « Recoupé »**, jamais un horaire, ni un spectacle vu sur un seul site ; mettre à jour `VERIFIE`. Ajouter la page à `SOM`, `SUITE`, `range()`, `numero.json` et `docs/feuilleter.html`.
- **Une croyance ou un lieu spirituel dans chaque numéro**, tiré des fiches de Medhi (§ 3), en lien avec le thème : un encadré ou quelques lignes, dans « An tan lontan », avec la plante, l'animal ou le lieu de la carte.
- **Une seule règle de langue** par numéro, avec un moyen de la retenir.
- **Tout exercice a sa solution**, sur la page des mots croisés ou au bas de la page. La refaire soi-même.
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

### Les fiches de Medhi : faune, flore, lieux spirituels

Dans le dépôt `famibelle/horoscope-ia`, dossier `lib/private/`, à cloner en lecture seule :

| Fiche | Pour choisir |
|---|---|
| `faune_guadeloupe_ref.md`, `flore_guadeloupe_ref.md` | L'animal et la plante du mois, et ce qu'on en dit |
| `lieux_spirituels_ref.md` | Le lieu spirituel ; y chercher aussi le lieu de la carte |
| `histoire_guadeloupe_ref.md`, `kreyol_resistance_symbol_ref.md` | Un fait ou un symbole à raconter |
| `vaudou-guadeloupéen-…_ref.md` | Une croyance, avec prudence : beaucoup viennent d'Haïti, ne pas les dire guadeloupéennes |

- **Elles donnent des sujets, pas des preuves.** Tout fait se vérifie ailleurs : la fourmi-manioc y date des Arawaks, elle est arrivée vers 1954 ; l'ouassou y porte le nom savant de l'espèce d'élevage asiatique.
- **Une croyance s'imprime comme une croyance** (« on dit que »), jamais comme un fait, et sans se moquer. La chercher aussi ailleurs ; si elle ne se trouve que dans la fiche, le noter dans `LIEUX.md`.
- Un lieu sacré se présente avec respect, sans inviter à y prendre ou à y déposer quoi que ce soit, et sans donner un emplacement non vérifié.
- Rien de sûr sur le thème ? Prendre un autre sujet de la fiche, plutôt que d'inventer un lien.

## 4. La carte du numéro et son lieu

Une carte **rare ou très rare**, qu'on peut vraiment gagner en jouant. (Une dispense, `commune=True`, si la carte montre la scène même que raconte le numéro, comme `kannaval` : la page dit alors qu'elle est facile à gagner.) `carte_du_numero(mot, jeu, niveau)` le vérifie : rang au-delà de 2 000, glose présente, grille du jeu annoncé. Le lieu est celui que l'application donne au mot (`Lieu.actuel`, affiché par `dessiner.sh`) : ne pas en raconter un autre. Un lieu différent par série, et différent des numéros précédents.

1. Dessiner avec le code de l'application :
   ```bash
   ANDROID_HOME=… bash magazine/dessiner.sh /dossier "PETITE_TERRE:COMMUN" "soup:MOKWARE"
   python3 magazine/decors.py /dossier          # recadre les paysages dans decors/ ; ajouter « haut » pour une couverture
   ```
   Les jeux s'écrivent `MOKWARE` ou `MO_AN_PLAS`. Lire la phrase imprimée sur la carte : elle peut être tronquée ou mal tomber (celle de `rèstoran` parle de ségrégation). C'est long : le lancer en arrière-plan, plusieurs candidats d'un coup. Les noms de lieux et de raretés sont dans `DecorsEtCartesTest.kt` et le paquet `carnet/`. Le script ajoute puis retire un test sous `android_keyboard/` : vérifier avec `git status` qu'il n'y reste rien. L'image de la carte va dans `<numéro>/cartes/<mot>.webp`.
2. La page de la carte raconte surtout le lieu : paysage en grand, `carte_lue()` et `legende()`, une histoire courte, `reperes_lieu()` pour trois dates ou chiffres.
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
pdftoppm -r 260 -f 4 -l 4 -png magazine/a1-n08/sortie/klavye-kreyol-a1-n08.pdf <brouillon>/page
```

## 7. La page de l'application

`promo()` : le même modèle à chaque numéro, avec un défi tiré du thème. Le nombre de touches **se mesure**, il ne s'invente pas :

```bash
node magazine/clavier.js "Wi, an dakò !" "Wi, an " "da" <brouillon>/clavier.png      # la phrase, le début déjà écrit, les lettres du mot en cours (sans espace)
```

La commande donne le nombre de touches et photographie le clavier, à convertir en `<numéro>/appli/clavier.webp`. Le texte affiché dans le téléphone (`saisie`) doit être celui de l'écran photographié. `promo()` annonce « six jeux » : le vérifier dans l'application. Ne promettre que ce qu'elle fait, pour Android.

`mentions()` est commun aux séries. Aucune adresse personnelle ; seul contact imprimé : celui qui y figure déjà. Ne pas citer LuxKeyb dans le magazine.

**Un hors-série** (`hs-n01`, les vœux du 31 décembre) peut être plus court : `"pages": 6` dans `numero.json`, et `range(1, 7)` en dernier argument de `ecrire()`. Ses paysages de nuit viennent de `dessiner.sh` avec la rareté `TRES_RARE`. **Pas de feu d'artifice** : lucioles et ciel calme.

**L'ISSN** (décision de Medhi : un ISSN, pas un ISBN) : un par série, attribué par la BnF, le même à chaque numéro. Il s'écrit dans `ISSN` de `commun.py`, qui vérifie sa clé, et paraît sur la couverture et page 2. Vide, rien ne s'imprime ; **ne jamais inventer un numéro**. La demande est dans `magazine/ISSN.md`.

## 8. Fabriquer, contrôler, publier

```bash
pip install segno opencv-python-headless numpy pillow pikepdf      # une fois par machine ; il faut aussi pdftoppm et java
python3 magazine/fabriquer.py a1-n08                 # fabrique et contrôle
python3 magazine/fabriquer.py --site a1-n08          # la même chose, puis copie dans docs/magazine/ si tout passe
python3 scripts/tag_assets.py docs/magazine          # après --site, depuis la racine
```

Plusieurs numéros : les donner dans la même commande, elle les fabrique deux par deux. Une correction dans `adultes.py`, `commun.py`, `une.py` ou `personnages.py` touche **les trois séries** : les refabriquer toutes.

Contrôlés : débordements, EPUB, nombre de pages, codes à scanner, pages changées par rapport au site. **Non contrôlés** : le sens des phrases, les faits, la beauté des pages, les solutions des jeux.

`--site` copie le PDF, l'EPUB, la couverture si elle a changé, et toutes les pages en images dans `docs/magazine/pages/<numéro>/`, que lit la page à feuilleter. Il réécrit le PDF et l'EPUB même sans changement visible : s'il annonce « pages différentes du site : aucune », les remettre avec `git checkout -- docs/magazine/klavye-kreyol-<numéro>.{pdf,epub}`.

**Corriger un numéro paru** : mêmes commandes, mêmes adresses. Seules les pages voulues doivent être annoncées comme différentes.

**Mettre en ligne un nouveau numéro** :

1. `docs/feuilleter.html` : une ligne par numéro dans `NUMEROS` (titre, dossier, nombre de pages), et sa clé dans l'expression de `lire()`. Le spécial du 31 décembre est `#voeux`. Un n° 2 a sa clé, `#a1-n02`, placée avant `a1` dans l'expression ; garder `#a1` et `#a1-5` valables : ces liens ont été envoyés à des lecteurs.
2. `docs/magazine.html` : la fiche du numéro, dans la section `#a1`, `#a2` ou `#b1`. « Feuilleter » est le bouton principal, « Imprimer le PDF » et « Télécharger l'EPUB » viennent après. L'image de la carte est `docs/magazine/carte-<mot>.webp`, à copier à la main. Le numéro précédent reste en ligne, à la même adresse.
3. `docs/index.html` : la bande « Vos magazines » fait défiler tous les numéros, du plus récent au premier. Ajouter le nouveau **en tête** de la liste `#kiosque` (couverture, titre, niveau et numéro), sans retirer les autres.
4. Ouvrir ces pages dans Chromium, à 1 280, 390 et 320 px : ni débordement, ni image cassée, ni lien mort. Dans `feuilleter.html`, essayer « Page précédente », « Page suivante », le glissé du doigt, l'agrandissement et le retour.
5. Pousser la branche de travail. **Demander avant de fusionner dans `main`**, à chaque fois : c'est ce qui met en ligne.
6. Attendre la fin du déploiement (`pages build and deployment`), puis comparer les fichiers du site à ceux du dépôt. Vérifier trop tôt donne l'ancienne version.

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
| Se servir de ses fiches faune, flore et lieux spirituels | Une croyance ou un lieu spirituel par numéro, vérifié, présenté comme une croyance, § 3 |
| Moins de découpage en A1 et A2, « ça va un peu trop loin » | La grande image (A1), le jeu de l'oie (A2) ; pas de cartes à découper |
| Un calendrier des rendez-vous du mois, à partir de janvier 2027, avec les fêtes de chaque commune | L'avant-dernière page, `agenda.py` et `FETES.md`, § 2 |
| Des commandes de lecture moins grosses et plus claires | « Page précédente », « Page suivante », « Tous les numéros » ; barres fines, la page d'abord |
| Les activités des communes dans le calendrier | L'encadré « Dans les communes » de `agenda.py` ; relire les agendas des villes (adresses dans `FETES.md`), écrire « en 2026 » tant que la date de 2027 n'est pas parue |
| « Ou pé pa », jamais « Ou pa pé » | Après « pé » (pouvoir), la négation suit : `an pé pa`. « Avoir peur » s'écrit `pè` : `pa pè` |

Une nouvelle décision s'ajoute à ce tableau, le jour même.

## 11. Où est quoi

| Fichier de `magazine/` | Rôle |
|---|---|
| `commun.py` | Carte du numéro, légendes, mentions légales, codes à scanner |
| `adultes.py` | `kr()`, `cite()`, bulles, cases, mots croisés, `promo()`, `ecrire()`, styles |
| `jeux.py`, `boites.json` | La grande image et le jeu de l'oie ; la taille des dessins, mesurée toute seule |
| `agenda.py`, `FETES.md` | Le calendrier du mois ; les fêtes des 32 communes, avec leur fiabilité |
| `dlo.py`, `nature.py`, `kannaval.py`, `antan.py` | Dessins réutilisables : l'eau et le linge, plantes et animaux, carnaval, vie d'autrefois |
| `PROGRAMME-2027.md` | Le thème de chaque mois ; y marquer le prochain numéro à faire |
| `une.py`, `personnages.py`, `silhouettes.py` | Couverture et papier découpé, personnages, formes |
| `chercher.py`, `a_relire.py`, `fabriquer.py` | Trouver la matière, lister les phrases à relire, fabriquer et contrôler |
| `dessiner.sh`, `decors.py`, `clavier.js` | Lieux et cartes, recadrage, mesure du défi |
| `alleger.py`, `pdf.js`, `epub.js`, `pages.js` | Appelés par `fabriquer.py` |
| `A-RELIRE.md`, `LIEUX.md` | Phrases à relire, sources des faits |
