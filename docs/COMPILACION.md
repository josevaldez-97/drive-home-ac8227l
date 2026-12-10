# Compilación y firma

Para una tarea funcional autorizada; no ejecutar como comprobación documental.
Referencia del proyecto: JDK17, Gradle8.4, AGP8.1.4, SDK34/Build Tools34,
min/target API27, JUnit4 y Robolectric4.12.2. El Wrapper Gradle sí está versionado.

## Antes de compilar

1. Confirmar rama/HEAD y conservar cambios ajenos según AGENTS.
2. Localizar herramientas y cachés existentes mediante
   [CONTINUIDAD.md](CONTINUIDAD.md#herramientas-y-rutas-de-la-pc-principal).
3. Restaurar únicamente recursos autorizados de EXCLUSIONES.json, verificar sus
   SHA-256 y exclusión de Git. La clave histórica se proporciona por separado.
4. Definir DRIVEHOME_DEBUG_KEYSTORE explícitamente. El fallback global
   ~/.android/debug.keystore no garantiza la firma histórica.
5. Revisar scripts/build-local.ps1: fija JDK/Gradle/cachés, escribe local.properties,
   ejecuta assembleDebug, testDebugUnitTest y lintDebug; genera una APK local.
   -Offline requiere que las dependencias y runtimes ya estén cacheados.

No generar claves ni recursos sustitutos para hacer pasar una compilación.
No instalar automáticamente. Una entrega debe verificar el APK concreto y su
certificado, no solo su nombre o versionCode.

La variante CI usa recursos sintéticos y paquete separado: no es una entrega
de producción. No lanzar Actions ni abrir un PR por rutina en una tarea sin APK.
El workflow existente escucha PR y una rama experimental específica; no se modifica aquí.

La [guía previa](https://github.com/josevaldez-97/drive-home-ac8227l/blob/3ea45c41b7e74f2ff3179d55ef2838d3ad01cd7d/docs/COMPILACION.md)
es histórica; sus afirmaciones de ausencia de Wrapper y rutas relativas no
sustituyen la configuración del checkout actual.
