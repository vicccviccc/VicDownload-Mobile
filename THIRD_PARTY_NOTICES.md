# Avisos de terceiros — revisão preliminar

Código próprio MIT. Dependências: Kotlin, AndroidX, Jetpack Compose e Coil (Apache-2.0), Chaquopy (MIT), CPython (PSF e avisos adicionais), yt-dlp (Unlicense), dependências transitivas e bibliotecas nativas. Os avisos não substituem os textos integrais de licença.

Fontes: https://github.com/JetBrains/kotlin ; https://github.com/androidx/androidx ; https://github.com/coil-kt/coil ; https://github.com/chaquo/chaquopy ; https://www.python.org/downloads/source/ ; https://github.com/yt-dlp/yt-dlp .

Antes de publicar, inventariar e revisar APK final, licenças transitivas, componentes nativos, avisos e fontes correspondentes.

0.1.1: QuickJS-NG v0.18.0 (MIT), fonte https://github.com/quickjs-ng/quickjs/tree/d7215b0ad3fc2c562e8317fd9bca058fd4863804 ; aviso incluído em assets/licenses/QuickJS-NG.txt no build. yt-dlp-ejs 0.8.0 (incluindo dependências JS; conferir avisos antes de release), fonte https://github.com/yt-dlp/ejs . A união de fluxos usa MediaMuxer do próprio Android, não redistribui FFmpeg.

## 0.2.0 — conversão MP3
FFmpeg n8.1.2, commit 38b88335f99e76ed89ff3c93f877fdefce736c13, LGPL-2.1-or-later (sem GPL/nonfree), https://github.com/FFmpeg/FFmpeg/tree/38b88335f99e76ed89ff3c93f877fdefce736c13 . LAME 3.100, LGPL, https://lame.sourceforge.io/ . FFmpeg e LAME são compilados em executável separado, invocado por processo; não são ligados ao código Kotlin. As fontes exatas, incluindo LAME e FFmpeg, e script de compilação/relink são arquivados separadamente pelo CI. Os avisos e textos de licença entram no APK. Não restrinja engenharia reversa para depurar modificações LGPL. A distribuição final deve disponibilizar as fontes correspondentes junto ao APK e preservar todos os avisos, incluindo dependências transitivas. Auditoria de licença completa permanece pendente.
