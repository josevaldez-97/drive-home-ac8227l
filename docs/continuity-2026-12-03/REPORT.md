# Informe de implementación — 2026-12-03

## Identificación y recuperación

1. **Proyecto utilizado:** `C:/APK aUTO RADIO/2026-10-27/codex-guardar-proyecto-drive-home-en/outputs/drive-home-ac8227l`.
2. **Versión inicial:** 3.2.0-experimental, código 11, commit f9721d51d94321fe00b4462fddd1c56e50f07c27.
3. **Versión final:** 3.4.0-experimental, código 14. Se evita reutilizar 13, que el
   usuario identifica como v3.3 físicamente validada. No se encontró esa fuente o
   APK; esta rama deriva de v3.2, no se garantiza que incluya lo posterior.
4. **Inventario:** código Android app/src/main/java (24 clases iniciales), 11
   clases de pruebas iniciales, Gradle raíz/app/settings, manifest, 52 bitmaps,
   icono vectorial, assets de licencias, docs/reports, history/v1.0–v3.0,
   referencias de APK e historial Git. Se inspeccionaron las carpetas fechadas
   y proyectos v1–v3.2, respaldos ZIP/APK y toolchain. Inventario local de 5484
   archivos fuera de herramientas/cachés/build/referencia externa en
   `C:/APK aUTO RADIO/recovery-2026-12-03/workspace-inventory.csv`.
5. **71 imágenes:** no se reproduce la ausencia: cero archivos versionados
   faltantes; las 494 imágenes versionadas existen y los 52 bitmaps actuales
   están presentes. No se dispone de una lista de las 71 antiguamente reportadas
   para afirmar correspondencia uno a uno. No se sustituyeron imágenes.
6. **Tres rutas antiguas:** se corrigieron las tres dependencias de ubicación de
   app/build.gradle: usuario Robolectric, salida de capturas y keystore debug.
   Ahora usan variables de entorno o rutas estándar/build. local.properties
   se genera con SDK local y está excluido de Git. Configuración histórica de
   otras copias se conserva como respaldo, no se reescribe masivamente.

La rama original estaba limpia, sin cambios pendientes. Se creó un bundle
completo antes de editar y una rama independiente. Recuperación:
`C:/APK aUTO RADIO/recovery-2026-12-03/drivehome-before.bundle`.
Se conserva APK base recompilado `DriveHome-v3.2-baseline-debug.apk` en esa carpeta,
además de todos los APK originales. No se borraron respaldos ni se usaron reset/clean.

## Entorno y cambios

7. **Entorno:** Windows, PowerShell, JDK Microsoft OpenJDK 17.0.17+10, Gradle 8.4,
   AGP 8.1.4, plataforma y Build Tools 34.0.0. JUnit 4.13.2 y Robolectric 4.12.2.
   Se reutilizó el toolchain local; no se instaló software global ni se migraron
   dependencias. No había Wrapper propio: se conserva Gradle 8.4 con script explícito.
8. **Cambios:** compilación portable, controles multimedia opcionales, diagnóstico
   exportable, módulo Binder aislado y pruebas nuevas. No se duplicaron favoritos,
   reasignación de accesos, fondos, temas, persistencia ni caché de iconos existentes.
9. **Archivos de código/configuración modificados o añadidos:** app/build.gradle,
   NativeDriveActivity.java, OemMediaObserver.java, OemDiagnostics.java,
   MediaProvider.java, MediaState.java, MediaPanel.java, DiagnosticReport.java,
   JancarMediaProvider.java, MediaControlsTest.java, JancarQuarantineTest.java y
   scripts/build-local.ps1. Se añaden documentación, evidencia de pruebas y licencia.
   El manifiesto, applicationId y recursos visuales no cambian.
10. **Multimedia:** play(), pause(), skipToNext(), skipToPrevious() por
    MediaController.TransportControls. Cada comando exige consentimiento de
    sesiones, controles experimentales, sesión viva, token esperado, acceso
    actual del sistema y acción publicada. No se envía a varias sesiones.
    Una única fuente reproduciendo tiene prioridad; si hay ambigüedad, se exige
    selección manual. Ausencia, permiso revocado, estado nulo o sesión destruida
    dejan controles neutros. Metadatos/carátula/posición/duración solo se muestran
    si se publican; también se detectan terceros al activar el experimento.
    El panel se abre en los seis diseños, observa solo visible/resumed y libera
    listeners. Apertura directa de las tres apps originales siempre disponible.

Activación manual: Ajustes > pestaña de integración > Integración con Jancar >
Acceso a sesiones > Preparar consulta opcional > conceder acceso en Android >
Activar controles experimentales. El servicio y la preferencia empiezan apagados.
El diagnóstico exporta `Android/data/com.ac8227l.drivehome/files/DriveHome-diagnostico.txt`
al elegir la opción; excluye títulos, artistas, coordenadas, inventario completo,
identificadores y mensajes de excepción. La pantalla sí puede mostrar metadatos
en memoria. El reporte incluye memoria Java observada al abrirlo, no una mejora medida.

## Pruebas y APK

11. **Ejecución:** primero assembleDebug + testDebugUnitTest de la base. El primer
    intento de tests se interrumpió al detectar user.home apuntando fuera del
    caché recuperado; tras corregir entorno, base completa satisfactoria. Después
    assembleDebug + testDebugUnitTest + lintDebug. Se corrigieron import ambiguo
    de MediaController, constante de orientación detectada por lint y sincronización
    del evento dismiss en una prueba UI. No se ocultaron errores con un baseline.
