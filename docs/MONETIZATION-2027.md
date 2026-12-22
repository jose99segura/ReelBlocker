# Monetization plan 2027

> **Update 2026-12-22 — monthly price 2,99 € → 3,99 €; the year stays at 19,99 €.** Decided before
> either subscription exists in Play Console, so nobody pays the old price. Any
> 2,99 €/month below is superseded.
>
> **Update 2026-12-13 — cutoff moved again, to 2027-01-15.** Reason: the subscription should launch together with a big update (new creatures + social features to beat the dopamine loop, see `SOCIAL-2027.md`), so the 19,99 €/year has something new behind it. The paywall banner, countdown, reminders and bastareels.com now announce that. Every date below that says 2026-12-15 now means 2027-01-15. **Needs an app release live before 2026-12-15 00:00 UTC**: installed 3.0 builds still flip to subscription on the old date.
>
> **Update 2026-12-02 — cutoff moved to 2026-12-15** (the day the subscription version ships); every "2027-01-01" below now means 2026-12-15.
>
> **Update 2026-12-02 — final prices:** from 2027-01-01 Pro is **subscription only: 19,99 €/year
> (`basta_pro_annual`) or 2,99 €/month (`basta_pro_monthly`), no lifetime plan.** `basta_pro` (5,99 €
> one-time) is sold only until the cutoff and its price is never raised; Founders keep Pro forever.
> Anything below that mentions 14,99 €/year, 24,99 € lifetime or raising `basta_pro` is superseded.
> RevenueCat offering: `$rc_lifetime` → `basta_pro` (Founder window), `$rc_annual` →
> `basta_pro_annual`, `$rc_monthly` → `basta_pro_monthly`; entitlement `pro` on all three.

Status: **decided 2026-11-30** — pricing switch implemented in code (annual + lifetime from
2027-01-01; `CLAUDE.md` "Monetization model" updated). Written 2026-11-09 from a strategy discussion;
the feature ideas further down are still proposals.

## Implementation status (2026-11-30)

Done in the app (switches itself at `Premium.FOUNDER_CUTOFF_MS`, no release needed on Jan 1):

- `Premium.kt`: annual subscription `basta_pro_annual` (SUBS) next to lifetime `basta_pro` (INAPP);
  both queried, `launchPurchase(activity, plan)`, Pro kept if either is owned.
- Paywall: before the cutoff, one Founder CTA + banner "From [date]: 14,99 €/year or 24,99 € lifetime.
  Become a Founder today for 5,99 €, forever." From the cutoff, plan picker (annual preselected).
- Settings and Stats upsell copy switch at the cutoff ("no subscription" stops being shown).

