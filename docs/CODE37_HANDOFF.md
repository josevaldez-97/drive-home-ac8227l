# Drive Home · Code37 para Codex local

**Compilar exactamente `1946b9fe9f4b8f9d1e0a1476c6a9f806ed3fe021` en Windows.** Es el commit con el cambio de versión. Los commits de evidencia posteriores contienen documentación y capturas. No usar la punta móvil de una rama para identificar la fuente.

## 1. Procedencia y validación

- Code36 protegido `7f31ba8d1d453c474ffa7248e4242abda9cc3d9a`.
- Arquitectura `392f7c05351ee7f1aac399bbd40f27a095db3eec` y editor `df97f73ecfe55d9e615acb13c616b959fb9a0840`. Git combinó sin conflictos textuales los tres documentos y DashboardIntegrationTest. Se conservaron ambos historiales.
- Integración `e621924235d6d503bf4e1404813e24df4831e98e`. [Contratos](CODE37_CONTRACTS.md) y [editor](CODE37_EDITOR.md). La operación de guardado incluye estilo, accesos y distribución en un único registro. El diario de importación resuelve la restauración interrumpida entre archivos.
- [Inventario de integración](code37-integration/tests.json) y [candidata](code37-integration/rc-tests.json). Las 395 pruebas originales, ocho de arquitectura, ocho de editor y nueve de integración pasaron sin omisiones. Lint CI de la candidata terminó con 137 advertencias. [Capturas API 27 y salvaguardas](code37-integration/README.md).
- Se ejecutaron `assembleCi testCiUnitTest lintCi` y las cinco salvaguardas en Cloud. CI usa recursos sintéticos, applicationId con sufijo .ci y versión de pruebas. No instalar, transferir ni distribuir ese binario. La firma original, la APK real y su SHA-256 se comprueban en la PC.

## 2. Preparación privada en Windows

Usar PowerShell desde el repositorio local. Ejecutar los bloques en orden en la misma sesión. Ajustar las rutas privadas. Preparar JDK 17.0.17+10, Gradle 8.4, AGP 8.1.4, SDK 34, Build Tools 34.0.0 y las cachés gradle-cache y robolectric-user de la PC. El [script local](../scripts/build-local.ps1) requiere la clave histórica fuera de Git. No crear ni sustituir claves.

```powershell
$ErrorActionPreference = 'Stop'
$Repo = (git rev-parse --show-toplevel)
if ($LASTEXITCODE -ne 0) { throw 'Abrir el repositorio local' }
$Tools = 'C:\drivehome_toolchain'
$Private = 'C:\APK aUTO RADIO\drivehome-integral'
$Sha = '1946b9fe9f4b8f9d1e0a1476c6a9f806ed3fe021'
$Work = Join-Path (Split-Path $Repo -Parent) 'drivehome-rc37-1946b9f'
git -C $Repo fetch --no-tags origin refs/heads/experimental/code37-release-candidate
if ($LASTEXITCODE -ne 0) { throw 'Fetch fallido' }
git -C $Repo merge-base --is-ancestor $Sha FETCH_HEAD
if ($LASTEXITCODE -ne 0) { throw 'Fuente ausente de la rama RC' }
git -C $Repo worktree add --detach $Work $Sha
if ($LASTEXITCODE -ne 0) { throw 'Usar un directorio nuevo' }
Set-Location -LiteralPath $Work
if ((git rev-parse HEAD) -ne $Sha) { throw 'Fuente distinta' }
$env:JAVA_HOME = Join-Path $Tools 'jdk\jdk-17.0.17+10'
$env:DRIVEHOME_DEBUG_KEYSTORE = Join-Path $Tools 'android-user\debug.keystore'
$BuildTools = Join-Path $Tools 'sdk\build-tools\34.0.0'
$Cert = 'cbbb8d675628c975d3f775a897e4548761b6864b326f28f046e971c07c80d080'
if (!(Test-Path -LiteralPath $env:DRIVEHOME_DEBUG_KEYSTORE -PathType Leaf)) { throw 'Falta la clave original' }
$Der = [IO.Path]::GetTempFileName()
try {
    & "$env:JAVA_HOME\bin\keytool.exe" -exportcert -alias androiddebugkey -keystore $env:DRIVEHOME_DEBUG_KEYSTORE -file $Der
    if ($LASTEXITCODE -ne 0 -or (Get-FileHash $Der -Algorithm SHA256).Hash -ne $Cert) { throw 'Certificado incorrecto' }
} finally {
    Remove-Item -LiteralPath $Der
}
```

