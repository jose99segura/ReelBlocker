// Portuguese content (Brazilian spelling). Same shape as en.mjs.
export default {
  lang: 'pt',
  locale: 'pt_BR',
  name: 'Português',

  ui: {
    skip: 'Pular para o conteúdo',
    home: 'início',
    menu: 'Menu principal',
    nav: { how: 'Como funciona', pricing: 'Preços', guides: 'Guias', faq: 'Perguntas' },
    langLabel: 'Mudar idioma',
    playTop: 'DISPONÍVEL NO',
    iosNote: 'Tem iPhone? Por enquanto o Basta! é só para Android.',
    footerTagline: 'Fecha Reels, Shorts e TikTok sozinho. O resto dos seus apps continua igual.',
    guidesTitle: 'Guias',
    about: 'Sobre o desenvolvedor',
    privacy: 'Política de privacidade',
    source: 'Código-fonte',
    contact: 'Contato',
    madeIn: 'Feito na Espanha por um desenvolvedor independente',
    ogAlt: 'Basta! – o app para Android que fecha Reels e Shorts por você',
    by: 'Por',
    updated: 'Atualizado em',
    updatedDate: '2 de dezembro de 2026',
    shortAnswer: 'Resposta rápida',
    tocTitle: 'Nesta página',
    faqTitle: 'Perguntas frequentes',
    sourcesTitle: 'Fontes',
    moreGuides: 'Mais guias',
    ctaBoxTitle: 'Quer que isso aconteça sozinho?',
    ctaBoxText: 'O Basta! fecha o feed de vídeos curtos no instante em que ele abre. Grátis, sem conta.',
    founderHero: 'Oferta Founder: Pro por 5,99 € uma única vez, seu para sempre. Termina em 14 de janeiro de 2027.',
    currencyNote: 'Preços em euros; o Google Play mostra o preço na sua moeda local.',
    disclaimer: 'O Basta! não é afiliado à Meta, ao Google nem à ByteDance. Instagram, YouTube, TikTok, Google Play e seus logotipos são marcas registradas de seus respectivos donos.',
    accessLink: 'Por que o Basta! precisa da permissão de acessibilidade →',
    guidesCrumb: 'Guias',
    iosTitle: 'Tem iPhone?',
    iosText: 'O Basta! é só para Android: o iOS não permite esse tipo de detecção de tela. No iPhone, a opção nativa mais próxima é Tempo de Uso → Limites de Apps. Também tem um celular Android? Abra bastareels.com nele.',
    notFound: 'Esta página não existe. Escolha seu idioma:',
  },

  home: {
    title: 'Basta! – Bloqueie Reels do Instagram e Shorts no Android',
    description:
      'App grátis para Android que fecha os Reels do Instagram, os Shorts do YouTube e o feed do TikTok assim que você abre. DMs, feed e busca seguem funcionando.',
    hero: {
      eyebrow: 'Para Android · Grátis',
      h1: 'Abra o Instagram. <span class="hl">Os Reels se fecham sozinhos.</span>',
      sub: 'O Basta! percebe quando você cai nos Reels, nos Shorts ou no feed do TikTok e te tira de lá na hora. Mensagens, feed e busca continuam funcionando. Só a rolagem infinita vai embora.',
      rating: '4,7★ com 18 avaliações no Google Play · mais de 1.000 downloads',
      chips: ['Grátis para sempre', 'Sem anúncios', 'Sem conta', 'Sem senha do Instagram'],
      demo: {
        aria: 'Animação: alguém abre os Reels no Instagram e o Basta! leva a pessoa de volta ao feed em menos de um segundo.',
        toast: 'Basta!',
        caption: 'Na prática: você toca em Reels e, em menos de um segundo, já está de volta ao seu feed.',
      },
    },
    answer: {
      h2: 'O que é o Basta!?',
      text: '<strong>O Basta! é um app grátis para Android que sai automaticamente dos Reels do Instagram, dos Shorts do YouTube e do feed do TikTok assim que você os abre</strong>, sem bloquear o resto desses apps. Ele usa o serviço de acessibilidade do Android para reconhecer a tela de vídeos curtos e apertar Voltar por você, tudo dentro do seu celular. Foi criado como ferramenta assistiva para pessoas com TDAH, ansiedade ou dificuldade de parar depois que começam a rolar. É feito por Jose Segura, um desenvolvedor independente na Espanha.',
    },
    problem: {
      h2: 'Vídeos curtos são feitos para você nunca chegar ao fim',
      text: 'Cada vídeo dura segundos, o próximo já está carregando e a página não tem fim. Esse design é proposital. Força de vontade é uma ferramenta fraca contra ele; um freio que age sozinho é uma ferramenta forte.',
      stats: [
        {
          value: '200 bilhões',
          label: 'de visualizações de Shorts do YouTube <strong>por dia</strong>, em média.',
          source: 'Neal Mohan, CEO do YouTube, Cannes Lions 2025',
          url: 'https://blog.youtube/news-and-events/neal-mohan-cannes-2025/',
        },
        {
          value: '2 h 21 min',
          label: 'é o tempo médio diário que um usuário de internet passa nas redes sociais.',
          source: 'DataReportal, Digital 2025',
          url: 'https://datareportal.com/reports/digital-2025-global-overview-report',
        },
        {
          value: '71 estudos',
          label: 'analisados: mais uso de vídeos curtos esteve associado a <strong>pior atenção e menos autocontrole</strong> (correlação, não prova de causa).',
          source: 'Nguyen et al., Psychological Bulletin, 2025',
          url: 'https://doi.org/10.1037/bul0000498',
        },
      ],
    },
    steps: {
      h2: 'Como funciona, em três passos',
      items: [
        { t: 'Instale o Basta!', d: 'Grátis no Google Play. Sem cadastro, sem e-mail, nada para configurar antes.' },
        { t: 'Ative o serviço', d: 'O app leva você até <em>Configurações → Acessibilidade → Basta!</em> e até o ajuste de bateria, para o Android não interrompê-lo. Dois toques, explicados na tela.' },
        { t: 'Use seus apps normalmente', d: 'Abra o Instagram, o YouTube ou o TikTok. Assim que aparecerem os Reels, os Shorts ou o feed Para Você, o Basta! aperta Voltar por você, em menos de um segundo.' },
      ],
    },
    mascot: {
      h2: 'A cada dia sem Reels, seu mascote cresce',
      text: 'Só bloquear parece castigo. Por isso o Basta! dá algo em troca: uma sequência diária e um companheiro que nasce de um ovo e vai crescendo enquanto sua proteção estiver ligada. No dia 21, quando um novo hábito costuma se firmar, ele se forma, entra para a sua coleção e aparece um novo ovo de outra espécie.',
      stages: ['Ovo', 'Rachando', 'Filhote', 'Adulto'],
      days: ['Dia 0', 'Dia 3', 'Dia 8', 'Dia 21'],
      stageAlt: ['Ovo de dragão, dia 0', 'Ovo de dragão rachando, dia 3', 'Dragão filhote, dia 8', 'Dragão adulto, dia 21'],
      speciesTitle: 'Colecione as cinco espécies',
      speciesNames: ['Clássica', 'Dragão', 'Tartaruga', 'Lobo', 'Coruja'],
      note: 'Clássica e Dragão são grátis. Tartaruga, Lobo, Coruja e todas as espécies que chegarem em futuras atualizações vêm com o Pro.',
    },
    who: {
      h2: 'Para quem é o Basta!',
      intro: 'O Basta! está declarado no Google Play como ferramenta de acessibilidade: ele existe para ajudar quem tem dificuldade real de parar de rolar vídeos curtos.',
      items: [
        { t: 'Pessoas com TDAH', d: 'Vídeos infinitos, sempre novos e de poucos segundos são o formato mais difícil de largar. O Basta! tira de você a decisão justamente no momento em que ela é mais difícil.' },
        { t: 'Ansiedade e rolagem de madrugada', d: 'Se rolar o feed é seu jeito de desligar a cabeça e você acaba num loop de Shorts às 2 da manhã, um freio automático funciona quando você está cansado demais para usar um.' },
        { t: 'Quem quer o app, não o feed', d: 'Você precisa do Instagram para as mensagens ou do YouTube para os tutoriais. Apagar os apps não é realista. Tirar a parte que te prende, sim.' },
      ],
    },
    privacy: {
      h2: 'Privado por design, não por promessa',
      text: 'Uma permissão de acessibilidade é um pedido grande, por isso o Basta! foi feito para precisar o mínimo possível da sua confiança.',
      items: [
        { t: 'Sem conta', d: 'Sem cadastro, sem e-mail, sem perfil. Abriu o app, já funciona.' },
        { t: 'Sem senha do Instagram', d: 'O Basta! funciona dentro dos apps de verdade que você já usa. Você nunca faz login em nada por meio dele.' },
        { t: 'Nada sai do seu celular', d: 'A detecção acontece no próprio aparelho. Ele nunca lê suas mensagens, posts ou fotos, e o app não tem análises de uso nem anúncios.' },
      ],
      footnote: 'O app só se conecta à internet para processar uma compra do Pro pelo Google Play (validada pelo RevenueCat). O código é público no <a href="https://github.com/jose99segura/ReelBlocker" rel="noopener">GitHub</a>. Detalhes na <a href="/privacy.html#pt">política de privacidade</a>.',
    },
    pricing: {
      h2: 'O essencial é grátis. Pro se você quiser mais.',
      intro: 'Bloquear Reels, Shorts e TikTok é grátis, sem limite de tempo e sem anúncios, e vai continuar assim. O Pro traz extras para quem quer ir além.',
      free: {
        title: 'Grátis',
        price: '0 €',
        sub: 'para sempre',
        items: [
          'Saída automática dos Reels do Instagram, dos Shorts do YouTube e do feed do TikTok',
          'Funciona com ReVanced, ReVanced Extended e Vanced',
          'Sequência diária e um mascote que evolui',
          'Duas espécies colecionáveis: Clássica e Dragão',
          'Bloqueios de hoje, gráfico de 7 dias e seu recorde',
          'Backup na sua conta do Google',
        ],
      },
      pro: {
        badge: 'Edição Founder',
        title: 'Pro',
        price: '5,99 € uma vez',
        sub: 'até 14/01/2027 – Pro para sempre',
        items: [
          'Bloqueie também os Reels do Facebook',
          'Mais três espécies, e todas as que vierem',
          'Pausas curtas diárias sem perder a sequência',
          'Permita Reels que amigos mandam por DM',
          'Bloqueie Stories ou um app inteiro, se quiser',
          'Estatísticas avançadas e widget na tela inicial',
        ],
      },
      founder:
        '<strong>Um prazo honesto.</strong> Até 14 de janeiro de 2027, o Pro custa 5,99 € uma única vez e é seu para sempre como Founder. A partir de 15 de janeiro de 2027, o preço passa a ser 19,99 €/ano ou 3,99 €/mês (só assinatura, sem compra vitalícia). Founders nunca pagam de novo. Nesse dia chega uma versão nova e completa, com novas criaturas e recursos sociais para combater a dopamina.',
    },
    compare: {
      h2: 'Por que ele funciona dentro dos apps de verdade',
      intro: 'Muitos apps de “redes sociais sem Reels” abrem as versões web do Instagram ou do YouTube dentro do próprio navegador. Isso pode funcionar, mas tem suas desvantagens. O Basta! segue o caminho oposto.',
      cols: ['', 'Basta!', 'Apps baseados em navegador'],
      rows: [
        ['Usa os apps oficiais do Instagram, YouTube e TikTok', '✓ Sim', 'Não, uma versão web dentro do app deles'],
        ['Pede sua senha do Instagram', '✓ Nunca', 'Geralmente, para entrar de novo'],
        ['Notificações, DMs, envio de fotos', '✓ Normal', 'Muitas vezes limitados'],
        ['Precisa de conta', '✓ Não', 'Muitas vezes'],
        ['Preço do bloqueio básico', '✓ Grátis', 'Muitas vezes por assinatura'],
      ],
      note: 'Esta é uma comparação geral entre duas abordagens, não uma avaliação de nenhum app específico. Cada uma tem seu lugar: os apps baseados em navegador também funcionam no iPhone; o Basta!, não.',
    },
    faq: {
      h2: 'Perguntas frequentes',
      items: [
        { q: 'O Basta! bloqueia o Instagram ou o YouTube por completo?', a: '<p>Não. Só a parte de vídeos curtos é fechada: Reels do Instagram, Shorts do YouTube e o feed Para Você do TikTok. Mensagens, feed, busca, Stories e os vídeos normais do YouTube continuam funcionando. Se você quiser cortar um app de vez, o Pro tem uma opção de “bloquear o app inteiro”, por app.</p>' },
        { q: 'Por que ele precisa da permissão de acessibilidade?', a: '<p>É o único recurso do Android que permite a um app saber qual tela de outro app está aberta. Sem ela, o Basta! não conseguiria diferenciar o visualizador de Reels do seu feed normal. Ele usa a permissão para uma única coisa: reconhecer a tela de vídeos curtos e apertar Voltar.</p>' },
        { q: 'O Basta! consegue ler minhas mensagens?', a: '<p>Não. Ele procura o nome técnico do visualizador de vídeos curtos (por exemplo <code>clips_viewer_view_pager</code> no Instagram), compara na memória e descarta. Ele não guarda nem envia conteúdo de mensagens, posts, fotos ou nomes. O app não tem análises de uso.</p>' },
        { q: 'É grátis mesmo?', a: '<p>Sim. Bloquear Reels, Shorts e TikTok, a sequência, o mascote e duas espécies são grátis, sem limite de tempo e sem anúncios. O Pro é opcional e acrescenta Reels do Facebook, mais espécies, pausas, Reels por DM e mais.</p>' },
        { q: 'O que muda em 15 de janeiro de 2027?', a: '<p>O Pro deixa de ser vendido como Edição Founder por 5,99 € em pagamento único e passa a custar 19,99 €/ano ou 3,99 €/mês (só assinatura, sem compra vitalícia). Quem comprou antes mantém o Pro para sempre. Os recursos grátis não mudam.</p>' },
        { q: 'Funciona em Samsung, Xiaomi, Huawei ou OnePlus?', a: '<p>Sim, em qualquer celular com Android 7.0 ou mais recente. Algumas marcas fecham serviços em segundo plano de forma agressiva, então deixe o Basta! rodar sem restrições de bateria e, na Xiaomi, Huawei ou Oppo, ative a <em>Inicialização automática</em>. O app te guia nisso.</p>' },
        { q: 'Funciona com o YouTube ReVanced ou Vanced?', a: '<p>Sim. ReVanced, ReVanced Extended e Vanced são reconhecidos como YouTube, então os Shorts também são bloqueados neles.</p>' },
        { q: 'Ainda dá para ver um Reel que um amigo me mandou?', a: '<p>Com o Pro, você pode permitir os Reels abertos a partir de mensagens diretas: o Reel do seu amigo toca, e o feed infinito continua fechado.</p>' },
        { q: 'Existe versão para iPhone?', a: '<p>Não. O Basta! depende de um recurso do Android que o iOS não oferece, por isso é só para Android.</p>' },
        { q: 'E se o Instagram ou o YouTube mudarem o app?', a: '<p>A detecção é atualizada junto com novas versões do app quando um layout muda. Se algo escapar, escreva para <a href="mailto:senaprojectai@gmail.com">senaprojectai@gmail.com</a>; as correções chegam nas atualizações do app.</p>' },
      ],
    },
    final: {
      h2: 'Recupere suas noites',
      text: 'Instale o Basta!, ative uma vez e, da próxima vez que seu dedo for direto para os Reels, ele não vai chegar longe.',
    },
  },

  guides: {
    instagram: {
      slug: 'bloquear-reels-instagram-android',
      navTitle: 'Como bloquear Reels do Instagram no Android',
      cardText: 'O Instagram não tem uma opção para isso. Veja o que realmente funciona, mantendo suas DMs.',
      title: 'Como bloquear Reels do Instagram no Android (guia 2026)',
      description:
        'O Instagram não deixa desativar os Reels. Comparamos todos os métodos que funcionam no Android em 2026 e mostramos como tirar os Reels mantendo suas DMs.',
      h1: 'Como bloquear Reels do Instagram no Android',
      readTime: '6 min de leitura',
      about: 'Reels do Instagram',
      answer:
        'Para bloquear os Reels do Instagram no Android, use um app que detecta a tela dos Reels e sai dela sozinho, porque o Instagram <strong>não tem nenhuma configuração para desativar os Reels</strong>, nem no Android nem em lugar nenhum. Instale o <strong>Basta!</strong> (grátis), ative-o em <em>Configurações → Acessibilidade</em> e, toda vez que os Reels abrirem, você volta ao feed em menos de um segundo, enquanto DMs, Stories e busca continuam funcionando.',
      ctaAfter: 1,
      sections: [
        {
          h2: 'Dá para desativar os Reels nas configurações do Instagram?',
          html: `<p>Não. Em dezembro de 2026, o Instagram não oferece nenhuma opção para esconder a aba Reels nem para impedir que Reels apareçam no seu feed. As configurações que parecem relacionadas fazem outra coisa:</p>
<ul>
<li><strong>“Não tenho interesse”</strong> em um Reel só muda quais Reels você vê, não se você vê Reels.</li>
<li><strong>Limite diário</strong> (nas configurações de gerenciamento de tempo do Instagram) mostra um lembrete depois de um tempo definido. Dá para fechar com um toque, e ele conta o Instagram inteiro, não só os Reels.</li>
<li><strong>Controle de conteúdo sensível</strong> filtra assuntos. Os Reels continuam lá.</li>
</ul>
<p>Então, se você quer tirar os Reels do Instagram sem deixar de usar o app, a solução tem que vir de fora dele.</p>`,
        },
        {
          h2: 'Bloqueie os Reels automaticamente com o Basta! (recomendado)',
          html: `<p>O Basta! fica de olho em uma única coisa: o visualizador de Reels. Quando ele aparece, o app aperta o botão Voltar do Android por você. Todo o resto do Instagram fica exatamente como está.</p>
<ol class="steps-list">
<li><strong>Instale o Basta!</strong> pelo Google Play. É grátis e não precisa de conta.</li>
<li><strong>Ative o serviço.</strong> O app abre <em>Configurações → Acessibilidade → Apps instalados → Basta!</em>. Ative e confirme.</li>
<li><strong>Tire as restrições de bateria.</strong> Deixe o Basta! rodar em segundo plano sem otimização, para o Android não interrompê-lo durante a noite. Na Xiaomi, Huawei e Oppo, ative também a <em>Inicialização automática</em>.</li>
<li><strong>Confira a chave do Instagram</strong> nas configurações do Basta! (ela vem ligada por padrão).</li>
<li><strong>Teste:</strong> abra o Instagram e toque na aba Reels. Em menos de um segundo você está de volta ao feed.</li>
</ol>
<p>Ele também pega Reels abertos pela grade do Explorar ou por um post do seu feed. Com o Pro, você pode permitir os Reels que amigos mandam por DM, e também bloquear os Stories ou o app inteiro, se quiser uma configuração mais rígida.</p>`,
        },
        {
          h2: 'Outros métodos, e seus poréns',
          html: `<table class="mini"><thead><tr><th scope="col">Método</th><th scope="col">Tira os Reels?</th><th scope="col">Porém</th></tr></thead><tbody>
<tr><th scope="row">Instagram no navegador (instagram.com)</th><td>Em boa parte, os Reels ficam menos visíveis</td><td>Lento, pode desconectar sua conta de vez em quando, DMs piores e sem notificações de verdade</td></tr>
<tr><th scope="row">Extensões de navegador que escondem os Reels</th><td>Sim, mas só no site</td><td>Funcionam no Firefox ou Chrome do computador, não no app para Android</td></tr>
<tr><th scope="row">Instalar uma versão antiga do Instagram (APK)</th><td>Por um tempo</td><td>Fonte insegura, sem atualizações de segurança, e o Instagram acaba forçando a atualização</td></tr>
<tr><th scope="row">Timer do Bem-estar digital do Android</th><td>Não</td><td>Limita o Instagram inteiro, não só os Reels</td></tr>
<tr><th scope="row">Apagar o Instagram</th><td>Sim</td><td>Você também perde mensagens, amigos e grupos</td></tr>
</tbody></table>
<p>Para a maioria das pessoas, a escolha é clara: manter o app de verdade e tirar só a parte feita para você não parar de rolar.</p>`,
        },
        {
          h2: 'É seguro dar permissão de acessibilidade a um app?',
          html: `<p>É uma pergunta justa. A permissão de acessibilidade deixa um app ver o que está na tela, e é exatamente por isso que o Android pede que você a ative manualmente. Três coisas para verificar em qualquer app que peça essa permissão:</p>
<ul>
<li><strong>Ele precisa de internet para a função principal?</strong> O Basta! detecta os Reels inteiramente no celular; só se conecta para processar uma compra do Pro.</li>
<li><strong>Ele pede para você entrar no Instagram?</strong> O Basta! nunca pede.</li>
<li><strong>O código pode ser auditado?</strong> O código do Basta! é <a href="https://github.com/jose99segura/ReelBlocker" rel="noopener">público no GitHub</a>.</li>
</ul>
<p>O Basta! também está formalmente declarado no Google Play como ferramenta de acessibilidade, o que significa que o uso que ele faz da permissão é revisado com base nessa finalidade.</p>`,
        },
        {
          h2: 'Se os Reels ainda abrirem',
          html: `<ul>
<li><strong>O serviço se desligou sozinho:</strong> às vezes o Android desativa serviços de acessibilidade depois de uma atualização ou de um travamento. Ative de novo em <em>Configurações → Acessibilidade</em>; o Basta! mostra um aviso na tela inicial dele quando isso acontece.</li>
<li><strong>A economia de bateria fechou o app:</strong> deixe o uso de bateria do Basta! como <em>Sem restrições</em> e ative a Inicialização automática na Xiaomi/Huawei/Oppo.</li>
<li><strong>O Instagram acabou de atualizar:</strong> um redesign pode mudar a tela dos Reels. Atualize o Basta! e, se continuar, escreva para <a href="mailto:senaprojectai@gmail.com">senaprojectai@gmail.com</a>.</li>
</ul>`,
        },
      ],
      howto: {
        name: 'Bloquear Reels do Instagram no Android com o Basta!',
        anchor: 2,
        steps: [
          { name: 'Instale o Basta!', text: 'Instale o Basta! de graça pelo Google Play. Não precisa de conta.' },
          { name: 'Ative o serviço de acessibilidade', text: 'Abra Configurações → Acessibilidade → Apps instalados → Basta! e ative.' },
          { name: 'Tire as restrições de bateria', text: 'Deixe o uso de bateria do Basta! sem restrições; na Xiaomi, Huawei e Oppo, ative também a Inicialização automática.' },
          { name: 'Abra o Instagram', text: 'Toque na aba Reels. O Basta! leva você de volta ao feed em menos de um segundo.' },
        ],
      },
      faq: [
        { q: 'Dá para esconder a aba Reels no Instagram?', a: '<p>Não, o Instagram não deixa esconder nem mover a aba Reels. O Basta! também não consegue esconder o botão (o Android não permite isso sem root), mas fecha os Reels no instante em que você toca nele.</p>' },
        { q: 'Vou continuar recebendo os Reels que meus amigos mandam?', a: '<p>Sim. As mensagens funcionam normalmente. Com o Basta! Pro, você também pode deixar tocar os Reels abertos a partir de uma DM.</p>' },
        { q: 'Bloquear os Reels também bloqueia os Stories?', a: '<p>Não, os Stories continuam funcionando, a menos que você escolha bloqueá-los também (uma opção do Pro).</p>' },
        { q: 'Funciona no iPhone?', a: '<p>Não. O Basta! é só para Android, porque o iOS não permite esse tipo de detecção de tela.</p>' },
      ],
      sources: [
        { name: 'Central de Ajuda do Instagram – Gerenciamento de tempo', url: 'https://help.instagram.com/195902884574087' },
        { name: 'Ajuda de Acessibilidade do Android – Ativar serviços de acessibilidade', url: 'https://support.google.com/accessibility/android/answer/6006564?hl=pt-BR' },
      ],
    },

    youtube: {
      slug: 'desativar-shorts-youtube-android',
      navTitle: 'Como desativar os Shorts do YouTube no Android',
      cardText: 'O truque do “Não tenho interesse” dura só 30 dias. Um jeito permanente que mantém os vídeos normais.',
      title: 'Como desativar Shorts do YouTube no Android de vez (2026)',
      description:
        'O único jeito permanente de desativar os Shorts do YouTube no Android: grátis, sem root, e os vídeos normais ficam. E por que “Não tenho interesse” dura pouco.',
      h1: 'Como desativar os Shorts do YouTube no Android',
      readTime: '6 min de leitura',
      about: 'YouTube Shorts',
      answer:
        'Para desativar os Shorts do YouTube de vez no Android, instale o <strong>Basta!</strong> (grátis), porque o YouTube <strong>não tem nenhuma configuração permanente para desligar os Shorts</strong>: tocar em “Não tenho interesse” na seção de Shorts só a esconde por uns 30 dias, e o timer dos Shorts pode ser dispensado. O Basta! detecta o player dos Shorts e sai dele em menos de um segundo, enquanto vídeos normais, busca e inscrições continuam funcionando.',
      ctaAfter: 1,
      sections: [
        {
          h2: 'O que o YouTube deixa você fazer com os Shorts',
          html: `<ul>
<li><strong>“Não tenho interesse” / o ✕ na seção de Shorts</strong> esconde os Shorts da sua página inicial por cerca de 30 dias. Depois eles voltam, e a aba Shorts continua lá.</li>
<li><strong>Timer do feed de Shorts</strong> (<em>Configurações → Geral</em>, sendo liberado desde o fim de 2025) permite definir um limite diário para rolar o feed de Shorts. Quando o tempo acaba, aparece um lembrete que você pode dispensar.</li>
<li><strong>Pausar o histórico de exibição</strong> deixa as recomendações menos personalizadas, o que pode reduzir os Shorts na página inicial. Não remove a aba Shorts.</li>
</ul>
<p>Nenhuma dessas opções é permanente, e nenhuma te para quando você já está dentro do player dos Shorts.</p>`,
        },
        {
          h2: 'Bloqueie os Shorts de vez com o Basta!',
          html: `<ol class="steps-list">
<li><strong>Instale o Basta!</strong> pelo Google Play. Grátis, sem conta.</li>
<li><strong>Ative o serviço</strong> em <em>Configurações → Acessibilidade → Apps instalados → Basta!</em>.</li>
<li><strong>Deixe o uso de bateria como Sem restrições</strong> para o Android não interrompê-lo em segundo plano (e ative a Inicialização automática na Xiaomi, Huawei e Oppo).</li>
<li><strong>Abra o YouTube e toque em Shorts.</strong> Em menos de um segundo você volta para onde estava.</li>
</ol>
<p>Funciona onde quer que o player dos Shorts abra: na aba Shorts, na seção da página inicial, na página de um canal ou em um link. Vídeos normais, inclusive os verticais que você abre como vídeo comum, não são afetados.</p>
<p>O Basta! também reconhece o <strong>YouTube ReVanced, ReVanced Extended e Vanced</strong> como YouTube, então os Shorts continuam bloqueados se você usar uma dessas versões.</p>`,
        },
        {
          h2: 'Outros métodos comparados',
          html: `<table class="mini"><thead><tr><th scope="col">Método</th><th scope="col">É permanente?</th><th scope="col">Porém</th></tr></thead><tbody>
<tr><th scope="row">“Não tenho interesse” na seção de Shorts</th><td>Não, uns 30 dias</td><td>A aba Shorts fica; a seção volta</td></tr>
<tr><th scope="row">Timer dos Shorts do YouTube</th><td>Sim, como lembrete</td><td>Dá para dispensar; só conta o feed de Shorts</td></tr>
<tr><th scope="row">YouTube no navegador + extensão</th><td>Sim, no computador</td><td>Extensões não rodam no app para Android</td></tr>
<tr><th scope="row">Apps do YouTube modificados com Shorts ocultos</th><td>Em boa parte</td><td>Versões não oficiais, contra os termos do YouTube, exigem atualização manual</td></tr>
<tr><th scope="row">Basta!</th><td>Sim</td><td>Só Android; precisa da permissão de acessibilidade</td></tr>
</tbody></table>`,
        },
        {
          h2: 'Impedir que o YouTube abra nos Shorts, ou ver um Short como vídeo normal',
          html: `<p>Muitas vezes você cai nos Shorts sem procurar: o YouTube abre na aba Shorts, uma notificação leva direto a um ou alguém manda um link <code>youtube.com/shorts/…</code>. O app oficial não tem nenhuma configuração para evitar isso.</p>
<ul>
<li><strong>Com o Basta! ativado não importa por onde você entrou</strong>: assim que o player dos Shorts abre, o Basta! sai dele e você volta à tela inicial ou ao ponto em que estava.</li>
<li><strong>Para ver um Short específico como vídeo normal</strong>, abra-o no navegador e troque <code>/shorts/</code> por <code>/watch?v=</code> no endereço. Ele toca no player clássico, com barra de progresso e sem pular para o próximo Short. Funciona principalmente no navegador do computador; o app do YouTube pode reabri-lo como Short.</li>
</ul>`,
        },
        {
          h2: 'Crianças e adolescentes',
          html: `<p>Para o celular de uma criança, o <strong>YouTube Kids</strong> e as contas do Google supervisionadas dão mais controle aos pais, e o Family Link pode definir limites de tempo. O Basta! foi pensado para quem quer se segurar sozinho, não como ferramenta de controle parental: quem estiver com o celular pode desligá-lo. Mas, para um adolescente que quer ajuda para diminuir, ele funciona bem, porque tira os Shorts sem tirar o YouTube.</p>`,
        },
        {
          h2: 'Se os Shorts ainda tocarem',
          html: `<ul>
<li>Verifique se o serviço do Basta! continua ativo em <em>Configurações → Acessibilidade</em> (o app avisa se não estiver).</li>
<li>Confira se o uso de bateria do Basta! está como <em>Sem restrições</em>.</li>
<li>Depois de uma grande atualização do YouTube, atualize o Basta! também. Se algum Short ainda passar, escreva para <a href="mailto:senaprojectai@gmail.com">senaprojectai@gmail.com</a>.</li>
</ul>`,
        },
      ],
      howto: {
        name: 'Desativar os Shorts do YouTube no Android com o Basta!',
        anchor: 2,
        steps: [
          { name: 'Instale o Basta!', text: 'Instale o Basta! de graça pelo Google Play.' },
          { name: 'Ative o serviço de acessibilidade', text: 'Vá em Configurações → Acessibilidade → Apps instalados → Basta! e ative.' },
          { name: 'Deixe a bateria Sem restrições', text: 'Isso impede que o Android interrompa o Basta! em segundo plano.' },
          { name: 'Abra o YouTube', text: 'Toque em Shorts. O Basta! sai do player dos Shorts em menos de um segundo; os vídeos normais continuam funcionando.' },
        ],
      },
      faq: [
        { q: 'Dá para tirar o botão Shorts do YouTube?', a: '<p>Não no app oficial. O Basta! também não consegue remover o botão, mas, toque onde tocar, o player dos Shorts fecha na hora.</p>' },
        { q: 'Os vídeos normais continuam funcionando?', a: '<p>Sim. Só o player dos Shorts é fechado. Vídeos comuns, busca, inscrições, playlists e comentários ficam intactos.</p>' },
        { q: 'Como impedir que o YouTube abra nos Shorts?', a: '<p>O app do YouTube não tem uma configuração para isso. Com o Basta! ativado, se o YouTube abrir nos Shorts ou um link levar você a um, o player fecha na hora e você volta à tela inicial ou ao ponto em que estava.</p>' },
        { q: 'Funciona com o YouTube Music?', a: '<p>O Basta! não mexe no YouTube Music, no YouTube Kids nem no YouTube Studio.</p>' },
        { q: 'Bloqueia os Shorts na smart TV?', a: '<p>Não, só no celular ou tablet Android em que o Basta! está instalado.</p>' },
      ],
      sources: [
        { name: 'Ajuda do YouTube – Gerenciar os Shorts no YouTube', url: 'https://support.google.com/youtube/answer/10059070?hl=pt-BR' },
        { name: 'Blog do YouTube – Neal Mohan no Cannes Lions 2025', url: 'https://blog.youtube/news-and-events/neal-mohan-cannes-2025/' },
      ],
    },

    tiktok: {
      slug: 'bloquear-feed-tiktok-android',
      navTitle: 'Como bloquear o feed do TikTok no Android',
      cardText: 'Mantenha o TikTok para mensagens e seus próprios posts, sem cair no Para Você.',
      title: 'Como bloquear o feed Para Você do TikTok no Android (2026)',
      description:
        'O limite de tempo do TikTok é fácil de pular. Como bloquear o feed Para Você no Android e parar de rolar, mantendo mensagens e perfil, ou bloquear o TikTok.',
      h1: 'Como bloquear o feed do TikTok no Android',
      readTime: '5 min de leitura',
      about: 'TikTok',
      answer:
        'Para bloquear o feed do TikTok no Android, instale o <strong>Basta!</strong> (grátis): ele detecta o feed em tela cheia e leva você para o seu perfil, porque o <strong>limite diário de tempo de tela do próprio TikTok pode ser contornado com uma senha ou um toque</strong> e não existe forma de desligar o feed Para Você. Assim você ainda responde mensagens e publica, mas não cai na rolagem. Com o Pro, dá para bloquear o TikTok inteiro.',
      ctaAfter: 1,
      sections: [
        {
          h2: 'O que as configurações do próprio TikTok fazem',
          html: `<ul>
<li><strong>Tempo de tela diário</strong> (<em>Configurações → Tempo de tela</em>) mostra um aviso quando você atinge o limite. Para adultos, dá para estender com um toque ou com uma senha que você mesmo definiu.</li>
<li><strong>Pausas no tempo de tela</strong> lembram você de fazer uma pausa depois de um período de uso contínuo.</li>
<li><strong>Modo restrito</strong> filtra conteúdo; não limita o tempo.</li>
</ul>
<p>Diferente do Instagram ou do YouTube, quase todo o TikTok <em>é</em> o feed. Por isso, bloqueá-lo exige outra abordagem.</p>`,
        },
        {
          h2: 'Bloqueie o feed Para Você com o Basta!',
          html: `<p>No TikTok, apertar Voltar dentro do feed só leva ao vídeo anterior, então o Basta! faz outra coisa: quando o feed de vídeos em tela cheia aparece, ele <strong>leva você ao seu perfil</strong>. A partir dali, mensagens, seus próprios vídeos e as configurações funcionam normalmente.</p>
<ol class="steps-list">
<li><strong>Instale o Basta!</strong> pelo Google Play. Grátis, sem conta.</li>
<li><strong>Ative o serviço</strong> em <em>Configurações → Acessibilidade → Apps instalados → Basta!</em>.</li>
<li><strong>Deixe o uso de bateria como Sem restrições</strong> (e a Inicialização automática na Xiaomi, Huawei, Oppo).</li>
<li><strong>Confira a chave do TikTok</strong> no Basta! e abra o TikTok. Você cai no seu perfil em vez do feed.</li>
</ol>`,
        },
        {
          h2: 'Bloqueie o TikTok por completo',
          html: `<p>Se você prefere nem abrir o TikTok, o Basta! Pro tem a opção <strong>“bloquear o app inteiro”</strong>, por app: sempre que o TikTok vier para o primeiro plano, você é mandado para a tela inicial. Ela vem desligada por padrão e você escolhe app por app.</p>
<p>Os <strong>timers de apps do Bem-estar digital</strong>, nativos do Android, também podem pausar o TikTok depois de um limite diário; dá para desfazer nas configurações, mas é um atrito útil.</p>`,
        },
        {
          h2: 'Outros métodos comparados',
          html: `<table class="mini"><thead><tr><th scope="col">Método</th><th scope="col">Para o feed?</th><th scope="col">Porém</th></tr></thead><tbody>
<tr><th scope="row">Tempo de tela diário do TikTok</th><td>Só um lembrete</td><td>Contornável com um toque ou com sua própria senha</td></tr>
<tr><th scope="row">Timer de app do Bem-estar digital</th><td>Depois do limite</td><td>Tudo ou nada; fácil de desligar</td></tr>
<tr><th scope="row">Desinstalar o TikTok</th><td>Sim</td><td>Você perde as mensagens e o acesso à conta no celular</td></tr>
<tr><th scope="row">Basta!</th><td>Sim, sempre</td><td>Só Android; precisa da permissão de acessibilidade</td></tr>
</tbody></table>`,
        },
      ],
      howto: {
        name: 'Bloquear o feed Para Você do TikTok no Android com o Basta!',
        anchor: 2,
        steps: [
          { name: 'Instale o Basta!', text: 'Instale o Basta! de graça pelo Google Play.' },
          { name: 'Ative o serviço de acessibilidade', text: 'Vá em Configurações → Acessibilidade → Apps instalados → Basta! e ative.' },
          { name: 'Deixe a bateria Sem restrições', text: 'Para o Android não interromper o Basta! em segundo plano.' },
          { name: 'Abra o TikTok', text: 'Quando o feed Para Você aparecer, o Basta! leva você ao seu perfil.' },
        ],
      },
      faq: [
        { q: 'Ainda consigo mandar e ler mensagens no TikTok?', a: '<p>Sim. O Basta! só reage ao feed de vídeos em tela cheia; sua caixa de entrada e seu perfil continuam funcionando.</p>' },
        { q: 'Também bloqueia o TikTok Lite?', a: '<p>O Basta! atua sobre o app principal do TikTok (<code>com.zhiliaoapp.musically</code>). Outras variantes podem não ser detectadas.</p>' },
        { q: 'Bloquear o TikTok é grátis?', a: '<p>Sim, bloquear o feed Para Você faz parte do núcleo grátis. Bloquear o app inteiro é uma opção do Pro.</p>' },
      ],
      sources: [
        { name: 'Suporte do TikTok – Tempo de tela', url: 'https://support.tiktok.com/en/account-and-privacy/account-information/screen-time' },
        { name: 'Ajuda do Android – Gerenciar como você passa o tempo no smartphone (Bem-estar digital)', url: 'https://support.google.com/android/answer/9346420?hl=pt-BR' },
      ],
    },
    youshorts: {
      slug: 'youshorts-xiaomi-o-que-e',
      navTitle: 'O que é o YouShorts no Xiaomi e como remover',
      cardText: 'Aquele ícone que apareceu sozinho não é o YouTube Shorts. O que é e como tirar do seu Xiaomi, Redmi ou POCO.',
      title: 'YouShorts no Xiaomi: o que é e como remover (2026)',
      description:
        'O YouShorts apareceu no seu Xiaomi, Redmi ou POCO? Não é o YouTube Shorts: é um atalho do Mi Video. Como tirar o ícone e desativar, passo a passo.',
      h1: 'O que é o YouShorts no Xiaomi e como remover',
      readTime: '4 min de leitura',
      about: 'YouShorts (Xiaomi Mi Video)',
      answer:
        '<strong>O YouShorts não é um app à parte e não tem nada a ver com o YouTube Shorts</strong>: é um atalho que abre a seção de vídeos curtos do <strong>Mi Video</strong>, o player pré-instalado nos Xiaomi, Redmi e POCO. Para remover, mantenha o ícone pressionado e toque em <em>Remover</em>. Para ele não voltar, desative ou desinstale o Mi Video se o celular permitir. E se o que prende você são os Shorts do YouTube ou os Reels do Instagram, o <strong>Basta!</strong> (grátis) resolve isso.',
      ctaAfter: 3,
      ctaTitle: 'O problema de verdade são os Reels e os Shorts?',
      ctaText: 'O Basta! fecha os Reels do Instagram, os Shorts do YouTube e o feed do TikTok no instante em que abrem. Grátis, sem conta.',
      sections: [
        {
          h2: 'O que é o YouShorts e por que está no seu celular',
          html: `<p>O YouShorts costuma aparecer na tela inicial dos celulares Xiaomi, Redmi e POCO sem que você o tenha instalado. Apesar do nome, <strong>ele não é do Google</strong>: é um atalho para a seção de vídeos curtos do <strong>Mi Video</strong>, o app de vídeo da Xiaomi.</p>
<p>Por isso você não o encontra na lista de apps, e por isso “desinstalar o YouShorts” não funciona como num app normal: por trás dele está o Mi Video.</p>`,
        },
        {
          h2: 'Como tirar o ícone do YouShorts',
          html: `<ol class="steps-list">
<li><strong>Mantenha pressionado o ícone</strong> do YouShorts na tela inicial.</li>
<li><strong>Toque em Remover</strong> (em algumas versões é o sinal − no canto do ícone).</li>
<li><strong>Confirme.</strong> O atalho some; o Mi Video continua instalado.</li>
</ol>
<p>Em algumas versões também dá para desativá-lo em <em>Configurações → Apps</em>, pelo menu de três pontos, na gestão de atalhos da tela inicial. Os nomes dos menus mudam conforme a versão do HyperOS ou do MIUI.</p>`,
        },
        {
          h2: 'Como se livrar dele de vez: desativar o Mi Video',
          html: `<p>Se você tirar só o ícone, o Mi Video pode colocá-lo de volta. Para sumir de verdade, é preciso lidar com o app que está por trás:</p>
<ul>
<li>Vá em <em>Configurações → Apps → Gerenciar apps</em>, procure <strong>Mi Video</strong> e toque em <em>Desinstalar</em> ou <em>Desativar</em>, se a opção aparecer. Em muitos modelos é um app do sistema e o botão não existe.</li>
<li>Se não deixar, usuários avançados podem desativá-lo a partir de um computador com o <strong>ADB</strong>. É um método não oficial: só faça isso se souber o que está fazendo e nunca com apps que você não reconhece.</li>
<li><strong>Uma atualização grande do HyperOS pode trazê-lo de volta</strong>, então talvez você precise repetir os passos.</li>
</ul>
<p>Sem o Mi Video você continua podendo ver seus vídeos com outro player, como o VLC.</p>`,
        },
        {
          h2: 'Se o que prende você são os Reels e os Shorts',
          html: `<p>O YouShorts é só uma das portas para os vídeos curtos. Se o problema de verdade são <strong>os Reels do Instagram, os Shorts do YouTube ou o feed do TikTok</strong>, tirar um ícone não basta: esses apps colocam os vídeos na sua frente a cada visita.</p>
<p>O <strong>Basta!</strong> é um app gratuito para Android, inclusive para Xiaomi, Redmi e POCO, que fecha os Reels, os Shorts e o feed do TikTok no instante em que abrem, enquanto o resto de cada app (mensagens, busca, vídeos normais) continua funcionando. O Basta! não bloqueia o YouShorts nem o Mi Video: para isso, siga os passos acima.</p>
<p>No Xiaomi, ative a <em>Inicialização automática</em> do Basta! e deixe o uso de bateria como <em>Sem restrições</em>, porque o HyperOS encerra apps em segundo plano. Mais detalhes em <a href="/pt/desativar-shorts-youtube-android/">como desativar os Shorts do YouTube no Android</a>.</p>`,
        },
      ],
      howto: {
        name: 'Remover o YouShorts de um celular Xiaomi',
        anchor: 2,
        tool: null,
        steps: [
          { name: 'Mantenha o ícone pressionado', text: 'Mantenha pressionado o ícone do YouShorts na tela inicial.' },
          { name: 'Toque em Remover', text: 'Toque em Remover, ou no sinal − no canto do ícone, e confirme.' },
          { name: 'Desative o Mi Video', text: 'Para ele não voltar, vá em Configurações → Apps → Gerenciar apps → Mi Video e desinstale ou desative o app, se o celular permitir.' },
        ],
      },
      faq: [
        { q: 'O YouShorts é do YouTube?', a: '<p>Não. É um atalho do Mi Video, o app de vídeo da Xiaomi. Nem o Google nem o YouTube têm a ver com ele.</p>' },
        { q: 'O YouShorts é um vírus?', a: '<p>Não. Ele vem da Xiaomi, dentro do app Mi Video que o celular traz de fábrica. É chato, mas não é malware.</p>' },
        { q: 'Por que o YouShorts voltou?', a: '<p>As atualizações do HyperOS podem restaurar o Mi Video e seus atalhos. Se voltar, repita os passos.</p>' },
        { q: 'O Basta! bloqueia o YouShorts?', a: '<p>Não. O Basta! fecha os Reels do Instagram, os Shorts do YouTube e o feed do TikTok (e os Reels do Facebook com o Pro). Para o YouShorts, tire o ícone ou desative o Mi Video.</p>' },
      ],
      sources: [
        { name: 'AndroidInsider – O que é o YouShorts no Xiaomi e como remover (em russo)', url: 'https://androidinsider.ru/polezno-znat/chto-za-prilozhenie-youshorts-poyavilos-na-xiaomi-i-kak-ego-udalit.html' },
      ],
    },

    accessibility: {
      slug: 'permissao-de-acessibilidade',
      navTitle: 'Por que o Basta! precisa da permissão de acessibilidade',
      cardText: 'O que essa permissão pode e não pode ver, como ativá-la e como conferir o app sem precisar confiar na gente.',
      title: 'Por que o Basta! precisa da permissão de acessibilidade',
      description:
        'O que a permissão de acessibilidade do Android consegue ver, o que o Basta! lê com ela e o que nunca toca, como ativá-la com segurança e como desativá-la.',
      h1: 'Por que o Basta! pede a permissão de acessibilidade',
      readTime: '5 min de leitura',
      about: 'Serviço de acessibilidade do Android',
      answer:
        'O Basta! precisa da <strong>permissão de acessibilidade</strong> do Android porque é o único jeito de um app saber qual tela de outro app está aberta e, assim, diferenciar o visualizador de Reels das suas mensagens ou do seu feed. Ele usa a permissão para uma única coisa: <strong>reconhecer a tela de vídeos curtos e apertar Voltar</strong>. Nunca lê suas mensagens, senhas ou fotos, a detecção acontece inteira no seu celular e o app só se conecta à internet para processar uma compra do Pro. Você ativa em <em>Configurações → Acessibilidade → Apps instalados → Basta!</em> e pode desativar ali mesmo quando quiser.',
      ctaAfter: 2,
      sections: [
        {
          h2: 'O que é a permissão de acessibilidade e por que o Android avisa você',
          html: `<p>O serviço de acessibilidade é a API que o Android criou para leitores de tela e outras tecnologias assistivas. Ele permite que um app receba eventos sobre o que aparece na tela (qual janela abriu, quais elementos ela tem) e execute ações do sistema por você, como apertar Voltar.</p>
<p>Essas duas capacidades são exatamente o que é preciso para fechar os Reels: saber que o visualizador abriu e sair dele. Elas também são poderosas, e é por isso que o Android faz você ativar o serviço manualmente e mostra um aviso sério nessa hora. O aviso tem razão de existir: leia e decida com base no que o app realmente faz.</p>
<p>Não existe outro jeito. O Android consegue dizer a um app qual app está em primeiro plano, mas não se você está lendo uma mensagem direta ou preso no loop de Reels, e essa diferença é toda a razão de ser do Basta!. Sem ela, um app só consegue ver qual app está aberto, não qual tela, então poderia limitar o Instagram inteiro, mas não diferenciar os Reels das suas mensagens.</p>`,
        },
        {
          h2: 'O que o Basta! lê exatamente, e o que ele nunca lê',
          html: `<p>Enquanto o serviço está ligado, o Basta! olha alguns detalhes técnicos. Nenhum deles é conteúdo:</p>
<ul>
<li><strong>Os identificadores (resource ids)</strong> dos elementos da interface: textos técnicos como <code>clips_viewer_view_pager</code>, o nome que o Instagram dá ao visualizador de Reels.</li>
<li><strong>O nome da tela ativa</strong> (por exemplo <code>InstagramMainActivity</code>), para diferenciar as mensagens diretas do feed.</li>
<li><strong>No Facebook</strong> (recurso Pro), que esconde esses identificadores, se o rótulo de acessibilidade de um elemento grande, visível e em tela cheia contém a palavra “reel”. No TikTok, o rótulo do botão “Perfil”, para levar você até lá.</li>
</ul>
<p>Esses valores são comparados na memória naquele instante e descartados. O Basta! <strong>não</strong> lê o texto das suas mensagens, posts ou comentários, nem o nome das pessoas com quem você conversa. Ele não captura a tela, não abre suas fotos e não registra o que você digita.</p>
<p>Nada do que você vê é enviado para lugar nenhum: sem conta, sem análises de uso, sem anúncios. O app só se conecta à internet para processar uma compra do Pro pelo Google Play, validada pelo RevenueCat com um identificador anônimo gerado aleatoriamente. Detalhes na <a href="/privacy.html#pt">política de privacidade</a>.</p>`,
        },
        {
          h2: 'Como ativar',
          html: `<p>As primeiras telas do Basta! guiam você, mas este é o caminho completo:</p>
<ol class="steps-list">
<li><strong>Instale o Basta!</strong> pelo Google Play. É grátis e não precisa de conta.</li>
<li><strong>Abra as configurações do serviço.</strong> O app leva você a <em>Configurações → Acessibilidade → Apps instalados → Basta!</em>.</li>
<li><strong>Ative e confirme.</strong> O Android mostra o aviso dele sobre o que o serviço pode acessar. Leia e aceite.</li>
<li><strong>Tire as restrições de bateria.</strong> Coloque o uso de bateria do Basta! em <em>Sem restrições</em> para o Android não interrompê-lo em segundo plano. Na Xiaomi, Huawei e Oppo, ative também a <em>Inicialização automática</em>.</li>
<li><strong>Teste:</strong> abra o Instagram e toque em Reels. Em menos de um segundo você está de volta ao feed.</li>
</ol>
<p>Se algum dia o Android desligar o serviço depois de uma atualização ou de um travamento, o Basta! mostra um aviso na tela inicial dele para você ativar de novo.</p>`,
        },
        {
          h2: 'Como conferir você mesmo, sem confiar na gente',
          html: `<p>Você não precisa acreditar nesta página. O código do Basta! é <a href="https://github.com/jose99segura/ReelBlocker" rel="noopener">público no GitHub</a>, e duas verificações não exigem saber programar:</p>
<ul>
<li><strong>Abra o <code>HintConfig.kt</code></strong> e procure <code>DEFAULT_INSTAGRAM_REELS</code>, <code>DEFAULT_YOUTUBE_SHORTS</code>, <code>DEFAULT_TIKTOK_FEED</code> e <code>DEFAULT_FACEBOOK_REELS</code>. São as listas literais do que o app procura na tela. Não tem mais nada.</li>
<li><strong>Abra o <code>AndroidManifest.xml</code></strong> e leia as permissões: o serviço de acessibilidade, a otimização de bateria, as notificações e a internet, usada só para compras do Pro.</li>
</ul>
<p>O Google também confere. O Basta! está declarado no Google Play como ferramenta de acessibilidade, e os apps que usam essa permissão precisam justificá-la com um recurso real e visível para quem usa.</p>`,
        },
        {
          h2: 'Como desativar',
          html: `<p>Quando quiser, em <em>Configurações → Acessibilidade → Basta!</em>: é só desligar. Não tem conta para encerrar nem dados para apagar de servidor nenhum, porque nada sobre o seu uso saiu do celular. Se você desinstalar o app, tudo o que ele guardou é apagado.</p>
<p>A única consequência fica dentro do Basta!: desligar a proteção quebra a sua sequência e o seu mascote volta a ser um ovo. É de propósito. Um freio só funciona se tirá-lo custar alguma coisa.</p>`,
        },
      ],
      howto: {
        name: 'Ativar o serviço de acessibilidade do Basta! no Android',
        anchor: 3,
        steps: [
          { name: 'Instale o Basta!', text: 'Instale o Basta! de graça pelo Google Play. Não precisa de conta.' },
          { name: 'Abra as configurações de acessibilidade', text: 'Vá em Configurações → Acessibilidade → Apps instalados → Basta!.' },
          { name: 'Ative e confirme', text: 'Ligue o serviço e aceite o aviso do Android.' },
          { name: 'Coloque a bateria em Sem restrições', text: 'Para o Android não interromper o Basta! em segundo plano; na Xiaomi, Huawei e Oppo, ative também a Inicialização automática.' },
          { name: 'Teste', text: 'Abra o Instagram e toque em Reels. O Basta! leva você de volta ao feed em menos de um segundo.' },
        ],
      },
      faq: [
        { q: 'A permissão de acessibilidade consegue ler minhas senhas?', a: '<p>A API permite, sim, que um app receba o conteúdo de campos de texto, e é por isso que o aviso do Android é tão sério. O Basta! não usa isso: lê só identificadores da interface, nomes de tela e, no Facebook e no TikTok, os rótulos descritos acima, nunca campos de texto. Ele não tem conta nem análises de uso para onde mandar nada, e o código é público para você conferir.</p>' },
        { q: 'Dá para bloquear os Reels sem essa permissão?', a: '<p>Com essa precisão, não. O Bem-estar digital do Android consegue limitar seu tempo total no Instagram sem nenhuma permissão especial, mas conta o app inteiro e não diferencia os Reels das suas mensagens.</p>' },
        { q: 'O Google revisa os apps que usam essa permissão?', a: '<p>Sim. O Google Play exige uma justificativa específica para o uso do serviço de acessibilidade e confere se o recurso declarado é real e visível para o usuário. O do Basta! é o desta página: detectar a tela de vídeos curtos e apertar Voltar.</p>' },
        { q: 'O Basta! usa a internet?', a: '<p>Só para o Pro. O bloqueio funciona offline. Quando você compra o Pro, o Google Play processa o pagamento e o RevenueCat confirma com um identificador anônimo gerado aleatoriamente. Nenhum nome, e-mail ou dado de uso é enviado.</p>' },
      ],
      sources: [
        { name: 'Ajuda de Acessibilidade do Android – Ativar serviços de acessibilidade', url: 'https://support.google.com/accessibility/android/answer/6006564?hl=pt-BR' },
        { name: 'Código-fonte do Basta! no GitHub', url: 'https://github.com/jose99segura/ReelBlocker' },
      ],
    },
  },

  // Privacy policy section for /privacy.html (one section per language on that page).
  policy: {
    h1: 'Política de privacidade',
    updated: 'Última atualização: 2 de dezembro de 2026',
    html: `<h3>Em uma frase</h3>
<p>O Basta! detecta Reels e Shorts <strong>inteiramente no seu aparelho</strong>: não tem contas de usuário, não tem análises de uso, não tem publicidade e nunca envia para lugar nenhum o que você vê ou faz em outros apps.</p>
<h3>O que o app faz</h3>
<p>O Basta! detecta quando você abre os Reels do Instagram, os Shorts do YouTube, o feed do TikTok ou os Reels do Facebook e aciona a ação Voltar do sistema (no TikTok, abre o seu perfil) para tirar você dali. Ele usa o Serviço de Acessibilidade do Android, a única API do Android que revela qual tela de outro app está visível.</p>
<h3>O que ele lê</h3>
<p>Enquanto o serviço está ativo, o Android entrega eventos de acessibilidade do Instagram, do YouTube (incluindo versões ReVanced/Vanced), do TikTok e do Facebook. Para cada evento, o app:</p>
<ul>
<li>lê os <em>resource-ids</em> dos elementos visíveis da interface (textos como <code>clips_viewer_view_pager</code>) para reconhecer o visualizador de Reels ou de Shorts;</li>
<li>no Facebook, que oculta esses ids, verifica se o rótulo de acessibilidade de um elemento visível em tela cheia contém a palavra “reel”; no TikTok, procura o rótulo do botão “Perfil” para levar você até lá;</li>
<li>verifica o nome da tela ativa (por exemplo <code>InstagramMainActivity</code>) para diferenciar contextos como as mensagens diretas do feed.</li>
</ul>
<p>Esses valores são comparados na memória naquele momento e descartados. O app <strong>não</strong> armazena, registra nem transmite conteúdo de mensagens, texto de posts, nomes, imagens ou qualquer outra informação pessoal desses apps.</p>
<h3>O que ele guarda no seu aparelho</h3>
<ul>
<li>Contagens diárias de Reels/Shorts bloqueados (apenas números), sua sequência, sua coleção de mascotes e suas configurações.</li>
<li>Se você tem o Pro e, em caso afirmativo, a data da compra (para mostrar o selo Founder).</li>
</ul>
<p>Esses dados ficam no celular. Se o backup do Android estiver ativado, eles entram no backup da sua própria conta do Google, para que seu progresso sobreviva a uma troca de celular. Desinstalar o app apaga esses dados.</p>
<h3>Uso da rede</h3>
<p>O bloqueio funciona offline. O app só se conecta à internet para compras: o Pro é vendido pelo <strong>Google Play Billing</strong>, e o <strong>RevenueCat</strong> (um serviço de validação de compras) recebe o comprovante da compra e um identificador de usuário do app anônimo, gerado aleatoriamente, para confirmar que o Pro está ativo. Nenhum nome, e-mail ou dado de uso é enviado. Veja a <a href="https://www.revenuecat.com/privacy" rel="noopener">política de privacidade do RevenueCat</a> e a <a href="https://policies.google.com/privacy" rel="noopener">do Google</a>.</p>
<h3>Permissões</h3>
<ul>
<li><code>BIND_ACCESSIBILITY_SERVICE</code> – para detectar as telas de vídeos curtos. Você mesmo a ativa em Configurações → Acessibilidade.</li>
<li><code>REQUEST_IGNORE_BATTERY_OPTIMIZATIONS</code> – opcional, para que o Android não interrompa o serviço em segundo plano.</li>
<li><code>INTERNET</code> – apenas para compras do Pro, como descrito acima.</li>
<li><code>POST_NOTIFICATIONS</code> – para avisar você se a proteção parar de funcionar (por exemplo, se o serviço foi desligado).</li>
<li>Consultas de pacotes específicas para Instagram, YouTube, TikTok e Facebook – para mostrar uma chave para cada app instalado. A permissão <code>QUERY_ALL_PACKAGES</code> não é solicitada.</li>
</ul>
<h3>Este site</h3>
<p>bastareels.com não usa cookies. Ele pode usar o <strong>Umami</strong>, uma ferramenta de análise auto-hospedada e sem cookies, para contar visualizações de página e cliques no botão do Google Play. O Umami não armazena endereços IP nem cria um perfil seu; as visitas são contadas com um hash anônimo que muda todos os dias. Como qualquer servidor web, o nosso guarda registros técnicos de acesso (endereço IP, data, página solicitada, navegador) por segurança e para resolver problemas; eles são rotacionados automaticamente e apagados em até 30 dias. O site está hospedado em nosso próprio servidor na OVH.</p>
<h3>Quem é o responsável e seus direitos</h3>
<p>O controlador é Jose Segura, um desenvolvedor independente na Espanha (contato: <a href="mailto:senaprojectai@gmail.com">senaprojectai@gmail.com</a>). O app quase não trata dados pessoais: o recibo de compra e o id anônimo são tratados para entregar o Pro que você comprou (execução de contrato), e os registros do site com base no legítimo interesse em mantê-lo seguro. A RevenueCat e o Google podem tratar dados de compra fora da UE com suas próprias garantias (como Cláusulas Contratuais Padrão). Você pode pedir por e-mail acesso, correção ou exclusão de qualquer dado que tenhamos, e tem o direito de reclamar à Agência Espanhola de Proteção de Dados (AEPD, <a href="https://www.aepd.es" rel="noopener">www.aepd.es</a>) ou à autoridade do seu país.</p>
<h3>Crianças</h3>
<p>O app não é direcionado a crianças menores de 13 anos e não coleta dados sensíveis.</p>
<h3>Alterações e contato</h3>
<p>As alterações são publicadas neste mesmo endereço, com nova data. Dúvidas: <a href="mailto:senaprojectai@gmail.com">senaprojectai@gmail.com</a>. Código-fonte: <a href="https://github.com/jose99segura/ReelBlocker" rel="noopener">github.com/jose99segura/ReelBlocker</a>.</p>`,
  },

  about: {
    slug: 'sobre',
    title: 'Sobre o Basta! e seu desenvolvedor',
    description: 'O Basta! é feito por Jose Segura, desenvolvedor Android independente na Espanha. Por que o app existe, como é financiado e como entrar em contato.',
    h1: 'Feito por uma pessoa, na Espanha',
    html: `<p>Oi, eu sou o <strong>Jose Segura</strong>, desenvolvedor Android independente que mora na Espanha, e o Basta! é o meu app. Não há empresa por trás, nem investidores, nem equipe de crescimento: é uma pessoa só, que desenha, programa, testa em celulares de verdade e responde cada e-mail.</p>
<p>Criei o Basta! em 2026 por um motivo simples. Apagar o Instagram ou o YouTube não era realista: eu precisava das mensagens, dos tutoriais e das pessoas que estão lá. O que eu não precisava era da parte feita para eu nunca parar de rolar. O Android tinha timers e lembretes, mas nada que simplesmente fechasse os Reels e deixasse o resto em paz. Então eu fiz.</p>
<h2>Como eu decido o que o Basta! faz</h2>
<ul>
<li><strong>O essencial nunca fica atrás de pagamento.</strong> Bloquear Reels, Shorts e TikTok é grátis, sem anúncios, e vai continuar assim.</li>
<li><strong>Sem conta, sem rastreamento.</strong> Se um recurso precisar dos seus dados em um servidor, ele não é feito.</li>
<li><strong>Honestidade sobre os limites.</strong> O Android não deixa nenhum app esconder o botão dos Reels, então há um breve lampejo antes de o Basta! fechá-los. Quando o Instagram muda, a detecção pode falhar até sair uma atualização.</li>
</ul>
<h2>Como ele é financiado</h2>
<p>Pelo Pro. Até 14 de janeiro de 2027, o Pro é a Edição Founder por 5,99 € em pagamento único; a partir de 15 de janeiro de 2027, custa 19,99 €/ano ou 3,99 €/mês (só assinatura, sem compra vitalícia). Esse dinheiro paga a manutenção da detecção conforme o Instagram, o YouTube e o TikTok mudam, e novas espécies de mascote.</p>
<h2>Fale comigo</h2>
<p>Bugs, ideias, imprensa: <a href="mailto:senaprojectai@gmail.com">senaprojectai@gmail.com</a>. O código-fonte é público no <a href="https://github.com/jose99segura/ReelBlocker" rel="noopener">GitHub</a>.</p>`,
    factsTitle: 'O Basta! em números',
    facts: [
      ['Primeiro lançamento', '2026'],
      ['Downloads', 'Mais de 1.000 no Google Play'],
      ['Avaliação', '4,7 / 5 (18 avaliações)'],
      ['Idiomas', 'Inglês, espanhol, francês, alemão, italiano, português'],
      ['Plataforma', 'Android 7.0 ou mais recente'],
      ['Pacote', '<code>app.reelblocker</code>'],
    ],
  },
};
