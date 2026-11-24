> Informe histórico saneado. Su estado corresponde a su fecha; consultar ESTADO_ACTUAL.md para la situación vigente. Algunos enlaces a binarios/evidencias originales son referencias al archivo local privado y no se distribuyen.

# Drive Home v2.2 — implementación y validación local

Fecha: 26/10/2026, America/Asuncion. **APK compilado y firmado; NO instalado. No se ejecutó ADB.** El estado actual de la autoradio no se volvió a consultar ni se alteró.

## Resultado

Implementados los seis HOME A–F aprobados sin paneles multimedia, conservando el panorama integrado del Great Wall Voleex C30, los accesos normales, el cajón paginado y la lógica GPS de B/E. La palabra «OEM» se eliminó de los textos visibles propios y de las etiquetas presentadas por el cajón personalizado, sin renombrar paquetes, actividades ni aplicaciones en Android.

Base de código: v2.0.1 estable de navegación. Se revisó v2.1 experimental, pero no se incorporaron sus controles MediaSession ni su listener de notificaciones. La instalación v2.1 previa quedó fuera de esta tarea. Las12 imágenes de aprobación son referencias visuales, no pruebas de un APK; las nuevas capturas locales provienen de vistas Android compiladas.

## Funciones implementadas

| Elemento | Implementación y validación |
|---|---|
| A · CarPlay | Reloj izquierdo, paisaje libre y mosaico3×2; lateral conservado |
| B · Dashboard | Reloj izquierdo, velocímetro a la derecha y fila inferior |
| C · Paginado | Reloj centrado, fila horizontal y entrada al cajón |
| D · C30 Premium | Reloj lateral, C30 protagonista y fila inferior |
| E · C30 Digital | Reloj y GPS izquierdos, panorama central abierto |
| F · C30 Night | Reloj derecho, ambiente nocturno y accesos inferiores |
| Iconos | Recursos visuales aprobados; iconos reales de aplicaciones conservados y caché de80×80 en vez de64×64. Etiquetas inferiores ligeramente mayores |
| GPS | GpsSpeed, SpeedValue y GpsDialView idénticos byte a byte a v2.0.1. Solo se ajusta su posición y campo numérico compacto; sin autoactivar ubicación |
| Diseño | Selección A–F pendiente hasta Guardar; Cancelar/Atrás descarta el borrador |
| Fondo | Panorama C30, paisaje nocturno, azul sobrio o imagen propia; vista previa y restauración del fondo propio |
| Imagen propia | Selector de documentos del sistema, lectura solo del URI elegido, límite20MiB/80MP, decodificación reducida y orientación EXIF, recorte central1024×600; copia privada |
| Accesos | Asociaciones editables para Radio FM, Música, Bluetooth y Navegación. Seleccionar no abre una app; Guardar confirma. YouTube oficial y retorno a Jancar permanecen protegidos |
| Persistencia | Se conserva SharedPreferences drivehome y launcher_config_v1; tema, targets y claves desconocidas se mantienen. Fondo agregado en wallpaper_v22. Guardado como una sola configuración, con intento de restauración ante error |
| Navegación | Generación de pantalla, controles vigentes, bloqueo de350ms, cancelación de gestos y swipe sin clic accidental conservados |

La pantalla Ajustes tiene Diseño/Fondo/Accesos y Guardar/Cancelar. La activación opcional GPS y el acceso separado a Ajustes Android están en Accesos. Se conserva la semántica anterior de detener lectura al entrar a administración/cajón o pausar la actividad; no se añadió lectura automática ni almacenamiento de coordenadas.

## Accesos originales

| Nombre visible | Destino predeterminado |
|---|---|
| Radio FM | com.jancar.radio/.activity.RadioMainActivity |
| Música | com.jancar.music/.activity.MainActivity |
| Bluetooth | com.jancar.bluetooth/.ui.MainActivity |
| Navegación | com.google.android.apps.maps/com.google.android.maps.MapsActivity, salvo asociación propia conservada |
| YouTube | com.google.android.youtube, entrada pública oficial |
| Aplicaciones | Cajón interno |
| Ajustes de Android | com.android.settings/.Settings |
| Volver a Jancar | com.android.launcher3/com.jancar.launcher.act.ActLauncher |

