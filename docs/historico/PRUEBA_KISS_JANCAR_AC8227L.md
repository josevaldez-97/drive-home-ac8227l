> Informe histórico saneado. Su estado corresponde a su fecha; consultar ESTADO_ACTUAL.md para la situación vigente. Algunos enlaces a binarios/evidencias originales son referencias al archivo local privado y no se distribuyen.

# Primera prueba funcional de KISS con Jancar — AC8227L

Fecha: 23 de octubre de 2026, America/Asuncion.

## Resultado y estado final

**KISS coexistió con Jancar durante la prueba. FM y música local continuaron sonando con KISS visible; Bluetooth mostró su interfaz normal y conservó su estado.** El botón Inicio regresó directamente a Jancar, y la apertura explícita de Jancar por ADB también funcionó.

Estado final comprobado por ADB y por la persona usuaria:

- Jancar visible, con iconos y fondo originales; audio normal.
- HOME resuelve a `com.android.launcher3/com.jancar.launcher.act.ActLauncher`.
- Jancar permanece instalado, habilitado y residente con PID 1197.
- KISS queda instalado como `fr.neamar.kiss`; nunca se seleccionó como HOME.
- Los servicios OEM observados permanecieron activos. No se probaron cámara, MCU, CANBUS, volante, reposo o encendido.

**Incidencia importante:** instalar un segundo launcher hizo que Android dejara HOME temporalmente sin elección única y resolviera al selector. Se restableció únicamente Jancar mediante el mecanismo estándar. Por eso no sería correcto decir que el predeterminado nunca tuvo una transición durante la instalación. No se eligió KISS en ningún momento.

## Verificación previa

Se tomó como referencia JANCAR_LIVE_MAPPING_AC8227L.md y se utilizó exclusivamente `<IP_LOCAL>`, verificado con estado `device`, modelo `8227L_demo` y hardware `ac8227l`. Cada bloque de operaciones volvió a comprobar la identidad. No se consultó otro Android ni se reutilizaron conexiones de XQ4.

La persona usuaria confirmó que el vehículo estaba estacionado y que podía observar pantalla y escuchar audio. Antes de instalar:

| Dato | Estado registrado |
|---|---|
| HOME | com.android.launcher3/com.jancar.launcher.act.ActLauncher |
| Primer plano | Ese mismo componente, tarea t1 |
| Proceso Jancar | com.android.launcher3, PID 1197 |
| Memoria Jancar | 104.483 KiB PSS, aproximadamente 102,0 MiB |
| MemAvailable | 998.660 KiB, aproximadamente 975,3 MiB |
| KISS previo | No instalado |

Se guardaron en la PC los registros de actividad reanudada, foco de ventana, procesos, memoria, resolución HOME y servicios relevantes. No se guardaron títulos musicales, contactos, números, ubicación o contenido del USB.

## APK e instalación

Se reutilizó el APK oficial de F-Droid previamente descargado y analizado durante este proyecto. No se buscó una versión en sitios de terceros.

| Campo | Verificación |
|---|---|
| Fuente previamente documentada | https://f-droid.org/repo/fr.neamar.kiss_224.apk |
| Paquete | fr.neamar.kiss |
| Versión | 3.26.0; versionCode 224 |
| minSdk / targetSdk | 21 / 36; API 27 supera el mínimo |
| ABI | No contiene bibliotecas nativas en lib/; no exige ARM64 |
| Actividad principal | fr.neamar.kiss.MainActivity, exportada en su manifiesto |
| Tamaño | 2.205.788 bytes |

SHA-256 verificado antes de instalar:

```text
da6ab0b1219ad3b5ee573698523fb15d60a918083e0843f94a03c1b12e1098c9
```

Se ejecutó una sola instalación mediante `adb -s <autoradio> install <APK verificado>`, sin `-r`, `-g`, downgrade ni opciones de sustitución. Resultado del instalador: `Success`. Package Manager confirmó versión y paquete instalados.

El hash confirma que se usó la misma copia previamente obtenida de la fuente documentada. No se presenta como una nueva auditoría independiente de firma/cadena de distribución.

### Permisos observados

El manifiesto solicita READ_CONTACTS, CALL_PHONE, READ_PHONE_STATE, EXPAND_STATUS_BAR, REQUEST_DELETE_PACKAGES, QUERY_ALL_PACKAGES, ACCESS_HIDDEN_PROFILES, SET_ALARM y su permiso interno de receptor. Algunos permisos corresponden a APIs posteriores y no implican capacidades implementadas por este Android.

