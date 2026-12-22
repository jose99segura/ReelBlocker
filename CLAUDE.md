# CLAUDE.md

This file provides guidance to Claude Code (claude.ai/code) when working with code in this repository.

## Project

ReelBlocker (in-app brand: **Basta!**) is a single-module Android app that detects when the user is inside Instagram Reels or YouTube Shorts and immediately fires the system Back action to leave that surface. By default it does not block the host apps themselves — only the short-video surface inside them. The one exception is the **opt-in Pro "block whole app" toggle** (per app, `Stats.isWholeAppBlocked`): when a user explicitly enables it, the service fires `GLOBAL_ACTION_HOME` on any foreground event from that app, kicking them to the launcher. It is off by default and user-chosen, so the surface-only framing still holds for the default experience.

On top of the core detection, the app has a gamification layer: a daily streak with an evolving mascot, a **Pokédex-style collection** of mascot species unlocked by reaching day 21 of an active streak (where the habit consolidates) (mascot graduates → archived in inventory → new egg of a different species emerges), **per-species stars** for re-graduating a species once the collection is complete (★1–★5, the long-tail goal after the Pokédex is full), and full stats. The collection ships with 5 species (Classic, Dragon, Turtle, Wolf, Owl) and is designed to grow over time — new species will be added in future releases as the main "what's new" hook for retention and Pro value.

## Play Store positioning (load-bearing — do not soften)

Basta! is declared as a real assistive technology — `android:isAccessibilityTool="true"` in `res/xml/accessibility_config.xml`. This is the only thing standing between the app and (a) Google Play's 2025+ enforcement against "autonomous-action" uses of AccessibilityService and (b) Android 17's Advanced Protection Mode, which automatically revokes accessibility permission from apps not declared as tools.

The flag must be defended in Play Console review with matching listing copy. The framing is **"assistive tool for people with ADHD, anxiety, or self-control difficulties around addictive short-form video"** — this language is already in `service_description` (EN + ES) and must propagate to the Play Store description, screenshots and category. Do not revert to generic "anti-distraction app" / "block Reels" copy in user-visible system surfaces (service description, Play listing) — the in-app emotional copy ("Scrolling steals your life", manifesto) is fine and stays.

## Monetization model (decided)

- **Until 2027-01-15 (`Premium.FOUNDER_CUTOFF_MS`; moved from 2027-01-01 to 2026-12-15 on 2026-12-02 and from there to 2027-01-15 on 2026-12-13, to match the big update with new creatures and social features): one-time Founder IAP only**, `basta_pro` at `Premium.FOUNDER_PRICE = "5,99 €"`. The paywall shows a single CTA plus the Founder anchor banner announcing the 2027 prices ("From [date]: 19,99 €/year or 3,99 €/month. Become a Founder today for 5,99 €, forever." plus a line saying a major new version with new creatures and social features arrives that day).
- **From 2027-01-15: subscription only, yearly or monthly, no lifetime** (decided 2026-11-30, monthly raised from 2,99 € to 3,99 € on 2026-12-22 after a market review; refined 2026-12-02: yearly + monthly replaced the earlier 14,99 €/year + 24,99 € lifetime idea — simpler, all revenue recurring, monthly lowers the entry barrier and anchors the yearly at ~58% off). `basta_pro_annual` (`Premium.ANNUAL_PRICE = "19,99 €"`) and `basta_pro_monthly` (`Premium.MONTHLY_PRICE = "3,99 €"`), both SUBS base plans. `basta_pro` stops being sold at the cutoff (never raise its price); Founders keep Pro through it. The paywall switches automatically on `Premium.isFounderWindow()` / `Premium.plansFor()`: plan picker (yearly preselected), CTA buys `Premium.launchPurchase(activity, plan)`. Purchases go through RevenueCat (entitlement `pro`; current offering with `$rc_lifetime` = basta_pro for the Founder window, `$rc_annual`, `$rc_monthly`); live prices `priceLabel` / `annualPriceLabel` / `monthlyPriceLabel` with the constants as fallback. No trial.
- **Why the switch:** one-time 5,99 € leaves ~4 € per customer, once — side income at best and the reason the app is worth little to a buyer (no recurring revenue). The value is ongoing (new species, detection kept up to date as IG/YT/FB change), which a yearly price matches. Founders keep Pro forever; that promise is what makes the December "5,99 € forever instead of 24,99 €" push honest. Full reasoning: `docs/MONETIZATION-2027.md`.
- **Play Console is manual:** both subscriptions must exist and be active before the 3.0 release; `basta_pro` keeps its price. The store listing copy that says "one-time payment, no subscription" must change on 2027-01-01.
- **Internal strategy documents** live in the private `basta-api` repo (`docs/internal/`). This repository is public: do not copy them here.
- **Dedicated accounts:** every Basta! account (RevenueCat, Google Cloud, `basta-api`, domain, brand) is used only for Basta!.
- **No ads, ever.** eCPM in ES/LATAM doesn't justify the brand cost; contradicts the manifesto.
- **Cosmetic IAPs are the planned second monetization layer** (extra mascot species packs at ~2,99€ each, themed: mythological, space, etc.). Not yet built.
- **Regional pricing** via Play Console is on the roadmap (LATAM lower, Nordics/UK higher) — Play handles auto-conversion but per-country overrides extract more EU value without hurting LATAM conversion.

