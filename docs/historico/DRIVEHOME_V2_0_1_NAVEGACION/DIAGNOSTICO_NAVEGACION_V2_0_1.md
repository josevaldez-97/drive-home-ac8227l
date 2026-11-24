> Informe histórico saneado. Su estado corresponde a su fecha; consultar ESTADO_ACTUAL.md para la situación vigente. Algunos enlaces a binarios/evidencias originales son referencias al archivo local privado y no se distribuyen.

# Drive Home v2.0.1 — diagnóstico y corrección de navegación

## Resultado y límite

APK corregido preparado y firmado; **no instalado**. Se corrigió un defecto reproducible de callbacks de controles obsoletos. Las 12 pruebas locales pasan, incluidos toques por coordenadas en los seis diseños. La causa exacta de la apertura inesperada de Música en la autoradio **no queda demostrada**: el registro físico no capturó la secuencia de eventos del menú. Este APK es un candidato para verificar esa incidencia posteriormente, no una resolución certificada en hardware.

No se ejecutaron comandos ADB durante esta investigación. Jancar, HOME, Land/AppLand, MCU/CANBUS y la instalación de la unidad quedaron sin intervención. La integración visual del Voleex C30 permanece detenida.

## Evidencia revisada y diagnóstico

Se revisaron el informe PRUEBA_REAL_DRIVEHOME_V2_0.md, las capturas de CarPlay antes/después del toque y Enter, Música OEM posterior y Jancar final, además del código de producción y las pruebas anteriores.

La captura física mostraba barra OEM de66px y área útil1024×534. El botón ⋮ tiene límites comprobados `[975,72][1010,103]`; `(992,87)` cae dentro. La transformación para un control en y de diseño es `y_pantalla=66+round(y_diseño×534/600)`. No hay evidencia de que ese toque concreto se haya dirigido a Música. No debe reutilizarse una coordenada de otra pantalla sin verificarla.

V2.0 ya usa controles Android nativos: no hay WebView, puente JavaScript ni rutas HTML ejecutadas en el APK. legacy_v11_assets contiene material histórico fuera de src/main, no empaquetado. Se comprobó de nuevo el APK resultante: sin HTML/JS/CSS, referencias WebView ni librerías nativas que exijan ARM64.

El menú está vinculado a admin(); el botón multimedia a openTarget("music"). No existe una conversión directa entre esas rutas. Los destinos OEM predeterminados siguen en OemIntegration y las asociaciones guardadas no se borran.

**Defecto demostrado:** los listeners de administración, barra lateral y módulo multimedia ejecutaban acciones sin comprobar que su View siguiera perteneciendo a la pantalla activa. Las tarjetas principales tenían una espera temporal y comprobación de HOME; otros controles carecían de esa protección. Después de abrir Administración, la prueba conservó una referencia al botón multimedia anterior y ejecutó su callback: la versión original envió music. El control ya estaba retirado de la interfaz. Esto reproduce una vulnerabilidad ante callbacks obsoletos, no prueba que Android haya entregado exactamente ese callback durante la sesión real.

La prueba inicial de altura falló por una ventana de ensayo cuya altura del padre no estaba fijada. Se ajustó el fixture antes de concluir: con altura coherente, los toques normales de menú y tarjetas pasaron en el código original a600 y534px, en A–F. Se conserva ese primer ensayo como NO_CONCLUYENTE y no se presenta como fallo del escalado de producción. El ensayo posterior sobre código original terminó con2 pruebas,1 fallo: callback multimedia obsoleto. Ver ANTES_CORRECCION.xml/log.

## Corrección

- Cada reconstrucción de pantalla aumenta una generación de navegación y cancela entradas pendientes.
- Todos los botones, tarjetas, controles laterales, iconos y páginas usan un listener común que comprueba: actividad reanudada, misma generación, control todavía descendiente del root y transición de350ms terminada.
- Long press y Enter del reloj comprueban también vigencia del control.
- Un gesto iniciado antes de reconstruir la pantalla se cancela; su liberación no puede activar el nuevo contenido. Se conserva la cancelación del clic al deslizar el cajón.
- Registro técnico local DriveHomeNav con pantalla, generación y nombre de control. No registra coordenadas GPS, contactos, búsquedas ni nombres de aplicaciones del usuario. Facilitará distinguir el origen de una apertura en una futura prueba.
- Versión2.0.1/code5; el encabezado de Administración toma la versión de BuildConfig. Paquete y certificado conservados. Sin nuevas actividades, permisos o rutas OEM.

