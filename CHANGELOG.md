## Code37 R3

Code37 R3 agrega siete fondos offline, miniaturas y un área de cuadrícula adaptable al ocultar el dock.

## Code37 · correcciones funcionales

Barra opcional y ordenable por carátula con respaldo. Apertura de música sin enviar controles. Importación independiente y conservación de transparencia PNG. C37-001 resuelto con adaptación confirmada del panel multimedia de 4×2 a 8×6, comprobación del estado y deshacer.
## Code37 · Refinamiento visual experimental · CODEX 2

Inspector visual por ámbito y categoría, barra cromática táctil, seis modelos por instrumento y multimedia con Radio FM adicional, fecha adaptable y reasignación de apps. Galería de 36 plazas con 29 fondos, dos sólidos aparte y siete reservas sin imagen. Versión intacta.

Fuente `ba3dd6819dc7fc2e805b9cf8e7031b33b3e37b1c`. [Capturas y contratos](docs/code37-visual/README.md)

## Code37 · candidata para emulador

Se integran arquitectura y editor con ambos historiales. La candidata cambia únicamente los dos identificadores de versión frente a la integración. Se añade documentación de pruebas y transferencia privada.

Fuente `1946b9fe9f4b8f9d1e0a1476c6a9f806ed3fe021`. [Transferencia](docs/CODE37_HANDOFF.md) · [Inventario y capturas](docs/code37-integration/README.md)

## Code37 · integración universal

Fuente `d78c77bc67d76228c5050e4ddb28ec0cd87da524`. El editor de las 19 plantillas guarda estilo, enlaces, perfiles y geometría en una sola instantánea. Se conserva el lector de Code36 y se añade recuperación de importación, edición HEX sin perder el borrador y medidas táctiles para controles especiales.

[Inventario](docs/code37-integration/tests.json) · [Contrato](docs/CODE37_CONTRACTS.md)

## Code37 · arquitectura universal

Fuente `72c3519ffdbccc15ba5fc898386c9ac9b7ead71b`. Se unificaron galería y acceso al editor activo. Se ampliaron la cuadrícula, perfiles, copia y respaldo. Se conservaron los controles nativos de G, J y N y los lectores anteriores. Se corrigió el retorno de la edición nocturna al cambiar de tamaño.

[Contrato](docs/CODE37_CONTRACTS.md) · [Pruebas, archivos y capturas](docs/code37/README.md)

## Code36 · Release Candidate

Se integraron A1–A4, M1–M5, B1 y B2 con los historiales de ambos agentes. El compositor sigue limitado a Sport Dashboard y Composición libre. Versión 36 / 4.0.0-extended.11. [Validación, capturas y transferencia Windows](docs/CODE36_HANDOFF.md).

## Code36 · protección A3 y A4

Deshacer verifica el resultado de la operación y cada edición efectiva invalida el historial de su carátula. Duplicar distingue la ausencia de configuración de un registro dañado y rechaza este último sin escrituras. Se mantienen el esquema de respaldo y la versión.

## Code36 · fase 3 de estabilidad

A1 incorpora ambos diseños y activaciones al respaldo visual. A2 separa restaurar, duplicar y deshacer por carátula y compositor. M1 añade acceso visible desde galería y estudio. M5 conserva el último fotograma válido durante la carga de fondos y fotos. [Formato y límites](docs/CODE36_STABILITY.md).

## Code36 · fase 2 integrada

Integración opcional de Sport Dashboard y Composición libre. HOME y editor comparten vistas, fondo y foto independiente. Se añadió guardado local versionado con perfiles, validación, cancelación y deshacer. Se conserva la navegación y se retiran del presentador las tarjetas eliminadas. Se corrigió la apertura del estudio anterior y el dibujo inicial de los rótulos de edición. Ver [contratos y capturas](docs/CODE36_INTEGRATION.md).

### Antecedentes de ambas ramas

## Code36 · personalización en tiempo real

- Encuadre, zoom, posición, opacidad y sombreado se ven sobre el borrador.
- La vista previa conserva la carga y los píxeles del fondo y del vehículo al
  ajustar su apariencia. La confirmación controla el guardado de preferencias.

## Code36 · fundación visual

- Fondo único para HOME, vistas previas y miniaturas, con superficie completa,
  decodificación fuera de la interfaz y caché de 8 MiB.
