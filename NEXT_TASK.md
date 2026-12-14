## Code37 R3

Validar en la unidad física las fuentes OEM, legibilidad y tacto de los paneles especiales. Conservar la APK anterior y sus datos de recuperación.

## Code37 R2 · próximo paso tras el cierre visual

Recibir el ZIP de siete fondos con manifest.json y SHA256SUMS.txt. Verificar el paquete antes de registrar IDs y activar recursos privados. Panorama C30 es visualmente distinto de los tres fondos del ZIP parcial. La geometría del dock oculto y la prueba en una fuente OEM real siguen separadas.

## Code37 · correcciones funcionales

Fuente `cb7b299840fc4c02965f2f46905ddd284f8c0349` en experimental/code37-functional-refinement. Compilar en Windows con recursos privados y firma original. En el emulador y AC8227L probar la barra oculta y pulsación larga, la aplicación de música ausente, pausada y activa, C30 real y PNG en día/noche, Sport → G con Cancelar, Adaptar y Deshacer. Pendiente confirmar el caso físico de solapamiento con las preferencias originales. CI sintética aprobada, sin instalar ni distribuir. [Contratos](docs/CODE37_CONTRACTS.md)
## Code37 · Refinamiento visual experimental · CODEX 2

Coordinar con CODEX 1 la integración de los IDs autorizados en UniversalStyle.valid y conservar un respaldo anterior. Probar en equipo real las dos alturas, la reasignación de apps y los modelos con multimedia y GPS disponibles y ausentes. Faltan cinco fondos Automotriz y dos Deportivo y texturas.

Fuente `ba3dd6819dc7fc2e805b9cf8e7031b33b3e37b1c`. [Capturas y contratos](docs/code37-visual/README.md)

## Code37 · candidata para emulador

Compilar exactamente la fuente indicada abajo en la PC siguiendo la transferencia. Probar en el emulador API 27 con recursos privados y validar instalación y recuperación con copias aisladas. No instalar CI.

Fuente `1946b9fe9f4b8f9d1e0a1476c6a9f806ed3fe021`. [Transferencia](docs/CODE37_HANDOFF.md) · [Inventario y capturas](docs/code37-integration/README.md)

## Code37 · integración universal

Fuente `d78c77bc67d76228c5050e4ddb28ec0cd87da524`. Preparar la candidata 37 / 4.0.0-extended.12 y repetir CI. Compilar en Windows desde la fuente indicada en la transferencia de la candidata. No instalar ni distribuir CI.

[Inventario](docs/code37-integration/tests.json) · [Contrato](docs/CODE37_CONTRACTS.md)

## Code37 · arquitectura universal

Fuente `72c3519ffdbccc15ba5fc898386c9ac9b7ead71b`. Coordinar con Codex 2 la visibilidad de título y barra, y los mínimos táctiles de G, J y N. Validar en Windows con los recursos privados y después en AC8227L con autorización. Conservar los editores originales hasta verificar equivalencia.

[Contrato](docs/CODE37_CONTRACTS.md) · [Pruebas, archivos y capturas](docs/code37/README.md)

## Code36 · Release Candidate

En Windows preparar un worktree de `23248f8ba30893e806f4946f7e28a5b0d090d6bd` siguiendo [la guía Code36](docs/CODE36_HANDOFF.md). Verificar los 71 recursos inventariados, las 14 miniaturas y el certificado histórico antes de compilar. Conservar la APK y respaldos Code35. La instalación en la radio requiere autorización específica. No instalar ni distribuir la variante CI.

## Code36 · protección A3 y A4

Revisar la fuente `6d075e812178c8f4ebd1f3a0927778310bd9d5a7` frente a `4dcdbae`. En la siguiente validación física comprobar que tras cerrar y abrir HOME se protege la edición posterior a una copia y se puede deshacer tras cancelar. Consultar [los límites de recuperación](docs/CODE36_STABILITY.md).

## Code36 · fase 3 de estabilidad

Auditar `2c19b48c925f3295a8b52e52922a696f34f3b8cf` frente a `f6ca324` siguiendo [la guía de estabilidad](docs/CODE36_STABILITY.md). Validar en AC8227L la restauración con archivos locales y los cambios rápidos de fondo y foto. La versión permanece en 35. No instalar la variante CI.

## Code36 · fase 2 integrada

Codex 2 puede auditar el merge `12cbd37` y la fuente `5a91f98d2a91ed5f99cb45a9454325b208345d15` siguiendo [la guía de integración](docs/CODE36_INTEGRATION.md). Revisar las bajas de widgets, las acciones durante la edición, la herencia nocturna y el retorno al diseño anterior sin perder ajustes. Validar en AC8227L antes de ampliar el alcance. No instalar la APK sintética.

### Antecedentes de ambas ramas

## Code36 · transferencia de personalización en tiempo real

