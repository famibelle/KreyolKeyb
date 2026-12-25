# Idées à explorer : le portage de LuxKeyb 42.1.1 → 46.2.3

Relevé le 2026-12-18. Le dernier point de synchro avec le clavier
luxembourgeois était sa **v42.1.1**, publiée ici en 26.3.0 ; il en est à la
**v46.2.3**, soit 175 commits et quatre versions majeures. Ce fichier tient le
tri idée par idée : ce qui est en place, ce qui attend, ce qu'on écarte et
pourquoi.

Ce fichier est à la racine, comme `ACCESSIBILITE.md` : `build-apk.yml` ne
filtre que sur `android_keyboard/`, `Dictionnaires/` et `.github/`, donc une
note modifiée ici ne déclenche aucun build d'APK.

**Convention.** Chaque idée porte un numéro, fixe une fois attribué. Quand elle
est en place, elle passe à ✅ avec les fichiers touchés, sa capture d'écran et
son étiquette `27.<idée>.<correctif>` (reprise de la convention
`43.<idée>.<correctif>` du dépôt luxembourgeois). Les étiquettes sont aussi des
tags git locaux, non poussés.

Quand un sujet est tranché, il quitte ce fichier : il devient du code ou une
ligne de `CLAUDE.md`.

---

## A. Le clavier, hors carnet

1. ✅ **La dernière rangée ne passe plus sous la barre du système.**
   *Fait le 2026-12-18*, `27.1.0`, cherry-pick de LuxKeyb `78779e58`
   (`KreyolInputMethodServiceRefactored.adjustForNavigationBarOverlap`,
   `recouvrementDeLaBandeDeNavigation`). Depuis Android 13 le système confie la
   barre de navigation au clavier : il la pose dans notre propre fenêtre, hors
   de tout encart, donc le calcul rendait zéro. Mesuré chez eux sur le même
   Redmi : 68 pixels, le globe du système sur les touches emoji et Entrée.
   **Vérifié** sur l'émulateur Android 16, gestes : `mImeDrawsImeNavBar=true`,
   `NavigationBarFrame` de 126 px dans notre fenêtre, marge passée de 63 à
   126 px. Captures `reports/portage-luxkeyb/27.1.0_avant_derniere_rangee.png`
   et `27.1.0_apres_derniere_rangee.png`. Non-régression vérifiée sur le
   Galaxy A21s (Android 12, trois boutons) : bande du cadre 0 px, marge 0 px,
   rien ne bouge.
2. ✅ **Le changement de clavier atteignable au lecteur d'écran.**
   *Fait le 2026-12-18*, `27.2.0` (`KeyboardLayoutManager`, action
   d'accessibilité sur la barre d'espace). Le globe est dessiné, pas tactile :
   seul l'appui long d'une seconde l'ouvrait. Pas de capture : une action
   d'accessibilité ne se voit pas à l'écran, et la fenêtre du clavier n'entre
   pas dans un relevé `uiautomator`. À reprendre avec TalkBack.
3. ✅ **Le correcteur nomme ses langues.**
   *Fait le 2026-12-18*, `27.3.0` (`kreyol_spellchecker.xml`,
   `subtype_correcteur`). Les trois locales déclarées (`fr`, `gcf`, `ht`)
   portaient la même étiquette : l'écran « Correcteur par défaut » affichait
   trois lignes identiques. `subtype_kreyol` reste au clavier dans
   `method.xml`, où il ne doit pas porter de parenthèse. Une étiquette par
   locale plutôt que le `%1$s` qu'Android remplace lui-même : sa table ne
   connaît pas `gcf` et affichait le code brut, relevé sur l'émulateur. Le
   kréyòl gwadloupéyen s'écrit donc en toutes lettres. Capture
   `reports/portage-luxkeyb/27.3.0_correcteur_langues_nommees.png`.
4. ✅ **La carte d'accueil du correcteur dit quoi faire.**
   *Fait le 2026-12-18*, `27.4.0` (`SettingsActivity.carteCorrecteurAccueil`).
   Le mode d'emploi dormait replié derrière « ⓘ Ce qu'Android va vous
   demander », alors que tout se joue sur « Correcteur par défaut », une ligne
   du bas qu'on prend pour un réglage du correcteur déjà en place. Au passage,
   le nom à choisir s'écrivait « Kréyòl » quand le service s'appelle
   « Correcteur Kreyòl Karukéra », vérifié à l'écran dans la liste d'Android.
   Capture `reports/portage-luxkeyb/27.4.0_carte_correcteur_trois_etapes.png`.

**Écarté : le globe agrandi et cliquable** (LuxKeyb `d0a6666c`, puis `revert`
le jour même). Essayé et retiré par le propriétaire : la zone prenait le tiers
de la barre d'espace, et une espace manquée coûte plus cher que la seconde
d'appui long qu'elle faisait gagner.

---

## B. La fiche du mot : terminée

15. ✅ **Le dos de la carte, qui tient sans défiler.** *Fait le 2026-12-19*,
    `27.15.0`, d'après LuxKeyb `d45e959e` puis `6f1bd5fe` (`FicheDuMot`). Un
    appui bref sur la carte ouverte la retourne : le palier et le numéro, le
    mot en grand, sa nature, sa rareté **en une phrase sans chiffre**, son
    premier sens, puis deux cases, d'où vient la carte et où en est sa
    révision avec une jauge d'un cran par niveau. Trois écarts avec LuxKeyb :
    la nature vient du champ `n` de Chalviraj et non du LOD, donc elle manque
    souvent et la pastille disparaît alors ; le bouton **lod.lu** n'a pas
    d'équivalent kréyòl et n'est pas porté ; et la rareté est dite sans son
    rang, parce que la courbe n'a pas été remesurée depuis Chalviraj (voir
    le point bloquant plus bas) et qu'une phrase vieillit mieux qu'un nombre.
    L'espace libre au milieu du dos est la place du bouton « Voir toute la
    fiche », qui attend l'idée 17. Capture
    `reports/portage-luxkeyb/27.15.0_dos_de_la_carte.png`.
