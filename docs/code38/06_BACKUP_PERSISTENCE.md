# Respaldo

## Etapa 10 — Respaldo y persistencia

Módulos: M15

### Diseño aprobado
Respaldo completo/selectivo ZIP propuesto: manifest.json, caratulas/, apariencia/, imagenes/, aplicaciones/, viajes/, combustible/, vehiculo/, ajustes/, SHA256SUMS. Incluir bytes de fondos/fotos, perfiles, registros y preferencias. Excluir música USB, APK, contraseñas y vinculaciones del sistema. Exportar USB o destino externo.

### Flujo conceptual
Módulos → instantánea consistente → archivo temporal → verificar → publicar; importar → validar → vista previa → confirmar → recuperar

### Restricciones
Combinar sin duplicar mediante IDs o comparación fiable; conflictos ambiguos requieren revisión. Copia previa obligatoria al reemplazar. Guardado interno, copia interna y externa; rotación automática configurable sin borrar copias manuales. No depender del cierre. Validar tamaño, rutas ZIP, integridad y versión antes de escribir.

### Aceptación pendiente
Probar reinicio, actualización, instalación limpia aislada, USB retirado, disco lleno, archivo corrupto, interrupción, migración Code37. Respaldo antiguo intacto hasta validar con datos ficticios.



## Actualización v1.1 — F00
Las doce etapas se conservan. Para los detalles técnicos y estado operativo actuales, consultar 12_F00_REPORTS.md y 13_F01_CONTRACTS.md (C04–C05): cobertura real y migración. En caso de conflicto de asignaciones o estado histórico, prevalece la actualización v1.1. Sin autorización de escritura ni F01.

R4 omite binarios de fondos/fotos y parte de las preferencias. Coordinar exportadores actuales; combinar no puede llamar directamente al importador de reemplazo. Ver C05 y reporte F00.
