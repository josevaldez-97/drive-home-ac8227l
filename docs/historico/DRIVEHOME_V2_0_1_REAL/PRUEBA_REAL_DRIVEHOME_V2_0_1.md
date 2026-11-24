> Informe histórico saneado. Su estado corresponde a su fecha; consultar ESTADO_ACTUAL.md para la situación vigente. Algunos enlaces a binarios/evidencias originales son referencias al archivo local privado y no se distribuyen.

# Prueba real Drive Home v2.0.1

## Resultado

**Actualización completada y validación parcial.** Se comprobaron los seis diseños A–F, aperturas repetidas de administración y desplazamiento horizontal de los seis cajones entre páginas1 y2, con regreso. El usuario confirmó **“Sí, fluidos e iconos correctos”**.

Se detuvo la secuencia al aparecer Jancar durante la segunda ronda. El usuario confirmó después **“Sí, presioné un control”** en ese momento. Hay intervención manual reconocida; **este evento no acredita un fallo de navegación de v2.0.1**. No se identificó qué control se pulsó ni se puede atribuir cada cambio posterior a una causa concreta. No hubo apertura de FM o Música registrada durante la parte automatizada anterior a la interrupción. Se mantuvo la detención exigida por el punto8 del pedido; no se ejecutaron pruebas adicionales de accesos OEM ni páginas restantes.

Al cerrar: **Jancar visible, HOME original, Land=93/AppLand=46**, PID Jancar1197. Comandos ADB finalizados después de esas verificaciones. Sin nuevas modificaciones de código, fondos, HOME, firmware, MCU/CANBUS ni componentes OEM.

Sesión del25/10/2026, aproximadamente07:52–08:07 según el reloj de la unidad, zona America/Asuncion. Los JSON técnicos usan UTC. Vehículo estacionado confirmado por el usuario.

## Seguridad y actualización

- Identidad ADB confirmada: estado device, modelo8227L_demo y hardware ac8227l. Se usó exclusivamente el identificador autorizado de esta autoradio, sin conexiones de otros equipos.
- Antes de actualizar, Jancar seguía siendo HOME con93/46, aunque Drive Home2.0 estaba en primer plano. La captura se denomina00_ESTADO_PREVIO para no confundir primer plano con HOME predeterminado.
- Se extrajo el APK2.0 instalado y se conservó como DriveHome_v2.0_INSTALADA_RESPALDO.apk. SHA256 `e5e84db55b3f16108c0079a5c05416c3f1f6ae112779ed5cb8b593ec2f21ac0a`.
- APK actualizado exclusivamente: DriveHome_AC8227L_v2.0.1_debug.apk, SHA256 `c0df3d163ea7ddbbd1ba3f00d13fb1915f05217ff24e31e9729ac23c19bb5caf`.
- Paquete idéntico com.ac8227l.drivehome; certificado verificado en ambos APK, SHA256 `cbbb8d675628c975d3f775a897e4548761b6864b326f28f046e971c07c80d080`. Cambio2.0.0/code4→2.0.1/code5, minSdk27.
- Actualización `install -r`: Success. No desinstalación, borrado de datos ni instalación auxiliar. firstInstallTime conservado:2026-10-23 18:38:51. lastUpdateTime:2026-10-25 07:53:20. El diseño D previamente guardado se mostró al abrir la nueva versión, evidencia adicional de persistencia; no se extrajeron preferencias privadas.
- Permiso de ubicación previamente concedido y conservado. Proveedores gps,network antes y después, sin modificarlos. Drive Home mostró GPS detenido; no se activó ubicación ni se recopilaron coordenadas.

## Diseños, menús y cajones

| Diseño | Pantallas | Total de páginas detectadas | Recorrido comprobado | Resultado / pendiente |
|---|---|---:|---|---|
| A · CarPlay | HOME, administración y retorno verificados | 3 | 1→2→1 por gesto horizontal | Página3 pendiente |
| B · Dashboard | HOME, administración y retorno verificados | 3 | 1→2→1 por gesto horizontal | Página3 pendiente |
| C · Paginado | HOME, administración y retorno verificados | 2 | 1→2→1 por gesto horizontal | Completo para sus dos páginas |
| D · C30 Premium | HOME, administración y retorno verificados | 3 | 1→2→1 por gesto horizontal | Página3 pendiente |
| E · C30 Digital | HOME, administración y retorno verificados | 3 | 1→2→1 por gesto horizontal | Página3 pendiente |
| F · C30 Night | HOME, administración y retorno verificados | 3 | 1→2→1 por gesto horizontal | Página3 pendiente |

