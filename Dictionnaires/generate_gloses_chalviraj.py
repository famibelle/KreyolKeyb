#!/usr/bin/env python3
# -*- coding: utf-8 -*-
"""
📖 GLOSES CHALVIRAJ — la seconde table de traductions kréyòl → français
=======================================================================

Écrit `creole_gloses_chalviraj.json`, que l'application lit **en complément**
de `creole_translations.json` et avec le même analyseur : même schéma d'entrée
(`g` la glose, `s` le code de source, `d` la définition entière, `u` l'adresse
de la fiche), un code de source de plus, `C`.

Deux tables plutôt qu'une, et ce n'est pas un choix d'architecture
----------------------------------------------------------------------------
`creole_translations.json` est un dérivé CC BY-SA 4.0 de Kreyolopedia et du
Wiktionnaire. Chalviraj est en CC BY-NC-SA 4.0, et CC BY-SA interdit d'ajouter
une restriction à un dérivé : verser ces gloses dans la même table
annoncerait une licence fausse sur l'une des deux moitiés. Chaque fichier
porte donc sa licence, son attribution et son code de source, et c'est
l'affichage qui réunit les trois lignes de crédit, Chalviraj en tête.

Ce qui vient d'ici, et ce qui n'en vient pas
----------------------------------------------------------------------------
Chalviraj **ne remplace jamais** une glose existante : le générateur saute
toute forme que la table CC BY-SA couvre déjà. Elle comble les trous, 2 292
sur les 4 674 mots du clavier qui n'avaient aucune traduction, dont `sé`,
troisième mot le plus fréquent du kréyòl, que les deux autres sources ne
traitent pas.

Trois règles de reprise, chacune pour une raison mesurée :

- **Le repli d'accents ambigu est refusé.** Chercher `de` dans un index plié
  trouve `dè` et `dé`, qui n'ont pas le même sens. 22 des 267 formes que le
  repli rattrape sont dans ce cas ; les arbitrer serait trancher la norme
  orthographique, ce qui revient à des professeurs de créole, pas à un script.
- **Les homographes sont fusionnés.** 94 de nos mots ont deux fiches distinctes
  chez eux (`sé` « c'est » et `sé` « ces »). Leurs sens se suivent dans l'ordre
  des fiches plutôt que l'une écrase l'autre.
- **La glose d'une ligne est le premier sens, pas leur concaténation.** Un sens
  de Chalviraj est déjà une liste de synonymes (« Coup du hasard, tour,
  fois ») ; coller les dix sens de `kou` donnerait dix-neuf puces à plat où
  rien ne distingue « cou » de « coup ». Les autres sens partent dans `d`,
  numérotés, que seule la fiche affiche.

Cinq champs de plus, repris depuis le 2026-12-06
----------------------------------------------------------------------------
L'auteur a confirmé que son accord couvre tout l'export. Le générateur en
tire, quand la source les donne :

- `ex` **les phrases d'exemple, avec leur traduction**. C'est ce que le corpus
  ne sait pas donner : `creole_exemples.json` livre des extraits d'auteurs,
  jamais traduits. Le champ de l'export n'est pas fait que de phrases, la
  fiche `kou` y rangeant une sous-entrée (`Koudaché` / « Mouvement
  saccadé… ») et `sa` deux locutions (`Sa-w` / « le tien »). Trois conditions
  les écartent sans qu'on ait à trier à la main : la phrase kréyòl tient
  **de 4 à 14 mots**, la bande déjà mesurée pour la carte ; elle **contient
  le mot** qu'elle illustre ; et les deux langues sont présentes. Sur 504
  entrées de l'export, il en reste 295, sur 167 de nos mots glosés dont
  **109 n'ont aucune phrase du corpus**.
- `v` **les mots voisins**, c'est-à-dire les synonymes de la source, réduits
  à ceux qui sont eux-mêmes au dictionnaire du clavier : un voisin qui
  n'ouvre aucune fiche ne vaut pas d'être touché. Chalviraj en donne pour
  1 685 de nos mots glosés, 1 199 en ont au moins un qui mène quelque part.
  Le mot y est parfois voisin plutôt que synonyme (`abiyé` renvoie `lenj`,
  le linge), d'où le libellé.
- `va` **les autres graphies** de la même entrée (`latansyon` pour
  `atansyon`). Attention à ce qu'elles ne sont pas : sur 2 092 couples, 33
  seulement ne diffèrent que par les accents. Elles ne disent donc rien de la
  norme orthographique, qui reste l'affaire des professeurs de créole.
- `fr` **les termes français** de l'index inverse de la source, gardés quand
  le texte de la glose et de la définition ne les contient pas déjà. Ils ne
  s'affichent pas : ils donnent à la recherche français → kréyòl des clés
  qu'elle n'avait pas (`abattoir`, `accueil`, `agouti`).
- `n` **la nature du mot** et `ul` **le registre**, rares (la nature ne
  couvre que 5 % de nos mots glosés) mais gratuits. La nature est écrite en
  kréyòl dans l'export (`non`, `vèb`, `adjektif`) : elle est rendue en
  français, parce qu'un « non » affiché sous un mot se lit comme une
  négation. Une étiquette hors de la table connue est abandonnée plutôt que
  devinée.

Tout cela reste dans **cette** table, jamais dans la CC BY-SA : c'est la même
raison qu'au-dessus, et elle vaut pour une phrase d'auteur autant que pour une
glose.

Il consomme le dictionnaire livré et la table CC BY-SA : il tourne donc
**après** `KreyolComplet.py` et `generate_translations.py`.

Fait avec ❤️ pour préserver le Kréyòl
"""