### Free / Pro split rule (stable across future species additions)

- **Free tier (frozen at 2 base species forever):** core block (Reels + Shorts + TikTok), streak + mascot evolution, **Classic + Dragon** as the only free-collectible species, basic stats (today + 7-day chart + record), tip quotes, Auto Backup.
- **Pro tier (grows over time):** the remaining 3 v1 species (**Turtle, Wolf, Owl**) plus **every future species added in updates**. Also: **Facebook Reels blocking** (`Stats.PRO_ONLY_APPS` — added after the free core, so it is expansion, not a paywalled core; for Free users it neither blocks nor counts toward the strict streak), **rooms with friends, both creating and joining** (4.0, decided 2026-12-22; the server enforces it), 10-min daily break without streak loss, allow Reels from DMs, block Stories, **per-app "block whole app"** (opt-in, fires HOME on any visit — see Project note above), advanced stats, widget. The species list growing over time is the main retention/Pro-value loop — existing Pro buyers get new species free as part of their one-time purchase, which compounds the perceived value of upgrading.
- Core block is **never** behind the paywall. Pro is expansion, not extortion. Reviews are downstream of this discipline.

### Founder Edition (launch lever)

Any Pro purchase made before `Premium.FOUNDER_CUTOFF_MS` (2027-01-15 00:00 UTC — public, shown in the paywall, Home countdown and reminders; moved twice already, from 2027-01-01 to 2026-12-15 and then to 2027-01-15, do not move it again) flags the user as a Founder permanently. Settings shows "Miembro Founder" / "Founder member" with a stars icon and "Edición Founder · Pro desde [date]" subtitle instead of the standard "Pro desde [date]". `Premium.purchaseDateMs(ctx)` and `Premium.isFounder(ctx)` are the canonical getters; both backed by `reelblocker_prefs` and stamped exactly once inside `grantPro` on the first successful purchase grant (restores and re-queries don't overwrite).

The Founder mechanic is the headline call-to-action for the launch marketing push: scarcity is honest (a public, fixed date — not a fake countdown), it rewards early supporters without locking them into anything renewable, and it gives the first social-media wave of users an artifact ("Founder member" badge) to screenshot and share. See memory `project_launch_marketing` for the full launch playbook.

**Future expansions of the Founder identity (deferred, document only):**
- Exclusive shiny Clásica variant for Founders (requires a new set of webp sprites + a variant lookup in `MascotSpecies.spriteRes`).
- Global "Pro #N" rank requires a backend (architecture says no server today); revisit only if there is a clear product reason.
- Founders-only annual themed packs as a recurring perk.

## Build / run

- Open in Android Studio and let Gradle sync, then Run on a connected device, **or**:
- `./gradlew assembleDebug` (use `gradlew.bat` on Windows) to produce an APK under `app/build/outputs/apk/`.
- Windows toolchain needs `JAVA_HOME` set; the JDK shipped with Android Studio works (`C:\Program Files\Android\Android Studio1\jbr`).
- JVM unit tests for pure logic live in `app/src/test/` (`./gradlew testDebugUnitTest`) — collection/species selection, stars, hint config, package canonicalization, health check. No instrumentation tests. No lint/format config beyond Android defaults.
- After install: user must manually enable the service at Settings → Accessibility → Basta!. The in-app Onboarding deep-links to that screen.
- Live logs: `adb logcat -s ReelBlocker.Service ReelBlocker.Streak ReelBlocker.Collection` (tags defined per file).

Toolchain: `compileSdk`/`targetSdk` 36, `minSdk` 24, Java/Kotlin target 17. Compose BOM + Material 3.

## Architecture

The codebase is Jetpack Compose + Material 3 + Material You. All UI is built programmatically with Composables — there is no XML layout file. Navigation is a hand-rolled state machine (no Navigation-Compose dependency) with a bottom NavigationBar.

Code lives under `app/src/main/java/app/reelblocker/`:

### Detection layer (always-on)

- **`BlockerService.kt`** — the `AccessibilityService` registered in `AndroidManifest.xml` with config `res/xml/accessibility_config.xml`. Receives events for Instagram, YouTube, TikTok and Facebook. The event's package is first normalized through `Stats.canonicalPackage()`, which folds every YouTube fork (ReVanced `app.revanced.android.youtube`, ReVanced Extended `app.rvx.android.youtube`, Vanced `com.vanced.android.youtube`, plus any package with a `youtube` segment that isn't Music/Kids/Studio/TV) onto `com.google.android.youtube` — forks are the same app repackaged and keep the same resource-ids, so one toggle, one stats bucket and the existing hints cover all of them. BFS-walks `rootInActiveWindow` (capped at 800 nodes) looking for any `viewIdResourceName` that contains a substring from the hint lists in `HintConfig` (`DEFAULT_INSTAGRAM_REELS`, `DEFAULT_YOUTUBE_SHORTS`, `DEFAULT_TIKTOK_FEED`; remote JSON can add more). A match triggers `performGlobalAction(GLOBAL_ACTION_BACK)`, gated by `MIN_INTERVAL_MS` (600 ms) anti-bounce. Facebook is a **Pro-only** blockable app (`Stats.PRO_ONLY_APPS`; `Stats.effectiveAppEnabled` gates the service, the Settings row and `Streak.shouldBeProtecting`). FB is hostile to the resource-id strategy — ids are obfuscated to `(name removed)` and everything lives in `FbMainTabActivity` — so `findFacebookReelViewer` matches **content-description** substrings instead (`HintConfig.DEFAULT_FACEBOOK_REELS = ["reel"]`; "reel" is a brand word, same in every language). A match must be `isVisibleToUser`, ≥90% screen width and ≥75% height, and not the bare label "Reel". That catches the Reels viewer (`"Detalles de la pestaña Reels"` from the tab, `"Detalles del reel"` opened from the feed or via `ImmersiveActivity`) and ignores inline feed Reels (bare "Reel"), the Reels carousel (`"Ver reel de …"`, ~680 px wide) and a 952-px-wide feed card. The May 2026 attempt failed because it walked the whole tree without the visibility filter: the hidden home feed behind the viewer contaminated it. Verified on device 2026-09-28 (FB now opens most feed videos as Reels, so they get blocked too). Debug-only `dumpFacebookTree` stays for rediscovery.

