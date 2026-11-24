> Informe histórico saneado. Su estado corresponde a su fecha; consultar ESTADO_ACTUAL.md para la situación vigente. Algunos enlaces a binarios/evidencias originales son referencias al archivo local privado y no se distribuyen.

# Jancar: mapa funcional en vivo — AC8227L

Fecha: 23 de octubre de 2026. Zona horaria: America/Asuncion.

## Resultado

Jancar es un launcher **integrado con funciones del equipo**, no solo una cuadrícula de iconos. El núcleo de FM, Bluetooth, música, audio y cámara está repartido entre otras aplicaciones, servicios centrales y HAL. El launcher contiene controles y escucha eventos de esos componentes. Esto permite considerar otro launcher conservando toda la infraestructura instalada, pero no garantiza conservar cada control, widget o evento del vehículo.

Se completó la secuencia manual HOME → FM → HOME → Bluetooth → HOME → Música → HOME → Navegación → HOME. Las nueve muestras se confirmaron por actividad reanudada y foco de ventana. La radio terminó en Jancar. No se instaló nada, no se cambió HOME y no se detuvo ningún proceso o servicio.

## Identidad y alcance

- Identificador ADB utilizado: `<IP_LOCAL>`, confirmado en esta sesión con estado `device`, producto `full_8227L_demo`, modelo `8227L_demo` y hardware `ac8227l`.
- Todas las consultas al equipo utilizaron ese identificador explícitamente. No se eligió el primer dispositivo de una lista ni se consultaron otros equipos.
- La persona usuaria confirmó que el vehículo estaba estacionado y realizó las aperturas manuales, sin llamadas, emparejamientos, selección de canciones, rutas ni cambios de ajustes.
- No se usaron scripts, conexiones ni configuraciones de XQ4. No se repitieron pruebas generales de hardware o almacenamiento.
- El monitor no conservó ubicaciones, destinos, contactos, números de teléfono, títulos de canciones o extras de intents. Se guardaron únicamente componentes, procesos y servicios técnicos.

## Identificación exacta de Jancar

| Campo | Resultado actual |
|---|---|
| Paquete | com.android.launcher3 |
| versionName | 2.0.AllInOne.20240717-152709 |
| versionCode | 2020 |
| minSdk / targetSdk | 26 / 27 |
| APK activo | /system/priv-app/ivi-launcher/ivi-launcher.apk |
| Tamaño copiado | 67.534.678 bytes |
| HOME y actividad LAUNCHER | com.android.launcher3/com.jancar.launcher.act.ActLauncher |
| Clase Application | com.jancar.app.App |
| Flags | SYSTEM, PRIVILEGED, PERSISTENT |
| UID compartido | android.uid.system, UID 1000 |
| ABI | armeabi-v7a |
| Proceso final observado | com.android.launcher3, PID 1197 |
| Firma según Package Manager | APK signing version 2; no se certificó externamente su procedencia |

Se extrajo una nueva copia con `adb pull`, sin alterar el APK instalado. Su SHA-256 es:

```text
b00394cfaa067a4cc485d0088fed111878bccca791d440fcd7bd893c284723cd
```

Coincide byte por byte con la copia analizada previamente. Se guardó en el directorio de trabajo de la PC.

### Componentes, filtros y permisos

El manifiesto declara una sola actividad: `com.jancar.launcher.act.ActLauncher`, habilitada, singleTask, con MAIN y categorías HOME, LAUNCHER, DEFAULT y MONKEY. No declara service, receiver ni provider propios. Esto **no implica ausencia de receptores dinámicos o de conexiones a servicios ajenos**.

El análisis identifica registros dinámicos para cambios de hora/fecha, estado Bluetooth, paquetes instalados/retirados, actualización de iconos CAN y eventos de teclas del servicio Jancar. Hay creación de gestores de audio, vehículo, sistema y multimedia. La muestra de HOME demuestra bindings del launcher a AudioService, CarService, SystemService y MediaService de `com.jancar.services`.

Permisos solicitados destacados: WRITE_SECURE_SETTINGS, SET_WALLPAPER, BIND_APPWIDGET, GET_TASKS, BLUETOOTH_PRIVILEGED, CALL_PHONE y permisos de lectura/escritura de almacenamiento y configuración del launcher. La lista completa de solicitudes se adjunta al final.