import json
import re
import sys
import unicodedata
from collections import defaultdict
from datetime import datetime
from pathlib import Path

from gloses_source import (ATTRIBUTION_CHALVIRAJ, LONGUEUR_GLOSE,
                           NOMS_PROPRES, abaisser_initiale, charger_chalviraj,
                           raccourcir)

RACINE = Path(__file__).resolve().parent.parent
RACINE_ASSETS = RACINE / "android_keyboard/app/src/main/assets"
CHEMIN_DICT = RACINE_ASSETS / "creole_dict.json"
CHEMIN_TRAD = RACINE_ASSETS / "creole_translations.json"
CHEMIN_SORTIE = RACINE_ASSETS / "creole_gloses_chalviraj.json"
# Le simulateur du site lit les mêmes actifs que l'application. Il ne lit pas
# encore celui-ci, mais une copie qu'un pas distinct tiendrait à jour est une
# copie qui périme : les générateurs écrivent les deux.
CHEMIN_SORTIE_DOCS = RACINE / "docs/assets/creole_gloses_chalviraj.json"
DOSSIER_BACKUPS = Path(__file__).resolve().parent / "backups"

# Le code de source, écrit dans chaque entrée à côté des `K`, `W` et `T` de la
# table CC BY-SA. C'est lui qui décide du libellé de la pastille, de la licence
# affichée sous la fiche et de l'adresse du bouton « Voir sur ».
SOURCE_CHALVIRAJ = "C"

LICENCE = "CC BY-NC-SA 4.0"
LICENCE_URL = "https://creativecommons.org/licenses/by-nc-sa/4.0/deed.fr"

# Longueur au-delà de laquelle la définition entière est coupée, comme dans
# `generate_translations.py` : la fiche a de la place, l'écran non.
LONGUEUR_DEFINITION = 300

# Plancher de livraison en mode strict. Mesuré à 2 292 formes le 5 décembre
# 2026, sur un export de 11 560 entrées. En dessous de 2 000, c'est l'export
# qui est tronqué ou le dictionnaire qui a changé de graphie, pas la source qui
# a maigri.
MINIMUM_STRICT = 2000

# La bande de la phrase de carte, reprise telle quelle de `generate_exemples`
# : au-dessous, l'export range des sous-entrées plutôt que des phrases
# (`Sa-w`, `tibèt`, `Fè mal`) ; au-dessus, la phrase ne tient plus au dos
# d'une carte.
MOTS_PHRASE_MIN = 4
MOTS_PHRASE_MAX = 14

