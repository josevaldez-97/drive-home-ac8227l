# Próximas mejoras

## Prioridades vigentes al 2026-12-03

| Prioridad | Acción | Cierre |
|---|---|---|
| P0 | Verificar APK instalado v3.3 y firma | Respaldo y certificado cotejados; autorización antes de instalar |
| P0 | Continuidad privada | Restauración independiente de recursos, firma y fuentes |
| P0 | Consolidación documental | Revisar identidad, derechos, licencia y secretos |
| P1 | Validación física v3.5 | A–G, HOME, Atrás, GPS, Jancar, multimedia y persistencia |
| P1 | Rendimiento | PSS y tiempos físicos comparables |
| P2 | Portabilidad y CI | Segunda PC y recursos autorizados, sin claves/ADB en CI |
| P3 | Mejoras justificadas | Sin rediseñar A–F ni duplicar funciones |

Investigaciones separadas: Jancar, launchers libres API27, Netflix ARMv7/DRM y firmware oficial. No instalar por suposición ni habilitar Binder real. [Protocolo](docs/VALIDACION_FISICA_V35.md).

---

**Antecedentes conservados:** priorizar actualización superior donde haya diferencias.

Estabilizar esta misma aplicación para esta misma autoradio. Conservar A–F y G, GPS y aplicaciones originales; no iniciar otro launcher o reproductor.

| Prioridad | Trabajo | Criterio de cierre |
|---|---|---|
| P0 | Revisar publicación | Licencia y activos revisados; cuenta, nombre y visibilidad definidos |
| P0 | Portabilizar compilación y firma | Checkout limpio compila, clave externa y certificado compatible |
| P1 | Cerrar diagnóstico v3.2 | Acceso especial comprobado y resultados reales de Música/FM/Bluetooth |
| P1 | Validar HOME principal | Retornos, ciclo de vida y GPS estables; botón físico comprobado por separado |
| P1 | Medir rendimiento | Varias muestras comparables de arranque, PSS y cajón |
| P2 | Automatizar regresiones | API 27, A–F, navegación, favoritos y persistencia; sin instalar desde CI |
| P2 | Pulir búsqueda, favoritos y accesibilidad | Sin duplicar catálogo ni degradar gestos o iconos |
| P3 | Retirar código histórico | Dependencias revisadas y regresiones visuales/funcionales aprobadas |

Los controles MediaController ya existen bajo preferencia experimental y pruebas locales; falta validar las sesiones físicas. Binder permanece bloqueado. No investigar temas ocultos como siguiente mejora mientras falte recuperación. Cada tarea debe ser pequeña, verificable y documentada.

## Regla de alcance

No incrementar versión por cambios menores de documentación. Mantener ramas y commits descriptivos; reservar APK y releases para cambios funcionales justificados y suficientemente probados.
