# Matriz de pruebas
| Escenario | Prueba propuesta | Criterio de aceptación | Estado |
|---|---|---|---|
| GPS permiso | Revocar/conceder desde ajustes, volver | Estado correcto y un registro activo | Pendiente física |
| GPS muestras | Inyectar edad/exactitud/hasSpeed límite | Rechazo trazable, sin velocidad inventada | Pendiente nueva regresión |
| GPS navegación | HOME→ajustes→vehículo→HOME 20 veces | Sin pérdida de suscripción por página interna | Pendiente |
| GPS servicio | Activar/desactivar seguimiento y salir | Un propietario y liberación al terminar | Pendiente física |
| IMedia handshake | Callback síncrono en registro/solicitud | Metadatos aceptados tras conexión válida | Pendiente regresión |
| IMedia controles | Menú y centro con estado conocido/desconocido | Acción coherente, rechazo visible, sin reenvío | Menú validado por usuario |
| IMedia navegación | Configuración interna y retorno | Proveedor conservado en ámbito acordado | Defecto estático identificado |
| Fuentes | USB→FM→BT→Android | Sin datos residuales ni selección ambigua | Pendiente física |
| Diseños | A–N con textos largos y sin datos | Sin recortes, acciones y preferencias independientes | Pendiente |
| Persistencia | Cierre, reinicio, importación inválida | Datos íntegros, operación atómica | Pruebas históricas locales |
| Rendimiento | Arranque/cajón/cambio/PSS/CPU | Base medida, objetivo acordado y comparación | Sin medición actual |
Los 256 tests y lint 0 errores/106 advertencias proceden de la entrega histórica código23. No se presentan como ejecución de esta auditoría.
