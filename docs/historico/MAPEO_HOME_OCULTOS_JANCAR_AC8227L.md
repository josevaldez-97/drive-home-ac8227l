> Informe histórico saneado. Su estado corresponde a su fecha; consultar ESTADO_ACTUAL.md para la situación vigente. Algunos enlaces a binarios/evidencias originales son referencias al archivo local privado y no se distribuyen.

# Mapeo de HOME internos Jancar — AC8227L

Fecha: 23 de octubre de 2026, America/Asuncion. Investigación estática y consultas ADB de solo lectura.

## Resultado

**Se trazó la carga de recursos y la asociación de AppLand para los archivos internos numerados 20, 23, 26 y 35. No quedó demostrada su correspondencia con los cuatro diseños visuales recomendados antes ni una recuperación independiente de la UI. No se recomienda aplicar ninguno todavía.**

Partiendo del estado comprobado Land=93 / AppLand=46 / customer_id=0, el código de normalización produciría estas parejas **si el recurso pretendido fuera exactamente el archivo land_NN.ogg**:

| Recurso interno inequívoco | Land usado para cargarlo | AppLand resultante desde 46 | Clasificación | Riesgo | Probar |
|---|---:|---:|---|---|---|
| assets/land_20.ogg | 20 | 4 | Indeterminado: recursos presentes, funcionamiento no validado | Sin recuperación de emergencia acreditada | No |
| assets/land_23.ogg | 23 | 4 | Indeterminado: recursos presentes, funcionamiento no validado | Igual | No |
| assets/land_26.ogg | 26 | 11 | Indeterminado: asociación de catálogo forzada por código | Igual | No |
| assets/land_35.ogg | 35 | 4 | Indeterminado: recursos presentes, funcionamiento no validado | Igual | No |

**Estos números no se escribieron.** La tabla no autoriza a identificar cualquier imagen llamada “Home 20” con land_20.ogg. La activación exacta de los cuatro diseños visuales originalmente recomendados continúa desconocida hasta fijar su identidad de recurso.

## Corrección de la trazabilidad anterior

Se revisaron los archivos que generaron la recomendación anterior, sin reinterpretar sus nombres como valores de configuración:

- MUESTRA_VISUAL.json guardó aquellos nombres como `selector_home`, con Land desconocido.
- Las capturas contienen literalmente los rótulos **Home 20, Home 23, Home 26 y Home 35**, en las páginas 7, 8, 9 y 12 del selector, respectivamente. Esto documenta el origen de esos cuatro nombres en aquella galería; no demuestra un ID interno equivalente.
- El bytecode de `Page_PopThemeViewPage.InitGridItem` construye el rótulo Home usando el índice de la lista más uno. Separadamente conserva el nombre del archivo de miniatura para obtener el ID interno.
- La entrada marcada **Home 32** corresponde al estado activo **Land=93**. Es un ejemplo comprobado de que la numeración visible y Land difieren.

La recomendación previa fue imprecisa porque no tenía un vínculo de recurso acreditado. **Queda suspendida como recomendación de activación.** En esta investigación no se seleccionó ninguno de esos rótulos. Si “Home 20/23/26/35” designa ahora otros identificadores de un análisis interno, no hay en los entregables anteriores una tabla que los vincule inequívocamente con un archivo; se analiza por separado el caso literal de los assets numerados.

## Estado actual comprobado

Se reconectó únicamente al target previamente autorizado y se verificó `adb devices -l`, estado device, modelo 8227L_demo y hardware ac8227l. Todas las consultas usaron su identificador explícito. No se investigaron otros equipos.

- HOME: com.android.launcher3/com.jancar.launcher.act.ActLauncher.
- PID de Jancar: 1197.
- /jancar/config/ivi-launcher.json: Land=93, AppLand=46; listas LandList y AppLandList vacías.
- persist.jancar.customer_id: 0.
- Settings.Global Launcher_ThemeLand=93; Launcher_ThemePort=6.
- El shell es UID 2000, sin pertenencia al grupo system.
- Configuración principal: propietario root:system, modo 664. `test -w` devolvió 1.
- Las carpetas privadas de Jancar tienen modo 700, propietario system:system.

