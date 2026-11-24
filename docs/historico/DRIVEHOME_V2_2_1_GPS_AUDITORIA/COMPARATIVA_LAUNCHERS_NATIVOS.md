> Informe histórico saneado. Su estado corresponde a su fecha; consultar ESTADO_ACTUAL.md para la situación vigente. Algunos enlaces a binarios/evidencias originales son referencias al archivo local privado y no se distribuyen.

# Auditoría de launchers para AC8227L — 26/10/2026

Evaluación estática. No se descargaron APK, ejecutaron compilaciones externas ni conectó la autoradio. Las revisiones exactas y rutas se registran en `FUENTES_AUDITORIA.json`. No se incorporó código de estos repositorios a Drive Home.

| Aspecto | BricksOpenLauncher | OpenLauncher Audi | Car Launcher / wpfyorg |
|---|---|---|---|
| Base revisada | `f66e039` | `3e7ebe2` | `ed4fbe0` |
| API declarada | min21, target28 | min21, target36 | min28, target36 |
| API27 | Candidata por mínimo; sin prueba ejecutada y con dependencias MirrorLink | Candidata por mínimo; dependencias y ejecución sin verificar | Excluido de instalación directa por min28 |
| Interfaz | Views/Fragments, RecyclerView, Room/Rx/Dagger | Kotlin/Compose, DataStore, Coil, ViewModel | Kotlin/Compose, DataStore |
| HOME | Activity auxiliar HOME inicialmente deshabilitada, activación dinámica | MAIN/HOME/DEFAULT y singleTask | MAIN/HOME/DEFAULT y singleTask |
| Atrás/retorno | HOME auxiliar reenvía a MainActivity; MainActivity maneja nuevos intents | No se encontró tratamiento específico de Atrás/nuevo HOME en MainActivity inspeccionada | MainActivity y raíz inspeccionadas sin tratamiento específico de Atrás/nuevo HOME |
| Aplicaciones | Query de actividades, etiquetas/iconos del sistema y launch intent | Inventario por PackageManager; launch intent con fallback MAIN | Catálogo MAIN/LAUNCHER por componente; caché de iconos |
| Favoritos | Selección persistida en almacenamiento Room | Asociaciones y accesos configurables | Pinning persistido en DataStore |
| Temas/fondos | No se verificó un sistema equivalente a A–F | URI de fondo, atenuación y preferencias de aspecto | Apariencia clara/oscura; fondo personalizado no confirmado en archivos revisados |
| Ciclo de vida | Notifica visibilidad en resume/pause; HelperService/MirrorLink | Inicia ubicación en start y detiene en stop; refresca conectividad/media en resume | Repositorios media/notificaciones con inicio y cierre por DisposableEffect; no equivale por sí solo a pausa de Activity |
| Recuperación | Desactiva su componente HOME en ciertos intents; depende de su flujo específico | No se validó recuperación frente a crash loop | No se validó recuperación frente a crash loop |
| ARMv7 / 2 GiB | No hay benchmark; revisar AAR/bibliotecas antes de prometer ABI | No hay benchmark ni APK analizado; Compose no prueba exigencia ARM64 | No hay benchmark; API28 ya lo excluye |
| Apps originales AC8227L | No conoce nuestros componentes Jancar | Integración de radio de otra familia no transferible | Trabajo de hardware referido a YT5760D/AC8257, sin equivalencia demostrada |

## Licencias y decisión de reutilización

