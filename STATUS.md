## Code37 R3

Code37 R3 integra los siete fondos internos verificados y recupera el área del dock oculto conservando la cuadrícula guardada.

## Code37 R2 · cierre visual

Base f8cf705. WallpaperShelf ocupa la altura útil de la ventana y conserva tres columnas por dos filas. La elección de fondo solo modifica el fondo del perfil en edición. El ZIP local contiene tres fondos y tres miniaturas con hashes en manifest.json. No contiene SHA256SUMS.txt ni los otros cuatro fondos. Las siete reservas permanecen deshabilitadas hasta recibir el paquete completo.

El HOME omite la configuración Multimedia y oculta accesos no resolubles sin escribir sus preferencias. Reasignar desde Accesos y ajustar Multimedia en Ajustes.

## Code37 · correcciones funcionales

Fuente `cb7b299840fc4c02965f2f46905ddd284f8c0349` desde `058e4e5`. API 27 con Robolectric, 1024×534 y 1024×600. 48 suites, 426 pruebas correctas, 420 originales cotejadas por nombre y seis de FunctionalRefinementTest. Cero omitidas. Cinco salvaguardas correctas. assembleCi y lintCi correctos, 137 advertencias. Sin validación física ni recursos privados. Mantener versionCode 37.
## Code37 · Refinamiento visual experimental · CODEX 2

assembleCi, testCiUnitTest y lintCi completados. Pasaron 420 pruebas originales y 8 nuevas sin omisiones, además de las cinco salvaguardas. Lint registró 0 errores y 137 avisos. Capturas de Robolectric API 27 en ambas resoluciones. Sin validación física de este incremento.

Fuente `ba3dd6819dc7fc2e805b9cf8e7031b33b3e37b1c`. [Capturas y contratos](docs/code37-visual/README.md)

## Code37 · candidata para emulador

Candidata para prueba local, 37 / 4.0.0-extended.12. Las dos ejecuciones de CI pasaron 420 pruebas y cinco salvaguardas, assembleCi y lintCi sin errores. Pendiente validación en el emulador y la radio.

Fuente `1946b9fe9f4b8f9d1e0a1476c6a9f806ed3fe021`. [Transferencia](docs/CODE37_HANDOFF.md) · [Inventario y capturas](docs/code37-integration/README.md)

## Code37 · integración universal

Fuente `d78c77bc67d76228c5050e4ddb28ec0cd87da524`. Integración validada en CI con recursos sintéticos. Pasaron 420 pruebas, cinco salvaguardas, assembleCi y lintCi. Hay 137 advertencias de lint y ningún error. Falta probar el teclado del sistema, los recursos privados y el hardware.

[Inventario](docs/code37-integration/tests.json) · [Contrato](docs/CODE37_CONTRACTS.md)

## Code37 · arquitectura universal

Fuente `72c3519ffdbccc15ba5fc898386c9ac9b7ead71b`. Galería de 19 carátulas y compositor universal optativo. API 27 local, 403/403 pruebas, cinco salvaguardas, assembleCi y lintCi correctos con 137 advertencias. Falta validación física. No instalar CI.

[Contrato](docs/CODE37_CONTRACTS.md) · [Pruebas, archivos y capturas](docs/code37/README.md)

## Code36 · Release Candidate

Candidata 36 / 4.0.0-extended.11. Fuente exacta para Windows `23248f8ba30893e806f4946f7e28a5b0d090d6bd`. Merge `7c7a494` de estabilidad y UX. Pasaron 395 pruebas de 45 suites, sin fallos ni omisiones, las cinco salvaguardas, assembleCi y lintCi con 0 errores y 135 advertencias. Las diez capturas de Robolectric API 27 son sintéticas. Quedan la compilación privada Windows y la prueba física. [Guía de transferencia](docs/CODE36_HANDOFF.md).

## Code36 · protección A3 y A4

Fuente `6d075e812178c8f4ebd1f3a0927778310bd9d5a7` sobre `4dcdbae`. Ambas regresiones se reprodujeron antes del cambio. CI offline con assembleCi, testCiUnitTest y lintCi completada. Pasaron 393 pruebas de 45 suites sin fallos, errores ni omisiones, incluidas 10 de DashboardBackupTest y 7 de DashboardIntegrationTest. Lint registró 0 errores y 135 advertencias. Se mantiene el aviso «unimplemented» del decodificador de Robolectric sin prueba fallida. Pasaron las cinco salvaguardas con la huella actualizada de DashboardStore. Sin validación física.

## Code36 · fase 3 de estabilidad

Fuente `2c19b48c925f3295a8b52e52922a696f34f3b8cf`. CI offline completada con assembleCi, testCiUnitTest y lintCi. Pasaron 386 pruebas en 45 suites sin fallos, errores ni omisiones y las cinco salvaguardas. DashboardBackupTest 4, DashboardIntegrationTest 6, DashboardPilotTest 9, WallpaperRendererTest 6, VisualLabTest 51 y MediaIncidentTest 12. Robolectric API 27 en 1024×600 y 1024×534. Se mantiene el aviso de decodificador «unimplemented» sin fallo asociado. Lint registró 0 errores y 135 advertencias. Las dos nuevas sugieren apply en las escrituras de reversión, donde se mantiene commit síncrono. Sin APK de publicación.

## Code36 · fase 2 integrada

Fuente `5a91f98d2a91ed5f99cb45a9454325b208345d15` en `experimental/code36-integration`.
La ejecución offline de assembleCi, testCiUnitTest y lintCi terminó correctamente. Pasaron 377 pruebas en 44 suites, sin fallos, errores ni omisiones. Incluye Grid Pilot 9, integración 5, fondos 4, VisualLab 49 y MediaIncident 12. Lint registró 0 errores y 133 advertencias. Pasaron las cinco salvaguardas. Robolectric emitió un aviso del decodificador de imágenes «unimplemented» sin fallo asociado. Las cuatro capturas se revisaron tras corregir el dibujo inicial de la barra.

[Contratos, pruebas y pendientes de hardware](docs/CODE36_INTEGRATION.md). CI sintética, sin emulador AVD, instalación ni pruebas físicas. No se generó APK de publicación.

### Antecedentes de ambas ramas

## Code36 · ajuste final de fundación

Fuente `b6179176ae39d936163812872117cd0080aba0db` sobre `7663df9`.
El editor muestra fondo y foto del vehículo en tiempo real sobre un borrador.
Los cambios de apariencia conservan los recursos decodificados y las cargas
pendientes. Guardar confirma los cambios y Cancelar conserva las preferencias.

