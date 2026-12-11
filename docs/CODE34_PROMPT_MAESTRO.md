# DRIVE HOME EXTENDED — CODE34
## COMPOSITOR UNIVERSAL Y PERSONALIZACIÓN VISUAL

Continuar desde ac3d650 en experimental/drivehome-visual-code34. Comprobar el checkpoint vigente y los cambios locales antes de comenzar.

La recuperación de recursos, firma histórica, arquitectura inicial y cuatro velocímetros ya está realizada. No repetir esos trabajos.

OBJETIVO GENERAL

Transformar Drive Home en un launcher completamente personalizable mediante un único compositor visual, conservando los motores funcionales de code33.

REUTILIZAR PRIMERO, ADAPTAR DESPUÉS Y DESARROLLAR DESDE CERO SOLO CUANDO SEA NECESARIO.

## 1. CORRECCIÓN PRIORITARIA

El usuario detectó que al modificar la ubicación o tamaño del widget multimedia, la información continúa apareciendo, pero desaparecen los botones de control.

Investigar y corregir la causa visual.

Comprobar dimensiones, recortes, reconstrucción de vistas, distribución, listeners y enlaces con los comandos existentes.

Garantizar que anterior, reproducir/pausar y siguiente permanezcan visibles y operativos.

Reducir primero portada e información secundaria cuando falte espacio.

Establecer dimensiones mínimas seguras para cada widget.

No modificar el motor multimedia para resolver un problema de presentación.

## 2. COMPOSITOR UNIVERSAL

Unificar progresivamente Visual Lab y las capacidades útiles del editor histórico.

Todas las carátulas activas deben utilizar el mismo sistema de componentes y permitir exactamente las mismas funciones de personalización.

Permitir:
- Añadir widgets.
- Eliminar widgets.
- Mover y ordenar.
- Cambiar dimensiones.
- Intercambiar modelos.
- Configurar apariencia individual.
- Guardar y duplicar composiciones.
- Restaurar diseños originales.

Utilizar una cuadrícula adaptable con zonas combinables, evitando superposiciones accidentales.

Adaptar el contenido al área útil real, tanto con barra superior visible como en modo ampliado.

No crear un motor visual diferente para cada carátula.

## 3. CATÁLOGO DE CARÁTULAS

Reducir el catálogo activo a:

- C30 Premium: distribución de tres columnas.
- Sport Dashboard: instrumentos protagonistas.
- Media Center: multimedia protagonista.
- Natural Minimalista: reloj y accesos directos.
- Composición libre: pantalla personalizable desde cero.

Estos son diseños iniciales, no limitaciones funcionales.

Todas deben admitir los mismos widgets, opciones y estilos.

Reutilizar las mejores partes de las carátulas históricas y Visual Lab.

Archivar los diseños restantes, conservando recursos, configuraciones y mecanismos de recuperación.

No eliminar definitivamente ningún recurso histórico.

## 4. BIBLIOTECA UNIVERSAL DE WIDGETS

INSTRUMENTOS:
- Los cuatro velocímetros actuales.
- Relojes y fecha.
- Brújula.
- Estado GPS.

MULTIMEDIA:
- Compacto.
- Horizontal.
- Portada grande.
- Presentación específica de Radio FM.

Todos conectados al mismo motor y comandos existentes.

VEHÍCULO:
- Viaje diario.
- Odómetro.
- Consumo.
- Autonomía estimada.
- Tiempo en movimiento y detenido.
- Mantenimiento.

APLICACIONES:
- Aplicaciones individuales.
- Favoritos.
- Grupos.
- Dock.
- Accesos rápidos.

Reutilizar los componentes existentes. No inventar datos ni funciones no disponibles.

## 5. PERSONALIZACIÓN COMPLETA

Crear dos niveles de apariencia:

A. Tema general de la composición.
B. Personalización individual de cada widget.

Permitir configurar:

TIPOGRAFÍA
- Tipo de letra.
- Tamaño.
- Grosor.
- Color.
- Alineación.
- Estilos de números.

COLORES
- Color principal.
- Color secundario.
- Color de textos.
- Color de instrumentos.
- Color de controles.
- Color de tarjetas.
- Fondo sólido o degradado.

ESTILO
- Transparencias.
- Bordes opcionales.
- Redondeado de esquinas.
- Márgenes.
- Espaciado.
- Visibilidad de etiquetas.

Permitir colores personalizados, no solamente paletas predefinidas.

Mantener límites de legibilidad y tamaños táctiles adecuados.

Guardar preferencias independientes por composición y widget, con opción de heredar o restaurar el tema general.

Mantener perfiles diurnos y nocturnos.

## 6. FONDOS Y VEHÍCULO VISUAL

Separar completamente fondo, vehículo, widgets y distribución.

