#!/usr/bin/env python3
"""Régénère docs/stats/exclusive_features.json depuis android_keyboard/CHANGELOG.md.

Liste, pour la page GitHub Pages, les fonctionnalités livrées après la version
actuellement en production sur le Play Store (`production_version`, mise à
jour manuellement via `--set-production-version` le jour où une nouvelle
version est publiée sur le Store).

Deux sources de contenu par fonctionnalité :
- `CURATED` : texte écrit à la main, orienté utilisateur (prioritaire).
- à défaut, extraction automatique du premier point du CHANGELOG dont le
  titre commence par un emoji de la liste `FEATURE_EMOJIS`, en écartant les
  points de diagnostic (Constat/Cause/...) propres aux entrées de bug fix.
  Ces entrées sont marquées `"curated": false` pour rester traçables.
"""
from __future__ import annotations

import argparse
import json
import re
from datetime import datetime, timezone
from pathlib import Path

REPO_ROOT = Path(__file__).resolve().parent.parent
CHANGELOG = REPO_ROOT / "android_keyboard" / "CHANGELOG.md"
OUTPUT = REPO_ROOT / "docs" / "stats" / "exclusive_features.json"
RELEASE_URL = "https://github.com/famibelle/KreyolKeyb/releases/tag/v{version}"

# Les versions qui n'ont pas eu leur propre sortie sur GitHub, et celle qui les
# a emportées : sans cela le lien de leur annonce mène à une page absente.
SORTIE_AVEC = {"27.10.0": "27.11.0", "27.16.0": "27.17.0", "27.22.0": "27.23.0"}

# Les tables de gloses, dans l'ordre où l'application joint leurs crédits :
# Chalviraj en tête, par contribution. Leur ligne d'attribution est lue dans
# l'actif, jamais recopiée ici : une licence écrite à deux endroits finit par
# diverger, et c'est la règle que `TranslationDictionary` suit déjà côté
# Android.
ASSETS = REPO_ROOT / "android_keyboard" / "app" / "src" / "main" / "assets"
TABLES_DE_GLOSES = ("creole_gloses_chalviraj.json", "creole_translations.json")

FEATURE_EMOJIS = {"✨", "😀", "🎮", "📤", "🎉"}
DIAGNOSTIC_PREFIXES = (
    "**Constat**",
    "**Cause**",
    "**Premier essai infructueux**",
    "**Effet de bord découvert en vérifiant**",
    "**Piège évité**",
    "**Vérifié",
)