# La traduction aussi doit être une phrase. C'est ce qui sépare un exemple
# d'une locution glossée : « sant an mil an » tient les quatre mots du
# kréyòl, mais sa traduction est « indéfiniment », un mot. Une vraie phrase
# française en a au moins trois.
MOTS_TRADUCTION_MIN = 3

# Une clé de recherche française est un mot ou une petite locution. Au-delà,
# l'export range une note de grammaire (« permet de former l'adjectif
# possessif »), que personne ne tapera dans un champ de recherche.
MOTS_CLE_FRANCAISE_MAX = 3

# Deux phrases au plus par mot : la fiche en montre trois en comptant celles
# du corpus, et la carte une seule.
EXEMPLES_PAR_MOT = 2

# Les voisins et les graphies sont des listes à toucher du doigt : au-delà,
# la fiche devient un index.
VOISINS_PAR_MOT = 6
GRAPHIES_PAR_MOT = 4

# Les natures que l'export écrit en kréyòl, rendues en français. Hors de
# cette table, l'étiquette est abandonnée : `lòd`, vu une fois, serait une
# devinette.
NATURES = {
    "non": "nom",
    "vèb": "verbe",
    "adjektif": "adjectif",
    "adjèktif": "adjectif",
    "advèb": "adverbe",
    "prépozisyon": "préposition",
    "lokisyon": "locution",
}


def plier(texte):
    """Casse et accents retirés, comme `AccentTolerantMatcher.normalize()`."""
    sans_accent = unicodedata.normalize("NFD", texte.lower())
    return "".join(c for c in sans_accent
                   if unicodedata.category(c) != "Mn")


def charger_dictionnaire():
    """Le dictionnaire livré, mot → fréquence."""
    with open(CHEMIN_DICT, encoding="utf-8") as f:
        return {mot: freq for mot, freq in json.load(f)}


def charger_formes_deja_glosees():
    """Les formes que la table CC BY-SA couvre **exactement**.

    Et non les formes pliées, bien que ce soit ainsi que
    `TranslationDictionary` cherche. La différence décide du sort du troisième
    mot le plus fréquent du kréyòl : la table CC BY-SA ne glose pas `sé`, mais
    elle glose `sè` « sœur », qui plie sur la même clé. Sauter les formes
    pliées laisserait donc `sé` sur la glose de `sè`, c'est-à-dire sur une
    traduction fausse, alors que Chalviraj en a la bonne.
    On ne saute que ce qui est déjà juste : une entrée exacte. Une entrée que
    seul le repli couvrait en reçoit une à elle, qui la supplantera parce
    qu'une correspondance exacte passe avant un repli.
    """
    with open(CHEMIN_TRAD, encoding="utf-8") as f:
        table = json.load(f)["translations"]
    # La valeur est le texte que la fiche affiche déjà pour cette forme. Il ne
    # sert qu'à une chose : ne pas recopier en clé de recherche un mot français
    # que l'écran porte de toute façon.
    formes = {}
    for mot, entree in table.items():
        affiche = entree.get("g", "") + " " + entree.get("d", "")
        formes[mot] = affiche
        formes.setdefault(mot.lower(), affiche)
    return formes


def indexer(entrees):
    """Deux index de l'export : par forme exacte, et par forme pliée.

    Les mots de l'export sont tout en capitales ; la casse n'y porte donc
    aucun signal, et surtout pas celui du nom propre.
    """
    exactes = defaultdict(list)
    pliees = defaultdict(list)
    for entree in entrees:
        mot = (entree.get("word") or "").strip()
        if not mot:
            continue
        exactes[mot.lower()].append(entree)
        pliees[plier(mot)].append(entree)
    return exactes, pliees


