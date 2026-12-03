# Licencias y atribuciones

## Referencia v3.4–v3.5

web-gdl/Laucher_8227L_JCAC10003, revisión e88da5330fdcb9c831ff6e53c35cba0e9c953698, versión 3.8.0, The Unlicense; [copia](licenses/WEB_GDL_UNLICENSE.txt). Según [auditoría](docs/continuity-2026-12-03/REFERENCE_AUDIT.md), se adaptaron conceptos de sesiones, IMedia y reconexión simulada; no se incorporaron APK, imágenes, scripts, manifiesto o claves. APK propietario solo evidencia local. Licencia propia y derechos visuales pendientes.

---

**Antecedentes conservados:** priorizar actualización superior donde haya diferencias.

## Código efectivamente reutilizado

LauncherCatalog conserva una adaptación Java de AppPackageStorageImpl.kt de BricksOpenLauncher, copyright (c) 2021 Vadim Sinitskiy, revisión `f66e039bae8b85c2534f83b593490c1633234f86`, bajo MIT. Se conservan íntegros `app/src/main/assets/licenses/BRICKS_MIT.txt` y el NOTICE original. No se suprimieron atribuciones.

La licencia del código propio sigue pendiente de decisión del titular. Esta copia no se anuncia como una distribución íntegra bajo MIT. Android SDK, JUnit y Robolectric conservan sus condiciones propias; sus binarios y toolchains no se redistribuyen.

## Referencias sin código incorporado

OpenLauncher, carlauncher y openlauncher-audi se examinaron como referencias. LibreHU y Android Car Screen Hack documentan otras plataformas; no se incorporaron sus scripts ni código. La consolidación no añadió GPL, SDK propietario, firmware o código sin licencia. Antes de reutilizar material futuro deben revisarse sus condiciones por archivo, componente y revisión.

## Imágenes excluidas

Los fondos C30, imágenes de accesos e iconos de prueba cuya redistribución no está acreditada quedaron fuera del árbol y de toda la historia saneada transferida. Los originales permanecen locales. EXCLUSIONES.json identifica 71 archivos con ruta, motivo y SHA256. No se reemplazaron por placeholders ni se modificó la app para compensarlo.

La copia requiere restaurar localmente esos recursos para compilar. La restauración privada no autoriza su redistribución. Una distribución completa futura exige acreditar derechos o disponer de recursos alternativos autorizados. Ver docs/LICENCIAS_Y_RECURSOS.md. El ZIP anterior conserva activos privados y no debe subirse al repositorio.
