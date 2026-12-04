# Cierre v4.0 — actualización bloqueada

Se continúa desde `c3de4de`, en la misma rama experimental. La entrega anterior
y su APK de código18 permanecen intactos. El cierre usa código19,
`4.0.0-experimental-local.2`, paquete y firma históricos.

## Resultado de búsqueda de v3.6

Se consultaron las ramas tras `git fetch origin`, los objetos locales, nueve
bundles de Drive Home de C:, la copia de D: y sus tres repositorios históricos,
los repositorios independientes v3.1/v3.2 de C:, carpetas de usuario/Descargas,
adjuntos de Codex, E: y un bundle adicional del traslado de usuario.
Los bundles se abrieron en un repositorio bare aislado, sin importar sus ramas
al proyecto ni publicar sus historiales privados. El bundle de D: es idéntico
al respaldo v3.2 ya examinado. No se modificaron unidades externas.

No aparecen los commits `d5fd630`, `7f9c6e4`, `096e797`, `72c3e6b`,
`a782c02`, `d0988b7`, ni la rama remota `experimental/drivehome-v3.6-reconciled`.
La rama local `experimental/drivehome-v3.6-refinement` (`fc0605d`) es la copia
divergente conocida, no prueba de la base auténtica instalada.

**NO-ACTUALIZAR se mantiene.** No se inventó una migración desde formatos de
v3.6 que todavía no pueden examinarse. No se sustituyó esta comprobación por
el número de pruebas de v4.0. SQLite y claves de preferencias existentes en
v4.0 no cambian de esquema en este cierre.

## Archivos necesarios desde la computadora que conserva v3.6

1. `drivehome-v36-reconciled.bundle`, con historia y rama auténticas, incluyendo
   los seis commits de referencia o evidencia verificable de su procedencia.
2. `RECONCILED_HEAD.txt` y `COMMITS.txt`, con hashes completos y estado limpio;
   conservar aparte cualquier cambio sin registrar antes de preparar el bundle.
3. `recursos-privados/` con rutas relativas originales y `recursos-privados.csv`
   con SHA-256; incluir recursos ignorados de res/assets/test que falten aquí.
4. Resultados de las 167 pruebas, lint y documentación de continuidad. El código
   de preferencias, exportaciones, SQLite/migraciones debe estar en el bundle;
   aportar muestras de prueba anonimizadas de los formatos si existen.
5. APK v3.6 canónica de referencia y su SHA-256, para contrastar paquete,
   código16 y certificado; no sustituye al código fuente ni se reconstruye desde ella.

El exportador privado ya disponible es
`C:\APK aUTO RADIO\SINCRONIZACION_DRIVE_HOME_2026-12-04\Exportar-V36-Desde-Otra-PC.ps1`.
Se incluye una copia en la nueva entrega. Se ejecuta en la otra PC con
`-Repository <repositorio auténtico> -OutputDirectory <carpeta nueva>` y
`-CanonicalApk <APK canónica>` si está disponible. No requiere operar la radio.
Transferir su salida por vía privada; no subir bundle, datos ni recursos privados.
La clave histórica ya está disponible aquí y no necesita publicarse ni duplicarse.

El mismo exportador está versionado en `scripts/Exportar-V36-Desde-Otra-PC.ps1`.

## Correcciones disponibles completadas

- GPS: reintento de inicio con espera30s y crecimiento hasta5min, cancelable al
  pausar/desactivar. Se descartan callbacks con proveedor desactivado o permiso
  revocado. Volver a HOME vuelve a comprobar la opción y el permiso.
- Servicio: recuperación `START_STICKY` de Android solo con consentimiento
  persistente, opción GPS y permiso vigentes. Detener elimina el seguimiento
  inmediatamente y evita reinicio. Fallar el arranque no deja un consentimiento
  nuevo guardado ni provoca un cierre de HOME. Sin receptor de arranque ni
  reconstrucción de distancias durante pérdidas de proceso/señal.
- Selectores: los editores cierran sus ventanas hijas; cambiar la distribución
  de Video Center conserva el mismo diálogo, que también se cierra al pausar
  A–N. Se vuelve a verificar estacionamiento al abrir la aplicación seleccionada.
- Multimedia: una sesión seleccionada que desaparece deja de bloquear la única
  fuente compatible restante. No se envía reproducción automáticamente y siguen
  rechazándose comandos para el token anterior. USB/BT/FM sin sesión accesible
  siguen abriendo sus apps públicas originales; Binder permanece en cuarentena.
- Dibujo: Path reutilizado. Cajón: se conserva el único despacho táctil del
  framework hacia performClick, sin duplicar lanzamientos; advertencia revisada
  y anotación localizada, con pruebas de navegación mantenidas.

Los resultados definitivos y el commit fuente exacto del APK constan en
`cierre/VERIFICACION.json`. La operación de USB/BT/FM en el hardware y la
persistencia OEM del servicio quedan pendientes de prueba física autorizada.