Manual steps in Play Console (the user's, not automated):

1. **Now:** create subscription `basta_pro_annual`, auto-renewing base plan, yearly, 14,99 € (let Play
   convert other countries; review regional prices). Activate it. No free trial.
2. **Mid-December:** ship the release with this code so the new Founder banner runs through the
   holidays.
3. **2027-01-01:** raise `basta_pro` to 24,99 € (applies the moment it is saved — not before), and
   change the store listing lines that say "one-time payment, no subscription" in every locale.

## RevenueCat (decided 2026-11-30, same January release)

Why: one place for purchases, subscriptions and their status, readable by the server too, and
revenue figures that third parties can verify (Google Play has no such connector).

What changed in the app:

- `Premium.kt` uses the RevenueCat SDK (`com.revenuecat.purchases:purchases:11.4.3`) instead of
  BillingClient. Same public API (`isPro`, `isProLive`, `priceLabel`, `annualPriceLabel`,
  `launchPurchase(activity, plan)`, `restore`, Founder stamping in `grantPro`, the
  `is_pro_purchased` cache BlockerService reads). Pro = entitlement `pro` active.
- Prices and packages come from the **current offering**: its `$rc_annual` package (annual) and
  `$rc_lifetime` package (lifetime).
- First launch after the update calls `syncPurchases()` once (`revenuecat_synced` pref) so existing
  one-time buyers and Founders are sent to RevenueCat and keep Pro; Pro is never revoked during that
  launch.
- RevenueCat 11.x needs Kotlin 2.2 and Billing 9.1.0: the project moved from Kotlin 1.9.24 to 2.2.21
  and to the `org.jetbrains.kotlin.plugin.compose` Gradle plugin (no more `composeOptions`).
- The public SDK key is not committed: `revenuecat.apiKey=goog_...` in `local.properties` (or
  `-PREVENUECAT_API_KEY=`). Release builds refuse to run without it; a debug build without it
  crashes on launch with a clear message.

Jose's manual steps (in this order, before the mid-December release):

1. Play Console: create the subscriptions `basta_pro_annual` (auto-renewing yearly base plan,
   19,99 €, no trial) and `basta_pro_monthly` (auto-renewing monthly base plan, 3,99 €, no trial) and
   activate them. Keep `basta_pro` as is (never raise it).
2. RevenueCat: create an account and a project "Basta!", add a **Google Play** app with package
   `app.reelblocker`.
3. Google Cloud: create a service account with access to the Play Developer API, download its JSON
   key, and in Play Console → Users and permissions invite that service account with financial data
   and order management permissions. Upload the JSON to RevenueCat (Play app → Service account
   credentials). Credentials can take up to ~36 h to become valid.
4. RevenueCat → Product catalog: import products `basta_pro` (one-time, **non-consumable**),
   `basta_pro_annual` and `basta_pro_monthly` (subscriptions, base plans).
5. RevenueCat → Entitlements: create `pro` and attach all three products.
6. RevenueCat → Offerings: create offering `default`, mark it **current**, add packages `$rc_lifetime`
   → `basta_pro`, `$rc_annual` → `basta_pro_annual` and `$rc_monthly` → `basta_pro_monthly`.
7. RevenueCat → API keys: copy the **public Google** key (`goog_...`) into `local.properties` as
   `revenuecat.apiKey=goog_...`. Never the secret key.
8. **Required:** RevenueCat → Google Real-Time Developer Notifications (Pub/Sub topic) so renewals and
   cancellations update in real time. Also in Play Console enable the subscriptions' **grace period**
   and **account hold** to cut involuntary churn. Keep the RevenueCat and Google Cloud projects
   dedicated to Basta! only.
9. Test with a licence tester before release: Founder purchase, yearly and monthly purchase, restore, and an
   existing buyer's phone updating from 2.1.0 (Pro must survive).

Proposed text for `CLAUDE.md` (not applied — another session asked for it, and CLAUDE.md edits
should come from Jose or the main session): in "Monetization model", add "Purchases go through
RevenueCat (entitlement `pro`, current offering with `$rc_annual` and `$rc_lifetime`); the public
key lives in `local.properties` as `revenuecat.apiKey`." In "Architecture → State", change the
`Premium.kt` line to "RevenueCat wrapper (on top of Play Billing) for Pro: annual subscription or
lifetime; caches `is_pro_purchased` for BlockerService." In "Build / run", note Kotlin 2.2.21 with
the Compose compiler Gradle plugin and the required `revenuecat.apiKey`.

## Previous status

Originally a proposal: it contradicted the "one-time IAP only, no subscription" rule in `CLAUDE.md`.

## Where we are (2026-11-09)

- 15 real Pro purchases since the first one on 2026-09-03 (excluding 4 test orders in June and 2
  cancelled ones). 12 of the 15 landed in October–November, accelerating, with Meta ads switched off.
- Gross ≈ 87 € (EUR, CAD, KRW, RSD, SAR, USD; FX approximate). Net to us ≈ 60 € after VAT and Play's
  15 % fee. Exact figure: Play Console → Financial reports.
- Price today: 5,99 € one-time (Founder window). The paywall publicly promises a rise to 8,99 € on
  2027-01-01 (`Premium.FOUNDER_CUTOFF_MS`).

## The problem

The product validates (people buy it organically), but the model caps revenue: ~4 € net per customer,
once, forever. Opal-style competitors charge ~100 $/year. Android users already pay less than iOS
users, and the app carries ongoing maintenance cost (IG/YT/FB UI changes, Play accessibility policy).
One-time 5,99 € can produce side income, not a living.

## Proposed pricing from 2027-01-01

| Plan | Price |
|---|---|
| Annual subscription | 14,99 €/year |
| Lifetime (existing `basta_pro` product) | 24,99 € |
| Founders (bought before the cutoff) | keep Pro forever, nothing changes |

Regional pricing via Play Console on top (lower in LATAM / Eastern Europe, higher in Nordics,
Switzerland, UK) — sales already come from KR, RS, SA, CA.

Later (spring 2027, with 50+ sales): A/B the prices with Play Console price experiments rather than
guessing.

## Timeline

1. **Now – early December: build**
   - Create the annual subscription in Play Console. Do **not** change `basta_pro`'s price yet — Play
     applies price changes immediately.
   - `Premium.kt`: subscription support alongside the one-time product; existing Pro stays Pro.
   - Paywall: two options (annual / lifetime).
   - Founder banner copy, all 6 locales: from "price rises to 8,99 €" to roughly
     "From Jan 1: 14,99 €/year or 24,99 € lifetime. Become a Founder today for 5,99 €, forever."
2. **Mid-December: release** so the new message runs through the holidays. "5,99 € forever instead
   of 24,99 €" is a much stronger and still honest urgency lever than "instead of 8,99 €".
3. **2027-01-01: flip** — the app switches paywall automatically via `FOUNDER_CUTOFF_MS`; raise
   `basta_pro` to 24,99 € in Play Console the same day.

Rule: **the date does not slip.** If the subscription work is not ready, still raise the price on
Jan 1 (even if only to 8,99 €). Moving a publicly announced deadline destroys trust in the Founder
mechanic.

## Features that justify a recurring payment

A subscription needs something new or ongoing every month. Core blocking (Reels + Shorts + TikTok)
stays free — never take features away from existing free users.

### Before 2027-01-01 (make the paywall worth 15 €/year)

1. **Schedules / modes** — e.g. "Night mode" blocks whole IG/TikTok 23:00–07:00, "Study mode" 2 h
   without social apps. Builds on the existing whole-app block and `Breaks`. The #1 paid feature in
   this category.
2. **Streak freeze** — 1–2 per month that protect the streak on a missed day (Duolingo pattern).

### Q1 2027

3. **Guided 21-day program** — a 30-second daily micro-lesson (why scrolling hooks, dopamine, what to
   do with an urge), ending at the day-21 graduation. Also strengthens the assistive-tool positioning
   in Play review.
4. **Urge stats** — how many times you tried to enter Reels, by hour and weekday; time recovered per
   month/year ("94 hours recovered this year"). Plus a weekly/monthly shareable summary card.

### Ongoing (the "always something new" promise)

5. **New species on a fixed calendar** — one per quarter ("Bestiary 2027"), announced with dates.
6. **"Always-updated protection"** — remote hint updates via `HintConfig` already happen silently;
   name and surface them as a Pro benefit.
7. **More apps** — Snapchat Spotlight, X video, Reddit, Pinterest. Each one is an announcement.

## Social / friends (deferred)

A full friends system needs a backend and accounts, conflicts with the "your data never leaves the
phone" promise, and leaderboards fit badly with an ADHD/anxiety audience. Do the backend-free version
first:

- "Challenge a friend" share card / link using the existing `ShareCard`.
- Weekly shareable summary card.
- Invite reward (cosmetic, e.g. aura colour) via Play Install Referrer — no own server.

Only if those cards get shared a lot: an opt-in backend mode of small private groups (2–5 people,
streaks only, no rankings).

## Also pending (not monetization)

- New launcher icon (eb1 egg) is not committed yet and needs a release to reach installed users;
  the Play listing icon has been in review since 2026-11-09.
