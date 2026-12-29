"""Ce que partagent les numéros pour adultes (A1, A2) : données, personnages, grille, style."""
import json, re, random, math
from commun import *
from une import *
from personnages import perso
from editos import edito, CSS_EDITO
import unicodedata
A = RACINE / 'android_keyboard/app/src/main/assets'
charge = lambda n: json.loads((A / f'creole_{n}.json').read_text())
TRAD = {k: v['g'] for k, v in charge('translations')['translations'].items()}
nfc = lambda t: unicodedata.normalize('NFC', t).replace('\u2019', "'").replace('\u00a0', ' ')
CORPUS = nfc(' \n '.join(str(x.get('Texte', '')) for x in json.loads((RACINE / 'PawolKreyol/Textes_kreyol.json').read_text())) + ' \n ' + ' \n '.join(e['p'] for v in charge('exemples')['exemples'].values() for e in v))
decoupe_mots = lambda t: re.findall(r"[^\W\d_]+", nfc(t).lower())
VOCAB = set(decoupe_mots(CORPUS)) | {m for w, _ in charge('dict') for m in decoupe_mots(w)} | {m for w in TRAD for m in decoupe_mots(w)}
PRENOMS = {'nina', 'ludo', 'titin', 'albè', 'sidoni', 'flora'}
PHRASES = {}                     # chaque phrase imprimée en kréyòl, et si elle se lit telle quelle dans le corpus
nu = lambda t: re.sub(r'\s+', ' ', re.sub(r'<[^>]+>', '', t)).strip()
def kr(p, credit=None):
    """Une phrase ou un mot kréyòl. Chacun de ses mots doit exister dans le corpus, le dictionnaire ou les gloses.

    Cela garantit l'orthographe des mots, pas la phrase : les phrases écrites pour le magazine vont dans A-RELIRE.md."""
    n = nu(p); absents = [m for m in decoupe_mots(n) if m not in VOCAB | PRENOMS]
    assert not absents, f'mots inconnus : {absents} dans « {n} »'
    PHRASES.setdefault(n, nfc(n).rstrip(' .!?').lower() in CORPUS.lower()); return p
def cite(p):
    """Une phrase d'auteur : elle doit se lire au mot près dans le corpus."""
    assert nfc(nu(p)) in CORPUS, p
    PHRASES[nu(p)] = True; return p
KR = lambda t: f'<b class="kr">{kr(t)}</b>'
SABLE, CORAIL, FONCE = '#F6EFE2', '#C41627', '#24405F'
def dechire(h=9, bas=True):
    """Le bord d'un paysage : une feuille de papier découpée, sa tranche de kraft, son ombre."""
    d = 'M-2 7Q18 1.5 42 4.6T92 4.2T140 5.4T186 3.4T212 5V12H-2Z'
    return f'<svg viewBox="0 0 210 9" preserveAspectRatio="none" class="dech" style="height:{h}mm"><path d="{d}" transform="translate(0 -1.1)" fill="#10202A" opacity=".22"/><path d="{d}" class="papier" stroke="#C98F45" stroke-width="1.1"/></svg>'
def bandeau(h, lieu='@D@', corps='', pos='50% 45%'):
    """Un paysage des cartes en pleine largeur, bord perdu, posé derrière la page découpée."""
    return f'<div class="bd" style="height:{h}mm">{decor(lieu, "width:100%;height:100%;display:block", pos)}{svg(f"0 0 210 {h}", corps, "position:absolute;inset:0;width:100%;height:100%") if corps else ""}{dechire()}</div>'
def rub(r, t, chapo='', h=39, corps='', pos='50% 45%'):
    """L'ouverture d'un article : le paysage, puis la feuille de couleur qui porte la rubrique et le titre."""
    return bandeau(h, corps=corps, pos=pos) + ouverture(r, t, '' if corps else SUJETS.get(t, '')) + (f'<div class="chapo" style="top:{h + 1}mm"><p>{chapo}</p></div>' if chapo else '')
def bandeau_titre(r, t, h, **q):
    """La page qui suit une lecture : le grand dessin, sous un bandeau court. Sur un téléphone, chaque page arrive seule."""
    return bandeau(h, **q) + ouverture(r, t, court=True).replace('class="rub"', 'class="rub" style="top:5.2mm"').replace('top:9.6mm', 'top:10.8mm')
SUJETS = {}

# ---------- dessin ----------
KRAFT, TRAIT = '#8A5E34', '#3E2910'
_id = 0
OBJETS = dict(cafe='#7A4A2C', eau='#2E8FB3', pain='#C9853A', poisson='#E0662E', banane='#F2B632', ananas='#E08A1E', mango='#E8872B', krab='#3D7FB5', koko='#6A4225', tanbou='#C41627', bokit='#C9853A', soleil='#F2A81D', pluie='#2E6F99', chaussure='#7A4A2C', telephone='#2B2A2E', photo='#17404F', bateau='#0E5C73', maison='#B8472F', eglise='#8C7B63', valise='#8E4A2A', arbre='#1F6B3A', voiture='#C41627', bus='#E08A1E', cle='#C98A1B', livre='#6A4C8C', foret='#1F6B3A', saintoise='#C41627', robe='#C41627')
def objet(nom, metal='', t=100, pied=True):
    """Un objet en papier découpé, comme sur la une."""
    return decoupe(nom, 0, 2, t, OBJETS.get(nom, '#0E5C73'), True)
def decor(n, st, pos='50% 50%'): return f'<img src="../decors/{n}.jpg" style="object-fit:cover;object-position:{pos};{st}">'
def fenetre(x, y, w, h, n, corps='', pos='50% 100%'):
    """La fenêtre d'une carte : un lieu derrière, les personnages devant, un cadre de métal autour."""
    return f'<div class="b fen" style="left:{x}mm;top:{y}mm;width:{w}mm;height:{h}mm">{decor(n, "position:absolute;inset:0;width:100%;height:100%", pos)}{svg(f"0 0 {w} {h}", corps, "position:absolute;inset:0;width:100%;height:100%") if corps else ""}</div>'
def minicarte(i, nom, mot, lieu, dessous=''):
    return f'<div class="mc">{decor(lieu, "width:100%;height:100%;display:block")}{svg("-75 -64 150 128", objet(nom, "", 90), "position:absolute;left:0;right:0;bottom:1mm;margin:auto;height:34mm;width:40mm")}</div><div class="mp">{mot}</div><div class="mn">{dessous}</div>'
