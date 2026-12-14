# Arquitectura

- M01: HOME
- M02: Carátulas
- M03: Editor universal
- M04: Widgets
- M05: Apariencia
- M06: Fondos
- M07: Aplicaciones
- M08: Favoritos y grupos
- M09: Multimedia
- M10: GPS
- M11: Mi vehículo
- M12: Viajes
- M13: Combustible
- M14: Ajustes generales
- M15: Respaldo y persistencia
- M16: Integración técnica
- M17: Validación

## Etapa 11 — Consolidación técnica

Módulos: M01–M17

### Diseño aprobado
Una operación, un propietario, una configuración. Presentación separada de funciones y datos. Persistencia transversal. Cargar solo composición activa, Canvas ligero, miniaturas, procesamiento de respaldo fuera del hilo UI. Medir contra R4 antes de fijar presupuestos de rendimiento.

### Flujo conceptual
HOME / Ajustes → módulos visuales → contratos funcionales → motores existentes → Android; persistencia transversal

### Restricciones
No imponer clases ni esquemas nuevos sin inspección. P0 motores, datos, HOME/editor y respaldo; P1 experiencia; P2 refinamiento, automatización y diagnóstico. Prioridad no elimina alcance.

### Aceptación pendiente
Verificar dependencias, propietarios, archivos protegidos y criterios de aceptación antes de integrar.



## Actualización v1.1 — F00
Las doce etapas se conservan. Para los detalles técnicos y estado operativo actuales, consultar 13_F01_CONTRACTS.md y 14_FILE_OWNERSHIP.md. En caso de conflicto de asignaciones o estado histórico, prevalece la actualización v1.1. Sin autorización de escritura ni F01.

Dependencias de editor, renderer y almacenamiento identificadas en F00; reutilizar contratos existentes. Separar presentación/instancia de motor y codec. Ver informes y contrato.
