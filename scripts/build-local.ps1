param(
    [Parameter(Mandatory=$true)][string]$Toolchain,
    [switch]$Offline
)
$ErrorActionPreference = 'Stop'
$project = Split-Path $PSScriptRoot -Parent
$tools = (Resolve-Path -LiteralPath $Toolchain).Path
$env:JAVA_HOME = Join-Path $tools 'jdk/jdk-17.0.17+10'
$env:GRADLE_USER_HOME = Join-Path $tools 'gradle-cache'
$env:DRIVEHOME_TEST_HOME = Join-Path $tools 'robolectric-user'
if (!$env:DRIVEHOME_TEST_TMP) { $env:DRIVEHOME_TEST_TMP = Join-Path $env:TEMP 'drivehome-tests' }
if (!$env:DRIVEHOME_DEBUG_KEYSTORE) { $env:DRIVEHOME_DEBUG_KEYSTORE = Join-Path $tools 'android-user/debug.keystore' }
if (!(Test-Path -LiteralPath $env:DRIVEHOME_DEBUG_KEYSTORE)) { throw 'Falta la clave debug original. No se generará otra automáticamente.' }
$sdk = (Join-Path $tools 'sdk').Replace('\','/')
[IO.File]::WriteAllText((Join-Path $project 'local.properties'), "sdk.dir=$sdk`n")
$gradle = Join-Path $tools 'gradle/gradle-8.4/bin/gradle.bat'
$arguments = @('-p', $project, 'assembleDebug', 'testDebugUnitTest', 'lintDebug', '--console=plain')
if ($Offline) { $arguments += '--offline' }
& $gradle @arguments
if ($LASTEXITCODE -ne 0) { throw "Gradle terminó con código $LASTEXITCODE" }
