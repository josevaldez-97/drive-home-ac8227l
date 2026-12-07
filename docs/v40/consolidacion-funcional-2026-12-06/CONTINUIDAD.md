# Continuidad multimedia experimental — 2026-12-06

## Punto de partida

- Rama: `experimental/consolidacion-funcional-20261206`, basada en `4b3d61d`.
- Los cambios de aplicación pendientes abarcan ocho fuentes y dos clases de prueba. Se conservaron sin descartar; el respaldo local completo está fuera del repositorio.
- El diff de trabajo no incluye metadatos que permitan atribuir cada línea a Codex o Antigravity por separado. Los cambios enumerados abajo son los adicionales observables en el lote pendiente, no una atribución forense por autor.
- Se preservó `STATUS.md` y toda la documentación previa. Este checkpoint y los reportes XML son adiciones.

## Verificación

- Java de producción: `:app:compileDebugJavaWithJavac` completó con **BUILD SUCCESSFUL**, Gradle 8.4 y JDK 17.0.17.
- Suites multimedia actuales: **73 pruebas, 0 fallos, 0 errores y 0 omitidas**:

  | Suite | Pruebas |
  |---|---:|
  | `JancarImediaIntegrationTest` | 20 |
  | `JancarImediaUiTest` | 3 |
  | `MediaCenterTest` | 13 |
  | `MediaControlsTest` | 12 |
  | `OemIntegrationV32Test` | 25 |
  | **Total** | **73** |

- Los XML del run actual, escritos el 2026-12-06 a las 23:02:21, están en [tests/current-20261206-230407](tests/current-20261206-230407/).
- También se recuperaron y conservaron los cinco XML originales que estaban en `app/build/test-results/testDebugUnitTest`; sus fechas son 22:33:41 y suman 71 pruebas aprobadas. Están en [tests/antigravity-20261206-223341](tests/antigravity-20261206-223341/). Son evidencia del run anterior, no sustituyen la repetición actual.
- No se generó ni instaló APK. No se ejecutó una auditoría general ni pruebas en la radio.
- Gradle avisó que Android SDK Platform-Tools no está instalado y que su licencia no está aceptada. No se instaló ni aceptó; no impidió la compilación Java ni estas pruebas JVM.
- La primera comprobación tomó Java 8 del `PATH` y falló al resolver AGP 8.1.4. Repetir con el JDK 17 documentado resolvió el problema; no es un fallo de compilación del código.

## Cambios adicionales observados en el diff pendiente

- Se unificó el control central de reproducción en los mosaicos multimedia compacto, G y universal: el icono/acción sigue el estado publicado, un estado desconocido ofrece opciones explícitas y la acción vuelve a validar la ruta de sesión.
- Se actualizan el nombre de fuente y la descripción de estado. La coordinación mantiene la observación multimedia durante navegación interna y entre diseños con multimedia, y la detiene al volver a un diseño clásico.
- Las pruebas añadidas/ampliadas cubren callback durante handshake, navegación entre pantallas/diseños, liberación/reutilización de la conexión, estado de reproducción desconocido y ruta obsoleta.
- Cambio lateral en `GpsSpeed`: contadores de muestras recibidas/aceptadas, edad y motivo diagnóstico. Es observabilidad; no filtra la ubicación ni cambia el valor que consume el flujo existente.
- Los cambios Jancar visibles son pruebas con dobles/fakes para el contrato integrado. No se modificó código de Jancar, firmware, MCU, CANBUS ni la autoradio.

## Pendiente antes de considerar una entrega

- Validación física en la unidad y comprobación con el servicio multimedia/Jancar real; los resultados actuales son JVM/Robolectric.
- La advertencia de Platform-Tools solo debe resolverse si una tarea futura requiere ADB, con la licencia correspondiente; no es requisito para este checkpoint.
- Mantener este estado como experimental. No instalar ni preparar APK de instalación en este paso.
