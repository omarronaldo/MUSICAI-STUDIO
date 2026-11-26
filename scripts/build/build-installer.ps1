param(
    [switch]$SkipTests,
    [switch]$AppImageOnly
)

$ErrorActionPreference = "Stop"
$OMP_MPO_Root = Split-Path -Parent (Split-Path -Parent $PSScriptRoot)
Set-Location $OMP_MPO_Root

$OMP_MPO_AppName = "MUSICAI STUDIO"
$OMP_MPO_Version = "1.0.0"
$OMP_MPO_Vendor = "MUSICAI STUDIO"
$OMP_MPO_UpgradeUuid = "6f3c1a52-9d47-4b8e-a2f1-3c5d7e9b0a14"
$OMP_MPO_Jdk = Join-Path $OMP_MPO_Root "native\runtime\jdk-21"
$OMP_MPO_Jpackage = Join-Path $OMP_MPO_Jdk "bin\jpackage.exe"
$OMP_MPO_WixDir = Join-Path $OMP_MPO_Root "native\wix"
$OMP_MPO_Icon = Join-Path $OMP_MPO_Root "packaging\musicai.ico"
$OMP_MPO_Model = Join-Path $OMP_MPO_Root "models\basic-pitch\nmp.onnx"
$OMP_MPO_Ffmpeg = Join-Path $OMP_MPO_Root "native\ffmpeg\ffmpeg.exe"
$OMP_MPO_Ffprobe = Join-Path $OMP_MPO_Root "native\ffmpeg\ffprobe.exe"
$OMP_MPO_Staging = Join-Path $OMP_MPO_Root "target\installer-input"
$OMP_MPO_ImageDest = Join-Path $OMP_MPO_Root "target\jpackage"
$OMP_MPO_Dist = Join-Path $OMP_MPO_Root "dist"

function OMP_MPO_Require($OMP_MPO_path, $OMP_MPO_hint) {
    if (-not (Test-Path $OMP_MPO_path)) { throw "Falta $OMP_MPO_path. $OMP_MPO_hint" }
}

OMP_MPO_Require $OMP_MPO_Jpackage "Ejecuta scripts/setup/setup-env.ps1 para instalar el JDK 21 local."
OMP_MPO_Require $OMP_MPO_Model "Ejecuta scripts/setup/setup-env.ps1 para descargar el modelo Basic Pitch."
OMP_MPO_Require $OMP_MPO_Ffmpeg "Ejecuta scripts/setup/setup-env.ps1 para descargar FFmpeg."
OMP_MPO_Require $OMP_MPO_Ffprobe "Ejecuta scripts/setup/setup-env.ps1 para descargar FFmpeg."

if (-not $AppImageOnly -and -not (Test-Path (Join-Path $OMP_MPO_WixDir "candle.exe"))) {
    Write-Host "Descargando WiX Toolset 3.14 (herramienta de compilación del instalador)..."
    New-Item -ItemType Directory -Force -Path $OMP_MPO_WixDir | Out-Null
    $OMP_MPO_WixZip = Join-Path $env:TEMP "wix314-binaries.zip"
    curl.exe -L --fail --retry 3 -o $OMP_MPO_WixZip "https://github.com/wixtoolset/wix3/releases/download/wix3141rtm/wix314-binaries.zip"
    Expand-Archive -Path $OMP_MPO_WixZip -DestinationPath $OMP_MPO_WixDir -Force
    Remove-Item -Force $OMP_MPO_WixZip
}

if (-not (Test-Path $OMP_MPO_Icon)) {
    & (Join-Path $OMP_MPO_Jdk "bin\java.exe") scripts\build\OMP_MPO_GenerateLogo.java src\main\resources\icons $OMP_MPO_Icon
    if ($LASTEXITCODE -ne 0) { throw "No se pudo generar el icono." }
}

Write-Host "[1/4] Compilando con Maven..."
$OMP_MPO_mvnArgs = @("clean", "package")
if ($SkipTests) { $OMP_MPO_mvnArgs += "-DskipTests" }
& .\mvnw.cmd @OMP_MPO_mvnArgs
if ($LASTEXITCODE -ne 0) { throw "La compilación Maven falló." }

