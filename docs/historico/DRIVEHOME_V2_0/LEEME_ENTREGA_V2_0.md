> Informe histórico saneado. Su estado corresponde a su fecha; consultar ESTADO_ACTUAL.md para la situación vigente. Algunos enlaces a binarios/evidencias originales son referencias al archivo local privado y no se distribuyen.

# Drive Home v2.0 — entrega para revisión visual y técnica

## Estado y alcance

APK **compilado, firmado y no instalado en la autoradio**. Se siguió el último pedido: detenerse antes de instalar y presentar referencias, capturas y APK. No se cambió HOME, autoarranque, permisos, Land/AppLand, Jancar, KISS, firmware, MCU/CANBUS, cámara ni aplicaciones OEM. No se efectuó una prueba física de v2.0. La consulta de solo lectura previa al desarrollo registró v1.1/code3 instalada y Jancar HOME con 93/46; ver 00_ESTADO_DESARROLLO.json. Una consulta final independiente de solo lectura confirmó de nuevo v1.1/code3 instalada, Jancar HOME, Land=93/AppLand=46 y PID 1197. Ver ESTADO_FINAL_SOLO_LECTURA.json; no se abrió ninguna interfaz ni se modificó el equipo para esa consulta.

Base: fuentes reales de v1.1, preservadas junto con su APK, certificado, informes y SHA256 en RESPALDO_V1_1, verificado sin sobrescribir. Desarrollo separado: DriveHome_AC8227L_v2.0-dev. La interfaz ahora usa controles Android nativos en vez de WebView; conserva entrada com.ac8227l.drivehome/.MainActivity, asociaciones OEM y preferencias drivehome/launcher_config_v1. El cambio evita depender de la superficie WebView que presentó pantalla negra en v1.1; **no demuestra ni corrige experimentalmente la causa de aquella incidencia**. El retorno desde FM debe comprobarse otra vez en hardware.

## APK y verificaciones

- Paquete: com.ac8227l.drivehome. Versión 2.0.0, code4; actualización sobre v1.1/code3.
- minSdk27, targetSdk27, compileSdk34; Java8, AGP8.1.4, Gradle8.4, JDK17.
- Sin bibliotecas nativas en el APK: no exige ARM64. Compatible a nivel de empaquetado/API con ARMv7 de la unidad.
- Único permiso: ACCESS_FINE_LOCATION, ya presente en v1.1. No Internet, llamadas, contactos, almacenamiento, notificaciones privilegiadas ni permiso GPS en segundo plano.
- Firma debug igual a v1.1: cbbb8d675628c975d3f775a897e4548761b6864b326f28f046e971c07c80d080. Firma verificada; APK 391612 bytes.
- SHA-256: `e5e84db55b3f16108c0079a5c05416c3f1f6ae112779ed5cb8b593ec2f21ac0a`.
- Sin categoría HOME, BOOT_COMPLETED ni servicios de autoarranque. Sin WebView, HTML o motor de navegador dentro de la nueva interfaz.
- assembleDebug, lintDebug y pruebas: BUILD SUCCESSFUL. 7 pruebas JUnit, cero fallos; 59 avisos lint, ningún Error/Fatal. Solo se mantiene la excepción ExpiredTargetSdkVersion por distribución privada API27; no se publica en Play. Ver EVIDENCIAS.

## Qué se validó localmente

Los doce PNG de CAPTURAS_ANDROID_LOCAL se renderizaron desde las **vistas Android de producción compiladas**, con Robolectric 4.12.2 Native Graphics y framework API27, a 1024×600. No son las láminas pegadas ni una simulación HTML. Tampoco son capturas de un APK ejecutado en la radio o un emulador completo: el framework está virtualizado en la PC.

Las capturas del cajón usan un inventario de prueba basado en aplicaciones observadas antes; no consultan en vivo esta radio. Los iconos disponibles provienen de recursos ya respaldados o recortes de capturas reales anteriores, con procedencia en ICONOS_FIXTURES_PROCEDENCIA.json. Donde falta un icono en ese entorno aparece el icono genérico Android. Los fixtures pertenecen únicamente a src/test y **no están en el APK**. En producción, AppRepository consulta PackageManager y carga el icono de cada app realmente instalada; nunca fabrica ese inventario.

Se comprobaron selección de seis estilos mediante el menú, persistencia al recrear actividad, cambio sin enviar aperturas externas, accesos presentes, cajón, cambio de página, gesto con cancelación del clic, Atrás al HOME interno y después a Jancar, rechazo GPS de edad/precisión inválida y controles de exportación/permiso de OemIntegration. YouTube se probó con paquete oficial simulado y rechazo de sustituto navegador. Estos tests no prueban radio, audio, BT, GPS, cámara o aplicaciones OEM reales.

## Conclusión

**Operativo en pruebas locales:** seis composiciones, menús de administración, fecha/hora por reloj Android, cambio persistente, navegación/Atrás, cajones con páginas, búsqueda y caché, guardas de accesos OEM y validación matemática GPS. **Parcial:** fidelidad de fondos y cajones A/B sin referencia explícita; integración de aperturas OEM y GPS pendientes de ejecución física v2.0. **No disponible con los permisos actuales:** metadatos/control general de sesiones multimedia; se abre el reproductor OEM. MCU/CANBUS y cámara no se integran por diseño, lo cual no prueba incompatibilidad del hardware.

No se da por terminado el diseño ni se garantiza pixel-perfect. Ver DIFERENCIAS_VISUALES.md. El APK es candidato a una prueba controlada posterior **solo tras aprobación visual y técnica**, con prioridad en retorno FM→Drive Home. No está aprobado para establecerlo como HOME; el manifest ni siquiera ofrece ese modo. Jancar debe conservarse instalado y activo.
