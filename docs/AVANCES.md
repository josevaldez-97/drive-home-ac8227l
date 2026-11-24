# Avances y pendientes

**L:** prueba local. **R:** observado en radio. **U:** confirmado por el usuario. Los informes históricos describen el estado de su fecha; el estado vigente está en ESTADO_ACTUAL.md.

| Etapa | Avance | Estado |
|---|---|---|
| Diagnóstico | ADB, identidad, API, ABI, memoria y pantalla | R; identidad reconfirmada el 24/11/2026 |
| Almacenamiento | El 97 % correspondía al USB externo | R histórico |
| Jancar | Mapa de actividades y servicios independientes | R y análisis de APK |
| Android Settings | Apertura sin 5678 y regreso | R + U |
| KISS | Coexistencia temporal y audio con Jancar conservado | R + U histórico; no interfaz definitiva |
| Temas | Respaldo y distinción entre recursos, selector y Land | L + R; temas ocultos no autorizados como seguros |
| Recuperación | Shell lee el JSON; no se validó restauración independiente | Limitación documentada |
| Drive Home 1.x | CarPlay, Dashboard y accesos originales | Evolución conservada en informes |
| 2.0/2.0.1 | Seis diseños y correcciones de navegación | Pruebas y regresiones documentadas |
| 2.1 | Investigación multimedia opcional | Experimental; controles no certificados |
| 2.2/2.2.1 | Sin paneles decorativos, C30, personalización y GPS persistente | Implementado; conservar base visual y lógica GPS |
| 3.0 | Candidato HOME y núcleo nativo | Pruebas locales; no implica validación del botón físico |
| 3.1 | Cajón nativo, búsqueda, favoritos y persistencia | 50 pruebas API 27; estable según U |
| 3.2 | Diagnóstico OEM separado del diseño | 75 pruebas API 27 históricas; prueba física parcial |
| Estado actual | v3.2 como HOME y primer plano; Jancar activo en 93/46 | R, 24/11/2026 |
| Documentación | Fuentes, ficha, historial, pruebas y plan centralizados | Preparado para revisión; no publicado |

## Pendientes

- [ ] Cerrar la prueba de sesiones v3.2 y comprobar el estado real del acceso especial.
- [ ] Completar la tabla de metadatos Música/FM/Bluetooth con resultados reales.
- [ ] Validar retorno, ciclo de vida y GPS con Drive Home como HOME principal.
- [ ] Medir arranque, PSS y fluidez en condiciones repetibles.
- [ ] Comprobar el botón físico HOME y reposo/reanudación en una prueba autorizada.
- [ ] Revisar licencias de código y activos antes de publicar.
- [ ] Validar una compilación desde checkout limpio y con clave externa.
- [ ] Elegir cuenta, nombre y visibilidad del repositorio.

Cada avance nuevo debe registrar fecha, versión/commit, problema, cambio, evidencia L/R/U, pruebas y limitaciones. Actualizar también ESTADO_ACTUAL y CHANGELOG.
