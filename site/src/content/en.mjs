// English content (x-default). Every other language file has exactly this shape.
// Strings may contain inline HTML where noted by usage (`<strong>`, `<a>`, `<em>`).
export default {
  lang: 'en',
  locale: 'en_US',
  name: 'English',

  ui: {
    skip: 'Skip to content',
    home: 'home',
    menu: 'Main menu',
    nav: { how: 'How it works', pricing: 'Pricing', guides: 'Guides', faq: 'FAQ' },
    langLabel: 'Change language',
    playTop: 'GET IT ON',
    iosNote: 'On iPhone? Basta! is Android-only for now.',
    footerTagline: 'Closes Reels, Shorts and TikTok by itself. Keeps the rest of your apps.',
    guidesTitle: 'Guides',
    about: 'About the developer',
    privacy: 'Privacy policy',
    source: 'Source',
    contact: 'Contact',
    madeIn: 'Made in Spain by an independent developer',
    ogAlt: 'Basta! – the Android app that closes Reels and Shorts for you',
    by: 'By',
    updated: 'Updated',
    updatedDate: '2 December 2026',
    shortAnswer: 'Short answer',
    tocTitle: 'On this page',
    faqTitle: 'Frequently asked questions',
    sourcesTitle: 'Sources',
    moreGuides: 'More guides',
    ctaBoxTitle: 'Want it done for you?',
    ctaBoxText: 'Basta! closes the short-video feed the moment it opens. Free, no account.',
    founderHero: 'Founder offer: Pro for €5.99 once, yours for life — ends 14 January 2027.',
    currencyNote: 'Prices in euros; Google Play shows the price in your local currency.',
    disclaimer: 'Basta! is not affiliated with Meta, Google or ByteDance. Instagram, YouTube, TikTok, Google Play and their logos are trademarks of their respective owners.',
    accessLink: 'Why Basta! needs the accessibility permission →',
    guidesCrumb: 'Guides',
    iosTitle: 'On an iPhone?',
    iosText: 'Basta! is Android-only: iOS doesn’t allow this kind of screen detection. On iPhone, Screen Time → App Limits is the closest built-in option. Got an Android phone too? Open bastareels.com on it.',
    notFound: 'This page does not exist. Pick your language:',
  },

  home: {
    title: 'Basta! – Block Instagram Reels, YouTube Shorts & TikTok (Android)',
    description:
      'Free Android app that closes Instagram Reels, YouTube Shorts and the TikTok feed the moment you open them. Keep DMs, feed and search. No account, no ads.',
    hero: {
      eyebrow: 'For Android · Free',
      h1: 'Open Instagram. <span class="hl">Reels close by themselves.</span>',
      sub: 'Basta! notices when you land in Reels, Shorts or the TikTok feed and pulls you straight back out. Your messages, feed and search keep working. Only the endless scroll goes.',
      rating: '4.7★ from 18 ratings on Google Play · 1,000+ downloads',
      chips: ['Free forever', 'No ads', 'No account', 'No Instagram password'],
      demo: {
        aria: 'Animation: someone opens Reels in Instagram and Basta! sends them back to the feed in under a second.',
        toast: 'Basta!',
        caption: 'What it looks like: you tap Reels, and less than a second later you are back on your feed.',
      },
    },
    answer: {
      h2: 'What is Basta!?',
      text: '<strong>Basta! is a free Android app that automatically exits Instagram Reels, YouTube Shorts and the TikTok feed as soon as you open them</strong>, without blocking the rest of those apps. It uses Android’s accessibility service to recognise the short-video screen and press Back for you, entirely on your phone. It was built as an assistive tool for people with ADHD, anxiety or a hard time stopping once the scroll starts. It is made by Jose Segura, an independent developer in Spain.',
    },
    problem: {
      h2: 'Short videos are built so you never reach the end',
      text: 'Each clip lasts seconds, the next one is already loading, and there is no bottom of the page. That design is the point. Willpower is a weak tool against it; a brake that acts on its own is a strong one.',
      stats: [
        {
          value: '200 billion',
          label: 'YouTube Shorts views <strong>per day</strong>, on average.',
          source: 'YouTube CEO Neal Mohan, Cannes Lions 2025',
          url: 'https://blog.youtube/news-and-events/neal-mohan-cannes-2025/',
        },
        {
          value: '2 h 21 min',
          label: 'average time per day an internet user spends on social media.',
          source: 'DataReportal, Digital 2025',
          url: 'https://datareportal.com/reports/digital-2025-global-overview-report',
        },
        {
          value: '71 studies',
          label: 'reviewed: heavier short-video use was linked to <strong>poorer attention and self-control</strong> (correlation, not proof of cause).',
          source: 'Nguyen et al., Psychological Bulletin, 2025',
          url: 'https://doi.org/10.1037/bul0000498',
        },
      ],
    },
    steps: {
      h2: 'How it works, in three steps',
      items: [
        { t: 'Install Basta!', d: 'Free on Google Play. No sign-up, no email, nothing to configure first.' },
        { t: 'Switch on the service', d: 'The app takes you to <em>Settings → Accessibility → Basta!</em> and to the battery setting so Android does not stop it. Two taps, explained on screen.' },
        { t: 'Use your apps as usual', d: 'Open Instagram, YouTube or TikTok. The moment Reels, Shorts or the For You feed appear, Basta! presses Back for you, in under a second.' },
      ],
    },
    mascot: {
      h2: 'Every day without Reels, your mascot grows',
      text: 'Blocking alone feels like a punishment. So Basta! gives something back: a daily streak and a companion that hatches from an egg and grows up as long as your protection stays on. On day 21, when a new habit usually starts to stick, it graduates into your collection and a new egg of a different species appears.',
      stages: ['Egg', 'Cracking', 'Hatchling', 'Adult'],
      days: ['Day 0', 'Day 3', 'Day 8', 'Day 21'],
      stageAlt: ['Dragon egg, day 0', 'Cracking dragon egg, day 3', 'Baby dragon, day 8', 'Adult dragon, day 21'],
      speciesTitle: 'Collect all five species',
      speciesNames: ['Classic', 'Dragon', 'Turtle', 'Wolf', 'Owl'],
      note: 'Classic and Dragon are free. Turtle, Wolf, Owl and every species added in future updates come with Pro.',
    },
    who: {
      h2: 'Who Basta! is for',
      intro: 'Basta! is declared on Google Play as an accessibility tool: it exists to help people who find it genuinely hard to stop scrolling short videos.',
      items: [
        { t: 'People with ADHD', d: 'Endless, novel, seconds-long clips are the hardest format to walk away from. Basta! removes the decision at the moment it is hardest to make.' },
        { t: 'Anxiety and late-night scrolling', d: 'If the scroll is how you numb out and you end up in a Shorts loop at 2 a.m., an automatic brake works when you are too tired to use one.' },
        { t: 'Anyone who wants the app, not the feed', d: 'You need Instagram for messages, or YouTube for tutorials. Deleting them is not realistic. Removing the part that traps you is.' },
      ],
    },
    privacy: {
      h2: 'Private by design, not by promise',
      text: 'An accessibility permission is a big ask, so Basta! is built to need your trust as little as possible.',
      items: [
        { t: 'No account', d: 'No sign-up, no email, no profile. Open the app and it works.' },
        { t: 'No Instagram password', d: 'Basta! works inside the real apps you already use. You never log in to anything through it.' },
        { t: 'Nothing leaves your phone', d: 'Detection happens on the device. It never reads your messages, posts or photos, and the app has no analytics and no ads.' },
      ],
      footnote: 'The only time the app goes online is to process a Pro purchase through Google Play (validated by RevenueCat). The code is public on <a href="https://github.com/jose99segura/ReelBlocker" rel="noopener">GitHub</a>. Details in the <a href="/privacy.html#en">privacy policy</a>.',
    },
    pricing: {
      h2: 'Free core. Pro if you want more.',
      intro: 'Blocking Reels, Shorts and TikTok is free, with no time limit and no ads, and it will stay that way. Pro adds extras for people who want to go further.',
      free: {
        title: 'Free',
        price: '€0',
        sub: 'forever',
        items: [
          'Auto-exit Instagram Reels, YouTube Shorts and the TikTok feed',
          'Works with ReVanced, ReVanced Extended and Vanced',
          'Daily streak and an evolving mascot',
          'Two collectible species: Classic and Dragon',
          'Today’s blocks, 7-day chart and your record',
          'Backup to your Google account',
        ],
      },
      pro: {
        badge: 'Founder Edition',
        title: 'Pro',
        price: '€5.99 once',
        sub: 'until 14 Jan 2027 – Pro forever',
        items: [
          'Block Facebook Reels too',
          'Three more species, plus every future one',
          'Short daily breaks without losing your streak',
          'Allow Reels that friends send you in DMs',
          'Optionally block Stories, or a whole app',
          'Advanced stats and a home-screen widget',
        ],
      },
      founder:
        '<strong>An honest deadline.</strong> Until 14 January 2027, Pro is a one-time €5.99 and you keep it forever as a Founder. From 15 January 2027 the price becomes €19.99/year or €2.99/month (subscription only, no lifetime plan). Founders never pay again. That day a major new version arrives, with new creatures and social features to beat the dopamine loop.',
    },
    compare: {
      h2: 'Why it works inside the real apps',
      intro: 'Many “social media without Reels” apps open the web versions of Instagram or YouTube inside their own browser. That can work, but it comes with trade-offs. Basta! takes the other route.',
      cols: ['', 'Basta!', 'Browser-based apps'],
      rows: [
        ['Uses the real Instagram, YouTube and TikTok apps', '✓ Yes', 'No, a web version inside their app'],
        ['Asks for your Instagram password', '✓ Never', 'Usually, to log in again'],
        ['Notifications, DMs, photo sending', '✓ As normal', 'Often limited'],
        ['Account required', '✓ None', 'Often'],
        ['Price of the core blocking', '✓ Free', 'Often a subscription'],
      ],
      note: 'This is a general comparison of two approaches, not a review of any specific app. Each has its place: browser-based apps also work on iPhone, Basta! does not.',
    },
    faq: {
      h2: 'Frequently asked questions',
      items: [
        { q: 'Does Basta! block Instagram or YouTube completely?', a: '<p>No. Only the short-video part closes: Instagram Reels, YouTube Shorts and the TikTok For You feed. Messages, your feed, search, Stories and full-length YouTube videos keep working. If you want to cut an app off entirely, Pro has an optional per-app “block whole app” switch.</p>' },
        { q: 'Why does it need the accessibility permission?', a: '<p>It is the only Android feature that lets an app know which screen of another app is open. Without it, Basta! could not tell the Reels viewer apart from your normal feed. It uses the permission for that single purpose: recognise the short-video screen and press Back.</p>' },
        { q: 'Can Basta! read my messages?', a: '<p>No. It looks for the technical name of the short-video viewer (for example <code>clips_viewer_view_pager</code> on Instagram), compares it in memory and discards it. It does not store or send message content, posts, photos or names. The app has no analytics.</p>' },
        { q: 'Is it really free?', a: '<p>Yes. Blocking Reels, Shorts and TikTok, the streak, the mascot and two species are free with no time limit and no ads. Pro is optional and adds Facebook Reels, more species, breaks, DM Reels and more.</p>' },
        { q: 'What happens on 15 January 2027?', a: '<p>Pro stops being sold as a one-time €5.99 Founder Edition and becomes €19.99/year or €2.99/month (subscription only, no lifetime plan). Anyone who bought before keeps Pro forever. The free features do not change.</p>' },
        { q: 'Does it work on Samsung, Xiaomi, Huawei or OnePlus?', a: '<p>Yes, on any phone with Android 7.0 or later. Some brands close background services aggressively, so allow Basta! to run without battery restrictions and, on Xiaomi, Huawei or Oppo, enable <em>Autostart</em>. The app guides you through it.</p>' },
        { q: 'Does it work with YouTube ReVanced or Vanced?', a: '<p>Yes. ReVanced, ReVanced Extended and Vanced are recognised as YouTube, so Shorts are blocked there too.</p>' },
        { q: 'Can I still watch a Reel a friend sends me?', a: '<p>With Pro you can allow Reels opened from direct messages, so a friend’s Reel plays while the endless feed stays closed.</p>' },
        { q: 'Is there an iPhone version?', a: '<p>No. Basta! relies on an Android feature that iOS does not offer, so it is Android-only.</p>' },
        { q: 'What if Instagram or YouTube changes their app?', a: '<p>Detection is updated with app releases when a layout changes. If something slips through, write to <a href="mailto:senaprojectai@gmail.com">senaprojectai@gmail.com</a>; fixes ship in app updates.</p>' },
      ],
    },
    final: {
      h2: 'Take your evenings back',
      text: 'Install Basta!, switch it on once, and the next time your thumb heads for Reels it will not get far.',
    },
  },

  guides: {
    instagram: {
      slug: 'block-instagram-reels-android',
      navTitle: 'How to block Instagram Reels on Android',
      cardText: 'There is no switch for it in Instagram. Here is what actually works, including keeping your DMs.',
      title: 'How to Block Instagram Reels on Android (2026 guide)',
      description:
        'Instagram has no setting to turn off Reels. Every method that works on Android in 2026, compared, and how to block Reels automatically while keeping DMs.',
      h1: 'How to block Instagram Reels on Android',
      readTime: '6 min read',
      about: 'Instagram Reels',
      answer:
        'Instagram has <strong>no setting to turn off Reels</strong>, on Android or anywhere else. The reliable way on Android is an app that detects the Reels screen and leaves it automatically: install <strong>Basta!</strong> (free), enable it under <em>Settings → Accessibility</em>, and every time Reels opens you are sent back to your feed in under a second, while DMs, Stories and search keep working.',
      ctaAfter: 1,
      sections: [
        {
          h2: 'Can you turn off Reels in Instagram’s settings?',
          html: `<p>No. As of December 2026, Instagram offers no option to hide the Reels tab or stop Reels from appearing in your feed. The settings that sound related do something else:</p>
<ul>
<li><strong>“Not interested”</strong> on a Reel only changes which Reels you are shown, not whether you see them.</li>
<li><strong>Daily time limit</strong> (<em>Settings → Time management</em>) shows a reminder after a set time. You can dismiss it with one tap, and it counts all of Instagram, not just Reels.</li>
<li><strong>Sensitive content control</strong> filters topics. Reels stay.</li>
</ul>
<p>So if you want Reels gone but Instagram still usable, the solution has to come from outside the app.</p>`,
        },
        {
          h2: 'Block Reels automatically with Basta! (recommended)',
          html: `<p>Basta! watches for one thing: the Reels viewer. When it appears, it presses Android’s Back button for you. Everything else in Instagram stays exactly as it is.</p>
<ol class="steps-list">
<li><strong>Install Basta!</strong> from Google Play. It is free and needs no account.</li>
<li><strong>Turn on the service.</strong> The app opens <em>Settings → Accessibility → Installed apps → Basta!</em>. Switch it on and confirm.</li>
<li><strong>Remove battery restrictions.</strong> Allow Basta! to run in the background without optimisation, so Android does not stop it overnight. On Xiaomi, Huawei and Oppo also enable <em>Autostart</em>.</li>
<li><strong>Check the Instagram switch</strong> in Basta!’s settings (it is on by default).</li>
<li><strong>Test it:</strong> open Instagram and tap the Reels tab. You are back on your feed in under a second.</li>
</ol>
<p>It also catches Reels opened from the Explore grid or from a post in your feed. Reels a friend sends you by DM can optionally be allowed with Pro, and Pro can also block Stories or the whole app if you want a stricter setup.</p>`,
        },
        {
          h2: 'Other methods, and their catch',
          html: `<table class="mini"><thead><tr><th scope="col">Method</th><th scope="col">Does it remove Reels?</th><th scope="col">Catch</th></tr></thead><tbody>
<tr><th scope="row">Instagram in the browser (instagram.com)</th><td>Mostly, Reels are less prominent</td><td>Slow, may log you out from time to time, worse DMs and no proper notifications</td></tr>
<tr><th scope="row">Browser add-ons that hide Reels</th><td>Yes, but only on the website</td><td>Work in desktop Firefox or Chrome, not in the Android app</td></tr>
<tr><th scope="row">Installing an old Instagram version (APK)</th><td>For a while</td><td>Unsafe source, no security updates, Instagram eventually forces an update</td></tr>
<tr><th scope="row">Android Digital Wellbeing timer</th><td>No</td><td>Limits all of Instagram, not just Reels</td></tr>
<tr><th scope="row">Deleting Instagram</th><td>Yes</td><td>You also lose messages, friends and groups</td></tr>
</tbody></table>
<p>For most people the trade-off is clear: keep the real app, remove only the part designed to keep you scrolling.</p>`,
        },
        {
          h2: 'Is it safe to give an app accessibility permission?',
          html: `<p>It is a reasonable question. The accessibility permission lets an app see what is on screen, which is exactly why Android asks you to switch it on by hand. Three things to check with any app that asks for it:</p>
<ul>
<li><strong>Does it need the internet for its core job?</strong> Basta! detects Reels entirely on the phone; it only goes online to process a Pro purchase.</li>
<li><strong>Does it ask you to log in to Instagram?</strong> Basta! never does.</li>
<li><strong>Is the code inspectable?</strong> Basta!’s source is <a href="https://github.com/jose99segura/ReelBlocker" rel="noopener">public on GitHub</a>.</li>
</ul>
<p>Basta! is also formally declared to Google Play as an accessibility tool, which means its use of the permission is reviewed against that purpose.</p>`,
        },
        {
          h2: 'If Reels still opens',
          html: `<ul>
<li><strong>The service turned itself off:</strong> Android sometimes disables accessibility services after an update or a crash. Re-enable it in <em>Settings → Accessibility</em>; Basta! shows a warning on its home screen when this happens.</li>
<li><strong>Battery saver closed it:</strong> set Basta! to <em>Unrestricted</em> battery use, and enable Autostart on Xiaomi/Huawei/Oppo.</li>
<li><strong>Instagram just updated:</strong> a redesign can change the Reels screen. Update Basta! and, if it persists, email <a href="mailto:senaprojectai@gmail.com">senaprojectai@gmail.com</a>.</li>
</ul>`,
        },
      ],
      howto: {
        name: 'Block Instagram Reels on Android with Basta!',
        anchor: 2,
        steps: [
          { name: 'Install Basta!', text: 'Install Basta! for free from Google Play. No account is needed.' },
          { name: 'Enable the accessibility service', text: 'Open Settings → Accessibility → Installed apps → Basta! and switch it on.' },
          { name: 'Remove battery restrictions', text: 'Set Basta! to unrestricted battery use; on Xiaomi, Huawei and Oppo also enable Autostart.' },
          { name: 'Open Instagram', text: 'Tap the Reels tab. Basta! sends you back to the feed in under a second.' },
        ],
      },
      faq: [
        { q: 'Can I hide the Reels tab in Instagram?', a: '<p>No, Instagram does not let you hide or move the Reels tab. Basta! cannot hide the button either (Android does not allow that without root), but it closes Reels the moment you tap it.</p>' },
        { q: 'Will I still get Reels my friends send me?', a: '<p>Yes. Messages work normally. With Basta! Pro you can also choose to let Reels opened from a DM play.</p>' },
        { q: 'Does blocking Reels also block Stories?', a: '<p>No, Stories keep working unless you choose to block them too (a Pro option).</p>' },
        { q: 'Does this work on an iPhone?', a: '<p>No. Basta! is Android-only because iOS does not allow this kind of screen detection.</p>' },
      ],
      sources: [
        { name: 'Instagram Help Center – Time management', url: 'https://help.instagram.com/195902884574087' },
        { name: 'Android Accessibility Help – Turn on accessibility services', url: 'https://support.google.com/accessibility/android/answer/6006564' },
      ],
    },

    youtube: {
      slug: 'block-youtube-shorts-android',
      navTitle: 'How to turn off YouTube Shorts on Android',
      cardText: 'The “not interested” trick only lasts 30 days. A permanent way that keeps normal videos.',
      title: 'How to Turn Off YouTube Shorts on Android (Permanently, 2026)',
      description:
        'The only permanent way to turn off YouTube Shorts on Android: free, no root, and your normal videos stay. Plus why “Not interested” only lasts a month.',
      h1: 'How to turn off YouTube Shorts on Android',
      readTime: '6 min read',
      about: 'YouTube Shorts',
      answer:
        'YouTube has <strong>no permanent setting to turn off Shorts</strong>. Tapping “Not interested” on the Shorts shelf hides it for only about 30 days, and the Shorts timer can be dismissed. To block Shorts for good on Android, install <strong>Basta!</strong> (free): it detects the Shorts player and exits it in under a second, while regular videos, search and subscriptions keep working.',
      ctaAfter: 1,
      sections: [
        {
          h2: 'What YouTube lets you do about Shorts',
          html: `<ul>
<li><strong>“Not interested” / the ✕ on the Shorts shelf</strong> hides Shorts from your Home feed for around 30 days. Then they come back, and the Shorts tab stays.</li>
<li><strong>Shorts feed timer</strong> (<em>Settings → General</em>, rolling out since late 2025) lets you set a daily limit for scrolling the Shorts feed. When it runs out you get a reminder that you can dismiss.</li>
<li><strong>Pausing watch history</strong> makes recommendations less personal, which may reduce Shorts on Home. It does not remove the Shorts tab.</li>
</ul>
<p>None of these is permanent, and none stops you once you are already inside the Shorts player.</p>`,
        },
        {
          h2: 'Block Shorts permanently with Basta!',
          html: `<ol class="steps-list">
<li><strong>Install Basta!</strong> from Google Play. Free, no account.</li>
<li><strong>Turn on the service</strong> under <em>Settings → Accessibility → Installed apps → Basta!</em>.</li>
<li><strong>Set battery use to Unrestricted</strong> so Android does not stop it in the background (and enable Autostart on Xiaomi, Huawei and Oppo).</li>
<li><strong>Open YouTube and tap Shorts.</strong> You land back where you were in under a second.</li>
</ol>
<p>It works wherever the Shorts player opens: the Shorts tab, the Home shelf, a channel page or a link. Normal videos, including vertical ones you open as a regular video, are not affected.</p>
<p>Basta! also recognises <strong>YouTube ReVanced, ReVanced Extended and Vanced</strong> as YouTube, so Shorts stay blocked if you use one of those builds.</p>`,
        },
        {
          h2: 'Other methods compared',
          html: `<table class="mini"><thead><tr><th scope="col">Method</th><th scope="col">Permanent?</th><th scope="col">Catch</th></tr></thead><tbody>
<tr><th scope="row">“Not interested” on the Shorts shelf</th><td>No, about 30 days</td><td>Shorts tab stays; shelf returns</td></tr>
<tr><th scope="row">YouTube Shorts timer</th><td>Yes, as a reminder</td><td>Dismissable; only counts the Shorts feed</td></tr>
<tr><th scope="row">YouTube in the browser + extension</th><td>Yes, on desktop</td><td>Extensions do not run in the Android app</td></tr>
<tr><th scope="row">Modified YouTube apps with Shorts hidden</th><td>Mostly</td><td>Unofficial builds, against YouTube’s terms, need manual updates</td></tr>
<tr><th scope="row">Basta!</th><td>Yes</td><td>Android only; needs the accessibility permission</td></tr>
</tbody></table>`,
        },
        {
          h2: 'Stop YouTube opening on Shorts, or watch a Short as a normal video',
          html: `<p>You often end up in Shorts without looking for them: YouTube opens on the Shorts tab, a notification drops you straight into one, or someone sends you a <code>youtube.com/shorts/…</code> link. The official app has no setting to prevent it.</p>
<ul>
<li><strong>With Basta! switched on it does not matter how you got there</strong>: the moment the Shorts player opens, Basta! leaves it and you are back on Home or wherever you were.</li>
<li><strong>To watch one specific Short as a normal video</strong>, open it in a browser and change <code>/shorts/</code> to <code>/watch?v=</code> in the address. It plays in the classic player, with a seek bar and no jump to the next Short. This works best in a desktop browser; the YouTube app may reopen it as a Short.</li>
</ul>`,
        },
        {
          h2: 'Kids and teenagers',
          html: `<p>For a child’s phone, <strong>YouTube Kids</strong> and supervised Google accounts give parents more control, and Family Link can set time limits. Basta! is designed for people who want to stop themselves, not as a parental-control tool: whoever holds the phone can switch it off. For a teenager who wants help cutting down, though, it is a good fit, because it removes Shorts without taking YouTube away.</p>`,
        },
        {
          h2: 'If Shorts still play',
          html: `<ul>
<li>Check that the Basta! service is still on in <em>Settings → Accessibility</em> (the app warns you if not).</li>
<li>Make sure battery use for Basta! is set to <em>Unrestricted</em>.</li>
<li>After a big YouTube update, update Basta! too. If a Short still gets through, write to <a href="mailto:senaprojectai@gmail.com">senaprojectai@gmail.com</a>.</li>
</ul>`,
        },
      ],
      howto: {
        name: 'Turn off YouTube Shorts on Android with Basta!',
        anchor: 2,
        steps: [
          { name: 'Install Basta!', text: 'Install Basta! for free from Google Play.' },
          { name: 'Enable the accessibility service', text: 'Go to Settings → Accessibility → Installed apps → Basta! and switch it on.' },
          { name: 'Set battery use to Unrestricted', text: 'This keeps Android from stopping Basta! in the background.' },
          { name: 'Open YouTube', text: 'Tap Shorts. Basta! exits the Shorts player in under a second; normal videos keep working.' },
        ],
      },
      faq: [
        { q: 'Can I remove the Shorts button from YouTube?', a: '<p>Not in the official app. Basta! cannot remove the button either, but whatever you tap, the Shorts player closes immediately.</p>' },
        { q: 'Will normal videos still work?', a: '<p>Yes. Only the Shorts player is closed. Regular videos, search, subscriptions, playlists and comments are untouched.</p>' },
        { q: 'How do I stop YouTube opening on Shorts?', a: '<p>The YouTube app has no setting for that. With Basta! switched on, if YouTube opens on Shorts or a link drops you into one, the player closes instantly and you land back on Home or where you were.</p>' },
        { q: 'Does it work with YouTube Music?', a: '<p>Basta! does not touch YouTube Music, YouTube Kids or YouTube Studio.</p>' },
        { q: 'Does it block Shorts on a smart TV?', a: '<p>No, only on the Android phone or tablet where Basta! is installed.</p>' },
      ],
      sources: [
        { name: 'YouTube Help – Manage Shorts on YouTube', url: 'https://support.google.com/youtube/answer/10059070' },
        { name: 'YouTube Blog – Neal Mohan at Cannes Lions 2025', url: 'https://blog.youtube/news-and-events/neal-mohan-cannes-2025/' },
      ],
    },

    tiktok: {
      slug: 'block-tiktok-feed-android',
      navTitle: 'How to block the TikTok feed on Android',
      cardText: 'Keep TikTok for messages and your own posts, without falling into For You.',
      title: 'How to Block the TikTok For You Feed on Android (2026)',
      description:
        'TikTok’s screen-time limit is easy to skip. How to block the endless For You feed on Android and keep messages and your profile, or block TikTok entirely.',
      h1: 'How to block the TikTok feed on Android',
      readTime: '5 min read',
      about: 'TikTok',
      answer:
        'TikTok’s own <strong>daily screen-time limit can be bypassed with a passcode or a tap</strong>, and there is no way to switch off the For You feed. On Android, <strong>Basta!</strong> (free) detects the full-screen feed and moves you to your profile instead, so you can still reply to messages and post, but not fall into the scroll. With Pro you can block TikTok entirely.',
      ctaAfter: 1,
      sections: [
        {
          h2: 'What TikTok’s own settings do',
          html: `<ul>
<li><strong>Daily screen time</strong> (<em>Settings → Screen time</em>) shows a prompt when you reach the limit. For adults it can be extended with a tap or a passcode you set yourself.</li>
<li><strong>Screen time breaks</strong> remind you to pause after a period of continuous use.</li>
<li><strong>Restricted mode</strong> filters content; it does not limit time.</li>
</ul>
<p>Unlike Instagram or YouTube, almost all of TikTok <em>is</em> the feed. That is why blocking it needs a different approach.</p>`,
        },
        {
          h2: 'Block the For You feed with Basta!',
          html: `<p>On TikTok, pressing Back inside the feed just takes you to the previous video, so Basta! does something different: when the full-screen video feed appears, it <strong>takes you to your profile</strong>. From there, messages, your own videos and settings work as usual.</p>
<ol class="steps-list">
<li><strong>Install Basta!</strong> from Google Play. Free, no account.</li>
<li><strong>Turn on the service</strong> in <em>Settings → Accessibility → Installed apps → Basta!</em>.</li>
<li><strong>Set battery use to Unrestricted</strong> (and Autostart on Xiaomi, Huawei, Oppo).</li>
<li><strong>Check the TikTok switch</strong> in Basta! and open TikTok. You land on your profile instead of the feed.</li>
</ol>`,
        },
        {
          h2: 'Block TikTok completely',
          html: `<p>If you would rather not open TikTok at all, Basta! Pro has a per-app <strong>“block whole app”</strong> option: any time TikTok comes to the foreground, you are sent to the home screen. It is off by default and you choose it per app.</p>
<p>Android’s built-in <strong>Digital Wellbeing → App timers</strong> can also pause TikTok after a daily limit; you can undo it in settings, but it adds useful friction.</p>`,
        },
        {
          h2: 'Other methods compared',
          html: `<table class="mini"><thead><tr><th scope="col">Method</th><th scope="col">Stops the feed?</th><th scope="col">Catch</th></tr></thead><tbody>
<tr><th scope="row">TikTok daily screen time</th><td>Reminder only</td><td>Bypass with a tap or your own passcode</td></tr>
<tr><th scope="row">Digital Wellbeing app timer</th><td>After the limit</td><td>All or nothing; easy to turn off</td></tr>
<tr><th scope="row">Uninstalling TikTok</th><td>Yes</td><td>You lose messages and your account access on the phone</td></tr>
<tr><th scope="row">Basta!</th><td>Yes, every time</td><td>Android only; needs the accessibility permission</td></tr>
</tbody></table>`,
        },
      ],
      howto: {
        name: 'Block the TikTok For You feed on Android with Basta!',
        anchor: 2,
        steps: [
          { name: 'Install Basta!', text: 'Install Basta! for free from Google Play.' },
          { name: 'Enable the accessibility service', text: 'Go to Settings → Accessibility → Installed apps → Basta! and switch it on.' },
          { name: 'Set battery use to Unrestricted', text: 'So Android does not stop Basta! in the background.' },
          { name: 'Open TikTok', text: 'When the For You feed appears, Basta! moves you to your profile.' },
        ],
      },
      faq: [
        { q: 'Can I still send and read TikTok messages?', a: '<p>Yes. Basta! only reacts to the full-screen video feed; your inbox and profile keep working.</p>' },
        { q: 'Does it also block TikTok Lite?', a: '<p>Basta! targets the main TikTok app (<code>com.zhiliaoapp.musically</code>). Other variants may not be detected.</p>' },
        { q: 'Is TikTok blocking free?', a: '<p>Yes, blocking the For You feed is part of the free core. Blocking the whole app is a Pro option.</p>' },
      ],
      sources: [
        { name: 'TikTok Support – Screen time', url: 'https://support.tiktok.com/en/account-and-privacy/account-information/screen-time' },
        { name: 'Android Help – Manage how you spend time on your phone (Digital Wellbeing)', url: 'https://support.google.com/android/answer/9346420' },
      ],
    },
    youshorts: {
      slug: 'youshorts-xiaomi-what-is-it',
      navTitle: 'What is YouShorts on Xiaomi and how to remove it',
      cardText: 'That icon that appeared on its own is not YouTube Shorts. What it is and how to remove it from your Xiaomi, Redmi or POCO.',
      title: 'YouShorts on Xiaomi: What It Is and How to Remove It (2026)',
      description:
        'Did YouShorts show up on your Xiaomi, Redmi or POCO? It is not YouTube Shorts: it is a Mi Video shortcut. How to remove the icon and switch it off, step by step.',
      h1: 'What is YouShorts on Xiaomi and how to remove it',
      readTime: '4 min read',
      about: 'YouShorts (Xiaomi Mi Video)',
      answer:
        '<strong>YouShorts is not a separate app and has nothing to do with YouTube Shorts</strong>: it is a shortcut that opens the short-video section of <strong>Mi Video</strong>, the player preinstalled on Xiaomi, Redmi and POCO phones. To remove it, long-press the icon and tap <em>Remove</em>. To stop it coming back, disable or uninstall Mi Video if your phone allows it. And if what hooks you is YouTube Shorts or Instagram Reels, <strong>Basta!</strong> (free) takes care of that.',
      ctaAfter: 3,
      ctaTitle: 'Is the real problem Reels and Shorts?',
      ctaText: 'Basta! closes Instagram Reels, YouTube Shorts and the TikTok feed the moment they open. Free, no account.',
      sections: [
        {
          h2: 'What YouShorts is and why it is on your phone',
          html: `<p>YouShorts often shows up on the home screen of Xiaomi, Redmi and POCO phones without you installing it. Despite the name, <strong>it is not from Google</strong>: it is a shortcut to the short-video section of <strong>Mi Video</strong>, Xiaomi’s video app.</p>
<p>That is why you cannot find it in your app list, and why “uninstall YouShorts” does not work like it does for a normal app: what sits behind it is Mi Video.</p>`,
        },
        {
          h2: 'How to remove the YouShorts icon',
          html: `<ol class="steps-list">
<li><strong>Long-press the YouShorts icon</strong> on your home screen.</li>
<li><strong>Tap Remove</strong> (on some versions it is the − sign on the icon’s corner).</li>
<li><strong>Confirm.</strong> The shortcut disappears; Mi Video stays installed.</li>
</ol>
<p>On some versions you can also switch it off in <em>Settings → Apps</em>, from the three-dot menu, under home-screen shortcut management. Menu names vary with your HyperOS or MIUI version.</p>`,
        },
        {
          h2: 'How to get rid of it for good: disable Mi Video',
          html: `<p>If you only remove the icon, Mi Video can put it back. To make it really go away you have to deal with the app behind it:</p>
<ul>
<li>Go to <em>Settings → Apps → Manage apps</em>, find <strong>Mi Video</strong> and tap <em>Uninstall</em> or <em>Disable</em> if the option is there. On many models it is a system app and the button is missing.</li>
<li>If it will not let you, advanced users can disable it from a computer with <strong>ADB</strong>. This is an unofficial method: only do it if you know what you are doing, and never with apps you do not recognise.</li>
<li><strong>A big HyperOS update can bring it back</strong>, so you may need to repeat the steps.</li>
</ul>
<p>Without Mi Video you can still watch your videos with any other player, such as VLC.</p>`,
        },
        {
          h2: 'If what hooks you is Reels and Shorts',
          html: `<p>YouShorts is only one door to short videos. If the real problem is <strong>Instagram Reels, YouTube Shorts or the TikTok feed</strong>, removing an icon is not enough: those apps put them in front of you on every visit.</p>
<p><strong>Basta!</strong> is a free Android app, Xiaomi, Redmi and POCO included, that closes Reels, Shorts and the TikTok feed the moment they open, while the rest of each app (messages, search, normal videos) keeps working. Basta! does not block YouShorts or Mi Video: for that, follow the steps above.</p>
<p>On Xiaomi, switch on Basta!’s <em>Autostart</em> and set its battery use to <em>Unrestricted</em>, because HyperOS closes background apps. More in <a href="/en/block-youtube-shorts-android/">how to turn off YouTube Shorts on Android</a>.</p>`,
        },
      ],
      howto: {
        name: 'Remove YouShorts from a Xiaomi phone',
        anchor: 2,
        tool: null,
        steps: [
          { name: 'Long-press the icon', text: 'Long-press the YouShorts icon on the home screen.' },
          { name: 'Tap Remove', text: 'Tap Remove, or the − sign on the icon’s corner, and confirm.' },
          { name: 'Disable Mi Video', text: 'To stop it coming back, go to Settings → Apps → Manage apps → Mi Video and uninstall or disable it if your phone allows it.' },
        ],
      },
      faq: [
        { q: 'Is YouShorts from YouTube?', a: '<p>No. It is a shortcut to Mi Video, Xiaomi’s video app. Neither Google nor YouTube has anything to do with it.</p>' },
        { q: 'Is YouShorts a virus?', a: '<p>No. It comes from Xiaomi, inside the Mi Video app that ships with the phone. It is annoying, but it is not malware.</p>' },
        { q: 'Why did YouShorts come back?', a: '<p>HyperOS updates can restore Mi Video and its shortcuts. If it returns, repeat the steps.</p>' },
        { q: 'Does Basta! block YouShorts?', a: '<p>No. Basta! closes Instagram Reels, YouTube Shorts and the TikTok feed (and Facebook Reels with Pro). For YouShorts, remove the icon or disable Mi Video.</p>' },
      ],
      sources: [
        { name: 'AndroidInsider – What YouShorts is on Xiaomi and how to remove it (in Russian)', url: 'https://androidinsider.ru/polezno-znat/chto-za-prilozhenie-youshorts-poyavilos-na-xiaomi-i-kak-ego-udalit.html' },
      ],
    },

    accessibility: {
      slug: 'accessibility-permission',
      navTitle: 'Why Basta! needs the accessibility permission',
      cardText: 'What the permission can and cannot see, how to switch it on, and how to check the app without trusting us.',
      title: 'Why Basta! Needs Android’s Accessibility Permission',
      description:
        'What Android’s accessibility permission can see, exactly what Basta! reads with it and what it never touches, how to switch it on safely and turn it off.',
      h1: 'Why Basta! asks for the accessibility permission',
      readTime: '5 min read',
      about: 'Android accessibility service',
      answer:
        'Basta! needs Android’s <strong>accessibility permission</strong> because it is the only way an app can tell which screen of another app is open, and so tell the Reels viewer apart from your DMs or your feed. It uses it for one job: <strong>recognise the short-video screen and press Back</strong>. It never reads your messages, passwords or photos, detection runs entirely on your phone, and the app only goes online to process a Pro purchase. You switch it on under <em>Settings → Accessibility → Installed apps → Basta!</em> and can switch it off there at any time.',
      ctaAfter: 2,
      sections: [
        {
          h2: 'What the accessibility permission is, and why Android warns you',
          html: `<p>The accessibility service is the API Android created for screen readers and other assistive technology. It lets an app receive events about what appears on screen (which window opened, which elements it contains) and perform system actions for you, such as pressing Back.</p>
<p>Those two abilities are exactly what closing Reels requires: knowing the viewer opened, and leaving it. They are also powerful, which is why Android makes you switch the service on by hand and shows a stern warning when you do. The warning is right to be there: read it, then decide based on what the app actually does.</p>
<p>There is no other way to do this job. Android can tell an app which app is in the foreground, but not whether you are reading a direct message or stuck in the Reels loop, and that difference is the whole point of Basta!. Without it, an app can only see which app is open, not which screen, so it could limit all of Instagram but could not tell Reels apart from your messages.</p>`,
        },
        {
          h2: 'Exactly what Basta! reads, and what it never reads',
          html: `<p>While the service is on, Basta! looks at a few technical details. None of them is content:</p>
<ul>
<li><strong>Resource ids</strong> of interface elements: technical strings such as <code>clips_viewer_view_pager</code>, the name Instagram gives its Reels viewer.</li>
<li><strong>The name of the active screen</strong> (for example <code>InstagramMainActivity</code>), to tell direct messages apart from the feed.</li>
<li><strong>On Facebook</strong> (a Pro feature), which hides those ids, whether the accessibility label of a large, visible, full-screen element contains the word “reel”. On TikTok, the label of the “Profile” button, to take you there.</li>
</ul>
<p>These values are compared in memory at that moment and discarded. Basta! <strong>does not</strong> read the text of your messages, posts or comments, or the names of the people you talk to. It does not capture the screen, does not open your photos and does not log what you type.</p>
<p>Nothing about what you see is sent anywhere: no account, no analytics, no ads. The app goes online only to process a Pro purchase through Google Play, validated by RevenueCat with an anonymous, randomly generated id. Details in the <a href="/privacy.html#en">privacy policy</a>.</p>`,
        },
        {
          h2: 'How to switch it on',
          html: `<p>Basta!’s first screens walk you through this, but here is the whole path:</p>
<ol class="steps-list">
<li><strong>Install Basta!</strong> from Google Play. It is free and needs no account.</li>
<li><strong>Open the service settings.</strong> The app takes you to <em>Settings → Accessibility → Installed apps → Basta!</em>.</li>
<li><strong>Switch it on and confirm.</strong> Android shows its warning about what the service can access. Read it and accept.</li>
<li><strong>Remove battery restrictions.</strong> Set Basta! to <em>Unrestricted</em> battery use so Android does not stop it in the background. On Xiaomi, Huawei and Oppo also enable <em>Autostart</em>.</li>
<li><strong>Test it:</strong> open Instagram and tap Reels. You are back on your feed in under a second.</li>
</ol>
<p>If Android ever switches the service off after an update or a crash, Basta! shows a warning on its home screen so you can turn it back on.</p>`,
        },
        {
          h2: 'How to check it yourself, without trusting us',
          html: `<p>You do not have to take this page’s word for it. Basta!’s source code is <a href="https://github.com/jose99segura/ReelBlocker" rel="noopener">public on GitHub</a>, and two checks need no programming skills:</p>
<ul>
<li><strong>Open <code>HintConfig.kt</code></strong> and look for <code>DEFAULT_INSTAGRAM_REELS</code>, <code>DEFAULT_YOUTUBE_SHORTS</code>, <code>DEFAULT_TIKTOK_FEED</code> and <code>DEFAULT_FACEBOOK_REELS</code>. Those are the literal lists of what the app looks for on screen. There is nothing else.</li>
<li><strong>Open <code>AndroidManifest.xml</code></strong> and read the permissions: the accessibility service, battery optimisation, notifications, and internet, which is used only for Pro purchases.</li>
</ul>
<p>Google checks too. Basta! is declared on Google Play as an accessibility tool, and apps that use this permission have to justify it with a real feature the user can see.</p>`,
        },
        {
          h2: 'How to turn it off',
          html: `<p>Any time, in <em>Settings → Accessibility → Basta!</em>: switch it off. There is no account to close and no data to delete from a server, because nothing about your use ever left the phone. Uninstalling the app deletes everything it stored.</p>
<p>The one consequence is inside Basta!: switching protection off breaks your streak and your mascot goes back to being an egg. That is deliberate. A brake only works if taking it off costs you something.</p>`,
        },
      ],
      howto: {
        name: 'Turn on Basta!’s accessibility service on Android',
        anchor: 3,
        steps: [
          { name: 'Install Basta!', text: 'Install Basta! for free from Google Play. No account is needed.' },
          { name: 'Open the accessibility settings', text: 'Go to Settings → Accessibility → Installed apps → Basta!.' },
          { name: 'Switch it on and confirm', text: 'Turn the service on and accept Android’s warning.' },
          { name: 'Set battery use to Unrestricted', text: 'So Android does not stop Basta! in the background; on Xiaomi, Huawei and Oppo also enable Autostart.' },
          { name: 'Test it', text: 'Open Instagram and tap Reels. Basta! sends you back to the feed in under a second.' },
        ],
      },
      faq: [
        { q: 'Can the accessibility permission read my passwords?', a: '<p>The API does let an app receive the contents of text fields, which is why Android’s warning is so serious. Basta! does not use that: it reads only interface ids, screen names and, on Facebook and TikTok, the labels described above, never text fields. It has no account or analytics to send anything to, and the code is public so you can check.</p>' },
        { q: 'Can Reels be blocked without this permission?', a: '<p>Not this precisely. Android’s Digital Wellbeing can limit your total Instagram time without any special permission, but it counts the whole app and cannot tell Reels apart from your messages.</p>' },
        { q: 'Does Google review apps that use it?', a: '<p>Yes. Google Play requires a specific justification for using the accessibility service and checks that the declared feature is real and visible to the user. Basta!’s is the one on this page: detect the short-video screen and press Back.</p>' },
        { q: 'Does Basta! use the internet?', a: '<p>Only for Pro. Blocking works offline. When you buy Pro, Google Play processes the payment and RevenueCat confirms it with an anonymous, randomly generated id. No name, email or usage data is sent.</p>' },
      ],
      sources: [
        { name: 'Android Accessibility Help – Turn on accessibility services', url: 'https://support.google.com/accessibility/android/answer/6006564' },
        { name: 'Basta! source code on GitHub', url: 'https://github.com/jose99segura/ReelBlocker' },
      ],
    },
  },

  // Privacy policy section for /privacy.html (one section per language on that page).
  policy: {
    h1: 'Privacy policy',
    updated: 'Last updated: 2 December 2026',
    html: `<h3>In one sentence</h3>
<p>Basta! detects Reels and Shorts <strong>entirely on your device</strong>: it has no user accounts, no analytics, no advertising, and it never sends what you see or do in other apps anywhere.</p>
<h3>What the app does</h3>
<p>Basta! detects when you open Instagram Reels, YouTube Shorts, the TikTok feed or Facebook Reels and triggers the system Back action (on TikTok, it opens your profile) to take you out. It uses Android’s Accessibility Service, the only Android API that reveals which screen of another app is visible.</p>
<h3>What it reads</h3>
<p>While the service is on, Android delivers accessibility events from Instagram, YouTube (including ReVanced/Vanced builds), TikTok and Facebook. For each event the app:</p>
<ul>
<li>reads the <em>resource-ids</em> of visible interface elements (strings such as <code>clips_viewer_view_pager</code>) to recognise the Reels or Shorts viewer;</li>
<li>on Facebook, which hides those ids, checks whether the accessibility label of a visible full-screen element contains the word “reel”; on TikTok it looks up the label of the “Profile” button to take you there;</li>
<li>checks the name of the active screen (for example <code>InstagramMainActivity</code>) to tell contexts like direct messages apart from the feed.</li>
</ul>
<p>These values are compared in memory at that moment and discarded. The app <strong>does not</strong> store, log or transmit message content, post text, names, images or any other personal information from those apps.</p>
<h3>What it stores on your device</h3>
<ul>
<li>Daily counts of blocked Reels/Shorts (numbers only), your streak, your mascot collection and your settings.</li>
<li>Whether you have Pro and, if so, the date of purchase (to show the Founder badge).</li>
</ul>
<p>This data stays on the phone. If you have Android backup enabled, it is included in your own Google account backup so your progress survives a phone change. Uninstalling the app deletes it.</p>
<h3>Network use</h3>
<p>Blocking works offline. The app connects to the internet only for purchases: Pro is sold through <strong>Google Play Billing</strong>, and <strong>RevenueCat</strong> (a purchase-validation service) receives the purchase receipt and an anonymous, randomly generated app user id to confirm that Pro is active. No name, email or usage data is sent. See <a href="https://www.revenuecat.com/privacy" rel="noopener">RevenueCat’s privacy policy</a> and <a href="https://policies.google.com/privacy" rel="noopener">Google’s</a>.</p>
<h3>Permissions</h3>
<ul>
<li><code>BIND_ACCESSIBILITY_SERVICE</code> – to detect the short-video screens. You switch it on yourself in Settings → Accessibility.</li>
<li><code>REQUEST_IGNORE_BATTERY_OPTIMIZATIONS</code> – optional, so Android does not stop the service in the background.</li>
<li><code>INTERNET</code> – only for Pro purchases, as described above.</li>
<li><code>POST_NOTIFICATIONS</code> – to warn you if protection stops working (for example, if the service was switched off).</li>
<li>Targeted package queries for Instagram, YouTube, TikTok and Facebook – to show a switch for each installed app. <code>QUERY_ALL_PACKAGES</code> is not requested.</li>
</ul>
<h3>This website</h3>
<p>bastareels.com sets no cookies. It may use <strong>Umami</strong>, a self-hosted, cookieless analytics tool, to count page views and clicks on the Google Play button. Umami stores no IP addresses and creates no profile of you; visits are counted with a daily-rotating anonymous hash. Like any web server, ours keeps technical access logs (IP address, date, requested page, browser) for security and troubleshooting; they are rotated automatically and deleted within 30 days. The site is hosted on our own server at OVH.</p>
<h3>Who is responsible and your rights</h3>
<p>The controller is Jose Segura, an independent developer in Spain (contact: <a href="mailto:senaprojectai@gmail.com">senaprojectai@gmail.com</a>). The app processes almost no personal data; the purchase receipt and anonymous id are processed to provide the Pro you bought (performance of a contract), and website logs on the basis of legitimate interest in keeping the site secure. RevenueCat and Google may process purchase data outside the EU under their own safeguards (such as Standard Contractual Clauses). You can ask for access, correction or deletion of any data we hold by email, and you have the right to complain to the Spanish Data Protection Agency (AEPD, <a href="https://www.aepd.es" rel="noopener">www.aepd.es</a>) or your local authority.</p>
<h3>Children</h3>
<p>The app is not directed at children under 13 and collects no sensitive data.</p>
<h3>Changes and contact</h3>
<p>Changes are published at this same address with a new date. Questions: <a href="mailto:senaprojectai@gmail.com">senaprojectai@gmail.com</a>. Source code: <a href="https://github.com/jose99segura/ReelBlocker" rel="noopener">github.com/jose99segura/ReelBlocker</a>.</p>`,
  },

  about: {
    slug: 'about',
    title: 'About Basta! and its developer',
    description: 'Basta! is made by Jose Segura, an independent Android developer in Spain. Why it exists, how it is funded and how to get in touch.',
    h1: 'Made by one person, in Spain',
    html: `<p>Hi, I am <strong>Jose Segura</strong>, an independent Android developer based in Spain, and Basta! is my app. There is no company behind it, no investors and no growth team: one person who designs, codes, tests on real phones and answers every email.</p>
<p>I built Basta! in 2026 for a simple reason. Deleting Instagram or YouTube was not realistic: I needed messages, tutorials and the people on them. What I did not need was the part designed so that I would never stop scrolling. Android had timers and reminders, but nothing that simply closed Reels and left the rest alone. So I made it.</p>
<h2>How I decide what Basta! does</h2>
<ul>
<li><strong>The core is never paywalled.</strong> Blocking Reels, Shorts and TikTok is free, without ads, and will stay that way.</li>
<li><strong>No account, no tracking.</strong> If a feature would need your data on a server, it does not get built.</li>
<li><strong>Honest about limits.</strong> Android does not let any app hide the Reels button, so there is a brief flash before Basta! closes it. When Instagram changes, detection can break until an update ships.</li>
</ul>
<h2>How it is funded</h2>
<p>By Pro. Until 14 January 2027 Pro is a one-time €5.99 Founder Edition; from 15 January 2027 it is €19.99/year or €2.99/month (subscription only, no lifetime plan). That money pays for keeping detection working as Instagram, YouTube and TikTok change, and for new mascot species.</p>
<h2>Get in touch</h2>
<p>Bugs, ideas, press: <a href="mailto:senaprojectai@gmail.com">senaprojectai@gmail.com</a>. The source code is public on <a href="https://github.com/jose99segura/ReelBlocker" rel="noopener">GitHub</a>.</p>`,
    factsTitle: 'Basta! in numbers',
    facts: [
      ['First release', '2026'],
      ['Downloads', '1,000+ on Google Play'],
      ['Rating', '4.7 / 5 (18 ratings)'],
      ['Languages', 'English, Spanish, French, German, Italian, Portuguese'],
      ['Platform', 'Android 7.0 or later'],
      ['Package', '<code>app.reelblocker</code>'],
    ],
  },
};
