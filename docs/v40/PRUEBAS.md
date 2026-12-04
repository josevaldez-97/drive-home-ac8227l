> Informe anterior, código18 conservado. El [cierre código19](CIERRE_Y_RECONCILIACION.md) tiene una suite completa posterior a todas las correcciones.

# Verificación local final

- Regresión API27: **198 pruebas, 0 fallos, 0 errores, 0 omitidas**, fuente
  `dd8e9b0c3832b778047afec87b3fa994ec300044` (`tests-full/`).
- Corrección posterior: permitir cuatro líneas en instrumentos para conservar
  el valor bajo títulos largos. Las **9 pruebas UI** se repitieron sobre la
  fuente final `9dcb3180acceb06999d49090c613067b4eec8629`: 0 fallos/omisiones
  (`tests-ui/`), incluidos lanzamiento de componentes desde A–N y controles HOME.
- Tras actualizar las 14 miniaturas privadas se repitió **1 prueba de galería**:
  0 fallos/omisiones (`tests-gallery/`). APK final recompilado, lint final
  **0 errores, 105 advertencias**. No se suprimieron los errores mediante baseline.
- APK: 3.555.514 bytes; paquete `com.ac8227l.drivehome`, versión local 4.0.0,
  código18, min/target27, compile34, cero bibliotecas nativas, firma v2 válida
  con certificado histórico. SHA-256 exacto en `VERIFICACION.json`.
- 71 recursos originales presentes con hashes idénticos. Galería: 14 previews
  generadas desde las Views nativas; imágenes privadas excluidas de Git.
- 22 PNG locales: 14 HOME, galería, módulos y editor/Video Center. Datos de
  prueba marcados. Render Robolectric a 1024×600; no capturas de la autorradio.
- Medición JVM de referencia: 14 HOME más PNG en4.024ms, heap351.744.256bytes;
  incluye herramientas de prueba. No es memoria/latencia medida en ARMv7.

La suite de la v3.6 reconciliada no está disponible y no se certifica por estos
resultados. Faltan reconciliación y comprobaciones físicas antes de actualizar.
