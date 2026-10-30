# Meta ads — first test (Spain vs Mexico)

Goal: measure the real cost per install of Basta! from Meta, not to grow.
Budget: 5 €/day for 14 days (~70 € total), split across two ad sets.
No Meta SDK in the app — it would break the "No data collected" Data safety
declaration. Installs are measured in Play Console through the referrer UTM.

## Tracked links

| Ad set | Link |
|---|---|
| Spain | `https://play.google.com/store/apps/details?id=app.reelblocker&referrer=utm_source%3Dmeta%26utm_medium%3Dpaid%26utm_campaign%3Des_test1` |
| Mexico | `https://play.google.com/store/apps/details?id=app.reelblocker&referrer=utm_source%3Dmeta%26utm_medium%3Dpaid%26utm_campaign%3Dmx_test1` |

Play Console shows these under acquisition reports by UTM source/campaign,
usually with a ~2-day lag.

## Before starting

1. A Facebook Page and an Instagram account for Basta! (ads run under a Page).
2. A Meta ad account under the personal identity, with a payment method.
3. 2.0.7 approved and live, so ad visitors see the newest listing.

## Campaign setup (Ads Manager)

1. **Create → Objective: Traffic.** Conversion location: **Website**
   (paste the tracked Play link). Do not use "App promotion": it needs the SDK.
2. **Campaign budget off**; budget per ad set so both countries get spend.
3. **Ad set "ES – test 1"**
   - Budget: 2,50 €/day. Schedule: 14 days.
   - Location: Spain. Age 18–44. All genders. Language: Spanish.
   - Detailed targeting: none (broad). Meta finds scrollers on its own.
   - Placements: **Manual** → Instagram Reels, Facebook Reels,
     Instagram Stories, Facebook Stories.
   - Devices: **Mobile → Android only** (the app is Android-only; iPhone
     clicks are wasted money).
   - Optimisation: Link clicks.
4. **Ad set "MX – test 1"**: duplicate, change location to Mexico, swap the
   link and use the Mexico copy.
5. **Ad**: one 9:16 video (see script), primary text + headline below,
   call to action **Install now** / **Download**.

## Meta ad policy — avoid

- No personal-attribute claims about the viewer: never "¿Tienes TDAH?",
  "Si tienes ansiedad…". Talk about the behaviour, not the person.
- No before/after health promises. "Get your time back" is fine;
  "cure your addiction" is not.

## Video script (9:16, 10–15 s, record with the phone's screen recorder)

| Time | Screen | Overlay text |
|---|---|---|
| 0–2 s | Thumb scrolling Instagram Reels fast | "Solo iba a mirar un mensaje…" |
| 2–5 s | Open a Reel → Basta! sends you back instantly; the block pill with the mascot appears | "Basta! te saca de los Reels. Solo." |
| 5–9 s | Home: streak ring, mascot egg → adult | "Cada día sin scroll, tu mascota crece" |
| 9–12 s | Bestiary / streak count | "Instagram, YouTube Shorts y TikTok" |
| 12–15 s | App icon + "Disponible en Google Play" | "Gratis. Sin anuncios. Sin datos." |

Edit in CapCut or similar; burn the text in (most Reels are watched muted).
No music with copyright issues — use Meta's sound library or none.

Fallback while the video isn't ready: the static images in
`marketing/social/es/` work as Stories/Reels image ads, usually at a higher
cost per click.

## Copy — Spain

Primary text (pick one per ad, test the rest later):

1. ¿Abres Instagram para una cosa y sales 40 minutos después? Basta! detecta los Reels, los Shorts y el feed de TikTok y te saca automáticamente. El resto de la app sigue funcionando.
2. Sin desinstalar nada. Sin fuerza de voluntad. Basta! cierra los Reels y los Shorts por ti en menos de un segundo. Gratis, sin anuncios y sin recoger datos.
3. Cada día sin scroll, tu mascota crece. Basta! bloquea Reels, Shorts y TikTok y convierte dejar de hacer scroll en una racha que no querrás romper.

Headlines: "Bloquea Reels y Shorts" · "Recupera tu tiempo" · "Basta! — gratis en Google Play"

## Copy — Mexico

1. ¿Abres Instagram para una cosa y sales 40 minutos después? Basta! detecta los Reels, los Shorts y el feed de TikTok y te saca automáticamente. Lo demás de la app sigue funcionando.
2. Sin desinstalar nada. Sin fuerza de voluntad. Basta! cierra los Reels y los Shorts por ti en menos de un segundo. Gratis, sin anuncios y sin recolectar datos.
3. Cada día sin scroll, tu mascota crece. Basta! bloquea Reels, Shorts y TikTok y hace que dejar el celular sea una racha que no vas a querer romper.

Headlines: "Bloquea Reels y Shorts" · "Recupera tu tiempo" · "Basta! — gratis en Google Play"

