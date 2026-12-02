// Renders the 1200x630 Open Graph image for each language with headless Chrome
// (or Edge). Run locally when the hero copy changes; outputs are committed to
// static/img/og/. Usage: node tools/og.mjs
import { writeFile, mkdir, rm } from 'node:fs/promises';
import { existsSync } from 'node:fs';
import { execFileSync } from 'node:child_process';
import { dirname, join } from 'node:path';
import { fileURLToPath, pathToFileURL } from 'node:url';
import { tmpdir } from 'node:os';
import { LANGS } from '../src/config.mjs';

const ROOT = dirname(dirname(fileURLToPath(import.meta.url)));
const BROWSERS = [
  'C:/Program Files/Google/Chrome/Application/chrome.exe',
  'C:/Program Files (x86)/Microsoft/Edge/Application/msedge.exe',
  '/usr/bin/google-chrome',
  '/Applications/Google Chrome.app/Contents/MacOS/Google Chrome',
];
const browser = BROWSERS.find((b) => existsSync(b));
if (!browser) throw new Error('No Chrome/Edge found');

const img = (p) => pathToFileURL(join(ROOT, 'static', p)).href;
const strip = (s) => s.replace(/<[^>]+>/g, '');
const tmp = join(tmpdir(), 'basta-og');
await mkdir(tmp, { recursive: true });
await mkdir(join(ROOT, 'static/img/og'), { recursive: true });

for (const l of LANGS) {
  const c = (await import(`../src/content/${l}.mjs`)).default;
  const [a, ...rest] = strip(c.home.hero.h1).split(/(?<=\.)\s/);
  const html = `<!doctype html><html><head><meta charset="utf-8"><style>
body{margin:0;width:1200px;height:630px;overflow:hidden;font-family:"Segoe UI",system-ui,sans-serif;background:radial-gradient(900px 500px at 85% 20%,#ff5a3c40,transparent 60%),#0b0f22;color:#f3f0fa;display:flex}
.l{padding:70px 0 0 80px;width:700px}
.brand{display:flex;align-items:center;gap:16px;font-weight:900;font-size:44px;letter-spacing:-1.5px}
.brand img{width:64px;height:64px;border-radius:16px}.brand b{color:#ff5a3c}
h1{font-size:68px;line-height:1.05;letter-spacing:-2.5px;margin:46px 0 26px;font-weight:900}
h1 span{background:linear-gradient(100deg,#ff5a3c,#ff9a52);-webkit-background-clip:text;color:transparent}
p{font-size:28px;color:#c9c1dd;margin:0}
.r{position:relative;flex:1}
.r img{position:absolute;filter:drop-shadow(0 20px 30px rgba(0,0,0,.5))}
.pill{position:absolute;left:80px;bottom:56px;background:#fff;color:#111;font-weight:800;font-size:26px;padding:12px 26px;border-radius:999px}
</style></head><body>
<div class="l"><div class="brand"><img src="${img('img/icon-512.png')}"><span>Basta<b>!</b></span></div>
<h1>${a}${rest.length ? `<br><span>${rest.join(' ')}</span>` : ''}</h1>
<p>${c.home.hero.chips.slice(0, 3).join(' · ')}</p></div>
<div class="r"><img src="${img('img/mascots/dragon_adult.webp')}" style="width:360px;right:60px;top:150px">
<img src="${img('img/mascots/clasica_hatchling.webp')}" style="width:200px;left:-10px;top:330px"></div>
<div class="pill">Android · Google Play</div>
</body></html>`;
  const file = join(tmp, `og-${l}.html`);
  await writeFile(file, html);
  const out = join(ROOT, 'static/img/og', `og-${l}.png`);
  execFileSync(browser, ['--headless=new', '--disable-gpu', '--hide-scrollbars', '--allow-file-access-from-files', `--screenshot=${out}`, '--window-size=1200,630', pathToFileURL(file).href], { stdio: 'ignore' });
  console.log('wrote', out);
}
await rm(tmp, { recursive: true, force: true });