Package Manager muestra además numerosos permisos efectivos de la UID de sistema compartida. Un permiso concedido **no demuestra que el código de Jancar lo utilice**, ni autoriza a aprovecharlo. No se ejecutó ninguna operación privilegiada de modificación. Declarar INSTALL_SHORTCUT tampoco equivale a declarar un receptor para ese broadcast.

## Análisis de la copia local

No se localizaron jadx, apktool, aapt/aapt2 o apkanalyzer en PATH. Se usó Python de la PC con ZIP, lectura del XML binario del manifiesto, tablas de cadenas DEX y decodificación local de referencias a instrucciones, métodos y campos. No se ejecutó código del APK. Es un análisis estático de referencias, no una decompilación Java completa ni una demostración de todas las rutas posibles.

Hallazgos concretos:

| Área | Métodos/referencias del APK | Interpretación |
|---|---|---|
| Apertura de apps | JacUtil.jumpApp, jumpAction y FuncUtils.openApp llaman startActivity; Page_Main.ResponseClick contiene paquetes OEM y Maps | El launcher actúa como interfaz que abre aplicaciones externas |
| Multimedia | MediaBox crea MediaManager y registra MediaInfoListener; doNext/doPrev/doPlayPause llaman next/prev/playPause | Los controles de la tarjeta multimedia tienen lógica integrada |
| Audio | App_Launcher.volUp, volDown y setMute utilizan IVIAudioManager y setParam | El launcher puede controlar audio mediante el SDK OEM; no se invocaron esos métodos |
| Radio | Act_Launcher.updateRadio consulta IVIRadio; Page_Main llama jumpRadio y radioAction | La tarjeta FM consulta y controla la función; la pantalla completa es otra app |
| Bluetooth | Receptores STATE_CHANGED/ACL_CONNECTED/ACL_DISCONNECTED y métodos BtLink/BtUnLink | Muestra estado y contiene solicitudes de conexión; no se enviaron broadcasts |
| Vehículo/MCU | App_Launcher crea CarManager; ResponseClick tiene una llamada sendKeyToMcu | No es solo presentación visual. No se reconstruyó el protocolo ni se envió nada a MCU |
| CAN/teclas | com.canbus.update_icon y com.jancar.services.action.key.event en registros dinámicos | Atiende integración de iconos/eventos; no demuestra que sea el único consumidor |
| Navegación | JacUtil.jumpNavi consulta SettingModel.getNavigationPackage; referencias a Maps y su actividad | La aplicación elegida puede ser externa; en esta unidad abrió Maps |
| Cámara | Referencias a backcarapp/AVActivity, DVR y métodos Jump360Front/Rear; enlace condicional a hd2cam | Existen rutas para funciones y variantes de hardware; no prueba que todas estén instaladas o activas |
| Fondo | chooseWallPaper utiliza ACTION_SET_WALLPAPER; código de WallpaperPickerActivity | La selección la delega en un selector, con condiciones del skin |
| Android Settings | FILTER_PACKNAMES1 incluye com.android.settings; ResponseClick referencia pantallas de ajustes | Explica la posible diferencia entre actividad disponible y visibilidad en el catálogo |

Se hallaron intents/broadcasts como `com.jancar.bluetooth.linkunlink`, `AUTONAVI_STANDARD_BROADCAST_RECV` y referencias de vehículo. **No se deben copiar como comandos de prueba:** podrían cambiar conexión, navegación o funciones del coche. La presencia en el APK no demuestra que se emitieran durante esta sesión.

No se identificó de forma concluyente una implementación exclusiva de amplificador dentro del launcher. Audio pasa por el SDK y servicios OEM; el control físico final de amplificador/MCU sigue sin auditarse.

## Observaciones en vivo

Cada confirmación manual fue seguida de `dumpsys activity activities`, `dumpsys window windows`, `ps` y `dumpsys activity services`. Las lecturas son instantáneas sucesivas: no trazan todos los eventos entre ellas. Se conservaron solo datos técnicos relacionados.

| Paso | Pantalla confirmada | Paquete | Actividad |
|---|---|---|---|
| 1 | HOME | com.android.launcher3 | com.jancar.launcher.act.ActLauncher |
| 2 | FM | com.jancar.radio | .activity.RadioMainActivity |
| 3 | HOME | com.android.launcher3 | com.jancar.launcher.act.ActLauncher |
| 4 | Bluetooth | com.jancar.bluetooth | .ui.MainActivity |
| 5 | HOME | com.android.launcher3 | com.jancar.launcher.act.ActLauncher |
| 6 | Música | com.jancar.music | .activity.MainActivity |
| 7 | HOME | com.android.launcher3 | com.jancar.launcher.act.ActLauncher |
| 8 | Navegación configurada | com.google.android.apps.maps | com.google.android.maps.MapsActivity |
| 9 | HOME final | com.android.launcher3 | com.jancar.launcher.act.ActLauncher |

