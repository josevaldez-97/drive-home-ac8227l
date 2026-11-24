# Arquitectura y contratos

La base 3.x actual utiliza Java, Views y Canvas nativos. Las referencias históricas a WebView no describen automáticamente esta versión.

| Responsabilidad | Clases |
|---|---|
| Actividad y ciclo HOME | MainActivity, NativeDriveActivity, HomeController |
| Catálogo único | LauncherCatalog, AppRepository |
| Cajón paginado | PagedAppDrawer, AppDrawerAdapter, PageIndicators |
| Configuración | ConfigStore |
| Favoritos | FavoriteStore |
| Fondos | WallpaperStore, RoundedArtwork |
| GPS | GpsSpeed, SpeedValue, GpsDialView |
| Aperturas verificadas | OemIntegration, OemEntryProbe |
| Retorno observado | OemNavigationState |
| Diagnóstico | OemDiagnostics, OemBluetoothProbe |
| Sesiones opcionales | OemMediaObserver, OemMediaSnapshot, OemSessionAccessService |

## Identidad y datos

Conservar `com.ac8227l.drivehome`, certificado y claves de preferencias. Para actualizar, usar un versionCode superior y la firma original. El hash público del certificado es `cbbb8d675628c975d3f775a897e4548761b6864b326f28f046e971c07c80d080`; no incluye la clave privada.

`SharedPreferences("drivehome")` contiene `launcher_config_v1`, un JSON con `theme`, `wallpaper_v22` y `targets`. ConfigStore conserva campos desconocidos al guardar. Temas: carplay/A, dashboard/B, classic/C, premium/D, digital/E y night/F.

`gps_auto_enabled_v221` conserva el ajuste GPS; `favorites_v3`, los favoritos por identificador/componente, con máximo de 128. `oem_integration_v32/session_consent` conserva consentimiento propio: no equivale al acceso especial concedido por Android.

## Navegación y presentación

Conservar las seis interfaces y los fondos C30. Los callbacks deben pertenecer a la pantalla y generación vigentes. Un toque de Ajustes nunca debe abrir Música o Radio desde una pantalla anterior. Las regresiones táctiles de v2.0/2.0.1 justifican pruebas de límites, escalado, cancelación y ciclo de vida.

El cajón comparte un catálogo, recicla celdas y pagina horizontalmente. Mantener iconos y nombres reales, búsqueda y favoritos. Atrás, HOME y el botón físico del firmware son contratos distintos.

## GPS

Conservar la lógica funcional y sus pruebas de permisos, proveedor y ciclo de vida. No inventar velocidad ni ensayar durante la conducción. Un cero estacionado valida presentación, no exactitud. Separar cualquier refactor GPS de cambios visuales.