Pasaron las cinco salvaguardas y 363 pruebas en 42 suites CI
API 27, sin fallos, errores ni omitidas. Lint registró 0 errores y
129 advertencias. Las pruebas nuevas cubren reutilización de carga,
continuidad de píxeles, retención de la vista del vehículo y cancelación.
La comprobación visual en la unidad AC8227L sigue pendiente.

## Code36 · Fase 1, fundación y estabilidad

Fuente `4ba1bd48b011c67fbe97c23c0511312f5ffe932c` sobre `fc8eb62`.
Renderer de fondo compartido, área de widgets proporcional y centrada en
composiciones modernas, y navegación protegida por la época de pantalla.
Los cinco controles de integridad de Code34 y Code35 pasaron.

`testCiUnitTest` aprobó 360 pruebas en 42 suites, con 0 fallos, errores u
omitidas. `lintCi` registró 0 errores y 131 advertencias. Evidencia
de Robolectric API 27 con recursos sintéticos; quedan pendientes la validación
física y las métricas de fluidez y memoria en AC8227L. La versión, el paquete,
la firma, los motores y la persistencia funcional siguen iguales.
## Code36 · vista previa del compositor

Checkpoint inicial publicado y verificado en GitHub: `ff93721aeb27d865d979b9453f3065764588abb5`. El compositor aplica la apariencia y la geometría al borrador mientras se editan. Mantiene el mismo árbol de widgets durante los cambios y guarda en memoria.

Pasaron `assembleCi`, `lintCi` (0 errores, 130 advertencias), las 9 pruebas del piloto y 55 de regresión, además de ambas salvaguardas Code34. Se verificaron 1024×600 y 1024×534 en Robolectric API 27. Ver [contrato del piloto](docs/CODE36_GRID_PILOT.md) para la conexión pendiente con Foundation.

## Code36 · piloto de cuadrícula, fase 1

Rama `experimental/code36-grid-pilot`, base exacta `fc8eb62a5bad0ade0ce6374c65b866c8aa955857`. Sport Dashboard y composición libre usan el mismo renderizador experimental 12×6 en HOME y edición. El host de pruebas conserva los datos de edición en memoria y permite probar los gestos sin lanzar aplicaciones OEM.

Pasaron `assembleCi`, las seis pruebas focalizadas de `DashboardPilotTest` en Robolectric API 27 y ambas salvaguardas de Code34. `lintCi` registró 0 errores y 130 advertencias. Las dos capturas documentan HOME a 1024×600 y edición a 1024×534. Quedan pendientes el adaptador real, la persistencia coordinada y la validación física del rendimiento. Ver [contrato del piloto](docs/CODE36_GRID_PILOT.md).

## Code35 · cierre Cloud · 12/12/2026

Candidata `experimental/code35-release-candidate`, desde `7c1f2a7`.
Cambios visuales en `289b3c2` y metadatos de versión en `e31f851`.
Versión `4.0.0-extended.10`, versionCode 35. Se mantienen el paquete de producción, la firma configurada y los motores protegidos.

`assembleCi` y `lintCi` completaron. Lint registró 0 errores y 130 advertencias.
La única pasada completa de `testCiUnitTest` aprobó 356 de 357 pruebas en 41 clases.
`TouchNavigationTest.actualTouchesOpenAdminAndEachTileExclusively` falló al abrir Ajustes en A a 1024×600. La repetición aislada de esa misma prueba pasó sin cambiar el código. Ambas salvaguardas de Code34 pasaron.

Las pruebas cubren el renderizado de las tres alineaciones del velocímetro, ausencia de GPS y 0 km/h, el HOME a 1024×600 y 1024×534, las preferencias anteriores, favoritos, pulsación prolongada, navegación y editores. Quedan pendientes la compilación real en Windows con el certificado histórico y la validación física. Ver `NEXT_TASK.md` para el traspaso y la recuperación de Code34.

## Code35 · fase 4, consolidación visual · 12/12/2026

Fuente `dcf96be` sobre `5e929de`. Las cuatro distribuciones se conectaron al HOME
y al estudio. Composición libre conserva su inicio vacío. La galería valida
23 degradados y conserva la importación desde el selector de Android. Las
históricas conservan sus acciones, editores y capacidades por contenedor.

`assembleCi`, `testCiUnitTest` y `lintCi` completados. Pasaron 355 pruebas de
41 clases sin fallos ni omitidas. Lint registró 0 errores y 128 advertencias.
Pasaron ambas salvaguardas de Code34. Las diez capturas provienen de la actividad
Android en Robolectric API 27 a 1024×600 y 1024×534. Quedan pendientes la prueba
física y las tres imágenes originales de Figma.

## Code35 · fase 3, integración y estabilidad · 12/12/2026

Base protegida `67855ae0266babb310b4bc7e8774695bd1a2fff6`.
Se incorporaron Home `0789a7c60a1d6bcb7f0d33871831df405085bdbb` y después
Ajustes `1b1cc24382a0289da49568dbb744af4eaac6052f`. En `VisualLabView.java`
se conservaron los relojes actualizados por `tick()` y `renderAppearance()`,
junto al menú por pulsación prolongada, el estudio, los editores y los eventos
de Ajustes. Las tres notas de continuidad preservan la evidencia de ambas ramas.

Se mantuvieron intactos los motores, la lógica de repositorio y persistencia,
el manifiesto, la firma configurada, el identificador y la versión. Se conservan
los recursos existentes, los degradados y la importación local de archivos.
Los PNG de Figma quedan pendientes conforme al alcance aprobado.

La variante CI se compiló con recursos sintéticos y sin firma
(`com.ac8227l.drivehome.ci`, API 27, versión 34). En la suite completa
`testCiUnitTest` de Robolectric API 27 pasaron 350 de 351 pruebas en 40 clases,
sin errores ni omitidas. El único fallo fue
`MediaIncidentTest.androidGrantForExactComponentAllowsQueryWhileListenerConnects`
(línea 42). También falló en la comprobación aislada del checkpoint Code34 con
la misma variante. El fixture registra el componente del paquete de producción,
mientras la variante CI usa el sufijo `.ci`. Se conservaron el test y el motor.

