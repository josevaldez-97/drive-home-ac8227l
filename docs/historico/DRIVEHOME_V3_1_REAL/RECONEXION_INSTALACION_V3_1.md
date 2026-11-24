> Informe histórico saneado. Su estado corresponde a su fecha; consultar ESTADO_ACTUAL.md para la situación vigente. Algunos enlaces a binarios/evidencias originales son referencias al archivo local privado y no se distribuyen.

# Reconexión e instalación pendiente — Drive Home 3.1

Fecha: 2026-10-27.

- TCP 5555 respondió; ADB conectó al destino confirmado con estado device, modelo 8227L_demo y hardware ac8227l.
- Ping falló localmente por el controlador IP y Test-NetConnection mostró una advertencia CIM, pero confirmó TcpTestSucceeded=True. La conexión ADB posterior prueba comunicación real.
- Jancar está instalado y fue abierto explícitamente; dumpsys confirmó su actividad en primer plano.
- Land=93 y AppLand=46 antes y después, sin modificación.
- HOME no tiene preferencia resuelta: Android devuelve android/com.android.internal.app.ResolverActivity. No se seleccionó ni cambió ningún HOME.
- Drive Home instalado sigue en 3.0.0-experimental, versionCode 9.
- APK 3.1.0-experimental/code 10: mismo paquete y certificado; base instalada respaldada y verificada por hash y firma. Permisos declarados iguales.
- Respaldo: DriveHome_v3.0_RESPALDO_20261027T202448Z.apk.
- No se instaló 3.1 ni se realizaron pruebas funcionales adicionales.
- Se desconectó exclusivamente el destino ADB de la autoradio al terminar.

## Siguiente paso

El usuario debe elegir manualmente Jancar/Launcher3 como HOME original mediante el selector normal o Ajustes > Aplicaciones predeterminadas > Inicio. No elegir Drive Home. Luego confirmar para verificar por ADB y continuar la actualización ya autorizada.

No se requiere otro RESET ni modificar el servicio ADB. El motivo anterior de falta de conectividad no puede determinarse retrospectivamente; después del RESET realizado por el usuario, el servicio volvió a responder.

Evidencia detallada: RECONEXION_Y_PREINSTALACION.json.
