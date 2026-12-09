## Plan maestro integral · 09/12/2026

Rama experimental/drivehome-visual-personalization, base 9506ebb. Primer incremento: alternancia IMedia 17 con validación de ruta, órdenes explícitas 15/16 separadas, reconexión tras timeout sin repetir órdenes, acceso Multimedia en H–N, nombres retirados de HOME y carga rápida en PYG con el kilometraje estimado existente.

Pendientes: validación física IMedia/GPS, personalización integral, centro de control por carátula, viajes automáticos y ampliación de estadísticas. Conservar la firma histórica, Jancar y el code24.

# Instrucciones permanentes para agentes

## Fase aprobada code24 — 07/12/2026

Base experimental aprobada por el usuario: 9983d62. La fase de controles persistentes y componentes nativos esta completada; no repetirla. Fuente final probada: 085c38cc9903d33dca490bb938a46e973cdf91d5. Entrega candidata24, 281 pruebas, lint0/100. Leer primero docs/v40/componentes-nativos-code24/CONTINUIDAD.md y NEXT_TASK.md. Esta APK fue solicitada expresamente y conserva firma/recursos; no es una autorizacion para instalarla automaticamente. La candidata23 permanece intacta. Mantener la rama experimental y main/OEM intactos.


## Continuidad compartida — 2026-12-07

Estas reglas son comunes para Codex, Copilot, Antigravity y ChatGPT. Leer primero
`NEXT_TASK.md`, `PLANS.md`, `STATUS.md` y
`docs/v40/consolidacion-funcional-2026-12-06/CONTINUIDAD.md`.
Base de esta fase: `5f541d6`, rama `experimental/consolidacion-funcional-20261206`.
La auditoría está en la rama `docs/auditoria-integral-20261206`, directorio
`docs/auditoria-2026-12-06/`; es análisis del código23, anterior a las 73 pruebas
multimedia del checkpoint. No volver a implementar correcciones ya presentes.

Conservar las **14 carátulas A–N**, Java/Android Views, API27, firma histórica,
preferencias, motores existentes y recursos privados. Antes de actualizar:
comprobar rama, HEAD y cambios, hacer fetch y conservar cualquier trabajo ajeno.
No hacer reset, clean ni sobrescribir archivos locales. No instalar herramientas
antes de comprobar JDK17, Gradle8.4, SDK34/Build Tools34 y las cachés existentes.
Los recursos originales excluidos y la clave son locales: nunca publicarlos.

Continuar por incrementos verificables según `PLANS.md`. La autorización permite
modificaciones reversibles, pruebas, compilación y publicación experimental;
no exige confirmar cada decisión ordinaria. No modificar main ni servicios OEM.
Al terminar cada incremento, actualizar `NEXT_TASK.md` con commit de fuente,
pruebas efectivamente ejecutadas, bloqueos y siguiente acción concreta. Separar
evidencia física del usuario, pruebas locales y supuestos. No afirmar que un
callback simulado demuestra recepción real del servicio.

El usuario informó la desinstalación de Drive Home el 05/12: no tratar la entrega
code23 como actualización obligatoria. La copia limpia preparada en Escritorio
permanece intacta; no generar ni instalar otra APK por rutina.

## Antes de trabajar

Leer README, STATUS, ROADMAP, CHANGELOG y la ficha técnica en docs/. Consultar el mapa OEM y los informes existentes antes de repetir investigaciones. Proyecto exclusivo AC8227L/8227L_demo, independiente de XQ4.

## Contratos que deben conservarse

- Paquete `com.ac8227l.drivehome`, certificado de actualización, datos y preferencias.
- Catorce diseños A–N, identidad visual C30, GPS, iconos originales, favoritos y cajones paginados.
- La base3.x usa vistas Android nativas; los assets WebView de1.x son históricos. No suponer una WebView activa sin revisar código.
- Radio FM, Música y Bluetooth abren aplicaciones originales mediante componentes verificados. No inventar metadatos ni reintroducir reproductores decorativos.
- Jancar, Land93/AppLand46 y todos los servicios críticos permanecen intactos.

## Seguridad

No ejecutar ADB, instalar, cambiar permisos, abrir apps o tocar controles por el solo hecho de compilar. Requiere autorización explícita de la tarea. Si se autoriza ADB, confirmar estado device, modelo/hardware y usar siempre -s sobre la radio verificada. No root, flash, remount, reboot, MCU/CANBUS/cámara, borrado de datos, force-stop OEM, selección HOME automática ni comandos propietarios desconocidos.

No conceder accesos especiales automáticamente. La existencia de un proceso o sesión no prueba funcionalidad ni independencia. No intentar HOME ocultos sin recuperación independiente validada. No ejecutar scripts históricos sin revisar sus efectos.

## Método permanente

1. Leer antecedentes y definir un problema concreto y criterio de aceptación.
2. Crear una rama y modificar el código existente de manera acotada.
3. Probar compatibilidad API27, navegación, A–N, GPS y persistencia según el alcance.
4. Distinguir prueba local, observación física y confirmación del usuario.
5. Documentar resultados y límites; actualizar STATUS y CHANGELOG.
6. Registrar mediante commits descriptivos y conservar recuperación.

No generar nuevos proyectos, ZIP completos o APK públicos por cada ajuste menor. No crear versiones sin justificación funcional. No hacer push cuando la tarea esté pendiente de revisión.

## Licencias y archivos privados

Mantener las atribuciones MIT heredadas. No incorporar GPL o código sin licencia sin evaluar obligaciones. No publicar claves, APK OEM, firmware, datos del USB, direcciones personales ni assets excluidos. Revisar EXCLUSIONES.json y docs/LICENCIAS_Y_RECURSOS.md. La clave original permanece local; nunca reemplazarla para facilitar compilación.