El automóvil central NO debe ser obligatorio.

Permitir:
- Mostrar u ocultar el vehículo.
- Cambiar imagen.
- Posición libre dentro de límites seguros.
- Tamaño.
- Encuadre.
- Transparencia.
- Vista frontal o trasera disponible.
- Sustituirlo por otros elementos visuales.

Al ocultarlo, permitir aprovechar ese espacio con widgets.

Unificar los fondos existentes en una galería.

Incorporar categorías y favoritos, colores sólidos, degradados y selección de imágenes importadas.

Evitar fondos repetitivos.

Buscar recursos nuevos únicamente cuando sean necesarios, verificando licencias y optimizando resolución y memoria.

## 7. GALERÍA Y ORGANIZACIÓN DE AJUSTES

Conservar el estilo del menú histórico de carátulas con miniaturas reales.

Una sola galería visual para los diseños activos y personalizados.

Permitir seleccionar, previsualizar, editar, duplicar, marcar favorito y restaurar.

Organizar Ajustes en:

1. Apariencia y carátulas.
2. Aplicaciones y accesos.
3. Multimedia.
4. Mi vehículo y GPS.
5. Sistema y respaldo.

Eliminar duplicaciones sin eliminar funcionalidades.

Mantener la edición separada del HOME cotidiano.

Centro de control opcional, limitado a accesos rápidos útiles.

No añadir nombres técnicos ni opciones permanentes de edición en la parte superior del HOME.

## 8. PROTECCIÓN FUNCIONAL OBLIGATORIA

Code33 funciona físicamente en la autoradio:

- Música USB.
- Bluetooth Audio.
- Radio FM.
- Controles multimedia.
- Velocidad GPS.
- Inicio automático de viaje.
- Registro de recorrido.

Proteger estrictamente estos resultados.

No modificar:
- MediaCoordinator.
- JancarImediaProvider.
- JancarBinderTransport.
- JancarMediaReception.
- Comandos Jancar.
- Selector de fuentes actual.
- Corrección del ciclo de vida multimedia de code33.
- Motor GPS.
- TripTrackingService.
- Combustible.
- SQLite e historial.
- Servicios funcionales.

YouTube continúa pendiente de validación física. No desarrollar otra integración multimedia por ahora.

No crear motores, conexiones ni suscripciones paralelas.

## 9. COMPATIBILIDAD Y RENDIMIENTO

Hardware AC8227L, ARMv7, 2 GB RAM, Android 8.1/API27, pantalla 1024×600.

Mantener:
- com.ac8227l.drivehome.
- Firma histórica.
- Java.
- Android Views.
- XML.
- Canvas.
- SQLite.
- Recursos privados.
- Jancar y Land/AppLand.

No utilizar Compose, WebView como interfaz principal ni dependencias pesadas.

Reutilizar recursos gráficos y evitar asignaciones innecesarias durante el renderizado.

## 10. METODOLOGÍA Y AHORRO DE TOKENS

Utilizar RTK, Skills y herramientas disponibles.

Trabajar incrementalmente según las etapas anteriores.

No realizar auditorías repetitivas ni reconstrucciones innecesarias.

Ejecutar pruebas focalizadas por etapa y publicar checkpoints coherentes.

No generar una APK definitiva por cada modificación pequeña.

Priorizar primero la corrección multimedia visual y el compositor universal.

No detenerse exclusivamente en documentación: implementar las mejoras progresivamente.

Si una modificación amenaza el motor funcional, detener esa modificación concreta, documentar el riesgo y continuar con las tareas visuales independientes.

## 11. VALIDACIÓN

Utilizar el emulador API27 existente.

Comprobar:
- Todos los diseños activos.
- Los cuatro velocímetros.
- Añadir, eliminar, mover y dimensionar widgets.
- Conservación de botones multimedia.
- Diferentes tamaños de pantalla.
- Modo día y noche.
- Tipografías y colores.
- Persistencia de preferencias.
- Restauración de composiciones.
- Consumo de memoria.
- Protección de los archivos funcionales.

Usar datos simulados exclusivamente en pruebas.

Generar capturas reales del emulador y una galería visual completa, incluyendo imágenes y HTML dentro de la misma carpeta.

Ejecutar suite completa y lint al cerrar la implementación.

## 12. ENTREGA

Publicar los avances en experimental/drivehome-visual-code34.

Actualizar STATUS.md, NEXT_TASK.md y CHANGELOG.md.

Preparar una única entrega final code34 con APK firmada, SHA256, capturas, resultados de pruebas y guía de validación.

Conservar code33 como respaldo funcional.

No modificar main.
No instalar automáticamente en la autoradio.

Informar claramente qué se implementó, qué se reutilizó y qué queda pendiente.

Modo ahorro de tokens.