// /privacy.html — the URL Google Play links to. One page, one section per
// language (anchors #en, #es, ...), self-contained so it can also be copied to
// the old GitHub Pages location.
export function privacyPage({ content, LANGS, SITE, css }) {
  const nav = LANGS.map((l) => `<li><a href="#${l}" lang="${l}">${content[l].name}</a></li>`).join('');
  const sections = LANGS.map((l) => {
    const p = content[l].policy;
    return `<section id="${l}" lang="${l}"><h2>Basta! – ${p.h1} (${content[l].name})</h2><p class="small">${p.updated}</p>${p.html}<p class="small"><a href="${SITE.origin}/${l}/">← bastareels.com/${l}/</a></p></section>`;
  }).join('\n');
  return `<!doctype html>
<html lang="en">
<head>
<meta charset="utf-8">
<meta name="viewport" content="width=device-width, initial-scale=1">
<title>Privacy policy – Basta! (Reel Blocker)</title>
<meta name="description" content="Privacy policy of Basta!, the Android app that closes Reels and Shorts. Runs on your device, no account, no analytics, no ads.">
<link rel="canonical" href="${SITE.origin}/privacy.html">
<link rel="icon" href="${SITE.origin}/favicon-48.png">
<style>${css}</style>
</head>
<body>
<main class="wrap narrow policy" style="padding-top:32px;padding-bottom:40px">
<p><a class="brand" href="${SITE.origin}/"><span>Basta<b>!</b></span></a></p>
<h1>Basta! – Privacy policy</h1>
<ul class="langs">${nav}</ul>
${sections}
</main>
</body>
</html>
`;
}
