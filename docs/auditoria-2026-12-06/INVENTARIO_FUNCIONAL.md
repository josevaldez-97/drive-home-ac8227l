# Inventario funcional
Rutas relativas a app/src/main/java/com/ac8227l/drivehome. Estado referido a código23 y observaciones del 6 de diciembre.
| Función | Archivos y vista | Dependencias/permisos | Estado | Decisión y riesgo |
|---|---|---|---|---|
| HOME A–G | NativeDriveActivity, MainActivity | ConfigStore, PackageManager | Validación parcial histórica | Conservar identidad; riesgo de navegación |
| HOME H–N | ModularHome, HomeController | Preferencias, UniversalMediaTile | Experimental/local | Conservar y probar cada diseño |
| GPS velocidad | GpsSpeed, GpsWorker, SpeedValue, GpsDialView | LocationManager, FINE_LOCATION | Defectuosa físicamente v4 | Instrumentar antes de alterar filtros |
| GPS compartido | DrivingRuntime, TripTrackingService | foreground opcional, ubicación | Local/pendiente física | Conservar propiedad única; riesgo de consumo |
| Viajes/odómetro | driving/TripComputer, VehicleRepository, VehiclePanel | SQLite, muestras GPS | Local/experimental | Conservar, validar precisión y recuperación |
| Combustible | driving/FuelMath, VehiclePanel | Datos manuales/SQLite | Local | Conservar estimación etiquetada |
| Mantenimiento | VehiclePanel, VehicleRepository | Datos manuales | Local | Conservar, validar persistencia |
| IMedia explícito | JancarImediaProvider, JancarBinderTransport | Servicio exportado, identidad propia | Validado físicamente parcial | Conservar PLAY/PAUSE/PREV/NEXT |
| Centro multimedia | UniversalMediaTile, NativeDriveActivity | Estado callback | Defectuosa físicamente | Corregir política de desconocido |
| Metadatos IMedia | JancarContract, MediaState | Callbacks Binder | Pendiente | Investigar handshake y productor |
| Selección automática | MediaCoordinator | Android/IMedia | Local/experimental | Conservar rutas, validar fuente20 |
| MediaSession | OemMediaObserver, OemSessionAccessService | Acceso notificaciones opt-in | Local, desactivada en prueba física | Mantener proveedor separado |
| Menú multimedia | MediaPanel | Coordinador/diálogos | Parcial; reconstrucción repetida | Separar controles de diagnóstico |
| Volumen | MusicVolume | AudioManager, MODIFY_AUDIO_SETTINGS | Pendiente por fuente OEM | Evitar equiparar stream con amplificador |
| Apps/favoritos | PagedAppDrawer, HomeApps, HomeAppGrid | PackageManager, preferencias | Parcial histórica | Conservar; medir carga de iconos |
| Personalización | HomeEditor, PersonalizationBackup, WallpaperAppearance | Almacenamiento propio | Local/experimental | Aplicar/cancelar sin perder datos |
| Accesos OEM | OemIntegration, OemEntryProbe | Exportación y permisos reales | Validación histórica parcial | Mantener comprobación de componente |
| Bluetooth diagnóstico | OemBluetoothProbe | BLUETOOTH en API27 | Diagnóstico | Mover a avanzado |
| Diagnóstico/exportación | OemDiagnostics, DiagnosticEvents, MediaAccessOptions | Datos técnicos | Desarrollo | Reorganizar y sanear |
| Vídeo | VideoCenter | Aplicaciones externas | Pendiente física | Conservar, validar entrada |
| Elementos históricos | legacy_v11_assets y documentación | WebView histórico | Obsoletos para runtime actual | Archivar sin borrar respaldo |
La clasificación duplicada se aplica al trabajo de presentación y controles coexistentes en G y UniversalMediaTile; comparten concepto pero requieren adaptadores visuales propios. No se propone eliminar una función solo por incompleta.
