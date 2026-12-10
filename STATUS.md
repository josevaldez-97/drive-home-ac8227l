# Estado vigente — 10/12/2026

| Frente | Estado y referencia |
|---|---|
| Code28 | Referencia física según el propietario; no se consultó la instalación actual |
| Code29 | Publicado: `3ea45c41b7e74f2ff3179d55ef2838d3ad01cd7d`, rama `experimental/drivehome-visual-personalization` |
| Code30 | Desarrollado en la segunda PC; recuperación original pendiente. No reconstruir |
| Visual Lab | Terminado y publicado: `32768e00aa1df0546e0e3c4e093bb5ac702081b1`, rama `experimental/drivehome-visual-lab` |
| Code31 | Integración funcional y visual futura; no iniciada en esta fase |
| Infraestructura compartida | Ocho Skills verificadas en Codex/Copilot; Serena y ADB MCP instalados y probados con límites; Context7 remoto y JADX vía Craft operativos. Ver [guía](docs/INFRAESTRUCTURA.md) |
| Limpieza de PC principal | Cerrada: 705 archivos eliminados, 2,35 GiB netos recuperados. No repetir |

## Evidencia y límites

- Code29 registró 288 pruebas aprobadas y lint sin errores, con 105 advertencias.
  [Checkpoint publicado](https://github.com/josevaldez-97/drive-home-ac8227l/blob/3ea45c41b7e74f2ff3179d55ef2838d3ad01cd7d/NEXT_TASK.md).
- Visual Lab registró 293 pruebas, 36 suites y lint sin errores, con 112 advertencias.
  [Verificación publicada](https://github.com/josevaldez-97/drive-home-ac8227l/blob/32768e00aa1df0546e0e3c4e093bb5ac702081b1/docs/visual-lab/VERIFICACION.md).
- Son resultados de sus entregas originales; no se repitieron durante esta fase
  documental y no demuestran validación física de sensores o IMedia.
- El SHA-256 y la firma deben corresponder al APK concreto; un versionCode no
  identifica por sí solo el contenido ni su procedencia.

## Trabajo local protegido

En PC principal, integral mantiene HEAD `26b62a2`, dos commits locales propios
y cambios pendientes; su referencia remota almacenada indica cuatro commits detrás.
Virtual-lab conserva once entradas sin seguimiento. V37 conserva investigación de
volumen preparada en el índice. Visual Lab está limpio en `32768e0`.
Estos trabajos no se incorporan ni se sobrescriben en la rama documental.
