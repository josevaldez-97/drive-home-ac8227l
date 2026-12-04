# Continuación visual v0.2

Se reutilizaron los inventarios y las 13 consultas visuales previas. No se repitieron las 47 consultas iniciales ni se descifraron contenedores.

La revisión enfocada de `Markup.ReadXML` y `ParseItem`, mediante JADX y DEX, permite precisar el tramo que faltaba: ReadXML guarda la cadena, inicializa longitud/estado, llama ParseItem y selecciona el primer nodo. ParseItem busca delimitadores, omite comentarios, crea nodos con padre/hijo/siguiente, almacena atributos en un mapa y recorre elementos anidados. Es un parser específico de texto; no acredita un instalador, editor o importador público de temas.

Se reutilizó el análisis de MyUi/ParseXml/JPage/ResponseClick. El código revisado de App_Launcher selecciona nombres Land/AppLand o Port/AppPort por orientación y configuración. Las cuatro variantes conocidas se escogen por cliente o condición nocturna. No recibe de ahí un nombre arbitrario de archivo elegido por el usuario. No se modificó configuración alguna.

La capacidad de fallback de getZipFile hacia `/sdcard/CoreRes` sigue siendo una observación interna. Los assets incluidos tienen precedencia y el cargador original valida contenedores mediante su dependencia nativa. No se ha acreditado suficientemente un mecanismo soportado para importar una carátula completa propia. La búsqueda fue enfocada en los métodos y fuentes citados; no demuestra inexistencia absoluta de mecanismos en otras versiones o herramientas del fabricante.

No se genera un ZIP OEM supuesto compatible ni se extraen claves. El único candidato externo acreditado por la ruta de código anterior es un fondo estándar de Android, pendiente de accesibilidad física. Se conserva el PNG propio preparado en v0.1.

Se mejora nuestro motor independiente: límite efectivo de 65.536 bytes UTF-8 y sumas de coordenadas realizadas sin desbordamiento int. Se mantienen carátulas empaquetadas de vocabulario cerrado, sin scripts ni archivos externos.

La continuación añade además el contraste DEX del despachador IMediaInfoCallback para verificar su orden de campos. [Índice saneado con identificadores y hashes](V02_EVIDENCE.json); registros completos privados. No se publica código descompilado ni recursos del fabricante.
