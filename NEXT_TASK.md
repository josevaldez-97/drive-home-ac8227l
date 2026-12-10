## Drive Home Extended code30 · 09/12/2026

Fuente de la APK b5f176fa2eea6284964f50433a1c3808c50daa46 en experimental/drivehome-visual-personalization.
Versión 4.0.0-extended.5 (30), com.ac8227l.drivehome, API 27.
294 pruebas verificadas en 37 suites. Se repitió Code30VehicleDateTest tras corregir la espera del selector de fecha en el ensayo. Lint con 0 errores y 107 advertencias.
Firma histórica y 52 recursos originales verificados dentro del APK. SHA256 19285ab3276602a9c0b52b1a2e788e71601adbd1e3be3a7e5fa7a224ea37b2ec.

El viaje manual y la distancia diaria explícitamente autorizados comparten GPS y SQLite con el HOME y continúan bajo la notificación silenciosa Odómetro. Los segmentos aceptados se suman una sola vez incluso con ambos modos activos. Los formularios usan fecha civil por selector y calculan el precio por litro desde el importe y la cantidad.

Entrega local en el Escritorio, DriveHome_Code30_Prueba_Fisica. Code29 permanece en su carpeta original. Falta comprobar en la AC8227L un recorrido comparable al reportado por el propietario, con YouTube u otra app delante, interrupción y recuperación GPS, y guardado de carga y mantenimiento con la zona horaria de la unidad. Los resultados multimedia físicos de code29 siguen pendientes.

## Drive Home Extended code29 · 09/12/2026

Fuente de la APK: 27c81f838c2db6e46b0b3f12ac6f8fb0ce9c450b. Rama experimental/drivehome-visual-personalization.
Versión 4.0.0-extended.4 (29), com.ac8227l.drivehome, API 27.
Compilación correcta. 288 pruebas aprobadas en 35 suites tras repetir JancarImediaUiTest con la aserción de desconexión corregida. Lint 0 errores y 105 advertencias.
Certificado histórico verificado. 71 recursos restaurados localmente, 52 verificados byte por byte dentro del APK.
SHA256 del APK: e90053c51c1a9c30a4013ad40978fd4c6fce6b9ab251b55dec83b476ef44c030.

IMedia se activa por defecto, respeta la desactivación guardada y conserva los comandos 15–19.
Los indicios de cambio adelantan la consulta de fuente. El estado recibido guía los controles.
La frecuencia FM se muestra en MHz cuando el título coincide con el formato de RadioService/IVIRadio.
El APK y las vistas A–N de Robolectric API 27 quedan en el Escritorio en DriveHome_Code29_Prueba_Fisica. Se incluye code28 recompilado desde 564efba como recuperación.

Pendiente: probar cambios FM, USB, A2DP y sesión Android en la autoradio, comparar la frecuencia y los contadores con sus apps originales y comprobar recuperación de la conexión. La migración desde instalaciones históricas incompatibles sigue pendiente, con la advertencia de instalación limpia y respaldo previo.

## Extended · 09/12/2026

Code26 añade un centro de control ordenable por carátula, efectos táctiles nativos en H–N, distancia diaria opcional con las muestras del GPS compartido y tres montos rápidos de combustible. El tanque usa 40 L como capacidad configurable inicial.

Activar distancia automática desde Mis viajes. Los segmentos válidos actualizan el odómetro y el historial por fecha local incluso sin iniciar un viaje manual. Las estadísticas de tiempo y velocidad de la grabación automática quedan pendientes. Se mantiene el ciclo de vida existente del GPS y su autorización para segundo plano.

Pendientes del Plan Maestro: aplicación más amplia de las referencias visuales a A–N, favoritos y catálogo completos por carátula, montos rápidos configurables, estadísticas automáticas por período y validación física. La apariencia de Dash Car Launcher y DashFlow fue consultada como referencia. No se importaron recursos ni código externo en code26.

## Plan maestro integral · 09/12/2026

Rama experimental/drivehome-visual-personalization, base 9506ebb. Primer incremento: alternancia IMedia 17 con validación de ruta, órdenes explícitas 15/16 separadas, reconexión tras timeout sin repetir órdenes, acceso Multimedia en H–N, nombres retirados de HOME y carga rápida en PYG con el kilometraje estimado existente.

Pendientes: validación física IMedia/GPS, personalización integral, centro de control por carátula, viajes automáticos y ampliación de estadísticas. Conservar la firma histórica, Jancar y el code24.

# Continuidad tras candidata code24 — 07/12/2026

Rama: experimental/consolidacion-funcional-20261206.
Base aprobada: 9983d62. Fuente final: 085c38cc9903d33dca490bb938a46e973cdf91d5.
Leer AGENTS.md, PLANS.md, STATUS.md y docs/v40/componentes-nativos-code24/CONTINUIDAD.md
junto con VERIFICACION.json. Las fases anteriores permanecen como historial.

