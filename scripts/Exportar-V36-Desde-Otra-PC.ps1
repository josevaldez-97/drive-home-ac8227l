param(
 [Parameter(Mandatory=$true)][string]$Repository,
 [Parameter(Mandatory=$true)][string]$OutputDirectory,
 [string]$CanonicalApk
)
$ErrorActionPreference='Stop'
# Run on the computer containing the reconciled source. No device operations.
$repo=(Resolve-Path -LiteralPath $Repository).Path
if(Test-Path -LiteralPath $OutputDirectory){throw 'El destino ya existe: elegir una carpeta nueva; no se sobrescribe.'}
$branch='experimental/drivehome-v3.6-reconciled'
$reference=@('d5fd630','7f9c6e4','096e797','72c3e6b','a782c02','d0988b7')
& git -C $repo show-ref --verify --quiet "refs/heads/$branch"
if($LASTEXITCODE -ne 0){throw 'No existe la rama local reconciliada. No exportar otra v3.6 por su nombre de versión.'}
$head=(& git -C $repo rev-parse "refs/heads/$branch").Trim()
foreach($rev in $reference){
 & git -C $repo rev-parse --verify "$rev^{commit}" *> $null
 if($LASTEXITCODE -ne 0){throw "Falta el commit de referencia $rev"}
}
$status=@(& git -C $repo status --porcelain)
if($status.Count -gt 0){throw 'Hay cambios sin registrar. Conservarlos y revisarlos en la otra PC antes de exportar; el bundle no incluiría esos cambios.'}
$current=(& git -C $repo branch --show-current).Trim()
if($current -ne $branch){throw 'Abrir un worktree de la rama reconciliada antes de exportar sus recursos y resultados.'}
New-Item -ItemType Directory -Path $OutputDirectory | Out-Null
$out=(Resolve-Path -LiteralPath $OutputDirectory).Path
& git -C $repo bundle create (Join-Path $out 'drivehome-v36-reconciled.bundle') --all
if($LASTEXITCODE -ne 0){throw 'No se pudo crear el bundle'}
& git -C $repo bundle verify (Join-Path $out 'drivehome-v36-reconciled.bundle')
if($LASTEXITCODE -ne 0){throw 'Bundle inválido'}
$head | Set-Content -LiteralPath (Join-Path $out 'RECONCILED_HEAD.txt') -Encoding ASCII
& git -C $repo log -12 --format='%H %s' | Set-Content -LiteralPath (Join-Path $out 'COMMITS.txt') -Encoding UTF8
# Copy only ignored visual resources, with exact relative paths; never keys/SDK.
$ignored=@(& git -C $repo ls-files --others --ignored --exclude-standard -- app/src/main/res app/src/main/assets app/src/test/resources)
$manifest=foreach($relative in $ignored){
 if($relative -notmatch '\.(png|jpg|jpeg|webp|svg|gif|ttf|otf)$'){continue}
 $source=Join-Path $repo $relative
 $destination=Join-Path (Join-Path $out 'recursos-privados') $relative
 New-Item -ItemType Directory -Path (Split-Path $destination) -Force | Out-Null
 Copy-Item -LiteralPath $source -Destination $destination
 [PSCustomObject]@{path=$relative;sha256=(Get-FileHash -LiteralPath $source -Algorithm SHA256).Hash.ToLower()}
}
@($manifest) | Export-Csv -LiteralPath (Join-Path $out 'recursos-privados.csv') -NoTypeInformation -Encoding UTF8
foreach($relative in @('app/build/test-results/testDebugUnitTest','app/build/reports/lint-results-debug.xml','build/local-captures')){
 $source=Join-Path $repo $relative
 if(Test-Path -LiteralPath $source){$destination=Join-Path (Join-Path $out 'evidencias-locales') $relative;New-Item -ItemType Directory -Path (Split-Path $destination) -Force | Out-Null;Copy-Item -LiteralPath $source -Destination $destination -Recurse}
}
if($CanonicalApk){$apk=(Resolve-Path -LiteralPath $CanonicalApk).Path;Copy-Item -LiteralPath $apk -Destination (Join-Path $out 'DriveHome-v3.6-referencia.apk');Get-FileHash -LiteralPath $apk -Algorithm SHA256 | Select-Object Hash | ConvertTo-Json | Set-Content -LiteralPath (Join-Path $out 'APK-SHA256.json') -Encoding UTF8}
Get-FileHash -LiteralPath (Join-Path $out 'drivehome-v36-reconciled.bundle') -Algorithm SHA256 | Select-Object Hash | ConvertTo-Json | Set-Content -LiteralPath (Join-Path $out 'BUNDLE-SHA256.json') -Encoding UTF8
Write-Output 'Exportación privada preparada. Transferir toda la carpeta por un medio privado. No subir este bundle ni los recursos a GitHub.'
