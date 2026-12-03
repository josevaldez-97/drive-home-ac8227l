# Estrategia Git y versiones

Repositorio privado josevaldez-97/drive-home-ac8227l. main conserva la consolidación v3.2 (19f952c); experimental/drivehome-v3.5-native conserva fuentes saneadas v3.5 (base documental 388fa296b5ee0420dfa2b0d93b379e7b5c6ae636). docs/drivehome-v3.5-consolidation parte de dicha base y solo contiene documentación. No fusionar sin aprobación. Preservar baseline-v3.1, feature/drivehome-v3.2-integration, history-v31/drivehome-v3.0, history-v31/v3.1 y v3.2.

La rama local completa consolidation/v3.4-quality y bundles privados no se suben. El APK v3.5 canónico corresponde al commit local 19df4439e47d0a67791d6f7a1532db9c0d093305; equivalente código saneado f259df8b438de37b9727c5712db92a7ead66d84b. [Correspondencia](continuity-v35/PUBLICATION_CODE_COMMITS.txt) · [Hashes](continuity-v35/APK_AND_TESTS.json). El commit de documentación no representa una nueva compilación.

Convención propuesta: docs:, fix:, feat:, test:, perf:, chore:; etiquetas solo para commits y binarios acreditados. No inventar etiquetas v1/v2/v3.3. No force push, reescritura histórica ni modificación de autores. Revisar diff antes de PR; no fusionar automáticamente. main debería protegerse tras aprobación. No crear release ni activar CI ahora. CI futura: dependencias y recursos autorizados, pruebas API27 y lint; sin claves privadas ni instalación desde CI. Firma de commits y firma APK son independientes; no generar claves.

Antes de publicar: verificar licencia, recursos, historial y secretos, pruebas físicas, SHA-256 y certificado, release notes y límites de compatibilidad. Mantener privado hasta autorización expresa.

## Integración aprobada — 2026-12-03

El titular aprobó la consolidación. Se integra únicamente en experimental/drivehome-v3.5-native mediante avance rápido de la rama documental, previa verificación de que todos los cambios son Markdown. main se mantiene como referencia histórica v3.2: su avance incluiría código experimental, todavía sin validación física. No se crean versiones, etiquetas, releases ni claves. La licencia propia sigue sin elección concreta; la aprobación general no designa una licencia.
