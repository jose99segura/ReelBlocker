# Monetization plan 2027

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
