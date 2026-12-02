// All CSS, inlined into every page (one request less; the whole sheet is ~9 KB).
// System fonts only: no web-font download, no layout shift.
export const css = `
:root{--bg:#f7f4ff;--surface:#fff;--surface2:#efe9ff;--ink:#1a1a2e;--muted:#5b5670;--line:#e2dbf5;--accent:#6d4aff;--accent-ink:#fff;--red:#dc2626;--hl:#ffd84d;--ok:#2e7d32;--shadow:0 10px 30px -12px rgba(52,30,120,.25);--radius:20px;color-scheme:light dark}
@media (prefers-color-scheme:dark){:root{--bg:#16131f;--surface:#211c2e;--surface2:#2a2340;--ink:#f3f0fa;--muted:#b3abc7;--line:#3a3150;--accent:#a68bff;--accent-ink:#16131f;--hl:#ffd84d;--shadow:0 10px 30px -12px rgba(0,0,0,.6)}}
*{box-sizing:border-box}
[id]{scroll-margin-top:76px}
html{-webkit-text-size-adjust:100%;scroll-behavior:smooth}
body{margin:0;background:var(--bg);color:var(--ink);font:17px/1.6 system-ui,-apple-system,"Segoe UI",Roboto,"Helvetica Neue",Arial,sans-serif}
img{max-width:100%;height:auto}
a{color:var(--accent)}
a:focus-visible,summary:focus-visible,button:focus-visible{outline:3px solid var(--accent);outline-offset:3px;border-radius:6px}
h1,h2,h3{line-height:1.15;letter-spacing:-.02em;margin:0 0 .5em}
h2{font-size:clamp(1.6rem,4vw,2.3rem);font-weight:850}
h3{font-size:1.15rem}
p{margin:0 0 1em}
code{font-size:.88em;background:var(--surface2);padding:.1em .35em;border-radius:6px;word-break:break-word}
.wrap{max-width:1120px;margin:0 auto;padding:0 16px}
.narrow{max-width:760px}
.center{text-align:center}
.small{font-size:.9rem;color:var(--muted)}
.sr{position:absolute;width:1px;height:1px;overflow:hidden;clip:rect(0 0 0 0)}
.skip{position:absolute;left:-999px;top:8px;background:var(--ink);color:var(--bg);padding:8px 12px;border-radius:8px;z-index:9}
.skip:focus{left:8px}
section{padding:64px 0}
.sec-lede{font-size:1.1rem;color:var(--muted);max-width:62ch}
.center .sec-lede,.center p{margin-left:auto;margin-right:auto}
/* header */
.top{position:sticky;top:0;z-index:5;background:color-mix(in srgb,var(--bg) 88%,transparent);backdrop-filter:blur(10px);border-bottom:1px solid var(--line)}
.top-in{display:flex;align-items:center;gap:16px;height:60px}
.brand{display:flex;align-items:center;gap:8px;text-decoration:none;color:var(--ink);font-weight:900;font-size:1.3rem;letter-spacing:-.03em}
.brand img{border-radius:9px}
.brand b,h1 b{color:var(--red)}
.topnav{display:flex;gap:18px;margin-left:auto}
.topnav a{color:var(--ink);text-decoration:none;font-size:.95rem;font-weight:600;opacity:.85}
.topnav a:hover{opacity:1;color:var(--accent)}
.lang{position:relative}
.lang summary{list-style:none;cursor:pointer;display:flex;align-items:center;gap:4px;font-weight:700;font-size:.85rem;padding:6px 10px;border:1px solid var(--line);border-radius:999px;background:var(--surface)}
.lang summary::-webkit-details-marker{display:none}
.lang-menu{position:absolute;right:0;top:calc(100% + 6px);background:var(--surface);border:1px solid var(--line);border-radius:14px;box-shadow:var(--shadow);padding:6px;display:grid;min-width:150px}
.lang-menu a{padding:8px 12px;border-radius:9px;text-decoration:none;color:var(--ink)}
.lang-menu a:hover,.lang-menu a[aria-current]{background:var(--surface2)}
@media (max-width:760px){.topnav{display:none}.lang{margin-left:auto}}
/* play button */
.play{display:inline-flex;align-items:center;gap:10px;background:#000;color:#fff;text-decoration:none;border-radius:12px;padding:9px 18px 9px 14px;border:1px solid #444;min-height:56px;transition:transform .15s}
.play:hover{transform:translateY(-2px)}
.play-logo{width:26px;height:28px}
.play span{display:flex;flex-direction:column;line-height:1.1;text-align:left}
.play small{font-size:.66rem;letter-spacing:.06em}
.play strong{font-size:1.3rem;font-weight:600;letter-spacing:-.01em}
.play-sm{min-height:46px;padding:6px 14px 6px 11px}
.play-sm strong{font-size:1.05rem}
.play-sm .play-logo{width:20px;height:22px}
/* hero */
.hero{padding:40px 0 56px;background:radial-gradient(1200px 500px at 85% 10%,color-mix(in srgb,var(--accent) 18%,transparent),transparent 60%)}
.hero-in{display:grid;grid-template-columns:1.1fr .9fr;gap:40px;align-items:center}
.eyebrow{display:inline-block;font-weight:700;font-size:.85rem;letter-spacing:.04em;text-transform:uppercase;color:var(--accent);background:var(--surface2);padding:4px 12px;border-radius:999px}
.hero h1{font-size:clamp(2.3rem,6.2vw,4rem);font-weight:900;letter-spacing:-.04em;margin:.4em 0 .35em}
.hl{background:linear-gradient(transparent 62%,color-mix(in srgb,var(--hl) 70%,transparent) 62%);padding:0 .05em}
@media (prefers-color-scheme:dark){.hl{background:linear-gradient(transparent 62%,rgba(166,139,255,.42) 62%)}}
.lede{font-size:1.2rem;color:var(--muted);max-width:52ch}
.cta-row{display:flex;flex-wrap:wrap;align-items:center;gap:14px 20px;margin:24px 0 18px}
.rating{margin:0;font-size:.95rem;color:var(--muted)}

.chips{list-style:none;padding:0;margin:0 0 12px;display:flex;flex-wrap:wrap;gap:8px}
.chips li{font-size:.88rem;font-weight:600;background:var(--surface);border:1px solid var(--line);padding:5px 12px;border-radius:999px}
.chips li::before{content:"✓ ";color:var(--ok)}
.ios-note{font-size:.85rem;color:var(--muted);margin:0}
.ios-box{display:none;background:var(--surface);border:2px solid var(--accent);border-radius:16px;padding:14px 16px;font-size:.95rem}
.is-ios .ios-box{display:block}.is-ios .ios-note,.is-ios .hero .cta-row .play{display:none}
.founder-hero{display:inline-block;margin:0 0 14px;font-weight:700;font-size:.95rem;background:color-mix(in srgb,var(--hl) 35%,var(--surface));border:1px solid color-mix(in srgb,var(--hl) 70%,var(--line));padding:6px 12px;border-radius:12px}
@media (max-width:860px){.hero-in{grid-template-columns:1fr;gap:28px}.hero{padding-top:24px}.phone{width:210px;height:420px;border-radius:34px;padding:8px}.screen{border-radius:27px}.post-img{height:150px}}
/* demo phone (pure CSS animation, 6s loop) */
.demo{margin:0;display:flex;flex-direction:column;align-items:center}
.demo figcaption{font-size:.88rem;color:var(--muted);text-align:center;max-width:34ch;margin-top:14px}
.phone{width:250px;height:500px;border-radius:40px;background:#0e0c14;padding:10px;box-shadow:var(--shadow),0 0 0 2px #2b2638 inset}
.screen{position:relative;width:100%;height:100%;border-radius:31px;overflow:hidden;background:#fff}
.feed{position:absolute;inset:0;padding:12px;color:#111;font-size:12px}
.feed-bar{display:flex;justify-content:space-between;font-size:14px;margin:14px 2px 10px}
.story-row{display:flex;gap:9px;margin-bottom:12px}
.story-row i{width:40px;height:40px;border-radius:50%;background:conic-gradient(#f9ce34,#ee2a7b,#6228d7,#f9ce34);border:3px solid #fff;box-shadow:0 0 0 1px #ddd}
.post-head{display:flex;align-items:center;gap:8px;margin-bottom:8px}
.post-head i{width:26px;height:26px;border-radius:50%;background:#ddd}
.post-head span,.post-lines span{display:block;height:8px;border-radius:4px;background:#e5e5e5;width:40%}
.post-img{height:190px;border-radius:10px;background:linear-gradient(135deg,#ffd3a5,#fd6585);margin-bottom:10px}
.post-lines span{width:80%;margin-bottom:6px}.post-lines span+span{width:55%}
.reel{position:absolute;inset:0;background:#000;transform:translateY(100%);animation:reel 6s infinite}
.reel-glow{position:absolute;inset:0;background:radial-gradient(circle at 30% 30%,#ff7eb3,transparent 55%),radial-gradient(circle at 70% 75%,#7afcff,transparent 50%),linear-gradient(160deg,#3a1c71,#d76d77 60%,#ffaf7b);filter:saturate(1.2);animation:pulse 1.2s infinite alternate}
.reel-ui{position:absolute;inset:0;color:#fff}
.reel-title{position:absolute;top:26px;left:16px;font-weight:800;font-size:17px}
.reel-side{position:absolute;right:12px;bottom:90px;display:grid;gap:16px;font-style:normal;font-size:20px;text-align:center}
.reel-side i{font-style:normal}
.reel-cap{position:absolute;left:16px;bottom:34px;width:60%}
.reel-cap span{display:block;height:8px;border-radius:4px;background:rgba(255,255,255,.75);margin-bottom:7px}.reel-cap span+span{width:70%}
.toast{position:absolute;left:50%;bottom:28px;transform:translate(-50%,20px);opacity:0;display:flex;align-items:center;gap:7px;background:#1a1a2e;color:#fff;font-weight:800;padding:9px 15px 9px 9px;border-radius:999px;font-size:15px;box-shadow:0 8px 20px rgba(0,0,0,.35);animation:toast 6s infinite;white-space:nowrap}
.toast img{border-radius:6px}
.tap{position:absolute;width:38px;height:38px;border-radius:50%;background:rgba(109,74,255,.35);border:2px solid rgba(109,74,255,.8);left:50%;bottom:10px;margin-left:-19px;opacity:0;animation:tap 6s infinite}
@keyframes reel{0%,18%{transform:translateY(100%)}26%,52%{transform:translateY(0)}60%,100%{transform:translateY(100%)}}
@keyframes toast{0%,52%{opacity:0;transform:translate(-50%,20px)}58%,84%{opacity:1;transform:translate(-50%,0)}92%,100%{opacity:0;transform:translate(-50%,20px)}}
@keyframes tap{0%,8%{opacity:0;transform:scale(.6)}12%{opacity:1;transform:scale(1)}20%,100%{opacity:0;transform:scale(1.4)}}
@keyframes pulse{to{filter:saturate(1.6) hue-rotate(25deg)}}
@media (prefers-reduced-motion:reduce){.reel,.toast,.tap,.reel-glow{animation:none}.toast{opacity:1;transform:translate(-50%,0)}html{scroll-behavior:auto}}
/* answer block */
.answer{padding:28px 0 8px}
.answer .wrap{background:var(--surface);border:1px solid var(--line);border-radius:var(--radius);padding:24px 22px}
.answer h2{font-size:1.3rem}
.answer p{margin:0}
/* stats */
.stats{display:grid;grid-template-columns:repeat(3,1fr);gap:18px;margin-top:28px}
.stat{background:var(--surface);border:1px solid var(--line);border-radius:var(--radius);padding:22px}
.stat-v{font-size:2.3rem;font-weight:900;letter-spacing:-.03em;color:var(--accent);margin:0 0 4px;line-height:1.1}
.stat-l{margin:0 0 10px}
.stat-s{font-size:.8rem;color:var(--muted);margin:0}
.stat-s a{color:inherit}
@media (max-width:760px){.stats{grid-template-columns:1fr}}
/* steps */
.steps ol{list-style:none;padding:0;margin:28px 0 0;display:grid;grid-template-columns:repeat(3,1fr);gap:18px}
.steps li{background:var(--surface);border:1px solid var(--line);border-radius:var(--radius);padding:24px;position:relative}
.num{display:inline-grid;place-items:center;width:40px;height:40px;border-radius:12px;background:var(--accent);color:var(--accent-ink);font-weight:900;font-size:1.2rem;margin-bottom:12px}
@media (max-width:760px){.steps ol{grid-template-columns:1fr}}
/* mascot */
.mascot{background:var(--surface2)}
.mascot h2,.mascot>.wrap>.sec-lede{text-align:center;margin-left:auto;margin-right:auto}
.stages{list-style:none;padding:0;margin:32px auto;display:grid;grid-template-columns:repeat(4,1fr);gap:12px;max-width:820px;counter-reset:s}
.stages li{text-align:center;position:relative}
.stages li:not(:last-child)::after{content:"→";position:absolute;right:-12px;top:34%;color:var(--muted);font-size:1.4rem}
.stages img{width:100%;max-width:160px;filter:drop-shadow(0 10px 14px rgba(40,20,90,.25))}
.stages b{display:block}
.stages span{font-size:.85rem;color:var(--muted)}
.species{list-style:none;padding:0;margin:18px auto 14px;display:flex;flex-wrap:wrap;justify-content:center;gap:14px;max-width:820px}
.species li{background:var(--surface);border:1px solid var(--line);border-radius:18px;padding:10px 12px 12px;text-align:center;width:130px;position:relative}
.species img{width:96px;height:96px}
.species span{display:block;font-weight:700;font-size:.92rem}
.species em{position:absolute;top:8px;right:8px;font-style:normal;font-size:.7rem;font-weight:800;background:var(--accent);color:var(--accent-ink);border-radius:999px;padding:1px 7px}
/* cards */
.cards{list-style:none;padding:0;margin:26px 0 0;display:grid;grid-template-columns:repeat(3,1fr);gap:18px}
.cards li{background:var(--surface);border:1px solid var(--line);border-radius:var(--radius);padding:22px}
.cards p{margin:0;color:var(--muted)}
@media (max-width:760px){.cards{grid-template-columns:1fr}}
.priv-box{background:var(--ink);color:var(--bg);border-radius:28px;padding:40px 28px}
.priv-box .sec-lede,.priv-box .small{color:color-mix(in srgb,var(--bg) 75%,transparent)}
.priv-box .cards li{background:color-mix(in srgb,var(--bg) 8%,transparent);border-color:color-mix(in srgb,var(--bg) 18%,transparent)}
.priv-box .cards p{color:color-mix(in srgb,var(--bg) 78%,transparent)}
.priv-box a{color:inherit;font-weight:700}
.priv-box .small{margin:20px 0 0}
/* pricing */
.plans{display:grid;grid-template-columns:1fr 1fr;gap:18px;margin-top:28px}
.plan{background:var(--surface);border:1px solid var(--line);border-radius:var(--radius);padding:26px;position:relative}
.plan-pro{border:2px solid var(--accent)}
.badge{position:absolute;top:-13px;left:22px;background:var(--accent);color:var(--accent-ink);font-weight:800;font-size:.8rem;padding:3px 12px;border-radius:999px;margin:0}
.price{font-size:2.2rem;font-weight:900;letter-spacing:-.03em;margin:0}
.price-sub{color:var(--muted);font-size:.9rem}
.ticks{list-style:none;padding:0;margin:0}
.ticks li{padding:6px 0 6px 28px;position:relative;border-top:1px solid var(--line)}
.ticks li::before{content:"✓";position:absolute;left:4px;color:var(--ok);font-weight:900}
.founder{margin-top:20px;background:color-mix(in srgb,var(--hl) 28%,var(--surface));border:1px solid color-mix(in srgb,var(--hl) 60%,var(--line));border-radius:var(--radius);padding:20px 22px;display:flex;align-items:center;gap:18px;flex-wrap:wrap}
.founder p{margin:0;flex:1 1 320px}
@media (max-width:760px){.plans{grid-template-columns:1fr}}
/* compare */
.table-wrap{overflow-x:auto;margin:22px 0 10px;border:1px solid var(--line);border-radius:16px;background:var(--surface)}
table{border-collapse:collapse;width:100%;font-size:.95rem}
th,td{padding:12px 14px;text-align:left;border-bottom:1px solid var(--line);vertical-align:top}
tbody tr:last-child th,tbody tr:last-child td{border-bottom:0}
thead th{background:var(--surface2);font-size:.9rem}
.compare td:nth-child(2){font-weight:700;color:var(--ok)}
@media (prefers-color-scheme:dark){.compare td:nth-child(2){color:#7bd88f}}
/* guides */
.guide-cards{list-style:none;padding:0;margin:24px 0 0;display:grid;grid-template-columns:repeat(3,1fr);gap:18px}
.guide-cards a{display:block;height:100%;background:var(--surface);border:1px solid var(--line);border-radius:var(--radius);padding:22px;text-decoration:none;color:var(--ink);transition:transform .15s,border-color .15s}
.guide-cards a:hover{transform:translateY(-3px);border-color:var(--accent)}
.guide-cards p{color:var(--muted);margin:0 0 8px}
.guide-cards span{color:var(--accent);font-weight:900;font-size:1.3rem}
@media (max-width:760px){.guide-cards{grid-template-columns:1fr}}
/* faq */
details{background:var(--surface);border:1px solid var(--line);border-radius:16px;margin:0 0 10px}
.faq summary{cursor:pointer;padding:16px 46px 16px 18px;list-style:none;position:relative}
.faq summary::-webkit-details-marker{display:none}
.faq summary::after{content:"+";position:absolute;right:18px;top:12px;font-size:1.5rem;color:var(--accent);font-weight:700}
.faq details[open] summary::after{content:"–"}
.faq summary h3{margin:0;font-size:1.05rem;display:inline}
.faq details>div{padding:0 18px 6px;color:var(--muted)}
.final img{margin-bottom:6px}
/* footer */
.foot{border-top:1px solid var(--line);padding:44px 0 26px;margin-top:20px;font-size:.95rem}
.foot-grid{display:grid;grid-template-columns:1.4fr 1fr 1fr;gap:28px}
.foot h2{font-size:1rem;margin-bottom:10px}
.foot ul{list-style:none;padding:0;margin:0}
.foot li{margin:0 0 6px}
.foot a{color:var(--ink)}
.foot p{color:var(--muted)}
.foot-bottom{margin-top:26px;font-size:.85rem;color:var(--muted)}
.foot-bottom p{margin:0 0 6px;color:var(--muted)}
.foot-langs a{color:var(--muted)}
@media (max-width:760px){.foot-grid{grid-template-columns:1fr}}
/* guide article */
.guide{padding-top:28px;padding-bottom:40px}
.guide h1{font-size:clamp(2rem,5.5vw,3rem);font-weight:900;letter-spacing:-.035em}
.guide h2{font-size:1.55rem;margin-top:1.6em}
.guide section{padding:0}
.crumbs{font-size:.88rem;color:var(--muted);margin-bottom:14px}
.crumbs a{color:var(--muted)}
.meta{color:var(--muted);font-size:.9rem}
.answer-box{background:var(--surface);border:2px solid var(--accent);border-radius:var(--radius);padding:20px 22px;margin:22px 0}
.answer-label{font-weight:800;color:var(--accent);text-transform:uppercase;font-size:.8rem;letter-spacing:.06em;margin-bottom:6px}
.toc{background:var(--surface2);border-radius:16px;padding:16px 20px;margin:0 0 10px}
.toc p{font-weight:800;margin:0 0 6px}
.toc ol{margin:0;padding-left:1.2em}
.steps-list li{margin-bottom:10px}
.mini{margin:14px 0;font-size:.92rem;background:var(--surface);border:1px solid var(--line);border-radius:12px;overflow:hidden;display:block;overflow-x:auto}
.inline-cta{display:flex;align-items:center;gap:16px;flex-wrap:wrap;background:var(--surface2);border-radius:var(--radius);padding:18px;margin:26px 0}
.inline-cta div{flex:1 1 220px}
.inline-cta p{margin:0}
.guide .faq{margin-top:1.6em}
.sources ol{font-size:.9rem}
.more ul{padding-left:1.2em}
.about-img{display:block;margin:0 auto 8px}
.facts dl{display:grid;grid-template-columns:1fr 1fr;gap:10px;margin:0}
.facts div{background:var(--surface);border:1px solid var(--line);border-radius:14px;padding:12px 14px}
.facts dt{font-size:.8rem;color:var(--muted);text-transform:uppercase;letter-spacing:.05em}
.facts dd{margin:2px 0 0;font-weight:700}
@media (max-width:560px){.facts dl{grid-template-columns:1fr}}
/* root & 404 */
.root-pick{padding:80px 16px}
.root-pick h1{font-size:3rem;font-weight:900}
.pick{list-style:none;padding:0;display:flex;flex-wrap:wrap;justify-content:center;gap:10px}
.pick a{display:block;padding:10px 18px;border:1px solid var(--line);background:var(--surface);border-radius:999px;text-decoration:none;color:var(--ink);font-weight:700}
/* privacy policy */
.policy section{padding:28px 0;border-top:1px solid var(--line)}
.policy h2{font-size:1.6rem}
.policy h3{margin-top:1.2em}
.policy .langs{display:flex;flex-wrap:wrap;gap:8px;list-style:none;padding:0}
.policy .langs a{display:block;padding:6px 14px;border:1px solid var(--line);border-radius:999px;background:var(--surface);text-decoration:none}
`.replace(/\n/g, '');
