> Informe histórico saneado. Su estado corresponde a su fecha; consultar ESTADO_ACTUAL.md para la situación vigente. Algunos enlaces a binarios/evidencias originales son referencias al archivo local privado y no se distribuyen.

# Jancar: temas, configuración y versiones — AC8227L

Fecha: 23 de octubre de 2026, America/Asuncion.

## Resultado

**El launcher actual ya incluye 266 paquetes de HOME horizontal, con layouts internos, y 262 miniaturas catalogadas para el selector (IDs 5–266).** No hace falta actualizar firmware para disponer de esos recursos. La configuración principal respaldada indica `Land=93` y `AppLand=46`.

La capacidad de modernización por selección de plantilla es considerable, pero no se certificó el aspecto de las 266 ni su adaptación a 1024×600. Sus recursos internos están cifrados. Se entregan un índice numérico HTML y CSV, no imágenes inventadas ni capturas de otros modelos presentadas como propias.

No se identificó un APK posterior de Jancar cuya compatibilidad y firma estén comprobadas para esta unidad. Las versiones de sistema 1.1.62 y 1.1.80 existen en referencias externas, pero no equivalen a una actualización segura del launcher aislado.

En esta investigación solo hubo lecturas ADB, copias hacia la PC y análisis local. No se instalaron actualizaciones, importaron configuraciones, modificaron APK, eligieron temas, reiniciaron procesos o cambiaron preferencias. KISS no se utilizó ni se retiró. HOME siguió resolviendo a Jancar al finalizar las consultas.

## Respaldo realizado y límites

Carpeta: `JANCAR_RESPALDO_20261023`, junto a este informe. Incluye:

- Nueva copia del APK instalado `ivi-launcher.apk`.
- **11 archivos accesibles** de `/jancar/config`: can_config.json, duraspeed.ini, ivi-config.ini, ivi-customer.ini, ivi-launcher.json, ivi-priapps.ini, ivi-settings.ini, ivi-studykey.ini, jac_config.json, jac_rear_output.json y jac_settings.json.
- **Tres archivos existentes** en `/storage/emulated/0/config`: ivi-customer.ini, ivi-launcher.json e ivi-settings.ini, separados en `export_existente`.
- Manifiesto de copia con rutas, tamaños y hashes; verificación remota de los tres archivos principales; inventario de recursos/temas; certificado público extraído y huellas v1/v2.

La copia inicial de la carpeta completa se detuvo ante un archivo sin permiso; después se copiaron los archivos individualmente, respetando cada denegación. No se elevaron privilegios ni se alteraron permisos.

**Diez archivos no fueron accesibles:** displayparams.json, ivi-radio-cfg.ini, cinco pointercal*.xml, readme_radio_setting.txt, screen_voltage.json y touch_key.xml. Las carpetas privadas de Jancar en /data/user y /data/user_de tienen permisos restrictivos y no se copiaron. También se denegaron subcarpetas /jancar/Android, misc y lost+found.

Por tanto, este es un **respaldo parcial de archivos accesibles**, no una imagen de firmware ni una garantía de recuperación completa de ajustes eléctricos, calibración o radio. Las copias de CAN, estudio de teclas y otros parámetros se conservan como evidencia, no como propuestas de edición.

No se encontró `iviconfig.zip` en la búsqueda limitada a cuatro niveles de los dos almacenamientos compartidos disponibles. Esto no demuestra que no exista a mayor profundidad o en ubicaciones restringidas. No se generó una exportación nueva porque podría requerir acciones de menús técnicos y escritura en el dispositivo.

### Las dos configuraciones no son equivalentes

| Campo | /jancar/config/ivi-launcher.json | Copia pública existente |
|---|---|---|
| Land | 93 | "6" |
| AppLand | 46 | 4 |
| Port | 6 | "6" |
| AppPort | 1 | 1 |
| TransFormer | 14 | "1" |

