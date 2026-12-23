# Build plan — Basta! 4.0

Written 2026-12-21. Companion to `docs/PLAN-4.0-2027-01-15.md` (the *what* and *why*); this file is
the *order of work*: milestones, the files each one touches, and what "done" means for each.
Clickable reference for every screen: `docs/mockups/prototype-4.0.html` (build with
`bash docs/mockups/build.sh`).

## Ground rules

- **Branch:** work on `master` in small commits, one milestone step per commit. On the 2 Jan freeze,
  cut `release/4.0` (worktree `C:\Personal Dev\ReelBlocker-4.0`) and only fix there.
  `release/3.0` stays as the hotfix line for what is live until 4.0 ships.
- **No 3.0.2 release (decided 2026-12-22):** its fixes ship in 4.0, which already has them (Founder
  dates computed from the cutoff, `java.time` on Android 7, monthly price 3,99 €). Until 4.0 is out,
  3.0.1 keeps the old December dates, announces 2,99 €/month and fails on Android 7.0/7.1.
  `release/3.0` still holds a ready 3.0.2 in case 4.0 slips.
- **Everything new behind a flag** in one place, so any piece can be switched off at freeze without
  touching code paths:

  ```kotlin
  object Features {
      const val SHOP = false          // shop, coins UI, accessories, companions (coins still accrue)
      const val SOCIAL = true         // sign-in, rooms, nest, ranking
      const val NEW_SPECIES = true    // 6th–8th species
      const val WHATS_NEW_40 = true
  }
  ```
  `ShopNav.ENABLED` becomes `Features.SHOP`.
- **Every milestone ends green:** `gradlew testDebugUnitTest` + `assembleDebug`, installed on the
  test phone (`adb -s 57021FDCR0014N`), strings in all 6 locales.
- **Server and app meet at a written contract** (`basta-api/docs/api.md`, JSON shapes) so both
  sides can be built in parallel against a fake.

## Dependency map

```
M0 Foundations ──┬── M1 Species (placeholder art) ── art drop-in when Jose picks
                 ├── M2 Server ── deploy (needs Jose's OK) ──┐
                 └── M3 App social (against fake server) ────┴── M4 Integration
M5 Subscription  (blocked on RevenueCat, independent of the rest)
M6 Release: What's new, legal, listing, device test, submit
```

M1, M2 and M3 can run at the same time; each touches different files.

---

## M0 — Foundations (21–22 Dec)

| Step | Files | Done when |
|---|---|---|
| Bring the 3.0.1 fixes onto master | diff `release/3.0`..`master` in `app/src/main/java` (Reminders, PremiumPaywall, ProfileLevelChip…) | `git diff release/3.0 master -- app/src/main/java` shows only intended 4.0 differences |
| `Features` object; shop hidden | new `Features.kt`; `Shop.kt`, `MainActivity.kt`, `InventoryScreen.kt`, `ProfileLevelChip.kt` (same 4 call sites `bf21ba9` changed on `release/3.0`) | no coin chip, shop, accessory or companion entry anywhere; coins still accrue |
| Wrapped | none — `YearWrapped.seasonYear` already returns null after 10 Jan | test: `shouldShow(2027-01-15, …) == false` |
| Version | `app/build.gradle`: `versionCode 400`, `versionName "4.0"` | build reports 4.0 (400) |
| Debug fake clock | a debug-only "today override" read by `Streak`, nest and Founder logic | can test day 21 and the 15 Jan switch without waiting |

## M1 — Three new species (22–28 Dec, art in parallel)

Code does not wait for the art: start with working names `FENIX`, `KRAKEN`, `KITSUNE` and
placeholder sprites (tinted copies of existing eggs), swap names and webps when Jose picks.

| Step | Files | Done when |
|---|---|---|
| Enum entries, tier PRO, accent tints | `MascotSpecies.kt` | 8 entries, 3 FREE-locked |
| Sprites ×12 | `res/drawable-nodpi/mascot_<id>_{egg,cracking,hatchling,adult}.webp` | `spriteRes` covers 8×4 |
| Names ×6 locales | `values*/strings.xml` `mascot_species_*` | lint finds no missing translation |
| Bestiary for 8 | `InventoryScreen.kt` constellation anchors; "NEW" badge until seen; detail sheet with story + "Unlock with Pro" (prototype: Bestiario → Ficha) | matches the prototype at 360 dp and large font |
| Copy that says "5" | `inventory_hero_subtitle_complete`, `howitworks_section_graduation_body`, paywall perks, ×6 | grep finds no hard-coded 5 |
| Tests | `MascotSpeciesTest`, `CollectionLogicTest` | random next species, stars and level-up choices correct with 8 |
| Art (Jose + `mascot_gen/`) | — | 12 final webps at the quality of the current five, by 28 Dec |

