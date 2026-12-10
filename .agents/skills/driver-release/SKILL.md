---
name: driver-release
description: Preparar una entrega autorizada de Drive Home Extended con procedencia, pruebas, firma y recuperación verificables. Usar para checkpoint o APK solicitado.
---

Usar [AGENTS.md](../../../AGENTS.md) como contrato central.

Determinar si la entrega es fuente, documentación o APK: generar APK solo cuando el encargo lo permita. Consultar [compilación](../../../docs/COMPILACION.md) únicamente para builds autorizados; reutilizar la firma histórica local.

Vincular la entrega a rama y SHA; revisar diff, exclusiones, resultados efectivamente ejecutados y advertencias. Para APK solicitado, comprobar paquete, versionCode, API y certificado del artefacto concreto, calcular SHA-256 y explicar instalación/recuperación según el dispositivo. Instalar requiere alcance explícito. Publicar en la rama autorizada usando driver-github y comprobar SHA remoto y CI por separado. No confundir reporte previo con validación nueva.