Los hashes de ivi-launcher.json, ivi-customer.ini e ivi-settings.ini siguen coincidiendo con el respaldo anterior. No se abrieron menús, lanzaron actividades, aplicaron temas ni enviaron broadcasts en esta fase.

## Fuentes y método de análisis local

APK analizado: copia del instalado, SHA-256:

```text
b00394cfaa067a4cc485d0088fed111878bccca791d440fcd7bd893c284723cd
```

Paquete com.android.launcher3, versión 2.0.AllInOne.20240717-152709, versionCode 2020. No había jadx, apktool, aapt/aapt2 ni apkanalyzer en PATH. Se utilizó lectura local de DEX, instrucciones, registros, saltos y tablas packed/sparse-switch; no se presenta como código fuente completo obtenido con jadx.

Se evaluó localmente el control de flujo de `setFixThemeApp` con los valores actuales, sin ejecutar código del APK en Android. Se contrastó Land 93 → AppLand 46 con el estado real y se inspeccionaron las ramas de asignación de los cuatro recursos. La evidencia conserva los offsets recorridos en unidades DEX de 16 bits y las instrucciones relevantes. Esta evaluación no simula el dibujo de layouts ni los servicios OEM.

resources.arsc tiene 203.172 bytes. Su paquete enumera anim, attr, bool, color, dimen, drawable, id, integer, layout, mipmap, string y style: no incluye un tipo array que aporte una tabla R.array de los 55 HOME. Las 39 entradas res/layout* son principalmente AppCompat/notificaciones. Los layouts temáticos están en contenedores de assets, no en esos layouts ordinarios.

Los drawables jancar_theme y jancar_theme_266 son iconos de 144×144 y 152×152; no son una tabla visual de 266 diseños. Los arrays/switches DEX de asociación AppLand son distintos de la lista dinámica de opciones del selector.

## Relación exacta entre preview, layout y configuración

La cadena general acreditada es:

```text
assets/theme_land.ogg → lista de nombres theme/NN.webp
  → ordenación y filtros de configuración/cliente/hardware
  → App_Launcher.mListTheme (lista que puede tener menos entradas)
  → rótulo "Home " + (posición en esa lista + 1)
  → al elegir: extraer NN del nombre de archivo, no del rótulo
  → iIndexTheme_Land = NN (cuando se elige HOME horizontal)
  → switchTheme → setFixThemeApp
  → iIndexTheme_Land_App normalizado según HOME y estado previo
  → getStrZipLayout = land_%02d.ogg, con excepciones explícitas
  → Act_Launcher.InitMapPage decide page_main y variantes de cliente
  → MyUi / MainView / Page_Main construyen las vistas
```

Las miniaturas pueden sustituirse por variantes theme_en, theme_8227, theme_phonelink o theme_<customer>, con las condiciones del código y disponibilidad del recurso. Una imagen alternativa puede conservar el mismo ID; tampoco implica un HOME adicional.

`getStrZipLayout` tiene excepciones para Land 17/cliente 52, Land 31/cliente 16 y variantes nocturnas de 161/188. **No contiene una excepción de nombre de contenedor para 20, 23, 26 o 35.** `getStrZipLayoutApp` construye land_app_%02d.ogg para el catálogo horizontal.

### AppLand no es siempre una constante única del HOME

Con AppLand inicial 46, la normalización descarta esa combinación para los cuatro recursos de la tabla. Pero 20, 23 y 35 admiten conservar ciertos valores entrantes; no debe afirmarse que siempre fuerzan 4 desde cualquier estado:

| Recurso interno | AppLand entrantes que se conservan según evaluación local para cliente 0 | Resultado partiendo de 46 |
|---|---|---:|
| Land 20 | 1–8, 21, 23, 24, 25 | 4 |
| Land 23 | 1–9, 21, 23, 24, 25 | 4 |
| Land 26 | 11 | 11 |
| Land 35 | 1–8, 21, 23, 24, 25 | 4 |

Esto describe la normalización lógica, no certifica que todas esas combinaciones dibujen o funcionen bien. La selección de Land 93 normaliza a AppLand 46 en los estados entrantes inspeccionados, pero esa ruta sigue dependiendo de poder invocar el código del launcher.

## HOME 20

**Diseño visual pretendido: configuración exacta desconocida.** No se acreditó que la miniatura recomendada anteriormente sea el recurso interno 20.

