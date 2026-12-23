// node magazine/pdf.js <dossier du numéro> <nom.pdf> : index.html vers sortie/nom.pdf, et signale les textes qui débordent
const { chromium } = require('playwright'), path = require('path'); const d = path.resolve(process.argv[2]);
(async () => { const b = await chromium.launch(); const p = await b.newPage();
  await p.goto('file://' + d + '/index.html'); await p.evaluate(() => document.fonts.ready);
  console.log(await p.evaluate(() => [...document.querySelectorAll('.b,.q,.et')].filter(e => e.scrollHeight > e.clientHeight + 3 || e.scrollWidth > e.clientWidth + 3).map(e => [...document.querySelectorAll('.page')].indexOf(e.closest('.page')) + 1 + ' ' + e.className + ' ' + e.scrollHeight + '/' + e.clientHeight + ' ' + e.innerText.slice(0, 30)).join('\n') || 'aucun débordement'));
  await p.pdf({ path: d + '/sortie/' + process.argv[3], preferCSSPageSize: true, printBackground: true }); await b.close(); })();