En todos los pasos el foco de ventana concordó con la actividad reanudada. La tarea original de Jancar siguió siendo t1 en los retornos.

Cambios técnicos relevantes:

- **FM:** proceso `com.jancar.radio` PID 1573; FmService ya existía en HOME. Al abrir FM apareció un binding de esa app a `com.jancar.services/.radio.RadioService`. No se midió calidad de recepción ni funcionamiento sin Jancar.
- **Bluetooth:** proceso `com.jancar.bluetooth` PID 1144, distinto de `com.jancar.btservice` PID 1061 y de la pila `com.android.bluetooth` PID 9341. BtAppService, BluetoothService y servicios HFP/A2DP estaban presentes antes de abrir la pantalla. No hubo necesidad de llamar ni emparejar para identificarla.
- **Música:** proceso propio; aparecieron bindings de `com.jancar.music` a CarService, AudioService y MediaService centrales, y a BluetoothService. Su pantalla no pertenece al proceso del launcher.
- **Navegación:** Maps fue la app visible. Se observaron su SystemJobService y conexiones a Google Play Services/servicios de ubicación. No se guardaron coordenadas, búsquedas, destinos o rutas.
- **Cámara:** BackCarService y HAL backcar estaban activos durante HOME y las otras muestras. No se activó la reversa ni se abrió cámara. Su presencia no prueba qué pasaría con un launcher alternativo.
- **HOME:** el launcher mantuvo bindings a servicios de audio, sistema, vehículo y multimedia. Abrir otras apps no elimina esa integración en segundo plano.

No se activó logcat global ni se capturaron extras de intents para evitar datos personales y ruido de otras apps. Las acciones concretas observadas se infieren de la pantalla manual y del componente en primer plano; los intents del análisis estático se etiquetan por separado. No se presenta como probado el emisor exacto de cada evento.

## Mapa funcional

“Puede abrirse externamente” distingue disponibilidad exportada de funcionamiento completo sin el proceso Jancar. Las actividades consultadas como exportadas no se ejecutaron por ADB en esta sesión.

| FUNCIÓN | PAQUETE | ACTIVITY | DEPENDE DE JANCAR | PUEDE ABRIRSE EXTERNAMENTE |
|---|---|---|---|---|
| HOME | com.android.launcher3 | com.jancar.launcher.act.ActLauncher | Es el propio launcher | Entrada disponible; retorno nativo probado. Comando de apertura ADB preparado, no ejecutado en esta sesión |
| FM | com.jancar.radio | .activity.RadioMainActivity | Pantalla separada; usa RadioService central. Independencia total del proceso Jancar no probada | Sí como entrada habilitada/exportada; funcionamiento desde otro launcher pendiente |
| Bluetooth | com.jancar.bluetooth | .ui.MainActivity | Pantalla separada; depende de btservice, pila BT y servicios centrales | Sí, habilitada/exportada; no equivale a validar llamadas sin Jancar |
| Música local | com.jancar.music | .activity.MainActivity | Pantalla separada; enlaza audio/media/car y BT | Sí, componente explícito habilitado/exportado |
| Música BT | com.jancar.music | .activity.BTMusicActivity | Pila/servicios BT y audio; no probada en vivo | Declarada/exportada; no abrir como sustituto de la música local |
| Navegación configurada | com.google.android.apps.maps | com.google.android.maps.MapsActivity | App separada; acceso configurado en Jancar y servicios de ubicación | Sí, habilitada/exportada; se comprobó apertura manual |
| Android Settings | com.android.settings | .Settings | App separada; Jancar puede filtrar su icono | Sí; apertura ADB y retorno ya comprobados en la prueba anterior |
| Cámara/entrada AV | com.autochips.backcarapp | com.autochips.jancar.AVActivity | App/BackCarService/HAL separados, más integración de vehículo | Entrada exportada, pero **no equivale a activar ni validar reversa**; no probar ahora |
| Audio/EQ | com.jancar.audiosettings | .ui.activity.MainActivity | UI separada; servicios OEM de audio siguen siendo críticos | Entrada habilitada/exportada; no se abrió ni modificó |
| Wallpapers | com.android.wallpaperpicker | .WallpaperPickerActivity | Selector separado; el skin puede aplicar condiciones | Responde a SET_WALLPAPER; no se eligió ningún fondo |
| Wallpapers alternativos | com.android.wallpaper.livepicker / com.jancar.gallery | .LiveWallpaperActivity / .ui.activity.GalleryListActivity | Selectores separados | Disponibles para SET_WALLPAPER; no probados visualmente |

