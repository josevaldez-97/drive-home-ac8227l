# Arquitectura propuesta
Conservar Java y Android Views. Introducir componentes por extracción progresiva.
Presentación incluye carátulas, ajustes, cajón y componentes propios. Cada vista recibe un estado y emite acciones.
Estado incluye GpsUiState, MediaState existente, VehicleRepository.Snapshot, preferencias y catálogo. Los nuevos nombres describen interfaces propuestas.
Lógica mantiene DrivingRuntime, TripComputer, coordinador multimedia y gestión de favoritos. Integración encapsula LocationManager, Binder IMedia, MediaSession, PackageManager y persistencia.
Crear un propietario multimedia del ámbito visible de actividad, independiente de la página HOME. Cambiar carátula solo cambia observadores y vistas. Mantener un propietario GPS compartido con servicio opt-in.
Evaluar ViewModel solo al definir retención por recreación; observadores explícitos con alta/baja simétrica bastan para la primera extracción. Recursos XML deben centralizar dimensiones, colores y estilos. Cada migración conserva formato de preferencias.
