# Mapa real de integración Jancar

## Actualización v3.5

MediaController estándar opt-in; G y panel comparten observador/coordinador. Contrato IMedia estático y transporte con endpoint inyectado, sin bind real ni comandos de producción. Unidades de posición/duración Binder desconocidas. No atribuir acceso real por coincidencia de descriptor. [Contrato](continuity-v35/JANCAR_CONTRACT.md) · [Informe](continuity-v35/REPORT.md).

---

**Antecedentes conservados:** priorizar actualización superior donde haya diferencias.

| Función | Componente conocido | Evidencia |
|---|---|---|
| Radio FM | `com.jancar.radio/.activity.RadioMainActivity` | Apertura desde Drive Home, audio y retorno comprobados en v3.2 |
| Música USB | `com.jancar.music/.activity.MainActivity` | Apertura, reproducción manual y retorno comprobados |
| Bluetooth | `com.jancar.bluetooth/.ui.MainActivity` | Interfaz y conservación de estado comprobadas anteriormente; sin llamadas ni nuevos emparejamientos |
| Navegación | `com.google.android.apps.maps/com.google.android.maps.MapsActivity` | Entrada de Maps identificada; validar disponibilidad en runtime |
| Ajustes Android | `com.android.settings/.Settings` | Apertura anterior sin contraseña 5678 |
| Jancar | `com.android.launcher3/com.jancar.launcher.act.ActLauncher` | Entrada pública para volver visualmente; no asigna HOME |
| YouTube | `com.google.android.youtube` | Resolver su actividad oficial con PackageManager |

`OemIntegration` verifica exportación, habilitación y permisos antes de abrir. Música también tiene una actividad BTMusicActivity: no confundirla con la música local. Evitar resoluciones ambiguas que abran un selector.

## Servicios y dependencias

`com.jancar.services` contiene MainService, AudioService, MediaService, RadioService, CarService, SystemService, NavigationService y otros. Radio tiene FmService; Bluetooth tiene BtAppService, `com.jancar.btservice` y la pila `com.android.bluetooth`. Jancar conserva vínculos a servicios centrales mientras otras aplicaciones están abiertas.

Ver el [inventario detallado](mapa_oem_detallado.md). Que un servicio esté exportado no demuestra un protocolo público seguro. Drive Home no invoca Binder propietario ni envía broadcasts o comandos OEM desconocidos. No se ha probado detener Jancar y no se propone hacerlo.

## Integración implementada en v3.2

- Diagnóstico de entradas públicas y retorno observado.
- Consulta limitada de Bluetooth Android en API 27–30, sin activar, conectar, emparejar ni leer dispositivos o contactos.
- Observación opcional de MediaSession/MediaController: título, artista, estado publicado y presencia de bitmap de carátula; sin órdenes multimedia.
- Servicio `OemSessionAccessService`, inicialmente desactivado y protegido por `BIND_NOTIFICATION_LISTENER_SERVICE`.
- Consentimiento propio y activación manual del acceso a notificaciones; no hereda el consentimiento del listener antiguo.
- Retirada de callbacks y metadatos al pausar o cerrar el diagnóstico. El servicio puede permanecer enlazado mientras esté habilitado y autorizado.

## Límites

Las sesiones centrales de Jancar pueden existir sin publicar metadatos USB/FM. La infraestructura también consume metadatos de terceros: esa dirección no demuestra exportación de datos OEM. La lectura anterior de sesiones inactivas sin datos, antes de reproducir, no es una conclusión universal.

Falta la lectura final después del acceso especial v3.2. Bluetooth Android apagado no equivale a módulo OEM apagado. A–F mantienen accesos originales y no incluyen reproductores simulados ni controles sin verificar.
