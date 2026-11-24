> Informe histórico saneado. Su estado corresponde a su fecha; consultar ESTADO_ACTUAL.md para la situación vigente. Algunos enlaces a binarios/evidencias originales son referencias al archivo local privado y no se distribuyen.

# Auditoría y personalización AC8227L

Fecha: 22 de octubre de 2026, America/Asuncion. Proyecto independiente de XQ4.

## Resultado ejecutivo

La base más probable es **Android 8.1/Oreo, API 27**, con confianza **media-alta**; Android 8.x tiene respaldo más fuerte que la subversión exacta. No hay evidencia suficiente para certificar Android 12. El launcher original es una adaptación Jancar de Launcher3, persistente y vinculada al servicio de audio. Hay infraestructura normal de selección de aplicaciones predeterminadas, pero su funcionamiento visual y persistencia no se probaron.

La personalización más prudente es conservar las aplicaciones del fabricante y, en una fase futura autorizada, probar primero cambios visuales sencillos. Un launcher adicional puede sumar memoria en vez de ahorrar. El almacenamiento interno tiene margen; merece más investigación la actividad multimedia y la unidad USB externa casi llena.

No se ejecutaron instalaciones, desinstalaciones, actualizaciones, reinicios, root, cambios de configuración, detenciones de procesos ni modificaciones MCU/CANBUS. No se abrieron aplicaciones ni pantallas de ajustes. Solo se leyeron metadatos y estado del sistema. Los comandos de inventario incluyen procesos que ya corren como root; observarlos no implica haber obtenido root.

## Conexión e identidad

Se reconectó exclusivamente al identificador ADB de la autoradio previamente autorizado. Antes de las tandas de consulta se verificó con `adb devices -l` el estado `device` y el modelo `8227L_demo`. Todas las consultas usaron `adb -s` con ese identificador. Producto: `full_8227L_demo`. No se exploraron otras IP ni se reutilizó información de XQ4. La dirección local exacta se omite de este informe compartible.

## Android: propiedades frente a evidencia

| Evidencia | Resultado e interpretación |
|---|---|
| Propiedad release | 12, declarativa |
| Propiedad SDK | 27, declarativa; corresponde oficialmente a 8.1 |
| Fingerprint | `alps/full_evb3561sv_w_65_m0/evb3561sv_w_65_m0:6.0/MRA58K/1721273181:userdebug/release-keys`; puede ser heredada |
| Paquete framework `android` | versionCode=27, minSdk=27, targetSdk=27, versionName=12; coherencia interna API 27, aunque también modificable |
| Servicios Binder activos | Autofill, Companion Device, StorageStats, overlay y package_native; evidencia de componentes posteriores a Android 6 |
| Procesos HAL activos | hwservicemanager, vndservicemanager, audio@2.0, graphics.composer@2.1 y allocator@2.0, propios de la arquitectura HIDL de la era Oreo |
| Bibliotecas | core-oj.jar, core-libart.jar, android.hidl.base/manager-V1.0-java.jar, libs HIDL, libvintf y directorio vndk-sp |
| Extensiones propietarias | CustomPropInterface.jar, autochips_services_net.jar, mediatek-framework.jar y mediatek-services.jar |
| Framework compilado | framework.jar 7.779.760 bytes; boot-framework.oat 21.856.208; boot-framework.vdex 20.095.760 |
| Launcher y BT | launcher minSdk=26/targetSdk=27; btservice minSdk=26/targetSdk=28. targetSdk=28 no prueba Android 9 |
| Kernel anterior | 3.18.79+, ARMv7, compilación de julio de 2024; no determina la versión del framework |
| Parche declarado | 2021-10-05; no certifica correcciones realmente incorporadas |

Autofill y HIDL se introdujeron con Android 8.0; aquí no solo aparecen nombres de archivos, también hay servicios/procesos activos. Esto hace improbable una base Android 6 sin modificaciones importantes. La API 27 y los metadatos del framework favorecen 8.1, aunque no se descompilaron los binarios ni se ejecutó una batería de compatibilidad de APIs. Tampoco se certifica integridad del firmware o CTS por la mera presencia de `android.software.cts`.

`ro.vndk.version` está vacío y `/vendor/etc/vintf` no existe; no debe inferirse compatibilidad completa con Treble. Se encontró separación SELinux en `/system/etc/selinux`. Los nombres de bibliotecas, permisos y features por sí solos no prueban implementación completa. La causa del cierre de AIDA64 sigue sin diagnosticar.

