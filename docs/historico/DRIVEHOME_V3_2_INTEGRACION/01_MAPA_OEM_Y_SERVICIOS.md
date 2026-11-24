> Informe histórico saneado. Su estado corresponde a su fecha; consultar ESTADO_ACTUAL.md para la situación vigente. Algunos enlaces a binarios/evidencias originales son referencias al archivo local privado y no se distribuyen.

# Mapa OEM reutilizado — Drive Home 3.2

Origen: APK respaldados y mapeo de la misma unidad/firmware, ya analizados en v2.1. No se consultó la radio en esta etapa. Los atributos siguientes corresponden al manifiesto local, no prueban acceso Binder ni comportamiento del servicio.

| Paquete | Tipo | Componente | Exportado | Permiso | Acciones |
|---|---|---|---|---|---|
| com.android.launcher3 | activity | com.jancar.launcher.act.ActLauncher | Sí | No declarado | android.intent.action.MAIN |
| com.jancar.music | activity | com.jancar.music.activity.MainActivity | Sí | No declarado | android.intent.action.MAIN, android.intent.action.VIEW |
| com.jancar.music | activity | com.jancar.music.activity.BTMusicActivity | Sí | No declarado | android.intent.action.MAIN |
| com.jancar.radio | activity | com.jancar.radio.activity.RadioMainActivity | Sí | No declarado | android.intent.action.MAIN |
| com.jancar.radio | service | com.jancar.radio.FmService | Sí | No declarado | com.jancar.radio.IFmRadioService |
| com.jancar.radio | receiver | com.jancar.radio.Receiver.BootCompletedBroadcastReceiver | Sí | No declarado | android.intent.action.LOCKED_BOOT_COMPLETED, android.intent.action.MY_PACKAGE_REPLACED |
| com.jancar.bluetooth | activity | com.jancar.bluetooth.ui.MainActivity | Sí | No declarado | android.intent.action.MAIN |
| com.jancar.bluetooth | activity | com.jancar.bluetooth.ui.BluetoothDeviceActivity | Sí | No declarado | com.jancar.bluetoothsettings |
| com.jancar.bluetooth | service | com.jancar.bluetooth.services.BtAppService | Sí | No declarado | Sin filtro |
| com.jancar.bluetooth | service | com.jancar.bluetooth.services.VoiceService | Sí | No declarado | jancar.action.bluetooth_voice |
| com.jancar.bluetooth | receiver | com.jancar.bluetooth.recv.BtBroadcastReceiver | Sí | com.jancar.btservice.permission | android.intent.action.BOOT_COMPLETED, com.jancar.services.ready |
| com.jancar.bluetooth | provider | com.jancar.bluetooth.provider.PhoneBookProvider | Sí | No declarado | Sin filtro |
| com.jancar.services | service | com.jancar.services.MainService | Sí | No declarado | com.jancar.services.action.main |
| com.jancar.services | service | com.jancar.services.audio.AudioService | Sí | No declarado | com.jancar.services.action.audio |
| com.jancar.services | service | com.jancar.services.car.CarService | Sí | No declarado | com.jancar.services.action.car |
| com.jancar.services | service | com.jancar.services.media.MediaService | Sí | No declarado | com.jancar.services.action.media |
| com.jancar.services | service | com.jancar.services.radio.RadioService | Sí | No declarado | com.jancar.services.action.radio |
| com.jancar.services | service | com.jancar.services.avin.AVInService | Sí | No declarado | com.jancar.services.action.avin |
| com.jancar.services | service | com.jancar.services.system.SystemService | Sí | No declarado | com.jancar.services.action.system |
| com.jancar.services | service | com.jancar.services.voice.VoiceService | Sí | No declarado | com.jancar.services.action.voice |
| com.jancar.services | service | com.jancar.services.dab.DABService | Sí | No declarado | com.jancar.services.action.dab |
| com.jancar.services | service | com.jancar.services.cluster.ClusterService | Sí | No declarado | com.jancar.services.action.cluster |
| com.jancar.services | service | com.jancar.services.navigation.NavigationService | Sí | No declarado | com.jancar.services.action.navigation |
| com.jancar.services | activity | com.jancar.services.TestActivity | Sí | No declarado | android.intent.action.MAIN |
| com.jancar.services | provider | com.jancar.services.media.scanner.ScanProvider | Sí | No declarado | Sin filtro |
| com.jancar.services | receiver | com.jancar.services.recv.BootCompletedReceiver | Sí | No declarado | android.intent.action.BOOT_COMPLETED, android.intent.action.TIME_SET |
| com.jancar.services | service | com.jancar.services.system.SystemAccessibilityService | Sí | android.permission.BIND_ACCESSIBILITY_SERVICE | android.accessibilityservice.AccessibilityService |

El inventario JSON incluye también los componentes no exportados, hashes de APK, filtros y valores implícitos. Android API27 considera exportada una actividad/servicio/receptor con filtro si no declara lo contrario; se distingue esa inferencia del atributo explícito. La disponibilidad efectiva se vuelve a comprobar con PackageManager desde Drive Home al usar la entrada.

## Aplicaciones y servicios principales

- HOME: com.android.launcher3/com.jancar.launcher.act.ActLauncher, UID de sistema compartida; no se copia su SDK privilegiado.
- Radio FM: com.jancar.radio/.activity.RadioMainActivity; FmService y servicio central RadioService.
- Música: com.jancar.music/.activity.MainActivity; BTMusicActivity es otra entrada y no sustituye la música local.
- Bluetooth: com.jancar.bluetooth/.ui.MainActivity; BtAppService, proceso com.jancar.btservice y pila com.android.bluetooth separados.
- Servicios centrales: com.jancar.services, con MediaService, AudioService, CarService y SystemService. No se enlaza Drive Home a ellos.

## Datos intercambiados

MediaBox de Jancar usa MediaManager/IMedia para título, artista, bitmap y reproducción. App_Music publica por ese SDK. Radio usa IVIRadio/servicios centrales. Jancar escucha eventos dinámicos de Bluetooth, paquetes y teclas; estos receptores dinámicos no aparecen necesariamente en el manifiesto. No se envía ningún broadcast OEM, tecla multimedia ni transacción Binder.

JancarMediaSession/SecondaryJancarMediaSession existen en Android. Las lecturas reales previas, antes de reproducir, encontraron dos sesiones centrales inactivas sin metadatos y una sesión de com.android.bluetooth sin metadatos. La prueba v2.1 quedó parcial: no hay evidencia final para afirmar controles, títulos o carátulas de Música/FM/BT durante reproducción. No se repite ni se presenta como validada.

El servicio central también lee sesiones de terceros para convertir sus metadatos al SDK OEM: esa dirección no demuestra que exporte los metadatos OEM a Android.

## Dependencias críticas

El mapeo previo observó bindings de Jancar a audio, sistema, vehículo y multimedia mientras se abrían otras apps. Drive Home mantiene instalados esos componentes y no los detiene. No se ha probado funcionamiento con Jancar muerto y no se propone hacerlo. Las funciones MCU/CANBUS/cámara siguen fuera del alcance.
