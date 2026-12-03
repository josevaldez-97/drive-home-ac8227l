# Verificación futura de versión, firma y recuperación

Preparado localmente; **no ejecutado contra ningún dispositivo**. Solo cuando la
autoradio esté disponible, con el vehículo estacionado y autorización de esa prueba.
No instalar, reiniciar, borrar datos ni desinstalar durante esta verificación.

Requisitos: adb oficial, aapt y apksigner de Build Tools 34, JDK17. Sustituir
SERIAL_VERIFICADO por el identificador seleccionado manualmente. Usar siempre -s.

```powershell
$radioSerial = 'SERIAL_VERIFICADO'
$adbTool = 'RUTA/platform-tools/adb.exe'
$aaptTool = 'RUTA/build-tools/34.0.0/aapt.exe'
$signTool = 'RUTA/build-tools/34.0.0/apksigner.bat'
& $adbTool -s $radioSerial get-state
& $adbTool -s $radioSerial shell getprop ro.product.model
& $adbTool -s $radioSerial shell getprop ro.hardware
& $adbTool -s $radioSerial shell getprop ro.build.version.sdk
& $adbTool -s $radioSerial shell pm path com.ac8227l.drivehome
& $adbTool -s $radioSerial shell dumpsys package com.ac8227l.drivehome
```

Continuar únicamente si es el equipo esperado: 8227L_demo, ac8227l y SDK27.
Registrar versionName/versionCode y las rutas package: de pm path. No confundir
Drive Home con com.android.launcher3. Los comandos anteriores solo consultan.

Crear una carpeta NUEVA de respaldo local. Copiar la ruta exacta informada por
pm path; no inventarla. Si hay APK divididos, copiar base.apk y cada split a
archivos distintos. Este ejemplo es una plantilla, no un comando listo para usar:

```powershell
$installedApkPath = '/RUTA/EXACTA/INFORMADA/base.apk'
$backupApk = 'CARPETA_NUEVA/DriveHome-instalado-original.apk'
& $adbTool -s $radioSerial pull $installedApkPath $backupApk
if ($LASTEXITCODE -ne 0) { throw 'No se pudo extraer sin root; detener verificación.' }
Get-FileHash -LiteralPath $backupApk -Algorithm SHA256
& $aaptTool dump badging $backupApk
& $signTool verify --verbose --print-certs $backupApk
& $signTool verify --verbose --print-certs 'RUTA/DriveHome-v3.4.0-experimental-debug.apk'
& $signTool verify --verbose --print-certs 'RUTA/APK_EXPERIMENTAL_NUEVO.apk'
```

Comparar la huella **del certificado**, no el SHA-256 del archivo APK. El
certificado histórico recuperado es:
`cbbb8d675628c975d3f775a897e4548761b6864b326f28f046e971c07c80d080`.
La coincidencia de paquete, certificado/conjunto de firmantes, API compatible y
versionCode no inferior es condición para una actualización normal con datos.
También hay que verificar espacio y restricciones del instalador. No garantizar
éxito solo por una huella igual. En API27 no asumir soporte de rotación moderna.

Si la firma difiere, detenerse; no desinstalar ni cambiar de clave para forzar una
instalación. v3.3.0 (13) sigue siendo la última versión físicamente validada según
el usuario. Su APK y certificado aún no se recuperaron en esta computadora.

El APK raíz copiado de v3.2 tiene otra firma fd198826…; no usarlo como sustituto de
la clave histórica ni como evidencia de firma de v3.3. Mantener ambos sin cambios.

Conservar APK instalado, hashes, versión y certificado junto con fotos o una
exportación disponible de preferencias. allowBackup=false: adb backup no garantiza
recuperar favoritos y configuración privados. No usar root para extraerlos.
Verificar el respaldo leyendo nuevamente su hash y firma, conservar al menos dos
copias y probar la restauración de FUENTES desde el bundle en una carpeta nueva.

Mantener Jancar accesible, Land=93 y AppLand=46. Antes de cualquier instalación
posterior, reconciliar diferencias con el APK v3.3 recuperado y definir un plan de
retorno por HOME temporal. Un downgrade puede estar restringido; no solucionarlo
desinstalando automáticamente. Nunca modificar MCU, firmware, CANBUS, ACC o reversa.
