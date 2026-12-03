# Referencias externas y reutilización efectiva

## Referencias vigentes

[Auditoría web-gdl](continuity-2026-12-03/REFERENCE_AUDIT.md) y [contrato](continuity-v35/JANCAR_CONTRACT.md) son las referencias Jancar más recientes. Mantener líneas separadas: integración Jancar, launchers libres API27, Netflix ARMv7/DRM y firmware oficial. Estas últimas son investigaciones pendientes, no recomendaciones de instalación. Verificar licencias por componente; no ejecutar scripts externos ni flashear.

---

**Antecedentes conservados:** priorizar actualización superior donde haya diferencias.

Revisión documental del 24/11/2026. Se reutilizan los informes previos; solo se hizo una búsqueda puntual de las referencias nuevas que no aparecían en esos informes. No se descargó ni ejecutó firmware o herramientas OEM. Las licencias deben revisarse por componente y revisión, no por asociación de nombres.

## Launchers estudiados anteriormente

| Proyecto | Revisión registrada | Uso en Drive Home |
|---|---|---|
| [BricksOpenLauncher](https://github.com/dimskiy/BricksOpenLauncher) | f66e039bae8b85c2534f83b593490c1633234f86 | Adaptación Java del catálogo de apps, MIT; atribución conservada |
| [OpenLauncher](https://github.com/OpenLauncherTeam/openlauncher) | d86d23e14f8a045efad41fa5dd1de3c6250b4541 | Referencia; no incorporación directa acreditada |
| [carlauncher](https://github.com/jdvne/carlauncher) | 81939adccfb8bed310efe87b4421f34999b0aaaf | Referencia; no incorporación directa acreditada |
| [openlauncher-audi](https://github.com/komkovla/openlauncher-audi) | 3e7ebe2458725d57f488b4cb937bd0f2262903e4 | Referencia; no incorporación directa acreditada |

KISS se probó como aplicación coexistente con Jancar; no se copió su código ni se eligió como interfaz definitiva. Olauncher quedó como alternativa estudiada. Consultar los informes históricos para compatibilidad y límites; no asumir una licencia del código no incorporado sin revisar su revisión exacta.

## Jancar y Autochips

El conocimiento útil proviene de la unidad y las copias locales analizadas: actividades públicas y servicios centrales, integración de audio y metadatos, JSON 93/46, y permisos que impiden restauración directa por shell. No se redistribuyen APK OEM, SDK privilegiados ni firmware. Compartir nombres de componentes y conclusiones no autoriza copiar implementaciones propietarias.

## LibreHU

[Organización oficial](https://github.com/LibreHU) y [kernel AC8257](https://github.com/LibreHU/android_kernel_autochips_ac8257_4.9). Referencia de investigación sobre Jancar/Autochips; el trabajo revisado del kernel se dirige a AC8257/UJC201, no acredita compatibilidad con nuestra AC8227L. No se incorpora código. El kernel identifica origen GPL; no trasladarlo al launcher como si fuera MIT. Las licencias de las demás aplicaciones se deben revisar individualmente antes de reutilizar.

La [herramienta MCU del proyecto](https://github.com/LibreHU/MCU-tools-app) describe rutas de servicio/MCU, algunas con root y comandos de hardware. Se conserva solo como referencia; no instalarla ni usarla para inferir interfaces seguras de esta radio.

## Android Car Screen Hack

[Repositorio del autor](https://github.com/diazmiguelc/android-car-screen-hack), MIT. Describe otra radio Jancar, RK3326/Android 13, y registra un HOME negro tras retirar un paquete Google. No es evidencia de nuestra unidad. Sus scripts de desinstalación, ajustes y root no se incorporan ni ejecutan. Sirve como referencia de dependencias y de necesidad de recuperación, no como receta de optimización.

## Ingeniería inversa asistida por IA

En este proyecto se usó asistencia para lectura estática, trazado de actividades/recursos y pruebas acotadas; las conclusiones siguen requiriendo evidencia. El repositorio Android Car Screen Hack y los proyectos LibreHU son referencias externas, no validación de resultados en esta radio. No copiar afirmaciones de éxito o seguridad universal. Preferir hipótesis explícitas, análisis local y pruebas reversibles.

## Netflix y Widevine

Se conserva el diagnóstico previo: API 27 probable, ARMv7, ausencia de nivel Widevine acreditado y certificación Play Protect sin determinar. Las propiedades DRM y el plugin ClearKey observado no prueban L1/L3 ni compatibilidad Netflix. No descargar APK antiguas, falsificar propiedades ni extraer claves. Referencias oficiales enlazadas en el [plan previo](historico/PLAN_PERSONALIZACION_AC8227L_V1.md): [ayuda Android/Widevine](https://help.netflix.com/en/node/23939) y [dispositivo incompatible](https://help.netflix.com/en/node/57688). Requisitos históricos no se presentan como garantía actual.

## Firmware AC8227L

Los informes previos registran referencias externas JCAC10003-OC2-V1.1.62R0 y 1.1.80R6. No se descargaron ni instalaron por esta tarea, ni se confirmó compatibilidad de placa/MCU/audio/firma con 0C2 de esta unidad. No hay actualización aislada de Jancar acreditada como compatible. Ver [estudio previo](historico/JANCAR_UPGRADE_AND_THEMES_AC8227L.md). No convertir coincidencias parciales de nombre en una recomendación de flasheo.