- Composiciones modernas centradas sin cambiar su escala proporcional.
- Ajustes acepta un toque nuevo al reconstruir HOME y sigue descartando gestos
  de pantallas anteriores. Se añaden salvaguardas sobre el checkpoint Code35.
## Code36 · vista previa del compositor

- Color, opacidad, tipografía, tamaño, alineación, borde y estilo se aplican al borrador con el inspector abierto. Arrastrar o redimensionar actualiza la vista existente antes de soltar.
- Guardar confirma la sesión. Cancelar y Deshacer restauran la geometría y la apariencia.

## Code36 · piloto de cuadrícula, fase 1

- Se añade un compositor experimental 12×6 con cabecera y dock independientes, Sport Dashboard y composición libre vacía.
- HOME y edición comparten renderizador. El editor ofrece selección, arrastre, tirador, movimiento por celdas, deshacer y apariencia por perfil. Guarda solamente dentro de la sesión del piloto.

## 4.0.0-extended.10 (35) · candidata de cierre Cloud

- Las tres alineaciones del velocímetro se aplican a los rótulos y al número, con contraste entre «GPS sin datos» y un vehículo detenido a 0 km/h.
- A–G abren el editor de instrumentos desde la configuración de su carátula y aplican su opacidad guardada a la franja de widgets.
- Se conservan las distribuciones HOME integradas, la composición libre vacía y los 23 degradados. La compilación real con la firma histórica queda para Windows.

## Code35 · consolidación visual

- Las cuatro distribuciones de Figma se muestran en el HOME. Media Center usa un dock lateral y C30 Premium reserva el espacio de la capa del vehículo.
- El velocímetro distingue «GPS sin datos» de 0 km/h. Los encabezados y superficies de las históricas se ajustaron conservando sus rutas y opciones.
- La galería existente incluye los 23 degradados de Figma con miniaturas. Conserva la importación por el selector de documentos y los formatos guardados.
- La versión y la firma configurada siguen siendo las de Code34.

## Code35 · integración experimental

- El menú rápido y el estudio de siete secciones conviven con los relojes,
  velocímetros y presentaciones multimedia de Home. La composición libre conserva
  su estado inicial vacío.
- Se conservan las 14 carátulas históricas, los perfiles día/noche, el catálogo
  de 21 widgets, las rutas de Mi vehículo y los formatos guardados.
- Se mantiene la versión de Code34. La compilación CI usa recursos sintéticos.

## Code35 en desarrollo · HOME e instrumentos

- Velocidad GPS entera en las cuatro composiciones predefinidas, con autonomía opcional.
- Cuatro presentaciones de velocímetro y reloj. Se conservaron los estilos GPS anteriores.
- Presentaciones multimedia nativas con prioridad táctil y datos del reproductor existente.
- Validación CI sintética y pruebas focalizadas API 27. Sin incremento de versión.

## Code35 · Interfaz de Ajustes en su rama de origen

Menú rápido en composiciones, estudio de siete secciones, catálogo de widgets, selectores visuales y navegación por las siete secciones de Mi vehículo. Se conservan las rutas de Instrumentos y Respaldo y la versión de Code34.

## 4.0.0-extended.9 (34) · candidata experimental · 11/12/2026

- Cierre de la revisión visual code34 con versión 34, firma histórica, paquete original y API27.
- Suite completa de 344 pruebas y lint con 0 errores y 129 advertencias.
- Candidata actualizada desde code33 en la autoradio AC8227L. Comprobados el arranque, HOME y Ajustes.

## Code34 · perfiles y galería del compositor · 11/12/2026

- Tipografía, grosor, números y colores por widget, tema general y controles multimedia personalizables.
- Perfiles día/noche con fondos, degradados, encuadre y capa del vehículo independientes.
- Galería con filtros, favoritos respaldables, edición de perfiles y duplicación y restauración reversibles.
- Widgets Estado GPS y Accesos rápidos conectados a las funciones existentes.

## Code34 · compositor universal en desarrollo · 11/12/2026

- Cuadrícula compartida de hasta seis widgets con ampliación horizontal y vertical y conservación de los diseños guardados.
- Galería con miniaturas de la composición, previsualización, edición y favoritos.
- Widgets de aplicación individual, favoritos y grupos. Ajustes reorganizado en cinco categorías.
- Modelos visuales de multimedia, métricas de consumo y tiempo, márgenes, visibilidad de etiquetas, acento nocturno y fondo sólido o degradado.

