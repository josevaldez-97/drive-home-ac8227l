# Instrucciones permanentes para agentes

## Actualización v3.5 — reglas vigentes

Leer [contexto](CONTEXTO_PARA_CHATGPT.md), [estado](STATUS.md), [índice](docs/INDICE.md) y [ADR](docs/adr/README.md). Conservar A–F y G índice 6, GPS asíncrono, MediaController opt-in y Binder bloqueado en producción. No root, shared UID system, ICar/ISystem, firmware, MCU, CANBUS, ACC o cámara; conservar Jancar y Land93/AppLand46. Verificar firma instalada antes de instalar; no desinstalar ante discrepancia. Titular: José Valdez; ChatGPT documentación/arquitectura, Codex implementación/pruebas. No crear v3.6 por documentos, no fusionar main, no force push, no publicar recursos privados, claves o historial completo. Identidad y licencia requieren aprobación.

---

**Antecedentes conservados:** priorizar actualización superior donde haya diferencias.

## Antes de trabajar

Leer README, STATUS, ROADMAP, CHANGELOG y la ficha técnica en docs/. Consultar el mapa OEM y los informes existentes antes de repetir investigaciones. Proyecto exclusivo AC8227L/8227L_demo, independiente de XQ4.

## Contratos que deben conservarse

- Paquete `com.ac8227l.drivehome`, certificado de actualización, datos y preferencias.
- Seis diseños A–F, identidad visual C30, GPS funcional B/E, iconos originales, favoritos y cajones paginados.
- La base3.x usa vistas Android nativas; los assets WebView de1.x son históricos. No suponer una WebView activa sin revisar código.
- Radio FM, Música y Bluetooth abren aplicaciones originales mediante componentes verificados. No inventar metadatos ni reintroducir reproductores decorativos.
- Jancar, Land93/AppLand46 y todos los servicios críticos permanecen intactos.

## Seguridad

No ejecutar ADB, instalar, cambiar permisos, abrir apps o tocar controles por el solo hecho de compilar. Requiere autorización explícita de la tarea. Si se autoriza ADB, confirmar estado device, modelo/hardware y usar siempre -s sobre la radio verificada. No root, flash, remount, reboot, MCU/CANBUS/cámara, borrado de datos, force-stop OEM, selección HOME automática ni comandos propietarios desconocidos.

No conceder accesos especiales automáticamente. La existencia de un proceso o sesión no prueba funcionalidad ni independencia. No intentar HOME ocultos sin recuperación independiente validada. No ejecutar scripts históricos sin revisar sus efectos.

## Método permanente

1. Leer antecedentes y definir un problema concreto y criterio de aceptación.
2. Crear una rama y modificar el código existente de manera acotada.
3. Probar compatibilidad API27, navegación, A–F, GPS y persistencia según el alcance.
4. Distinguir prueba local, observación física y confirmación del usuario.
5. Documentar resultados y límites; actualizar STATUS y CHANGELOG.
6. Registrar mediante commits descriptivos y conservar recuperación.

No generar nuevos proyectos, ZIP completos o APK públicos por cada ajuste menor. No crear versiones sin justificación funcional. No hacer push cuando la tarea esté pendiente de revisión.

## Licencias y archivos privados

Mantener las atribuciones MIT heredadas. No incorporar GPL o código sin licencia sin evaluar obligaciones. No publicar claves, APK OEM, firmware, datos del USB, direcciones personales ni assets excluidos. Revisar EXCLUSIONES.json y docs/LICENCIAS_Y_RECURSOS.md. La clave original permanece local; nunca reemplazarla para facilitar compilación.
