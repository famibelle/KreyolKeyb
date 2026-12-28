#!/usr/bin/env python3
"""Fabrique et contrôle un ou plusieurs numéros du magazine, en parallèle.

    python3 magazine/fabriquer.py a1-n01 b1-n01        # index.html, PDF, EPUB, contrôles et planches à regarder
    python3 magazine/fabriquer.py --site a1-n01        # la même chose, puis copie dans docs/magazine/ si tout passe

Contrôles : textes qui débordent, EPUB (epubcheck, images et polices de chaque page), codes à scanner lisibles,
pages différentes de la version publiée, ou, pour un numéro neuf,
pages encore identiques au numéro précédent. Il faut segno, opencv-python-headless et numpy (pip), pdftoppm et java."""
import json, re, shutil, subprocess, sys, tempfile, urllib.request, zipfile
from concurrent.futures import ThreadPoolExecutor
from pathlib import Path
import cv2, numpy as np
M = Path(__file__).resolve().parent; SITE = M.parent / 'docs/magazine'
VERSION = '5.2.1'; CACHE = Path.home() / '.cache/epubcheck'; JAR = CACHE / f'epubcheck-{VERSION}/epubcheck.jar'
def lance(*c):
    r = subprocess.run([str(x) for x in c], capture_output=True, text=True)
    return r.returncode, (r.stdout + r.stderr).strip()
def epubcheck():
    if JAR.exists(): return
    CACHE.mkdir(parents=True, exist_ok=True); z = CACHE / 'e.zip'
    with urllib.request.urlopen(f'https://github.com/w3c/epubcheck/releases/download/v{VERSION}/epubcheck-{VERSION}.zip', timeout=60) as r: z.write_bytes(r.read())
    zipfile.ZipFile(z).extractall(CACHE); z.unlink()
def rendu(pdf, vers, dpi):
    vers.mkdir(); subprocess.run(['pdftoppm', '-r', str(dpi), '-png', pdf, vers / 'p'], check=True)
    return [cv2.imread(str(f)) for f in sorted(vers.glob('*.png'))]
def codes(images):
    """Tous les codes d'une page, lus à quatre échelles comme le ferait un téléphone plus ou moins près."""
    lu = {}
    for i, im in enumerate(images, 1):
        h, l = im.shape[0] // 2, im.shape[1] // 2                                   # la page entière, puis chaque quart, comme un téléphone qui s'approche
        vues = [(im, k) for k in (1, 1.25, 1.6, 2)] + [(im[a:a + h, b:b + l], k) for a in (0, h) for b in (0, l) for k in (1.25, 1.6, 3)]
        for z, k in vues:
            v = cv2.resize(z, None, fx=k, fy=k, interpolation=cv2.INTER_CUBIC)
            ok, t, _, _ = cv2.QRCodeDetector().detectAndDecodeMulti(v)      # un feuillage chargé peut le tromper : la lecture simple complète
            for x in (*(t if ok else ()), cv2.QRCodeDetector().detectAndDecode(v)[0]):
                if x: lu.setdefault(x, i)
    return lu
def ecart(a, b):
    """La part de la page qui a changé."""
    if a.shape != b.shape: return 1
    return float((np.abs(cv2.blur(a, (3, 3)).astype(int) - cv2.blur(b, (3, 3))).max(axis=2) > 20).mean())
