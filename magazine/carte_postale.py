"""Redresse une carte postale photographiée dans une page de livre, et la remet en encre brune sur papier crème.

    python3 magazine/carte_postale.py page.png "608,181 904,190 897,650 600,648" 600 sortie.webp [largeur de repère, 1900]

Les quatre coins (haut gauche, haut droit, bas droit, bas gauche) se lisent sur la page ramenée à 1900 px de large."""
import sys, cv2, numpy as np
src, coins, l, sortie = sys.argv[1:5]; l = int(l); rep = int(sys.argv[5]) if len(sys.argv) > 5 else 1900
im = cv2.imread(src); c = np.float32([[float(v) for v in p.split(',')] for p in coins.split()])
lg = (np.linalg.norm(c[1] - c[0]) + np.linalg.norm(c[2] - c[3])) / 2; ht = (np.linalg.norm(c[3] - c[0]) + np.linalg.norm(c[2] - c[1])) / 2; h = round(l * ht / lg)
m = cv2.getPerspectiveTransform(c * im.shape[1] / rep, np.float32([[0, 0], [l, 0], [l, h], [0, h]]) * 2)
r = cv2.resize(cv2.warpPerspective(im, m, (l * 2, h * 2), flags=cv2.INTER_AREA), (l, h), interpolation=cv2.INTER_AREA)
g = cv2.cvtColor(r, cv2.COLOR_BGR2GRAY).astype(float); lo, hi = np.percentile(g, (.5, 99)); g = np.clip((g - lo) / (hi - lo), 0, 1)
a, b = np.array([24, 32, 40]), np.array([226, 242, 250])
cv2.imwrite(sortie, (a + (b - a) * g[..., None]).astype('uint8'), [cv2.IMWRITE_WEBP_QUALITY, 84]); print(sortie, l, h)
