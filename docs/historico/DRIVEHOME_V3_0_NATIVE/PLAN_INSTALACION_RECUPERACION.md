> Informe histórico saneado. Su estado corresponde a su fecha; consultar ESTADO_ACTUAL.md para la situación vigente. Algunos enlaces a binarios/evidencias originales son referencias al archivo local privado y no se distribuyen.

# Plan de instalación y recuperación 3.0 — NO ejecutado

Mismo paquete y firma de2.2.1, preferencias drivehome y datos conservables mediante actualización normal. No se instaló3.0 ni se comunicó con dispositivos en esta tarea.

Antes de una futura instalación autorizada: estacionar, confirmar modelo/plataforma, Jancar HOME y93/46, respaldo real del paquete instalado, certificado y paquete. Detener si exige desinstalar o borrar datos. No conceder permisos ni activar ubicación automáticamente.

El filtro HOME hace candidata a la misma MainActivity. El código no escribe preferencias predeterminadas. Android podría volver a mostrar un selector al cambiar sus candidatos: durante la primera prueba mantener/seleccionar Jancar y no elegir Siempre para Drive Home. No se garantiza desde la PC la política del firmware.

Probar primero como aplicación normal A–F, accesos, cajones, favoritos por pulsación prolongada, fondos, Guardar/Cancelar y reanudación GPS. No conducir, habilitar autoarranque ni detener Jancar/servicios originales. La selección como HOME requiere autorización posterior específica.

## Recuperación

Drive Home → Ajustes → Accesos → Volver a Jancar. El destino es fijo, no se sustituye mediante asociaciones y solo se abre si la actividad es pública/accesible. Mantener en la futura prueba un acceso independiente de la interfaz.

El siguiente bloque se copia como texto del procedimiento anterior. Es documentación, no se ejecutó:

```text
adb -s <SERIAL_CONFIRMADO_DE_LA_AUTORADIO> shell am start -n com.android.launcher3/com.jancar.launcher.act.ActLauncher
```

Abrir Jancar explícitamente no restaura por sí solo el HOME predeterminado. Si se eligiera Drive Home, volver a seleccionar Jancar en los ajustes normales de aplicaciones de inicio. No escribir Land/AppLand ni editar archivos de Jancar. Antes de elegir Drive Home como HOME debe validarse físicamente el retorno y la selección normal de HOME del firmware. La recuperación de un crash loop/pantalla negra no queda certificada por una prueba JVM. Si esas vías fallan, detener.

Android puede rechazar downgrade directo. No desinstalar ni borrar datos para forzarlo. Para revertir código preservando datos, preparar una actualización con versión superior, firma original, comportamiento2.2.1 y sin filtro HOME, con revisión y autorización nuevas.

## HOME físico y Atrás

Android gestiona KEYCODE_HOME; no es un botón interceptable normalmente por una app. El firmware puede implementar una ruta fija hacia Jancar. No se verificó ni remapeó y no se afirma compatibilidad física.

singleTask reutiliza la instancia ante un nuevo intent HOME y vuelve a la raíz, cancelando borradores sin guardarlos. Atrás cierra Ajustes/cajón y permanece en la raíz en modo HOME; en modo app con Jancar predeterminado conserva retorno a Jancar. Las aplicaciones externas se abren por componentes públicos en tareas normales, sin sustituir sus servicios.

Fuentes: [KEYCODE_HOME](https://developer.android.com/reference/android/view/KeyEvent#KEYCODE_HOME), [tareas](https://developer.android.com/guide/components/activities/tasks-and-back-stack), [CATEGORY_HOME](https://developer.android.com/reference/android/content/Intent#CATEGORY_HOME).