Write-Host "[2/4] Preparando contenido (app + IA + FFmpeg)..."
if (Test-Path $OMP_MPO_Staging) { Remove-Item -Recurse -Force $OMP_MPO_Staging }
New-Item -ItemType Directory -Force -Path (Join-Path $OMP_MPO_Staging "libs"), (Join-Path $OMP_MPO_Staging "models\basic-pitch"), (Join-Path $OMP_MPO_Staging "native\ffmpeg") | Out-Null
Copy-Item "target\musicai-studio.jar" $OMP_MPO_Staging
Copy-Item "target\libs\*.jar" (Join-Path $OMP_MPO_Staging "libs")
Copy-Item $OMP_MPO_Model (Join-Path $OMP_MPO_Staging "models\basic-pitch\nmp.onnx")
Copy-Item $OMP_MPO_Ffmpeg, $OMP_MPO_Ffprobe (Join-Path $OMP_MPO_Staging "native\ffmpeg")
Copy-Item "LICENSE" $OMP_MPO_Staging

Write-Host "[3/4] Generando imagen de aplicación con runtime Java embebido..."
if (Test-Path $OMP_MPO_ImageDest) { Remove-Item -Recurse -Force $OMP_MPO_ImageDest }
$OMP_MPO_Modules = @(
    "java.base", "java.desktop", "java.logging", "java.management", "java.naming", "java.sql",
    "java.xml", "java.scripting", "java.prefs", "java.net.http", "java.compiler",
    "jdk.unsupported", "jdk.unsupported.desktop", "jdk.crypto.ec", "jdk.crypto.mscapi",
    "jdk.charsets", "jdk.localedata", "jdk.zipfs", "jdk.jsobject", "jdk.xml.dom", "jdk.accessibility"
) -join ","

& $OMP_MPO_Jpackage --type app-image `
    --name $OMP_MPO_AppName `
    --app-version $OMP_MPO_Version `
    --vendor $OMP_MPO_Vendor `
    --description "Reconocimiento y transcripcion musical offline con IA" `
    --input $OMP_MPO_Staging `
    --main-jar "musicai-studio.jar" `
    --main-class "com.musicai.studio.OMP_MPO_Main" `
    --icon $OMP_MPO_Icon `
    --add-modules $OMP_MPO_Modules `
    --jlink-options "--strip-debug --no-man-pages --no-header-files" `
    --java-options "-XX:MaxRAMPercentage=60" `
    --java-options "-Dfile.encoding=UTF-8" `
    --dest $OMP_MPO_ImageDest
if ($LASTEXITCODE -ne 0) { throw "jpackage (app-image) falló." }
$OMP_MPO_AppImage = Join-Path $OMP_MPO_ImageDest $OMP_MPO_AppName
Write-Host "Imagen de aplicación: $OMP_MPO_AppImage"

if ($AppImageOnly) { return }

Write-Host "[4/4] Generando instalador .exe..."
New-Item -ItemType Directory -Force -Path $OMP_MPO_Dist | Out-Null
$env:PATH = "$OMP_MPO_WixDir;$env:PATH"
& $OMP_MPO_Jpackage --type exe `
    --app-image $OMP_MPO_AppImage `
    --name $OMP_MPO_AppName `
    --app-version $OMP_MPO_Version `
    --vendor $OMP_MPO_Vendor `
    --description "MUSICAI STUDIO - transcripcion musical con IA" `
    --icon $OMP_MPO_Icon `
    --license-file "LICENSE" `
    --win-per-user-install `
    --win-menu `
    --win-menu-group $OMP_MPO_AppName `
    --win-shortcut `
    --win-shortcut-prompt `
    --win-dir-chooser `
    --win-upgrade-uuid $OMP_MPO_UpgradeUuid `
    --dest $OMP_MPO_Dist
if ($LASTEXITCODE -ne 0) { throw "jpackage (exe) falló." }

$OMP_MPO_Installer = Get-ChildItem $OMP_MPO_Dist -Filter "*.exe" | Sort-Object LastWriteTime -Descending | Select-Object -First 1
Write-Host ""
Write-Host "Instalador generado: $($OMP_MPO_Installer.FullName) ($([math]::Round($OMP_MPO_Installer.Length / 1MB, 1)) MB)"
