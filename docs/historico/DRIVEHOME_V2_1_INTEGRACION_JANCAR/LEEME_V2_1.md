> Informe histórico saneado. Su estado corresponde a su fecha; consultar ESTADO_ACTUAL.md para la situación vigente. Algunos enlaces a binarios/evidencias originales son referencias al archivo local privado y no se distribuyen.

# Drive Home v2.1 — integración multimedia experimental

**Prototipo compilado y firmado, no instalado.** El usuario pidió solo análisis y tests locales, y autorizó incluir el listener opcional inicialmente desactivado. No se conectó a la autoradio ni se modificó HOME, Jancar,93/46, firmware, MCU/CANBUS, cámara o fondos C30.

El hallazgo es doble: Jancar sí crea sesiones Android con callbacks de transporte; sus metadatos se transmiten sobre todo por SDK/Binder OEM y no se ha demostrado publicación equivalente en las sesiones. Por tanto, el prototipo ofrece controles reales **solo cuando una sesión seleccionada publica estado y acciones**, y muestra únicamente metadatos que realmente recibe. Si no están, conserva los accesos OEM y controles desactivados.

| Dentro de Drive Home | Resultado local | Pendiente físico |
|---|---|---|
| Reproducir/pausar, siguiente/anterior | Implementados y probados con productores simulados; guardas por token/acciones | Compatibilidad de sesiones Música/FM/BT reales |
| Título, artista, carátula, estado | Lectura de datos reales proporcionados por la sesión; sin datos inventados | Publicación OEM y permisos de acceso |
| Volumen Android | Implementado y límites verificados sobre API27 simulado | Correspondencia con volumen audible del equipo |
| FM/Bluetooth/Música OEM | Accesos originales conservados | Nueva prueba de apertura/retorno |
| Incorporar A–F a Jancar | Sin mecanismo documentado identificado | No se propone modificar Jancar |

21 tests pasan. Los seis diseños mantienen recursos y geometría exterior; solo cambia la zona multimedia para incorporar controles y el panel propio. La carátula decorativa se identifica como tal.

Archivos:01_MAPA_MULTIMEDIA_OEM.md;02_METODOS_Y_LIMITACIONES.md;03_VIABILIDAD_TEMAS_JANCAR.md;04_PRUEBAS_Y_COMPATIBILIDAD.md;CODIGO_FUENTE/;DriveHome_v2.1_fuentes.zip;PRUEBAS.json;EVIDENCIAS/;CAPTURAS_LOCALES/.

APK experimental:DriveHome_AC8227L_v2.1.0_experimental.apk. SHA256:`c2e4ff1744f0e3a391b9b010958b1e7153faae7f8c6b7a5e00b2340a3a20df8f`. No está aprobado para sustituir HOME ni se ha activado su servicio opcional. La mejora panorámica del C30 sigue detenida.
