---
name: driver-continuity
description: Retomar Drive Home Extended o preparar su traspaso entre PCs conservando la procedencia del código y el trabajo local. Usar para continuidad y checkpoints, no para inventariar el equipo.
---

Usar [AGENTS.md](../../../AGENTS.md) como contrato central, sin copiar sus reglas.
Leer [STATUS.md](../../../STATUS.md) y [NEXT_TASK.md](../../../NEXT_TASK.md).

Obtener el estado del checkout con `node scripts/driver.mjs status` desde la raíz
de infraestructura; para otro worktree, añadir `--repo RUTA`. El comando es de
lectura y no hace fetch. Identificar qué está publicado y qué solo existe localmente.

Para un traspaso, seguir únicamente la sección pertinente de
[continuidad entre PCs](../../../docs/CONTINUIDAD.md#traspaso-entre-computadoras).
Cerrar con fuente, evidencia disponible, bloqueo y siguiente acción; actualizar
los documentos canónicos en vez de crear otro historial o reconstruir código faltante.
