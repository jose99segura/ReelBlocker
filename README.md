# Basta! — Reel Blocker

> Basta! de Reels infinitos. Recupera tu atención.

App Android que detecta cuando entras en **Reels de Instagram**, **Shorts de
YouTube**, el **feed de TikTok** o **Reels de Facebook** (Pro) y te saca
automáticamente con el botón atrás. No bloquea esas apps enteras: solo la
sección de vídeos cortos (salvo que actives el bloqueo total, opción Pro).

El nombre interno del proyecto y el repositorio siguen siendo `ReelBlocker`
(no se cambia para no romper historial). La marca pública y user-facing es
`Basta! — Reel Blocker` desde la versión 1.0.

**Idiomas soportados**: inglés (por defecto), español, francés, alemán,
italiano y portugués. La app sigue el idioma del sistema automáticamente.

## Cómo funciona

Usa un **AccessibilityService**. Este servicio "ve" la pantalla de Instagram,
YouTube, TikTok y Facebook, busca pistas en los identificadores de los elementos
para saber si estás en Reels/Shorts y, si te detecta ahí, ejecuta el botón atrás.
Facebook oculta esos identificadores, así que ahí se usa la etiqueta de
accesibilidad del visor ("reel"), exigiendo que sea visible y a pantalla
completa.

> Una app normal de Android **no puede** borrar ni esconder de verdad el botón de
> Reels de Instagram, porque cada app está aislada del resto (sandbox). Lo que sí
> puede es impedir que la sección llegue a verse, que es lo que hace esta app. El
> resultado para ti es el mismo: no llegas a ver Reels.

## Mascotas coleccionables

Además del bloqueo, Basta! tiene una capa de gamificación:

- **Racha diaria**: cada día con el servicio activo suma un día. La rompes si
  desactivas el servicio o saltas un día completo. El récord histórico se queda.
- **Tu mascota evoluciona**:
  - Día 0 → Huevo
  - Día 3 → Se agrieta
  - Día 8 → Cría
  - Día 21 → Adulta
- **Graduación a los 21 días** (donde se consolida el hábito): tu mascota se va a tu inventario y emerge un
  huevo nuevo de otra especie. En la 4.0 hay **8 especies** que coleccionar:
  Clásica y Dragón gratis; Tortuga, Lobo, Búho, Fénix, Kraken y Kitsune con Pro
  (las tres últimas, con nombre y arte provisionales). La siguiente sale
  aleatoria entre las que aún no tengas; con todas, eliges tú y ganas estrellas.
- **Bestiario** en la barra inferior: tus criaturas en un camino o en fichas,
  las que faltan y la activa con su progreso.

## Salas con amigos (4.0, Pro y opcional)

Entrando con Google puedes crear una sala o unirte con un código (hasta 10
personas, 3 salas por cuenta) y criar una criatura juntos:

- El día cuenta si está protegida **más de la mitad** de la sala. Si sois dos,
  basta con uno. A los 21 días contados se gradúa para todos.
- Un día malo no quita nada: la criatura se pone triste y sigue al siguiente.
- La **Hidra** solo nace en salas. No vale más que las demás y no cuenta en las
  8 del Bestiario personal.
- Cada semana hay un podio por días protegidos, nunca por Reels bloqueados.
- Sin cuenta, la app funciona igual. Solo se envía si cada día estuviste
  protegido, tu racha y los minutos recuperados; nunca qué apps usas.

El servidor es un proyecto aparte y todavía no está en marcha en internet.

Si rompes la racha antes de graduar, mantienes la misma especie — solo
la graduación cambia de mascota.

## Instalación

1. Abre el proyecto en **Android Studio** (Archivo > Abrir > carpeta ReelBlocker).
2. Deja que Gradle sincronice (descargará las dependencias).
3. Conecta tu móvil con depuración USB activada y pulsa **Run**, o genera el APK
   con `Build > Build APK(s)` e instálalo a mano.
4. Abre la app, sigue el onboarding y pulsa **"Abrir ajustes de accesibilidad"**.
5. Activa **Basta!** en la lista de servicios de accesibilidad.

A partir de ahí, cada vez que entres en Reels o Shorts, te sacará solo.

## Navegación dentro de la app

Barra inferior con cinco pestañas:

- **Diario** — Resumen (gratis) y Tendencias, Apps y Hábitos (Pro).
- **Salas** — Tus salas con amigos: nido, actividad y semana.
- **Inicio** — Tu criatura en su anillo de 21 días, la racha y el resumen.
- **Bestiario** — El camino, las fichas y la página de cada criatura.
- **Ajustes** — Apps a bloquear, protección (servicio + batería), Pro, cuenta,
  política de privacidad, "Cómo funciona" y desactivar protección.

## Mantenimiento (importante)

La detección depende de unos identificadores internos de Instagram y YouTube
que **cambian con las actualizaciones** de esas apps. Si algún día deja de
bloquear, casi seguro hay que actualizar las listas de pistas, que viven en
`app/src/main/java/app/reelblocker/HintConfig.kt` (`DEFAULT_INSTAGRAM_REELS`,
`DEFAULT_YOUTUBE_SHORTS`, `DEFAULT_TIKTOK_FEED`, `DEFAULT_FACEBOOK_REELS`). Para descubrir los
nuevos identificadores puedes usar `adb shell uiautomator dump` con la
pantalla del Reel abierta, y mirar los `resource-id` únicos del dump.

## Añadir más apps

1. Añade el nombre del paquete a `<queries>` en `AndroidManifest.xml` y a
   `Stats.BLOCKABLE_APPS` (y a `Stats.PRO_ONLY_APPS` si es una función Pro,
   como Facebook).
2. Crea una nueva lista de pistas en `HintConfig.kt` y enchúfala en
   `onAccessibilityEvent` de `BlockerService.kt`.

## Limitaciones honestas

- Puede haber un parpadeo de medio segundo al entrar y salir.
- Si Instagram cambia mucho su interfaz, hay que actualizar las pistas.
- No funciona dentro de navegadores (solo las apps nativas configuradas).
- Esconder literalmente el botón solo es posible con root + Xposed/LSPosed,
  que queda fuera del alcance de esta app.

---

## English summary

**Basta! — Reel Blocker** is an Android app that closes Instagram Reels,
YouTube Shorts, the TikTok feed and (Pro) Facebook Reels the moment you open
them. It's not a content filter — it just
fires the system Back action when its accessibility service detects you're on
the short-video screen. Everything else in those apps works normally.

The app also has a gamification layer: a daily streak with an evolving mascot
that **graduates at day 21** and is archived in your Pokédex-style inventory,
making room for a new egg of a different species. Version 4.0 has 8 species to
collect, plus the Hydra, which only hatches in rooms: optional Pro groups of up
to 10 friends who raise a creature together. The UI is available in **English,
Spanish, French, German, Italian and Portuguese**, following the system locale.

For build & detection-maintenance details, see the Spanish sections above
or `CLAUDE.md`.
