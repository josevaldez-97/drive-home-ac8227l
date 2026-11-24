> Informe histórico saneado. Su estado corresponde a su fecha; consultar ESTADO_ACTUAL.md para la situación vigente. Algunos enlaces a binarios/evidencias originales son referencias al archivo local privado y no se distribuyen.

# Integración implementada y límites

Base: Drive Home 3.1 estable según confirmación del usuario. Versión de desarrollo 3.2.0-experimental/code11. Esta etapa no conecta ADB ni instala en la radio.

| Función | Implementación 3.2 | Evidencia y límite |
|---|---|---|
| Radio FM, Música, Bluetooth, Jancar | ComponentName explícito, ActivityInfo exportado/habilitado y permiso disponible verificados antes de abrir | Componentes originales respaldados y aperturas reales de versiones anteriores. La UI y el audio en 3.2 requieren nueva prueba física |
| Retorno a Drive Home | Registro de lanzamiento exitoso y ciclo pausa/reanudación | No redirige ni simula Atrás/HOME. No identifica qué otra pantalla estuvo visible. Las apps con tarea propia conservan su navegación nativa |
| Estado de reproducción | MediaController.getPlaybackState, exclusivamente si la sesión lo publica | Sesión existente, activa o con título no equivale a reproducción ni audio audible |
| Título y artista | MediaMetadata, lectura en memoria y en el diagnóstico | No se inventa información ni se deduce la fuente. No se almacena en preferencias, logs o archivos |
| Carátula | Detecta bitmap ART/ALBUM_ART entregado por la sesión | Se informa si está publicado; no se muestra en A–F ni se leen URI o archivos de carátula |
| Fuente multimedia | Paquete y número de sesión, sin seleccionar automáticamente | La numeración es temporal y no identifica una fuente entre actualizaciones. Dos sesiones centrales permanecen separadas; com.jancar.services no se etiqueta como FM o Música |
| Bluetooth | Estado del adaptador y conexión agregada A2DP/HFP de la pila Android | No nombres, direcciones, contactos, dispositivos emparejados ni estado de llamadas. Puede no corresponder al módulo OEM |
| Servicios centrales | Solo documentación del análisis anterior | No se enlaza MediaService/RadioService/BluetoothService ni se copian transacciones privadas |

## Uso posterior de la consulta

En Drive Home: Ajustes → Accesos → Integración con Jancar. Es un diálogo independiente, desplazable, con Actualizar y Cerrar. No cambia los seis HOME ni sus controles. Se puede consultar la disponibilidad de las entradas y el estado Bluetooth sin acceso a notificaciones.

La consulta de sesiones se encuentra desactivada inicialmente. El nuevo componente OemSessionAccessService tiene identidad distinta de MediaNotificationAccess usado en v2.1: una concesión antigua no habilita automáticamente este servicio. Además requiere consentimiento propio, componente preparado, conexión del listener y autorización Android.

Acceso a sesiones → Preparar consulta opcional muestra primero un aviso y habilita únicamente el componente propio después de aceptar. No concede acceso especial. Abrir acceso en Android permite que la persona lo active manualmente en una futura prueba autorizada. El sistema puede entregar notificaciones al servicio aunque este no examine su contenido; no se llama getActiveNotifications ni se implementa análisis de notificaciones.

Desactivar consulta opcional detiene observadores, vacía metadatos y deshabilita solo el servicio propio. Si se quiere retirar además la concesión del sistema, hacerlo manualmente en el ajuste de acceso a notificaciones de Android. No se escribe Settings.Secure.

Mientras el diálogo está cerrado o Drive Home está pausado, no se descubren sesiones ni se mantienen sus callbacks. Al reanudar el diagnóstico se vuelve a consultar; no se recuperan datos guardados. Cambios, desconexión, revocación y destrucción limpian resultados. No hay sondeo periódico ni servicio foreground. Mientras el acceso especial siga concedido y el componente preparado, Android puede mantener el listener enlazado en segundo plano y entregarle notificaciones; esto no implica consulta de sesiones. Desactivar consulta opcional deshabilita el componente para retirar también ese listener. El coste real de RAM con acceso concedido requiere medición física.

## Permisos

- ACCESS_FINE_LOCATION: heredado, lógica GPS intacta. No se concede ni solicita automáticamente como parte de esta integración.
- BLUETOOTH, maxSdkVersion=30: nuevo permiso normal para consulta en API27. Una actualización futura puede concederlo automáticamente; no permite aquí emparejar, activar Bluetooth o leer contactos. En Android31+ esta consulta Bluetooth indica no implementada, sin solicitar BLUETOOTH_CONNECT.
- BIND_NOTIFICATION_LISTENER_SERVICE: protección del servicio, no uses-permission concedido a Drive Home. Acceso especial opcional, no activado.
- No INTERNET, MEDIA_CONTENT_CONTROL, BLUETOOTH_ADMIN, permisos de llamadas, contactos, root ni UID de sistema.

No hay TransportControls, teclas multimedia globales, controles de volumen ni broadcasts OEM en la nueva capa. Los accesos a aplicaciones siguen siendo la solución cuando no se publiquen datos.

## Referencias oficiales consultadas

- MediaSessionManager: https://developer.android.com/reference/android/media/session/MediaSessionManager
- MediaController: https://developer.android.com/reference/android/media/session/MediaController
- NotificationListenerService y limitación low-RAM en Android10 o anterior: https://developer.android.com/reference/android/service/notification/NotificationListenerService
- BluetoothAdapter y requisitos de consulta: https://developer.android.com/reference/android/bluetooth/BluetoothAdapter

La autorización para getActiveSessions requiere permiso de sistema o listener autorizado; se utiliza únicamente la segunda opción y solo cuando el usuario la prepare y active. Es una interfaz estándar verificable localmente, no garantía de metadatos en esta radio.

## Compatibilidad de la comprobación Bluetooth

La anotación del SDK34 exige BLUETOOTH_CONNECT en getProfileConnectionState. La ruta API27–30 está separada en legacyProfile: comprueba BLUETOOTH antes de llamar y rechaza SDK31+. Solo ese método lleva SuppressLint(MissingPermission), por la diferencia de anotación del SDK moderno. No existe ruta de consulta de perfiles SDK31+: devuelve no implementada antes de acceder al adaptador, sin declarar ni solicitar CONNECT. Cualquier denegación o revocación produce estado no disponible mediante SecurityException, sin activar el adaptador. No se desactiva globalmente la regla Lint.

El permiso BLUETOOTH es más amplio que las consultas utilizadas; el código no conecta, explora ni empareja dispositivos. La consulta de sesiones no solicita foco de audio ni publica sesiones propias. El consentimiento del listener es independiente de Guardar/Cancelar del diseño y fondo.
