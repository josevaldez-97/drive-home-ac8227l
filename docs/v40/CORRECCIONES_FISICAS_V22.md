# Correcciones físicas y actualización v4.0 — código22

Rama: `experimental/drivehome-v40-physical-polish`, desde `292c7e4`.
El usuario informa que ejecutó v4.0 físicamente el4/12/2026. No se presupone
que v3.6 siga instalada. No se instaló ni consultó la radio mediante ADB en esta etapa.

## Correcciones

- A–F: una sola ImageView por aplicación. El icono de Android reemplaza al
  alternativo dentro de esa vista, sin añadir una imagen encima. Etiqueta y
  descripción corresponden al componente seleccionado. Los recursos artísticos
  históricos se conservan como alternativa; no se borran ni se modifican.
- Auditoría A–N: accesos originales/personalizados, cajón, favoritos, editor y
  selector usan el repositorio común de iconos. Se conserva FIT_CENTER y se
  comprueban tamaño, límites, icono único y desplazamiento sin recortes persistentes.
- Se retiran accesos repetidos de cabecera/lateral y el indicador de páginas deC
  que duplicaba la apertura del cajón. El cajón y Ajustes siguen disponibles incluso
  cuando se vacía la lista de aplicaciones de cualquier carátula.
- H: tarjetas compactas y páginas que se reorganizan con la cantidad de apps;
  navegación propia separada de YouTube y de otros componentes personalizados.
- I/K/L/M/N: valores separados de sus títulos y ajustables; desconocidos como
  «—». K usa el reproductor compacto para evitar el recorte del título. I/M
  redistribuyen el espacio sin widgets; N amplía multimedia al ocultar todos sus
  instrumentos. L no duplica el velocímetro fijo aunque una preferencia antigua
  contenga speed; se conserva el JSON original hasta una edición explícita.
- Los valores iniciales y límites del selector de widgets coinciden con lo
  visible por carátula. Aplicar vacío y Cancelar se prueban desde la UI real.
- F/M: presentación nocturna más oscura, acento ámbar y fondos C30 originales.
  Un solo reloj nativo visible. El HOME no muestra «Sin lectura de CANBUS» ni
  detalles de permisos multimedia; diagnóstico y estados accesibles se conservan.
  Los indicadores de conectividad siguen mostrando sus estados conocidos.
- Paneles nativos propios, botones, campos y listas usan colores azul oscuro,
  contraste claro, superficies redondeadas y estados deshabilitados diferenciados.
  No se cambia el tema de permisos o selectores de documentos del sistema.
- IMedia real de código21 se conserva íntegro: transporte, coordinador, contrato,
  permisos, consentimiento, controles, metadatos, alternativa Android y volumen.
  Solo se modifica su presentación. Su funcionamiento físico sigue sin confirmarse.

## Dos comprobaciones diferentes

**Compatibilidad de las bases v4.0 disponibles:** se volvieron a verificar los
APK locales18,19,20 y21: paquete com.ac8227l.drivehome y certificado histórico
coincidentes. Se consultaron las ramas remotas: el mayor código de este paquete
era21, por lo que22 estaba disponible. Los archivos de persistencia revisados
PersonalizationBackup, FavoriteStore, WallpaperStore y VehicleRepository son
idénticos entre las fuentes conocidas18–21. SQLite mantiene esquema1. No se
cambian nombres de preferencias, formatos JSON, identificadores A–N, asociaciones,
favoritos/grupos ni rutas de imágenes personales. ConfigStore cambia únicamente
valores iniciales visuales, sin reescribir preferencias guardadas.

Las pruebas reabren datos de combustible/mantenimiento/odómetro, personalización,
widgets, orden de favoritos y fondo privado. Esto comprueba la lectura de esos
formatos y la recreación local, no una actualización física ya realizada.

**Identidad de la instalación real:** falta la primera línea de Diagnóstico de
la radio y su procedencia exacta. Los registros disponibles no acreditan qué
APK concreto está instalado ahora. Se solicitó esa comprobación manual durante
el trabajo. Por ello se mantiene **NO-ACTUALIZAR**, por instalación actual no
identificada; no se atribuye el bloqueo simplemente a la ausencia de v3.6.

**Recuperación histórica v3.6:** sigue pendiente y separada. No se declara
reconciliación de sus funcionalidades ni migración desde formatos no examinados.
Si la instalación real corresponde a uno de los APK v4.0 verificados, su paso a22
puede evaluarse con esta evidencia sin reconstruir v3.6 ni confundir ambos trabajos.

## Comprobación e instalación segura

1. En la radio estacionada, abrir Ajustes → Diagnóstico/Integración con Jancar.
   Copiar primera línea de versión/código e indicar qué APK se instaló. No hace
   falta instalar código22 para obtener ese dato.
2. Contrastar paquete, certificado y código con la base verificada. Si no coincide
   o el código instalado supera22, detenerse: no forzar downgrade ni desinstalar.
3. Antes de una actualización aprobada, exportar vehículo y personalización,
   conservar imágenes personales aparte y el APK actual. Las copias no deben
   publicarse. Confirmar acceso al launcher original desde ajustes Android.
4. Usar únicamente el instalador normal como actualización conservando datos.
   Cancelar si propone desinstalar o informa incompatibilidad de firma/versión.
   No borrar almacenamiento ni cambiar HOME automáticamente.
5. Verificar A–N, favoritos, fondos, accesos, widgets, viajes, combustible y
   servicios. IMedia mantiene activación manual en Ajustes → Multimedia;
   comprobar USB/A2DP/FM, retorno, metadatos y YouTube compatible, sin inventar datos.
6. Para recuperación, volver al launcher original mediante ajustes Android sin
   borrar datos de Drive Home. Un APK anterior de menor código puede ser rechazado
   por Android: conservarlo no autoriza forzar su instalación ni desinstalar.

La evidencia definitiva y el hash del APK constan en `physical-polish/VERIFICACION.json`.
Las capturas se generan de vistas nativas a1024×600 en Robolectric API27, con
aplicaciones/datos de prueba marcados. Se revisan visualmente y no se presentan
como capturas de la autoradio real. Las miniaturas del Design Kit0.5 se conservan
como referencias de diseño; no son lecturas actuales de sensores.

Validacion final: fuente 2c87a5f3b9044381ae05ce065c892a758f922d01; 245 pruebas en 28 suites, 0 fallos, 0 errores, 0 omitidas. Lint: 0 errores, 106 advertencias pendientes (no se ocultan). 71 recursos originales comprobados; 35 capturas revisadas. APK SHA-256: fecf929d8f821a43138a7b3adc4a6cc2712e9111438244979b781df279a06e27. Certificado historico verificado con apksigner para API27.

Lint revisado: 52 UnusedResources (incluye recursos conservados), 37 SetTextI18n, 9 ViewConstructor, 6 ApplySharedPref, 1 DiscouragedApi y 1 ExifInterface. No se eliminan recursos originales ni se alteran contratos de persistencia para silenciar avisos. Los commit sincronos y la API EXIF existente siguen como deuda revisada; esta entrega no afirma cero advertencias ni medicion fisica de rendimiento. El acceso dinamico resuelve las caratulas originales. No hay nuevos permisos ni componentes en Manifest; solo cambia el tema propio.