El código inicializa la ruta de configuración `jancar/config/ivi-launcher.json`, comprueba `/jancar/config` y contempla `/sdcard/config/ivi-launcher.json` como alternativa. La ruta principal existe en esta unidad. No se extrajo el estado privado en memoria del launcher, por lo que se distingue la configuración principal de una lectura directa de todos sus campos internos.

**No restaurar la copia pública encima de la actual.** Cambiaría otros valores además del tema. Los hashes remotos de ivi-launcher.json, ivi-customer.ini e ivi-settings.ini coinciden con las copias principales guardadas en la PC. El manifiesto identifica las copias de origen.

## Launcher instalado: identidad y certificado

| Campo | Resultado |
|---|---|
| Paquete | com.android.launcher3 |
| Versión | 2.0.AllInOne.20240717-152709 |
| versionCode | 2020 |
| APK | /system/priv-app/ivi-launcher/ivi-launcher.apk |
| Tamaño | 67.534.678 bytes |
| ABI / minSdk / targetSdk | armeabi-v7a / 26 / 27 |
| Actividad | com.jancar.launcher.act.ActLauncher |
| Componentes estáticos | Una actividad; sin servicios, receptores o proveedores propios declarados |
| Integración | Application persistente y UID de sistema compartida; receptores dinámicos y bindings OEM ya comprobados |
| Assets | 417 entradas |
| Recursos res/ | 369 entradas; 292 bajo drawable y 39 bajo layout |

SHA-256 del APK actual, idéntico al analizado previamente:

```text
b00394cfaa067a4cc485d0088fed111878bccca791d440fcd7bd893c284723cd
```

Se extrajo el certificado de META-INF/CERT.RSA y del bloque APK Signature Scheme v2: **las huellas coinciden**.

```text
Certificado SHA-256:
c8a2e9bccf597c2fb6dc66bee293fc13f2fc47ec77bc6b2b0d52c11f51192ab8
Subject/Issuer: CN=Android, OU=Android, O=Android,
L=Mountain View, ST=California, C=US, email=android@android.com
Vigencia declarada: 2008-04-15 a 2035-09-01
```

Es una identidad de certificado genérica; su nombre no acredita que una descarga posterior provenga del fabricante. Se extrajeron certificados y huellas, sin presentar este trabajo como una verificación criptográfica independiente completa de todas las firmas/digests. La coincidencia de firma de un candidato sería necesaria, pero no suficiente, para compatibilidad con servicios y permisos de sistema.

## TEMAS QUE YA TENEMOS

Los archivos .ogg de assets inspeccionados son contenedores ZIP, no audio. Sus directorios centrales permiten enumerar recursos sin descifrar los contenidos. Los encabezados usan versiones ZIP no habituales; el analizador local permitió leer el directorio sin modificar el APK.

| Familia | IDs presentes, sin huecos | Cantidad | Configuración principal |
|---|---|---:|---:|
| HOME horizontal: Land | 1–266 | 266 | 93 |
| Catálogo horizontal: AppLand | 1–113 | 113 | 46 |
| HOME vertical: Port | 1–14 | 14 | 6 |
| Catálogo vertical: AppPort | 1–6 | 6 | 1 |

Son **399 IDs en cuatro familias**, no 399 HOME horizontales. Cada paquete Land numerado contiene `raw/page_main.xml`; en total esos paquetes contienen 462 XML internos. Los 39 layouts ordinarios de res/ no representan el total de diseños HOME.

Hay cuatro variantes adicionales: land_17_52.ogg, land_31_16.ogg, land_161_night.ogg y land_188_night.ogg. El código getStrZipLayout las trata como variantes, no como cuatro nuevos números Land.

### Valores válidos frente a presencia de archivos

