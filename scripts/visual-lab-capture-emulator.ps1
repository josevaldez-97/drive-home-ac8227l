param([Parameter(Mandatory=$true)][string]$Serial,[string]$Adb=(Join-Path $env:APPDATA 'apkstart/runtime/platform-tools/adb.exe'))
$ErrorActionPreference='Stop'
if($Serial -notmatch '^[A-Za-z0-9._:-]+$'){throw 'Serial invalido.'}
if(!(Test-Path -LiteralPath $Adb)){throw 'No se encontro ADB de APKStart. Proporcionar -Adb.'}
$state=(& rtk proxy $Adb -s $Serial get-state | Out-String).Trim()
if($state -ne 'device'){throw 'El dispositivo no esta listo.'}
$emulated=(& rtk proxy $Adb -s $Serial shell getprop ro.kernel.qemu | Out-String).Trim()
if($emulated -ne '1'){throw 'Solo se admiten emuladores. No operar sobre la radio.'}
$size=(& rtk proxy $Adb -s $Serial shell wm size | Out-String)
if($size -notmatch '1024x600'){throw 'El emulador debe estar ya configurado a 1024x600. No se cambiara su configuracion.'}
$folder=Join-Path (Split-Path $PSScriptRoot -Parent) 'build/emulator-captures'
New-Item -ItemType Directory -Force $folder | Out-Null
$output=Join-Path $folder ('screen-'+(Get-Date -Format 'yyyyMMdd-HHmmss')+'.png')
# Native process stdout copied as bytes; PowerShell 5 redirection corrupts PNG.
$start=New-Object Diagnostics.ProcessStartInfo
$start.FileName=$Adb
$start.Arguments="-s $Serial exec-out screencap -p"
$start.UseShellExecute=$false
$start.CreateNoWindow=$true
$start.RedirectStandardOutput=$true
$process=[Diagnostics.Process]::Start($start)
$stream=[IO.File]::Create($output)
try{$process.StandardOutput.BaseStream.CopyTo($stream);$process.WaitForExit();if($process.ExitCode -ne 0){throw 'Fallo screencap'}}finally{$stream.Dispose();$process.Dispose()}
Write-Output $output
