# Infraestructura compartida de Drive Home

Contrato único: [AGENTS](../AGENTS.md). Catálogo: [infra/driver.json](../infra/driver.json).
Las cuatro Skills están en .agents/skills; no se copian a directorios personales
ni a una carpeta por agente. Esta infraestructura vive en la misma rama documental
y no incorpora IA, dependencias ni cambios a Android.

## Uso y activación en ambas PCs

Abrir este checkout en el agente. Desde su raíz, con Node existente:

```powershell
rtk proxy node scripts/driver.mjs doctor
rtk proxy node scripts/driver.mjs status
rtk proxy node scripts/driver.mjs check
rtk proxy node --test scripts/driver.test.mjs
```

Para leer otro worktree sin modificarlo: añadir --repo RUTA al comando status.
Si RTK no está disponible en la segunda PC, ejecutar Node directamente; el helper
no instala componentes. DRIVER_TOOLCHAIN permite indicar su toolchain existente.
La detección de C:/APK aUTO RADIO es solo un fallback de la PC principal.

`node scripts/driver.mjs setup` crea .driver/local.json ignorado, con rutas de
esa PC. No sobrescribe un archivo existente ni cambia configuración global.
`doctor` consulta únicamente ubicaciones conocidas y versiones; no enumera
el disco, lee dispositivos, imprime secretos ni verifica físicamente la radio.

Invocar $driver-continuity, $driver-development, $driver-testing o $driver-github
en Codex; en Copilot usar la selección de Skills del cliente. Las descripciones
permiten selección automática. Codex/IDE/escritorio pueden necesitar recargar
o iniciar un chat desde este checkout; una sesión ya abierta no prueba descubrimiento.
No se añadieron enlaces globales ni se alteraron los worktrees Code29/Visual Lab.

Comprobar el descubrimiento con `node scripts/driver.mjs discover-codex` (solo
metadatos locales, cero peticiones a modelos) y `copilot skill list --json`.
En Copilot: `copilot skill disable NOMBRE` / `copilot skill enable NOMBRE` cambian
la preferencia del cliente; no ejecutarlos para otros proyectos por rutina.
En Codex usar el selector/configuración de Skills del cliente para habilitar o
deshabilitar una ruta. No renombrar/copiar SKILL.md para mantener varios contratos.

## Herramientas: decisión y beneficio

| Herramienta | Decisión en esta fase |
|---|---|
| RTK0.44.2, Git2.56, Node26 | Reutilizados. Proxy conserva salidas de máquina; compresión para lectura humana |
| Codex CLI0.175.0 / extensión26.51123; Copilot CLI1.0.105 | Ubicación nativa .agents/skills; adaptación común, sin duplicar Skills |
| GitHub | Conector existente verificado contra este repositorio y Git autenticado existente; no segundo servidor/OAuth |
| JDK17, Gradle8.4, SDK34, JADX1.5.7, emulador | Se conservan las rutas de CONTINUIDAD.md; no se reinstalan ni se ejecutan dispositivos |
| MCP node_repl, craft-anything, headroom | Ya configurados globalmente; no se copian credenciales ni se modifican. Configurado no equivale a probado en cada chat |
| Serena | Evaluado, no instalado y no arrancado. Perfil opcional de lectura listo; beneficio real de navegación aún sin medir |
| Context7 | Diferido: primero documentación oficial de la API/versión; añadir solo si resuelve una consulta repetida |
| ADB MCP / JADX MCP | Diferidos: ADB/JADX ya existen. Revisar necesidad, licencia y superficie antes de añadir otro adaptador |

RTK registraba globalmente 1.865 comandos y 32,3K tokens estimados ahorrados
(2,1%); no es una medición exclusiva de Drive Home. Muestra local sobre 5c4e009:

| Consulta | Bytes originales → RTK | Reducción |
|---|---|---|
| status Git | 191 → 190 | 0,52% |
| log Git, 12 commits | 771 → 771 | 0% |
| búsqueda de declaraciones Java | 167.572 → 24.453 | 85,41% |
| Total de la muestra | 168.534 → 25.414 | 84,92% |

Repetir solo esa muestra con `node scripts/driver.mjs measure-rtk` cuando cambie
el flujo. Los bytes no son créditos/tokens facturados. La búsqueda comprimida
redujo 615 líneas a 206: puede omitir detalle; usar proxy para revisión precisa.
No se atribuye ahorro medido a Skills, Serena o MCP sin una tarea comparable.

