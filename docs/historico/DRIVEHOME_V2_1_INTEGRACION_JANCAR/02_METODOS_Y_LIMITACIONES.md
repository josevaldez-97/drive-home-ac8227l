> Informe histórico saneado. Su estado corresponde a su fecha; consultar ESTADO_ACTUAL.md para la situación vigente. Algunos enlaces a binarios/evidencias originales son referencias al archivo local privado y no se distribuyen.

# Métodos disponibles y límites

## Capa compartida implementada

MediaModel valida selección, token vigente, estado conocido y máscara de acciones; no elige la primera sesión ni cambia automáticamente de fuente cuando desaparece. AndroidMediaBridge adapta MediaController y sus callbacks. MediaNotificationAccess solo informa conexión/desconexión; no procesa contenido de notificaciones, no llama getActiveNotifications y no guarda títulos, artistas o carátulas. Los metadatos de la sesión permanecen en memoria mientras se muestran. No se leen URIs de carátulas ni se descargan imágenes; solo bitmaps proporcionados por la sesión.

La sesión se elige explícitamente en el panel interno. Dos sesiones del mismo paquete se muestran como destinos separados: no se adivina cuál corresponde a la zona principal o secundaria. En el OEM central puede no haber suficiente información para distinguirlas; no debe elegirse una al azar. Si no se publica estado/acciones, el prototipo deshabilita el transporte.

| Control dentro de Drive Home | Implementación | Qué falta en esta unidad |
|---|---|---|
| Reproducir/pausar | TransportControls.play/pause según estado y acciones de la sesión seleccionada | Confirmar sesión OEM accesible, acciones y efecto real |
| Siguiente/anterior | skipToNext/skipToPrevious si están anunciados | Confirmar fuente y significado; no se equipara a sintonizar FM |
| Título/artista/estado | MediaMetadata y PlaybackState, con avisos si faltan | OEM puede publicar solo mediante Binder privado |
| Carátula | ART, con alternativa ALBUM_ART; nunca portada inventada | Confirmar que el productor entrega bitmap |
| Volumen Android | Pasos de1 en STREAM_MUSIC, límites0..máximo; desactivado si volumen fijo | Confirmar si modifica el volumen audible OEM; no sustituye control MCU/EQ |
| FM/Bluetooth | Accesos a actividades públicas originales conservados | Prueba física separada de apertura/retorno pendiente en esta versión |

Estas APIs públicas de transporte están disponibles desde API21 y se probaron localmente sobre API27. [MediaController.TransportControls](https://developer.android.com/reference/android/media/session/MediaController.TransportControls). El cambio de volumen usa la API Android, con permiso normal MODIFY_AUDIO_SETTINGS; no demuestra control del mezclador OEM. [AudioManager](https://developer.android.com/reference/android/media/AudioManager).

## Acceso opcional autorizado, sin activación

Manifest: servicio enabled=false, protegido por BIND_NOTIFICATION_LISTENER_SERVICE. La preferencia de consentimiento comienza en false. Preparar el acceso requiere diálogo y habilita únicamente el componente propio; **no concede** acceso. Un segundo botón abre el ajuste Android para que el usuario lo autorice manualmente en una prueba futura. Nada de esto se ejecutó en la autoradio.

El descubrimiento de sesiones usa el ComponentName de ese listener y espera su conexión; sin acceso limpia la selección y deshabilita controles. Cada orden vuelve a comprobar que el token sigue entre las sesiones autorizadas. Desactivar acceso detiene consultas, limpia estado y deshabilita el componente propio. No se solicita MEDIA_CONTENT_CONTROL de sistema. [Contrato de MediaSessionManager](https://developer.android.com/reference/android/media/session/MediaSessionManager).

Android puede entregar notificaciones al servicio cuando esté autorizado, aunque este código no las analice ni persista. El usuario autorizó incluirlo de forma opcional; no autorizó activarlo ahora. Tampoco hay permiso Internet ni un canal de exportación de metadatos.

En Android10 e inferiores, los dispositivos marcados low-RAM no admiten este acceso. El prototipo consulta ActivityManager.isLowRamDevice y bloquea la preparación en ese caso. Los2GiB físicos no determinan ese flag: **no se comprobó su valor actual**, por la restricción de pruebas locales. [NotificationListenerService](https://developer.android.com/reference/android/service/notification/NotificationListenerService).

## Apariencia y funciones no simuladas

Se mantienen los seis HOME, fondos C30, recursos, geometría de los paneles y accesos principales. La modificación funcional deliberada está dentro de la tarjeta multimedia: anterior, reproducir/pausar, siguiente, panel interno y acceso OEM. El botón ⋯ abre un panel propio de Drive Home con selección de sesión, acceso opcional y volumen; no cambia HOME ni abre automáticamente un reproductor. Sin sesión, los tres controles de transporte están desactivados. La ilustración original se rotula Decoración; solo se convierte en carátula cuando existe un bitmap real.

Las sesiones simuladas pertenecen únicamente a los tests y no se empaquetan ni se muestran como fuente real. No hay temporizadores que inventen posición, canción, reproducción o datos del vehículo. La fila de controles en los paneles estrechos necesita evaluación táctil física; no se afirma ergonomía final por compilar.
