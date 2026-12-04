# Formato propio v1

Ejemplos ejecutables: [reference](../app/src/main/assets/skins/reference.json) y [split](../app/src/main/assets/skins/split.json). SkinSpec valida version1, lienzo 1024x600, nodos con rectangulos/tipos/estilos/bindings/visibilidad/acciones cerradas.

Maximo 80 nodos, limite nominal 64KiB de texto, IDs unicos, rectangulos dentro del lienzo y botones minimo 44 unidades. Rechaza claves/tipos/acciones desconocidos. Solo skins incluidos; sin scripts, reflexion, clases, rutas, assets remotos o Intents desde JSON.

SkinView genera vistas nativas, conserva proporcion. LabController unico decide capacidades reales. MediaState inmutable: tiempos ms o desconocido, metadatos ausentes no inventados. Cambiar skin no agrega backend ni suscripcion.

En v0.2 el limite se comprueba sobre bytes UTF-8 y las sumas de coordenadas usan long para rechazar desbordamientos.
