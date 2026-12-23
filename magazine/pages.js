// node magazine/pages.js <EPUB décompressé> : chaque page s'ouvre-t-elle avec toutes ses images et ses polices ?
const { chromium } = require('playwright'), fs = require('fs'), path = require('path'); const d = path.resolve(process.argv[2]) + '/EPUB/';
(async () => { const b = await chromium.launch(), p = await b.newPage({ viewport: { width: 794, height: 1123 } }), ko = [];
  p.on('requestfailed', r => ko.push(r.url())); p.on('console', m => m.type() == 'error' && ko.push(m.text()));
  for (const f of fs.readdirSync(d).filter(f => /^p\d+\.xhtml$/.test(f))) { await p.goto('file://' + d + f); await p.evaluate(() => document.fonts.ready);
    if (await p.evaluate(() => [...document.images].some(i => !i.naturalWidth) || [...document.fonts].some(f => f.status == 'error'))) ko.push(f + ' : image ou police absente'); }
  console.log(ko.join('\n') || 'pages complètes'); await b.close(); })();