OemIntegration.java es idéntico a la base: comprueba actividad exportada, habilitada y permisos; no envía broadcasts, extras, Binder ni comandos privados. Los botones no ordenan reproducción, llamadas o cambio de emisora. La app original podría reanudar su fuente al abrirse por su propio comportamiento; eso necesita prueba física posterior.

## Compilación, firma y actualización

- Paquete: com.ac8227l.drivehome; versión 2.2.0, versionCode7 (superior al6 de v2.1).
- minSdk27/targetSdk27, compilación SDK34/build-tools34.0.0, Java8/JDK17, Gradle8.4.
- APK: DriveHome_AC8227L_v2.2.0_debug.apk; 2489563 bytes.
- SHA-256: `be817e7462c678c7c3862e3c47b1905a7a3e8b1668c91ceefce012a78119338e`.
- Certificado SHA-256: `cbbb8d675628c975d3f775a897e4548761b6864b326f28f046e971c07c80d080`.
- Firma coincide con el respaldo de v2.1, última instalación verificada, y con la cadena de firma previa. Paquete/versionCode/firma permiten una actualización normal conservando datos a nivel estructural. **No se confirmó de nuevo la versión instalada ni se probó instalar en esta tarea.**
- Sin bibliotecas nativas en APK: no exige ARM64; compatible a nivel de empaquetado con ARMv7 y API27. No equivale a prueba física.
- Único permiso declarado: ACCESS_FINE_LOCATION, preexistente. Sin permisos de almacenamiento amplio, red, llamadas, contactos, instalación o control del vehículo.
- Sin categoría HOME, BOOT_COMPLETED, autoarranque ni servicio de notificaciones. Frente a v2.1 se retiran del APK el listener experimental y MODIFY_AUDIO_SETTINGS; no se ha cambiado ninguna concesión real porque no se instaló.

## Pruebas y capturas

assembleDebug, testDebugUnitTest y lintDebug finalizados correctamente en modo offline. **20 pruebas,0 fallos,0 errores**:19 en la suite completa y1 comprobación gráfica adicional sobre las mismas clases de producción, sin cambios en el APK. Lint:0 Error/Fatal y62 avisos conservados en EVIDENCIAS/lint-results-debug.xml. Son advertencias, no una certificación de ausencia total de problemas.

Cobertura:

- Toques reales ACTION_DOWN/UP en A–F, alturas600 y534: cada icono abre únicamente su ruta; Aplicaciones permanece dentro de Drive Home.
-36 combinaciones de cambio de diseño con Guardar, sin apertura externa; barras laterales, Ajustes Android y retorno a Jancar por separado.
- Callbacks de controles retirados y liberación de un gesto tras reemplazo de pantalla no abren Música ni otra app.
- Iconos del cajón inician exclusivamente su paquete; búsqueda, filtros, páginas, swipe y Atrás conservados.
- Guardar/Cancelar, recreación, migración sin perder claves desconocidas, elección de asociaciones sin lanzamiento accidental.
- Ausencia de «OEM», paneles/reproductores en HOME y controles falsos; GPS solo en B/E y espacio numérico con una línea sin recorte por padding.
- Contrato ACTION_OPEN_DOCUMENT sin permisos amplios, importación válida1024×600, rechazo de archivo inválido y rutas ajenas.
- Calidad/antigüedad de lecturas GPS simuladas en pruebas unitarias; no se solicitaron ubicaciones reales.
- Componentes exportados y rechazo de entradas privadas/protegidas; YouTube solo oficial.