- El selector horizontal contiene entradas de miniatura `theme/05.webp` a `theme/266.webp`: **262 IDs de catálogo**, sin huecos.
- Los paquetes 1–4 existen, pero no tienen esas miniaturas en el catálogo inspeccionado. No se proponen como primeras pruebas ni se certifican como opciones normales de la UI.
- ReadPreference contiene el límite 266 para el índice horizontal y un valor de recuperación 5; el vertical usa el límite 14. Esto respalda el alcance encontrado, sin convertir todo recurso en una garantía funcional.
- AppLand y AppPort tienen paquetes consecutivos en los rangos anteriores. El código setFixThemeApp puede asociar un catálogo a determinados HOME: no se presume que todas las combinaciones de números sean equivalentes o válidas visualmente.

La enumeración individual está en `INDICE_TEMAS.csv` y el HTML entregado. No se agregaron ni eliminaron temas del dispositivo.

## TEMAS OCULTOS

**Se comprobaron muchos recursos no activos; no se pudo medir qué subconjunto está oculto en el selector visible actual.** En la configuración principal LandList, AppLandList, PortList y AppPortList están vacíos. Los comentarios incluidos por el proveedor indican que vacío/sin configurar permite todas las opciones, mientras que la cadena "null" fija el tema e impide elegir. Por tanto, no hay una lista explícita que esté restringiendo a 93 en ese archivo.

El código contiene popThemeDlg, popThemeFullScreenDlg, chooseWallPaper y filtros dependientes de tema/cliente. Que no se haya encontrado antes un menú en una zona vacía no prueba ausencia del selector interno. No se ejecutaron gestos especulativos ni se abrió un menú técnico para forzarlo.

### Miniaturas, índice y 1024×600

Se catalogaron 262 previews horizontales, pero están cifrados, al igual que los layouts internos y las imágenes de cada tema. El índice HTML muestra números, archivo, familia y estado del archivo de configuración; **no muestra previews recuperados**. No se intentó adivinar claves ni se modificaron los contenedores para abrirlos.

El diseño actual está funcionalmente observado en 1024×600 en las sesiones anteriores y corresponde al Land=93 de la configuración principal. Para los demás, “Land” acredita orientación horizontal, no adaptación correcta a esa resolución. Sin descifrar/interpretar sus XML o previsualizarlos en la unidad, no se puede certificar tamaño de texto, márgenes, escalado ni ausencia de controles fuera de pantalla. No se recomiendan los temas verticales para esta pantalla.