Bricks incluye un archivo MIT con atribución; cualquier reutilización sustancial exigiría conservar sus avisos y revisar dependencias por separado. Su infraestructura MirrorLink no se necesita para nuestra radio. [Licencia](https://github.com/dimskiy/BricksOpenLauncher/blob/f66e039bae8b85c2534f83b593490c1633234f86/LICENSE).

OpenLauncher Audi muestra un distintivo MIT en README, pero la búsqueda del árbol completo no encontró LICENSE/COPYING y la consulta de LICENSE devolvió 404. Ese distintivo no resuelve por sí solo la procedencia de cada archivo y dependencia: no se copiará código hasta aclararlo. [README](https://github.com/komkovla/openlauncher-audi/blob/3e7ebe2458725d57f488b4cb937bd0f2262903e4/README.md).

Car Launcher declara expresamente que no concede licencia mientras revisa procedencia. Solo se usa como referencia conceptual; no se copia código. [README y licencia declarada](https://github.com/wpfyorg/car-launcher/blob/ed4fbe0886af6222d8b596818945f27260b44f4b/README.md).

## Hallazgos verificables y límites

Los mínimos anteriores proceden de Gradle, no de publicidad ni de una instalación. No se construyeron esos proyectos, inspeccionaron sus APK de distribución ni midieron CPU/RAM. Un minSdk compatible no garantiza ausencia de APIs sin protección, compatibilidad transitiva o buen rendimiento. No se recomienda instalar ninguno como parte de este trabajo.

En Bricks, HomeStubActivity vuelve a MainActivity y esta cambia el estado del componente HOME; copiar ese flujo introduciría cambios de comportamiento que no pedimos. Son más útiles la separación de catálogo, selección y presentación y la prevención de dobles toques. [MainActivity](https://github.com/dimskiy/BricksOpenLauncher/blob/f66e039bae8b85c2534f83b593490c1633234f86/app/src/main/java/in/evilcorp/bricksopenlauncher/presentation/MainActivity.kt), [catálogo](https://github.com/dimskiy/BricksOpenLauncher/blob/f66e039bae8b85c2534f83b593490c1633234f86/app/src/main/java/in/evilcorp/bricksopenlauncher/repository/storage/AppPackageStorageImpl.kt).

En Audi, el emparejamiento start/stop de ubicación es una referencia útil de ciclo de vida. Sus permisos de comandos adicionales de ubicación, acceso MCU, WRITE_SETTINGS y actualizador no pertenecen a nuestro alcance y no se trasladan. [MainActivity](https://github.com/komkovla/openlauncher-audi/blob/3e7ebe2458725d57f488b4cb937bd0f2262903e4/app/src/main/java/com/openlauncher/app/MainActivity.kt), [manifest](https://github.com/komkovla/openlauncher-audi/blob/3e7ebe2458725d57f488b4cb937bd0f2262903e4/app/src/main/AndroidManifest.xml).

En Car Launcher, separar catálogo y apertura y acotar la caché de iconos son patrones conceptuales útiles, sin copiar su implementación. [AppCatalog](https://github.com/wpfyorg/car-launcher/blob/ed4fbe0886af6222d8b596818945f27260b44f4b/app/src/main/java/org/wpfy/carlauncher/launcher/AppCatalog.kt), [AppLauncher](https://github.com/wpfyorg/car-launcher/blob/ed4fbe0886af6222d8b596818945f27260b44f4b/app/src/main/java/org/wpfy/carlauncher/launcher/AppLauncher.kt).

## Recomendación

Conservar Drive Home Java/Views, su inventario e integración explícita con Jancar. Aplicar el patrón de recursos ligados al ciclo de vida, preferencias persistentes y recuperación explícita. No incorporar Compose, servicios permanentes, MirrorLink ni APIs de otra MCU para resolver un fallo de GPS.

Fuentes de API: [Gradle Bricks](https://github.com/dimskiy/BricksOpenLauncher/blob/f66e039bae8b85c2534f83b593490c1633234f86/app/build.gradle), [Gradle Audi](https://github.com/komkovla/openlauncher-audi/blob/3e7ebe2458725d57f488b4cb937bd0f2262903e4/app/build.gradle.kts), [Gradle Car Launcher](https://github.com/wpfyorg/car-launcher/blob/ed4fbe0886af6222d8b596818945f27260b44f4b/app/build.gradle.kts).
