> Informe histórico saneado. Su estado corresponde a su fecha; consultar ESTADO_ACTUAL.md para la situación vigente. Algunos enlaces a binarios/evidencias originales son referencias al archivo local privado y no se distribuyen.

# Prueba real Drive Home v2.1 — EN CURSO

Fecha: 26/10/2026. Vehículo estacionado, confirmado por el usuario. Este documento parcial no acredita todavía el cierre de las pruebas ni el retorno final a Jancar.

## Actualización comprobada

- Identidad ADB: 8227L_demo; hardware ac8227l. Comandos dirigidos exclusivamente al identificador verificado de esta autoradio.
- Estado previo: Jancar HOME, Land=93 / AppLand=46; PID Jancar 1197.
- Paquete: com.ac8227l.drivehome. Actualización 2.0.1/code5 → 2.1.0/code6 mediante `adb install -r`; resultado `Success`. No se desinstaló ni borraron datos. firstInstallTime se conservó.
- Firma SHA-256 coincidente: `cbbb8d675628c975d3f775a897e4548761b6864b326f28f046e971c07c80d080`.
- APK experimental SHA-256: `c2e4ff1744f0e3a391b9b010958b1e7153faae7f8c6b7a5e00b2340a3a20df8f`.
- Respaldo binario instalado v2.0.1: `DriveHome_v2.0.1_INSTALADA_RESPALDO.apk`. No es una copia de sus datos privados.
- MODIFY_AUDIO_SETTINGS concedido con autorización expresa del usuario. Ubicación previamente concedida conservada. Proveedores iniciales `gps,network`; no se activó GPS mediante esta prueba.
- Acceso a notificaciones inicialmente desactivado, verificado antes y después de actualizar. Posteriormente el usuario autorizó preparar el servicio opcional y realizar personalmente la concesión en Android. Concesión manual confirmada por el usuario y verificada por ADB; Drive Home muestra «Seleccioná una sesión explícitamente». Los tres transportes permanecen deshabilitados sin selección.

## Diseños y navegación

Se abrieron A CarPlay, B Dashboard, C Paginado, D C30 Premium, E C30 Digital y F C30 Night usando límites táctiles consultados en cada pantalla. Se verificó actividad en primer plano y título de cada diseño. Capturas reales de 1024×600: `A_HOME_REAL.png` a `F_HOME_REAL.png`.

No se observaron aperturas inesperadas durante esta secuencia. Jancar conservó PID1197 y Drive Home PID28907. No se modificaron fondos del C30. La fluidez perceptiva y las pruebas de reproducción permanecen pendientes.

## Multimedia — resultados pendientes

El panel inicial muestra controles anterior/reproducir/siguiente deshabilitados y «Acceso multimedia desactivado». Imagen expresamente etiquetada «Decoración»; no se presenta como carátula real. Volumen Android inicial: 100/100, aún sin modificar.

Antes de reproducir, ADB detectó una sesión activa de com.android.bluetooth sin metadatos y dos sesiones inactivas de com.jancar.services sin metadatos. La capacidad de shell para verlas no acredita que una aplicación normal pueda acceder a ellas. No se enviaron controles a esas sesiones.

| Fuente | Sesión durante reproducción | Título/artista/carátula | Controles | Audio/volumen |
|---|---|---|---|---|
| Música USB OEM | Pendiente | Pendiente | Pendiente | Pendiente |
| Radio FM OEM | Pendiente | Pendiente | Pendiente | Pendiente |
| Bluetooth/A2DP | Pendiente | Pendiente | Pendiente | Pendiente |

## Incidencias de instrumental

La consulta inicial de PID se adaptó para admitir que Drive Home no estuviera ejecutándose. Al preparar el servicio, la búsqueda exacta «Preparar» no encontró el botón que Android convierte a «PREPARAR»; no hubo toque en ese intento. Se identificó el botón correcto y se continuó. Una consulta aislada no encontró el dispositivo tras reiniciarse el servidor ADB; se reconectó y verificó identidad antes de continuar. No fueron fallos de la aplicación ni aperturas OEM inesperadas.

## Recuperación

Para abrir Jancar explícitamente sin cambiar el HOME predeterminado:

```powershell
& 'C:\platform-tools\adb.exe' -s <IP_LOCAL> shell am start -n com.android.launcher3/com.jancar.launcher.act.ActLauncher
```

La identidad debe verificarse antes de cualquier reconexión. No se ha probado un downgrade: Android podría rechazarlo; nunca desinstalar ni limpiar datos para forzarlo. El APK anterior se conserva para evaluar una reversión posterior. Land/AppLand no se escriben.

## Cierre

Pendiente: reproducción USB, sesiones/acciones, FM/BT disponibles, volumen audible, memoria, captura final y verificación de HOME93/46. No considerar este documento parcial como prueba completa.

## Continuación tras concesión manual

Se abrió Música OEM mediante su botón verificado en Drive Home: com.jancar.music/.activity.MainActivity. Jancar PID1197 y Drive Home PID28907 continúan activos. Esperando reproducción manual de un archivo USB para observar las sesiones, sin enviar controles todavía.
