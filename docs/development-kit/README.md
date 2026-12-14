# Drive Home Development Kit — 2026-12-14
Infraestructura de agentes, no dependencia de la APK. Rama de revisión independiente, sin autorización implícita de merge ni instalación.
## Fuente de verdad
- RC remoto observado: 058e4e5a6e23f09f0d33fa372c023d603ae2c80d (documentación).
- Fuente exacta Windows: 1946b9fe9f4b8f9d1e0a1476c6a9f806ed3fe021. Seguir [HANDOFF](../CODE37_HANDOFF.md).
- Code36 protegido: 7f31ba8d1d453c474ffa7248e4242abda9cc3d9a.
- CI documentada: 420 pruebas, cinco salvaguardas, 137 advertencias lint. No es validación física.
- Bloqueo informado: 14 miniaturas privadas no coinciden con inventario histórico; verificar nuevamente localmente. No cambiar hashes ni sustituir originales sin aprobación.
- docs/v37/CHECKPOINT.md y VERIFICACION.json corresponden a una etapa modular histórica distinta (versionCode 17), no a Code37 actual.
## Operación
Leer AGENTS.md, este índice y solo el contrato de la tarea. Conservar historial. José aprueba alcance; ChatGPT coordina; Codex 2 puede ejecutar tareas locales autorizadas, Codex 1 queda pendiente de disponibilidad. No editar simultáneamente los mismos archivos.

Para recuperar la revisión y el procedimiento de una sola skill, ejecutar desde la raíz:

```sh
node docs/development-kit/kit-context.mjs context drivehome-audit
```

El JSON incluye rama, commit, indicador de cambios locales y referencias a las reglas, el índice y la tarea vigente. Consultar el apartado pertinente de `NEXT_TASK.md` cuando aplique. El [informe de fase 2](PHASE2.md) recoge las pruebas de descubrimiento de Codex y los comandos de validación del kit.

## Herramientas
AGENTS.md existente: reorganizar sin perder reglas. openai/skills está obsoleto; referencia actual https://github.com/openai/plugins. GitHub conectado a ChatGPT; verificar Codex por separado. Context7 opcional: comprobar cobertura Java/Android API27/Gradle8.4/AGP8.1.4 y Node antes de instalar. No enviar secretos ni recursos privados. No instalar Mem0, LangGraph, LiteLLM ni SDK adicionales por rutina.
## Criterios
Medir consumo real por tarea comparable, registrar modelo, duración, tokens si disponibles, pruebas y retrabajo. No estimar ahorro como hecho. No publicar APK, claves, originales privados ni datos del vehículo.
