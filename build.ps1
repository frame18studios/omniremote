param(
    [switch]$Install
)

$ErrorActionPreference = "Stop"

# Locate JDK 17
$jdk = $null
$adoptium = "C:\Program Files\Eclipse Adoptium"
if (Test-Path $adoptium) {
    $dir = Get-ChildItem $adoptium -Directory -ErrorAction SilentlyContinue |
        Where-Object { $_.Name -like "*17*" } | Select-Object -First 1
    if ($dir) { $jdk = $dir.FullName }
}
if (-not $jdk -and (Test-Path "C:\Program Files\Java")) {
    $dir = Get-ChildItem "C:\Program Files\Java" -Directory -ErrorAction SilentlyContinue |
        Where-Object { $_.Name -like "*17*" } | Select-Object -First 1
    if ($dir) { $jdk = $dir.FullName }
}
if (-not $jdk) { throw "JDK 17 not found. Install Eclipse Temurin 17." }

$env:JAVA_HOME = $jdk
$sdkLine = if (Test-Path (Join-Path $PSScriptRoot "local.properties")) {
    Get-Content (Join-Path $PSScriptRoot "local.properties") | Where-Object { $_ -match "^sdk\.dir=" } | Select-Object -First 1
} else { $null }
$sdk = if ($env:ANDROID_HOME) { $env:ANDROID_HOME } elseif ($sdkLine) {
    ($sdkLine -replace "^sdk\.dir=", "").Replace("\:", ":").Replace("\\", "\")
} else { "C:\Android\Sdk" }
$env:ANDROID_HOME = $sdk
$env:ANDROID_SDK_ROOT = $sdk
$env:PATH = "$jdk\bin;$env:PATH"

$gradle = Join-Path $PSScriptRoot "gradlew.bat"
if (-not (Test-Path $gradle)) { $gradle = "C:\Android\gradle-8.7\bin\gradle.bat" }
if (-not (Test-Path $gradle)) { throw "Gradle wrapper not found and Gradle 8.7 is not installed" }

Write-Host "JAVA_HOME = $jdk" -ForegroundColor Cyan
& $gradle :app:assembleDebug --no-daemon

if ($LASTEXITCODE -ne 0) { throw "Build failed." }

$apk = Join-Path $PSScriptRoot "app\build\outputs\apk\debug\app-debug.apk"
Write-Host "APK: $apk" -ForegroundColor Green

if ($Install) {
    & adb install -r $apk
    if ($LASTEXITCODE -ne 0) { throw "adb install failed. Is USB debugging enabled?" }
    Write-Host "Installed." -ForegroundColor Green
}
