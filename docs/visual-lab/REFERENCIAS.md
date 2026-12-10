# Selección de referencias · 10/12/2026

Se consultaron los ocho repositorios autorizados mediante el conector GitHub y
los checkouts locales existentes. No se importaron aplicaciones ni dependencias.

| Repositorio | Licencia observada | Selección y compatibilidad |
| --- | --- | --- |
| [Rochafelip/JancarLauncher](https://github.com/Rochafelip/JancarLauncher) | MIT | README, recursos y arquitectura revisados. Referencia de fondo integrado, reloj y controles. Su Home usa Compose y sus funciones CAN/OBD no corresponden a este laboratorio; no se importan. |
| [Kesh-2k/kesh-car-launcher](https://github.com/Kesh-2k/kesh-car-launcher) | MIT | Reutilización directa del componente Canvas `Home.AreaFrame` y del VectorDrawable `car_generic.xml`. Atribución y blobs en THIRD_PARTY_NOTICES. Se mantienen fuera los motores de mapas y multimedia. |
| [MertCicen/AutoOSLauncher](https://github.com/MertCicen/AutoOSLauncher) | MIT | Recursos, layouts y build revisados. Usa Kotlin, Material, ConstraintLayout, AppCompat y coroutines. No se incorporan estas dependencias a un launcher Java nativo ya funcional. |
| [HarideepS/DashFlow](https://github.com/HarideepS/DashFlow) | MIT | Reutilización adicional de `bg_toggle_pill.xml`. La superficie `dashflow_control_surface.xml` ya provenía de esta referencia y se conserva. |
| [debashisn94/dash-car-launcher](https://github.com/debashisn94/dash-car-launcher) | MIT | Se reutiliza la tira de accesos existente que infla `dash_app_item.xml`, adaptado de su `app_item_big.xml`. No se duplica el repositorio de iconos ni el selector. |
| [maldos23/open-car-project](https://github.com/maldos23/open-car-project) | Apache-2.0 | Recursos y build revisados en develop: Compose y bibliotecas adicionales. No se incorpora su host, ADB interno ni mapas; no aportan una ventaja de presentación que justifique ese coste aquí. |
| [google/material-design-icons](https://github.com/google/material-design-icons) | Apache-2.0 | Catálogo permitido para sustituciones posteriores. El laboratorio conserva MediaGlyph, HomeNavigationIcon y los iconos originales de AppRepository; no introduce un catálogo redundante. |
| [web-gdl/Laucher_8227L_JCAC10003](https://github.com/web-gdl/Laucher_8227L_JCAC10003) | Unlicense | Reutilización funcional ya integrada en la base. Se consumen los componentes de presentación existentes sin tocar transporte, recepción ni coordinación multimedia. |

Las licencias de repositorio no acreditan automáticamente todos los activos de
terceros. Se seleccionaron únicamente código Canvas y XML concretos, con licencia
incluida y trazabilidad; no se copiaron fotos, APK, firmware ni marcas externas.
