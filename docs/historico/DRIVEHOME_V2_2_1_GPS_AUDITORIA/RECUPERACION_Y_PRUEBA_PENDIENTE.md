> Informe histórico saneado. Su estado corresponde a su fecha; consultar ESTADO_ACTUAL.md para la situación vigente. Algunos enlaces a binarios/evidencias originales son referencias al archivo local privado y no se distribuyen.

# Preparación de prueba y reversión — sin autoradio conectada

No se ejecutó ADB, no se instaló el APK y no se alteraron Jancar, HOME, Land/AppLand, permisos ni ajustes globales. El último estado registrado del proyecto era Jancar HOME, Land93/AppLand46 y Drive Home2.2.0. No se presenta ese historial como comprobación actual de un dispositivo ausente.

## Revisión antes de instalar en otra sesión

1. Confirmar identidad 8227L_demo/ac8227l y usar exclusivamente su serial autorizado.
2. Leer HOME y Land93/AppLand46, conservar respaldo del APK y estado actual de Drive Home.
3. Comparar paquete/firma y versión instalada con el APK entregado. Solo actualización conservando datos y con nueva autorización; detenerse si exige desinstalar.
4. La firma local se compara con el APK2.2.0 conservado en RESPALDOS. Esto no reemplaza la comprobación de la versión realmente instalada en esa futura sesión.

## Comprobación física breve, estacionado

Con el permiso ya concedido y el proveedor habilitado por el usuario, abrir B/E y observar la adquisición. Cambiar A–F y volver a B/E: no debe requerir activación adicional. Cambiar fondo, cancelar/guardar apariencia y recorrer cajón. Salir a Jancar y volver: se debe solicitar una lectura nueva, sin mostrar una velocidad anterior como actual. Probar preferencia GPS desactivada y reapertura.

No activar ubicación ni conceder permisos mediante automatización. Sin señal válida no debe aparecer velocidad. Una lectura estacionaria válida puede ser cero: se distingue de inventar un cero cuando no existe lectura. No hace falta conducir para comprobar el ciclo de vida; la exactitud dinámica queda fuera de esa prueba estacionada.

Confirmar regreso normal a Jancar y HOME93/46 al terminar. Consumo, recepción de satélites y conducta del firmware requieren la unidad real.

## Retorno y reversión

- Inicio debería llevar al HOME Jancar existente; conservar además el acceso explícito a Jancar de Drive Home.
- El comando histórico para mostrar la interfaz es `adb -s <SERIAL_CONFIRMADO> shell am start -n com.android.launcher3/com.jancar.launcher.act.ActLauncher`. Solo documentación, no ejecutado.
- Si se desea detener el GPS de Drive Home, usar su control GPS automático en Ajustes → Accesos; la elección se guarda de inmediato, separada del borrador visual.
- Conservar APK y fuentes2.2.0. Android puede rechazar instalar una versión inferior aunque tenga la misma firma. No desinstalar ni borrar datos para forzar el retorno. Si hiciera falta revertir código, preparar una actualización firmada con versión superior que restablezca la lógica anterior, con revisión y autorización nuevas.
- Ninguna recuperación de esta aplicación requiere editar ivi-launcher.json ni tocar Land/AppLand.

La recuperación de una futura selección de Drive Home como HOME no está validada y no se habilita en este APK. No se recomienda esa prueba todavía.