def fiches_de(mot, exactes, pliees, rejets):
    """Les fiches de Chalviraj pour une forme du clavier, ou `None`.

    La correspondance exacte d'abord. À défaut, le repli d'accents, mais
    seulement s'il désigne une graphie unique : `poté` plié trouve `pòtè` et
    `pòté`, et choisir entre les deux serait trancher la norme.
    """
    trouvees = exactes.get(mot.lower())
    if trouvees:
        return trouvees

    trouvees = pliees.get(plier(mot))
    if not trouvees:
        return None
    graphies = {(f.get("word") or "").strip().lower() for f in trouvees}
    if len(graphies) > 1:
        rejets["repli ambigu"] += 1
        return None

    # Le repli ne donne jamais sa glose à une graphie **nue**. `manje` plié
    # trouve `manjé`, et écrire « manje » dans la table en ferait une forme
    # glosée pour elle-même : la restauration des accents s'abstient alors
    # devant elle (`aUnSensPropre`), et le clavier cesse de corriger `manje`
    # en `manjé`, 64 occurrences du corpus contre 1. Mesuré : sans cette
    # garde, 87 formes nues bloqueraient la restauration, contre 8
    # aujourd'hui. Le rattrapage reste pour ce qu'il fait bien, deux graphies
    # accentuées différemment (`kòlè` trouve `kolé`).
    if mot == plier(mot) and any(g != plier(g) for g in graphies):
        rejets["repli vers une forme accentuée"] += 1
        return None
    return trouvees


def sens_de(fiches):
    """Les traductions des fiches, dans l'ordre, sans doublon."""
    sens = []
    for fiche in fiches:
        for acception in fiche.get("senses") or []:
            texte = (acception.get("translation") or "").strip()
            if texte and texte not in sens:
                sens.append(texte)
    return sens


def mots_de(texte):
    """Les mots d'une phrase, ponctuation écartée."""
    return [m for m in re.split(r"[^\w'\u2019-]+", texte or "") if m]


def index_du_clavier(dico):
    """Le dictionnaire du clavier, cherchable en graphie exacte puis pliée.

    La forme pliée ne répond que si elle désigne une graphie unique : rendre
    `bo` pour qui cherche `bò` enverrait le lecteur sur un autre mot.
    """
    exact = {mot.lower(): mot for mot in dico}
    plies = defaultdict(set)
    for mot in dico:
        plies[plier(mot)].add(mot)
    uniques = {cle: next(iter(formes))
               for cle, formes in plies.items() if len(formes) == 1}
    return exact, uniques


def forme_du_clavier(candidat, index):
    """La forme du clavier que désigne `candidat`, ou None."""
    exact, uniques = index
    if not candidat:
        return None
    net = candidat.strip().lower()
    if not net or re.search(r"[^\w'\u2019-]", net):
        return None
    return exact.get(net) or uniques.get(plier(net))


def exemples_de(fiches, mot):
    """Les phrases d'exemple utilisables d'un mot, traduction comprise.

    Le champ `examples` de l'export ne contient pas que des phrases : il sert
    aussi de rangement aux sous-entrées (`Sa-w` / « le tien », `Koudaché` /
    « Mouvement saccadé… »). Trois conditions les écartent sans tri manuel,
    et la première fait presque tout le travail.
    """
    gardees = []
    vues = set()
    plie = plier(mot)
    for fiche in fiches:
        for acception in fiche.get("senses") or []:
            for brut in acception.get("examples") or []:
                kreyol = (brut.get("kreyol") or "").strip()
                francais = (brut.get("francais") or "").strip()
                if not kreyol or not francais:
                    continue
                mots = mots_de(kreyol)
                if not MOTS_PHRASE_MIN <= len(mots) <= MOTS_PHRASE_MAX:
                    continue
                if len(mots_de(francais)) < MOTS_TRADUCTION_MIN:
                    continue
                # La phrase doit montrer le mot qu'elle illustre, sans quoi
                # elle illustre autre chose. Le kréyòl colle ses clitiques au
                # mot (`manjé-w`), d'où le préfixe en plus de l'égalité.
                if not any(plier(m) == plie or plier(m).startswith(plie + "-")
                           for m in mots):
                    continue
                cle = plier(kreyol)
                if cle in vues:
                    continue
                vues.add(cle)
                gardees.append({"p": kreyol, "f": francais})
                if len(gardees) >= EXEMPLES_PAR_MOT:
                    return gardees
    return gardees