## Inicio y selección normal de launcher

HOME resuelto: **`com.android.launcher3/com.jancar.launcher.act.ActLauncher`**.

- APK: `/system/priv-app/ivi-launcher/ivi-launcher.apk`.
- Versión: `2.0.AllInOne.20240717-152709`, versionCode 2020.
- Flags: SYSTEM y PERSISTENT; minSdk 26, targetSdk 27.
- PSS observado: 55.352 KiB; RSS en otra captura: 124.012 KiB. RSS comparte páginas: no equivale a memoria exclusiva.
- Vínculo activo a `com.jancar.services/.audio.AudioService`. Es un launcher de vehículo integrado, aunque el nombre del paquete sea Launcher3.

`cmd package query-activities` encontró únicamente ese HOME real y `com.android.settings/.FallbackHome`. HOME_SETTINGS y MANAGE_DEFAULT_APPS_SETTINGS resuelven a `com.android.settings/.Settings$AdvancedAppsActivity`.

**Conclusión:** el firmware expone una actividad estándar para gestionar predeterminados. Es razonable investigar manualmente Ajustes Android → Aplicaciones → Aplicaciones predeterminadas → Inicio, pero no se comprobó que la opción sea visible, esté habilitada o sobreviva al ciclo normal de reposo del vehículo. No se abrió esa pantalla ni se alteró HOME. No conviene sustituir archivos del sistema ni deshabilitar el launcher original para forzar la elección.

## Aplicaciones críticas: proteger

| Función | Paquetes o servicios | Evidencia y cautela |
|---|---|---|
| Integración central/vehículo | `com.jancar.services` | Persistente; MainService, CarService, SystemService, ClusterService, NavigationService, AudioService, RadioService, MediaService, DABService y AVInService activos |
| Bluetooth | `com.jancar.btservice`, `com.jancar.bluetooth`, `com.android.bluetooth` | BluetoothService y BtAppService; vínculos con CAN, música e integración central; HAL Bluetooth MediaTek |
| FM | `com.jancar.radio`, servicio central RadioService | FmService activo y HAL broadcastradio@1.1; no sustituir por una app FM genérica |
| Reversa/cámara | `com.autochips.backcarapp` | Proceso persistente y HAL vendor.autochips.hardware.backcar@1.0-service; cámaras y HAL del fabricante |
| CANBUS | `com.can.activity` | Acciones CANBUS_SERVICE, CanPopWind y CanBusContentProvider; vínculos activos a audio y BT. La implementación de protocolo y MCU no fue inspeccionada |
| Volante | `com.jancar.steeringwheelkeys` | APK ivi-wheelkeystudy; papel identificado por nombre/ruta, con menos certeza sobre todo el recorrido de eventos; puede depender de CAN/servicio central |
| Audio/amplificador | `com.jancar.audiosettings`, `com.jancar.services`, audioserver | AudioService con múltiples clientes; HAL Autochips y MediaTek. Conservar también música, vídeo y SystemUI para integración |
| Ajustes y pantalla | `com.jancar.settings`, `com.android.settings`, `com.android.systemui`, `com.jancar.tftdisplay`, launcher original | Ajustes de fábrica y enlaces con funciones del coche; no tocar calibraciones |
| Reposo/arranque | `com.autochips.quickbootmanager`, `com.jancar.monster` | Procesos persistentes; MonsterServer activo. No clasificar “ivi-burn” como prescindible por su nombre |
| GPS | `com.autochips.android.atcLocationService`, `com.android.location.fused`, mnld y HAL GNSS | Servicios activos; conservar también proveedores y dependencias |
| Proyección | `com.autochips.carplay`, `com.autochips.carplayapp`, `com.google.android.projection.sink`, `net.easyconn` | Integración CarPlay/Android Auto/EasyConnection; prioridad según uso, sin tratarlos como duplicados equivalentes |

Proteger además SettingsProvider, proveedores multimedia/documentos/almacenamiento, PackageInstaller, teclado, WebView, telefonía y servicios Google usados por Play/Maps. No se validó un grafo completo de dependencias: ausencia de una dependencia visible no garantiza que un paquete sea eliminable.

CAN figura como **aplicación de sistema actualizada en /data**, no como simple app de usuario. Versión activa observada: `1.0.3583.2025-12-05-11-33.eb75b3ed6`; copia de sistema: `1.0.2529.2024-05-16.b14702901`. Esto no autoriza una actualización ni una reversión de CAN.

