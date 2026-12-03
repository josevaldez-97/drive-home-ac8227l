# Licencias y recursos

## Actualización v3.5

71 recursos excluidos: 52 bitmaps y 19 iconos de prueba; coincidencias 71/71 informadas por Codex, no verificadas nuevamente aquí. No confundir con 71 informes históricos. Referencia web-gdl bajo The Unlicense; conservar MIT heredada. Licencia propia y derechos visuales pendientes; APK propietario solo evidencia. [Avisos](../THIRD_PARTY_NOTICES.md) · [Respaldo](CONTINUIDAD_Y_RESPALDO.md).

---

**Antecedentes conservados:** priorizar actualización superior donde haya diferencias.

## Revisado

Se conserva completa la licencia MIT de la adaptación BricksOpenLauncher y el NOTICE original, incluido su copyright. El código propio no recibe una licencia nueva por esta tarea; su decisión sigue pendiente. Un repositorio privado puede servir de respaldo sin anunciarse como distribución de código abierto.

No se incorporó código de LibreHU, firmware, kernel, SDK Jancar o scripts de otras radios. Las referencias GPL no cambian la licencia del proyecto por estar enlazadas; tampoco autorizan reutilización sin cumplir sus condiciones.

## Exclusiones temporales

Los fondos C30, imágenes de accesos y fixtures de iconos de aplicaciones no tienen autorización de redistribución suficientemente documentada. Se excluyeron todos los PNG/JPG y otros formatos raster encontrados del árbol y de la historia candidata. No se borraron originales ni se reemplazaron imágenes en la app.

El detalle de ruta, motivo y SHA256 está en [EXCLUSIONES.json](../EXCLUSIONES.json). Copias locales completas permanecen en las entregas originales y la preparación anterior. El historial original completo está respaldado en bundles privados fuera de esta raíz.

## Consecuencia de compilación

El código mantiene referencias a esos recursos. La copia saneada no compila de manera autónoma hasta restaurar localmente los archivos exactos o resolver sus derechos. No se generaron placeholders ni se cambió funcionalidad para ocultar la limitación. No añadirlos a Git sin revisión; .gitignore evita su incorporación accidental.

## Credenciales

No se incluyen keystores, claves ADB, tokens, archivos locales del SDK, APK Jancar, música USB, firmware ni logs crudos. La contraseña estándar android del build debug no es una credencial de cuenta: no se publica la clave privada asociada. Revisar también el historial completo antes de cualquier push.
