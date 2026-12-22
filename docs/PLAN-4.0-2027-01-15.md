# Plan — Basta! 4.0, the 15 January 2027 update

Written 2026-12-21. Status: **plan, nothing started.** Owner of decisions: Jose. Order of work, milestones and files: `docs/BUILD-4.0.md`. Clickable prototype: `docs/mockups/prototype-4.0.html`.

The app and bastareels.com promise "a major new version with new creatures and social features" on
2027-01-15, the day the Founder offer ends and the subscription starts
(`Premium.FOUNDER_CUTOFF_MS`, must not move again). This plan is what ships that day.

## 1. The story (keep the focus)

**"Basta! 2027 — don't do it alone."** One message, three pieces:

1. **Three new beasts** (Pro), decided 2026-12-21. Art quality over count: each one must be as good as the existing five.
2. **Rooms where friends raise a creature together** (the Nest), with a weekly ranking as a second
   tab — optional, behind "Continue with Google". Mockups: `docs/mockups/salas.html`.
3. **The subscription** (19,99 €/year, 3,99 €/month) replacing the Founder one-time purchase.

Everything else that does not serve that story is hidden, not deleted.

### In / out

| Feature | Decision | How |
|---|---|---|
| Coin shop, coins, accessories, companions | **Out for now** | Feature flag off (same idea as `ShopNav.ENABLED = false` on `release/3.0`), code stays. Coins keep accruing silently so nothing is lost when it comes back. |
| Year Wrapped / Wrapped stories | **Out until Dec 2027** | Already live in 3.0 — leave it live through 31 Dec, hide it in 4.0, re-enable for the next December. |
| Auras | Keep only if tied to streak/days protected | Decide during polish; drop if it reads as "shop". |
| Weekly summary, streak freeze, reminders | Keep | Already live in 3.0. |
| Referral reward, commit mode, scroll window (old 4.0 roadmap) | **Moved to 4.1** | Not in this release. |
| Global ranking, Pro social extras (challenges, leagues) | **Later** | Needs moderation and anti-cheat. |

## 2. Social — design

### Principles

- **Fully optional.** Without an account the app behaves exactly as today. Onboarding never asks for
  an account. No new bottom tab.
- **Free.** Groups and ranking are the growth loop; Pro extras come later. Core block stays free.
- **Minimum data.** Aggregate daily counters only. Never which apps, when, or how many Reels — the
  app is an accessibility tool and data leaving an AccessibilityService is scrutinized.
- **Kind.** Rank by **days protected this week**, never by Reels blocked (that rewards opening
  Reels). Weekly reset every Monday so nobody stays last forever. No "last place" shaming.
- **Offline-first.** No network → app keeps working; sync catches up later.

### Sign-in

- Only **"Continue with Google"** via Android Credential Manager (one tap, native account picker).
  No email/password.
- The app sends the Google ID token to the server; **BetterAuth** verifies it and opens a session.
- After sign-in: choose a **display name**; avatar = current mascot species. Email is never shown to
  other users.
- Session token stored in its own prefs file, **excluded** from Auto Backup
  (`backup_rules.xml` / `data_extraction_rules.xml` only include `reelblocker_prefs` — keep it so).
- **Delete account** in the app (Settings) and on a web page (`bastareels.com/delete-account`).
  Play requires both when an app lets users create accounts.

### Features in 4.0

Cooperation first, competition second. A group is called a **room** ("sala"); each room raises one
shared creature, **the Nest** ("el Nido"). Mockups of every screen: `docs/mockups/salas.html`.

**The Nest — rules**

1. **One nest per room.** The creator picks the egg when creating the room. Free species
   (Clásica, Dragón) always; Pro species only if at least one member is Pro — **verified by the
   server with RevenueCat**, never taken from the app (decided 2026-12-21). When a nest graduates,
   the room picks the next egg (same rule).
