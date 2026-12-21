# Social update 2027 (friends and rankings)

Status: **planned for 4.0 (2027-01-15), not started.** Written 2026-12-13 from a strategy
discussion. The concrete design and schedule (optional "Continue with Google", private groups of up
to 10, weekly ranking by days protected, `basta-api` on Coolify) are in
`docs/PLAN-4.0-2027-01-15.md`; it supersedes the "Minimal first version" below.

Goal: make Basta! social so people compete with friends, as the major change of the first 2027
update. It gives the subscription a recurring reason to stay (see `MONETIZATION-2027.md`) and is a
growth loop (each invite brings a friend).

Origin: a user (Safoora, 2026-12-12) suggested ranking users by Reels. The idea is good; the metric
as stated is not (see "Metric").

## What changes in the architecture

Today the app has **no server**; everything lives in `reelblocker_prefs`. This would be the first
backend, so it also changes what the Play listing, privacy policy and Data Safety form say.

- Backend: the standard personal stack (Next.js + Drizzle + BetterAuth on the Coolify VPS, database
  in `postgres-shared`, see the personal `CLAUDE.md` Part 2). Check the RAM budget first: each app
  takes what the others leave.
- Never reuse Control C infrastructure or accounts.
- The app must keep working fully offline and without an account. Social is opt-in.

## Decisions

1. **Metric: do not rank by Reels blocked.** It rewards opening more Reels. Rank by streak days,
   days protected or time recovered (`LifeCalc`).
2. **Friends only first, no global leaderboard.** Private groups via code or link (there is an
   `Invite.kt` in the app that may be a base; not reviewed). A global board needs moderation and
   anti-cheat; the numbers are reported by the phone and can be faked, which matters little among
   friends.
3. **Send aggregate counters only**, never content or per-app activity. The app is declared as an
   accessibility tool (`isAccessibilityTool`) and Google Play is sensitive about data leaving an
   AccessibilityService. Update the Data Safety form, `privacy.html` and the listing before release.
4. **Opt-in and kind.** The audience includes people with ADHD or anxiety. Prefer shared challenges
   over a last place that shames. No pressure to join.
5. **Free/Pro:** friends and a basic ranking are Free (growth engine). Extras (challenges, leagues)
   are Pro. The core block stays free, as in the Free/Pro rule in `CLAUDE.md`.

## Minimal first version

- Friend code, group of up to ~10, anonymous identifier plus display name (no email).
- Weekly ranking by days protected.
- A notification when someone in the group breaks their streak.

## Open questions

- Friends only, or also a global ranking later?
- Where to host and how much RAM it gets on the VPS.
- Do Founders get the extras of the social update? (They keep Pro forever, so they should.)

## Pricing date: keep 15 December or move to 15 January?

**Decided 2026-12-13: moved to 2027-01-15**, justified publicly by the big update shipping that day
(new creatures + social features to beat the dopamine loop). The analysis below is kept for the
record; the recommendation at the time was to keep 2026-12-15. `CLAUDE.md` now says the cutoff has
been moved twice and must not move again.

Risk accepted: the app now promises that update for that date.

For moving to 2027-01-15:
- One more month of Founder sales at 5,99 €.
- The subscription (19,99 €/year) is easier to justify if it launches together with the social
  update, not before it.

Against (recommended: keep 2026-12-15):
- The date is public and sold as honest scarcity (paywall, Home countdown, reminders, ads, posts).
  A second move costs credibility, and that is the whole point of the Founder mechanic.
- It is two days away: a change needs an app release and a site update live in time, and Play
  review is not instant.
- Founders can be rewarded without moving it: "Founders get every future feature, including the
  social update".
