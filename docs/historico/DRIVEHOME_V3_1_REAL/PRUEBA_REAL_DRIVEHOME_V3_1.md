> Informe histórico saneado. Su estado corresponde a su fecha; consultar ESTADO_ACTUAL.md para la situación vigente. Algunos enlaces a binarios/evidencias originales son referencias al archivo local privado y no se distribuyen.

# Prueba real Drive Home 3.1 — detenida antes de instalar

Fecha: 2026-10-27.

El usuario confirmó que el vehículo estaba estacionado.

## Resultado comprobado

- `adb devices -l` no mostró dispositivos conectados.
- La conexión a la dirección previamente autorizada de la autoradio terminó con error de tiempo de espera de Windows (10060), también después de habilitar el acceso de red de esta sesión.
- No se confirmó la identidad `8227L_demo`, el HOME predeterminado ni Land/AppLand.
- No se instaló Drive Home 3.1, no se abrió ninguna aplicación y no se ejecutaron pruebas funcionales.
- No se cambiaron configuraciones, permisos ni componentes de la autoradio.
- Se solicitó desconectar únicamente el destino ADB autorizado; no se detuvo globalmente el servidor ADB.

## Pendiente

Restablecer conectividad con la autoradio en la misma red y confirmar su IP actual. No se exploraron otras direcciones ni dispositivos.

Una vez disponible: verificar identidad, Jancar como HOME con Land=93/AppLand=46, firma y paquete compatibles; respaldar el APK instalado y actualizar sin borrar datos. Solo entonces realizar las pruebas autorizadas.

La causa de red no está determinada: que la radio esté encendida no demuestra que conserve la misma IP ni que ADB TCP esté accesible. No hay evidencia para afirmar que Jancar o Drive Home hayan fallado.

No se generaron capturas ni mediciones reales en esta sesión. No puede confirmarse remotamente qué pantalla quedó visible.
