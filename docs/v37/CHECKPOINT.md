# Drive Home 3.7 modular — checkpoint local

Rama `experimental/drivehome-v37-modular-development`, base local `fc0605d`.
Avance autorizado desde la copia disponible: **no es sucesora reconciliada de
la v3.6 instalada**. Las 167 pruebas de aquella base no están aquí; se conservó
la suite local de 138 y se añadieron pruebas específicas. Validación final: **188 pruebas, 0 fallos/errores/omitidas; lint 0 errores y 77 advertencias**. Resultados exactos en `VERIFICACION.json`.

## Implementado

- Motor Java de viaje: distancia, tiempo visible/tiempo en movimiento, media,
  máxima, rumbo y altitud recientes. Una sola entrada desde GpsSpeed/GpsWorker.
  Filtros de edad, precisión, velocidad, duplicados, parada, saltos y huecos.
- GPS acumulado, parcial independiente, referencia manual del vehículo e
  historial de correcciones. Coordenadas solo como ancla transitoria en RAM.
- SQLite v1 en un trabajador: viajes, días, cargas, servicios y perfil. Estado
  de viaje guardado cada 30 s y al pausar; una terminación abrupta puede perder
  hasta ese intervalo. Las muestras GPS no provocan escrituras de contadores
  en cada actualización.
- Formularios nativos de vehículo, combustible y mantenimiento: agregar,
  editar, eliminar con confirmación, historial, resumen por mes/año. No hay
  límite de 30 cargas; la lista principal muestra las últimas 50 y permite
  acceder a todas. Monedas distintas no se convierten ni suman ficticiamente.
- Consumo lleno-a-lleno con parciales intermedias. Autonomía/combustible son
  estimaciones que requieren tanque, rendimiento y referencia manual válidos.
  Solo se descuenta distancia GPS registrada; recalibrar si se viajó fuera
  del registro. Agregar/editar/eliminar cargas invalida la referencia restante.
- Vencimientos por fecha, kilometraje o ambos, sin intervalos oficiales
  inventados. Avisos dentro de Mi vehículo; sin notificaciones en segundo plano.
- Respaldo JSON del vehículo transaccional y validado, y otro de personalización
  con lista explícita de claves. No importa privilegios multimedia ni activa
  registro de viaje. Las imágenes personales se trasladan aparte; si falta una,
  se rechaza importar su configuración. No se afirma compatibilidad con el
  formato de respaldo de la v3.6 reconciliada aún desconocido.
- A–G e índices 0–6 conservados. H–N nativas adicionales, galería filtrable,
  vista previa, selección/guardar/cancelar, fondo/acento/opacidad/accesos por
  carátula, instrumentos configurables y páginas J ordenables/ocultables.
  J y el panel de N admiten deslizamiento; se cancela el clic subyacente.
- Orden de favoritos y grupos adicionales en claves `*_v37`, para facilitar
  reconciliación posterior sin pisar formatos desconocidos de la otra base.
- Panel multimedia compartido H–N: icono neutro, metadatos reales, progreso
  condicionado y tres controles. Se actualiza por eventos, sin sondeo desde GPS.
  Reutiliza MediaCoordinator/OemMediaObserver, opt-in y comandos a una sesión.
- Volumen Android, silencio/restauración, brillo de ventana y herramientas
  existentes reutilizados en G–N. Bluetooth usa la consulta legacy ya validada
  para API27; los dos errores de lint anteriores se corrigieron sin ampliar
  permisos ni habilitar Binder.

## Pendiente del plan completo

- Registro GPS opt-in mientras otras apps están abiertas: todavía no hay
  servicio en primer plano. Ahora se registra solo con Drive Home visible;
  al pausar se guarda y se rompe el segmento. No se simula continuidad.
- Reconciliar contra fuentes y pruebas de v3.6; integrar módulos primero y
  adaptar NativeDriveActivity/ConfigStore/FavoriteStore, sin reemplazarlos
  enteros en la base instalada. No confundir cantidades de pruebas con equivalencia.
- Aviso opcional de límite de velocidad y costo estimado del viaje en la interfaz.
- Editor completo de nueve secciones, tamaños/estilos de widgets, selector de unidades y fotografía
  de vehículo, instrumentos intercambiables en A–G y héroe alternativo en M.
- Copia portátil de imágenes dentro del respaldo y migración del formato
  histórico de la otra PC. Notificaciones de mantenimiento fuera del launcher.
- Validación física de GPS, odómetro y rendimiento, volumen del amplificador,
  brillo y sesiones reales Jancar. Radio/frecuencia/Binder propietario siguen
  en cuarentena; abrir la app original no equivale a controlarla.

No se tocó main, la firma histórica, Land/AppLand, firmware ni servicios OEM.
No se instaló ni publicó automáticamente. Las capturas son Android Canvas local;
las que muestran registros de prueba están rotuladas como simuladas. No hay
datos de demostración en producción. Las miniaturas privadas de la galería se
generaron de A–N sin sesiones ni datos de vehículo simulados y permanecen ignoradas. Representan la disposición predeterminada, no una previsualización dinámica de todos los ajustes.

## Retomar

Abrir esta rama en `C:/APK aUTO RADIO/drivehome-v37`. Leer este checkpoint y
`VERIFICACION.json`; ejecutar `scripts/build-local.ps1` con el toolchain local
y clave externa. El respaldo previo está en
`SINCRONIZACION_DRIVE_HOME_2026-12-04/respaldo-local-completo.bundle`.
El bundle de entrega contiene solo la rama modular y su ascendencia saneada;
los originales privados siguen fuera de Git. No se usan claves de plataforma.

La comparación conceptual usó el clon externo ya auditado, commit
`e88da5330fdcb9c831ff6e53c35cba0e9c953698` (Unlicense): Trip, GpsTracker,
FuelLog y las referencias previas de multimedia. Implementación propia; no se
importaron clases, firma ni recursos del launcher externo. Se evita su límite
de 30 cargas y la suposición de que toda carga llena el tanque.

## Advertencias y rendimiento

Las 77 advertencias de lint son: 52 recursos referidos dinámicamente, 15 de
localización de textos, 4 de commit de preferencias, 3 constructores de vistas
programáticas y una de cada tipo DiscouragedApi, ClickableViewAccessibility y
ExifInterface. No se añadieron supresiones generales ni se eliminó patrimonio
visual para reducir el contador. El XML conserva las ubicaciones para su revisión.
La prueba de las 14 vistas registró tiempo de renderizado/PNG y heap del JVM;
no equivale a RAM/PSS ni fluidez de la radio. No se certifica ausencia de fugas
mediante una captura local; falta medir ciclos prolongados en hardware.