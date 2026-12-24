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


# ---------- la plante : le goyavier (A2) ----------
ECORCE, ECORCE_CLAIRE = '#A9794E', '#C79C6E'
GOYAVE, GOYAVE_CLAIRE, CALICE = '#BFC95F', '#D8DE8B', '#8EA03F'
FEUILLE_SOMBRE = '#235F31'


def _nuage(rx, ry, n=9, creux=.17, phase=0.):
    """Une masse ronde à bord bosselé, d'un seul tenant : le houppier en chou-fleur de la direction artistique.

    Un bord lisse se lit comme un ballon, un bord en pointes comme un sapin : il faut des bosses."""
    pts = []
    for i in range(n * 2):
        a = math.pi * 2 * i / (n * 2) + phase
        r = 1 - (creux if i % 2 else 0)
        pts.append((rx * r * math.sin(a), -ry * r * math.cos(a)))
    d = f'M{pts[0][0]:.2f} {pts[0][1]:.2f}'
    for i in range(len(pts)):
        x0, y0 = pts[i]
        x1, y1 = pts[(i + 1) % len(pts)]
        cx, cy = (x0 + x1) / 2, (y0 + y1) / 2
        k = 1.26 if i % 2 else 1.0                      # le contrôle sort sur les bosses, rentre sur les creux
        d += f'Q{cx*k:.2f} {cy*k:.2f} {x1:.2f} {y1:.2f}'
    return d + 'Z'


def feuille_ovale(long=7.0, larg=.40):
    """Une feuille simple en amande, posée une à une. Pas de nervure : un aplat par feuille."""
    w = long * larg
    return (f'M0 0C{w:.2f} {-long*.20:.2f} {w*.80:.2f} {-long*.74:.2f} 0 {-long:.2f}'
            f'C{-w*.80:.2f} {-long*.74:.2f} {-w:.2f} {-long*.20:.2f} 0 0Z')


def fruit_gouyav(r=2.8, c=GOYAVE):
    """Une goyave : le fruit presque rond, et le calice sec qui lui reste au bout."""
    return (papier(f'M0 {-r:.2f}A{r:.2f} {r*1.06:.2f} 0 1 1 0 {r:.2f}A{r:.2f} {r*1.06:.2f} 0 1 1 0 {-r:.2f}Z', c)
            + f'<path d="M{-r*.34:.2f} {r*.86:.2f}L0 {r*1.3:.2f}L{r*.34:.2f} {r*.86:.2f}Z" fill="{CALICE}"/>')


def pied_gouyavier(x, y, k=1.0):
    """Le goyavier : tronc clair qui se divise bas, houppier en trois masses, et les fruits bien visibles dedans.

    L'arbre se reconnaît à son écorce lisse et pâle et à son port bas : un fût haut en ferait un autre arbre."""
    tronc = papier('M-2.4 0C-2.1-6-2.6-10-1.6-13L1.9-13C2.6-9.6 2.4-5.6 2.7 0Z', ECORCE)
    bras = ''.join(f'<path d="M{x0} {y0}Q{xc} {yc} {x1} {y1}" stroke="{ECORCE_CLAIRE}" stroke-width="{w}" fill="none" stroke-linecap="round"/>'
                   for x0, y0, xc, yc, x1, y1, w in ((0, -12, -5, -16, -9.5, -19, 2.1), (0, -12, 5.5, -16, 10, -18, 2.1),
                                                     (0, -12, .5, -18, 1.5, -22, 1.8)))
    masses = ''.join(f'<g transform="translate({cx} {cy})">{papier(_nuage(rx, ry, n, .17, ph), c)}</g>'
                     for cx, cy, rx, ry, n, ph, c in ((-11, -23, 9.5, 7.5, 8, .3, FEUILLE_SOMBRE),
                                                      (11.5, -22.5, 10, 7.8, 9, .9, FEUILLE),
                                                      (0, -29, 11, 8.2, 9, .2, FEUILLE_CLAIRE)))
    fruits = ''.join(f'<g transform="translate({cx} {cy})">{fruit_gouyav(r, c)}</g>'
                     for cx, cy, r, c in ((-13, -17.5, 2.9, GOYAVE), (-4.5, -20.5, 2.5, GOYAVE_CLAIRE),
                                          (8, -16.5, 3.1, GOYAVE_CLAIRE), (15, -21, 2.4, GOYAVE)))
    feuilles = ''.join(f'<g transform="translate({cx} {cy}) rotate({r})">{papier(feuille_ovale(l), c)}</g>'
                       for cx, cy, r, l, c in ((-19, -14, -38, 6.5, FEUILLE), (18.5, -13.5, 34, 6, FEUILLE_CLAIRE),
                                               (-2, -33.5, -8, 5.5, FEUILLE), (6.5, -34, 20, 5, FEUILLE_CLAIRE)))
    return f'<g transform="translate({x} {y}) scale({k})">{bras}{tronc}{masses}{feuilles}{fruits}</g>'


