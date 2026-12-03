# Próximas mejoras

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