def numero(nom):
    d, tmp, dit, ko = M / nom, Path(tempfile.mkdtemp(prefix=f'magazine-{nom}-')), [], []
    (d / 'sortie').mkdir(exist_ok=True); info = json.loads((d / 'numero.json').read_text())
    pdf, epub = (d / f'sortie/klavye-kreyol-{nom}.{x}' for x in ('pdf', 'epub'))
    code, t = lance('python3', d / 'construire.py')
    if code: return nom, dit, ['construire.py : ' + t[-600:]], tmp
    code, t = lance('node', M / 'pdf.js', d, pdf.name)
    if code or t != 'aucun débordement': ko.append('débordement : ' + t[-900:])
    code, t = lance('python3', M / 'alleger.py', pdf)
    if code: ko.append('alléger : ' + t[-600:])
    code, t = lance('node', M / 'epub.js', d, epub, info['titre'], info['description'])
    if code: return nom, dit, ko + ['EPUB : ' + t[-600:]], tmp
    zipfile.ZipFile(epub).extractall(tmp / 'epub')
    with ThreadPoolExecutor(2) as ex:
        a, b = ex.submit(lance, 'java', '-jar', JAR, epub), ex.submit(lance, 'node', M / 'pages.js', tmp / 'epub')
        if a.result()[0] or '0 fatals / 0 errors / 0 warnings' not in a.result()[1]: ko.append('epubcheck : ' + a.result()[1][-900:])
        if b.result()[1] != 'pages complètes': ko.append('pages : ' + b.result()[1][-600:])
    im = rendu(pdf, tmp / 'pages', 110)
    voulu = info.get('pages', 16)      # un hors-série peut être plus court
    if len(im) != voulu: ko.append(f'{len(im)} pages au lieu de {voulu}')
    lu = codes(im); dit += [f'code page {p} : {c}' for c, p in lu.items()]
    voulus = (d / 'index.html').read_text().count('aria-label="Code à scanner')
    if len(lu) != voulus: ko.append(f'{len(lu)} codes lus sur {voulus}')
    serie, n = re.fullmatch(r'((?:[a-z][a-z0-9]-)?n)(\d\d)', nom).groups(); paru = SITE / pdf.name; avant = SITE / f'klavye-kreyol-{serie}{int(n)-1:02}.pdf'
    if paru.exists():
        old = rendu(paru, tmp / 'avant', 110)
        dit.append('pages différentes du site : ' + (', '.join(str(i) for i, (x, y) in enumerate(zip(im, old), 1) if ecart(x, y) > .0002) or 'aucune'))
    elif avant.exists():
        reste = [str(i) for i, (x, y) in enumerate(zip(im, rendu(avant, tmp / 'avant', 110)), 1) if ecart(x, y) < .01]
        if reste: ko.append('pages encore identiques au numéro précédent : ' + ', '.join(reste))
    # quatre planches de quatre pages, à regarder une par une
    for k in range(0, len(im), 4): cv2.imwrite(str(tmp / f'planche{k//4+1}.jpg'), np.hstack(im[k:k+4]), [cv2.IMWRITE_JPEG_QUALITY, 88])
    return nom, dit, ko, tmp
def feuilles(nom, tmp):
    """Les pages en images, pour les feuilleter sur le site (docs/feuilleter.html)."""
    vers = SITE / 'pages' / nom; vers.mkdir(parents=True, exist_ok=True)
    for i, im in enumerate(rendu(M / nom / f'sortie/klavye-kreyol-{nom}.pdf', tmp / 'feuilles', 170), 1): cv2.imwrite(str(vers / f'{i:02}.webp'), im, [cv2.IMWRITE_WEBP_QUALITY, 78])
def une_du_site(nom):
    """La couverture, en deux tailles, seulement si elle a changé."""
    j = cv2.imread(str(M / nom / f'sortie/klavye-kreyol-{nom}.jpg')); v = SITE / f'klavye-kreyol-{nom}.jpg'
    if v.exists() and ecart(j, cv2.imread(str(v))) < .0002: return
    shutil.copy(M / nom / f'sortie/klavye-kreyol-{nom}.jpg', v)
    cv2.imwrite(str(SITE / f'klavye-kreyol-{nom}-640.webp'), cv2.resize(j, (640, round(j.shape[0] * 640 / j.shape[1])), interpolation=cv2.INTER_AREA), [cv2.IMWRITE_WEBP_QUALITY, 82])
if __name__ == '__main__':
    site = '--site' in sys.argv; noms = [a for a in sys.argv[1:] if a != '--site'] or sys.exit(__doc__)
    epubcheck(); rate = False
    with ThreadPoolExecutor(2) as ex:
        for nom, dit, ko, tmp in ex.map(numero, noms):
            print(f'\n== {nom} : ' + ('À CORRIGER' if ko else 'tout passe')); print('\n'.join(['  ' + x for x in dit] + ['  ERREUR ' + x for x in ko] + [f'  planches : {tmp}/planche1.jpg à planche4.jpg']))
            rate |= bool(ko)
            if site and not ko:
                for x in ('pdf', 'epub'): shutil.copy(M / nom / f'sortie/klavye-kreyol-{nom}.{x}', SITE)
                une_du_site(nom); feuilles(nom, tmp); print('  copié dans docs/magazine/')
    # La liste que l'application affiche est écrite depuis docs/feuilleter.html :
    # une liste que seul un pas séparé tiendrait à jour vieillirait, et l'écran
    # Magazine du clavier annoncerait un numéro de moins qu'il n'en existe.
    if site and not rate:
        subprocess.run([sys.executable, str(M.parent / 'scripts' / 'generate_magazine_asset.py')], check=False)
        subprocess.run([sys.executable, str(M.parent / 'scripts' / 'generate_share_pages.py')], check=False)      # l'aperçu de chaque lien partagé
    sys.exit(rate)