La consulta MAIN/LAUNCHER para Música devuelve dos actividades (local y BT); una resolución genérica produjo ResolverActivity. Por eso una futura prueba debe usar `.activity.MainActivity` explícita, no asumir que “la primera actividad” es la correcta.

## Evaluación de otro launcher, sin instalarlo

1. **Mantener Jancar instalado y habilitado:** sí; es la condición de cualquier futura prueba. Conservar además servicios y apps OEM. No limpiar datos ni detener procesos para “aislarlo”.
2. **Abrir FM/BT/Música desde otro launcher:** hay entradas exportadas y procesos separados. Es viable en principio mediante accesos de aplicación o componentes explícitos; no se ha ensayado el comportamiento completo desde otro HOME.
3. **Volver a Jancar por ADB:** existe un componente explícito ya conocido. El comando abre la pantalla; no cambia la preferencia HOME.
4. **Probar otro launcher sin convertirlo en HOME:** sí, después de autorizar instalación, abrir su actividad explícita y mantener Jancar predeterminado. En esta fase, Inicio debería seguir regresando a Jancar. No conceder permisos de control del vehículo ni reemplazar paquetes.
5. **Restaurar HOME si se cambia en una fase posterior:** el firmware anuncia `cmd package set-home-activity` en su ayuda. Se documenta abajo; no se ejecutó ni se alteró HOME para probarlo. La restauración por UI normal sigue siendo preferible cuando está disponible.

No se puede prometer “sin perder funciones” todavía. El launcher tiene tarjetas, controles de volumen/mute, callbacks de multimedia, receptores de teclas/CAN y posibles rutas de MCU. Un launcher genérico no reproduce esa interfaz. Mantener Jancar en segundo plano puede conservar servicios y parte de la integración, pero hay que validar con el equipo estacionado los accesos, regreso, audio, BT y, en una fase física apropiada, cámara/reposo/controles. La presente prueba no autoriza esas acciones ni demuestra su resultado futuro.

## Comandos exactos de recuperación — preparados, NO ejecutados

Antes de cualquier apertura futura, confirmar que el identificador sigue siendo el de esta radio:

```powershell
$Adb = 'C:\platform-tools\adb.exe'
$AutoradioAdb = '<IP_LOCAL>'
& $Adb connect $AutoradioAdb
$lista = & $Adb devices -l
$lista
if (-not ($lista -match ('^' + [regex]::Escape($AutoradioAdb) + '\s+device\s+.*model:8227L_demo\s'))) {
    throw 'Identidad no confirmada: detenerse'
}
if ((& $Adb -s $AutoradioAdb shell getprop ro.hardware).Trim() -ne 'ac8227l') {
    throw 'Hardware diferente: detenerse'
}
```

**Volver visualmente a Jancar, sin cambiar HOME:**

```powershell
& $Adb -s $AutoradioAdb shell am start -a android.intent.action.MAIN -c android.intent.category.HOME -n com.android.launcher3/com.jancar.launcher.act.ActLauncher
```

**Comprobar el retorno con consultas:**

```powershell
& $Adb -s $AutoradioAdb shell dumpsys activity activities | Select-String 'mResumedActivity'
& $Adb -s $AutoradioAdb shell cmd package resolve-activity --brief -a android.intent.action.MAIN -c android.intent.category.HOME
```

**Abrir selección normal de Inicio, sin elegir nada automáticamente:**

```powershell
& $Adb -s $AutoradioAdb shell am start -a android.settings.HOME_SETTINGS
```

**Solo si una fase futura autorizó cambiar HOME y hace falta restaurarlo:**

```powershell
& $Adb -s $AutoradioAdb shell cmd package set-home-activity --user 0 com.android.launcher3/com.jancar.launcher.act.ActLauncher
```

Este último comando **sí modifica el predeterminado**: aquí solo se verificó su existencia en la ayuda. No se ejecuta como parte del presente mapeo, ni se garantiza por haber leído la ayuda que vaya a ser aceptado en cualquier estado. Verificar resolución HOME y pantalla después de una eventual restauración. No usar reboot, pm clear, deshabilitación o root como alternativa.