Para el archivo inequívoco **assets/land_20.ogg**:

- Land para cargar el contenedor: 20, por construcción explícita del nombre en getStrZipLayout.
- AppLand desde el estado actual 46: 4, que carga assets/land_app_04.ogg.
- El contenedor tiene 33 miembros; incluye raw/page_main.xml, raw/page_main_39.xml y raw/page_main_64.xml.
- InitMapPage usa las variantes _39 y _64 para esos customer_id. El actual es 0: corresponde la ruta base page_main, no esas variantes.
- Previews catalogados: theme/20.webp, theme_39/20.webp y theme_64/20.webp.
- Hay nombres de recursos relacionados con apps, BT, música y variantes gráficas Android/iOS; los nombres no acreditan dependencias ejecutables completas.
- Resolución específica y escalado 1024×600: no verificados; los XML e imágenes están cifrados.
- Clasificación: **indeterminado**. No hay prueba de servicio ausente, hardware incompatible o resolución incorrecta; tampoco hay prueba de compatibilidad.
- Visibilidad: no se puede afirmar que esté oculto ni explicar una exclusión concreta sin conocer su presencia en la lista final del selector y los datos de diy.xml.

## HOME 23

**Diseño visual pretendido: configuración exacta desconocida.** Para **assets/land_23.ogg**:

- Land=23; desde AppLand=46 el código termina en AppLand=4, assets/land_app_04.ogg.
- 24 miembros y raw/page_main.xml; no se encontró otro XML de layout dentro de este contenedor.
- Previews: theme/23.webp y theme_27/23.webp; cliente actual 0 usa la variante base disponible, no la específica de 27.
- Recursos nombrados main_app, main_bt, main_music, main_navi, main_radio y main_set. No equivale a un inventario completo de servicios invocados por su layout.
- Resolución, widgets, dependencias y condición concreta de exclusión del selector: sin determinar.
- Clasificación: **indeterminado**, con recursos principales presentes.

## HOME 26

**Diseño visual pretendido: configuración exacta desconocida.** Para **assets/land_26.ogg**:

- Land=26; setFixThemeApp lo asocia con AppLand=11, assets/land_app_11.ogg, incluyendo cuando entra AppLand=46.
- Ocho miembros; raw/page_main.xml y gráficos bk_logo, main_app, main_bt, main_music, main_radio y main_set.
- Preview base theme/26.webp. No se encontró otra variante de preview con ese número en el contenedor inspeccionado.
- No se acreditó una variante de placa/resolución, servicio faltante o mecanismo de habilitación concreto.
- Clasificación: **indeterminado**. La asociación con 11 está trazada; la compatibilidad funcional no.

## HOME 35

**Diseño visual pretendido: configuración exacta desconocida.** Para **assets/land_35.ogg**:

- Land=35; desde AppLand=46 termina en AppLand=4, assets/land_app_04.ogg.
- 18 miembros; raw/page_main.xml y raw/page_main1.xml. La existencia de la segunda página no prueba otra resolución ni se asigna a hardware sin evidencia.
- Preview base theme/35.webp.
- Recursos nombrados BT desconectado, música, navegación, radio, voz, volumen y apagado de pantalla. No se accionó ninguno y no se supone que sean simples botones decorativos.
- Escalado, dependencias del layout y razón de visibilidad: sin determinar.
- Clasificación: **indeterminado**.

## RELACIÓN ENTRE LAS 55 ENTRADAS Y LOS 266 HOME

El APK tiene paquetes Land 1–266 y miniaturas base 5–266: son conjuntos distintos, de 266 y 262 elementos. El selector observado tenía **55 entradas después de filtrar**, no 55 valores Land consecutivos. No se comprobó que cada uno de los otros 211 paquetes esté oculto por la misma razón ni que sea adecuado para esta unidad.

El selector utiliza:

1. LandList / AppLandList cuando contienen restricciones. Están vacías en el archivo actual, lo que elimina esa restricción explícita, no todos los otros filtros.
2. `InitDiy`, que carga assets/diy.ogg → raw/diy.xml, lee atributos Id/List y forma mapDiy. El selector contrasta la lista asociada al ID con VAL_CUSTOMER.
3. Condiciones adicionales para variantes de dispositivo, doble mando, b6125 y dimensiones; no basta cambiar LandList para demostrar compatibilidad.
4. Ordenación y generación de rótulos a partir de la lista resultante.