`lintCi` registró cero errores y 131 advertencias. Pasaron las dos salvaguardas
de `scripts/code34-boundaries.test.cjs`. La suite cubrió Ajustes, menú rápido,
estudio, catálogo de 21 widgets, galería, Mi vehículo, selección e importación
local de imágenes, respaldos, perfiles, preferencias anteriores y acciones
multimedia simuladas. La geometría y la interacción de HOME y del estudio se
comprobaron en 1024×600 y 1024×534.

Las capturas sintéticas de 1024×600 están en `build/local-captures/visual-lab`
y `build/local-captures/VEHICLE_GPS` del entorno de pruebas. Los XML, HTML y
capturas quedan en Cloud. No hubo validación en radio, USB físico ni APK real.
Para la APK real, recuperar los recursos privados del inventario, conservar y
verificar el certificado histórico, ejecutar compilación, pruebas y lint de
la variante real, y comprobar paquete, API 27, versión y SHA-256 del artefacto.

## Code35 · primer incremento visual en Cloud

`experimental/code35-home-ui` parte de `67855ae`. Implementación `8033929`.
Las cuatro composiciones predefinidas usan velocidad GPS en su configuración nueva,
con autonomía opcional. Composición libre sigue vacía y CarPlay archivada conserva
su configuración inicial. Las vistas muestran hora local, velocidad y estado
multimedia desde los propietarios existentes. Los estilos numéricos de velocímetro,
el catálogo de widgets y las preferencias de Code34 siguen siendo compatibles.

`assembleCi` aprobado con recursos sintéticos. En Robolectric API 27 pasaron 82
pruebas focalizadas de seis clases, sin fallos, errores ni omitidas. Incluyen
geometría a 1024×600 y 1024×534 y acciones multimedia simuladas. Pasaron las dos
salvaguardas de separación visual. Emulador, prueba física y producción pendientes.

Se consultaron las referencias aprobadas en Figma. La descarga de fondos está
bloqueada por HTTP 403 del proxy Cloud. El tramo conserva las 14 carátulas
históricas y deja pendiente su modernización integral.

## Code35 · Interfaz de ajustes · 12/12/2026

Rama experimental/code35-settings-ui, fuente 7681de8. Compilación sintética assembleCi y 60 pruebas dirigidas API27 aprobadas. Lint CI registró 130 advertencias y cero errores. Durante el desarrollo pasaron 346 de 347 pruebas en 40 suites. Falló MediaIncidentTest:42. Tras restituir el campo de respaldo y ajustar etiquetas, se ejecutaron las cuatro suites de interfaz. Figma devolvió HTTP 403. La validación física queda pendiente.

## Code34 · candidata experimental instalada · 11/12/2026

APK 4.0.0-extended.9 (34), compilada desde 95b4f78. Paquete com.ac8227l.drivehome, minSdk y targetSdk 27. Verificados el certificado histórico, 52 recursos originales byte por byte y 14 miniaturas privadas. SHA256 20f654836277125f8bebc11d37780b47ff7dc51c0372019b59161f564e737740.

Suite completa de 344 pruebas en 40 suites, con 0 fallos y 0 omitidas. Lint 0 errores y 129 advertencias. Pasaron las salvaguardas de los motores code33 y se verificó la conservación de las llamadas de reanudación multimedia de NativeDriveActivity.

Actualización ADB desde code33 en 8227L_demo estacionada, con firma compatible y respaldo privado legible de preferencias, bases de datos y archivos. Android confirmó versión code34, arranque y foco. Se comprobaron HOME y Ajustes y no se registraron excepciones fatales inmediatas de Drive Home. Los 52 recursos empaquetados, las miniaturas y el respaldo privado permanecen locales.

Pendientes: prueba manual de multimedia, GPS, viajes, combustible, combinaciones visuales y emulador API27 de la PC principal. Entrega local en el Escritorio, carpeta DriveHome_Code34_Prueba_Fisica.

## Code34 · apariencia, perfiles y galería · 11/12/2026

Continuación desde `8e8eb0c`. El compositor reutiliza VisualLabView y VisualLabPresenter para tipografía, grosor, alineación, tamaño, formato de números y colores por widget, con fuente, texto y tarjeta generales. Los controles multimedia conservan su enlace existente y permiten personalizar orden, iconos, color y superficie.

Cada composición tiene un perfil nocturno independiente para fondo, degradado, encuadre, vehículo, widgets y controles. La cuadrícula y las aplicaciones se comparten entre perfiles; se conserva la lectura de las preferencias nocturnas anteriores. La galería permite filtrar favoritos, editar ambos perfiles, duplicar y restaurar con deshacer. Los fondos tienen filtros por categoría. El catálogo incorpora Estado GPS y Accesos rápidos sobre las funciones existentes.

Validación en Robolectric API27 por incrementos: 2 pruebas de tipografía y multimedia, 3 de perfiles y capas, 42 de Visual Lab y Ajustes y 4 de verificación final, todas aprobadas en sus respectivas corridas. La salvaguarda de los motores code33 pasó. Quedan la validación en el emulador de la PC principal, las capturas y el cierre de entrega.

## Code34 · ampliación del compositor · 11/12/2026

Continuación de `955ea1b`. La cuadrícula 3×2 admite seis widgets y combinaciones de zonas sin solapamiento. Se conservan las posiciones de 2×2, las distribuciones originales y los respaldos previos. La galería de inicio muestra miniaturas generadas por Visual Lab, con vista previa, edición y favoritos. El catálogo visual añade presentaciones multimedia y métricas de consumo y tiempo, reutilizando MediaPanel y VehicleRepository. El editor añade margen interior, etiqueta opcional en reloj e instrumentos, acento nocturno y fondo sólido o degradado.

Ajustes reúne las acciones existentes en cinco categorías. El catálogo admite widgets de aplicación individual, favoritos y grupo con datos del selector y editor existentes. Se corrigió el guardado independiente del margen y la visibilidad de etiquetas detectado en VisualLabTest. El control de alcance contra code33 pasó.

Código validado en c7f46d3. La suite inicial ejecutó 339 pruebas en 40 clases. Pasaron 338 y falló la prueba de navegación que esperaba las nueve categorías antiguas. Se actualizó esa prueba para comprobar las cinco categorías y la conservación de la suscripción GPS. La repetición focalizada aprobó las dos pruebas de Ajustes. Lint terminó con 0 errores y 126 advertencias. Recuperados los 71 recursos por SHA-256, las 14 miniaturas privadas y la firma histórica. No se detectó un emulador API27 disponible en este equipo. La validación en autoradio y la entrega definitiva siguen pendientes.

