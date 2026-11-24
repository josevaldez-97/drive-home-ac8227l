> Informe histórico saneado. Su estado corresponde a su fecha; consultar ESTADO_ACTUAL.md para la situación vigente. Algunos enlaces a binarios/evidencias originales son referencias al archivo local privado y no se distribuyen.

# Riesgos y próxima prueba física

No se ejecutó ADB en esta etapa. No se cambió HOME, Land=93/AppLand=46, firmware, MCU, CANBUS, cámara, Jancar ni aplicaciones originales. No se mide audio, GPS real ni independencia del hardware mediante una JVM.

## Preservación

Se mantiene el package com.ac8227l.drivehome, la actividad MainActivity y la firma original. No se cambian nombres de preferencias ni datos de configuración. Se conservan los seis HOME, fondos C30, GPS, favoritos, catálogo y cajón nativo de 3.1. No se habilita autoarranque ni se sustituye Jancar.

El informe de instalación 3.1 dejó Android resolviendo HOME mediante ResolverActivity. No se afirma que Jancar sea actualmente predeterminado; esta fase no consulta ni modifica esa preferencia.

Los APK originales examinados pertenecen a UID de sistema y SDK privado: no se infiere que exportado signifique seguro para invocar. No se importan sus implementaciones ni se reempaquetan. La comparación estática es evidencia del firmware respaldado y debe revisarse si cambia.

## Prueba futura, solo con nueva autorización

1. Vehículo estacionado. Confirmar identidad 8227L_demo/ac8227l y configuración 93/46; guardar resolución HOME real y APK instalado.
2. Revisar explícitamente el nuevo permiso normal BLUETOOTH. Comprobar firma, paquete y actualización conservando datos. No instalar otra aplicación ni seleccionar HOME.
3. Abrir A–F y cajón nativo; confirmar preferencias y GPS existente sin activar proveedores ni conceder permisos automáticamente.
4. Abrir FM, Música y Bluetooth por separado. Regresar con Atrás cuando la app lo admita; si su tarea no vuelve a Drive Home, abrir Drive Home explícitamente. No interceptar HOME físico. Registrar UI/audio sin llamadas ni nuevas conexiones.
5. En Ajustes → Accesos → Integración con Jancar, comprobar entradas y Bluetooth agregado. Contrastar su significado con la UI OEM: no equiparar automáticamente ambas pilas.
6. Solo con consentimiento posterior, preparar el servicio opcional y activar manualmente el acceso a notificaciones. Reproducir manualmente un archivo existente y observar si aparece estado/título/artista. No pulsar controles remotos: 3.2 no los implementa.
7. Repetir consulta con FM y Bluetooth únicamente si ya están disponibles. Si no publican datos, documentar no disponible. Nunca inferir canción de frecuencia ni reproducción de una sesión activa.
8. Cerrar diagnóstico y verificar retiro de callbacks; medir PSS/RSS y tiempos equivalentes en radio. No comparar tiempos de JVM con hardware.
9. Ante fallo, dejar de probar esa integración y volver explícitamente a Jancar. Verificar 93/46 y desconectar ADB.

## Recuperación

Cerrar el diagnóstico basta para detener observación de sesiones. Desactivar consulta opcional deshabilita únicamente OemSessionAccessService; la concesión de notificaciones puede retirarse manualmente en Android.

El acceso existente Volver a Jancar continúa usando com.android.launcher3/com.jancar.launcher.act.ActLauncher y nunca cambia preferencias HOME. Ante problema de UI puede abrirse ese mismo componente explícitamente por ADB después de verificar identidad; el procedimiento se conserva en el informe histórico JANCAR_LIVE_MAPPING_AC8227L.md. No se ejecutó aquí.

Se incluye respaldo del APK y fuentes de 3.1. Un APK respaldado no respalda todos los datos privados ni garantiza downgrade: Android puede rechazar versionCode menor. No desinstalar, limpiar datos ni forzar reversión; preparar una compilación de reparación con la misma firma y versionCode superior si fuera necesario.

## Rendimiento y privacidad

Solo se crean objetos ligeros al iniciar Drive Home. No se activa Bluetooth, no hay exploración, ni sondeo continuo, ni guardado de medios. Los callbacks solo viven durante el diagnóstico visible. Los metadatos permanecen en memoria; la pantalla puede revelar el título actual mientras esté abierta, por lo que las futuras capturas deben evitar datos personales.

La lectura Android no demuestra que el mezclador MCU reproduzca audio. Conservar todos los servicios OEM y Jancar instalado es obligatorio; no se ha demostrado seguridad de detenerlos o eliminarlos.
