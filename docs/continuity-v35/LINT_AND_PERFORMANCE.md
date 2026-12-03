# Lint, arranque y evidencia de rendimiento

Inventario inicial exacto en LINT_INITIAL_CLASSIFICATION.csv: 70 advertencias,
clasificadas por ID, gravedad, archivo, línea y decisión. No había errores.

| ID | Inicial | Decisión |
|---|---:|---|
| UnusedResources | 52 | Preservar bitmaps; parte se carga por nombre y otra parte pertenece a diseños aprobados/históricos. No borrar automáticamente |
| SetTextI18n | 5 | Español actual; internacionalización posterior |
| ApplySharedPref | 4 | Conservar respuesta durable y rollback de guardado; no sustituir commit por apply sin cambiar contrato |
| DrawAllocation | 4 | Corregidos: RectF/Path reutilizados; clipping construido al cambiar tamaño |
| ClickableViewAccessibility | 2 | performClick explícito y guardas de interacción; el paginador invoca click cuando corresponde |
| ExifInterface | 1 | Clase de plataforma API27, importación ya en trabajador; no migrar biblioteca por contador |
| DiscouragedApi | 1 | Resolución dinámica existente con caché de bitmaps |
| ViewConstructor | 1 | RailIcon se construye programáticamente con tipo/color, no desde XML |

Resultado final: **0 errores / 65 advertencias**. Sin supresiones nuevas ni baseline
para ocultar fallos. El aviso restante del Cell cambió a “onTouchEvent debería
llamar performClick”; la celda delega en el manejo táctil de View, que realiza
ese click, y tiene override con validación de identidad. No se añadió una llamada
extra al soltar porque duplicaría el evento que View ya despacha. Las pruebas de
gestos, celdas recicladas y navegación siguen pasando. Las otras64 advertencias
son52 recursos,5 textos,4 preferencias, Exif, reflexión y constructor.

## Arranque

GpsWorker obtiene LocationManager y realiza enabled/register/remove fuera del
hilo principal. Usa una única cola serial por proceso, propietarios débiles y
generaciones. La UI, permisos, velocidad y preferencias siguen controlados por
GpsSpeed en main. Un watchdog de6 segundos deja un estado neutro y cancela la
generación; una respuesta tardía no registra ni repuebla una actividad destruida.
Un IPC nativo atascado no puede ser abortado por Java: el trabajador puede seguir
esperando hasta que Android responda. No se crean hilos ilimitados para reintentar,
ni se activan servicios permanentes. El HOME permanece operativo en la prueba
simulada con el GPS bloqueado. No se promete recuperación del chip GPS real.

Se estudiaron GpsTracker y Guard externos. Se adaptaron separación de hilos,
cancelación y protección temporal, no las marcas persistentes que desactivan fases
tras una muerte de proceso. No se cambia silenciosamente la preferencia de GPS.
No se incorporó TripService, ACC, autoplay, ISystem ni ICar.

El catálogo y rasterizado de iconos ya utilizan executor, referencias débiles,
cancelación por generación y LRU de2 MiB; no se duplicaron. La consulta de sesiones
es opcional y se inicia solo con G visible/resumed o con MediaPanel abierto. Ambos
comparten el mismo observador. Diagnóstico no inicia una consulta privilegiada en
onCreate. JSON de preferencias es pequeño y no se introdujeron escrituras de
recuperación en el arranque. La decodificación inicial del fondo aprobado aún es
síncrona y queda como posible optimización futura; no se afirma que esté medida
o que no tenga costo en Cortex-A7.

## Qué se midió y qué no

- Pruebas con Source GPS simulado: una consulta de proveedor y un registro con
  solicitudes repetidas; cero llamadas Source en main y UI en main. Los ticks de
  estado no consultan LocationManager. Pausa/cierre eliminan un listener; el inicio
  bloqueado no impide una tarea de main y se cancela por timeout.
- Cuatro sitios de asignación durante dibujo dejaron de asignar geometría en
  onDraw. Es evidencia de código y lint, no una cifra de PSS o FPS.
- Capturas G renderizadas con Android Canvas nativo en Robolectric: bitmap de
  2.457.600 bytes a1024×600. system-out registra duración local de render+PNG.
  Incluye compresión y JVM; no se interpreta como latencia de UI o arranque de la
  radio. firstDrawMillis=0 en ese harness significa no disponible, no arranque instantáneo.
- Iconos/cajón: regresiones existentes verifican reciclado y páginas acotadas;
  no se presenta un benchmark nuevo de la autoradio.
- Carátulas estándar mayores de4 MiB no se retienen en la vista; ello no impide
  que Android haya recibido previamente el bitmap del publicador. El parser
  Binder inyectado limita imagen a1 MiB y la procesa en su trabajador.

No se usó emulador ni equipo ARMv7. No hay muestras físicas antes/después de RAM,
PSS, FPS, CPU o tiempos de arranque. La telemetría del diagnóstico es una lectura
puntual, sin almacenar coordenadas, títulos, artistas, identificadores o excepciones.
