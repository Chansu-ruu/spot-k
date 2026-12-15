$ErrorActionPreference = 'Stop'

$root = (Resolve-Path (Join-Path $PSScriptRoot '..')).Path
$localProperties = Join-Path $root 'local.properties'

if (-not (Test-Path -LiteralPath $localProperties)) {
    $sdkCandidates = @(
        $env:ANDROID_HOME,
        $env:ANDROID_SDK_ROOT,
        (Join-Path $env:LOCALAPPDATA 'Android\Sdk')
    ) | Where-Object { $_ -and (Test-Path -LiteralPath $_) }
    $sdk = $sdkCandidates | Select-Object -First 1
    if (-not $sdk) { throw 'Android SDK was not found. Set ANDROID_HOME or install Android Studio.' }
    $escapedSdk = $sdk.Replace(':', '\:').Replace('\', '\\')
    Set-Content -LiteralPath $localProperties -Value "sdk.dir=$escapedSdk" -Encoding ascii
}

& (Join-Path $PSScriptRoot 'run-phase1-tests.ps1')
Push-Location $root
try {
    $buildOutputRoot = Join-Path ([System.IO.Path]::GetTempPath()) 'spot-k-phase1-build'
    & (Join-Path $root 'gradlew.bat') --offline --no-daemon --max-workers=2 "-PspotkBuildRoot=$buildOutputRoot" :app:assembleDebug :app:lintDebug verifyArchitecture
    if ($LASTEXITCODE -ne 0) { throw "Gradle Phase 1 verification failed with exit code $LASTEXITCODE." }
} finally {
    Pop-Location
}