Como referencia comunitaria, se mencionan temas con accesos personalizables —70, 73, 151, 159, 160, 168 y 185— en versiones de esta familia. Todos esos paquetes existen aquí, pero **sus prestaciones concretas no fueron validadas en este APK**. La fuente se obtuvo mediante resultados indexados; el acceso completo a 4PDA devolvió 403. [Referencia comunitaria](https://4pda.to/forum/index.php?showtopic=1080009&st=80).

## QUÉ PODEMOS PERSONALIZAR SIN CAMBIAR APK

Los campos siguientes fueron encontrados en los archivos y, para los principales del launcher, en ReadPreference/savePreference. Se documenta capacidad, no autorización para editarlos ahora.

| Elemento | Archivo/campo exacto | Evidencia y límite |
|---|---|---|
| Tema HOME horizontal | ivi-launcher.json → Land | Selección numérica de plantilla; principal 93 |
| Apariencia de Aplicaciones | AppLand | Principal 46; puede tener asociación automática con HOME |
| Temas verticales | Port / AppPort | Existen, pero no apropiados para esta prueba horizontal |
| Opciones del selector | LandList / AppLandList / PortList / AppPortList | Listas separadas por coma; vacío permite catálogo según comentario; "null" bloquea selección. No cambiar como primera prueba |
| Transición del catálogo | TransFormer | Comentario documenta 1–16; actual 14. No es una nueva distribución HOME |
| Accesos/slots configurables | MainApp | El código mantiene mListStrMainApps y lee/escribe una lista separada por punto y coma. Vacía en el principal. Su uso depende de la plantilla; no hay un esquema universal de botones acreditado |
| App de radio a abrir | radioPackageName | Actual com.jancar.radio; cambia asociación lógica, no hardware. Mantener OEM |
| Fondo seleccionado | IndexBk | Índice de fondo; actual 0. Catálogo y efecto dependen del tema |
| Fondo propio del tema | ThemeNoDefaultBk | Máscara/lista leída y escrita por el launcher; no se validó una correspondencia segura para editar posiciones manualmente |
| Logos de ciertas plantillas | IndexLogoApp91 / IndexLogoApp16 | Referencias específicas de diseño; no equivalen a logo de arranque ni deben confundirse con él |
| Navegación predeterminada | ivi-settings.ini, sección Global: DefaultNaviPackage; SDK SettingModel.getNavigationPackage | La INI contiene un valor por defecto, mientras que el mapeo vivo abrió Maps. No confundir valor por defecto con preferencia efectiva guardada |
| Visibilidad del ajuste de navegación | Global.NaviSettingsVisible | Controla disponibilidad de la opción de UI, no garantiza selección automática |
| Nombres de apps/botones | Sin campo genérico acreditado | No se encontró un equivalente universal a label/name para todos los botones |
| Música y Bluetooth | Asociaciones OEM y SDK en código/layouts | No se encontró un campo global seguro equivalente a radioPackageName para reemplazarlas libremente |
| Widgets/ventanas | Dependen del layout y de funciones ActivityView del launcher | Hay soporte de ventanas en código, pero no se acreditó un JSON universal que permita colocar cualquier widget o pantalla |
| Distribución/colores/iconos | Principalmente plantilla Land y recursos del tema | Elegir otra plantilla cambia el conjunto; no equivale a editar libremente posiciones individuales |

Algunos campos —childLock, useMPH, isHave360, hideCanbusGroup o parámetros de otras INI— afectan modos o funciones ajenas a la modernización visual. No se proponen como ajustes estéticos.

**Conservar sin editar:** ivi-config.ini, can_config.json, ivi-studykey.ini, parámetros de radio, calibración, pantalla/voltaje, cámara, audio físico y amplificador. Global/ModeControl no es una lista inocua de favoritos: puede afectar la tecla de cambio de fuente y funciones del vehículo.

La configuración de cliente incluye CustomAndroidVersion=12, corroborando que el texto anunciado de Android puede personalizarse. No se debe usar ese campo para afirmar una actualización real de Android ni modificarlo para simular compatibilidad.

## QUÉ REQUERIRÍA MODIFICAR EL APK

Diseños no incluidos, sustitución general de iconos, nuevos textos fijos, cambios arbitrarios de geometría o nuevas acciones sin soporte de la plantilla requieren modificar recursos/lógica o un sistema de temas externo oficialmente documentado. No se encontró un mecanismo oficial externo general para esta unidad.

Aunque los recursos se empaqueten como ZIP dentro de assets, reemplazarlos dentro del APK altera su firma. El launcher es una app privilegiada con UID compartida y SDK del fabricante: no es un APK intercambiable sin más. Recompilar o firmar con otra clave puede impedir la instalación, romper permisos o crear incompatibilidad. No se modificó ninguna copia para instalarla ni se recomienda ese camino como primera mejora.

## VERSIONES MÁS NUEVAS ENCONTRADAS

La propiedad consultada en esta unidad es `JCAC10003-OC2-V1.1.30R5-240718_1125`. La referencia inicial aportada incluye el sufijo AA-C0 y escribió 0C2; se conservan esas diferencias textuales, sin asumir que O/0 y AA/AC sean siempre intercambiables. ro.board.platform=ac8227l y ro.mediatek.platform=AC8227L; ro.product.board no devolvió una revisión física.

| Comparación | Nuestra unidad | 1.1.62R0, 23-04-2025 | 1.1.80R6, 18-11-2025 |
|---|---|---|---|
| Identificación | JCAC10003, build julio 2024 | Cadena completa confirmada en informe de laboratorio | Cadena completa comunicada por un propietario |
| Plataforma | AC8227L comprobada por consultas | Familia JCAC10003; CPU/PCB no certificados por la coincidencia de nombre | AC8227L según propietario |
| MCU | JCMM30-0-2024.06.09_23:12, dato aportado | El informe usa exactamente ese identificador de hardware | El propietario indica ese mismo MCU |
| Board/revisión | PCB exacto no determinado | No determinado | ID C2_CDAN según propietario; no prueba igualdad de PCB |
| Pantalla | 1024×600 comprobada | No determinada por la fuente consultada | No determinada |
| RAM/ROM | Aproximadamente 2 GiB / clase comercial 32 GB | No determinado | 2+64 GB declarados por propietario: almacenamiento distinto |
| Audio | Integración OEM confirmada; chip físico no identificado de forma concluyente | No determinado | TM2313 según propietario |
| Paquete/versión Jancar | com.android.launcher3, 2020 / 2.0.AllInOne.20240717-152709 | No obtenido | No obtenido |
| Firma APK Jancar | Huella extraída y guardada | No obtenida | No obtenida |
| Compatibilidad con esta radio | Referencia propia | No demostrada | No demostrada |

**1.1.62R0:** el informe MTEB25060089-R1, emitido el 10 de junio de 2025 para A3195 y modelos asociados, registra `JCAC10003-OC2-V1.1.62R0-250423_0757-AC-C0` y el identificador MCU/hardware coincidente. Es evidencia primaria de existencia, no una autorización de actualización ni una comparación de APK. [Informe de laboratorio](https://device.report/m/a9a2b5ec2f4546701b54f5a0a8deee9c37dcb0756c17a1ff8f08a7ad7cdb964b.pdf).

**1.1.80R6:** un propietario publica `JCAC10003-OC2-V1.1.80R6-251118_0756-AC-C0`, AC8227L, MCU coincidente, 2+64 GB y TM2313. También refiere un problema de mezcla/volumen de indicaciones CarPlay, lo que impide inferir que una versión posterior mejore todo el audio. No se verificaron esos datos sobre su hardware. [Testimonio](https://www.clubmitsubishiasx.com/threads/android-multimedia-para-mitsubishi-y-mas.10088/page-31).

Otro usuario declara haber recibido la 1.1.80R6 del vendedor, pero no es un boletín oficial de compatibilidad para nuestra unidad. No se siguieron sus enlaces de descarga ni sus procedimientos CANBUS. [Referencia de vendedor relatada por usuario](https://forum.hardware.fr/hfr/gsmgpspda/android/autoradio-android-probleme-sujet_35331_1.htm).

No se descargó ningún firmware, AutoUpdate o APK posterior para compararlo. No hay datos suficientes para afirmar qué versión de launcher trae cada firmware de 2025.

## POSIBILIDAD DE ACTUALIZAR SOLO JANCAR

**Existe una vía comunitaria de distribución de paquetes exclusivos IVI Launcher, pero no un candidato verificado para instalar aquí.** El índice comunitario menciona archivos “200 Theme” de octubre de 2023 y “257 Theme” de mayo de 2024, además de variantes AutoUpdate. No se descargaron ni verificaron. [Referencia indexada](https://4pda.to/forum/index.php?showtopic=1033789&st=11400).

Nuestra copia ya contiene recursos numerados hasta 266 y fecha julio de 2024. Un paquete llamado “257 Theme” no constituye una mejora demostrada y podría ser anterior. La numeración de temas tampoco es versionCode ni prueba calidad.

Para considerar un APK aislado harían falta, como mínimo: procedencia del fabricante, paquete y firma compatibles con la UID compartida, minSdk/ABI adecuados, versionCode, dependencias IVI SDK/servicios, identificación de placa/pantalla/audio y procedimiento de recuperación sin tocar MCU. Si viene en AutoUpdate, hay que demostrar además que no incluye otros módulos ni scripts. **Hoy no se dispone de esa comprobación; no se recomienda instalar ninguno.**

## RIESGO DE ACTUALIZAR FIRMWARE COMPLETO

Es mayor que elegir un tema instalado. Una coincidencia de AC8227L, JCAC10003 o MCU no acredita panel, revisión PCB, RAM/ROM, controlador táctil, chip de audio o rutas del vehículo. Un paquete de otra variante puede alterar funciones que ahora funcionan. Las cadenas Android 12/15 anunciadas tampoco prueban una base Android real más moderna.

Los respaldos hechos por ADB no incluyen todas las configuraciones restringidas ni particiones/preloader/MCU. No permitirían prometer recuperación completa tras un firmware incompatible. No hay motivo para asumir ese riesgo únicamente para modernizar el HOME, cuando el APK actual ya contiene un catálogo amplio.

## RECOMENDACIÓN

**Priorizar los temas ya incluidos y conservar el APK/firmware actuales.** La primera acción segura de una fase futura sería localizar el selector nativo y revisar sus previews, sin importar archivos. El código demuestra que el selector existe, pero no se ha identificado un gesto seguro y exacto para este skin; no se proponen pulsaciones a ciegas.

### Procedimiento reversible más prudente para probar UN tema

Solo después de una autorización futura para esa prueba:

1. Comprobar identidad ADB, Jancar HOME y acceso explícito de recuperación. Guardar otra copia actual de ivi-launcher.json y su hash; tomar una referencia visual del escritorio. Usar la copia de /jancar, no la pública antigua.
2. Encontrar mediante la interfaz normal el selector de temas. Si no es accesible, no forzar una actividad técnica ni cambiar archivos por ADB. La app solo declara la actividad principal, no una actividad temática exportada independiente acreditada.
3. Previsualizar **un solo candidato horizontal**, por ejemplo 168, únicamente si el selector lo ofrece y la preview encaja en 1024×600. 168 está incluido y tiene referencias comunitarias de personalización, pero no se lo certifica aún como el mejor o completamente compatible. No probar 161, 188 o 196 como primera opción: el código contiene una ruta checkUpdateCanbus específica para esas familias.
4. Aplicarlo únicamente desde la UI normal si permite volver al anterior sin reinicio/importación. Conservar radioPackageName y todas las configuraciones de hardware. Tener presente que setFixThemeApp puede asociar otro AppLand automáticamente: registrar todo el JSON antes/después, no suponer que solo cambia Land.
5. Revisar legibilidad y accesos visuales. No tocar calibración, cámara, MCU/CAN, audio físico o controles del volante. Volver al tema previo 93 y al catálogo previo 46 por la misma interfaz y comprobar el estado; TransFormer previo=14, IndexBk previo=0.
6. Si el selector exige importación completa, reinicio o cambio de parámetros ajenos al tema, **detener la prueba**. No se considera una reversión validada el simple hecho de poder volver a abrir Jancar por ADB: eso recupera la actividad, no sus valores.

No hay todavía una ruta de modificación y reversión completa comprobada para un tema oculto concreto. Importar iviconfig.zip completo no es el método preferido: puede incluir configuraciones de vehículo y algunas referencias comunitarias describen un reinicio tras importarlo. Se mantiene fuera de esta fase.

## Entregables asociados

- `JANCAR_INDICE_TEMAS.html`: índice visual de metadatos, sin previews descifrados.
- `JANCAR_RESPALDO_20261023/INDICE_TEMAS.csv`: una fila por cada uno de los 399 IDs de familia.
- `RECURSOS_APK.csv`: nombres y tamaños de las entradas del APK.
- `MANIFIESTO_RESPALDO.json` y `VERIFICACION_COPIAS.json`: alcance y comprobación de copias.
- `INVENTARIO_APK_Y_TEMAS.json`: miembros de los contenedores, indicadores de cifrado, familias y certificado.

Los archivos de respaldo contienen configuración real del equipo. Se conservan localmente para análisis y recuperación; no se publicaron en servicios externos.
