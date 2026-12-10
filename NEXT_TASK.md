# Siguiente tarea: recuperar Code30 original

## Punto de partida

Code29 publicado: `3ea45c4`. Visual Lab publicado y terminado: `32768e0`.
La reorganización documental vive en `docs/drivehome-continuity-20261210`;
no autoriza fusionarla automáticamente en otras ramas ni modificar main.

## En la segunda PC

1. Localizar el checkout original de Code30 y registrar rama, HEAD, base, estado
   del índice y cambios sin commit. No crear una implementación sustituta.
2. Identificar TripService, GpsTracker, Trip, FuelLog, selector de fecha y los
   resultados de pruebas/compilación realmente disponibles; no darlos por cerrados.
3. Conservar commits, diffs y archivos sin seguimiento. Un bundle no incluye
   cambios sin commit, archivos ignorados o recursos privados.
4. Preparar el traspaso verificable descrito en
   [continuidad entre PCs](docs/CONTINUIDAD.md#traspaso-entre-computadoras),
   manteniendo firma, recursos y credenciales fuera de GitHub.

## Cierre esperado

Fuente original recuperada con procedencia y hashes; lista explícita de cambios
y pendientes; evidencia disponible separada de pruebas todavía no realizadas.
Después se planifican pruebas finales, selector de fecha y publicación de Code30
según el estado recuperado. Code31 requiere una tarea posterior.

Hasta disponer de esa fuente, preservar los worktrees y no reconstruir Code30,
integrar ramas, generar APK ni repetir la limpieza del equipo.
