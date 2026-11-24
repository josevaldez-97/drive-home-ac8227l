> Informe histórico saneado. Su estado corresponde a su fecha; consultar ESTADO_ACTUAL.md para la situación vigente. Algunos enlaces a binarios/evidencias originales son referencias al archivo local privado y no se distribuyen.

# Prueba real Drive Home v3.2 — estado previo

Fecha: 2026-10-27. Vehiculo estacionado confirmado por el usuario.

No se instalo ni se cambio ningun permiso en esta etapa.

```json
{
  "installed": false,
  "stage": "preflight",
  "parked_confirmed": true,
  "before": {
    "HOME": "android/com.android.internal.app.ResolverActivity",
    "Land": 93,
    "AppLand": 46,
    "package": "com.ac8227l.drivehome",
    "versionCode": 10,
    "versionName": "3.1.0-experimental",
    "firstInstallTime": "2026-10-23 18:38:51",
    "dataDir": "/data/user_de/0/com.ac8227l.drivehome"
  },
  "model": "8227L_demo",
  "hardware": "ac8227l",
  "foreground": "com.android.vending/com.google.android.finsky.activities.MainActivityPrivate",
  "jancar_config_sha256": "7d38d36b54d07f0d3bff1b0e69d0d58f0728c66bac879675a28d899c20d51a6d",
  "preferences_sha256": "9c53ef6b03b906284138927692e53aa247eceefe0400c573d8914aa6e6189cfa",
  "backup": "DriveHome_v3.1_INSTALADA_RESPALDO_20261027T215854Z.apk",
  "backup_sha256": "848fb5d68465d96cbf0a08caf4df4e8402f8b7a48568e525098d1a668b327597",
  "apk32_sha256": "7b1f5fc41d0e06e550936da4f85e06b8b0950ce7de464cdab8b924cb946ce9fb",
  "signature_compatible": true,
  "certificate_sha256": "cbbb8d675628c975d3f775a897e4548761b6864b326f28f046e971c07c80d080",
  "added_permissions": [
    "android.permission.BLUETOOTH"
  ],
  "preflight": "OK",
  "permission_authorization_required": true,
  "adb_disconnected": true
}
```

## Actualizacion autorizada

```json
{
  "updated": true,
  "bluetooth_permission_authorized": true,
  "notification_access_authorized": false,
  "before": {
    "HOME": "android/com.android.internal.app.ResolverActivity",
    "Land": 93,
    "AppLand": 46,
    "package": "com.ac8227l.drivehome",
    "versionCode": 10,
    "versionName": "3.1.0-experimental",
    "firstInstallTime": "2026-10-23 18:38:51",
    "dataDir": "/data/user_de/0/com.ac8227l.drivehome"
  },
  "install_output": "Performing Streamed Install\r\nSuccess\r\n",
  "after": {
    "HOME": "android/com.android.internal.app.ResolverActivity",
    "Land": 93,
    "AppLand": 46,
    "package": "com.ac8227l.drivehome",
    "versionCode": 11,
    "versionName": "3.2.0-experimental",
    "firstInstallTime": "2026-10-23 18:38:51",
    "dataDir": "/data/user_de/0/com.ac8227l.drivehome"
  },
  "home_resolution_unchanged": true,
  "jancar_config_identical": true,
  "jancar_installed": true,
  "preferences_identical": true,
  "permissions": [
    "android.permission.ACCESS_FINE_LOCATION: granted=true",
    "android.permission.BLUETOOTH: granted=true"
  ],
  "new_listener_system_access": false,
  "foreground": "com.android.vending/com.google.android.finsky.activities.MainActivityPrivate",
  "installation_verified": true,
  "adb_disconnected": true
}
```

Pruebas funcionales pendientes.

## Prueba visual en curso

Se guardaron A_HOME_REAL.png a F_HOME_REAL.png, 1024x600. Version instalada 3.2.0-experimental/code11. Se confirmo persistencia de cada tema y primer plano de Drive Home. B/E muestran GPS a 0 km/h estando estacionado; esto no valida velocidad en marcha.

UIAutomator no logra inactividad en el HOME dinamico con GPS: no es prueba de crash. El selector de diseno si entrega XML. Se uso captura actual y posicion validada del boton de Ajustes, y controles del selector obtenidos del XML. No se cambio GPS.

Antes de abrir apps, Drive Home PID26873: TOTAL PSS38880 KiB (aprox38.0 MiB), sin FATAL EXCEPTION en el log filtrado de ese PID. Es una muestra puntual, no benchmark.

Radio FM se abrio desde el acceso de Drive Home y se capturo su interfaz. Pendientes: confirmacion auditiva del usuario, retorno, Musica USB, diagnostico Bluetooth/sesiones y cierre final en Jancar. ADB desconectado mientras se espera respuesta.

## Confirmaciones y retorno FM

El usuario confirmó A–F correctos y fluidos, y audio normal de FM. Una sola acción Atrás desde Radio FM devolvió com.ac8227l.drivehome/.MainActivity. Se guardó FM_RETORNO_NATIVO.png. No se cambió emisora ni volumen.

## Música y diagnóstico inicial

El usuario confirmó reproducción normal de una canción existente del USB. Un solo Atrás desde com.jancar.music devolvió Drive Home. No se cambiaron volumen ni archivos. Se abrió el diagnóstico desde Ajustes > Accesos.

Las cuatro entradas públicas aparecen disponibles. El panel reconoce el retorno tras abrir Música. Bluetooth Android figura apagado; A2DP/HFP no se consultan en ese estado. No se infiere el estado del módulo OEM ni se intenta encenderlo. Evidencia: 07_DIAGNOSTICO_UI.json y 07_DIAGNOSTICO_INICIAL_REAL.png.

La consulta de sesiones está desactivada. Título, artista, estado y carátula siguen **sin consultar por falta de acceso especial**, no se consideran inexistentes. No se preparó ni concedió ese acceso. Se solicitó autorización separada y confirmación de continuidad del audio. ADB desconectado. Prueba todavía en curso; cierre final en Jancar y restauración del tema inicial B pendientes.
