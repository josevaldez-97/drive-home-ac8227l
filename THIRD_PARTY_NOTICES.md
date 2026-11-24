# Licencias y procedencia

La licencia del código propio está pendiente de decisión del titular. No se ha elegido automáticamente una licencia global ni se debe presentar toda la aplicación como reutilizable bajo MIT por tener una dependencia MIT.

## Código reutilizado

Se documentó una adaptación Java de `AppPackageStorageImpl.kt`, de BricksOpenLauncher, copyright (c) 2021 Vadim Sinitskiy, MIT, revisión `f66e039bae8b85c2534f83b593490c1633234f86`. Los avisos completos se conservan en `app/src/main/assets/licenses/BRICKS_MIT.txt` y `NOTICE.txt`.

También se examinaron OpenLauncherTeam/openlauncher, jdvne/carlauncher y komkovla/openlauncher-audi. Examinar no equivale a incorporar. No se redistribuyen esos clones ni se atribuye MIT a todos por asociación. No se añadió código GPL o sin licencia en esta preparación.

Android SDK, JUnit, Robolectric y demás dependencias conservan sus licencias. Sus toolchains no se empaquetan aquí.

## Fondos e iconos

Los activos C30 se conservan para mantener la identidad visual. Su aprobación visual no acredita derechos de redistribución: revisar procedencia y licencia antes de publicar. Los iconos se obtienen en runtime de PackageManager; revisar por separado cualquier icono de terceros guardado como fixture o recurso.

No se incluyen firmware, APK propietarios Jancar, música USB, contactos o bases de datos del vehículo.
