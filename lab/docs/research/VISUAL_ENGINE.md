# Investigacion visual Jancar - 2026-12-04

Continuacion sobre los cinco APK originales verificados. Reutiliza inventarios, sin repetir extraccion ni las 47 consultas previas. [Base tecnica y matriz de permisos](../../../docs/research/jancar/CRAFT_ANYTHING_2026-12-04.md).

Craft Anything0.6.1 Windows y JADX1.5.7. [13 consultas DEX nuevas](VISUAL_ENGINE_EVIDENCE.csv), con metodo, instrucciones, cobertura y hash privado. MCP core_session_show respondio en esta sesion: craft-anything0.6.1, windows-x 86_64, deep, sin target abierto. Esa sesion vacia no representa el archivo privado de consultas CLI. Instalacion, procedencia y respaldo MCP en informe previo. Sin Claude Code ni envio de originales a servicios externos.

## Catalogo

399 paquetes base: Land 266, AppLand 113, Port 14, AppPort6. Cuatro variantes Land (161_night,17_52,188_night,31_16) suman 403 contenedores de diseno; con 14 auxiliares hay 417 ZIP. La extension .ogg no implica audio. Miembros cifrados: sin descifrado ni extraccion de claves.

[JSON](ORIGINAL_DESIGN_CATALOGUE.json) y [CSV](ORIGINAL_DESIGN_CATALOGUE.csv) distinguen archivos candidatos de imagenes confirmadas. Dimensiones, nombre comercial y acciones por diseno desconocidos quedan nulos. No se inventan 403 previsualizaciones. Galeria y capturas historicas permanecen privadas. Land93 tiene pantalla historica 1024x600, no demuestra dimensiones de todos los disenos. Home32 observado correspondia a Land93; ordinal de selector e ID Land son distintos.

Land/AppLand son familias horizontales de pagina principal/cajon; Port/AppPort sus familias verticales, no protocolos multimedia.

## Motor y acciones

App_Launcher crea MyUi. InterfaceUi.InitMapPage/Act_Launcher.InitMapPage registra paginas. getRaw intenta res/raw y despues Zip4jUtilFunc.getRawFromZip. ParseXml usa Markup.ReadXML y getItem; interpreta XML declarativo en ejecucion, con id,pos,rect,icon,drawable,drawableExtra,text,color,colorBK,para,gravity,padding,longclick,keepRatio,weight. No es el XML Android binario habitual.

loadPage crea JPage/JButton/JText/JGridView nativos. JPage.addChildView asigna etiqueta MyUiItem y listener; JPage$1.onClick delega IPageNotify.ResponseClick (000a). Manejador global Page_Main:86/87/88 anterior/playPause/siguiente musical;102/103 radio anterior/siguiente. Son enlaces globales ya conocidos, no prueba de todos los XML cifrados. MediaBox - MediaManager - IMedia - MediaService/controlador: vease base, sin presentarlo como hallazgo nuevo.

getZipFile prueba primero asset incluido; luego ruta explicita o /sdcard/CoreRes si falta ruta. Es capacidad interna de carga, no prueba de importador de temas documentado. No se escribio en esas rutas.

[libZipUtil.so](ZIPUTIL_NATIVE_METADATA.json): ELF 32 ARM little endian, JNI_OnLoad, dependencias libandroid/libz/liblog/libstdc++/libm/libc/libdl. Lectura solo de metadatos; sin ejecucion ni portado criptografico. Una biblioteca ARM no se considera ejecutable en Windows.

## Metodo incompleto resuelto

JADX deja chooseWallPaper como Method not decompiled. Craft resuelve 185 instrucciones: vertical abre android.intent.action.SET_WALLPAPER; horizontal usa theme_wallpaper.ogg/popup 19 con guardas de tema/cliente/visibilidad.

Page_PopWallpaper.ResponseClick: ID 403 cierra popup y abre chooser estandar SET_WALLPAPER (const 0065,createChooser 006e,startActivity 0076). ID 404 aplica fondo incluido con WallpaperManager.setBitmap en trabajador y actualiza preferencia. isCanMainSetWallpaper toma true por defecto para Land93; port_14 acaba false. Evidencia estatica, no confirmacion fisica de accesibilidad en esta instalacion.

El PNG propio 1024x600 entregado es candidato para selector estandar de fondos. No es un tema OEM importable verificado. No se probo un importador/SDK de temas completos: el laboratorio usa JSON propio.

## Dependencias y pendientes

Se identificaron paquetes de 53 APK candidatos locales, incluyendo respaldos/Descargas. No aparecieron com.jancar.btservice ni com.jancar.audiosettings. Un badging tenia icono invalido pero paquete identificable. No cubre la otra PC ni se descargaron APK de otros firmwares.

Sesion fisica posterior: exportacion/permisos efectivos de AudioSettings, sesiones musica/A2DP, estados y unidades por fuente, radio/volumen/silencio, accesibilidad del chooser. No bloquean el analisis. Matrices OEM en informe previo; no se presupone permiso de firma ni se evade.