El DER temporal contiene solo el certificado público. Mantener las credenciales en la PC. Recuperar los **52 recursos de producción** en app/src/main/res/drawable-nodpi y los **19 iconos de prueba** en app/src/test/resources/icons según [EXCLUSIONES.json](../EXCLUSIONES.json). Las **14 miniaturas A.png–N.png** quedan fuera de ese inventario. Validar las miniaturas contra el [registro histórico](v37/private-preview-hashes.csv).

```powershell
function Copy-DriveHomeAsset([string]$Relative, [string]$Expected) {
    git check-ignore -q -- $Relative
    if ($LASTEXITCODE -ne 0) { throw "Ruta sin exclusión de Git $Relative" }
    $Source = Join-Path $Private $Relative
    $Dest = Join-Path $Work $Relative
    $Hash = (Get-FileHash -LiteralPath $Source -Algorithm SHA256).Hash
    if ($Expected -and $Hash -ne $Expected) { throw "Original incorrecto $Relative" }
    if (!(Test-Path -LiteralPath $Dest)) {
        [IO.Directory]::CreateDirectory((Split-Path $Dest -Parent)) | Out-Null
        [IO.File]::Copy($Source,$Dest,$false)
    }
    if ((Get-FileHash -LiteralPath $Dest -Algorithm SHA256).Hash -ne $Hash) { throw "Destino incorrecto $Relative" }
    "$Hash  $Relative"
}
$Files = (Get-Content -LiteralPath .\EXCLUSIONES.json -Raw -Encoding UTF8 | ConvertFrom-Json).files
if ($Files.Count -ne 71) { throw 'Inventario inesperado' }
foreach ($Item in $Files) {
    if ($Item.sha256 -notmatch '^[a-f0-9]{64}$') { throw 'Hash de referencia inválido' }
    Copy-DriveHomeAsset $Item.path $Item.sha256
}
$Previews = @(Import-Csv -LiteralPath .\docs\v37\private-preview-hashes.csv)
if ($Previews.Count -ne 14) { throw 'Inventario de miniaturas inesperado' }
foreach ($Code in 65..78) {
    $Name = "{0}.png" -f [char]$Code
    $Row = @($Previews | Where-Object { $_.file -eq $Name })
    if ($Row.Count -ne 1 -or $Row[0].sha256 -notmatch '^[a-f0-9]{64}$') { throw "Falta hash de $Name" }
    Copy-DriveHomeAsset "app/src/main/assets/private-layout-previews/$Name" $Row[0].sha256
}
if (git status --porcelain) { throw 'Revisar cambios antes de compilar' }
```

## 3. Compilación real y verificación

La variante de prueba histórica es **debug**. El script ejecuta assembleDebug, testDebugUnitTest y lintDebug. Si faltan cachés, detenerse y preparar el toolchain privado. Conservar los informes de esta ejecución por separado.

