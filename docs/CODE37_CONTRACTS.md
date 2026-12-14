# Code37 · contrato compartido con Codex 2

Base protegida `7f31ba8d1d453c474ffa7248e4242abda9cc3d9a`. La rama de arquitectura conserva la API del editor. Las carátulas modernas mantienen 0, 2, 3, 4 y 5. El 1 sigue archivado. Las históricas conservan los índices 0–13 de ConfigStore y usan 100 + índice únicamente dentro del compositor. DashboardTemplates centraliza la conversión.

- DashboardLayout y DashboardStore entregan instantáneas de 12 × 6 con los 21 tipos ya registrados. La geometría es común y los estilos e imágenes se resuelven por perfil.
- VisualLabView monta LayoutEditor con la plantilla y perfil solicitados. DashboardHost usa los datos, acciones y capas de imagen existentes. Guardar confirma la carátula editada y Cancelar descarta el borrador.
- El editor conserva beginEditing(), draft(), renderer(), cancel(), save(), editNight() y editImages(). HOME necesita ocultar la cabecera de título y la barra de edición fuera de la sesión. VisualLabView llama a LayoutEditor.homeControls(false). DashboardRenderer.homeTitle(false) oculta el título incluso después de Guardar o Cancelar. La barra de edición administra su propio estado durante el uso del inspector.
- Los editores anteriores continúan disponibles para volver al diseño guardado. No abrir suscripciones de GPS o multimedia desde los widgets.

## Navegación y almacenamiento

`DashboardTemplates.active(context, theme)` resuelve primero el HOME moderno guardado y, cuando vale −1, la histórica. El 1 archivado conserva su lector. El cambio de selección en la galería requiere Guardar. Personalizar HOME y la pulsación prolongada usan la selección aplicada, incluso si hay otra tarjeta seleccionada en el borrador. Opciones de una tarjeta edita explícitamente esa tarjeta sin cambiar el HOME. En una carátula moderna se elige Personalizar HOME en el menú de pulsación prolongada.

`NativeDriveActivity.editFace(face, night)` abre el editor común. El perfil no se deduce de la carátula que se estaba previsualizando. Una sesión mantiene su propietario hasta que termina la devolución al HOME o a Ajustes. La carga del inventario y los cambios de tamaño no deben reconstruir HOME entre Guardar y ese retorno. La galería ofrece día y noche por separado.

`DashboardStore.editable()` lee la cuadrícula existente o adapta el diseño anterior antes de la primera activación. `save(layout, true)` confirma activación y diseño en una edición de preferencias. Cancelar no escribe. El cambio de modo conserva la cuadrícula dormida. Volver al diseño anterior recupera el lector original. La opción Anterior da acceso al editor antiguo. Un diseño antiguo modificado después de guardar la cuadrícula no la sobrescribe.

`copyTemplateTo` duplica la cuadrícula del modo activo. Conserva estilos por perfil y referencias de imagen explícitas. Los accesos, páginas, controles nativos e imágenes heredadas siguen perteneciendo al destino. La copia activa el compositor de destino y admite Deshacer. Se rechazan datos dañados y la copia sobre sí misma. Restaurar y Deshacer se dirigen al modo activo de esa tarjeta. Se conservan los límites de validación y el historial acotado de Code36.

`DashboardBackup` acepta el par 2 y 5 de Code36 o las 19 entradas exactas. Los respaldos sin dashboard siguen la ruta anterior. Las estrellas de A–N usan `favorite_composition_100` a `favorite_composition_113` en las preferencias visuales. Las modernas mantienen sus claves. El respaldo visual contiene referencias, no transporta archivos de imagen, aplicaciones ni la configuración funcional. Hay que conservar los recursos locales y el respaldo histórico por separado. No se garantiza que una versión anterior lea el formato ampliado.

## Contrato de presentación

| Carátula | Contenido enlazado | Comprobación local |
|---|---|---|
| A y H | apps usa HomeAppGrid dentro de TemplatePanel | Medida y captura |
| C | Aplicaciones abre el PagedAppDrawer original | 45 entradas locales, tres páginas y salto a la última |
| G | media monta los controles G originales y mantiene el selector de fuente | Presencia de controles y comparación de callbacks |
| J | apps aloja las páginas de ModularHome | Avance a instrumentos y regreso |
| N | apps aloja carrusel y Video Center | Botones de avance y retroceso y presencia de Video Center |
| Media Center moderna | apps aloja HomeAppStrip.verticalDock | Vista lateral montada |
| Sport y Libre | Distribuciones originales de Code36 | Persistencia y edición |

Los bloques especiales pertenecen al tipo indicado en cada plantilla. Quitar ese widget oculta su contenido y volver a añadirlo lo recupera. No se crea un tipo 22. DashboardHost debe liberar los enlaces al retirar widgets. El dock conserva las cuatro áreas aunque se retire apps.

## Límites para la integración visual

