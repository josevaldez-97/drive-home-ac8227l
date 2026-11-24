# Ficha persistente de la autoradio

Datos de esta unidad concreta. Sirven para desarrollar sin volver a recopilar el diagnóstico general. No generalizar a otras radios anunciadas como 8227L. Las direcciones de red y demás identificadores privados permanecen fuera del repositorio.

| Campo | Dato y alcance |
|---|---|
| Modelo/producto | `8227L_demo` / `full_8227L_demo`; reconfirmado por ADB |
| Plataforma | AC8227L; `ro.hardware=ac8227l`, consistente con cpuinfo |
| CPU | Cuatro núcleos ARMv7; implementer 0x41, part 0xc07, consistente con Cortex-A7 |
| ABI | `armeabi-v7a,armeabi`; `uname -m=armv7l`; 32 bits |
| Pantalla | 1024×600 horizontal; tamaño comercial de 9 pulgadas aportado por el usuario |
| RAM | Aproximadamente 2 GiB; meminfo informa 2.097.152 kB y zoneinfo respalda ese orden de capacidad |
| Flash | Clase comercial de 32 GB; bloque direccionable de 29,125 GiB; sin prueba destructiva de capacidad |
| Android más probable | Familia Android 8.x, probablemente 8.1/API 27; confianza media-alta |
| Propiedades contradictorias | release 12, SDK 27 y fingerprint heredada de Android 6.0/MRA58K; no certificar Android 12 |
| Kernel observado | Linux 3.18.79+, compilado el 18/07/2024; su fecha no demuestra una versión moderna de Android |
| Firmware aportado | `JCAC10003-0C2-V1.1.30R5-240718_1125-AA-C0` |
| MCU aportada | `JCMM30-0-2024.06.09_23:12` |
| Jancar | `com.android.launcher3`, versión `2.0.AllInOne.20240717-152709`, code 2020 en la auditoría |
| Actividad Jancar | `com.android.launcher3/com.jancar.launcher.act.ActLauncher` |
| Configuración sana | `/jancar/config/ivi-launcher.json`: Land 93 / AppLand 46, reconfirmado el 24/11/2026 |

## Almacenamiento

El **97 % ocupado correspondía al USB externo `/storage/udisk2`**: unos 29 G totales, 28 G usados y 1,1 G libres. No era la RAM ni el almacenamiento interno. En aquella lectura, `/data` tenía aproximadamente 26 G totales y 18 G disponibles.

`/storage/emulated` comparte `/data/media`: no sumar su capacidad dos veces. `/system` y `/vendor` son particiones del sistema; su ocupación alta no autoriza una limpieza. Estas cifras son históricas, no una consulta actual del espacio libre.

## Conectividad

Wi-Fi ADB por TCP 5555 funciona. Confirmar la IP actual, el estado `device`, modelo y hardware antes de consultar; usar siempre un identificador ADB explícito. No escanear otras direcciones ni ejecutar `adb tcpip`, root o reinicios. En este entorno, una invocación nueva puede perder la conexión anterior y necesitar reconexión al mismo destino autorizado.

La prueba USB inicial no enumeró una interfaz ADB atribuible a la radio. No se confirmó OTG ni compatibilidad eléctrica. No conectar USB-A macho a USB-A macho sin documentación del puerto.

## Componentes que se deben conservar

Jancar; `com.jancar.services`; Radio FM, Música y Bluetooth originales; `com.jancar.btservice`; `com.android.bluetooth`; `com.autochips.backcarapp`; `com.can.activity`; `com.jancar.steeringwheelkeys`; `com.jancar.audiosettings`; proveedores de ubicación, reposo, almacenamiento, Settings y SystemUI. El grafo completo de dependencias no está demostrado: no eliminar paquetes por su nombre.

No probar HOME ocultos. Los identificadores internos Home 20/23/26/35 no equivalen a posiciones del selector ni a valores Land. Se observaron 266 HOME internos y aproximadamente 55 entradas visibles, sin correspondencia completa acreditada. Falta una recuperación independiente de la interfaz.
