# Jancar Functional Lab v0.2.0

Continuación exclusiva de `experimental/jancar-functional-lab`, base `2a0483f8163f658e6f9523cdb07bfbe9a35e377e`. Se conservan los paquetes independientes, las dos carátulas y su controlador compartido. No hay cambios funcionales fuera de `lab/`, ni integración con v3.6/v3.7/main.

## Diagnóstico experimental

`JancarDiagnostic` coordina un endpoint inyectable independiente de `MediaBackend`. Está deshabilitado al abrir la aplicación: solo el botón **Iniciar solo lectura**, dentro de Herramientas → Diagnóstico, inicia la prueba. Las dos carátulas acceden al mismo panel. Device usa `AndroidJancarEndpoint`; simulator usa exclusivamente `SimulatedDiagnosticEndpoint`.

El endpoint real comprueba existencia, habilitación, exportación y permiso declarado del componente `com.jancar.services/com.jancar.services.media.MediaService`. Enlaza explícitamente con `BIND_AUTO_CREATE`: puede iniciar ese servicio, sin abrir fuentes ni actividades multimedia. Una denegación se registra; no se solicita una concesión privilegiada ni se evade.

La implementación propia `ReadOnlyMediaWire` usa únicamente los contratos auditados:

| Operación | Transacción IMedia | Datos |
|---|---|---|
| Fuente activa | 7 | int crudo, -1 inicialmente desconocido |
| Registrar información | 5 | Binder de IMediaInfoCallback |
| Retirar información | 6 | El mismo Binder |

Antes de esas transacciones comprueba el descriptor `com.jancar.services.media.IMedia`. No incluye métodos de transporte, setters, apertura/cierre de fuentes ni solicitudes de retransmisión global. El callback admite los cuatro mensajes auditados; conserva presencia de título/artista/imagen y estado/fuente crudos, descarta los textos y salta los bytes de imagen sin decodificarlos. Los eventos de zona o fuente mostrada no se confunden con fuente activa.

El trabajo de descriptor/transacciones/registro/retirada se ejecuta en un único hilo de trabajo. El enlace espera como máximo 3 segundos; el coordinador establece un límite de 5 segundos para la inicialización y de 60 segundos para la observación conectada. Se desconecta al salir de la actividad y no reconecta automáticamente. Rechaza inicios duplicados, ignora callbacks tardíos y detecta muerte/desconexión del servicio.

**Límite real:** Android no ofrece cancelación fiable de una transacción Binder síncrona bloqueada. El timeout deja de aceptar eventos y solicita unbind, pero el único hilo puede seguir ocupado. No se crean hilos nuevos para reintentar. La retirada puede figurar PENDING o UNREGISTER_FAILED: no se declara exitosa antes de terminar. Si ocurre, registrar el informe y cerrar el laboratorio; no intervenir el servicio OEM.

El panel muestra modelo/API/fecha, siete paquetes originales, servicio/permisos, estado, fuente y reproducción crudas, presencia de metadatos, callbacks y limpieza. Las lecturas son observaciones de esta aplicación, no prueba de funcionamiento físico.

## Funciones Android

MediaController conserva selección explícita y máscara de capacidades. Sus controles permanecen separados de IMedia. Música, FM, Bluetooth y ecualizador utilizan resolución legítima de actividades; el ecualizador intenta AudioSettings y después el panel estándar de efectos si existe. Se añade inventario visible de disponibilidad. El modo nocturno afecta solo a la ventana.

Volumen usa exclusivamente `STREAM_MUSIC`, con lectura posterior. `MuteRestore` guarda un volumen positivo, solicita cero y verifica la lectura. Restaura explícitamente solo si sigue en cero; si detecta otro nivel, descarta la restauración para evitar sobreescribir un cambio externo. No restaura automáticamente ni persiste el valor tras muerte del proceso. No controla ni promete silencio maestro OEM/FM/A2DP.

## Exportación y permisos

Se exporta JSON mediante `ACTION_CREATE_DOCUMENT` y el proveedor de documentos de Android. Escritura fuera del hilo principal; sin servidor, Internet ni permisos de almacenamiento. El usuario elige USB o guarda en Documentos y copia con el gestor normal. Si el proceso se destruye durante el selector, debe repetir exportación.

El informe usa una lista cerrada de campos. No contiene títulos/artistas/imágenes, contactos, cuentas, identificadores de teléfono, serial, fingerprint, rutas ni mensajes de excepciones. Solo estados/códigos, presencia de metadatos, modelo/API, fecha, paquetes conocidos y volumen.

Se conserva el único permiso solicitado `MODIFY_AUDIO_SETTINGS`. El servicio de acceso a sesiones se protege con `BIND_NOTIFICATION_LISTENER_SERVICE`, no lo solicita como permiso de cliente. Su habilitación es manual y opcional; no procesa notificaciones. Sin INTERNET, shared UID, HOME o permisos privilegiados.

## Pendiente de prueba física

Acceso efectivo a IMedia bajo UID propio, descriptor del firmware instalado, callbacks naturales, unidades no auditadas de otras fuentes, MediaSession publicada por apps OEM, efectos de STREAM_MUSIC en cada fuente y ecualizador accesible. No se implementaron controles OEM reales. Los endpoints de reproducción/pausa/anterior/siguiente siguen limitados al simulador para su prueba local.

Referencias oficiales consultadas: [IBinder](https://developer.android.com/reference/android/os/IBinder), [ServiceConnection](https://developer.android.com/reference/android/content/ServiceConnection), [selector de documentos](https://developer.android.com/training/data-storage/shared/documents-files). Los contratos OEM se contrastaron localmente con JADX y DEX, sin publicar código propietario.