2. **A nest day counts when the majority holds.** A calendar day counts if **more than half** of the
   room's members were protected that day (room of 4 → 3). **In a room of 2, one is
   enough** (decided 2026-12-22: needing both made the most common room the hardest). Member count is taken
   at the start of the day, so joins and leaves don't change a day already in progress.
3. **It never breaks.** A day the majority fails simply doesn't count. The creature shows the
   existing `sad` rendering (`MascotCanvas`) after a day that didn't count, and recovers on the next
   day that does. No reset, so nobody is "the one who broke it".
4. **Levels mirror the personal mascot:** egg (0), cracking (3), hatchling (8), adult/graduation
   (21 nest days). Same sprites as the species — no new art.
5. **Graduation together at 21.** The creature goes into the **room bestiary**; every member at that
   moment gets a stamp on their profile: "Raised in the nest of <room>". Shareable card with the
   creature and all member avatars (`ShareCard.kt`). Then a new egg.
6. **Your streak stays yours.** The nest adds on top; personal streak, mascot and graduation work
   exactly as today and don't depend on the room.
7. **Evaluation:** a day is settled on the server once every member has synced it, or at the latest
   36 h after the day ends (unsynced members count as not protected). Uses each member's local
   date as already sent in `daily_stat`.

**Rooms**

- Create a room (name + egg) → share invite link/code (reuse `Invite.kt` share sheet). Join by link
  or code. Max **10 members**. Leave room. A user can be in up to 3 rooms.
- Room screen, tab **Nest**: the nest in the centre with progress ring "day N of 21", members around
  it with today's state (green protected, yellow pending, red fell), "Today: 2 of 4 — 3 needed",
  and an activity feed.
- Room screen, tab **Week**: ranking by days protected Mon–Sun, ties share the position (no
  tie-break that creates a last place), reset every Monday, last week's winner shown.
