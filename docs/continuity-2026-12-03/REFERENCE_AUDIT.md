# Referencia Jancar y decisiones — 2026-12-03

URL: https://github.com/web-gdl/Laucher_8227L_JCAC10003
Clon independiente: `C:/APK aUTO RADIO/external-references/Laucher_8227L_JCAC10003`.
Rama `main`, commit `e88da5330fdcb9c831ff6e53c35cba0e9c953698`, VERSION `3.8.0`.
Se inspeccionaron README, CHANGELOG, LICENSE, manifiesto, build.sh, pruebas,
JancarBridge, SessionProbe, MediaWidget, DiagnosticsActivity, Guard, GpsTracker,
PermissionActivity, TripService y AppsRepository. No se ejecutaron scripts externos.

## Licencia y reutilización

LICENSE declara The Unlicense; se conserva copia en `licenses/WEB_GDL_UNLICENSE.txt`.
Se adaptaron conceptos de selección de sesiones, separación de estado multimedia,
contrato de IMedia y reconexiones simuladas. La implementación de Drive Home es
propia y acotada. No se importaron imágenes, sonidos, tipografías, APK, claves,
diseño visual, manifiesto ni dependencias del repositorio externo. Por eso no se
atribuyen licencias verificadas a recursos externos que no se reutilizaron.
Los APK propietarios locales se usaron como evidencia técnica, no se incorporan
al repositorio ni se presentan como código con licencia Unlicense.

## Comparación

| Área | Referencia | Drive Home / decisión |
|---|---|---|
| Identidad | Manifiesto fuente com.android.launcher3, shared UID system; script con variantes | Se conserva com.ac8227l.drivehome, usuario normal y firma debug recuperada |
| Compilación | Scripts shell, herramientas y firma de plataforma | Gradle 8.4 / AGP 8.1.4 existentes; no se ejecutan esos scripts |
| Multimedia | Bridge de media/system/car y SessionProbe | MediaProvider/MediaState, OemMediaObserver existente y Binder en cuarentena |
| Sesiones | Prioridad por estado | Una única sesión reproduciendo; ambigüedad exige selección; token revalidado antes de enviar |
| UI | Widget y páginas propios | Panel opcional desde encabezado, común a A–F; recursos originales intactos |
| GPS | Hilo propio, watchdog y Guard después de fallos 3.5.0–3.5.2 | Ya no pide permiso automáticamente; solo mientras resumed. Sigue habiendo llamadas LocationManager síncronas: riesgo pendiente |
| Viajes | Servicio en primer plano, ACC, odómetro | No se añade: fuera de prioridad y requiere validación física |
| Iconos | Rasterización en hilo de fondo y LRU | Ya existe executor, LRU de 2 MiB, iconos 80×80, referencias débiles y cancelación por generación; no duplicado |
| Diagnóstico | Estado y reconexión reales del bridge | Datos locales, permisos, memoria y exportación por lista permitida; Binder informa bloqueo |

## Matriz de interfaces

Evidencia local: `2026-10-22/codex-conexi-n-adb-autoradio-android/work/recovery_ivi-services.apk`.
Paquete `com.jancar.services`, versionCode 300,
versionName `3.0.0.ac8227l_8229.e317fc8.20240620`.
SHA-256 `9b5198bfc3e932d7186c84a6ae4a1f65f997c325b8a8dea1c88c588c2c16fd85`.
Se extrajo classes.dex con ZipFile y se inspeccionó con el dexdump del SDK.
El volcado local permanece fuera de Git en `recovery-2026-12-03/jancar-services-dexdump.txt`.

| Interfaz / operación | Referencia | APK local | Tratamiento |
|---|---:|---:|---|
| com.jancar.services.media.IMedia / registerMediaInfoCallback | 5 | 5 | Constante en módulo aislado |
| unRegisterMediaInfoCallback | 6 | 6 | Constante aislada |
| getActiveMedia | 7 | 7 | Sin llamada real |
| play / pause | — | 15 / 16 | Solo evidencia, no se implementa transporte real |
| playPause / prev / next | 17 / 18 / 19 | 17 / 18 / 19 | Constantes aisladas |
| requestMediaInfoAndStateEvent | 22 | 22 | Constante aislada |
| com.jancar.services.media.IMediaInfoCallback / media, play-state, zone, shown-type | 1 / 2 / 3 / 4 | 1 / 2 / 3 / 4 | Solo callback 2 simulado |
| com.jancar.services.system.ISystem / closeBackLight, isOpenBackLight, openMemoryApp, getMemoryAppPackageName | 10 / 13 / 18 / 19 | 10 / 13 / 18 / 19 | Excluido del código de Drive Home |
| com.jancar.services.car.ICar / getCcdStatus, isAccOn | 10 / 52 | 10 / 52 | Excluido del código de Drive Home |

Los descriptores de IMedia, ISystem e ICar aparecen en los stubs locales.
Coincidencia estática no demuestra autorización de una aplicación normal ni que
el APK guardado sea el servicio actualmente instalado. No se verificó cada ruta
de autorización ni cada formato Parcel del servidor; queda pendiente antes de
implementar un transporte real.

La referencia usa acciones explícitas de paquete `com.jancar.services.action.media`,
`.system`, `.car`, inicia `.main`, registra callbacks con strong binder y usa
linkToDeath, ServiceConnection y broadcast ready. Sus reintentos son 1/2/5/10/30 s.
Helpers escriben interface token, argumentos, transact síncrono y readException.
Callback 1 contiene type, title, artist, ancho, alto, pixels, index, total, favorito;
callback 2 contiene type/state/position/duration como enteros; 3 contiene dos
enteros y 4 uno. Esto describe la referencia; no garantiza todos los formatos
del firmware objetivo. Algunas llamadas del bridge externo ocurren en el hilo
principal: no se copió ese comportamiento.

## Límite implementado

`JancarMediaProvider` no contiene bindService ni IBinder.transact, no registra
ACC/reversa y no tiene opción de habilitación en producción. Su constructor
normal permanece bloqueado. La inyección Probe permite únicamente conexión
simulada, rechazo de descriptor, pérdida, reconexión explícita y limpieza; el
backoff es una política probada, todavía no un planificador real. El parser
simulado valida token y longitud de callback 2 y no traduce números de estado a
semántica Android ni habilita comandos. Callback 1 y transporte real quedan
pendientes. No se informa esta preparación como integración física completa.

MediaController es el único proveedor que puede recibir comandos. La apertura
de Radio, Música y Bluetooth sigue disponible aunque no haya sesiones. El panel
no mezcla datos de Binder con otra sesión ni deduce una frecuencia de FM.

## Rendimiento y estabilidad

No se midió el hardware ni se afirman mejoras de latencia o memoria en él.
Se mantienen seis diseños, caché de iconos y GPS existentes. El panel observa
solo mientras está abierto y la actividad está resumed; libera callbacks al
cerrarse, pausar o destruirse. No añade sondeo ni trabajos en segundo plano.
Descarta la referencia a carátulas mayores de 4 MiB sin reciclar bitmaps ajenos.
Riesgo conocido: `GpsSpeed.start/stop/publish` aún llama LocationManager desde
el hilo principal. Se conserva el comportamiento físicamente validado; migrarlo
requiere una tarea específica con pruebas de bloqueo, carreras y cancelación.
No se añadieron Guard, servicio de viajes ni nuevas funciones de conducción.

Fuentes de API consultadas:
- https://developer.android.com/reference/android/media/session/MediaController.TransportControls
- https://developer.android.com/reference/android/media/session/PlaybackState
