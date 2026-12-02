<p align="center"><img src="app/src/main/assets/icons/logo.svg" width="140" alt="VicDownload"></p>
<h1 align="center">VicDownload Mobile</h1>
<p align="center">Seu conteúdo. No seu ritmo.</p>

Aplicativo Android nativo inspirado no projeto desktop e no Figma.

## Alpha de desenvolvimento
Android 10+ ARM64, Kotlin + Jetpack Compose, Python via Chaquopy e yt-dlp. Primeira etapa: prévia, MP4 combinado, histórico local, progresso, cancelamento e compartilhamento de links de YouTube, TikTok e Instagram. Salva em Downloads/VicDownload. Sem servidor próprio.

Ainda não inclui FFmpeg, MP3, motor JavaScript, muxagem, serviço de segundo plano ou escolha de pasta. Mantenha o app aberto. YouTube pode não funcionar sem JS; 4K e 60 FPS dependem dos formatos disponíveis. Nenhuma garantia de compatibilidade das plataformas antes do teste em aparelho real.

## Compilar
JDK 17, Android SDK 35, Gradle 8.9, Python 3.11. Use gradle :app:assembleDebug ou GitHub Actions.

## Licenças
Código próprio MIT. APK de teste, não publicar até concluir revisão de dependências e fontes. Consulte THIRD_PARTY_NOTICES.md. Baixe somente conteúdo autorizado.