```powershell
powershell.exe -NoProfile -ExecutionPolicy Bypass -File .\scripts\build-local.ps1 -Toolchain $Tools -Offline
if ($LASTEXITCODE -ne 0) { throw 'Falló la compilación o las pruebas' }
$Apk = Join-Path $Work 'app\build\outputs\apk\debug\app-debug.apk'
function Test-DriveHomeApk([string]$File, [int]$Code, [string]$Name) {
    $Report = & "$BuildTools\apksigner.bat" verify --min-sdk-version 27 --verbose --print-certs $File
    if ($LASTEXITCODE -ne 0) { throw 'Firma inválida' }
    $Digests = @($Report | Select-String '^Signer #\d+ certificate SHA-256 digest:')
    if ($Digests.Count -ne 1 -or ($Digests[0].Line -split 'digest: ')[-1].Trim() -ne $Cert) { throw 'Firma histórica no confirmada' }
    $Info = & "$BuildTools\aapt.exe" dump badging $File
    if ($LASTEXITCODE -ne 0) { throw 'No se pudo leer la APK' }
    $Expected = "package: name='com.ac8227l.drivehome' versionCode='$Code' versionName='$Name'"
    if (!$Info[0].StartsWith($Expected) -or $Info -notcontains "sdkVersion:'27'" -or $Info -notcontains "targetSdkVersion:'27'") { throw 'Identidad o API incompatible' }
    $Report
    $Info[0]
    Get-FileHash -LiteralPath $File -Algorithm SHA256
}
Test-DriveHomeApk $Apk 37 '4.0.0-extended.12'
```

Guardar SHA de fuente, SHA-256 del APK final y huella del firmante por separado. El hash del APK real se conocerá después de compilar en Windows. No publicar clave, recursos privados ni binarios.

## 4. Prueba en el emulador y recuperación

1. Crear o restaurar una instantánea independiente de Android 8.1 API 27 en horizontal. Verificar las dos alturas útiles 1024 × 600 y 1024 × 534. Conservar otra instantánea con Code36 para probar la actualización. Mantener Jancar y el HOME del sistema accesibles en el dispositivo real.
2. Preservar la APK original instalada, verificarla localmente con `Test-DriveHomeApk $Code36Apk 36 '4.0.0-extended.11'` si procede y exportar las distribuciones, personalización, favoritos y datos del vehículo. Copiar también los originales de fondos y fotos. Validar las copias por separado antes de intervenir. La actualización requiere mismo paquete y certificado. Verificar el paquete instalado según el [protocolo](continuity-v35/SIGNATURE_PROTOCOL.md).
3. Probar solo la APK real verificada en el entorno autorizado. La instalación en la radio requiere autorización específica. No borrar datos ni forzar una bajada de versión. Si falla el emulador, recuperar su instantánea previa. Si falla la presentación, usar Opciones → Volver al diseño anterior. Para recuperar Code36 en hardware seguir [recuperación](INSTALACION_Y_RECUPERACION.md) con copias anteriores a Code37 y una vía firmada compatible. Code36 no interpreta el estilo ampliado.
4. Revisar primero A, G, J, N, Sport y Libre, después las demás carátulas. Verificar paginación C y J, multimedia G, carrusel y Video Center N, dock vertical, accesos individuales, grupos, favoritos y atajos rápidos. Probar pulsación larga y Ajustes de día y noche. Abrir teclado HEX, cambiar altura, mover y redimensionar, heredar y fijar opacidad cero, editar imágenes y comprobar Guardar, Cancelar y Deshacer tras reiniciar.
5. Restaurar y duplicar con perfiles e imágenes en una copia de prueba. Una edición visual posterior debe impedir deshacer la copia antigua. Verificar que las cuadrículas incompatibles se rechazan sin cambiar el destino. No ensayar corrupción ni cortes de alimentación sobre datos reales.

## 5. Pendientes

Las capturas y las medidas de objetivos táctiles son locales a densidad mdpi. En la radio estacionada faltan la validación del teclado real, legibilidad, transformaciones de paneles antiguos, latencia, memoria, reposo, arranque, medios OEM, GPS, odómetro, viajes y combustible. No se ha probado un corte físico de corriente. Las referencias a aplicaciones y fotos requieren que estén presentes. La copia visual por portapapeles admite hasta 196608 caracteres. Conservar los lectores y editores históricos.
