> Informe histórico saneado. Su estado corresponde a su fecha; consultar ESTADO_ACTUAL.md para la situación vigente. Algunos enlaces a binarios/evidencias originales son referencias al archivo local privado y no se distribuyen.

# DRIVE HOME V2.0 — REFERENCIAS VISUALES APROBADAS

Los 6 PNG son bocetos conceptuales, NO capturas de una APK real ni interfaces implementadas.
Cada imagen es una lámina de referencia. En D/E/F se muestran DOS pantallas apiladas: HOME arriba y cajón de apps abajo; NO se deben mostrar apiladas dentro de la pantalla física de 1024x600.

## Identificación exacta de los archivos

- `A_CarPlay_Referencia.png` — imagen 1639x960; SHA256 `877bd8c7cbf92eb27c4179db7c3b6020c4646307cc2aed2b75473a9dddb6f7f8`
- `B_Dashboard_Referencia.png` — imagen 1639x960; SHA256 `399e15a0b4cc84b4d30cb3be34331f3bbd43d260830c21a1eea3063588056a9e`
- `C_Paginado_Referencia.png` — imagen 1639x960; SHA256 `414e38632f83e6763dbda7b686de188c2b5b1c7c44ef9e7d8170fc44e509486f`
- `D_Voleex_C30_Premium.png` — imagen 1619x971; SHA256 `159303b00a8e5403fe5b8d928e32cfad37285f7024e9b33bbfb2a7cb75f66390`
- `E_Voleex_C30_Digital.png` — imagen 1619x971; SHA256 `fc9d042e49f7785e30be5b0893831bd1c6eea28d709c598094cf2e7db74adec1`
- `F_Voleex_C30_Night.png` — imagen 1619x971; SHA256 `92f92ddad36485c652b15ab2eeb6f6317f72cc1c9244497235d26e05757650a3`

## Contrato de diseño
- Implementar seis temas A-F EN UNA SOLA aplicación Drive Home, con selector interno; conservar cada composición visual propia, no mezclar los estilos.
- A/B/C representan las tres primeras ideas; D/E/F son revisiones aprobadas CON Voleex C30 como fondo. No sustituirlas por imágenes genéricas de otro automóvil.
- En pantalla 1024×600 renderizar cada HOME y cada cajón por separado. Producir 12 capturas reales (6 HOME + 6 Apps) para comparación visual con sus bocetos.
- Reproducir composición, jerarquía, espaciado, paleta, tamaño de botones e iconografía; adaptar legibilidad y rendimiento a 1024×600/2 GB RAM.
- Nunca mostrar datos DEMO como velocidad 70, ruta Av. del Libertador, tiempo 2025, canción inventada, temperatura o límites de velocidad ficticios. Usar datos reales o estado “No disponible”.
- Cajón de apps: iconos reales obtenidos mediante PackageManager, páginas horizontales con indicador, búsqueda; no prometer apps no instaladas.
- Conservación OEM: FM, Música OEM, Bluetooth OEM, ajustes, navegación y otras apps vía paquetes/activities EXPORTADAS verificadas. Sin alterar Jancar, MCU, CANBUS, cámara, DSP, firmware ni HOME predeterminado.
- No hay que integrar los dibujos dentro del APK Jancar ni sobreescribir su configuración.
- No integrar las láminas completas como capturas estáticas del HOME: la interfaz debe ser funcional, con imágenes de fondo/recursos recortados y componentes UI separados.
- Probar cambio entre estilos evitando apertura accidental de FM; conservar retorno a Jancar desde menú de administración.
- Usar fuentes del proyecto real v1.1 y firma existente; NO instalar ni modificar la radio hasta aprobación de un APK compatible y reversión.

## Nota
Para una reproducción pixel-perfect se necesitan recursos de fondo por separado; los bocetos aplanados son referencias visuales. Si falta algún fondo original, informarlo sin improvisar un modelo de coche distinto.
