# Codex Cloud — entorno reproducible

Base de infraestructura: `docs/drivehome-continuity-20261210`, checkpoint `e1374c8`.
NEXT_TASK identifica `5c68cce` como base del incremento de infraestructura. Hay ramas
funcionales posteriores (por ejemplo Visual Code34 `67855ae`); no se integran aquí.
Code30 original de segunda PC sigue pendiente según los documentos de continuidad.
No elegir una base funcional por fecha: el propietario debe designarla por tarea.

## Preparación por miembro

Cada miembro usa su propia cuenta Business, conexión GitHub y tarea Cloud aislada.
Dar acceso al repositorio y autorizarlo en su conexión GitHub; no copiar tokens ni
credenciales de otro miembro. La lectura Git pública no demuestra permiso de push.
Comprobar lectura con `git ls-remote origin HEAD` y permisos para el PR propio.
La API GitHub consultada el 12/12/2026 indica `private=false`; no confiar en las
referencias históricas que describen este repositorio como privado.

Las herramientas Cloud disponibles no exponen miembros, controles de compartir ni
permisos de workspace Business. No se ha podido verificar compartir directamente
este entorno. El propietario debe comprobarlo en Settings → Codex Cloud → Environments
y en la administración Business. Este directorio es la alternativa reproducible:
publicar configuración, crear una instancia por tarea y evitar compartir un checkout
mutable entre miembros. No asumir que acceso al entorno concede acceso a GitHub.

Usar el checkout existente; no crear worktrees por rutina. Leer AGENTS, STATUS,
NEXT_TASK y PLANS; comprobar rama, HEAD e índice. Desde la base acordada, crear
`git switch -c <miembro>/<tarea>` con nombre único. No modificar main, hacer
force-push, fusionar automáticamente ni sobrescribir archivos de otros agentes.
Revisar cada PR antes de integrar. No incorporar ramas funcionales por esta guía.

## Instalación

Desde la raíz: `bash infra/cloud/install.sh`. Herramientas y cachés quedan fuera del
checkout en `/workspace/drivehome-cloud-tools`; se reutiliza JAVA_HOME si es JDK17.
Después: `source /workspace/drivehome-cloud-tools/env.sh`.
Se reutiliza el Wrapper 8.4 existente y su SHA256, Android SDK34 y Build Tools34.0.0.
No se instala Android Studio, emulador, NDK ni imágenes de sistema. Java puro no
requiere compilador ARMv7: min/target27 se mantienen; ARMv7 físico no se valida aquí.
El script descarga JDK17 desde Adoptium y verifica SHA256; SDK usa el inventario
oficial y su checksum. Conserva TLS y no contiene credenciales.

Dominios necesarios además de los presets existentes: api.adoptium.net y los hosts
de artefactos GitHub; SDK usa dl.google.com, Maven usa dl.google.com y
repo.maven.apache.org; Wrapper usa services.gradle.org y sus redirecciones GitHub.
No ampliar acceso a todos los dominios.

## Validación

Con entorno cargado: `bash gradlew --version` y
`bash gradlew assembleCi testCiUnitTest lintCi --no-daemon --max-workers=2 --console=plain`.
CI existente usa `.ci`, sin firma y con imágenes sintéticas en build/ mediante
`ci/fixtures.gradle`. No restaura recursos originales y no representa aprobación
visual. No instalar ni publicar el APK CI. No solicitar la clave histórica.
Reportes: app/build/test-results/testCiUnitTest y app/build/reports.
No ejecutar assembleDebug ni scripts Windows que exigen la clave original.

Comprobaciones parciales: `node --test scripts/driver.test.mjs` y
`python3 scripts/driver-adb.test.py` (pruebas simuladas, sin ejecutar ADB).
Las nueve comprobaciones GPS anteriores no se repiten salvo cambios relevantes.

Resultado 12/12/2026: 10 pruebas Node y 3 Python aprobadas. Sintaxis Bash aprobada.
Instalación intentada y detenida por HTTP403 en api.adoptium.net; JDK17/SDK34,
Wrapper ejecutado, pruebas Android y lint quedan SIN VALIDAR. Revisar y guardar
los dominios del borrador, publicar y reintentar instalación. La compilación final,
recursos originales y firma de producción permanecen en la PC principal.
