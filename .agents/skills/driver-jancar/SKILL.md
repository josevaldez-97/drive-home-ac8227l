---
name: driver-jancar
description: Investigar contratos OEM Jancar o revisar una integración autorizada de Drive Home usando evidencias locales, DEX y JADX en lectura.
---

Usar [AGENTS.md](../../../AGENTS.md) como contrato central.

Buscar primero el contrato y mapa OEM existentes en docs/INTEGRACION_JANCAR.md y docs/mapa_oem_detallado.md. Para material autorizado, preferir el MCP Craft Anything existente: android_classes_find, android_class_show, android_class_users_find y android_method_show(java_source=true). Consultar [infraestructura](../../../docs/INFRAESTRUCTURA.md) para límites y evidencia.

Registrar clase, firma, sobrecarga y origen de cada conclusión. Contrastar Java interpretado por JADX con instrucciones DEX y separar referencias directas de reflexión/JNI. Una llamada o callback simulado no verifica comportamiento físico. Esta Skill no autoriza ejecutar órdenes OEM ni operar la radio. Publicar únicamente conclusiones sanitizadas, sin APK ni fuentes privadas.
