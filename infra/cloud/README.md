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

En DriveHome-Cloud, guarda el script de instalación y las instrucciones de inicio
del borrador, y publica el entorno. El repositorio puede conservar `main` como
checkout inicial. El script de configuración usa `infra/cloud/bootstrap.sh` y
extrae el instalador y el Wrapper de `f179991` a una carpeta temporal. Conserva
la rama y el árbol de trabajo. Selecciona con Git la rama o base indicada en
cada tarea siguiendo `infra/cloud/start.md`.

Si ya tienes la rama de infraestructura, puedes ejecutar `bash infra/cloud/bootstrap.sh`
desde la raíz. Herramientas y cachés quedan fuera del
checkout en `/workspace/drivehome-cloud-tools`; se reutiliza JAVA_HOME si es JDK17.
Después: `source /workspace/drivehome-cloud-tools/env.sh`.
Se reutiliza el Wrapper 8.4 existente y su SHA256, Android SDK34 y Build Tools34.0.0.
No se instala Android Studio, emulador, NDK ni imágenes de sistema. Java puro no
requiere compilador ARMv7: min/target27 se mantienen; ARMv7 físico no se valida aquí.
El script detecta JDK17 en JAVA_HOME, PATH y rutas habituales antes de descargar
Temurin 17.0.17+10 desde su release oficial GitHub y verificar SHA256; SDK usa el inventario
oficial y su checksum. Conserva TLS y no contiene credenciales.

No se necesita api.adoptium.net. Dominios utilizados: los hosts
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

Resultado 12/12/2026: JDK17.0.17, Wrapper Gradle8.4, SDK34 y Build Tools34.0.0
instalados y comprobados. La reinstalación reutiliza JDK/SDK y cachés. El proxy y
el truststore de Cloud se configuran localmente para Gradle y procesos de pruebas;
ANDROID_USER_HOME queda en /workspace para evitar rutas de solo lectura.
assembleCi aprobado. El primer testCiUnitTest ejecutó 288 casos con 260 fallos
por DNS en el proceso Robolectric; corregida la propagación del proxy en un init
script local, sin cambios funcionales. Repetición completa: 288 pruebas, 285 aprobadas, 3 fallidas, ninguna omitida.
Dos fallos de aserción quedan fuera de este cambio de entorno: MediaIncidentTest
usa un componente sin sufijo .ci (líneas 41–42) y NativeSettingsMenuTest espera
un listener GPS y observa cero. No se cambian ni desactivan pruebas.
El tercer fallo, GpsRenderTest, requería crear build/local-captures antes de
resolver ../EVIDENCIAS; el instalador ya crea esa ruta. Se verifica solo ese caso.
La compilación final, recursos originales y firma de producción siguen en PC principal.

Verificación final: GpsRenderTest 1/1 aprobado tras crear la ruta. lintCi
completó sin errores; ver el informe para advertencias. No se repitió assembleCi
ni las pruebas Node/Python/GPS standalone ya aprobadas. Permanecen las dos
aserciones mencionadas; la suite completa no se declara aprobada.
