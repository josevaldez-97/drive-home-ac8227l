# Code36 · piloto de compositor visual

Base de trabajo Code35: `fc8eb62a5bad0ade0ce6374c65b866c8aa955857`.
Rama: `experimental/code36-grid-pilot`. Sport Dashboard toma sus posiciones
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
  vistas al cambiar posiciones y usa Canvas para pintar cuadrícula, selección
  y propuesta. `LayoutEditor` conserva hasta 24 pasos de deshacer. Guardar
  sustituye la instantánea de la sesión y Cancelar recupera la anterior.
- `WidgetStylePanel` reúne propiedades de texto, superficie y estilo. Los
  perfiles comparten geometría. El host decide cómo representar los estilos
  propios de cada instrumento y qué fondo corresponde a cada perfil.

## Contrato para integrar con CODEX 1

1. Montar `new LayoutEditor(context, host, DashboardLayout.sport())` detrás de la
   selección explícita del piloto. Usar `DashboardLayout.free()` para una
   composición libre inicialmente vacía. La actividad conserva el HOME
   histórico y sus preferencias para las demás carátulas.
2. Implementar `DashboardRenderer.Host.createWidget(placement, appearance)`
   con las vistas ya usadas en Code35: `LabSpeedView`, `LabClockView`,
   `LabMediaView`, `InstrumentCard` y los componentes de accesos. Alimentarlas
   desde los presentadores existentes. Para velocidad, pasar la representación
   actual cuando falte GPS y el cero real cuando haya lectura. El compositor
   se limita a presentar el resultado. En `releaseWidget(view)`, desregistrar
   solamente los enlaces de esa vista. El host libera el resto de su ciclo de
   vida al desmontarse.
3. `createDock()` devuelve la vista de accesos, con sus favoritos y acciones
   existentes. Usar `renderer().isEditing()` en los callbacks de producción
   que también se puedan invocar por atajos, botones físicos u otros canales.
   El renderizador intercepta eventos táctiles y excluye las vistas activas
   del foco y de accesibilidad durante la edición. El menú ofrece movimientos
   de una celda y selección alternativa.
4. `background()` devuelve una única vista de fondos, detrás del contenido.
   `showProfile(night)` actualiza el perfil en ese mismo componente. Conectar
   ahí el WallpaperRenderer coordinado con CODEX 1. Al cambiar el perfil de
   HOME desde fuera, llamar `LayoutEditor.showNight(night)`.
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
