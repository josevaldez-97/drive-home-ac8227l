# Código externo y licencias

## Laucher_8227L_JCAC10003

Repositorio https://github.com/web-gdl/Laucher_8227L_JCAC10003, revisión e88da5330fdcb9c831ff6e53c35cba0e9c953698, The Unlicense. Se adapta la recepción de MediaInfoCallback de JancarBridge.java (campos, respuesta Binder opcional y eventos de tipo y zona) en JancarContract.java y JancarBinderTransport.java, y los tipos, estados y unidades de MediaState.java en JancarContract.java y JancarMediaReception.java. Se adapta también el filtro isSystemSource de SessionProbe.java para el caso de una fuente de terceros, manteniendo el acceso a sesiones que autoriza Android. Se mantienen los límites de memoria, el trabajador IPC compartido, la validación de permisos y fuente de Drive Home y las vistas Android existentes. Licencia incluida en app/src/main/assets/licenses/Jancar-Unlicense.txt. El cambio de iconos usa los componentes de Drive Home y el mismo criterio de estado publicado que MediaWidget.render.

## Dash Car Launcher

`app/src/main/res/layout/dash_app_item.xml` adapta `app_item_big.xml` de
Debashis Nayak, Dash Car Launcher, revisión `de0cdfa67042b26971b9a7b3059385fbbffed83b`.
La licencia MIT se distribuye en `app/src/main/assets/licenses/Dash-MIT.txt`.
El selector emplea la misma idea de listar actividades lanzables, conservando los controles
de permisos y el repositorio de iconos propio de Drive Home.

## DashFlow

`app/src/main/res/drawable/bg_card_frosted_rect.xml` from HarideepS/DashFlow, revision `34a235cb5ccbbc9657c9fdd0e0a0263090867cd8`, imported as `dashflow_control_surface.xml`. MIT notice bundled in `app/src/main/assets/licenses/DashFlow-MIT.txt`.

## Herramientas externas de desarrollo (2026-12-10)

No se incluyen en el APK ni se redistribuyen sus fuentes o binarios en esta rama.
Serena: oraios/serena 09b14b9, GPL-3.0-or-later (SolidLSP MIT).
ADB MCP Bridge: aerickson/adb_mcp_bridge 2e1f11d, MPL-2.0; el wrapper propio importa
el paquete externo sin copiarlo. Context7 oficial Upstash MIT, servicio remoto sujeto
a sus términos. JADX1.5.7 Apache-2.0 reutilizado mediante Craft existente.
Android Skills oficial Apache-2.0 solo consultado, no copiado ni instalado.
Procedencia completa, revisiones y límites en docs/INFRAESTRUCTURA.md.
