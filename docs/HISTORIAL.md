# Historial preservado

Los repositorios locales previos eran independientes. Se conservan sus hashes y ramas sin reescribirlos:

| Rama | Commit anterior al respaldo | Contenido |
|---|---|---|
| baseline-v3.1 | 4f43b148a00cde4748b66bf33c9a9f6c28c7e1c1 | Base estable v3.1 del repositorio v3.2 |
| v3.2 | 2cdfd50fe669603f35c2827975dd09320f7923a7 | Integración OEM y regresiones API27 |
| history-v31/drivehome-v3.0 | cc5b7ef | Base v3.0 del repositorio anterior |
| history-v31/v3.1 | 46fe22e | Cajón nativo v3.1 del repositorio anterior |
| feature/drivehome-v3.2-integration | Consultar git log -1 | Consolidación de respaldo y continuidad |

`history/` contiene copias de fuentes v1.0, v1.1, v2.0, v2.0.1, v2.1, v2.2, v2.2.1 y v3.0. Se conservaron como archivos históricos; no existían commits locales de estas versiones anteriores a v3.0 y no se fabricó una secuencia retrospectiva. v3.1 y v3.2 también se recuperan desde sus ramas.

Los APK previos permanecen fuera de Git. `APK_REFERENCES.json` registra nombre, ruta relativa al proyecto original, tamaño y SHA-256; esas rutas son referencias locales y no enlaces de descarga. Para acceder a esos binarios desde otra computadora hace falta una copia privada separada.
