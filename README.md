<p align="center"><img src="app/src/main/assets/icons/logo.svg" width="140" alt="VicDownload"></p>
<h1 align="center">VicDownload Mobile</h1>
<p align="center">Downloader Android para YouTube, TikTok e Instagram.</p>

Aplicativo Android nativo inspirado no projeto desktop e no Figma.

## Alpha de desenvolvimento
Android 10+ ARM64, Kotlin + Jetpack Compose, Python via Chaquopy e yt-dlp. Primeira etapa: prévia, MP4 combinado, histórico local, progresso, cancelamento e compartilhamento de links de YouTube, TikTok e Instagram. Salva em Downloads/VicDownload. Sem servidor próprio.

Versão 0.1.1: links curtos TikTok, seleção de qualidade/FPS por formatos disponíveis, união nativa de vídeo MP4 H.264/H.265 e áudio AAC, QuickJS-NG + EJS para YouTube em teste. Ainda não inclui FFmpeg, MP3, serviço de segundo plano ou escolha de pasta. Mantenha o app aberto. Qualidade e FPS variam conforme o conteúdo. Nenhuma garantia de compatibilidade antes de testar em aparelho real.

## Compilar
JDK 17, Android SDK 35, Gradle 8.9, Python 3.11. Use gradle :app:assembleDebug ou GitHub Actions.

## Licenças
Código próprio MIT. APK de teste, não publicar até concluir revisão de dependências e fontes. Consulte THIRD_PARTY_NOTICES.md. Baixe somente conteúdo autorizado.
