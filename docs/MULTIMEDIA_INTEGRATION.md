# Integración del motor multimedia del launcher de referencia

Rama: `experimental/luna-multimedia-integration` (base: `experimental/consolidacion-funcional-20261206` @ `9506ebb`)
Checkpoint conocido previo: `5f541d6` — la rama base ya tenía commits posteriores (`9506ebb`), y esta rama se creó sobre el más reciente.

## Origen del código reutilizado

Repositorio de referencia: https://github.com/web-gdl/Laucher_8227L_JCAC10003
Licencia: **The Unlicense** (dominio público; archivo `LICENSE` del repo de referencia).
Commit de origen de referencia (main, en la fecha de integración): `e88da5330fdcb9c831ff6e53c35cba0e9c953698`.

| Archivo de referencia reutilizado | Ruta de origen | Uso en Drive Home |
|---|---|---|
| `JancarBridge.java` | `src/com/android/launcher3/jancar/` | Códigos IMedia 15/16/**17**/18/19; backoff de reconexión 1/2/5/10/30 s; callbacks 1-4 |
| `MediaState.java` | `src/com/android/launcher3/jancar/` | Tipos de fuente TYPE_* y estados 1/2/3 |
| `SessionProbe.java` | `src/com/android/launcher3/media/` | Patrón de enriquecimiento de fuentes de terceros (tipo 20) |
| `MediaWidget.java` | `src/com/android/launcher3/ui/` | Solo lógica funcional: listeners y progreso (sin UI) |

No se importan ISystem, ICar, ACC ni cámara del launcher externo. No se modifica firmware, MCU, CANBUS, paquete ni firma. Sin root.

## Archivos nuevos (esta rama)

- `app/src/main/java/com/ac8227l/drivehome/SharedMediaEngine.java` — motor único compartido por las 14 carátulas; los cambios de fuente son eventos de recuperación (corrige el bloqueo tras abrir Radio FM).
- `app/src/main/java/com/ac8227l/drivehome/MediaSourceTracker.java` — detección automática de fuente (tipo activo IMedia).
- `app/src/main/java/com/ac8227l/drivehome/MediaSourceCommandEngine.java` — política de comandos: toggle 17 para Radio FM/Bluetooth A2DP y estado desconocido; 15/16 para música con estado publicado; 18/19 para anterior/siguiente; backoff 1/2/5/10/30 s.
- `app/src/main/java/com/ac8227l/drivehome/MediaEventReception.java` — recepción de eventos de metadatos (título/artista/índice) y progreso (estado/posición/duración).
- `tests/SharedMediaEngineTest.java` — 14 comprobaciones JVM.

## Pruebas ejecutadas (reales, JVM)

`javac` + `java` sobre un stub mínimo de `android.media.session.PlaybackState` (mismo estilo que `tests/SpeedValueTest.java`).

Resultado:

```
MEDIA_ENGINE_TESTS_OK (14 checks; no vehicle hardware tested)
```

Cobertura: recepción de eventos (1 y 2), cambio de fuente FM (recuperación de comandos), reconexión (lockout + backoff), códigos de comandos (15/16/17/18/19), fuentes no controlables y fanout de listeners.

**Declaración de capacidad:** no se compiló el APK completo (sin SDK Android ni acceso a red en el entorno de integración); las pruebas cubren la lógica pura del motor, no el hardware del vehículo.

## Pendientes para Codex

1. Conectar `SharedMediaEngine` al `JancarBinderTransport` existente: añadir el código **17** a la whitelist de `send()` (hoy solo 15/16/18/19) y a `JancarContract.writeRequest` (ya acepta 17 en la lista de códigos sin carga, pero falta en `send`).
2. Publicar los eventos del transporte hacia `SharedMediaEngine.onEvent(...)` y sustituir el bloqueo permanente por `onTransportFailure()` + reconexión con el backoff documentado.
3. Verificación ADB en el vehículo: identificar el paquete/actividad de la app de **música Bluetooth** (distinta de la app de llamadas/conexiones) — pendiente; no se inventó ningún nombre.
4. Verificación en coche: abrir Radio FM → los controles deben seguir respondiendo (el cambio de fuente ahora es recuperación, no fallo).
5. Cablear las 14 carátulas al único `SharedMediaEngine` (suscripción como listeners; sin tocar layouts ni GPS).
