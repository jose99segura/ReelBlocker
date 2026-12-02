// Pings IndexNow (Bing, which feeds ChatGPT Search and Copilot, plus Yandex,
// Seznam, Naver) with every URL in the live sitemap. Run after a deploy that
// changes content: node tools/indexnow.mjs
// The key file static/<key>.txt must be deployed first.
const KEY = 'd58010e9c1f7914857866b7286a8181e';
const HOST = 'bastareels.com';
const xml = await (await fetch(`https://${HOST}/sitemap.xml`)).text();
const urlList = [...xml.matchAll(/<loc>([^<]+)<\/loc>/g)].map((m) => m[1]);
const res = await fetch('https://api.indexnow.org/indexnow', {
  method: 'POST',
  headers: { 'Content-Type': 'application/json; charset=utf-8' },
  body: JSON.stringify({ host: HOST, key: KEY, keyLocation: `https://${HOST}/${KEY}.txt`, urlList }),
});
console.log('IndexNow', res.status, res.statusText, '-', urlList.length, 'URLs');