En CarPlay se hicieron tres ciclos específicos Administración→Volver al inicio, además de la primera apertura desde D y las aperturas necesarias para cambiar estilos. Las capturas muestran el título Administrar Drive Home2.0.1 y los controles correspondientes. Cada toque ADB se calculó desde los límites actuales de la vista leídos con UIAutomator, utilizando fuente touchscreen. No se usaron taps ciegos ni Enter sobre un foco sin verificar.

La primera ronda recorrió A→B→C→D→E→F. La segunda completó F→A→F→C; al intentar continuar hacia B se detectó pérdida de foco y se detuvo el script. La traza del PID de la prueba contiene **9 selecciones de diseño** y **13 eventos admin** hasta la interrupción; el último admin se produjo en un cajón tras una entrada no planificada. No se cuentan los eventos posteriores a la intervención como prueba automatizada.

Los seis cajones conservaron iconos reales consultados por la aplicación en PackageManager. Se verificó cambio del indicador Página1→Página2→Página1 y foco en Drive Home durante los gestos. C tiene dos páginas y su recorrido quedó completo; en A/B/D/E/F falta Página3. No se activaron iconos de ajustes técnicos o de vehículo.

Todas las capturas reales guardadas son1024×600. La barra OEM ocupa66px y el contenido útil534px; las posiciones táctiles se tomaron de esa interfaz real. No se cambiaron los seis diseños ni las referencias visuales. En D/E/F siguen presentes los recortes del vehículo conocidos: la mejora del C30 queda pendiente y **no se trabajó en ella**.

## Evento de detención

1. El25/10/2026 a08:05:44, la traza registra theme:2 y se captura C en HOME a08:05:49.
2. A08:05:51 aparece `target:apps`, que no corresponde a un toque planificado por el script en ese intervalo.
3. A08:05:57 se registra `admin` desde screen1, el cajón. La siguiente verificación de foco detecta `com.android.launcher3/com.jancar.launcher.act.ActLauncher`.
4. A08:06:02 se preservan el incidente y la captura de Jancar. El guard detiene la secuencia; no envía el siguiente toque de selección ni inicia pruebas OEM.
5. El usuario confirma haber presionado un control. No se preguntó ni determinó cuál fue; se mantiene como intervención manual, sin inferir que el menú haya fallado por sí mismo.

Evidencias: INCIDENTE_ESTILOS.json, INCIDENTE_ESTILOS_REAL.json/png, INCIDENTE_ESTILOS_REAL_NAV.log, último XML de interfaz y drivehome_v201_styles.log. El último XML es una muestra adicional de una interfaz cambiante, no una captura sincronizada del instante exacto de pérdida de foco.

Posteriormente, durante la recogida de cierre, hubo nuevamente Drive Home en primer plano con otra instancia/tarea y PID23840. Sus registros muestran home, rail:music y rail:apps. Esos controles **no fueron enviados por el script**, que ya solo preservaba registros y comprobaba el cierre. No se trata de una prueba separada y controlada de Música; tampoco se puede clasificar como apertura automática de Música por el menú. Las causas del cambio de PID no se establecieron. No se realizaron más ensayos para reproducirlo.

## Accesos OEM

| Función | Estado de esta sesión |
|---|---|
| Radio FM | Pendiente: no se ejecutó su prueba de acceso, audio ni retorno |
| Música OEM | Pendiente de ensayo separado: hay un evento rail:music posterior a intervención manual, sin validación de interfaz/audio/retorno |
| Bluetooth OEM | Pendiente: no llamadas, emparejamientos ni prueba de acceso |
| YouTube oficial | Paquete instalado confirmado de solo lectura; no se probó abrirlo ni se inició reproducción por ADB |
| Jancar | Disponible y abierto explícitamente al cerrar; HOME y93/46 comprobados |

No se enviaron órdenes ADB de reproducción, llamadas, volumen, emisoras o controles multimedia. El contenido del widget multimedia OEM al finalizar no acredita una prueba de audio, ni permite inferir cómo se originó ese estado.

