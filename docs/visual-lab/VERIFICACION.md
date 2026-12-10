# Verificación local · 10/12/2026

- Base code29: `3ea45c41b7e74f2ff3179d55ef2838d3ad01cd7d`.
- Suite completa `testDebugUnitTest`: **293 pruebas, 36 suites, cero fallos,
  errores u omitidas**, 2m18s. Incluye las cinco pruebas nuevas del laboratorio.
- `lintDebug`: **0 errores, 112 advertencias**. Incluye avisos de constructores
  para herramientas XML en vistas creadas programáticamente, textos y rasterizado
  del vector; no se añadieron dependencias para resolver avisos de editor.
- Compilación Java CI y Debug correctas, API mínima y objetivo27 conservadas.
- Se verificaron widgets reordenados y tamaños85/100% en los cinco presets:
  zonas sin solapamientos, controles visibles de al menos48px y altura de texto
  dentro de sus límites. Los controles dentro de contenedores GONE se excluyen
  correctamente de la geometría visible.
- Guardar/Cancelar/Restaurar, persistencia por preset, rechazo de widgets
  duplicados/desconocidos y respaldo validado/atómico comprobados.
- Se revisaron visualmente las cinco capturas PNG de1024×600. Los recursos
  privados originales se restauraron después de verificar los71 hashes del
  inventario. No se publican las capturas ni los recursos privados.
- Se comprobó por diff contra code29 que no cambian motores GPS, DrivingRuntime,
  TripTrackingService, directorio driving (VehicleRepository/TripComputer y datos),
  transporte/recepción/coordinación multimedia, manifiesto ni app/build.gradle.
- El worktree original conserva la rama, archivos modificados e índice previos.

Después de la suite completa se normalizó únicamente la etiqueta GPS sin datos
de `No disponible` a `—`, conservando el texto completo en accesibilidad. Se
repitieron las cinco pruebas enfocadas para regenerar las capturas finales.

## Alcance de la evidencia

Render real de Android Views con gráficos nativos Robolectric sobre API27,
no ejecución en la radio. El entorno de prueba no tiene las apps OEM instaladas:
sus accesos muestran el icono genérico o disponibilidad desconocida. Esto no se
presenta como un fallo de los iconos originales en el dispositivo.

No hay benchmark de memoria/GPU/CPU ni prueba física de sensores/IMedia. Se
localizó APKStart, pero no se instaló una APK ni se abrió una aplicación por ADB.
El script de captura del emulador está preparado y no fue ejecutado. No se
modificaron archivos de seguridad o configuración del sistema para cambiar los
permisos efectivos de esta sesión.