## Code34 · cierre de sesión · 11/12/2026

Rama experimental/drivehome-visual-code34; base funcional protegida code33 09d40aa. El prompt vigente está en docs/CODE34_PROMPT_MAESTRO.md. Este checkpoint incluye la personalización individual de tarjeta (color, borde opcional y esquinas), con valores heredados y respaldo. Ya se implementaron controles multimedia visibles al mover o reducir, cinco composiciones activas con anteriores conservadas, composición libre y duplicación deshacible, cuadrícula 2×2 con permutas y combinación segura, instrumentos compartidos, tipografía y tamaño por widget compatibles, y capa opcional del vehículo con imagen importada, posición, escala y opacidad.

La ejecución focalizada que ya estaba en curso al solicitar el cierre terminó con 68 pruebas aprobadas en 7 suites y assembleDebug correcto. No se iniciaron pruebas ni compilaciones después de la orden de cierre. La última suite completa verificada fue de 327 pruebas y lint 0 errores/120 advertencias sobre 35131db, anterior a los cambios posteriores; repetir ambas al finalizar la implementación. No se ha validado físicamente el incremento y no existe una entrega final code34. Las capturas locales de 35131db y de la cuadrícula corresponden a emulador API27 y no validan Jancar real.

Traslado privado: recuperar desde una copia local confiable los 71 archivos de EXCLUSIONES.json, verificando cada SHA-256 antes de copiar solo los ausentes; no sobrescribir si difiere. La copia en esta PC está en C:/APK aUTO RADIO/drivehome-integral, incluyendo app/src/main/res/drawable-nodpi. Copiar también las 14 miniaturas excluidas app/src/main/assets/private-layout-previews desde esa copia y verificar integridad. Las imágenes importadas de usuarios para fondos o vehículo son archivos aparte y deben trasladarse junto con el respaldo visual; el JSON solo guarda referencias. La clave histórica está en el toolchain privado local, en android-user/debug.keystore; trasladarla por un canal privado si la otra PC no tiene la clave histórica, sin publicar clave ni credenciales. Antes de cualquier APK verificar que el certificado SHA-256 sea cbbb8d675628c975d3f775a897e4548761b6864b326f28f046e971c07c80d080. No generar ni sustituir la clave. No subir recursos excluidos, APK ni secretos a Git.

## Code34 · imagen propia del vehículo · 11/12/2026

La capa visual del vehículo permite elegir una imagen ya importada en Fondos, además de las fotos C30 frontal y trasera. Se reutilizan la galería y sus miniaturas; las importaciones pendientes que podrían cancelarse se excluyen de esa selección. La imagen elegida mantiene escala, posición y opacidad independientes del fondo.

La copia visual guarda la referencia, no los píxeles: hay que conservar y trasladar por separado los archivos importados. La restauración verifica que la imagen exista antes de modificar preferencias. Compilación y 67 pruebas focalizadas aprobadas, incluidas selección simulada, exclusión de importaciones pendientes y rechazo atómico de un archivo faltante. Sin validación en emulador ni autoradio para este incremento; no hay APK final. La suite completa de 327 pruebas y el lint 0/120 corresponden al checkpoint 35131db.

## Code34 · tamaño de texto por widget · 11/12/2026

El editor permite configurar el tamaño del texto entre 75 y 125 % para reloj e instrumentos, o heredar el tamaño original. El ajuste se guarda por widget y composición y se incluye en los respaldos. Para que las opciones sigan accesibles, el editor distribuye las acciones de texto y de tarjeta en filas separadas. La hora y la fecha comparten el espacio disponible cuando se modifica el tamaño.

Compilación y 65 pruebas focalizadas aprobadas, incluidas geometría con tamaños extremos y recuperación del ajuste. La primera versión recortaba la fecha; se corrigió y se repitió la prueba. La suite completa de 327 pruebas y lint 0 errores/120 advertencias corresponden al checkpoint 35131db; repetirlos en el código definitivo. Este incremento no se ha validado en el emulador ni en la autoradio. No se preparó una APK final.

## Code34 · tipografía por widget · 11/12/2026

El editor permite seleccionar tipografía clara, condensada, monoespaciada o negrita, y alineación izquierda, centrada o derecha, para reloj e instrumentos; ambos ajustes pueden heredar el estilo anterior, se guardan por composición y se incluyen en respaldos. Los widgets multimedia y aplicaciones conservan su presentación funcional. El ajuste independiente del tamaño de fuente sigue pendiente.

Compilación y 64 pruebas focalizadas aprobadas, con aplicación y restauración de fuente y alineación. Las 327 pruebas completas y lint 0 errores/120 advertencias son del checkpoint 35131db. No se ha validado este incremento en emulador ni en la autoradio y no hay entrega APK final.

## Code34 · capa visual del vehículo · 11/12/2026

La foto opcional frontal o trasera puede ajustar escala, posición horizontal y vertical dentro de los límites, y opacidad mediante la configuración visual. El fondo y los motores no cambian. Las preferencias antiguas recuperan posición, tamaño y opacidad originales; los nuevos valores se incluyen en la copia visual. La selección de imágenes propias como capa de vehículo sigue pendiente.

Compilación y 62 pruebas focalizadas aprobadas, con restauración y límites de la capa. La cuadrícula y el traslado de multimedia se observaron en emulador API27 antes de este último cambio; la nueva capa aún no se ha revisado allí ni en la autoradio. Las 327 pruebas completas y el lint registrados más abajo corresponden a 35131db. No se preparó una APK final.

## Code34 · ubicación y combinación de zonas · 11/12/2026

La cuadrícula compartida permite elegir una de cuatro posiciones, intercambiar widgets y combinar zonas horizontales o verticales libres. La detección de ocupación incluye la celda diagonal para evitar superposiciones; los cambios y las combinaciones se conservan en preferencias y respaldo. Las distribuciones anteriores siguen disponibles y son la opción predeterminada.

La compilación y 61 pruebas focalizadas pasaron; las 327 pruebas completas y lint 0 errores/120 advertencias documentadas más abajo son del checkpoint 35131db, antes de los cambios de cuadrícula. En emulador API27 se activó la cuadrícula y se trasladó multimedia a otra posición, con los tres controles visibles y sin sesión real; no se validó en la autoradio ni se comprobaron allí todas las combinaciones. No hay APK final de entrega.

