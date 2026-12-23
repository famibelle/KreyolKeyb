#!/usr/bin/env python3
"""Recadre les paysages sortis de dessiner.sh et les range dans decors/, avec une vignette pour les cartes à découper.

    python3 magazine/decors.py <dossier de dessiner.sh> [suffixe]      # suffixe « haut » : le grand format des unes"""
import sys
from pathlib import Path
from PIL import Image
src, suf = Path(sys.argv[1]), sys.argv[2] if len(sys.argv) > 2 else ''
D = Path(__file__).resolve().parent / 'decors'; D.mkdir(exist_ok=True)
for f in sorted(src.glob('*_*.jpg')):
    im = Image.open(f).convert('RGB'); im = im.crop((0, 0, im.width, round(im.height * .897)))      # le bas de la fenêtre, sous le paysage, est vide
    nom, rar = f.stem.rsplit('_', 1) if not f.stem.endswith('peu_commun') else (f.stem[:-11], 'peu_commun')
    if suf: im.save(D / f'{nom}_{suf}{"" if rar == "commun" else "_" + rar}.jpg', quality=86); continue
    im.resize((1500, round(1500 * im.height / im.width)), Image.LANCZOS).save(D / f'{nom}{"" if rar == "commun" else "_" + rar}.jpg', quality=84)
    im.resize((480, round(480 * im.height / im.width)), Image.LANCZOS).save(D / f'mini_{nom}.jpg', quality=82)