Fuente `b6179176ae39d936163812872117cd0080aba0db` sobre la fundación publicada.
Para integrar el compositor en su fase autorizada, reutilizar los contratos de
[CODE36_FOUNDATION](docs/CODE36_FOUNDATION.md) con un borrador por sesión.
Validar en AC8227L los ajustes continuos de fondo y vehículo, la cancelación y
la ausencia de superposición en 1024×600 y 1024×534.

## Code36 · integración del compositor

Fuente de la Fase 1: `4ba1bd48b011c67fbe97c23c0511312f5ffe932c` en `experimental/code36-foundation`.
Integrar el compositor de Codex 2 mediante el rectángulo en píxeles y el
contrato `Host` de [CODE36_FOUNDATION](docs/CODE36_FOUNDATION.md). Probar HOME,
Ajustes, Apps y las preferencias existentes en 1024×600 y 1024×534. Quedan
por medir fluidez y memoria en AC8227L y validar USB, Bluetooth, FM y GPS en
el equipo. Mantener la firma histórica, la versión y la base Code34.
## Code36 · conexión pendiente con Foundation

El incremento de vista previa continúa desde `ff93721aeb27d865d979b9453f3065764588abb5` en `experimental/code36-grid-pilot`. Consultar [el contrato del piloto](docs/CODE36_GRID_PILOT.md), contrastado con Foundation `7663df9ae5a850d5f089b20af959722961282083`. Coordinar la conexión de las vistas, su ciclo de vida y la resolución del fondo en la siguiente fase autorizada. La persistencia del piloto sigue siendo de sesión.

Pasaron `assembleCi`, `lintCi`, 64 pruebas focalizadas en API 27 y las dos salvaguardas Code34. Queda pendiente validar la interfaz y medir el arrastre en AC8227L.

## Code36 · traspaso del piloto al equipo de integración

El commit del piloto en `experimental/code36-grid-pilot` parte de `fc8eb62a5bad0ade0ce6374c65b866c8aa955857`. Consultar [el contrato de integración](docs/CODE36_GRID_PILOT.md) para montar el host, conectar las vistas y callbacks existentes y reutilizar la instancia de fondos de CODEX 1. Acordar un formato de guardado antes de realizar cambios en las preferencias. La fase entregada conserva los diseños y las preferencias Code35.

Pasaron `assembleCi`, seis pruebas dirigidas del piloto en API 27, `lintCi` (0 errores y 130 advertencias) y dos salvaguardas de Code34. En la siguiente fase autorizada, validar el adaptador real antes de ampliar a otras carátulas. En AC8227L faltan comprobar las acciones reales y medir el arrastre frente al objetivo p95 ≤ 32 ms.

## Code35 · entrega para Windows

Rama `experimental/code35-release-candidate`. Base Cloud `7c1f2a7`. Los cambios visuales y el incremento a `4.0.0-extended.10` (35) están en commits separados.

En la cuenta personal, seleccionar esta rama y restaurar los originales privados según `EXCLUSIONES.json` y `docs/COMPILACION.md`. Usar JDK 17, SDK Android 34, el Gradle Wrapper y el keystore histórico mediante `DRIVEHOME_DEBUG_KEYSTORE`. En Windows, compilar con `.\gradlew.bat :app:assembleDebug`. Verificar paquete `com.ac8227l.drivehome`, versionCode 35 y el certificado con `apksigner`. La variante CI tiene sufijo `.ci`, usa recursos de prueba y carece de la firma histórica. La instalación requiere autorización aparte.

Antes de una futura actualización, conservar la APK de Code34, verificar el certificado y respaldar las preferencias y los datos pertinentes. Android puede rechazar bajar de 35 a 34 mediante una actualización normal. Si hace falta revertir, acordar primero un procedimiento que preserve los datos. La alternativa documentada es recompilar el código de recuperación con versionCode superior, mismo paquete y firma histórica tras verificar compatibilidad de datos. No desinstalar automáticamente ni borrar datos.

La autoradio sigue pendiente de validación física. Quedan disponibles los 23 degradados y la importación local. Los tres fondos originales de Figma son opcionales. Los contenedores A–N mantienen sus capacidades y sus preferencias propias. Sigue pendiente una personalización universal para sus zonas fijas, sin necesidad de incorporarla a Code35.

## Code35 · fase 4

El commit de fuente dcf96be en experimental/code35-visual-final parte de 5e929de e incorpora el incremento visual b08a8a6. El HOME real usa la geometría de Sport, C30 Premium, Media Center y Natural. El estudio usa los mismos espacios para la vista previa y conserva la cuadrícula compartida y el orden guardado. Composición libre sigue vacía hasta que se personaliza.

La galería admite los 23 degradados locales y conserva el selector de documentos para USB y almacenamiento interno. Los tres originales raster de Figma quedan pendientes. Para las históricas se conservan las zonas y los editores compatibles con cada carátula, junto con sus preferencias y acciones. La unificación de sus contenedores queda fuera de este incremento.

