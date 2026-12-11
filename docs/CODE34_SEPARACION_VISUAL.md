# Code34 · separación inicial y plan visual

Base funcional protegida: code33 09d40aa. No se trasladaron archivos ni se modificaron los motores en esta fase.

## Dependencias observadas

- NativeDriveActivity posee navegación y ciclo de vida; crea MediaPanel, VisualLabPresenter, VisualLabView, HomeEditor y LayoutGallery. Los callbacks mantienen su propietario y estado activos.
- MediaPanel posee coordinación de proveedores, permisos, selección de fuentes, comandos y ciclo de vida; entrega MediaState. El selector y toda esta lógica quedan protegidos.
- VisualLabView declara Host y solicita vistas, acciones e imágenes; aún conoce NativeDriveActivity para la resolución del fondo nocturno y persiste VisualLabState. No es una capa visual completamente independiente.
- VisualLabPresenter implementa Host, recibe MediaPanel y VehicleRepository, actualiza InstrumentCard, LabSpeedView y LabMediaView; todavía hace conversiones directas a NativeDriveActivity para cuadrícula, navegación e imágenes. Es el punto de adaptación, no un motor nuevo.
- HomeEditor usa AppRepository y el contrato Store existente; NativeDriveActivity aporta los adaptadores para preferencias históricas o VisualLabState. LayoutGallery recibe índices y callbacks; su dueño maneja la selección y personalización.
- Son reutilizables Host, MediaState, VisualLabState, HomeEditor.Store, InstrumentCard, LabSpeedView, LabMediaView, HomeAppStrip, LayoutGallery y NativeUi. Hay presentación multimedia en LabMediaView, UniversalMediaTile, CompactMediaTile y MediaPanelView; comparten propietarios pero sus ciclos de vida y capacidades deben compararse antes de unificar. La resolución de fondos entre VisualLabView y las carátulas históricas sigue acoplada a la actividad.

## Contratos de prueba y próximos pasos

La salvaguarda scripts/code34-boundaries.test.cjs compara los archivos funcionales y el manifiesto con code33 y comprueba la presencia del Host y su puente. No demuestra corrección funcional de NativeDriveActivity ni reemplaza las pruebas Android existentes: VisualLabTest, PersistentMediaViewsTest, MediaSafetyTest, MediaControlsTest, Code30TrackingTest y GpsLifecycleTest. Datos ficticios existentes de VisualLabTest viven en src/test; no introducir fixtures en producción.

1. Corregir la geometría del velocímetro en sus vistas y proteger proporciones para distintos tamaños y API27; no modificar GPS.
2. Desacoplar progresivamente la resolución visual de fondos y las conversiones directas del presentador usando contratos existentes y callbacks, preservando propietarios, suscripciones y ciclo de vida.
3. Unificar el acceso a carátulas y fondos conservando preferencias y recuperación individual; continuar con Ajustes, iconos, columnas y widgets en incrementos separados.
4. Para cada cambio ejecutar pruebas focalizadas, después suite y lint cuando se autorice compilar; verificar en el emulador y distinguirlo de las observaciones del usuario en la radio.

Los recursos privados y la clave quedan locales; no incluirlos en commits. No se instaló ni se compiló en esta fase.
