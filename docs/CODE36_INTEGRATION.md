# Code36 · integración de producción de la interfaz

Rama `experimental/code36-integration`. El merge `12cbd37906b3e3cce95d8e03fa5e62e147f9a19f` tiene como primer padre Foundation `e1a2b95b12cdd56d0d2f18dbc74a68263a3409f4` y segundo Grid Pilot `ddadf91d64ff5b07119ecd761c238e135229a327`. Se conservaron los dos historiales en STATUS, NEXT_TASK y CHANGELOG. Las notas de [Foundation](CODE36_FOUNDATION.md) y [Grid Pilot](CODE36_GRID_PILOT.md) describen cada fase previa. Para integración rige este contrato.

## Uso

1. En Sport Dashboard o Composición libre mantener pulsado un espacio del HOME y confirmar **Usar compositor Code36**. La selección es independiente por carátula. Se mantienen 19 carátulas y el catálogo de 21 tipos, una instancia por tipo. Composición libre empieza vacía.
2. Pulsar **Editar** o **Añadir widget**. Seleccionar una tarjeta para moverla o arrastrar el punto inferior derecho para cambiar su tamaño. Una zona roja indica que se rechazará el cambio. **Widget → Apariencia** abre el panel en el dock. **Listo** vuelve al editor.
3. **Día/Noche** cambia el perfil en edición. **Fondo y foto** abre la vista previa en tiempo real. **Aplicar al borrador** incorpora el ajuste a la sesión. **Deshacer** admite 24 cambios. **Guardar** confirma. **Cancelar** y Atrás en HOME descartan la sesión. La pausa de la actividad también descarta ediciones sin confirmar.
4. **Diseño → Accesos y diseño anterior** permite elegir aplicación y grupo en el estudio compartido. El dock conserva su propio editor. **Diseño → Volver al diseño anterior** desactiva el compositor sin eliminar lo guardado.

## Contratos de ejecución

- VisualLabView mide el espacio disponible y monta LayoutEditor a tamaño completo. DashboardRenderer reserva una sola vez cabecera y dock dentro del área recibida. DashboardGrid y GridOccupancy validan 12 × 6 celdas, mínimos, bordes y vecinos. HOME y edición usan las mismas vistas.
- DashboardHost entrega un AppearancePreview con un WallpaperRenderer y una VehiclePhotoLayer. La actividad resuelve herencia, degradados y disponibilidad. Los ajustes conservan la fuente con bind(Spec). El diálogo usa su propia vista previa de las dos capas. El editor de widgets conserva las vistas y cambia únicamente la apariencia o geometría.
- VisualLabView.Host.begin limpia al montar. VisualLabPresenter suministra instrumentos y multimedia, con las lecturas y el propietario existentes. releaseWidget retira una tarjeta, velocidad o multimedia de su colección. El puente retira el reloj de tick. No se registran servicios, observadores GPS ni reproductores adicionales.
- DashboardRenderer intercepta gestos y bloquea foco y accesibilidad funcional en edición. La actividad protege Atrás, dock y accesos. El presentador valida pertenencia antes de ejecutar controles. La salvaguarda Code36 exige las condiciones nuevas exactas y compara el resto con Code35, incluidas las rutas OEM. No se ampliaron las ventanas de exclusión.

## Persistencia local

SharedPreferences privado `dashboard_v1`. Solo se aceptan los sufijos 2 y 5. `enabled_<preset>` es la selección booleana explícita, inicialmente falsa. `layout_<preset>` es una cadena JSON canónica escrita al confirmar. El formato v1 contiene los siguientes campos.

| Campo | Representación |
| --- | --- |
| schema, preset | 1 y número de carátula |
| widgets | Lista de [id, columna, fila, ancho, alto, día, noche]. Origen cero y geometría compartida |
| día, noche de cada widget | null para valor predeterminado o herencia, o [texto ARGB, superficie ARGB, opacidad 0–255, borde, fuente, porcentaje 75–125, gravedad horizontal, estilo, máscara de texto] |
| day, night opcionales | Cadena JSON con wallpaper, wallpaperFit, wallpaperShade, wallpaperAlpha, wallpaperZoom, wallpaperX, wallpaperY, vehiclePhoto, vehicleImage, vehicleScale, vehicleX, vehicleY, vehicleAlpha y vehicleCrop |

