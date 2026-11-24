> Informe histórico saneado. Su estado corresponde a su fecha; consultar ESTADO_ACTUAL.md para la situación vigente. Algunos enlaces a binarios/evidencias originales son referencias al archivo local privado y no se distribuyen.

# Prueba real de Drive Home v1.1 — AC8227L

## Resultado de la sesión

**Actualización realizada; aceptación funcional parcial. Pruebas detenidas por pantalla negra al volver desde FM. Jancar recuperado y verificado.**

| Prueba | Resultado real |
|---|---|
| Actualización conservando datos | Success, misma firma; firstInstallTime conservado y diseño anterior persistido |
| CarPlay | WebView renderiza; captura real guardada |
| Cambio real a Dashboard | Correcto, sin abrir FM durante este cambio |
| Dashboard | WebView renderiza; captura real guardada |
| Cajón | Iconos originales y swipe a página 2 comprobados |
| FM desde botón de Drive Home | Actividad OEM e interfaz correctas; audio normal confirmado por el usuario |
| Retorno FM → Drive Home | Fallo visual: captura negra debajo de barra OEM. Se detuvieron pruebas relacionadas |
| Música | No probada: el toque fue cancelado por comprobación de foco antes de enviar input |
| Bluetooth | No probado en esta sesión |
| YouTube oficial | No probado en esta sesión; no se inició reproducción |
| Android Settings | No probado en esta sesión |
| GPS | Solo lectura: proveedores gps,network habilitados. Lectura de Drive Home no activada |
| Recuperación | Jancar visible, HOME original, Land=93/AppLand=46; PID 1197 conservado |

No se declara que FM, Música y Bluetooth conservaron todas sus funciones: el alcance comprobado de FM incluye apertura, interfaz y audio normal confirmado por el usuario. El usuario confirmó audio normal de FM; las otras aperturas se omitieron tras el fallo. Las pruebas positivas de sesiones anteriores no se presentan como validaciones nuevas de v1.1.

## Incidencia que detuvo la secuencia

Después de FM, se abrió de forma explícita com.ac8227l.drivehome/.MainActivity, únicamente para el retorno controlado. La captura 07_RETORNO_DESDE_FM.png muestra contenido negro y barra OEM superior. El registro de ese instante todavía mostraba la actividad Drive Home reanudada y PID 28844. En el intento siguiente, la comprobación previa de foco ya no encontró Drive Home; lanzó la excepción «No tocar: Drive Home no tiene foco» **antes de enviar el toque de Música**. No se registró la actividad exacta que tomó el foco y no se atribuye el cambio a una causa no demostrada.

Se regresó inmediatamente a Jancar y no se intentó reiniciar, detener ni reinstalar Drive Home. El registro de errores limitado al PID 28844 contiene dos mensajes EGL __egl_platform_cancel_buffers; no hay AndroidRuntime/FATAL en esa muestra, pero no se afirma ausencia absoluta de fallos. El PID de Drive Home se mantuvo en el cierre. No se observó un ciclo de procesos reiniciándose; eso tampoco valida el retorno visual fallido.

Recomendación prioritaria para trabajo posterior: investigar de forma acotada el ciclo de pausa/reanudación y renderizado WebView al volver de una actividad OEM, con trazas de foco/lifecycle y sin cambiar ajustes gráficos del firmware. Primero corregir y volver a probar el retorno FM → Drive Home; después continuar Música, Bluetooth, YouTube y Settings. No se aplicó ninguna corrección adicional durante esta prueba.

## Alcance y estado

Actualización autorizada exclusivamente de com.ac8227l.drivehome, de 1.0.0/code2 a 1.1.0/code3. Vehículo estacionado según autorización del usuario. Identidad ADB verificada repetidamente: 8227L_demo / ac8227l, siempre con serial explícito. No se consultaron otros dispositivos.

La instalación `adb install -r` devolvió Success y conservó firstInstallTime=2026-10-23 18:38:51. Dashboard apareció al primer arranque, por lo que se conservó la selección de estilo anterior. No se desinstaló ni se borraron datos; no se cambió HOME ni se configuró autoarranque.

APK instalado SHA-256: 6ba04afb3e7f19f7746b84cd119fbbc22aee8f366c1849b63f9af45f331ba120.
Se extrajo el APK v1.0 realmente instalado y se verificó SHA-256 e854e6fd11748d473fa45275d121bd6fd5b819f0d015a3a22a7894dee06517ee. Ambos APK tienen certificado SHA-256 cbbb8d675628c975d3f775a897e4548761b6864b326f28f046e971c07c80d080. La copia extraída no se sobrescribió. No se extrajeron preferencias privadas; su conservación se infiere de la actualización normal y de la selección persistida, no de comparar un volcado completo.

## Interfaz real y cambio de estilo

CarPlay y Dashboard renderizados en WebView real y capturados a 1024×600. La barra OEM superior ocupa aproximadamente 66 píxeles; Drive Home queda debajo, con controles visibles dentro del área útil. Permanece el botón flotante OEM a la derecha; no se cambió ni ocultó. El aspecto presenta diferencias respecto a Chrome PC, especialmente alineación interna de algunas tarjetas en CarPlay; no se corrigieron durante esta instalación.

La primera pulsación prolongada sobre el reloj no abrió el menú en la captura inmediata: dejó foco visible. Enter abrió el menú mediante el manejador de accesibilidad existente. Para el cambio posterior se usó toque sobre el reloj y Enter. Se recomienda mejorar el gesto táctil en una próxima versión; no se modificó el APK instalado en esta sesión.

