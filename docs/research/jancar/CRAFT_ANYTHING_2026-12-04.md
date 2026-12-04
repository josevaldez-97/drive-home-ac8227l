# Continuación del análisis original con Craft Anything

Fecha: 4 de diciembre de 2026, America/Asuncion. Base documental: commit `8e5c5bc0147877292b67f81d3934b742d3677a8e`.

## Resultado y alcance

Se instaló Craft Anything 0.6.1 portable para Windows x64, se configuró su servidor MCP local para Codex y se ejecutaron consultas sobre los cinco APK originales. Los hashes coinciden con el [inventario anterior](README.md). Se contrastaron métodos concretos mediante el decodificador DEX de Craft Anything, JADX 1.5.7 y el dexdump de servicios ya existente. No se repitió una extracción ni una descompilación completa.

La carpeta privada JANCAR_TECHNICAL_LIBRARY está en otra PC, según el usuario. Git conserva el informe saneado, no sus resultados privados completos. Esta PC sí contiene copias idénticas de los cinco APK. Por ello se pudo investigar, pero no certificar cuáles eran todos los métodos incompletos de aquella ejecución. Se priorizaron los puntos abiertos del informe y los métodos con advertencias de JADX encontrados ahora.

**Aportes principales:** unidades de música local; publicación A2DP sin progreso; ubicación y consulta interna de presintonías; diferencia entre paso, búsqueda y siguiente presintonía; ausencia de una barrera de permiso declarada para IMedia y alcance de esa observación; selección de volumen y restauración de silencio; recursos concretos de brillo y conversiones. Land/AppLand ya estaban explicados en los informes históricos: aquí se corroboran, sin presentarlos como descubrimiento nuevo.

No se modificó Drive Home v3.6 ni se compiló o instaló una aplicación. No se ejecutó ADB, Binder contra la radio, root ni comandos de firmware, MCU, CANBUS, ACC o cámara. La radio no fue necesaria. Los APK, Java descompilado, listados DEX, configuraciones privadas y logs permanecen locales. Solo se publica esta síntesis y metadatos de evidencia saneados. No se empleó un agente de IA dentro de Craft Anything ni se enviaron los APK a un servicio externo.

## Instalación, procedencia e integración

| Elemento | Resultado observado |
|---|---|
| Distribución | `craft-anything-0.6.1-windows-x64-portable.zip`, release oficial `v0.6.1` |
| SHA-256 ZIP | `bd370fbaa2b44dbc13581db5ffd2bf66924ed40e433c7902212aa17ca781de54`, coincide con SHA256SUMS y el digest de GitHub |
| Ejecutables | CLI y aplicación gráfica incluidos; ambas firmas Authenticode resultaron `Valid`, firmante Learning Machines Inc |
| Ejecución | `craft-anything-cli --version` devuelve `0.6.1`; no se necesitó abrir la GUI |
| JADX | 1.5.7, ZIP oficial; SHA-256 `1755e4242ade71a077438723689f404079592ec7764a3a0572f98fef94ebcbf3`, coincide con digest de release |
| Java | Reutilizado JDK 17.0.17+10 local, comprobado ejecutando JADX; no se instaló otro runtime |
| Dependencias Android | Manifest, firmas, recursos, clases y bytecode funcionan con los parsers incorporados; JADX añade Java por clase |
| Herramientas opcionales | No se instalaron Claude Code, Ghidra, JEB, Frida ni Apktool. La disponibilidad anunciada en el catálogo no prueba que JEB u otros motores externos estén instalados |
| MCP Codex | Entrada `mcp_servers.craft-anything` reconocida por `codex mcp get craft-anything --json` |
| Transporte | stdio local, argumentos `--deep mcp --restricted --all-tools`; lista de 14 herramientas permitidas, limitada a inspección estática y evidencia |
| Respaldo | Copia previa íntegra de `config.toml`, con nombre `config.toml.before-craft-20261204-0905.bak`, conservada localmente |
| Prueba MCP | initialize, tools/list y tools/call reales: 244 herramientas anunciadas en modo restringido; consulta Android de IMedia ejecutada sin error. El límite de 14 se aplica en la configuración del cliente Codex |
| Activación en esta conversación | El servidor nuevo no aparece retroactivamente entre las herramientas de la conversación ya abierta. Se verificó con un cliente MCP local y se usó la misma CLI; una nueva sesión de Codex cargará la entrada |

