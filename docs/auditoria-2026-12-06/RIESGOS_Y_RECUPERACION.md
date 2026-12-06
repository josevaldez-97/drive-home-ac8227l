# Riesgos y recuperación
La rama documental parte de 4b3d61d y no cambia producción. Para implementación futura conservar APK firmado, certificado, versión y respaldo de preferencias/SQLite antes de cada etapa.
Las migraciones deben ser transaccionales y compatibles con datos previos. Revertir código no implica que Android acepte downgrade ni que una base nueva sea legible por la anterior. Preferir recuperación de interfaz por Jancar y corrección hacia delante con firma histórica.
Preservar los valores actuales OEM. Land93/AppLand46 y Land140/AppLand4 son registros históricos diferentes y ninguno autoriza una restauración automática.
Riesgos principales: cambios de ámbito de proveedores prolongan consumo; cambios de filtros pueden ocultar mala calidad; reordenación visual puede perder listeners o preferencias; importar históricos puede introducir otra firma; publicación puede filtrar recursos privados.
Cada cambio debe tener prueba local y posterior confirmación física independiente. Las claves y APK OEM quedan fuera de Git.
