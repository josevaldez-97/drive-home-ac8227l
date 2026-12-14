# Code37 · Ajuste visual del editor

Base `058e4e5a6e23f09f0d33fa372c023d603ae2c80d`. Se conserva la versión de Code37.

## Capturas

Robolectric API 27, recursos CI. Antes corresponde al inspector de la candidata original. Después muestra el mismo tablero con la velocidad de prueba de 0 km/h. La última columna muestra el contenido de la galería. La hora varía entre ejecuciones.

| Pantalla | Antes | Después | Modelos | Tono | Fondos |
|---|---|---|---|---|---|
| 1024×534 | [Inspector](../code37-integration/captures/inspector-534.png) | [Inspector](inspector-534.png) | [Velocidad](models-534.png) | [Color](hue-534.png) | [Tecnología](shelf-534.png) |
| 1024×600 | [Inspector](../code37-integration/captures/inspector-600.png) | [Inspector](inspector-600.png) | [Velocidad](models-600.png) | [Color](hue-600.png) | [Tecnología](shelf-600.png) |

## Contratos de integración

- Coordinación con CODEX 1. José autorizó ampliar únicamente los valores de STYLE en UniversalStyle.valid. Integrar ese cambio junto con los renderizadores. No cambia el esquema ni la lista histórica de SpeedStyleCatalog, DashboardStore o las posiciones anteriores. Un binario anterior puede rechazar los nuevos IDs al leer una configuración. Conservar antes un respaldo compatible para regresar a la base.
- Cada miniatura cambia solo STYLE en el perfil seleccionado. Heredar y Deshacer conservan la fuente, opacidad, colores y geometría. Se mantienen las excepciones de cada widget. El control especial de G conserva su presentación propia.

| Widget | Modelos e identificadores |
|---|---|
| Velocidad | Digital 8, Circular 7, Deportivo 4, Barra horizontal 3, Doble arco 1, Minimalista 9 |
| Reloj | Con fecha 0, Solo hora 1, Espaciado 2, Analógico 3, Deportivo 4, Minimalista 5 |
| Multimedia | Minimalista 1, Horizontal 2, Con carátula 3, Completo 0, Deportivo 5, Transparente 7, Radio FM 4. El 6 queda reservado a la vista automática anterior. |

El reloj analógico conserva la hora digital y muestra la esfera si cabe. Transparente oculta la superficie sin borrar el color ni la opacidad guardados. La vista con carátula depende de una imagen real y del espacio disponible.

- Reasignar usa EditorBridge.edit para aplicación, grupo y favoritos. La referencia se conserva mientras el usuario no confirme el cambio. La presentación horizontal usa una fila con al menos 260 dp de ancho útil en tarjetas bajas y vuelve a apilar los controles al faltar espacio.
- ImageControls abre WallpaperShelf para el fondo del compositor. La foto y el acceso a importados y favoritos siguen usando los componentes anteriores. Se mantienen los sólidos plain y dh35_negro_puro en Colores sólidos. El selector de fotos histórico permanece intacto.

## Recursos pendientes de coordinación

Hay 29 fondos disponibles en 36 plazas. Las cinco reservas de Automotriz y dos de Deportivo y texturas están deshabilitadas y carecen de ID persistible. Conservar los archivos autorizados en el circuito privado. Propuesta de entrega WebP 1024×600 con miniatura 256×150, nombres dh37_auto_02 a dh37_auto_06 y dh37_sport_05 a dh37_sport_06, sufijo _thumb para miniaturas. Coordinar con CODEX 1 su resolución y validación antes de activar las plazas. Verificar en dispositivo el gesto de color, el contraste diurno, la respuesta del selector de apps y la carátula con reproducción real.
