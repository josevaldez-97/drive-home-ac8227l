# Validacion historica v0.1

Entrega actual: [validacion v0.2](V02_VALIDATION.md) y [resultados actuales](TEST_RESULTS.json), 64 ejecuciones sin fallos. Los conteos de 43 corresponden al commit base 2a0483f.

Build historico v0.1 correcto: simulatorDebug, deviceDebug y deviceRelease sin firmar. lintDeviceDebug sin incidencias.43 ejecuciones (29 metodos distintos compartidos),0 fallos/errores.

Pruebas: parser/acciones cerradas, unidades/metadatos, mascara MediaSession, seleccion explicita, denegacion, actividades protegidas, rango de volumen y recuperacion.8 ciclos de lifecycle y 16 cambios de skin conservan1 listener y jerarquias acotadas. Variante device comprueba ausencia del backend simulado.

10 capturas Android Canvas/Robolectric API27 graficos nativos; no emulador ni autoradio. Dialogos combinan contenido/decor reales y omiten indicadores de scroll no adjuntos por limitacion de Robolectric. Fondo adicional propio generado Canvas.

Heap y tiempos de dibujo/PNG del JVM, no PSS/FPS Android ni prueba de ausencia de fugas. Buffer captura2.457.600 bytes reciclado. Sin emulador compatible instalado ni ejecucion ARMv7/audio real.

| Funcion | Device | Simulador |
|---|---|---|
| Musica | MediaSession, permiso/seleccion manual | Fixtures explicitos |
| Radio | Abre app accesible; controles propios deshabilitados | Preset/paso/busqueda distintos, algoritmo ficticio |
| A2DP | Solo sesion publicada; fuente ambigua OTHER | Fixture |
| Volumen | STREAM_MUSIC con lectura posterior; no maestro/FM | Rango ficticio0-15 |
| Bluetooth | Lanzamiento validado, sin llamadas/emparejar | Fixture |
| AudioSettings | Actividad exportada/permiso disponible | Adaptador OEM simulado deshabilitado |
| Brillo | Ventana propia nocturna, sin ajuste global | Igual |

Manifest: MODIFY_AUDIO_SETTINGS y servicio protegido BIND_NOTIFICATION_LISTENER_SERVICE. Sin INTERNET/sharedUID/HOME/WRITE_SETTINGS/almacenamiento/contactos/telefono. Acceso notificaciones manual; servicio no procesa/guarda notificaciones. Sin Binder/JNI OEM ni claves plataforma.
