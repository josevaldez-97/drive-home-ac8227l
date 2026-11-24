> Informe histórico saneado. Su estado corresponde a su fecha; consultar ESTADO_ACTUAL.md para la situación vigente. Algunos enlaces a binarios/evidencias originales son referencias al archivo local privado y no se distribuyen.

# Viabilidad: integrar Jancar en Drive Home o A–F en Jancar

Estudio separado, local, sin alterar Land93/AppLand46 ni el launcher OEM. Se revisaron los informes previos de temas, mapeo de HOME internos y recuperación.

Jancar utiliza paquetes internos assets/*.ogg que en realidad son contenedores ZIP con layouts raw/page_main.xml y recursos cifrados, un runtime propio y asociaciones Land/AppLand. Se hallaron266 HOME horizontales, no266 puntos públicos de extensión. Los recursos Java/XML nativos de Drive Home no son archivos que Jancar pueda interpretar directamente.

No se encontró en los artefactos inspeccionados una API documentada para registrar un tema externo arbitrario, un plugin de layouts o importar diseños A–F conservando el APK y la configuración protegida. No es una prueba de inexistencia absoluta: haría falta documentación/herramienta oficial del fabricante y un contrato de importación específico para esta versión. No se intentó descifrar, modificar ni reempaquetar Jancar.

| Alternativa | Viabilidad observada | Reversión y límites |
|---|---|---|
| UI Drive Home + APIs Android + apps OEM | Prototipo funcional local para sesiones que publiquen datos/acciones y volumen Android; OEM real condicionado | Volver a Jancar; revocar acceso de notificaciones y desactivar componente propio. No cambia Land/AppLand |
| UI Drive Home + SDK/Binder OEM directo | Rutas estáticas identificadas; acceso, contrato y efectos sin validar | No incorporado ni ensayado; exportado no equivale a contrato seguro. Requiere documentación OEM antes de comandos |
| Incorporar A–F a Jancar sin cambiar APK | No existe mecanismo documentado identificado en este material | No hay procedimiento reversible validado para importar o restaurar layouts nuevos |
| Reempaquetar Jancar o sustituir sus assets | Fuera de alcance y prohibido en esta tarea | Compromete firma, UID y recursos; no se realizó |
| Cambiar a un HOME oculto existente | No incorpora A–F y no satisface el objetivo | Tampoco hay recuperación temática independiente validada; no se probó |

Recomendación: continuar con Drive Home como app normal y conservar intactos Jancar y sus servicios. Validar primero sesiones y volumen Android, con el vehículo estacionado y una sola fuente a la vez. Si el OEM no publica metadatos, conservar el acceso original y solicitar al fabricante una interfaz documentada. No hay una razón demostrada para actualizar firmware, cambiar HOME o alterar93/46.
