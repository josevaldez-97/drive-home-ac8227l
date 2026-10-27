# Continuidad desde otra computadora

1. Autenticarse en GitHub con una cuenta autorizada al repositorio privado.
2. `git clone --branch feature/drivehome-v3.2-integration https://github.com/josevaldez-97/drive-home-ac8227l.git`
3. Consultar `git branch -a` y `docs/HISTORIAL.md`; no fusionar automáticamente con main.
4. Preparar JDK 17, Gradle 8.4, Android SDK plataforma 34 y Build Tools 34.0.0. El plugin Android fijado es 8.1.4. Dependencias de pruebas: JUnit 4.13.2 y Robolectric 4.12.2. No existe Gradle Wrapper en las fuentes recibidas; usar Gradle 8.4 instalado por separado.
5. Crear `local.properties` con el SDK local; nunca versionarlo.
6. `app/build.gradle` permite indicar un keystore privado mediante `DRIVEHOME_DEBUG_KEYSTORE`; no se incluye ninguna clave. Las cadenas `android` de la configuración debug son valores estándar públicos de Android y no son credenciales personales. La firma original requiere transferir la clave mediante un canal privado separado. Un APK con otra clave no permite actualizar la instalación existente conservando identidad de firma.
7. El Gradle original usa rutas relativas para el usuario de Robolectric (`../drivehome_toolchain/robolectric-user`) y las capturas (`../../outputs/DRIVEHOME_V3_2_INTEGRACION/CAPTURAS_LOCALES`). Se documentan tal como están; no se editaron archivos Android ni Gradle en esta tarea. `DRIVEHOME_TEST_TMP` puede acortar la ruta temporal en Windows.

Consultar `docs/reports/DRIVEHOME_V3_2_INTEGRACION/` para límites y resultados previos: 75 pruebas API27 documentadas sin fallos; última repetición centrada en 25 de integración. Se preserva la evidencia original, sin volver a ejecutar pruebas ni afirmar verificación nueva en hardware.

El corte UTC figura en BACKUP_MANIFEST.json. El desarrollo y la prueba física del chat HOME Auto seguían activos: los resultados posteriores al corte necesitan otro commit.

## Exclusiones

No se incluyen claves de firma, archivos local.properties, cachés Gradle, SDK/JDK/Gradle descargados, builds, APK/AAB/ZIP, volcados o desensamblados extensos de APK OEM, ni capturas de pantalla del dispositivo con posibles datos personales. Las copias de informes ocultan rutas de usuario, IP privadas, MAC, correos y el código de fábrica identificado. Se mantienen las fuentes sin cambios y los recursos A–F ya usados por el proyecto.

El respaldo está separado de Auto QR Service, Control Financiero y TV Box XQ4. No se efectuó ninguna acción sobre la autoradio.