## Memoria, almacenamiento y actividad

| Medida | Captura |
|---|---|
| MemTotal / MemAvailable | 2.097.152 / 1.275.584 KiB: unos 2 GiB declarados por kernel y 1,22 GiB disponibles |
| MemFree | 66.876 KiB; su valor bajo aislado no implica falta de RAM porque hay caché recuperable |
| ZRAM según meminfo de aplicaciones | 29.580 KiB físicos para 127.424 KiB en swap; capacidad swap 1.048.572 KiB |
| PSS sistema / Google Play Services | 107.274 / 105.290 KiB |
| PSS Ajustes Android / CAN | 81.645 / 63.026 KiB |
| PSS launcher / servicios Jancar | 55.352 / 21.910 KiB |
| PSS menú flotante / OTA | 10.824 / 11.914 KiB |
| /data | 26G totales, 8.1G usados, 18G disponibles, 32% |
| /system | 1.4G, 94% ocupado, 89M disponibles; no intentar limpiarlo |
| /vendor | 496M, 86% ocupado |
| USB /storage/udisk2 | 29G, 28G usados, 1.1G disponibles, 97% |

Son instantáneas con diferentes instantes y unidades, no un ensayo de rendimiento. No hay evidencia de presión severa de memoria en esa captura. No se recomienda un limpiador de RAM ni terminar servicios persistentes.

`dumpsys cpuinfo` informó una muestra histórica de unos 8,4 s: system_server 60%, android.process.media 47%, Jancar services 9,1%, TOTAL 54% con 13% iowait; load 12,57/13,02/16,87. Los porcentajes por proceso pueden superar en conjunto 100% en un equipo multinúcleo. La segunda consulta devolvió **la misma ventana histórica**, por lo que no confirma persistencia de la carga. Una hipótesis es indexación multimedia o trabajo de E/S relacionado con la unidad USB; no se leyeron archivos del usuario ni se probó causalidad.

Se listaron 131 servicios Binder; entre los activos hay audio, Bluetooth, ubicación, cámara, proyección y componentes del fabricante. No se consultaron contactos, cuentas, mensajes, historial, archivos multimedia, destinos GPS ni registros completos de actividades.

Una captura adicional con `top -b -n 1` mostró android.process.media 60%, system_server 40% y Jancar services 8,5%. En la escala de cuatro CPU, 400% total, había 246% idle y 0% iowait. Respalda actividad multimedia en otra captura, pero no una espera de E/S sostenida. Al ser la primera muestra de top y durar poco, no equivale a una media estable; el propio top apareció con consumo significativo. La variante con límite `-m 15` no fue compatible y se repitió sin ese argumento.

Consultas utilizadas: `pm list packages -s -f`, `pm list packages -3 -f`, `pm list packages -d`, `pm list libraries`, `pm list features`, `cmd package resolve-activity/query-activities` para HOME y ajustes predeterminados, `dumpsys package` limitado a paquetes técnicos seleccionados, `dumpsys activity services com.jancar`, `service list`, `ps`, `dumpsys meminfo --oom`, `dumpsys cpuinfo`, `top`, `cat /proc/meminfo`, `df -h`, propiedades concretas y listados de framework/bibliotecas/SELinux. `pm resolve-activity` no estaba implementado; se usó su equivalente de consulta en `cmd package`. Los mensajes de ayuda que enumeran operaciones de escritura no significan que estas se hayan ejecutado.

## Candidatos prescindibles: solo evaluación

- Apps de usuario de vídeo/streaming: `com.kick.mobile`, `tv.twitch.android.app`, `com.android.mgstv`, `com.dla.android`. Revisar necesidad según uso; no se demostró consumo activo de estas apps en la captura.
- Posible duplicación funcional: Chrome y Opera Mini; Spotify y YouTube Music. Conservar las que se usen; duplicidad no implica fallo ni ahorro automático de RAM al quitar una.
- Gmail y Adobe Reader: podrían ser opcionales si no se usan en la radio; no se inspeccionó su contenido ni se propone borrar datos.
- AIDA64: utilidad de diagnóstico que según la persona usuaria falla; no necesaria para operar el vehículo. No se investigó el fallo aquí.
- `com.enzo.paulo`, `com.vidure.app` y `com.google.android.verifier`: función no confirmada. No clasificar como basura; Vidure podría tener relación con una cámara/DVR. Conservar hasta verificar su uso.
- Herramientas del sistema MTKLogger/Proxy, EngineerMode, YGPS, autotest, OTA y manual: nombres que justifican evaluación, no una recomendación de deshabilitación. Podrían formar parte del soporte, diagnóstico o integración. OTA estaba en ejecución, pero no se inició ninguna búsqueda ni actualización.

