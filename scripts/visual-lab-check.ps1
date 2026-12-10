param([string]$Task='testDebugUnitTest',[string]$Tests='com.ac8227l.drivehome.VisualLabTest',[switch]$All)
$ErrorActionPreference='Stop'
$project=Split-Path $PSScriptRoot -Parent
$toolchain=Join-Path (Split-Path $project -Parent) '2026-10-22/codex-conexi-n-adb-autoradio-android/work/drivehome_toolchain'
$env:JAVA_HOME=Join-Path $toolchain 'jdk/jdk-17.0.17+10'
$env:GRADLE_USER_HOME=Join-Path $toolchain 'gradle-cache'
$env:DRIVEHOME_TEST_HOME=Join-Path $toolchain 'robolectric-user'
$env:DRIVEHOME_TEST_TMP=Join-Path $env:TEMP 'drivehome-visual-lab'
[IO.File]::WriteAllText((Join-Path $project 'local.properties'),'sdk.dir='+((Join-Path $toolchain 'sdk').Replace('\','/')))
$gradle=Join-Path $toolchain 'gradle/gradle-8.4/bin/gradle.bat'
$arguments=@('-p',$project,$Task,'--offline','--console=plain')
if($Task -like 'test*' -and $Tests -and !$All){$arguments+=@('--tests',$Tests)}
& rtk proxy $gradle @arguments
exit $LASTEXITCODE
