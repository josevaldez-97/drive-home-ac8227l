> Informe histórico saneado. Su estado corresponde a su fecha; consultar ESTADO_ACTUAL.md para la situación vigente. Algunos enlaces a binarios/evidencias originales son referencias al archivo local privado y no se distribuyen.

# Bases y reutilización real

Se clonaron los cuatro repositorios; REPOS_CLONADOS.json fija las revisiones. No se ejecutaron sus builds ni instaladores. Bricks requirió rutas largas para una operación Git local. Audi tiene una carpeta de capturas con espacio final incompatible con Windows: se extrajeron app y archivos de proyecto, conservando el árbol completo en Git.

| Proyecto | Licencia | minSdk | Decisión |
|---|---|---:|---|
| OpenLauncherTeam/openlauncher | Apache2.0 |17 | Referencia HOME/ciclo de vida; sin código copiado |
| dimskiy/BricksOpenLauncher | MIT |21 | Catálogo adaptado a Java e integrado en producción |
| jdvne/carlauncher | GPLv3 |26 | Sin código incorporado |
| komkovla/openlauncher-audi | Badge MIT, sin archivo LICENSE verificable |21 | Sin código incorporado |

LauncherCatalog.java deriva de AppPackageStorageImpl.kt de Bricks, copyright(c)2021 Vadim Sinitskiy. Consulta MAIN/LAUNCHER, excluye la propia app y transforma ResolveInfo. La adaptación añade identidad por componente, filtros de exportación/estado/permiso, Collator y deduplicación. AppRepository la utiliza para el cajón real. No se incluyen RxJava, Dagger o MirrorLink. MIT íntegra y atribución se incluyen en assets/licenses del APK y fuentes, y LICENCIAS de la entrega.

HomeController, FavoriteStore y gestión HOME son implementación propia sobre APIs públicas. No se trasladaron permisos administrativos, actualizadores, autoarranque ni control de hardware de las bases.

La base GPL se excluyó: reutilizarla requiere evaluar obligaciones de distribución y código correspondiente del trabajo combinado, así como compatibilidad de licencias/recursos. Audi queda excluido hasta aclarar licencia/procedencia. La licencia del repositorio no se presupone aplicable a todas sus dependencias. No se cambia la licencia global del código previo de Drive Home.

Sin nuevas dependencias de ejecución: Android framework y catálogo MIT adaptado. JUnit4.13.2 y Robolectric4.12.2 son herramientas de prueba, sin binarios empaquetados en el APK o redistribuidos en la entrega. No se copiaron recursos visuales externos.

Fuentes primarias:

- [OpenLauncher LICENSE](https://github.com/OpenLauncherTeam/openlauncher/blob/d86d23e14f8a045efad41fa5dd1de3c6250b4541/LICENSE).
- [Bricks LICENSE](https://github.com/dimskiy/BricksOpenLauncher/blob/f66e039bae8b85c2534f83b593490c1633234f86/LICENSE), [catálogo](https://github.com/dimskiy/BricksOpenLauncher/blob/f66e039bae8b85c2534f83b593490c1633234f86/app/src/main/java/in/evilcorp/bricksopenlauncher/repository/storage/AppPackageStorageImpl.kt).
- [jdvne LICENSE](https://github.com/jdvne/carlauncher/blob/81939adccfb8bed310efe87b4421f34999b0aaaf/LICENSE).
- [Audi README](https://github.com/komkovla/openlauncher-audi/blob/3e7ebe2458725d57f488b4cb937bd0f2262903e4/README.md).
