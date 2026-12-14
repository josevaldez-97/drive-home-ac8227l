# F00 — Cierre documental y puertas de ejecución | v1.1
14/12/2026. Doce etapas aprobadas; F00 documental consolidada; F00 operativo abierto. F01 no autorizada ni iniciada. Este paquete no autoriza publicación, ramas, fetch, worktrees, compilación ni código.

## Estado
- Completado: planificación, maestro, kit, anexo visual, verificación remota R4, informes C1/C2/notebook, dependencias principales, lista inicial de protección, reparto propuesto, actualización documental v1.1.
- Pendiente: publicación autorizada de documentación, copias independientes R4, compilación de referencia R4 en notebook; aprobación final de contratos/reparto F01. PC principal aplazada; emulador/scrcpy no localizados en notebook. No bloquear documentación por ello, pero sí exigir evidencia de emulación/física antes de RC.

## Próximas puertas (no ejecutar todavía)
1. José revisa paquete y autoriza publicación documental separada si desea; confirmar SHA remoto antes de operaciones. No incluir datos privados ni clave. El paquete técnico Markdown es el material destinado a GitHub; el maestro y PDF son referencias para dirección.
2. Autorizar preparación de worktrees independientes de R4 (no modificar Code36 ni checkout Cloud anterior; no sobrescribir cambios). Verificar SHA exacto y estado de contenido, herramientas, manifiestos y recursos privados; detener ante diferencias. Ramas Code38 propuestas no creadas.
3. Autorizar baseline R4 en notebook; usar toolchain comprobado y firma histórica, copiar únicamente recursos ausentes verificados a worktree nuevo; detener si hash difiere. Ejecutar assembleDebug/testDebugUnitTest/lintDebug conforme a script verificado. Script escribe local.properties; nunca ejecutarlo en revisión de solo lectura. Registrar logs, pruebas, advertencias, APK SHA256, certificado, package, versionCode/min/target. No instalar en autoradio ni desinstalar aplicación. No afirmar compilación exitosa hasta evidencia.
4. Revisar y aprobar contratos C01–C06 y propiedad; confirmar archivos existentes, cierre de dependencias y lista permitida. Acordar punto de integración. Autorizar F01 explícitamente y emitir tareas solo entonces.
5. F01 gate: pruebas de contrato, compatibilidad y regresión, diff protegido, compilación y checkpoint recuperable. F02 depende de gate F01. Emulación y validación física obligatorias antes de RC final. Recuperación de respaldo antiguo real se mantiene aplazada hasta entorno estable y prueba ficticia satisfactoria.

## Fuentes y alcance
Informes de los tres agentes proporcionados por José; consultas directas GitHub previas fijadas a R4; documentos v1.0 y anexo visual F00. No hubo nueva inspección de máquina, compilación, cambio GitHub ni ejecución de programación al redactar v1.1. Propuestas técnicas no son resultados implementados.
