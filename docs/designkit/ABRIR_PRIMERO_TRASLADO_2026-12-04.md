# Abrir primero — continuidad Drive Home, 4 diciembre 2026

Objetivo del usuario: salir de la PC actual antes de las 14:45, llevar una APK para prueba si es segura y conservar continuidad en la otra PC. No iniciar otro rediseño.

## Último checkpoint confirmado en GitHub
Rama `experimental/drivehome-v40-designkit-integration`, commit `c3de4de78399db7d2e2b7107c8115912a4f50c1e`. Fuente APK `9dcb3180acceb06999d49090c613067b4eec8629`. Consultar `docs/v40/INTEGRACION.md`, `PRUEBAS.md`, `VERIFICACION.json` en esa rama. APK local `DriveHome-v4.0.0-experimental-LOCAL-NO-ACTUALIZAR.apk`, 3555514 bytes, versionCode 18, paquete com.ac8227l.drivehome, API27. SHA256 9e8250316254e0ddac3094a11b57430358429f9189f42d2c11c4ed34248e0fe0. Certificado histórico cbbb8d675628c975d3f775a897e4548761b6864b326f28f046e971c07c80d080. 198 pruebas sobre fuente anterior, 9 UI y 1 galería sobre correcciones posteriores. Lint 0 errores, 105 avisos. 71 recursos originales verificados según Codex. No instalación. Reconciliación v3.6 pendiente. No usar esta APK para actualizar.

Codex recibió un nuevo prompt de cierre para reconciliar v3.6, revisar advertencias, ejecutar toda la suite final y entregar APK candidata. Su resultado aún no está confirmado. En la otra PC revisar primero el último informe y Git fetch, sin sobrescribir trabajo local.

## Traslado
Copiar carpeta de entrega completa, bundle `git bundle create drivehome-all.bundle --all` y verificar con `git bundle verify drivehome-all.bundle`; bundle no incluye cambios sin commit ni archivos sin seguimiento. Conservar también copia del árbol local con .git, cambios y archivos necesarios, excluyendo caches prescindibles si se verifica reconstrucción. Recursos originales 71 y keystore/configuración de firma deben ir en respaldo privado cifrado separado; no publicar ni guardar contraseña junto a clave. Copiar APK previa de recuperación y Design Kit 0.5. Si Codex crea carpeta DRIVE_HOME_TRASLADO_USB usar esa entrega y verificar contenidos/hash. No afirmar que este documento contiene esos binarios.

## En la otra PC
Leer el plan `PROMPT_CODEX_INTEGRACION_FINAL.md` y `CONTINUIDAD_0.5.md` solo como referencia; no rehacer funciones ya completadas. Verificar bundle, recursos, firma, rama, cambios locales, SDK/JDK y último commit; localizar base v3.6 auténtica (d5fd630,7f9c6e4,096e797,72c3e6b,a782c02,d0988b7), reconciliar datos/preferencias/pruebas. Si existe candidata posterior, comprobar informe exacto, firma y SHA256. Si no existe base auténtica, mantener NO-ACTUALIZAR. No desinstalar la app instalada para forzar actualización. Pruebas físicas estacionado, respaldo previo y recuperación Jancar. No modificar firmware, MCU, CANBUS, ACC, cámara, root ni main. No publicar secretos.

Dirección: José Valdez. Arquitectura y auditoría: ChatGPT. Implementación y compilación: Codex.
