> Informe histórico saneado. Su estado corresponde a su fecha; consultar ESTADO_ACTUAL.md para la situación vigente. Algunos enlaces a binarios/evidencias originales son referencias al archivo local privado y no se distribuyen.

# Actualización y reversión — instrucciones futuras, NO ejecutadas

## Antes de instalar

Vehículo estacionado, autorización explícita para instalar v1.1, observar pantalla. Confirmar adb devices -l y usar exclusivamente el serial de 8227L_demo. Confirmar modelo y hardware, Jancar HOME y Land=93/AppLand=46. Si no coincide, detener. Verificar que el paquete instalado es Drive Home v1.0 y coincide su firma; no usar -d para forzar actualizaciones ajenas. Conservar los APK y las fuentes de ambas versiones. No instalar automáticamente desde este documento.

La actualización normal conserva datos y usa el mismo certificado y package. Solo cuando sea autorizada:

```powershell
$adb = 'C:\platform-tools\adb.exe'
$radio = '<IP_LOCAL>'
& $adb devices -l
& $adb -s $radio shell getprop ro.product.model
& $adb -s $radio shell getprop ro.hardware
& $adb -s $radio shell cmd package resolve-activity --brief -a android.intent.action.MAIN -c android.intent.category.HOME
& $adb -s $radio shell cat /jancar/config/ivi-launcher.json
# Establecer $apkV11 a la ruta absoluta del APK entregado; comprobar SHA256.txt.
& $adb -s $radio install -r $apkV11
```

Después abrir Drive Home desde su icono; no seleccionar HOME. Comprobar arranque, estilos mediante administración, apps, YouTube sin reproducción iniciada y accesos OEM uno por uno. GPS es opcional: tocar Activar GPS solo para comprobar autorización y estado; no cambiar el ajuste GPS del sistema ni realizar pruebas de conducción. Inicio debe seguir llevando a Jancar. No ensayar cámara, CANBUS, suspensión ni encendido en esta ronda.

## Recuperación inmediata de interfaz

```powershell
& $adb -s $radio shell am start -n com.android.launcher3/com.jancar.launcher.act.ActLauncher
```

O pulsar Inicio. Ninguna de esas acciones restaura datos de Drive Home; únicamente vuelve al HOME conocido sin cambiarlo. No se necesita detener Jancar ni cambiar HOME. Si una app externa no permite volver con Atrás, usar Inicio. Verificar visualmente escritorio original y comprobar HOME/93/46 mediante consultas. No escribir configuración de Jancar.

## Volver al binario v1.0

Una vez autorizada explícitamente la reversión, Android puede admitir `adb -s $radio install -r -d $apkV10` para este APK debuggable con firma coincidente. NO se garantiza: algunos firmwares rechazan downgrade. No se ejecutó ni validó ese downgrade. La primera recuperación fiable de interfaz es abrir Jancar; se puede dejar Drive Home sin usar mientras se evalúa el rechazo.

No desinstalar ni borrar datos automáticamente si el downgrade falla. Una instalación limpia de v1.0 exigiría autorización separada, desinstalación y pérdida de preferencias privadas de Drive Home; no está autorizada aquí. No existe copia actual de esas preferencias desde la radio, y volver al APK anterior no equivale a restaurar la configuración exacta. v1.1 mantiene el esquema de v1.0 para reducir incompatibilidad, pero el retorno de datos debe comprobarse. Los cambios de estilo/asociación afectan solo a Drive Home.

## Compilación de fuentes

JDK17, Gradle8.4, AndroidSDK plataforma34 y build-tools34.0.0. Abrir el árbol android-project, definir sdk.dir en local.properties y DRIVEHOME_DEBUG_KEYSTORE con la ruta de la misma clave debug de v1.0 (no incluida en el ZIP público). Ejecutar `gradle --offline --no-daemon assembleDebug lintDebug` si las dependencias ya están cacheadas. Sin caché, se requiere resolver dependencias oficiales. No generar otra clave para actualizar la instalación existente. El target27 es para esta unidad privada, no publicación en Play.