## More copy — by angle (Spain)

Meta shows ~125 characters of the primary text before "ver más": the first
line must work on its own. Test angles, not words: one ad per angle, same
video, and keep the winner.

| Angle | Primary text |
|---|---|
| Time math | Una hora al día en Reels son 15 días al año. Basta! te saca de los Reels, los Shorts y TikTok en cuanto entras. Tú decides qué hacer con esos 15 días. |
| No willpower | La fuerza de voluntad no gana a un algoritmo. Basta! no te pide que aguantes: cierra los Reels por ti, al instante, cada vez. |
| Keep the app | No hace falta borrar Instagram. Sigue con tus mensajes, tus amigos y tus fotos. Basta! solo quita la parte diseñada para engancharte: los Reels. |
| Honest hook | Abres Instagram para contestar un mensaje. 40 minutos después sigues en Reels. No es falta de voluntad, es diseño. Basta! lo corta por ti. |
| Mascot / game | Tu mascota crece cada día que no caes en el scroll. Al día 21 se gradúa y empiezas otra especie. Dejar los Reels nunca había sido tan adictivo. |
| Privacy | Sin anuncios. Sin suscripción. Sin recoger ni un dato. Basta! funciona en tu móvil y nada sale de él. Bloquea Reels, Shorts y TikTok gratis. |
| Focus | ¿Estudiando y el móvil te gana cada 5 minutos? Basta! bloquea Reels, Shorts y TikTok sin bloquear el resto de tus apps. |
| Founder (until 2026-12-31) | Basta! es gratis. Y si quieres todo (pausa diaria, Reels de amigos por DM, más especies), Pro es un pago único a 5,99 € hasta el 1 de enero. Después, 8,99 €. |

Headlines (≤ 40 chars): "15 días al año en Reels" · "Deja los Reels sin borrar Instagram" ·
"Tu mascota crece sin scroll" · "Cierra los Reels por ti" ·
"Gratis, sin anuncios, sin datos" · "Bloquea Reels, Shorts y TikTok"

Descriptions (Facebook feed only): "Gratis en Google Play" ·
"Funciona con Instagram, YouTube y TikTok" · "Pago único, sin suscripción"

## More copy — by angle (Mexico)

Same angles; "celular", "ustedes", no euro prices (Play shows local price).

| Angle | Primary text |
|---|---|
| Time math | Una hora al día en Reels son 15 días al año. Basta! te saca de los Reels, los Shorts y TikTok en cuanto entras. Tú decides qué hacer con esos 15 días. |
| No willpower | La fuerza de voluntad no le gana a un algoritmo. Basta! no te pide que aguantes: cierra los Reels por ti, al instante, cada vez. |
| Keep the app | No necesitas borrar Instagram. Sigue con tus mensajes, tus amigos y tus fotos. Basta! solo quita la parte hecha para engancharte: los Reels. |
| Honest hook | Abres Instagram para contestar un mensaje. 40 minutos después sigues en Reels. No es falta de voluntad, es diseño. Basta! lo corta por ti. |
| Mascot / game | Tu mascota crece cada día que no caes en el scroll. Al día 21 se gradúa y empiezas otra especie. Dejar los Reels nunca había sido tan adictivo. |
| Privacy | Sin anuncios. Sin suscripción. Sin recolectar ni un dato. Basta! funciona en tu celular y nada sale de él. Bloquea Reels, Shorts y TikTok gratis. |
| Focus | ¿Estudiando y el celular te gana cada 5 minutos? Basta! bloquea Reels, Shorts y TikTok sin bloquear el resto de tus apps. |

Headlines: same as Spain, but "Deja los Reels sin borrar Instagram" → "Deja los Reels sin borrar Insta".

## Alternative video hooks (first 2 s)

The hook is the first caption in `video.py` (`COPY[...]["hook"]`). Render
one video per hook and run them as separate ads in the same ad set.

1. "Solo iba a mirar un mensaje…" (current)
2. "1 hora al día = 15 días al año"
3. "¿Cuánto llevas aquí?"
4. "Instagram sin Reels. Por fin."
5. "Este Reel se cierra solo en 3, 2, 1…"

## Reading the results (day 7 and day 14)

| Metric | Where | Healthy | Kill |
|---|---|---|---|
| CTR (link) | Ads Manager | > 1 % | < 0,5 % after 2 days → change the video's first 2 s |
| Cost per click | Ads Manager | < 0,10 € (MX) / < 0,25 € (ES) | — |
| Installs per campaign | Play Console, UTM `es_test1` / `mx_test1` | — | — |
| **Cost per install** = spend ÷ installs | both | < 0,30 € | > 0,50 € → stop that country |

Revenue today is ~0,08 € per install, so any CPI above that loses money.
The test is worth it for the data, the reusable video and the ranking push,
not for direct profit.
