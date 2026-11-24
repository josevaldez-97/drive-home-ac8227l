> Informe histórico saneado. Su estado corresponde a su fecha; consultar ESTADO_ACTUAL.md para la situación vigente. Algunos enlaces a binarios/evidencias originales son referencias al archivo local privado y no se distribuyen.

# Drive Home v1.1 — validación local y entrega

## Resultado

APK compilado y firmado; preparado para una prueba física autorizada, **no instalado**. La radio no recibió comandos de esta tarea. Su último estado comprobado sigue siendo Jancar HOME, Land=93 / AppLand=46 y Drive Home v1.0 instalada; no se presenta ese registro anterior como comprobación en vivo de hoy.

Paquete `com.ac8227l.drivehome`, versión 1.1.0, versionCode 3; v1.0 usa code 2. minSdk/targetSdk 27, compileSdk 34; Java 8, AGP 8.1.4, Gradle 8.4, JDK 17. Sin bibliotecas nativas: no exige ARM64 y puede ejecutarse en ARMv7 a nivel de empaquetado. No incluye HOME, BOOT_COMPLETED, autoarranque ni servicios propios. Único permiso: ACCESS_FINE_LOCATION, peligroso y solicitado al activar GPS; no contactos, teléfono, almacenamiento ni Internet.

APK SHA-256: `6ba04afb3e7f19f7746b84cd119fbbc22aee8f366c1849b63f9af45f331ba120`.
Certificado SHA-256: `cbbb8d675628c975d3f775a897e4548761b6864b326f28f046e971c07c80d080`. Coincide con v1.0. Clave debug, distribución privada; no es una firma de producción.

## Respaldo

DRIVEHOME_V1_ESTABLE_RESPALDO conserva APK original, ZIP de fuentes validadas y copia del árbol Android que produjo el APK (se verificó igualdad con app/build/outputs/apk/debug/app-debug.apk), informes, registros y copias de configuración OEM ya disponibles. SHA256.json verificado al cerrar. No se sobrescribió la copia estable. El desarrollo está separado en work/DriveHome_AC8227L_v1.1-dev. Las preferencias privadas de Drive Home en la radio no se extrajeron: no se afirma disponer de un respaldo actual de ellas. La actualización mantiene su misma clave launcher_config_v1 y SharedPreferences drivehome.

## Comparación

| Área | v1.0 | v1.1 |
|---|---|---|
| OEM | Aperturas en MainActivity | OemIntegration centraliza validación de acceso público |
| Apps | Lista de iniciales | Iconos originales mediante PackageManager, nombres, un paquete por app lanzable, 12 por página, swipe y puntos inferiores |
| YouTube | Asociación vacía/configurable | Paquete oficial fijo, entrada verificada, sin sustituto web |
| GPS | No disponible | Opcional, permiso solicitado por botón, velocidad real y estados sin número |
| Barras | Layout fullscreen e immersive | Área real de contenido Android; sin dibujar bajo barras mediante flags de layout |
| Estilos | CarPlay / Dashboard | Ambos conservados, cambio aislado de aperturas OEM |
| Recuperación | Asociación a Jancar | Componente Jancar conocido y fijo para recuperación |

El cajón muestra aplicaciones con entrada lanzable, sin duplicar varias actividades del mismo paquete ni filtrar apps OEM. No expone actividades técnicas internas que no son entradas de app. El inventario y los iconos se leen al abrir el cajón; se debe medir su latencia en el hardware real. No reproduce exactamente la implementación privada de Jancar.

## Pruebas realizadas

- Gradle assembleDebug y lintDebug: BUILD SUCCESSFUL. Lint: 1 observaciones y ningún Error/Fatal; detalles en LINT.json. Se mantiene desactivada solo la regla ExpiredTargetSdkVersion por distribución privada API 27. WebView necesita JavaScript para esta interfaz local; su advertencia no implica contenido remoto habilitado.
- APK: manifest binario, versiones, permiso único, ausencia de bibliotecas nativas y firma verificada; mismo certificado que v1.0. Assets dentro del APK comparados con las fuentes finales.
- UI Chrome PC: 7 grupos de comprobaciones, cero errores JS. Capturas 1024×600 de CarPlay, Dashboard y Apps; además Dashboard 1024×552 con espacio de barras simulado. Se inspeccionaron visualmente los diseños. Los nombres/paquetes del inventario son fixtures; algunos iconos provienen de copias de APK OEM y se repiten para probar paginación. **Estas imágenes no son capturas de la radio ni prueban PackageManager real.**
- 16 cambios de estilo no invocan el puente OEM. Persistencia tras recargar. 29 apps en tres páginas, navegación por botón y gesto horizontal, filtro y etiquetas escapadas. Siete claves OEM llegan al puente simulado. Salir del panel GPS envía desactivación al puente simulado.
- JVM: nueve comprobaciones del código compartido SpeedValue: conversión, cero válido, edad, falta de velocidad, lectura simulada, negativo, NaN e infinito. No simulan LocationManager ni el diálogo Android.
- WebView: se conservan JS/CSS y fallbacks de Chromium 61; sin módulos modernos, sin red y con lista cerrada de assets. CarPlay fue comprobado antes en la WebView real con v1.0. **La v1.1 todavía no se ejecutó en Android/WebView real**; Chrome actual no certifica compatibilidad visual exacta con Chromium 61.

## Incidencia de FM

Los registros anteriores muestran pulsaciones por coordenadas y luego FM; no contienen una traza del intent emisor o registro táctil que permita distinguir coordenada desfasada, barra OEM, interacción externa u otro origen. No se demostró que Dashboard lanzase FM y no se inventa una causa. La evidencia anterior solo acredita CarPlay en una captura identificada; el usuario también informó haber visto Dashboard.

En el código original switchTheme solo cambia clases, guarda preferencias y no llama a launch. v1.1 mantiene ese aislamiento, impide aperturas OEM desde el HOME subyacente mientras administración está visible, consume el clic del selector y bloquea aperturas durante 700 ms tras cambios de pantalla/estilo o swipe. Se retiró el layout detrás de barras. Esto reduce riesgos de eventos y coordenadas desfasadas; no garantiza evitar una pulsación externa sobre el botón FM equivocado. En la siguiente prueba se deben usar controles visibles, no coordenadas heredadas.

## Listo para probar / pendiente

Listo para prueba física: ambos estilos, cajón, accesos públicos OEM, YouTube oficial, recuperación a Jancar y GPS opcional. Pendientes: arranque y latencia en WebView OEM, barras superpuestas propias del firmware, iconos reales y memoria, diálogo/denegación de ubicación, señal GPS/lectura antigua y suspensión, disponibilidad YouTube, aperturas OEM y retorno real. No se declara verificado audio, Bluetooth, navegación, velocidad ni regresos en v1.1 por una simulación de PC.

No se instaló, desinstaló, cambió HOME, configuró autoarranque o tocó Jancar, Land/AppLand, KISS, MCU/CANBUS, cámara, amplificador, firmware ni aplicaciones OEM. No se necesita una restauración del equipo por este trabajo local.

Ver INTEGRACION_OEM_V1_1.md y ACTUALIZACION_Y_REVERSION.md.
