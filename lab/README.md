# Drive Home Jancar Lab v0.2.0

Diagnostico IMedia de solo lectura, apagado por defecto; silencio/restauracion STREAM_MUSIC y exportacion saneada a documentos/USB. [Implementacion](docs/V02_IMPLEMENTATION.md), [validacion v0.2](docs/V02_VALIDATION.md), [continuacion visual](docs/research/V02_VISUAL_ENGINE.md). Build final: 64 ejecuciones sin fallos y lint sin incidencias. Sin instalacion ni validacion fisica.

Entrega USB: ejecutar tools/prepare-usb.cjs con destino explicito USB_JANCAR_LAB_V02 despues de compilar y resumir resultados. Incluye instrucciones y certificado publico; nunca claves privadas.

Proyecto Java nativo independiente, min/target API27, lienzo 1024x600. No modifica v3.6/v3.7. No se utilizo ADB ni se instalo nada en la radio.

Dos skins propias, reference y split, comparten un controlador. Reference reproduce la organizacion funcional historica de Land93 con dibujo y recursos propios.

| Variante | Paquete | Alcance |
|---|---|---|
| simulatorDebug | com.ac8227l.drivehome.lab.sim | Fixtures explicitos, banda SIMULACION |
| deviceDebug | com.ac8227l.drivehome.lab | MediaSession estandar, STREAM_MUSIC, actividades validadas |
| deviceRelease | com.ac8227l.drivehome.lab | Sin firmar, sin clases simuladas |

simulatorRelease esta deshabilitada. Backend real: concesion manual de acceso a sesiones en ajustes de notificaciones y seleccion explicita de sesion. Radio propia real deshabilitada. Sin controles Binder OEM ni concesion automatica de permisos. Diagnostico aislado de lectura con boton explicito. Java sin librerias nativas propias permite compatibilidad prevista ARMv7; no se ejecuto en ARM.

## Construccion

Node.js, JDK 17, SDK plataforma 34/build-tools 34.0.0. Definir JAVA_HOME y ANDROID_HOME; opcionalmente GRADLE_USER_HOME, JANCAR_LAB_TEST_HOME y JANCAR_LAB_TEST_TMP. Desde lab ejecutar: node tools/build-lab.cjs

Usa wrapper Gradle8.4; genera clave debug exclusiva local en build/. Ejecuta pruebas de ambas variantes, tres APK y lintDeviceDebug. APK en app/build/outputs/apk/. No instala aplicaciones. JUnit/Robolectric solo en pruebas.

## Entrega

- [Investigacion visual](docs/research/VISUAL_ENGINE.md)
- [Catalogo saneado](docs/research/ORIGINAL_DESIGN_CATALOGUE.csv)
- [Formato propio](docs/SKIN_FORMAT.md)
- [Validacion](docs/VALIDATION.md) y [resultados/hashes](docs/TEST_RESULTS.json)
- [Migracion propuesta](docs/MIGRATION_TO_V37.md)
- [Referencia simulada](docs/captures/01_reference_music_SIMULATED.png)
- [Segundo skin](docs/captures/02_split_paused_SIMULATED.png)
- [Fondo propio candidato](docs/captures/OWN_WALLPAPER_1024x600.png)

Codigo, iconos, fixtures y capturas propios. Sin APK, imagenes, clases descompiladas ni bibliotecas OEM publicados. Wrapper estandar conserva avisos Apache2.0, sin cambiar licencia del repositorio. Originales y registros detallados permanecen privados.