16. ✅ **Le retournement en un seul demi-tour.** *Fait le 2026-12-19*,
    `27.16.0`, même commit que l'idée 15 : le dos ne se voit pas sans lui.
    80 ms jusqu'au profil en accélérant (carré du temps), puis 330 ms de
    glissade qui ralentit (quartique inversée), caméra rapprochée de 9 000 à
    3 000 dp pendant le geste seulement, et à plat la caméra n'a aucun effet,
    donc elle revient sans saut. `DemiTourTest` verrouille **l'asymétrie** du
    geste et non ses durées : un interpolateur symétrique rendrait le
    retournement mou sans que rien d'autre échoue.
17. ✅ **La carte branchée sur la fiche du Dictionnaire.** *Fait le
    2026-12-19*, `27.17.0`. Leur 45.0.0 donne au dictionnaire la fiche de la
    carte ; ici c'est **l'inverse** qui était utile, la fiche du Dictionnaire
    (`DictionaryFragment.contenuFiche`, 26.2.0) étant déjà la plus riche des
    deux, tous les sens, jusqu'à trois phrases du corpus avec leur crédit,
    les mots voisins, les autres graphies et les sources. La recopier au dos
    de la carte en ferait deux à tenir d'accord.

    Les deux liens, posés et vérifiés dans les deux sens sur l'A21s :
    « Voir toute la fiche » au pied du dos de la carte ferme le carnet et
    ouvre l'onglet Dictionnaire sur le mot (par `rechercheDemandee`, le
    chemin que l'accueil du jour emprunte déjà pour le mot du jour) ;
    « Voir ma carte dans Sanblé » au pied de la fiche rouvre le carnet
    d'emblée sur la carte (`CarnetFragment.surLaCarte`, argument consommé au
    premier chargement, pour qu'une rotation ne rouvre pas la carte qu'on
    vient de refermer). Le second bouton n'apparaît que si le mot est au
    carnet : ouvrir une collection où il ne figure pas ne dirait rien de
    vrai. Capture `reports/portage-luxkeyb/27.17.0_les_deux_liens.png`.
18. ✅ **« Où le gagner », en barres par jeu.** *Fait le 2026-12-19*,
    `27.18.0`, d'après LuxKeyb 45.0.0 (`OuTrouver`, `FicheComplete.barre`).
    Au pied de la fiche du Dictionnaire, juste avant SOURCE : une ligne et
    une barre par jeu qui porte le mot, « 🧩 Mokwaré : 7 grilles, 3,9 % sur
    180 ». Trois écarts avec LuxKeyb : la section vit dans la fiche du
    Dictionnaire et non dans une `FicheComplete` qu'on n'a pas (suite de
    l'idée 17) ; elle est calculée **hors du fil principal** et n'apparaît
    qu'une fois comptée, un titre suivi d'un vide se lisant comme une
    réponse ; et les indices de case de série (`OuTrouver.texte`) ne sont pas
    portés, c'est une autre idée. Seuls les trois jeux à actif livré sont
    comptés, Mokwaré, Mo an plas et Fraz a twou : les trois autres tirent au
    hasard dans le dictionnaire, et leur promettre un mot serait une
    promesse qu'on ne tient pas. La barre ne descend jamais sous 1,5 % de
    large : deux grilles sur 180 se trouvent quand même, et une barre de zéro
    pixel dirait le contraire. Capture
    `reports/portage-luxkeyb/27.18.0_ou_le_gagner.png`.
19. ✅ **La courbe des révisions dans le temps.** *Fait le 2026-12-19*,
    `27.19.0`, d'après LuxKeyb 45.1.0 (`HistoriqueRevision`,
    `CourbeRevision`). Le niveau d'une carte, de 0 à « acquise », jour après
    jour, en marches d'escalier : un niveau ne change qu'à une révision et
    tient jusqu'à la suivante. Point vert pour une réussite, rouge pour une
    carte qui repart du début, pointillé qui tient le dernier niveau jusqu'à
    aujourd'hui.

    **C'est la seule chose datée que l'application garde de ce que le joueur
    a fait.** `carnet_revisions.xml` a donc son propre fichier, exclu des
    deux fichiers de règles de sauvegarde, cloud **et** transfert d'appareil,
    et `BackupRulesTest` le vérifie : le carnet suit le joueur sur un nouveau
    téléphone, son journal d'apprentissage non. Ne pas le replier dans
    `kreyol_carnet_prefs`, qui voyage, lui.

    Un écart avec LuxKeyb : la courbe vit dans la **fiche du Dictionnaire**
    et non au dos de la carte. Le dos tient dans la hauteur de la carte sans
    défiler (idée 15) et il reste à peu près 95 dp de libre : une courbe de
    150 dp l'en ferait sortir, ou obligerait à la réduire au point que les
    six niveaux ne se lisent plus. La fiche, elle, défile. `Carnet.noter`
    journalise, `Carnet.retirer` oublie (une carte cédée puis regagnée repart
    de zéro). `HistoriqueRevisionTest` verrouille l'encodage, le saut d'un
    morceau illisible et les trois cas du point de départ. Capture
    `reports/portage-luxkeyb/27.19.0_courbe_des_revisions.png`.