## Rendimiento y errores

- Fluidez e iconos: confirmación visual positiva del usuario. Las pausas del script incluyen UIAutomator, consultas y capturas; **no son medidas de latencia de la interfaz**.
- Inicio de la nueva versión: ActivityManager ThisTime/TotalTime1824ms, WaitTime1885ms. El menú mostró primer dibujo900ms en su diagnóstico interno; métricas distintas, no FPS.
- Durante todas las muestras de la parte automatizada se mantuvieron Drive Home PID19765 y Jancar1197. La estabilidad prolongada y las causas del cambio posterior a23840 no se determinaron.
- Memoria recogida al cerrar, ya con la instancia posterior: PSS22947KiB (~22,4MiB) y MemAvailable1296604KiB (~1,24GiB), RAM total2097152KiB. En segundo plano al final: PSS24849KiB (~24,3MiB). **No representan un máximo ni el consumo del PID19765 durante todo el recorrido**.
- gfxinfo del cierre solo contiene3 cuadros, los3 marcados janky, percentiles350–500ms. La muestra pertenece a la instancia posterior y es insuficiente para caracterizar los seis diseños; se conserva como dato bruto y no se transforma en una conclusión global de fluidez. La confirmación visual positiva no sustituye una medición futura más amplia.
- En el fragmento final de errores figuran dos EGL-ERROR cancel_buffers y mensajes surfaceflinger. No se registró FATAL EXCEPTION en las trazas preservadas; ello no demuestra ausencia absoluta de fallos. No se observó un crash loop durante las muestras automatizadas.

## Cierre y recuperación

Se ejecutó únicamente la recuperación de interfaz ya conocida:

```text
adb -s <IP_LOCAL> shell am start -n com.android.launcher3/com.jancar.launcher.act.ActLauncher
```

El foco y la captura99_JANCAR_FINAL muestran el escritorio OEM; la resolución HOME confirmó el mismo componente y el archivo de configuración continuó Land93/AppLand46. Jancar mantuvo PID1197. No se escribió ese archivo, ni se cambió HOME. V2.0.1 quedó instalada como aplicación normal.

Existe respaldo binario2.0; no se ejecutó downgrade ni se garantiza que Android permita hacerlo conservando datos. La recuperación a Jancar no requiere desinstalar Drive Home. No desinstalar ni limpiar datos para forzar una reversión. Ver PLAN_REVERSION.md.

Se generó un volcado temporal propio de UIAutomator en /data/local/tmp/drivehome_v201_ui.xml y se conservó copia en la PC. No es configuración OEM y no se importó. No se ejecutaron comandos de limpieza después del cierre ADB.

## Pendientes y próxima sesión

1. Revisar Página3 de A/B/D/E/F y completar la segunda secuencia de cambios sin pulsaciones manuales simultáneas.
2. Probar por separado FM, Música, Bluetooth y YouTube, sin llamadas ni órdenes automáticas de reproducción; verificar cada retorno.
3. Recoger memoria y gfxinfo del mismo proceso durante una secuencia controlada antes de cualquier intervención manual.
4. Mantener Jancar como HOME; no recomendar todavía sustituirlo. La mejora panorámica del C30 sigue detenida hasta completar la validación de navegación.

La próxima prueba necesita un único operador por intervalo: durante automatización, observar sin tocar; cuando se solicite acción manual, suspender primero las pulsaciones ADB. No se recomienda un nuevo cambio de código basándose únicamente en este evento con intervención reconocida.

## Archivos entregados

- GALERIA_PRUEBA_REAL_V2_0_1.html: los seis HOME, cajones de páginas1/2, menú y cierre, con capturas reales.
- CONFIRMACIONES_USUARIO.json, PAGINAS_VERIFICADAS.json e INDICE_MUESTRAS.json: alcance y observaciones.
- JSON de estado previo, actualización, rendimiento y final; trazas NAV por muestra y errores finales.
- DriveHome_v2.0_INSTALADA_RESPALDO.apk y PLAN_REVERSION.md.

**Conclusión:** actualización correcta; seis diseños y navegación interna inicial comprobados, fluidez e iconos confirmados por el usuario; validación global parcial por detención tras intervención manual. Jancar quedó visible con HOME93/46. No se declara éxito de los accesos OEM pendientes.
