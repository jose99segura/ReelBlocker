// Spanish content (Spain-neutral, readable across LATAM). Same shape as en.mjs.
// Strings may contain inline HTML where noted by usage (`<strong>`, `<a>`, `<em>`).
export default {
  lang: 'es',
  locale: 'es_ES',
  name: 'Español',

  ui: {
    skip: 'Saltar al contenido',
    home: 'inicio',
    menu: 'Menú principal',
    nav: { how: 'Cómo funciona', pricing: 'Precios', guides: 'Guías', faq: 'Preguntas' },
    langLabel: 'Cambiar idioma',
    playTop: 'DISPONIBLE EN',
    iosNote: '¿Tienes iPhone? Por ahora Basta! solo existe para Android.',
    footerTagline: 'Cierra Reels, Shorts y TikTok por sí sola. El resto de tus apps, intacto.',
    guidesTitle: 'Guías',
    about: 'Sobre el desarrollador',
    privacy: 'Política de privacidad',
    source: 'Código fuente',
    contact: 'Contacto',
    madeIn: 'Hecho en España por un desarrollador independiente',
    ogAlt: 'Basta! – la app de Android que cierra los Reels y los Shorts por ti',
    by: 'Por',
    updated: 'Actualizado',
    updatedDate: '2 de diciembre de 2026',
    shortAnswer: 'Respuesta corta',
    tocTitle: 'En esta página',
    faqTitle: 'Preguntas frecuentes',
    sourcesTitle: 'Fuentes',
    moreGuides: 'Más guías',
    ctaBoxTitle: '¿Prefieres que se haga solo?',
    ctaBoxText: 'Basta! cierra el feed de vídeos cortos en cuanto se abre. Gratis y sin cuenta.',
    founderHero: 'Oferta Founder: Pro por 5,99 € en un solo pago, tuyo para siempre. Termina el 14 de enero de 2027.',
    currencyNote: 'Precios en euros; Google Play te muestra el precio en tu moneda local.',
    disclaimer: 'Basta! no está afiliada a Meta, Google ni ByteDance. Instagram, YouTube, TikTok, Google Play y sus logotipos son marcas registradas de sus respectivos propietarios.',
    accessLink: 'Por qué Basta! necesita el permiso de accesibilidad →',
    guidesCrumb: 'Guías',
    iosTitle: '¿Tienes iPhone?',
    iosText: 'Basta! solo existe para Android: iOS no permite este tipo de detección de pantalla. En iPhone, lo más parecido que trae el sistema es Tiempo de uso → Límites de apps. ¿Tienes también un Android? Abre bastareels.com desde él.',
    notFound: 'Esta página no existe. Elige tu idioma:',
  },

  home: {
    title: 'Quitar Reels de Instagram y Shorts de YouTube en Android | Basta!',
    description:
      'App gratis de Android que cierra los Reels de Instagram, los Shorts de YouTube y el feed de TikTok al abrirlos. Mantén tus mensajes. Sin cuenta ni anuncios.',
    hero: {
      eyebrow: 'Para Android · Gratis',
      h1: 'Abre Instagram. <span class="hl">Los Reels se cierran solos.</span>',
      sub: 'Basta! detecta cuándo entras en los Reels, los Shorts o el feed de TikTok y te saca de ahí al instante. Tus mensajes, tu feed y la búsqueda siguen funcionando. Lo único que desaparece es el scroll infinito.',
      rating: '4,7★ con 18 valoraciones en Google Play · más de 1000 descargas',
      chips: ['Gratis para siempre', 'Sin anuncios', 'Sin cuenta', 'Sin tu contraseña de Instagram'],
      demo: {
        aria: 'Animación: alguien abre los Reels en Instagram y Basta! lo devuelve al feed en menos de un segundo.',
        toast: 'Basta!',
        caption: 'Así se ve: tocas Reels y, en menos de un segundo, estás de vuelta en tu feed.',
      },
    },
    answer: {
      h2: '¿Qué es Basta!?',
      text: '<strong>Basta! es una app gratuita para Android que sale automáticamente de los Reels de Instagram, los Shorts de YouTube y el feed de TikTok en cuanto los abres</strong>, sin bloquear el resto de esas apps. Usa el servicio de accesibilidad de Android para reconocer la pantalla de vídeos cortos y pulsar Atrás por ti, todo dentro de tu teléfono. Nació como herramienta de asistencia para personas con TDAH, ansiedad o dificultad para parar una vez que empiezan a hacer scroll. La hace Jose Segura, un desarrollador independiente en España.',
    },
    problem: {
      h2: 'Los vídeos cortos están hechos para que nunca llegues al final',
      text: 'Cada clip dura segundos, el siguiente ya se está cargando y la página no tiene fondo. Ese diseño es precisamente la idea. La fuerza de voluntad sirve de poco contra él; un freno que actúa solo, en cambio, funciona.',
      stats: [
        {
          value: '200.000 millones',
          label: 'de visualizaciones de YouTube Shorts <strong>al día</strong>, de media.',
          source: 'Neal Mohan, CEO de YouTube, Cannes Lions 2025',
          url: 'https://blog.youtube/news-and-events/neal-mohan-cannes-2025/',
        },
        {
          value: '2 h 21 min',
          label: 'es el tiempo medio diario que un usuario de internet pasa en redes sociales.',
          source: 'DataReportal, Digital 2025',
          url: 'https://datareportal.com/reports/digital-2025-global-overview-report',
        },
        {
          value: '71 estudios',
          label: 'revisados: un mayor consumo de vídeos cortos se asoció con <strong>peor atención y autocontrol</strong> (correlación, no prueba de causa).',
          source: 'Nguyen et al., Psychological Bulletin, 2025',
          url: 'https://doi.org/10.1037/bul0000498',
        },
      ],
    },
    steps: {
      h2: 'Cómo funciona, en tres pasos',
      items: [
        { t: 'Instala Basta!', d: 'Gratis en Google Play. Sin registro, sin email y sin nada que configurar antes.' },
        { t: 'Activa el servicio', d: 'La app te lleva a <em>Ajustes → Accesibilidad → Basta!</em> y al ajuste de batería para que Android no la detenga. Dos toques, explicados en pantalla.' },
        { t: 'Usa tus apps como siempre', d: 'Abre Instagram, YouTube o TikTok. En cuanto aparecen los Reels, los Shorts o el feed Para ti, Basta! pulsa Atrás por ti en menos de un segundo.' },
      ],
    },
    mascot: {
      h2: 'Cada día sin Reels, tu mascota crece',
      text: 'Bloquear sin más se siente como un castigo. Por eso Basta! te da algo a cambio: una racha diaria y una compañera que sale de un huevo y va creciendo mientras mantengas la protección activa. El día 21, cuando un hábito nuevo suele empezar a asentarse, se gradúa y pasa a tu colección, y aparece un huevo nuevo de otra especie.',
      stages: ['Huevo', 'Se agrieta', 'Cría', 'Adulto'],
      days: ['Día 0', 'Día 3', 'Día 8', 'Día 21'],
      stageAlt: ['Huevo de dragón, día 0', 'Huevo de dragón agrietándose, día 3', 'Cría de dragón, día 8', 'Dragón adulto, día 21'],
      speciesTitle: 'Colecciona las cinco especies',
      speciesNames: ['Clásica', 'Dragón', 'Tortuga', 'Lobo', 'Búho'],
      note: 'Clásica y Dragón son gratis. Tortuga, Lobo, Búho y todas las especies que lleguen en futuras actualizaciones vienen con Pro.',
    },
    who: {
      h2: 'Para quién es Basta!',
      intro: 'Basta! está declarada en Google Play como herramienta de accesibilidad: existe para ayudar a quienes de verdad lo tienen difícil para dejar de hacer scroll en vídeos cortos.',
      items: [
        { t: 'Personas con TDAH', d: 'Clips infinitos, siempre nuevos y de pocos segundos: es el formato del que más cuesta despegarse. Basta! te quita la decisión justo en el momento en que más cuesta tomarla.' },
        { t: 'Ansiedad y scroll de madrugada', d: 'Si el scroll es tu forma de desconectar y acabas en un bucle de Shorts a las 2 de la mañana, un freno automático funciona cuando estás demasiado cansado para frenar tú.' },
        { t: 'Quien quiere la app, no el feed', d: 'Necesitas Instagram para los mensajes o YouTube para los tutoriales. Borrarlas no es realista. Quitar la parte que te atrapa, sí.' },
      ],
    },
    privacy: {
      h2: 'Privada por diseño, no por promesa',
      text: 'Un permiso de accesibilidad es mucho pedir, así que Basta! está hecha para necesitar tu confianza lo menos posible.',
      items: [
        { t: 'Sin cuenta', d: 'Sin registro, sin email, sin perfil. Abres la app y funciona.' },
        { t: 'Sin contraseña de Instagram', d: 'Basta! funciona dentro de las apps reales que ya usas. Nunca inicias sesión en nada a través de ella.' },
        { t: 'Nada sale de tu teléfono', d: 'La detección ocurre en el propio dispositivo. Nunca lee tus mensajes, publicaciones ni fotos, y la app no tiene analítica ni anuncios.' },
      ],
      footnote: 'La app solo se conecta a internet para procesar una compra de Pro a través de Google Play (validada por RevenueCat). El código es público en <a href="https://github.com/jose99segura/ReelBlocker" rel="noopener">GitHub</a>. Más detalles en la <a href="/privacy.html#es">política de privacidad</a>.',
    },
    pricing: {
      h2: 'Lo esencial, gratis. Pro, si quieres más.',
      intro: 'Bloquear Reels, Shorts y TikTok es gratis, sin límite de tiempo y sin anuncios, y seguirá siéndolo. Pro añade extras para quien quiera ir más allá.',
      free: {
        title: 'Gratis',
        price: '0 €',
        sub: 'para siempre',
        items: [
          'Sale sola de los Reels de Instagram, los Shorts de YouTube y el feed de TikTok',
          'Compatible con ReVanced, ReVanced Extended y Vanced',
          'Racha diaria y una mascota que evoluciona',
          'Dos especies coleccionables: Clásica y Dragón',
          'Bloqueos de hoy, gráfico de 7 días y tu récord',
          'Copia de seguridad en tu cuenta de Google',
        ],
      },
      pro: {
        badge: 'Edición Founder',
        title: 'Pro',
        price: '5,99 € una vez',
        sub: 'hasta el 14 ene 2027 – Pro para siempre',
        items: [
          'Bloquea también los Reels de Facebook',
          'Tres especies más, y todas las que vengan',
          'Pausas diarias cortas sin perder la racha',
          'Permite los Reels que te envían tus amigos por mensaje',
          'Bloquea, si quieres, las Historias o una app entera',
          'Estadísticas avanzadas y widget para la pantalla de inicio',
        ],
      },
      founder:
        '<strong>Una fecha límite honesta.</strong> Hasta el 14 de enero de 2027, Pro es un pago único de 5,99 € y lo conservas para siempre como Founder. Desde el 15 de enero de 2027 el precio pasa a 19,99 €/año o 2,99 €/mes (solo suscripción, sin pago único). Los Founders no vuelven a pagar nunca. Ese día llega una versión nueva y completa, con nuevas criaturas y funciones sociales para combatir la dopamina.',
    },
    compare: {
      h2: 'Por qué funciona dentro de las apps reales',
      intro: 'Muchas apps de “redes sociales sin Reels” abren las versiones web de Instagram o YouTube dentro de su propio navegador. Puede funcionar, pero tiene sus pegas. Basta! va por el otro camino.',
      cols: ['', 'Basta!', 'Apps basadas en navegador'],
      rows: [
        ['Usa las apps reales de Instagram, YouTube y TikTok', '✓ Sí', 'No, una versión web dentro de su app'],
        ['Te pide la contraseña de Instagram', '✓ Nunca', 'Normalmente, para volver a iniciar sesión'],
        ['Notificaciones, mensajes, envío de fotos', '✓ Como siempre', 'A menudo limitados'],
        ['Cuenta obligatoria', '✓ Ninguna', 'A menudo'],
        ['Precio del bloqueo básico', '✓ Gratis', 'A menudo, una suscripción'],
      ],
      note: 'Es una comparación general entre dos enfoques, no un análisis de ninguna app concreta. Cada uno tiene su sitio: las apps basadas en navegador también funcionan en iPhone; Basta! no.',
    },
    faq: {
      h2: 'Preguntas frecuentes',
      items: [
        { q: '¿Basta! bloquea Instagram o YouTube por completo?', a: '<p>No. Solo se cierra la parte de vídeos cortos: los Reels de Instagram, los Shorts de YouTube y el feed Para ti de TikTok. Los mensajes, tu feed, la búsqueda, las Historias y los vídeos normales de YouTube siguen funcionando. Si quieres cortar una app del todo, Pro tiene un interruptor opcional para “bloquear la app entera”, app por app.</p>' },
        { q: '¿Por qué necesita el permiso de accesibilidad?', a: '<p>Es la única función de Android que permite a una app saber qué pantalla de otra app está abierta. Sin él, Basta! no podría distinguir el visor de Reels de tu feed normal. Usa el permiso para eso y nada más: reconocer la pantalla de vídeos cortos y pulsar Atrás.</p>' },
        { q: '¿Basta! puede leer mis mensajes?', a: '<p>No. Busca el nombre técnico del visor de vídeos cortos (por ejemplo, <code>clips_viewer_view_pager</code> en Instagram), lo compara en memoria y lo descarta. No guarda ni envía el contenido de mensajes, publicaciones, fotos ni nombres. La app no tiene analítica.</p>' },
        { q: '¿De verdad es gratis?', a: '<p>Sí. Bloquear Reels, Shorts y TikTok, la racha, la mascota y dos especies son gratis, sin límite de tiempo y sin anuncios. Pro es opcional y añade los Reels de Facebook, más especies, pausas, Reels de mensajes y más.</p>' },
        { q: '¿Qué pasa el 15 de enero de 2027?', a: '<p>Pro deja de venderse como Edición Founder de pago único por 5,99 € y pasa a costar 19,99 €/año o 2,99 €/mes (solo suscripción, sin pago único). Quien lo haya comprado antes conserva Pro para siempre. Las funciones gratuitas no cambian.</p>' },
        { q: '¿Funciona en Samsung, Xiaomi, Huawei u OnePlus?', a: '<p>Sí, en cualquier teléfono con Android 7.0 o posterior. Algunas marcas cierran los servicios en segundo plano de forma agresiva, así que deja que Basta! funcione sin restricciones de batería y, en Xiaomi, Huawei u Oppo, activa el <em>Inicio automático</em>. La app te guía paso a paso.</p>' },
        { q: '¿Funciona con YouTube ReVanced o Vanced?', a: '<p>Sí. ReVanced, ReVanced Extended y Vanced se reconocen como YouTube, así que los Shorts también se bloquean ahí.</p>' },
        { q: '¿Puedo seguir viendo un Reel que me manda un amigo?', a: '<p>Con Pro puedes permitir los Reels que abras desde los mensajes directos: el Reel de tu amigo se reproduce y el feed infinito sigue cerrado.</p>' },
        { q: '¿Hay versión para iPhone?', a: '<p>No. Basta! depende de una función de Android que iOS no ofrece, así que solo está disponible para Android.</p>' },
        { q: '¿Y si Instagram o YouTube cambian su app?', a: '<p>La detección se actualiza con nuevas versiones de la app cuando cambia un diseño. Si algo se cuela, escribe a <a href="mailto:senaprojectai@gmail.com">senaprojectai@gmail.com</a>; los arreglos llegan con las actualizaciones de la app.</p>' },
      ],
    },
    final: {
      h2: 'Recupera tus noches',
      text: 'Instala Basta!, actívala una vez y la próxima vez que tu pulgar vaya hacia los Reels no llegará muy lejos.',
    },
  },

  guides: {
    instagram: {
      slug: 'bloquear-reels-instagram-android',
      navTitle: 'Cómo bloquear los Reels de Instagram en Android',
      cardText: 'Instagram no tiene un interruptor para esto. Esto es lo que sí funciona, sin perder tus mensajes.',
      title: 'Cómo bloquear los Reels de Instagram en Android (2026)',
      description:
        'Instagram no permite desactivar los Reels. Comparamos los métodos que funcionan en Android en 2026 y cómo quitar los Reels solos sin perder tus mensajes.',
      h1: 'Cómo bloquear los Reels de Instagram en Android',
      readTime: '6 min de lectura',
      about: 'Reels de Instagram',
      answer:
        'Instagram <strong>no tiene ningún ajuste para desactivar los Reels</strong>, ni en Android ni en ningún otro sitio. La forma fiable de quitarlos en Android es una app que detecte la pantalla de Reels y salga de ella sola: instala <strong>Basta!</strong> (gratis), actívala en <em>Ajustes → Accesibilidad</em> y, cada vez que se abran los Reels, volverás a tu feed en menos de un segundo, mientras los mensajes, las Historias y la búsqueda siguen funcionando.',
      ctaAfter: 1,
      sections: [
        {
          h2: '¿Se pueden desactivar los Reels en los ajustes de Instagram?',
          html: `<p>No. A diciembre de 2026, Instagram no ofrece ninguna opción para ocultar la pestaña de Reels ni para evitar que aparezcan en tu feed. Los ajustes que parecen tener que ver hacen otra cosa:</p>
<ul>
<li><strong>“No me interesa”</strong> en un Reel solo cambia qué Reels te muestran, no si los ves o no.</li>
<li><strong>El límite de tiempo diario</strong> (en el apartado de gestión del tiempo de la configuración) te muestra un aviso pasado cierto tiempo. Se descarta con un toque y cuenta todo Instagram, no solo los Reels.</li>
<li><strong>El control de contenido sensible</strong> filtra temas. Los Reels se quedan.</li>
</ul>
<p>Así que, si quieres que desaparezcan los Reels pero seguir usando Instagram, la solución tiene que venir de fuera de la app.</p>`,
        },
        {
          h2: 'Bloquea los Reels automáticamente con Basta! (recomendado)',
          html: `<p>Basta! vigila una sola cosa: el visor de Reels. Cuando aparece, pulsa el botón Atrás de Android por ti. Todo lo demás en Instagram se queda exactamente igual.</p>
<ol class="steps-list">
<li><strong>Instala Basta!</strong> desde Google Play. Es gratis y no necesita cuenta.</li>
<li><strong>Activa el servicio.</strong> La app abre <em>Ajustes → Accesibilidad → Aplicaciones instaladas → Basta!</em>. Actívalo y confirma.</li>
<li><strong>Quita las restricciones de batería.</strong> Deja que Basta! funcione en segundo plano sin optimización, para que Android no la detenga por la noche. En Xiaomi, Huawei y Oppo activa también el <em>Inicio automático</em>.</li>
<li><strong>Comprueba el interruptor de Instagram</strong> en los ajustes de Basta! (viene activado por defecto).</li>
<li><strong>Pruébalo:</strong> abre Instagram y toca la pestaña Reels. En menos de un segundo estás de vuelta en tu feed.</li>
</ol>
<p>También detecta los Reels que abres desde la cuadrícula de Explorar o desde una publicación de tu feed. Con Pro puedes permitir, si quieres, los Reels que te envía un amigo por mensaje, y también bloquear las Historias o la app entera si buscas algo más estricto.</p>`,
        },
        {
          h2: 'Otros métodos y sus pegas',
          html: `<table class="mini"><thead><tr><th scope="col">Método</th><th scope="col">¿Quita los Reels?</th><th scope="col">Pega</th></tr></thead><tbody>
<tr><th scope="row">Instagram en el navegador (instagram.com)</th><td>En parte, los Reels se ven menos</td><td>Lento, puede cerrarte la sesión de vez en cuando, peores mensajes y sin notificaciones de verdad</td></tr>
<tr><th scope="row">Extensiones de navegador que ocultan los Reels</th><td>Sí, pero solo en la web</td><td>Funcionan en Firefox o Chrome de escritorio, no en la app de Android</td></tr>
<tr><th scope="row">Instalar una versión antigua de Instagram (APK)</th><td>Durante un tiempo</td><td>Fuente poco segura, sin parches de seguridad, e Instagram acaba obligando a actualizar</td></tr>
<tr><th scope="row">Temporizador de Bienestar digital de Android</th><td>No</td><td>Limita todo Instagram, no solo los Reels</td></tr>
<tr><th scope="row">Borrar Instagram</th><td>Sí</td><td>También pierdes los mensajes, los amigos y los grupos</td></tr>
</tbody></table>
<p>Para la mayoría, la elección está clara: quedarse con la app real y quitar solo la parte diseñada para que no pares de hacer scroll.</p>`,
        },
        {
          h2: '¿Es seguro dar el permiso de accesibilidad a una app?',
          html: `<p>Es una pregunta razonable. El permiso de accesibilidad deja que una app vea lo que hay en pantalla, y por eso Android te obliga a activarlo a mano. Tres cosas que conviene comprobar en cualquier app que lo pida:</p>
<ul>
<li><strong>¿Necesita internet para su función principal?</strong> Basta! detecta los Reels enteramente en el teléfono; solo se conecta para procesar una compra de Pro.</li>
<li><strong>¿Te pide iniciar sesión en Instagram?</strong> Basta! nunca lo hace.</li>
<li><strong>¿Se puede revisar el código?</strong> El código de Basta! es <a href="https://github.com/jose99segura/ReelBlocker" rel="noopener">público en GitHub</a>.</li>
</ul>
<p>Además, Basta! está declarada formalmente en Google Play como herramienta de accesibilidad, lo que significa que el uso que hace del permiso se revisa con ese propósito.</p>`,
        },
        {
          h2: 'Si los Reels se siguen abriendo',
          html: `<ul>
<li><strong>El servicio se ha desactivado solo:</strong> a veces Android desactiva los servicios de accesibilidad tras una actualización o un fallo. Vuelve a activarlo en <em>Ajustes → Accesibilidad</em>; Basta! muestra un aviso en su pantalla principal cuando pasa.</li>
<li><strong>El ahorro de batería la ha cerrado:</strong> pon el uso de batería de Basta! en <em>Sin restricciones</em> y activa el Inicio automático en Xiaomi/Huawei/Oppo.</li>
<li><strong>Instagram se acaba de actualizar:</strong> un rediseño puede cambiar la pantalla de Reels. Actualiza Basta! y, si sigue pasando, escribe a <a href="mailto:senaprojectai@gmail.com">senaprojectai@gmail.com</a>.</li>
</ul>`,
        },
      ],
      howto: {
        name: 'Bloquear los Reels de Instagram en Android con Basta!',
        anchor: 2,
        steps: [
          { name: 'Instala Basta!', text: 'Instala Basta! gratis desde Google Play. No hace falta cuenta.' },
          { name: 'Activa el servicio de accesibilidad', text: 'Abre Ajustes → Accesibilidad → Aplicaciones instaladas → Basta! y actívalo.' },
          { name: 'Quita las restricciones de batería', text: 'Pon el uso de batería de Basta! en Sin restricciones; en Xiaomi, Huawei y Oppo activa también el Inicio automático.' },
          { name: 'Abre Instagram', text: 'Toca la pestaña Reels. Basta! te devuelve al feed en menos de un segundo.' },
        ],
      },
      faq: [
        { q: '¿Puedo ocultar la pestaña de Reels en Instagram?', a: '<p>No, Instagram no deja ocultar ni mover la pestaña de Reels. Basta! tampoco puede ocultar el botón (Android no lo permite sin root), pero cierra los Reels en cuanto lo tocas.</p>' },
        { q: '¿Me seguirán llegando los Reels que me mandan mis amigos?', a: '<p>Sí. Los mensajes funcionan con normalidad. Con Basta! Pro también puedes elegir que se reproduzcan los Reels que abras desde un mensaje directo.</p>' },
        { q: '¿Bloquear los Reels también bloquea las Historias?', a: '<p>No, las Historias siguen funcionando salvo que decidas bloquearlas también (opción de Pro).</p>' },
        { q: '¿Funciona en iPhone?', a: '<p>No. Basta! es solo para Android porque iOS no permite este tipo de detección de pantalla.</p>' },
      ],
      sources: [
        { name: 'Servicio de ayuda de Instagram – Gestión del tiempo', url: 'https://help.instagram.com/195902884574087' },
        { name: 'Ayuda de Accesibilidad de Android – Activar servicios de accesibilidad', url: 'https://support.google.com/accessibility/android/answer/6006564?hl=es' },
      ],
    },

    youtube: {
      slug: 'quitar-shorts-youtube-android',
      navTitle: 'Cómo quitar los Shorts de YouTube en Android',
      cardText: 'El truco de “No me interesa” solo dura 30 días. Una forma permanente que respeta los vídeos normales.',
      title: 'Cómo quitar los Shorts de YouTube en Android para siempre',
      description:
        'La única forma permanente de quitar los Shorts de YouTube en Android: gratis, sin root y sin perder los vídeos normales. Y por qué “No me interesa” no dura.',
      h1: 'Cómo quitar los Shorts de YouTube en Android',
      readTime: '6 min de lectura',
      about: 'YouTube Shorts',
      answer:
        'YouTube <strong>no tiene ningún ajuste permanente para desactivar los Shorts</strong>. Tocar “No me interesa” en la fila de Shorts solo la oculta unos 30 días, y el temporizador de Shorts se puede descartar. Para quitar los Shorts de forma definitiva en Android, instala <strong>Basta!</strong> (gratis): detecta el reproductor de Shorts y sale de él en menos de un segundo, mientras los vídeos normales, la búsqueda y las suscripciones siguen funcionando.',
      ctaAfter: 1,
      sections: [
        {
          h2: 'Lo que YouTube te deja hacer con los Shorts',
          html: `<ul>
<li><strong>“No me interesa” / la ✕ de la fila de Shorts</strong> oculta los Shorts de tu página de inicio durante unos 30 días. Después vuelven, y la pestaña Shorts no se va.</li>
<li><strong>El temporizador del feed de Shorts</strong> (<em>Configuración → General</em>, en despliegue desde finales de 2025) te deja poner un límite diario para el feed de Shorts. Cuando se agota, recibes un aviso que puedes descartar.</li>
<li><strong>Pausar el historial de reproducciones</strong> hace las recomendaciones menos personales, lo que puede reducir los Shorts en Inicio. No elimina la pestaña Shorts.</li>
</ul>
<p>Nada de esto es permanente, y nada te frena una vez que ya estás dentro del reproductor de Shorts.</p>`,
        },
        {
          h2: 'Quita los Shorts para siempre con Basta!',
          html: `<ol class="steps-list">
<li><strong>Instala Basta!</strong> desde Google Play. Gratis y sin cuenta.</li>
<li><strong>Activa el servicio</strong> en <em>Ajustes → Accesibilidad → Aplicaciones instaladas → Basta!</em>.</li>
<li><strong>Pon el uso de batería en Sin restricciones</strong> para que Android no la detenga en segundo plano (y activa el Inicio automático en Xiaomi, Huawei y Oppo).</li>
<li><strong>Abre YouTube y toca Shorts.</strong> En menos de un segundo vuelves a donde estabas.</li>
</ol>
<p>Funciona se abra donde se abra el reproductor de Shorts: la pestaña Shorts, la fila de Inicio, la página de un canal o un enlace. Los vídeos normales, incluidos los verticales que abres como vídeo normal, no se ven afectados.</p>
<p>Basta! también reconoce <strong>YouTube ReVanced, ReVanced Extended y Vanced</strong> como YouTube, así que los Shorts siguen bloqueados si usas una de esas versiones.</p>`,
        },
        {
          h2: 'Otros métodos, comparados',
          html: `<table class="mini"><thead><tr><th scope="col">Método</th><th scope="col">¿Permanente?</th><th scope="col">Pega</th></tr></thead><tbody>
<tr><th scope="row">“No me interesa” en la fila de Shorts</th><td>No, unos 30 días</td><td>La pestaña Shorts se queda; la fila vuelve</td></tr>
<tr><th scope="row">Temporizador de Shorts de YouTube</th><td>Sí, como recordatorio</td><td>Se puede descartar; solo cuenta el feed de Shorts</td></tr>
<tr><th scope="row">YouTube en el navegador + extensión</th><td>Sí, en el ordenador</td><td>Las extensiones no funcionan en la app de Android</td></tr>
<tr><th scope="row">Apps de YouTube modificadas que ocultan los Shorts</th><td>Casi siempre</td><td>Versiones no oficiales, contra las condiciones de YouTube, con actualizaciones manuales</td></tr>
<tr><th scope="row">Basta!</th><td>Sí</td><td>Solo Android; necesita el permiso de accesibilidad</td></tr>
</tbody></table>`,
        },
        {
          h2: 'Que YouTube no abra los Shorts, o ver un Short como vídeo normal',
          html: `<p>Muchas veces llegas a los Shorts sin buscarlos: YouTube se abre en la pestaña Shorts, una notificación te lleva directo a uno o alguien te manda un enlace <code>youtube.com/shorts/…</code>. La app oficial no tiene ningún ajuste para evitarlo.</p>
<ul>
<li><strong>Con Basta! activada da igual por dónde entres</strong>: en cuanto se abre el reproductor de Shorts, Basta! sale de él y vuelves a Inicio o a la pantalla en la que estabas.</li>
<li><strong>Para ver un Short concreto como vídeo normal</strong>, ábrelo en el navegador y cambia <code>/shorts/</code> por <code>/watch?v=</code> en la dirección. Se reproduce en el reproductor clásico, con barra de progreso y sin saltar al siguiente Short. Funciona sobre todo en el navegador del ordenador; la app de YouTube puede volver a abrirlo como Short.</li>
</ul>`,
        },
        {
          h2: 'Niños y adolescentes',
          html: `<p>Para el teléfono de un niño, <strong>YouTube Kids</strong> y las cuentas de Google supervisadas dan más control a los padres, y Family Link permite poner límites de tiempo. Basta! está pensada para quien quiere frenarse a sí mismo, no como herramienta de control parental: quien tenga el teléfono puede desactivarla. Eso sí, para un adolescente que quiera ayuda para engancharse menos encaja muy bien, porque quita los Shorts sin quitarle YouTube.</p>`,
        },
        {
          h2: 'Si los Shorts se siguen reproduciendo',
          html: `<ul>
<li>Comprueba que el servicio de Basta! sigue activado en <em>Ajustes → Accesibilidad</em> (la app te avisa si no).</li>
<li>Asegúrate de que el uso de batería de Basta! está en <em>Sin restricciones</em>.</li>
<li>Tras una actualización grande de YouTube, actualiza también Basta!. Si aun así se cuela algún Short, escribe a <a href="mailto:senaprojectai@gmail.com">senaprojectai@gmail.com</a>.</li>
</ul>`,
        },
      ],
      howto: {
        name: 'Quitar los Shorts de YouTube en Android con Basta!',
        anchor: 2,
        steps: [
          { name: 'Instala Basta!', text: 'Instala Basta! gratis desde Google Play.' },
          { name: 'Activa el servicio de accesibilidad', text: 'Ve a Ajustes → Accesibilidad → Aplicaciones instaladas → Basta! y actívalo.' },
          { name: 'Pon el uso de batería en Sin restricciones', text: 'Así Android no detiene Basta! en segundo plano.' },
          { name: 'Abre YouTube', text: 'Toca Shorts. Basta! sale del reproductor de Shorts en menos de un segundo; los vídeos normales siguen funcionando.' },
        ],
      },
      faq: [
        { q: '¿Puedo quitar el botón de Shorts de YouTube?', a: '<p>En la app oficial, no. Basta! tampoco puede quitar el botón, pero toques lo que toques, el reproductor de Shorts se cierra al instante.</p>' },
        { q: '¿Los vídeos normales seguirán funcionando?', a: '<p>Sí. Solo se cierra el reproductor de Shorts. Los vídeos normales, la búsqueda, las suscripciones, las listas de reproducción y los comentarios no se tocan.</p>' },
        { q: '¿Cómo hago que YouTube no se abra en Shorts?', a: '<p>La app de YouTube no tiene un ajuste para eso. Con Basta! activada, si YouTube se abre en Shorts o un enlace te lleva a uno, el reproductor se cierra al instante y vuelves a Inicio o a donde estabas.</p>' },
        { q: '¿Funciona con YouTube Music?', a: '<p>Basta! no toca YouTube Music, YouTube Kids ni YouTube Studio.</p>' },
        { q: '¿Bloquea los Shorts en una smart TV?', a: '<p>No, solo en el teléfono o la tablet Android donde esté instalada Basta!.</p>' },
      ],
      sources: [
        { name: 'Ayuda de YouTube – Gestionar los Shorts en YouTube', url: 'https://support.google.com/youtube/answer/10059070?hl=es' },
        { name: 'Blog de YouTube – Neal Mohan en Cannes Lions 2025', url: 'https://blog.youtube/news-and-events/neal-mohan-cannes-2025/' },
      ],
    },

    tiktok: {
      slug: 'bloquear-feed-tiktok-android',
      navTitle: 'Cómo bloquear el feed de TikTok en Android',
      cardText: 'Conserva TikTok para los mensajes y tus publicaciones, sin caer en el Para ti.',
      title: 'Cómo bloquear el feed Para ti de TikTok en Android (2026)',
      description:
        'El límite de tiempo de TikTok se salta fácil. Cómo bloquear el feed infinito Para ti en Android sin perder mensajes ni perfil, o bloquear TikTok por completo.',
      h1: 'Cómo bloquear el feed de TikTok en Android',
      readTime: '5 min de lectura',
      about: 'TikTok',
      answer:
        'El <strong>límite de tiempo diario de TikTok se puede saltar con un código o con un toque</strong>, y no hay forma de desactivar el feed Para ti. En Android, <strong>Basta!</strong> (gratis) detecta el feed a pantalla completa y te lleva a tu perfil, así que puedes seguir respondiendo mensajes y publicando, pero sin caer en el scroll. Con Pro puedes bloquear TikTok por completo.',
      ctaAfter: 1,
      sections: [
        {
          h2: 'Qué hacen los ajustes propios de TikTok',
          html: `<ul>
<li><strong>El tiempo de pantalla diario</strong> (en el apartado de tiempo en pantalla de los ajustes de TikTok) muestra un aviso cuando llegas al límite. En cuentas de adultos se amplía con un toque o con un código que pones tú mismo.</li>
<li><strong>Los descansos de tiempo en pantalla</strong> te recuerdan que hagas una pausa tras un rato de uso continuo.</li>
<li><strong>El modo restringido</strong> filtra contenido; no limita el tiempo.</li>
</ul>
<p>A diferencia de Instagram o YouTube, casi todo TikTok <em>es</em> el feed. Por eso bloquearlo necesita otro enfoque.</p>`,
        },
        {
          h2: 'Bloquea el feed Para ti con Basta!',
          html: `<p>En TikTok, pulsar Atrás dentro del feed solo te lleva al vídeo anterior, así que Basta! hace otra cosa: cuando aparece el feed de vídeos a pantalla completa, <strong>te lleva a tu perfil</strong>. Desde ahí, los mensajes, tus propios vídeos y los ajustes funcionan como siempre.</p>
<ol class="steps-list">
<li><strong>Instala Basta!</strong> desde Google Play. Gratis y sin cuenta.</li>
<li><strong>Activa el servicio</strong> en <em>Ajustes → Accesibilidad → Aplicaciones instaladas → Basta!</em>.</li>
<li><strong>Pon el uso de batería en Sin restricciones</strong> (y el Inicio automático en Xiaomi, Huawei y Oppo).</li>
<li><strong>Comprueba el interruptor de TikTok</strong> en Basta! y abre TikTok. Llegas a tu perfil en vez de al feed.</li>
</ol>`,
        },
        {
          h2: 'Bloquear TikTok por completo',
          html: `<p>Si prefieres no abrir TikTok en absoluto, Basta! Pro tiene una opción para <strong>“bloquear la app entera”</strong>, app por app: cada vez que TikTok pasa a primer plano, te manda a la pantalla de inicio. Viene desactivada por defecto y la eliges tú para cada app.</p>
<p>Los <strong>temporizadores de aplicaciones de Bienestar digital</strong>, integrados en Android, también pueden pausar TikTok tras un límite diario; puedes quitarlos en los ajustes, pero añaden una fricción útil.</p>`,
        },
        {
          h2: 'Otros métodos, comparados',
          html: `<table class="mini"><thead><tr><th scope="col">Método</th><th scope="col">¿Frena el feed?</th><th scope="col">Pega</th></tr></thead><tbody>
<tr><th scope="row">Tiempo de pantalla diario de TikTok</th><td>Solo un aviso</td><td>Se salta con un toque o con tu propio código</td></tr>
<tr><th scope="row">Temporizador de Bienestar digital</th><td>Tras el límite</td><td>Todo o nada; fácil de desactivar</td></tr>
<tr><th scope="row">Desinstalar TikTok</th><td>Sí</td><td>Pierdes los mensajes y el acceso a tu cuenta en el teléfono</td></tr>
<tr><th scope="row">Basta!</th><td>Sí, siempre</td><td>Solo Android; necesita el permiso de accesibilidad</td></tr>
</tbody></table>`,
        },
      ],
      howto: {
        name: 'Bloquear el feed Para ti de TikTok en Android con Basta!',
        anchor: 2,
        steps: [
          { name: 'Instala Basta!', text: 'Instala Basta! gratis desde Google Play.' },
          { name: 'Activa el servicio de accesibilidad', text: 'Ve a Ajustes → Accesibilidad → Aplicaciones instaladas → Basta! y actívalo.' },
          { name: 'Pon el uso de batería en Sin restricciones', text: 'Para que Android no detenga Basta! en segundo plano.' },
          { name: 'Abre TikTok', text: 'Cuando aparece el feed Para ti, Basta! te lleva a tu perfil.' },
        ],
      },
      faq: [
        { q: '¿Puedo seguir enviando y leyendo mensajes en TikTok?', a: '<p>Sí. Basta! solo reacciona al feed de vídeos a pantalla completa; tu bandeja de entrada y tu perfil siguen funcionando.</p>' },
        { q: '¿También bloquea TikTok Lite?', a: '<p>Basta! está hecha para la app principal de TikTok (<code>com.zhiliaoapp.musically</code>). Puede que otras variantes no se detecten.</p>' },
        { q: '¿Bloquear TikTok es gratis?', a: '<p>Sí, bloquear el feed Para ti forma parte de las funciones gratuitas. Bloquear la app entera es una opción de Pro.</p>' },
      ],
      sources: [
        { name: 'Soporte de TikTok – Tiempo en pantalla', url: 'https://support.tiktok.com/en/account-and-privacy/account-information/screen-time' },
        { name: 'Ayuda de Android – Gestionar cómo usas tu teléfono (Bienestar digital)', url: 'https://support.google.com/android/answer/9346420?hl=es' },
      ],
    },
    youshorts: {
      slug: 'youshorts-xiaomi-que-es',
      navTitle: 'Qué es YouShorts en Xiaomi y cómo quitarlo',
      cardText: 'Ese icono que apareció solo no es YouTube Shorts. Qué es y cómo quitarlo de tu Xiaomi, Redmi o POCO.',
      title: 'YouShorts en Xiaomi: qué es y cómo quitarlo (2026)',
      description:
        '¿Te ha aparecido YouShorts en tu Xiaomi, Redmi o POCO? No es YouTube Shorts: es un acceso directo de Mi Video. Cómo quitar el icono y desactivarlo, paso a paso.',
      h1: 'Qué es YouShorts en Xiaomi y cómo quitarlo',
      readTime: '4 min de lectura',
      about: 'YouShorts (Xiaomi Mi Video)',
      answer:
        '<strong>YouShorts no es una app aparte ni tiene nada que ver con YouTube Shorts</strong>: es un acceso directo que abre la sección de vídeos cortos de <strong>Mi Video</strong>, el reproductor que viene preinstalado en los Xiaomi, Redmi y POCO. Para quitarlo, mantén pulsado el icono y toca <em>Eliminar</em>. Para que no vuelva, desactiva o desinstala Mi Video si tu móvil lo permite. Y si lo que te engancha son los Shorts de YouTube o los Reels de Instagram, eso lo resuelve <strong>Basta!</strong> (gratis).',
      ctaAfter: 3,
      ctaTitle: '¿El problema de verdad son los Reels y los Shorts?',
      ctaText: 'Basta! cierra los Reels de Instagram, los Shorts de YouTube y el feed de TikTok en cuanto se abren. Gratis y sin cuenta.',
      sections: [
        {
          h2: 'Qué es YouShorts y por qué está en tu móvil',
          html: `<p>YouShorts suele aparecer en la pantalla de inicio de los móviles Xiaomi, Redmi y POCO sin que lo hayas instalado. Aunque el nombre recuerde a YouTube, <strong>no es de Google</strong>: es un acceso directo a la sección de vídeos cortos de <strong>Mi Video</strong>, la app de vídeo de Xiaomi.</p>
<p>Por eso no lo encuentras como app en la lista de aplicaciones, y por eso “desinstalar YouShorts” no funciona como con una app normal: lo que hay detrás es Mi Video.</p>`,
        },
        {
          h2: 'Cómo quitar el icono de YouShorts',
          html: `<ol class="steps-list">
<li><strong>Mantén pulsado el icono</strong> de YouShorts en la pantalla de inicio.</li>
<li><strong>Toca Eliminar</strong> (en algunas versiones es el signo − de la esquina del icono).</li>
<li><strong>Confirma.</strong> El acceso directo desaparece; Mi Video sigue instalada.</li>
</ol>
<p>En algunas versiones también se puede desactivar en <em>Ajustes → Aplicaciones</em>, desde el menú de tres puntos, en la gestión de accesos directos del escritorio. Los nombres de los menús cambian según la versión de HyperOS o MIUI.</p>`,
        },
        {
          h2: 'Cómo quitarlo del todo: desactivar Mi Video',
          html: `<p>Si solo quitas el icono, Mi Video puede volver a ponerlo. Para que desaparezca de verdad hay que quitar la app que hay detrás:</p>
<ul>
<li>Ve a <em>Ajustes → Aplicaciones → Administrar aplicaciones</em>, busca <strong>Mi Video</strong> y toca <em>Desinstalar</em> o <em>Desactivar</em> si aparece la opción. En muchos modelos es una app del sistema y ese botón no está.</li>
<li>Si no te deja, los usuarios avanzados pueden desactivarla desde un ordenador con <strong>ADB</strong>. Es un método no oficial: hazlo solo si sabes lo que haces y nunca con apps que no reconozcas.</li>
<li><strong>Una actualización grande de HyperOS puede volver a instalarla</strong>, así que quizá tengas que repetir los pasos.</li>
</ul>
<p>Sin Mi Video puedes seguir viendo tus vídeos con cualquier otro reproductor, como VLC.</p>`,
        },
        {
          h2: 'Si lo que te engancha son los Reels y los Shorts',
          html: `<p>YouShorts es solo una de las puertas a los vídeos cortos. Si el problema de verdad son los <strong>Reels de Instagram, los Shorts de YouTube o el feed de TikTok</strong>, quitar un icono no basta: esas apps te los ponen delante en cada visita.</p>
<p><strong>Basta!</strong> es una app gratuita para Android, también para Xiaomi, Redmi y POCO, que cierra los Reels, los Shorts y el feed de TikTok en cuanto se abren, mientras el resto de cada app (mensajes, búsqueda, vídeos normales) sigue funcionando. Basta! no bloquea YouShorts ni Mi Video: para eso, sigue los pasos de arriba.</p>
<p>En Xiaomi, activa el <em>Inicio automático</em> de Basta! y pon su uso de batería en <em>Sin restricciones</em>, porque HyperOS cierra las apps en segundo plano. Más detalles en <a href="/es/quitar-shorts-youtube-android/">cómo quitar los Shorts de YouTube en Android</a>.</p>`,
        },
      ],
      howto: {
        name: 'Quitar YouShorts de un móvil Xiaomi',
        anchor: 2,
        tool: null,
        steps: [
          { name: 'Mantén pulsado el icono', text: 'Mantén pulsado el icono de YouShorts en la pantalla de inicio.' },
          { name: 'Toca Eliminar', text: 'Toca Eliminar o el signo − de la esquina del icono y confirma.' },
          { name: 'Desactiva Mi Video', text: 'Para que no vuelva, ve a Ajustes → Aplicaciones → Administrar aplicaciones → Mi Video y desinstálala o desactívala si tu móvil lo permite.' },
        ],
      },
      faq: [
        { q: '¿YouShorts es de YouTube?', a: '<p>No. Es un acceso directo de Mi Video, la app de vídeo de Xiaomi. Ni Google ni YouTube tienen nada que ver con él.</p>' },
        { q: '¿YouShorts es un virus?', a: '<p>No. Viene de Xiaomi, dentro de la app Mi Video que trae el móvil de fábrica. Es molesto, pero no es malware.</p>' },
        { q: '¿Por qué ha vuelto YouShorts?', a: '<p>Las actualizaciones de HyperOS pueden restaurar Mi Video y sus accesos directos. Si vuelve, repite los pasos.</p>' },
        { q: '¿Basta! bloquea YouShorts?', a: '<p>No. Basta! cierra los Reels de Instagram, los Shorts de YouTube y el feed de TikTok (y los Reels de Facebook con Pro). Para YouShorts, quita el icono o desactiva Mi Video.</p>' },
      ],
      sources: [
        { name: 'AndroidInsider – Qué es YouShorts en Xiaomi y cómo eliminarlo (en ruso)', url: 'https://androidinsider.ru/polezno-znat/chto-za-prilozhenie-youshorts-poyavilos-na-xiaomi-i-kak-ego-udalit.html' },
      ],
    },

    accessibility: {
      slug: 'permiso-de-accesibilidad',
      navTitle: 'Por qué Basta! necesita el permiso de accesibilidad',
      cardText: 'Qué puede ver ese permiso y qué no, cómo activarlo y cómo comprobar lo que hace la app sin tener que fiarte de nosotros.',
      title: 'Por qué Basta! necesita el permiso de accesibilidad',
      description:
        'Qué puede ver el permiso de accesibilidad de Android, qué lee Basta! con él y qué no toca nunca, cómo activarlo con seguridad y cómo quitarlo cuando quieras.',
      h1: 'Por qué Basta! te pide el permiso de accesibilidad',
      readTime: '5 min de lectura',
      about: 'Servicio de accesibilidad de Android',
      answer:
        'Basta! necesita el <strong>permiso de accesibilidad</strong> de Android porque es la única forma de que una app sepa qué pantalla de otra app está abierta y, así, distinguir el visor de Reels de tus mensajes o tu feed. Lo usa para una sola cosa: <strong>reconocer la pantalla de vídeos cortos y pulsar Atrás</strong>. Nunca lee tus mensajes, contraseñas ni fotos, la detección ocurre entera en tu teléfono y la app solo se conecta a internet para procesar una compra de Pro. Se activa en <em>Ajustes → Accesibilidad → Aplicaciones instaladas → Basta!</em> y ahí mismo puedes desactivarlo cuando quieras.',
      ctaAfter: 2,
      sections: [
        {
          h2: 'Qué es el permiso de accesibilidad y por qué Android te avisa',
          html: `<p>El servicio de accesibilidad es la API que Android creó para los lectores de pantalla y otras tecnologías de asistencia. Permite a una app recibir avisos de lo que aparece en pantalla (qué ventana se ha abierto, qué elementos contiene) y realizar acciones del sistema por ti, como pulsar Atrás.</p>
<p>Esas dos capacidades son justo lo que hace falta para cerrar los Reels: saber que se ha abierto el visor y salir de él. También son potentes, y por eso Android te obliga a activar el servicio a mano y muestra un aviso serio al hacerlo. Hace bien en avisarte: léelo y decide según lo que la app hace de verdad.</p>
<p>No hay otra forma de hacerlo. Android puede decirle a una app qué app está en primer plano, pero no si estás leyendo un mensaje directo o atrapado en el bucle de Reels, y esa diferencia es justo la razón de ser de Basta!. Sin él, una app solo puede ver qué app está abierta, no qué pantalla, así que podría limitar todo Instagram, pero no distinguir los Reels de tus mensajes.</p>`,
        },
        {
          h2: 'Qué lee exactamente Basta! y qué no lee nunca',
          html: `<p>Mientras el servicio está activo, Basta! mira unos pocos detalles técnicos. Ninguno es contenido:</p>
<ul>
<li><strong>Los identificadores (resource ids)</strong> de los elementos de la interfaz: cadenas técnicas como <code>clips_viewer_view_pager</code>, el nombre que Instagram da a su visor de Reels.</li>
<li><strong>El nombre de la pantalla activa</strong> (por ejemplo <code>InstagramMainActivity</code>), para distinguir los mensajes directos del feed.</li>
<li><strong>En Facebook</strong> (función Pro), que oculta esos identificadores, si la etiqueta de accesibilidad de un elemento grande, visible y a pantalla completa contiene la palabra “reel”. En TikTok, la etiqueta del botón “Perfil”, para llevarte allí.</li>
</ul>
<p>Estos valores se comparan en memoria en ese momento y se descartan. Basta! <strong>no</strong> lee el texto de tus mensajes, publicaciones o comentarios, ni los nombres de la gente con la que hablas. No captura la pantalla, no abre tus fotos y no registra lo que escribes.</p>
<p>Nada de lo que ves se envía a ningún sitio: sin cuenta, sin analítica, sin anuncios. La app solo se conecta a internet para procesar una compra de Pro a través de Google Play, validada por RevenueCat con un identificador anónimo generado al azar. Más detalles en la <a href="/privacy.html#es">política de privacidad</a>.</p>`,
        },
        {
          h2: 'Cómo activarlo',
          html: `<p>Las primeras pantallas de Basta! te guían, pero este es el camino completo:</p>
<ol class="steps-list">
<li><strong>Instala Basta!</strong> desde Google Play. Es gratis y no necesita cuenta.</li>
<li><strong>Abre los ajustes del servicio.</strong> La app te lleva a <em>Ajustes → Accesibilidad → Aplicaciones instaladas → Basta!</em>.</li>
<li><strong>Actívalo y confirma.</strong> Android muestra su aviso sobre lo que puede ver el servicio. Léelo y acepta.</li>
<li><strong>Quita las restricciones de batería.</strong> Pon el uso de batería de Basta! en <em>Sin restricciones</em> para que Android no la detenga en segundo plano. En Xiaomi, Huawei y Oppo activa también el <em>Inicio automático</em>.</li>
<li><strong>Pruébalo:</strong> abre Instagram y toca Reels. En menos de un segundo estás de vuelta en tu feed.</li>
</ol>
<p>Si alguna vez Android desactiva el servicio tras una actualización o un fallo, Basta! muestra un aviso en su pantalla principal para que vuelvas a activarlo.</p>`,
        },
        {
          h2: 'Cómo comprobarlo tú, sin fiarte de nosotros',
          html: `<p>No tienes por qué creerte esta página. El código de Basta! es <a href="https://github.com/jose99segura/ReelBlocker" rel="noopener">público en GitHub</a>, y hay dos comprobaciones que no requieren saber programar:</p>
<ul>
<li><strong>Abre <code>HintConfig.kt</code></strong> y busca <code>DEFAULT_INSTAGRAM_REELS</code>, <code>DEFAULT_YOUTUBE_SHORTS</code>, <code>DEFAULT_TIKTOK_FEED</code> y <code>DEFAULT_FACEBOOK_REELS</code>. Son las listas literales de lo que la app busca en pantalla. No hay nada más.</li>
<li><strong>Abre <code>AndroidManifest.xml</code></strong> y lee los permisos: el servicio de accesibilidad, la optimización de batería, las notificaciones e internet, que solo se usa para las compras de Pro.</li>
</ul>
<p>Google también lo revisa. Basta! está declarada en Google Play como herramienta de accesibilidad, y las apps que usan este permiso tienen que justificarlo con una función real y visible para quien la usa.</p>`,
        },
        {
          h2: 'Cómo desactivarlo',
          html: `<p>Cuando quieras, en <em>Ajustes → Accesibilidad → Basta!</em>: lo apagas y listo. No hay cuenta que cerrar ni datos que borrar de ningún servidor, porque nada sobre tu uso salió nunca del teléfono. Si desinstalas la app, se borra todo lo que guardaba.</p>
<p>La única consecuencia está dentro de Basta!: al desactivar la protección se rompe tu racha y tu mascota vuelve a ser un huevo. Es a propósito. Un freno solo funciona si quitarlo te cuesta algo.</p>`,
        },
      ],
      howto: {
        name: 'Activar el servicio de accesibilidad de Basta! en Android',
        anchor: 3,
        steps: [
          { name: 'Instala Basta!', text: 'Instala Basta! gratis desde Google Play. No hace falta cuenta.' },
          { name: 'Abre los ajustes de accesibilidad', text: 'Ve a Ajustes → Accesibilidad → Aplicaciones instaladas → Basta!.' },
          { name: 'Actívalo y confirma', text: 'Activa el servicio y acepta el aviso de Android.' },
          { name: 'Pon el uso de batería en Sin restricciones', text: 'Para que Android no detenga Basta! en segundo plano; en Xiaomi, Huawei y Oppo activa también el Inicio automático.' },
          { name: 'Pruébalo', text: 'Abre Instagram y toca Reels. Basta! te devuelve al feed en menos de un segundo.' },
        ],
      },
      faq: [
        { q: '¿Puede el permiso de accesibilidad leer mis contraseñas?', a: '<p>La API sí permite a una app recibir el contenido de los campos de texto, y por eso el aviso de Android es tan serio. Basta! no lo usa: solo lee identificadores de la interfaz, nombres de pantalla y, en Facebook y TikTok, las etiquetas descritas arriba, nunca campos de texto. No tiene cuenta ni analítica a la que enviar nada, y el código es público para que lo compruebes.</p>' },
        { q: '¿Se pueden bloquear los Reels sin este permiso?', a: '<p>Con esta precisión, no. El Bienestar digital de Android puede limitar tu tiempo total en Instagram sin ningún permiso especial, pero cuenta la app entera y no distingue los Reels de tus mensajes.</p>' },
        { q: '¿Google revisa las apps que lo usan?', a: '<p>Sí. Google Play exige una justificación concreta para usar el servicio de accesibilidad y comprueba que la función declarada sea real y visible para quien la usa. La de Basta! es la de esta página: detectar la pantalla de vídeos cortos y pulsar Atrás.</p>' },
        { q: '¿Basta! usa internet?', a: '<p>Solo para Pro. El bloqueo funciona sin conexión. Cuando compras Pro, Google Play procesa el pago y RevenueCat lo confirma con un identificador anónimo generado al azar. No se envía ningún nombre, email ni dato de uso.</p>' },
      ],
      sources: [
        { name: 'Ayuda de Accesibilidad de Android – Activar servicios de accesibilidad', url: 'https://support.google.com/accessibility/android/answer/6006564?hl=es' },
        { name: 'Código fuente de Basta! en GitHub', url: 'https://github.com/jose99segura/ReelBlocker' },
      ],
    },
  },

  // Privacy policy section for /privacy.html (one section per language on that page).
  policy: {
    h1: 'Política de privacidad',
    updated: 'Última actualización: 2 de diciembre de 2026',
    html: `<h3>En una frase</h3>
<p>Basta! detecta los Reels y los Shorts <strong>íntegramente en tu dispositivo</strong>: no tiene cuentas de usuario, ni analítica, ni publicidad, y nunca envía a ningún sitio lo que ves o haces en otras apps.</p>
<h3>Qué hace la app</h3>
<p>Basta! detecta cuándo abres los Reels de Instagram, los Shorts de YouTube, el feed de TikTok o los Reels de Facebook y ejecuta la acción Atrás del sistema (en TikTok, abre tu perfil) para sacarte de ahí. Usa el servicio de accesibilidad de Android (Accessibility Service), la única API de Android que revela qué pantalla de otra app está visible.</p>
<h3>Qué lee</h3>
<p>Mientras el servicio está activado, Android entrega eventos de accesibilidad de Instagram, YouTube (incluidas las versiones ReVanced/Vanced), TikTok y Facebook. Con cada evento, la app:</p>
<ul>
<li>lee los <em>resource-ids</em> de los elementos visibles de la interfaz (cadenas como <code>clips_viewer_view_pager</code>) para reconocer el visor de Reels o de Shorts;</li>
<li>en Facebook, que oculta esos ids, comprueba si la etiqueta de accesibilidad de un elemento visible a pantalla completa contiene la palabra “reel”; en TikTok busca la etiqueta del botón “Perfil” para llevarte ahí;</li>
<li>comprueba el nombre de la pantalla activa (por ejemplo, <code>InstagramMainActivity</code>) para distinguir contextos como los mensajes directos del feed.</li>
</ul>
<p>Estos valores se comparan en memoria en ese momento y se descartan. La app <strong>no</strong> guarda, registra ni transmite el contenido de mensajes, el texto de publicaciones, nombres, imágenes ni ninguna otra información personal de esas apps.</p>
<h3>Qué guarda en tu dispositivo</h3>
<ul>
<li>Recuentos diarios de Reels/Shorts bloqueados (solo números), tu racha, tu colección de mascotas y tus ajustes.</li>
<li>Si tienes Pro y, en ese caso, la fecha de compra (para mostrar la insignia Founder).</li>
</ul>
<p>Estos datos se quedan en el teléfono. Si tienes activada la copia de seguridad de Android, se incluyen en la copia de tu propia cuenta de Google para que tu progreso sobreviva a un cambio de teléfono. Al desinstalar la app se borran.</p>
<h3>Uso de la red</h3>
<p>El bloqueo funciona sin conexión. La app solo se conecta a internet para las compras: Pro se vende a través de <strong>Google Play Billing</strong>, y <strong>RevenueCat</strong> (un servicio de validación de compras) recibe el recibo de compra y un identificador de usuario de la app anónimo y generado aleatoriamente para confirmar que Pro está activo. No se envía ningún nombre, email ni dato de uso. Consulta la <a href="https://www.revenuecat.com/privacy" rel="noopener">política de privacidad de RevenueCat</a> y la <a href="https://policies.google.com/privacy" rel="noopener">de Google</a>.</p>
<h3>Permisos</h3>
<ul>
<li><code>BIND_ACCESSIBILITY_SERVICE</code> – para detectar las pantallas de vídeos cortos. Lo activas tú en Ajustes → Accesibilidad.</li>
<li><code>REQUEST_IGNORE_BATTERY_OPTIMIZATIONS</code> – opcional, para que Android no detenga el servicio en segundo plano.</li>
<li><code>INTERNET</code> – solo para las compras de Pro, como se describe arriba.</li>
<li><code>POST_NOTIFICATIONS</code> – para avisarte si la protección deja de funcionar (por ejemplo, si el servicio se ha desactivado).</li>
<li>Consultas de paquetes concretas para Instagram, YouTube, TikTok y Facebook – para mostrar un interruptor por cada app instalada. No se solicita <code>QUERY_ALL_PACKAGES</code>.</li>
</ul>
<h3>Este sitio web</h3>
<p>bastareels.com no instala cookies. Puede usar <strong>Umami</strong>, una herramienta de analítica autoalojada y sin cookies, para contar las visitas a las páginas y los clics en el botón de Google Play. Umami no guarda direcciones IP ni crea ningún perfil tuyo; las visitas se cuentan con un hash anónimo que cambia cada día. Como cualquier servidor web, el nuestro guarda registros técnicos de acceso (dirección IP, fecha, página solicitada, navegador) por seguridad y para resolver problemas; se rotan automáticamente y se borran en un plazo de 30 días. El sitio está alojado en nuestro propio servidor en OVH.</p>
<h3>Responsable y tus derechos</h3>
<p>El responsable del tratamiento es Jose Segura, desarrollador independiente en España (contacto: <a href="mailto:senaprojectai@gmail.com">senaprojectai@gmail.com</a>). La app apenas trata datos personales: el recibo de compra y el identificador anónimo se tratan para darte el Pro que has comprado (ejecución de un contrato), y los registros del sitio web, por interés legítimo en mantenerlo seguro. RevenueCat y Google pueden tratar los datos de compra fuera de la UE con sus propias garantías (como las Cláusulas Contractuales Tipo). Puedes pedir por correo el acceso, la rectificación o la supresión de cualquier dato que tengamos, y tienes derecho a reclamar ante la Agencia Española de Protección de Datos (AEPD, <a href="https://www.aepd.es" rel="noopener">www.aepd.es</a>) o la autoridad de tu país.</p>
<h3>Menores</h3>
<p>La app no está dirigida a menores de 13 años y no recoge datos sensibles.</p>
<h3>Cambios y contacto</h3>
<p>Los cambios se publican en esta misma dirección con una fecha nueva. Dudas: <a href="mailto:senaprojectai@gmail.com">senaprojectai@gmail.com</a>. Código fuente: <a href="https://github.com/jose99segura/ReelBlocker" rel="noopener">github.com/jose99segura/ReelBlocker</a>.</p>`,
  },

  about: {
    slug: 'sobre-basta',
    title: 'Sobre Basta! y su desarrollador',
    description: 'Basta! la hace Jose Segura, desarrollador Android independiente en España. Por qué existe, cómo se financia y cómo ponerte en contacto conmigo.',
    h1: 'Hecha por una sola persona, en España',
    html: `<p>Hola, soy <strong>Jose Segura</strong>, desarrollador Android independiente afincado en España, y Basta! es mi app. Detrás no hay ninguna empresa, ni inversores, ni equipo de crecimiento: una sola persona que diseña, programa, prueba en teléfonos reales y responde a todos los emails.</p>
<p>Creé Basta! en 2026 por una razón sencilla. Borrar Instagram o YouTube no era realista: necesitaba los mensajes, los tutoriales y a la gente que está ahí. Lo que no necesitaba era la parte diseñada para que nunca dejara de hacer scroll. Android tenía temporizadores y recordatorios, pero nada que simplemente cerrara los Reels y dejara el resto en paz. Así que lo hice yo.</p>
<h2>Cómo decido qué hace Basta!</h2>
<ul>
<li><strong>Lo esencial nunca va de pago.</strong> Bloquear Reels, Shorts y TikTok es gratis, sin anuncios, y seguirá siéndolo.</li>
<li><strong>Sin cuenta y sin rastreo.</strong> Si una función necesitara tus datos en un servidor, no se construye.</li>
<li><strong>Sincero con los límites.</strong> Android no deja a ninguna app ocultar el botón de Reels, así que hay un breve parpadeo antes de que Basta! lo cierre. Cuando Instagram cambia, la detección puede fallar hasta que sale una actualización.</li>
</ul>
<h2>Cómo se financia</h2>
<p>Con Pro. Hasta el 14 de enero de 2027, Pro es una Edición Founder de pago único por 5,99 €; desde el 15 de enero de 2027 cuesta 19,99 €/año o 2,99 €/mes (solo suscripción, sin pago único). Ese dinero paga que la detección siga funcionando a medida que Instagram, YouTube y TikTok cambian, y las nuevas especies de mascotas.</p>
<h2>Contacto</h2>
<p>Errores, ideas, prensa: <a href="mailto:senaprojectai@gmail.com">senaprojectai@gmail.com</a>. El código fuente es público en <a href="https://github.com/jose99segura/ReelBlocker" rel="noopener">GitHub</a>.</p>`,
    factsTitle: 'Basta! en cifras',
    facts: [
      ['Primera versión', '2026'],
      ['Descargas', 'Más de 1000 en Google Play'],
      ['Valoración', '4,7 / 5 (18 valoraciones)'],
      ['Idiomas', 'Inglés, español, francés, alemán, italiano y portugués'],
      ['Plataforma', 'Android 7.0 o posterior'],
      ['Paquete', '<code>app.reelblocker</code>'],
    ],
  },
};