Se eligió CarPlay en el menú real y se cerró con Listo. Luego se reabrió el menú, se verificaron visualmente sus elementos y se eligió Dashboard: selector (305,260), Listo (373,113), coordenadas de esta pantalla real. El foco se mantuvo en Drive Home después de seleccionar y tras cerrar. **No se reprodujo la apertura accidental de FM durante ese cambio.** Esto no establece la causa del incidente de v1.0. FM se abrió después, deliberadamente mediante su botón (280,235).

El cajón mostró iconos originales y nombres reales; el swipe (850,330) → (180,330) cambió a página 2 con indicador correspondiente. Se conservaron aplicaciones OEM en la lista. Algunos nombres extensos quedan truncados; no se tocaron las aplicaciones técnicas mostradas.

## Actividades observadas

| Función | Actividad en primer plano |
|---|---|
| CarPlay | mResumedActivity: ActivityRecord{753bb7f u0 com.ac8227l.drivehome/.MainActivity t6371} |
| Dashboard | mResumedActivity: ActivityRecord{753bb7f u0 com.ac8227l.drivehome/.MainActivity t6371} |
| Apps, página 1 | mResumedActivity: ActivityRecord{753bb7f u0 com.ac8227l.drivehome/.MainActivity t6371} |
| Apps, página 2 | mResumedActivity: ActivityRecord{753bb7f u0 com.ac8227l.drivehome/.MainActivity t6371} |
| FM | mResumedActivity: ActivityRecord{e669b8a u0 com.jancar.radio/.activity.RadioMainActivity t6372} |
| Música | No registrado |
| Bluetooth | No registrado |
| YouTube | No registrado |
| Android Settings | No registrado |

Los accesos OEM se prueban mediante botones de Drive Home, no invocando las actividades OEM directamente desde ADB. Abrir/reanudar Drive Home por ADB se usa únicamente para el retorno controlado. La presencia de una actividad en primer plano no demuestra por sí sola audio, emparejamiento, reproducción o interacción visual completa.

## Confirmaciones del usuario

- FM: audio normal confirmado por el usuario, sin cambiar emisora ni volumen.
- Ubicación: el usuario autorizó conservar el permiso concedido y ordenó no activar GPS.

## Ubicación y GPS

El firmware marcó ACCESS_FINE_LOCATION granted=true al actualizar. No se ejecutó pm grant, no se aceptó un diálogo y no se pulsó Activar GPS. Se informó al usuario y se solicitó decisión sobre revocar únicamente ese permiso. Tras el cierre, el usuario autorizó explícitamente **conservar el permiso concedido y no activar GPS**. No se revocó ni cambió el permiso. La lectura de velocidad GPS de Drive Home permaneció detenida. No se recopilaron coordenadas ni se hicieron pruebas de conducción. `settings get secure location_providers_allowed` devolvió gps,network: indica proveedores habilitados, no una señal GPS válida ni velocidad actual. El estado final del proveedor/permisos figura en la comprobación de cierre.

## Estado inicial

```json
{
  "home": "priority=0 preferredOrder=0 match=0x108000 specificIndex=-1 isDefault=true\r\ncom.android.launcher3/com.jancar.launcher.act.ActLauncher",
  "Land": 93,
  "AppLand": 46,
  "version": [
    "userId=10074",
    "versionCode=2 minSdk=27 targetSdk=27",
    "versionName=1.0.0",
    "firstInstallTime=2026-10-23 18:38:51",
    "lastUpdateTime=2026-10-23 18:38:51"
  ],
  "hash_respaldo_v10": "e854e6fd11748d473fa45275d121bd6fd5b819f0d015a3a22a7894dee06517ee",
  "firma_sha256": "cbbb8d675628c975d3f775a897e4548761b6864b326f28f046e971c07c80d080",
  "focus": [
    "mResumedActivity: ActivityRecord{8422cae u0 com.android.launcher3/com.jancar.launcher.act.ActLauncher t6351}"
  ],
  "jancar_pid": "1197"
}
```

## Estado final

```json
{
  "home": "priority=0 preferredOrder=0 match=0x108000 specificIndex=-1 isDefault=true\r\ncom.android.launcher3/com.jancar.launcher.act.ActLauncher",
  "Land": 93,
  "AppLand": 46,
  "gps_proveedores_habilitados": "gps,network",
  "ubicacion_permiso": [
    "android.permission.ACCESS_FINE_LOCATION",
    "android.permission.ACCESS_FINE_LOCATION: granted=true"
  ],
  "drivehome_version": [
    "versionCode=3 minSdk=27 targetSdk=27",
    "versionName=1.1.0"
  ],
  "procesos_oem": "775 1061 1144 1197 1573 29974",
  "focus": [
    "mResumedActivity: ActivityRecord{8422cae u0 com.android.launcher3/com.jancar.launcher.act.ActLauncher t6351}"
  ]
}
```

## Recuperación e incidencias

PLAN_REVERSION.md conserva el procedimiento previo. Recuperación de interfaz: `adb -s <IP_LOCAL> shell am start -n com.android.launcher3/com.jancar.launcher.act.ActLauncher`, sin cambiar HOME. Volver al binario v1.0 con -r -d exige decisión adicional y puede ser rechazado por firmware; no se desinstala ni borra datos para forzarlo.

Windows rechazó dos lanzamientos locales del proceso con HRESULT 0x80070020 (archivo en uso); esas órdenes no llegaron a la radio. Tras una pausa de 10 s, el mismo procedimiento funcionó. No fue un fallo de Drive Home.

Se deben distinguir resultados observados de los no probados: reproducción musical, conexión Bluetooth, audio y contenido de YouTube solo se consideran comprobados si hay confirmación específica. No se prueba cámara, MCU/CANBUS, suspensión, encendido ni controles de conducción. No se modificó ninguna configuración del vehículo.
