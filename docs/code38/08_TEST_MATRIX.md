# Matriz de aceptación

Todos los casos pendientes. Registrar SHA, entorno, evidencia, resultado y fecha. No equiparar emulación con prueba física.

- [ ] E01: Probar HOME vacío, acceso a Apps/Ajustes, navegación y reproducción continua.
- [ ] E02: Probar bordes, colisiones, grupos, cancelación, reinicio, 1024 × 600 y 1024 × 534.
- [ ] E03: Agregar/quitar cada tipo, probar modelos, tamaños mínimos, datos ausentes y persistencia.
- [ ] E04: Probar estrella sincronizada, grupos, reasignación, cambio de carátula y acceso alternativo a Apps.
- [ ] E05: Probar herencia, valor cero, restauración, imagen offline, recorte y respaldo de bytes.
- [ ] E06: Cambiar entre diez diseños, comprobar independencia, duplicación, restauración y continuidad multimedia/GPS.
- [ ] E07: Prueba física USB/BT/FM, cambio de fuente, desconexión, GPS sin fix y navegación sin interrupción.
- [ ] E08: Probar registros ficticios, edición válida, totales, unidades y ausencia de datos. Ejemplo: 350 km, 30 L, 210.000 Gs → 11,7 km/L; 8,6 L/100 km; 600 Gs/km.
- [ ] E09: Probar búsqueda de opacidad, retorno, restauración selectiva y ausencia de controles ficticios.
- [ ] E10: Probar reinicio, actualización, instalación limpia aislada, USB retirado, disco lleno, archivo corrupto, interrupción, migración Code37. Respaldo antiguo intacto hasta validar con datos ficticios.
- [ ] E11: Verificar dependencias, propietarios, archivos protegidos y criterios de aceptación antes de integrar.
- [ ] E12: Cada entrega: tarea, base SHA, archivos, cambios, pruebas, riesgos, checkpoint. Detener integración ante regresión crítica. Publicación solo autorizada.


## Actualización v1.1 — F00
Las doce etapas se conservan. Para los detalles técnicos y estado operativo actuales, consultar 13_F01_CONTRACTS.md (C06) y 15_F00_GATE.md: pruebas adicionales y baseline. En caso de conflicto de asignaciones o estado histórico, prevalece la actualización v1.1. Sin autorización de escritura ni F01.

### Casos F01 adicionales (todos pendientes)
- [ ] F01-T01: migración 12×6 y formatos 1/2 + editor_visual_v1; original intacto.
- [ ] F01-T02: idempotencia tras segundo inicio y rechazo de versión desconocida.
- [ ] F01-T03: dos instancias speed independientes y una fuente GPS.
- [ ] F01-T04: USB/BT/FM/auto sin duplicar motores; acciones compatibles.
- [ ] F01-T05: estilo cero, herencia, duplicación, vínculos y undo/redo/cancelar.
- [ ] F01-T06: ocupación y mínimos dp en 1024×600 y 1024×534.
- [ ] F01-T07: guardar, reiniciar, conservar destinos ausentes e imágenes.
- [ ] F01-T08: corrupción, interrupción y recuperación sin pérdida de originales.
- [ ] F01-T09: diff de protegidos, pruebas existentes y comparación con baseline R4.
- [ ] F01-T10: integración con checkpoint verificable; emulación cuando esté disponible.
Registrar PASS/FAIL/NO EJECUTADA/NO APLICA y evidencia.
