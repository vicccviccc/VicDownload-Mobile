# Run only on your own computer, with Android SDK build-tools 35.0.0 and JDK 17.
# Passwords are entered at the native prompts and never stored in this script.
param(
    [Parameter(Mandatory=$true)][string]$Apk,
    [string]$Keystore = (Join-Path $HOME "VicDownload-signing.p12"),
    [string]$Output = (Join-Path (Get-Location) "VicDownload-Mobile-0.2.1-alpha-arm64.apk")
)
$ErrorActionPreference = "Stop"
$Apk = (Resolve-Path -LiteralPath $Apk).Path
$Keystore = [IO.Path]::GetFullPath($Keystore)
$Output = [IO.Path]::GetFullPath($Output)
if ($Apk -eq $Output) { throw "Escolha um destino diferente do APK de entrada." }
if (Test-Path -LiteralPath $Output) { throw "O arquivo de saída já existe." }
$sdk = $env:ANDROID_HOME
if (!$sdk) { $sdk = $env:ANDROID_SDK_ROOT }
if (!$sdk) { $sdk = Join-Path $env:LOCALAPPDATA "Android\Sdk" }
$tools = Join-Path $sdk "build-tools\35.0.0"
$signer = Join-Path $tools "apksigner.bat"
$align = Join-Path $tools "zipalign.exe"
if (!(Test-Path -LiteralPath $signer) -or !(Test-Path -LiteralPath $align)) { throw "Instale Android SDK Build-Tools 35.0.0." }
$keytool = Get-Command keytool.exe -ErrorAction Stop
if (!(Test-Path -LiteralPath $Keystore)) {
    Write-Host "Criando uma chave de assinatura nova. Guarde-a e faça backup seguro."
    & $keytool.Source -genkeypair -storetype PKCS12 -keystore $Keystore -alias vicdownload -keyalg RSA -keysize 3072 -validity 10950 -dname "CN=VicDownload Mobile"
    if ($LASTEXITCODE -ne 0) { throw "Falha ao criar chave." }
}
$temp = Join-Path ([IO.Path]::GetTempPath()) ("vicdownload-" + [Guid]::NewGuid().ToString() + ".apk")
try {
    & $align -P 16 -f 4 $Apk $temp
    if ($LASTEXITCODE -ne 0) { throw "Falha no alinhamento." }
    & $signer sign --ks $Keystore --ks-key-alias vicdownload --out $Output $temp
    if ($LASTEXITCODE -ne 0) { throw "Falha na assinatura." }
    & $signer verify --verbose --print-certs $Output
    if ($LASTEXITCODE -ne 0) { throw "Falha na verificação da assinatura." }
    $hash = (Get-FileHash -LiteralPath $Output -Algorithm SHA256).Hash.ToLower()
    "$hash  $([IO.Path]::GetFileName($Output))" | Set-Content -Encoding ascii (Join-Path ([IO.Path]::GetDirectoryName($Output)) "SHA256SUMS.txt")
    Write-Host "APK assinado: $Output"
} finally { Remove-Item -LiteralPath $temp -ErrorAction SilentlyContinue }