Queda pendiente comparar en un dispositivo la legibilidad y las acciones durante el uso real y decidir cuándo incorporar las imágenes. No se requiere migrar preferencias para esta entrega.

## Code35 · siguiente incremento visual

La integración usa la base `67855ae` e incorpora, en este orden, Home `0789a7c`
y Ajustes `1b1cc24`. Codex 2 debe adaptar el segundo incremento al checkpoint
publicado de `experimental/code35-integration`, conservando los eventos de
personalización, el contrato de `VisualLabView.Host` y las preferencias anteriores.
Validar la geometría de HOME y del estudio en 1024×600 y 1024×534.

Mantener los fondos instalados, los degradados y la importación por USB o
almacenamiento interno. Los tres PNG pendientes de Figma quedan fuera del
checkpoint. Mantener intactos los motores protegidos y la versión de Code34
hasta que se autorice la generación de una APK real.

## Code35 · notas previas de Home

Base `67855ae`, rama `experimental/code35-home-ui`. Código verificado en `8033929`.
El tramo siguiente requiere coordinar con CODEX 1 la separación del render del HOME
y sus editores. En esta rama, `VisualLabView` cambia en el render y el reloj, y
`VisualLabState` en los valores iniciales. Mantener los ajustes, los callbacks
de `NativeDriveActivity` y los formatos guardados durante la integración.

Las carátulas A–G y H–N conservan rutas y preferencias distintas. Revisar con el
equipo un adaptador de presentación que mantenga sus identificadores y preferencias
antes de ampliar el compositor universal. Validar luego la geometría en ambos
tamaños y completar las diferencias con Figma, incluida la disposición de Media Center.

Los 30 fondos siguen pendientes de exportación local verificada. Figma generó un
enlace para Carbono naranja, pero el proxy Cloud devolvió HTTP 403 al descargarlo.
Conservar los fondos anteriores, las importaciones personales y la foto opcional
del vehículo. Las presentaciones actuales de reloj se eligen por carátula y la
selección individual queda para el editor coordinado.

## Code35 · notas previas de Ajustes

Fuente local 7681de8 sobre 67855ae. Revisar con Codex 2 los eventos y diálogos de VisualLabView y los accesos de functionalSettings en NativeDriveActivity. Contrastar las siete referencias de Figma cuando haya acceso y comprobar los fondos disponibles, importación USB y uso táctil en la radio. Revisar por separado MediaIncidentTest:42 con el sufijo de paquete .ci.

## Code34 · prueba manual de la candidata · 11/12/2026

La autoradio 8227L_demo tiene instalada la candidata 4.0.0-extended.9 (34) desde 95b4f78. Verificación básica de HOME, Ajustes y logcat completada. Pasaron 344 pruebas y lint registró 0 errores y 129 advertencias.

José realizará la prueba manual con la guía de DriveHome_Code34_Prueba_Fisica. Registrar transiciones multimedia, controles al reducir widgets, perfiles, persistencia, GPS en recorrido, viaje automático, historial y combustible. Queda la validación en el emulador API27 de la PC principal. Mantener el APK code33 y la copia privada con las preferencias y datos previos.

## Code34 · validación en la PC principal · 11/12/2026

Continuar en `experimental/drivehome-visual-code34`. Los incrementos de apariencia, controles multimedia, perfiles día/noche, capas, catálogo y galería quedaron implementados. Usar el emulador API27 existente de la PC principal. Validar las cinco composiciones a 1024×600, los controles multimedia en el tamaño mínimo, el cambio de perfil y la restauración con deshacer. Verificar memoria, imágenes importadas, contraste y legibilidad de los estilos extremos. Las capturas de Robolectric son evidencia local de pruebas.

Al cerrar, ejecutar suite completa y lint sobre la revisión definitiva. Preparar la galería HTML con capturas del emulador y verificar firma histórica, recursos privados y SHA256 antes de la entrega. Conservar código33 y main como base de recuperación.

## Code34 · siguiente incremento del compositor · 11/12/2026

Retomar la rama `experimental/drivehome-visual-code34` con la cuadrícula 3×2 y la galería de composiciones ya integradas. Continuar los estilos de texto y controles restantes y completar los perfiles día y noche. La aplicación individual, favoritos, grupos y las cinco categorías de Ajustes ya están implementadas. Conservar el editor histórico como acceso a los diseños archivados.

La revisión c7f46d3 compiló y pasó lint (0 errores, 126 advertencias). Los 338 casos aprobados de la suite inicial y la repetición aprobada de Ajustes están documentados en STATUS.md. Validar en el emulador API27 del equipo donde está disponible. Comprobar las cinco composiciones, intercambio y combinación de celdas, controles multimedia, imagen importada del vehículo, tipografía, perfiles y persistencia. Preparar la galería HTML con capturas reales y cerrar con suite completa, lint y una sola entrega firmada cuando se cumplan los criterios. Mantener intactos code33, main y la autoradio.

