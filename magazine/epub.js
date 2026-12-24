// node magazine/epub.js <dossier du numéro> <sortie.epub> "<titre>" "<description>" [AAAA-MM-JJ]
// index.html (sections .page A4) vers un EPUB 3 à mise en page fixe, une page XHTML par page.
const fs = require('fs'), path = require('path'), { execFileSync } = require('child_process'), { chromium } = require('playwright');
const [src, out, titre, desc, date] = process.argv.slice(2); const S = path.resolve(src), O = path.resolve(out);
const T = fs.mkdtempSync(path.join(require('os').tmpdir(), 'epub-')), E = T + '/EPUB';
const x = s => s.replace(/&/g, '&amp;').replace(/</g, '&lt;').replace(/"/g, '&quot;');
(async () => {
  fs.mkdirSync(E + '/img', { recursive: true }); fs.mkdirSync(T + '/META-INF');
  const b = await chromium.launch(), p = await b.newPage({ viewport: { width: 794, height: 1123 }, deviceScaleFactor: 1.6 });
  await p.goto('file://' + S + '/index.html'); await p.evaluate(() => document.fonts.ready);
  const res = await p.evaluate(() => { const s = new XMLSerializer();
    return { css: document.querySelector('style').textContent, pages: [...document.querySelectorAll('.page')].map(e => ({ x: s.serializeToString(e), imgs: [...e.querySelectorAll('img')].map(i => i.getAttribute('src')), t: e.querySelector('[data-titre]')?.dataset.titre || (e.querySelector('h1,.tete,.tete2,.moien,.titre') || e).innerText.split('\n')[0].replace('✎', '').trim() })) }; });
  await p.locator('.page').first().screenshot({ path: E + '/img/couverture.jpg', type: 'jpeg', quality: 88 });
  await b.close();
  let n = 0; const items = [];
  fs.writeFileSync(E + '/style.css', res.css.replace(/@page\{[^}]*\}/, '') + '\nbody{width:794px;height:1123px;overflow:hidden}');
  // les polices en fichiers (numéros pour adultes)
  let css = fs.readFileSync(E + '/style.css', 'utf8');
  for (const u of new Set([...css.matchAll(/url\((\.\.\/polices\/[^)]+)\)/g)].map(m => m[1]))) { const f = path.basename(u); fs.copyFileSync(path.resolve(S, u), E + '/' + f); items.push(`<item id="g${++n}" href="${f}" media-type="font/${path.extname(f).slice(1)}"/>`); css = css.split(u).join(f); }
  fs.writeFileSync(E + '/style.css', css);
  const vus = new Map(), spine = [], toc = [];
  res.pages.forEach((pg, i) => { let h = pg.x; const id = 'p' + String(i + 1).padStart(2, '0');
    for (const s of new Set(pg.imgs)) { if (!vus.has(s)) { const f = 'img/' + path.basename(s); fs.copyFileSync(path.resolve(S, s), E + '/' + f); vus.set(s, f); items.push(`<item id="i${vus.size}" href="${f}" media-type="image/${/png$/.test(f) ? 'png' : /webp$/.test(f) ? 'webp' : 'jpeg'}"/>`); }
      h = h.split(`src="${s}"`).join(`src="${vus.get(s)}"`); }
    h = h.replace(/<img (?![^>]*alt=)/g, '<img alt="" ');
    fs.writeFileSync(`${E}/${id}.xhtml`, `<?xml version="1.0" encoding="UTF-8"?>\n<!DOCTYPE html>\n<html xmlns="http://www.w3.org/1999/xhtml" xml:lang="fr" lang="fr"><head><meta charset="UTF-8"/><title>${x(titre)}, page ${i + 1}</title><meta name="viewport" content="width=794, height=1123"/><link rel="stylesheet" href="style.css"/></head><body>${h}</body></html>`);
    items.push(`<item id="${id}" href="${id}.xhtml" media-type="application/xhtml+xml"${h.includes('<svg') ? ' properties="svg"' : ''}/>`);
    spine.push(`<itemref idref="${id}" properties="page-spread-${i % 2 ? 'left' : 'right'}"/>`);
    toc.push(`<li><a href="${id}.xhtml">${i ? x(pg.t) : 'Couverture'}</a></li>`); });
  const d = (date || new Date().toISOString().slice(0, 10));
  fs.writeFileSync(E + '/nav.xhtml', `<?xml version="1.0" encoding="UTF-8"?>\n<!DOCTYPE html>\n<html xmlns="http://www.w3.org/1999/xhtml" xmlns:epub="http://www.idpf.org/2007/ops" xml:lang="fr" lang="fr"><head><title>Sommaire</title><meta name="viewport" content="width=794, height=1123"/></head><body><nav epub:type="toc"><h1>Sommaire</h1><ol>${toc.join('')}</ol></nav></body></html>`);
  fs.writeFileSync(E + '/livre.opf', `<?xml version="1.0" encoding="UTF-8"?>\n<package xmlns="http://www.idpf.org/2007/opf" version="3.0" unique-identifier="id" xml:lang="fr" prefix="rendition: http://www.idpf.org/vocab/rendition/#"><metadata xmlns:dc="http://purl.org/dc/elements/1.1/"><dc:identifier id="id">https://famibelle.github.io/KreyolKeyb/magazine/${path.basename(O)}</dc:identifier><dc:title>${x(titre)}</dc:title><dc:language>fr</dc:language><dc:language>gcf</dc:language><dc:publisher>Potomitan</dc:publisher><dc:creator>Médhi Famibelle</dc:creator><dc:rights>© Médhi Famibelle. Téléchargement et impression permis pour la consultation personnelle. Vente et modification interdites.</dc:rights><dc:description>${x(desc)}</dc:description><dc:date>${d}</dc:date><meta property="dcterms:modified">${d}T00:00:00Z</meta><meta property="rendition:layout">pre-paginated</meta><meta property="rendition:orientation">auto</meta><meta property="rendition:spread">auto</meta><meta name="cover" content="couv"/></metadata><manifest><item id="nav" href="nav.xhtml" media-type="application/xhtml+xml" properties="nav"/><item id="css" href="style.css" media-type="text/css"/><item id="couv" href="img/couverture.jpg" media-type="image/jpeg" properties="cover-image"/>${items.join('')}</manifest><spine>${spine.join('')}</spine></package>`);
  fs.writeFileSync(T + '/META-INF/container.xml', '<?xml version="1.0"?><container version="1.0" xmlns="urn:oasis:names:tc:opendocument:xmlns:container"><rootfiles><rootfile full-path="EPUB/livre.opf" media-type="application/oebps-package+xml"/></rootfiles></container>');
  fs.writeFileSync(T + '/mimetype', 'application/epub+zip'); fs.mkdirSync(path.dirname(O), { recursive: true }); fs.rmSync(O, { force: true });
  execFileSync('zip', ['-X0q', O, 'mimetype'], { cwd: T }); execFileSync('zip', ['-Xr9q', O, 'META-INF', 'EPUB'], { cwd: T });
  fs.copyFileSync(E + '/img/couverture.jpg', O.replace(/\.epub$/, '.jpg')); fs.rmSync(T, { recursive: true }); console.log(out, fs.statSync(O).size);
})();
