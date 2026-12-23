// node magazine/clavier.js "<phrase du défi>" "<début déjà écrit>" "<lettres à taper>" <sortie.png>
// Joue la phrase dans docs/simulateur.html et dit combien de touches elle demande (le nombre [touches] de promo()),
// puis photographie le clavier après « début » et « lettres » : c'est l'image appli/clavier.webp, et l'état de [saisie].
const { chromium } = require('playwright'), http = require('http'), fs = require('fs'), path = require('path');
const [phrase, debut, lettres, sortie] = process.argv.slice(2), docs = path.join(__dirname, '../docs');
const T = { '.html': 'text/html', '.js': 'text/javascript', '.css': 'text/css', '.json': 'application/json', '.svg': 'image/svg+xml' };
const srv = http.createServer((q, r) => { const f = path.join(docs, path.normalize(decodeURIComponent(q.url.split('?')[0])));
  fs.readFile(f, (e, d) => { r.writeHead(e ? 404 : 200, { 'Content-Type': T[path.extname(f)] || 'application/octet-stream' }); r.end(e ? '' : d); }); });
srv.listen(0, async () => { const b = await chromium.launch(); try {
  const ecran = p => p.evaluate(() => document.querySelector('#screen-text').textContent);
  const ouvre = async () => { const p = await b.newPage({ viewport: { width: 900, height: 1300 }, deviceScaleFactor: 3 });
    await p.goto(`http://localhost:${srv.address().port}/simulateur.html`); await p.waitForFunction(() => !/Chargement/.test(document.querySelector('#status-line').textContent), null, { timeout: 40000 }); return p; };
  const joue = async (p, x) => { await p.evaluate(x => { const c = document.querySelector('.demo-chip'); c.dataset.phrase = x; c.click(); }, x);
    for (let v = '', k = 0; k < 8;) { await p.waitForTimeout(250); const t = await ecran(p); k = t === v ? k + 1 : 0; v = t; } };
  await Promise.all([
    (async () => { const p = await ouvre(); await joue(p, phrase); console.log(phrase.length, 'caractères |', await ecran(p), '|', (await p.evaluate(() => document.querySelector('.demo-live').innerText)).replace(/\n/g, ' ')); })(),
    (async () => { const p = await ouvre(); await joue(p, debut); for (const c of lettres) { await p.locator(".kb-key", { hasText: new RegExp("^\\s*" + c, "i") }).first().click(); await p.waitForTimeout(350); }
      const m = await p.evaluate(() => { document.querySelector('#row-french').style.display = 'none'; document.querySelector('.kb-panel').style.background = '#ECECEC'; return [...document.querySelectorAll('#row-kreyol .chip')].map(x => x.textContent).join(', '); });
      await p.waitForTimeout(300); await p.locator('.kb-panel').screenshot({ path: sortie }); console.log('écran :', await ecran(p), '| propositions :', m); })()]);
  } finally { await b.close(); srv.close(); } });
