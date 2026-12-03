# Registro de decisiones de arquitectura (ADR)

Registro retrospectivo basado en evidencias existentes, no nuevas implementaciones. Cada fila expresa contexto, decisión, motivo, consecuencia y evidencia.

| ADR | Contexto y decisión | Justificación y consecuencias | Evidencia |
|---|---|---|---|
| 001 | Migración de WebView histórica a Views/Canvas Java nativos | Rendimiento y continuidad HOME; no retirar legado sin revisar dependencias | [Arquitectura](../ARQUITECTURA.md) |
| 002 | Conservar Jancar y API 27 | Hardware SDK27; evitar permisos privilegiados y conservar recuperación | [Ficha](../AUTORRADIO_AC8227L.md) |
| 003 | A–F conservados, G añadido sin selección automática | Respetar identidad y preferencias; siete diseños requieren regresión física | [Informe](../continuity-v35/REPORT.md) |
| 004 | MediaProvider/coordinador y MediaController opt-in | Una sesión viva, revalidación de token, sin mezcla de proveedores; acceso manual requerido | [Informe](../continuity-v35/REPORT.md) |
| 005 | Binder en cuarentena, endpoint inyectado solo en pruebas | Contrato estático no acredita permisos ni servicio real; no bind en producción | [Contrato](../continuity-v35/JANCAR_CONTRACT.md) |
| 006 | GPS IPC en trabajador serial, generaciones y watchdog 6 s | Protege main; no aborta IPC nativo bloqueado ni garantiza recuperación del chip | [Rendimiento](../continuity-v35/LINT_AND_PERFORMANCE.md) |
| 007 | Catálogo único, LRU 2 MiB y reciclado de iconos | Evitar duplicación y asignaciones en UI; métricas físicas pendientes | [Rendimiento](../continuity-v35/LINT_AND_PERFORMANCE.md) |
| 008 | Preservar certificado histórico y paquete | Evitar pérdida de datos; firma instalada v3.3 desconocida, detener si difiere | [Firma](../continuity-v35/SIGNATURE_PROTOCOL.md) |
| 009 | Publicar solo historial saneado, excluir 71 recursos | Derechos y privacidad; checkout no autónomo, restauración privada | [Publicación](../continuity-v35/PUBLICATION.md) |
| 010 | No declarar v3.5 estable físicamente | 118 pruebas locales no equivalen a ARMv7 real; falta validar hardware | [Matriz](../continuity-v35/REGRESSION_MATRIX.md) |

Cambios futuros: registrar fecha, contexto, alternativas, decisión, consecuencias y evidencia; no sustituir estas decisiones retrospectivamente.
