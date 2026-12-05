Checkpoint 2026-12-05: experimental/drivehome-v40-vehicle-gps-review, code23, fuente 47606c9ca6cf1719389bb0e31be8fbaf1af422e4. Mi vehículo con tarjetas/gráficos reales y reutilización de vistas entre muestras; GPS auditado y conservado, sin defecto verificable de interferencia ni confirmación física. 256 pruebas aprobadas, lint 0/106. Firma histórica y recursos intactos. NO-ACTUALIZAR hasta confirmar identidad/versión/APK instalado. Leer docs/v40/MI_VEHICULO_Y_AUDITORIA_GPS.md y vehicle-gps/VERIFICACION.json. No modificar main/OEM, no instalar automáticamente.

Checkpoint 2026-12-05: rama experimental/drivehome-v40-physical-polish; fuente 2c87a5f3b9044381ae05ce065c892a758f922d01; code22; 245 pruebas aprobadas, lint 0 errores/106 advertencias. Iconos unicos, ajustes A-N y dialogos; IMedia conservado. NO-ACTUALIZAR hasta confirmar version/identidad/procedencia instalada real. V3.6 historica pendiente por separado. Leer docs/v40/CORRECCIONES_FISICAS_V22.md y physical-polish/VERIFICACION.json. No reconstruir, no modificar main/firma/OEM ni instalar automaticamente.

> Checkpoint posterior 2026-12-05 — IMedia real: rama `experimental/drivehome-v40-jancar-imedia`, fuente `848e9e317c457f211b8770b1c3ef2abf89f99363`, código21. Leer `IMEDIA_EXPERIMENTAL.md` e `imedia/VERIFICACION.json`.236 pruebas, lint0/111. El proveedor IMedia real ya está implementado y disponible para activación manual en Ajustes → Multimedia; no rehacerlo ni volver al diagnóstico exclusivo. Falta confirmar la aceptación y el efecto audible en la radio real. No modificar main, firma, Jancar/firmware ni instalar automáticamente. Mantener NO-ACTUALIZAR hasta reconciliar la v3.6 auténtica. Las notas anteriores siguen debajo como historial.

> Checkpoint posterior 2026-12-05: continuar en `experimental/drivehome-v40-media-diagnostics`. Leer primero `INCIDENCIA_MULTIMEDIA_2026-12-05.md` y `media-incident/VERIFICACION.json`. Fuente definitiva `d2cce04d6da04dc442637298f5e0d8f36e80261a`, código20 local,218 pruebas aprobadas, lint0/108. Falta el diagnóstico físico de sesiones/permisos/acciones de la radio para cerrar la incidencia; IMedia sigue en cuarentena. Mantener NO-ACTUALIZAR por reconciliación pendiente. No repetir correcciones ya probadas. Lo siguiente conserva el cierre anterior.

# Prompt final de continuidad — 2026-12-04

Continuar Drive Home en `experimental/drivehome-v40-designkit-integration`.
Leer primero `docs/v40/CIERRE_Y_RECONCILIACION.md`,
`docs/v40/cierre/VERIFICACION.json` y `docs/v40/INSTALACION_RECUPERACION_Y_PRUEBAS.md`.
Consultar el último commit remoto y conservar cualquier trabajo local antes de cambiarlo.

No reconstruir funciones ni diseños. El código definitivo probado es
`3d0063443ecdb68e41a0bb2d97c0b1c15c6e3738`; el cierre publicado está en
`9e410587de3470663d802a9db03bb18c18e9c37f` y este documento se agrega después.
La entrega está en `C:\Users\Luke Importado\Documents\Codex\DriveHome_Entrega_Final\APK_Cierre_Local_2026-12-04`.

APK local: `DriveHome-v4.0.0-local.2-code19-NO-ACTUALIZAR.apk`, paquete
`com.ac8227l.drivehome`, código19, min/target27, compile34.
SHA-256: `bcf4b5feb0ef374803001547a27e9999440a84364e17009ac817eee1f25b522e`.
Firma histórica: `cbbb8d675628c975d3f775a897e4548761b6864b326f28f046e971c07c80d080`.
Resultado final:206 pruebas sin fallos, lint0 errores/104 advertencias revisadas,
71 recursos originales coincidentes,22 capturas locales API27 incluyendo A–N.
Las capturas no son evidencia de funcionamiento en la autoradio.

Ya se corrigieron recuperación y permisos GPS, ciclo de vida de servicio y
diálogos, selección de sesiones multimedia y validación de Video Center.
No repetir esas implementaciones ni compilar otra vez sin cambios que lo justifiquen.
Las APK anteriores están conservadas. No se instaló nada ni se modificó main.

Bloqueo real: falta la v3.6 reconciliada auténtica instalada, con sus formatos de
preferencias y datos. Los commits d5fd630,7f9c6e4,096e797,72c3e6b,a782c02,d0988b7
no aparecieron en las ramas, respaldos y USB examinados. La rama refinement
fc0605d no es prueba de esa base. No sustituir esta verificación por206 pruebas.

Siguiente tarea: obtener desde la computadora original el bundle auténtico,
RECONCILED_HEAD.txt, COMMITS.txt, recursos privados con hashes, fuentes/resultados
de167 pruebas y APK canónica código16 con su hash. Utilizar el exportador
`scripts/Exportar-V36-Desde-Otra-PC.ps1`. Verificar procedencia en un repositorio
aislado antes de reconciliar preferencias, SQLite, exportaciones y funcionalidades.
No repetir búsquedas agotadas salvo que exista un respaldo nuevo.

Solo después de reconciliar, ejecutar la suite completa y lint sobre la fuente
definitiva, verificar paquete/firma/versionCode/recursos y generar una candidata
de actualización con hash y commit exactos. Mientras tanto mantener NO-ACTUALIZAR.
Las pruebas reales de USB, Bluetooth, FM, retorno de apps y servicio GPS siguen
pendientes de prueba física autorizada; no simular datos de producción.

No modificar main, Jancar, firmware, MCU, CANBUS, ACC ni cámara. No instalar
automáticamente, no eludir permisos y no publicar claves ni recursos privados.
Conservar la clave histórica local; un bundle Git no incluye los recursos ignorados
ni la clave. Trasladarlos mediante respaldo privado protegido separado.