20. ✅ **Le tableau d'identité, très réduit.** *Fait le 2026-12-19*,
    `27.20.0`, d'après LuxKeyb `IdentiteMot`. Le LOD leur donne genre,
    pluriel, conjugaison, API phonétique, niveaux A1/A2 ; le kréyòl n'a rien
    de cela, et `IdentiteMot` ne se porte donc pas, il se refait.

    Section **CE MOT ET VOUS** dans la fiche du Dictionnaire, trois lignes au
    plus, et **aucune ligne vide** : « Tapé 0 fois » se lirait comme un
    reproche. *Dans les textes* dit la fréquence du mot au corpus en une
    phrase et non en rang, pour la raison déjà donnée à l'idée 15 ; *Au
    clavier* le nombre de fois qu'on l'a écrit (`PreuveDeFrappe.foisEcrite`,
    nouvelle) ; *Au carnet* « Gagnée le … dans … » quand il y est. Nature,
    registre, autres graphies et phrases d'auteurs ne sont pas repris ici :
    la fiche les montre déjà, chacun à sa place.

    Le compteur du clavier ne sort pas de l'appareil, et l'afficher n'y
    change rien : il reste exclu des deux fichiers de règles de sauvegarde.
    Toute idée qui voudrait le **ranger ailleurs** doit refaire ce
    raisonnement. Calculée hors du fil principal, comme l'idée 18 : elle lit
    les rangs du dictionnaire (1,2 Mo) et le fichier d'usage. Capture
    `reports/portage-luxkeyb/27.20.0_ce_mot_et_vous.png`.

**Écartés :** le bouton 🔊 (idée 31 chez eux : il lit `lod.lu`, aucune source
équivalente en kréyòl, et faire lire du kréyòl par la synthèse française
serait pire que rien) ; la conjugaison et la déclinaison en onglets (le kréyòl
fléchit peu, aucune source ne donne de tables) ; les synonymes en cartes,
**déjà faits ici** en 26.2.0 sous le nom « mots voisins ».

---

## C. Le sachet et sa déchirure

21. ✅ **`Sensations` : un geste, un son, une vibration, décidés au même
    endroit.** *Fait le 2026-12-19*, `27.21.0`, d'après LuxKeyb 46.1.0 et
    46.2.0. Trois matières seulement, le **film** pour ce qu'on froisse, le
    **métal** pour ce qui se découvre, l'**air** pour ce qui change d'état ;
    rien au-dessus de 400 ms sauf la très rare, la série et la fin de
    session ; et **aucun son ne sanctionne jamais une erreur**.

    Dix-sept gestes câblés : la série complétée, le retournement et la montée
    d'air de la pochette, le carillon du palier, le feuilletage, l'éventail
    d'un casier, le retournement et le feuilletage du lecteur, les deux
    réponses et le bilan de Sonjé, et les gestes des six jeux (lettre posée,
    mot trouvé, essai raté, grille bouclée). La porte de l'Adventskalenner
    n'est pas portée, faute de calendrier de décembre (idée 33).

22. ✅ **Un son par palier.** *Fait le 2026-12-19*, `27.22.0`, d'après
    LuxKeyb 46.1.0 (`Carillon`, 400 l. ici). Souffle, une note, deux notes,
    carillon : tout est synthétisé par l'appli, jamais un enregistrement, et
    muet dès que le téléphone est en silencieux ou en vibreur.

    **À faire écouter au propriétaire** : les vingt-et-un `.wav` sont dans
    `reports/sons-carnet/`, produits par
    `testDebugUnitTest --tests "*CarillonTest" -Pplanche=<dossier>`, dont
    deux suites bout à bout, la découverte d'une carte et les trois sons du
    sachet (qui ne sont encore joués nulle part : idées 23 et 24). Rien
    n'imite un feu d'artifice : c'est du papier, du métal et de l'air.
    `CarillonTest` verrouille la hiérarchie des volumes, qui est tout
    l'habillage : la lettre d'un jeu est le son le plus discret de l'appli,
    « pas su » ne sonne jamais plus fort que « je savais », et une série
    complétée passe au-dessus du carillon d'une très rare.

    **Pas encore entendu sur un téléphone** : l'A21s était en silencieux
    pendant la séance et il est partagé avec un autre processus, donc je ne
    lui ai pas changé son mode sonnerie. Ce qui est vérifié, ce sont les
    échantillons eux-mêmes et le fait que `Carillon.permis` se taise
    (`CarillonTest`), pas la sortie audio.
23. ✅ **Le geste de déchirer avant chaque pochette de fin de partie.**
    *Fait le 2026-12-19*, `27.23.0`, d'après LuxKeyb à son `3129870d`.
    `Pochette.ouvrir` pose la pochette scellée avant le `Booster`, pour les
    six jeux. Un appui déchire tout seul, pour qui ne glisse pas ou ne le
    peut pas, et les animations réduites ouvrent sans attendre. La carte
    d'accueil garde l'ouverture directe : elle est offerte, pas gagnée.
    `Dechirure.poser` verrouille l'orientation le temps du geste
    (`FigerOrientation`), sinon une rotation au milieu de la déchirure
    recrée l'activité et emporte la pochette avant qu'elle ait rendu ses
    cartes.

24. ✅ **Le sachet de cartes, en madras : demandé par le propriétaire le
    2026-12-25** (« prends ce sachet en modèle mais garde le madras »),
    `27.22.0`, `carnet/FaceSachet.kt`. Cela annule le refus ci-dessous pour
    la construction du sachet ; le tissu, lui, reste. Le château et les
    collines du modèle sont devenus la pointe des Châteaux et l'écume.

    *Avant :* ❌ **Le sachet plastifié : refusé par le propriétaire le 2026-12-19
    (« pas sur un sachet plastifié »). La pochette reste en kraft.** *Examiné le 2026-12-19, pas porté.* Leur 45.2.0
    remplace le papier par un film brillant à soudures cannelées et fente de
    suspension, d'après un sachet du commerce. **C'est un changement de
    matière**, et la matière de ce carnet est le papier : les trente-deux
    paysages sont des feuilles découpées, à grain et tranche de kraft (skill
    `direction-artistique`, validée par le propriétaire le 2026-11-07). Un
    film plastique au milieu de cela se tiendrait tout seul.

    Ce qui est livré est donc leur pochette **kraft**, celle d'avant
    `4c80e3f5` : dents de scie, pointillés, lueur, reflet qui respire. Deux
    écarts en plus : elle ne porte le nom d'aucun jeu, puisque les six y
    mènent, mais celui de la collection, **Sanblé** (forme attestée) ; et
    son emblème est le logo Potomitan sur une pastille crème cerclée d'or,
    le logo étant opaque sur fond blanc et faisant sans elle un autocollant
    carré. Planche : `PlanchePochetteTest -Pplanche=<dossier>`, trois images
    dans `reports/portage-luxkeyb/pochette/`.

    **Vérifié sur l'A21s le 2026-12-19** : partie de Mots Mélangés gagnée
    (10 mots), la pochette arrive scellée, la fente s'ouvre sous le doigt
    avec sa lueur en tête, la bande part et le dos gravé monte dans le halo
    du palier, puis la carte `magazen` s'ouvre sur « 1 / 10 ». Captures
    `27.23.0_pochette_a21s_*.png` et `27.25.0_pochette_a21s_carte_monte.png`
    dans `reports/portage-luxkeyb/`.

