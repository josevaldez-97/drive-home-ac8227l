> Informe histórico saneado. Su estado corresponde a su fecha; consultar ESTADO_ACTUAL.md para la situación vigente. Algunos enlaces a binarios/evidencias originales son referencias al archivo local privado y no se distribuyen.

# Drive Home v2.2 — propuesta visual y plan de implementación

26/10/2026 · Proyecto exclusivo AC8227L / 8227L_demo. **Etapa de propuesta: no se programó una nueva versión Android, no se compiló APK, no se usó ADB ni se modificó la autoradio.**

Abrir `PROPUESTA_VISUAL_V2_2.html`: seis vistas propuestas, ajustes interactivos, comparación con capturas reales anteriores y cajones de referencia. La página solo simula destinos y guarda sus propias preferencias en el navegador; no controla Android. Las maquetas HTML no sustituyen la validación posterior de las vistas Android nativas.

## Evidencia revisada y versión de partida

- `DRIVEHOME_V2_0_1_NAVEGACION/DIAGNOSTICO_NAVEGACION_V2_0_1.md`: protección de callbacks obsoletos, generaciones de pantalla, cancelación de gestos, pruebas de rutas exclusivas.
- `DRIVEHOME_V2_0_1_REAL/PRUEBA_REAL_DRIVEHOME_V2_0_1.md`: seis estilos y páginas1→2→1 comprobados; el usuario confirmó fluidez e iconos correctos. La interrupción posterior tuvo intervención manual reconocida; no prueba una regresión automática de navegación.
- `DRIVEHOME_V2_1_INTEGRACION_JANCAR/01_MAPA_MULTIMEDIA_OEM.md`, `02_METODOS_Y_LIMITACIONES.md`, `03_VIABILIDAD_TEMAS_JANCAR.md`: limitaciones de MediaSession y de los contratos OEM privados; no hay vía documentada para insertar A–F en Jancar.
- `DRIVEHOME_V2_1_REAL/PRUEBA_REAL_DRIVEHOME_V2_1.md` y JSON posteriores: actualización v2.1 instalada, seis HOME abiertos, acceso a notificaciones concedido manualmente, apertura de Música OEM comprobada. **La reproducción USB, sus metadatos, transportes y volumen audible no quedaron validados. Tampoco consta cierre final de esa sesión.** No se transforma ese informe parcial en un resultado completo.
- Código `NativeDriveActivity`, `ConfigStore`, `OemIntegration`, `AppRepository`, `GpsSpeed`, `SpeedValue`, `GpsDialView` de v2.0.1 y v2.1. Las dos versiones son Android nativo, sin WebView.

Base propuesta: navegación y cajón de v2.0.1, conservando la continuidad de paquete/preferencias de la versión instalada v2.1. No tratar el reproductor experimental como una función OEM validada. La futura actualización necesitará versionCode superior a6 y la misma firma.

## Decisión vigente: eliminar los paneles multimedia

La corrección del usuario reemplaza la propuesta anterior de tres accesos agrupados. **A–F no tendrán panel multimedia, reproductor ni tarjeta equivalente.** FM, Música y Bluetooth seguirán como iconos normales en la fila/mosaico de aplicaciones y en los accesos laterales ya existentes. No se introduce otro bloque con esas tres funciones. El espacio pasa a paisaje, reloj, GPS en B/E e iconos.

## Qué se mantiene, qué se elimina

| Elemento | Propuesta v2.2 |
|---|---|
| Seis estilos A–F | Mismos nombres, identidad visual, reloj y paleta; distribución refinada para liberar el fondo |
| Cajones | Mismos iconos reales de PackageManager, búsqueda, filtros existentes, páginas horizontales y protección frente a clic tras swipe |
| Multimedia | Eliminar completamente el panel y sus carátulas/metadatos/transportes. Mantener solo iconos normales de aplicaciones OEM |
| GPS | Conservar íntegros GpsSpeed, SpeedValue y GpsDialView, su calidad/antigüedad, conversión y ciclo de vida; sin inventar velocidad ni activar GPS al abrir Ajustes |
| Navegación | Conservar OemIntegration y asociaciones existentes; un toque abre exclusivamente su función |
| Personalización | Ajustes propios con Diseño/Fondo/Accesos, vista previa, Guardar y Cancelar |
| Fondos C30 | Panorama continuo; eliminar las capas independientes `*_car` que producen apariencia de recorte superpuesto |
| Jancar | Acceso explícito de retorno; permanece instalado. Drive Home no lo detiene ni sustituye como HOME |