## Code34 · cuadrícula compartida · 11/12/2026

Opción de cuadrícula compartida 2×2 para las composiciones visuales, sin alterar por defecto las distribuciones anteriores. La vista previa y el HOME calculan las mismas posiciones. Se puede combinar horizontalmente una zona con su vecina vacía; si una nueva pieza la ocupa, el ancho vuelve automáticamente al de una zona. Los ajustes se guardan por composición y se incluyen en el respaldo.

Compilación y 59 pruebas focalizadas aprobadas, incluyendo colisiones, tamaños, copia y restauración. Las 327 pruebas completas y lint 0 errores/120 advertencias corresponden al checkpoint anterior 35131db, antes de esta cuadrícula; deben repetirse al cierre. No se hizo nueva prueba física ni se preparó una entrega final.

## Code34 · compositor visual en progreso · 11/12/2026

Corregida la presentación de LabMediaView: mantiene los tres controles visibles en tamaños disponibles y reserva zonas táctiles antes de mostrar información secundaria. Las acciones conservan MediaPanel y sus proveedores; una sesión Android simulada verificó anterior, pausa y siguiente. La geometría fue ensayada al mover el widget entre posiciones y tamaños en las áreas simuladas 1024×534 y 1024×600.

La selección activa ofrece Sport Dashboard, C30 Premium, Media Center, Natural Minimalista y Composición libre. Las preferencias previas, incluida CarPlay archivada, no se borraron. La composición libre empieza vacía; se incorporaron al catálogo visual instrumentos ya existentes, duplicación con historial local deshacible y color y opacidad por widget compatibles con herencia. La copia visual de seis composiciones puede importar respaldos antiguos de cinco, conservando la libre existente; las versiones anteriores no necesariamente pueden importar respaldos nuevos de seis.

Suite completa: 327 pruebas aprobadas en 40 suites, lint 0 errores/120 advertencias. El primer intento tuvo un fallo por una prueba de menú que esperaba cinco opciones; se actualizó para verificar las opciones concretas, y la suite completa se repitió con éxito. Capturas en emulador son evidencia visual, no validan multimedia OEM ni GPS físico. Sin entrega APK final.

## Code34 · catálogo de cuatro velocímetros · 11/12/2026

Selector activo: Jancar inspirado (id 1), Sport Digital (4), Classic Premium (7) y Digital Minimalista (3). Los IDs 0–7 y el código anterior se conservan; un ID antiguo no se migra ni se reemplaza automáticamente. El respaldo versionado de los ocho diseños es el commit 6395750. El usuario puede cambiar el estilo por composición Visual Lab o por carátula histórica mediante sus ajustes; se aplica a los contenedores de velocidad existentes, widgets clásicos, instrumentos modulares y el carrusel cuando muestra velocidad. No se añade un velocímetro a carátulas que no tengan uno visible.

Se reutilizan GpsDialView y AutomotiveDialView; se añadieron arco progresivo y aguja calculados únicamente desde la velocidad recibida y sin aguja ni progreso cuando no hay datos. El escalado visual se limita a 180 km/h; la lectura numérica conserva el valor recibido. La apariencia original de Jancar no pudo verificarse: aapt no mostró recursos con nombres inequívocos en los APK locales. Se revisó SpeedGaugeView de web-gdl, copia local e88da53 con licencia Unlicense, como referencia geométrica, y el proyecto Rochafelip con licencia MIT y Compose; no se importaron recursos propietarios ni código Compose. Los estilos existentes conservan colores y ajustes de opacidad de sus superficies.

Validación: compilación assembleDebug y 39 pruebas focalizadas Android/Robolectric API27 aprobadas; dos comprobaciones de límites code33 aprobadas. La galería local usa datos simulados. No se ha validado visualmente cada carátula ni el modo día/noche en la radio; no se instaló en ella. La prueba física previa de code33 no valida este incremento.

## Code34 · geometría de velocímetros · 11/12/2026

LabSpeedView separa lectura, unidad y ausencia de datos; el arco y los aros se ajustan al espacio disponible. Se conservan digital, semicircular, circular y minimalista, y se agregan Sport Digital, Sport Racing, Semi Digital y Classic Premium, dibujados con Canvas original. Los ocho usan el estado GPS existente. Color, opacidad y escala usan los ajustes visuales ya existentes. La nueva selección se guarda por composición Visual Lab; la integración en las carátulas históricas queda pendiente.

Validación focalizada: 22 pruebas Android/Robolectric API27 en tres suites, incluidas velocidades simuladas 0, 30, 60, 100, 120 y sin datos, tamaños 70/85/100 y contenedores simulados 1024×534 y 1024×600; compilación assembleDebug correcta. Dos salvaguardas de límites code33 aprobadas. Emulador API27: instalación manual en emulador, arranque y revisión del modelo circular sin datos; no se ensayaron allí todas las velocidades ni modelos. Las capturas de modelos son simulaciones Robolectric. No hubo prueba en la radio; el APK es de desarrollo, no entrega.

## Code34 · fase 1 · 11/12/2026

Mapa de dependencias y guía de separación en docs/CODE34_SEPARACION_VISUAL.md. Se agregaron salvaguardas de alcance ejecutables sin Gradle. Se recuperaron localmente 71 recursos del inventario con SHA-256 y 14 miniaturas privadas sin sobrescribir; certificado de la clave local coincide con el histórico. Recursos y clave permanecen fuera de Git. No se compilaron APK ni pruebas Android y no se ejecutó el emulador en esta fase.

## Continuidad visual code34 · 11/12/2026

Rama experimental/drivehome-visual-code34 creada desde code33 09d40aa039552a503298bce22920ea6898295783, considerada base funcional protegida. El usuario informa que en viaje funcionaron Música, Bluetooth Audio y Radio FM sin nuevas pérdidas de conexión reportadas; el velocímetro GPS, el registro del recorrido y el inicio automático del viaje funcionaron sin intervención manual. YouTube sigue pendiente de prueba. Estas observaciones proceden del usuario y no implican que se hayan probado todos los escenarios ni resuelven por sí solas la causa del cierre documentado previamente.

Preparación documental únicamente: sin compilación, pruebas nuevas, APK, instalación ni cambios de código. La separación funcional, puente e interfaz se planifica en NEXT_TASK.md. No se modificaron motores, proveedor multimedia ni selector de fuente.

## Drive Home Extended code32 · 10/12/2026