NINA, LUDO, TITIN, ALBE = 'nina', 'ludo', 'titin', 'albe'
def pp(qui, x, y, k=1, **q): return perso(qui, x, y, k, **q)
def piece(nom, x, y, t, c): return decoupe(nom, x, y, t, c, True)
def ciel(nom, c, haut, bas):
    """Une vignette de météo : le ciel en bandes de papier, le temps qu'il fait devant."""
    global _id; _id += 1
    return svg('0 0 60 26', f'<defs><linearGradient id="n{_id}" x1="0" y1="0" x2="0" y2="1"><stop offset="0" stop-color="{haut}"/><stop offset="1" stop-color="{bas}"/></linearGradient></defs><rect width="60" height="26" fill="url(#n{_id})"/><path d="M0 21.5Q14 17 30 20.5T60 18.5V26H0Z" fill="#5E9A3C" stroke="{KRAFT}" stroke-width=".5"/><path d="M0 24Q20 20.5 38 23.5T60 22V26H0Z" fill="#3E7A2C" stroke="{KRAFT}" stroke-width=".5"/>' + (nuage(23, 13, .62, '#DDE3DF') + nuage(36, 11, .8, c) if nom == 'nuage' else ''.join(f'<path d="M12 {y}H{x}q5 0 4.4 -4q-1.6 -3.4 -5.4 -1.2" fill="none" stroke="{k}" stroke-width="{w}" stroke-linecap="round"/>' for k, w in ((KRAFT, 3), (c, 2)) for y, x in ((9.5, 38), (15, 44))) if nom == 'vent' else piece(nom, 30, 11.5, 19, c)), '').replace('<svg ', '<svg preserveAspectRatio="xMidYMid slice" ', 1)
def bois(d, c='#9A5B2E'): return f'<path d="{d}" fill="{c}" stroke="#4A2A12" stroke-width=".7" stroke-linejoin="round"/>'
def bulle(texte, style, queue):
    """Une bulle de bande dessinée. La queue a partout la même forme : courte, courbée, tournée vers la bouche sans la toucher.
    queue = (bord, retrait, sens, k) : le bord d'où elle part (bas-g, bas-d, g, d), sa distance au coin, puis, sur un côté, vers où elle se courbe (bas ou haut), et sa taille."""
    bord, ret, sens, k = queue; bas = bord.startswith('bas'); droite = bord in ('d', 'bas-d')
    a, b, c, d = (-1 if droite else 1, 0, 0, 1) if bas else (0, -1 if sens == 'haut' else 1, 1 if droite else -1, 0)
    if not bas: b = -b                                       # la forme de base se courbe vers les x négatifs
    pos = (f'{"right" if droite else "left"}:{ret:.2f}mm;top:100%') if bas else f'top:{ret:.2f}mm;{"right" if droite else "left"}:0'
    o = -1 if droite else 0      # le svg fait 1 mm : son origine est le point d'attache
    trait = (f'<g transform="matrix({a*k} {b*k} {c*k} {d*k} 0 0)"><path d="M-2.7 -.6V.3C-2.5 5-3.6 9.4-6.4 13C-.6 10.4 2.5 6 2.7 .3V-.6Z" fill="#fff"/>'      # le papier efface le bord de la bulle
             f'<path d="M-2.7 .3C-2.5 5-3.6 9.4-6.4 13C-.6 10.4 2.5 6 2.7 .3" fill="none" stroke="#2B1C12" stroke-width="{.53/k:.3f}" stroke-linejoin="round"/></g>')
    texte = re.sub(r"(?<![\w-])\w+(?:-\w+)+[.,!?]?", lambda m: f'<span class="u">{m[0]}</span>', texte) if '<' not in texte else re.sub(r">([^<]+)<", lambda g: '>' + re.sub(r"\w+(?:-\w+)+[.,!?]?", lambda m: f'<span class="u">{m[0]}</span>', g[1]) + '<', texte)
    texte = re.sub(r'\b(Ou|Ki|Ka|É) (?=\w)', '\\1\u00a0', texte)      # un petit mot ne reste pas seul en bout de ligne
    return f'<div class="bul" style="{style}"><svg class="queue" viewBox="{o} 0 1 1" style="{pos}">{trait}</svg><span>{texte}</span></div>'
def pan(i, cote, texte, trad, lieu, corps, bouche, pos='50% 100%', bas=25):
    """Une case de 90 mm sur 86. [bouche] : la bouche de la personne qui parle, dans le repère du dessin (qui, x, y, k)."""
    x, y, k = bouche; s = 1 if cote == 'g' else -1
    att = x + s*24*k                                                                          # l'attache, un peu devant le visage
    n = len(re.sub('<[^>]+>', '', texte)); l = n*1.95 + 9; large = l > 70                       # au-delà d'une ligne, deux lignes équilibrées
    if large: l = (n/2 + 5)*1.95 + 9
    a = att if s > 0 else 90 - att     # l'attache, vue du bord de la personne
    bord = max(3, a + 11 - l)
    b = bulle(texte, f'{"left" if s > 0 else "right"}:{bord:.1f}mm;bottom:0' + (f';width:{l:.1f}mm' if large else ''), ('bas-' + cote, a - bord, '', 1))
    return f'<div class="pan"><div class="pbox">{decor(lieu, "position:absolute;inset:0;width:100%;height:100%", pos)}{svg("0 -20 90 86", corps, "position:absolute;inset:0;width:100%;height:100%")}</div><div class="haut" style="height:{bas}mm">{b}</div><p><b>{i}</b> {trad}</p></div>'

