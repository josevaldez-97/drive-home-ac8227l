Checkpoint code24 — 07/12/2026: componentes multimedia persistentes, glifos reutilizados y componentes visuales nativos compartidos. Fuente 085c38cc9903d33dca490bb938a46e973cdf91d5, rama experimental/consolidacion-funcional-20261206. Compilacion correcta; 281 pruebas aprobadas y lint0 errores/100 advertencias. APK candidata firmada historicamente en Escritorio/DriveHome_24_Experimental; code23 intacto. Validacion fisica pendiente; ninguna instalacion automatica. Leer docs/v40/componentes-nativos-code24/CONTINUIDAD.md y NEXT_TASK.md.

Checkpoint de desarrollo 07/12/2026: continuar en experimental/consolidacion-funcional-20261206. Leer NEXT_TASK.md, PLANS.md y docs/v40/consolidacion-funcional-2026-12-07/CONTINUIDAD.md. 273 pruebas aprobadas; lint0 errores/106 advertencias. No nueva APK; candidata limpia code23 intacta. Metadatos reales e intermitencia GPS pendientes de comprobacion fisica.

Checkpoint 2026-12-05: experimental/drivehome-v40-vehicle-gps-review, code23, fuente 47606c9ca6cf1719389bb0e31be8fbaf1af422e4. Mi vehículo con tarjetas/gráficos reales y reutilización de vistas entre muestras; GPS auditado y conservado, sin defecto verificable de interferencia ni confirmación física. 256 pruebas aprobadas, lint 0/106. Firma histórica y recursos intactos. NO-ACTUALIZAR hasta confirmar identidad/versión/APK instalado. Leer docs/v40/MI_VEHICULO_Y_AUDITORIA_GPS.md y vehicle-gps/VERIFICACION.json. No modificar main/OEM, no instalar automáticamente.

Checkpoint 2026-12-05: rama experimental/drivehome-v40-physical-polish; fuente 2c87a5f3b9044381ae05ce065c892a758f922d01; code22; 245 pruebas aprobadas, lint 0 errores/106 advertencias. Iconos unicos, ajustes A-N y dialogos; IMedia conservado. NO-ACTUALIZAR hasta confirmar version/identidad/procedencia instalada real. V3.6 historica pendiente por separado. Leer docs/v40/CORRECCIONES_FISICAS_V22.md y physical-polish/VERIFICACION.json. No reconstruir, no modificar main/firma/OEM ni instalar automaticamente.

> IMedia real experimental 05/12/2026: rama `experimental/drivehome-v40-jancar-imedia`, código21. Activación manual en **Ajustes → Multimedia**; conexión normal IMedia, estados y comandos verificados, alternativa Android conservada. **236 pruebas aprobadas**, lint **0 errores / 111 advertencias**. Firma y recursos históricos conservados. **NO-ACTUALIZAR** por reconciliación v3.6 pendiente; validación física todavía pendiente. Ver [implementación y activación](docs/v40/IMEDIA_EXPERIMENTAL.md).

> Incidencia multimedia 05/12/2026: rama `experimental/drivehome-v40-media-diagnostics`, código20 local. **218 pruebas aprobadas**, lint **0 errores / 108 advertencias**. Diagnóstico de permisos, sesiones y capacidades; refresco al volver y soporte dirigido de ACTION_PLAY_PAUSE. **Control OEM físico pendiente; NO-ACTUALIZAR**. Ver [incidencia y límites](docs/v40/INCIDENCIA_MULTIMEDIA_2026-12-05.md).

> Cierre v4.0 local.2 (código19): **206 pruebas completas aprobadas**, lint **0 errores / 104 advertencias**. Fuente del APK `3d0063443ecdb68e41a0bb2d97c0b1c15c6e3738`. **NO-ACTUALIZAR**: v3.6 auténtica aún ausente. Ver [reconciliación y cierre](docs/v40/CIERRE_Y_RECONCILIACION.md) y [verificación final](docs/v40/cierre/VERIFICACION.json).

> Integración local Design Kit 0.5: **4.0.0-experimental-local (18)**, rama `experimental/drivehome-v40-designkit-integration`. No apta para actualizar la radio hasta reconciliar v3.6. Ver [integración y límites](docs/v40/INTEGRACION.md).

> **Checkpoint local v3.7 modular (04/12/2026).** Rama
> `experimental/drivehome-v37-modular-development`, basada en la copia local
> autorizada `fc0605d`. No es la sucesora reconciliada de la v3.6 instalada.
> Hay 14 carátulas y módulos de vehículo; resultados y límites en
> [docs/v37/CHECKPOINT.md](docs/v37/CHECKPOINT.md).
> La configuración Jancar más reciente aportada en el plan es Land140/AppLand4;
> no se consultó ni modificó, y no debe restaurarse automáticamente la histórica.
>
> Lo que sigue conserva antecedentes de la base anterior.

# Drive Home — contexto vigente al 2026-12-03

Versión local: **3.5.0-experimental, código15**, paquete com.ac8227l.drivehome.
Proyecto: C:/APK aUTO RADIO/2026-10-27/codex-guardar-proyecto-drive-home-en/outputs/drive-home-ac8227l.
Rama completa local: consolidation/v3.4-quality. Código: 19df4439e47d0a67791d6f7a1532db9c0d093305,
tag build-v3.5.0-experimental-code. Rama publicable: experimental/drivehome-v3.5-native,
worktree separado C:/APK aUTO RADIO/publication-drivehome-v35.
Leer docs/continuity-v35/REPORT.md y PUBLICATION.md para estado remoto real.

