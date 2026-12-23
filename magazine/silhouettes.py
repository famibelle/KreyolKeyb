#!/usr/bin/env python3
"""Les silhouettes propres à la Guadeloupe, absentes des pictogrammes libres : elles s'ajoutent à meubles.json.

Repère : une boîte de -60 à 60, la même que les pictogrammes. Il faut shapely (pip) ; à relancer seulement si un tracé change."""
import json, math
from pathlib import Path
from shapely.geometry import LineString, Point, Polygon, box
from shapely import affinity
from shapely.ops import unary_union
def bez(p0, *segs, n=14):
    pts = [p0]
    for a, b, c in segs:
        p = pts[-1]
        for i in range(1, n + 1):
            t = i / n; u = 1 - t
            pts.append(tuple(u**3*p[k] + 3*u*u*t*a[k] + 3*u*t*t*b[k] + t**3*c[k] for k in (0, 1)))
    return pts
ell = lambda x, y, rx, ry, r=0: affinity.rotate(affinity.scale(Point(x, y).buffer(1, 24), rx, ry), r, origin=(x, y))
trait = lambda pts, w, cap='round': LineString(pts).buffer(w / 2, cap_style=cap, join_style='round')
def feuille(x, y, l, w, r):
    return affinity.translate(affinity.rotate(Polygon(bez((0, 0), ((l*.25, -w), (l*.75, -w*.8), (l, 0)), ((l*.75, w*.55), (l*.25, w*.6), (0, 0)))), r, origin=(0, 0)), x, y)
F = {}
F['ananas'] = [ell(0, 20, 23, 33)] + [feuille(0, -8, l, 6, r) for l, r in ((50, -90), (44, -112), (44, -68), (38, -134), (38, -46), (28, -156), (28, -24))]
F['mango'] = [Polygon(bez((-38, 12), ((-46, -18), (-12, -38), (14, -30)), ((42, -22), (48, 4), (34, 22)), ((20, 42), (-6, 46), (-22, 38)), ((-32, 33), (-36, 24), (-38, 12)))), trait([(12, -28), (15, -42)], 4), feuille(15, -40, 40, 11, -14)]
F['koko'] = [ell(0, 4, 44, 42)]
F['tanbou'] = [Polygon(bez((-26, -38), ((-38, -14), (-36, 22), (-24, 50)), ((-10, 56), (10, 56), (24, 50)), ((36, 22), (38, -14), (26, -38)), ((12, -32), (-12, -32), (-26, -38)))), ell(0, -39, 27, 9)]
F['bokit'] = [Polygon(bez((-50, 6), ((-50, -40), (50, -40), (50, 6)), ((30, 12), (-30, 12), (-50, 6)))), Polygon(bez((-48, 14), ((-30, 20), (30, 20), (48, 14)), ((46, 42), (-46, 42), (-48, 14)))), box(-46, 2, 46, 20)]
patte = lambda s: [trait([(s*20, 8), (s*42, 0), (s*54, 18)], 5), trait([(s*20, 13), (s*42, 12), (s*51, 32)], 5), trait([(s*18, 18), (s*36, 24), (s*42, 42)], 5)]
F['krab'] = [ell(0, 8, 30, 20), *patte(1), *patte(-1), trait([(22, -2), (40, -14), (38, -28)], 8), trait([(-22, -2), (-38, -10), (-37, -20)], 7), trait([(-8, -8), (-9, -20)], 3.4), trait([(8, -8), (9, -20)], 3.4), Point(-9, -21).buffer(3.2), Point(9, -21).buffer(3.2),
              ell(34, -40, 14, 18, 24).difference(Polygon([(30, -36), (34, -66), (52, -58)])), ell(-35, -30, 9, 13, -20).difference(Polygon([(-34, -28), (-52, -46), (-36, -50)]))]
# la saintoise : une coque basse, un mât, une grande voile et un foc
F['saintoise'] = [Polygon(bez((-46, 34), ((-20, 40), (20, 40), (54, 28)), ((46, 46), (34, 52), (26, 52)), ((0, 54), (-28, 54), (-38, 50)), ((-43, 46), (-45, 40), (-46, 34)))), box(4, -60, 7, 38), Polygon(bez((2, -58), ((-10, -20), (-34, 10), (-52, 26)), ((-34, 30), (-14, 30), (2, 28)), ((3, 0), (3, -30), (2, -58)))), Polygon(bez((9, -50), ((24, -20), (38, 6), (48, 24)), ((34, 26), (20, 27), (9, 26)), ((10, 0), (10, -24), (9, -50)))), trait([(-54, 27.5), (4, 29.5)], 2)]
# le madras noué : une robe et une coiffe ; la palme : une feuille de cocotier
F['palme'] = [trait(bez((-50, 40), ((-30, 0), (0, -26), (46, -30))), 4)] + [f for i in range(11) for p in [bez((-50, 40), ((-30, 0), (0, -26), (46, -30)), n=12)[i + 1]] for f in (feuille(*p, 34 - abs(i - 5) * 2, 4.4, -92 + i * 5), feuille(*p, 34 - abs(i - 5) * 2, 4.4, 62 - i * 4))]
F['kaz'] = [Polygon([(-52, -10), (-34, -40), (34, -40), (52, -10)]), box(-44, -12, 44, 46), box(-52, -13, 52, -8)]
F['gliss'] = [box(-1, -1, 1, 1)]; del F['gliss']
def chemin(g):
    g = unary_union(g).simplify(.12); polys = g.geoms if g.geom_type == 'MultiPolygon' else [g]; o = ''
    for p in polys:
        for r in (p.exterior, *p.interiors): o += 'M' + 'L'.join(f'{x:.1f} {y:.1f}' for x, y in list(r.coords)[:-1]) + 'Z'
    return o
if __name__ == '__main__':
    f = Path(__file__).resolve().parent / 'meubles.json'; d = json.loads(f.read_text()); d.update({k: chemin(v) for k, v in F.items()})
    f.write_text(json.dumps(d, ensure_ascii=False, indent=0) + '\n'); print(len(d), 'silhouettes')
