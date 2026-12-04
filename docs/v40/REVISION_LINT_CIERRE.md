# Revisión de las 105 advertencias iniciales

| Grupo inicial | Cantidad | Decisión |
|---|---:|---|
| UnusedResources | 52 | Recursos visuales originales invocados por nombre en las carátulas; conservar, sin borrado ni sustitución. |
| SetTextI18n | 36 | Texto español y valores de instrumentos construidos en UI; no cambiar funciones ni introducir una refactorización cosmética. |
| ViewConstructor | 8 | Views creadas programáticamente, no infladas desde XML; no requieren constructores de inflación en esta arquitectura. |
| ApplySharedPref | 5 | Revisar persistencia síncrona: confirmación/rollback de configuración y consentimiento deben sobrevivir a interrupciones. No convertir indiscriminadamente a apply(). |
| ClickableViewAccessibility | 1 | El framework ya llama al performClick protegido del cajón. Anotación local con motivo; añadir otro clic duplicaría aperturas. |
| DrawAllocation | 1 | Corregida: Path de HomeNavigationIcon preasignado y reutilizado. |
| DiscouragedApi | 1 | getIdentifier carga recursos históricos por nombre y conserva su caché; no modificar recursos privados para silenciarlo. |
| ExifInterface | 1 | API de plataforma disponible en API27; importador acotado y ejecutado fuera de UI, streams cerrados y bitmaps reciclados en finally. No añadir una dependencia solo por esta recomendación. |

No había advertencias NewApi/MissingPermission en el informe inicial. Se
revisaron además los dueños de GPS, callbacks multimedia, repositorio SQLite y
selectores: correcciones funcionales y pruebas en CIERRE_Y_RECONCILIACION.md.
El informe final conserva las recomendaciones no críticas justificadas arriba;
no se introdujo baseline de lint ni se deshabilitaron categorías globalmente.

Resultado final: **0 errores / 104 advertencias**. Desaparecen DrawAllocation y
ClickableViewAccessibility; ApplySharedPref pasa de5 a6 por el rollback durable
del consentimiento si Android rechaza iniciar el servicio. Las restantes
categorías conservan sus cantidades iniciales. La suite completa posterior a
todas las correcciones aprobó206 pruebas sin fallos ni omisiones.
