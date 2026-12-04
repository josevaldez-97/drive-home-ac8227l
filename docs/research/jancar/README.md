# Biblioteca técnica Jancar para Drive Home

## Continuación del 4 de diciembre de 2026

[Análisis con Craft Anything, contraste DEX/JADX y propuestas propias](CRAFT_ANYTHING_2026-12-04.md). Incluye instalación y prueba MCP, unidades de música/A2DP, presintonías, volumen y restauración de silencio, brillo y límites de acceso. Evidencias saneadas: [métodos DEX](CRAFT_EVIDENCE_INDEX.csv), [permisos solicitados](CRAFT_REQUESTED_PERMISSIONS.csv) y [componentes](CRAFT_COMPONENTS.csv). No cambia Drive Home v3.6 ni requiere encender la radio.

## Alcance y procedencia

Análisis estático de cinco APK del respaldo local del 3 de diciembre de 2026 para la plataforma AC8227L/8227L_demo, Android API 27 y ARMv7 según la documentación histórica de Drive Home. Los cinco hashes SHA-256 coinciden con el inventario de procedencia y las firmas se verificaron con APK Signature Scheme v2 en API 27. Las rutas históricas corresponden a `/system/priv-app`. Los manifiestos declaran `android.uid.system` como UID compartido. El UID numérico, el firmware activo, los splits instalados y el inventario completo siguen pendientes de consulta en la radio.

## Inventario verificado del respaldo

| Aplicación | Paquete | Versión (código) | SDK mín./obj. | Bytes | SHA-256 del APK |
|---|---|---|---|---:|---|
| Home | `com.android.launcher3` | 2.0.AllInOne.20240717-152709 (2020) | 26/27 | 67534678 | `b00394cfaa067a4cc485d0088fed111878bccca791d440fcd7bd893c284723cd` |
| Jancar IVI Services | `com.jancar.services` | 3.0.0.ac8227l_8229.e317fc8.20240620 (300) | 24/24 | 5277724 | `9b5198bfc3e932d7186c84a6ae4a1f65f997c325b8a8dea1c88c588c2c16fd85` |
| Music | `com.jancar.music` | 1.6.8.20240709-115150 (168) | 26/29 | 13859466 | `5d2a20e635d8a3a8afc6f7d8b7603bcb11da10dce26c489ba4cfe51fc87dd0a7` |
| Radio | `com.jancar.radio` | 1.6.8.20240716-151958 (168) | 24/29 | 2626144 | `b5d6d6e4e0cdd91e35661882987f3c34c4ac7b5dad344b0714bffb4088a96ce5` |
| BT Call | `com.jancar.bluetooth` | 1.6.8.20240716-151501 (168) | 24/29 | 2818547 | `3a6f70844209d287517a0b2167c6ed51ba8c0d7ed7772f2521647c6ae3739d8e` |

Huella SHA-256 del certificado público común a los cinco APK: `c8a2e9bccf597c2fb6dc66bee293fc13f2fc47ec77bc6b2b0d52c11f51192ab8`.

## Integración con la identidad propia de Drive Home

| Función | Evidencia previa | Límite de integración |
|---|---|---|
| Radio FM | `com.jancar.radio/.activity.RadioMainActivity`, apertura y retorno observados en v3.2 | La apertura de la interfaz y el acceso programático al sintonizador requieren verificaciones distintas. |
| Música | `com.jancar.music/.activity.MainActivity`, reproducción manual y retorno observados | Verificar componente, exportación, disponibilidad y permiso antes de abrir. |
| Bluetooth | `com.jancar.bluetooth/.ui.MainActivity`, apertura observada | La interfaz OEM y el estado de Bluetooth estándar representan capas distintas. |
| Jancar | `com.android.launcher3/com.jancar.launcher.act.ActLauncher` | Abrir la actividad conserva la selección HOME. |
| Multimedia | La auditoría IMedia documenta transporte, fuente activa y callbacks de título, artista, carátula y estado. El APK de servicios coincide byte por byte con el de esa auditoría. | El contrato estático no prueba acceso desde una aplicación normal. Las unidades de posición y duración requieren corroboración. MediaController depende de las sesiones publicadas y del acceso especial autorizado. |

