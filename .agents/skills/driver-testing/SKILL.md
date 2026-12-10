---
name: driver-testing
description: Elegir y revisar pruebas de Drive Home Extended, diferenciando resultados JVM/API27, emulador y autoradio. Usar para regresiones, lint o evidencias de una tarea concreta.
---

El contrato es [AGENTS.md](../../../AGENTS.md).
Relacionar el cambio con las suites existentes antes de añadir pruebas.
Consultar [compilación](../../../docs/COMPILACION.md) para el entorno funcional.

Para comprobar solo infraestructura usar `node scripts/driver.mjs check` y
`node --test scripts/driver.test.mjs`; no requieren Gradle ni generan APK.
Para resumir resultados JUnit ya existentes usar
`node scripts/driver.mjs test-report --reports RUTA`. El resumen cuenta únicamente
las suites presentes, no ejecuta pruebas y no certifica una suite completa.

Indicar comandos ejecutados, antigüedad/alcance de reportes, fallos y evidencia
que falta. Consultar [infraestructura](../../../docs/INFRAESTRUCTURA.md) si hace
falta activar una herramienta; no convertir un reporte previo en una prueba nueva.
