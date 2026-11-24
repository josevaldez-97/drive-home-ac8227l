> Informe histórico saneado. Su estado corresponde a su fecha; consultar ESTADO_ACTUAL.md para la situación vigente. Algunos enlaces a binarios/evidencias originales son referencias al archivo local privado y no se distribuyen.

# Comparación visual con los seis bocetos aprobados

## Referencias originales

ZIP de origen DriveHome_V2_Bocetos_A_F_Voleex_C30.zip, SHA256 e5ba6c3465621eabe257f0560a30bad7587a2297bf0b4bfc4182e575f81f0d50. Se comprobaron los seis hashes definidos en LEEME_REFERENCIAS.md y se conservaron los PNG originales sin modificarlos. A/B son HOME completos; C incluye HOME/cajón y D/E/F dos pantallas apiladas. Cada HOME y cajón se implementa como una pantalla separada de 1024×600.

## Composición conservada y diferencias

| Estilo | Identidad conservada | Diferencias y recursos pendientes |
|---|---|---|
| A CarPlay | Barra lateral, reloj grande a la izquierda, módulo multimedia superior derecho y seis tarjetas en 3×2. Arte de cada tarjeta tomado de A. | Fondo completo no recuperable bajo tarjetas; banda de paisaje y base oscura adaptadas. El cajón A no está dibujado en la referencia: propuesta coherente con barra lateral y tarjetas grandes, sujeta a aprobación. |
| B Dashboard | Reloj/fecha a la izquierda, esfera GPS central, navegación y música a la derecha, seis accesos de color en fila inferior. Iconos propios de B, incluido teléfono BT verde. | Esfera nativa con — hasta lectura válida, sin cero ficticio. Sin clima ni ruta inventados. Cajón B no documentado en el boceto: propuesta paginada sin barra lateral, sujeta a aprobación. |
| C Paginado | Reloj en panel superior izquierdo, multimedia a la derecha, seis accesos en una fila y cajón denso de diez columnas por dos filas, sin barra lateral. Arte propio de C. | Se adaptaron alturas a 600 píxeles; punto del HOME abre Apps en vez de inventar cinco pantallas HOME inexistentes. Apps mantiene búsqueda, nombres y páginas reales. |
| D C30 Premium | Barra lateral, reloj izquierda, C30 frontal de D en zona central, multimedia derecha, seis accesos inferiores. Cajón con barra lateral y panel redondeado. | Vehículo recortado del propio D; falta la foto panorámica limpia. Se conserva solo área visible, con borde de recorte reconocible. Cajón usa ocho columnas por dos filas por legibilidad, en vez de distribución irregular 8/10. |
| E C30 Digital | Panel de reloj izquierda, dial GPS central, vehículo trasero del propio E, multimedia derecha y fila inferior; cajón lateral, búsqueda y cuatro filtros. | Se retiraron 70 km/h, señal 80, ciudad, clima y ruta ficticios. Vehículo solo una vez. Cajón usa ocho columnas uniformes, no 8/10. Clasificación Multimedia/Navegación por nombre/paquete, Sistema por FLAG_SYSTEM; se conserva Todas. |
| F C30 Night | Barra lateral, reloj grande, C30 trasero del propio F, módulo multimedia, seis tarjetas; cajón sin barra lateral, panel redondeado, flechas laterales y puntos. | Foto limpia de fondo ausente: recorte visible y base nocturna, sin recrear zonas ocultas. Cajón de ocho columnas uniformes, no 8/10. |

No se mezclan los iconos HOME entre temas: cada tarjeta usa su propio recorte A–F, con etiqueta nativa separada y clic real. La barra lateral se dibuja con vectores Android. No se usa ninguna lámina completa como fondo con zonas invisibles encima. RECURSOS_RECORTADOS.json documenta archivo y coordenadas de cada fragmento. Las fotografías de vehículo son fragmentos de las referencias aprobadas; no se sustituyeron por fotos de otro modelo.

## Diferencias funcionales deliberadas

- Música: miniatura decorativa de la referencia y estado «Metadatos no disponibles»; botón real «Abrir reproductor OEM». No canción, estación, tiempo de reproducción, ecualizador animado ni controles de transporte sin integración pública verificada.
- Navegación: «Sin ruta vinculada» y botón para app configurada. Las imágenes de carretera de las tarjetas son arte decorativo; no representan una ruta ni mapa en vivo.
- GPS: dial y estado real del lector. «GPS detenido» mientras no se active; «Sin señal GPS», «Lectura antigua» o precisión inválida si corresponde. Nunca se copia el número del boceto.
- Sin temperatura, clima, límite de velocidad, kilometraje, iconos de conexión BT/Wi-Fi/batería o estado del vehículo inventados. El header muestra únicamente nombre del estilo, reloj real, Inicio y acceso al menú.
- Las fuentes y proporciones se adaptan a la resolución. No se afirma coincidencia píxel a píxel. Los controles nativos se miden dentro del área útil; en hardware la barra OEM superior reduce esa área y todavía debe verificarse.

## Recursos necesarios para fidelidad completa

Fondos panorámicos A–F sin widgets/rotulación, imágenes C30 completas en capas y, si se desea réplica exacta, fuentes, vectores y cajones A/B aprobados. Los recortes no permiten reconstruir píxeles que el widget tapaba. No se generaron imágenes para inventarlos. La entrega conserva el recurso aprobado y documenta la limitación; no se declara diseño final aprobado.

Las doce capturas fueron revisadas visualmente. Se corrigieron el vehículo duplicado en E, truncamiento de etiquetas laterales y reutilización de arte ajeno entre temas. Cualquier diferencia restante debe ser aceptada por el usuario antes de instalar.

El nuevo menú implementa las opciones solicitadas para v2.0. Las asociaciones de destino guardadas por v1.1 se conservan, pero su editor textual de paquetes/actividades no se migró a esta interfaz; cambiar esas asociaciones desde el nuevo menú es una función pendiente, sin efecto sobre el destino ya guardado.
