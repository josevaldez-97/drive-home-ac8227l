# Propuesta, sin cambios a v3.7

Revisar para reutilizacion MediaState/MediaBackend, AndroidSessionBackend, AudioPort/AndroidAudioAdapter, ActivityLauncher, Action y SkinSpec. Un controlador, callbacks segun lifecycle y seleccion explicita de sesion. Trasladar pruebas de ausencia de metadatos, mascara de acciones, fuente desconocida y permisos.

No trasladar fixtures/simulator al producto. Mantener preferencias y paquetes separados hasta revision en el otro chat. Radio/volumen OEM exigen API accesible a app ordinaria; mientras tanto lanzar app validada y mostrar capacidades deshabilitadas. No Binder de firma, claves, root ni tablas internas de streams. Ecualizador solo actividad accesible comprobada. Preset/paso/busqueda conservan operaciones separadas.

Brillo solo ventana propia. Fondo propio se puede evaluar posteriormente en selector estandar, sin reemplazar contenedores OEM.