## Próxima sesión · compositor universal code34

Leer AGENTS.md, STATUS.md y docs/CODE34_PROMPT_MAESTRO.md; comprobar rama, HEAD y cambios locales antes de editar. Continuar el prompt maestro desde las secciones 2–7: ampliar la cuadrícula 2×2 y su límite de cuatro widgets, catálogo universal, galería única con miniaturas y opciones de edición, apariencia individual restante, fondos, capas y perfiles día/noche, manteniendo la corrección multimedia y los motores code33 protegidos. Verificar en emulador API27 la imagen propia del vehículo, la tipografía y la personalización de tarjetas, además de las combinaciones de cuadrícula y los cinco diseños activos. No presentar la implementación actual como compositor universal completo.

Recuperar recursos privados y firma como indica STATUS.md sin sobrescribir ni publicar nada. Al cerrar el código definitivo repetir suite completa y lint, comprobar emulador, firma, paquete y recursos, y solo entonces preparar la entrega única solicitada. Mantener main y code33 intactos; no instalar en la autoradio.

## Code34 · continuar personalización visual

Validar en emulador la elección de imagen importada para el vehículo y sus controles de encuadre. Completar fuentes y estilos individuales de los widgets restantes, colores secundarios, bordes, redondeo, márgenes, galería unificada de composiciones y perfiles día/noche. El compositor sigue siendo una cuadrícula 2×2 y conserva un máximo de cuatro widgets; ampliar según el plan. Repetir suite completa y lint tras el código definitivo y preparar la entrega única solo al cumplir los criterios.

## Code34 · validación y tareas visuales pendientes

Validar en emulador las opciones de tamaño, fuente y alineación, el editor y la capa del vehículo. Completar la selección de imagen propia para la capa, tipografías y estilos de los widgets restantes, colores secundarios, bordes, márgenes, galería unificada con miniaturas, catálogo y perfiles día/noche. La cuadrícula actual es 2×2 y no sustituye aún todas las capacidades del compositor solicitado. Repetir suite completa y lint después del código final; preparar la entrega única solo al cumplir los criterios.

## Code34 · continuar personalización

Validar en emulador las fuentes y alineaciones, la capa del vehículo y los tamaños y combinaciones de cuadrícula. Completar tamaño y otros atributos tipográficos, colores secundarios, estilos de tarjeta, selección de imagen propia para la capa de vehículo, galería unificada de miniaturas y perfiles día/noche. Conservación de preferencias y protección de motores obligatorias. Repetir suite completa y lint al cerrar el código definitivo y preparar una sola entrega cuando se cumplan todos los criterios.

## Code34 · continuar compositor y capa del vehículo

Comprobar en emulador las nuevas opciones de posición, escala y opacidad de la foto, incluida orientación frontal/trasera y retorno de ajustes. Añadir selección segura de imagen propia para la capa, más personalización individual, galería de miniaturas y perfiles día/noche; ampliar el catálogo y los tamaños de la cuadrícula. Conservar los respaldos antiguos y el formato de datos funcionales. Tras finalizar, repetir suite completa, lint y validación visual antes de preparar la entrega única.

## Code34 · siguiente paso del compositor

Continuar la validación en emulador: ya se activó la cuadrícula y se trasladó multimedia una vez; faltan combinaciones horizontal/vertical, escalas y botones en ambas áreas útiles. Continuar con el catálogo completo, galería de miniaturas, posición y dimensiones más flexibles, tipografía y apariencia individual, vehículo y perfiles día/noche. No presentar la cuadrícula 2×2 como compositor universal completo. Ejecutar suite completa y lint de nuevo tras el código definitivo; preparar la entrega única solo cuando se cumplan los criterios solicitados.

## Code34 · avanzar compositor tras cuadrícula compartida

Continuar extendiendo la cuadrícula: zonas combinables más allá de una vecina horizontal vacía, posición y dimensiones independientes, y herramientas de edición accesibles sin colisiones. Conservar la opción de posiciones previas y las preferencias históricas. Completar catálogo, galería de miniaturas, apariencia individual (tipografía, más colores, bordes y márgenes), capas de vehículo y perfiles día/noche. Verificar la cuadrícula nueva en el emulador; las capturas locales del checkpoint 35131db no la muestran. Repetir suite completa y lint después de los cambios definitivos antes de cualquier entrega.

## Code34 · compositor: siguiente incremento

Continuar desde este checkpoint sin tocar motores protegidos. Falta una cuadrícula universal con zonas combinables y movimiento/dimensión libre, unificar realmente el editor y la galería con miniaturas, y completar tipos de widget, estilos individuales (tipografía, colores secundarios, bordes, redondeo y márgenes), fondos, capas de vehículo y perfiles día/noche. El selector actual y la composición libre reutilizan VisualLabView, pero no constituyen aún el compositor completo solicitado. El color individual afecta reloj e instrumentos; multimedia conserva sus colores funcionales. Opacidad individual corresponde al fondo de la tarjeta.

