# Contrato multimedia comprobado y cuarentena

Referencia externa ya auditada: web-gdl/Laucher_8227L_JCAC10003,
e88da5330fdcb9c831ff6e53c35cba0e9c953698, 3.8.0, Unlicense.
No se volvió a clonar ni se ejecutaron sus scripts. Atribución conservada en
licenses/WEB_GDL_UNLICENSE.txt y auditoría anterior en continuity-2026-12-03/.

Evidencia primaria local: recovery_ivi-services.apk, com.jancar.services 300,
3.0.0.ac8227l_8229.e317fc8.20240620, SHA256
9b5198bfc3e932d7186c84a6ae4a1f65f997c325b8a8dea1c88c588c2c16fd85.
Se reutilizó su volcado DEX anterior. Los extractos y manifiesto desensamblado
quedan fuera de Git en recovery-v34-consolidation, no se redistribuyen.

## Operaciones verificadas por Proxy y Stub

Descriptor: `com.jancar.services.media.IMedia`. Todos los Proxy revisados usan
transact síncrono, flags **0**, Parcel de respuesta y readException. No son oneway.
Todas las peticiones comienzan con writeInterfaceToken del descriptor.

| Código | Método | Argumentos después del token | Respuesta después de excepción |
|---:|---|---|---|
| 5 | registerMediaInfoCallback | strong IBinder del callback | void |
| 6 | unRegisterMediaInfoCallback | strong IBinder del mismo callback | void |
| 7 | getActiveMedia | ninguno | int |
| 15 | play | ninguno | void |
| 16 | pause | ninguno | void |
| 17 | playPause | ninguno | void |
| 18 | prev | ninguno | void |
| 19 | next | ninguno | void |
| 22 | requestMediaInfoAndStateEvent | ninguno | void |

Anclas del volcado: IMedia$Stub alrededor de línea 737845; Proxy alrededor de
735467; getActiveMedia en dirección DEX 1e8850. Stub valida enforceInterface y
escribe excepción/resultado en los casos respectivos. El serializador permite
exclusivamente los códigos de esta tabla; ningún código system/car es aceptado.

## Callbacks

Descriptor: `com.jancar.services.media.IMediaInfoCallback`. Proxy y Stub están
alrededor de líneas 740682 y 741080 del volcado original.

| Código | Orden exacto después del token |
|---:|---|
| 1 onMediaChange | int type, String title, String artist, int width, int height, byte[] pixels, int index, int total, int favorite |
| 2 onPlayStateChange | int type, int state, int position, int duration |
| 3 onMediaZoneChanged | int, int |
| 4 onCurrentShownMediaTypeChanged | int type |

favorite es boolean codificado como entero 0/1. El método de callback 1 tiene la
firma `(ILjava/lang/String;Ljava/lang/String;II[BIIZ)V`; Proxy 1eb600–1eb708 escribe
los campos en ese orden y realiza transact con flags0. El receptor implementado
confirma recepción síncrona y procesa una copia acotada en el trabajador.
No se interpreta el callback4 como cambio efectivo de audio.

Las constantes del SDK local IVIMedia.Type comprueban MUSIC=0, RADIO=1, VIDEO=2,
A2DP=7, THIRD_PARTY=20 y NONE=-1. IVIMedia.MediaState comprueba STOPPED=1,
PAUSED=2 y PLAYING=3. Valores desconocidos conservan identificación numérica o
estado Android NONE. El tipo20 no identifica un paquete: no se asigna uno.

**Unidades de position/duration aún no comprobadas.** La referencia las llama
segundos, pero Proxy/Stub solo transmiten int y el SDK inspeccionado no establece
su unidad. Se conservan como rawPosition/rawDuration y no se trasladan a los campos
en milisegundos de MediaState. En MediaController sí se usan los milisegundos que
define Android. No se construye una barra de progreso a partir de la hipótesis Binder.

IVIMedia.ArtImage copia pixels a ByteBuffer y reconstruye Bitmap ARGB_8888 o
RGB_565 según el número de bytes. El parser propio exige dimensiones positivas
para un buffer, máximo 512×512, producto calculado en long, longitud exacta
ancho×alto×2 o ×4 y máximo 1 MiB. Parcel total limitado a 1 MiB+32 KiB antes de
copiarlo; cadenas limitadas a 4096 caracteres y texto mostrado a 200. Null/ausencia
de imagen no se sustituye por una portada ficticia. Datos truncados, sobrantes, negativos inválidos o token incorrecto rechazan el evento y limpian estado.

## Exportación e identidad del llamador

El manifiesto local declara MediaService exportado con acción
com.jancar.services.action.media y no declara permiso particular en ese servicio
ni un permiso global de aplicación. El proceso del fabricante usa shared UID
system; **Drive Home no lo utiliza**.

MediaService.onBind (1ee3ac) devuelve mBinder. MediaService$2.play/pause/prev/next
delegan en MediaCtrl; registerMediaInfoCallback delega mediante access$800 en
BaseService.addDeviceNode. Ese método comprueba null, evita duplicados por binder,
guarda el nodo y registra linkToDeath. La eliminación pasa por removeDeviceNode.
No se encontraron verificaciones explícitas de UID, firma o permiso de llamador
en esos caminos, el Stub o las entradas MediaCtrl inspeccionadas.

Eso **no demuestra** que una app normal pueda operar en la radio: quedan SELinux,
restricciones del firmware, dependencias posteriores y la correspondencia entre
el APK guardado y el instalado. No se afirma una auditoría exhaustiva de todos
los caminos del firmware. No se intenta eludir permisos ni obtener privilegios.

## Implementación y límite de producción

JancarContract implementa el contrato por separado del transporte. JancarMediaProvider
existente consume eventos verificados y limpia título/artista/carátula al cambiar
de tipo o perder el servicio, para no mezclar fuentes.

JancarBinderTransport es asíncrono, serializado y solo admite un IBinder entregado
explícitamente por inyección. **No tiene Context, bindService, descubrimiento ni
servicio Android registrado.** Registra callback5, solicita22, comprueba respuestas,
implementa muerte, reconexión explícita, cancelación por generación y retirada6.
La política de espera 1/2/5/10/30 segundos continúa comprobada en el proveedor;
no hay un bucle automático que intente enlazarse con servicios reales.

La fábrica forInjectedEndpoint solo es invocada por pruebas. El constructor normal
no conecta. MediaCoordinator rechaza JANCAR_QUARANTINED y MediaProvider.command de
Jancar devuelve siempre false. sendForTest del transporte sirve únicamente para
verificar serialización con Binder locales simulados. No hay una preferencia,
Intent exportado ni flujo normal capaz de suministrar un endpoint real.

No se desarrolló ISystem o ICar ni se importaron sus comandos. No se ejecutaron
transacciones contra servicios del equipo: todas las pruebas usan Binder simulados
de Robolectric API27. Pruebas incluyen buffers RGB565/ARGB, truncado, descriptores,
campos sobrantes, error de permiso, respuesta inválida, callbacks, cambio de fuente,
muerte, reconexión, retirada y proveedor existente con endpoint inyectado.
