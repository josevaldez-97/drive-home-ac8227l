# Development Kit · Fase 2

Base `462cd189e33d6a60061eb880e682a8f7c7552b3f` de `docs/drivehome-development-kit`. La revisión se hizo en un checkout independiente de Cloud, en la rama `docs/drivehome-development-kit-phase2`, con Codex CLI `0.172.0-alpha.2` y Node `24.22.3`. El checkpoint de esta entrega corresponde al commit que contiene este informe y se obtiene con `git rev-parse HEAD` en esa rama.

## Reconocimiento de Codex

- `codex app-server`, método `skills/list` con `forceReload`, devolvió seis skills habilitadas con alcance `repo`, rutas del checkout e interfaces reconocidas. El checkout anterior sin el kit devolvió cero y la API informó cero errores en ambos.
- `codex debug prompt-input` incluyó `drivehome-audit`, `drivehome-build`, `drivehome-context`, `drivehome-handoff`, `drivehome-recovery` y `drivehome-visual` en el contexto del modelo. El control sin el kit incluyó cero.
- La instalación de Cloud necesita escribir el estado local del CLI. Tras un fallo por perfil de solo lectura, las pruebas nativas se ejecutaron con el checkout de solo lectura, estado temporal y red deshabilitada. Las seis estructuras publicadas son compatibles con esta versión. Las pruebas cubren descubrimiento y contexto visible, sin ejecución mediante inferencia ni validación de selección automática.

## Scripts y pruebas

| Archivo | Propósito |
| --- | --- |
| `kit-context.mjs` | `check` valida la estructura que usa este kit. `context` devuelve la revisión y el procedimiento de la única skill solicitada. |
| `kit-context.test.mjs` | Prueba las seis selecciones, salida repetible, checkout con cambios, HEAD separado, metadatos inválidos, interfaz ausente y nombres ajenos al kit. |
| `README.md` | Añade el comando de consulta al flujo de trabajo. |
| `PHASE2.md` | Conserva los resultados y sus límites. |

```sh
node docs/development-kit/kit-context.mjs check
node docs/development-kit/kit-context.mjs context drivehome-audit
node --test docs/development-kit/kit-context.test.mjs
git diff --check
```

El chequeo encontró las seis skills y Node aprobó 11 pruebas. Las pruebas de selección usan repositorios temporales y funcionan aunque el directorio de ejecución sea externo. El validador estático comprueba la convención de metadatos de una línea de este kit. El CLI de Codex proporciona la evidencia de descubrimiento e interpretación de las interfaces. El diff quedó limitado a `docs/development-kit/`.

## Lecturas y medición

Una consulta lee un `SKILL.md` por tarea. Los seis documentos suman 2.160 bytes, mientras que cada uno ocupa entre 335 y 377 bytes, antes de añadir el JSON de revisión. Esta comparación mide Markdown leído frente a cargar los seis procedimientos completos. Codex sigue incluyendo el catálogo de skills en su contexto y el script nunca llega a leer el historial de `NEXT_TASK.md`. No se midieron tokens ni latencia del modelo.

- Usar `context` cuando ya se conoce la skill. Reservar `check` para cambios del kit y repetir las dos pruebas nativas al actualizar el CLI.
- En cada tarea comparable, registrar versión y modelo, tokens de entrada y salida cuando el cliente los exponga, número de lecturas y retrabajo. Mantener la evidencia vinculada al SHA.
- Si el historial de `NEXT_TASK.md` sigue generando lecturas completas, evaluar un enlace a la sección vigente en el índice del kit y actualizarlo con cada cambio de tarea.
