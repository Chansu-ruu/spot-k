param([switch]$Online)
$ErrorActionPreference = 'Stop'
$androidRoot = (Resolve-Path (Join-Path $PSScriptRoot '..')).Path
$taskBuildRoot = Join-Path $env:LOCALAPPDATA 'Temp\kspot-implementation-build'
$taskJdk = 'C:\Program Files\Android\Android Studio\jbr'
if (-not (Test-Path -LiteralPath (Join-Path $taskJdk 'bin\java.exe'))) { throw 'Android Studio JDK not found.' }
$previousJavaHome = $env:JAVA_HOME
try {
    $env:JAVA_HOME = $taskJdk
    & (Join-Path $PSScriptRoot 'run-phase1-tests.ps1')
    if ($LASTEXITCODE -ne 0) { throw 'Core regression tests failed.' }
    Push-Location $androidRoot
    try {
        $arguments = @('--no-daemon', '--max-workers=1', '-Pksp.incremental=false', "-PspotkBuildRoot=$taskBuildRoot",
            ':app:assembleDebug', ':app:testDebugUnitTest', ':app:assembleDebugAndroidTest', ':app:lintDebug', 'verifyArchitecture')
        if (-not $Online) { $arguments = @('--offline') + $arguments }
        & '.\gradlew.bat' @arguments
        if ($LASTEXITCODE -ne 0) { throw 'Android build or verification failed.' }
        Write-Output "APK: $taskBuildRoot\app\outputs\apk\debug\app-debug.apk"
        Write-Output 'Device tests were packaged, not executed. Use connectedDebugAndroidTest with an Android device.'
    } finally { Pop-Location }
} finally { $env:JAVA_HOME = $previousJavaHome }
