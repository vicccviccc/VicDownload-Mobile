<p align="center"><img src="app/src/main/assets/icons/logo.svg" width="140" alt="VicDownload"></p>
<h1 align="center">VicDownload Mobile</h1>
<p align="center">Downloader Android para YouTube, TikTok e Instagram.</p>

## 0.2.0 Alpha
Android 10+ ARM64. Kotlin + Jetpack Compose, Chaquopy, yt-dlp, QuickJS e FFmpeg/LAME. MP4 (com união nativa de faixas quando necessário), MP3 em 128/192/320 kbps, prévia, histórico com pesquisa, compartilhamento de links, pasta padrão ou selecionada pelo Android, serviço em primeiro plano com notificações. A qualidade depende do original. O download pode continuar com a tela apagada, mas não após encerramento forçado ou reinicialização; Android 15 impõe limites ao serviço. A verificação de atualização consulta a versão oficial do yt-dlp; atualização por APK oficial, sem execução dinâmica de código baixado.

## Compilar
JDK 17, Android SDK 35, Gradle 8.9, Python 3.11 e NDK 27.2.12479018. Use scripts/build-quickjs.sh e scripts/build-ffmpeg.sh antes de gradle :app:assembleDebug ou execute GitHub Actions. APK de debug para teste; não distribuir como release estável antes de validar em aparelho real e revisar as licenças.

## Licenças
Código próprio MIT. Consulte THIRD_PARTY_NOTICES.md. Baixe somente conteúdo autorizado.
