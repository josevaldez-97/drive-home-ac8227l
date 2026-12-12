# Code35 · transferencia a la PC principal

Fuente auditada: `7c1f2a72d4226ae484b657d7eb046ff6163f9e77` sobre la integración `5e929de8327460cc411c3e9cd6a7334271b1b9a2`. La base protegida Code34 es `67855ae0266babb310b4bc7e8774695bd1a2fff6`.

## Hallazgos y condiciones de cierre

- **Corregir antes de aprobar la candidata.** `LabSpeedView.drawReadout` fuerza el centrado en Canvas aunque el estudio guarda y aplica la gravedad izquierda/derecha a la vista. La separación entre cero y ausencia de GPS sí está cubierta por `HomePolishTest`. Validar también el dibujo de las tres alineaciones en widgets pequeños y a 1024×600 y 1024×534.
- El nuevo layout se aplica a todas las composiciones sin cuadrícula compartida. Conserva el orden guardado y cambia las posiciones visuales de las composiciones ya personalizadas. Validar una restauración antigua con orden personalizado, la capa Premium y el dock Media Center. Los IDs nuevos de degradados se guardan con las claves existentes. Conservar una exportación **anterior a la actualización** para volver a Code34, que desconoce esos IDs.
- `MediaIncidentTest` construye el componente desde el paquete que ejecuta el fixture. Esto corrige el caso `.ci` y conserva las comprobaciones de autorización exacta, revocación y rechazo del listener antiguo.
- El diff no modifica los motores de multimedia, Jancar, GPS, viajes, combustible, `DrivingRuntime`, `VehicleRepository`, SQLite ni sus esquemas. Los cambios de persistencia visual se limitan a admitir los nuevos fondos con el formato anterior y aplicar la nueva geometría al cargar. Manifiesto, firma, identificador y versión siguen iguales. Las dos salvaguardas pasaron en esta auditoría.
- [STATUS](../STATUS.md) registra para `dcf96be` 355 pruebas CI aprobadas, lint con 0 errores y 128 advertencias y las dos salvaguardas. Esta auditoría no repitió la compilación ni la suite Android. Quedan la variante real y la prueba física.

## Recursos privados y compilación Windows

- Recuperar los **71** originales del [inventario](../EXCLUSIONES.json) y cotejar cada SHA‑256: **52** en `app/src/main/res/drawable-nodpi` para la APK y **19** en `app/src/test/resources/icons` para pruebas. Copiar también las **14** miniaturas verificadas `A.png` a `N.png` de `app/src/main/assets/private-layout-previews` para reproducir la galería. Fuente histórica documentada: `C:\APK aUTO RADIO\drivehome-integral`.
- Usar el toolchain privado existente: JDK 17.0.17, Gradle 8.4, AGP 8.1.4, SDK Android 34, Build Tools 34.0.0 y cachés. La clave histórica se mantiene en `android-user\debug.keystore` fuera del repositorio. [Compilación](COMPILACION.md) · [Script Windows](../scripts/build-local.ps1)
- Restaurar solo archivos ausentes en el directorio separado. Verificar que todos estén ignorados por Git y detenerse ante un hash distinto en origen o destino. Las imágenes importadas por el usuario son datos de recuperación. Los tres originales pendientes de Figma no son requisitos de compilación.

Ejecutar en PowerShell con el SHA de fuente aprobado, tras resolver los pendientes. El script ejecuta `assembleDebug testDebugUnitTest lintDebug`. `-Offline` presupone cachés completas.

```powershell
$Repo = '<checkout local del repositorio>'
$Tools = '<directorio privado drivehome_toolchain>'
$Sha = '<SHA de fuente aprobado>'
$Work = Join-Path (Split-Path $Repo -Parent) "drivehome-code35-$($Sha.Substring(0,8))"
git -C $Repo fetch --no-tags origin refs/heads/experimental/code35-visual-final
if ($LASTEXITCODE -ne 0) { throw 'Falló la lectura de la rama final' }
if ((git -C $Repo rev-parse FETCH_HEAD) -ne $Sha) { throw 'El remoto difiere del SHA aprobado' }
git -C $Repo worktree add --detach $Work $Sha
if ($LASTEXITCODE -ne 0) { throw 'No se pudo preparar el directorio de compilación' }
Set-Location $Work
# Restaurar aquí los recursos privados verificados antes de compilar.
$env:JAVA_HOME = Join-Path $Tools 'jdk\jdk-17.0.17+10'
$env:DRIVEHOME_DEBUG_KEYSTORE = Join-Path $Tools 'android-user\debug.keystore'
powershell.exe -NoProfile -ExecutionPolicy Bypass -File .\scripts\build-local.ps1 -Toolchain $Tools -Offline
if ($LASTEXITCODE -ne 0) { throw 'Falló la verificación de la variante real' }

$Apk = Join-Path $Work 'app\build\outputs\apk\debug\app-debug.apk'
$BuildTools = Join-Path $Tools 'sdk\build-tools\34.0.0'
& (Join-Path $BuildTools 'apksigner.bat') verify --min-sdk-version 27 --verbose --print-certs $Apk
if ($LASTEXITCODE -ne 0) { throw 'Firma inválida' }
& (Join-Path $BuildTools 'aapt.exe') dump badging $Apk |
  Select-String '^(package:|sdkVersion:|targetSdkVersion:)'
if ($LASTEXITCODE -ne 0) { throw 'No se pudieron leer los metadatos del APK' }
Get-FileHash -LiteralPath $Apk -Algorithm SHA256
```

Confirmar el certificado histórico SHA‑256 `cbbb8d675628c975d3f775a897e4548761b6864b326f28f046e971c07c80d080`, paquete `com.ac8227l.drivehome`, versión vigente **34 / 4.0.0-extended.9** y min/target SDK **27**. Registrar por separado el SHA‑256 del binario y el SHA de fuente. El artefacto `.ci` es sintético, sin firma y queda fuera de la instalación. [Protocolo de firma](continuity-v35/SIGNATURE_PROTOCOL.md)

## Respaldo, recuperación y prueba física

1. Conservar Code34 con SHA‑256 `20f654836277125f8bebc11d37780b47ff7dc51c0372019b59161f564e737740`. Verificar el paquete y certificado de la APK instalada, exportar **Distribuciones y favoritos** y **Datos del vehículo**, conservar los fondos importados y comprobar lectura y restauración en un entorno separado. `allowBackup=false`.
2. Solo con autorización para la APK concreta y con el vehículo estacionado, confirmar `device`, modelo `8227L_demo`, hardware `ac8227l`, API 27 y serial. Actualizar con `adb -s $Serial install -r $Apk` después de verificar firma, paquete y versión. Si falla, preservar los datos y mantener Jancar accesible sin reasignar HOME. Una versión anterior guardada no garantiza downgrade. [Instalación y recuperación](INSTALACION_Y_RECUPERACION.md)
3. Validar arranque, retorno y Ajustes, galería y carátulas A–N, preferencias anteriores, menú y perfiles día/noche. Probar USB, Bluetooth y FM con sus apps originales, GPS sin señal y a cero, y persistencia de viajes, combustible y respaldos.
