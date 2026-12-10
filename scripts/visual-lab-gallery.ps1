$ErrorActionPreference='Stop'
$project=Split-Path $PSScriptRoot -Parent
$folder=Join-Path $project 'build/local-captures/visual-lab'
$names=@('Natural Jancar','CarPlay','C30 Digital','C30 Premium','Media Center')
$cards=for($i=0;$i -lt $names.Count;$i++){
 if(!(Test-Path -LiteralPath (Join-Path $folder "composition-$i.png"))){throw "Falta captura $i. Ejecutar visual-lab-check.ps1 primero."}
 "<figure><a href='composition-$i.png'><img src='composition-$i.png' width='1024' height='600' alt='$($names[$i])'></a><figcaption>$($names[$i])</figcaption></figure>"
}
$html=@"
<!doctype html><html lang="es"><meta charset="utf-8"><meta name="viewport" content="width=device-width"><title>Drive Home - Laboratorio visual</title>
<style>body{margin:32px;background:#09151e;color:#e6f1f4;font:18px system-ui}main{max-width:1280px;margin:auto}h1{font-size:32px}p{color:#b8cdd6}figure{margin:32px 0}img{display:block;max-width:100%;height:auto;border-radius:16px}figcaption{padding:12px 0;color:#8bd9d0}a{color:inherit}</style>
<main><h1>Drive Home - Laboratorio visual</h1><p>Render Android Views API27, 1024 x 600. Prueba local: aplicaciones y datos del entorno de prueba. No demuestra GPS, IMedia ni rendimiento en la radio. Fondos privados: conservar esta galeria local.</p>
$($cards -join "`n")</main></html>
"@
[IO.File]::WriteAllText((Join-Path $folder 'index.html'),$html,[Text.Encoding]::UTF8)
Write-Output (Join-Path $folder 'index.html')
