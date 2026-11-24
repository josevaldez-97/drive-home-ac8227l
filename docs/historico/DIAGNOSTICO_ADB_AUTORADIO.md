> Informe histórico saneado. Su estado corresponde a su fecha; consultar ESTADO_ACTUAL.md para la situación vigente. Algunos enlaces a binarios/evidencias originales son referencias al archivo local privado y no se distribuyen.

# Diagnóstico ADB — autoradio AC8227L

Fecha: 22 de octubre de 2026, America/Asuncion.

## Resultado

Conexión ADB por Wi-Fi conseguida. La IP fue proporcionada por la persona usuaria; el puerto TCP 5555 aceptó la conexión y ADB mostró estado `device`, producto `full_8227L_demo`, modelo y dispositivo `8227L_demo`. No apareció una solicitud de autorización pendiente. Esto confirma acceso ADB operativo; no demuestra que el servicio de red exija autenticación.

USB: Windows no enumeró interfaces Android ADB ni dispositivos USB atribuibles a la autoradio durante la prueba. Se observaron concentradores, controladores y cámara integrada. La clase AndroidUsbDeviceClass estaba vacía. Dos dispositivos ACPI con error 28 no corresponden a dispositivos USB de la radio. No se verificó físicamente el cableado: este resultado no prueba que la radio carezca de función USB de dispositivo.

## Red y herramientas

- ADB no estaba en PATH. Se encontró en `C:\platform-tools\adb.exe`.
- Android Debug Bridge 1.0.41, Platform Tools 37.0.1-15733141; Windows 10.0.26100 según ADB.
- Wi-Fi Realtek RTL8188EE, índice 20, subred privada <IP_LOCAL>/24, máscara 255.255.255.0. PC: 192.168.100.xxx; puerta de enlace: <IP_LOCAL>. IP exacta de la radio omitida de esta copia compartible.
- Ethernet Realtek y dos adaptadores virtuales Wi-Fi Direct: desconectados. Loopback presente.
- No se incluyen SSID, MAC, IPv6 públicas, nombres personales ni identificadores USB individuales.
- `ipconfig` y `route print -4` permitieron determinar la red. Consultas Get-Net* mediante CIM fallaron por acceso al recurso; `arp -a` falló con “El parámetro no es correcto”. Las alternativas netsh de vecinos no estaban disponibles.
- `adb mdns services` no devolvió servicios; eso no excluye ADB tradicional en TCP 5555.
- No hubo barrido de subred ni pruebas contra otros equipos. Se probó únicamente TCP 5555 de la dirección indicada por la persona usuaria y después `adb connect` a ese destino.
- El servidor ADB falló inicialmente dentro del entorno restringido. Después de concederse permiso de red inició correctamente. Entre invocaciones del entorno volvió a iniciarse y perdió la conexión previa; se reconectó al mismo destino antes de las consultas exitosas. No se reinició Android.

## Evidencia del sistema

| Consulta | Resultado |
|---|---|
| ro.build.version.release | 12 |
| ro.build.version.sdk | 27 |
| ro.product.model | 8227L_demo |
| ro.hardware | ac8227l |
| ro.build.fingerprint | alps/full_evb3561sv_w_65_m0/evb3561sv_w_65_m0:6.0/MRA58K/1721273181:userdebug/release-keys |
| /proc/cpuinfo | 4 procesadores, ARMv7, implementer 0x41, part 0xc07, Hardware AC8227L |
| uname -m | armv7l |
| ABI | armeabi-v7a,armeabi |
| Kernel | Linux 3.18.79+, compilado el 18 de julio de 2024 |
| /proc/meminfo | MemTotal 2097152 kB; MemAvailable 1159708 kB en esa captura |
| SwapTotal | 1048572 kB; no equivale a RAM física |
| wm size | Physical size: 1024x600 |

### Interpretación y límites

