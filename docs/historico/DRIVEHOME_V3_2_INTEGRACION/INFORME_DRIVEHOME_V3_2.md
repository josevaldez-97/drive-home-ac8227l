> Informe histórico saneado. Su estado corresponde a su fecha; consultar ESTADO_ACTUAL.md para la situación vigente. Algunos enlaces a binarios/evidencias originales son referencias al archivo local privado y no se distribuyen.

# Drive Home 3.2 — integración nativa con Jancar

Fecha: 2026-10-27. Base: v3.1 confirmada estable por el usuario. Rama local v3.2.

## Resultado

Implementada y compilada v3.2.0-experimental/code11, package com.ac8227l.drivehome, con la firma original. APK experimental sin instalar. No se ejecutó ADB ni se consultó o modificó la autoradio.

Se conserva la identidad visual: los seis renderizadores HOME A–F y todos los recursos son iguales a 3.1. GPS, ConfigStore, favoritos, cajón paginado y catálogo nativo permanecen idénticos. Se añadió solo un botón en Ajustes → Accesos que abre un diagnóstico separado.

## Funciones implementadas

- Resolución pública de los componentes originales con comprobación de exportación, habilitación y permisos. El diagnóstico utiliza la misma validación que los accesos; no abre apps al consultar disponibilidad.
- Registro en memoria del retorno a Drive Home después de un lanzamiento y una pausa/reanudación. No cambia tareas, no intercepta HOME/Atrás y no asegura qué pantalla estuvo visible en otra app.
- Consulta Bluetooth Android del adaptador y de perfiles agregados A2DP/HFP, sin dispositivos, nombres, direcciones, contactos, llamadas, exploración ni emparejamiento.
- Observación opcional de MediaSession/MediaController: título, artista, estado publicado y presencia de bitmap de carátula, sin órdenes multimedia. Solo para paquetes Jancar y la pila Android Bluetooth.
- Sesiones centrales múltiples separadas y sin atribuirlas automáticamente a FM/Música. Falta de datos, revocación, destrucción y desconexión producen estados explícitos, nunca datos inventados.
- Retirada de callbacks y limpieza de metadatos al pausar o cerrar el diagnóstico. No se guardan títulos, artistas ni carátulas en disco o logcat.
- Guardas de ciclo de vida y generación de diálogos para que una interacción antigua no prepare acceso ni abra ajustes después de volver a HOME, incluso si se abre un diálogo nuevo.

No se añadieron reproductores, controles de transporte o volumen a A–F. Las aplicaciones originales siguen proporcionando esas funciones.

## Verificado localmente

- **75 tests API27, cero fallos, errores o tests omitidos.** Incluyen todas las regresiones de 3.1 y 25 pruebas nuevas de integración. La corrida completa de 75 pasó; tras acotar la consulta Bluetooth se repitieron las 25 de integración. Los 50 tests de los componentes intactos se conservan de la corrida completa, con XML separados por ejecución.
- Lint: **0 errores, 68 avisos**. Se conserva el objetivo API27 para distribución privada, no publicación Play Store.
- Seis HOME, Ajustes y cajones: 30 renders nativos locales de 1024×600. No son capturas de la radio. Las apps/iconos del test son fixtures y respaldos, no un inventario vivo.
- Arte, renderizadores HOME, GPS, preferencias, favoritos, paginación y catálogo protegidos mediante comparación de fuentes/hashes con 3.1.
- Paquete y certificado coinciden con el APK 3.1 respaldado; versionCode10 → 11. Compatibilidad estática de actualización, sin probar instalación en esta etapa.
- minSdk/targetSdk27, sin bibliotecas nativas que exijan ARM64. Compatible en principio con el runtime ARMv7 del proyecto.
- Servicio opcional desactivado por defecto y protegido por BIND_NOTIFICATION_LISTENER_SERVICE. No se hereda consentimiento del listener antiguo de v2.1.

La primera compilación detectó errores de import/tipado en los nuevos tests; se corrigieron. La segunda pasó 73 tests y Lint detectó una comprobación de permiso Bluetooth no visible en el punto de llamada; se añadió la comprobación explícita. Como la anotación del SDK34 todavía se aplicaba a la ruta API27, esa ruta se aisló en legacyProfile, con permiso BLUETOOTH comprobado y rechazo de SDK31+. Solo ese método lleva SuppressLint(MissingPermission); la consulta Bluetooth se limita a API27–30; en SDK31+ no accede al adaptador y devuelve no implementada, sin permisos CONNECT. Se repitió la validación final. Se conservan los logs de esas etapas. El aviso de decodificador de imagen incompleta pertenece a una prueba negativa de importación de fondo inválido.

