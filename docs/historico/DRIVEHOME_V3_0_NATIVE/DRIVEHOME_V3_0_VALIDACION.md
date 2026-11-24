> Informe histórico saneado. Su estado corresponde a su fecha; consultar ESTADO_ACTUAL.md para la situación vigente. Algunos enlaces a binarios/evidencias originales son referencias al archivo local privado y no se distribuyen.

# Drive Home 3.0 nativo experimental

## Resultado comprobado en la PC

APK3.0.0-experimental/code9 de la misma aplicación com.ac8227l.drivehome. Compila, supera **39 pruebas API27 sin fallos** y Lint con cero errores/64 advertencias. Coinciden paquete y certificado con el APK2.2.1 conservado. Sin conexión a dispositivos, instalación ni elección de HOME.

## Arquitectura implementada

| Componente | Función real |
|---|---|
| MainActivity/manifest | MAIN/LAUNCHER y un filtro separado MAIN/HOME/DEFAULT; singleTask; misma entrada pública y paquete |
| HomeController | Reconoce intents HOME, consulta la resolución predeterminada sin escribirla y determina Atrás según modo/pantalla |
| NativeDriveActivity | Reutiliza la instancia al recibir HOME, vuelve a raíz, cancela borradores y cierra diálogos; observa cambios de paquetes solo entre start/stop |
| LauncherCatalog | Catálogo nativo adaptado de Bricks MIT; actividades públicas habilitadas y con permisos accesibles; identidad por componente |
| AppRepository | Consultas fuera del hilo UI e iconos originales de cada actividad, con caché limitada |
| FavoriteStore | Favoritos persistentes por componente, sin alterar el JSON previo ni GPS |
| ConfigStore/WallpaperStore | Conservados: A–F, asociaciones, fondos locales por selector de documentos, Guardar/Cancelar y datos desconocidos |
| GpsSpeed/SpeedValue/GpsDialView | Conservados íntegros desde2.2.1: preferencia automática y ciclo de vida, sin cambios de cálculo |
| OemIntegration | Destinos originales, comprobación de exportación/permisos y apertura en tareas normales; recuperación Jancar fija |

Drive Home ya era Java/Views/Canvas: no se añadió WebView ni se realizó una migración web ficticia. No se adoptó una interfaz externa ni se añadieron reproductores decorativos.

## Identidad y uso

Los seis HOME y sus fondos/iconos/geometría se mantienen. El cajón añade únicamente un control Favoritos, junto al paginador. Mantener pulsada una aplicación permite agregarla o quitarla; no la abre ni cambia accesos predeterminados. Hay un estado vacío explícito. Cada actividad de un mismo paquete conserva su identidad y se abre por el componente elegido, no por un paquete aproximado.

Los accesos principales Radio FM, Música, Bluetooth, Navegación y YouTube conservan destinos originales y asociaciones configurables existentes. Recuperación Jancar y YouTube oficial siguen destinos protegidos. No se enviaron comandos multimedia, extras de MCU ni broadcasts OEM.

## Pruebas API27

| Suite | Pruebas | Fallos |
|---|---:|---:|
| EnvironmentTest | 1 | 0 |
| GpsLifecycleTest | 8 | 0 |
| GpsRenderTest | 1 | 0 |
| HomeNativeV3Test | 11 | 0 |
| OemIntegrationTest | 3 | 0 |
| PreferencesDiagnosticTest | 1 | 0 |
| SettingsV22Test | 6 | 0 |
| TouchNavigationTest | 5 | 0 |
| VisualAndBehaviorTest | 3 | 0 |

La suite nueva prueba resolución real del manifest como HOME, conservación de LAUNCHER/singleTask, raíz HOME que no termina ante Atrás, recuperación en modo app, intents repetidos A–F y callbacks viejos, retorno simulado de una app, migración de tema/fondo/GPS/asociaciones/campos desconocidos, favoritos persistentes y filtro sin aperturas, catálogo por componente y exclusión de apps privadas/deshabilitadas/propias, lanzamiento exportado en tarea independiente, rechazo de identificadores inválidos y cierre de diálogo al recibir HOME.