CPU: cuatro núcleos ARM de 32 bits. El identificador 0xc07 corresponde a Cortex-A7. El kernel y la ABI concuerdan con ARMv7. La plataforma AC8227L está respaldada por cpuinfo y propiedades, aunque no se inspeccionó el chip físicamente.

RAM: meminfo informa exactamente 2 GiB. Como contraste, zoneinfo informa 183808 + 328448 páginas presentes y 170798 + 328448 administradas; con páginas de 4 KiB equivalen a unos 2001 MiB presentes y 1950 MiB administrados. Esto respalda aproximadamente 2 GiB y muestra que MemTotal no coincide exactamente con la memoria administrada. No se realizó una prueba de escritura de memoria ni una validación física; el kernel también puede estar modificado.

Android: los tres identificadores son incompatibles entre sí. API 27 corresponde oficialmente a Android 8.1; Android 12 corresponde a API 31, mientras que la huella contiene Android 6.0/MRA58K. Son indicios de propiedades alteradas o heredadas. No se certifica Android 12, ni se afirma que la versión real sea definitivamente 8.1 o 6.0 sin analizar el framework. La fecha de compilación del kernel no demuestra una versión moderna de Android.

### Almacenamiento

`/sys/block/mmcblk0/size`: 61079552 sectores de 512 bytes, equivalentes a 31.273 GB decimales o 29.125 GiB de capacidad direccionable. Compatible con la clase comercial de 32 GB; no se probó toda la capacidad mediante escrituras.

| Montaje | Tamaño | Usado | Disponible |
|---|---:|---:|---:|
| /system | 1.4G | 1.3G | 89M |
| /vendor | 496M | 414M | 72M |
| /data | 26G | 8.1G | 18G |
| /cache | 232M | 716K | 224M |
| /jancar | 496M | 11M | 475M |

`/storage/emulated` corresponde a /data/media: no es almacenamiento adicional. /system tenía 94% de uso; no se modificó ni limpió.

## Información aportada, sin verificación independiente

Firmware JCAC10003-0C2-V1.1.30R5-240718_1125-AA-C0; MCU JCMM30-0-2024.06.09_23:12; pantalla comercial de 9 pulgadas; AIDA64 se cierra al abrirse. No se reprodujo el cierre ni se determinó su causa. Una incompatibilidad con el sistema es una hipótesis, no un diagnóstico demostrado.

## Seguridad y próximos pasos

Se ejecutaron consultas de propiedades, cpuinfo, meminfo, df, resolución, ABI, arquitectura, versión del kernel, tamaño del bloque y zoneinfo. No se instalaron aplicaciones ni controladores, no se cambió configuración Android, no se usó root, adb tcpip, remount, reinicio, flasheo ni cambios de paquetes, MCU o CANBUS. No se alteraron funciones del vehículo. No se reutilizaron direcciones, scripts ni configuraciones de XQ4.

La conexión Wi-Fi ya permite diagnóstico y no requiere una prueba USB para este objetivo. Si se desea investigar USB después, primero identificar mediante documentación del fabricante el puerto de servicio/OTG y su cableado eléctrico. No conectar un cable USB-A macho a USB-A macho con la compatibilidad sin confirmar. Con un puerto de dispositivo y cable compatibles, comparar la enumeración de Windows antes y después y aceptar la autorización RSA en la radio únicamente si aparece durante esa conexión prevista.

Para aclarar la versión real, la próxima prueba sería un análisis de solo lectura de componentes del framework. Para AIDA64, revisar registros limitados al fallo puede aportar evidencia; no se abrió ni instaló la app en esta sesión. No es necesario modificar ajustes ni reiniciar para conservar los resultados obtenidos.

## Referencias

- [ADB, documentación oficial](https://developer.android.com/tools/adb)
- [Versiones Android y API, AOSP](https://source.android.com/docs/setup/reference/build-numbers)
- [Cortex-A7, manual técnico de Arm](https://documentation-service.arm.com/static/602cf701083323480d479d18)
