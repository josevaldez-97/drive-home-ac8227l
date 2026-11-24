# Aplicaciones y componentes conocidos

No se consultó la radio durante esta consolidación. No presentar esta lista como un catálogo instalado actualizado. Los inventarios de PackageManager y los paquetes críticos están en la auditoría histórica y en el mapa de componentes existente.

## Núcleo relevante para Drive Home

- HOME Jancar: com.android.launcher3.
- FM: com.jancar.radio.
- Música: com.jancar.music; distinguir entrada local de BTMusicActivity.
- Bluetooth: com.jancar.bluetooth, com.jancar.btservice y com.android.bluetooth.
- Servicios centrales: com.jancar.services.
- Ajustes: com.android.settings, com.jancar.settings y SystemUI.
- Audio/EQ: com.jancar.audiosettings.
- Navegación y vídeo oficial: com.google.android.apps.maps y com.google.android.youtube.
- Cámara: com.autochips.backcarapp; CAN: com.can.activity; volante: com.jancar.steeringwheelkeys.
- GPS: com.autochips.android.atcLocationService, com.android.location.fused y servicios GNSS.
- Reposo: com.autochips.quickbootmanager y com.jancar.monster.

El resto de apps de usuario y versiones observadas permanece en los informes y registros locales. No se copian dumps completos sin revisar por contener posibles datos innecesarios. Si falta un inventario técnico limpio completo, queda pendiente extraerlo de los registros existentes, sin ADB ni leer datos personales.

Ver [auditoría](historico/AUDITORIA_PERSONALIZACION_AC8227L.md) y [mapa OEM](mapa_oem_detallado.md). No clasificar como prescindible un paquete solo por el nombre o por no tener pantalla visible.
