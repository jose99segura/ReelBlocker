# Meta ads — ready-to-build sheet (test 1)

Creatives: `out/ready/` (rendered by `video.py`, not in git; regenerate with
`python -I marketing/meta-ads/video.py es --hook N` and `--statics`).
All creatives are 1080×1920 (9:16), text inside the Reels safe zone.
Settings for every ad set are in `plan.md` → "Campaign setup".

## Structure

```
Campaign  Basta | Test CPI | 2026-11        objective: Traffic, no CBO
├─ Ad set ES – test 1    1 €/day (Meta minimum) · 14 days · Spain · 18–44 · Android · Reels+Stories
│   ├─ ES-A1  video  A1_video_mensaje.mp4
│   ├─ ES-A2  video  A2_video_15dias.mp4
│   ├─ ES-A3  video  A3_video_cuentaatras.mp4
│   └─ ES-A4  image  A4_imagen_15dias.png
├─ Ad set MX – test 1    same settings · Mexico
│   ├─ MX-A1 … MX-A4  same creatives, Mexico copy and link
└─ Ad set UK – test 1    same settings · United Kingdom · English
    └─ UK-A1 … UK-A4  English creatives (see "English")
```

Bench (round 2, swap in the loser's slot after day 7): `B1_imagen_tesaca.png`,
`B2_imagen_mascota.png`, `B3_imagen_coleccion.png`, `B4_video_cuantollevas.mp4`,
`B5_video_sinreels.mp4`.

Call to action on every ad: **Descargar** (Download).

## Links

- ES: `https://play.google.com/store/apps/details?id=app.reelblocker&referrer=utm_source%3Dmeta%26utm_medium%3Dpaid%26utm_campaign%3Des_test1`
- MX: `https://play.google.com/store/apps/details?id=app.reelblocker&referrer=utm_source%3Dmeta%26utm_medium%3Dpaid%26utm_campaign%3Dmx_test1`

## Ads — Spain

| Ad | Creative | Primary text | Headline |
|---|---|---|---|
| ES-A1 | A1_video_mensaje.mp4 | Abres Instagram para contestar un mensaje. 40 minutos después sigues en Reels. No es falta de voluntad, es diseño. Basta! lo corta por ti. | Cierra los Reels por ti |
| ES-A2 | A2_video_15dias.mp4 | Una hora al día en Reels son 15 días al año. Basta! te saca de los Reels, los Shorts y TikTok en cuanto entras. Tú decides qué hacer con esos 15 días. | 15 días al año en Reels |
| ES-A3 | A3_video_cuentaatras.mp4 | La fuerza de voluntad no gana a un algoritmo. Basta! no te pide que aguantes: cierra los Reels por ti, al instante, cada vez. | Bloquea Reels, Shorts y TikTok |
| ES-A4 | A4_imagen_15dias.png | No hace falta borrar Instagram. Sigue con tus mensajes, tus amigos y tus fotos. Basta! solo quita la parte diseñada para engancharte: los Reels. | Gratis, sin anuncios, sin datos |

## Ads — Mexico

| Ad | Creative | Primary text | Headline |
|---|---|---|---|
| MX-A1 | A1_video_mensaje.mp4 | Abres Instagram para contestar un mensaje. 40 minutos después sigues en Reels. No es falta de voluntad, es diseño. Basta! lo corta por ti. | Cierra los Reels por ti |
| MX-A2 | A2_video_15dias.mp4 | Una hora al día en Reels son 15 días al año. Basta! te saca de los Reels, los Shorts y TikTok en cuanto entras. Tú decides qué hacer con esos 15 días. | 15 días al año en Reels |
| MX-A3 | A3_video_cuentaatras.mp4 | La fuerza de voluntad no le gana a un algoritmo. Basta! no te pide que aguantes: cierra los Reels por ti, al instante, cada vez. | Bloquea Reels, Shorts y TikTok |
| MX-A4 | A4_imagen_15dias.png | No necesitas borrar Instagram. Sigue con tus mensajes, tus amigos y tus fotos. Basta! solo quita la parte hecha para engancharte: los Reels. | Gratis, sin anuncios, sin datos |

## English

Two uses of the English creatives (`out/ready/EN_*`, rendered with
`video.py en`):

1. **Ad set "UK – test 1"**: same settings as ES (1 €/day, 14 days,
   18–44, Android only, Reels + Stories), location United Kingdom, English.
   Link: `https://play.google.com/store/apps/details?id=app.reelblocker&referrer=utm_source%3Dmeta%26utm_medium%3Dpaid%26utm_campaign%3Duk_test1`
2. **English version inside the ES and MX ads** (Meta "Add languages" on each
   ad): people in Spain/Mexico whose Facebook/Instagram is in English see the
   EN creative and text; everyone else sees Spanish.

The English video shows the five species instead of the app screenshot,
which only exists in Spanish so far.

| Ad | Creative | Primary text | Headline |
|---|---|---|---|
| UK-A1 | EN_A1_video_message.mp4 | You open Instagram to answer one message. 40 minutes later you're still in Reels. It's not a lack of willpower, it's design. Basta! cuts it for you. | Closes Reels for you |
| UK-A2 | EN_A2_video_15days.mp4 | One hour a day on Reels is 15 days a year. Basta! kicks you out of Reels, Shorts and TikTok the moment you enter. You decide what to do with those 15 days. | 15 days a year on Reels |
| UK-A3 | EN_A3_video_countdown.mp4 | Willpower doesn't beat an algorithm. Basta! doesn't ask you to resist: it closes Reels for you, instantly, every time. | Block Reels, Shorts and TikTok |
| UK-A4 | EN_A4_image_15days.png | No need to delete Instagram. Keep your messages, friends and photos. Basta! only removes the part built to hook you: Reels. | Free, no ads, no data |

Bench: `EN_B1_image_kick.png`, `EN_B2_image_mascot.png`,
`EN_B3_image_collection.png`, `EN_B4_video_howlong.mp4`, `EN_B5_video_noreels.mp4`.

The English texts above are also the "English" language version for ES-A1…A4
and MX-A1…A4 (same creative number).

Total budget: 1 €/day per ad set (Meta minimum), 3 €/day, ~42 € over 14 days.

## Before pressing Publish

- [ ] 2.0.7 is live on Play (the listing shows "Invita a un amigo" in What's new).
- [ ] Facebook Page + Instagram exist, are linked, and have 3+ posts.
- [ ] Ad account currency EUR, time zone Europe/Madrid, payment method added.
- [ ] Every ad set: Android only, manual placements (Reels + Stories), budget 1 €/day, end date set.
- [ ] Every ad uses its country's link (check `utm_campaign` in the URL).
- [ ] Preview each ad on a phone placement: nothing important hidden under Meta's buttons.