12. **Resultados finales:** base 75 superadas, 0 fallos, 0 errores; experimental
    91 superadas, 0 fallos, 0 errores, 0 omitidas. Son 75 existentes + 16 nuevas.
    Lint: 0 errores y 70 advertencias (incluye localización y avisos existentes).
    Se mantiene la supresión histórica ExpiredTargetSdkVersion para distribución privada.
    El mensaje de decoder incompleto aparece en pruebas de importación inválida y
    no produjo fallos. Evidencia XML sanitizada en test-results/ y lint-results-debug.xml.
13. **Compatibilidad:** Robolectric con SDK 27 y 1024×600; seis capturas HOME
    renderizadas e inspeccionadas localmente. No hubo emulador ni dispositivo ARMv7.
    Esto prueba lógica y render local, no integración física Jancar. APK sin
    bibliotecas nativas: no impone ABI x86 o ARM64. Conserva minSdk/targetSdk 27.
14. **APK:** `deliverables/DriveHome-v3.4.0-experimental-debug.apk`, 2.551.603 bytes.
15. **SHA-256:** `1c122720bb5ba9b7ff6fbc5136bd62e05aebd648b39483dcf96117c186a3469a`.
16. **Firma:** apksigner verify correcto, esquema v2, RSA 2048, certificado debug
    SHA-256 `cbbb8d675628c975d3f775a897e4548761b6864b326f28f046e971c07c80d080`.
    Se recuperó la clave existente, no se creó una nueva. Coincide con reportes
    históricos v3.1/v3.2, pero NO con app-debug.apk de la raíz (certificado
    `fd198826a92f30f6dfd9057efc754d913d6d9b696e8a5c5a340448b0dc10b5a5`).
    Firma de v3.3 instalada desconocida: no prometer actualización compatible.
    Permisos APK: ACCESS_FINE_LOCATION y BLUETOOTH hasta API30. MainActivity
    exportada como HOME/LAUNCHER; NotificationListener exportado, deshabilitado
    y protegido por BIND_NOTIFICATION_LISTENER_SERVICE. Sin shared UID/system,
    permisos de firma multimedia, root o cambios de HOME predeterminado.

## Git, límites y continuidad

17. **Git:** rama experimental/media-controls-recovery, historial y etiquetas
    previas preservados. Commits separados por compilación, multimedia y documentación;
    consultar `git log` y GIT_STATE.txt. Keystores, SDK, cachés, local.properties y
    APK están excluidos; la entrega binaria permanece local.
18. **GitHub:** remoto legítimo existente josevaldez-97/drive-home-ac8227l verificado
    mediante ls-remote. La rama remota feature/drivehome-v3.2-integration sigue en
    f9721d5; no había v3.3 entre las ramas anunciadas. No se publicó ni alteró rama
    remota; los commits quedan preparados localmente. Sin force push ni repos nuevos.
19. **Límites reales:** falta v3.3 fuente/APK y su certificado. Binder: coincidencia
    estática de códigos, pero permisos, contrato completo y servicio instalado no
    comprobados; no hay transporte real habilitable. El GPS conserva llamadas
    síncronas a LocationManager; ver auditoría. No se midió rendimiento en hardware.
20. **Pruebas físicas:** todas pendientes para esta versión; consultar
    PHYSICAL_VALIDATION.md. La validación de doce pruebas v3.3 es información del
    usuario, no un resultado nuevo de esta ejecución. No se conectó ADB.
21. **Continuidad:** esta carpeta, CONTEXTO_PARA_CHATGPT.md en raíz, APK_AND_TESTS.json,
    REFERENCE_AUDIT.md, licencia y evidencia. Logs originales y bundle en
    C:/APK aUTO RADIO/recovery-2026-12-03. No contiene claves privadas.
22. **Siguiente paso:** recuperar y reconciliar v3.3 antes de instalar; verificar
    firma del dispositivo y probar sesiones estándar. Mantener Binder bloqueado
    hasta resolver autorización y contrato completo, sin tocar system/car.

## Comandos reproducibles

Desde `C:/APK aUTO RADIO`:

```powershell
powershell -NoProfile -ExecutionPolicy Bypass -File "2026-10-27/codex-guardar-proyecto-drive-home-en/outputs/drive-home-ac8227l/scripts/build-local.ps1" -Toolchain "2026-10-22/codex-conexi-n-adb-autoradio-android/work/drivehome_toolchain" -Offline
```

Bypass se aplica solo al proceso que ejecuta el script propio inspeccionado; no
cambia la política global. El script configura JDK/Gradle/SDK, caché de Robolectric,
capturas y firma existente. Si falta la clave falla sin generar otra. En otra
computadora indicar la ruta del toolchain y, si corresponde,
DRIVEHOME_DEBUG_KEYSTORE/DRIVEHOME_TEST_HOME/DRIVEHOME_TEST_TMP. El modo offline
requiere las dependencias existentes; omitirlo permite repositorios oficiales
configurados por Gradle. Comando real ejecutado: assembleDebug testDebugUnitTest
lintDebug --console=plain --offline. Log final: recovery-2026-12-03/verification.log.

Inspección real adicional: git status/log/branch/tag/remote/ls-remote,
aapt dump badging, apksigner verify --verbose --print-certs, ZipFile para listar
lib/*.so y Get-FileHash -Algorithm SHA256. No ejecutar scripts de la referencia.

Documentación Android consultada para acciones y transporte:
[TransportControls](https://developer.android.com/reference/android/media/session/MediaController.TransportControls),
[PlaybackState](https://developer.android.com/reference/android/media/session/PlaybackState).