def croise(DEF, maxl=13, maxh=11):
    mots = sorted(DEF, key=lambda w: (-len(w), w)); best = None
    for g in range(4000):
        r = random.Random(g); G = {}; P = {}
        def ok(w, x, y, d):
            dx, dy = (1, 0) if d == 'h' else (0, 1); n = 0
            if (x - dx, y - dy) in G or (x + dx * len(w), y + dy * len(w)) in G: return 0
            for k, l in enumerate(w):
                q = (x + dx * k, y + dy * k)
                if q in G:
                    if G[q] != l: return 0
                    n += 1
                elif (q[0] + dy, q[1] + dx) in G or (q[0] - dy, q[1] - dx) in G: return 0
            return n
        def pose(w, x, y, d):
            P[w] = (x, y, d)
            for k, l in enumerate(w): G[(x + k * (d == 'h'), y + k * (d == 'v'))] = l
        pose(mots[0], 0, 0, 'h'); reste = mots[1:]; r.shuffle(reste)
        for _ in range(3):
            for w in list(reste):
                c = [(ok(w, x - k * (d == 'h'), y - k * (d == 'v'), d), x - k * (d == 'h'), y - k * (d == 'v'), d) for (x, y), l in list(G.items()) for k, q in enumerate(w) if q == l for d in 'hv']
                c = [z for z in c if z[0]]
                if c: z = r.choice(c); pose(w, *z[1:]); reste.remove(w)
        if reste: continue
        xs, ys = [p[0] for p in G], [p[1] for p in G]; L, H = max(xs) - min(xs) + 1, max(ys) - min(ys) + 1
        if L > maxl or H > maxh: continue
        if best is None or L * H < best[0]: best = (L * H, {(x - min(xs), y - min(ys)): l for (x, y), l in G.items()}, {w: (x - min(xs), y - min(ys), d) for w, (x, y, d) in P.items()}, L, H)
    return best[1:]
def numeros(P):
    return {(x, y): i for i, (y, x) in enumerate(sorted({(y, x) for x, y, _ in P.values()}), 1)}
def grille_croisee(GX, num, sol=False):
    return ''.join(f'<rect x="{x*10}" y="{y*10}" width="10" height="10" fill="#FFFCF2" stroke="{TRAIT}" stroke-width=".6"/>' + (f'<text x="{x*10+5}" y="{y*10+7.4}" text-anchor="middle" font-size="6.6" font-weight="600" fill="{CORAIL}">{l}</text>' if sol else (f'<text x="{x*10+1}" y="{y*10+3.3}" font-size="2.9" fill="{TRAIT}" font-weight="600">{num[(x,y)]}</text>' if (x, y) in num else '')) for (x, y), l in GX.items())
