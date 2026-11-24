> Informe histórico saneado. Su estado corresponde a su fecha; consultar ESTADO_ACTUAL.md para la situación vigente. Algunos enlaces a binarios/evidencias originales son referencias al archivo local privado y no se distribuyen.

# Drive Home 3.1: cajón Android nativo

Entrega local del27/10/2026. APK3.1.0-experimental/code10, mismo paquete y certificado que3.0. Sin instalación ni comunicación con dispositivos.

## Resultado

**50 pruebas API27 aprobadas**, cero errores Lint y 66 advertencias. Se conservan seis HOME A–F, GPS, fondos, asociaciones y destinos originales. La rama local es `v3.1`, commit `46fe22eb8c92481f31ca11c459e133a3bbf9a4d6`, con respaldo de fuentes y APK3.0 y árbol limpio al cerrar código.

La base ya tenía HOME nativos Java/Views/Canvas: no se añadió ni se simuló una WebView. El cambio real es reemplazar la construcción manual de páginas dentro de la Activity por un componente nativo reutilizable, conectado al catálogo existente.

## Implementación

- PagedAppDrawer: ViewGroup con BaseAdapter, OverScroller, VelocityTracker y DataSetObserver; paginación horizontal animada, ajuste de página, cancelación de gestos y acciones de accesibilidad/teclado. Alternativa compatible API27 sin nuevas bibliotecas de ejecución.
- AppDrawerAdapter: celdas reciclables, iconos de cada actividad y etiquetas de PackageManager; conserva rejillas, tamaños y colores A–F. Los alias de los accesos HOME no sustituyen los nombres del cajón. Se mantiene la limpieza visual previa de la palabra OEM, sin renombrar aplicaciones instaladas.
- AppRepository: único catálogo compartido, combinación de refrescos simultáneos, solicitudes de iconos compartidas y descarte de resultados antiguos al cambiar paquetes. Las referencias a vistas pendientes son débiles para no retener cajones descartados.
- PageIndicators: indicadores limitados para catálogos grandes; los cajones de pocas páginas mantienen su apariencia.
- NativeDriveActivity: conecta el componente, conserva búsqueda/página al volver a una instancia existente cuando el inventario lo permite, y elimina el detector global de arrastre y la construcción antigua de páginas. HOME y Atrás mantienen la política3.0.

Los favoritos siguen usando FavoriteStore/favorites_v3 y el resto de preferencias conserva sus claves. El adaptador recibe referencias a una vista filtrada del catálogo, no un segundo inventario. La apertura sigue verificándose mediante ComponentName exportado/habilitado y permisos accesibles; OemIntegration permanece idéntico.

## Qué se preservó

69 archivos de producción son idénticos a3.0. Se verificaron todos los recursos res y los métodos de dibujo HOME A–F byte a byte. Manifest, HomeController, FavoriteStore, ConfigStore, WallpaperStore, OemIntegration, LauncherCatalog y las tres clases GPS conservan sus bytes. No se cambió firmware, configuración Jancar ni preferencias HOME.

La firma coincide con3.0. Paquete `com.ac8227l.drivehome`; minSdk27/targetSdk27 y compilaciónSDK34. Solo ACCESS_FINE_LOCATION, ya existente. Sin bibliotecas nativas ni exigencia ARM64; no se afirma ejecución física ARMv7 a partir de la JVM.

APK SHA256: `848fb5d68465d96cbf0a08caf4df4e8402f8b7a48568e525098d1a668b327597`. Certificado SHA256: `cbbb8d675628c975d3f775a897e4548761b6864b326f28f046e971c07c80d080`. Se excluye la clave privada de todas las entregas.

## Pruebas automatizadas

| Suite | Pruebas | Fallos |
|---|---:|---:|
| EnvironmentTest | 1 | 0 |
| GpsLifecycleTest | 8 | 0 |
| GpsRenderTest | 1 | 0 |
| HomeNativeV3Test | 11 | 0 |
| NativeDrawerV31Test | 11 | 0 |
| OemIntegrationTest | 3 | 0 |
| PreferencesDiagnosticTest | 1 | 0 |
| SettingsV22Test | 6 | 0 |
| TouchNavigationTest | 5 | 0 |
| VisualAndBehaviorTest | 3 | 0 |

Las11 pruebas nuevas cubren los seis cajones y sus geometrías, búsqueda, reciclaje acotado, arrastre y ajuste sin abrir apps, cancelación y bordes, cambio de pantalla durante un gesto, etiquetas e iconos por componente, favoritos persistentes, accesibilidad/DPAD, liberación táctil tras cambiar una celda, estrés de catálogo, indicadores acotados y combinación de consultas simultáneas.

Las39 regresiones cubren resolución HOME, ciclo de vida, regreso simulado desde aplicaciones, callbacks de navegación, destinos OEM, Guardar/Cancelar, fondos, preferencias, GPS y toques reales simulados en600 y534px útiles. No se retiraron pruebas para hacer pasar el cajón nuevo. El rechazo de una imagen incompleta en el log pertenece al fixture inválido de importación de fondos, no a un fondo válido.

## Capturas y límites

Hay30 renders Android1024×600 del código nuevo y una galería comparativa HOME/cajón3.0 →3.1. Son capturas locales de Views/Canvas; no son capturas de la autoradio. El inventario de prueba usa iconos respaldados cuando disponibles. Reloj/fecha y etiquetas de aplicaciones pueden diferir entre ejecuciones; no representan un rediseño de los HOME.

La prueba de2.000 entradas y100 selecciones de página creó 42 celdas para 1400 enlaces de datos, manteniendo 3 páginas. Esto verifica reciclaje, no FPS ni memoria física de la radio. Ver RESULTADOS_RENDIMIENTO.md y los JSON de mediciones.

## Licencias, fuentes y siguiente fase

Se mantiene LauncherCatalog derivado de Bricks bajo MIT. Licencia/atribución completas siguen en el APK y fuentes. Los componentes nuevos son propios sobre el framework Android; no se añadieron dependencias de ejecución, código GPL o sin licencia verificable. Fuentes y tests completos están en el ZIP, con diff revisable en CAMBIOS_FUENTE.patch.

ARQUITECTURA_Y_SIGUIENTE_FASE.md describe integración y próximos pasos. Están pendientes la validación física de iconos/gestos, fluidez, PSS/RSS, funcionamiento OEM, GPS y retorno real. No se certifica compatibilidad física mediante las pruebas simuladas. La selección HOME de la radio quedó pendiente en el último informe3.0 y no se consultó de nuevo en esta etapa.

No se instaló ni se ejecutaron pruebas sobre dispositivos. No se cambió el HOME predeterminado ni se tocaron Jancar,93/46, MCU, CANBUS, firmware o cámara.
