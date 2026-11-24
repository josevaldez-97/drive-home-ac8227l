> Informe histórico saneado. Su estado corresponde a su fecha; consultar ESTADO_ACTUAL.md para la situación vigente. Algunos enlaces a binarios/evidencias originales son referencias al archivo local privado y no se distribuyen.

# Recuperación y prueba futura

Este trabajo solo desarrolla, compila y verifica en la PC. No se instaló el APK ni se ejecutó ADB. No acredita el estado actual de la autoradio.

Drive Home sigue siendo una aplicación normal: su manifest no ofrece HOME ni autoarranque. Jancar y su configuración no se escriben. Antes de una futura instalación se debe confirmar de nuevo 8227L_demo/ac8227l, Jancar HOME, Land93/AppLand46, versión instalada y firma; guardar un respaldo actualizado. La comparación de firma actual utiliza los APK respaldados de las últimas versiones verificadas.

Recuperación de interfaz, únicamente en una futura sesión autorizada y con identificador comprobado:

```text
adb -s <identificador_confirmado_autoradio> shell am start -n com.android.launcher3/com.jancar.launcher.act.ActLauncher
```

No hace falta desinstalar Drive Home, borrar datos ni escribir Land/AppLand para volver a Jancar. Este comando no se ejecutó durante el desarrollo.

Para revertir solo una personalización propia: Ajustes de Drive Home → Fondo → Restaurar fondo de Drive Home → Guardar; o elegir otro diseño → Guardar. Cancelar/Atrás descartan el borrador de diseño, fondo y asociaciones. No alteran el fondo ni los iconos de Jancar.

Respaldos locales: APK v2.0.1 que se extrajo en la sesión anterior, APK experimental v2.1 y fuentes v2.0.1. Son copias de binarios/código, no una copia de datos privados del equipo. Un downgrade del APK puede ser rechazado; no está probado y no debe forzarse desinstalando o limpiando datos. La recuperación inmediata consiste en abrir Jancar.

El manifest v2.2 ya no incluye el servicio experimental de notificaciones ni MODIFY_AUDIO_SETTINGS. Antes de autorizar la instalación posterior, presentar esta diferencia: el sistema retirará el componente propio que ya no existe. No se revocó ni cambió permiso alguno en esta tarea. El permiso GPS preexistente se conserva en el APK; su lectura requiere la activación opcional manual ya existente.

Prueba física posterior, con vehículo estacionado: actualización conservando datos, seis diseños, Guardar/Cancelar, imagen propia mediante selector del sistema, cajones y retornos, cada acceso por separado, GPS sin pruebas de conducción. Detenerse ante apertura inesperada, error o pérdida de audio. No enviar órdenes automáticas de reproducción ni llamadas, no tocar volumen/MCU/CANBUS/cámara ni cambiar HOME. Dejar Jancar visible al cerrar esa futura sesión.
