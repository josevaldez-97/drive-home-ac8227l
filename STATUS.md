# Estado actual y continuidad

## Jancar Functional Lab v0.2.0 - 2026-12-04

Solo rama experimental del laboratorio. Diagnostico IMedia de lectura con activacion explicita, callbacks, timeout y exportacion saneada; silencio/restauracion STREAM_MUSIC. 64 ejecuciones correctas y lint sin incidencias. Entrega USB para validacion futura, sin ADB ni instalacion. [Detalles](lab/docs/V02_IMPLEMENTATION.md). Sin cambios a v3.6/v3.7/main.

## Laboratorio Jancar independiente ? 2026-12-04

[Proyecto separado](lab/README.md), dos skins propias, variantes aisladas y cat?logo saneado. Build/lint correctos;43 pruebas sin fallos. Sin ADB/instalaci?n ni cambios a v3.6 o integraci?n v3.7.

## Investigación estática adicional — 4 de diciembre de 2026

Se publicó una [continuación técnica con Craft Anything](docs/research/jancar/CRAFT_ANYTHING_2026-12-04.md) basada en los cinco originales verificados. Incluye prueba MCP local, contraste DEX/JADX y límites pendientes. Esta actualización no cambia el estado instalado histórico descrito abajo ni modifica Drive Home v3.6. No se consultó ni operó la radio.

Actualizado el **24 de noviembre de 2026**, America/Asuncion.

| Elemento | Última comprobación |
|---|---|
| Dispositivo | `8227L_demo`, hardware `ac8227l`, ADB estado `device` |
| Aplicación instalada | `com.ac8227l.drivehome`, `3.2.0-experimental`, versionCode 11 |
| HOME resuelto | `com.ac8227l.drivehome/.MainActivity` |
| Actividad en primer plano | `com.ac8227l.drivehome/.MainActivity` |
| Jancar | Instalado en `/system/priv-app/ivi-launcher/ivi-launcher.apk`; proceso activo |
| Configuración original | `/jancar/config/ivi-launcher.json`: `Land=93`, `AppLand=46` |
| Memoria de Drive Home | PSS 43.473 KiB, aproximadamente 42,45 MiB; muestra puntual |
| ADB | Desconectado después de la consulta |

El usuario informa que v3.2 funciona como launcher principal. La consulta actual confirma versión, primer plano, resolución HOME y conservación de Jancar; no es una prueba completa de todas las funciones.

**Antecedente importante:** durante la instalación de octubre, HOME resolvía al selector de Android. Ahora resuelve directamente a Drive Home. Esta tarea no cambió preferencias HOME ni abrió aplicaciones: solo consultó el estado que el usuario ya había configurado.

## Avances comprobados anteriormente

- v3.1 fue confirmada estable por el usuario.
- v3.2 se actualizó con el mismo paquete y certificado, conservando datos y preferencias.
- Los seis diseños A–F se mostraron correctamente y con fluidez según el usuario.
- Radio FM abrió desde Drive Home, conservó audio normal y regresó mediante Atrás.
- Música abrió y reprodujo una canción USB iniciada manualmente; Atrás devolvió Drive Home.
- El usuario confirmó continuidad de la música con el diagnóstico abierto.
- El GPS fue confirmado funcional por el usuario en etapas anteriores. La lectura estacionada de 0 km/h no demuestra precisión en marcha.

## Resultados que siguen pendientes

- Lectura final de título, artista, estado y carátula después del acceso especial de sesiones v3.2.
- Confirmación de la concesión actual del acceso a notificaciones. Se autorizó prepararlo y guiar su activación manual, pero eso no demuestra una concesión del sistema.
- Estado real del módulo Bluetooth Jancar: la pila Android figuraba apagada en una lectura anterior y puede ser distinta.
- Independencia de las aplicaciones OEM respecto de Jancar. No se detuvo Jancar para ensayarla.
- Recuperación de Land/AppLand por shell si Jancar queda inutilizable.
- Botón físico HOME, suspensión, encendido, cámara, CANBUS y MCU: no comprobados en esta consulta.

## Cómo retomar sin repetir el historial

1. Leer este archivo, `AGENTS.md` y la ficha técnica de la radio.
2. Consultar el mapa Jancar y elegir una tarea del ROADMAP.
3. Trabajar localmente cuando no sea necesaria la radio.
4. Registrar versión, cambio, pruebas, evidencia y pendientes en AVANCES y CHANGELOG.
5. Mantener paquete, certificado y preferencias. Instalar únicamente con autorización del APK concreto.

## Consolidación y respaldo remoto

El 24/11/2026 se confirmó el push inicial de la historia saneada a `josevaldez-97/drive-home-ac8227l`, que continúa privado. Se verificaron `main` en `cfe9cb7daf7c657a85fecf5c906ac69279616dd1`, las tres etiquetas experimentales y la disponibilidad de los documentos maestros. El commit documental posterior registra ese resultado; no es una nueva versión funcional.

Se conservaron 71 informes históricos saneados, un inventario histórico de 115 paquetes y 29 componentes OEM. No constituyen una nueva lectura de aplicaciones instaladas. Esta operación no ejecutó ADB, instaló APK ni cambió código funcional.

Los historiales originales completos permanecen en dos bundles privados verificados. La copia transferida conserva la historia saneada y su correspondencia de hashes. Los 71 recursos gráficos con derechos pendientes siguen excluidos también de los commits históricos; la recuperación local está documentada en README.

Pendientes: licencia del código propio, derechos de recursos, compilación reproducible y pruebas funcionales indicadas arriba. El respaldo remoto de la copia saneada queda confirmado; los recursos y respaldos privados locales no forman parte de ese respaldo.
