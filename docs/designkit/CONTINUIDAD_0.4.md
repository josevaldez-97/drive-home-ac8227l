# Drive Home — continuidad de diseño 0.4
Actualización: 4 de diciembre de 2026. Dirección: José Valdez. Arquitectura y diseño: ChatGPT. Implementación Android: Codex.

## Estado Android (informado por Codex)
- Instalado: v3.6 reconciliada experimental, código 16; validación física completa pendiente.
- Checkpoint local: `experimental/drivehome-v37-modular-development`, v3.7 modular, 188 pruebas aprobadas, ninguna omitida, lint 0 errores y 77 advertencias, firma histórica conservada. No instalado ni publicado según informe.
- Base divergente de 138 pruebas; reconciliación con v3.6 pendiente. No asumir equivalencia por cantidad de pruebas.
- AC8227L, 8227L_demo, ARMv7, API 27, 1024x600, aproximadamente 2 GB RAM, paquete `com.ac8227l.drivehome`.

## Diseño aprobado
Conservar A–G e incorporar H–N (índices 0–13). H: sin accesos duplicados y multimedia compacta. J: páginas limpias, un velocímetro. L: menos tarjetas y multimedia pequeña. N: instrumentos proporcionados, controles claros. Accesos independientes editables por carátula. Una arquitectura compartida, una sola vista activa. Video Center dentro de N: maqueta, integración real YouTube pendiente; no eludir protecciones, video visible al conductor para uso estacionado y audio disponible en marcha.

## Design Kit 0.4
HTML offline basado en 0.3. A–G son capturas estáticas, H–N prototipos navegables. Personalización y Ajustes separados. Fondos por carátula o globales, importación PNG/JPEG/WebP, encuadre, oscurecimiento, acento y opacidad. Historial diario de recorridos simulados con agregación y filtros hoy/semana/mes/año/todo. Preferencias locales y respaldo JSON; perfil manual. Fondos C30 limpios originales no incluidos por separado; importarlos desde respaldo privado. A–G no cambian visualmente al editar fondos. No GPS ni multimedia real. Pruebas Chromium con contenido HTML y almacenamiento simulado, sin errores JavaScript durante navegación y registro de viaje; file:// bloqueado en el entorno, persistencia real pendiente de prueba.

## Integración posterior
Reutilizar módulos existentes y componentes Android nativos, no WebView ni capturas como botones. Preservar rama modular, reconciliar con bundle auténtico v3.6. Verificar historial diario, cambio de fecha, GPS en segundo plano API 27, combustible parcial y lleno, estimaciones, respaldo, migraciones y controles multimedia reales. Binder en cuarentena. Mantener paquete, firma histórica, Jancar y configuración encontrada. No root, firmware, MCU, CANBUS, ACC, cámara ni cambios de main. Compilar, probar y entregar APK, certificado, SHA-256, capturas y commits. No instalar automáticamente; respaldo y verificación de dispositivo/firma antes de prueba física estacionada.

## Traslado
Copiar por USB el ZIP visual completo, bundle Git v3.7 y bundle v3.6 cuando esté disponible. No incluir claves, APK propietarios ni recursos privados en repositorio público. El Design Kit no contiene código Android ni APK; los recursos y la firma deben transferirse de modo privado. Esta rama documental no sustituye la rama de desarrollo.
