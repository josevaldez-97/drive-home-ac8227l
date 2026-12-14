# Editor y apariencia

## Etapa 02 — Editor universal

Módulos: M03, M02, M04, M05

### Diseño aprobado
Cuadrícula 24 × 12 (288 celdas; 42,7 × 50 px nominales a 1024 × 600). Visible solo en edición. Agregar/quitar mediante catálogo y editor con una operación común. Mover, redimensionar, deshacer/rehacer, guardar/cancelar borrador. Grupos se redimensionan como unidad; iconos mantienen proporción, tamaño independiente y reflujo.

### Flujo conceptual
Borrador → validar límites, colisiones y tamaños táctiles → confirmar → persistir

### Restricciones
No perder componentes al reducir espacio; informar o impedir operación. Sin perfiles día/noche duplicados. Migrar geometría anterior sin borrar datos.

### Aceptación pendiente
Probar bordes, colisiones, grupos, cancelación, reinicio, 1024 × 600 y 1024 × 534.
## Etapa 05 — Apariencia y fondos

Módulos: M05, M06

### Diseño aprobado
Estudio: Colores, Superficies, Tipografía, Bordes, Alineación, Fondos. Herencia: valores originales → estilo general de carátula → excepción individual. Cada control identifica objeto, propiedad, alcance, valor, explicación, vista previa y restauración. Opacidad de superficie independiente de texto/iconos/borde y brillo.

### Flujo conceptual
Galería/importación → imagen local → encuadre → carátula; estilo general → excepción individual

### Restricciones
Fondos automotrices, deportivos, elegantes, paisajes y sólidos/degradados. Importar USB, archivo o enlace; conservar C30 y Retrovisor. Zoom 100–180%, posición, ajustar/llenar, oscurecimiento 0–80%, vista previa. Sin video, blur pesado ni duplicación día/noche.

### Aceptación pendiente
Probar herencia, valor cero, restauración, imagen offline, recorte y respaldo de bytes.



## Actualización v1.1 — F00
Las doce etapas se conservan. Para los detalles técnicos y estado operativo actuales, consultar 13_F01_CONTRACTS.md (C01–C04): cuadrícula, estilo y persistencia. En caso de conflicto de asignaciones o estado histórico, prevalece la actualización v1.1. Sin autorización de escritura ni F01.

R4 usa DashboardGrid 12×6 y máscara int por fila. Duplicar coordenadas/dimensiones es candidato, no resultado probado; validar dp, colisiones, 1024×534/600 y herencia de cero. Ver C01–C04.