Se configuraron las rutas de JADX y Java en los ajustes portables de Craft Anything. Se detectó una particularidad de esta instalación Windows: configurar el motor Java no bastó para que el lanzador `jadx.bat` encontrara Java; la primera prueba integrada falló con código 9009. Añadir `JAVA_HOME` al entorno MCP y al proceso de prueba resolvió el problema. La repetición `android_method_show` con `java_source=true` devolvió `status=ok`. No se alteró el PATH global.

La documentación del repositorio se consultó en su estado vigente y se clonó para inspección; el checkout documental era `43e0021289ee69ab641e5c24d32f6e13f21a1102`. Ese checkout y la release binaria no se consideran el mismo commit: las afirmaciones de funcionamiento proceden de pruebas del binario 0.6.1.

Fuentes: [release oficial](https://github.com/storytold/craft-anything/releases/tag/v0.6.1), [documentación general](https://github.com/storytold/craft-anything), [integración Codex](https://github.com/storytold/craft-anything/blob/43e0021289ee69ab641e5c24d32f6e13f21a1102/docs/codex.md), [MCP de Codex](https://developers.openai.com/codex/mcp/), [JADX 1.5.7](https://github.com/skylot/jadx/releases/tag/v1.5.7).

## Evidencia y comparación con JADX

El [índice DEX](CRAFT_EVIDENCE_INDEX.csv) identifica cada consulta por paquete, SHA-256 original, método, cobertura, ID de evidencia y SHA-256 del registro privado. Los offsets citados aquí son posiciones hexadecimales relativas al método en unidades de código DEX, no offsets de archivo ni números de línea Java. El índice permite solicitar una evidencia concreta a la biblioteca privada sin publicar su código.

Herramientas ejecutadas: `android_package_show`, `android_classes_find`, `android_class_show`, `android_method_show` y `android_resources_read` de Craft Anything; JADX CLI con `--single-class` y `--no-res`; lectura del dexdump previamente generado, SHA-256 y Authenticode de Windows; cliente MCP local y `codex mcp get`. El índice final contiene 47 consultas DEX con cobertura de instrucciones completa; se incluyen ambas sobrecargas relevantes de `setScreenBrightness`. Los manifiestos aportan 69 solicitudes de permiso y 29 componentes en total. Estos recuentos no representan una auditoría semántica completa de todos los métodos de los APK.

| Punto | JADX | Contraste DEX y conclusión |
|---|---|---|
| `Page_Main.ResponseClick` | Advierte duplicación y orden de switch | 1.242 instrucciones, cobertura completa; se siguieron también `musicAction` y `radioAction` para evitar interpretar una rama visual aislada |
| `AudioService.setParam` | Advierte fallo de inferencia de tipos (`ArgType.getObject`) pero produce cuerpo Java | 361 instrucciones completas; confirma stream 3 en `021a–021b`, rutas de plataforma y silencio corto en `0280/0289` |
| `Platform.identifyBoardType` | Advierte fallo al limpiar el switch de strings | 176 instrucciones completas; confirma que la elección depende del board ID y características detectadas, no solo de que el APK diga AC8227L |
| `AudioService.updateAmpParam` | Reconstruye selección de valor guardado o defecto | 52 instrucciones completas; actualiza límites/valor y solo aplica a plataforma si `apply=true` |
| IMedia | AIDL legible | `onBind`: 2 instrucciones; `IMedia$Stub.onTransact`: 292 instrucciones completas; descriptor de interfaz y despacho corroborados |
| Brillo | Java describe cálculo y evento de luces | DEX y recursos incorporados corroboran identificadores, parámetros y ramas; no se infiere el estado actual del ajuste |

Estas advertencias no equivalen a métodos ausentes o imposibles de analizar. Craft Anything aporta evidencia DEX independiente de la reconstrucción Java; no produjo una descompilación Java propia superior a JADX. Cuando se solicitó Java desde Craft Anything, el motor utilizado fue JADX.

Se reutilizó el dexdump previo: el SHA-256 de su `jancar-services.dex` coincide con `classes.dex` leído directamente del APK: `385e1eb98adda7cb2c4f848ba0b9f8b620fddbae470cab8ac14532c21f97b33e`. El listado anterior confirma `AudioService.setParam`, offset `021b`, llamada a `AudioManager.setStreamVolume`, igual que Craft Anything. No se volvió a extraer ese DEX.

## 1. Flujo multimedia hasta la acción

```mermaid
flowchart TD
  A[Page_Main: clic] --> B[musicAction / radioAction]
  B --> C[MediaBox]
  B --> D[Abrir app si falta fuente o título]
  C --> E[MediaManager SDK]
  E --> F[IMedia Binder de MediaService]
  F --> G[MediaCtrl y EventBus]
  G --> H[MediaService.onMediaControl]
  H --> I[Sesión OEM zona 1]
  H --> J[Sesión de terceros abierta]
  H --> K[Sesión OEM zona 2]
  I --> L[IMediaControlCallback de la fuente]
  K --> L
  L --> M[Música: App_Music / PlayerCore]
  L --> N[FM: RadioService y callback hacia App_Radio]
  L --> O[A2DP: cliente BluetoothManager]
```

`musicAction(2)` y `radioAction(2)` llegan a `MediaBox.doPlayPause` si la fuente y el título cumplen sus condiciones. Si no, abren la app correspondiente y regresan: un clic puede abrir una interfaz en vez de enviar transporte. `MediaBox.doPlayPause` llama a `MediaManager.playPause` en `0004`. El manager se enlaza mediante `BaseManager` a la acción media, paquete `com.jancar.services`, y convierte el Binder en IMedia.

`MediaService$2.playPause`, offset `0000`, delega a `MediaCtrl.playPause`; este publica el evento que recibe `MediaService.onMediaControl`. La selección general prioriza sesión OEM de zona 1, después sesión de terceros abierta y finalmente OEM de zona 2 (`MediaService.playPause`: llamadas en `0007`, `0017`, `0022`). `JancarMediaSession.playPause` llama al callback registrado por la fuente en `000d`.

En música local el listener de `App_Music` termina en reproducción/pausa o cambio de pista por `PlayerCore`. Para A2DP delega a `A2DPService`, que usa el manager Bluetooth OEM. En FM, siguiente/anterior multimedia se devuelven por `IRadioCallback` a `App_Radio`, cuyo listener programa `nextRadio/prevRadio`: son presintonías, no necesariamente una búsqueda de señal. Los callbacks de información y estado recorren la dirección inversa hacia el launcher.

La existencia de una sesión Android con callbacks de transporte y la falta de publicación de metadatos estándar ya estaban documentadas. Este informe no vuelve a presentarlas como hallazgos nuevos ni considera validado un control desde una identidad Android normal.

## 2. Permisos exigidos por IMedia

En este APK, la aplicación y el componente `MediaService` no declaran permiso de acceso; el servicio declara `exported=true`. `onBind` devuelve directamente `mBinder`. La clase base y las rutas de transporte examinadas no comprueban UID, firma ni un permiso Android del llamador. `IMedia$Stub.onTransact` usa `Parcel.enforceInterface`, que verifica el descriptor del protocolo: no es una autorización por firma o permiso Android.

Por tanto, **no hay evidencia estática de que IMedia exija al cliente `MEDIA_CONTENT_CONTROL`, UID system o la firma OEM** en esas rutas. Que el servidor solicite permisos privilegiados y use UID compartido system no implica que el cliente deba poseerlos. Tampoco demuestra acceso efectivo: políticas de Android/SELinux, firmware instalado, disponibilidad del servicio y ramas no recorridas pueden afectar el enlace y la operación. No se realizó ninguna prueba de acceso ni se propone evadir una denegación.

La enumeración de sesiones Android es una interfaz diferente: requiere `MEDIA_CONTENT_CONTROL` o un listener de notificaciones autorizado por el usuario, conforme a [MediaSessionManager](https://developer.android.com/reference/android/media/session/MediaSessionManager#getActiveSessions(android.content.ComponentName)). No trasladar ese requisito automáticamente al contrato IMedia propietario.

## 3. Unidades y productores

| Productor | Resultado estático nuevo | Límite |
|---|---|---|
| Música local, backend Android | `AndroidMediaPlayer.getDuration/getCurrentPosition` delegan al MediaPlayer Android; milisegundos. `App_Music` copia los valores a su estado y los pasa sin escala a `MediaManager.setMediaState` | No se midió una canción real |
| Música local, IJK | `IjkPlayer` devuelve por conversión a int los valores de su reproductor; no hay división por 1.000 en el wrapper | La semántica interna del IJK empaquetado no se verificó de forma independiente; no extrapolar solo por nombre |
| A2DP desde Música | `App_Music.setMediaState`, offset `0039`, envía posición/duración `0,0` | No es progreso real ni prueba de duración cero de la canción |
| A2DP desde Bluetooth | `App_Bt.setMediaState` también envía `0,0`; el callback ID3 recibe un long de duración pero no lo incorpora al estado multimedia publicado | Unidad de la duración ID3 no cerrada: falta el productor `com.jancar.btservice` |
| FM | Publica estado multimedia con `0,0` | FM no tiene duración de pista en esta ruta |

El backend Android está respaldado por la [documentación de MediaPlayer](https://developer.android.com/reference/android/media/MediaPlayer#getDuration()). La UI no debería convertir indiscriminadamente todos los datos OEM a segundos ni animar un progreso A2DP inventado.

## 4–5. Presintonías, sintonizar y buscar

Las presintonías se conservan en la base privada `radio.db`, tabla `Table_Station`, con frecuencia, banda, posición y nombre RDS. `DB.getListFromDB` carga las listas de la app; `DB.getIndexStation(pos)` consulta la frecuencia de una posición y banda actual mediante SQL, sin sintonizar (`rawQuery` en `002c`). Esta es una consulta interna, no una API exportada para otros UID. Los valores guardados reales no están en el APK.

El contrato IRadio no tiene un getter de lista de presintonías. Se inspeccionó además su implementación `getI`: devuelve sensibilidad, LOC/RDS, región, estéreo, antena, última frecuencia o TX según identificador; no devuelve la tabla. El manifiesto FM no ofrece un proveedor de esta base. `FmService.ServiceBinder.getService` es un Binder local que devuelve el objeto Java del servicio; su exportación no permite usar ese objeto en otro proceso mediante un cast. No se identificó un camino legítimo desde Drive Home para leer todas las presintonías sin intervención OEM.

| Operación | Efecto original |
|---|---|
| `setFreq` | Solicita la frecuencia indicada; puede abrir/cambiar banda y publicar estado según la ruta |
| `App_Radio.next/prev` | Paso de frecuencia mediante `step`, salvo variantes de dispositivo que usan scan; con radio interna calcula incremento/decremento |
| `seekNext/seekPrev` | Búsqueda de señal mediante scan o JNI; las variantes MingShang intercambian ciertas rutas de step/scan |
| `nextRadio/prevRadio` | Avanza/retrocede posición en la lista actual con retorno circular y después sintoniza la frecuencia guardada |
| `scanAll` / autoscan | Búsqueda múltiple; algunas rutas reconstruyen y guardan listas. No sirve como consulta inocua de presintonías |

En `nextRadio`, `0000` obtiene la lista y `0021` llama a `setFreq`. El significado de NEXT depende de la ruta de entrada; no implementar un único botón que mezcle pista siguiente, paso de frecuencia y presintonía siguiente.

## 6–7. Volumen, silencio y restauración

`AudioService.getActiveVolumeParam` elige master 10, llamada 12, timbre 13 o secundario 18; puede forzar master. El parámetro 11 es el stream multimedia Android. `setParam(11,valor)` termina en `AudioManager.setStreamVolume(3,valor,0)` (`021a–021b`). Esto no equivale por sí solo al control master de todas las fuentes.

Se siguió también una implementación concreta, `Platform_AutoChips_8227l_8229`: su `platformSetAudioParam(10,valor)` transforma la escala OEM con MT6323 y ajusta streams multimedia, alarma y navegación; para llamada y timbre usa otros streams. La transformación OEM 0–40 es no lineal: por ejemplo, 10 pasa a 70 y 40 a 100 para su escala multimedia, mientras alarma usa otra tabla. Esos números no deben aplicarse a una app Android corriente ni interpretarse como porcentaje universal. La selección de esta implementación depende de `Platform.identifyBoardType`, el board ID y detección de hardware. **No quedó establecido que sea la rama activa de la radio.**

El silencio lógico usa parámetros 1/2 y coexiste con silencios temporales internos. En la rama indicada `platformSetMute` silencia streams 3 y 11 y baja alarma; al restaurar recupera el volumen de alarma conservado. `updateBluetoothVolume` memoriza el silencio previo al entrar en llamada/timbre y lo repone al volver a master. `internalUnMute` solo quita el silencio físico si `allowUnMute` lo permite y el parámetro lógico no continúa silenciado; no fuerza la restauración del volumen de usuario.

La navegación conserva su volumen, escribe cero durante su silencio y restaura el valor memorizado al salir; evita guardar ese cero como preferencia. Las protecciones de llamada de emergencia y los temporizadores condicionan varias ramas. Esto es evidencia del código, no una prueba de audio físico. Una implementación propia debe dejar esta coordinación al OEM y no intentar reproducirla con una secuencia ciega de ceros y restauraciones.

## 8. Ecualizador y entradas de ajustes

`AudioInfo.setEqMode` actualiza modo 32, ganancias por banda y parámetros Q. Modificar ganancias personalizadas sale del modo predefinido y guarda parámetros de usuario. En la implementación AC8227L anterior se usa `EqualizerUtil`; su constructor crea `android.media.audiofx.Equalizer` para sesión 0. El APK contiene configuración de cinco bandas para MT6323, pero número/rango efectivos dependen de la plataforma y del motor de efectos.

El launcher referencia `com.jancar.audiosettings.ui.activity.MainActivity` y `com.jancar.audiosettings.ui.activity.VolumeActivity` en el paquete `com.jancar.audiosettings`. Esos nombres se corroboraron en las constantes y llamadas originales. **Ese APK no está entre los cinco:** no se comprobó aquí su exportación, permiso, instalación ni accesibilidad desde otra app. Una referencia a una actividad no certifica que se pueda abrir. No se debe sustituir el ecualizador OEM por un efecto global propio sobre sesión 0.

## 9. Perfiles de brillo

`getCurrentBrightnessId` devuelve día 1 con luces apagadas y noche 0 con luces encendidas; -1 selecciona el actual. Los valores persisten por separado en preferencias `screen_brightness`, claves `day/night`. Cambiar el perfil inactivo solo lo guarda y notifica; aplica al sistema cuando coincide con el actual.

El evento de faros aplica noche si está habilitado el ajuste automático; apagar faros vuelve al valor de día. El estado inicial del objeto `mLightOn=false` no prueba que físicamente estén apagados.

Los recursos originales `integer` declaran `max_screen_brightness=100`, mínimo 0, día inicial 70 y noche inicial 40. Sus IDs son `0x7f090008`, `0x7f09000a`, `0x7f090005` y `0x7f090006`. Son valores por defecto del APK, no ajustes actuales ni prueba de que no existan overlays del firmware.

La escritura desactiva el brillo automático Android y transforma hacia `Settings.System.screen_brightness`: modo lineal escala por máximo; otra rama usa factor 1,5 salvo el máximo; limita el valor superior a 255. Puede invertir la escala y aplicar corrección de borde según plataforma. La lectura del ajuste global usa una inversión adicional en su helper. Por ello no asumir correspondencia directa entre valor OEM, brillo Android y luminosidad física. `setScreenBrightnessScope` tiene cuerpo vacío: la firma por sí sola no acredita cambio de rango. No se tocaron retroiluminación, GPIO ni apagado físico.

## 10. Land y AppLand

Ya constaba en el [mapeo histórico](../../historico/MAPEO_HOME_OCULTOS_JANCAR_AC8227L.md): Land selecciona el layout principal horizontal y AppLand el del catálogo de aplicaciones; no son permisos, servicios multimedia ni perfiles de hardware. Los métodos `getStrZipLayout/getStrZipLayoutApp` se corroboraron con DEX. La orientación se decide comparando ancho y alto, incluyendo el caso cuadrado como horizontal. La asociación y normalización de Land 93/AppLand 46 se conserva tal como estaba documentada. No se cambió ni probó una combinación.

## 11. Dependencias originales que faltan

| Material | Presencia y consecuencia |
|---|---|
| Cinco APK originales | Presentes y verificados; firmas v1/v2 reconocidas y v2 verificada por Craft Anything |
| `com.jancar.btservice` | Ausente del conjunto primario; los clientes contienen interfaces y managers, pero falta el productor Bluetooth para cerrar unidades ID3 y rutas internas |
| `com.jancar.audiosettings` | Ausente; bloquea comprobación de manifiesto y entradas EQ/volumen |
| Configuración y estado del firmware | Faltan inventario actual, board ID/configuración seleccionada, overlays, UID/permisos concedidos y políticas SELinux efectivas |
| Base `radio.db` | Ausente; se conoce esquema y consulta, no las frecuencias guardadas actuales. No se intentó leer datos privados del dispositivo |
| Bibliotecas nativas empaquetadas | Servicios incluye `libJanCarIVI.so`; FM `libfmjni.so`; música las tres IJK; launcher y otros incluyen `libZipUtil.so`. No se presentan como archivos faltantes |
| Dependencias nativas transitivas y HAL | El inventario de libs del APK no demuestra que sus dependencias del sistema estén completas. No se inspeccionó ni extrajo firmware ni se ejecutó JNI en Windows |
| Biblioteca privada de la otra PC | Faltan registros completos y lista exacta de fallos previos; los nuevos resultados quedan conservados localmente con sus hashes |

## Matriz de permisos y límites de acceso

El [inventario de permisos solicitados](CRAFT_REQUESTED_PERMISSIONS.csv) y los [componentes originales](CRAFT_COMPONENTS.csv) proceden de los cinco manifiestos. Una solicitud no prueba concesión y un permiso del servidor no se convierte automáticamente en requisito del cliente.

| Función | Barrera acreditada / acceso esperado | Estado efectivo |
|---|---|---|
| Enlace y transporte IMedia | Servicio exportado sin permiso de aplicación/componente; sin verificación de identidad en las rutas examinadas | Pendiente de instalación real; no afirmar que exige firma OEM ni que cualquier app puede operarlo |
| MediaSessionManager Android | Permiso privilegiado `MEDIA_CONTENT_CONTROL` o acceso de listener concedido por usuario | No comprobado ni concedido en esta sesión |
| Volumen estándar propio | API AudioManager y permiso normal `MODIFY_AUDIO_SETTINGS`, según operación | El rango real debe consultarse; no demuestra master FM/BT |
| Audio/EQ OEM | AudioService exportado sin permiso declarado; lógica adicional de plataforma y estado | No se probaron Binder, efectos globales ni hardware |
| Brillo de ventana propia | Ajuste de la ventana de la propia app | Propuesta limitada a Drive Home, no al sistema completo |
| Brillo global Android | `WRITE_SETTINGS` y autorización especial correspondiente | No concedida; identidad system del OEM no es una vía para la app propia |
| Presintonías privadas | Aislamiento de datos de `com.jancar.radio`; no proveedor de tabla ni getter remoto identificado | Sin ruta externa legítima demostrada |
| UI de audio | Depende del manifiesto del APK audiosettings ausente | No verificable con los cinco APK |
| Receptor Bluetooth OEM | El manifiesto Bluetooth protege un receptor con `com.jancar.btservice.permission` | No atribuirlo a IMedia; falta definición del permiso en btservice |
| Operaciones privilegiadas del servidor | Hay solicitudes como REBOOT, DEVICE_POWER, FORCE_STOP_PACKAGES y otras | Fuera de implementación propia y fuera de pruebas; concesiones actuales no inferidas |

## Propuestas propias para una rama futura de Drive Home

1. Mantener accesos a las aplicaciones originales con resolución de componente, exportación, permiso y disponibilidad en runtime. AudioSettings solo después de verificar su APK o resolución real.
2. Modelo multimedia propio con fuente explícita, estado y procedencia. Música local Android: milisegundos. A2DP `0,0`: duración desconocida y progreso no disponible; no simularlos. Confirmar cada productor antes de aplicar una conversión.
3. Conservar como primera opción MediaController sobre un token elegido y acceso especial activado manualmente. El análisis estático de IMedia permite estudiar un adaptador, pero no autoriza darlo por operativo: diseñar primero un diagnóstico de enlace/callbacks, con manejo de SecurityException y sin comandos ni apertura de fuentes automática.
4. Separar en la UI pista, presintonía y búsqueda. Sin una consulta pública de presintonías, abrir la app FM o permitir una lista propia claramente separada; no presentarla como lista OEM sincronizada.
5. El volumen Android debe mostrar el rango leído del stream y describir su alcance. No copiar la tabla MT6323, manipular streams internos del firmware ni asumir que controla todo el audio. Para master/EQ, conservar la UI OEM.
6. Guardar perfiles visuales propios de día/noche y, si procede, brillo de la propia ventana. No escribir ajustes globales, propiedades del vehículo ni perfil OEM de forma automática.

Estas son propuestas de implementación independiente, no código OEM reutilizable ni cambios aplicados a v3.6.

## Comprobaciones posteriores que requieren la radio

| Incógnita pendiente | Prueba futura acotada |
|---|---|
| Acceso efectivo IMedia | Confirmar paquete/firmware, políticas y enlace/callbacks bajo UID propio; sin operaciones de control en la primera etapa |
| Unidad/ruta IJK y progresos | Comparar observación de una pista conocida y valores publicados; A2DP requiere además cerrar productor btservice |
| Presintonías | Observar UI OEM y solicitar interfaz documentada al fabricante; no root ni lectura de base privada |
| Rama de audio y efectos | Identificar configuración activa antes de cualquier prueba de volumen; no inferirla del nombre comercial |
| Silencio/restauración | Validación manual posterior por fuente, con un protocolo específico; no ejecutar secuencias extraídas del código |
| AudioSettings | Comprobar instalación, manifiesto y resolución desde identidad propia antes de abrir |
| Brillo | Contrastar valor de perfil, ajuste Android y observación de pantalla con autorización explícita para cualquier cambio |

No se incluyen pruebas de MCU, CANBUS, ACC, cámara, claves de plataforma o evasión de permisos. La falta de prueba física se conserva como límite y no impidió completar el análisis estático descrito.