HECHO — NO REPETIR
- MediaPanelView persistente: bind de propiedades cambiadas; foco/scroll/dialogos.
- Liberacion explicita y proteccion ante cierres tardios/reapertura.
- Estado actual y validacion de rutas al usar controles retenidos.
- Glifos persistentes G/Universal/Compact; desconocido conserva acciones explicitas.
- NativeUi y recursos compartidos aplicados a componentes nativos sin redisenar A-N.
- 281 pruebas aprobadas en34 suites (273 existentes +8 nuevas), lint0/100 y assembleDebug.
- Firma historica, paquete, API27, 71 originales locales y52 recursos de produccion verificados byte por byte en APK.
- Preferencias/formatos/motores/manifiesto intactos respecto de9983d62.

ENTREGA
Escritorio/DriveHome_24_Experimental/DriveHome-code24-CANDIDATA-EXPERIMENTAL.apk
VersionName 4.0.0-experimental-native.1; codigo24, libre al comprobar ramas.
SHA256 d912ca0382c364e44b4f8dc174d9eb93eb7307b3e652f1cd057a456ff93775de.
La APK code23 del Escritorio sigue intacta (SHA0aba8a8b...); no sobrescribirla.
La candidata24 sirve para validacion fisica manual, limpia o actualizacion normal
compatible desde23 si coincide la identidad/firma. No se inspecciono la instalacion
actual de la radio ni se instalo nada automaticamente. No forzar downgrade.

SIGUIENTE
Recoger resultados fisicos con version/hash: controles USB/FM/A2DP, centro conocido/
desconocido, titulo/artista/portada, retorno de apps, foco/scroll y cierres/reapertura.
Correlacionar GPS con permiso/proveedor/edad/rechazos/latencia antes de alterar filtros.
La intermitencia GPS y los metadatos reales siguen pendientes; no declararlos resueltos.
Si se reporta un defecto, reproducirlo acotadamente sobre este checkpoint y conservar
la evidencia. Seguir consolidando componentes por incrementos, sin reescribir las14
caratulas ni crear propietarios multimedia/GPS adicionales.

ENTORNO Y SEGURIDAD
C:/APK aUTO RADIO/drivehome-v37; JDK17/Gradle8.4/AGP8.1.4/SDK34 existentes.
La clave historica y los recursos excluidos permanecen locales, fuera de Git.
No generar claves/imagenes sustitutas; consultar EXCLUSIONES.json y build-local.ps1.
No modificar main, Jancar, firmware, MCU, CANBUS, ACC o camara. No root ni instalacion
automatica. Para probar, conservar Jancar original accesible e intacto.

Validacion code25: 281 pruebas aprobadas, lint 0 errores/101 advertencias. Firma historica/API27 verificadas. Fuente 5f5e3b8. SHA256 b4d0f635ea12090660a1b5d8b5dc2e9d9e6bb695cd4eea6a7643bb24deb8d8c3. Entrega local en Escritorio/DriveHome_25_Experimental.

Extended code27 (644965e40b7b4acd44430cbdb2daa449ee532349). 282 pruebas, lint sin errores y 101 advertencias. Firma historica, API27 y 52 recursos originales comprobados. SHA256 85ebb93e3d41e7f6055372a533ddc37a2817eef98af684bdbe72563c33b407bf.
Pendientes: modernizacion A–N, widgets, favoritos por caratula y mantenimiento. Validacion fisica pendiente.
## Incremento posterior a code27 · en curso

Base aprobada: e7b1437, rama experimental/drivehome-visual-personalization.
El editor de accesos marca favoritos independientes por carátula, conservados en
el respaldo de personalización; el selector reutiliza filas y admite actividades.
El catálogo de widgets comparte su entrada entre HOME y personalización, y permite
ordenar explícitamente. El dock usa un layout adaptado de Dash Car Launcher; ver
THIRD_PARTY_NOTICES.md. Las 14 capturas locales se generan mediante PhysicalPolishTest.

Pendiente para cerrar este encargo: modernización integral de A–N y reutilización
funcional adicional de Dash Car Launcher y DashFlow; verificar navegación, favoritos,
orden y sustitución de widgets en todas las carátulas y producir una candidata con
código de versión nuevo. No distribuir como candidata la compilación de desarrollo
que conserva versionCode 27. La APK code27 anterior es el respaldo.

## Cierre visual experimental · code28

La galería usa 14 miniaturas privadas generadas localmente desde capturas de prueba;
`scripts/generate-layout-previews.ps1` permite regenerarlas sin publicarlas. La pestaña
de fondos tiene miniaturas y conserva los archivos importados que otras carátulas usan.
El editor de aplicaciones abre para la carátula elegida, el dock y el cajón reducen
recuadros, los iconos de aplicaciones se cargan desde el sistema y la escala GPS se
dibuja sin valores inventados. Se conserva la configuración funcional previa.

Pendientes: separar por completo los ajustes funcionales heredados de la pestaña de
accesos; profundizar la reutilización funcional de DashFlow y el rediseño individual
de A–N; validar con apps y sensores reales en la autoradio. La reconciliación v3.6
histórica no se ha resuelto en este incremento: no afirmar compatibilidad de datos
de actualización desde esa base. La carpeta code27 se conserva como recuperación.