No se cambiaron posiciones, tamaños, iconos, fondos, fotografías o distribución de los seis diseños. Se comparó byte a byte, mediante SHA256, la totalidad de recursos res: **53 archivos idénticos**. Las referencias aprobadas anteriores tampoco se modificaron. El texto de versión del menú es el único cambio visual previsto.

## Pruebas locales

Gradle8.4 / JDK17 / SDK34, modo offline; Robolectric API27. assembleDebug, testDebugUnitTest y lintDebug: BUILD SUCCESSFUL. **12 pruebas,0 fallos,0 omitidas**; lint sin Error/Fatal (59 avisos). Ver XML, JSON y log completos.

| Cobertura | Comprobación |
|---|---|
| Menú y tarjetas A–F | Eventos ACTION_DOWN/UP con fuente touchscreen, centros derivados de límites reales de las vistas; alturas600 y534. Cada acceso envía exactamente una función; Apps permanece dentro de Drive Home |
| Selectores | Las36 combinaciones de diseño de origen/destino; solo cambia estilo, sin apertura OEM |
| Controles auxiliares | Multimedia, mapas de Dashboard, todas las barras laterales, Android Settings, Bluetooth, Jancar, Video y retorno interno; destinos exclusivos |
| Eventos obsoletos | El callback multimedia retirado no abre Música, en los seis estilos |
| Gesto interrumpido | DOWN anterior a reemplazo de pantalla y UP posterior no activan otra función, en A–F |
| Iconos del cajón | Fixtures FM/Música con componentes exportados; cada icono inicia exclusivamente su paquete en los seis diseños |
| Regresiones anteriores | Doce renderizados Android nativos, persistencia de diseño, búsqueda/filtros/páginas, swipe sin lanzamiento accidental, Atrás y Jancar |
| Integración OEM | Componentes públicos, rechazo de permisos/exportación inválida, YouTube oficial sin sustituto navegador |
| GPS/entorno | Calidad y antigüedad de lecturas simuladas y Canvas nativo; sin solicitar ubicación real |

Las pruebas sustituyen aplicaciones OEM por fixtures y registran intents: no reproducen servicios de vehículo, interceptores táctiles OEM, audio, hardware GPS ni funcionamiento de la radio física. El botón de activación GPS y sus consecuencias no se ejercitan como acceso OEM en esta matriz. La variante534 modela el área útil bajo la barra; no emula todo el firmware Jancar.

## Archivos modificados

1. NativeDriveActivity.java: validación común, generaciones, cancelación de gestos/entradas y trazas técnicas.
2. app/build.gradle:2.0.1/code5, generación BuildConfig y salida de capturas separada.
3. VisualAndBehaviorTest.java: espera virtual de transición antes de pulsar; conserva pruebas y renderizados.
4. TouchNavigationTest.java: cinco nuevos tests con matrices de toques, rutas exclusivas y eventos obsoletos.

Copias en ARCHIVOS_MODIFICADOS/, diff en CAMBIOS_NAVEGACION.patch y proyecto completo sin caches/SDK/claves en DriveHome_v2.0.1_fuentes.zip. El proyecto2.0 original permanece intacto.

## APK y próxima verificación

- Archivo: DriveHome_AC8227L_v2.0.1_debug.apk; 352428bytes.
- Paquete com.ac8227l.drivehome;2.0.1/code5; minSdk27. Sin bibliotecas nativas, compatible a nivel de empaquetado con ARMv7. API27 verificada localmente.
- Certificado SHA256 cbbb8d675628c975d3f775a897e4548761b6864b326f28f046e971c07c80d080, igual al de2.0 instalada. Firma verificada con apksigner.
- SHA256 `c0df3d163ea7ddbbd1ba3f00d13fb1915f05217ff24e31e9729ac23c19bb5caf`.
- Único permiso ACCESS_FINE_LOCATION, ya existente. Manifest idéntico: no ofrece HOME ni autoarranque. **No se instaló ni se solicitó permiso nuevo.**

La futura prueba requiere autorización separada de instalación. Primero verificar unidad, HOME93/46 y firma, actualizar con conservación de datos; después un solo operador abre ⋮ y se captura Administración antes de tocar otro control. Registrar DriveHomeNav junto al foco para establecer qué acción produjo cada apertura. Si aparece Música sin una ruta music registrada, investigar el evento externo/OEM; si aparece con esa ruta, identificar su control y secuencia. No usar taps/Enter pendientes de la pantalla anterior. Volver a Jancar ante cualquier discrepancia.

Hasta completar esa comprobación física, no declarar resuelta definitivamente la incidencia ni continuar la integración visual del C30. No se cambia HOME para probar este candidato.
