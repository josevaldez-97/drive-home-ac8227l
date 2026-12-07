Checkpoint code24 — 07/12/2026: componentes multimedia persistentes, glifos reutilizados y componentes visuales nativos compartidos. Fuente 085c38cc9903d33dca490bb938a46e973cdf91d5, rama experimental/consolidacion-funcional-20261206. Compilacion correcta; 281 pruebas aprobadas y lint0 errores/100 advertencias. APK candidata firmada historicamente en Escritorio/DriveHome_24_Experimental; code23 intacto. Validacion fisica pendiente; ninguna instalacion automatica. Leer docs/v40/componentes-nativos-code24/CONTINUIDAD.md y NEXT_TASK.md.

Checkpoint de desarrollo 07/12/2026: continuar en experimental/consolidacion-funcional-20261206. Leer NEXT_TASK.md, PLANS.md y docs/v40/consolidacion-funcional-2026-12-07/CONTINUIDAD.md. 273 pruebas aprobadas; lint0 errores/106 advertencias. No nueva APK; candidata limpia code23 intacta. Metadatos reales e intermitencia GPS pendientes de comprobacion fisica.

Checkpoint 2026-12-05: experimental/drivehome-v40-vehicle-gps-review, code23, fuente 47606c9ca6cf1719389bb0e31be8fbaf1af422e4. Mi vehículo con tarjetas/gráficos reales y reutilización de vistas entre muestras; GPS auditado y conservado, sin defecto verificable de interferencia ni confirmación física. 256 pruebas aprobadas, lint 0/106. Firma histórica y recursos intactos. NO-ACTUALIZAR hasta confirmar identidad/versión/APK instalado. Leer docs/v40/MI_VEHICULO_Y_AUDITORIA_GPS.md y vehicle-gps/VERIFICACION.json. No modificar main/OEM, no instalar automáticamente.

Checkpoint 2026-12-05: rama experimental/drivehome-v40-physical-polish; fuente 2c87a5f3b9044381ae05ce065c892a758f922d01; code22; 245 pruebas aprobadas, lint 0 errores/106 advertencias. Iconos unicos, ajustes A-N y dialogos; IMedia conservado. NO-ACTUALIZAR hasta confirmar version/identidad/procedencia instalada real. V3.6 historica pendiente por separado. Leer docs/v40/CORRECCIONES_FISICAS_V22.md y physical-polish/VERIFICACION.json. No reconstruir, no modificar main/firma/OEM ni instalar automaticamente.

> IMedia real experimental 05/12/2026: rama `experimental/drivehome-v40-jancar-imedia`, código21. Activación manual en **Ajustes → Multimedia**; conexión normal IMedia, estados y comandos verificados, alternativa Android conservada. **236 pruebas aprobadas**, lint **0 errores / 111 advertencias**. Firma y recursos históricos conservados. **NO-ACTUALIZAR** por reconciliación v3.6 pendiente; validación física todavía pendiente. Ver [implementación y activación](docs/v40/IMEDIA_EXPERIMENTAL.md).

> Incidencia multimedia 05/12/2026: rama `experimental/drivehome-v40-media-diagnostics`, código20 local. **218 pruebas aprobadas**, lint **0 errores / 108 advertencias**. Diagnóstico de permisos, sesiones y capacidades; refresco al volver y soporte dirigido de ACTION_PLAY_PAUSE. **Control OEM físico pendiente; NO-ACTUALIZAR**. Ver [incidencia y límites](docs/v40/INCIDENCIA_MULTIMEDIA_2026-12-05.md).

> Cierre v4.0 local.2 (código19): **206 pruebas completas aprobadas**, lint **0 errores / 104 advertencias**. Fuente del APK `3d0063443ecdb68e41a0bb2d97c0b1c15c6e3738`. **NO-ACTUALIZAR**: v3.6 auténtica aún ausente. Ver [reconciliación y cierre](docs/v40/CIERRE_Y_RECONCILIACION.md) y [verificación final](docs/v40/cierre/VERIFICACION.json).

> Integración local Design Kit 0.5: **4.0.0-experimental-local (18)**, rama `experimental/drivehome-v40-designkit-integration`. No apta para actualizar la radio hasta reconciliar v3.6. Ver [integración y límites](docs/v40/INTEGRACION.md).

> **Checkpoint local v3.7 modular (04/12/2026).** Rama
> `experimental/drivehome-v37-modular-development`, basada en la copia local
> autorizada `fc0605d`. No es la sucesora reconciliada de la v3.6 instalada.
> Hay 14 carátulas y módulos de vehículo; resultados y límites en
> [docs/v37/CHECKPOINT.md](docs/v37/CHECKPOINT.md).
> La configuración Jancar más reciente aportada en el plan es Land140/AppLand4;
> no se consultó ni modificó, y no debe restaurarse automáticamente la histórica.
>
> Lo que sigue conserva antecedentes de la base anterior.

# Drive Home AC8227L

## Desarrollo local 2026-12-03: 3.5.0-experimental (15)

G Media Center se añade a A–F; GPS asíncrono, sesiones estándar opt-in y contrato
Jancar probado con endpoints simulados. **118 pruebas API27, 0 fallos; lint0
errores/65 advertencias.** No se instaló ni validó físicamente esta versión.
v3.3 (13) sigue siendo la última validación física informada por el usuario,
pero su fuente y APK no están disponibles aquí.

[Informe actual](docs/continuity-v35/REPORT.md) ·
[Contrato y cuarentena](docs/continuity-v35/JANCAR_CONTRACT.md) ·
[Comparación histórica](docs/continuity-v35/REGRESSION_MATRIX.md) ·
[Contexto vigente](CONTEXTO_PARA_CHATGPT.md).

