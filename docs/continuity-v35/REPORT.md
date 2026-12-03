# Drive Home 3.5.0 experimental — consolidación, Jancar, GPS y diseño G

Fecha: 2026-12-03. Desarrollo completamente local, sin conectar autoradio ni ADB.

## Resultado comprobado

**3.5.0-experimental, versionCode15**, paquete com.ac8227l.drivehome. Se justifica
la versión por G Media Center y la migración funcional de GPS; no por la auditoría.
Base inmediata: v3.4.0 experimental (14). Base histórica recuperada: v3.2 (11).
La continuidad exacta con v3.3 (13) sigue sin poder comprobarse.

- assembleDebug, testDebugUnitTest y lintDebug correctos.
- **118 pruebas API27, 0 fallos, 0 errores, 0 omitidas**: las91 previas y27 nuevas.
- **Lint: 0 errores, 65 advertencias**, frente a70 iniciales. Sin supresiones nuevas.
- A–F conservados; G añadido en índice6, sin cambiar automáticamente la selección.
- GPS IPC fuera de main, cancelación y watchdog; no se añaden servicios permanentes.
- MediaController es el único proveedor real habilitable. Binder sigue en cuarentena.
- 71/71 recursos privados coinciden con EXCLUSIONES.json de la rama principal.

## Identificación de binarios y firma

Entrega canónica: `deliverables/DriveHome-v3.5.0-experimental-debug.apk` en el proyecto.
Tamaño: **2.584.868 bytes**.
SHA256: `fe16f2d05a8104f96c1a50dc5e01897734caaf13a8e9ffa3708cb2cee17d2504`.
Certificado debug histórico SHA256:
`cbbb8d675628c975d3f775a897e4548761b6864b326f28f046e971c07c80d080`.
apksigner verify correcto, esquema v2, RSA2048. No se creó ni cambió clave.

minSdk27, targetSdk27, compileSdk34. Sin bibliotecas nativas en el APK, por lo que
no se incorpora una dependencia ABI x86/ARM64. La lógica se comprobó en Robolectric
API27; no equivale a validación ARMv7 física. Permisos siguen siendo ubicación
precisa y Bluetooth hasta API30. Sin servicios Binder nuevos en manifest, permisos
privilegiados, shared UID system, cambios de HOME predeterminado o código de ICar/ISystem.

El APK v3.4.0 de la entrega anterior permanece **sin sobrescribir**, SHA256
`1c122720bb5ba9b7ff6fbc5136bd62e05aebd648b39483dcf96117c186a3469a`.
Su código completo local está fijado por recovery-v3.4.0-20261203 en
`c5f5baba81314271507dbd6540e9d9a060fc7e71`. Los cuatro commits originales exactos
constan en V34_REFERENCE.json.

La firma del APK instalado v3.3 es desconocida. El APK v3.2 de la raíz usa otra
firma fd198826…; no asumir compatibilidad de actualización por el número de versión.
El protocolo futuro de extracción y comparación está en SIGNATURE_PROTOCOL.md.

## G — Media Center

HOME nativo a1024×600, oscuro, con fuentes Música/FM/Bluetooth/otras apps, carátula,
título, artista, estado y progreso únicamente publicados por la sesión. Panel
principal de688px y lateral GPS/navegación. Controles grandes y accesos inferiores
que reutilizan favoritos, catálogo, caché de iconos y asociaciones existentes.
Los primeros cuatro favoritos siguen el orden del catálogo, no un nuevo sistema
de orden o preferencias. Si no hay favoritos se usan accesos configurados.

La selección de una pestaña selecciona una sesión compatible o abre la aplicación
original; no se declara que haya cambiado el audio. Ambigüedad ofrece selección.
Ausencia/revocación deshabilitan controles y limpian metadatos. El progreso se
etiqueta “posición publicada”: no se inventa avance ni se sondea continuamente.
Una carátula ausente se muestra neutra. Los datos de demostración están solo en tests.

