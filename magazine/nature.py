#!/usr/bin/env python3
"""Les dessins des deux rubriques de nature : « Sa ki ka pousé » (la plante du mois) et « Sa ki ka viv la » (la bête du mois).

Tout est en papier découpé, comme le reste du magazine : un aplat par pièce, une ombre portée sous chaque pièce,
aucun contour noir, aucun dégradé. Les coordonnées sont les millimètres de la fenêtre où le dessin se pose.
**Jamais d'yeux sur une bête** (règle du propriétaire).
"""
import math

TERRE, TERRE_COUPE, PEAU, PEAU_CLAIRE = '#4A2F1C', '#9C7140', '#C08A4F', '#D9A868'
TIGE, FEUILLE, FEUILLE_CLAIRE = '#9A5130', '#2F7D3B', '#5BA349'
SABLE, SABLE_OMBRE, TROU = '#E8D3A8', '#CDB184', '#4A3524'


def papier(d, c, o=.26, dx=.45, dy=.62):
    """Une pièce de papier : son ombre portée, puis l'aplat. Le relief ne vient que de l'empilement."""
    return (f'<path d="{d}" transform="translate({dx} {dy})" fill="#10202A" opacity="{o}" fill-rule="evenodd"/>'
            f'<path d="{d}" fill="{c}" fill-rule="evenodd"/>')


def _poly(pts):
    return 'M' + ' '.join(f'{x:.2f} {y:.2f}' for x, y in pts) + 'Z'


# ---------- la plante : le manioc ----------
def feuille_manioc(long=13.0, lobes=5):
    """La feuille palmée du manioc, en un seul morceau de papier : des lobes étroits partis d'un même point.

    Chacun est tracé dans son sens et à sa longueur : des lobes égaux en étoile régulière font un astérisque."""
    d, ecart = '', 150 / (lobes - 1)
    for i in range(lobes):
        a = math.radians(-75 + i * ecart)
        l = long * (.62 + .38 * math.cos(a))                 # le lobe du milieu est le plus long
        dx, dy = math.sin(a), -math.cos(a)
        nx, ny = math.cos(a), math.sin(a)
        w = l * .27
        p = lambda t, k: (l * t * dx + k * w * nx, l * t * dy + k * w * ny)
        c1, c2, t_, c3, c4 = p(.34, 1), p(.84, .5), p(1, 0), p(.84, -.5), p(.34, -1)
        d += ('M0 0C' + ' '.join(f'{x:.2f} {y:.2f}' for x, y in (c1, c2, t_, c3, c4))
              + f' {0:.2f} {0:.2f}Z')
    return d


def tubercule(ang, long, large, courbe=.10):
    """Une racine de manioc : renflée au tiers, effilée au bout, légèrement courbe. [ang] : degrés depuis la verticale basse."""
    a = math.radians(ang)
    dx, dy = math.sin(a), math.cos(a)
    nx, ny = math.cos(a), -math.sin(a)
    prof = [(0, .34), (.18, .82), (.38, 1), (.58, .94), (.78, .58), (1, .07)]
    def point(t, cote):
        w = next(w0 + (w1 - w0) * (t - t0) / (t1 - t0)
                 for (t0, w0), (t1, w1) in zip(prof, prof[1:]) if t0 <= t <= t1)
        cx = long * t * dx + courbe * long * math.sin(math.pi * t) * nx
        cy = long * t * dy + courbe * long * math.sin(math.pi * t) * ny
        return (cx + cote * w * large * nx, cy + cote * w * large * ny)
    ts = [i / 13 for i in range(14)]
    return _poly([point(t, 1) for t in ts] + [point(t, -1) for t in reversed(ts)])


