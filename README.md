<p align="center"><img src="app/src/main/assets/icons/logo.svg" width="140" alt="VicDownload"></p>
<h1 align="center">VicDownload Mobile</h1>
<p align="center">Downloader Android para YouTube, TikTok e Instagram.</p>

<p align="center">
  <img alt="Android 10+" src="https://img.shields.io/badge/Android-10%2B-3DDC84">
  <img alt="ARM64" src="https://img.shields.io/badge/ABI-arm64--v8a-7C5CFC">
  <img alt="Versão" src="https://img.shields.io/badge/c%C3%B3digo-1.0.0-7C5CFC">
</p>

<p align="center">
  <a href="https://github.com/vicccviccc/VicDownload-Mobile/releases/download/v0.2.1-alpha/VicDownload-Mobile-0.2.1-alpha-arm64.apk"><img alt="Baixar APK" src="https://img.shields.io/badge/BAIXAR_APK-Android-7C5CFC?style=for-the-badge&amp;logo=android&amp;logoColor=white" height="44"></a>
</p>
<p align="center"><sub>APK publicado: 0.2.1 Alpha · Android 10+ · ARM64</sub></p>

## Estado do projeto
O código da versão 1.0.0 está em preparação para publicação. O aplicativo está completo em funcionalidades previstas e passa para manutenção: correções, segurança e atualizações das dependências. O botão acima continua apontando para a última versão publicada até a nova distribuição estar disponível.

## Funcionalidades
- Prévia com título, autor e miniatura.
- MP4 com seleção de resolução e FPS disponíveis no original.
- MP3 em 128, 192 ou 320 kbps.
- Download em segundo plano, progresso, notificações e cancelamento.
- Pasta de destino pelo seletor do Android e histórico local com pesquisa.
- Importação de links pelo menu Compartilhar.
- Consulta manual de atualização do motor.

## Instalação
Requer Android 10 ou superior e processador ARM64. [Baixe o APK diretamente](https://github.com/vicccviccc/VicDownload-Mobile/releases/download/v0.2.1-alpha/VicDownload-Mobile-0.2.1-alpha-arm64.apk) e abra o arquivo no Android para instalar. Se solicitado, autorize a instalação pela origem utilizada (por exemplo, o navegador). O APK publicado atualmente utiliza assinatura de depuração. A distribuição 1.0.0 manterá essa modalidade temporariamente. Consulte [Releases](https://github.com/vicccviccc/VicDownload-Mobile/releases) para obter os checksums, avisos de licença e fontes correspondentes. Não instale APKs de procedência desconhecida nem desative o Play Protect. APKs de depuração podem ter certificados diferentes entre compilações e não oferecem a proteção de uma chave de produção exclusiva. Se os certificados não coincidirem, a atualização exigirá desinstalar o aplicativo (o histórico local e as preferências serão perdidos).

## Privacidade
Sem login, anúncios, telemetria própria ou servidor intermediário. Os links são processados localmente; o aplicativo acessa as plataformas, CDNs e miniaturas necessárias para obter o conteúdo e, se solicitado, consulta a API pública do GitHub para verificar o motor. Histórico, preferências e acesso à pasta escolhida ficam no dispositivo. Consulte [PRIVACY.md](PRIVACY.md).

## Limitações
A disponibilidade depende das plataformas e do conteúdo original. O download não continua após encerramento forçado ou reinicialização do aparelho. Android 15 impõe limites ao serviço em segundo plano. Baixe apenas conteúdos próprios, autorizados ou de uso permitido.

## Desenvolvimento
Kotlin, Jetpack Compose, Python via Chaquopy, yt-dlp, QuickJS-NG, FFmpeg e LAME. Requisitos: JDK 17, Android SDK 35, Gradle 8.9, Python 3.11 e NDK 27.2.12479018. Execute o workflow Android para compilar e testar, gerar inventários, APK sem assinatura e fontes de terceiros. Consulte [RELEASE.md](RELEASE.md).

Versão desktop: [VicDownload](https://github.com/vicccviccc/VDownload).

## Licenças
Código próprio sob MIT. Bibliotecas de terceiros mantêm suas próprias licenças, incluindo LGPL para FFmpeg e LAME. Consulte [THIRD_PARTY_NOTICES.md](THIRD_PARTY_NOTICES.md). A revisão das dependências nativas e transitivas é requisito para publicação.
