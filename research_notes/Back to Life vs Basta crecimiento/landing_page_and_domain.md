# Landing page and domain for Basta! (traffic and install channel)

Research date: 2026-12-02. Read-only: nothing registered or bought. Domain availability was checked with public RDAP registry lookups (Google Registry for .app, Verisign for .com/.net, Identity Digital for .io/.fyi). An RDAP 404 means "not registered" at that moment. It does not mean "standard price", because premium status was not checked.

## 1. Audit of the current page, and what it should contain to convert social and search visitors into Play installs

### Takeaway
The current page cannot convert anyone. It is Spanish-only and has no link to Google Play, no screenshot, no meta description, no Open Graph tags, no hreflang and no analytics. Its only links go to the privacy policy and the GitHub source. Comparable apps (one sec, Opal) use a fixed pattern: an outcome-based hero, a store button above the fold, a numeric proof point, feature blocks with screenshots, press/science/testimonial proof, an FAQ and a footer full of "how to block X" SEO links. Basta! can copy that pattern at small scale.

### Cited Findings
- The local source `C:\Personal Dev\ReelBlocker\docs\index.html` is about 60 lines, with `lang="es"`. Its title is "Basta! — Reel Blocker" and it has no `<meta name="description">`, no og:/twitter: tags and no hreflang. Visible content is a logo, the wordmark, "Reel Blocker", the tagline "Basta! de Reels infinitos. Recupera tu atención.", and two links: "Política de privacidad" (privacy.html) and "Código fuente" (GitHub). The footer reads "© 2026 · Hecha contra el scroll infinito." There is no Google Play link or badge. — local file (read directly)
- The live page shows the same text and the same two links. No analytics script was detected. — [Live page](https://jose99segura.github.io/ReelBlocker/)
- **one sec** has the hero "Cut your screen time in half" / "Rewire your brain to hate scrolling." with an App Store button and an "Other devices →" link. Below that come numeric proof (3,000 years saved weekly, 57% fewer app openings, a live counter of years saved), "Approved by science" (peer-reviewed studies with Max-Planck/Heidelberg, a PNAS link), an Ali Abdaal testimonial ("This free app saves me 21 hours every month"), press logos (NYT Wirecutter, WSJ, TIME, The Verge, among others), "over 100K 5-star reviews", a "Why one sec" block that names privacy (on-device logic, no data selling), an FAQ, and footer links to blog, research and Android setup tutorials. — [one sec](https://one-sec.app/)
- **Opal** has the hero "Attention on autopilot." / "Opal protects your focus automatically, so you can make technology work for you, not against you." It has a "Try for free" CTA plus App Store, Google Play and Mac badges, and a "4.8 rating from 200k+ ratings" with an Apple Design Award mark and a launch video. It opens with a statistic (5–6 h/day on the phone). Each feature block has screenshots, including "Focus Gems", a gamified badge system comparable to Basta's mascot collection. Results stats follow (1h 23m saved per day; a survey of more than 300,000 users), then tweet-linked testimonials, a press wall, and a closing CTA to a quiz. The footer has "Learn" SEO links such as "How to block Instagram/TikTok…". It is available in English and French (/fr). — [Opal](https://opalapp.com/)
- Opal's old domain opal.so redirects with a 301 to opalapp.com, so a leading competitor moved to a "<brand>app.com" domain. — [opal.so redirect](https://www.opal.so/)
- **"Back to Life"**: the only match found is "BACKTOLIFE — USE SOCIAL MEDIA WITH CONTROL", an iOS App Store app that opens social networks through their web versions with filters to hide Reels/Shorts/Explore. No Android listing was found. Android Reels/Shorts blockers in the same niche include Focsy, Scrolless (open source; covers IG, YT, FB Reels and Snapchat), Decafly, AppBlock and "Sane Scrolling". — [App Store BackToLife](https://apps.apple.com/us/app/id6759272654); [Focsy](https://play.google.com/store/apps/details?id=com.focsy); [Scrolless](https://play.google.com/store/apps/details?id=com.scrolless.app); [AppBlock blog](https://appblock.app/block-reels-shorts-stories-and-spotlight-on-android-with-appblock/); [Android Authority](https://www.androidauthority.com/sane-scrolling-app-block-shorts-videos-3504155)

### Inferences
- **Priority 0 (minutes, before any redesign):** add a Google Play badge linking to `https://play.google.com/store/apps/details?id=app.reelblocker&referrer=utm_source%3Dlanding%26utm_medium%3Dweb%26utm_campaign%3D<locale>_hero`. Also add a meta description, og:image (mascot plus wordmark) and og:title. Right now every social-bio click dead-ends.
- **Recommended section order**, adapted from one sec/Opal to Basta's assets:
  1. Hero: an outcome headline plus the mechanism in one line, e.g. "Close Reels and Shorts automatically. Keep Instagram and YouTube." Add the Play badge, "Free · no ads · no account", and a phone mockup or a 5–10 s looping video of a Reel being exited automatically. The auto-exit is the "aha" moment and is more persuasive than any copy.
  2. The problem stat (time lost to short video), in Opal's opening-stat style.
  3. How it works in 3 steps: install, enable the accessibility service, open Instagram and watch the Reel close.
  4. The mascot/streak/Pokédex block. This is the differentiator against Focsy/Scrolless-style utilitarian blockers and is comparable to Opal's "Focus Gems".
  5. "Who it is for": ADHD, anxiety, self-control around short video. This matches the Play positioning that `isAccessibilityTool` must defend, so the landing should repeat it.
  6. Privacy block: no server, no account, on-device, open-source code. one sec uses privacy as a selling point, and Basta's architecture ("no server") makes this claim strong and true.
  7. Social proof: Play rating and install count (when they look good), Play review quotes, user counts. Skip invented press.
  8. Free vs Pro table, including the Founder offer until 2027-01-01. One honest deadline is a CTA hook that already exists.
  9. FAQ, which doubles as SEO: "Does it block the whole app?", "Does it work on Samsung/Xiaomi?", "Why accessibility permission?", "Does it work with ReVanced?".
  10. Footer: language switcher, privacy, "How to block Reels on…" guide links (Opal does this).
- Do not say "iPhone": the app is Android-only. Visitors on iOS need a short note, ideally with an email/waitlist field, so the click is not wasted.
- The GitHub "source code" link is a trust asset (an accessibility permission feels scary). Keep it in the privacy block, not as a primary CTA.

### Gaps
- Brick, ScreenZen and Clearspace pages were not fetched (tool budget). The one sec and Opal pattern is likely representative but is not confirmed for those three.
- No conversion-rate benchmarks for app landing pages were found.

## 2. Which keywords have real search volume in FR/ES/IT/EN/IN, and can a small site rank for them?

### Takeaway
No public source gave volume numbers for the target keywords. Volume has to be pulled from Google Keyword Planner or Semrush's free checker (5 checks/day). The SERPs themselves show a clear opening. English "block instagram reels" results are dominated by small indie-app blogs (proof that small sites rank). French, Italian and Spanish results are dominated by generic, off-intent content farms (EaseUS, CapCut tutorials about deleting your own Reels). No Android app answers the intent in those languages, which is a gap Basta can fill with localized guides.

### Cited Findings
- The search did not return any public volume figure for "block instagram reels" or "doomscrolling". Semrush's free Keyword Search Volume Checker returns monthly volume and difficulty, limited to 5 checks per day. Semrush suggests targeting keyword difficulty under 50. — [Semrush free checker](https://sv.semrush.com/free-tools/keyword-search-volume-checker); [Semrush Keyword Overview](https://www.semrush.com/info)
- English SERP for "block instagram reels": the results are how-to posts from small app makers (usefella.com, curbox.app, thespoolapp.com, fluidfriction.app, scrollguard.app, blockp.io), mostly iPhone-focused, plus a low-quality clrn.org page. — [usefella](https://usefella.com/block-instagram-reels-iphone/); [curbox](https://curbox.app/block-instagram-reels/); [scrollguard](https://scrollguard.app/blog/how-to-block-instagram-reels); [fluidfriction](https://fluidfriction.app/blog/how-to-block-instagram-reels-iphone); [thespoolapp](https://www.thespoolapp.com/focus-web/instagram-without-reels)
- Curbox also has "How to block Instagram on Android, six different ways", which shows the Android-specific long-tail angle is used by competitors. — [curbox Android](https://curbox.app/block-instagram-on-android/)
- French SERP for "désactiver les reels instagram application android": results include a CapCut guide (suggesting installing an old Instagram APK), Firefox add-ons (NoReel, Reels Off, No More Reels) that only work on the web, an iOS-only paid app "Pas de Reels pour Instagram" (1,99 €), and EaseUS screen-recorder pages in DE/IT/PT-BR. No Android-app solution ranks. — [CapCut FR](https://www.capcut.com/fr-fr/resource/how-to-remove-reels-from-instagram); [NoReel Firefox](https://addons.mozilla.org/fr/firefox/addon/noreel/); [Pas de Reels (App Store FR)](https://apps.apple.com/fr/app/id6752605548); [EaseUS IT](https://recorder.easeus.com/it/screen-recording-tips/come-disattivare-i-reel-su-instagram.html); [EaseUS DE](https://recorder.easeus.com/de/bildschirm-aufnehmen/reels-bei-instagram-ausschalten.html)
- Spanish results for the same intent include androidphoria.com and marketing4ecommerce.net "cómo desactivar/ocultar Reels". — [androidphoria](https://androidphoria.com/tutoriales/como-desactivar-reels-instagram); [marketing4ecommerce](https://marketing4ecommerce.net/como-ocultar-reels/)
- Instagram has no native switch to turn off the Reels tab. — [curbox](https://curbox.app/block-instagram-reels/); [CapCut FR](https://www.capcut.com/fr-fr/resource/how-to-remove-reels-from-instagram)
- one sec has its own Android help article "Remove In-App Distractions (Reels, Shorts, …)", which ranks for this query. Big players are targeting the Android Reels intent. — [one sec tutorial](https://tutorials.one-sec.app/en/articles/4071170)
- Google Play now reports UTM source/campaign in store listing reports. That is the way to measure which landing pages and keywords actually produce installs, rather than guessing volume (see section 4). — [Play Console Help](https://support.google.com/googleplay/android-developer/answer/9859173?hl=en)

### Inferences
- **Content plan (prioritized):**
  1. One "pillar" guide per language, each answering "how to turn off/block Reels on Android": FR "Comment désactiver les Reels Instagram sur Android", IT "Come disattivare i Reel su Instagram (Android)", ES "Cómo bloquear/quitar los Reels de Instagram en Android", EN "How to block Instagram Reels on Android (keep DMs)". Be honest that there is no native switch, cover the workarounds (old APK = unsafe, web version, Firefox add-ons) and present Basta as the in-app solution. This is exactly the content the off-intent pages fail to deliver.
  2. The same for YouTube Shorts ("désactiver YouTube Shorts", "disattivare Shorts", "quitar Shorts YouTube") and TikTok/Facebook Reels.
  3. Light programmatic pages: "Block Reels on Samsung / Xiaomi (HyperOS) / Oppo / Realme / OnePlus". These are useful because they also explain OEM battery-optimization settings that kill accessibility services, which is a real support need (onboarding already has a battery step). Use a template plus per-OEM unique instructions and screenshots, about 5 brands × 6 languages. Do not create thin doorway pages; each needs real OEM-specific steps.
  4. Intent and positioning pages: "Doomscrolling / ADHD and short videos" (FR: "arrêter de scroller", ES: "dejar de hacer scroll", IT: "smettere di scrollare"). These are likely higher volume and harder. Treat them as second wave.
  5. Comparison pages ("Basta vs one sec / Opal / ScreenZen on Android"). These are low volume but high intent.
- **India**: English pages cover it. India is a big Android market where YouTube Shorts and Instagram Reels dominate (TikTok is banned there). EN "block YouTube Shorts Android" is probably the best English-language target for IN. This needs volume confirmation.
- Can a small site rank? For long-tail Android how-to queries in FR/IT/ES, probably yes, given the weak, off-intent competition observed. For head terms like "doomscrolling", unlikely in the short term.
- A quick validation step before writing: run the ~15 seed keywords per locale through Google Keyword Planner (free with a Google Ads account, which the developer appears to have for Meta/ads work; verify) or Semrush's free checker (5/day). Check Google Trends for FR/IT/ES seasonality.

### Gaps
- **No search volume or difficulty numbers were found** for any of the requested keywords in any market. Public pages do not expose them. They must be pulled manually from Keyword Planner, Semrush or Ahrefs.
- Google Trends could not be queried programmatically in this session.
- Italian and Spanish SERPs were only partially sampled through the FR query's mixed results.

## 3. Multilingual setup and privacy-respecting analytics

### Takeaway
Use one URL per language (`/en/`, `/es/`, `/fr/`, `/de/`, `/it/`, `/pt/`), each with a full reciprocal hreflang set plus `x-default` pointing to `/en/` or a language-picker root. Do not rely on IP or browser auto-redirects alone. For analytics, self-hosted Umami is a one-click Coolify service, cookieless and with no personal-data collection, which fits the "no server, no tracking" promise. A short privacy note on the site should still disclose it.

### Cited Findings
- Google accepts hreflang through HTML `<link>`, HTTP `Link` headers or the XML sitemap, and treats them as equivalent. Each version must list itself plus all others, with identical sets on every page, or the annotations may be ignored. URLs must be fully qualified. `x-default` is the fallback, suited to selectors and auto-redirecting home pages. Codes are ISO 639-1 with an optional region. Google detects language itself and does not rely on the `lang` attribute. — [Google Search Central](https://developers.google.com/search/docs/specialty/international/localized-versions)
- Umami is an official one-click Coolify service (template `ghcr.io/umami-software/umami:3.0.3` plus postgres:16-alpine); one author reports about 5 minutes of setup. — [DEV: Umami on Coolify](https://dev.to/dacforge/self-hosted-analytics-on-coolify-with-umami-2elb)
- Umami's docs state "no cookies, no personal data collection, GDPR and CCPA compliant". Its sessions use a daily-rotating salt hashed with IP + user agent + hostname. — [Umami docs](https://docs.umami.is/docs/about); [openapps.pro](https://openapps.pro/apps/umami)
- Caveat: being cookieless does not settle every legal question. Hashed identifiers can still be personal data under GDPR, and ePrivacy/DPA guidance varies. — [Umami search summary / DEV](https://dev.to/selfhostingsh/privacy-friendly-analytics-setup-2m7h)

### Inferences
- Umami on the existing Coolify box costs nothing. It can reuse `postgres-shared` (its own DB and role `umami_prod`) instead of the template's bundled Postgres, following the infra standard. It needs its own A record (e.g. `stats.<domain>`), a `mem_limit` recomputed against current usage (rule 7), and log rotation.
- Plausible CE is the alternative (heavier: ClickHouse), so Umami fits the 8 GB budget better.
- Track three things: page views per locale/page, clicks on the Play badge (a Umami custom event), and UTM on inbound social links. Then join with Play Console UTM data (section 4).
- The site should be static (plain HTML or Astro/Next static export) served by a tiny nginx container on Coolify. The full Next.js standalone stack is overkill here. A static site also keeps GitHub Pages as a zero-ops fallback.
- Keep privacy.html at its current URL (it is referenced in the Play listing). If moving domains, keep a GitHub Pages redirect or update the Play Console privacy URL the same day.

### Gaps
- Exact Spanish/French DPA positions on cookieless analytics without consent were not researched.

## 4. Measuring installs from the landing page

### Takeaway
Tag every Play link with an encoded `referrer=` carrying `utm_source/utm_medium/utm_campaign`. Play Console's store listing reports break down visitors/acquisitions by UTM source and campaign. Since July 2026 those reports emphasize intent clicks (Install/Open) rather than completed acquisitions. For per-install truth, read the Play Install Referrer in the app (on-device only, which fits the privacy model) or rely on RevenueCat attributes for purchases.

### Cited Findings
- The referrer string must be URL-encoded, at most 512 characters, and placed in the `referrer` query parameter of the Play URL. UTM values go inside it. The app reads it after install through the Play Install Referrer library. — [Android Developers: user acquisition](https://developer.android.com/games/playgames/user-acquisition); [Android Developers Blog 2024](https://android-developers.googleblog.com/2024/03/introducing-play-install-referrer-for-google-play-games-on-pc.html)
- Current Play Console: Grow users → Store performance → Conversion analysis / store listing reports have UTM source (`utm_source`) and UTM campaign (`utm_campaign`) dimensions. The old acquisition report was retired in Nov 2020. From July 2026, store listing reports focus on user intent (clicks) rather than acquisitions. — [Play Console Help 9859173](https://support.google.com/googleplay/android-developer/answer/9859173?hl=en); [Play Console Help 6263332](https://support.google.com/googleplay/android-developer/answer/6263332)
- Meta ads put encrypted campaign metadata in `utm_content`, and `utm_source` is not guaranteed for Facebook installs. — [Meta: App Ads install referrer](https://developers.facebook.com/docs/app-ads/install-referrer)

### Inferences
- Use a naming scheme such as `utm_source=landing&utm_medium=web&utm_campaign=<locale>_<page>_<position>` (e.g. `fr_guide-desactiver-reels_hero`), and `utm_source=instagram|tiktok|linkedin` for bio links, which should go through the landing page so both Umami and Play see them. The app already builds `utm_source=basta` share links, which fit the same scheme.
- On mobile Android, the Play badge opens the Play app, and the referrer survives. On desktop, the Play web page lets the user install remotely. Desktop visitors are worth a QR code.
- An optional, privacy-safe in-app step: read the Install Referrer once at first launch and store only `utm_campaign` locally (or as a RevenueCat subscriber attribute) to attribute Pro purchases to landing pages without any server. Disclose this in the privacy policy if implemented.

### Gaps
- Whether the July 2026 Play change removed "acquisitions" by UTM entirely or only changed the default metric is not fully clear from the snippet. Check in the console.

## 5. Domain: dedicated domain vs subdomain, which name, cost, and the "Basta" name-collision risk

### Takeaway
"Basta" is a crowded name. basta.app (an auctions platform), getbasta.app (a calorie app called "Basta"), bastaapp.com (a "Basta App launching soon" page), basta-app.com and getbasta.com are all taken. A dedicated domain is still worth roughly $11–15/year: it is what goes in every social bio and press mention, it builds SEO equity that survives a move off GitHub Pages, and it keeps the app's brand separate from the unrelated `senaproject.online`. Recommended: **bastareels.com** (available, adds the descriptor that disambiguates from the other "Basta" products, .com trust in FR/IT/ES/IN), with **trybasta.app** or **usebasta.app** as the .app alternative. Do not use a `senaproject.online` subdomain as the public brand URL.

### Cited Findings
- RDAP checks (2026-12-02):
  - **Taken:** basta.app (expires 2027-03-18; redirects to www.basta.app, title "We Power Auction", described as "Basta is an out of the box auctions platform"), getbasta.app (registered, expires 2027-05-13; "Basta — Eat what you love. Hit your calorie goal.", a nutrition app), bastaapp.com (registered 2026-05-13; "Basta App… launching soon"), basta-app.com (registered 2025-07-11), getbasta.com (registered 2025-10-11), bastascroll.com (registered).
  - **Not registered (RDAP 404):** bastareels.com, bastaapp.app, trybasta.app, usebasta.app, bastablock.app, stopreels.app, basta.fyi, bastaapp.io, bastaapp.net.
  - Sources: RDAP endpoints `pubapi.registry.google/rdap/domain/…`, `rdap.verisign.com/com/v1/domain/…`, `rdap.identitydigital.services/rdap/domain/…` (queried directly); live pages fetched with curl.
- .app pricing: Porkbun's renewal is about $14.93/yr, with first year around $7.75–8.75 in late-2026 trackers. Porkbun's own calculator gives a 5-year total of $68.47, and says Cloudflare is about $3.47 cheaper over 5 years. NicNames has the lowest .app renewal, around $14.00 (Nov 2026). — [Porkbun .app calculator](https://porkbun.com/about/domain-cost-calculator/app); [domainoffer.net Porkbun .app](https://domainoffer.net/tld/app/porkbun); [costgoat .app comparison](https://costgoat.com/compare/domains/app)
- Trademark: no EUIPO class 9 "BASTA" record was found through web search. Found records: US BASTA serial 79368777 (BASTA HQ B.V., classes 11/20/24, dead); US BASTA 79064820 (BASTAonline AB, class 42, cancelled 2018); US "BASTE" (Baste, Inc.) pending in class 9 for downloadable app software (serial 98310814), which is a different spelling. — [Markinton 79368777](https://markinton.com/trademark/basta-79368777); [Markinton 79064820](https://markinton.com/trademark/basta-79064820); [Justia Baste, Inc.](https://trademark.justia.com/owners/baste-inc-5730485)
- Precedent: Opal moved from opal.so to opalapp.com (301), so a "<brand>app" domain is acceptable for a top player in this category. — [opal.so](https://www.opal.so/)

### Inferences
- **Collision risk:** "Basta" is a common word in ES/IT/PT ("enough"). Two live software products already use it (the auctions SaaS on basta.app and the calorie app on getbasta.app), and an unknown "Basta App" is launching on bastaapp.com. Branded search for "Basta app" will be contested, which is one more reason to put the descriptor in the domain (bastareels) and keep "Basta! – Block Reels & Shorts" style naming in the Play title. The calorie app is the most direct conflict: it is a consumer mobile app also called "Basta". Check whether it is on Play and in which countries.
- **Trademark action (cheap insurance, not urgent):** run EUIPO eSearch Plus / TMview and WIPO Global Brand Database for "BASTA" in classes 9 and 42 manually. If clear, an EUIPO filing (one class, about €850 base fee per EUIPO's schedule; verify current fee) or a cheaper Spanish OEPM national mark protects the name in the main markets. This matters more if a sale of the app is planned (memory notes sale listings exist): a buyer will ask about name rights.
- **Recommendation and cost:**
  1. **Buy bastareels.com.** .com registration/renewal is typically about $10–11/yr at Cloudflare/Porkbun (wholesale-priced; not verified in this session; check the registrar page). It works in every target language and carries the keyword.
  2. Alternative: **trybasta.app** / **usebasta.app** at about $15/yr renewal. .app is HSTS-preloaded (HTTPS only), which is not a problem since Coolify's Traefik issues Let's Encrypt certs.
  3. Total: roughly **$10–15/year**, the only incremental cost. Hosting on the existing Coolify instance is free (a static nginx container, plus an A record at the registrar or Hostinger DNS, one record per hostname per infra rule 13).
  4. Optionally also register the matching .app/.com of the chosen name defensively (adding another ~$10–15/yr) and 301 it to the primary. Optional, not required.
- **Why not `basta.senaproject.online`:** it costs nothing, but "senaproject" is an unrelated brand. .online TLDs carry a spammy reputation with some users and filters (opinion; not sourced). It also ties the app's SEO equity to a domain that would not transfer cleanly if the app is sold. It is fine as a temporary staging host.
- **Migration:** keep `jose99segura.github.io/ReelBlocker/` alive with meta-refresh/canonical to the new domain (GitHub Pages cannot do server 301s), and update the Play Console website and privacy-policy URLs.

### Gaps
- Exact .com prices at Cloudflare/Porkbun were not fetched. Premium status of the available names was not checked (RDAP does not show it).
- EUIPO/WIPO databases were not queried directly (they are interactive apps). The trademark picture comes from web search only and is incomplete.
- Whether the "Basta" calorie app (getbasta.app) is published on Google Play, and in which markets, was not checked.
