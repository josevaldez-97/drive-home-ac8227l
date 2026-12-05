# IMedia real experimental — 2026-12-05

Base: `a6183b9`,218 pruebas. Rama de trabajo:
`experimental/drivehome-v40-jancar-imedia`. No modifica main ni reemplaza Jancar.

## Activación manual

En una instalación autorizada para pruebas: **Ajustes → Multimedia → Activar
IMedia Jancar experimental → Activar**. Inicialmente está desactivado. La opción
se conserva en `oem_integration_v32/jancar_imedia_enabled`; no concede permisos
Android ni modifica componentes OEM. Desmarcarla cancela operaciones pendientes,
solicita retirar el callback6 y libera el enlace; si el servidor no responde,
el listener local se desacopla igualmente. Al pausar HOME se libera el enlace; al
volver se consulta nuevamente, sin reproducir ni reenviar órdenes automáticamente.

Esta APK mantiene **NO-ACTUALIZAR**: falta reconciliar la v3.6 auténtica instalada.
No se instaló en la radio desde esta PC. La disponibilidad del transporte no
equivale a aprobación para actualizar ni a validación física de su firmware.

## Implementación funcional

`JancarImediaProvider` es un cliente ordinario separado de los proveedores
históricos en cuarentena. Resuelve un único servicio de `com.jancar.services`
con acción `com.jancar.services.action.media`, comprueba exportación/estado y
permiso declarado, y realiza un enlace explícito mediante `bindService`.
No inicia el servicio main del fabricante ni se conecta a ISystem o ICar.

En trabajador IPC: descriptor IMedia, registro5, consulta de fuente7 y solicitud22.
Solo después se habilitan órdenes para fuentes conocidas: Música0, Radio1, A2DP7
y terceros20. No se inventan capacidades para vídeo2 o tipos desconocidos.
Cada orden vuelve a consultar7 y valida identidad local de la ruta y consentimiento:
play15, pause16, anterior18, siguiente19. No se utiliza toggle17 para adivinar estado.
Se solicita22 tras enviar para recibir la respuesta real de reproducción.
Una orden aceptada por Binder no demuestra por sí sola un cambio audible.

Los callbacks1/2 usan el parser previo, dimensiones/datos acotados y tokens
verificados. Título, artista, portada y estado vienen del servicio. En Radio se
muestra frecuencia/nombre únicamente si llegan en sus campos publicados: no se
deducen de números de índice ni se inventa una frecuencia predeterminada.
Al cambiar de fuente o perder el servicio se descartan los datos de la anterior.
Posición/duración de IMedia conservan unidades sin confirmar y no se mezclan con
milisegundos Android ni se fabrica una barra de progreso.

`MediaCoordinator` elige una sola ruta: OEM para fuentes OEM; para tipo20 prefiere
una sesión Android inequívoca si existe y está autorizada. También hay selección
manual de proveedor/sesión. Un fallo no reenvía el comando a otro proveedor.
MediaSession sigue usando el acceso manual a notificaciones y el consentimiento
separado de controles Android; incluye YouTube cuando publica una sesión compatible.

G y los adaptadores universales muestran estado y controles del mismo coordinador.
Tocar título/portada/detalles abre el componente público original de Música/FM/BT
o el paquete real de la sesión Android. Tipo20 sin paquete identificado abre el
panel para elegir: no se asigna automáticamente a YouTube ni otra aplicación.
Volumen/silencio usan STREAM_MUSIC con lectura posterior, límites y estado fijo
o restringido. No se afirma control del amplificador OEM/MCU si ese firmware no
vincula su volumen al flujo Android.

## Rechazos y ciclo de vida

Se informa servicio ausente/ambiguo/no exportado, permiso concreto faltante,
bind rechazado, enlace nulo, descriptor/operación de handshake rechazada,
SecurityException/RemoteException, cambio de fuente, cola llena, desconexión
y tiempo agotado. El mensaje distingue rechazo de identidad/permisos de una
causa todavía desconocida; no concluye que necesita otra firma por un bind fallido.
El diagnóstico exportado no incluye metadatos musicales ni excepciones con datos
personales. El estado del proveedor real está disponible desde Multimedia/Diagnóstico.