# Texte curé à la main pour les versions déjà connues : prioritaire sur
# l'extraction automatique. Complétez cette liste au fil des prochaines
# versions pour garder une formulation orientée utilisateur.
CURATED: dict[str, list[dict[str, str]]] = {
    "27.39.0": [
        {
            "emoji": "\U0001F980",
            "title": "Le crabe est chez lui, dans la mangrove",
            "description": (
                "La carte « krab » montre maintenant la mangrove du Grand "
                "Cul-de-Sac Marin, celle que raconte le magazine « Sauver la "
                "mangrove ». Une carte déjà gagnée garde son paysage. Où la "
                "trouver : l'onglet « Jé », puis « Mo an plas », niveau Facile."
            ),
            "image": "Screenshots/nouveaute_27.39.0_carte_crabe.png",
            "image_alt": (
                "La carte « krab » : la mangrove en papier découpé, le mot "
                "« krab » sur une plaque de bois, le sens « crabe » et la "
                "phrase « Mèsi pou sa ou ka fè pou krab ! », signée André "
                "ALIDOR."
            ),
        },
    ],
    "27.38.1": [
        {
            "emoji": "\U0001F3B4",
            "title": "La carte du mot du jour sort de sa pochette",
            "description": (
                "Déchirez la pochette du jour : la carte monte du sachet, puis "
                "se retourne en grand devant vous, avec son mot et son sens. "
                "Jusqu'ici, on n'en voyait que le dos, et l'accueil revenait "
                "aussitôt. Refermez-la, et elle vous attend en petit sur "
                "l'accueil. Où la trouver : le premier onglet, « Dékolaj »."
            ),
            "image": "Screenshots/nouveaute_27.38.1_carte_sort_du_sachet.png",
            "image_alt": (
                "Deux moments côte à côte. À gauche, le sachet de madras "
                "« Mot du jour » déchiré : le dos bleu nuit d'une carte "
                "« Sanblé » au cadre doré en sort. À droite, la même carte "
                "retournée en grand par-dessus l'accueil : le mot « prèmye » "
                "gravé sur la plaque, « premier » et la phrase « A ki lè "
                "prémyé vizit-la yé ? » dans le panneau, et la mention « Très "
                "rare » en bas."
            ),
        },
    ],
    "27.38.0": [
        {
            "emoji": "\U0001F319",
            "title": "Votre voyage a sa nuit",
            "description": (
                "De 18 h 30 à 6 h, à l'heure de votre téléphone, la carte du "
                "voyage passe au clair de lune. Les lampes s'allument dans la "
                "ville, la lune brille sur l'eau, le phare de la Désirade "
                "tourne, et des lanternes suivent le chemin que vous avez "
                "déjà fait. Les lucioles sortent quand les animaux du jour "
                "dorment. De jour, vous croiserez des libellules rouges et de "
                "vrais colibris madère, au long bec courbe, devant leurs "
                "fleurs de balisier. Où le trouver : la quatrième "
                "destination, en bas de l'écran."
            ),
            "image": "Screenshots/nouveaute_27.38.0_voyage_de_nuit.png",
            "image_alt": (
                "La carte « Vwayaj » deux fois, à l'étape 18, Saut de la "
                "Lézarde. À gauche, de jour : la forêt vert clair, un colibri "
                "près de ses balisiers et une libellule rouge. À droite, de "
                "nuit : la même forêt bleu sombre semée de lucioles, l'étape "
                "18 entourée d'une lumière chaude, des lanternes sur le "
                "chemin déjà fait, l'étiquette et la feuille de l'étape "
                "sombres elles aussi."
            ),
        },
    ],
    "27.37.0": [
        {
            "emoji": "\U0001F5FA\uFE0F",
            "title": "Votre voyage prend toute la page",
            "description": (
                "Le chemin \u00e0 travers la Guadeloupe occupe maintenant la "
                "page enti\u00e8re, d'un bord \u00e0 l'autre : vous voyez deux "
                "fois plus de route d'un coup d'\u0153il. Le titre et vos "
                "\u00e9tapes franchies tiennent sur une petite \u00e9tiquette "
                "de papier, et le lieu o\u00f9 vous en \u00eates se lit sur "
                "une feuille pos\u00e9e en bas, avec le bouton pour jouer "
                "juste \u00e0 c\u00f4t\u00e9 de son nom. Votre niveau et les "
                "mots qu'il vous reste avant le suivant passent sous la "
                "carte, et un toucher ouvre toujours vos chiffres en entier. "
                "O\u00f9 le trouver : la quatri\u00e8me destination, en bas de "
                "l'\u00e9cran."
            ),
            "image": "Screenshots/nouveaute_27.37.0_voyage_en_grand.png",
            "image_alt": (
                "L'onglet Kr\u00e9y\u00f2l an mwen : la carte du voyage sur "
                "toute la page, avec Fort Delgr\u00e8s, Morne-\u00e0-l'Eau, le "
                "M\u00e9morial ACTe et la Place de la Victoire ; une "
                "\u00e9tiquette de papier « Vwayaj, 0 / 32 » en haut \u00e0 "
                "gauche, la feuille de l'\u00e9tape et son bouton Jouer en "
                "bas, puis la bande vert sarcelle du niveau sous la carte."
            ),
        },
    ],
    "27.36.0": [
        {
            "emoji": "\U0001F517",
            "title": "« Lyannaj », reliez les lettres pour trouver les mots",
            "description": (
                "Un septième jeu : des lettres de bois posées en rond dans un "
                "kwi, et les mots cachés s'écrivent d'un trait du doigt, d'une "
                "lettre à l'autre. Le sens en français du mot cherché est "
                "toujours affiché, et chaque mot trouvé rejoint votre carnet. "
                "Dans le voyage, il prend la place de Mo an Karénaj, trop "
                "difficile pour les plus jeunes. Où le trouver : l'onglet Jé, "
                "la dernière carte."
            ),
            "image": "Screenshots/nouveaute_27.36.0_lyannaj.png",
            "image_alt": (
                "Le jeu Lyannaj : des cases vides en haut, et dessous un kwi "
                "où un trait doré relie les lettres K, O et U ; le mot KOU "
                "s'écrit sur un bandeau rouge."
            ),
        },
    ],
    "27.35.0": [
        {
            "emoji": "\U0001F5FA\uFE0F",
            "title": "« Kr\u00e9y\u00f2l an mwen » ouvre sur votre voyage",
            "description": (
                "L'onglet montrait votre niveau, le mot du jour et vos mots, "
                "et le voyage y \u00e9tait une vignette, cinq \u00e9crans plus "
                "bas. Il ouvre maintenant sur la carte elle-m\u00eame, \u00e0 "
                "l'\u00e9tape o\u00f9 vous en \u00eates, avec le jeu qui vous y "
                "attend. Un bandeau la surmonte, qui garde votre niveau, le "
                "chemin jusqu'au palier suivant et vos mots d\u00e9couverts : "
                "touchez-le et la page de chiffres s'ouvre en entier, avec le "
                "mot du jour, vos mots et vos titres. O\u00f9 le trouver : la "
                "quatri\u00e8me destination, en bas de l'\u00e9cran."
            ),
            "image": "Screenshots/nouveaute_27.35.0_kreyol_an_mwen.png",
            "image_alt": (
                "L'onglet Kr\u00e9y\u00f2l an mwen : le titre, un bandeau vert "
                "sarcelle qui dit le niveau Pipirit et « Encore 79 mots avant "
                "Ti moun », puis la carte du voyage avec la Place de la "
                "Victoire, le M\u00e9morial ACTe et Morne-\u00e0-l'Eau, et la "
                "fiche de l'\u00e9tape avec son bouton Jouer."
            ),
        },
    ],
    "27.34.0": [
        {
            "emoji": "\U0001F5FF",
            "title": "Neuf lieux se reconnaissent sur la carte",
            "description": (
                "La carte du voyage porte maintenant le signe de ses lieux : "
                "le M\u00e9morial ACTe et sa r\u00e9sille, la croix de la "
                "Pointe des Ch\u00e2teaux sur son rocher, le Grand \u00c9tang "
                "dans sa cuvette, la chute du Carbet, les deux Mamelles, le "
                "crat\u00e8re fumant de la Soufri\u00e8re, le moulin de "
                "Marie-Galante, le trou de la Gueule Grand Gouffre et le "
                "phare de la D\u00e9sirade. Un petit signe \u00e0 c\u00f4t\u00e9 "
                "de son jalon : le paysage, lui, reste \u00e0 voir dans la "
                "fen\u00eatre des cartes du carnet."
            ),
            "image": "Screenshots/nouveaute_27.34.0_voyage_planche.gif",
            "image_alt": (
                "La carte du voyage parcourue de bout en bout, de la ville "
                "basse \u00e0 la mer : la plaine \u00e0 cannes, les mornes "
                "secs, les plages, la mangrove, la for\u00eat, la montagne "
                "et les \u00eeles."
            ),
            "images_suite": [
                {
                    "image": "Screenshots/nouveaute_27.34.0_reperes_voyage.png",
                    "image_alt": (
                        "La carte du voyage entre les \u00eeles : le moulin de "
                        "Marie-Galante, le trou de la Gueule Grand Gouffre et "
                        "le phare de la D\u00e9sirade, chacun pos\u00e9 sur son "
                        "\u00eele."
                    ),
                },
            ],
        },
        {
            "emoji": "\U0001F33F",
            "title": "La for\u00eat du voyage ferme son couvert",
            "description": (
                "Vue d'en haut, la for\u00eat tropicale est dense et ne laisse "
                "presque aucune clairi\u00e8re : la canop\u00e9e se referme d'un "
                "bord \u00e0 l'autre de la carte. Le sentier y creuse la seule "
                "trou\u00e9e, avec la rivi\u00e8re et la mare, par o\u00f9 le jour "
                "entre."
            ),
            "image": "Screenshots/nouveaute_27.34.0_foret_fermee.png",
            "image_alt": (
                "La carte du voyage en for\u00eat : la canop\u00e9e ferm\u00e9e, le "
                "sentier qui la traverse, une rivi\u00e8re et une mare."
            ),
        },
    ],
    "27.33.0": [
        {
            "emoji": "\U0001F5FA",
            "title": "Le voyage traverse huit pays",
            "description": (
                "La carte du voyage n'est plus une seule forêt : on passe "
                "la ville basse et sa baie, la plaine à cannes et son "
                "cimetière en damier, les mornes secs, les plages, la "
                "mangrove, la forêt, la montagne et ses eaux chaudes, puis "
                "la mer et les îles. Le chemin change avec le pays, ponton "
                "de planches, trace de pas dans le sable, chemin de pierres "
                "ou sillage d'écume, et les bêtes suivent : frégates au "
                "large, aigrette sur la mangrove, colibri sous la forêt."
            ),
            "image": "Screenshots/nouveaute_27.33.0_zones_voyage.png",
            "image_alt": (
                "La carte du voyage à la traversée de la mangrove : l'eau, "
                "les palétuviers et le ponton de planches."
            ),
        },
    ],
    "27.32.0": [
        {
            "emoji": "\U0001F50D",
            "title": "Six cartes dorment sur le chemin du voyage",
            "description": (
                "Une par région, posée quelque part le long du sentier, et "
                "chacune montre le lieu où elle se cachait. Elles ne "
                "remplacent aucune partie : les cartes se gagnent toujours "
                "en jouant, et il n'y en a que six à trouver. Où ? C'est "
                "tout l'intérêt. Si vous arpentez le chemin sans rien "
                "voir, il finira par vous faire un signe."
            ),
        },
    ],
    "27.31.0": [
        {
            "emoji": "\U0001F33F",
            "title": "Secouez le téléphone, la forêt s'éveille",
            "description": (
                "Sur la carte du voyage, un coup sec fait détaler l'agouti "
                "vers le couvert, lève le garde-bœufs qui bat plus vite, "
                "chasse le colibri de son balisier le temps qu'il revienne, "
                "ouvre un grand rond sur chaque mare et décroche des "
                "feuilles de la canopée, qui tombent sur le sentier. Tout se "
                "repose en trois secondes. C'est le geste des cartes du "
                "carnet, au même seuil."
            ),
        },
    ],
    "27.30.0": [
        {
            "emoji": "\U0001F426",
            "title": "Des eaux et des bêtes dans la forêt du voyage",
            "description": (
                "La carte de Vwayaj a maintenant ses rivières et ses mares, "
                "sous la canopée, et le sentier franchit l'eau sur un petit "
                "pont de planches. Quatre bêtes de la forêt guadeloupéenne y "
                "vivent, chacune à sa manière : le colibri butine d'un "
                "balisier à l'autre et fait du sur-place, l'agouti traverse "
                "le sentier et disparaît sous le couvert, le garde-bœufs "
                "passe au-dessus de l'eau à coups d'ailes lents, et les "
                "ronds s'ouvrent sur la mare."
            ),
            "image": "Screenshots/nouveaute_27.30.0_eaux_et_betes.png",
            "image_alt": (
                "L'écran Vwayaj : le sentier de terre monte à travers une "
                "forêt vue d'en haut, traverse une rivière bleue sur un pont "
                "de planches, longe une mare ronde cerclée de sable où "
                "s'ouvrent des rides, et un colibri vert butine un balisier "
                "rouge au bord du chemin."
            ),
        },
    ],
    "27.29.0": [
        {
            "emoji": "\U0001F3C5",
            "title": "La carte du jour dit ce qu'il lui manque",
            "description": (
                "Sur la carte du mot du jour, la monture dorée du médaillon "
                "restait creuse : la carte n'est pas encore à vous, donc "
                "aucun jeu ne pouvait y être nommé. Elle porte maintenant la "
                "pochette du jour et la mention « carte à gagner », dans un "
                "émail de papier qui ne la fait jamais passer pour une carte "
                "gagnée. Les lecteurs d'écran l'annoncent de la même façon."
            ),
            "image": "Screenshots/nouveaute_27.29.0_medaillon_a_gagner.png",
            "image_alt": (
                "La carte du mot « dlo » en aperçu : son cadre d'argent, sa "
                "fenêtre de paysage, le mot gravé sur la plaque, et au bas "
                "du panneau le médaillon rond qui porte un petit sachet et "
                "la légende « CARTE » au-dessus, « À GAGNER » au-dessous."
            ),
        },
    ],
    "27.28.0": [
        {
            "emoji": "\U0001F6E4",
            "title": "Le voyage passe par un sentier de forêt",
            "description": (
                "La route de Vwayaj n'est plus une ligne de pointillés : "
                "c'est un sentier de terre battue qui monte à travers la "
                "forêt, vue d'en haut comme sur une carte. La terre est "
                "chaude là où vous êtes passé, pâle là où l'herbe l'a "
                "reprise, bordée de fougères et de cailloux, et le nom de "
                "chaque lieu est posé sur une étiquette de papier pour se "
                "lire sur les feuilles."
            ),
            "image": "Screenshots/nouveaute_27.28.0_sentier_voyage.png",
            "image_alt": (
                "L'écran Vwayaj : un sentier de terre serpente du bas vers "
                "le haut à travers une forêt vue d'en haut, houppiers verts "
                "serrés sur les bords ; les jalons des étapes sont des "
                "jetons ronds, cadenas pour celles qui attendent, numéro "
                "vert pour celles qui sont franchies, et chaque nom de lieu "
                "repose sur une petite étiquette de papier."
            ),
        },
    ],
    "27.27.0": [
        {
            "emoji": "\U0001F513",
            "title": "Tout est ouvert, clavier activé ou non",
            "description": (
                "Le mot du jour, les cartes à revoir, les sept jeux, le "
                "magazine et le guide sont là dès la première ouverture, sans "
                "attendre que le clavier soit activé dans Android. Une carte "
                "compacte, en tête, dit ce qu'il reste à faire et porte son "
                "bouton ; « Comment faire ? » déplie le nom à chercher et les "
                "étapes. La configuration détaillée, le clavier d'essai et le "
                "correcteur sont rangés sous « Installer le clavier, pas à "
                "pas » : rien n'est retiré, rien ne passe plus devant."
            ),
            "image": "Screenshots/nouveaute_27.27.0_accueil_sans_clavier.png",
            "image_alt": (
                "L'accueil Dékolaj avec le clavier pas encore activé : en "
                "haut la carte « Votre clavier kréyòl n'est pas encore "
                "activé » et son bouton vert « Activer le clavier kréyòl », "
                "puis la date, le mot du jour dans son sachet madras, la "
                "carte du carnet vide, la rangée « JOUER » avec Mots Mêlés, "
                "Sonjé et Mots Mélangés, le magazine, les réglages du "
                "clavier, « Installer le clavier, pas à pas », le guide et "
                "À propos."
            ),
        },
    ],
    "27.26.0": [
        {
            "emoji": "\U0001F5BC\uFE0F",
            "title": "Le mot du jour ouvre sa carte",
            "description": (
                "Une fois la pochette déchirée, toucher le mot du jour ouvre "
                "sa carte en grand, à retourner du doigt et à incliner comme "
                "celles du carnet, au lieu d'ouvrir la fiche du dictionnaire. "
                "Cette fiche reste à un geste, par « Voir toute la fiche » au "
                "dos de la carte. Tant que le mot n'a pas été gagné dans un "
                "jeu, sa carte se présente comme telle : sans numéro, sans "
                "date et sans partage."
            ),
            "image": "Screenshots/nouveaute_27.26.0_carte_du_jour.png",
            "image_alt": (
                "La carte du mot « kriminèl », très rare, ouverte en grand "
                "par-dessus l'accueil : son cadre doré, un sous-bois de nuit "
                "sous la pluie dans sa fenêtre, le mot gravé sur la plaque, "
                "« criminel(le) » dans le panneau avec le crédit Chalviraj, "
                "et en dessous le lien « Ouvrir la carte »."
            ),
        },
    ],
    "27.25.0": [
        {
            "emoji": "\U0001F3AF",
            "title": "Les jeux se montrent sur l'accueil",
            "description": (
                "Sous « Jouer », les sept vignettes peintes défilent du "
                "doigt : une image par jeu, qui dit ce qu'il demande, là où "
                "l'accueil se contentait d'écrire le nom du dernier joué. "
                "Une touche ouvre le jeu, et l'ordre suit ce que vous "
                "faites : le jeu de votre étape du voyage d'abord, puis "
                "celui auquel vous avez joué en dernier."
            ),
            "image": "Screenshots/nouveaute_27.25.0_bande_jeux.png",
            "image_alt": (
                "La bande « JOUER » de l'accueil : à droite le lien « les "
                "sept jeux › », dessous trois vignettes peintes côte à côte, "
                "Mots Mêlés et sa grille où se lit « kaz », Mo an Karénaj et "
                "ses cases vertes et jaunes, Sonjé et ses cartes ; le nom de "
                "chaque jeu est écrit en blanc sur une plaque de kraft."
            ),
        },
    ],
    "27.24.0": [
        {
            "emoji": "\U0001F5FA\uFE0F",
            "title": "Vwayaj : les six jeux en un voyage",
            "description": (
                "Trente-deux étapes vous emmènent de la Place de la Victoire "
                "aux Saintes, une par lieu de vos cartes, en six régions. "
                "Chaque étape est une partie d'un des six jeux : la franchir "
                "ouvre la suivante, et le plus grand nombre de mots que vous "
                "y avez gagnés reste inscrit sur son jeton. Hors du voyage, "
                "tous les jeux restent ouverts, à toutes leurs difficultés."
            ),
            "image": "Screenshots/nouveaute_27.24.0_voyage.png",
            "image_alt": (
                "L'écran « Vwayaj » : une route en pointillés monte de jalon "
                "en jalon, l'étape 1 « Place de la Victoire » est entourée de "
                "vert, les suivantes portent un cadenas (Mémorial ACTe, "
                "Morne-à-l'Eau, Fort Delgrès, Matouba), un panneau de bois "
                "annonce « Les lieux de mémoire · 0 / 6 », et en bas la fiche "
                "de l'étape propose « Jouer » à Mots Mêlés."
            ),
        },
    ],
    "27.23.0": [
        {
            "emoji": "\U0001F513",
            "title": "Tout est ouvert, même sans le clavier",
            "description": (
                "Les jeux, les cartes, le dictionnaire et le mot du jour vous "
                "attendent dès la première ouverture, avant même d'avoir "
                "installé le clavier. Et si vous passez à un autre clavier, "
                "l'accueil garde tout : une seule carte, en haut, propose de "
                "revenir au kréyòl."
            ),
            "image": "Screenshots/nouveaute_27.23.0_accueil_ouvert.png",
            "image_alt": (
                "Deux accueils côte à côte, avec les quatre onglets Dékolaj, "
                "Jé, Dictionnaire et Kréyòl an mwen. À gauche, la première "
                "ouverture : l'installation, puis « Pas besoin d'attendre le "
                "clavier ». À droite, un autre clavier est choisi : la carte "
                "« Votre clavier kréyòl dort », puis la pochette du mot du "
                "jour et le carnet."
            ),
        },
    ],
    "27.22.0": [
        {
            "emoji": "\U0001F3B4",
            "title": "La pochette devient un vrai sachet de cartes",
            "description": (
                "Une fente pour le suspendre, le nom en grand, trois cartes "
                "en éventail devant la pointe des Châteaux, et une pastille "
                "qui compte ce qu'il contient : le sachet que vous déchirez "
                "après une partie change d'allure, et garde son madras. "
                "Penchez le téléphone, la lumière glisse dessus. Un petit "
                "dessin dans le coin rappelle le jeu qui vous l'a donné."
            ),
            "image": "Screenshots/nouveaute_27.22.0_sachet_madras.png",
            "image_alt": (
                "Deux sachets de madras fermés, « Mot du jour » avec une "
                "carte et « Sanblé » avec trois, puis un sachet ouvert : la "
                "bande de métal s'envole et une carte bleue en sort."
            ),
        },
    ],
    "27.21.0": [
        {
            "emoji": "\U0001F3B2",
            "title": "Tous les jeux passent sur la table",
            "description": (
                "Après « Fraz a twou », les cinq autres jeux prennent des "
                "tuiles en relief. Un surligneur suit votre doigt dans Mots "
                "Mêlés, les lettres de Mots Mélangés se glissent à leur "
                "place, les tuiles de Mo an Karénaj se retournent une à une. "
                "Dans Mokwaré et Mo an plas, chaque mot trouvé prend sa "
                "couleur et montre son sens. Une erreur se reprend "
                "simplement, et un bilan réunit à la fin les mots de la "
                "partie avec leur traduction."
            ),
            "image": "Screenshots/nouveaute_27.21.0_jeux_table.png",
            "image_alt": (
                "Trois jeux côte à côte. Mots Mêlés : « aséfyé » en jaune et "
                "« diné » en rose, dans la grille comme dans la liste. Mots "
                "Mélangés : la tuile « Ò » glisse vers sa place entre K et L. "
                "Mo an Karénaj : « lanmè » trouvé au deuxième essai, en "
                "tuiles vertes, après « lapli »."
            ),
            "images_suite": [
                {
                    "image": "Screenshots/nouveaute_27.21.0_jeux_grilles.png",
                    "image_alt": (
                        "À gauche, Mokwaré : « kimoun » en jaune et « koulè » "
                        "en bleu, avec les touches du jeu en bas. À droite, "
                        "Mo an plas : « bann » et « nouvèl » viennent d'être "
                        "trouvés et montrent leur sens, « bande » et "
                        "« nouvelle »."
                    ),
                },
            ],
        },
    ],
    "27.20.0": [
        {
            "emoji": "\U0001F4D6",
            "title": "Le magazine vous attend sur l'accueil",
            "description": (
                "La couverture du numéro du mois s'affiche en grand dès "
                "l'ouverture de l'application, avec son titre, son niveau et "
                "un bouton « Lire ». Une pastille « Nouveau » le signale tant "
                "que vous ne l'avez pas ouvert. Et si vous avez commencé un "
                "numéro, la carte propose de le reprendre à la page où vous "
                "en étiez."
            ),
            "image": "Screenshots/nouveaute_27.20.0_accueil_magazine.png",
            "image_alt": (
                "L'accueil de l'application : la carte « Le magazine » montre "
                "la couverture de « La marchande de poisson », les pastilles "
                "« A1 » et « Nouveau », la ligne « n° 5 · 18 pages · gratuit » "
                "et un bouton vert « Lire »."
            ),
        },
        {
            "emoji": "\u2702\uFE0F",
            "title": "La pochette du mot du jour se montre",
            "description": (
                "Le sachet de madras est dessiné sur la carte, et trois "
                "choses vraies vous sont dites du mot qu'il cache : s'il est "
                "courant ou rare, combien il a de lettres, et si vous l'avez "
                "déjà écrit au clavier. Une fois la pochette déchirée, la "
                "carte montre aussi la phrase d'auteur du mot, quand il en a "
                "une, et un mot voisin."
            ),
            "image": "Screenshots/nouveaute_27.20.0_pochette_mot_du_jour.png",
            "image_alt": (
                "La carte « Mot du jour » de l'accueil : à gauche un sachet "
                "de madras aux couleurs de la Guadeloupe portant l'étiquette "
                "« Mot du jour », à droite « Votre mot du jour est dans sa "
                "pochette », une ligne d'indice et un bouton vert "
                "« Déchirer »."
            ),
        },
    ],
    "27.19.0": [
        {
            "emoji": "\U0001F446",
            "title": "Le magazine se tourne du doigt",
            "description": (
                "Dans le lecteur, glissez le doigt vers la gauche pour la "
                "page suivante, vers la droite pour revenir : le magazine se "
                "feuillette comme sur papier. Les deux boutons du bas, eux, "
                "disent maintenant « Page précédente » et « Page suivante ». "
                "Et c'est la façon de tenir l'écran qui décide de ce qu'on "
                "voit : une tablette tenue droite montre une page en grand, "
                "couchée elle ouvre le numéro sur deux pages."
            ),
            "image": "Screenshots/nouveaute_27.19.0_magazine_pages.png",
            "image_alt": (
                "Une tablette couchée, le numéro A1 n° 4 « Le cacao » ouvert "
                "aux pages 2 et 3 : à gauche l'édito « Sa ka santi bon ! » et "
                "le sommaire, à droite « Sur la table de Man Titin ». En haut "
                "« 2 et 3 / 18 », en bas deux grands boutons verts « Page "
                "précédente » et « Page suivante »."
            ),
        },
        {
            "emoji": "\U0001F5BC",
            "title": "Une page, et rien d'autre",
            "description": (
                "Le bouton ⤢ en haut du lecteur donne la page à l'écran "
                "entier : plus de titre, plus de boutons, plus même les "
                "barres du téléphone, seulement le magazine. Pour revenir, "
                "pincez la page avec deux doigts, le geste qui referme une "
                "photo. Le double toucher continue d'agrandir le texte, et "
                "tout se fait au doigt, sans un réglage à chercher."
            ),
            "image": "Screenshots/nouveaute_27.19.0_magazine_plein_ecran.png",
            "image_alt": (
                "Une page du magazine seule à l'écran, sans titre ni boutons "
                "ni barre d'état : l'édito « Sa ka santi bon ! », le sommaire "
                "du numéro et les mentions légales, avec la femme au madras "
                "dans la marge de gauche."
            ),
        },
    ],
    "27.18.1": [
        {
            "emoji": "\U0001F4D6",
            "title": "Sur tablette, le magazine s'ouvre en grand",
            "description": (
                "Posez la tablette dans le sens de la largeur et le numéro "
                "s'ouvre comme un vrai magazine : deux pages côte à côte, "
                "jointes à la pliure, dans la même taille qu'avant. La "
                "couverture reste seule, et la dernière page aussi quand elle "
                "tombe impaire, exactement comme lorsqu'on feuillette le "
                "magazine sur le site. La liste des numéros, elle, tient "
                "désormais dans une colonne au milieu de l'écran, le petit "
                "nuage juste à côté du titre qu'il concerne."
            ),
            "image": "Screenshots/nouveaute_27.18.1_magazine_tablette.png",
            "image_alt": (
                "Une tablette couchée, le numéro A1 n° 4 « Le cacao » ouvert "
                "aux pages 2 et 3 : à gauche l'édito « Sa ka santi bon ! » et "
                "le sommaire, à droite « Sur la table de Man Titin » avec les "
                "étagères où sont posés kako, lèt, sik, kannèl, miskad, bè, "
                "pen et tas, la phrase à retenir « Ban-mwen sik-la. » et les "
                "trois mots chokola, cho, sikré. En haut « 2 et 3 / 18 », en "
                "bas les boutons « Avant » et « Après »."
            ),
        },
    ],
    "27.18.0": [
        {
            "emoji": "\U0001F4F0",
            "title": "Le magazine est dans l'application",
            "description": (
                "Où le trouver : ouvrez l'application Klavyé Kréyòl, restez "
                "sur le premier onglet, Dékolaj, et descendez jusqu'à la "
                "carte « Lire le magazine », sous « Choisir un jeu ». Elle "
                "montre la couverture du dernier numéro paru ; touchez-la et "
                "tous les numéros s'affichent, avec leur niveau A1, A2 ou "
                "B1. Un petit nuage signale ceux qui ne sont pas encore sur "
                "votre téléphone : touchez-en un et il vient, en quelques "
                "secondes. Un appui long l'efface quand vous l'avez lu. Le "
                "PDF à imprimer reste à un toucher."
            ),
            "image": "Screenshots/nouveaute_27.18.0_chemin.gif",
            "image_alt": (
                "Le chemin en images, du début à la fin : l'onglet Dékolaj "
                "avec le mot du jour, les cartes à revoir, « Choisir un jeu » "
                "puis la carte « Lire le magazine » qui montre la couverture "
                "du cacao ; elle s'ouvre sur l'écran Magazine, le dernier "
                "numéro en haut avec un bouton vert « Télécharger » et tous "
                "les autres dessous, chacun avec son petit nuage ; le bouton "
                "devient « Téléchargement… 8 sur 18 », puis « 15 sur 18 », et "
                "le numéro s'ouvre tout seul à sa première page ; un double "
                "toucher agrandit le sommaire jusqu'à ce qu'il se lise."
            ),
        },
        {
            "emoji": "\U0001F4D6",
            "title": "Un numéro téléchargé se lit sans réseau",
            "description": (
                "Page après page, avec deux grands boutons, et un double "
                "toucher pour agrandir le texte autant qu'il faut. Une fois "
                "le numéro sur le téléphone, plus rien n'est demandé à "
                "Internet : vous pouvez le lire en avion, dans le bus ou là "
                "où ça ne capte pas. Pour le rouvrir, le même chemin : "
                "Dékolaj, « Lire le magazine », puis le numéro, qui porte "
                "alors un chevron à la place du nuage."
            ),
            "image": "Screenshots/nouveaute_27.18.0_magazine_lecture.png",
            "image_alt": (
                "La page 3 sur 18 du numéro « Le cacao » : « Sur la table de "
                "Man Titin », des étagères où sont posés le cacao, le lait, "
                "le sucre et la cannelle avec leurs étiquettes kako, lèt, "
                "sik, kannèl, la phrase à retenir « Ban-mwen sik-la. », et "
                "en bas les boutons « Avant » et « Après »."
            ),
        },
    ],
    "27.17.0": [
        {
            "emoji": "\U0001F4DD",
            "title": "« Fraz a twou » se joue avec des tuiles de bois",
            "description": (
                "Glissez le mot dans le trou de la phrase, ou touchez-le : "
                "la tuile va s'y poser. Une tuile qui n'entre pas s'éteint "
                "et vous réessayez, sans perdre la phrase. À la fin, un "
                "bilan reprend vos mots avec leur sens, et « Relire les "
                "phrases » vous rend les dix phrases complètes, chacune avec "
                "sa source."
            ),
            "image": "Screenshots/nouveaute_27.17.0_fraz_a_twou.png",
            "image_alt": (
                "À gauche, la phrase « Ana sé pli méyè zanmi an-mwen. » : la "
                "tuile « zanmi » vient de se poser, un « +1 » et quelques "
                "papiers s'envolent, et son sens s'affiche, « ami, amie ». À "
                "droite, le bilan : deux étoiles sur trois, 9 sur 10, et les "
                "mots de la partie avec leur sens."
            ),
        },
    ],
    "27.16.0": [
        {
            "emoji": "\U0001F3A3",
            "title": "Huit scènes de plus dans « An tan lontan »",
            "description": (
                "Le départ pour la pêche à Pointe-Noire, la case en paille, "
                "les bains de Dolé, la fontaine du marché de Pointe-à-Pitre, "
                "la rivière des Pères, la récolte du cacao, la mascarade et "
                "les ka, dessinés d'après des cartes postales "
                "anciennes. L'édition spéciale compte maintenant seize "
                "scènes, du matin à la nuit. Vos cartes déjà gagnées gardent "
                "leur décor."
            ),
            "image": "Screenshots/nouveaute_27.16.0_antan.png",
            "image_alt": (
                "Huit cartes au papier jauni et au cachet de poste : pwason, "
                "kaz, ben, lajan, rivyè, chokola, kannaval et tanbou, chacune "
                "devant sa scène d'autrefois."
            ),
        },
    ],
    "27.15.0": [
        {
            "emoji": "\U0001F4F2",
            "title": "Donner une carte : un code, un scan",
            "description": (
                "Vous ouvrez la carte, touchez « C\u00e9der », et votre "
                "t\u00e9l\u00e9phone affiche le code. L'autre personne "
                "touche « Recevoir » : son appareil photo s'ouvre, elle "
                "vise, la carte arrive. Le code vaut cinq minutes, avec son "
                "compte \u00e0 rebours, et s'il expire la carte vous attend "
                "toujours : un nouveau code se montre d'un toucher."
            ),
            "image": "Screenshots/nouveaute_27.15.0_un_seul_code.png",
            "image_alt": (
                "L'\u00e9cran « manj\u00e9 a quitt\u00e9 votre carnet » : "
                "un grand code QR, le compte \u00e0 rebours « Ce code vaut "
                "encore 4:52 » et le bouton « C'est fait, elle est "
                "arriv\u00e9e »."
            ),
        },
    ],
    "27.14.0": [
        {
            "emoji": "\U0001F5C2\uFE0F",
            "title": "Le carnet ouvre sur vos cartes",
            "description": (
                "Trois bandeaux de trois couleurs et un bouton dans "
                "l'en-t\u00eate appelaient avant qu'on ait vu une seule carte. "
                "Ils tiennent maintenant sur une carte « Aujourd'hui », une "
                "ligne chacun, et seules celles qui ont quelque chose \u00e0 "
                "dire paraissent. La collection commence un tiers d'\u00e9cran "
                "plus haut."
            ),
            "image": "Screenshots/nouveaute_27.14.0_carnet.png",
            "image_alt": (
                "Le carnet Sanbl\u00e9 : une carte « Aujourd'hui » avec le "
                "th\u00e8me du jour et « Recevoir », puis « Vos cartes » et la "
                "collection."
            ),
        },
    ],
    "27.13.0": [
        {
            "emoji": "\U0001F9ED",
            "title": "L'aide est un \u00e9cran, et le guide s'ouvre depuis elle",
            "description": (
                "Le sommaire de l'aide \u00e9tait une bo\u00eete de dialogue du "
                "syst\u00e8me : quatre lignes de texte nu et un bouton "
                "« ANNULER ». Les quatre chapitres de la visite prennent "
                "maintenant le papier des cartes, « Toute la visite » passe "
                "en t\u00eate, et le guide d'utilisation comme \u00c0 propos se "
                "trouvent l\u00e0 o\u00f9 on les cherche."
            ),
            "image": "Screenshots/nouveaute_27.13.0_aide.png",
            "image_alt": (
                "L'\u00e9cran d'aide : un bouton vert « Toute la visite », "
                "puis quatre chapitres et deux lignes de lecture sur des "
                "cartes de papier."
            ),
        },
    ],
    "27.12.0": [
        {
            "emoji": "\U0001F3B4",
            "title": "Choisir l'apparence du clavier en la voyant",
            "description": (
                "Les r\u00e9glages posaient la question en boutons radio, suivis "
                "d'un paragraphe, alors que ce qu'ils r\u00e8glent se voit. Trois "
                "claviers en miniature les remplacent, avec les vraies "
                "lettres : clair, sombre, et « comme le t\u00e9l\u00e9phone », dont la "
                "moiti\u00e9 droite est sombre."
            ),
            "image": "Screenshots/nouveaute_27.12.0_reglages.png",
            "image_alt": (
                "Les r\u00e9glages du clavier : trois claviers azerty en "
                "miniature sous le titre Apparence, celui de gauche cercl\u00e9 "
                "de kraft, sur des cartes de papier."
            ),
        },
    ],
    "27.11.0": [
        {
            "emoji": "\u2328\ufe0f",
            "title": "La page qui ram\u00e8ne au clavier tient en un \u00e9cran",
            "description": (
                "Quand un autre clavier a pris la main, Android interdit au "
                "n\u00f4tre de revenir tout seul : cette page est le seul chemin. "
                "Elle dit maintenant o\u00f9 vous en \u00eates en trois jalons, montre "
                "le nom exact \u00e0 chercher dans la liste, et n'a plus qu'un "
                "bouton. Dessous, votre clavier est dessin\u00e9 en gris : il est "
                "l\u00e0, il attend."
            ),
            "image": "Screenshots/nouveaute_27.11.0_clavier_dort.png",
            "image_alt": (
                "La page « Votre clavier kr\u00e9y\u00f2l dort » : trois jalons, une "
                "note de papier montrant Klavy\u00e9 Kr\u00e9y\u00f2l Karuk\u00e9ra cercl\u00e9 de "
                "vert, un bouton vert, et le clavier dessin\u00e9 en gris dessous."
            ),
        },
    ],
    "27.10.0": [
        {
            "emoji": "\U0001F4EE",
            "title": "« An tan lontan », l'édition spéciale",
            "description": (
                "Une collection à part dans le carnet, sur la Guadeloupe "
                "d'autrefois : le train de la canne, les cabrouets, le pont "
                "de la Rivière Salée, les chalands, la rue Schœlcher, "
                "l'hydravion de la poste, le marché de Trois-Rivières et la "
                "course de canots. Ses cartes ont l'allure de vieilles cartes "
                "postales, avec leur photo dentelée et leur cachet. "
                "Trente-deux cases à remplir, du matin à la nuit."
            ),
            "image": "Screenshots/nouveaute_27.10.0_antan.png",
            "image_alt": (
                "Quatre cartes sur vieux papier, avec une photo à bord "
                "dentelé et un cachet de poste An tan lontan : kann devant le "
                "train de la canne, avyon devant l'hydravion, kannòt devant "
                "la course de canots et konmdifèt devant la rue Schœlcher la "
                "nuit."
            ),
        },
    ],
    "27.9.0": [
        {
            "emoji": "\U0001F3A8",
            "title": "Chaque jeu a sa vignette peinte",
            "description": (
                "Les sept cartes portaient un emoji, dessin\u00e9 par la police du "
                "t\u00e9l\u00e9phone, diff\u00e9rent d'un appareil \u00e0 l'autre, et qui ne "
                "disait pas de quoi le jeu a l'air. Chacun montre maintenant "
                "une sc\u00e8ne : la grille de Mots M\u00eal\u00e9s, les lettres de bois de "
                "Mots M\u00e9lang\u00e9s, la phrase \u00e0 trou de Fraz a twou. On "
                "reconna\u00eet le jeu avant d'avoir lu son nom."
            ),
            "image": "Screenshots/nouveaute_27.9.0_vignettes.png",
            "image_alt": (
                "L'onglet J\u00e9 : sept vignettes peintes sur deux colonnes, "
                "chacune sur la couleur de son jeu avec son nom sur une "
                "plaque de kraft."
            ),
        },
    ],
    "27.8.0": [
        {
            "emoji": "\U0001F50D",
            "title": "Le Dictionnaire vous accueille au lieu d'attendre",
            "description": (
                "Il s'ouvrait sur un champ vide et deux lignes de mode "
                "d'emploi : rien \u00e0 lire, et aucune id\u00e9e de ce qu'il sait. "
                "Il montre maintenant le mot du jour en grand, avec son sens "
                "et une phrase d'auteur, puis deux portes : les mots les plus "
                "courants, et les mots que vos parties vous ont fait gagner."
            ),
            "image": "Screenshots/nouveaute_27.8.0_dictionnaire.png",
            "image_alt": (
                "L'onglet Dictionnaire : un champ de recherche creus\u00e9 dans le "
                "carton, le mot du jour r\u00e8st\u00e9 sur une carte bleue avec sa "
                "traduction, puis les deux portes Les mots les plus courants "
                "et Les mots de vos cartes."
            ),
        },
    ],
    "27.7.0": [
        {
            "emoji": "\U0001F4C8",
            "title": "« Kr\u00e9y\u00f2l an mwen » tient en trois sujets",
            "description": (
                "La page empilait six blocs de m\u00eame poids et l'on y cherchait sa "
                "propre progression. Elle dit maintenant ce qu'elle montre : ce "
                "que vous \u00e9crivez, avec votre niveau et son rang ; le mot du "
                "jour ; vos mots, dont les listes enti\u00e8res s'ouvrent d'un "
                "toucher. Vos mots les plus courts, « s\u00e9 », « ka », « an », y "
                "figurent enfin : ce sont les plus employ\u00e9s du kr\u00e9y\u00f2l."
            ),
            "image": "Screenshots/nouveaute_27.7.0_kreyol_an_mwen.png",
            "image_alt": (
                "La page Kr\u00e9y\u00f2l an mwen : le niveau D\u00e9brouya sur une carte "
                "sarcelle avec le rang 3 dans un anneau, le mot du jour r\u00e8st\u00e9 "
                "sur du papier, puis 480 mots d\u00e9couverts et 9 565 utilisations "
                "sous le titre Vos mots."
            ),
        },
    ],
    "27.6.0": [
        {
            "emoji": "\U0001F5C2\uFE0F",
            "title": "Vos cartes \u00e0 revoir se montrent sur l'accueil",
            "description": (
                "L'accueil annon\u00e7ait « 6 cartes \u00e0 revoir » sans en montrer une "
                "seule. Les trois premi\u00e8res sont maintenant l\u00e0, en vrai : leur "
                "paysage, leur mot, leur cadre. Un toucher ouvre la r\u00e9vision. Le "
                "mot du jour, lui, passe en t\u00eate : c'est le geste du jour, et il "
                "prend deux secondes."
            ),
            "image": "Screenshots/nouveaute_27.6.0_accueil.png",
            "image_alt": (
                "L'accueil du 24 d\u00e9cembre : la pochette du mot du jour \u00e0 "
                "d\u00e9chirer, puis trois vignettes de cartes, ank\u00f2, chir\u00e9 et "
                "sist\u00e8m, sous le titre \u00c0 revoir aujourd'hui et le compte de "
                "sept cartes."
            ),
        },
    ],
    "27.5.0": [
        {
            "emoji": "\U0001F4D6",
            "title": "L'application change de mati\u00e8re",
            "description": (
                "Le fond gris et le bandeau bleu laissent la place au carton et au "
                "papier, la mati\u00e8re m\u00eame des fen\u00eatres de vos cartes. Le titre est "
                "\u00e9crit \u00e0 l'encre, l'aide et les r\u00e9glages sont deux pastilles. Et les "
                "quatre destinations passent en bas de l'\u00e9cran, sous le pouce, "
                "chacune avec son dessin : celle o\u00f9 vous \u00eates porte une tuile de "
                "kraft. Pendant une partie, tout cela s'efface et le jeu prend "
                "l'\u00e9cran entier."
            ),
            "image": "Screenshots/nouveaute_27.5.0_coque.png",
            "image_alt": (
                "L'accueil sur fond de carton clair : le titre Klavy\u00e9 Kr\u00e9y\u00f2l \u00e0 "
                "l'encre, deux pastilles de papier \u00e0 droite, les cartes du jour, et "
                "en bas la barre des quatre destinations, D\u00e9kolaj sur sa tuile de "
                "kraft."
            ),
        },
    ],
    "27.4.0": [
        {
            "emoji": "\U0001F31F",
            "title": "Une carte surprise au fond de la pochette",
            "description": (
                "Chaque partie gagn\u00e9e glisse une carte de plus au fond du sachet, "
                "sur un mot que le jeu ne vous a pas montr\u00e9. C\'est le plus souvent "
                "un voisin de ce que vous venez de gagner. Elle arrive en dernier, "
                "apr\u00e8s vos cartes, jamais sur un mot que vous avez d\u00e9j\u00e0, et elle "
                "porte sa provenance \u00e0 elle."
            ),
            "image": "Screenshots/nouveaute_27.4.0_carte_surprise.png",
            "image_alt": (
                "La carte du mot lanmou, amour, sa fen\u00eatre sur le cimeti\u00e8re de "
                "Morne-\u00e0-l\'Eau, sa phrase d\'auteur, et en bas le m\u00e9daillon "
                "Gliss\u00e9e en surprise \u00e0 l\'\u00e9tincelle."
            ),
        },
    ],
    "27.3.0": [
        {
            "emoji": "\U0001F3F5\uFE0F",
            "title": "La pochette en madras",
            "description": (
                "Le sachet scell\u00e9 que vous d\u00e9chirez apr\u00e8s chaque partie gagn\u00e9e est "
                "imprim\u00e9 madras. Un vrai tissage : les bandes se croisent, le "
                "croisement fonce, et le motif se poursuit d'un morceau \u00e0 l'autre "
                "pendant que le doigt ouvre la pochette. Les \u00e9clats de papier qui "
                "s'envolent avec la bande en prennent les couleurs."
            ),
            "image": "Screenshots/nouveaute_27.3.0_sachet_madras.png",
            "image_alt": (
                "Le sachet scell\u00e9 du carnet, imprim\u00e9 madras safran, rouge, or et "
                "vert, le nom Sanbl\u00e9 sur une \u00e9tiquette de papier cr\u00e8me, le logo "
                "Potomitan en pastille ronde et la mention 3 cartes."
            ),
        },
    ],
    "27.2.0": [
        {
            "emoji": "\U0001F1EB\U0001F1F7",
            "title": "Le fran\u00e7ais au complet",
            "description": (
                "Le clavier conna\u00eet maintenant 125 348 formes fran\u00e7aises au lieu de "
                "662. La seconde rang\u00e9e de suggestions propose enfin les mots que "
                "vous \u00e9crivez vraiment, et le correcteur cesse de souligner du "
                "fran\u00e7ais correct dans vos autres applications."
            ),
            "image": "Screenshots/nouveaute_27.2.0_francais_complet.png",
            "image_alt": (
                "La barre de suggestions \u00e0 deux rang\u00e9es : en vert Adan, Avan et Ban "
                "en kr\u00e9y\u00f2l, en bleu Abandonn\u00e9 et Abandonner en fran\u00e7ais."
            ),
        },
    ],
    "27.1.0": [
        {
            "emoji": "\U0001F5BC\uFE0F",
            "title": "Le mot du jour sort en carte",
            "description": (
                "La pochette du mot du jour s\'ouvre maintenant sur une vraie carte "
                "du carnet : son paysage de Guadeloupe, son heure selon la raret\u00e9 du "
                "mot, sa plaque grav\u00e9e et son sens. Si vous avez d\u00e9j\u00e0 gagn\u00e9 le mot, "
                "c\'est votre carte, avec sa r\u00e9vision et le jeu qui l\'a donn\u00e9e."
            ),
            "image": "Screenshots/nouveaute_27.1.0_mot_du_jour_carte.gif",
            "image_alt": (
                "Sur l\'accueil, la pochette du mot du jour se d\u00e9chire et laisse "
                "para\u00eetre la carte du mot, avec son paysage et sa glose."
            ),
        },
    ],
    "27.0.0": [
        {
            "emoji": "\U0001f33a",
            "title": "Les cartes de d\u00e9cembre fleurissent",
            "description": (
                "Une carte gagn\u00e9e pendant les Chant\u00e9 Nw\u00e8l montre par sa fen\u00eatre "
                "les plantes de la saison : l\'anthurium, le balisier embl\u00e8me de la "
                "Guadeloupe, et le pois d\'Angole, qui se r\u00e9colte en d\u00e9cembre et fait "
                "le plat de la f\u00eate. Jusqu\'\u00e0 la pluie d\'hivernage qui tombe dessus."
            ),
            "image": "Screenshots/nouveaute_27.0.0_fleurs_de_saison.png",
            "image_alt": (
                "Une carte tr\u00e8s rare de nuit : dans la fen\u00eatre cintr\u00e9e, des "
                "anthuriums rouges \u00e0 gauche et un balisier \u00e0 droite, sous la pluie."
            ),
        },
        {
            "emoji": "\u2728",
            "title": "Le calendrier de Chant\u00e9 Nw\u00e8l",
            "description": (
                "Du 1er au 24 d\u00e9cembre, une case par jour, et derri\u00e8re chacune un "
                "mot de la saison \u00e0 ajouter \u00e0 votre carnet. Une case oubli\u00e9e vous "
                "attend jusqu\'au 6 janvier : rien ne se perd, rien ne se compte, et "
                "aucune notification ne vous rappelle \u00e0 l\'ordre."
            ),
            "image": "Screenshots/nouveaute_27.0.0_chante_nwel.gif",
            "image_alt": (
                "Le calendrier de Chant\u00e9 Nw\u00e8l : vingt-quatre portes de papier kraft "
                "aux num\u00e9ros grav\u00e9s en or sur un fond vert nuit, et la carte "
                "\u00ab wonm \u00bb, rhum, sortie de la case du jour."
            ),
        },
        {
            "emoji": "\U0001f4ca",
            "title": "Ce qu\'on gagne dans un jeu, avant d\'y jouer",
            "description": (
                "Mokwar\u00e9, Mo an plas et Fraz a twou disent ce qu\'ils contiennent : "
                "combien de mots \u00e0 gagner, combien sont d\u00e9j\u00e0 dans votre carnet, "
                "la carte la plus rare, et la part de chaque palier en barres. Des chiffres "
                "calcul\u00e9s sur les grilles livr\u00e9es, rien d\'invent\u00e9."
            ),
            "image": "Screenshots/nouveaute_27.0.0_fiche_du_jeu.png",
            "image_alt": (
                "Deux fiches de jeu : Mo an plas, 439 mots \u00e0 gagner, 11 d\u00e9j\u00e0 au "
                "carnet, 7,9 cartes par grille ; et Fraz a twou, 240 mots, avec dans les deux "
                "cas la part de chaque palier de raret\u00e9 en barres color\u00e9es."
            ),
        },
        {
            "emoji": "\U0001f4c5",
            "title": "Le mot du jour arrive dans une pochette",
            "description": (
                "Le mot du jour ne s'affiche plus tout seul : il est dans un sachet "
                "qu'on d\u00e9chire du doigt. Une pochette oubli\u00e9e attend le "
                "jour suivant, sans jours de suite compt\u00e9s ni notification."
            ),
            "image": "Screenshots/nouveaute_27.0.0_mot_du_jour_pochette.png",
            "image_alt": (
                "\u00c0 gauche la pochette kraft du mot du jour, une carte, son "
                "titre \u00ab Mot du jour \u00bb grav\u00e9 en or au-dessus du logo "
                "Potomitan ; \u00e0 droite la carte ouverte sur le mot pann et sa "
                "traduction."
            ),
        },
        {
            "emoji": "\U0001f3af",
            "title": "Un mot du jour qui se lit vraiment",
            "description": (
                "Le mot du jour est tir\u00e9 par bandes de fr\u00e9quence. Un jour "
                "sur quatre tombait sur un mot presque jamais \u00e9crit ; d\u00e9sormais "
                "trois jours sur quatre il se lit vraiment, sans que les mots rares disparaissent."
            ),
        },
        {
            "emoji": "\u2702\ufe0f",
            "title": "La pochette arrive scell\u00e9e",
            "description": "Chaque partie gagn\u00e9e ouvre d'abord une pochette de papier kraft. On glisse le doigt le long des pointill\u00e9s, la bande se d\u00e9tache puis s'envole en \u00e9clats, une colonne de lumi\u00e8re monte du sachet \u00e0 la couleur de la plus belle carte, et la premi\u00e8re carte en sort. Un simple appui l'ouvre aussi, pour qui ne glisse pas.",
            "image": "Screenshots/nouveaute_27.0.0_pochette_scellee.png",
            "image_alt": (
                "Deux \u00e9tats de la pochette kraft \u00ab Sanbl\u00e9 \u00bb, 3 cartes : "
                "ferm\u00e9e avec ses pointill\u00e9s, puis ouverte, la bande envol\u00e9e "
                "et le dos d'une carte qui monte dans une colonne de lumi\u00e8re."
            ),
        },
        {
            "emoji": "\U0001f514",
            "title": "Les cartes et les jeux s'entendent",
            "description": "Une carte qui se retourne claque, une carte rare arrive sur un carillon, une r\u00e9vision r\u00e9ussie fait deux notes qui montent. Tout est fabriqu\u00e9 par l'application, rien n'est enregistr\u00e9, rien ne sonne quand le t\u00e9l\u00e9phone est en silencieux, et une erreur ne sonne jamais. Un seul r\u00e9glage, « Sons des cartes », les gouverne tous, s\u00e9par\u00e9ment du son des touches.",
        },
        {
            "emoji": "\U0001f4c8",
            "title": "Votre chemin avec un mot",
            "description": "La fiche d'un mot d\u00e9j\u00e0 r\u00e9vis\u00e9 trace sa courbe : son niveau jour apr\u00e8s jour, en marches, un point vert quand vous l'avez retrouv\u00e9, un rouge quand la carte est repartie du d\u00e9but. Ce journal est la seule chose dat\u00e9e que l'application garde, et il ne quitte jamais le t\u00e9l\u00e9phone, pas m\u00eame vers un nouveau.",
            "image": "Screenshots/nouveaute_27.0.0_courbe_revisions.png",
            "image_alt": (
                "La fiche du mot plizanpli et sa courbe VOTRE CHEMIN AVEC CE MOT : "
                "six r\u00e9visions en marches d'escalier depuis le 14 novembre 2026, "
                "dont une chute en rouge du niveau 3 au niveau 0."
            ),
        },
        {
            "emoji": "\U0001f4cb",
            "title": "Ce mot et vous",
            "description": "Trois lignes au bas de chaque fiche, et seulement celles qui ont quelque chose \u00e0 dire : si le mot est courant dans les textes cr\u00e9oles, combien de fois vous l'avez tap\u00e9 au clavier, et quand vous avez gagn\u00e9 sa carte. Le compte des frappes ne quitte jamais le t\u00e9l\u00e9phone.",
            "image": "Screenshots/nouveaute_27.0.0_ce_mot_et_vous.png",
            "image_alt": (
                "La fiche du mot plizanpli, sa section CE MOT ET VOUS : "
                "Dans les textes, On le lit rarement ; Au clavier, Tap\u00e9 14 fois ; "
                "Au carnet, Gagn\u00e9e le 16 d\u00e9cembre 2026 dans Mo an plas."
            ),
        },
        {
            "emoji": "\U0001f3af",
            "title": "O\u00f9 gagner un mot, chiffr\u00e9",
            "description": "La fiche d'un mot dit d\u00e9sormais dans quels jeux il se gagne, et avec quelle chance : « Mokwar\u00e9 : 7 grilles, 3,9 % sur 180 ». Compt\u00e9 sur les grilles et les phrases vraiment livr\u00e9es dans l'application, pour les trois jeux qui en ont ; les autres tirent leurs mots au hasard, et rien ne leur est promis.",
            "image": "Screenshots/nouveaute_27.0.0_ou_le_gagner.png",
            "image_alt": (
                "La fiche du mot kay, sa section O\u00d9 LE GAGNER avec deux barres, "
                "Mokwar\u00e9 7 grilles \u00e0 3,9 % sur 180 et Mo an plas 1 grille \u00e0 "
                "0,6 % sur 180."
            ),
        },
        {
            "emoji": "\U0001f517",
            "title": "La carte et le Dictionnaire se r\u00e9pondent",
            "description": "Du dos d'une carte, « Voir toute la fiche » ouvre le Dictionnaire sur le mot, avec tous ses sens, ses phrases d'auteurs et ses mots voisins. Et depuis le Dictionnaire, « Voir ma carte dans Sanbl\u00e9 » rouvre le carnet droit sur la carte, quand le mot est d\u00e9j\u00e0 gagn\u00e9.",
            "image": "Screenshots/nouveaute_27.0.0_carte_et_fiche.png",
            "image_alt": (
                "La fiche du mot plizanpli dans le Dictionnaire, ses deux sens, "
                "sa source Chalviraj, et au pied trois boutons dont "
                "\u00ab Voir ma carte dans Sanbl\u00e9 \u00bb."
            ),
        },
        {
            "emoji": "\U0001f504",
            "title": "La carte se retourne sur sa fiche",
            "description": "Un appui bref sur une carte ouverte la retourne, d'un seul demi-tour sec. Au dos : le mot en grand, sa raret\u00e9 dite en une phrase, son premier sens, puis deux cases, d'o\u00f9 vient la carte et o\u00f9 elle en est de sa r\u00e9vision, avec une jauge d'un cran par niveau. Tout tient dans la carte, rien \u00e0 faire d\u00e9filer, et un second appui la remet \u00e0 l'endroit.",
            "image": "Screenshots/nouveaute_27.0.0_dos_de_la_carte.png",
            "image_alt": (
                "Le dos de la carte du mot kr\u00e9y\u00f2l plizanpli : la pastille "
                "\u00ab Tr\u00e8s rare \u00bb, le num\u00e9ro 004, le mot en grand, \u00ab On le lit "
                "rarement : une belle prise ! \u00bb, \u00ab de plus en plus \u00bb, et deux "
                "cases, Votre carte et R\u00e9vision."
            ),
        },
        {
            "emoji": "\U0001f0cf",
            "title": "La carte ouverte se tient en main",
            "description": "Gardez le doigt sur une carte ouverte, ou faites-le glisser lentement, et elle se tourne vers vous : la lumi\u00e8re balaie l'or du cadre, la tranche appara\u00eet, le d\u00e9cor prend de la profondeur. Un geste vif passe \u00e0 la carte suivante, comme avant. Pos\u00e9e, la carte flotte sur cinq mouvements lents qui ne reviennent jamais ensemble, si bien qu'elle ne reste jamais tout \u00e0 fait immobile. Les trois premi\u00e8res fois, une phrase sous la carte dit les deux gestes, puis elle s'efface.",
            "image": "Screenshots/nouveaute_27.0.0_carte_en_main.png",
            "image_alt": (
                "La carte tr\u00e8s rare du mot kr\u00e9y\u00f2l plizanpli, inclin\u00e9e sous le "
                "doigt : le cadre dor\u00e9 fuit vers la droite, la lumi\u00e8re glisse sur "
                "le m\u00e9tal et la tranche du carton se voit sur le bord gauche."
            ),
        },
        {
            "emoji": "\U0001f54a\ufe0f",
            "title": "Chaque carte dit d'o\u00f9 elle vient et depuis quand",
            "description": "Sous la carte ouverte, une ligne rappelle ce que le carnet savait sans le dire : \u00ab Gagn\u00e9e le 16 d\u00e9cembre 2026 dans Mo an plas \u00bb, ou offerte en bienvenue, ou re\u00e7ue en cadeau d'un autre t\u00e9l\u00e9phone. Derri\u00e8re la carte, un halo de la couleur de son palier dit sa raret\u00e9 d'un coup d'\u0153il, du commun au tr\u00e8s rare.",
            "image": "Screenshots/nouveaute_27.0.0_aide_et_provenance.png",
            "image_alt": (
                "La carte du mot kr\u00e9y\u00f2l plizanpli, \u00ab de plus en plus, davantage \u00bb, "
                "dans un halo violet. Sous elle, en italique, \u00ab Gardez le doigt sur la "
                "carte pour l'incliner. Glissez de c\u00f4t\u00e9 pour la suivante. \u00bb, puis "
                "\u00ab Gagn\u00e9e le 16 d\u00e9cembre 2026 dans Mo an plas \u00bb."
            ),
        },
        {
            "emoji": "\U0001f512",
            "title": "Verrouiller une carte pour ne pas la c\u00e9der par erreur",
            "description": "C\u00e9der une carte la retire du carnet : c'est le seul geste qui fasse perdre quelque chose. Un bouton \u00e0 c\u00f4t\u00e9 de \u00ab C\u00e9der \u00bb pose un verrou sur la carte \u00e0 laquelle vous tenez. Tant qu'il est l\u00e0, \u00ab C\u00e9der \u00bb p\u00e2lit et refuse, et il faut lever le verrou d'un geste d\u00e9lib\u00e9r\u00e9 avant de pouvoir la donner.",
            "image": "Screenshots/nouveaute_27.0.0_carte_verrouillee.png",
            "image_alt": (
                "La carte du mot kr\u00e9y\u00f2l plizanpli. En bas, le bouton \u00ab Partager \u00bb "
                "en violet, le bouton \u00ab C\u00e9der \u00bb p\u00e2li, et un cadenas ferm\u00e9 sur un "
                "rond dor\u00e9."
            ),
        },
        {
            "emoji": "\U0001f50d",
            "title": "Chercher un mot dans la collection",
            "description": "Un champ en t\u00eate du carnet cherche par le mot, par ses autres fa\u00e7ons de l'\u00e9crire, ou par son sens en fran\u00e7ais, sans se soucier des accents. Il conna\u00eet aussi des mots fran\u00e7ais qui n'apparaissent nulle part sur les cartes : taper \u00ab v\u00e9randa \u00bb trouve la carte de galri. Le compte en t\u00eate suit ce que vous cherchez.",
            "image": "Screenshots/nouveaute_27.0.0_chercher_un_mot.png",
            "image_alt": (
                "Le carnet Sanbl\u00e9 avec \u00ab eau \u00bb dans le champ de recherche et deux "
                "cartes en r\u00e9ponse : dlo, \u00ab eau \u00bb, et ank\u00f2, \u00ab de nouveau, encore "
                "une fois \u00bb."
            ),
        },
        {
            "emoji": "\U0001f5d3\ufe0f",
            "title": "Un th\u00e8me du jour, et les cartes \u00e0 une r\u00e9vision du sceau",
            "description": "Deux lignes en t\u00eate du carnet. L'une met en avant une s\u00e9rie commenc\u00e9e, la m\u00eame toute la journ\u00e9e, une autre demain : une suggestion, sans r\u00e9compense ni jours de suite \u00e0 tenir. L'autre compte les cartes \u00e0 une seule r\u00e9vision r\u00e9ussie d'\u00eatre acquises, et la toucher ouvre l'\u00e9tag\u00e8re sur ces cartes-l\u00e0.",
            "image": "Screenshots/nouveaute_27.0.0_theme_du_jour.png",
            "image_alt": (
                "Le haut du carnet Sanbl\u00e9 : \u00ab 3 cartes \u00e0 une r\u00e9vision d'\u00eatre "
                "acquises \u00bb sur fond vert p\u00e2le, puis \u00ab Th\u00e8me du jour : Les six jeux "
                "\u00b7 5/6 \u00bb sur fond cr\u00e8me."
            ),
        },
        {
            "emoji": "\U0001f3f7\ufe0f",
            "title": "Les s\u00e9ries se filtrent",
            "description": "La vue S\u00e9ries montrait tout \u00e0 la file. Trois filtres la rangent : toutes, les plus avanc\u00e9es, ou seulement les compl\u00e8tes. \u00ab Les plus avanc\u00e9es \u00bb remonte celles o\u00f9 il vous manque le moins de cartes, et chaque filtre dit ce qu'il en est quand il ne rend rien.",
            "image": "Screenshots/nouveaute_27.0.0_filtres_series.png",
            "image_alt": (
                "La vue S\u00e9ries du carnet avec trois boutons, Toutes, Les plus "
                "avanc\u00e9es et Compl\u00e8tes, au-dessus de la s\u00e9rie \u00ab Les paysages \u00bb "
                "marqu\u00e9e 6 sur 128."
            ),
        },
        {
            "emoji": "\U0001f3c5",
            "title": "Neuf titres gagn\u00e9s en jouant",
            "description": "Premi\u00e8re carte, main heureuse, les quatre raret\u00e9s, trois paliers de collection, s\u00e9rie compl\u00e8te, tour des jeux, cadeau re\u00e7u. Les titres \u00e0 venir se montrent avec ce qu'il faut faire : rien de cach\u00e9, rien \u00e0 deviner. Un titre gagn\u00e9 reste \u00e0 vous, m\u00eame si la carte qui l'a valu a \u00e9t\u00e9 c\u00e9d\u00e9e depuis.",
            "image": "Screenshots/nouveaute_27.0.0_mes_titres.png",
            "image_alt": (
                "La section \u00ab Mes titres (3 sur 9) \u00bb de l'onglet Kr\u00e9y\u00f2l an mwen : "
                "Premi\u00e8re carte, Main heureuse et Les quatre raret\u00e9s sur fond dor\u00e9, "
                "les six autres gris\u00e9s avec un cadenas et leur condition."
            ),
        },
        {
            "emoji": "\u270d\ufe0f",
            "title": "Le correcteur dit dans quelle langue il travaille",
            "description": "Dans les r\u00e9glages d'Android, les trois langues du correcteur portaient le m\u00eame nom et rien ne les distinguait. Elles s'appellent maintenant par leur nom : fran\u00e7ais, kr\u00e9y\u00f2l gwadloup\u00e9yen, cr\u00e9ole ha\u00eftien. Et l'\u00e9cran qui installe le correcteur dit les trois gestes \u00e0 faire, dans l'ordre, jusqu'\u00e0 l'avertissement d'Android.",
            "image": "Screenshots/nouveaute_27.0.0_correcteur_langues.png",
            "image_alt": (
                "La bo\u00eete \u00ab Langues \u00bb des r\u00e9glages Android du correcteur, avec "
                "Correcteur Krey\u00f2l (fran\u00e7ais), Correcteur Krey\u00f2l (kr\u00e9y\u00f2l "
                "gwadloup\u00e9yen) et Correcteur Krey\u00f2l (cr\u00e9ole ha\u00eftien)."
            ),
        },
        {
            "emoji": "\u2328\ufe0f",
            "title": "Le clavier tient toute la place qu'on lui donne",
            "description": "Sur Android 13 et suivants, la derni\u00e8re rang\u00e9e du clavier passait en partie sous la barre de navigation du syst\u00e8me, qui se pose dans la fen\u00eatre du clavier lui-m\u00eame. Les touches du bas sont de nouveau enti\u00e8res, et rien ne bouge sur les t\u00e9l\u00e9phones o\u00f9 le probl\u00e8me ne se posait pas.",
        },
    ],
    "26.3.0": [
        {
            "emoji": "\U0001f3b4",
            "title": "Un dos de carte orn\u00e9, qui dit ce que vous allez retourner",
            "description": "Quand une pochette s'ouvre, le dos de la carte est une nuit grav\u00e9e, encadr\u00e9e du m\u00e9tal de son palier, avec le logo Potomitan au c\u0153ur d'un m\u00e9daillon \u00e0 perles et le nom du jeu tout autour. \u00c9tain pour une carte commune, bronze pour une peu commune, argent pour une rare, or et halo lumineux pour une tr\u00e8s rare : vous savez ce que vous tenez avant de l'avoir retourn\u00e9. Les cartes rares portent en plus une ferronnerie aux quatre angles. Le dos a maintenant la forme de la carte, et il se lit dans les deux sens, comme un vrai jeu : rien n'y dit par quel bout on le tient.",
            "image": "Screenshots/nouveaute_26.3.0_dos_orne.png",
            "image_alt": (
                "Les quatre dos de carte c\u00f4te \u00e0 c\u00f4te, un par palier. Un fond "
                "bleu nuit grav\u00e9 de rosaces, un cadre de m\u00e9tal qui va de "
                "l'\u00e9tain gris \u00e0 l'or, un m\u00e9daillon central \u00e0 bordure de perles "
                "o\u00f9 le logo Potomitan est pos\u00e9 sur un rond blanc, et le nom "
                "\u00ab Mots M\u00eal\u00e9s \u00bb \u00e9crit deux fois en rond, une fois \u00e0 l'endroit et "
                "une fois \u00e0 l'envers. Les trois derniers portent une "
                "ferronnerie dor\u00e9e ou argent\u00e9e aux quatre angles."
            ),
        },
        {
            "emoji": "\u26a1",
            "title": "Les cartes s'ouvrent sans attendre",
            "description": "La premi\u00e8re carte touch\u00e9e restait un instant derri\u00e8re le voile avant de se retourner, le temps que son paysage se peigne : ses plans se pr\u00e9parent maintenant \u00e0 plusieurs \u00e0 la fois. Passer d'une carte \u00e0 la suivante d'un gliss\u00e9 du doigt se fait sans temps d'arr\u00eat, le d\u00e9cor de la carte qui arrive attendant d'\u00eatre pos\u00e9 pour reprendre vie. Et la carte penche d'un seul mouvement : l'image avan\u00e7ait \u00e0 deux cadences m\u00eal\u00e9es, ce qui donnait un battement.",
        },
    ],
    "26.2.0": [
        {
            "emoji": "\U0001f5e3\ufe0f",
            "title": "Les mots se montrent \u00e0 l'\u0153uvre",
            "description": "La fiche d'un mot, dans l'onglet Dictionnaire, porte maintenant des phrases qui l'emploient : 548 mots en ont. Les unes sont des extraits d'auteurs guadeloup\u00e9ens, avec le nom de l'auteur ou de l'\u0153uvre ; les autres viennent du dictionnaire Chalviraj avec leur traduction en fran\u00e7ais, et se lisent donc m\u00eame quand la phrase r\u00e9siste. Au-dessous, les mots voisins se touchent du doigt et ouvrent leur propre fiche : de kou \u00e0 gat\u00e9, et de gat\u00e9 on revient. La nature du mot et ses autres graphies s'affichent quand le dictionnaire les donne.",
            "image": "Screenshots/nouveaute_26.2.0_phrases_et_voisins.png",
            "image_alt": (
                "La fiche du mot \u00ab vw\u00e8 \u00bb dans l'onglet Dictionnaire. En "
                "fran\u00e7ais : voir, constater, apercevoir, se rendre compte, "
                "rep\u00e9rer. Puis deux phrases d'exemple avec leur traduction, "
                "\u00ab Ou vw\u00e8 ou pa vw\u00e8, ou tann ou pa tann \u00bb, \u00ab Motus et "
                "bouche cousue \u00bb, et \u00ab I pa ka vw\u00e8 \u00bb, \u00ab Il est aveugle \u00bb. "
                "Dessous, trois mots voisins en pastilles, ap\u00e9si, av\u00e8g et "
                "gad\u00e9, et la source du sens, Chalviraj en CC BY-NC-SA 4.0."
            ),
        },
        {
            "emoji": "\U0001f50d",
            "title": "La recherche en fran\u00e7ais trouve 350 mots de plus",
            "description": "Tapez \u00ab v\u00e9randa \u00bb dans l'onglet Dictionnaire : il vous donne galri, la galerie qui fait le tour de la maison. Ces mots fran\u00e7ais-l\u00e0 n'\u00e9taient \u00e9crits nulle part \u00e0 l'\u00e9cran, et la recherche ne pouvait donc pas les voir ; ils viennent de l'index fran\u00e7ais du dictionnaire Chalviraj.",
        },
        {
            "emoji": "\U0001f0cf",
            "title": "62 cartes gagnent leur phrase",
            "description": "Dans le carnet Sanbl\u00e9, des mots qui n'avaient que leur sens \u00e0 montrer portent maintenant une phrase qui les emploie, avec le nom du dictionnaire qui l'a \u00e9crite. Le mot y ressort en gras, comme sur les cartes qui en avaient d\u00e9j\u00e0 une.",
        },
    ],
    "26.1.0": [
        {
            "emoji": "📜",
            "title": "La carte dit d'où vient son sens",
            "description": "Au pied du panneau, sous la traduction et la phrase d'auteur, chaque carte de Sanblé nomme maintenant en entier le dictionnaire qui lui donne son sens, avec son adresse et sa licence : Chalviraj, Kreyolopedia ou le Wiktionnaire. Une carte partagée en image emporte son crédit avec elle. L'étiquette qui surmontait le panneau a disparu, et la place qu'elle prenait revient au texte : le sens, la phrase et les deux crédits tiennent ensemble.",
            "image": "Screenshots/nouveaute_26.1.0_source_carte.gif",
            "image_alt": (
                "Animation en deux temps, au pied du panneau d'une carte de "
                "Sanblé. 1. La carte « manjé » (manger, la nourriture), "
                "devant le ponton de la Darse : sous la phrase « An kay "
                "òwganizé on bwè é manjé bòdlanmè » créditée « Corpus "
                "Potomitan », la ligne de source se surligne : Kreyolopedia, "
                "son adresse et sa licence CC BY-SA 4.0. 2. Un glissé amène "
                "la carte suivante du paquet, « linèt » (lunettes), au cadre "
                "doré et aux guirlandes de décembre : sa ligne à elle se "
                "surligne, Chalviraj Kréyòl Gwadloupéyen, son adresse et sa "
                "licence CC BY-NC-SA 4.0."
            ),
        },
    ],
    "26.0.0": [
        {
            "emoji": "📖",
            "title": "Quatre fois plus de mots traduits",
            "description": "L'onglet Dictionnaire donne le sens en français de 3 353 mots kréyòl au lieu de 1 145. Les mots qu'on rencontre à chaque phrase sont enfin traduits : sé, on, pou, ou, ki, la, ni, fè, sa, mwen, di. Un mot qui a plusieurs sens les montre l'un après l'autre. Ce saut ne vient pas de nous : il vient de Chalviraj, un dictionnaire kréyòl gwadloupéyen de 11 560 mots dont l'auteur a accepté d'en ouvrir l'accès au clavier, et que nous remercions. Chaque fiche dit d'où vient sa traduction et renvoie à l'article d'origine. Les jeux et le carnet y puisent aussi : un mot gagné devient une carte dès qu'il a un sens à montrer.",
            "chiffres": [
                {"valeur": 3353, "libelle": "mots traduits"},
                {"valeur": 2208, "libelle": "traductions nouvelles"},
                {"valeur": 86, "libelle": "% des mots du corpus"},
            ],
            "image": "Screenshots/nouveaute_26.0.0_dictionnaire.png",
            "image_alt": (
                "L'onglet Dictionnaire ouvert sur la fiche de « sé », le "
                "troisième mot le plus fréquent du kréyòl, qui n'avait "
                "aucune traduction. En français : « c'est, ce sont », puis "
                "les autres sens, « être (copule) précédé d'un nom ou d'un "
                "pronom », « ces », « les ». Sous la fiche, la source de la "
                "traduction et le bouton qui ouvre son article."
            ),
        },
    ],
    "25.1.0": [
        {
            "emoji": "🐠",
            "title": "Des lagons clairs, et une raie à Petite-Terre",
            "description": "À l'Îlet du Gosier et à Petite-Terre, l'eau des cartes de Sanblé est devenue transparente : près du bord on voit le sable, les herbiers et la lumière qui danse au fond, et l'eau fonce vers la barrière de corail. Sous celle de Petite-Terre, une raie pastenague plane sur le sable en ondulant le bord de ses ailes ; secouez le téléphone, elle file vers le fond, puis revient.",
            "image": "Screenshots/nouveaute_25.1.0_lagons_clairs.gif",
            "image_alt": (
                "Animation : le lagon de l'Îlet du Gosier avant, fait de "
                "bandes de papier turquoise opaques, puis maintenant, une "
                "seule eau claire où l'on voit le sable, des herbiers et des "
                "reflets de lumière, plus sombre vers la barrière. Puis le "
                "lagon de Petite-Terre, avec son phare et son iguane, où une "
                "raie glisse lentement sous l'eau, au-dessus du sable."
            ),
        },
        {
            "emoji": "🅱️",
            "title": "Le mot de la carte, en gras dans sa phrase",
            "description": "Sur chaque carte de Sanblé, le mot gagné est maintenant en gras dans la phrase d'auteur qui le montre à l'œuvre : on le retrouve d'un coup d'œil, sans relire la ligne.",
            "image": "Screenshots/nouveaute_25.1.0_mot_en_gras.gif",
            "image_alt": (
                "Animation : quatre cartes de Sanblé l'une après l'autre. "
                "« lanmè » (mer), avec « Dèyè dènyé lizyè a on lanm a lanmè », "
                "« pyébwa » (arbre), avec « Désèwten ti pyébwa ni plizyè wòl », "
                "« mèsi » (merci) et « kouté » (écouter) : dans chaque phrase, "
                "le mot de la carte est en gras."
            ),
        },
    ],
    "25.0.0": [
        {
            "emoji": "🏖️",
            "title": "La plage de la Datcha et les Mamelles",
            "description": "Les cartes de Sanblé ont deux nouveaux lieux de Guadeloupe : la plage de la Datcha au Gosier, avec sa mer claire, son raisinier et ses touloulous, et les deux mornes des Mamelles dans la forêt, où passe le colibri. Une carte déjà gagnée garde son paysage, et une carte donnée arrive avec le sien. Sur la carte ouverte, secouer le téléphone fait répondre le paysage : les touloulous filent, les tourterelles s'envolent, le pélican part vers le large.",
            "chiffres": [
                {"valeur": 2, "libelle": "nouveaux lieux"},
                {"valeur": 32, "libelle": "lieux de Guadeloupe"},
                {"valeur": 128, "libelle": "cases dans l'album"},
            ],
            "image": "Screenshots/nouveaute_25.0.0_datcha_mamelles.png",
            "image_alt": (
                "Deux cartes de Sanblé ouvertes côte à côte. À gauche, "
                "« manjé » (manger, la nourriture) montre la plage de la "
                "Datcha : la mer claire, le sable et deux touloulous, le "
                "raisinier et le mur de pierres de corail. À droite, "
                "« gran » (grand) montre les deux mornes boisés des "
                "Mamelles au-dessus de la forêt, en papier découpé."
            ),
        },
    ],
    "24.0.0": [
        {
            "emoji": "✂️",
            "title": "Des paysages en papier découpé",
            "description": "Les trente lieux de Guadeloupe des cartes de Sanblé sont redessinés d'après des photos, en feuilles de papier colorées posées en couches, avec leur grain et une fine tranche de papier kraft. Sur la carte ouverte, l'eau tombe, la mer scintille, la vapeur monte des bains et les bêtes vivent : touloulous, écrevisses, iguane, baleine, pic de Guadeloupe.",
            "image": "Screenshots/gif_papier_decoupe.gif",
            "image_alt": (
                "Animation : le carnet Sanblé et ses douze cartes, puis "
                "les cartes ouvertes l'une après l'autre. « fanm » (femme) "
                "montre l'îlet du Gosier et son phare, « solèy » (soleil) "
                "la baie des Saintes, « osi » (itou) la forêt de Matouba "
                "et son carbet, « a-y » (son, sa, ses) les falaises de la "
                "Grande Vigie, « men » (main) les Bains Jaunes, « moun » "
                "(personne) Petite-Terre et son iguane, « gadé » (garder) "
                "la Cascade aux Écrevisses et « nou » (nous) les douches "
                "de Sofaïa, chacun en papier découpé."
            ),
        },
    ],
    "23.4.0": [
        {
            "emoji": "❓",
            "title": "Un « ? » pour revoir la visite guidée",
            "description": "Un « ? » en haut à gauche de l'écran ouvre à tout moment le menu de la visite guidée : les onglets et les réglages, le clavier en trois gestes, les cartes, ou l'échange d'une carte. La visite de l'application finit en le montrant.",
            "image": "Screenshots/nouveaute_23.4.0_bouton_aide.png",
            "image_alt": "L'accueil de l'application avec la dernière bulle de la visite, « Revoir la visite », qui éclaire le « ? » en haut à gauche du bandeau bleu.",
        },
    ],
    "23.3.3": [
        {
            "emoji": "🤝",
            "title": "Donner une carte, étape par étape",
            "description": "La visite des cartes prend le temps d'expliquer l'échange d'une carte entre deux téléphones : une petite animation montre les deux écrans côte à côte, et quatre temps numérotés disent qui touche quoi. Elle explique aussi comment recevoir une carte et à quoi sert l'appareil photo, qui lit seulement le code, sans internet.",
            "image": "Screenshots/gif_visite_guidee.gif",
            "image_alt": (
                "Animation : la visite guidée, lancée depuis la ligne "
                "« Visite guidée » de l'accueil. Une bulle présente "
                "tour à tour Dékolaj, les réglages du clavier, Jé, la "
                "bannière Sanblé, le Dictionnaire, Kréyòl an mwen et "
                "le clavier en trois gestes. Puis le carnet Sanblé "
                "s'ouvre, la carte « soup » se présente zone par zone "
                "(le paysage, le mot, son sens, ses compteurs, son "
                "numéro), puis les boutons Partager et Céder. Une "
                "animation montre deux téléphones qui s'échangent une "
                "carte par leurs codes, et la visite finit sur "
                "Recevoir et l'appareil photo."
            ),
        },
    ],
    "23.3.2": [
        {
            "emoji": "📖",
            "title": "Un guide d'utilisation complet",
            "description": "Le « Guide d'utilisation », au pied de l'accueil, explique maintenant toute l'application avec des mots simples : les trois gestes du clavier, les réglages et les aides à l'écriture, la recherche dans le Dictionnaire, les six jeux, les cartes de Sanblé, la révision Sonjé, et comment partager, céder ou recevoir une carte.",
            "image": "Screenshots/nouveaute_23.3.2_guide.png",
            "image_alt": "Le guide d'utilisation ouvert sur deux sections : « Revoir ses cartes avec Sonjé », avec les boutons « Retourner la carte », « Je savais » et « Pas su », puis « Partager, céder, recevoir une carte ».",
        },
    ],
    "23.3.1": [
        {
            "emoji": "🧭",
            "title": "Revoir la visite guidée, chapitre par chapitre",
            "description": "La ligne « Visite guidée », au pied de l'accueil, propose quatre chapitres : les onglets et les réglages, le clavier en trois gestes, les cartes, partager et échanger une carte. Chacun s'ouvre directement à la bonne étape. Dans Sanblé, un bouton « ? » lance la visite des cartes à tout moment.",
            "image": "Screenshots/nouveaute_23.3.1_revoir_visite.png",
            "image_alt": "L'accueil de l'application, avec la fenêtre « Visite guidée » et ses quatre chapitres : « Les onglets et les réglages », « Le clavier en trois gestes », « Les cartes », « Partager et échanger une carte ».",
        },
    ],
    "23.3.0": [
        {
            "emoji": "🧭",
            "title": "Une visite guidée de l'application",
            "description": "À la première ouverture de l'accueil, une bulle présente chaque onglet, la ligne « Réglages du clavier », le carnet Sanblé et les trois gestes du clavier. On avance d'un toucher, on la passe quand on veut, et la ligne « Visite guidée », au pied de l'accueil, la relance.",
            "image": "Screenshots/nouveaute_23.3.0_visite_application.png",
            "image_alt": "L'écran assombri, l'onglet Jé entouré d'un halo jaune, et une bulle « 3 / 7 · Jé, les jeux » avec les boutons « Passer » et « Suivant ».",
        },
        {
            "emoji": "🃏",
            "title": "Une visite guidée des cartes",
            "description": "À la première ouverture de Sanblé, une carte s'ouvre et se présente zone par zone : le paysage, le mot, son sens, ses compteurs, son numéro. Puis les boutons Partager, Céder et Recevoir, avec le déroulé de l'échange de la main à la main.",
            "image": "Screenshots/nouveaute_23.3.0_visite_carnet.png",
            "image_alt": "La carte « soup » ouverte, sa plaque et le chiffre 4 du coin entourés d'un halo jaune, et une bulle « 3 / 9 · Le mot » : « Gravé sur sa plaque. Le chiffre en haut à gauche donne son nombre de lettres. »",
        },
    ],
    "23.2.2": [
        {
            "emoji": "🌙",
            "title": "Des lucioles dans la nuit des forêts",
            "description": "Le soir et la nuit, dans les treize lieux de forêt, des lucioles volent lentement au-dessus des arbres, et leur lumière s'allume puis s'éteint, chacune à son rythme. Elles volent aussi sous la pluie de l'hivernage.",
            "image": "Screenshots/nouveaute_23.2.2_lucioles.png",
            "image_alt": "La carte rare « konésans » ouverte, le soir à La Soufrière sous la pluie : des lucioles vert-jaune au-dessus de la forêt. Dessous, la glose « connaissance » et une phrase du corpus.",
        },
    ],
    "23.2.1": [
        {
            "emoji": "⚙️",
            "title": "Les réglages du clavier en un geste",
            "description": "Une ligne « Réglages du clavier » sur l'accueil, juste au-dessus de « Clavier installé », mène au son et à la vibration des touches, au thème et aux suggestions, sans passer par l'engrenage du bandeau.",
            "image": "Screenshots/nouveaute_23.2.1_reglages_accueil.png",
            "image_alt": "L'accueil de l'application : la ligne « Réglages du clavier », avec l'engrenage bleu et le sous-titre « Son et vibration des touches, thème, suggestions », au-dessus de la ligne « Clavier installé ».",
        },
    ],
    "23.2.0": [
        {
            "emoji": "✨",
            "title": "Le ciel des cartes vit",
            "description": "Sur une carte ouverte de nuit, les étoiles scintillent, chacune à son rythme, et glissent avec le ciel quand on penche le téléphone. La pluie de l'hivernage tombe aussi sur les cartes gagnées à la Toussaint ou pendant les Chanté Nwèl, devant les bougies et les guirlandes.",
            "image": "Screenshots/nouveaute_23.2.0_etoiles.png",
            "image_alt": "La carte très rare « balkon » ouverte, de nuit à la Pointe de la Grande Vigie : un ciel étoilé et un croissant de lune, le sceau « Appris ». Dessous, la glose « balcon, balcuni » et une phrase d'Alain Rutil.",
        },
        {
            "emoji": "🪦",
            "title": "Le cimetière de Morne-à-l'Eau redessiné",
            "description": "Le cimetière ressemble enfin au vrai : le morne couvert de gradins de caveaux blancs carrelés de damier noir et blanc, chacun avec son pignon et sa croix, une dalle en damier au premier plan, et des bougies qui s'allument le soir.",
            "image": "Screenshots/nouveaute_23.2.0_morne_a_l_eau.png",
            "image_alt": "La carte « lanmou » ouverte : le cimetière de Morne-à-l'Eau dans la lumière de l'après-midi, des rangées de caveaux à damier noir et blanc qui montent le morne, une dalle en damier devant. Dessous, la glose « amour » et une phrase de Jobi Bernabé.",
        },
    ],
    "23.1.0": [
        {
            "emoji": "🗺️",
            "title": "Trente lieux de Guadeloupe dans vos cartes",
            "description": (
                "Chaque carte du carnet s'ouvre sur un lieu de Guadeloupe : "
                "la Soufrière dans ses nuages, la Porte d'Enfer, la stèle de "
                "Delgrès à Matouba, la statue de Vélo place de la Victoire, "
                "le Mémorial ACTe et vingt-cinq autres. Un mot montre "
                "toujours le même lieu, à l'heure de sa rareté : le matin "
                "pour une carte commune, la nuit pour une très rare. "
                "L'album des paysages compte cent vingt cases."
            ),
            "image": "Screenshots/nouveaute_23.1.0_lieux.png",
            "image_alt": (
                "La grille du carnet Sanblé, six cartes : « jalou » de nuit "
                "aux Chutes du Carbet, « chofè » à l'îlet du Gosier, « liv » "
                "devant la stèle de Delgrès à Matouba, « kréyol » au pied de "
                "la Soufrière, « krab » à la Porte d'Enfer et « lanmè » à "
                "Grande Anse."
            ),
        },
        {
            "emoji": "🦀",
            "title": "Les bêtes de Guadeloupe s'animent",
            "description": (
                "Sur la carte ouverte, la faune bouge comme elle bouge "
                "vraiment : les frégates tournent au-dessus de la mer, le "
                "colibri butine les balisiers, les touloulous filent de "
                "côté sur la plage, l'agouti "
                "traverse la route de la Traversée et la baleine à bosse "
                "souffle au large de la Grande Vigie. Le paysage glisse sur "
                "trois plans quand on penche le téléphone."
            ),
            "image": "Screenshots/nouveaute_23.1.0_faune.png",
            "image_alt": (
                "La carte « krab » ouverte : deux frégates en vol au-dessus "
                "de la Porte d'Enfer, le lagon entre les falaises, un "
                "amandier et deux touloulous rouges sur la plage. Dessous, "
                "la glose « crabe » et une phrase du corpus."
            ),
        },
        {
            "emoji": "🕯️",
            "title": "Chaque carte garde son jour",
            "description": (
                "Une carte se souvient du jour où vous l'avez gagnée : les "
                "herbes sèches du carême ou les averses de l'hivernage, et "
                "cinq fêtes, les lucioles du Nouvel An, les fanions des "
                "jours gras, les flambeaux du 27 mai, les bougies de la "
                "Toussaint et les guirlandes du Chanté Nwèl."
            ),
            "image": "Screenshots/nouveaute_23.1.0_fetes.png",
            "image_alt": (
                "La grille du carnet Sanblé, six cartes gagnées des jours "
                "différents : « manman » et ses lucioles du Nouvel An, "
                "« jou » sous l'averse de l'hivernage, « mitan » sous les "
                "guirlandes du Chanté Nwèl, « parasòl » sous les fanions du "
                "Carnaval, « pyé » entre les flambeaux du 27 mai, « ègzisté » "
                "et les bougies de la Toussaint au cimetière de "
                "Morne-à-l'Eau."
            ),
        },
    ],
    "23.0.0": [
        {
            "emoji": "⌨️",
            "title": "Le clavier rattrape vos fautes de frappe",
            "description": (
                "Deux mots tapés sans espace se séparent : « pouka » propose "
                "« pou ka ». Le doigt tombé sur la touche d'à côté est "
                "reconnu (« poun » propose « moun »), deux lettres inversées "
                "ne comptent que pour une faute (« tojuou » donne « toujou »), "
                "et une faute qui commence un autre mot est corrigée quand "
                "même."
            ),
            "image": "Screenshots/nouveaute_23.0.0_mots_colles.png",
            "image_alt": (
                "Dans le champ de recherche du Dictionnaire, « Pouka » est "
                "tapé. La barre de suggestions propose en vert « Pou ka », "
                "« Pousa » et « Pouki », au-dessus du clavier kréyòl."
            ),
        },
        {
            "emoji": "⏱️",
            "title": "Les accents s'ouvrent en 0,3 seconde",
            "description": (
                "Il suffit de rester appuyé un tiers de seconde pour voir "
                "« à » sous « a » ou « ò » sous « o ». Le délai se règle dans "
                "Réglages du clavier › Appui long : court, moyen, long ou "
                "très long, pour qui relâche la touche plus lentement."
            ),
            "image": "Screenshots/nouveaute_23.0.0_appui_long.png",
            "image_alt": (
                "La carte « Appui long » des Réglages du clavier : quatre "
                "choix, Court (0,3 s) coché, Moyen (0,5 s), Long (0,8 s) et "
                "Très long (1,2 s)."
            ),
        },
        {
            "emoji": "🔵",
            "title": "Les propositions en français, si vous les voulez",
            "description": (
                "Un interrupteur dans Réglages du clavier › Suggestions : "
                "sans la rangée bleue des mots français, le clavier perd une "
                "rangée et laisse plus de place à l'écran. Les propositions "
                "restent activées par défaut."
            ),
            "image": "Screenshots/nouveaute_23.0.0_propositions_francais.png",
            "image_alt": (
                "La carte « Suggestions » des Réglages du clavier, avec "
                "l'interrupteur « Propositions en français » allumé et "
                "l'explication de ce qu'il change."
            ),
        },
        {
            "emoji": "🔤",
            "title": "Le correcteur se propose dès l'accueil",
            "description": (
                "Tant que le correcteur kréyòl n'est pas choisi, une carte "
                "« Fini le trait rouge sous vos mots » ouvre directement le "
                "bon écran d'Android, et prévient de l'avertissement qu'il "
                "affiche."
            ),
            "image": "Screenshots/nouveaute_23.0.0_correcteur_accueil.png",
            "image_alt": (
                "Sur l'accueil Dékolaj, la carte « Fini le trait rouge sous "
                "vos mots » avec les boutons « Activer » et « Plus tard »."
            ),
        },
        {
            "emoji": "📔",
            "title": "Le carnet Sanblé devient un album",
            "description": (
                "La rareté de vos cartes s'écrit en toutes lettres en tête "
                "du carnet, chaque palier a son ciel (matin, après-midi, "
                "soir, nuit étoilée), et un cachet « APPRIS » se pose sur "
                "les cartes qui ont passé toutes leurs révisions."
            ),
            "image": "Screenshots/nouveaute_23.0.0_carnet_album.png",
            "image_alt": (
                "Le carnet Sanblé : « 9 mots », « 1 très rare, 2 rares, 2 peu "
                "communs, 4 communs ». Les cartes kaz, lanmè, mèsi (avec un "
                "cachet rouge), katchimen, fenfon sous un ciel du soir et zèl "
                "sous une nuit étoilée."
            ),
        },
        {
            "emoji": "🧩",
            "title": "Des séries à compléter",
            "description": (
                "« Séries » ouvre les pages de l'album : une carte de "
                "chacun des six jeux à réunir. La fin de partie vous dit "
                "quand une série est complète, et le carnet fête ses étapes : "
                "la 10ᵉ carte, la 25ᵉ, la 50ᵉ…"
            ),
            "image": "Screenshots/nouveaute_23.0.0_series.png",
            "image_alt": (
                "La série « Les six jeux », marquée « Complète » : lanmè, "
                "katchimen, fenfon, mèsi, granbwa et kawo, une carte par jeu."
            ),
        },
        {
            "emoji": "🤝",
            "title": "Partager ou céder une carte",
            "description": (
                "Sous une carte ouverte, « Partager » l'envoie en image avec "
                "le lien du clavier. « Céder » la donne à quelqu'un, de "
                "téléphone à téléphone, par deux codes QR : elle quitte votre "
                "carnet et arrive dans le sien. Rien ne passe par Internet."
            ),
            "image": "Screenshots/nouveaute_23.0.0_partager_ceder.png",
            "image_alt": (
                "La carte fenfon ouverte, « abime, abysse », marquée « Rare · "
                "2030ᵉ » et « Gagné à Mo an Karénaj », avec les boutons "
                "« Partager » et « Céder » dessous."
            ),
        },
        {
            "emoji": "📱",
            "title": "Klavyé Kréyòl sur tablette",
            "description": (
                "Sur une tablette couchée, les onglets passent dans une "
                "colonne à gauche, les jeux à grille et le Dictionnaire "
                "s'affichent en deux colonnes, et le clavier peut se scinder "
                "entre les deux bords. Avec un clavier Bluetooth, seule la "
                "barre de suggestions reste à l'écran."
            ),
            "image": "Screenshots/nouveaute_23.0.0_tablette.png",
            "image_alt": (
                "Mokwaré sur une tablette couchée : les onglets à gauche, la "
                "grille de mots croisés à gauche de l'écran, les définitions "
                "horizontales et verticales à droite, le pavé de lettres "
                "épinglé en bas."
            ),
        },
    ],
    "22.5.1": [
        {
            "emoji": "✍️",
            "title": "Sonjé dit comment faire avancer une carte sans question",
            "description": (
                "En fin de séance, sous les mots à revoir, le bilan propose "
                "de les écrire au clavier d'ici la prochaine révision : un "
                "mot du carnet écrit au clavier avance tout seul, sans "
                "question. Jusqu'ici, on ne l'apprenait qu'une fois que "
                "c'était arrivé."
            ),
            "image": "Screenshots/nouveaute_22.5.1_bilan_sonje.png",
            "image_alt": (
                "Le bilan de la révision Sonjé : « Session terminée », "
                "« 4 sur 6 retrouvés », « À revoir demain : lanm, souvan ». "
                "En vert dessous : « Écrivez « lanm » ou « souvan » au "
                "clavier d'ici la prochaine révision : chaque carte écrite "
                "avancera toute seule, sans question. » Le bouton Fermer "
                "est en bas."
            ),
        },
    ],
    "22.5.0": [
        {
            "emoji": "🏠",
            "title": "L'application s'ouvre sur votre journée",
            "description": (
                "Le premier onglet s'appelle désormais « Dékolaj ». Une fois "
                "le clavier installé, il montre d'un coup d'œil les cartes à "
                "revoir, le mot du jour, votre dernier jeu et votre "
                "progression. « Réviser maintenant » lance Sonjé tout de "
                "suite, le mot du jour s'ouvre dans le Dictionnaire, et "
                "« Rejouer à… » relance votre dernier jeu. La configuration "
                "du clavier se replie sous une seule ligne."
            ),
            "image": "Screenshots/nouveaute_22.5.0_dekolaj.png",
            "image_alt": (
                "L'onglet Dékolaj le mercredi 30 septembre. Une carte violette "
                "annonce « 5 cartes à revoir » avec le bouton « Réviser "
                "maintenant ». Le mot du jour est siwvwè, en français : si. "
                "Suivent « Rejouer à Mokwaré », le niveau Pipirit avec "
                "« Encore 79 mots avant Ti moun », et la ligne « Clavier "
                "installé »."
            ),
        },
    ],
    "22.4.0": [
        {
            "emoji": "↩️",
            "title": "La touche Entrée montre ce qu'elle va faire",
            "description": (
                "Chaque application dit ce que fait la touche Entrée dans le "
                "champ où vous tapez, et le clavier le dessine sur la touche. "
                "Dans une barre de recherche (celle de Google, celle des "
                "réglages…), une loupe : la touche lance la recherche au lieu "
                "d'aller à la ligne. Ailleurs, une flèche d'envoi pour "
                "envoyer, une flèche vers la droite pour passer au champ "
                "suivant d'un formulaire, une coche pour terminer. Là où "
                "l'application veut un retour à la ligne, comme dans un SMS, "
                "la touche garde sa flèche habituelle. Ce qui est dessiné est "
                "toujours ce qui se passe, et le lecteur d'écran l'annonce "
                "(« Rechercher », « Envoyer »…). Le clavier suit aussi la "
                "page que vous remplissez : majuscule à chaque mot dans un "
                "champ de nom, aucune quand la page n'en veut pas. La page "
                "123 gagne des symboles (%, °, $, £, ±, ≠…), et dans une "
                "adresse, rester appuyé sur le point propose « .com », "
                "« .fr » et « .gp »."
            ),
            "image": "Screenshots/nouveaute_22.4.0_entree_loupe.png",
            "image_alt": (
                "La recherche des réglages du téléphone, le mot « keyboard » "
                "tapé et ses résultats affichés. En bas à droite du clavier, "
                "la touche Entrée verte porte une loupe : elle lance la "
                "recherche."
            ),
            "images_suite": [
                {
                    "image": "Screenshots/nouveaute_22.4.0_entree_coche.png",
                    "image_alt": (
                        "Le formulaire « Create contact », curseur dans le "
                        "champ du prénom. Le clavier s'ouvre en majuscules, "
                        "et la touche Entrée verte porte une coche : elle "
                        "termine la saisie."
                    ),
                },
            ],
        },
    ],
    "22.2.0": [
        {
            "emoji": "🔒",
            "title": "Rien ne quitte votre téléphone",
            "description": (
                "Le carnet, la progression et les emojis récents restent sur "
                "l'appareil : aucune sauvegarde dans le cloud, comme le dit la "
                "politique de confidentialité. Quand vous changez de "
                "téléphone, le carnet vous suit par câble ou en Wi-Fi direct, "
                "sans passer par un serveur."
            ),
        },
        {
            "emoji": "📳",
            "title": "Des cartes qui se sentent sous le doigt",
            "description": (
                "Une carte du carnet se parcourt du bout du doigt : le relief "
                "se lit en largeur comme en hauteur, et la vibration est "
                "assurée sur tous les téléphones, vibreurs simples compris. "
                "La plaque du mot porte quatre rivets qui montent avec la "
                "rareté, le mot y est gravé, et une ferronnerie orne l'angle "
                "des cartes rares."
            ),
        },
    ],
    "22.1.0": [
        {
            "emoji": "✍️",
            "title": "Les accents reviennent tout seuls",
            "description": (
                "Un mot tapé sans accent (« pale », « kreyol », « zot ») "
                "reçoit ses accents (« palé », « kréyòl », « zòt ») quand "
                "vous le validez par un espace, une ponctuation ou Entrée. "
                "Le clavier ne remplace jamais un mot par un autre : les "
                "lettres restent exactement les vôtres, seuls les accents "
                "s'ajoutent. Un retour arrière juste après rend le mot tel "
                "que vous l'aviez tapé, et un interrupteur dans les réglages "
                "le coupe."
            ),
        },
        {
            "emoji": "⏱️",
            "title": "Une frappe plus fluide",
            "description": (
                "Deux espaces de suite posent un point suivi d'un espace. "
                "Une virgule ou un point tapé juste après une suggestion se "
                "colle au mot (« bonjou, »), tandis que le point "
                "d'interrogation et le point d'exclamation gardent leur "
                "espace, comme l'écrit le corpus. Chaque aide a son "
                "interrupteur dans les réglages."
            ),
        },
        {
            "emoji": "🔢",
            "title": "Le clavier s'adapte au champ",
            "description": (
                "Un nombre, un numéro de téléphone ou une date s'ouvrent sur "
                "le pavé de chiffres. Une adresse électronique porte "
                "l'arobase et le tiret bas sur les lettres, une adresse web "
                "la barre oblique et le tiret bas. Dans ces champs comme "
                "dans un mot de passe, le clavier reste discret : ni "
                "suggestion, ni correction, ni majuscule automatique."
            ),
        },
    ],
    "22.0.2": [
        {
            "emoji": "🔡",
            "title": "« Mo an plas », des mots à caser dans une grille vide",
            "description": (
                "Sixième jeu de l'onglet « Jé », et le seul qui se joue sans "
                "connaître un mot de kréyòl : tous les mots sont donnés, il "
                "s'agit de trouver leur place d'après leur longueur et les "
                "lettres qu'ils partagent avec leurs voisins. Un mot qui "
                "contredirait une lettre déjà posée ne se pose pas. Le sens "
                "en français n'arrive qu'une fois tous les croisements d'un "
                "mot posés : c'est la récompense. Chaque grille n'a qu'une "
                "seule solution. 180 grilles, trois niveaux."
            ),
            "image": "Screenshots/nouveaute_22.0.2_mo_an_plas.png",
            "image_alt": (
                "Une partie de Mo an plas en difficulté Facile, 4 mots sur 6 "
                "posés. Pwazonné, lanm et souvan, dont tous les croisements "
                "sont posés, sont passés au vert et un bandeau orange annonce "
                "« 3 mots d'un coup ! ». Jòdijou est posé mais pas encore "
                "confirmé, et trois cases restent vides pour les mots de "
                "trois lettres. Sous la grille, les sens gagnés : pwazonné, "
                "empoisonner ; souvan, souvent ; lanm, lame, vague."
            ),
        },
        {
            "emoji": "📔",
            "title": "« Sanblé », le carnet des mots gagnés",
            "description": (
                "Chaque mot trouvé dans un jeu devient une carte : son sens "
                "en français et, quand le corpus en offre une, une phrase "
                "tirée d'un texte d'auteur guadeloupéen, avec le nom de cet "
                "auteur. Les cartes se trient par date, par ordre "
                "alphabétique ou par rareté, et se filtrent par jeu. Un mot "
                "dont le sens n'est pas connu ne devient pas une carte. Le "
                "carnet vous suit d'un téléphone à l'autre ; ce que vous "
                "tapez, lui, ne quitte pas l'appareil."
            ),
            "image": "Screenshots/nouveaute_22.0.2_sanble.png",
            "image_alt": (
                "Le carnet Sanblé : 14 mots, avec des filtres par jeu (Fraz a "
                "twou, Mo an plas) et des tris (Récent, A → Z, Rareté, "
                "Étagère). Quatre cartes illustrées sont visibles, chacune "
                "avec son mot et son sens : lanm, lame, vague ; souvan, "
                "souvent ; pwazonné, empoisonner ; bwak, surpris. Leur cadre "
                "et leur couleur changent d'une carte à l'autre."
            ),
        },
        {
            "emoji": "🔁",
            "title": "« Sonjé », les cartes reviennent au bon moment",
            "description": (
                "Les cartes du carnet reviennent à intervalles croissants, "
                "d'un jour à trois mois : une bonne réponse fait avancer la "
                "carte d'une boîte, un oubli la ramène au début. Pas plus de "
                "douze cartes par séance. Un mot que vous avez écrit au "
                "clavier depuis la dernière révision avance tout seul, sans "
                "question : le clavier fait office d'examen. Dans la boîte, "
                "un casier se déploie en éventail : on fait défiler ses "
                "cartes du doigt, et toucher l'une d'elles l'ouvre en grand."
            ),
            "image": "Screenshots/gif_boite_leitner.gif",
            "image_alt": (
                "Animation : la révision Sonjé. Une carte montre son mot "
                "seul, puis se retourne et donne son sens en français avec "
                "une phrase du corpus, sous deux boutons, « Pas su » et « Je "
                "savais ». Cinq cartes défilent : pyébwa, arbre ; solèy, "
                "soleil ; kouté, écouter ; rivyè, rivière ; chanjé, changer. "
                "À la fin, les boîtes en bois sont revenues à l'écran avec "
                "leurs cartes redistribuées et un bouton « Réviser 7 "
                "cartes »."
            ),
            "images_suite": [
                {
                    "image": "Screenshots/gif_eventail_cartes.gif",
                    "image_alt": (
                        "Animation : le casier « 1 jour » de la boîte "
                        "s'ouvre et ses huit cartes se déploient en éventail. "
                        "Elles défilent sous le doigt (kouté, pyé, rivyè, "
                        "solèy), puis la carte pyébwa s'ouvre en grand : "
                        "arbre, avec une phrase du corpus."
                    ),
                },
            ],
        },
    ],
    "20.0.0": [
        {
            "emoji": "🧩",
            "title": "« Mokwaré », une grille de mots croisés kréyòl",
            "description": (
                "Cinquième jeu de l'onglet « Jé », et le seul où l'on écrit "
                "soi-même le mot au lieu de le reconnaître. Chaque définition "
                "est le sens français d'un mot kréyòl, à poser dans la grille "
                "lettre par lettre. Le pavé reprend la disposition et la "
                "taille des touches du clavier kréyòl, pour que les doigts "
                "retombent où ils ont l'habitude, et il promeut É, È et Ò en "
                "touches directes : écrire « kréyòl » sans accent est la faute "
                "que le jeu corrige. La faute ne se voit qu'une fois le mot "
                "rempli ; un mot trouvé rappelle sa forme et son sens. "
                "180 grilles, trois niveaux de difficulté."
            ),
            "image": "Screenshots/nouveaute_20.0.0_mokware.png",
            "image_alt": (
                "Une partie de Mokwaré en difficulté Facile, 4 mots sur 6 "
                "trouvés : awa, avè, vyé et fanmi sont écrits en vert dans la "
                "grille et se croisent, les accents È et É compris. En haut, "
                "la définition du mot en cours, « colère, 6 lettres ». En bas, "
                "posé sous la grille et fixe, le pavé de saisie du jeu, dans "
                "la disposition du clavier kréyòl (azertyuiop, qsdfghjklm), "
                "avec É, È et Ò à la fin de la troisième rangée."
            ),
        }
    ],
    "18.0.0": [
        {
            "emoji": "⚡",
            "title": "Le passage aux chiffres et aux emojis ne marque plus d'arrêt",
            "description": (
                "Chaque appui sur « 123 », « ABC » ou la touche emoji "
                "reconstruisait le clavier entier, trente-quatre touches "
                "neuves d'un seul bloc : sur un téléphone d'entrée de gamme, "
                "l'écran se figeait quatre à cinq images, ce petit retard que "
                "l'on sentait sans savoir le nommer. Les deux pavés sont "
                "désormais montés une fois pour toutes et la bascule ne fait "
                "que changer lequel se voit, deux fois et demie plus vite."
            ),
            "image": "Screenshots/nouveaute_18.0.0_bascule_numerique.png",
            "image_alt": (
                "Le pavé numérique du clavier : deux rangées de chiffres et de "
                "symboles, la touche ABC en bas à gauche pour revenir aux lettres. "
                "Depuis la 18.0.0 il est monté en même temps que le pavé "
                "alphabétique, et la bascule ne fait que changer lequel s'affiche."
            ),
        }
    ],
    "17.0.0": [
        {
            "emoji": "🔳",
            "title": "La barre des propositions est creusée dans le clavier",
            "description": (
                "Elle était de plain-pied avec les touches, sans que rien ne "
                "dise qu'il s'agit d'une autre surface. Son fond passe un ton "
                "plus sombre, une ombre borde son bord haut, un liséré éclairé "
                "son bord bas, et le clavier apparaît de chaque côté pour lui "
                "faire une margelle. Les touches y regagnent leur relief, sans "
                "que le clavier prenne un point de hauteur de plus."
            ),
            "image": "Screenshots/nouveaute_17.0.0_barre_creusee.png",
            "image_alt": (
                "La barre de suggestions au-dessus des touches : son fond est plus "
                "sombre que celui du clavier, le clavier réapparaît de chaque côté "
                "pour lui faire une margelle, et les propositions kwè, vwè, travay, "
                "rété y sont posées comme au fond d'une cuvette."
            ),
        },
        {
            "emoji": "🎨",
            "title": "Le vert des propositions kréyòl se lit mieux",
            "description": (
                "Un mot proposé s'affiche à la taille d'un texte courant, qui "
                "demande un contraste de 4,5:1 : le blanc sur l'ancien vert "
                "n'en donnait que 3,41, quand le bleu du français était à "
                "4,93. La langue pour laquelle ce clavier existe avait donc la "
                "proposition la moins lisible des deux. Même teinte, un ton "
                "plus bas, pour un écart que personne ne voit."
            ),
            "image": "Screenshots/nouveaute_17.0.0_vert_propositions.png",
            "image_alt": (
                "Quatre propositions dans la barre de suggestions : la première, "
                "kwè, sur une pastille verte, les autres sur fond clair. Le vert a "
                "été assombri en 17.0.0 pour que le blanc du texte s'y lise avec le "
                "contraste d'un texte courant."
            ),
        },
    ],
    "15.0.0": [
        {
            "emoji": "😀",
            "title": "Le panneau emoji s'ouvre sur ceux que vous venez d'employer",
            "description": (
                "Il en propose près de 1 900 en neuf catégories, quand chacun "
                "en emploie une poignée : le même envoi recommençait par la "
                "même descente dans la grille. Une catégorie « Récents » ouvre "
                "maintenant le panneau, avec les trente derniers, soit "
                "exactement ce qui tient à l'écran. Une couleur de peau "
                "choisie en appui long y revient telle quelle. Ces emojis ne "
                "quittent pas le téléphone, et un bouton des réglages vide la "
                "liste."
            ),
            "image": "Screenshots/nouveaute_15.0.0_emoji_recents.png",
            "image_alt": (
                "Le panneau emoji ouvert sur la catégorie Récents, marquée par une "
                "horloge : les derniers emojis employés apparaissent en tête, du "
                "plus récent au plus ancien."
            ),
        }
    ],
    "14.0.0": [
        {
            "emoji": "👉",
            "title": "Le curseur se déplace en glissant le doigt sur la barre d'espace",
            "description": (
                "Poser un curseur entre deux lettres est le geste le plus raté "
                "de la saisie sur téléphone : la cible fait deux millimètres "
                "et le doigt en couvre dix. Le doigt part de la barre d'espace, "
                "le curseur suit lettre par lettre, avec une courte vibration "
                "à chaque caractère franchi. Le geste ne s'arrête pas au bord "
                "de la touche : il court sur toute la largeur de l'écran, de "
                "quoi traverser une phrase sans lever le doigt."
            ),
        }
    ],
    "12.1.0": [
        {
            "emoji": "🔄",
            "title": "L'application annonce elle-même ses nouvelles versions",
            "description": (
                "Elle s'en remettait au Play Store, qui ne pose aucune pastille "
                "sur l'icône quand une mise à jour attend. Le téléchargement se "
                "fait maintenant en fond et l'installation attend votre geste : "
                "rien ne barre l'écran de quelqu'un venu changer le son des "
                "touches."
            ),
        }
    ],
    "12.0.1": [
        {
            "emoji": "🏷️",
            "title": "Le jeu de phrases s'appelle « Fraz a twou »",
            "description": (
                "Il était livré sous un nom français, « Mots à Trous », alors "
                "que les trois autres jeux du clavier portent déjà un nom que "
                "la langue reconnaît. Le nom kréyòl vient d'un locuteur, pas "
                "d'une traduction faite au passage."
            ),
            "image": "Screenshots/nouveaute_11.0.0_fraz_a_twou.png",
            "image_alt": (
                "Une partie de Fraz a twou : une phrase de Max Rippon avec un mot "
                "masqué, et quatre propositions kréyòl dont une seule est celle de "
                "l'auteur."
            ),
        }
    ],
    "12.0.0": [
        {
            "emoji": "📚",
            "title": "Un onglet Dictionnaire, qui cherche dans les deux sens",
            "description": (
                "Tapez « kaz » ou tapez « maison » : la recherche répond dans "
                "les deux cas, sans vous demander de quel côté vous vous "
                "tenez. Touchez un mot et sa fiche s'ouvre, avec le sens, la "
                "prononciation, un exemple et la source. Appui long pour le "
                "copier."
            ),
            "image": "Screenshots/nouveaute_12.0.0_dictionnaire.png",
            "image_alt": (
                "À gauche, la recherche du mot français « maison » dans "
                "l'onglet Dictionnaire, qui remonte kaz, tiwèt et "
                "kalòj-a-poul. À droite, la fiche du mot kaz : prononciation, "
                "les sens « maison » et « case », un exemple d'emploi et la "
                "source Kreyolopedia."
            ),
        },
        {
            "emoji": "🎮",
            "title": "Les jeux disent enfin ce que veut dire leur mot",
            "description": (
                "Retrouver « KAPTÈ » sans savoir qu'il s'agit d'un capteur "
                "faisait travailler l'orthographe et rien d'autre. Les quatre "
                "jeux affichent maintenant la traduction, au moment où elle ne "
                "donne plus la réponse : à la fin de la partie pour Mo an "
                "Karénaj, sous chaque mot de la liste pour Mots Mêlés."
            ),
        },
        {
            "emoji": "💡",
            "title": "Le mot du jour porte sa traduction",
            "description": (
                "« difikilté », et juste en dessous « en français : "
                "difficulté ». Le classement de vos mots les plus employés "
                "fait de même. 1 145 mots kréyòl sont traduits à ce jour, "
                "depuis Kreyolopedia et le Wiktionnaire, deux sources libres "
                "citées dans l'application."
            ),
            "image": "Screenshots/nouveaute_12.0.0_mot_du_jour.png",
            "image_alt": (
                "La carte Mot du jour de l'onglet Kréyòl an mwen : le mot pyés, et "
                "juste en dessous « en français : champ, pièce »."
            ),
        },
    ],
    "11.0.0": [
        {
            "emoji": "📝",
            "title": "Un quatrième jeu : une phrase à laquelle il manque un mot",
            "description": (
                "Une vraie phrase kréyòl s'affiche, tirée du corpus littéraire "
                "du clavier, et un mot lui manque. Quatre propositions, une "
                "seule est celle qu'a écrite l'auteur : les trois autres sont "
                "des mots que le corpus atteste au même endroit, elles sonnent "
                "donc juste tant qu'on ne lit pas toute la phrase. 389 phrases, "
                "sur trois niveaux."
            ),
            "image": "Screenshots/nouveaute_11.0.0_fraz_a_twou.png",
            "image_alt": (
                "Une partie de Fraz a twou au niveau Normal : une phrase de Max "
                "Rippon avec un mot masqué, sa référence sous la phrase, et quatre "
                "propositions kréyòl dont une seule est celle de l'auteur."
            ),
        },
        {
            "emoji": "🧭",
            "title": "Les quatre jeux se rejoignent derrière un onglet « Jé »",
            "description": (
                "À sept onglets, chacun n'avait qu'un septième de la largeur et "
                "les libellés se coupaient en plein milieu d'un mot. Les jeux "
                "tiennent désormais dans une seule destination, le guide et "
                "« À propos » descendent au pied de l'onglet Démarrage, et ce "
                "qui reste respire."
            ),
            "image": "Screenshots/nouveaute_11.0.0_onglet_je.png",
            "image_alt": (
                "L'onglet Jé de l'application, actif dans la barre du haut : les "
                "quatre jeux réunis sur une même page, Mots Mêlés, Mots Mélangés, "
                "Mo an Karénaj et Fraz a twou, chacun avec une phrase qui dit sa "
                "règle."
            ),
        },
        {
            "emoji": "⌨️",
            "title": "Un bouton pour revenir au clavier kréyòl",
            "description": (
                "Quand un autre clavier a pris la main, l'application le dit et "
                "propose de rechoisir le kréyòl en un geste, au lieu de vous "
                "renvoyer dans le tunnel d'installation alors que tout est déjà "
                "en place."
            ),
        },
    ],
    "10.14.2": [
        {
            "emoji": "🔤",
            "title": "Les lettres des touches perdent leur gras",
            "description": (
                "Elles étaient écrites en gras depuis les premières versions, "
                "au point que le clavier paraissait surchargé : à la taille où "
                "elles sont affichées, cette graisse noircissait un tiers de "
                "surface en plus et refermait les blancs du g et du m. Les "
                "lettres passent en graisse normale et respirent dans leur "
                "touche, qui reste détachée par son fond et son ombre."
            ),
            "image": "Screenshots/nouveaute_10.14.2_graisse_touches.png",
            "image_alt": (
                "Les trois rangées de lettres du clavier avant et après : "
                "en haut les lettres en gras jusqu'à la 10.14.1, en bas les "
                "mêmes lettres en graisse normale en 10.14.2."
            ),
        }
    ],
    "10.13.0": [
        {
            "emoji": "🌙",
            "title": "Le clavier passe en thème sombre",
            "description": (
                "Il restait blanc quelle que soit l'heure et quel que soit le "
                "réglage du téléphone : dans une conversation affichée en "
                "sombre, il éclairait l'écran à chaque saisie. Il suit "
                "désormais le mode sombre du système, ses touches de lettres "
                "passant du blanc à l'anthracite. Le vert, l'orange et le bleu "
                "de la charte, eux, ne changent pas."
            ),
            "image": "Screenshots/nouveaute_10.13.0_theme_sombre.png",
            "image_alt": (
                "Le clavier en thème sombre : les touches de lettres passées à "
                "l'anthracite, tandis que le vert des touches de mode, l'orange de "
                "la ponctuation et le bleu de la barre d'espace restent ceux du "
                "thème clair."
            ),
        },
        {
            "emoji": "🎚️",
            "title": "Trois positions pour l'apparence du clavier",
            "description": (
                "Les réglages du clavier accueillent une carte « Apparence » : "
                "« Comme le téléphone », « Toujours clair » ou « Toujours "
                "sombre ». Les deux dernières existent parce que sur plusieurs "
                "surcouches, le réglage jour/nuit du téléphone ne descend pas "
                "jusqu'aux claviers tiers. Le choix s'applique dès le retour "
                "dans un champ de saisie."
            ),
            "image": "Screenshots/nouveaute_10.13.0_apparence.png",
            "image_alt": (
                "La carte « Apparence » des réglages du clavier : trois positions à "
                "cocher, « Comme le téléphone », « Toujours clair » et « Toujours "
                "sombre »."
            ),
        },
    ],
    "10.12.5": [
        {
            "emoji": "😀",
            "title": "La touche emoji réapparaît",
            "description": (
                "Elle affichait « … » à la place du visage souriant : agrandi "
                "avec les lettres, l'emoji réclamait plus de place que sa "
                "touche n'en offrait, et Android le remplaçait alors par des "
                "points de suspension. La taille des caractères tient "
                "désormais compte de la largeur des touches autant que de leur "
                "hauteur, y compris sur les téléphones à écran étroit."
            ),
        },
        {
            "emoji": "💬",
            "title": "Les mots proposés bien au milieu de leur puce",
            "description": (
                "Le mot suggéré paraissait posé trop bas dans sa pastille "
                "colorée : la ligne réservait au-dessus de lui la place "
                "d'accents que le français n'écrit jamais. Il retrouve le "
                "milieu de sa puce, et les lettres celui de leurs touches."
            ),
        },
    ],
    "10.12.4": [
        {
            "emoji": "🔎",
            "title": "Les mots proposés se lisent d'un coup d'œil",
            "description": (
                "Le texte des propositions était le plus petit du clavier, "
                "plus petit encore que les lettres des touches, alors que "
                "c'est précisément ce qu'on lit pour décider d'accepter un "
                "mot. Il grandit d'un quart et atteint la taille des lettres, "
                "sans que la pastille change de taille ni que les trois "
                "propositions cessent de tenir côte à côte."
            ),
        }
    ],
    "10.12.3": [
        {
            "emoji": "📐",
            "title": "La touche 123 retrouve sa place",
            "description": (
                "Elle flottait quelques pixels plus bas que ses voisines de la "
                "rangée du bas. Les touches s'alignaient sur la ligne "
                "d'écriture de leur libellé plutôt que sur leur cadre, si bien "
                "qu'un libellé écrit plus petit que les autres se retrouvait "
                "poussé vers le bas. Les neuf touches de la rangée sont de "
                "nouveau à la même hauteur."
            ),
        }
    ],
    "10.12.2": [
        {
            "emoji": "🔠",
            "title": "Des lettres à la taille de leurs touches",
            "description": (
                "Les lettres n'occupaient qu'un peu plus du tiers de la "
                "hauteur de leur touche, nettement moins que sur les autres "
                "claviers du téléphone. Elles gagnent 60 % de hauteur et "
                "remplissent maintenant leur touche, sans que le clavier "
                "prenne plus de place à l'écran et sans rien perdre en "
                "paysage, où les touches sont plus basses."
            ),
        }
    ],
    "10.12.1": [
        {
            "emoji": "⚙️",
            "title": "Les réglages du clavier ont leur propre écran",
            "description": (
                "Ils étaient arrivés dans une carte de l'onglet À Propos, une "
                "page de présentation où personne ne cherche un interrupteur. "
                "Un engrenage en haut à droite de l'application ouvre "
                "maintenant un écran « Réglages du clavier », comme partout "
                "ailleurs sur Android."
            ),
            "image": "Screenshots/nouveaute_10.12.1_reglages_ecran.png",
            "image_alt": (
                "L'écran « Réglages du clavier », ouvert depuis l'engrenage de "
                "l'application, avec sa propre barre de titre bleue et sa flèche de "
                "retour."
            ),
        },
        {
            "emoji": "🏷️",
            "title": "Les noms des onglets sont de nouveau lisibles",
            "description": (
                "La barre du haut n'identifiait ses sept destinations que par "
                "des emojis : les noms existaient, mais ils étaient rognés hors "
                "de la vue. On relit Démarrage, Kréyòl an mwen, Mots Mêlés, "
                "Mots Mélangés, Mo an Karénaj, Guide et À Propos sous chaque "
                "icône."
            ),
        },
    ],
    "10.11.7": [
        {
            "emoji": "🔔",
            "title": "Vibration et son repartent sur Samsung",
            "description": (
                "Sur One UI, le réglage « Vibration au toucher » ne gouverne "
                "que le clavier Samsung : depuis la 10.11.5, le clavier kréyòl "
                "restait donc muet, sans aucun moyen de le rallumer. Il reprend "
                "la main sur son retour de frappe, comme le font Gboard et "
                "SwiftKey."
            ),
        },
        {
            "emoji": "🎚️",
            "title": "Deux interrupteurs pour la vibration et le son",
            "description": (
                "Puisque le clavier ne suit plus le téléphone, il offre "
                "lui-même de quoi le faire taire : « Vibration à la frappe » et "
                "« Son de frappe », actifs par défaut, dans les réglages du "
                "clavier. Le choix s'applique dès le retour dans un champ de "
                "saisie."
            ),
            "image": "Screenshots/nouveaute_10.11.7_vibration_son.png",
            "image_alt": (
                "La carte « Retour de frappe » des réglages du clavier : deux "
                "interrupteurs, « Vibration à la frappe » et « Son de frappe », "
                "tous deux actifs."
            ),
        },
    ],
    "10.11.6": [
        {
            "emoji": "📳",
            "title": "La frappe se sent et s'entend partout",
            "description": (
                "Les touches vibraient, mais ni les propositions ni les emojis, "
                "et la barre d'espace ne faisait aucun bruit. Tout ce qui écrit "
                "du texte donne maintenant les deux retours, avec les vrais "
                "sons de clavier d'Android : un pour les lettres, un pour "
                "l'espace, un pour la suppression, un pour l'entrée."
            ),
        }
    ],
    "10.11.4": [
        {
            "emoji": "✍️",
            "title": "L'apostrophe retrouve une touche",
            "description": (
                "Écrire « l' », « d' » ou « qu' » demandait un appui long sur "
                "la virgule, et rien ne l'annonçait sur le clavier. Elle "
                "redevient une touche visible en troisième rangée, juste après "
                "le n, avec une cible de 5,7 mm. Elle reste aussi accessible "
                "sous la virgule."
            ),
        }
    ],
    "10.11.3": [
        {
            "emoji": "⌨️",
            "title": "Les lettres les plus tapées ont des touches plus larges",
            "description": (
                "La rangée du haut portait onze touches quand les autres en ont "
                "dix : les lettres les plus fréquentes du créole avaient les "
                "cibles les plus étroites. La touche ò la quitte, et a, o, i, "
                "t, u, p gagnent chacune un tiers de millimètre. ò reste en "
                "appui long sur o."
            ),
        }
    ],
    "10.11.2": [
        {
            "emoji": "♿",
            "title": "Les propositions ne se touchent plus",
            "description": (
                "Les deux rangées de suggestions n'étaient séparées que de 0,58 "
                "mm : un appui un demi-millimètre trop bas validait le mot "
                "français à la place du mot kréyòl visé. L'espace vide autour "
                "de chaque puce passe à 1,85 mm, pris sur leur hauteur, donc le "
                "clavier n'occupe pas un pixel de plus."
            ),
        },
        {
            "emoji": "📄",
            "title": "Une fiche pour les ergothérapeutes",
            "description": (
                "Le site accueille une fiche destinée aux professionnels qui "
                "accompagnent des personnes gênées dans le geste de la main : "
                "ce que le clavier fait gagner en nombre d'appuis, ce qu'il ne "
                "fait pas, ses limites connues, et un protocole pour compter "
                "les appuis en séance."
            ),
        },
    ],
    "10.11.1": [
        {
            "emoji": "📐",
            "title": "Le clavier ne prend plus tout l'écran en paysage",
            "description": (
                "Écran couché, il occupait 87 % de la hauteur et ne laissait "
                "voir que la moitié du champ de saisie, et sa rangée du bas "
                "était coupée en deux. Touches plus basses, marges resserrées "
                "et suggestions sur une seule rangée le ramènent à 58 %. Le "
                "portrait ne bouge pas d'un pixel."
            ),
        }
    ],
    "10.9.3": [
        {
            "emoji": "⇧",
            "title": "La touche majuscule montre où elle en est",
            "description": (
                "Ses trois états, minuscules, majuscule pour une lettre et "
                "verrouillage, étaient prévus mais ne se voyaient pas : elle "
                "restait blanche dans les trois cas. Son fond suit désormais "
                "l'état, et ses icônes ont été refaites autour d'une silhouette "
                "unique."
            ),
        }
    ],
    "10.9.2": [
        {
            "emoji": "🔖",
            "title": "Vos partages se retrouvent entre eux",
            "description": (
                "Les messages envoyés depuis l'application partaient chacun de "
                "leur côté. Ils se terminent tous maintenant par "
                "#KlavyéKréyòl : la carte de niveau, la carte d'activation, le "
                "partage de l'application et la puce du clavier. De quoi voir "
                "qui d'autre écrit en kréyòl."
            ),
        }
    ],
    "10.9.1": [
        {
            "emoji": "⚡",
            "title": "La frappe ne marque plus de temps",
            "description": (
                "Chaque mot validé faisait réenregistrer tout le dictionnaire "
                "avant de rendre la main au clavier, jusqu'à une demi-seconde "
                "sur un simple espace. L'enregistrement se fait désormais en "
                "coulisse : rien n'est perdu, et l'écriture reste fluide d'un "
                "bout à l'autre de la phrase."
            ),
        },
        {
            "emoji": "🔔",
            "title": "Le signal de niveau ne se perd plus en route",
            "description": (
                "La pastille de l'onglet « Kréyòl an mwen » n'apparaissait "
                "qu'en rouvrant complètement l'application : un palier franchi "
                "pendant qu'elle attendait en arrière-plan passait inaperçu. "
                "Elle s'affiche maintenant dès le retour, et la pastille de "
                "l'icône s'éteint une fois la progression consultée."
            ),
        },
    ],
    "10.9.0": [
        {
            "emoji": "📤",
            "title": "Votre carte de niveau se partage quand vous voulez",
            "description": (
                "Elle n'était proposée qu'une fois, au moment des "
                "félicitations : répondre « Plus tard » la faisait perdre "
                "pour de bon. Un bouton posé en permanence dans l'onglet "
                "« Kréyòl an mwen » la reconstruit à la demande, autant de "
                "fois que vous le souhaitez."
            ),
        }
    ],
    "10.8.0": [
        {
            "emoji": "🌱",
            "title": "Vos passages de niveau se signalent enfin",
            "description": (
                "Franchir un palier de vocabulaire ne se voyait qu'en "
                "ouvrant vos statistiques. Une pastille se pose désormais "
                "sur l'icône de l'application, sans son ni bandeau : rien ne "
                "vient vous déranger pendant que vous écrivez, et vous la "
                "découvrez en revenant à votre écran d'accueil."
            ),
        }
    ],
    "10.6.0": [
        {
            "emoji": "🔒",
            "title": "Le clavier ne retient aucun de vos mots",
            "description": (
                "La 10.5.0 apprenait les mots absents des textes créoles pour "
                "les proposer ensuite. Cette fonction est retirée : un clavier "
                "qui conserve ce qu'on écrit n'est pas ce qu'on attend d'un "
                "clavier. Ce qui avait été enregistré est effacé au premier "
                "démarrage."
            ),
        }
    ],
    "10.4.1": [
        {
            "emoji": "✅",
            "title": "Vos mots kréyòl ne sont plus soulignés en rouge",
            "description": (
                "Le correcteur orthographique kréyòl existait mais n'était "
                "jamais sollicité par Android : tous vos mots créoles "
                "passaient donc pour des fautes. Il fonctionne désormais, à "
                "sélectionner une fois dans Réglages › Système › Clavier › "
                "Correcteur orthographique."
            ),
        }
    ],
    "10.4.0": [
        {
            "emoji": "🎯",
            "title": "Les suggestions suivent enfin le curseur",
            "description": (
                "Revenir corriger un mot déjà écrit, effacer l'espace qui le "
                "suit ou taper en plein milieu ne donnait plus aucune "
                "suggestion. C'est corrigé : le clavier sait de nouveau où "
                "vous en êtes dans votre texte."
            ),
        },
        {
            "emoji": "📊",
            "title": "Le clavier apprend votre vocabulaire",
            "description": (
                "Les mots que vous employez vraiment remontent dans les "
                "suggestions, même s'ils sont moins courants dans la "
                "littérature créole. Tout reste sur votre téléphone."
            ),
        },
        {
            "emoji": "🧠",
            "title": "Des prédictions plus justes",
            "description": (
                "Le clavier tient compte des deux derniers mots écrits au "
                "lieu d'un seul. Après « an ka », il propose kwè, vwè, "
                "travay, là où « ka » seul donnait fè, di, pran."
            ),
        },
    ],
    "10.1.0": [
        {
            "emoji": "😀",
            "title": "Tous les emojis, rangés par catégories",
            "description": (
                "Le panneau emoji ne se limite plus à une courte liste : "
                "l'ensemble des emojis est là, classé par catégories avec "
                "des onglets, et on passe de l'une à l'autre d'un glissement "
                "du doigt."
            ),
        }
    ],
    "10.3.0": [
        {
            "emoji": "🎮",
            "title": "Mo an Karénaj, le Wordle créole",
            "description": (
                "Devine un mot kréyòl de 5 lettres en 6 essais, avec un retour "
                "en couleur comme le Wordle. Un nouveau jeu de vocabulaire "
                "directement dans l'app."
            ),
        }
    ],
    "10.2.9": [
        {
            "emoji": "✨",
            "title": "Un guide pas à pas pour l'activation",
            "description": (
                "L'onglet Guide explique maintenant, captures d'écran à "
                "l'appui, comment activer et sélectionner le clavier dans "
                "les réglages Android."
            ),
        }
    ],
    "10.2.8": [
        {
            "emoji": "🌐",
            "title": "Un repère pour changer de clavier",
            "description": (
                "Une petite icône apparaît dans la barre d'espace pour "
                "retrouver facilement l'appui long qui ouvre le sélecteur "
                "de clavier."
            ),
        }
    ],
    "10.2.3": [
        {
            "emoji": "🎉",
            "title": "Une carte à partager après l'activation",
            "description": (
                "Une fois le clavier activé, une carte de félicitations "
                "propose de partager la nouvelle avec un message prêt à "
                "l'emploi."
            ),
        }
    ],
    "10.2.1": [
        {
            "emoji": "📤",
            "title": "Envoyer un mot à un ami",
            "description": (
                "Une puce apparaît dans la barre de suggestions dès la "
                "première utilisation réelle du clavier, pour partager "
                "l'app en un tap."
            ),
        }
    ],
}

