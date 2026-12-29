#!/usr/bin/env python3
"""Écrit une page de partage par numéro du magazine : docs/feuilleter/<clé>.html.

L'aperçu d'un lien (WhatsApp, iMessage, Facebook) se lit dans le HTML renvoyé
par le serveur, qui ne reçoit jamais ce qui suit le « # ». feuilleter.html#b1-n02
montrait donc toujours la couverture du premier numéro. Chaque numéro a ici sa
propre adresse, avec sa couverture, son titre et sa description ; la page ouvre
aussitôt le lecteur, qui garde cette adresse dans la barre du navigateur.

Titres et dossiers viennent de la table NUMEROS de docs/feuilleter.html, les
descriptions des fiches de docs/magazine.html : rien n'est tenu à la main ici.

    python3 scripts/generate_share_pages.py              # écrit les pages
    python3 scripts/generate_share_pages.py --verifier   # échoue si elles ne sont plus à jour
"""
import re
import sys
from html import escape, unescape

from PIL import Image

from generate_magazine_asset import COUVERTURES, RACINE, numeros

SITE = 'https://famibelle.github.io/KreyolKeyb/'
PAGES = RACINE / 'docs' / 'feuilleter'

# Un titre réécrit à la demande de Medhi : « B1 » ne disait rien à qui reçoit le lien.
TITRES = {'b1': 'Sauver la mangrove · magazine pour parler kréyòl, n° 1'}

MODELE = '''<!DOCTYPE html>
<html lang="fr">
<head>
<meta charset="utf-8">
<meta name="viewport" content="width=device-width, initial-scale=1">
<!-- Écrit par scripts/generate_share_pages.py : ne pas modifier à la main. -->
<title>{titre}</title>
<meta name="description" content="{description}">
<link rel="icon" type="image/x-icon" href="../favicon.ico">
<meta property="og:type" content="article">
<meta property="og:site_name" content="Klavyé Kréyòl Karukera">
<meta property="og:locale" content="fr_FR">
<meta property="og:title" content="{titre}">
<meta property="og:description" content="{description}">
<meta property="og:url" content="{site}feuilleter/{cle}.html">
<meta property="og:image" content="{site}magazine/klavye-kreyol-{dossier}.jpg">
<meta property="og:image:type" content="image/jpeg">
<meta property="og:image:width" content="{largeur}">
<meta property="og:image:height" content="{hauteur}">
<meta property="og:image:alt" content="{alt}">
<meta name="twitter:card" content="summary_large_image">
<script>location.replace('../feuilleter.html#{cle}' + location.hash.replace(/^#(?=\\d+$)/, '-').replace(/^#.*/, ''));</script>
<style>body{{margin:0;padding:24px;background:#DDEAE3;color:#1C2624;font:18px/1.5 -apple-system,"Segoe UI",Arial,sans-serif;text-align:center}}img{{max-width:100%;height:auto;max-height:70vh}}</style>
</head>
<body>
<noscript>
<h1>{titre}</h1>
<p><a href="../magazine/klavye-kreyol-{dossier}.pdf"><img src="../magazine/klavye-kreyol-{dossier}-640.webp" width="640" height="906" alt="{alt}"><br>Lire le magazine en PDF</a></p>
</noscript>
</body>
</html>
'''


def fiche(html, cle):
    """La première phrase de présentation et le texte de la couverture, dans magazine.html."""
    m = re.search(rf'<section id="{re.escape(cle)}" class="numero".*?</section>', html, re.S)
    p = m and re.search(r'</h2>\s*<p>(.*?)</p>', m[0], re.S)
    alt = m and re.search(r'<img [^>]*alt="([^"]*)"', m[0])
    if not (p and alt):
        sys.exit(f'fiche introuvable dans docs/magazine.html : {cle}')
    texte = unescape(re.sub(r'<[^>]+>', '', p[1])).replace('\xa0', ' ')
    return ' '.join(texte.split()), unescape(alt[1])


def pages():
    html = (RACINE / 'docs' / 'magazine.html').read_text(encoding='utf-8')
    sortie = {}
    for n in numeros():
        description, alt = fiche(html, n['cle'])
        serie = n['numero'].split(' · ')[0]        # « n° 2 », vide pour un hors-série
        quoi = f"{n['niveau']}, {serie}" if serie else 'spécial 31 décembre'
        largeur, hauteur = Image.open(COUVERTURES / f"klavye-kreyol-{n['id']}.jpg").size
        sortie[n['cle'] + '.html'] = MODELE.format(
            titre=escape(TITRES.get(n['cle']) or f"{n['titre']} · magazine Klavyé Kréyòl {quoi}"),
            description=escape(description), alt=escape(alt), site=SITE,
            cle=n['cle'], dossier=n['id'], largeur=largeur, hauteur=hauteur)
    return sortie


def main():
    voulues = pages()
    presentes = {f.name: f.read_text(encoding='utf-8') for f in PAGES.glob('*.html')}
    if '--verifier' in sys.argv:
        ecarts = sorted(n for n in voulues.keys() | presentes.keys() if voulues.get(n) != presentes.get(n))
        if ecarts:
            sys.exit('pages de partage à refaire : ' + ', '.join(ecarts))
        print(f'{len(voulues)} pages de partage à jour')
        return
    PAGES.mkdir(exist_ok=True)
    for nom, texte in voulues.items():
        (PAGES / nom).write_text(texte, encoding='utf-8')
    # Un lien envoyé doit rester valable : une page en trop se signale, elle ne s'efface pas.
    for nom in sorted(presentes.keys() - voulues.keys()):
        print(f'  sans numéro correspondant : docs/feuilleter/{nom}')
    print(f'{len(voulues)} pages de partage -> docs/feuilleter/')


if __name__ == '__main__':
    main()