Verificar en emulador las cinco composiciones y personalización después de cada incremento, con datos de prueba, y preservar la compatibilidad de importación de copias. Repetir suite y lint tras el código definitivo; solo entonces evaluar la entrega única code34, su versión, firma, recursos y recuperación. Mantener code33 y main intactos; no instalar en la autoradio.

## Code34 · próxima etapa visual

Antes de organización visual, verificar físicamente o en emulador los cuatro estilos seleccionados en sus contenedores, con datos GPS válidos y sin datos, escalas, día/noche y lectura bajo distintas transparencias; probar B/I/L/N y los widgets clásicos configurados. La recreación identificada como Jancar inspirado no equivale a una referencia original confirmada. Mantener la elección por carátula y las preferencias existentes; no modificar motores GPS ni multimedia. Después continuar con la organización visual autorizada.

## Code34 · continuidad tras velocímetros

Validar visualmente en el emulador los ocho estilos, especialmente velocidades simuladas y ambos espacios útiles; comprobar el selector y tamaño en cada composición. Extender la elección del instrumento a carátulas históricas solo mediante adaptación visual acotada y sin alterar GPS, multimedia ni preferencias existentes. Comprobar en la radio únicamente en una fase física autorizada. No se han validado todavía reproducción ni YouTube con esta compilación.

## Code34 · comenzar reorganización visual

Consultar docs/CODE34_SEPARACION_VISUAL.md. Primera tarea: geometría de velocímetros y pruebas de proporción, manteniendo GPS intacto. Antes de cada cambio ejecutar node --test scripts/code34-boundaries.test.cjs y las pruebas Android pertinentes cuando se autorice compilación; esta salvaguarda no sustituye comprobaciones funcionales. Conservar code33 y la configuración multimedia.

## Próximo incremento visual · code34 · 11/12/2026

Partir de la rama experimental/drivehome-visual-code34, basada en code33 09d40aa. Mantener code33 protegido y no alterar multimedia, IMedia, Binder, GPS, combustible, servicios ni el selector de fuente. Antes de cada cambio, identificar propietario y conservar datos y preferencias existentes.

Separación lógica gradual: los motores existentes (por ejemplo MediaCoordinator, GpsWorker, DrivingRuntime y TripTrackingService) mantienen la lógica y el ciclo de vida; MediaState y VisualLabPresenter son puntos existentes que deben evaluarse como estado/puente, sin convertirlos en motores adicionales; VisualLabView y sus componentes se ocupan de la presentación. Este mapa es una guía inicial, no una afirmación de separación completa. Evitar suscripciones duplicadas y no trasladar datos ficticios a producción.

Prioridades posteriores: corregir geometría de velocímetros; unificar carátulas y fondos sin perder preferencias; organizar Ajustes; mejorar iconos; adaptar distribuciones por columnas; mejorar personalización de widgets. Hacer cambios visuales acotados, sin reconstruir componentes existentes. Las pruebas físicas indicadas en STATUS proceden del usuario; YouTube permanece pendiente. Compilar y validar solo cuando se autorice la siguiente fase.

## Prueba física code32

- Probar Música → FM → Música y FM → Bluetooth Audio → Música. Registrar tipo activo, título, estado y tiempo publicado en el diagnóstico.
- Probar el primer HOME visual tras un inicio en frío, cambiar composición y regresar desde otras aplicaciones.
- Probar fondos diurno y nocturno, importación desde USB e interno, favoritos y consumo de memoria en la autoradio.
- Confirmar GPS durante recorrido, odómetro, interrupciones y mantenimiento.
- Continuar la unificación de carátulas históricas y nuevas y el ajuste avanzado de fondos históricos. Probar las fotos frontal y trasera originales del Voleex C30 como capa independiente de Visual Lab.

## Drive Home Extended code31 · 10/12/2026

Fuente de la APK c71525de3ff4728e82d8676a1226eff34949e408. Integración 8895294 sobre code30 y Visual Lab 2.
Versión 4.0.0-extended.6 (31), paquete com.ac8227l.drivehome, minSdk y targetSdk 27.
56 pruebas focalizadas y 311 de la suite completa en 38 suites, sin fallos ni omitidas.
Lint con 0 errores y 115 advertencias. Firma histórica y 52 recursos originales verificados byte por byte.
SHA256 del APK e760d49f95323386203f7b4ea580f461883fb477b4f4f4aae3c375f7734c21b4.

Se corrigen los puntos de integración de NativeDriveActivity para conservar la observación multimedia en el HOME visual, liberar la vista previa en carátulas clásicas y permitir acciones de apps con la vista previa activa. El HOME visual aplica el brillo y el modo nocturno compartidos y construye la vista al disponer de sus dimensiones. Se comprueba la continuidad de una única suscripción GPS con viaje activo en HOME histórico y visual bajo Robolectric API 27.

