# Drive Home AC8227L

**Native Automotive Launcher · Designed in Paraguay — Est. 2026**

Proyecto independiente para el Great Wall Voleex C30, dirigido por José Valdez, con ingeniería asistida por ChatGPT y Codex. Identidad institucional aprobada el 03/12/2026; licencia propia aún por elegir. [English](README.en.md) · [Autoría](AUTHORS.md)

## Estado al 3 de diciembre de 2026

| Evidencia | Resultado |
|---|---|
| Desarrollo | 3.5.0-experimental (15) |
| Validación local | 118/118 pruebas Robolectric API 27, lint 0 errores / 65 advertencias |
| Última validación física informada | 3.3.0 (13), 12 comprobaciones del usuario |
| v3.5 en autoradio | Pendiente; no instalada según informe |
| Multimedia | MediaController opt-in; Binder real bloqueado |
| GPS | Asíncrono, probado localmente |

La rama documental no modifica el APK ni el código. [Estado maestro](STATUS.md) · [Informe v3.5](docs/continuity-v35/REPORT.md) · [Matriz de regresión](docs/continuity-v35/REGRESSION_MATRIX.md).

## Plataforma y funciones

AC8227L / 8227L_demo, ARMv7 de 32 bits, Cortex-A7, aproximadamente 2 GiB RAM, pantalla 1024×600. SDK observado 27 (compatible con Android 8.1; etiqueta comercial Android 12 no acreditada). Java, Views y Canvas nativos. Paquete com.ac8227l.drivehome. Cajón horizontal reciclable, búsqueda, favoritos, iconos reales, fondos configurables y accesos a aplicaciones originales. Jancar permanece instalado y se preservan Land=93 / AppLand=46.

| Diseño | Identidad |
|---|---|
| A | CarPlay |
| B | Dashboard |
| C | Paginado |
| D | C30 Premium |
| E | C30 Digital |
| F | C30 Night |
| G | Media Center (experimental, nuevo en v3.5) |

A–F fueron comprobados físicamente por el usuario en v3.3; la continuidad de su código exacto no está recuperada. G, GPS asíncrono y controles estándar tienen pruebas locales; el contrato Jancar se inspeccionó estáticamente y se simuló, no se verificó contra el servicio real instalado. No se muestran metadatos ficticios en producción. [Diseños y evidencia](docs/DISENOS.md).

## Empezar aquí

[Índice central](docs/INDICE.md) · [Historial](CHANGELOG.md) · [Hoja de ruta](ROADMAP.md) · [Decisiones técnicas](docs/adr/README.md) · [Agentes](AGENTS.md) · [Continuidad](CONTEXTO_PARA_CHATGPT.md) · [Estrategia Git](docs/GIT_WORKFLOW.md).

## Compilación y recuperación

**El checkout no compila por sí solo.** Faltan 71 recursos privados (52 bitmaps y 19 iconos de prueba) y herramientas externas. Restaurar únicamente recursos autorizados con SHA-256 según EXCLUSIONES.json, comprobar que siguen ignorados, proporcionar la clave histórica fuera de Git y seguir [compilación](docs/COMPILACION.md) y [migración de PC](docs/CONTINUIDAD_Y_RESPALDO.md). La reconstrucción registrada produjo entradas ZIP iguales, no APK bit a bit idéntico. No hay APK distribuido aquí. No sustituir la firma ni desinstalar si difiere de la instalada.

[Instalación y recuperación](docs/INSTALACION_Y_RECUPERACION.md) · [Protocolo de firma](docs/continuity-v35/SIGNATURE_PROTOCOL.md) · [Validación física propuesta](docs/VALIDACION_FISICA_V35.md).

## Licencias y privacidad

Repositorio privado. Licencia propia pendiente; no se concede por este README una licencia de distribución. Se preservan MIT de BricksOpenLauncher y The Unlicense de la referencia web-gdl. APK propietarios solo como evidencia local. [Atribuciones](THIRD_PARTY_NOTICES.md) · [Recursos](docs/LICENCIAS_Y_RECURSOS.md) · [Seguridad](SECURITY.md). Los 71 informes históricos saneados permanecen en docs/historico; no confundirlos con los recursos excluidos.
