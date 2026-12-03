# Preservación del historial Git

## Estado remoto 2026-12-03

main 19f952c (v3.2); experimental/drivehome-v3.5-native 388fa296; rama documental independiente. Repositorio privado. No se alteran ramas históricas, autores ni etiquetas. Commit local del APK y equivalente saneado distintos: [correspondencia](continuity-v35/PUBLICATION_CODE_COMMITS.txt), [APK](continuity-v35/APK_AND_TESTS.json). Etiquetas no verificadas integralmente. [Estrategia](GIT_WORKFLOW.md).

---

**Antecedentes conservados:** priorizar actualización superior donde haya diferencias.

Se encontraron dos repositorios locales independientes: v3.1 y v3.2, con dos commits cada uno. No se alteraron. Sus historias exactas se guardaron como bundles privados y se verificó su integridad. No se encontraron commits originales para 1.x/2.x: no se inventan etiquetas para ellos.

Los originales contienen imágenes sin autorización acreditada. Borrarlas solo del último commit no evitaría distribuirlas. Por ello se genera una historia candidata saneada que conserva estructura, mensajes, autores y fechas, pero cambia hashes al retirar esos blobs. Las dos historias se unen en el commit local de consolidación sin perder sus cuatro pasos. No se hizo rebase, force-push o reescritura sobre repositorios originales.

No confundir «historia preservada localmente» con «mismos hashes en la copia publicable». La correspondencia verificable está abajo y en evidencias/historial_origen.json. Solo se crean tags para commits fuente verificables.

| Original | Copia saneada | Mensaje |
|---|---|---|
| `cc5b7ef48c473c26b9ab4468e9d78933f621edb8` | `a703ebeb5d1f34581db38435bacefec04943d602` | Preserve Drive Home 3.0 source baseline |
| `46fe22eb8c92481f31ca11c459e133a3bbf9a4d6` | `20e33198cc418c75688ba01cc1baee2500453dc6` | Implement native recycled app drawer for Drive Home 3.1 |
| `4f43b148a00cde4748b66bf33c9a9f6c28c7e1c1` | `1b963b101a4f19f61d1b334a17c05b5db1fbe237` | Preserve stable v3.1 baseline |
| `2cdfd50fe669603f35c2827975dd09320f7923a7` | `7ab24637cba9ed734922201103c7a5e9da534315` | Add isolated read-only Jancar integration and API27 regression tests |

Tags locales: v3.0.0-experimental, v3.1.0-experimental y v3.2.0-experimental. Apuntan a las revisiones verificadas saneadas, no a APK ni releases públicas. El último commit agrega documentación; no cambia la versión de la app.