La entrega local está en el Escritorio en DriveHome_Code31_Prueba_Fisica. Code30 queda como respaldo. Pendiente la prueba física en la AC8227L de cambio FM/USB/A2DP, registro GPS con otra app delante, guardado con selector de fecha y selección y restauración de composiciones. Pendientes el emulador, la medición de rendimiento y la migración histórica incompatible. La vista previa conserva su composición inicial. Se eligen otras composiciones desde Ajustes.

## Code31 · siguiente tarea: validar la integración

Base funcional `2347363553c414227ed9c8d667150a12625455c8` + Visual Lab 2 `acce583154ae1f86533dc56ed76a8e305cf8eb7d`, rama `experimental/drivehome-code31-integration`. Los checkpoints de origen están preservados. La integración de código incorpora las cinco composiciones seleccionables, GPS continuo autorizado, fecha civil y multimedia compartida. Los informes anteriores, incluido docs/visual-lab/INTEGRACION_CODE30.md, son antecedentes de ramas separadas.

Codex: comprobar estado local antes de cambiar de rama; usar un worktree independiente si hay cambios ajenos. No reconstruir code30 ni reimplementar Visual Lab. Verificar el ciclo de vida del HOME nuevo con viaje activo, permisos, cambios FM/USB/A2DP, retorno desde otras apps, ajuste y restauración de composiciones, persistencia de datos y una única suscripción GPS. Ejecutar pruebas focalizadas Code30TrackingTest, Code30VehicleDateTest, VisualLabTest y NativeSettingsMenuTest, después la suite completa y lint. Revisar compatibilidad con API27. Compilar una APK experimental code31 únicamente después de confirmar recursos originales y firma histórica; no sustituir la clave ni incorporar recursos privados a GitHub. Generar SHA256, guía de instalación/recuperación y capturas de las pantallas modificadas. Mantener la advertencia de migración histórica y no instalar automáticamente. Publicar resultados reales en esta rama, no fusionar main.

Pendientes visuales de acce583: tema claro completo, favoritos del cajón/cuadrícula independientes, personalización de widgets y modelos de instrumentos más amplia, selectores visuales, composición vacía y mejoras de centro de control; evaluar tras validar el conjunto, no duplicar trabajos locales aún no publicados. Pruebas en emulador, rendimiento y autoradio pendientes. No se ha generado la APK code31.

## Drive Home Extended code30 · 09/12/2026

Fuente de la APK b5f176fa2eea6284964f50433a1c3808c50daa46 en experimental/drivehome-visual-personalization.
Versión 4.0.0-extended.5 (30), com.ac8227l.drivehome, API 27.
294 pruebas verificadas en 37 suites. Se repitió Code30VehicleDateTest tras corregir la espera del selector de fecha en el ensayo. Lint con 0 errores y 107 advertencias.
Firma histórica y 52 recursos originales verificados dentro del APK. SHA256 19285ab3276602a9c0b52b1a2e788e71601adbd1e3be3a7e5fa7a224ea37b2ec.

El viaje manual y la distancia diaria explícitamente autorizados comparten GPS y SQLite con el HOME y continúan bajo la notificación silenciosa Odómetro. Los segmentos aceptados se suman una sola vez incluso con ambos modos activos. Los formularios usan fecha civil por selector y calculan el precio por litro desde el importe y la cantidad.

Entrega local en el Escritorio, DriveHome_Code30_Prueba_Fisica. Code29 permanece en su carpeta original. Falta comprobar en la AC8227L un recorrido comparable al reportado por el propietario, con YouTube u otra app delante, interrupción y recuperación GPS, y guardado de carga y mantenimiento con la zona horaria de la unidad. Los resultados multimedia físicos de code29 siguen pendientes.

## Visual Lab 2 · continuidad

Se integraron las composiciones con el HOME optativo, manteniendo la vuelta a las
carátulas históricas; la configuración visual usa preferencias independientes.
El dock reutiliza el selector nativo de actividades y conserva favoritos por
composición. El centro de control, fondos y encuadre se respaldan por composición.
El editor usa posiciones de cuadrícula y tamaños 70/85/100, no arrastre libre.
Multimedia muestra únicamente datos y acciones publicados por el motor compartido.
Verificación local: 302 pruebas aprobadas y lint 0 errores/113 advertencias. Las
capturas API27 son simuladas y no sustituyen pruebas en emulador o en autoradio.

Pendiente: validación en emulador y en autoradio, perfil de memoria/rendimiento,
tema claro completo y traslado privado de imágenes personalizadas junto al respaldo.
El widget de cuadrícula de aplicaciones y los favoritos del cajón aún utilizan la
configuración histórica/global; el dock sí es independiente. No se recuperó ni reconstruyó code30 y no se inició
code31. Antes de integrarlos, comparar sus propietarios y preferencias reales;
no fusionar motores por rutina. No se ha preparado una APK candidata.

