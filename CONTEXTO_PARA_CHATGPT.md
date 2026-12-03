# Drive Home — continuidad al 2026-12-03

Proyecto: `C:/APK aUTO RADIO/2026-10-27/codex-guardar-proyecto-drive-home-en/outputs/drive-home-ac8227l`.
Rama de trabajo: `experimental/media-controls-recovery`.
Base recuperada: f9721d51d94321fe00b4462fddd1c56e50f07c27, v3.2.0 experimental (11).
Resultado: v3.4.0 experimental (14). No se encontró v3.3.0 (13), validada por el
usuario en doce pruebas físicas. No afirmar que esta rama incluye sus cambios.

Objetivo: launcher nativo para AC8227L / 8227L_demo, Android real 8.1 API 27,
ARMv7, 2 GB RAM, 1024×600. Preservar A–F y fondos Great Wall Voleex C30.
No root, firmware, MCU, CANBUS, ACC/reversa, shared UID system ni claves de
plataforma. Conservar Jancar y Land=93/AppLand=46. No dispositivos físicos ahora.

Recuperación previa: `C:/APK aUTO RADIO/recovery-2026-12-03/drivehome-before.bundle`.
Se preservaron copias y APK anteriores. Ningún archivo versionado estaba ausente:
494 imágenes en el repositorio, 52 recursos bitmap en app/src/main/res. No hay una
lista identificable de las supuestas 71 faltantes que permita una comparación exacta.

Build: JDK Microsoft 17.0.17, Gradle 8.4, AGP 8.1.4, compileSdk/Build Tools 34,
minSdk/targetSdk 27, JUnit 4.13.2, Robolectric 4.12.2. Toolchain recuperado en
`2026-10-22/codex-conexi-n-adb-autoradio-android/work/drivehome_toolchain` desde la raíz
del workspace. Ver comando reproducible en REPORT.md. Clave privada fuera de Git.

Implementado: MediaProvider/MediaState, OemMediaObserver conservado con TransportControls,
selección inequívoca o manual, verificación de acciones y token, panel Multimedia
en los seis encabezados, controles experimentales apagados por defecto, fallback
a apps originales, diagnóstico local exportable sin metadatos personales.
El acceso a notificaciones debe ser preparado y concedido manualmente.

Referencia clonada aparte: web-gdl/Laucher_8227L_JCAC10003, main,
e88da5330fdcb9c831ff6e53c35cba0e9c953698, VERSION 3.8.0, Unlicense.
Matriz y comparación en REFERENCE_AUDIT.md. Códigos IMedia coinciden con APK local
de servicios 3.0.0; no demuestra permisos de usuario normal ni estado instalado.
JancarMediaProvider está en cuarentena SIN transporte real ni opción para habilitarlo.
Solo Probe y callback 2 simulados. No se comunica con system/car.

Verificado: base 75/75; final 91/91 en Robolectric API27; lint 0 errores/70 advertencias.
Sin emulador ni pruebas físicas nuevas. Capturas locales A–F inspeccionadas.
APK: deliverables/DriveHome-v3.4.0-experimental-debug.apk, 2.551.603 bytes.
SHA-256: 1c122720bb5ba9b7ff6fbc5136bd62e05aebd648b39483dcf96117c186a3469a.
Certificado debug: cbbb8d675628c975d3f775a897e4548761b6864b326f28f046e971c07c80d080.
APK raíz del workspace tiene OTRA firma (fd198826…); la de v3.3 instalada es desconocida.
No desinstalar ni prometer actualización compatible sin verificarla.

Pendientes: recuperar fuentes/APK de v3.3 y reconciliar antes de instalar; pruebas
físicas en PHYSICAL_VALIDATION.md; contrato Binder completo, permisos y transporte
asíncrono antes de habilitarlo; revisar riesgo de LocationManager síncrono en
GpsSpeed. Favoritos, fondos, temas y caché ya existen; no duplicarlos.
Sin mediciones de rendimiento en hardware. No presentar simulación como Jancar real.