El usuario informa que el velocímetro funciona y mide velocidad. Se conserva esa implementación; no se atribuye a una prueba de conducción realizada por Codex. GPS aparece actualmente en B/E. No se añade un nuevo velocímetro a los demás estilos ni se cambia dónde se muestra.

`BASELINE_CONSERVAR.json` registra SHA-256 e igualdad entre v2.0.1/v2.1 de los cinco archivos comparados. Los tres archivos GPS son idénticos byte a byte. La integración de personalización no debe introducir cambios indirectos en activación, permisos, lectura o pausa/reanudación GPS; también se comparará su cableado en NativeDriveActivity. El código actual detiene la lectura al entrar a administración/cajón: preservar esa semántica salvo necesidad demostrada y aprobada.

## Propuesta de cada HOME

| Diseño | Redistribución propuesta | Accesos conservados |
|---|---|---|
| A · CarPlay | Reloj amplio arriba a la izquierda, paisaje libre a la derecha y mosaico3×2 más bajo | Seis iconos originales y barra lateral |
| B · Dashboard | Reloj a la izquierda, GPS a la derecha, automóvil en el centro y fila inferior | Seis iconos originales; Navegación abre su app desde su icono |
| C · Paginado | Reloj centrado, paisaje abierto y fila horizontal baja | Seis iconos originales y entrada al cajón paginado |
| D · C30 Premium | Reloj lateral, centro despejado para el coche y fila inferior | Seis iconos originales y lateral |
| E · C30 Digital | Reloj y GPS a la izquierda; centro/derecha abiertos al panorama | Seis iconos originales y lateral |
| F · C30 Night | Reloj a la derecha, ambiente nocturno y fila baja de aplicaciones | Seis iconos originales y lateral |

**Ninguno incluye panel multimedia**, ni siquiera un contenedor de accesos agrupados. No hay play/pausa, anterior/siguiente, barra de progreso, carátula o estado de conexión. Los iconos FM/Música/Bluetooth abren exactamente los destinos originales ya identificados. La lectura GPS no cambia; únicamente se propone la posición y el espacio de su vista en B/E.

Las seis distribuciones están registradas en `LAYOUTS_PROPUESTA.json`. Los PNG de `PREVIAS/` son renderizados locales de esa especificación, no capturas del APK ni del navegador. La propuesta interactiva usa la misma distribución. Los cajones de referencia continúan siendo capturas históricas identificadas.

## Cómo funciona cada acceso

Se reutiliza `OemIntegration.open()` con comprobación de actividad exportada, habilitada y permisos disponibles. Se respetan asociaciones guardadas cuando correspondan. Los destinos siguientes son los valores OEM predeterminados identificados; no se escribirán asociaciones para forzarlos.

| Acceso | Destino conocido | Acción y límite |
|---|---|---|
| Música | `com.jancar.music/.activity.MainActivity` | Abre el reproductor original. No envía play ni altera USB/listas. La app OEM puede reanudar por su propio comportamiento |
| Radio FM | `com.jancar.radio/.activity.RadioMainActivity` | Abre la interfaz original. No envía comandos de emisora, búsqueda o volumen; puede activar la fuente por lógica OEM |
| Bluetooth | `com.jancar.bluetooth/.ui.MainActivity` | Abre la interfaz Bluetooth original. No inicia llamada, emparejamiento ni reproducción; no se presenta como reproductor A2DP |
| Navegación | `com.google.android.apps.maps/com.google.android.maps.MapsActivity` o asociación conservada | Abre navegación; sin ruta, destino o velocidad de ejemplo |
| YouTube | Paquete oficial `com.google.android.youtube` | Resuelve su entrada pública; sin orden de reproducir ni sustitución por navegador |
| Aplicaciones | Cajón interno | Conserva páginas, búsqueda e iconos reales |
| Ajustes de Drive Home | Pantalla interna | Diseño, fondo y accesos. No abre Android Settings por el mismo control |
| Android Settings | `com.android.settings/.Settings` | Acceso explícito y separado dentro de Accesos |
| Volver a Jancar | `com.android.launcher3/com.jancar.launcher.act.ActLauncher` | Abre HOME OEM explícitamente; sin cambiar predeterminados |