25. ✅ **La lueur sur les pointillés, les éclats, la colonne de lumière.**
    *Fait le 2026-12-19*, `27.25.0`, même commit que l'idée 23 : leurs idées
    19, 21 et 22 sont dans la même `Dechirure`. Une lueur court le long des
    pointillés, la bande part en éclats, et une colonne de lumière à la
    couleur du meilleur palier monte du sachet ouvert avant que la première
    carte en sorte.

    Leur correctif de performance de 46.2.1 est repris au passage, bien
    qu'il visât leur éventail de trois dos : `Ornement.dosOrne` est le
    dessin le plus cher de l'appli (95 ms à cette taille, mesuré chez eux),
    et la carte qui monte le redessinait à chaque image. Il est gravé une
    fois dans une image en mémoire (`dosPret`), rendue à la mémoire au
    détachement.
26. ✅ **Les deux correctifs de performance du sachet : rien à porter.**
    *Vérifié le 2026-12-19*, pas de tag, rien n'a changé dans le code. Leurs
    46.2.1 et 46.2.2 corrigent `Dechirure.kt`, le sachet, que nous n'avons
    pas (idées 23 et 24, ouvertes).

    Le danger qu'ils décrivent nous guettait quand même : `Ornement.dosOrne`
    est le dessin le plus cher de l'appli, 24 ms à la taille d'une carte, et
    leur sachet le regravait trois fois par image. Chez nous il n'est appelé
    qu'à un seul endroit, `DosDeCarte.onDraw` dans `Booster.kt`, et la vue
    reçoit `LAYER_TYPE_HARDWARE` **avant** la moindre animation : le
    retournement rejoue une couche déjà gravée, il ne redessine rien. Aucun
    des quatre `invalidate()` de `Booster.kt` ne vise ce dos ; ils
    appartiennent aux quatre vues d'effets (`EclatCarte`, `RefletCarte`,
    `FrappePoincon`, `RayonsRarete`), qui ne tracent que des dégradés.

    À refaire si les idées 23 et 24 amènent le sachet : c'est là que leur
    correctif reprendra tout son sens.

---

## D. Le carnet : confort et navigation

Tout ce bloc est sans langue et se porte bien. Rien n'existe ici.

5. ✅ **Chercher un mot dans la collection.** *Fait le 2026-12-18*,
   `27.5.0`, d'après LuxKeyb `6cc59b28` (`CarnetFragment.correspond`,
   `cleDeRecherche`). Par le mot, ses autres graphies ou son sens, accents
   pliés, et le compte en tête suit le filtre. **Les « autres formes » ne
   sont pas les leurs** : LuxKeyb cherche dans la famille de flexions du
   LOD, que le kréyòl n'a pas. À sa place, les deux champs que Chalviraj
   donne et que rien ne lisait encore, `va` les autres graphies (386) et
   `fr` les clés de recherche françaises (1 197). La seconde est la plus
   utile, parce que 350 de ces clés sont des mots qu'aucun texte affiché ne
   porte : qui tape « véranda » trouve la carte de `galri`, que la glose
   seule n'aurait pas rendue. Capture
   `reports/portage-luxkeyb/27.5.0_chercher_un_mot.png`.
6. ✅ **« Gagnée le 3 novembre 2026 dans Mokwaré » sous la carte ouverte.**
   *Fait le 2026-12-18*, `27.6.0`, d'après LuxKeyb `8a6d6942`
   (`CarteCarnet.provenance`, `LecteurCartes`, `ProvenanceCarteTest`). Le
   carnet gardait les deux informations et ne les disait qu'en images, par le
   médaillon de provenance et la saison du décor. Trois tournures : un jeu, la
   carte de bienvenue, une carte reçue. Pas la quatrième de LuxKeyb, la carte
   en papier, qui est à eux. **La date est écrite en français**, et non dans
   la langue du téléphone comme chez eux : l'application n'a qu'une langue, et
   suivre la locale donnait « Gagnée le November 3, 2026 ». Capture
   `reports/portage-luxkeyb/27.6.0_provenance_sous_la_carte.png`.
7. ✅ **Verrouiller une carte pour ne pas la céder par erreur.**
   *Fait le 2026-12-18*, `27.7.0`, d'après LuxKeyb `076521a2` (`Verrous`,
   un bouton rond 🔒 / 🔓 à côté de « Céder »). Céder retire la carte du
   carnet : c'est le seul geste du carnet qui fasse perdre quelque chose.
   Verrouillée, « Céder » pâlit sans disparaître et refuse, au lecteur comme
   au chemin du carnet. Le verrou tient dans son propre fichier de
   préférences, `carnet_verrous` : c'est une préférence du joueur, pas une
   propriété de la carte, et il ne suit pas la carte quand elle change de
   téléphone. **Le message de refus est raccourci** par rapport au leur :
   un toast Android tient sur deux lignes et le leur était coupé en plein
   mot sur l'A21s. Capture
   `reports/portage-luxkeyb/27.7.0_carte_verrouillee.png`.
