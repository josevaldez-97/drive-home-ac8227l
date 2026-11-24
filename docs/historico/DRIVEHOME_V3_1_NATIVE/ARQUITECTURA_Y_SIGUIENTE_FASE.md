> Informe histórico saneado. Su estado corresponde a su fecha; consultar ESTADO_ACTUAL.md para la situación vigente. Algunos enlaces a binarios/evidencias originales son referencias al archivo local privado y no se distribuyen.

# Drive Home3.1: migración nativa progresiva

## Cambio real

La base3.0 ya usa Java/Views/Canvas en sus seis HOME; no existe una WebView activa que migrar o conservar. No se añade una WebView por ese supuesto. Los recursos y métodos de dibujo HOME permanecen iguales.

Se sustituye el cajón construido página a página dentro de NativeDriveActivity por PagedAppDrawer (ViewGroup + OverScroller) y AppDrawerAdapter (BaseAdapter). Es una alternativa del framework compatible con API27, con adaptador, observación de datos y reciclaje real; no es el cajón3.0 renombrado ni una vista HTML.

PagedAppDrawer mide/intercepta el gesto horizontal con ViewConfiguration y VelocityTracker, cancela el toque del hijo cuando empieza el arrastre, anima el ajuste de página y ofrece acciones de accesibilidad. Mantiene hasta tres páginas en caché y un pool acotado de celdas. Al estar quieto solo la página visible está adjunta a la jerarquía. El paginador de indicadores se acota también para catálogos grandes.

AppDrawerAdapter conserva estilos A–F, rejillas de dos filas, dimensiones de iconos y tipografía. Reutiliza celdas y cancela entradas táctiles pendientes al cambiar su componente. Los iconos se obtienen por actividad y se validan los destinos mediante ComponentName y permisos antes de abrirlos.

LauncherCatalog MIT y AppRepository son el único origen de aplicaciones. El adaptador solo mantiene referencias a la lista filtrada; no consulta otro catálogo. AppRepository combina refrescos simultáneos, comparte solicitudes de iconos, evita referencias fuertes a vistas en cola y descarta resultados de generaciones antiguas tras cambios de paquetes.

Las etiquetas del cajón proceden de PackageManager; se elimina la sustitución por alias de los accesos HOME. Se mantiene la limpieza visual de la palabra OEM solicitada previamente. No se cambian los nombres ni paquetes instalados. Los accesos principales siguen Radio FM, Música, Bluetooth, Navegación y YouTube.

Se conserva FavoriteStore y su clave favorites_v3, el JSON de apariencia, GPS, fondos, asociaciones y recuperación Jancar. La vuelta desde una aplicación a una instancia existente del cajón conserva consulta/página cuando los datos permiten conservarla. HOME y Atrás mantienen la política3.0.

## Licencias

No hay dependencias nuevas de ejecución. Se conserva la adaptación MIT de Bricks en LauncherCatalog, con licencia/atribución en APK y fuentes. Los componentes nuevos son código propio sobre APIs Android; no se incorporó GPL ni código sin licencia. La documentación de APIs se usó como referencia, sin copiar una biblioteca externa.

Fuentes: [ViewGroup y cancelación de toques](https://developer.android.com/develop/ui/views/touch-and-input/gestures/viewgroup), [OverScroller](https://developer.android.com/reference/android/widget/OverScroller), [BaseAdapter](https://developer.android.com/reference/android/widget/BaseAdapter).

## Próxima fase, sin ejecutarla

1. Revisar esta entrega local y autorizar por separado cualquier instalación futura.
2. Antes de instalar, confirmar identidad de la unidad, paquete/firma, respaldo real, configuración93/46 y selección HOME vigente. El último informe de instalación3.0 dejó pendiente elegir Jancar como predeterminado; no se ha consultado ni resuelto de nuevo durante esta tarea.
3. Probar3.1 primero como aplicación normal, conservando Jancar: cajones A–F, nombres/iconos, búsqueda, favoritos, arrastre, cancelación de gestos y retorno.
4. Medir latencia táctil, fotogramas, arranque frío/caliente y PSS/RSS en la AC8227L estacionada. Las cifras JVM de esta entrega no son RAM o FPS del equipo.
5. Evaluar después mejoras de navegación/estado y accesibilidad que justifiquen las mediciones. No reescribir ni rediseñar los HOME. Elegir Drive Home como predeterminado requerirá otra autorización y recuperación física validada.

No se instaló nada, no se ejecutaron comandos sobre dispositivos y no se alteraron Jancar, firmware, MCU, CANBUS, cámara o preferencias HOME. El estado actual de la autoradio no se certifica desde estas pruebas locales.
