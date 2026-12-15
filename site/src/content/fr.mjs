// French content. Same shape as en.mjs (the generator depends on it).
// Strings may contain inline HTML where noted by usage (`<strong>`, `<a>`, `<em>`).
export default {
  lang: 'fr',
  locale: 'fr_FR',
  name: 'Français',

  ui: {
    skip: 'Aller au contenu',
    home: 'accueil',
    menu: 'Menu principal',
    nav: { how: 'Comment ça marche', pricing: 'Tarifs', guides: 'Guides', faq: 'FAQ' },
    langLabel: 'Changer de langue',
    playTop: 'DISPONIBLE SUR',
    iosNote: 'Sur iPhone ? Basta! n’existe que sur Android pour l’instant.',
    footerTagline: 'Ferme les Reels, les Shorts et TikTok tout seul. Tu gardes le reste de tes applis.',
    guidesTitle: 'Guides',
    about: 'À propos du développeur',
    privacy: 'Politique de confidentialité',
    source: 'Code source',
    contact: 'Contact',
    madeIn: 'Fait en Espagne par un développeur indépendant',
    ogAlt: 'Basta! – l’appli Android qui ferme les Reels et les Shorts à ta place',
    by: 'Par',
    updated: 'Mis à jour le',
    updatedDate: '2 décembre 2026',
    shortAnswer: 'En bref',
    tocTitle: 'Sur cette page',
    faqTitle: 'Questions fréquentes',
    sourcesTitle: 'Sources',
    moreGuides: 'Autres guides',
    ctaBoxTitle: 'Tu veux que ça se fasse tout seul ?',
    ctaBoxText: 'Basta! ferme le fil de vidéos courtes dès qu’il s’ouvre. Gratuit, sans compte.',
    founderHero: 'Offre Founder : Pro pour 5,99 € une seule fois, à toi pour toujours. Jusqu’au 14 janvier 2027.',
    currencyNote: 'Prix en euros ; Google Play affiche le prix dans ta monnaie locale.',
    disclaimer: 'Basta! n’est pas affiliée à Meta, Google ni ByteDance. Instagram, YouTube, TikTok, Google Play et leurs logos sont des marques de leurs propriétaires respectifs.',
    accessLink: 'Pourquoi Basta! a besoin de l’autorisation d’accessibilité →',
    guidesCrumb: 'Guides',
    iosTitle: 'Tu as un iPhone ?',
    iosText: 'Basta! n’existe que sur Android : iOS ne permet pas ce genre de détection d’écran. Sur iPhone, l’option intégrée la plus proche est Temps d’écran → Limites d’apps. Tu as aussi un téléphone Android ? Ouvre bastareels.com dessus.',
    notFound: 'Cette page n’existe pas. Choisis ta langue :',
  },

  home: {
    title: 'Basta! – Désactiver les Reels Instagram et Shorts (Android)',
    description:
      'Appli Android gratuite qui ferme les Reels Instagram, les Shorts YouTube et le fil TikTok dès leur ouverture. Tu gardes tes messages. Sans compte, sans pub.',
    hero: {
      eyebrow: 'Pour Android · Gratuit',
      h1: 'Ouvre Instagram. <span class="hl">Les Reels se ferment tout seuls.</span>',
      sub: 'Basta! repère quand tu atterris dans les Reels, les Shorts ou le fil TikTok, et t’en fait sortir aussitôt. Tes messages, ton fil et la recherche continuent de marcher. Seul le scroll sans fin disparaît.',
      rating: '4,7★ sur 18 avis Google Play · plus de 1 000 téléchargements',
      chips: ['Gratuit pour toujours', 'Sans pub', 'Sans compte', 'Sans mot de passe Instagram'],
      demo: {
        aria: 'Animation : quelqu’un ouvre les Reels dans Instagram et Basta! le renvoie au fil en moins d’une seconde.',
        toast: 'Basta!',
        caption: 'Concrètement : tu touches Reels, et moins d’une seconde plus tard tu es de retour sur ton fil.',
      },
    },
    answer: {
      h2: 'Basta!, c’est quoi ?',
      text: '<strong>Basta! est une appli Android gratuite qui quitte automatiquement les Reels Instagram, les Shorts YouTube et le fil TikTok dès que tu les ouvres</strong>, sans bloquer le reste de ces applis. Elle utilise le service d’accessibilité d’Android pour reconnaître l’écran des vidéos courtes et appuyer sur Retour à ta place, entièrement sur ton téléphone. Elle a été conçue comme un outil d’assistance pour les personnes avec un TDAH, de l’anxiété ou du mal à s’arrêter une fois le scroll lancé. Elle est développée par Jose Segura, développeur indépendant en Espagne.',
    },
    problem: {
      h2: 'Les vidéos courtes sont faites pour que tu n’arrives jamais au bout',
      text: 'Chaque clip dure quelques secondes, le suivant est déjà en train de charger, et la page n’a pas de fin. C’est voulu. Face à ça, la volonté ne pèse pas lourd ; un frein qui agit tout seul, si.',
      stats: [
        {
          value: '200 milliards',
          label: 'de vues de YouTube Shorts <strong>par jour</strong>, en moyenne.',
          source: 'Neal Mohan, PDG de YouTube, Cannes Lions 2025',
          url: 'https://blog.youtube/news-and-events/neal-mohan-cannes-2025/',
        },
        {
          value: '2 h 21 min',
          label: 'par jour passées en moyenne sur les réseaux sociaux par un internaute.',
          source: 'DataReportal, Digital 2025',
          url: 'https://datareportal.com/reports/digital-2025-global-overview-report',
        },
        {
          value: '71 études',
          label: 'analysées : une consommation plus forte de vidéos courtes est associée à <strong>une moins bonne attention et un moindre contrôle de soi</strong> (une corrélation, pas une preuve de cause).',
          source: 'Nguyen et al., Psychological Bulletin, 2025',
          url: 'https://doi.org/10.1037/bul0000498',
        },
      ],
    },
    steps: {
      h2: 'Comment ça marche, en trois étapes',
      items: [
        { t: 'Installe Basta!', d: 'Gratuit sur Google Play. Pas d’inscription, pas d’e-mail, rien à configurer avant.' },
        { t: 'Active le service', d: 'L’appli t’emmène dans <em>Paramètres → Accessibilité → Basta!</em> puis dans le réglage de batterie pour qu’Android ne la coupe pas. Deux appuis, expliqués à l’écran.' },
        { t: 'Utilise tes applis comme d’habitude', d: 'Ouvre Instagram, YouTube ou TikTok. Dès que les Reels, les Shorts ou le fil Pour toi apparaissent, Basta! appuie sur Retour pour toi, en moins d’une seconde.' },
      ],
    },
    mascot: {
      h2: 'Chaque jour sans Reels, ta mascotte grandit',
      text: 'Bloquer, tout seul, ça ressemble à une punition. Alors Basta! te donne quelque chose en retour : une série quotidienne et un compagnon qui sort de son œuf et grandit tant que ta protection reste active. Au 21e jour, quand une nouvelle habitude commence en général à s’installer, ta mascotte rejoint ta collection et un nouvel œuf d’une autre espèce apparaît.',
      stages: ['Œuf', 'Fêlé', 'Petit', 'Adulte'],
      days: ['Jour 0', 'Jour 3', 'Jour 8', 'Jour 21'],
      stageAlt: ['Œuf de dragon, jour 0', 'Œuf de dragon fêlé, jour 3', 'Bébé dragon, jour 8', 'Dragon adulte, jour 21'],
      speciesTitle: 'Collectionne les cinq espèces',
      speciesNames: ['Classique', 'Dragon', 'Tortue', 'Loup', 'Hibou'],
      note: 'Classique et Dragon sont gratuites. Tortue, Loup, Hibou et toutes les espèces ajoutées dans les futures mises à jour sont incluses dans Pro.',
    },
    who: {
      h2: 'Pour qui est Basta!',
      intro: 'Basta! est déclarée sur Google Play comme outil d’accessibilité : elle existe pour aider les personnes qui ont vraiment du mal à arrêter de scroller les vidéos courtes.',
      items: [
        { t: 'Les personnes avec un TDAH', d: 'Des clips de quelques secondes, toujours nouveaux, sans fin : c’est le format le plus difficile à lâcher. Basta! retire la décision au moment précis où elle est la plus dure à prendre.' },
        { t: 'Anxiété et scroll tard le soir', d: 'Si le scroll te sert à décrocher et que tu te retrouves dans une boucle de Shorts à 2 h du matin, un frein automatique marche même quand tu es trop fatigué pour freiner toi-même.' },
        { t: 'Tous ceux qui veulent l’appli, pas le fil', d: 'Tu as besoin d’Instagram pour tes messages, ou de YouTube pour les tutos. Les supprimer, ce n’est pas réaliste. Enlever la partie qui te piège, si.' },
      ],
    },
    privacy: {
      h2: 'Privée par conception, pas par promesse',
      text: 'Une permission d’accessibilité, ce n’est pas rien. Basta! est donc conçue pour avoir besoin de ta confiance le moins possible.',
      items: [
        { t: 'Sans compte', d: 'Pas d’inscription, pas d’e-mail, pas de profil. Tu ouvres l’appli et ça marche.' },
        { t: 'Sans mot de passe Instagram', d: 'Basta! fonctionne dans les vraies applis que tu utilises déjà. Tu ne te connectes jamais à quoi que ce soit à travers elle.' },
        { t: 'Rien ne quitte ton téléphone', d: 'La détection se fait sur l’appareil. Elle ne lit jamais tes messages, tes publications ou tes photos, et l’appli n’a ni statistiques d’usage ni pub.' },
      ],
      footnote: 'La seule fois où l’appli se connecte à internet, c’est pour traiter un achat Pro via Google Play (validé par RevenueCat). Le code est public sur <a href="https://github.com/jose99segura/ReelBlocker" rel="noopener">GitHub</a>. Tous les détails dans la <a href="/privacy.html#fr">politique de confidentialité</a>.',
    },
    pricing: {
      h2: 'L’essentiel est gratuit. Pro si tu veux aller plus loin.',
      intro: 'Bloquer les Reels, les Shorts et TikTok est gratuit, sans limite de temps et sans pub, et ça le restera. Pro ajoute des options pour ceux qui veulent aller plus loin.',
      free: {
        title: 'Gratuit',
        price: '0 €',
        sub: 'pour toujours',
        items: [
          'Sortie automatique des Reels Instagram, des Shorts YouTube et du fil TikTok',
          'Compatible avec ReVanced, ReVanced Extended et Vanced',
          'Série quotidienne et mascotte qui évolue',
          'Deux espèces à collectionner : Classique et Dragon',
          'Blocages du jour, graphique sur 7 jours et ton record',
          'Sauvegarde sur ton compte Google',
        ],
      },
      pro: {
        badge: 'Édition Founder',
        title: 'Pro',
        price: '5,99 € une fois',
        sub: 'jusqu’au 14 janv. 2027 – Pro à vie',
        items: [
          'Bloque aussi les Reels Facebook',
          'Trois espèces de plus, et toutes les futures',
          'Courtes pauses quotidiennes sans perdre ta série',
          'Autoriser les Reels que tes amis t’envoient en message',
          'En option : bloquer les Stories, ou une appli entière',
          'Statistiques avancées et widget sur l’écran d’accueil',
        ],
      },
      founder:
        '<strong>Une date limite honnête.</strong> Jusqu’au 14 janvier 2027, Pro coûte 5,99 € une seule fois et tu le gardes à vie en tant que Founder. À partir du 15 janvier 2027, le prix passe à 19,99 €/an ou 2,99 €/mois (uniquement en abonnement, plus d’achat unique). Les Founders ne paient plus jamais. Ce jour-là, une grande nouvelle version arrive avec de nouvelles créatures et des fonctions sociales pour combattre la dopamine.',
    },
    compare: {
      h2: 'Pourquoi ça marche dans les vraies applis',
      intro: 'Beaucoup d’applis « réseaux sociaux sans Reels » ouvrent les versions web d’Instagram ou de YouTube dans leur propre navigateur. Ça peut marcher, mais ça a un prix. Basta! prend l’autre chemin.',
      cols: ['', 'Basta!', 'Applis basées sur un navigateur'],
      rows: [
        ['Utilise les vraies applis Instagram, YouTube et TikTok', '✓ Oui', 'Non, une version web dans leur appli'],
        ['Demande ton mot de passe Instagram', '✓ Jamais', 'En général, pour te reconnecter'],
        ['Notifications, messages, envoi de photos', '✓ Comme d’habitude', 'Souvent limités'],
        ['Compte obligatoire', '✓ Aucun', 'Souvent'],
        ['Prix du blocage de base', '✓ Gratuit', 'Souvent un abonnement'],
      ],
      note: 'Il s’agit d’une comparaison générale entre deux approches, pas d’un avis sur une appli en particulier. Chacune a sa place : les applis basées sur un navigateur marchent aussi sur iPhone, Basta! non.',
    },
    faq: {
      h2: 'Questions fréquentes',
      items: [
        { q: 'Basta! bloque-t-elle complètement Instagram ou YouTube ?', a: '<p>Non. Seule la partie vidéos courtes se ferme : les Reels Instagram, les Shorts YouTube et le fil Pour toi de TikTok. Les messages, ton fil, la recherche, les Stories et les vidéos YouTube classiques continuent de marcher. Si tu veux couper une appli entièrement, Pro propose en option un interrupteur « bloquer toute l’appli » pour chaque appli.</p>' },
        { q: 'Pourquoi a-t-elle besoin de la permission d’accessibilité ?', a: '<p>C’est la seule fonction d’Android qui permet à une appli de savoir quel écran d’une autre appli est ouvert. Sans elle, Basta! ne pourrait pas distinguer le lecteur de Reels de ton fil normal. Elle l’utilise pour une seule chose : reconnaître l’écran des vidéos courtes et appuyer sur Retour.</p>' },
        { q: 'Basta! peut-elle lire mes messages ?', a: '<p>Non. Elle cherche le nom technique du lecteur de vidéos courtes (par exemple <code>clips_viewer_view_pager</code> sur Instagram), le compare en mémoire puis l’oublie. Elle n’enregistre ni n’envoie le contenu des messages, les publications, les photos ou les noms. L’appli n’a aucune statistique d’usage.</p>' },
        { q: 'C’est vraiment gratuit ?', a: '<p>Oui. Le blocage des Reels, des Shorts et de TikTok, la série, la mascotte et deux espèces sont gratuits, sans limite de temps et sans pub. Pro est facultatif et ajoute les Reels Facebook, plus d’espèces, des pauses, les Reels reçus en message et plus encore.</p>' },
        { q: 'Que se passe-t-il le 15 janvier 2027 ?', a: '<p>Pro n’est plus vendu en Édition Founder à 5,99 € une fois : il passe à 19,99 €/an ou 2,99 €/mois (uniquement en abonnement, plus d’achat unique). Tous ceux qui l’ont acheté avant gardent Pro à vie. Les fonctions gratuites ne changent pas.</p>' },
        { q: 'Ça marche sur Samsung, Xiaomi, Huawei ou OnePlus ?', a: '<p>Oui, sur tout téléphone sous Android 7.0 ou plus récent. Certaines marques ferment les services en arrière-plan de façon agressive : autorise Basta! à tourner sans restriction de batterie et, sur Xiaomi, Huawei ou Oppo, active le <em>Démarrage automatique</em>. L’appli te guide pas à pas.</p>' },
        { q: 'Ça marche avec YouTube ReVanced ou Vanced ?', a: '<p>Oui. ReVanced, ReVanced Extended et Vanced sont reconnus comme YouTube, donc les Shorts y sont bloqués aussi.</p>' },
        { q: 'Je peux quand même regarder un Reel qu’un ami m’envoie ?', a: '<p>Avec Pro, tu peux autoriser les Reels ouverts depuis les messages privés : le Reel de ton ami se lance, et le fil sans fin reste fermé.</p>' },
        { q: 'Existe-t-il une version iPhone ?', a: '<p>Non. Basta! repose sur une fonction d’Android qu’iOS ne propose pas, elle n’existe donc que sur Android.</p>' },
        { q: 'Et si Instagram ou YouTube changent leur appli ?', a: '<p>La détection est mise à jour avec les nouvelles versions de l’appli quand une interface change. Si quelque chose passe entre les mailles, écris à <a href="mailto:senaprojectai@gmail.com">senaprojectai@gmail.com</a> ; les correctifs arrivent avec les mises à jour de l’appli.</p>' },
      ],
    },
    final: {
      h2: 'Reprends tes soirées',
      text: 'Installe Basta!, active-la une fois, et la prochaine fois que ton pouce file vers les Reels, il n’ira pas bien loin.',
    },
  },

  guides: {
    instagram: {
      slug: 'desactiver-reels-instagram-android',
      navTitle: 'Comment désactiver les Reels Instagram sur Android',
      cardText: 'Instagram n’a aucun réglage pour ça. Voici ce qui marche vraiment, en gardant tes messages.',
      title: 'Désactiver les Reels Instagram sur Android (guide 2026)',
      description:
        'Instagram n’a aucun réglage pour désactiver les Reels. Les méthodes qui marchent sur Android en 2026, et comment bloquer les Reels en gardant tes messages.',
      h1: 'Comment désactiver les Reels Instagram sur Android',
      readTime: '6 min de lecture',
      about: 'Reels Instagram',
      answer:
        'Instagram <strong>ne propose aucun réglage pour désactiver les Reels</strong>, ni sur Android ni ailleurs. La méthode fiable sur Android, c’est une appli qui détecte l’écran des Reels et le quitte automatiquement : installe <strong>Basta!</strong> (gratuite), active-la dans <em>Paramètres → Accessibilité</em>, et à chaque fois que les Reels s’ouvrent, tu es renvoyé sur ton fil en moins d’une seconde, pendant que les messages, les Stories et la recherche continuent de marcher.',
      ctaAfter: 1,
      sections: [
        {
          h2: 'Peut-on désactiver les Reels dans les paramètres d’Instagram ?',
          html: `<p>Non. En décembre 2026, Instagram ne propose aucune option pour masquer l’onglet Reels ni pour empêcher les Reels d’apparaître dans ton fil. Les réglages qui ont l’air de s’en approcher font autre chose :</p>
<ul>
<li><strong>« Pas intéressé »</strong> sur un Reel change seulement les Reels qu’on te montre, pas le fait que tu en voies.</li>
<li><strong>La limite quotidienne</strong> (<em>Paramètres → Gestion du temps</em>) affiche un rappel au bout d’un certain temps. Tu peux le fermer d’un appui, et il compte tout Instagram, pas seulement les Reels.</li>
<li><strong>Le contrôle du contenu sensible</strong> filtre des sujets. Les Reels, eux, restent.</li>
</ul>
<p>Donc si tu veux te débarrasser des Reels tout en gardant Instagram utilisable, la solution doit venir de l’extérieur de l’appli.</p>`,
        },
        {
          h2: 'Bloquer les Reels automatiquement avec Basta! (recommandé)',
          html: `<p>Basta! surveille une seule chose : le lecteur de Reels. Quand il apparaît, elle appuie à ta place sur le bouton Retour d’Android. Tout le reste d’Instagram reste exactement comme avant.</p>
<ol class="steps-list">
<li><strong>Installe Basta!</strong> depuis Google Play. Elle est gratuite et ne demande aucun compte.</li>
<li><strong>Active le service.</strong> L’appli ouvre <em>Paramètres → Accessibilité → Applications installées → Basta!</em>. Active-le et confirme.</li>
<li><strong>Retire les restrictions de batterie.</strong> Autorise Basta! à tourner en arrière-plan sans optimisation, pour qu’Android ne l’arrête pas pendant la nuit. Sur Xiaomi, Huawei et Oppo, active aussi le <em>Démarrage automatique</em>.</li>
<li><strong>Vérifie l’interrupteur Instagram</strong> dans les réglages de Basta! (il est activé par défaut).</li>
<li><strong>Teste :</strong> ouvre Instagram et touche l’onglet Reels. Tu es de retour sur ton fil en moins d’une seconde.</li>
</ol>
<p>Elle attrape aussi les Reels ouverts depuis la grille Explorer ou depuis une publication de ton fil. Les Reels qu’un ami t’envoie en message peuvent être autorisés avec Pro, qui permet aussi de bloquer les Stories ou l’appli entière si tu veux un réglage plus strict.</p>`,
        },
        {
          h2: 'Les autres méthodes, et leurs limites',
          html: `<table class="mini"><thead><tr><th scope="col">Méthode</th><th scope="col">Supprime les Reels ?</th><th scope="col">Limite</th></tr></thead><tbody>
<tr><th scope="row">Instagram dans le navigateur (instagram.com)</th><td>En partie, les Reels y sont moins mis en avant</td><td>Lent, peut te déconnecter de temps en temps, messages moins pratiques et pas de vraies notifications</td></tr>
<tr><th scope="row">Extensions de navigateur qui masquent les Reels</th><td>Oui, mais seulement sur le site</td><td>Marchent dans Firefox ou Chrome sur ordinateur, pas dans l’appli Android</td></tr>
<tr><th scope="row">Installer une ancienne version d’Instagram (APK)</th><td>Pendant un temps</td><td>Source peu sûre, pas de mises à jour de sécurité, Instagram finit par imposer la mise à jour</td></tr>
<tr><th scope="row">Minuteur Bien-être numérique d’Android</th><td>Non</td><td>Limite tout Instagram, pas seulement les Reels</td></tr>
<tr><th scope="row">Supprimer Instagram</th><td>Oui</td><td>Tu perds aussi tes messages, tes amis et tes groupes</td></tr>
</tbody></table>
<p>Pour la plupart des gens, le choix est vite fait : garder la vraie appli et ne retirer que la partie conçue pour te faire scroller.</p>`,
        },
        {
          h2: 'Est-ce sûr de donner la permission d’accessibilité à une appli ?',
          html: `<p>La question est légitime. La permission d’accessibilité permet à une appli de voir ce qui s’affiche à l’écran, et c’est justement pour ça qu’Android te demande de l’activer à la main. Trois points à vérifier pour toute appli qui la demande :</p>
<ul>
<li><strong>A-t-elle besoin d’internet pour sa fonction principale ?</strong> Basta! détecte les Reels entièrement sur le téléphone ; elle ne se connecte que pour traiter un achat Pro.</li>
<li><strong>Te demande-t-elle de te connecter à Instagram ?</strong> Basta!, jamais.</li>
<li><strong>Le code est-il consultable ?</strong> Le code source de Basta! est <a href="https://github.com/jose99segura/ReelBlocker" rel="noopener">public sur GitHub</a>.</li>
</ul>
<p>Basta! est aussi officiellement déclarée auprès de Google Play comme outil d’accessibilité : son usage de la permission est donc examiné au regard de cet objectif.</p>`,
        },
        {
          h2: 'Si les Reels s’ouvrent encore',
          html: `<ul>
<li><strong>Le service s’est désactivé tout seul :</strong> Android coupe parfois les services d’accessibilité après une mise à jour ou un plantage. Réactive-le dans <em>Paramètres → Accessibilité</em> ; Basta! affiche un avertissement sur son écran d’accueil quand ça arrive.</li>
<li><strong>L’économiseur de batterie l’a fermée :</strong> règle l’utilisation de la batterie de Basta! sur <em>Non restreinte</em>, et active le Démarrage automatique sur Xiaomi/Huawei/Oppo.</li>
<li><strong>Instagram vient d’être mis à jour :</strong> une refonte peut changer l’écran des Reels. Mets Basta! à jour et, si le problème persiste, écris à <a href="mailto:senaprojectai@gmail.com">senaprojectai@gmail.com</a>.</li>
</ul>`,
        },
      ],
      howto: {
        name: 'Désactiver les Reels Instagram sur Android avec Basta!',
        anchor: 2,
        steps: [
          { name: 'Installer Basta!', text: 'Installe Basta! gratuitement depuis Google Play. Aucun compte n’est nécessaire.' },
          { name: 'Activer le service d’accessibilité', text: 'Ouvre Paramètres → Accessibilité → Applications installées → Basta! et active-le.' },
          { name: 'Retirer les restrictions de batterie', text: 'Règle l’utilisation de la batterie de Basta! sur Non restreinte ; sur Xiaomi, Huawei et Oppo, active aussi le Démarrage automatique.' },
          { name: 'Ouvrir Instagram', text: 'Touche l’onglet Reels. Basta! te renvoie sur ton fil en moins d’une seconde.' },
        ],
      },
      faq: [
        { q: 'Peut-on masquer l’onglet Reels dans Instagram ?', a: '<p>Non, Instagram ne permet ni de masquer ni de déplacer l’onglet Reels. Basta! ne peut pas masquer le bouton non plus (Android ne le permet pas sans root), mais elle ferme les Reels dès que tu appuies dessus.</p>' },
        { q: 'Est-ce que je recevrai toujours les Reels que mes amis m’envoient ?', a: '<p>Oui. Les messages fonctionnent normalement. Avec Basta! Pro, tu peux aussi choisir de laisser se lancer les Reels ouverts depuis un message.</p>' },
        { q: 'Bloquer les Reels bloque-t-il aussi les Stories ?', a: '<p>Non, les Stories continuent de marcher, sauf si tu choisis de les bloquer aussi (une option Pro).</p>' },
        { q: 'Ça marche sur iPhone ?', a: '<p>Non. Basta! n’existe que sur Android, car iOS ne permet pas ce type de détection d’écran.</p>' },
      ],
      sources: [
        { name: 'Pages d’aide Instagram – Gestion du temps', url: 'https://help.instagram.com/195902884574087' },
        { name: 'Aide Accessibilité Android – Activer les services d’accessibilité', url: 'https://support.google.com/accessibility/android/answer/6006564?hl=fr' },
      ],
    },

    youtube: {
      slug: 'desactiver-shorts-youtube-android',
      navTitle: 'Comment désactiver YouTube Shorts sur Android',
      cardText: 'L’astuce « Pas intéressé » ne dure que 30 jours. Une méthode définitive qui garde les vidéos normales.',
      title: 'Désactiver YouTube Shorts sur Android pour de bon (2026)',
      description:
        'La seule façon définitive de désactiver YouTube Shorts sur Android : gratuit, sans root, et tes vidéos normales restent. Et pourquoi « Pas intéressé » ne dure pas.',
      h1: 'Comment désactiver YouTube Shorts sur Android',
      readTime: '6 min de lecture',
      about: 'YouTube Shorts',
      answer:
        'YouTube <strong>n’a aucun réglage pour désactiver les Shorts définitivement</strong>. Toucher « Pas intéressé » sur la rangée de Shorts ne la masque qu’environ 30 jours, et le minuteur des Shorts peut être ignoré. Pour bloquer les Shorts pour de bon sur Android, installe <strong>Basta!</strong> (gratuite) : elle détecte le lecteur de Shorts et le quitte en moins d’une seconde, pendant que les vidéos classiques, la recherche et les abonnements continuent de marcher.',
      ctaAfter: 1,
      sections: [
        {
          h2: 'Ce que YouTube te laisse faire contre les Shorts',
          html: `<ul>
<li><strong>« Pas intéressé » / la croix ✕ sur la rangée de Shorts</strong> masque les Shorts de ton fil d’accueil pendant environ 30 jours. Ensuite ils reviennent, et l’onglet Shorts reste là.</li>
<li><strong>Le minuteur du fil Shorts</strong> (<em>Paramètres → Général</em>, déployé depuis fin 2025) te permet de fixer une limite quotidienne de scroll dans le fil Shorts. Une fois le temps écoulé, tu reçois un rappel que tu peux ignorer.</li>
<li><strong>Suspendre l’historique des vidéos regardées</strong> rend les recommandations moins personnalisées, ce qui peut réduire les Shorts sur l’accueil. Ça ne supprime pas l’onglet Shorts.</li>
</ul>
<p>Aucune de ces options n’est définitive, et aucune ne t’arrête une fois que tu es déjà dans le lecteur de Shorts.</p>`,
        },
        {
          h2: 'Bloquer les Shorts définitivement avec Basta!',
          html: `<ol class="steps-list">
<li><strong>Installe Basta!</strong> depuis Google Play. Gratuite, sans compte.</li>
<li><strong>Active le service</strong> dans <em>Paramètres → Accessibilité → Applications installées → Basta!</em>.</li>
<li><strong>Règle la batterie sur Non restreinte</strong> pour qu’Android ne l’arrête pas en arrière-plan (et active le Démarrage automatique sur Xiaomi, Huawei et Oppo).</li>
<li><strong>Ouvre YouTube et touche Shorts.</strong> Tu reviens là où tu étais en moins d’une seconde.</li>
</ol>
<p>Ça marche partout où le lecteur de Shorts s’ouvre : l’onglet Shorts, la rangée de l’accueil, la page d’une chaîne ou un lien. Les vidéos normales, y compris les vidéos verticales ouvertes comme une vidéo classique, ne sont pas concernées.</p>
<p>Basta! reconnaît aussi <strong>YouTube ReVanced, ReVanced Extended et Vanced</strong> comme YouTube : les Shorts restent bloqués si tu utilises l’une de ces versions.</p>`,
        },
        {
          h2: 'Les autres méthodes comparées',
          html: `<table class="mini"><thead><tr><th scope="col">Méthode</th><th scope="col">Définitif ?</th><th scope="col">Limite</th></tr></thead><tbody>
<tr><th scope="row">« Pas intéressé » sur la rangée de Shorts</th><td>Non, environ 30 jours</td><td>L’onglet Shorts reste ; la rangée revient</td></tr>
<tr><th scope="row">Minuteur des Shorts de YouTube</th><td>Oui, sous forme de rappel</td><td>Peut être ignoré ; ne compte que le fil Shorts</td></tr>
<tr><th scope="row">YouTube dans le navigateur + extension</th><td>Oui, sur ordinateur</td><td>Les extensions ne marchent pas dans l’appli Android</td></tr>
<tr><th scope="row">Applis YouTube modifiées qui masquent les Shorts</th><td>En grande partie</td><td>Versions non officielles, contraires aux conditions de YouTube, mises à jour manuelles</td></tr>
<tr><th scope="row">Basta!</th><td>Oui</td><td>Android uniquement ; nécessite la permission d’accessibilité</td></tr>
</tbody></table>`,
        },
        {
          h2: 'Empêcher YouTube de s’ouvrir sur les Shorts, ou voir un Short comme une vidéo normale',
          html: `<p>On tombe souvent sur les Shorts sans les chercher : YouTube s’ouvre sur l’onglet Shorts, une notification t’y envoie directement ou quelqu’un te passe un lien <code>youtube.com/shorts/…</code>. L’appli officielle n’a aucun réglage pour l’éviter.</p>
<ul>
<li><strong>Avec Basta! activée, peu importe par où tu arrives</strong> : dès que le lecteur de Shorts s’ouvre, Basta! le quitte et tu reviens à l’accueil ou là où tu étais.</li>
<li><strong>Pour regarder un Short précis comme une vidéo normale</strong>, ouvre-le dans un navigateur et remplace <code>/shorts/</code> par <code>/watch?v=</code> dans l’adresse. Il se lit dans le lecteur classique, avec barre de progression et sans passer au Short suivant. Ça marche surtout dans un navigateur d’ordinateur ; l’appli YouTube peut le rouvrir comme un Short.</li>
</ul>`,
        },
        {
          h2: 'Enfants et ados',
          html: `<p>Pour le téléphone d’un enfant, <strong>YouTube Kids</strong> et les comptes Google supervisés donnent plus de contrôle aux parents, et Family Link permet de fixer des limites de temps. Basta! est conçue pour les personnes qui veulent se freiner elles-mêmes, pas comme un outil de contrôle parental : quiconque tient le téléphone peut la désactiver. En revanche, pour un ado qui veut de l’aide pour décrocher, c’est une bonne option, parce qu’elle retire les Shorts sans lui enlever YouTube.</p>`,
        },
        {
          h2: 'Si les Shorts se lancent encore',
          html: `<ul>
<li>Vérifie que le service Basta! est toujours activé dans <em>Paramètres → Accessibilité</em> (l’appli te prévient si ce n’est pas le cas).</li>
<li>Assure-toi que l’utilisation de la batterie de Basta! est réglée sur <em>Non restreinte</em>.</li>
<li>Après une grosse mise à jour de YouTube, mets aussi Basta! à jour. Si un Short passe encore, écris à <a href="mailto:senaprojectai@gmail.com">senaprojectai@gmail.com</a>.</li>
</ul>`,
        },
      ],
      howto: {
        name: 'Désactiver YouTube Shorts sur Android avec Basta!',
        anchor: 2,
        steps: [
          { name: 'Installer Basta!', text: 'Installe Basta! gratuitement depuis Google Play.' },
          { name: 'Activer le service d’accessibilité', text: 'Va dans Paramètres → Accessibilité → Applications installées → Basta! et active-le.' },
          { name: 'Régler la batterie sur Non restreinte', text: 'Ainsi, Android n’arrête pas Basta! en arrière-plan.' },
          { name: 'Ouvrir YouTube', text: 'Touche Shorts. Basta! quitte le lecteur de Shorts en moins d’une seconde ; les vidéos normales continuent de marcher.' },
        ],
      },
      faq: [
        { q: 'Peut-on supprimer le bouton Shorts de YouTube ?', a: '<p>Pas dans l’appli officielle. Basta! ne peut pas supprimer le bouton non plus, mais quoi que tu touches, le lecteur de Shorts se ferme aussitôt.</p>' },
        { q: 'Les vidéos normales marcheront toujours ?', a: '<p>Oui. Seul le lecteur de Shorts est fermé. Les vidéos classiques, la recherche, les abonnements, les playlists et les commentaires ne sont pas touchés.</p>' },
        { q: 'Comment empêcher YouTube de s’ouvrir sur les Shorts ?', a: '<p>L’appli YouTube n’a pas de réglage pour ça. Avec Basta! activée, si YouTube s’ouvre sur les Shorts ou qu’un lien t’y envoie, le lecteur se ferme aussitôt et tu reviens à l’accueil ou là où tu étais.</p>' },
        { q: 'Ça marche avec YouTube Music ?', a: '<p>Basta! ne touche ni à YouTube Music, ni à YouTube Kids, ni à YouTube Studio.</p>' },
        { q: 'Ça bloque les Shorts sur une smart TV ?', a: '<p>Non, seulement sur le téléphone ou la tablette Android où Basta! est installée.</p>' },
      ],
      sources: [
        { name: 'Aide YouTube – Gérer les Shorts sur YouTube', url: 'https://support.google.com/youtube/answer/10059070?hl=fr' },
        { name: 'Blog YouTube – Neal Mohan aux Cannes Lions 2025', url: 'https://blog.youtube/news-and-events/neal-mohan-cannes-2025/' },
      ],
    },

    tiktok: {
      slug: 'bloquer-fil-tiktok-android',
      navTitle: 'Comment bloquer le fil TikTok sur Android',
      cardText: 'Garde TikTok pour tes messages et tes propres vidéos, sans tomber dans le Pour toi.',
      title: 'Bloquer le fil Pour toi de TikTok sur Android (2026)',
      description:
        'La limite de temps d’écran de TikTok se contourne vite. Comment bloquer le fil Pour toi sur Android en gardant tes messages, ou bloquer TikTok entièrement.',
      h1: 'Comment bloquer le fil TikTok sur Android',
      readTime: '5 min de lecture',
      about: 'TikTok',
      answer:
        'La <strong>limite quotidienne de temps d’écran de TikTok se contourne avec un code ou un simple appui</strong>, et il n’existe aucun moyen de désactiver le fil Pour toi. Sur Android, <strong>Basta!</strong> (gratuite) détecte le fil en plein écran et t’envoie sur ton profil à la place : tu peux toujours répondre à tes messages et publier, mais plus tomber dans le scroll. Avec Pro, tu peux bloquer TikTok entièrement.',
      ctaAfter: 1,
      sections: [
        {
          h2: 'Ce que font les réglages de TikTok',
          html: `<ul>
<li><strong>Le temps d’écran quotidien</strong> (<em>Paramètres → Temps d’écran</em>) affiche une alerte quand tu atteins la limite. Pour les adultes, elle peut être prolongée d’un appui ou avec un code que tu choisis toi-même.</li>
<li><strong>Les pauses de temps d’écran</strong> te rappellent de faire une pause après un moment d’utilisation continue.</li>
<li><strong>Le mode restreint</strong> filtre les contenus ; il ne limite pas le temps.</li>
</ul>
<p>Contrairement à Instagram ou YouTube, TikTok <em>est</em> presque entièrement le fil. C’est pour ça que le bloquer demande une autre approche.</p>`,
        },
        {
          h2: 'Bloquer le fil Pour toi avec Basta!',
          html: `<p>Sur TikTok, appuyer sur Retour dans le fil te ramène juste à la vidéo précédente. Basta! fait donc autre chose : quand le fil de vidéos en plein écran apparaît, elle <strong>t’emmène sur ton profil</strong>. De là, les messages, tes propres vidéos et les paramètres marchent comme d’habitude.</p>
<ol class="steps-list">
<li><strong>Installe Basta!</strong> depuis Google Play. Gratuite, sans compte.</li>
<li><strong>Active le service</strong> dans <em>Paramètres → Accessibilité → Applications installées → Basta!</em>.</li>
<li><strong>Règle la batterie sur Non restreinte</strong> (et le Démarrage automatique sur Xiaomi, Huawei, Oppo).</li>
<li><strong>Vérifie l’interrupteur TikTok</strong> dans Basta! et ouvre TikTok. Tu arrives sur ton profil au lieu du fil.</li>
</ol>`,
        },
        {
          h2: 'Bloquer TikTok complètement',
          html: `<p>Si tu préfères ne plus ouvrir TikTok du tout, Basta! Pro propose pour chaque appli l’option <strong>« bloquer toute l’appli »</strong> : dès que TikTok passe au premier plan, tu es renvoyé sur l’écran d’accueil. Elle est désactivée par défaut et tu la choisis appli par appli.</p>
<p>Les <strong>minuteurs d’application de Bien-être numérique</strong>, intégrés à Android, peuvent aussi mettre TikTok en pause après une limite quotidienne ; tu peux les annuler dans les paramètres, mais ils ajoutent une friction utile.</p>`,
        },
        {
          h2: 'Les autres méthodes comparées',
          html: `<table class="mini"><thead><tr><th scope="col">Méthode</th><th scope="col">Arrête le fil ?</th><th scope="col">Limite</th></tr></thead><tbody>
<tr><th scope="row">Temps d’écran quotidien de TikTok</th><td>Rappel seulement</td><td>Se contourne d’un appui ou avec ton propre code</td></tr>
<tr><th scope="row">Minuteur d’application Bien-être numérique</th><td>Après la limite</td><td>Tout ou rien ; facile à désactiver</td></tr>
<tr><th scope="row">Désinstaller TikTok</th><td>Oui</td><td>Tu perds tes messages et l’accès à ton compte sur le téléphone</td></tr>
<tr><th scope="row">Basta!</th><td>Oui, à chaque fois</td><td>Android uniquement ; nécessite la permission d’accessibilité</td></tr>
</tbody></table>`,
        },
      ],
      howto: {
        name: 'Bloquer le fil Pour toi de TikTok sur Android avec Basta!',
        anchor: 2,
        steps: [
          { name: 'Installer Basta!', text: 'Installe Basta! gratuitement depuis Google Play.' },
          { name: 'Activer le service d’accessibilité', text: 'Va dans Paramètres → Accessibilité → Applications installées → Basta! et active-le.' },
          { name: 'Régler la batterie sur Non restreinte', text: 'Pour qu’Android n’arrête pas Basta! en arrière-plan.' },
          { name: 'Ouvrir TikTok', text: 'Quand le fil Pour toi apparaît, Basta! t’envoie sur ton profil.' },
        ],
      },
      faq: [
        { q: 'Je peux toujours envoyer et lire mes messages TikTok ?', a: '<p>Oui. Basta! ne réagit qu’au fil de vidéos en plein écran ; ta boîte de réception et ton profil continuent de marcher.</p>' },
        { q: 'Ça bloque aussi TikTok Lite ?', a: '<p>Basta! vise l’appli TikTok principale (<code>com.zhiliaoapp.musically</code>). Les autres variantes peuvent ne pas être détectées.</p>' },
        { q: 'Le blocage de TikTok est-il gratuit ?', a: '<p>Oui, bloquer le fil Pour toi fait partie de l’essentiel gratuit. Bloquer l’appli entière est une option Pro.</p>' },
      ],
      sources: [
        { name: 'Assistance TikTok – Temps d’écran', url: 'https://support.tiktok.com/en/account-and-privacy/account-information/screen-time' },
        { name: 'Aide Android – Gérer le temps passé sur votre téléphone (Bien-être numérique)', url: 'https://support.google.com/android/answer/9346420?hl=fr' },
      ],
    },
    youshorts: {
      slug: 'youshorts-xiaomi-quest-ce-que-cest',
      navTitle: 'YouShorts sur Xiaomi : qu’est-ce que c’est et comment l’enlever',
      cardText: 'Cette icône apparue toute seule n’est pas YouTube Shorts. Ce que c’est et comment l’enlever de ton Xiaomi, Redmi ou POCO.',
      title: 'YouShorts sur Xiaomi : c’est quoi et comment l’enlever (2026)',
      description:
        'YouShorts est apparu sur ton Xiaomi, Redmi ou POCO ? Ce n’est pas YouTube Shorts : c’est un raccourci de Mi Video. Comment enlever l’icône et le désactiver.',
      h1: 'YouShorts sur Xiaomi : qu’est-ce que c’est et comment l’enlever',
      readTime: '4 min de lecture',
      about: 'YouShorts (Xiaomi Mi Video)',
      answer:
        '<strong>YouShorts n’est pas une appli à part et n’a rien à voir avec YouTube Shorts</strong> : c’est un raccourci qui ouvre la section de vidéos courtes de <strong>Mi Video</strong>, le lecteur préinstallé sur les Xiaomi, Redmi et POCO. Pour l’enlever, appuie longuement sur l’icône et touche <em>Supprimer</em>. Pour qu’il ne revienne pas, désactive ou désinstalle Mi Video si ton téléphone le permet. Et si ce sont les Shorts de YouTube ou les Reels Instagram qui t’accrochent, <strong>Basta!</strong> (gratuite) s’en occupe.',
      ctaAfter: 3,
      ctaTitle: 'Le vrai problème, ce sont les Reels et les Shorts ?',
      ctaText: 'Basta! ferme les Reels Instagram, les Shorts YouTube et le fil TikTok dès leur ouverture. Gratuit, sans compte.',
      sections: [
        {
          h2: 'Ce qu’est YouShorts et pourquoi il est sur ton téléphone',
          html: `<p>YouShorts apparaît souvent sur l’écran d’accueil des Xiaomi, Redmi et POCO sans que tu l’aies installé. Malgré son nom, <strong>il ne vient pas de Google</strong> : c’est un raccourci vers la section de vidéos courtes de <strong>Mi Video</strong>, l’appli vidéo de Xiaomi.</p>
<p>C’est pourquoi tu ne le trouves pas dans la liste des applis, et pourquoi « désinstaller YouShorts » ne marche pas comme pour une appli normale : derrière, il y a Mi Video.</p>`,
        },
        {
          h2: 'Comment enlever l’icône YouShorts',
          html: `<ol class="steps-list">
<li><strong>Appuie longuement sur l’icône</strong> YouShorts de l’écran d’accueil.</li>
<li><strong>Touche Supprimer</strong> (sur certaines versions, c’est le signe − dans le coin de l’icône).</li>
<li><strong>Confirme.</strong> Le raccourci disparaît ; Mi Video reste installée.</li>
</ol>
<p>Sur certaines versions, on peut aussi le désactiver dans <em>Paramètres → Applications</em>, via le menu à trois points, dans la gestion des raccourcis de l’écran d’accueil. Les noms des menus varient selon ta version de HyperOS ou MIUI.</p>`,
        },
        {
          h2: 'Comment s’en débarrasser pour de bon : désactiver Mi Video',
          html: `<p>Si tu n’enlèves que l’icône, Mi Video peut la remettre. Pour qu’il disparaisse vraiment, il faut s’occuper de l’appli qui est derrière :</p>
<ul>
<li>Va dans <em>Paramètres → Applications → Gérer les applications</em>, cherche <strong>Mi Video</strong> et touche <em>Désinstaller</em> ou <em>Désactiver</em> si l’option existe. Sur beaucoup de modèles, c’est une appli système et le bouton est absent.</li>
<li>Si ce n’est pas possible, les utilisateurs avancés peuvent la désactiver depuis un ordinateur avec <strong>ADB</strong>. C’est une méthode non officielle : ne le fais que si tu sais ce que tu fais, et jamais avec des applis que tu ne reconnais pas.</li>
<li><strong>Une grosse mise à jour de HyperOS peut la réinstaller</strong>, il faudra peut-être recommencer.</li>
</ul>
<p>Sans Mi Video, tu peux regarder tes vidéos avec un autre lecteur, comme VLC.</p>`,
        },
        {
          h2: 'Si ce sont les Reels et les Shorts qui t’accrochent',
          html: `<p>YouShorts n’est qu’une porte d’entrée vers les vidéos courtes. Si le vrai problème, ce sont <strong>les Reels Instagram, les Shorts YouTube ou le fil TikTok</strong>, enlever une icône ne suffit pas : ces applis te les remettent sous les yeux à chaque visite.</p>
<p><strong>Basta!</strong> est une appli Android gratuite, y compris sur Xiaomi, Redmi et POCO, qui ferme les Reels, les Shorts et le fil TikTok dès leur ouverture, pendant que le reste de chaque appli (messages, recherche, vidéos normales) continue de marcher. Basta! ne bloque ni YouShorts ni Mi Video : pour ça, suis les étapes ci-dessus.</p>
<p>Sur Xiaomi, active le <em>Démarrage automatique</em> de Basta! et règle sa batterie sur <em>Non restreinte</em>, car HyperOS ferme les applis en arrière-plan. Plus de détails dans <a href="/fr/desactiver-shorts-youtube-android/">comment désactiver YouTube Shorts sur Android</a>.</p>`,
        },
      ],
      howto: {
        name: 'Enlever YouShorts d’un téléphone Xiaomi',
        anchor: 2,
        tool: null,
        steps: [
          { name: 'Appuie longuement sur l’icône', text: 'Appuie longuement sur l’icône YouShorts de l’écran d’accueil.' },
          { name: 'Touche Supprimer', text: 'Touche Supprimer, ou le signe − dans le coin de l’icône, et confirme.' },
          { name: 'Désactive Mi Video', text: 'Pour qu’il ne revienne pas, va dans Paramètres → Applications → Gérer les applications → Mi Video et désinstalle-la ou désactive-la si ton téléphone le permet.' },
        ],
      },
      faq: [
        { q: 'YouShorts vient-il de YouTube ?', a: '<p>Non. C’est un raccourci vers Mi Video, l’appli vidéo de Xiaomi. Ni Google ni YouTube n’y sont pour rien.</p>' },
        { q: 'YouShorts est-il un virus ?', a: '<p>Non. Il vient de Xiaomi, dans l’appli Mi Video livrée avec le téléphone. C’est pénible, mais ce n’est pas un malware.</p>' },
        { q: 'Pourquoi YouShorts est-il revenu ?', a: '<p>Les mises à jour de HyperOS peuvent restaurer Mi Video et ses raccourcis. S’il revient, recommence les étapes.</p>' },
        { q: 'Basta! bloque-t-elle YouShorts ?', a: '<p>Non. Basta! ferme les Reels Instagram, les Shorts YouTube et le fil TikTok (et les Reels Facebook avec Pro). Pour YouShorts, enlève l’icône ou désactive Mi Video.</p>' },
      ],
      sources: [
        { name: 'AndroidInsider – Qu’est-ce que YouShorts sur Xiaomi et comment le supprimer (en russe)', url: 'https://androidinsider.ru/polezno-znat/chto-za-prilozhenie-youshorts-poyavilos-na-xiaomi-i-kak-ego-udalit.html' },
      ],
    },

    accessibility: {
      slug: 'autorisation-accessibilite',
      navTitle: 'Pourquoi Basta! a besoin de l’autorisation d’accessibilité',
      cardText: 'Ce que cette autorisation peut voir ou non, comment l’activer, et comment vérifier l’appli sans devoir nous croire sur parole.',
      title: 'Basta! et l’autorisation d’accessibilité Android',
      description:
        'Ce que l’autorisation d’accessibilité d’Android peut voir, ce que Basta! lit avec et ce qu’elle ne touche jamais, comment l’activer et la désactiver.',
      h1: 'Pourquoi Basta! te demande l’autorisation d’accessibilité',
      readTime: '5 min de lecture',
      about: 'Service d’accessibilité Android',
      answer:
        'Basta! a besoin de l’<strong>autorisation d’accessibilité</strong> d’Android parce que c’est le seul moyen pour une appli de savoir quel écran d’une autre appli est ouvert, et donc de distinguer le lecteur de Reels de tes messages ou de ton fil. Elle s’en sert pour une seule chose : <strong>reconnaître l’écran de vidéos courtes et appuyer sur Retour</strong>. Elle ne lit jamais tes messages, tes mots de passe ni tes photos, la détection se fait entièrement sur ton téléphone, et l’appli ne se connecte à internet que pour traiter un achat Pro. Tu l’actives dans <em>Paramètres → Accessibilité → Applications installées → Basta!</em> et tu peux la couper au même endroit quand tu veux.',
      ctaAfter: 2,
      sections: [
        {
          h2: 'Ce qu’est l’autorisation d’accessibilité, et pourquoi Android te prévient',
          html: `<p>Le service d’accessibilité est l’API qu’Android a créée pour les lecteurs d’écran et les autres technologies d’assistance. Il permet à une appli de recevoir des événements sur ce qui s’affiche (quelle fenêtre s’est ouverte, quels éléments elle contient) et d’effectuer des actions système à ta place, comme appuyer sur Retour.</p>
<p>Ces deux capacités sont exactement ce qu’il faut pour fermer les Reels : savoir que le lecteur s’est ouvert, puis en sortir. Elles sont aussi puissantes, et c’est pour ça qu’Android t’oblige à activer le service à la main et affiche un avertissement sérieux à ce moment-là. Il a raison de le faire : lis-le, puis décide en fonction de ce que l’appli fait vraiment.</p>
<p>Il n’existe pas d’autre moyen. Android peut dire à une appli quelle appli est au premier plan, mais pas si tu lis un message privé ou si tu es coincé dans la boucle des Reels, et cette différence, c’est toute la raison d’être de Basta!. Sans elle, une appli voit seulement quelle appli est ouverte, pas quel écran : elle pourrait limiter tout Instagram, mais pas distinguer les Reels de tes messages.</p>`,
        },
        {
          h2: 'Ce que Basta! lit exactement, et ce qu’elle ne lit jamais',
          html: `<p>Tant que le service est actif, Basta! regarde quelques détails techniques. Aucun n’est du contenu :</p>
<ul>
<li><strong>Les identifiants (resource ids)</strong> des éléments de l’interface : des chaînes techniques comme <code>clips_viewer_view_pager</code>, le nom qu’Instagram donne à son lecteur de Reels.</li>
<li><strong>Le nom de l’écran actif</strong> (par exemple <code>InstagramMainActivity</code>), pour distinguer les messages privés du fil.</li>
<li><strong>Sur Facebook</strong> (fonction Pro), qui masque ces identifiants, si le libellé d’accessibilité d’un grand élément visible en plein écran contient le mot « reel ». Sur TikTok, le libellé du bouton « Profil », pour t’y emmener.</li>
</ul>
<p>Ces valeurs sont comparées en mémoire sur le moment, puis oubliées. Basta! <strong>ne lit pas</strong> le texte de tes messages, publications ou commentaires, ni le nom des personnes avec qui tu parles. Elle ne capture pas l’écran, n’ouvre pas tes photos et n’enregistre pas ce que tu tapes.</p>
<p>Rien de ce que tu vois n’est envoyé nulle part : pas de compte, pas de statistiques d’usage, pas de pub. L’appli ne se connecte à internet que pour traiter un achat Pro via Google Play, validé par RevenueCat avec un identifiant anonyme généré au hasard. Tous les détails dans la <a href="/privacy.html#fr">politique de confidentialité</a>.</p>`,
        },
        {
          h2: 'Comment l’activer',
          html: `<p>Les premiers écrans de Basta! te guident, mais voici le chemin complet :</p>
<ol class="steps-list">
<li><strong>Installe Basta!</strong> depuis Google Play. Elle est gratuite et ne demande aucun compte.</li>
<li><strong>Ouvre les réglages du service.</strong> L’appli t’emmène dans <em>Paramètres → Accessibilité → Applications installées → Basta!</em>.</li>
<li><strong>Active-le et confirme.</strong> Android affiche son avertissement sur ce que le service peut voir. Lis-le et accepte.</li>
<li><strong>Retire les restrictions de batterie.</strong> Règle l’utilisation de la batterie de Basta! sur <em>Non restreinte</em> pour qu’Android ne l’arrête pas en arrière-plan. Sur Xiaomi, Huawei et Oppo, active aussi le <em>Démarrage automatique</em>.</li>
<li><strong>Teste :</strong> ouvre Instagram et touche Reels. Tu es de retour sur ton fil en moins d’une seconde.</li>
</ol>
<p>Si Android coupe un jour le service après une mise à jour ou un plantage, Basta! affiche un avertissement sur son écran d’accueil pour que tu le réactives.</p>`,
        },
        {
          h2: 'Comment vérifier par toi-même, sans nous croire sur parole',
          html: `<p>Tu n’as pas à croire cette page sur parole. Le code source de Basta! est <a href="https://github.com/jose99segura/ReelBlocker" rel="noopener">public sur GitHub</a>, et deux vérifications ne demandent aucune compétence en programmation :</p>
<ul>
<li><strong>Ouvre <code>HintConfig.kt</code></strong> et cherche <code>DEFAULT_INSTAGRAM_REELS</code>, <code>DEFAULT_YOUTUBE_SHORTS</code>, <code>DEFAULT_TIKTOK_FEED</code> et <code>DEFAULT_FACEBOOK_REELS</code>. Ce sont les listes littérales de ce que l’appli cherche à l’écran. Il n’y a rien d’autre.</li>
<li><strong>Ouvre <code>AndroidManifest.xml</code></strong> et lis les autorisations : le service d’accessibilité, l’optimisation de la batterie, les notifications et internet, qui ne sert qu’aux achats Pro.</li>
</ul>
<p>Google vérifie aussi. Basta! est déclarée sur Google Play comme outil d’accessibilité, et les applis qui utilisent cette autorisation doivent la justifier par une vraie fonction visible pour l’utilisateur.</p>`,
        },
        {
          h2: 'Comment la désactiver',
          html: `<p>Quand tu veux, dans <em>Paramètres → Accessibilité → Basta!</em> : tu coupes, c’est tout. Pas de compte à fermer ni de données à supprimer sur un serveur, puisque rien sur ton usage n’a jamais quitté le téléphone. Désinstaller l’appli efface tout ce qu’elle avait enregistré.</p>
<p>La seule conséquence se passe dans Basta! : couper la protection casse ta série, et ta mascotte redevient un œuf. C’est voulu. Un frein ne marche que si l’enlever te coûte quelque chose.</p>`,
        },
      ],
      howto: {
        name: 'Activer le service d’accessibilité de Basta! sur Android',
        anchor: 3,
        steps: [
          { name: 'Installer Basta!', text: 'Installe Basta! gratuitement depuis Google Play. Aucun compte n’est nécessaire.' },
          { name: 'Ouvrir les réglages d’accessibilité', text: 'Va dans Paramètres → Accessibilité → Applications installées → Basta!.' },
          { name: 'Activer et confirmer', text: 'Active le service et accepte l’avertissement d’Android.' },
          { name: 'Régler la batterie sur Non restreinte', text: 'Pour qu’Android n’arrête pas Basta! en arrière-plan ; sur Xiaomi, Huawei et Oppo, active aussi le Démarrage automatique.' },
          { name: 'Tester', text: 'Ouvre Instagram et touche Reels. Basta! te renvoie sur ton fil en moins d’une seconde.' },
        ],
      },
      faq: [
        { q: 'L’autorisation d’accessibilité peut-elle lire mes mots de passe ?', a: '<p>L’API permet bien à une appli de recevoir le contenu des champs de texte, et c’est pour ça que l’avertissement d’Android est si sérieux. Basta! ne s’en sert pas : elle lit uniquement des identifiants d’interface, des noms d’écran et, sur Facebook et TikTok, les libellés décrits plus haut, jamais de champs de texte. Elle n’a ni compte ni statistiques d’usage où envoyer quoi que ce soit, et le code est public pour que tu puisses vérifier.</p>' },
        { q: 'Peut-on bloquer les Reels sans cette autorisation ?', a: '<p>Pas avec cette précision. Le Bien-être numérique d’Android peut limiter ton temps total sur Instagram sans autorisation spéciale, mais il compte toute l’appli et ne fait pas la différence entre les Reels et tes messages.</p>' },
        { q: 'Google contrôle-t-il les applis qui l’utilisent ?', a: '<p>Oui. Google Play exige une justification précise pour utiliser le service d’accessibilité et vérifie que la fonction déclarée est réelle et visible pour l’utilisateur. Celle de Basta! est décrite sur cette page : détecter l’écran de vidéos courtes et appuyer sur Retour.</p>' },
        { q: 'Basta! utilise-t-elle internet ?', a: '<p>Seulement pour Pro. Le blocage fonctionne hors ligne. Quand tu achètes Pro, Google Play traite le paiement et RevenueCat le confirme avec un identifiant anonyme généré au hasard. Aucun nom, e-mail ni donnée d’usage n’est envoyé.</p>' },
      ],
      sources: [
        { name: 'Aide Accessibilité Android – Activer les services d’accessibilité', url: 'https://support.google.com/accessibility/android/answer/6006564?hl=fr' },
        { name: 'Code source de Basta! sur GitHub', url: 'https://github.com/jose99segura/ReelBlocker' },
      ],
    },
  },

  // Privacy policy section for /privacy.html (one section per language on that page).
  policy: {
    h1: 'Politique de confidentialité',
    updated: 'Dernière mise à jour : 2 décembre 2026',
    html: `<h3>En une phrase</h3>
<p>Basta! détecte les Reels et les Shorts <strong>entièrement sur ton appareil</strong> : elle n’a ni comptes utilisateurs, ni statistiques d’usage, ni publicité, et elle n’envoie jamais nulle part ce que tu vois ou fais dans les autres applis.</p>
<h3>Ce que fait l’appli</h3>
<p>Basta! détecte quand tu ouvres les Reels Instagram, les Shorts YouTube, le fil TikTok ou les Reels Facebook, et déclenche l’action système Retour (sur TikTok, elle ouvre ton profil) pour t’en faire sortir. Elle utilise le service d’accessibilité d’Android, la seule API Android qui indique quel écran d’une autre appli est affiché.</p>
<h3>Ce qu’elle lit</h3>
<p>Quand le service est activé, Android transmet les événements d’accessibilité d’Instagram, de YouTube (y compris les versions ReVanced/Vanced), de TikTok et de Facebook. Pour chaque événement, l’appli :</p>
<ul>
<li>lit les <em>resource-ids</em> des éléments d’interface visibles (des chaînes comme <code>clips_viewer_view_pager</code>) pour reconnaître le lecteur de Reels ou de Shorts ;</li>
<li>sur Facebook, qui masque ces identifiants, vérifie si le libellé d’accessibilité d’un élément visible en plein écran contient le mot « reel » ; sur TikTok, elle repère le libellé du bouton « Profil » pour t’y emmener ;</li>
<li>vérifie le nom de l’écran actif (par exemple <code>InstagramMainActivity</code>) pour distinguer des contextes comme les messages privés du fil.</li>
</ul>
<p>Ces valeurs sont comparées en mémoire sur le moment, puis oubliées. L’appli <strong>n’enregistre pas</strong>, ne journalise pas et ne transmet pas le contenu des messages, le texte des publications, les noms, les images ni aucune autre information personnelle provenant de ces applis.</p>
<h3>Ce qu’elle enregistre sur ton appareil</h3>
<ul>
<li>Le nombre quotidien de Reels/Shorts bloqués (des chiffres uniquement), ta série, ta collection de mascottes et tes réglages.</li>
<li>Si tu as Pro et, le cas échéant, la date d’achat (pour afficher le badge Founder).</li>
</ul>
<p>Ces données restent sur le téléphone. Si la sauvegarde Android est activée, elles sont incluses dans la sauvegarde de ton propre compte Google, pour que ta progression survive à un changement de téléphone. Désinstaller l’appli les supprime.</p>
<h3>Utilisation du réseau</h3>
<p>Le blocage fonctionne hors connexion. L’appli ne se connecte à internet que pour les achats : Pro est vendu via <strong>Google Play Billing</strong>, et <strong>RevenueCat</strong> (un service de validation des achats) reçoit le reçu d’achat et un identifiant utilisateur anonyme, généré aléatoirement, pour confirmer que Pro est actif. Aucun nom, e-mail ni donnée d’utilisation n’est envoyé. Voir la <a href="https://www.revenuecat.com/privacy" rel="noopener">politique de confidentialité de RevenueCat</a> et <a href="https://policies.google.com/privacy" rel="noopener">celle de Google</a>.</p>
<h3>Autorisations</h3>
<ul>
<li><code>BIND_ACCESSIBILITY_SERVICE</code> – pour détecter les écrans de vidéos courtes. C’est toi qui l’actives dans Paramètres → Accessibilité.</li>
<li><code>REQUEST_IGNORE_BATTERY_OPTIMIZATIONS</code> – facultative, pour qu’Android n’arrête pas le service en arrière-plan.</li>
<li><code>INTERNET</code> – uniquement pour les achats Pro, comme décrit ci-dessus.</li>
<li><code>POST_NOTIFICATIONS</code> – pour te prévenir si la protection cesse de fonctionner (par exemple si le service a été désactivé).</li>
<li>Requêtes ciblées sur les paquets Instagram, YouTube, TikTok et Facebook – pour afficher un interrupteur pour chaque appli installée. <code>QUERY_ALL_PACKAGES</code> n’est pas demandée.</li>
</ul>
<h3>Ce site web</h3>
<p>bastareels.com ne dépose aucun cookie. Il peut utiliser <strong>Umami</strong>, un outil de mesure d’audience auto-hébergé et sans cookies, pour compter les pages vues et les clics sur le bouton Google Play. Umami n’enregistre aucune adresse IP et ne crée aucun profil de toi ; les visites sont comptées à l’aide d’un hachage anonyme renouvelé chaque jour. Comme tout serveur web, le nôtre conserve des journaux d’accès techniques (adresse IP, date, page demandée, navigateur) pour la sécurité et le dépannage ; ils sont renouvelés automatiquement et supprimés sous 30 jours. Le site est hébergé sur notre propre serveur chez OVH.</p>
<h3>Responsable du traitement et tes droits</h3>
<p>Le responsable du traitement est Jose Segura, développeur indépendant en Espagne (contact : <a href="mailto:senaprojectai@gmail.com">senaprojectai@gmail.com</a>). L’appli ne traite quasiment aucune donnée personnelle : le reçu d’achat et l’identifiant anonyme sont traités pour te fournir le Pro que tu as acheté (exécution d’un contrat), et les journaux du site sur la base de l’intérêt légitime à le sécuriser. RevenueCat et Google peuvent traiter les données d’achat hors de l’UE avec leurs propres garanties (comme les clauses contractuelles types). Tu peux demander par e-mail l’accès, la rectification ou la suppression de toute donnée que nous détenons, et tu as le droit d’introduire une réclamation auprès de l’Agence espagnole de protection des données (AEPD, <a href="https://www.aepd.es" rel="noopener">www.aepd.es</a>) ou de l’autorité de ton pays.</p>
<h3>Enfants</h3>
<p>L’appli ne s’adresse pas aux enfants de moins de 13 ans et ne collecte aucune donnée sensible.</p>
<h3>Modifications et contact</h3>
<p>Les modifications sont publiées à cette même adresse avec une nouvelle date. Questions : <a href="mailto:senaprojectai@gmail.com">senaprojectai@gmail.com</a>. Code source : <a href="https://github.com/jose99segura/ReelBlocker" rel="noopener">github.com/jose99segura/ReelBlocker</a>.</p>`,
  },

  about: {
    slug: 'a-propos',
    title: 'À propos de Basta! et de son développeur',
    description: 'Basta! est développée par Jose Segura, développeur Android indépendant en Espagne. Pourquoi elle existe, comment elle est financée et comment le contacter.',
    h1: 'Faite par une seule personne, en Espagne',
    html: `<p>Salut, je suis <strong>Jose Segura</strong>, développeur Android indépendant basé en Espagne, et Basta! est mon appli. Il n’y a pas d’entreprise derrière, pas d’investisseurs, pas d’équipe growth : une seule personne qui conçoit, code, teste sur de vrais téléphones et répond à chaque e-mail.</p>
<p>J’ai créé Basta! en 2026 pour une raison simple. Supprimer Instagram ou YouTube n’était pas réaliste : j’avais besoin des messages, des tutos et des gens qui s’y trouvent. Ce dont je n’avais pas besoin, c’était de la partie conçue pour que je n’arrête jamais de scroller. Android proposait des minuteurs et des rappels, mais rien qui ferme simplement les Reels en laissant le reste tranquille. Alors je l’ai fait.</p>
<h2>Comment je décide de ce que fait Basta!</h2>
<ul>
<li><strong>L’essentiel n’est jamais payant.</strong> Bloquer les Reels, les Shorts et TikTok est gratuit, sans pub, et le restera.</li>
<li><strong>Pas de compte, pas de pistage.</strong> Si une fonction a besoin de tes données sur un serveur, elle n’est pas développée.</li>
<li><strong>Honnête sur les limites.</strong> Android ne permet à aucune appli de masquer le bouton Reels, il y a donc un bref flash avant que Basta! le ferme. Quand Instagram change, la détection peut ne plus marcher jusqu’à la sortie d’une mise à jour.</li>
</ul>
<h2>Comment elle est financée</h2>
<p>Par Pro. Jusqu’au 14 janvier 2027, Pro est une Édition Founder à 5,99 € en paiement unique ; à partir du 15 janvier 2027, il coûte 19,99 €/an ou 2,99 €/mois (uniquement en abonnement, plus d’achat unique). Cet argent sert à maintenir la détection à jour au fil des changements d’Instagram, YouTube et TikTok, et à créer de nouvelles espèces de mascottes.</p>
<h2>Me contacter</h2>
<p>Bugs, idées, presse : <a href="mailto:senaprojectai@gmail.com">senaprojectai@gmail.com</a>. Le code source est public sur <a href="https://github.com/jose99segura/ReelBlocker" rel="noopener">GitHub</a>.</p>`,
    factsTitle: 'Basta! en chiffres',
    facts: [
      ['Première version', '2026'],
      ['Téléchargements', 'Plus de 1 000 sur Google Play'],
      ['Note', '4,7 / 5 (18 avis)'],
      ['Langues', 'anglais, espagnol, français, allemand, italien, portugais'],
      ['Plateforme', 'Android 7.0 ou plus récent'],
      ['Paquet', '<code>app.reelblocker</code>'],
    ],
  },
};
