# Implementación

## Etapa 12 — Plan de implementación

Módulos: M16, M17

### Diseño aprobado
F00 documentación y verificación; F01 contratos/persistencia; F02 HOME/editor; F03 widgets/estilo/fondos; F04 carátulas/apps; F05 vehículo/respaldo; F06 ajustes/integración; F07 compilación/emulación; F08 validación física/cierre. Codex 1 UI, Codex 2 datos y revisión independiente, local compilación/firma.

### Flujo conceptual
R4 → rama central → ramas UI/datos tras contratos → integración → Alpha 1 → Alpha 2 → Beta 1 → RC1 → prueba física

### Restricciones
Asignaciones provisionales hasta verificar entornos y archivos. Sin edición simultánea de archivos compartidos. Sin force push, nueva clave, desinstalación de producción ni ampliación sin permiso. Contexto modular, revisión por diff.

### Aceptación pendiente
Cada entrega: tarea, base SHA, archivos, cambios, pruebas, riesgos, checkpoint. Detener integración ante regresión crítica. Publicación solo autorizada.

Repositorio: https://github.com/josevaldez-97/drive-home-ac8227l

R4 de referencia: `066160f1fa2c115387d104ad71eff3a54385b7d5`. Code34 histórico: `67855ae0266babb310b4bc7e8774695bd1a2fff6`. Verificar remoto antes de crear ramas. Ramas propuestas: `experimental/code38-clean`, `experimental/code38-ui`, `experimental/code38-data`, `experimental/code38-release-candidate`. Ninguna creada en esta entrega.


## Actualización v1.1 — F00
Las doce etapas se conservan. Para los detalles técnicos y estado operativo actuales, consultar 13_F01_CONTRACTS.md (C06), 14_FILE_OWNERSHIP.md y 15_F00_GATE.md. En caso de conflicto de asignaciones o estado histórico, prevalece la actualización v1.1. Sin autorización de escritura ni F01.

C1 posee contrato visual con revisión C2; C2 posee DashboardStore y codecs. Baseline R4 en notebook antes de autorizar F01; trabajos separados después del checkpoint de contrato.
