# Drive Home Extended

Launcher automotriz nativo para AC8227L/8227L_demo: Java y Android Views,
Android 8.1/API27, ARMv7 y pantalla 1024×600. Conserva Jancar y la firma histórica.

## Continuidad

| Documento | Función |
|---|---|
| [AGENTS](AGENTS.md) | Reglas permanentes comunes a los agentes |
| [STATUS](STATUS.md) | Checkpoints y hechos vigentes |
| [NEXT_TASK](NEXT_TASK.md) | Próxima tarea y condiciones de cierre |
| [PLANS](PLANS.md) | Secuencia funcional, visual e infraestructura |
| [Continuidad entre PCs](docs/CONTINUIDAD.md) | Herramientas, rutas y comandos revisados |
| [CHANGELOG](CHANGELOG.md) e [índice técnico](docs/INDICE.md) | Historia y evidencias |

Code28 es la referencia física informada por el propietario; Code29 está publicado
en `3ea45c4`. Visual Lab terminó y está publicado en `32768e0`.
Code30 debe recuperarse desde la segunda PC: no reconstruirlo.
Code31 será una integración futura, todavía no realizada.

Esta rama reorganiza documentación sobre Code29. No integra el código de Visual Lab,
Code30 o Code31 y no representa una APK nueva ni una lectura de la radio instalada.

## Preparar un entorno

Consultar [compilación y firma](docs/COMPILACION.md) únicamente para una tarea
funcional autorizada. El checkout de fuentes versionadas no contiene los recursos
privados necesarios para una compilación Debug fiel ni la clave histórica.
El Wrapper Gradle existe; no equivale a tener herramientas y cachés preparadas.

Conservar [EXCLUSIONES.json](EXCLUSIONES.json), [licencias](docs/LICENCIAS_Y_RECURSOS.md)
y [atribuciones](THIRD_PARTY_NOTICES.md). No subir recursos, claves, APK OEM o bundles
privados. El estado instalado y Land/AppLand deben comprobarse para cada operación.

Infraestructura común: [Skills, herramientas y activación](docs/INFRAESTRUCTURA.md).
