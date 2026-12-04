# Drive Home — continuidad de diseño 0.5
Actualización: 4 de diciembre de 2026. Dirección: José Valdez. Arquitectura y diseño: ChatGPT. Implementación Android: Codex.

## Estado de Android (informado por Codex)
- Base instalada: v3.6 reconciliada experimental, código 16; validación física completa pendiente.
- Último checkpoint de desarrollo: rama local `experimental/drivehome-v37-modular-development`, v3.7 modular, 188 pruebas aprobadas, ninguna omitida, lint 0 errores y 77 advertencias, firma histórica conservada. No instalado ni publicado según informe.
- La base local de partida de v3.7 era divergente (138 pruebas). La reconciliación con v3.6 sigue pendiente; no asumir equivalencia por cantidad de pruebas.
- Hardware: AC8227L, 8227L_demo, ARMv7, Android API 27, 1024x600, aproximadamente 2 GB RAM. Paquete com.ac8227l.drivehome.

## Decisiones de producto
Conservar A–G e incorporar H–N; índices 0–13. H: eliminar duplicaciones y reducir multimedia. J: no duplicar velocímetro; páginas limpias. L: menos tarjetas y multimedia compacta. N: instrumentos y multimedia proporcionados al contenido, controles claros. Accesos independientes editables en todas las carátulas. Una arquitectura compartida, una sola carátula activa. Video Center dentro de N: maqueta de video, integración Android/YouTube no demostrada; no eludir protecciones, video visible al conductor solo cuando resulte seguro y estacionado, audio disponible en marcha.

## Design Kit 0.5
- Las 14 carátulas A–N son interactivas en HTML. A–G se reinterpretaron a partir de las capturas clásicas; las capturas originales se conservan. Los fondos originales limpios deben importarse desde el respaldo privado; el fondo C30 de referencia es conceptual.
- Accesos únicos y widgets independientes por carátula, ordenables y restaurables. G/N carrusel, L velocímetro central, multimedia principal no duplicada. Iconos vectoriales ilustrativos; en Android usar los iconos de aplicaciones realmente instaladas.
- Personalización y Ajustes separados; fondos importables, color, transparencia; galería con miniaturas actualizadas. Selector gráfico de fuente en vez de control web.
- Perfil manual, registros diarios de viaje, combustible lleno/parcial, rendimiento observado, autonomía estimada, mantenimiento y respaldo JSON. Datos de prueba, no sensores ni GPS real. Video Center conserva sus dos distribuciones y controles simulados.
- Pruebas de Chromium: 14 HOME, 14 editores, accesos, fuente multimedia, video, fondos, agregación por fecha, combustible, mantenimiento, exportación/importación y relectura del almacenamiento simulado sin excepciones JS. El entorno bloquea file://; no se certificó la persistencia al reiniciar el navegador.
- No se ha cambiado el código Android ni se ha creado un APK nuevo.

## Próxima etapa en Codex
Usar el paquete visual como referencia verificable, no como WebView ni capturas usadas como controles. Preservar la rama modular y reconciliar con v3.6 cuando se disponga del bundle auténtico. Integrar pantallas nativas y reutilizar repositorios y coordinadores existentes. Confirmar historial persistente por día, cambios de fecha, interrupciones de GPS, cargas parciales y tanque lleno, estimaciones claramente identificadas, respaldo y migraciones. GPS en segundo plano configurable con ciclo de vida API 27. Multimedia mediante capacidades reales y permisos legítimos; Binder real en cuarentena. Mantener firma histórica, paquete, Jancar y configuración encontrada. No root, firmware, MCU, CANBUS, ACC, cámara ni cambios de main. Compilar y probar localmente; entregar APK, certificado, SHA-256, capturas y commits; no instalar automáticamente. Una vez reconciliada la base, respaldar datos y verificar dispositivo y firma antes de la prueba física estacionada.

## Traslado a otra PC
Copiar ZIP completo del Design Kit por USB, junto con el bundle Git de la rama v3.7 y, cuando esté disponible, el bundle v3.6 reconciliado. Los bundles Android y APK no están dentro del Design Kit. Los recursos originales y la clave histórica deben transferirse por vía privada, separada y segura; no publicar ni incluir secretos en Git. El ZIP es una entrega visual, no un instalador.