def definitions(DEF, PX_, num, d): return ''.join(f'<p><b>{n}</b> {DEF[w]} <small>({len(w)} lettres)</small></p>' for n, w in sorted((num[(x, y)], w) for w, (x, y, q) in PX_.items() if q == d))
S = lambda t, h: f'<div><h3>{t}</h3><p>{h}</p></div>'
num_l = lambda l: ' · '.join(f'<b>{i}</b> {x}' for i, x in enumerate(l, 1))
SOURCES = "Mots et sens : Kreyolopedia et Wiktionnaire (CC BY-SA 4.0). Orthographe : corpus Potomitan. Pictogrammes : domaine public et CC0."
CSS = '''@font-face{font-family:SS;font-weight:400;src:url(../polices/source-sans-3-latin-400-normal.woff2)}@font-face{font-family:SS;font-weight:600;src:url(../polices/source-sans-3-latin-600-normal.woff2)}@font-face{font-family:SS;font-weight:700;src:url(../polices/source-sans-3-latin-700-normal.woff2)}
@font-face{font-family:Lora;src:url(../polices/lora-carnet.ttf)}
@page{size:210mm 297mm;margin:0}*{box-sizing:border-box}html,body{margin:0}body{font-family:SS;color:#1A1A1A;font-size:13.4pt;line-height:1.36;-webkit-print-color-adjust:exact}.page{position:relative;width:210mm;height:297mm;overflow:hidden;break-after:page;background:#fff}.page:last-child{break-after:auto}svg{display:block}text{font-family:SS}
.b{position:absolute}p{margin:0 0 2mm}h1,h2,h3{font-family:Lora,SS;color:#3E2910;margin:0;font-weight:700;line-height:1.08}h1{position:absolute;left:12mm;top:20mm;font-size:32pt}h1.st,.rub.st{position:static}h2{font-size:16pt;margin-bottom:2mm}h3{font-size:12pt}small{color:#6B6150}
.rub{position:absolute;left:12mm;top:12mm;font-weight:700;color:#C41627;font-size:12.5pt;border-top:.9mm solid #C41627;padding-top:.8mm}.chapo{position:absolute;left:12mm;top:41mm;width:186mm;font-size:16pt;color:#4A4234;line-height:1.3}.kr{color:#C41627;font-weight:700}.cr{color:#00739F;font-weight:400}
.clair,.jaune,.exo,.bleu{border-radius:3mm;padding:4mm 5mm}.clair{background:#F6EFE2}.jaune{background:#FFE59A}.bleu{background:#3E2910;color:#fff}.bleu h2{color:#fff}.exo{border:.5mm solid #7FB9D3}.pt{font-size:12pt}ul{margin:0;padding-left:4.5mm}li{margin-bottom:1.6mm}ol{margin:0 0 2mm;padding-left:6mm}


.bande{position:absolute;left:0;top:0;width:70mm;height:297mm;background:#FFE59A}_x .moien{font-family:Lora,SS;font-weight:700;font-size:50pt;line-height:1;color:#C41627;margin-bottom:4mm}.gd{font-size:14pt}.som{display:flex;gap:5mm;border-top:.3mm solid #B9C6D3;padding:2.4mm 0}.som>b{font-family:Lora,SS;font-size:21pt;color:#C41627;width:12mm;line-height:1.1}.som strong{display:block;font-size:14pt;color:#3E2910;line-height:1.15}
.six{display:grid;grid-template-columns:repeat(3,1fr);gap:4mm}.six div{background:#3E2910;color:#fff;border-radius:3mm;padding:4mm 5mm;display:flex;flex-direction:column;justify-content:center}.six b{font-family:Lora,SS;font-size:20pt;line-height:1.1}.six span{font-size:12.5pt}
.bul{position:absolute;background:#fff;border-radius:4mm;padding:2mm 4mm;font-weight:600;font-size:13pt;color:#C41627;line-height:1.2;max-width:88mm}.bul span{position:relative}.queue{position:absolute;overflow:visible;width:1mm;height:1mm}.bul .u{white-space:nowrap}.haut{position:absolute;left:0;right:0;top:0}.lig{display:flex;align-items:flex-end;gap:2mm;margin:0 0 4.4mm;font-size:13.4pt;min-height:8.4mm}.lig i{flex:1;border-bottom:.35mm solid #4A4234;min-width:11mm}.lig span{width:52mm}
.pans{display:grid;grid-template-columns:1fr 1fr;gap:5mm 6mm;align-content:start}.pan{position:relative}.pan .bul{max-width:70mm;width:max-content}.pan p{margin:2mm 0 0;font-size:12.5pt;line-height:1.25}.pan p b{color:#fff;background:#3E2910;border-radius:50%;display:inline-block;width:6mm;text-align:center;margin-right:1mm}.ph{font-family:Lora,SS;font-weight:700;font-size:25pt;color:#C41627;margin:0}.ph2{font-family:Lora,SS;font-weight:600;font-size:18pt;color:#C41627;margin:0 0 1mm}
.voc{border-collapse:collapse;width:100%}.voc td{border-top:.25mm solid #CDBF9F;padding:1.5mm 0}.voc td:first-child{color:#C41627;font-weight:700}
.lettres{display:flex;gap:2.4mm;align-items:center;margin:1.5mm 0 4mm}.lettres span{background:#3E2910;color:#fff;font-family:Lora,SS;font-weight:700;font-size:19pt;width:13mm;height:13mm;border-radius:2.4mm;text-align:center;line-height:12mm}.lettres em{font-style:normal;padding:0 1mm}.exs{display:grid;grid-template-columns:1fr 1fr;gap:4mm}.ex{border-left:1.6mm solid;padding:2mm 4mm;background:#F3F7FA}.ex p{font-size:16pt;margin:0 0 1mm}.ex.oui{border-color:#1E8E4E}.ex.non{border-color:#C41627}.ex b{color:#C41627}.ex span{color:#4A4234}.reg{display:grid;grid-template-columns:1fr 1fr;column-gap:7mm}.reg .kr{min-width:16mm}
.conj{border-collapse:collapse;width:100%;font-size:14.5pt}.conj th{background:#3E2910;color:#fff;font-family:Lora,SS;font-size:16pt;padding:2mm 4mm;text-align:left}.conj th span{display:block;font:400 11.5pt SS}.conj td{padding:2.3mm 4mm;border-bottom:.25mm solid #C9D6E2;font-weight:600}.conj td:first-child{color:#4A4234;font-weight:400}.trous{display:grid;grid-template-columns:1fr 1fr;gap:1mm 9mm}.trous .lig{flex-wrap:wrap;margin:0 0 2.6mm}.trous small{width:100%;font-size:10.5pt;line-height:1}
.nbs{display:grid;grid-template-columns:repeat(5,1fr);gap:2.6mm}.nbs div{background:#F3F7FA;border-radius:2.4mm;padding:1.4mm 3mm;display:flex;flex-direction:column;justify-content:center}.nbs .dz{background:#FFE59A}.nbs b{font-family:Lora,SS;font-size:18pt;color:#3E2910;line-height:1}.nbs span{color:#C41627;font-weight:700;font-size:13pt}.prix{display:grid;grid-template-columns:repeat(3,1fr);gap:5mm;text-align:center}.prix>div{position:relative;background:#F6EFE2;border-radius:3mm;padding:5mm 2mm;font-size:12.5pt}.prix svg{margin-bottom:4mm!important}.px{position:absolute;right:3mm;top:3mm;background:#C41627;color:#fff;font-family:Lora,SS;font-weight:700;border-radius:2mm;padding:.4mm 2.4mm}
.fc{border:.3mm dashed #7C93AB;text-align:center}.fc b{font-family:Lora,SS;font-weight:700;font-size:21pt;color:#3E2910}.fc.dos{background:#F6EFE2;display:flex;flex-direction:column;justify-content:center;padding:4mm}.fc.dos b{font-size:18pt;margin-bottom:3mm;line-height:1.1}.fc.dos p{color:#C41627;font-weight:600;font-size:13pt;margin:0}
.hrs{display:flex;justify-content:space-between;text-align:center}.hrs>div{flex:1}.hrs.q .lig{margin:2mm 3mm 0}.jours{display:grid;grid-template-columns:repeat(7,1fr);gap:2mm;text-align:center}.jours div{background:#3E2910;color:#fff;border-radius:2.4mm;display:flex;flex-direction:column;justify-content:center}.jours .we{background:#C41627}.jours b{font-size:11pt}.jours span{font-size:11pt}
.lect p{font-size:18pt;line-height:1.42;margin-bottom:4.4mm}.vf{width:100%;border-collapse:collapse;font-size:13pt}.vf td,.vf th{border-top:.25mm solid #C9D6E2;padding:1.2mm;text-align:center}.vf tr:first-child th{border:0;color:#4A4234;font-size:11.5pt;padding:0}.vf td:first-child{text-align:left}.vf i{display:inline-block;width:5.4mm;height:5.4mm;border:.45mm solid #3E2910;border-radius:1mm;vertical-align:middle}
.df p{margin-bottom:1.8mm;line-height:1.2}.df p b{color:#C41627}.cx{display:flex;align-items:center}.plats>div{display:flex;gap:5mm;margin-bottom:5mm}.plats span{width:6mm;border-radius:2mm;flex:none}.plats .kr{font-family:Lora,SS;font-size:17pt;line-height:1.1;display:block}.plats em{font-style:normal;font-weight:600;color:#3E2910}.plats p{margin:0}
.sols{font-size:12.4pt;line-height:1.3}.sols div{margin-bottom:2mm}.bleu{padding-right:88mm}.cap{position:absolute;right:42mm;top:6mm;width:42mm;border-radius:2mm}.qr{position:absolute;right:6mm;top:6mm;width:32mm;border-radius:2mm}.ours{font-size:8.6pt;line-height:1.3;color:#44566B}
.sms{display:flex;flex-direction:column;gap:2.6mm;background:#DDF1FA;border-radius:4mm;padding:5mm}.sms p{margin:0;max-width:128mm;padding:2mm 4mm;border-radius:4mm;font-weight:600;font-size:14.5pt;line-height:1.2}.sms .g{background:#fff;color:#C41627;align-self:flex-start;border-bottom-left-radius:0}.sms .d{background:#3E2910;color:#fff;align-self:flex-end;border-bottom-right-radius:0}.sms small{display:block;font-weight:400;font-size:11.5pt}.sms .d small{color:#D5E4F2}
.ptc{width:100%;border-collapse:collapse}.ptc td{padding:1.7mm 0;border-top:.25mm solid #C9D6E2}.ptc td:nth-child(2){color:#C41627;font-weight:700}.ptc td:last-child{color:#6B6150;text-align:right;font-size:11.5pt}.met{display:grid;grid-template-columns:repeat(3,1fr);gap:4mm;text-align:center}.met div{background:#DDF1FA;border-radius:3mm;padding:2mm}.met b{color:#C41627;font-size:14.5pt;display:block}.sem{display:grid;grid-template-columns:repeat(5,1fr);gap:3mm;text-align:center;margin-bottom:4mm}.sem b{color:#3E2910;font-size:12.5pt;display:block}.sem span{font-family:Lora,SS;font-weight:700;font-size:16pt;color:#C41627}.vb{background:#FFE59A;border-radius:1.4mm;padding:0 1.4mm;color:#C41627}
.carte{position:absolute;overflow:hidden}
.page{background:#EDF6E2;--hi:#E3B475;--mi:#B07C3C;--lo:#68441A;--tr:#3E2910}.page.or_{--hi:#FFF0BC;--mi:#E0B74E;--lo:#8E6216;--tr:#4A3208}.page.argent{--hi:#F2F6F9;--mi:#B9C4CE;--lo:#6E7C88;--tr:#3D474F}
.t1{background:#EDF6E2}.t2{background:#FBE9E6}.t3{background:#E4F2F6}.t4{background:#F3E9F6}



.rub,.rub.st{position:absolute;left:0;right:0;top:25.6mm;margin:auto;width:fit-content;border:.5mm solid var(--tr);border-radius:5mm;background:linear-gradient(var(--hi),var(--mi));color:#2B1C0A;padding:.5mm 6mm;font-size:11.5pt;z-index:2}.chapo{top:38mm;left:14mm;width:182mm;text-align:center;font-size:15pt}
.clair,.jaune,.exo,.bleu,.sms,.pli{border:.7mm solid var(--mi);outline:.25mm solid var(--tr);border-radius:2.6mm;padding:6.4mm 5mm 3mm;background:#FFFDF5}.jaune{background:#FFF1C4}.exo{background:#fff}.b>h2:first-child{position:absolute;left:50%;top:0;transform:translate(-50%,-56%);white-space:nowrap;font-family:SS;font-weight:700;font-size:12.6pt;color:#2B1C0A;background:linear-gradient(var(--hi),var(--mi));border:.45mm solid var(--tr);border-radius:5mm;padding:.9mm 5mm 1.1mm;margin:0}
.exo>h2:first-child{background:linear-gradient(#8FD08C,#3F9A4C);color:#0F2A12;border-color:#1F4F28}.exo>h2 .cr,.exo>h2 .kr{color:#0F2A12}.jaune>h2:first-child{background:linear-gradient(#FFF0BC,#E0B74E);border-color:#4A3208}
.bleu{padding-right:88mm;background:radial-gradient(circle at 40% 40%,#22356F,#0B1333);border-color:#E0B74E;color:#F6EFDD}

.fen{overflow:hidden;border:1mm solid var(--mi);outline:.3mm solid var(--tr);border-radius:2.4mm;background:#CFE8F4}



.moien{position:static!important;font-family:Lora;font-weight:700;font-size:44pt;line-height:1;color:#C41627;margin-bottom:4mm}.som{border-color:#C9B48A;padding:2.1mm 0}.som:first-of-type{border:0}
.six div{background:linear-gradient(#FBF1D8,#F0E1BB 55%,#DCC69B);border:.6mm solid var(--lo);outline:.25mm solid var(--tr);border-radius:1.4mm;color:#4A4234;position:relative;text-align:center}.six b{color:#2B1C0A}
.bul{border:.4mm solid #8A5E34;z-index:2}.pan .pbox{position:relative;height:86mm;overflow:hidden;border:.9mm solid var(--mi);outline:.3mm solid var(--tr);border-radius:2.4mm}.pan p b,.sols b.n{background:#3E2910}
.lettres span{background:linear-gradient(#FBF1D8,#DCC69B);color:#2B1C0A;border:.5mm solid var(--lo);line-height:11.6mm}.ex{background:#FFFDF5;border:.3mm solid #D9C9A5;border-left:1.6mm solid}.conj{background:#FFFDF5}.conj th{background:linear-gradient(var(--hi),var(--mi));color:#2B1C0A}.conj td{border-color:#E2D3AE}.nbs div{background:#FFFDF5;border:.3mm solid #D9C9A5}.nbs .dz{background:#FFE59A}.prix>div{background:#FFFDF5;border:.6mm solid var(--mi)}
.fc{border:.3mm dashed #6B6150;background:#fff}.fc.rec{padding:0}.mc{position:absolute;left:3.4mm;right:3.4mm;top:3.4mm;height:39mm;overflow:hidden;border:.8mm solid var(--mi);outline:.25mm solid var(--tr);border-radius:2mm}.mp{position:absolute;left:2.4mm;right:2.4mm;top:38.6mm;height:11.4mm;display:flex;align-items:center;justify-content:center;font-family:Lora,SS;font-size:18pt;color:#2B1C0A;background:linear-gradient(#FBF1D8,#F0E1BB 55%,#DCC69B);border:.5mm solid var(--lo);outline:.2mm solid var(--tr);border-radius:1mm}.mn{position:absolute;left:0;right:0;bottom:3.6mm;margin:auto;width:fit-content;font-size:10.5pt;font-weight:700;background:linear-gradient(var(--hi),var(--mi));border:.35mm solid var(--tr);border-radius:4mm;padding:.3mm 4mm;color:#2B1C0A}.fc.dos{background:#FFFDF5}.fc.dos b{font-size:17pt}
.jours div{background:linear-gradient(#FBF1D8,#DCC69B);color:#4A4234;border:.5mm solid var(--lo);border-radius:1.4mm}.jours b{color:#2B1C0A}.jours .we{background:linear-gradient(#E94A56,#B51526);color:#fff}.jours .we b{color:#fff}.voc td{border-color:#E2D3AE}.voc tr:first-child td{border-top:0}
.sms .g{border:.3mm solid #D9C9A5}.sms .d{background:#22356F}.met div{background:#FFFDF5;border:.6mm solid var(--mi)}.vb{background:#FFE59A}.ours{font-size:8.4pt}
.bande{left:5mm;top:5mm;width:65mm;height:287mm;background:#FFF1C4}.rub.seul{top:12mm}.met svg{height:20.6mm!important}'''
CSS += '''
.page{background:#FFFDF7}.papier{fill:var(--fond,#FFFDF7)}.t2{background:#FFFDF7}.t1,.t3,.t4{background:#FFFDF7}
.t1{--ton:#E8F3DB}.t2{--ton:#FBE7E4}.t3{--ton:#E0F0F6}.t4{--ton:#EFE6F5}
.bd{position:absolute;left:0;right:0;top:0;overflow:hidden}.dech{position:absolute;left:0;bottom:-.3mm;width:100%}


.rub{left:17mm;right:auto;margin:0;top:9mm;font-size:12pt;padding:.6mm 6mm;box-shadow:inset 0 0 0 .3mm rgba(255,255,255,.55),.4mm .8mm 0 rgba(30,18,4,.35)}
.rub.seul{top:11mm;left:12mm}.chapo{left:12mm;top:40mm;width:186mm;height:18mm;display:flex;align-items:center;text-align:left}.chapo p{margin:0;font-size:16pt;color:#3B3226;line-height:1.25}
.clair,.jaune,.exo{display:flex;flex-direction:column;justify-content:center;border:0;outline:0;box-shadow:none;border-radius:3.4mm}.clair{background:var(--ton)}
.jaune{background:linear-gradient(#FFF3CB,#FBE2A0);border:.5mm solid #D9A93F}.exo{background:#fff;border:.9mm solid var(--mi);outline:.3mm solid var(--tr);box-shadow:.7mm 1.1mm 0 rgba(40,26,8,.2)}
.b>h2:first-child{left:5mm;transform:translate(0,-56%);box-shadow:inset 0 0 0 .3mm rgba(255,255,255,.5),.3mm .6mm 0 rgba(40,26,8,.28)}
.fen,.pan .pbox{border:1mm solid var(--mi);outline:.3mm solid var(--tr);border-radius:3mm;box-shadow:.7mm 1.1mm 0 rgba(40,26,8,.25)}
.colonne{position:absolute;left:0;top:0;width:70mm;height:297mm;overflow:hidden}.colonne .dech{bottom:auto;left:auto;right:-149mm;top:145mm;width:300mm;transform:rotate(-90deg)}
.som{border-color:#D9C08D}.som>b{display:flex;align-items:center;justify-content:center;flex:none;width:11mm;height:11mm;font-size:15pt;color:#fff;position:relative}.som>b img{position:absolute;inset:0;width:100%;height:100%}.som>b span{position:relative;text-shadow:0 .3mm 0 rgba(0,0,0,.5)}.som strong{font-size:14.5pt}
.nbs div{background:var(--ton);border:0}.nbs .dz{background:linear-gradient(#FFF0B8,#F6CF66);box-shadow:.5mm .8mm 0 rgba(40,26,8,.2)}.nbs span{color:#A81222}
.jours div,.lettres span{box-shadow:inset 0 0 0 .3mm rgba(255,255,255,.55),.5mm .8mm 0 rgba(40,26,8,.25)}
.met div{padding:0;overflow:hidden;border:.7mm solid var(--mi);outline:.25mm solid var(--tr);border-radius:3mm;background:#fff;box-shadow:.6mm .9mm 0 rgba(40,26,8,.22)}.met svg{width:100%!important;height:25mm!important;margin:0 0 1.2mm!important}.met b{line-height:1.15}
.ex{border:0;border-left:1.8mm solid;border-radius:0 2.4mm 2.4mm 0;background:var(--ton)}.conj th{color:#2B1C0A}
.sms{border:0;outline:0;background:var(--ton);border-radius:3.4mm;padding:5mm}
.mc{border-width:1mm}.mp{box-shadow:.4mm .7mm 0 rgba(40,26,8,.3)}.fc.rec{background:linear-gradient(#FFFDF5,#F1E4C6)}.argent .fc.rec{background:linear-gradient(#F4FAFE,#CFE3F0)}.fc.dos{background:#FFFDF5;padding-bottom:18mm}.fc.dos img{position:absolute;left:0;right:0;margin:auto;bottom:4.5mm;width:13mm}.hrs .kr{font-size:10.4pt}.ex{display:flex;flex-direction:column;justify-content:center}
.bleu{background:none;border:0;outline:0;padding:0 84mm 0 0;color:#F6EFDD}.bleu>h2:first-child{position:static!important;transform:none!important;background:none!important;border:0!important;box-shadow:none!important;padding:0!important;font-family:Lora,SS!important;font-size:21pt!important;color:#FFF0BC!important;margin:0 0 3mm!important}.bleu>h2:first-child{white-space:normal!important}.bleu p{font-size:13.4pt}.cap{right:38mm;top:1mm;width:42mm}.qr{right:0;top:1mm;width:33mm}.dos16 .ours{color:#E3DAC6}.dos16 .clair{background:#FFFCF2}
.folio{position:absolute;bottom:4.2mm;height:12mm;display:flex;align-items:center;gap:2.4mm;font-size:10pt;font-weight:600;color:#5A4B33}.folio span{position:relative;width:11.6mm;height:12mm;display:flex;align-items:center;justify-content:center;color:#fff;font-family:Lora,SS;font-weight:700;font-size:13pt;text-shadow:0 .3mm 0 rgba(0,0,0,.6)}.folio img{position:absolute;inset:0;width:100%;height:100%}.folio b{position:relative;margin-top:-.4mm}.folio.g{left:11mm}.folio.d{right:11mm;flex-direction:row-reverse}





.orne{position:absolute;inset:0;width:100%;height:100%}
.sols.clair{display:block;padding:4mm 4.4mm}
.six div,.nbs div,.jours div,.lettres span{box-shadow:inset 0 0 0 .3mm rgba(255,255,255,.55),.5mm .8mm 0 rgba(40,26,8,.25)}.nbs div{background:linear-gradient(#FFFCF2,#F0EADA);border:.5mm solid var(--mi)}.nbs .dz{background:linear-gradient(#FFF0B8,#F6CF66)}.nbs span{color:#A81222}
.prix>div,.met div{border:.8mm solid var(--mi);outline:.3mm solid var(--tr);border-radius:3.4mm;box-shadow:.6mm .9mm 0 rgba(40,26,8,.22);background:linear-gradient(#FFFCF2,#F0EADA)}.met div{padding:0;overflow:hidden}.met svg{width:100%!important;height:25mm!important;margin:0 0 1.2mm!important;border-bottom:.6mm solid var(--mi)}.met b{line-height:1.15}
.conj{border:.8mm solid var(--mi);outline:.3mm solid var(--tr);box-shadow:.7mm 1.1mm 0 rgba(40,26,8,.22)}.ex{border-radius:2.4mm;box-shadow:.6mm .9mm 0 rgba(40,26,8,.2)}
.cx{background:radial-gradient(circle at 50% 45%,#22356F,#0B1333);border:1.2mm solid var(--mi);outline:.35mm solid var(--tr);border-radius:4.4mm;box-shadow:.7mm 1.1mm 0 rgba(40,26,8,.25)}
.serie{position:absolute;top:288.9mm;height:6.5mm;width:71mm;left:13mm;text-align:center;font-weight:700;font-size:9.4pt;line-height:6.2mm;color:#2B1C0A}.serie.d{left:126mm}'''
CSS += CSS_CARTE + '.kc{color:#C41627;font-weight:700}.lecture{font-size:12.6pt}.gour{display:grid;grid-template-columns:repeat(5,1fr);gap:3mm;text-align:center}.gour b{display:block;font-size:11.4pt;line-height:1.15}.gour span{font-size:10.6pt;line-height:1.15;display:block;margin-top:.8mm}.mots{display:flex;justify-content:space-between}.duo2{display:grid;grid-template-columns:1fr 1fr;gap:0 8mm}'
CSS += CSS_UNE + CSS_PAPIER + '''
.t1,.t2,.t3,.t4{--ton:inherit}.clair,.jaune,.exo,.sms{border:0;outline:0;box-shadow:none;border-radius:0}.clair{background:var(--ton)}.jaune{background:var(--or)}.exo{background:#fff;border:.5mm solid var(--exo)}
.b>h2:first-child,.exo>h2:first-child,.jaune>h2:first-child{left:5mm;border:0;border-radius:0;box-shadow:none;background:var(--acc);color:#FFF8E6;font-size:12.6pt;padding:1mm 4mm 1.2mm}.exo>h2:first-child{background:var(--exo)}.b>h2:first-child .cr,.exo>h2 .kr,.b>h2:first-child .kr{color:#FFF8E6}
.fen,.pan .pbox{border:0;outline:0;border-radius:0;box-shadow:.7mm 1.1mm 0 rgba(16,32,42,.18)}.bul{border:2px solid #2B1C12;border-radius:3.6mm;padding:1.8mm 4mm;text-wrap:balance;text-align:center}
.moien{color:var(--acc)}.som{border-color:var(--fil)}.som>b{font-size:21pt;color:var(--acc);justify-content:flex-start}.som>b span{text-shadow:none}
.six div,.nbs div,.nbs .dz,.prix>div,.jours div,.lettres span,.ex,.conj,.met div{border:0;outline:0;box-shadow:none;border-radius:0}.six div,.nbs div,.prix>div,.met div,.ex{background:var(--ton)}.nbs .dz{background:var(--or)}.six b,.nbs b{color:var(--acc)}
.lettres span{background:#fff;color:var(--acc);line-height:13mm}.conj{background:#fff}.conj th{background:var(--acc);color:#FFF8E6}.conj td{border-color:var(--fil)}.jours div{background:var(--ton);color:#33260F}.jours b{color:var(--acc)}.jours .we{background:var(--exo);color:#fff}.jours .we b{color:#fff}.ex{border-left:1.8mm solid}.met svg{border:0}
.pan p b{background:var(--acc);border-radius:0}.px{border-radius:0}.sms .g,.sms .d{border:0}.sms{background:var(--ton)}.sms .d{background:var(--acc)}.sms .d small{color:#FFF1DC}
.fc.rec,.argent .fc.rec{background:#fff}.mc{border:0;outline:0;border-radius:0;left:0;right:0;top:0;height:45mm}.mc>img{opacity:.5}.mp{background:none;border:0;outline:0;box-shadow:none;top:45.6mm;height:10mm;color:var(--acc);font-size:19pt}.mn{background:none;border:0;padding:0;color:#5A4B33;bottom:3.4mm;font-weight:600}
.cx{background:var(--pap);border:0;outline:0;border-radius:0;box-shadow:none}.bleu,.bleu>h2:first-child{color:var(--ptx)!important}.dos16 .ours,.leg,.leg p>b:first-child,.ours>h2:first-child{color:var(--ptx)!important}.dos16 .clair{background:#FFFDF5}.sols.clair{background:none!important;padding:0 2mm}.dos16 .jaune{background:#FFFDF5}.cap,.qr{border-radius:0}
.avecqr{padding-right:43mm!important}.avecqr .flash{position:absolute;right:5mm;top:50%;margin:-16.5mm 0 0;float:none;width:33mm;height:33mm}.avecqr.bas .flash{width:25mm;height:25mm;margin-top:-12.5mm}
.voc td,.ptc td,.vf td,.vf th{border-color:var(--fil)}.sem b{color:#33260F}.vb{border-radius:0}
'''
CSS += """.serre .som{padding:1.1mm 0;min-height:0}.serre .som>b{font-size:18pt}.serre .som strong{font-size:12.6pt}.serre .som div span{font-size:11.4pt}.oursclair{padding:0!important;background:none;border:0}.oursclair>h2:first-child{all:unset;display:block;font-family:Lora;font-weight:700;font-size:12pt;margin:0 0 1.4mm}.dfp small{white-space:nowrap}.solp svg{margin-top:2mm}.deux .solp{gap:6mm;font-size:11pt}.deux .solp>div{flex:1 1 0;min-width:0}.inst{padding-top:2mm;margin-bottom:2.4mm}.dfp{font-size:11.4pt}.dfp p{margin-bottom:1mm}.solp{display:flex;gap:8mm;font-size:11.4pt;line-height:1.28}.solp>div:first-child{flex:1}.solp>div>div{margin-bottom:1.4mm}
.oursclair .leg,.oursclair .leg p>b:first-child,.oursclair>h2:first-child{color:#4A3E2C!important}.oursclair .leg{column-gap:6mm;font-size:7.8pt}
.app h1{position:absolute;left:12mm;top:26mm;margin:0;font-family:Lora;font-size:37pt;line-height:1.08;color:var(--ptx)}.app .sur{position:absolute;left:12mm;top:12mm;margin:0;font-size:12.6pt;font-weight:700;background:#FFFDF5;color:var(--acc);padding:1mm 4mm 1.2mm}.app .chp{position:absolute;left:12mm;top:59mm;width:186mm;margin:0;font-size:14.4pt;line-height:1.3;color:var(--ptx)}
.tel{position:absolute;background:#1D232B;border-radius:9mm;padding:3mm;box-shadow:1.2mm 1.8mm 0 rgba(16,32,42,.35),2.4mm 3.4mm 3mm rgba(16,32,42,.3)}.tel>div{background:#F6F2E8;border-radius:6.4mm;overflow:hidden;height:100%;display:flex;flex-direction:column}
.tel .qui{display:flex;align-items:center;gap:3mm;background:#fff;padding:3mm 4mm 2mm;font-size:13pt;font-weight:700;color:#1F2A33}.tel .qui svg{width:13mm;height:13mm;border-radius:50%;background:#F2D79A;flex:none}.tel .fil{flex:1;padding:5mm 4mm 0;font-size:13.4pt;line-height:1.25;color:#1F2A33}.tel .fil p{margin:0;background:#fff;padding:2mm 4mm 2.4mm;border-radius:0 4mm 4mm 4mm;width:fit-content;max-width:70mm}
.tel .ecr{margin:0 3mm 3mm;background:#fff;border:.5mm solid var(--exo);border-radius:4mm;padding:2.4mm 4mm 2.8mm;font-size:14pt;line-height:1.25;color:#1F2A33}.tel .ecr u{text-decoration-thickness:.4mm;text-underline-offset:1mm}.tel .ecr i{display:inline-block;width:.5mm;height:5mm;background:var(--exo);vertical-align:-1mm;margin-left:.5mm}.tel img{width:100%;display:block}
.defi ol{margin:0 0 2.4mm;padding-left:5mm}.defi li{margin-bottom:1.2mm}.match{display:flex;align-items:flex-end;gap:3mm;line-height:1}.match div{flex:1;font-size:10.8pt;font-weight:600}.match strong{display:block;font-family:Lora;font-size:40pt;line-height:.95;color:var(--acc)}.match div+div strong{color:var(--exo)}
.inst{display:flex;align-items:center;gap:4mm}.inst svg{width:35mm;height:35mm;flex:none}.inst p{margin:0 0 1.4mm}.app .finp{position:absolute;left:12mm;right:12mm;bottom:8mm;display:flex;justify-content:space-between;align-items:baseline;color:var(--ptx);font-size:12.4pt}.app .finp p{margin:0}
"""
CSS += CSS_EDITO
PLAY = 'https://play.google.com/store/apps/details?id=com.potomitan.kreyolkeyboard&referrer=utm_source%3Dmagazine%26utm_medium%3Dimprime%26utm_campaign%3D'
def promo(numero, paysage, titre, chapo, contact, avatar, recu, saisie, defi, touches, phrase, bas, t=84, h=182, d=97, hd=92, pt=37, pos='50% 100%', pied=279, sur='Notre application', plus=''):
    """La dernière page : un téléphone, un défi avec les mots du numéro, un code pour installer. t, h : le téléphone ; d, hd : le défi ; pied : la feuille du bas (mm).

    [touches] se compte en rejouant la phrase dans docs/simulateur.html : à recompter si elle change. [saisie] doit être l'état de appli/clavier.webp."""
    return ('<div class="app">' + decor(paysage, 'position:absolute;left:0;top:0;width:210mm;height:297mm', pos)
        + plein(feuille(f'M-4 {t+15}C26 {t+4} 52 {t+10} 78 {t+4}S130 {t-8} 156 {t-2}S196 {t-10} 214 {t-6}V-6H-4Z') + feuille(f'M-4 {pied}C26 {pied-8} 52 {pied-1} 78 {pied-4}S130 {pied-9} 156 {pied-4}S196 {pied-8} 214 {pied-5}V301H-4Z', -1))
        + f'<p class="sur">{sur}</p><h1 style="font-size:{pt}pt">{titre}</h1><p class="chp" style="top:{26+pt*.381*(titre.count("<br>")+1)+4.6:.1f}mm">{chapo}</p></div>'
        + f'<div class="tel" style="left:12mm;top:{t}mm;width:94mm;height:{h}mm"><div><div class="qui">{avatar}{contact}</div><div class="fil">{recu}</div><p class="ecr">{saisie}<i></i></p><img src="appli/clavier.webp" alt=""></div></div>'
        + boite(114, d, 84, hd, f'<h2>Le défi du mois</h2>{defi}<div class="match"><div><strong>{len(phrase)}</strong>caractères à écrire</div><div><strong>{touches}</strong>touches suffisent</div></div>', 'clair defi')
        + boite(114, d + hd + 10, 84, t + h - d - hd - 10, '<h2>Installez-le</h2><div class="inst">' + qr(PLAY + numero, 'installer Klavyé Kréyòl Karukera') + '<div><p><b>Klavyé Kréyòl Karukera</b></p><p>Gratuit, pour téléphone Android.</p></div></div><p class="pt">Ce que vous tapez reste sur votre téléphone. Sept jeux vous attendent aussi dans l\'application.</p>', 'clair defi')
        + plus + f'<div class="app"><div class="finp">{bas}</div></div>')