## 11/12/2026 · Code34 · apariencia de tarjetas y continuidad

- Color, borde y esquinas por tarjeta, con herencia y respaldo.
- 68 pruebas focalizadas aprobadas; suite completa y lint del código definitivo pendientes.
- Prompt maestro y pasos de traslado privado documentados.

## 11/12/2026 · Code34 · imagen propia del vehículo

- Selección de imágenes importadas para la capa del vehículo, con protección frente a importaciones pendientes y validación al restaurar.
- Compilación y 67 pruebas focalizadas aprobadas; prueba visual del incremento pendiente.

## 11/12/2026 · Code34 · tamaño de texto

- Tamaño de texto individual heredable para reloj e instrumentos; hora y fecha se ajustan al espacio disponible.
- Compilación y 65 pruebas focalizadas aprobadas. Validación visual y suite completa del incremento pendientes.

## 11/12/2026 · Code34 · fuentes y alineación

- Tipografía y alineación individuales para reloj e instrumentos, con herencia y respaldo.
- Compilación y 64 pruebas focalizadas aprobadas; validación visual y comprobaciones completas del incremento pendientes.

## 11/12/2026 · Code34 · capa opcional del vehículo

- Escala, posición y opacidad de la foto frontal o trasera, con límites y preferencias compatibles.
- Compilación y 62 pruebas focalizadas aprobadas; comprobación visual de la capa y validación completa pendientes.

## 11/12/2026 · Code34 · posiciones de cuadrícula

- Posición independiente por widget, permuta de celdas y combinación vertical u horizontal sin ocupar celdas vecinas ni diagonales.
- Compilación y 61 pruebas focalizadas aprobadas; traslado de multimedia observado en emulador API27; combinaciones y suite completa de este incremento pendientes.

## 11/12/2026 · Code34 · cuadrícula compartida

- Cuadrícula 2×2 opcional y combinación horizontal de zona contigua libre, con respaldo y restauración.
- Compilación y 59 pruebas focalizadas aprobadas. Validación completa y física de este incremento pendientes.

## 11/12/2026 · Code34 · compositor en progreso

- Controles multimedia visibles al reducir o mover el widget; comandos y proveedores existentes preservados.
- Composición libre, cinco opciones activas con estado histórico conservado, instrumentos compartidos adicionales y duplicación deshacible.
- Color de acento individual para reloj e instrumentos y opacidad de tarjeta por widget, con herencia y respaldo.
- Verificación local: 327 pruebas aprobadas; lint 0 errores y 120 advertencias. La implementación universal y la entrega final siguen pendientes.

## 4.0.0-extended.7 (32)

- Corrige la escala de tiempo de Música Jancar y confirma la fuente OEM al cambiar de aplicación.
- Corrige el layout inicial de las composiciones de Visual Lab.
- Unifica el componente de galería de fondos y añade miniaturas históricas, favoritos, fondo nocturno y ajustes de encuadre Visual Lab.

## Drive Home Extended code31 · integración de código · 10/12/2026

- Se incorpora Visual Lab 2 (acce583) a la base funcional code30 (2347363) con ambos padres Git.
- Se conservan los cambios de seguimiento GPS y fecha; se combinan los puntos de ciclo de vida y navegación de NativeDriveActivity, ajustes visuales y atribuciones externas.
- Versión de desarrollo 31; compilación, pruebas integradas y validación física pendientes. Las ramas originales se conservan.

## Drive Home Extended code30 · 09/12/2026

- Los viajes iniciados y la distancia diaria autorizada mantienen la única suscripción GPS mediante el servicio en primer plano y la notificación silenciosa Odómetro.
- Los segmentos válidos actualizan una sola vez los kilómetros. El viaje distingue marcha, detención observada y tiempo sin clasificar. El avance se guarda periódicamente aunque el GPS deje de entregar posiciones.
- La fecha de combustible y mantenimiento usa un selector nativo. El precio por litro se calcula con el monto y los litros. La referencia del odómetro puede completar el kilometraje de nuevas cargas.
- Validación en la autoradio pendiente. Se conserva la advertencia de migración desde instalaciones históricas incompatibles.

## Laboratorio visual independiente · 10/12/2026