Si un destino falta o no es accesible, mostrar «Aplicación no disponible» sin abrir otra función. Atrás desde ajustes/cajón vuelve al HOME interno; Atrás desde HOME conserva el retorno explícito a Jancar. El botón Inicio del sistema sigue bajo control Android/Jancar. El regreso desde las apps OEM se verificará posteriormente; abrir una actividad no garantiza el comportamiento de Atrás de esa app.

## Ajustes y persistencia

1. Entrada visible mediante engranaje en el lugar del menú superior, conservando el acceso de administración por reloj si no interfiere con navegación.
2. **Diseño:** seis miniaturas y nombre A–F. Selección preliminar; Guardar aplica y persiste, Cancelar descarta.
3. **Fondo:** del diseño, panorama C30 propuesto, paisaje incluido o imagen propia. Mantener una elección global sencilla, sin alterar el estilo elegido ni sus accesos.
4. **Imagen propia:** selector de documentos Android; selección manual del usuario, lectura limitada al URI elegido, decodificación con límite de tamaño y copia a almacenamiento privado de Drive Home. Sin explorar USB ni pedir permiso de almacenamiento amplio. Antes de implementarlo verificar contrato API27 y errores de URI/cancelación.
5. **Vista previa:** conservar zonas seguras de reloj, GPS e iconos. Recorte horizontal explícito antes de Guardar. No escribir fuera de la app.
6. **Restaurar fondo de Drive Home:** devuelve únicamente su elección de fondo al predeterminado del estilo, sin borrar tema, asociaciones o datos ajenos.

Conservar `SharedPreferences("drivehome")` y JSON `launcher_config_v1`, incluidas las claves `theme` y `targets`. Agregar campos versionados de fondo sin reconstruir ni sobrescribir el JSON existente. Una configuración antigua sin esos campos usa el fondo predeterminado. Aplicar cambios como conjunto coherente; si falla copiar/decodificar una imagen, preservar el fondo anterior. No usar `pm clear` ni recrear preferencias al actualizar.

## Fondo del Voleex C30

`assets/c30_panorama_propuesto.png` es una **nueva propuesta generada**, usando las imágenes locales de coche y paisaje como referencias. No modifica los originales ni certifica fidelidad fotográfica exacta al vehículo del usuario. Carrocería, parrilla, luces y proporciones deberán revisarse antes de integrar el recurso definitivo.

La escena corrige conceptualmente suelo, perspectiva, sombra de contacto y reflejos. La maqueta reutiliza ese estudio común para A–F; la producción requiere encuadres por diseño para evitar que el velocímetro o la fila inferior oculten el coche. B pierde solo la fotografía decorativa rectangular; conserva su dial y señales GPS. Los paisajes/iconos originales permanecen disponibles y no se alteran sus archivos.

Evitar animación, vídeo de fondo y blur calculado por cuadro. Conservar el panorama como una sola escena, sin volver a recortar/pegar el coche sobre la UI. Preparar imágenes al tamaño de uso y decodificarlas una vez; controlar caché y memoria. La revisión de composición se hará también con la barra OEM de66px y contenido útil534px.

## Qué hacer con la integración experimental v2.1

No conectar MediaModel, AndroidMediaBridge o su panel de volumen a los HOME v2.2. No hay un control de volumen audible OEM comprobado que justifique mostrarlo como función real. El control físico/OEM continúa siendo el método de volumen.