La lista de paquetes deshabilitados devolvió cero entradas. Los paquetes instalados no consumen RAM de forma continua por el mero hecho de estar instalados. Con 18G libres internos, una limpieza indiscriminada tiene poca justificación.

## Launchers ligeros candidatos

| Opción | Compatibilidad documentada | Evaluación para esta radio |
|---|---|---|
| Original Jancar | Instalado y operativo, ARMv7, minSdk 26 | Primera opción: conservar integración y estudiar opciones visuales normales |
| KISS 3.26.0 | minSdk 21/Android 5.0; APK publicado de 2,1 MiB | Candidato prioritario por sencillez. Búsqueda y favoritos; revisar legibilidad y orientación horizontal. No incluye integración FM/CAN del fabricante |
| Olauncher v6.9.17 | Android 7.0/API 24 mínimo; APK publicado de 2,4 MiB | Alternativa minimalista basada en texto. Menos apropiado si requiere gestos pequeños o no ofrece buena composición 1024×600 |

Los tamaños de APK no son medidas de RAM. Las fuentes consultadas muestran proyectos Java/Kotlin con dependencias Android; no se encontró en esos archivos de compilación un requisito exclusivo ARM64. **Compatibilidad ARMv7 probable, no certificada para cada APK**: antes de una futura instalación hay que inspeccionar su manifiesto y `lib/`; aceptar APK sin código nativo o con `armeabi-v7a`, y rechazar uno exclusivamente `arm64-v8a`/x86. Un minSdk compatible tampoco asegura funcionamiento sobre un firmware modificado.

KISS puede pedir permisos de contactos/teléfono: no son necesarios para una prueba de accesos a aplicaciones. Olauncher ofrece funciones de red/fondo de pantalla: evitarlas en una configuración mínima. No se descargó ni instaló ningún APK. No se recomienda elegir versiones aleatorias antiguas desde repositorios desconocidos. Ninguno reemplaza servicios Jancar, cámara de reversa o MCU.

## Riesgo y reversibilidad de futuras mejoras

| Cambio propuesto, no ejecutado | Riesgo | Reversión prevista |
|---|---|---|
| Ordenar accesos y usar fondo estático dentro del launcher original | Bajo | Registrar posición/fondo anteriores y restaurarlos por la misma UI |
| Reducir widgets o animaciones expuestas en ajustes normales | Bajo–medio | Anotar cada valor original y reponerlo; no tocar opciones de fábrica |
| Abrir un launcher alternativo una sola vez, sin predeterminar | Medio | Salir y volver a Inicio original; si falla, no continuar |
| Cambiar HOME por ajustes normales | Medio | Ajustes → Apps predeterminadas → Inicio → original Jancar; puede haber diferencias al salir de FM/BT o del reposo |
| Reorganizar contenidos de USB en una fase separada | Medio, pérdida posible sin copia | Copia verificada previa y restauración de archivos; nunca borrar para “probar” |
| Quitar apps personales no usadas | Medio; puede perder datos | Reinstalar no recupera datos sin copia. No forma parte del plan inicial |
| Deshabilitar componentes Jancar/MTK/Google o forzar HOME por ADB | Alto | Reversión no garantizada con acceso normal; excluido |
| Root, firmware, MCU, CAN, actualizaciones o modificaciones de sistema | Alto | Fuera de alcance y prohibido |

## Plan progresivo, para una autorización futura