30 capturas1024×600 en CAPTURAS_LOCALES: HOME, Diseño, Fondo, Accesos y Aplicaciones de cada estilo. Ver GALERIA_ANDROID_V2_2.html o DriveHome_v2.2_Capturas_Android.zip.

Son renderizados de controles Android compilados mediante Robolectric/Canvas API27, no capturas de la autoradio. Las capturas muestran un área de app de600px; los ensayos táctiles incluyen534px como área útil bajo la barra OEM66px, sin emular esa barra. El reloj es el del entorno de prueba. Los cajones usan fixtures e iconos originales respaldados cuando están disponibles; no representan un inventario actual del equipo.

## Incidencias resueltas

1. Se corrigió un tipo List/ArrayList en un test; no fue un error de compilación de producción.
2. La segunda escritura de SharedPreferences falló en Windows por MAX_PATH al renombrar el XML a .bak en el directorio temporal largo de Robolectric. Una prueba aislada sin código de Drive Home reprodujo el fallo. Se configuró DRIVEHOME_TEST_TMP en una ruta corta y las escrituras sucesivas pasaron. No se sustituyó el almacenamiento de producción ni se ignoró el resultado de commit.
3. La inspección visual detectó riesgo de recorte del número GPS en E. Se ajustó únicamente TextView a una línea sin padding de fuente; se agregó comprobación de altura. Los tres archivos GPS no cambian.
4. El aviso «incomplete input» del decodificador corresponde al archivo inválido intencional de la prueba, que se rechaza; no se presenta como fallo de ejecución de la app.

La prueba gráfica adicional coloca36 directamente en el TextView de E, sin ubicación ni modificación de GpsSpeed/SpeedValue. Registró661 píxeles distintos, con una altura de texto49px dentro de un campo77px. Su imagen está identificada E_GPS_FIXTURE_36_NO_LECTURA_REAL.png y no forma parte de la galería normal. En el render local de E sin señal el guion de sustitución puede quedar sin dibujar, aunque el texto conserva ese valor; confirmar ese detalle cosmético en la prueba física. No se confunde el dato de prueba con una velocidad real.

## Archivos modificados

- NativeDriveActivity.java: HOME A–F sin panel, nuevos Ajustes, borradores, selector de imagen, vista previa y etiquetas simples; protección de navegación conservada.
- ConfigStore.java: migración compatible, borradores y guardado conjunto.
- AppRepository.java: nombres solo visuales y caché de iconos80×80; identidad de paquete intacta.
- WallpaperStore.java: importación privada y limitada en segundo plano.
- drawable-nodpi/c30_panorama.png: copia exacta del panorama aprobado; no se generó otro fondo ni se reinsertó un coche recortado.
- app/build.gradle:2.2.0/code7, destino de capturas y temporal de tests configurable.
- Tests de navegación/visualización adaptados a Guardar; nuevas pruebas de preferencias, fondos y ajustes.

Fuentes completas sin SDK, cachés ni claves en DriveHome_v2.2.0_fuentes.zip; diff con la base en CAMBIOS_FUENTE.patch. Respaldos en RESPALDOS. El código base y las12 capturas aprobadas no se sobrescribieron.

## Límites y siguiente prueba

No se validaron en la autoradio la fluidez/FPS/RAM, el selector de documentos concreto de ese firmware, el regreso desde apps nativas, la salida de audio ni la persistencia después de un reinicio. No se reinició nada. Las medidas JVM no deben confundirse con consumo físico.

La imagen propia usa recorte central con vista previa; no incluye un editor de desplazamiento/zoom manual. La estética de cada variante y las áreas compactas deberán revisarse en el equipo antes de considerarla definitiva. Las asociaciones editables son cuatro; YouTube y recuperación Jancar permanecen fijos por diseño.

Ver RECUPERACION_V2_2.md para la futura sesión. Cualquier instalación requiere autorización posterior y comprobaciones nuevas de identidad, HOME93/46, paquete/firma y respaldo. Jancar, firmware, MCU, CANBUS, cámara y las aplicaciones originales no fueron modificados.