### State / persistence

All persistent state lives in one `SharedPreferences` file (`reelblocker_prefs`):

- **`Stats.kt`** — per-day block counts (Instagram + YouTube split), 30-day rolling history, per-app enable toggles, Pro feature flags, onboarding-done flag.
- **`Streak.kt`** — daily streak engine. `tick()` increments by 1 if called the day after the last valid date, resets to 1 if a day was skipped, no-ops if same-day. `breakStreak()` zeros the count but preserves the record. On the transition into `MascotLevel.ADULT` (day 21), `tick()` writes a `pending_graduation_from` flag. `shouldBeProtecting(ctx)` enforces the **strict per-app model**: returns true only if accessibility is on AND *all* installed `BLOCKABLE_APPS` are enabled — toggling any app off counts as "stopped protecting" and breaks the streak.
- **`MascotCollection.kt`** (`object Collection`) — collected-mascot inventory. Reads the pending-graduation flag, archives the mascot, breaks the streak with reason `"graduation"`, picks a next species (random from the uncollected species of the user's tier pool). Once that pool is complete, the graduation screen lets the user **choose** which species to hatch next (`levelUpChoices`, preselected by `defaultLevelUpPick`) and passes it as `chosenNext`. **Stars** = number of times a species has graduated (`stars(ctx)` counts duplicates in `collection_json`, no extra storage; display capped at `MAX_STARS` = 5, gold at max). Exposes `currentSpecies(ctx)`, `read(ctx)`, `pendingGraduation(ctx)`, `consumePendingGraduation(ctx, daysReached, chosenNext)`, `stars(ctx)`, `levelUpChoices(ctx, graduated)`, `uniqueCount(ctx)`.
- **`Premium.kt`** — Play Billing wrapper for the Pro one-time purchase. Caches `is_pro_purchased` in the same prefs so `BlockerService` (separate process) can read it without re-querying Billing.
- **`Breaks.kt`** — Pro feature. Time-boxed pause of the blocker (`break_end_ms`) with one-per-day quota (`break_consumed_date`). The home subtext switches to a countdown while `millisRemaining(ctx)` is non-null.

**Backup**: `AndroidManifest.xml` declares `allowBackup="true"` plus explicit rules at `res/xml/backup_rules.xml` (Android ≤ 11) and `res/xml/data_extraction_rules.xml` (Android 12+). Both include only `sharedpref/reelblocker_prefs.xml`. Auto Backup ships the user's progress to Google Drive and restores it on reinstall / device migration. No other stores to back up.

### Social (4.0, optional account)

`Social.kt` (session, cache, sync) talks to `basta-api` through `SocialApi.kt`; shapes and the pure
7-day log are in `SocialModels.kt`. UI: `SocialScreens.kt` (create, room, podium, graduation together; pages use `RoomPage`, not Material app bars),
`SocialSheets.kt` (sign-in, profile, join, invite), `SocialCards.kt` (Home, Settings, Bestiary
stamps, and the Rooms tab); `SocialNav.route` overlays them on the tabs. State is in `social_prefs`, never backed up.
`SocialBackend` differs per build type: debug falls back to an in-app fake server
(`app/src/debug/`), release hides social unless `social.apiUrl` and `google.webClientId` are set.
Contract: `basta-api/docs/api.md`. `MascotSpecies.HIDRA` is
`roomOnly`: it hatches only in rooms, so use `available()` for one user and `forRooms()` for room eggs, never `entries`. Only protected/streak/minutes per day are ever sent.

### Mascot rendering (webp sprites)

- **`MascotEvolution.kt`** — the `MascotLevel` enum (Egg=day 0, Cracking=3, Hatchling=8, Adult=21 — graduation point) with palette + `@StringRes displayNameRes`, plus the `MascotCanvas` Composable, which (despite the name) renders the species' webp sprite with a subtle breathing animation, and optional `sad` (desaturated + tilted) and `silhouetteColor` (blurred Pokédex placeholder) modes. `renderMascotBitmap` renders the same sprite off-composition for the widget and share cards.
- **`MascotSpecies.kt`** — the `MascotSpecies` enum (5 entries: CLASICA, DRAGON, TORTUGA, LOBO, BUHO) with `accentTint`, `@StringRes displayNameRes`, `tier` (FREE: CLASICA + DRAGON; PRO: the rest) and `spriteRes(level)` mapping each species × level to a 3D-rendered webp in `res/drawable-nodpi/` (`mascot_<id>_<level>.webp`). The sprite is the single source of truth for the art.
- **`MascotStars.kt`** — `StarRow` (filled/dim stars, gold at max) and `Modifier.starAura` (radial halo behind the sprite that intensifies from ★2 to ★5). The visual reward for re-graduating a species, with no extra art.

### UI (Compose)

- **`Theme.kt`** / **`UiKit.kt`** — design tokens (light + dark, `palette`) and shared pieces. Design source: `docs/mockups/redesign.src.html`.
- **`Sheets.kt`** — `BastaSheet` and its title, picture and buttons. Every bottom sheet is built with them; do not call `ModalBottomSheet` directly.
- **`NativeFeel.kt`** — `Overlay` (full screens over the tabs, with predictive back), `rememberHaptics()` and the `Sprites` cache.
- **`MainActivity.kt`** — `AppRoot` with `BottomNavBar` (`BottomBar.kt`): Diary, Rooms (only when `Social.available`), Home in the centre as the user's own creature in its 21-day ring, Bestiary, Settings. Edge to edge; content is capped at `MaxContentWidth` on tablets.
- **`StreakCard.kt`** — the home hero. Mascot inside a progress ring, huge "X días" counter, single subtext line that counts down to graduation in the species' accent color.
- **`StatsScreen.kt`** — four tabs: Overview (free) and Trends / Apps / Habits (Pro, blurred sample for Free users).
- **`InventoryScreen.kt`** — the Bestiary as a path (`BestiaryPath.kt`: first creature raised on top, going down, on the plain app background) or as numbered cards; `BeastScreen.kt` is one creature's page.
- **`SettingsScreen.kt`** — Apps to block, Protection (accessibility, battery, disable), Pro, About. The "Disable protection" row triggers `ConfirmDisableDialog`.
- **`OnboardingScreen.kt`** — seven steps, a night that turns into morning. **`WhatsNewScreen.kt`** shows once after updating; **`HowItWorksSheet.kt`** opens from Settings.
- **`ConfirmDisableDialog.kt`** — sad mascot + warning before breaking the streak.
- **`TipQuote.kt`** + **`Tips.kt`** — rotating motivational quote read from `string-array tips_quotes` in resources (so it localizes automatically).

### Navigation

`Navigation.kt` declares `sealed class Screen` and exposes `Screen.bottomTabs` as a getter (lazy on access — eager-init bites with `data object` static order). `ScreenContainer` cross-fades between tabs (no spatial direction).

### Internationalization

The app supports **English (default fallback), Spanish, French, German, Italian and Portuguese** via `res/values/strings.xml` (English) and `res/values-{es,fr,de,it,pt}/strings.xml`. Every new string must be added to all six. Every locale must also be listed in `res/xml/locales_config.xml` so it shows up in Android 13+'s per-app language picker. In French, species names are injected as "ta mascotte %s" rather than "ton %s", because possessives are gendered and *Tortue* is feminine. English lives in the unqualified `values/` so any locale Android can't match falls back to English instead of Spanish. Every user-facing string in code uses `stringResource(R.string.xxx)` / `pluralStringResource(R.plurals.xxx)` / `ctx.getString(...)`. Mascot level names and species names are `@StringRes` references on the enum. Rotating tips are a `string-array`. Date formatting respects `Locale.getDefault()` (system locale).

## Common tasks

### Refreshing detection hints when IG/YT push updates

1. Reproduce the unblocked Reel/Short on device.
2. `adb shell uiautomator dump` → pull `/sdcard/window_dump.xml` (UTF-16).
3. Find a `resource-id` unique to the short-video surface (not present in the normal feed).
4. Add to `DEFAULT_INSTAGRAM_REELS` or `DEFAULT_YOUTUBE_SHORTS` in `HintConfig.kt` (Facebook: `DEFAULT_FACEBOOK_REELS`, content-description substrings). Don't broaden to substrings that also match the normal feed (false positives close the host app).

### Adding another blocked app

1. Add the package name to `<queries>` in `AndroidManifest.xml` and to `Stats.BLOCKABLE_APPS` (plus `Stats.PRO_ONLY_APPS` if it is a Pro expansion — the free core stays IG/YT/TikTok).
2. New default hint list in `HintConfig.kt` + new branch inside `onAccessibilityEvent` in `BlockerService.kt`.
3. A `Counts` field + history key in `Stats` and a column in `StatsScreen` if it should have its own stats bucket.

### Adding a sixth mascot species

1. New enum entry in `MascotSpecies` with `id`, `displayNameRes`, `accentTint`, `tier` (new species are PRO — see the Free/Pro split rule).
2. Four webp sprites in `res/drawable-nodpi/` (`mascot_<id>_egg|cracking|hatchling|adult.webp`) + a new branch in `MascotSpecies.spriteRes`.
3. New `mascot_species_*` key in all six `strings.xml` files.
4. A `mascot_lore_*` string in all six languages and its branch in `loreRes`. The Bestiary path fits any number of species.
5. Update copy that hard-codes the count ("all 5 species" in `inventory_hero_subtitle_complete`, `howitworks_section_graduation_body`) in every locale.

### Known limits (architectural — do not "fix")

- Android sandboxing means the Reels/Shorts entry button cannot be hidden without root + Xposed. The app reacts *after* the user enters the surface, so a brief flash is expected.
- Only works inside native apps configured in `accessibility_config.xml`. Browsers are out of reach.
- Mascot art is pre-rendered webp sprites (4 per species). Adding a species means producing new art, not code; stars/aura are drawn in code so re-graduation needs no extra art.
