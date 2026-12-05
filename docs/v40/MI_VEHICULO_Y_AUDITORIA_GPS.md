# Mi vehículo y auditoría GPS — 05/12/2026

Base: code22, checkpoint `efd19b1`. Rama independiente:
`experimental/drivehome-v40-vehicle-gps-review`. Nueva experimental code23
(disponible tras consultar las ramas remotas).

## GPS: alcance y hallazgos

Se comparó el estado anterior a `ae51215` (introducción del runtime compartido y
servicio opcional), ese cambio y la recuperación acotada `70668dc`, con code22.
`GpsWorker` conserva su solicitud normal GPS de 1000 ms/0 m, ejecutada en un
executor serial fuera del hilo principal. El listener recibe en el hilo Android;
las operaciones de SQLite y cálculo de viaje van al worker del repositorio.

Antes del servicio, la Activity era dueña de `GpsSpeed` y lo pausaba al salir.
Ahora HOME y el servicio opcional comparten un `DrivingRuntime`, un `GpsSpeed` y
un listener. Sin autorización de segundo plano, salir de HOME retira la solicitud;
con autorización, permanece hasta detenerla. El servicio exige preferencia
persistida, lectura GPS activada y permiso; no hay nuevo servicio ni arranque al
encender la radio. Las generaciones y referencias débiles descartan callbacks
tardíos. La recuperación existente de proveedor inicialmente no disponible usa
reintentos de 30–300 s, cancelados al pausar. Un fix de más de 5 s no se presenta
como velocidad vigente. No se modificó ninguno de estos componentes GPS.

No se encontró un defecto verificable que demuestre interferencia con el GPS
original. No se cambiaron parámetros, permisos, proveedores, servicios OEM ni
configuración global. Las pruebas nuevas comprueban un listener compartido,
salida/retorno, recreación y conservación de un listener de navegación ajeno;
no equivalen a una prueba física de satélites o del proceso OEM.

Sí se identificó trabajo innecesario de UI: Mi vehículo eliminaba y recreaba
todas sus vistas en cada publicación del repositorio, incluidas las muestras GPS.
Ahora actualiza solo los valores de las tarjetas y el estado de mantenimiento.
Solo reconstruye por cambios estructurales o de registros; conserva scroll y
foco entre muestras. No se atribuye a este defecto la pérdida física de señal,
ni se inventan mediciones de CPU, memoria o adquisición de satélites.

## Presentación y datos

Tarjetas nativas para viaje, odómetro estimado, combustible/consumo/autonomía,
servicios, perfil e instrumentos; navegación fija al desplazar. Historial de
viajes y correcciones en tarjetas. Estadísticas diarias/semanales/mensuales/anuales
con total y máximo; barras de los últimos siete períodos y últimas seis cargas,
siempre desde registros reales. Se conservan los listados completos existentes.
Formularios con campos legibles, desplazamiento y ajuste al teclado.

SQLite, esquema1, exportaciones/importaciones, formatos de preferencias y motores
de cálculo permanecen intactos. No se guardan coordenadas. Se retira el texto
obsoleto que negaba la existencia del seguimiento opcional en segundo plano.
Las 14 carátulas, IMedia, recursos originales y firma histórica se conservan.

## Comprobación física pendiente

Comparar en las mismas condiciones de antena/cielo una aplicación original de
navegación con Drive Home visible y al retornar, sin cambiar ajustes globales.
Anotar si el problema es ausencia de fix, velocidad no disponible, saltos o
retardo. Con la autorización ya existente de segundo plano, comprobar si el
registro permanece al abrir navegación y se detiene al desactivarlo. Sin esa
autorización, comprobar que HOME libera su suscripción al salir. Registrar hora,
versión, permisos y estado visible; no copiar coordenadas personales.

## Actualización y recuperación

La identidad exacta de la instalación física todavía debe confirmarse con la
primera línea de Diagnóstico y el APK de origen. Firma/paquete compatibles con
las bases locales code18–22 no demuestran por sí solos qué binario está en la
radio. Mantener **NO-ACTUALIZAR** hasta verificar esa identidad y que code23 sea
superior. La recuperación histórica de v3.6 es un asunto separado.

Antes de una actualización autorizada, exportar vehículo y personalización,
guardar fondos personales y el APK actualmente instalado; disponer del launcher
original como recuperación. Hacer solo actualización normal: cancelar ante
conflicto de firma, petición de desinstalar o downgrade. No borrar datos ni
forzar reinstalación. Para recuperación, volver al HOME original desde Ajustes;
un APK anterior puede ser rechazado por tener menor código. No se instaló nada.

Resultados definitivos, hash y commit de fuente: `vehicle-gps/VERIFICACION.json`.
Las capturas locales usan Robolectric API27, 1024×600 y datos de fixture rotulados;
no representan lecturas o capturas de la autoradio.

Cierre definitivo: fuente 47606c9ca6cf1719389bb0e31be8fbaf1af422e4. Compilación correcta; 256 pruebas en 30 suites, sin fallos, errores ni omitidas. Lint: 0 errores / 106 advertencias pendientes, sin ocultarlas. Se comprobaron 71 archivos originales locales (52 de producción incluidos byte a byte en el APK y 19 fixtures de pruebas). Firma histórica verificada para API27. Se revisaron 16 capturas de Mi vehículo y 14 carátulas regeneradas.
APK SHA-256: 0aba8a8becbd16ed633acb1a38789a0a2223956dbf1f6ce9c77136676d1146a4
