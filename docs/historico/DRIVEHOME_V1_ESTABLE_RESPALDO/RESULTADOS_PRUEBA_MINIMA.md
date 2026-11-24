> Informe histórico saneado. Su estado corresponde a su fecha; consultar ESTADO_ACTUAL.md para la situación vigente. Algunos enlaces a binarios/evidencias originales son referencias al archivo local privado y no se distribuyen.

# Drive Home v1.0 — prueba mínima real

Inicio: 23/10/2026. Cierre verificado: 24/10/2026, America/Asuncion.

## Resultado

- ADB autorizado, identidad 8227L_demo / ac8227l comprobada.
- Antes de instalar: Jancar HOME, Land=93 / AppLand=46. No existía com.ac8227l.drivehome.
- Instalación normal sin -r: Success. No se reemplazó ningún paquete.
- Drive Home abrió y figuró en primer plano.
- WebView: primera captura blanca durante la carga; una captura posterior mostró CarPlay dibujado. No se concluye fallo permanente de WebView por la primera captura.
- CarPlay: visualmente comprobado en captura real 1024×600. No se hicieron pruebas extensas de sus accesos.
- Administración: se abrió con pulsación larga en el reloj; se observaron los destinos OEM preparados.
- Dashboard: NO validado. Tras intentar cambiarlo y salir de Administración apareció Radio FM. No se tocaron emisoras, volumen ni controles. La causa no se determinó y no se atribuye de manera concluyente a Drive Home, al firmware o a la secuencia de pulsaciones.
- Se realizó una única reapertura de Drive Home: la captura muestra su cajón de aplicaciones reales, no Dashboard. No se presenta como una captura de ese diseño.
- Se detuvo la exploración de Dashboard para respetar el límite de uso y la instrucción de no investigar extensamente.

## Cierre

Se abrió explícitamente Jancar por su componente conocido. Se verificaron HOME predeterminado y actividad en primer plano de Jancar, PID 1197, Land=93 / AppLand=46. La captura final permite comprobar visualmente el escritorio original.

Drive Home queda instalado como app normal. No se cambió el HOME, no se reinició, no se deshabilitaron componentes ni se modificó configuración OEM. El intento de cambio de estilo pudo afectar únicamente a preferencias propias de Drive Home; no se inspeccionaron para ampliar esta prueba.

## Incidencia registrada para retomar

El registro acotado al proceso de Drive Home contiene un error Chromium `eglChooseConfig failed with error EGL_BAD_ATTRIBUTE` durante la apertura. Después hubo interfaz renderizada: ese mensaje aislado no demuestra un fallo fatal ni explica por sí mismo el desvío a FM. No se investigó ni corrigió en esta sesión.

Pendiente: repetir únicamente el cambio a Dashboard en una sesión posterior, observando la actividad en primer plano entre acciones, y obtener su captura real. No se declara aprobada esa parte.

## Archivos

- CarPlay_REAL.png: CarPlay real, renderizado.
- 01_CarPlay.png: primera captura blanca de carga, conservada como evidencia; no muestra el diseño.
- 01b_Apertura_verificacion.png: original de la captura CarPlay posterior.
- 02_Administracion.png: Administración real.
- 03_Incidencia_FM.png: pantalla FM inesperada; no es Dashboard.
- 04_Reapertura_DriveHome.png: cajón de apps de Drive Home tras la reapertura.
- 05_Jancar_FINAL.png: escritorio original al cerrar.
- estado.json, cierre.json y errores_acotados.txt: resultados y registro mínimo.

## Reversión propuesta, no ejecutada

Para salir, usar HOME o abrir com.android.launcher3/com.jancar.launcher.act.ActLauncher. Solo con autorización futura, retirar únicamente com.ac8227l.drivehome si se desea; no tocar Jancar, KISS ni aplicaciones OEM.
