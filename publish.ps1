# Builds a signed release APK, tags it, and publishes it to GitHub.
#
#   .\publish.ps1 1.0.1
#
# The app then offers this version to every installed copy through its in-app updater.

param(
    [Parameter(Mandatory = $true)]
    [string]$Version
)

$ErrorActionPreference = "Stop"

$repoRoot = Split-Path -Parent $MyInvocation.MyCommand.Path
Set-Location $repoRoot

if ($Version -match '^v') { $Version = $Version.Substring(1) }

$parts = $Version.Split('.')
$major = [int]$parts[0]
$minor = if ($parts.Length -gt 1) { [int]$parts[1] } else { 0 }
$patch = if ($parts.Length -gt 2) { [int]$parts[2] } else { 0 }
$versionCode = $major * 10000 + $minor * 100 + $patch

$env:JAVA_HOME = if ($env:JAVA_HOME) { $env:JAVA_HOME } else { "C:\Program Files\Eclipse Adoptium\jdk-17.0.21.10002-hotspot" }
$env:ANDROID_HOME = if ($env:ANDROID_HOME) { $env:ANDROID_HOME } elseif (Test-Path "local.properties") {
    $line = Get-Content "local.properties" | Where-Object { $_ -match "^sdk\.dir=" } | Select-Object -First 1
    if ($line) { ($line -replace "^sdk\.dir=", "").Replace("\:", ":").Replace("\\", "\") } else { "C:\Android\Sdk" }
} else { "C:\Android\Sdk" }
$env:ANDROID_SDK_ROOT = $env:ANDROID_HOME
$env:PATH = "$env:JAVA_HOME\bin;$env:PATH"

$gradle = if (Test-Path ".\gradlew.bat") { ".\gradlew.bat" } else { "C:\Android\gradle-8.7\bin\gradle.bat" }

Write-Host "Building OmniRemote $Version (versionCode $versionCode)…"
& $gradle :app:assembleRelease --no-daemon "-Papp.versionName=$Version" "-Papp.versionCode=$versionCode"
if ($LASTEXITCODE -ne 0) { throw "Gradle build failed" }

$apk = "app\build\outputs\apk\release\app-release.apk"
if (-not (Test-Path $apk)) { throw "Release APK not found at $apk" }

$named = "OmniRemote-v$Version.apk"
Copy-Item $apk $named -Force

$tag = "v$Version"
& git tag $tag 2>$null
& git push origin $tag

$gh = if (Test-Path "C:\Users\LEGION\tools\gh\gh.exe") { "C:\Users\LEGION\tools\gh\gh.exe" } else { "gh" }
& $gh release create $tag $named --title "OmniRemote v$Version" --generate-notes
if ($LASTEXITCODE -ne 0) { throw "Release publish failed" }

Write-Host "Published $tag. Installed copies will see the update on next launch."
