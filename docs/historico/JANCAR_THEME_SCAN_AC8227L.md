> Informe histórico saneado. Su estado corresponde a su fecha; consultar ESTADO_ACTUAL.md para la situación vigente. Algunos enlaces a binarios/evidencias originales son referencias al archivo local privado y no se distribuyen.

# Exploración visual de temas Jancar — AC8227L

Fecha: 23 de octubre de 2026. Sesión aproximadamente 16:25–16:36, America/Asuncion.

## Resultado y alcance real

**Se generó una galería automática de 19 miniaturas del selector nativo, pero no se completó la prueba solicitada de aplicar 15–20 HOME.** No se aplicó ningún diseño nuevo. Se mantuvieron `Land=93`, `AppLand=46`, Jancar como HOME y su proceso PID 1197.

La galería distingue las miniaturas del fabricante de las capturas reales del escritorio. No se guardaron miniaturas bajo nombres `Land_XXX.png` inventando una correspondencia no comprobada. `Land_093.png` y `Land_093_FINAL.png` son capturas reales del HOME original.

## Estado inicial y respaldo de esta sesión

Se confirmó `adb devices -l`: target autorizado con estado `device`, producto full_8227L_demo y modelo 8227L_demo. Todas las operaciones posteriores especificaron ese target. No se consultó la TV Box XQ4.

| Comprobación | Inicial | Final |
|---|---|---|
| HOME predeterminado | com.android.launcher3/com.jancar.launcher.act.ActLauncher | Igual |
| Actividad en primer plano | ActLauncher | ActLauncher |
| Proceso | com.android.launcher3, PID 1197 | Mismo PID 1197 |
| Land | 93 | 93 |
| AppLand | 46 | 46 |
| Configuración completa del launcher | Copiada a la PC | Semánticamente idéntica |
| Escritorio | Original visible | Original visible, selector cerrado |

En `JANCAR_THEME_PREVIEWS/` se guardaron ESTADO_INICIAL.json, ESTADO_INICIAL_ivi-launcher.json, ESTADO_FINAL.json y las dos capturas del original. El respaldo previo del APK y las demás configuraciones continúa disponible en JANCAR_RESPALDO_20261023.

El usuario confirmó que el vehículo estaba estacionado y permanecería así.

## Automatización del selector nativo

El análisis local del APK identificó callbacks onLongClick que llaman a `Act_Launcher.popThemeDlg`. El manifest declara únicamente la actividad principal; no se acreditó una actividad temática independiente exportada.

Sobre el escritorio original 1024×600, el siguiente gesto abrió el selector sin abrir funciones del vehículo:

```text
adb -s <ID_ADB_AUTORADIO_CONFIRMADO> shell input swipe 335 495 335 495 900
```

Estas coordenadas se verificaron únicamente sobre el diseño original observado. No deben reutilizarse a ciegas en otros HOME.

Se observó que el selector marca en azul **Home 32**, cuya miniatura coincide con el escritorio original, mientras la configuración registra **Land=93**. Una pulsación sobre esa entrada ya seleccionada no cambió la configuración. Por tanto, no se supuso que “Home 32” significara Land 32. La numeración visible depende de la lista que presenta Jancar.

Para navegar dentro del carrusel se usaron gestos horizontales a altura 430, exclusivamente sobre las miniaturas. Se capturaron 19 páginas, desde Home 01–03 hasta la última, que contiene solo Home 55. **El catálogo visible en esta sesión tiene 55 entradas, frente a los 266 paquetes horizontales presentes en el APK.** No se modificaron filtros, listas, cliente ni parámetros para exponer otros recursos.

`uiautomator dump /dev/tty` no pudo obtener un estado inactivo: devolvió `ERROR: could not get idle state`. No se insistió con extracción de jerarquía ni se instalaron herramientas. Se usaron capturas ADB y revisión visual de sus páginas.

## Por qué se detuvo la aplicación de diseños nuevos

