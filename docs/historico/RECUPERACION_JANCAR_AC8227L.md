> Informe histórico saneado. Su estado corresponde a su fecha; consultar ESTADO_ACTUAL.md para la situación vigente. Algunos enlaces a binarios/evidencias originales son referencias al archivo local privado y no se distribuyen.

# Recuperación independiente de Jancar — AC8227L

Fecha: 23 de octubre de 2026, America/Asuncion.

## Resultado

**No quedó validada una restauración de Land=93 / AppLand=46 por ADB shell que funcione con Jancar inutilizable y respete las restricciones actuales. No podemos recomendar probar HOME ocultos.**

Se confirmó el origen JSON, sus permisos y la ausencia de una vía de escritura directa para shell. Se probó run-as, se investigaron proveedores y entradas del launcher y se realizó una prueba temporal aislada. No se cambiaron temas, preferencias reales, HOME, permisos ni SELinux; no se reinició ninguna interfaz o proceso.

La configuración sigue en **93/46**, Jancar continúa como HOME y conserva el PID **1197**. Los hashes de las tres configuraciones principales no cambiaron. Hay una nueva copia del JSON sano en `RECUPERACION_JANCAR_EVIDENCIA/ivi-launcher_SANO_93_46.json`.

## 1. Origen real de Land y AppLand

La ruta de lectura/escritura trazada en el APK instalado es:

```text
App_Launcher.mJsonPath
  → jancar/config/ivi-launcher.json
  → /jancar/config/ivi-launcher.json en esta unidad
  → ReadPreference: FileInputStream → JSONObject → Config → índices en memoria
  → setFixThemeApp: normalización de la pareja HOME/catálogo
  → savePreference: JSONObject → FileOutputStream → fsync
```

`readlink -f` confirmó `/jancar/config/ivi-launcher.json`, sin una redirección por enlace simbólico en esa ruta. El archivo contiene Land=93 y AppLand=46.

La alternativa /sdcard/config/ivi-launcher.json existe en el código cuando no se utiliza la ruta principal. **No es una vía de override acreditada mientras existe /jancar/config.** La copia pública anterior contiene otros valores; no debe usarse para recuperar esta configuración.

### Mecanismos de almacenamiento diferenciados

| Mecanismo | Evidencia | Papel acreditado |
|---|---|---|
| JSON en /jancar/config | Lectura y escritura en ReadPreference/savePreference; valores actuales consultados | Origen persistente de Land/AppLand en la ruta analizada |
| Campos estáticos y Config en memoria | iIndexTheme_Land e iIndexTheme_Land_App | Estado de ejecución, sujeto a normalización |
| Settings.Global | Launcher_ThemeLand=93 y Launcher_ThemePort=6 | Publicación del estado por SetGlobalTheme; no se acreditó como entrada de restauración |
| Settings.System / Secure | Sin coincidencias en la consulta limitada a claves de tema | No se identificó un origen alternativo allí |
| SharedPreferences privadas | No son la ruta de lectura/escritura del tema identificada; directorios privados no accesibles | No se afirma que no existan otras preferencias; no son una recuperación demostrada |
| SQLite OEM | Proveedor SettingsProvider y settings.db identificados | No se encontraron las cuatro claves de tema consultadas ni vínculo de restauración del JSON |
| Properties | No se identificó una property de entrada que restaure ambos valores | customer_id controla variantes, no reemplaza el JSON sano |

El método SDK JsonLauncher.getLandThemeId también lee un JSON y la clave Land; no aporta una operación de restauración de AppLand.

### Metadatos comprobados

| Ruta | Propietario:grupo | Modo | SELinux context |
|---|---|---|---|
| /jancar | system:system | 777, drwxrwxrwx | u:object_r:jancar_file:s0 |
| /jancar/config | root:system | 775, drwxrwxr-x | u:object_r:jancar_file:s0 |
| /jancar/config/ivi-launcher.json | root:system | 664, -rw-rw-r-- | u:object_r:jancar_file:s0 |
| /data/user/0/com.android.launcher3 | system:system | 700 | u:object_r:system_app_data_file:s0 |
| /data/user_de/0/com.android.launcher3 | system:system | 700 | u:object_r:system_app_data_file:s0 |

