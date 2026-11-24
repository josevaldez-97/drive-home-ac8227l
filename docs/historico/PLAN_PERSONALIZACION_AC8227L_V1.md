> Informe histórico saneado. Su estado corresponde a su fecha; consultar ESTADO_ACTUAL.md para la situación vigente. Algunos enlaces a binarios/evidencias originales son referencias al archivo local privado y no se distribuyen.

# Plan de personalización AC8227L — V1

Fecha: 22 de octubre de 2026, America/Asuncion.

## Resultado y alcance

Se consultaron DIAGNOSTICO_ADB_AUTORADIO.md y AUDITORIA_PERSONALIZACION_AC8227L.md. Se completaron las comprobaciones adicionales posibles con ADB de consulta y análisis estático en Windows. No se modificaron archivos, aplicaciones, predeterminados ni ajustes de la radio; no se iniciaron actividades. Las copias de APK y los scripts de análisis quedaron en la PC. Ningún script se subió al dispositivo.

La conexión Wi-Fi volvió a mostrar `device`, producto `full_8227L_demo`, modelo `8227L_demo`; hardware consultado: `ac8227l`. Se utilizó exclusivamente el identificador ADB antes autorizado para esta autoradio y `adb -s` en las consultas. No se exploraron otros equipos ni se reutilizó información de XQ4. El HOME final continuó siendo Jancar.

**Primera modificación persistente recomendada:** colocar un acceso nativo a Android Settings en el inicio original, si la interfaz Jancar permite hacerlo normalmente. Antes de ello corresponde una prueba visual autorizada de apertura y retorno, que no se ejecutó aquí. No empezar por instalar otro launcher, borrar archivos ni cambiar HOME.

## 1. Almacenamiento: qué está al 97%

| Volumen | Sistema de archivos / soporte | Uso observado | Interpretación |
|---|---|---|---|
| /data | ext4, userdata de mmc interno | 26G; 8.0G usados; 18G disponibles; 32% | Datos internos y aplicaciones |
| /storage/emulated | sdcardfs sobre /data/media | Mismos 26G y uso de /data | Vista de almacenamiento compartido interno, no otro disco |
| /system | ext4, partición ANDROID interna, montada ro | 1.4G; 94%; 89M disponibles | Sistema; no limpiar ni intentar liberar espacio |
| /vendor | ext4, partición VENDOR interna, montada ro | 496M; 86%; 72M disponibles | Componentes del fabricante |
| /cache | ext4 interno | 232M; 1% | No se eliminó caché |
| /jancar | ext4 interno | 496M; 3% | Datos del fabricante; proteger |
| /storage/udisk2 | Vista sdcardfs de un volumen vfat/FAT32 | 29G; 28G usados; 1.1G disponibles; **97%** | **Unidad USB externa** |
| /dev, /mnt y /storage | tmpfs | Tamaños virtuales | No son memoria flash adicional |

`/proc/mounts` identifica el soporte externo como `/dev/block/vold/public:8-1`, montado en `/mnt/media_rw/udisk2`. Las rutas `/storage/udisk2` y `/mnt/runtime/*/udisk2` son vistas del mismo soporte: no deben sumarse. `sm list-volumes all` lo declara público y montado; `/sys/class/block/sda/removable` devuelve 1. Esto distingue el USB de la memoria eMMC interna. Se omite el identificador de volumen por no ser necesario.

### Categorías medidas sin leer contenidos

Se recorrieron únicamente metadatos accesibles en el volumen USB y en `/storage/emulated/0`: tamaño lógico y extensión. Los nombres se procesaron transitoriamente para clasificar; no se guardaron listados de nombres ni se abrieron contenidos. No se consultaron bases privadas de apps en /data/data. Los dos recorridos finalizaron sin errores ni líneas sin interpretar. Una extensión permite una clasificación aproximada, no autenticar el formato real.

| Categoría | USB: archivos | USB: GB decimales | Interno compartido: archivos | Interno compartido: GB decimales |
|---|---:|---:|---:|---:|
| Audio | 4.359 | 29,5273 | 280 | 0,1564 |
| Vídeo | 1 | 0,0114 | 1 | 0,0265 |
| Imágenes | 56 | 0,0013 | 383 | 0,0022 |
| APK | 0 | 0 | 4 | 0,1362 |
| Comprimidos | 0 | 0 | 139 | 0,0788 |
| Documentos | 0 | 0 | 43 | 0,0073 |
| Otros/sin clasificar | 13 | 0,00007 | 2.592 | 3,1818 |
| **Total lógico** | **4.429** | **29,5401** | **3.442** | **3,5892** |