**raw/diy.xml tiene 2.507 bytes y está cifrado.** No se descifró, no se probaron contraseñas y no se extrajo la lista en memoria de un proceso privilegiado. Su estructura se conoce por el código lector, pero no el contenido completo de las autorizaciones por cliente. Esto impide reconstruir con rigor los 55 nombres internos solo con lo obtenido.

El CSV adjunto enumera las 55 posiciones/rótulos, página, posición dentro de página, captura y familia visual. Solo la entrada Home 32 tiene Land/AppLand acreditados. Las otras 54 correspondencias permanecen explícitamente desconocidas: no son un mapeo completado.

### Tabla de las 55 entradas observadas

La columna “Home visible” es una referencia de evidencia histórica, **no una instrucción para elegir un candidato interno por ese número**. Las familias se describen por miniaturas de las capturas previas, no por una prueba aplicada.

| Home visible | Página/posición | Preview interno | Land | AppLand | Familia visual |
|---|---|---|---|---|---|
| Home 01 | 1/1 | Desconocido | no determinado | no determinado | Baldosas de colores |
| Home 02 | 1/2 | Desconocido | no determinado | no determinado | Cuadricula y panel superior |
| Home 03 | 1/3 | Desconocido | no determinado | no determinado | Reloj analogico y musica |
| Home 04 | 2/1 | Desconocido | no determinado | no determinado | Reloj y franja multimedia |
| Home 05 | 2/2 | Desconocido | no determinado | no determinado | Multimedia violeta |
| Home 06 | 2/3 | Desconocido | no determinado | no determinado | Tarjetas verticales de colores |
| Home 07 | 3/1 | Desconocido | no determinado | no determinado | Reloj azul e iconos |
| Home 08 | 3/2 | Desconocido | no determinado | no determinado | Cuatro baldosas |
| Home 09 | 3/3 | Desconocido | no determinado | no determinado | Panel azul con Android |
| Home 10 | 4/1 | Desconocido | no determinado | no determinado | Panel negro con Android |
| Home 11 | 4/2 | Desconocido | no determinado | no determinado | Vehiculo y cuatro modulos |
| Home 12 | 4/3 | Desconocido | no determinado | no determinado | Azul con disco musical |
| Home 13 | 5/1 | Desconocido | no determinado | no determinado | Tarjetas verticales y velocidad |
| Home 14 | 5/2 | Desconocido | no determinado | no determinado | Instrumentos circulares |
| Home 15 | 5/3 | Desconocido | no determinado | no determinado | Tarjetas de musica y Bluetooth |
| Home 16 | 6/1 | Desconocido | no determinado | no determinado | Azul con dock de iconos |
| Home 17 | 6/2 | Desconocido | no determinado | no determinado | Paneles multimedia y apps |
| Home 18 | 6/3 | Desconocido | no determinado | no determinado | Fondo urbano y dock |
| Home 19 | 7/1 | Desconocido | no determinado | no determinado | Tarjetas con carretera |
| Home 20 | 7/2 | Desconocido | no determinado | no determinado | Paneles claros |
| Home 21 | 7/3 | Desconocido | no determinado | no determinado | Reloj y paneles oscuros |
| Home 22 | 8/1 | Desconocido | no determinado | no determinado | Robot y reloj analogico |
| Home 23 | 8/2 | Desconocido | no determinado | no determinado | Cuatro accesos y barra lateral |
| Home 24 | 8/3 | Desconocido | no determinado | no determinado | Baldosas sobre fondo negro |
| Home 25 | 9/1 | Desconocido | no determinado | no determinado | Cuadricula de accesos |
| Home 26 | 9/2 | Desconocido | no determinado | no determinado | Cuadricula sobre negro |
| Home 27 | 9/3 | Desconocido | no determinado | no determinado | Carretera y widgets |
| Home 28 | 10/1 | Desconocido | no determinado | no determinado | Paneles grises y reloj |
| Home 29 | 10/2 | Desconocido | no determinado | no determinado | Cuatro tarjetas de colores |
| Home 30 | 10/3 | Desconocido | no determinado | no determinado | Reloj analogico y dock |
| Home 31 | 11/1 | Desconocido | no determinado | no determinado | Tarjetas de apps multimedia |
| Home 32 | 11/2 | 93.webp, base | 93 | 46 | Original: musica/FM/reloj/navegacion |
| Home 33 | 11/3 | Desconocido | no determinado | no determinado | Reloj y cuadricula de apps |
| Home 34 | 12/1 | Desconocido | no determinado | no determinado | Tres tarjetas verticales |
| Home 35 | 12/2 | Desconocido | no determinado | no determinado | Musica/reloj sobrios |
| Home 36 | 12/3 | Desconocido | no determinado | no determinado | Curvas violetas y paneles |
| Home 37 | 13/1 | Desconocido | no determinado | no determinado | Vehiculo y accesos orbitales |
| Home 38 | 13/2 | Desconocido | no determinado | no determinado | Vehiculo y velocimetro |
| Home 39 | 13/3 | Desconocido | no determinado | no determinado | Cuadricula con siluetas de vehiculo |
| Home 40 | 14/1 | Desconocido | no determinado | no determinado | Neon azul |
| Home 41 | 14/2 | Desconocido | no determinado | no determinado | Neon magenta |
| Home 42 | 14/3 | Desconocido | no determinado | no determinado | Neon amarillo |
| Home 43 | 15/1 | Desconocido | no determinado | no determinado | Cuatro paneles y dock |
| Home 44 | 15/2 | Desconocido | no determinado | no determinado | Reloj y carretera |
| Home 45 | 15/3 | Desconocido | no determinado | no determinado | Tarjetas de color y barra lateral |
| Home 46 | 16/1 | Desconocido | no determinado | no determinado | Reloj y musica pastel |
| Home 47 | 16/2 | Desconocido | no determinado | no determinado | Nueve baldosas |
| Home 48 | 16/3 | Desconocido | no determinado | no determinado | FM/reloj/musica oscuros |
| Home 49 | 17/1 | Desconocido | no determinado | no determinado | Reloj de hojas y musica |
| Home 50 | 17/2 | Desconocido | no determinado | no determinado | Multimedia de colores y reloj |
| Home 51 | 17/3 | Desconocido | no determinado | no determinado | Tres paneles azules |
| Home 52 | 18/1 | Desconocido | no determinado | no determinado | Cuatro paneles de color |
| Home 53 | 18/2 | Desconocido | no determinado | no determinado | Carretera/vehiculo/reloj |
| Home 54 | 18/3 | Desconocido | no determinado | no determinado | Cuatro tarjetas luminosas |
| Home 55 | 19/1 | Desconocido | no determinado | no determinado | Reloj grande y BT Music |

