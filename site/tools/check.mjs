// Post-build checks on ./dist: internal links resolve, JSON-LD parses,
// hreflang sets are reciprocal, titles/descriptions are present and unique,
// and no URL contains a stray (non-breaking) space. Usage: node tools/check.mjs
import { readdir, readFile, stat } from 'node:fs/promises';
import { join, dirname } from 'node:path';
import { fileURLToPath } from 'node:url';

const DIST = join(dirname(dirname(fileURLToPath(import.meta.url))), 'dist');
const ORIGIN = 'https://bastareels.com';
const errors = [];
const warn = [];

async function walk(dir) {
  const out = [];
  for (const e of await readdir(dir, { withFileTypes: true })) {
    const p = join(dir, e.name);
    if (e.isDirectory()) out.push(...(await walk(p)));
    else if (p.endsWith('.html')) out.push(p);
  }
  return out;
}
const exists = async (p) => stat(p).then(() => true, () => false);
async function resolves(path) {
  const clean = decodeURI(path.split('#')[0].split('?')[0]);
  if (clean === '/') return true; // handled by nginx redirect
  const f = join(DIST, clean);
  if (clean.endsWith('/')) return exists(join(f, 'index.html'));
  return exists(f);
}

const files = await walk(DIST);
const titles = new Map();
const descs = new Map();
const hreflangs = new Map(); // canonical -> Set of alternates
for (const f of files) {
  const rel = '/' + f.slice(DIST.length + 1).replace(/\\/g, '/').replace(/index\.html$/, '');
  const html = await readFile(f, 'utf8');
  for (const m of html.matchAll(/(?:href|src)="([^"]+)"/g)) {
    const u = m[1];
    if (/[\s  ]/.test(u)) errors.push(`${rel}: whitespace in URL ${JSON.stringify(u)}`);
    if (u.startsWith('/') && !(await resolves(u))) errors.push(`${rel}: broken internal link ${u}`);
    if (u.startsWith(ORIGIN) && !(await resolves(u.slice(ORIGIN.length) || '/'))) errors.push(`${rel}: broken absolute link ${u}`);
  }
  for (const m of html.matchAll(/<script type="application\/ld\+json">([\s\S]*?)<\/script>/g)) {
    try { JSON.parse(m[1]); } catch (e) { errors.push(`${rel}: invalid JSON-LD (${e.message})`); }
  }
  if (rel.includes('404') || rel === '/' || rel.endsWith('privacy.html')) continue;
  const t = html.match(/<title>([^<]*)<\/title>/)?.[1];
  const d = html.match(/<meta name="description" content="([^"]*)"/)?.[1];
  if (!t || !d) errors.push(`${rel}: missing title/description`);
  if (titles.has(t)) errors.push(`${rel}: duplicate title with ${titles.get(t)}`); else titles.set(t, rel);
  if (descs.has(d)) errors.push(`${rel}: duplicate description with ${descs.get(d)}`); else descs.set(d, rel);
  const tl = t.replace(/&amp;/g, '&').length, dl = d.replace(/&[a-z]+;/g, 'x').length;
  if (tl > 65) warn.push(`${rel}: title ${tl} chars`);
  if (dl < 110 || dl > 165) warn.push(`${rel}: description ${dl} chars`);
  const canon = html.match(/<link rel="canonical" href="([^"]+)"/)?.[1];
  if (canon !== ORIGIN + rel) errors.push(`${rel}: canonical ${canon} != self`);
  const alts = [...html.matchAll(/<link rel="alternate" hreflang="([^"]+)" href="([^"]+)"/g)].map((m) => `${m[1]} ${m[2]}`);
  hreflangs.set(canon, new Set(alts));
  if (!alts.some((a) => a.endsWith(' ' + canon))) errors.push(`${rel}: hreflang set does not include itself`);
  const h1 = (html.match(/<h1/g) || []).length;
  if (h1 !== 1) errors.push(`${rel}: ${h1} h1 elements`);
}
// Reciprocity: every alternate's page must list the same set.
for (const [canon, set] of hreflangs) {
  for (const a of set) {
    const url = a.split(' ')[1];
    const other = hreflangs.get(url);
    if (!other) { errors.push(`${canon}: alternate ${url} has no page`); continue; }
    if ([...set].sort().join() !== [...other].sort().join()) errors.push(`${canon}: hreflang set differs from ${url}`);
  }
}
console.log(`${files.length} html files checked`);
warn.forEach((w) => console.log('warn:', w));
errors.forEach((e) => console.log('ERROR:', e));
process.exit(errors.length ? 1 : 0);