Rama `experimental/drivehome-code32`, base `cee408e`. Versión 4.0.0-extended.7 (32), paquete `com.ac8227l.drivehome`, minSdk y targetSdk 27.

Compilación de la revisión de código 6d1b6c3. Pasaron 64 pruebas del conjunto focalizado y 314 de la suite completa, sin fallos ni omitidas. Lint con 0 errores y 116 advertencias.
APK con firma histórica, 52 recursos originales verificados y 14 miniaturas privadas. SHA256 1c69ca0b71d66502bfb5490380b55665426777f21fe82f744c843f7ab37f3e65.

- IMedia confirma el tipo activo mediante la consulta 7 antes de aceptar datos de una fuente distinta. La música USB usa los milisegundos OEM directamente.
- Visual Lab crea y mide sus widgets en el primer layout, sin depender de un toque.
- La galería compartida incorpora fondos históricos, miniaturas, favoritos, detección de importaciones idénticas y elección nocturna. Encuadre avanzado y fotos frontal y trasera del Voleex C30 como capa opcional en las composiciones de Visual Lab. Las nuevas importaciones conservan su proporción.
- Las miniaturas históricas de carátulas se obtienen de capturas API27 locales y se empaquetan como recursos privados excluidos del repositorio.
- La confirmación de transiciones IMedia, GPS de viaje y mantenimiento queda para la prueba física.

## Drive Home Extended code31 · 10/12/2026

Fuente de la APK c71525de3ff4728e82d8676a1226eff34949e408. Integración 8895294 sobre code30 y Visual Lab 2.
Versión 4.0.0-extended.6 (31), paquete com.ac8227l.drivehome, minSdk y targetSdk 27.
56 pruebas focalizadas y 311 de la suite completa en 38 suites, sin fallos ni omitidas.
Lint con 0 errores y 115 advertencias. Firma histórica y 52 recursos originales verificados byte por byte.
SHA256 del APK e760d49f95323386203f7b4ea580f461883fb477b4f4f4aae3c375f7734c21b4.

Se corrigen los puntos de integración de NativeDriveActivity para conservar la observación multimedia en el HOME visual, liberar la vista previa en carátulas clásicas y permitir acciones de apps con la vista previa activa. El HOME visual aplica el brillo y el modo nocturno compartidos y construye la vista al disponer de sus dimensiones. Se comprueba la continuidad de una única suscripción GPS con viaje activo en HOME histórico y visual bajo Robolectric API 27.

La entrega local está en el Escritorio en DriveHome_Code31_Prueba_Fisica. Code30 queda como respaldo. Pendiente la prueba física en la AC8227L de cambio FM/USB/A2DP, registro GPS con otra app delante, guardado con selector de fecha y selección y restauración de composiciones. Pendientes el emulador, la medición de rendimiento y la migración histórica incompatible. La vista previa conserva su composición inicial. Se eligen otras composiciones desde Ajustes.

## Drive Home Extended code31 · integración de código · 10/12/2026

Rama `experimental/drivehome-code31-integration`. Base funcional code30 `2347363553c414227ed9c8d667150a12625455c8`; capa visual Visual Lab 2 `acce583154ae1f86533dc56ed76a8e305cf8eb7d`. Se conservan ambos historiales y ramas originales. Versión de desarrollo 4.0.0-extended.6 (31), paquete y API27 conservados. Se integraron los anclajes de seguimiento de viajes y presentación de HOME en NativeDriveActivity; los motores funcionales quedan como en code30 y los componentes visuales como en Visual Lab 2. Los registros siguientes documentan sus resultados históricos por separado (294 y 302 pruebas); NO constituyen una suite de code31. Todavía no hay compilación, APK, pruebas integradas, lint ni validación física de code31. Code30 y sus APK siguen disponibles como respaldo. Las mejoras visuales solicitadas después de acce583 no forman parte de esta integración. No modificar main ni instalar automáticamente.

## Drive Home Extended code30 · 09/12/2026

Fuente de la APK b5f176fa2eea6284964f50433a1c3808c50daa46 en experimental/drivehome-visual-personalization.
Versión 4.0.0-extended.5 (30), com.ac8227l.drivehome, API 27.
294 pruebas verificadas en 37 suites. Se repitió Code30VehicleDateTest tras corregir la espera del selector de fecha en el ensayo. Lint con 0 errores y 107 advertencias.
Firma histórica y 52 recursos originales verificados dentro del APK. SHA256 19285ab3276602a9c0b52b1a2e788e71601adbd1e3be3a7e5fa7a224ea37b2ec.

El viaje manual y la distancia diaria explícitamente autorizados comparten GPS y SQLite con el HOME y continúan bajo la notificación silenciosa Odómetro. Los segmentos aceptados se suman una sola vez incluso con ambos modos activos. Los formularios usan fecha civil por selector y calculan el precio por litro desde el importe y la cantidad.

Entrega local en el Escritorio, DriveHome_Code30_Prueba_Fisica. Code29 permanece en su carpeta original. Falta comprobar en la AC8227L un recorrido comparable al reportado por el propietario, con YouTube u otra app delante, interrupción y recuperación GPS, y guardado de carga y mantenimiento con la zona horaria de la unidad. Los resultados multimedia físicos de code29 siguen pendientes.

## Visual Lab 2 · 10/12/2026

Rama `experimental/drivehome-visual-lab`, basada en `32768e0` y code29. Las cinco
composiciones pueden elegirse como HOME desde Ajustes; C30 Digital, C30 Premium y
Media Center aparecen primero y las carátulas históricas se pueden recuperar.
Se retiró la barra técnica, se reservó una zona central para el fondo y se reutilizan
los motores existentes. Dock, favoritos del dock, control, fondo y encuadre se guardan por
composición; el respaldo visual valida imágenes importadas antes de restaurar.
Las capturas son simulaciones Robolectric API27; no hubo prueba física ni APK candidata.
La suite completa registró 302 pruebas aprobadas, sin fallos ni omitidas; lint
informó 0 errores y 113 advertencias. El emulador no se ejecutó en este incremento.
Code30 continúa pendiente de recuperación e integración separada.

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

Checkpoint code24 — 07/12/2026: componentes multimedia persistentes, glifos reutilizados y componentes visuales nativos compartidos. Fuente 085c38cc9903d33dca490bb938a46e973cdf91d5, rama experimental/consolidacion-funcional-20261206. Compilacion correcta; 281 pruebas aprobadas y lint0 errores/100 advertencias. APK candidata firmada historicamente en Escritorio/DriveHome_24_Experimental; code23 intacto. Validacion fisica pendiente; ninguna instalacion automatica. Leer docs/v40/componentes-nativos-code24/CONTINUIDAD.md y NEXT_TASK.md.