VERSION_RE = re.compile(r"^## \[(\d+)\.(\d+)\.(\d+)\] - (\d{4}-\d{2}-\d{2})\s*$")
SECTION_RE = re.compile(r"^### (\S+)\s+(.+?)\s*$")
BULLET_RE = re.compile(r"^- (.+)$")


def version_tuple(v: str) -> tuple[int, int, int]:
    parts = v.strip().split(".")
    return tuple(int(p) for p in parts)  # type: ignore[return-value]


def parse_changelog(text: str) -> dict[str, list[dict[str, str]]]:
    """Retourne {version: [{"emoji":..., "title":..., "bullets":[...]}]}."""
    versions: dict[str, list[dict[str, str]]] = {}
    current_version: str | None = None
    current_section: dict[str, str] | None = None

    for line in text.splitlines():
        m = VERSION_RE.match(line)
        if m:
            current_version = f"{m.group(1)}.{m.group(2)}.{m.group(3)}"
            versions[current_version] = []
            current_section = None
            continue
        if current_version is None:
            continue
        m = SECTION_RE.match(line)
        if m:
            current_section = {"emoji": m.group(1), "title": m.group(2), "bullets": []}
            versions[current_version].append(current_section)
            continue
        m = BULLET_RE.match(line)
        if m and current_section is not None:
            current_section["bullets"].append(m.group(1))

    return versions