Referencias históricas del proyecto: `docs/INTEGRACION_JANCAR.md`, `docs/continuity-v35/JANCAR_CONTRACT.md` y `docs/mapa_oem_detallado.md`. La sesión de investigación se limitó al análisis local del respaldo. No se enviaron transacciones ni controles del vehículo.

## Hallazgos estáticos adicionales

- **Launcher y multimedia.** `Page_Main` delega el botón reproducción/pausa a la caja multimedia del launcher. `Act_Launcher.onMediaChange` y `onPlayStateChange` son puntos de entrada OEM para actualizar metadatos y estado. El contrato IMedia auditado ya cubre reproducir, pausar, anterior, siguiente y fuente activa. Los callbacks distinguen fuente, título, artista, datos de carátula, posición y duración. A2DP se identifica como tipo 7. Sigue pendiente corroborar qué productores emiten datos para cada fuente y con qué unidades.
- **FM.** `RadioService.setFreq` y `seekUp` muestran rutas OEM de sintonía y búsqueda. `FmService` publica un valor de frecuencia como `float` y llama a `App_Radio.computeFrequency` al trasladar el estado a su interfaz. En esa frontera, el código divide el entero por 1.000 para mostrarlo y multiplica por 1.000 al convertir en sentido inverso. La persistencia de presintonías y el acceso efectivo desde otra identidad Android siguen pendientes.
- **Audio.** `AudioInfo` lee y ajusta el stream multimedia de `AudioManager` (stream 3). `AudioService` incorpora ganancia por dispositivo, silencios OEM, temporizadores para desactivar el silencio y rutas separadas para navegación y TTS. `AudioInfo` mantiene modo y parámetros de ecualización. El ajuste estándar del stream y el estado de audio OEM requieren comprobaciones por fuente. La tarea OEM de amplificador combina parámetros de balance y fader. La inspección de DEX confirma llamadas a esa combinación y a `AudioManager.setStreamVolume` en el APK de servicios. Quedan pendientes el flujo completo de restauración, el enrutamiento de fuente y una entrada de ajustes de audio exportada y comprobada.
- **Pantalla.** `SystemService` utiliza `ScreenBrightnessUtil` y recibe sus callbacks. La utilidad mantiene perfiles de día y noche con valores separados y un intervalo de usuario de 0 a 255. Quedan por trazar la selección del perfil, la atenuación física, la retroiluminación y el apagado. En Android API 27, los ajustes de brillo de la propia ventana y la escritura global de ajustes tienen alcances distintos. El acceso efectivo al control OEM no está establecido.
- **Servicios y permisos.** El mapa histórico sitúa la coordinación en `MainService` y separa `MediaService`, `RadioService`, `AudioService`, `SystemService` y `NavigationService`. La app FM aporta `FmService` y Bluetooth aporta `BtAppService`. Los permisos solicitados por cada APK se leen junto con la exportación y los permisos por componente. Conviene distinguir permisos normales como `MODIFY_AUDIO_SETTINGS`, accesos especiales como el de notificaciones o escritura de ajustes, permisos de firma, asignación privilegiada por el firmware y validaciones adicionales del llamador. Compartir el certificado o UID de las apps OEM está fuera del diseño de Drive Home.

## Preguntas abiertas

1. ¿Qué firmware, UID numéricos y splits están activos y qué otras aplicaciones OEM devuelve el inventario de sistema?
2. ¿Qué unidades producen música y A2DP para posición/duración y qué fuentes publican metadatos útiles por MediaSession?
3. ¿Cómo se consultan las presintonías sin cambiar emisora y qué operaciones de audio/pantalla tienen un punto de entrada legítimo para Drive Home?
4. ¿Qué exportaciones y permisos declarados coinciden con el comportamiento efectivo de la instalación actual?
