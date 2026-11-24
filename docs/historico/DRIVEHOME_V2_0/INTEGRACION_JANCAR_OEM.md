> Informe histórico saneado. Su estado corresponde a su fecha; consultar ESTADO_ACTUAL.md para la situación vigente. Algunos enlaces a binarios/evidencias originales son referencias al archivo local privado y no se distribuyen.

# Integración Jancar/OEM — v2.0

Fuentes: JANCAR_LIVE_MAPPING_AC8227L.md, PRUEBA_KISS_JANCAR_AC8227L.md, informe real v1.1, análisis estático ya disponible y copias de configuración de la base. No se copiaron APK de sistema nuevos, no se reempaquetó Jancar y no se accedió a Binder/SDK MCU.

| Función | Paquete / actividad | Mecanismo | Evidencia real y pendiente |
|---|---|---|---|
| FM | com.jancar.radio/.activity.RadioMainActivity | ACTION_MAIN explícito, NEW_TASK, sin extras | Desde Drive Home v1.1: interfaz y audio normal confirmados por usuario. v2.0 y retorno pendientes. |
| Música | com.jancar.music/.activity.MainActivity | MAIN explícito | Comprobada en sesión KISS anterior; nueva interfaz v2.0 pendiente. |
| Bluetooth / llamadas | com.jancar.bluetooth/.ui.MainActivity | MAIN explícito | Misma interfaz OEM para ambos; no ACTION_CALL, número, emparejamiento o reproducción enviados. Apertura anterior conocida; v2.0 pendiente. |
| Navegación | Por asociación preservada; defecto MapsActivity de com.google.android.apps.maps | MAIN explícito o launch intent de paquete | Disponible según PackageManager; no destinos ni URI de rutas. |
| YouTube | com.google.android.youtube | getLaunchIntentForPackage, sin URI de contenido | Oficial exclusivamente; se comprueba habilitación/exportación/permiso. Sin app: aviso, no navegador. Instalación actual no confirmada en esta tarea. La app externa puede restaurar su propia sesión; Drive Home no envía Play. |
| Settings | com.android.settings/.Settings | MAIN explícito | Apertura sin código confirmada antes por el usuario. No se cambian ajustes al abrir. |
| Jancar | com.android.launcher3/com.jancar.launcher.act.ActLauncher | MAIN explícito, paquete fijo | Recuperación explícita; no cambia HOME ni detiene procesos. |
| Video OEM | com.jancar.video | Entry resuelta por PackageManager, sin clase inventada | Paquete visto en inventario previo. Sin verificación física ni componente fijado: integración experimental. |

OemIntegration valida ActivityInfo.exported, enabled de actividad/app y cualquier permiso de entrada antes de startActivity. Los tests verifican que un componente privado o protegido no se abre y que el destino YouTube no deriva a Chrome. No se envían extras ni broadcasts propietarios. AppRepository muestra entradas MAIN/LAUNCHER públicas, deduplica por paquete y preserva apps OEM; los accesos técnicos solo podrían abrirse por un toque explícito del usuario, nunca al cambiar de estilo o página.

La UI y navegación están centralizadas en NativeDriveActivity; ConfigStore conserva estilo/asociaciones; AppRepository gestiona inventario e iconos; GpsSpeed/SpeedValue validan GPS; OemIntegration abre apps. Una selección de estilo solo guarda preferencias y reconstruye el HOME interno. Los gestos del cajón cancelan el clic antes de paginar.

## Audio y datos

La consulta pública AudioManager.isMusicActive se usa solo como diagnóstico de una sesión Android; no identifica una emisora y puede no detectar el audio FM del HAL OEM. MediaSessionManager.getActiveSessions requiere MEDIA_CONTENT_CONTROL o un NotificationListenerService autorizado. No se incorporan esos privilegios ni un servicio de notificaciones. No hay metadatos/transport controls reales de todas las apps: se abre el reproductor OEM en su lugar. Referencia: https://developer.android.com/reference/android/media/session/MediaSessionManager

GPS usa LocationManager.GPS_PROVIDER; lectura opcional con confirmación visible propia y permiso Android si falta. Se respeta la decisión previa del usuario: no se activa GPS durante este desarrollo ni se revoca el permiso ya concedido. Valida reloj monotónico (5 s), fecha de fix (hasta 60 s; tolerancia futura 1 s), precisión horizontal hasta 50 m y de velocidad hasta 5 m/s si se informa; rechaza mock, sin speed, valores negativos/NaN/infinito. Esos umbrales son filtros de la app, no una certificación del indicador. No se guardan coordenadas ni odómetro. Suspende al pausar, destruir, abrir Apps o cambiar a un estilo sin panel GPS. Referencia: https://developer.android.com/reference/android/location/Location

Jancar no es solo una cuadrícula: se integra con servicios OEM y eventos del equipo. Se debe conservar residente. Cámara de reversa y audio/MCU/CANBUS permanecen bajo sus componentes originales; no se interceptan eventos ni se prueba la cámara. No se afirma una garantía funcional de cámara o vehículo sin prueba física específica autorizada.
