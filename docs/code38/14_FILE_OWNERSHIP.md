# F00 — Propiedad de archivos y límites | v1.1
Propuesta de coordinación, no permiso de escritura. Base: informes C1/C2 y lecturas directas parciales de 33 archivos Java. Raíz Java: `app/src/main/java/com/ac8227l/drivehome/`. Extensión .java para nombres de clases. Listas no exhaustivas; dependencias transitivas, manifest, recursos y pruebas quedan protegidos por función.

## A · Protección estricta
- Multimedia: MediaCoordinator, MediaProvider, MediaState, MediaActions, MediaAccessOptions, HomeMedia, MusicVolume, Jancar*.java, OemIntegration, OemMediaObserver, OemMediaSnapshot, OemSessionAccessService; conservar recepción, comandos, consentimiento, selección de proveedor, desconexión y ciclo de vida.
- GPS: GpsSpeed, GpsWorker, GpsQuality, GpsReceptionStats; mantener permisos, calidad, caducidad y registro.
- Viajes/combustible: DrivingRuntime, TripTrackingService, driving/VehicleRepository, driving/TripComputer, driving/FuelMath, driving/Maintenance. Prohibido alterar cálculos, esquema y seguimiento sin excepción concreta aprobada. Interfaces existentes preferidas.
- MediaPanel: protegido en lógica y ciclo de vida; cambios de presentación únicamente con alcance explícito. Mantener pruebas de regresión, permisos y servicios del manifest, firma y recursos privados. No borrar pruebas para aprobar.

## B · Responsable único propuesto
| Área | Propietario | Archivos |
|---|---|---|
| Editor y renderer | C1 | LayoutEditor, DashboardRenderer, DashboardGrid, GridOccupancy, WidgetStylePanel, VisualLabView, EditorBridge, DashboardTemplates |
| Apps y presentación | C1 | AppRepository, FavoriteStore, AppGroupStore, HomeController, DashboardHost, WallpaperRenderer, VehiclePhotoLayer, LabMediaView; conservar contratos, asociaciones y callbacks |
| Datos y codecs | C2 | DashboardStore, DashboardBackup, VisualLabBackup, PersonalizationBackup, LegacyDashboardAdapter, VehiclePanel (presentación y exportación) |
| Contrato visual | C1, revisión C2 | DashboardLayout, WidgetPlacement, WidgetRegistry, UniversalStyle, VisualLabState |
| Preferencias | C2 durante F01 | ConfigStore |
| Integración | C1, revisión C2 | NativeDriveActivity |
| Archivos de imagen | C1, contrato de exportación con C2 | WallpaperStore |

DashboardStore queda en C2, sustituyendo propuesta anterior C1. Contratos comunes: primero acordar y publicar checkpoint técnico autorizado, luego ramas independientes. No edición simultánea de archivo compartido. C2 no modifica clases visuales para resolver codecs sin solicitud; C1 no altera claves/esquemas sin revisión C2. Para dependencia no listada: detener y asignar propietario antes de tocar. Los paths de clases referidas pero no leídas directamente se validarán con inventario Git en el entorno R4. Las clases protegidas no pasan a ser editables por pertenecer a un área asignada.

## C · Protocolo de integración
Cada tarea identifica base SHA, lista permitida de archivos, interfaces, criterios, pruebas y checkpoint. Comparar diff contra lista; cualquier cambio fuera de alcance detiene integración. Preservar historial, no force push. Reportar riesgos y resultados reales; no marcar pruebas físicas por resultados de emulador. Excepción a protección: describir necesidad, alternativas, diff mínimo, impacto, pruebas y rollback; esperar autorización de José antes de editar.