1. El método nativo `switchTheme` llama a `setFixThemeApp`, que puede asociar otro catálogo AppLand a un HOME. **No se pudo garantizar el requisito de conservar AppLand=46 en diseños distintos del original.** No se intentó forzar esa combinación editando archivos.
2. El archivo `/jancar/config/ivi-launcher.json` tiene propietario root:system y permisos 664. Una consulta `test -w` devolvió estado 1: el shell ADB no puede escribirlo. La copia de respaldo no constituye una vía ejecutable de restauración por ADB sin privilegios.
3. Volver a abrir ActLauncher recupera la actividad, pero no revierte Land si el diseño guardado causa pantalla negra o un fallo al reconstruir la UI. No se acreditó una vía independiente del launcher para restaurar 93/46 en ese supuesto, sin root, cambios de permisos, reinicio o importación de ajustes.
4. Los rótulos visibles no ofrecen todavía una correspondencia completa con los IDs Land. Aplicar números ordinales suponiendo que fueran IDs tampoco permitiría excluir con certeza los diseños asociados a rutas CAN observadas en el análisis previo, como 161/188/196.

Estos son límites comprobados o incertidumbres concretas de esta unidad; no significan que todos los otros temas sean incompatibles. Se priorizó conservar el estado recuperable antes de iniciar un lote de cambios cuyo procedimiento de emergencia no estaba validado.

## Galería y muestra visual

Archivo: **JANCAR_THEME_GALLERY.html**. Funciona localmente, permite buscar por número o estilo y enlaza cada PNG completo. No necesita conexión ni publica las imágenes. Debe mantenerse junto a la carpeta JANCAR_THEME_PREVIEWS.

Se eligió una miniatura por página: Home **02, 05, 08, 11, 14, 17, 20, 23, 26, 29, 32, 35, 38, 41, 44, 47, 50, 53 y 55**. El HTML encuadra esas miniaturas sin editar los PNG de origen. Las capturas completas permiten ver además los diseños vecinos.

| Home visible | Land acreditado | Familia visual observada en miniatura | Estado |
|---|---|---|---|
| 02 | No determinado | Clásico, panel superior y cuadrícula | Solo preview |
| 05 | No determinado | Multimedia violeta, accesos inferiores | Solo preview |
| 08 | No determinado | Cuatro baldosas grandes | Solo preview |
| 11 | No determinado | Panel de vehículo, reloj y Bluetooth | Solo preview |
| 14 | No determinado | Instrumentos circulares y vehículo | Solo preview |
| 17 | No determinado | Paneles multimedia y accesos de vehículo | Solo preview |
| 20 | No determinado | Paneles claros, reloj y fila de accesos | Solo preview |
| 23 | No determinado | Cuatro accesos grandes y barra lateral | Solo preview |
| 26 | No determinado | Cuadrícula de apps sobre fondo negro | Solo preview |
| 29 | No determinado | Cuatro tarjetas verticales de colores | Solo preview |
| 32 | 93, original | Música, FM, reloj, navegación y fila inferior | Preview y HOME original observado |
| 35 | No determinado | Música/reloj sobrios, fila de accesos | Solo preview |
| 38 | No determinado | Vehículo grande y velocímetro | Solo preview |
| 41 | No determinado | Accesos con franja neón magenta | Solo preview |
| 44 | No determinado | Reloj y accesos sobre carretera | Solo preview |
| 47 | No determinado | Cuadrícula de nueve baldosas | Solo preview |
| 50 | No determinado | Radio/música de colores, reloj lateral | Solo preview |
| 53 | No determinado | Vehículo, música, reloj y carretera | Solo preview |
| 55 | No determinado | Reloj grande y panel BT Music | Solo preview |

Las horas, frecuencias, carátulas, vehículos y mensajes dentro de las miniaturas son ejemplos del catálogo. No son evidencia de datos o servicios funcionando en esos temas.

## Temas válidos, errores y límites de las observaciones

