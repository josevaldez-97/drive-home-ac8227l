# Continuidad común entre computadoras

Referencia documental: 10/12/2026. No contiene claves ni recursos privados.
Las reglas y el estado viven en AGENTS, STATUS y NEXT_TASK; no se duplican aquí.

## Traspaso entre computadoras

1. Leer el checkpoint publicado y comprobar rama, HEAD, índice, cambios locales,
   archivos sin seguimiento e ignorados del checkout original. No usar reset,
   clean, stash automático ni un checkout ajeno para ocultar cambios.
2. Para Code30, trabajar desde la fuente original de la segunda PC. Registrar
   base, autor de la entrega, fecha/zona horaria y estado real de compilación,
   pruebas, selector de fecha y pendientes. Un versionCode no prueba procedencia.
3. Conservar commits y también cambios sin commit y archivos locales pertinentes.
   Un bundle solo preserva objetos/refs Git, no el trabajo sin registrar.
   Mantener cualquier bundle completo o material privado fuera de GitHub.
4. Transferir por medio privado los originales necesarios con rutas relativas
   y SHA-256. Verificar copia antes de usarla; firma y recursos van separados
   del código. No copiar local.properties o rutas de una PC como si fueran portables.
5. En destino, usar un checkout independiente, comparar con la base documentada
   y preservar los cambios actuales de integral, virtual-lab, v37 y Visual Lab.
   No integrar Code31 como efecto del traslado.
6. Registrar resultado y siguiente acción en STATUS/NEXT_TASK. No crear un
   segundo plan en instrucciones personales ni volver a cargar todo el historial.

En la segunda PC aún no se verificaron rutas/toolchain de Code30. Comprobar las
existentes allí, sin asumir las rutas de la PC principal ni instalar duplicados.

## Herramientas y rutas de la PC principal

Rutas observadas en la auditoría existente; comprobar disponibilidad al cambiar
de máquina, sin repetir el inventario general. Variables siguientes son locales
de PowerShell, no configuración que deba publicarse con datos personales.

| Componente | Ruta/base real |
|---|---|
| Toolchain de compilación | C:/APK aUTO RADIO/2026-10-22/codex-conexi-n-adb-autoradio-android/work/drivehome_toolchain |
| JDK17 | Toolchain: jdk/jdk-17.0.17+10/bin/java.exe |
| Gradle8.4 | Toolchain: gradle/gradle-8.4/bin/gradle.bat |
| SDK34/Build Tools34 | Toolchain: sdk/platforms/android-34 y sdk/build-tools/34.0.0 |
| Cachés offline | Toolchain: gradle-cache y robolectric-user; no borrar por rutina |
| Firma histórica | Toolchain: android-user/debug.keystore; archivo privado |
| RTK0.44.2 | $env:USERPROFILE/.local/bin/rtk.exe |
| Git / Node | C:/Program Files/Git/cmd/git.exe / C:/Program Files/nodejs/node.exe |
| JADX1.5.7 / Craft Anything0.6.1 | C:/APK aUTO RADIO/tools/jadx-1.5.7 y tools/craft-anything-0.6.1 |
| Runtime compartido | $env:APPDATA/apkstart/runtime: emulator37.4.1 y platform-tools37.0.3 |
| AVD/imágenes Drive Home | C:/APK aUTO RADIO/drivehome-integral/.virtual-lab/private/virtual-lab: avd y sdk/system-images/android-27/default/x86 |
| Perfil ApkStart | Runtime: avd/apkstart.avd e imagen API34 google_apis_playstore/x86_64 |
| Git común protegido | C:/APK aUTO RADIO/2026-10-27/codex-guardar-proyecto-drive-home-en/outputs/drive-home-ac8227l/.git |
| Worktree documental | $env:USERPROFILE/.codex/worktrees/continuidad-20261210/drive-home-ac8227l |

El laboratorio virtual usa runtime.json para compartir el binario de ApkStart;
conserva imagen API27 x86 y AVD propios. La copia emulator37.3.10 del SDK local
y el SDK de compilación son distintos: no eliminar por similitud de nombres.
Las extensiones Java de VS Code/JDK25 no sustituyen automáticamente JDK17.

## Comandos y scripts: clasificación