**Android informó READ_CONTACTS, CALL_PHONE y READ_PHONE_STATE concedidos después de la instalación**, aunque no se usó `-g` ni se aceptaron solicitudes de permisos durante la prueba. Es un comportamiento de concesión observado en este firmware, no una concesión manual realizada por el agente.

Se informó a la persona usuaria y se ofreció revocar únicamente esos tres permisos de KISS. Eligió **“Dejarlos como están y documentarlo”**. Se respetó esa decisión: no se otorgaron ni revocaron permisos manualmente. No se leyeron contactos o registros telefónicos para comprobarlos. Esto tampoco demuestra si KISS accedió internamente a esos datos; no se auditó su almacenamiento privado.

## HOME tras instalar y recuperación de la selección OEM

La primera consulta tras instalar devolvió:

```text
android/com.android.internal.app.ResolverActivity
```

Jancar seguía visible y su PID no había cambiado. Para cumplir la instrucción de mantener Jancar como predeterminado, antes de abrir KISS se ejecutó exclusivamente:

```text
adb -s <IP_LOCAL> shell cmd package set-home-activity --user 0 com.android.launcher3/com.jancar.launcher.act.ActLauncher
```

Resultado: `Success`. La consulta siguiente y las posteriores devolvieron Jancar. Esta operación restaura la selección original; es una escritura de preferencia que se documenta expresamente. No se empleó para seleccionar KISS.

## Apertura temporal de KISS

Se abrió con componente explícito, sin solicitar selección de HOME:

```text
adb -s <IP_LOCAL> shell am start -n fr.neamar.kiss/.MainActivity
```

La actividad reanudada fue KISS. En la primera captura inmediata el foco de ventana fue transitoriamente nulo; una muestra posterior lo confirmó en KISS. La captura local y la persona usuaria confirmaron la interfaz visible y funcional.

En 1024×600 horizontal se observaron la barra de búsqueda, indicaciones iniciales e iconos sobre el fondo OEM existente, con la barra superior del sistema. No hubo un defecto visual bloqueante observado o comunicado. No se personalizó el diseño, añadieron widgets ni midieron tiempos de respuesta. La persona usuaria indicó que KISS responde normalmente.

## Pruebas funcionales

Las aplicaciones OEM se abrieron mediante sus componentes exportados por ADB, como permite el procedimiento. No se configuraron accesos ni favoritos dentro de KISS. Abrir una app OEM la pone en primer plano y deja KISS detrás; para verificar audio con KISS realmente visible se volvió después a KISS y se pidió confirmación auditiva.

| FUNCIÓN | CON JANCAR HOME | CON KISS VISIBLE | RESULTADO | DEPENDENCIA OBSERVADA |
|---|---|---|---|---|
| HOME OEM | Jancar seleccionado antes de instalar y restablecido tras la incidencia | Siguió resolviendo a Jancar mientras KISS se abría explícitamente | Inicio volvió directamente a Jancar, sin selector al probarlo | Jancar permaneció residente |
| FM | Actividad OEM independiente, identificada en el mapeo previo | Se abrió FM desde la sesión experimental y se volvió a KISS; la persona usuaria confirmó que seguía sonando | Interfaz correcta, audio audible y continuidad con KISS visible | com.jancar.radio, FmService, RadioService y audio OEM activos; Jancar también activo |
| Bluetooth | Interfaz y servicios separados del launcher | Se abrió la interfaz OEM desde KISS y se regresó a KISS | Interfaz normal y estado conservado, confirmados; sin emparejar ni llamar | bluetooth, btservice y servicios centrales activos. No se validó una llamada ni audio BT |
| Música local | Actividad OEM identificada; no había prueba previa de reproducción en el mapeo | Se reprodujo un archivo existente, se probaron pausa/reanudar y siguiente/anterior, y se volvió a KISS | Interfaz, audio y controles correctos; música continua con KISS visible | com.jancar.music y servicios centrales de audio/media/vehículo activos; Jancar también activo |
| Retorno a KISS | No reemplaza HOME | Aperturas explícitas devolvieron el foco a KISS | Correcto en las muestras; continuidad de audio confirmada | Mismo proceso KISS durante la prueba |
| Recuperación Jancar | Componente original conocido | Desde KISS se abrió explícitamente Jancar por ADB | Actividad y foco Jancar, HOME Jancar y confirmación visual final | No requirió desinstalar KISS ni reiniciar |

Componentes utilizados:

```text
FM:        com.jancar.radio/.activity.RadioMainActivity
Bluetooth: com.jancar.bluetooth/.ui.MainActivity
Música:    com.jancar.music/.activity.MainActivity
KISS:      fr.neamar.kiss/.MainActivity
Jancar:    com.android.launcher3/com.jancar.launcher.act.ActLauncher
```