Más del 99,9% de los bytes lógicos del USB corresponden a extensiones de audio. `du -sk /storage/udisk2` informó 28.886.592 KiB, unos 27,55 GiB asignados. La diferencia con bytes lógicos y df responde a unidades, asignación y metadatos; no prueba archivos duplicados o espacio perdido.

En el almacenamiento compartido interno, mediciones de carpetas estándar: Download 104.188 KiB, Android 433.800 KiB, Pictures 204 KiB, DCIM 12 KiB, Music y Movies 4 KiB cada una. No representan todo /data ni deben sumarse con la tabla de categorías: son otra agrupación de parte de los mismos archivos. No se investigó contenido privado para explicar el resto de los 8G internos. Los 3,18 GB “otros” no están acreditados como caché, residuos ni archivos prescindibles.

### Opciones sin borrar

No hay una forma demostrada de aumentar el espacio libre de ese mismo USB conservando intactos todos sus archivos allí. Copiar a otro medio no libera el original. Una alternativa futura es copiar y verificar toda la biblioteca en un USB de mayor capacidad compatible y conservar el actual como respaldo; cambiaría el medio utilizado, sin borrar el anterior. Compatibilidad de capacidad/formato y conservación de rutas/playlists deben probarse antes de sustituirlo.

No se propone comprimir música ya comprimida, formatear, adoptar el USB como interno, mover aplicaciones ni migrar contenido sin copia y autorización. No se demostró que el 97% cause lentitud: la hipótesis de indexación multimedia de la auditoría anterior sigue pendiente de una comparación controlada. No se necesita limpiar el almacenamiento interno para preparar un acceso directo.

## 2. Jancar Launcher3 e integración

**Paquete:** `com.android.launcher3`.

**Actividad:** `com.jancar.launcher.act.ActLauncher`.

**Componente completo:** `com.android.launcher3/com.jancar.launcher.act.ActLauncher`.

APK: `/system/priv-app/ivi-launcher/ivi-launcher.apk`; versión previamente comprobada `2.0.AllInOne.20240717-152709`. La revisión del manifiesto del APK muestra una aplicación persistente, una sola actividad declarada y ningún servicio propio ni receptor declarado. ActLauncher está habilitada, usa singleTask y anuncia MAIN/HOME/LAUNCHER/DEFAULT. Su exportación efectiva deriva del intent-filter en esta versión Android; no declara un permiso de acceso propio. La consulta explícita resuelve el componente, pero no se lo inició.

HOME disponibles actualmente:

1. Jancar ActLauncher.
2. `com.android.settings/.FallbackHome`, actividad de espera de Android; **no es un launcher alternativo utilizable para personalizar**.

No hay KISS ni Olauncher instalados. HOME_SETTINGS resuelve a `com.android.settings/.Settings$AdvancedAppsActivity`. Esto demuestra infraestructura normal para elegir Inicio; no demuestra que la opción se muestre, acepte otro HOME o conserve la selección tras reposo. Instalar un launcher adicional no requiere por diseño deshabilitar el original; no hay motivo para hacerlo aquí.

### Relaciones comprobadas y límites

| Función | Evidencia | Consecuencia |
|---|---|---|
| Audio | En la auditoría, binding activo de Jancar Launcher3 a `com.jancar.services/.audio.AudioService` | Conservar launcher y servicios; un reemplazo puede perder controles propios |
| Bluetooth | BluetoothService enlaza servicios centrales, música y CAN; BtAppService activo | Integración demostrada en el sistema; no se certificó un binding directo launcher–BT |
| FM | FmService y RadioService centrales activos; paquete `com.jancar.radio` | Conservar paquetes y usar sus interfaces normales |
| Cámara | backcarapp persistente y HAL backcar activo | No afirmar que depende directamente de HOME ni que un HOME nuevo será transparente |
| CANBUS | `com.can.activity` enlazado a audio/BT; CarService y ClusterService centrales | Integración indirecta demostrada; protocolo físico no inspeccionado |

