# CODEX 2 · Code37 · Editor universal

Integrado desde `df97f73ecfe55d9e615acb13c616b959fb9a0840` para las 19 plantillas de [arquitectura](CODE37_CONTRACTS.md). Se mantienen las vías de acceso al diseño anterior.

## Uso

Abrir Personalizar HOME mediante pulsación prolongada o Ajustes y tocar una tarjeta. Arrastrar para mover o usar la esquina inferior derecha de la selección para cambiar su tamaño. En Apariencia también se puede elegir Posición o Dimensiones y avanzar por celdas. El mismo validador rechaza solapamientos y tamaños inferiores al mínimo.

- **Widgets** ofrece 21 tipos en cinco categorías. Las cifras del catálogo son muestras estáticas. Una marca identifica los widgets presentes. Tocar uno existente lo selecciona. Para quitarlo, abrir Apariencia y elegir Quitar.
- **Apariencia** permite cambiar entre General e Individual con una tarjeta seleccionada. Sin selección abre General. La segunda lista elige la propiedad. El selector Paleta permite elegir tono, saturación, luminosidad o HEX. Heredar elimina la excepción de esa propiedad. Restablecer retira el valor general. En Acabado, Sin superficie oculta también el borde, Transparente conserva el borde y Sólida usa el 100 %. Mover Opacidad vuelve al acabado ajustable. El control del dock se traslada arriba para dejar visible el resultado. Volver recupera las demás opciones.
- **Fondos** permite elegir Fondo o Foto vehículo. Elegir abre la galería existente o la lista de fotografías disponibles. El zoom del fondo debe superar 100 % para desplazar el encuadre. La foto mantiene su propio tamaño, posición, recorte y opacidad. El importador sigue en la galería de CODEX 1.
- **Accesos** filtra el catálogo. Aplicación usa una referencia, Grupo una lista ordenada y Favoritos una lista de la composición que inicialmente lee los favoritos anteriores. El selector reutilizado de grupos aplica la lista completa. Sus estrellas internas no sustituyen la lista global de favoritos. Apps y Accesos rápidos conservan sus acciones.
- **Día/Noche** alterna el perfil en edición. Listo cierra el inspector. Deshacer recupera geometría y estilo juntos. Guardar confirma ambos perfiles y vuelve al perfil de HOME. Cancelar desecha el borrador.

## Contrato para CODEX 1

1. `LayoutEditor` mantiene un par de objetos inmutables, `DashboardLayout` y `UniversalStyle`. `DashboardRenderer` conserva las vistas por ID. Solo se sustituye la tarjeta cuya referencia de aplicación cambió. `WidgetAppearanceBinding` aplica color, fuente, grosor y tamaño a las etiquetas existentes. Los valores y acciones siguen viniendo del host.
2. `UniversalStyle.encode/decode` serializa `fields` y `links`. Las claves de aspecto son `d|n / *|id / Key` sin espacios. Un campo ausente utiliza la excepción de Code36 si existe. Un null individual indica herencia explícita. El entero cero es un valor válido, incluso para opacidad. La opacidad de superficie convierte 0–100 % a 0–255. El dock usa 0–100 y el radio 0–40 dp. Las listas de aplicaciones se validan con HomeApps.validate y se comparten entre perfiles.
3. EditorBridge reutiliza DashboardHost.profile y DashboardStore.face(). El estilo viaja en la misma instantánea que la distribución. El [contrato de persistencia](CODE37_CONTRACTS.md#persistencia-del-editor-integrado) explica el formato, la recuperación y el lector anterior.
4. Las pruebas de integración alternan alturas durante una edición HEX y comprueban que se mantienen el campo y el estilo. Verificar además el IME del emulador y de la radio.

## Evidencia

[Comparativa 1024 × 600](code37-ux/comparativa-600.png) y [comparativa 1024 × 534](code37-ux/comparativa-534.png). Izquierda Code36 RC y derecha Code37. Filas de editor, inspector y cambio de color en vivo. [Capas 600](code37-ux/layers-600.png) y [capas 534](code37-ux/layers-534.png) muestran el control de la foto sobre el renderizador activo.

Robolectric API 27 con recursos sintéticos. Pendientes en hardware el contraste real, teclado, latencia, consumo con imágenes grandes, catálogo de aplicaciones instaladas y persistencia tras corte eléctrico. Sin instalación ni firma.
