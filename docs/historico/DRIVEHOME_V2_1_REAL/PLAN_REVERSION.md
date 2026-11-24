> Informe histórico saneado. Su estado corresponde a su fecha; consultar ESTADO_ACTUAL.md para la situación vigente. Algunos enlaces a binarios/evidencias originales son referencias al archivo local privado y no se distribuyen.

Recuperar interfaz sin cambiar HOME: adb -s <IP_LOCAL> shell am start -n com.android.launcher3/com.jancar.launcher.act.ActLauncher
Actualización únicamente install -r, conserva datos. Respaldo binario v2.0.1 extraído y firma verificada. Preferencias privadas no extraídas. No se ejecuta downgrade: install -r -d puede ser rechazado; nunca desinstalar ni borrar datos para forzarlo. No escribir Land/AppLand.