## Drive Home Extended code29 · 09/12/2026

Fuente de la APK: 27c81f838c2db6e46b0b3f12ac6f8fb0ce9c450b. Rama experimental/drivehome-visual-personalization.
Versión 4.0.0-extended.4 (29), com.ac8227l.drivehome, API 27.
Compilación correcta. 288 pruebas aprobadas en 35 suites tras repetir JancarImediaUiTest con la aserción de desconexión corregida. Lint 0 errores y 105 advertencias.
Certificado histórico verificado. 71 recursos restaurados localmente, 52 verificados byte por byte dentro del APK.
SHA256 del APK: e90053c51c1a9c30a4013ad40978fd4c6fce6b9ab251b55dec83b476ef44c030.

IMedia se activa por defecto, respeta la desactivación guardada y conserva los comandos 15–19.
Los indicios de cambio adelantan la consulta de fuente. El estado recibido guía los controles.
La frecuencia FM se muestra en MHz cuando el título coincide con el formato de RadioService/IVIRadio.
El APK y las vistas A–N de Robolectric API 27 quedan en el Escritorio en DriveHome_Code29_Prueba_Fisica. Se incluye code28 recompilado desde 564efba como recuperación.

Pendiente: probar cambios FM, USB, A2DP y sesión Android en la autoradio, comparar la frecuencia y los contadores con sus apps originales y comprobar recuperación de la conexión. La migración desde instalaciones históricas incompatibles sigue pendiente, con la advertencia de instalación limpia y respaldo previo.

## Extended · 09/12/2026

Code26 añade un centro de control ordenable por carátula, efectos táctiles nativos en H–N, distancia diaria opcional con las muestras del GPS compartido y tres montos rápidos de combustible. El tanque usa 40 L como capacidad configurable inicial.

Activar distancia automática desde Mis viajes. Los segmentos válidos actualizan el odómetro y el historial por fecha local incluso sin iniciar un viaje manual. Las estadísticas de tiempo y velocidad de la grabación automática quedan pendientes. Se mantiene el ciclo de vida existente del GPS y su autorización para segundo plano.

Pendientes del Plan Maestro: aplicación más amplia de las referencias visuales a A–N, favoritos y catálogo completos por carátula, montos rápidos configurables, estadísticas automáticas por período y validación física. La apariencia de Dash Car Launcher y DashFlow fue consultada como referencia. No se importaron recursos ni código externo en code26.

## Plan maestro integral · 09/12/2026

Rama experimental/drivehome-visual-personalization, base 9506ebb. Primer incremento: alternancia IMedia 17 con validación de ruta, órdenes explícitas 15/16 separadas, reconexión tras timeout sin repetir órdenes, acceso Multimedia en H–N, nombres retirados de HOME y carga rápida en PYG con el kilometraje estimado existente.

Pendientes: validación física IMedia/GPS, personalización integral, centro de control por carátula, viajes automáticos y ampliación de estadísticas. Conservar la firma histórica, Jancar y el code24.

# Continuidad tras candidata code24 — 07/12/2026

Rama: experimental/consolidacion-funcional-20261206.
Base aprobada: 9983d62. Fuente final: 085c38cc9903d33dca490bb938a46e973cdf91d5.
Leer AGENTS.md, PLANS.md, STATUS.md y docs/v40/componentes-nativos-code24/CONTINUIDAD.md
junto con VERIFICACION.json. Las fases anteriores permanecen como historial.

HECHO — NO REPETIR
- MediaPanelView persistente: bind de propiedades cambiadas; foco/scroll/dialogos.
- Liberacion explicita y proteccion ante cierres tardios/reapertura.
- Estado actual y validacion de rutas al usar controles retenidos.
- Glifos persistentes G/Universal/Compact; desconocido conserva acciones explicitas.
- NativeUi y recursos compartidos aplicados a componentes nativos sin redisenar A-N.
- 281 pruebas aprobadas en34 suites (273 existentes +8 nuevas), lint0/100 y assembleDebug.
- Firma historica, paquete, API27, 71 originales locales y52 recursos de produccion verificados byte por byte en APK.
- Preferencias/formatos/motores/manifiesto intactos respecto de9983d62.

ENTREGA
Escritorio/DriveHome_24_Experimental/DriveHome-code24-CANDIDATA-EXPERIMENTAL.apk
VersionName 4.0.0-experimental-native.1; codigo24, libre al comprobar ramas.
SHA256 d912ca0382c364e44b4f8dc174d9eb93eb7307b3e652f1cd057a456ff93775de.
La APK code23 del Escritorio sigue intacta (SHA0aba8a8b...); no sobrescribirla.
La candidata24 sirve para validacion fisica manual, limpia o actualizacion normal
compatible desde23 si coincide la identidad/firma. No se inspecciono la instalacion
actual de la radio ni se instalo nada automaticamente. No forzar downgrade.