El JSON tiene 2.629 bytes. Su hash SHA-256 es:

```text
68786fff7c4d7808c2e002d484b300d309f08034155c83fb3ad95058bdcbf4ba
```

Partición y montaje:

```text
/dev/block/platform/soc/11230000.mmc/by-name/jancar
mount point: /jancar
filesystem: ext4
options: rw,seclabel,nosuid,nodev,noatime,discard,noauto_da_alloc,data=ordered
```

La partición está montada rw. Esto **no concede escritura al usuario shell** sobre todos sus archivos.

SELinux devolvió **Permissive**. No se cambió su modo. El bloqueo de escritura por propietario/grupo sigue siendo suficiente aunque SELinux no esté imponiendo denegaciones.

## 2. Capacidad efectiva de ADB shell

Identidad consultada: UID/GID 2000, usuario shell, contexto u:r:shell:s0. No pertenece al grupo system.

| Operación sobre la configuración real | Resultado | Tipo de comprobación |
|---|---|---|
| Leer ivi-launcher.json | Sí | cat y copia ADB pull |
| Escribir dentro del archivo | No para shell actual | test -w devolvió 1; permisos 664 root:system |
| Crear un archivo en /jancar/config | No según permisos actuales | Directorio sin escritura para shell; no se intentó crear allí |
| Renombrar el JSON dentro de /jancar/config | No según permisos actuales | Requiere escritura/búsqueda en el directorio padre; falta escritura |
| Reemplazar el JSON en /jancar/config | No según permisos actuales | Misma restricción del directorio y/o del archivo según el mecanismo |
| Leer/buscar en /jancar/config | Sí | test -r y test -x devolvieron 0 |
| Escribir en /data/local/tmp | Sí | Prueba aislada real, descrita abajo |

Las operaciones de renombrar, reemplazar y crear **no se ensayaron sobre el directorio de configuración**: la conclusión procede de sus permisos y del resultado test -w, tal como se solicitó.

La permisividad del ancestro /jancar no convierte al archivo en escribible. Tampoco se trató como una vía segura mover o sustituir el directorio config completo: afectaría la ruta compartida de numerosas configuraciones OEM y podría cambiar permisos/propietarios o funciones del vehículo. No se hizo ni se recomienda ese procedimiento como recuperación de dos campos.

`lsattr` no está disponible; no se afirma haber descartado atributos extendidos de inode por esa herramienta. Esta limitación no cambia el bloqueo de escritura ya identificado.

## 3. Alternativas investigadas

### run-as y debuggable

Consulta ejecutada, sin lanzar código del launcher ni escribir archivos:

```text
adb -s <SERIAL_AUTORADIO_CONFIRMADO> shell run-as com.android.launcher3 id
```

Resultado real, código 1:

```text
run-as: package not an application: com.android.launcher3
```

El paquete usa sharedUserId android.uid.system, UID 1000. Sus flags son SYSTEM, HAS_CODE, PERSISTENT, ALLOW_CLEAR_USER_DATA y ALLOW_BACKUP; **DEBUGGABLE no está presente**. El manifest tampoco declara debuggable=true.

El sistema declara ro.debuggable=1 y ro.build.type=userdebug. Eso no convierte a Jancar en una app debuggable ni prueba que run-as pueda adoptar su UID. Se conserva el error exacto observado, sin atribuirlo únicamente a una de esas condiciones. No se ejecutó adb root ni se comprobó una elevación.

### ContentProviders

