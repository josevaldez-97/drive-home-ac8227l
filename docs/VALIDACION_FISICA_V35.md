# Protocolo físico v3.5 — pendiente, no ejecutado

Vehículo estacionado, autorización expresa para cada fase. Primero verificar 8227L_demo/ac8227l/SDK27 y extraer APK instalado sin root; comparar paquete, firmantes y versionCode con APK canónico y conservar respaldo. [Protocolo de firma](continuity-v35/SIGNATURE_PROTOCOL.md). Si hay discrepancia, detener: no desinstalar, borrar datos ni cambiar firma. Confirmar recuperación y Land=93/AppLand=46 antes de autorizar instalación por separado.

| Comprobación después de instalación autorizada | Resultado |
|---|---|
| HOME temporal y retorno a Jancar | Pendiente |
| A–F y fondos C30 | Pendiente |
| G sin sesión y con sesión real | Pendiente |
| Cajón, búsqueda y favoritos | Pendiente |
| Radio FM original y retorno | Pendiente |
| Música original, reproducción y retorno | Pendiente |
| Bluetooth original y navegación | Pendiente |
| GPS permisos, arranque, ciclo de vida | Pendiente |
| Botones físicos HOME/Atrás | Pendiente |
| Preferencias y reinicio normal autorizado | Pendiente |
| Suspensión/reanudación y retorno tras reversa, observación sin modificaciones | Pendiente |
| MediaController opt-in: acciones soportadas, revocación, sesión ambigua | Pendiente |
| Rendimiento: PSS y tiempos de arranque comparables | Pendiente |

Binder real siempre deshabilitado durante este protocolo. No modificar firmware, MCU, CANBUS, ACC, cámara, Jancar ni permisos privilegiados. No ensayar mientras se conduce. Cero km/h estacionado no acredita precisión en marcha. Registrar fecha, versión, dispositivo, pasos, resultado, evidencia saneada y anomalías; no declarar estabilidad por pruebas locales. [Matriz](continuity-v35/REGRESSION_MATRIX.md).