def pied_manioc(x, y, k=1.0):
    """Le pied de manioc en coupe : la tige et trois feuilles au-dessus, les racines dessous.

    La coupe est la seule façon de montrer ce qu'on mange : la racine ne se voit jamais sur pied.
    Proportions tenues de la plante : une tige mince, de longs pétioles, des racines étalées et effilées
    (en faisceau serré sous la tige, elles font un régime de bananes)."""
    racines = ''.join(f'<g transform="translate({dx} {dy})">{papier(tubercule(a, l, w), c)}</g>'
                      for a, l, w, dx, dy, c in ((-40, 18, 2.0, -4.5, 1.2, PEAU), (-14, 22, 2.3, -1.6, 2, PEAU_CLAIRE),
                                                 (14, 22, 2.3, 1.6, 2, PEAU), (40, 18, 2.0, 4.5, 1.2, PEAU_CLAIRE)))
    tige = papier('M-1.1 0C-1.4-7-1.7-13-.9-20L.9-20C1.6-13 1.4-7 1.1 0Z', TIGE)
    attaches = ((0, -11, -8.5, -18, -24, 10), (0, -15, 8, -22, 19, 11), (0, -18.5, -1.5, -26.5, -4, 12))
    petioles = ''.join(f'<path d="M{x0} {y0}Q{(x0+x1)/2:.1f} {y1+1.2:.1f} {x1} {y1}" stroke="{TIGE}" stroke-width=".9" fill="none" stroke-linecap="round"/>'
                       for x0, y0, x1, y1, _, _ in attaches)
    feuilles = ''.join(f'<g transform="translate({x1} {y1}) rotate({rot})">{papier(feuille_manioc(lg), FEUILLE if i % 2 else FEUILLE_CLAIRE)}</g>'
                       for i, (_, _, x1, y1, rot, lg) in enumerate(attaches))
    return (f'<g transform="translate({x} {y}) scale({k})">' + petioles + feuilles + tige
            + racines + '</g>')


def terre(x, y, w, h, humus=5.5):
    """Le sol vu en coupe : la terre ouverte dessous, et par-dessus la bande sombre de l'humus, bord déchiré.

    En un seul brun, les racines se lisent comme posées dessus ; c'est la coupe qui dit qu'elles poussent dedans."""
    bord = f'M{x} {y+2.4}' + ''.join(f'q{w/12:.1f} {-2.6 if i % 2 else 2.2} {w/6:.1f} 0' for i in range(6)) \
           + f'V{y+humus}H{x}Z'
    return (papier(f'M{x} {y+2}H{x+w}V{y+h}H{x}Z', TERRE_COUPE, .3) + f'<path d="{bord}" fill="{TERRE}"/>')


# ---------- la bête : le crabe de terre ----------
def trou_crabe(x, y, k=1.0):
    """Le trou du crabe de terre et les boulettes de terre qu'il sort en creusant : c'est à ça qu'on le repère."""
    g = f'<g transform="translate({x} {y}) scale({k})">'
    boulettes = ''.join(f'<ellipse cx="{cx}" cy="{cy}" rx="{r}" ry="{r*.72}" fill="{TERRE_COUPE}"/>'
                        for cx, cy, r in ((-9.5, 1.6, 1.5), (-6.4, 2.8, 1.1), (7.8, 2.2, 1.3),
                                          (10.4, .9, .9), (-2.2, 3.4, 1.2), (3.6, 3.6, 1)))
    return (g + papier('M-8.6 0Q-8.6-5.4 0-5.4T8.6 0Q8.6 4.2 0 4.2T-8.6 0Z', SABLE_OMBRE, .2)
            + f'<path d="M-6.2-.4Q-6.2-4.2 0-4.2T6.2-.4Q6.2 2.8 0 2.8T-6.2-.4Z" fill="{TROU}"/>'
            + boulettes + '</g>')


def sable(x, y, w, h):
    """La plage sous la mangrove : une bande de papier sable au bord ondulé."""
    return papier(f'M{x} {y+2}' + ''.join(f'q{w/10:.1f} {-2 if i % 2 else 1.6} {w/5:.1f} 0' for i in range(5))
                  + f'V{y+h}H{x}Z', SABLE, .22)
