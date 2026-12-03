# Validación futura y recuperación

Esta sesión no conectó ADB ni instaló APK en equipos físicos. Realizar todas las
pruebas con el vehículo estacionado y autoradio disponible.

1. Identificar 8227L_demo, API real 27, ARMv7, firmware y MCU. Registrar sin
   publicar identificadores personales. Pantalla objetivo: 1024×600, 9 pulgadas.
2. Verificar versión y certificado del paquete instalado com.ac8227l.drivehome.
   Conservar APK instalado y su hash, preferencias exportables y fotos de ajustes.
   allowBackup=false: no asumir que adb backup preservará datos privados. No usar root.
3. Conservar Jancar com.android.launcher3/com.jancar.launcher.act.ActLauncher,
   Land=93 y AppLand=46, así como radio, música y bluetooth originales.
4. Comparar certificado con APK experimental. Si difiere, detener la actualización;
   no desinstalar para forzarla. El certificado de v3.3.0 instalada no fue comprobado.
5. Solo después de compatibilidad de firma y respaldo, realizar instalación
   controlada. No cambiar el HOME predeterminado mediante comandos. Primero probar
   la elección temporal de Drive Home y comprobar acceso de vuelta a Jancar.
6. Comprobar seis diseños A–F, fondos C30, búsqueda, paginación, favoritos y orden,
   reasignación de accesos, HOME y Atrás. Repetir después de reinicio.
7. Probar navegación, GPS con permiso aceptado/denegado/revocado, vuelta desde otras
   apps, suspensión y reanudación ACC, y arranque con GPS sin señal/desactivado.
8. Abrir Radio FM, Música y Bluetooth originales y volver al HOME. Verificar que
   la función original sigue operativa con integración experimental desactivada.
9. En Ajustes > Integración con Jancar > Acceso a sesiones: preparar consulta,
   conceder acceso manual de Android y activar controles experimentales. Abrir
   Multimedia en HOME. Verificar proveedor, título, artista y carátula publicados.
10. Probar play, pausa, siguiente y anterior solo cuando la sesión publique cada
    acción; repetir sin sesión, con varias sesiones, cambio de fuente, pérdida de
    permisos, destrucción de sesión y recreación. No asumir que Jancar expone sesiones.
11. Confirmar que la selección ambigua es neutra y un botón viejo no controla otra
    fuente. Desactivar controles y consulta; comprobar persistencia tras reinicio.
12. Observar funcionamiento original de cámara de reversa y retorno tras reversa,
    sin enviar comandos de cámara, CANBUS, ACC, MCU o firmware desde Drive Home.
13. Exportar diagnóstico y revisar su contenido. No publicar títulos, ubicaciones,
    números de teléfono, identificadores o volcados completos del equipo.

Binder permanece bloqueado incluso durante estas pruebas. Antes de diseñar un
transporte habilitable se requiere confirmar servicio instalado, permisos para
usuario normal, contrato completo y política de llamada fuera del hilo principal.

Si falla Drive Home, volver a Jancar con el selector HOME o el acceso original.
Desactivar consulta multimedia en Android y preferencias experimentales. No
deshabilitar componentes Jancar ni cambiar Land/AppLand. Una reversión de APK
necesita verificar firma y restricciones de downgrade; no desinstalar ni borrar
datos automáticamente. El bundle de recuperación permite recuperar las fuentes
en un directorio nuevo, sin reset ni clean sobre el árbol de trabajo.