def voisins_de(fiches, mot, index):
    """Les synonymes de la source qui sont eux-mêmes au dictionnaire.

    Un voisin qui n'ouvre aucune fiche ne vaut pas d'être touché, et un mot
    n'est pas son propre voisin.
    """
    voisins = []
    for fiche in fiches:
        for acception in fiche.get("senses") or []:
            for brut in acception.get("synonyms") or []:
                forme = forme_du_clavier(brut, index)
                if not forme or forme == mot or forme in voisins:
                    continue
                voisins.append(forme)
                if len(voisins) >= VOISINS_PAR_MOT:
                    return voisins
    return voisins


def graphies_de(fiches, mot):
    """Les autres graphies que l'export donne pour la même entrée."""
    autres = []
    for fiche in fiches:
        for brut in fiche.get("variants") or []:
            forme = (brut or "").strip().lower()
            # L'export range aussi des motifs d'emploi parmi les variantes :
            # `sé` y donne « sé... lasa » et « sé...la ». Une autre graphie
            # d'un mot est un mot, en un seul morceau.
            if re.search(r"[\s.\u2026]", forme):
                continue
            if not forme or plier(forme) == plier(mot) or forme in autres:
                continue
            autres.append(forme)
            if len(autres) >= GRAPHIES_PAR_MOT:
                return autres
    return autres


def termes_francais_de(fiches, affiche):
    """Les clés de recherche françaises absentes du texte déjà affiché.

    L'index inverse de la source nomme des mots français que la glose n'écrit
    pas : `abattoir`, `accueil`, `agouti`. Ils ne paraissent nulle part, ils
    servent à trouver. Ceux que la glose ou la définition portent déjà ne sont
    pas recopiés, la recherche les voit par le texte.
    """
    connus = {plier(m) for m in mots_de(affiche)}
    termes = []
    for fiche in fiches:
        for acception in fiche.get("senses") or []:
            for brut in acception.get("french_terms") or []:
                terme = (brut.get("term") or "").strip().lstrip("=").strip()
                if not terme:
                    continue
                terme = terme.lower()
                decoupe = mots_de(terme)
                if len(decoupe) > MOTS_CLE_FRANCAISE_MAX:
                    continue
                parts = {plier(m) for m in decoupe}
                if not parts or parts <= connus or terme in termes:
                    continue
                termes.append(terme)
    return termes


def nature_de(fiches, rejets):
    """La nature du mot, rendue en français, ou None.

    L'export l'écrit en kréyòl. Affichée telle quelle sous un mot, « non » se
    lirait comme une négation : elle est donc traduite, et une étiquette hors
    de la table connue est abandonnée plutôt que devinée.
    """
    for fiche in fiches:
        for acception in fiche.get("senses") or []:
            brute = (acception.get("part_of_speech") or "").strip().lower()
            if not brute:
                continue
            rendues = [NATURES.get(part.strip()) for part in brute.split(",")]
            if all(rendues):
                return ", ".join(rendues)
            rejets["nature inconnue"] += 1
    return None


def registre_de(fiches):
    """Le registre d'emploi (« familier », « figuré »), ou None."""
    for fiche in fiches:
        for acception in fiche.get("senses") or []:
            etiquette = (acception.get("usage_label") or "").strip()
            if etiquette:
                return etiquette.lower()
    return None


def complement(fiches, mot, index_clavier, affiche, rejets, compte):
    """Les cinq champs repris de l'export, ou un dictionnaire vide.

    Partagé par les deux branches de [construire] : un mot glosé ici les reçoit
    dans son entrée, un mot déjà glosé en CC BY-SA dans une entrée d'appoint
    qui ne porte qu'eux.
    """
    ajouts = {}

    nature = nature_de(fiches, rejets)
    if nature:
        ajouts["n"] = nature

    registre = registre_de(fiches)
    if registre:
        ajouts["ul"] = registre

    exemples = exemples_de(fiches, mot)
    if exemples:
        ajouts["ex"] = exemples
        compte["mots illustrés"] += 1
        compte["phrases"] += len(exemples)

    voisins = voisins_de(fiches, mot, index_clavier)
    if voisins:
        ajouts["v"] = voisins
        compte["mots avec voisins"] += 1

    graphies = graphies_de(fiches, mot)
    if graphies:
        ajouts["va"] = graphies
        compte["mots avec autre graphie"] += 1

    termes = termes_francais_de(fiches, affiche)
    if termes:
        ajouts["fr"] = termes
        compte["clés françaises"] += len(termes)

    return ajouts