Se validan tamaño máximo de 32 768 caracteres, versión, perfil, catálogo, unicidad, ocupación, rangos y reconstrucción canónica. Un registro inválido recupera el diseño inicial en memoria sin escribir. Las imágenes se referencian por ID local. La ausencia de un archivo permite abrir HOME con el fondo de reserva. Las preferencias anteriores se mantienen separadas. Se heredan imágenes hasta que se apliquen ajustes propios. Favoritos, aplicaciones, grupos e importaciones siguen en sus almacenes actuales. Desde la fase 3, el respaldo visual también incluye dashboard_v1. Ver [estabilidad y compatibilidad](CODE36_STABILITY.md).

## Auditoría de Codex 2

Desde la rama publicada comprobar padres, alcance y salvaguardas. Con JDK 17, SDK 34, Gradle 8.4 y cachés de Robolectric disponibles ejecutar lo siguiente.

```sh
git show -s --format='%H %P' 12cbd37
git diff --name-status e1a2b95 HEAD
git diff 12cbd37 HEAD -- app/src/main scripts
node --test scripts/code34-boundaries.test.cjs scripts/code36-boundaries.test.cjs
./gradlew --offline --no-daemon --max-workers=2 --continue assembleCi testCiUnitTest lintCi
```

En Cloud cargar antes `/workspace/drivehome-cloud-tools/env.sh` con source y exportar `DRIVEHOME_TEST_HOME=/workspace/drivehome-checks/code36-robo-cache` y `DRIVEHOME_TEST_TMP=/tmp/dh36-live`. Revisar DashboardIntegrationTest, DashboardPilotTest, WallpaperRendererTest y VisualLabTest. Las pruebas generan PNG en build/local-captures/code36-integrated.

| API 27 · Robolectric con recursos sintéticos | HOME | Editor |
| --- | --- | --- |
| 1024 × 600 | [Sport](code36-integrated/home-600.png) | [Edición](code36-integrated/editor-600.png) |
| 1024 × 534 | [Sport](code36-integrated/home-534.png) | [Edición](code36-integrated/editor-534.png) |

No instalar la variante CI. Queda pendiente comprobar en AC8227L con recursos originales el arranque en frío, cambios de perfil, retorno tras pausa, fotos importadas grandes, fluidez y memoria durante arrastre, ausencia de destellos y franjas, GPS sin datos y a 0 km/h, USB, Bluetooth, FM, favoritos, permisos y navegación OEM. Objetivo del piloto para arrastre p95 ≤ 32 ms. Las pruebas locales no miden el equipo.

## Inventario frente a Foundation

- Geometría y estado visual en DashboardGrid, DashboardLayout, GridOccupancy, WidgetRegistry, WidgetPlacement, WidgetAppearance y DashboardStore.
- Presentación en DashboardHost, DashboardRenderer, LayoutEditor, WidgetStylePanel, WidgetAppearanceBinding, LabMediaView, LabSpeedView, AppearancePreview y WallpaperAppearance.
- Conexión con el HOME y controles en NativeDriveActivity, VisualLabView y VisualLabPresenter.
- Verificación en DashboardPilotTest, DashboardIntegrationTest y scripts/code36-boundaries.test.cjs.
- Continuidad en STATUS.md, NEXT_TASK.md, CHANGELOG.md, docs/CODE36_GRID_PILOT.md, este documento y las cuatro capturas de docs/code36-integrated.

El versionCode sigue en 35, con versionName 4.0.0-extended.10. La compilación CI aplica el sufijo .ci y recursos sintéticos. No se usó la firma histórica ni se generó un paquete de publicación.
