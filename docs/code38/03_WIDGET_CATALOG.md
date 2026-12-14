# Catálogo

## Etapa 03 — Catálogo de widgets

Módulos: M04, M09, M10, M11

### Diseño aprobado
24 tipos conceptuales, cuatro categorías. Cada instancia tiene identidad, tipo, geometría, modelo, estilo y vínculo funcional. Repetición con estilos distintos sujeta a compatibilidad. Quitar instancia no borra registros ni detiene motores.

### Flujo conceptual
Catálogo → instancia → editor → presentación → fuente existente

### Restricciones
USB, BT y FM visibles a la vez; no implica reproducción simultánea. W04 sigue fuente activa. GPS entero en km/h; distinguir 0 de ausencia de datos.

### Aceptación pendiente
Agregar/quitar cada tipo, probar modelos, tamaños mínimos, datos ausentes y persistencia.

- W01: Música USB
- W02: Bluetooth Music
- W03: Radio FM
- W04: Multimedia automática
- W05: Reloj y fecha
- W06: Velocímetro GPS
- W07: Viaje de hoy
- W08: Odómetro
- W09: Combustible
- W10: Consumo estimado
- W11: Mantenimiento
- W12: Duración del viaje
- W13: Velocidad promedio
- W14: Velocidad máxima
- W15: Altitud
- W16: Brújula
- W17: Tiempo en movimiento
- W18: Tiempo detenido
- W19: Botón Aplicaciones
- W20: Aplicación individual
- W21: Favoritos
- W22: Grupo personalizado
- W23: Accesos rápidos
- W24: Estado GPS

Velocímetros: Analógico clásico, Sport Racing, Doble arco, Digital LED, Barra horizontal, Semicírculo moderno, Turbina, HUD minimalista, Barra vertical, Premium automotriz y HUD perspectiva carretera. Personalizar aguja, arco, escala 120/180/240, marcas, números, fuente, fondo, alineación y movimiento directo/suavizado. HUD carretera es efecto visual, no ruta real. Multimedia: Clásico, Carátula grande, Horizontal compacto, Minimalista, Sport, Disco de vinilo, Transparente, Vertical, Retro digital, Premium. Personalizar texto, controles, progreso disponible, etiqueta fuente, iconos y superficie. Relojes: conservar seis modelos existentes.


## Actualización v1.1 — F00
Las doce etapas se conservan. Para los detalles técnicos y estado operativo actuales, consultar 13_F01_CONTRACTS.md (C02): separación tipo/instancia. En caso de conflicto de asignaciones o estado histórico, prevalece la actualización v1.1. Sin autorización de escritura ni F01.

R4 tiene 21 tipos con identidad ligada al tipo; Code38 separará identificador de instancia y tipo antes de incorporar los 24 tipos conceptuales. Ver C02.