No se cambiaron emisoras, volumen, ajustes de audio, emparejamientos o archivos del USB por ADB. Los controles de música los probó manualmente la persona usuaria conforme al procedimiento. Reproducir y pausar puede actualizar el historial/estado interno normal de la app, sin editar los archivos musicales.

## Jancar y servicios durante la prueba

- Jancar conservó el PID **1197** desde el estado previo hasta el final. No se ejecutaron force-stop, limpieza de datos, deshabilitación ni desinstalación.
- KISS conservó el PID **2455** desde su primera apertura hasta la muestra final. No hubo cierres o crash loop observados en las muestras y la comprobación visual; esto no equivale a una prueba de estabilidad prolongada o a haber leído todos los logs.
- El proceso central `com.jancar.services` siguió con PID 775; btservice con PID 1061, Bluetooth OEM con PID 1144 y radio con PID 1573. El reproductor local siguió con PID 24169.
- Se siguieron observando los servicios centrales MainService, AudioService, MediaService, SystemService, CarService, RadioService, NavigationService y los servicios FM/BT. La presencia de servicios de cámara o vehículo se consultó pasivamente; no se ejercieron sus funciones.
- El análisis previo muestra callbacks y receptores del launcher. En esta prueba su residencia y los servicios permanecieron, pero **no se midió entrega individual de eventos a Jancar mientras KISS estaba visible**. No se infiere recepción de teclas/CAN/MCU a partir de un PID estable.
- **No puede determinarse si FM/BT/Música funcionarían sin el proceso Jancar:** no se lo mató para experimentar. Lo demostrado es coexistencia con la infraestructura OEM conservada.

## Memoria y estabilidad

Se usaron MemAvailable de /proc/meminfo y la primera columna TOTAL de dumpsys meminfo como PSS, expresada abajo en MiB. RSS y memoria virtual no se interpretan como consumo exclusivo.

La primera apertura dio unos 24 MiB de PSS de KISS, y una muestra posterior durante su inicio llegó a unos 74 MiB. Después de volver desde las apps OEM se observaron valores menores. Esa variación impide afirmar que KISS “solo consume 24 MB”. La tabla de muestras al final permite revisar los valores reales.

La memoria disponible no mostró agotamiento en las muestras; Jancar y servicios siguieron residentes. La comparación no es un benchmark controlado: hay cambios de foreground, cachés, memoria compartida e indexación inicial de aplicaciones. Tampoco se concluye un ahorro de RAM por haber añadido KISS.

## Recuperación probada y estado que queda

Se comprobó primero el botón Inicio: la persona usuaria confirmó que volvió directamente a Jancar sin selector. ADB confirmó Jancar en actividad y ventana y como HOME.

Después se abrió KISS una vez más y se ejecutó la recuperación explícita:

```text
C:\platform-tools\adb.exe -s <IP_LOCAL> shell am start -n com.android.launcher3/com.jancar.launcher.act.ActLauncher
```

La muestra final mostró Jancar reanudado y con foco, con el mismo PID 1197 y como HOME. La persona usuaria confirmó **“Sí, Jancar original y audio normal”**. El comando abre la pantalla y no cambia por sí solo el predeterminado.

Para una repetición futura se debe comprobar primero `adb devices -l`, modelo y hardware en esa IP; no continuar si cambia la identidad. Si Android volviese a resolver al selector, la restauración estándar de Jancar documentada arriba ya fue aceptada por este firmware. No usarla para seleccionar KISS en esta fase.

KISS **se mantiene instalado**: no se desinstaló automáticamente y no se detectó un conflicto funcional persistente en lo probado. Sus permisos quedaron como indicó la persona usuaria. La prueba no autoriza desinstalarlo, alterar sus permisos ni cambiar HOME después del cierre. Si más adelante se decide retirarlo, debe autorizarse por separado y afectar exclusivamente a `fr.neamar.kiss`; se perderían sus preferencias, no los paquetes Jancar.

## Errores, incidencias y límites

1. **Selector HOME tras instalar:** detectado y corregido restableciendo únicamente Jancar. Es el efecto más importante para futuras instalaciones de launchers.
2. **Permisos sensibles concedidos por Android:** documentados y conservados por elección expresa de la persona usuaria.
3. **Foco de ventana nulo en la primera lectura de KISS:** transitorio; las siguientes lecturas, captura y confirmación visual fueron correctas.
4. **Consumo inicial variable:** se registró, sin ocultar el pico ni extrapolar la primera muestra.
5. No se ensayó KISS seleccionado como HOME. No se probaron cámara de reversa, CANBUS, MCU, volante, suspensión, encendido, firmware, root o reinicios. No se emitieron intents técnicos a esas funciones.
6. Las funciones no probadas no pueden declararse intactas por una prueba funcional específica. Sus paquetes/servicios se conservaron y no se les aplicaron modificaciones.

