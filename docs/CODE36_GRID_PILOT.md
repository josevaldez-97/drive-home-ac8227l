# Code36 · piloto de compositor visual

Base de trabajo Code35: `fc8eb62a5bad0ade0ce6374c65b866c8aa955857`.
Rama: `experimental/code36-grid-pilot`. Checkpoint inicial publicado:
`ff93721aeb27d865d979b9453f3065764588abb5`. Sport Dashboard toma sus posiciones
iniciales de la autorización para el nodo Figma 25:574. La posición derecha
contiene «Viaje de hoy» según la autorización. El host usa un degradado de
Code35 como muestra mientras se integra el fondo con CODEX 1.

## Modelo y renderizado

- `DashboardLayout` y `WidgetPlacement` guardan instantáneas de la composición,
  identidad, tipo, zona y apariencia independiente por perfil. `WidgetRegistry`
  usa los 21 identificadores del catálogo existente. El piloto admite una
  instancia de cada tipo.
- `DashboardGrid` convierte 12×6 celdas a rectángulos medidos con la densidad
  efectiva. La cabecera y el dock quedan fuera. `GridOccupancy` comprueba
  colisiones por fila sin mover a los vecinos. El editor comprueba también los
  mínimos físicos del tipo al añadir, mover o redimensionar.
- `DashboardRenderer` usa la misma jerarquía para HOME y edición. Mantiene las
  vistas al cambiar posiciones. Durante el gesto mueve o redimensiona la vista
  existente al pasar a otra celda válida. Una propuesta inválida muestra la
  señal en rojo y restaura la última posición aceptada del borrador.
  `LayoutEditor` conserva hasta 24 pasos de deshacer. Guardar sustituye
  la instantánea de la sesión y Cancelar recupera la anterior.
- `WidgetStylePanel` ocupa el espacio del dock durante la edición para dejar
  los widgets visibles. Aplica cada valor válido al borrador en el momento.
  Los campos incompletos conservan su último valor válido. `Listo` cierra el
  panel y `Guardar` confirma la sesión.
- `WidgetAppearanceBinding` modifica la misma superficie y los mismos rótulos,
  conservando sus valores originales para Deshacer y Cancelar. El estilo
  cambia el dibujo del velocímetro o la presentación multimedia en la vista
  existente. Los perfiles comparten geometría.

## Contrato para integrar con CODEX 1

Referencia: `7663df9ae5a850d5f089b20af959722961282083`, en
`experimental/code36-foundation`. Ver `docs/CODE36_FOUNDATION.md` en esa
revisión. La rama del piloto conserva Code35 como base.

1. Montar `new LayoutEditor(context, host, DashboardLayout.sport())` detrás de la
   selección explícita del piloto. Usar `DashboardLayout.free()` para una
   composición libre inicialmente vacía. La actividad conserva el HOME
   histórico y sus preferencias para las demás carátulas.
2. Medir el piloto desde el rectángulo útil de `VisualLabView.viewport()`.
   `DashboardRenderer` calcula dentro de él cabecera, dock y celdas.
   `DashboardRenderer.Host.createWidget(placement)` entrega una vista con su
   apariencia inicial. Conectar `VisualLabView.Host.instrument()` para el
   velocímetro e instrumentos, `media()` para multimedia y
   `appTile()` / `appGrid()` para accesos. Usar el reloj existente para el
   reloj del piloto. Para velocidad, pasar la lectura que ya entrega el
   presentador, incluyendo el indicador de ausencia de datos y el cero real.
3. Usar `VisualLabView.Host.begin()` al montar el puente. El propietario sigue
   actualizando las vistas ya creadas. Para las vistas registradas en las
   listas de `VisualLabPresenter`, acordar una baja individual que conecte
   con `releaseWidget(view)` cuando el usuario quite un widget. `createDock()`
   puede delegar a `Host.shortcuts(preset)`. Combinar
   `renderer().isEditing()` con la validación de vista actual y época de
   navegación existente. El editor bloquea el toque, foco y accesibilidad
   de los controles funcionales mientras edita.
4. `background()` devuelve un único fondo de tamaño completo. Inicializarlo
   desde `VisualLabView.Host.backdrop(state, night, explicitNight)`.
   `showProfile(night)` notifica el perfil inicial y los cambios de perfil.
   En el adaptador coordinado, reaplicar a la misma instancia el
   `WallpaperRenderer.Spec` que resuelva el propietario mediante `bind(spec)`.
   La resolución de ese Spec debe reutilizar la lógica de Foundation de
   herencia, degradado y disponibilidad, incluidos los casos con superficie
   degradada. El piloto no necesita acceder a imágenes, caché ni importador.
   Al cambiar el perfil de HOME desde fuera, llamar `LayoutEditor.showNight(night)`.
5. Acordar antes cómo almacenar una nueva composición. La API de sesión expone
   `home()` después de `save()`; durante la edición se usa `draft()`. Al
   interrumpir un gesto se usa `renderer().cancelTouch()`. Para salir sin
   guardar se llama `cancel()`. El host temporal no lee ni escribe
   preferencias de producción y pierde la edición de sesión al recrearse.

El host en `DashboardPilotTest` monta vistas reales con datos de prueba.
Las capturas vienen de Robolectric API 27. Las acciones se prueban con
callbacks controlados, sin invocar aplicaciones OEM. Las 19 carátulas,
la persistencia, el adaptador de producción y la validación física quedan
para incrementos posteriores. El objetivo de rendimiento de p95 ≤ 32 ms
durante arrastre requiere medir la autoradio.
