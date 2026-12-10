# Código externo y licencias

## Laucher_8227L_JCAC10003

Repositorio https://github.com/web-gdl/Laucher_8227L_JCAC10003, revisión e88da5330fdcb9c831ff6e53c35cba0e9c953698, The Unlicense. Se adapta la recepción de MediaInfoCallback de JancarBridge.java (campos, respuesta Binder opcional y eventos de tipo y zona) en JancarContract.java y JancarBinderTransport.java, y los tipos, estados y unidades de MediaState.java en JancarContract.java y JancarMediaReception.java. Se adapta también el filtro isSystemSource de SessionProbe.java para el caso de una fuente de terceros, manteniendo el acceso a sesiones que autoriza Android. Se mantienen los límites de memoria, el trabajador IPC compartido, la validación de permisos y fuente de Drive Home y las vistas Android existentes. Licencia incluida en app/src/main/assets/licenses/Jancar-Unlicense.txt. El cambio de iconos usa los componentes de Drive Home y el mismo criterio de estado publicado que MediaWidget.render.


### GPS, odómetro y combustible en code30

Se reutilizan de la misma revisión e88da5330fdcb9c831ff6e53c35cba0e9c953698 de Laucher_8227L_JCAC10003 los siguientes componentes bajo The Unlicense.

- TripService.java → TripTrackingService.java. Se adapta el control de instancia y solicitud pendiente, la promoción al primer plano antes de resolver una cancelación y el canal silencioso. El viaje manual y el registro diario autorizados determinan la vigencia del servicio.
- GpsTracker.java → GpsSpeed.java y VehicleRepository.java. Se adapta la comprobación diferida de señal obsoleta con invalidación del ancla, la reanudación de la escucha mediante el trabajador existente y el guardado periódico de los contadores en SQLite.
- Trip.java → TripComputer.java. Se adapta el filtro que exige el mayor de 15 m y dos veces el error declarado cuando falta velocidad Doppler, el límite de 260 km/h, el reanclaje y el promedio por tiempo efectivo de marcha. Los saltos tras pérdidas de señal no generan segmentos.
- FuelLog.java → FuelMath.java. Se adapta el registro con distancia, litros y costo, y la condición de costo positivo para calcular costo por kilómetro. Se conserva el cálculo acumulado de intervalos lleno a lleno con cargas parciales y la base histórica de Drive Home.

## Dash Car Launcher

`app/src/main/res/layout/dash_app_item.xml` adapta `app_item_big.xml` de
Debashis Nayak, Dash Car Launcher, revisión `de0cdfa67042b26971b9a7b3059385fbbffed83b`.
La licencia MIT se distribuye en `app/src/main/assets/licenses/Dash-MIT.txt`.
El selector emplea la misma idea de listar actividades lanzables, conservando los controles
de permisos y el repositorio de iconos propio de Drive Home.

## DashFlow

`app/src/main/res/drawable/bg_card_frosted_rect.xml` from HarideepS/DashFlow, revision `34a235cb5ccbbc9657c9fdd0e0a0263090867cd8`, imported as `dashflow_control_surface.xml`. MIT notice bundled in `app/src/main/assets/licenses/DashFlow-MIT.txt`.
