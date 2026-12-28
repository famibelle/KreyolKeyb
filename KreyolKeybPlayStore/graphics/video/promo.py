"""La vidéo de promotion verticale : 50 s, 1080x1920, 30 i/s.

Méthode et rythme repris de la vidéo de LuxKeyb. Tous les écrans et tous les
sons viennent du code de l'application (`CapturePromoTest.kt`, voir README.md) ;
sont ajoutés ici le doigt, sa traînée, et le tracé du voyage.

    python3 promo.py <captures> <sortie.mp4>          la vidéo
    python3 promo.py <captures> <sortie.mp4> 12.5 31  des images fixes, à côté
"""
import base64, functools, io, math, os, pathlib, re, subprocess, sys, tempfile, wave
from multiprocessing import Pool

import numpy as np
from PIL import Image, ImageDraw, ImageFilter, ImageFont

V = pathlib.Path(__file__).resolve().parent
DOCS = V.parents[2] / "docs"
CAP = pathlib.Path(sys.argv[1])
SORTIE = pathlib.Path(sys.argv[2])
W, H, FPS = 1080, 1920, 30
BAS = 1640                      # en dessous, Instagram pose sa légende
# Palette de communication (docs/assets/theme.css), et elle seule.
PAPIER, ENCRE, LAGON = (245, 242, 234), (28, 38, 36), (14, 110, 118)
NB = "\u00a0"
HAUT_TITRE, FONDU = 190, 0.3


# ---------------------------------------------------------------- les outils

@functools.lru_cache(None)
def fredoka():
    """Fredoka 700, tirée de la feuille embarquée du site (woff2 -> ttf)."""
    from fontTools.ttLib import TTFont
    css = (DOCS / "assets" / "fredoka-embed.css").read_text()
    for bloc in re.findall(r"@font-face\s*{(.*?)}", css, re.S):
        if "font-weight: 700" not in bloc:
            continue
        f = TTFont(io.BytesIO(base64.b64decode(re.search(r"base64,([^)]+)\)", bloc)[1])))
        if all(ord(c) in f.getBestCmap() for c in "aéèòÉ™'"):
            f.flavor = None
            o = io.BytesIO()
            f.save(o)
            return o.getvalue()
    raise RuntimeError("Fredoka 700 introuvable")


@functools.lru_cache(None)
def police(taille):
    f = ImageFont.truetype(io.BytesIO(fredoka()), taille)
    f.set_variation_by_axes([700 if a["name"] in (b"Weight", "Weight") else a["default"] for a in f.get_variation_axes()])
    return f


@functools.lru_cache(None)
def logo(taille):
    """Le logo Potomitan sur sa pastille ronde (charte, § 2)."""
    im = Image.open(DOCS / "assets" / "potomitan-logo.png").convert("RGBA")
    m = Image.new("L", (im.width * 2, im.height * 2))
    ImageDraw.Draw(m).ellipse((4, 4, m.width - 5, m.height - 5), fill=255)
    im.putalpha(m.resize(im.size, Image.LANCZOS))
    return im.resize((taille, taille), Image.LANCZOS)


def mélange(t, a, b):
    return max(0.0, min(1.0, (t - a) / (b - a)))


def ease(t):
    t = max(0.0, min(1.0, t))
    return 1 - (1 - t) ** 3


def doux(u):
    return u * u * (3 - 2 * u)


def poser(im, c, xy, a=1.0):
    if a <= 0:
        return
    if a < 1:
        c = c.copy()
        c.putalpha(c.getchannel("A").point(lambda v: int(v * a)))
    im.alpha_composite(c, xy)


@functools.lru_cache(None)
def texte(t, taille, couleur, centre=False):
    """Des lignes déjà coupées, sur un calque de la largeur de l'image."""
    f, l = police(taille), t.split("\n")
    il = round(taille * 1.14)
    c = Image.new("RGBA", (W, il * len(l) + 30))
    d = ImageDraw.Draw(c)
    for i, x in enumerate(l):
        large = f.getlength(x)
        assert large <= 930, (x, large)
        d.text(((W - large) / 2 if centre else 80, i * il), x, font=f, fill=couleur)
    return c


def titre(im, foncé, couleur, t, début=0.0, fin=1e9, taille=80, début2=None):
    """Un titre en deux couleurs ; `début` négatif : là dès la première image."""
    y = HAUT_TITRE
    part = ease(mélange(t, fin, fin + 0.25))
    for bloc, coul, quand in ((foncé, ENCRE, début), (couleur, LAGON, début + 0.12 if début2 is None else début2)):
        c = texte(bloc, taille, coul)
        a = ease((t - quand) / 0.4)
        poser(im, c, (0, y + round(40 * (1 - a)) - round(30 * part)), a * (1 - part))
        y += c.height - 30
    return y


