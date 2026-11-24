> Informe histórico saneado. Su estado corresponde a su fecha; consultar ESTADO_ACTUAL.md para la situación vigente. Algunos enlaces a binarios/evidencias originales son referencias al archivo local privado y no se distribuyen.

# Rendimiento medido localmente

Entorno Windows/JVM/Robolectric API27. No son mediciones de la CPU/RAM de AC8227L ni un perfil de conducción.

| Ensayo nativo de cajón | Resultado |
|---|---:|
| Entradas del catálogo simulado | 2000 |
| Selecciones programáticas de página | 100 |
| Celdas creadas | 42 |
| Enlaces de datos sobre celdas | 1400 |
| Páginas en caché | 3 |
| Duración de la ruta de prueba local | 7042.8ms |
| Heap JVM usado al final de ese ensayo | 173.1MiB |

Las selecciones del ensayo son saltos programáticos; el arrastre/animación se verifica en pruebas diferentes. La duración incluye medición de layouts, esperas virtuales del looper y trabajo del entorno. No se convierte en FPS ni latencia táctil. Reutilizar42 celdas demuestra menor creación repetida; no prueba por sí solo menor RAM residente.

La caché de iconos sigue acotada por código a2MiB. Las pruebas verifican tres páginas, un pool acotado, indicadores de hasta nueve elementos y una sola consulta al solicitar dos refrescos simultáneos. El número de filas en la Activity/adaptador es una vista filtrada, sin un segundo proveedor de aplicaciones.

## Ruta de captura de los seis HOME

Preparación Activity y primer render del ensayo: 876.0ms.

| Diseño | Ruta local de render y captura, ms |
|---|---:|
| A | 1903.6 |
| B | 1291.3 |
| C | 1045.1 |
| D | 1052.0 |
| E | 975.7 |
| F | 1012.3 |

Estas rutas incluyen espera controlada y codificación PNG, y no son duraciones de un frame. Heap JVM al terminar las capturas: 252.2MiB; comprometido: 357.0MiB. Incluyen framework emulado y pruebas, no PSS/RSS Android.

No se publican porcentajes de mejora frente a3.0 porque ambas ejecuciones no son un benchmark físico controlado. Pendiente medir arranque frío/caliente, tiempos de interacción, fotogramas y memoria del proceso en el equipo estacionado, con idénticos datos y fondo, después de autorización separada.