- **Launcher com.android.launcher3:** manifest sin providers propios; tampoco declara servicios ni receptores estáticos propios de recuperación.
- **com.jancar.settings:** sí declara SettingsProvider exportado, autoridad `com.jancar.settings.provider`, con rutas settings y settings/#. Su código gestiona una tabla SQLite settings con columnas _id, name y value, en una base llamada settings.db.
- Se ejecutó únicamente una consulta acotada de name/value para Land, AppLand, Launcher_ThemeLand y Launcher_ThemePort. Resultado: **No result found.** No se insertaron ni actualizaron filas y no se volcó la base completa.
- En los métodos de ese provider inspeccionados no se identificó escritura del JSON del launcher ni una operación de reset de layout. Que un provider sea exportado no basta para convertirlo en una recuperación de Land/AppLand.
- El provider exportado de com.jancar.services es un ScanProvider relacionado con el escáner multimedia; no se identificó un contrato de preferencias temáticas.

El APK de ivi-services se copió a la PC para análisis estático, sin modificar el instalado. Se analizaron manifiestos y rutas pertinentes del launcher, ajustes OEM y servicios; no se invocaron sus servicios ni interfaces Binder.

### Settings Provider de Android

Consultas limitadas a claves temáticas:

```text
Global: Launcher_ThemeLand=93
Global: Launcher_ThemePort=6
System/Secure: sin coincidencias del filtro
```

En el launcher, SetGlobalTheme publica esos dos enteros después de reconstruir el tema. ReadPreference obtiene la pareja desde el JSON. **No se acreditó una ruta que lea una escritura externa en Settings.Global y restaure Land/AppLand.** Tampoco apareció una clave AppLand equivalente en la consulta. Por eso no se propone `settings put` como recuperación.

### Comandos internos, intents y reset de layout

- cmd -l no mostró un comando específico de Jancar/IVI para restaurar temas. El servicio Android launcherapps no equivale a ese comando.
- La búsqueda acotada de nombres jancar/ivi/launcher/theme/layout en /system/bin y /system/xbin no encontró una utilidad correspondiente. Esto no es una inspección exhaustiva de todos los binarios del firmware.
- La actividad conocida es com.android.launcher3/com.jancar.launcher.act.ActLauncher. onNewIntent maneja MAIN, onHomeKey y ShowApp; no se encontró un extra que aplique una pareja Land/AppLand.
- Los receptores dinámicos inspeccionados manejan hora, Bluetooth, paquetes, HiCar y teclas OEM; no aportaron una operación temática de recuperación.
- No se identificó un reset de layout independiente, exportado y limitado a estos dos valores. Los resets de fábrica, importaciones generales, cambios de ventanas OEM y AutoUpdate no se consideran equivalentes y no se ejecutaron.

## 4. Prueba temporal no destructiva

Directorio elegido: **/data/local/tmp**, propietario shell:shell, modo 771, contexto u:object_r:shell_data_file:s0. Está separado de las rutas de configuración Jancar.

Se creó un único archivo exclusivo mediante mktemp, con prefijo codex_jancar_recovery_ y sufijo aleatorio. Se escribió un texto fijo de 34 bytes, se leyó y comparó su contenido, se consultó su metadata, se eliminó únicamente ese archivo y se comprobó que ya no existía. Una salida de limpieza protegía el archivo en caso de error.

Resultado:

```text
TEMP_READ_WRITE_OK
archivo: shell:shell, modo 600, contexto shell_data_file
TEMP_REMOVED_CONFIRMED
```

**Esta prueba solo acredita escritura temporal. No acredita escritura del JSON ni restauración del tema.** No se crearon archivos de prueba dentro de /jancar/config ni se intentó sobrescribir una preferencia real.

## 5. ¿LAND/APPLAND PUEDEN RESTAURARSE POR ADB?

**Lectura y respaldo: sí. Restauración independiente con el shell actual: no validada y bloqueada para la escritura directa.** No se ha encontrado otra API OEM adecuada que resuelva ese bloqueo.

Una copia en la PC es necesaria, pero no suficiente. Para cumplir el objetivo falta una operación autorizada que escriba la configuración correcta aunque Jancar no funcione, y una recarga/verificación probadas bajo ese supuesto. No se simuló un crash loop ni se estropeó deliberadamente el HOME.

## 6. ¿REQUIERE ROOT?