SIGUIENTE
Recoger resultados fisicos con version/hash: controles USB/FM/A2DP, centro conocido/
desconocido, titulo/artista/portada, retorno de apps, foco/scroll y cierres/reapertura.
Correlacionar GPS con permiso/proveedor/edad/rechazos/latencia antes de alterar filtros.
La intermitencia GPS y los metadatos reales siguen pendientes; no declararlos resueltos.
Si se reporta un defecto, reproducirlo acotadamente sobre este checkpoint y conservar
la evidencia. Seguir consolidando componentes por incrementos, sin reescribir las14
caratulas ni crear propietarios multimedia/GPS adicionales.

ENTORNO Y SEGURIDAD
C:/APK aUTO RADIO/drivehome-v37; JDK17/Gradle8.4/AGP8.1.4/SDK34 existentes.
La clave historica y los recursos excluidos permanecen locales, fuera de Git.
No generar claves/imagenes sustitutas; consultar EXCLUSIONES.json y build-local.ps1.
No modificar main, Jancar, firmware, MCU, CANBUS, ACC o camara. No root ni instalacion
automatica. Para probar, conservar Jancar original accesible e intacto.

Validacion code25: 281 pruebas aprobadas, lint 0 errores/101 advertencias. Firma historica/API27 verificadas. Fuente 5f5e3b8. SHA256 b4d0f635ea12090660a1b5d8b5dc2e9d9e6bb695cd4eea6a7643bb24deb8d8c3. Entrega local en Escritorio/DriveHome_25_Experimental.

Extended code27 (644965e40b7b4acd44430cbdb2daa449ee532349). 282 pruebas, lint sin errores y 101 advertencias. Firma historica, API27 y 52 recursos originales comprobados. SHA256 85ebb93e3d41e7f6055372a533ddc37a2817eef98af684bdbe72563c33b407bf.
Pendientes: modernizacion A–N, widgets, favoritos por caratula y mantenimiento. Validacion fisica pendiente.
## Incremento posterior a code27 · en curso

Base aprobada: e7b1437, rama experimental/drivehome-visual-personalization.
El editor de accesos marca favoritos independientes por carátula, conservados en
el respaldo de personalización; el selector reutiliza filas y admite actividades.
El catálogo de widgets comparte su entrada entre HOME y personalización, y permite
ordenar explícitamente. El dock usa un layout adaptado de Dash Car Launcher; ver
THIRD_PARTY_NOTICES.md. Las 14 capturas locales se generan mediante PhysicalPolishTest.

Pendiente para cerrar este encargo: modernización integral de A–N y reutilización
funcional adicional de Dash Car Launcher y DashFlow; verificar navegación, favoritos,
orden y sustitución de widgets en todas las carátulas y producir una candidata con
código de versión nuevo. No distribuir como candidata la compilación de desarrollo
que conserva versionCode 27. La APK code27 anterior es el respaldo.

## Cierre visual experimental · code28

La galería usa 14 miniaturas privadas generadas localmente desde capturas de prueba;
`scripts/generate-layout-previews.ps1` permite regenerarlas sin publicarlas. La pestaña
de fondos tiene miniaturas y conserva los archivos importados que otras carátulas usan.
El editor de aplicaciones abre para la carátula elegida, el dock y el cajón reducen
recuadros, los iconos de aplicaciones se cargan desde el sistema y la escala GPS se
dibuja sin valores inventados. Se conserva la configuración funcional previa.

Pendientes: separar por completo los ajustes funcionales heredados de la pestaña de
accesos; profundizar la reutilización funcional de DashFlow y el rediseño individual
de A–N; validar con apps y sensores reales en la autoradio. La reconciliación v3.6
histórica no se ha resuelto en este incremento: no afirmar compatibilidad de datos
de actualización desde esa base. La carpeta code27 se conserva como recuperación.

## Code33 · 10/12/2026
Auditoría sobre code32 (6b63e09). Causa del cierre al volver de Música todavía indeterminada. Ver docs/AUDITORIA_CODE33.md para la próxima captura manual. Sin cambios funcionales ni APK nueva.

## CODEX 2 · Code36 UX · 13/12/2026

Integración pendiente con la rama de estabilidad de CODEX 1. Conservar sus casos de prueba y los del inspector. Validar en AC8227L con recursos originales la lectura al sol, el teclado en 534 px, el tacto del dock y el paso de GPS sin datos a vehículo detenido. Repetir en día y noche.

## Code37 · Integración pendiente de CODEX 1

Ver [contrato del editor](docs/CODE37_EDITOR.md). Integrar ajustes y referencias con las operaciones de copia, restauración, respaldo e historial A3/A4. Sustituir la asociación temporal por título por un ID estable de plantilla. Verificar el borrador al cambiar el tamaño de ventana y con teclado HEX. Validar en hardware tras integrar.