G y MediaPanel comparten una sola instancia de OemMediaObserver y el coordinador.
Observan mientras G está visible/resumed o el panel abierto; cambiar de diseño,
pausar o destruir libera callbacks. Abrir el panel sobre G mantiene un observador.
Los controles experimentales siguen apagados por defecto y respetan el acceso
manual a notificaciones existente. No hay activación Binder desde ajustes.

Fondos: conserva Panorama C30, paisaje nocturno, azul oscuro y la importación
personalizada ya existente. No se añade desenfoque ni fondo derivado de portada
sin evidencia de rendimiento en este hardware; esa opción adicional queda pendiente.
No se modificó el trazado de los seis HOME anteriores ni el del velocímetro.

Capturas Canvas nativas de la interfaz real, **con fixtures identificados como
pruebas locales**, en build/local-captures/G_MEDIA_CENTER:

- G_SIN_SESION_LOCAL.png
- G_REPRODUCIENDO_FIXTURE_LOCAL.png
- G_CARATULA_ACTUALIZADA_FIXTURE_LOCAL.png
- G_ACCIONES_NO_SOPORTADAS_FIXTURE_LOCAL.png
- G_ACCESO_REVOCADO_LOCAL.png

No son capturas de la autoradio. Se inspeccionaron visualmente junto con las
regresiones A–F, sin sustituir fondos ni usar propuestas gráficas como evidencia.

## Multimedia, Binder y estabilidad

Se corrigen dos riesgos del observador estándar: tokens duplicados en la lista y
la selección basada en una lista anterior cuando cambia la fuente antes del
callback. Los comandos revalidan la selección con la lista viva, acciones y token;
callbacks retirados no pueden destruir un handle nuevo. Las pruebas cuentan una
única llamada por comando y ninguna por eventos repetidos.

MediaCoordinator solo habilita ANDROID; rechaza JANCAR_QUARANTINED y permite estado
de apertura de apps sin comandos. Captura fallos del proveedor para dejar un HOME
neutro. No mezcla metadatos ni propaga un comando entre proveedores.

JancarContract y JancarBinderTransport completan serialización, callback1/2,
protección de buffers, respuestas, muerte, reconexión explícita y limpieza con
endpoint inyectado. El proveedor existente consume esos eventos en pruebas.
No hay bindService, descubrimiento ni ruta de producción que obtenga un Binder.
JancarMediaProvider.command continúa devolviendo false. Contrato, permisos,
anclas DEX y límites se detallan en JANCAR_CONTRACT.md. Se conserva Unlicense.

GpsWorker serializa LocationManager en segundo plano, conserva UI en main y
usa propietarios débiles/generaciones. Watchdog6s no deja una respuesta tardía
registrar listeners. Se mantiene SpeedValue, km/h, permisos, preferencias y ciclo
de vida visible, sin TripService/ACC. El IPC atascado puede permanecer esperando
en el trabajador; no se afirma que Java pueda abortarlo ni reparar el chip GPS.

Diagnóstico existente ampliado con RAM disponible, apps originales detectadas,
sesiones/capacidades y códigos recientes de error en RAM, acotados a8 entradas.
Exportación por lista permitida, sin metadata musical, coordenadas, identificadores,
inventario completo de apps, tokens ni texto de excepciones. No se duplicó pantalla.

## Pruebas, lint y rendimiento

Las91 regresiones previas se conservaron. GpsLifecycleTest espera ahora el worker;
una aserción del callback Binder verifica el entero raw, sin adjudicarle milisegundos.
Se añaden GpsAsyncTest(6), JancarContractTest(9), MediaSafetyTest(5) y MediaCenterTest(7).
Robolectric API27; gráficos nativos para capturas y buffers RGB565/ARGB.

Durante la implementación se corrigió el aviso MissingPermission del registro GPS
añadiendo comprobación en el trabajador. Dos fallos de fixtures se corrigieron:
el bitmap RGB565 requería Canvas/Bitmap nativo en lugar del shadow legado; un
ImageView vacío conserva un BitmapDrawable cuyo bitmap es null. No se cambiaron
los requisitos de producción para ocultarlos. La ejecución final tiene118/118.