def herbe(x, y, w, h):
    """Le sol du jardin : une bande d'herbe au bord déchiré, posée sur une terre plus claire."""
    bord = f'M{x} {y+2.4}' + ''.join(f'q{w/12:.1f} {-2.4 if i % 2 else 2} {w/6:.1f} 0' for i in range(6)) + f'V{y+4.8}H{x}Z'
    return (papier(f'M{x} {y+2}H{x+w}V{y+h}H{x}Z', '#9FAD7A', .28) + f'<path d="{bord}" fill="#6E8F43"/>')


# ---------- la bête : le moustique (A2) ----------
CORPS_M, CORPS_CLAIR, AILE, BLANC = '#3B3A3C', '#5E5C5F', '#E7EDF0', '#F4F7F8'


def moustik(x, y, k=1.0):
    """L'Aedes aegypti, dessiné en grand : sa lyre blanche sur le dos et ses pattes annelées sont ce qui le distingue.

    Pas d'yeux (règle du propriétaire) : la tête est un aplat, la trompe la prolonge."""
    ailes = ''.join(f'<g transform="translate(-2 -3) rotate({r})"><path d="M0 0C{10*s:.1f} {-5.2:.1f} {26*s:.1f} {-4:.1f} {33*s:.1f} {1.6:.1f}'
                    f'C{26*s:.1f} {3.4:.1f} {11*s:.1f} {3.2:.1f} 0 0Z" fill="{AILE}" opacity=".92" stroke="#9FB2BC" stroke-width=".35"/></g>'
                    for r, s in ((-19, 1.12), (4, 1)))
    pattes = ''
    for x0, y0, xc, yc, x1, y1, xc2, yc2, x2, y2 in (
            (-6, 2, -14, 10, -20, 6, -25, 3, -31, 9), (-4, 3, -10, 13, -15, 12, -20, 11, -26, 17),
            (-1, 3, -2, 14, 2, 16, 6, 18, 4, 24), (2, 2.4, 8, 12, 13, 10, 18, 8, 23, 14),
            (4, 1.6, 14, 7, 21, 3, 27, -1, 33, 1), (5, .8, 16, 2, 24, -3, 31, -8, 38, -9)):
        pattes += (f'<path d="M{x0} {y0}Q{xc} {yc} {x1} {y1}Q{xc2} {yc2} {x2} {y2}" stroke="{CORPS_M}" '
                   f'stroke-width=".95" fill="none" stroke-linecap="round"/>')
        lx, ly = x2 - x1, y2 - y1
        n = math.hypot(lx, ly) or 1
        for t in (.38, .72):                                  # les anneaux blancs : des segments sur la patte, pas des perles
            ax, ay = x1 + lx * t, y1 + ly * t
            pattes += (f'<path d="M{ax-lx/n:.1f} {ay-ly/n:.1f}L{ax+lx/n:.1f} {ay+ly/n:.1f}" stroke="{BLANC}" '
                       f'stroke-width=".95" stroke-linecap="butt"/>')
    abdomen = f'<g transform="translate(3 -1) rotate(14)">{papier(tubercule(92, 27, 2.5, .07), CORPS_M)}</g>'
    thorax = papier('M-7.4-1.2Q-7.4-6.4 -1.6-6.4T4.4-1.2Q4.4 3.6 -1.6 3.6T-7.4-1.2Z', CORPS_CLAIR)
    lyre = ''.join(f'<path d="M{a} -5.6Q{b} -1.4 {a} 2.8" stroke="{BLANC}" stroke-width="1.05" fill="none" stroke-linecap="round"/>'
                   for a, b in ((-5.2, -7.4), (.2, 2.4)))
    tete = (papier('M-9.4-2.6Q-13.4-2.6 -13.4 .6T-9.4 3.8Q-6.6 3.8 -6.6 .6T-9.4-2.6Z', CORPS_M)
            + f'<path d="M-13 1L-30 5.4" stroke="{CORPS_M}" stroke-width="1.45" stroke-linecap="round"/>'
            + f'<path d="M-12.6-1.4L-20-2.6" stroke="{CORPS_CLAIR}" stroke-width=".8" stroke-linecap="round"/>')
    return f'<g transform="translate({x} {y}) scale({k})">{pattes}{ailes}{abdomen}{thorax}{lyre}{tete}</g>'