8. ✅ **Une phrase d'aide sous la carte, les trois premières fois.**
   *Fait le 2026-12-18*, `27.8.0`, d'après LuxKeyb `5521bbe8`
   (`LecteurCartes.aide`, `carte_aide_gestes`). Comptée dans son propre
   fichier de préférences, `lecteur_cartes`, et jamais montrée quand le
   téléphone demande des animations réduites, puisque la carte ne s'y
   incline pas. **Le texte n'est pas celui de LuxKeyb** : le leur annonce
   d'abord le retournement sur la fiche du mot, que le carnet créole n'a pas
   encore (idée 15). Ici la phrase ne promet que ce que la carte sait faire,
   l'inclinaison (idée 9) et le glissé vers la voisine. À réécrire le jour
   où la fiche arrive. Capture
   `reports/portage-luxkeyb/27.8.0_phrase_aide_gestes.png`.
9. ✅ **Incliner la carte avec le doigt.** *Fait le 2026-12-18*, `27.9.0`,
   d'après LuxKeyb `ea54cd2a` puis `d52be646` (`Carton.prendreEnMain`,
   `VoileGlissable.lentSurLaCarte`, `Inclinaison.figer`). Jusqu'ici le doigt
   n'écrivait que dans la lumière : il déplaçait un reflet, jamais l'assiette
   du carton. Désormais un doigt immobile un quart de seconde, ou qui part
   sous 500 dp/s, prend la carte en main et la tourne vers lui jusqu'à 20° ;
   un geste vif feuillette comme avant. Les deux versions de LuxKeyb sont
   portées d'un coup, la seconde étant le correctif de la première : l'appui
   long seul faisait changer de carte quand on voulait l'incliner.
   `Inclinaison.figer` vient de leur `d45e959e` (fiche du mot), et il est
   indispensable ici : sans lui le capteur de pesanteur réécrit `rotationY`
   soixante fois par seconde et efface l'inclinaison du doigt avant qu'elle
   se voie. Capture
   `reports/portage-luxkeyb/27.9.0_inclinaison_au_doigt.png`.

   **Piège de mesure, pour la suite** : `adb shell input swipe` lève le doigt
   à la fin du geste, et une capture prise après la levée montre une carte
   déjà revenue d'aplomb, donc un portage qui a l'air mort. Tenir le doigt
   avec `input motionevent DOWN / MOVE / UP`, capturer entre les deux.
10. ✅ **La carte qui flotte au repos, et la pesanteur ramenée à 6°.**
    *Fait le 2026-12-18*, `27.10.0`, d'après LuxKeyb `392e50ab` puis
    `3dc030cd` (`Inclinaison.flottement`, `AMPLITUDE_PESANTEUR`). Comme pour
    l'idée 9, les deux versions sont portées d'un coup, la seconde étant la
    retouche demandée par le propriétaire de LuxKeyb : la pesanteur et le
    doigt partageaient un seul débattement de vingt degrés, si bien qu'on ne
    pouvait pas calmer l'une sans amollir l'autre. La pesanteur est subie et
    le doigt est voulu, donc 6° pour le capteur et 20° pour le doigt. Au
    repos la carte joue cinq mouvements sur des périodes qui ne bouclent
    jamais ensemble (4,6 / 6,7 / 8,9 / 7,3 / 5,6 s) : hauteur, dérive, pivot
    dans le plan, tangage, roulis. Mesuré sur A21s : deux captures à quatre
    secondes d'écart diffèrent de 390 000 pixels, contre 2 000 avant.
    Montage `reports/portage-luxkeyb/27.10.0_flottement_quatre_secondes.png`.
    **Reste à juger en main par le propriétaire** : le pivot dans le plan est
    le seul des cinq à faire pencher le texte.
11. ✅ **Le halo du palier derrière la carte ouverte.** *Fait le 2026-12-18*,
    `27.11.0`, cherry-pick de LuxKeyb `74bc1b4e` (`LecteurCartes.halo`,
    `HaloCarte`). Le halo radial de la pochette (`HaloRarete`) est fait pour
    une carte qui arrive au milieu du noir ; derrière une carte ouverte qui
    prend toute la largeur, il ne dépassait plus. Celui-ci suit le bord, glisse
    à l'opposé de l'inclinaison et s'efface quand la carte passe de profil.
    Peint une fois en quart de résolution, puis recopié. Une commune n'en a
    pas. Capture `reports/portage-luxkeyb/27.11.0_halo_tres_rare.png`.
12. ✅ **Filtres de la vue Séries, et le thème du jour.** *Fait le
    2026-12-18*, `27.12.0`, d'après LuxKeyb `158e4e1a` et `8e3ad4d3`
    (`FiltreSeries`, `Series.duJour`, `majTheme`). Trois filtres sous les
    tris : Toutes, Les plus avancées (la part remplie décide, puis le nombre
    de cases qui manquent), Complètes, chacun avec sa phrase quand il ne
    rend rien. Le thème du jour est une série encore à compléter, la même
    toute la journée, tirée au sort sur le numéro du jour ; un bandeau en
    tête du carnet l'annonce et le toucher ouvre la vue Séries, où elle
    passe en premier. Pas de récompense ni de compte des jours de suite :
    c'est une suggestion, pas un devoir. **Deux choses de LuxKeyb sont
    écartées** parce qu'elles appartiennent à leur refonte des séries en
    pages thématiques, que nous n'avons pas : les titres longs
    (`titreComplet`) et le regroupement `premieresPages`. Le tri stable
    d'avant le tirage se fait donc sur `serie.id` et non sur `idFete`.
    Captures `reports/portage-luxkeyb/27.12.0_filtres_series.png` et
    `27.12.0_theme_du_jour.png`.
