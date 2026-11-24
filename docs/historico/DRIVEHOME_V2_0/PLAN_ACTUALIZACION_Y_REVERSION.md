> Informe histórico saneado. Su estado corresponde a su fecha; consultar ESTADO_ACTUAL.md para la situación vigente. Algunos enlaces a binarios/evidencias originales son referencias al archivo local privado y no se distribuyen.

# Actualización y reversión — pendientes de aprobación

**No se instaló v2.0.** Primero revisar GALERIA_COMPARACION.html, aceptar diferencias y autorizar la prueba. Se conserva v1.1 instalada y Jancar como HOME según último registro; los APK/fuentes anteriores están respaldados.

## Prueba futura

Vehículo estacionado y pantalla observable. Confirmar adb devices -l: 8227L_demo; usar serial explícito <IP_LOCAL>; comprobar ro.hardware=ac8227l, versión de Drive Home, firma instalada y Jancar HOME/93/46. Si no coincide, detener. Verificar SHA256.txt. Actualizar solo com.ac8227l.drivehome con install -r; si exige desinstalar/borrar datos, detener.

Comandos propuestos, NO ejecutados:

```powershell
$adb='C:\platform-tools\adb.exe'
$radio='<IP_LOCAL>'
& $adb devices -l
& $adb -s $radio shell getprop ro.product.model
& $adb -s $radio shell getprop ro.hardware
& $adb -s $radio shell cmd package resolve-activity --brief -a android.intent.action.MAIN -c android.intent.category.HOME
& $adb -s $radio shell cat /jancar/config/ivi-launcher.json
# Definir $apkV20 con la ruta absoluta entregada, comprobar hash y autorización.
& $adb -s $radio install -r $apkV20
```

Abrir como app normal, probar estilos con el selector real, Apps y Atrás. Priorizar FM y regreso a Drive Home, porque v1.1 mostró pantalla negra. Después Música, BT y YouTube sin llamadas/Play; verificar cada UI y retorno. No ejecutar coordenadas de capturas antiguas. No activar GPS por esta instrucción: requiere decisión propia del usuario; basta revisar estado detenido/proveedor y permiso conservado. No cámara, conducción, suspensión, reinicios o cambios HOME. Ante pantalla negra/fallo grave, detener y recuperar Jancar.

## Recuperación inmediata

```powershell
& $adb -s $radio shell am start -n com.android.launcher3/com.jancar.launcher.act.ActLauncher
```

O pulsar Inicio. Confirmar visualmente Jancar y leer HOME/93/46. No se necesitan root, reinicio, force-stop OEM o escrituras de configuración. Esa es la recuperación de interfaz; no equivale a volver al APK anterior.

## Binario anterior y datos

El APK v1.1 firmado está en RESPALDO_V1_1. Un downgrade autorizado `adb -s $radio install -r -d $apkV11` puede funcionar por tratarse de APK debug con misma firma, pero el firmware puede rechazarlo; no fue probado. No desinstalar ni borrar datos para forzarlo. Ante rechazo, dejar Jancar visible y Drive Home sin usar hasta nueva decisión. Preferencias drivehome/launcher_config_v1 conservan claves y asociaciones; v1.1 no conoce cuatro estilos nuevos y mostrará CarPlay si encuentra uno de ellos. Antes de revertir, elegir CarPlay o Dashboard si la UI sigue accesible. No existe copia actual de preferencias privadas desde el dispositivo: se conserva la configuración mediante actualización normal, sin afirmar restauración exacta de datos.

## Compilar

Fuentes completas en ZIP: JDK17, Gradle8.4, AndroidSDK plataforma34/build-tools34.0.0. Crear local.properties con sdk.dir; definir DRIVEHOME_DEBUG_KEYSTORE con la clave debug original, no incluida en la entrega. `gradle assembleDebug lintDebug testDebugUnitTest`. Dependencias de prueba Robolectric4.12.2/JUnit4.13.2; pueden requerir descarga oficial inicial. Se usan cachés del proyecto y no se instala nada en Android para las capturas. No generar una firma distinta para actualizar la instalación existente.
