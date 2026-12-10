# Plan vigente

## Secuencia y criterios de cierre

| Frente | Próximo paso | Cierre verificable |
|---|---|---|
| Continuidad documental | Mantener esta rama independiente y preparar adopción entre PCs | Reglas y estado coherentes; enlaces válidos; Android y main sin cambios |
| Funcional — Code30 | Recuperar fuente original desde la segunda PC | Rama/HEAD/base, commits, cambios y archivos locales preservados |
| Validación — Code30 | Revisar pendientes sobre la fuente recuperada | Pruebas finales y selector de fecha revisados; resultados reales registrados |
| Visual Lab | Conservar el checkpoint publicado `32768e0` | No rehacer el laboratorio; usar sus anclajes de presentación al planificar integración |
| Integración — Code31 | Diseñar una tarea posterior con Code30 recuperado y Visual Lab | Alcance acordado, respaldo y regresiones; sin duplicar motores ni formatos |
| Infraestructura | Evaluar centralización Git/herramientas solo como tarea futura | Propuesta revisada y recuperación comprobada antes de mover elementos |

## Criterios permanentes de aceptación

- Java/Android Views y API27; paquete, firma, recursos y preferencias preservados.
- Jancar y configuración vigente intactos; datos multimedia/GPS reales o
  explícitamente desconocidos; estimaciones identificadas.
- No es obligatorio mantener las 14 carátulas activas. Cualquier reducción
  autorizada debe preservar diseños y preferencias recuperables.
- Pruebas locales, emulador y autoradio se informan por separado.
- Toda entrega funcional justificada identifica fuente, APK, SHA-256, firma,
  pruebas, lint, capturas autorizadas y recuperación. No fabricar otra entrega
  por un cambio documental.

No instalar herramientas ni mover el Git común de octubre en esta fase.
La limpieza está cerrada. Los planes anteriores se conservan en
[su revisión histórica](https://github.com/josevaldez-97/drive-home-ac8227l/blob/3ea45c41b7e74f2ff3179d55ef2838d3ad01cd7d/PLANS.md)
y en CHANGELOG/evidencias; no son una cola de tareas activa.