13. ✅ **« 3 cartes à une révision d'être acquises », en tête du carnet.**
    *Fait le 2026-12-18*, `27.13.0`, d'après LuxKeyb `e6985ac1`
    (`CarnetFragment.presqueAcquises`, `majPresqueAcquises`,
    `carnet_presque_acquises`). La jauge NIVEAU et le sceau d'une carte
    acquise le disaient déjà carte par carte ; rien ne le disait en haut du
    carnet. Une invitation à réviser, sans compte à rebours ni date limite ;
    le toucher bascule le tri sur Étagère, où le dernier casier avant le
    sceau montre ces cartes. Caché quand le compte est nul. Capture
    `reports/portage-luxkeyb/27.13.0_presque_acquises.png`.
14. ✅ **Les titres gagnés en jouant.** *Fait le 2026-12-19*, `27.14.0`,
    d'après LuxKeyb `a2588d55` (`Titres`, section au haut de « Kréyòl an
    mwen »). Les titres à venir se montrent avec ce qu'il faut faire : rien
    de caché, rien à deviner, et un titre gagné reste même si la carte qui
    l'a valu a été cédée. **Neuf titres et non onze** : « Carte en papier »
    et « Calendrier complet » n'ont pas d'objet ici, la carte imprimée et
    l'Adventskalenner étant restés au clavier luxembourgeois. Les noms sont
    en français, comme chez eux, donc rien n'est inventé en kréyòl ; si le
    propriétaire en veut en kréyòl, ils se choisiront parmi des formes
    attestées et c'est sa décision. Les rangs de fréquence (1,27 Mo) se
    lisent hors du fil principal, la grille se remplit quand ils arrivent.
    Capture `reports/portage-luxkeyb/27.14.0_mes_titres.png`.

---

## E. Les jeux

27. ✅ **Son et vibration dans les six jeux.** *Fait le 2026-12-19*,
    `27.27.0`, dans le même commit que l'idée 21, dont c'est la moitié
    « jeux ». Quatre gestes : la lettre posée, traversée ou tapée ; le mot
    trouvé, verrouillé ou validé ; l'essai qui ne passe pas ; la grille
    bouclée.

    Les deux derniers sont **muets** et ne font que vibrer. Une erreur ne
    sonne pas, parce qu'un bruit d'échec n'apprend rien à qui se trompe en
    apprenant une langue ; et une grille bouclée non plus, parce que la
    pochette qui s'ouvre juste après a les siens, et que deux fanfares qui
    se chevauchent n'en font pas une plus belle.

    Une partie dure dix minutes et une carte se découvre en trois secondes :
    les gestes des jeux passent donc sous ceux du carnet, et la lettre posée
    est le son le plus discret de l'appli (verrouillé par `CarillonTest`).
28. ✅ **Un seul réglage « Sons des cartes »** qui les gouverne tous.
    *Fait le 2026-12-19*, `27.28.0`, dans le même commit que l'idée 21 : un
    habillage sonore sans interrupteur ne se livre pas. Carte « Cartes et
    jeux » dans « Réglages du clavier », au-dessus d'« Écriture ».

    **Séparé du « Son de frappe »**, et c'est le point : quelqu'un peut
    vouloir taper en silence et entendre quand même ce qu'il gagne, ou
    l'inverse. La vibration, elle, suit « Vibration à la frappe », puisque
    tout passe par `KeyFeedback.onRevelation`. Actif par défaut, et de toute
    façon muet en silencieux et en vibreur.

    **Vérifié sur l'A21s le 2026-12-19**, le téléphone sorti du mode
    silencieux pour l'occasion (accord du propriétaire). Le retournement
    d'une carte ouvre bien un `AudioTrack` de l'appli sur le haut-parleur
    (`usage=USAGE_GAME content=CONTENT_TYPE_SONIFICATION`, `deviceId:3`,
    `state:started` dans `dumpsys audio`). Interrupteur coupé : plus aucun
    lecteur ne démarre. Remis : le son revient. C'est le réglage qui
    gouverne, pas le hasard.

29. ✅ **La fiche d'un jeu.** *Fait le 2026-12-19*, `27.29.0`, sur
    décision du propriétaire de la dégeler. Une ligne « Ce qu'on y gagne › »
    sous les trois jeux dont les mots sont **livrés** (Mokwaré, Mo an plas,
    Fraz a twou) ouvre une fiche : mots à gagner, déjà au carnet, cartes par
    grille, la plus rare, et la part de chaque palier en barres portant
    **symbole et couleur**, jamais la couleur seule. Les trois autres jeux
    tirent au hasard dans le dictionnaire à chaque partie : une fiche ne
    pourrait rien en dire de vrai, ils n'en ont pas.

    **Le gel du point G ne s'appliquait pas vraiment ici, et la mesure l'a
    montré.** Les barres ne montrent pas les 23 / 28 / 23 / 26 % du vivier
    élargi, mais **49 / 27 / 15 / 9** pour Mokwaré et **42 / 28 / 20 / 10**
    pour Mo an plas : les grilles ont été engendrées sur la table CC BY-SA
    seule, avant Chalviraj, donc leur vivier suit encore l'ancienne courbe.
    La fiche ne dit donc rien de faux ; elle rend ce décalage visible, là où
    il ne se lisait nulle part.

    Deux défauts trouvés sur l'A21s et corrigés : la fiche lisait les rangs
    dans la table du carnet, qui ne connaît que les mots déjà gagnés, donc
    les 384 mots de Mokwaré pas encore possédés sortaient sans rang et donc
    très rares (« 98 % de très rares », et une garantie fausse) ; et le
    dialogue suivait le thème sombre du téléphone alors que ses encres sont
    celles de l'application, qui est claire. `FicheJeuReelleTest` appelle
    maintenant le vrai calcul et refuse qu'un palier dépasse 60 %.

