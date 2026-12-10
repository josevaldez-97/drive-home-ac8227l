---
name: driver-development
description: Implementar un cambio funcional autorizado en el launcher Drive Home Extended existente, con navegación Java y regresiones acotadas. No usar para iniciar otro launcher o integrar ramas sin alcance acordado.
---

Usar [AGENTS.md](../../../AGENTS.md) como contrato central.
Consultar [NEXT_TASK.md](../../../NEXT_TASK.md) antes de elegir el cambio.

Definir el comportamiento observable y localizar sus propietarios existentes.
Buscar símbolos con rg y archivos concretos; si Serena está instalado, activado
y probado para este checkout, usar sus tres consultas de lectura para métodos
y referencias. No sustituir una búsqueda pequeña por la indexación del proyecto.

Seleccionar el incremento mínimo y sus regresiones relevantes. Resolver las APIs
en documentación oficial; las Skills Android externas requieren evaluación de
compatibilidad específica. Consultar [infraestructura](../../../docs/INFRAESTRUCTURA.md)
solo para herramientas, y [compilación](../../../docs/COMPILACION.md) si se autoriza
esa operación. Entregar diff, comprobaciones efectivas y pendientes verificables.
