> Informe histórico saneado. Su estado corresponde a su fecha; consultar ESTADO_ACTUAL.md para la situación vigente. Algunos enlaces a binarios/evidencias originales son referencias al archivo local privado y no se distribuyen.

# Drive Home AC8227L v1.0 — validación

Fecha: 23 de octubre de 2026, America/Asuncion.

## Resultado y autorización pendiente

**APK debug compilado, firmado y verificado. Compilación y Android Lint aprobados con las salvedades siguientes. La interfaz pasó pruebas locales de navegador. Drive Home NO se instaló ni ejecutó en la autoradio.**

Está preparado para una primera prueba experimental como aplicación normal, previa autorización expresa. No se declara éxito funcional completo en Android: faltan el puente Java/WebView real, persistencia tras cerrar el proceso, inventario real de apps, aperturas OEM desde el UID propio, audio, retorno, RAM y estabilidad.

No se cambió HOME, autoarranque, Jancar, KISS, firmware, MCU, CANBUS ni archivos OEM. La comprobación previa a presentar el APK encontró un solo dispositivo ADB, estado device, modelo 8227L_demo y hardware ac8227l. Jancar sigue como HOME, PID 1197, Land=93 y AppLand=46; los tres hashes de configuración principales siguen iguales. El paquete Drive Home aún no está instalado.

## APK entregado

| Campo | Valor |
|---|---|
| Archivo | DriveHome_AC8227L_v1.0_debug.apk |
| Tamaño | 33.453 bytes |
| SHA-256 | e854e6fd11748d473fa45275d121bd6fd5b819f0d015a3a22a7894dee06517ee |
| Paquete | com.ac8227l.drivehome |
| Actividad | com.ac8227l.drivehome/.MainActivity |
| versionName / versionCode | 1.0.0 / 2 |
| minSdk / targetSdk | 27 / 27 |
| compileSdk / Build Tools | 34 / 34.0.0 |
| Firma | Depuración local, RSA 2048; apksigner verifica esquema v2 |
| Permisos solicitados | Ninguno, tampoco INTERNET, almacenamiento, contactos o llamadas |
| Componentes | Una actividad MAIN + LAUNCHER; sin categoría HOME, services, providers ni receivers |
| Arquitectura | Java/DEX y recursos; no incluye lib/ ni exige ARM64 |
| Pantalla | Landscape; pruebas PC a 1024×600 |
| Instalación en la radio | No realizada |

Certificado de depuración SHA-256:

```text
cbbb8d675628c975d3f775a897e4548761b6864b326f28f046e971c07c80d080
```

La firma es local de pruebas, no del fabricante. Conservar la clave debug local para futuras actualizaciones del mismo paquete con continuidad de datos. La clave privada no está incluida en los ZIP de entrega.

## Fuente y compilación Windows

Se encontró AC8227L_DriveHome_v1.0_Para_Codex.zip en Descargas, se extrajo en carpeta exclusiva comprobando que sus rutas no escaparan del destino y se leyeron README y todos los documentos de docs/.

Herramientas portables en la carpeta de trabajo, sin reemplazar Java del sistema ni instalar Android Studio:

- Microsoft OpenJDK 17.0.17+10, ZIP oficial y SHA-256 publicado.
- Gradle 8.4, distribución oficial y SHA-256 publicado.
- Android SDK Platform 34 y Build Tools 34.0.0, del repositorio XML oficial de Google, contrastados con los hashes publicados.
- Android Gradle Plugin 8.1.4, obtenido por los repositorios definidos en Gradle.

