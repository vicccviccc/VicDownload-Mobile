# Avisos de terceiros — revisão preliminar

Código próprio MIT. Dependências: Kotlin, AndroidX, Jetpack Compose e Coil (Apache-2.0), Chaquopy (MIT), CPython (PSF e avisos adicionais), yt-dlp (Unlicense), dependências transitivas e bibliotecas nativas. Os avisos não substituem os textos integrais de licença.

Fontes: https://github.com/JetBrains/kotlin ; https://github.com/androidx/androidx ; https://github.com/coil-kt/coil ; https://github.com/chaquo/chaquopy ; https://www.python.org/downloads/source/ ; https://github.com/yt-dlp/yt-dlp .

Antes de publicar, inventariar e revisar APK final, licenças transitivas, componentes nativos, avisos e fontes correspondentes. FFmpeg e motor JavaScript ainda não integram a versão.

0.1.1: QuickJS-NG v0.18.0 (MIT), fonte https://github.com/quickjs-ng/quickjs/tree/d7215b0ad3fc2c562e8317fd9bca058fd4863804 ; aviso incluído em assets/licenses/QuickJS-NG.txt no build. yt-dlp-ejs 0.8.0 (incluindo dependências JS; conferir avisos antes de release), fonte https://github.com/yt-dlp/ejs . A união de fluxos usa MediaMuxer do próprio Android, não redistribui FFmpeg.
