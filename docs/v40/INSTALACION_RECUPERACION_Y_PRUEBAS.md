# Instalación, recuperación y prueba física

## Bloqueo actual

La APK de cierre código19 es **LOCAL / NO-ACTUALIZAR**. No instalarla sobre la
v3.6 de la autorradio: todavía no pueden verificarse sus formatos de datos y
funciones auténticos. Copiarla al pendrive no levanta este bloqueo. No se ha
operado, instalado ni cambiado HOME en el equipo durante el desarrollo.

## Instalación futura, únicamente después de reconciliar y levantar el bloqueo

1. Vehículo estacionado. Conservar APK canónica instalada, su SHA y respaldos
   compatibles de preferencias, favoritos, grupos, accesos y datos del vehículo.
   Confirmar que existe un acceso independiente y probado a Jancar.
2. Comprobar paquete, certificado histórico, versionCode superior y SHA-256 del
   candidato aprobado. Llevar únicamente esa APK al pendrive.
3. Abrirla mediante el administrador de archivos y utilizar la actualización
   normal de Android, conservando datos. Si pide desinstalar, presenta conflicto
   de firma o rechaza versión, cancelar; no borrar datos ni eludir permisos.
4. No cambiar HOME por defecto, permisos especiales ni configuración Jancar
   automáticamente. Cualquier permiso de ubicación o consulta de sesiones se
   autoriza explícitamente desde los controles existentes, si se desea usarlo.

## Pruebas físicas estacionado

- Revisar A–N, fondos originales, ajustes y retorno HOME/Atrás. Seleccionar una
  app real, ordenar accesos/widgets, cambiar de carátula y volver; comprobar su
  persistencia tras cerrar y abrir Drive Home. Exportar e importar solo respaldos
  compatibles preparados para la prueba y verificar favoritos/grupos/orden.
- Abrir Música USB, Bluetooth y Radio FM originales sin cambiar su configuración.
  Con una sesión publicada y permisos manualmente autorizados, comprobar fuente,
  metadatos y controles admitidos. Sin sesión, verificar apertura de la app y
  estado no disponible; no exigir datos FM/BT que Android no publique.
- Volver desde esas apps, comprobar que carátula y accesos permanecen. Probar
  Video Center únicamente estacionado: dos disposiciones, selección de app y
  retorno; no implica video incrustado ni permisos de plataforma.
- Habilitar GPS si se desea: esperar señal real y comprobar estado al perderla.
  Activar segundo plano, comprobar notificación, salir a otra app y volver.
  Detener desde la notificación; confirmar que no continúa en segundo plano.
  Comprobar recuperación tras interrupciones autorizadas sin saltos de distancia
  ni coordenadas guardadas. Android/OEM puede impedir reinicios automáticos;
  no se promete continuidad durante apagado, falta de señal o permiso revocado.
- Verificar viaje/odómetro, combustible, mantenimiento e historial existente
  antes de introducir registros nuevos. No son lecturas de CANBUS o del tanque.

## Recuperación

Si se detecta una regresión, detener la prueba y usar el acceso independiente
validado a Jancar. Conservar datos y el diagnóstico; no desinstalar Drive Home ni
forzar un downgrade. La APK anterior queda respaldada, pero Android puede impedir
instalar un código inferior conservando datos. Solo restaurar una versión y un
respaldo compatibles mediante un procedimiento revisado después de reconciliar.
La instalación actual permanece intacta mientras no se instale un candidato.
