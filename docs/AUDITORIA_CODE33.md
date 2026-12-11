# Auditoría física de code32 para code33

La unidad 8227L_demo ejecutaba com.ac8227l.drivehome 4.0.0-extended.7, código 32, SDK mínimo y objetivo 27. APK instalado SHA-256 1c69ca0b71d66502bfb5490380b55665426777f21fe82f744c843f7ab37f3e65. Certificado histórico SHA-256 cbbb8d675628c975d3f775a897e4548761b6864b326f28f046e971c07c80d080.

El buffer crash y Dropbox data_app_crash no devolvieron una excepción atribuible a Drive Home. El buffer de eventos registró seis cierres del paquete con motivos stop y remove task. No se pudo asociar ninguno con el segundo retorno desde Música. Hubo excepciones de Google Play Services sin vínculo demostrado con el incidente. Sin traza atribuible no se puede clasificar el síntoma como excepción Java, fallo nativo, ANR o falta de memoria.

Muestra única de memoria: PSS total 39770 KiB (38,8 MiB), Java 3900 KiB, nativa 13928 KiB en el resumen, swap PSS 53 KiB. Pantalla 1024×600, densidad 160, zona estable observada (0,66) a (1024,600), 1024×534. Android mostró solicitudes de ubicación de Drive Home. Quedan por verificar el fix y la medición en movimiento. No se midieron cambios de PSS entre ciclos ni se reprodujeron los defectos gráficos.

## Captura dirigida

Con el vehículo estacionado, iniciar una captura privada de logcat desde los buffers main, system, crash y events, con timestamps y sin borrar buffers. Tomar el PID y PSS en HOME al inicio. José abre Música y regresa con Inicio dos veces, registrando el segundo exacto de cada transición y qué muestra la pantalla. Capturar PID, actividad superior, PSS y servicios después de cada regreso. Conservar la primera traza completa asociada, incluidos los eventos de ActivityManager. Si el PID se conserva, examinar recreación de actividad y callbacks antes de atribuir el síntoma a la muerte del proceso. Publicar únicamente el extracto saneado.

Sin causa verificada, este checkpoint contiene documentación. No hay cambios de código, pruebas nuevas ni APK code33.

## Captura en vivo

La captura ADB conservó los buffers de Android. José aplazó la secuencia manual. Las muestras en reposo mostraron MainActivity en primer plano. No hubo evidencia para atribuir el cierre a una transición de Música ni para justificar una corrección.

## Área útil y fase visual

La ventana reportó mStable=(0,66)-(1024,600), equivalente a 1024×534 con barra superior visible. Es un área útil dependiente de la interfaz del sistema. Drive Home permite ocultar esa barra. Queda pendiente medir los insets y los límites efectivos en ambos modos. La futura adaptación debe usar el área disponible para widgets, instrumentos, fondos y dock, y conservar las proporciones de los velocímetros.

## Secuencia automatizada sobre code32

Se confirmó 8227L_demo, hardware ac8227l y Drive Home 4.0.0-extended.7 (32). Logcat se capturó en vivo sin borrar buffers. Se completaron diez ciclos abriendo Música original por componente y regresando mediante KEYCODE_HOME, seguidos de Música → FM → Música → HOME. Las 25 muestras, incluida la inicial, conservaron el PID 24762 y las transiciones mostraron las actividades esperadas. No se reprodujo el cierre.

PSS inicial 44509 KiB y final 45094 KiB. Durante la secuencia se observaron muestras en primer y segundo plano, sin un ensayo controlado de acumulación. El servicio de medios OEM y tres sesiones Android se observaron durante la captura. El volcado mostró una vinculación de Drive Home con el servicio al inicio y dejó de mostrarla después de la primera apertura de Música, incluso en el HOME final. Esto describe las muestras del servicio, sin confirmar la recepción de callbacks, el estado interno de IMedia ni la causa de un cierre. La secuencia usó apertura explícita por ADB y no ejercitó los botones internos del launcher ni verificó audio.

La evidencia original se conserva localmente. Sin reproducción del cierre, se mantiene el código de code32 como referencia.

## Pérdida de IMedia al regresar mediante Inicio

José confirmó que la música continúa sonando cuando Drive Home deja de mostrar información. Se pulsó dos veces el icono real de Música del HOME visual y se regresó con KEYCODE_HOME. Ambas entradas abrieron com.jancar.music/.activity.MainActivity. Logcat registró am_new_intent para MainActivity a las 20:26:08 y 20:26:46, con PID 24762 conservado. La vista ya mostraba «Sin reproducción» al comenzar y siguió así en ambos regresos. No hubo una muestra inicial con título, portada o progreso visibles, ni se midió la frecuencia FM ni el incremento de callbacks en esta secuencia.

En code32, NativeDriveActivity.onPause detiene el coordinador y libera la vinculación. onStart/onStop gestionan el receptor de cambios de paquetes. El intent HOME recibido por onNewIntent llama MediaPanel.close, que marca el panel como cerrado permanentemente. El siguiente onResume llama MediaPanel.resume, que retorna inmediatamente por ese indicador. Por eso, con la misma Activity, no vuelve a iniciar IMedia ni se ejecuta la consulta de fuente del enlace. El audio OEM tiene un ciclo de vida independiente.

Code33 cierra solo diálogos al recibir HOME. La destrucción de Activity conserva el cierre definitivo. La conexión vuelve a consultar la fuente en el registro inicial y mantiene la protección existente por generaciones. Se acotan a cinco los reintentos automáticos consecutivos, con reinicio al comenzar un ciclo nuevo, al cambiar el consentimiento, en consulta manual o cuando una consulta termina correctamente. Las órdenes y la decodificación OEM quedan fuera del cambio.

## Compilación local

Code33 4.0.0-extended.8 compiló para API 27 con el certificado histórico. SHA-256 del candidato: 43c9278bf58f595f650e8fe7041c8265b168e80d0c1d349b0816fca030c0ea3f. La suite no está validada: se observó un timeout en extendedArtworkMetadataAndPlaybackReachProviderAndSurvivePolling. El candidato queda para desarrollo hasta cerrar la validación. No se instaló.

## Validación del candidato firmado

La suite API 27 original terminó con 313 de 314 pruebas aprobadas y un timeout en la prueba de carátula. La primera repetición individual quedó bloqueada por output.bin abierto. Tras cerrar la suite previa, la repetición de esa única prueba aprobó 1 de 1 sin recompilar la APK. El timeout no se reprodujo de forma individual, resultado compatible con sensibilidad al tiempo o a la carga del entorno.

La suite original aprobó la regresión de dos retornos a HOME, con un registro de callback y una consulta inicial de fuente por nuevo enlace. Por inspección, start reinicia el contador de reintentos en un nuevo ciclo, con hasta cinco reintentos automáticos consecutivos. Queda pendiente comprobar en la autoradio la recuperación tras agotarlos. Lint registró 0 errores y 116 advertencias. El SHA-256 del candidato y el certificado histórico coinciden con los registrados. Code32 permanece como respaldo local.