No puede afirmarse que root sea la única solución teórica: una herramienta OEM documentada con permisos suficientes también podría restaurar el JSON. **En la vía directa, el shell actual carece del acceso de escritura necesario; haría falta un contexto legítimo con esos permisos, como system/root, o una API autorizada equivalente.** Ninguna de esas vías quedó disponible y validada aquí.

Root continúa fuera del alcance autorizado. No se ejecutaron adb root, su, cambios de UID, chmod/chown, cambios de SELinux, remount ni herramientas de actualización. No se infiere disponibilidad de root solo por tratarse de un build userdebug.

## 7. ¿JANCAR PUEDE RELANZARSE SI FALLA EL HOME?

**Se puede solicitar su apertura explícita por ADB. No se puede garantizar que dibuje correctamente si vuelve a leer una configuración problemática.** El componente sigue disponible según resolve-activity. La apertura explícita ya fue comprobada en el proyecto con el estado sano; no se repitió en esta investigación porque no es una consulta y no había un fallo real.

Comando documentado, **no ejecutado ahora**:

```text
adb -s <SERIAL_AUTORADIO_CONFIRMADO> shell am start -n com.android.launcher3/com.jancar.launcher.act.ActLauncher
```

Si la actividad ya existe, Android puede reutilizarla y entregar un intent; este comando no implica reiniciar el proceso ni releer el archivo. No restaura los valores por sí mismo y no debe repetirse en bucle ante un crash.

## 8. PROCEDIMIENTO EXACTO DE RECUPERACIÓN

**No existe todavía una secuencia completa validada que pueda entregarse como recuperación de 93/46 bajo las restricciones actuales.** Se detallan los pasos acreditados y el punto donde hay que detenerse, sin inventar un comando de escritura funcional.

1. **Identificar exclusivamente la autoradio.** Ejecutar adb devices -l, exigir estado device y modelo 8227L_demo, y confirmar hardware ac8227l antes de usar su serial. No reutilizar el de otra unidad.
2. **Preservar el estado observado.** Hacer adb pull del JSON a un archivo distinto del respaldo sano y consultar su SHA-256. No sobrescribir en la PC la única copia de 93/46 con una copia posiblemente averiada.
3. **Comprobar la copia sana.** Existe una copia completa de 2.629 bytes, con Land=93 y AppLand=46 y SHA-256 indicado arriba. Conservar el resto de sus campos; un JSON que contenga solamente dos claves no es el respaldo completo.
4. **Restaurar esos valores: punto no resuelto.** No ejecutar push/cp/mv sobre el destino, cambios de permisos o importaciones. El shell no tiene escritura y no se validó una alternativa OEM. Detener aquí una recuperación que requiera cambiar el archivo.
5. **Recargar la interfaz: pendiente de una vía de restauración real.** La selección nativa usa switchTheme y reconstruye las vistas dentro del proceso; no hay un comando externo acreditado para invocar solo esa recarga con un JSON restaurado. No se propone forzar detención del proceso persistente como sustituto no probado.
6. **Apertura y comprobación futuras.** Solo tras una restauración efectiva, solicitar ActLauncher por el componente conocido y comprobar JSON 93/46, HOME predeterminado, actividad, estabilidad del proceso y pantalla real. Un código de salida 0 no basta para declarar recuperación.

Plantillas de consultas y respaldo, usando el serial confirmado:

```text
adb devices -l
adb -s <SERIAL_AUTORADIO_CONFIRMADO> shell getprop ro.hardware
adb -s <SERIAL_AUTORADIO_CONFIRMADO> shell cat /jancar/config/ivi-launcher.json
adb -s <SERIAL_AUTORADIO_CONFIRMADO> shell sha256sum /jancar/config/ivi-launcher.json
adb -s <SERIAL_AUTORADIO_CONFIRMADO> pull /jancar/config/ivi-launcher.json <ARCHIVO_PC_NUEVO_PARA_ESTADO_OBSERVADO>
adb -s <SERIAL_AUTORADIO_CONFIRMADO> shell cmd package resolve-activity --brief -a android.intent.action.MAIN -c android.intent.category.HOME
adb -s <SERIAL_AUTORADIO_CONFIRMADO> shell pidof com.android.launcher3
```