Checkpoint 07/12/2026: rama experimental/consolidacion-funcional-20261206; fuente 5439cd5b5627f35338df50ae1ba06a25d3f5f882. Suite completa: 273 pruebas aprobadas (base261), lint0 errores/106 advertencias. Estado recibido IMedia separado y portadas mayores acotadas; GPS con clasificacion compartida y contadores sin coordenadas; Ajustes nativos por categorias. AGENTS/PLANS/NEXT_TASK actualizados. No nueva APK ni instalacion; candidata limpia code23 intacta. Leer docs/v40/consolidacion-funcional-2026-12-07/CONTINUIDAD.md. GPS intermitente y metadatos reales pendientes de comprobacion fisica.

## Checkpoint de consolidación experimental — 2026-12-06

Rama `experimental/consolidacion-funcional-20261206`, basada en `4b3d61d`.
Compilación Java completada; cinco suites multimedia: **73 pruebas aprobadas,
0 fallos/errores/omitidas**. No se generó ni instaló APK; validación física
pendiente. Ver [checkpoint, límites y XML](docs/v40/consolidacion-funcional-2026-12-06/CONTINUIDAD.md).
Se conserva íntegro el historial documental que sigue.

Checkpoint 2026-12-05: experimental/drivehome-v40-vehicle-gps-review, code23, fuente 47606c9ca6cf1719389bb0e31be8fbaf1af422e4. Mi vehículo con tarjetas/gráficos reales y reutilización de vistas entre muestras; GPS auditado y conservado, sin defecto verificable de interferencia ni confirmación física. 256 pruebas aprobadas, lint 0/106. Firma histórica y recursos intactos. NO-ACTUALIZAR hasta confirmar identidad/versión/APK instalado. Leer docs/v40/MI_VEHICULO_Y_AUDITORIA_GPS.md y vehicle-gps/VERIFICACION.json. No modificar main/OEM, no instalar automáticamente.

Checkpoint 2026-12-05: rama experimental/drivehome-v40-physical-polish; fuente 2c87a5f3b9044381ae05ce065c892a758f922d01; code22; 245 pruebas aprobadas, lint 0 errores/106 advertencias. Iconos unicos, ajustes A-N y dialogos; IMedia conservado. NO-ACTUALIZAR hasta confirmar version/identidad/procedencia instalada real. V3.6 historica pendiente por separado. Leer docs/v40/CORRECCIONES_FISICAS_V22.md y physical-polish/VERIFICACION.json. No reconstruir, no modificar main/firma/OEM ni instalar automaticamente.

> IMedia real experimental 05/12/2026: rama `experimental/drivehome-v40-jancar-imedia`, código21. Activación manual en **Ajustes → Multimedia**; conexión normal IMedia, estados y comandos verificados, alternativa Android conservada. **236 pruebas aprobadas**, lint **0 errores / 111 advertencias**. Firma y recursos históricos conservados. **NO-ACTUALIZAR** por reconciliación v3.6 pendiente; validación física todavía pendiente. Ver [implementación y activación](docs/v40/IMEDIA_EXPERIMENTAL.md).

> Incidencia multimedia 05/12/2026: rama `experimental/drivehome-v40-media-diagnostics`, código20 local. **218 pruebas aprobadas**, lint **0 errores / 108 advertencias**. Diagnóstico de permisos, sesiones y capacidades; refresco al volver y soporte dirigido de ACTION_PLAY_PAUSE. **Control OEM físico pendiente; NO-ACTUALIZAR**. Ver [incidencia y límites](docs/v40/INCIDENCIA_MULTIMEDIA_2026-12-05.md).

> Cierre v4.0 local.2 (código19): **206 pruebas completas aprobadas**, lint **0 errores / 104 advertencias**. Fuente del APK `3d0063443ecdb68e41a0bb2d97c0b1c15c6e3738`. **NO-ACTUALIZAR**: v3.6 auténtica aún ausente. Ver [reconciliación y cierre](docs/v40/CIERRE_Y_RECONCILIACION.md) y [verificación final](docs/v40/cierre/VERIFICACION.json).

> Integración local Design Kit 0.5: **4.0.0-experimental-local (18)**, rama `experimental/drivehome-v40-designkit-integration`. No apta para actualizar la radio hasta reconciliar v3.6. Ver [integración y límites](docs/v40/INTEGRACION.md).

# Avance modular local — 04/12/2026

3.7.0-modular-experimental (17), sin instalar ni publicar; reconciliación pendiente. Ver docs/v37/CHECKPOINT.md y VERIFICACION.json. Se preservan abajo los antecedentes.

# Estado actual y continuidad

## Estado de desarrollo — 2026-12-03

Versión experimental local3.5.0 (15), sin instalar:118/118 pruebas API27; lint0
errores/65 advertencias. G Media Center, GPS asíncrono y contrato Binder inyectado
se documentan en [informe actual](docs/continuity-v35/REPORT.md).
MediaController continúa opt-in; Binder no se habilita en producción.
Referencia binaria3.4 conservada. v3.3(13) es última validación física según usuario,
sin fuente/APK recuperados; no afirmar continuidad exacta con ella.

El contenido de2026-11-24 a continuación es histórico, no una consulta actual.


Actualizado el **24 de noviembre de 2026**, America/Asuncion.

| Elemento | Última comprobación |
|---|---|
| Dispositivo | `8227L_demo`, hardware `ac8227l`, ADB estado `device` |
| Aplicación instalada | `com.ac8227l.drivehome`, `3.2.0-experimental`, versionCode 11 |
| HOME resuelto | `com.ac8227l.drivehome/.MainActivity` |
| Actividad en primer plano | `com.ac8227l.drivehome/.MainActivity` |
| Jancar | Instalado en `/system/priv-app/ivi-launcher/ivi-launcher.apk`; proceso activo |
| Configuración original | `/jancar/config/ivi-launcher.json`: `Land=93`, `AppLand=46` |
| Memoria de Drive Home | PSS 43.473 KiB, aproximadamente 42,45 MiB; muestra puntual |
| ADB | Desconectado después de la consulta |

El usuario informa que v3.2 funciona como launcher principal. La consulta actual confirma versión, primer plano, resolución HOME y conservación de Jancar; no es una prueba completa de todas las funciones.