def construire(dico, entrees, deja_glosees):
    """La table complète, ordonnée par fréquence décroissante.

    L'ordre compte à l'exécution : à graphie pliée identique, l'application
    garde la première entrée rencontrée, donc la forme la plus courante.
    """
    print("\n📖 ASSEMBLAGE DES GLOSES CHALVIRAJ")
    print("-" * 45)

    exactes, pliees = indexer(entrees)
    index_clavier = index_du_clavier(dico)
    print(f"   {len(entrees)} fiches, {len(exactes)} formes distinctes")

    table = {}
    complements = {}
    rejets = defaultdict(int)
    compte = defaultdict(int)
    par_frequence = sorted(dico.items(), key=lambda couple: -couple[1])

    for mot, _frequence in par_frequence:
        # Déjà glosé en CC BY-SA : la glose de Chalviraj ne la remplace
        # jamais, mais le reste de sa fiche n'a aucune raison d'être perdu.
        # `manjé` est glosé par Kreyolopedia et illustré par Chalviraj : sans
        # cette branche, les deux tiers des phrases et des voisins de l'export
        # tombaient avec le mot. Ces entrées-là n'ont pas de `g`, elles vont
        # dans une section à part de l'actif et ne rendent aucun mot
        # « glosé » : elles enrichissent une entrée qui existe déjà.
        if mot in deja_glosees or mot.lower() in deja_glosees:
            rejets["déjà glosé en CC BY-SA"] += 1
            fiches = fiches_de(mot, exactes, pliees, defaultdict(int))
            if fiches:
                affiche = deja_glosees.get(mot) or deja_glosees.get(mot.lower(), "")
                appoint = complement(fiches, mot, index_clavier, affiche,
                                     rejets, compte)
                if appoint:
                    appoint["s"] = SOURCE_CHALVIRAJ
                    adresse = (fiches[0].get("url") or "").strip()
                    if adresse:
                        appoint["u"] = adresse
                    complements[mot] = appoint
            continue

        # Les noms propres n'entrent pas, et c'est provisoire plutôt que
        # juste. Un dictionnaire a toutes les raisons de traduire `gwadloup`,
        # que Chalviraj glose « Guadeloupe » ; mais la glose est aujourd'hui
        # la **seule** barrière qui les tient hors des jeux et des cartes, et
        # deux des six jeux tirent dans les mots glosés sans consulter cette
        # liste. Les laisser entrer ici ferait chercher `gwadloup` dans Mots
        # Mêlés avant que le filtre soit descendu là où il doit être, du côté
        # du tirage. Rien n'est perdu entre-temps : ces formes n'ont pas de
        # glose non plus aujourd'hui.
        if plier(mot) in NOMS_PROPRES:
            rejets["nom propre"] += 1
            continue

        fiches = fiches_de(mot, exactes, pliees, rejets)
        if not fiches:
            rejets["absent de Chalviraj"] += 1
            continue

        sens = sens_de(fiches)
        if not sens:
            rejets["fiche sans traduction"] += 1
            continue

        # Les gloses de Chalviraj portent une capitale initiale (« Richesse »,
        # « Côte, montée »), que les deux autres sources n'ont pas : elle est
        # rendue à la minuscule, sigles exceptés. Aucun nom propre ne passe
        # ici, le filtre ci-dessus les a déjà écartés.
        glose = abaisser_initiale(raccourcir(sens[0]), False)
        if not glose:
            rejets["glose vide après coupe"] += 1
            continue

        # Une glose qui répète le mot est exacte et sans intérêt : le kréyòl
        # emprunte massivement au français, et dans un onglet qui s'appelle
        # Dictionnaire cela se lit comme une panne.
        if all(plier(part.strip()) == plier(mot) for part in glose.split(",")):
            rejets["glosé par lui-même"] += 1
            continue

        entree = {"g": glose, "s": SOURCE_CHALVIRAJ}

        # La définition entière n'existe que lorsqu'elle dit plus que la glose :
        # les 1 798 formes à sens unique n'en portent pas, et la section
        # disparaît d'elle-même sur leur fiche.
        if len(sens) > 1:
            entiere = " ; ".join(
                abaisser_initiale(s, False) for s in sens)
            if len(entiere) > LONGUEUR_DEFINITION:
                coupe = entiere.rfind(" ; ", 0, LONGUEUR_DEFINITION)
                entiere = (entiere[:coupe] if coupe > 0
                           else entiere[:LONGUEUR_DEFINITION]) + "…"
            entree["d"] = entiere

        # L'adresse de la fiche, que l'export livre par mot. C'est le lien
        # actif que la licence demande, et il vient de la source plutôt que
        # d'être reconstruit : la deuxième fiche d'un homographe s'appelle
        # `se-3`, ce qu'aucune règle ne devinerait.
        adresse = (fiches[0].get("url") or "").strip()
        if adresse:
            entree["u"] = adresse

        # Les cinq champs repris depuis le 2026-12-06. Chacun n'est écrit que
        # s'il porte quelque chose : une entrée sur deux n'en a aucun, et un
        # champ vide pèserait sur les 2 208 formes pour n'en servir aucune.
        # `affiche` est ce que la fiche montre déjà, pour ne pas recopier en
        # clé de recherche un mot français qui y est.
        entree.update(complement(
            fiches, mot, index_clavier,
            entree["g"] + " " + entree.get("d", ""), rejets, compte))

        table[mot] = entree

    print(f"   ✅ {len(table)} formes glosées")
    for motif, nombre in sorted(rejets.items(), key=lambda c: -c[1]):
        print(f"      • {nombre} écartées — {motif}")
    print(f"   📎 {len(complements)} entrées d'appoint "
          f"(mots glosés ailleurs, enrichis d'ici)")
    for motif, nombre in sorted(compte.items(), key=lambda c: -c[1]):
        print(f"      • {nombre} {motif}")
    return table, complements