- Se integró el editor de Codex 2 con una API de visibilidad explícita. El editor recibe un perfil inicial y la capa de presentación recibe la clave estable mediante DashboardStore.face().
- Los bloques nativos se ajustan proporcionalmente. DashboardTemplates.fitsPanel restringe las nuevas colocaciones y copias. TemplatePanel reserva espacio táctil antes de aplicar la transformación. Las copias incompatibles se rechazan sin sustituir el destino. Las cuadrículas antiguas siguen siendo legibles. Validar legibilidad, gestos y objetivos táctiles al reducir G, J y N en una radio detenida. El selector de estilo multimedia genérico no redibuja los controles nativos de G.
- La proyección conserva cuadrículas modernas, orden de instrumentos históricos donde hay espacio, preferencias de imagen y varios atributos por widget. El ajuste de píxeles, tipografía, estilos especiales y todas las combinaciones anteriores no tienen equivalencia visual certificada. No retirar lectores ni editores originales. Si no existe una referencia explícita, las históricas usan la lista y los favoritos de esa carátula.
- Las miniaturas privadas A–N se utilizan en el modo histórico cuando están disponibles. Las vistas esquemáticas representan la cuadrícula sin montar 19 árboles HOME. Comprobar en Windows con imágenes y miniaturas reales.


## Persistencia del editor integrado

- DashboardLayout.styled incorpora UniversalStyle a la instantánea inmutable. LayoutEditor.save envía un solo objeto a DashboardHost.save. El identificador procede de DashboardStore.face(). EditorBridge carece de escrituras y obtiene la imagen del mismo DashboardHost.profile que usa HOME. El cambio de tamaño conserva la instancia, el foco del campo HEX y el borrador.
- En dashboard_v1 el formato 1 se conserva cuando el estilo está vacío. El formato 2 añade style con fields y links. Las claves se ordenan para comparar instantáneas. Un campo ausente respeta el valor anterior, un null individual hereda y cero es explícito. Las referencias de app, grupo y favoritos se validan y son comunes a ambos perfiles.
- Guardar confirma distribución, estilo, referencias, activación e invalidación de historial en una sola edición. Cada entrada de Deshacer compara el resultado exacto antes de reponer el estado anterior. Se mantiene el lector de editor_visual_v1 para Sport y Libre si coincide la fuente. La marca integrated evita reactivar un estilo antiguo al restaurar. No se borra el archivo del prototipo.
- Si falla commit, se repone la vista en memoria de los valores anteriores. Al importar un respaldo entre dos archivos, el primer commit registra restore_pending_v2 y los valores anteriores de claves permitidas. El segundo guarda el recibo dashboard_receipt_v2 junto con las preferencias visuales. La siguiente apertura revierte si falta el recibo coincidente o termina la limpieza si existe. Las pruebas simulan ambos estados. No equivalen a cortar físicamente la alimentación.
- El esquema de respaldo mantiene el límite de 196608 caracteres. Si se excede o no se puede validar el origen, la interfaz conserva el portapapeles. Una copia de la cuadrícula no instala aplicaciones ni transporta los archivos de imagen.
## Code37 · ajustes funcionales

- En Ajustes → Aplicaciones → Barra inferior, desmarcar y volver a marcar añade al final. La selección guardada se aplica al volver al HOME. Una pulsación larga en el espacio libre abre Personalizar HOME o Ajustes. En el compositor, `dashboard_v1/dock_<face>` ausente conserva la barra original y una cadena vacía la oculta. El respaldo admite el campo opcional `dock` y valida orden e identificadores. La barra es propia del destino, independiente de la cuadrícula. Los diseños históricos sin compositor mantienen su navegación original.
- En Ajustes → Multimedia se elige un lanzador del inventario. `home_media_ui/music` prevalece sobre la asociación anterior de música. Es una preferencia local, fuera del respaldo visual. El toque principal usa `HomeMedia.open` y `openWidgetMedia`. CODEX 2 debe conservar esos enlaces en LabMediaView, CompactMediaTile y UniversalMediaTile, además de `HomeMedia.heading` para el rótulo. No enviar órdenes de transporte al abrir.
- En Ajustes → Apariencia se puede importar sin cambiar el fondo. Los píxeles transparentes se conservan en PNG. En ImageControls, `vehicleImage` o `vehiclePhoto` identifica la capa independiente del perfil. Solo fondo conserva la referencia con `vehicleAlpha=0`. Para mostrarla de nuevo, subir la opacidad. Quitar capa borra la referencia del borrador. El fondo nunca selecciona una foto. Conservar el diálogo de elección en la integración del inspector.
- C37-001. La cuadrícula Sport tiene multimedia 4×2 y G necesita 8×6. La propuesta de DashboardStore redistribuye el resto en cuatro columnas, conserva estilos y perfiles y vuelve a validar antes de confirmar. Si no cabe o el estado cambia, no escribe. Deshacer usa el historial existente.
- Sin cambios en LayoutEditor, WidgetStylePanel, DashboardRenderer ni modelos. Al ocultar el dock se conserva el espacio de la cuadrícula. Las imágenes JPEG antiguas no recuperan transparencia perdida. Reimportar el original con alfa.