APK canónico: deliverables/DriveHome-v3.5.0-experimental-debug.apk, 2.584.868 bytes.
SHA256 fe16f2d05a8104f96c1a50dc5e01897734caaf13a8e9ffa3708cb2cee17d2504.
Firma debug histórica cbbb8d675628c975d3f775a897e4548761b6864b326f28f046e971c07c80d080, esquema v2.
No cambiar clave. v3.4 entregada permanece intacta, SHA256
1c122720bb5ba9b7ff6fbc5136bd62e05aebd648b39483dcf96117c186a3469a,
tag recovery-v3.4.0-20261203 en c5f5baba81314271507dbd6540e9d9a060fc7e71.
Sus cuatro commits exactos están en V34_REFERENCE.json.

Base histórica recuperada v3.2 (11), f9721d51d94321fe00b4462fddd1c56e50f07c27.
v3.3 (13) sigue siendo la última versión físicamente validada según usuario,
12/12 pruebas. No se encontró su fuente/APK en historiales, reflogs,34 ZIP o APK
revisados. No afirmar continuidad exacta ni repetir búsquedas sin evidencia nueva.
Preparar comparación con APK instalado mediante SIGNATURE_PROTOCOL.md. No ejecutar ADB ahora.

Hardware objetivo: AC8227L/8227L_demo, API27, ARMv7, Cortex-A7,2 GB y1024×600.
Conservar Jancar, com.android.launcher3/com.jancar.launcher.act.ActLauncher,
Land93/AppLand46, radio/música/Bluetooth originales. Sin root, shared UID system,
claves de plataforma, firmware, MCU, CANBUS, ACC o comandos de reversa.

Implementado:
- A–F preservados en índices0–5; G Media Center añadido en6, sin selección automática.
  Activar desde Ajustes > Diseño > G > Guardar. Fuentes, cover/metadatos/progreso
  publicados, controles grandes, GPS/navegación y favoritos/accesos existentes.
- G y MediaPanel comparten OemMediaObserver y MediaCoordinator. Control estándar
  experimental apagado por defecto, permiso manual existente. Sesiones deduplicadas,
  selección revalidada con lista viva y callbacks retirados inofensivos. Ningún dato
  musical de demostración en la app: fixtures solo en tests.
- GpsWorker: LocationManager fuera de main, UI en main, cancelación/generaciones,
  propietario débil, una cola serial y watchdog6s. Sin TripService ni preferencias
  desactivadas automáticamente. Un IPC bloqueado puede seguir esperando en worker.
- Diagnóstico existente ampliado: memoria disponible, apps originales, sesiones,
  acciones y códigos de error en RAM; exportación sin metadata personal/identificadores.
- JancarContract y transporte Binder asíncrono solo por endpoint INYECTADO.
  Constructor normal offline, sin Context/bindService/discovery. Fábrica solo usada
  por tests. MediaCoordinator rechaza Jancar y su command siempre false.

Referencia existente: web-gdl/Laucher_8227L_JCAC10003 e88da5330fdcb9c831ff6e53c35cba0e9c953698,
3.8.0, Unlicense. No volver a clonar/auditar lo general. JANCAR_CONTRACT.md describe
Proxy/Stub, callbacks1/2, formatos, fuentes/estados, permisos revisados y límites.
El APK local de servicios300 coincide estáticamente, pero no demuestra acceso en
firmware instalado. Posición/duración Binder siguen RAW por unidades no confirmadas.
No convertirlas a milisegundos ni activar transporte real.

Verificado:118 pruebas API27,0 fallos/errores/omitidas; lint0 errores/65 advertencias.
Sin emulador ni nuevas pruebas físicas. Capturas G en build/local-captures/G_MEDIA_CENTER,
con estados neutros y fixtures identificados. Las capturas no son del vehículo.
LINT_AND_PERFORMANCE.md distingue métricas JVM de rendimiento físico desconocido.

Build: scripts/build-local.ps1 -Toolchain RUTA -Offline, JDK17.0.17, Gradle8.4,
AGP8.1.4, SDK/Build Tools34, minSdk/targetSdk27, JUnit4.13.2, Robolectric4.12.2.
Toolchain local en la carpeta work/drivehome_toolchain de2026-10-22.
EXCLUSIONES.json remoto identifica exactamente71 recursos:52 bitmaps y19 iconos
de pruebas; todos presentes y con hash correcto localmente. NO subirlos.
La rama local completa contiene historia privada: NO publicarla. La rama remota
se prepara sobre origin/main saneado y solo incorpora fuentes/documentación.
Recompilada esa rama con71 recursos restaurados localmente e ignorados: entradas
ZIP del APK idénticas, contenedor firmado no reproducido bit a bit. Solo distribuir
el APK canónico cuyo hash figura arriba.

Backups: recovery-2026-12-03/ y recovery-v34-consolidation/ en el workspace.
Próximo paso físico: verificar APK instalado/firma, reconciliar v3.3 y seguir el
protocolo estacionado. No desinstalar por conflicto de firma. Mantener Binder
bloqueado; no dar por validados Jancar, GPS, HOME físico, ACC/reversa o reinicio.