## No demostrado en hardware

| Capacidad | Estado |
|---|---|
| Aperturas FM/Música/BT desde versiones anteriores | Comprobadas anteriormente, conservadas por componente explícito |
| UI/audio y retorno de esas apps desde 3.2 | Pendiente de prueba física autorizada |
| Título/artista/estado de Música USB durante reproducción | Disponible si el productor publica MediaMetadata/PlaybackState; no demostrado en esta radio |
| Metadatos FM | No demostrados; frecuencia de sintonía no equivale a título de canción |
| Metadatos Bluetooth | No demostrados; no se presume A2DP/AVRCP ni coincidencia con el módulo OEM |
| Carátula | Se detecta un bitmap publicado; no se presenta una imagen decorativa como carátula |
| Controles multimedia dentro del HOME | No implementados ni habilitados |
| Independencia de Jancar y servicios críticos | No demostrada; conservar todos los componentes originales |
| HOME físico, suspensión, cámara, CANBUS, MCU | Fuera de la prueba; sin cambios |

El informe v2.1 real quedó parcial y solo registró sesiones centrales sin metadatos antes de reproducir. No se convierte esa lectura en una conclusión universal ni en evidencia de reproducción verificada.

## Acceso y permisos futuros

BLUETOOTH es un permiso normal nuevo para consultar la pila en API27, limitado hasta SDK30. Debe revisarse antes de cualquier instalación futura. No se solicita BLUETOOTH_ADMIN ni permisos de contactos/teléfono. ACCESS_FINE_LOCATION y su lógica se conservan.

El acceso a sesiones requiere consentimiento en la app, preparación de su propio componente y activación manual en Android. No se concede automáticamente. Aunque no se analicen notificaciones, el sistema puede entregarlas al listener autorizado. La observación de sesiones solo ocurre con el diagnóstico visible; el listener podría quedar enlazado mientras siga habilitado y autorizado. Desactivar consulta opcional retira ese componente. En dispositivos low-RAM API27 se bloquea la preparación.

No se envían comandos desconocidos ni se accede a SDK/Binder privado, radio hardware, MCU o CANBUS. No hay Internet en el manifiesto.

## Archivos

- DriveHome_AC8227L_v3.2.0_experimental.apk
- CODIGO_FUENTE/ y DriveHome_v3.2.0_fuentes_y_pruebas.zip: proyecto completo sin clave de firma ni cachés.
- 01_MAPA_OEM_Y_SERVICIOS.md: inventario extraído de las evidencias previas, 29 componentes.
- 02_INTERFACES_IMPLEMENTADAS_Y_LIMITES.md: contratos públicos, privacidad y fuentes oficiales.
- 03_RIESGOS_Y_PRUEBAS_FISICAS_PENDIENTES.md: próxima prueba y recuperación.
- GALERIA_LOCAL_V3_2.html y CAPTURAS_LOCALES/: renders API27.
- EVIDENCIAS/: XML JUnit, Lint, manifiesto del APK, firmas, hashes y mapeo estático previo.
- CAMBIOS_V3_2.patch y VALIDACION_V3_2.json.
- RESPALDOS/: APK y fuentes 3.1.

## Rendimiento

La observación de sesiones no se inicia al abrir HOME. No hay sondeo periódico. Los datos del estrés del cajón y de render son mediciones JVM/Robolectric, no PSS/RSS ni FPS de la autoradio. No se afirma una mejora porcentual o una cifra de RAM real. Medir el coste del listener con autorización y comparar con 3.1 en condiciones equivalentes queda pendiente.

## Licencias

No se incorporó código externo nuevo. Se mantienen los componentes y avisos de licencia heredados de 3.1, incluidos los activos de atribución de la base MIT. No se incluye SDK propietario Jancar ni código GPL nuevo. El inventario contiene datos técnicos de las copias existentes; no distribuye firmware ni APK OEM.

## Recomendación

La siguiente etapa debe probar únicamente consulta y navegación con el vehículo estacionado, después de revisar el nuevo permiso Bluetooth y autorizar el APK concreto. Mantener los accesos a las apps originales. No añadir controles o metadatos a HOME hasta observar una fuente real estable y distinguir las sesiones centrales. No cambiar HOME ni 93/46.

Firma SHA256: cbbb8d675628c975d3f775a897e4548761b6864b326f28f046e971c07c80d080

APK SHA256: 7b1f5fc41d0e06e550936da4f85e06b8b0950ce7de464cdab8b924cb946ce9fb
