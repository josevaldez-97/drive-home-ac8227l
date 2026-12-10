---
name: driver-github
description: Preparar y publicar checkpoints autorizados de Drive Home Extended con Git o la conexión GitHub existente. Usar para revisión del diff, publicación y comprobación remota.
---

El contrato es [AGENTS.md](../../../AGENTS.md).
Usar `node scripts/driver.mjs status` para distinguir cambios locales del checkpoint.
Elegir el conector GitHub ya autorizado para lectura remota y Git para el worktree;
no registrar otro servidor GitHub ni copiar credenciales.

Revisar el diff y las exclusiones, añadir rutas explícitas y publicar solamente
en la rama autorizada. Confirmar el SHA remoto después del push. Antes de crear
un PR, revisar sus workflows: el flujo Android existente puede compilar una APK
incluso para un cambio documental. Informar el resultado de CI cuando exista;
la publicación del commit y la ejecución de un workflow son hechos distintos.

Actualizar [STATUS.md](../../../STATUS.md) o [NEXT_TASK.md](../../../NEXT_TASK.md)
si cambian hechos o próximos pasos. Consultar [infraestructura](../../../docs/INFRAESTRUCTURA.md)
solo para configuración y comprobaciones reutilizables.