1. **Base funcional:** con el vehículo estacionado, registrar manualmente el aspecto y la ruta hacia Ajustes Android, el launcher original y su acceso. Medir tiempos de respuesta y capturar RAM/CPU con una carga repetible. No usar “RAM libre” como único criterio.
2. **Aclarar E/S:** repetir muestras actuales sin abrir apps nuevas. Registrar si el escaneo multimedia termina. Si después se autoriza una prueba física, retirar almacenamiento solo mediante expulsión segura y sin grabaciones activas; comparar con la misma carga y volver a conectar el mismo medio. No concluir que el USB es culpable por estar lleno.
3. **Personalizar el original:** cambiar una sola opción visual normal cada vez, anotando valor anterior. Probar fluidez y acceso a FM, BT y navegación. Restaurar inmediatamente si desaparecen controles. Esta fase no requiere instalar apps.
4. **Preparar un candidato:** si se autoriza instalar más adelante, verificar fuente, firma, minSdk y ABI del APK exacto. Priorizar KISS para una prueba sencilla; no conceder accesibilidad, administración del dispositivo ni permisos de contactos como requisito general.
5. **Prueba temporal:** abrir el candidato sin convertirlo en predeterminado. Mantener un acceso claro a Ajustes y al inicio original. Verificar 1024×600 horizontal, botones grandes, navegación atrás, acceso a apps Jancar y estabilidad. Si falla, volver al launcher original y detener la prueba.
6. **HOME, solo si hay vía normal confirmada:** abrir manualmente Apps predeterminadas y comprobar que el original se puede volver a seleccionar antes de cambiar nada. Si la opción está bloqueada o ausente, conservar el original. Tras una elección futura, medir memoria total: el proceso persistente original podría seguir activo.
7. **Pruebas funcionales:** comprobar FM y emisoras existentes, volumen/mute/fader tal como estaban, reproducción y avisos GPS, BT de audio/llamada, botones del volante, accesos CAN, cámara y retorno desde reversa. Las pruebas físicas de reversa deben hacerse con el vehículo inmovilizado y en condiciones seguras. No recalibrar ni cambiar protocolos. Verificar reposo y retorno cuando ocurra un ciclo normal autorizado; no ordenar reinicios.
8. **Criterio de aceptación y retorno:** aceptar solo si ninguna función empeora y la mejora se repite con igual carga. Ante pérdida de audio, cámara, botones o retorno a Inicio, volver por Ajustes al original Jancar y restituir los valores visuales anotados. Si no hay retorno normal disponible, detenerse; no improvisar cambios de sistema. La retirada de un launcher instalado sería otra acción futura expresamente autorizada, con posible pérdida de sus preferencias.

Este informe no es una copia de seguridad del firmware ni garantiza recuperar una integración averiada. En esta auditoría no hubo cambios que revertir.

## Fuentes consultadas

