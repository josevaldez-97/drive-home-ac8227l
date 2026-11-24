> Informe histórico saneado. Su estado corresponde a su fecha; consultar ESTADO_ACTUAL.md para la situación vigente. Algunos enlaces a binarios/evidencias originales son referencias al archivo local privado y no se distribuyen.

# Integración OEM — Drive Home v1.1

Análisis local del APK respaldado de Jancar y evidencias anteriores; no se accedió a la radio durante este desarrollo. Referencias: JANCAR_LIVE_MAPPING_AC8227L.md, DRIVEHOME_VALIDACION_V1.md, RESULTADOS_PRUEBA_MINIMA.md, work/live_static_summary.json y work/drivehome_oem_checked.json. No se encontró un informe con el nombre REVERSE_ENGINEERING_JANCAR_AC8227L.md entre los informes disponibles.

| Función | Componente o paquete | Intent / extras | Evidencia y dependencia |
|---|---|---|---|
| FM | com.jancar.radio/.activity.RadioMainActivity | MAIN explícito, NEW_TASK; sin extras | Exportada según manifest, sin permiso de entrada observado. Servicios de radio/audio OEM. Prueba v1.1 pendiente. |
| Música | com.jancar.music/.activity.MainActivity | MAIN explícito, NEW_TASK; sin extras | Exportada, sin permiso de entrada observado. Reproductor y audio OEM. Prueba v1.1 pendiente. |
| Bluetooth | com.jancar.bluetooth/.ui.MainActivity | MAIN explícito, NEW_TASK; sin extras | Exportada, sin permiso de entrada observado. Servicio BT OEM; no se empareja ni llama. |
| Navegación | com.google.android.apps.maps/com.google.android.maps.MapsActivity | MAIN explícito, NEW_TASK; sin extras | Muestra inicial, no destinos ni rutas. Disponibilidad comprobada al pulsar. |
| Ajustes | com.android.settings/.Settings | MAIN explícito, NEW_TASK; sin extras | Apertura previa confirmada por usuario; v1.1 pendiente. |
| Jancar | com.android.launcher3/com.jancar.launcher.act.ActLauncher | MAIN explícito, NEW_TASK; sin extras | Recuperación conocida, no cambia HOME ni reinicia procesos. |
| YouTube | com.google.android.youtube | getLaunchIntentForPackage; sin extras | Solo app oficial si PackageManager proporciona entrada exportada y habilitada. Ausente: aviso, sin web ni navegador. Sin reproducción automática desde Drive Home. La app externa puede conservar su propio estado. |

OemIntegration.java centraliza las entradas. Antes de abrir consulta ActivityInfo: actividad y aplicación habilitadas, exported y permiso de entrada concedido cuando corresponda. Se conserva la configuración previa de asociaciones, pero YouTube y recuperación a Jancar usan sus paquetes conocidos. No se reusan APIs privadas, Binder OEM, broadcasts de control, ActivityView interno, comandos ADB desde la app ni extras de vehículo.

Los componentes son interfaces de entrada; no sustituyen servicios de audio, BT o radio. No se demuestra independencia de Jancar: debe permanecer instalado y activo. Atrás puede regresar a Drive Home si la app externa respeta la pila de tareas; esto requiere prueba física. Inicio seguirá la asignación OEM. No se promete retorno automático desde aplicaciones de terceros.

## GPS original

El DEX respaldado contiene SystemManager.setGpsInfoListener, App_Launcher$3.onGpsLocationInfoChanged que actualiza mSpeed y publica actualización de interfaz, y Act_Launcher.updateGpsSpeed que consulta mSpeed. También existen mSpeedCar y condiciones de layout; no se atribuye todo indicador OEM exclusivamente a GPS. Se guarda el detalle en Jancar_GPS_analisis_estatico.json. No se invocó ese SDK ni se dedujeron permisos públicos a partir de su UID de sistema.

Drive Home usa LocationManager.GPS_PROVIDER y Location.hasSpeed/getSpeed, convierte m/s a km/h y exige lectura no simulada con edad máxima de 5 s usando reloj monotónico. No calcula velocidad por distancia, no inventa odómetro y no expone coordenadas a JavaScript ni las persiste. Un botón de Dashboard solicita ACCESS_FINE_LOCATION en tiempo de ejecución; denegación, ausencia de señal, GPS desactivado y lectura antigua se muestran sin número. No se modifica el ajuste GPS del sistema. Se retiran actualizaciones al salir del panel, cambiar estilo, pausar o destruir la actividad. La llegada real de fixes necesita comprobación física futura sin pruebas de conducción automatizadas.

Referencias oficiales: [LocationManager](https://developer.android.com/reference/android/location/LocationManager), [Location](https://developer.android.com/reference/android/location/Location). Se usan métodos disponibles en API 27, sin servicios de ubicación de Google ni permiso en segundo plano.
