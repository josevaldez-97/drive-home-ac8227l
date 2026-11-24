> Informe histórico saneado. Su estado corresponde a su fecha; consultar ESTADO_ACTUAL.md para la situación vigente. Algunos enlaces a binarios/evidencias originales son referencias al archivo local privado y no se distribuyen.

# Rendimiento local y límites

Entorno: Windows, JVM/Robolectric Native Graphics, API27, vistas1024×600. No es la CPU/RAM de la radio. Estos tiempos incluyen pausas controladas del looper, creación de vistas y escritura de PNG: no son FPS ni latencia táctil ni duración de un frame.

Preparación Activity y primer render del ensayo: 954.8ms.

| Diseño | Ruta de render local (ms, incluye espera y PNG) |
|---|---:|
| A | 776.1 |
| B | 818.5 |
| C | 866.9 |
| D | 961.4 |
| E | 773.7 |
| F | 961.9 |

Heap usado de la JVM al terminar el ensayo: 427.5MiB. Heap comprometido: 595.0MiB. Incluye framework emulado, recursos y herramientas de tests; no equivale a PSS/RSS del proceso Android ni a un presupuesto de RAM para la unidad.

Medidas de arquitectura: caché de iconos acotada a2MiB, hasta tres páginas de cajón en caché, máximo128 favoritos, inventario e iconos fuera del hilo UI. Se evita la consulta inicial duplicada y se usan observadores de paquetes ligados a visibilidad, sin servicio independiente. GPS conserva pausa/reanudación y un único listener.

No se afirma una mejora porcentual o una reducción real de RAM sin comparación física controlada. Pendiente medir arranque frío/caliente, fotogramas, PSS y navegación A–F en el equipo estacionado con las mismas apps/fondo. No se ejecutaron comandos sobre dispositivos para obtener métricas.