- Cinco composiciones nativas con editor seguro, preferencias y respaldo propios.
- Presentación multimedia/GPS sobre los propietarios existentes; sin motores nuevos.
- Reutilización Canvas/VectorDrawable de Kesh y ripple XML de DashFlow con MIT.
- Capturas locales1024×600, pruebas de interacción, suite293 y lint sin errores.
- Code29/30, A–N, datos, versión y firma preservados. Sin APK ni instalación.

## Drive Home Extended code29 · 09/12/2026

- IMedia se intenta enlazar al abrir Drive Home con la configuración predeterminada. La desactivación explícita se conserva en la preferencia existente.
- Los eventos IMedia actualizan el estado y los metadatos. Los cambios de zona o del tipo mostrado adelantan la consulta de la fuente activa. Se conserva la validación de la fuente antes de cada orden y la recuperación sin reenvío.
- El icono central sigue el estado publicado. FM añade MHz cuando recibe el título con el formato comprobado en RadioService/IVIRadio. La música A2DP tiene una entrada distinta de la pantalla Bluetooth de conexión y llamadas.
- Se retiraron los botones superiores Multimedia y + Añadir. El panel se abre desde Ajustes funcionales → Multimedia o con pulsación larga en el widget. La edición de apps y widgets está en Personalización.
- Validación en la autoradio pendiente. La advertencia de instalación limpia para instalaciones históricas incompatibles sigue vigente.

## Extended · 09/12/2026

Code26 añade un centro de control ordenable por carátula, efectos táctiles nativos en H–N, distancia diaria opcional con las muestras del GPS compartido y tres montos rápidos de combustible. El tanque usa 40 L como capacidad configurable inicial.

Activar distancia automática desde Mis viajes. Los segmentos válidos actualizan el odómetro y el historial por fecha local incluso sin iniciar un viaje manual. Las estadísticas de tiempo y velocidad de la grabación automática quedan pendientes. Se mantiene el ciclo de vida existente del GPS y su autorización para segundo plano.

Pendientes del Plan Maestro: aplicación más amplia de las referencias visuales a A–N, favoritos y catálogo completos por carátula, montos rápidos configurables, estadísticas automáticas por período y validación física. La apariencia de Dash Car Launcher y DashFlow fue consultada como referencia. No se importaron recursos ni código externo en code26.

Checkpoint code24 — 07/12/2026: componentes multimedia persistentes, glifos reutilizados y componentes visuales nativos compartidos. Fuente 085c38cc9903d33dca490bb938a46e973cdf91d5, rama experimental/consolidacion-funcional-20261206. Compilacion correcta; 281 pruebas aprobadas y lint0 errores/100 advertencias. APK candidata firmada historicamente en Escritorio/DriveHome_24_Experimental; code23 intacto. Validacion fisica pendiente; ninguna instalacion automatica. Leer docs/v40/componentes-nativos-code24/CONTINUIDAD.md y NEXT_TASK.md.

Checkpoint 07/12/2026: rama experimental/consolidacion-funcional-20261206; fuente 5439cd5b5627f35338df50ae1ba06a25d3f5f882. Suite completa: 273 pruebas aprobadas (base261), lint0 errores/106 advertencias. Estado recibido IMedia separado y portadas mayores acotadas; GPS con clasificacion compartida y contadores sin coordenadas; Ajustes nativos por categorias. AGENTS/PLANS/NEXT_TASK actualizados. No nueva APK ni instalacion; candidata limpia code23 intacta. Leer docs/v40/consolidacion-funcional-2026-12-07/CONTINUIDAD.md. GPS intermitente y metadatos reales pendientes de comprobacion fisica.

Checkpoint 2026-12-05: experimental/drivehome-v40-vehicle-gps-review, code23, fuente 47606c9ca6cf1719389bb0e31be8fbaf1af422e4. Mi vehículo con tarjetas/gráficos reales y reutilización de vistas entre muestras; GPS auditado y conservado, sin defecto verificable de interferencia ni confirmación física. 256 pruebas aprobadas, lint 0/106. Firma histórica y recursos intactos. NO-ACTUALIZAR hasta confirmar identidad/versión/APK instalado. Leer docs/v40/MI_VEHICULO_Y_AUDITORIA_GPS.md y vehicle-gps/VERIFICACION.json. No modificar main/OEM, no instalar automáticamente.

