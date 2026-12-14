# CODEX 2 · Code37 · Editor universal

Base protegida `7f31ba8d1d453c474ffa7248e4242abda9cc3d9a`. Rama `experimental/code37-universal-editor`. Se mantiene la entrada de Code36 en Sport Dashboard y Composición libre. La activación de otras plantillas corresponde a CODEX 1.

## Uso

Seleccionar Editar y tocar una tarjeta. Arrastrar para mover o usar la esquina inferior derecha de la selección para cambiar su tamaño. En Apariencia también se puede elegir Posición o Dimensiones y avanzar por celdas. El mismo validador rechaza solapamientos y tamaños inferiores al mínimo.

- **Widgets** ofrece 21 tipos en cinco categorías. Las cifras del catálogo son muestras estáticas. Una marca identifica los widgets presentes. Tocar uno existente lo selecciona. Para quitarlo, abrir Apariencia y elegir Quitar.
- **Apariencia** permite cambiar entre General e Individual con una tarjeta seleccionada. Sin selección abre General. La segunda lista elige la propiedad. El selector Paleta permite elegir tono, saturación, luminosidad o HEX. Heredar elimina la excepción de esa propiedad. Restablecer retira el valor general. En Acabado, Sin superficie oculta también el borde, Transparente conserva el borde y Sólida usa el 100 %. Mover Opacidad vuelve al acabado ajustable. El control del dock se traslada arriba para dejar visible el resultado. Volver recupera las demás opciones.
- **Fondos** permite elegir Fondo o Foto vehículo. Elegir abre la galería existente o la lista de fotografías disponibles. El zoom del fondo debe superar 100 % para desplazar el encuadre. La foto mantiene su propio tamaño, posición, recorte y opacidad. El importador sigue en la galería de CODEX 1.
- **Accesos** filtra el catálogo. Aplicación usa una referencia, Grupo una lista ordenada y Favoritos una lista de la composición que inicialmente lee los favoritos anteriores. El selector reutilizado de grupos aplica la lista completa. Sus estrellas internas no sustituyen la lista global de favoritos. Apps y Accesos rápidos conservan sus acciones.
- **Día/Noche** alterna el perfil en edición. Listo cierra el inspector. Deshacer recupera geometría y estilo juntos. Guardar confirma ambos perfiles y vuelve al perfil de HOME. Cancelar desecha el borrador.

## Contrato para CODEX 1

1. `LayoutEditor` mantiene un par de objetos inmutables, `DashboardLayout` y `UniversalStyle`. `DashboardRenderer` conserva las vistas por ID. Solo se sustituye la tarjeta cuya referencia de aplicación cambió. `WidgetAppearanceBinding` aplica color, fuente, grosor y tamaño a las etiquetas existentes. Los valores y acciones siguen viniendo del host.
2. `UniversalStyle.encode/decode` serializa `fields` y `links`. Las claves de aspecto son `d|n / *|id / Key` sin espacios. Un campo ausente utiliza la excepción de Code36 si existe. Un null individual indica herencia explícita. El entero cero es un valor válido, incluso para opacidad. La opacidad de superficie convierte 0–100 % a 0–255. El dock usa 0–100 y el radio 0–40 dp. Las listas de aplicaciones se validan con HomeApps.validate y se comparten entre perfiles.
3. `EditorBridge` aísla el almacenamiento auxiliar de esta rama. No cambia el esquema estricto de `dashboard_v1`. En el host Code36 usa `editor_visual_v1`, clave `face_<preset>`, con la composición canónica en `source` y la extensión en `style`. Solo carga si coincide la fuente. Si el host rechaza Guardar, intenta reponer la extensión anterior. Las dos escrituras no son atómicas ante corte de energía.
4. **Antes de integrar y distribuir**, CODEX 1 debe incorporar la extensión al guardado, exportación, importación, copia, restauración e historial A3/A4 del compositor. Hoy una copia externa solo transporta el esquema Code36. Un cambio exclusivamente visual no invalida el historial externo de Code36. Un diseño idéntico restaurado podría volver a asociarse a sus ajustes locales. Sustituir el adaptador temporal por una transacción del host y proporcionar un identificador estable de plantilla en lugar de resolver el título de las dos composiciones actuales.
5. `EditorBridge.images` necesita la misma resolución de perfil que DashboardHost. Centralizarla en el host al integrar. `ImageControls` emite DashboardStore.image al borrador y la ruta normal showImages reutiliza WallpaperRenderer y VehiclePhotoLayer. La galería y los decodificadores permanecen intactos.
6. La Activity de Code36 puede reemplazar HOME al cambiar el tamaño de la ventana. Coordinar con navegación la conservación del borrador ante ese evento y comprobar el teclado HEX en la radio. Los ensayos fijan cada resolución antes de interactuar.

## Evidencia

[Comparativa 1024 × 600](code37-ux/comparativa-600.png) y [comparativa 1024 × 534](code37-ux/comparativa-534.png). Izquierda Code36 RC y derecha Code37. Filas de editor, inspector y cambio de color en vivo. [Capas 600](code37-ux/layers-600.png) y [capas 534](code37-ux/layers-534.png) muestran el control de la foto sobre el renderizador activo.

Robolectric API 27 con recursos sintéticos. Pendientes en hardware el contraste real, teclado, latencia, consumo con imágenes grandes, catálogo de aplicaciones instaladas y persistencia tras corte eléctrico. Sin instalación ni firma.
