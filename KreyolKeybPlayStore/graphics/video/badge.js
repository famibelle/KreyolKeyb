// Le badge Google Play du site, rendu en PNG.
//   node badge.js <captures>/badge.png <GoogleSans-500.ttf>
// Le SVG écrit « DISPONIBLE SUR » en Google Sans sans l'embarquer : sans la
// police (fonts.googleapis.com, « Google Sans » 500, latin), il sort en Times.
const { chromium } = require('playwright');
const fs = require('fs');
const path = require('path');
(async () => {
  const svg = fs.readFileSync(path.resolve(__dirname, '../../../docs/Screenshots/GetItOnGooglePlay_Badge_Web_color_French.svg'), 'utf8');
  const police = fs.readFileSync(process.argv[3]).toString('base64');
  const b = await chromium.launch();
  const p = await b.newPage({ viewport: { width: 1000, height: 400 } });
  await p.setContent(`<style>@font-face{font-family:'Google Sans';font-weight:500;src:url(data:font/ttf;base64,${police})}
    body{margin:0;background:transparent} svg{width:900px;display:block}</style>${svg.replace(/^<\?xml.*?\?>/, '')}`);
  await p.evaluate(() => document.fonts.load("500 20px 'Google Sans'", 'DISPONIBLE'));
  if (!await p.evaluate(() => [...document.fonts].some(f => f.status === 'loaded'))) throw new Error('police absente');
  await p.locator('svg').screenshot({ path: process.argv[2], omitBackground: true });
  await b.close();
})();