Clasificación de las70 advertencias y resultado en LINT_INITIAL_CLASSIFICATION.csv,
lint-results-debug.xml y LINT_AND_PERFORMANCE.md. Se eliminaron asignaciones de
geometría en dibujo y se explicitó performClick. Un aviso de Cell permanece porque
el gesto delega en View; no se añade una segunda llamada que duplique clicks.
Los52 recursos se conservan; no se borra identidad visual para reducir el contador.

Mediciones locales disponibles: tamaño del APK, bytes de bitmaps y tiempos de
render+PNG en system-out, contador de llamadas GPS simuladas y reciclado de cajón.
No son PSS/FPS/latencia del Cortex-A7. No hay nuevas mediciones físicas ni emulador.

## Reproducción y Git

Proyecto de trabajo: C:/APK aUTO RADIO/2026-10-27/codex-guardar-proyecto-drive-home-en/outputs/drive-home-ac8227l.
Rama local completa: consolidation/v3.4-quality. Cinco commits funcionales separados
en CODE_COMMITS.txt; código de este APK fijado por build-v3.5.0-experimental-code,
`19df4439e47d0a67791d6f7a1532db9c0d093305`.

Publicación preparada sobre origin/main saneado, en un worktree independiente:
C:/APK aUTO RADIO/publication-drivehome-v35. Rama experimental/drivehome-v3.5-native.
La referencia v3.4 solo-fuentes es5a578d5 y los cinco bloques posteriores conservan
la equivalencia en PUBLICATION_CODE_COMMITS.txt. **No se sube la rama local con
historial/recursos privados.** Estado remoto final en PUBLICATION.md.

Se restauraron71 recursos en ese worktree exclusivamente de forma local, se verificó
que todos siguen ignorados y assembleDebug compiló de nuevo. Todas las entradas
ZIP del APK resultan idénticas a la entrega canónica. Su contenedor APK tiene otro
SHA256 (registrado en APK_AND_TESTS.json): no se afirma reproducción bit a bit de
metadatos ZIP/firma. Ese APK de comprobación no se distribuye como otra versión.

Comando ejecutado desde el workspace:

```powershell
powershell -NoProfile -ExecutionPolicy Bypass -File "2026-10-27/codex-guardar-proyecto-drive-home-en/outputs/drive-home-ac8227l/scripts/build-local.ps1" -Toolchain "2026-10-22/codex-conexi-n-adb-autoradio-android/work/drivehome_toolchain" -Offline
```

JDK17.0.17, Gradle8.4, AGP8.1.4, SDK/Build Tools34.0.0, JUnit4.13.2 y
Robolectric4.12.2. Bypass solo en el proceso del script propio; no cambia políticas
globales. Clave externa recuperada, nunca incluida. Sin instalaciones globales.
Logs reales en recovery-v34-consolidation: quality-block.log, gps-block.log,
g-and-contract-block.log, verification-v35.log, delivery-verification.log y
publication-assembly.log. El último de regresión corresponde al estado entregado.

## Continuidad y próximos pasos

No se encontró v3.3; no se vuelve a buscar en los mismos directorios sin evidencia
nueva. REGRESSION_MATRIX.md distingue funciones documentadas de cambios desconocidos.
La extracción futura del APK instalado permitirá comparar fuente/recursos/firma.

Pendiente físicamente: fuentes reales Jancar, permisos, radio/FM/Bluetooth,
GPS de la unidad, HOME/Atrás, suspensión/reanudación, retorno de reversa y reinicio.
También queda confirmar contrato/permisos instalados y unidades de progreso Binder.
No se modifica firmware, MCU, CANBUS, ACC, reversa, Jancar, Land93 o AppLand46.

El siguiente paso técnico es revisar el APK instalado/firma y esa matriz con la
autoradio disponible, antes de instalar. Binder continúa bloqueado incluso entonces
hasta una etapa específica de validación autorizada. No desinstalar para resolver firmas.
