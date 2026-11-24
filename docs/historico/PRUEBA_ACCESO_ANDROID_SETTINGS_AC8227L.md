> Informe histórico saneado. Su estado corresponde a su fecha; consultar ESTADO_ACTUAL.md para la situación vigente. Algunos enlaces a binarios/evidencias originales son referencias al archivo local privado y no se distribuyen.

# Prueba de acceso a Android Settings — AC8227L

Fecha: 22 de octubre de 2026, America/Asuncion.

Estado final: apertura única y retorno a Jancar comprobados. **Acceso directo no creado:** no se encontró una opción nativa segura para agregarlo. Se volvió al escritorio original sin cambios persistentes solicitados.

## 1. Estado previo

- ADB Wi-Fi conectado al identificador previamente autorizado de esta autoradio, con estado `device`.
- Producto `full_8227L_demo`, modelo `8227L_demo`; hardware consultado `ac8227l`.
- Todas las consultas al equipo utilizaron su identificador específico. No se exploraron otros dispositivos ni se utilizó información de XQ4.
- HOME resuelto: `com.android.launcher3/com.jancar.launcher.act.ActLauncher`.
- Actividad reanudada antes de la prueba: el mismo componente Jancar, tarea t1.
- Se registraron en la PC el inventario de paquetes, la consulta de paquetes deshabilitados (sin entradas), metadatos del launcher y los campos técnicos disponibles del fondo. Estos registros no son una copia restaurable de la disposición del escritorio.
- Después de la apertura y del retorno confirmado por la persona usuaria, se obtuvo una captura local del escritorio antes de investigar el catálogo. Se comparó con otra captura tras finalizar esa investigación. No se accedió a bases de datos privadas o protegidas del launcher.

## 2. Actividad identificada

`com.android.settings/.Settings`, clase completa `com.android.settings.Settings`.

Package Manager devolvió `enabled=true exported=true`, `targetActivity=null`, y la ruta activa `/system/priv-app/MtkSettings/MtkSettings.apk`. El intent consultado fue `android.settings.SETTINGS`. Esto confirma disponibilidad y exportación efectivas, con mayor certeza que la inferencia del manifiesto del informe anterior.

La consulta no inicia la actividad ni demuestra que la pantalla se muestre correctamente. No se introdujo el código 5678 ni se abrió ninguna actividad de fábrica.

## 3. Resultado de apertura

La persona usuaria confirmó que el vehículo está estacionado y que puede observar la pantalla. Se ejecutó una sola vez:

```text
adb -s <identificador exclusivo de la autoradio> shell am start -W -a android.settings.SETTINGS -n com.android.settings/.Settings
```

La llamada con espera no devolvió todavía su resultado al momento de la comprobación independiente. No se repitió la apertura. Una consulta separada mostró:

```text
mResumedActivity: com.android.settings/.Settings t6334
mCurrentFocus: com.android.settings/com.android.settings.Settings
mFocusedApp: com.android.settings/.Settings t6334
```

La persona usuaria confirmó: **“Ajustes generales de Android, sin contraseña”**. La apertura funciona en esta prueba, respaldada por estado de actividad, foco de ventana y confirmación visual; no por un código de salida.

## 4. Retorno a Jancar

La persona usuaria presionó Inicio y confirmó: **“Sí, volvió Jancar con iconos y fondo originales”**. La consulta posterior mostró ActLauncher reanudada en la tarea t1. La resolución HOME siguió apuntando al mismo componente original. El retorno normal queda comprobado.

Al finalizar la investigación del catálogo se tocó únicamente el icono nativo Inicio de la esquina superior izquierda. Se volvió a comprobar ActLauncher reanudada y el mismo HOME. Las capturas anterior y posterior muestran iguales fondo, distribución, iconos y widgets; el reloj avanzó normalmente. El inventario final de paquetes coincide con el previo y no hay paquetes deshabilitados. Los campos técnicos del fondo consultados antes y después de la prueba inicial también coincidieron.

## 5. Acceso directo

**No creado.** La persona usuaria indicó que no había una zona vacía segura para mantener pulsada; no se insistió ni se presionaron widgets.

Procedimiento realizado posteriormente:

1. Captura de pantalla mediante `adb exec-out screencap -p`, guardada directamente en la PC, sin crear un archivo en la radio.
2. Identificación visual del botón Aplicaciones en la esquina inferior izquierda.
3. Toque en ese botón mediante `input tap 75 535`.
4. Lectura de las tres páginas del catálogo: dos deslizamientos horizontales por la franja inferior con `input swipe 850 548 180 548 450`, sin abrir sus aplicaciones.
5. Comprobación visual: no se muestra Android System/Android Settings ni un botón visible de agregar actividad o acceso directo. “Configuraciones” y “Ajustes” sí aparecen, pero no se abrieron ni se confundieron con la entrada Android Settings confirmada por ADB.
6. Retorno por el icono Inicio con `input tap 43 33` y comprobación de Jancar.

Esto coincide con el indicio estático previo: Settings aparece en FILTER_PACKNAMES1 del launcher. No se demuestra que sea imposible personalizar cualquier skin Jancar; se concluye únicamente que **no se encontró un mecanismo nativo accesible y seguro en la interfaz examinada**. No se arrastraron iconos, enviaron broadcasts de instalación de accesos ni alteraron filtros o archivos protegidos. Tampoco se instaló una herramienta auxiliar.

## 6. Reversión

No hay un acceso creado que eliminar ni una modificación persistente aplicada que revertir. La interfaz ya quedó en Jancar. No es necesario desinstalar, borrar datos, restablecer preferencias ni cambiar HOME.

No se proporciona un gesto inventado para borrar un icono: como no se creó y el mecanismo nativo no apareció, no fue posible validar un procedimiento de eliminación individual. Una futura solución debe documentar su reversión antes de aplicarse. No elegir “Desinstalar” sobre Settings ni borrar datos de Jancar.

## 7. Incidencias y seguridad

Estacionamiento y observación confirmados. No se obtuvo un resultado útil de la espera de `am start -W`; la apertura se comprobó por separado, sin repetirla. La ausencia de una zona vacía segura se resolvió inspeccionando solo el catálogo. La limitación final fue la ausencia de un acceso Android Settings visible y de una opción nativa clara para agregarlo.

No hubo cambios de launcher, instalaciones, desinstalaciones, detenciones de servicios, root, reinicios ni cambios de configuración. No se ejecutaron operaciones sobre MCU, CANBUS, cámara, Bluetooth, FM, GPS, audio, amplificador o volante. Abrir Ajustes y navegar por el catálogo cambia el estado visible y puede generar registros internos normales de Android; no implica modificar parámetros del vehículo. No se declara que las funciones del coche se hayan probado: permanecieron fuera de la intervención.

## 8. Próximo paso

Conservar Jancar y el estado actual. La apertura pública de Android Settings queda acreditada como método puntual desde la PC, sin escribir 5678, pero **no se logró un acceso autónomo desde el escritorio**.

Para una próxima mejora, priorizar documentación específica de esta versión/skin sobre favoritos o accesos personalizables. Si no existe una vía nativa, una herramienta auxiliar o un launcher alternativo requeriría una autorización separada para instalación y un plan de reversión; no se propone modificar APK, bases privadas, filtros protegidos o predeterminados para forzar este resultado. No se solicita esa autorización como parte de esta prueba.
