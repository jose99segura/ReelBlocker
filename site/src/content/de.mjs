// German content. Same shape as en.mjs (the generator depends on it).
// Strings may contain inline HTML where noted by usage (`<strong>`, `<a>`, `<em>`).
export default {
  lang: 'de',
  locale: 'de_DE',
  name: 'Deutsch',

  ui: {
    skip: 'Zum Inhalt springen',
    home: 'Startseite',
    menu: 'Hauptmenü',
    nav: { how: 'So funktioniert’s', pricing: 'Preise', guides: 'Anleitungen', faq: 'FAQ' },
    langLabel: 'Sprache ändern',
    playTop: 'JETZT BEI',
    iosNote: 'Du hast ein iPhone? Basta! gibt es vorerst nur für Android.',
    footerTagline: 'Schließt Reels, Shorts und TikTok von selbst. Der Rest deiner Apps bleibt.',
    guidesTitle: 'Anleitungen',
    about: 'Über den Entwickler',
    privacy: 'Datenschutzerklärung',
    source: 'Quellcode',
    contact: 'Kontakt',
    madeIn: 'Entwickelt in Spanien von einem unabhängigen Entwickler',
    ogAlt: 'Basta! – die Android-App, die Reels und Shorts für dich schließt',
    by: 'Von',
    updated: 'Aktualisiert',
    updatedDate: '2. Dezember 2026',
    shortAnswer: 'Kurze Antwort',
    tocTitle: 'Auf dieser Seite',
    faqTitle: 'Häufige Fragen',
    sourcesTitle: 'Quellen',
    moreGuides: 'Weitere Anleitungen',
    ctaBoxTitle: 'Soll das automatisch passieren?',
    ctaBoxText: 'Basta! schließt den Kurzvideo-Feed, sobald er sich öffnet. Kostenlos, ohne Konto.',
    founderHero: 'Founder-Angebot: Pro für einmalig 5,99 €, für immer deins – nur bis 14. Januar 2027.',
    currencyNote: 'Preise in Euro; Google Play zeigt dir den Preis in deiner Landeswährung.',
    disclaimer: 'Basta! steht in keiner Verbindung zu Meta, Google oder ByteDance. Instagram, YouTube, TikTok, Google Play und ihre Logos sind Marken ihrer jeweiligen Inhaber.',
    accessLink: 'Warum Basta! die Bedienungshilfen-Berechtigung braucht →',
    guidesCrumb: 'Anleitungen',
    iosTitle: 'Du hast ein iPhone?',
    iosText: 'Basta! gibt es nur für Android: iOS erlaubt diese Art der Bildschirmerkennung nicht. Auf dem iPhone kommt Bildschirmzeit → App-Limits dem am nächsten. Du hast auch ein Android-Handy? Öffne bastareels.com darauf.',
    notFound: 'Diese Seite gibt es nicht. Wähle deine Sprache:',
  },

  home: {
    title: 'Instagram Reels & YouTube Shorts deaktivieren | Basta!',
    description:
      'Kostenlose Android-App: Basta! schließt Instagram Reels, YouTube Shorts und den TikTok-Feed sofort. DMs, Feed und Suche bleiben. Ohne Konto, ohne Werbung.',
    hero: {
      eyebrow: 'Für Android · Kostenlos',
      h1: 'Instagram öffnen. <span class="hl">Reels schließen sich von selbst.</span>',
      sub: 'Basta! merkt, wenn du in Reels, Shorts oder im TikTok-Feed landest, und holt dich sofort wieder raus. Nachrichten, Feed und Suche funktionieren weiter. Nur das endlose Scrollen ist weg.',
      rating: '4,7★ aus 18 Bewertungen bei Google Play · über 1.000 Downloads',
      chips: ['Für immer kostenlos', 'Keine Werbung', 'Kein Konto', 'Kein Instagram-Passwort'],
      demo: {
        aria: 'Animation: Jemand öffnet Reels in Instagram und Basta! schickt ihn in weniger als einer Sekunde zurück zum Feed.',
        toast: 'Basta!',
        caption: 'So sieht es aus: Du tippst auf Reels und bist keine Sekunde später wieder in deinem Feed.',
      },
    },
    answer: {
      h2: 'Was ist Basta!?',
      text: '<strong>Basta! ist eine kostenlose Android-App, die Instagram Reels, YouTube Shorts und den TikTok-Feed automatisch verlässt, sobald du sie öffnest</strong> – ohne den Rest dieser Apps zu sperren. Sie nutzt die Bedienungshilfen von Android, um den Kurzvideo-Bildschirm zu erkennen und für dich auf Zurück zu tippen, komplett auf deinem Handy. Entwickelt wurde sie als Hilfsmittel für Menschen mit ADHS, Angststörungen oder Schwierigkeiten, mit dem Scrollen aufzuhören, wenn es einmal angefangen hat. Entwickelt wird sie von Jose Segura, einem unabhängigen Entwickler aus Spanien.',
    },
    problem: {
      h2: 'Kurzvideos sind so gebaut, dass du nie ans Ende kommst',
      text: 'Jeder Clip dauert Sekunden, der nächste lädt schon, und die Seite hat kein Ende. Genau das ist der Plan. Willenskraft hilft dagegen wenig. Wer Doomscrolling stoppen will, braucht eine Bremse, die von selbst greift.',
      stats: [
        {
          value: '200 Milliarden',
          label: 'Aufrufe von YouTube Shorts <strong>pro Tag</strong>, im Durchschnitt.',
          source: 'YouTube-CEO Neal Mohan, Cannes Lions 2025',
          url: 'https://blog.youtube/news-and-events/neal-mohan-cannes-2025/',
        },
        {
          value: '2 Std. 21 Min.',
          label: 'verbringen Internetnutzer im Schnitt täglich in sozialen Medien.',
          source: 'DataReportal, Digital 2025',
          url: 'https://datareportal.com/reports/digital-2025-global-overview-report',
        },
        {
          value: '71 Studien',
          label: 'ausgewertet: Mehr Kurzvideo-Konsum hing mit <strong>schlechterer Aufmerksamkeit und Selbstkontrolle</strong> zusammen (Korrelation, kein Beweis für Ursache).',
          source: 'Nguyen et al., Psychological Bulletin, 2025',
          url: 'https://doi.org/10.1037/bul0000498',
        },
      ],
    },
    steps: {
      h2: 'So funktioniert’s – in drei Schritten',
      items: [
        { t: 'Basta! installieren', d: 'Kostenlos bei Google Play. Keine Anmeldung, keine E-Mail, nichts vorher einzurichten.' },
        { t: 'Dienst aktivieren', d: 'Die App bringt dich zu <em>Einstellungen → Bedienungshilfen → Basta!</em> und zur Akku-Einstellung, damit Android sie nicht beendet. Zwei Fingertipps, auf dem Bildschirm erklärt.' },
        { t: 'Apps ganz normal nutzen', d: 'Öffne Instagram, YouTube oder TikTok. Sobald Reels, Shorts oder der „Für dich“-Feed erscheinen, tippt Basta! für dich auf Zurück – in weniger als einer Sekunde.' },
      ],
    },
    mascot: {
      h2: 'Jeder Tag ohne Reels lässt dein Maskottchen wachsen',
      text: 'Nur blockieren fühlt sich an wie eine Strafe. Deshalb gibt Basta! dir etwas zurück: eine tägliche Serie und einen Begleiter, der aus einem Ei schlüpft und wächst, solange dein Schutz aktiv bleibt. An Tag 21, wenn sich eine neue Gewohnheit meist festigt, wandert er in deine Sammlung und ein neues Ei einer anderen Art erscheint.',
      stages: ['Ei', 'Angeknackst', 'Jungtier', 'Erwachsen'],
      days: ['Tag 0', 'Tag 3', 'Tag 8', 'Tag 21'],
      stageAlt: ['Drachenei, Tag 0', 'Angeknackstes Drachenei, Tag 3', 'Junger Drache, Tag 8', 'Erwachsener Drache, Tag 21'],
      speciesTitle: 'Sammle alle fünf Arten',
      speciesNames: ['Klassik', 'Drache', 'Schildkröte', 'Wolf', 'Eule'],
      note: 'Klassik und Drache sind kostenlos. Schildkröte, Wolf, Eule und alle Arten, die mit künftigen Updates dazukommen, gibt es mit Pro.',
    },
    who: {
      h2: 'Für wen ist Basta!?',
      intro: 'Basta! ist bei Google Play als Bedienungshilfe-Tool angemeldet: Die App soll Menschen helfen, denen es wirklich schwerfällt, mit dem Scrollen von Kurzvideos aufzuhören.',
      items: [
        { t: 'Menschen mit ADHS', d: 'Endlose, immer neue, sekundenkurze Clips sind das Format, von dem man am schwersten loskommt. Basta! nimmt dir die Entscheidung genau dann ab, wenn sie am schwersten fällt.' },
        { t: 'Angst und nächtliches Scrollen', d: 'Wenn Scrollen dein Weg zum Abschalten ist und du um 2 Uhr nachts in einer Shorts-Schleife hängst, hilft eine automatische Bremse – auch wenn du zu müde bist, selbst zu bremsen.' },
        { t: 'Alle, die die App wollen, nicht den Feed', d: 'Du brauchst Instagram für Nachrichten oder YouTube für Tutorials. Löschen ist keine echte Option. Den Teil zu entfernen, der dich festhält, schon.' },
      ],
    },
    privacy: {
      h2: 'Datenschutz eingebaut, nicht nur versprochen',
      text: 'Die Bedienungshilfen-Berechtigung ist eine große Sache. Deshalb ist Basta! so gebaut, dass du ihm so wenig wie möglich vertrauen musst.',
      items: [
        { t: 'Kein Konto', d: 'Keine Anmeldung, keine E-Mail, kein Profil. App öffnen, fertig.' },
        { t: 'Kein Instagram-Passwort', d: 'Basta! arbeitet in den echten Apps, die du schon nutzt. Du meldest dich darüber nirgends an.' },
        { t: 'Nichts verlässt dein Handy', d: 'Die Erkennung läuft auf dem Gerät. Die App liest nie deine Nachrichten, Beiträge oder Fotos und hat weder Analyse-Tools noch Werbung.' },
      ],
      footnote: 'Online geht die App nur, um einen Pro-Kauf über Google Play abzuwickeln (geprüft von RevenueCat). Der Code ist öffentlich auf <a href="https://github.com/jose99segura/ReelBlocker" rel="noopener">GitHub</a>. Details in der <a href="/privacy.html#de">Datenschutzerklärung</a>.',
    },
    pricing: {
      h2: 'Der Kern ist kostenlos. Pro, wenn du mehr willst.',
      intro: 'Reels, Shorts und TikTok blockieren ist kostenlos, ohne Zeitlimit und ohne Werbung – und das bleibt so. Pro bringt Extras für alle, die weiter gehen wollen.',
      free: {
        title: 'Kostenlos',
        price: '0 €',
        sub: 'für immer',
        items: [
          'Instagram Reels, YouTube Shorts und den TikTok-Feed automatisch verlassen',
          'Funktioniert mit ReVanced, ReVanced Extended und Vanced',
          'Tägliche Serie und ein Maskottchen, das sich entwickelt',
          'Zwei sammelbare Arten: Klassik und Drache',
          'Blockierungen von heute, 7-Tage-Diagramm und dein Rekord',
          'Sicherung in deinem Google-Konto',
        ],
      },
      pro: {
        badge: 'Founder Edition',
        title: 'Pro',
        price: '5,99 € einmalig',
        sub: 'bis 14.01.2027 – Pro für immer',
        items: [
          'Auch Facebook Reels blockieren',
          'Drei weitere Arten, plus alle künftigen',
          'Kurze tägliche Pausen, ohne die Serie zu verlieren',
          'Reels erlauben, die Freunde dir per DM schicken',
          'Optional Stories oder eine ganze App blockieren',
          'Erweiterte Statistiken und ein Widget für den Startbildschirm',
        ],
      },
      founder:
        '<strong>Eine ehrliche Frist.</strong> Bis zum 14. Januar 2027 kostet Pro einmalig 5,99 € und bleibt dir als Founder für immer. Ab dem 15. Januar 2027 kostet es 19,99 €/Jahr oder 2,99 €/Monat (nur noch im Abo, ohne Einmalkauf). Founder zahlen nie wieder. An diesem Tag kommt eine große neue Version mit neuen Kreaturen und sozialen Funktionen gegen die Dopamin-Falle.',
    },
    compare: {
      h2: 'Warum es in den echten Apps funktioniert',
      intro: 'Viele „Social Media ohne Reels“-Apps öffnen die Webversion von Instagram oder YouTube in ihrem eigenen Browser. Das kann funktionieren, hat aber Nachteile. Basta! geht den anderen Weg.',
      cols: ['', 'Basta!', 'Browser-basierte Apps'],
      rows: [
        ['Nutzt die echten Apps von Instagram, YouTube und TikTok', '✓ Ja', 'Nein, eine Webversion in ihrer App'],
        ['Fragt nach deinem Instagram-Passwort', '✓ Nie', 'Meist, für eine erneute Anmeldung'],
        ['Benachrichtigungen, DMs, Fotos senden', '✓ Wie gewohnt', 'Oft eingeschränkt'],
        ['Konto erforderlich', '✓ Keins', 'Oft'],
        ['Preis für das Blockieren', '✓ Kostenlos', 'Oft ein Abo'],
      ],
      note: 'Das ist ein allgemeiner Vergleich zweier Ansätze, keine Bewertung einer bestimmten App. Beide haben ihren Platz: Browser-basierte Apps laufen auch auf dem iPhone, Basta! nicht.',
    },
    faq: {
      h2: 'Häufige Fragen',
      items: [
        { q: 'Blockiert Basta! Instagram oder YouTube komplett?', a: '<p>Nein. Nur der Kurzvideo-Teil wird geschlossen: Instagram Reels, YouTube Shorts und der „Für dich“-Feed von TikTok. Nachrichten, dein Feed, die Suche, Stories und normale YouTube-Videos funktionieren weiter. Wenn du eine App ganz sperren willst, hat Pro pro App einen optionalen Schalter „Ganze App blockieren“.</p>' },
        { q: 'Warum braucht die App die Bedienungshilfen-Berechtigung?', a: '<p>Sie ist die einzige Android-Funktion, mit der eine App erkennen kann, welcher Bildschirm einer anderen App gerade offen ist. Ohne sie könnte Basta! den Reels-Player nicht von deinem normalen Feed unterscheiden. Die Berechtigung wird nur dafür genutzt: den Kurzvideo-Bildschirm erkennen und auf Zurück tippen.</p>' },
        { q: 'Kann Basta! meine Nachrichten lesen?', a: '<p>Nein. Die App sucht nach dem technischen Namen des Kurzvideo-Players (zum Beispiel <code>clips_viewer_view_pager</code> bei Instagram), vergleicht ihn im Arbeitsspeicher und verwirft ihn. Nachrichteninhalte, Beiträge, Fotos oder Namen werden weder gespeichert noch gesendet. Die App hat keine Analyse-Tools.</p>' },
        { q: 'Ist das wirklich kostenlos?', a: '<p>Ja. Reels, Shorts und TikTok blockieren, die Serie, das Maskottchen und zwei Arten sind kostenlos, ohne Zeitlimit und ohne Werbung. Pro ist optional und bringt Facebook Reels, weitere Arten, Pausen, Reels aus DMs und mehr.</p>' },
        { q: 'Was passiert am 15. Januar 2027?', a: '<p>Pro gibt es dann nicht mehr als einmalige Founder Edition für 5,99 €, sondern für 19,99 €/Jahr oder 2,99 €/Monat (nur noch im Abo, ohne Einmalkauf). Wer vorher gekauft hat, behält Pro für immer. Die kostenlosen Funktionen ändern sich nicht.</p>' },
        { q: 'Funktioniert es auf Samsung, Xiaomi, Huawei oder OnePlus?', a: '<p>Ja, auf jedem Handy mit Android 7.0 oder neuer. Manche Hersteller beenden Hintergrunddienste sehr aggressiv. Erlaube Basta! deshalb, ohne Akku-Einschränkungen zu laufen, und aktiviere bei Xiaomi, Huawei oder Oppo <em>Autostart</em>. Die App führt dich durch die Schritte.</p>' },
        { q: 'Funktioniert es mit YouTube ReVanced oder Vanced?', a: '<p>Ja. ReVanced, ReVanced Extended und Vanced werden als YouTube erkannt, Shorts werden also auch dort blockiert.</p>' },
        { q: 'Kann ich ein Reel trotzdem ansehen, wenn mir ein Freund eins schickt?', a: '<p>Mit Pro kannst du Reels erlauben, die du aus Direktnachrichten öffnest. So läuft das Reel deines Freundes, während der endlose Feed geschlossen bleibt.</p>' },
        { q: 'Gibt es eine iPhone-Version?', a: '<p>Nein. Basta! nutzt eine Android-Funktion, die iOS nicht bietet, und gibt es deshalb nur für Android.</p>' },
        { q: 'Was passiert, wenn Instagram oder YouTube ihre App ändern?', a: '<p>Wenn sich ein Layout ändert, wird die Erkennung mit App-Updates angepasst. Wenn doch mal etwas durchrutscht, schreib an <a href="mailto:senaprojectai@gmail.com">senaprojectai@gmail.com</a> – Korrekturen kommen mit den App-Updates.</p>' },
      ],
    },
    final: {
      h2: 'Hol dir deine Abende zurück',
      text: 'Installiere Basta!, schalte es einmal ein – und wenn dein Daumen das nächste Mal Richtung Reels wandert, kommt er nicht weit.',
    },
  },

  guides: {
    instagram: {
      slug: 'instagram-reels-deaktivieren-android',
      navTitle: 'Instagram Reels deaktivieren auf Android',
      cardText: 'In Instagram gibt es dafür keinen Schalter. Das funktioniert wirklich – und deine DMs bleiben.',
      title: 'Instagram Reels deaktivieren auf Android (Anleitung 2026)',
      description:
        'Instagram hat keine Einstellung, um Reels auszuschalten. Alle Methoden für Android 2026 im Vergleich – und wie du Reels automatisch blockierst, DMs bleiben.',
      h1: 'Instagram Reels deaktivieren auf Android',
      readTime: '6 Min. Lesezeit',
      about: 'Instagram Reels',
      answer:
        'Instagram hat <strong>keine Einstellung, um Reels zu deaktivieren</strong> – weder auf Android noch sonst wo. Der zuverlässige Weg auf Android ist eine App, die den Reels-Bildschirm erkennt und automatisch verlässt: Installiere <strong>Basta!</strong> (kostenlos), aktiviere es unter <em>Einstellungen → Bedienungshilfen</em>, und jedes Mal, wenn sich Reels öffnet, landest du in weniger als einer Sekunde wieder in deinem Feed. DMs, Stories und die Suche funktionieren weiter.',
      ctaAfter: 1,
      sections: [
        {
          h2: 'Kann man Reels in den Instagram-Einstellungen ausschalten?',
          html: `<p>Nein. Stand Dezember 2026 bietet Instagram keine Option, den Reels-Tab auszublenden oder Reels aus deinem Feed fernzuhalten. Die Einstellungen, die danach klingen, machen etwas anderes:</p>
<ul>
<li><strong>„Kein Interesse“</strong> bei einem Reel ändert nur, welche Reels du siehst, nicht ob du sie siehst.</li>
<li><strong>Tägliches Zeitlimit</strong> (im Zeitmanagement in den Instagram-Einstellungen) zeigt nach einer festgelegten Zeit eine Erinnerung. Die lässt sich mit einem Tipp wegklicken und zählt ganz Instagram, nicht nur Reels.</li>
<li><strong>Die Steuerung sensibler Inhalte</strong> filtert Themen. Reels bleiben.</li>
</ul>
<p>Wenn du also Reels loswerden, Instagram aber weiter nutzen willst, muss die Lösung von außerhalb der App kommen.</p>`,
        },
        {
          h2: 'Reels automatisch blockieren mit Basta! (empfohlen)',
          html: `<p>Basta! achtet auf genau eine Sache: den Reels-Player. Sobald er erscheint, tippt die App für dich auf die Zurück-Taste von Android. Alles andere in Instagram bleibt, wie es ist.</p>
<ol class="steps-list">
<li><strong>Installiere Basta!</strong> bei Google Play. Kostenlos und ohne Konto.</li>
<li><strong>Schalte den Dienst ein.</strong> Die App öffnet <em>Einstellungen → Bedienungshilfen → Installierte Apps → Basta!</em>. Aktivieren und bestätigen.</li>
<li><strong>Entferne Akku-Einschränkungen.</strong> Erlaube Basta!, ohne Akku-Optimierung im Hintergrund zu laufen, damit Android die App nicht über Nacht beendet. Bei Xiaomi, Huawei und Oppo zusätzlich <em>Autostart</em> aktivieren.</li>
<li><strong>Prüfe den Instagram-Schalter</strong> in den Einstellungen von Basta! (standardmäßig an).</li>
<li><strong>Teste es:</strong> Öffne Instagram und tippe auf den Reels-Tab. In weniger als einer Sekunde bist du wieder im Feed.</li>
</ol>
<p>Basta! erwischt auch Reels, die du aus dem Entdecken-Raster oder aus einem Beitrag im Feed öffnest. Reels, die dir Freunde per DM schicken, kannst du mit Pro optional erlauben – und mit Pro lassen sich auch Stories oder die ganze App blockieren, wenn du es strenger willst.</p>`,
        },
        {
          h2: 'Andere Methoden und ihre Haken',
          html: `<table class="mini"><thead><tr><th scope="col">Methode</th><th scope="col">Sind Reels weg?</th><th scope="col">Haken</th></tr></thead><tbody>
<tr><th scope="row">Instagram im Browser (instagram.com)</th><td>Größtenteils, Reels sind weniger präsent</td><td>Langsam, meldet dich ab und zu ab, schlechtere DMs, keine richtigen Benachrichtigungen</td></tr>
<tr><th scope="row">Browser-Erweiterungen, die Reels ausblenden</th><td>Ja, aber nur auf der Website</td><td>Laufen in Firefox oder Chrome am Computer, nicht in der Android-App</td></tr>
<tr><th scope="row">Alte Instagram-Version installieren (APK)</th><td>Eine Zeit lang</td><td>Unsichere Quelle, keine Sicherheitsupdates, Instagram erzwingt irgendwann ein Update</td></tr>
<tr><th scope="row">Timer von Digital Wellbeing</th><td>Nein</td><td>Begrenzt ganz Instagram, nicht nur Reels</td></tr>
<tr><th scope="row">Instagram löschen</th><td>Ja</td><td>Du verlierst auch Nachrichten, Freunde und Gruppen</td></tr>
</tbody></table>
<p>Für die meisten ist die Abwägung klar: Die echte App behalten und nur den Teil entfernen, der dich am Scrollen halten soll.</p>`,
        },
        {
          h2: 'Ist es sicher, einer App die Bedienungshilfen-Berechtigung zu geben?',
          html: `<p>Berechtigte Frage. Mit dieser Berechtigung kann eine App sehen, was auf dem Bildschirm ist – genau deshalb musst du sie in Android von Hand einschalten. Drei Dinge solltest du bei jeder App prüfen, die danach fragt:</p>
<ul>
<li><strong>Braucht sie für ihre Hauptaufgabe Internet?</strong> Basta! erkennt Reels komplett auf dem Handy und geht nur online, um einen Pro-Kauf abzuwickeln.</li>
<li><strong>Will sie, dass du dich bei Instagram anmeldest?</strong> Basta! nie.</li>
<li><strong>Kann man den Code einsehen?</strong> Der Quellcode von Basta! ist <a href="https://github.com/jose99segura/ReelBlocker" rel="noopener">öffentlich auf GitHub</a>.</li>
</ul>
<p>Außerdem ist Basta! bei Google Play offiziell als Bedienungshilfe-Tool angemeldet. Die Nutzung der Berechtigung wird also an genau diesem Zweck gemessen.</p>`,
        },
        {
          h2: 'Wenn sich Reels trotzdem öffnet',
          html: `<ul>
<li><strong>Der Dienst hat sich ausgeschaltet:</strong> Android deaktiviert Bedienungshilfen manchmal nach einem Update oder Absturz. Schalte ihn unter <em>Einstellungen → Bedienungshilfen</em> wieder ein; Basta! zeigt dann auf dem Startbildschirm eine Warnung.</li>
<li><strong>Der Energiesparmodus hat die App beendet:</strong> Stelle die Akkunutzung von Basta! auf <em>Nicht eingeschränkt</em> und aktiviere Autostart bei Xiaomi/Huawei/Oppo.</li>
<li><strong>Instagram wurde gerade aktualisiert:</strong> Ein Redesign kann den Reels-Bildschirm verändern. Aktualisiere Basta! und schreib an <a href="mailto:senaprojectai@gmail.com">senaprojectai@gmail.com</a>, falls es bleibt.</li>
</ul>`,
        },
      ],
      howto: {
        name: 'Instagram Reels auf Android mit Basta! blockieren',
        anchor: 2,
        steps: [
          { name: 'Basta! installieren', text: 'Installiere Basta! kostenlos bei Google Play. Ein Konto ist nicht nötig.' },
          { name: 'Bedienungshilfe aktivieren', text: 'Öffne Einstellungen → Bedienungshilfen → Installierte Apps → Basta! und schalte es ein.' },
          { name: 'Akku-Einschränkungen entfernen', text: 'Stelle die Akkunutzung von Basta! auf „Nicht eingeschränkt“; bei Xiaomi, Huawei und Oppo zusätzlich Autostart aktivieren.' },
          { name: 'Instagram öffnen', text: 'Tippe auf den Reels-Tab. Basta! bringt dich in weniger als einer Sekunde zurück zum Feed.' },
        ],
      },
      faq: [
        { q: 'Kann ich den Reels-Tab in Instagram ausblenden?', a: '<p>Nein, Instagram lässt dich den Reels-Tab weder ausblenden noch verschieben. Auch Basta! kann den Button nicht verstecken (Android erlaubt das ohne Root nicht), schließt Reels aber sofort, wenn du darauf tippst.</p>' },
        { q: 'Bekomme ich weiterhin Reels, die mir Freunde schicken?', a: '<p>Ja. Nachrichten funktionieren ganz normal. Mit Basta! Pro kannst du außerdem festlegen, dass Reels aus einer DM abgespielt werden.</p>' },
        { q: 'Blockiert das Ausschalten der Reels auch Stories?', a: '<p>Nein, Stories funktionieren weiter – außer du blockierst sie zusätzlich (eine Pro-Option).</p>' },
        { q: 'Funktioniert das auf dem iPhone?', a: '<p>Nein. Basta! gibt es nur für Android, weil iOS diese Art der Bildschirmerkennung nicht zulässt.</p>' },
      ],
      sources: [
        { name: 'Instagram-Hilfebereich – Zeitmanagement', url: 'https://help.instagram.com/195902884574087' },
        { name: 'Android-Hilfe zu Bedienungshilfen – Bedienungshilfen aktivieren', url: 'https://support.google.com/accessibility/android/answer/6006564?hl=de' },
      ],
    },

    youtube: {
      slug: 'youtube-shorts-deaktivieren-android',
      navTitle: 'YouTube Shorts deaktivieren auf Android',
      cardText: 'Shorts ausblenden mit „Kein Interesse“ hält nur 30 Tage. Ein dauerhafter Weg, bei dem normale Videos bleiben.',
      title: 'YouTube Shorts deaktivieren auf Android – dauerhaft (2026)',
      description:
        'Der einzige dauerhafte Weg, YouTube Shorts auf Android zu deaktivieren: gratis, ohne Root, normale Videos bleiben. Und warum „Kein Interesse“ nur 30 Tage hält.',
      h1: 'YouTube Shorts deaktivieren auf Android',
      readTime: '6 Min. Lesezeit',
      about: 'YouTube Shorts',
      answer:
        'YouTube hat <strong>keine dauerhafte Einstellung, um Shorts zu deaktivieren</strong>. „Kein Interesse“ beim Shorts-Regal blendet es nur für etwa 30 Tage aus, und den Shorts-Timer kannst du wegklicken. Um Shorts auf Android endgültig zu blockieren, installiere <strong>Basta!</strong> (kostenlos): Die App erkennt den Shorts-Player und verlässt ihn in weniger als einer Sekunde, während normale Videos, Suche und Abos weiter funktionieren.',
      ctaAfter: 1,
      sections: [
        {
          h2: 'Was YouTube dir bei Shorts erlaubt',
          html: `<ul>
<li><strong>„Kein Interesse“ / das ✕ am Shorts-Regal</strong> blendet Shorts für etwa 30 Tage auf deiner Startseite aus. Danach kommen sie zurück – und der Shorts-Tab bleibt sowieso.</li>
<li><strong>Timer für den Shorts-Feed</strong> (<em>Einstellungen → Allgemein</em>, seit Ende 2025 schrittweise verfügbar) setzt ein tägliches Limit für das Scrollen im Shorts-Feed. Ist es aufgebraucht, kommt eine Erinnerung, die du wegklicken kannst.</li>
<li><strong>Wiedergabeverlauf pausieren</strong> macht Empfehlungen weniger persönlich, was Shorts auf der Startseite reduzieren kann. Den Shorts-Tab entfernt es nicht.</li>
</ul>
<p>Nichts davon ist dauerhaft, und nichts davon hält dich auf, wenn du schon im Shorts-Player bist.</p>`,
        },
        {
          h2: 'Shorts dauerhaft blockieren mit Basta!',
          html: `<ol class="steps-list">
<li><strong>Installiere Basta!</strong> bei Google Play. Kostenlos, ohne Konto.</li>
<li><strong>Schalte den Dienst ein</strong> unter <em>Einstellungen → Bedienungshilfen → Installierte Apps → Basta!</em>.</li>
<li><strong>Stelle die Akkunutzung auf „Nicht eingeschränkt“</strong>, damit Android die App im Hintergrund nicht beendet (und aktiviere Autostart bei Xiaomi, Huawei und Oppo).</li>
<li><strong>Öffne YouTube und tippe auf Shorts.</strong> In weniger als einer Sekunde bist du wieder da, wo du warst.</li>
</ol>
<p>Das funktioniert überall, wo sich der Shorts-Player öffnet: im Shorts-Tab, im Regal auf der Startseite, auf einer Kanalseite oder über einen Link. Normale Videos – auch Hochformat-Videos, die du als reguläres Video öffnest – sind nicht betroffen.</p>
<p>Basta! erkennt außerdem <strong>YouTube ReVanced, ReVanced Extended und Vanced</strong> als YouTube, Shorts bleiben also auch dort blockiert.</p>`,
        },
        {
          h2: 'Andere Methoden im Vergleich',
          html: `<table class="mini"><thead><tr><th scope="col">Methode</th><th scope="col">Dauerhaft?</th><th scope="col">Haken</th></tr></thead><tbody>
<tr><th scope="row">„Kein Interesse“ am Shorts-Regal</th><td>Nein, etwa 30 Tage</td><td>Shorts-Tab bleibt; das Regal kommt zurück</td></tr>
<tr><th scope="row">Shorts-Timer von YouTube</th><td>Ja, als Erinnerung</td><td>Wegklickbar; zählt nur den Shorts-Feed</td></tr>
<tr><th scope="row">YouTube im Browser + Erweiterung</th><td>Ja, am Computer</td><td>Erweiterungen laufen nicht in der Android-App</td></tr>
<tr><th scope="row">Modifizierte YouTube-Apps ohne Shorts</th><td>Größtenteils</td><td>Inoffizielle Versionen, verstoßen gegen die YouTube-Nutzungsbedingungen, manuelle Updates nötig</td></tr>
<tr><th scope="row">Basta!</th><td>Ja</td><td>Nur Android; braucht die Bedienungshilfen-Berechtigung</td></tr>
</tbody></table>`,
        },
        {
          h2: 'YouTube nicht auf Shorts öffnen lassen – oder einen Short als normales Video ansehen',
          html: `<p>Oft landest du in den Shorts, ohne sie gesucht zu haben: YouTube startet im Shorts-Tab, eine Benachrichtigung führt direkt zu einem Short oder jemand schickt dir einen Link <code>youtube.com/shorts/…</code>. Die offizielle App hat keine Einstellung, die das verhindert.</p>
<ul>
<li><strong>Mit aktiviertem Basta! ist egal, wie du hineingekommen bist</strong>: Sobald der Shorts-Player aufgeht, verlässt Basta! ihn und du bist zurück auf der Startseite oder dort, wo du warst.</li>
<li><strong>Um einen bestimmten Short als normales Video zu sehen</strong>, öffne ihn im Browser und ersetze in der Adresse <code>/shorts/</code> durch <code>/watch?v=</code>. Er läuft dann im klassischen Player, mit Fortschrittsleiste und ohne Sprung zum nächsten Short. Das klappt vor allem im Desktop-Browser; die YouTube-App kann ihn wieder als Short öffnen.</li>
</ul>`,
        },
        {
          h2: 'Kinder und Jugendliche',
          html: `<p>Für das Handy eines Kindes geben <strong>YouTube Kids</strong> und betreute Google-Konten Eltern mehr Kontrolle, und mit Family Link lassen sich Zeitlimits setzen. Basta! ist für Menschen gedacht, die sich selbst bremsen wollen, nicht als Jugendschutz-Tool: Wer das Handy hat, kann es ausschalten. Für Jugendliche, die selbst weniger scrollen wollen, passt es aber gut, weil es Shorts entfernt, ohne YouTube wegzunehmen.</p>`,
        },
        {
          h2: 'Wenn Shorts trotzdem laufen',
          html: `<ul>
<li>Prüfe, ob der Dienst von Basta! unter <em>Einstellungen → Bedienungshilfen</em> noch aktiv ist (die App warnt dich, falls nicht).</li>
<li>Stelle sicher, dass die Akkunutzung von Basta! auf <em>Nicht eingeschränkt</em> steht.</li>
<li>Aktualisiere nach einem großen YouTube-Update auch Basta!. Rutscht trotzdem ein Short durch, schreib an <a href="mailto:senaprojectai@gmail.com">senaprojectai@gmail.com</a>.</li>
</ul>`,
        },
      ],
      howto: {
        name: 'YouTube Shorts auf Android mit Basta! deaktivieren',
        anchor: 2,
        steps: [
          { name: 'Basta! installieren', text: 'Installiere Basta! kostenlos bei Google Play.' },
          { name: 'Bedienungshilfe aktivieren', text: 'Gehe zu Einstellungen → Bedienungshilfen → Installierte Apps → Basta! und schalte es ein.' },
          { name: 'Akkunutzung auf „Nicht eingeschränkt“ stellen', text: 'So beendet Android Basta! nicht im Hintergrund.' },
          { name: 'YouTube öffnen', text: 'Tippe auf Shorts. Basta! verlässt den Shorts-Player in weniger als einer Sekunde; normale Videos funktionieren weiter.' },
        ],
      },
      faq: [
        { q: 'Kann ich den Shorts-Button aus YouTube entfernen?', a: '<p>In der offiziellen App nicht. Auch Basta! kann den Button nicht entfernen – aber egal, worauf du tippst, der Shorts-Player schließt sich sofort.</p>' },
        { q: 'Funktionieren normale Videos weiter?', a: '<p>Ja. Nur der Shorts-Player wird geschlossen. Normale Videos, Suche, Abos, Playlists und Kommentare bleiben unberührt.</p>' },
        { q: 'Wie verhindere ich, dass YouTube auf Shorts öffnet?', a: '<p>Die YouTube-App hat dafür keine Einstellung. Mit aktiviertem Basta! schließt sich der Player sofort, wenn YouTube auf Shorts startet oder ein Link dich zu einem Short bringt, und du landest wieder auf der Startseite oder dort, wo du warst.</p>' },
        { q: 'Funktioniert es mit YouTube Music?', a: '<p>Basta! greift nicht in YouTube Music, YouTube Kids oder YouTube Studio ein.</p>' },
        { q: 'Blockiert es Shorts auch auf dem Smart-TV?', a: '<p>Nein, nur auf dem Android-Handy oder -Tablet, auf dem Basta! installiert ist.</p>' },
      ],
      sources: [
        { name: 'YouTube-Hilfe – Shorts auf YouTube verwalten', url: 'https://support.google.com/youtube/answer/10059070?hl=de' },
        { name: 'YouTube-Blog – Neal Mohan bei den Cannes Lions 2025', url: 'https://blog.youtube/news-and-events/neal-mohan-cannes-2025/' },
      ],
    },

    tiktok: {
      slug: 'tiktok-feed-blockieren-android',
      navTitle: 'TikTok-Feed blockieren auf Android',
      cardText: 'TikTok für Nachrichten und eigene Posts behalten, ohne in „Für dich“ zu versinken.',
      title: 'TikTok blockieren auf Android: „Für dich“-Feed stoppen',
      description:
        'TikTok-Limits sind schnell umgangen. So blockierst du den „Für dich“-Feed auf Android und behältst Nachrichten und Profil – oder sperrst TikTok ganz.',
      h1: 'TikTok-Feed blockieren auf Android',
      readTime: '5 Min. Lesezeit',
      about: 'TikTok',
      answer:
        'Das <strong>tägliche Bildschirmzeit-Limit von TikTok lässt sich mit einem Code oder einem Tipp umgehen</strong>, und den „Für dich“-Feed kann man nicht abschalten. Auf Android erkennt <strong>Basta!</strong> (kostenlos) den Vollbild-Feed und bringt dich stattdessen zu deinem Profil – so kannst du weiter Nachrichten beantworten und posten, ohne ins Scrollen zu fallen. Mit Pro kannst du TikTok komplett blockieren.',
      ctaAfter: 1,
      sections: [
        {
          h2: 'Was die TikTok-Einstellungen selbst bringen',
          html: `<ul>
<li><strong>Tägliche Bildschirmzeit</strong> (<em>Einstellungen → Bildschirmzeit</em>) zeigt einen Hinweis, wenn du das Limit erreichst. Für Erwachsene lässt es sich mit einem Tipp oder einem selbst gewählten Code verlängern.</li>
<li><strong>Bildschirmzeit-Pausen</strong> erinnern dich nach einer Weile ununterbrochener Nutzung an eine Pause.</li>
<li><strong>Der eingeschränkte Modus</strong> filtert Inhalte, begrenzt aber nicht die Zeit.</li>
</ul>
<p>Anders als bei Instagram oder YouTube <em>ist</em> TikTok fast komplett der Feed. Deshalb braucht es zum Blockieren einen anderen Ansatz.</p>`,
        },
        {
          h2: 'Den „Für dich“-Feed blockieren mit Basta!',
          html: `<p>Bei TikTok bringt dich Zurück im Feed nur zum vorherigen Video. Deshalb macht Basta! hier etwas anderes: Sobald der Vollbild-Videofeed erscheint, <strong>bringt dich die App zu deinem Profil</strong>. Von dort funktionieren Nachrichten, deine eigenen Videos und die Einstellungen wie gewohnt.</p>
<ol class="steps-list">
<li><strong>Installiere Basta!</strong> bei Google Play. Kostenlos, ohne Konto.</li>
<li><strong>Schalte den Dienst ein</strong> unter <em>Einstellungen → Bedienungshilfen → Installierte Apps → Basta!</em>.</li>
<li><strong>Stelle die Akkunutzung auf „Nicht eingeschränkt“</strong> (und Autostart bei Xiaomi, Huawei, Oppo).</li>
<li><strong>Prüfe den TikTok-Schalter</strong> in Basta! und öffne TikTok. Du landest auf deinem Profil statt im Feed.</li>
</ol>`,
        },
        {
          h2: 'TikTok komplett blockieren',
          html: `<p>Wenn du TikTok gar nicht mehr öffnen willst, hat Basta! Pro pro App die Option <strong>„Ganze App blockieren“</strong>: Sobald TikTok in den Vordergrund kommt, landest du auf dem Startbildschirm. Die Option ist standardmäßig aus und wird pro App gewählt.</p>
<p>Auch die in Android eingebauten <strong>App-Timer von Digital Wellbeing</strong> können TikTok nach einem Tageslimit pausieren. Das lässt sich in den Einstellungen rückgängig machen, ist aber eine nützliche Hürde.</p>`,
        },
        {
          h2: 'Andere Methoden im Vergleich',
          html: `<table class="mini"><thead><tr><th scope="col">Methode</th><th scope="col">Stoppt den Feed?</th><th scope="col">Haken</th></tr></thead><tbody>
<tr><th scope="row">Tägliche Bildschirmzeit von TikTok</th><td>Nur als Erinnerung</td><td>Mit einem Tipp oder deinem eigenen Code umgangen</td></tr>
<tr><th scope="row">App-Timer von Digital Wellbeing</th><td>Nach dem Limit</td><td>Alles oder nichts; leicht abzuschalten</td></tr>
<tr><th scope="row">TikTok deinstallieren</th><td>Ja</td><td>Du verlierst Nachrichten und den Zugriff auf dein Konto am Handy</td></tr>
<tr><th scope="row">Basta!</th><td>Ja, jedes Mal</td><td>Nur Android; braucht die Bedienungshilfen-Berechtigung</td></tr>
</tbody></table>`,
        },
      ],
      howto: {
        name: 'Den TikTok-„Für dich“-Feed auf Android mit Basta! blockieren',
        anchor: 2,
        steps: [
          { name: 'Basta! installieren', text: 'Installiere Basta! kostenlos bei Google Play.' },
          { name: 'Bedienungshilfe aktivieren', text: 'Gehe zu Einstellungen → Bedienungshilfen → Installierte Apps → Basta! und schalte es ein.' },
          { name: 'Akkunutzung auf „Nicht eingeschränkt“ stellen', text: 'Damit Android Basta! nicht im Hintergrund beendet.' },
          { name: 'TikTok öffnen', text: 'Sobald der „Für dich“-Feed erscheint, bringt Basta! dich zu deinem Profil.' },
        ],
      },
      faq: [
        { q: 'Kann ich TikTok-Nachrichten weiter senden und lesen?', a: '<p>Ja. Basta! reagiert nur auf den Vollbild-Videofeed; Posteingang und Profil funktionieren weiter.</p>' },
        { q: 'Blockiert es auch TikTok Lite?', a: '<p>Basta! zielt auf die Haupt-App von TikTok (<code>com.zhiliaoapp.musically</code>). Andere Varianten werden möglicherweise nicht erkannt.</p>' },
        { q: 'Ist das Blockieren von TikTok kostenlos?', a: '<p>Ja, den „Für dich“-Feed zu blockieren gehört zum kostenlosen Kern. Die ganze App zu blockieren ist eine Pro-Option.</p>' },
      ],
      sources: [
        { name: 'TikTok-Support – Bildschirmzeit', url: 'https://support.tiktok.com/en/account-and-privacy/account-information/screen-time' },
        { name: 'Android-Hilfe – Digital Wellbeing: Bildschirmzeit im Blick behalten', url: 'https://support.google.com/android/answer/9346420?hl=de' },
      ],
    },
    youshorts: {
      slug: 'youshorts-xiaomi-was-ist-das',
      navTitle: 'YouShorts auf Xiaomi: Was ist das und wie entfernst du es?',
      cardText: 'Das von allein aufgetauchte Symbol ist nicht YouTube Shorts. Was es ist und wie du es vom Xiaomi, Redmi oder POCO entfernst.',
      title: 'YouShorts auf Xiaomi: Was ist das und wie entfernen? (2026)',
      description:
        'YouShorts auf deinem Xiaomi, Redmi oder POCO? Das ist nicht YouTube Shorts, sondern eine Mi-Video-Verknüpfung. So entfernst und deaktivierst du es.',
      h1: 'YouShorts auf Xiaomi: Was ist das und wie entfernst du es?',
      readTime: '4 Min. Lesezeit',
      about: 'YouShorts (Xiaomi Mi Video)',
      answer:
        '<strong>YouShorts ist keine eigene App und hat nichts mit YouTube Shorts zu tun</strong>: Es ist eine Verknüpfung, die den Kurzvideo-Bereich von <strong>Mi Video</strong> öffnet, dem vorinstallierten Player auf Xiaomi-, Redmi- und POCO-Handys. Zum Entfernen halte das Symbol gedrückt und tippe auf <em>Entfernen</em>. Damit es nicht wiederkommt, deaktiviere oder deinstalliere Mi Video, wenn dein Handy das erlaubt. Und wenn dich eher YouTube Shorts oder Instagram Reels fesseln, erledigt das <strong>Basta!</strong> (kostenlos).',
      ctaAfter: 3,
      ctaTitle: 'Sind in Wahrheit Reels und Shorts das Problem?',
      ctaText: 'Basta! schließt Instagram Reels, YouTube Shorts und den TikTok-Feed, sobald sie sich öffnen. Kostenlos, ohne Konto.',
      sections: [
        {
          h2: 'Was YouShorts ist und warum es auf deinem Handy ist',
          html: `<p>YouShorts erscheint oft auf dem Startbildschirm von Xiaomi-, Redmi- und POCO-Handys, ohne dass du es installiert hast. Trotz des Namens <strong>stammt es nicht von Google</strong>: Es ist eine Verknüpfung zum Kurzvideo-Bereich von <strong>Mi Video</strong>, Xiaomis Video-App.</p>
<p>Deshalb findest du es nicht in der App-Liste, und deshalb funktioniert „YouShorts deinstallieren“ nicht wie bei einer normalen App: Dahinter steckt Mi Video.</p>`,
        },
        {
          h2: 'So entfernst du das YouShorts-Symbol',
          html: `<ol class="steps-list">
<li><strong>Halte das YouShorts-Symbol</strong> auf dem Startbildschirm gedrückt.</li>
<li><strong>Tippe auf Entfernen</strong> (in manchen Versionen ist es das −-Zeichen an der Ecke des Symbols).</li>
<li><strong>Bestätige.</strong> Die Verknüpfung verschwindet; Mi Video bleibt installiert.</li>
</ol>
<p>In manchen Versionen lässt es sich auch unter <em>Einstellungen → Apps</em> über das Drei-Punkte-Menü in der Verwaltung der Startbildschirm-Verknüpfungen abschalten. Die Menünamen hängen von deiner HyperOS- oder MIUI-Version ab.</p>`,
        },
        {
          h2: 'So wirst du es dauerhaft los: Mi Video deaktivieren',
          html: `<p>Entfernst du nur das Symbol, kann Mi Video es wieder anlegen. Damit es wirklich verschwindet, musst du dich um die App dahinter kümmern:</p>
<ul>
<li>Gehe zu <em>Einstellungen → Apps → Apps verwalten</em>, suche <strong>Mi Video</strong> und tippe auf <em>Deinstallieren</em> oder <em>Deaktivieren</em>, sofern die Option angezeigt wird. Bei vielen Modellen ist es eine System-App und die Schaltfläche fehlt.</li>
<li>Wenn das nicht geht, können fortgeschrittene Nutzer sie von einem Computer aus mit <strong>ADB</strong> deaktivieren. Das ist ein inoffizieller Weg: Mach das nur, wenn du weißt, was du tust, und nie mit Apps, die du nicht kennst.</li>
<li><strong>Ein großes HyperOS-Update kann sie zurückbringen</strong>, du musst die Schritte dann eventuell wiederholen.</li>
</ul>
<p>Ohne Mi Video kannst du deine Videos mit jedem anderen Player abspielen, zum Beispiel mit VLC.</p>`,
        },
        {
          h2: 'Wenn dich Reels und Shorts fesseln',
          html: `<p>YouShorts ist nur eine von mehreren Türen zu Kurzvideos. Wenn das eigentliche Problem <strong>Instagram Reels, YouTube Shorts oder der TikTok-Feed</strong> sind, reicht es nicht, ein Symbol zu entfernen: Diese Apps legen dir die Videos bei jedem Besuch wieder vor.</p>
<p><strong>Basta!</strong> ist eine kostenlose Android-App, auch für Xiaomi, Redmi und POCO, die Reels, Shorts und den TikTok-Feed schließt, sobald sie sich öffnen, während der Rest jeder App (Nachrichten, Suche, normale Videos) weiterläuft. Basta! blockiert weder YouShorts noch Mi Video: Dafür folge den Schritten oben.</p>
<p>Aktiviere auf Xiaomi den <em>Autostart</em> von Basta! und stelle die Akkunutzung auf <em>Nicht eingeschränkt</em>, weil HyperOS Apps im Hintergrund beendet. Mehr dazu in <a href="/de/youtube-shorts-deaktivieren-android/">YouTube Shorts deaktivieren auf Android</a>.</p>`,
        },
      ],
      howto: {
        name: 'YouShorts von einem Xiaomi-Handy entfernen',
        anchor: 2,
        tool: null,
        steps: [
          { name: 'Symbol gedrückt halten', text: 'Halte das YouShorts-Symbol auf dem Startbildschirm gedrückt.' },
          { name: 'Auf Entfernen tippen', text: 'Tippe auf Entfernen oder auf das −-Zeichen an der Ecke des Symbols und bestätige.' },
          { name: 'Mi Video deaktivieren', text: 'Damit es nicht wiederkommt, gehe zu Einstellungen → Apps → Apps verwalten → Mi Video und deinstalliere oder deaktiviere die App, wenn dein Handy das erlaubt.' },
        ],
      },
      faq: [
        { q: 'Kommt YouShorts von YouTube?', a: '<p>Nein. Es ist eine Verknüpfung zu Mi Video, Xiaomis Video-App. Weder Google noch YouTube haben damit etwas zu tun.</p>' },
        { q: 'Ist YouShorts ein Virus?', a: '<p>Nein. Es kommt von Xiaomi, aus der Mi-Video-App, die ab Werk auf dem Handy ist. Nervig, aber keine Malware.</p>' },
        { q: 'Warum ist YouShorts wieder da?', a: '<p>HyperOS-Updates können Mi Video und seine Verknüpfungen wiederherstellen. Kommt es zurück, wiederhole die Schritte.</p>' },
        { q: 'Blockiert Basta! YouShorts?', a: '<p>Nein. Basta! schließt Instagram Reels, YouTube Shorts und den TikTok-Feed (mit Pro auch Facebook Reels). Für YouShorts entferne das Symbol oder deaktiviere Mi Video.</p>' },
      ],
      sources: [
        { name: 'AndroidInsider – Was YouShorts auf Xiaomi ist und wie man es entfernt (auf Russisch)', url: 'https://androidinsider.ru/polezno-znat/chto-za-prilozhenie-youshorts-poyavilos-na-xiaomi-i-kak-ego-udalit.html' },
      ],
    },

    accessibility: {
      slug: 'bedienungshilfen-berechtigung',
      navTitle: 'Warum Basta! die Bedienungshilfen-Berechtigung braucht',
      cardText: 'Was diese Berechtigung sehen kann und was nicht, wie du sie einschaltest und wie du die App prüfst, ohne uns glauben zu müssen.',
      title: 'Warum Basta! die Bedienungshilfen-Berechtigung braucht',
      description:
        'Was die Bedienungshilfen-Berechtigung von Android sehen kann, was Basta! damit liest und was nie, wie du sie sicher einschaltest und wieder ausschaltest.',
      h1: 'Warum Basta! nach der Bedienungshilfen-Berechtigung fragt',
      readTime: '5 Min. Lesezeit',
      about: 'Android-Bedienungshilfen-Dienst',
      answer:
        'Basta! braucht die <strong>Bedienungshilfen-Berechtigung</strong> von Android, weil eine App nur so erkennen kann, welcher Bildschirm einer anderen App gerade offen ist – und damit den Reels-Player von deinen DMs oder deinem Feed unterscheiden kann. Die App nutzt sie für genau eine Aufgabe: <strong>den Kurzvideo-Bildschirm erkennen und auf Zurück tippen</strong>. Sie liest nie deine Nachrichten, Passwörter oder Fotos, die Erkennung läuft komplett auf deinem Handy, und online geht die App nur, um einen Pro-Kauf abzuwickeln. Du schaltest sie unter <em>Einstellungen → Bedienungshilfen → Installierte Apps → Basta!</em> ein und kannst sie dort jederzeit wieder ausschalten.',
      ctaAfter: 2,
      sections: [
        {
          h2: 'Was die Bedienungshilfen-Berechtigung ist und warum Android dich warnt',
          html: `<p>Der Bedienungshilfen-Dienst ist die Schnittstelle, die Android für Screenreader und andere Hilfstechnologien geschaffen hat. Damit bekommt eine App Ereignisse darüber, was auf dem Bildschirm erscheint (welches Fenster sich geöffnet hat, welche Elemente es enthält), und kann für dich Systemaktionen ausführen, zum Beispiel auf Zurück tippen.</p>
<p>Genau diese beiden Fähigkeiten braucht man, um Reels zu schließen: merken, dass sich der Player geöffnet hat, und ihn wieder verlassen. Sie sind aber auch mächtig. Deshalb musst du den Dienst in Android von Hand einschalten, und Android zeigt dabei eine deutliche Warnung. Die ist berechtigt: Lies sie und entscheide danach, was die App tatsächlich tut.</p>
<p>Einen anderen Weg gibt es nicht. Android verrät einer App zwar, welche App im Vordergrund ist, aber nicht, ob du gerade eine Direktnachricht liest oder in der Reels-Schleife hängst – und genau dieser Unterschied ist der ganze Sinn von Basta!. Ohne sie sieht eine App nur, welche App geöffnet ist, nicht welcher Bildschirm – sie könnte also ganz Instagram begrenzen, aber Reels nicht von deinen Nachrichten unterscheiden.</p>`,
        },
        {
          h2: 'Was Basta! genau liest – und was nie',
          html: `<p>Solange der Dienst aktiv ist, schaut sich Basta! ein paar technische Details an. Nichts davon ist Inhalt:</p>
<ul>
<li><strong>Die Kennungen (resource ids)</strong> von Oberflächenelementen: technische Zeichenketten wie <code>clips_viewer_view_pager</code>, so heißt der Reels-Player bei Instagram.</li>
<li><strong>Den Namen des aktiven Bildschirms</strong> (zum Beispiel <code>InstagramMainActivity</code>), um Direktnachrichten vom Feed zu unterscheiden.</li>
<li><strong>Bei Facebook</strong> (Pro-Funktion), das diese Kennungen versteckt: ob das Bedienungshilfen-Label eines großen, sichtbaren Vollbild-Elements das Wort „reel“ enthält. Bei TikTok das Label der „Profil“-Schaltfläche, um dich dorthin zu bringen.</li>
</ul>
<p>Diese Werte werden im Moment im Speicher verglichen und dann verworfen. Basta! liest <strong>nicht</strong> den Text deiner Nachrichten, Beiträge oder Kommentare und auch nicht die Namen der Leute, mit denen du schreibst. Die App macht keine Bildschirmaufnahmen, öffnet keine Fotos und protokolliert nicht, was du tippst.</p>
<p>Nichts von dem, was du siehst, wird irgendwohin geschickt: kein Konto, keine Analyse-Tools, keine Werbung. Online geht die App nur, um einen Pro-Kauf über Google Play abzuwickeln, geprüft von RevenueCat mit einer anonymen, zufällig erzeugten Kennung. Details in der <a href="/privacy.html#de">Datenschutzerklärung</a>.</p>`,
        },
        {
          h2: 'So schaltest du sie ein',
          html: `<p>Die ersten Bildschirme von Basta! führen dich durch, aber hier ist der komplette Weg:</p>
<ol class="steps-list">
<li><strong>Installiere Basta!</strong> bei Google Play. Kostenlos und ohne Konto.</li>
<li><strong>Öffne die Dienst-Einstellungen.</strong> Die App bringt dich zu <em>Einstellungen → Bedienungshilfen → Installierte Apps → Basta!</em>.</li>
<li><strong>Einschalten und bestätigen.</strong> Android zeigt seine Warnung dazu, worauf der Dienst zugreifen kann. Lies sie und stimme zu.</li>
<li><strong>Entferne Akku-Einschränkungen.</strong> Stelle die Akkunutzung von Basta! auf <em>Nicht eingeschränkt</em>, damit Android die App im Hintergrund nicht beendet. Bei Xiaomi, Huawei und Oppo zusätzlich <em>Autostart</em> aktivieren.</li>
<li><strong>Teste es:</strong> Öffne Instagram und tippe auf Reels. In weniger als einer Sekunde bist du wieder im Feed.</li>
</ol>
<p>Falls Android den Dienst nach einem Update oder Absturz einmal ausschaltet, zeigt Basta! auf seinem Startbildschirm eine Warnung, damit du ihn wieder einschalten kannst.</p>`,
        },
        {
          h2: 'Selbst prüfen, ohne uns vertrauen zu müssen',
          html: `<p>Du musst dieser Seite nicht einfach glauben. Der Quellcode von Basta! ist <a href="https://github.com/jose99segura/ReelBlocker" rel="noopener">öffentlich auf GitHub</a>, und zwei Prüfungen gehen ganz ohne Programmierkenntnisse:</p>
<ul>
<li><strong>Öffne <code>HintConfig.kt</code></strong> und suche nach <code>DEFAULT_INSTAGRAM_REELS</code>, <code>DEFAULT_YOUTUBE_SHORTS</code>, <code>DEFAULT_TIKTOK_FEED</code> und <code>DEFAULT_FACEBOOK_REELS</code>. Das sind die wörtlichen Listen dessen, wonach die App auf dem Bildschirm sucht. Sonst nichts.</li>
<li><strong>Öffne <code>AndroidManifest.xml</code></strong> und lies die Berechtigungen: Bedienungshilfen-Dienst, Akku-Optimierung, Benachrichtigungen und Internet, das nur für Pro-Käufe genutzt wird.</li>
</ul>
<p>Auch Google prüft. Basta! ist bei Google Play als Bedienungshilfe-Tool angemeldet, und Apps, die diese Berechtigung nutzen, müssen sie mit einer echten, für Nutzer sichtbaren Funktion begründen.</p>`,
        },
        {
          h2: 'So schaltest du sie wieder aus',
          html: `<p>Jederzeit unter <em>Einstellungen → Bedienungshilfen → Basta!</em>: ausschalten, fertig. Es gibt kein Konto zu kündigen und keine Daten auf einem Server zu löschen, denn nichts über deine Nutzung hat je das Handy verlassen. Wenn du die App deinstallierst, ist alles weg, was sie gespeichert hat.</p>
<p>Die einzige Folge spielt sich in Basta! ab: Schaltest du den Schutz aus, reißt deine Serie, und dein Maskottchen wird wieder zum Ei. Das ist Absicht. Eine Bremse wirkt nur, wenn es dich etwas kostet, sie zu lösen.</p>`,
        },
      ],
      howto: {
        name: 'Den Bedienungshilfen-Dienst von Basta! auf Android einschalten',
        anchor: 3,
        steps: [
          { name: 'Basta! installieren', text: 'Installiere Basta! kostenlos bei Google Play. Ein Konto ist nicht nötig.' },
          { name: 'Bedienungshilfen öffnen', text: 'Gehe zu Einstellungen → Bedienungshilfen → Installierte Apps → Basta!.' },
          { name: 'Einschalten und bestätigen', text: 'Schalte den Dienst ein und bestätige die Warnung von Android.' },
          { name: 'Akkunutzung auf „Nicht eingeschränkt“ stellen', text: 'Damit Android Basta! im Hintergrund nicht beendet; bei Xiaomi, Huawei und Oppo zusätzlich Autostart aktivieren.' },
          { name: 'Testen', text: 'Öffne Instagram und tippe auf Reels. Basta! bringt dich in weniger als einer Sekunde zurück in den Feed.' },
        ],
      },
      faq: [
        { q: 'Kann die Bedienungshilfen-Berechtigung meine Passwörter lesen?', a: '<p>Die Schnittstelle erlaubt einer App tatsächlich, den Inhalt von Textfeldern zu empfangen – deshalb ist die Warnung von Android so ernst. Basta! nutzt das nicht: Die App liest nur Oberflächen-Kennungen, Bildschirmnamen und bei Facebook und TikTok die oben beschriebenen Labels, nie Textfelder. Sie hat weder Konto noch Analyse-Tools, an die sie etwas senden könnte, und der Code ist öffentlich, damit du es prüfen kannst.</p>' },
        { q: 'Lassen sich Reels ohne diese Berechtigung blockieren?', a: '<p>Nicht so genau. Digital Wellbeing von Android kann deine gesamte Instagram-Zeit ohne besondere Berechtigung begrenzen, zählt aber die ganze App und unterscheidet Reels nicht von deinen Nachrichten.</p>' },
        { q: 'Prüft Google Apps, die sie nutzen?', a: '<p>Ja. Google Play verlangt eine konkrete Begründung für die Nutzung des Bedienungshilfen-Dienstes und prüft, ob die angegebene Funktion echt und für Nutzer sichtbar ist. Die von Basta! steht auf dieser Seite: den Kurzvideo-Bildschirm erkennen und auf Zurück tippen.</p>' },
        { q: 'Nutzt Basta! das Internet?', a: '<p>Nur für Pro. Das Blockieren funktioniert offline. Wenn du Pro kaufst, wickelt Google Play die Zahlung ab und RevenueCat bestätigt sie mit einer anonymen, zufällig erzeugten Kennung. Name, E-Mail oder Nutzungsdaten werden nicht gesendet.</p>' },
      ],
      sources: [
        { name: 'Android-Hilfe zu Bedienungshilfen – Bedienungshilfen aktivieren', url: 'https://support.google.com/accessibility/android/answer/6006564?hl=de' },
        { name: 'Quellcode von Basta! auf GitHub', url: 'https://github.com/jose99segura/ReelBlocker' },
      ],
    },
  },

  // Privacy policy section for /privacy.html (one section per language on that page).
  policy: {
    h1: 'Datenschutzerklärung',
    updated: 'Zuletzt aktualisiert: 2. Dezember 2026',
    html: `<h3>In einem Satz</h3>
<p>Basta! erkennt Reels und Shorts <strong>vollständig auf deinem Gerät</strong>: Es gibt keine Nutzerkonten, keine Analyse-Tools, keine Werbung, und was du in anderen Apps siehst oder tust, wird nirgendwohin übertragen.</p>
<h3>Was die App tut</h3>
<p>Basta! erkennt, wenn du Instagram Reels, YouTube Shorts, den TikTok-Feed oder Facebook Reels öffnest, und löst die System-Aktion „Zurück“ aus (bei TikTok öffnet es dein Profil), um dich dort herauszuholen. Dafür wird der Bedienungshilfen-Dienst (Accessibility Service) von Android genutzt – die einzige Android-Schnittstelle, die verrät, welcher Bildschirm einer anderen App sichtbar ist.</p>
<h3>Was gelesen wird</h3>
<p>Solange der Dienst aktiv ist, liefert Android Bedienungshilfe-Ereignisse von Instagram, YouTube (einschließlich ReVanced-/Vanced-Versionen), TikTok und Facebook. Bei jedem Ereignis</p>
<ul>
<li>liest die App die <em>Resource-IDs</em> sichtbarer Oberflächenelemente (Zeichenketten wie <code>clips_viewer_view_pager</code>), um den Reels- oder Shorts-Player zu erkennen;</li>
<li>prüft sie bei Facebook, das diese IDs verbirgt, ob die Bedienungshilfe-Beschriftung eines sichtbaren Vollbild-Elements das Wort „reel“ enthält; bei TikTok sucht sie die Beschriftung des „Profil“-Buttons, um dich dorthin zu bringen;</li>
<li>prüft sie den Namen des aktiven Bildschirms (zum Beispiel <code>InstagramMainActivity</code>), um Bereiche wie Direktnachrichten vom Feed zu unterscheiden.</li>
</ul>
<p>Diese Werte werden im selben Moment im Arbeitsspeicher verglichen und verworfen. Die App speichert, protokolliert oder überträgt <strong>keine</strong> Nachrichteninhalte, Beitragstexte, Namen, Bilder oder sonstigen personenbezogenen Daten aus diesen Apps.</p>
<h3>Was auf deinem Gerät gespeichert wird</h3>
<ul>
<li>Tägliche Anzahl blockierter Reels/Shorts (nur Zahlen), deine Serie, deine Maskottchen-Sammlung und deine Einstellungen.</li>
<li>Ob du Pro hast und gegebenenfalls das Kaufdatum (für das Founder-Abzeichen).</li>
</ul>
<p>Diese Daten bleiben auf dem Handy. Wenn du die Android-Sicherung aktiviert hast, sind sie in der Sicherung deines eigenen Google-Kontos enthalten, damit dein Fortschritt einen Handywechsel übersteht. Beim Deinstallieren der App werden sie gelöscht.</p>
<h3>Netzwerknutzung</h3>
<p>Das Blockieren funktioniert offline. Die App verbindet sich nur für Käufe mit dem Internet: Pro wird über <strong>Google Play Billing</strong> verkauft, und <strong>RevenueCat</strong> (ein Dienst zur Kaufprüfung) erhält den Kaufbeleg und eine anonyme, zufällig erzeugte App-Nutzer-ID, um zu bestätigen, dass Pro aktiv ist. Es werden weder Name noch E-Mail-Adresse noch Nutzungsdaten gesendet. Siehe die <a href="https://www.revenuecat.com/privacy" rel="noopener">Datenschutzerklärung von RevenueCat</a> und die <a href="https://policies.google.com/privacy" rel="noopener">von Google</a>.</p>
<h3>Berechtigungen</h3>
<ul>
<li><code>BIND_ACCESSIBILITY_SERVICE</code> – um die Kurzvideo-Bildschirme zu erkennen. Du aktivierst sie selbst unter Einstellungen → Bedienungshilfen.</li>
<li><code>REQUEST_IGNORE_BATTERY_OPTIMIZATIONS</code> – optional, damit Android den Dienst im Hintergrund nicht beendet.</li>
<li><code>INTERNET</code> – nur für Pro-Käufe, wie oben beschrieben.</li>
<li><code>POST_NOTIFICATIONS</code> – um dich zu warnen, wenn der Schutz nicht mehr funktioniert (zum Beispiel, wenn der Dienst ausgeschaltet wurde).</li>
<li>Gezielte Paketabfragen für Instagram, YouTube, TikTok und Facebook – um für jede installierte App einen Schalter anzuzeigen. <code>QUERY_ALL_PACKAGES</code> wird nicht angefordert.</li>
</ul>
<h3>Diese Website</h3>
<p>bastareels.com setzt keine Cookies. Die Seite kann <strong>Umami</strong> verwenden, ein selbst gehostetes, cookieloses Analyse-Tool, um Seitenaufrufe und Klicks auf den Google-Play-Button zu zählen. Umami speichert keine IP-Adressen und erstellt kein Profil von dir; Besuche werden mit einem täglich wechselnden anonymen Hash gezählt. Wie jeder Webserver speichert auch unserer technische Zugriffsprotokolle (IP-Adresse, Datum, aufgerufene Seite, Browser) für Sicherheit und Fehlersuche; sie werden automatisch rotiert und innerhalb von 30 Tagen gelöscht. Die Website läuft auf unserem eigenen Server bei OVH.</p>
<h3>Verantwortlicher und deine Rechte</h3>
<p>Verantwortlich ist Jose Segura, ein unabhängiger Entwickler in Spanien (Kontakt: <a href="mailto:senaprojectai@gmail.com">senaprojectai@gmail.com</a>). Die App verarbeitet kaum personenbezogene Daten: Der Kaufbeleg und die anonyme ID werden verarbeitet, um dir das gekaufte Pro bereitzustellen (Vertragserfüllung), die Protokolle der Website auf Grundlage des berechtigten Interesses, die Seite sicher zu halten. RevenueCat und Google können Kaufdaten mit eigenen Garantien (etwa Standardvertragsklauseln) außerhalb der EU verarbeiten. Du kannst per E-Mail Auskunft, Berichtigung oder Löschung aller Daten verlangen, die wir über dich haben, und hast das Recht, dich bei der spanischen Datenschutzbehörde (AEPD, <a href="https://www.aepd.es" rel="noopener">www.aepd.es</a>) oder deiner örtlichen Aufsichtsbehörde zu beschweren.</p>
<h3>Kinder</h3>
<p>Die App richtet sich nicht an Kinder unter 13 Jahren und erhebt keine sensiblen Daten.</p>
<h3>Änderungen und Kontakt</h3>
<p>Änderungen werden unter dieser Adresse mit neuem Datum veröffentlicht. Fragen: <a href="mailto:senaprojectai@gmail.com">senaprojectai@gmail.com</a>. Quellcode: <a href="https://github.com/jose99segura/ReelBlocker" rel="noopener">github.com/jose99segura/ReelBlocker</a>.</p>`,
  },

  about: {
    slug: 'ueber-basta',
    title: 'Über Basta! und den Entwickler',
    description: 'Basta! stammt von Jose Segura, einem unabhängigen Android-Entwickler aus Spanien. Warum es die App gibt, wie sie finanziert wird und wie du ihn erreichst.',
    h1: 'Von einer Person gemacht, in Spanien',
    html: `<p>Hallo, ich bin <strong>Jose Segura</strong>, ein unabhängiger Android-Entwickler aus Spanien, und Basta! ist meine App. Dahinter steht keine Firma, keine Investoren und kein Growth-Team: eine Person, die gestaltet, programmiert, auf echten Handys testet und jede E-Mail beantwortet.</p>
<p>Ich habe Basta! 2026 aus einem einfachen Grund gebaut. Instagram oder YouTube zu löschen war unrealistisch: Ich brauchte die Nachrichten, die Tutorials und die Menschen dort. Was ich nicht brauchte, war der Teil, der darauf ausgelegt ist, dass ich nie aufhöre zu scrollen. Android hatte Timer und Erinnerungen, aber nichts, das einfach Reels schließt und den Rest in Ruhe lässt. Also habe ich es gebaut.</p>
<h2>Wie ich entscheide, was Basta! macht</h2>
<ul>
<li><strong>Der Kern kommt nie hinter eine Bezahlschranke.</strong> Reels, Shorts und TikTok blockieren ist kostenlos, ohne Werbung, und das bleibt so.</li>
<li><strong>Kein Konto, kein Tracking.</strong> Wenn eine Funktion deine Daten auf einem Server bräuchte, wird sie nicht gebaut.</li>
<li><strong>Ehrlich bei den Grenzen.</strong> Android erlaubt keiner App, den Reels-Button auszublenden, deshalb blitzt Reels kurz auf, bevor Basta! es schließt. Wenn Instagram etwas ändert, kann die Erkennung ausfallen, bis ein Update kommt.</li>
</ul>
<h2>Wie es finanziert wird</h2>
<p>Durch Pro. Bis zum 14. Januar 2027 ist Pro eine einmalige Founder Edition für 5,99 €; ab dem 15. Januar 2027 kostet es 19,99 €/Jahr oder 2,99 €/Monat (nur noch im Abo, ohne Einmalkauf). Mit dem Geld halte ich die Erkennung am Laufen, wenn sich Instagram, YouTube und TikTok ändern, und entwickle neue Maskottchen-Arten.</p>
<h2>Kontakt</h2>
<p>Fehler, Ideen, Presse: <a href="mailto:senaprojectai@gmail.com">senaprojectai@gmail.com</a>. Der Quellcode ist öffentlich auf <a href="https://github.com/jose99segura/ReelBlocker" rel="noopener">GitHub</a>.</p>`,
    factsTitle: 'Basta! in Zahlen',
    facts: [
      ['Erste Version', '2026'],
      ['Downloads', 'über 1.000 bei Google Play'],
      ['Bewertung', '4,7 / 5 (18 Bewertungen)'],
      ['Sprachen', 'Englisch, Spanisch, Französisch, Deutsch, Italienisch, Portugiesisch'],
      ['Plattform', 'Android 7.0 oder neuer'],
      ['Paket', '<code>app.reelblocker</code>'],
    ],
  },
};