IPC de medios en un único trabajador compartido con cola limitada, callbacks
acotados y vigilancia de4s (enlace inicial8s). No se ejecutan transacciones
síncronas en la UI. Ante bloqueo no se reenvían órdenes; se desconecta y se
desacopla el listener de la actividad aunque la llamada remota tarde en volver.
Muerte/desconexión permite reintentos1/2/5/10/30s; rechazo de permisos/protocolo o
timeout requiere actualizar manualmente o volver a entrar. Consulta periódica5s
solo mientras visible, además de los callbacks; sin servicio persistente propio.

La interfaz no ofrece una orden atómica «actuar solo si la fuente sigue siendoX»:
la consulta7 previa reduce la carrera, pero el servidor podría cambiar de fuente
entre esa consulta y la orden. Debe comprobarse físicamente con cambios rápidos.
No se eluden permisos, no root, UID system, cambio de firma, ACC, cámara, CANBUS,
MCU ni modificación de firmware/servicios Jancar.

## Referencias y comprobación física

Se reutiliza el contrato auditado en `../continuity-v35/JANCAR_CONTRACT.md` y el
transporte previo. Referencia funcional:
[JancarBridge e88da533](https://github.com/web-gdl/Laucher_8227L_JCAC10003/blob/e88da5330fdcb9c831ff6e53c35cba0e9c953698/src/com/android/launcher3/jancar/JancarBridge.java),
Unlicense; enlace normal según [Context.bindService](https://developer.android.com/reference/android/content/Context#bindService(android.content.Intent,%20android.content.ServiceConnection,%20int)).
No se copiaron claves ni se ejecutaron scripts de la referencia.

Tras resolver reconciliación y autorizar instalación: estacionado, activar opción,
anotar enlace/contrato/fuente, abrir Música USB original e iniciar pista manualmente.
Volver y probar play/pause/anterior/siguiente, metadatos y apertura al tocar.
Repetir A2DP y FM, cambiar rápido de fuente y volver desde apps; probar YouTube
con acceso Android autorizado. Verificar volumen leído frente al efecto audible.
Desactivar opción, pausar/reanudar y verificar liberación/reconsulta. Conservar
APK/datos de recuperación; no desinstalar la versión actual para forzar actualización.

## Entrega comprobada

Fuente definitiva: `848e9e317c457f211b8770b1c3ef2abf89f99363`.
Compilación, suite completa y lint: correctos en3min23s.236 pruebas/27 suites,
0 fallos/errores/omitidas;18 pruebas añadidas sobre la base218.
Incluyen los cuatro comandos para0/1/7, cambios de fuente, denegaciones, timeout,
cancelación/reconexión, callbacks, activación manual, G/H, apertura de Música,
volumen/silencio y sesión Android de YouTube sin doble despacho.
Lint:0 errores/111 advertencias;3 nuevas SetTextI18n de textos funcionales,
sin nuevas advertencias de permisos/API/ciclo de vida. Evidencia en `imedia/`.

Código21, `4.0.0-experimental-imedia.1`, paquete histórico, min/target27 y compile34.
Certificado histórico SHA-256 verificado:
`cbbb8d675628c975d3f775a897e4548761b6864b326f28f046e971c07c80d080`.
71 recursos originales coincidentes; las71 entradas fuera de DEX/manifiesto del
APK anterior son idénticas. ConfigStore, formatos de respaldo, manifiesto y SQLite
no se modificaron; `drivehome_vehicle_v37.db` continúa en esquema1. No se afirma
una migración comprobada desde la v3.6 auténtica todavía ausente.

APK: `DriveHome-v4.0.0-IMedia-code21-NO-ACTUALIZAR.apk`,3669384bytes.
SHA-256: `82ff810cbe7b5d9614c251dd0ab033aa8c96c66d2f1a4819a554e67663a22073`.
Las capturas G/H son vistas nativas con un endpoint Binder de prueba local,
marcadas como fixture API27. No demuestran funcionamiento físico en la autoradio.
