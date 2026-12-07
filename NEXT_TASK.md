# Siguiente tarea — 07/12/2026

Rama: `experimental/consolidacion-funcional-20261206`.
Base recuperada: `5f541d6`; fuente final probada: `5439cd5b5627f35338df50ae1ba06a25d3f5f882`.
Leer `AGENTS.md`, `PLANS.md`, `STATUS.md` y
`docs/v40/consolidacion-funcional-2026-12-07/CONTINUIDAD.md` + `VERIFICACION.json`.

Hecho: suite completa base261; suite final273 en33 suites, sin fallos/errores ni
omitidas; lint0 errores (cantidad de advertencias en VERIFICACION.json).
Recepcion IMedia separada en JancarMediaReception, portadas acotadas hasta512px
retenidos con lados de entrada hasta1024 dentro del presupuesto original.
GPS con GpsQuality compartido, contadores transitorios y latencia sin coordenadas.
NativeSettingsMenu reutilizable organiza las acciones funcionales existentes.
Las73 pruebas multimedia anteriores y las14 caratulas se conservan.

Siguiente incremento independiente del hardware: extraer poco a poco los controles
persistentes de MediaPanel para actualizar propiedades sin reconstruir el arbol
con cada evento. Conservar centro desconocido explicito, rutas, consentimiento,
permisos y alta/baja de proveedores ya corregidos. Probar foco/scroll y callbacks.
No rehacer este incremento ni las correcciones del06/12.

Pendiente fisico: correlacionar edad/rechazos/permiso/proveedor/latencia GPS y
verificar titulo/artista/portada/estado USB/FM/A2DP y control central. No hay causa
fisica GPS demostrada ni validacion real de metadatos de este incremento.
La auditoria esta en origin/docs/auditoria-integral-20261206, directorio
docs/auditoria-2026-12-06; su base es anterior a las73 pruebas, no el estado actual.

Trabajo local: C:/APK aUTO RADIO/drivehome-v37. Otras copias/ramas se conservaron.
JDK17/Gradle8.4/AGP8.1.4/SDK34 y clave/recursos privados locales disponibles;
no instalar herramientas por rutina. Los recursos excluidos y la clave no estan
publicados en Git. Ver EXCLUSIONES.json y scripts/build-local.ps1.
No nueva APK en esta fase: code23 del Escritorio sigue identico y no incluye estos
cambios. Una entrega futura requiere version nueva y firma/hashes verificados.
No instalar automaticamente ni modificar main, Jancar, firmware, MCU o CANBUS.