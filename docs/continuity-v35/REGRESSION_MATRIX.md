# Continuidad v3.2 / v3.3 / v3.4 / v3.5

v3.3.0, código13, es la última versión físicamente validada **según el usuario**,
con doce pruebas satisfactorias. No hay fuente/APK local que permita identificar
qué cambió respecto de v3.2. No se reconstruyen esos cambios por conjetura.

La investigación adicional de esta consolidación revisó ramas/etiquetas e
historial de tres repositorios propios, reflogs y objetos no alcanzables con fsck,
34 ZIP y versiones de APK en el workspace. No encontró v3.3/código13. La rama
remota main disponible sigue documentando v3.2. No se repitió la investigación
después de las instrucciones posteriores que pedían conservar esa limitación.
Inventarios locales: recovery-v34-consolidation/archive-versions.csv y apk-versions.csv.

| Función | v3.2: evidencia | v3.3: documento del usuario | v3.4 | v3.5 / posible regresión |
|---|---|---|---|---|
| HOME temporal | HomeController, manifest e informes | OK físico | Conservado | 91 regresiones previas conservadas; botones físicos pendientes |
| Diseños A–F | Renderers nativos y capturas | OK físico | Conservados | Métodos HOME A–F sin rediseño; geometría de dibujo reutilizada; capturas locales revisadas |
| Fondos C30 | 52 bitmaps y WallpaperStore | OK físico | Conservados | Misma preferencia e importación; G también los usa |
| Cajón y desplazamiento | BaseAdapter/OverScroller, pruebas | OK físico | Conservado | performClick explícito; gestos/taps regresados localmente |
| Favoritos | FavoriteStore y pruebas persistencia | OK físico | Conservados | G reutiliza conjunto y catálogo; no inventa orden persistido |
| Radio original y retorno | OemIntegration e informes | OK físico | Conservados | G selecciona sesión existente o abre app; FM real aún pendiente |
| Música original y retorno | Componentes y navegación | OK físico | Conservados | Control estándar opcional; sin reproductor nuevo |
| Bluetooth/navegación | Asociaciones configurables | OK físico | Conservados | G reutiliza accesos; integración física sin comprobar |
| GPS/velocímetro | SpeedValue, GpsSpeed y pruebas | OK físico | Síncrono | Ahora asíncrono: riesgo de firmware/temporización pendiente; nuevas pruebas de carreras/bloqueo |
| HOME/Atrás físicos | Política sin modificar resolución HOME | OK físico | Conservados | Sin cambios de política; prueba de botones en radio pendiente |
| Acceso a Jancar | Componente original conservado | OK físico | Conservado | No se modifica ni reemplaza; Land93/AppLand46 intactos |
| Preferencias tras reinicio | drivehome y claves históricas | OK físico | Conservadas | G se añade en índice6; A–F mantienen0–5; recreación probada |
| Controles multimedia | Observación de lectura | No se deduce de las12 pruebas | MediaController experimental | Selección revalidada contra lista viva y tokens deduplicados; pendientes sesiones reales |
| Binder directo | Sin comandos | Sin evidencia suficiente | Cuarentena | Contrato/endpoint simulado avanzados; producción sigue bloqueada |
| G Media Center | No existe | No documentado | No existe | Nuevo HOME funcional y capturas de pruebas, aún sin validación física |

La presencia de una función en las cuatro columnas no demuestra identidad de su
implementación. Prioridad para la próxima visita al equipo: extraer APK instalado,
verificar firma y versión, identificar cambios de v3.3 y completar esta matriz antes
de autorizar una actualización. Ver SIGNATURE_PROTOCOL.md.
