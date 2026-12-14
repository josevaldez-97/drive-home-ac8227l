# Funciones protegidas

## Etapa 07 — Multimedia y GPS

Módulos: M09, M10

### Diseño aprobado
Reutilizar motores USB, Bluetooth Music y FM de R4. Tarjetas específicas y automática opcional. Mostrar metadatos, carátula y progreso solo cuando existan; icono alternativo. FM usa frecuencia y controles reales. GPS comparte fuente con viajes y vehículo; velocidad entera, 0 válido, sin datos o señal no vigente diferenciados.

### Flujo conceptual
Tarjeta → comando existente → motor → estado real → todas las vistas

### Restricciones
No crear reproductores, servicios GPS ni filtros paralelos. Cambio de fuente mediante acción explícita según capacidad existente. Ocultar etiqueta técnica Jancar Driver solo en presentación tras confirmar texto. Sin interruptor GPS propio.

### Aceptación pendiente
Prueba física USB/BT/FM, cambio de fuente, desconexión, GPS sin fix y navegación sin interrupción.

No modificar motores de viajes ni combustible. Inspeccionar diff y salvaguardas existentes; cualquier excepción requiere aprobación expresa.


## Actualización v1.1 — F00
Las doce etapas se conservan. Para los detalles técnicos y estado operativo actuales, consultar 14_FILE_OWNERSHIP.md: lista ampliada y excepciones. En caso de conflicto de asignaciones o estado histórico, prevalece la actualización v1.1. Sin autorización de escritura ni F01.

Protección explícita ampliada a providers OEM/Jancar, coordinador multimedia, GPS y DrivingRuntime/TripTrackingService/driving. MediaPanel solo presentación delimitada; excepciones requieren aprobación y pruebas. Lista en 14_FILE_OWNERSHIP.md.
