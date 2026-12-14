# Code37 · integración y candidata

Integración `e621924235d6d503bf4e1404813e24df4831e98e`. Fuente de la candidata `1946b9fe9f4b8f9d1e0a1476c6a9f806ed3fe021`. [Transferencia a Windows](../CODE37_HANDOFF.md).

## Validación de ambos checkpoints

```sh
./gradlew --offline --no-daemon --max-workers=2 --console=plain --continue assembleCi testCiUnitTest lintCi
node --test scripts/code34-boundaries.test.cjs scripts/code36-boundaries.test.cjs
```

| Evidencia | Integración | Candidata |
|---|---|---|
| Pruebas por nombre y por suite | [420/420](tests.json) | [420/420](rc-tests.json) |
| Salvaguardas funcionales | [5/5](safeguards.txt) | [5/5](rc-safeguards.txt) |
| assembleCi | Correcto | Correcto |
| lintCi | 0 errores, 137 advertencias | 0 errores, 137 advertencias |

Se cotejaron clase y nombre de cada método con Code36 y con las dos ramas. Se conservaron los 395 originales y los 16 añadidos, con las expectativas correspondientes al selector y a la barra nuevos. Los nueve casos de IntegratedEditorTest cubren instantánea conjunta, estilos día/noche, cero y herencia, perfiles y referencias de apps, historial, restauración interrumpida con y sin recibo, lector del prototipo, datos inválidos, cancelación con cambio de tamaño y mínimos táctiles. La primera prueba de daño de clave no alteraba la cadena por el escape JSON de la barra. Se corrigió la entrada de prueba y se mantuvo la aserción que exige datos distintos.

El control de límites conserva las comparaciones de Code36 y revierte solo los ajustes explícitos de tamaño del paginador para comparar las rutas originales. Se verifican las dos parejas exactas de versión autorizadas y los hashes de la actividad y la persistencia revisadas. Los motores, permisos y firma no presentan cambios. La configuración de la candidata difiere de la integración en dos líneas de app/build.gradle.

## Capturas de la candidata

Robolectric API 27 con recursos sintéticos. El texto CI FIXTURE y los iconos de muestra pertenecen a esas pruebas. Los objetivos medidos de C, G, J y N tienen al menos 48 × 48 px visibles en mdpi. La prueba HEX enfoca el campo, aplica el texto y alterna alturas conservando la instancia. Se debe verificar el teclado Android real. El entorno registró un aviso de decodificador sin implementación durante la suite. Falta probar imágenes privadas y reproducción en el equipo.

| Vista | 1024 × 600 | 1024 × 534 |
|---|---|---|
| Sport HOME | [600](captures/home-600.png) | [534](captures/home-534.png) |
| Editor universal | [600](captures/editor-600.png) | [534](captures/editor-534.png) |
| Inspector | [600](captures/inspector-600.png) | [534](captures/inspector-534.png) |
| Capas de imagen | [600](captures/layers-600.png) | [534](captures/layers-534.png) |
| Composición libre | [600](captures/free-600.png) | [534](captures/free-534.png) |
| Edición HEX | [600](captures/hex-600.png) | [534](captures/hex-534.png) |
| G · controles | [600](captures/home-106-600.png) | [534](captures/home-106-534.png) |
| J · páginas | [600](captures/home-109-600.png) | [534](captures/home-109-534.png) |
| N · carrusel y vídeo | [600](captures/home-113-600.png) | [534](captures/home-113-534.png) |
| 1 · A | [600](captures/home-100-600.png) | [534](captures/home-100-534.png) |
| 2 · B | [600](captures/home-101-600.png) | [534](captures/home-101-534.png) |
| 3 · C | [600](captures/home-102-600.png) | [534](captures/home-102-534.png) |
| 4 · D | [600](captures/home-103-600.png) | [534](captures/home-103-534.png) |
| 5 · E | [600](captures/home-104-600.png) | [534](captures/home-104-534.png) |
| 6 · F | [600](captures/home-105-600.png) | [534](captures/home-105-534.png) |
| 8 · H | [600](captures/home-107-600.png) | [534](captures/home-107-534.png) |
| 9 · I | [600](captures/home-108-600.png) | [534](captures/home-108-534.png) |
| 11 · K | [600](captures/home-110-600.png) | [534](captures/home-110-534.png) |
| 12 · L | [600](captures/home-111-600.png) | [534](captures/home-111-534.png) |
| 13 · M | [600](captures/home-112-600.png) | [534](captures/home-112-534.png) |
| Natural Minimalista | [600](captures/home-0-600.png) | [534](captures/home-0-534.png) |
| C30 Premium moderna | [600](captures/home-3-600.png) | [534](captures/home-3-534.png) |
| Media Center moderna | [600](captures/home-4-600.png) | [534](captures/home-4-534.png) |

## Archivos de aplicación, pruebas y salvaguardas frente a Code36

- `app/build.gradle`
- `app/src/main/java/com/ac8227l/drivehome/AutomotiveDialView.java`
- `app/src/main/java/com/ac8227l/drivehome/DashboardBackup.java`
- `app/src/main/java/com/ac8227l/drivehome/DashboardHost.java`
- `app/src/main/java/com/ac8227l/drivehome/DashboardLayout.java`
- `app/src/main/java/com/ac8227l/drivehome/DashboardRenderer.java`
- `app/src/main/java/com/ac8227l/drivehome/DashboardStore.java`
- `app/src/main/java/com/ac8227l/drivehome/DashboardTemplates.java`
- `app/src/main/java/com/ac8227l/drivehome/EditorBridge.java`
- `app/src/main/java/com/ac8227l/drivehome/ImageControls.java`
- `app/src/main/java/com/ac8227l/drivehome/LabClockView.java`
- `app/src/main/java/com/ac8227l/drivehome/LabMediaView.java`
- `app/src/main/java/com/ac8227l/drivehome/LabSpeedView.java`
- `app/src/main/java/com/ac8227l/drivehome/LayoutEditor.java`
- `app/src/main/java/com/ac8227l/drivehome/LayoutGallery.java`
- `app/src/main/java/com/ac8227l/drivehome/LegacyDashboardAdapter.java`
- `app/src/main/java/com/ac8227l/drivehome/ModularHome.java`
- `app/src/main/java/com/ac8227l/drivehome/NativeDriveActivity.java`
- `app/src/main/java/com/ac8227l/drivehome/TemplatePanel.java`
- `app/src/main/java/com/ac8227l/drivehome/UniversalStyle.java`
- `app/src/main/java/com/ac8227l/drivehome/VisualColorPicker.java`
- `app/src/main/java/com/ac8227l/drivehome/VisualLabView.java`
- `app/src/main/java/com/ac8227l/drivehome/WidgetAppearanceBinding.java`
- `app/src/main/java/com/ac8227l/drivehome/WidgetCatalog.java`
- `app/src/main/java/com/ac8227l/drivehome/WidgetStylePanel.java`
- `app/src/main/res/values/editor_universal.xml`
- `app/src/test/java/com/ac8227l/drivehome/DashboardBackupTest.java`
- `app/src/test/java/com/ac8227l/drivehome/DashboardIntegrationTest.java`
- `app/src/test/java/com/ac8227l/drivehome/DashboardPilotTest.java`
- `app/src/test/java/com/ac8227l/drivehome/IntegratedEditorTest.java`
- `app/src/test/java/com/ac8227l/drivehome/UniversalDashboardTest.java`
- `app/src/test/java/com/ac8227l/drivehome/VisualLabTest.java`
- `scripts/code36-boundaries.test.cjs`
