# Componentes nativos y candidata code24 — 07/12/2026

Base aprobada: `9983d62`, rama `experimental/consolidacion-funcional-20261206`.
Commit exacto de fuente, APK y resultados finales: `VERIFICACION.json`.

## Implementación

- `MediaPanelView` crea una sola jerarquía por diálogo. Los eventos actualizan
  propiedades modificadas; no ejecutan removeAllViews ni recrean controles.
  Las acciones leen el estado actual y mantienen la validación de ruta/permisos
  del coordinador. Las acciones Reproducir/Pausar explícitas siguen disponibles
  cuando el proveedor publica capacidades pero no un estado inequívoco.
- Cerrar libera acciones, metadatos y referencias a portadas sin reciclar bitmaps
  ajenos. Una generación distingue cada diálogo: un cierre tardío del anterior
  no puede destruir el nuevo. HOME conserva la conexión compartida mientras es
  propietario; pausar/destrozar detiene los observadores como antes.
- G, UniversalMediaTile y CompactMediaTile reutilizan su MediaGlyph por control,
  incluso al alternar Play/Pause/estado desconocido. No hay caché global de vistas.
  Texto, descripción, habilitación, opacidad, imágenes y progreso se actualizan
  solo si cambian. No se cambian fondos ni geometría de las14 carátulas.
- `NativeUi` y recursos Android comparten colores, dimensiones, tarjetas, botones
  y diálogos. Se aplican progresivamente en controles, Ajustes, selectores,
  diagnóstico e InstrumentCard; no cambian motores ni filtros GPS.

## Verificación

Se mantienen las273 pruebas existentes y se agregan8 pruebas de persistencia:
identidad de vistas,100 eventos iguales sin reescribir texto/portada,40 cambios
con foco/scroll conservados, selectores/consentimiento/permisos abiertos durante
eventos, pausa/retorno/liberación, rutas nuevas con botones retenidos, HOME y
reapertura sin acciones antiguas, y reutilización de glifos/estado desconocido.

La prueba histórica de portada sobredimensionada sigue verificando su rechazo:
admite tanto ausencia de Drawable como un contenedor sin bitmap. Esto conserva
la condición funcional y evita depender del contenedor vacío de setImageBitmap(null).
No se eliminan pruebas ni se ocultan fallos o advertencias.

Las capturas comparativas iniciales se obtuvieron sobre9983d62, con el mismo
fixture Android/API27 usado después del cambio. Se conservan separadas en la
entrega local. Son renders nativos1024×600 rotulados; no son capturas de la radio.
La suite completa final, lint y compilación Android deben estar verdes antes de
preparar la entrega. Los resultados definitivos están en VERIFICACION.json.

## APK y datos

Se comprobó que24 estaba libre en las ramas locales/remotas consultadas (máximo
publicado23), antes de asignar `4.0.0-experimental-native.1`. La clave local se
comprobó por certificado, sin publicar credenciales; se verifican paquete,
API27, firma y hash del binario final. Los originales locales se cotejan con
EXCLUSIONES y los52 recursos de producción se comprueban dentro del APK.

Manifiesto, preferencias, favoritos, importaciones, esquema SQLite y motores de
viaje/combustible/mantenimiento, GPS y transporte IMedia permanecen sin cambios
respecto de9983d62. No se introducen nuevos permisos ni nuevas dependencias.
La APK code23 anterior y su SHA-256 permanecen intactos como respaldo; no se
sobrescribe ni se confunde con la candidata24.

## Comprobación física pendiente

La candidata permite validar manualmente foco/navegación, multimedia USB/FM/A2DP,
metadatos y acciones reales, retorno de aplicaciones, volumen y las14 carátulas.
La intermitencia GPS y la recepción real de metadatos no se declaran resueltas por
pruebas JVM. Tampoco se inventan mediciones físicas de CPU/PSS.
No se instala automáticamente. Jancar original, firmware, MCU, CANBUS, ACC y
cámara permanecen intactos; no se usa root ni se modifica main.

Cierre definitivo: fuente 085c38cc9903d33dca490bb938a46e973cdf91d5; 281 pruebas en34 suites, sin fallos/errores/omitidas. Lint0 errores/100 advertencias. Compilación assembleDebug correcta. APK SHA-256 d912ca0382c364e44b4f8dc174d9eb93eb7307b3e652f1cd057a456ff93775de. Certificado histórico y API27 verificados. Cinco capturas modificadas y14 carátulas revisadas; el mosaico Universal del fixture coincide byte por byte con la referencia inicial.
