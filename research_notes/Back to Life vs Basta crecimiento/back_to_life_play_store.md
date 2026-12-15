# Back to Life (BackToLife Feed): Google Play presence and product profile

Research date: 2026-12-02. Method: Play Store listing HTML (en-US and es-ES) fetched directly; 281 text reviews pulled from Google Play's public review endpoint (es-ES, en-US and it-IT storefronts merged, newest first, deduplicated) and tallied locally; iTunes Lookup API; company website; press. AppBrain returned 403; Similarweb has no download data for this app. Raw review dump kept locally (scratchpad, not committed).

## What is the exact Play Store listing (URL, package id) and its current metrics?

### Takeaway
"Back to Life" is **BackToLife Feed**, package `com.backtolife.app`, published by the developer account "brulemar" for ASOC JUNIOR EMPRESA SYNKRO (a Madrid student non-profit association). It went live on 2026-02-25. Play shows **10K+** downloads, but the exact install count embedded in the page is **45,614**, which matches the user's "~50k". Rating is **3.7 (422 ratings) in en-US** and **3.5 in es-ES**. That is mediocre rather than catastrophic. Roughly 27% of text reviews are 1–2 stars.

### Cited Findings
- **Listing URL:** https://play.google.com/store/apps/details?id=com.backtolife.app. **Title:** "BackToLife Feed". **Developer shown:** "brulemar". **Category:** Productivity. Content rating: Everyone (PEGI 3 in ES). Has in-app purchases, no ads declared. [Play listing en-US](https://play.google.com/store/apps/details?id=com.backtolife.app&hl=en&gl=US)
- **Short description (store tagline):** "Remove Reels, Shorts and For You from Instagram, YouTube, TikTok and X". [Play listing](https://play.google.com/store/apps/details?id=com.backtolife.app&hl=en&gl=US)
- **Downloads:** the visible bucket is "10K+". The page's embedded data block reads `["10,000+",10000,45614,"10K+"]`, so the exact install count is 45,614. That third field is Play's real install count, the one scraper libraries expose as `realInstalls`. [Play listing HTML](https://play.google.com/store/apps/details?id=com.backtolife.app&hl=en&gl=US)
- **Rating:** 3.7 stars, 422 ratings (en-US header), with 415 listed under "Ratings and reviews". The es-ES storefront shows 3.5 stars from 415 reviews. Play ratings are region-weighted, which explains the difference. [Play en-US](https://play.google.com/store/apps/details?id=com.backtolife.app&hl=en&gl=US); [Play es-ES](https://play.google.com/store/apps/details?id=com.backtolife.app&hl=es&gl=ES)
- **Release date:** "Feb 25, 2026" (embedded release field). **Last updated:** Nov 26, 2026, version 1.10.0. [Play listing HTML](https://play.google.com/store/apps/details?id=com.backtolife.app&hl=en&gl=US)
- **Developer contact:** ASOC JUNIOR EMPRESA SYNKRO, Plaza San Martín (Espacio TeamLabs) 1, 28013 Madrid, Spain. Support email info@backtolife.site; developer email leoduaso@gmail.com; phone +34 645 72 55 71. [Play listing](https://play.google.com/store/apps/details?id=com.backtolife.app&hl=en&gl=US)
- **In-app product price range (en-US):** "$1.99 - $89.99 per item". [Play listing HTML](https://play.google.com/store/apps/details?id=com.backtolife.app&hl=en&gl=US)
- **Data safety:** "No data shared with third parties". May collect Personal info, App info and performance, and Device or other IDs. Encrypted in transit; deletion can be requested. [Play listing](https://play.google.com/store/apps/details?id=com.backtolife.app&hl=en&gl=US)
- **Similarweb country ranks (Nov 29, 2026):** Spain #802 All categories and #94 Productivity; Mexico #2156 and #261; Canada #1123 Productivity. No download estimates available. [Similarweb](https://www.similarweb.com/app/google/com.backtolife.app/spain/)
- **Companion app:** BackToLife Parent (`com.backtolife.parent`), released Jul 6, 2026, updated Nov 26, 2026, with only **100+** downloads (exact count 402). [Play listing, Parent](https://play.google.com/store/apps/details?id=com.backtolife.parent&hl=en&gl=US)

### Inferences
- **Identification:** this is the right app. It is the only Reels/Shorts-blocking app matching "Back to Life" (Play and App Store titles are BackToLife / BackToLife Feed). Its real install count of about 45.6k matches the user's figure, and its own website claims "+50,000 downloads". Other Reels blockers (Focsy, Decafly, Scrolless, AwayDoomscrollin') have different names. [Search results](https://play.google.com/store/apps/details?id=com.focsy)
- **"Very bad reviews" overstates it.** The aggregate is 3.5–3.7 stars. The bad reviews cluster in its first three months (login bugs) and around its paywall changes (May 2026 onward).
- **The 50k figure is Play plus App Store combined, or rounded up.** Play alone is about 45.6k installs. The company site claims 50k+ and Moncloa reported 40k on June 14, 2026.

### Gaps
- The 1–5 star histogram could not be parsed from the page.
- No third-party download-milestone history (AppBrain blocked; Similarweb and Sensor Tower data are paywalled).

## What features and monetization does it have, and how do they compare to a free-core + one-time Pro model?

### Takeaway
BackToLife started as a **webview wrapper**: it opens instagram.com, youtube.com, tiktok.com and x.com inside its own app, injects filters, and launches through a home-screen widget. It requires an account, and it moved key filters behind a **subscription**. Version **1.10.0 (Play, Nov 26, 2026)** adds "Reels Protection (Premium): real Instagram without Reels", which confirms the user's report. The new mode opens the native Instagram app, keeps the Reels tab closed and closes any Reel that slips through. That is the same mechanism as Basta!, but it is **paywalled**, whereas Basta! has it in the free core. Monetization is monthly and yearly subscriptions, with no one-time option, which reviewers explicitly complain about.

### Cited Findings
- **How it works (store description):** "BackToLife Feed doesn't modify the official apps. It opens the web version of each network inside the app and applies the filters you choose." [Play listing](https://play.google.com/store/apps/details?id=com.backtolife.app&hl=en&gl=US)
- **Filters listed (Play description):**
  - **Instagram:** hide Reels tab (always on), Reels in feed, AI posts, stories, likes/comments, notifications, Explore, ads, suggestions; DMs only; autoplay off.
  - **YouTube:** hide Shorts (always on), comments, ads, subscriptions, home.
  - **TikTok:** hide For You (always on), notifications; messages only; search only; autoplay off.
  - **X:** hide Following, notifications, DMs, For You, Grok; autoplay off.
  - **All networks:** usage timer, unlock code, custom icon.
  - **Other features:** a "strict schedule" lock window, a streak (days kept on the strict schedule; resets to zero if filters are turned off during locked hours), time metrics, and a parent mode.

  [Play listing](https://play.google.com/store/apps/details?id=com.backtolife.app&hl=en&gl=US)
- **Accessibility use (Play description):** the Accessibility Service is used to "show a block screen when you open an app you've chosen to block". When a parent is linked, it also stops the app from being switched off or uninstalled without the parent's passcode. [Play listing](https://play.google.com/store/apps/details?id=com.backtolife.app&hl=en&gl=US)
- **v1.10.0 "What's new" on Play (es-ES):**
  - "Protección de Reels (Premium): Instagram real sin Reels."
  - "Bloquear cualquier app es gratis, desde el registro." A "Post" mode opens a blocked app for 5 or 10 minutes.
  - Website blocking in mobile browsers (Premium).
  - New look with dark mode.
  - Hardcore mode.
  - "Mis reportes" in-app support chat.

  [Play es-ES](https://play.google.com/store/apps/details?id=com.backtolife.app&hl=es&gl=ES)
- **Fuller v1.10.0 notes on the App Store (released 2026-12-01):** "la app real de Instagram sin Reels. Ábrela desde BackToLife y la pestaña de Reels queda cerrada; un Reel que se cuela se cierra." The notes also say always-on filters are now free for everyone, while "Ocultar posts con IA y Ocultar Reels en el feed son Premium". [iTunes Lookup, ES](https://itunes.apple.com/lookup?id=6759272654&country=es)
- **iOS in-app purchases (US storefront):**
  - Premium Yearly: $19.99 / $34.99 / $49.99 / $69.99 (several price points, probably regional or test tiers)
  - Premium Monthly: $3.99 / $5.99 / $7.99 / $8.99
  - "BackToLife Premium (Monthly)": $1.99 / $2.99

  [App Store US](https://apps.apple.com/us/app/id6759272654)
- **Parent plan:** €9.99/month or €59.99/year, "no commitment". Downloading and testing the filters is free; paying is what stops the child disabling the filters. [backtolife.site](https://backtolife.site); [Blog Think Big](https://blogthinkbig.com/la-app-espanola-que-apaga-el-algoritmo-y-por-que-le-interesa-a-los-padres)
- **Free-to-paid history, reconstructed from reviews and version tags:**
  - Launch (v1.0.0, March 2026) was perceived as entirely free.
  - Around v1.1.0–1.1.2 (May 11–18, 2026), "Solo DMs", hiding suggestions, and later multi-language and "hide Reels in feed" became Premium.
  - One reviewer had turned on DMs-only before the update and then could not turn it off because it had become a paid feature. [Play reviews](https://play.google.com/store/apps/details?id=com.backtolife.app&hl=es&gl=ES)
- **Account required:** sign-up with email or Google was mandatory from launch. A June 2026 review asks why an account is now needed ("¿Necesitas vender datos de repente?"). [Play reviews](https://play.google.com/store/apps/details?id=com.backtolife.app&hl=es&gl=ES)

### Inferences
- **Their free tier is the reverse of Basta!'s.** Their free tier is a degraded web Instagram. Basta!'s free core works on the real app.
  - BackToLife's free tier shows suggested posts and Reels in the feed, which users say amounts to "the same as Reels" (see the reviews section).
  - Its new native-app Reels auto-close is Premium.
  - Basta! offers native-app auto-close of Reels, Shorts and TikTok free, and charges once (Founder price 5.99 €) for extras.
  - That is a direct, defensible contrast for the listing and marketing: "the real Instagram, no webview, no account, core free forever".
- **They are converging on Basta!'s approach.** Their pivot to native auto-close, plus free app blocking, comes after nine months of webview complaints about slowness, missing notifications, no photo sending in DMs, no screen rotation and login loops.
- **The subscription model fuels most of their 1-star wave:** removing features users already had, with no one-time option, and LATAM prices called excessive. Basta!'s "core never paywalled + Founders keep Pro forever" rule addresses exactly these complaints. Basta!'s planned 2027 move to annual pricing should keep that framing explicit.
- **Pricing looks experimental.** They show many iOS price points per product (A/B or regional tests), alongside a separate parent B2C2C plan at €59.99/year.

### Gaps
- Exact Android prices for Premium monthly/yearly in EUR are not visible on the listing (only the "$1.99–$89.99 per item" range).
- No evidence of a free trial; the store pages don't mention one.
- Could not verify on a device how the v1.10.0 "Reels Protection" detects Reels (presumably accessibility, like Basta!).

## What do the negative reviews complain about? What do positive reviews praise?

### Takeaway
Of 281 text reviews (Mar 2 – Nov 24, 2026), 120 are 5★, 50 are 4★, 34 are 3★, 23 are 2★ and 54 are 1★ (27% at 1–2★). Complaints fall into four groups: login/account bugs, mostly in March–May; webview slowness and missing features; the paywall shift of previously free features (May onward, and the growing share of recent negatives); and "Reels still appear" through feed suggestions. Praise is about real reductions in screen time and goodwill toward a young solo founder ("Leo"). Many 5★ reviews say outright they are encouragement despite bugs.

### Cited Findings
All findings in this section come from the 281 reviews pulled from [Google Play (es-ES/en-US/it-IT)](https://play.google.com/store/apps/details?id=com.backtolife.app&hl=es&gl=ES).

**Review volume and rating by month** (reviews, average stars):

| Month | Reviews | Avg | 1–2★ |
|---|---|---|---|
| Mar 2026 | 145 | 3.61 | 39 |
| Apr 2026 | 30 | 3.47 | 10 |
| May 2026 | 38 | 3.03 | 13 |
| Jun 2026 | 24 | 3.75 | 6 |
| Jul 2026 | 16 | 4.31 | 1 |
| Aug 2026 | 5 | 3.40 | 2 |
| Sep 2026 | 6 | 4.00 | 0 |
| Oct 2026 | 8 | 3.88 | 2 |
| Nov 2026 | 9 | 3.11 | 4 |

- **Developer replies:** 146 of 281 reviews have a reply, usually in Spanish and asking for an update or an email.

**Theme tallies.** Approximate keyword matches over the review text; one review can match several themes.

| Theme | Reviews | 1–2★ | 4–5★ |
|---|---|---|---|
| Slowness, lag, bugs | 81 | 25 | 44 |
| Login/account/registration ("unauthenticated", 6-digit code vs 4-digit box, cannot log in to IG) | 47 | 28 | 11 |
| Webview/widget, not the native app | 38 | 12 | 19 |
| Paywall/premium/subscription | 27 | 13 | 9 |
| Missing IG/YT features (notifications, sending photos, stories camera, rotation/fullscreen) | 25 | 3 | 19 |
| Reels/suggestions still showing | 9 | 9 | 0 |
| Privacy/trust | 8 | 6 | 2 |

**Praise tallies:**

| Theme | Reviews | 4–5★ |
|---|---|---|
| Helped / reduced usage / "it delivers" | 67 | 52 |
| Founder/creator goodwill | 29 | 25 |

**Representative negative quotes** (one short quote each, translated where noted):
- Paywall, the most upvoted negative review (24 thumbs, May 12): since premium features that used to be free were added, "mi opinión sobre la app ha decaído bastante".
- No one-time option (May 18, 5 thumbs): a reviewer is disappointed that even a phone-reduction app uses a subscription with "ni siquiera la opción de hacer un único pago".
- Free tier useless (May 20, 3 thumbs): without premium you can't hide recommendations, "es lo mismo que seguir teniendo reels".
- Paywall, English (Nov 10): "they made a premium version that makes the free version almost useless".
- Webview disappointment (Mar 10, 12 thumbs): users expected it to act on the real Instagram, but it opens a web version.
- Degradation (Nov 24, 2★): YouTube freezes and the Instagram feed shows 5 ads in a row.
- Parental control bypass (Nov 12, 1★): paid one month; a child disabled it in under a day (on iPhone).
- LATAM price (Nov 2): the paid version for LATAM is far too expensive.
- Trust (Mar 16; Jun 18): reviewers refuse to enter their Instagram credentials into a third-party app.
- Alleged fake reviews (Apr 7, 5 thumbs): "There are a lot of fake reviews, don't fall for it".
- Widget required (Apr 4): using the app requires a home-screen widget, which defeats removing social apps from the home screen. It is also incompatible with launchers like Minimalist Phone (Mar 2, Apr 2).

**Representative positive themes:**
- Real behaviour change: "volví a dibujar, tejer, coser" (Jul 20, 5★). Others report going from 5 hours of Instagram to much less, and studying more.
- Founder goodwill, with many reviews thanking "Leo" by name. Several say they discovered the app through the creator's YouTube/Instagram video (Mar 2, 7–14 thumbs).
- "5 stars just for encouragement" even though "funziona davvero malissimo" (Apr 25, Italian).
- A simplified, "old" Instagram seen as a feature: "es como retroceder 10 años atrás en la interfaz" (Sep 8).

**Language mix:** overwhelmingly Spanish (Spain and LATAM: Argentina, Mexico); a minority in English and Italian.

### Inferences
- **Churn drivers:**
  1. Onboarding friction (mandatory account, broken verification) killed day-0 activation in March.
  2. Webview friction (slow, no notifications, broken media) makes the "clean" Instagram worse than the real app, so users go back to the native app.
  3. Paywalling filters users already relied on is a trust breach that turned fans into 1★ reviewers.

  The very low review volume after July (5–9 per month against 145 in March) suggests a launch spike followed by a flat tail, not sustained organic growth.
- **Trust signals are weak:** an account plus third-party login to Instagram/TikTok inside their webview, data collection declared on Play, alleged fake reviews, and a subscription. Basta! (no account, no webview, no credentials, on-device only) can position directly against this.
- **Product gaps worth noting for Basta!:** users asked for per-app time limits, block windows, blocking Facebook Reels, a DMs-only mode, and Reels sent via DM opening normally. Basta! already has an equivalent of some of these (Pro: DMs exception, Facebook Reels).

### Gaps
- About 135 star-only ratings (422 total minus 281 text reviews) have no text, so their distribution is unknown.
- Theme counts are keyword-based approximations, not hand-coded.

## Is there an iOS version, a website, press coverage, or a founder story?

### Takeaway
Yes on all four. There is an iOS app (BackToLife Feed, 4.45★ from 73 ratings in Spain) and a website, backtolife.site. Press includes Cadena SER, El Español, Telefónica's Blog Think Big and Moncloa.com. The founder story is Leo Duaso, a 20-year-old Madrid LEINN student (TeamLabs/Mondragon) who built it with a classmate inside the student non-profit Synkro, and who was invited to lunch with King Felipe VI.

### Cited Findings
- **iOS:** BackToLife Feed, id 6759272654, seller ASOC JUNIOR EMPRESA SYNKRO.
  - ES storefront: release 2026-03-12, version 1.10.0 (2026-12-01), 4.45★ from 73 ratings. [iTunes Lookup ES](https://itunes.apple.com/lookup?id=6759272654&country=es)
  - US storefront: 5.0★ from 2 ratings; supports EN/IT/ES; subtitle "Social media without Reels".
  - About 25 releases between Apr 20 and Nov 7 (versions 1.0.5 → 1.9.1), roughly weekly from May to September. [App Store US](https://apps.apple.com/us/app/id6759272654)
- **Website:** backtolife.site now leads with the **Parent** product (€9.99/mo, €59.99/yr) and claims "+50,000 downloads" and "4.5 stars on the App Store (63 ratings)". It lists press mentions (Cadena SER, El Español, Blog Think Big, the King lunch), an Instagram account @backtolife.now and a Telegram community. It cites an internal survey of 200 families (96% less family conflict), labelled self-reported. [backtolife.site](https://backtolife.site)
- **Moncloa.com (2026-06-14):** Leo Duaso, 20, studying LEINN (TeamLabs + Mondragon Unibertsitatea), built the app with a female classmate. More than 40,000 downloads after "apenas tres meses de vida". King Felipe VI asked about the code at a Fundación Hermes event. [Moncloa.com](https://www.moncloa.com/2026/06/14/felipe-vi-estudiante-app-3384768/)
- **Blog Think Big (Telefónica):** origin story about a Madrid student hooked on his phone, built "with a friend and a group from Synkro". Motto: "Venimos de la generación que lo sufre…". Frames the app as interesting for parents. [Blog Think Big](https://blogthinkbig.com/la-app-espanola-que-apaga-el-algoritmo-y-por-que-le-interesa-a-los-padres)
- **Launch channel:** reviews from March 2–4 repeatedly mention finding the app through the creator's YouTube video or an Instagram video, and some had waited months for it. [Play reviews](https://play.google.com/store/apps/details?id=com.backtolife.app&hl=es&gl=ES)

### Inferences
- **Growth came from creator-led social video plus a strong media and founder narrative** (young founder, the King, family wellbeing), not from ASO.
- **The pivot to Parent is a B2C2C play with higher willingness to pay**, but adoption is tiny so far (Parent app: 402 Android installs).

### Gaps
- Could not locate the specific launch YouTube video, its view count or channel name.
- Product Hunt and Reddit threads were not found in searches.

## Any evidence of how fast it grew?

### Takeaway
Growth was a **front-loaded viral launch**: Play release Feb 25, 2026; a review spike in March; about 40k downloads by June 14 (company figure via press); about 45.6k real Play installs by Dec 2, 2026. That implies only about 5–6k Play installs in the last 5.5 months, roughly 1k per month (estimate).

### Cited Findings
- **Play release:** Feb 25, 2026; first reviews March 2. March has 145 of 281 text reviews (52%). [Play listing HTML](https://play.google.com/store/apps/details?id=com.backtolife.app&hl=en&gl=US); [Play reviews](https://play.google.com/store/apps/details?id=com.backtolife.app&hl=es&gl=ES)
- **40,000+ downloads by 2026-06-14** (platform unspecified). [Moncloa.com](https://www.moncloa.com/2026/06/14/felipe-vi-estudiante-app-3384768/)
- **45,614 Play installs as of 2026-12-02** (embedded exact count); website claims 50k+ in total. [Play listing HTML](https://play.google.com/store/apps/details?id=com.backtolife.app&hl=en&gl=US); [backtolife.site](https://backtolife.site)
- **Text reviews per month** fell from 145 (Mar) to 5–9 per month (Aug–Nov). [Play reviews](https://play.google.com/store/apps/details?id=com.backtolife.app&hl=es&gl=ES)
- **Similarweb ranks** (Spain #94 Productivity, Mexico #261) indicate modest ongoing visibility, concentrated in Spain and Mexico. [Similarweb](https://www.similarweb.com/app/google/com.backtolife.app/spain/)

### Inferences
- **Growth rate:** if the 40k in June counted both stores, Play installs since then grew by only a few thousand (my estimate). Either way the curve is a launch spike followed by a long, slow tail.
- **Revenue:** it is unlikely the paid conversion of a 45k-install base with this review profile is large. That is unverified; no revenue data was found.

### Gaps
- No AppBrain/AppFigures/Sensor Tower milestone dates (when it crossed 1K, 5K and 10K on Play), no DAU and no revenue estimates; all are paywalled or blocked.
