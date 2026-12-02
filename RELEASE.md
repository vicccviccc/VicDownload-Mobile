# Preparar distribuição

## Estado
0.2.0 Alpha foi compilada e testada em um aparelho pelo proprietário. 0.2.1 Alpha é candidata à primeira publicação assinada: ainda precisa de testes reais, conferência dos inventários e revisão das licenças. Não use o APK debug para a distribuição oficial.

## Assinar no Windows
Instale JDK 17 e Android SDK Build-Tools 35.0.0 (Android Studio). Baixe o artefato release-unsigned do workflow aprovado. Extraia o ZIP. No PowerShell, execute a partir do repositório:

```powershell
.\scripts\assinar-apk.ps1 -Apk "C:\caminho\VicDownload-Mobile-0.2.1-alpha-arm64-unsigned.apk"
```

O script cria uma chave PKCS12 local caso ainda não exista, pede a senha nos prompts das ferramentas Java/Android, alinha e assina o APK, verifica o certificado e gera SHA256SUMS.txt. Guarde o arquivo VicDownload-signing.p12 na sua pasta de usuário e faça backup protegido. Não envie a chave nem a senha ao GitHub, em chats ou a terceiros. Use a mesma chave em todas as atualizações oficiais. A troca da assinatura de depuração para a oficial pode exigir desinstalar o app de teste, perdendo o histórico e preferências.

## Antes de publicar
- [ ] Workflow aprovado, APK release não depurável; inventário de dependências e avisos revisados.
- [ ] Teste de instalação limpa e MP4/MP3 nas três plataformas, segundo plano, cancelamento e pasta.
- [ ] Confirmar versões nativas e revisar vulnerabilidades de CPython, OpenSSL, FFmpeg, yt-dlp, QuickJS e dependências Maven/Python.
- [ ] Preservar textos integrais de licença e fontes correspondentes das bibliotecas LGPL, inclusive os scripts exatos de compilação; revisar demais licenças. Arquivar fontes junto à release, não depender só de artefatos temporários.
- [ ] APK assinado e verificado, SHA-256 e impressão digital do certificado publicados.
- [ ] Capturas atuais do aplicativo sem dados pessoais.
- [ ] Criar tag v0.2.1-alpha no commit aprovado e marcar a publicação inicial como pre-release.

Assets da release: APK assinado, SHA256SUMS.txt, pacote de avisos de terceiros e pacote de fontes correspondentes. Não anexar chave privada, APK debug ou APK sem assinatura.
