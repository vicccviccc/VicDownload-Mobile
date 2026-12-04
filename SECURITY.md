# Segurança

Não publique chaves, tokens, arquivos .jks/.p12 ou senhas. Informe vulnerabilidades por meio de um relato privado no GitHub, quando habilitado; se não houver canal privado, abra uma issue pedindo contato, sem detalhes exploráveis.

## Revisão da 0.2.0
APK de teste ARM64, SHA-256 39c45c1cf3af164caa0d660bc4cb7e958aab65666f5747148fb9b8aa61e60c86. O checksum do ZIP e o arquivo local conferiram. Inventário do APK: yt-dlp 2026.11.23, EJS 0.8.0, QuickJS-NG 0.18.0, FFmpeg n8.1.2, LAME 3.100, CPython 3.11.10 e OpenSSL 3.0.15. O código próprio limita URLs iniciais a HTTPS de três plataformas, não usa login ou atualização por execução de código externo, invoca FFmpeg com argumentos separados e compilação sem rede. O serviço de download não é exportado; o Android concede acesso à pasta escolhida. A permissão de rede também é usada por extratores e miniaturas; validação do endereço inicial não implica isolamento total de rede.

## Candidata 0.2.1
Atualização do Chaquopy para 17.2.0 (CPython 3.11.17 segundo o changelog), e FFmpeg n8.1.4. Confirmar versões reais no inventário da nova compilação, inclusive OpenSSL e demais bibliotecas, e avaliar avisos aplicáveis. Conferir dependências Maven/Python/nativas e testar a candidata no dispositivo. Esta é uma revisão preliminar, não um laudo independente nem garantia de ausência de vulnerabilidades ou malware. O APK de distribuição deve ser não depurável, assinado com chave privada mantida pelo proprietário e ter hash publicado.

## Versão 1.0.0
A correção visual não altera o motor nem as dependências. O proprietário optou por adiar a chave de produção; o APK de distribuição continuará temporariamente depurável e assinado para testes. Isso não equivale a uma assinatura de produção e não garante continuidade entre certificados de builds. A recomendação de usar APK não depurável com chave privada exclusiva permanece. A revisão integral de dependências e licenças continua pendente.

Referências oficiais:
- https://chaquo.com/chaquopy/doc/current/changelog.html
- https://github.com/yt-dlp/yt-dlp/security/advisories
- https://ffmpeg.org/security.html
- https://openssl-library.org/news/vulnerabilities/
