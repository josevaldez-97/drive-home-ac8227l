# Validación v0.2.0

La fuente verificable de conteos, casos, APK, tamaños, SHA-256 y capturas es [TEST_RESULTS.json](TEST_RESULTS.json), generado después de la compilación final. Las pruebas son Robolectric API27, no una ejecución en radio ni emulador.

Se probaron enlace explícito, permiso rechazado, servicio inexistente, descriptor incorrecto, pérdida del servicio, callback válido, ausencia de metadatos, limpieza de metadatos tras cambio de fuente y descarte de eventos tardíos. Un Binder local comprueba la secuencia exacta 7/5/6 y el rechazo de operaciones en hilo principal. Otro comprueba la lectura del callback y el descarte de texto/imagen.

Se comprobaron silencio, restauración y rechazo tras cambio externo; exportación real a un archivo temporal JSON, sin textos de canciones; apertura del selector de documentos; acceso al diagnóstico desde ambas carátulas; los escenarios multimedia y los ciclos de vida anteriores. El parser propio rechaza desbordamiento de coordenadas y texto que excede 64 KiB UTF-8.

Las capturas son renderizados nativos Android Canvas de Robolectric con fixtures. Se conservan los límites anteriores de la captura de diálogos: composición de contenido/decor reales y omisión de indicadores de scroll no adjuntos. No sirven para afirmar funcionamiento físico.

La firma debug de v0.1 fue verificada antes de compilar v0.2. Se conserva el certificado SHA-256 `902526dd0156874a89aa3fc6c27861316502df097930a1a74c099c9d45aaec1e`. Las APK nuevas se vuelven a verificar con apksigner para minSDK27 y se copian fuera del árbol de compilación. El certificado público, resultados de Lint, badging y hashes se incluyen en la carpeta USB; ninguna clave privada se entrega.

DeviceDebug y DeviceRelease se revisan para excluir clases/fixtures de simulación. El manifiesto no registra CATEGORY_HOME y mantiene paquetes propios. Java sin bibliotecas nativas propias permite prever compatibilidad ARMv7, pero no se ha ejecutado allí. La ausencia de INTERNET permite diagnóstico local sin conexión; gestores USB, instalador y actividades externas dependen del Android existente.

El protocolo completo de validación física está en los ocho documentos de `03_INSTRUCCIONES` de la entrega USB, con plantilla en `06_RESULTADOS_PRUEBAS_FISICAS`. Esa prueba no se ha realizado. No se utilizó ADB, no se instaló nada y no se tocaron Jancar ni los subsistemas del vehículo.