## MECANISMO DE ACTIVACIÓN

Ruta estática identificada, sin ejecutarla:

1. Page_PopThemeViewPage.GridClick toma el archivo de mListTheme según página y posición, extrae su prefijo numérico y lo asigna al índice de HOME o de Apps según la página de origen.
2. App_Launcher.switchTheme valida los límites y llama setFixThemeApp. No mantiene necesariamente el AppLand anterior.
3. Publica mRunnable_SwitchTheme en el hilo de UI, implementado por **App_Launcher$7.run**.
4. El runnable llama **savePreference antes de reconstruir la pantalla**. Un fallo posterior puede dejar guardada la elección: reabrir la actividad no garantiza deshacerla.
5. Reconstruye nombres de contenedores, comprueba la integración CAN condicional, crea MyUi/MainView, detiene animaciones, libera ActivityView, retira vistas anteriores y navega a la página correspondiente dentro de ActLauncher.
6. Al final actualiza la lista de apps y llama SetGlobalTheme.

### Escrituras encontradas

Archivo principal: `/jancar/config/ivi-launcher.json`, con alternativa /sdcard/config según la inicialización. En esta unidad existe la ruta /jancar y es la referencia sana respaldada.

savePreference escribe o reserializa IndexLogoApp16, IndexLogoApp91, useMPH, childLock, IndexBk, TransFormer, **Land**, Port, **AppLand**, AppPort, MainApp, CarStyle y ThemeNoDefaultBk. Conserva el objeto JSON y escribe mediante FileOutputStream y fsync. No se debe prometer que un cambio de tema modifica exclusivamente dos campos.

