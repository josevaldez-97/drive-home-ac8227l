# Drive Home AC8227L

**Native Automotive Launcher · Designed in Paraguay — Est. 2026**

Independent launcher project for a Great Wall Voleex C30, led by José Valdez, with AI-assisted engineering through ChatGPT and Codex. Institutional identity approved on December 3, 2026; project license remains to be selected. [Español](README.md) · [Credits](AUTHORS.md).

## Status — December 3, 2026

Development: 3.5.0-experimental (15), 118/118 local Robolectric API 27 tests, zero lint errors and 65 warnings. Last user-reported physical validation: v3.3.0 (13), twelve checks; its exact source and APK remain unavailable. v3.5 has not been installed or physically validated according to the report. Standard MediaController is opt-in; production Binder is disabled. The Jancar contract was inspected statically and tested through injected endpoints, not against the installed real service. [Status](STATUS.md) · [Report](docs/continuity-v35/REPORT.md).

## Platform and features

AC8227L / 8227L_demo, 32-bit ARMv7 Cortex-A7, approximately 2 GiB RAM, 1024×600 display. Observed SDK 27 is consistent with Android 8.1; advertised Android 12 is not verified. Native Java Views and Canvas; application ID com.ac8227l.drivehome. Recycled horizontal app drawer, search, favorites, real icons, customizable wallpapers and original app shortcuts. Preserve Jancar and Land=93 / AppLand=46.

Layouts: A CarPlay, B Dashboard, C Paged, D C30 Premium, E C30 Digital, F C30 Night, G Media Center. A–F were physically checked by the user in v3.3; exact source continuity is unknown. G, asynchronous GPS and standard media controls are locally tested only. No fabricated production metadata. [Design catalog](docs/DISENOS.md) · [Regression matrix](docs/continuity-v35/REGRESSION_MATRIX.md).

## Documentation and build

[Index](docs/INDICE.md) · [Changelog](CHANGELOG.md) · [Roadmap](ROADMAP.md) · [Architecture decisions](docs/adr/README.md) · [Agent instructions](AGENTS.md) · [Continuity](CONTEXTO_PARA_CHATGPT.md) · [Git workflow](docs/GIT_WORKFLOW.md).

The checkout is **not self-contained**. Restore 71 authorized private resources (52 bitmaps and 19 test icons) using EXCLUSIONES.json hashes; keep them ignored. Supply external tools and historical signing key privately. The documented reassembly produced identical ZIP entries, not a byte-identical APK. No APK is distributed here. [Build](docs/COMPILACION.md) · [Migration and backups](docs/CONTINUIDAD_Y_RESPALDO.md) · [Recovery](docs/INSTALACION_Y_RECUPERACION.md) · [Signature protocol](docs/continuity-v35/SIGNATURE_PROTOCOL.md). Do not uninstall to bypass a signing mismatch.

## Rights and safety

Private repository; project license undecided. Preserve BricksOpenLauncher MIT and web-gdl reference Unlicense notices; proprietary APKs remain local evidence. No redistribution rights are implied. [Third-party notices](THIRD_PARTY_NOTICES.md) · [Security](SECURITY.md) · [Resource exclusions](docs/LICENCIAS_Y_RECURSOS.md). The 71 sanitized historical reports are distinct from the 71 excluded resources.