Esta rama solo publica fuentes/documentación sobre la base saneada. No contiene
los71 recursos privados; restaurarlos localmente según EXCLUSIONES.json conserva
su exclusión de Git y permitió recompilar. No se subieron APK, capturas con
fondos privados, claves, toolchains ni el historial completo de la copia local.

Los párrafos siguientes conservan el estado histórico de2026-11-24.


Repositorio de continuidad del launcher Drive Home y de la base técnica de nuestra autoradio. Conserva conocimiento, código, avances y limitaciones para seguir desarrollando sin depender de conversaciones anteriores.

**Estado real:** Drive Home `3.2.0-experimental`, versionCode 11, instalada y confirmada como HOME y actividad visible por ADB el 24/11/2026. Jancar permanece instalado y activo, con Land=93/AppLand=46. El usuario confirma funcionamiento; quedan pruebas funcionales adicionales y la lectura final de sesiones multimedia. Esta consolidación no ejecutó ADB ni cambió código funcional.

## Empezar aquí

- [STATUS](STATUS.md): hechos comprobados, pruebas y pendientes.
- [ROADMAP](ROADMAP.md): prioridades y criterios de aceptación.
- [CHANGELOG](CHANGELOG.md): evolución desde 1.0 a 3.2.
- [AGENTS](AGENTS.md): instrucciones permanentes y método de trabajo.
- [Índice técnico](docs/INDICE.md): ficha, arquitectura, integración, evidencias e informes.
- [Matriz de compatibilidad](docs/MATRIZ_COMPATIBILIDAD.md).
- [Licencias y recursos excluidos](docs/LICENCIAS_Y_RECURSOS.md).
- [Historial Git](docs/HISTORIAL_GIT.md).

## Software

Misma aplicación y certificado: `com.ac8227l.drivehome`. Seis interfaces A–F nativas, GPS en B/E, cajón paginado, iconos reales, favoritos, preferencias y accesos a aplicaciones Jancar. v3.2 añade un diagnóstico opcional independiente del diseño. No hay otro reproductor ni controles multimedia simulados.

Fuentes en app/src/main/; pruebas API 27 en app/src/test/. minSdk/targetSdk 27, compileSdk 34. Los archivos legacy_v11_assets/ son referencia histórica, no la interfaz activa. Se conservan los 71 informes históricos saneados de la preparación anterior.

## Respaldo privado confirmado

El respaldo inicial se transfirió a [josevaldez-97/drive-home-ac8227l](https://github.com/josevaldez-97/drive-home-ac8227l) y se verificó mediante lectura independiente de GitHub el 24/11/2026. El repositorio continúa **privado**. La rama principal es `main`; el commit inicial transferido es `cfe9cb7daf7c657a85fecf5c906ac69279616dd1`, descendiente de la consolidación autorizada `7802c2ce0a5d65b532ff0c17fea53aac228f7bb2`.

Se verificaron las etiquetas `v3.0.0-experimental`, `v3.1.0-experimental` y `v3.2.0-experimental`. Esta actualización posterior solo confirma el respaldo y corrige documentación; no cambia la versión ni el código funcional.

## Recursos excluidos y compilación

[EXCLUSIONES.json](EXCLUSIONES.json) identifica **71 fondos, imágenes de accesos e iconos de prueba** cuya redistribución no está acreditada. Están excluidos del árbol y de toda la historia saneada transferida. Los originales y los historiales completos permanecen en el archivo privado local. No se subieron los bundles originales, APK propietarios, firmware, keystores, claves ADB ni datos personales.

**Este checkout no compila por sí solo**: el código conserva referencias a los recursos privados excluidos. También falta validar la portabilidad de las rutas Gradle desde un checkout limpio. No se sustituyeron imágenes ni se cambiaron diseños o código para ocultar esa limitación. Ver [compilación](docs/COMPILACION.md).

### Recuperación local de los recursos privados

1. Obtener del titular una copia local autorizada de los originales por un medio privado. En la PC original están en la entrega v3.2, dentro de `outputs/DRIVEHOME_V3_2_INTEGRACION/CODIGO_FUENTE/`. No pueden recuperarse desde este repositorio.
2. Leer EXCLUSIONES.json y seleccionar las entradas `in_current_package=true`. Copiar exclusivamente esos archivos a las mismas rutas relativas del checkout.
3. Verificar el SHA256 de cada archivo contra el inventario antes de utilizarlo. Detenerse ante un archivo faltante o diferente; no sustituirlo automáticamente.
4. Confirmar con `git check-ignore -- RUTA_DEL_RECURSO` que cada recurso restaurado sigue ignorado. No usar `git add -f` ni subir el archivo privado completo o el ZIP anterior.
5. Proporcionar el keystore original por separado mediante `DRIVEHOME_DEBUG_KEYSTORE`, sin copiarlo al repositorio, y seguir docs/COMPILACION.md. Restaurar recursos no concede derechos de redistribución ni demuestra por sí solo una compilación reproducible.

## Licencias y recursos futuros

Se conservan la licencia MIT y las atribuciones del código reutilizado. La licencia del código propio y la autorización de los activos visuales siguen pendientes; ver [avisos](THIRD_PARTY_NOTICES.md).

Para una distribución autocontenida futura habrá que acreditar esos derechos o preparar recursos alternativos expresamente autorizados, conservando la identidad A–F y validando los diseños. Esa sustitución no forma parte de este respaldo. El repositorio sirve como fuente central de código y conocimiento; no es una release ni un APK instalable.
