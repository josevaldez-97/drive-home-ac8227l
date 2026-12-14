# Code37 · evidencia de arquitectura

Base Code36 `7f31ba8d1d453c474ffa7248e4242abda9cc3d9a`. Fuente `72c3519ffdbccc15ba5fc898386c9ac9b7ead71b`. Rama `experimental/code37-universal-architecture`. [Contrato compartido](../CODE37_CONTRACTS.md).

## Validación reproducible

```sh
./gradlew --offline --no-daemon --max-workers=2 --console=plain --continue assembleCi testCiUnitTest lintCi
node --test scripts/code34-boundaries.test.cjs scripts/code36-boundaries.test.cjs
```

- [Resultados por suite](validation.json). 403 pruebas aprobadas en 46 suites, sin omisiones. Se conservan los 395 casos anteriores y se añaden ocho. Las expectativas de exclusión pasan de la moderna 3, ahora admitida, al identificador archivado 1. Se adaptan las pruebas de navegación al selector único y al acceso común de Ajustes.
- Pasaron las cinco salvaguardas. Se fijaron los hashes de DashboardStore, DashboardBackup y la Activity revisada. Se comparan también los controles G, callbacks y bloques protegidos con Code36 y se conservan las comprobaciones anteriores.
- Compilación CI correcta. Lint terminó sin errores y con 137 advertencias. Gradle informó de API obsoletas y el entorno imprimió un aviso de decodificador de imagen sin implementación. No se certifica la decodificación de todos los recursos privados.
- Primero se ejecutó la prueba de A, G, J, N, Sport y Libre. La primera suite completa detectó un retorno prematuro al HOME al guardar el perfil nocturno tras cambiar de tamaño. Se mantuvo la sesión hasta finalizar el retorno y se repitió la suite completa.
- Las pruebas de las 19 carátulas verifican montaje, espacio mínimo del widget, edición, cancelación y codificación. Las pruebas específicas cubren acciones de navegación, respaldo y compatibilidad. No se ejercitaron todas las combinaciones posibles de gestos, estilos y aplicaciones de terceros.
- API 27 local con Robolectric y recursos sintéticos. Sin instalación ni APK de publicación. Pendientes radio AC8227L, imágenes privadas, uso táctil de paneles reducidos, reproducción real y equivalencia de las preferencias históricas. Se conserva versionCode 36.

## Capturas locales

[Galería](captures/gallery-534.png) · [Editor J a 600](captures/editor-J-600.png) · [Editor J a 534](captures/editor-J-534.png)

| Plantilla | 1024 × 600 | 1024 × 534 |
|---|---|---|
| A · CarPlay | [600](captures/home-100-600.png) | [534](captures/home-100-534.png) |
| B · Dashboard | [600](captures/home-101-600.png) | [534](captures/home-101-534.png) |
| C · Paginado | [600](captures/home-102-600.png) | [534](captures/home-102-534.png) |
| D · C30 Premium | [600](captures/home-103-600.png) | [534](captures/home-103-534.png) |
| E · C30 Digital | [600](captures/home-104-600.png) | [534](captures/home-104-534.png) |
| F · C30 Night | [600](captures/home-105-600.png) | [534](captures/home-105-534.png) |
| G · Media Center | [600](captures/home-106-600.png) | [534](captures/home-106-534.png) |
| H · CarPlay Plus | [600](captures/home-107-600.png) | [534](captures/home-107-534.png) |
| I · Dashboard Pro | [600](captures/home-108-600.png) | [534](captures/home-108-534.png) |
| J · Smart Pages | [600](captures/home-109-600.png) | [534](captures/home-109-534.png) |
| K · C30 Elite | [600](captures/home-110-600.png) | [534](captures/home-110-534.png) |
| L · C30 Digital Pro | [600](captures/home-111-600.png) | [534](captures/home-111-534.png) |
| M · Night Premium | [600](captures/home-112-600.png) | [534](captures/home-112-534.png) |
| N · Media Center Pro | [600](captures/home-113-600.png) | [534](captures/home-113-534.png) |
| Sport Dashboard | [600](captures/home-2-600.png) | [534](captures/home-2-534.png) |
| C30 Premium moderna | [600](captures/home-3-600.png) | [534](captures/home-3-534.png) |
| Media Center moderna | [600](captures/home-4-600.png) | [534](captures/home-4-534.png) |
| Natural Minimalista | [600](captures/home-0-600.png) | [534](captures/home-0-534.png) |
| Composición libre | [600](captures/home-5-600.png) | [534](captures/home-5-534.png) |

## Archivos del cambio de fuente

- `app/src/main/java/com/ac8227l/drivehome/DashboardBackup.java`
- `app/src/main/java/com/ac8227l/drivehome/DashboardHost.java`
- `app/src/main/java/com/ac8227l/drivehome/DashboardLayout.java`
- `app/src/main/java/com/ac8227l/drivehome/DashboardStore.java`
- `app/src/main/java/com/ac8227l/drivehome/DashboardTemplates.java`
- `app/src/main/java/com/ac8227l/drivehome/LayoutGallery.java`
- `app/src/main/java/com/ac8227l/drivehome/LegacyDashboardAdapter.java`
- `app/src/main/java/com/ac8227l/drivehome/ModularHome.java`
- `app/src/main/java/com/ac8227l/drivehome/NativeDriveActivity.java`
- `app/src/main/java/com/ac8227l/drivehome/TemplatePanel.java`
- `app/src/main/java/com/ac8227l/drivehome/VisualLabView.java`
- `app/src/test/java/com/ac8227l/drivehome/DashboardBackupTest.java`
- `app/src/test/java/com/ac8227l/drivehome/DashboardIntegrationTest.java`
- `app/src/test/java/com/ac8227l/drivehome/UniversalDashboardTest.java`
- `app/src/test/java/com/ac8227l/drivehome/VisualLabTest.java`
- `docs/CODE37_CONTRACTS.md`
- `scripts/code36-boundaries.test.cjs`
