// All CSS, inlined into every page (one request less; ~14 KB before gzip).
// System fonts only: no web-font download, no third-party request, no layout shift.
//
// Palette comes from the launcher icon: night navy, the red-orange of the
// cracked "!", warm eggshell. Light/dark follows the OS unless the visitor
// picks one with the header toggle (stored as <html data-theme="...">).
const light = `--bg:#fbf8f3;--bg2:#f4eee5;--surface:#ffffff;--surface2:#f5f0e8;--ink:#121733;--muted:#5c6079;--line:#ebe4d8;--accent:#e5402a;--accent2:#ff8a3d;--violet:#7a5cff;--accent-ink:#fff;--ok:#1f8a4c;--glass:rgba(255,255,255,.72);--shadow:0 1px 2px rgba(18,23,51,.06),0 12px 32px -14px rgba(18,23,51,.22);--blob1:rgba(229,64,42,.14);--blob2:rgba(122,92,255,.14);color-scheme:light`;
const dark = `--bg:#0b0f22;--bg2:#10152c;--surface:#141a33;--surface2:#1a2142;--ink:#f1f0f7;--muted:#a3a8c3;--line:#252c50;--accent:#ff5a3c;--accent2:#ff9a52;--violet:#a48bff;--accent-ink:#0b0f22;--ok:#5fd68f;--glass:rgba(11,15,34,.7);--shadow:0 1px 2px rgba(0,0,0,.4),0 16px 40px -16px rgba(0,0,0,.7);--blob1:rgba(255,90,60,.16);--blob2:rgba(164,139,255,.16);color-scheme:dark`;