Se respetó el requisito JDK 17 de AGP 8.1. [Documentación oficial](https://developer.android.com/build/releases/agp-8-1-0-release-notes).

Construcción realizada con JAVA_HOME, GRADLE_USER_HOME y ANDROID_USER_HOME acotados a esta tarea:

```text
gradle-8.4/bin/gradle.bat -p <PROYECTO>/android-project assembleDebug lintDebug --console=plain
```

Resultado final: **BUILD SUCCESSFUL**, 36 tareas, 6 ejecutadas y 30 actualizadas. La última regeneración tardó 2 min 19 s en esta PC. El APK inspeccionado coincide byte a byte con los tres assets finales del proyecto.

El ZIP de fuentes corregidas excluye build/, cachés y local.properties de esta máquina. Requiere JDK 17, Gradle 8.4 y SDK 34; crear local.properties con la ruta local del SDK. No incluye Gradle wrapper ni las herramientas completas.

## Errores corregidos y Lint

- JavaVersion.VERSION_8 del ZIP original no existe: se corrigió a VERSION_1_8, manteniendo Java 8 y todas las funciones.
- El validador Python original dependía de la codificación de Windows; se cambió a UTF-8 explícito.
- Se vinculó el nombre a strings.xml y se añadió un icono vectorial compatible con API 27.
- Se especificó Locale al ordenar etiquetas.
- Se corrigió el desbordamiento horizontal de la cuadrícula de Administración.
- Se conservaron minSdk y targetSdk 27 para distribución privada en esta unidad. La regla **ExpiredTargetSdkVersion** se desactivó específicamente porque comprueba política de publicación Google Play. No se desactivó Lint globalmente ni se afirma cumplimiento de Play Store.
- Lint final: **0 errores, 1 advertencia: SetJavaScriptEnabled**. JavaScript es necesario para la UI; se revisó el aislamiento WebView/bridge y la advertencia se mantiene visible en la evidencia.
- El compilador señala APIs deprecadas disponibles en API 27. Gradle avisa de incompatibilidad futura con Gradle 9: conservar la versión 8.4 validada.

No se eliminaron CarPlay, Dashboard, Apps, búsqueda, administración, vínculos configurables ni persistencia.

## Auditoría Java / WebView / HTML / CSS / JavaScript

- Entrada fija y archivos externos limitados a index.html, styles.css y app.js de assets; los SVG se generan localmente.
- Cargas de red, acceso general a archivos, content:// y acceso universal desde file:// deshabilitados. Enlaces y ventanas nuevas bloqueados.
- shouldInterceptRequest admite únicamente los tres archivos empaquetados; el bridge no se entrega a páginas remotas.
- Los assets siguen siendo accesibles con setAllowFileAccess(false), según la API oficial. [WebSettings](https://developer.android.com/reference/android/webkit/WebSettings#setAllowFileAccess(boolean)).
- Claves de accesos limitadas, mensajes de evaluateJavascript escapados con JSONObject.quote y etiquetas de apps escapadas antes de insertarlas en HTML.
- Antes de startActivity se comprueba que ActivityInfo esté habilitada/exportada y que cualquier permiso de entrada esté concedido al paquete propio. Los errores no modifican las apps destino.
- Configuración privada: SharedPreferences drivehome, clave launcher_config_v1. No escribe /jancar ni preferencias OEM.
- La lista Apps consulta aplicaciones con entrada de inicio; no lee contactos, llamadas ni archivos personales.
- El WebView y su bridge se liberan al destruir la actividad.
- No hay comandos root/ADB/shell en la app, cambios de HOME, ajustes globales, receptores de arranque ni APIs para MCU/CANBUS/cámara/controles del vehículo.

### Compatibilidad con la unidad

Consulta real de solo lectura: **com.android.webview 61.0.3163.98**, pantalla 1024×600 y densidad física 160. Se conserva la evaluación previa de Android probable 8.1/API 27, sin usar el texto comercial Android 12 como prueba.

Adaptaciones para ese motor antiguo:

- grid-gap para CSS Grid y alternativa por márgenes para gap de Flexbox.
- top/right/bottom/left en lugar de inset.
- Colores rgba en lugar de depender de hexadecimal alfa de cuatro/ocho cifras.
- Alineación explícita y peso tipográfico compatible.
- Texto de botones envuelto en elementos para conservar la separación con iconos en el fallback Flexbox.
- Gesto largo con alternativa touch/mouse si no hay PointerEvent; se mantienen cinco toques y Enter.

**No se ejecutó el APK en WebView 61 real ni en un emulador API 27.** No había un emulador configurado. Las correcciones y simulaciones de compatibilidad no sustituyen esa prueba.

El manifiesto empaquetado confirma minSdk 27 y Lint no detectó APIs superiores sin protección. Al no contener bibliotecas nativas ni filtros ABI, el APK no exige ARM64 y es compatible por formato con un runtime ARMv7 de 32 bits/API 27. Esto no mide rendimiento ni garantiza estabilidad en el firmware OEM.

## Integración OEM desde una app normal

Se consultó JANCAR_LIVE_MAPPING_AC8227L.md y se revisaron los manifiestos de copias de los APK de la unidad, obtenidas mediante lecturas ADB.

| Función | Componente preparado por defecto | Evidencia | Apertura real desde Drive Home |
|---|---|---|---|
| FM | com.jancar.radio/.activity.RadioMainActivity | Habilitada/exportada, sin permiso de entrada | Pendiente |
| Música local | com.jancar.music/.activity.MainActivity | Igual; se evita BTMusicActivity | Pendiente |
| Bluetooth | com.jancar.bluetooth/.ui.MainActivity | Habilitada/exportada, sin permiso de entrada | Pendiente |
| Navegación | com.google.android.apps.maps/com.google.android.maps.MapsActivity | Exportada explícitamente, sin permiso de entrada | Pendiente |
| Android Settings | com.android.settings/.Settings | Entrada/alias existente, exportada por filtros, sin permiso de entrada | Pendiente |
| Jancar | com.android.launcher3/com.jancar.launcher.act.ActLauncher | Actividad existente, exportada por filtros, sin permiso de entrada | Pendiente |

En las entradas sin exported explícito se comprobó la presencia de intent filters, conforme a la plataforma API 27. No hay permiso de entrada heredado de application en las entradas verificadas.

**Esto respalda el intento desde un UID ordinario, no solo desde shell.** Sin embargo, faltan los startActivity desde el UID real de Drive Home y sus resultados funcionales. Puede haber verificaciones internas OEM o comportamientos de tareas que solo la prueba física resolverá. No se sustituyó esa prueba por aperturas ADB.

Los seis destinos se preparan por defecto en Java y siguen siendo editables en Administración. YouTube queda sin asignar hasta que se elija una app; no se inventó un componente.

La barra multimedia abre la app original, no implementa controles MediaSession. El mapa es ilustrativo y abre navegación: no muestra rutas reales. No se inventan velocidad, kilometraje, estado BT ni telemetría. Jancar y los servicios OEM deben permanecer instalados y activos.

## Pruebas locales y límites

Motor de PC: **Chrome 156.0.8078.47**, viewport 1024×600. Se probaron los mismos assets del APK. Las capturas pertenecen a la PC y algunos datos/apps son simulados.

| Función | Resultado local | Pendiente Android |
|---|---|---|
| CarPlay y Dashboard | Ambos diseños se dibujan, accesos visibles | WebView 61 real, escala y rendimiento |
| Cambio de estilo | Aprobado | Repetir físicamente |
| Persistencia | Estilo y destino sobreviven recarga; almacenamiento simulado del bridge probado | SharedPreferences tras cerrar/reabrir proceso |
| Apps y búsqueda | Lista simulada, filtro y selección correctos | Inventario PackageManager real |
| Administración | Gesto largo Pointer, alternativa sin PointerEvent, cinco toques y Enter | Gesto táctil real |
| Guardar | Visible y funcional en 1024×600 | Efecto del teclado Android |
| Salir de overlays | Aprobado | Botón HOME físico |
| Abrir Jancar / Cerrar | Invoca las claves correctas del puente simulado | startActivity y finish reales |
| Enlaces OEM | Se verificaron las seis claves y jancar enviadas al puente | Interfaces, audio y retorno |
| Etiquetas de apps | HTML de prueba escapado, sin inyectar elementos | Inventario real |
| Fallback Flexbox | Probado desactivando gap de contenedores flex en navegador moderno | No equivale a ejecutar Chromium 61 |
| Fallos JavaScript | Cero excepciones capturadas | No acredita ausencia de crash Java/WebView |
| RAM y continuidad OEM | Sin medición desde Drive Home | Prueba física |

Capturas nuevas en DRIVEHOME_CAPTURAS_PC: CarPlay, Dashboard, Administración, Apps, alternativa de Administración, puente simulado y Dashboard con fallback Flexbox. Todas son PNG 1024×600. GALERIA.html permite compararlas; DRIVEHOME_PREVIEW_PC/index.html permite interactuar con la preview sin conexión a la radio.

Las capturas originales del ZIP se conservan en las fuentes como antecedentes y no se presentan como pruebas nuevas.

## Plan de prueba física — no ejecutado

Solo tras autorización para instalar este APK:

1. Confirmar vehículo estacionado, alimentación estable, serial exacto y estado device para 8227L_demo/ac8227l. Registrar Jancar HOME, PID y 93/46.
2. Comprobar hash del APK y ausencia de una instalación previa inesperada. Instalar una sola aplicación de usuario, sin HOME ni autoarranque.
3. **Abrirla manualmente desde Aplicaciones de Jancar.** Probar ambos estilos, cambio, Apps, administración y persistencia propia.
4. Abrir FM, Bluetooth y Música mediante los destinos preparados. Verificar interfaz/audio/retorno con el usuario, sin nuevos emparejamientos, llamadas, cambios de volumen, ajustes ni archivos USB. Navegación solo pantalla inicial; Settings sin cambiar opciones.
5. Consultar actividad, procesos/servicios OEM, memoria y errores acotados al paquete. No detener Jancar para experimentar.
6. Probar HOME físico y retorno desde Administración. Si aparece un selector inesperado, detener y no elegir otro HOME ni “Siempre”.
7. Dejar Jancar visible y como HOME; comprobar 93/46 y funciones OEM. Cámara, CANBUS, MCU, volante, suspensión y encendido quedan fuera.

Plantilla de instalación futura, **no ejecutada**:

```text
adb devices -l
adb -s <SERIAL_AUTORADIO_CONFIRMADO> install <RUTA_ABSOLUTA_DEL_APK>
```

No se usa -r en la primera instalación porque no existe el paquete. Si apareciera una instalación previa, revisar procedencia/firma antes de decidir una actualización; no desinstalar para forzar el paso.

## Procedimiento de reversión

1. Desde la app: Administración → Abrir Jancar, o Cerrar Drive Home. HOME físico debe volver al Jancar predeterminado.
2. Si falla la UI, solicitar únicamente la actividad OEM conocida:

```text
adb -s <SERIAL_AUTORADIO_CONFIRMADO> shell am start -n com.android.launcher3/com.jancar.launcher.act.ActLauncher
```

3. Consultar HOME, PID y configuración OEM. Drive Home no necesita modificar Land/AppLand para funcionar o salir; la falta de recuperación de temas ocultos no interviene en esta prueba como app normal.
4. Si el usuario autoriza retirarla, eliminar **solo** su paquete:

```text
adb -s <SERIAL_AUTORADIO_CONFIRMADO> uninstall com.ac8227l.drivehome
```

Esto elimina la app y sus preferencias privadas. No se ejecutó la desinstalación, no afecta a Jancar y no autoriza retirar KISS u otras apps. No requiere cambiar HOME, editar configuraciones OEM ni reiniciar.

## Entrega y aceptación

- DriveHome_AC8227L_v1.0_debug.apk: APK final.
- DriveHome_AC8227L_v1.0_fuentes_validadas.zip: código corregido y documentación.
- DRIVEHOME_CAPTURAS_PC y DRIVEHOME_PREVIEW_PC: pruebas visuales locales, claramente diferenciadas de Android.
- DRIVEHOME_EVIDENCIAS: compilación, Lint, firma, manifiesto, hashes, pruebas UI/puente simulado, manifiestos OEM y estado previo a instalar.

**Operativo en pruebas locales:** interfaces, cambio de estilo, búsqueda, administración, persistencia de preview y envío de claves al puente simulado.

**Verificado sobre el APK:** compilación, firma, SDK, permisos, ausencia de HOME/arranque/ARM64 obligatorio y correspondencia de assets.

**Pendiente:** ejecución real Android/WebView, integración OEM desde UID normal, persistencia privada tras cierre, RAM, audio y estabilidad.

La siguiente acción propuesta es autorizar la instalación y una prueba limitada como app normal. Hasta recibir esa autorización, **Drive Home permanece únicamente en la PC**.
