# Compilación: limitación actual

## Entorno v3.5

JDK 17.0.17, Gradle 8.4, AGP 8.1.4, SDK/Build Tools 34.0.0, Java 8, minSdk/targetSdk 27, JUnit 4.13.2, Robolectric 4.12.2. app/build.gradle usa DRIVEHOME_DEBUG_KEYSTORE y opciones DRIVEHOME_TEST_HOME/DRIVEHOME_TEST_TMP; salidas en build. Restaurar 71 recursos exactos por hash y git check-ignore, proporcionar clave histórica externa, configurar JDK y SDK, ejecutar Gradle 8.4 testDebugUnitTest lintDebug assembleDebug. Revisar firma y resultados, no instalar. Sin Wrapper ni recursos privados en Git. La reconstrucción informada produjo entradas ZIP iguales, contenedor distinto; no prometer reproducibilidad bit a bit ni portabilidad comprobada en otra PC. [Informe](continuity-v35/REPORT.md) · [Migración](CONTINUIDAD_Y_RESPALDO.md).

---

**Antecedentes conservados:** priorizar actualización superior donde haya diferencias.

**La copia para GitHub excluye temporalmente recursos con derechos pendientes. No es autocontenida para compilar.** Antes de usar el procedimiento conservado abajo, restaurar los archivos exactos de EXCLUSIONES.json desde el archivo privado y verificar SHA256. No subirlos al repositorio: sus patrones están ignorados. También sigue pendiente eliminar la dependencia de rutas relativas del toolchain y validar un checkout limpio.

No se recompiló, creó APK o cambió código funcional durante esta consolidación. No generar binarios públicos de cada modificación documental.

# Compilación y firma

La entrega v3.2 utiliza Android Gradle Plugin 8.1.4, compileSdk 34, build-tools 34.0.0 y minSdk/targetSdk 27. Las fuentes usan Java 8; para ejecutar Gradle se necesita JDK 17 y una versión de Gradle compatible con AGP 8.1.4. Pruebas: JUnit 4.13.2 y Robolectric 4.12.2.

La copia conserva el build original. No incluye SDK, JDK, Gradle ni Gradle Wrapper. El toolchain privado existente es la referencia para repetir la compilación anterior.

## Entorno Windows

Configurar JAVA_HOME, ANDROID_HOME y la ruta de Gradle. Mantener fuera del repositorio la clave original. Desde la raíz del proyecto:

```powershell
$env:DRIVEHOME_DEBUG_KEYSTORE = 'RUTA_LOCAL_PRIVADA/debug.keystore'
$GradleDriveHome = 'RUTA_GRADLE/bin/gradle.bat'
& $GradleDriveHome --no-daemon testDebugUnitTest lintDebug assembleDebug
```

Revisar tests, Lint y certificado mediante apksigner antes de ofrecer una actualización. No instalar automáticamente. Las contraseñas estándar `android` del build debug no sustituyen al archivo privado de firma, que no se distribuye.

## Portabilidad pendiente

El build de pruebas conserva rutas relativas al antiguo toolchain y a outputs: revisar `testHome`, `drivehome.output` y el fallback del keystore antes de CI. La variable anterior permite proporcionar la clave sin utilizar ese fallback. No se cambió el build auditado ni se afirma compilación reproducible desde un checkout limpio todavía.

Un APK compilado con otra clave no puede actualizar la instalación original. Si difiere la firma, detenerse: no desinstalar ni borrar datos. Conservar un APK anterior no garantiza poder instalar una versión de menor versionCode sobre la actual.

Las dependencias proceden de Google/Maven Central. Una máquina nueva necesita herramientas y acceso a dependencias o cachés; este paquete no contiene esos binarios.
