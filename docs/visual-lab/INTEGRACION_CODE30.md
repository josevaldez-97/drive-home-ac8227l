# Integración posterior con code30

Base exacta del laboratorio: `3ea45c41b7e74f2ff3179d55ef2838d3ad01cd7d` (code29).
Rama: `experimental/drivehome-visual-lab`, worktree independiente
`C:/APK aUTO RADIO/drivehome-visual-lab`. No reconstruye code30 ni fusiona ramas.
El worktree anterior y su índice permanecen intactos; no se hizo stash, checkout,
reset ni limpieza allí.

## Límite del cambio

Los archivos nuevos `VisualLabState`, `VisualLabBackup`, `VisualLabView`,
`VisualLabPresenter`, `LabMediaView`, `LabSpeedView` y `LabAreaFrame` forman la
capa de presentación. No crean MediaCoordinator, GPS, servicios ni repositorios
de vehículo. `VisualLabPresenter` recibe las instancias ya existentes del host.
Los controles multimedia consultan el estado y las capacidades de `MediaPanel`
antes de habilitar acciones. El velocímetro consume el mismo snapshot que los
instrumentos existentes; el arco no inventa velocidad, límites ni CANBUS.

Las preferencias están en `visual_lab_v1`, claves `preset_0` a `preset_4`, schema1.
El respaldo se limita a las cinco composiciones, con validación previa completa
y escritura atómica en una sola transacción SharedPreferences. No cambia el
respaldo histórico, SQLite, esquemas ni datos de viajes/combustible/mantenimiento.
Cada composición admite hasta cuatro widgets únicos. Ordenar cambia posiciones;
85%/100% mantiene cada widget dentro de su zona. Las zonas no se superponen.
En zonas pequeñas se simplifica la presentación multimedia y el acceso a apps.
No hay arrastre libre que pueda dejar controles fuera de pantalla.

## Cambios expresos en NativeDriveActivity

1. Nuevo acceso **Ajustes → Ajustes funcionales → Laboratorio visual**.
2. `openVisualLab()` abre un diálogo de presentación y usa el fondo actual y los
   componentes HomeAppStrip/HomeAppGrid, la selección de fuente y el control
   central existentes.
3. El callback de vehículo existente refresca además el presenter activo.
4. El tick de reloj existente refresca los relojes del laboratorio. No hay timer
   nuevo ni animación continua.
5. `onPause` y `begin` cierran el laboratorio; el cierre libera vistas/editor y
   retira el callback multimedia de Home. Los motores conservan su ciclo de vida.

Al recuperar code30, comparar únicamente estos anclajes y conservar sus cambios
funcionales. Adaptar la firma de presentación de MediaPanel si code30 la cambió;
no llevar la versión code29 del motor para resolver un conflicto. El laboratorio
se abre desde Ajustes y no sustituye ninguna de las catorce carátulas.

## Personalización y continuidad

El editor permite añadir/quitar/ordenar, cambiar tamaño seguro, reloj compacto,
esfera/digital GPS, color, opacidad y fondo actual/nocturno. Guardar aplica el
borrador; Cancelar lo descarta; Restaurar solo cambia el borrador hasta Guardar.
`LAB · RESPALDO` permite copiar/restaurar las cinco distribuciones. Mantener
pulsado el fondo o un marco abre edición; el uso normal no muestra marcos de
selección ni controles de reordenación.

Fondos/importación personal, aplicaciones/iconos/favoritos, cajón y centro de
control reutilizan el sistema existente. Los accesos y controles continúan
asociados a la carátula histórica activa; no se migran ni duplican preferencias
de A–N. La separación de favoritos y acciones por composición nueva, si se desea
independencia respecto de la carátula histórica, requiere una migración explícita
posterior. El editor no admite geometría libre, plugins Android AppWidget ni
redimensionamiento fuera de sus zonas seguras.

## Lo que queda para validar en hardware

Las capturas son renderizado Android nativo API27 a 1024×600 mediante Robolectric.
No son capturas de una radio conectada ni mediciones de PSS/GPU. Los datos de
prueba están rotulados; los iconos Android genéricos indican apps ausentes del
entorno de prueba. Las apps reales obtienen su icono del PackageManager compartido.
Comprobar en emulador y después manualmente en la radio: fuentes reales, títulos
largos, iconos propios, GPS, suspensión/retorno, gestos, memoria y latencia.

No se generó APK instalable ni se asignó versionCode30/31. `app/build.gradle`,
paquete, firma y manifiesto no cambian. No se ejecutaron instalaciones, root,
selección HOME, comandos MCU/CANBUS/ACC/cámara ni controles OEM. Las capturas con
recursos privados quedan locales e ignoradas; los commits incluyen solo código,
XML con licencia, pruebas, scripts y documentación.
