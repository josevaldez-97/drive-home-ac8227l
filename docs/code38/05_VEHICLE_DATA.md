# Vehículo y datos

## Etapa 08 — Mi vehículo

Módulos: M11, M12, M13

### Diseño aprobado
Perfil y foto del automóvil, odómetro manual, viajes GPS, combustible en litros y guaraníes, mantenimiento y estadísticas. Separar datos registrados de estimaciones. Gasto mensual como variante W09. Consumo estimado por intervalo: km/L = km ÷ litros; L/100 km = 100 × litros ÷ km; Gs/km = importe ÷ km.

### Flujo conceptual
GPS → viajes → estadísticas; cargas + distancia → estimaciones; perfil → widgets

### Restricciones
Sin OBD2/CANBUS, nivel de tanque ni autonomía inventada. Carga no equivale necesariamente a consumo; preferir lleno a lleno, acumular parciales y no calcular con denominador cero. No alterar motores.

### Aceptación pendiente
Probar registros ficticios, edición válida, totales, unidades y ausencia de datos. Ejemplo: 350 km, 30 L, 210.000 Gs → 11,7 km/L; 8,6 L/100 km; 600 Gs/km.



## Actualización v1.1 — F00
Las doce etapas se conservan. Para los detalles técnicos y estado operativo actuales, consultar 12_F00_REPORTS.md y 13_F01_CONTRACTS.md (C05): SQLite protegido y exportación. En caso de conflicto de asignaciones o estado histórico, prevalece la actualización v1.1. Sin autorización de escritura ni F01.

R4 SQLite esquema 1 y exportación existente; mantener cálculos y registro. Restauración actual reemplaza, no fusiona; no invocar exportData() durante solo lectura. Ver C05.