**Antecedente importante:** durante la instalación de octubre, HOME resolvía al selector de Android. Ahora resuelve directamente a Drive Home. Esta tarea no cambió preferencias HOME ni abrió aplicaciones: solo consultó el estado que el usuario ya había configurado.

## Avances comprobados anteriormente

- v3.1 fue confirmada estable por el usuario.
- v3.2 se actualizó con el mismo paquete y certificado, conservando datos y preferencias.
- Los seis diseños A–F se mostraron correctamente y con fluidez según el usuario.
- Radio FM abrió desde Drive Home, conservó audio normal y regresó mediante Atrás.
- Música abrió y reprodujo una canción USB iniciada manualmente; Atrás devolvió Drive Home.
- El usuario confirmó continuidad de la música con el diagnóstico abierto.
- El GPS fue confirmado funcional por el usuario en etapas anteriores. La lectura estacionada de 0 km/h no demuestra precisión en marcha.

## Resultados que siguen pendientes

- Lectura final de título, artista, estado y carátula después del acceso especial de sesiones v3.2.
- Confirmación de la concesión actual del acceso a notificaciones. Se autorizó prepararlo y guiar su activación manual, pero eso no demuestra una concesión del sistema.
- Estado real del módulo Bluetooth Jancar: la pila Android figuraba apagada en una lectura anterior y puede ser distinta.
- Independencia de las aplicaciones OEM respecto de Jancar. No se detuvo Jancar para ensayarla.
- Recuperación de Land/AppLand por shell si Jancar queda inutilizable.
- Botón físico HOME, suspensión, encendido, cámara, CANBUS y MCU: no comprobados en esta consulta.

## Cómo retomar sin repetir el historial

1. Leer este archivo, `AGENTS.md` y la ficha técnica de la radio.
2. Consultar el mapa Jancar y elegir una tarea del ROADMAP.
3. Trabajar localmente cuando no sea necesaria la radio.
4. Registrar versión, cambio, pruebas, evidencia y pendientes en AVANCES y CHANGELOG.
5. Mantener paquete, certificado y preferencias. Instalar únicamente con autorización del APK concreto.

## Consolidación y respaldo remoto

El 24/11/2026 se confirmó el push inicial de la historia saneada a `josevaldez-97/drive-home-ac8227l`, que continúa privado. Se verificaron `main` en `cfe9cb7daf7c657a85fecf5c906ac69279616dd1`, las tres etiquetas experimentales y la disponibilidad de los documentos maestros. El commit documental posterior registra ese resultado; no es una nueva versión funcional.

Se conservaron 71 informes históricos saneados, un inventario histórico de 115 paquetes y 29 componentes OEM. No constituyen una nueva lectura de aplicaciones instaladas. Esta operación no ejecutó ADB, instaló APK ni cambió código funcional.

Los historiales originales completos permanecen en dos bundles privados verificados. La copia transferida conserva la historia saneada y su correspondencia de hashes. Los 71 recursos gráficos con derechos pendientes siguen excluidos también de los commits históricos; la recuperación local está documentada en README.

Pendientes: licencia del código propio, derechos de recursos, compilación reproducible y pruebas funcionales indicadas arriba. El respaldo remoto de la copia saneada queda confirmado; los recursos y respaldos privados locales no forman parte de ese respaldo.

Validacion code25: 281 pruebas aprobadas, lint 0 errores/101 advertencias. Firma historica/API27 verificadas. Fuente 5f5e3b8. SHA256 b4d0f635ea12090660a1b5d8b5dc2e9d9e6bb695cd4eea6a7643bb24deb8d8c3. Entrega local en Escritorio/DriveHome_25_Experimental.

Validacion Extended code26. Fuente 679b78b232d10aeddaf169964ad16cd3bbbbbc66. 282 pruebas, lint 0 errores/101 advertencias. Firma historica/API27 verificadas, 52 recursos originales dentro del APK. SHA256 4fcf0bbed4961bc037436b6f1b2e9f7d54a90f22e957c90970d2f120b57fbbc2.

Extended code27 (644965e40b7b4acd44430cbdb2daa449ee532349). 282 pruebas, lint sin errores y 101 advertencias. Firma historica, API27 y 52 recursos originales comprobados. SHA256 85ebb93e3d41e7f6055372a533ddc37a2817eef98af684bdbe72563c33b407bf.

## Code33 · 10/12/2026
Auditoría sobre code32 (6b63e09). Causa del cierre al volver de Música todavía indeterminada. Ver docs/AUDITORIA_CODE33.md para la próxima captura manual. Sin cambios funcionales ni APK nueva.

## CODEX 2 · Code36 UX · 13/12/2026

Rama `experimental/code36-ux-final` sobre `f6ca3242fa69f3b72a070bf33fd9049b7850e7b3`. M2, M3, M4, B1 y B2 implementadas. Se mantiene el renderizador compartido, la cuadrícula 12×6 y el catálogo de 21 widgets. Las pruebas incluyen controles de 48 dp a densidad hdpi, colisiones, deshacer y cancelar.

Pasaron 379 pruebas en 44 suites y cinco salvaguardas, sin omisiones. Lint dio 0 errores y 133 advertencias. Se ejecutaron assembleCi y sus dependencias de compilación y DEX excluyendo packageCi y createCiApkListingFileRedirect para evitar crear APK. Se repitió el aviso de Robolectric sobre el decodificador «unimplemented» sin fallo asociado.

Comparativas [1024×600](docs/code36-ux/comparativa-600.png) y [1024×534](docs/code36-ux/comparativa-534.png). Base a la izquierda y resultado a la derecha. En orden, HOME sin señal, HOME con 0 km/h simulado, editor, inspector y composición libre. Renderizado de la aplicación con Robolectric y recursos sintéticos de CI. Pendiente de prueba física.

## Code37 · CODEX 2 · 14/12/2026

Editor universal en `experimental/code37-universal-editor`, sobre `7f31ba8`. Pasaron testCiUnitTest con 403 pruebas en 45 suites, sin fallos ni omisiones, y cinco salvaguardas. Lint CI registró 0 errores y 135 advertencias. Se mantiene el aviso del decodificador de Robolectric. Ver [contratos, capturas y límites](docs/CODE37_EDITOR.md). La extensión visual local requiere integración con el respaldo y el historial de CODEX 1. Pendiente de pruebas físicas.
