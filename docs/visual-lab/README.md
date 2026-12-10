# Drive Home · laboratorio visual

Cinco composiciones nativas sobre code29: Natural Jancar, CarPlay, C30 Digital,
C30 Premium y Media Center. Acceso desde Ajustes funcionales, sin reemplazar
las carátulas A–N. Java, Android Views/XML, Canvas, GradientDrawable y VectorDrawable;
sin nuevas dependencias ni motores funcionales.

El editor tiene borrador, guardado/cancelación/restauración, cuatro zonas seguras,
orden y dimensiones acotadas, reloj, estilo GPS, color, transparencia y respaldo
de las cinco composiciones. Reutiliza multimedia, apps/iconos, favoritos, fondos,
cajón y centro de control de la aplicación existente.

- [Integración con code30 y límites](INTEGRACION_CODE30.md).
- [Herramientas y generación de capturas](ENTORNO.md).
- [Selección de recursos externos](REFERENCIAS.md).
- [Pruebas ejecutadas y límites](VERIFICACION.md).
- Galería local: `build/local-captures/visual-lab/index.html`.
- Capturas nativas: `build/local-captures/visual-lab/composition-0.png` a `4.png`.

Prueba enfocada: `scripts/visual-lab-check.ps1`. Suite completa: añadir `-All`.
Lint: `-Task lintDebug`. Estos comandos no instalan ni generan una APK candidata.