| Elemento | Uso vigente o límite |
|---|---|
| rtk git status --short --branch; rtk git rev-parse HEAD | Lectura inicial del checkout de la tarea |
| rtk git ls-remote --heads origin NOMBRE_RAMA | Comprobar publicación remota sin cambiar un worktree |
| rtk git diff --check; rtk git diff --stat | Revisar cambios acotados antes de publicar |
| scripts/build-local.ps1 -Toolchain RUTA -Offline | Vigente para compilación funcional autorizada; escribe configuración y genera APK |
| scripts/generate-layout-previews.ps1 | Herramienta específica de A–N y capturas previas; no impone conservar 14 diseños ni ejecutar ahora |
| scripts/Exportar-V36-Desde-Otra-PC.ps1 | Histórico: exige rama/commits v3.6; NO recupera Code30 y no debe renombrarse para simularlo |
| scripts/visual-lab-*.ps1 | Están en la rama Visual Lab publicada; usar su documentación fijada a 32768e0, no instalarlos ni ejecutarlos por rutina |
| Once entradas locales virtual-lab, incluido Open-DriveHome.cmd | Sin publicar en el checkout del laboratorio; preservarlas. lab-prepare escribe AVD/configuración y puede extraer descargas |
| Comandos v3.x de ADB, instalación, Land/AppLand y HOME | Antecedentes de sus entregas, no instrucciones vigentes de recuperación |
| which rtk en ejemplos Unix | En PowerShell usar rtk proxy powershell -NoProfile -Command 'Get-Command rtk' |
| ./gradlew sin entorno, clave explícita ni recursos | No es un procedimiento portátil validado para la segunda PC |
| Rutas APK bajo app/build/outputs y temporales de pruebas | Regenerables; no usarlas como único respaldo ni asumir que sobreviven a la limpieza |
| craft-windows.zip, runtime/_tmp/platform-tools.zip y snapshot default_boot/ram.img de API27 | Eliminados en los lotes autorizados; no referencias operativas ni dependencias de arranque |

La limpieza terminó: 705 archivos y 2,35 GiB netos. Su auditoría/recibo se conservan
solo localmente en C:/APK aUTO RADIO/AUDITORIA_LIMPIEZA_2026-12-10; no copiarlos
a GitHub ni repetir el inventario. Las entregas verificadas conservadas, no los
outputs eliminados, son las referencias de recuperación.

## Instrucciones de agentes

AGENTS.md es común. .github/copilot-instructions.md remite a las mismas reglas.
La instrucción personal de Codex en la PC principal importa
$env:USERPROFILE/.codex/RTK.md mediante su AGENTS.md global: se conserva local,
sin publicar el perfil ni cambiar reglas de otros proyectos. No se encontraron
otras instrucciones de agentes versionadas en la base Code29 examinada.
Un cliente distinto debe recibir AGENTS y el checkpoint; no se presume que lea
archivos personales de otra máquina o que disponga de los mismos MCP/Skills.

## Historia y procedencia

CHANGELOG y docs/historico, docs/v37, docs/v40, docs/continuity-v35 conservan las
evidencias existentes. No se eliminaron ni trasladaron. Los documentos raíz
anteriores se consultan en la revisión publicada e inmutable de Code29:

- [AGENTS anterior](https://github.com/josevaldez-97/drive-home-ac8227l/blob/3ea45c41b7e74f2ff3179d55ef2838d3ad01cd7d/AGENTS.md).
- [README anterior](https://github.com/josevaldez-97/drive-home-ac8227l/blob/3ea45c41b7e74f2ff3179d55ef2838d3ad01cd7d/README.md).
- [STATUS anterior](https://github.com/josevaldez-97/drive-home-ac8227l/blob/3ea45c41b7e74f2ff3179d55ef2838d3ad01cd7d/STATUS.md).
- [NEXT_TASK anterior](https://github.com/josevaldez-97/drive-home-ac8227l/blob/3ea45c41b7e74f2ff3179d55ef2838d3ad01cd7d/NEXT_TASK.md).
- [PLANS anterior](https://github.com/josevaldez-97/drive-home-ac8227l/blob/3ea45c41b7e74f2ff3179d55ef2838d3ad01cd7d/PLANS.md).

La verificación visual y los anclajes preparados se consultan en
[Visual Lab 32768e0](https://github.com/josevaldez-97/drive-home-ac8227l/tree/32768e00aa1df0546e0e3c4e093bb5ac702081b1/docs/visual-lab).
Esta documentación no incorpora esos cambios de código ni reconstruye Code30.

Las Skills y los perfiles reutilizables se mantienen en
[INFRAESTRUCTURA.md](INFRAESTRUCTURA.md); no duplicar instalaciones/configuración
al preparar la segunda PC.