def soukoup(x, y, k=1.0):
    """Le dessous d'un pot de fleurs, et son fond d'eau claire : le gîte où la bête pond, avec trois larves."""
    larves = ''.join(f'<path d="M{cx} {cy}q1.6 1.4 .2 3.2" stroke="{CORPS_M}" stroke-width=".9" fill="none" stroke-linecap="round"/>'
                     for cx, cy in ((-5.4, -1.2), (.4, -.6), (5.6, -1.6)))
    return (f'<g transform="translate({x} {y}) scale({k})">'
            + papier('M-13 -4H13L10.4 5.4Q0 7 -10.4 5.4Z', '#B45A3C')
            + f'<path d="M-12.2-3.2H12.2L11.4-.4Q0 1.2 -11.4-.4Z" fill="#9BD2DE" opacity=".85"/>'
            + larves + '</g>')


# ---------- la plante : le caféier (B1) ----------
CERISE, CERISE_CLAIRE, FLEUR_KAFE = '#B42B2B', '#D14B3A', '#F6F3E6'


def pied_kafe(x, y, k=1.0):
    """Le caféier : une tige droite et des branches opposées deux à deux, presque horizontales, étagées.

    Ce sont ces étages de paires qui font reconnaître la plante ; les cerises se tiennent contre la branche, jamais au bout."""
    tige = papier('M-.8 0C-1-12-1.2-24-.6-33L.6-33C1.1-24 .9-12 .8 0Z', TIGE)
    branches, feuilles, fruits = '', '', ''
    for i, (ht, lg) in enumerate(((-10, 19), (-17.5, 17.5), (-24.5, 14.5), (-30.5, 10))):
        for s_ in (-1, 1):
            branches += (f'<path d="M0 {ht}Q{s_*lg*.5:.1f} {ht-1.2:.1f} {s_*lg:.1f} {ht-2.4:.1f}" stroke="{TIGE}" '
                         f'stroke-width="1" fill="none" stroke-linecap="round"/>')
            for t, lf in ((.52, 6.4), (.78, 5.8), (1.0, 4.8)):
                fx, fy = s_ * lg * t, ht - 2.4 * t * t
                for cote in (-1, 1):                              # les deux feuilles d'une paire, de part et d'autre
                    rot = s_ * (90 - cote * 26)
                    feuilles += (f'<g transform="translate({fx:.1f} {fy:.1f}) rotate({rot:.0f})">'
                                 f'{papier(feuille_ovale(lf, .42), FEUILLE if cote > 0 else FEUILLE_CLAIRE)}</g>')
            if i < 3:                                             # les cerises, serrées contre la branche
                for t, dy, r, c in ((.15, -.8, 1.5, CERISE), (.21, .7, 1.3, CERISE_CLAIRE), (.27, -.5, 1.45, CERISE),
                                    (.34, .8, 1.25, CERISE), (.4, -.7, 1.4, CERISE_CLAIRE)):
                    fruits += f'<circle cx="{s_*lg*t:.1f}" cy="{ht-.4+dy:.1f}" r="{r}" fill="{c}"/>'
            else:                                                 # le haut est encore en fleurs
                for t in (.24, .44):
                    fruits += (f'<g transform="translate({s_*lg*t:.1f} {ht-.6:.1f})">' + ''.join(
                        f'<ellipse cx="0" cy="-1.3" rx=".8" ry="1.4" transform="rotate({72*j})" fill="{FLEUR_KAFE}"/>'
                        for j in range(5)) + f'<circle r=".5" fill="#E8C85A"/></g>')
    return f'<g transform="translate({x} {y}) scale({k})">{branches}{feuilles}{tige}{fruits}</g>'


# ---------- la bête : le bœuf (B1) ----------
ROBE, ROBE_CLAIRE, CORNE, JOUG = '#8C5A33', '#A87448', '#E3D6B8', '#A9814E'