SetGlobalTheme escribe **Settings.Global Launcher_ThemeLand y Launcher_ThemePort**. No se encontró una clave AppLand equivalente en ese método. No se ejecutó settings put.

### Recarga y funciones OEM

La ruta analizada reconstruye vistas en el proceso de Jancar; no contiene en ese recorrido una llamada a reboot ni requiere matar o reiniciar su proceso. Eso es una conclusión estática del mecanismo normal, no una prueba de estabilidad de cada tema.

checkUpdateCanbus establece integración adicional para familias 161, 188, 196 y port_10. Los archivos literales 20, 23, 26 y 35 no coinciden con esas ramas específicas. **Esto no acredita ausencia de todas las dependencias del vehículo**, porque Page_Main y el SDK OEM son compartidos y no se pudieron leer sus XML cifrados.

## MÉTODO DE RECUPERACIÓN A LAND=93 / APPLAND=46

**No existe todavía un método validado en esta sesión que restaure ambos valores desde ADB sin depender de que el código/interfaz de Jancar funcione y respetando las restricciones.**

| Supuesto | Lo acreditado | Límite |
|---|---|---|
| Interfaz funcional | El selector permite identificar el original; Land 93 se asocia con AppLand 46 | Depende del launcher; no cumple recuperación independiente |
| Pantalla negra sin caída de proceso | ADB podría abrir la actividad explícita | No prueba reconstrucción sana ni restaura el JSON |
| Crash loop | La configuración se guarda antes de reconstruir vistas | No se acreditó una entrada externa que reescriba 93/46 |
| Selector inaccesible o sin botones | Copia sana disponible en PC | El shell no tiene permiso para escribir el destino |
| Ajustes globales | Se pueden consultar 93 y 6 | No está demostrado que escribir esas claves restaure el archivo o AppLand |

El manifest del launcher declara una actividad; no declara un servicio, provider o receptor estático para importar un par Land/AppLand. Los receptores dinámicos inspeccionados manejan estado Bluetooth, hora, paquetes, HiCar y teclas OEM; no se identificó en ellos un contrato de recuperación temática. No se enviaron intents/broadcasts ni llamadas Binder experimentales.

Abrir ActLauncher por ADB es recuperación de la **actividad**, no del tema. Tampoco se consideran recuperaciones válidas borrar datos, forzar detención, deshabilitar paquetes, cambiar permisos, usar root o reiniciar. No se probaron esos procedimientos.

Escribir la copia pública antigua de /sdcard/config tampoco es válido: contiene otros valores y la ruta principal existente tiene precedencia. No se importó ningún archivo ni se propuso cambiar la configuración de cliente para exponer diseños.

## PRIMER HOME OCULTO SEGURO PARA PROBAR

**Ninguno por ahora.** Hay asociaciones de recursos trazadas, pero no una identidad inequívoca de los cuatro diseños visuales pretendidos, un mapa completo de visibilidad ni recuperación independiente validada. Tampoco se ha demostrado que los recursos internos 20/23/26/35 estén ausentes de las 55 opciones bajo otros rótulos.

El siguiente avance útil es obtener, por una vía documentada y de lectura, los nombres reales de mListTheme o una tabla del proveedor que corresponda a este APK/cliente. En paralelo haría falta un mecanismo OEM documentado de recuperación de solo los parámetros del launcher, accesible sin UI sana. No se sustituye esa evidencia por probar valores aproximados.

## Evidencia entregada y verificación

Carpeta `JANCAR_HOME_MAPPING_EVIDENCE/`:

- MAPEO_55_ENTRADAS.csv: 55 filas, con incógnitas explícitas y referencias a capturas ya existentes.
- RECURSOS_INTERNOS_20_23_26_35.json: miembros catalogados, variantes, entradas conservables de AppLand y trazas de evaluación local.
- BYTECODE_RELEVANTE.json: métodos, instrucciones y offsets usados para las conclusiones.
- RESOURCES_ARSC.json: tipos, claves y layouts ordinarios inspeccionados.
- ESTADO_SOLO_LECTURA.json: identidad, valores, permisos y hashes consultados, sin direcciones personales de red.

El estado permanece Land=93 / AppLand=46. Los tres hashes principales siguen coincidiendo con el respaldo anterior. **No se aplicó ningún HOME ni se modificó la configuración del dispositivo.**
