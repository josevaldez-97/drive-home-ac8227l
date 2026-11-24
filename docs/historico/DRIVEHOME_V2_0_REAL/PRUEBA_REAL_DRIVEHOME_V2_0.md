> Informe histórico saneado. Su estado corresponde a su fecha; consultar ESTADO_ACTUAL.md para la situación vigente. Algunos enlaces a binarios/evidencias originales son referencias al archivo local privado y no se distribuyen.

# Prueba real Drive Home v2.0 — resultado parcial

## Resultado

**Actualización completada; validación funcional incompleta y detenida por incidencia de interacción/pantalla.** Se dejó Jancar visible, como HOME predeterminado, con Land=93/AppLand=46. No se recomienda todavía usar Drive Home como interfaz principal. No se recompiló ni modificó el APK durante esta sesión. Los comandos ADB finalizaron después de registrar el estado final; no se detuvo el servidor compartido.

Sesión: 24 de octubre de 2026, aproximadamente 22:52–23:00, hora local de la unidad; registros técnicos con hora UTC del 25 de octubre. Usuario confirmó vehículo estacionado y disponibilidad para observar/escuchar.

## Verificación e instalación

- Dispositivo confirmado por `adb devices -l`: estado device, modelo 8227L_demo; `ro.hardware=ac8227l`. Todas las acciones dirigidas explícitamente al identificador ADB autorizado de esta unidad. No se utilizó otra conexión Android.
- HOME inicial/final: `com.android.launcher3/com.jancar.launcher.act.ActLauncher`. Configuración consultada en `/jancar/config/ivi-launcher.json`: 93/46 antes y después; archivo no escrito. PID Jancar1197 durante todas las muestras.
- Paquete instalado antes: `com.ac8227l.drivehome`, 1.1.0/code3. Copia extraída directamente del equipo: `DriveHome_v1.1_INSTALADA_RESPALDO.apk`, SHA256 `6ba04afb3e7f19f7746b84cd119fbbc22aee8f366c1849b63f9af45f331ba120`.
- APK utilizado exclusivamente: `../DRIVEHOME_V2_0/DriveHome_AC8227L_v2.0_debug.apk`, SHA256 `e5e84db55b3f16108c0079a5c05416c3f1f6ae112779ed5cb8b593ec2f21ac0a`. Paquete idéntico, versión2.0.0/code4, minSdk27. Firma de ambos APK verificada mediante apksigner: certificado SHA256 `cbbb8d675628c975d3f775a897e4548761b6864b326f28f046e971c07c80d080`.
- `install -r` devolvió Success; consulta posterior confirmó2.0.0/code4. firstInstallTime permaneció `2026-10-23 18:38:51`; cambió lastUpdateTime. No se desinstaló ni limpió datos. Esto acredita actualización con conservación normal del espacio de datos, no una comparación exhaustiva de preferencias privadas, que no se extrajeron.
- Sin modificación de HOME, autoarranque, Jancar/KISS/OEM, firmware, MCU/CANBUS, ni reinicios. No se enviaron comandos de llamada o reproducción.

## Resultados de las pruebas solicitadas

| Prueba | Resultado real | Límite |
|---|---|---|
| A / CarPlay | Renderizado real correcto en primera captura1024×600; reloj, tarjetas y barra presentes | No implica validación de todos sus controles |
| B / Dashboard | Pendiente | No se seleccionó |
| C / Paginado | Pendiente | No se seleccionó |
| D / Premium | Pendiente | No se seleccionó |
| E / Digital | Pendiente | No se seleccionó |
| F / Night | Pendiente | No se seleccionó |
| Cambios repetidos / fluidez | Pendiente | No se midieron FPS ni latencias táctiles |
| Seis cajones / desplazamiento horizontal | Pendiente | No se abrieron; las imágenes de desarrollo anteriores no sustituyen esta prueba |
| Iconos originales / inventario visible | Pendiente | No se verificaron en cajones reales |
| FM / audio / retorno | Pendiente | No se abrió FM desde v2.0; confirmaciones anteriores pertenecen a otras versiones |
| Música OEM | Actividad observada en primer plano de forma inesperada | No prueba apertura desde su acceso de Drive Home ni audio/retorno |
| Bluetooth OEM | Pendiente | No llamadas ni emparejamientos |
| YouTube oficial | Instalación del paquete oficial confirmada por pm path, con split armeabi_v7a | No se abrió ni reprodujeron videos |
| GPS | Estado consultado; proveedores gps,network ya habilitados antes y conservados | No se activó lectura GPS en Drive Home, ni se recopilaron coordenadas |
| Jancar / recuperación | Componente HOME abierto explícitamente, foco y captura final correctos | No demuestra funcionamiento completo de todos los servicios del vehículo |

## Incidencia y secuencia observada