Checkpoint 2026-12-05: rama experimental/drivehome-v40-physical-polish; fuente 2c87a5f3b9044381ae05ce065c892a758f922d01; code22; 245 pruebas aprobadas, lint 0 errores/106 advertencias. Iconos unicos, ajustes A-N y dialogos; IMedia conservado. NO-ACTUALIZAR hasta confirmar version/identidad/procedencia instalada real. V3.6 historica pendiente por separado. Leer docs/v40/CORRECCIONES_FISICAS_V22.md y physical-polish/VERIFICACION.json. No reconstruir, no modificar main/firma/OEM ni instalar automaticamente.

> IMedia real experimental 05/12/2026: rama `experimental/drivehome-v40-jancar-imedia`, código21. Activación manual en **Ajustes → Multimedia**; conexión normal IMedia, estados y comandos verificados, alternativa Android conservada. **236 pruebas aprobadas**, lint **0 errores / 111 advertencias**. Firma y recursos históricos conservados. **NO-ACTUALIZAR** por reconciliación v3.6 pendiente; validación física todavía pendiente. Ver [implementación y activación](docs/v40/IMEDIA_EXPERIMENTAL.md).

> Incidencia multimedia 05/12/2026: rama `experimental/drivehome-v40-media-diagnostics`, código20 local. **218 pruebas aprobadas**, lint **0 errores / 108 advertencias**. Diagnóstico de permisos, sesiones y capacidades; refresco al volver y soporte dirigido de ACTION_PLAY_PAUSE. **Control OEM físico pendiente; NO-ACTUALIZAR**. Ver [incidencia y límites](docs/v40/INCIDENCIA_MULTIMEDIA_2026-12-05.md).

> Cierre v4.0 local.2 (código19): **206 pruebas completas aprobadas**, lint **0 errores / 104 advertencias**. Fuente del APK `3d0063443ecdb68e41a0bb2d97c0b1c15c6e3738`. **NO-ACTUALIZAR**: v3.6 auténtica aún ausente. Ver [reconciliación y cierre](docs/v40/CIERRE_Y_RECONCILIACION.md) y [verificación final](docs/v40/cierre/VERIFICACION.json).

> Integración local Design Kit 0.5: **4.0.0-experimental-local (18)**, rama `experimental/drivehome-v40-designkit-integration`. No apta para actualizar la radio hasta reconciliar v3.6. Ver [integración y límites](docs/v40/INTEGRACION.md).

# 3.7 modular local — 04/12/2026

Viaje/odómetro, SQLite, combustible lleno-a-lleno, mantenimiento, respaldos, grupos/orden de favoritos, H–N, galería y multimedia compartida. Base local autorizada; no sucesora definitiva de v3.6. Detalle y pendientes en docs/v37/CHECKPOINT.md.

# Historial de Drive Home

## 3.5.0-experimental — versionCode15 — 2026-12-03

- Nuevo G Media Center; A–F y preferencias históricas conservados.
- GPS IPC en trabajador, cancelación por generación y watchdog de arranque.
- MediaCoordinator, selección viva/deduplicación de sesiones y diagnóstico ampliado.
- Contrato Jancar callback1/2 y transporte solo por endpoint inyectado; producción bloqueada.
- Geometría de dibujo reutilizada y performClick explícito.
- 118 pruebas API27 sin fallos, lint0 errores/65 advertencias. Sin validación física.
- v3.4 original preservada; recursos privados fuera de esta rama.
- [Informe y comandos](docs/continuity-v35/REPORT.md).

## Referencia 3.4.0-experimental — versionCode14

91 pruebas locales; panel MediaController opcional y diagnóstico. Referencia
solo-fuentes saneada en5a578d5, procedente del código localc5f5bab. APK original
conservado por su SHA256, no subido. v3.3 física sigue sin fuente recuperada.


## Consolidación documental — 2026-11-24

Sin versión nueva, sin cambios funcionales, sin ADB ni push. Fuentes,71 informes, conocimiento de radio, historial y exclusiones consolidados.

## 1.0.0 — versionCode 2

CarPlay/Dashboard y primera base de accesos OEM.

Evidencia: [DRIVEHOME_VALIDACION_V1.md](docs/historico/DRIVEHOME_VALIDACION_V1.md).

## 1.1.0 — versionCode 3

Integración de componentes OEM y validación de navegación.