El análisis estático del launcher también encuentra referencias a ajustes Android en `Page_Main.ResponseClick` y una tabla `FuncUtils.FILTER_PACKNAMES1` que incluye `com.android.settings`. Es un indicio de filtrado del catálogo; no prueba que el icono esté siempre visible o que pueda agregarse a cualquier diseño. No se cambió ese filtro. No se han probado cámara, FM o controles del volante mediante acciones físicas.

## 3. Android System y el código 5678

### Identidad y ruta normal

**Paquete real de ajustes Android:** `com.android.settings`, APK `/system/priv-app/MtkSettings/MtkSettings.apk`.

**Pantalla principal estándar:** `com.android.settings/.Settings` — clase completa `com.android.settings.Settings`.

El intent público `android.settings.SETTINGS` resuelve exactamente a esa actividad. MAIN/LAUNCHER enumera tanto `.Settings` como `com.ATCSetting.mainui.MainActivity`. Esta última es otra pantalla del fabricante dentro del mismo APK y **no se recomienda para el acceso “Android System”**.

En el manifiesto, Settings y su alias de inicio tienen intent-filters públicos y no se ve permiso requerido de aplicación/actividad ni exported=false. En este Android, eso permite exportación por defecto. El Package Manager actual también resuelve la actividad. **Viabilidad estática alta para abrir Ajustes por la ruta pública, sin entrar en actividades de fábrica.** No se ejecutó el intent; si al abrir normalmente aparece un control de autorización, debe respetarse y detenerse la prueba.

### Qué abre 5678

En el APK de Jancar Settings se identificó la pantalla `com.jancar.settings.ui.activity.FactoryPasswordActivity`. Su código contiene `checkInput`, `getIntentForAndroidSettings` y la cadena 5678. El constructor de ese intent selecciona `com.android.settings/com.android.settings.Settings` para esta familia; incluye una variante para otras plataformas que no se usó.

Hay evidencia aún más directa en la ruta incluida `com.jancar.settings.PvCansetFragment.enterListView`: tras comparar 5678 construye un ComponentName con el paquete y clase anteriores y llama a startActivity. El fragmento es un controlador de interfaz, no una actividad independiente para abrir por ADB. La existencia de rutas antiguas en el APK no prueba cuál muestra cada skin; la ruta visible exacta requiere validación manual futura. No se introdujo el código, no se buscaron códigos alternativos y no se modificaron contraseñas.

### Accesos directos

- El alias MAIN/LAUNCHER de Settings ya existe: la opción menos invasiva sería agregar o mover **ese icono existente** desde el catálogo del launcher original, si el diseño lo ofrece, y denominarlo Android System solo si permite renombrar.
- También existe `com.android.settings/.CreateShortcut`, registrada para `android.intent.action.CREATE_SHORTCUT`. Puede ofrecer accesos a secciones de Ajustes; no está acreditado que ofrezca la raíz de Android System.
- En el manifiesto del launcher Jancar no hay receptor INSTALL_SHORTCUT ni actividad CONFIRM_PIN_SHORTCUT. Por ello, la presencia de CreateShortcut no garantiza que Jancar acepte atajos estándar. No se enviaron broadcasts ni se escribió su base de datos.
- No se inspeccionaron accesos del usuario en bases privadas. El informe confirma componentes disponibles, no un icono ya colocado en pantalla.

**Decisión:** conservar Jancar, probar primero la entrada pública de Settings con autorización para abrirla y después usar únicamente su mecanismo normal de favoritos/iconos. Si no existe esa opción, documentar el límite; no instalar un creador de atajos ni forzar actividades de fábrica como parte de V1. La contraseña no es la única ruta declarada de acceso a Ajustes: existe una entrada pública, aunque su apertura visual sigue pendiente.

## 4. KISS y Olauncher

Se descargaron a **la PC**, desde los enlaces de F-Droid consultados, los dos APK exactos y se leyeron sus manifiestos y entradas ZIP. No se copiaron a la radio ni se ejecutaron. La validación de fuente HTTPS y hashes de esta copia no sustituye verificar firma/certificado antes de una instalación futura.