1. Drive Home abrió en CarPlay con PID4895. ActivityManager informó ThisTime/TotalTime2246ms y WaitTime2363ms: son tiempos de inicio de esa muestra, no mediciones de fluidez.
2. Toque ADB en `(992,87)`, centro del botón ⋮, no abrió administración en la captura siguiente. Enter posterior tampoco la abrió. No se enviaron pulsaciones adicionales de selección de tema.
3. UIAutomator confirmó botón habilitado/clickable con límites `[975,72][1010,103]`, contenido bajo barra OEM de66px. Se generó exclusivamente un volcado temporal de interfaz en `/data/local/tmp/drivehome_v20_ui.xml`; no es configuración de Jancar. No se modifica ni importa. No se ejecutaron comandos de limpieza posteriores al cierre ADB.
4. Se solicitó toque manual en ⋮. Usuario respondió **“Sí, menú abierto”**. Esto confirma su observación; no hubo captura del menú en ese instante.
5. La consulta/captura inmediatamente posterior mostró `com.jancar.music/.activity.MainActivity`. Esa muestra se conserva como `05_MENU_MANUAL_REAL.png`; su nombre identifica el momento de la toma, **no el contenido**. La imagen muestra Música OEM, no administración. No se envió un comando ADB para abrir Música ni una orden de reproducción.
6. Ante la discrepancia se detuvieron las pruebas táctiles/OEM y se volvió explícitamente a Jancar. No se siguió usando coordenadas de una pantalla diferente ni se intentó corregir el APK.

**Causa indeterminada.** No se puede atribuir todavía a fallo del menú, transformación de coordenadas, pulsación manual adicional, manejo de foco o evento OEM. El éxito manual informado y la muestra posterior son hechos separados; no se declara un error reproducible ni un acceso OEM correcto a partir de esta discrepancia. La captura final contiene el widget multimedia OEM, pero no permite afirmar qué originó su estado ni que se haya comprobado audio durante esta sesión.

## Memoria y errores

- Drive Home en primer plano: PSS69402KiB (~67,8MiB), Java Heap3564KiB, Native Heap8312KiB, Graphics7920KiB según resumen meminfo. MemAvailable1127524KiB (~1,08GiB), RAM total2097152KiB.
- Al finalizar en segundo plano: PSS24813KiB (~24,2MiB). Valores puntuales; no acreditan estabilidad prolongada, ausencia de fugas ni consumo de los seis diseños.
- Jancar previo: PSS86028KiB (~84,0MiB); PID1197 conservado. Drive Home mantuvo PID4895 entre las muestras; no se observó reinicio repetitivo en ellas.
- Logcat limitado al PID de Drive Home: dos mensajes `EGL-ERROR __egl_platform_cancel_buffers`. No aparece FATAL EXCEPTION en ese fragmento. No demuestra ausencia total de fallos ni establece la causa de la discrepancia. Ver `99_ERRORES_APP.txt`.
- Permiso ACCESS_FINE_LOCATION siguió concedido; se respetó la instrucción previa de conservarlo. No se cambió el proveedor GPS, no se activó el botón GPS de Drive Home y no se probaron conducción, cámara, CANBUS, MCU ni controles del volante.

## Recuperación y reversión

Recuperación de interfaz ejecutada y comprobada:

```text
adb -s <IP_LOCAL> shell am start -n com.android.launcher3/com.jancar.launcher.act.ActLauncher
```

Jancar quedó visible y sigue como HOME predeterminado con93/46, confirmado por consulta y captura final. Inicio nativo debe continuar resolviendo el HOME registrado, aunque no se realizó una nueva prueba física de ese botón en esta sesión.

Drive Home2.0 queda instalada como aplicación normal. El respaldo de1.1 permite preparar una reversión binaria posterior; **no se ejecutó downgrade**. `install -r -d` puede ser rechazado por Android; no está garantizado y nunca debe forzarse desinstalando o borrando datos. Volver al escritorio Jancar no requiere downgrade. Ver `PLAN_REVERSION.md`.

## Recomendaciones y mejora visual pendiente

Primero reproducir de forma controlada el menú con un único operador, sin otras pulsaciones; capturar administración antes de seleccionar A/B y comprobar foco inmediatamente después. Si aparece otra actividad, detener nuevamente. No autorizar nuevas modificaciones de código hasta distinguir el fallo real de interacción. Luego continuar B–F, cajones e integración OEM, con confirmación humana del audio y sin reproducción automática.

Para la siguiente versión: integrar Great Wall Voleex C30 como parte del fondo panorámico; corregir escala, perspectiva, iluminación y sombras para evitar apariencia superpuesta/flotante; mantener los seis diseños aprobados. **Fondos sin modificar en esta sesión.**

## Archivos

- `GALERIA_PRUEBA_REAL_V2_0.html`: seis capturas reales originales1024×600 de esta sesión, con rótulos de su contenido; no seis diseños.
- `00_PREVIO.json`, `01_VERSION.json`, `04_RENDIMIENTO_INICIAL.json`, `99_ESTADO_FINAL.json`: evidencia técnica resumida, sin destinos, contactos ni coordenadas GPS.
- `DriveHome_v1.1_INSTALADA_RESPALDO.apk`, `PLAN_REVERSION.md`: respaldo y recuperación.
- Los PNG OEM pueden incluir títulos multimedia del propio equipo; mantener la carpeta local y evitar compartirlos públicamente sin revisar su contenido.

**Comprobado:** actualización firmada2.0, CarPlay real, Jancar residente y recuperación final93/46. **Pendiente:** cinco diseños, seis cajones, fluidez, audio y accesos OEM/YouTube. **No se declara prueba funcional completa.**