30. ✅ **Une promesse vraie, vérifiée par un test... et elle est fausse.**
    *Fait le 2026-12-19*, `27.30.0`, même commit. `FicheJeu.garantie` ne rend
    un palier que si **toutes** les grilles le tiennent, et le résultat est
    calculé, jamais écrit en dur : l'écran ne peut pas mentir.

    **Mesuré sur les actifs livrés, aucune garantie n'est tenable.** 64 des
    180 grilles de Mokwaré ne contiennent que des mots communs, et une grille
    de Mo an plas sur 180 aussi. La fiche n'affiche donc aucune ligne de
    garantie, ce qui est le comportement voulu : mieux vaut ne rien promettre
    que promettre à peu près. Le commun n'est jamais une promesse non plus,
    étant le palier le plus bas.

    `FicheJeuTest` fige cette mesure dans les deux sens : il casse si une
    régénération rend la garantie **tenable** (il faudra alors vérifier que
    la fiche l'affiche) comme si elle déplace la courbe des grilles de plus
    de quatre points. C'est ce que l'idée demandait : une promesse qui peut
    être démentie.

    **Pour la rendre vraie**, il faudrait que `generate_crossword.py` impose
    au moins un mot au-dessus du rang 800 par grille. C'est une contrainte de
    génération, donc votre appel, et elle coûterait des grilles.

---

## F. Le rituel quotidien

31. ✅ **Le mot du jour dans une pochette à déchirer.** *Fait le
    2026-12-19*, `27.31.0`, d'après LuxKeyb 45.1.0. Leur phrase valait ici
    mot pour mot : « c'est le seul rituel quotidien qui ne donne rien ». La
    carte de l'accueil montre « ✂ À déchirer » jusqu'à ce qu'on ouvre le
    sachet ; le mot et sa glose n'apparaissent qu'après.

    **La pochette est gardée par mot, pas par date** : oubliée, elle attend,
    et personne ne perd rien à ne pas ouvrir l'appli un jour. Ni jours de
    suite comptés, ni notification. Le fichier `kreyol_mot_du_jour` est
    exclu du transfert d'appareil comme le dernier jeu joué : savoir quel
    jour quelqu'un a ouvert sa pochette est une trace d'usage
    (`BackupRulesTest`).

    Deux écarts avec eux. Le sachet porte **« Mot du jour » en français** :
    aucune des deux tables de gloses ne donne de composé créole pour cela, et
    la règle ici est de ne pas en forger un (eux ont écrit `Dageswuert` et
    l'ont mis en attente de relecture). Et leur `MotDuJour` ne tire pas comme
    le nôtre : ils cherchent un mot **non encore écrit**, en épuisant une
    bande avant d'ouvrir la suivante, et leurs bandes sont les seuils de
    `Rarete`, ceux-là même qui sont gelés ici (point G). Notre tirage pondéré
    de l'idée 32 reste.

    **Vérifié sur l'A21s le 2026-12-19** : l'accueil montre « ✂ À déchirer »,
    la pochette « Mot du jour · 1 CARTE » s'ouvre au doigt et découvre `pann`
    « suspendre, étendre, prendre ». Après un arrêt forcé de l'appli elle
    reste ouverte (`kreyol_mot_du_jour.xml` ne retient que `mot_ouvert`).
    Corrigé au passage : « Voir dans le dictionnaire › » restait affiché sous
    « À déchirer », promettant la fiche d'un mot qu'on ne connaît pas encore.
32. ✅ **Le mot du jour tiré par bandes de fréquence.** *Chiffré puis fait
    le 2026-12-19*, `27.32.0`. Mesure sur les 2 850 formes glosées :
    23,5 / 28,1 / 22,6 / **25,8 %**. Un jour sur quatre tombait donc sur un
    mot qu'on ne lit presque jamais. Le défaut est bien le leur, mais plat :
    rien à voir avec leurs quatre très rares sur cinq, le vivier créole
    n'ayant pas leur immense queue de 38 000 formes.

    Le vivier est coupé en quatre bandes égales dans l'ordre des fréquences
    et la bande tirée selon des poids 40 / 30 / 20 / 10 (`MotDuJour`). Les
    bandes sont des **quarts du vivier, pas les seuils de `Rarete`** : ces
    seuils n'ont pas été remesurés depuis Chalviraj et leur révision est une
    question ouverte du propriétaire (point G), dont ce tirage ne dépend
    donc pas. `MotDuJourTest` verrouille la pente, pas les poids.

    Deux choses réparées au passage. Le tirage lisait les clés de
    `creole_dict_with_usage.json` : `JSONObject.keys()` les rend dans
    l'ordre d'une table de hachage, ce qui ne se voyait pas tant que le
    tirage était uniforme mais ne donne aucun rang. Il lit maintenant
    `creole_dict.json`, rangé par fréquence. Et le compte « écrit n fois »
    ne lisait pas le bon champ : il prenait l'entier brut de l'entrée là où
    le format courant est un objet `{"frequency":…,"user_count":…}`, donc il
    rendait 0 pour tout le monde depuis la migration de ce format.
33. ✅ **Le calendrier de Chanté Nwèl.** *Fait le 2026-12-19*, `27.33.0`,
    sur décision du propriétaire de passer outre les trois réserves. Une case
    par jour du 1er au 24 décembre, et derrière chacune un mot de la saison.
    Le bandeau de l'onglet Jé, sous celui de Sanblé, est la **seule** chose
    qui en parle : pas de notification, pas de pastille, pas de jours de
    suite comptés. Une case oubliée attend jusqu'au 6 janvier.

    Les trois réserves, et ce qui en a été fait :

    - **Le nom n'a pas été inventé, il existait.** `Souvenir.Fete.CHANTE_NWEL`
      nomme la fête du 1er au 24 décembre depuis la v23.1.0 et éclaire déjà
      les cartes gagnées pendant cette fenêtre. Le calendrier lui emprunte son
      nom et ses dates ; rien de créole n'a été écrit pour l'occasion.
    - **Le décor de `carnet/noel-kreyol` n'a pas été tiré**, pour ne pas
      ouvrir un second chantier : les cartes de décembre portent déjà les
      guirlandes de `Souvenir`, ce qui se voit sur la carte livrée du 19.
      La branche reste entière.
    - **La date est restée ce qu'elle est.** Dix-neuf cases s'ouvrent d'un
      coup, et c'est exactement ce que la doctrine du portage prévoit : une
      case oubliée attend. Livré en novembre il aurait été meilleur ; livré
      maintenant il n'est pas abîmé.

    Deux écarts de forme avec l'original, chacun pour une raison :

    - **Les portes sont en kraft, pas en rouge et or.** Le papier est celui de
      la pochette (`Dechirure.KRAFT`), le numéro est gravé en or comme le mot
      l'est sur son dos. Le rouge et or aurait importé une imagerie avec le
      mécanisme, alors que le carnet a déjà sa matière.
    - **Une case ouvre la vraie pochette.** Elle ne verse pas la carte : elle
      appelle `Pochette.ouvrir`, donc on déchire le sachet, qui porte « Chanté
      Nwèl », et les cartes sortent comme après une partie. C'est l'idée 23
      appliquée ici : la récompense se prend.

    Un défaut trouvé sur l'A21s : le bandeau était d'abord dans le carnet, qui
    s'ouvre en **dialogue**, donc la pochette d'une case s'accrochait au
    contenu de l'activité, c'est-à-dire derrière lui, et rien n'apparaissait.
    Il est passé sous la bannière Sanblé de l'onglet Jé, où la pochette
    s'ouvre comme celle d'un jeu.

    **Les guirlandes du décor de décembre sont parties le même jour**, le
    propriétaire ayant rappelé qu'« elles ne sont pas une décoration de Noël
    en Guadeloupe et que l'option passait par des plantes et fleurs typiques
    de la saison et de culture ». Deux chaînettes d'ampoules électriques
    venaient telles quelles de LuxKeyb, où c'est juste. À leur place, deux
    touffes peintes au premier plan : anthurium, balisier et pois d'Angole,
    qui se récolte en décembre et fait le plat de la fête, les trois pris
    dans la liste de flore de la skill `carnet-paysages`. Les points dorés
    qui scintillaient (`Lumieres`) sont partis aussi, puisqu'ils étaient la
    même guirlande sous sa forme animée ; décembre est un mois d'hivernage,
    donc l'averse tombe toujours. Trois états écartés en chemin, vus sur
    l'A21s : seize fleurs semées font des confettis, une touffe posée sur le
    relevé des objets pousse **sur la mer** (le relevé compte l'eau), et des
    touffes à 0,95 de la hauteur sortent par le bas de la fenêtre. Vérifié de
    jour et de nuit sur une carte très rare.

    Les **24 mots** sortent du dictionnaire livré et des deux tables de
    gloses, jamais de ma main, et `ChanteNwelTest` le revérifie sur les
    actifs, accents compris. L'ordre raconte la soirée : le mois, la lumière,
    la maison, les gens, la table, ce qu'on y mange, les épices, ce qu'on
    boit, le ka, le chant, le chœur qui répond, la danse, et `nwèl`.
    Quatorze sont communs et dix peu communs, aucun n'est rare : ce sont les
    mots de tous les jours, donc les plus fréquents du corpus, et choisir plus
    rare aurait voulu dire choisir sur le rang plutôt que sur le sens.

**Écartée pour l'instant : la pochette de la semaine.** Non tranchée chez eux,
et leur analyse s'applique ici en plus dur : une pochette qui verse des cartes
sans qu'on joue saturerait les casiers de Sonjé. Leur piste `c` est la bonne
si on la reprend un jour : le mot ne devient une carte que s'il est écrit au
clavier, ce que `PreuveDeFrappe` sait déjà lire.

---

## G. Ce qui bloque, et qu'il faut trancher avant

**La courbe de rareté n'a pas été remesurée depuis Chalviraj.** Les seuils
800 / 2 000 / 3 500 ont été mesurés sur 622 mots glosés et donnaient
42 / 28 / 20 / 10 %. Sur les 2 850 que les deux tables couvrent maintenant, ils
donnent **23 / 28 / 23 / 26 %**. `CarnetRareteTest` ne passe encore que parce
qu'il lit la table CC BY-SA seule, c'est-à-dire un vivier où le jeu ne pioche
plus.

**Mise à jour du 2026-12-19, en livrant les idées 29 et 30 :** le gel ne
valait pas pour elles. Les grilles des trois jeux à mots livrés ont été
engendrées sur la table CC BY-SA seule, avant Chalviraj : leur vivier suit
donc encore l'ancienne courbe (49 / 27 / 15 / 9 pour Mokwaré, 42 / 28 / 20 / 10
pour Mo an plas). Leurs fiches disent donc vrai. Le décalage ne concerne que
ce qui pioche dans le vivier élargi, c'est-à-dire les trois jeux à tirage et
le carnet. La fiche d'un jeu est d'ailleurs le premier écran où cette courbe
se lit, ce qui aidera à trancher.

Reste gelée **la rareté affichée sur ce qui pioche dans les 2 850 mots**. Restaurer l'ancienne courbe demanderait environ
1 560 / 3 160 / 4 530, ce qui recalcule la rareté de cartes déjà gagnées : la
décision revient au propriétaire.

---

## H. Ce qu'on n'emporte pas

- Tout ce qui tient au LOD : audio, conjugaison, déclinaison, niveaux A1/A2,
  alphabet phonétique, synonymes du dictionnaire officiel.
- Tout ce qui tient au Wuertduell papier : `ImpressionCarte`, `CartesPapier`,
  numéro d'édition imprimé, emblème par édition, garantie par boîte.
- Les refus déjà posés chez eux et qui valent ici : la monnaie, le marché, les
  ouvertures ×5, les quotas de paquets, les jours de suite, les compteurs
  « joueurs qui l'ont », la lettre de rareté dans un coin (notre jauge de cinq
  étoiles se comprend sans l'avoir apprise).
- `MotsEcartes` : le mécanisme se porte, la liste serait à relever dans
  `creole_dict.json` et à faire valider. Toujours en attente.