def pick_description(bullets: list[str], limit: int = 220) -> str:
    for bullet in bullets:
        if bullet.startswith(DIAGNOSTIC_PREFIXES):
            continue
        text = bullet
        break
    else:
        text = bullets[0] if bullets else ""

    text = re.sub(r"\*\*(.+?)\*\*", r"\1", text)  # retire le gras markdown
    if len(text) > limit:
        text = text[:limit].rsplit(" ", 1)[0] + "…"
    return text


def build_features(
    versions: dict[str, list[dict[str, str]]],
    production_version: str,
    passees: bool = False,
) -> list[dict[str, object]]:
    """Les nouveautés d'un côté ou de l'autre de la version du Play Store.

    `passees=False` rend celles qui sont en avance sur le Store, c'est-à-dire
    ce que la page annonce en exclusivité ; `passees=True` rend tout le reste,
    de la plus récente à la plus ancienne. Le jour où le Store rattrape, la
    première liste tombe à zéro : sans la seconde, la page n'aurait plus rien
    à montrer alors que l'historique, lui, raconte toujours quelque chose.
    """
    cutoff = version_tuple(production_version)
    garder = (
        (lambda v: version_tuple(v) <= cutoff)
        if passees
        else (lambda v: version_tuple(v) > cutoff)
    )
    eligible = sorted(
        (v for v in versions if garder(v)),
        key=version_tuple,
        reverse=True,
    )

    features: list[dict[str, object]] = []
    for version in eligible:
        if version in CURATED:
            for item in CURATED[version]:
                feature = {
                    "version": version,
                    "emoji": item["emoji"],
                    "title": item["title"],
                    "description": item["description"],
                    "release_url": RELEASE_URL.format(version=SORTIE_AVEC.get(version, version)),
                    "curated": True,
                }
                # Illustration facultative : la page ne l'affiche que si la
                # clé est présente, une nouveauté sans capture reste donc
                # rendue comme avant.
                # `images_suite` : illustrations supplémentaires, affichées
                # sous la première (une entrée qui montre deux gestes).
                # `chiffres` : quelques nombres que la page fait défiler
                # de zéro quand l'entrée apparaît à l'écran.
                for cle in ("image", "image_alt", "images_suite", "chiffres"):
                    if item.get(cle):
                        feature[cle] = item[cle]
                features.append(feature)
            continue

        for section in versions[version]:
            if section["emoji"] not in FEATURE_EMOJIS:
                continue
            features.append(
                {
                    "version": version,
                    "emoji": section["emoji"],
                    "title": section["title"],
                    "description": pick_description(section["bullets"]),
                    "release_url": RELEASE_URL.format(version=SORTIE_AVEC.get(version, version)),
                    "curated": False,
                }
            )

    return features


