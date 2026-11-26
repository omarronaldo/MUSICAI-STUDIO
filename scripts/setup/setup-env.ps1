param(
    [switch]$SkipExtensions,
    [switch]$DownloadSourceSeparation
)

$ErrorActionPreference = "Stop"
$OMP_MPO_Root = Split-Path -Parent (Split-Path -Parent $PSScriptRoot)
$OMP_MPO_RuntimeDir = Join-Path $OMP_MPO_Root "native\runtime"
$OMP_MPO_JdkDir = Join-Path $OMP_MPO_RuntimeDir "jdk-21"
$OMP_MPO_FfmpegDir = Join-Path $OMP_MPO_Root "native\ffmpeg"
$OMP_MPO_BasicPitchDir = Join-Path $OMP_MPO_Root "models\basic-pitch"
$OMP_MPO_SourceSepDir = Join-Path $OMP_MPO_Root "models\source-separation"
$OMP_MPO_TmpDir = Join-Path $OMP_MPO_Root "data\cache\setup-tmp"

New-Item -ItemType Directory -Force -Path $OMP_MPO_RuntimeDir, $OMP_MPO_FfmpegDir, $OMP_MPO_BasicPitchDir, $OMP_MPO_SourceSepDir, $OMP_MPO_TmpDir | Out-Null

$OMP_MPO_JavaExe = Join-Path $OMP_MPO_JdkDir "bin\java.exe"
if (-not (Test-Path $OMP_MPO_JavaExe)) {
    Write-Host "[1/4] Descargando Eclipse Temurin JDK 21 LTS (Windows x64)..."
    $OMP_MPO_JdkZip = Join-Path $OMP_MPO_TmpDir "temurin21.zip"
    $OMP_MPO_JdkUrl = "https://api.adoptium.net/v3/binary/latest/21/ga/windows/x64/jdk/hotspot/normal/eclipse"
    curl.exe -L --fail --retry 3 -o $OMP_MPO_JdkZip $OMP_MPO_JdkUrl
    $OMP_MPO_ExtractTmp = Join-Path $OMP_MPO_TmpDir "jdk-extract"
    if (Test-Path $OMP_MPO_ExtractTmp) { Remove-Item -Recurse -Force $OMP_MPO_ExtractTmp }
    Expand-Archive -Path $OMP_MPO_JdkZip -DestinationPath $OMP_MPO_ExtractTmp -Force
    $OMP_MPO_Inner = Get-ChildItem $OMP_MPO_ExtractTmp -Directory | Select-Object -First 1
    if (Test-Path $OMP_MPO_JdkDir) { Remove-Item -Recurse -Force $OMP_MPO_JdkDir }
    Move-Item -Path $OMP_MPO_Inner.FullName -Destination $OMP_MPO_JdkDir
    Remove-Item -Force $OMP_MPO_JdkZip
    Remove-Item -Recurse -Force $OMP_MPO_ExtractTmp
} else {
    Write-Host "[1/4] JDK 21 ya instalado en $OMP_MPO_JdkDir"
}
& $OMP_MPO_JavaExe -version

$OMP_MPO_FfmpegExe = Join-Path $OMP_MPO_FfmpegDir "ffmpeg.exe"
if (-not (Test-Path $OMP_MPO_FfmpegExe)) {
    Write-Host "[2/4] Descargando FFmpeg Windows x64..."
    $OMP_MPO_FfZip = Join-Path $OMP_MPO_TmpDir "ffmpeg.zip"
    $OMP_MPO_FfUrl = "https://github.com/BtbN/FFmpeg-Builds/releases/download/latest/ffmpeg-master-latest-win64-gpl.zip"
    curl.exe -L --fail --retry 3 -o $OMP_MPO_FfZip $OMP_MPO_FfUrl
    $OMP_MPO_ExtractTmp = Join-Path $OMP_MPO_TmpDir "ff-extract"
    if (Test-Path $OMP_MPO_ExtractTmp) { Remove-Item -Recurse -Force $OMP_MPO_ExtractTmp }
    Expand-Archive -Path $OMP_MPO_FfZip -DestinationPath $OMP_MPO_ExtractTmp -Force
    $OMP_MPO_BinDir = Get-ChildItem $OMP_MPO_ExtractTmp -Recurse -Directory -Filter "bin" | Select-Object -First 1
    Copy-Item (Join-Path $OMP_MPO_BinDir.FullName "ffmpeg.exe") $OMP_MPO_FfmpegDir -Force
    Copy-Item (Join-Path $OMP_MPO_BinDir.FullName "ffprobe.exe") $OMP_MPO_FfmpegDir -Force
    Remove-Item -Force $OMP_MPO_FfZip
    Remove-Item -Recurse -Force $OMP_MPO_ExtractTmp
} else {
    Write-Host "[2/4] FFmpeg ya instalado en $OMP_MPO_FfmpegDir"
}
& $OMP_MPO_FfmpegExe -version | Select-Object -First 2

$OMP_MPO_BasicPitchOnnx = Join-Path $OMP_MPO_BasicPitchDir "nmp.onnx"
if (-not (Test-Path $OMP_MPO_BasicPitchOnnx)) {
    Write-Host "[3/4] Descargando modelo Basic Pitch (nmp.onnx)..."
    $OMP_MPO_BpUrl = "https://raw.githubusercontent.com/spotify/basic-pitch/main/basic_pitch/saved_models/icassp_2022/nmp.onnx"
    curl.exe -L --fail --retry 3 -o $OMP_MPO_BasicPitchOnnx $OMP_MPO_BpUrl
} else {
    Write-Host "[3/4] Basic Pitch ONNX ya existe en $OMP_MPO_BasicPitchOnnx"
}

if ($DownloadSourceSeparation) {
    $OMP_MPO_DemucsOnnx = Join-Path $OMP_MPO_SourceSepDir "htdemucs_fp16weights.onnx"
    if (-not (Test-Path $OMP_MPO_DemucsOnnx)) {
        Write-Host "[3b] Descargando modelo HTDemucs ONNX (fp16weights)..."
        $OMP_MPO_DmUrl = "https://huggingface.co/StemSplitio/htdemucs-onnx/resolve/main/htdemucs_fp16weights.onnx"
        curl.exe -L --fail --retry 3 -o $OMP_MPO_DemucsOnnx $OMP_MPO_DmUrl
    }
}

if (-not $SkipExtensions) {
    Write-Host "[4/4] Verificando extensiones recomendadas de VS Code..."
    $OMP_MPO_Installed = code --list-extensions
    $OMP_MPO_Required = @(
        "vscjava.vscode-java-pack",
        "redhat.vscode-xml",
        "donjayamanne.git-extension-pack"
    )
    foreach ($OMP_MPO_ext in $OMP_MPO_Required) {
        if ($OMP_MPO_Installed -notcontains $OMP_MPO_ext) {
            Write-Host "Instalando extensión VS Code: $OMP_MPO_ext"
            code --install-extension $OMP_MPO_ext --force
        } else {
            Write-Host "Extensión ya instalada: $OMP_MPO_ext"
        }
    }
}

Write-Host "Setup completado correctamente."
