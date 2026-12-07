# Consolidación funcional — 07/12/2026

Rama de trabajo: `experimental/consolidacion-funcional-20261206`.
Base recuperada de GitHub: `5f541d6`. Fuente final de este incremento:
`5439cd5` (el hash completo se registra en VERIFICACION.json).

## Recuperación y entorno

La copia de trabajo es `C:/APK aUTO RADIO/drivehome-v37`, limpia antes del cambio
de rama. Se hizo fetch y se conservó la rama anterior `4b3d61d`. Otras copias
revisadas, sin cambios versionados: `drivehome-v36` y `drivehome-v36-ci-clean`
en `fc0605d`, `publication-drivehome-v35` en `388fa29` y la copia del27/10
`consolidation/v3.4-quality` en `2f1e29a`. No se reemplazaron ni actualizaron.

Se leyeron STATUS, continuidad06/12 y la auditoría de la rama
`docs/auditoria-integral-20261206`, bajo `docs/auditoria-2026-12-06`.
No se repitió una auditoría histórica general ni se reconstruyeron funciones.

Entorno existente utilizado sin instalar herramientas: JDK17.0.17, Gradle8.4,
AGP8.1.4, SDK34 y Build Tools34, con cachés offline y clave histórica externa.
Los 71 archivos originales locales (producción y fixtures) conservan sus hashes.
No se modificaron manifiesto, dependencias, firma, versionCode, motores de viaje,
combustible/mantenimiento, esquema SQLite ni formatos de preferencias.

## Implementación

- `JancarMediaReception`: estado recibido separado del transporte/vistas;
  combina información y playback en cualquier orden, conserva metadatos en
  sondeos de la misma fuente y limpia el estado al cambiar ruta o desconectar.
  Diagnóstico muestra presencia y antigüedad, no guarda títulos ni artistas.
- Referencia externa inspeccionada: `web-gdl/Laucher_8227L_JCAC10003`, commit
  `e88da5330fdcb9c831ff6e53c35cba0e9c953698`, licencia Unlicense. Callback1 lleva
  tipo/título/artista/dimensiones/píxeles/índice/total/favorito; callback2 lleva
  tipo/estado/posición/duración. Registro5 y solicitud22 coinciden. No se copió
  su integración ISystem/ICar ni permisos/identidad del launcher original.
- Diferencia resuelta: portadas RGB565 de800×600 caben en el límite existente
  pero eran rechazadas por dimensiones. Ahora se admiten lados hasta1024 dentro
  del mismo límite de bytes/Parcel, reduciendo a512 antes de retener la imagen.
  No se amplía el presupuesto Binder. Búferes truncados o sobredimensionados
  siguen rechazándose; no se inventan unidades de progreso ni estado.
- `GpsQuality` comparte la clasificación con `SpeedValue`; los umbrales y
  resultados de velocidad se conservan. `GpsReceptionStats` cuenta motivos y
  edad actual sin almacenar coordenadas. `GpsWorker` informa registros/retiradas,
  callbacks pendientes/tardíos y latencia de entrega al hilo principal.
- `NativeSettingsMenu` presenta categorías y acciones nativas reutilizables.
  Mi vehículo, Multimedia, GPS/navegación, Sistema y Diagnóstico conservan las
  acciones existentes. Seleccionar categoría no activa motores ni permisos;
  una vista de diálogo ya cerrado no puede ejecutar acciones.
- AGENTS, PLANS y NEXT_TASK definen continuidad común entre herramientas.

## Validación y límites

La suite completa de la base5f541d6 pasó **261 pruebas**, sin fallos, errores ni
omitidas; XML saneados en `baseline-tests/`. Las correcciones de las73 pruebas
multimedia se conservaron, no se rehízo su implementación.

La suite final, lint y hashes de capturas se registran en `VERIFICACION.json`.
Las cinco categorías se capturan con vistas nativas API27 a1024×600 y se
inspeccionan visualmente. Son capturas locales rotuladas, no de la autoradio.

Las pruebas nuevas cubren portada ARGB/RGB565 y límites IPC, recepción completa
en el proveedor, sondeo y cambio de fuente, motivos GPS y privacidad, límites
anteriores del filtro, navegación y liberación. No prueban recepción física de
metadatos ni resuelven por sí solas la intermitencia GPS observada por el usuario.

Pendiente: obtener una muestra temporal del diagnóstico en la unidad, correlacionar
edad/rechazos/permisos/proveedor/latencia, comprobar USB/FM/A2DP y centro multimedia.
Continuar extracciones pequeñas de MediaPanel/vistas, sin duplicar propietarios.
La observación física06/12 sigue siendo evidencia parcial del code23, no de este
incremento. No se midieron CPU/PSS físicos ni se cambió configuración global GPS.

No se generó una nueva APK instalable ni se instaló nada. La candidata limpia
code23 del Escritorio permanece intacta; no contiene estos cambios nuevos. Una
futura entrega debe incrementar versión, ejecutar checks y verificar firma/hashes.
La ausencia histórica de v3.6 en otra máquina no es bloqueo de instalación limpia.

Cierre definitivo: fuente 5439cd5b5627f35338df50ae1ba06a25d3f5f882; 273 pruebas en33 suites, 0 fallos/errores/omitidas. Lint: 0 errores y 106 advertencias; no se ocultan. Cinco capturas de Ajustes revisadas. No se genero APK instalable. XML y metadatos finales junto a este documento.
