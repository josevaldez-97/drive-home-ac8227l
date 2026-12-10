$ErrorActionPreference='Stop'
$project=Split-Path $PSScriptRoot -Parent
$source=Join-Path (Split-Path $project -Parent) 'drivehome-integral'
$inventory=Get-Content -LiteralPath (Join-Path $project 'EXCLUSIONES.json') -Raw | ConvertFrom-Json
$count=0
foreach($entry in $inventory.files){
 $inputFile=Join-Path $source $entry.path
 $outputFile=Join-Path $project $entry.path
 if(!(Test-Path -LiteralPath $inputFile)){throw "Falta original: $($entry.path)"}
 if((Get-FileHash -LiteralPath $inputFile -Algorithm SHA256).Hash -ne $entry.sha256){throw "Hash diferente: $($entry.path)"}
 & rtk git -C $source check-ignore --quiet -- $entry.path
 if($LASTEXITCODE -ne 0){throw "Original no excluido: $($entry.path)"}
 New-Item -ItemType Directory -Force (Split-Path $outputFile -Parent) | Out-Null
 Copy-Item -LiteralPath $inputFile -Destination $outputFile
 $count++
}
Write-Output "$count originales verificados y restaurados localmente. No se copiaron claves."
