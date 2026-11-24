# Matriz de compatibilidad AC8227L

| Capacidad | Evidencia | Estado y límite |
|---|---|---|
| API 27/ARMv7/1024×600 | Fuentes, consultas y pruebas locales | Objetivo principal de esta unidad |
| Android12 anunciado | Propiedades contradictorias y framework 8.x | No acreditado; probablemente 8.1 |
| Actualización conservando datos | Instalaciones históricas y certificado | Comprobada para las actualizaciones registradas; no garantiza downgrade |
| HOME principal v3.2 | Consulta ADB 24/11/2026 | Confirmado, sin cambiarlo desde esta tarea |
| Seis diseños A–F | Renders y confirmación visual del usuario | Comprobados anteriormente; no retest actual |
| Cajón, búsqueda y favoritos | 50 pruebas 3.1 y uso estable confirmado | Implementados; medir rendimiento de forma repetible |
| GPS B/E | Pruebas de ciclo y confirmación del usuario | Funcional; exactitud en marcha no medida aquí |
| Radio FM | Apertura, audio normal y retorno en 3.2 | Comprobado con aplicaciones originales conservadas |
| Música USB | Reproducción manual y continuidad bajo diagnóstico | Comprobado; sin modificar archivos o volumen |
| Bluetooth OEM | UI/estado previo; pila Android separada | No comprobar llamadas, emparejamiento o AVRCP por inferencia |
| Metadatos USB/FM/BT | MediaSession opcional | Lectura física final pendiente |
| Carátula real | Detección de bitmap implementada | Sin resultado final de hardware |
| Volumen/control de transporte | Sin controles añadidos a A–F | No certificado; no simular funciones |
| Jancar y servicios | Instalados/procesos/bindings observados | Conservar; independencia no demostrada |
| Android Settings | Apertura explícita previa sin 5678 | Comprobada; no autorización de ajustes técnicos |
| Botón físico HOME | No incluido en la consulta actual | Pendiente de prueba autorizada |
| Suspensión/cámara/MCU/CANBUS | Fuera del alcance | Sin cambios, sin validación nueva |
| Restaurar Land/AppLand con HOME roto | Permisos/alternativas investigados | No existe método independiente validado |
| Netflix/Widevine | Diagnóstico histórico | Nivel DRM/certificación no demostrados; sin promesa de compatibilidad |
| Compilar copia saneada | Recursos retirados por derechos | Requiere restauración local y portabilidad Gradle; no checkout limpio validado |

Una actividad exportada es una entrada técnica, no prueba de que todas sus funciones sean accesibles sin permisos de sistema.