## Respuestas finales

### ¿Jancar es solo el launcher o es crítico para otras funciones?

Es un launcher con integración importante: controles multimedia/audio, receptores BT/CAN/teclas y llamadas OEM, incluida una ruta de envío de teclas a MCU. Los motores y pantallas principales están separados. No se ha demostrado que sea indispensable para cada función ni que pueda eliminarse sin consecuencias. Debe conservarse.

### ¿FM puede abrirse sin Jancar?

Su actividad es externa y exportada. **Puede plantearse abrirla desde otra app conservando Jancar y servicios instalados.** No se demostró FM con el proceso Jancar detenido o eliminado, ni se recomienda hacer esa prueba.

### ¿Bluetooth puede abrirse sin Jancar?

La pantalla es una app exportada separada. La pila Bluetooth y btservice también son distintos del launcher. Abrirla desde otro launcher es viable en principio; independencia total, llamadas y rutas de audio siguen pendientes de validación.

### ¿Música puede abrirse sin Jancar?

La música local tiene un componente exportado propio y se observó su proceso y sus bindings centrales. Puede prepararse un acceso explícito desde otro launcher, conservando la infraestructura OEM. No se probó reproducción ni ausencia del proceso Jancar.

### ¿Podemos probar otro launcher sin perder funciones?

Podemos preparar una prueba **temporal, sin cambiar HOME, con Jancar conservado** y recuperación explícita. No hay garantía todavía de equivalencia funcional. La primera acción de una fase de implementación sería registrar estado y recuperación y autorizar una instalación concreta; no modificar o retirar Jancar.

### Comando de recuperación a Jancar

```text
C:\platform-tools\adb.exe -s <IP_LOCAL> shell am start -a android.intent.action.MAIN -c android.intent.category.HOME -n com.android.launcher3/com.jancar.launcher.act.ActLauncher
```

La identidad debe verificarse antes, especialmente si cambia la IP. Este comando no restablece por sí mismo HOME. No se aplicó ninguna modificación en esta sesión.

## Anexo técnico

Los siguientes detalles se generan de los registros locales de esta sesión. Las horas se expresan en America/Asuncion; los PID son instantáneos y no identificadores estables.

### Registro horario y procesos

| Paso | Hora local | Proceso de la pantalla | PID observado |
|---|---|---|---|
| 01_home | 15:29:59 | `com.android.launcher3` | No guardado en esa muestra |
| 02_fm | 15:31:09 | `com.jancar.radio` | 1573 |
| 03_home | 15:31:52 | `com.android.launcher3` | No guardado en esa muestra |
| 04_bluetooth | 15:32:29 | `com.jancar.bluetooth` | 1144 |
| 05_home | 15:32:56 | `com.android.launcher3` | No guardado en esa muestra |
| 06_musica | 15:33:42 | `com.jancar.music` | 24169 |
| 07_home | 15:34:13 | `com.android.launcher3` | No guardado en esa muestra |
| 08_navegacion | 15:34:46 | `com.google.android.apps.maps` | 24249 |
| 09_home_final | 15:35:29 | `com.android.launcher3` | 1197 |

El PID de HOME solo se guardó explícitamente en la muestra final (1197); en las anteriores su proceso se identifica por metadatos de paquete y actividad. No se inventan PID retrospectivos.

### Permisos solicitados en el manifiesto

- `android.permission.ACCESS_NETWORK_STATE`
- `android.permission.ACCESS_WIFI_STATE`
- `android.permission.BROADCAST_STICKY`
- `android.permission.GET_TASKS`
- `android.permission.WRITE_SECURE_SETTINGS`
- `android.permission.CALL_PHONE`
- `android.permission.SET_WALLPAPER`
- `android.permission.SET_WALLPAPER_HINTS`
- `android.permission.VIBRATE`
- `android.permission.BIND_APPWIDGET`
- `android.permission.WRITE_EXTERNAL_STORAGE`
- `android.permission.READ_EXTERNAL_STORAGE`
- `android.permission.RECEIVE_BOOT_COMPLETED`
- `com.android.launcher.permission.READ_SETTINGS`
- `com.android.launcher.permission.WRITE_SETTINGS`
- `com.android.launcher3.permission.READ_SETTINGS`
- `com.android.launcher3.permission.WRITE_SETTINGS`
- `com.android.launcher3.permission.RECEIVE_LAUNCH_BROADCASTS`
- `com.android.launcher3.permission.RECEIVE_FIRST_LOAD_BROADCAST`
- `android.permission.BLUETOOTH`
- `android.permission.BLUETOOTH_ADMIN`
- `android.permission.BLUETOOTH_PRIVILEGED`