- [API 27 / O_MR1, Android Developers](https://developer.android.com/reference/android/os/Build.VERSION_CODES#O_MR1)
- [Autofill desde Android 8.0](https://developer.android.com/identity/autofill)
- [Correspondencia de Audio HAL HIDL y Android](https://source.android.com/docs/core/audio/hidl-implement)
- [KISS, ficha y versiones](https://f-droid.org/packages/fr.neamar.kiss/)
- [KISS, compilación y minSdk](https://github.com/Neamar/KISS/blob/master/app/build.gradle)
- [Olauncher, ficha y requisitos](https://f-droid.org/packages/app.olauncher/)
- [Olauncher, compilación](https://github.com/tanujnotes/Olauncher/blob/master/app/build.gradle)

## Inventario técnico completo

Origen obtenido con `pm list packages -s -f` y `pm list packages -3 -f`: 104 paquetes de sistema y 12 de usuario. “Sistema” se refiere al flag de Android, aunque el APK activo esté en /data por una actualización. Se suprimen los sufijos aleatorios de las rutas /data/app. El inventario no incluye contenidos ni cuentas.

| Tipo | Paquete | APK activo |
|---|---|---|
| Sistema | `com.adobe.reader` | `/data/app/com.adobe.reader/base.apk (ruta normalizada)` |
| Sistema | `com.android.chrome` | `/data/app/com.android.chrome/base.apk (ruta normalizada)` |
| Sistema | `com.android.vending` | `/data/app/com.android.vending/base.apk (ruta normalizada)` |
| Sistema | `com.can.activity` | `/data/app/com.can.activity/base.apk (ruta normalizada)` |
| Sistema | `com.google.android.apps.maps` | `/data/app/com.google.android.apps.maps/base.apk (ruta normalizada)` |
| Sistema | `com.google.android.gms` | `/data/app/com.google.android.gms/base.apk (ruta normalizada)` |
| Sistema | `com.google.android.youtube` | `/data/app/com.google.android.youtube/base.apk (ruta normalizada)` |
| Sistema | `com.android.providers.applications` | `/system/app/ApplicationsProvider/ApplicationsProvider.apk` |
| Sistema | `com.mediatek.atci.service` | `/system/app/AtciService/AtciService.apk` |
| Sistema | `com.autochips.android.atcLocationService` | `/system/app/AtcLocationService/AtcLocationService.apk` |
| Sistema | `com.android.bluetoothmidiservice` | `/system/app/BluetoothMidiService/BluetoothMidiService.apk` |
| Sistema | `com.mediatek.bluetooth.dtt` | `/system/app/BtTool/BtTool.apk` |
| Sistema | `com.mediatek.calendarimporter` | `/system/app/CalendarImporter/CalendarImporter.apk` |
| Sistema | `com.android.captiveportallogin` | `/system/app/CaptivePortalLogin/CaptivePortalLogin.apk` |
| Sistema | `com.autochips.carplay` | `/system/app/CarplayService/CarplayService.apk` |
| Sistema | `com.android.certinstaller` | `/system/app/CertInstaller/CertInstaller.apk` |
| Sistema | `com.android.companiondevicemanager` | `/system/app/CompanionDeviceManager/CompanionDeviceManager.apk` |
| Sistema | `com.mediatek.engineermode` | `/system/app/EngineerMode/EngineerMode.apk` |
| Sistema | `android.ext.shared` | `/system/app/ExtShared/ExtShared.apk` |
| Sistema | `com.google.android.ext.shared` | `/system/app/GoogleExtShared/GoogleExtShared.apk` |
| Sistema | `com.android.htmlviewer` | `/system/app/HTMLViewer/HTMLViewer.apk` |
| Sistema | `com.google.android.projection.sink` | `/system/app/ivi-AndroidAuto/ivi-AndroidAuto.apk` |
| Sistema | `com.mediatek.filemanager` | `/system/app/ivi-filemanager/ivi-filemanager.apk` |
| Sistema | `com.jancar.floatmenu` | `/system/app/ivi-float-menu/ivi-float-menu.apk` |
| Sistema | `com.android.keychain` | `/system/app/KeyChain/KeyChain.apk` |
| Sistema | `com.android.wallpaper.livepicker` | `/system/app/LiveWallpapersPicker/LiveWallpapersPicker.apk` |
| Sistema | `com.android.bluetooth` | `/system/app/MtkBluetooth/MtkBluetooth.apk` |
| Sistema | `com.android.providers.downloads.ui` | `/system/app/MtkDownloadProviderUi/MtkDownloadProviderUi.apk` |
| Sistema | `com.android.inputmethod.latin` | `/system/app/MtkLatinIME/MtkLatinIME.apk` |
| Sistema | `com.mediatek.mtklogger` | `/system/app/MTKLogger/MTKLogger.apk` |
| Sistema | `com.android.wallpaperpicker` | `/system/app/MtkWallpaperPicker/MtkWallpaperPicker.apk` |
| Sistema | `com.mediatek.gallery.op01` | `/system/app/OP01Gallery/OP01Gallery.apk` |
| Sistema | `com.mediatek.settings.op01` | `/system/app/OP01Settings/OP01Settings.apk` |
| Sistema | `com.mediatek.settingslib.op01` | `/system/app/OP01SettingsLib/OP01SettingsLib.apk` |
| Sistema | `com.mediatek.providers.settings.op01` | `/system/app/OP01SettingsProvider/OP01SettingsProvider.apk` |
| Sistema | `com.android.soundrecorder` | `/system/app/OP01SoundRecorder/OP01SoundRecorder.apk` |
| Sistema | `com.mediatek.systemui.op01` | `/system/app/OP01SystemUI/OP01SystemUI.apk` |
| Sistema | `com.mediatek.op01.phone.plugin` | `/system/app/OP01TeleService/OP01TeleService.apk` |
| Sistema | `com.mediatek.op.phone.plugin` | `/system/app/OPTeleServiceCommon/OPTeleServiceCommon.apk` |
| Sistema | `com.android.pacprocessor` | `/system/app/PacProcessor/PacProcessor.apk` |
| Sistema | `com.autochips.quickbootmanager` | `/system/app/QuickBootManager/QuickBootManager.apk` |
| Sistema | `com.android.providers.userdictionary` | `/system/app/UserDictionaryProvider/UserDictionaryProvider.apk` |
| Sistema | `com.android.wallpaperbackup` | `/system/app/WallpaperBackup/WallpaperBackup.apk` |
| Sistema | `com.android.smspush` | `/system/app/WAPPushManager/WAPPushManager.apk` |
| Sistema | `com.android.webview` | `/system/app/webview/webview.apk` |
| Sistema | `com.mediatek.ygps` | `/system/app/YGPS/YGPS.apk` |
| Sistema | `android` | `/system/framework/framework-res.apk` |
| Sistema | `com.mediatek` | `/system/framework/mediatek-res/mediatek-res.apk` |
| Sistema | `com.android.providers.blockednumber` | `/system/priv-app/BlockedNumberProvider/BlockedNumberProvider.apk` |
| Sistema | `com.mediatek.connectivity` | `/system/priv-app/CDS_INFO/CDS_INFO.apk` |
| Sistema | `com.android.defcontainer` | `/system/priv-app/DefaultContainerService/DefaultContainerService.apk` |
| Sistema | `com.android.externalstorage` | `/system/priv-app/ExternalStorageProvider/ExternalStorageProvider.apk` |
| Sistema | `android.ext.services` | `/system/priv-app/ExtServices/ExtServices.apk` |
| Sistema | `com.android.location.fused` | `/system/priv-app/FusedLocation/FusedLocation.apk` |
| Sistema | `com.google.android.gms.setup` | `/system/priv-app/GmsCoreSetupPrebuilt/GmsCoreSetupPrebuilt.apk` |
| Sistema | `com.google.android.ext.services` | `/system/priv-app/GoogleExtServices/GoogleExtServices.apk` |
| Sistema | `com.google.android.gsf` | `/system/priv-app/GoogleServicesFramework/GoogleServicesFramework.apk` |
| Sistema | `com.android.inputdevices` | `/system/priv-app/InputDevices/InputDevices.apk` |
| Sistema | `com.jancar.audiosettings` | `/system/priv-app/ivi-audio-settings/ivi-audio-settings.apk` |
| Sistema | `com.jancar.bluetooth` | `/system/priv-app/ivi-bt/ivi-bt.apk` |
| Sistema | `com.jancar.btservice` | `/system/priv-app/ivi-btservice/ivi-btservice.apk` |
| Sistema | `com.autochips.backcarapp` | `/system/priv-app/ivi-car-cameras/ivi-car-cameras.apk` |
| Sistema | `com.jancar.gallery` | `/system/priv-app/ivi-gallery/ivi-gallery.apk` |
| Sistema | `com.android.launcher3` | `/system/priv-app/ivi-launcher/ivi-launcher.apk` |
| Sistema | `com.jancar.manual` | `/system/priv-app/ivi-manual/ivi-manual.apk` |
| Sistema | `com.jancar.music` | `/system/priv-app/ivi-music/ivi-music.apk` |
| Sistema | `com.jancar.ota` | `/system/priv-app/ivi-OTA/ivi-OTA.apk` |
| Sistema | `com.jancar.radio` | `/system/priv-app/ivi-radio/ivi-radio.apk` |
| Sistema | `com.jancar.services` | `/system/priv-app/ivi-services/ivi-services.apk` |
| Sistema | `com.jancar.settings` | `/system/priv-app/ivi-settings/ivi-settings.apk` |
| Sistema | `com.android.systemui` | `/system/priv-app/ivi-systemui/ivi-systemui.apk` |
| Sistema | `com.jancar.tftdisplay` | `/system/priv-app/ivi-tftdisplay/ivi-tftdisplay.apk` |
| Sistema | `com.jancar.video` | `/system/priv-app/ivi-videoplayer/ivi-videoplayer.apk` |
| Sistema | `com.jancar.steeringwheelkeys` | `/system/priv-app/ivi-wheelkeystudy/ivi-wheelkeystudy.apk` |
| Sistema | `com.android.managedprovisioning` | `/system/priv-app/ManagedProvisioning/ManagedProvisioning.apk` |
| Sistema | `com.android.providers.calendar` | `/system/priv-app/MtkCalendarProvider/MtkCalendarProvider.apk` |
| Sistema | `com.android.carrierconfig` | `/system/priv-app/MtkCarrierConfig/MtkCarrierConfig.apk` |
| Sistema | `com.android.contacts` | `/system/priv-app/MtkContacts/MtkContacts.apk` |
| Sistema | `com.android.providers.contacts` | `/system/priv-app/MtkContactsProvider/MtkContactsProvider.apk` |
| Sistema | `com.android.documentsui` | `/system/priv-app/MtkDocumentsUI/MtkDocumentsUI.apk` |
| Sistema | `com.android.providers.downloads` | `/system/priv-app/MtkDownloadProvider/MtkDownloadProvider.apk` |
| Sistema | `com.android.providers.media` | `/system/priv-app/MtkMediaProvider/MtkMediaProvider.apk` |
| Sistema | `com.android.settings` | `/system/priv-app/MtkSettings/MtkSettings.apk` |
| Sistema | `com.android.providers.settings` | `/system/priv-app/MtkSettingsProvider/MtkSettingsProvider.apk` |
| Sistema | `com.mediatek.simprocessor` | `/system/priv-app/MtkSimProcessor/MtkSimProcessor.apk` |
| Sistema | `com.android.providers.telephony` | `/system/priv-app/MtkTelephonyProvider/MtkTelephonyProvider.apk` |
| Sistema | `com.android.phone` | `/system/priv-app/MtkTeleService/MtkTeleService.apk` |
| Sistema | `com.android.mtp` | `/system/priv-app/MtpDocumentsProvider/MtpDocumentsProvider.apk` |
| Sistema | `com.android.packageinstaller` | `/system/priv-app/PackageInstaller/PackageInstaller.apk` |
| Sistema | `com.android.provision` | `/system/priv-app/Provision/Provision.apk` |
| Sistema | `com.android.proxyhandler` | `/system/priv-app/ProxyHandler/ProxyHandler.apk` |
| Sistema | `com.android.sharedstoragebackup` | `/system/priv-app/SharedStorageBackup/SharedStorageBackup.apk` |
| Sistema | `com.android.shell` | `/system/priv-app/Shell/Shell.apk` |
| Sistema | `com.android.statementservice` | `/system/priv-app/StatementService/StatementService.apk` |
| Sistema | `com.android.storagemanager` | `/system/priv-app/StorageManager/StorageManager.apk` |
| Sistema | `com.android.vpndialogs` | `/system/priv-app/VpnDialogs/VpnDialogs.apk` |
| Sistema | `com.android.wallpapercropper` | `/system/priv-app/WallpaperCropper/WallpaperCropper.apk` |
| Sistema | `net.easyconn` | `/vendor/app/EasyConnection/EasyConnection.apk` |
| Sistema | `com.jan.autotest` | `/vendor/app/ivi-autotest-Client/ivi-autotest-Client.apk` |
| Sistema | `com.jancar.monster` | `/vendor/app/ivi-burn/ivi-burn.apk` |
| Sistema | `com.autochips.carplayapp` | `/vendor/app/ivi-CarPlay/ivi-CarPlay.apk` |
| Sistema | `com.mediatek.mtklogger.proxy` | `/vendor/app/MTKLoggerProxy/MTKLoggerProxy.apk` |
| Sistema | `android.auto_generated_rro__` | `/vendor/overlay/framework-res__auto_generated_rro.apk` |
| Sistema | `com.android.systemui.theme.dark` | `/vendor/overlay/SysuiDarkTheme/SysuiDarkThemeOverlay.apk` |
| Usuario | `com.android.mgstv` | `/data/app/com.android.mgstv/base.apk (ruta normalizada)` |
| Usuario | `com.dla.android` | `/data/app/com.dla.android/base.apk (ruta normalizada)` |
| Usuario | `com.enzo.paulo` | `/data/app/com.enzo.paulo/base.apk (ruta normalizada)` |
| Usuario | `com.finalwire.aida64` | `/data/app/com.finalwire.aida64/base.apk (ruta normalizada)` |
| Usuario | `com.google.android.apps.youtube.music` | `/data/app/com.google.android.apps.youtube.music/base.apk (ruta normalizada)` |
| Usuario | `com.google.android.gm` | `/data/app/com.google.android.gm/base.apk (ruta normalizada)` |
| Usuario | `com.google.android.verifier` | `/data/app/com.google.android.verifier/base.apk (ruta normalizada)` |
| Usuario | `com.kick.mobile` | `/data/app/com.kick.mobile/base.apk (ruta normalizada)` |
| Usuario | `com.opera.mini.native` | `/data/app/com.opera.mini.native/base.apk (ruta normalizada)` |
| Usuario | `com.spotify.music` | `/data/app/com.spotify.music/base.apk (ruta normalizada)` |
| Usuario | `com.vidure.app` | `/data/app/com.vidure.app/base.apk (ruta normalizada)` |
| Usuario | `tv.twitch.android.app` | `/data/app/tv.twitch.android.app/base.apk (ruta normalizada)` |
