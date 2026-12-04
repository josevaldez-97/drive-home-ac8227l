# Historial de Drive Home

## Jancar Functional Lab v0.2.0 - 2026-12-04

Solo rama experimental del laboratorio. Diagnostico IMedia de lectura con activacion explicita, callbacks, timeout y exportacion saneada; silencio/restauracion STREAM_MUSIC. 64 ejecuciones correctas y lint sin incidencias. Entrega USB para validacion futura, sin ADB ni instalacion. [Detalles](lab/docs/V02_IMPLEMENTATION.md). Sin cambios a v3.6/v3.7/main.

## Laboratorio Jancar independiente ? 2026-12-04

[Proyecto separado](lab/README.md), dos skins propias, variantes aisladas y cat?logo saneado. Build/lint correctos;43 pruebas sin fallos. Sin ADB/instalaci?n ni cambios a v3.6 o integraci?n v3.7.

## Investigación Jancar con Craft Anything — 2026-12-04

Continuación estática sobre los cinco APK originales con hashes verificados. Instalación local de Craft Anything 0.6.1 y MCP para Codex; contraste DEX/JADX sobre métodos específicos. Nuevas precisiones de unidades, presintonías, volumen, silencio y brillo en [el informe](docs/research/jancar/CRAFT_ANYTHING_2026-12-04.md). Documentación únicamente; sin cambios a v3.6, compilación ni operaciones sobre la radio.

## Consolidación documental — 2026-11-24

Sin versión nueva, sin cambios funcionales, sin ADB ni push. Fuentes,71 informes, conocimiento de radio, historial y exclusiones consolidados.

## 1.0.0 — versionCode 2

CarPlay/Dashboard y primera base de accesos OEM.

Evidencia: [DRIVEHOME_VALIDACION_V1.md](docs/historico/DRIVEHOME_VALIDACION_V1.md).

## 1.1.0 — versionCode 3

Integración de componentes OEM y validación de navegación.

Evidencia: [DRIVEHOME_VALIDACION_V1_1.md](docs/historico/DRIVEHOME_V1_1/DRIVEHOME_VALIDACION_V1_1.md).

## 2.0.0 — versionCode 4

Seis diseños A–F, cajones y prueba física; incidencia de apertura inesperada de Música.

Evidencia: [PRUEBA_REAL_DRIVEHOME_V2_0.md](docs/historico/DRIVEHOME_V2_0_REAL/PRUEBA_REAL_DRIVEHOME_V2_0.md).

## 2.0.1 — versionCode 5

Corrección de navegación y callbacks; regresiones táctiles y validación real.

Evidencia: [DIAGNOSTICO_NAVEGACION_V2_0_1.md](docs/historico/DRIVEHOME_V2_0_1_NAVEGACION/DIAGNOSTICO_NAVEGACION_V2_0_1.md).

## 2.1.0 — versionCode 6

Prototipo de integración multimedia y acceso opcional a sesiones; resultados físicos parciales.

Evidencia: [LEEME_V2_1.md](docs/historico/DRIVEHOME_V2_1_INTEGRACION_JANCAR/LEEME_V2_1.md).

## 2.2.0 — versionCode 7

Sin paneles multimedia decorativos; personalización Guardar/Cancelar, C30 y accesos simples.

Evidencia: [DRIVEHOME_VALIDACION_V2_2.md](docs/historico/DRIVEHOME_V2_2_IMPLEMENTACION/DRIVEHOME_VALIDACION_V2_2.md).

## 2.2.1 — versionCode 8

Correcciones y persistencia del GPS; instalación confirmada sin pruebas funcionales automáticas.

Evidencia: [RESULTADO_INSTALACION.md](docs/historico/DRIVEHOME_V2_2_1_INSTALACION/RESULTADO_INSTALACION.md).

## 3.0.0-experimental — versionCode 9

Candidato HOME y núcleo nativo; misma app, firma y datos; selección HOME entonces pendiente.

Evidencia: [RESULTADO_INSTALACION.md](docs/historico/DRIVEHOME_V3_0_INSTALACION/RESULTADO_INSTALACION.md).

## 3.1.0-experimental — versionCode 10

Cajón nativo reciclable, catálogo único, búsqueda, favoritos y 50 pruebas API 27; estable según usuario.

Evidencia: [INFORME_CAMBIOS_V3_1.md](docs/historico/DRIVEHOME_V3_1_NATIVE/INFORME_CAMBIOS_V3_1.md).

## 3.2.0-experimental — versionCode 11

Diagnóstico OEM de solo lectura, Bluetooth limitado y sesiones opcionales; 75 pruebas históricas.

Evidencia: [INFORME_DRIVEHOME_V3_2.md](docs/historico/DRIVEHOME_V3_2_INTEGRACION/INFORME_DRIVEHOME_V3_2.md).

Las versiones 1.x/2.x no tienen commits Git locales encontrados; no se crean tags retrospectivos a partir de APK o nombres de carpetas. Las fechas y el alcance completos permanecen en los informes históricos.
