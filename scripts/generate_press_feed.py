#!/usr/bin/env python3
"""Écrit docs/presse/flux.xml, le flux RSS 2.0 de la rubrique presse.

La source est la liste de docs/presse/index.html : un <li class="edition"> par
élément. À relancer après chaque ajout.

    python3 scripts/generate_press_feed.py              # écrit le flux
    python3 scripts/generate_press_feed.py --verifier   # échoue s'il n'est pas à jour

Un passage dans les médias n'a pas de page à lui : son <li> porte un id, et le
flux pointe vers cette ancre. Une date sans jour (« juillet 2026 ») ne donne pas
de <pubDate> : on n'invente pas le jour.
"""
import html
import re
import sys
from datetime import datetime, timedelta, timezone
from email.utils import format_datetime
from pathlib import Path
from urllib.parse import quote
from xml.sax.saxutils import escape

PRESSE = Path(__file__).resolve().parents[1] / "docs" / "presse"
FLUX = PRESSE / "flux.xml"
SITE = "https://famibelle.github.io/KreyolKeyb/presse/"
MOIS = ("janvier février mars avril mai juin juillet août septembre octobre "
        "novembre décembre").split()
GUADELOUPE = timezone(timedelta(hours=-4))


def texte(bloc):
    sans_balises = re.sub(r"<[^>]+>", "", bloc)
    return re.sub(r"\s+", " ", html.unescape(sans_balises).replace("\xa0", " ")).strip()


def champ(motif, bloc):
    trouve = re.search(motif, bloc, re.S)
    return trouve[1] if trouve else None


def date_rfc(libelle):
    m = re.search(r"(\d{1,2})(?:er)? (\S+) (\d{4})", libelle)
    if not m:
        return None
    return format_datetime(datetime(int(m[3]), MOIS.index(m[2]) + 1, int(m[1]), 8, tzinfo=GUADELOUPE))


def element(attributs, bloc):
    libelle = texte(champ(r'<span class="date">(.*?)</span>', bloc))
    titre = texte(champ(r"<h2>(.*?)</h2>", bloc))
    resume = texte(champ(r"<p>(.*?)</p>", bloc))
    page = champ(r'<a href="([\w-]+\.html)">', bloc)
    if "media" in attributs:
        ancre = champ(r'id="([^"]+)"', attributs)
        assert ancre, f"Il manque un id au passage « {titre} »"
        lien, categorie = f"{SITE}#{ancre}", libelle.split(" · ")[0]
        resume = f"{libelle}. {resume}"
    else:
        assert page, f"Pas de page pour « {titre} »"
        lien, categorie = SITE + page, "Communiqué de presse"
        source = (PRESSE / page).read_text(encoding="utf-8")
        if 'class="retro"' in source:
            resume += " Communiqué rédigé en décembre 2026 ; la date est celle du fait annoncé."
    lignes = [f"<title>{escape(titre)}</title>", f"<link>{lien}</link>",
              f'<guid isPermaLink="true">{lien}</guid>',
              f"<category>{escape(categorie)}</category>",
              f"<description>{escape(resume)}</description>"]
    date = date_rfc(libelle)
    if date:
        lignes.insert(3, f"<pubDate>{date}</pubDate>")
    image = champ(r'(?:<img src|poster)="([^"]+)"', bloc)
    if image:
        fichier = (PRESSE / image).resolve()
        chemin = quote(fichier.relative_to(PRESSE.parent).as_posix())
        genre = "png" if fichier.suffix == ".png" else "jpeg"
        lignes.append(f'<enclosure url="{SITE[:-7]}{chemin}" length="{fichier.stat().st_size}" type="image/{genre}"/>')
    return "    <item>\n" + "".join(f"      {l}\n" for l in lignes) + "    </item>\n", date


def flux():
    page = (PRESSE / "index.html").read_text(encoding="utf-8")
    elements = [element(a, b) for a, b in
                re.findall(r'<li (class="edition[^>]*)>(.*?)</li>', page, re.S)]
    assert elements, "Aucun élément trouvé dans presse/index.html"
    return f"""<?xml version="1.0" encoding="UTF-8"?>
<!-- Généré par scripts/generate_press_feed.py : ne pas modifier à la main. -->
<rss version="2.0" xmlns:atom="http://www.w3.org/2005/Atom">
  <channel>
    <title>Klavyé Kréyòl : communiqués et médias</title>
    <link>{SITE}</link>
    <atom:link href="{SITE}flux.xml" rel="self" type="application/rss+xml"/>
    <description>Les communiqués de presse et les passages dans les médias de Klavyé Kréyòl, le clavier et le magazine pour le kréyòl guadeloupéen.</description>
    <language>fr</language>
    <lastBuildDate>{next(d for _, d in elements if d)}</lastBuildDate>
{"".join(x for x, _ in elements)}  </channel>
</rss>
"""


if __name__ == "__main__":
    nouveau = flux()
    if "--verifier" in sys.argv:
        if not FLUX.exists() or FLUX.read_text(encoding="utf-8") != nouveau:
            sys.exit("presse/flux.xml n'est pas à jour : python3 scripts/generate_press_feed.py")
        print("Flux à jour.")
    else:
        FLUX.write_text(nouveau, encoding="utf-8")
        print(f"{nouveau.count('<item>')} éléments écrits dans {FLUX}")
