# Instalación y recuperación

## Bloqueo previo v3.5

Firma instalada v3.3 desconocida; APK v3.2 encontrado tiene otra firma. Antes de instalar completar [protocolo de firma](continuity-v35/SIGNATURE_PROTOCOL.md) y verificar respaldo. No asumir actualización compatible. [Validación física v3.5](VALIDACION_FISICA_V35.md) pendiente. Procedimientos anteriores condicionados a autorización posterior y firma coincidente; no desinstalar, borrar datos ni habilitar Binder.

---

**Antecedentes conservados:** priorizar actualización superior donde haya diferencias.

Procedimiento preparado para una autorización futura. No ejecutar por el solo hecho de compilar o leer este documento.

```powershell
$AdbDriveHome = 'C:/platform-tools/adb.exe'
$RadioDriveHome = 'IP_CONFIRMADA:5555'
& $AdbDriveHome connect $RadioDriveHome
& $AdbDriveHome devices -l
& $AdbDriveHome -s $RadioDriveHome shell getprop ro.product.model
& $AdbDriveHome -s $RadioDriveHome shell getprop ro.hardware
```

Exigir estado `device`, modelo `8227L_demo` y hardware `ac8227l`. Comprobar paquete, certificado, versionCode, respaldo anterior y configuración Jancar 93/46. Detenerse ante identidad o firma distintas o si la instalación exige borrar datos.

## Abrir Jancar sin cambiar el predeterminado

```powershell
& $AdbDriveHome -s $RadioDriveHome shell am start -a android.intent.action.MAIN -c android.intent.category.HOME -n com.android.launcher3/com.jancar.launcher.act.ActLauncher
```

Esto abre Jancar, **no restaura la preferencia HOME ni el JSON**. Confirmar actividad y pantalla. Si Drive Home es el predeterminado, Inicio puede volver a Drive Home. Cualquier reasignación requiere autorización independiente.

## Actualizar únicamente con autorización

```powershell
& $AdbDriveHome -s $RadioDriveHome install -r 'APK_REVISADO_Y_AUTORIZADO.apk'
```

Mismo paquete y firma, datos conservados. Confirmar versión y configuración. No utilizar `pm clear`, desinstalación, detención de aplicaciones OEM ni reinicios. Al finalizar, desconectar solo el destino autorizado.

## Límites de reversión

Un APK anterior guardado no garantiza un downgrade sin pérdida de datos. No prometer `install -r -d`. Si fuera necesario revertir código, preparar una corrección con mayor versionCode, misma firma y migración compatible.

El JSON Jancar está en `/jancar/config/ivi-launcher.json`, con propietario root:system y modo 664; el directorio tiene modo 775. Shell puede leerlo, pero no se validó escritura/restauración independiente. run-as no aportó una vía útil. No escribir Settings.Global como sustituto del JSON ni ensayar HOME ocultos. Los respaldos sanos permanecen privados.