Los marcadores deben sustituirse; no se presentan como una restauración ejecutable del archivo.

## 9. Escenarios de fallo

| Escenario | Comando o procedimiento acreditado | ¿Restaura 93/46 independientemente? |
|---|---|---|
| A. Jancar abre, pero HOME está roto | Consultar JSON; apertura explícita de ActLauncher solo si hace falta mostrarlo | No. Si la causa es el tema guardado, falta escritura independiente |
| B. Crash loop | Consultas y respaldo por ADB si adbd responde; no lanzar repetidamente el componente | No hay comando validado para corregir la pareja en ese estado |
| C. Selector no abre | Misma apertura explícita puede mostrar Jancar; no invoca el selector ni deshace preferencias | No |
| D. HOME negro | Consultar actividad/proceso y JSON; apertura explícita puede traerlo al frente si el problema era de navegación | No si el negro lo causa el layout/configuración |
| E. Jancar dejó de ser HOME | Se conoce el componente y el comando de paquete para restablecerlo como predeterminado | Solo recupera la asociación HOME; no corrige un JSON alterado |

Para **E**, comando de recuperación de la asociación documentado y **no ejecutado ahora**:

```text
adb -s <SERIAL_AUTORADIO_CONFIRMADO> shell cmd package set-home-activity --user 0 com.android.launcher3/com.jancar.launcher.act.ActLauncher
adb -s <SERIAL_AUTORADIO_CONFIRMADO> shell am start -n com.android.launcher3/com.jancar.launcher.act.ActLauncher
adb -s <SERIAL_AUTORADIO_CONFIRMADO> shell cmd package resolve-activity --brief -a android.intent.action.MAIN -c android.intent.category.HOME
```

El restablecimiento de HOME ya se usó en una fase anterior del proyecto al probar KISS. No se indujo ni probó nuevamente ese fallo. En esta sesión Jancar ya era HOME y no había que ejecutar el cambio.

No existe un comando distinto comprobado para cada uno de A–D que arregle el archivo sin permiso. Presentar am start como reparación temática para esos cuatro casos daría una falsa garantía.

## 10. NIVEL DE RIESGO

- Investigación y respaldo realizados: bajo impacto; consultas, copias a PC y un archivo temporal aislado, ya eliminado.
- Reapertura explícita de Jancar: operación limitada de UI, pero no reparación del tema y sin garantía ante configuración averiada.
- Restablecer la asociación HOME: cambio reversible conocido, útil únicamente para E y no ejecutado en esta sesión.
- Aplicar HOME ocultos ahora: **riesgo no aceptable para este plan**, porque no hay recuperación independiente validada. No implica que los temas sean necesariamente defectuosos.

## 11. ¿YA PODEMOS PROBAR UN HOME OCULTO?

**No.**

| Criterio | Estado |
|---|---|
| Copia sana previa disponible y verificada | Sí |
| Escritura/restauración independiente del selector | No |
| Solicitar apertura explícita de Jancar por ADB | Sí, componente conocido; no garantiza éxito con un layout averiado |
| Comprobar retorno a 93/46 tras un fallo | No validado en ese escenario; solamente se confirmó que el estado actual sigue sano |

## Evidencia y cierre

Carpeta `RECUPERACION_JANCAR_EVIDENCIA/`: copia nueva del JSON sano, consultas/permisos/contextos/montaje, salida exacta de run-as, consulta limitada del provider, prueba temporal, manifiestos/rutas pertinentes y comprobaciones finales.

La única escritura explícita en Android durante esta investigación fue el archivo temporal de prueba en /data/local/tmp, eliminado y verificado. **No se cambiaron HOME, Land, AppLand, configuraciones OEM ni servicios del vehículo.** Los hashes finales de ivi-launcher.json, ivi-customer.ini e ivi-settings.ini coinciden con los iniciales.