**Fourth species, only in rooms (added 22 Dec):** `HIDRA` (working name, placeholder art). It is
`roomOnly`: outside `available()`, the 8 of the personal Bestiary, the stars and the next-egg pool;
any room can pick it (`forRooms()`), and the room's stamp discovers it in the Bestiary. Not worth
more than the others, just different: a reason to open a room. It stays hidden while
`Social.available` is false. **Needs 4 final webps (`mascot_hidra_*`) before the 2 Jan freeze**;
without them, drop it from `forRooms()` and `ROOM_SPECIES`, and from the "What's new" rooms text.

## M2 — Server `basta-api` (22–27 Dec)

**Status 2026-12-22:** every endpoint, the nest job and a private panel (`/admin`) are built and
tested locally (79 tests). The code is in the private GitHub repo `basta-api`. Missing: the
delete-account web page (needs the Google client) and the deploy. On a busy PC some integration
tests can hit the 5 s limit; rerun them alone, or with `--testTimeout=30000`, before suspecting a lock.

New private repo `C:\Personal Dev\basta-api` (account `jose99segura`), shaped like `senadoc`
(copy its `Dockerfile`, compose files, Drizzle and BetterAuth setup; no template).

| Step | Done when |
|---|---|
| Skeleton: Next.js 16 route handlers, Drizzle, BetterAuth, local `docker-compose.yml` (`basta_dev_db`, `pgvector/pgvector:pg18`) | `pnpm dev` answers `/api/health` |
| Schema + first migration (tables in the plan, §Server) | `drizzle-kit migrate` runs clean on the dev DB |
| `POST /auth/google` (BetterAuth, Google ID token) + `GET/PUT/DELETE /me` | delete removes every row of that user |
| Rooms: create (name + species, Pro rule), join by code, leave, max 10, max 3 per user | integration tests |
| Pro check with RevenueCat (`src/lib/pro.ts`, cache 6 h, forced re-check on Pro eggs) — **done 2026-12-21** | unit tests; needs `REVENUECAT_SECRET_KEY` to work for real |
| `POST /stats` (7-day batch upsert, streak clamp) | rejects impossible streak jumps |
| **Nest rule as a pure function** `settleDay(members, protectedSet) → counted` + job that settles days (all synced or 36 h), advances, graduates at 21, writes `room_bestiary` + `stamp` | unit tests: majority, ties (2 of 4 doesn't count, 1 of 2 does), joins mid-day, idempotent re-run, graduation |
| `GET /rooms/:id` (nest, today's state, feed), `GET /rooms/:id/week`, `POST /cheers`, `POST /rooms/:id/next-egg` | shapes match `docs/api.md` |
| Delete-account web page | works without the app |
| **Deploy (needs Jose's OK):** `basta_prod` DB + role, A record `api.bastareels.com`, Coolify app, `docker-compose.coolify.yml` (no `networks:`, `${VAR:?}`, log rotation, healthcheck, non-root, `mem_limit` recomputed), manual migration as `basta_prod`, ownership + grants checked, DB seen in the B2 backup | checklist in personal `CLAUDE.md` Part 2, all 10 steps |

## M3 — App social (24 Dec – 2 Jan)

Built against a fake `SocialApi` first, so it does not wait for the deploy.

**Status 22 Dec: written and seen on the Pixel, light and dark, against the fake server.** The rooms
screens were then redesigned with the app's own pieces (`RoomPage`, `Segments`, `creatureGlow`, a
podium where ties share a step). Not seen yet: the cheer button, a room with many friends, the third
podium step, small screens and large text (use an emulator: never resize the owner's phone), and
the app against the real server. Differences from the table below:

- Rooms have their own bottom tab (`Screen.Rooms`), replacing the dismissible Home invite card;
  Home only summarises existing nests. Rooms are Pro, creating and joining (`pro_required`).
- `Features.WRAPPED = false` and no "new species in 2027" teaser: 4.0 ships in January.
- Visual redesign, applied to the app; design source: `docs/mockups/redesign.src.html`.
- HTTP uses `HttpURLConnection` like `HintConfig`, no OkHttp.
- `local.properties` needs `social.apiUrl` and `google.webClientId` (the *web* OAuth client id).
  Missing either: debug uses `FakeSocialApi`, release hides everything social (`SocialBackend`).
- Server live at `https://api.bastareels.com` since 2026-12-23 (runbook in `basta-api/docs/DEPLOY.md`).
  Tested the same day from Basta Dev on the Pixel: Google sign-in, profile, the Pro check (refused, then
  accepted after a one-month promotional `pro` granted to Jose's account until 2027-01-23), creating a
  room and syncing days. Still untested: a second member joining, cheers, a day settling, invite links
  in a release build. Google let in an account that was not a listed test user.
- Google sign-in set up 2026-12-23 in Google Cloud project `basta-518608`: consent screen (external,
  **testing mode**) and three OAuth clients: web (server), Android `app.reelblocker` with the Play
  app signing SHA-1, Android `app.reelblocker.debug` with the debug SHA-1. A release build signed
  locally with the upload key has no client: test sign-in with Basta Dev or a Play internal track.
  Before launch: publish the consent screen (Público → Publicar app).
- Signing out does **not** call `Purchases.logOut()`: it would start an anonymous RevenueCat user
  and take Pro away on that phone. `Premium.linkAccount` moves the purchase on sign-in.
- The app keeps a 7-day protected log (`SocialDays`) because `Streak` only stores a counter.
- `/g/<code>` for people without the app is a redirect to Play in `site/deploy/nginx.conf`
  (needs a site deploy). Links only open the *release* package; the `.debug` build is not in
  `assetlinks.json`.
- Texts that still say everything stays on the phone, to reword before release (M6):
  `service_description`, the in-app privacy screen, the privacy page and the Play listing.

| Step | Files | Done when |
|---|---|---|
| Client + cache | new `Social.kt` (`SocialApi` interface, OkHttp impl, fake impl for debug), own prefs file `social_prefs` **not** in backup rules | offline: app identical to without account |
| Sign-in | Credential Manager + Google ID (`androidx.credentials`); sign-in sheet (prototype: "Entrar con Google"); then `Purchases.logIn(<server user id>)`, `logOut()` on sign-out | token stored, display name chosen, avatar = species; a Pro user can pick a Pro egg |
| Create / join room | `RoomCreateScreen` (name + egg picker over the 8 species plus the Hydra, Pro rule) and join-by-code sheet | |
| Room screen | `RoomScreen` with tabs Nest / Week, seats around the nest, "today 2 of 4", feed + cheer, sad state | matches prototype |
| Invite | reuse `Invite.kt` share; deep link `bastareels.com/g/<code>` (intent filter + `assetlinks.json` on the site) | link opens the join sheet; without the app goes to Play |
| Graduation together | reuse `GraduationCelebrationScreen` layout + `ShareCard` with member avatars | stamp shows in the personal Bestiary |
| Entry points | Home nest card / dismissible invite card (`StreakCard.kt` area in `MainActivity`), Settings section "Friends and rooms" (`SettingsScreen.kt`) | no new bottom tab |
| Sync | `StreakWorker` daily + on app open, only when signed in | |
| Delete account / sign out | Settings + confirm dialog | back to signed-out state |
| Strings ×6 | all new screens | |

## M4 — Integration (31 Dec – 2 Jan)

Point the app at `api.bastareels.com`; two phones (or phone + emulator) run the definition of done
in the plan §9 with the fake clock. **2 Jan: freeze** — anything not solid flips its `Features`
flag off (fallback: social in 4.0.1).

## M5 — Subscription (waiting for Google to accept the service account)

**Set up 2026-12-23:** Play subscriptions `basta_pro_monthly` (base plan `monthly`) and
`basta_pro_annual` (base plan `annual`) are active. RevenueCat project "Basta!" has the Play app,
the three products, entitlement `pro` and the current offering `default`. The public key is in
`local.properties`. Play adds VAT on top of the price typed in: 3,30 € and 16,52 € were entered to
get 3,99 € and 19,99 € in Spain. Google Cloud project `basta-518608`,
service account `revenuecat`, invited in Play for this app only; its JSON is saved in RevenueCat.
Product checks pass; "Can validate subscription purchases" still fails (Google takes up to 36 h:
check again from 24 Dec, evening of the 25th at the latest). If it still fails then, grant the
permissions account-wide. **Still missing:** that check, "Connect to Google" (step 8), test purchase.

`docs/MONETIZATION-2027.md` steps 1–7 by Jose, then: `revenuecat.apiKey` in `local.properties`,
paywall per prototype (yearly preselected, new beasts first in the perks), Founder → subscription
switch tested with the fake clock, update from 3.0.1 keeps Pro. **If not unblocked by 28 Dec,**
escalate (fallback in the plan §8).

## M6 — Release (3–8 Jan)

What's new screen (3 cards, once, `Features.WHATS_NEW_40`) · `android-ui-review` on every new
screen · privacy page section ×6 · Data Safety (optional account data, deletion URL) · listing and
release notes ×6 · licence-tester purchases · signed bundle from `release/4.0` · submit 7–8 Jan.

---

## Waiting on Jose

| By | What | Unblocks |
|---|---|---|
| 25 Dec | Nothing to do: re-check the RevenueCat credentials (Google delay) | M5, any release build from master |
| Before deploy | RevenueCat secret key (`sk_…`) for the server, set only in Coolify | Pro eggs in rooms |
| Before launch | Publish the Google consent screen (OAuth clients done 23 Dec) | M3 sign-in for everyone |
| 24 Dec | The three species (names + concept) | M1 final names/strings |
| 28 Dec | Final art for the three | M1 done |
| 1 Jan | The Hydra: name and 4 final webps | keeping it in 4.0 (see M1) |

## First session of work (what starts now)

1. M0 completely (fixes onto master, `Features`, shop hidden, version, fake clock) — one commit each.
2. In parallel: M2 skeleton + schema + nest pure function with tests in the new `basta-api` repo
   (local only, nothing deployed).
3. Then M1 with placeholder names and art.
