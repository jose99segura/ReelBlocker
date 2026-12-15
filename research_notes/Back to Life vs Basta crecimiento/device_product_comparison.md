# Back to Life vs Basta! — on-device product comparison (Pixel 10, 2026-12-02)

Method: hands-on inspection over adb of `com.backtolife.app` v1.10.0 (versionCode 194, minSdk 32, targetSdk 36, installed from Play on 2026-12-02 13:31, a Flutter app) and of Basta! Play build `app.reelblocker` v2.1.0 (versionCode 210). Strictly read-only: no purchase, no trial, no sign-in, no permission granted or revoked, no cookie banner accepted. Basta!'s accessibility service stayed enabled throughout (verified at the end).

Sources are local evidence files, not URLs. Screenshots live in `C:\Personal Dev\ReelBlocker\research_notes\Back to Life vs Basta crecimiento\device_screenshots\` (abbreviated below as `shots/NN_name.png`; a copy also sits in the session scratchpad `...\scratchpad\btl\`). `shots/dumpsys_btl.txt` is the full `dumpsys package` output. Screens 06/09/50 show the user's own account email and invite code; do not publish those images.

Context limits: the user had already installed BtL, gone through its first-run onboarding and signed in (with a Google account) before I connected, so the **first-run onboarding was not observed live**. What I saw instead: the replayable "Calculadora de scroll" quiz and the 6-step tutorial, both of which look like the onboarding content. BtL's accessibility service was **not** enabled, so I did not open Instagram's native Reels tab to test it (BtL could not have reacted, and only Basta! would have). The user is Basta! Pro (Founder), so Basta!'s paywall cannot be displayed on this phone; its content comes from the project's own CLAUDE.md.

## 1. What Back to Life is and how it blocks Reels/Shorts

### Takeaway
Back to Life is mainly an **in-app web browser that wraps the mobile websites** of Instagram, YouTube, X, TikTok (Beta) and Facebook (Beta), with Reels, Shorts and "For you" always hidden. Blocking the *native* apps ("Apps controladas": redirect them to BtL) and "Reels protection inside the real Instagram app" are separate layers. The real-app Reels protection is **Premium**. Basta!'s model is the reverse: the native app stays and only the Reels/Shorts surface gets closed.

### Cited Findings
- The home screen shows tiles for Instagram, YouTube, X, TikTok (Beta) and Facebook (Beta), a "Pega un enlace para abrirlo" (paste a link to open it) bar and a "TIEMPO DE REDES HOY" (social time today) counter with a weekly strip — `shots/01_launch.png`, `shots/02_home_scrolled.png`
- Tapping a tile opens the official website inside BtL. Instagram showed the Meta cookie dialog and then the login form, so the user has to **sign in to Instagram again inside BtL**. YouTube showed Google's "Antes de ir a YouTube" consent page, with a bottom bar that contains only "Inicio" and "Tú" (no Shorts tab) — `shots/22_ig_inapp.png`, `shots/24_yt_inapp.png`, `shots/42_tut_step3.png`
- Tutorial copy: tap an app to open it "en el navegador de BackToLife, donde se pueden ocultar las distracciones" (in BackToLife's browser, where distractions can be hidden). Step 2, "Inicia sesión como siempre", says the user signs in to the official Instagram website inside BackToLife with their usual username — `shots/39_tutorial.png`, `shots/41_tut_step2.png`
- "Filtros bloqueados" help: Instagram's Reels tab, YouTube Shorts and the "Para ti" (For you) tabs on TikTok and X are always hidden inside BtL and **cannot be turned off**. They show a lock icon instead of a switch — `shots/47_invite.png` (the file name is wrong; the screen is "Filtros bloqueados"), `shots/03_ig_settings.png`
- A floating sun button inside the web view opens the filter panel ("Toca el sol cuando quieras para elegir qué ocultar", tap the sun to choose what to hide) — `shots/42_tut_step3.png`, `shots/43_tut_step4.png`
- "Apps controladas" flow: pick apps ("Selecciona las apps que quieras usar"), then "Así abrirás tus redes". When the real app opens, a BtL screen offers "Abrir en BackToLife" (stay in BtL) or "Abrir Instagram sin Reels", described as "La app real de Instagram, sin Reels. Con Premium". The next screen, "Bloquear las apps — BackToLife necesita unos permisos para redirigir las apps aquí" (needs some permissions to redirect the apps here), has a "Conceder permisos" (grant permissions) button. I stopped there — `shots/13_block_apps.png`, `shots/15_after_continue.png`, `shots/16_perm_step.png`
- The manifest declares `BlockingAccessibilityService` (BIND_ACCESSIBILITY_SERVICE), `BlockingFcmService` (push-triggered blocking), SYSTEM_ALERT_WINDOW (overlay), PACKAGE_USAGE_STATS (usage access), FOREGROUND_SERVICE, RECEIVE_BOOT_COMPLETED and REQUEST_IGNORE_BATTERY_OPTIMIZATIONS. **No VpnService is declared** — `shots/dumpsys_btl.txt`
- The "Apps controladas" status page warns that notifications are off ("Los bloqueos pueden aplicarse más tarde", blocks may apply later) and that battery optimization is on ("Puede pausar BackToLife en segundo plano", it may pause BtL in the background) — `shots/11_controlled_apps.png`

### Inferences
- Likely mechanism: the native app is detected through usage stats or accessibility, and an overlay or redirect pushes the user into BtL's browser. Premium "Instagram sin Reels" probably closes Reels inside the native app through accessibility, which is Basta!'s core mechanism. I did not verify this because no permission was granted.
- The web-wrapper approach lets BtL offer far more granular filters than Basta! can (hide likes, Explore, ads, AI posts, suggestions, "DMs only", a capped feed). The costs are a second login, the cookie banners, a worse experience than the native app (web Instagram and YouTube) and a dependency on the websites' DOM.
- Basta!'s positioning, "the real app stays; only the slot machine closes", is a real differentiator against BtL's "use our browser" approach. BtL is clearly trying to close that gap with the Premium native-app mode.

### Gaps
- I did not see BtL acting on the native Instagram/YouTube apps (permissions not granted, by design). Whether the overlay or redirect is instant, and whether it flashes, is unknown.
- Which exact permissions "Conceder permisos" requests (accessibility, usage access, overlay, or several of them) was not observed.
- Why CAMERA and RECORD_AUDIO are requested (both declared, neither granted) is unknown. Possibly the web view's media access or bug-report recording.

## 2. Onboarding, account and permissions

### Takeaway
BtL requires an **account** (the profile shows a name and an email; the user signed in with Google), and has a quiz-style emotional onboarding ("scroll calculator", then "this is your life" grid, then "5 years you recover"). Permissions are asked contextually and late. Basta! has no account and asks for accessibility in a 4-page onboarding.

### Cited Findings
- The profile header shows the signed-in user's name and email. A bug/support suite sits under "Soporte": FAQ, how it works, my reports, report a bug, suggestion, talk to the team, "Novedades" (what's new) — `shots/06_profile_tab.png`
- Scroll calculator, steps: "¿Cuántas horas al día pasas haciendo scroll?" ("Sé honesto, no juzgamos ☀️", be honest, we don't judge), then "¿Cuánto tiempo te gustaría pasar en redes sociales?", then "¿Cuántos años tienes?", then a "Ver mi futuro" (see my future) CTA. Every step has a "Saltar" (skip) link — `shots/32_scroll_calc.png`, `shots/33_calc2.png`, `shots/34_calc3.png`
- Result "ESTA ES TU VIDA — Cada cuadro es una semana de vida" (this is your life, each square is a week): a life-in-weeks dot grid with an "Ahora" / "Con BackToLife" (now / with BackToLife) toggle. With defaults (3 h/day, 1 h goal, age 18) it reads "48% de tu tiempo libre. Se fue en scroll." (48% of your free time went to scrolling) and "5 años de tiempo libre que recuperas" (5 years of free time you get back). CTA "Empieza el cambio" (start the change) — `shots/35_calc_result.png`, `shots/37_calc_now.png`
- A 6-step coach-mark tutorial ("Paso X de 6", skippable) walks through the home tiles, logging in, the sun filter button, the filters, "Reglas" (rules) and "Todo listo" (all set). It can be replayed from Profile → "Cómo funciona la app". Step 5 shows **demo values** ("4 en 2 redes", "2 límites activos", "1 bloque activo") that are not the user's real state — `shots/39_tutorial.png`, `shots/44_tut_step5.png`, `shots/45_tut_step6.png`, `shots/29_how_it_works.png`
- Permission state found on the device: POST_NOTIFICATIONS denied (USER_SET); CAMERA and RECORD_AUDIO not granted; accessibility not enabled; overlay and usage access not granted (no appops entry). After a force-stop and relaunch, BtL immediately showed the system notification prompt again ("¿Permitir que BackToLife Feed te envíe notificaciones?") on top of home. I dismissed it with Back and it stays denied — `shots/dumpsys_btl.txt`, `shots/20_relaunch.png`
- The "Selecciona las apps que quieras usar" screen has **no back button** and the system Back gesture does nothing. I had to force-stop the app to leave it (UX trap or bug) — `shots/18_back2.png`, `shots/19_back3.png`

### Inferences
- The life-in-weeks grid is a strong, shareable "aha" moment, emotionally similar to Basta!'s manifesto but quantified and personal. It is a classic conversion-onboarding pattern (quiz, then a scary number, then a CTA).
- Requiring an account adds friction but enables the referral program, family linking and cross-device features. Basta!'s "Todo local · Sin tracking" (`shots/64_basta_settings3.png`) is a privacy advantage worth putting in the store listing against BtL.

### Gaps
- The first-run order (does the paywall appear right after the quiz? is sign-in mandatory before use?) was not observed live.

## 3. Home screen, rules, limits and gamification

### Takeaway
BtL's home is utilitarian: a launcher of wrapped apps plus a minutes counter. Its gamification is thin (a "racha" streak tied to focus schedules, "análisis semanal" promised in Premium). Control features dominate: limits, schedules, Hardcore mode, a posting window. Basta!'s home is the mascot and streak (emotional, collectible); BtL has nothing comparable.

### Cited Findings
- Reglas (rules) tab: "Apps controladas" (Apagado, off), "Modo publicar" (free), "Modo Hardcore" (Premium star), "Filtros siempre activos" (always-on filters), "Límite diario" (daily limit, 1 goal set by default). Under "CON PREMIUM": "Horario de concentración" (focus schedule), "Horario de sueño" (sleep schedule), "Bloquear sitios web" (block websites) — `shots/05_history_tab.png`, `shots/10_rules2.png`
- Modo publicar (posting mode): unlock a blocked app for 5 or 10 minutes "para publicar" (to post), "Te quedan 2 hoy" (2 left today) — `shots/26_publish_mode.png`
- Modo Hardcore (Premium): while it is on, making rules stricter is immediate, while relaxing or removing them takes 24 h, or is impossible until a date the user picks — `shots/25_hardcore.png`
- Límite diario: "Solo avisarme" (just warn me) is free ("te enviamos un recordatorio amable", we send a gentle reminder); "Cerrar la app" (feed blocked for the rest of the day) is Premium. Total or per-app, separate weekday and weekend goals (default 1 h) — `shots/27_daily_limit.png`
- Horario de concentración (Premium): during the window, filters switch on by themselves and stay locked — `shots/28_focus_schedule.png`
- Streak ("Racha"): goes up by one each day the focus schedule is respected and back to zero if the user disables or changes filters mid-block. Because the focus schedule is Premium, **the streak is effectively a Premium feature** — `shots/31_streak_help.png`
- Per-app settings (Instagram): choose an alternative app icon (4 styles). Free filters: hide Stories, likes/comments, notifications, Explore. Premium filters: hide Reels in the feed, AI posts, ads, suggestions, "Solo DMs" (DMs only), "Autoplay desactivado" (autoplay off). Premium functions: "Cronómetro" (timer), "Solicitar código" (ask for a code). "El feed termina tras" (the feed ends after) 25/40/55 posts per session (only 40 is free; re-entering within 15 min shows the end again). "Ocultar de la pantalla de inicio" (hide from home) — `shots/03_ig_settings.png`, `shots/04_ig_settings2.png`
- Profile also has "Vincular una familia" (link a family) and "Widgets de inicio" (home widgets) — `shots/09_profile2.png`, `shots/29_how_it_works.png`

### Inferences
- The "feed ends after N posts" idea fits Basta!'s philosophy (end the infinite scroll), but it needs a wrapper. Basta! cannot do it on the native app without heavy accessibility work.
- Hardcore mode ("tightening is instant, loosening takes 24 h") is cheap to copy for Basta!. Example: a Pro "commit" mode where turning protection off or disabling an app requires a 24 h wait.
- BtL has no mascot, collection or character. Basta!'s gamification is the clearer emotional differentiator and should stay central in marketing.

### Gaps
- The free-tier content of "análisis semanal" (weekly analysis) and the stats screens beyond the home minutes strip were not visible: the account has no usage history, and Premium screens are locked.

## 4. Paywall, pricing and dark patterns

### Takeaway
BtL sells a **subscription: 4,99 €/month or 23,99 €/year ("1,99 €/mes", preselected, "Mejor opción")**. No free trial was shown, the close X is visible immediately and the renewal copy is plain, so no strong dark patterns were seen. Premium gates many controls (the streak, real-app Reels blocking, hard limits).

### Cited Findings
- Paywall headline "Recupera tu atención." (get your attention back). Bullets: "Sin posts sugeridos ni anuncios" (no suggested posts or ads); "Las apps de verdad, sin lo adictivo — Instagram, sin reels" (the real apps without the addictive part); "Límite diario" (daily limit); "Horario de concentración" (focus schedule); "Mira tu progreso — Rachas, estadísticas y análisis semanal" (streaks, stats and weekly analysis) — `shots/07_paywall.png`
- Plans: Mensual 4,99 €/mes "Facturación mensual" (billed monthly); Anual 23,99 €/año = 1,99 €/mes with a "Mejor opción" (best option) badge, preselected. CTA "Continuar". Footer: "Renovación automática. Cancela cuando quieras." (auto-renews, cancel any time), plus Terms, Privacy and Restore. Close X top right, visible from the start — `shots/07_paywall.png`
- Upsell entry points: a "Mejorar a Premium" row in Profile; Premium-locked feature cards (Hardcore, focus schedule) open a modal with "Mejorar a Premium" and "Ahora no" (not now); lock icons on 25/55-post options and on "Ocultar pestaña Reels" — `shots/06_profile_tab.png`, `shots/25_hardcore.png`, `shots/28_focus_schedule.png`, `shots/04_ig_settings2.png`
- Basta! today: Founder one-time 5,99 € until 2027-01-01, then 14,99 €/year or 24,99 € lifetime, no trial, no ads (project CLAUDE.md). On device the user shows as "Miembro Founder · Edición Founder · Pro desde 11 jun 2026" — `shots/63_basta_settings2.png`

### Inferences
- BtL's annual 23,99 € is above Basta!'s planned 14,99 €/year, and its monthly 4,99 € anchors the annual plan. Basta!'s 2027 annual price is clearly cheaper, and the 5,99 € Founder price is far cheaper than any BtL plan. Use that in comparison copy.
- Mild patterns only: the preselected annual plan and the "Mejor opción" badge are industry standard. The streak being Premium-gated is debatable, because it monetizes motivation itself. Basta!'s rule (streak and mascot free forever) is friendlier and worth stating publicly.
- Re-prompting for notifications on every cold start (`shots/20_relaunch.png`) is pushy. Avoid it.

### Gaps
- Whether a trial or discount offer appears at onboarding end or on exit was not observed. Regional prices beyond EUR are unknown.

## 5. Share and viral features

### Takeaway
BtL has a **real two-sided referral program**: the invitee gets 1 month of Premium immediately, and the referrer gets 1 month when the friend activates their first filter, up to 6 months. It sits in a "CORRE LA VOZ" (spread the word) block with rating, survey and a "join the team" link. Basta! only has "Invita a un amigo" (link or QR) with no reward.

### Cited Findings
- "Invita a tus amigos": share code; "Un amigo que se registre con él tiene un mes gratis de Premium al instante, y cuando active su primer filtro tendrás el tuyo" (a friend who signs up with it gets a free month of Premium right away, and you get yours when they turn on their first filter); "TUS RECOMPENSAS" (your rewards) with a progress bar "0 de 6 meses gratis conseguidos" (0 of 6 free months earned); "Compartir invitación" (share invite) CTA — `shots/50_invite.png`
- Profile "CORRE LA VOZ": Invita a tus amigos, Valorar la app (rate the app), Encuesta rápida (quick survey), Únete al equipo BackToLife (join the team). "APRENDE" (learn): Aprende más, Consejos de limpieza digital (digital decluttering tips) — `shots/09_profile2.png`
- Basta!: "Invita a un amigo — Comparte Basta! con un enlace o un código QR", plus "Ideas y problemas" (ideas and problems) — `shots/63_basta_settings2.png`
- No share card was seen in BtL for the scroll-calculator result. The life grid has no share button — `shots/35_calc_result.png`

### Inferences
- The activation-gated reward (the referrer is paid only when the friend *uses* the app) is a smart anti-abuse design. Basta! has no backend and no subscription before 2027, so a "free months" reward is awkward. Alternatives without a server: an exclusive cosmetic (a mascot variant or skin) unlocked by sharing, or Play promo codes handed out manually.
- Basta! has a more shareable artifact (mascot, streak, Founder badge) than BtL's minute counter, but BtL's onboarding grid is a better first-session hook. Combining both (a "your life in weeks" card plus the mascot) would beat either one.

### Gaps
- Not checked: whether BtL's share text and link are a deep link with attribution.

## 6. Design quality

### Takeaway
BtL is polished and consistent: a warm off-white background, one strong yellow accent, rounded cards, a pill bottom bar and a modern geometric font. Its Spanish copy is good, and it is approachable and calm. Basta! is Material You (purple) with high-quality 3D mascot art. Basta!'s hero screen is more distinctive; BtL's IA is cleaner for a multi-feature product.

### Cited Findings
- BtL visuals: yellow (#FFD700-like) primary on cream, iOS-like pill nav (Inicio / Reglas / Perfil), modal sheets for Premium features, coach marks for the tour — `shots/01_launch.png`, `shots/05_history_tab.png`, `shots/39_tutorial.png`
- Rough edges: the in-app browser shows raw third-party cookie and login walls on first open; the app-selection screen cannot be exited (`shots/19_back3.png`); "Beta" labels on TikTok and Facebook; the tutorial shows fake demo data (`shots/44_tut_step5.png`)
- Basta!: mascot inside a progress ring ("11 días", "algo despierta en 10 días", something wakes up in 10 days), level chip "Nv. 11", stats row (Récord 23d, Hoy 2, Recuperado 2h 11m), rotating tip; four tabs Inicio / Diario / Bestiario / Ajustes; Bestiario constellation "5 / 5" with stars and a "Nuevas especies llegan en 2027" (new species arrive in 2027) teaser — `shots/60_basta_home.png`, `shots/66_basta_bestiary.png`, `shots/62_basta_settings.png`
- The Basta! settings card "Estás protegido — Los Reels y Shorts se cierran solos" (you're protected, Reels and Shorts close on their own); per-app sub-options: block the whole app, allow Reels from DMs, block Stories — `shots/62_basta_settings.png`

### Inferences
- BtL's "status as cards with a fix action" pattern (notifications off → "Activar notificaciones"; battery → "Permitir actividad en segundo plano") is a clean health-check UI that Basta! could mirror on its home screen when protection is degraded.

### Gaps
- Dark mode and other locales were not checked for BtL.

## 7. Side-by-side summary and product ideas for Basta!

### Takeaway
Different bets. BtL is a "safer social browser plus rules engine", with an account, a subscription and broad filters. Basta! is a "native-app Reels auto-closer plus collectible mascot", local, one-time payment for now. Basta! should borrow BtL's activation and viral mechanics, not its wrapper model.

### Cited Findings (comparison table, from the sections above)
| Point | Back to Life | Basta! |
|---|---|---|
| Core mechanism | Web wrapper of IG/YT/X/TikTok/FB sites; Reels/Shorts/For you hidden; native-app redirect (Apps controladas); real-app "sin Reels" = Premium | Accessibility auto-Back on the Reels/Shorts surface inside the native apps (free core) |
| Apps | IG, YT, X, TikTok (Beta), FB (Beta), website blocking (Premium) | IG, YT, TikTok free; FB Pro |
| Account | Required (signed in with Google) | None, all local |
| Permissions declared | Accessibility service, overlay, usage stats, notifications, battery exemption, boot, camera, mic; no VPN | Accessibility, battery exemption |
| Onboarding | Scroll quiz, then life-in-weeks grid, then "5 años recuperas"; 6-step coach tour | 4-page pager: wordmark, mascot timeline, enable service, battery |
| Home | Paste-link bar, minutes today plus week strip, app tiles | Mascot in progress ring, streak days, record/today/recovered |
| Gamification | Streak tied to Premium focus schedule; no character | Streak, evolving mascot, 5-species bestiary, stars, level |
| Controls | Daily limit (warn free / close Premium), focus and sleep schedules, Hardcore, posting mode, feed-ends-after-N, per-app filters | Per-app toggles, whole-app block, DMs allowed, Stories, Pro breaks |
| Price | 4,99 €/mo or 23,99 €/yr, auto-renew, no trial seen | 5,99 € Founder one-time → 14,99 €/yr or 24,99 € lifetime from 2027 |
| Viral | Two-sided referral: 1 month each, up to 6 months, activation-gated | Invite link/QR, no reward |
| Privacy | Account, Firebase messaging | "Todo local · Sin tracking ni venta de datos" |

### Inferences — ideas to adopt
1. **Quantified "aha" onboarding**: a 3-question scroll calculator plus a life-in-weeks grid ("X años recuperas") before the accessibility step, made shareable as an image card with the mascot. Highest-leverage copy.
2. **Hardcore / commit mode (Pro)**: turning protection off, disabling an app or raising limits takes 24 h, or is locked until a chosen date, while tightening is instant. It fits the streak-break model and the assistive-tool framing.
3. **Posting window**: a free "5 min to post" unlock, 2 per day, for creators who need IG. Basta!'s Pro breaks are similar. Consider making a tiny "post window" free so the free tier stays usable for creators.
4. **Referral with an activation gate**, adapted to no backend: an exclusive cosmetic unlocked by inviting (e.g. a mascot aura), or a reward after 2027 once there is a subscription (RevenueCat is now integrated per recent commits).
5. **Health-check cards** on home ("Notifications off → fix", "Battery optimization → fix", "Accessibility off → fix").
6. **"CORRE LA VOZ" block**: group invite, rate, survey and "what's new" in one place.
7. Optional: a "warn only" daily soft limit, i.e. a gentle notification after N blocks or N minutes, as an upgrade path.

### Inferences — things to avoid
- Gating the streak behind Premium; keep Basta!'s free streak and mascot (core-never-paywalled rule).
- Re-prompting system notification permission on every cold start.
- Screens with no back/exit (BtL's app-selection trap).
- Requiring an account or a second login; Basta!'s no-account, native-app approach is a selling point: "no te pedimos tu contraseña de Instagram" (we never ask for your Instagram password) is a legitimate contrast, since BtL has users log in to Instagram inside its browser.
- Showing demo data in tutorials that could be mistaken for real state.

### Gaps
- No live test of BtL blocking native apps, of its first-run paywall timing or of its stats screens with real data. A follow-up with a throwaway profile (granting BtL permissions) would close these gaps, but it needs the user's explicit approval.