| Aspecto | KISS | Olauncher |
|---|---|---|
| Paquete | fr.neamar.kiss | app.olauncher |
| Versión inspeccionada | 3.26.0, code 224 | v6.9.17, code 113 |
| minSdk del APK | 21 | 24 |
| targetSdk del APK | 36 | 36 |
| API 27 | Supera el mínimo | Supera el mínimo |
| ARMv7 32 bits | Sin bibliotecas nativas empaquetadas en lib/; no impone ABI ARM64 | Igual: sin bibliotecas nativas en lib/ |
| Tamaño del archivo | 2.205.788 bytes | 2.477.067 bytes |
| Actividad inicial | fr.neamar.kiss.MainActivity | app.olauncher.MainActivity |
| Orientación del manifiesto | user; admite orientación del usuario/sistema | No fija orientación en MainActivity |
| RAM mínima documentada | No se encontró una cifra oficial fiable | No se encontró una cifra oficial fiable |
| Pantalla 1024×600 | Candidato para favoritos grandes; probar teclado, horizontal y márgenes | Candidato de texto; probar legibilidad, gestos y distribución horizontal |
| Integración vehículo | No reemplaza servicios OEM | No reemplaza servicios OEM |

La compatibilidad ABI del contenido inspeccionado queda mejor respaldada que en la auditoría anterior. No garantiza ejecución: quedan dependencias del framework modificado, comportamiento gráfico y funcionamiento real. targetSdk=36 no exige Android 16: el mínimo de instalación es minSdk. No hay un presupuesto de RAM medido porque no se instalaron ni abrieron; los ~2 MB del APK no son consumo de RAM.

El original ocupa unos 54 MiB PSS en la auditoría y es persistente: otro HOME podría sumar consumo. La prueba futura debe comparar el total, no solo el proceso nuevo. Conservar el original instalado, habilitado y accesible en todas las fases.

### Instalación y reversión futuras, no autorizadas por esta preparación

1. Verificar firma, hash, procedencia y manifiesto del APK exacto. Elegir un solo candidato; KISS sería la primera prueba por su sencillez y favoritos.
2. Registrar el HOME original y la ruta normal de recuperación; no continuar si no puede abrirse Ajustes de forma permitida.
3. Instalar el candidato solo tras autorización futura. No usar opciones para degradar versiones, conceder todos los permisos ni reemplazar apps del sistema.
4. Abrirlo temporalmente sin cambiar predeterminados. Denegar permisos que no sean necesarios para accesos a apps; no habilitar administración del dispositivo o accesibilidad para funciones accesorias.
5. Validar horizontal 1024×600 y retorno a Jancar. Solo después considerar la elección normal de Inicio y las pruebas funcionales en un contexto seguro.
6. Reversión: volver a seleccionar Jancar por Ajustes. Si se decide retirar el candidato, desinstalar únicamente su paquete tras autorización; se perderían sus preferencias. Volver a abrir Jancar por ADB solo cambia la pantalla visible, **no restablece automáticamente el HOME predeterminado**.

Hashes de las copias inspeccionadas:

```text
KISS 224 SHA-256
da6ab0b1219ad3b5ee573698523fb15d60a918083e0843f94a03c1b12e1098c9
Olauncher 113 SHA-256
a8333a2f4cc8bf1a001d9a4384b1ea9ff59b84fcf641027fa8b034707115e44c
```

## 5. Netflix: diagnóstico preliminar

| Factor | Comprobación y significado |
|---|---|
| Android efectivo | Se conserva el diagnóstico previo: base 8.1/API 27 probable, confianza media-alta; no Android 12 certificado |
| Requisito vigente | La ayuda oficial indica Android 9 o superior para la app más reciente de teléfonos/tabletas. Si la base 8.1 se confirma, queda por debajo |
| CPU | ARMv7 de 32 bits; no se encontró en la ayuda consultada una exigencia general de 64 bits para toda app Netflix. No atribuir la incompatibilidad solo a la ABI |
| App instalada | Package Manager no encontró com.netflix.mediaclient; no se instaló ni se reprodujo un error concreto |
| Play Protect | Estado **no determinado**. Play Store y GMS instalados no demuestran certificación. No se leyó información privada de Google ni se ejecutó atestación |
| DRM | media.drm existe, pero su consulta no devolvió información útil. No se obtuvo un nivel Widevine |
| Plugins | En /vendor/lib/mediadrm se encontró únicamente libdrmclearkeyplugin.so. No se encontraron motores Widevine en las rutas habituales consultadas; no equivale a una búsqueda exhaustiva |
| Propiedades DRM | drm.service.enabled=false; propiedades MediaTek Widevine L1/L3 vacías. La primera es una propiedad heredada: por sí sola no demuestra que toda MediaDrm esté deshabilitada |
| Códecs | XML MediaTek declara AVC/H.264 y HEVC hasta 1920×1088, reproducción adaptativa; no se observó una variante secure en esos bloques. Configuración declarada, no prueba de decodificación protegida |

