# Drive Home AC8227L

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

## Estado de preparación

El repositorio remoto `josevaldez-97/drive-home-ac8227l` existe y se confirmó privado. **Esta entrega queda local, sin push, pendiente de revisión y nueva autorización.**

Se revisaron los 119 archivos de fuentes de la entrega; los fondos e iconos sin derechos acreditados están excluidos del árbol y de toda la historia candidata. No se sustituyeron por otros ni se cambiaron referencias funcionales. Por eso, **esta copia no compila por sí sola hasta restaurar localmente los recursos privados listados en EXCLUSIONES.json**. Ver docs/COMPILACION.md. No se anuncia reproducibilidad desde checkout limpio todavía.

No incluye claves, APK propietarios, firmware o logs crudos. La licencia del código propio permanece pendiente; el código MIT reutilizado conserva su licencia y atribuciones. No se ofrece esta copia como una release ni como APK instalable.

## Recursos excluidos y compilaci?n

EXCLUSIONES.json enumera 71 fondos, im?genes de accesos e iconos de prueba cuya redistribuci?n no est? acreditada. Est?n excluidos de toda la historia publicada, no solo del ?ltimo commit. Se conservan ?ntegros en el archivo privado local; no se incluyen APK OEM, firmware, keystores ni claves ADB.

Sin esos recursos referenciados por el c?digo, este checkout no compila por s? solo. Tambi?n falta validar la portabilidad de las rutas Gradle desde un checkout limpio. No se modificaron los seis dise?os, sus referencias de recursos ni el c?digo funcional para ocultar esa limitaci?n.

### Recuperaci?n local de recursos privados

1. Obtener del titular una copia local de los recursos originales, por un medio privado y autorizado. En la PC original est?n en la entrega completa v3.2, dentro de `outputs/DRIVEHOME_V3_2_INTEGRACION/CODIGO_FUENTE/`; el repositorio saneado no permite recuperarlos desde GitHub.
2. Leer EXCLUSIONES.json y seleccionar las entradas `in_current_package=true`. Cada ruta es relativa a la ra?z del proyecto. Copiar exclusivamente esos archivos desde la copia privada a las mismas rutas del checkout.
3. Antes de utilizarlos, comparar el SHA256 de cada archivo con el manifest. Detenerse ante una diferencia o un archivo faltante; no sustituir im?genes autom?ticamente.
4. Confirmar con `git check-ignore -- RUTA_DEL_RECURSO` que los recursos restaurados siguen ignorados. No usar `git add -f`, subir el archivo privado completo ni compartir el ZIP anterior que contiene esos activos.
5. Proporcionar el keystore original por separado mediante `DRIVEHOME_DEBUG_KEYSTORE`, sin copiarlo al repositorio, y seguir docs/COMPILACION.md. La restauraci?n local no concede derechos de redistribuci?n ni garantiza por s? sola una compilaci?n reproducible.

Las licencias MIT y atribuciones del c?digo reutilizado se conservan. La licencia del c?digo propio y las autorizaciones de los activos visuales siguen pendientes. Para una distribuci?n autocontenida futura habr? que acreditar esos derechos o preparar recursos alternativos expresamente autorizados, conservando la identidad A?F y validando los dise?os. Esa sustituci?n no forma parte de este respaldo inicial.