@functools.lru_cache(None)
def base():
    """Le papier, et la marque en haut."""
    im = Image.new("RGBA", (W, H), PAPIER)
    im.alpha_composite(logo(92), (74, 62))
    ImageDraw.Draw(im).text((184, 82), "Klavyé Kréyòl", font=police(42), fill=ENCRE)
    return im


@functools.lru_cache(4)
def cadre(taille):
    w, h = taille
    b, r, m = 14, 44, 60
    out = Image.new("RGBA", (w + 2 * (b + m), h + 2 * (b + m)))
    o = Image.new("L", out.size)
    ImageDraw.Draw(o).rounded_rectangle((m, m + 22, m + w + 2 * b, m + h + 2 * b + 22), r, fill=90)
    out.paste(ENCRE, (0, 0, *out.size), o.filter(ImageFilter.GaussianBlur(24)))
    ImageDraw.Draw(out).rounded_rectangle((m, m, m + w + 2 * b, m + h + 2 * b), r, fill=ENCRE)
    masque = Image.new("L", taille)
    ImageDraw.Draw(masque).rounded_rectangle((0, 0, w - 1, h - 1), r - b, fill=255)
    return out, masque


def téléphone(im, écran, haut, t=9, large=900):
    """L'écran dans son cadre, centré entre `haut` et le bas utile."""
    k = min((BAS - haut - 28) / écran.height, large / écran.width)
    écran = écran.convert("RGB").resize((round(écran.width * k), round(écran.height * k)), Image.LANCZOS)
    c, masque = cadre(écran.size)
    c = c.copy()
    c.paste(écran, (74, 74), masque)
    a = ease((t - 0.12) / 0.45)
    poser(im, c, ((W - c.width) // 2, haut + (BAS - haut - c.height) // 2 + round(70 * (1 - a))), a)


@functools.lru_cache(24)
def cap(nom):
    return Image.open(CAP / f"{nom}.jpg").convert("RGB")


def disque(im, x, y, r, a=1.0):
    c = Image.new("RGBA", im.size)
    d = ImageDraw.Draw(c)
    d.ellipse((x - r - 7, y - r - 7, x + r + 7, y + r + 7), outline=(255, 255, 255, round(255 * a)), width=8)
    d.ellipse((x - r, y - r, x + r, y + r), fill=(*LAGON, round(120 * a)), outline=(*LAGON, round(255 * a)), width=6)
    return Image.alpha_composite(im.convert("RGBA"), c).convert("RGB")


# ------------------------------------------------ 1 et 2. Le clavier, 12 s

DURÉE_1, DURÉE_2 = 7.0, 4.5
GESTES = [l.split("\t") for l in (CAP / "clavier/journal.txt").read_text().splitlines()]
GESTES = [(int(g[1]), int(g[2]), g[3]) for g in GESTES]
# L'instant de chaque geste. Le premier (« A ») est déjà fait à l'image 0.
INSTANTS = [-9.0, 0.0]
for _i in range(2, len(GESTES)):
    if _i == 12:
        INSTANTS.append(DURÉE_1 + 0.55)
        continue
    _g = GESTES[_i][2]
    INSTANTS.append(INSTANTS[-1] + (0.24 if _i > 12 else 0.7 if _g == "puce" else 0.46)
                    + (0.4 if _i == len(GESTES) - 1 else 0))


@functools.lru_cache(None)
def poses():
    """Où le doigt se pose : (arrivée, départ, x, y), juste sous le mot proposé."""
    p = [(-1, 0.06, *GESTES[1][:2])]
    for q, (x, y, g) in list(zip(INSTANTS, GESTES))[2:]:
        p.append((q - 0.3, q + 0.05, x, y + 52) if g == "puce" else (q - 0.05, q + 0.06, x, y))
    return p + [(INSTANTS[-1] + 0.6, 99, 900, 1230)]


def place_doigt(t):
    for (_, d0, x0, y0), (a1, _, x1, y1) in zip(poses(), poses()[1:]):
        if t <= d0:
            return x0, y0
        if t < a1:
            u = doux((t - d0) / (a1 - d0))
            dx, dy, arc = x1 - x0, y1 - y0, 0.16 * math.sin(math.pi * u) * (-1 if x1 < x0 else 1)
            return x0 + dx * u + dy * arc, y0 + dy * u - dx * arc
    return poses()[-1][2:]


@functools.lru_cache(None)
def mot_corrigé():
    """La place de « kréyòl » dans le champ : ce que l'espace vient de changer."""
    a, b = (np.asarray(cap(f"clavier/{i:02d}").convert("L").crop((0, 0, 1233, 300))).astype(int) for i in (17, 23))
    y, x = np.where(abs(a - b) > 60)
    return x.min(), x.max(), y.max()


def écran_clavier(t):
    i = max(k for k, q in enumerate(INSTANTS) if q <= t)
    im = cap(f"clavier/{i:02d}").copy()
    vie = 1 - mélange(t, INSTANTS[-1] + 0.35, INSTANTS[-1] + 0.6)
    if i == len(GESTES) - 1:
        x0, x1, y = mot_corrigé()
        u = ease(mélange(t, INSTANTS[-1] + 0.05, INSTANTS[-1] + 0.45))
        ImageDraw.Draw(im).rounded_rectangle((x0 - 32, y + 6, x0 - 32 + max(12, (x1 - x0 + 34) * u), y + 16), 5, fill=LAGON)
    if vie <= 0:
        return im
    if t < DURÉE_1:             # la traînée, dans la première scène seulement
        blanc, vif = Image.new("L", im.size), Image.new("L", im.size)
        db, dv = ImageDraw.Draw(blanc), ImageDraw.Draw(vif)
        reste = 1 - mélange(t, DURÉE_1 - 0.3, DURÉE_1)
        for k in range(120):
            u = k / 119
            (x, y), r = place_doigt(t - 0.42 * (1 - u)), 8 + 36 * u
            db.ellipse((x - r - 7, y - r - 7, x + r + 7, y + r + 7), fill=round(215 * u ** 1.3 * reste))
            dv.ellipse((x - r, y - r, x + r, y + r), fill=round(170 * u ** 1.3 * reste))
        x, y = place_doigt(t)
        for d in (db, dv):
            d.ellipse((x - 46, y - 46, x + 46, y + 46), fill=0)
        im.paste("white", (0, 0, *im.size), blanc.filter(ImageFilter.GaussianBlur(3)))
        im.paste(LAGON, (0, 0, *im.size), vif.filter(ImageFilter.GaussianBlur(2)))
    a = mélange(t, INSTANTS[i], INSTANTS[i] + 0.25)
    if a < 1:                   # l'appui : un cercle qui s'ouvre
        c = Image.new("RGBA", im.size)
        r, (X, Y) = 50 + 55 * a, poses()[i - 1][2:]
        ImageDraw.Draw(c).ellipse((X - r, Y - r, X + r, Y + r), outline=(*LAGON, round(230 * (1 - a))), width=8)
        im = Image.alpha_composite(im.convert("RGBA"), c).convert("RGB")
    return disque(im, *place_doigt(t), 50, vie)


def clavier(t):
    im = base().copy()
    titre(im, "An kréyòl nou ka palé,", "an kréyòl nou ka maké.", t, -9, 3.5)
    titre(im, "Il vous souffle", "les mots", t, 3.65, DURÉE_1 - 0.1)
    titre(im, "Tapez sans accents,", "il les remet", t, DURÉE_1 + 0.05, DURÉE_1 + DURÉE_2 - 0.25)
    téléphone(im, écran_clavier(t), 420)
    return im


# ------------------------------------------------------ 3. Le dictionnaire

MOT, FICHE = "ananas", 2.15


def dictionnaire(t):
    im = base().copy()
    bas = titre(im, f"Un mot vous échappe{NB}?", "Il le traduit", t, 0.15, 3.55)
    n = sum(t >= 0.3 + 0.2 * (i + 1) for i in range(len(MOT)))
    e = cap(f"dico/{n:02d}").crop((0, 0, 1233, 1560)).copy()
    if 1.8 <= t < FICHE + 0.1:
        e = disque(e, 620, 775, 56)
    a = ease(mélange(t, FICHE, FICHE + 0.45))
    if a > 0:
        e = Image.blend(e, Image.new("RGB", e.size), 0.5 * a)
        f = cap("dico/fiche")
        e.paste(f, (0, 1560 - round(f.height * a)))
    téléphone(im, e, bas + 20, t)
    return im


# ------------------------------------------------------------ 4. Lyannaj

TRAIT = [tuple(map(int, l.split()[1:])) for l in (CAP / "lyannaj/journal.txt").read_text().splitlines()]
LÂCHÉ = next(i for i in range(20, len(TRAIT)) if not TRAIT[i][2])


def lyannaj(t):
    im = base().copy()
    bas = titre(im, "Apprendre en jouant,", "à tout âge", t, 0.15, 3.75)
    k = round(t * FPS)
    # Le mot trouvé : on passe d'un fondu par-dessus la pluie de papier.
    def vue(i):
        return cap(f"lyannaj/{i:03d}").crop((0, 0, 1233, 1960))
    if k < LÂCHÉ:
        e = vue(k)
        x, y, pose = TRAIT[k]
        if pose:
            e = disque(e, x, y, 56)
    else:
        e = Image.blend(vue(LÂCHÉ - 1), vue(LÂCHÉ + 22), min(1, (k - LÂCHÉ + 1) / 5))
    téléphone(im, e, bas + 20, t)
    return im


# ------------------------------------------------- 5. La pochette, la carte

DÉCHIRE, SORT, CARTE = 0.85, 1.75, 2.75
RETOURNE = 24                   # l'image de `carte/` où l'on prend la suite
PENCHE = 4.35
POUCE = [tuple(map(int, l.split()[:2])) for l in (CAP / "pouce/journal.txt").read_text().splitlines()]


def écran_pochette(k):
    d, s, c, p = (round(x * FPS) for x in (DÉCHIRE, SORT, CARTE, PENCHE))
    def vue(nom):
        return cap(nom).crop((0, 20, 822, 1520))
    if k < d:
        return vue(f"sachet/{k:03d}")
    if k < s:
        i = min(56, 30 + k - d)
        e = vue(f"sachet/{i:03d}")
        # le long des pointillés
        return disque(e, 160 + 510 * (i - 30) / 26, 555, 40, 1 - mélange(k, d + 22, d + 27))
    if k < c:                   # les éclats de papier sont coupés d'un fondu
        i = min(102, 73 + k - s)
        e = vue(f"sachet/{i:03d}")
        return Image.blend(vue("sachet/056"), e, (k - s + 1) / 6) if k < s + 5 else e
    if k < p:
        e = vue(f"carte/{min(149, RETOURNE + k - c):03d}")
        return Image.blend(vue("sachet/102"), e, (k - c + 1) / 6) if k < c + 5 else e
    j = min(len(POUCE) - 1, k - p)
    x, y = POUCE[j]
    e = vue(f"pouce/{j:03d}")
    e = Image.blend(vue("carte/149"), e, (j + 1) / 8) if j < 7 else e
    return disque(e, x, y - 20, 40, 0.8)


def pochette(t):
    im = base().copy()
    bas = titre(im, "Chaque mot gagné", "devient une carte", t, 0.15, 5.95)
    téléphone(im, écran_pochette(round(t * FPS)), bas + 20, t)
    return im


# --------------------------------------------- 5 bis. La partie de cartes

PARTIE, HAUT_TABLE = 5.2, 420     # `table/rendre.js` ; le mot le plus long gagne


@functools.lru_cache(8)
def film(k):
    """Une image de la table (`film.mp4`), déposée à plat par `main`."""
    return Image.open(CAP / "table" / "film" / f"{k + 1:03d}.jpg").convert("RGB")


def partie(t):
    im = base().copy()
    rampe = np.clip(np.arange(H - HAUT_TABLE) / 50, 0, 1) * 255
    im.paste(film(min(161, round(t * FPS))), (0, HAUT_TABLE), Image.fromarray(np.repeat(rampe[:, None], W, 1).astype("uint8")))
    titre(im, "Une partie de cartes ?".replace(" ?", NB + "?"), "Le mot le plus long gagne", t, 0.15, PARTIE - 0.25, taille=72)
    return im


# ------------------------------------------------------------ 6. Le voyage

VOYAGE, HAUT_V, PIED = 7.6, 480, 1330
# (arrivée, départ, étape)
HALTES = ((0, 0.9, 1), (2.0, 2.6, 8), (3.7, 4.3, 17), (5.4, 6.0, 27), (7.0, 99, 32))
K = W / 1233


@functools.lru_cache(None)
def étapes():
    return [tuple(float(v) * K for v in l.split()[:2]) for l in (CAP / "voyage/place.txt").read_text().splitlines()]


@functools.lru_cache(None)
def route(fini):
    """La route, `fini` étapes franchies."""
    b = [Image.open(p).convert("RGB") for p in sorted((CAP / "voyage").glob(f"{fini:02d}_*.jpg"))]
    im = Image.new("RGB", (1233, sum(x.height for x in b)))
    y = 0
    for x in b:
        im.paste(x, (0, y))
        y += x.height
    im = np.asarray(im.resize((W, round(im.height * K)), Image.LANCZOS))
    return np.concatenate([im, np.repeat(im[-1:], 500, 0)])


@functools.lru_cache(None)
def panneaux():
    """La place des panneaux de bois des régions, trouvés à leur couleur."""
    bois = abs(route(32).astype(np.int16) - np.array((109, 77, 66))).sum(2) < 40
    bords = np.flatnonzero(np.diff(np.r_[0, bois.sum(1) > 120, 0].astype(int))).reshape(-1, 2)
    out = []
    for a, b in bords:
        if b - a > 20:
            x = np.flatnonzero(bois[(a + b) // 2])
            out.append((a - 8, b + 8, max(0, x.min() - 8), x.max() + 9))
    assert len(out) == 6, out
    return out


def rang(t):
    """L'étape où l'on est, fractions comprises : d'un élan entre deux haltes."""
    for (_, d, n), (a, _, m) in zip(HALTES, HALTES[1:]):
        if t <= d:
            return n
        if t < a:
            return n + (m - n) * doux((t - d) / (a - d))
    return HALTES[-1][2]


def point(r):
    e = étapes()
    i = min(len(e) - 2, int(r) - 1)
    u = r - 1 - i
    return e[i][0] + (e[i + 1][0] - e[i][0]) * u, e[i][1] + (e[i + 1][1] - e[i][1]) * u


def voyage(t):
    r = rang(t)
    x, y = point(r)
    haut = max(0, round(y) - (PIED - HAUT_V))
    n = H - HAUT_V
    # le flou du mouvement : la moyenne de ce qui défile en une demi-image
    bouge = max(0, round(point(rang(max(0, t - 1 / 60)))[1]) - (PIED - HAUT_V)) - haut
    pas = max(1, min(12, bouge // 5))
    z = np.zeros((n, W, 3), np.float32)
    lignes = np.arange(haut, haut + n)
    fait = (lignes >= y)[:, None, None]
    for q in range(pas):
        d = haut + round(bouge * q / pas)
        a, b = route(0)[d:d + n], route(32)[d:d + n]
        z += np.where(fait, b, a) if pas == 1 else np.where(((np.arange(d, d + n)) >= y)[:, None, None], b, a)
    z /= pas
    for i, (ex, ey) in enumerate(étapes(), 1):      # un jalon est fait ou ne l'est pas
        a, b = round(ey - 84 - haut), round(ey + 128 - haut)
        if pas == 1 and b > 0 and a < n:
            a, b, g = max(0, a), min(n, b), slice(max(0, round(ex - 160)), round(ex + 160))
            z[a:b, g] = route(32 if i <= r + 0.1 else 0)[haut + a:haut + b, g]
    # le compte d'une région ne monte qu'une fois le chemin passé par là
    avant = max([0] + [m for q, _, m in HALTES if t >= max(q, 0.15)])
    après = next(m for _, q, m in HALTES if t <= q)
    for (a, b, g, d), dernière in zip(panneaux(), (32, 27, 21, 15, 11, 6)):
        état = après if t >= 0.15 and r >= min(après, dernière) - 0.02 else avant
        a, b = max(0, a - haut), min(n, b + bouge - haut)
        if b > a:
            z[a:b, g:d] = sum(route(état)[haut + round(bouge * q / pas) + a:haut + round(bouge * q / pas) + b, g:d].astype(np.float32)
                              for q in range(pas)) / pas
    ciel = np.clip(np.arange(n) / 50, 0, 1)[:, None, None]
    z = z * ciel + np.array(PAPIER, np.float32) * (1 - ciel)
    im = base().copy()
    im.paste(Image.fromarray(z.clip(0, 255).astype("uint8")), (0, HAUT_V))

    # sur le côté, la route entière se remplit
    c = Image.new("RGBA", (W, H))
    d = ImageDraw.Draw(c)
    x0, x1, y0, y1 = 946, 1046, 560, 1600
    d.rounded_rectangle((x0, y0, x1, y1), 44, fill=(255, 253, 248, 240), outline=(*LAGON, 255), width=3)
    bas_r, haut_r = étapes()[0][1], étapes()[-1][1]

    def p(q):
        px, py = point(q)
        return (x0 + x1) / 2 + (px - W / 2) * 0.09, y0 + 50 + (py - haut_r) / (bas_r - haut_r) * (y1 - y0 - 100)
    d.line([p(q / 4) for q in range(4, 129)], fill=(205, 200, 188), width=8, joint="curve")
    fait = [p(q / 8) for q in range(8, int(r * 8) + 1)] + [p(r)]
    if len(fait) > 1:
        d.line(fait, fill=LAGON, width=11, joint="curve")
    for q in range(1, 33):
        px, py = p(q)
        d.ellipse((px - 8, py - 8, px + 8, py + 8), fill=LAGON if q <= r + 0.1 else (205, 200, 188), outline="white", width=2)
    px, py = p(r)
    d.ellipse((px - 18, py - 18, px + 18, py + 18), fill=LAGON, outline="white", width=5)
    # la halte : un anneau qui s'ouvre autour du jalon atteint
    for a, _, m in HALTES:
        u = mélange(t, a + 0.02, a + 0.6)
        if 0 < u < 1:
            ex, ey = étapes()[m - 1]
            ey, q = ey - haut + HAUT_V, 62 + 90 * ease(u)
            d.ellipse((ex - q, ey - q, ex + q, ey + q), outline=(*LAGON, round(255 * (1 - u))), width=10)
    poser(im, c, (0, 0), ease(t / 0.4))
    titre(im, "Le kréyòl est un voyage", "Suivez vos progrès\ndans l'application", t, 0.15, VOYAGE - 0.25, début2=1.0)
    return im


# --------------------------------------------------------- 7. Les magazines

# L'instant où chaque magazine prend la scène ; il s'ouvre sur ses pages 4 et 5.
MAGAZINES, FOCUS, OUVRE = 7.1, (1.35, 3.25, 5.15), 0.3
MAGS = (("a1-n01", "A1 Débuter", (14, 92, 112)), ("a2-n01", "A2 Avancer", (168, 22, 38)),
        ("b1-n01", "B1 Discuter", (77, 36, 72)))
LP, HP = 500, 707


@functools.lru_cache(None)
def page(chemin, l=LP, h=HP):
    return Image.open(DOCS / "magazine" / chemin).convert("RGB").resize((l, h), Image.LANCZOS).convert("RGBA")


def ombre(c, boite):
    m = Image.new("L", c.size)
    ImageDraw.Draw(m).rounded_rectangle((boite[0], boite[1] + 10, boite[2], boite[3] + 14), 8, fill=95)
    c.paste(ENCRE, (0, 0, *c.size), m.filter(ImageFilter.GaussianBlur(14)))


def pastille(nom, coul, k=1.0):
    f = police(round(44 * k))
    c = Image.new("RGBA", (round(f.getlength(nom) + 44 * k), round(72 * k)))
    d = ImageDraw.Draw(c)
    d.rounded_rectangle((0, 0, c.width - 1, c.height - 1), c.height // 2, fill=coul)
    d.text((c.width / 2, c.height / 2), nom, font=f, fill="white", anchor="mm")
    return c


def magazine(im, i, cx, l, a, tour, k):
    """Le magazine `i` : fermé à `tour` = 0, ouvert en double page à 1."""
    n, nom, coul = MAGS[i]
    h, cx = round(l * HP / LP), round(cx)
    c = Image.new("RGBA", (W * 3, H))       # de la marge : il entre et sort par les côtés
    x, y = W + cx, 1040 - h // 2
    reliure = round(x - l / 2 + l / 2 * tour)
    lt = max(2, round(l * abs(math.cos(math.pi * tour))))
    ombre(c, (reliure - (lt if tour > 0.5 else 0), y, reliure + l, y + h))
    couverture = f"klavye-kreyol-{n}.jpg"
    if tour > 0:
        c.alpha_composite(page(f"pages/{n}/05.webp"), (reliure, y))
        feuille = page(couverture if tour < 0.5 else f"pages/{n}/04.webp").resize((lt, h), Image.BILINEAR)
        c.alpha_composite(feuille, (reliure if tour < 0.5 else reliure - lt, y))
        pli = Image.new("RGBA", c.size)
        d = ImageDraw.Draw(pli)
        for q in range(25):
            for s in (reliure + q, reliure - 1 - q) if tour == 1 else (reliure + q,):
                d.line((s, y, s, y + h), fill=(0, 0, 0, 50 - 2 * q))
        c.alpha_composite(pli)
    else:
        c.alpha_composite(page(couverture, l, h), (reliure, y))
    q = pastille(nom, coul, k)
    c.alpha_composite(q, (round(x - q.width / 2), y - q.height - 30))
    poser(im, c.crop((W, 0, 2 * W, H)), (0, 0), a)


def magazines(t):
    im = base().copy()
    titre(im, "Chaque mois,", "trois magazines gratuits", t, 0.15, MAGAZINES - 0.25)
    f = doux(mélange(t, FOCUS[0], FOCUS[0] + 0.4))
    for i in (2, 1):                        # les deux autres couvertures s'effacent
        a = ease((t - 0.1 - 0.25 * i) / 0.4) * (1 - f)
        if a > 0:
            magazine(im, i, 200 + 340 * i, 316, a, 0, 1)
    for i, q in enumerate(FOCUS):
        entre = doux(mélange(t, q, q + 0.4))
        sort = doux(mélange(t, FOCUS[i + 1], FOCUS[i + 1] + 0.4)) if i < 2 else 0
        if sort == 1 or i and entre == 0:
            continue
        tour = doux(mélange(t, q + OUVRE, q + OUVRE + 0.55))
        if i:                               # il chasse le précédent vers la gauche
            magazine(im, i, W / 2 + W * (1 - entre) - W * sort, LP, 1, tour, 1.25)
        else:
            magazine(im, 0, 200 + 340 * f - W * sort, round(316 + (LP - 316) * f), ease((t - 0.1) / 0.4), tour, 1 + 0.25 * f)
    return im


# --------------------------------------------------------------- 8. La fin

PHRASES, NOM = (0.3, 0.95, 1.6), 2.4


@functools.lru_cache(None)
def calques_fin():
    badge = Image.open(CAP / "badge.png").convert("RGBA")
    badge = badge.crop(badge.getbbox())
    badge = badge.resize((600, round(badge.height * 600 / badge.width)), Image.LANCZOS)
    def bloc(t, taille, c):
        x = texte(t, taille, c, True)
        return x.crop((0, 0, W, x.height - 14))
    return [(bloc("Le kréyòl", 132, ENCRE), 4, -9),
            *((bloc(p, 104, LAGON), 0 if i < 2 else 56, PHRASES[i])
              for i, p in enumerate(("Écrivez-le.", "Apprenez-le.", "Jouez avec."))),
            (logo(210), 14, NOM), (bloc("Klavyé Kréyòl", 70, ENCRE), 0, NOM + 0.1),
            (bloc("Potomitan™", 38, ENCRE), 26, NOM + 0.1),
            (bloc(f"Gratuit sur Google{NB}Play", 56, LAGON), 20, NOM + 0.2), (badge, 0, NOM + 0.3)]


def fin(t):
    im = Image.new("RGBA", (W, H), PAPIER)
    cs = calques_fin()
    y = 130 + (BAS - 130 - sum(c.height + g for c, g, _ in cs)) // 2
    for c, g, quand in cs:
        a = ease((t - quand) / 0.4)
        poser(im, c, ((W - c.width) // 2, y + round(40 * (1 - a))), a)
        y += c.height + g
    return im


SCÈNES = [(clavier, DURÉE_1 + DURÉE_2), (dictionnaire, 3.8), (lyannaj, 4.0), (pochette, 6.2), (partie, PARTIE),
          (voyage, VOYAGE), (magazines, MAGAZINES), (fin, 4.6)]
DURÉE = sum(d for _, d in SCÈNES)


# ------------------------------------------------------------- la bande-son

def sons():
    """(instant, son, gain) : tous viennent de `carnet/Carillon.kt`."""
    C, D, L, P, T, VO, M, F = [sum(d for _, d in SCÈNES[:i]) for i in range(8)]
    out = [(C + q, "tic", 1.5) for q in INSTANTS[1:]]
    out += [(C + INSTANTS[11], "mot_trouve", 0.8), (C + INSTANTS[-1], "reussite", 1)]
    out += [(D + 0.3 + 0.2 * (i + 1), "tic", 1.5) for i in range(len(MOT))]
    out += [(D + 1.9, "tic", 1.5), (D + FICHE, "souffle", 1), (D + FICHE + 0.75, "carte_commun", 0.8)]
    out += [(L + (12 + 0 if i == 0 else 17 + 11 * i) / FPS, "tic", 1.5) for i in range(6)]
    out += [(L + LÂCHÉ / FPS, "mot_trouve", 1), (L + LÂCHÉ / FPS + 1.1, "carte_peu_commun", 0.6)]
    out += [(P + 0.1, "eventail", 0.8)]
    out += [(P + DÉCHIRE + 0.125 * i, f"dechirure_{i}", 1.3) for i in range(7)]
    out += [(P + SORT - 0.05, "rabat", 1), (P + SORT, "montee", 0.9),
            (P + CARTE + 0.45, "retournement", 1.2), (P + CARTE + 0.75, "carte_rare", 1),
            (P + PENCHE + 0.55, "souffle", 0.6), (P + PENCHE + 1.4, "souffle", 0.5)]
    out += [(T + 0.3, "retournement", 1), (T + 0.82, "rabat", 0.8), (T + 1.2, "retournement", 1), (T + 1.72, "rabat", 0.8)]
    out += [(T + 0.9 + 0.1 * i, "tic", 1.3) for i in range(3)] + [(T + 1.8 + 0.09 * i, "tic", 1.3) for i in range(7)]
    out += [(T + 2.75, "reussite", 1), (T + 4.5, "souffle", 0.8), (T + 4.7, "souffle", 0.8), (T + 5.1, "rabat", 0.7)]
    # de plus en plus gai : une note, deux, trois, le carillon, puis la série
    out += [(VO + a + (0.15 if i == 0 else 0), n, 0.95) for i, ((a, _, _), n) in enumerate(
        zip(HALTES, ("carte_commun", "mot_trouve", "fin_session", "carte_tres_rare", "serie")))]
    # un tic par étape franchie, un souffle par élan
    k, vu = 0, 1
    while k / FPS < HALTES[-1][0]:
        r = int(rang(k / FPS) + 0.02)
        if r > vu and r not in (8, 17, 27, 32):
            out.append((VO + k / FPS, "tic", 1.1))
        vu, k = max(r, vu), k + 1
    out += [(VO + d + 0.05, "souffle", 0.8) for _, d, _ in HALTES[:-1]]
    out += [(M + 0.1 + 0.25 * i, "souffle", 0.7) for i in range(3)]
    for q, n in zip(FOCUS, ("carte_commun", "carte_peu_commun", "mot_trouve")):
        out += [(M + q, "retournement", 0.8), (M + q + OUVRE + 0.05, "eventail", 1.2), (M + q + OUVRE + 0.6, n, 0.7)]
    out += [(F + q, n, 1) for q, n in zip(PHRASES, ("carte_commun", "carte_peu_commun", "carte_rare"))]
    out.append((F + NOM, "serie", 1))
    return sorted(out)


def bande_son(chemin):
    piste = np.zeros(int(44100 * DURÉE))
    for t, nom, g in sons():
        w = wave.open(str(CAP / "sons" / f"{nom}.wav"))
        a = np.frombuffer(w.readframes(w.getnframes()), "<i2") / 32768
        i = int(t * 44100)
        a = a[:len(piste) - i]
        piste[i:i + len(a)] += a * g
    piste *= 0.89 / abs(piste).max()
    with wave.open(str(chemin), "wb") as w:
        w.setparams((1, 2, 44100, 0, "NONE", ""))
        w.writeframes((piste * 32767).astype("<i2").tobytes())


# --------------------------------------------------------------- le montage

def image(k):
    t, avant = k / FPS, None
    for f, d in SCÈNES:
        if t < d - 1e-6 or f is fin:
            break
        t, avant = t - d, (f, d)
    im = f(t)
    n, i = round(FONDU * FPS), round(t * FPS)
    if avant and i < n:
        im = Image.blend(avant[0](avant[1] - 1 / FPS), im, (i + 1) / (n + 1))
    return im.convert("RGB")


def tranche(arg):
    a, b, sortie = arg
    ff = subprocess.Popen(
        ["ffmpeg", "-v", "error", "-y", "-f", "rawvideo", "-pix_fmt", "rgb24", "-s", f"{W}x{H}", "-r", str(FPS),
         "-i", "-", "-c:v", "libx264", "-threads", "1", "-preset", "medium", "-crf", "18", "-pix_fmt", "yuv420p",
         "-profile:v", "high", sortie], stdin=subprocess.PIPE)
    for k in range(a, b):
        ff.stdin.write(image(k).tobytes())
    ff.stdin.close()
    if ff.wait():
        raise RuntimeError(sortie)
    return sortie


def fixe(t):
    image(round(float(t) * FPS)).save(SORTIE.with_name(f"image_{float(t):05.2f}.png"))


def main():
    (CAP / "table" / "film").mkdir(exist_ok=True)
    subprocess.run(["ffmpeg", "-v", "error", "-y", "-i", str(CAP / "table" / "film.mp4"), "-q:v", "2",
                    str(CAP / "table" / "film" / "%03d.jpg")], check=True)
    if len(sys.argv) > 3:
        with Pool(4) as p:
            p.map(fixe, sys.argv[3:], chunksize=1)
        return
    n = round(DURÉE * FPS)
    with tempfile.TemporaryDirectory() as d:
        lots = [(a, min(a + 45, n), f"{d}/{a:05d}.mp4") for a in range(0, n, 45)]
        with Pool(os.cpu_count()) as p:
            faits = p.map(tranche, lots, chunksize=1)
        pathlib.Path(d, "l.txt").write_text("".join(f"file '{f}'\n" for f in faits))
        bande_son(f"{d}/s.wav")
        subprocess.run(["ffmpeg", "-v", "error", "-y", "-f", "concat", "-safe", "0", "-i", f"{d}/l.txt",
                        "-i", f"{d}/s.wav", "-c:v", "copy", "-c:a", "aac", "-b:a", "192k", "-ac", "2",
                        "-movflags", "+faststart", str(SORTIE)], check=True)
    print(SORTIE, DURÉE)


if __name__ == "__main__":
    main()