def lire_credits() -> list[str]:
    """Les lignes d'attribution des tables de gloses, telles qu'elles y sont.

    La page les affiche à l'identique : nom, adresse et licence. CC BY-NC-SA
    demande que la mention paraisse là où la donnée se montre, et une page qui
    raconte ce que les gloses ont apporté montre bien quelque chose d'elles.
    """
    credits: list[str] = []
    for nom in TABLES_DE_GLOSES:
        fichier = ASSETS / nom
        if not fichier.exists():
            continue
        attribution = json.loads(fichier.read_text(encoding="utf-8")).get("attribution")
        if isinstance(attribution, str):
            attribution = attribution.splitlines()
        for ligne in attribution or []:
            ligne = ligne.strip()
            if ligne and ligne not in credits:
                credits.append(ligne)
    return credits


def main() -> None:
    parser = argparse.ArgumentParser(description=__doc__)
    parser.add_argument(
        "--set-production-version",
        metavar="X.Y.Z",
        help="Met à jour la version considérée comme en production sur le Play Store.",
    )
    args = parser.parse_args()

    changelog_text = CHANGELOG.read_text(encoding="utf-8")
    versions = parse_changelog(changelog_text)
    all_versions = sorted(versions, key=version_tuple, reverse=True)
    latest_version = all_versions[0] if all_versions else "0.0.0"

    if args.set_production_version:
        production_version = args.set_production_version
    elif OUTPUT.exists():
        production_version = json.loads(OUTPUT.read_text(encoding="utf-8"))["production_version"]
    else:
        production_version = latest_version

    features = build_features(versions, production_version)
    passees = build_features(versions, production_version, passees=True)

    data = {
        "production_version": production_version,
        "latest_version": latest_version,
        "as_of": datetime.now(timezone.utc).strftime("%Y-%m-%d"),
        "features": features,
        "passees": passees,
        "credits": lire_credits(),
    }

    OUTPUT.parent.mkdir(parents=True, exist_ok=True)
    OUTPUT.write_text(json.dumps(data, ensure_ascii=False, indent=2) + "\n", encoding="utf-8")
    print(
        f"{len(features)} fonctionnalité(s) au-delà de v{production_version}, "
        f"{len(passees)} déjà sur le Play Store -> {OUTPUT}"
    )


if __name__ == "__main__":
    main()
