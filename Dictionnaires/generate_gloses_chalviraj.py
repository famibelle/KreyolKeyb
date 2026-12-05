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

Les exemples de Chalviraj ne sont pas repris : le champ existe (270 sur nos
mots) mais n'est pas toujours une paire de phrases, la fiche `kou` y donnant
une sous-entrée. La question se tranchera sur pièces, et la phrase du dos des
cartes reste de toute façon un extrait d'auteur du corpus, avec son crédit.

Il consomme le dictionnaire livré et la table CC BY-SA : il tourne donc
**après** `KreyolComplet.py` et `generate_translations.py`.

Fait avec ❤️ pour préserver le Kréyòl
"""

import json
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
    formes = set(table)
    formes.update(mot.lower() for mot in table)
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


def construire(dico, entrees, deja_glosees):
    """La table complète, ordonnée par fréquence décroissante.

    L'ordre compte à l'exécution : à graphie pliée identique, l'application
    garde la première entrée rencontrée, donc la forme la plus courante.
    """
    print("\n📖 ASSEMBLAGE DES GLOSES CHALVIRAJ")
    print("-" * 45)

    exactes, pliees = indexer(entrees)
    print(f"   {len(entrees)} fiches, {len(exactes)} formes distinctes")

    table = {}
    rejets = defaultdict(int)
    par_frequence = sorted(dico.items(), key=lambda couple: -couple[1])

    for mot, _frequence in par_frequence:
        if mot in deja_glosees or mot.lower() in deja_glosees:
            rejets["déjà glosé en CC BY-SA"] += 1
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

        table[mot] = entree

    print(f"   ✅ {len(table)} formes glosées")
    for motif, nombre in sorted(rejets.items(), key=lambda c: -c[1]):
        print(f"      • {nombre} écartées — {motif}")
    return table


def sauvegarder(table):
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
    }
    for chemin in (CHEMIN_SORTIE, CHEMIN_SORTIE_DOCS):
        chemin.parent.mkdir(parents=True, exist_ok=True)
        with open(chemin, "w", encoding="utf-8") as f:
            json.dump(charge, f, ensure_ascii=False, separators=(",", ":"))

    taille = CHEMIN_SORTIE.stat().st_size
    print(f"   ✅ {CHEMIN_SORTIE.name} — {len(table)} formes, "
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

    table = construire(dico, entrees, deja_glosees)

    if not table:
        print("\n❌ Table vide : l'actif n'est pas réécrit.")
        return 1
    if strict and len(table) < MINIMUM_STRICT:
        print(f"\n❌ {len(table)} formes, moins que le plancher "
              f"de {MINIMUM_STRICT} : l'actif n'est pas réécrit.")
        return 1

    sauvegarder(table)
    rapport(dico, table)

    print("\n" + "=" * 70)
    print("Pensez à relancer generate_crossword.py, generate_chassecroise.py")
    print("et generate_exemples.py : leur vivier vient de changer de taille.")
    print("=" * 70)
    return 0


if __name__ == "__main__":
    sys.exit(main())