def sauvegarder(table, complements):
    """Écrit l'actif, après copie horodatée de la version précédente."""
    print("\n💾 ÉCRITURE DE L'ACTIF")
    print("-" * 45)

    if CHEMIN_SORTIE.exists():
        DOSSIER_BACKUPS.mkdir(exist_ok=True)
        horodatage = datetime.now().strftime("%Y%m%d_%H%M%S")
        copie = DOSSIER_BACKUPS / f"creole_gloses_chalviraj_{horodatage}.json"
        copie.write_bytes(CHEMIN_SORTIE.read_bytes())
        print(f"   🗄️  sauvegarde : {copie.name}")

    charge = {
        "version": 1,
        "generated": datetime.now().strftime("%Y-%m-%d"),
        "licence": LICENCE,
        "licence_url": LICENCE_URL,
        # Recopiée dans l'actif pour que l'attribution voyage avec les gloses,
        # y compris si le fichier est lu hors du dépôt. La clause 3 des
        # conditions de Chalviraj l'exige, avec un lien actif.
        "attribution": [ATTRIBUTION_CHALVIRAJ],
        "count": len(table),
        "translations": table,
        # Les entrées d'appoint : des mots que la table CC BY-SA glose déjà,
        # et dont Chalviraj apporte la phrase, les voisins ou la nature. Elles
        # n'ont pas de `g` et vivent hors de `translations` exprès : le
        # simulateur du site et les générateurs qui lisent ce fichier comptent
        # ses clés pour des mots glosés, et une entrée sans glose y passerait
        # pour un trou plutôt que pour un supplément.
        "complements": complements,
    }
    for chemin in (CHEMIN_SORTIE, CHEMIN_SORTIE_DOCS):
        chemin.parent.mkdir(parents=True, exist_ok=True)
        with open(chemin, "w", encoding="utf-8") as f:
            json.dump(charge, f, ensure_ascii=False, separators=(",", ":"))

    taille = CHEMIN_SORTIE.stat().st_size
    print(f"   ✅ {CHEMIN_SORTIE.name} — {len(table)} formes glosées, "
          f"{len(complements)} d'appoint, "
          f"{taille / 1024:.0f} Ko (application et simulateur)")


