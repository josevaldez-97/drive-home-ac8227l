# CODEX 2 · Code35 · Segundo incremento visual

Base de trabajo `0789a7c60a1d6bcb7f0d33871831df405085bdbb`. Base protegida `67855ae0266babb310b4bc7e8774695bd1a2fff6`. Diseño aprobado en los nodos activos 25:574, 25:704, 25:754, 25:804 y 25:848 y en las galerías históricas 35:1695, 35:1985 y 35:2298.

## Estado de la fase 4

Sobre el checkpoint integrado 5e929de, las cuatro distribuciones ya se conectan al HOME y al dibujo de zonas del estudio. La distribución normal toma las zonas nuevas y respeta el orden y los tamaños de cada perfil. La cuadrícula compartida sigue usando sus coordenadas guardadas. Media Center entrega los accesos existentes a la barra vertical. C30 Premium limita la capa opcional del vehículo a su zona central. La galería valida y renderiza los 23 degradados desde recursos Android. La importación conserva el selector de documentos.

El siguiente cuadro registra el diseño de la integración que precedió a la implementación. La modernización de las carátulas históricas se limita a componentes y preferencias que sus contenedores ya admiten.

## Diseño de la conexión

| Componente | Conexión propuesta |
|---|---|
| Posiciones HOME | En `VisualLabView.renderAppearance`, consultar `PolishedHomeLayout.widget` para las distribuciones iniciales 0, 2, 3 y 4 en modo normal. Convertir el rectángulo a x/y/ancho/alto. Cuando haya una cuadrícula compartida, posiciones guardadas o un orden personalizado, conservar `state.slot(i)`. Un preset archivado o libre devuelve null y utiliza la ruta actual. |
| Altura útil | Mantener el cálculo de escala del contenedor y usar la misma escala para las zonas y su contenido. El diseño usa coordenadas 1024×600. Para 1024×534 comprobar que el texto, los márgenes y los controles de 48 dp permanecen dentro del área útil. |
| Accesos | Obtener los accesos existentes y conservar sus callbacks. Media Center reserva la columna izquierda con `PolishedHomeLayout.shortcuts(4)`. Si la vista es `HomeAppStrip`, `verticalDock()` permite transferir los botones ya construidos a un ScrollView vertical. Reservar el final de esa columna para Apps, Vehículo y Ajustes. Los otros presets mantienen una banda inferior. |
| C30 | Centrar la imagen del vehículo dentro de `premiumVehicle()`. Mantener los controles existentes de escala, desplazamiento y recorte dentro de los límites del espacio disponible. Dejar libre la zona cuando el usuario no tenga imagen. |
| Fondos y superficies | Usar `fallbackBackground(preset)` para un fondo inicial compatible con cada composición cuyo perfil carezca de fondo explícito. Mantener la prioridad del perfil diurno/nocturno y de los fondos del usuario. Natural necesita superficies discretas con contraste legible sobre la imagen seleccionada. |
| Galería de fondos | Registrar en el catálogo integrado los 23 drawables `dh35_*`, con nombres y categorías de Figma, y resolverlos bajo demanda. Antes de habilitar el guardado comprobar cómo el checkpoint integrado valida las claves de fondo y restaurar un respaldo con los identificadores históricos. |

Las áreas ajustadas al diseño posicionan el instrumento de Sport en el centro, dejan espacio para el C30 y desplazan el GPS a la derecha en Premium, amplían multimedia y reservan una barra lateral en Media Center y despejan el centro en Natural. Composición libre conserva su arranque vacío.

## Carátulas históricas y adaptador

Los encabezados y superficies se aplican directamente en `ModularHome` para H–N. `ClassicWidgets` incorpora las superficies y límites de texto en la franja opcional A–G. La distribución completa de A–G se resuelve en `NativeDriveActivity`, archivo compartido con la integración central. G mantiene su panel propio. J mantiene sus páginas y gestos. L conserva la zona dedicada de velocidad. N mantiene Video Center y el carrusel.

Para conectar el resto de la personalización universal, representar por contenedor sus zonas y capacidades de presentación. Aplicar estilos a las vistas que ya existen y mantener acciones, orden y persistencia mediante sus propietarios actuales. A–G pueden aplicar los estilos a `ClassicWidgets` y a los componentes fijos específicos de cada carátula. H–N pueden aplicarlos a tarjetas, relojes, multimedia y carrusel según el espacio disponible. Los 21 widgets del editor se ofrecen únicamente donde exista un contenedor capaz de medirlos y ubicarlos. No copiar los 21 a una misma zona ni cambiar los identificadores. Capas y accesos se conectan mediante sus rutas respectivas. Una ampliación que requiera guardar propiedades nuevas en el esquema histórico o migrar perfiles requiere aprobación central.

## Recursos

Los 23 degradados XML reproducen las dos paradas y orientación de los nodos de Figma. Tres imágenes raster permanecen pendientes. Se conservan las rutas y el comportamiento de importación en Android y el catálogo de imágenes propias.