Netflix requiere Widevine L1 para HD; su ayuda indica SD cuando el dispositivo informa L3. **Aquí no se demostró ni L1 ni L3.** ClearKey no sustituye Widevine para Netflix. Tener un decodificador H.264 no demuestra compatibilidad con licencias, ruta de vídeo segura o aceptación por Netflix.

Conclusión: el requisito de Android es un obstáculo probable y la disponibilidad de DRM adecuado es dudosa, pero no se acreditó una causa única. La certificación queda pendiente de una consulta visual normal en Play Store → Ajustes → Información → Certificación Play Protect; no se abrió la tienda para preservar el alcance de consultas ADB. No confundir certificación con el interruptor del análisis Play Protect. No se proponen APK antiguas, cambios de propiedades, DRM, firmware ni actualizaciones. Si el dispositivo no está admitido, usar un equipo oficialmente compatible es la alternativa sin alterar esta radio.

## 6. Cambios recomendados por riesgo

| Acción futura | Riesgo y condición | Reversión |
|---|---|---|
| Colocar icono nativo de Android Settings | Bajo si la UI original lo permite; primera modificación recomendada | Quitar solo el acceso del escritorio, sin desinstalar Settings |
| Ordenar iconos/favoritos existentes | Bajo; registrar disposición previa | Restaurar las posiciones por la misma interfaz |
| Fondo estático normal | Bajo, si el launcher lo expone | Volver al fondo anterior |
| Probar KISS sin predeterminarlo | Medio; requiere autorización para instalar | Abrir Jancar; retirar candidato solo si se autoriza |
| Seleccionar otro HOME | Medio; recuperación normal validada previamente | Ajustes de Inicio → Jancar |
| Sustituir USB por uno mayor con copia verificada | Medio; fase separada | Volver al medio original conservado; playlists/rutas pueden variar |

No se recomienda limpiar memoria, borrar cachés, forzar detención, deshabilitar servicios, cambiar animaciones globales por ADB o modificar paquetes críticos para V1. Una mejora visual no debe cambiar FM, cámara, BT, CAN, GPS, audio ni controles del volante.

## 7. Recuperación preparada

Antes de cualquier futuro cambio, conservar ADB autorizado y acceso permitido a Ajustes, y anotar el componente original. No depender exclusivamente de presionar Inicio: tras cambiar HOME podría abrir el candidato que falla.

1. Intentar volver al original mediante su icono o, si está autorizado abrir actividades, el componente explícito documentado abajo.
2. Si se había cambiado HOME, abrir Ajustes de Inicio y elegir Jancar normalmente. Abrir la actividad original no basta para cambiar el predeterminado.
3. Restaurar solo la disposición/fondo modificados. Para un acceso directo, eliminar únicamente el acceso.
4. Si aparece una contraseña o permiso, usar la autorización normal del propietario; no forzar una actividad restringida. Si falla la apertura pública o ADB deja de estar autorizado, detenerse. No usar pm clear, deshabilitaciones, root, reset, flasheo ni reinicios como recuperación improvisada.

No se puede garantizar recuperación automática de un firmware modificado. Por eso, no cambiar HOME antes de validar visualmente el retorno. Ninguna prueba de este plan requiere mover el vehículo.

## 8. Comandos propuestos, NO ejecutados

Los siguientes comandos que abren pantallas cambian la interfaz visible. Están documentados para una fase autorizada posterior, no forman parte de las consultas ejecutadas. El identificador se debe tomar exclusivamente de la conexión confirmada de esta radio; no elegir el primer Android de una lista.

Preparación y control de identidad en PowerShell:

