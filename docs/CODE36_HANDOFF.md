# DRIVE HOME · Code36 RC · transferencia a Windows

**Fuente exacta para compilar** `23248f8ba30893e806f4946f7e28a5b0d090d6bd` de `experimental/code36-release-candidate`. El commit posterior contiene documentación y capturas. El merge `7c7a494cbe525480701093bc06e117acda42c0e8` tiene como padres estabilidad `a2f675c4651a43d4e3056479f38c552dbc4da35b` y UX `ad37ac32be10490c317826eefc80634cd14e84fe`. Ambos parten de la integración `f6ca3242fa69f3b72a070bf33fd9049b7850e7b3`.

Code35 protegido `fc8eb62a5bad0ade0ce6374c65b866c8aa955857`. Code34 protegido `67855ae0266babb310b4bc7e8774695bd1a2fff6`. Se conserva la configuración de firma, el manifiesto y el identificador. La única diferencia en app/build.gradle frente a Code35 es el incremento de versión.

### Inventario frente a estabilidad final

- Presentación de Codex 2 en DashboardRenderer, InstrumentCard, LabClockView, LabMediaView, LabSpeedView, LayoutEditor, WidgetAppearance y WidgetStylePanel.
- Pruebas en DashboardIntegrationTest y DashboardPilotTest. El único conflicto manual estuvo en DashboardIntegrationTest. Se conservaron las pruebas de galería, cancelación, guardado sin cambios, inspector y composición libre.
- Identidad y salvaguardas en app/build.gradle y scripts/code36-boundaries.test.cjs.
- Continuidad en CHANGELOG.md, NEXT_TASK.md, STATUS.md y esta guía. Imágenes en docs/code36-ux y docs/code36-rc.

## 1. Evidencia y alcance

Cloud ejecutó `./gradlew --offline --no-daemon --max-workers=2 --console=plain --continue assembleCi testCiUnitTest lintCi`. Pasaron 395 pruebas en 45 suites sin fallos, errores ni omisiones. Lint registró 0 errores y 135 advertencias. Las cinco salvaguardas de `node --test scripts/code34-boundaries.test.cjs scripts/code36-boundaries.test.cjs` pasaron. Se compara el archivo de compilación completo con Code35 incorporando solo las dos sustituciones de versión autorizadas. Persisten los avisos del decodificador de Robolectric («unimplemented») y de compatibilidad futura con Gradle 9.

Se conservaron todos los métodos de prueba de ambas ramas. DashboardBackupTest 10, DashboardIntegrationTest 8, DashboardPilotTest 10, WallpaperRendererTest 6, VisualLabTest 51 y MediaIncidentTest 12. La variante Cloud usa recursos sintéticos, identificador con sufijo .ci y paquete sin firma. **No instalar ni distribuir CI**. La compilación Windows, la clave privada y la autoradio no se probaron en Cloud.

| Incidencia | Comprobación |
| --- | --- |
| A1 | Respaldo de ambos perfiles, referencias locales, activación y compatibilidad con cinco y seis composiciones |
| A2 | Duplicación confirmada, restauración y deshacer en la carátula de destino |
| A3 | Edición confirmada protegida, historial conservado al cancelar o guardar sin cambios |
| A4 | Origen inexistente usa valores iniciales. Origen dañado bloquea la copia sin escrituras |
| M1 | Activación y retorno desde Opciones y estudio |
| M2 | Barra de seis controles, Guardar al final y objetivos táctiles de 48 dp |
| M3 | Inspector contextual, ajuste inmediato de estilo, posición y tamaño, rechazo de colisiones |
| M4 | Revisión visual de contraste de tarjetas, textos y dock en las capturas. Falta comprobar luz solar |
| M5 | Última imagen válida durante cargas rápidas y rechazo de resultados obsoletos |
| B1 | Ausencia de GPS diferenciada de cero simulado |
| B2 | Reloj con separador visible y ajuste de tamaño |

Las 14 carátulas A–N y cinco composiciones modernas suman 19. Hay 21 tipos de widget. Solo Sport Dashboard y Composición libre admiten Code36. En Opciones elegir **Usar compositor Code36**. En edición elegir **Más** para cambiar de perfil o **Ajustar widget** con una tarjeta seleccionada. **Fondo** abre la edición de imágenes. **Listo** cierra el inspector y **Guardar** confirma el borrador. Ver [estabilidad, respaldos e historial](CODE36_STABILITY.md).

| Robolectric API 27 | 1024 × 600 | 1024 × 534 |
| --- | --- | --- |
| HOME sin datos | [PNG](code36-rc/home-600.png) | [PNG](code36-rc/home-534.png) |
| HOME a 0 km/h simulado | [PNG](code36-rc/stationary-600.png) | [PNG](code36-rc/stationary-534.png) |
| Editor | [PNG](code36-rc/editor-600.png) | [PNG](code36-rc/editor-534.png) |
| Inspector | [PNG](code36-rc/inspector-600.png) | [PNG](code36-rc/inspector-534.png) |
| Composición libre | [PNG](code36-rc/free-600.png) | [PNG](code36-rc/free-534.png) |

