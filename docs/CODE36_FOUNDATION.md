# Code36 · Fase 1

Base `fc8eb62a5bad0ade0ce6374c65b866c8aa955857`. Rama `experimental/code36-foundation`. Code34 protegido en `67855ae0266babb310b4bc7e8774695bd1a2fff6`.

## Contratos para el compositor

- `VisualLabView.viewport(): Rect` devuelve una copia de `[0,0,ancho,alto]` en píxeles tras medir. El contenedor Android ya ha aplicado su área útil. El compositor calcula sus propios márgenes, cabecera, dock y celdas. La distribución moderna actual conserva escala uniforme y se centra horizontalmente. La distribución A–N conserva sus posiciones.
- `VisualLabView.Host` entrega `begin()`, `media(boolean,int): View`, `instrument(String,int,int): View`, `shortcuts(int): View`, `appGrid(): View`, `appTile(int,String,String,List<String>): View` y callbacks `apps()`, `vehicle()`, `controls()`, `backgrounds()` y `settings()`. Estas vistas se construyen con los datos, favoritos y acciones existentes.
- Para vistas propias, `Host.gpsStatus(): String`, `instrumentValue(String): String`, `mediaState(): MediaState` y `favoriteIds(int): List<String>` exponen lecturas. `sendMedia(long,MediaState): boolean` conserva la validación del propietario sobre el estado que vio el usuario.
- `VisualLabPresenter.update()`, `gpsChanged(String)` y `mediaChanged()` actualizan las vistas ya creadas. El propietario del ciclo de vida sigue siendo la Activity. El compositor no necesita abrir una suscripción.
- `Host.nightMode(): boolean`, `backdrop(VisualLabState,boolean,boolean): WallpaperRenderer`, `vehicleImage(String,boolean): WallpaperRenderer`, `vehiclePhoto(int): Bitmap` y `wallpapers(): List<String>` exponen la presentación. Insertar el fondo como primer hijo, con ancho y alto `MATCH_PARENT`. Adjuntar la imagen del vehículo solo a su espacio. `WallpaperRenderer.Spec` lleva ID, degradado, color base, ajuste, zoom, desplazamientos normalizados, opacidad y sombreado.
- `HomeController.acceptsControl(boolean,int,int): boolean` valida actividad visible y época de navegación. La Activity también exige que la vista pertenezca al árbol actual y cancela un gesto iniciado en otra época. La espera temporal de las rutas dedicadas de arranque de apps OEM se conserva. Los destinos y la política de Atrás/HOME siguen en los puntos existentes.

## Integración

Partir de este checkpoint o incorporar la rama después de la revisión. Si el compositor toca `VisualLabView`, conservar el contrato `Host`, el rectángulo medido y el fondo independiente. Mantener las pruebas de biblioteca, el almacenaje de preferencias y la ruta de importación. No añadir un segundo fondo detrás del compositor ni descontar insets otra vez.

`node --test scripts/code34-boundaries.test.cjs scripts/code36-boundaries.test.cjs` verifica las salvaguardas. Ejecutar `testCiUnitTest lintCi` para la variante sintética de API 27. La caché de bitmaps de fondos es por Activity y está limitada a 8 MiB. Los bitmaps visibles pueden seguir referenciados tras su expulsión de la caché. Las pruebas JVM verifican geometría e invalidación, mientras que la fluidez y la memoria en AC8227L requieren medición en el equipo.

## Personalización en tiempo real

- `WallpaperRenderer.bind(Spec)` distingue la fuente de sus propiedades de dibujo. La identidad de la fuente es el ID del bitmap o el recurso de degradado. Un cambio de encuadre, zoom, desplazamiento, color base, opacidad o tinte redibuja con la imagen actual o conserva su carga pendiente. Cambiar de fuente invalida la respuesta anterior. `load(Runnable)` comparte una carga pendiente con la miniatura y notifica al terminar.
- `AppearancePreview(NativeDriveActivity, boolean night)` mantiene un fondo y una capa de vehículo durante la sesión. `bind(VisualLabState draft)` solo aplica el estado visual. La vista previa respeta la proporción del área útil actual.
- `VisualLabView.Host.vehicleLayer(): VehiclePhotoLayer` crea la capa independiente. `VehiclePhotoLayer.bind(VisualLabState draft)` conserva la foto original o importada mientras cambian tamaño, posición, opacidad y encuadre. HOME y la vista previa comparten la colocación.
- El editor es dueño del borrador y de su confirmación. Modificar el borrador y llamar a `bind` en cada movimiento. Guardar solo al confirmar. Si el diálogo pertenece al estudio, su confirmación incorpora los cambios al borrador exterior y el botón Guardar del estudio persiste el perfil. Cancelar descarta el borrador correspondiente.