La futura app no necesita descubrir sesiones ni recibir notificaciones para abrir estas actividades. El acceso especial fue concedido manualmente en la prueba anterior: **en esta tarea no se revoca ni modifica**. El diseño de migración deberá dejar de enlazar/consultar el servicio propio sin alterar autorizaciones Android automáticamente; documentar luego la revocación manual opcional. Verificar antes de publicar si se retira su declaración del manifest y cómo conserva Android la autorización, sin prometer que una actualización la borre. No se modificará el permiso GPS existente. La necesidad de MODIFY_AUDIO_SETTINGS desaparece si se retira su único uso; confirmar manifest/diff de permisos antes de la futura actualización.

## Plan de implementación posterior

1. Partir de una copia exclusiva del código revisado; conservar originales, firma y recursos de referencia. Fijar paquete y versionCode de actualización.
2. Eliminar `media()` y toda llamada que construya un panel multimedia. Redistribuir reloj, GPS B/E y fila/mosaico según las seis propuestas; no sustituir el panel por otra tarjeta. Conservar `bindClick`, `navigationEpoch`, `currentControl`, espera de transición y cancelación de swipe.
3. Añadir ajustes de diseño/fondo con preferencias compatibles. Mantener `OemIntegration` y `AppRepository`; no introducir broadcasts ni servicios OEM privados.
4. Integrar panoramas aprobados y eliminar únicamente capas decorativas de coche superpuesto; no tocar GPS ni controles del vehículo.
5. Pruebas locales API27: rutas exclusivas de los iconos normales de aplicaciones en A–F; ausencia de paneles multimedia,36 transiciones de estilos, callbacks obsoletos, gestos cancelados, cajones y páginas completas, persistencia/migración/cancelación, imagen inválida/URI inaccesible, ausencia de datos ficticios y manifest sin HOME/autoarranque.
6. Comparar hashes GPS y ejecutar pruebas existentes de SpeedValue y ciclo de vida. No convertir una mejora estética en un cambio de adquisición GPS.
7. Renderizar los seis HOME y cajones con área útil1024×534 y1024×600; revisar contraste, límites táctiles y textos. Verificar memoria/cachés sin declarar fluidez física por un resultado local.
8. Compilar solo después de aprobación visual e implementación verificada; presentar APK, firma, permisos y reversión antes de autorizar una instalación posterior.

## Prueba física futura y reversión

No forma parte de esta tarea. Requerirá verificar otra vez identidad, HOME93/46, firma y copia instalada; actualizar solo Drive Home preservando datos. Con vehículo estacionado, probar cada acceso y retorno de forma separada, sin reproducción o llamadas enviadas automáticamente. Conservar capturas y detenerse ante apertura inesperada.

Volver a Jancar por su actividad conocida no requiere desinstalar Drive Home ni escribir Land/AppLand. No prometer un downgrade con conservación de datos: Android puede rechazarlo. La reversión inmediata de personalización será restaurar fondo/tema dentro de Drive Home; la de interfaz, abrir Jancar.

## Entrega y límites

- `PROPUESTA_VISUAL_V2_2.html`: seis propuestas corregidas sin panel multimedia y ajustes navegables. Las capturas comparativas están identificadas como históricas, no como v2.2 instalada.
- `assets/c30_panorama_propuesto.png`: estudio nuevo del fondo, pendiente de aprobación de encuadre/fidelidad.
- `BASELINE_CONSERVAR.json`: hashes de código que debe preservarse.
- `PROMPT_FONDO_C30.md`: referencias, método y especificación de generación.
- `VALIDACION_PROPUESTA.json`: comprobaciones locales y límites de verificación.

No se inició otra reproducción, no se otorgaron/revocaron permisos, no se cambió HOME, Land/AppLand, Jancar, MCU/CANBUS, cámara o firmware. Tampoco se verificó su estado actual mediante ADB, porque el pedido limita esta etapa a preparar la propuesta en PC.

## Revisión visual de la corrección

Se entrega `PREVIAS/CONTACTO_A_F.png` con las seis propuestas y un PNG1024×600 por diseño. Los renderizados emplean los fondos e iconos originales de la propuesta y geometría compartida con el HTML. La barra OEM66px se reserva; contenido útil534px. Sin código Android modificado, compilación, instalación ni ADB. Las pruebas de interacción Android, fluidez y adaptación física no se dan por realizadas. Guardar/Cancelar de la personalización se mantiene en la maqueta y en el plan de migración.