Evidencia: [DRIVEHOME_VALIDACION_V1_1.md](docs/historico/DRIVEHOME_V1_1/DRIVEHOME_VALIDACION_V1_1.md).

## 2.0.0 — versionCode 4

Seis diseños A–F, cajones y prueba física; incidencia de apertura inesperada de Música.

Evidencia: [PRUEBA_REAL_DRIVEHOME_V2_0.md](docs/historico/DRIVEHOME_V2_0_REAL/PRUEBA_REAL_DRIVEHOME_V2_0.md).

## 2.0.1 — versionCode 5

Corrección de navegación y callbacks; regresiones táctiles y validación real.

Evidencia: [DIAGNOSTICO_NAVEGACION_V2_0_1.md](docs/historico/DRIVEHOME_V2_0_1_NAVEGACION/DIAGNOSTICO_NAVEGACION_V2_0_1.md).

## 2.1.0 — versionCode 6

Prototipo de integración multimedia y acceso opcional a sesiones; resultados físicos parciales.

Evidencia: [LEEME_V2_1.md](docs/historico/DRIVEHOME_V2_1_INTEGRACION_JANCAR/LEEME_V2_1.md).

## 2.2.0 — versionCode 7

Sin paneles multimedia decorativos; personalización Guardar/Cancelar, C30 y accesos simples.

Evidencia: [DRIVEHOME_VALIDACION_V2_2.md](docs/historico/DRIVEHOME_V2_2_IMPLEMENTACION/DRIVEHOME_VALIDACION_V2_2.md).

## 2.2.1 — versionCode 8

Correcciones y persistencia del GPS; instalación confirmada sin pruebas funcionales automáticas.

Evidencia: [RESULTADO_INSTALACION.md](docs/historico/DRIVEHOME_V2_2_1_INSTALACION/RESULTADO_INSTALACION.md).

## 3.0.0-experimental — versionCode 9

Candidato HOME y núcleo nativo; misma app, firma y datos; selección HOME entonces pendiente.

Evidencia: [RESULTADO_INSTALACION.md](docs/historico/DRIVEHOME_V3_0_INSTALACION/RESULTADO_INSTALACION.md).

## 3.1.0-experimental — versionCode 10

Cajón nativo reciclable, catálogo único, búsqueda, favoritos y 50 pruebas API 27; estable según usuario.

Evidencia: [INFORME_CAMBIOS_V3_1.md](docs/historico/DRIVEHOME_V3_1_NATIVE/INFORME_CAMBIOS_V3_1.md).

## 3.2.0-experimental — versionCode 11

Diagnóstico OEM de solo lectura, Bluetooth limitado y sesiones opcionales; 75 pruebas históricas.

Evidencia: [INFORME_DRIVEHOME_V3_2.md](docs/historico/DRIVEHOME_V3_2_INTEGRACION/INFORME_DRIVEHOME_V3_2.md).

Las versiones 1.x/2.x no tienen commits Git locales encontrados; no se crean tags retrospectivos a partir de APK o nombres de carpetas. Las fechas y el alcance completos permanecen en los informes históricos.
# Code28 experimental · cierre visual parcial

Miniaturas de diseños y fondos, conservación de imágenes importadas, acceso al editor
por carátula, iconos de apps sin artes antiguas, cajón más limpio y escala GPS vectorial.
La validación física y las tareas pendientes se describen en `NEXT_TASK.md`.

## Code33 · 10/12/2026
Auditoría sobre code32 (6b63e09). Causa del cierre al volver de Música todavía indeterminada. Ver docs/AUDITORIA_CODE33.md para la próxima captura manual. Sin cambios funcionales ni APK nueva.

## CODEX 2 · Code36 UX · 13/12/2026

- M2 y M3. Barra con acciones principales y menú Más. Inspector por categorías con posición y dimensiones por celda, vista previa, deshacer y cancelación.
- M4. Mayor contraste de las tarjetas nuevas de día, etiquetas, multimedia y dock.
- B1 y B2. El indicador sin lectura se diferencia del cero válido. Reloj Sport con separador visible y cifras tabulares.

## Code37 · CODEX 2 · 14/12/2026

Editor universal con catálogo de 21 widgets, apariencia por perfil y ámbito, paletas HSL, opacidad independiente del texto, estilos, accesos y ajuste directo de las capas de fondo y foto. Continúa en Sport Dashboard y Composición libre. Sin incremento de versión.
