> Informe histórico saneado. Su estado corresponde a su fecha; consultar ESTADO_ACTUAL.md para la situación vigente. Algunos enlaces a binarios/evidencias originales son referencias al archivo local privado y no se distribuyen.

# Rendimiento y compatibilidad — mediciones locales

Pruebas en Windows/JVM, Robolectric Native Graphics, framework API27; no son tiempos ni memoria de la autoradio. Ver CAPTURAS_ANDROID_LOCAL/RENDIMIENTO_LOCAL.json y XML de tests. El tiempo de HOME incluye renderizado, espera de asentamiento y compresión/escritura PNG, no solo dibujo ni apertura desde ADB. La medición setup incluye framework de prueba. Heap Java del test incluye Android virtualizado; **no es PSS ni RAM del APK instalado**, ni incluye toda la memoria gráfica nativa.

```json
{
  "host_activity_setup_and_first_render_ms": 17030.6886,
  "A_home_draw_ms": 893.6141,
  "B_home_draw_ms": 812.0203,
  "C_home_draw_ms": 523.9366,
  "D_home_draw_ms": 476.083,
  "E_home_draw_ms": 441.504,
  "F_home_draw_ms": 464.4791,
  "scope": "Host JVM Windows / Robolectric Native Graphics API27. Not real radio timing or RAM.",
  "native_view_screenshots": 12,
  "host_java_heap_used_bytes": 91060352,
  "host_java_heap_committed_bytes": 127926272
}
```

Activos extraídos: 51 JPEG, 301575 bytes comprimidos. Se decodifica el arte del estilo actual y se descartan referencias del anterior. Caché propia de iconos LruCache: 2 MiB; rasterización 64×64. Inventario e iconos en un solo worker; iconos diferidos al abrir página. Hasta tres páginas de vistas retenidas, sin reconstruir todo el HOME al paginar. Búsqueda/filtros invalidan esa caché. Referencia: https://developer.android.com/reference/android/util/LruCache

No videos de fondo, WebView, animaciones permanentes, servicio propio persistente, red o telemetría. Reloj actualizado cada minuto mientras la actividad está reanudada. GPS requiere activación y se suspende cuando no corresponde. No se promete FPS ni inicio instantáneo.

Resta medir en hardware: PSS de Drive Home y memoria libre con Jancar, primer cuadro/latencia de iconos, barras OEM y regreso desde cada app. No se instaló v2.0 para obtener estas métricas. No se deduce consumo de RAM de la radio a partir del heap de Robolectric.

## Avisos lint conservados

{"DiscouragedApi": 1, "DrawAllocation": 4, "UnusedResources": 51, "ViewConstructor": 1, "SetTextI18n": 2}

La mayoría de UnusedResources procede de resolver los recursos por nombre; las doce capturas y la comprobación de recursos dentro del APK prueban la carga de los utilizados. e_apps_bg es un recorte actualmente sin uso. No se activó shrinkResources ni se ocultaron estos avisos. DiscouragedApi señala getIdentifier; la búsqueda se amortiza mediante la caché de arte. DrawAllocation marca pequeños objetos de dibujo que conviene preasignar en una revisión de rendimiento. ViewConstructor afecta a un vector creado solo por código, no inflado desde XML. SetTextI18n indica texto español sin externalizar: localización adicional pendiente. No hay Error/Fatal.