export const css = `
:root{${light};--radius:22px}
@media (prefers-color-scheme:dark){:root:not([data-theme=light]){${dark}}}
:root[data-theme=dark]{${dark}}
*{box-sizing:border-box}
[id]{scroll-margin-top:92px}
html{-webkit-text-size-adjust:100%;scroll-behavior:smooth}
body{margin:0;background:var(--bg);color:var(--ink);font:17px/1.65 ui-sans-serif,system-ui,-apple-system,"Segoe UI",Roboto,"Helvetica Neue",Arial,sans-serif;-webkit-font-smoothing:antialiased;overflow-x:hidden}
body::before{content:"";position:fixed;inset:-20vh -10vw auto;height:90vh;z-index:-1;pointer-events:none;background:radial-gradient(40vw 40vh at 80% 20%,var(--blob1),transparent 70%),radial-gradient(45vw 45vh at 10% 0%,var(--blob2),transparent 70%)}
img{max-width:100%;height:auto}
a{color:var(--accent);text-underline-offset:3px}
a:focus-visible,summary:focus-visible,button:focus-visible{outline:3px solid var(--violet);outline-offset:3px;border-radius:8px}
h1,h2,h3{line-height:1.1;letter-spacing:-.025em;margin:0 0 .5em;text-wrap:balance}
h2{font-size:clamp(1.75rem,4.2vw,2.6rem);font-weight:800}
h3{font-size:1.12rem;font-weight:750}
p{margin:0 0 1em;text-wrap:pretty}
code{font-size:.86em;background:var(--surface2);border:1px solid var(--line);padding:.08em .4em;border-radius:7px;word-break:break-word}
.wrap{max-width:1140px;margin:0 auto;padding:0 16px}
.narrow{max-width:780px}
.center{text-align:center}
.small{font-size:.9rem;color:var(--muted)}
.sr{position:absolute;width:1px;height:1px;overflow:hidden;clip:rect(0 0 0 0)}
.skip{position:absolute;left:-999px;top:8px;background:var(--ink);color:var(--bg);padding:8px 12px;border-radius:10px;z-index:9}
.skip:focus{left:8px}
section{padding:72px 0}
.sec-lede{font-size:1.12rem;color:var(--muted);max-width:62ch}
.center .sec-lede,.center p{margin-left:auto;margin-right:auto}
/* header: floating glass pill */
.top{position:sticky;top:10px;z-index:5;padding:0 12px}
.top-in{display:flex;align-items:center;gap:14px;height:60px;max-width:1140px;margin:0 auto;padding:0 10px 0 16px;background:var(--glass);backdrop-filter:saturate(1.6) blur(14px);-webkit-backdrop-filter:saturate(1.6) blur(14px);border:1px solid var(--line);border-radius:999px;box-shadow:var(--shadow)}
.brand{display:flex;align-items:center;gap:8px;text-decoration:none;color:var(--ink);font-weight:900;font-size:1.32rem;letter-spacing:-.04em}
.brand img{width:auto;height:34px}
.brand b,h1 b{color:var(--accent)}
.topnav{display:flex;gap:4px;margin-left:auto}
.topnav a{color:var(--ink);text-decoration:none;font-size:.93rem;font-weight:600;padding:7px 12px;border-radius:999px;opacity:.85}
.topnav a:hover{opacity:1;background:var(--surface2)}
.theme{display:grid;place-items:center;width:40px;height:40px;border-radius:50%;border:1px solid var(--line);background:var(--surface);color:var(--ink);cursor:pointer;padding:0}
.theme:hover{background:var(--surface2)}
.theme .moon{display:none}
:root[data-theme=dark] .theme .sun{display:none}:root[data-theme=dark] .theme .moon{display:block}
@media (prefers-color-scheme:dark){:root:not([data-theme=light]) .theme .sun{display:none}:root:not([data-theme=light]) .theme .moon{display:block}}
.lang{position:relative}
.lang summary{list-style:none;cursor:pointer;display:flex;align-items:center;gap:5px;font-weight:700;font-size:.85rem;height:40px;padding:0 12px;border:1px solid var(--line);border-radius:999px;background:var(--surface)}
.lang summary::-webkit-details-marker{display:none}
.lang-menu{position:absolute;right:0;top:calc(100% + 8px);background:var(--surface);border:1px solid var(--line);border-radius:18px;box-shadow:var(--shadow);padding:6px;display:grid;min-width:160px}
.lang-menu a{padding:9px 12px;border-radius:12px;text-decoration:none;color:var(--ink)}
.lang-menu a:hover,.lang-menu a[aria-current]{background:var(--surface2)}
@media (max-width:820px){.topnav{display:none}.lang{margin-left:auto}}
/* Google Play button */
.play{display:inline-flex;align-items:center;gap:11px;background:#05060a;color:#fff;text-decoration:none;border-radius:16px;padding:10px 20px 10px 15px;border:1px solid rgba(255,255,255,.18);min-height:58px;box-shadow:0 10px 24px -10px rgba(5,6,10,.55);transition:transform .18s,box-shadow .18s}
.play:hover{transform:translateY(-2px);box-shadow:0 16px 30px -12px rgba(5,6,10,.6)}
.play-logo{width:26px;height:28px}
.play span{display:flex;flex-direction:column;line-height:1.1;text-align:left}
.play small{font-size:.66rem;letter-spacing:.06em;opacity:.85}
.play strong{font-size:1.32rem;font-weight:650;letter-spacing:-.01em}
.play-sm{min-height:46px;padding:6px 15px 6px 11px;border-radius:13px}
.play-sm strong{font-size:1.05rem}
.play-sm .play-logo{width:20px;height:22px}
/* hero */
.hero{padding:56px 0 64px}
.hero-in{display:grid;grid-template-columns:1.15fr .85fr;gap:48px;align-items:center}
.eyebrow{display:inline-flex;align-items:center;gap:8px;font-weight:700;font-size:.82rem;letter-spacing:.05em;text-transform:uppercase;color:var(--ink);background:var(--surface);border:1px solid var(--line);padding:6px 14px 6px 10px;border-radius:999px;box-shadow:var(--shadow)}
.eyebrow::before{content:"";width:8px;height:8px;border-radius:50%;background:var(--ok);box-shadow:0 0 0 4px color-mix(in srgb,var(--ok) 22%,transparent)}
.hero h1{font-size:clamp(2.5rem,6.6vw,4.6rem);font-weight:900;letter-spacing:-.045em;line-height:1.02;margin:.45em 0 .35em}
.hl{background:linear-gradient(100deg,var(--accent) 10%,var(--accent2) 90%);-webkit-background-clip:text;background-clip:text;color:transparent}
.lede{font-size:1.2rem;color:var(--muted);max-width:52ch}
.cta-row{display:flex;flex-wrap:wrap;align-items:center;gap:14px 20px;margin:28px 0 16px}
.rating{margin:0;font-size:.95rem;color:var(--muted);font-weight:600}
.founder-hero{display:inline-flex;align-items:center;gap:8px;margin:0 0 16px;font-weight:650;font-size:.93rem;color:var(--ink);background:color-mix(in srgb,var(--accent2) 16%,var(--surface));border:1px solid color-mix(in srgb,var(--accent2) 45%,var(--line));padding:8px 14px;border-radius:14px}
.founder-hero::before{content:"★";color:var(--accent2)}
.chips{list-style:none;padding:0;margin:0 0 14px;display:flex;flex-wrap:wrap;gap:8px}
.chips li{font-size:.86rem;font-weight:600;background:var(--surface);border:1px solid var(--line);padding:6px 12px;border-radius:999px}
.chips li::before{content:"✓ ";color:var(--ok);font-weight:900}
.ios-note{font-size:.85rem;color:var(--muted);margin:0}
.ios-box{display:none;background:var(--surface);border:1px solid var(--line);border-left:4px solid var(--violet);border-radius:16px;padding:14px 16px;font-size:.95rem}
.is-ios .ios-box{display:block}.is-ios .ios-note,.is-ios .hero .cta-row .play{display:none}
@media (max-width:880px){.hero{padding-top:36px}.hero-in{grid-template-columns:1fr;gap:36px}.phone{width:220px;height:440px;border-radius:36px;padding:9px}.screen{border-radius:28px}.post-img{height:160px}}
/* demo phone (pure CSS, 6 s loop) */
.demo{margin:0;display:flex;flex-direction:column;align-items:center;position:relative}
.demo::before{content:"";position:absolute;width:340px;height:340px;top:60px;border-radius:50%;background:radial-gradient(circle,color-mix(in srgb,var(--accent) 30%,transparent),transparent 65%);filter:blur(10px);z-index:-1}
.demo figcaption{font-size:.88rem;color:var(--muted);text-align:center;max-width:34ch;margin-top:16px}
.phone{width:260px;height:520px;border-radius:42px;background:#05060a;padding:10px;box-shadow:0 30px 60px -20px rgba(5,6,20,.55),0 0 0 1px rgba(255,255,255,.08) inset;transform:rotate(-2deg)}
.screen{position:relative;width:100%;height:100%;border-radius:33px;overflow:hidden;background:#fff}
.feed{position:absolute;inset:0;padding:12px;color:#111;font-size:12px}
.feed-bar{display:flex;justify-content:space-between;font-size:14px;margin:16px 2px 10px}
.story-row{display:flex;gap:9px;margin-bottom:12px}
.story-row i{width:40px;height:40px;border-radius:50%;background:conic-gradient(#f9ce34,#ee2a7b,#6228d7,#f9ce34);border:3px solid #fff;box-shadow:0 0 0 1px #ddd}
.post-head{display:flex;align-items:center;gap:8px;margin-bottom:8px}
.post-head i{width:26px;height:26px;border-radius:50%;background:#ddd}
.post-head span,.post-lines span{display:block;height:8px;border-radius:4px;background:#e8e8e8;width:40%}
.post-img{height:200px;border-radius:12px;background:linear-gradient(135deg,#ffd3a5,#fd6585);margin-bottom:10px}
.post-lines span{width:80%;margin-bottom:6px}.post-lines span+span{width:55%}
.reel{position:absolute;inset:0;background:#000;transform:translateY(100%);animation:reel 6s infinite}
.reel-glow{position:absolute;inset:0;background:radial-gradient(circle at 30% 30%,#ff7eb3,transparent 55%),radial-gradient(circle at 70% 75%,#7afcff,transparent 50%),linear-gradient(160deg,#3a1c71,#d76d77 60%,#ffaf7b);animation:pulse 1.2s infinite alternate}
.reel-ui{position:absolute;inset:0;color:#fff}
.reel-title{position:absolute;top:28px;left:16px;font-weight:800;font-size:17px}
.reel-side{position:absolute;right:12px;bottom:90px;display:grid;gap:16px;font-size:20px;text-align:center}
.reel-side i{font-style:normal}
.reel-cap{position:absolute;left:16px;bottom:34px;width:60%}
.reel-cap span{display:block;height:8px;border-radius:4px;background:rgba(255,255,255,.75);margin-bottom:7px}.reel-cap span+span{width:70%}
.toast{position:absolute;left:50%;bottom:28px;transform:translate(-50%,20px);opacity:0;display:flex;align-items:center;gap:7px;background:#121733;color:#fff;font-weight:800;padding:9px 16px 9px 9px;border-radius:999px;font-size:15px;box-shadow:0 8px 20px rgba(0,0,0,.35);animation:toast 6s infinite;white-space:nowrap}
.toast img{border-radius:7px}
.tap{position:absolute;width:38px;height:38px;border-radius:50%;background:rgba(229,64,42,.3);border:2px solid rgba(229,64,42,.85);left:50%;bottom:10px;margin-left:-19px;opacity:0;animation:tap 6s infinite}
@keyframes reel{0%,18%{transform:translateY(100%)}26%,52%{transform:translateY(0)}60%,100%{transform:translateY(100%)}}
@keyframes toast{0%,52%{opacity:0;transform:translate(-50%,20px)}58%,84%{opacity:1;transform:translate(-50%,0)}92%,100%{opacity:0;transform:translate(-50%,20px)}}
@keyframes tap{0%,8%{opacity:0;transform:scale(.6)}12%{opacity:1;transform:scale(1)}20%,100%{opacity:0;transform:scale(1.4)}}
@keyframes pulse{to{filter:saturate(1.6) hue-rotate(25deg)}}
@media (prefers-reduced-motion:reduce){.reel,.toast,.tap,.reel-glow{animation:none}.toast{opacity:1;transform:translate(-50%,0)}html{scroll-behavior:auto}.phone{transform:none}}
/* shared card look */
.answer .wrap,.stat,.steps li,.cards li,.plan,.guide-cards a,details,.species li,.table-wrap,.facts div{background:var(--surface);border:1px solid var(--line);border-radius:var(--radius);box-shadow:var(--shadow)}
/* answer block */
.answer{padding:8px 0}
.answer .wrap{padding:26px 26px;position:relative;overflow:hidden}
.answer .wrap::before{content:"";position:absolute;inset:0 auto 0 0;width:5px;background:linear-gradient(var(--accent),var(--violet))}
.answer h2{font-size:1.3rem}
.answer p{margin:0}
/* stats */
.stats{display:grid;grid-template-columns:repeat(3,1fr);gap:18px;margin-top:30px}
.stat{padding:24px}
.stat-v{font-size:2.5rem;font-weight:900;letter-spacing:-.04em;margin:0 0 4px;line-height:1.05;background:linear-gradient(100deg,var(--accent),var(--accent2));-webkit-background-clip:text;background-clip:text;color:transparent}
.stat-l{margin:0 0 12px}
.stat-s{font-size:.8rem;color:var(--muted);margin:0}
.stat-s a{color:inherit}
@media (max-width:820px){.stats{grid-template-columns:1fr}}
/* steps */
.steps ol{list-style:none;padding:0;margin:30px 0 0;display:grid;grid-template-columns:repeat(3,1fr);gap:18px}
.steps li{padding:26px;transition:transform .18s}
.steps li:hover,.cards li:hover{transform:translateY(-3px)}
.num{display:inline-grid;place-items:center;width:44px;height:44px;border-radius:14px;background:linear-gradient(135deg,var(--accent),var(--accent2));color:#fff;font-weight:900;font-size:1.2rem;margin-bottom:14px;box-shadow:0 8px 18px -8px var(--accent)}
.steps p,.cards p{color:var(--muted);margin:0}
@media (max-width:820px){.steps ol{grid-template-columns:1fr}}
/* app screenshots */
.shot-row{list-style:none;padding:8px 4px 18px;margin:30px 0 6px;display:grid;grid-template-columns:repeat(4,1fr);gap:22px}
.shot-row figure{margin:0;text-align:center}
.shot{border-radius:30px;padding:7px;background:#05060a;box-shadow:0 24px 48px -22px rgba(5,6,20,.6),0 0 0 1px rgba(255,255,255,.08) inset;transition:transform .2s}
.shot img{display:block;width:100%;height:auto;border-radius:24px}
.shot-row li:nth-child(odd) .shot{transform:translateY(14px)}
.shot-row li:hover .shot{transform:translateY(-4px)}
.shot-row figcaption{font-size:.9rem;font-weight:600;color:var(--muted);margin-top:24px;text-wrap:balance}
@media (max-width:820px){.shot-row{display:flex;overflow-x:auto;scroll-snap-type:x mandatory;gap:16px;margin-left:-16px;margin-right:-16px;padding:8px 16px 18px}.shot-row li{flex:0 0 62%;scroll-snap-align:center}.shot-row li:nth-child(odd) .shot{transform:none}}
/* mascot */
.mascot>.wrap{background:linear-gradient(180deg,var(--bg2),transparent);border:1px solid var(--line);border-radius:36px;padding:56px 20px}
.mascot h2,.mascot>.wrap>.sec-lede{text-align:center;margin-left:auto;margin-right:auto}
.stages{list-style:none;padding:0;margin:34px auto;display:grid;grid-template-columns:repeat(4,1fr);gap:12px;max-width:840px}
.stages li{text-align:center;position:relative}
.stages li:not(:last-child)::after{content:"";position:absolute;right:-14%;top:38%;width:28%;height:2px;background:linear-gradient(90deg,transparent,var(--line),transparent)}
.stages img{width:100%;max-width:160px;filter:drop-shadow(0 14px 18px rgba(18,23,51,.28))}
.stages b{display:block}
.stages span{font-size:.85rem;color:var(--muted)}
.species{list-style:none;padding:0;margin:18px auto 14px;display:flex;flex-wrap:wrap;justify-content:center;gap:14px;max-width:840px}
.species li{padding:12px 12px 14px;text-align:center;width:132px;position:relative;transition:transform .18s}
.species li:hover{transform:translateY(-4px) rotate(-1deg)}
.species img{width:96px;height:96px}
.species span{display:block;font-weight:700;font-size:.92rem}
.species em{position:absolute;top:8px;right:8px;font-style:normal;font-size:.68rem;font-weight:800;background:linear-gradient(135deg,var(--violet),var(--accent));color:#fff;border-radius:999px;padding:2px 8px}
/* cards */
.cards{list-style:none;padding:0;margin:28px 0 0;display:grid;grid-template-columns:repeat(3,1fr);gap:18px}
.cards li{padding:24px;transition:transform .18s}
@media (max-width:820px){.cards{grid-template-columns:1fr}}
.priv-box{background:radial-gradient(600px 300px at 100% 0%,rgba(255,90,60,.25),transparent 60%),radial-gradient(500px 300px at 0% 100%,rgba(164,139,255,.25),transparent 60%),#0b0f22;color:#f1f0f7;border-radius:36px;padding:48px 28px;border:1px solid #252c50}
.priv-box .sec-lede,.priv-box .small{color:#b9bdd6}
.priv-box .cards li{background:rgba(255,255,255,.05);border-color:rgba(255,255,255,.12);box-shadow:none}
.priv-box .cards p{color:#c3c7de}
.priv-box a{color:#fff;font-weight:700}
.priv-box .small{margin:22px 0 0}
/* pricing */
.plans{display:grid;grid-template-columns:1fr 1fr;gap:20px;margin-top:30px}
.plan{padding:28px;position:relative}
.plan-pro{border:2px solid transparent;background:linear-gradient(var(--surface),var(--surface)) padding-box,linear-gradient(135deg,var(--accent),var(--violet)) border-box}
.badge{position:absolute;top:-14px;left:24px;background:linear-gradient(135deg,var(--accent),var(--violet));color:#fff;font-weight:800;font-size:.8rem;padding:4px 13px;border-radius:999px;margin:0}
.price{font-size:2.4rem;font-weight:900;letter-spacing:-.04em;margin:0}
.price-sub{color:var(--muted);font-size:.9rem}
.ticks{list-style:none;padding:0;margin:0}
.ticks li{padding:8px 0 8px 30px;position:relative;border-top:1px solid var(--line)}
.ticks li::before{content:"✓";position:absolute;left:4px;color:var(--ok);font-weight:900}
.founder{margin-top:20px;background:color-mix(in srgb,var(--accent2) 14%,var(--surface));border:1px solid color-mix(in srgb,var(--accent2) 45%,var(--line));border-radius:var(--radius);padding:22px 24px;display:flex;align-items:center;gap:18px;flex-wrap:wrap}
.founder p{margin:0;flex:1 1 320px}
@media (max-width:820px){.plans{grid-template-columns:1fr}}
/* compare */
.table-wrap{overflow-x:auto;margin:24px 0 12px}
table{border-collapse:collapse;width:100%;font-size:.95rem}
th,td{padding:13px 16px;text-align:left;border-bottom:1px solid var(--line);vertical-align:top}
tbody tr:last-child th,tbody tr:last-child td{border-bottom:0}
thead th{background:var(--surface2);font-size:.88rem}
.compare td:nth-child(2){font-weight:700;color:var(--ok)}
/* guides */
.guide-cards{list-style:none;padding:0;margin:26px 0 0;display:grid;grid-template-columns:repeat(2,1fr);gap:18px}
.guide-cards li:last-child:nth-child(odd){grid-column:1/-1}
.guide-cards a{display:block;height:100%;padding:24px;text-decoration:none;color:var(--ink);transition:transform .18s,border-color .18s}
.guide-cards a:hover{transform:translateY(-3px);border-color:var(--accent)}
.guide-cards p{color:var(--muted);margin:0 0 8px}
.guide-cards span{color:var(--accent);font-weight:900;font-size:1.3rem}
@media (max-width:820px){.guide-cards{grid-template-columns:1fr}}
/* faq */
details{margin:0 0 10px;box-shadow:none}
.faq summary{cursor:pointer;padding:18px 50px 18px 20px;list-style:none;position:relative}
.faq summary::-webkit-details-marker{display:none}
.faq summary::after{content:"+";position:absolute;right:16px;top:50%;transform:translateY(-50%);width:28px;height:28px;display:grid;place-items:center;border-radius:50%;background:var(--surface2);font-size:1.2rem;color:var(--accent);font-weight:700;transition:transform .2s}
.faq details[open] summary::after{transform:translateY(-50%) rotate(45deg)}
.faq summary h3{margin:0;font-size:1.05rem;display:inline}
.faq details>div{padding:0 20px 8px;color:var(--muted)}
.final .wrap{background:linear-gradient(180deg,var(--bg2),transparent);border:1px solid var(--line);border-radius:36px;padding:48px 20px}
.final img{margin-bottom:6px}
/* footer */
.foot{border-top:1px solid var(--line);padding:48px 0 28px;margin-top:24px;font-size:.95rem;background:var(--bg2)}
.foot-grid{display:grid;grid-template-columns:1.4fr 1fr 1fr;gap:28px}
.foot h2{font-size:1rem;margin-bottom:10px}
.foot ul{list-style:none;padding:0;margin:0}
.foot li{margin:0 0 7px}
.foot a{color:var(--ink)}
.foot p{color:var(--muted)}
.foot-bottom{margin-top:28px;font-size:.85rem;color:var(--muted)}
.foot-bottom p{margin:0 0 6px;color:var(--muted)}
.foot-langs a{color:var(--muted)}
@media (max-width:820px){.foot-grid{grid-template-columns:1fr}}
/* guide article */
.guide{padding-top:36px;padding-bottom:40px}
.guide h1{font-size:clamp(2.1rem,5.6vw,3.2rem);font-weight:900;letter-spacing:-.04em}
.guide h2{font-size:1.6rem;margin-top:1.6em}
.guide section{padding:0}
.crumbs{font-size:.88rem;color:var(--muted);margin-bottom:16px}
.crumbs a{color:var(--muted)}
.meta{color:var(--muted);font-size:.9rem}
.answer-box{background:var(--surface);border:1px solid var(--line);border-radius:var(--radius);padding:22px 24px;margin:24px 0;box-shadow:var(--shadow);position:relative;overflow:hidden}
.answer-box::before{content:"";position:absolute;inset:0 auto 0 0;width:5px;background:linear-gradient(var(--accent),var(--violet))}
.answer-label{font-weight:800;color:var(--accent);text-transform:uppercase;font-size:.78rem;letter-spacing:.07em;margin-bottom:6px}
.toc{background:var(--surface2);border:1px solid var(--line);border-radius:18px;padding:16px 22px;margin:0 0 10px}
.toc p{font-weight:800;margin:0 0 6px}
.toc ol{margin:0;padding-left:1.2em}
.steps-list li{margin-bottom:10px}
.mini{margin:16px 0;font-size:.92rem;background:var(--surface);border:1px solid var(--line);border-radius:16px;overflow:hidden;display:block;overflow-x:auto}
.inline-cta{display:flex;align-items:center;gap:16px;flex-wrap:wrap;background:linear-gradient(135deg,color-mix(in srgb,var(--accent) 10%,var(--surface)),color-mix(in srgb,var(--violet) 10%,var(--surface)));border:1px solid var(--line);border-radius:var(--radius);padding:20px;margin:28px 0}
.inline-cta div{flex:1 1 220px}
.inline-cta p{margin:0 0 4px}
.guide .faq{margin-top:1.6em}
.sources ol{font-size:.9rem}
.more ul{padding-left:1.2em}
.about-img{display:block;margin:0 auto 8px}
.facts dl{display:grid;grid-template-columns:1fr 1fr;gap:10px;margin:0}
.facts div{padding:12px 14px;box-shadow:none}
.facts dt{font-size:.78rem;color:var(--muted);text-transform:uppercase;letter-spacing:.05em}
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
