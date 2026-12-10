$ErrorActionPreference='Continue'
$project=Split-Path $PSScriptRoot -Parent
$report=Join-Path $project 'build/visual-lab-environment.txt'
New-Item -ItemType Directory -Force (Split-Path $report -Parent) | Out-Null
$lines=@('Visual lab environment inventory - read only','No ADB commands, device changes or installations executed.')
foreach($name in @('adb','scrcpy','emulator','code','java')){$cmd=Get-Command $name -ErrorAction SilentlyContinue;$lines+="$name : $($cmd.Source)"}
$roots=@('C:/exe','C:/Program Files','C:/Program Files (x86)',(Join-Path $env:LOCALAPPDATA 'Programs'),(Join-Path $env:USERPROFILE '.vscode/extensions'))
foreach($root in $roots){if(Test-Path -LiteralPath $root){$lines+=Get-ChildItem -LiteralPath $root -Depth 3 -ErrorAction SilentlyContinue | Where-Object {$_.Name -match 'APKStart|scrcpy|penpot|emulator|vdt|view.?dump|dock.*android'} | Select-Object -ExpandProperty FullName}}
$lines+=Get-CimInstance Win32_Process | Where-Object {$_.Name -match 'emulator|qemu|adb|scrcpy|APKStart|HD-Player'} | Select-Object Name,ExecutablePath | Out-String
$lines | Set-Content -LiteralPath $report -Encoding UTF8
Get-Content -LiteralPath $report
