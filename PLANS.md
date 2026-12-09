## Extended · 09/12/2026

Code26 añade un centro de control ordenable por carátula, efectos táctiles nativos en H–N, distancia diaria opcional con las muestras del GPS compartido y tres montos rápidos de combustible. El tanque usa 40 L como capacidad configurable inicial.

Activar distancia automática desde Mis viajes. Los segmentos válidos actualizan el odómetro y el historial por fecha local incluso sin iniciar un viaje manual. Las estadísticas de tiempo y velocidad de la grabación automática quedan pendientes. Se mantiene el ciclo de vida existente del GPS y su autorización para segundo plano.

Pendientes del Plan Maestro: aplicación más amplia de las referencias visuales a A–N, favoritos y catálogo completos por carátula, montos rápidos configurables, estadísticas automáticas por período y validación física. La apariencia de Dash Car Launcher y DashFlow fue consultada como referencia. No se importaron recursos ni código externo en code26.

## Plan maestro integral · 09/12/2026

Rama experimental/drivehome-visual-personalization, base 9506ebb. Primer incremento: alternancia IMedia 17 con validación de ruta, órdenes explícitas 15/16 separadas, reconexión tras timeout sin repetir órdenes, acceso Multimedia en H–N, nombres retirados de HOME y carga rápida en PYG con el kilometraje estimado existente.

Pendientes: validación física IMedia/GPS, personalización integral, centro de control por carátula, viajes automáticos y ampliación de estadísticas. Conservar la firma histórica, Jancar y el code24.

# Plan de consolidación funcional

Fecha de inicio: 07/12/2026. Base `5f541d6`, rama
`experimental/consolidacion-funcional-20261206`. No migrar a Kotlin/Compose.

Estado del primer incremento: puntos1–3 implementados y verificados localmente;
punto4 iniciado con estado IMedia separado y menú nativo reutilizable. Suite
final273 aprobada, lint0 errores/106 advertencias. Comprobación física pendiente.
Ver `NEXT_TASK.md` para continuar la extracción de MediaPanel sin rehacer lo hecho.

1. Recuperar checkpoint, leer continuidad y auditoría, verificar entorno local y
   ejecutar toda la suite existente. Conservar las 73 pruebas multimedia como
   regresión; su repetición dentro de la suite no implica rehacer sus correcciones.
2. Completar recepción IMedia: comparar callback1/2 con referencia externa
   `web-gdl/Laucher_8227L_JCAC10003` commit `e88da53`; preservar comandos15/16/18/19,
   ruta/consentimiento y límites IPC. Separar estado recibido del transporte.
   Probar título, artista, portada, orden de callbacks, cambios de fuente y
   desconexión sin inventar playback/progreso ni ampliar permisos.
3. Completar instrumentación GPS transitoria y sin coordenadas: usar la misma
   clasificación que el filtro real, contar motivos, callbacks fuera de ámbito,
   suscripciones y latencia. No relajar filtros ni estimar velocidad para ocultar
   intermitencia. La causa física requiere datos de la unidad.
4. Extraer componentes de estado/presentación por uso real. Organizar Ajustes por
   categorías y mantener Diagnóstico separado. Retener acciones, retorno y
   permisos explícitos. No reconstruir A–N ni cambiar formatos de datos.
5. Ejecutar suite completa y lint sobre el código final. Registrar evidencia
   saneada y commits separados; publicar solo código/documentación autorizados.
   No producir nueva entrega instalable ni cambiar firma/versionCode por rutina.

## Criterios de aceptación

- Una sola suscripción por propietario funcional; pausa/liberación simétricas.
- Metadatos se originan en callbacks reales; desconocido se mantiene desconocido.
- Memoria/colas acotadas, IPC fuera del hilo principal, imágenes originales intactas.
- GPS: clasificación coherente con el valor mostrado, sin rutas/coordenadas en logs.
- Preferencias, persistencia, 14 carátulas y rutas OEM conservadas por regresión.
- Tests locales no se presentan como validación física ni como CPU/PSS medidos.

## Pendientes físicos que no se simulan

Recepción real de títulos/artistas/portadas/estado en USB, A2DP y FM; efecto del
control central corregido el06/12; correlación temporal GPS/permiso/proveedor/
ciclo de vida en condiciones comparables. No abrir ni controlar la radio sin
autorización específica. No tocar Jancar, firmware, MCU, CANBUS, ACC ni cámara.

## Fase componentes persistentes y entrega24 — completada

Base aprobada9983d62. MediaPanelView conserva vistas y libera recursos por instancia; NativeUi y tokens Android se aplican progresivamente; glifos G/Universal/Compact reutilizados. Se ejecutaron las273 pruebas existentes mas8 nuevas: 281 aprobadas, lint0 errores/100 advertencias, assembleDebug correcto. Capturas antes/despues y14 caratulas revisadas. Codigo24 libre antes de asignar, APK firmado historicamente y recursos comprobados. Entrega local en Escritorio/DriveHome_24_Experimental, code23 preservado. Ver VERIFICACION.json para fuente y SHA. Falta validacion fisica; no desarrollar otra migracion masiva ni repetir las extracciones terminadas.
