> Informe histórico saneado. Su estado corresponde a su fecha; consultar ESTADO_ACTUAL.md para la situación vigente. Algunos enlaces a binarios/evidencias originales son referencias al archivo local privado y no se distribuyen.

# Drive Home: evolución nativa y botón HOME

## Arquitectura comprobada

La base v2.2.0 utiliza NativeDriveActivity (Views, FrameLayout, TextView y Canvas), AppRepository, ConfigStore, WallpaperStore, OemIntegration, GpsSpeed y SpeedValue. MainActivity hereda esa interfaz. No hay una WebView que migrar. Los seis diseños comparten integración de apps, preferencias y GPS.

La estética A–F, fondos del C30, recursos e iconos se conservan. v2.2.1 corrige exclusivamente la gestión del GPS y añade pruebas; no se introducen HOME, autoarranque, servicios en segundo plano ni permisos nuevos.

## Plan gradual

| Etapa | Beneficio | Prueba y riesgo |
|---|---|---|
| 1. GPS persistente (esta entrega) | Reanudar al entrar; mantener suscripción en cambios internos; parar al salir | API27 local: permiso, proveedor, señal caducada, listeners y recreación. Confirmación física pendiente |
| 2. Separar presentación y navegación dentro de Views, si el mantenimiento lo exige | Menos responsabilidad concentrada en NativeDriveActivity sin cambiar A–F | Pruebas de botones, gestos cancelados, preferencias y capturas comparadas. No implementado ahora |
| 3. Medir antes de optimizar cachés/repintado | Atacar pausas reales en ARMv7/2GiB | RSS/PSS, tiempo de dibujo y navegación en equipo estacionado; no extrapolar memoria de Robolectric |
| 4. Prototipo HOME opcional separado | Evaluar retorno por Inicio sin sustitución accidental | Nueva autorización y paquete/build claramente identificado; prueba de recuperación antes de elegir HOME. No implementado |

No se justifica reescribir en Compose o usar un framework web. Se mantiene el enrutador con destinos conocidos y resolución de actividades exportadas, sin comandos de MCU ni broadcasts desconocidos.

## HOME físico y Atrás

Android gestiona KEYCODE_HOME en el framework: una app normal no puede capturarlo para impedir el retorno al HOME. [Referencia oficial](https://developer.android.com/reference/android/view/KeyEvent#KEYCODE_HOME).

v2.2.1 sigue declarando MAIN/LAUNCHER, sin CATEGORY_HOME. Por tanto, no aparece como candidato a predeterminado por esta actualización. El comportamiento esperado al pulsar Inicio es volver a Jancar; el historial del proyecto ya lo observó, pero no hubo una nueva comprobación física durante esta tarea.

Una tecla de esta autoradio podría además estar redirigida por firmware/OEM: no se puede deducir su ruta eléctrica o interna únicamente del código Android. No se altera su asignación ni se usan accesibilidad, overlays o remapeos.

Atrás mantiene el comportamiento existente: Ajustes cancela su borrador, el cajón vuelve al inicio de Drive Home y desde el inicio se solicita la apertura explícita de Jancar. No se modificó ese código. Los seis diseños no dependen de ser el HOME Android para funcionar como aplicación.

## Evaluación futura, sin ejecutarla

Una futura variante candidata a HOME necesitaría MAIN/HOME/DEFAULT, manejo de nuevos intents y política clara de Atrás, recreación y fallos. Declarar HOME no equivale a convertirla en predeterminada. La elección debe hacerse con los ajustes normales del sistema y consentimiento específico. No usar APIs de roles de versiones posteriores como si existieran en API27.

Antes de elegirla deberán comprobarse en la unidad: retorno por Inicio, apps originales, residencia de Jancar, recuperación con pantalla negra y acceso normal a seleccionar HOME. No se considera validada una restauración de valores Land/AppLand desde una interfaz inutilizable.

El componente histórico de recuperación de la interfaz Jancar es:

```text
adb -s <SERIAL_CONFIRMADO_DE_LA_AUTORADIO> shell am start -n com.android.launcher3/com.jancar.launcher.act.ActLauncher
```

Es una referencia documental; no se ejecutó. Abrir Jancar no restaura por sí solo una preferencia HOME cambiada ni escribe Land/AppLand. En esta entrega no se cambia esa preferencia ni los valores 93/46.

## Ciclo GPS implementado

Preferencia privada independiente `drivehome/gps_auto_enabled_v221`; si aún no existe, el valor por defecto es activado para satisfacer la reanudación automática. Desactivarlo manualmente se conserva incluso al guardar temas/fondos y recrear la Activity. Esta preferencia es independiente del borrador Guardar/Cancelar de apariencia, igual que el control GPS inmediato previo.

Automático no significa autorización automática: se requiere ACCESS_FINE_LOCATION concedido y proveedor GPS habilitado. Sin permiso, se informa la necesidad y no se abre un diálogo automáticamente. La solicitud Android solo puede producirse al confirmar Activar en el control GPS; si está activado y falta permiso, puede desactivarse y volver a activarse o concederse manualmente desde Android.

En resume se registra un observador de cambios del proveedor y, si procede, una sola lectura LocationManager. Cambios de diseño, ajustes, cajón y fondo dentro de la Activity conservan la suscripción. Si se abre el selector de archivos externo para importar fondo, Android pausa la Activity: se detiene la lectura y se reanuda al volver. Al salir o destruir la Activity se eliminan lectura y observador. No hay rastreo permanente ni escritura de coordenadas.

Se conserva SpeedValue íntegro: velocidad del Location válido convertida a km/h y filtros originales de calidad. Lecturas inválidas o mayores de cinco segundos muestran «Sin señal GPS» y no un cero inventado. Proveedor desactivado, falta de permiso y preferencia detenida tienen mensajes diferenciados. Se descartan callbacks tardíos tras pausar.

Fundamento: [ciclo de vida de Activity](https://developer.android.com/guide/components/activities/activity-lifecycle), [LocationManager y removeUpdates](https://developer.android.com/reference/android/location/LocationManager). La implementación usa APIs disponibles en API27 y no escribe Settings globales.

## Pendientes con autoradio

Instalar solo con nueva autorización, comprobar identidad/firma y HOME93/46, abrir B/E con permiso ya concedido y proveedor ya habilitado, cambiar A–F/fondos, salir a Jancar y volver, desactivar la preferencia y comprobar que se conserva. Revisar falta de señal sin conducción y medir consumo real. La precisión dinámica del velocímetro no puede certificarse desde una PC.
