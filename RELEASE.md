# Preparar distribuição

## Estado
A versão 1.0.0 encerra o escopo inicial de funcionalidades e corrige o efeito de toque na navegação, testado pelo proprietário na compilação anterior. A assinatura de produção foi adiada por decisão do proprietário. O APK debug é instalável, mas não é recomendado para distribuição de produção; compilações podem usar certificados distintos e exigir reinstalação. A revisão de licenças e segurança ainda precisa ser concluída.

## Assinatura de produção futura (Windows)
Instale JDK 17 e Android SDK Build-Tools 35.0.0 (Android Studio). Baixe o artefato release-unsigned do workflow aprovado. Extraia o ZIP. No PowerShell, execute a partir do repositório:

```powershell
.\scripts\assinar-apk.ps1 -Apk "C:\caminho\VicDownload-Mobile-1.0.0-arm64-unsigned.apk"
```

O script cria uma chave PKCS12 local caso ainda não exista, pede a senha nos prompts das ferramentas Java/Android, alinha e assina o APK, verifica o certificado e gera SHA256SUMS.txt. Guarde o arquivo VicDownload-signing.p12 na sua pasta de usuário e faça backup protegido. Não envie a chave nem a senha ao GitHub, em chats ou a terceiros. Use a mesma chave em todas as atualizações oficiais. A troca da assinatura de depuração para a oficial pode exigir desinstalar o app de teste, perdendo o histórico e preferências.

## Antes de publicar
- [ ] Workflow aprovado; inventário de dependências e avisos revisados. Para produção, usar APK release não depurável.
- [ ] Teste de instalação limpa e MP4/MP3 nas três plataformas, segundo plano, cancelamento e pasta.
- [ ] Confirmar versões nativas e revisar vulnerabilidades de CPython, OpenSSL, FFmpeg, yt-dlp, QuickJS e dependências Maven/Python.
- [ ] Preservar textos integrais de licença e fontes correspondentes das bibliotecas LGPL, inclusive os scripts exatos de compilação; revisar demais licenças. Arquivar fontes junto à release, não depender só de artefatos temporários.
- [ ] Verificar APK e certificado, publicar SHA-256 e informar que a assinatura é de depuração enquanto não houver chave de produção.
- [ ] Capturas atuais do aplicativo sem dados pessoais.
- [ ] Criar tag v1.0.0 no commit aprovado, publicar os arquivos e atualizar o botão do README para o endereço do APK publicado.

Assets da release: APK instalável (assinatura de depuração temporária), SHA256SUMS.txt, licença MIT, avisos e textos integrais de terceiros e pacote de fontes correspondentes. Não anexar chave privada ou APK sem assinatura. Manter as limitações da assinatura de depuração claras na descrição da release.
