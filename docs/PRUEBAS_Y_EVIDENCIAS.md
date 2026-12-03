# Pruebas y evidencias

## Evidencia vigente

v3.5: 118/118 Robolectric API27, 0 fallos/errores/omitidas, lint 0 errores/65 advertencias; sin emulador ni radio. v3.4: 91 pruebas locales; v3.3: 12 comprobaciones físicas informadas por usuario, fuentes y APK sin recuperar. [JSON](continuity-v35/APK_AND_TESTS.json) · [Matriz](continuity-v35/REGRESSION_MATRIX.md) · [Protocolo](VALIDACION_FISICA_V35.md). Capturas con fixtures y métricas locales no son resultados físicos.

---

**Antecedentes conservados:** priorizar actualización superior donde haya diferencias.

## Validación local histórica

La entrega v3.2 documenta **75 pruebas API 27**, cero fallos y Lint con cero errores y 68 avisos. Se completó una corrida de 75; después del último ajuste Bluetooth se repitieron 25 pruebas de integración, conservando 50 regresiones de componentes intactos. No se ejecutaron otra vez en esta tarea documental.

Las suites cubren entorno, ciclo GPS, render, resolución HOME, cajones, destinos OEM, diagnóstico, preferencias, ajustes, eventos táctiles y comportamiento visual. El detalle está en `evidencias/validacion_local_v3_2.json` y los informes históricos; las fuentes de pruebas están en `app/src/test/`.

Los renders Robolectric no son capturas de la radio. La prueba de 2.000 entradas y reciclaje tampoco mide FPS o memoria física. Separar siempre L, R y U al describir resultados.

## Evidencia física anterior

- Los seis HOME se mostraron correctamente y fluidos según el usuario.
- FM abrió, conservó audio normal y regresó mediante Atrás.
- Música USB se inició manualmente y continuó al volver a Drive Home y abrir el diagnóstico.
- La pila Bluetooth Android figuró apagada; no se infirió el estado del módulo OEM.
- La lectura final de sesiones con acceso especial sigue pendiente.
- UIAutomator no siempre logra inactividad en un HOME que actualiza GPS. Ese error instrumental no demuestra un crash; nunca reutilizar XML viejo como pantalla actual.

## Consulta actual: 24/11/2026

El registro [estado_radio_2026-11-24.json](evidencias/estado_radio_2026-11-24.json) sintetiza la salida real: identidad correcta, v3.2/code 11, Drive Home como HOME y actividad resumida, Jancar instalado y activo, Land 93/AppLand 46 y PSS 43.473 KiB. ADB se desconectó al terminar.

No se enviaron toques, intents de apertura, comandos de audio ni cambios de permisos. No se comprobó de nuevo cada función. El usuario informa funcionamiento; esa confirmación se distingue de las consultas técnicas.

## Próximas pruebas

Cada botón debe abrir solo su destino. Una mejora exige prueba local positiva/negativa, preservación A–F/GPS/preferencias y prueba física autorizada si depende de OEM. Si aparece otra aplicación, se pierde audio o hay fallos repetidos, detener las pruebas relacionadas y conservar evidencia.