- **Cheers**: when a member breaks their streak, the others see it in the feed ("Ana lost her
  6-day streak") with a one-tap cheer that shows on her side.
- **Home card**: if in a room, a card under the personal mascot ("Your nest · Los del piso — day 9
  of 21 · missing Marcos"); if not, a dismissible "Raise a creature with friends" card.
- No push notifications in 4.0 (no Firebase): checked on app open and by the daily worker.

### Data sent (the whole list)

Per user per day: `date`, `protected` (bool), `streak` (int), `minutes_recovered` (int).
Plus account: Google subject id, email (from Google, stored, never shown), display name, mascot id.
Pro status is not sent by the app: the server reads it from RevenueCat (`basta-api/docs/api.md`,
"Pro verification") and caches it for 6 h.

### Server

Standard personal stack (personal `CLAUDE.md` Part 2; reference implementation `senadoc`):

- **Repo:** new private repo `basta-api` (account `jose99segura`). Next.js 16 App Router route
  handlers only (no UI except the delete-account page), Drizzle, BetterAuth, pnpm,
  `node:22-alpine`, `output: standalone`.
- **Host:** Coolify, project "Basta", app `basta-api`, domain **`api.bastareels.com`**
  (new A record at Hostinger → `51.195.223.171`). Delete-account page can live there and be linked
  from `bastareels.com`.
- **Database:** `basta_prod` database + role in `postgres-shared`. Migrations run manually as that
  role (rules 2–4). Covered by the existing "All databases" backup to B2 — verify in the bucket.
- **Compose:** `docker-compose.coolify.yml` with no `networks:`, `${VAR:?}` for every secret, log
  rotation anchor, healthcheck `/api/health`, non-root, `mem_limit` ~`384m` — recompute against
  what runs on the box at deploy time (last measured: ~3.4 GB available).
- **Tables (Drizzle):** BetterAuth's `user` / `session` / `account`; `profile` (display name,
  mascot); `room` (name, invite code, owner); `membership` (room, user, joined_at, left_at);
  `daily_stat` (user, date, protected, streak, minutes_recovered; unique user+date); `cheer`;
  `nest` (room, species, nest_days, started_at, graduated_at — one open nest per room);
  `nest_day` (nest, date, members, protected, counted; unique nest+date);
  `room_bestiary` (room, species, graduated_at, member ids); `stamp` (user, room, species, date).
- **Nest job:** a scheduled task (route called by a Coolify scheduled task, or a cron inside the
  container) settles finished days per the rule in "The Nest", advances `nest_days`, and graduates
  at 21. Idempotent: re-running a day changes nothing.
- **API:** `POST /auth/google` (BetterAuth), `GET/PUT /me`, `DELETE /me`, `POST /rooms`
  (name + species), `POST /rooms/join`, `POST /rooms/:id/leave`, `GET /rooms/:id` (nest, members'
  state today, feed), `GET /rooms/:id/week?week=`, `POST /rooms/:id/next-egg`,
  `POST /stats` (batch upsert of last 7 days), `POST /cheers`.
- **Portable:** `basta-api` must not depend on anything
  else on the VPS — own compose, own database dumpable with `pg_dump`, every secret via env, a
  "move to another host" section in its README. Google Cloud OAuth client in a Basta!-only project.
- **Abuse limits:** rate limit per user; server clamps `streak` to plausible values (can't jump by
  more than the days since last sync). Friends-only, so light anti-cheat is enough.

### App changes for social

- New `Social.kt` (client + local cache) and screens: sign-in sheet, create room (name + egg
  picker), room (tabs Nest / Week), invite sheet, join, graduation-together (reuses the
  `GraduationCelebrationScreen` layout), room bestiary. Entry points: the **Home nest card** and a
  **Settings section** (sign in / profile / rooms / delete account / sign out). Stamps shown in the
  personal Bestiary on the species card.
- Sync from the existing `StreakWorker` (daily) and on app open, only when signed in.
- After sign-in call `Purchases.logIn(<server user id>)` so RevenueCat and the server share the
  same user id (purchases of the anonymous user move onto it); `Purchases.logOut()` on sign-out.
- Deep link `https://bastareels.com/g/<code>` → opens the app on the join screen (App Links on
  the site, Play link with referrer if not installed).
- New dependencies: `androidx.credentials` + Google ID library; an HTTP client (Ktor or OkHttp).
- Strings in all 6 locales.

## 3. New creatures

- **Three new PRO species** (6th, 7th and 8th). Shortlist and art from the `mascot_gen/` pipeline; Jose
  picks the three. Four webp sprites each (egg, cracking, hatchling, adult) in `drawable-nodpi/`.
- **One room-only species** (added 22 Dec, working name Hidra): any room can pick its egg, it never
  hatches alone and does not count in the 8. Also needs four sprites.
- Code per `CLAUDE.md` "Adding a sixth mascot species": enum entry, `spriteRes`, `mascot_species_*`
  strings ×6, inventory constellation anchors for 6, 7 and 8 satellites (the Bestiary becomes 8 slots), copy that hard-codes "5 species"
  in every locale (`inventory_hero_subtitle_complete`, `howitworks_section_graduation_body`, …).
- Tests in `app/src/test/` already cover species selection and stars — extend for 8 species.

## 4. Subscription and release plumbing

- Build from `master` (RevenueCat). **Blocked until Jose finishes the RevenueCat setup** —
  `docs/MONETIZATION-2027.md` steps 1–7.
- Version **4.0, versionCode 400**.
- "What's new" screen on first open after update: 3 cards max (creatures, friends, the new Pro).

## 5. Play and legal

- **Data Safety form:** declare account info (email, name, user IDs) and app activity, each marked
  **optional**, encrypted in transit, deletable on request. Account deletion URL.
- `privacy.html` (6 languages on bastareels.com): new "Optional account and groups" section.
- Store listing (all locales): replace "no data collected" claims with "Works without an account;
  your data never leaves your phone unless you join a group." Replace "one-time payment, no
  subscription" lines on 2027-01-15.
- Release notes in every locale.
- Accessibility declaration copy stays as it is (`isAccessibilityTool`).

## 6. Who does what

### Jose (only you can)

| When | Task |
|---|---|
| **By 23 Dec** | RevenueCat account + project, Google Cloud service account, permissions in Play Console (credentials take up to ~36 h), steps 1–7 of `MONETIZATION-2027.md`. |
| By 23 Dec | Create/verify subscriptions `basta_pro_annual` and `basta_pro_monthly` in Play Console, active. |
| By 24 Dec | Pick the three new species from the shortlist. |
| By 24 Dec | OK to create the Coolify app, DNS record and `basta_prod` database/role. |
| Before the server deploy | RevenueCat **secret** API key (`sk_…`, v1) for the server's Pro check — goes only into Coolify as `REVENUECAT_SECRET_KEY`, never into the app or a repo. |
| By 24 Dec | Google Cloud OAuth client (Android type, package `app.reelblocker`, release + upload SHA-1) for Sign in with Google. |
| 3–6 Jan | Test on your phone; licence-tester purchases (Founder, yearly, monthly, restore, update from 3.0.1 keeps Pro). |
| 7–8 Jan | Submit for review (or approve that I do it). |

### Claude

Server, app code, species integration, hiding shop/Wrapped, strings ×6, privacy page, listing copy
drafts, tests, builds.

## 7. Timeline

| Dates | Work |
|---|---|
| 21–23 Dec | Hide shop/coins/accessories/companions behind a flag. Species shortlist. Server repo skeleton + schema. |
| 22–26 Dec | Server: auth, groups, ranking, stats, delete account. Deploy to Coolify, migrate, verify grants. |
| 22–28 Dec | Three beasts: art, sprites, code, strings, tests. |
| 27 Dec – 2 Jan | App social: sign-in, groups, ranking, invite deep link, sync, delete account, Settings section, Home card. |
| 10 Jan | Wrapped hides itself (season ends `YearWrapped.JANUARY_LAST_DAY`); nothing to do. |
| **2 Jan** | **Feature freeze.** Only fixes and polish after this. |
| 3–6 Jan | Device testing, `android-ui-review` on every new screen, 6 locales, What's new screen, privacy page, Data Safety, listing copy. |
| **7–8 Jan** | Submit 4.0 to Play review (up to 7 days). |
| 15 Jan | Founder window closes; 4.0 live; listing copy switches; announcement posts. |

## 8. Risks and fallbacks

| Risk | Fallback |
|---|---|
| RevenueCat not ready by ~28 Dec | Nothing from `master` can ship. Escalate immediately; worst case port creatures + flags to `release/3.0` (Play Billing) and add subscriptions there. |
| Social not solid by 2 Jan freeze | Ship 4.0 with creatures + subscription, social flag **off**; enable in 4.0.1 within ~2 weeks. The app keeps working without it by design. |
| Play rejects for account deletion / Data Safety mismatch | Both in the checklist above; deletion must work end-to-end before submitting. |
| Review takes the full 7 days | Submit by 8 Jan at the latest. |
| VPS memory | Recompute `mem_limit` before deploy; never raise a limit without lowering another. |

## 9. Definition of done

- Without an account: app identical to 3.0.1 minus shop/Wrapped; no extra prompts.
- With an account: sign in, create room, invite a second phone, both see the nest and the weekly
  ranking, cheer arrives, leave room, delete account removes all server rows.
- Nest: with a fake clock, a day with the majority protected advances it, a failed day shows the
  sad creature without reset, day 21 graduates for everyone, stamps appear, a new egg can be picked.
- Three new species hatch, evolve and graduate; the Bestiary shows 8; the room egg picker lists
  them as Pro.
- Founder → subscription switch tested with a fake clock; existing Pro buyers keep Pro.
- Server: migrations applied as `basta_prod`, ownership and grants verified, database present in
  the B2 backup bucket, healthcheck green, real screens checked (not just `/api/health`).
- Privacy page, Data Safety, listing copy and release notes updated in all locales.