Las regresiones verifican toques en600px y534px útiles, gestos que no abren apps, rutas exclusivas, Guardar/Cancelar, imágenes locales y GPS sin señal/permiso/proveedor, reanudación, pausa y listener único. El error de decodificación de una imagen incompleta en el log es un fixture inválido deliberado, que debe ser rechazado sin alterar preferencias.

Retorno OEM es una simulación del ciclo de vida y resolución de intents; no prueba funcionamiento de radio, audio, Bluetooth o servicios del firmware. Las ubicaciones de tests son sintéticas. No se certifica compatibilidad física mediante esos tests.

## Compatibilidad de actualización

- Paquete: `com.ac8227l.drivehome`; versión3.0.0-experimental/code9 superior a2.2.1/code8.
- Certificado SHA256: `cbbb8d675628c975d3f775a897e4548761b6864b326f28f046e971c07c80d080`; coincide con el respaldo2.2.1.
- APK SHA256: `cde2a3c0963d69f56f1b77593b1c4648c08690b7dfe4d1072ff71b35ab2b0273`; 2501167 bytes.
- minSdk27/targetSdk27, compilaciónSDK34. Sin bibliotecas nativas ni exigencia ARM64.
- Solo ACCESS_FINE_LOCATION, ya presente. Sin permisos nuevos, servicios persistentes, receptor de arranque, administración o remapeo de teclas.
- Mismo SharedPreferences drivehome y claves anteriores. Favoritos usa una clave nueva e independiente. La migración local conserva configuraciones y datos desconocidos; la actualización física sin pérdida de datos queda pendiente de una instalación autorizada.

62 archivos de producción son idénticos a2.2.1; los hashes se guardan en EVIDENCIAS/ARCHIVOS_INTACTOS_SHA256.json. Esto incluye cálculo/ciclo GPS, configuración, fondos y recursos visuales. CAMBIOS_FUENTE.patch y el ZIP de fuentes contienen los cambios verificables. No se distribuye la clave de firma.

## Capturas y rendimiento

30 PNG1024×600 de Views/Canvas nativos: HOME, Diseño, Fondo, Accesos y Cajón para A–F. Son renders de la PC, no capturas reales de la radio. Usan inventario de prueba e iconos respaldados cuando disponibles. La imagen adicional E_GPS_FIXTURE_36_NO_LECTURA_REAL es exclusivamente una prueba numérica de dibujo.

Ver GALERIA_LOCAL_V3_0.html, INFORME_RENDIMIENTO.md y el JSON de mediciones locales. No se extrapolan heap o tiempos JVM a la autoradio.

## Reutilización y entrega

Se clonaron y examinaron las cuatro bases. Se integró código de catálogo MIT de Bricks; atribución/licencia completas en APK, fuentes y LICENCIAS. No se incorporó GPL ni código sin licencia verificable. Ver COMPONENTES_REUTILIZADOS.md y REPOS_CLONADOS.json.

Se conserva respaldo2.2.1 y sus fuentes en RESPALDOS. El ZIP de entrega incluye APK, código/tests, licencias, informes, evidencias y capturas. Compilar con JDK17, Gradle8.4 y SDK34; configurar SDK/firma originales. En Windows usar una ruta temporal corta y escribible mediante DRIVEHOME_TEST_TMP para Robolectric.

## Pendientes y límites

1. Botón HOME físico AC8227L, selector real del firmware y conservación de Jancar como predeterminado al añadir el candidato.
2. Recuperación real ante pantalla negra/crash loop como HOME: todavía no validada; no recomendar elegirlo de forma permanente antes de comprobarla.
3. Funciones OEM, audio, regreso físico y residencia de Jancar; no se mataron procesos para investigar dependencia.
4. GPS real, fluidez, PSS/RSS y consumo en ARMv7/2GiB.
5. Ajustes de favoritos en1024×600/534px reales, diálogo y pulsación prolongada con el panel táctil de la unidad.
6. Widgets de terceros, accesos pin mediante ShortcutManager y perfiles de trabajo no están implementados ni se presentan como funciones disponibles.

PLAN_INSTALACION_RECUPERACION.md detalla una prueba futura gradual. La aplicación es técnicamente candidata HOME; este trabajo no la establece como predeterminada ni modifica Jancar,93/46, firmware, MCU, CANBUS o cámara.
