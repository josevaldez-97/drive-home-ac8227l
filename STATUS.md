# Estado actual y continuidad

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

## Consolidación documental actual

No se ejecutó ADB ni se modificó la app durante esta consolidación. Las lecturas del 24/11/2026 son evidencia de la tarea anterior. Se preparó un commit local; no se hizo push. Las imágenes con derechos pendientes están excluidas de toda la historia candidata. La compilación desde GitHub requiere recuperar esos recursos privados y revisar las rutas Gradle.

## Base de conocimiento consolidada

Se conservaron los 71 informes hist?ricos saneados y se extrajeron de registros existentes 115 paquetes y 29 componentes OEM. Los inventarios son hist?ricos, no una nueva lectura de apps instaladas. El c?digo funcional no cambi?. El historial original completo permanece en dos bundles privados verificados; la copia candidata conserva una historia saneada y su correspondencia de hashes.

Estado de entrega: commit local en main y tres etiquetas verificadas; no push y sin respaldo remoto de esta consolidaci?n. Quedan revisi?n del usuario, autorizaci?n nueva para subir, decisi?n de licencia propia, derechos de recursos y compilaci?n reproducible. La existencia del repositorio privado de destino no acredita que contenga estos archivos.
