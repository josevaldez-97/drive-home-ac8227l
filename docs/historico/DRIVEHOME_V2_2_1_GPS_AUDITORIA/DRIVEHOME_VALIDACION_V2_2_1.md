> Informe histórico saneado. Su estado corresponde a su fecha; consultar ESTADO_ACTUAL.md para la situación vigente. Algunos enlaces a binarios/evidencias originales son referencias al archivo local privado y no se distribuyen.

# Drive Home v2.2.1 — GPS automático y auditoría local

Fecha: 26/10/2026. Entrega para revisión; sin instalación y sin ejecutar ADB. Autoradio no disponible.

## Resultado

APK de desarrollo compilado y firmado, paquete `com.ac8227l.drivehome`, versión2.2.1/code8. Pruebas locales API27: **28 aprobadas, cero fallos**. Lint: cero errores y 63 advertencias. Hay30 renders nativos1024×600 y una imagen de prueba numérica GPS identificada expresamente como fixture, no lectura real.

La corrección elimina las desactivaciones GPS al cambiar de diseño, abrir Ajustes o cajón. La preferencia ahora se guarda. Una sola suscripción acompaña la Activity en primer plano, se detiene al salir y se reanuda al volver. Inicio automático condicionado a permiso previo y proveedor habilitado. No se solicitan permisos automáticamente ni se activa el proveedor global.

## Causa y archivos modificados

- `NativeDriveActivity.java`: carga la preferencia GPS; deja de apagarla durante navegación interna; conserva el control manual y los callbacks de ciclo de vida.
- `ConfigStore.java`: booleano privado `gps_auto_enabled_v221`, independiente del JSON de apariencia y accesos. Predeterminado activado cuando aún no existe; desactivación explícita persiste. Ante fallo de commit se intenta restaurar el valor previo y no se anuncia guardado exitoso.
- `GpsSpeed.java`: reanudación idempotente, observación temporal de cambios del proveedor, solicitud de permiso separada del inicio automático, eliminación al pausar y descarte de callbacks tardíos. Lecturas inválidas/caducadas muestran «Sin señal GPS».
- `app/build.gradle`: versión2.2.1/code8 y ruta de evidencias exclusiva. Sin dependencias nuevas.
- `GpsLifecycleTest.java`: ocho pruebas adicionales de comportamiento y regresión.

`CAMBIOS_FUENTE.patch` y el ZIP de fuentes/pruebas permiten revisar todos esos cambios. SpeedValue, GpsDialView, OemIntegration, manifest, recursos y fondos no cambian. 63 archivos de producción conservan exactamente sus bytes, ver `EVIDENCIAS/ARCHIVOS_INTACTOS_SHA256.json`. La fórmula y filtros de velocidad ya probados no se reescribieron.

## Pruebas ejecutadas

La primera ejecución completa aprobó28 pruebas; Lint detectó después que la comprobación de permiso estaba encapsulada y no reconoció la protección. Se hizo explícita y se añadió manejo específico de SecurityException. Tras ese ajuste se recompiló y se repitieron las ocho pruebas GPS afectadas, además de Lint. Las otras20 pruebas y los renders corresponden a la primera ejecución; no hubo cambios posteriores de interfaz ni enrutamiento. Las evidencias conservan ambos recorridos.

| Suite | Pruebas | Fallos |
|---|---:|---:|
| EnvironmentTest | 1 | 0 |
| GpsLifecycleTest | 8 | 0 |
| GpsRenderTest | 1 | 0 |
| OemIntegrationTest | 3 | 0 |
| PreferencesDiagnosticTest | 1 | 0 |
| SettingsV22Test | 6 | 0 |
| TouchNavigationTest | 5 | 0 |
| VisualAndBehaviorTest | 3 | 0 |

Las nuevas pruebas verifican:

1. Resume/request repetidos mantienen un listener; pause elimina la suscripción y rechaza una lectura tardía.
2. Sin permiso no hay petición automática ni suscripción.
3. Proveedor apagado no se activa; un cambio externo simulado permite recuperar la lectura.
4. Una ubicación sintética válida produce36km/h; al caducar o faltar velocidad se elimina el número y aparece «Sin señal GPS».
5. La preferencia desactivada sobrevive a guardar tema/fondo y a crear un nuevo ConfigStore.
6. A–F, Ajustes y cajón mantienen el mismo listener; cambios de preferencia de fondo no lo reemplazan.
7. Una Activity nueva respeta la elección persistida activada/desactivada.
8. Revocar permiso en el entorno simulado detiene lecturas y retira velocidad.

Las pruebas heredadas cubren rutas exclusivas de botones, gestos cruzados/cancelados, cajones paginados, iconos, Guardar/Cancelar, importación de imagen y render de seis diseños. La advertencia de decodificación incompleta del log proviene de la imagen inválida deliberada de la prueba de importación; se exige que no altere configuración. No demuestra un fallo del fondo válido.

Los30 PNG muestran HOME, Ajustes/Diseño, Fondo, Accesos y Aplicaciones de A–F. Se generan desde controles Android compilados bajo Robolectric/Canvas; no son pantallas físicas. Los tiempos y heap en RENDIMIENTO_LOCAL.json pertenecen a la JVM de la PC, no a los2GiB de la radio.

## APK y compatibilidad

| Comprobación | Resultado |
|---|---|
| minSdk / targetSdk |27 /27; compilaciónSDK34 |
| ABI | Sin bibliotecas nativas ni requisito ARM64; código Java/Dex utilizable en ARMv7 |
| Paquete | `com.ac8227l.drivehome` |
| Certificado SHA256 | `cbbb8d675628c975d3f775a897e4548761b6864b326f28f046e971c07c80d080` |
| Firma frente al respaldo2.2.0 | Coincide; actualización compatible a nivel de paquete/certificado |
| Permisos | Solo ACCESS_FINE_LOCATION, ya presente en2.2.0 |
| HOME / autoarranque / servicios | No añadidos |
| Tamaño | 2491160 bytes |
| APK SHA256 | `6e9fa628134743e98fafc3a63641f56b0e2400a6fc28edcb503717946dc7191f` |

La compatibilidad local no acredita ejecución en la AC8227L durante esta tarea. No se verificó actualmente el paquete instalado, su concesión de ubicación ni HOME93/46 porque el equipo está ausente. Se conserva copia2.2.0 y sus fuentes en RESPALDOS. No se incluye la clave de firma.

## Auditoría y arquitectura

Ver `COMPARATIVA_LAUNCHERS_NATIVOS.md`, `FUENTES_AUDITORIA.json` y `PLAN_MEJORA_NATIVA_Y_HOME.md`. Drive Home ya es nativo Java/Views/Canvas; no hay WebView para migrar. No se adoptó código externo ni se amplió el acceso a hardware. El botón HOME lo gestiona Android; cualquier particularidad del firmware sigue pendiente de prueba física.

## Qué queda pendiente

Adquisición satelital y reanudación reales, comportamiento al regresar desde Jancar, recepción sin señal, consumo ARMv7, conservación del proveedor y botón Inicio. No se puede garantizar la fluidez del hardware a partir de una JVM. v2.2.1 no se convierte en HOME ni valida recuperación ante una futura sustitución de HOME.

Para probar y revertir sin borrar datos, ver `RECUPERACION_Y_PRUEBA_PENDIENTE.md`. Android puede impedir un downgrade directo; no se propone desinstalar para forzarlo.

No se modificaron Jancar, Land/AppLand, firmware, MCU, CANBUS, aplicaciones originales, permisos del dispositivo ni configuración GPS global. No hubo conexión con la TVBox ni con ningún dispositivo ADB.
