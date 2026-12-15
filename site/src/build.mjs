// Static site generator for bastareels.com.
// Zero dependencies: `node src/build.mjs` writes the whole site to ./dist.
// Content lives in src/content/<lang>.mjs (one file per language, same shape).
import { mkdir, writeFile, cp, rm, readFile } from 'node:fs/promises';
import { dirname, join } from 'node:path';
import { fileURLToPath } from 'node:url';
import { SITE, LANGS, PAGE_KEYS, playUrl } from './config.mjs';
import { css } from './styles.mjs';
import { privacyPage } from './privacy.mjs';

const ROOT = dirname(dirname(fileURLToPath(import.meta.url)));
const DIST = join(ROOT, 'dist');

const content = {};
for (const l of LANGS) {
  try {
    content[l] = (await import(`./content/${l}.mjs`)).default;
  } catch (e) {
    // DRAFT=1 lets the site build while a translation is still missing.
    if (!process.env.DRAFT) throw e;
    content[l] = { ...(await import('./content/en.mjs')).default, lang: l, name: l.toUpperCase() };
  }
}

// ---------- helpers ----------
const esc = (s) => String(s).replace(/&/g, '&amp;').replace(/</g, '&lt;').replace(/>/g, '&gt;').replace(/"/g, '&quot;');
const strip = (html) => String(html).replace(/<[^>]+>/g, '').replace(/\s+/g, ' ').trim();
const abs = (path) => SITE.origin + path;

/** Path of a page for a language. key: 'home' | guide key | 'about'. */
export function pathFor(lang, key) {
  const c = content[lang];
  if (key === 'home') return `/${lang}/`;
  if (key === 'about') return `/${lang}/${c.about.slug}/`;
  return `/${lang}/${c.guides[key].slug}/`;
}

function alternates(key) {
  const links = LANGS.map((l) => `<link rel="alternate" hreflang="${l}" href="${abs(pathFor(l, key))}">`);
  links.push(`<link rel="alternate" hreflang="x-default" href="${abs(pathFor('en', key))}">`);
  return links.join('\n');
}

const jsonld = (obj) => `<script type="application/ld+json">${JSON.stringify(obj).replace(/</g, '\\u003c')}</script>`;

// Founder copy is only rendered before the cutoff (the site is rebuilt on deploy).
const FOUNDER_WINDOW = Date.now() < Date.UTC(2027, 0, 15); // = Premium.FOUNDER_CUTOFF_MS

const ORG_ID = `${SITE.origin}/#organization`;
const PERSON_ID = `${SITE.origin}/#founder`;
const APP_ID = `${SITE.origin}/#app`;

function orgGraph() {
  return [
    {
      '@type': 'Organization',
      '@id': ORG_ID,
      name: 'Basta!',
      alternateName: ['Basta! Reel Blocker', 'bastareels.com'],
      url: SITE.origin + '/',
      logo: { '@type': 'ImageObject', url: abs('/img/icon-512.png'), width: 512, height: 512 },
      email: SITE.email,
      founder: { '@id': PERSON_ID },
      sameAs: [SITE.playBase, SITE.github],
    },
    {
      '@type': 'Person',
      '@id': PERSON_ID,
      name: SITE.founder,
      jobTitle: 'Independent Android developer',
      homeLocation: { '@type': 'Country', name: 'Spain' },
      url: abs(pathFor('en', 'about')),
      sameAs: ['https://github.com/jose99segura'],
    },
    { '@type': 'WebSite', '@id': `${SITE.origin}/#website`, url: SITE.origin + '/', name: 'Basta!', publisher: { '@id': ORG_ID }, inLanguage: LANGS },
  ];
}

function appSchema(c) {
  return {
    '@type': 'MobileApplication',
    '@id': APP_ID,
    name: 'Basta!',
    alternateName: 'Basta! – Reel Blocker',
    description: c.home.description,
    operatingSystem: 'Android 7.0 or later',
    applicationCategory: 'HealthApplication',
    applicationSubCategory: 'Digital wellbeing',
    url: SITE.playBase,
    downloadUrl: SITE.playBase,
    installUrl: SITE.playBase,
    image: abs('/img/icon-512.png'),
    screenshot: SHOT_FILES.map((f) => abs(`/img/shots/${f}.webp`)),
    inLanguage: LANGS,
    author: { '@id': PERSON_ID },
    publisher: { '@id': ORG_ID },
    isAccessibleForFree: true,
    offers: [
      { '@type': 'Offer', name: 'Basta! (free)', price: '0', priceCurrency: 'EUR', category: 'free' },
      ...(FOUNDER_WINDOW
        ? [{ '@type': 'Offer', name: 'Basta! Pro – Founder Edition (one-time)', price: '5.99', priceCurrency: 'EUR', priceValidUntil: '2027-01-14' }]
        : [
            { '@type': 'Offer', name: 'Basta! Pro – yearly', price: '19.99', priceCurrency: 'EUR', priceSpecification: { '@type': 'UnitPriceSpecification', price: '19.99', priceCurrency: 'EUR', billingDuration: 'P1Y' } },
            { '@type': 'Offer', name: 'Basta! Pro – monthly', price: '2.99', priceCurrency: 'EUR', priceSpecification: { '@type': 'UnitPriceSpecification', price: '2.99', priceCurrency: 'EUR', billingDuration: 'P1M' } },
          ]),
    ],
  };
}

function faqSchema(items) {
  return {
    '@type': 'FAQPage',
    mainEntity: items.map((f) => ({ '@type': 'Question', name: f.q, acceptedAnswer: { '@type': 'Answer', text: strip(f.a) } })),
  };
}

function breadcrumb(c, trail) {
  return {
    '@type': 'BreadcrumbList',
    itemListElement: trail.map((t, i) => ({ '@type': 'ListItem', position: i + 1, name: t.name, item: abs(t.path) })),
  };
}

// ---------- theme (light / dark / follow the OS) ----------
const THEME_LABEL = { en: 'Switch light/dark mode', es: 'Cambiar modo claro/oscuro', fr: 'Basculer mode clair/sombre', de: 'Hell-/Dunkelmodus wechseln', it: 'Cambia tema chiaro/scuro', pt: 'Alternar modo claro/escuro' };
// Runs in <head> before first paint so a stored choice never flashes.
const THEME_BOOT = "try{var t=localStorage.getItem('theme');if(t==='dark'||t==='light')document.documentElement.dataset.theme=t}catch(e){}";
const THEME_TOGGLE = "document.querySelector('.theme').addEventListener('click',function(){var d=document.documentElement,c=d.dataset.theme||(matchMedia('(prefers-color-scheme: dark)').matches?'dark':'light'),n=c==='dark'?'light':'dark';d.dataset.theme=n;try{localStorage.setItem('theme',n)}catch(e){}})";

// ---------- app screenshots (real captures, Spanish UI) ----------
const SHOTS = {
  en: { h2: 'A look inside the app', note: 'Screenshots from the Spanish version. The app is available in English, Spanish, French, German, Italian and Portuguese.', items: ['Your streak and your mascot, front and centre', 'The Journal: every Reel and Short you skipped', 'The Bestiary: the species you have collected', 'Day 21: your mascot graduates'] },
  es: { h2: 'Así es la app por dentro', note: '', items: ['Tu racha y tu mascota, lo primero que ves', 'El Diario: cada Reel y Short que te has saltado', 'El Bestiario: las especies que has coleccionado', 'Día 21: tu mascota se gradúa'] },
  fr: { h2: 'L’appli en images', note: 'Captures de la version espagnole. L’appli existe en français, anglais, espagnol, allemand, italien et portugais.', items: ['Ta série et ta mascotte, en premier', 'Le Journal : chaque Reel et Short évité', 'Le Bestiaire : les espèces collectionnées', 'Jour 21 : ta mascotte est diplômée'] },
  de: { h2: 'So sieht die App aus', note: 'Screenshots der spanischen Version. Die App gibt es auf Deutsch, Englisch, Spanisch, Französisch, Italienisch und Portugiesisch.', items: ['Deine Serie und dein Maskottchen auf einen Blick', 'Das Tagebuch: jedes übersprungene Reel und Short', 'Das Bestiarium: deine gesammelten Arten', 'Tag 21: dein Maskottchen schließt ab'] },
  it: { h2: 'Com’è l’app dentro', note: 'Screenshot della versione spagnola. L’app è disponibile in italiano, inglese, spagnolo, francese, tedesco e portoghese.', items: ['La tua serie e la tua mascotte, in primo piano', 'Il Diario: ogni reel e Short che hai saltato', 'Il Bestiario: le specie che hai collezionato', 'Giorno 21: la tua mascotte si diploma'] },
  pt: { h2: 'Como é o app por dentro', note: 'Capturas da versão em espanhol. O app está disponível em português, inglês, espanhol, francês, alemão e italiano.', items: ['Sua sequência e seu mascote em destaque', 'O Diário: cada Reel e Short que você pulou', 'O Bestiário: as espécies que você colecionou', 'Dia 21: seu mascote se forma'] },
};
// Label in front of a statistic's citation (ui.source is the footer's "source code" link).
const SOURCE_LABEL = { en: 'Source', es: 'Fuente', fr: 'Source', de: 'Quelle', it: 'Fonte', pt: 'Fonte' };
const SHOT_FILES = ['home', 'journal', 'collection', 'graduation'];

function shotsSection(c) {
  const t = SHOTS[c.lang];
  const items = SHOT_FILES.map((f, i) => `<li><figure><div class="shot"><img src="/img/shots/${f}.webp" width="420" height="943" alt="${esc(t.items[i])}" loading="lazy" decoding="async"></div><figcaption>${esc(t.items[i])}</figcaption></figure></li>`).join('');
  return `<section class="shots" aria-labelledby="shots-h"><div class="wrap"><h2 id="shots-h" class="center">${esc(t.h2)}</h2><ul class="shot-row">${items}</ul>${t.note ? `<p class="small center">${esc(t.note)}</p>` : ''}</div></section>`;
}

// ---------- shared chrome ----------
function playBadge(c, campaign, extraClass = '') {
  return `<a class="play ${extraClass}" href="${esc(playUrl(c.lang, campaign))}" data-umami-event="play-click" data-umami-event-campaign="${esc(campaign)}" rel="noopener">
<svg class="play-logo" viewBox="0 0 24 26" aria-hidden="true"><path fill="#00d7fe" d="M1 .6 13.4 13 1 25.4c-.4-.2-.6-.7-.6-1.2V1.8C.4 1.3.6.8 1 .6Z"/><path fill="#00f076" d="M17.4 9 13.4 13 1 .6c.2-.1.5-.1.8.1L17.4 9Z"/><path fill="#ffc900" d="m22.4 11.8-5-2.8-4 4 4 4 5-2.8c1-.6 1-1.8 0-2.4Z"/><path fill="#f6365a" d="M13.4 13 1 25.4c.2.1.5.1.8-.1L17.4 17l-4-4Z"/></svg>
<span><small>${esc(c.ui.playTop)}</small><strong>Google Play</strong></span></a>`;
}

function header(c, key) {
  const langLinks = LANGS.map((l) => {
    const cur = l === c.lang ? ' aria-current="true"' : '';
    return `<a href="${pathFor(l, key)}" hreflang="${l}" lang="${l}"${cur}>${esc(content[l].name)}</a>`;
  }).join('');
  return `<a class="skip" href="#main">${esc(c.ui.skip)}</a>
<header class="top"><div class="wrap top-in">
<a class="brand" href="/${c.lang}/" aria-label="Basta! – ${esc(c.ui.home)}"><img src="/img/mark-egg.webp" width="30" height="34" alt=""><span>Basta<b>!</b></span></a>
<nav class="topnav" aria-label="${esc(c.ui.menu)}">
<a href="/${c.lang}/#how">${esc(c.ui.nav.how)}</a><a href="/${c.lang}/#pricing">${esc(c.ui.nav.pricing)}</a><a href="/${c.lang}/#guides">${esc(c.ui.nav.guides)}</a><a href="/${c.lang}/#faq">${esc(c.ui.nav.faq)}</a>
</nav>
<button class="theme" type="button" aria-label="${esc(THEME_LABEL[c.lang])}" title="${esc(THEME_LABEL[c.lang])}"><svg class="sun" viewBox="0 0 24 24" width="18" height="18" aria-hidden="true"><circle cx="12" cy="12" r="4.5" fill="currentColor"/><path stroke="currentColor" stroke-width="2" stroke-linecap="round" d="M12 2v2.5M12 19.5V22M2 12h2.5M19.5 12H22M4.9 4.9l1.8 1.8M17.3 17.3l1.8 1.8M4.9 19.1l1.8-1.8M17.3 6.7l1.8-1.8"/></svg><svg class="moon" viewBox="0 0 24 24" width="18" height="18" aria-hidden="true"><path fill="currentColor" d="M20.5 14.6A8.5 8.5 0 0 1 9.4 3.5a8.5 8.5 0 1 0 11.1 11.1Z"/></svg></button>
<details class="lang"><summary aria-label="${esc(c.ui.langLabel)}"><svg viewBox="0 0 24 24" width="18" height="18" aria-hidden="true"><path fill="currentColor" d="M12 2a10 10 0 1 0 0 20 10 10 0 0 0 0-20Zm6.9 6h-2.9a15.7 15.7 0 0 0-1.4-3.6A8 8 0 0 1 18.9 8ZM12 4c.8 1.2 1.5 2.5 1.9 4h-3.8c.4-1.5 1.1-2.8 1.9-4ZM4.3 14a8.2 8.2 0 0 1 0-4h3.4a16.5 16.5 0 0 0 0 4H4.3Zm.8 2h2.9c.3 1.3.8 2.5 1.4 3.6A8 8 0 0 1 5.1 16ZM8 8H5.1a8 8 0 0 1 4.3-3.6C8.8 5.5 8.3 6.7 8 8Zm4 12c-.8-1.2-1.5-2.5-1.9-4h3.8c-.4 1.5-1.1 2.8-1.9 4Zm2.3-6H9.7a14.7 14.7 0 0 1 0-4h4.6a14.7 14.7 0 0 1 0 4Zm.3 5.6c.6-1.1 1.1-2.3 1.4-3.6h2.9a8 8 0 0 1-4.3 3.6ZM16.3 14a16.5 16.5 0 0 0 0-4h3.4a8.2 8.2 0 0 1 0 4h-3.4Z"/></svg><span>${c.lang.toUpperCase()}</span></summary><div class="lang-menu">${langLinks}</div></details>
</div></header>`;
}

function footer(c, key) {
  const guides = Object.keys(c.guides).map((g) => `<li><a href="${pathFor(c.lang, g)}">${esc(c.guides[g].navTitle)}</a></li>`).join('');
  const langs = LANGS.map((l) => `<a href="${pathFor(l, key)}" hreflang="${l}" lang="${l}">${esc(content[l].name)}</a>`).join(' · ');
  return `<footer class="foot"><div class="wrap foot-grid">
<div><a class="brand" href="/${c.lang}/"><img src="/img/mark-egg.webp" width="30" height="34" alt="" loading="lazy"><span>Basta<b>!</b></span></a><p>${esc(c.ui.footerTagline)}</p>${playBadge(c, `${pageCampaign(key)}_footer`, 'play-sm')}</div>
<div><h2>${esc(c.ui.guidesTitle)}</h2><ul>${guides}</ul></div>
<div><h2>Basta!</h2><ul><li><a href="${pathFor(c.lang, 'about')}">${esc(c.ui.about)}</a></li><li><a href="/privacy.html#${c.lang}">${esc(c.ui.privacy)}</a></li><li><a href="${SITE.github}" rel="noopener">${esc(c.ui.source)}</a></li><li><a href="mailto:${SITE.email}">${esc(c.ui.contact)}</a></li></ul></div>
</div><div class="wrap foot-bottom"><p class="foot-langs">${langs}</p><p>© 2026 Basta! · ${esc(c.ui.madeIn)}</p><p>${esc(c.ui.disclaimer)}</p></div></footer>`;
}

function pageCampaign(key) {
  return key === 'home' ? 'home' : key === 'about' ? 'about' : `guide-${key}`;
}

function analytics() {
  if (!SITE.umami.src || !SITE.umami.id) return '';
  return `<script defer src="${SITE.umami.src}" data-website-id="${SITE.umami.id}" data-domains="bastareels.com"></script>`;
}

function layout({ c, key, title, description, path, schema, body, ogType = 'website', extraHead = '' }) {
  const ogImg = abs(`/img/og/og-${c.lang}.png`);
  return `<!doctype html>
<html lang="${c.lang}">
<head>
<meta charset="utf-8">
<meta name="viewport" content="width=device-width, initial-scale=1">
<title>${esc(title)}</title>
<meta name="description" content="${esc(description)}">
<link rel="canonical" href="${abs(path)}">
${alternates(key)}
<meta name="theme-color" content="#fbf8f3" media="(prefers-color-scheme: light)">
<meta name="theme-color" content="#0b0f22" media="(prefers-color-scheme: dark)">
<meta name="color-scheme" content="light dark">
<script>${THEME_BOOT}</script>
<link rel="icon" href="/favicon.ico" sizes="32x32">
<link rel="icon" href="/img/icon-192.png" type="image/png" sizes="192x192">
<link rel="apple-touch-icon" href="/apple-touch-icon.png">
<link rel="manifest" href="/site.webmanifest">
<meta property="og:type" content="${ogType}">
<meta property="og:site_name" content="Basta!">
<meta property="og:title" content="${esc(title)}">
<meta property="og:description" content="${esc(description)}">
<meta property="og:url" content="${abs(path)}">
<meta property="og:image" content="${ogImg}">
<meta property="og:image:width" content="1200">
<meta property="og:image:height" content="630">
<meta property="og:image:alt" content="${esc(c.ui.ogAlt)}">
<meta property="og:locale" content="${c.locale}">
${LANGS.filter((l) => l !== c.lang).map((l) => `<meta property="og:locale:alternate" content="${content[l].locale}">`).join('\n')}
<meta name="twitter:card" content="summary_large_image">
<meta name="twitter:title" content="${esc(title)}">
<meta name="twitter:description" content="${esc(description)}">
<meta name="twitter:image" content="${ogImg}">
<meta name="google-play-app" content="app-id=app.reelblocker">
${SITE.verify.google ? `<meta name="google-site-verification" content="${esc(SITE.verify.google)}">` : ''}${SITE.verify.bing ? `<meta name="msvalidate.01" content="${esc(SITE.verify.bing)}">` : ''}
<style>${css}</style>
${jsonld({ '@context': 'https://schema.org', '@graph': [...orgGraph(), ...schema] })}
${analytics()}
<script>if(/iPhone|iPad|iPod/.test(navigator.userAgent))document.documentElement.classList.add('is-ios')</script>
${extraHead}
</head>
<body>
${header(c, key)}
<main id="main">
${body}
</main>
${footer(c, key)}
<script>${THEME_TOGGLE}</script>
</body>
</html>
`;
}

// ---------- home ----------
function demoPhone(c) {
  const d = c.home.hero.demo;
  return `<figure class="demo" aria-label="${esc(d.aria)}">
<div class="phone" aria-hidden="true">
<div class="screen">
<div class="feed">
<div class="feed-bar"><b>Instagram</b><span>♡ ✉</span></div>
<div class="story-row"><i></i><i></i><i></i><i></i></div>
<div class="post"><div class="post-head"><i></i><span></span></div><div class="post-img"></div><div class="post-lines"><span></span><span></span></div></div>
</div>
<div class="reel"><div class="reel-glow"></div><div class="reel-ui"><span class="reel-title">Reels</span><div class="reel-side"><i>♥</i><i>💬</i><i>↗</i></div><div class="reel-cap"><span></span><span></span></div></div></div>
<div class="toast"><img src="/img/icon-96.webp" width="22" height="22" alt="">${esc(d.toast)}</div>
<div class="tap"></div>
</div>
</div>
<figcaption>${esc(d.caption)}</figcaption>
</figure>`;
}

function homePage(c) {
  const h = c.home;
  const key = 'home';
  const stats = h.problem.stats
    .map((s) => `<div class="stat"><p class="stat-v">${esc(s.value)}</p><p class="stat-l">${s.label}</p><p class="stat-s">${esc(SOURCE_LABEL[c.lang])}: <a href="${esc(s.url)}" rel="noopener">${esc(s.source)}</a></p></div>`)
    .join('');
  const steps = h.steps.items.map((s, i) => `<li><span class="num">${i + 1}</span><h3>${esc(s.t)}</h3><p>${s.d}</p></li>`).join('');
  const stageImgs = ['egg', 'cracking', 'hatchling', 'adult']
    .map((lv, i) => `<li><img src="/img/mascots/dragon_${lv}.webp" width="160" height="160" alt="${esc(h.mascot.stageAlt[i])}" loading="lazy"><b>${esc(h.mascot.stages[i])}</b><span>${esc(h.mascot.days[i])}</span></li>`)
    .join('');
  const species = ['clasica', 'dragon', 'tortuga', 'lobo', 'buho']
    .map((s, i) => `<li><img src="/img/mascots/${s}_adult.webp" width="120" height="120" alt="${esc(h.mascot.speciesNames[i])}" loading="lazy"><span>${esc(h.mascot.speciesNames[i])}</span>${i > 1 ? '<em>Pro</em>' : ''}</li>`)
    .join('');
  const who = h.who.items.map((w) => `<li><h3>${esc(w.t)}</h3><p>${w.d}</p></li>`).join('');
  const priv = h.privacy.items.map((p) => `<li><h3>${esc(p.t)}</h3><p>${p.d}</p></li>`).join('');
  const li = (arr) => arr.map((x) => `<li>${x}</li>`).join('');
  const rows = h.compare.rows.map((r) => `<tr><th scope="row">${esc(r[0])}</th><td>${r[1]}</td><td>${r[2]}</td></tr>`).join('');
  const faq = h.faq.items.map((f) => `<details><summary><h3>${esc(f.q)}</h3></summary><div>${f.a}</div></details>`).join('');
  const guideCards = Object.keys(c.guides)
    .map((g) => `<li><a href="${pathFor(c.lang, g)}"><h3>${esc(c.guides[g].navTitle)}</h3><p>${esc(c.guides[g].cardText)}</p><span aria-hidden="true">→</span></a></li>`)
    .join('');

  const body = `
<section class="hero"><div class="wrap hero-in">
<div class="hero-copy">
<p class="eyebrow">${esc(h.hero.eyebrow)}</p>
<h1>${h.hero.h1}</h1>
<p class="lede">${h.hero.sub}</p>
<div class="cta-row">${playBadge(c, 'home_hero')}<p class="rating">${esc(h.hero.rating)}</p></div>
${FOUNDER_WINDOW ? `<p class="founder-hero">${esc(c.ui.founderHero)}</p>` : ''}
<ul class="chips">${h.hero.chips.map((x) => `<li>${esc(x)}</li>`).join('')}</ul>
<p class="ios-note">${esc(c.ui.iosNote)}</p>
<div class="ios-box" role="note"><strong>${esc(c.ui.iosTitle)}</strong> ${esc(c.ui.iosText)}</div>
</div>
${demoPhone(c)}
</div></section>

<section class="answer"><div class="wrap narrow"><h2>${esc(h.answer.h2)}</h2><p>${h.answer.text}</p></div></section>

<section class="problem"><div class="wrap"><h2>${esc(h.problem.h2)}</h2><p class="sec-lede">${h.problem.text}</p><div class="stats">${stats}</div></div></section>

<section id="how" class="steps"><div class="wrap"><h2>${esc(h.steps.h2)}</h2><ol>${steps}</ol></div></section>

${shotsSection(c)}

<section class="mascot"><div class="wrap">
<h2>${esc(h.mascot.h2)}</h2><p class="sec-lede">${h.mascot.text}</p>
<ol class="stages">${stageImgs}</ol>
<h3 class="center">${esc(h.mascot.speciesTitle)}</h3>
<ul class="species">${species}</ul>
<p class="center small">${h.mascot.note}</p>
</div></section>

<section class="who"><div class="wrap"><h2>${esc(h.who.h2)}</h2><p class="sec-lede">${h.who.intro}</p><ul class="cards">${who}</ul></div></section>

<section class="privacy-sec"><div class="wrap"><div class="priv-box">
<h2>${esc(h.privacy.h2)}</h2><p class="sec-lede">${h.privacy.text}</p><ul class="cards cards-3">${priv}</ul>
<p class="small">${h.privacy.footnote}</p>
</div></div></section>

<section id="pricing" class="pricing"><div class="wrap">
<h2>${esc(h.pricing.h2)}</h2><p class="sec-lede">${h.pricing.intro}</p>
<div class="plans">
<div class="plan"><h3>${esc(h.pricing.free.title)}</h3><p class="price">${esc(h.pricing.free.price)}</p><p class="price-sub">${esc(h.pricing.free.sub)}</p><ul class="ticks">${li(h.pricing.free.items)}</ul></div>
<div class="plan plan-pro"><p class="badge">${esc(h.pricing.pro.badge)}</p><h3>${esc(h.pricing.pro.title)}</h3><p class="price">${esc(h.pricing.pro.price)}</p><p class="price-sub">${esc(h.pricing.pro.sub)}</p><ul class="ticks">${li(h.pricing.pro.items)}</ul></div>
</div>
<p class="small">${esc(c.ui.currencyNote)}</p>
<div class="founder"><p>${h.pricing.founder}</p>${playBadge(c, 'home_pricing')}</div>
</div></section>

<section class="compare"><div class="wrap narrow">
<h2>${esc(h.compare.h2)}</h2><p class="sec-lede">${h.compare.intro}</p>
<div class="table-wrap"><table><thead><tr><th scope="col"><span class="sr">${esc(h.compare.cols[0])}</span></th><th scope="col">${esc(h.compare.cols[1])}</th><th scope="col">${esc(h.compare.cols[2])}</th></tr></thead><tbody>${rows}</tbody></table></div>
<p class="small">${h.compare.note}</p>
</div></section>

<section id="guides" class="guides"><div class="wrap"><h2>${esc(c.ui.guidesTitle)}</h2><ul class="guide-cards">${guideCards}</ul></div></section>

<section id="faq" class="faq"><div class="wrap narrow"><h2>${esc(h.faq.h2)}</h2>${faq}</div></section>

<section class="final"><div class="wrap narrow center">
<img src="/img/mascots/clasica_hatchling.webp" width="140" height="140" alt="" loading="lazy">
<h2>${esc(h.final.h2)}</h2><p>${h.final.text}</p>${playBadge(c, 'home_final')}
</div></section>`;

  const schema = [
    appSchema(c),
    {
      '@type': 'WebPage',
      '@id': abs(pathFor(c.lang, key)),
      url: abs(pathFor(c.lang, key)),
      name: h.title,
      description: h.description,
      inLanguage: c.lang,
      isPartOf: { '@id': `${SITE.origin}/#website` },
      about: { '@id': APP_ID },
      dateModified: SITE.updated,
    },
    faqSchema(h.faq.items),
  ];
  return layout({ c, key, title: h.title, description: h.description, path: pathFor(c.lang, key), schema, body });
}

// ---------- guides ----------
function guidePage(c, g) {
  const p = c.guides[g];
  const path = pathFor(c.lang, g);
  const toc = p.sections.map((s, i) => `<li><a href="#s${i + 1}">${esc(s.h2)}</a></li>`).join('');
  const secs = p.sections
    .map((s, i) => {
      // A guide about something Basta! does not block (YouShorts) overrides the box copy.
      const cta = i === p.ctaAfter ? `<aside class="inline-cta"><img src="/img/mascots/clasica_adult.webp" width="72" height="72" alt="" loading="lazy"><div><p><strong>${esc(p.ctaTitle ?? c.ui.ctaBoxTitle)}</strong></p><p>${esc(p.ctaText ?? c.ui.ctaBoxText)}</p>${g !== 'accessibility' && c.guides.accessibility ? `<p><a href="${pathFor(c.lang, 'accessibility')}">${esc(c.ui.accessLink)}</a></p>` : ''}</div>${playBadge(c, `guide-${g}_inline`, 'play-sm')}</aside>` : '';
      return `<section id="s${i + 1}"><h2>${esc(s.h2)}</h2>${s.html}</section>${cta}`;
    })
    .join('\n');
  const faq = p.faq.map((f) => `<details><summary><h3>${esc(f.q)}</h3></summary><div>${f.a}</div></details>`).join('');
  const others = Object.keys(c.guides)
    .filter((k) => k !== g)
    .map((k) => `<li><a href="${pathFor(c.lang, k)}">${esc(c.guides[k].navTitle)}</a></li>`)
    .join('');
  const sources = p.sources?.length
    ? `<section class="sources"><h2>${esc(c.ui.sourcesTitle)}</h2><ol>${p.sources.map((s) => `<li><a href="${esc(s.url)}" rel="noopener">${esc(s.name)}</a></li>`).join('')}</ol></section>`
    : '';

  const body = `<article class="guide wrap narrow">
<nav class="crumbs" aria-label="Breadcrumb"><a href="/${c.lang}/">Basta!</a> <span aria-hidden="true">›</span> <a href="/${c.lang}/#guides">${esc(c.ui.guidesCrumb)}</a></nav>
<h1>${esc(p.h1)}</h1>
<p class="meta">${esc(c.ui.by)} <a href="${pathFor(c.lang, 'about')}">${esc(SITE.founder)}</a> · ${esc(c.ui.updated)} <time datetime="${SITE.updated}">${esc(c.ui.updatedDate)}</time> · ${esc(p.readTime)}</p>
<div class="answer-box"><p class="answer-label">${esc(c.ui.shortAnswer)}</p><p>${p.answer}</p>${playBadge(c, `guide-${g}_top`, 'play-sm')}</div>
<nav class="toc" aria-label="${esc(c.ui.tocTitle)}"><p>${esc(c.ui.tocTitle)}</p><ol>${toc}</ol></nav>
${secs}
<section class="faq"><h2>${esc(c.ui.faqTitle)}</h2>${faq}</section>
${sources}
<aside class="more"><h2>${esc(c.ui.moreGuides)}</h2><ul>${others}</ul></aside>
</article>`;

  const schema = [
    {
      '@type': 'Article',
      '@id': abs(path) + '#article',
      headline: p.h1,
      description: p.description,
      inLanguage: c.lang,
      url: abs(path),
      mainEntityOfPage: abs(path),
      datePublished: SITE.published,
      dateModified: SITE.updated,
      author: { '@id': PERSON_ID },
      publisher: { '@id': ORG_ID },
      image: abs(`/img/og/og-${c.lang}.png`),
      about: { '@type': 'Thing', name: p.about },
      mentions: { '@id': APP_ID },
    },
    {
      '@type': 'HowTo',
      name: p.howto.name,
      description: strip(p.answer),
      inLanguage: c.lang,
      totalTime: 'PT3M',
      estimatedCost: { '@type': 'MonetaryAmount', currency: 'EUR', value: '0' },
      // howto.tool: null when the steps do not use Basta! (e.g. removing YouShorts).
      ...(p.howto.tool === null ? {} : { tool: [{ '@type': 'HowToTool', name: 'Basta! (Android)' }] }),
      step: p.howto.steps.map((s, i) => ({ '@type': 'HowToStep', position: i + 1, name: s.name, text: s.text, url: abs(path) + '#s' + (p.howto.anchor ?? 1) })),
    },
    faqSchema(p.faq),
    breadcrumb(c, [
      { name: 'Basta!', path: `/${c.lang}/` },
      { name: c.ui.guidesCrumb, path: `/${c.lang}/#guides` },
      { name: p.h1, path },
    ]),
  ];
  return layout({ c, key: g, title: p.title, description: p.description, path, schema, body, ogType: 'article' });
}

// ---------- about ----------
function aboutPage(c) {
  const a = c.about;
  const path = pathFor(c.lang, 'about');
  const body = `<article class="guide wrap narrow about">
<img class="about-img" src="/img/mascots/lobo_adult.webp" width="160" height="160" alt="" >
<h1>${esc(a.h1)}</h1>
${a.html}
<div class="facts"><h2>${esc(a.factsTitle)}</h2><dl>${a.facts.map(([k, v]) => `<div><dt>${esc(k)}</dt><dd>${v}</dd></div>`).join('')}</dl></div>
<p>${playBadge(c, 'about')}</p>
</article>`;
  const schema = [
    { '@type': 'AboutPage', url: abs(path), name: a.title, inLanguage: c.lang, about: { '@id': ORG_ID }, mainEntity: { '@id': PERSON_ID }, dateModified: SITE.updated },
    appSchema(c),
  ];
  return layout({ c, key: 'about', title: a.title, description: a.description, path, schema, body });
}

// ---------- root, 404, sitemap, robots, llms ----------
function rootPage() {
  const links = LANGS.map((l) => `<li><a href="/${l}/" hreflang="${l}" lang="${l}">${esc(content[l].name)}</a></li>`).join('');
  return `<!doctype html><html lang="en"><head><meta charset="utf-8"><meta name="viewport" content="width=device-width, initial-scale=1">
<title>Basta! – Block Instagram Reels, YouTube Shorts and TikTok on Android</title>
<meta name="description" content="${esc(content.en.home.description)}">
<link rel="canonical" href="${SITE.origin}/en/">${alternates('home')}
<link rel="icon" href="/favicon.ico"><style>${css}</style></head>
<body><main class="wrap narrow center root-pick"><img src="/img/icon-96.webp" width="72" height="72" alt="Basta!"><h1>Basta<b>!</b></h1><ul class="pick">${links}</ul></main></body></html>`;
}

function notFound() {
  const c = content.en;
  const links = LANGS.map((l) => `<li><a href="/${l}/" lang="${l}">${esc(content[l].name)}</a></li>`).join('');
  return `<!doctype html><html lang="en"><head><meta charset="utf-8"><meta name="viewport" content="width=device-width, initial-scale=1"><meta name="robots" content="noindex">
<title>Page not found – Basta!</title><link rel="icon" href="/favicon.ico"><style>${css}</style></head>
<body><main class="wrap narrow center root-pick"><img src="/img/mascots/clasica_egg.webp" width="140" height="140" alt=""><h1>404</h1><p>${esc(c.ui.notFound)}</p><ul class="pick">${links}</ul></main></body></html>`;
}

function sitemap() {
  const keys = PAGE_KEYS(content.en);
  const urls = [];
  for (const key of keys) {
    for (const l of LANGS) {
      const alts = LANGS.map((x) => `<xhtml:link rel="alternate" hreflang="${x}" href="${abs(pathFor(x, key))}"/>`).join('');
      urls.push(`<url><loc>${abs(pathFor(l, key))}</loc><lastmod>${SITE.updated}</lastmod>${alts}<xhtml:link rel="alternate" hreflang="x-default" href="${abs(pathFor('en', key))}"/></url>`);
    }
  }
  urls.push(`<url><loc>${SITE.origin}/privacy.html</loc><lastmod>${SITE.updated}</lastmod></url>`);
  return `<?xml version="1.0" encoding="UTF-8"?>\n<urlset xmlns="http://www.sitemaps.org/schemas/sitemap/0.9" xmlns:xhtml="http://www.w3.org/1999/xhtml">\n${urls.join('\n')}\n</urlset>\n`;
}

// Everything here is public copy we want quoted, including by answer engines.
// AI crawlers are named explicitly because some hosts' defaults block them.
const AI_BOTS = ['GPTBot', 'OAI-SearchBot', 'ChatGPT-User', 'ClaudeBot', 'Claude-SearchBot', 'Claude-User', 'PerplexityBot', 'Perplexity-User', 'Google-Extended', 'Applebot-Extended', 'Meta-ExternalAgent', 'Amazonbot', 'DuckAssistBot', 'MistralAI-User', 'Bingbot'];
function robots() {
  return `User-agent: *\nAllow: /\n\n${AI_BOTS.map((b) => `User-agent: ${b}`).join('\n')}\nAllow: /\n\nSitemap: ${SITE.origin}/sitemap.xml\n`;
}

function llms() {
  const c = content.en;
  const guides = Object.keys(c.guides).map((k) => `- [${c.guides[k].h1}](${abs(pathFor('en', k))}): ${c.guides[k].description}`).join('\n');
  const langs = LANGS.filter((l) => l !== 'en')
    .map((l) => `- ${content[l].name}: ${abs(pathFor(l, 'home'))} · ${Object.keys(content[l].guides).map((k) => abs(pathFor(l, k))).join(' · ')}`)
    .join('\n');
  return `# Basta! (Reel Blocker) – bastareels.com

> Basta! (also "Basta! Reel Blocker") is a free Android app (package app.reelblocker) that automatically exits Instagram Reels, YouTube Shorts and the TikTok feed the moment you open them, while the rest of each app (messages, feed, search, long videos) keeps working. It is declared to Google Play as an accessibility tool for people with ADHD, anxiety or self-control difficulties around short-form video. No account, no ads, no Instagram password; detection runs entirely on the phone.

Key facts (updated ${SITE.updated}):
- Platform: Android 7.0 or later. No iPhone/iOS version. Google Play: ${SITE.playBase}
- What it blocks (free): Instagram Reels, YouTube Shorts (also ReVanced, ReVanced Extended and Vanced builds), the TikTok "For You" feed. Facebook Reels blocking is a Pro feature.
- How it works: Android's AccessibilityService recognises the short-video viewer by its on-screen element ids and presses Back (on TikTok it moves you to your profile, because Back does not leave the feed). It does not read message content, posts or images.
- It does not block the whole app by default. Pro adds an optional per-app "block whole app" switch.
- Motivation layer: a daily streak and a mascot that hatches from an egg and becomes an adult on day 21; each graduation adds a species to a collection (5 species: 2 free, 3 Pro; more added in updates).
- Price: the blocker is free forever with no time limit and no ads. Pro until 14 January 2027 (inclusive): Founder Edition, €5.99 one-time, Pro forever. From 15 January 2027 Pro is a subscription only: €19.99/year or €2.99/month (no lifetime option). Founders keep Pro forever.
- Privacy: no account, no analytics in the app, no server of its own. Purchases are processed by Google Play and validated by RevenueCat. Source code: ${SITE.github}
- Rating on Google Play (as of ${SITE.updated}): ${SITE.rating.value}/5 from ${SITE.rating.count} ratings; 1,000+ downloads.
- Languages: English, Spanish, French, German, Italian, Portuguese.
- Made by ${SITE.founder}, an independent developer in Spain. Contact: ${SITE.email}
- Not affiliated with Meta, Google or ByteDance. Instagram, YouTube, TikTok and Google Play are trademarks of their owners.
- Not to be confused with other products called "Basta" (unrelated auction or nutrition apps).

## Guides (English)
${guides}

## Other languages
${langs}

## About and policies
- [About the developer](${abs(pathFor('en', 'about'))})
- [Privacy policy](${SITE.origin}/privacy.html)
`;
}

function manifest() {
  return JSON.stringify({
    name: 'Basta!',
    short_name: 'Basta!',
    icons: [
      { src: '/img/icon-192.png', sizes: '192x192', type: 'image/png' },
      { src: '/img/icon-512.png', sizes: '512x512', type: 'image/png' },
    ],
    start_url: '/',
    display: 'browser',
    background_color: '#0b0f22',
    theme_color: '#0b0f22',
  });
}

// ---------- write ----------
async function put(rel, data) {
  const f = join(DIST, rel);
  await mkdir(dirname(f), { recursive: true });
  await writeFile(f, data);
}

await rm(DIST, { recursive: true, force: true });
await cp(join(ROOT, 'static'), DIST, { recursive: true });
for (const l of LANGS) {
  const c = content[l];
  await put(`${l}/index.html`, homePage(c));
  for (const g of Object.keys(c.guides)) await put(`${l}/${c.guides[g].slug}/index.html`, guidePage(c, g));
  await put(`${l}/${c.about.slug}/index.html`, aboutPage(c));
}
await put('index.html', rootPage());
await put('404.html', notFound());
await put('privacy.html', privacyPage({ content, LANGS, SITE, css }));
await put('sitemap.xml', sitemap());
await put('robots.txt', robots());
await put('llms.txt', llms());
await put('site.webmanifest', manifest());
console.log('Built', LANGS.length * (2 + Object.keys(content.en.guides).length), 'localized pages into', DIST);