def _corne(x0, y0, x1, y1, xc, yc, base=2.5):
    """Une corne : large à la base, effilée au bout, courbée. Un trait d'épaisseur constante se lit comme une banane."""
    import math as _m
    a = _m.atan2(y1 - y0, x1 - x0) + _m.pi / 2
    dx, dy = _m.cos(a) * base / 2, _m.sin(a) * base / 2
    return (f'M{x0+dx:.2f} {y0+dy:.2f}Q{xc+dx*.5:.2f} {yc+dy*.5:.2f} {x1:.2f} {y1:.2f}'
            f'Q{xc-dx*.5:.2f} {yc-dy*.5:.2f} {x0-dx:.2f} {y0-dy:.2f}Z')


def bef(x, y, k=1.0, clair=False):
    """Un bœuf créole de profil, tourné vers la gauche, tête tendue en avant comme à l'effort.

    Proportions tenues : un corps à peine plus long que haut, des pattes qui font presque la moitié du garrot,
    une grosse tête et des cornes qui remontent. Pas d'yeux (règle du propriétaire)."""
    robe, robe2 = (ROBE_CLAIRE, ROBE) if clair else (ROBE, ROBE_CLAIRE)
    pattes = ''
    for x0, x1, dev in ((-9.6, -11.4, 1), (-6.6, -5.2, 0), (10.4, 12.4, 1), (13, 12.2, 0)):
        c = robe if dev else robe2
        pattes += (f'<path d="M{x0}-14Q{(x0+x1)/2:.1f}-7.4 {x1}-1" stroke="{c}" stroke-width="3" fill="none" stroke-linecap="round"/>'
                   f'<path d="M{x1-1.2:.1f} 0h2.4" stroke="#3B2A1C" stroke-width="1.8" stroke-linecap="round"/>')
    corps = papier('M-11.6-25.6Q0-28.4 12-25.4C16.4-24 17.2-18 15.6-14.6L12.4-15.4Q0-17.6 -9.4-15.2Q-13.6-17.4 -11.6-25.6Z', robe)
    encolure = papier('M-8.6-25.2Q-16.2-25.8 -20.6-22.8L-17.8-16.2Q-13.4-17.4 -7.4-17.2Z', robe)
    fanon = papier('M-19.2-19.4Q-17.6-12.6 -12.6-15.4Q-15-18.8 -17-18.6Z', robe2)
    tete = papier('M-19.4-25.4Q-25.6-25.6 -29.4-21.6Q-31.2-19.4 -28.6-17.4Q-23.6-15.8 -19-17.8Z', robe)
    mufle = '<ellipse cx="-29.4" cy="-19.6" rx="2" ry="2.3" fill="#4A3524"/>'
    oreille = f'<g transform="translate(-19.6 -23.4) rotate(128)">{papier(feuille_ovale(5.4, .46), "#6E4526")}</g>'
    cornes = (papier(_corne(-19.4, -25.8, -14.8, -29.4, -16.4, -28.8, 1.9), '#BFAB81', .16)   # la corne du fond
              + papier(_corne(-22.2, -26, -30.2, -31, -26.6, -31.4, 2.4), '#D8C7A0', .2))                # celle de devant
    queue = (f'<path d="M14.6-25Q18.6-18 17.2-8.6" stroke="{robe}" stroke-width="1.3" fill="none" stroke-linecap="round"/>'
             + f'<ellipse cx="17.1" cy="-7.6" rx="1" ry="2" fill="#4A3524"/>')
    return f'<g transform="translate({x} {y}) scale({k})">{pattes}{queue}{encolure}{corps}{fanon}{cornes}{tete}{mufle}{oreille}</g>'


def chaine(x, y, lg=30.0, pente=.22, k=1.0):
    """La chaîne de trait, partie du garrot vers l'arrière : c'est elle qui dit que la bête tire."""
    n = int(lg / 2.6)
    maillons = ''.join(f'<ellipse cx="{i*2.6:.1f}" cy="{i*2.6*pente:.1f}" rx="1.5" ry=".85" '
                       f'transform="rotate({math.degrees(math.atan(pente)):.0f} {i*2.6:.1f} {i*2.6*pente:.1f})" '
                       f'fill="none" stroke="#6B6257" stroke-width=".75"/>' for i in range(n))
    return f'<g transform="translate({x} {y}) scale({k})">{maillons}</g>'
