# Reglas permanentes de Drive Home Extended

Aplican a Codex, Copilot, ChatGPT y otros agentes que trabajen en este repositorio.
Las instrucciones explícitas del propietario determinan el alcance de cada tarea.

## Empezar y mantener continuidad

- Leer [STATUS.md](STATUS.md) y [NEXT_TASK.md](NEXT_TASK.md). Consultar
  [PLANS.md](PLANS.md) y la evidencia del tema solo cuando sean necesarios.
- Reutilizar primero, adaptar después y desarrollar desde cero solo cuando sea necesario.
- No repetir trabajo terminado, inventarios ni investigaciones sin evidencia nueva.
- Separar desarrollo funcional, visual e infraestructura en ramas/worktrees independientes.
- Confirmar rama, HEAD, estado e índice antes de editar; preservar commits locales,
  archivos ignorados y sin seguimiento. No sobrescribir trabajo de otros agentes.
- No cambiar main, eliminar ramas/worktrees ni mover el Git común por rutina.
  No ejecutar reset, clean o prune como preparación de una tarea.
- Publicar únicamente en la rama y con el alcance autorizados, sin force-push.
  Una autorización documental no autoriza compilación, APK, instalación o integración.
- Al cerrar un incremento, actualizar el estado y la siguiente acción sin acumular
  checkpoints antiguos en los documentos operativos.

## Producto y contratos

- Launcher nativo para AC8227L/8227L_demo, ARMv7, Android 8.1/API27, 1024×600.
- Mantener Java, Android Views/XML/Canvas y SQLite; min/target API27.
  No introducir Compose, WebView como interfaz principal ni dependencias pesadas.
- Conservar paquete `com.ac8227l.drivehome`, firma histórica, preferencias,
  recursos privados originales y posibilidades de recuperación.
- No es obligatorio conservar las 14 carátulas activas. Respaldar diseños y
  preferencias antes de cualquier reducción autorizada; separar edición y HOME cotidiano.
- Preservar Jancar y la configuración vigente. Los valores Land/AppLand de
  informes anteriores no son una orden de restauración ni una lectura actual.
- Mantener un motor multimedia y un motor GPS compartido. Conservar comandos
  Jancar 17 alternar, 15 reproducir, 16 pausar, 18 anterior y 19 siguiente.
- No inventar estado, frecuencia, metadatos ni mediciones CAN/OBD2. Distinguir
  estimaciones, pruebas locales, emulador y validación física.

## Recursos, seguridad y herramientas

- Firma, credenciales, recursos de EXCLUSIONES.json, APK OEM y bundles privados
  permanecen fuera de GitHub. No usar git add -f para incorporarlos.
- Verificar licencia y seguridad al reutilizar código; mantener atribuciones en
  THIRD_PARTY_NOTICES.md. No sustituir la clave histórica por la global de Android.
- No tocar firmware, MCU, CANBUS, ACC o cámara; no root, flasheo ni cambios de HOME.
- ADB, instalaciones, permisos especiales y controles de la radio requieren
  autorización de la tarea. Usar serial explícito y verificar el dispositivo;
  pruebas físicas estacionado. Compilar no autoriza operar un dispositivo.
- Comprobar herramientas existentes antes de instalar. No instalar Android Studio,
  MCP o Skills por rutina. Preservar emulador, SDK, JDK, Gradle y cachés offline.
- Usar RTK cuando esté disponible, búsquedas puntuales y salidas resumidas.
  En PowerShell: `rtk proxy powershell -NoProfile -Command '...'`; para Git: `rtk git ...`.
- No ejecutar scripts históricos sin revisar sus efectos y correspondencia con
  el checkpoint. Las rutas reales y el traspaso entre PCs están en
  [docs/CONTINUIDAD.md](docs/CONTINUIDAD.md).

## Documentación

AGENTS contiene reglas; STATUS hechos vigentes; NEXT_TASK la siguiente tarea;
PLANS planificación; CHANGELOG y evidencias conservan historia.
Los prompts y checkpoints en docs/historico, docs/v* y commits anteriores son
antecedentes, no instrucciones operativas actuales. README es la entrada común.
Responder en español, informar límites y bloqueos y evitar documentos duplicados.

## Infraestructura compartida

Las Skills versionadas viven en .agents/skills y remiten a este contrato.
Usar scripts/driver.mjs y docs/INFRAESTRUCTURA.md para comprobaciones y perfiles
locales; no mantener otra infraestructura por herramienta o por computadora.
