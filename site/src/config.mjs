// Site-wide facts. Update `rating` and `updated` when they change on Play.
export const LANGS = ['en', 'es', 'fr', 'de', 'it', 'pt'];

export const SITE = {
  origin: 'https://bastareels.com',
  playBase: 'https://play.google.com/store/apps/details?id=app.reelblocker',
  github: 'https://github.com/jose99segura/ReelBlocker',
  email: 'senaprojectai@gmail.com',
  founder: 'Jose Segura',
  // Google Play rating as of 2026-12-02. Must stay accurate: it is in the JSON-LD.
  rating: { value: '4.67', count: 18 },
  published: '2026-12-02',
  updated: '2026-12-02',
  // Optional Search Console / Bing ownership meta tags (build args).
  verify: { google: process.env.GOOGLE_SITE_VERIFICATION || '', bing: process.env.BING_SITE_VERIFICATION || '' },
  // Cookieless Umami. Leave empty to ship without analytics; set at build time
  // through UMAMI_SRC / UMAMI_ID (Docker build args) once the instance exists.
  umami: { src: process.env.UMAMI_SRC || '', id: process.env.UMAMI_ID || '' },
};

/** Every page key that exists in all languages (used for the sitemap). */
export const PAGE_KEYS = (c) => ['home', ...Object.keys(c.guides), 'about'];

/**
 * Play link with an install referrer, so Play Console's store listing reports
 * split visits by utm_source / utm_campaign. campaign = <lang>_<page>_<position>.
 */
export function playUrl(lang, campaign) {
  const ref = encodeURIComponent(`utm_source=landing&utm_medium=web&utm_campaign=${lang}_${campaign}`);
  return `${SITE.playBase}&referrer=${ref}&hl=${lang}`;
}