```powershell
$Adb = 'C:\platform-tools\adb.exe'
$AutoradioAdb = '<IDENTIFICADOR_ADB_CONFIRMADO_DE_ESTA_AUTORADIO>'
$lista = & $Adb devices -l
$lista
$linea = $lista | Where-Object {
    $_ -match ('^' + [regex]::Escape($AutoradioAdb) + '\s+device\s+.*model:8227L_demo\s')
}
if (-not $linea) { throw 'Autoradio no conectada, no autorizada o identidad distinta' }
$hardware = (& $Adb -s $AutoradioAdb shell getprop ro.hardware).Trim()
if ($hardware -ne 'ac8227l') { throw 'Hardware distinto; detenerse' }
```

**Primera prueba visual propuesta:** abrir exclusivamente la entrada estándar ya pública de Ajustes, sin extras de fábrica. Si solicita autorización, detenerse y respetarla.

```powershell
& $Adb -s $AutoradioAdb shell am start -a android.settings.SETTINGS -n com.android.settings/.Settings
```

**Retorno explícito al launcher original:**

```powershell
& $Adb -s $AutoradioAdb shell am start -a android.intent.action.MAIN -c android.intent.category.HOME -n com.android.launcher3/com.jancar.launcher.act.ActLauncher
```

**Recuperación del predeterminado, solo abrir la pantalla y luego elegir manualmente:**

```powershell
& $Adb -s $AutoradioAdb shell am start -a android.settings.HOME_SETTINGS
```

No hay un comando ADB estándar demostrado para colocar un acceso de Android System en este launcher sin escribir su configuración o depender de protocolos no acreditados. Por ello **no se propone un broadcast INSTALL_SHORTCUT, escribir una base de datos ni cambiar HOME**. La primera modificación persistente debe hacerse por la interfaz original, si existe la opción; se revierte quitando ese acceso. Si no existe, detener V1 y evaluar otra alternativa en una fase separada.

Para una instalación futura independiente, los paquetes candidatos ya están identificados y el procedimiento se describe en la sección 4. No se incluyen comandos de instalación en el bloque de la primera modificación: no son necesarios para el acceso nativo y no fueron autorizados en esta fase.

## Comprobado frente a pendiente

**Comprobado:** conexión device de la autoradio; USB FAT32 al 97% dominado por audio; memoria interna al 32%; componente Jancar y HOME sin cambios; entrada pública Settings y creador de accesos registrados; rutas estáticas de Jancar asociadas a 5678; minSdk y ausencia de bibliotecas nativas en los dos APK candidatos inspeccionados; declaraciones de códecs y falta de información concluyente de DRM.

**Pendiente o hipotético:** apertura visual sin contraseña; ruta exacta del skin hacia 5678; icono de Settings visible o agregable en Jancar; cambio y persistencia de HOME; RAM y ergonomía reales de KISS/Olauncher; causalidad entre USB y lentitud; nivel Widevine, certificación Play Protect y reproducción Netflix. Android 8.1 sigue siendo una conclusión probable, no certificada.

La investigación se detiene antes de abrir pantallas o efectuar cualquier modificación. No quedó aplicado ningún cambio persistente que requiera reversión.

## Fuentes externas

- [KISS: versiones y requisitos](https://f-droid.org/packages/fr.neamar.kiss/)
- [KISS: manifiesto del proyecto](https://github.com/Neamar/KISS/blob/master/app/src/main/AndroidManifest.xml)
- [Olauncher: versiones y requisitos](https://f-droid.org/packages/app.olauncher/)
- [Olauncher: manifiesto del proyecto](https://github.com/tanujnotes/Olauncher/blob/master/app/src/main/AndroidManifest.xml)
- [Netflix: requisitos Android y Widevine](https://help.netflix.com/en/node/23939)
- [Netflix: dispositivo incompatible](https://help.netflix.com/en/node/57688)
- [Google: comprobar certificación Play Protect](https://support.google.com/googleplay/answer/7165974)
- [AOSP: exportación por defecto de actividades con intent-filters en Android anterior](https://android.googlesource.com/platform/frameworks/base/+/3155825/docs/html/guide/topics/manifest/activity-element.jd)

Las versiones y requisitos externos se consultaron durante esta preparación. Las conclusiones sobre esta unidad provienen de consultas y del análisis de sus APK, no de instrucciones para otros modelos.
