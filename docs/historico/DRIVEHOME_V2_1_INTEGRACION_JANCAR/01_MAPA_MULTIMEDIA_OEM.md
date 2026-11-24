> Informe histórico saneado. Su estado corresponde a su fecha; consultar ESTADO_ACTUAL.md para la situación vigente. Algunos enlaces a binarios/evidencias originales son referencias al archivo local privado y no se distribuyen.

# Mapa real de multimedia OEM

Análisis local de APK respaldados; no verificación en vivo del equipo. Baseline: firmware JCAC10003-0C2-V1.1.30R5-240718_1125-AA-C0. Referencias previas: JANCAR_LIVE_MAPPING_AC8227L.md y los informes de temas/recuperación. No se ejecutó ningún comando extraído del código OEM. El análisis usa lectura local de XML binario, tablas DEX y referencias de instrucciones; no equivale a una decompilación Java completa ni demuestra todas las rutas de ejecución.

| Función | Componente / ruta encontrada | Datos y controles | Límite |
|---|---|---|---|
| HOME | com.android.launcher3/com.jancar.launcher.act.ActLauncher | MediaBox → SDK MediaManager → IMedia en servicio central; doNext/doPrev/doPlayPause | Launcher system/privileged, UID compartida1000: sus permisos no son los de Drive Home |
| Música local | com.jancar.music/.activity.MainActivity; App_Music.setMediaInfo | Publica por SDK título/artista y bitmap, estado y controles hacia callbacks OEM | No se encontró MediaBrowserService público en este APK; la UI no es una sesión accesible por sí misma |
| Música Bluetooth | com.jancar.music/.activity.BTMusicActivity; SDK MediaManager, IVIBluetooth | Rutas separadas de título/artista BT; callbacks del servicio y pila BT | No se probaron A2DP/AVRCP, conexiones o llamadas |
| Radio FM | com.jancar.radio/.activity.RadioMainActivity; com.jancar.radio.FmService | FmService exportado con acción com.jancar.radio.IFmRadioService; SDK IVIRadio/RadioService central | Frecuencia/banda no son metadatos de canción. No se asume que siguiente/anterior signifiquen pista y no emisora |
| Bluetooth UI | com.jancar.bluetooth/.ui.MainActivity; BtAppService | Interfaz y servicios exportados; receiver de arranque protegido por permiso OEM | No se consultó PhoneBookProvider: contiene datos innecesarios para multimedia |
| Servicios centrales | com.jancar.services/.media.MediaService | onCreate crea JancarMediaSession y SecondaryJancarMediaSession, más ThirdPartyMediaSession | Servicio exportado sin permiso en ese nodo del manifiesto; no garantiza contrato público estable ni ausencia de controles de llamada internos |
| Audio OEM | IVIAudioManager / com.jancar.services.audio.AudioService | El HOME usa SDK y parámetros del fabricante | No se replicó: distinto de STREAM_MUSIC, puede intervenir mezclador y hardware |

La versión respaldada de Jancar es2.0.AllInOne.20240717-152709/code2020; Música1.6.8.20240709-115150/code168; FM1.6.8.20240716-151958/code168; Bluetooth1.6.8.20240716-151501/code168; servicios3.0.0.ac8227l_8229.e317fc8.20240620/code300. Hash y manifiesto de cada APK en EVIDENCIAS/*.apk.json.

## Hallazgo que permite estudiar una integración estándar

JancarMediaSession usa **android.media.session.MediaSession**, no solo una clase de nombre parecido. Define callbacks onPlay/onPause/onSkipToNext/onSkipToPrevious que llaman play/pause/next/prev del objeto OEM, y activa/desactiva su sesión al abrir/cerrar fuente. onMediaButtonEvent delega a la implementación Android base.

En las rutas de publicación examinadas no aparecen llamadas OEM a MediaSession.setMetadata o setPlaybackState. Los metadatos de la UI se transmiten principalmente por SDK/Binder OEM; encontrar una sesión Android no demuestra que esa sesión publique título, artista, carátula o máscara de acciones. Puede haber otras rutas/reflexión/código nativo no cubiertas por este analizador; se necesita observación física posterior.

ThirdPartyMediaSession opera en dirección inversa: escucha sesiones Android de otras apps con MediaSessionManager y lee TITLE, ARTIST, ART y ALBUM_ART con MediaController, convirtiéndolas en información OEM. La biblioteca support contiene además referencias MediaBrowser/MediaSessionCompat; su presencia no acredita que Música/FM exporten un navegador de biblioteca funcional. No se encontró un servicio declarado con android.media.browse.MediaBrowserService entre estos manifiestos.

Evidencia con nombres de métodos y offsets: RUTAS_MEDIA_CENTRALES.json, PUBLICACION_SESSION_ANDROID.json y CADENA_METADATOS_OEM.json. Las otras referencias de MEDIA_BUTTON y registerMediaButtonEventReceiver incluyen código de compatibilidad; no se presentan como receptores OEM activos comprobados.

## Teclas multimedia Android

No se enviaron teclas: el usuario pidió solo pruebas locales. No se ha demostrado que PLAY_PAUSE/NEXT/PREVIOUS lleguen al reproductor OEM real ni que no se dirijan a otra fuente. El prototipo no usa AudioManager.dispatchMediaKeyEvent global ni broadcasts MEDIA_BUTTON sin un destino validado. Usa TransportControls sobre un token explícitamente seleccionado y solo si la sesión publica la acción.

No se ejecutó Binder.transact ni se copiaron IDs de transacción OEM a producción. Tampoco se llamó a servicios de radio, MCU, CANBUS, cámara, amplificador o teléfono.
