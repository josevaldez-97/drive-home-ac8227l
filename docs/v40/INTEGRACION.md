> Informe anterior, código18 conservado. El [cierre código19](CIERRE_Y_RECONCILIACION.md) tiene una suite completa posterior a todas las correcciones.

# Integración Android del Design Kit 0.5 — prueba local

Rama: `experimental/drivehome-v40-designkit-integration`.
Base conservada: checkpoint `c5e98c9` de v3.7 modular, rama anterior intacta.
Versión local: **4.0.0-experimental-local (18)**. Los códigos conocidos anteriores
son 16 instalado según usuario y 17 modular local. No se adjudica continuidad
de datos con la v3.6 reconciliada cuyo bundle sigue pendiente.

**NO APTA PARA ACTUALIZAR LA AUTORRADIO.** La firma y el paquete coincidentes
no demuestran conservación de las funciones y datos de la base instalada.
No se instala, consulta ni modifica el equipo durante esta integración.

## Implementado

- Android nativo, API27, 14 índices A–N conservados y una sola HOME activa.
- Editor por carátula: catálogo MAIN/LAUNCHER real, iconos PackageManager,
  componentes estables, búsqueda, añadir, reemplazar, subir/bajar y quitar sin
  desinstalar. Hasta 24 accesos, desplazables; Apps y Ajustes siguen disponibles.
  Edición en borrador con Aplicar/Cancelar; claves anteriores conservadas.
- A–F conservan su composición y accesos antiguos hasta editar la lista. La
  barra lateral deja de repetir Radio/Música/BT/Navegación. Se elimina el reloj
  adicional de cabecera en HOME. G conserva favoritos y edición histórica;
  al aplicar la lista nueva usa accesos independientes.
- H: cuadrícula de cuatro aplicaciones y navegación propia, multimedia lateral.
  L: velocímetro central, cuatro tarjetas y multimedia compacta con controles.
  I/J/K/M/N reutilizan instrumentos y multimedia de la misma arquitectura.
- Widgets: selección, orden y ocultación por carátula, sin inventar sensores.
  A–G tienen una fila desplazable opcional; H2/I5/J6/K3/L4/M1 posiciones y N
  carrusel de hasta diez. L reserva su velocímetro central. Relojes y multimedia
  estructurales no son widgets Android externos intercambiables.
- Personalización separada de ajustes funcionales, galería nativa A–N,
  fondos originales/importados existentes, recorte o imagen completa,
  oscurecimiento por diseño, acento/opacidad y restauración con deshacer.
- Motor GPS y SQLite únicos compartidos por HOME y servicio opcional en primer
  plano. Notificación y acción Detener; permiso solicitado desde UI. No arranque
  al encender ni reinicio automático del servicio; no se rellenan recorridos
  perdidos. Coordenadas transitorias, nunca persistidas ni publicadas.
- Distancias históricas por día, semana desde lunes, mes y año. Se conservan
  viaje, odómetro GPS/manual, correcciones, combustible lleno/parcial, autonomía
  estimada, gastos por moneda, mantenimiento, perfil y respaldos de v3.7.
- Multimedia universal por sesiones Android autorizadas y apps originales:
  selección automática inequívoca, metadatos/capacidades reales y controles
  gráficos. Sin nueva implementación Binder real ni privilegios de plataforma.
- N Video Center: dos disposiciones nativas, selector de aplicación instalada,
  confirmación de estacionamiento y rechazo con velocidad GPS válida >3 km/h;
  reproducción externa y retorno por HOME/Atrás. Audio usa el coordinador común.

## Límites y comprobación física pendiente

- Reconciliar el bundle auténtico v3.6 y probar sus 167 casos/formatos de datos
  antes de preparar una actualización para el equipo instalado. No se reconstruyó
  esa base ni se reemplazó por la cantidad mayor de pruebas locales.
- Permisos, sesiones USB/BT/FM/YouTube y notificación/GPS en reposo dependen
  del Android real. No hay lectura FM privada ni video protegido incrustado;
  se abre la aplicación pública cuando no existe una integración compatible.
- El editor ordena posiciones compatibles; no ofrece arrastre libre, AppWidgets
  externos ni todas las variaciones visuales del HTML. Se conservan los fondos
  privados reales; no se sustituye el C30 original por el conceptual del kit.
- Los respaldos de imágenes personales siguen requiriendo trasladar sus archivos
  privados aparte. Importar nunca inicia GPS en segundo plano ni habilita permisos.
- Referencia externa separada: `web-gdl/Laucher_8227L_JCAC10003`, commit
  `e88da5330fdcb9c831ff6e53c35cba0e9c953698`, LICENSE Unlicense; sin copiar
  claves, APK propietarios ni código Jancar a producción.
- Memoria, latencia y capturas de JVM no certifican PSS ni rendimiento ARMv7
  físico. La app no contiene bibliotecas nativas que excluyan ARMv7.

Firma histórica, paquete, preferencias y SQLite existentes preservados. Sin
root, ADB, instalación, firmware, MCU, CANBUS, ACC, cámara ni cambios de main.
Los resultados finales y el SHA del APK se registran en `VERIFICACION.json`.