## 2. Preparación privada en Windows

Usar PowerShell desde el repositorio local. Ejecutar los bloques en orden en la misma sesión. Ajustar las rutas privadas. Preparar JDK 17.0.17+10, Gradle 8.4, AGP 8.1.4, SDK 34, Build Tools 34.0.0 y las cachés gradle-cache y robolectric-user de la PC. El [script local](../scripts/build-local.ps1) requiere la clave histórica fuera de Git. No crear ni sustituir claves.

```powershell
$ErrorActionPreference = 'Stop'
$Repo = (git rev-parse --show-toplevel)
if ($LASTEXITCODE -ne 0) { throw 'Abrir el repositorio local' }
$Tools = 'C:\drivehome_toolchain'
$Private = 'C:\APK aUTO RADIO\drivehome-integral'
$Sha = '23248f8ba30893e806f4946f7e28a5b0d090d6bd'
$Work = Join-Path (Split-Path $Repo -Parent) 'drivehome-rc36-23248f8'
git -C $Repo fetch --no-tags origin refs/heads/experimental/code36-release-candidate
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

El DER temporal contiene solo el certificado público. Mantener las credenciales en la PC. Recuperar los **52 recursos de producción** en app/src/main/res/drawable-nodpi y los **19 iconos de prueba** en app/src/test/resources/icons según [EXCLUSIONES.json](../EXCLUSIONES.json). Las **14 miniaturas A.png–N.png** quedan fuera de ese inventario. Compararlas con la fuente histórica de confianza y registrar sus hashes en el expediente privado. La igualdad entre origen y destino comprueba la transferencia, sin acreditar por sí misma la autenticidad del origen.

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
foreach ($Code in 65..78) {
    Copy-DriveHomeAsset ("app/src/main/assets/private-layout-previews/{0}.png" -f [char]$Code) ''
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
Test-DriveHomeApk $Apk 36 '4.0.0-extended.11'
```

Guardar SHA de fuente, SHA-256 del APK final y huella del firmante por separado. El hash del APK real se conocerá después de compilar en Windows. No publicar clave, recursos privados ni binarios.

## 4. Actualización y recuperación

1. Conservar la APK exacta de Code35 de la radio y verificarla con `Test-DriveHomeApk $Code35Apk 35 '4.0.0-extended.10'`, asignando su ruta local a `$Code35Apk`. Comprobar el paquete realmente instalado según el [protocolo de firma](continuity-v35/SIGNATURE_PROTOCOL.md). Una discrepancia exige detener la actualización.
2. Exportar antes de actualizar Distribuciones y favoritos, personalización y Datos del vehículo. Conservar también los archivos originales importados y sus identificadores. Probar lectura y restauración en un entorno separado. El JSON guarda referencias, y Android tiene allowBackup desactivado.
3. Solo tras autorización física específica, vehículo estacionado, Jancar accesible, serial comprobado, estado device, modelo 8227L_demo, hardware ac8227l y API 27, usar `& "$Tools\sdk\platform-tools\adb.exe" -s $Serial install -r $Apk`. El mismo paquete, la firma histórica y el incremento 35 → 36 permiten solicitar la actualización conservando datos. La prueba en el equipo sigue pendiente.
4. Ante rechazo de Android, conservar la instalación y registrar el error. Ante fallo de la interfaz, volver a Jancar o elegir el diseño anterior en Opciones. No forzar un downgrade, desinstalar, borrar datos ni reasignar HOME. Si Code36 ya está instalada y se necesita recuperar Code35, preparar bajo autorización una compilación de recuperación compatible con la versión instalada y la firma histórica. Conservar los respaldos previos a Code36. Ver [recuperación](INSTALACION_Y_RECUPERACION.md).

## 5. Lista física AC8227L

- [ ] Arranque en frío, reposo y retorno, Atrás, Ajustes, apps, favoritos y Jancar.
- [ ] 19 carátulas, miniaturas A–N, compositor solo en Sport y Libre, 21 widgets y retorno al diseño anterior.
- [ ] Ambas alturas, luz solar y noche, reloj, contraste, gestos, inspector, colisiones y botones.
- [ ] Fondo único y foto independiente sin destellos al alternar. Zoom, encuadre, opacidad, guardar, cancelar, deshacer, reinicio y perfiles.
- [ ] Copiar y restaurar en una carátula de prueba. Confirmar que una edición posterior no se pierde. Usar copias aisladas para datos dañados.
- [ ] GPS sin recepción y a cero, Música USB, Bluetooth Music, Radio FM y controles originales. Verificar viajes, combustible, odómetro y datos previos.
- [ ] Medir latencia de arrastre y memoria con imágenes grandes. El objetivo de p95 ≤ 32 ms sigue pendiente de medición.

Limitaciones conocidas incluyen referencias de imagen locales, entradas antiguas de Deshacer sin resultado verificable y falta de atomicidad entre dos archivos de preferencias si se corta la alimentación durante la restauración. El reinicio automatizado recrea la actividad. La validación de persistencia ante apagado real corresponde al equipo.
