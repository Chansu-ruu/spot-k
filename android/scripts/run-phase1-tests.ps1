$ErrorActionPreference = 'Stop'

$kotlinCompiler = 'C:\Program Files\Android\Android Studio\plugins\Kotlin\kotlinc\bin\kotlinc.bat'
if (-not (Test-Path $kotlinCompiler)) {
    throw 'Android Studio Kotlin compiler was not found.'
}

$root = (Resolve-Path (Join-Path $PSScriptRoot '..')).Path
$outputDirectory = Join-Path $root 'build\phase1'
New-Item -ItemType Directory -Path $outputDirectory -Force | Out-Null

$sourceDirectories = @(
    (Join-Path $root 'core\model\src\main\kotlin'),
    (Join-Path $root 'core\application\src\main\kotlin'),
    # This legacy constructor-injection graph is intentionally JVM-only. The
    # rest of app/src is an Android/Compose module and is verified by Gradle.
    (Join-Path $root 'app\src\main\kotlin\com\barabara\app\di'),
    (Join-Path $root 'test-fixtures\src\main\kotlin'),
    (Join-Path $root 'tests\src\test\kotlin')
)
$sources = $sourceDirectories | ForEach-Object { Get-ChildItem -Path $_ -Recurse -Filter '*.kt' | Select-Object -ExpandProperty FullName }
$sources += Join-Path $root 'app\src\main\kotlin\com\spotk\platform\DemoLearningAdapters.kt'
$jar = Join-Path $outputDirectory 'phase1-tests.jar'

# Keep this standalone test runner small when Gradle has recently used JVM
# memory on the same developer machine.
& $kotlinCompiler -J-Xms64m -J-Xmx256m -J-Xss256k $sources -include-runtime -d $jar
if ($LASTEXITCODE -ne 0) { throw "Kotlin Phase 1 tests did not compile (exit code $LASTEXITCODE)." }
& 'C:\Program Files\Android\Android Studio\jbr\bin\java.exe' "-Dphase1.sourceRoot=$root\core" -jar $jar
if ($LASTEXITCODE -ne 0) { throw "Kotlin Phase 1 tests failed (exit code $LASTEXITCODE)." }
