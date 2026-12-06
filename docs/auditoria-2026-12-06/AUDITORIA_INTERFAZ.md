# Interfaz y rendimiento estático
NativeDriveActivity construye Android Views programáticamente y usa setContentView(root). Los recursos res contienen temas, cadenas, colores y drawables de controles; no hay pantallas XML de layout en esta base.
NativeDriveActivity realiza root.removeAllViews al cambiar pantalla. MediaPanel.render ejecuta body.removeAllViews en cada cambio observado y reconstruye botones y controles. UniversalMediaTile conserva vistas, pero crea MediaGlyph en cada update. Son candidatos a reducir trabajo, no mediciones de jank.
VehiclePanel ya fue corregido en código23 para reutilizar vistas según el informe histórico. Conservar esa mejora.
La mezcla de lógica de servicio y presentación es especialmente visible en MediaPanel y NativeDriveActivity. La apariencia de formulario no demuestra HTML.
Los recortes, desplazamiento, densidad real, contraste y sobrecarga requieren inspección visual en pantalla física. La revisión actual no acredita que todos los diseños A–N quepan correctamente.
Medir arranque frío/caliente, tiempo de cajón y cambio de diseño, PSS total, memoria gráfica/nativa, CPU, frames lentos y listeners después de navegación repetida. Registrar diez muestras comparables por escenario, mediana y p95, temperatura y procesos activos. La muestra histórica PSS 42,45 MiB de v3.2 no constituye una línea base actual.