def folio(i, serie, geste):
    return f'<div class="folio {"d" if i % 2 or i == 2 else "g"}"><span><b>{i}</b></span>{serie}' + (f' · {geste}' if geste else '') + '</div>'
def ecrire(ici, pages, titre, suite, serie='a1', numeros=None, dos=None):
    """[suite] : pour chaque page, le paysage de son bandeau et ce qu'on y fait. [numeros] : pour une maquette, les seules pages montrées. [dos] : la quatrième de couverture d'un hors-série plus court."""
    numeros = numeros or range(1, 17)
    corps, dos = '', dos or max(16, *numeros)      # la quatrième de couverture : la dernière page d'un numéro complet
    for i, p, (lieu, geste) in zip(numeros, pages, suite):
        extra = {1: ' couv', dos: ' dos16'}.get(i, '')
        corps += f'<section class="page{extra}">' + p.replace('@D@', lieu) + (folio(i, titre.replace(', ', ' · '), geste) if 1 < i < dos else '') + '</section>'
    corps = re.sub(r' ([?!:;»€])', '\u00a0\\1', corps).replace('« ', '«\u00a0')
    assert len(pages) == len(suite) == len(numeros) and '@D@' not in corps and '—' not in corps and '–' not in corps
    (ici / 'index.html').write_text(f'<!DOCTYPE html><html lang="fr"><head><meta charset="utf-8"><title>{titre}</title><style>{CSS}:root{{{PALETTES[serie]}}}</style></head><body>{corps}</body></html>')
    for t in re.findall(r'<(?:b|p)[^>]* ?class="(?:kr|ph|ph2)"[^>]*>(.*?)</(?:b|p)>', corps, re.S): kr(t)
    (ici / 'phrases.json').write_text(json.dumps(PHRASES, ensure_ascii=False, indent=1))
    print(len(pages), 'pages')