def rapport(dico, table):
    """Ce que la table change à la couverture, mesurée au repli d'accents.

    Au repli, et non sur les clés exactes, parce que c'est ainsi que
    `TranslationDictionary` cherche : la table CC BY-SA compte 622 mots du
    clavier au repli contre 513 sur clés exactes, et annoncer le petit chiffre
    gonflerait l'apport de 109 formes qui étaient déjà traduites à l'écran.
    C'est aussi le chiffre que portent `CLAUDE.md` et `GLOSES.md`.
    """
    print("\n📊 COUVERTURE DU DICTIONNAIRE DU CLAVIER")
    print("-" * 45)

    with open(CHEMIN_TRAD, encoding="utf-8") as f:
        pliees_by_sa = {plier(mot) for mot in json.load(f)["translations"]}
    pliees_chalviraj = {plier(mot) for mot in table}

    total_occurrences = sum(dico.values())
    avant = [m for m in dico if plier(m) in pliees_by_sa]
    gagnes = [m for m in dico
              if plier(m) in pliees_chalviraj and plier(m) not in pliees_by_sa]

    def part(mots):
        return 100 * sum(dico[m] for m in mots) / total_occurrences

    print(f"   avant  : {len(avant):5d} mots ({100 * len(avant) / len(dico):.0f} %), "
          f"{part(avant):.1f} % des occurrences")
    print(f"   apport : {len(gagnes):5d} mots, {part(gagnes):.1f} % des occurrences")
    print(f"   après  : {len(avant) + len(gagnes):5d} mots "
          f"({100 * (len(avant) + len(gagnes)) / len(dico):.0f} %), "
          f"{part(avant) + part(gagnes):.1f} % des occurrences")


def main():
    strict = "--strict" in sys.argv
    hors_ligne = "--hors-ligne" in sys.argv

    print("📖 GLOSES CHALVIRAJ — TRADUCTIONS COMPLÉMENTAIRES 📖")
    print("=" * 70)
    print(f"Date: {datetime.now().strftime('%Y-%m-%d %H:%M:%S')}")
    print("=" * 70)

    try:
        dico = charger_dictionnaire()
        deja_glosees = charger_formes_deja_glosees()
    except Exception as erreur:
        print(f"\n❌ Actifs illisibles : {erreur}")
        print("   Lancez d'abord `python KreyolComplet.py` "
              "puis `python generate_translations.py`.")
        return 1

    print(f"\n🌐 SOURCE ({len(dico)} mots au clavier, "
          f"{len(deja_glosees)} déjà glosés)")
    print("-" * 45)
    try:
        entrees, _frais = charger_chalviraj(
            hors_ligne=hors_ligne, tolerant=not strict)
    except Exception as erreur:
        print(f"\n❌ {erreur}")
        return 1

    if not entrees:
        print("\n⚠️  Aucune fiche : l'actif n'est pas réécrit.")
        return 1 if strict else 0

    table, complements = construire(dico, entrees, deja_glosees)

    if not table:
        print("\n❌ Table vide : l'actif n'est pas réécrit.")
        return 1
    if strict and len(table) < MINIMUM_STRICT:
        print(f"\n❌ {len(table)} formes, moins que le plancher "
              f"de {MINIMUM_STRICT} : l'actif n'est pas réécrit.")
        return 1

    sauvegarder(table, complements)
    rapport(dico, table)

    print("\n" + "=" * 70)
    print("Pensez à relancer generate_crossword.py, generate_chassecroise.py")
    print("et generate_exemples.py : leur vivier vient de changer de taille.")
    print("=" * 70)
    return 0


if __name__ == "__main__":
    sys.exit(main())
