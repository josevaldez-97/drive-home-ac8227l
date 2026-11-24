> Informe histórico saneado. Su estado corresponde a su fecha; consultar ESTADO_ACTUAL.md para la situación vigente. Algunos enlaces a binarios/evidencias originales son referencias al archivo local privado y no se distribuyen.

# Pruebas, compilación y compatibilidad

Fecha de entrega:26/10/2026, America/Asuncion. Solo PC. No se utilizó ADB ni se instaló el APK.

Gradle8.4 / JDK17 / Android SDK34; assembleDebug, testDebugUnitTest y lintDebug en modo offline: BUILD SUCCESSFUL. **21 tests, cero fallos y cero omitidos**. Lint: cero Error/Fatal y61 avisos. Los XML y el log completo están en EVIDENCIAS; los casos en PRUEBAS.json.

Pruebas nuevas: selección explícita y acciones admitidas; metadatos ausentes; estados desconocidos; token obsoleto; desaparición de sesión sin retargeting; título/artista/bitmap y callbacks simulados; servicio desactivado/protegido; pasos y límites del volumen Android simulado; los seis paneles sin controles falsamente habilitados; callbacks de volumen de pantalla anterior rechazados; diálogo de consentimiento sin activación por abrir el panel.

Se conservaron las doce pruebas de navegación, vistas y OEM de v2.0.1, incluido el rechazo del callback multimedia retirado que motivó la corrección anterior. Los tests de sesiones inyectan productores simulados en MediaModel: comprueban política y estado, **no una conexión Binder real entre procesos ni el acceso de notificaciones del firmware**. Los tests AudioManager emplean el Android virtualizado de Robolectric, no el amplificador del equipo.

CAPTURAS_LOCALES incluye los12 renderizados nativos de producción a1024×600, API27 (seis HOME y seis cajones). Son capturas locales de framework simulado con inventario de pruebas, no capturas de la radio. Se revisaron los paneles A/E y se corrigió el texto recortado en la variante estrecha. Los 53 archivos de res coinciden por SHA256 con v2.0.1. No se editaron los bocetos ni fondos; la tarjeta multimedia sí incorpora la fila funcional descrita en02_METODOS_Y_LIMITACIONES.md.

APK: paquete com.ac8227l.drivehome, versión2.1.0/code6; minSdk27, targetSdk27. Sin bibliotecas nativas, por lo que no exige ARM64. Certificado debug igual al de v2.0.1, verificado por apksigner; no implica autorización de instalación. Solo ACCESS_FINE_LOCATION preexistente y MODIFY_AUDIO_SETTINGS normal. El servicio declara protección BIND_NOTIFICATION_LISTENER_SERVICE, no como permiso concedido a la app. Sin HOME, BOOT_COMPLETED, root, accesibilidad, SDK OEM o comandos Binder a vehículo.

SHA256 APK: `c2e4ff1744f0e3a391b9b010958b1e7153faae7f8c6b7a5e00b2340a3a20df8f`. Tamaño:401699bytes.

## Faltan pruebas físicas

Identidad/versión actual del dispositivo y flag low-RAM; disponibilidad del ajuste de notificaciones; consentimiento manual; sesiones activas, tokens de zona principal/secundaria, acciones, estado y metadatos OEM; eficacia de TransportControls y teclas Android; carátula real; volumen audible y relación con STREAM_MUSIC; retornos OEM y ergonomía táctil. No se garantizan funciones OEM solo por estos tests.

Antes de una prueba futura: revisar APK y firmas, pedir autorización de instalación separada, conservar Jancar HOME93/46. Activar acceso solo si se desea; seleccionar una sesión identificada y confirmar interfaz/estado antes de enviar una única orden conocida. No enviar teclas globales ni comandos OEM a ciegas. Cerrar volviendo a Jancar y revocar/desactivar acceso opcional si se descarta. No se incluye un plan de desinstalación o borrado de datos.
