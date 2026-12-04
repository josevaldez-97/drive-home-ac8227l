# Drive Home — cierre de diseño 0.5
4 de diciembre de 2026. Dirección José Valdez; arquitectura y diseño ChatGPT; implementación Android Codex.

El usuario da por cerrada la etapa de prototipos. Referencia: DriveHome_DesignKit_0.5.zip, SHA-256 b096a34277e3f115d4bbdbe020263ad3098d0a7fafb7f101b764e7e136f13cbe. El plan de ejecución completo está en [PROMPT_CODEX_INTEGRACION_FINAL.md](PROMPT_CODEX_INTEGRACION_FINAL.md).

## Evolución
0.1: 7 diseños nuevos navegables y 7 clásicos como referencias estáticas.
0.2: limpieza H/J/L/N, controles gráficos, accesos independientes.
0.3: Video Center, dos distribuciones simuladas.
0.4: Personalización y Ajustes separados, fondos, viajes por día, filtros y respaldo.
0.5: 14 HOME interactivos, editor de accesos e instrumentos por diseño, galería, perfil, formularios de combustible y mantenimiento, historial y respaldo. A–G reinterpretados desde capturas; fondo C30 conceptual reemplazable. La última decisión del usuario es añadir aplicaciones reales instaladas a cualquier HOME mediante selector Android, con iconos originales, no limitarse a accesos predefinidos. Esta función se implementará en Codex directamente, no en HTML.

## Verificación local informada del prototipo 0.5
Chromium: 14 HOME y editores; accesos y widgets sin duplicados iniciales, carrusel G/N, fuente contextual y controles simulados, Video Center y retorno, fondos individuales/globales/importados, viajes de dos fechas con agregación, combustible lleno/parcial/lleno (100 km / 10 L), mantenimiento, respaldo JSON y relectura de almacenamiento simulado sin excepciones JS. file:// y HTTP local bloqueados en entorno de pruebas; persistencia real tras reiniciar navegador pendiente. No GPS, Jancar ni reproducción real. No APK nueva. La validación Android y física no se deduce de estas pruebas.

## Estado Android
v3.6 reconciliada experimental instalada según informe, 167 pruebas; v3.7 modular local, 188 pruebas, lint 0 errores y 77 advertencias, base divergente; reconciliación pendiente. Preservar ambas ramas y recuperar bundles auténticos. No afirmar que el código Android local está publicado. No tocar main. Firma histórica, Jancar y configuración real conservados.

## Traslado y publicación
El archivo ZIP completo y sus referencias se llevan por USB. Recursos originales privados, claves y bundles Android por vía privada separada. La presente rama contiene documentación y especificaciones; el HTML, las miniaturas y los recursos gráficos completos aún no se han transferido por el conector. Un script local de publicación permite copiar los recursos de demostración autorizados a docs/designkit/0.5 sin publicar capturas originales privadas, tras revisión y confirmación. No confundir con rama de desarrollo.
