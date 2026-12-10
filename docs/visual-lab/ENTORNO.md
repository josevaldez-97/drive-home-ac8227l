# Previsualización local

Se reutilizan JDK17, Gradle8.4, SDK34/BuildTools34 y Robolectric4.12.2 existentes.
API27, 1024×600, mdpi, gráficos nativos. No Android Studio ni dependencias nuevas.

```powershell
rtk proxy powershell -NoProfile -ExecutionPolicy Bypass -File scripts/visual-lab-check.ps1
rtk proxy powershell -NoProfile -ExecutionPolicy Bypass -File scripts/visual-lab-gallery.ps1
```

Las imágenes quedan en `build/local-captures/visual-lab/` y la galería local en
`index.html`. El directorio build permanece ignorado: las capturas pueden contener
fondos privados. Para un checkout sin originales, usar `-Task testCiUnitTest`:
esa variante utiliza imágenes CI sintéticas, no fondos recuperados de GitHub.
Para recursos originales locales, el script de restauración verifica cada SHA256
de EXCLUSIONES.json y exige que la ruta esté ignorada; no copia claves.

## Inventario observado en esta PC

| Herramienta | Resultado | Uso en este incremento |
| --- | --- | --- |
| APKStart | Ejecutándose, v0.6.4 portable en Downloads. Runtime en AppData/Roaming/apkstart/runtime, con avd, emulator, system-images y platform-tools. | Se localizó; no se instaló una APK ni se inició otra instancia. |
| ADB | APKStart incluye su adb.exe; no estaba en PATH. | Script optativo de captura preparado, exclusivamente para serial explícito y ro.kernel.qemu=1. No ejecutado sobre la radio. |
| VS Code | Instalado, extensiones Java/Gradle/PowerShell disponibles. | Edición y tareas locales. |
| Penpot | No encontrado en las rutas inspeccionadas. | No es necesario para generar estas capturas de vistas Android; no se configuró un servicio adicional. |
| Emulator Dock for Android | No aparece en las extensiones de VS Code inspeccionadas. | No se instaló; APKStart ya aporta runtime. |
| Android View Dumper | No encontrado en las extensiones inspeccionadas. | Jerarquía, medidas y accesibilidad comprobadas desde tests; falta comprobación en dispositivo. |
| VDToolkit | No encontrado en las rutas inspeccionadas. | No se configuró un segundo flujo de preview. |
| scrcpy | No encontrado en PATH ni en las rutas inspeccionadas. | No se descargó; las capturas locales no lo requieren. |

`visual-lab-environment.ps1` reproduce el inventario de solo lectura. La lista de
procesos requiere salir del sandbox de esta sesión. No estar en estas rutas no
demuestra ausencia en todo el disco. No se midió PSS, GPU ni latencia táctil física.

## Captura futura del emulador

Abrir manualmente una variante aislada ya instalada y configurar 1024×600 desde
APKStart. `visual-lab-capture-emulator.ps1 -Serial SERIAL` solo captura la pantalla
actual: no instala, no inicia aplicaciones, no cambia resolución ni HOME. Rechaza
dispositivos físicos. No se ejecutó durante esta entrega; las capturas entregadas
proceden del render nativo de Robolectric, no de un emulador arrancado.
