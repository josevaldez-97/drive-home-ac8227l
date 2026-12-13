# Code36 · estabilidad de las configuraciones visuales

Rama `experimental/code36-stability-final` desde `f6ca3242fa69f3b72a070bf33fd9049b7850e7b3`. Complementa los [contratos de la fase 2](CODE36_INTEGRATION.md).

## Respaldo y recuperación

En Ajustes, **Distribuciones y favoritos** copia o restaura el JSON visual. El esquema raíz sigue en 1. El objeto opcional `dashboard_v1` contiene exactamente las claves `2` y `5`. Cada una incluye un booleano `enabled` y la cadena canónica `layout` del compositor, también para el diseño inactivo. Se conservan las celdas, dimensiones, estilos, perfiles y referencias de fondo y vehículo. Los valores heredados siguen las reglas del perfil anterior. No se copian bytes de imagen ni el historial de deshacer.

Antes de restaurar en otro dispositivo deben existir los archivos importados con los mismos identificadores locales. Un archivo ausente, una composición inválida o un tipo incorrecto cancela la operación antes de escribir. Se admiten hasta 196 608 caracteres. Los respaldos antiguos de cinco o seis carátulas sin el bloque opcional dejan intacto el compositor.

Se validan ambos almacenes antes de confirmar. Se intenta revertir si una escritura falla. Android no garantiza una transacción entre los dos archivos de preferencias ante un corte de corriente. La importación de Code36 descarta el historial de operaciones Code36 anterior para evitar recuperar una sesión ajena.

## Selección y operaciones

- En **Carátulas y composiciones → Opciones** o en el estudio de Sport Dashboard y Composición libre, elegir **Usar compositor Code36** o **Volver al diseño anterior**. En el estudio se confirma el descarte del borrador pendiente.
- Restaurar Code36 recupera el diseño de fábrica de esa carátula con ambos perfiles. Los datos del diseño anterior quedan disponibles.
- Duplicar Code36 copia el estado guardado a la otra carátula compatible. El diálogo identifica el destino y avisa que se activará. Los accesos y valores heredados siguen perteneciendo al destino. Una copia del diseño anterior hacia un compositor activo se bloquea hasta cambiarlo explícitamente.
- **Deshacer copia o restauración** opera en la carátula de destino. Cada clave local `history_2` o `history_5` admite ocho operaciones y recupera tanto la distribución como la activación previa. El deshacer de movimientos dentro del editor continúa siendo independiente.

## Imágenes y auditoría

WallpaperRenderer conserva el último contenido válido y su encuadre durante la carga de otra fuente. Una respuesta antigua, nula o reciclada no sustituye la imagen visible. Un fondo sólido, un degradado disponible o quitar la foto se aplica de inmediato. Las miniaturas recicladas se limpian para no identificar una opción con otra. VehiclePhotoLayer comparte el mismo renderer para las fotos de serie y las importadas. Se mantiene el trabajador de decodificación y la caché de 8 MiB por actividad.

La salvaguarda de Code36 fija con SHA-256 los archivos VisualLabBackup, DashboardBackup y DashboardStore y el método compositionOptions. Fuera de ese método conserva las comparaciones anteriores de la actividad. Revisar el diff antes de actualizar cualquiera de estas huellas. No se necesitan cambios en LayoutEditor, DashboardRenderer ni WidgetStylePanel.

La suite offline usa recursos sintéticos y Robolectric API 27. En AC8227L queda comprobar destellos al alternar fotografías grandes, presión de memoria, reinicio real y recuperación desde el portapapeles con los recursos privados. No instalar la variante CI.
