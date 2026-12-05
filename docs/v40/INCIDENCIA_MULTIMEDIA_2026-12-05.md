# Incidencia multimedia física — 2026-12-05

El usuario observa controles atenuados y «Sin reproducción» en la autoradio.
Es una observación física aportada por el usuario; no se consultó la radio desde
esta PC. El número de versión instalado y sus permisos aún deben confirmarse
con el diagnóstico de esa instalación.

## Diferencia de integración comprobada

Se volvió a ejecutar fetch del clon independiente de
[web-gdl/Laucher_8227L_JCAC10003](https://github.com/web-gdl/Laucher_8227L_JCAC10003).
Su main sigue en `e88da5330fdcb9c831ff6e53c35cba0e9c953698`, versión3.8.0,
licencia Unlicense. No se ejecutaron scripts de ese proyecto ni se copiaron claves.

| Camino | Launcher de referencia | Drive Home |
|---|---|---|
| Música USB / FM / A2DP OEM | JancarBridge conecta IMedia; callback5, solicitud22, órdenes17/18/19 | El transporte verificado sigue en cuarentena; ningún comando OEM real |
| Sesiones Android | SessionProbe llama getActiveSessions(null) con MEDIA_CONTENT_CONTROL | Componente NotificationListener propio, consentimiento y acceso manual Android |
| Firma | build.sh firma ambas variantes con clave pública de plataforma AOSP | Se conserva la firma histórica propia; no se solicitan privilegios de plataforma |
| Identidad | Normal: com.webgdl.launcher8227 sin UID system; reemplazo: com.android.launcher3 con UID system | com.ac8227l.drivehome, sin reemplazar Jancar ni compartir UID |
| Controles de la UI | HomeActivity invoca el bridge para playPause/prev/next | Solo acciones reales anunciadas por una sesión inequívoca y revalidada |

Anclas primarias del commit de referencia:
[JancarBridge](https://github.com/web-gdl/Laucher_8227L_JCAC10003/blob/e88da5330fdcb9c831ff6e53c35cba0e9c953698/src/com/android/launcher3/jancar/JancarBridge.java),
[SessionProbe](https://github.com/web-gdl/Laucher_8227L_JCAC10003/blob/e88da5330fdcb9c831ff6e53c35cba0e9c953698/src/com/android/launcher3/media/SessionProbe.java),
[HomeActivity](https://github.com/web-gdl/Laucher_8227L_JCAC10003/blob/e88da5330fdcb9c831ff6e53c35cba0e9c953698/src/com/android/launcher3/HomeActivity.java),
[build.sh](https://github.com/web-gdl/Laucher_8227L_JCAC10003/blob/e88da5330fdcb9c831ff6e53c35cba0e9c953698/build.sh).

La versión normal también se firma con la clave de plataforma según el script:
no confundir ausencia de UID system con igualdad de privilegios respecto de
Drive Home. Que el firmware conceda el permiso de firma depende de que coincida
su certificado; no se comprobó esa concesión física aquí. No está demostrado que
IMedia exija esa firma: el manifiesto y rutas
auditadas del servicio guardado no muestran esa exigencia. Tampoco está probado
que cualquier app normal pueda usar todos los caminos del firmware instalado.
Ver el contrato auditado en `../continuity-v35/JANCAR_CONTRACT.md`.

Consecuencia: conceder acceso a notificaciones no convierte IMedia en MediaSession.
Si FM/USB/BT no publican sesiones Android, este cambio no permite controlarlos
desde HOME. Su apertura mediante componentes públicos originales permanece.
El éxito físico de la referencia informado por el usuario no demuestra que
Drive Home tenga su transporte, permisos o firma.

En HomeActivity los tres controles invocan el bridge también cuando SessionProbe
enriquece los datos de terceros. Su resultado parcial con YouTube no demuestra
que el botón use TransportControls de YouTube: tipo20 de Jancar y sesión Android
son caminos diferentes. No se atribuye un paquete concreto a un callback tipo20.

## Correcciones de esta rama

- Misma razón de bloqueo para controles, accesibilidad, panel y exportación.
  El estado sin sesión pasa a «Sin sesión accesible»: no se deduce silencio.
- Panel multimedia con acceso directo a opciones de consulta, acceso manual
  Android, controles experimentales y exportación sin título/artista/carátulas.
  No se concede ningún permiso automáticamente. Opciones y diálogos se cierran
  al pausar o perder su propietario.
- Diagnóstico de proveedor seleccionado/activo, low-RAM, permiso de firma,
  consentimiento, acceso Android, listener conectado, consulta realizada,
  sesiones detectadas/elegibles/excluidas, estado y máscara de acciones,
  selección y motivo por cada control. Exportación anonimiza paquetes de terceros.
- Se distingue permiso concedido de listener conectado. Si Android ya autoriza
  exactamente OemSessionAccessService, se permite consultar mientras conecta el
  listener; MediaSessionManager sigue imponiendo el permiso en consulta y envío.
  No se acepta la identidad del listener antiguo ni otro componente.
- Cambios de preferencias entre observadores provocan refresco; al regresar
  a HOME se vuelve a consultar. Al pausar se liberan listeners/callbacks.
- Sesiones que anuncian solo ACTION_PLAY_PAUSE: pareja DOWN/UP dirigida al
  MediaController validado, solo con estado PLAYING para pausar o PAUSED/STOPPED
  para reproducir. No se emiten eventos globales ni broadcasts. Estado desconocido,
  acción no soportada, ambigüedad, permiso revocado o token viejo rechazan la orden.
  Una orden enviada no se presenta como reproducción confirmada.

## Comprobación física pendiente

Con la radio estacionada, abrir en la instalación actual Diagnóstico → Acceso a
sesiones. Registrar versión, consulta, controles y acceso conectado. Preparar la
consulta y conceder acceso en Android solo si el usuario desea autorizarlo.
Iniciar una pista USB desde Música original, volver a Drive Home y actualizar el
diagnóstico. Repetir por separado Bluetooth, FM y YouTube: registrar proveedor,
sesiones, acciones y motivo por control. No compartir títulos/artistas personales.

Si hay cero sesiones tras el acceso autorizado, no repetir activaciones ni
atribuirlo a un color de botones: hace falta validar un cliente IMedia acotado
contra el servicio realmente instalado antes de retirar su cuarentena. Esta tarea
no conecta Binder, no cambia Jancar ni su configuración y no elude low-RAM.

Las restricciones de Android están documentadas en
[MediaSessionManager](https://developer.android.com/reference/android/media/session/MediaSessionManager#getActiveSessions(android.content.ComponentName)),
[NotificationListenerService](https://developer.android.com/reference/android/service/notification/NotificationListenerService)
y [PlaybackState](https://developer.android.com/reference/android/media/session/PlaybackState#ACTION_PLAY_PAUSE).

## Resultado local definitivo

Fuente comprobada: `d2cce04d6da04dc442637298f5e0d8f36e80261a`.
`assembleDebug testDebugUnitTest lintDebug --offline`: correcto,3min44s.
Suite completa:218 pruebas/25 suites,0 fallos/errores/omitidas;12 pruebas nuevas
para la incidencia. Una expectativa histórica que exigía ocultar el estado vacío
se actualizó para exigir una explicación visible; después se repitió toda la suite.
Lint:0 errores/108 advertencias. Las4 adicionales son SetTextI18n por textos de
diagnóstico; no se añadió una supresión global ni una baseline. El resto conserva
52 UnusedResources,8 ViewConstructor,6 ApplySharedPref,1 DiscouragedApi y1 ExifInterface.
No se eliminaron recursos originales para reducir la cifra.

71 recursos originales con hashes coincidentes. Comparando los dos APK, las71
entradas fuera de DEX/manifiesto son idénticas y no se eliminó ninguna entrada.
Paquete/minSdk/targetSdk y firma histórica verificados; firma v2 válida para API27.
La prueba de alternar verifica la pareja de eventos dirigida al controlador y su
rechazo; no demuestra que una app física concreta implemente el evento correctamente.

APK local código20: `DriveHome-v4.0.0-media.1-code20-NO-ACTUALIZAR.apk`,3484930bytes.
SHA-256: `43650b38cf1114cac9279212a8a3738396b495d5b9673a71e96638ed1f81c839`.
Entrega: `C:\Users\Luke Importado\Documents\Codex\DriveHome_Entrega_Final\APK_Media_Diagnostico_2026-12-05`.
Evidencia saneada en `media-incident/VERIFICACION.json`, `tests/` y `lint-results.xml`.
Capturas locales API27 revisadas de G/H y del estado sin acceso; no son evidencia física.

La reconciliación de v3.6 auténtica sigue pendiente: cualquier APK de esta rama
mantiene **NO-ACTUALIZAR**. No se instaló nada automáticamente. El código20
identifica el diagnóstico funcional nuevo; código19 y entregas anteriores quedan intactos.
