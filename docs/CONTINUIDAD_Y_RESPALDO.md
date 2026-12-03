# Migración a otra computadora

GitHub es fuente central de código saneado y documentación, no respaldo íntegro del entorno privado. Clonar la rama experimental o documental según tarea, fijar commit, leer STATUS, AGENTS, índice y [compilación](COMPILACION.md). No copiar el historial completo privado a GitHub.

Inventario de respaldo privado (a verificar por titular/Codex): APK canónico v3.5, APK v3.4, APK instalado v3.3 si se recupera, clave histórica y acceso de recuperación, 71 recursos exactos, bundles locales, toolchain y registros originales. Separar claves de código, cifrar respaldos, conservar dos copias independientes y probar restauración en otra carpeta. No afirmar que ya existen dos copias recuperables sin verificar.

Restaurar recursos según EXCLUSIONES.json con SHA-256 y git check-ignore; detenerse ante diferencias. 71/71 coincidencias informadas en [evidencia](continuity-v35/71-resource-verification.csv), no verificadas nuevamente aquí. Usar clave externa y comparar certificado. No confundir hash del APK con huella del certificado. Comprobar dependencias y ejecutar pruebas sin radio, registrar comandos, versiones, resultados y limitaciones. La reconstrucción v3.5 local tuvo entradas ZIP iguales pero contenedor distinto. No prometer reproducibilidad bit a bit.

Antes de actualizar la radio, recuperar versión y firma instalada siguiendo [protocolo](continuity-v35/SIGNATURE_PROTOCOL.md). No desinstalar ni bajar versión por fuerza. Respaldo APK no garantiza respaldo de preferencias (allowBackup=false). Preservar Jancar y vía de retorno. Registrar estado con evidencia nueva, no reemplazar históricos.