## Serena bajo demanda

Revisión de código/configuración: commit 09b14b9bdb688bb911d7084b729283fe38de913c
de oraios/serena, herramienta externa GPL-3.0-or-later; nada se incorpora al APK.
La PC principal ya tiene JDTLS de redhat.java1.59.0, Lombok1.18.49 y JRE25.
El modo JDTLS existente requiere JDK21+ para el servidor; no cambia JDK17 del build.
Se evita el modo que descarga VSIX/JRE/Gradle. En la segunda PC hay que comprobar
estos requisitos; no asumir rutas ni disponibilidad.

Si una tarea de métodos/referencias justifica probar Serena, verificar primero
su instalación/revisión existente. No hay instalador automático. Configurar en
.driver/local.json serena.command con su ejecutable local, además de jdtls,
lombok y javaHome. El launcher valida los requisitos y genera .serena/project.yml
local: Java, lectura, sin importar Gradle/Maven ni compilar automáticamente,
con heap máximo768m. Esto limita resolución de tipos/dependencias Android;
no equivale a demostrar precisión semántica ni sustitución de Lint.

Generar solo el perfil del cliente necesario:

```powershell
rtk proxy node scripts/driver.mjs mcp-config --agent codex
rtk proxy node scripts/driver.mjs mcp-config --agent copilot
rtk proxy node scripts/driver.mjs mcp-config --agent vscode
```

Codex recibe .codex/config.toml ignorado, con driver_serena desactivado y tres
consultas permitidas. Activarlo localmente solo después de la prueba de arranque;
desactivarlo con enabled=false. Copilot recibe .driver/copilot-mcp.json para
`copilot --additional-mcp-config @.driver/copilot-mcp.json`; sin ese argumento no
se añade nada. VS Code recibe .driver/vscode-mcp.json para revisión/importación
manual; no reemplaza .vscode/mcp.json existente. Detener el servidor en el cliente
al acabar. Los perfiles no añaden GitHub ni permisos universales.

El launcher falla claramente si Serena no existe, sin uvx, descargas ni cambios
globales. Un project.yml previo diferente se conserva y exige revisión manual.

## Skills oficiales Android y futuras ampliaciones

Se revisaron los entrypoints oficiales de android/skills, sin instalarlos:
- anr-audit-and-fix: candidato para análisis Java/Views de bloqueos, bajo tarea
  concreta y revisión de sus referencias; no requiere migrar la aplicación.
- android-intent-security: exige AndroidX Core1.9+ para IntentSanitizer; no adoptar
  automáticamente dependencias nuevas en este launcher.
- android-permissions-security: incluye KTX y condiciones de API31/34; no sirve
  como contrato completo de Java/API27.
- testing-setup: reconoce Views/JUnit4/Robolectric, pero también propone Hilt y
  AGP moderno. Se conserva la infraestructura de pruebas existente.

No se instala el catálogo completo ni se usa Compose/AGP9 como recomendación
implícita. Visual, Jancar, releases y herramientas se añadirán como procedimientos
o Skills solo ante tareas reales, usando el mismo catálogo y AGENTS.

## Automatización y fuentes

El workflow driver-infra ejecuta solo check y los tests Node; no instala Android,
no genera APK y no usa secretos. El workflow Android previo permanece intacto.
`test-report --reports RUTA` resume XML JUnit existentes sin ejecutar pruebas.
No hay recordatorios ni tareas programadas: no se solicitó una periodicidad.

Fuentes de compatibilidad: [Codex Skills](https://learn.chatgpt.com/docs/build-skills),
[Copilot Skills](https://docs.github.com/en/copilot/concepts/customizations/agent-skills),
[Serena Java](https://oraios.github.io/serena/02-usage/050_configuration.html#java-eclipse-jdt-ls),
[catálogo Android oficial](https://developer.android.com/tools/agents/android-skills/browse).

Validación local de esta entrega: cuatro Skills válidas y descubiertas/habilitadas
en Codex CLI0.175.0 y Copilot CLI1.0.105; ocho tests Node aprobados. Codex reconoce
el perfil driver_serena desactivado, sin iniciar el servidor. Perfiles Copilot/VS Code
renderizados y excluidos de Git; descubrimiento de escritorio/otras extensiones y
segunda PC todavía no comprobado. No se ejecutaron pruebas Android ni ADB.
