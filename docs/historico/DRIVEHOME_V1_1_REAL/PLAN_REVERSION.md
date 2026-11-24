> Informe histórico saneado. Su estado corresponde a su fecha; consultar ESTADO_ACTUAL.md para la situación vigente. Algunos enlaces a binarios/evidencias originales son referencias al archivo local privado y no se distribuyen.

Recuperación de interfaz: adb -s <IP_LOCAL> shell am start -n com.android.launcher3/com.jancar.launcher.act.ActLauncher
La actualización autorizada utiliza install -r, sin desinstalar ni borrar datos. Ante rechazo se detiene. Para volver al binario v1.0 existe copia extraída y firmada; downgrade -r -d no está garantizado ni se ejecuta automáticamente. No desinstalar si falla. Preferencias privadas no extraídas: conservar datos mediante actualización normal. No se escriben configuraciones Jancar.