### Permisos declarados por el paquete

- `com.android.launcher.permission.INSTALL_SHORTCUT`; protectionLevel binario: `1`.
- `com.android.launcher3.permission.READ_SETTINGS`; protectionLevel binario: `0`.
- `com.android.launcher3.permission.WRITE_SETTINGS`; protectionLevel binario: `3`.
- `com.android.launcher3.permission.RECEIVE_LAUNCH_BROADCASTS`; protectionLevel binario: `2`.
- `com.android.launcher3.permission.RECEIVE_FIRST_LOAD_BROADCAST`; protectionLevel binario: `3`.

### Permisos efectivos concedidos según Package Manager

Lista técnica de la UID compartida; no es evidencia de que Jancar invoque cada capacidad. No se concedió ni revocó ninguno durante la sesión.

- `android.intent.category.MASTER_CLEAR.permission.C2D_MESSAGE`
- `android.permission.ACCESS_BLUETOOTH_SHARE`
- `android.permission.ACCESS_BROADCAST_RADIO`
- `android.permission.ACCESS_CACHE_FILESYSTEM`
- `android.permission.ACCESS_CHECKIN_PROPERTIES`
- `android.permission.ACCESS_COARSE_LOCATION`
- `android.permission.ACCESS_DOWNLOAD_MANAGER`
- `android.permission.ACCESS_FINE_LOCATION`
- `android.permission.ACCESS_FM_RADIO`
- `android.permission.ACCESS_INSTANT_APPS`
- `android.permission.ACCESS_KEYGUARD_SECURE_STORAGE`
- `android.permission.ACCESS_LOCATION_EXTRA_COMMANDS`
- `android.permission.ACCESS_MOCK_LOCATION`
- `android.permission.ACCESS_NETWORK_STATE`
- `android.permission.ACCESS_NOTIFICATIONS`
- `android.permission.ACCESS_VOICE_INTERACTION_SERVICE`
- `android.permission.ACCESS_VR_MANAGER`
- `android.permission.ACCESS_WIFI_STATE`
- `android.permission.ACCESS_WIMAX_STATE`
- `android.permission.BACKUP`
- `android.permission.BATTERY_STATS`
- `android.permission.BIND_APPWIDGET`
- `android.permission.BIND_DEVICE_ADMIN`
- `android.permission.BIND_JOB_SERVICE`
- `android.permission.BIND_NETWORK_RECOMMENDATION_SERVICE`
- `android.permission.BIND_QUICK_SETTINGS_TILE`
- `android.permission.BIND_RESOLVER_RANKER_SERVICE`
- `android.permission.BLUETOOTH`
- `android.permission.BLUETOOTH_ADMIN`
- `android.permission.BLUETOOTH_PRIVILEGED`
- `android.permission.BLUETOOTH_STACK`
- `android.permission.BROADCAST_STICKY`
- `android.permission.CALL_PHONE`
- `android.permission.CALL_PRIVILEGED`
- `android.permission.CAMERA`
- `android.permission.CAPTURE_AUDIO_OUTPUT`
- `android.permission.CHANGE_ACCESSIBILITY_VOLUME`
- `android.permission.CHANGE_APP_IDLE_STATE`
- `android.permission.CHANGE_COMPONENT_ENABLED_STATE`
- `android.permission.CHANGE_CONFIGURATION`
- `android.permission.CHANGE_DEVICE_IDLE_TEMP_WHITELIST`
- `android.permission.CHANGE_NETWORK_STATE`
- `android.permission.CHANGE_OVERLAY_PACKAGES`
- `android.permission.CHANGE_WIFI_STATE`
- `android.permission.CHANGE_WIMAX_STATE`
- `android.permission.CLEAR_APP_USER_DATA`
- `android.permission.CONFIGURE_DISPLAY_COLOR_MODE`
- `android.permission.CONFIGURE_WIFI_DISPLAY`
- `android.permission.CONFIRM_FULL_BACKUP`
- `android.permission.CONNECTIVITY_INTERNAL`
- `android.permission.CONTROL_INCALL_EXPERIENCE`
- `android.permission.CONTROL_KEYGUARD`
- `android.permission.CONTROL_VPN`
- `android.permission.COPY_PROTECTED_DATA`
- `android.permission.DELETE_CACHE_FILES`
- `android.permission.DELETE_PACKAGES`
- `android.permission.DEVICE_POWER`
- `android.permission.DISABLE_KEYGUARD`
- `android.permission.DUMP`
- `android.permission.EXPAND_STATUS_BAR`
- `android.permission.FORCE_STOP_PACKAGES`
- `android.permission.GET_ACCOUNTS`
- `android.permission.GET_APP_OPS_STATS`
- `android.permission.GET_DETAILED_TASKS`
- `android.permission.GET_INTENT_SENDER_INTENT`
- `android.permission.GET_PACKAGE_SIZE`
- `android.permission.GET_TASKS`
- `android.permission.GET_TOP_ACTIVITY_INFO`
- `android.permission.HARDWARE_TEST`
- `android.permission.HIDE_NON_SYSTEM_OVERLAY_WINDOWS`
- `android.permission.INJECT_EVENTS`
- `android.permission.INSTALL_LOCATION_PROVIDER`
- `android.permission.INSTALL_PACKAGES`
- `android.permission.INTERACT_ACROSS_USERS`
- `android.permission.INTERACT_ACROSS_USERS_FULL`
- `android.permission.INTERNAL_SYSTEM_WINDOW`
- `android.permission.INTERNET`
- `android.permission.KILL_BACKGROUND_PROCESSES`
- `android.permission.LOCAL_MAC_ADDRESS`
- `android.permission.LOCATION_HARDWARE`
- `android.permission.MANAGE_ACCOUNTS`
- `android.permission.MANAGE_ACTIVITY_STACKS`
- `android.permission.MANAGE_APP_OPS_RESTRICTIONS`
- `android.permission.MANAGE_APP_TOKENS`
- `android.permission.MANAGE_DEVICE_ADMINS`
- `android.permission.MANAGE_FINGERPRINT`
- `android.permission.MANAGE_MEDIA_PROJECTION`
- `android.permission.MANAGE_NETWORK_POLICY`
- `android.permission.MANAGE_NOTIFICATIONS`
- `android.permission.MANAGE_OWN_CALLS`
- `android.permission.MANAGE_PROFILE_AND_DEVICE_OWNERS`
- `android.permission.MANAGE_USB`
- `android.permission.MANAGE_USERS`
- `android.permission.MANAGE_USER_OEM_UNLOCK_STATE`
- `android.permission.MANAGE_VOICE_KEYPHRASES`
- `android.permission.MASTER_CLEAR`
- `android.permission.MEDIA_CONTENT_CONTROL`
- `android.permission.MODIFY_ACCESSIBILITY_DATA`
- `android.permission.MODIFY_AUDIO_ROUTING`
- `android.permission.MODIFY_AUDIO_SETTINGS`
- `android.permission.MODIFY_PHONE_STATE`
- `android.permission.MODIFY_THEME_OVERLAY`
- `android.permission.MOUNT_UNMOUNT_FILESYSTEMS`
- `android.permission.MOVE_PACKAGE`
- `android.permission.NETWORK_SETTINGS`
- `android.permission.NET_ADMIN`
- `android.permission.NFC`
- `android.permission.OEM_UNLOCK_STATE`
- `android.permission.OVERRIDE_WIFI_CONFIG`
- `android.permission.PACKAGE_USAGE_STATS`
- `android.permission.PEERS_MAC_ADDRESS`
- `android.permission.READ_CALL_LOG`
- `android.permission.READ_CONTACTS`
- `android.permission.READ_DREAM_STATE`
- `android.permission.READ_EXTERNAL_STORAGE`
- `android.permission.READ_FRAME_BUFFER`
- `android.permission.READ_INSTALL_SESSIONS`
- `android.permission.READ_LOGS`
- `android.permission.READ_NETWORK_USAGE_HISTORY`
- `android.permission.READ_PHONE_STATE`
- `android.permission.READ_PRECISE_PHONE_STATE`
- `android.permission.READ_PRINT_SERVICES`
- `android.permission.READ_PRIVILEGED_PHONE_STATE`
- `android.permission.READ_PROFILE`
- `android.permission.READ_SEARCH_INDEXABLES`
- `android.permission.READ_SYNC_SETTINGS`
- `android.permission.READ_SYNC_STATS`
- `android.permission.READ_USER_DICTIONARY`
- `android.permission.REAL_GET_TASKS`
- `android.permission.REBOOT`
- `android.permission.RECEIVE_BOOT_COMPLETED`
- `android.permission.RECEIVE_MEDIA_RESOURCE_USAGE`
- `android.permission.RECORD_AUDIO`
- `android.permission.RECOVERY`
- `android.permission.REGISTER_WINDOW_MANAGER_LISTENERS`
- `android.permission.REMOTE_AUDIO_PLAYBACK`
- `android.permission.REMOVE_TASKS`
- `android.permission.REORDER_TASKS`
- `android.permission.REQUEST_INSTALL_PACKAGES`
- `android.permission.REQUEST_NETWORK_SCORES`
- `android.permission.RESET_FINGERPRINT_LOCKOUT`
- `android.permission.RESET_SHORTCUT_MANAGER_THROTTLING`
- `android.permission.SET_KEYBOARD_LAYOUT`
- `android.permission.SET_ORIENTATION`
- `android.permission.SET_POINTER_SPEED`
- `android.permission.SET_SCREEN_COMPATIBILITY`
- `android.permission.SET_TIME`
- `android.permission.SET_TIME_ZONE`
- `android.permission.SET_WALLPAPER`
- `android.permission.SET_WALLPAPER_COMPONENT`
- `android.permission.SET_WALLPAPER_HINTS`
- `android.permission.SHUTDOWN`
- `android.permission.START_ANY_ACTIVITY`
- `android.permission.START_TASKS_FROM_RECENTS`
- `android.permission.STATUS_BAR`
- `android.permission.STATUS_BAR_SERVICE`
- `android.permission.STOP_APP_SWITCHES`
- `android.permission.SUBSTITUTE_NOTIFICATION_APP_NAME`
- `android.permission.SYSTEM_ALERT_WINDOW`
- `android.permission.TABLET_MODE`
- `android.permission.TETHER_PRIVILEGED`
- `android.permission.TRIGGER_TIME_ZONE_RULES_CHECK`
- `android.permission.TRUST_LISTENER`
- `android.permission.UPDATE_APP_OPS_STATS`
- `android.permission.USER_ACTIVITY`
- `android.permission.USE_CREDENTIALS`
- `android.permission.USE_FINGERPRINT`
- `android.permission.VIBRATE`
- `android.permission.WAKE_LOCK`
- `android.permission.WRITE_APN_SETTINGS`
- `android.permission.WRITE_CALL_LOG`
- `android.permission.WRITE_CONTACTS`
- `android.permission.WRITE_DREAM_STATE`
- `android.permission.WRITE_EXTERNAL_STORAGE`
- `android.permission.WRITE_MEDIA_STORAGE`
- `android.permission.WRITE_SECURE_SETTINGS`
- `android.permission.WRITE_SETTINGS`
- `android.permission.WRITE_SYNC_SETTINGS`
- `android.permission.WRITE_USER_DICTIONARY`
- `com.android.alarm.permission.SET_ALARM`
- `com.android.certinstaller.INSTALL_AS_USER`
- `com.android.launcher3.permission.READ_SETTINGS`
- `com.android.launcher3.permission.RECEIVE_FIRST_LOAD_BROADCAST`
- `com.android.launcher3.permission.RECEIVE_LAUNCH_BROADCASTS`
- `com.android.launcher3.permission.WRITE_SETTINGS`
- `com.android.permission.WRITE_EMBEDDED_SUBSCRIPTIONS`
- `com.android.systemui.permission.SELF`
- `com.google.android.googleapps.permission.GOOGLE_AUTH`

### Límites e incidencias

- Una consulta de metadatos se detuvo porque un nuevo proceso ADB no conservaba la conexión. No se consultó ningún equipo sin identidad verificada: se reconectó al destino conocido y se comprobó nuevamente modelo y hardware.
- Se corrigió un error de comillas de un comando de análisis local antes de ejecutar el analizador correctamente. Ese fallo ocurrió en la PC y no realizó acciones en Android.
- No se hizo una prueba con Jancar detenido ni una prueba de reproducción, llamada, reversa, botones físicos o reposo. No se infiere independencia completa de esos sistemas.
- Las aperturas manuales pueden producir historial, caché o eventos internos normales de Android; no se modificaron deliberadamente ajustes, archivos de sistema, apps ni preferencias HOME.
- Los informes anteriores siguen siendo referencias para la apertura ya validada de Android Settings. La investigación de Activity Launcher del turno interrumpido no se retomó como una instalación y no se mezcló con estas pruebas en vivo.