- **HOME real comprobado:** Land 93, con AppLand 46. Se dibuja en 1024×600 con los módulos e iconos originales presentes. No se activaron los controles para probar sus funciones en esta fase.
- **Diseños nuevos aplicados y validados:** ninguno.
- **Miniaturas de la muestra:** 19 visibles, sin cuadros completamente vacíos en las miniaturas seleccionadas. La última página tiene dos espacios sin entrada porque solo contiene Home 55; eso no demuestra un fallo de tema.
- **Crash o cambio de PID durante la captura:** no observado; PID 1197 en las 19 muestras y al final.
- **Botones ausentes, widgets rotos, escalado incorrecto o retorno de otros HOME:** no evaluados. Una miniatura ilustrativa no permite acreditar esos puntos.
- **Resolución:** el selector y el HOME original están capturados a 1024×600. No se certifica que los otros diseños se adapten correctamente solo porque sus previews aparezcan en esa pantalla.
- **RAM:** no se comparó consumo por tema porque no se aplicaron diseños nuevos. El proceso original siguió residente; no se hizo una prueba de rendimiento.

## Candidatos visuales para una segunda ronda

Por apariencia del catálogo, no por funcionamiento demostrado:

1. **Home 23:** cuatro accesos grandes, organización sencilla.
2. **Home 20:** aspecto claro, paneles separados y accesos distinguibles.
3. **Home 26:** cuadrícula convencional, menos protagonismo de indicadores de vehículo.
4. **Home 35:** música y reloj con presentación sobria.
5. **Home 50 o 55:** alternativas multimedia más modernas, pendientes de legibilidad real.

Las opciones 11, 14, 38 y 53 se basan visualmente en vehículo/velocidad; no son la primera elección mientras se pretende evitar dependencias de esos widgets. Home 47 presenta accesos Car Info y Steering Wheel: su presencia no implica un cambio de MCU, pero esos accesos no deben accionarse en una prueba estética.

Antes de aplicar uno se necesita acreditar su ID Land, su asociación AppLand y una recuperación que funcione si no puede usarse el selector. No se recomienda instalar auxiliares, modificar APK ni probar escritura sobre configuraciones protegidas para resolverlo durante esta sesión.

## Cierre y recuperación

Se cerró el diálogo con una pulsación Atrás y se capturó `Land_093_FINAL.png`. Se verificó visualmente el escritorio original, con su fondo, módulos e iconos. No fue necesario restaurar valores: **93/46 permanecieron activos durante toda la exploración**.

Los hashes remotos finales coinciden con el respaldo previo:

```text
ivi-launcher.json  68786fff7c4d7808c2e002d484b300d309f08034155c83fb3ad95058bdcbf4ba
ivi-customer.ini   ec4e44aa742619a4644f935a0e2d86f53136e3f6b25204447028702eca3cf94e
ivi-settings.ini   db800f819f4d5760b83a244df8116cf64401ea7b9ba26d21468b71c01139b296
```

Comando ya conocido para recuperar únicamente la actividad HOME, **no su configuración temática**:

```text
adb -s <ID_ADB_AUTORADIO_CONFIRMADO> shell am start -n com.android.launcher3/com.jancar.launcher.act.ActLauncher
```

No fue necesario ejecutarlo en el cierre. No hubo root, cambio de permisos, instalaciones, cambios de HOME, reinicios, escrituras directas de configuración, modificaciones de firmware/APK ni acciones sobre MCU/CANBUS o funciones del vehículo. El análisis y las capturas quedaron en la PC.

## Archivos de evidencia

- `JANCAR_THEME_PREVIEWS/Land_093.png` y `Land_093_FINAL.png`: pantallas reales inicial/final.
- `Selector_001.png` a `Selector_019.png`: páginas reales del selector.
- `CATALOGO_LOTE_*.json`: hora, PID y valores Land/AppLand consultados por página.
- `MUESTRA_VISUAL.json`: relación de las 19 miniaturas mostradas en la galería.
- `ESTADO_INICIAL*.json` y `ESTADO_FINAL.json`: comprobaciones de esta sesión.

**Pendiente del objetivo original:** el lote de 15–20 HOME aplicados y capturados a pantalla completa. La galería entregada permite comparar estilos automáticamente, pero no sustituye esa prueba funcional ni debe interpretarse como su éxito.