## Conclusiones solicitadas

### ¿KISS puede coexistir con Jancar?

**Sí, durante esta primera prueba.** Ambos procesos permanecieron activos y los accesos OEM y retornos funcionaron. Jancar quedó como HOME al finalizar. La instalación inicialmente requirió restablecer su selección, y los permisos de KISS requieren tener presente la decisión documentada.

### ¿FM funciona con KISS en primer plano?

**Sí, se confirmó audio continuo con KISS visible**, después de abrir la FM OEM y volver a KISS. No se probó FM con Jancar detenido.

### ¿Bluetooth funciona?

**Su interfaz y estado conservado sí se comprobaron**, con servicios activos y retorno normal. No se probaron emparejamientos nuevos, llamadas ni reproducción Bluetooth; no se extiende la conclusión a esas funciones.

### ¿Música funciona?

**Sí:** reproducción local, audio, pausa/reanudar y siguiente/anterior confirmados manualmente. La música continuó con KISS visible. No se modificaron archivos del USB.

### ¿Jancar debe permanecer activo?

**Debe conservarse activo para el alcance validado.** No se demostró que sea técnicamente indispensable para cada función, pero toda evidencia positiva se obtuvo con él residente. No hay base para detenerlo, deshabilitarlo o retirarlo.

### ¿Es seguro pasar a una prueba temporal como HOME?

**Los resultados permiten planificar una prueba posterior, pero no certificarla como segura para todas las funciones.** Primero debe autorizarse esa fase y definir una prueba estacionaria con recuperación y sin tocar la infraestructura OEM. La integración de eventos, cámara, volante y reposo sigue sin validarse. Por ahora se recomienda mantener Jancar como HOME y usar KISS solo por apertura explícita.

## Anexo: muestras de memoria y procesos

| Etapa | Hora local | Primer plano | PID Jancar | PID KISS | PSS Jancar MiB | PSS KISS MiB | MemAvailable MiB |
|---|---|---|---:|---:|---:|---:|---:|
| 00_previo | 15:44:47 | com.android.launcher3 | 1197 | — | 102.0 | — | 975.3 |
| 01_instalado | 15:45:14 | com.android.launcher3 | 1197 | — | 121.6 | — | 946.2 |
| 02_kiss_visible | 15:45:59 | fr.neamar.kiss | 1197 | 2455 | 72.8 | 24.0 | 984.3 |
| 03_kiss_estable | 15:46:56 | fr.neamar.kiss | 1197 | 2455 | 67.7 | 74.0 | 1001.6 |
| 04_fm | 15:47:19 | com.jancar.radio | 1197 | 2455 | 71.3 | 19.3 | 974.1 |
| 05_kiss_fm_audio | 15:48:08 | fr.neamar.kiss | 1197 | 2455 | 53.4 | 24.0 | 992.9 |
| 06_bluetooth | 15:49:16 | com.jancar.bluetooth | 1197 | 2455 | 52.5 | 25.7 | 986.3 |
| 07_retorno_bt | 15:49:47 | fr.neamar.kiss | 1197 | 2455 | 52.5 | 28.5 | 990.1 |
| 08_musica | 15:50:08 | com.jancar.music | 1197 | 2455 | 52.4 | 22.7 | 967.3 |
| 09_kiss_musica_audio | 15:51:11 | fr.neamar.kiss | 1197 | 2455 | 54.1 | 27.4 | 961.9 |
| 10_home_boton | 15:52:55 | com.android.launcher3 | 1197 | 2455 | 56.4 | 22.4 | 971.0 |
| 11_antes_recuperacion | 15:53:20 | fr.neamar.kiss | 1197 | 2455 | 49.8 | 27.4 | 973.8 |
| 12_final_jancar | 15:53:26 | com.android.launcher3 | 1197 | 2455 | 61.9 | 22.5 | 952.4 |

Se guardaron 13 muestras. Los 15 registros de servicios OEM seguidos coincidieron con la base en todas las muestras: **sí**. Esto no es una auditoría de cada servicio del sistema.

MemAvailable observada: 946.2–1001.6 MiB. Estos valores no demuestran por sí solos rendimiento de CPU ni latencia de interfaz.

La recuperación final y las conclusiones funcionales también se apoyan en las confirmaciones visuales y auditivas de la persona usuaria, no solo en comandos exitosos.
