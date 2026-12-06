# Arquitectura actual
MainActivity hereda NativeDriveActivity. Esta última crea la raíz Android y combina navegación, colocación, controles, actualización de GPS y selección de módulos.
DrivingRuntime posee GpsSpeed y VehicleRepository. GpsWorker aísla IPC; TripTrackingService aporta seguimiento opcional. VehicleRepository posee SQLite y TripComputer.
MediaPanel posee MediaCoordinator, OemMediaObserver y JancarImediaProvider. UniversalMediaTile y la carátula G consumen MediaState. El propietario multimedia sigue ligado a la visibilidad de HOME.
ConfigStore y HomeController gobiernan preferencias y personalización. VehiclePanel presenta viajes, combustible y mantenimiento. PagedAppDrawer implementa el cajón.
La búsqueda en fuentes activas no encontró una WebView instanciada, loadUrl ni JavascriptInterface. Los assets históricos requieren tratamiento documental separado.
